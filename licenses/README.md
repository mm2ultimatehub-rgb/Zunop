# Licensing and attribution policy

Zunop is a source aggregation workspace. It contains or will contain projects with **different upstream licenses**. There is no blanket license for the whole tree unless a later legal review establishes one.

## Required handling

1. Preserve every upstream `LICENSE`, `COPYING`, NOTICE, copyright header, and attribution file.
2. Keep each upstream project in its own directory. Do not remove its license when changing package names, branding, or code.
3. Record exact upstream URL, commit SHA, import date, and detected license files in `SOURCES.lock.json`.
4. Mark Zunop modifications in source files and document them in `docs/CHANGELOG.md` or a component-specific changelog.
5. Before redistributing a combined binary, generate a license/SBOM report for the exact dependencies shipped in that binary. A source snapshot is not automatically a runtime dependency.
6. Do not copy ReVanced logos, brand assets, or official product identity into Zunop user-facing screens. Keep upstream assets only when needed to preserve the source snapshot and its license.

## Known license examples from inspected upstream files

- ReVanced Manager: GNU General Public License v3 (GPL-3.0).
- ReVanced Patcher: GNU General Public License v3 (GPL-3.0).
- ReVanced CLI: GNU General Public License v3 (GPL-3.0).
- ReVanced Manager downloaders: GNU General Public License v3 (GPL-3.0).
- ReVanced Library: GNU General Public License v3 (GPL-3.0).
- ReVanced GmsCore: Apache License 2.0 (its README describes the project as a fork of microG GmsCore).

These are examples verified from the corresponding source repositories; they are not a complete license determination for every imported file or transitive dependency. Consult the actual license file inside each source folder.

## Licensing review is a release blocker

A missing, conflicting, or unclear license must be reviewed before the relevant code is redistributed. Never infer a license from a repository name, programming language, or neighboring project.
## Automated source inventory

Run **Actions → Generate Zunop Source SBOM and License Report** to produce an SPDX 2.3 inventory for the imported source snapshots, a SHA-256 list of recognized license/notice files, and the exact 23 declared submodule references. The output is uploaded as the `zunop-source-sbom-license-report` workflow artifact. The SPDX packages intentionally use `NOASSERTION` for license conclusions; files without SPDX identifiers and all unclear or conflicting terms require manual review. This is a source inventory, not a runtime dependency SBOM for the shipped APKs, and it does not grant redistribution rights.
