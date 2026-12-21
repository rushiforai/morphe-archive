# vBook1.3.7 AI16 — APK ARM64

Cập nhật từ APK chính thức1.3.7, versionCode41. Giữ sửa lỗi ebook/sách đã tải, đồng bộ KOReader và giữa các thiết bị khi đọc/nghe, tùy chọn chuyển tới vị trí mới hơn và báo lỗi TTS của bản gốc.

Giữ Premium cục bộ, hàng đợi/menu AI, biên tập và lưu chương, bảo vệ tên chương, giữ vị trí đọc gần đúng, chống TTS lặp tiêu đề và tải trước có giới hạn. Không thay quyền máy chủ, hạn mức nhà cung cấp, extension hay API key.

Cập nhật các kiểu dữ liệu chương và getter đã bị bỏ trong1.3.7 để việc lưu/hiển thị bản biên tập dùng đúng cấu trúc native. Điều chỉnh các biến coroutine, parser HTML, menu và chữ ký hàm tải trước TTS theo bản mới. Giữ bộ giải mã gốc cùng fallback nguồn cũ riêng đã ghim mã kiểm chứng. Không coi đây là bản sửa lỗi máy chủ Cộng đồng.

Kiểm tra: toàn bộ nhóm host AI/TTS,36 hợp đồng reflection,11.036 tham chiếu native; đối chiếu25.988 lớp APK đã ký. Morphe áp thật đạt27 phương thức thay thế,2 khai báo native thêm,25.932 lớp stock/117.231 phương thức và56 helper. Tài nguyên và thư viện gốc giữ nguyên, chỉ thêm thư viện tương thích được kiểm chứng. Guard từ chối sai gói/phiên bản/versionCode và phương thức bị sửa.

APK v2/v3 và zipalign đạt; cùng chứng chỉ HaoDH để cài đè.

**Chưa kiểm tra trên điện thoại:** không có kết nối USB trong lần dựng này. APK phát hành thử nghiệm; chưa xác nhận runtime đồng bộ, TTS và mọi nguồn truyện trên1.3.7. Cài đè, không gỡ app để tránh mất dữ liệu.
