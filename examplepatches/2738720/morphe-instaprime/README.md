# morphe-instaprime

Morphe patches for **InstaPrime** (`com.instaprime.android`), a modded Instagram client.

<div align="center">

[![Buy Me A Coffee](https://img.shields.io/badge/Buy%20Me%20a%20Coffee-Support%20Development-FFDD00?style=for-the-badge&logo=buy-me-a-coffee&logoColor=black)](https://buymeacoffee.com/ovi33)

</div>

> **Ban risk.** Modified apps can violate the terms of service of the app and its platform.
> Warnings, restrictions or account bans are possible. Use at your own risk. This project is not
> responsible for account actions, data loss or other consequences.

## Supported version

| versionName | versionCode | Architecture | Status |
|---|---|---|---|
| `451.0.0.53.80` (InstaPrime V8.1 Clone) | `2147483647` | arm64-v8a | Supported |

The versionCode is the same on every InstaPrime build, so the patches pin on versionName **and** the
APK SHA-256 `1226331FC74FFDCCC21A5C62F2E65A16F9B3B14A2C4CAEA514E32FF94AD4D97D`.
Any other build is not supported.

## Patches

| Patch | Default | What it does | Status |
|---|---|---|---|
| **Unlock Premium** | on | Local unlimited Premium, shown as valid until 2099. | Works on device (operator-confirmed). Features the InstaPrime server validates stay locked. |
| **Disable analytics and trackers** | on | Stops Instagram's analytics uploads, the scheduled upload, the error reporter, and InstaPrime's crash reports. | Partial. Third-party trackers are not covered. |
| **Disable ads** | on | Turns on InstaPrime's ad-free flag and skips the ad SDK initialiser. | Partial. Some ad SDK hosts still connect. |
| **Disable update check** | on | Stops InstaPrime's update check and update prompts. | Built and applied. Not re-tested on device. |
| **App name: Instagram** | off | Shows the launcher label as "Instagram". | Built and applied. |

Note: the patches were applied and launched in a build-level check. The full feature checks above are
not re-run for every release.

## Limitations

- **Server-enforced features stay locked.** Premium is a local flag. Features the InstaPrime server
  validates (for example the blocked-profile viewer and OCR) do not work.
- **Trackers and ads are not fully blocked.** Some third-party SDK hosts (AppsFlyer, CleverTap, Firebase
  logging, several ad networks) still contact their servers. Blocking those needs a network-level
  blocker on your device, which is outside the patch.
- **No launcher icon or banner change.** Only the app name option is included.
- **Signature.** The patched APK is re-signed, so it cannot be updated over the official build and
  its signature differs from the original.

## Install

1. Get the **arm64-v8a** InstaPrime V8.1 Clone APK (`InstaPrime V8.1 64bit (Stable) Clone.apk`, 179,911,057 bytes)
   and check its SHA-256 matches the value above. **Do not use the 32-bit (armeabi-v7a) build** that some sites list
   first, such as Uptodown. It has the same version name but a different file, and these patches refuse it with an error.
2. In [Morphe Manager](https://morphe.software), add this patch source:
   <https://morphe.software/add-source?github=2738720/morphe-instaprime>
3. Select the APK, choose the patches you want, and patch.
4. Install the patched APK. If you had the official build, uninstall it first (the signatures differ and
   your local data will be removed).

## Build from source

Requirements: JDK 21, a GitHub token with `read:packages` (Morphe's build plugin is on GitHub Packages).

```bash
# 1. Cipher table (app key material; not in this repository)
#    Place the 32-byte table (64 hex characters) in patches/src/main/resources/cipher-table.txt
#    The file is git-ignored.

# 2. Build
export GITHUB_ACTOR=<your-github-user>
export GITHUB_TOKEN=<token with read:packages>
./gradlew buildAndroid
# Output: patches/build/libs/patches.mpp

# 3. Patch an APK (Morphe CLI)
java -jar morphe-desktop.jar patch -p patches/build/libs/patches.mpp \
  -e "Unlock Premium" -e "Disable analytics and trackers" -e "Disable ads" -e "Disable update check" \
  -o patched.apk InstaPrime-V8.1.apk
```

The patches decrypt the APK's code assets on your machine, apply the edits, re-encrypt them, and write
them back. No decrypted app code is shipped in this repository.

## Releases

Tags `v*` trigger `.github/workflows/release.yml`, which builds the bundle, signs `patches.mpp` with a
release keystore, and attaches it to a GitHub release. The workflow needs these repository secrets:
`CIPHER_TABLE`, `GPR_TOKEN` (read:packages), `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`,
`KEY_PASSWORD`.

## Support the Project

Reverse-engineering obfuscated APKs, tracing encrypted code assets, and maintaining working patches whenever new builds drop takes hours of manual decompilation and testing—all maintained solo in my free time with **zero paywalls, no shady link shorteners, and no hidden adware**.

If these patches saved you from annoying ads, trackers, or broken update prompts, consider buying me a coffee. Even **$3 or $5** directly supports late-night reverse-engineering sessions and keeps these open-source Morphe patches free and updated for everyone.

<div align="center">

<a href="https://buymeacoffee.com/ovi33" target="_blank">
  <img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me A Coffee" height="64" />
</a>

<br/>

**Direct link:** [buymeacoffee.com/ovi33](https://buymeacoffee.com/ovi33) · No account required

</div>

## Credits and licence

Licensed under the **GNU General Public License v3.0**. See [LICENSE](LICENSE) and [NOTICE](NOTICE).

Thanks to the Morphe project, WaggBR/Wagg13Patch_Morphe (prior art for the InstaPrime premium and
update-check mechanics), and the ReVanced project.
