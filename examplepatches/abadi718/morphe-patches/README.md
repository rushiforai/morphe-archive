<div align="center">

# 🧩 Abadi Patches

Custom [Morphe](https://morphe.software) patches for Android apps.

<a href="https://morphe.software/add-source?github=abadi718/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

</div>

---

## 📦 Installation

1. Tap **Add to Morphe** above, or manually add this repository URL in **Morphe Manager**:
   ```text
   https://github.com/abadi718/morphe-patches
   ```
2. Select your target app and apply the patches you want.

> [!NOTE]
> **Microsoft Teams & Work Accounts:** Non-root patching re-signs the APK with a custom key. Personal accounts work normally, while corporate accounts enforced by **Microsoft Intune / Company Portal** or **Microsoft Authenticator** may reject re-signed APKs.

---

## 🩹 Available Patches

<!-- PATCHES_START -->
> **[v1.1.3](https://github.com/abadi718/morphe-patches/releases/tag/v1.1.3)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Microsoft Teams**](PATCHES.md#microsoft-teams-commicrosoftteams) | 1 | — | [`com.microsoft.teams`](https://play.google.com/store/apps/details?id=com.microsoft.teams) |
<!-- PATCHES_END -->

---

## 🛠️ Building Locally

```bash
./gradlew buildAndroid
```

The compiled `.mpp` bundle is output to `patches/build/libs/patches-*.mpp` and can be applied with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) or Morphe Manager.

---

## 📜 License

Licensed under the [GNU General Public License v3.0](LICENSE).
