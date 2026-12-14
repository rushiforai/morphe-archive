<div align="center">

# KazeXor Patches

**Nghiên Cứu Độc Lập & Bộ Bản Vá Android 100% Không Cần Root Cho Hệ Sinh Thái Morphe**

[![Thêm vào Morphe](https://img.shields.io/badge/%E2%9E%95_TH%C3%8AM_V%C3%80O_MORPHE_(1_CH%E1%BA%A0M)-FFB000?style=for-the-badge&logo=android&logoColor=111111)](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches)
[![GPL-3.0 + §7(b)(c)](https://img.shields.io/badge/LICENSE-GPL--3.0_%2B_%C2%A77(b)(c)-1F6FEB?style=for-the-badge)](LICENSE)
![815 Patches · 9 Apps](https://img.shields.io/badge/815_B%E1%BA%A3n_V%C3%A1-9_%E1%BB%A8ng_D%E1%BB%A5ng-10B981?style=for-the-badge)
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

**KazeXor Patches** là kho **nghiên cứu kỹ thuật dịch ngược & bản vá Android không cần root 100% Clean-Room** do **k4z3x0r** phát triển độc lập, tập trung chuyên sâu vào **9 ứng dụng chủ lực** (**`815` bản vá độc quyền không trùng tên · `0` file nguồn ngoài · `800+` công tắc bật/tắt sống**). Mọi công tắc đều bật/tắt trực tiếp trong ứng dụng, tự ẩn phần chưa chọn lúc patch (`Zero Dead Hub Controls`) và không hardcode ký hiệu làm rối mã (`Zero Hardcoded R8`).

---

<a id="nghien-cuu-noi-bat"></a>

## 🔬 Những Công Trình Nghiên Cứu Vá Độc Quyền

| Mảng nghiên cứu | Đột phá độc quyền nổi bật nhất của KazeXor |
| :--- | :--- |
| **🧊 Nền tảng `shared-ui`** | **Aurora X0R v5.1 Spatial Glass** (`120Hz` + Blur API 31+), **Thẻ Settings độc quyền** (nút nổi `X0R` mặc định TẮT), **222 ngôn ngữ (17 RTL)**, **Safe Mode 1 chạm & Backup `.kxprof`** *...và còn nữa!* |
| **💬 Zalo (`61` bản vá)** | **VietQR 45+ ngân hàng + Chia tiền & Máy tính trong chat**, **Ghi âm cuộc gọi 100% thuần Java**, **Kính lỏng PrismGlass AGSL**, **Chống lừa đảo Punycode + Đóng dấu CCCD**, **Két AES-256 `.kxv` & Anti-Recall Vault** *...và còn nữa!* |
| **💙 Messenger (`200` bản vá)** | **Aurora Glass Engine** (`RenderNode` API 31+), **Chế độ Bóng Ma**, **Tẩy sạch Meta AI**, **Két tin nhắn thu hồi**, **Chống lừa đảo & Bắt STK/Vận đơn**, **Gộp PDF · Nén 24MB · Decoy PIN · Gửi ảnh/video gốc** *...và còn nữa!* |
| **🎬 Netflix (`50` bản vá)** | Thư viện native AArch64 **`libkxguard.so`** tự viết (giữ nguyên **Widevine L1 / Dolby Vision**), **Chặn prompt Hộ Gia Đình (CLCS/UMA)**, **Phụ đề ngoài `.srt/.vtt` & Song ngữ AI**, **Trakt.tv Scrobbler**, **Chống spoil tập phim**, **382 mã thể loại ẩn & 5-Band Cinema EQ** *...và còn nữa!* |
| **📸 Locket Widget (`65` bản vá)** | **Pure Native Kotlin `2.2.3` (`O(1)` Remote Config)**, **Đăng ảnh Thư viện 1 chạm + chuyển mã HEVC → AVC**, **22 Studio sáng tạo** (*Custom `.cube` 3D LUT · Dual-Cam PiP · 4-Shot Photobooth*) *...và còn nữa!* |
| **🗺️ Google Maps (`50` bản vá)** | **5 Phòng Lab Apex** (*Chiếu gương kính lái OLED HUD · G-Force & Auto-SOS · Tối ưu lộ trình 25 điểm · Radar vệ tinh GNSS L5*), **AMOLED `#000000` & Hybrid Theme**, **Offline Maps `+10` năm**, **BYD DiLink EV/GPS**, **Android Auto Xe Máy**, **Giọng AI ElevenLabs**, **Camera OSM/Blitzer**, **Timeline Unlocker · GPS Joystick · Open-Meteo · Khóa Mưa · OBD-II · VN-2000**, **VIETMAP LIVE & MicroG-RE** *...và còn nữa!* |
| **🎵 Spotify (`54` bản vá)** | **Chặn quảng cáo 4 tầng Clean-Room & Esperanto**, **Khôi phục chữ ký APK gốc**, **Smart Sleep Timer Pro** (lắc để gia hạn), **Profile âm lượng riêng từng tai nghe Bluetooth**, **5-Band EQ & True Black OLED** *...và còn nữa!* |
| **🖼️ Google Photos (`35` bản vá)** | **`PhotosMicroGMddBridge`** sửa triệt để lỗi **`0 MB` tải model AI** trên MicroG-RE, **`Auto 4K XL`**, **Tẩy EXIF/GPS không suy hao**, **Dọn ảnh trùng SHA-256 / ảnh mờ & 26 Quick Studios** *...và còn nữa!* |
| **📷 Instagram (`250` bản vá)** | **250 bản vá nguyên tử Clean-Room**, **In-Chat Thu hồi `🗑 Đã thu hồi • HH:mm`**, **Full Ghost Suite, Flip-to-Hide Panic & 9:16 Safe-Zone**, **Circadian OLED Shift, DM CRM Notes, GPS Spoofer & Custom Launcher Icon** *...và còn nữa!* |
| **⚡ Facebook Lite (`50` bản vá)** | **Zero-Obfuscation Hooks & Tier-2 DEX Micro-Patcher**, **Chế độ Bóng Ma & Anti-Unsend**, **Chặn quảng cáo Reels & Meta AI**, **Két tin nhắn thu hồi**, **Pure Black OLED & Meta Ecosystem Coexistence** *...và còn nữa!* |

---

<a id="ung-dung-ho-tro"></a>

## 📱 Ứng Dụng Hỗ Trợ

<!-- PATCHES_START_VI -->
> **[v1.146.0](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.146.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**809 bản vá** trên **9 ứng dụng**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Xem chi tiết](PATCHES.md)

| # | Ứng dụng | Số bản vá | Phiên bản | Tên gói |
|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.facebook.lite" width="24" height="24" align="absmiddle" alt=""> [**Facebook Lite**](PATCHES.md#facebook-lite-comfacebooklite) | 50 | `542.0.0.7.103` | [`com.facebook.lite`](https://play.google.com/store/apps/details?id=com.facebook.lite) |
| 2 | <img src="https://publicmetadata.co.uk/com.google.android.apps.maps" width="24" height="24" align="absmiddle" alt=""> [**Google Maps**](PATCHES.md#google-maps-comgoogleandroidappsmaps) | 50 | `26.49.00.1032234246` | [`com.google.android.apps.maps`](https://play.google.com/store/apps/details?id=com.google.android.apps.maps) |
| 3 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 35 | `8.3.0.1035852144` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 4 | <img src="https://publicmetadata.co.uk/com.instagram.android" width="24" height="24" align="absmiddle" alt=""> [**Instagram**](PATCHES.md#instagram-cominstagramandroid) | 250 | `458.0.0.58.163` | [`com.instagram.android`](https://play.google.com/store/apps/details?id=com.instagram.android) |
| 5 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 65 | `2.2.3` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 6 | <img src="https://publicmetadata.co.uk/com.facebook.orca" width="24" height="24" align="absmiddle" alt=""> [**Messenger**](PATCHES.md#messenger-comfacebookorca) | 200 | `590.0.0.61.199` | [`com.facebook.orca`](https://play.google.com/store/apps/details?id=com.facebook.orca) |
| 7 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 50 | `9.95.0 build 3 74836` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 8 | <img src="https://publicmetadata.co.uk/com.spotify.music" width="24" height="24" align="absmiddle" alt=""> [**Spotify**](PATCHES.md#spotify-comspotifymusic) | 48 | `9.2.8.2987` | [`com.spotify.music`](https://play.google.com/store/apps/details?id=com.spotify.music) |
| 9 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 61 | `26.12.01` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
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

> [!TIP]
> **🤝 Minh Bạch Quy Chuẩn Morphe & Lời Cảm Ơn Cộng Đồng (100% Clean-Room & Tuân Thủ Hướng Dẫn Admin Morphe):**
> Thực hiện nghiêm túc mọi hướng dẫn và tiêu chuẩn từ **đội ngũ Admin / Maintainers của Morphe**, toàn bộ **225 bản vá Messenger** trong **KazeXor Patches** được chúng tôi **tự nghiên cứu, tự thiết kế và tự lập trình 100% clean-room từ đầu** trên APK gốc — **tuyệt đối không sao chép mã nguồn** (`0` dòng code sao chép, `modified_by=0`, `0` trùng tên bản vá, kiểm chứng tự động qua `PatchNameOriginalityTest` & `provenance_attribution_gate.py --strict`). Chúng tôi chỉ tham khảo ý tưởng tính năng ở mức nhu cầu người dùng và xin trân trọng cảm ơn **Admin Morphe** cùng các tác giả cộng đồng — [**@SysAdminDoc**](https://github.com/SysAdminDoc/HushMessenger), [**@anhtuan1402**](https://github.com/anhtuan1402/aqua-patches), [**@RookieEnough**](https://github.com/RookieEnough/De-Vanced), [**@Just-a-lurker**](https://github.com/Just-a-lurker/messenger-morphe-patches), [**@rushiforai**](https://github.com/rushiforai/morphe-patches), [**@Prophet1218**](https://github.com/Prophet1218/Facebook-patches), và [**@mnhqngl**](https://github.com/mnhqngl/quang-patches) — đã góp phần định hình hệ sinh thái mở minh bạch và truyền cảm hứng ý tưởng cho người dùng! *(Chi tiết đầy đủ tại [`docs/UPSTREAM.md`](docs/UPSTREAM.md#messenger-comfacebookorca--225-patches--100-clean-room-kazexor)).*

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
![815 Patches · 9 Apps](https://img.shields.io/badge/815_Patches-9_Apps-10B981?style=for-the-badge)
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

**KazeXor Patches** is an independent **100% Clean-Room non-root Android reverse-engineering & patching suite** authored by **k4z3x0r**, laser-focused on **9 flagship apps** (**`815` Unique Modular Patches · `0` third-party source files · `800+` live switches**). Every feature toggles live inside the app, hides unselected controls cleanly (`Zero Dead Hub Controls`), and avoids hardcoded obfuscation (`Zero Hardcoded R8`).

---

<a id="research-highlights"></a>

## 🔬 Signature Original Patch Research

| Research Area | Top Exclusive KazeXor Highlights |
| :--- | :--- |
| **🧊 Shared `shared-ui`** | **Aurora X0R v5.1 Spatial Glass** (`120Hz` + API 31+ Blur), **Exclusive In-App Settings Entry** (Floating `X0R` Pill default OFF), **222 Languages (17 RTL)**, **1-Tap Safe Mode & `.kxprof` Backup** *...and more!* |
| **💬 Zalo (`61` patches)** | **45-Bank NAPAS VietQR + Bill Splitter & Inline Chat Calc**, **100% Pure-Java Call Recorder**, **PrismGlass AGSL**, **Punycode Anti-Phishing & ID Watermark**, **AES-256 `.kxv` Vault & Anti-Recall Vault** *...and more!* |
| **💙 Messenger (`200` patches)** | **Aurora Glass Engine** (`RenderNode` API 31+), **Full Ghost Suite**, **Purge Meta AI**, **Recalled Message Vault**, **Anti-Scam & Bank/Parcel Extractor**, **Photo-to-PDF · Smart 24MB · Decoy PIN · Lossless Media** *...and more!* |
| **🎬 Netflix (`50` patches)** | Clean-room AArch64 **`libkxguard.so`** (**Widevine L1 / Dolby Vision** intact), **CLCS/UMA Household & Travel Prompt Guard**, **External `.srt/.vtt` & AI Dual Subtitles**, **Trakt.tv Scrobbler**, **Anti-Spoiler Blur**, **382 Hidden Genre Codes & 5-Band Cinema EQ** *...and more!* |
| **📸 Locket Widget (`65` patches)** | **Pure Native Kotlin `2.2.3` (`O(1)` Remote Config)**, **1-Tap Gallery Upload + HEVC → AVC Transcode**, **22 Creative Studios** (*Custom `.cube` 3D LUT · Dual-Cam PiP · 4-Shot Photobooth*) *...and more!* |
| **🗺️ Google Maps (`50` patches)** | **5 Apex Labs** (*OLED Windshield HUD · G-Force & Auto-SOS · 25-Stop TSP Route Optimizer · GNSS L5 Radar*), **True `#000000` AMOLED & Hybrid Theme**, **`+10y` Offline Maps**, **BYD DiLink EV/GPS**, **Android Auto Two-Wheeler**, **ElevenLabs AI Voice**, **Live OSM/Blitzer Cameras**, **Timeline Unlocker · GPS Joystick · Open-Meteo · Rain Lock · OBD-II · VN-2000**, **VIETMAP LIVE & MicroG-RE** *...and more!* |
| **🎵 Spotify (`54` patches)** | **4-Layer Clean-Room Ad Blocker & Esperanto**, **Restore APK Signature Trust**, **Smart Sleep Timer Pro** (shake-to-extend), **Per-Device Bluetooth Volume Profiles**, **5-Band EQ & True Black OLED** *...and more!* |
| **🖼️ Google Photos (`35` patches)** | **`PhotosMicroGMddBridge`** + **Proactive AI/MDD Prefetcher**, **`Auto 4K XL`**, **Smart Backup Grace Window**, **Quick Share Profiles**, **Filename→EXIF Restorer**, **Immich/WebDAV NAS Bridge**, **Screenshot Auto-Expiry**, **Pro AI Video Boost**, **Local Face Clustering**, **RAW Retention & 32 Studios** *...and more!* |
| **📷 Instagram (`250` patches)** | **250 atomic Clean-Room patches**, **In-Chat Recalled DM (`🗑 Recalled • HH:mm`)**, **Full Ghost Suite, Flip-to-Hide Panic & 9:16 Safe-Zone**, **Circadian OLED Shift, DM CRM Notes, GPS Spoofer & Granular UI Hiders** *...and more!* |
| **⚡ Facebook Lite (`50` patches)** | **Zero-Obfuscation `StartupAppComponentFactory` & `ClientApplicationSplittedShell` Hooks**, **Tier-2 On-Device Secondary DEX Micro-Patcher (Ghost Anti-Seen/Anti-Typing, Anti-Unsend, Protocol Reels Ads, PYMK/Meta AI/Telemetry Blocker, C2PA Stripper)**, **Recalled Message Vault, Force SDR Anti-HDR, Stories/Reels Shelf Hider, Anti-Phishing Punycode & Flip-to-Hide Panic**, **Telemetry/Oxygen/Screencast/Badge Shield**, **External Browser + `fbclid` Stripper**, **Reels Double-Tap Time Skip, Short Video Scrubber & HD/SD Downloader**, **Creator Profile Router**, **Native System Font Override**, **Pure Black OLED & Meta Ecosystem Coexistence** *...and more!* |

---

<a id="supported-applications"></a>

## 📱 Supported Applications

<!-- PATCHES_START -->
> **[v1.146.0](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.146.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**809 patches** across **9 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.facebook.lite" width="24" height="24" align="absmiddle" alt=""> [**Facebook Lite**](PATCHES.md#facebook-lite-comfacebooklite) | 50 | `542.0.0.7.103` | [`com.facebook.lite`](https://play.google.com/store/apps/details?id=com.facebook.lite) |
| 2 | <img src="https://publicmetadata.co.uk/com.google.android.apps.maps" width="24" height="24" align="absmiddle" alt=""> [**Google Maps**](PATCHES.md#google-maps-comgoogleandroidappsmaps) | 50 | `26.49.00.1032234246` | [`com.google.android.apps.maps`](https://play.google.com/store/apps/details?id=com.google.android.apps.maps) |
| 3 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 35 | `8.3.0.1035852144` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 4 | <img src="https://publicmetadata.co.uk/com.instagram.android" width="24" height="24" align="absmiddle" alt=""> [**Instagram**](PATCHES.md#instagram-cominstagramandroid) | 250 | `458.0.0.58.163` | [`com.instagram.android`](https://play.google.com/store/apps/details?id=com.instagram.android) |
| 5 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 65 | `2.2.3` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 6 | <img src="https://publicmetadata.co.uk/com.facebook.orca" width="24" height="24" align="absmiddle" alt=""> [**Messenger**](PATCHES.md#messenger-comfacebookorca) | 200 | `590.0.0.61.199` | [`com.facebook.orca`](https://play.google.com/store/apps/details?id=com.facebook.orca) |
| 7 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 50 | `9.95.0 build 3 74836` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 8 | <img src="https://publicmetadata.co.uk/com.spotify.music" width="24" height="24" align="absmiddle" alt=""> [**Spotify**](PATCHES.md#spotify-comspotifymusic) | 48 | `9.2.8.2987` | [`com.spotify.music`](https://play.google.com/store/apps/details?id=com.spotify.music) |
| 9 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 61 | `26.12.01` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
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

> [!TIP]
> **🤝 Morphe Admin Compliance, Clean-Room Integrity & Community Acknowledgements:**
> Strictly following the guidance and standards set by the **Morphe Admins & Maintainers**, all **200 Messenger patches**, **250 Instagram patches**, **50 Google Maps patches**, **35 Google Photos patches**, **54 Spotify patches**, **50 Netflix patches**, **65 Locket patches**, **61 Zalo patches**, and **50 Facebook Lite patches** (**815 total**) in **KazeXor Patches** are independently researched, architected, and implemented **100% clean-room from scratch** against the official APKs — with **zero copied source code** (`modified_by=0`, `0` third-party code reuse, `0` overlapping external patch names, continuously enforced by `PatchNameOriginalityTest` and `provenance_attribution_gate.py --strict`). We only reference high-level user-facing feature concepts and warmly thank the **Morphe Admins** for their clear stewardship alongside inspiring community authors — Facebook Lite: [**@SysAdminDoc**](https://github.com/SysAdminDoc/HushFacebook), [**@andrewliang25**](https://github.com/andrewliang25/morphe-patches), [**@RookieEnough**](https://github.com/RookieEnough/De-Vanced), [**@Just-a-lurker**](https://github.com/Just-a-lurker/facebook-morphe-patches), [**@Prophet1218**](https://github.com/Prophet1218/Facebook-patches), and [**@meridianfresco**](https://github.com/meridianfresco/morphe-meta-patches); Instagram: [**@SysAdminDoc**](https://github.com/SysAdminDoc/HushGram), [**@crimera**](https://github.com/crimera/piko), [**@aic0d3r**](https://github.com/aic0d3r/oxbow), [**@Sayan201**](https://github.com/Sayan201/jellyfinsta-morphe), [**@brosssh**](https://github.com/brosssh/morphe-patches), [**@southstar21dev**](https://github.com/southstar21dev/southstar21-patches), [**@ineednotitle**](https://github.com/ineednotitle/Proteus-Patches), [**@xboyrex**](https://github.com/xboyrex/rex-ig-lite), [**@hemk651**](https://github.com/hemk651/meta-patches), [**@iAmGodKiller**](https://github.com/iAmGodKiller/M3-Redesign), [**@FoxxoOwO**](https://github.com/FoxxoOwO/foxxo-patches), [**@WaggBR**](https://github.com/WaggBR/Wagg13Patch_Morphe), [**@SoCuul**](https://github.com/SoCuul/SCInsta), and the **Eclipse 2 / Instafel / ReGram / Theta** communities; Messenger: [**@SysAdminDoc**](https://github.com/SysAdminDoc/HushMessenger), [**@anhtuan1402**](https://github.com/anhtuan1402/aqua-patches), [**@RookieEnough**](https://github.com/RookieEnough/De-Vanced), [**@Just-a-lurker**](https://github.com/Just-a-lurker/messenger-morphe-patches), [**@rushiforai**](https://github.com/rushiforai/morphe-patches), [**@Prophet1218**](https://github.com/Prophet1218/Facebook-patches), [**@mnhqngl**](https://github.com/mnhqngl/quang-patches); Google Maps: [**@bearinmindcat**](https://github.com/bearinmindcat/morphe-patches), [**@fangkampanat**](https://github.com/fangkampanat/google-maps-automotive-patches), [**@johninnld**](https://gitlab.com/johninnld/nl-morphe-patches), [**@ShindouAris**](https://github.com/ShindouAris/morphe-patches), [**@v1rtu0s**](https://github.com/v1rtu0s/morphe-googlemaps-blitzer), [**@svenit**](https://github.com/svenit/duoauto-patches), [**@kennyric**](https://github.com/kennyric/byd-maps-patches), [**@thititongumpun**](https://github.com/thititongumpun/c5-patches), [**@Dan1elTheMan1el**](https://github.com/Dan1elTheMan1el/Morphe-Patches), [**@shuili1013**](https://github.com/shuili1013/Maps-AA-AnyMode-Morphe), [**@Johnnycyan**](https://github.com/Johnnycyan/waze-morphe-patches), [**@selim-durmus**](https://github.com/selim-durmus/ungoogled-maps-local-enhancements), [**@darkfakinaway69**](https://github.com/darkfakinaway69/byd-app-morphe-patches), [**@bartlomiejfornalczyk**](https://github.com/bartlomiejfornalczyk/morphe-patches), [**@richomeless**](https://github.com/richomeless/x-swipe-patch), [**@rhubarbshoelaces**](https://github.com/rhubarbshoelaces/morphe-patches), [**@hyperstown**](https://github.com/hyperstown/maps-patches); Google Photos: [**@Akash-Sriram**](https://github.com/Akash-Sriram/morphe-google-photos), [**@lokesh-sparrow**](https://github.com/lokesh-sparrow/loki-patches), [**@kasimeka**](https://github.com/kasimeka/morphe-patches), [**@ineednotitle**](https://github.com/ineednotitle/Proteus-Patches), [**@mjyoke1111**](https://github.com/mjyoke1111/gphotos-ultimate), and [**@hmy0901**](https://github.com/hmy0901/GPhotos-MediaScanner) — for inspiring helpful ideas across the open-source ecosystem! *(Full details in [`docs/UPSTREAM.md`](docs/UPSTREAM.md)).*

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
