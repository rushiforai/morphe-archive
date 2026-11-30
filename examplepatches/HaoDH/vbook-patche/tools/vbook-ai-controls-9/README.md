# vBook 1.3.1 AI9

Sửa cổng màn hình bìa vẫn chờ toàn bộ tác vụ khởi tạo, dù bản xem chương hiện tại đã có và được dàn trang. Chỉ mở cổng khi đúng chương, có nội dung, đã sẵn sàng khởi tạo và chọn extension HaoDH; giữ các cờ/lỗi còn lại của app. Kết quả AI hết hiệu lực trở về bản gốc thay vì hủy coroutine bộ đọc.

Giữ tiêu đề mục lục: không dùng câu đầu AI để ghi tên chương; khi đọc kho AI ưu tiên tên gốc. DeepSeek 1.7.1 (metadata23) và Local1.1.1 (metadata7) giữ dòng tiêu đề chương, gửi riêng thân chương cho AI và dùng tiếp cache cũ. Không xóa API key/bộ nhớ/cache.

Đã tái hiện AI8 trên SM-S948B tại truyện Tu Luyện Giản Lược Hóa Công Pháp Bắt Đầu, chương6: đứng ở bìa. AI9 cùng chứng chỉ cài đè thành công, vào trang có tiêu đề Chương06: Đám dân quê. Đã kiểm tra 89 ca extension giả lập, các nhóm Java/luồng lưu và 41 hợp đồng tích hợp; Morphe đối chiếu toàn bộ25.209 lớp stock/116.444 phương thức,42 lớp helper. Không chủ động chạy lượt biên tập mới trên điện thoại.

Giới hạn: nếu tác vụ AI đang lỗi/chờ, bản gốc dự phòng vẫn hiển thị. Các tiêu đề dịch đã bị ghi sai từ bản cũ chưa tự sửa hàng loạt. Cần cập nhật extension trong vBook, không gỡ cài đặt.
