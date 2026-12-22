# Locket 2.6.0 (684) — hoàn tác thay đổi cửa sổ

Bản thử trên nền 969da654. MPP cục bộ có SHA-256 `d638def790f4de82e0daf399a9301ea546be774fbeb5bc70bc6fc009222f665d`. Giữ nguyên các tài sản phát hành.

## Lỗi tái hiện

- Khi tắt công tắc riêng tư, cờ SECURE do tiện ích thêm vẫn tồn tại. Khi không bật giữ sáng, tiện ích lại xóa cả cờ KEEP_SCREEN_ON mà ứng dụng gốc đã đặt.
- Khi tạm dừng, màu thanh hệ thống và chế độ màn hình chưa được trả về giá trị ban đầu. Cỡ chữ chỉ được áp dụng lúc tiếp tục hoạt động. Ba kiểm thử Robolectric đầu tiên thất bại trước khi sửa.
- Khi bật bảo vệ thông báo, mã cũ thay cả mức SECRET bằng PRIVATE. Kiểm thử thất bại với giá trị mong đợi -1, thực tế 0. Chỉ chuyển PUBLIC thành PRIVATE và giữ nguyên mức bảo vệ cao hơn.
- Sau bản sửa đầu tiên, máy ảo cho thấy hộp thoại cài đặt toàn màn hình không nhận cờ của cửa sổ bên dưới. Đã áp dụng tùy chọn riêng cho cửa sổ hộp thoại.

## Xác minh

- Năm kiểm thử Robolectric API 35 đạt. Bao gồm cửa sổ có cờ từ trước, hộp thoại độc lập, tạm dừng rồi bật lại, thay đổi màu do ứng dụng thực hiện, cỡ chữ và mức bảo vệ thông báo.
- Tổng JUnit có 32 bài patches, 15 bài Locket và 700 bài Zalo, không lỗi hoặc bỏ qua. Gradle buildAndroid và checkAndroidApi đạt. Morphe đối chiếu đúng 48 tên mặc định, không có dòng lỗi hoặc cảnh báo. APK thử được căn chỉnh và xác minh chữ ký v3.
- Máy ảo API 35 x86_64 có hỗ trợ ARM64. Khởi động nguội 2786 ms, giữ cùng PID qua sáu lần lấy mẫu cách nhau 5 giây. Trang cài đặt mở trong 882 ms. Đây là số đo đơn lẻ.
- Không xác nhận tần số quét vật lý, hiển thị màu trên mọi thiết bị, thông báo đẩy từ máy chủ hoặc thao tác cần tài khoản. Kiểm tra nguồn gốc nghiêm ngặt vẫn chặn xuất bản.
- UI Automator nhấn lần lượt hai công tắc. Đối chiếu dumpsys window windows với hai cửa sổ LocketSettingsActivity cho thấy SECURE hiện trên 0 → 2 → 0 cửa sổ, KEEP_SCREEN_ON cũng hiện trên 0 → 2 → 0 cửa sổ. Đã đối chiếu SHA-256 trước khi gỡ APK thử và tắt máy ảo riêng.
