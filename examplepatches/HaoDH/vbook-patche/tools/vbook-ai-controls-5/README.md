# vBook 1.3.1 — AI Controls 5 (ARM64)

Đã tích hợp Hàng đợi AI vào menu ⋮ của chương đang đọc, ngay dưới Cài đặt đọc truyện. Bỏ nút nổi và hộp thoại Android riêng.

Các điều khiển dùng chính thành phần Compose của app: màu nền/chữ, kiểu chữ, bo góc và dấu chọn theo giao diện hiện tại. Có Quay lại, trạng thái, bật/tắt tự chuẩn bị, chọn 3/5 chương, chỉ Wi-Fi, tạm dừng/tiếp tục và hủy hàng đợi. Chọn số chương khi đang tắt chỉ lưu lựa chọn; không tự bắt đầu gọi AI. Chạm dòng trạng thái để cập nhật.

Giữ nguyên khóa API, extension và cache. Extension vẫn là Biên tập 1.6.0 / Local 1.0.2; không cần cài lại. APK cùng chứng chỉ HaoDH, cài đè bản cùng chữ ký.

Đã kiểm tra trên điện thoại: mục mới trong menu chương, mở submenu, chọn số chương/Wi-Fi, tạm dừng/tiếp tục, quay lại menu cũ và không còn nút nổi. Đã khôi phục thiết lập sau thử nghiệm. 21 kiểm thử hành động UI, một kiểm thử hồi quy bật hàng đợi sau khi đổi lựa chọn lúc tắt, và bộ fixture preload gốc đều đạt. Đối chiếu bản sau ký: chỉ classes.dex/classes3.dex thay đổi; tài nguyên, manifest và thư viện ARM64 giữ nguyên.

Giới hạn: trạng thái cập nhật khi mở menu, bấm điều khiển hoặc chạm dòng trạng thái; chưa đổi sang giao diện sáng trên điện thoại người dùng để thử riêng. Các giới hạn căn vị trí theo cụm từ/khởi tạo bố cục của AI Controls4 vẫn giữ nguyên. Không thử gọi AI trả phí trong thao tác kiểm tra điều khiển.

## Build/source

Apply `apply.py <isolated AI4 decoded tree>` for the hash-checked `en2.n` chapter-menu delta. Compile `java/haodh/*.java` with Java8 bytecode target and Android SDK, then D8. Decode helper DEX into a temporary directory. In the target `smali/haodh`, replace all `NativeAiQueue*.smali` and `QueueUi*.smali` with the newly compiled versions (remove old synthetic UI callbacks), retain the existing matching BoundedAiQueue, and copy the handwritten `smali/haodh/QueueMenu.smali` and `QueueAction.smali`. Other AI4 helpers stay intact. Assemble, repack only classes.dex/classes3.dex into the original APK using `tools/vbook-reader-preview/artifact.py`, sign with the existing private key outside this repo, and run `verify.py` against the desired and decoded signed trees.

QueueUi owns labels/actions only; QueueMenu reuses native `yc.c` rows and the existing `en2.n` popup. NativeAiQueue retains its worker and preferences. Its visible cursor is recovered from the reader when enabling after editing disabled options. The activity hook remains a no-op for binary compatibility.

Tests under `checks/ui` compile separately with QueueUi and the test NativeAiQueue stub. Tests under `checks/cursor` compile separately with the real NativeAiQueue/BoundedAiQueue and Android context/log fixtures. Do not merge test classes into the APK. `check-menu.py` accepts a phone uiautomator XML dump and checks the native entry/no-floating-button regression. Production verification rejects the USB fixture engine ID.
