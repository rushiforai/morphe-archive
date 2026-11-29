# vBook 1.3.1 Premium — ARM64

APK riêng cho máy ARM64, phiên bản 1.3.1, versionCode 33, package com.vbook.android.

Nguồn gốc: https://github.com/Darkrai9x/vbook-settings/releases/tag/android
Tệp gốc: vBook_1.3.1-arm64-v8a.apk. SHA512 khớp latest-android.yml của nhà phát triển.

Build bật trạng thái Premium cục bộ qua ba lớp đã kiểm tra: y2k (UserState), b1k (account model), c0e (combined fallback). Không thay đổi quyền do máy chủ quản lý. Gói chính thức này không có cổng Play installer như bản APKPure trước đây.

## Kết quả kiểm tra

- Chỉ classes.dex thay đổi; manifest, resources, assets, các DEX phụ và toàn bộ thư viện native giữ nguyên từng byte so với APK gốc.
- Đã đối chiếu 5.576 lớp trong DEX chính với mã dự định sau biên dịch. Chỉ chuẩn hóa cách ghi giá trị mặc định static null/false/zero tương đương của trình biên dịch.
- ZIP hợp lệ, zipalign đạt, chữ ký v2/v3 đạt.
- Chứng chỉ SHA256 giống APK 1.2.9 đã cung cấp: 4d64b36456a4c410a4c52f195ad59a303377f9d5a02572c6d920b1508b190a77. Đây là điều kiện hỗ trợ cài đè bản cũ cùng khóa; chưa thử trên điện thoại.
- APK SHA256: e27aa3f4f6ec690d5723cc00e76e340dd989e40131e8502fc77e93476d98b561.

Không đưa khóa ký, mật khẩu, APK gốc hoặc dữ liệu người dùng lên repository. APK đã build nằm trong GitHub Release, mã kiểm tra nằm trong tools/build_vbook_1_3_1.py. Bản này không sửa các extension biên tập truyện.

## Tái tạo

Dùng Python 3, Java 21, Apktool 3.0.3 và công cụ ký/zipalign. Tải APK ARM64 gốc từ nguồn trên; script kiểm tra đúng SHA512 đã đối chiếu, từ chối đầu vào khác.

```text
java -jar apktool.jar d -f -r original.apk -o decoded
python tools/build_vbook_1_3_1.py patch decoded
java -jar apktool.jar b decoded -o rebuilt.apk
python tools/build_vbook_1_3_1.py repack original.apk rebuilt.apk unsigned.apk
```

Ký unsigned.apk bằng khóa cục bộ hiện có và zipalign, xuất signed.apk. Không dùng khóa mới nếu muốn cài đè APK đã cung cấp trước đây. Không ghi mật khẩu hoặc khóa ký vào mã nguồn.

```text
java -jar apktool.jar d -f -r signed.apk -o verify
python tools/build_vbook_1_3_1.py verify original.apk signed.apk verify verification.json decoded
```

Sau đó xác minh riêng chữ ký v2/v3, zipalign và fingerprint chứng chỉ bằng apksigner/uber-apk-signer. Mã kiểm tra cấu trúc không thay cho kiểm tra chữ ký hay thử nghiệm trên thiết bị.
