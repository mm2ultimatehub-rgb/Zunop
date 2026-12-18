# Using the Zunop Android Manager

## Install the test build

The first verified Android artifact is Zunop 0.1.0. It was built in GitHub Actions and passed the app identity and APK signature checks.

This file is a **debug-signed CI test build**, not a public signed Release. For a public Release, use the manual workflow described in RELEASING.md after the signing secrets are configured.

## Add the locally built patch bundle

The repository CI produces a combined RVP bundle named patches-6.1.0.rvp. Its bundle metadata is branded Zunop Patch Pack; the filename version still follows the imported patch project version. The manual signed Zunop Release workflow attaches this file beside the APK once a public release is published. Until then, it can be downloaded from the `zunop-patch-bundle` or `zunop-verified-patch-pipeline` GitHub Actions artifacts. The Manager supports local patch bundle imports through its source manager.

1. Open Zunop.
2. On the home dashboard, switch from Apps to Patches.
3. Tap the Add patches floating action button.
4. Select Select from storage.
5. Choose the patches-6.1.0.rvp file.
6. Wait for the bundle to be imported. It should appear as a separate patch source and its patches become available to the selector.

The app's local patch source implementation copies the selected binary file into its internal patch-bundle store and loads it with the PatchBundle reader. The original API patch source remains separate; importing this RVP adds a local source rather than replacing the configured API.

## Zunop-owned patch catalogue

The combined bundle is branded **Zunop Patch Pack** and keeps the upstream-derived compatibility patches alongside a separate set of original Zunop patches. The current Zunop additions are:

- **Zunop App Branding** — changes the Android app label and launcher labels; default display name is Zunop. It keeps the package ID unchanged.
- **Zunop Large Screen Compatibility** — adds large/xlarge screen declarations. It does not redesign the app UI for tablets.
- **Zunop App Orientation** — changes the launcher activity orientation to system default, portrait, landscape or follow sensor.
- **Zunop Production Manifest** — clears the manifest's debuggable and test-only flags. This does not sign the APK or change the signing certificate.

These patches are opt-in. Review each patch description and option before selecting it. Do not assume that the large-screen declaration makes an old phone layout fully responsive.

Original patch sources live in `zunop-patches/`, outside the imported upstream mirror. CI stages them into the bundle immediately before build, so the scheduled upstream importer cannot overwrite them. Upstream-derived source and GPL-3.0 notices remain preserved under `upstream/gitlab/revanced-patches/`.

## Find APKs for apps such as YouTube Music

The **Apps** screen now has a **Find APK online** entry. It includes quick picks for YouTube, YouTube Music, YouTube Studio, YouTube Kids, Spotify, Telegram, Instagram and Chrome. You can also type any app name or Android package name.

- **Google Play** opens the official Play Store listing/search when available.
- **APKMirror** opens an APKMirror search. Check the developer, exact package ID, version, architecture and variant before downloading. Avoid advertisements and fake download buttons.
- For a suggested app, **Continue in Zunop** opens that package in the app-source selector. When the APK Finder downloader is available, choose **APKMirror** there to search/download the package inside Zunop.
- After downloading an APK in the browser, return to Zunop and use **Select from storage** to choose that APK for patching.

The online finder is a search/source launcher, not a promise that every app has a compatible patch. The patch catalogue still decides which patches are available for a package and version.

