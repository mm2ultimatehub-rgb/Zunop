# Zunop

**An independent, open-source Android patching workspace.**

Zunop is a branded Android Manager and a traceable source workspace for the open-source components it uses. It is not an official ReVanced product and is not affiliated with ReVanced, Google, YouTube, or microG.

## Current build status

- **Android Manager:** the Zunop fork builds successfully as a debug APK, version `0.1.0`, package `app.zunop.manager`. CI checks its package name, version, app label, and APK signature. The About screen now uses Zunop-owned project/support links and provides a device diagnostic report that is copied only on user action.
- **ReVanced CLI:** the standalone CLI builds and its Gradle tests pass. CI produces a runnable all-in-one JAR for desktop/CI use.
- **GmsCore:** the focused `MapboxUser` and `MapboxHuawei` companion builds both pass. Both APKs report package ID `app.revanced.android.gms` and version code `250932000`. CI uploads unsigned build artifacts and smoke-tests signing on temporary copies with an ephemeral key; public distribution still requires a dedicated, persistent GmsCore key.
- **APK Finder:** the Apps screen has YouTube, YouTube Music, YouTube Studio, YouTube Kids and other quick picks, plus free-text/package search for Google Play and APKMirror. A separate Zunop-compatible APKMirror downloader module (`app.zunop.manager.downloaders`) builds and passes package/version/signature checks in [GitHub Actions run 3](https://github.com/mm2ultimatehub-rgb/Zunop/actions/runs/50219309895). The plugin artifact is debug-signed for testing; real-device import/download/patch testing is still pending.
- **Zunop Patch Pack:** the repository has a separate original patch source layer with four opt-in manifest patches: app branding, large-screen declarations, launcher orientation, and production debug/test flags. The imported compatibility patches and their original license notices remain separate. The expanded [CI fixture pipeline](https://github.com/mm2ultimatehub-rgb/Zunop/actions/runs/50285948548) passed: all four Zunop-owned patches were compiled, compatibility-checked, and exercised with upstream patches on a repository-owned legal fixture APK. Physical-device Manager import and real user APK testing remain pending.
- **Release signing smoke test:** passed in [GitHub Actions](https://github.com/mm2ultimatehub-rgb/Zunop/actions/runs/50114610740) using a disposable CI-only key; the produced Release APK was verified and the key was deleted.
- **Patch smoke test:** passed in [GitHub Actions](https://github.com/mm2ultimatehub-rgb/Zunop/actions/runs/50116395702); CLI applied a package-name patch to the repository-owned fixture APK and verified the resulting application ID and APK signatures.
- **Latest Android debug build:** [run 50330179514](https://github.com/mm2ultimatehub-rgb/Zunop/actions/runs/50330179514) completed successfully. The CI patch compatibility JUnit tests passed, then the APK built and passed package identity and signature checks. Download the `zunop-debug-apk` artifact from that run (APK SHA-256: `42f4e4b5171073b380fd841d11a8a9653e01e824659d578d0bf2d3b04bfe786d`). This is a debug/test APK, not a public release; the artifact expires 2027-01-01.
- **Source SBOM/license inventory:** [run 50327623573](https://github.com/mm2ultimatehub-rgb/Zunop/actions/runs/50327623573) successfully generated an SPDX 2.3 source inventory and license/submodule report for all 50 imported snapshots and reconciled all 23 recorded submodule references. Download `zunop-source-sbom-license-report` from the run artifacts. The 23-reference breakdown, including the one declaration without a gitlink commit, is documented in [docs/SUBMODULE_AUDIT.md](docs/SUBMODULE_AUDIT.md). This source inventory does not replace manual legal review.
- **Manager release dependency SBOM/license report:** [run 50330178983](https://github.com/mm2ultimatehub-rgb/Zunop/actions/runs/50330178983) successfully exported the Android Manager Release dependency inventory, generated an SPDX 2.3 dependency SBOM, and uploaded the `zunop-manager-runtime-license-report` artifact. This covers the Manager's Gradle Release dependency set; native/non-Maven dependencies, GmsCore, APK Finder distribution, and manual license/redistribution review remain separate.
- **Release signing smoke test:** [run 50330179057](https://github.com/mm2ultimatehub-rgb/Zunop/actions/runs/50330179057) successfully built the Release variant, verified package/version identity and signature, and removed its temporary CI-only key. This validates the signing path but does not use the private production keystore.
- **Public signed Android release:** not published yet. The debug APK is test-only and uses the Android debug signing key. A public release requires the private JKS signing secrets listed in [Android Manager build instructions](android/manager/README.md).

The latest successful Android Manager debug build is [run 50329041670](https://github.com/mm2ultimatehub-rgb/Zunop/actions/runs/50330179514). The latest CLI artifact is available from [its build run](https://github.com/mm2ultimatehub-rgb/Zunop/actions/runs/50107571592). The curated GmsCore User/Huawei build and temporary signing smoke test passed in [run 6](https://github.com/mm2ultimatehub-rgb/Zunop/actions/runs/50126919805); the uploaded APKs remain unsigned and are for build inspection only. The complete CLI/RVP fixture smoke test passed in [run 50116395702](https://github.com/mm2ultimatehub-rgb/Zunop/actions/runs/50116395702).

## Source workspace

The source importer has populated 50 snapshots: 47 public GitHub repositories from the ReVanced organization, the official temporary GitLab patches mirror, and two tagged compatibility snapshots for the Manager's Patcher and Library dependencies.

Twenty-three upstream Git submodule references are recorded with their URLs and commit pointers. Their contents are not cloned automatically: private, unavailable, or separately licensed submodules must be reviewed before inclusion.

## Project goals

- A standalone Android app branded **Zunop**, with its own application ID, icon, navigation, settings, and release process.
- A modular patching engine based on compatible open-source components.
- A patch catalogue with package/version compatibility checks and clear patch descriptions.
- A safe APK workflow: inspect, select patches, patch, verify output, sign with a user-controlled key, and export.
- Companion services kept separate where Android package boundaries require it.
- A single repository containing source snapshots, provenance, notices, build guidance, and Zunop-owned code.

## Repository layout

```text
Zunop/
├── android/manager/             # Zunop-branded Android Manager fork
├── branding/                    # Original Zunop identity and assets
├── zunop-patches/               # Original Zunop-owned patch definitions
├── docs/                        # Architecture, source inventory, roadmap
├── licenses/                    # Aggregated licensing guidance and notices
├── tools/                       # Reproducible source import and verification
├── upstream/
│   ├── compatibility/            # Pinned versions used by the Manager
│   ├── github/                  # Snapshots of public ReVanced GitHub repositories
│   └── gitlab/                  # Official temporary patches mirror
├── SOURCES.lock.json            # Exact imported commits and detected license files
└── .github/workflows/           # Import, verification, build, and release CI
```

Each upstream project is kept in its own directory. Original licenses, copyright notices, README files, and source files are retained. Zunop-specific changes must be clearly marked and tracked.

## First setup

1. Review [the upstream catalog](docs/UPSTREAM_CATALOG.md) and [licensing policy](licenses/README.md).
2. Open **Actions → Import upstream source snapshots** to refresh the source tree (also runs weekly).
3. Use **Actions → Build Zunop Android Manager** to create a debug APK for testing.
4. Configure the private JKS signing secrets before dispatching **Actions → Release Zunop Android Manager**.

## Legal and attribution

This is a source aggregation workspace, not a relicensing of upstream projects. Licenses differ by component; do not assume one license applies to the entire tree. See [Licensing](licenses/README.md) and [Upstream catalog](docs/UPSTREAM_CATALOG.md). Zunop uses original branding and does not reuse the upstream non-GPL ReVanced logo assets as Zunop product branding.

## Development

- Import sources: `bash tools/import-upstream.sh`
- Verify the Android fork: `python3 tools/verify-zunop-manager.py`
- Source list: `tools/upstream-sources.tsv`
- Architecture: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)
- Component integration: [docs/COMPONENT_INTEGRATION.md](docs/COMPONENT_INTEGRATION.md)
- Component versions: [docs/COMPONENT_VERSIONS.md](docs/COMPONENT_VERSIONS.md)
- Signed releases: [docs/RELEASING.md](docs/RELEASING.md)
- Patch pipeline: [docs/USING_ZUNOP.md](docs/USING_ZUNOP.md)
- Roadmap: [docs/ROADMAP.md](docs/ROADMAP.md)
- Brand rules: [branding/IDENTITY.md](branding/IDENTITY.md)

---

**Zunop** — your Android, your control.
