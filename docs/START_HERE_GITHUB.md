# Upload Karam 1.0.0 source to the existing public GitHub repository

Existing repository (keep this exact name and visibility, as requested):

`https://github.com/hutoto-147/Karam`

The new source package should replace the earlier preview source. Do not create a new repository and do not rename `Karam`.

## Recommended: GitHub Desktop (safer for replacing many files)

1. Install GitHub Desktop from https://desktop.github.com if it is not already installed.
2. Sign in with the same GitHub account that owns `hutoto-147/Karam`.
3. From GitHub Desktop choose **File → Clone repository**.
4. Select the `hutoto-147/Karam` repository and clone it to a local folder such as `Documents\GitHub\Karam`.
5. Download and extract the Karam V1.0.0 source ZIP.
6. Copy the *contents* of the extracted folder into the cloned `Karam` folder, replacing files when Windows asks. Do not delete the hidden `.git` folder created by GitHub Desktop.
7. Remove the old preview source package folder `app/src/main/java/com/focustask/preview` if it still exists. The new application package is `com.hutoto.karam`.
8. Confirm the repository contains at least:
   - `app/src/main/java/com/hutoto/karam/MainActivity.kt`
   - `app/src/main/java/com/hutoto/karam/data/local/`
   - `app/src/main/java/com/hutoto/karam/data/preferences/`
   - `.github/workflows/android-ci.yml`
   - `.github/workflows/release-apk.yml`
   - `CLAUDE.md`
   - `README.md`
   - `docs/`
9. In GitHub Desktop review **Changes**. Do not commit any `.jks`, `.keystore`, `.apk`, local backup or secret file.
10. Commit with message `Replace preview with Karam 1.0.0 implementation`.
11. Click **Push origin**.

## Build and download the debug APK

1. Open `https://github.com/hutoto-147/Karam/actions`.
2. Select **Karam Android CI**.
3. Open the newest run from branch `main`.
4. Confirm unit tests, lint and APK assembly are all green.
5. At the bottom of the successful run, download Artifact `karam-debug-apk`.
6. Extract it and install `app-debug.apk` on an Android phone.

## If you use GitHub web upload instead

The browser upload page can be used for small changes, but this package contains many nested files and replaces existing paths. GitHub Desktop is recommended because it shows deletions and replacements before the commit. If you still use browser upload, verify both workflow files and the new Kotlin package path after committing; remove the obsolete preview package folder manually.

## Important

The source package has not yet passed a GitHub Actions build. The first CI run is the compile/test gate. If it fails, send the failed step and full error log (never send secrets). Do not install or distribute an APK from a failed run.
