# Zunop APK Finder

This is Zunop's host-compatible APKMirror downloader plugin. It is built separately from the Manager APK and loaded through Zunop's downloader host API.

- Package: `app.zunop.manager.downloaders`
- Host API: `:api` from the same Zunop Gradle build
- Active provider: APKMirror
- Bundle handling: APK files are copied directly; supported split bundles are unpacked and merged before the Manager validates package identity and version.

The Play Store sidecar is intentionally not included. The preserved upstream downloader snapshot documents a Google sign-in flow, but its source currently disables that provider because login is broken. Zunop uses the official Play Store as a search destination in the APK Finder UI instead.

CI artifacts are debug-signed test plugins. Import the APK in **Settings → Downloads → Downloaders → Add downloader → Select from storage**. Only load downloader plugins you trust: they execute code inside the Manager process. The plugin does not automatically install or replace the target app.
