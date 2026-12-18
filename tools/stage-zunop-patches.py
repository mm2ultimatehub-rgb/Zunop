#!/usr/bin/env python3
"""Stage isolated Zunop patch sources into the imported Gradle patch project."""
from __future__ import annotations

from pathlib import Path
import shutil
import sys

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "zunop-patches" / "src" / "main" / "kotlin" / "app" / "zunop" / "patches"
DESTINATION = (
    ROOT / "upstream" / "gitlab" / "revanced-patches" / "patches"
    / "src" / "main" / "kotlin" / "app" / "zunop" / "patches"
)
BUILD_FILE = (
    ROOT / "upstream" / "gitlab" / "revanced-patches" / "patches" / "build.gradle.kts"
)


def replace_once(content: str, old: str, new: str) -> str:
    if old in content:
        return content.replace(old, new, 1)
    if new in content:
        return content
    raise RuntimeError(f"Could not find expected patch metadata field: {old}")


def main() -> int:
    if not SOURCE.is_dir():
        raise SystemExit(f"Zunop patch sources are missing: {SOURCE}")

    kotlin_files = sorted(SOURCE.rglob("*.kt"))
    if len(kotlin_files) < 2:
        raise SystemExit("Expected at least two Zunop-owned Kotlin patch files.")

    for path in kotlin_files:
        source_text = path.read_text(encoding="utf-8")
        if "package app.zunop.patches." not in source_text:
            raise SystemExit(f"Unexpected package namespace in {path.relative_to(ROOT)}")

    DESTINATION.mkdir(parents=True, exist_ok=True)
    for source_file in kotlin_files:
        relative = source_file.relative_to(SOURCE)
        destination_file = DESTINATION / relative
        destination_file.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(source_file, destination_file)

    if not BUILD_FILE.is_file():
        raise SystemExit(f"Patch Gradle metadata file is missing: {BUILD_FILE}")

    metadata = BUILD_FILE.read_text(encoding="utf-8")
    metadata = replace_once(metadata, 'name = "ReVanced Patches"', 'name = "Zunop Patch Pack"')
    metadata = replace_once(
        metadata,
        'description = "Patches for ReVanced"',
        'description = "Zunop-maintained patches and compatible upstream patches for Android apps"',
    )
    metadata = replace_once(
        metadata,
        'source = "git@github.com:revanced/revanced-patches.git"',
        'source = "https://github.com/mm2ultimatehub-rgb/Zunop"',
    )
    metadata = replace_once(metadata, 'author = "ReVanced"', 'author = "Zuno Community"')
    metadata = replace_once(
        metadata,
        'website = "https://revanced.app"',
        'website = "https://github.com/mm2ultimatehub-rgb/Zunop"',
    )
    metadata = replace_once(metadata, 'contact = "patches@revanced.app"', 'contact = "Zunop Community via GitHub Issues"')
    BUILD_FILE.write_text(metadata, encoding="utf-8")

    print(f"Staged {len(kotlin_files)} Zunop patches:")
    for path in kotlin_files:
        print(f" - {path.relative_to(ROOT)}")
    print("Patch bundle metadata switched to Zunop Patch Pack; upstream notices remain untouched.")
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except Exception as exc:
        print(f"ERROR: {exc}", file=sys.stderr)
        raise
