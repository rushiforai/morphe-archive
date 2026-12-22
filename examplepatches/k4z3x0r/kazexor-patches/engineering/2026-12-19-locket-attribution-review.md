# Rà soát ghi công Locket ngày 19/12/2026 UTC

Bản sửa ban đầu dựa trên e6ee46b93dd1d59f5fd5e9f0d700245f4ae3b9cb. Chưa phát hành. Giữ nguyên hồ sơ cũ. Không dùng tuyên bố độc lập tuyệt đối trong mốc 18/12 để kết luận nguồn gốc từng thành phần.

- 0f6faa4f thêm ghi nhận trong LocketPatchesDialog và tệp camera. c2d99276 bỏ mục giao diện và thêm điều kiện phủ định trong LocketWave12EnginesTest. 24a1d2e3 bỏ mục README. cffadd13 bỏ ghi nhận trong CapCameraPhotoResolutionPatch.kt. 262b1a14 ghi nhận lại một số nguồn. 7fc19aeb đổi bộ Locket và thêm danh sách cấm tên trong LocketIndependentPatchesTest.
- Đã đối chiếu [tệp nguồn upstream](https://github.com/toidicakhia/morphe-app-patches/blob/d7bef8e20202db7e930a3a9f2de481f7b140a549/patches/src/main/kotlin/me/toidicakhia/patches/locket/captions/LocketKeepHolidayCaptionsPatch.kt) có ghi Copyright (C) 2026 toidicakhia và GPL-3.0-or-later. Không suy ra cùng chủ sở hữu cho toàn bộ tệp KazeXor.
- Bỏ hai tên dự án trong kiểm thử phủ định. Giữ kiểm tra phụ thuộc cũ. Thêm kiểm thử ghi công ở mã giao diện và sáu tệp thông báo. Bổ sung ghi công lịch sử trong LocketSettingsDialog, bỏ lời khẳng định 100% độc lập trong phần giới thiệu.
- Đã kiểm tra 374 MPP theo SHA-256. 42 phần mở rộng Locket có chuỗi đường dẫn GitHub của toidicakhia, 332 không có. Trong 270 thẻ phát hành có chỉ dấu kiểm thử phủ định tên, 266 thuộc LocketWave12EnginesTest và 4 thuộc LocketIndependentPatchesTest. Phép tìm chuỗi không xác nhận khả năng hiển thị hoặc nghĩa vụ pháp lý.
- PASS cho 31 kiểm thử :patches:test, 7 kiểm thử :extensions:locket:testDebugUnitTest, biên dịch Java release và kiểm tra chuỗi trong MPE đóng trong MPP. MANUAL_TEST_REQUIRED cho giao diện trên thiết bị. Chưa đối chiếu đầy đủ mã nguồn tương ứng và thông báo từng tệp theo từng lần phân phối. Chưa sửa các bản đã phát hành, chưa xác nhận hoàn tất khắc phục.


## Tích hợp trên c00aa165

Đã chuyển phần ghi công của d8acd12a lên nhánh riêng, giữ bản sửa kiểm thử 3405ac51 và đối chiếu sổ 47e1dff3. Xem [phạm vi và cách tái kiểm tra](../docs/LOCKET_PROVENANCE.md). Sổ ghi công là ảnh chụp 379 thẻ tại mốc kiểm kê. Đã so mã tài sản và mã băm của 374 bản trên GitHub với sổ lưu, kiểm tra SHA-256 của MPP và MPE tại máy.

- PASS cho Gradle test, buildAndroid, checkAndroidApi, generatePatchesList. Một số tác vụ dùng kết quả đã lưu.
- PASS cho Morphe CLI --validate --unsigned trên Locket 2.6.0 và Zalo 26.12.02. Không cài lên điện thoại cá nhân.
- PASS cho kiểm tra ghi công trong gói, 3 kiểm thử hồi quy, kiểm tra tài liệu, danh mục, bản địa hóa, mã bytecode và 5 kiểm thử công cụ kiểm toán nguồn.
- FAIL theo dự kiến cho provenance_attribution_gate.py --strict. Locket UNVERIFIED chặn phát hành toàn bộ gói. Không bỏ qua kiểm tra này.
- REAL_DEVICE_TEST_REQUIRED cho việc hiển thị ghi công. Chưa xác minh mã nguồn tương ứng và thông báo áp dụng cho từng gói. Chưa thay đổi thẻ hoặc tệp tải về.

## Đính chính kết quả kiểm tra Locket

Lượt đầu CLI thoát 0 nhưng báo ERROR do minSdk 26 khác mức 29 của APK Locket 2.6.0 (684). Đã tích hợp thay đổi minSdk và kiểm thử từ thư mục công việc hai ứng dụng, tạo lại danh mục và xác nhận chỉ 50 mục Locket đổi từ 26 lên 29. Lượt sau Gradle test, buildAndroid, checkAndroidApi, generatePatchesList và Morphe --validate --unsigned cho Locket đều PASS, không còn dòng ERROR hoặc WARN. Mức API 26 của AnimalSniffer vẫn giữ nguyên.

## Kiểm kê ngày 20/12/2026

Đã tích hợp dev tại 0292d277. Phiên bản v1.159.1-dev.2 xuất hiện sau lần chốt sổ đầu. Đã kiểm tra lại 375 gói và 380 thẻ. Mã băm MPP bản bổ sung khớp GitHub. Không thấy tên toidicakhia trong MPE của bản này.

Đã tạm dừng quy trình Release trên GitHub. CI kiểm tra mã với --strict --review-only và báo rõ Locket chưa đủ điều kiện. Quy trình phát hành vẫn dùng --strict, từ chối UNVERIFIED. Sáu kiểm thử công cụ nguồn gốc, Gradle, API 26 và kiểm tra ghi công trong gói mới đều đạt. Không mở lại phát hành khi chưa xử lý xong hồ sơ.
