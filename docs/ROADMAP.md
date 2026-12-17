# Roadmap

## Milestone 0 — reproducible source workspace
- [x] Verify the Zunop repository and main branch.
- [x] Inventory all public repositories returned by the ReVanced organization search.
- [x] Identify the official temporary patches mirror from the upstream status repository.
- [x] Add an importer that preserves source files and provenance.
- [x] Complete the first automated source import and review the generated source lock.
- [x] Create a separately branded Android Manager fork under android/manager.

## Milestone 1 — buildable baseline
- [ ] Build the imported Manager without Zunop changes.
- [ ] Build the patcher, CLI, and patches independently.
- [ ] Record JDK, Android SDK, Gradle, Kotlin, and SDK requirements.
- [ ] Verify companion GmsCore independently.
- [ ] Add CI smoke builds and unit tests.

## Milestone 2 — Zunop product identity
- [x] Change app name, application ID, launcher icon, splash, and deep links.
- [x] Replace upstream branding in user-facing surfaces with original Zunop assets.
- [ ] Build the dark-turquoise Zunop design system and navigation.
- [ ] Add About, licenses, update channel, and diagnostic screens.

## Milestone 3 — patch workflow
- [ ] Version-compatible patch catalogue and search/filter.
- [ ] APK inspection and package/version verification.
- [ ] Background patch execution with cancellation and progress.
- [ ] Output integrity checks and user-controlled signing.
- [ ] Clear logs and recoverable error states.

## Milestone 4 — release quality
- [ ] Automated tests and APK build.
- [ ] SBOM and per-component license report.
- [ ] Reproducible release notes and provenance.
- [ ] Signed APK release with signing secrets stored only in GitHub Actions secrets.

## Release gate

No APK is called ready until the app builds from this repository, the patch flow is tested on a legal test APK, signature verification passes, and the source/license inventory is complete.
