# vBook 1.3.2 AI11.1 — sửa TTS đọc lặp tên chương

Sửa nhánh TTS lấy bản dịch đã lưu: app trước đây thêm tiêu đề vào nội dung vốn đã chứa tiêu đề do extension giữ lại. Chỉ loại các dòng tiêu đề trùng hoàn toàn ở đầu nội dung trước khi ghép cho TTS (chuẩn hóa Unicode, chữ hoa/thường và khoảng trắng). Giữ câu văn, tên chương khác và tiêu đề nằm giữa nội dung. Không sửa kho chương, tên chương trong mục lục, trang đọc hay cấu hình extension.

APK ARM64 ký cùng chứng chỉ bản AI11 để cài đè. Morphe 1.5.1 cập nhật mục Native reader AI (vBook 1.3.2); các mục phiên bản cũ giữ nguyên. Extension DeepSeek 1.7.2 không đổi.

Kiểm tra: tái hiện lỗi bằng test trước sửa, 8 ca TTS sau sửa và toàn bộ nhóm host AI11 đạt; 8.622 tham chiếu native không thiếu, 24 hợp đồng reflection đạt. APK ký v2/v3, zipalign và đối chiếu toàn bộ 16.723 lớp trong DEX thay đổi đạt; tài nguyên/manifest/native libs giữ nguyên. Morphe áp thật đạt: 18 phương thức thay thế, 25.149 lớp stock/113.879 phương thức kiểm chứng, 52 helper trùng bản dựng. Chưa kiểm tra trên điện thoại; người dùng tự kiểm tra như đã thống nhất.
