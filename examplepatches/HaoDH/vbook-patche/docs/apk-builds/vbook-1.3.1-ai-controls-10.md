# vBook 1.3.1 AI10

## Đọc bản dịch đã lưu

Khi mở chương, đọc trực tiếp đúng slot engine trong DbContent trên luồng nền, không gọi extension/provider qua luồng này và không chờ các bước khởi tạo mạng. Kiểm tra lại truyện, chương và cấu hình trước khi đưa kết quả lên trang. Bản xem gốc đến muộn không ghi đè bản đã đọc từ kho. Giữ cách ẩn/hiện tiêu đề chương. Kho bản dịch không bị chỉnh sửa trong lúc đọc. Bản đã tải là ảnh chụp của engine đã dùng; đổi model/prompt không tự dịch lại.

## Khôi phục tên chương

Rà sách đang mở một lần mỗi tiến trình. Chỉ sửa khóa tiêu đề của hai extension HaoDH khi có tiêu đề gốc được nhận diện và tên sai trùng phần đầu nội dung raw/đã dịch. Giữ tên tự đặt hoặc trường hợp không đủ bằng chứng. Sao lưu tên cũ vào __haodh_title_backup/<engine>, ghi đọc lại để kiểm chứng và cập nhật mục lục hiện tại. Giữ tất cả cột chương, nội dung và engine khác.

## Kiểm chứng

Trên SM-S948B, chương6 của Tu Luyện Giản Lược Hóa Công Pháp Bắt Đầu được đọc từ slot đã dịch, hiển thị đúng văn đã biên tập; SHA256 nội dung đưa lên màn hình trùng bản đã lưu: dbf183369e3fbd4154d9f375c72de7d0529d21d5b98f299746d50ba48b881a7c. Mở lại sau khi dừng/khởi động tiến trình vẫn khớp. APK cuối cùng được cài đè và xác nhận lại cùng mã kiểm tra. Mục lục hiện có tên đúng Chương06: Đám dân quê. Lượt rà sách này không còn tên hỏng đủ điều kiện sửa (0), nên không thực hiện một phép sửa giả trên dữ liệu người dùng.

Đã kiểm thử trường hợp sửa dương tính trong kho giả lập: sao lưu, ghi/đọc lại, giữ nguyên cột khác, không sửa tên chưa rõ và không sửa lặp lại; cập nhật giao diện có kiểm tra đúng sách. Toàn bộ nhóm Java và42 kiểm tra tích hợp đạt. Morphe áp trên APK gốc và đối chiếu25.209 lớp stock/116.444 phương thức,51 helper. Chưa kiểm tra thao tác vá qua giao diện Morphe trên điện thoại.

Cùng chứng chỉ với AI9: cài đè, giữ dữ liệu và API key. Không cần đổi extension DeepSeek1.7.1/Local1.1.1.
