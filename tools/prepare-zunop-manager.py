#!/usr/bin/env python3
"""Prepare a one-time Zunop Android Manager fork from the imported upstream snapshot."""
from __future__ import annotations
import json, re, shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "upstream" / "github" / "revanced-manager"
TARGET = ROOT / "android" / "manager"
marker = SOURCE / ".zunop-source.json"

def ensure_zunop_version() -> None:
    """Replace only the untouched upstream app version with Zunop's first version."""
    path = TARGET / "app" / "gradle.properties"
    if not path.is_file():
        return
    content = path.read_text(encoding="utf-8")
    match = re.search(r"(?m)^version\s*=\s*(.*?)\s*$", content)
    if match is None:
        content = content.rstrip() + "\nversion = 0.1.0\n"
    elif match.group(1) in {"2.6.1", "unspecified"}:
        content = re.sub(r"(?m)^version\s*=.*$", "version = 0.1.0", content, count=1)
    path.write_text(content, encoding="utf-8")

def ensure_zunop_release_asset_name() -> None:
    """Ensure the inherited semantic-release config attaches Zunop APK names."""
    path = TARGET / "app" / ".releaserc"
    if path.is_file():
        content = path.read_text(encoding="utf-8")
        content = content.replace("revanced-manager*.apk?(.asc)", "zunop*.apk?(.asc)")
        path.write_text(content, encoding="utf-8")

def ensure_room_schemas() -> None:
    """Keep Room's exported schema directory aligned with the renamed Manager package."""
    schemas = TARGET / "app" / "schemas"
    upstream_dir = schemas / "app.revanced.manager.data.room.AppDatabase"
    zunop_dir = schemas / "app.zunop.manager.data.room.AppDatabase"
    if not upstream_dir.is_dir():
        return
    zunop_dir.mkdir(parents=True, exist_ok=True)
    for schema in upstream_dir.glob("*.json"):
        target_schema = zunop_dir / schema.name
        if not target_schema.exists():
            shutil.copy2(schema, target_schema)

if not SOURCE.is_dir() or not marker.is_file():
    raise SystemExit("Missing upstream Manager snapshot; run tools/import-upstream.sh first.")
if TARGET.exists():
    if (TARGET / ".zunop-fork.json").is_file():
        ensure_room_schemas()
        ensure_zunop_version()
        ensure_zunop_release_asset_name()
        print("Zunop Manager already prepared; Room schemas and release metadata verified.")
        raise SystemExit(0)
    raise SystemExit(f"Refusing to overwrite {TARGET}")

origin = json.loads(marker.read_text(encoding="utf-8"))
TARGET.parent.mkdir(parents=True, exist_ok=True)

def ignore_assets(directory: str, names: list[str]) -> set[str]:
    ignored = {n for n in names if n in {".git", ".zunop-source.json"}}
    if Path(directory) == SOURCE and "assets" in names:
        ignored.add("assets")
    return ignored

shutil.copytree(SOURCE, TARGET, ignore=ignore_assets)
if (TARGET / "README.md").is_file():
    shutil.copy2(TARGET / "README.md", TARGET / "UPSTREAM-README.md")

# Move the Manager's own namespace. Keep app.revanced.patcher and app.revanced.library
# intact: they are external upstream dependencies rather than Zunop-owned packages.
for old_root in sorted(TARGET.rglob("revanced"), key=lambda p: len(p.parts), reverse=True):
    old_package = old_root / "manager"
    if old_package.is_dir():
        new_root = old_root.parent / "zunop"
        new_root.mkdir(parents=True, exist_ok=True)
        new_package = new_root / "manager"
        if new_package.exists():
            raise SystemExit(f"Refusing to overwrite {new_package}")
        old_package.rename(new_package)
        try:
            old_root.rmdir()
        except OSError:
            pass

extensions = {".kt", ".java", ".aidl", ".xml", ".kts", ".gradle", ".properties", ".pro", ".toml", ".json", ".yml", ".yaml"}
def edit(path: Path, transform) -> None:
    try:
        old = path.read_text(encoding="utf-8")
    except (UnicodeDecodeError, OSError):
        return
    new = transform(old)
    if new != old:
        path.write_text(new, encoding="utf-8", newline="")

for p in TARGET.rglob("*"):
    if p.is_file() and p.suffix.lower() in extensions:
        def rebrand_code(s: str) -> str:
            s = s.replace("app.revanced.manager", "app.zunop.manager")
            s = s.replace("ReVancedManagerTheme", "ZunopTheme")
            s = s.replace("Theme.ReVancedManager", "Theme.Zunop")
            s = s.replace("ReVancedManager", "Zunop")
            return s.replace("ReVanced Manager", "Zunop")
        edit(p, rebrand_code)

