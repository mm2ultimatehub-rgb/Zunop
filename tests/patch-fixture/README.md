# Zunop patch fixture

This intentionally minimal, original Android app is a safe smoke-test target for the universal `Change package name` patch. It contains no third-party code or user data. The patch-pipeline CI builds the APK, changes its package ID, signs the output with an ephemeral CI-only test key, and verifies the resulting APK package ID and signature.
