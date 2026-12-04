# vBook1.3.3 AI12.5 — sửa Scoped native AI preload blocked
+
+Sửa lỗi khi đọc/biên tập bằng DeepSeek trên1.3.3: kết quả tải trước native oxi đổi tham số thứ ba thành mia, trong khi helper vẫn tìm constructor nhận List. Lỗi phản chiếu được hiển thị thành Scoped native AI preload blocked. Cập nhật đúng kiểu native, không bỏ cơ chế giới hạn tải trước hoặc bật gọi API không kiểm soát.
+
+Cập nhật fixture theo cấu trúc thật của APK1.3.3 và bổ sung hợp đồng ABI của constructor. Đã tái hiện đúng lỗi trước sửa; sau sửa toàn bộ nhóm host AI/TTS đạt. DeepSeek và Local đều đạt kiểm thử trên bản sao LF, không gọi API thật từ bộ kiểm thử. Giữ extension DeepSeek1.12.0/metadata32 và Local1.6.0/metadata13; không đổi API key/prompt/cache.
+
+Đã cài đè AI12.5 lên AI12.4, xác minh SHA256 của APK đang cài. Người dùng xác nhận chương từng lỗi đã mở được sau Tải lại. Giữ Premium, sửa Khám phá, tải trước TTS và các chức năng AI cũ. Chỉ NativeAiQueue thay đổi trong các helper so với AI12.4; kiểm thử vẫn chặn kiểu raw không hợp lệ.
+
+APK ký v2/v3, zipalign đạt, cùng chứng chỉ cũ. Đối chiếu25.360 lớp trong ba DEX thay đổi.8.871 tham chiếu native không thiếu;32 hợp đồng reflection đạt. Morphe áp thật đạt25 phương thức native,25.440 lớp stock/115.029 phương thức và55 helper; tài nguyên giữ nguyên trừ thư viện giải mã tương thích đã xác nhận ở bản trước.
+
+Bản Morphe1.11.1 cập nhật mục Native reader AI (vBook1.3.3). Không cần gỡ/cài lại extension. Chưa kiểm tra mọi truyện hoặc mọi nhà cung cấp; tải trước TTS không bảo đảm loại bỏ mọi khoảng chờ mạng.
+