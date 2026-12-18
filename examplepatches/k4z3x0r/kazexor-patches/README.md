<a id="kazexor-patches"></a>

<div align="center">

![KazeXor Patches](.github/brand/banner.png)

<details>
<summary>Aurora X0R</summary>

<picture>
  <source media="(prefers-color-scheme: dark)" srcset=".github/assets/kazexor-banner-dark.svg">
  <source media="(prefers-color-scheme: light)" srcset=".github/assets/kazexor-banner-light.svg">
  <img alt="KazeXor Patches — Clean-Room Non-Root Android Patch Suite" src=".github/assets/kazexor-banner-dark.svg" width="100%">
</picture>

</details>

<br/>

[![Add to Morphe](https://img.shields.io/badge/ADD_TO_MORPHE-FFB000?style=for-the-badge&logo=android&logoColor=111111)](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches)
[![GPL-3.0 + §7(b)(c)](https://img.shields.io/badge/GPL--3.0_%2B_%C2%A77(b)(c)-1F6FEB?style=for-the-badge)](LICENSE)
![1001 patches · 20 apps](https://img.shields.io/badge/1001_patches-20_apps-10B981?style=for-the-badge)

**Non-root Android patch suite built clean-room for Morphe · Single-target APK baseline · Permanent research archive**

[Tiếng Việt](#tieng-viet) · [English](#english) · [Patch Catalog](PATCHES.md) · [Research KB](research/INDEX.md) · [Discussions](https://github.com/k4z3x0r/kazexor-patches/discussions)

</div>

---

<a id="tieng-viet"></a>

## Tiếng Việt

[Tra cứu bản vá](https://k4z3x0r.github.io/#android) · [Lộ trình](ROADMAP.md) · [Tài liệu](https://k4z3x0r.github.io/#docs)

**KazeXor Patches** là bộ bản vá Android không cần root tương thích Morphe, được phát triển độc lập theo chuẩn clean-room với trung tâm cấu hình **Aurora X0R** tích hợp ngay trong cài đặt từng ứng dụng.

### Chọn bản phát hành

- **Dùng hằng ngày** · Chọn [bản ổn định mới nhất](https://github.com/k4z3x0r/kazexor-patches/releases/latest).
- **Thử thay đổi mới** · Xem các bản có nhãn `Pre-release` trong [danh sách phát hành](https://github.com/k4z3x0r/kazexor-patches/releases).

Đối chiếu tên gói và phiên bản APK trong [bảng tương thích](#ung-dung-ho-tro), sau đó [kiểm tra tệp tải về](docs/PATCHES.md). Chỉ những dòng ghi **Đã kiểm thử** mới xác nhận đã thử trên thiết bị thật.

- **Một phiên bản mục tiêu / ứng dụng:** Toàn bộ bảng phiên bản, `patches-list.json`, `PATCHES.md` và metadata kiểm thử được đồng bộ tự động từ một nguồn sự thật duy nhất ([`docs/compatibility/app-baseline.json`](docs/compatibility/app-baseline.json)).
- **Minh bạch trạng thái kiểm thử:** Cột **Trạng thái** tách biệt rõ **Phiên bản mục tiêu (`Mục tiêu · REA`)** đã xác minh APK gốc & chỉ mục tĩnh với **Phiên bản đã kiểm thử thiết bị thực (`Đã kiểm thử`)**.
- **Kho tri thức nghiên cứu lâu dài:** Tài liệu kiến trúc, lịch sử phiên bản và báo cáo tương thích được lưu trữ tích lũy tại [`research/INDEX.md`](research/INDEX.md).

<a id="huong-dan-cai-dat"></a>

### Cài đặt nhanh

1. [Thêm nguồn vào Morphe Manager](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches) (hoặc **Sources → + → Remote** → `https://github.com/k4z3x0r/kazexor-patches`).
2. Chuẩn bị APK gốc khớp chính xác **tên gói** và **phiên bản mục tiêu** trong bảng dưới.
3. Chọn các bản vá **Recommended**, bấm **Patch** và cài đặt.

[Danh mục chi tiết](PATCHES.md) · [Xác minh gói tải về](docs/PATCHES.md) · [Báo lỗi](https://github.com/k4z3x0r/kazexor-patches/issues/new/choose)

<a id="ung-dung-ho-tro"></a>

### Danh sách ứng dụng

Trong 970 mục của danh mục, [146 mục thử nghiệm](engineering/qa/2026-12-17-dev16/controls.tsv) chưa có mã xử lý trên Instagram và Locket. Morphe bỏ qua các mục này khi chọn **Recommended**. Ứng dụng ẩn công tắc tương ứng và giữ nguyên tùy chọn cũ.

<!-- PATCHES_START_VI -->
> **[v1.158.0](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.158.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1001 bản vá** trên **20 ứng dụng**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Danh mục đầy đủ](PATCHES.md)

| # | Ứng dụng | Bản vá | Phiên bản mục tiêu | Trạng thái | Tên gói |
|---:|---|---:|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.cloudflare.onedotonedotonedotone" width="24" height="24" align="absmiddle" alt=""> [**1.1.1.1 WARP**](PATCHES.md#1111-warp-comcloudflareonedotonedotonedotone) | 5 | `6.38.12` | `Đã kiểm thử` | [`com.cloudflare.onedotonedotonedotone`](https://play.google.com/store/apps/details?id=com.cloudflare.onedotonedotonedotone) |
| 2 | <img src="https://publicmetadata.co.uk/com.amazon.mp3" width="24" height="24" align="absmiddle" alt=""> [**Amazon Music**](PATCHES.md#amazon-music-comamazonmp3) | 6 | — | `Mục tiêu` | [`com.amazon.mp3`](https://play.google.com/store/apps/details?id=com.amazon.mp3) |
| 3 | <img src="https://publicmetadata.co.uk/com.booking" width="24" height="24" align="absmiddle" alt=""> [**Booking**](PATCHES.md#booking-combooking) | 20 | `71.8.1` | `Mục tiêu · REA` | [`com.booking`](https://play.google.com/store/apps/details?id=com.booking) |
| 4 | <img src="https://publicmetadata.co.uk/com.duolingo" width="24" height="24" align="absmiddle" alt=""> [**Duolingo**](PATCHES.md#duolingo-comduolingo) | 14 | `6.109.5` | `Mục tiêu · REA` | [`com.duolingo`](https://play.google.com/store/apps/details?id=com.duolingo) |
| 5 | <img src="https://publicmetadata.co.uk/com.facebook.katana" width="24" height="24" align="absmiddle" alt=""> [**Facebook**](PATCHES.md#facebook-comfacebookkatana) | 10 | `591.1.0.61.56` | `Mục tiêu · REA` | [`com.facebook.katana`](https://play.google.com/store/apps/details?id=com.facebook.katana) |
| 6 | <img src="https://publicmetadata.co.uk/com.facebook.lite" width="24" height="24" align="absmiddle" alt=""> [**Facebook Lite**](PATCHES.md#facebook-lite-comfacebooklite) | 50 | `543.0.0.6.108` | `Mục tiêu · REA` | [`com.facebook.lite`](https://play.google.com/store/apps/details?id=com.facebook.lite) |
| 7 | <img src="https://publicmetadata.co.uk/com.alphainventor.filemanager" width="24" height="24" align="absmiddle" alt=""> [**File Manager Plus**](PATCHES.md#file-manager-plus-comalphainventorfilemanager) | 4 | — | `Mục tiêu` | [`com.alphainventor.filemanager`](https://play.google.com/store/apps/details?id=com.alphainventor.filemanager) |
| 8 | <img src="https://publicmetadata.co.uk/com.google.android.apps.maps" width="24" height="24" align="absmiddle" alt=""> [**Google Maps**](PATCHES.md#google-maps-comgoogleandroidappsmaps) | 50 | `26.50.01.1037654286` | `Mục tiêu · REA` | [`com.google.android.apps.maps`](https://play.google.com/store/apps/details?id=com.google.android.apps.maps) |
| 9 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 35 | `8.4.0.1038368332` | `Đã kiểm thử` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 10 | <img src="https://publicmetadata.co.uk/com.instagram.android" width="24" height="24" align="absmiddle" alt=""> [**Instagram**](PATCHES.md#instagram-cominstagramandroid) | 250 | `459.0.0.47.68` | `Mục tiêu · REA` | [`com.instagram.android`](https://play.google.com/store/apps/details?id=com.instagram.android) |
| 11 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 113 | `2.5.2` | `Mục tiêu · REA` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 12 | <img src="https://publicmetadata.co.uk/com.facebook.orca" width="24" height="24" align="absmiddle" alt=""> [**Messenger**](PATCHES.md#messenger-comfacebookorca) | 200 | `590.0.0.61.199` | `Đã kiểm thử` | [`com.facebook.orca`](https://play.google.com/store/apps/details?id=com.facebook.orca) |
| 13 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 50 | `9.96.1 build 16 74920` | `Mục tiêu · REA` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 14 | <img src="https://publicmetadata.co.uk/com.reddit.frontpage" width="24" height="24" align="absmiddle" alt=""> [**Reddit**](PATCHES.md#reddit-comredditfrontpage) | 18 | `2026.50.0` | `Mục tiêu · REA` | [`com.reddit.frontpage`](https://play.google.com/store/apps/details?id=com.reddit.frontpage) |
| 15 | <img src="https://publicmetadata.co.uk/com.soundcloud.android" width="24" height="24" align="absmiddle" alt=""> [**SoundCloud**](PATCHES.md#soundcloud-comsoundcloudandroid) | 11 | `2026.12.04-release` | `Đã kiểm thử` | [`com.soundcloud.android`](https://play.google.com/store/apps/details?id=com.soundcloud.android) |
| 16 | <img src="https://publicmetadata.co.uk/com.spotify.music" width="24" height="24" align="absmiddle" alt=""> [**Spotify**](PATCHES.md#spotify-comspotifymusic) | 49 | `9.2.8.2987` | `Đã kiểm thử` | [`com.spotify.music`](https://play.google.com/store/apps/details?id=com.spotify.music) |
| 17 | <img src="https://publicmetadata.co.uk/com.instagram.barcelona" width="24" height="24" align="absmiddle" alt=""> [**Threads**](PATCHES.md#threads-cominstagrambarcelona) | 19 | `459.0.0.50.69` | `Đã kiểm thử` | [`com.instagram.barcelona`](https://play.google.com/store/apps/details?id=com.instagram.barcelona) |
| 18 | <img src="https://publicmetadata.co.uk/com.tinder" width="24" height="24" align="absmiddle" alt=""> [**Tinder**](PATCHES.md#tinder-comtinder) | 14 | `17.47.0` | `Đã kiểm thử` | [`com.tinder`](https://play.google.com/store/apps/details?id=com.tinder) |
| 19 | <img src="https://publicmetadata.co.uk/com.waze" width="24" height="24" align="absmiddle" alt=""> [**Waze**](PATCHES.md#waze-comwaze) | 18 | `5.30.0.0` | `Đã kiểm thử` | [`com.waze`](https://play.google.com/store/apps/details?id=com.waze) |
| 20 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 65 | `26.12.02` | `Mục tiêu · REA` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END_VI -->

> **Ghi chú trạng thái:** `Mục tiêu · REA` = APK gốc đã xác minh SHA-256 & lập chỉ mục tĩnh REA; kiểm thử runtime trên thiết bị Android thực được ghi nhận riêng theo từng đợt phát hành tại [`research/apps/`](research/INDEX.md).

---

<a id="english"></a>

## English

**KazeXor Patches** is an independently engineered, clean-room, non-root Android patch suite for Morphe, featuring the **Aurora X0R** in-app settings hub.

- **Single Target Baseline:** Every app maintains one active target APK version, automatically synchronized from a single source of truth ([`docs/compatibility/app-baseline.json`](docs/compatibility/app-baseline.json)) into `patches-list.json`, `PATCHES.md`, and this README.
- **Honest Compatibility Status:** Target versions verified via stock APK + static REA (`Target · REA`) are explicitly distinguished from physical-device verified builds (`Verified`).
- **Cumulative Research Archive:** Cross-version architecture maps, historical version records, and compatibility audits live permanently in [`research/INDEX.md`](research/INDEX.md).

### Choose a release

For everyday use, start with the [latest stable release](https://github.com/k4z3x0r/kazexor-patches/releases/latest). To try upcoming changes, look for the `Pre-release` label under [all releases](https://github.com/k4z3x0r/kazexor-patches/releases).

Check the package and APK version in the [compatibility table](#supported-applications) and [verify your download](docs/PATCHES.md). Only rows marked **Verified** indicate physical-device testing.

<a id="installation"></a>

### Quick Start

1. [Add source to Morphe Manager](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches) (or paste `https://github.com/k4z3x0r/kazexor-patches` in **Sources → + → Remote**).
2. Match your stock APK **package name** and **target version** to the table below.
3. Select **Recommended** patches, tap **Patch**, and install.

[Full Patch Catalog](PATCHES.md) · [Verify Downloads](docs/PATCHES.md) · [Support](.github/SUPPORT.md) · [Security](.github/SECURITY.md)

<a id="supported-applications"></a>

### Supported Applications

The catalog includes [146 experimental registrations](engineering/qa/2026-12-17-dev16/controls.tsv) for Instagram and Locket with no runtime behavior. Morphe excludes them from **Recommended**. Their switches are hidden and saved preferences are preserved.

<!-- PATCHES_START -->
> **[v1.158.0](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.158.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1001 patches** across **20 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full catalog](PATCHES.md)

| # | App | Patches | Target Version | Status | Package |
|---:|---|---:|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.cloudflare.onedotonedotonedotone" width="24" height="24" align="absmiddle" alt=""> [**1.1.1.1 WARP**](PATCHES.md#1111-warp-comcloudflareonedotonedotonedotone) | 5 | `6.38.12` | `Verified` | [`com.cloudflare.onedotonedotonedotone`](https://play.google.com/store/apps/details?id=com.cloudflare.onedotonedotonedotone) |
| 2 | <img src="https://publicmetadata.co.uk/com.amazon.mp3" width="24" height="24" align="absmiddle" alt=""> [**Amazon Music**](PATCHES.md#amazon-music-comamazonmp3) | 6 | — | `Target` | [`com.amazon.mp3`](https://play.google.com/store/apps/details?id=com.amazon.mp3) |
| 3 | <img src="https://publicmetadata.co.uk/com.booking" width="24" height="24" align="absmiddle" alt=""> [**Booking**](PATCHES.md#booking-combooking) | 20 | `71.8.1` | `Target · REA` | [`com.booking`](https://play.google.com/store/apps/details?id=com.booking) |
| 4 | <img src="https://publicmetadata.co.uk/com.duolingo" width="24" height="24" align="absmiddle" alt=""> [**Duolingo**](PATCHES.md#duolingo-comduolingo) | 14 | `6.109.5` | `Target · REA` | [`com.duolingo`](https://play.google.com/store/apps/details?id=com.duolingo) |
| 5 | <img src="https://publicmetadata.co.uk/com.facebook.katana" width="24" height="24" align="absmiddle" alt=""> [**Facebook**](PATCHES.md#facebook-comfacebookkatana) | 10 | `591.1.0.61.56` | `Target · REA` | [`com.facebook.katana`](https://play.google.com/store/apps/details?id=com.facebook.katana) |
| 6 | <img src="https://publicmetadata.co.uk/com.facebook.lite" width="24" height="24" align="absmiddle" alt=""> [**Facebook Lite**](PATCHES.md#facebook-lite-comfacebooklite) | 50 | `543.0.0.6.108` | `Target · REA` | [`com.facebook.lite`](https://play.google.com/store/apps/details?id=com.facebook.lite) |
| 7 | <img src="https://publicmetadata.co.uk/com.alphainventor.filemanager" width="24" height="24" align="absmiddle" alt=""> [**File Manager Plus**](PATCHES.md#file-manager-plus-comalphainventorfilemanager) | 4 | — | `Target` | [`com.alphainventor.filemanager`](https://play.google.com/store/apps/details?id=com.alphainventor.filemanager) |
| 8 | <img src="https://publicmetadata.co.uk/com.google.android.apps.maps" width="24" height="24" align="absmiddle" alt=""> [**Google Maps**](PATCHES.md#google-maps-comgoogleandroidappsmaps) | 50 | `26.50.01.1037654286` | `Target · REA` | [`com.google.android.apps.maps`](https://play.google.com/store/apps/details?id=com.google.android.apps.maps) |
| 9 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 35 | `8.4.0.1038368332` | `Verified` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 10 | <img src="https://publicmetadata.co.uk/com.instagram.android" width="24" height="24" align="absmiddle" alt=""> [**Instagram**](PATCHES.md#instagram-cominstagramandroid) | 250 | `459.0.0.47.68` | `Target · REA` | [`com.instagram.android`](https://play.google.com/store/apps/details?id=com.instagram.android) |
| 11 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 113 | `2.5.2` | `Target · REA` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 12 | <img src="https://publicmetadata.co.uk/com.facebook.orca" width="24" height="24" align="absmiddle" alt=""> [**Messenger**](PATCHES.md#messenger-comfacebookorca) | 200 | `590.0.0.61.199` | `Verified` | [`com.facebook.orca`](https://play.google.com/store/apps/details?id=com.facebook.orca) |
| 13 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 50 | `9.96.1 build 16 74920` | `Target · REA` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 14 | <img src="https://publicmetadata.co.uk/com.reddit.frontpage" width="24" height="24" align="absmiddle" alt=""> [**Reddit**](PATCHES.md#reddit-comredditfrontpage) | 18 | `2026.50.0` | `Target · REA` | [`com.reddit.frontpage`](https://play.google.com/store/apps/details?id=com.reddit.frontpage) |
| 15 | <img src="https://publicmetadata.co.uk/com.soundcloud.android" width="24" height="24" align="absmiddle" alt=""> [**SoundCloud**](PATCHES.md#soundcloud-comsoundcloudandroid) | 11 | `2026.12.04-release` | `Verified` | [`com.soundcloud.android`](https://play.google.com/store/apps/details?id=com.soundcloud.android) |
| 16 | <img src="https://publicmetadata.co.uk/com.spotify.music" width="24" height="24" align="absmiddle" alt=""> [**Spotify**](PATCHES.md#spotify-comspotifymusic) | 49 | `9.2.8.2987` | `Verified` | [`com.spotify.music`](https://play.google.com/store/apps/details?id=com.spotify.music) |
| 17 | <img src="https://publicmetadata.co.uk/com.instagram.barcelona" width="24" height="24" align="absmiddle" alt=""> [**Threads**](PATCHES.md#threads-cominstagrambarcelona) | 19 | `459.0.0.50.69` | `Verified` | [`com.instagram.barcelona`](https://play.google.com/store/apps/details?id=com.instagram.barcelona) |
| 18 | <img src="https://publicmetadata.co.uk/com.tinder" width="24" height="24" align="absmiddle" alt=""> [**Tinder**](PATCHES.md#tinder-comtinder) | 14 | `17.47.0` | `Verified` | [`com.tinder`](https://play.google.com/store/apps/details?id=com.tinder) |
| 19 | <img src="https://publicmetadata.co.uk/com.waze" width="24" height="24" align="absmiddle" alt=""> [**Waze**](PATCHES.md#waze-comwaze) | 18 | `5.30.0.0` | `Verified` | [`com.waze`](https://play.google.com/store/apps/details?id=com.waze) |
| 20 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 65 | `26.12.02` | `Target · REA` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END -->

> **Status legend:** `Target · REA` = stock APK SHA-256 & static REA baseline verified; physical non-root Android device verification is tracked independently per release in [`research/INDEX.md`](research/INDEX.md).

---

<a id="license"></a>

## License, Attribution & Acknowledgements

Copyright © 2026 [k4z3x0r](https://github.com/k4z3x0r/kazexor-patches). Licensed under [GPL-3.0](LICENSE) with additional terms under §7(b) and §7(c) in [NOTICE](NOTICE). See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md), [docs/REDISTRIBUTION.md](docs/REDISTRIBUTION.md), [docs/PROVENANCE.md](docs/PROVENANCE.md), and [docs/UPSTREAM.md](docs/UPSTREAM.md).

### Community Acknowledgements & Feature Inspiration

Thank you to the **Morphe Admins & Maintainers** and the open-source Android community authors below for ecosystem guidance and high-level feature inspiration. See [contributing](.github/CONTRIBUTING.md).

<details>
<summary>Community projects · Các dự án cộng đồng</summary>

- [**@SysAdminDoc**](https://github.com/SysAdminDoc/HushMessenger) · [**HushFacebook**](https://github.com/SysAdminDoc/HushFacebook) · [**HushGram**](https://github.com/SysAdminDoc/HushGram)
- [**@anhtuan1402**](https://github.com/anhtuan1402/aqua-patches) · [**@RookieEnough**](https://github.com/RookieEnough/De-Vanced) · [**@Just-a-lurker**](https://github.com/Just-a-lurker/messenger-morphe-patches) · [**@rushiforai**](https://github.com/rushiforai/morphe-patches)
- [**@Prophet1218**](https://github.com/Prophet1218/Facebook-patches) · [**@mnhqngl**](https://github.com/mnhqngl/quang-patches) · [**@andrewliang25**](https://github.com/andrewliang25/morphe-patches) · [**@meridianfresco**](https://github.com/meridianfresco/morphe-meta-patches)
- [**@crimera**](https://github.com/crimera/piko) · [**@aic0d3r**](https://github.com/aic0d3r/oxbow) · [**@Sayan201**](https://github.com/Sayan201/jellyfinsta-morphe) · [**@brosssh**](https://github.com/brosssh/morphe-patches)
- [**@southstar21dev**](https://github.com/southstar21dev/southstar21-patches) · [**@ineednotitle**](https://github.com/ineednotitle/Proteus-Patches) · [**@xboyrex**](https://github.com/xboyrex/rex-ig-lite) · [**@hemk651**](https://github.com/hemk651/meta-patches)
- [**@iAmGodKiller**](https://github.com/iAmGodKiller/M3-Redesign) · [**@FoxxoOwO**](https://github.com/FoxxoOwO/foxxo-patches) · [**@WaggBR**](https://github.com/WaggBR/Wagg13Patch_Morphe) · [**@SoCuul**](https://github.com/SoCuul/SCInsta)
- [**@bearinmindcat**](https://github.com/bearinmindcat/morphe-patches) · [**@fangkampanat**](https://github.com/fangkampanat/google-maps-automotive-patches) · [**@ShindouAris**](https://github.com/ShindouAris/morphe-patches) · [**@v1rtu0s**](https://github.com/v1rtu0s/morphe-googlemaps-blitzer)
- [**@svenit**](https://github.com/svenit/duoauto-patches) · [**@kennyric**](https://github.com/kennyric/byd-maps-patches) · [**@thititongumpun**](https://github.com/thititongumpun/c5-patches) · [**@Dan1elTheMan1el**](https://github.com/Dan1elTheMan1el/Morphe-Patches)
- [**@shuili1013**](https://github.com/shuili1013/Maps-AA-AnyMode-Morphe) · [**@Johnnycyan**](https://github.com/Johnnycyan/waze-morphe-patches) · [**@selim-durmus**](https://github.com/selim-durmus/ungoogled-maps-local-enhancements) · [**@darkfakinaway69**](https://github.com/darkfakinaway69/byd-app-morphe-patches)
- [**@bartlomiejfornalczyk**](https://github.com/bartlomiejfornalczyk/morphe-patches) · [**@richomeless**](https://github.com/richomeless/x-swipe-patch) · [**@rhubarbshoelaces**](https://github.com/rhubarbshoelaces/morphe-patches) · [**@hyperstown**](https://github.com/hyperstown/maps-patches)
- [**@Akash-Sriram**](https://github.com/Akash-Sriram/morphe-google-photos) · [**@lokesh-sparrow**](https://github.com/lokesh-sparrow/loki-patches) · [**@kasimeka**](https://github.com/kasimeka/morphe-patches) · [**@mjyoke1111**](https://github.com/mjyoke1111/gphotos-ultimate)
- [**@hmy0901**](https://github.com/hmy0901/GPhotos-MediaScanner) · [**@Nezumi-2711**](https://github.com/Nezumi-2711/morphe-patches) · [**@MrZen287**](https://github.com/MrZen287/zensetting-patches) · [**@zeldrisho**](https://github.com/zeldrisho/morphe-patches)
- [**@ElectroHeavenVN**](https://github.com/ElectroHeavenVN/morphe-patches) · [**@rustybrozen**](https://github.com/rustybrozen/anhpan-patches) · [**@segfawlt**](https://github.com/segfawlt/morphe-patches-zalo) · [**@amarinne**](https://github.com/amarinne/zalo-patch)
- [**@longkrichamp-sketch**](https://github.com/longkrichamp-sketch/ZaloX) · [**@ncdai**](https://github.com/ncdai/zadark)

</details>
