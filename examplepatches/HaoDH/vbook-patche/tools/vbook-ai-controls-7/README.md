# vBook 1.3.1 — AI Controls7 (ARM64)

## Menu chương

- **Biên tập lại chương này**: chụp đúng chương/model/văn phong, hiển thị xác nhận chi phí trước khi gọi AI. Bỏ cache của đúng chương qua khóa biên tập chung; giữ bản cũ nếu lỗi. Khi đã bắt đầu, đóng menu không hủy yêu cầu API đang chạy. Đổi chương/model trước lúc bắt đầu sẽ hủy thao tác; kết quả muộn không thay trang đang đọc khác.
- **Lỗi / thống kê AI**: xem trạng thái hàng đợi/lưu chương, lỗi gần nhất đã lược bỏ dữ liệu nhạy cảm, token và lượt gọi đã ghi. Không gọi API. Thống kê chi tiết vẫn ở extension; Local chưa ghi token và không báo số 0 giả.
- Thành phần menu dùng giao diện gốc của app. Trên APK7, ẩn hành động/ô số chương biên tập lại trùng trong extension; APK cũ giữ tương thích.

## Lưu chương và biểu tượng dịch

Đường tải dịch gốc của app ghi DbContent theo engine, đã có dữ liệu để hiển thị biểu tượng dịch. AI7 giữ luồng đó. Đọc và biên tập bằng extension trước đây chỉ điền cache extension; nay kết quả từ trình đọc, hàng đợi và nút biên tập lại cũng được ghi vào kho chương của app.

Giữ nguyên raw/bản gốc và bản của engine khác. Chỉ xác nhận lưu thành công sau khi đọc lại dữ liệu; không tạo chương dịch rỗng nếu chưa có bản gốc. Đọc kho chương trên worker, trả kết quả về đúng bộ điều phối của coroutine; không chặn giao diện. Ghi sau bước xóa cache gốc của app để tránh bị bước đó xóa ngược bản mới.

Bản AI7 tạo thêm dấu nguồn theo model/văn phong/cấu hình để tránh dùng lại nhầm kết quả. Đổi prompt/cấu hình tăng phiên bản lưu cục bộ. Khi app tải dịch mới đè vào slot engine, bản tải mới được ưu tiên. Chức năng xóa bản dịch của app cũng xóa các biến thể AI7 tương ứng. Bản tải cũ chưa có dấu nguồn vẫn theo cách chọn engine của app; không thể suy ra model đã tạo các bản đó.

Nếu ổ đầy hoặc ghi thất bại, giữ cache extension và không báo đã tải bản dịch mới. Biểu tượng dịch theo engine do app đang chọn và trạng thái kho chương; có thể cần mở lại mục lục để giao diện lấy trạng thái mới.

## Cập nhật

Cài đè APK cùng chứng chỉ HaoDH, giữ package/versionName1.3.1/versionCode33. Cập nhật DeepSeek **1.7.0 (metadata22)** hoặc Local **1.1.0 (metadata6)** từ nguồn cố định trong vBook; không gỡ extension:

https://raw.githubusercontent.com/HaoDH/vbook-patche/main/extensions/plugin.json

## Morphe 1.4.0

Nguồn https://github.com/HaoDH/vbook-patche có thêm **Native reader AI**, dành cho APK gốc vBook1.3.1 ARM64/code33. Hai bản vá cũ được giữ nguyên phạm vi phiên bản cũ. Bản vá AI mới không sửa quyền tài khoản hoặc giấy phép.

Trong Morphe làm mới nguồn, chọn APK gốc phù hợp và chọn **Native reader AI**. Không dùng APK đã vá làm đầu vào. Chứng chỉ của Morphe phải khớp bản đang cài để cài đè; APK build sẵn tiếp tục dùng chứng chỉ HaoDH cũ.

Morphe kiểm tra metadata, xung đột helper và SHA256 của17 phương thức gốc trước khi sửa. Đã vá bằng patcher thật trên máy tính: đối chiếu toàn bộ25.209 lớp gốc,116.444 phương thức,41 helper và giữ nguyên tài nguyên. Không mở giao diện Manager trên điện thoại để thử.

## Kiểm tra và giới hạn

87 kiểm thử extension mô phỏng; các fixture Java về menu xác nhận, đổi chương/model, lưu/đọc lại, giữ raw, lỗi ghi và đua coroutine;38 kiểm tra cấu trúc tích hợp. APK ký v2/v3, zipalign, cùng chứng chỉ cũ; chỉ classes.dex/classes3.dex thay đổi. Đối chiếu toàn bộ17.085 lớp của hai DEX sau ký.

Theo yêu cầu, không thử trên điện thoại và không gọi API thật. Chưa xác nhận trực tiếp biểu tượng/màn hình mới trên thiết bị. Ánh xạ vị trí vẫn gần đúng khi AI viết lại toàn bộ câu chữ; hạn mức token cục bộ không phải hạn mức hóa đơn.

## Nguồn và dựng lại

`build.py` nhận cây AI6 đúng SHA, dựng helper và áp delta có kiểm tra; `check.py`, `source-check.py`, `verify.py` kiểm tra riêng. Tham số giống bản AI6. Thư mục `morphe/` có công cụ đóng gói từ APK đã kiểm tra, giữ17 phương thức allowlist và cả JVM/Android DEX cho patch loader; build.ps1 nhận Java/Morphe/Android/Python/stock/legacy/output làm tham số. Mã patch Java và payload dùng Gradle nằm trong patches/src/main/java và patches/src/main/resources/ai7. Không chứa khóa ký hoặc thông tin tài khoản.
