# Zunop Android Manager

The Android application for Zunop, an independent open-source APK patching workspace.

## Project structure

- app/ — Android Manager application.
- api/ — downloader host API module.
- gradle/ — Gradle dependency catalog and wrapper.
- LICENSE — original upstream GPL-3.0 license.
- UPSTREAM-ORIGIN.md — source commit, attribution, and fork changes.
- UPSTREAM-README.md — original upstream README retained for reference.

## Product identity

- App name: Zunop
- Application ID: app.zunop.manager
- Deep-link scheme: zunop://
- Default dark palette: #0B1214, #1B2C2E, #E6F2F2, #A3F0F0

## Build

Use JDK 17 and Android SDK 36.1. From this directory run:

    ./gradlew :app:assembleDebug

The build resolves pinned ReVanced patcher and library artifacts from the upstream package registry. If Gradle requests credentials, provide a GitHub token with package read access using the gpr.user and gpr.key Gradle properties. Never commit tokens or signing keys.

## Update channel

The in-app Manager updater will read APK assets from GitHub Releases in mm2ultimatehub-rgb/Zunop. It remains quiet by default until Zunop publishes its own APK release. Patch and downloader metadata remain separate from the Zunop app update channel.

See UPSTREAM-ORIGIN.md and the root repository licensing policy before redistribution.
