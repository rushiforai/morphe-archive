<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="assets/kazexor-banner-dark.svg">
  <source media="(prefers-color-scheme: light)" srcset="assets/kazexor-banner-light.svg">
  <img alt="KazeXor Patches — Aurora X0R v5.1" src="assets/kazexor-banner-dark.svg" width="100%">
</picture>

# Hướng Dẫn Đóng Góp · Contributing Guide

### Kiến Trúc Clean-Room 100% · Quy Trình `dev`-First · Tiêu Chuẩn 100% Non-Root

<p>
  <img src="https://img.shields.io/badge/Android_API-26%2B_Zero_Violations-10B981?style=for-the-badge&logo=android&logoColor=white" alt="API 26+">
  <img src="https://img.shields.io/badge/License-GPL--3.0_%C2%A77(b%2Fc)-8B5CF6?style=for-the-badge" alt="GPL-3.0">
</p>

<p>
  <strong>
    <a href="#workflow">⚡ Workflow</a> &nbsp;&middot;&nbsp;
    <a href="#vi">🇻🇳 Tiếng Việt</a> &nbsp;&middot;&nbsp;
    <a href="#en">🇬🇧 English</a> &nbsp;&middot;&nbsp;
    <a href="#verification">🧪 3-Tier Verification</a> &nbsp;&middot;&nbsp;
    <a href="#commits">🔖 Commit Conventions</a>
  </strong>
</p>

<p>
  <sub>
    <a href="../README.md">README</a> &middot;
    <a href="../PATCHES.md">Patch Catalog</a> &middot;
    <a href="SUPPORT.md">Support</a> &middot;
    <a href="SECURITY.md">Security</a> &middot;
    <a href="CODE_OF_CONDUCT.md">Code of Conduct</a> &middot;
    <a href="PULL_REQUEST_TEMPLATE.md">PR Template</a>
  </sub>
</p>

</div>

---

<a id="workflow"></a>

## ⚡ Vòng Đời Đóng Góp / End-to-End Contribution Lifecycle

```mermaid
flowchart LR
    A["1. Fork & Branch from dev<br/>feat/ • fix/ • perf/ • docs/"] --> B["2. Clean-Room Build<br/>Zero R8 • API 26+<br/>Live ON/OFF Switch"]
    B --> C["3. Tier 1 Check<br/>Gradle Build + Tests<br/>AnimalSniffer API 26"]
    C --> D["4. Tier 2 Check<br/>Provenance, L10n &<br/>Automated CI Gates"]
    D --> E["5. Tier 3 Check<br/>Morphe --validate<br/>Non-Root ART 0 Err"]
    E --> F["6. Open PR → dev<br/>Bilingual Checklist<br/>+ Real Evidence"]
    F --> G["7. Promote dev → main<br/>24-48h Validation<br/>Stable Release + SLSA"]
```

---

<a id="vi"></a>

## 🇻🇳 Tiếng Việt

Cảm ơn bạn đã đồng hành xây dựng **KazeXor Patches** — hệ sinh thái bản vá Android **100% Non-Root & 100% Clean-Room** tương thích **Morphe** ([danh mục bản vá](../PATCHES.md) tích hợp **Aurora X0R v5.1 Spatial Glass**, **222 ngôn ngữ / 17 RTL**, và **Trung tâm Hỗ trợ & Chẩn đoán Thông minh**). Mọi thay đổi phát triển mới **bắt buộc** đi vào nhánh `dev` (tuyệt đối không commit trực tiếp lên `main`). Xem thêm [`AGENTS.md`](../AGENTS.md) và [`docs/UPSTREAM.md`](../docs/UPSTREAM.md).

