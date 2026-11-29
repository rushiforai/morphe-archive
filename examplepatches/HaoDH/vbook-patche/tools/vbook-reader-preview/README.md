# vBook 1.3.1 AI Controls 2 — bản thử nghiệm ARM64

## Đã đóng gói

- Giữ các thay đổi của AI Controls 1 và chữ ký HaoDH hiện có.
- Khi engine biên tập HaoDH đang bật, đưa nội dung gốc vào bộ nhớ trang đọc và phát tín hiệu cập nhật trước khi chờ xử lý AI. Kết quả AI vẫn đi qua luồng hoàn tất vốn có của vBook; không tạo thread hoặc gọi API lần hai.
- Chỉ áp dụng cho hai engine có định danh cố định, không thay luồng các công cụ dịch khác. Không ghi bản xem trước vào cache biên tập của extension hoặc ghi đè nguồn chương.
- Extension 1.5.1 (metadata18): hành động **Chuẩn bị N chương kế tiếp**, số lượng 1–10, mặc định 3. Lấy vị trí đọc native, bỏ mục phân đoạn, chặn ở cuối mục lục, xử lý lần lượt các chương đã tải, dùng lại cache và các hạn mức AI hiện tại. Xem hướng dẫn trong README extension.

## Phạm vi chưa hoàn tất

Hàng đợi AI tự chạy nền, tự chạy khi chuyển chương, tùy chọn chỉ Wi-Fi và cơ chế hủy dành riêng cho hàng đợi **chưa có**. Nút chuẩn bị N chương là thao tác chủ động trong extension, không phải hàng đợi nền.

Đã quan sát được tín hiệu xuất bản bản gốc trên điện thoại với engine giả lập trả lời chậm qua USB. Chưa xác nhận đầy đủ thời gian xuất hiện trên màn hình, giữ đúng đoạn/vị trí khi AI thay bố cục, chuyển chương giữa chừng, lỗi API và tương tác TTS. Người dùng yêu cầu dừng các kiểm tra runtime còn lại để thử sau. Vì vậy đây là prerelease thử nghiệm, không phải bản đã xác nhận ổn định.

Nếu gặp nhảy trang hoặc lỗi thay nội dung, có thể cài lại APK AI Controls 1 cùng chữ ký mà không cần gỡ ứng dụng. Tránh đổi phiên bản khi chưa sao lưu dữ liệu quan trọng. API key và dữ liệu không được nhúng vào APK/ZIP phát hành.

## Cài và cập nhật

1. Cài APK ARM64 mới lên bản HaoDH cùng chữ ký; không gỡ bản đang dùng.
2. Trong vBook, làm mới nguồn HaoDH rồi cập nhật extension lên 1.5.1 / metadata18. ZIP và ID nguồn cố định được giữ nguyên để bảo toàn cấu hình.
3. Mở cài đặt extension từ truyện. Đặt **Số chương kế tiếp cần chuẩn bị** rồi chạy hành động tương ứng. Cần tải sẵn nội dung gốc của các chương đó.

Kho đã công khai. Nguồn cập nhật: https://raw.githubusercontent.com/HaoDH/vbook-patche/main/extensions/plugin.json

## Tái tạo bản xem trước

Tạo thư mục giải mã riêng từ mã AI Controls1, chạy `python patch.py <decoded>`, build bằng Apktool, rồi dùng `artifact.py repack` để chỉ thay hai DEX đã chỉnh. Ký bằng khóa riêng hiện có. `artifact.py verify` đối chiếu các lớp đã biên dịch với nguồn dự kiến và xác nhận tài nguyên/manifest/native libs không đổi.

Các file mô phỏng trong thư mục kiểm thử cục bộ không phải thành phần của APK phát hành. Mã APK phát hành chỉ chứa hai định danh engine thật, không chứa engine USB hoặc endpoint localhost.
