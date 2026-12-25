# Lịch sử và giảm chuông dồn trên 261202903

Đối chiếu `dexdump` trên stock `26.12.02` ARM64 base
`2e4b831e4dd9f9e05864298e4c719998a1e4d4c40e0fa8e0e11dd98223223444` và stock
`26.12.01` base `ed05c24edb0fc3ce3e752a9cf3ebe0bd6d89ab1bbbde47467f0b3857b5fa6b20`.
Trong `classes.dex` của bản mới, đủ các mốc fingerprint trong
`civ.f(int, Notification, zgv)` tại `0x33010c`; bản cũ là
`pzu.f(int, Notification, myu)` tại `0x330a20`.

Cả hai thân hàm có nhánh `uid_changed` dẫn đến `return-void` tại
DEX code-unit offset `0064`; nhánh chấp nhận đi đến `0067`, hoặc qua
nhánh model null tại `0065`. Hai hook đặt tại điểm hội tụ sau kiểm tra,
giữ nguyên đường bỏ qua, thanh ghi tham số và cặp đọc đồng hồ/nhận kết quả.
Không mã hóa tên lớp APK vào selector. Chỉ ghi lịch sử khi người dùng bật;
đường lịch sử còn giữ xử lý che nội dung hội thoại khóa. Cooldown mặc định
tắt và giữ các ngoại lệ cho thông báo cuộc gọi.

Fixture tùy chọn đọc lại cả hai hook, thanh ghi và nhánh nhảy trên từng
APK xác định bằng SHA-256. CI thường không có hai APK này. Nghiệm thu thật:
đổi tài khoản khi có thông báo đến chậm, thử cooldown trong cùng hội thoại,
thử hai hội thoại khác nhau và cuộc gọi, rồi tắt cả hai tùy chọn để xác nhận
không ghi thêm lịch sử và nhịp chuông trở về như gốc.

Lượt `51640299017` đã dừng ở `omega_deep_patch_audit.py --strict`: scanner
không theo lệnh chèn qua helper nhận `MutableMethod` và chuỗi smali. Phần
xác định điểm chèn vẫn dùng chung; hai patch gọi thao tác sửa DEX trực
tiếp trong `execute`, không thêm ngoại lệ vào audit. Fixture trên APK
gốc vẫn cần chạy riêng.

Getter thường gặp nhất không phải điểm gắn đáng tin cho CID:
`civ.f` tại `0x3301c0` lấy `zgv.Q()` để ghi trường `type`, còn
`agv.i(Notification)` trong `classes2.dex` tại `0x3c8818` thực sự đọc
channel ID. Không còn truyền model vào hook lịch sử hoặc đoán CID.
Trong khi bật khóa hội thoại, che tất cả nội dung mới trước khi lưu,
và che nội dung cũ khi hiển thị hoặc xuất. Không sửa dữ liệu cũ trên
đĩa; khi tắt khóa, nội dung được lưu từ trước có thể xem lại. Cần thử
kịch bản khóa riêng trên máy, kể cả xuất lịch sử sau khi bật khóa.
