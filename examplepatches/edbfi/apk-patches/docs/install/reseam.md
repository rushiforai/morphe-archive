# Install with Reseam preview

Start with the original APK for the [supported app version](../../README.md#supported-apps).
Manager and the patched apps require Android 7.0 or later. For an update, reuse the installed app's signing key
and **Spoof client** settings.

## Reseam Manager

1. In [Manager 1.5.3](https://github.com/Reseam/manager/releases/tag/v1.5.3) or later, open
   **Settings → Patch sources → Add patch source** and enter:

   ```text
   https://github.com/edbfi/apk-patches/releases/latest/download/patches.json
   ```

2. Compare **Signed by** with the first 16 characters of `keys/reseam-signing.pub` at the release tag. Add the source.
3. Tap **Pick an APK** and select the original APK.
4. Open its patch list, tap **reseam-patches** and turn off **Use for** that app. Manager's own source also patches
   rif and Sync, and with both on, conflicting patches such as **Disable ads** and **Spoof client** are left out.
5. Patch and install. To share a crash log, open the app's page in Manager and select **Crash reports**.

## Reseam CLI

Install the [Reseam 1.7.0 CLI](https://github.com/Reseam/reseam/releases/tag/v1.7.0) as `reseam` on your `PATH`
with 64-bit Java 17 or newer. See the [CLI setup guide](https://github.com/Reseam/reseam/blob/v1.7.0/crates/cli/docs/1_0_install.md).
On arm64 Linux, use the [x64 JVM and wrapper](../../AGENTS.md#reseam-ecosystemsreseam).
Download `edbfi-patches.reseam` from the [release](https://github.com/edbfi/apk-patches/releases/latest)
and `keys/reseam-signing.pub` from its tag. On arm64 Linux, run from the checkout root.
Use the paths to your downloaded files in this command:

```sh
reseam patch app.apk --bundle edbfi-patches.reseam --trust "$(cat reseam-signing.pub)" --output patched.apk
```

Install `patched.apk` on your device.

Reseam checks the bundle's own signature. Releases after v0.6.0 also have a release signature. To check it, download
`edbfi-patches.reseam.mldsa87.sig` and the [release public key](../../keys/release-mldsa87.pub.pem).
With OpenSSL 3.5 or newer, replace `X.Y.Z` and run:

```sh
openssl pkeyutl -verify -rawin -pubin -inkey release-mldsa87.pub.pem -pkeyopt context-string:edbfi/apk-patches/vX.Y.Z/edbfi-patches.reseam -in edbfi-patches.reseam -sigfile edbfi-patches.reseam.mldsa87.sig
```

<details>
<summary>Keep existing app data and Reddit login</summary>

Keep the installed app and match its **Spoof client** options. Keep the CLI-generated `patched.pk8` and `patched.der` beside the output APK.
If the output path changes, pass `--key patched.pk8 --cert patched.der` to sign the update with the same key.

Manager and the CLI accept PKCS#12 files containing an ECDSA P-256 key. Put the original key and certificate
in a password-protected file with one private-key entry. Import it under **Settings → Signing key → Import**, or pass `--keystore signing.p12` to the CLI
and set `RESEAM_KEYSTORE_PASSWORD`.

To reuse a ReVanced Manager BKS export directly, [import it and patch with Morphe Manager](morphe.md#already-have-a-patched-version).
If you have the original RSA key and certificate in PKCS#12 format, you can re-sign the Reseam output with Android
SDK Build Tools:

```sh
apksigner sign --ks original.p12 --ks-key-alias original-alias --out update.apk patched.apk
```

Run `adb shell pm path PACKAGE`, then `adb pull PATH installed.apk` using the path ending in `base.apk` without
the `package:` prefix. Compare certificate SHA-256 digests before updating (use `patched.apk` for ECDSA):

```sh
apksigner verify --min-sdk-version 24 --verbose --print-certs update.apk
apksigner verify --min-sdk-version 24 --verbose --print-certs installed.apk
```

</details>

<details>
<summary>Build a local preview</summary>

From the repository root:

```sh
just reseam-build
mkdir -p tmp/reseam-preview
reseam bundle keygen --out tmp/reseam-preview/bundle.key
reseam bundle pubkey --key tmp/reseam-preview/bundle.key > tmp/reseam-preview/bundle.pub
reseam bundle sign --key tmp/reseam-preview/bundle.key \
  --out tmp/reseam-preview/edbfi-patches.reseam ecosystems/reseam/build/reseam/unsigned/edbfi-patches.reseam
```

Use the signed bundle and `bundle.pub` from `tmp/reseam-preview/` with the CLI command above. In Manager, copy the
bundle to your phone, select it under **Add patch source** and compare **Signed by** with the first 16 characters
of `bundle.pub`.

</details>
