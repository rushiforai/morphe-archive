# Romphe Patches

A collection of Android patches for use with **Morphe Manager**.
Focused changes, exact app versions, and no injected third-party mod code.

[Repository](https://gitlab.com/romphe/patches) · [License](LICENSE)

## Patches

**7 apps · stable targets**

| App | Supported version | Patch | Android |
| --- | --- | --- | --- |
| **bergfex/Ski** | `4.13.0` · code `358`, `4.20.0` · code `468`, `4.21.4` · code `481`, `4.22.0` · code `507`, `4.22.1` · code `509`, `4.22.2` · code `513`, `4.22.5` · code `520` | Local Pro access | 10+ · API 29 (`4.22.2`: 12L+ · API 32) |
| **APKMirror Installer** | `3.0.2 (44-17ea75d)` · code `44` | Local Ultimate status, no ads | 12L+ · API 32 |
| **Drops: Language Learning Games** | `39.18` · code `110391800`, `39.23` · code `110392301`, `41.0` · code `110410000` | Local premium access, no ads | 8.0+ · API 26 |
| **Moneta** | `1.4.0` · code `179178627`, `1.4.1` · code `179645989` | Local Plus access, license-check removal | 10+ · API 29 |
| **Slopes: Ski & Snowboard** | `2026.16` · code `2821`, `2026.19` · code `3662`, `2026.21` · code `3915`, `2026.22` · code `4091`, `2026.23` · code `4131` | Local premium access; remove notification pause action (`2026.21`–`2026.23`) | 8.0+ · API 26 (`2026.21`+: 12L+ · API 32) |
| **Amazon Shopping** | `32.21.0.100` · code `1243270506` | Ad removal, dark mode, price charts, tracking/autoplay/Rufus toggles, link handling, manifest fix | 12+ · API 31 |
| **SCRL** | `2.1` · code `324`, `2.2.1` · code `330` | Local premium access | 12L+ · API 32 |

### bergfex/Ski

- Package: `com.bergfex.mobile.android`.
- Patch: **Unlock premium** — selects the app's local Subscription Pro status.
- The existing upgrade notice in settings is deliberately left unchanged.
- [Technical notes](docs/bergfex-4.13.0-development.md) ·
  [4.20.0 notes](docs/bergfex-4.20.0-development.md) ·
  [4.21.4 notes](docs/bergfex-4.21.4-development.md) ·
  [4.22.0 notes](docs/bergfex-4.22.0-development.md) ·
  [4.22.1 notes](docs/bergfex-4.22.1-development.md) ·
  [4.22.2 notes](docs/bergfex-4.22.2-development.md) ·
  [4.22.5 notes](docs/bergfex-4.22.5-development.md).

### APKMirror Installer

- Package: `com.apkmirror.helper.prod`.
- Patch: **Unlock Ultimate** (`3.0.2 (44-17ea75d)`, code 44) —
  selects the app's local `yearly_3` subscription status for its existing
  premium and ad-control flows.
- Rewritten for the 3.0.2 entitlement flow from rushiforai's 2.0.3 patch;
  obsolete ad-loader, manifest, and install-handler edits are not retained.
- Required companion: also enable **Spoof signature** from the official
  **Morphe Patches** source. Without it, 3.0.2 reports a signature mismatch at
  launch.
- Local Ultimate status is not a genuine purchase or server entitlement.
- [Technical notes](docs/apkmirror-3.0.2-development.md).

### Drops

- Package: `com.languagedrops.drops.international`.
- Patch: **Drops premium without ads** — enables local premium/word-collection
  gates and skips ad loading through the app's own switches.
- Includes the Manager asset-persistence fix.
- [Technical notes](docs/drops-39.18-development.md) ·
  [39.23 notes](docs/drops-39.23-development.md) ·
  [41.0 notes](docs/drops-41.0-development.md).

### Moneta

- Package: `currency.converter.moneta`.
- Patches: **Unlock Plus** — forces the app's local premium views (cached
  flag, live subject publication, premium load result) — and its internal
  PairIP license-check removal dependency.
- Purchases, restore, and server account state are unchanged.
  Arm64 merged-universal input required.
- [Technical notes](docs/moneta-1.4.0-development.md) ·
  [1.4.1 notes](docs/moneta-1.4.1-development.md).

### Slopes

