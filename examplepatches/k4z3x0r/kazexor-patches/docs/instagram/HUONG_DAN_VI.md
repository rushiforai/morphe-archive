# Hướng dẫn sử dụng Instagram X0R (100% Tiếng Việt • 100% Non-Root)

**Instagram X0R** là bộ **97 bản vá mô-đun** (`93` mặc định + `4` mở rộng) dành cho **Instagram (`457.0.0.55.73`)** trong **KazeXor Patches** — chạy mượt trên mọi máy Android thường (Android 9–15+), **không cần Root, Magisk, KernelSU hay LSPosed**.

## 1. Cài đặt qua Morphe Manager

1. Mở **Morphe Manager → Sources → `+`** và thêm nguồn:
   ```text
   https://github.com/K4Z3X0R/kazexor-patches
   ```
2. Tải tệp cài đặt gốc **Instagram `457.0.0.55.73`** (`arm64-v8a` `.xapk` / `.apkm` chính chủ Meta).
3. Chọn bản vá **Instagram** (93 bản vá mặc định đã được chọn sẵn, hoặc bật thêm 4 tùy chọn mở rộng: *Nhân bản cài song song*, *Chặn CH Play tự cập nhật đè*, *Đổi tên ứng dụng*, *Hỗ trợ microG*).
4. Tại mục **Settings menu**, chọn ngôn ngữ mặc định **Tiếng Việt (`vi`)** (có thể đổi trực tiếp `VI / EN / AUTO` bất cứ lúc nào trong app).
5. Nhấn **Patch** và cài đặt bình thường.

## 2. 5 cách mở Trung tâm điều khiển `Instagram X0R`

- **Nhấn giữ logo Instagram ở thanh đầu Trang chủ**: Mở nhanh `Instagram X0R` ngay từ đầu bảng tin mà không cần bật nút nổi.
- **Nút nổi `⚙ X0R` góc trên phải**: Hiện ngay trên cả màn hình đăng nhập lẫn Trang chủ (có thể tắt nếu thích giao diện tối giản).
- **Biểu ngữ `⚙ Instagram X0R • Cài đặt nâng cao`**: Nằm ngay trong màn hình Cài đặt gốc của Instagram.
- **Lối tắt màn hình chính**: Nhấn giữ biểu tượng Instagram → **Cài đặt Instagram X0R**.
- **Deep link trực tiếp**: Mở đường dẫn `zaxor-instagram://settings` (đã tích hợp vượt splash khởi động lạnh `Ig4aAppComponentFactory`).

## 3. Tính năng nổi bật

