# vBook1.3.3 AI12.4 — tải trước TTS

TTS hệ thống: xếp trước tối đa ba đoạn sau đoạn hiện tại, thay vì một đoạn. Giữ cơ chế chống xếp trùng, kiểm tra phiên phát, dừng/đổi giọng và khoảng nghỉ đoạn theo cài đặt hiện có.

TTS qua extension: nguồn quảng bá hỗ trợ tải trước được dùng bộ đệm3–6 đoạn; nguồn trả0 hoặc âm vẫn tắt tải trước. Giữ chế độ tuần tự/song song của nguồn và khóa cache âm thanh gốc. Không tự ép nguồn không hỗ trợ.

Chuẩn bị chương kế từ20% tiến độ nghe thay vì70%, qua luồng tải văn bản/chuẩn bị âm thanh có sẵn của app. Giữ giới hạn một chương kế, cờ chỉ chạy một lần, kiểm tra cuối truyện và luồng hủy/cache gốc. Việc chuẩn bị âm thanh chương kế phụ thuộc khả năng của bộ TTS. Không tự bật hàng đợi biên tập AI hay thay đổi hạn mức dịch.

Giữ Premium cục bộ, sửa Khám phá, hàng đợi/menu AI, lưu bản dịch, bảo vệ tên chương và sửa TTS đọc lặp tiêu đề từ AI12.3. Không đổi extension hoặc API key. Cùng chứng chỉ HaoDH để cài đè.

Kiểm tra:10 ca chính sách bộ đệm, kiểm tra tích hợp bộ đệm/chuẩn bị chương kế, toàn bộ nhóm host AI/TTS đạt;8.871 tham chiếu native không thiếu,31 hợp đồng reflection đạt. APK v2/v3 và zipalign đạt; đối chiếu25.360 lớp trong ba DEX thay đổi. Bộ Morphe áp thật:25 phương thức thay thế,25.440 lớp stock/115.029 phương thức kiểm chứng,55 helper giống bản dựng. Manifest/tài nguyên giữ nguyên; vẫn giữ thư viện giải mã tương thích đã xác nhận ở AI12.2.

Giới hạn: bộ đệm giúp giảm chờ, không bảo đảm âm thanh liền mạch khi mạng hoặc dịch vụ TTS quá chậm. Chưa đo khoảng gián đoạn âm thanh thực tế trên điện thoại. Bỏ qua đoạn/chương đã chuẩn bị có thể vẫn tiêu tốn lượt TTS của nhà cung cấp. Khoảng nghỉ chủ động trong cài đặt không bị xóa.

Đã cài đè AI12.4 lên AI12.3 bằng USB và mở lại app thành công. Chưa đo độ liền mạch âm thanh sau cập nhật.
