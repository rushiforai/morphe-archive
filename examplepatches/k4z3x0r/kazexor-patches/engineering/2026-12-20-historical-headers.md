# Kiểm tra đầu tệp và thông báo của các bản 1.x

Ngày 20/12/2026, phạm vi 375 bản công bố trong release-source-inventory.tsv ở cb325c64. [Bảng theo thẻ](locket-notice-history.tsv) được tạo bằng [tập lệnh đối chiếu](../scripts/locket_notice_history.py). Cần lịch sử Git của kho này và hai bản sao Git của [toidicakhia](https://github.com/toidicakhia/morphe-app-patches) và [RyuuseiAkira](https://github.com/RyuuseiAkira/locket-patches), theo đúng thứ tự bên dưới. Các mã commit đầy đủ được ghim trong tập lệnh.

~~~sh
python scripts/locket_notice_history.py ../morphe-app-patches ../locket-patches --check
~~~

Các cột headerNames và bodyNames liệt kê tên tệp theo vị trí xuất hiện trước hoặc sau khai báo package. Các cột từ modifiedBy đến headerSPDX đếm tệp có dấu hiệu tương ứng ở phần đầu. Dấu gạch ngang biểu thị tập rỗng.

## Kết quả

- So sánh sau khi gộp khoảng trắng. Cả 375 cây chứa LICENSE khớp với bốn bản tham chiếu và có đầy đủ phần từ Morphe NOTICE đến hết Project Name Restriction. Đã kiểm tra riêng phần này vì nội dung ghi công theo sau khác nhau. Các mốc là a7308337 và d7bef8e2 của toidicakhia, 2c28e4fa và e0635831 của RyuuseiAkira.
- 314 NOTICE nhắc cả hai tên. Trong 61 bản còn lại, 56 có ít nhất một trong 11 đường dẫn lịch sử, năm bản không có. Bảng này chỉ xét tệp trong cây Git tại thẻ. Ghi chú trên GitHub có thể đã được bổ sung sau đó.
- Trong 364 bản có tệp thuộc phạm vi, 3.669 lượt xuất hiện tương ứng 54 nội dung Git khác nhau. Vùng trước khai báo package có tên nguồn ở 825 lượt thuộc 94 bản. Có 27 lượt ghi Modified by kèm URL kho ở ba bản. Không tìm thấy URL GitHub đầy đủ của hai nguồn hoặc ngày dạng năm-tháng-ngày trong vùng này. Có 2.728 lượt có chữ copyright nhưng đối chiếu 54 nội dung chỉ thấy tên k4z3x0r trên các dòng đó. Tên nguồn ở thân tệp được kiểm kê riêng trong locket-release-review.tsv.
- Chỉ số trên giúp tìm tệp cần xem xét. Không tự động suy ra quyền tác giả, vi phạm hay mức độ tuân thủ từ việc có hoặc thiếu một chuỗi.

## Ghi công trong thân tệp

Có 22 thẻ có tên nguồn trong thân tệp nhưng không có ở đầu tệp nào trong phạm vi. Cả 22 đều dùng cùng nội dung Git `8c200af587e2ffc144cb2b66fd3032369adf4627` của [CapCameraPhotoResolutionPatch.kt, dòng 22](https://github.com/k4z3x0r/kazexor-patches/blob/be6dcad41ee238e380841ca2b6af08c0acb95b56/patches/src/main/kotlin/app/zaxor/patches/locket/camera/CapCameraPhotoResolutionPatch.kt#L22). Vì vậy số thẻ có ghi tên ở bất kỳ vị trí nào là 116, gồm 94 có ở phần đầu và 22 chỉ có trong thân tệp.

## Hai dẫn chiếu trực tiếp cần giữ

- [AlwaysShowZoomButtonPatch.kt, dòng 3](https://github.com/k4z3x0r/kazexor-patches/blob/4dffbd4a3a14d0fa0e8e0791b0f0d1f3a3764e0d/patches/src/main/kotlin/app/zaxor/patches/locket/camera/AlwaysShowZoomButtonPatch.kt#L3) ghi rõ PR 69. [Bản sửa eede37e8](https://github.com/toidicakhia/morphe-app-patches/commit/eede37e8c849ba5abd8f0ae8f6f59fb1dd624258) có LocketZoomButtonPatch.kt và thời điểm Git 18 giờ 37 ngày 06/12/2026, trước lần thêm của KazeXor lúc 20 giờ 02 cùng ngày, UTC+7.
- [KeepReactionAnimationsPatch.kt, dòng 3](https://github.com/k4z3x0r/kazexor-patches/blob/5423cddaf8f02e45cdff5ca306c9a9c1afb6daf1/patches/src/main/kotlin/app/zaxor/patches/locket/history/KeepReactionAnimationsPatch.kt#L3) chỉ đích danh [34a226fd](https://github.com/toidicakhia/morphe-app-patches/commit/34a226fd17fc22a862c4fadcd34e91c3fd40543c) có LocketReactionAnimationPatch.kt. Mốc nguồn 19 giờ 46 ngày 07/12 trước mốc tích hợp 01 giờ 55 ngày 08/12/2026, UTC+7. Dù phép so sánh dòng dài trong bảng lịch sử cho số 0, dẫn chiếu trực tiếp vẫn có giá trị ghi công.

Giữ trạng thái UNVERIFIED. Chưa xác nhận tác giả của mọi đoạn mã, tính đầy đủ của gói nguồn tương ứng hay hành vi mọi bản phát hành. Không sửa lịch sử Git và không thay thế tài sản.
