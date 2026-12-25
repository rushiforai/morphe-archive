# Điều hướng và thanh trên — Zalo 261202903 ARM64

Đối chiếu `dexdump` với stock base SHA-256
`2e4b831e4dd9f9e05864298e4c719998a1e4d4c40e0fa8e0e11dd98223223444`.
Tên obfuscated và vị trí dưới đây chỉ nhận diện bằng chứng; không được
dùng làm selector cố định trong mã vá.

- `classes5.dex`: builder `svf.p()` tại `0x418f18` lưu Groups tại
  `0x418f64`, trước Timeline, và gọi `ArrayList.size()` tại `0x418ff8`
  trước `move-result`, `iput` và `indexOf`. Getter static `svf.h()` trả
  đúng loại builder. Trước port, nút lưu gọi tên lớp của APK cũ. Port
  lấy tên từ builder khớp và getter duy nhất trả cùng kiểu để cập nhật
  danh sách trong tiến trình trước khi mở lại màn chính.
- `classes.dex`: đường resume `MainTabView.E5()` có chuỗi đọc pager,
  kiểm null, đọc vị trí và so sánh tại `0x383b20`–`0x383b30`.
- `classes.dex`: menu `MainTabView.o5()` có QR chuyên dụng tại
  `0x382b8c`. QR và thêm bạn có một field dùng chung ở các nhánh khác
  (`0x382996`, `0x3829d4`). Nhận field dùng chung bằng chính ID QR
  thay vì đo ngưỡng vị trí của lệnh. Đường đổi tab `L6()` có đủ ba mốc
  khám phá và tab cá nhân theo fingerprint (`tip.discoverytab`,
  `social_tab_discovery`, `social_tab_me`).

Morphe vẫn đếm một lựa chọn, giữ mặc định cũ và thêm đúng target thử nghiệm.
Fixture cho APK gốc đọc lại binding builder, thứ tự hook so với `size()`,
field menu QR/plus và các đường resume/đổi tab. Chưa chạy fixture trên
APK mới trong CI thường. Nghiệm thu thực tế: đổi thứ tự, ẩn tab, chọn
tab mở đầu và nhấn Back; bật/tắt QR với dấu cộng độc lập trên Tin nhắn
và Danh bạ sau mở lại. Không thay đổi quyền truy cập server.
