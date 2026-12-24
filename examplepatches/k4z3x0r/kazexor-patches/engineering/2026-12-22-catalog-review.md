# Kiểm tra ứng viên Morphe ngày 22 tháng 12 năm 2026

Nhánh `dev` tại `1077f50c25a5`, đối chiếu với `31a2ef14f841f9407ace7de56dd3d51d8590fc28`. Chưa phát hành. Không thay đổi bản tải xuống hoặc lịch sử Git. Phiên bản trong danh mục là phiên bản cơ sở. Gói kiểm thử cục bộ có SHA-256 `e913d6f1595dd7a795562445a2da0babc873f45d46f07d58f939d3f9c064792e`.

## Bản 87 mục tại `214b85f9`

[Hồ sơ 200 mục](catalog-review.json) ghi lại 87 ứng viên, 111 mục cách ly và hai mục Locket đã xóa. Toàn bộ 62 mục chỉ có căn cứ cho phép sử dụng đã rút khỏi danh mục công khai. Tên mới của mục dọn bộ nhớ đệm Locket chỉ mô tả thao tác thủ công. So sánh nguồn ở 11.348 tệp cho thấy nhiều đoạn Zalo trùng với mã đã ghi công. Đã kiểm tra 204 vùng mã và ghi phạm vi hành vi cho từng mục. Chưa đủ căn cứ xác nhận độc lập toàn bộ 127 nhãn ORIGINAL và 11 nhãn sửa đổi đáng kể. Không dùng mức trùng mã để suy ra tác quyền.

Trình xuất Morphe đọc 87 khai báo có tên. Kiểm tra đệ quy đồ thị phụ thuộc của 87 mục không tìm thấy 61 khai báo đã ẩn. Có các mô-đun dùng chung như ghi âm cuộc gọi và định dạng văn bản. Các mô-đun này vẫn được ghi công. Loại lớp, phần mở rộng và tài nguyên Netflix khi tạo gói. Kiểm tra phủ định cả tệp DEX. Hai quy trình CI và phát hành kiểm tra lại danh mục vừa sinh.

## Bằng chứng kiểm thử

- PASS 35 lượt lệnh kiểm tra CI cục bộ, gồm các kiểm tra lặp sau sinh danh mục, kiểm thử Python, Node, npm, bảo mật, nguồn gốc, ngôn ngữ và hiệu năng. 11 kiểm thử worker qua. Gói cục bộ 10.240.715 byte. Kiểm tra hiệu năng dùng liên kết tạm đến gói vừa biên dịch tại đường dẫn công cụ yêu cầu. Đã gỡ liên kết.
- PASS 48 kiểm thử Kotlin và 947 kiểm thử Java gồm Locket 35, Photos 124, Netflix 77, Zalo 665 và giao diện dùng chung 46. JUnit chạy riêng với Android MockableJarGenerator và Robolectric theo loại kiểm thử. Kiểm tra AnimalSniffer 1.24 dùng chữ ký gummy-bears API 26 phiên bản 0.16.0 trên lớp đã qua D8. Công cụ D8 cảnh báo khi đọc metadata Kotlin. Không dùng gói này để phát hành.
- BLOCKED Gradle không tải được plugin `app.morphe.patches` phiên bản `2.1.2`. Các kết quả trên dùng trình biên dịch Kotlin, javac, D8 và Morphe CLI cục bộ. [GitHub Actions](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50941403799) đã PASS cho `214b85f9` với 87 mục.
- PASS Morphe CLI `--validate` trên APK nhiều phần với cấu hình mặc định gồm Locket 40, Photos 16, Zalo 26. Bật toàn bộ tùy chọn cũng qua bước vá và dựng lại cho 87/87 mục. Gói này chưa thử trên thiết bị. Mọi mục Photos phiên bản 8.4.0.1038368332 mã 52841733 ghi API 32. Mục thử nghiệm không ghim phiên bản vẫn ghi 26.
- [Điện thoại thực](physical-review.json) là 22081212G chạy Android 15 API 35. Chủ máy xác nhận máy root. Không sử dụng quyền root. Các bản sao cũ Zalo và Photos giữ màn hình 10 giây. Không cài đè bản gốc để thử hai bản mới cùng tên gói. Netflix gốc còn tiến trình, bản sao tự thoát mã 10. Đối chứng ký lại cùng gói bị chặn do khác chữ ký. Chưa xác định nguyên nhân.
- Locket chẩn đoán đầu tiên mở được Hub, nút nổi chuyển TẮT → BẬT → TẮT. Sau khi sửa mô tả, bản chẩn đoán thứ hai qua kiểm tra ART bằng cửa sổ thời gian, giữ nguyên nhật ký. Lần đo lại thấy cả hai màn hình hiện sau 1 giây, ứng dụng khác ở phía trước sau 4 và 10 giây. Chưa xác nhận ổn định. Không kiểm thử đăng nhập, đăng ảnh hoặc tài khoản cá nhân.

