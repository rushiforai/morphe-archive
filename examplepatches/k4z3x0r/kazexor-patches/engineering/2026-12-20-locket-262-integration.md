# Locket 2.6.2 (688) và 2.6.0 (684) · bản ghép kiểm tra ngày 20/12/2026

Ghép riêng phần thay đổi Locket đang làm tại cây 0292d277 với nội dung PR #360. Không nhập dữ liệu tài khoản, báo cáo điện thoại riêng tư hoặc thay đổi ngoài Locket. Không thay bản cài trên điện thoại. Trạng thái UNVERIFIED vẫn chặn phát hành.

- Bộ cài gốc 2.6.2 gồm bốn APK khớp SHA-256 ghi từ thiết bị. SHA-256 base.apk là 1b7b2868c935472312e6373013adf2e58762a803b83b8cb4d7a33c2793972c47.
- Hai mục điều khiển mới là đếm ngược bằng phím âm lượng và nhóm chín tùy chọn hiển thị. Chỉ cho phép khóa đã đăng ký, giữ giá trị gốc khi chưa chọn hoặc tạm dừng. Số điều khiển trực tiếp khi áp dụng đủ là 17. Đồng bộ 107 khóa của gói dịch. Các bản dịch chưa được người bản ngữ rà soát toàn bộ.
- Gradle kiểm thử Locket và patches, dựng Android, kiểm tra API 26 và tạo danh mục đạt. SHA-256 MPP thử 42bd14e37d621417f59b92eb08f398b623353aed87a9697508a272931a2b308a.
- Đã chạy Morphe Desktop 2.7.0-dev.5 với --validate --unsigned trên cả hai bộ cài. Mỗi phiên bản áp dụng đúng 48, 49 và 50 bản vá. Ở lần ghép đầu, chạy riêng cấu hình 49 với clonePackageName và dùng aapt2 xác nhận tên com.locket.Locket.x0r cùng mã tương ứng 688 và 684.
- Máy Xiaomi 22081212G có root, Android 15 API 35. Dùng MPE của bản trên trong ứng dụng kiểm thử tách biệt. Mở màn hình cài đặt và hộp thoại giấy phép Anh và Việt, đọc được hai dòng bản quyền, thông báo Morphe, MIT, liên kết GPL và miễn bảo hành. Đã gỡ gói thử. Chưa thử đăng nhập trên bản ghép. Báo cáo cục bộ của bản thử trước có LOCKET_SIGN_IN_UNAVAILABLE.
- Đã đối chiếu 22 tệp với lịch sử Java/Kotlin của hai kho đối chiếu và cây KazeXor trước lần viết lại. Chuỗi dài nhất gồm năm dòng sau lọc, liên quan đến tạo bảng tra mã tính năng. Trùng ngắn hoặc không trùng không xác nhận nguồn tác giả. Xem [phạm vi rà soát](../docs/LOCKET_PROVENANCE.md).

## Đối chứng màn hình đăng nhập

Xiaomi Android 15 mã 688 đã hiện lỗi cả sau khi khởi động lại tiến trình của bản .x0r đang cài. Mã băm APK trên máy là b824090dc4cf03ceee1c1a00586f072aa98bbe9ea4432e4ecccd6fbd8a1f8e45. Giữ nguyên bản Play Store và bản thử trên máy. Đối chứng dưới đây dùng máy ảo riêng Android 15 API 35 Google Play, không có tài khoản.

| Cấu hình 2.6.2 | Màn hình chào | Sau khi bấm Sign in |
|---|---|---|
| Bốn APK gốc | Có hai nút | Chưa thử |
| Bốn APK chỉ ký lại bằng khóa thử | Có hai nút | Chưa thử |
| 48 bản vá, tên gói gốc | Có hai nút | Có ô nhập và Continue |
| 49 bản vá, tên gói .x0r | Sign-in unavailable | Không có nút Sign in |
| 49 bản vá, nhãn Locket X0R, tên gói gốc | Có hai nút | Có ô nhập và Continue |

Cặp 49 bản vá ký cùng khóa, trong 2.100 mục ngoài META-INF chỉ AndroidManifest.xml và resources.arsc khác nhau. Không suy ra máy chủ đã từ chối vì lý do cụ thể nào. Nhật ký FirebaseInstallations có PERMISSION_DENIED cả khi hiển thị được biểu mẫu. Không nhập thông tin, không yêu cầu OTP và chưa kiểm tra các bước sau biểu mẫu.

## Bản sửa

Giữ tên gói khi đổi nhãn ứng dụng và các bí danh dùng để khởi chạy. Cấu hình cũ yêu cầu đổi tên gói thành com.locket.Locket.x0r dừng với lỗi giải thích thay vì tạo APK không hiện đăng nhập hoặc âm thầm xuất gói trùng ứng dụng gốc. Chỉ dùng clonePackageName=diagnostic để thử giao diện riêng. Tên gói mặc định không thể cài đè lên ứng dụng Play Store ký bằng khóa khác. Không gỡ ứng dụng có dữ liệu để thử.

Gói MPP sau sửa có SHA-256 6b7f8f41d630022213e1784eeced54e2c05714bef78f29b8f964d9b9cd5c5b87. Kiểm tra lại 48, 49, 50 bản vá và cấu hình diagnostic trên cả hai phiên bản đạt. Bản 49 mới mã 688 mang nhãn Locket X0R, mở được biểu mẫu sau khi cài mới trên máy ảo. Ba kiểm thử xử lý manifest đạt. Chưa xác minh hoàn tất đăng nhập và chưa đủ điều kiện phát hành.
