# Kiểm tra trước bản thử Dev.16 ngày 17/12/2026

Mốc đối chiếu là `8a4e1581` trên nhánh `dev`. Giữ nguyên nhánh ổn định, danh sách 18 ứng dụng và khóa ký phát hành.

## Danh mục và hành vi

- Kiểm toán tĩnh đủ 970 mục. Có 800 mục có dấu hiệu thay đổi hành vi, 24 công cụ giao diện và 146 mục chỉ đăng ký tên. [Đối chiếu 154 mục từng bị đánh dấu](controls.tsv) cho thấy 5 bản vá Messenger gọi `hookPluginGates` trong Kotlin và 3 công cụ mở từ giao diện. Việc tìm thấy đường gọi chưa chứng minh hiệu lực trên máy.
- Loại 136 mục Instagram và 10 mục Locket khỏi lựa chọn đề xuất. Giữ ID và dữ liệu cũ, ẩn công tắc, ghi rõ trạng thái thử nghiệm trong danh mục. CI và quy trình phát hành đối chiếu mô tả, thuộc tính mặc định và danh sách chặn đăng ký. Chỉ khôi phục từng mục khi có mã xử lý, kiểm thử và bằng chứng phù hợp.
- Facebook Lite mở trực tiếp công cụ khởi động. Photos chỉ kiểm tra định dạng cấu hình NAS, không gửi ảnh. Spotify mở trực tiếp ghi chú, đánh dấu thời gian và thẻ Anki. Dữ liệu CSV của thẻ tách riêng khỏi ghi chú cá nhân.
- [Đối chiếu 18 nguồn lúc 00:40 ngày 17/12, UTC+7](versions.tsv) có 6 phiên bản trùng, 11 nguồn không công bố số bản cụ thể và Threads trả về 458.0.0.54.164, thấp hơn APK đã xác minh 459.0.0.50.69. Không suy diễn tương thích cho phiên bản khác.

## Bảo mật và hiệu năng

- [Đánh giá 68 cảnh báo CodeQL](codeql.tsv) gồm 23 mức cao và 45 mức trung bình tại lần quét trước. Không tự đóng cảnh báo. Các kết quả sau khi đẩy mã cần đối chiếu riêng. Mã UID của tài khoản chính thức Zalo vẫn lưu cục bộ, luồng xác thực sinh trắc học cần thử trên máy và trình phát web vẫn dùng JavaScript.
- Chín ứng dụng dùng chung xác thực thiết bị. Messenger và chín ứng dụng từ chối tự mở khi thiếu khóa màn hình. Trên Android 10, dùng hộp thoại hỗ trợ mã khóa thiết bị. Từ Android 11, yêu cầu sinh trắc học mạnh hoặc mã khóa thiết bị. Nếu đã bật khóa ứng dụng rồi bỏ khóa màn hình, cần đặt lại khóa màn hình Android để vào ứng dụng.
- Dùng AES-GCM với AndroidKeyStore cho VietQR, thông tin truy cập và khóa dẫn xuất của kho Zalo khi lưu mới. Dữ liệu cũ vẫn đọc được và chuyển đổi khi người dùng lưu hoặc thiết lập lại. Giữ tên khóa và định dạng dữ liệu riêng của Messenger. Không sửa thiết kế nhãn hay hành vi ảnh xem một lần.
- Đã tái hiện lỗi với tham số Argon2id lớn, thời tiết bất thường và công tắc vô hiệu. Đã thử lại sau sửa. Giới hạn bộ nhớ Argon2id ở 64 MiB, tối đa 10 vòng, 16 luồng logic và 64 byte đầu ra. Mặc định kho là 19 MiB, hai vòng, một luồng. Tệp vượt giới hạn sẽ bị từ chối. Netflix đọc và phân tích phụ đề ngoài luồng giao diện, từ chối tệp trên 2 MiB thay vì nạp một phần.
- Với `tools/device-coordinator/device_coordinator.py`, bên gọi tạo riêng hai giá trị ngẫu nhiên 32 byte dạng hex cho từng công việc. Truyền `KAZEXOR_QUEUE_SECRET` cho thao tác xếp hàng và nhận quyền, `KAZEXOR_LEASE_TOKEN` cho thao tác nhận và sử dụng quyền. JSON không còn trả bí mật. Không truyền hai biến này sang ADB. Không ảnh hưởng giao diện riêng trong `scripts/device_coordinator.py`.

## Bằng chứng kiểm tra

- Gradle `test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList` đạt với bộ nhớ đệm. 1.501 ca trong 280 bộ, không lỗi hay bỏ qua. Kiểm tra mã byte đạt 28/28 vị trí, nguồn gốc đạt 970 mục. Đã chạy 29 bước Python, 8 ca npm và 11 ca dịch vụ phản hồi. Kiểm tra liên kết tài liệu được chạy lại sau khi tạo tệp đối chiếu.
- [Báo cáo Morphe và SHA-256](validation.json) của cùng một bản dựng cục bộ. Đã xác minh 18 APK gốc, chạy `--validate` cho cả 18, 763 lượt áp dụng gồm 762 mục đề xuất và tùy chọn đổi tên gói Locket. Mọi bước JSON, căn chỉnh và chữ ký APK đều đạt. Facebook Lite bỏ qua hồ sơ tối ưu hóa gốc bị lỗi. Locket đã xác minh tên gói `com.locket.Locket.x0r`, phiên bản 2.5.1, mã 680.
- Gói cục bộ 36.606.049 byte nằm trong giới hạn 80 MiB. Trạng thái `REAL_DEVICE_TEST_REQUIRED` vì ADB chưa thấy điện thoại. Chưa đo RAM, pin, độ trễ, ANR hoặc xác nhận hành vi trên máy không root. Không cài đè ứng dụng gốc.

## Hoàn tác

Giữ bản ổn định v1.152.0. Nếu có hồi quy, hoàn tác bằng commit mới trên dev và dùng lại gói v1.153.0-dev.15. Trước khi hạ phiên bản, bảo đảm có thể nhập lại thông tin kho Zalo và thiết lập lại VietQR. Bản cũ không đọc được giá trị mới đã mã hóa. Không xóa kho hay thay khóa sản xuất. Chờ xác minh bản thử, theo dõi 24–48 giờ và đánh giá PR trước khi nâng bản ổn định.