- **Chế độ Ẩn danh (Ghost Mode) & Chống bấm nhầm**: Xem Tin, Livestream (chặn heartbeat phía máy khách), ảnh nhanh (Instants) và ảnh/video tự hủy (KeepInChat xem lại không giới hạn, tự khôi phục cache đĩa) ẩn danh; ẩn Đã xem tin nhắn (vẫn tự xóa chấm chưa đọc trên máy bạn + tùy chọn tự đánh dấu đã xem chỉ cho đoạn chat vừa trả lời), ẩn Đang nhập tin, ẩn Đang hoạt động 1 chiều (`ACTIVE → IDLE` vẫn thấy chấm xanh người khác), chặn phát hiện chụp/quay màn hình, làm sạch mã theo dõi link chia sẻ (`igsh`/`utm_*` + mã 4 ký tự xoay vòng IG 450+), đổi tên miền nhúng (`kkinstagram.com`, bỏ qua đường dẫn đăng nhập/bảo mật), mở liên kết trình duyệt ngoài ngay từ `BrowserLite`, **hỏi xác nhận trước khi Thích / Theo dõi / Gọi điện**, **không lưu lịch sử tìm kiếm gần đây** và **tắt chạm đúp thả tim**.
- **Khóa PIN PBKDF2, Sinh trắc học mạnh (tùy chọn) & Proxy riêng**: Đặt mã PIN bảo vệ cả Instagram lẫn bảng điều khiển `Instagram X0R` (băm `PBKDF2WithHmacSHA256` 100.000 vòng + khóa tạm lưu bền vững sau 5 lần nhập sai + tùy chọn bật **Sinh trắc học mạnh `BIOMETRIC_STRONG`** tắt mặc định + giữ bảo vệ cả trong Safe Mode + cờ `FLAG_SECURE` che đa nhiệm) và cấu hình máy chủ Proxy `HTTP` / `SOCKS5` riêng ngay trong mục **Khóa PIN, Khiên đa nhiệm & Proxy**.
- **Sạch quảng cáo & Meta AI**: Lọc quảng cáo Bảng tin, Reels, Tin, Khám phá, **quảng cáo & thẻ tài trợ trong khung Bình luận**, bài gợi ý, hợp tác trả phí, nút/thẻ Meta AI (kể cả nút thanh đầu Trang chủ & hộp thoại gợi ý), nhãn **"Made with Edits"** (`BASEL_*`), nút **Repost**, gợi ý tài khoản trong hộp thư & tìm kiếm DM và hộp thoại ép bật thông báo.
- **Tập trung, Reels & Stories**: Bảng tin chỉ người theo dõi, ẩn Home/Explore (sạch không xoay vòng vô hạn)/Stories/Bình luận/Lượt thích/Khay Ghi chú/Nổi bật trang cá nhân, **chặn vuốt sang Camera tạo bài từ Trang chủ (`Stop swipe to create`)**, chặn Reels hoàn toàn hoặc chặn vuốt vô tận, **tắt tự phát video (chạm để phát, phân biệt chạm vs cuộn)**, **tắt lặp lại video**, **bật sẵn âm thanh khi mở Reels/Tin**, **giữ Tin không tự chuyển trang**, **xem thẻ `@N` tài khoản ẩn được nhắc trong Tin**, **Cổng tỉnh táo** (nhắc nghỉ sau hạn mức ngày, tạm nghỉ 15 phút) và **Khóa tập trung 24 giờ**.
- **Tải HD, Ghi âm DM & Sáng tạo**: Tải ảnh/video/carousel/Reels/Tin độ phân giải cao (kể cả bài đăng người khác) về thư viện qua `MediaStore` (`Pictures/Instagram X0R`, `Movies/Instagram X0R`), **tải tin nhắn thoại DM về `Music/Instagram X0R` & lưu ảnh/video chat**, nhấn giữ ảnh đại diện để xem trước & tải HD an toàn bộ nhớ, gửi link sang trình tải ngoài, nén ảnh tải lên chất lượng 100%, **xóa sạch EXIF & tọa độ GPS khi tải ảnh lên** (cả `ExifInterface` lẫn luồng JPEG chuẩn ITU-T T.81 + cắt trailer sau `EOI`), sửa lỗi mất chú thích nháp và theo dõi người hủy theo dõi hoàn toàn cục bộ không gọi thêm API (kèm nút **Xóa toàn bộ kho cục bộ**).
- **Giao diện AMOLED, Tiện nghi & Hiển thị**: **Hiển thị trạng thái "Theo dõi bạn / Theo dõi lẫn nhau / Không theo dõi bạn" ngay cạnh tên trên trang cá nhân người khác**, nền đen tuyền `#000000` (cả XML `X0rAmoledOverlay`, Compose và `NoteBubbleView`), bảng màu nhấn (`ColorData`), thanh tab Liquid Glass, ẩn/chọn tab mở mặc định, **ẩn nút Threads trên trang cá nhân**, **cho phép xoay ngang & chia đôi màn hình**, **tắt rung phản hồi**, **nhấn Back 2 lần để thoát** (tự nhận biết Fragment back-stack), tắt HDR chói mắt (ép SDR), khóa tần số quét cao, đổi chữ tiêu đề Trang chủ (`TextMark`) và lọc ánh sáng xanh ban đêm.
- **An toàn, Thống kê & Sao lưu**: Công tắc **Tạm dừng toàn bộ bản vá (`Master Pause`)**, chế độ **CrashGuard Safe Mode**, **bộ đếm phiên trực tiếp** (quảng cáo/tracker/ẩn danh/link/media đã xử lý — 100% cục bộ), trình dọn cache chạy nền, và **Sao lưu / Khôi phục JSON** (tự động loại bỏ mã PIN, sinh trắc học, grace timer và cấu hình Proxy).
