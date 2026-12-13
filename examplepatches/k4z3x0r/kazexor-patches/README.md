<div align="center">

# KazeXor Patches

**Nghiên Cứu Độc Lập & Bộ Bản Vá Android 100% Không Cần Root Cho Hệ Sinh Thái Morphe**

[![Thêm vào Morphe](https://img.shields.io/badge/%E2%9E%95_TH%C3%8AM_V%C3%80O_MORPHE_(1_CH%E1%BA%A0M)-FFB000?style=for-the-badge&logo=android&logoColor=111111)](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches)
[![GPL-3.0 + §7(b)(c)](https://img.shields.io/badge/LICENSE-GPL--3.0_%2B_%C2%A77(b)(c)-1F6FEB?style=for-the-badge)](LICENSE)
![463 Patches · 8 Apps](https://img.shields.io/badge/463_B%E1%BA%A3n_V%C3%A1-8_%E1%BB%A8ng_D%E1%BB%A5ng-10B981?style=for-the-badge)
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

**KazeXor Patches** là kho **nghiên cứu kỹ thuật dịch ngược & bản vá Android không cần root 100% Clean-Room** do **k4z3x0r** phát triển độc lập, tập trung chuyên sâu vào **8 ứng dụng chủ lực** (**`463` bản vá độc quyền không trùng tên · `0` file nguồn ngoài · `550+` công tắc bật/tắt sống**). Mọi công tắc đều bật/tắt trực tiếp trong ứng dụng, tự ẩn phần chưa chọn lúc patch (`Zero Dead Hub Controls`) và không hardcode ký hiệu làm rối mã (`Zero Hardcoded R8`).

---

<a id="nghien-cuu-noi-bat"></a>

## 🔬 Những Công Trình Nghiên Cứu Vá Độc Quyền

| Mảng nghiên cứu | Đột phá độc quyền nổi bật nhất của KazeXor |
| :--- | :--- |
| **🧊 Nền tảng `shared-ui`** | **Aurora X0R v5.1 Spatial Glass** (`120Hz` + Blur API 31+), **Thẻ Settings độc quyền** (nút nổi `X0R` mặc định TẮT), **222 ngôn ngữ (17 RTL)**, **Safe Mode 1 chạm & Backup `.kxprof`** *...và còn nữa!* |
| **💬 Zalo (`61` bản vá)** | **VietQR 45+ ngân hàng + Chia tiền & Máy tính trong chat**, **Ghi âm cuộc gọi 100% thuần Java**, **Kính lỏng PrismGlass AGSL**, **Chống lừa đảo Punycode + Đóng dấu CCCD**, **Két AES-256 `.kxv` & Anti-Recall Vault** *...và còn nữa!* |
| **💙 Messenger (`111` bản vá)** | **Aurora Glass Engine** (`RenderNode` API 31+), **Chế độ Bóng Ma** (ẩn Đã xem / Đang nhập / Story), **Tẩy sạch Meta AI**, **Két tin nhắn thu hồi**, **Gửi ảnh/video gốc không nén** *...và còn nữa!* |
| **🎬 Netflix (`71` bản vá)** | Thư viện native AArch64 **`libkxguard.so`** tự viết (giữ nguyên **Widevine L1 / Dolby Vision**), **Phụ đề ngoài `.srt/.vtt` & Song ngữ**, **Chống spoil tập phim**, **382 mã thể loại ẩn & 5-Band Cinema EQ** *...và còn nữa!* |
| **📸 Locket Widget (`65` bản vá)** | **Pure Native Kotlin `2.2.3` (`O(1)` Remote Config)**, **Đăng ảnh Thư viện 1 chạm + chuyển mã HEVC → AVC**, **22 Studio sáng tạo** (*Custom `.cube` 3D LUT · Dual-Cam PiP · 4-Shot Photobooth*) *...và còn nữa!* |
| **🗺️ Google Maps (`48` bản vá)** | **5 Phòng Lab Apex** (*Chiếu gương kính lái OLED HUD · G-Force & Auto-SOS · Tối ưu lộ trình 25 điểm · Radar vệ tinh GNSS L5*), **AMOLED `#000000`**, **Offline Maps `+10` năm**, **VIETMAP LIVE & MicroG-RE** *...và còn nữa!* |
| **🎵 Spotify (`40` bản vá)** | **Chặn kệ promo & quảng cáo Esperanto**, **Smart Sleep Timer Pro** (lắc để gia hạn), **Profile âm lượng riêng từng tai nghe Bluetooth**, **5-Band EQ & True Black OLED** *...và còn nữa!* |
| **🖼️ Google Photos (`36` bản vá)** | **`PhotosMicroGMddBridge`** sửa triệt để lỗi **`0 MB` tải model AI** trên MicroG-RE, **`Auto 4K XL`**, **Tẩy EXIF/GPS không suy hao**, **Dọn ảnh trùng SHA-256 / ảnh mờ & 26 Quick Studios** *...và còn nữa!* |
| **📷 Instagram (`31` bản vá)** | **Ghost Story / Ghost DM / Stealth Typing**, **Lọc sạch quảng cáo & gợi ý Feed/Reels**, **Tẩy link tracking (`igsh`/`utm_*`)**, **AMOLED Dark & Khóa PIN PBKDF2** *...và còn nữa!* |

---

<a id="ung-dung-ho-tro"></a>

## 📱 Ứng Dụng Hỗ Trợ

<!-- PATCHES_START_VI -->
> **[v1.136.0](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.136.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**515 bản vá** trên **8 ứng dụng**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Xem chi tiết](PATCHES.md)

| # | Ứng dụng | Số bản vá | Phiên bản | Tên gói |
|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.google.android.apps.maps" width="24" height="24" align="absmiddle" alt=""> [**Google Maps**](PATCHES.md#google-maps-comgoogleandroidappsmaps) | 49 | `26.49.00.1032234246` | [`com.google.android.apps.maps`](https://play.google.com/store/apps/details?id=com.google.android.apps.maps) |
| 2 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 37 | `8.4.0.1038368332`, `8.3.0.1035852144` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 3 | <img src="https://publicmetadata.co.uk/com.instagram.android" width="24" height="24" align="absmiddle" alt=""> [**Instagram**](PATCHES.md#instagram-cominstagramandroid) | 37 | `458.0.0.58.163` | [`com.instagram.android`](https://play.google.com/store/apps/details?id=com.instagram.android) |
| 4 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 65 | `2.2.3` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 5 | <img src="https://publicmetadata.co.uk/com.facebook.orca" width="24" height="24" align="absmiddle" alt=""> [**Messenger**](PATCHES.md#messenger-comfacebookorca) | 151 | `590.0.0.61.199` | [`com.facebook.orca`](https://play.google.com/store/apps/details?id=com.facebook.orca) |
| 6 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 72 | `9.95.0 build 3 74836` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 7 | <img src="https://publicmetadata.co.uk/com.spotify.music" width="24" height="24" align="absmiddle" alt=""> [**Spotify**](PATCHES.md#spotify-comspotifymusic) | 43 | `9.2.8.2987` | [`com.spotify.music`](https://play.google.com/store/apps/details?id=com.spotify.music) |
| 8 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 61 | `26.12.01` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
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
![463 Patches · 8 Apps](https://img.shields.io/badge/463_Patches-8_Apps-10B981?style=for-the-badge)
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

**KazeXor Patches** is an independent **100% Clean-Room non-root Android reverse-engineering & patching suite** authored by **k4z3x0r**, laser-focused on **8 flagship apps** (**`463` Unique Modular Patches · `0` third-party source files · `550+` live switches**). Every feature toggles live inside the app, hides unselected controls cleanly (`Zero Dead Hub Controls`), and avoids hardcoded obfuscation (`Zero Hardcoded R8`).

---

<a id="research-highlights"></a>

## 🔬 Signature Original Patch Research

| Research Area | Top Exclusive KazeXor Highlights |
| :--- | :--- |
| **🧊 Shared `shared-ui`** | **Aurora X0R v5.1 Spatial Glass** (`120Hz` + API 31+ Blur), **Exclusive In-App Settings Entry** (Floating `X0R` Pill default OFF), **222 Languages (17 RTL)**, **1-Tap Safe Mode & `.kxprof` Backup** *...and more!* |
| **💬 Zalo (`61` patches)** | **45-Bank NAPAS VietQR + Bill Splitter & Inline Chat Calc**, **100% Pure-Java Call Recorder**, **PrismGlass AGSL**, **Punycode Anti-Phishing & ID Watermark**, **AES-256 `.kxv` Vault & Anti-Recall Vault** *...and more!* |
| **💙 Messenger (`111` patches)** | **Aurora Glass Engine** (`RenderNode` API 31+), **Full Ghost Suite** (Read/Delivery/Typing/Story), **Purge Meta AI**, **Recalled Message Vault**, **Lossless Original Photo & Zero-Reencode Video** *...and more!* |
| **🎬 Netflix (`71` patches)** | Clean-room AArch64 **`libkxguard.so`** (**Widevine L1 / Dolby Vision** intact), **External `.srt/.vtt` & Dual Subtitles**, **Anti-Spoiler Blur**, **382 Hidden Genre Codes & 5-Band Cinema EQ** *...and more!* |
| **📸 Locket Widget (`65` patches)** | **Pure Native Kotlin `2.2.3` (`O(1)` Remote Config)**, **1-Tap Gallery Upload + HEVC → AVC Transcode**, **22 Creative Studios** (*Custom `.cube` 3D LUT · Dual-Cam PiP · 4-Shot Photobooth*) *...and more!* |
| **🗺️ Google Maps (`48` patches)** | **5 Apex Labs** (*OLED Windshield HUD · G-Force & Auto-SOS · 25-Stop TSP Route Optimizer · GNSS L5 Radar*), **True `#000000` AMOLED**, **`+10y` Offline Maps**, **VIETMAP LIVE & MicroG-RE** *...and more!* |
| **🎵 Spotify (`40` patches)** | **Esperanto & Home/Browse Promo Blocker**, **Smart Sleep Timer Pro** (shake-to-extend), **Per-Device Bluetooth Volume Profiles**, **5-Band EQ & True Black OLED** *...and more!* |
| **🖼️ Google Photos (`36` patches)** | **`PhotosMicroGMddBridge`** fixing **`0 MB` AI downloads** on MicroG-RE, **`Auto 4K XL`**, **Lossless EXIF/GPS Scrubber**, **SHA-256 Duplicate / Blur Cleaner & 26 Quick Studios** *...and more!* |
| **📷 Instagram (`31` patches)** | **Ghost Story / Ghost DM / Stealth Typing**, **Feed/Reels Ad & Declutter Filters**, **Clean Share Tracking URLs (`igsh`/`utm_*`)**, **AMOLED Dark & PBKDF2 PIN Lock** *...and more!* |

---

<a id="supported-applications"></a>

## 📱 Supported Applications

<!-- PATCHES_START -->
> **[v1.136.0](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.136.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**515 patches** across **8 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.google.android.apps.maps" width="24" height="24" align="absmiddle" alt=""> [**Google Maps**](PATCHES.md#google-maps-comgoogleandroidappsmaps) | 49 | `26.49.00.1032234246` | [`com.google.android.apps.maps`](https://play.google.com/store/apps/details?id=com.google.android.apps.maps) |
| 2 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 37 | `8.4.0.1038368332`, `8.3.0.1035852144` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 3 | <img src="https://publicmetadata.co.uk/com.instagram.android" width="24" height="24" align="absmiddle" alt=""> [**Instagram**](PATCHES.md#instagram-cominstagramandroid) | 37 | `458.0.0.58.163` | [`com.instagram.android`](https://play.google.com/store/apps/details?id=com.instagram.android) |
| 4 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 65 | `2.2.3` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 5 | <img src="https://publicmetadata.co.uk/com.facebook.orca" width="24" height="24" align="absmiddle" alt=""> [**Messenger**](PATCHES.md#messenger-comfacebookorca) | 151 | `590.0.0.61.199` | [`com.facebook.orca`](https://play.google.com/store/apps/details?id=com.facebook.orca) |
| 6 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 72 | `9.95.0 build 3 74836` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 7 | <img src="https://publicmetadata.co.uk/com.spotify.music" width="24" height="24" align="absmiddle" alt=""> [**Spotify**](PATCHES.md#spotify-comspotifymusic) | 43 | `9.2.8.2987` | [`com.spotify.music`](https://play.google.com/store/apps/details?id=com.spotify.music) |
| 8 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 61 | `26.12.01` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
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
