## [5.4.0](https://github.com/Blaise0707/Banphimmode/releases/tag/v5.4.0) (2026-12-26)

### Tính năng mới

* **Tự chọn giữ phím phẩy để làm gì**: đổi ngôn ngữ, mở sticker của bạn, hoặc mở emoji như Gboard gốc. Chọn xong là phím đổi ngay.
* **Tự chọn giữ phím cách để làm gì**: di con trỏ, đổi ngôn ngữ, hoặc không làm gì.

Cả hai nằm trong cài đặt Gboard Việt+, mục **Gõ phím**.

### Sửa lỗi

* Đã chọn di con trỏ thì giữ phím cách không còn bật bảng ngôn ngữ, kể cả khi Gboard trên máy chưa mở chế độ di con trỏ.

## [5.3.0](https://github.com/Blaise0707/Banphimmode/releases/tag/v5.3.0) (2026-12-22)

### Tính năng mới

* **Giữ phím cách để di con trỏ**, kéo lên xuống trái phải được như iPhone.
* **Giữ phím phẩy để đổi ngôn ngữ.** Nút quả địa cầu thay chỗ nút emoji.
* **Tự sửa ưo thành ươ**: gõ `dduwojc` ra **được**, `nguwoif` ra **người**. Vuốt cũng vậy.
* **Kéo dài chữ vẫn giữ dấu**: `bawnggggg` ra **bănggggg**, `quasaaa` ra **quáaaa**. Từ tiếng Anh không bị ảnh hưởng.
* **Vuốt đoán theo từ đứng trước**: 114 nghìn cặp tiếng Việt hay đi cùng nhau. Thử trên 20 nghìn từ trong câu chat, số từ ra sai giảm gần 1/5.

### Thay đổi

* **Bỏ 40 bản vá không dùng tới** của bản gốc. Còn lại bảng nhớ tạm, chia đôi bàn phím, di con trỏ và phần của Gboard Việt+. Bàn phím phải chạy ít mã hơn mỗi lần vẽ và bấm phím.

### Sửa lỗi

* Nút sticker trên thanh emoji nằm đúng giữa ô tìm kiếm và nút gần đây, không còn đè lên chữ "Tìm kiếm" khi ô tìm kiếm phình ra.
* Đang giữ phím cách mà ngón khác chạm vào chữ thì không còn bị tính là vuốt từ.

## [5.2.3](https://github.com/Blaise0707/Banphimmode/releases/tag/v5.2.3) (2026-12-22)

### Thay đổi

* Viền trắng không còn tự thêm cho mọi sticker. Nhấn giữ sticker rồi bấm nút khung viền để thêm hoặc bỏ, chọn được nhiều cái một lúc.
* Sticker từ ảnh chữ nhật tự bo tròn góc. Ảnh gốc giữ nguyên, ảnh động bỏ qua.

### Sửa lỗi

* **Bàn phím nổi**: khung sticker mở đúng trên bàn phím, không còn phủ kín màn hình, và đi theo khi kéo bàn phím.
* **Xoay ngang**: khung sticker và khung emoji vừa đúng chiều cao, ô sticker tự nhỏ lại để thấy được nhiều hàng.
* **Chia đôi**: vuốt nhận đúng cả hai phím G và hai phím V.
* Đổi chế độ (thường, một tay, nổi, chia đôi, xoay ngang) không còn để lại kích thước của chế độ trước.
* Mở sticker từ menu của bàn phím không còn bị phủ kín màn hình.
* Nút sticker trên thanh emoji tự ẩn khi thanh quá hẹp, thay vì đè lên nút khác.
* Bảng nút của hàng trên cùng hiện đúng chỗ khi bàn phím đang nổi.

## [5.2.1](https://github.com/Blaise0707/Banphimmode/releases/tag/v5.2.1) (2026-12-22)

### Tính năng mới

* **Tự thêm viền trắng cho sticker**, áp dụng cho cả sticker đã có. Ảnh gốc giữ nguyên, tắt được trong cài đặt. Sticker có sẵn viền và ảnh động thì bỏ qua.

### Sửa lỗi

* Nút sticker trên thanh emoji không còn đè lên nút gần đây, và không mất khi chuyển từ GIF về emoji.
* Khung sticker tự đóng khi ẩn bàn phím. Cảm biến lắc cũng tắt ngay lúc đó cho đỡ hao pin.
* Sticker không bị nuốt khi app chat làm mới ô nhập đúng lúc đang gửi.
* Bấm Shift rồi vuốt thì từ được viết hoa.
* Đang tìm kiếm trong bàn phím (emoji, GIF) thì từ vuốt không còn rơi vào khung chat phía sau.
* Khung emoji cao theo khi bàn phím chữ được chỉnh cao lên.
* Gõ tắt nhận cả cụm đứng sau dấu ngoặc hoặc dấu nháy.
* Vuốt lại một từ đã xoá từ lâu không còn ra từ khác.

### Mượt hơn

* Dò màu bàn phím chạy ở luồng nền, không chen vào lúc bắt đầu vuốt.
* Bớt quét giao diện khi lướt emoji, và bớt hỏi app khi gõ từng chữ.

## [5.2.0](https://github.com/Blaise0707/Banphimmode/releases/tag/v5.2.0) (2026-12-22)

### Tính năng mới

* **Sticker từ ảnh của bạn**, mở bằng nút ở đầu thanh emoji.
* **Màn quản lý sticker**: chọn nhiều, xoá, đưa lên đầu, lưu ra Ảnh.
* **Vuốt gõ kiểu Telex**: vuốt `nhuw` ra như, `nguowif` ra người.
* **Gõ tắt** và **lắc để hoàn tác**.
* Khung emoji và GIF cao bằng bàn phím.

Dựa trên Gboard-patches 5.1.1 của jasonwu1994.
