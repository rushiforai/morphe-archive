# vBook 1.3.1 — AI Controls 5 (ARM64)

Đã tích hợp Hàng đợi AI vào menu ⋮ của chương đang đọc, ngay dưới Cài đặt đọc truyện. Bỏ nút nổi và hộp thoại Android riêng.

Các điều khiển dùng chính thành phần Compose của app: màu nền/chữ, kiểu chữ, bo góc và dấu chọn theo giao diện hiện tại. Có Quay lại, trạng thái, bật/tắt tự chuẩn bị, chọn 3/5 chương, chỉ Wi-Fi, tạm dừng/tiếp tục và hủy hàng đợi. Chọn số chương khi đang tắt chỉ lưu lựa chọn; không tự bắt đầu gọi AI. Chạm dòng trạng thái để cập nhật.

Giữ nguyên khóa API, extension và cache. Extension vẫn là Biên tập 1.6.0 / Local 1.0.2; không cần cài lại. APK cùng chứng chỉ HaoDH, cài đè bản cùng chữ ký.

Đã kiểm tra trên điện thoại: mục mới trong menu chương, mở submenu, chọn số chương/Wi-Fi, tạm dừng/tiếp tục, quay lại menu cũ và không còn nút nổi. Đã khôi phục thiết lập sau thử nghiệm. 21 kiểm thử hành động UI, một kiểm thử hồi quy bật hàng đợi sau khi đổi lựa chọn lúc tắt, và bộ fixture preload gốc đều đạt. Đối chiếu bản sau ký: chỉ classes.dex/classes3.dex thay đổi; tài nguyên, manifest và thư viện ARM64 giữ nguyên.

Giới hạn: trạng thái cập nhật khi mở menu, bấm điều khiển hoặc chạm dòng trạng thái; chưa đổi sang giao diện sáng trên điện thoại người dùng để thử riêng. Các giới hạn căn vị trí theo cụm từ/khởi tạo bố cục của AI Controls4 vẫn giữ nguyên. Không thử gọi AI trả phí trong thao tác kiểm tra điều khiển.
