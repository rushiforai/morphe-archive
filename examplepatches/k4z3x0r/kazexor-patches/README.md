<a id="kazexor-patches"></a>

<div align="center">

![KazeXor Patches](.github/brand/banner.png)

**Zalo · Locket Widget · Google Photos · Netflix**

[![Add to Morphe](https://img.shields.io/badge/ADD_TO_MORPHE-FFB000?style=for-the-badge&logo=android&logoColor=111111)](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches)
[![GPL-3.0-or-later](https://img.shields.io/badge/License-GPL--3.0--or--later-1F6FEB?style=for-the-badge)](LICENSE)

[Tiếng Việt](#tieng-viet) · [English](#english) · [Tra cứu / Search](https://k4z3x0r.github.io/#android) · [Danh mục / Catalog](PATCHES.md) · [Nguồn Locket / Credits](#locket-credits) · [GitHub Releases](https://github.com/k4z3x0r/kazexor-patches/releases)

</div>

<a id="tieng-viet"></a>

## Tiếng Việt

KazeXor phát triển bản vá cho **4 ứng dụng Android** qua Morphe, không cần root. Trong **Aurora X0R**, bạn có thể tùy chỉnh kho tin nhắn thu hồi của Zalo, công cụ chỉnh ảnh của Locket Widget và cách xử lý dữ liệu EXIF của Google Photos.

**Netflix** có 50 bản vá. Bản cài song song từng tự thoát trên Android 15. [Xem kết quả kiểm tra](engineering/2026-12-22-baseline-verification.md) trước khi thử.

<a id="ung-dung-ho-tro"></a>

### Danh mục bản vá

<!-- PATCHES_START_VI -->
> **[Danh mục mã nguồn](patches-list.json)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**211 bản vá** trên **4 ứng dụng**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Danh mục đầy đủ](PATCHES.md)

| # | Ứng dụng | Bản vá | Phiên bản mục tiêu | Trạng thái | Tên gói |
|---:|---|---:|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 35 | `8.4.0.1038368332` | `Mục tiêu` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 2 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 47 | `2.6.2` | `Mục tiêu` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 3 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 50 | `9.96.1 build 16 74920` | `Mục tiêu` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 4 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 79 | `26.12.01` | `Mục tiêu` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END_VI -->

<a id="huong-dan-cai-dat"></a>

### Cài đặt

1. [Thêm KazeXor vào Morphe Manager](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches).
2. Chọn APK gốc khớp tên gói và phiên bản mà **bản phát hành bạn đang dùng** hỗ trợ. Danh mục có thể khác giữa các bản phát hành.
3. Chọn **Recommended**, nhấn **Patch** rồi cài APK đã vá. Mở **Aurora X0R** trong phần cài đặt của ứng dụng để bật các tính năng bạn cần.

**Lưu ý khi cài** · Google Photos 8.4 yêu cầu Android 12L (API 32) trở lên. Với [Locket 2.6.2](engineering/2026-12-20-locket-262-integration.md), bản `.x0r` chỉ dùng để thử giao diện. Bản giữ tên gói gốc đã hiện màn hình đăng nhập. APK ký bằng khóa khác không thể cài đè bản Play Store.

[Kiểm tra tệp tải về](docs/PATCHES.md) · [Báo lỗi](https://github.com/k4z3x0r/kazexor-patches/issues/new/choose)

---

<a id="english"></a>

## English

KazeXor develops Morphe patches for **four Android apps** without requiring root. Use **Aurora X0R** to configure Zalo’s recalled-message archive, Locket Widget’s photo editor and Google Photos’ EXIF tools.

**Netflix** includes 50 patches. The side-by-side build previously exited on Android 15. See the [device report](engineering/2026-12-22-baseline-verification.md) before testing.

<a id="supported-applications"></a>

### Patch catalog

![211 patches · 4 apps](https://img.shields.io/badge/211_patches-4_apps-10B981?style=for-the-badge)

<!-- PATCHES_START -->
> **[Source catalog](patches-list.json)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**211 patches** across **4 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full catalog](PATCHES.md)

| # | App | Patches | Target Version | Status | Package |
|---:|---|---:|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 35 | `8.4.0.1038368332` | `Target` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 2 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 47 | `2.6.2` | `Target` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 3 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 50 | `9.96.1 build 16 74920` | `Target` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 4 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 79 | `26.12.01` | `Target` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END -->

<a id="installation"></a>

### Installation

1. [Add KazeXor to Morphe Manager](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches).
2. Match your stock APK’s package name and version to **the release you’re using**. The catalog may differ between releases.
3. Select **Recommended**, tap **Patch** and install the patched APK. Open **Aurora X0R** in the app’s settings to enable the features you want.

**Installation notes** · Google Photos 8.4 requires Android 12L (API 32) or later. In [Locket 2.6.2 testing](engineering/2026-12-20-locket-262-integration.md), the original package name reached the sign-in form. The `.x0r` build is for UI testing only. An APK signed with a different key cannot update the Play Store installation.

[Verify downloads](docs/PATCHES.md) · [Support](.github/SUPPORT.md) · [Security](.github/SECURITY.md)

---

<a id="license"></a>

## Giấy phép / License

Copyright © 2026 [k4z3x0r](https://github.com/k4z3x0r/kazexor-patches) and respective upstream contributors. [GNU GPL-3.0-or-later](LICENSE) · [NOTICE](NOTICE) · [Third-party notices](THIRD_PARTY_NOTICES.md) · [Morphe terms](docs/MORPHE_NOTICES.md)

<a id="locket-credits"></a>

### Nguồn Locket / Locket credits

**Locket Widget** — [toidicakhia/morphe-app-patches](https://github.com/toidicakhia/morphe-app-patches) (Copyright (C) 2026 toidicakhia) and [RyuuseiAkira/locket-patches](https://github.com/RyuuseiAkira/locket-patches) (Copyright (C) 2026 RyuuseiAkira). KazeXor modified the implementation. The [current feature lookup](engineering/2026-12-20-locket-current-lineage.md) retains RyuuseiAkira’s GPLv3 code. [Earlier releases remain under review](docs/LOCKET_PROVENANCE.md).

<details>
<summary>Nguồn mã theo ứng dụng / Upstream credits by app</summary>

- **Zalo** — [Nezumi-2711/morphe-patches](https://github.com/Nezumi-2711/morphe-patches), [zeldrisho/morphe-patches](https://github.com/zeldrisho/morphe-patches), [QWEA0/Liquid-Glass-Android](https://github.com/QWEA0/Liquid-Glass-Android), [PATCoder97/morphe-zalo-tp75](https://github.com/PATCoder97/morphe-zalo-tp75), [segfawlt/morphe-patches-zalo](https://github.com/segfawlt/morphe-patches-zalo), [MrZen287/zensetting-patches](https://github.com/MrZen287/zensetting-patches), [rustybrozen/anhpan-patches](https://github.com/rustybrozen/anhpan-patches), [mnhqngl/quang-patches](https://github.com/mnhqngl/quang-patches), [ElectroHeavenVN/morphe-patches](https://github.com/ElectroHeavenVN/morphe-patches)
- **Google Photos** — [Akash-Sriram/morphe-google-photos](https://github.com/Akash-Sriram/morphe-google-photos), [bearinmindcat/morphe-patches](https://github.com/bearinmindcat/morphe-patches), [lokesh-sparrow/loki-patches](https://github.com/lokesh-sparrow/loki-patches), [rushiforai/morphe-patches](https://github.com/rushiforai/morphe-patches), [RookieEnough/De-Vanced](https://github.com/RookieEnough/De-Vanced), [hmy0901/GPhotos-MediaScanner](https://github.com/hmy0901/GPhotos-MediaScanner), [MorpheApp/MicroG-RE](https://github.com/MorpheApp/MicroG-RE). The launcher changes also credit [Nezumi](https://github.com/Nezumi-2711/morphe-patches).
- **Netflix** — [semicoloncolonel/mobile-morphe-patches](https://github.com/semicoloncolonel/mobile-morphe-patches), [ajstrick81/morphe-androidtv-patches](https://github.com/ajstrick81/morphe-androidtv-patches)

[Upstream projects](docs/UPSTREAM.md) · [Provenance audit](docs/PROVENANCE_AUDIT.md) · [Release history and checksums](engineering/release-source-inventory.tsv)

</details>