- Package: `com.consumedbycode.slopes`.
- Patches:
  - **Unlock premium** — forces the app's local pass-status gates
    (perpetual expiration instant, active-pass and has-any-pass checks).
  - **Remove notification pause action** (`2026.21`, `2026.22`, `2026.23`) — removes
    the Pause action from the ongoing recording notification and Android 16+
    Live Update while keeping Resume, End, and in-app Pause intact.
- Server-synced features may still require a real entitlement.
- [Technical notes](docs/slopes-2026.19-development.md) ·
  [2026.21 notes](docs/slopes-2026.21-development.md) ·
  [2026.22 notes](docs/slopes-2026.22-development.md) ·
  [2026.23 notes](docs/slopes-2026.23-development.md).

### Amazon Shopping

- Package: `com.amazon.mShop.android.shopping`.
- Patches: remove ads, dark mode, price history charts, disable search-suggestions
  tracking, disable video autoplay, hide Rufus tab, open links externally, and
  fix duplicate manifest permissions.
- Ported from rushiforai's Amazon suite; the ad-block rules in the vendored
  helper derive from amznkiller by hxreborn (GPL-3.0) and are credited in the
  sources.
- [Technical notes](docs/amazon-32.21-development.md).

### SCRL

- Package: `com.appostrophe.scrl`.
- Patch: **Unlock premium** — enables the app's combined local premium state.
- Ported from rushiforai's SCRL 1.33 patch to the restructured 2.1 state flow.
- Server-side purchases and entitlements are unchanged.
- [2.2.1 notes](docs/scrl-2.2.1-development.md).

Only the listed builds are supported.

## Disclaimer

> **⚠️ Legal Notice**
> This project is provided for **educational and research purposes only**. The
> patches in this repository modify third-party applications and may violate
> the terms of service of those applications.
>
> - This project is **not affiliated with** any of the app developers listed
>   above, nor with Morphe.
> - Use these patches **at your own risk**. The author is not responsible for
>   any consequences, including account restrictions or loss of data.
> - These patches only adjust **local, on-device behavior**. They do not grant
>   server-side entitlements, and they do not bypass server-side validation.
> - If you are a developer or rights holder and believe this project infringes
>   on your rights, please open an issue and the relevant patches will be
>   promptly removed.
> - If you find the patched apps useful, **support the original developers**
>   by purchasing legitimate subscriptions.

## Use With Morphe Manager

Morphe Manager accepts GitHub and GitLab repository URLs as patch sources.
Click the button below, or manually add this repository in Manager under
Sources → Add:

<a href="https://morphe.software/add-source?gitlab=romphe/patches">
  <img src="docs/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

```
https://gitlab.com/romphe/patches
```

Manager reads the release metadata (`patches-bundle.json`) from the default
branch, fetches the matching `.mpp` bundle automatically, and notifies you
when a new release is published. Keep the source refreshed to get updates.
Alternatively, apply bundles with Morphe Desktop:

```sh
java -jar morphe-desktop.jar patch -p patches-VERSION.mpp \
  --out app-patched.apk --result-file result.json \
  --temporary-files-path tmp app-original.apk
```

1. Build or download the `.mpp` bundle for the release you want.
2. Merge split APKs/APKMs to a single APK first (e.g. APKEditor).
3. Patch the clean supported input and install the output using your existing
   Manager signing key. Do not uninstall an existing app or clear its data merely
   to resolve a signing conflict.

**Stable:** the default `main` source. Test builds remain on `dev` and require
prerelease support to be enabled.

APKs and signing keys are not distributed with these patch releases. Supply your
own clean inputs; do not patch third-party mods.

## Limits And Troubleshooting

- A local feature unlock is **not a purchase or server-side subscription**.
  Remotely enforced features can still require a real entitlement.
- A remaining purchase label does not establish whether a patch applied. Check
  the selected patch, detailed log, and actual output when diagnosing.
- Re-signing can prevent updating an official installation in place. Preserve
  your application data and signing key.
- When reporting a problem, include the app version/code, source release,
  APK/bundle type, and relevant patch log. Redact credentials and account details.

## Project

- [`patches/`](patches/src/main/kotlin/app) — Kotlin patch implementations.
- [`extensions/`](extensions) — shared Android helper library embedded by some patches.
- [`scripts/`](scripts) — local regression checks.
- [`docs/`](docs) — app-specific development notes.

Based on the official Morphe patches template. Not affiliated with Morphe or the
application vendors. See [LICENSE](LICENSE) and [NOTICE](NOTICE).
