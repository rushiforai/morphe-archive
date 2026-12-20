# Oyste Patches

[Add to Morphe Manager](https://morphe.software/add-source?github=oyste/morphe-patches) · [Releases](https://github.com/oyste/morphe-patches/releases) · [Report a problem](https://github.com/oyste/morphe-patches/issues)

**Create custom emoji** enables the native upload action in Slack’s Android emoji picker. Slack handles the image, crop, name and upload using the workspace signed in to the patched app. Version 1.2.0 removes the floating button and embedded web page.

**Install alongside Slack** gives the patched app its own launcher name (**Slack Emoji**) and Android package (`com.Slack.patched`). Both patches are enabled by default. The two apps keep separate sessions. If you previously signed in only on the embedded web page, sign in to Slack Emoji itself.

## Install or update

1. In Morphe Manager, open **Sources → + → Remote** and paste the repository URL below. If you have already added it, tap **Update** on **Oyste Patches**.

   ```text
   https://github.com/oyste/morphe-patches
   ```

2. Check that the source shows **1.2.0** or later. Start with the original Slack package (`com.Slack`). Use the full APKM for split builds. Slack **26.12.10.0** is the build used for development.
3. Enable **Create custom emoji** and **Install alongside Slack**. Leave other cloning patches off. Use the same Morphe signing key and package choice as before to update an existing copy.
4. Patch and install **Slack Emoji**. If Morphe asks you to uninstall the original Slack, cancel and check your selections.

## Add an emoji

1. Open **Slack Emoji** and select the workspace where you want to add the emoji.
2. Open the emoji picker in the message composer. Search for a new name, for example `my_team_wave_42`. **The search must have no matches.**
3. Tap **Add custom emoji**, choose an image, crop it, check the name and tap **Add**.

Slack still checks workspace permissions and allowed media types. Names can use lowercase letters, digits, hyphens and underscores. If uploading is restricted, the action may be hidden or Slack may reject the request.

## Compatibility

- Tested patching, installing beside the original and launching Slack 26.12.10.0 (90016457, arm64) on Android 14. The daily compatibility check does not exercise the signed-in upload flow.
- This independent patch enables a picker feature shipped in that build. It leaves authentication, the shared feature service, file policies and the upload API unchanged. The patch stops if it cannot identify exactly one matching provider.
- Workspaces may prohibit modified clients. Login links may open in the original app. Notifications or file sharing can behave differently in the second copy.
- If you previously installed a patched build under the original package name, keep **Install alongside Slack** disabled to update that installation with its existing signing key.

## Updates

[GitHub Actions](https://github.com/oyste/morphe-patches/actions/workflows/release.yml) runs every day at 06:37 UTC, on pushes to main and on manual runs.

1. Compare [Slack’s Android release notes](https://slack.com/release-notes/android) with the [tracked version](slack-release.txt). Keep the newer version if a cached page is stale.
2. Test the published Morphe bundle after checking its SHA-256 digest against GitHub’s release metadata. If the patch sources or build configuration have changed, build from source instead. Run the generated APK tests for both installation modes, an unrelated setting and a missing emoji switch.
3. Download the latest arm64 split package from APKPure. Verify every APK against a pinned [Slack signing certificate](https://slack.com/.well-known/assetlinks.json). Require the original package, matching build codes and the target release. Apply both patches with Morphe, then check the output signature, package, label, native libraries and emoji switch in the rebuilt code.
4. After a pass, a separate runner records a new Slack release and publishes a signed patch bundle when due. APKs stay in temporary storage on the read-only test runner. The workflow never signs into Slack or uploads an emoji.

A failed check blocks publication and [opens an issue](https://github.com/oyste/morphe-patches/issues) with a link to the run. A missing or mismatched download gets a separate alert from a patch failure. The workflow retries daily, reuses open alerts and closes them after a successful check. A change to Slack’s code may still require a manual patch fix.

Morphe Manager can refresh this source automatically. To upgrade the installed app, patch the new original Slack package again with the same source and signing key.

## Development

Use JDK 21, Android SDK command-line tools, platform 37.0, Build Tools 36.0.0 and the included Gradle wrapper. Set `ANDROID_HOME` to the SDK directory.

```sh
./gradlew :patches:buildAndroid
bundle="patches/build/libs/patches-$(awk '/^version =/ {print $3}' gradle.properties).mpp"
bash tests/smoke.sh "$bundle"
python3 tests/slack.py "$bundle"  # Optional second argument is a local arm64 XAPK or APKM
node --test tests/report.test.cjs
```

The Kotlin patches live in [patches](patches/src/main/kotlin/io/github/oyste). A `feat:` or `fix:` commit on main triggers a release. The release job uses the repository’s `MORPHE_SIGNING_KEY` secret.

<!-- PATCHES_START -->
> **[v1.2.1](https://github.com/oyste/morphe-patches/releases/tag/v1.2.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Slack**](PATCHES.md#slack-comslack) | 2 | — | [`com.Slack`](https://play.google.com/store/apps/details?id=com.Slack) |
<!-- PATCHES_END -->

Based on the [Morphe patch template](https://github.com/MorpheApp/morphe-patches-template). Distributed under [GPLv3](LICENSE) with the upstream [notice](NOTICE).
