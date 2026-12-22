# Cài đặt Locket ngày 20/12/2026

Trên nền 8d4421e5, bỏ khối văn bản và nút ghi công khỏi trang cài đặt Locket. Giữ nguyên thông báo tại GitHub, đầu tệp nguồn, NOTICE, THIRD_PARTY_NOTICES.md và META-INF của MPP. Không sửa Zalo, tên gói hoặc đăng nhập.

Kiểm thử hồi quy phát hiện giao diện cũ trước khi sửa. Sau khi sửa, Robolectric API 35 mở trang bằng tiếng Việt và tiếng Anh, xác nhận thao tác tạm dừng còn hiển thị và không còn nút hoặc văn bản ghi công. Gradle có 758 kiểm thử đạt, không bỏ qua. Kiểm tra API 26, nguồn gốc nghiêm ngặt, chín kiểm thử ghi công và kiểm tra nội dung MPP đều đạt.

Gói thử cục bộ có SHA-256 `bc405c2dc5df9645ba73ecac6ae3fa09074c92452ede57632f22a2c4e1bb834f`. Morphe --validate trên Locket 2.6.2 và 2.6.0 đạt 48/48 và 50/50 cho mỗi phiên bản, giữ tên gói gốc. Không có thiết bị ADB trong lần kiểm tra này. Bản thử cục bộ dùng số phiên bản của cây nguồn dev.3. Gói trên GitHub chưa thay đổi.
