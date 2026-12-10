# Karam — Signed Release APK

## Why a release key is required

A debug APK is suitable for testing only. GitHub-hosted runners may generate a different debug signing key on different runs, so a later debug APK may not update an earlier one. A production APK must be signed with one stable keystore controlled and backed up by the owner.

**The keystore and passwords must never be committed to this public repository.**

## 1. Generate the keystore on the owner's computer

Install a JDK only if you want to create the key locally. This does not require Android Studio or Android SDK. In PowerShell, run:

```powershell
keytool -genkeypair -v `
  -keystore karam-release.jks `
  -alias karam `
  -keyalg RSA -keysize 4096 -validity 10000
```

Choose strong passwords and store them in a password manager. Keep two secure backups of `karam-release.jks` outside the repository. If the keystore is lost, future updates signed with the same application ID cannot replace the installed release app.

## 2. Convert the keystore to Base64

In PowerShell, from the folder containing the JKS file:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("karam-release.jks")) | Set-Clipboard
```

The Base64 value is sensitive because it contains the signing key. Do not paste it into chat, source code, issues, commits or README files.

## 3. Add GitHub Actions Secrets

Open the public repository:

`https://github.com/hutoto-147/Karam`

Go to **Settings → Secrets and variables → Actions → New repository secret** and add:

| Secret name | Value |
|---|---|
| `KARAM_KEYSTORE_BASE64` | Base64 text copied from PowerShell |
| `KARAM_KEYSTORE_PASSWORD` | Keystore password |
| `KARAM_KEY_ALIAS` | `karam` (or the alias you chose) |
| `KARAM_KEY_PASSWORD` | Key password |

GitHub Actions Secrets are not stored in the public source tree. Never add a secret value to a workflow YAML file.

## 4. Build the signed APK

1. Open the repository's **Actions** tab.
2. Select **Karam Signed Release APK**.
3. Click **Run workflow** on branch `main`.
4. Wait for all steps to succeed.
5. Download Artifact `karam-signed-release-apk`.
6. Extract `app-release.apk` and install it on Android.

The workflow verifies the APK signature and writes a SHA-256 checksum.

## 5. Before distributing a new release

- Increase `versionCode` in `app/build.gradle.kts` for every release.
- Update `versionName`.
- Keep `applicationId = "com.hutoto.karam"` unchanged.
- Never rotate or replace the signing key without a planned migration path.
- Test update installation over the previous signed release and verify local Room data survives.
- Keep the keystore backup separate from GitHub and from the phone.
