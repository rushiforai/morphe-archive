<div align="center">

# 💧 Aqua Patches

**Custom, feature-rich [Morphe](https://morphe.software) patches built for everyday Android apps.**<br>
<sub>Bộ patch [Morphe](https://morphe.software) tùy chỉnh, nhiều tính năng cho các ứng dụng Android phổ biến hằng ngày.</sub>

<br>

[![Release](https://img.shields.io/github/v/release/anhtuan1402/aqua-patches?style=flat-square&color=4DA9A9&label=Release)](https://github.com/anhtuan1402/aqua-patches/releases/latest)
[![Build](https://img.shields.io/github/actions/workflow/status/anhtuan1402/aqua-patches/release.yml?style=flat-square&color=2D5BA8&label=Build)](https://github.com/anhtuan1402/aqua-patches/actions)
[![Downloads](https://img.shields.io/github/downloads/anhtuan1402/aqua-patches/total?style=flat-square&color=38BDF8&label=Downloads)](https://github.com/anhtuan1402/aqua-patches/releases)
[![License](https://img.shields.io/badge/License-GPL--3.0-2D5BA8?style=flat-square)](LICENSE)

<br>

<a href="https://morphe.software/add-source?github=anhtuan1402/aqua-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="50">
</a>

<br><br>

[**🇺🇸 English**](#-english) &nbsp;·&nbsp; [**🇻🇳 Tiếng Việt**](#-tiếng-việt) &nbsp;·&nbsp; [**🩹 Patches**](#-patches-list--danh-sách-patch) &nbsp;·&nbsp; [**🛠️ Build**](#-building-locally--tự-build-trên-máy) &nbsp;·&nbsp; [**📜 License**](#-license--giấy-phép)

</div>

---

<a id="-english"></a>

## 🇺🇸 English

### ✨ Highlights

Each app includes a dedicated **Aqua Settings** page with live toggles so you can customize behavior directly inside the app — no re-patching required.

| App | Key Features |
| :--- | :--- |
| **Zalo** | Floating **Liquid Glass** navigation bar · Keep recalled messages · Hide read receipts & typing indicator · View online status privately · Peek & Pop chat preview · Bypass conversation protection · Drive backup via microG · Block Feed, Message & Video ads · Original-quality photos · ZCloud, zStyle & call recording · Foldable two-column UI · Custom app icons |
| **Messenger** | Floating **Liquid Glass** navigation bar · Keep unsent messages · Appear offline · Anonymous Story viewing & Story hold · Hide read receipts & typing indicator · Disable screenshot detection & `FLAG_SECURE` · Original-quality videos · Confirm before calling · Hide ads, Stories tray & Meta AI · External browser with clean links |
| **Facebook** | Floating **Liquid Glass** navigation bar · One-tap HD media downloader (Photos, Videos, Reels & Stories) · Bypass Profile Picture Guard & screenshots · Anonymous Story viewing & Story hold · Hide ads, Reels, suggestions & Meta AI · Disable feed auto-refresh · Hide nav tabs · Custom app icon · External browser with tracking cleaner |
| **Locket Widget** | Unlock Gold & Pro features · 60s video recording with mic toggle · GLES2 live film filters & offline portrait beauty · Photobooth & **363 WebP frames** + **5 animated themes** · No-crop photo fit · Ghost mode · Keep deleted Lockets · Remove watermarks, ads, telemetry & EXIF metadata |
| **Gboard** | **ColorOS 17** UI & frosted glass theme · Custom clipboard character limit · Signature bypass · Optional package rename |
| **Block Blast!** | Remove ads · Unlock VIP |

> [!TIP]
> **Lightweight bundle (on-demand Locket frames):** All 363 curated & Elingo WebP frames are hosted on the dedicated [`locket-frames`](https://github.com/anhtuan1402/aqua-patches/tree/locket-frames) branch instead of being bundled inside the `.mpp` file. Frames download only when opened via CDN (with automatic GitHub raw fallback) and cache permanently on your device for instant offline use.

### 🚀 Installation

1. **One-click (recommended):** Tap the **Add to Morphe** button at the top of this page.
2. **Manual:** Open **Morphe Manager** → **Sources** → **Add source**, then paste:
   ```text
   https://github.com/anhtuan1402/aqua-patches
   ```
3. Pick a supported app version matching the table below, select your desired patches, and patch the APK.

For desktop patching, load the `.mpp` bundle from [Releases](https://github.com/anhtuan1402/aqua-patches/releases/latest) in [**Morphe Desktop**](https://github.com/MorpheApp/morphe-desktop). Need help? Check the [**Morphe Documentation**](https://github.com/MorpheApp/morphe-documentation).

---

<a id="-tiếng-việt"></a>

## 🇻🇳 Tiếng Việt

### ✨ Tính năng nổi bật

Mỗi ứng dụng đều có trang **Aqua Settings** riêng với các công tắc bật/tắt trực tiếp ngay trong app — không cần patch lại.

| Ứng dụng | Tính năng chính |
| :--- | :--- |
| **Zalo** | Thanh điều hướng **Liquid Glass** nổi · Giữ tin nhắn đã thu hồi · Ẩn đã xem & đang nhập · Xem trạng thái online kín đáo · Xem trước tin nhắn kiểu Peek & Pop · Bỏ chặn bảo vệ cuộc trò chuyện · Sao lưu Google Drive qua microG · Chặn quảng cáo Nhật ký, Tin nhắn & Video · Gửi ảnh gốc · ZCloud, zStyle & ghi âm cuộc gọi · Giao diện 2 cột máy gập · Đổi biểu tượng app |
| **Messenger** | Thanh điều hướng **Liquid Glass** nổi · Giữ tin nhắn đã thu hồi · Chế độ ngoại tuyến (Appear offline) · Xem Story ẩn danh & giữ dừng Story · Ẩn đã xem & đang nhập · Tắt phát hiện chụp màn hình & bỏ `FLAG_SECURE` · Gửi video chất lượng gốc · Xác nhận trước khi gọi · Ẩn quảng cáo, khay Story & Meta AI · Mở link ngoài & xóa tham số theo dõi |
| **Facebook** | Thanh điều hướng **Liquid Glass** nổi · Tải ảnh/video/Reels/Story HD 1 chạm · Chụp màn hình & vượt khiên bảo vệ ảnh đại diện · Xem Story ẩn danh & giữ dừng Story · Ẩn quảng cáo, Reels, gợi ý & Meta AI · Tắt tự làm mới Bảng tin · Ẩn các tab điều hướng · Đổi biểu tượng app · Mở link ngoài & xóa tham số theo dõi |
| **Locket Widget** | Mở khóa Gold & Pro · Quay video 60 giây kèm bật/tắt micro · Bộ lọc film GLES2 trực tiếp & làm đẹp chân dung offline · Photobooth, **363 khung WebP** & **5 chủ đề động** · Ảnh không cắt xén · Chế độ ẩn danh (Ghost mode) · Giữ Locket đã xóa · Xóa watermark, quảng cáo, telemetry & dữ liệu EXIF |
| **Gboard** | Giao diện **ColorOS 17** & kính mờ (Glass) · Tùy chỉnh giới hạn ký tự bộ nhớ tạm · Bỏ qua kiểm tra chữ ký · Đổi tên gói (tùy chọn) |
| **Block Blast!** | Xóa quảng cáo · Mở khóa VIP |

> [!TIP]
> **Gói `.mpp` siêu nhẹ (tải khung Locket theo nhu cầu):** Toàn bộ 363 khung ảnh WebP (curated & Elingo) được tách sang nhánh [`locket-frames`](https://github.com/anhtuan1402/aqua-patches/tree/locket-frames) thay vì đóng gói sẵn trong `.mpp`. Khung chỉ tải khi bạn mở bảng chọn hoặc bấm sử dụng qua CDN (tự fallback sang GitHub raw) và được lưu cache vĩnh viễn trên máy để dùng offline ngay lập tức.

### 🚀 Hướng dẫn cài đặt

1. **Thêm nhanh 1 chạm (khuyên dùng):** Nhấn nút **Add to Morphe** ở đầu trang.
2. **Thêm thủ công:** Mở **Morphe Manager** → **Sources** → **Add source**, sau đó dán đường dẫn:
   ```text
   https://github.com/anhtuan1402/aqua-patches
   ```
3. Chọn đúng phiên bản ứng dụng được hỗ trợ ở bảng bên dưới, tích chọn các patch bạn muốn và tiến hành patch APK.

Nếu patch trên máy tính, tải file `.mpp` tại [Releases](https://github.com/anhtuan1402/aqua-patches/releases/latest) và mở bằng [**Morphe Desktop**](https://github.com/MorpheApp/morphe-desktop). Xem thêm [**Tài liệu Morphe**](https://github.com/MorpheApp/morphe-documentation).

---

<a id="-patches-list--danh-sách-patch"></a>

## 🩹 Patches List / Danh sách Patch

<!-- PATCHES_START -->
> **[v1.24.0](https://github.com/anhtuan1402/aqua-patches/releases/tag/v1.24.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**71 patches** across **6 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.block.juggle" width="24" height="24" align="absmiddle" alt=""> [**Block Blast!**](PATCHES.md#block-blast-comblockjuggle) | 2 | `11.2.4`, `11.2.2`, `10.4.5` | [`com.block.juggle`](https://play.google.com/store/apps/details?id=com.block.juggle) |
| 2 | <img src="https://publicmetadata.co.uk/com.facebook.katana" width="24" height="24" align="absmiddle" alt=""> [**Facebook**](PATCHES.md#facebook-comfacebookkatana) | 13 | `590.1.0.55.111`, `590.0.0.3.111` | [`com.facebook.katana`](https://play.google.com/store/apps/details?id=com.facebook.katana) |
| 3 | <img src="https://publicmetadata.co.uk/com.google.android.inputmethod.latin" width="24" height="24" align="absmiddle" alt=""> [**Gboard**](PATCHES.md#gboard-comgoogleandroidinputmethodlatin) | 4 | `18.8.4.1022711984-release-arm64-v8a`, `18.8.3.1022711984-release-arm64-v8a` | [`com.google.android.inputmethod.latin`](https://play.google.com/store/apps/details?id=com.google.android.inputmethod.latin) |
| 4 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 10 | `2.5.2` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 5 | <img src="https://publicmetadata.co.uk/com.facebook.orca" width="24" height="24" align="absmiddle" alt=""> [**Messenger**](PATCHES.md#messenger-comfacebookorca) | 18 | `590.0.0.61.199`, `589.0.0.118.98` | [`com.facebook.orca`](https://play.google.com/store/apps/details?id=com.facebook.orca) |
| 6 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 24 | `26.12.02`, `26.12.01`, `26.11.01` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END -->

> [!NOTE]
> The table above updates automatically on every tagged release. For the latest test builds before a release tag, grab the `.mpp` artifact from the [**Actions**](https://github.com/anhtuan1402/aqua-patches/actions) tab.<br>
> <sub>Bảng trên được cập nhật tự động mỗi khi phát hành bản release mới. Để dùng bản thử nghiệm mới nhất, tải artifact `.mpp` trong mục [**Actions**](https://github.com/anhtuan1402/aqua-patches/actions).</sub>

---

<a id="-building-locally--tự-build-trên-máy"></a>

## 🛠️ Building Locally / Tự build trên máy

**Prerequisites / Yêu cầu:** JDK 21 & Android SDK.

```bash
git clone https://github.com/anhtuan1402/aqua-patches.git
cd aqua-patches
./gradlew :patches:buildAndroid
```

Output / File đầu ra:

```text
patches/build/libs/patches-*.mpp
```

> On Windows PowerShell, use `.\gradlew.bat :patches:buildAndroid` · Trên Windows PowerShell, chạy `.\gradlew.bat :patches:buildAndroid`.

<details>
<summary><b>📁 Repository Structure / Cấu trúc dự án</b></summary>

```text
aqua-patches/
├── patches/                # Kotlin patch definitions & bytecode hooks
│   └── src/main/kotlin/app/aqua/patches/
│       ├── blockblast/
│       ├── facebook/
│       ├── gboard/
│       ├── locket/
│       ├── messenger/
│       └── zalo/
├── extensions/
│   ├── extension/          # Shared runtime UI, Liquid Glass, Aqua Settings & camera engine
│   └── coloros17/          # ColorOS 17 Gboard theme & settings extension
├── .github/                # CI release workflow, assets & README generator
└── patches-bundle.json     # Latest release bundle metadata for Morphe Manager
```

</details>

---

## ⚠️ Disclaimer / Lưu ý

This project is an independent collection of patches and is **not** affiliated with, endorsed by, or sponsored by any of the listed app developers. Users are responsible for complying with applicable laws and terms of service.<br>
<sub>Dự án này là bộ sưu tập patch độc lập, <b>không</b> liên kết, chứng thực hay tài trợ bởi bất kỳ nhà phát triển ứng dụng nào kể trên. Người dùng tự chịu trách nhiệm tuân thủ pháp luật và điều khoản dịch vụ.</sub>

<a id="-license--giấy-phép"></a>

## 📜 License / Giấy phép

Licensed under the [**GNU General Public License v3.0**](LICENSE).

<div align="center">

<sub>Made with 💧 by <a href="https://github.com/anhtuan1402">anhtuan1402</a></sub>

</div>
