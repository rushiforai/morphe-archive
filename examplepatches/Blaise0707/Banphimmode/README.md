<h1 align="center">Gboard Việt+</h1>

<p align="center">
  Bản vá Gboard cho người Việt: sticker từ ảnh của bạn, vuốt gõ kiểu Telex, giữ phím cách để di con trỏ. Không cần root.
</p>

<p align="center">
  <a href="https://github.com/Blaise0707/Banphimmode/releases/latest"><img alt="Bản mới nhất" src="https://img.shields.io/github/v/release/Blaise0707/Banphimmode?label=B%E1%BA%A3n%20m%E1%BB%9Bi&style=for-the-badge"></a>
  <a href="https://morphe.software/add-source?github=Blaise0707/Banphimmode"><img alt="Thêm vào Morphe" src="https://img.shields.io/badge/Morphe-Th%C3%AAm%20ngu%E1%BB%93n-00A8FF?style=for-the-badge"></a>
</p>

## Có gì trong này

- **Sticker từ ảnh của bạn.** Mở bằng nút ở đầu thanh emoji. Thêm bao nhiêu cũng được, có màn quản lý để chọn, xoá, sắp xếp và lưu lại ra Ảnh.
- **Gõ chữ ra sticker.** Gõ `chịu` rồi mở khung sticker là có ngay sticker chữ, bốn màu. Chèn chữ lên sticker có sẵn cũng được.
- **Gắn từ cho sticker.** Gắn `haha` cho một con, gõ haha là nó hiện ở hàng gợi ý.
- **Chia sẻ cả gói sticker** thành một file, người nhận mở file là có đủ.
- **Vuốt gõ kiểu Telex.** Vuốt `nhuw` ra **như**, `nguowif` ra **người**. Vuốt sai thì bấm xoá một lần là mất cả từ. Từ đứng trước giúp đoán từ sau.
- **Nhớ cách bạn viết.** Cụm từ viết 3 lần là được gợi ý, chạm một cái là viết tiếp. Từ riêng của bạn như tên, từ viết tắt cũng vuốt ra được. Chỉ lưu trong máy, tắt hoặc xoá lúc nào cũng được.
- **Gõ Telex dễ hơn.** `dduwojc` ra **được** dù thiếu một chữ w, `bawnggggg` ra **bănggggg** chứ không vỡ dấu.
- **Giữ phím cách để di con trỏ**, như iPhone. Thích thì chuyển sang đổi ngôn ngữ, hoặc tắt hẳn.
- **Giữ phím phẩy để đổi ngôn ngữ**, hoặc để mở sticker.
- **Gõ tắt.** Tự đặt `ntn` thành **như thế nào**.
- **Tính nhẩm.** Gõ `125*3` hiện **= 375** ở hàng gợi ý. Hiểu `250.000*3` là tiền Việt.
- **Sao lưu ra một file**: sticker, gõ tắt, từ đã học, mục đã ghim, cài đặt.
- **Rung phím theo độ mạnh**, nếu máy có loại mô tơ đó.
- **Lắc để hoàn tác.**
- Khung emoji và GIF cao bằng bàn phím, không nhảy khung chat.
- **Bảng nhớ tạm** giữ lâu hơn, lưu nhiều hơn, chọn tất cả để xoá. Và **bàn phím chia đôi**. Hai phần này, phần rung và phần tính toán lấy từ [Gboard-patches](https://github.com/jasonwu1994/Gboard-patches); ai cần các tính năng khác của bản đó thì dùng thẳng nguồn gốc.

## Cài đặt

Cần máy arm64 (hầu hết máy hiện nay) và [Morphe Manager](https://morphe.software).

1. Mở [link thêm nguồn](https://morphe.software/add-source?github=Blaise0707/Banphimmode) trên điện thoại. Hoặc trong Morphe vào **Nguồn vá**, thêm `https://github.com/Blaise0707/Banphimmode`.
2. Tải Gboard **18.8.3.1022711984**, bản arm64-v8a. Khác số bản là không vá được.
3. Trong Morphe chọn Gboard, chọn file vừa tải, giữ nguyên các mục đã tích rồi vá và cài.
4. Vào cài đặt bàn phím của máy, bật **Gboard Việt+** rồi chọn nó.

Bản vá cài song song với Gboard gốc, không đụng tới bản gốc. Cài đặt nằm ở bánh răng trên bàn phím → **Patches** → **Gboard Việt+**.

## Cần biết trước

- Đây là bản chỉnh sửa không chính thức. Nên giữ Gboard gốc và dùng nó khi gõ mật khẩu, ngân hàng.
- Nếu đang dùng nguồn Gboard-patches của jasonwu1994 thì tắt nguồn đó đi, bật cả hai sẽ vá lỗi.
- Messenger tự đổi sticker thành ảnh trong chat nhóm. Đó là do Messenger.
- Gỡ app là mất sticker và cài đặt. Vào **Sao lưu** lưu ra file trước khi gỡ. File đó có cả từ bạn hay gõ, đừng gửi cho người khác; muốn cho sticker thì dùng **Chia sẻ** trong Quản lý sticker.

## Báo lỗi

Vào cuối cài đặt Gboard Việt+, bấm **Chép thông tin kiểm tra**, rồi dán vào một [issue mới](https://github.com/Blaise0707/Banphimmode/issues). Nó chỉ có kích thước, màu, tên các khung và số lần vuốt, không có nội dung bạn gõ.

## Ghi công và giấy phép

Làm bởi **[FINN](https://github.com/Blaise0707)**, dựa trên:

- [Gboard-patches](https://github.com/jasonwu1994/Gboard-patches) của jasonwu1994, chỉnh sửa từ commit `f6e95c0`, từ ngày 22/12/2026.
- [GinType](https://github.com/srwi/GinType) của srwi, cho phần nhận cú vuốt.
- Dữ liệu từ: [FrequencyWords](https://github.com/hermitdave/FrequencyWords), [vietnamese-wordlist](https://github.com/duyet/vietnamese-wordlist), và số lần các tiếng đi cùng nhau đếm từ phụ đề tiếng Việt của TED trong bộ [IWSLT 2015](https://github.com/stefan-it/nmt-en-vi).

Mã nguồn theo giấy phép [GPLv3](LICENSE), xem thêm [NOTICE](NOTICE). Repo này chỉ có bản vá, không có file Gboard. Gboard là của Google, dự án này không liên quan tới Google.
