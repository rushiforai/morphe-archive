<p align="center">
  <img src="assets/apk-patches.svg" alt="apk-patches logo" width="160" height="160">
</p>
<h1 align="center">apk-patches</h1>
<p align="center"><strong>Signed patches for Android apps, for Morphe and Reseam.</strong></p>
<p align="center">
  <a href="https://github.com/edbfi/apk-patches/blob/main/LICENSE">
    <img src="https://img.shields.io/badge/license-AGPL--3.0--or--later-blue?style=flat" alt="License: AGPL-3.0-or-later">
  </a>
  <a href="https://github.com/JetBrains/kotlin" title="Kotlin source">
    <img src="https://img.shields.io/badge/Kotlin-7F52FF?style=flat&amp;logo=kotlin&amp;logoColor=white" alt="Kotlin">
  </a>
  <a href="https://github.com/MorpheApp/morphe-patcher" title="Morphe Patcher framework source">
    <img src="https://img.shields.io/badge/Morphe-1C1B1F?style=flat" alt="Morphe">
  </a>
  <a href="https://android.googlesource.com/platform/manifest" title="Android Open Source Project source manifest">
    <img src="https://img.shields.io/badge/Android-3DDC84?style=flat&amp;logo=android&amp;logoColor=black" alt="Android">
  </a>
  <a href="https://github.com/edbfi/apk-patches/actions/workflows/ci.yml?query=branch%3Amain"><img src="https://img.shields.io/github/actions/workflow/status/edbfi/apk-patches/ci.yml?branch=main&amp;event=push&amp;label=CI&amp;style=flat" alt="CI"></a>
</p>

