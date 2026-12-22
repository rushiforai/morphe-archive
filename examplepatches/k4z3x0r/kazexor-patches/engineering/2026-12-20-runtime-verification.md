# Kiểm tra Locket ngày 20/12/2026

Mốc dev c5f2eb3b, gói đối chứng v1.159.1-dev.5. Dùng Morphe Desktop 2.7.0-dev.5 với --validate trên gói tải về và gói dựng lại sau sửa. Danh sách áp dụng trùng danh mục ở cả bốn cấu hình cho mỗi gói.

| Bộ cài | Mặc định | Đầy đủ |
| --- | --- | --- |
| Locket 2.6.2 (688) | 48/48 | 50/50 |
| Locket 2.6.0 (684) | 48/48 | 50/50 |

## Lỗi tái hiện được

Ba kiểm thử Locket thất bại trước sửa. Lối tắt mở cài đặt trước khi kiểm tra PIN, bản sao cấu hình thiếu giờ yên lặng và cờ giao diện, cấu hình sai có thể ghi đè công tắc. Giữ PIN và trạng thái khóa riêng trên thiết bị. Kiểm tra thêm việc đọc lại 17 công tắc sau khi xóa bộ nhớ đệm trong tiến trình thử.

Sau sửa, Gradle đạt 37 kiểm thử bản vá và 24 Locket, không bỏ qua. Dựng Android và AnimalSniffer API 26 đạt.

## Phạm vi thực nghiệm

Trên Xiaomi 22081212G Android 15 API 35 có root, chạy ứng dụng thử riêng không yêu cầu quyền, ký v3 và gỡ sau kiểm tra. Dùng MPE của bản dựng cục bộ. Locket qua 17 chu trình bật, tạm dừng, tiếp tục và tắt, kiểm tra JPEG, thông báo, giờ yên lặng, cờ giao diện, cấu hình sai và loại PIN khỏi bản sao.

Theo [kiểm kê](patch-runtime-review.tsv), Locket có 17 công tắc, 6 mục thao tác hoặc thay đổi tĩnh và 27 mục ẩn. Chưa chứng minh 50 hiệu ứng trong ứng dụng thật. Không bật công tắc thiếu xử lý. Không đóng các báo cáo #348 và #329 từ kết quả mô phỏng.

Đối chiếu tài sản, chứng thực và SHA-256 theo [quy trình phát hành](../docs/RELEASE_CHECKLIST.md). Nếu có hồi quy, giữ bản đối chứng dev.5, sửa trên dev và phát hành lại theo quy trình.

## Ô Cài đặt nhanh

Trước sửa, kiểm thử chọn phương thức mở Settings đạt trên API 33 và thất bại trên API 34, 35. Sau sửa, cả ba đạt. Từ Android 14 dùng PendingIntent bất biến trỏ đích danh đến LocketSettingsActivity theo [tài liệu TileService](https://developer.android.com/reference/android/service/quicksettings/TileService). Bộ thử mô phỏng lời gọi của hệ thống, chưa thao tác trên bảng cài đặt nhanh của người dùng.
