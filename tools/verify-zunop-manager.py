#!/usr/bin/env python3
"""Static validation for the Zunop Android Manager fork.

Run from any directory:
    python3 tools/verify-zunop-manager.py
"""
from __future__ import annotations

import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
APP = ROOT / "android" / "manager"
ERRORS: list[str] = []
CHECKS = 0

def check(condition: bool, message: str) -> None:
    global CHECKS
    CHECKS += 1
    if not condition:
        ERRORS.append(message)

def read(path: Path) -> str:
    if not path.is_file():
        ERRORS.append(f"Missing file: {path.relative_to(ROOT)}")
        return ""
    return path.read_text(encoding="utf-8")

# Product and Android identity.
gradle = read(APP / "app/build.gradle.kts")
manifest = read(APP / "app/src/main/AndroidManifest.xml")
strings = read(APP / "app/src/main/res/values/strings.xml")
check('namespace = "app.zunop.manager"' in gradle, "Android namespace must be app.zunop.manager.")
check('applicationId = "app.zunop.manager"' in gradle, "Application ID must be app.zunop.manager.")
check('val deepLinkScheme = "zunop"' in gradle, "Deep-link scheme must be zunop.")
check('android:theme="@style/Theme.Zunop"' in manifest, "Manifest must use the Zunop theme.")
check('<string name="app_name">Zunop</string>' in strings, "Default app title must be Zunop.")
check("app.revanced.manager" not in gradle + manifest, "Old Manager package namespace remains in app config.")
check("revanced-manager" not in gradle + manifest, "Old upstream deep-link scheme remains in app config.")

# Version and release asset identity. The app subproject has its own version file;
# the API subproject is versioned separately.
app_version = read(APP / "app/gradle.properties")
release_config = read(APP / "app/.releaserc")
check(bool(re.search(r"(?m)^version\s*=\s*\d+\.\d+\.\d+", app_version)),
      "Zunop app module must have a semantic version.")
check("zunop*.apk?(.asc)" in release_config,
      "Semantic release must attach Zunop APK names.")
check("revanced-manager*.apk" not in release_config,
      "Upstream Manager APK name remains in release configuration.")

# Release signing and the patch-bundle asset must use the same controlled workflow.
app_build = gradle
check('val keystoreFile = file("keystore.jks")' in app_build,
      "Manager release signing must use the temporary app/keystore.jks file.")
check('storePassword = System.getenv("KEYSTORE_PASSWORD")' in app_build,
      "Manager signing must read the keystore password from the runner environment.")
check('keyAlias = System.getenv("KEYSTORE_ENTRY_ALIAS")' in app_build,
      "Manager signing must read the key alias from the runner environment.")
check('keyPassword = System.getenv("KEYSTORE_ENTRY_PASSWORD")' in app_build,
      "Manager signing must read the key password from the runner environment.")
release_workflow = read(ROOT / ".github/workflows/release-zunop-android.yml")
check("KEYSTORE_BASE64" in release_workflow and "base64 --decode > app/keystore.jks" in release_workflow,
      "Release workflow must materialize the keystore from the protected Actions secret.")
check("KEYSTORE_ENTRY_ALIAS: ${{ secrets.KEY_ALIAS }}" in release_workflow,
      "Release workflow must map the repository KEY_ALIAS secret correctly.")
check("KEYSTORE_ENTRY_PASSWORD: ${{ secrets.KEY_PASSWORD }}" in release_workflow,
      "Release workflow must map the repository KEY_PASSWORD secret correctly.")
check("release-assets/*.rvp" in release_workflow,
      "Manager GitHub Releases must attach the built RVP patch bundle.")
release_smoke = read(ROOT / ".github/workflows/verify-zunop-release-signing.yml")
check("keytool -genkeypair" in release_smoke and ":app:assembleRelease" in release_smoke,
      "Release signing smoke test must build a signed Release APK using a temporary key.")
check("CN=Zunop CI Test" in release_smoke and "apksigner" in release_smoke,
      "Release signing smoke test must verify its temporary certificate.")
