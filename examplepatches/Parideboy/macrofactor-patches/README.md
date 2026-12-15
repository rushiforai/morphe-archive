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
> **[v1.6.3](https://github.com/Parideboy/morphe-patch-bundle/releases/tag/v1.6.3)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;5 patches total
<details open>
<summary>📦 MacroFactor&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 5.8.11 | 5.8.13 |
| :---: | :---: |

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

| 4.10.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Pro](#unlock-pro) | Reports an active RevenueCat entitlement to the Flutter layer, unlocking the Pro surfaces the app computes on-device (Pro badge, paywall bypass, report customization). Pro work executed by Targapp's backend (AI report compilation, revision requests) still requires a real subscription. |  |

</details>

<details open>
<summary>📦 Tovo&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 2.0.3 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Pro](#unlock-pro) | Unlocks Tovo Pro surfaces computed on the device (paywall bypass, Pro badge, garage and tracking features gated behind the subscription) by reporting the Superwall subscription as active and running the app's paywall callbacks immediately. Features Tovo serves only to subscribed accounts from its backend can still stay locked. |  |

</details>

<!-- PATCHES_END -->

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
