# KazeXor Patches

> **Ngôn ngữ / Language:** 🇻🇳 **Tiếng Việt** *(bên dưới)* · 🇬🇧 [**English**](#english)

Gói bản vá Android không cần root tương thích với [Morphe](https://morphe.software), tập trung chuyên sâu vào **5 ứng dụng Android** (**Google Maps**, **Zalo**, **Google Photos**, **Locket Widget** và **Netflix** — **`94` Gói Tinh Hoa (`Flagship Suites`)** xây dựng 100% kiến trúc clean-room KazeXor với **`modified_by = 0`**).

[Thêm vào Morphe](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches) · [Hướng dẫn bản vá](docs/PATCHES.md) · [Danh mục bản vá đầy đủ](PATCHES.md) · [Cài đặt](#huong-dan-cai-dat) · [Giấy phép](#giay-phep)

## Tổng Quan

**KazeXor Patches** là bộ bản vá Android không cần root chuyên sâu theo giấy phép GPL-3.0, xây dựng 100% clean-room trên nền tảng mở rộng nguyên bản của dự án (`shared-ui/` cùng các nhân chính sách khai báo riêng cho từng ứng dụng). Danh mục được tinh luyện xuống **`94` Gói Tinh Hoa** cho **5 ứng dụng chủ lực** (**Google Maps `23` · Zalo `20` · Google Photos `19` · Locket Widget `18` · Netflix `14`**), bên trong giữ nguyên hơn `375+` công tắc bật/tắt sống ngay trong app:

- **Nền tảng dùng chung Aurora X0R v5.0 Spatial Glass (`shared-ui/` & `patches/.../shared/`):** Giao diện kính không gian v5.0 (làm mờ nền API 31+, hiệu ứng lò xo 120Hz/144Hz, 14 chủ đề WCAG 2.2 AA & mã chia sẻ `X0R1`), **Thẻ giải thích kép `Khi BẬT / Khi TẮT`** trực tiếp trên từng công tắc, **ô chọn ngôn ngữ hợp nhất tự nhận diện Tiếng Việt / Quốc tế** (222 ngôn ngữ / 248 locale / 17 RTL), **3 Vũ Khí Pro dùng chung 4 app** (**Chế Độ An Toàn 1 Chạm `AuroraSafeMode`**, **Khám Bệnh Hook & CrashGuard `AuroraHookHealth`**, **Sao Lưu Hồ Sơ `.kxprof` kiểm lỗi CRC-32 `AuroraProfileBackup`**), Trung tâm Hỗ trợ & Xuất Log sạch PII tuyến tính `O(N)` (`AuroraRedactor`), `AuroraReflectCache`, `AuroraBackGuard`, `AArch64ElfScanner` và khiên thanh ghi D8 `ReturnVoidSafety` / `ReturnHookSafety`.
- **4 bộ bản vá tinh hoa kiến trúc KazeXor:** Mỗi ứng dụng chạy trên nhân chính sách clean-room riêng (**Zalo `20` gói:** 8 Xưởng Độc Quyền VN ngoại tuyến gồm VietQR 45+ Ngân hàng CRC-16, Chia Tiền Nhóm + VietQR, Bắt Lịch Họp 1 Chạm không cần quyền Lịch, Auto-Reply theo Lịch Im Lặng & tự né VIP, Dọn Rác Cache an toàn, Che mờ & Đóng dấu CCCD, Két sắt cục bộ AES-256 `.kxv` + PIN Chim Mồi, Lịch Im Lặng Giờ Nghỉ, cùng PrismGlass AGSL & ghi âm thuần Java; **Google Photos `19` gói / `26` Quick Studios:** `PhotosDeviceProfileEngine` không khóa `Auto 4K XL` cô lập codec phần cứng, xóa EXIF/GPS không suy hao, dọn ảnh trùng/mờ dHash, Scan PDF, Soi A/B 8×, Nén đúng KB, Khôi phục EXIF Takeout, Két `.kxv`, Motion/Ultra HDR Lab & 6 icon vector; **Locket `18` gói / `130` công tắc sống:** 22 studio sáng tạo gồm Camera Pro 3D LUT `.cube`, CineStill 800T, Dual-Cam PiP, 35mm Half-Frame, Burst Photobooth, Boomerang/Reels, Wrapped/Radar & HBC v96 một lượt; **Netflix `14` gói / `70` công tắc sống:** thư viện W^X clean-room 16 KB `libkxguard.so`, Hộp công cụ kính X0R trong player, cử chỉ MX an toàn Widevine-L1, lặp A-B, Cinema Audio DSP, Ear Guard, phụ đề WCAG, 263 thể loại ẩn & Proxy SOCKS5/HTTP).
- **Tương thích hệ sinh thái Morphe:** Biên dịch trên chuỗi công cụ [Morphe](https://morphe.software) và hỗ trợ [MicroG-RE](https://github.com/MorpheApp/MicroG-RE) không cần root.

Xem danh sách chi tiết từng bản vá tại [`PATCHES.md`](PATCHES.md) hoặc hướng dẫn phân nhóm tại [`docs/PATCHES.md`](docs/PATCHES.md).

## Điểm Khác Biệt Của KazeXor

1. **Nền Tảng Aurora X0R v5.0 Spatial Glass & 3 Vũ Khí Pro (`shared-ui/`):** Cả 4 ứng dụng dùng chung hệ thống giao diện tương lai v5.0 phát triển độc lập: bộ kết xuất AGSL `0.25x` (`AuroraGraphics.java`), làm mờ nền API 31+ (`Window Blur`), thẻ giải thích kép `Khi BẬT / Khi TẮT` ngay trên mỗi công tắc, thanh lệnh Pro 3 nút (**Safe Mode 1 chạm** · **Khám Bệnh Hook & CrashGuard** · **Sao Lưu Hồ Sơ `.kxprof` CRC-32 tự lọc sạch PIN/mật khẩu**), ô chọn ngôn ngữ hợp nhất tự nhận diện (**222 ngôn ngữ / 248 locale / 17 RTL**), và **Trung tâm Hỗ trợ** hướng dẫn xuất log sạch PII (`AuroraRedactor.java`) gửi GitHub.
2. **Kiến Trúc Gói Tinh Hoa (`Curated Flagship Suites`) Không Bloat:** Thay vì phình hàng trăm bản vá rời rạc khó chọn, toàn bộ 5 ứng dụng được hợp nhất khoa học thành **`94` Gói Tinh Hoa** (`modified_by = 0`, 100% clean-room) — trong Morphe chỉ cần 1 cú tích `Recommended`, còn bên trong app vẫn giữ nguyên 100% từng công tắc bật/tắt lẻ và tự ẩn hoàn toàn mục chưa cài (`Zero Dead Hub Controls`).
3. **Gia Cố Cấu Trúc Zero-R8 & An Toàn Bytecode:** `ReturnVoidSafety.kt` và `ReturnHookSafety.kt` chặn lỗi `VerifyError` do D8 ghi đè thanh ghi trước các hook `RETURN_VOID`; `AArch64ElfScanner.kt` chỉ quét đúng phân đoạn thực thi `PT_LOAD` (`PF_X`); `ExtensionBridgeVerificationTest` xác thực mọi lời gọi cầu nối DEX từ Kotlin sang `.mpe`; và `AnimalSniffer` kiểm soát nghiêm ngặt tương thích Android API 26 trên toàn bộ gói `.mpp`.
4. **Ranh Giới Không Root & An Toàn Nghiêm Ngặt:** Không sử dụng root (`su`, Magisk, KernelSU, LSPosed/Xposed), không xin quyền xâm lấn (`SYSTEM_ALERT_WINDOW`, `WRITE_SETTINGS`, `QUERY_ALL_PACKAGES`, `MANAGE_EXTERNAL_STORAGE`), và không vượt Widevine DRM hay Google Play Billing.

## Kiến Trúc & Tính Năng Cốt Lõi

| Ứng dụng | Tính năng nổi bật | Kiến trúc kỹ thuật KazeXor |
| :--- | :--- | :--- |
| **Cả 4 Ứng Dụng (`shared-ui`)** | Trung tâm **Aurora X0R v5.0 Spatial Glass**, 3 Vũ Khí Pro (**Safe Mode · Hook Health · `.kxprof`**), thẻ `Khi BẬT / Khi TẮT`, 222 ngôn ngữ (248 locale / 17 RTL), Theme Studio `X0R1`, `AuroraRedactor` | Giao diện liên ứng dụng độc lập, kết xuất AGSL `0.25x` + API 31+ Blur, `AuroraSafeMode`, `AuroraHookHealth`, `AuroraProfileBackup`, `AuroraReflectCache`, `AuroraBackGuard`, `AArch64ElfScanner` và khiên thanh ghi `ReturnVoidSafety` / `ReturnHookSafety`. |
| **Zalo (`20` gói)** | `20` gói tinh hoa (gọt từ `141`, mất `0` tính năng) + **8 Xưởng VN ngoại tuyến**: VietQR 45+ Ngân hàng CRC-16, Chia Tiền Nhóm + VietQR, Bắt Lịch Họp 1 Chạm (0 quyền), Auto-Reply gắn Lịch Im Lặng & né VIP, Dọn Rác Cache an toàn, Che mờ & Đóng dấu CCCD, Két AES-256 `.kxv` (PIN Chim Mồi), Lịch Im Lặng Giờ Nghỉ, cùng Chống lừa đảo Punycode, PrismGlass AGSL & ghi âm thuần Java | Kiến trúc clean-room trên `ZaloFlagshipSuites`, `ZaloPolicyKernel`, `ZaloAckPacketPolicy` & `ZaloCommandStudiosDeck` (5 tab): `ZaloVietQrStudio`, `ZaloBillSplitterStudio`, `ZaloCalendarMeetingExtractor`, `ZaloSmartCacheSweeper`, `ZaloPrivacyMosaicStudio`, `ZaloLocalKxvVault`, `ZaloWorkQuietSchedule`, `PrismOpticsRenderer`, `JavaAudioCaptureSession` (`#6`) & MicroG Drive/Maps (`#27`). |
| **Google Photos (`19` gói)** | `19` gói tinh hoa (`38` công tắc sống · **`26` Quick Studios**): `Auto 4K XL` cô lập codec phần cứng, cầu nối **MicroG-RE MDD** tải model AI (`Portrait Blur`, `Unblur`...) không còn lỗi `0 MB`, giới hạn video 10 GiB & lọc sao lưu thông minh, tự tẩy EXIF/GPS khi chia sẻ, dọn trùng SHA-256 + ảnh mờ dHash + Thùng rác API 30+, Che mờ CCCD, Scan Tài Liệu PDF, Soi A/B 8×, Nén đúng KB, Khôi phục EXIF Takeout, Soi lộ GPS Nhà, Két `.kxv`, Motion/Ultra HDR Lab, khóa xoay/đơn sắc, tự dừng khi rút tai nghe & 6 icon vector | Kiến trúc clean-room trên `PhotosPatchKernel`, `PhotosDeviceProfileEngine` & `PhotosMicroGMddBridge`: cô lập cờ thế hệ 2016–2099, giải khóa `FLAG_SYSTEM` & alternate-package MDD cho MicroG-RE non-root, `PhotosCleanShareProvider`, bộ phân tích từ vựng SQLite `PhotosTimelineSqlRewriter`, cầu nối Media3/ExoPlayer không reflection thô. |
| **Locket Widget (`18` gói)** | `18` gói tinh hoa (gọt từ `132`, giữ đủ `130` công tắc sống) + **22 studio sáng tạo**: Đăng ảnh từ Thư viện & đổi nút Flash 1 chạm, Camera Pro (15 bộ lọc GPU, 3D LUT `.cube`, Burst Photobooth, Dual-Cam PiP, 35mm Half-Frame, CineStill 800T), chuyển mã tải lên HEVC→AVC, Wrapped & Ghost Friends Radar ngoại tuyến, Story Card 9:16, Home Widget Pro & 35 biểu tượng | Kiến trúc clean-room trên `LocketFlagshipSuites`, `LocketPolicyKernel`, `LocketGalleryPhotoUploader` & `Wave9HermesRewriter`: bộ máy HBC v96 một lượt không phụ thuộc offset, `LocketMediaListenerService` hợp nhất, `LocketAccentColorEngine` chuẩn WCAG, `LocketUsernameLookup` đệm TTL & Aurora v5.0 Glass Sheets. |
| **Netflix (`14` gói)** | `14` gói tinh hoa (gọt từ `71`, giữ đủ `70` công tắc sống): Hộp công cụ kính X0R trong player, cử chỉ vuốt MX an toàn Widevine-L1, lặp A-B, 32 bookmark cảnh, khóa cảm ứng, nền phụ đề WCAG, Cinema Audio DSP & Ear Guard, 120Hz Duyệt / 60Hz Phát theo nhiệt, 263 thể loại ẩn, Proxy SOCKS5/HTTP & thư viện W^X `libkxguard.so` | Kiến trúc clean-room trên `NetflixFlagshipSuites`, `NetflixPolicyBinder`, thư viện AArch64 16 KB BTI/PAC `libkxguard.so` (`native/kxguard/`), `kazexor_genre_catalog.json`, `NetflixAutoSkipper` đệm reflection, `NetflixRotationLock` & Aurora v5.0 Fullscreen Glass Hub. |
| **Google Maps (`23` gói)** | `23` gói tinh hoa 100% clean-room (0 code copy, 0 code obfuscated, `modified_by = 0`, giáp Android 15–18 Beta): **5 Phòng Lab Độc Quyền KazeXor Apex** (Chiếu Gương Kính Lái OLED `Windshield HUD`, G-Force Friction Circle / Góc Nghiêng / Sprint `0–100` / Auto-SOS Va Chạm `>= 2.8g`, Tối Ưu Lộ Trình Đa Điểm `TSP 2-Opt` tới 25 điểm Offline, Báo Thức Địa Điểm `Geo-Fence` Offline & Radar Vệ Tinh `GNSS L5` + Chống Giả Mạo + Dẫn Đường Hầm `Dead-Reckoning`), cùng Kho Địa Điểm Cục Bộ + Phím Tắt Nhà/Cty + Tìm không dấu, Radar Camera & ALPR (`±45°`) + Chuông Waze, OLED Power-Saver `#000000`, Thanh Nhạc Nổi & System TTS, Per-App Proxy & Vùng Bản Đồ, Live GPS HUD + Độ Dốc, Tầm Chạy Xăng/EV, Tìm Xe, GPX, Khóa Vân Tay, GPS Ảo, Cầu Nối VIETMAP LIVE & Clone/MicroG/6 Vector Icons | Kiến trúc 100% clean-room trên `MapsPatchKernel`, `MapsX0RRuntime`, `MapsWindshieldHudProjector`, `MapsCornerAndGForceTelemetryEngine`, `MapsRouteStopOptimizerAndCorridorEngine`, `MapsGeoFenceAndDestinationWakeAlarmEngine`, `MapsGnssSatelliteAndTunnelDeadReckoningEngine`, `MapsLocalPlacesVault`, `MapsSpeedCameraRadar`, `MapsOledPowerSaverActivity`, `MapsFloatingMediaStrip`, `MapsRegionAndProxy` & `MapsAndroid18CompatGuard`. |

<a id="ung-dung-ho-tro"></a>

## Ứng Dụng Hỗ Trợ

Bảng dưới đây phản ánh **5 ứng dụng** hiện đang được phân phối trong `patches-list.json` và tự động đồng bộ mỗi khi phát hành. Xem mô tả chi tiết từng bản vá và tùy chọn tại [`PATCHES.md`](PATCHES.md) hoặc hướng dẫn phân nhóm tại [`docs/PATCHES.md`](docs/PATCHES.md).

<!-- PATCHES_START_VI -->
> **[v1.106.1](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.106.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**94 bản vá** trên **5 ứng dụng**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Xem chi tiết](PATCHES.md)

| # | Ứng dụng | Số bản vá | Phiên bản | Tên gói |
|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.google.android.apps.maps" width="24" height="24" align="absmiddle" alt=""> [**Google Maps**](PATCHES.md#google-maps-comgoogleandroidappsmaps) | 23 | `26.49.00.1032234246` | [`com.google.android.apps.maps`](https://play.google.com/store/apps/details?id=com.google.android.apps.maps) |
| 2 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 19 | `8.3.0.1035852144` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 3 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 18 | `1.247.3` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 4 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 14 | `9.95.0 build 3 74836` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 5 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 20 | `26.12.01` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END_VI -->

<a id="huong-dan-cai-dat"></a>

## Hướng Dẫn Cài Đặt

1. Mở **Morphe Manager → Sources → `+`** và thêm `https://github.com/k4z3x0r/kazexor-patches` (hoặc nhấn trực tiếp [Thêm vào Morphe](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches)).
2. Tải tệp APK gốc chưa chỉnh sửa khớp với phiên bản đã công bố tại mục [Ứng Dụng Hỗ Trợ](#ung-dung-ho-tro) (ví dụ từ Google Play hoặc APKMirror).
3. Chọn ứng dụng trong Morphe Manager, tích chọn các bản vá mong muốn, nhấn **Patch** và cài đặt tệp APK đầu ra (không cần root). Các tính năng tùy chọn có thể bật/tắt trực tiếp trong màn hình cài đặt **Aurora X0R** ngay trong ứng dụng.
4. *(Tùy chọn)* Xác thực nguồn gốc gói phát hành bằng GitHub CLI:
   ```bash
   gh attestation verify patches-<version>.mpp --repo k4z3x0r/kazexor-patches
   ```

## Kênh Phát Hành

- **`main` (Ổn định / Stable):** Các bản phát hành `.mpp` chính thức, được xuất bản từ các pull request `dev -> main` đã qua kiểm duyệt.
- **`dev` (Phát triển / Thử nghiệm):** Nhánh tích hợp đang hoạt động, nơi tiếp nhận trước mọi thay đổi mới, cập nhật tài liệu, bản sửa lỗi và các bản dựng thử nghiệm (`v*-dev.N`). Các commit chưa phát hành trên `dev` sẽ **chưa** có trong gói `.mpp` ổn định mới nhất cho đến khi pull request `dev -> main` được hợp nhất.

## Quy Trình Phát Triển

Mọi thay đổi phát triển đều nhắm vào nhánh **`dev`** (hoặc các nhánh ngắn hạn `feature/*`, `fix/*`, `docs/*` gộp vào `dev`). Cấm commit phát triển trực tiếp hoặc force push lên `main`. Khi đẩy thay đổi lên `dev`, hệ thống tự động mở hoặc cập nhật pull request `dev -> main` thông qua `.github/workflows/open_pull_request.yml`. Bản phát hành ổn định được nâng cấp bằng cách hợp nhất pull request đó vào `main`, ưu tiên sau giai đoạn kiểm chứng 24–48 giờ trên `dev` (chỉ rút ngắn cho các bản vá lỗi khẩn cấp có lý do rõ ràng).

## Kiểm Thử & Khả Năng Tương Thích

Mọi thay đổi đều được xác thực qua biên dịch Gradle, kiểm thử đơn vị JUnit/Robolectric (`./gradlew test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList`), `ExtensionBridgeVerificationTest`, kiểm tra Android API 26 bằng `AnimalSniffer`, cùng các cổng CI tự động về phân tích tĩnh/bảo mật/bản địa hóa/bytecode. Khi có sẵn APK gốc chính thức tại máy cục bộ, các bản vá còn được kiểm chứng thêm bằng Morphe CLI `--validate`, `dexdump -c`, `apksigner` và chạy thử trực tiếp trên ART Android 15 ARM64 thực tế (`scripts/art_verify_gate.py`).

**Giới hạn:** Không thể kiểm thử phần cứng mọi tổ hợp ứng dụng/phiên bản/Android-API trên từng commit; các bảng tương thích phản ánh phiên bản mục tiêu đã khai báo, và các cơ chế dự phòng thử nghiệm không khóa phiên bản có thể bị gián đoạn khi ứng dụng gốc thay đổi cách làm rối mã nguồn hoặc kiểm tra phía máy chủ. Các cơ chế kiểm tra toàn vẹn phía máy chủ (như kiểm tra SHA-1 của Google OAuth) được tôn trọng giữ nguyên thay vì vượt qua.

## Đóng Góp & Phản Hồi

- **Báo lỗi & đề xuất tính năng:** Sử dụng [Mẫu Issue của kho](https://github.com/k4z3x0r/kazexor-patches/issues/new/choose) hoặc xuất gói chẩn đoán đã ẩn danh thông tin cá nhân từ mục **Aurora X0R → Support Center** ngay trong ứng dụng.
- **Vấn đề bảo mật:** Báo cáo riêng tư qua [GitHub Security Advisories](https://github.com/k4z3x0r/kazexor-patches/security/advisories/new) (xem [`.github/SECURITY.md`](.github/SECURITY.md)).
- **Pull request:** Gửi vào nhánh `dev` và tuân thủ [`.github/CONTRIBUTING.md`](.github/CONTRIBUTING.md) cùng [`AGENTS.md`](AGENTS.md).

<a id="giay-phep"></a>

## Giấy Phép

Bản quyền © 2026 **k4z3x0r** ([`k4z3x0r/kazexor-patches`](https://github.com/k4z3x0r/kazexor-patches)). Phát hành theo giấy phép **GNU General Public License v3.0** ([`LICENSE`](LICENSE)) kèm các điều khoản ghi nhận nguồn và bảo hộ thương hiệu bổ sung theo **GPL-3.0 §7(b) & §7(c)** tại [`NOTICE`](NOTICE).

Nếu bạn sử dụng, fork, trích xuất mã nguồn hoặc phân phối lại bất kỳ phần nào của kho lưu trữ này, bạn **bắt buộc phải**:

1. **Ghi nhận nguồn rõ ràng:** Ghi công dễ thấy và gắn liên kết ngược về **`KazeXor Patches` (`https://github.com/k4z3x0r/kazexor-patches`)** trong `README`, `NOTICE`, trang phân phối/phát hành và mục Giới thiệu/Pháp lý trong ứng dụng (`GPL-3.0 §5(d), §7(b)`).
2. **Giữ nguyên mọi thông báo pháp lý & tiêu đề tệp:** Bảo toàn nguyên vẹn [`LICENSE`](LICENSE), [`NOTICE`](NOTICE), [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md) và toàn bộ tiêu đề `Copyright` / `SPDX` ở từng tệp mã nguồn (`GPL-3.0 §4, §7(b)`).
3. **Công khai chỉnh sửa & duy trì GPL-3.0:** Đánh dấu rõ các tệp đã chỉnh sửa (`GPL-3.0 §5(a)`) và công bố đầy đủ mã nguồn tương ứng theo **GNU GPL-3.0** (`GPL-3.0 §5(c), §6`).
4. **Tôn trọng thương hiệu dự án:** Không sử dụng `KazeXor`, `KazeXor Patches`, `Aurora X0R` hay `Morphe` làm tên hoặc thương hiệu cho các bản fork hay sản phẩm phái sinh (`GPL-3.0 §7(c)`).

Việc không tuân thủ các điều khoản trên sẽ tự động chấm dứt quyền sử dụng giấy phép theo **GPL-3.0 §8**.

Thông báo bản quyền, giấy phép thành phần bên thứ ba, nguồn tham khảo cộng đồng và hồ sơ nguồn gốc mã nguồn được lưu trữ minh bạch tại [`docs/UPSTREAM.md`](docs/UPSTREAM.md), [`docs/PROVENANCE.md`](docs/PROVENANCE.md), [`NOTICE`](NOTICE) và [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).

---

<a id="english"></a>

# KazeXor Patches (English)

> **Language / Ngôn ngữ:** 🇻🇳 [**Tiếng Việt**](#kazexor-patches) · 🇬🇧 **English**

Non-root Android patch bundle compatible with [Morphe](https://morphe.software), focused on **5 Android applications** (**Google Maps**, **Zalo**, **Google Photos**, **Locket Widget**, and **Netflix** — **`94` Curated Flagship Suites** built on KazeXor's 100% clean-room architecture with **`modified_by = 0`**).

[Add to Morphe](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches) · [Patch Guide](docs/PATCHES.md) · [Full Patch Catalog](PATCHES.md) · [Installation](#installation) · [License](#license)

## Overview

**KazeXor Patches** is a focused GPL-3.0 non-root Android patch suite built 100% clean-room on our shared extension platform (`shared-ui/` and dedicated per-app declarative policy kernels). The bundle distills **5 flagship applications** into **`94` Curated Flagship Suites** (**Google Maps `23` · Zalo `20` · Google Photos `19` · Locket Widget `18` · Netflix `14`**), preserving 375+ granular live in-app toggles:

- **Shared Aurora X0R v5.0 Spatial Glass Platform (`shared-ui/` & `patches/.../shared/`):** Spatial Glass v5.0 control hub (API 31+ backdrop blur, 120Hz/144Hz kinetic springs, 14 WCAG 2.2 AA themes & `X0R1` share codes), inline **Dual `When ON / When OFF` behavior cards** on every toggle, a **unified auto-detecting Language selector** (222 languages / 248 locales / 17 RTL), **3 Universal Pro Weapons across all 4 apps** (**1-Tap Safe Mode `AuroraSafeMode`**, **Live Hook Health & CrashGuard `AuroraHookHealth`**, **Portable `.kxprof` CRC-32 Profile Backup `AuroraProfileBackup`**), linear `O(N)` PII-redacting Smart Support Center (`AuroraRedactor`), `AuroraReflectCache`, `AuroraBackGuard`, `AArch64ElfScanner`, and D8 `RETURN_VOID` guards (`ReturnVoidSafety` / `ReturnHookSafety`).
- **4 Deep Clean-Room Flagship Suites:** Each app runs on its own declarative kernel (**Zalo `20` suites:** 8 exclusive offline VN studios — 45+ VN Bank VietQR CRC-16, Group Bill Splitter + VietQR, Zero-Perm Calendar Meeting Extractor, Schedule-Linked VIP-Skip Auto-Reply, Safe Cache Sweeper, Privacy Mosaic & CCCD Stamp, Local AES-256-GCM `.kxv` Vault + Decoy PIN, Work Quiet Schedule & VIP — plus PrismGlass AGSL & pure-Java call capture; **Google Photos `19` suites / `26` Quick Studios:** wait-free `Auto 4K XL` with hardware codec isolation, lossless EXIF/GPS clean share, SHA-256 + dHash/blur hygiene, Document PDF Scanner, 8× A/B Loupe, Target-KB Compressor, Takeout EXIF Restorer, GPS Home-Leak Auditor, `.kxv` Vault, Motion/Ultra HDR Lab & 6 vector icons; **Locket `18` suites / `130` live controls:** 22 creative studios including Camera Pro 3D LUT `.cube`, CineStill 800T, Dual-Cam PiP, 35mm Half-Frame, Burst Photobooth, Boomerang/Reels, Wrapped/Friend Radar & single-pass HBC v96 engine; **Netflix `14` suites / `70` live controls:** clean-room W^X 16 KB `libkxguard.so`, Spatial Glass in-player X0R Toolbox, Widevine-L1-safe MX swipe gestures, A-B loop, Cinema Audio DSP, Ear Guard, WCAG subtitles, 263 hidden genres & Per-App SOCKS5/HTTP proxy).
- **Morphe Ecosystem Compatibility:** Built with the [Morphe](https://morphe.software) toolchain with non-root [MicroG-RE](https://github.com/MorpheApp/MicroG-RE) integration.

Browse complete per-patch entries in [`PATCHES.md`](PATCHES.md) or the categorized application guide in [`docs/PATCHES.md`](docs/PATCHES.md).

## What Makes KazeXor Different

1. **Unified Aurora X0R v5.0 Spatial Glass & 3 Pro Weapons (`shared-ui/`):** All 4 apps share our independently built v5.0 UI engine: `0.25x` AGSL `RuntimeShader` (`AuroraGraphics.java`), API 31+ backdrop blur, inline Dual `When ON / When OFF` cards on every toggle, a universal 3-pill Pro Command Strip (**1-Tap Safe Mode** · **Live Hook Health & CrashGuard** · **Portable `.kxprof` CRC-32 Backup** with strict secret/PIN stripping), unified auto-detecting **222-language (248-locale / 17-RTL)** Patch Settings, and the **Smart Support Center** with linear `O(N)` PII/token scrubbing (`AuroraRedactor.java`).
2. **Curated Flagship Suites Without Bloat:** Instead of hundreds of fragmented micro-patches, all 5 apps are composed into **`94` Curated Flagship Suites** (`modified_by = 0`, 100% clean-room) — 1-tap `Recommended` selection in Morphe with 100% granular live toggling inside the app and strict `Zero Dead Hub Controls`.
3. **Zero-R8 Structural Hardening & Bytecode Safety:** `ReturnVoidSafety.kt` and `ReturnHookSafety.kt` prevent D8 register-clobber `VerifyError`s before `RETURN_VOID` hooks; `AArch64ElfScanner.kt` restricts native scanning strictly to `PT_LOAD` (`PF_X`) executable segments; `ExtensionBridgeVerificationTest` validates every Kotlin-to-`.mpe` DEX bridge call; and `AnimalSniffer` enforces Android API 26 compatibility across the compiled `.mpp` bundle.
4. **Strict Non-Root & Safety Boundaries:** No root (`su`, Magisk, KernelSU, LSPosed/Xposed), no invasive permissions (`SYSTEM_ALERT_WINDOW`, `WRITE_SETTINGS`, `QUERY_ALL_PACKAGES`, `MANAGE_EXTERNAL_STORAGE`), and no Widevine DRM or Play Billing bypasses.

## Architecture & Core Capabilities

| Application | Flagship Capabilities | KazeXor Engineering |
| :--- | :--- | :--- |
| **All 4 Apps (`shared-ui`)** | **Aurora X0R v5.0 Spatial Glass Hub**, 3 Pro Weapons (**Safe Mode · Hook Health · `.kxprof`**), Dual `When ON / When OFF` cards, 222 languages (248 locales / 17 RTL), `X0R1` Theme Studio, `AuroraRedactor` | Independently built cross-app UI, `0.25x` AGSL + API 31+ Blur, `AuroraSafeMode`, `AuroraHookHealth`, `AuroraProfileBackup`, `AuroraReflectCache`, `AuroraBackGuard`, `AArch64ElfScanner`, and `ReturnVoidSafety` / `ReturnHookSafety`. |
| **Zalo (`20` suites)** | `20` flagship suites (consolidated from `141`, zero feature loss) + **8 Exclusive Offline VN Studios**: VietQR (45+ VN Banks CRC-16), Group Bill Splitter + VietQR, Zero-Perm Calendar Meeting Extractor, Schedule-Linked VIP-Skip Auto-Reply, Safe Cache Sweeper, Privacy Mosaic & CCCD Stamp, Local AES-256-GCM `.kxv` Vault (Decoy PIN), Work Quiet Schedule & VIP, plus Punycode Anti-Phishing, PrismGlass AGSL & pure-Java call capture | Clean-room architecture on `ZaloFlagshipSuites`, `ZaloPolicyKernel`, `ZaloAckPacketPolicy` & 5-tab `ZaloCommandStudiosDeck`: `ZaloVietQrStudio`, `ZaloBillSplitterStudio`, `ZaloCalendarMeetingExtractor`, `ZaloSmartCacheSweeper`, `ZaloPrivacyMosaicStudio`, `ZaloLocalKxvVault`, `ZaloWorkQuietSchedule`, `PrismOpticsRenderer`, `JavaAudioCaptureSession` (`#6`) & MicroG Drive/Maps (`#27`). |
| **Google Photos (`19` suites)** | `19` flagship suites (`38` live controls · **`26` Quick Studios**): wait-free `Auto 4K XL` isolated from hardware codecs, clean-room **MicroG-RE MDD Bridge** fixing `0 MB` on-demand AI models (`Portrait Blur`, `Unblur`), 10 GiB 4K cap & smart backup filter, auto-scrub EXIF/GPS clean share, 3-zone SHA-256 + dHash/blur cleaner + API 30+ System Trash, CCCD Privacy Mosaic, PDF Doc Scanner, 8× A/B Loupe, Target-KB Compressor, Takeout EXIF Restorer, GPS Home-Leak Auditor, `.kxv` Vault, Motion/Ultra HDR Lab, orientation lock/grayscale, headphone disconnect auto-pause & 6 Adaptive Vector Icons | Clean-room architecture on `PhotosPatchKernel`, `PhotosDeviceProfileEngine` & `PhotosMicroGMddBridge`: 2016–2099 generation-flag isolation, structural `FLAG_SYSTEM` & alternate-package MDD bridge for non-root MicroG-RE, `PhotosCleanShareProvider`, finite-state SQLite lexical tokenizer `PhotosTimelineSqlRewriter`, structural Media3/ExoPlayer bridge. |
| **Locket Widget (`18` suites)** | `18` flagship suites (consolidated from `132`, `130` live controls) + **22 creative studios**: Gallery Photo Upload & 1-tap Flash-button swap, Camera Pro (15 GPU filters, 3D LUT `.cube`, Burst Photobooth, Dual-Cam PiP, 35mm Half-Frame, CineStill 800T), HEVC→AVC upload transcoding, offline Wrapped & Ghost Friends Radar, 9:16 Story Card Studio, Home Widget Pro & 35 icons | Clean-room architecture on `LocketFlagshipSuites`, `LocketPolicyKernel`, `LocketGalleryPhotoUploader` & `Wave9HermesRewriter`: single-pass offset-free HBC v96 engine, unified `LocketMediaListenerService`, WCAG-contrast `LocketAccentColorEngine`, TTL-cached `LocketUsernameLookup` & Aurora v5.0 Glass Sheets. |
| **Netflix (`14` suites)** | `14` flagship suites (consolidated from `71`, `70` live controls): Spatial Glass in-player X0R Toolbox, Widevine-L1-safe MX swipe gestures, A-B loop, 32 scene bookmarks, Child Touch Lock, WCAG custom subtitle backdrop, Cinema Audio DSP & Ear Guard, 120Hz Browse / 60Hz Playback thermal governor, 263 hidden genres, Per-App SOCKS5/HTTP proxy & clean-room W^X `libkxguard.so` | Clean-room architecture on `NetflixFlagshipSuites`, `NetflixPolicyBinder`, clean-room 16 KB BTI/PAC AArch64 `libkxguard.so` (`native/kxguard/`), `kazexor_genre_catalog.json`, cached-reflection `NetflixAutoSkipper`, `NetflixRotationLock` & Aurora v5.0 Fullscreen Glass Hub. |
| **Google Maps (`23` suites)** | `23` clean-room flagship suites (zero copied code, zero hardcoded obfuscation, `modified_by = 0`, Android 15–18 Beta ready): **5 Exclusive KazeXor Apex Original Labs** (Horizontally Mirrored OLED `Windshield HUD`, Hardware G-Force Friction Circle / Lean-Angle / `0–100` Sprint / `>= 2.8g` Impact Auto-SOS, Offline `TSP 2-Opt` 25-Stop Route Optimizer, Offline `Geo-Fence` Arrival Wake Alarm & Multi-Constellation `GNSS L5` Polar Skyplot + Anti-Spoof + Tunnel `Dead-Reckoning`), plus On-Device Saved Places Vault + Diacritic Search + Local Timeline, Offline OSM/ALPR Speed Camera Radar (`±45°`) + Waze-Style Chime, Minimal `#000000` OLED Driving Power-Saver, Media Strip & System TTS, Per-App HTTP/SOCKS5 Proxy & Region Override, Live GPS HUD + Slope, Fuel/EV Range, Parked-Car Radar, GPX, Biometric Lock, Virtual GPS, Non-Root VIETMAP LIVE & Clone/MicroG/6 Original Vector Icons | Clean-room architecture on `MapsPatchKernel`, `MapsX0RRuntime`, `MapsWindshieldHudProjector`, `MapsCornerAndGForceTelemetryEngine`, `MapsRouteStopOptimizerAndCorridorEngine`, `MapsGeoFenceAndDestinationWakeAlarmEngine`, `MapsGnssSatelliteAndTunnelDeadReckoningEngine`, `MapsLocalPlacesVault`, `MapsSpeedCameraRadar`, `MapsOledPowerSaverActivity`, `MapsFloatingMediaStrip`, `MapsRegionAndProxy` & `MapsAndroid18CompatGuard`. |

## Supported Applications

The table below reflects the **5 applications** currently distributed in `patches-list.json` and is automatically synced on release. Browse full patch descriptions and options in [`PATCHES.md`](PATCHES.md) or the categorized guide in [`docs/PATCHES.md`](docs/PATCHES.md).

<!-- PATCHES_START -->
> **[v1.106.1](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.106.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**94 patches** across **5 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.google.android.apps.maps" width="24" height="24" align="absmiddle" alt=""> [**Google Maps**](PATCHES.md#google-maps-comgoogleandroidappsmaps) | 23 | `26.49.00.1032234246` | [`com.google.android.apps.maps`](https://play.google.com/store/apps/details?id=com.google.android.apps.maps) |
| 2 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 19 | `8.3.0.1035852144` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 3 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 18 | `1.247.3` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 4 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 14 | `9.95.0 build 3 74836` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 5 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 20 | `26.12.01` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END -->

## Installation

1. Open **Morphe Manager → Sources → `+`** and add `https://github.com/k4z3x0r/kazexor-patches` (or tap [Add to Morphe](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches)).
2. Obtain an unmodified stock APK matching the declared version in [Supported Applications](#supported-applications) (e.g., from Google Play or APKMirror).
3. Select the app in Morphe Manager, choose your desired patches, tap **Patch**, and install the output APK (no root required). Optional features can be toggled live inside the in-app **Aurora X0R** settings screen.
4. *(Optional)* Verify release bundle provenance with GitHub CLI:
   ```bash
   gh attestation verify patches-<version>.mpp --repo k4z3x0r/kazexor-patches
   ```

## Release Channels

- **`main` (Stable):** Production `.mpp` releases published from reviewed `dev -> main` pull requests.
- **`dev` (Development / Pre-Release):** Active integration branch where all new changes, documentation updates, bug fixes, and pre-release (`v*-dev.N`) builds land first. Unreleased commits on `dev` are **not** included in the latest stable `.mpp` bundle until the `dev -> main` pull request is merged.

## Development Workflow

All development changes target the **`dev`** branch (or short-lived `feature/*`, `fix/*`, `docs/*` branches merged into `dev`). Direct development commits and force pushes to `main` are prohibited. Pushing changes to `dev` automatically opens or updates a `dev -> main` pull request via `.github/workflows/open_pull_request.yml`. Stable releases are promoted by merging that pull request into `main`, preferentially after a 24–48 hour validation window on `dev` (shorter only for justified urgent bug fixes).

## Testing and Compatibility

Every change is validated through Gradle compilation, JUnit/Robolectric unit tests (`./gradlew test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList`), `ExtensionBridgeVerificationTest`, `AnimalSniffer` Android API 26 verification, and automated CI static/security/localization/bytecode gates. When official stock APKs are available locally, patches are additionally validated with Morphe CLI `--validate`, `dexdump -c`, `apksigner`, and physical ARM64 Android 15 ART testing (`scripts/art_verify_gate.py`).

**Limitations:** Not every app/version/Android-API combination can be hardware-tested on every commit; compatibility tables report declared targets, and unversioned experimental fallbacks may break when upstream apps change obfuscation or server checks. Server-side integrity checks (such as Google OAuth SHA-1 checks) are preserved rather than bypassed.

## Contributions and Feedback

- **Bug reports & feature requests:** Use the repository [Issue templates](https://github.com/k4z3x0r/kazexor-patches/issues/new/choose) or export a redacted diagnostic bundle from the in-app **Aurora X0R → Support Center**.
- **Security issues:** Report privately via [GitHub Security Advisories](https://github.com/k4z3x0r/kazexor-patches/security/advisories/new) (see [`.github/SECURITY.md`](.github/SECURITY.md)).
- **Pull requests:** Target `dev` and follow [`.github/CONTRIBUTING.md`](.github/CONTRIBUTING.md) and [`AGENTS.md`](AGENTS.md).

## License

Copyright © 2026 **k4z3x0r** ([`k4z3x0r/kazexor-patches`](https://github.com/k4z3x0r/kazexor-patches)). Licensed under the **GNU General Public License v3.0** ([`LICENSE`](LICENSE)) with additional **GPL-3.0 §7(b) & §7(c)** attribution and branding terms in [`NOTICE`](NOTICE).

If you use, fork, extract code from, or redistribute any part of this repository, you **must**:

1. **Credit the source:** Visibly attribute and link back to **`KazeXor Patches` (`https://github.com/k4z3x0r/kazexor-patches`)** in your `README`, `NOTICE`, distribution/release page, and in-app About/Legal notices (`GPL-3.0 §5(d), §7(b)`).
2. **Preserve all legal notices & headers:** Keep [`LICENSE`](LICENSE), [`NOTICE`](NOTICE), [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md), and every file-level `Copyright` / `SPDX` header intact (`GPL-3.0 §4, §7(b)`).
3. **Disclose modifications & keep it GPL-3.0:** Clearly mark modified files (`GPL-3.0 §5(a)`) and publish the complete corresponding source code under **GNU GPL-3.0** (`GPL-3.0 §5(c), §6`).
4. **Respect project branding:** Do not use `KazeXor`, `KazeXor Patches`, `Aurora X0R`, or `Morphe` as the name/branding of forks or derivative works (`GPL-3.0 §7(c)`).

Failure to comply with these terms automatically terminates license rights under **GPL-3.0 §8**.

Upstream ecosystem references, provenance records, and third-party license notices are maintained transparently in [`docs/UPSTREAM.md`](docs/UPSTREAM.md), [`docs/PROVENANCE.md`](docs/PROVENANCE.md), [`NOTICE`](NOTICE), and [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).

Copyright notices, third-party component licenses, and open-source legal records are maintained in [`NOTICE`](NOTICE) and [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).
