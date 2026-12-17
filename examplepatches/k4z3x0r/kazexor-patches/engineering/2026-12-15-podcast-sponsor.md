# Kiểm tra phân đoạn tài trợ podcast

Yêu cầu [#234](https://github.com/k4z3x0r/kazexor-patches/issues/234) áp dụng cho tập Spotify có mã định danh từ phiên phát của chính ứng dụng. Dữ liệu cộng đồng đến từ [SponsorBlock](https://sponsor.ajay.app/). Cảm ơn [Spot SponsorBlock](https://www.spotsponsorblock.org/) về ý tưởng. Phần tích hợp được viết độc lập.

## Điều kiện nghiệm thu

- Mặc định tắt, chỉ hiện khi chọn bản vá. Khi bật, chỉ gửi bốn ký tự đầu của SHA-256 mã tập qua HTTPS. Máy chủ vẫn thấy địa chỉ IP. Không gửi tài khoản, tiêu đề hay lịch sử.
- Chỉ tua khi đúng tập, thời lượng khớp trong hai giây, có quyền tua, đang phát và nằm trong đoạn tài trợ. Không tua nhạc, đoạn lỗi hoặc khoảng ngoài tập. Đổi tập hay tạm dừng phải vô hiệu hóa kết quả cũ.
- Không yêu cầu quyền đọc thông báo toàn máy. Thiếu thông tin hoặc lỗi mạng thì giữ nguyên phát lại.
- Kiểm tra riêng việc tua với tập thật trên thiết bị đã đăng nhập. Thời lượng khớp vẫn có thể có sai lệch vị trí khi nhà phát hành chèn đoạn động.

## Kết quả cục bộ

Chọn **Podcast Sponsor Chapters** trong Morphe. Trong phần âm thanh của Spotify Aurora, bật **Bỏ qua đoạn tài trợ podcast**. Tắt công tắc hoặc dùng chế độ tạm dừng chung để dừng tra cứu. Nếu phiên phát không cung cấp mã tập chuẩn, thời lượng hoặc khả năng tua thì ứng dụng giữ nguyên vị trí.

Gradle đã chạy 40 kiểm thử Spotify, 167 kiểm thử mô-đun patches, kiểm tra API 26 và tạo danh mục 893 bản vá cho 19 ứng dụng. Morphe Desktop 2.7.0 đã áp dụng riêng bản vá cùng các phụ thuộc trên Spotify 9.2.8.2987 bằng chế độ kiểm tra. Không xem kết quả biên dịch là xác nhận tua thành công trên tài khoản thật.

Tệp quản lý phát hành được đối chiếu với hai gói đã tải từ GitHub và cập nhật theo thẻ, mã băm và dung lượng tệp đã công bố. Khi cần quay lui, theo [hướng dẫn của dự án](../docs/CANARY_AND_ROLLBACK.md).

## Kiểm tra phiên phát trên Xiaomi Android 15

Ứng dụng thử nghiệm tách biệt dùng MediaSession và thông báo thật của Android, dữ liệu phản hồi SponsorBlock giả lập, không đăng nhập Spotify. Lần đầu điều kiện so sánh hai thời điểm cập nhật tuyệt đối làm bỏ sót lệnh tua. Đã đổi sang xác nhận lại vị trí mới nhất vẫn nằm trong cùng phân đoạn. Sau sửa, bản nhạc tạo 0 yêu cầu, tập lệch thời lượng không bị tua, tập khớp nhận đúng một lệnh tua tới 20.000 ms. Đã gỡ ứng dụng thử nghiệm. Chưa xác nhận phiên Spotify thực tế cung cấp đủ mã tập và thời lượng trên mọi thiết bị.
