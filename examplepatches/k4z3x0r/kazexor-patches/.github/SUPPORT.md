<div align="center">

# Support & Troubleshooting / Trung Tâm Hỗ Trợ

### Getting Help Fast & Safely with KazeXor Patches

<p>
  <img src="https://img.shields.io/badge/In--App%20Hub-Aurora%20Support%20Center-6366F1?style=for-the-badge" alt="Aurora Support Center">
  <img src="https://img.shields.io/badge/Diagnostics-Auto--Redacted%20PII-10B981?style=for-the-badge" alt="Auto-Redacted Diagnostics">
  <img src="https://img.shields.io/badge/Support-Bilingual%20VI%20%2F%20EN-06B6D4?style=for-the-badge" alt="Bilingual Support">
</p>

<p>
  <sub>
    <a href="../README.md">README</a> &middot;
    <a href="../PATCHES.md">Full Patch Catalog</a> &middot;
    <a href="CONTRIBUTING.md">Contributing</a> &middot;
    <a href="SECURITY.md">Security Policy</a> &middot;
    <a href="CODE_OF_CONDUCT.md">Code of Conduct</a>
  </sub>
</p>

</div>

---

## Choose the Right Support Channel / Chọn Đúng Kênh Hỗ Trợ

| Need / Nhu Cầu | Best Channel / Kênh Phù Hợp Nhất |
| :--- | :--- |
| **App crash, broken switch, or patch failure** *(Lỗi crash, công tắc không hoạt động, lỗi khi vá)* | 1. Open **In-App Aurora X0R &rarr; Support & Diagnostics Center** to export a redacted diagnostic summary.<br>2. Submit a structured [**Bug Report**](https://github.com/k4z3x0r/kazexor-patches/issues/new?template=bug_report.yml). |
| **New feature or app request** *(Đề xuất tính năng / ứng dụng mới)* | Submit a structured [**Feature Request**](https://github.com/k4z3x0r/kazexor-patches/issues/new?template=feature_request.yml) after checking existing Issues and [`PATCHES.md`](../PATCHES.md). |
| **Security vulnerability or privacy leak** *(Lỗ hổng bảo mật / lộ dữ liệu)* | **Do NOT open a public Issue.** Use [**GitHub Private Security Advisories**](https://github.com/k4z3x0r/kazexor-patches/security/advisories/new) per [`SECURITY.md`](SECURITY.md). |
| **Direct developer inquiry / conduct report** *(Liên hệ trực tiếp nhà phát triển)* | Email `nguyenngocanhtuwork@gmail.com` (explicitly user-initiated; never send unredacted passwords/cookies). |

---

## Fast 4-Step Troubleshooting Checklist / Kiểm Tra Nhanh 4 Bước Trước Khi Báo Lỗi

1. **Verify Exact Stock APK Version:** Confirm your stock APK version matches the exact supported version in the [Live App Index](../README.md#supported-apps) and was acquired unmodified from **Google Play** or **APKMirror**.
2. **Isolate with `Master Pause` / Safe Mode:** Toggle **`Master Pause`** inside **Aurora X0R** to check whether the issue originates from a KazeXor patch or the unmodified upstream app.
3. **Check Coexistence & Play Store Overwrites:** If a patched app suddenly loses features, Google Play may have auto-updated over it — enable **Disable Play Store auto-updates** or the app's **Clone** patch when repatching.
4. **Export Clean Diagnostics:** Open **Aurora X0R &rarr; Support & Diagnostics Center &rarr; Export (`TXT`/`JSON`/`ZIP`)** — `AuroraRedactor` automatically scrubs tokens, cookies, and PII before you copy or attach it.

> [!WARNING]
> **Protect Your Privacy Before Posting Publicly:** Always inspect screenshots, screen recordings, and raw Logcat dumps to make sure personal phone numbers, email addresses, session tokens, cookies, private messages, or proxy credentials are completely removed.

---

## Documentation Index / Tài Liệu Tham Khảo Nhanh

- [**Live App Index & Quick Start**](../README.md) — Morphe Manager setup, `gh attestation verify`, and 19-app overview
- [**Complete Patch Catalog (`PATCHES.md`)**](../PATCHES.md) — Every patch name, option, and compatible version across 19 package channels
- [**Aurora X0R v4.0 Design System**](../docs/AURORA_DESIGN_SYSTEM.md) — Themes, WCAG 2.2 AA contrast, AGSL shader, and performance profiles
- [**222-Language Localization Guide**](../docs/LOCALIZATION_GUIDE.md) — 222 distinct languages (248 locales), 17 RTL scripts, and translation workflow
- [**Privacy & Diagnostics Architecture**](../docs/PRIVACY_AND_DIAGNOSTICS.md) — `AuroraRedactor`, Safe Recovery Mode, and zero-telemetry design
- [**Android 7–18 Compatibility Matrix**](../docs/ANDROID_COMPATIBILITY_MATRIX.md) — Verified API coverage and non-root acceptance matrix
