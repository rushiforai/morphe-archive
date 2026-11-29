vBook 1.3.1 AI Controls 3 — ARM64 thử nghiệm.

Đã bổ sung:
- Hàng đợi tự chuẩn bị 3 hoặc 5 chương tiếp, một worker, giới hạn ở cuối truyện; bật/tắt trong nút “Hàng đợi AI”. Mặc định tắt trên cài đặt mới.
- Chỉ Wi-Fi, tạm dừng, tiếp tục, hủy và trạng thái chờ mạng. Yêu cầu đã gửi có thể hoàn tất; dừng áp dụng cho công việc tiếp theo.
- Chặn luồng preload gốc tự gọi AI ngoài chương đang đọc, để việc chuẩn bị chương do hàng đợi kiểm soát.
- Khóa chống gọi trùng giữa hàng đợi và trang đọc, dùng chung cache; cần extension Biên tập1.6.0 hoặc Local AI1.0.2.
- Guard đổi truyện/model/profile, giữ bản gốc khi AI lỗi và thông báo thử lại.

Đã kiểm tra trên điện thoại bằng truyện/máy chủ USB giả lập: hàng đợi ba chương tuần tự, cache dùng lại, Wi-Fi, tạm dừng/tiếp tục, điều khiển hủy, mở chương đang chuẩn bị chỉ phát sinh một yêu cầu API, giới hạn cuối truyện, khởi động/dừng TTS. 66 kiểm thử extension chính,20 kiểm thử Local AI và các kiểm thử helper đạt.

**Còn hạn chế đã biết: giữ vị trí đọc khi AI thay bố cục CHƯA hoàn tất.** Phép thử vẫn có trường hợp nhảy về đầu chương dù đã tính được vị trí mới. Không coi bản này là đã sửa xong mục đó. Việc giữ bản gốc khi lỗi đã có mã xử lý, chưa hoàn thành phép thử lỗi API trên điện thoại trong đợt này. Không gọi dịch vụ AI trả phí trong các phép thử API USB.

Cài APK lên bản HaoDH cùng chữ ký, không cần gỡ ứng dụng. Cập nhật riêng extension từ nguồn HaoDH có sẵn trong vBook: Biên tập1.6.0 (metadata19), Local AI1.0.2 (metadata3). URL và định danh nguồn được giữ nguyên để bảo toàn cấu hình.

Hạn mức token/lượt là kiểm tra cục bộ trước mỗi yêu cầu, không phải trần hóa đơn tuyệt đối. Hai chương khác nhau ở foreground/background có thể đang xử lý đồng thời; khóa mới ngăn trùng cùng chương/cache-key. Chương có ảnh có thể không khớp hoàn toàn cache với phần chuẩn bị nền và cần biên tập thêm khi mở.
