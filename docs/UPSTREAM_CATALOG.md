# Upstream repository catalog

Inventory captured from the public **ReVanced** GitHub organization on 17 December 2026, plus the project's own temporary official patches mirror. The GitHub organization query returned **47 repositories**. The complete import list is machine-readable in [`tools/upstream-sources.tsv`](../tools/upstream-sources.tsv). Two extra compatibility snapshots are pinned to the dependency tags used by the imported Manager source, so the current source branches and the exact build inputs are both preserved.

## Primary Android patching stack

- `ReVanced/revanced-manager` — Android Manager UI and orchestration.
- `ReVanced/revanced-patcher` — APK patching framework.
- `ReVanced/revanced-cli` — command-line runner for the patcher.
- `ReVanced/revanced-library` — shared patcher/runtime support code.
- `ReVanced/revanced-manager-downloaders` — Manager downloader provider implementations.
- `ReVanced/revanced-patches` (GitLab mirror) — current patch bundle source.

## Exact dependency compatibility snapshots

The imported Manager's version catalog sets `revanced-patcher = 22.0.2-dev.1` and `revanced-library = 4.0.0`. The source import therefore preserves those exact tags in addition to the default branches:

- [Patcher v22.0.2-dev.1](https://github.com/ReVanced/revanced-patcher/tree/v22.0.2-dev.1) — source commit `d7f12ab77c205f9223169393714e751c85ad5e76`.
- [Library v4.0.0](https://github.com/ReVanced/revanced-library/tree/v4.0.0) — source commit `299c63399c77f207291042a1abc3ba55374a2c64`.

This prevents a later build from accidentally compiling the Manager against an incompatible patcher/library branch head.

## Companion and Android tooling

- `ReVanced/GmsCore` — companion implementation for patched apps; kept as a separate Android project.
- `ReVanced/Apktool`, `ReVanced/aapt2`, `ReVanced/ARSCLib`, `ReVanced/smali`, `ReVanced/multidexlib2`, `ReVanced/jadb` — APK/resource/bytecode and device tooling.
- `ReVanced/protobuf-gradle-plugin`, `ReVanced/gradle-semantic-release-plugin`, `ReVanced/revanced-patches-gradle-plugin`, `ReVanced/multi-semantic-release-action` — build and release tooling.
- `ReVanced/librespot-java` and `ReVanced/revanced-jadx-plugin` — supporting projects.

## APIs, web, docs, and infrastructure

The import list also includes the public API, metadata and release services; website and web manager; documentation; branding reference assets; downloader templates; shared GitHub configuration; status, security, community, bot, workflow, and infrastructure repositories.

## Archived repositories

Archived projects are imported as **historical reference snapshots**, not assumed to be current runtime dependencies. In particular, `revanced-integrations`, old API services, old polling/release services, the previous Discord bot, CDN action, and the old watch-history utility are marked archived upstream. They must not be wired into the app without a separate compatibility review.

## Patches mirror status

The GitHub repository `ReVanced/where-is-revanced-patches` identifies the temporary official mirror at [gitlab.com/ReVanced/revanced-patches](https://gitlab.com/ReVanced/revanced-patches). The GitHub repository reports a DMCA takedown process and points contributors to that mirror. Zunop therefore imports the GitLab source rather than an unofficial fork or a stale third-party copy.

## Submodule references

The importer preserves each source repository's `.gitmodules` file and records declared submodule URLs and commit pointers in `.zunop-source.json`. It does not automatically clone submodule contents. This is deliberate: the first attempt showed that one upstream branding submodule points to an inaccessible external repository. External submodules are separate sources and must be checked for availability and licensing before they are included.

## How to verify an imported snapshot

Open `SOURCES.lock.json` and compare each source's recorded URL and commit SHA with the upstream repository. Each imported directory contains a `.zunop-source.json` provenance marker. Original upstream license files and copyright notices are preserved with the source.