> [!TIP]
> Trước khi gửi Pull Request đầu tiên, hãy đọc [Quy tắc Ứng xử](CODE_OF_CONDUCT.md) và [Chính sách Bảo mật](SECURITY.md). Muốn đề xuất tính năng lớn hoặc thêm ứng dụng mới? Mở [**Đề Xuất Tính Năng**](https://github.com/k4z3x0r/kazexor-patches/issues/new?template=feature_request.yml) để chốt thiết kế trước khi code.

### 1. Kiến Trúc Kho Mã Nguồn

| Thư Mục | Vai Trò & Ngăn Xếp Kỹ Thuật |
| :--- | :--- |
| `patches/` | Định nghĩa bản vá **Kotlin** (`Morphe Patcher`, JVM 11/21), Fingerprint cấu trúc (`Zero Hardcoded R8`), biến đổi DEX/Smali & tài nguyên. |
| `extensions/` | Thư viện runtime **Java** nén R8 cho các ứng dụng được hỗ trợ, tuân thủ cứng **Android API 26+** (`AnimalSniffer` = `0` vi phạm). |
| `shared-ui/` | Hệ thiết kế **Aurora X0R v5.1 Spatial Glass** (Bento Hub, `120Hz`, Blur API 31+, nút nổi `X0R` mặc định TẮT, **222 ngôn ngữ / 17 RTL**, `AuroraRedactor`). |
| `native/` | Thư viện native AArch64 tự viết (như `libkxguard.so` cho Netflix). |
| `scripts/` | Bộ cửa ải kiểm định tự động (Provenance, Quality, Bytecode, Localization, Performance) chạy đồng bộ giữa máy cục bộ và CI. |

### 2. Quy Trình Đóng Góp Nhanh

<details open>
<summary><strong>Kịch bản A — Thêm bản vá mới hoặc sửa lỗi (Bug Fix / New Patch)</strong></summary>

1. Tạo nhánh sạch từ **`dev`**: `git checkout dev && git pull && git checkout -b feat/<app>-<slug>` (hoặc `fix/<app>-<issue>`).
2. Thiết kế **100% Clean-Room** bằng Fingerprint cấu trúc (cấm `LX/...`, `Lp/...`, `0x7f......`), giữ nút nổi `X0R` mặc định TẮT, và khóa UI bằng `isApplied(...)` (`Zero Dead Hub Controls`).
3. Mọi bản vá bật/tắt sống phải khai báo `default = true` trong Morphe và mặc định công tắc trong app an toàn, hoàn nguyên sạch khi TẮT.
4. Chạy [Bộ Kiểm Định 3 Tầng](#verification) và mở PR nhắm vào **`dev`**.

</details>

<details>
<summary><strong>Kịch bản B — Hiệu đính bản dịch (222 ngôn ngữ / 17 RTL)</strong></summary>

1. Cập nhật chuỗi nguồn trong `shared-ui/` và giữ nguyên mọi placeholder (`%s`, `%d`, `%1$s`) cũng như ký tự BiDi (`\u2066...\u2069`) cho 17 ngôn ngữ RTL.
2. Chạy `python3 scripts/localization_quality_gate.py --root . --strict` để đảm bảo `0` lỗi trước khi tạo PR vào `dev`.

</details>

### 3. Bất Biến Kỹ Thuật & Bảo Mật (Bắt Buộc 100%)

> [!CAUTION]
> **Ranh giới đỏ — PR vi phạm bất kỳ mục nào sau đây sẽ bị từ chối tự động:**
> - **100% Non-Root Production:** Cấm phụ thuộc `su`, Magisk, KernelSU, LSPosed/Xposed, `Runtime.exec`, `SYSTEM_ALERT_WINDOW`, `WRITE_SETTINGS`, `QUERY_ALL_PACKAGES`, `MANAGE_EXTERNAL_STORAGE`.
> - **Chính sách & Công bằng:** Cấm crack gói trả phí (VIP/Pro/Nitro/Premium/Super/WARP+), phá Widevine DRM / Play Billing / Play Integrity, xóa watermark bản quyền, phá View-Once hoặc cheat game trực tuyến.
> - **100% Clean-Room & Bản quyền:** Tuyệt đối không sao chép mã nguồn bên thứ ba chưa được phép; mọi ghi công tuân thủ `GPL-3.0 §7(b)/(c)` và `scripts/provenance_attribution_gate.py --strict`.
> - **Không đẩy tệp nhạy cảm:** Cấm commit APK/APKM/XAPK, keystore (`.keystore`/`.jks`), khóa riêng tư, `.env`, hoặc API token.

---

<a id="en"></a>

## 🇬🇧 English

Thank you for contributing to **KazeXor Patches** — an open-source, **100% Non-Root & 100% Clean-Room** Android patch ecosystem for **Morphe** ([patch catalog](../PATCHES.md), unified under **Aurora X0R v5.1 Spatial Glass**, **222 languages / 17 RTL**, and an in-app **Smart Support & Diagnostics Center**). All development pull requests must branch from and target **`dev`** — never commit directly to `main`. See [`AGENTS.md`](../AGENTS.md) and [`docs/UPSTREAM.md`](../docs/UPSTREAM.md).

### 1. Repository Architecture

| Directory | Responsibility & Stack |
| :--- | :--- |
| `patches/` | **Kotlin** Morphe Patcher definitions, structural fingerprints (`Zero Hardcoded R8`), DEX/Smali & resource transformations. |
| `extensions/` | R8-minified **Java** runtime extensions for supported apps, strictly **Android API 26+** verified via `AnimalSniffer`. |
| `shared-ui/` | **Aurora X0R v5.1 Spatial Glass** design system (Bento Hub, `120Hz`, API 31+ Blur, floating `X0R` pill default OFF, **222 languages / 17 RTL**, `AuroraRedactor`). |
| `native/` | Clean-room native AArch64 libraries (e.g. `libkxguard.so` for Netflix). |
| `scripts/` | Automated provenance, quality, bytecode, security, and localization CI gates enforced identically locally and in GitHub Actions. |

### 2. Non-Negotiable Standards

> [!CAUTION]
> **Hard Rejection Criteria:** PRs depending on root (`su`/Magisk/KernelSU/LSPosed), invasive permissions (`SYSTEM_ALERT_WINDOW`, `WRITE_SETTINGS`, `QUERY_ALL_PACKAGES`, `MANAGE_EXTERNAL_STORAGE`), prohibited bypasses (paid-tier cracks, Widevine DRM, Play Billing/Integrity, licensed watermarks, View-Once bypasses, live-match cheats), copied third-party code, or committed APKs/secrets will be rejected.

- **Zero Hardcoded Obfuscation:** Never hardcode `LX/...`, `Lp/...`, or `0x7f......` hex IDs; use structural fingerprints and dynamic lookups.
- **Bytecode & API 26+ Safety:** Guard `RETURN_VOID` parameter hooks via `ReturnVoidSafety` / `ReturnHookSafety`; outline API 28–35+ calls into `Api28`..`Api33` static helper classes.
- **Smart Defaults & Zero Dead Controls:** Live-toggleable patches declare `default = true` in Morphe with safe OFF defaults in-app; gate every hub control with `isApplied(...)` or feature bitmasks.

---

<a id="verification"></a>

## 🧪 Quy Trình Kiểm Chứng 3 Tầng / 3-Tier Local Verification

### Tier 1 — Gradle Build, Unit Tests, AnimalSniffer API 26 & Catalog
```bash
./gradlew test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList --no-daemon
```

### Tier 2 — Automated CI Quality, Provenance & Localization Gates
```bash
python3 scripts/provenance_attribution_gate.py --strict
python3 scripts/portfolio_quality_gate.py --root . --strict-warnings
python3 scripts/localization_quality_gate.py --root . --strict
python3 scripts/verify_return_hooks_audit.py --root . --strict
```

### Tier 3 — Real Stock APK & Non-Root ART Verification *(Bytecode / UI Changes)*
1. Vá APK gốc bằng **Morphe CLI** với `--validate` (**cấm `--force`**) và kiểm tra chữ ký qua `apksigner verify --print-certs`.
2. Xác minh cài đặt, **0 `VerifyError`**, **0 crash Logcat**, và khả năng bật/tắt sống trên thiết bị Android Non-Root thật.

---

<a id="commits"></a>

## 🔖 Quy Ước Nhánh & Commit / Branching & Conventional Commits

| Prefix | Example | Automated Release Impact |
| :--- | :--- | :--- |
| `feat(<scope>):` | `feat(locket): add 2.4.1 Media3 long-video bitrate guard` | **Minor** release (`1.X.0`) + `.mpp` Attestation |
| `fix(<scope>):` | `fix(zalo): clamp mini chat floating touch bounds` | **Patch** release (`1.x.Y`) + `.mpp` Attestation |
| `perf(<scope>):` | `perf(messenger): offload recalled vault index to IO pool` | **Patch** release (`1.x.Y`) + `.mpp` Attestation |
| `docs(<scope>):` | `docs(github): upgrade bilingual issue templates` | **No** version bump |
| `ci(<scope>):` / `chore(<scope>):` | `chore(warp1111): update supported APK metadata` | **No** version bump |

> [!NOTE]
> Mọi PR phát triển phải nhắm vào nhánh **`dev`**. Hoàn thành đầy đủ checklist trong [`.github/PULL_REQUEST_TEMPLATE.md`](PULL_REQUEST_TEMPLATE.md) để đội ngũ duyệt và merge nhanh nhất.