check("rm -f app/keystore.jks" in release_smoke,
      "Release signing smoke test must always remove its temporary keystore.")

# Component build workflows must use the package and patch options expected by the source.
gms_workflow = read(ROOT / ".github/workflows/build-zunop-gmscore.yml")
check(":play-services-core:assembleMapboxUser" in gms_workflow and
      ":play-services-core:assembleMapboxHuawei" in gms_workflow,
      "GmsCore workflow must build the supported User and Huawei variants.")
check("name='app.revanced.android.gms'" in gms_workflow,
      "GmsCore workflow must verify the patch-required package ID.")
check("versionCode='250932000'" in gms_workflow and
      "versionName='v0.0.0.250932" in gms_workflow,
      "GmsCore workflow must verify the deterministic no-Git source version.")
gms_release = read(ROOT / ".github/workflows/release-zunop-gmscore.yml")
check(all(secret in gms_release for secret in (
    "GMSCORE_KEYSTORE", "GMSCORE_KEYSTORE_PASSWORD",
    "GMSCORE_KEY_ALIAS", "GMSCORE_KEY_PASSWORD"
)), "GmsCore release must use its own dedicated signing secrets.")
check('APKSIGNER="$BUILD_TOOLS/apksigner"' in gms_release and
      '"$APKSIGNER" sign' in gms_release and
      '"$APKSIGNER" verify --verbose --print-certs' in gms_release,
      "GmsCore public release must sign and verify both companion APKs.")
check("gmscore-v" in gms_release and "gmscore-release-assets" in gms_release,
      "GmsCore public release must publish separate companion assets and tag.")
patch_workflow = read(ROOT / ".github/workflows/test-zunop-patch-pipeline.yml")
check("java -Djava.awt.headless=true" in patch_workflow,
      "CLI patch pipeline must enable headless Java resource processing.")
check('zunop-patch-test.bks' in patch_workflow and
      'GenerateZunopBks' in patch_workflow and
      'ApkSigner.INSTANCE.newKeyStore(Set.of(entry))' in patch_workflow and
      'keyStore.store(output, "changeit".toCharArray())' in patch_workflow,
      "CLI patch smoke test must create a BKS keystore using ReVanced Library's own ApkSigner API.")
check("tests/patch-fixture/**" in patch_workflow and
      'Change package name' in patch_workflow and
      'Package name=app.zunop.patchfixture.repackaged' in patch_workflow,
      "CLI patch pipeline must exercise a patch against the owned fixture APK.")

# Zunop-owned About and diagnostics surface.
about_screen = read(APP / "app/src/main/java/app/zunop/manager/ui/screen/settings/AboutSettingsScreen.kt")
about_view_model = read(APP / "app/src/main/java/app/zunop/manager/ui/viewmodel/AboutViewModel.kt")
about_strings = read(APP / "app/src/main/res/values/strings.xml")
check("api.github.com/repos/mm2ultimatehub-rgb/Zunop" in about_screen,
      "About screen must link to the Zunop repository.")
check("api.github.com/repos/mm2ultimatehub-rgb/Zunop/issues/new/choose" in about_screen,
      "About screen must link feedback to Zunop issues.")
check("Build.SUPPORTED_ABIS" in about_screen and "Build.VERSION.SDK_INT" in about_screen,
      "About diagnostics must include Android and ABI information.")
check("ClipboardManager" in about_screen and "diagnosticReport" in about_screen,
      "About diagnostics must provide an explicit copy action.")
check("ReVancedAPI" not in about_view_model and "ReVancedSocial" not in about_screen,
      "Zunop About screen must not fetch or render upstream ReVanced social/contact data.")
check('name="about_zunop"' in about_strings and 'name="zunop_description"' in about_strings,
      "Zunop-specific About text resources are missing.")
check('name="copy_diagnostics"' in about_strings and 'name="diagnostics_copied"' in about_strings,
      "Zunop diagnostics copy feedback resources are missing.")
