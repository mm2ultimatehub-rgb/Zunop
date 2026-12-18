#!/usr/bin/env python3
"""Build an SPDX 2.3 SBOM from the Manager release variant's AboutLibraries POM inventory."""
from __future__ import annotations
import argparse
import hashlib
import json
import re
import sys
import xml.etree.ElementTree as ET
from datetime import datetime, timezone
from pathlib import Path

def sha256(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as stream:
        for block in iter(lambda: stream.read(1024 * 1024), b""):
            h.update(block)
    return h.hexdigest()

def local_name(tag: str) -> str:
    return tag.rsplit("}", 1)[-1]

def child_text(element: ET.Element, name: str) -> str | None:
    for child in element:
        if local_name(child.tag) == name and child.text:
            return child.text.strip()
    return None

def parse_pom(path: Path) -> list[dict]:
    try:
        root = ET.parse(path).getroot()
    except ET.ParseError:
        return []
    licenses = []
    for element in root.iter():
        if local_name(element.tag) != "license":
            continue
        name = child_text(element, "name")
        url = child_text(element, "url")
        if name or url:
            licenses.append({"name": name, "url": url})
    return licenses

def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--dependencies-dir", required=True, type=Path)
    parser.add_argument("--output", required=True, type=Path)
    args = parser.parse_args()
    root = args.dependencies_dir
    if not root.is_dir():
        raise SystemExit("AboutLibraries dependencies directory is missing: " + str(root))
    packages = []
    rows = []
    seen = set()
    for pom in sorted(root.rglob("*.pom")):
        parts = pom.parent.name.split(":")
        if len(parts) != 3:
            continue
        group, artifact, version = parts
        coordinate = (group, artifact, version)
        if coordinate in seen:
            continue
        seen.add(coordinate)
        licenses = parse_pom(pom)
        package_id = "SPDXRef-Library-" + str(len(packages) + 1)
        license_comment = "; ".join(
            (item.get("name") or "unnamed license") + ((" (" + item["url"] + ")") if item.get("url") else "")
            for item in licenses
        ) or "No license declaration was found in the downloaded POM; manual review required."
        packages.append({
            "name": group + ":" + artifact,
            "SPDXID": package_id,
            "versionInfo": version,
            "downloadLocation": "NOASSERTION",
            "filesAnalyzed": False,
            "licenseConcluded": "NOASSERTION",
            "licenseDeclared": "NOASSERTION",
            "copyrightText": "NOASSERTION",
            "licenseComments": "POM declarations: " + license_comment,
            "primaryPackagePurpose": "LIBRARY",
            "externalRefs": [{
                "referenceCategory": "PACKAGE-MANAGER",
                "referenceType": "purl",
                "referenceLocator": "pkg:maven/" + group + "/" + artifact + "@" + version,
            }],
            "sourceInfo": "Resolved for the Zunop Manager release variant; license names are copied from Maven POM metadata and are not legal conclusions.",
        })
        rows.append((group, artifact, version, license_comment, sha256(pom)))
    if not packages:
        raise SystemExit("No Maven POM coordinates found; refusing to emit an empty runtime SBOM.")
    args.output.parent.mkdir(parents=True, exist_ok=True)
    created = datetime.now(timezone.utc).replace(microsecond=0).isoformat().replace("+00:00", "Z")
    app = {
        "name": "Zunop Android Manager",
        "SPDXID": "SPDXRef-ManagerApp",
        "versionInfo": "NOASSERTION",
        "downloadLocation": "NOASSERTION",
        "filesAnalyzed": False,
        "licenseConcluded": "NOASSERTION",
        "licenseDeclared": "NOASSERTION",
        "copyrightText": "NOASSERTION",
        "primaryPackagePurpose": "APPLICATION",
        "sourceInfo": "Release variant dependency set exported by AboutLibraries for this CI commit.",
    }
    all_packages = [app] + packages
    namespace_seed = (created + json.dumps(rows, sort_keys=True)).encode()
    namespace_hash = hashlib.sha256(namespace_seed).hexdigest()
    document = {
        "spdxVersion": "SPDX-2.3",
        "dataLicense": "CC0-1.0",
        "SPDXID": "SPDXRef-DOCUMENT",
        "name": "Zunop Android Manager release dependency SBOM",
        "documentNamespace": "https://github.com/mm2ultimatehub-rgb/Zunop/spdx/manager-release/" + namespace_hash,
        "creationInfo": {"creators": ["Tool: Zunop Runtime SBOM Generator"], "created": created},
        "documentDescribes": [p["SPDXID"] for p in all_packages],
        "packages": all_packages,
        "relationships": [
            {"spdxElementId": "SPDXRef-DOCUMENT", "relationshipType": "DESCRIBES",
             "relatedSpdxElement": p["SPDXID"]} for p in all_packages
        ] + [
            {"spdxElementId": "SPDXRef-ManagerApp", "relationshipType": "DEPENDS_ON",
             "relatedSpdxElement": p["SPDXID"]} for p in packages
        ],
    }
    args.output.write_text(json.dumps(document, indent=2) + "\n", encoding="utf-8")
    csv_path = args.output.with_name("manager-release-dependencies.csv")
    with csv_path.open("w", encoding="utf-8", newline="") as stream:
        import csv
        writer = csv.writer(stream)
        writer.writerow(["group", "artifact", "version", "pom_license_declarations", "pom_sha256"])
        writer.writerows(rows)
    print("PASS: SPDX 2.3 release dependency SBOM generated with " + str(len(packages)) + " Maven coordinates.")
    print("Note: this is the Gradle Release variant dependency inventory; native and non-Maven dependencies still require manual review.")
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
