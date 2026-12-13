# Run locally in PowerShell, never commit the generated private key.
$ErrorActionPreference = 'Stop'
$dir = Join-Path $env:USERPROFILE 'KaramSigning'
New-Item -ItemType Directory -Force $dir | Out-Null
$key = Join-Path $dir 'karam-signing.p12'
if (Test-Path $key) { throw 'Existing key found. Do not replace it. Use the existing key.' }
if (-not (Get-Command keytool -ErrorAction SilentlyContinue)) { throw 'Install JDK 17 and reopen PowerShell first.' }
& keytool -genkeypair -storetype PKCS12 -keystore $key -alias karam -keyalg RSA -keysize 3072 -validity 10000 -dname 'CN=Karam'
if ($LASTEXITCODE -ne 0) { throw 'Key generation failed.' }
[Convert]::ToBase64String([IO.File]::ReadAllBytes($key)) | Set-Clipboard
Write-Host 'Key saved outside repository. Base64 copied to clipboard. Paste into KARAM_KEYSTORE_BASE64 secret. Keep secure offline backup.'
