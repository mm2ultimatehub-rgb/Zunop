# Zunop-owned patches

This directory contains original Zunop patch definitions. They are kept outside the imported upstream source snapshot so source refreshes cannot overwrite them.

## Current patches

- **Zunop App Branding** — sets the Android application label and launcher activity labels. The original package ID is preserved. The display name can be changed in the patch options.
- **Zunop Large Screen Compatibility** — adds Android large and extra-large screen declarations. This only affects Android screen compatibility and install filtering; it does not rewrite layouts or guarantee that an app is tablet-adaptive.

Both patches are opt-in and apply at the Android resource/manifest layer. They do not ship APK binaries, alter application signing keys, or bypass app authentication.

## Build

The patch workflows stage these sources into the imported patch project under the separate `app.zunop.patches` package immediately before Gradle compilation. The generated bundle retains upstream compatibility patches and includes Zunop additions. Its manifest identifies Zunop as the bundle maintainer while the upstream-derived patch sources and their license notices remain in place.

Run locally from the repository root:

```bash
python3 tools/stage-zunop-patches.py
cd upstream/gitlab/revanced-patches
./gradlew :patches:buildAndroid
```

The CI workflow also verifies that both Zunop patches are discoverable and applies them to a small test APK before publishing the integration artifact.
