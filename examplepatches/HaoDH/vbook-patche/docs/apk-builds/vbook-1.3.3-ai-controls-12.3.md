# vBook 1.3.3 AI12.3 — ARM64

Bổ sung Premium cục bộ cho trạng thái tài khoản, giao diện người dùng và nhánh chưa đăng nhập. Không thay đổi quyền hoặc hạn mức do máy chủ quản lý.

Giữ toàn bộ AI12.1: hàng đợi trong menu chương, biên tập lại, thống kê/lỗi, lưu bản dịch theo engine, mở bản dịch đã lưu, giữ vị trí đọc, bảo vệ/khôi phục tên chương và sửa TTS lặp tiêu đề. Extension DeepSeek và Local giữ phiên bản hiện tại, không thay API key.

Bao gồm sửa Khám phá của AI12.2: thay riêng thư viện giải mã nguồn ARM64 bằng thư viện từ APK chính thức 1.3.2, kiểm tra SHA256 đầu vào và đầu ra. Giữ nguyên các kiểm tra định dạng/toàn vẹn của bộ giải mã. Đã xác nhận menu và danh sách truyện Truyện CV/[APP] Wikidich trên điện thoại. Không kèm mã ghi nhật ký chẩn đoán.

APK ký v2/v3 và zipalign bằng cùng chứng chỉ HaoDH; đã cài đè thành công, người dùng xác nhận nhận Premium. Chỉ ba phương thức trạng thái cục bộ đổi so với AI12.2. Bản gốc 1.3.3 chính thức không có cổng Play installer như APKPure cũ.

Morphe1.10.2 cập nhật mục Native reader AI (vBook1.3.3), gồm AI/Premium/bộ giải mã tương thích. Đã áp thử:21 phương thức thay thế; đối chiếu25.440 lớp stock/115.029 phương thức;54 helper giống bản dựng; tài nguyên giữ nguyên trừ thư viện giải mã đã kiểm tra. Bộ vá legacy giữ nguyên phạm vi phiên bản cũ.

Giới hạn: chưa thử lại toàn bộ chức năng AI trên điện thoại sau bổ sung Premium; quyền máy chủ và hạn mức API không thay đổi. Morphe có thể dùng khóa ký khác, cần cùng khóa với APK đang cài nếu muốn cài đè.
