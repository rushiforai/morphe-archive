# Private SofaBaton

[GitHub Releases](https://github.com/0xc1c4da/private-sofabaton-app/releases) · [License](LICENSE) · [Notices](NOTICE)

## Motivation

I bought myself a Sofabaton X2 and much to my dismay these bastards require a fucking app and an account to use a fucking goddamned remote control.
In an age of Smart TV's spying on us no less!  

I was able to setup my hub, the remote and the app without user registration or any telemetry. 

I made this for myself, maybe someone else would benefit.

An independent Morphe patch bundle for the SofaBaton Android app. **Stock sign-in, sessions and hub provisioning remain the default.** An optional, off-by-default **Account-free setup** patch makes sign-in optional when explicitly selected. No SofaBaton APK is distributed here.

## Install

In [Morphe Manager](https://morphe.software), tap the button to add **Private SofaBaton** as a patch source:

<a href="https://morphe.software/add-source?github=0xc1c4da/private-sofabaton-app">
  <img src="docs/images/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

The button needs a published patch bundle. If [GitHub Releases](https://github.com/0xc1c4da/private-sofabaton-app/releases) has no stable `.mpp` yet, you can [build and import one locally](#build-from-a-clean-checkout) for testing.

To add the source manually in Manager (**Sources → + → Remote**) or Morphe Desktop, paste the repository URL:

```text
https://github.com/0xc1c4da/private-sofabaton-app
```

Morphe follows `main` for stable releases. Enable prereleases in the source settings to include previews from `dev`.

1. Obtain the [original SofaBaton 4.1.6 (167) APK](https://apkpure.net/sofabaton-smart-remote/www.romateck.com.u1/download/4.1.6) (`www.romateck.com.u1`, Android 8 or newer, ARM). Use the single APK, not a split, XAPK or previously patched copy. Verify the file SHA-256:
   `c4db3231ce855fd86a1d77f8249720574de1ae5837e9c66155c1203a0601ca9c`.
2. Only load patches you trust: patch code runs on the patching device and changes the app you install. This is not an official Morphe or SofaBaton source. Confirm `0xc1c4da/private-sofabaton-app` and check the signing key against an independently trusted copy. You can also import the `.mpp` file from a release directly. Releases include a detached OpenPGP signature (`.asc`) and SHA-256 checksum alongside the natively signed bundle.
3. Select SofaBaton, choose the original **local file**, review the selections and patch. Sign the output with your own APK signing key. See [tested clients and outstanding checks](docs/testing.md). No automatic APK download or search listing is assumed.

**Before installing:** Android requires the same package and signing key for an in-place update. An APK signed by you cannot update the stock installation. Uninstalling or clearing storage can erase settings, account state and local files. Back up first. Keep your APK key private across updates; it is unrelated to the publisher's bundle signature.

## Patches

<!-- BEGIN MORPHE PATCHES -->

SofaBaton 4.1.6 (167) · Bundle 1.0.0 · Five selected by default · Account-free setup is opt-in

- **Privacy baseline** (Privacy) — Required for all features. Disables reporting, push, chat, surveys, HTTP body logs and automatic update checks. Keeps stock sign-in.
- **Manual updates** (Updates) — Choose Manual or Off separately for app and firmware checks. App checks show release notes only.
- **IR & Bluetooth catalogues** (Online services) — Control online IR and Bluetooth lookups independently and keep manual IR learning available offline.
- **Lighting integrations** (Online services) — Make Hue online discovery, Govee setup and LIFX setup opt-in without disabling local discovery.
- **Encrypted local backup & restore** (Local data) — Replace cloud backup in X2 Settings with encrypted files, merge preview and confirmed restore. Omission leaves stock cloud backup.
- **Account-free setup** (Account) — Seed a local session so sign-in is optional, continue hub setup offline when token refresh fails, and mark the skipped cloud association as expected. A real login still works.

<!-- END MORPHE PATCHES -->

Every nonempty selection includes the privacy baseline. Selecting nothing applies no changes. Baseline alone adds no settings screen. It disables the identified Firebase/push, support/chat, survey, reporting and usage paths, HTTP body logging and automatic update polling. Catalogue SDK startup is deferred until use. This is not a network firewall: account and provisioning requests, enabled services, local discovery, MQTT and hub control still use the network.

## Privacy Preferences

With any optional patch selected, open **Privacy Preferences** on the product chooser or **Me → Settings → Privacy Preferences** on the X2. Only installed groups appear. Reset restores their defaults only. Removing a group hides its saved settings; adding it back in a same-key update can restore them.

- **App and firmware:** independently **Manual** or **Off**, initially Manual. App checks show release notes only. Firmware searches require a tap; installation is separate.
- **IR and Bluetooth databases:** independently **on**. Turning IR off keeps generic local learning and power-key setup without database lookup.
- **Hue online discovery, Govee setup and LIFX setup:** independently **off**. Hue LAN discovery and manual IP remain available. Disabling setup does not revoke prior access or stop saved commands.
- **Local backup:** **on**, manual only. Off blocks local backup without deleting files or falling back to cloud.

**Omitting a patch is different from turning its controls off.** Without an optional patch the corresponding stock actions remain, including interactive updates, catalogue and lighting requests, and potentially **cloud backup**. Permanent privacy protections still apply.

## Account-free setup

Off by default. Select it only if you want to use the app without a SofaBaton account. It seeds a local session when no account is stored, lets hub setup continue offline when the silent token refresh fails, and marks the skipped cloud association as expected during provisioning. It has no runtime controls and adds no settings screen. Signing in with a real account still works and overwrites the seeded session; omitting the patch keeps fully stock sign-in and provisioning.

## Build from a clean checkout

Use [Nix with flakes enabled](https://nix.dev/install-nix.html). The first build downloads tools and dependencies. Review the [Android SDK license](https://developer.android.com/studio/terms) before accepting it. Run the SDK command only if you agree, then enter a fresh shell so it sees the SDK. Unset unrelated `ANDROID_HOME` and `ANDROID_SDK_ROOT` overrides first.

```sh
ANDROID_SDK_ACCEPT_LICENSE=yes make sdk
nix develop -c make test
nix develop -c make bundle
```

These targets need **no APK**. `flake.lock` pins the environment, including JDK 21. The Gradle wrapper, dependency checksums and classpath locks pin the patch build. The wrapper builds the catalogue before Android assembly. Import `patches/build/libs/patches-<version>.mpp` (not the sources or javadoc archive). An unsigned local build is for testing, not publication.

For local verification, supply the original file at the repository root. No `decoded/`, `jadx/`, reference checkout, sequential patches or previous build is needed.

```sh
cp /path/to/original/SofaBaton.apk ./SofaBaton.apk
nix develop -c make verify
nix develop -c make matrix
nix develop -c make reproduce
```

`verify` uses Desktop's CLI with the default selection, validates resources and DEX, and produces `out/SofaBaton-unsigned.apk` and `out/SofaBaton-signed.apk`. It reuses `out/test.keystore` or generates a development key if missing. Its password (`sofabaton-test`) is public; **never use it for distribution**. `matrix` checks all 16 effective selections. Pass `BUNDLE=/absolute/path/to/patches-<version>.mpp` to either target to test that exact artifact without rebuilding. `reproduce` compares unsigned bundle and APK bytes from two independent clean builds on the pinned platform. Signed outputs are separate.

For a custom selection in `nix develop`, for example baseline plus manual updates:

```sh
java -jar "$MORPHE_CLI" patch --patches patches/build/libs/patches-0.1.0.mpp \
  --exclusive --enable "Manual updates" --validate --unsigned --save-original=OFF \
  -o out/manual-unsigned.apk SofaBaton.apk
```

Adjust the filename to the `version` in `gradle.properties`. Local Make targets check the exact file digest. Morphe checks package, version, build code, stock signer, standalone form and expected structure, not every original byte. The original **certificate** SHA-256 is `9982b022ea70284211a7a53a0e7fba95ed3351d2f124a1542a834ae2450d3a3f`.

## Encrypted local backup and restore

Select the backup patch, connect to the X2 (hardware version 3) and open **Local backup & restore**. Choose **Export encrypted backup**, a local destination and a strong passphrase. The picker requests local providers but providers control file storage. Use a folder on the device. The app reopens and decrypts each completed file to verify it. Passphrases are not stored or recoverable.

The `.x2backup` v1 format has a 37-byte authenticated header: `X2AR`, version byte 1, big-endian four-byte plaintext length, random 16-byte salt and random 12-byte nonce. PBKDF2-HMAC-SHA256 (600,000 iterations) derives the AES-256-GCM key; a 16-byte tag follows the ciphertext. Canonical UTF-8 JSON is limited to 16 MiB. Only authenticated, schema-validated snapshots are used. No plaintext temporary file, share key, server upload or cloud fallback is needed.

Coverage: IR, Bluetooth and RF device records, activities, learned keys, power mode, button order, input sources, short/long mappings and macros. Matched records keep local slots and display order; new records append in source order. The archive includes firmware metadata and a hash of the hub ID, not app preferences, account data or Bluetooth pairing material. Re-pair Bluetooth if necessary. Wi-Fi/vendor commands and unknown key types are excluded as whole records, with type and slot retained to flag dependencies. Retry settings are unavailable. This is not a complete hub image.

1. Open the file and enter its passphrase. **Preview** reads the hub without writing. Review additions, in-place edits, skips and exclusions.
2. Resolve duplicates or reused slots by matching a target, keeping its settings, creating a separate record or skipping. Missing dependencies, unresolvable buttons and capacity conflicts block Apply. Existing items support name, icon, visibility, IR channel and device power mode changes. Different key payloads, macros, mappings, inputs or other unproven changes require keeping the target, separating the item or skipping it. Target-only keys and records are retained.
3. Choose a **different** safety file and confirm the operation and passphrase. The app verifies an encrypted copy of the previewed target and re-reads the hub before the first write. It waits for acknowledgements, reads back the result and requests synchronization only after verification.
4. If interrupted, stop other hub activity and reconnect. A final unacknowledged change may already have landed. Open the original or safety file for a **new preview** and verify the hub before proceeding. No automatic retry, rollback, deletion or factory reset occurs. A safety file cannot undo additions.

Restore tests use a simulated hub. Do not rely on real-hardware restore until the [device checks](docs/testing.md) pass.

## Development

Development happens on `dev`. Open feature pull requests against `dev`; `main` is for stable releases. Each release tag identifies the corresponding patch source and build scripts.

See the [migration contract](docs/migration.md), [verification record](docs/testing.md) and [release procedure](docs/releasing.md). `patches-list.json` and the marked section above are generated by `make bundle` and `npm run catalog`. The live channel manifest is separate. Legacy sources remain pending device acceptance and are not inputs to Morphe.

For local X2 RF diagnostics and manual A-OK AC123 waveform tests, see the [standalone x2rf CLI](tools/x2rf/README.md). It does not require an APK build, Home Assistant or a successful learn to test a specification.

## License

[![GNU GPLv3](https://www.gnu.org/graphics/gplv3-127x51.png)](https://www.gnu.org/licenses/gpl-3.0.en.html)

Private SofaBaton patches are free software. You may redistribute and modify them under the [GNU General Public License, version 3](LICENSE) or any later version. Preserve the [NOTICE](NOTICE) file when redistributing source or derivative works. The license does not cover the proprietary SofaBaton app or replace third-party license terms.
