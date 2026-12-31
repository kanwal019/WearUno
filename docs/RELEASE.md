# Releasing Wrist Roulette

Every push to `main` checks for a release. GitHub Actions creates a public Git tag after tests, lint, the unsigned release build and APK metadata verification pass. With signing enabled, it then prepares a GitHub Release draft. This repository is public. For friends-only distribution, download the APK as a maintainer and share it privately. Leave the draft unpublished. The branch CI artifacts and unsigned release build are accessible to repository readers.

## One-time setup

1. Before merging the workflows into `main`, review tag and branch protections. Under **Settings → Rules → Rulesets**, require a pull request and the **Android checks** status check for `main` after its first successful run. Allow GitHub Actions to create `v*` tags with `contents: write`. Block tag updates and deletions. Reserve stable version tags for automation.
2. Under **Settings → Environments**, create `release`. Allow only the **branch** `main` to deploy. Replace any previous tag-only filter. Require a trusted reviewer and disable bypass if appropriate. For a solo project, allow self-review if you are the only reviewer. Enable protection before adding secrets.
3. For signed drafts, add the following **environment secrets**. Use the existing 0.1.0 signing key and keep a secure backup. Never commit credentials or paste them into an issue, chat or workflow log.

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

After setting up the environment, add the **repository variable** `ENABLE_RELEASE_SIGNING` with value `true` under **Settings → Secrets and variables → Actions → Variables**. Without it the workflow stops after tagging. Approve signing only after reviewing the workflow and commit.

## Automatic versioning

The first merge to main creates `v0.1.0` with Android version code 1. After that, use Conventional Commits. For squash merges, put the prefix in the final squash commit title. For regular merges the planner reads the individual commits and ignores merge commits.

| Commit example | Result from v0.1.0 |
| --- | --- |
| `fix(wheel): correct pointer alignment` or `perf: cache labels` | v0.1.1 |
| `feat: add another party game` | v0.2.0 |
| `feat!: replace saved game format` or a `BREAKING CHANGE:` footer | v1.0.0 |
| `docs:`, `chore:`, `test:` or unrecognized titles alone | No release |

The largest change since the highest stable tag wins. A leading ✨ means feature, and 🐛 or 🚑 means fix. The workflow ignores prerelease tags. Android version codes count stable releases, starting at 1. Deleting or manually adding stable tags would corrupt that sequence.

Run `python .github/scripts/release.py plan` on a full checkout with current tags to preview the next release. GitHub passes the result to Gradle as `-PreleaseVersion` and `-PreleaseCode`. No version commits or manual tag pushes are needed. Version tags are public even when release drafts stay private.

## Create a signed APK locally

1. In Android Studio, choose **Build → Generate Signed App Bundle or APK → APK** and select the **app** module.
2. Select the existing release keystore and key alias. Keep the key and credentials backed up outside the repository. Updates require the same signing key.
3. Select **release** and finish the build. The default output is `app/release/app-release.apk`. Use the [deployment guide](WEAR_OS.md) to test it.
4. For a tagged build, supply the release run’s `releaseVersion` and `releaseCode` as local Gradle properties and remove the overrides afterward. Otherwise the build uses the highest reachable stable tag and counts reachable stable tags for the version code. A checkout without tags defaults to `0.0.0-dev` and code 1.

## Verify and distribute

1. In **Actions → Android release**, check the planned version. If signing failed, fix the configuration and rerun the failed job before the unsigned artifact expires in seven days. To enable signing after tagging, run the workflow manually on the same main commit. The planner reuses its tag and code. Skip reruns when a draft already exists.
2. Under **Releases**, download the draft APK and checksum. Compare `(Get-FileHash .\WristRoulette-v0.1.0.apk -Algorithm SHA256).Hash` with the first field in the checksum file, substituting the correct filename. Test installation and upgrade using the [Wear OS deployment guide](WEAR_OS.md).
3. Check the pointer, player settings, rapid taps and haptics. Review generated notes before publishing. Publishing makes the APK public. A GitHub release does not install an update on watches or upload to Google Play.
