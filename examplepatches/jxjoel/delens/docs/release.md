# First GitHub release

Uploading the source runs verification only. **Release** publishes a real
GitHub release when manually started with a qualifying commit. Review
[AUDIT.md](../AUDIT.md) and complete [device checks](testing.md) first.

1. Extract the ZIP. Create an empty repository named `delens` on GitHub
   with default branch `main`. Skip the suggested README, gitignore and
   licence. Use a public repository for public Manager access.
2. For author privacy, turn on **Settings → Emails → Keep my email
   addresses private** in GitHub. Use the GitHub-provided no-reply address
   and your preferred public display name in your Git client. Check them
   before the first commit.
3. In GitHub Desktop clone the empty repository. Copy the extracted
   contents into that clone, including hidden files and folders. README.md,
   patches-bundle.json, .releaserc.json, .github and gradlew belong at the
   root. Do not copy an old .git folder, APK, credentials or test output.
   Commit as `feat: add DeLens patches` and push main.
4. Enable GitHub Actions and allow the Release job to write repository
   contents, tags and releases. The workflow requests contents: write.
   Branch rules must permit the bot's two commits. No personal token,
   package registry secret or PR approval setting is required.
5. Keep the original DeLens signing key for all updates. Only a new fork
   should generate its own pair with `./gradlew generateSigningKey`.
   Commit only morphe-signing.pub. Store the matching private file contents
   in **Settings → Secrets and variables → Actions → New repository secret**
   as MORPHE_SIGNING_KEY. Keep a secure offline backup. The release checks
   the embedded signature and feed public key before publishing.
6. Wait for **Verify** to pass. When ready to publish, open **Actions →
   Release → Run workflow**, choose **main** and run. The template's
   semantic-release tooling derives the version from commits. The first
   stable release normally becomes v1.0.0, independent of the local dev
   version. For later updates use a new `fix:` or `feat:` commit. A
   docs-only or chore-only change can produce no release.
7. Check the release has one lens-enhanced-VERSION.mpp and patches-list.json.
   Confirm the raw main/patches-bundle.json has matching version, date,
   release notes and a download_url returning the file while signed out.
   The release tag includes the source and third-party notices. The feed
   is committed after asset publication. Check both steps completed.
8. Open README on Android with Manager installed, tap **Add to Morphe**,
   confirm the source, refresh it and check the version and 15 patches.
   The generated link uses https://morphe.software/add-source?github=OWNER/REPO
   with the actual repository path supplied by GitHub. No manual replacement.

The optional dev branch uses prereleases and its own metadata. Create dev
from main after the first stable release if needed. Keep main as the public
source for users who have prereleases disabled. Never invent feed URLs or
replace a published tag to recover from an incomplete run.
