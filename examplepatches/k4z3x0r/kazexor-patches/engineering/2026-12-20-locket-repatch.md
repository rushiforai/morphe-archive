# Chặn vá chồng Locket ngày 20/12/2026

Mốc ban đầu fae09276. Với đầu vào Locket 2.6.2 (688) đã vá bằng dev.2, Morphe Desktop 2.7.0-dev.5 và gói v1.159.1-dev.6 trả mã 0, báo 48 bản vá thành công. APK đầu ra có cả dev.2 và dev.6 trong các DEX khác nhau. Đây là nguy cơ nạp nhầm mã cũ khi dùng bản đã cài làm đầu vào.

Nếu đã có Activity cài đặt của Locket X0R trong manifest, dừng trước khi thêm Hub và yêu cầu chọn APK hoặc APKM gốc. Thử lại trên cùng đầu vào đã vá trả mã 1, không tạo APK. Đầu vào gốc đạt 48/48 và chỉ có một phiên bản. Kiểm thử phân biệt tên đầy đủ với Activity trùng tên ngắn. Gradle, kiểm thử Locket và AnimalSniffer API 26 đạt.

Trên Xiaomi 22081212G Android 15 có root, bản sạch dev.6 giữ com.locket.Locket và mở được màn hình chính lẫn Settings. Chưa xác nhận đăng nhập lại. Khi cập nhật, vá tệp gốc và dùng cùng khóa ký để cập nhật tại chỗ. Xác minh gói mới theo [quy trình phát hành](../docs/RELEASE_CHECKLIST.md). Khi cần quay lui, dùng gói dev.6 trên tệp gốc và giữ nguyên khóa ký.
