# 🛡️🧩 RASP Bypass Patches for Morphe

Unofficial [Morphe](https://morphe.software) patches that disable overzealous **RASP** (Runtime Application
Self-Protection) checks in Android apps, so the app opens instead of refusing to run.

> [!CAUTION]
> ## ⚠️ Read this before you install anything
>
> **These patches are for advanced users only. They are not for normal users.**
>
> They remove security checks that an app's developer added on purpose. Use them only if you:
>
> - understand the Android ecosystem (ADB, developer options, accessibility services, sideloading, signing), and
> - **know exactly which apps are installed on your device** and can tell which of them are safe, and
> - accept that you alone are responsible for what happens to your device, accounts and data.
>
> If you do not know what "RASP", "accessibility service" or "developer options" mean, **do not use these patches.**
>
> Do not use them on a device you do not own, to cheat or defraud, to bypass licensing or payment checks,
> or to get around security controls where you have no authorization. A patched banking or payment app
> is only as safe as the device it runs on. If you disable its protection, malware on your device is no
> longer stopped from reading or abusing it.

## ❓ About

Many apps (banking, payments, wallets, DRM and "secure" apps) ship a RASP or anti-tamper SDK that refuses to
start when it sees something it dislikes. The checks are often crude, and they flag legitimate setups:

- **Developer options / USB debugging enabled**: developers and power users keep these on permanently.
- **Accessibility services running**: password managers, screen readers, automation tools and
  assistive apps all use them. The app treats every one of them as a threat.
- **Non-root "malware" false positives**: the app flags harmless developer tools, sideloaded apps,
  automation or debugging utilities as malware, even on an unrooted device.
- **Other environment checks**: ADB over Wi-Fi, mock locations, overlays and similar signals that say
  nothing about whether your device is actually compromised.

This repository holds patches that neutralize these specific checks, **for apps whose checks produce false positives
on a device you control and trust**. Each patch targets one app and one behavior, and does only that.

### What these patches do not do

- They do not bypass logins, payments, licensing, subscriptions or server-side checks.
- They do not hide root, break SafetyNet / Play Integrity attestation, or spoof a device.
- They do not make an app safe. They only stop one local check from blocking you.

## 📲 How to use these patches

1. Make sure you have read the caution above.
2. Click the button below, or add this repo URL manually to Morphe Manager:
   `https://github.com/wasperversa/morphe-rasp-patches`
3. Pick **only** the patches for the apps you actually use, and keep your own backup of the original APK.

<a href="https://morphe.software/add-source?github=wasperversa/morphe-rasp-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.1.0](https://github.com/wasperversa/morphe-rasp-patches/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**8 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Vi App**](PATCHES.md#vi-app-commventusselfcareactivity) | 1 | `10.33.1`, `10.35.0` | [`com.mventus.selfcare.activity`](https://play.google.com/store/apps/details?id=com.mventus.selfcare.activity) |
| 2 | [**YONO SBI**](PATCHES.md#yono-sbi-comsbilotusintouch) | 7 | `experimental 2.30.02` | [`com.sbi.lotusintouch`](https://play.google.com/store/apps/details?id=com.sbi.lotusintouch) |
<!-- PATCHES_END -->

## 🧑‍💻 Development

- **Make all changes on the `dev` branch.** Merge `dev` into `main` (no squash) for a stable release.
- Build locally with `./gradlew buildAndroid`. The bundle is `patches/build/libs/patches-*.mpp`.
  Apply it with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) like any other patch bundle.
- Use [semantic commits](https://www.conventionalcommits.org): `feat:` and `fix:` create a release,
  `chore:` does not.
- Releases are produced only by `release.yml`. Do not hand-edit `patches-list.json`, `patches-bundle.json`,
  `PATCHES.md` or `CHANGELOG.md`, and do not force-push release commits.
- See the [patcher documentation](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/1_patcher_intro.md)
  and the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for fingerprints and patch APIs.

### Contributing a patch

A good patch here is small and honest:

1. One app, one check, one patch. Name what it disables (for example "Disable accessibility service detection").
2. Describe the false positive it fixes in the patch description.
3. Do not touch server-side validation, authentication, payments or licensing.
4. Only target apps you are allowed to modify and have tested on your own device.

## ⚖️ Disclaimer

This project is provided **as is, with no warranty**. It is not affiliated with, endorsed by or authored by
the Morphe project or by any app developer named here. App names are used only to describe compatibility.
Patching an app may violate its terms of service, may get your account restricted, and weakens that app's
protection on your device. You use these patches at your own risk.

## 📜 License

Licensed under the [GNU General Public License v3.0](LICENSE). See [NOTICE](NOTICE) for the Morphe naming terms.
