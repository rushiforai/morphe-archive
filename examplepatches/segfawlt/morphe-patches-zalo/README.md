# Zalo Patch (Morphe)

[![Add to Morphe](.github/assets/add-to-morphe.svg)](https://github.com/segfawlt/morphe-patches-zalo)

**Phiên bản hỗ trợ:** Zalo `26.11.01` (`261101901`) và `26.11.02` (`261102901`) (`XAPK`/`APKM`, `arm64-v8a`)

## Tính năng nổi bật

| Tính năng | Tác dụng |
| --- | --- |
| **Ẩn trạng thái Đã xem** | Chặn gửi "Đã xem" (có nút bật/tắt nhanh chế độ chặn gửi đã xem ngay trên thanh tiêu đề Tin nhắn) |
| **Ẩn zStyle OA** | Ẩn tài khoản chính thức `zStyle` khỏi danh sách Tin nhắn |
| **Chặn tài khoản OA** | Nhấn giữ OA bất kỳ để chặn nhanh, quản lý từng OA hoặc bật chế độ ẩn tất cả OA (trừ ngoại lệ) |
| **Ẩn Media Box & Business Box** | Ẩn Media Box và Business Box khỏi danh sách Tin nhắn |
| **Ẩn các tab thanh dưới** | Ẩn tab Danh bạ, Khám phá và Nhật ký |
| **Ẩn mục tab Cá nhân** | Ẩn zBusiness, zCloud và mục/thẻ quảng bá zStyle trong tab Cá nhân (giữ nguyên Cloud của tôi) |
| **Ẩn Zalo Video & thẻ gợi ý** | Tắt tab/tự mở Zalo Video và thu gọn thẻ video/gợi ý OA trên Bảng tin |
| **Chặn quảng cáo & telemetry** | Tắt tải quảng cáo, thẻ tài trợ, Crashlytics/analytics/QoS và chặn hơn 45 tên miền quảng cáo |
| **Vượt kiểm tra chữ ký gốc** | Cho phép cài APK đã ký lại mà không bị thoát do kiểm tra toàn vẹn |

Thêm URL kho lưu trữ này vào Morphe Manager hoặc tự build trên máy:

```text
https://github.com/segfawlt/morphe-patches-zalo
```

## Danh sách Patch

<!-- PATCHES_START -->
<!-- Generated patch summary block; see below for Standalone vs Companion usage. -->

| Patch | Default | Tác dụng |
| --- | --- | --- |
| `Bypass native signature check` | On | Quét `libnative_utils.so` (AArch64) để vô hiệu hóa kiểm tra chữ ký gốc và lệnh thoát `System.exit`. |
| `Zalo Tweaks settings` | On | Thêm mục **Tùy chỉnh Zalo** (song ngữ Việt/Anh) ngay cạnh mục Quyền riêng tư trong Cài đặt Zalo, kèm kiểm tra cập nhật, nhắc khởi động lại thông minh và xuất nhật ký lỗi. |
| `Remove ads and telemetry` | On | Tắt trình tải quảng cáo, Crashlytics/analytics/QoS, thẻ tài trợ và chặn hơn 45 URL quảng cáo/telemetry. |
| `Hide my Seen status` | On | Chặn gửi trạng thái "Đã xem" cho cả chat 1-1 và nhóm mà vẫn giữ trạng thái chờ (tắt đi mở lại chat sẽ báo đã xem chuẩn), kèm nút bật/tắt nhanh trên thanh tiêu đề Tin nhắn. |
| `Hide zStyle OA` | On | Ẩn Official Account `zStyle` (`364948542`) khỏi danh sách Tin nhắn với nút bật/tắt trực tiếp. |
| `Block Official Accounts` | On | Cho phép chặn từng Official Account qua menu nhấn giữ hoặc trong Tùy chỉnh Zalo, kèm tùy chọn ẩn tất cả OA trừ ngoại lệ. |
| `Hide Media Box & Business Box` | On | Cho phép ẩn Media Box và Business Box trong Tin nhắn với nút bật/tắt trực tiếp. |
| `Hide bottom bar tabs` | On | Cho phép ẩn các tab Danh bạ, Khám phá và Nhật ký ở thanh điều hướng dưới cùng. |
| `Hide Me tab promo items` | On | Cho phép ẩn zBusiness, zCloud và zStyle trong tab Cá nhân. |
| `Hide Zalo Video and Newsfeed cards` | On | Vô hiệu hóa tab/tự động mở Zalo Video và thu gọn các thẻ gợi ý OA/video trên Bảng tin. |

<!-- PATCHES_END -->

## Chế độ Độc lập (Standalone) vs Kết hợp (Companion)

Bạn có thể dùng bộ patch này **độc lập** (giữ nguyên mặc định) hoặc **kết hợp** cùng [Nezumi-2711/morphe-patches](https://github.com/Nezumi-2711/morphe-patches) khi cùng nhắm tới một phiên bản Zalo:

| Trường hợp | Patch nên giữ | Patch nên bỏ chọn |
| --- | --- | --- |
| **Độc lập (`26.11.01`–`26.11.02`)** | Cả 10 patch | Không có |
| **Kết hợp với `Nezumi-2711`** | `Zalo Tweaks settings`, `Remove ads and telemetry`, `Block Official Accounts`, `Hide zStyle OA`, `Hide Media Box & Business Box`, `Hide bottom bar tabs`, `Hide Me tab promo items`, `Hide Zalo Video and Newsfeed cards`, và tùy chọn `Hide my Seen status` | `Bypass native signature check` (và tắt `Hide Media Box in Messages`, `Hide Business Box in Messages`, `Hide OA accounts in Messages`, `Hide my Seen status` tương ứng bên Nezumi để dùng nút bật/tắt ngay trong Tùy chỉnh Zalo) |

Không có patch nào phụ thuộc vào `Bypass native signature check`, nên việc bỏ chọn nó khi dùng chế độ kết hợp hoạt động hoàn toàn bình thường.

## Lưu ý sao lưu & cập nhật

- Luôn giữ cùng một khóa ký (`keystore`) khi cập nhật đè bản Zalo đã patch. Nếu đổi khóa ký khác, Android sẽ buộc gỡ cài đặt bản cũ và làm mất toàn bộ lịch sử tin nhắn lưu trên máy.

## Tự build & patch trên máy

Build `patches-1.0.0.mpp` (cần JDK 17 cho Gradle/AGP và `GITHUB_ACTOR` / `GITHUB_TOKEN` có quyền `read:packages` để tải từ GitHub Maven registry của Morphe):

```bash
JAVA_HOME=/usr/lib/jvm/java-17-openjdk ./gradlew build generatePatchesList
```

Patch file Zalo gốc bằng Morphe Desktop:

```bash
java -jar morphe-desktop-all.jar patch \
  -p patches/build/libs/patches-1.0.0.mpp \
  --validate \
  -o zalo-patched.apk \
  Zalo_26.11.02.xapk
```

## License

GPL v3.0 ([LICENSE](LICENSE)).

- Kỹ thuật quét mẫu byte kiểm tra chữ ký ELF64/AArch64, neo `itemPrivacy` trong Cài đặt, ý tưởng chặn cờ `seen` trong gói `SeenAck`, mẫu nhận diện `MediaBox`/`BizBox` và 6 mẫu nhận diện quảng cáo Zalo Video/Zinstant được tham khảo và điều chỉnh từ [Nezumi-2711/morphe-patches](https://github.com/Nezumi-2711/morphe-patches) (`GPL-3.0`).
- Template gốc và framework `morphe-patcher` thuộc về MorpheApp ([NOTICE](NOTICE)).
