vBook 1.3.1 AI Controls ARM64 (thử nghiệm) và extension 1.5.0.

- Cổng biên tập Việt→Việt chỉ áp dụng cho hai extension HaoDH; đích qaa cũ vẫn tương thích.
- Extension: thống kê token do API báo, giới hạn lượt/token theo ngày trên máy, khóa nguồn trả phí mặc định, biên tập lại một chương giữ cache cũ khi lỗi. Muốn dùng DeepSeek cần bật “Cho phép nguồn có thể tính phí”; fallback bật riêng.
- APK dùng chữ ký HaoDH cũ, có thể cập nhật bản cùng chữ ký. Extension phải cập nhật riêng.
- 60 kiểm thử extension, kiểm thử nhánh helper, build/giải mã lại và đối chiếu 17.045 lớp, chữ ký v2/v3 và zipalign đạt. Chưa thử trên điện thoại hoặc gọi API thật.
- Chưa có hiển thị bản gốc trước rồi tự thay AI hay hàng đợi AI chương kế tiếp. A–B thủ công giữ nguyên.
- Kho riêng tư: cần đăng nhập GitHub để tải. Nguồn raw riêng tư không hỗ trợ tự cập nhật trong vBook khi không xác thực.

Hạn mức token là kiểm tra cục bộ trước từng lượt, không phải trần hóa đơn; lượt đơn hoặc gọi đồng thời có thể vượt. Thiếu usage được báo chưa rõ và chặn lượt sau nếu đã bật hạn mức token.