check('name="revanced_manager_description"' not in about_strings,
      "Stale inherited About description remains in strings.")

# Branding and palette.
color_file = read(APP / "app/src/main/java/app/zunop/manager/ui/theme/Color.kt")
check("Color(0xFF0B1214)" in color_file, "Zunop dark background color is missing.")
check("Color(0xFFA3F0F0)" in color_file, "Zunop turquoise accent is missing.")
check("app.revanced.manager" not in color_file, "Old package reference remains in theme.")
icon_file = read(APP / "app/src/main/res/drawable/ic_launcher_foreground.xml")
check("#FFA3F0F0" in icon_file, "Launcher icon does not use the original Zunop mark.")
check(not (APP / "assets/revanced-logo").exists(), "Upstream logo asset was copied into the app branding tree.")

# Database schema migration safety: all prior Room versions must be available
# under the new database package and remain byte-for-byte equivalent as JSON.
schema_root = APP / "app/schemas"
zunop_schemas = schema_root / "app.zunop.manager.data.room.AppDatabase"
upstream_schemas = schema_root / "app.revanced.manager.data.room.AppDatabase"
for version in range(1, 6):
    new_path = zunop_schemas / f"{version}.json"
    old_path = upstream_schemas / f"{version}.json"
    check(new_path.is_file(), f"Missing Zunop Room schema: {new_path.relative_to(ROOT)}")
    check(old_path.is_file(), f"Missing preserved upstream Room schema: {old_path.relative_to(ROOT)}")
    if new_path.is_file() and old_path.is_file():
        try:
            new_json = json.loads(new_path.read_text(encoding="utf-8"))
            old_json = json.loads(old_path.read_text(encoding="utf-8"))
            check(new_json == old_json, f"Room schema {version} differs from the preserved upstream schema.")
            check(new_json.get("database", {}).get("version") == version,
                  f"Room schema {version} has an unexpected database version.")
            check(bool(new_json.get("database", {}).get("identityHash")),
                  f"Room schema {version} has no identity hash.")
        except (json.JSONDecodeError, OSError) as exc:
            ERRORS.append(f"Invalid Room schema {version}: {exc}")

# The patch engine coordinates are intentionally upstream coordinates and pinned
# to the versions read from this Manager snapshot's version catalog.
catalog = read(APP / "gradle/libs.versions.toml")
check('revanced-patcher = "22.0.2-dev.1"' in catalog, "Pinned ReVanced Patcher version changed unexpectedly.")
check('revanced-library = "4.0.0"' in catalog, "Pinned ReVanced Library version changed unexpectedly.")
check('name = "patcher-android"' in catalog, "Android patcher dependency is missing.")
check('name = "library-android"' in catalog, "Android library dependency is missing.")

# The Manager app updater must use Zunop Releases, not ReVanced releases.
api = read(APP / "app/src/main/java/app/zunop/manager/network/api/ReVancedAPI.kt")
check("api.github.com/repos/mm2ultimatehub-rgb/Zunop/releases" in api,
      "Manager updater does not use the Zunop GitHub Releases endpoint.")
check("api.github.com/repos/ReVanced/" not in api,
      "Manager updater still points at a ReVanced repository.")

# Keep the Manager's own source namespace independent of patcher/library namespaces.
source_root = APP / "app/src/main"
for path in source_root.rglob("*"):
    if path.is_file() and path.suffix.lower() in {".kt", ".java", ".aidl", ".xml"}:
        try:
            content = path.read_text(encoding="utf-8")
        except (UnicodeDecodeError, OSError):
            continue
        if "app.revanced.manager" in content:
            ERRORS.append(f"Old Manager package reference in {path.relative_to(ROOT)}")

if ERRORS:
    print(f"Zunop Android verification failed: {len(ERRORS)} issue(s) across {CHECKS} checks.")
    for error in ERRORS:
        print(f" - {error}")
    sys.exit(1)

print(f"Zunop Android verification passed ({CHECKS} checks).")
