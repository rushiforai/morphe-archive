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

In apps with **Aqua Settings**, you can change options without patching again.

<!-- HIGHLIGHTS_EN_START -->
| App | Key Features |
| :--- | :--- |
| **Zalo** | Floating **Liquid Glass** navigation bar · Keep recalled messages · Hide read receipts &amp; typing indicator · View online status privately · Peek &amp; Pop chat preview · Bypass conversation protection · Drive backup via microG · Block Feed, Message &amp; Video ads · Original-quality photos · ZCloud, zStyle &amp; call recording · Foldable two-column UI · Custom app icons · [24 patches](PATCHES.md#zalo-comzingzalo) |
| **Messenger** | Floating **Liquid Glass** navigation bar · Keep unsent messages · Appear offline · Anonymous Story viewing &amp; Story hold · Hide read receipts &amp; typing indicator · Disable screenshot detection &amp; `FLAG_SECURE` · Original-quality videos · Confirm before calling · Hide ads, Stories tray &amp; Meta AI · External browser with clean links · [18 patches](PATCHES.md#messenger-comfacebookorca) |
| **Facebook** | Floating **Liquid Glass** navigation bar · One-tap HD media downloader (Photos, Videos, Reels &amp; Stories) · Bypass Profile Picture Guard &amp; screenshots · Anonymous Story viewing &amp; Story hold · Hide ads, Reels, suggestions &amp; Meta AI · Disable feed auto-refresh · Hide nav tabs · Custom app icon · External browser with tracking cleaner · [13 patches](PATCHES.md#facebook-comfacebookkatana) |
| **Locket Widget** | Unlock Gold &amp; Pro features · 60s video recording with mic toggle · GLES2 live film filters &amp; offline portrait beauty · Photobooth &amp; **363 WebP frames** + **5 animated themes** · No-crop photo fit · Ghost mode · Keep deleted Lockets · Remove watermarks, ads, telemetry &amp; EXIF metadata · [11 patches](PATCHES.md#locket-widget-comlocketlocket) |
| **Gboard** | **ColorOS 17** UI &amp; frosted glass theme · Custom clipboard character limit · Signature bypass · Optional package rename · [5 patches](PATCHES.md#gboard-comgoogleandroidinputmethodlatin) |
| **Block Blast!** | Remove ads · Unlock VIP · [2 patches](PATCHES.md#block-blast-comblockjuggle) |
| **Xiaomi Home** | Show Mainland China devices in other regions · Dismiss region warnings · Prevent startup crashes after re-signing · [3 patches](PATCHES.md#xiaomi-home-comxiaomismarthome) |
<!-- HIGHLIGHTS_EN_END -->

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

Với ứng dụng có **Aqua Settings**, bạn có thể thay đổi tùy chọn mà không cần vá lại.

<!-- HIGHLIGHTS_VI_START -->
| Ứng dụng | Tính năng chính |
| :--- | :--- |
| **Zalo** | Thanh điều hướng **Liquid Glass** nổi · Giữ tin nhắn đã thu hồi · Ẩn đã xem &amp; đang nhập · Xem trạng thái online kín đáo · Xem trước tin nhắn kiểu Peek &amp; Pop · Bỏ chặn bảo vệ cuộc trò chuyện · Sao lưu Google Drive qua microG · Chặn quảng cáo Nhật ký, Tin nhắn &amp; Video · Gửi ảnh gốc · ZCloud, zStyle &amp; ghi âm cuộc gọi · Giao diện 2 cột máy gập · Đổi biểu tượng app · [24 bản vá](PATCHES.md#zalo-comzingzalo) |
| **Messenger** | Thanh điều hướng **Liquid Glass** nổi · Giữ tin nhắn đã thu hồi · Chế độ ngoại tuyến (Appear offline) · Xem Story ẩn danh &amp; giữ dừng Story · Ẩn đã xem &amp; đang nhập · Tắt phát hiện chụp màn hình &amp; bỏ `FLAG_SECURE` · Gửi video chất lượng gốc · Xác nhận trước khi gọi · Ẩn quảng cáo, khay Story &amp; Meta AI · Mở link ngoài &amp; xóa tham số theo dõi · [18 bản vá](PATCHES.md#messenger-comfacebookorca) |
| **Facebook** | Thanh điều hướng **Liquid Glass** nổi · Tải ảnh/video/Reels/Story HD 1 chạm · Chụp màn hình &amp; vượt khiên bảo vệ ảnh đại diện · Xem Story ẩn danh &amp; giữ dừng Story · Ẩn quảng cáo, Reels, gợi ý &amp; Meta AI · Tắt tự làm mới Bảng tin · Ẩn các tab điều hướng · Đổi biểu tượng app · Mở link ngoài &amp; xóa tham số theo dõi · [13 bản vá](PATCHES.md#facebook-comfacebookkatana) |
| **Locket Widget** | Mở khóa Gold &amp; Pro · Quay video 60 giây kèm bật/tắt micro · Bộ lọc film GLES2 trực tiếp &amp; làm đẹp chân dung offline · Photobooth, **363 khung WebP** &amp; **5 chủ đề động** · Ảnh không cắt xén · Chế độ ẩn danh (Ghost mode) · Giữ Locket đã xóa · Xóa watermark, quảng cáo, telemetry &amp; dữ liệu EXIF · [11 bản vá](PATCHES.md#locket-widget-comlocketlocket) |
| **Gboard** | Giao diện **ColorOS 17** &amp; kính mờ (Glass) · Tùy chỉnh giới hạn ký tự bộ nhớ tạm · Bỏ qua kiểm tra chữ ký · Đổi tên gói (tùy chọn) · [5 bản vá](PATCHES.md#gboard-comgoogleandroidinputmethodlatin) |
| **Block Blast!** | Xóa quảng cáo · Mở khóa VIP · [2 bản vá](PATCHES.md#block-blast-comblockjuggle) |
| **Xiaomi Home** | Hiển thị thiết bị nội địa Trung Quốc ở các khu vực khác · Ẩn cảnh báo vùng · Tránh tự thoát khi mở ứng dụng đã ký lại · [3 bản vá](PATCHES.md#xiaomi-home-comxiaomismarthome) |
<!-- HIGHLIGHTS_VI_END -->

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
> **[v1.26.2](https://github.com/anhtuan1402/aqua-patches/releases/tag/v1.26.2)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**76 patches** across **7 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.block.juggle" width="24" height="24" align="absmiddle" alt=""> [**Block Blast!**](PATCHES.md#block-blast-comblockjuggle) | 2 | `11.2.6`, `11.2.5`, `11.2.4`, `11.2.2`, `10.4.5` | [`com.block.juggle`](https://play.google.com/store/apps/details?id=com.block.juggle) |
| 2 | <img src="https://publicmetadata.co.uk/com.facebook.katana" width="24" height="24" align="absmiddle" alt=""> [**Facebook**](PATCHES.md#facebook-comfacebookkatana) | 13 | `591.1.0.61.56`, `590.1.0.55.111`, `590.0.0.3.111` | [`com.facebook.katana`](https://play.google.com/store/apps/details?id=com.facebook.katana) |
| 3 | <img src="https://publicmetadata.co.uk/com.google.android.inputmethod.latin" width="24" height="24" align="absmiddle" alt=""> [**Gboard**](PATCHES.md#gboard-comgoogleandroidinputmethodlatin) | 5 | `18.8.4.1022711984-release-arm64-v8a`, `18.8.3.1022711984-release-arm64-v8a` | [`com.google.android.inputmethod.latin`](https://play.google.com/store/apps/details?id=com.google.android.inputmethod.latin) |
| 4 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 11 | `2.6.2`, `2.5.2` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 5 | <img src="https://publicmetadata.co.uk/com.facebook.orca" width="24" height="24" align="absmiddle" alt=""> [**Messenger**](PATCHES.md#messenger-comfacebookorca) | 18 | `593.0.0.0.56`, `591.1.0.72.94`, `590.0.0.61.199`, `589.0.0.118.98` | [`com.facebook.orca`](https://play.google.com/store/apps/details?id=com.facebook.orca) |
| 6 | <img src="https://publicmetadata.co.uk/com.xiaomi.smarthome" width="24" height="24" align="absmiddle" alt=""> [**Xiaomi Home**](PATCHES.md#xiaomi-home-comxiaomismarthome) | 3 | `experimental 11.6.501` | [`com.xiaomi.smarthome`](https://play.google.com/store/apps/details?id=com.xiaomi.smarthome) |
| 7 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 24 | `26.12.02`, `26.12.01`, `26.11.01` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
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
