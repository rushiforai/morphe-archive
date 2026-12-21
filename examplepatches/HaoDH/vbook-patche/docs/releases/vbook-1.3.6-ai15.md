# vBook1.3.6 AI15 — APK ARM64

Cập nhật từ APK chính thức1.3.6, versionCode40. Giữ các cải tiến QT AI: kiểu xưng hô, dùng khi xuất truyện, lọc name, phóng to bong bóng thoại và quản lý model.

Giữ hàng đợi/menu AI, biên tập và lưu bản dịch, mở chương đã lưu, bảo vệ tên chương, giữ vị trí đọc gần đúng, sửa TTS đọc lặp tiêu đề và tải trước có giới hạn. Giữ Premium cục bộ; quyền máy chủ và hạn mức API không đổi. Không thay extension DeepSeek/Local, API key hay cài đặt hiện có.

Chuyển lại constructor trạng thái tài khoản, các biến khởi tạo vị trí đọc và nhánh xóa bản dịch theo cấu trúc1.3.6. Bộ giải mã nguồn mới của app được giữ nguyên; fallback nguồn cũ đặt ở thư viện riêng đã ghim SHA256. Không có mã chẩn đoán. Chưa xác nhận lỗi Cộng đồng đã hết.

Kiểm tra: toàn bộ nhóm host AI/TTS;32 hợp đồng reflection,11.526 tham chiếu native; đối chiếu25.831 lớp APK. Morphe áp thật đạt27 phương thức thay thế,2 khai báo native thêm và56 helper;25.775 lớp stock/116.419 phương thức và mọi tài nguyên/thư viện gốc được kiểm chứng. Guard từ chối sai gói/phiên bản/versionCode và hàm gốc bị sửa. Kiểm tra gộp D8 từ chối các lớp trùng khác nội dung.

APK ký v2/v3, zipalign đạt và cùng chứng chỉ HaoDH để cài đè.

**Chưa kiểm tra trực tiếp trên điện thoại:** không có kết nối USB trong lần dựng này. Đây là bản APK thử nghiệm; không khẳng định mọi truyện, nguồn hoặc TTS đã hoạt động trên1.3.6. Cài đè, không gỡ app để tránh mất dữ liệu.
