<h1 align="center">Yoosee Morphe Patches</h1>

<p align="center">
  <a href="README.md">English</a> · <b>Tiếng Việt</b>
</p>

<p align="center">
  Bộ patch <a href="https://morphe.software">Morphe</a> cho ứng dụng camera Yoosee (<code>com.yoosee</code>):<br>
  chặn quảng cáo, dọn giao diện, thêm tùy chọn camera, giảm theo dõi và đăng nhập Google qua MicroG-RE.
</p>

<p align="center">
  <a href="https://github.com/longhangoc/yoosee-morphe-patches/releases/latest"><img alt="Bản mới nhất" src="https://img.shields.io/github/v/release/longhangoc/yoosee-morphe-patches?display_name=tag&label=Release&style=for-the-badge"></a>
  <a href="https://github.com/longhangoc/yoosee-morphe-patches/releases"><img alt="Lượt tải" src="https://img.shields.io/github/downloads/longhangoc/yoosee-morphe-patches/total?label=Downloads&style=for-the-badge"></a>
  <a href="https://morphe.software/add-source?github=longhangoc/yoosee-morphe-patches"><img alt="Thêm vào Morphe" src="https://img.shields.io/badge/Morphe-Add%20Source-00A8FF?style=for-the-badge"></a>
</p>

## Cài đặt

1. Tải APK gốc Yoosee **6.48.1** (gói `.apkm` trên APKMirror). Chỉ phiên bản này được hỗ trợ.
2. Trong Morphe Manager, [thêm nguồn patch này](https://morphe.software/add-source?github=longhangoc/yoosee-morphe-patches), hoặc dán `https://github.com/longhangoc/yoosee-morphe-patches`.
3. Chọn APK, giữ các patch mặc định rồi bấm patch và cài đặt.

Bạn cũng có thể tải file `.mpp` ở trang [Releases](https://github.com/longhangoc/yoosee-morphe-patches/releases/latest) để dùng với [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop).

Mặc định app được cài dưới tên gói `app.morphe.com.yoosee`, nên chạy song song được với Yoosee gốc. Đổi tùy chọn **Package name** thành `com.yoosee` nếu muốn thay thế app gốc (phải gỡ app gốc trước).

### Đăng nhập Google

Cần cài [Morphe MicroG-RE](https://github.com/MorpheApp/MicroG-RE/releases/latest) và thêm tài khoản Google vào đó trước. Nếu chưa cài, app sẽ hiện hộp thoại kèm link tải. Đăng nhập bằng email hoặc số điện thoại thì không cần MicroG.

## Cài đặt Yoosee Mod

Mở tab **Của tôi** rồi chọn **Cài đặt Yoosee Mod** (ngay trên mục *Giới thiệu*), hoặc nhấn giữ biểu tượng bánh răng. Giao diện tự chuyển tiếng Việt hoặc tiếng Anh theo ngôn ngữ của app.

Thay đổi được lưu ngay. Một số tùy chọn chỉ có tác dụng sau khi bấm **Khởi động lại** ở góc trên bên phải.

### Quảng cáo và khuyến mãi

| Tùy chọn | Mặc định |
|---|---|
| Chặn quảng cáo mở app và banner | Bật |
| Ẩn banner khuyến mãi và icon nổi | Bật |
| Chặn popup quảng bá toàn màn hình | Bật |
| Ẩn tab H5 / Mall | Bật |
| Ẩn nút "Bỏ quảng cáo" | Bật |
| Chặn video thưởng | **Tắt** |

### Giao diện

| Tùy chọn | Mặc định |
|---|---|
| Ẩn nhãn "Đã hết hạn" / "Chưa kích hoạt" trên thẻ camera | Bật |
| Dọn tab Của tôi (quyền lợi, đơn hàng, SVIP, Xu) | Bật |
| Ẩn nút tai nghe hỗ trợ | **Tắt** |

### Camera và trình phát

| Tùy chọn | Mặc định |
|---|---|
| Bỏ watermark Yoosee trên ảnh chụp và video | Bật |
| Giữ màn hình sáng khi xem camera | Bật |
| Giải mã video bằng phần cứng | Theo thiết bị (bật trên máy 64-bit) |
| Dùng trình phát QPlayer | Theo cấu hình của app |

### Quyền riêng tư và hệ thống

| Tùy chọn | Mặc định |
|---|---|
| Khởi động nhanh | Bật |
| Tắt kiểm tra cập nhật trong app | Bật |
| Cho phép chụp màn hình | Bật |
| Chặn thống kê quảng cáo | Bật |
| Chặn SensorsData | Bật |
| Chặn Firebase Analytics và Bugly | Bật |
| Ẩn lỗi 10901050 và tắt tự đọc clipboard | Bật |

Mục **Tiện ích** còn có menu Debug nội bộ của Yoosee (đã dịch) và nút đặt lại mặc định.

## Điều cần biết

- **Video thưởng:** khi để nguyên mặc định, SDK quảng cáo vẫn được nạp để video thưởng hoạt động. Bật "Chặn video thưởng" (giữ "Chặn quảng cáo" và "Khởi động nhanh" đang bật) thì app bỏ hẳn SDK quảng cáo lúc mở.
- **Fast Start:** patch này xóa một số thành phần tự khởi động của SDK quảng cáo ngay trong APK. Tắt tùy chọn trong app không khôi phục chúng. Nếu video thưởng gặp lỗi, hãy patch lại và bỏ chọn **Yoosee Fast Start**.
- **Gói trả phí:** lưu trữ đám mây, tính năng AI và các dịch vụ được máy chủ xác thực **không** thể mở khóa bằng patch.
- Đây là dự án cá nhân, không liên quan đến Yoosee hay Gwell. Bạn tự chịu rủi ro khi sử dụng.

## Build từ mã nguồn

Cần JDK 21 và Android SDK (`ANDROID_HOME`).

```bash
./gradlew :patches:buildAndroid   # tạo patches/build/libs/*.mpp
./gradlew generatePatchesList     # cập nhật patches-list.json
```

Trên Windows dùng `.\gradlew.bat`. Việc phát hành do GitHub Actions thực hiện khi có commit `fix:` hoặc `feat:` trên nhánh `main`.

## Giấy phép

[GNU General Public License v3.0](LICENSE). Tác giả: [@longhangoc](https://github.com/longhangoc).
