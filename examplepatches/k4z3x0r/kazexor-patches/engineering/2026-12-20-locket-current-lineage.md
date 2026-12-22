# Nguồn gốc bảng tra tính năng Locket ngày 20/12/2026

## Kết luận cho mã hiện hành

Locket 2.6.2 (688) và 2.6.0 (684) dùng chung [LocketPatchFeature.java](../extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPatchFeature.java). Phân loại ứng dụng là `VERIFIED_UPSTREAM_DERIVED` vì bảng tra theo mã tính năng còn giữ phần triển khai của [RyuuseiAkira](https://github.com/RyuuseiAkira/locket-patches/blob/bf3834302adb351c7352ab0329616a2224202268/extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketPatchFeature.java). Ghi nhận này áp dụng cho phần mã xác định được, không quy toàn bộ 50 bản vá cho một tác giả.

- Bản đối chiếu `bf3834302adb351c7352ab0329616a2224202268` chứa đối tượng Git `f15d7ef1df195cd8bcbd4b7f8b203c30a735f48e`. Tại lần nhập [efc20d2c](https://github.com/k4z3x0r/kazexor-patches/commit/efc20d2c), đối chiếu theo thứ tự bằng `SequenceMatcher(autojunk=False)` cho 634 dòng trùng, kể cả dòng trống và chú thích, trong 753 dòng nguồn và 831 dòng đích.
- [Tệp trước lần viết lại](https://github.com/k4z3x0r/kazexor-patches/blob/717b29236e0f70c3a203f7ac9ff4efd3efd23888/extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPatchFeature.java) ghi rõ nguồn và người sửa. Tại `7fc19aeb` phần đầu tệp mất ghi công nhưng khối khởi tạo `BY_ID` và dòng trả về của `fromId` vẫn khớp nguyên văn. Đã kiểm tra cả lần nhập, trước và sau lần viết lại, `ca4077e6` và tệp hiện hành. KazeXor thay danh mục, nhóm và cách dịch.
- [README nguồn](https://github.com/RyuuseiAkira/locket-patches/blob/bf3834302adb351c7352ab0329616a2224202268/README.md) ghi GPLv3. Với phần mã kết hợp, hồ sơ dùng `GPL-3.0-only` vì không thấy quyền áp dụng phiên bản mới hơn trong phần dẫn nguồn này. Giữ nguyên giấy phép của các thành phần khác. Đối tượng Git của LICENSE ở cả hai kho là `f288702d2fa16d3cdf0035b15a9fcbc552cd88e7`. Toàn bộ [NOTICE tại mốc đó](https://github.com/RyuuseiAkira/locket-patches/blob/bf3834302adb351c7352ab0329616a2224202268/NOTICE) có trong [NOTICE của dự án](../NOTICE).
- Hai nguồn lịch sử vẫn được ghi công. [Hồ sơ 375 bản đã công bố](../docs/LOCKET_PROVENANCE.md) có phạm vi riêng. Kết quả này không xác nhận lại các gói cũ hoặc thay đổi tài sản đã công bố.

## Đối chiếu 22 tệp Java và Kotlin

[Bảng 66 phép so sánh](locket-current-lineage.tsv) cố định đầu vào KazeXor ở `ca4077e6`. Xét các đối tượng Git có đường dẫn Locket trong mã chính mà `git rev-list --objects` liệt kê ở ba lịch sử. Có 1.174 đối tượng của toidicakhia, 1.447 của RyuuseiAkira và 2.065 của KazeXor trước lần viết lại. Mỗi hàng lấy một chuỗi trùng liên tiếp dài nhất sau khi lọc. Cột run bằng 0 nếu không có cặp. Số dòng bắt đầu tính từ 1 trước khi lọc. Bỏ dòng ngắn hơn 12 ký tự sau khi cắt khoảng trắng, dòng bắt đầu bằng dấu chú thích, import, package hoặc @Override, rồi gộp khoảng trắng liên tiếp.

| Nhóm tệp | Đánh giá |
| --- | --- |
| LocketPatchFeature | Có cả lịch sử ghi nguồn và khối mã được giữ lại. Khôi phục ghi công và đăng ký đúng đường dẫn. |
| AuroraAppL10nGenerated | Khung do bộ sinh tạo. Xem [lịch sử thay dữ liệu dịch](2026-12-20-locket-chronology.md). |
| LocketAppLock | Còn khai báo và khung lớp từ phiên bản trước. Không thấy cặp dòng đối chiếu bên ngoài theo bộ lọc. |
| LocketQuickTileService, LocketViewfinderOverlay | Bốn dòng liên quan đến vòng đời TileService và lấy chiều rộng, chiều cao trong onDraw. Thiếu bằng chứng gán nguồn riêng cho các thao tác Android này. |
| LocketCameraStudioEngine | Dấu JPEG, nhánh xử lý marker và thao tác ghi byte. Trong bản đối chiếu, LocketExifScrubber xử lý tệp và cả video. Đường xử lý hiện tại nhận mảng byte JPEG. |
| LocketHooks, LocketRuntime, LocketSettings, LocketSettingsActivity, LocketSettingsDialog, LocketStudioSheets | Các đoạn trùng ngắn liên quan đến Android, JSON và bố cục. Giữ thông báo lịch sử trong giao diện, bổ sung nguồn hiện tại bằng hai ngôn ngữ. |
| Mười tệp Kotlin | Đối chiếu từng đường dẫn trong bảng. Các đoạn trùng liên quan đến khai báo bản vá, cấu hình tương thích và vòng lặp duyệt lệnh. Không thấy thêm căn cứ cụ thể để gán tác giả. |

Phép so sánh có thể bỏ sót tệp đổi tên hoặc đoạn đã viết lại. Nội dung trùng ngắn hoặc không trùng không chứng minh tính độc lập. Phạm vi bảng là mã riêng của Locket, không bao gồm mã dùng chung, phụ thuộc hoặc mọi tệp từng phát hành.

## Tái kiểm tra

Dùng bản sao Git đủ lịch sử của cả ba kho. Chạy từ thư mục gốc KazeXor.

~~~sh
python scripts/locket_current_lineage.py ../morphe-app-patches ../locket-patches --check
python scripts/provenance_attribution_gate.py --strict
./gradlew test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList --max-workers=2 --no-build-cache
python scripts/check_locket_credits.py
~~~

Bản dựng thử tại Windows có SHA-256 MPP `137ddbdd68f38893281604a2a456a7be55ac37de0f02c1796f831397041d16ee`. Đã chạy 757 kiểm thử JUnit, gồm 37 cho patches, 19 cho Locket và 701 cho Zalo. Không lỗi hay bỏ qua. Kiểm tra API 26 và thông báo trong MPP đạt.

Morphe Desktop 2.7.0-dev.5 với `--validate --unsigned` áp dụng đúng danh sách mặc định và toàn bộ cho Locket 2.6.2 và 2.6.0 (48 và 50), Zalo 26.12.02 (60 và 65). Cả bốn APK Locket giữ tên gói gốc và chứa dòng ghi công mới trong DEX. Không đưa APK hoặc khóa ký vào kho.

Trên Xiaomi 22081212G Android 15 API 35 có root, chạy MPE trong ứng dụng thử riêng đã ký và xác minh v3. Lần thử Locket đầu bị treo và phải dừng tiến trình thử. Lần chạy lại đạt cả hai ngôn ngữ, có hai tên tác giả và ghi công bảng tra mới. Hộp thoại giấy phép Zalo cũng đạt cả hai ngôn ngữ. Đã gỡ ứng dụng thử. Không cài đè, đăng nhập lại hoặc kiểm tra máy không root. Không đổi luồng đăng nhập hay tên gói.
