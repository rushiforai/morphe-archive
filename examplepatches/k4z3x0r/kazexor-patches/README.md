<a id="kazexor-patches"></a>

<div align="center">

![KazeXor Patches](.github/brand/banner.png)

**Bản vá Android qua Morphe, không cần root**<br>
**Morphe patches for Android, no root required**

[![Add to Morphe](https://img.shields.io/badge/ADD_TO_MORPHE-FFB000?style=for-the-badge&logo=android&logoColor=111111)](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches)
[![GPL-3.0-or-later](https://img.shields.io/badge/License-GPL--3.0--or--later-1F6FEB?style=for-the-badge)](LICENSE)

[Tiếng Việt](#tieng-viet) · [English](#english) · [Tra cứu / Search](https://k4z3x0r.github.io/#android) · [Danh mục / Catalog](PATCHES.md) · [KazeXor tự phát triển](#kazexor-work) · [Ghi công](#credits) · [GitHub Releases](https://github.com/k4z3x0r/kazexor-patches/releases)

</div>

<a id="tieng-viet"></a>

## Tiếng Việt

KazeXor bổ sung các tính năng như kho tin nhắn đã thu hồi cho Zalo, chỉnh ảnh cho Locket Widget, xóa thông tin vị trí khi chia sẻ ảnh từ Google Photos và tùy chỉnh phụ đề cho Netflix. Nếu chọn bản vá có công tắc trong Morphe, bạn có thể bật hoặc tắt tính năng trong **Aurora X0R** của ứng dụng.

<a id="huong-dan-cai-dat"></a>

### Cài bằng Morphe Manager

1. [Thêm nguồn KazeXor vào Morphe Manager](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches).
2. Chọn **APK gốc** khớp tên gói và phiên bản hỗ trợ của bản phát hành `.mpp` bạn đang dùng. [Xem bảng ứng dụng](#ung-dung-ho-tro) để đối chiếu.
3. Chọn **Recommended** → **Patch** rồi cài APK đã vá. Mở **Cài đặt → Aurora X0R** trong ứng dụng nếu bản vá bạn chọn có thêm mục này.

**Trước khi cài**

- **Google Photos 8.4** yêu cầu Android 12L (API 32) trở lên.
- **Locket Widget 2.6.2** dùng gói gốc đã mở được màn hình đăng nhập trong lần thử. Bản `.x0r` dành cho thử giao diện. [Kết quả thử Locket](engineering/2026-12-20-locket-262-integration.md)
- **Netflix** từng tự thoát khi dùng bản cài song song trên Android 15. [Kết quả thử Netflix](engineering/2026-12-22-baseline-verification.md)
- APK đã vá ký bằng khóa khác sẽ bị Android từ chối khi cài đè bản Play Store.

<a id="ung-dung-ho-tro"></a>

### Ứng dụng và phiên bản APK

Bảng dưới đây mô tả nhánh đang xem. Nếu dùng bản phát hành cũ hơn, hãy mở danh mục tại thẻ Git tương ứng trong [GitHub Releases](https://github.com/k4z3x0r/kazexor-patches/releases).

<!-- PATCHES_START_VI -->
> **[Danh mục mã nguồn](patches-list.json)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**292 bản vá** trên **6 ứng dụng**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Danh mục đầy đủ](PATCHES.md)

| # | Ứng dụng | Bản vá | Phiên bản mục tiêu | Trạng thái | Tên gói |
|---:|---|---:|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.lemon.lvoverseas" width="24" height="24" align="absmiddle" alt=""> [**CapCut**](PATCHES.md#capcut-comlemonlvoverseas) | 2 | `20.8.0` | `Mục tiêu` | [`com.lemon.lvoverseas`](https://play.google.com/store/apps/details?id=com.lemon.lvoverseas) |
| 2 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 35 | `8.4.0.1038368332` | `Mục tiêu` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 3 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 60 | `2.6.2` | `Mục tiêu` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 4 | <img src="https://publicmetadata.co.uk/com.facebook.orca" width="24" height="24" align="absmiddle" alt=""> [**Messenger**](PATCHES.md#messenger-comfacebookorca) | 60 | `591.1.0.72.94` | `Mục tiêu` | [`com.facebook.orca`](https://play.google.com/store/apps/details?id=com.facebook.orca) |
| 5 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 50 | `9.96.1 build 16 74920` | `Mục tiêu` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 6 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 85 | `26.12.01` | `Mục tiêu` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END_VI -->

[Kiểm tra tệp tải về](docs/PATCHES.md) · [Báo lỗi](https://github.com/k4z3x0r/kazexor-patches/issues/new/choose)

<a id="kazexor-work"></a>

### KazeXor tự phát triển và nghiên cứu

| Ứng dụng | Phần KazeXor tự triển khai | Hồ sơ đối chiếu |
|---|---|---|
| **Locket Widget** | Nấc zoom tùy chỉnh dựa trên đường xử lý camera của app gốc. | [Hồ sơ tích hợp Locket 2.6.2](engineering/locket-688-dev-integration.md) · [Mã nấc zoom](patches/src/main/kotlin/app/zaxor/patches/locket/camera/LocketZoomTapInjection.kt) |
| **Google Photos** | Bảng EXIF trong trình xem ảnh, hiển thị thông số camera và thông tin vị trí có trong ảnh. | [Mã bảng EXIF](extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosExifHudController.java) |
| **Netflix** | Studio phụ đề, hỗ trợ chọn tệp phụ đề ngoài và hiển thị hai phụ đề. | [Mã chọn phụ đề](extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixSubtitlePickerActivity.java) · [Mã xử lý phụ đề](extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixExternalSubtitles.java) |
| **Zalo** | Ghi chú theo liên hệ, đánh dấu và nhắc việc. | [Mã ghi chú liên hệ](extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ContactNotes.java) |
| **CapCut** | Công cụ hỗ trợ quan sát vạch phát và tiến độ xuất, cùng tùy chọn cài CapCut X0R song song. | [Nghiên cứu APK gốc CapCut 20.8.0](engineering/2026-12-24-capcut-208-baseline.md) · [Mã tùy chọn hỗ trợ hiển thị](extensions/capcut/src/main/java/app/zaxor/extension/capcut/CreatorSettings.java) |

**Nghiên cứu APK gốc.** Hồ sơ Locket ghi cách nối nấc zoom vào luồng camera có sẵn. Hồ sơ CapCut ghi phiên bản, SHA-256 của APK và các điểm đã đối chiếu cho thanh tiến độ, vạch phát và bản cài song song.

[Chi tiết từng bản vá, nguồn và dòng mã](docs/PATCH_CREDITS.md) · [Cách đối chiếu từng tệp](engineering/patch-credit-code-review.md) · [Hồ sơ KazeXor tự nghiên cứu](docs/PATCH_CREDITS.md#own-research)

<a id="credits"></a>

### Ghi công theo ứng dụng

<a id="locket-credits"></a>

| Ứng dụng | Nguồn và phần dùng lại | KazeXor sửa hoặc bổ sung |
|---|---|---|
| **Locket Widget** | [RyuuseiAkira](https://github.com/RyuuseiAkira/locket-patches) (Copyright (C) 2026 RyuuseiAkira) — bảng tra tính năng `BY_ID` và `fromId` đang dùng. [toidicakhia](https://github.com/toidicakhia/morphe-app-patches) (Copyright (C) 2026 toidicakhia) — header các bản cũ ghi nguồn ở mã màu giao diện và màu Gold, phông chữ, tra tên người dùng, nút zoom, caption ngày lễ, hiệu ứng reaction, đăng nhập email và sửa bundle Hermes. Bản giới hạn độ phân giải ảnh ghi toidicakhia là nguồn cảm hứng. Phạm vi theo từng bản cũ vẫn đang được đối chiếu. [Mã hiện hành](engineering/2026-12-20-locket-current-lineage.md) · [Lịch sử](docs/LOCKET_PROVENANCE.md) | Cập nhật danh mục, phân nhóm và bản dịch. Thêm nấc zoom tùy chỉnh, kiểu hiển thị và khung ảnh widget, ghép dải ảnh trên máy và xuất ảnh theo tháng vào thư mục người dùng chọn. [Tích hợp Locket 2.6.2](engineering/locket-688-dev-integration.md) · [Chuyển tính năng Studio](engineering/locket-688-legacy-ports.md) |
| **Google Photos** | [Akash-Sriram](https://github.com/Akash-Sriram/morphe-google-photos) — sửa truy vấn timeline. [bearinmindcat](https://github.com/bearinmindcat/morphe-patches) — lọc feed. [RookieEnough](https://github.com/RookieEnough/De-Vanced), [hmy0901](https://github.com/hmy0901/GPhotos-MediaScanner), [lokesh-sparrow](https://github.com/lokesh-sparrow/loki-patches) và [rushiforai](https://github.com/rushiforai/morphe-patches) — nhóm xử lý media/DCIM. [Nezumi-2711](https://github.com/Nezumi-2711/morphe-patches) — mẫu alias launcher. [MicroG-RE](https://github.com/MorpheApp/MicroG-RE) — tích hợp đăng nhập. | Dọn thư viện ảnh, bảng EXIF trong trình xem và cử chỉ xem ảnh. Phần launcher tìm tài nguyên động và xử lý khi thiếu biểu tượng. [Hồ sơ Photos](docs/UPSTREAM.md) · [Đối chiếu launcher](docs/PROVENANCE_AUDIT.md#launcher-code-held-after-tracing-earlier-imports) |
| **Netflix** | [semicoloncolonel](https://github.com/semicoloncolonel/mobile-morphe-patches) — bỏ qua intro, phát nền, điều khiển tự phát, PiP, giữ độ sáng, khóa xoay và danh mục ẩn. [ajstrick81](https://github.com/ajstrick81/morphe-androidtv-patches) — nguồn ghi công ở cấp ứng dụng. | Studio tùy chỉnh phụ đề và danh mục mã thể loại phim ngoại tuyến. [Hồ sơ Netflix](docs/UPSTREAM.md) |
| **Zalo** | [Nezumi-2711](https://github.com/Nezumi-2711/morphe-patches) — hook thu hồi, đã đọc/đã nhận/đang nhập, ghi âm cuộc gọi, thanh định dạng và âm báo. [Nezumi-2711](https://github.com/Nezumi-2711/morphe-patches) và [zeldrisho](https://github.com/zeldrisho/morphe-patches) — sao lưu Drive qua MicroG. [QWEA0](https://github.com/QWEA0/Liquid-Glass-Android) — lớp hiệu ứng kính. [MrZen287](https://github.com/MrZen287/zensetting-patches) — nhận dạng bong bóng chat và quy đổi âm lịch, với thuật toán lịch ghi công Hồ Ngọc Đức và Jean Meeus. | Kho tin thu hồi có tìm kiếm, gộp công tắc đã đọc/đã nhận/đang nhập, tùy chọn cuộc gọi theo liên hệ, chèn kết quả tính vào ô chat và nghe thử âm báo. Thêm tùy chỉnh viền/nền bong bóng, loại trừ avatar và lịch có nút chuyển tháng, cùng VietQR, chia hóa đơn và che vùng ảnh. [Đối chiếu các phần sửa](docs/PROVENANCE_AUDIT.md#zalo-source-and-modification-notes) |
| **CapCut** | Hồ sơ ghi hai bản vá là phần triển khai của KazeXor dựa trên đối chiếu APK gốc CapCut 20.8.0. | Làm rõ vạch phát và tiến độ xuất, cảnh báo thiếu dung lượng, giữ màn hình sáng khi xuất và thêm tùy chọn cài song song CapCut X0R. [Hồ sơ CapCut](engineering/2026-12-24-capcut-208-baseline.md) |

[Nguồn Zalo ghi công ở cấp ứng dụng](docs/UPSTREAM.md) · [Hồ sơ nguồn theo tệp](docs/provenance-registry.json)

[Báo sai hoặc thiếu ghi công](docs/PROVENANCE_AUDIT.md#attribution-corrections)

---

<a id="english"></a>

## English

[KazeXor development and research](#kazexor-work-en) · [Credits](#credits-en)

KazeXor adds features such as a recalled-message archive for Zalo, photo editing for Locket Widget, location metadata removal when sharing from Google Photos, and subtitle customization for Netflix. Patches with in-app switches can be toggled in **Aurora X0R** after you select them in Morphe.

<a id="installation"></a>

### Install with Morphe Manager

1. [Add the KazeXor source to Morphe Manager](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches).
2. Choose a **stock APK** whose package name and version are supported by your `.mpp` release. [Check the app table](#supported-applications) for your APK.
3. Select **Recommended** → **Patch** and install the patched APK. Open **Settings → Aurora X0R** inside the app if your selected patches add that menu.

**Before you install**

- **Google Photos 8.4** requires Android 12L (API 32) or later.
- **Locket Widget 2.6.2** reached the sign-in screen with its original package name in testing. The `.x0r` build is for UI testing. [Locket test results](engineering/2026-12-20-locket-262-integration.md)
- **Netflix** previously exited on Android 15 in side-by-side testing. [Netflix test results](engineering/2026-12-22-baseline-verification.md)
- Android rejects updates to the Play Store installation if your patched APK is signed with a different key.

<a id="supported-applications"></a>

### Apps and APK versions

The table reflects the current branch. For an older release, use the catalog at its Git tag in [GitHub Releases](https://github.com/k4z3x0r/kazexor-patches/releases).

<details>
<summary>Show supported apps and versions</summary>

![292 patches · 6 apps](https://img.shields.io/badge/292_patches-6_apps-10B981?style=for-the-badge)

<!-- PATCHES_START -->
> **[Source catalog](patches-list.json)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**292 patches** across **6 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full catalog](PATCHES.md)

| # | App | Patches | Target Version | Status | Package |
|---:|---|---:|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.lemon.lvoverseas" width="24" height="24" align="absmiddle" alt=""> [**CapCut**](PATCHES.md#capcut-comlemonlvoverseas) | 2 | `20.8.0` | `Target` | [`com.lemon.lvoverseas`](https://play.google.com/store/apps/details?id=com.lemon.lvoverseas) |
| 2 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 35 | `8.4.0.1038368332` | `Target` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 3 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 60 | `2.6.2` | `Target` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 4 | <img src="https://publicmetadata.co.uk/com.facebook.orca" width="24" height="24" align="absmiddle" alt=""> [**Messenger**](PATCHES.md#messenger-comfacebookorca) | 60 | `591.1.0.72.94` | `Target` | [`com.facebook.orca`](https://play.google.com/store/apps/details?id=com.facebook.orca) |
| 5 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 50 | `9.96.1 build 16 74920` | `Target` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 6 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 85 | `26.12.01` | `Target` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END -->

</details>

[Verify downloads](docs/PATCHES.md) · [Support](.github/SUPPORT.md) · [Security](.github/SECURITY.md)

---

<a id="kazexor-work-en"></a>

### KazeXor's own development and research

| App | KazeXor implementation | Evidence |
|---|---|---|
| **Locket Widget** | Configurable zoom stops built on the stock camera flow. | [Locket 2.6.2 integration notes](engineering/locket-688-dev-integration.md) · [Zoom implementation](patches/src/main/kotlin/app/zaxor/patches/locket/camera/LocketZoomTapInjection.kt) |
| **Google Photos** | In-viewer EXIF panel showing camera settings and embedded location information. | [EXIF panel implementation](extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosExifHudController.java) |
| **Netflix** | Subtitle studio with external subtitle selection and dual subtitles. | [Subtitle picker](extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixSubtitlePickerActivity.java) · [Subtitle handling](extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixExternalSubtitles.java) |
| **Zalo** | Per-contact notes, bookmarks and reminders. | [Contact notes implementation](extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ContactNotes.java) |
| **CapCut** | More visible playheads and export progress, plus a side-by-side CapCut X0R install option. | [Stock CapCut 20.8.0 research](engineering/2026-12-24-capcut-208-baseline.md) · [Accessibility settings implementation](extensions/capcut/src/main/java/app/zaxor/extension/capcut/CreatorSettings.java) |

**Stock APK research.** The Locket notes document how the zoom stops attach to the existing camera flow. The CapCut notes record the APK version, SHA-256 and the findings used to implement the playhead, export progress and side-by-side installation changes.

[Patch-by-patch credits with source lines](docs/PATCH_CREDITS.en.md) · [File comparison method](engineering/patch-credit-code-review.md#credited-file-comparison) · [KazeXor research records](docs/PATCH_CREDITS.en.md#own-research)

<a id="credits-en"></a>

### Credits by app

| App | Upstream work used | KazeXor changes and additions |
|---|---|---|
| **Locket Widget** | The current `BY_ID` and `fromId` feature lookup retains code from [RyuuseiAkira](https://github.com/RyuuseiAkira/locket-patches) (© 2026). Older file headers credit [toidicakhia](https://github.com/toidicakhia/morphe-app-patches) (© 2026) for work on accent and Gold colors, fonts, username lookup, the zoom button, holiday captions, reaction animations, email login and Hermes bundle rewriting. The photo resolution cap cites toidicakhia as inspiration. The scope of reuse in individual older releases is still under review. [Current code](engineering/2026-12-20-locket-current-lineage.md) · [Release history](docs/LOCKET_PROVENANCE.md) | Updated the feature list, grouping and translations. Added configurable zoom stops, widget styling and photo frames, local film-strip composition and monthly export to a user-selected folder. [Locket 2.6.2 integration](engineering/locket-688-dev-integration.md) · [Studio ports](engineering/locket-688-legacy-ports.md) |
| **Google Photos** | Timeline query rewriting from [Akash-Sriram](https://github.com/Akash-Sriram/morphe-google-photos), feed filtering from [bearinmindcat](https://github.com/bearinmindcat/morphe-patches), and media/DCIM work credited to [RookieEnough](https://github.com/RookieEnough/De-Vanced), [hmy0901](https://github.com/hmy0901/GPhotos-MediaScanner), [lokesh-sparrow](https://github.com/lokesh-sparrow/loki-patches) and [rushiforai](https://github.com/rushiforai/morphe-patches). Launcher alias pattern from [Nezumi-2711](https://github.com/Nezumi-2711/morphe-patches). Sign-in integration uses [MicroG-RE](https://github.com/MorpheApp/MicroG-RE). | Library cleanup tools, in-viewer EXIF display and viewer gestures. The launcher changes find resources dynamically and handle missing icons. [Photos provenance](docs/UPSTREAM.md) · [Launcher comparison](docs/PROVENANCE_AUDIT.md#launcher-code-held-after-tracing-earlier-imports) |
| **Netflix** | Intro skipping, background playback, autoplay controls, PiP, brightness, rotation lock and hidden categories from [semicoloncolonel](https://github.com/semicoloncolonel/mobile-morphe-patches). [ajstrick81](https://github.com/ajstrick81/morphe-androidtv-patches) is credited at app level. | Subtitle customization studio and an offline genre-code catalog. [Netflix provenance](docs/UPSTREAM.md) |
| **Zalo** | Recall, read/delivery receipts, typing, call recording, formatting toolbar and sound hooks from [Nezumi-2711](https://github.com/Nezumi-2711/morphe-patches). Drive backup via MicroG credits Nezumi-2711 and [zeldrisho](https://github.com/zeldrisho/morphe-patches). Glass rendering from [QWEA0](https://github.com/QWEA0/Liquid-Glass-Android). Chat bubble detection and lunar date conversion from [MrZen287](https://github.com/MrZen287/zensetting-patches), with the calendar algorithm credited to Hồ Ngọc Đức and Jean Meeus. | Searchable recall archive, a combined receipt and typing control, per-contact call options, inline calculator results and sound previews. Added bubble fill and rim settings, avatar exclusions, month navigation, VietQR, bill splitting and image redaction. [Source and change notes](docs/PROVENANCE_AUDIT.md#zalo-source-and-modification-notes) |
| **CapCut** | The source record credits KazeXor for both patches, based on analysis of the stock CapCut 20.8.0 APK. | More visible playheads and export progress, low-storage warnings, an option to keep the export screen awake, and a side-by-side CapCut X0R install. [CapCut baseline](engineering/2026-12-24-capcut-208-baseline.md) |

<details>
<summary>Các nguồn Zalo được ghi công ở cấp ứng dụng / Additional Zalo credits</summary>

[PatCoder97](https://github.com/PATCoder97/morphe-zalo-tp75) · [segfawlt](https://github.com/segfawlt/morphe-patches-zalo) · [rustybrozen](https://github.com/rustybrozen/anhpan-patches) · [mnhqngl](https://github.com/mnhqngl/quang-patches) · [ElectroHeavenVN](https://github.com/ElectroHeavenVN/morphe-patches)

</details>

[Thông báo bản quyền / NOTICE](NOTICE) · [Hồ sơ theo tệp / File-level registry](docs/provenance-registry.json) · [Báo cáo nguồn mã / Provenance audit](docs/PROVENANCE_AUDIT.md) · [Lịch sử bản phát hành / Release inventory](engineering/release-source-inventory.tsv)

[Report missing or incorrect attribution](docs/PROVENANCE_AUDIT.md#attribution-corrections)

---

<a id="license"></a>

## Giấy phép / License

Copyright © 2026 [k4z3x0r](https://github.com/k4z3x0r/kazexor-patches) and respective upstream contributors. [GNU GPL-3.0-or-later](LICENSE) · [NOTICE](NOTICE) · [Third-party notices](THIRD_PARTY_NOTICES.md) · [Morphe terms](docs/MORPHE_NOTICES.md)