# Application identity, package, and deep link.
app_gradle = TARGET / "app" / "build.gradle.kts"
if app_gradle.is_file():
    def update_app_build(s: str) -> str:
        s = re.sub(r'applicationId\s*=\s*"app\.zunop\.manager(?:\.flutter)?"',
                   'applicationId = "app.zunop.manager"', s, count=1)
        return s.replace('val deepLinkScheme = "revanced-manager"', 'val deepLinkScheme = "zunop"')
    edit(app_gradle, update_app_build)

settings = TARGET / "settings.gradle.kts"
if settings.is_file():
    edit(settings, lambda s: s.replace('rootProject.name = "revanced-manager"', 'rootProject.name = "zunop"'))

# Publish the downloader host API module under Zunop coordinates.
api_gradle = TARGET / "api" / "build.gradle.kts"
if api_gradle.is_file():
    def update_api_build(s: str) -> str:
        pairs = {
            'group = "app.revanced"': 'group = "app.zunop"',
            'artifactId = "revanced-manager-api"': 'artifactId = "zunop-manager-api"',
            'name = "ReVanced Manager API"': 'name = "Zunop Manager API"',
            'description = "API for ReVanced Manager."': 'description = "API for Zunop Manager."',
            'groupId = "app.revanced"': 'groupId = "app.zunop"',
            'https://maven.pkg.github.com/revanced/revanced-manager': 'https://maven.pkg.github.com/mm2ultimatehub-rgb/Zunop',
            'url = "https://revanced.app"': 'url = "https://github.com/mm2ultimatehub-rgb/Zunop"',
            'url = "https://github.com/revanced/revanced-manager"': 'url = "https://github.com/mm2ultimatehub-rgb/Zunop"',
        }
        for old, new in pairs.items():
            s = s.replace(old, new)
        return s
    edit(api_gradle, update_api_build)

# Set a first independent version. The app updater is quiet until a Zunop release exists.
gradle_properties = TARGET / "gradle.properties"
if gradle_properties.is_file():
    def update_version(s: str) -> str:
        if re.search(r"(?m)^version\s*=", s):
            return re.sub(r"(?m)^version\s*=.*$", "version=0.1.0", s)
        return s.rstrip() + "\nversion=0.1.0\n"
    edit(gradle_properties, update_version)

# Point feedback to this project, not the upstream issue tracker.
about = TARGET / "app/src/main/java/app/zunop/manager/ui/screen/settings/AboutSettingsScreen.kt"
if about.is_file():
    edit(about, lambda s: s.replace(
        "https://github.com/ReVanced/revanced-manager/issues/new/choose",
        "https://github.com/mm2ultimatehub-rgb/Zunop/issues/new/choose"))

# Localized app-name strings.
for strings in (TARGET / "app/src/main/res").glob("values*/strings.xml"):
    def update_strings(s: str) -> str:
        s = s.replace("ReVanced Manager", "Zunop")
        if strings.parent.name == "values":
            s = re.sub(
                r'(<string\s+name="revanced_manager_description">).*?(</string>)',
                r'\1Zunop is an independent Android application built on the ReVanced patching framework. It helps you select and apply open-source patches to supported apps.\2',
                s, count=1, flags=re.DOTALL)
            s = s.replace("View ReVanced contributors", "View contributors to the upstream projects")
            s = s.replace("Zunop uses the API to download patches and updates",
                          "Zunop uses the configured API to retrieve patch sources and metadata")
            s = s.replace("Zunop connects to the API to download patches and updates. Make sure that you trust it.",
                          "Only use a patch API source that you trust.")
        return s
    if strings.is_file():
        edit(strings, update_strings)

# Original Zunop icon assets: no ReVanced logo is used in the app UI.
foreground = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp" android:height="108dp"
    android:viewportWidth="108" android:viewportHeight="108">
    <path android:fillColor="#FFA3F0F0" android:pathData="M26,28h56v12L42,68h40v12H26V68l40,-28H26z"/>
</vector>
"""
monochrome = foreground.replace("#FFA3F0F0", "#FF000000")
ring = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="72dp" android:height="72dp"
    android:viewportWidth="800" android:viewportHeight="800">
    <path android:fillColor="#FF0B1214" android:strokeColor="#FF31585A"
        android:strokeWidth="22" android:pathData="M400,40c198.82,0 360,161.18 360,360s-161.18,360 -360,360S40,598.82 40,400 201.18,40 400,40z"/>
    <path android:fillColor="#FFA3F0F0" android:pathData="M230,220h340v78L330,500h240v80H230v-78l240,-202H230z"/>
</vector>
"""
splash = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp" android:height="108dp"
    android:viewportWidth="108" android:viewportHeight="108">
    <path android:fillColor="#FFA3F0F0" android:pathData="M26,28h56v12L42,68h40v12H26V68l40,-28H26z"/>
