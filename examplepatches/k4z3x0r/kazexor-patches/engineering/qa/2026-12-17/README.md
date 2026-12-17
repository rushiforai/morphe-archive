# Kiểm tra trước phát hành ngày 17/12/2026

Bản gốc là `9f0d6ef1` trên nhánh `dev`. Bộ thay đổi gồm phần Locket 2.5.1 (680) đang có trong thư mục làm việc, sửa danh mục 18 ứng dụng, bảo vệ cửa sổ, khôi phục Zalo, hàng đợi ảnh và dữ liệu riêng tư Messenger. Không thay đổi khóa ký phát hành.

## Phạm vi và bằng chứng

- Gradle `test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList` đạt. Báo cáo XML gồm 1.493 ca trong 279 bộ, không lỗi và không bỏ qua. Có dùng bộ nhớ đệm Gradle.
- Đã tái hiện việc khôi phục báo thành công sai và việc nhận mã ảnh trống trước khi sửa. Đã kiểm tra lại hai trường hợp, giới hạn kích thước, khôi phục dữ liệu hợp lệ, hàng đợi JPEG, quyền sở hữu cờ cửa sổ và xác thực dữ liệu mã hóa. Truy vấn Photos trên SQLite thử nghiệm cho đúng hai mã duy nhất khi có bản trùng, mã trống, mục chưa đồng bộ và loại không hợp lệ.
- Cả 27 bước Python trong CI đạt, cùng 8 ca npm và 11 ca kiểm thử dịch vụ phản hồi. Kiểm tra nguồn gốc ghi nhận 970 bản vá. Kiểm tra mã byte xác nhận 28/28 vị trí cần bảo vệ.
- [Bằng chứng Morphe](validation.json) ghi mã băm của APK gốc, gói thử và APK đầu ra. Đã xác minh 18 APK gốc và chạy Morphe `--validate` trên 18 ứng dụng với 909 lượt áp dụng, không có bản vá báo lỗi. Locket dùng bản sao cài song song, 17 ứng dụng còn lại dùng cấu hình mặc định. Tất cả qua kiểm tra căn chỉnh và chữ ký. Facebook Lite có cảnh báo bỏ hồ sơ tối ưu hóa gốc không đọc được.
- Bản dựng cuối thay đổi phần mở rộng Messenger, Zalo và tệp kê khai so với lần kiểm tra đầu. Đã so sánh từng mục trong gói và chạy lại hai ứng dụng có thay đổi. Các mã băm trong báo cáo là của bản dựng tại máy. Gói phát hành do GitHub tạo và ký riêng.
- Điện thoại Xiaomi 22081212G, Android 15, API 35 đã ngắt kết nối ADB trước khi cài bản sao `com.locket.Locket.x0r`. Trạng thái `REAL_DEVICE_TEST_REQUIRED`. Không thay ứng dụng gốc, không suy luận khả năng tương thích máy không root.

## Việc cần theo dõi

- [Kiểm toán đủ 970 bản vá](patch-audit.tsv) dùng phân tích tĩnh. Có 795 mục có dấu hiệu thay đổi hành vi, 21 công cụ giao diện và 154 mục cần đối chiếu thủ công. Trong số 154 mục có 136 mục Instagram. Công cụ có thể bỏ sót đường gọi gián tiếp. Ví dụ, Facebook Lite gọi `showColdStartLab` ngay từ hộp thoại, Photos mở `openNasBridgeDialog` qua mã ô. Số tệp kiểm thử tham chiếu không đo độ bao phủ hành vi.
- [Đánh giá 33 cảnh báo CodeQL](codeql.tsv) dùng số dòng tại `9f0d6ef1` và [lần quét ban đầu](https://github.com/k4z3x0r/kazexor-patches/runs/153572645422). Chưa đóng cảnh báo trên GitHub. SHA-1 trong tiêu đề DEX tuân theo [định dạng Android](https://source.android.com/docs/core/runtime/dex-format). Trình phát vẫn dùng JavaScript trong phạm vi tên miền cho phép. Xác thực sinh trắc học và chuyển đổi dữ liệu AndroidKeyStore cần kiểm tra thiết bị.
- Chỉ mục trên máy của Photos không chứng minh trạng thái trực tuyến. Tính năng đối chiếu chỉ đọc và không xóa ảnh gốc. Hàng đợi cho phép thử lại bước lưu JPEG đã xử lý, giới hạn 24 MiB mỗi ảnh và 64 MiB tổng cộng.
- Zalo chuẩn bị tệp trước khi thay thế và khôi phục tệp cũ khi gặp ngoại lệ. Thao tác nguyên tử áp dụng cho từng tệp. Việc tắt nguồn giữa các lần thay tệp vẫn cần kiểm thử.

## Hoàn tác

Giữ bản ổn định v1.152.0 trên main. Nếu phát hiện hồi quy, dùng bản thử trước v1.153.0-dev.14 và hoàn tác thay đổi bằng commit mới trên dev. Sao lưu trước khi hạ phiên bản vì bản cũ không đọc được các giá trị Messenger đã mã hóa. Không di chuyển thẻ phát hành.
