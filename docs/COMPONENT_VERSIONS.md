# Zunop component versions and build matrix

This file records the versions from the imported source snapshots and the first verified Zunop build outputs. It is intentionally explicit because the Manager, CLI, and patch bundle currently pin different Patcher/Library versions.

## Product builds

| Component | Version | Build / verification | Output |
|---|---:|---|---|
| Zunop Android Manager | 0.1.0 | :app:assembleDebug; package, version, label and APK signature verified in CI | zunop-0.1.0.apk (debug-signed CI artifact) |
| ReVanced CLI source component | 6.0.0 | Gradle build, tests, executable JAR entry-point check and runtime --version | revanced-cli-6.0.0-all.jar |
| ReVanced Android patch bundle | 6.1.0 | :patches:buildAndroid; CLI parses bundle, applies Change package name to Android fixture, verifies output package and v1/v2/v3 signatures | patches-6.1.0.rvp |
| ReVanced GmsCore companion | upstream base 25.09.32 | Separate MapboxUser and MapboxHuawei variants; package ID and versionCode 250932000 verified; both variants also pass an ephemeral-JKS sign/`apksigner verify` smoke test. Uploaded originals remain unsigned CI artifacts. | app.revanced.android.gms-250932000-user.apk and -hw.apk (unsigned CI artifacts) |

The Manager APK, CLI JAR, patch bundle, Patcher source, and Library source have all completed their independent CI builds successfully. GmsCore CI run 6 additionally signed temporary copies of both supported variants with an ephemeral key and verified their signatures; the uploaded originals remain unsigned and are not suitable for distribution. The patch-pipeline CI also applied a real package-name patch to a repository-owned Android fixture and verified the patched package ID and v1/v2/v3 signatures. A full GmsCore matrix build also succeeded; the improved workflow now builds only the two non-root companion variants used by ReVanced's release pipeline.

## Patcher and Library version matrix

| Consumer | Patcher | Library | Why |
|---|---:|---:|---|
| Zunop Manager | 22.0.2-dev.1 | 4.0.0 | Exact versions read from the Manager's Gradle version catalog |
| ReVanced CLI | 22.0.0 | 4.0.1 | Exact versions declared by the CLI source snapshot |
| ReVanced Patches | 22.0.0 | versioned through its patch Gradle plugin | Exact patcher dependency declared in the patch bundle catalog |
| ReVanced Library source | its own Patcher 22.0.0 dependency | 4.0.0 source | Exact compatibility snapshot; build it using its own repository metadata |

Do not overwrite these versions with a single global property. A successful Manager build does not prove the CLI or patch-bundle ABI is interchangeable with the Manager's Patcher/Library pair.

## Exact source snapshots

| Component | Source revision | Snapshot path |
|---|---|---|
| Manager | 2a88257b71d35c9f141907ffea67c87e51bbb0db | upstream/github/revanced-manager |
| Patcher tag v22.0.2-dev.1 | d7f12ab77c205f9223169393714e751c85ad5e76 | upstream/compatibility/revanced-patcher-v22.0.2-dev.1 |
| Library tag v4.0.0 | 299c63399c77f207291042a1abc3ba55374a2c64 | upstream/compatibility/revanced-library-v4.0.0 |
| CLI | 30faac46c75efc620c4f5f10f38bc0bbf1c18319 | upstream/github/revanced-cli |
| GmsCore | 776a8fb7a3887fdee24df854b673dc79df5c9da7 | upstream/github/GmsCore |
| Patches mirror | 015fe10a23ea5b919a3fda6e7da2c176517ae75d | upstream/gitlab/revanced-patches |

The definitive source list is SOURCES.lock.json; these rows are a concise view of the build-critical repositories.

## Toolchain requirements captured from source

| Component | JDK | Gradle wrapper | Android build target |
|---|---:|---:|---|
| Manager | 17 | 9.4.0 | compile SDK 36.1; Android build tools 36.0.0; CMake 3.22.1 |
| CLI | 17 | 9.3.1 | JVM command-line application |
| Patcher source | 17 | 9.3.1 | Android/Kotlin Multiplatform library; compile SDK 36 |
| Library source | 17 | 9.3.1 | Android/Kotlin Multiplatform library; compile SDK 36 |
| Patches bundle | 17 | 9.3.1 | Android patch payload; compile toolchain comes from its Gradle plugin |
| GmsCore | 17 | 8.11.1 | compile SDK 35; build tools 34.0.0 |

## GmsCore source version note

The imported GmsCore root build derives app version metadata from Git tags and commit history. Zunop source snapshots deliberately omit the Git metadata directory; its CI workflow sets GRADLE_MICROG_VERSION_WITHOUT_GIT=1, matching upstream CI. The source declares base GMS version 25.09.32 and versionCode 250932000. Without Git tags, the build emits versionName v0.0.0.250932 (with -hw on the Huawei flavor). The MapboxUser variant uses package ID app.revanced.android.gms and is intended for non-root installs; MapboxHuawei uses the Huawei-targeted resources. CI artifacts are unsigned and are not public releases.

## Release state

- The Manager 0.1.0 APK produced so far is debug-signed for testing.
- The CLI JAR and RVP patch bundle are source build artifacts, not Android apps.
- A signed public Manager release requires the four repository Actions secrets documented in RELEASING.md.
- GmsCore remains a separate APK family. Its CI APKs are unsigned and require a dedicated GmsCore signing identity before public distribution.