</vector>
"""
res = TARGET / "app/src/main/res"
for relative, value in {
    "drawable/ic_launcher_foreground.xml": foreground,
    "drawable/ic_launcher_monochrome.xml": monochrome,
    "drawable/ic_logo_ring.xml": ring,
    "drawable/ic_launcher_splash_screen.xml": splash,
}.items():
    dest = res / relative
    dest.parent.mkdir(parents=True, exist_ok=True)
    dest.write_text(value, encoding="utf-8")
(res / "values/colors.xml").write_text(
    '<?xml version="1.0" encoding="utf-8"?>\n<resources>\n'
    '    <color name="ic_launcher_background">#FF0B1214</color>\n</resources>\n',
    encoding="utf-8")

# Ensure new forks and reruns keep the app package, Room migrations, Zunop version, and release filename aligned.
ensure_room_schemas()
ensure_zunop_version()
ensure_zunop_release_asset_name()

# Keep Material 3 Expressive components and animations; re-seed the dark palette.
color_file = TARGET / "app/src/main/java/app/zunop/manager/ui/theme/Color.kt"
dark_colors = {
    "RVThemePrimaryDark":"A3F0F0", "RVThemeOnPrimaryDark":"003738",
    "RVThemePrimaryContainerDark":"205B5D", "RVThemeOnPrimaryContainerDark":"D7FFFF",
    "RVThemeInversePrimaryDark":"006B6D", "RVThemeSecondaryDark":"B7CCCC",
    "RVThemeOnSecondaryDark":"233536", "RVThemeSecondaryContainerDark":"354A4B",
    "RVThemeOnSecondaryContainerDark":"D3E5E5", "RVThemeTertiaryDark":"C1D5D2",
    "RVThemeOnTertiaryDark":"263633", "RVThemeTertiaryContainerDark":"405B57",
    "RVThemeOnTertiaryContainerDark":"E3FAF6", "RVThemeBackgroundDark":"0B1214",
    "RVThemeOnBackgroundDark":"E6F2F2", "RVThemeSurfaceDark":"0B1214",
    "RVThemeOnSurfaceDark":"E6F2F2", "RVThemeSurfaceVariantDark":"1B2C2E",
    "RVThemeOnSurfaceVariantDark":"A8BABA", "RVThemeSurfaceTintDark":"A3F0F0",
    "RVThemeInverseSurfaceDark":"E6F2F2", "RVThemeInverseOnSurfaceDark":"1B2C2E",
    "RVThemeErrorDark":"FFB4AB", "RVThemeOnErrorDark":"690005",
    "RVThemeErrorContainerDark":"93000A", "RVThemeOnErrorContainerDark":"FFB4AB",
    "RVThemeOutlineDark":"718889", "RVThemeOutlineVariantDark":"354A4C",
    "RVThemeScrimDark":"000000", "RVThemeSurfaceBrightDark":"293B3D",
    "RVThemeSurfaceContainerDark":"18282A", "RVThemeSurfaceContainerHighDark":"1E3032",
    "RVThemeSurfaceContainerHighestDark":"243638", "RVThemeSurfaceContainerLowDark":"121F21",
    "RVThemeSurfaceContainerLowestDark":"071012", "RVThemeSurfaceDimDark":"0B1214",
    "RVThemePrimaryFixed":"A3F0F0", "RVThemePrimaryFixedDim":"84D6D6",
    "RVThemeOnPrimaryFixed":"002022", "RVThemeOnPrimaryFixedVariant":"16494A",
    "RVThemeSecondaryFixed":"D3E5E5", "RVThemeSecondaryFixedDim":"B7CCCC",
    "RVThemeOnSecondaryFixed":"233536", "RVThemeOnSecondaryFixedVariant":"405657",
    "RVThemeTertiaryFixed":"E3FAF6", "RVThemeTertiaryFixedDim":"C1D5D2",
    "RVThemeOnTertiaryFixed":"263633", "RVThemeOnTertiaryFixedVariant":"405B57",
}
if color_file.is_file():
    def recolor(s: str) -> str:
        for name, value in dark_colors.items():
            s, count = re.subn(
                rf"(?m)^(val\s+{re.escape(name)}\s*=\s*Color\()0x[0-9A-Fa-f]{{8}}(\))",
                rf"\g<1>0xFF{value}\g<2>", s, count=1)
            if count != 1:
                raise SystemExit(f"Missing expected theme token: {name}")
        return s.replace("// Seed: 005FACFF", "// Zunop dark turquoise palette")
    edit(color_file, recolor)

# Wallpaper colors are optional, not the default. Do not show update prompts until
# a Zunop APK release is published.
prefs = TARGET / "app/src/main/java/app/zunop/manager/domain/manager/PreferencesManager.kt"
if prefs.is_file():
    def update_preferences(s: str) -> str:
        s = s.replace('booleanPreference("dynamic_color", true)', 'booleanPreference("dynamic_color", false)')
        return s.replace('booleanPreference("show_manager_update_dialog_on_launch", true)',
                         'booleanPreference("show_manager_update_dialog_on_launch", false)')
    edit(prefs, update_preferences)

(TARGET / ".zunop-fork.json").write_text(json.dumps({
    "product":"Zunop",
    "upstream":"https://github.com/ReVanced/revanced-manager",
    "upstreamCommit":origin.get("commit"),
    "upstreamBranch":origin.get("checkedOutRef"),
    "upstreamLicense":"GPL-3.0",
    "sourceSnapshot":"upstream/github/revanced-manager",
    "branding":"Original Zunop assets; non-GPL ReVanced brand assets excluded from this app copy."
}, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")

(TARGET / "UPSTREAM-ORIGIN.md").write_text(
    "# Zunop Android Manager — upstream origin\n\n"
    "This application directory is a modified fork of "
    "[ReVanced Manager](https://github.com/ReVanced/revanced-manager), imported from "
    f"commit {origin.get('commit')} on branch {origin.get('checkedOutRef')}.\n\n"
    "The upstream project is licensed under GNU GPL v3.0. Its original LICENSE file "
    "is retained in this directory. Zunop modifications are distributed under the "
    "same license where the GPL applies. The full unmodified source snapshot remains "
    "in ../../upstream/github/revanced-manager.\n\n"
    "Zunop is an independent project and is not affiliated with or endorsed by "
    "ReVanced, Google, YouTube, or microG. Patcher and library dependencies retain "
    "their original package coordinates and attribution. Original non-GPL ReVanced "
    "branding assets are not used in this app copy; Zunop uses original icons and colors.\n\n"
    "Changes include the Android application ID and internal Manager package "
    "namespace, app name, deep-link scheme, launcher and splash assets, dark "
    "turquoise palette, feedback destination, and Zunop release update source.\n",
    encoding="utf-8")

(TARGET / "README.md").write_text(
    "# Zunop Android Manager\n\n"
    "The Android application for Zunop, an independent open-source APK patching workspace.\n\n"
    "## Project structure\n\n"
    "- app/ — Android Manager application.\n"
    "- api/ — downloader host API module.\n"
    "- gradle/ — Gradle dependency catalog and wrapper.\n"
    "- LICENSE — original upstream GPL-3.0 license.\n"
    "- UPSTREAM-ORIGIN.md — source commit, attribution, and fork changes.\n"
    "- UPSTREAM-README.md — original upstream README retained for reference.\n\n"
    "## Product identity\n\n"
    "- App name: Zunop\n"
    "- Application ID: app.zunop.manager\n"
    "- Deep-link scheme: zunop://\n"
    "- Default dark palette: #0B1214, #1B2C2E, #E6F2F2, #A3F0F0\n\n"
    "## Build\n\n"
    "Use JDK 17 and Android SDK 36.1. From this directory run:\n\n"
    "    ./gradlew :app:assembleDebug\n\n"
    "The build resolves pinned ReVanced patcher and library artifacts from the "
    "upstream package registry. If Gradle requests credentials, provide a GitHub "
    "token with package read access using the gpr.user and gpr.key Gradle properties. "
    "Never commit tokens or signing keys.\n\n"
    "## Update channel\n\n"
    "The in-app Manager updater will read APK assets from GitHub Releases in "
    "mm2ultimatehub-rgb/Zunop. It remains quiet by default until Zunop publishes "
    "its own APK release. Patch and downloader metadata remain separate from the "
    "Zunop app update channel.\n\n"
    "See UPSTREAM-ORIGIN.md and the root repository licensing policy before redistribution.\n",
    encoding="utf-8")

print(f"Created Zunop Android Manager at {TARGET}")
print(f"Based on ReVanced/revanced-manager@{origin.get('commit')}")
