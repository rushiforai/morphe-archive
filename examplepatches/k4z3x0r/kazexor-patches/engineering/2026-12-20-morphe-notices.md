# Khôi phục thông báo nguồn ngày 20/12/2026

Nhánh dựa trên 21451d83 của PR #355 và bao gồm dev tại 0292d277. Không đưa PR #347 hoặc #357 vào bản sửa. Đã giữ bản ghi lịch sử và trạng thái UNVERIFIED của Locket. Xem [mốc nguồn](../docs/MORPHE_NOTICES.md) và [kết quả dựng lại](release-rebuild-results.tsv).

- Gradle test, kiểm tra API 26, dựng Android và xuất danh mục đạt. MPP thử có SHA-256 45d788a603ef235055c0bdfc8ae8dc2362403beab795d294e22a08213963ae88. Kiểm tra 8 tệp META-INF và văn bản Morphe trong cả hai MPE đạt.
- Morphe Desktop 2.7.0-dev.5 chạy --validate --unsigned trên bộ cài tách Locket 2.6.0 (684) và Zalo 26.12.02 (261202901). So khớp từng tên đã áp dụng, lần lượt 48/48 và 50/50, 60/60 và 65/65. Mỗi APK đầu ra đều chứa nguyên văn bốn thông báo trong DEX. Chưa xác nhận giao diện trên thiết bị thật.
- Đã kiểm tra trường hợp thiếu một thông báo ở một trong hai ứng dụng, đổi bản nguồn và gói đồng thời, thiếu thông báo chung và trùng tệp. Không tính URL GPL của plugin thay cho URL trong ghi công Locket.
- Cổng phát hành nghiêm ngặt chặn Locket. Không bật Release, không sửa main hoặc thay thế gói lịch sử. Cần rà nguồn gốc thủ công và điều kiện phân phối trước khi phát hành.
- Sau khi sửa nguồn 248 bản địa hóa và tạo lại AuroraGlobalStrings, kiểm tra 50.592 chuỗi đạt. Robolectric API 28 mở và đóng hộp thoại tiếng Việt và tiếng Anh, kiểm tra thông báo Morphe, MIT, miễn bảo hành và liên kết GPL. Gradle chạy 110 tác vụ thành công. SHA-256 của MPP sau sửa là 69a8f7f1196a0133f307519166e65aba5cc5dc63a630ee306afa3a4066901720.
