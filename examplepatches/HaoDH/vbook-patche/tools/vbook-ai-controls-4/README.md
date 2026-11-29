# vBook 1.3.1 — AI Controls 4 (ARM64)

Sửa các mục còn lại của AI Controls3:
- Giữ vùng đang đọc khi kết quả AI thay bố cục: phép thử trang3/11 →3/13, không về đầu chương.
- HTTP400 vẫn giữ nội dung gốc và trang3/11. Đóng/mở lại truyện sau khi API hoạt động trở lại đã thử thành công, hiển thị bản AI ở trang3/13.
- Bỏ bước chuyển trang của yêu cầu cũ nếu người đọc đã chuyển sang chương khác. Đã thử hai chương đang xử lý đồng thời; kết quả cũ không kéo về chương trước.
- Guard vẫn có hiệu lực khi bộ nhớ căn vị trí (tối đa8 chương) thu hồi nội dung cũ. Phần này được rà soát mã; chưa chạy riêng phép thử chuyển hơn8 chương trên điện thoại.

Kế thừa hàng đợi3/5, Wi-Fi, tạm dừng/hủy, hạn mức cục bộ và khóa chống gọi trùng của AI Controls3. Extension giữ nguyên: Biên tập1.6.0 / Local1.0.2; không cần xóa cài lại extension hay nhập lại khóa API.

Kiểm tra: 66 kiểm thử extension chính +20 Local đạt. APK ký v2/v3, zipalign đạt, cùng chứng chỉ HaoDH; đối chiếu17063 lớp sau ký. Chỉclasses.dex/classes3.dex thay đổi so với APK gốc; manifest, tài nguyên, thư viện ARM64 giữ nguyên. Engine thử USB bị loại khỏi APK phát hành.

Cài đè APK ARM64 lên bản HaoDH cùng chữ ký. Không phải gói Morphe mới. Xem verification.json và SHA256SUMS trong release.

Giới hạn: căn vị trí theo cụm từ và tỷ lệ, không bảo đảm đúng từng câu nếu AI viết lại toàn bộ. Lần mở truyện chưa có bố cục có thể vẫn hiện màn hình tải trong khi khởi tạo. Hạn mức API trên máy không phải trần hóa đơn tuyệt đối. Thử API thực hiện bằng máy chủ giả lập qua USB; chưa kiểm tra mọi nhà cung cấp thật trong bản này.

## Áp dụng mã nguồn

Delta trong tools/vbook-ai-controls-4 áp dụng lên cây giải mã AI Controls3 bằng apply.py. Kiểm tra SHA256 trước mọi thay đổi; chỉ chạm ReaderViewport, ReaderFailure, N0 trongbui và bước khôi phục trongeti. Dùng quy trình assemble/repack ở tools/vbook-reader-preview/artifact.py để giữ tài nguyên APK gốc, ký bằng khóa riêng ngoài repository, sau đó chạy verify.py đối chiếu bản đã ký. AI Controls3 và nguồn helper Java nằm tại tools/vbook-ai-controls-3.

Kịch bản USB và kết quả ghi nhận nằm trong checks/device-results.json. Chúng là bằng chứng của lần chạy, không thay thế phép thử thiết bị mới. Check-device-results.py kiểm tra tính nhất quán của các tệp ghi nhận.
