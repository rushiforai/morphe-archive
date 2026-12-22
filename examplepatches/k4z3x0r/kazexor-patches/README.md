<a id="kazexor-patches"></a>

<div align="center">

![KazeXor Patches](.github/brand/banner.png)

<details>
<summary>Aurora X0R</summary>

<picture>
  <source media="(prefers-color-scheme: dark)" srcset=".github/assets/kazexor-banner-dark.svg">
  <source media="(prefers-color-scheme: light)" srcset=".github/assets/kazexor-banner-light.svg">
  <img alt="KazeXor Patches — Non-Root Android Patch Suite" src=".github/assets/kazexor-banner-dark.svg" width="100%">
</picture>

</details>

<br/>

[![Add to Morphe](https://img.shields.io/badge/ADD_TO_MORPHE-FFB000?style=for-the-badge&logo=android&logoColor=111111)](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches)
[![GPL-3.0-or-later](https://img.shields.io/badge/License-GPL--3.0--or--later-1F6FEB?style=for-the-badge)](LICENSE)
![200 patches · 4 apps](https://img.shields.io/badge/200_patches-4_apps-10B981?style=for-the-badge)

**Non-root Android patch suite compatible with Morphe · Four supported applications · Transparent GPL-3.0 provenance**

[Tiếng Việt](#tieng-viet) · [English](#english) · [Patch Catalog](PATCHES.md) · [Research KB](research/INDEX.md) · [Discussions](https://github.com/k4z3x0r/kazexor-patches/discussions)

</div>

---

<a id="tieng-viet"></a>

## Tiếng Việt

[Tra cứu bản vá](https://k4z3x0r.github.io/#android) · [Lộ trình](ROADMAP.md) · [Tài liệu](https://k4z3x0r.github.io/#docs)

**KazeXor Patches** là bộ bản vá Android không cần root tương thích Morphe, kết hợp các tính năng phát triển riêng của KazeXor với các bản vá phái sinh GPL-3.0/MIT từ cộng đồng, đi kèm trung tâm cấu hình **Aurora X0R** tích hợp ngay trong cài đặt từng ứng dụng.

KazeXor phát triển trung tâm Aurora X0R, công cụ camera và chỉnh ảnh Locket 2.6.2, VietQR và chia hóa đơn trên Zalo, công cụ EXIF của Photos và `native/kxguard` của Netflix. Phần lọc dòng thời gian, nguồn ảnh và xử lý thư mục DCIM của Photos kế thừa [mã cộng đồng](docs/UPSTREAM.md). Chủ kho xác nhận đã được phép sử dụng với điều kiện ghi công.

### Tình trạng phát hành

Danh mục 200 bản vá đang được rà soát. Gói `1.160.0-dev.4` đã công bố chỉ có Locket và Zalo. Các dấu kiểm thử bên dưới thuộc những lần kiểm tra trước.

[Bảng tra tính năng Locket](engineering/2026-12-20-locket-current-lineage.md) kế thừa mã của RyuuseiAkira theo GPLv3. Tra cứu [mã nguồn và SHA-256 theo từng phiên bản](engineering/release-source-inventory.tsv). Các bản đã công bố vẫn giữ nguyên tệp tải về.

Đối chiếu tên gói và phiên bản APK trong [bảng tương thích](#ung-dung-ho-tro), sau đó [kiểm tra tệp tải về](docs/PATCHES.md). Chỉ những dòng ghi **Đã kiểm thử** mới xác nhận đã thử trên thiết bị thật.

- [Phiên bản APK dùng để đối chiếu](docs/compatibility/app-baseline.json)
- **Minh bạch trạng thái kiểm thử:** Cột **Trạng thái** tách biệt rõ **Phiên bản mục tiêu (`Mục tiêu · REA`)** đã xác minh APK gốc & chỉ mục tĩnh với **Phiên bản đã kiểm thử thiết bị thực (`Đã kiểm thử`)**.
- **Kho tri thức nghiên cứu lâu dài:** Tài liệu kiến trúc, lịch sử phiên bản và báo cáo tương thích được lưu trữ tích lũy tại [`research/INDEX.md`](research/INDEX.md).

<a id="huong-dan-cai-dat"></a>

### Cài đặt để kiểm thử

1. [Thêm nguồn vào Morphe Manager](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches) (hoặc **Sources → + → Remote** → `https://github.com/k4z3x0r/kazexor-patches`).
2. Chuẩn bị APK gốc khớp chính xác **tên gói** và **phiên bản mục tiêu** trong bảng dưới.
3. Chọn các bản vá **Recommended**, bấm **Patch** và cài đặt.

[Danh mục chi tiết](PATCHES.md) · [Xác minh gói tải về](docs/PATCHES.md) · [Báo lỗi](https://github.com/k4z3x0r/kazexor-patches/issues/new/choose)

<a id="ung-dung-ho-tro"></a>

### Danh sách ứng dụng

[Locket 2.6.2](engineering/2026-12-20-locket-262-integration.md) cần giữ tên gói gốc để hiện biểu mẫu đăng nhập trong thử nghiệm. Bản .x0r chỉ dành cho kiểm tra giao diện. APK ký khác khóa không thể cập nhật bản Play Store.

Bản rà soát Locket hiển thị 36 công tắc trong số 50 bản vá đã khai báo. [Bảng kiểm tra 115 bản vá](engineering/patch-runtime-review.tsv) ghi riêng thao tác trực tiếp, thay đổi khi đóng gói và công tắc đang ẩn. Xem [kết quả kiểm thử](engineering/2026-12-20-locket-profile.md) để biết phạm vi đã xác minh và các chức năng cần kiểm tra thêm, bao gồm đăng ảnh từ thư viện. Phòng ảnh lưu bản sao trên máy. Lưu hàng loạt cần tệp ZIP chứa ảnh hoặc video.

<!-- PATCHES_START_VI -->
> **[Danh mục mã nguồn](patches-list.json)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**200 bản vá** trên **4 ứng dụng**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Danh mục đầy đủ](PATCHES.md)

| # | Ứng dụng | Bản vá | Phiên bản mục tiêu | Trạng thái | Tên gói |
|---:|---|---:|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 35 | `8.4.0.1038368332` | `Đã kiểm thử` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 2 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 50 | `2.6.2` | `Mục tiêu · REA` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 3 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 50 | `9.96.1 build 16 74920` | `Mục tiêu · REA` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 4 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 65 | `26.12.02` | `Mục tiêu · REA` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END_VI -->

> **Ghi chú trạng thái:** `Mục tiêu · REA` = APK gốc đã xác minh SHA-256 & lập chỉ mục tĩnh REA; kiểm thử runtime trên thiết bị Android thực được ghi nhận riêng theo từng đợt phát hành tại [`research/apps/`](research/INDEX.md).

---

<a id="english"></a>

## English

**KazeXor Patches** is a non-root Android patch suite compatible with Morphe, combining original KazeXor engineering with GPL-3.0 and MIT community-derived patches, featuring the **Aurora X0R** in-app settings hub.

- [APK baselines and declared versions](docs/compatibility/app-baseline.json)
- **Honest Compatibility Status:** Target versions verified via stock APK + static REA (`Target · REA`) are explicitly distinguished from physical-device verified builds (`Verified`).
- **Cumulative Research Archive:** Cross-version architecture maps, historical version records, and compatibility audits live permanently in [`research/INDEX.md`](research/INDEX.md).

KazeXor contributes the Aurora hub, Locket 2.6.2 camera and studio, Zalo VietQR and bill splitting, Photos EXIF tools and Netflix `native/kxguard`. Photos timeline, feed and DCIM code builds on the projects credited below. The maintainer reports permission with attribution.

### Release status

This four-app catalog is under review. Published `1.160.0-dev.4` contains only Locket and Zalo. Device labels reflect earlier checks.

The [Locket feature lookup](engineering/2026-12-20-locket-current-lineage.md) retains code from RyuuseiAkira under GPLv3. The [release inventory](engineering/release-source-inventory.tsv) links each published package to its source revision and SHA-256. Existing downloads are unchanged.

Check the package and APK version in the [compatibility table](#supported-applications) and [verify your download](docs/PATCHES.md). Only rows marked **Verified** indicate physical-device testing.

<a id="installation"></a>

### Test installation

1. [Add source to Morphe Manager](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches) (or paste `https://github.com/k4z3x0r/kazexor-patches` in **Sources → + → Remote**).
2. Match your stock APK **package name** and **target version** to the table below.
3. Select **Recommended** patches, tap **Patch**, and install.

[Full Patch Catalog](PATCHES.md) · [Verify Downloads](docs/PATCHES.md) · [Support](.github/SUPPORT.md) · [Security](.github/SECURITY.md)

<a id="supported-applications"></a>

### Supported Applications

[Earlier Locket releases remain under review](docs/LOCKET_PROVENANCE.md). [Locket 2.6.2 tests](engineering/2026-12-20-locket-262-integration.md) reached the sign-in form with the original package name. The .x0r variant is for UI diagnostics only. An APK signed with another key cannot update the Play Store installation.

The Locket review build exposes 36 switches across 50 patch declarations. The [115-patch review](engineering/patch-runtime-review.tsv) separates live controls, standalone actions, packaging changes and hidden controls. A successful build does not establish that each switch works on a device. See the [device checks](engineering/2026-12-20-locket-profile.md) for known gaps, including posting from the gallery. Studio edits local copies. Bulk save requires a ZIP containing media files.

<!-- PATCHES_START -->
> **[Source catalog](patches-list.json)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**200 patches** across **4 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full catalog](PATCHES.md)

| # | App | Patches | Target Version | Status | Package |
|---:|---|---:|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 35 | `8.4.0.1038368332` | `Verified` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 2 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 50 | `2.6.2` | `Target · REA` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 3 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 50 | `9.96.1 build 16 74920` | `Target · REA` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 4 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 65 | `26.12.02` | `Target · REA` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END -->

> **Status legend:** `Target · REA` = stock APK SHA-256 & static REA baseline verified; physical non-root Android device verification is tracked independently per release in [`research/INDEX.md`](research/INDEX.md).

---

<a id="license"></a>

## License, Attribution & Acknowledgements

Copyright © 2026 [k4z3x0r](https://github.com/k4z3x0r/kazexor-patches) and respective upstream contributors. Licensed under [GNU GPL-3.0-or-later](LICENSE) (see [component notices](docs/MORPHE_NOTICES.md) and [NOTICE](NOTICE) for the applicable upstream terms). See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md), [docs/PROVENANCE_AUDIT.md](docs/PROVENANCE_AUDIT.md), [docs/LICENSE_COMPLIANCE.md](docs/LICENSE_COMPLIANCE.md), [docs/REMEDIATION_REPORT.md](docs/REMEDIATION_REPORT.md), and [docs/UPSTREAM.md](docs/UPSTREAM.md).

Google Photos — [Akash-Sriram/morphe-google-photos](https://github.com/Akash-Sriram/morphe-google-photos), [bearinmindcat/morphe-patches](https://github.com/bearinmindcat/morphe-patches), [lokesh-sparrow/loki-patches](https://github.com/lokesh-sparrow/loki-patches), [rushiforai/morphe-patches](https://github.com/rushiforai/morphe-patches), [RookieEnough/De-Vanced](https://github.com/RookieEnough/De-Vanced), [hmy0901/GPhotos-MediaScanner](https://github.com/hmy0901/GPhotos-MediaScanner), [MorpheApp/MicroG-RE](https://github.com/MorpheApp/MicroG-RE)

Netflix — [semicoloncolonel/mobile-morphe-patches](https://github.com/semicoloncolonel/mobile-morphe-patches), [ajstrick81/morphe-androidtv-patches](https://github.com/ajstrick81/morphe-androidtv-patches)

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

## Historical Locket attribution (2026-12-19)

Earlier KazeXor Locket releases drew on work from
https://github.com/toidicakhia/morphe-app-patches (Copyright (C) 2026 toidicakhia)
and https://github.com/RyuuseiAkira/locket-patches (Copyright (C) 2026 RyuuseiAkira).
KazeXor contributors modified the Locket implementation. This revision restores historical credits
and permits upstream names in source notices. Earlier downloads are unchanged. Prior claims of complete independence should
not be relied on. The scope of reuse in individual releases remains under review.
See the upstream notices, the GNU GPL in LICENSE and the historical record at
https://github.com/k4z3x0r/kazexor-patches/commit/262b1a14.
[Locket review and dated changes](docs/LOCKET_PROVENANCE.md).
