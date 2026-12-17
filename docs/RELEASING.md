# Zunop Android releases

The debug build and signed release are separate workflows.

## Debug builds

The `Build Zunop Android Manager` workflow runs on Android Manager source changes and uploads a short-lived `zunop-debug-apk` artifact. It is a CI/test build, not a public Release.

## Signed public releases

The `Verify Zunop Release Signing` workflow smoke-tests the Gradle Release signing configuration with a throwaway CI-only key. The smoke test passed: the Release APK reported the Zunop package/version, `apksigner` verified its certificate, and the temporary key was deleted. That test key is never used for a public release.

Use **Actions → Release Zunop Android Manager → Run workflow** and enter a semantic version such as `0.1.0`. The workflow builds `:app:assembleRelease`, checks the APK signature and Android application ID, builds the matching Android patch bundle, then creates a GitHub Release with both `zunop-VERSION.apk` and `patches-6.1.0.rvp` attached. Manager self-updates use the GitHub Releases API and select the APK asset; the RVP remains a separate file for local import.

The patch bundle is currently attached without a PGP signature sidecar. Its build is reproducible in the repository CI, but the CLI verification workflow uses `--bypass-verification` for this artifact. Treat the RVP as a trusted repository release asset, not as a cryptographically signed patch bundle.

The release workflow expects these repository Actions secrets:

| Secret | Expected value |
|---|---|
| `KEYSTORE` | Base64-encoded bytes of the JKS/keystore file |
| `KEYSTORE_PASSWORD` | Keystore password |
| `KEY_ALIAS` | Alias of the signing key |
| `KEY_PASSWORD` | Password for the signing key |

Do not add the raw keystore file, passwords, or encoded value to the Git repository. The workflow writes the keystore only to the temporary CI runner, verifies the resulting APK, and deletes the temporary file even if a later step fails.

The app module uses `app/gradle.properties` as its default version source. The manual release workflow updates that file in the temporary runner checkout to the requested version before building, so the version name, version code, output filename, and release tag match.

## Signed GmsCore companion releases

GmsCore is a separate Android application with package ID `app.revanced.android.gms`. Do **not** reuse the Zunop Manager keystore for it. Create or retain a dedicated, stable JKS key for the GmsCore package; Android only accepts an in-place update when the signing identity matches the installed package.

The manual workflow is **Actions → Release Zunop GmsCore Companion → Run workflow**. It builds the supported User and Huawei variants, signs both APKs, checks the package ID and version code, verifies the APK signatures with `apksigner`, and publishes them under a separate `gmscore-vVERSION` tag.

Configure these additional repository Actions secrets before dispatching the GmsCore release:

| Secret | Expected value |
|---|---|
| `GMSCORE_KEYSTORE` | Base64-encoded bytes of the dedicated GmsCore JKS file |
| `GMSCORE_KEYSTORE_PASSWORD` | GmsCore keystore password |
| `GMSCORE_KEY_ALIAS` | Alias in the GmsCore keystore |
| `GMSCORE_KEY_PASSWORD` | Password for the GmsCore private-key entry |

Encode the existing GmsCore JKS locally with `base64 -w 0 gmscore-release-key.jks` and save the output as `GMSCORE_KEYSTORE`. The private key and passwords must never be committed to the repository. The unsigned CI artifacts are for build verification only; they are not the files to distribute or use to update an installed companion app.

The imported GmsCore snapshot currently targets base version `25.09.32`; the release workflow rejects other version inputs until a newer source snapshot is imported and reviewed.

## Release gate

A public release is not created unless all signing secrets are present, the release APK exists, APK signature verification passes, the APK reports application ID `app.zunop.manager`, and the Android patch bundle was successfully built.


## Separate GmsCore companion releases

GmsCore has its own Android package, services, and upgrade-signing identity. It must not be signed with the Zunop Manager keystore.

Use **Actions → Release Zunop GmsCore Companion → Run workflow** only after a dedicated, persistent GmsCore signing key has been created and the corresponding secrets are configured:

| Secret | Expected value |
|---|---|
| `GMSCORE_KEYSTORE` | Base64-encoded JKS keystore for the GmsCore application |
| `GMSCORE_KEYSTORE_PASSWORD` | GmsCore keystore password |
| `GMSCORE_KEY_ALIAS` | Alias of the GmsCore signing key |
| `GMSCORE_KEY_PASSWORD` | Password for the GmsCore signing key |

The companion workflow builds the supported User and Huawei variants, signs each APK with that separate key, verifies the package ID `app.revanced.android.gms` and APK signature, then publishes a separate `gmscore-v25.09.32` release. Keep the same GmsCore signing identity for every future upgrade; otherwise Android will reject updates over an existing installation.

The unsigned APKs from the ordinary GmsCore CI build are for build inspection only. Do not install them as updates or distribute them as public releases.