Install the [Morphe release](#morphe-manager) or build the [Reseam preview](#reseam-preview) locally.

> [!IMPORTANT]
> **The edbfi patches for ReVanced are deprecated.** Fixes and new patches go to Morphe and Reseam.
> Releases will continue to include the frozen `.rvp` and its Manager feed until the bundle is retired.
> To keep your app data and Reddit login when you switch, follow the [update instructions](#install).
> Earlier bundles remain in [Releases](https://github.com/edbfi/apk-patches/releases), with
> [archived installation instructions](https://github.com/edbfi/apk-patches/blob/v0.4.0/README.md#install).

## Supported apps

| App | Package | Morphe | Reseam preview |
| --- | --- | --- | --- |
| rif is fun | `com.andrewshu.android.reddit` | [12 patches](docs/rifisfun.md) | [12 patches](docs/rifisfun.md) |
| Sync for Reddit | `com.laurencedawson.reddit_sync` | [15 patches](docs/syncforreddit.md) | [15 patches](docs/syncforreddit.md) |

Each link opens the app's page with its patches, options, known issues and app versions. Morphe and Reseam share one
page per app: what both editions have in common comes first, and each edition's own details follow in a section you can
expand.

**Patch the version listed for your edition.** Morphe CLI skips patches on other versions unless you force them, and
Morphe Manager asks you to confirm.

## Install

Use a manager on your phone or a CLI on a computer. Start with the original APK for the version on the app's page.

**Updating an existing installation?** Sign the update with the same APK signing key to keep the app's data.
Reuse your **Spoof client** settings, including the OAuth client ID, redirect URI and User-Agent, to keep your Reddit
login. If you change clients, remove and re-add your accounts as described for
[rif](docs/rifisfun.md#spoof-client) or [Sync](docs/syncforreddit.md#spoof-client).

### Morphe Manager

1. Open **Sources**, tap **+**, paste this URL and tap **Add**:

   ```text
   https://github.com/edbfi/apk-patches
   ```

2. If another tool patched the app on your phone, [give Morphe Manager that tool's key](#already-have-a-patched-version)
   first.
3. Pick the app's APK and patch. Morphe Manager's own **Morphe Patches** has no patches for these apps, so there is
   nothing to untick.

#### Already have a patched version?

Android installs an update only if it is signed with the same key as the app on your phone. Otherwise you must
uninstall the app first, which erases its data. Morphe Manager signs with its own key, so give it the key of the tool
that patched your app before you patch.

To migrate from ReVanced Manager:

1. In ReVanced Manager, open **Settings → Import & export**. Under **Keystore**, note the alias and password, then tap
   **Export**.
2. In Morphe Manager, open **Settings → Signing key**, tap **Import**, pick the exported file and enter the alias and
   password if prompted. Keep the original export as a backup.

If another tool patched it, import that tool's key in Morphe Manager. To set custom **Spoof client** options, enable
**Settings → Expert mode** and configure **Spoof client** on the patch selection screen before patching.

### Morphe CLI

Download `morphe-desktop-<version>-all.jar` from
[Morphe desktop's releases](https://github.com/MorpheApp/morphe-desktop/releases), then:

```sh
java -jar morphe-desktop-<version>-all.jar patch -p https://github.com/edbfi/apk-patches app.apk
```

- For an update, pass the original APK keystore with `--keystore`, `--keystore-entry-alias` and its matching
  password options. Run `patch --help` for option syntax.
- It downloads the latest bundle and checks its signature, as Morphe Manager does.
- It also takes a downloaded file, `-p patches-X.Y.Z.mpp`, but doesn't check a file's signature.
  [Verify it](#verify-a-download) first.
- It signs patched APKs with signature scheme v2 only, so they install on Android 7.0 or later.

### Reseam preview

Use [Reseam Manager 1.5.3](https://github.com/Reseam/manager/releases/tag/v1.5.3) or later. To build a local preview,
put the [Reseam 1.4.0 CLI](https://github.com/Reseam/reseam/releases/tag/v1.4.0) on your `PATH` as `reseam`.
The CLI needs Java 17 or newer. On arm64 Linux, use the x64 JVM and wrapper described in [AGENTS.md](AGENTS.md#reseam-reseam).

For a local preview, generate your own test signer and use its public key in Manager or the CLI.
`just reseam-check` verifies this flow with a temporary key. To keep a test bundle for manual use, run:

```sh
just reseam-build
mkdir -p tmp/reseam-preview
reseam bundle keygen --out tmp/reseam-preview/bundle.key
reseam bundle pubkey --key tmp/reseam-preview/bundle.key > tmp/reseam-preview/bundle.pub
reseam bundle sign --key tmp/reseam-preview/bundle.key \
  --out tmp/reseam-preview/edbfi-patches.reseam reseam/build/reseam/unsigned/edbfi-patches.reseam
```

For Manager, copy the signed `edbfi-patches.reseam` to your phone. Open **Settings → Patch sources → Add patch source**
and pick the file. Compare **Signed by** with the first 16 characters of `tmp/reseam-preview/bundle.pub`, then add the
source. Tap **Pick an APK** and select the original APK.

Once the [latest release](https://github.com/edbfi/apk-patches/releases/latest) includes `patches.json`, you can add
`https://github.com/edbfi/apk-patches/releases/latest/download/patches.json` in the same menu and check the signer
against `keys/reseam-signing.pub` in that release's tag.

For the CLI, pass the full bundle public key:

```sh
reseam patch app.apk --bundle tmp/reseam-preview/edbfi-patches.reseam \
  --trust "$(cat tmp/reseam-preview/bundle.pub)" --output patched.apk
```

Reseam Manager for Android, and the Sync and rif APKs it and the CLI produce, require Android 7.0 or later. Reseam
builds the code it adds to those APKs for Android 7.0 and signs them with APK Signature Scheme v2 only.

Reseam adds crash reporting to patched apps. On the device, Reseam Manager receives reports from the apps it patched.
Open the app's page in Manager, open **Crash reports**, select a crash, and use the copy icon or **Share report**.

To update an existing ECDSA P-256 installation, put its original key and certificate in a
password-protected PKCS#12 (`.p12`) file with a single private-key entry.
In Manager, use **Settings → Signing key → Import**. With the CLI, add
`--keystore signing.p12` to the command above and set `RESEAM_KEYSTORE_PASSWORD` to the
file's password.

If your app was signed by ReVanced Manager, use the [Morphe Manager migration steps](#already-have-a-patched-version)
to keep its data. Morphe Manager imports the exported BKS key directly. Reseam accepts only ECDSA P-256 keys.

If you already have the original RSA key and certificate in a PKCS#12 file, you can use Android SDK Build Tools
to sign Reseam's output. Replace `original-alias` with that key's alias.

```sh
apksigner sign --ks original.p12 --ks-key-alias original-alias --out update.apk patched.apk
```

To get the installed APK, run `adb shell pm path PACKAGE` with the app's package from **Supported apps**. Copy the
path ending in `base.apk`, omit the `package:` prefix, and run `adb pull PATH installed.apk`. Compare the signer
certificate SHA-256 digests before updating. For the ECDSA CLI example, use `patched.apk` in the first command.

```sh
apksigner verify --min-sdk-version 24 --verbose --print-certs update.apk
apksigner verify --min-sdk-version 24 --verbose --print-certs installed.apk
```

## Verify a download

The Morphe bundle is signed with the [public key](keys/release-signing.asc), fingerprint
`7B40 A51F C15C 376F 09D1  6979 893C 92F2 3E64 7FC8`.

**Morphe Manager** and the **Morphe CLI** check the `.mpp` they download and remember its key. They won't install a
later release signed by another key without asking you. In Morphe Manager, the source's **Signed by** reads
`bb0f 2749 5a09 70ea`.

To check a downloaded bundle yourself, download it and its `.asc` from a
[release](https://github.com/edbfi/apk-patches/releases), and the [public key](keys/release-signing.asc), then:

```sh
gpg --import release-signing.asc
gpg --verify patches-X.Y.Z.mpp.asc patches-X.Y.Z.mpp
gh attestation verify patches-X.Y.Z.mpp --repo edbfi/apk-patches
```

The last command needs the [GitHub CLI](https://cli.github.com).

## Report a problem

[Open an issue](https://github.com/edbfi/apk-patches/issues/new/choose) with the form that fits:

- **Patching fails**: patching stops, or the patched APK won't install.
- **Bug in a patched app**: the app misbehaves after patching.

Both forms ask which bundle you patched with and need a log; the form says where to find it.

Report problems with the managers, CLIs or their own patches to the upstream project:
[Morphe](https://github.com/MorpheApp), [Reseam](https://github.com/Reseam) or [ReVanced](https://github.com/ReVanced).

## Request a patch

Use the [Patch request](https://github.com/edbfi/apk-patches/issues/new?template=3-patch-request.yml) form for a new
app or one already supported. Select the editions you want the patch in.

## Contribute

Build commands, patch rules and commit conventions are in [AGENTS.md](AGENTS.md).

## License

Original code and artwork by edbfi are licensed under the [GNU Affero General Public License](LICENSE),
version 3 or (at your option) any later version (`AGPL-3.0-or-later`).

The vendored [REA skill](.agents/skills/reverse-engineer-anything.LICENSE) remains MIT-licensed. The Gradle
wrapper remains Apache-2.0-licensed, and dependencies retain their respective licenses.
