# CloudVault

Android / Android TV cloud-storage manager starter.

## Automatic APK build
Every push to `main` starts GitHub Actions automatically. Uploading a project ZIP to the repository root and committing the upload also starts the build. The workflow extracts the ZIP, then runs `gradle :app:assembleDebug`.

After the run:
- Download `CloudVault-debug-apk` for the APK when the build succeeds.
- Download `CloudVault-build-log` to inspect the complete build output, including when the build fails.

## In-app diagnostic log
Open **Diagnostics & error log** and tap **Download error log (.txt)**. Android will ask where to save the text file.

## Current status
- Android and Android TV launcher support.
- Initial four-account dashboard.
- In-app diagnostic event log export.
- Automatic APK build and build-log artifact upload.

Cloud provider sign-in, file listing, uploads, and cross-account synchronization are not yet implemented. Those require selecting providers and configuring their OAuth/API credentials. CloudVault will not impose an artificial file-size or file-count limit, but provider quotas and API limits still apply.
