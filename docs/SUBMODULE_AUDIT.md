# Upstream submodule audit

This document records the 23 submodule declarations preserved by the source importer. The entries are provenance references, not automatically vendored source code. No submodule content is initialized into this repository.

## Audit summary

- Declared references: 23 across four imported upstream snapshots.
- References with a recorded commit: 22.
- Declaration without a gitlink commit: 1.
- Initialized submodule contents: 0.
- License/redistribution clearance: not established by this inventory; manual review remains required.

## ReVanced documentation references

Source snapshot: upstream/github/revanced-documentation

| Path | Remote | Recorded commit | Status |
|---|---|---|---|
| repositories/revanced-manager | https://github.com/revanced/revanced-manager | bce12945193dc6012f49396032775b76bb5fa414 | not initialized |
| repositories/revanced-cli | https://github.com/revanced/revanced-cli | 5b9b3b57ab063a95236c17681508d17a52af85c7 | not initialized |
| repositories/revanced-patcher | https://github.com/revanced/revanced-patcher | 681458549d59105e6ce0e675c45f83de6757c11b | not initialized |

These projects also have separate source snapshots in the Zunop workspace. Before treating them as interchangeable, compare each recorded submodule commit with the corresponding SOURCES.lock.json commit.

## ReVanced Manager downloaders reference

Source snapshot: upstream/github/revanced-manager-downloaders

| Path | Remote | Recorded commit | Status |
|---|---|---|---|
| arsclib | https://github.com/REAndroid/ARSCLib | none | declaration only; no gitlink in the imported upstream commit |

The imported upstream commit contains a .gitmodules declaration for ARSCLib but its Git tree has no arsclib gitlink entry. It therefore does not identify a pinned commit to import. Do not guess a branch tip or silently vendor a replacement.

## AAPT2 Android platform references

Source snapshot: upstream/github/aapt2

All 18 references below have recorded commit IDs but are not initialized.

| Path | Remote | Recorded commit |
|---|---|---|
| submodules/expat | https://android.googlesource.com/platform/external/expat | 20fd404393d65d2aff6dbc79dcbf4da6e68cabb2 |
| submodules/fmtlib | https://android.googlesource.com/platform/external/fmtlib | c230d4f0a5a7058a6f0468cd384200ba2ed2d8c6 |
| submodules/boringssl | https://android.googlesource.com/platform/external/boringssl | 2a7146e5d8c55fb53d31f66f8e1351baa3fb0d4e |
| submodules/incremental_delivery | https://android.googlesource.com/platform/system/incremental_delivery | d5b8d81edc4a1e5a1995e1e4858cb1b340080137 |
| submodules/libbase | https://android.googlesource.com/platform/system/libbase | 328768fabb054387ad7f64c984d4afcea70d25c9 |
| submodules/libpng | https://android.googlesource.com/platform/external/libpng | 3f98a222b00621de0815c70bcbee9f3d19434359 |
| submodules/pcre | https://android.googlesource.com/platform/external/pcre | 06781197cc1b93713b9c07aebc75d9790d2d4d76 |
| submodules/protobuf | https://android.googlesource.com/platform/external/protobuf | 5b489930dd17777ea9173840faba912c2db1748a |
| submodules/logging | https://android.googlesource.com/platform/system/logging | 153a153f1fccc0cc6b96766d1557518303aebd5e |
| submodules/selinux | https://android.googlesource.com/platform/external/selinux | 0496d8248e0cb20d6512387f109f41f37f68f6e1 |
| submodules/core | https://android.googlesource.com/platform/system/core | 90e4908e776d2be9b26b87af649e63e4208cf085 |
| submodules/base | https://android.googlesource.com/platform/frameworks/base | 723419df1a0769b63587722a8a0a0980f454ffd2 |
| submodules/libziparchive | https://android.googlesource.com/platform/system/libziparchive | b1d0c47e59e1a59b79f38ed0cbb94191cbf37416 |
| submodules/soong | https://android.googlesource.com/platform/build/soong | 050e044df577a106757e9df904535bde9e6f83ce |
| submodules/unwinding | https://android.googlesource.com/platform/system/unwinding | 540353061e864599723d4a838d503b80ecdf61ed |
| submodules/jsoncpp | https://android.googlesource.com/platform/external/jsoncpp | 4d823700a3d9c5727a039d65587ca99519f32de2 |
| submodules/googletest | https://android.googlesource.com/platform/external/googletest | b9640af0b0a5b0e94bbef3f584763be6926b1ce3 |
| submodules/native | https://android.googlesource.com/platform/frameworks/native | 55c639d4b83235438ae431c76ffcb6e49be34f75 |

These are AOSP-hosted source references. Their individual license notices and any required notices must be reviewed from the exact pinned revisions before redistribution. A source pointer is not permission to redistribute the source or resulting binaries.

## Branding font reference

Source snapshot: upstream/github/revanced-branding

| Path | Remote | Recorded commit | Status |
|---|---|---|---|
| assets/revanced-typeface/manrope | https://github.com/sharanda/manrope.git | ffa0fdf363527c9993b8836cce48cd12bd2b81ba | not initialized |

Review the exact font license and attribution requirements before copying font files into a shipped build.

## Remaining review gates

1. Verify remote availability of all 22 pinned commits, including the 18 AOSP-hosted references.
2. Review license files and required notices at those exact commits.
3. Determine which references are actually needed by a shipped Zunop component.
4. Import only required content, at the recorded commit, after license and provenance review.
5. Resolve or explicitly remove the orphaned ARSCLib declaration; do not invent a commit pin.
