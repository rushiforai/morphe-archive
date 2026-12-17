# Kiểm tra Messenger #246 và Zalo #244 ngày 15/12/2026

- Messenger 590.0.0.61.199 có đường gửi số riêng ra màn hình chính Vivo. Khi bật ẩn số trên thanh điều hướng, chỉ lọc giá trị gửi tới Vivo. Không hủy thông báo đang có, không đặt tổng chưa đọc về 0. Khi tạm dừng hoặc tắt tùy chọn, giữ số gốc. Cơ chế đọc cục bộ vẫn trừ theo từng hội thoại.
- Trước khi sửa, kiểm thử với 30 tin chưa đọc nhận 0 thay vì 30. Sau khi sửa, bộ đếm gốc giữ 30 và còn 29 khi đánh dấu một hội thoại đã đọc cục bộ. Morphe 2.7.0 áp dụng riêng tùy chọn ẩn số lên Messenger 590. Kiểm tra mã DEX xác nhận đúng một lời gọi lọc số ở đường Vivo.
- Zalo dùng hộp thoại Material theo giao diện đã chọn. Robolectric API 35 kiểm tra màu chữ thực tế của hộp thoại sáng và tối khi giao diện nền trái ngược.
- PASS trên máy phát triển với 62 kiểm thử Messenger, 675 Zalo, 22 Instagram và 167 bộ bản vá. Dựng Android, kiểm tra API 26, nguồn gốc, bản địa hóa, chất lượng và an toàn mã byte đều đạt.
- REAL_DEVICE_TEST_REQUIRED trên Vivo Android 17 và Honor MagicOS. Thử đổi trạng thái ẩn số rồi nhận tin mới, kiểm tra thông báo vẫn còn và chỉ số ngoài màn hình chính thay đổi. Với Zalo, mở các Studio ở cả hai chế độ. Chưa xác nhận Messenger 589. Không đóng hai báo cáo khi chưa có bằng chứng trên thiết bị.
