# Releasing Wrist Roulette

Use a GitHub Release draft to review the signed APK before distribution. This repository is public. For friends-only distribution, download the APK as a maintainer and share it privately. Leave the draft unpublished. The branch CI artifacts and unsigned release build are accessible to repository readers.

## One-time setup

1. Merge the app and workflows into `main`. Under **Settings → Rules → Rulesets**, require a pull request and the **Android checks** status check for `main` after its first successful run. Restrict creation of `v*` tags to release maintainers and block tag updates and deletions.
2. Under **Settings → Environments**, create `release`. Allow only selected **tags** matching `v*`. Require a trusted reviewer and disable bypass if appropriate. For a solo project, allow self-review if you are the only reviewer. Enable protection before adding secrets.
3. Add the following **environment secrets**. Use the existing 0.1.0 signing key and keep a secure backup. Never commit credentials or paste them into an issue, chat or workflow log.

| Secret | Value |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | Keystore file encoded as a single Base64 string |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore password |
| `ANDROID_KEY_ALIAS` | Release key alias |
| `ANDROID_KEY_PASSWORD` | Private key password |

Base64 is reversible. On a trusted computer with [GitHub CLI](https://cli.github.com/) authenticated, run this in PowerShell from the repository root to send the encoded file directly to GitHub. Enter the other three values through the environment settings.

```powershell
$path = Read-Host 'Full path to the existing release keystore'
[Convert]::ToBase64String([IO.File]::ReadAllBytes($path)) |
    gh secret set ANDROID_KEYSTORE_BASE64 --env release
```

The signing job compares the certificate against the SHA-256 fingerprint of the original signed APK. If verification fails, check the alias and keystore before considering a key migration.

## Cut a release

1. Set `versionName` in [app/build.gradle](../app/build.gradle) to the intended version and increase the integer `versionCode` for updates. Keep the code as a literal so the workflow can compare tagged versions. Update [CHANGELOG.md](../CHANGELOG.md) and merge through CI.
2. From a clean checkout, tag the reviewed commit on `main`. For the first release only, use the following commands.

```powershell
git switch main
git pull --ff-only origin main
git tag -a v0.1.0 -m "Wrist Roulette 0.1.0"
git push origin refs/tags/v0.1.0
```

3. Open **Actions → Android release**. The workflow accepts stable `vMAJOR.MINOR.PATCH` tags on commits reachable from `main`. It checks the built APK version and requires a code higher than every other stable version tag. Review the commit, workflow and build result before approving signing. Retry a failed job on the same tag if credentials were missing.
4. Under **Releases**, open the draft. Download the APK and checksum together. In PowerShell, compare `(Get-FileHash .\WristRoulette-v0.1.0.apk -Algorithm SHA256).Hash` with the first field in the checksum file. Test installation and upgrade on a watch using the [ADB instructions](../README.md#install-or-update-on-a-galaxy-watch) with the downloaded filename.
5. Check the pointer, player settings, rapid taps and haptics. Review generated notes before publishing. A GitHub release does not install an update on watches or upload to Google Play.