## Bản 85 mục sau khi đối chiếu mã khai báo trình khởi chạy

Đã truy ngược 342 vị trí trong lịch sử Git của 138 mục. So sánh thêm 204 vùng mã sau khi chuẩn hóa định danh và hằng số, có 29 vùng quá ngắn và 53 vùng có đoạn khớp. Hai trường hợp cần chỉnh ghi công là mục 104 và 198 trong [sổ kiểm toán](catalog-review.json). Cả hai dùng cấu trúc đã có trong lần nhập mã Zalo `efc20d2c`. Phần tạo bí danh Photos khớp 84 token và phần duyệt bộ lọc Zalo khớp 79 token với mã Nezumi sau chuẩn hóa. Đã ghi công ở hai tệp, giữ nhãn gốc trong lịch sử và rút cả hai khỏi danh mục. Đã kiểm tra không có mục công khai nào phụ thuộc hai khai báo này.

Danh mục gồm 42 Locket, 17 Photos và 26 Zalo. Có 113 mục cách ly, 2 mục đã xóa. Gói cục bộ `9da55b1ca6b0b2678f83fc6108f3e1df463f31d27b154cdd00fcd833917ddc98`. Morphe CLI đã kiểm tra cấu hình mặc định 40/16/26 và bật toàn bộ 42/17/26. Cả sáu APK dựng lại thành công. Mọi lời gọi trực tiếp vào phần mở rộng đều có phương thức đích trong DEX. Xem [bằng chứng](physical-review.json) ở `offlineCandidate`. Các lần đo điện thoại cũ được ghi riêng.

Đã qua 947 kiểm thử Java, 48 kiểm thử Kotlin, AnimalSniffer API 26 và 35 lượt lệnh kiểm tra cục bộ. Dùng cùng phương pháp biên dịch riêng và liên kết tạm như lần trước. Kết quả CI của `214b85f9` chỉ áp dụng cho bản 87 mục. Bản 85 mục cần CI riêng. Chưa phát hành. Không khôi phục Netflix khi chưa có đối chứng đáng tin cậy. Giữ nguyên lịch sử và tài sản đã phát hành.

## Thử nghiệm trên 22081212G, Android 15 API 35

Bản Locket 2.6.2 chẩn đoán của gói 85 mục đã qua kiểm tra chữ ký và mã băm cài đặt. Màn hình chính ở phía trước sau 1, 4 và 10 giây. Hub hiện sau 1 và 4 giây. Đọc lại trạng thái nút nổi từ giao diện sau mỗi lần chạm cho kết quả TẮT → BẬT → TẮT. Lệnh xác minh ART thành công nhưng không thu được dòng nhật ký phù hợp. Không thử đăng nhập hay dùng quyền root. Chưa thử Zalo và Photos mới do trùng tên gói với bản đã cài.

Netflix 9.96.1 gốc có bảy APK, gồm ba phần Twilio thiếu trong bộ đầu vào cũ. Đã đối chiếu đủ bảy phần với bản ký lại cùng khóa thử nghiệm. Có 6.142 tệp nội dung trùng nhau sau khi loại metadata chữ ký. Bản vá cũ là một APK đơn. Khác biệt này và việc chưa thể khởi chạy đối chứng cùng tên gói khiến nguyên nhân mã thoát 10 còn chưa xác định. Không thay thế bản gốc.
