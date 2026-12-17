# Kiểm tra tích hợp Zalo, Facebook Lite và Messenger ngày 15/12/2026

Mã ứng dụng tại 7546556d đã bao gồm #238, #239 và thay đổi giao diện tại 536a8650. Cây mã sau hợp nhất trùng bản kiểm thử cục bộ. Gradle đã chạy các bộ kiểm thử Zalo, Messenger, Facebook Lite, patches, kiểm tra API 26 và buildAndroid. Hai lớp mới của Zalo đạt 8 và 26 kiểm thử.

Đối chiếu gói cục bộ bằng Morphe Desktop 2.7.0 với danh mục mặc định. Dùng lệnh sau với các tệp riêng của người kiểm thử. Không đưa APK hay nhật ký gốc vào Git.

    python scripts/verify_apk_matrix.py --device-api 35 --cli morphe.jar --bundle patches.mpp --catalog patches-list.json fblite.apk locket/base.apk spotify/base.apk zalo.apks messenger.apk

| Ứng dụng | Phiên bản | Số bản vá khớp tên |
| --- | --- | ---: |
| Zalo | 26.12.01 | 45 |
| Facebook Lite | 542.0.0.7.103 | 45 |
| Messenger | 590.0.0.61.199 | 194 |
| Spotify | 9.2.8.2987 | 46 |
| Locket | 2.5.0 | 98 |

Zalo cần đủ các phần trong bộ split. Bộ đã thử yêu cầu API 32 theo aapt2 và Morphe. Công cụ chỉ chấp nhận cảnh báo này khi chọn thiết bị API 32 trở lên. Không thay mức API của bản phổ thông. Bước này chỉ xác minh khả năng tạo APK, không cài ứng dụng hay truy cập tài khoản.

Trạng thái REAL_DEVICE_TEST_REQUIRED cho #240 sau đăng nhập trên OPPO Android 14, #235 với cuộc gọi thử có sự đồng ý của các bên trên Android 17, #231 với âm báo và #234 khi nghe podcast. Giữ #237 trong giai đoạn theo dõi sau khi phát hành thử nghiệm. Không dùng nhật ký có dữ liệu riêng tư để báo lỗi.
