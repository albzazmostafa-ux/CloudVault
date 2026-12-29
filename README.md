# CloudVault

Android project source for the CloudVault prototype.

## Build an APK with GitHub Actions

1. Upload the contents of this ZIP to the root of your GitHub repository (keep the `.github` folder).
2. Make sure the default branch is `main`.
3. Open **Actions** and select **CloudVault Android APK**.
4. Choose **Run workflow** if the build did not start automatically.
5. Open the completed run. Under **Artifacts**, download:
   - `CloudVault-debug-apk` for the APK.
   - `CloudVault-build-log` for the full TXT log, including failed builds.

The workflow installs Java 17 and Gradle 8.9 explicitly, finds the Android project root, builds `:app:assembleDebug`, verifies that an APK exists, and uploads the log even when the build fails.

## Important scope note

This is the current CloudVault starter application. The four cloud-account connection buttons are placeholders; actual cloud-provider authentication and file synchronization have not yet been implemented. Provider storage quotas and API limits also remain applicable.
