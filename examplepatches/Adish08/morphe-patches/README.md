# Morphe Patches

Custom Morphe patches for Android applications (**AstroSage**, **Blinkist**, **Headway**, **Jain Panchang**, **LingQ**, **One4Wall**, and more).

<a href="https://morphe.software/add-source?github=adish08/morphe-patches">
  <img src="https://github.com/MorpheApp/morphe-patches-template/raw/main/.github/assets/add-to-morphe.svg" alt="Add to Morphe" height="36" />
</a>

---

## 📱 Supported Apps & Patches

### Universal (All Supported Apps)

| Patch | Default | What it does |
|-------|---------|--------------|
| **Disable update check** | on | Sets `android:versionCode` to `2147483647` so Play Store does not prompt for or overwrite the patched app with updates |

### Music Apps (`Lehra Studio Pro/Sarangi/Ultimate`, `Rhythm`, `Perfect Piano`, `ORG 2026`, `Bandish`)

| App | Package | Patches |
|---|---|---|
| **Lehra Studio Pro / Sarangi / Ultimate** | `au.com.lehrastudio.lehrastudio{pro,sarangi,ultimate}` | `Unlock Premium` (`PreferencesManager`), `GmsCore support`, `Disable update check` |
| **Rhythm with Tabla & Tanpura** | `com.psslabs.rhythm` | `Unlock Premium` (`Taal`/`TaalVariation`), `GmsCore support`, `Disable update check` |
| **Perfect Piano** | `com.gamestar.pianoperfect` | `Unlock Premium` (`managed_remove_ad` VIP), `GmsCore support`, `Disable update check` |
| **ORG 2026 (Music Studio)** | `com.sofeh.android.musicstudio3` | `Unlock Premium` (`ms_premium`/`ms_data`/`ms_usbmidi`/`ms_microphone`), `GmsCore support`, `Disable update check` |
| **Bandish** | `com.pm2877.bandish` | `Unlock Premium` (AdMob banner block + RevenueCat), `GmsCore support`, `Disable update check` |

### AstroSage Kundli (`com.ojassoft.astrosage` v32.6+)

| Patch | Default | What it does |
|-------|---------|--------------|
| **Unlock Premium** | on | Forces `CUtils` active user plan to Dhruv/top-tier (plan `11`) and disables plan-gated ads |
| **GmsCore support** | on | Redirects Google Play Services & CredentialManager calls to MicroG/GmsCore (`app.revanced.android.gms`) |

### Blinkist (`com.blinkslabs.blinkist.android` v10.10.13+)

| Patch | Default | What it does |
|-------|---------|--------------|
| **Unlock Premium** | on | Forces `UserAccess.accessType` to `AccessType.PREMIUM` |
| **GmsCore support** | on | Redirects Google Play Services calls to MicroG/GmsCore (`app.revanced.android.gms`) |

### Headway (`com.headway.books` v3.184.0+)

| Patch | Default | What it does |
|-------|---------|--------------|
| **Unlock Premium** | on | Forces `DatabaseUser.isSubscriptionActive` and `isSubscriptionAutoRenewing` to `true` |
| **GmsCore support** | on | Redirects Google Play Services & CredentialManager calls to MicroG/GmsCore (`app.revanced.android.gms`) |

### LingQ (`com.linguist` v7.0.36+)

| Patch | Default | What it does |
|-------|---------|--------------|
| **Unlock Premium** | on | Forces `AccountTier` to `PLUS` (`lifetimePremium=true`), clears `ProfileAccount.cardsLimit`, and marks `SubscriptionDetails` premium flags active |
| **GmsCore support** | on | Redirects Google Play Services calls to MicroG/GmsCore (`app.revanced.android.gms`) for Google login without root |

Compatibility: `com.linguist` `7.0.36`+ (`.apkm` split bundle).

### One4Wall (`one4studio.wallpaper.one4wall` v5.2.44+)

| Patch | Default | What it does |
|-------|---------|--------------|
| **Unlock Pro** | on | Forces `AccessState` status to `ConfirmedPro` and marks RevenueCat entitlements as active |
| **GmsCore support** | on | Redirects Google Play Services calls to MicroG/GmsCore (`app.revanced.android.gms`) for Google login without root |