## Use the built-in APKMirror downloader
The first verified plugin build is available as the `zunop-apk-finder-apk` artifact from [GitHub Actions run 3](https://github.com/mm2ultimatehub-rgb/Zunop/actions/runs/50219309895). It is a debug-signed test APK, not a public stable Release.


Zunop now includes a separate host-compatible APKMirror downloader module at `android/manager/downloaders/`. It is built against Zunop's own `:api` module, not the upstream ReVanced Manager package namespace. The plugin opens APKMirror inside the host downloader WebView, downloads the selected APK, and merges supported split bundles before Zunop validates the resulting package name and version.

1. Open **Settings → Downloads → Downloaders**.
2. Choose **Add downloader → Select from storage**.
3. Download the `zunop-apk-finder-apk` artifact from the **Build Zunop APK Finder Downloader** GitHub Actions run, extract the APK from the ZIP, then select it.
4. Open the app you want to patch. In its APK source selector, choose **APKMirror** to search for the matching package/version.

The CI plugin APK is a debug-signed test build, not a public stable plugin release. Only install downloader plugins you trust: a downloader runs code inside the Manager process. The APK Finder plugin does not silently install apps or bypass Zunop's package/version checks.

The separate Play Store downloader source is intentionally not enabled: the imported upstream source currently comments it out because its Google sign-in flow is broken. The Apps screen links to Google Play's ordinary official listing/search instead; it does not ask for or collect a Google password.

## Choose an app and patches

1. Return to Apps.
2. Choose a supported app or select an APK from storage.
3. Open the patch selection screen.
4. Expand the **Zunop Patch Pack** source, search/filter patches, review patch descriptions and options, and select only the changes you need.
5. Review compatibility warnings before continuing.

Do not disable package/version compatibility safeguards unless you understand the risk. Patch compatibility depends on the target app package and version.

## Patch, sign, and export

The inherited Manager patch flow validates the selected package, applies the selected patches in a background worker, and signs the result with a keystore configured in the app. Keep the signing key and password private; do not share the keystore with downloaded APKs.

Before installing an output APK, verify that it belongs to the expected package and that Android's package installer accepts its signature. If the target app is already installed, Android may reject the patched app if it is signed with a different key from the installed original. Back up important app data before replacing any installed app.

## Companion app note

GmsCore is a separate companion APK for supported patches. It is not embedded in the Zunop Manager APK. The `GmsCore support` patch option defaults to vendor group ID `app.revanced`, so the patched app expects the package `app.revanced.android.gms`.

- Standard Android: use the `MapboxUser` variant (`*-user.apk`).
- Huawei-targeted build: use the `MapboxHuawei` variant (`*-hw.apk`).

The repository CI builds both variants and checks their package IDs. The CI APKs are unsigned; do not treat them as public installable releases or use them to update a previously signed GmsCore installation. Once the dedicated GmsCore signing secrets are configured, the separate **Release Zunop GmsCore Companion** workflow publishes signed User/Huawei variants.

## Current component artifacts

- Manager test APK: Zunop 0.1.0, debug-signed.
- CLI: ReVanced CLI 6.0.0 shaded JAR; its runtime still identifies itself as ReVanced CLI.
- Patches: patches-6.1.0.rvp; local source import supported by the Manager.
- GmsCore: separate `app.revanced.android.gms` User/Huawei CI variants; unsigned pending a dedicated companion signing key.

## CI patch smoke test

The repository-owned fixture test passed in [GitHub Actions run 50116395702](https://github.com/mm2ultimatehub-rgb/Zunop/actions/runs/50116395702). CI built a small Android app with package ID `app.zunop.patchfixture`, loaded the current RVP with the CLI, applied **Change package name**, and produced an APK whose package ID was `app.zunop.patchfixture.repackaged`. The output passed Android APK signature checks for v1, v2, and v3. The test creates a short-lived BKS signing key in the CI runner and deletes it after the test.

This is an actual patch-and-sign smoke test of the CLI and patch bundle on a repository-owned fixture. It does not yet prove every patch works, nor does it replace testing the Manager's full workflow on a legally obtained target APK.

## Compatibility validation note

The CLI's list-patches command loaded the RVP and enumerated 223 distinct patch names. The CI test used the CLI's `--bypass-verification` flag because the current RVP artifact does not include a PGP signature/provenance sidecar. This verifies bundle parsing and patch application, not cryptographic authenticity of the RVP itself.
