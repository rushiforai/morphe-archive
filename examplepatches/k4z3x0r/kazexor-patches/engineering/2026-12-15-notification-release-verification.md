# Xác minh thông báo và phát hành ngày 15 tháng 12 năm 2026

## Phạm vi đã kiểm tra

- `56e32b6a` khôi phục hai hàm xử lý tạm dừng của Zalo. Kiểm thử Robolectric mở một thẻ đang hoạt động, tạm dừng, kiểm tra thẻ đã biến mất, thử hiển thị muộn và bật lại. Kiểm thử tùy chọn kiểm tra cả trường hợp người dùng đã tắt chức năng trong khi tạm dừng. [CI trên GitHub](https://github.com/k4z3x0r/kazexor-patches/actions/runs/49473859990) đã đạt.
- `db6333e4` tích hợp [#224](https://github.com/k4z3x0r/kazexor-patches/pull/224). Mã ghim của Gradle Actions trùng với bản `v6.5.0` và được kiểm tra trong cả năm lần sử dụng. Giữ bộ nhớ đệm của quy trình canary ở trạng thái tắt.
- Đã chạy lại Gradle trên `9d560e3c` sau thay đổi Messenger. Biên dịch, 1.392 bài kiểm thử, AnimalSniffer API 26 và tạo danh mục đều đạt. Danh mục có 892 bản vá cho 19 ứng dụng. Hai cảnh báo Gradle về cách khai báo phụ thuộc và `setVisible` đến từ `com.android.internal.application`. Cần kiểm tra bộ plugin Android và Morphe trước khi đổi phiên bản Gradle.
- [Lần phát hành cũ](https://github.com/k4z3x0r/kazexor-patches/actions/runs/49473859889) bị từ chối khi nhánh đã chuyển sang commit mới trong lúc Gradle chạy. Bước chuẩn bị nay đối chiếu HEAD và nhánh từ xa với SHA đã kiểm thử sau khi tạo gói, ngay trước plugin Git. Chỉ bỏ qua khi nhánh hợp lệ đã đổi. Sai thư mục làm việc, mất nhánh hay lỗi Git vẫn phải dừng với lỗi. Git tiếp tục từ chối ghi đè nếu nhánh đổi sau bước kiểm tra cuối.
- Hai cảnh báo của bộ quét mã bytecode trong `StructuralFlagHookEngine` đều có lệnh thoát sớm khi `method.isParamIntact(0)` trả về sai. Bổ sung kiểm thử phân biệt p0 với p1, chú thích và hàm lân cận. Cả CI và quy trình phát hành đều chạy bộ quét ở chế độ nghiêm ngặt.

## Kết quả Morphe và máy thật

Morphe Desktop `2.7.0-dev.5` chạy `patch --validate` trên gói cục bộ từ `56e32b6a`, SHA-256 `ec8518fa3e96d5e76b1cd6e549a9563a854e1e1ac09a57a355cccc8a76553966`. Đây là gói kiểm thử, không dùng làm tệp phát hành. Mọi lượt dưới đây đều tạo được APK và danh sách bản vá thất bại trống.

| Ứng dụng | Phiên bản | Số bản vá đã áp dụng |
| --- | --- | ---: |
| Zalo | 26.12.01 | 46 gồm bản cài riêng |
| Google Maps | 26.49.00.1032234246 | 45 |
| Google Photos | 8.3.0.1035852144 | 32, hoặc 33 với bản cài riêng |
| Locket | 2.4.1 | 98 |
| Messenger | 590.0.0.61.199 | 194, cũng đạt khi thử lại trên 9d560e3c |
| Facebook Lite | 542.0.0.7.103 | 45 |
| Instagram | 458.0.0.58.163 | 244 |
| Netflix | 9.95.0 build 3 74836 | 47 |
| Spotify | 9.2.8.2987 | 45 |
| Tinder | 17.46.1 | 4 mặc định, 6 khi chọn cả hai tùy chọn |

Morphe báo lệch `minSdk` ở ba APK gốc Zalo, Maps và Photos. Kiểm tra trực tiếp bằng `aapt` cho thấy các biến thể này yêu cầu API 32. Mức khai báo lần lượt là 26, 29 và 26. Giữ hỗ trợ biến thể cũ theo quyết định trước đây của dự án. Chưa xác minh ba APK này trên API thấp hơn 32. Chưa có APK Tinder 17.47.0, nên chưa thêm vào danh sách tương thích.

Máy Xiaomi 22081212G, Android 15, API 35, đã root theo hồ sơ thử nghiệm của dự án. Các bản cài riêng dùng hậu tố `.kxqa56`, đã căn chỉnh, ký bằng khóa kiểm thử cục bộ và kiểm tra chữ ký. Zalo mở thành công với vi-VN, en-US và ar. Maps và Photos mở thành công với vi-VN và en-US. Sau mỗi lần mở, tiến trình còn sống sau 7 giây và không có lỗi AndroidRuntime mới của gói thử. Đã gỡ cả ba bản cài riêng. Chưa xác minh cuộc gọi thực, đăng nhập, chia sẻ, quyền truy cập cài đặt hay thiết bị không root.

## Rà soát báo cáo cộng đồng

Tại lần rà soát tiếp theo trong ngày còn 25 vấn đề mở. Không đánh dấu đã giải quyết chỉ dựa trên kiểm thử khởi động.

| Báo cáo | Bước xác minh còn lại |
| --- | --- |
| #222, #217, #204, #107, #78 | Zalo trên Magic OS và One UI, vị trí thẻ khi gọi, kết thúc cuộc gọi, trình đơn và nền cửa sổ chat sau khi xoay |
| #206, #174, #173 | Photos, lối vào cài đặt, thu phóng dòng thời gian và cấu hình Android tương ứng |
| #182, #180, #118 | Maps, mở liên kết chia sẻ bằng bản cài riêng, đăng nhập và lối vào cài đặt |
| #199, #179, #178, #176 | Spotify, đối chiếu phiên bản, cấu hình bản vá và thao tác gây lỗi trên thiết bị người báo |
| #169, #168, #218, #172, #198 | Messenger, thao tác trên Story, tin đã sửa, khung xem trước và yêu cầu còn thiếu mô tả |
| #170, #153, #148 | Locket, kiểm tra trang trí, cử chỉ hai ngón và bộ lọc |
| #205, #125 | Instagram, xác minh giao diện và phạm vi đề xuất tải nội dung |

Cổng bản dịch xác nhận 50.592 chuỗi, còn 245 mục ngôn ngữ chưa được con người duyệt. Không thay đổi trạng thái duyệt tự động. Khi cần quay lui, theo [quy trình đã có](../docs/CANARY_AND_ROLLBACK.md) và giữ nguyên các thẻ công khai.

## Khôi phục sau phát hành v1.150.0

[Quy trình trên main](https://github.com/k4z3x0r/kazexor-patches/actions/runs/49474739798) đã tải gói lên GitHub nhưng dừng ở bước đồng bộ do Git từ chối rebase khi có thay đổi chưa được ghi nhận. Bước chứng thực sau đó bị bỏ qua. Thẻ `v1.150.0` trỏ tới `dbb60f48f833a2dfc597a607a70483a9714197f9`. Đã tải [gói công khai](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.150.0), kiểm tra cấu trúc ZIP, phiên bản bên trong và đối chiếu SHA-256 `863b0d15020483842fda53bad14c2b29090fc8bcffd92bc439f5a8b11ee18b65` với GitHub. Không có chứng thực nguồn gốc cho tệp này tại thời điểm kiểm tra. Không thay thế tệp hay tạo lại thẻ.

Đã đưa commit phát hành về dev, khôi phục thông tin cập nhật bằng dữ liệu công khai và kiểm tra đồng bộ danh mục. Những lần phát hành tiếp theo sẽ giữ riêng thay đổi cục bộ khi rebase, gộp hai cây Git đã ghi nhận và chuyển thông tin tệp cho bước chứng thực ngay khi xuất bản thành công. Bảy bài kiểm thử quy trình đạt, kể cả trường hợp dev đã sửa cùng tệp mà Gradle ghi ra và trường hợp đồng bộ thất bại sau khi xuất bản. Bản sửa đi qua quy trình xét duyệt dev sang main.