Compatibility: `one4studio.wallpaper.one4wall` `5.2.44`+ (`.apks` / `.xapk`) — [Download from APKPure](https://apkpure.net/one4wall-ai-wallpapers/one4studio.wallpaper.one4wall/download).

### Jain Panchang (`com.jaindarshan.panchangtithi` v10.2 / v10.4.2)

| Patch | Default | What it does |
|-------|---------|--------------|
| **Premium unlock** | on | Forces `hasActiveSubscriptions` true, injects a fake purchase list via `PurchaseAndroid.Companion.fromJson`, and forces `SharedStorage.set("isPremium", true)` |
| **Remove ads** | on | Stubs full-screen/native `load`, resolves show promises with null, no-ops `BaseAdView.loadAd` / banner `requestAd`, and stubs AdMob mediation adapter entry points |

Compatibility: `com.jaindarshan.panchangtithi` `10.2` (APKS split bundle).

---

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.2.3](https://github.com/Adish08/morphe-patches/releases/tag/v1.2.3)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;40 patches total
<details open>
<summary>📦 One4Wall&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 5.2.44 |
| :---: |
| Verified build for this proof of concept |  |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable update check](#disable-update-check) | Disables Play Store update checks by setting android:versionCode to Int.MAX_VALUE. |  |
| [GmsCore support](#gmscore-support) | Allows One4Wall to use MicroG/GmsCore for Google login without root. |  |
| [Unlock Pro](#unlock-pro) | Forces AccessState status to ConfirmedPro and marks RevenueCat entitlements as active. |  |

</details>

<details open>
<summary>📦 LingQ&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 7.0.36 |
| :---: |
| Verified build |  |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable update check](#disable-update-check) | Disables Play Store update checks by setting android:versionCode to Int.MAX_VALUE. |  |
| [GmsCore support](#gmscore-support) | Allows LingQ to use MicroG/GmsCore for Google login without root. |  |
| [Unlock Premium](#unlock-premium) | Forces LingQ account tier to PLUS with lifetime premium and removes local card limits. |  |

</details>

<details open>
<summary>📦 Jain Panchang&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 10.4.2 | 10.2 |
| :---: | :---: |
| Verified build |  |  |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable update check](#disable-update-check) | Disables Play Store update checks by setting android:versionCode to Int.MAX_VALUE. |  |
| [Premium unlock](#premium-unlock) | Unlocks premium features by faking active subscriptions and purchases. |  |
| [Remove ads](#remove-ads) | Disables banner, interstitial, rewarded, app open, and native ads. |  |

</details>

<details open>
<summary>📦 AstroSage Kundli&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 32.6 |
| :---: |
| Verified build |  |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable update check](#disable-update-check) | Disables Play Store update checks by setting android:versionCode to Int.MAX_VALUE. |  |
| [GmsCore support](#gmscore-support) | Allows AstroSage Kundli to use MicroG/GmsCore for Google login without root. |  |
| [Spoof app identity](#spoof-app-identity) | Spoofs AstroSage original package name and release signature hash for AI chat and login APIs. |  |
| [Unlock Premium](#unlock-premium) | Sets AstroSage active user plan to Dhruv/top-tier (plan 11) and removes plan-gated ads. |  |

</details>

<details open>
<summary>📦 Blinkist&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 10.10.13 |
| :---: |
| Verified build |  |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable update check](#disable-update-check) | Disables Play Store update checks by setting android:versionCode to Int.MAX_VALUE. |  |
| [GmsCore support](#gmscore-support) | Allows Blinkist to use MicroG/GmsCore for Google login without root. |  |
| [Unlock Premium](#unlock-premium) | Forces Blinkist UserAccess.accessType to AccessType.PREMIUM. |  |

</details>

<details open>
<summary>📦 Headway&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 3.184.0 |
| :---: |
| Verified build |  |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable update check](#disable-update-check) | Disables Play Store update checks by setting android:versionCode to Int.MAX_VALUE. |  |
| [GmsCore support](#gmscore-support) | Allows Headway to use MicroG/GmsCore for Google login without root. |  |
| [Unlock Premium](#unlock-premium) | Forces Headway DatabaseUser subscription flags (isSubscriptionActive & autoRenewing) to true. |  |

</details>

<details open>
<summary>📦 Lehra Studio Pro&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 2.8.1 |
| :---: |
| Verified build |  |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable update check](#disable-update-check) | Disables Play Store update checks by setting android:versionCode to Int.MAX_VALUE. |  |
| [GmsCore support](#gmscore-support) | Allows Lehra Studio Pro to use MicroG/GmsCore for Google login without root. |  |
| [Unlock Premium](#unlock-premium) | Forces Lehra Studio Pro/Studio/Subscription/Upgraded flags to true. |  |

</details>

<details open>
<summary>📦 Lehra Studio Sarangi&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 2.6.0 |
| :---: |
| Verified build |  |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable update check](#disable-update-check) | Disables Play Store update checks by setting android:versionCode to Int.MAX_VALUE. |  |
| [GmsCore support](#gmscore-support) | Allows Lehra Studio Sarangi to use MicroG/GmsCore for Google login without root. |  |
| [Unlock Premium](#unlock-premium) | Forces Lehra Studio Pro/Studio/Subscription/Upgraded flags to true. |  |

</details>

<details open>
<summary>📦 Lehra Studio Ultimate&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 3.1.9 |
| :---: |
| Verified build |  |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable update check](#disable-update-check) | Disables Play Store update checks by setting android:versionCode to Int.MAX_VALUE. |  |
| [GmsCore support](#gmscore-support) | Allows Lehra Studio Ultimate to use MicroG/GmsCore for Google login without root. |  |
| [Unlock Premium](#unlock-premium) | Forces Lehra Studio Pro/Studio/Subscription/Upgraded flags to true. |  |

</details>

<details open>
<summary>📦 Rhythm with Tabla & Tanpura&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 6.29.1 |
| :---: |
| Verified build |  |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable update check](#disable-update-check) | Disables Play Store update checks by setting android:versionCode to Int.MAX_VALUE. |  |
| [GmsCore support](#gmscore-support) | Allows Rhythm with Tabla & Tanpura to use MicroG/GmsCore for Google login without root. |  |
| [Unlock Premium](#unlock-premium) | Unlocks all premium Taals and variations in Rhythm with Tabla & Tanpura. |  |

</details>

<details open>
<summary>📦 Perfect Piano&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 7.7.0 |
| :---: |
| Verified build |  |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable update check](#disable-update-check) | Disables Play Store update checks by setting android:versionCode to Int.MAX_VALUE. |  |
| [GmsCore support](#gmscore-support) | Allows Perfect Piano to use MicroG/GmsCore for Google login without root. |  |
| [Unlock Premium](#unlock-premium) | Unlocks VIP / ad-free mode in Perfect Piano. |  |

</details>

<details open>
<summary>📦 ORG 2026 (Music Studio)&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 2026.12.03 |
| :---: |
| Verified build |  |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable update check](#disable-update-check) | Disables Play Store update checks by setting android:versionCode to Int.MAX_VALUE. |  |
| [GmsCore support](#gmscore-support) | Allows ORG 2026 (Music Studio) to use MicroG/GmsCore for Google login without root. |  |
| [Unlock Premium](#unlock-premium) | Unlocks ms_premium, ms_data, ms_usbmidi, and ms_microphone in ORG 2026 / Music Studio. |  |

</details>

<details open>
<summary>📦 Bandish&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 1.6.3 |
| :---: |
| Verified build |  |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable update check](#disable-update-check) | Disables Play Store update checks by setting android:versionCode to Int.MAX_VALUE. |  |
| [GmsCore support](#gmscore-support) | Allows Bandish to use MicroG/GmsCore for Google login without root. |  |
| [Unlock Premium](#unlock-premium) | Disables AdMob banner ads and enables RevenueCat entitlements when present in Bandish. |  |

</details>

<!-- PATCHES_END -->

---

## 📲 How to Apply

### Morphe Manager (Recommended)
1. Tap [Add this source in Morphe Manager](https://morphe.software/add-source?github=adish08/morphe-patches).
2. Select the target application from your device or storage.
3. Choose your desired patches and tap **Patch**.

### Morphe CLI

```bash
java -jar morphe-cli.jar patch \
  --patches=patches-<version>.mpp \
  --keystore=Morphe.keystore \
  --keystore-password=<pass> \
  --keystore-entry-alias=<alias> \
  --keystore-entry-password=<pass> \
  --out=patched.apk \
  target.apks
```

---

## 🛠️ Building Locally

Requires JDK 17+ and an Android SDK (`local.properties` → `sdk.dir`).

```bash
./gradlew buildAndroid
# Output: patches/build/libs/patches-<version>.mpp
```

---

## 📜 License

Morphe Patches are licensed under the [GNU General Public License v3.0](LICENSE) — see [NOTICE](NOTICE) for naming restrictions.
