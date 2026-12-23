# 👋🧩 Morphe Patch Bundle

## ❓ About

A personal [Morphe](https://morphe.software) patch bundle for the Android apps I patch, each one
in its own package:

| App | Package | Patch |
| --- | --- | --- |
| **Tovo** | `com.worldexia.convoy` | Unlock Pro |
| **MacroFactor** | `com.sbs.diet` | Unlock Premium (Root) |
| **MacroFactor Workouts** | `com.sbs.workouts` | Unlock Premium |
| **Hevy** | `com.hevyapp.hevy` | Unlock Pro |
| **Targapp** | `com.targapp.targapp` | Unlock Pro |

Every patch unlocks only what the app decides on the device. Anything the app's backend serves
exclusively to paying accounts (cloud storage, Pro downloads, account-scoped limits, attestation)
stays locked.

> [!IMPORTANT]
> **MacroFactor needs root.** MacroFactor is shielded by Google Play PairIP and its premium patch
> also spoofs the signing certificate hash, so the patched build must be mounted over the genuine
> Play-signed install (`requireRootMount`) — a normal sideload will not run. The other patches work
> as re-signed sideloads.

### How to use these patches

Click here to add these patches to Morphe: https://morphe.software/add-source?github=Parideboy/morphe-patch-bundle

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.10.2](https://github.com/Parideboy/morphe-patch-bundle/releases/tag/v1.10.2)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;9 patches total
<details open>
<summary>📦 Tractive&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 26.50.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable PairIP license check](#disable-pairip-license-check) | Stops PairIP's licensing wrap from checking the APK signature, so a patched (re-signed) build keeps running instead of shutting itself down. |  |
| [Unlock Premium](#unlock-premium) | Unlocks the Tractive Premium surfaces computed on the device (Pro badge, paywall bypass, history, fence, radar and activity screens) by reporting the stored subscription as ACTIVE on the PREMIUM plan. Features Tractive serves only to subscribed accounts from its backend can still stay locked. |  |

</details>

<details open>
<summary>📦 OBDeleven&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 0.108.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock PRO](#unlock-pro) | Reports the ULTIMATE plan to the app's own subscription mapper, unlocking the PRO surfaces it decides on-device (PRO badge, paywall bypass, ad-free layout, online one-click-app list, crash-data and mileage-check sheets). Credits and anything the OBDeleven backend executes for paying accounts still need a real subscription. |  |

</details>

<details open>
<summary>📦 Qustodio&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 182.43.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium](#unlock-premium) | Reports the account as Qustodio Premium Complete to the app's React bundle and turns the backend's `requires_upgrade` feature statuses into `available` locally, unlocking the premium surfaces the app renders from them (upgrade/paywall prompts, feature blocks for AI alerts, social monitoring, calls/messages, YouTube rules, app time limits, saved-place alerts and routines, plus local device/profile limits and badges). Maps use the Google Maps JavaScript API already loaded by the app, so the certificate-restricted native Maps key no longer turns them black on a re-signed install. Data and actions Qustodio serves only to paid accounts from its backend can still stay locked. |  |

</details>

<details open>
<summary>📦 MacroFactor&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 5.8.11 | 5.8.13 | 5.8.17 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium (Root)](#unlock-premium-root) | Unlocks all premium features. Requires root: the patched build must be mounted over the genuine Play-signed install — a re-signed sideload will not work. |  |

</details>

<details open>
<summary>📦 MacroFactor Workouts&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.4.3 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium (Root)](#unlock-premium-root) | Unlocks all premium features. Requires root: the patched build must be mounted over the genuine Play-signed install — a re-signed sideload will not work. |  |

</details>

<details open>
<summary>📦 Hevy&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Pro](#unlock-pro) | Unlocks Hevy's Pro features that run on the device, like unlimited routines and advanced workout analytics, by forcing the Pro store's offline grace-period flag. Features Hevy serves only to subscribed accounts can still stay locked. |  |

</details>

<details open>
<summary>📦 Targapp&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 4.10.0 | 4.10.1 | 4.10.2 | 4.10.3 | 4.11.0 |
| :---: | :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Pro](#unlock-pro) | Reports an active RevenueCat entitlement to the Flutter layer, unlocking the Pro surfaces the app computes on-device (Pro badge, paywall bypass, report customization). Pro work executed by Targapp's backend (AI report compilation, revision requests) still requires a real subscription. |  |

</details>

<details open>
<summary>📦 Tovo&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 2.0.3 | 2.1.0 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Pro](#unlock-pro) | Unlocks Tovo Pro surfaces computed on the device (paywall bypass, Pro badge, garage and tracking features gated behind the subscription) by reporting the Superwall subscription as active and running the app's paywall callbacks immediately. The six Statistiche dashboards are filled from the drives Tovo already recorded on the device. Features Tovo serves only to subscribed accounts from its backend can still stay locked. |  |

</details>

<!-- PATCHES_END -->

## 🧩 Root modules

Patches cannot cover everything: some apps verify their own dex (PairIP) or gate features in a way
only the app data decides. Those get a root module instead.

### Radarbot Premium (data-side, KernelSU / Magisk)

`modules/radarbot-premium/` grants Radarbot's `pro_access`, `gold_access` and `truck_access` by
writing the app's own data — the APK stays the genuine Play-signed build, PairIP and HERE untouched.

1. Install [KernelSU](https://kernelsu.org) (or Magisk) and confirm root works.
2. Copy the module to the device and flash it:
   `adb push modules/radarbot-premium/radarbot-premium.zip /data/local/tmp/`
   then in KernelSU → Modules → *Install from storage* pick that zip (Magisk: `magisk --install-module /data/local/tmp/radarbot-premium.zip`).
   The unpacked folder works too: `adb push modules/radarbot-premium /data/adb/modules/radarbot-premium/`.
3. Reboot. `service.sh` waits for Radarbot's data dir, sets `PRO_UPGRADE_PREF_KEY=true` and re-keys
   the cached RevenueCat entitlement onto the anonymous id the SDK currently uses.
4. Open Radarbot: Premium, Gold and Truck features are unlocked. The script re-applies on every
   boot, so app updates do not take the unlock away.

Verification and logs: `/data/adb/modules/radarbot-premium/run.log` (what the service did on boot)
and `/data/local/tmp/radarbot-module.log` (launch-side output).

Uninstall: remove the module in KernelSU/Magisk and reboot — `uninstall.sh` also drops the iptables
rule and the log file. Nothing in the app is modified permanently, so a reinstall of Radarbot starts
clean.

### OBDeleven PRO (APK mount, KernelSU / Magisk)

`modules/obdeleven-premium/` mounts the `Unlock PRO` build over `com.voltasit.obdeleven`'s Play-signed
`base.apk` instead of installing it. The backend receives Play's signature hash and Play Integrity
tokens unchanged — a plain re-signed APK works too, but it loses both and stops receiving Play
updates.

The two APKs it mounts are not in git (build outputs, ~116 MB). Add them to the module folder
before flashing:

- `com.voltasit.obdeleven.apk` — the patched base APK, 0.108.0
  (`./gradlew :patches:test -Papk=<base.apk> -Pmpp=<bundle>.mpp -Pdump=<out.apk>`)
- `com.voltasit.obdeleven-stock.apk` — the untouched Play base, same version (`pm path`)

Install: push the folder to `/data/adb/modules/obdeleven-premium` (KernelSU picks it up), or drop the
APKs into `obdeleven-premium.zip` and flash that from KernelSU → Modules. Then reboot.

`service.sh` mounts `$module_dir/com.voltasit.obdeleven.apk` over the path it resolves from `pm path`,
re-applies it per process on every boot (Treat Wheel hides it from other apps) and reports failures
through the module description / `action.sh`.

`com.voltasit.obdeleven.basic` (the legacy app) gets the same module under
`modules/obdeleven-basic-premium/`, targeting that package: it mounts
`com.voltasit.obdeleven.basic.apk` (2.18.0) over its `base.apk`. Be aware of what that buys: the build
is PairIP-wrapped, and a re-signed APK dies with `SIGSEGV` in `libpairipcore.so` at the same
instruction even when its dex is left untouched — the wrapper's decryptor is keyed to the original
certificate, so the mount keeps the genuine signature visible to PackageManager (and therefore the
backend) but does not by itself make a patched legacy build runnable. Install and troubleshooting are
identical, module id `obdeleven-basic-premium`.

### 🛠️ Building locally

Prerequisites: JDK 21, an Android SDK (platform + build-tools), and a GitHub personal access
token with `read:packages` — the `app.morphe.patches` plugin resolves
`maven.pkg.github.com/MorpheApp/registry` with those credentials.

1. Point Gradle at your SDK: `local.properties` with `sdk.dir=/path/to/android-sdk`, or export
   `ANDROID_HOME`.
2. Build: `GITHUB_ACTOR=<your-github-user> GITHUB_TOKEN=<pat> ./gradlew buildAndroid`
   (or put `gpr.user`/`gpr.key` in `~/.gradle/gradle.properties`, never in this repo).
3. The built patches bundle is `patches/build/libs/patches-*.mpp`.
4. Patch the `.mpp` file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
   like any other patch bundle.

Only need the bundle? `./gradlew :patches:buildAndroid` skips the extension tests.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

MacroFactor Morphe Patches are licensed under the [GNU General Public License v3.0](LICENSE)
