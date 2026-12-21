# vBook1.3.5 AI14 — APK ARM64

Cập nhật từ APK chính thức1.3.5, versionCode38; giữ dịch QT AI trên máy, nhập/xuất nhiều khóa API và xem trước skin của bản gốc.

Giữ hàng đợi/menu AI, biên tập và lưu bản dịch, mở chương đã lưu, bảo vệ tên chương, giữ vị trí đọc gần đúng, sửa TTS đọc lặp tiêu đề và tải trước có giới hạn. Giữ Premium cục bộ; quyền máy chủ và hạn mức API không đổi. Không cần cài lại extension DeepSeek/Local hay nhập lại khóa chỉ vì cập nhật APK.

Bộ giải mã mới của app được giữ nguyên; bổ sung fallback tương thích nguồn cũ khi bộ giải mã chính trả null. Không chứa nhật ký chẩn đoán. Chưa xác nhận lỗi Cộng đồng đã được giải quyết.

Đã kiểm tra: toàn bộ nhóm host AI/TTS;32 hợp đồng reflection và11.629 tham chiếu native; đối chiếu25.768 lớp APK; Morphe áp thật đạt27 hàm thay thế,2 khai báo native bổ sung và56 helper. Giữ nguyên tài nguyên và thư viện gốc, chỉ thêm thư viện tương thích đã ghim mã kiểm chứng. Guard từ chối sai phiên bản/gói/versionCode và hàm gốc bị sửa.

APK ký v2/v3 và zipalign đạt, cùng chứng chỉ HaoDH để cài đè.

**Chưa kiểm tra trực tiếp trên điện thoại:** hiện không có thiết bị USB kết nối. Bản APK này được phát hành thử nghiệm; không khẳng định mọi nguồn, TTS hoặc Cộng đồng đã hoạt động trên1.3.5. Không gỡ app khi cập nhật để tránh mất dữ liệu.
