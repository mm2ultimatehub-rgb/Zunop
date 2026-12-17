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

The importer snapshots repositories under `upstream/github/<repository>`, the official temporary patch mirror under `upstream/gitlab/revanced-patches`, and exact tagged compatibility snapshots under `upstream/compatibility/`. Original tracked project files remain in their own directories. This avoids namespace collisions and makes source provenance auditable.

`SOURCES.lock.json` records each fetched commit SHA, source URL, upstream branch/ref, import status, and the count of declared Git submodules. Each imported source directory contains a `.zunop-source.json` file with its exact provenance and any declared submodule references.

Source checkouts are shallow so unrelated Git history is not copied. The importer does **not** recursively clone Git submodules. A public upstream repository can declare a submodule pointing to a private, removed, or unrelated repository; one such inaccessible submodule stopped the first import attempt. Zunop therefore preserves each source's `.gitmodules` and gitlink metadata and records the submodule URL/commit separately. These external submodule contents are not represented as imported source until their access and license are independently verified.

## 4. Integration sequence

1. Import and inventory every public repository in the ReVanced GitHub organization and the official temporary patch mirror.
2. Review each source's license and any external submodule pointers.
3. Read the actual Gradle module boundaries and dependency versions from the imported snapshots.
4. Build the upstream Manager unchanged as a baseline, resolving its patcher and library from the matching tagged sources.
5. Create the Zunop product layer: application ID, icon, name, colors, onboarding, navigation, app/about screens, and update channel.
6. Connect patcher and patch bundle versions through an explicit compatibility matrix.
7. Add safe APK validation, cancellation, progress reporting, output verification, and signing.
8. Build GmsCore as a separately signed companion where needed.
9. Add CI builds, tests, provenance, SBOM/license review, and signed releases.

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
