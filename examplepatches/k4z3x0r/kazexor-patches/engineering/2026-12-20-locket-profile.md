# Locket · Lối vào Hồ sơ và tiện ích

Trên Locket 2.6.2 (688) với [bộ công cụ](2026-12-20-locket-tools.md) v1.160.0-dev.1, màn hình chính và lối tắt hoạt động. Đã mở Phòng ảnh và Lưu hàng loạt trong ứng dụng đã cài. Màn hình Hồ sơ tiếng Việt mở cửa sổ Compose riêng phía trên màn hình chính. Cách đọc tiêu đề ở cửa sổ dưới không tìm thấy hàng cài đặt.

Bản sửa nhận diện nội dung Hồ sơ bằng cặp chuỗi profile-avatar và username-banner. Trên API 29 trở lên, nút chỉ được thêm vào cửa sổ ứng dụng toàn màn hình đang có tiêu điểm khi nội dung này được dựng. API 26–28 vẫn dùng lối tắt và cơ chế nhận diện cũ. Nút nổi chung mặc định tắt. Không ghi nội dung hồ sơ vào nhật ký.

Hai tùy chọn tiện ích xử lý lệnh cập nhật của Locket. Khi bật ẩn ảnh, lần cập nhật tiếp theo chỉ hiện chữ Locket. Ảnh hiện tại có thể còn trên màn hình đến lúc đó. Chế độ tiết kiệm pin giới hạn các lần cập nhật lặp theo từng mã tiện ích trong tiến trình. Không ngăn tải dữ liệu mạng. Tắt rồi làm mới để khôi phục.

- PASS Gradle, kiểm tra API và Morphe validate cho 2.6.0, 2.6.2 với 48 và 50 bản vá.
- PASS ứng dụng thử riêng trên Android 15. 36 công tắc qua bật, tạm dừng, tiếp tục, tắt. Nút chỉ nằm trong cửa sổ hộp thoại thử. ZIP thử có ảnh và video lưu 2, trùng 1, chạy lại lưu 0, trùng 3.
- MANUAL_TEST_REQUIRED cho giao diện tiện ích trên launcher và tác động đến pin. Xem [kiểm kê](patch-runtime-review.tsv) gồm 36 công tắc, 6 mục tĩnh hoặc thao tác, 8 mục ẩn. Mốc quay lui là v1.160.0-dev.1, vá APK gốc bằng cùng khóa ký.
