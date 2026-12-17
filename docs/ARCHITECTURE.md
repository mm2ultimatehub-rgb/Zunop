# Zunop architecture

## 1. Product boundary

Zunop is an independent Android application, not a re-skin of the upstream brand. The Android manager is the user-facing product. Patch processing, patch bundles, download providers, and companion services remain separable modules so a failure in one subsystem does not take down the entire UI.

## 2. Planned layers

| Layer | Responsibility | Integration rule |
|---|---|---|
| Android manager | App discovery, source selection, patch selection, progress, signing, export, settings | Zunop-owned package ID, icon, text, navigation, and release metadata |
| Patch orchestration | Validate input APK, select bundle, build execution plan, run patcher, collect diagnostics | Run off the main thread; preserve original APK; write output atomically |
| Patcher engine | Decode/inspect APK, resolve patch compatibility, apply bytecode/resource changes | Keep upstream API compatibility; isolate engine behind an interface |
| Patch bundles | Patch definitions, options, compatible package/version declarations | Import the official temporary mirror as a source snapshot; do not silently alter patches |
| Download providers | Resolve official app versions and download source APKs | Pluggable providers; verify package name, signer, version, and file hash |
| Signing/export | Sign patched APKs with a user-controlled keystore | Never upload signing keys; never log passwords; verify signature after signing |
| Companion services | GmsCore and any app-specific companion components | Separate Android package/build; do not merge into the Manager APK |
| Tooling | CLI, build tools, diagnostics, CI | Development/release tools, not bundled wholesale into the Android UI |

## 3. Source layout

The importer snapshots repositories under `upstream/github/<repository>` and the official temporary patch mirror under `upstream/gitlab/revanced-patches`. Original project layouts remain intact inside those directories. This avoids namespace collisions and makes source provenance auditable.

`SOURCES.lock.json` records the fetched commit SHA, source URL, upstream branch, import time, and detected license/copyright files. The importer uses shallow checkouts to avoid importing unrelated Git history; source files and nested submodules are included.

## 4. Integration sequence

1. Import and inventory every public repository in the ReVanced GitHub organization and the official patch mirror.
2. Read the actual Gradle module boundaries and dependency versions from the imported snapshots.
3. Build the upstream Manager unchanged as a baseline.
4. Create the Zunop product layer: application ID, icon, name, colors, onboarding, navigation, app/about screens, and update channel.
5. Connect patcher and patch bundle versions through an explicit compatibility matrix.
6. Add safe APK validation, cancellation, progress reporting, output verification, and signing.
7. Build GmsCore as a separately signed companion where needed.
8. Add CI builds, tests, provenance, SBOM/license review, and signed releases.

## 5. Safety and reliability

- Never overwrite the user's original APK.
- Reject truncated, malformed, or mismatched input packages before patching.
- Verify the target package and version against the selected patch set.
- Make signing opt-in and locally controlled; do not commit keystores or secrets.
- Keep network download providers replaceable and verify their output.
- Do not claim a patch was successful until the output APK passes structural and signature checks.
- Keep upstream source changes isolated and document each Zunop patch in a dated change log.

## 6. Non-goals for the first milestone

- Reproducing ReVanced visual assets or pretending to be an official ReVanced client.
- Bundling every server, bot, or website into the Android APK.
- Shipping pre-patched third-party copyrighted applications.
- Bypassing paid access controls or redistributing proprietary application binaries.
