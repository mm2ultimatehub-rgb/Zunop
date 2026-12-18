#!/usr/bin/env python3
"""Static checks for the Zunop-owned patch source and CI staging contract."""
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
PATCH_ROOT = ROOT / "zunop-patches" / "src" / "main" / "kotlin" / "app" / "zunop" / "patches"
EXPECTED = {
    "branding/ZunopAppBrandingPatch.kt": [
        'name = "Zunop App Branding"',
        'name = "Display name"',
        'application.setAttribute("android:label", displayName)',
        'component.setAttribute("android:label", displayName)',
        'use = false',
    ],
    "compatibility/ZunopLargeScreenCompatibilityPatch.kt": [
        'name = "Zunop Large Screen Compatibility"',
        'setAttribute("android:largeScreens", "true")',
        'setAttribute("android:xlargeScreens", "true")',
        'use = false',
    ],
    "orientation/ZunopAppOrientationPatch.kt": [
        'name = "Zunop App Orientation"',
        'default = "unspecified"',
        '"System default" to "unspecified"',
        '"Portrait" to "portrait"',
        '"Landscape" to "landscape"',
        '"Follow sensor" to "fullSensor"',
        'value in setOf("unspecified", "portrait", "landscape", "fullSensor")',
        'activity.setAttribute("android:screenOrientation", orientation)',
        'use = false',
    ],
    "manifest/ZunopProductionManifestPatch.kt": [
        'name = "Zunop Production Manifest"',
        'application.setAttribute("android:debuggable", "false")',
        'application.setAttribute("android:testOnly", "false")',
        'use = false',
    ],
}


def require(condition: bool, message: str) -> None:
    if not condition:
        raise SystemExit(f"FAIL: {message}")


def main() -> int:
    require(PATCH_ROOT.is_dir(), "Zunop patch source directory is missing.")
    for relative, markers in EXPECTED.items():
        path = PATCH_ROOT / relative
        require(path.is_file(), f"Missing patch source: {relative}")
        content = path.read_text(encoding="utf-8")
        require("package app.zunop.patches." in content, f"Wrong package namespace: {relative}")
        for marker in markers:
            require(marker in content, f"Missing expected patch behavior in {relative}: {marker}")

    stage = ROOT / "tools" / "stage-zunop-patches.py"
    require(stage.is_file(), "Staging script is missing.")
    stage_text = stage.read_text(encoding="utf-8")
    require("app.zunop.patches" in stage_text, "Staging script does not target the Zunop namespace.")
    require("Zunop Patch Pack" in stage_text, "Staging script does not brand the generated bundle.")

    for workflow_name in ("build-zunop-patches.yml", "test-zunop-patch-pipeline.yml"):
        workflow = ROOT / ".github" / "workflows" / workflow_name
        require(workflow.is_file(), f"Missing workflow: {workflow_name}")
        content = workflow.read_text(encoding="utf-8")
        require('"zunop-patches/**"' in content, f"{workflow_name} does not build on owned patch changes.")
        require("python3 tools/stage-zunop-patches.py" in content, f"{workflow_name} does not stage owned patches.")

    print(f"PASS: {len(EXPECTED)} Zunop-owned patches and both CI workflows verified.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
