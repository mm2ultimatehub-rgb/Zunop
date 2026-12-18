# Zunop releases

Zunop has two separately signed Android packages and two separate release channels. A successful CI build is not the same thing as a distributable public release.

## Android Manager

The `Build Zunop Android Manager` workflow uploads a short-lived `zunop-debug-apk` artifact for installation and testing. It is signed with the CI debug certificate and must not be treated as the public release APK.

The `Verify Zunop Release Signing` workflow checks the Gradle Release signing configuration with a disposable CI-only key. This proves the Release build can be signed and verified; the temporary key is not used for public distribution.

To publish a Manager release, use **Actions → Release Zunop Android Manager → Run workflow** and enter a semantic version such as `0.1.0`. The workflow builds `:app:assembleRelease`, verifies the package ID, version and APK signature, builds the matching Android patch bundle, and attaches both assets to a GitHub Release.

Configure these repository Actions secrets first:

| Secret | Expected value |
|---|---|
| `KEYSTORE` | Base64-encoded bytes of the JKS keystore |
| `KEYSTORE_PASSWORD` | Keystore password |
| `KEY_ALIAS` | Signing key alias |
| `KEY_PASSWORD` | Private-key entry password |

Create a permanent Manager key locally if you do not already have one (keep it backed up; do not regenerate it for later updates):

```bash
keytool -genkeypair -v -storetype JKS \
  -keystore zunop-manager-release.jks \
  -alias zunop-manager -keyalg RSA -keysize 4096 \
  -validity 10000 -dname "CN=Zunop Android Release"
keytool -list -v -keystore zunop-manager-release.jks -alias zunop-manager
base64 -w 0 zunop-manager-release.jks
```

Set the prompted store password as `KEYSTORE_PASSWORD`, the alias as `KEY_ALIAS`, and the private-key password as `KEY_PASSWORD`. Save the Base64 output as `KEYSTORE`. Never commit the keystore, passwords, or encoded value to Git. Back up the JKS securely offline: Android will reject future in-place updates if the original signing identity is lost or replaced. The workflow writes the key only to the temporary runner and removes it when the job finishes.

The generated RVP patch bundle is attached separately from the APK. It currently has no PGP signature sidecar; the repository CI reproduces it, but the CLI smoke test bypasses cryptographic patch-bundle verification. Treat it as a trusted repository release asset, not as a cryptographically signed patch bundle.

## GmsCore companion

GmsCore is a separate Android application with package ID `app.revanced.android.gms`. It must remain separate from the Manager APK and must use its own persistent signing identity. **Do not reuse the Zunop Manager keystore.** Android requires the same signing identity for future in-place updates of this package.

The ordinary `Build Zunop GmsCore Companion` workflow builds the supported User and Huawei variants, checks package ID `app.revanced.android.gms` and versionCode `250932000`, and uploads the APKs as CI artifacts. Those artifacts are unsigned build outputs for inspection only; do not distribute them or use them to update an installed companion app.

The build workflow also signs temporary copies with an ephemeral CI-only JKS key and verifies both signatures using `apksigner`. This is a signing-mechanics smoke test only. The ephemeral certificate is not stable and must never be used for public releases or upgrades.

To publish a signed companion release, use **Actions → Release Zunop GmsCore Companion → Run workflow** after creating and safely storing a dedicated GmsCore JKS key. Configure these additional repository Actions secrets:

| Secret | Expected value |
|---|---|
| `GMSCORE_KEYSTORE` | Base64-encoded bytes of the dedicated GmsCore JKS |
| `GMSCORE_KEYSTORE_PASSWORD` | GmsCore keystore password |
| `GMSCORE_KEY_ALIAS` | Alias in the GmsCore keystore |
| `GMSCORE_KEY_PASSWORD` | Private-key entry password |

Create the dedicated key locally (the command prompts for passwords):

```bash
keytool -genkeypair -v -storetype JKS \
  -keystore gmscore-release-key.jks \
  -alias zunop-gmscore -keyalg RSA -keysize 4096 \
  -validity 10000 -dname "CN=Zunop GmsCore Release"
keytool -list -v -keystore gmscore-release-key.jks -alias zunop-gmscore
base64 -w 0 gmscore-release-key.jks
```

Save the Base64 output as `GMSCORE_KEYSTORE` and the two prompted passwords and alias in their matching Actions secrets. Back up the original JKS securely offline. Keep the same GmsCore key for every subsequent update; losing or replacing it means Android will reject updates over the existing package. Never commit the JKS, passwords, or encoded value.

The imported GmsCore source snapshot currently targets base version `25.09.32`; the release workflow rejects other version inputs until a newer snapshot is imported and reviewed. The release creates a separate `gmscore-vVERSION` tag and publishes the User and Huawei APKs.

## Release readiness

No public signed Zunop Manager or GmsCore release should be announced until the matching permanent signing secrets are configured, the manual release workflow passes, and the resulting APKs are independently checked. A compile, a debug APK, or an ephemeral-key CI smoke test alone does not satisfy this release gate.
## Source provenance and inventory

The **Generate Zunop Source SBOM and License Report** workflow produces an SPDX 2.3 inventory of the 50 imported source snapshots, hashes recognized license/notice files, and reconciles the 23 declared submodule references. Its artifact is retained for 90 days. This inventory describes the source workspace only; before publishing binaries, generate and review a resolved runtime dependency SBOM for the exact APK variants and complete the manual license/redistribution review. A source SBOM does not imply that every imported repository is included in a binary.


The Android Manager Release dependency SBOM and AboutLibraries compliance report are generated by [run 50329999356](https://github.com/mm2ultimatehub-rgb/Zunop/actions/runs/50329999356). It covers the Manager's Gradle Release dependency set only; GmsCore, the standalone APK Finder module, native/non-Maven dependencies, and manual legal review remain separate.


The Release build/signature smoke test passed in [run 50330179057](https://github.com/mm2ultimatehub-rgb/Zunop/actions/runs/50330179057) using a disposable CI-only key, which was deleted after verification. Production signing still requires the repository owner to configure the persistent JKS secrets; the disposable test key must never be used for public releases.
