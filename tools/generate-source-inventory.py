#!/usr/bin/env python3
"""Create an SPDX 2.3 inventory of imported source snapshots and a license/submodule report."""
from __future__ import annotations
import hashlib
import json
import re
import sys
from datetime import datetime, timezone
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
LOCK = ROOT / "SOURCES.lock.json"
OUT = ROOT / "reports"
LICENSE_NAMES = {"license", "license.txt", "license.md", "copying", "copying.txt",
                 "notice", "notice.txt", "notice.md", "copyright", "copyright.txt", "patents"}
SPDX_HEADER = re.compile(r"SPDX-License-Identifier:\s*([^\r\n*]+)", re.IGNORECASE)

def digest(path: Path) -> str:
    value = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            value.update(chunk)
    return value.hexdigest()

def main() -> int:
    lock = json.loads(LOCK.read_text(encoding="utf-8"))
    sources = lock.get("sources", [])
    if len(sources) != lock.get("sourceCount"):
        raise SystemExit("SOURCES.lock.json sourceCount mismatch.")
    packages, inventory, submodules, errors = [], [], [], []
    for index, source in enumerate(sources, 1):
        root = ROOT / source["path"]
        if not root.is_dir():
            errors.append("Missing source directory: " + source["path"])
        licenses = []
        if root.is_dir():
            for path in sorted(root.rglob("*")):
                if not path.is_file() or path.name.lower() not in LICENSE_NAMES:
                    continue
                if any(part in {".git", "build", ".gradle", "node_modules"} for part in path.parts):
                    continue
                body = path.read_text(encoding="utf-8", errors="replace")
                identifiers = sorted({x.strip() for x in SPDX_HEADER.findall(body)})
                licenses.append({"path": path.relative_to(ROOT).as_posix(), "sha256": digest(path),
                                 "spdxIdentifiersInFile": identifiers,
                                 "manualReviewRequired": not bool(identifiers)})
        metadata = root / ".zunop-source.json"
        refs = json.loads(metadata.read_text(encoding="utf-8")).get("submoduleReferences", []) if metadata.is_file() else []
        for ref in refs:
            submodules.append({"parent": source["path"], "path": ref.get("path"), "url": ref.get("url"),
                               "commit": ref.get("commit"), "status": ref.get("status", "unknown")})
        owner, name = source.get("owner", ""), source.get("repository", "")
        platform = source.get("platform", "generic")
        purl_type = "github" if platform == "github" else "gitlab" if platform == "gitlab" else "generic"
        packages.append({"name": owner + "/" + name, "SPDXID": "SPDXRef-Source-" + str(index),
                         "versionInfo": source["commit"], "downloadLocation": source["remote"],
                         "filesAnalyzed": False, "licenseConcluded": "NOASSERTION",
                         "licenseDeclared": "NOASSERTION", "copyrightText": "NOASSERTION",
                         "primaryPackagePurpose": "SOURCE",
                         "externalRefs": [{"referenceCategory": "PACKAGE-MANAGER", "referenceType": "purl",
                                           "referenceLocator": "pkg:" + purl_type + "/" + owner + "/" + name + "@" + source["commit"]}],
                         "sourceInfo": "Imported source snapshot; no license conclusion asserted."})
        inventory.append({"name": owner + "/" + name, "path": source["path"], "remote": source["remote"],
                          "commit": source["commit"], "status": source.get("status", "unknown"),
                          "licenseFiles": licenses, "submoduleReferenceCount": len(refs)})
    expected = sum(int(s.get("submoduleReferenceCount", 0)) for s in sources)
    if expected != lock.get("submoduleReferenceCount"):
        errors.append("SOURCES.lock.json per-source submodule count mismatch.")
    if len(submodules) != expected:
        errors.append("Recorded submodule metadata count does not match lock file: " + str(len(submodules)) + "/" + str(expected))
    OUT.mkdir(parents=True, exist_ok=True)
    created = datetime.now(timezone.utc).replace(microsecond=0).isoformat().replace("+00:00", "Z")
    namespace = hashlib.sha256(json.dumps(lock, sort_keys=True).encode()).hexdigest()
    spdx = {"spdxVersion": "SPDX-2.3", "dataLicense": "CC0-1.0", "SPDXID": "SPDXRef-DOCUMENT",
            "name": "Zunop imported upstream source inventory",
            "documentNamespace": "https://github.com/mm2ultimatehub-rgb/Zunop/spdx/" + namespace,
            "creationInfo": {"creators": ["Tool: Zunop Source Inventory Generator"], "created": created},
            "documentDescribes": [p["SPDXID"] for p in packages], "packages": packages,
            "relationships": [{"spdxElementId": "SPDXRef-DOCUMENT", "relationshipType": "DESCRIBES",
                               "relatedSpdxElement": p["SPDXID"]} for p in packages]}
    (OUT / "zunop-source-sbom.spdx.json").write_text(json.dumps(spdx, indent=2) + "\n", encoding="utf-8")
    result = {"generatedAt": created, "scope": "Source snapshots only; not runtime APK dependency SBOM.",
              "sourceCount": len(inventory), "submoduleReferenceCount": len(submodules),
              "sources": inventory, "submodules": submodules, "errors": errors}
    (OUT / "zunop-source-inventory.json").write_text(json.dumps(result, indent=2) + "\n", encoding="utf-8")
    lines = ["# Zunop source license and submodule inventory", "",
             "Generated: " + created, "Source snapshots: " + str(len(inventory)),
             "Submodule references: " + str(len(submodules)), "",
             "Scope: imported source snapshots only. This is not the runtime dependency SBOM for an APK.",
             "The SPDX document uses NOASSERTION for license conclusions. Every detected license file is listed with SHA-256.",
             "Files without SPDX-License-Identifier headers require manual legal review; no license is inferred.", "",
             "## Per-source license files", ""]
    for source in inventory:
        lines.extend(["### " + source["name"], "Commit: " + source["commit"]])
        if not source["licenseFiles"]:
            lines.append("No recognized license/notice file found; manual review required.")
        for item in source["licenseFiles"]:
            ids = ", ".join(item["spdxIdentifiersInFile"]) or "no SPDX identifier header"
            lines.append("- " + item["path"] + " | SHA-256 " + item["sha256"] + " | " + ids)
        lines.append("")
    lines.extend(["## Submodule references", "",
                  "Submodule contents are not fetched automatically. Review availability, commit pinning, licensing, and whether each reference is needed by shipped components.", "",
                  "| Parent | Path | URL | Commit | Status |", "|---|---|---|---|---|"])
    for ref in submodules:
        values = [str(ref.get(k) or "—").replace("|", "\\|") for k in ("parent", "path", "url", "commit", "status")]
        lines.append("| " + " | ".join(values) + " |")
    lines.extend(["", "## Validation", ""])
    lines.append("PASS: inventory reconciled." if not errors else "FAILED: " + "; ".join(errors))
    (OUT / "ZUNOP-SOURCE-LICENSE-REPORT.md").write_text("\n".join(lines) + "\n", encoding="utf-8")
    if errors:
        print("\n".join(errors), file=sys.stderr)
        return 1
    print("PASS: generated source SPDX SBOM for " + str(len(inventory)) + " sources and " + str(len(submodules)) + " submodule references.")
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
