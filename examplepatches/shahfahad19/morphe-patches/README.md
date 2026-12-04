<div align="center">

<img src="patches-bundle.png" alt="Morphe Patches" width="120" height="120" />

# 🧩 Morphe Patches

**Custom bytecode and resource patches built for [Morphe](https://morphe.software).**

[![Latest Release](https://img.shields.io/github/v/release/shahfahad19/morphe-patches?style=for-the-badge&logo=github&label=Release&color=6366f1)](https://github.com/shahfahad19/morphe-patches/releases/latest)
[![Build Status](https://img.shields.io/github/actions/workflow/status/shahfahad19/morphe-patches/release.yml?style=for-the-badge&logo=githubactions&label=Build)](https://github.com/shahfahad19/morphe-patches/actions)
[![License](https://img.shields.io/github/license/shahfahad19/morphe-patches?style=for-the-badge&color=10b981)](LICENSE)

<br />

<a href="https://morphe.software/add-source?github=shahfahad19/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="52" />
</a>

</div>

---

## ✨ Features

- **Fingerprint-Driven Patching:** Uses resilient method fingerprints rather than hardcoded offsets to remain compatible across minor app updates.
- **Automated CI Releases:** Every `fix:` or `feat:` commit automatically compiles, packages, and publishes updated `.mpp` bundles via GitHub Actions and `semantic-release`.
- **Clean Integration:** Built directly on the official `app.morphe.patches` Gradle toolchain with zero external bloat.

---

## 🚀 Quick Start

### Option 1: One-Tap Import (Recommended)
1. Install **Morphe Manager** on your Android device.
2. Tap the **Add to Morphe** button above to import this repository automatically.
3. Select your target app, choose the available patches, and tap **Patch**.

### Option 2: Manual Source Setup
1. Open **Morphe Manager** and navigate to **Sources** $\rightarrow$ **`+`**.
2. Paste the repository URL:
   ```text
   [https://github.com/shahfahad19/morphe-patches](https://github.com/shahfahad19/morphe-patches)
   
