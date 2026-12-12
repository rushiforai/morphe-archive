<div align="center">

# KazeXor Patches

**Nghiên Cứu Độc Lập & Bộ Bản Vá Android 100% Không Cần Root Cho Hệ Sinh Thái Morphe**

[![Thêm vào Morphe](https://img.shields.io/badge/%E2%9E%95_TH%C3%8AM_V%C3%80O_MORPHE_(1_CH%E1%BA%A0M)-FFB000?style=for-the-badge&logo=android&logoColor=111111)](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches)
[![GPL-3.0 + §7(b)(c)](https://img.shields.io/badge/LICENSE-GPL--3.0_%2B_%C2%A77(b)(c)-1F6FEB?style=for-the-badge)](LICENSE)
![280 Patches · 5 Apps](https://img.shields.io/badge/280_B%E1%BA%A3n_V%C3%A1-5_%E1%BB%A8ng_D%E1%BB%A5ng-10B981?style=for-the-badge)
![100% Non-Root](https://img.shields.io/badge/Non--Root-Android_7--18_(API_24--38)-8B5CF6?style=for-the-badge)
![222 Languages](https://img.shields.io/badge/Aurora_X0R-222_Ng%C3%B4n_Ng%E1%BB%AF-0EA5E9?style=for-the-badge)

[**➕ Thêm vào Morphe**](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches) · [**🔬 Nghiên Cứu Nổi Bật**](#nghien-cuu-noi-bat) · [**📱 Ứng Dụng Hỗ Trợ**](#ung-dung-ho-tro) · [**📦 Cài Đặt**](#huong-dan-cai-dat) · [**⚖️ Bản Quyền & Luật Sao Chép**](#giay-phep) · [**🇬🇧 English**](#english)

</div>

---

> [!TIP]
> **Thêm nguồn vào Morphe Manager ngay:** Nhấn [**➕ Thêm vào Morphe (1 chạm)**](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches) — hoặc mở **Morphe Manager → Sources → `+` → Remote** và dán:
> ```text
> https://github.com/k4z3x0r/kazexor-patches
> ```

**KazeXor Patches** là kho **nghiên cứu kỹ thuật dịch ngược & bản vá Android không cần root** do **k4z3x0r** phát triển, tập trung chuyên sâu vào **5 ứng dụng chủ lực** (**`280` bản vá mô-đun Studio/Tính năng · `400+` công tắc bật/tắt sống**). Mọi công tắc đều bật/tắt trực tiếp trong ứng dụng, tự ẩn phần chưa chọn lúc patch (`Zero Dead Hub Controls`) và không hardcode ký hiệu làm rối mã (`Zero Hardcoded R8`).

---

<a id="nghien-cuu-noi-bat"></a>

## 🔬 Những Công Trình Nghiên Cứu Vá Độc Quyền

| Mảng nghiên cứu | Đột phá kỹ thuật & bản vá nổi bật của KazeXor |
| :--- | :--- |
| **🧊 Nền tảng chung (`shared-ui`)** | **Aurora X0R v5.1 Spatial Glass** (`0.25x` AGSL + Window Blur API 31+), thẻ giải thích kép `Khi BẬT / Khi TẮT`, **222 ngôn ngữ (248 locale / 17 RTL)**, **3 Vũ Khí Pro** (*Safe Mode 1 chạm · Hook Health & Crash Flight Recorder lọc PII qua `AuroraRedactor` · Backup `.kxprof` CRC-32*), giáp bytecode **`ReturnVoidSafety` / `ReturnHookSafety` / `AArch64ElfScanner`** |
| **🗺️ Google Maps (`48` bản vá)** | **100% nghiên cứu clean-room:** **5 Phòng Lab Apex** (*Chiếu gương kính lái OLED `Windshield HUD`* · *G-Force / Góc nghiêng / Auto-SOS va chạm `>= 2.8g`* · *Tối ưu lộ trình `TSP 2-Opt` 25 điểm offline* · *Báo thức `Geo-Fence` offline* · *Radar vệ tinh `GNSS L5` + dẫn đường hầm `Dead-Reckoning`*), **AMOLED `#000000` + Material 3 Dynamic**, **Bản đồ Offline chống hết hạn (`+10` năm `OfflineManifest`)**, Co-Pilot TTS, Radar Camera `±45°`, cầu nối **VIETMAP LIVE**, **Smart GMS Location Router** + **MicroG-RE** & vượt chặn Play Protect Uncertified (`#84`, `#85`) |
| **💬 Zalo (`60` bản vá)** | **8 Xưởng Việt Nam ngoại tuyến:** Tạo thẻ **VietQR 45+ ngân hàng NAPAS (CRC-16)**, **Chia tiền nhóm**, **Máy tính tiền ngay trong ô chat** (`=150k*3+30k` → 1 chạm xuất VietQR), **Ghi âm cuộc gọi 100% thuần Java** (`JavaAudioCaptureSession`, 0 JNI hook), kính **PrismGlass Cauchy-Dispersion AGSL**, **Chống lừa đảo Punycode & Đóng dấu CCCD**, **Két AES-256 `.kxv` (PIN Chim Mồi)**, **Bắt lịch họp 0 quyền**, **Anti-Recall Vault** & MicroG Drive/Maps |
| **🖼️ Google Photos (`36` bản vá)** | **`PhotosMicroGMddBridge`** giải quyết triệt để lỗi **`0 MB` tải model AI** (*Portrait Blur, Unblur...*) trên máy không root dùng MicroG-RE; **`Auto 4K XL`** cô lập hardware codec tránh văng video 4K HDR; bộ phân tích từ vựng SQLite (`PhotosTimelineSqlRewriter`); tẩy EXIF/GPS không suy hao **ITU-T T.81**; dọn ảnh trùng SHA-256 + ảnh mờ dHash; **Soi lộ GPS Nhà**, Scan PDF & **`26` Quick Studios** |
| **📸 Locket Widget (`65` bản vá · `2.2.3`)** | Kiến trúc **Pure Native Kotlin `2.2.3` (`671`)** với **`LocketNative223ConfigBridge` (`O(1)`)** điều khiển 35+ cờ Remote Config, hook structural **`GoldAccess` / `hit_friend_limit` / `Adsbynimbus` / `viewed_moment`**, vá treo login `OkHttp Dispatcher`, nút nổi **`X0R` Pill** mở **Aurora X0R Hub (`138` công tắc)**, chuyển mã tải lên **HEVC → AVC**, đăng ảnh Thư viện 1 chạm & **`22` Studio sáng tạo** (*15 bộ lọc GPU · Custom `.cube` 3D LUT · Dual-Cam PiP · 35mm Half-Frame · 4-Shot Photobooth · H.264 Boomerang · Story Card 9:16 · 35 Icon*) |
| **🎬 Netflix (`71` bản vá)** | Thư viện native AArch64 W^X **`libkxguard.so`** tự viết (`16 KB`, `BTI/PAC`, 0 trang `RWX`, giữ nguyên **Widevine L1 / Dolby Vision**), **Phụ đề ngoài `.srt/.vtt` & Song ngữ**, **Lọc `[CC/SDH]` + Chống tối sub HyperOS + HDR Soft Gray**, **Chống spoil tập phim (Blur/Ẩn mô tả)**, **Chip nổi `⭐ IMDb · Fansub` tự lấy tên phim**, **5-Band Cinema EQ Studio**, **Chống chạm nhầm thanh tua Compose**, **1-Tap Soft Reload**, **382 mã thể loại ẩn**, Lặp A-B + Anki `.csv`, X0R HUD & Proxy SOCKS5/HTTP |

---

<a id="ung-dung-ho-tro"></a>

## 📱 Ứng Dụng Hỗ Trợ

<!-- PATCHES_START_VI -->
> **[v1.117.0](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.117.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**280 bản vá** trên **5 ứng dụng**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Xem chi tiết](PATCHES.md)

| # | Ứng dụng | Số bản vá | Phiên bản | Tên gói |
|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.google.android.apps.maps" width="24" height="24" align="absmiddle" alt=""> [**Google Maps**](PATCHES.md#google-maps-comgoogleandroidappsmaps) | 48 | `26.49.00.1032234246` | [`com.google.android.apps.maps`](https://play.google.com/store/apps/details?id=com.google.android.apps.maps) |
| 2 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 36 | `8.4.0.1038368332`, `8.3.0.1035852144` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 3 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 65 | `2.2.3` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 4 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 71 | `9.95.0 build 3 74836` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 5 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 60 | `26.12.01` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END_VI -->

<a id="huong-dan-cai-dat"></a>

## 📦 Cài Đặt Nhanh (3 Bước)

1. Nhấn [**➕ Thêm vào Morphe**](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches) *(hoặc vào **Morphe Manager → Sources → `+`** dán `https://github.com/k4z3x0r/kazexor-patches`)*.
2. Tải APK/APKM gốc đúng phiên bản trong bảng trên (Google Play / APKMirror).
3. Chọn ứng dụng → **Recommended** → **Patch** → Cài đặt (**100% không cần root**). Bật/tắt từng tính năng sống ngay trong **Aurora X0R**.
4. *(Tùy chọn)* Xác thực chữ ký bản phát hành: `gh attestation verify patches-<version>.mpp --repo k4z3x0r/kazexor-patches`

---

<a id="giay-phep"></a>

## ⚖️ Bản Quyền, Quyền Sao Chép & Bảo Hộ Tên Người Nghiên Cứu (GPL-3.0 + Luật Morphe)

> [!IMPORTANT]
> **Bản quyền © 2026 k4z3x0r ([`https://github.com/k4z3x0r/kazexor-patches`](https://github.com/k4z3x0r/kazexor-patches))**
> Dự án phát hành theo giấy phép **GNU General Public License v3.0** ([`LICENSE`](LICENSE)) kèm các điều khoản ràng buộc bổ sung theo **GPL-3.0 §7(b) & §7(c)** trong [`NOTICE`](NOTICE) và **Chuẩn Ghi Công Tệp `Modified by` của Morphe**.

### Quyền & Nghĩa Vụ Bắt Buộc Khi Sao Chép, Fork, Port Hoặc Phân Phối Lại

| Phạm vi | Quy định pháp lý bắt buộc |
| :--- | :--- |
| **✅ Được phép** | Sử dụng cá nhân, nghiên cứu học thuật, fork, port bản vá hoặc tích hợp mã nguồn vào dự án mở nguồn khác **khi tuân thủ đầy đủ 100% các nghĩa vụ bên dưới**. |
| **📌 Bắt buộc — Ghi công người nghiên cứu (`GPL-3.0 §5(d), §7(b)`)** | Ghi rõ và dễ thấy **`KazeXor Patches — k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)`** tại `README.md`, `NOTICE`, trang nguồn Morphe, trang phát hành (`.mpp`/APK) và mục *Giới thiệu / Pháp lý* trong ứng dụng. |
| **📌 Bắt buộc — Tiêu đề tệp chuẩn Morphe (`GPL-3.0 §4, §5(a)`)** | Mọi tệp sao chép hoặc chỉnh sửa từ KazeXor **PHẢI giữ nguyên dòng `Copyright` của `k4z3x0r`** và thêm dòng `Modified by <URL repo của bạn>` ngay bên dưới (xem khung chuẩn bên dưới). |
| **📌 Bắt buộc — Mở nguồn Copyleft (`GPL-3.0 §5(c), §6`)** | Bảo toàn nguyên bản [`LICENSE`](LICENSE), [`NOTICE`](NOTICE), [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md) và công bố đầy đủ mã nguồn tương ứng dưới **GNU GPL-3.0-or-later** cho mọi gói `.mpp` / `.mpe` / APK phân phối ra ngoài. |
| **🚫 Nghiêm cấm (`GPL-3.0 §7(c), §8`)** | Xóa/tẩy trắng tên tác giả nghiên cứu (`k4z3x0r`) hoặc tệp `NOTICE`; đổi tên biến/cấu trúc để nhận làm mã nguồn tự viết; đóng nguồn hoặc bán thương mại giấu code; dùng tên **`KazeXor`**, **`KazeXor Patches`**, **`Aurora X0R`** hay **`Morphe`** làm thương hiệu cho bản fork/phái sinh. |

**Mẫu tiêu đề tệp bắt buộc theo Luật Morphe cho mọi bản chỉnh sửa / port từ KazeXor Patches:**

```kotlin
/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * Modified by https://github.com/<your-username>/<your-repo>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
```

> [!CAUTION]
> **Hiệu lực chấm dứt giấy phép & Giám sát tự động 24/7:** Mọi hành vi sao chép vi phạm điều khoản ghi công, xóa `NOTICE` hoặc đóng nguồn sẽ **tự động chấm dứt toàn bộ quyền sử dụng giấy phép theo GPL-3.0 §8**.
> Hệ thống **[Downstream Code & Feature Reuse Watch](scripts/downstream_reuse_watch.py)** ([workflow](.github/workflows/downstream-reuse-watch.yml)) tự động quét hàng ngày trên `780+` bundle Morphe và toàn bộ GitHub để kiểm toán tính tuân thủ `NOTICE` và bản quyền tác giả.

<sub>Tài liệu chi tiết: [`docs/PATCHES.md`](docs/PATCHES.md) · [`PATCHES.md`](PATCHES.md) · Hồ sơ nguồn gốc & bên thứ ba: [`docs/UPSTREAM.md`](docs/UPSTREAM.md) · [`docs/PROVENANCE.md`](docs/PROVENANCE.md) · [`NOTICE`](NOTICE) · [Báo lỗi](https://github.com/k4z3x0r/kazexor-patches/issues/new/choose) · [Bảo mật](.github/SECURITY.md)</sub>

---

<a id="english"></a>

<div align="center">

# KazeXor Patches (English)

**Independent Android Reverse-Engineering Research & 100% Non-Root Patch Portfolio for Morphe**

[![Add to Morphe](https://img.shields.io/badge/%E2%9E%95_ADD_TO_MORPHE_(1--TAP)-FFB000?style=for-the-badge&logo=android&logoColor=111111)](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches)
[![GPL-3.0 + §7(b)(c)](https://img.shields.io/badge/LICENSE-GPL--3.0_%2B_%C2%A77(b)(c)-1F6FEB?style=for-the-badge)](LICENSE)
![280 Patches · 5 Apps](https://img.shields.io/badge/280_Patches-5_Apps-10B981?style=for-the-badge)
![100% Non-Root](https://img.shields.io/badge/Non--Root-Android_7--18_(API_24--38)-8B5CF6?style=for-the-badge)
![222 Languages](https://img.shields.io/badge/Aurora_X0R-222_Languages-0EA5E9?style=for-the-badge)

[**➕ Add to Morphe**](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches) · [**🔬 Research Highlights**](#research-highlights) · [**📱 Supported Apps**](#supported-applications) · [**📦 Install**](#installation) · [**⚖️ Copyright & Morphe Rules**](#license) · [**🇻🇳 Tiếng Việt**](#kazexor-patches)

</div>

---

> [!TIP]
> **Add this source to Morphe Manager:** Tap [**➕ Add to Morphe (1-Tap)**](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches) — or open **Morphe Manager → Sources → `+` → Remote** and paste:
> ```text
> https://github.com/k4z3x0r/kazexor-patches
> ```

**KazeXor Patches** is an independent **non-root Android reverse-engineering & patching suite** authored by **k4z3x0r**, laser-focused on **5 flagship apps** (**`280` Modular Studio & Feature Patches · `400+` live switches**). Every feature toggles live inside the app, hides unselected controls cleanly (`Zero Dead Hub Controls`), and avoids hardcoded obfuscation (`Zero Hardcoded R8`).

---

<a id="research-highlights"></a>

## 🔬 Signature Original Patch Research

| Research Area | Key KazeXor Innovations & Patch Engineering |
| :--- | :--- |
| **🧊 Shared Platform (`shared-ui`)** | **Aurora X0R v5.1 Spatial Glass** (`0.25x` AGSL + API 31+ Window Blur), Dual `When ON / When OFF` cards, **222 languages (248 locales / 17 RTL)**, **3 Pro Weapons** (*1-Tap Safe Mode · Live Hook Health & PII-redacted Crash Recorder via `AuroraRedactor` · `.kxprof` CRC-32 Backup*), and **`ReturnVoidSafety` / `ReturnHookSafety` / `AArch64ElfScanner`** bytecode armor |
| **🗺️ Google Maps (`48` patches)** | **100% clean-room research:** **5 Apex Labs** (*OLED `Windshield HUD`* · *G-Force / Lean-Angle / `>= 2.8g` Impact Auto-SOS* · *Offline `TSP 2-Opt` 25-stop route optimizer* · *Offline `Geo-Fence` wake alarm* · *`GNSS L5` polar skyplot + tunnel `Dead-Reckoning`*), **True `#000000` AMOLED + Material 3 Dynamic**, **Better Offline Maps (`+10y` `OfflineManifest` guard)**, Offline Co-Pilot TTS, `±45°` Speed Camera Radar, **VIETMAP LIVE**, **Smart GMS Location Router** + **MicroG-RE** & Play Protect Uncertified bypass (`#84`, `#85`) |
| **💬 Zalo (`60` patches)** | **8 Offline VN Studios:** Scannable **45-bank NAPAS VietQR PNG invoices (CRC-16)**, **Group Bill Splitter**, **Inline chat calculator** (`=150k*3+30k` → 1-tap VietQR), **100% pure-Java call recorder** (`JavaAudioCaptureSession`, zero JNI hooks), **PrismGlass Cauchy-Dispersion AGSL**, **Punycode Anti-Phishing & CCCD Watermark**, **AES-256 `.kxv` Vault (Decoy PIN)**, **Zero-Perm Meeting Extractor**, **Anti-Recall Vault** & MicroG Drive/Maps |
| **🖼️ Google Photos (`36` patches)** | **`PhotosMicroGMddBridge`** fixing the **`0 MB` AI model download failure** (*Portrait Blur, Unblur...*) on non-root MicroG-RE; wait-free **`Auto 4K XL`** hardware-codec isolation; lexical SQLite rewriter (`PhotosTimelineSqlRewriter`); lossless **ITU-T T.81** EXIF/GPS scrubber; SHA-256 duplicate + dHash blur cleaner; **GPS Home-Leak Auditor**, PDF Scanner & **`26` Quick Studios** |
| **📸 Locket Widget (`65` patches · `2.2.3`)** | **Pure Native Kotlin `2.2.3` (`671`)** architecture featuring **`LocketNative223ConfigBridge` (`O(1)`)** controlling 35+ Remote Config flags, structural hooks on **`GoldAccess` / `hit_friend_limit` / `Adsbynimbus` / `viewed_moment`**, `OkHttp Dispatcher` login-hang fix, floating **`X0R` Pill** opening **Aurora X0R Hub (`138` live toggles)**, empirical **HEVC → AVC** upload transcoding, 1-tap Gallery upload & **`22` Creative Studios** |
| **🎬 Netflix (`71` patches)** | Clean-room AArch64 W^X **`libkxguard.so`** (`16 KB`, `BTI/PAC`, zero `RWX`, **Widevine L1 / Dolby Vision** intact), **External `.srt/.vtt` & Dual Subtitles**, **Native `[CC/SDH]` Cleaner + Xiaomi HyperOS Anti-Dim + OLED HDR Soft Gray**, **Anti-Spoiler Episode Blur/Mask**, **Auto-Title `⭐ IMDb · Fansub` Details Chip**, **5-Band Cinema EQ Studio**, **Compose SeekBar Tap-Guard**, **1-Tap Soft Reload**, **382 hidden genre codes**, A-B Loop + Anki `.csv`, Live X0R HUD & per-app SOCKS5/HTTP Proxy |

---

<a id="supported-applications"></a>

## 📱 Supported Applications

<!-- PATCHES_START -->
> **[v1.117.0](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.117.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**280 patches** across **5 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.google.android.apps.maps" width="24" height="24" align="absmiddle" alt=""> [**Google Maps**](PATCHES.md#google-maps-comgoogleandroidappsmaps) | 48 | `26.49.00.1032234246` | [`com.google.android.apps.maps`](https://play.google.com/store/apps/details?id=com.google.android.apps.maps) |
| 2 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 36 | `8.4.0.1038368332`, `8.3.0.1035852144` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 3 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 65 | `2.2.3` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 4 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 71 | `9.95.0 build 3 74836` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 5 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 60 | `26.12.01` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END -->

<a id="installation"></a>

## 📦 Quick Installation (3 Steps)

1. Tap [**➕ Add to Morphe**](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches) *(or open **Morphe Manager → Sources → `+`** and paste `https://github.com/k4z3x0r/kazexor-patches`)*.
2. Download the matching stock APK/APKM listed above (Google Play / APKMirror).
3. Select the app → **Recommended** → **Patch** → Install (**100% non-root**), and toggle every feature live inside **Aurora X0R**.
4. *(Optional)* Verify release provenance: `gh attestation verify patches-<version>.mpp --repo k4z3x0r/kazexor-patches`

---

<a id="license"></a>

## ⚖️ Copyright, Redistribution & Researcher Attribution Rules (GPL-3.0 + Morphe)

> [!IMPORTANT]
> **Copyright © 2026 k4z3x0r ([`https://github.com/k4z3x0r/kazexor-patches`](https://github.com/k4z3x0r/kazexor-patches))**
> Licensed under **GNU General Public License v3.0** ([`LICENSE`](LICENSE)) with binding **GPL-3.0 §7(b) & §7(c)** attribution and branding terms in [`NOTICE`](NOTICE) and the **Morphe File-Level `Modified by` Standard**.

### Rights & Mandatory Obligations for Forks, Ports, Code Reuse & Redistributions

| Scope | Binding Legal Requirements |
| :--- | :--- |
| **✅ Permitted** | Personal use, security/reverse-engineering study, forking, porting patches, or reusing code in open-source derivatives **when 100% of the obligations below are honored**. |
| **📌 Required — Researcher Credit (`GPL-3.0 §5(d), §7(b)`)** | Visibly attribute **`KazeXor Patches — k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)`** in `README.md`, `NOTICE`, Morphe source listings, release notes (`.mpp`/APK), and in-app *About / Legal* notices. |
| **📌 Required — Morphe File Header (`GPL-3.0 §4, §5(a)`)** | Every copied or modified source file derived from KazeXor **MUST preserve `k4z3x0r`'s original `Copyright` line** and add a `Modified by <your-repo-url>` line immediately below it (template below). |
| **📌 Required — Copyleft Source Disclosure (`GPL-3.0 §5(c), §6`)** | Keep [`LICENSE`](LICENSE), [`NOTICE`](NOTICE), and [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md) verbatim and publish the full corresponding source code under **GNU GPL-3.0-or-later** for every distributed `.mpp` / `.mpe` / APK. |
| **🚫 Strictly Prohibited (`GPL-3.0 §7(c), §8`)** | Stripping `k4z3x0r` attribution or deleting `NOTICE`; obfuscating/renaming code to conceal origin; closed-source or binary-only commercial re-packaging; using **`KazeXor`**, **`KazeXor Patches`**, **`Aurora X0R`**, or **`Morphe`** as fork/derivative branding. |

**Mandatory Morphe File-Level Attribution Header for any modified or ported KazeXor file:**

```kotlin
/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * Modified by https://github.com/<your-username>/<your-repo>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
```

> [!CAUTION]
> **Automatic License Termination & 24/7 Automated Watch:** Failing to preserve researcher attribution, deleting `NOTICE`, or distributing closed-source derivatives **automatically terminates all license rights under GPL-3.0 §8**.
> Our **[Downstream Code & Feature Reuse Watch](scripts/downstream_reuse_watch.py)** ([workflow](.github/workflows/downstream-reuse-watch.yml)) scans `780+` public Morphe bundles and GitHub repositories daily to audit `NOTICE` and copyright compliance.

<sub>Full documentation: [`docs/PATCHES.md`](docs/PATCHES.md) · [`PATCHES.md`](PATCHES.md) · Provenance & third-party notices: [`docs/UPSTREAM.md`](docs/UPSTREAM.md) · [`docs/PROVENANCE.md`](docs/PROVENANCE.md) · [`NOTICE`](NOTICE) · [Issues](https://github.com/k4z3x0r/kazexor-patches/issues/new/choose) · [Security](.github/SECURITY.md)</sub>
