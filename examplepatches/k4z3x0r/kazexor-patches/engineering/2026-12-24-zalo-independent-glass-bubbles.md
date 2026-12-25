# Tách kính bong bóng khỏi dock — Zalo

Issue #404 báo tắt dock là mất cả kính bong bóng. Hai đường vẽ (drawable
và canvas) từng đọc chung cờ dock; Hub cũng đưa dòng bong bóng vào nhóm
ẩn khi tắt dock. Giờ hai đường vẽ dùng cùng cờ riêng của bong bóng, vẫn
tôn trọng tạm dừng toàn bộ, và dòng cài đặt chỉ phụ thuộc vào việc vá màn
chat đã được chọn. Chỉ đọc tùy chọn khi hook màn chat thực sự đã chạy;
tùy chọn được import không tự kích hoạt đường vẽ khi thiếu hook.

Nghiệm thu: giữ dock tắt, mở lại chat thường và chat nổi; bật/tắt kính bong
bóng trên hình nền và nền tối. Bật chỉ làm mờ nền bong bóng; tắt/nhấn tạm
dừng phải phục hồi drawable gốc. Kiểm cả tin gửi lẫn tin nhận và xác nhận
dock không đổi. Test mô phỏng kiểm cache, hook attach muộn và phục hồi
drawable; không thay thế kiểm tra trên APK đã vá.

Đây là sửa logic trên bản đã hỗ trợ, không phải thêm đích `261202903`.
Port mới vẫn cần xác minh riêng điểm vẽ chat, thanh tìm kiếm, cài đặt, dock
và menu; không coi một điểm hook khớp là cả suite đã tương thích.
