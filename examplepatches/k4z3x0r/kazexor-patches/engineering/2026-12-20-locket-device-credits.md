# Kiểm tra ghi công trên máy thật ngày 20/12/2026

Đã bổ sung dòng bản quyền RyuuseiAkira theo thông báo được dẫn trong [hồ sơ Locket](../docs/LOCKET_PROVENANCE.md). Bỏ câu khẳng định độc lập trong mục 11 của UPSTREAM. Không đổi phân loại, lệnh kiểm tra nguồn gốc hoặc quy trình phát hành.

## Bản dựng

- Gradle test, buildAndroid và checkAndroidApi đạt. Gói thử có SHA-256 150eeffdaaf06ab2040f444039c58fea6de8c5d829c53ee3377ff298e4628070.
- Morphe Desktop 2.7.0-dev.5 với --validate --unsigned trên Locket 2.6.0 và Zalo 26.12.02. Số bản vá mặc định và toàn bộ lần lượt là 48/48, 50/50 và 60/60, 65/65. Kiểm tra DEX không thiếu văn bản nào trong bốn thông báo Morphe.
- Kiểm tra ghi công trong tài liệu và MPP đạt. Tám kiểm thử Python về ghi công đạt.

## Thiết bị và cách thử

Máy Xiaomi 22081212G, Android 15, API 35. Với mỗi ứng dụng, lấy nguyên tệp extensions/locket.mpe hoặc extensions/zalo.mpe từ MPP làm classes2.dex của ứng dụng thử riêng không yêu cầu quyền. Căn chỉnh, ký bằng khóa thử cục bộ và xác minh chữ ký APK v3. Cài riêng từng lần rồi gỡ. Không thay thế ứng dụng đang cài.

Instrumentation gọi LocketSettingsDialog.show hoặc AuroraAboutDialog.show với ZaloUi.brandSpec, lần lượt dùng tiếng Anh và tiếng Việt. Kiểm tra nút có kích thước và trạng thái hiển thị, gọi performClick, đọc nội dung cửa sổ của tiến trình thử, kiểm tra thông báo Morphe, MIT, miễn bảo hành và liên kết GPL. Bấm OK và xác nhận cửa sổ thông báo đóng. Với Locket, cùng một TextView trên màn hình cài đặt phải chứa cả hai dòng bản quyền.

| Màn hình | Tiếng Anh | Tiếng Việt |
|---|---|---|
| Cài đặt Locket | PASS, 4.478 ký tự, đủ hai dòng bản quyền | PASS, 4.481 ký tự, đủ hai dòng bản quyền |
| Giới thiệu Zalo | PASS, 4.478 ký tự | PASS, 4.481 ký tự |

Phép thử không đi từ biểu tượng ứng dụng gốc qua đăng nhập và các điểm móc vào cài đặt. Chưa xác nhận bố cục bằng mắt hoặc toàn bộ chức năng trong hai ứng dụng chủ. Trạng thái nguồn gốc Locket vẫn là UNVERIFIED.

Đã đính chính kết luận tại mốc viết lại ngày 18/12. Thay câu khẳng định độc lập mặc định trong công cụ tạo tài liệu và 19 bản nghiên cứu đã sinh bằng liên kết đến sổ nguồn gốc. Các bản nghiên cứu cũ không xác định danh mục đang phân phối.
