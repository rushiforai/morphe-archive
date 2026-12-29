# Install with Morphe

Start with the original APK for the [supported app version](../../README.md#supported-apps).
For an update, keep the installed app and follow the [signing-key steps](#already-have-a-patched-version). Reuse its
**Spoof client** settings. The patched apps require Android 7.0 or later, and Morphe Manager needs Android 8.0.

## Morphe Manager

1. Open **Sources → +**, enter `https://github.com/edbfi/apk-patches` and tap **Add**.
2. To customize your patch selection, enable **Settings → Expert mode** before selecting the APK.
3. Select the original APK. Simple mode starts automatically. In Expert mode, choose your patches and options, then tap **Patch**.
4. Tap **Install** when patching finishes.

<a name="already-have-a-patched-version"></a>

<details>
<summary>Updating an app patched by another tool</summary>

Import the original APK signing key in **Settings → Signing key → Import** before patching.
In ReVanced Manager, open **Settings → Import & export → Keystore**, note the alias and password, and tap **Export**.
Select that file in Morphe Manager and enter the alias and password if prompted. Keep the export as a backup.

For custom **Spoof client** settings, enable **Settings → Expert mode** and enter the same values on the patch selection
screen. If you change clients, remove and re-add your accounts as described for [rif](../rifisfun.md#spoof-client)
or [Sync](../syncforreddit.md#spoof-client).

</details>

## Morphe CLI

Use Java 21 or newer. Download the [latest stable Morphe desktop JAR](https://github.com/MorpheApp/morphe-desktop/releases/latest)
and use its version in the command:

```sh
java -jar morphe-desktop-VERSION-all.jar patch -p https://github.com/edbfi/apk-patches app.apk
```

Install the output APK. For updates, supply the original keystore with `--keystore`,
`--keystore-entry-alias`, `--keystore-password` and `--keystore-entry-password`.

## Verify a download

Manager and CLI verify remote bundles. Before passing a local bundle with `-p patches-X.Y.Z.mpp`, download its
[`.mldsa87.sig` signature](https://github.com/edbfi/apk-patches/releases) and the
[release public key](../../keys/release-mldsa87.pub.pem). With OpenSSL 3.5 or newer, replace every `X.Y.Z` and run:

```sh
openssl pkeyutl -verify -rawin -pubin -inkey release-mldsa87.pub.pem -pkeyopt context-string:edbfi/apk-patches/vX.Y.Z/patches-X.Y.Z.mpp -in patches-X.Y.Z.mpp -sigfile patches-X.Y.Z.mpp.mldsa87.sig
gh attestation verify patches-X.Y.Z.mpp --repo edbfi/apk-patches
```

Releases up to v0.6.0 have a GPG `.asc` signature instead. Verify it with the [old public key](../../keys/release-signing.asc),
fingerprint `7B40 A51F C15C 376F 09D1 6979 893C 92F2 3E64 7FC8`:

```sh
gpg --import release-signing.asc
gpg --verify patches-X.Y.Z.mpp.asc patches-X.Y.Z.mpp
```

`gh attestation verify` works for every `.mpp` release that has a `.sigstore.json` file.

<details>
<summary>Updating the bundle signer from v0.4.0 to v0.5.0</summary>

Re-add the source in Manager and check that **Signed by** changes from `bb0f 2749 5a09 70ea` to `655a fbc8 7122 68b2`.
For the CLI, open `patches/edbfi-apk-patches/` under the data root printed by the CLI. Replace `signing.key` with
[the v0.5.0 public key](https://github.com/edbfi/apk-patches/blob/v0.5.0/keys/morphe-signing.pub) and retry.

</details>
