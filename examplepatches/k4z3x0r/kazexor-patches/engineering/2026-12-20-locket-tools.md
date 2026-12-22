# Locket · Kiểm tra công cụ cục bộ và cấu hình gốc

Nguồn trước thay đổi là dev 2aafbcda. [Kiểm kê](patch-runtime-review.tsv) có 34 công tắc, 6 thao tác hoặc thay đổi tĩnh và 10 mục ẩn. Giữ nguyên com.locket.Locket. Có thể quay về gói v1.159.1-dev.7 bằng cách vá lại APK gốc với cùng khóa ký.

## Phạm vi

- Bảy tùy chọn đọc cấu hình gốc gồm thời gian chờ chụp, xoay, góc rộng, xem nhanh, nhạc, biểu cảm và yêu cầu xuất dữ liệu. Tắt hoặc tạm dừng trả về giá trị gốc. Khả năng hiển thị phụ thuộc thiết bị, tài khoản, dữ liệu cấu hình và phiên bản Locket.
- Mở Phòng ảnh sau khi bật một công cụ. Ảnh được lấy mẫu với cạnh dài tối đa 2048 px, ghi ra bản JPEG mới. Có lật ngang, chỉnh sáng, màu phim, bảng màu .cube, ghép đôi, ngày, vẽ và một bản nháp riêng. Video tắt tiếng giữ luồng hình đầu tiên tương thích MP4. Các thao tác này không đăng ảnh, không thay đổi camera trực tiếp và không lên lịch gửi.
- Bật yêu cầu bản lưu tài khoản để hiện Lưu hàng loạt. Chọn ZIP có tệp ảnh hoặc video và thư mục đích hỗ trợ đổi tên. Chỉ nhận một số định dạng qua phần đầu tệp. Tên theo SHA-256 giúp bỏ qua tệp đã xuất trong cùng thư mục. Không dò ảnh cũ tên khác. Giới hạn 50.000 mục, 512 MiB mỗi mục, 64 GiB tổng sau giải nén. Dừng rồi chọn lại cùng ZIP và thư mục để tiếp tục. Không tự tải từ máy chủ. Chưa xác minh Locket có trả đủ ảnh trong bản xuất.
- Các bản dịch mới có sử dụng M2M100 ngoại tuyến và cần người bản ngữ rà soát. Tiếng Việt do dự án biên soạn.

## Bằng chứng

- PASS Gradle, kiểm tra API Android, bảng màu nội suy, ZIP 14.467 mục giả lập riêng biệt cùng một mục trùng và một mục sai định dạng. Kiểm tra giới hạn, hủy và chạy lại. Tệp giả lập dùng chữ ký định dạng để thử luồng dữ liệu, không phải ảnh thật.
- PASS Morphe CLI validate 2.6.2 và 2.6.0 ở cả hai cấu hình 48 và 50. Đầu vào đã vá bị chặn trước khi tạo APK.
- PASS Android 15 API 35 Xiaomi 22081212G có root, ứng dụng thử riêng dùng extension đã đóng gói. 34 công tắc qua bật, tạm dừng, tiếp tục, tắt. Kiểm tra cấu hình emoji và xuất dữ liệu. Mở màn hình ZIP, đọc JPEG 3000×2000 thành 1500×1000, ghép 2048×682 và tạo MP4 chỉ còn một luồng hình từ video có âm thanh. Đã gỡ riêng ứng dụng thử.
- MANUAL_TEST_REQUIRED cho việc đăng từ thư viện (#321, #278), tải toàn bộ lịch sử, kết quả trên tài khoản thật, tất cả hiệu ứng trong ứng dụng chủ (#348, #329), thiết bị không root và nhà cung cấp tài liệu khác nhau. Giữ các báo cáo đang mở.
