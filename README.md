# Zunop

**An independent, open-source Android patching workspace.**

Zunop is being built as a branded Android manager and a single, traceable source workspace for the upstream components it depends on. It is not an official ReVanced product and is not affiliated with ReVanced, Google, YouTube, or microG.

> **Bootstrap status:** repository structure and upstream importer are being established. The upstream source snapshot is populated by the GitHub Actions workflow after this bootstrap commit. Until that workflow completes, the `upstream/` folders are not yet present.

## Project goals

- A standalone Android app branded **Zunop**, with its own application ID, icon, navigation, settings, and release process.
- A modular patching engine based on compatible open-source components.
- A patch catalogue with package/version compatibility checks and clear patch descriptions.
- Safe APK workflow: inspect, select patches, patch, verify output, sign with a user-controlled key, and export.
- Optional companion services kept separate from the manager app where Android package boundaries require it.
- A single repository containing source snapshots, provenance, notices, build guidance, and Zunop-owned code.

## Repository layout

```text
Zunop/
├── android/manager/             # Zunop-branded Android Manager fork
├── branding/                    # Original Zunop identity and assets
├── docs/                        # Architecture, source inventory, roadmap
├── licenses/                    # Aggregated licensing guidance and notices
├── tools/                       # Reproducible source import utilities
├── upstream/
│   ├── github/                  # Snapshots of public ReVanced GitHub repositories
│   └── gitlab/                  # Official temporary GitLab mirror(s)
├── SOURCES.lock.json            # Exact imported commits and detected license files
└── .github/workflows/           # Source import and CI automation
```

Each upstream project is kept in its own directory. Its original license, copyright notices, README, and source files are retained. Zunop-specific changes must be clearly marked in the changed files and tracked in the source lock.

## First setup

1. Open **Actions → Import upstream source snapshots** and check the first run. The workflow is also started by the bootstrap commit and runs weekly.
2. Confirm that `SOURCES.lock.json` lists each upstream repository and the exact commit imported.
3. Review `docs/UPSTREAM_CATALOG.md` and `licenses/README.md` before redistributing any build.
4. The first Zunop Android Manager fork is now in android/manager. The first build and engine integration are being validated; this repository is not yet a ready-to-install APK.

## Legal and attribution

This is a source aggregation workspace, not a relicensing of upstream projects. Licenses differ by component. Do not assume that one license applies to the entire tree. See [Licensing](licenses/README.md) and [Upstream catalog](docs/UPSTREAM_CATALOG.md). Zunop uses its own name and original branding; upstream logos and marks are not used as Zunop product branding.

## Development

- Import sources: `bash tools/import-upstream.sh`
- Source list: `tools/upstream-sources.tsv`
- Architecture: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)
- Component integration: [docs/COMPONENT_INTEGRATION.md](docs/COMPONENT_INTEGRATION.md)
- Roadmap: [docs/ROADMAP.md](docs/ROADMAP.md)
- Brand rules: [branding/IDENTITY.md](branding/IDENTITY.md)

---

**Zunop** — your Android, your control.
