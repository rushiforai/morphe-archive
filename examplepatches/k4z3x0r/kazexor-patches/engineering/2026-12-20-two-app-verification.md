# Kiểm tra Locket và Zalo ngày 20/12/2026

Mốc xuất phát là `dev` tại `c00aa165`. Kết quả dưới đây áp dụng cho bản dựng cục bộ, không xác nhận một bản phát hành công khai.

## Phạm vi đã kiểm tra

- Locket Widget 2.6.0 (684) khai báo API 29 trong APK. Trước khi sửa, Morphe ghi lỗi mức API 26 dù trả mã 0. Kiểm thử mới thất bại trên cấu hình cũ và đạt sau khi sửa. Giữ nguyên kiểm tra API 26 đối với mã mở rộng.
- Tinh chỉnh chỉ hiển thị các mục JPEG, cỡ chữ, tần số quét và giờ yên lặng có bản vá tương ứng. Ẩn các trường chưa có nơi sử dụng trong bản này, giữ dữ liệu đã lưu. Tách lựa chọn mẫu chú thích và đồng hồ, đồng bộ lại cảm biến khi đổi trạng thái lưới và tạm dừng.
- Gradle, AnimalSniffer và xuất danh mục đạt. JUnit có 9 bài Locket, 700 bài Zalo và 31 bài cho mô-đun patches, không lỗi hoặc bỏ qua. Một lần chạy lại toàn bộ vượt ngưỡng thời gian AuroraRedactor (210 ms so với 200 ms). Chạy lại với hai luồng đạt, không sửa ngưỡng.
- 26 bước Python trong CI đạt. Tám kiểm thử phát hành npm đạt, kiểm toán npm không phát hiện cảnh báo. Kiểm tra hiệu năng gói đạt.
- Morphe Desktop 2.7.0-dev.5 với `--validate --unsigned` đã xử lý đủ bộ APK tách. Đối chiếu từng tên trong danh mục với dòng Applied và kiểm tra lỗi trong nhật ký. Locket đạt 48/48 mặc định và 50/50 khi chọn tất cả. Zalo 26.12.02 (261202901) đạt 60/60 và 65/65. Riêng base.apk Zalo thiếu thư viện ARM64, cần cung cấp đầy đủ các phần tách.
- SHA-256 của gói thử cục bộ là `bf13f66f92f3f4cd1f14c1dfc03194e4ed6fdad5fc12f270e3b2cc9b6730d8d5`.

## Điều kiện còn thiếu trước khi phát hành

- Zalo nhân bản trên 22081212G, API 35, arm64-v8a, khởi động nguội trong 2279 ms và giữ nguyên tiến trình qua 6 lần kiểm tra cách nhau 5 giây. Chưa đăng nhập hoặc xác minh các luồng dịch, đánh dấu tin nhắn, sao lưu và microG. Không kết luận về máy không root dựa trên lần chạy này.
- Locket trên máy ảo API 35 x86_64 có hỗ trợ ARM64. Hai lần khởi động bản thử trước thay đổi cuối về chú thích đều quá hạn và có ANR. Lệnh mở trang cài đặt trả về OK nhưng chưa xác minh tương tác. APK gốc cũng quá hạn sau 20663 ms. Chưa thể quy lỗi cho mã bản vá. Cần kiểm tra lại trên thiết bị ARM64 biệt lập.
- Việc ghi nhận `GALLERY_IMPORT` trong LocketCameraPatches.kt chưa chứng minh có luồng nhập ảnh. Không tìm thấy nơi xử lý trực tiếp ID này trong mã mở rộng. #321 và #297 báo trên 2.5.2 (682), khác bản 2.6.0 được kiểm tra. Giữ các báo cáo mở đến khi có bằng chứng trên đúng phiên bản.
- Không đưa V2 vào dev. Nhánh 13b4ea59 có hai bản vá, xung đột sửa/xóa LocketIndependentPatchesTest.kt và còn vấn đề đăng nhập Locket, khởi động Zalo theo tài liệu của nhánh.
- Chưa đủ điều kiện đưa dev lên main. Trước khi đề xuất phát hành cần kiểm thử thủ công các luồng trên và theo dõi bản thử 24–48 giờ.
