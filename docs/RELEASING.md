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

## Release gate

A public release is not created unless all signing secrets are present, the release APK exists, APK signature verification passes, the APK reports application ID `app.zunop.manager`, and the Android patch bundle was successfully built.
