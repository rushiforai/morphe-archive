# vBook1.4.0 AI18 — APK ARM64

Cập nhật từ APK chính thức1.4.0, versionCode44. Giữ các thay đổi gốc của1.4.0; không thay quyền máy chủ, hạn mức nhà cung cấp, extension hay API key.

Giữ Premium cục bộ, hàng đợi/menu AI, biên tập và lưu chương, bảo vệ tên chương, giữ vị trí đọc gần đúng, chống TTS lặp tiêu đề và tải trước có giới hạn.

Cập nhật tên trường/phương thức reader mới, đường tải tiêu đề và các biến coroutine; đặt lại hook giữ vị trí khi mở chương và khi đổi sự kiện đọc theo cách tính mới của1.4.0. Cập nhật metadata nhà cung cấp TTS, kiểu tuple Premium và các lớp suy luận theo bản mới. Giữ bộ giải mã gốc cùng fallback nguồn cũ riêng đã ghim mã kiểm chứng. Không coi đây là bản sửa lỗi máy chủ Cộng đồng.

Kiểm tra: toàn bộ nhóm host AI/TTS,36 hợp đồng reflection,12.975 tham chiếu native; đối chiếu27.286 lớp APK đã ký. Morphe áp thật đạt27 phương thức thay thế,2 khai báo native thêm,27.230 lớp stock/123.070 phương thức và56 helper. Tài nguyên và thư viện gốc giữ nguyên, chỉ thêm thư viện tương thích được kiểm chứng. Guard từ chối sai gói/phiên bản/versionCode và phương thức bị sửa.

APK v2/v3 và zipalign đạt; cùng chứng chỉ HaoDH để cài đè.

**Chưa kiểm tra trên điện thoại:** không có kết nối USB trong lần dựng này. APK phát hành thử nghiệm; chưa xác nhận runtime đồng bộ, TTS và mọi nguồn truyện trên1.4.0. Cài đè, không gỡ app để tránh mất dữ liệu.
