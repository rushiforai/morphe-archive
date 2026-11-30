# vBook 1.3.1 — AI Controls 6 (ARM64)

Phạm vi: bước 1–2 đã duyệt — đồng nhất điều khiển app/extension và hoàn thiện cơ chế đọc/hàng đợi. Không thêm nút biên tập lại chương vào app và chưa chuyển bộ tính năng này sang Morphe.

## Thay đổi

- App là nơi chọn model. Cầu nối `__native_translate_model` đọc lựa chọn gốc theo truyện/engine và bỏ qua thiết lập `translate_model` cũ trong extension; không xóa khóa hay cấu hình cũ.
- Cầu nối phiên bản AI Controls6 cho extension biết đã có hàng đợi gốc, để ẩn thao tác/số chương chuẩn bị thủ công trùng lặp. A–B đã bỏ; tải khoảng chương dùng chức năng tải theo mô hình dịch của vBook.
- Trạng thái hàng đợi cập nhật theo sự kiện, gộp cập nhật trên luồng giao diện. Đóng menu thì bỏ theo dõi; tác vụ cũ/hủy không ghi đè trạng thái tác vụ mới.
- Lúc khởi tạo trình đọc, sau khi có metadata và chương, có thể dựng bản gốc với vị trí đã lưu trước khi đợi AI. Khi AI xong, giữ vị trí đang đọc thay vì áp lại vị trí khởi tạo.
- Ánh xạ dùng câu/cụm duy nhất còn khớp khi thay đổi khoảng trắng/ngắt dòng; nội suy trong vùng có mốc xác thực. Đầu/cuối chương được giữ tại đầu/cuối kết quả. Không ép AI giữ số đoạn hoặc ngắt dòng sai.
- Giữ cơ chế chặn kết quả chương cũ khi chuyển chương nhanh và giữ bản gốc khi API lỗi.
- Extension DeepSeek 1.6.2 / metadata21 hiển thị model đang cấu hình, dọn hướng dẫn lỗi thời. Local1.0.4 / metadata5 dọn thông báo A–B còn sót. Giữ nguyên định danh, khóa và chữ ký cache.

## Cập nhật

Cài APK ARM64 này đè lên bản HaoDH cùng chứng chỉ. Package `com.vbook.android`, versionName1.3.1/versionCode33 được giữ nguyên. Cập nhật extension từ nguồn cố định trong vBook, không gỡ extension:

https://raw.githubusercontent.com/HaoDH/vbook-patche/main/extensions/plugin.json

Chọn model trong cài đặt dịch của app rồi mở lại cấu hình extension. Hàng đợi vẫn mặc định tắt; nguồn có thể tính phí và dự phòng không tự bật khi cập nhật.

## Kiểm tra và giới hạn

Theo yêu cầu người dùng, **không kiểm tra trên điện thoại**. Đã chạy kiểm thử Java trên máy tính (vị trí, vòng đời trạng thái, tác vụ cũ, thao tác menu, bật lại hàng đợi và preload), 83 kiểm thử extension mô phỏng, 31 kiểm tra cấu trúc tích hợp. Không gọi API thật hay đọc khóa API người dùng.

APK sau ký được giải mã và đối chiếu toàn bộ 17.066 lớp của hai DEX có thay đổi; chỉ `classes.dex` và `classes3.dex` khác APK gốc. Manifest, tài nguyên, DEX khác và thư viện ARM64 giữ nguyên. Chữ ký v2/v3 và zipalign đã kiểm tra, cùng chứng chỉ HaoDH cũ.

Chưa xác nhận thời điểm hiển thị bản gốc, hành vi Compose và giao diện sáng/tối trên thiết bị. Khi AI viết lại toàn bộ câu chữ, ánh xạ vẫn có thể gần đúng. Hạn mức token là kiểm soát cục bộ, không phải hạn mức hóa đơn. Chưa có bộ vá Morphe tương đương AI6.

## Build/source

`tools/vbook-ai-controls-6/build.py <AI5-decoded> <new-output> <jdk-bin> <android-build-dir> <apktool.jar> <stock.apk>` áp dụng delta có kiểm tra SHA256, biên dịch helper Java8/D8 minAPI24, ghép smali và dựng/repack APK chưa ký. Nguồn gốc AI5 phải đúng; không dùng thư mục đã vá làm đầu vào. Chữ ký/khóa riêng nằm ngoài repo.

`check.py <jdk-bin> <android.jar> <new-check-output>` chạy fixture Java. `source-check.py <AI6-decoded>` kiểm tra cấu trúc và áp dụng delta. `verify.py <stock.apk> <signed.apk> <desired-decoded> <signed-decoded> <report.json>` đối chiếu artifact. Các fixture Android chỉ phục vụ máy tính và không được ghép vào APK.
