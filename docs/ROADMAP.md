# Roadmap

## Milestone 0 — reproducible source workspace
- [x] Verify the Zunop repository and main branch.
- [x] Inventory all public repositories returned by the ReVanced organization search.
- [x] Identify the official temporary patches mirror from the upstream status repository.
- [x] Add an importer that preserves source files and provenance.
- [x] Complete the first automated source import and review the generated source lock.
- [x] Create a separately branded Android Manager fork under android/manager.
- [x] Preserve compatibility-tag source snapshots and external submodule references.

## Milestone 1 — buildable baseline
- [ ] Build the unmodified upstream Manager as a separate baseline.
- [x] Build the Zunop Android Manager debug APK in CI.
- [x] Build the standalone ReVanced CLI and run its Gradle tests in CI.
- [x] Build and verify the curated GmsCore User/Huawei companion APK artifacts with package-ID and version-code checks.
- [x] Record the core toolchain: JDK 17, Android SDK/compile SDK 36, Gradle 9.4.0, Kotlin 2.3.21 for the Manager.
- [x] Add CI smoke builds and static source/migration checks.

## Milestone 2 — Zunop product identity
- [x] Change app name, application ID, launcher icon, splash, and deep links.
- [x] Replace upstream branding in user-facing surfaces with original Zunop assets.
- [x] Apply Zunop dark-turquoise design tokens while retaining Material 3 Expressive components and motion.
- [x] Give the Manager its own About metadata and GitHub Releases update channel.
- [x] Keep the inherited open-source license information accessible.
- [x] Add a Zunop-owned About/support surface with local device diagnostics and an explicit copy action.

## Milestone 3 — patch workflow
- [ ] Validate the full Manager patch workflow against a legally obtained user APK.
- [x] Run the CLI patch smoke test against the repository-owned Android fixture: apply Change package name, verify the resulting application ID, and validate APK signatures.
- [x] Add CI-run JUnit regression tests for universal patches, package matching, exact version restrictions, and scoped bundle filtering.
- [ ] Validate patch catalogue behavior against live release metadata and supported app versions.
- [x] Add an isolated Zunop-owned patch source layer with four opt-in manifest patches and a metadata-branded combined bundle.
- [x] Compile and fixture-verify all four Zunop-owned patches in CI; apply them alongside upstream patches and verify the resulting APK.
- [ ] Test the Manager import path on a physical device.
- [ ] Test background patch execution, cancellation, progress, and recoverable errors.
- [x] Verify patched fixture APK package identity and v1/v2/v3 signature integrity after signing.
- [x] Add the Apps-screen APK finder and a Zunop-host-compatible APKMirror downloader module, including split-bundle merging and safe ZIP extraction.
- [ ] Test APK Finder import and actual APK download/patch flow on a physical Android device; review additional downloader providers separately.
- [x] Preserve WorkManager cancellation semantics, release the patch wake lock on all exit paths, use an atomic thread-safe worker-input handoff, and report accurate/indeterminate downloader byte progress.

## Milestone 4 — release quality
- [x] Automated Android debug build, package/version checks, and debug signature verification.
- [x] CLI build and tests in CI.
- [x] Add a manual signed Android Release workflow with keystore secrets kept in GitHub Actions.
- [x] Smoke-test the Gradle Release signing path using a disposable CI-only BKS/JKS-compatible test key and verify the output APK certificate.
- [ ] Configure and verify the private release keystore secrets, then publish the first signed APK.
- [x] Generate an SPDX 2.3 source-snapshot SBOM, SHA-256 inventory of license/notice files, and a submodule-reference report; CI reconciles all 50 source snapshots and 23 declared submodule references.
- [x] Generate an SPDX 2.3 SBOM and AboutLibraries compliance report for the Android Manager Release dependency set in CI.
- [ ] Generate equivalent resolved dependency SBOMs for GmsCore and the separately distributed APK Finder module; complete manual per-component license/redistribution review.
- [x] Inventory and classify all 23 submodule declarations; document 22 recorded commit pins and the one ARSCLib declaration with no gitlink commit in docs/SUBMODULE_AUDIT.md.
- [ ] Verify remote availability and license terms for the 22 pinned references, determine which are needed by shipped components, and resolve the orphaned ARSCLib declaration.
- [ ] Add reproducible release notes and source provenance to public releases.
- [x] Complete the curated GmsCore companion artifact and package-ID verification.
- [x] Document GmsCore signing/distribution requirements.
- [ ] Configure a dedicated stable GmsCore signing key before publishing companion APKs.

## Release gate

The debug APK is for testing only. A public release is not ready until the private release key is configured, the signed APK passes identity/signature checks, and the patch workflow has been tested on a legal test APK. Source presence or a successful compile alone does not mean every upstream component has been functionally integrated.
