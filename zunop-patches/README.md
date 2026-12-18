# Zunop-owned patches

This directory contains original Zunop patch definitions. They live outside the imported upstream snapshot so scheduled source refreshes cannot overwrite our work.

## Zunop patch catalogue

| Patch | What it changes | Guardrails |
|---|---|---|
| **Zunop App Branding** | Sets the app label and launcher activity labels. The default label is **Zunop**; a custom display name can be selected. | Keeps the original package ID, app code and signing identity unchanged. |
| **Zunop Large Screen Compatibility** | Declares Android large and extra-large screen support. | Does not rewrite layouts or claim to make a phone-only interface tablet-adaptive. |
| **Zunop App Orientation** | Lets the user choose system default, portrait, landscape or sensor-driven orientation for launcher activities. | Does not force every internal activity into one orientation. |
| **Zunop Production Manifest** | Sets the manifest's `android:debuggable` and `android:testOnly` flags to `false`. | Does not sign the APK, alter its certificate, or bypass platform verification. |

All four patches are opt-in and operate on Android manifest resources. Each patch has a separate `app.zunop.patches` Kotlin namespace and a descriptive name, so it remains distinguishable from inherited compatibility patches.

## Source and licensing

The imported ReVanced-derived patch source remains under `upstream/gitlab/revanced-patches/` with its original attribution and GPL-3.0 license notices. Zunop's original additions are stored in this directory and staged into the build only at CI/local build time. The generated bundle includes both sets; it is not a claim that upstream code was authored by Zunop.

## Build and validation

Run from the repository root:

```bash
python3 tools/verify-zunop-patches.py
python3 tools/stage-zunop-patches.py
cd upstream/gitlab/revanced-patches
./gradlew :patches:buildAndroid
```

The GitHub Actions patch pipeline lists each Zunop patch in the built RVP, applies each one to a small repository-owned Android fixture, inspects the changed manifest with Android build tools, and verifies the output APK signatures. That fixture test checks the patch mechanics; it does not establish compatibility with every third-party app version. Real-device testing against legally obtained target APKs remains a separate release gate.
