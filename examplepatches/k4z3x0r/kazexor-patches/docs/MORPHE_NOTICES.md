# Thông báo của các thành phần Morphe

Ngày 20/12/2026, KazeXor bổ sung thông báo nguồn và miễn bảo hành trong mã nguồn, MPP và giao diện. KazeXor là dự án cộng đồng dùng tên riêng. Việc mô tả khả năng tương thích không hàm ý Morphe bảo trợ hoặc cấp quyền thương hiệu.

## Văn bản đã đối chiếu

- [morphe-patches · NOTICE](https://github.com/MorpheApp/morphe-patches/blob/eaef5f10c03e49912ab2f2b3142bfdce44cacb17/NOTICE) · [Bản lưu](../licenses/morphe-patches.txt)
- [morphe-patcher · NOTICE](https://github.com/MorpheApp/morphe-patcher/blob/d90704f03a00a20a30e1b0875255a281a684adfc/NOTICE) · [Bản lưu](../licenses/morphe-patcher.txt)
- [morphe-patches-template · NOTICE](https://github.com/MorpheApp/morphe-patches-template/blob/14c57f5ed8013ca20bc8e39b0b5fd558a859331e/NOTICE) · [Bản lưu](../licenses/morphe-patches-template.txt)
- [morphe-patches-gradle-plugin · LICENSE](https://github.com/MorpheApp/morphe-patches-gradle-plugin/blob/855f27f0fbb21a448813efcd71bd347535cd638a/LICENSE) · [Bản lưu](../licenses/morphe-patches-gradle-plugin.txt)

Patcher 2.7.0 và plugin Gradle 2.1.2 được xác định từ gradle/libs.versions.toml và settings.gradle.kts. Thông báo của mẫu dự án giữ điều khoản tên riêng. Bản Morphe Patches được lưu để bảo toàn thông báo về quyền người dùng, nguồn gốc và thương hiệu theo §7(b), §7(c) và §7(e). Các mốc đối chiếu này không chứng minh mọi tệp lịch sử bắt nguồn từ cùng một phiên bản. Mỗi thành phần giữ điều khoản riêng. KazeXor không đặt thêm giới hạn riêng theo §7.

## Cách đọc và kiểm tra

Trong Zalo, mở phần giới thiệu của trung tâm cài đặt bản vá và chọn **Giấy phép và ghi công** để đọc ngoại tuyến. Với Locket, xem [ghi công trên GitHub](../THIRD_PARTY_NOTICES.md) hoặc các tệp trong gói MPP. Trang cài đặt Locket không hiển thị phần ghi công. Bản tiếng Anh gốc được giữ nguyên. [Giấy phép GPL](../LICENSE), [thông báo chung](../NOTICE), [ghi công bên thứ ba](../THIRD_PARTY_NOTICES.md), bốn tệp Morphe và [giấy phép MIT](../licenses/Liquid-Glass-Android-MIT.txt) được đóng gói dưới META-INF trong MPP mới.

Chạy `python scripts/check_locket_credits.py` sau khi dựng MPP. Cổng kiểm tra đối chiếu nội dung và số bản sao trong gói, cùng văn bản Morphe trong hai phần mở rộng. Chạy `python scripts/provenance_attribution_gate.py --strict` trước khi phân phối. Chế độ rà soát của CI không cấp quyền phát hành.

## Giới hạn

[Hồ sơ Locket](LOCKET_PROVENANCE.md) giữ trạng thái UNVERIFIED. Bản sửa không thay đổi tài sản đã phát hành. Đối chiếu được mã dựng và tệp gốc không tự xác nhận quyền phân phối, thông báo hiển thị trong từng bản cũ hay nguồn gốc của mọi đoạn mã.
