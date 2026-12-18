# Zunop component integration map

Zunop keeps the upstream source snapshots, compatibility references, app fork, and release tooling in one repository. It does **not** collapse every upstream repository into the Android APK. Each component is connected at the boundary where it is actually used.

## Android application

Path: `android/manager/`

This is the Zunop-branded Android application. It contains the Manager UI, APK selection and inspection flow, patch selection, download orchestration, progress/reporting, signing, installation handoff, settings, and update handling.

- Android namespace and application ID: `app.zunop.manager`
- Downloader host API namespace: `app.zunop.manager.downloader`
- Deep-link scheme: `zunop://`
- First Zunop app version: `0.1.0`
- UI foundation: upstream Material 3 Expressive components and motion, with Zunop's dark-turquoise design tokens and original icons.
- Manager self-updates: this repository's GitHub Releases, not the upstream Manager release channel.

The original Manager source remains separately preserved at `upstream/github/revanced-manager/`.

The `Build Zunop Android Manager` workflow produces a debug/test APK and checks its package ID, version label, application label, and APK signature before upload. The verified first build is version `0.1.0`; its APK uses the CI debug signing key and is not a public signed Release.

## Patching engine

The app's Gradle version catalog pins the exact dependencies declared by the imported Manager source:

| Component | Pinned version | Android dependency |
|---|---:|---|
| ReVanced Patcher | `22.0.2-dev.1` | `app.revanced:patcher-android` |
| ReVanced Library | `4.0.0` | `app.revanced:library-android` |

The tagged source snapshots are preserved under `upstream/compatibility/`. They are not renamed to Zunop packages: the Manager imports their published APIs and must remain compatible with their upstream ABI.

## Patch bundles

Current source mirror: `upstream/gitlab/revanced-patches/`

The Android Manager treats patches as a versioned patch bundle, not as source files compiled into the app. It can load remote or local patch bundles through its source-management system. The imported patch repository is therefore kept intact and versioned separately from the Android app release.

Zunop's original definitions are stored separately under `zunop-patches/` in the `app.zunop.patches` namespace. The build staging script copies them into the Gradle patch project immediately before compilation and sets the generated bundle metadata to **Zunop Patch Pack**. The current original manifest patch set contains App Branding, Large Screen Compatibility, App Orientation and Production Manifest. This isolation prevents scheduled upstream imports from overwriting Zunop work. Upstream-derived patch code and its original GPL-3.0 notices remain preserved and attributed; the combined bundle is not represented as wholly original Zunop code.

The integration workflow built the bundle, built and tested the CLI, created a small Android fixture APK, applied the `Change package name` patch, and confirmed that the output package became `app.zunop.patchfixture.repackaged`. Android APK signature verification passed for v1, v2 and v3. This confirms the CLI + patch-bundle + signing path on a repository-owned fixture; the complete Manager flow on target apps is still a separate validation item.

The default metadata/API source remains configurable in Manager settings. Zunop's Manager APK updater is independent of the patch API.

## Downloader API and providers

The `android/manager/api/` Gradle module is the host API contract for external downloader implementations. It is part of the Android Manager build and has its own Android namespace and package name.

Downloader providers are separate extension components. The source snapshots and downloader/template repositories are preserved in `upstream/github/`; they are not blindly merged into the main app package.

## CLI and developer tools

`upstream/github/revanced-cli/` is the standalone command-line patch runner. It is useful for desktop/CI automation, reproducible patch tests, and debugging. It is not required to be embedded inside the Android app because the Manager invokes the patching framework through its Android runtime integration.

The CLI source has its own dependency lock: ReVanced Patcher `22.0.0` and ReVanced Library `4.0.1`, while the Manager pins Patcher `22.0.2-dev.1` and Library `4.0.0`. These versions are component-specific and must not be silently unified.

CI builds the CLI with its upstream `build` task, runs the tests, verifies the shaded JAR contains the command entry point, and uploads the resulting JAR as `zunop-revanced-cli-jar`. The first build completed successfully and the resulting JAR reports `ReVanced CLI v6.0.0`; it remains an upstream CLI component, not yet a Zunop-rebranded command interface.

APK/resource tools such as Apktool, aapt2, ARSCLib, smali, multidexlib2, and jadb remain distinct tool/dependency projects. Their original package names, licenses, and upstream notices are preserved.

## GmsCore

`upstream/github/GmsCore/` is a separate Android companion project. It has its own application ID, manifest, signing identity, permissions, services, and release lifecycle. It must be built and distributed as a separate APK when a supported patched app requires it; merging it into the Manager APK would break Android package and installation boundaries.

The `Build Zunop GmsCore Companion` workflow sets `GRADLE_MICROG_VERSION_WITHOUT_GIT=1` because snapshots intentionally omit Git history. It builds only `:play-services-core:assembleMapboxUser` and `:play-services-core:assembleMapboxHuawei`, following the upstream release variant selection rather than generating every map/target combination. Both APKs must report package ID `app.revanced.android.gms` and versionCode `250932000`. Because the imported snapshot has no Git tags, the CI versionName is `v0.0.0.250932` (with `-hw` on the Huawei flavor). The User variant matches the default `gmsCoreVendorGroupId=app.revanced` patch option; the Huawei variant includes the Huawei-targeted resources. The ordinary CI outputs are unsigned. The separate `.github/workflows/release-zunop-gmscore.yml` workflow signs both with four dedicated GmsCore Actions secrets, checks the signatures, and publishes a separate GmsCore GitHub Release.

## API boundary

There are two separate update/data paths:

1. **Zunop Manager app releases** — `https://api.github.com/repos/mm2ultimatehub-rgb/Zunop/releases`. This endpoint is used only to update the Zunop Manager APK and show the Zunop app changelog.
2. **Patch and downloader metadata** — the configurable patch API source used by the Manager for patch bundles, patch history, announcements, and downloader metadata. This is deliberately separate from Zunop Manager self-updates.

The About screen uses local Zunop information and links to the Zunop repository; it no longer fetches upstream branding/contact content.

## Source integrity

- `SOURCES.lock.json` records the exact upstream commit for every imported source.
- Every imported source contains a `.zunop-source.json` marker.
- The two compatibility-tag snapshots are pinned separately from the default branch snapshots.
- Declared external Git submodule URLs and commits are recorded, not cloned blindly.
- Each component keeps its original license and copyright notices.
- Zunop product branding is original and does not reuse the upstream non-GPL ReVanced logo assets.

## Current build path

- Source inventory and sync: `tools/import-upstream.sh`
- Manager fork preparation: `tools/prepare-zunop-manager.py`
- Static Manager checks: `tools/verify-zunop-manager.py`
- Debug CI APK: `.github/workflows/build-zunop-android.yml`
- Manual signed APK release: `.github/workflows/release-zunop-android.yml`
- CLI source build and tests: `.github/workflows/build-zunop-cli.yml`
- Android patch bundle build: `.github/workflows/build-zunop-patches.yml`
- GmsCore companion APK build: `.github/workflows/build-zunop-gmscore.yml`
- Dedicated signed GmsCore release: `.github/workflows/release-zunop-gmscore.yml`
- Exact Patcher/Library tag source builds: `.github/workflows/build-zunop-engine-sources.yml`
- Toolchain and component versions: [COMPONENT_VERSIONS.md](COMPONENT_VERSIONS.md)
- CLI/RVP end-to-end compatibility check: `.github/workflows/test-zunop-patch-pipeline.yml`

A component is considered integrated only after its API/ABI and version compatibility are verified in a build. Merely having its source directory in this repository does not mean it is already linked into the Android runtime.
