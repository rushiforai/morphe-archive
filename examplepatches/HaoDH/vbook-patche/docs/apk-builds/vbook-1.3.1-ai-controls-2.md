vBook 1.3.1 AI Controls 2 — ARM64 thử nghiệm, kèm extension biên tập 1.5.1 (metadata18).

- Xem trước nội dung gốc trong khi luồng AI hiện tại đang xử lý, chỉ áp dụng cho engine biên tập HaoDH. Kết quả sau đó vẫn dùng luồng cập nhật sẵn có của vBook, không thêm lượt gọi AI riêng.
- Thêm “Chuẩn bị N chương kế tiếp” trong extension: 1–10 chương, mặc định3; xử lý lần lượt từ vị trí đọc, chỉ dùng chương đã tải, tận dụng cache và hạn mức hiện tại.
- Giữ chữ ký APK và URL/ID extension cũ. Có thể cài đè bản HaoDH cùng chữ ký; không cần gỡ ứng dụng. Cập nhật extension riêng trong vBook từ nguồn HaoDH đã công khai.

Đây là prerelease. Đã thấy tín hiệu xuất bản bản gốc trên điện thoại bằng giả lập USB, nhưng các kiểm tra giữ vị trí, chuyển chương giữa chừng, lỗi API và TTS được hoãn theo yêu cầu người dùng. Không xác nhận các hành vi này đã ổn định.

Chưa gồm hàng đợi AI tự chạy nền hoặc tùy chọn Wi-Fi/hủy riêng. Hành động chuẩn bị N chương là thao tác chủ động. APK không chứa extension hay API key; tải và cập nhật ZIP riêng.

62 kiểm thử extension đạt trước khi đóng gói. Kiểm tra build/chữ ký và cấu trúc gói được thực hiện để xuất bản; không tiếp tục kiểm thử runtime trong đợt này.
