# Focus Task — Foundation CI Hardening V2.4.2

Status: workflow correction only; not a successful build report. This update preserves the preview app and its pinned Gradle 8.9 / AGP 8.7.2 / JDK 17 / API 35 baseline so the first smoke test changes as few variables as possible.

## Changes

- Explicitly provisions Android command-line tools and `sdkmanager` with `android-actions/setup-android@v4` before installing `platforms;android-35` and `build-tools;35.0.0`.
- Updates GitHub Actions references to `actions/checkout@v7`, `actions/setup-java@v6`, `gradle/actions/setup-gradle@v6`, and `actions/upload-artifact@v7`.
- Keeps the official Gradle 8.9 distribution checksum and wrapper JAR checksum validation. The Gradle 8.9 wrapper JAR SHA-256 is `498495120a03b9a6ab5d155f5de3c8f0d986a449153702fb80fc80e134484f17`; the Gradle 8.9 binary distribution SHA-256 is `d725d707bfabd4dfdc958c624003b3c80accc03f7037b5122c4b1d0ef15cecab`. Source: https://gradle.org/release-checksums/

## Why keep the Android toolchain unchanged for the first build?

The existing preview baseline is internally compatible: AGP 8.7 uses Gradle 8.9, JDK 17 and supports API 35. Source: https://developer.android.com/build/releases/agp-8-7-0-release-notes. It is a historical preview baseline, not the recommended production toolchain for December 2026. Current AGP release guidance lists newer supported combinations; any upgrade should be a separate reviewed change after the initial smoke build, not mixed with the first CI bootstrap. Source: https://developer.android.com/build/releases/about-agp.

## Smoke-test gate (must pass before Task CRUD)

1. Commit the repository contents and `.github/workflows/android-ci.yml` to the private GitHub repository.
2. Run **Actions → Android CI - Foundation Preview → Run workflow** on `main`, or push to `main`.
3. Confirm these steps pass: `:app:testDebugUnitTest`, `:app:lintDebug`, `:app:assembleDebug`, APK signature verification.
4. Download `focus-task-preview-apk`, extract `app-debug.apk`, install on an Android phone and test offline.
5. Verify five tabs, settings, theme persistence, font scale, app relaunch and no data/network permission. This preview has no real persistent user data.
6. Report the workflow result and any device issue. Do not proceed to Room/Task CRUD until the smoke test passes and owner confirms permanent `applicationId`, min/target SDK, signing-key ownership and backup/encryption policy.

## Important limitations

- This workflow creates a disposable debug-signed APK; do not use it for real personal data or long-term upgrades.
- A stable release requires an owner-controlled signing key, secure GitHub Actions secrets, stable applicationId, increasing versionCode and migration tests. Never commit the key or passwords.
- This package was not compiled in the authoring environment. Only GitHub Actions can establish whether this exact revision builds.
- GitHub Action major-version tags are used for the preview. Before a production release, pin each action to an audited full commit SHA and review permissions.


## V2.4.2 CI maintenance

- Updated `actions/checkout` to major v7 and `actions/setup-java` to major v6 based on current upstream action documentation.
- Kept `actions/upload-artifact` on v7.
- Set `gradle/actions/setup-gradle` to `cache-provider: basic` to use the GitHub Actions cache path rather than the enhanced commercial cache provider.
- Added a Windows 11 / GitHub Desktop first-run guide at `docs/START_HERE_WINDOWS_GITHUB_DESKTOP.md`.
- The Gradle 8.9 / AGP 8.7.2 baseline remains a temporary first-build compatibility baseline only. Gradle 8.9 is not a current supported release line; after the first successful smoke build, schedule a separate toolchain modernization before production.
- The package has not been compiled in the authoring environment. Do not represent this update as a successful build.
