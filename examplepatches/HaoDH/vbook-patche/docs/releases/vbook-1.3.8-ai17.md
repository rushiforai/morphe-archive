# vBook1.3.8 AI17 — APK ARM64

Cập nhật từ APK chính thức1.3.8, versionCode42. Giữ sửa lỗi ổn định, nhận tên Nhật/Hàn/phương Tây khi dịch, chặn người dùng trong cộng đồng, báo lỗi rõ ràng hơn và làm mới màn hình E-ink của bản gốc.

Giữ Premium cục bộ, hàng đợi/menu AI, biên tập và lưu chương, bảo vệ tên chương, giữ vị trí đọc gần đúng, chống TTS lặp tiêu đề và tải trước có giới hạn. Không thay quyền máy chủ, hạn mức nhà cung cấp, extension hay API key.

Cập nhật kiểu dữ liệu nội dung dịch sang bốn trường (origin/translated, segments, comments) và constructor hai List; getter c() của kết quả dịch có lại, field a vẫn được giữ. Điều chỉnh các biến coroutine, parser/tree builder, bảo vệ tiêu đề, trường metadata nhà cung cấp TTS và các lớp suy luận theo bản mới. Giữ bộ giải mã gốc cùng fallback nguồn cũ riêng đã ghim mã kiểm chứng. Không coi đây là bản sửa lỗi máy chủ Cộng đồng.

Kiểm tra: toàn bộ nhóm host AI/TTS,36 hợp đồng reflection,12.666 tham chiếu native; đối chiếu25.940 lớp APK đã ký. Morphe áp thật đạt27 phương thức thay thế,2 khai báo native thêm,25.884 lớp stock/117.438 phương thức và56 helper. Tài nguyên và thư viện gốc giữ nguyên, chỉ thêm thư viện tương thích được kiểm chứng. Guard từ chối sai gói/phiên bản/versionCode và phương thức bị sửa.

APK v2/v3 và zipalign đạt; cùng chứng chỉ HaoDH để cài đè.

**Chưa kiểm tra trên điện thoại:** không có kết nối USB trong lần dựng này. APK phát hành thử nghiệm; chưa xác nhận runtime đồng bộ, TTS và mọi nguồn truyện trên1.3.8. Cài đè, không gỡ app để tránh mất dữ liệu.
