## [2.0.47.2](https://github.com/MrZen287/zensetting-patches/releases/tag/v2.0.47.2) (2026-12-03)

- Gỡ bản vá Biểu tượng tìm kiếm lấp lánh.

## [2.0.47.1](https://github.com/MrZen287/zensetting-patches/releases/tag/v2.0.47.1) (2026-12-03)

- Bug fix.

## [2.0.47](https://github.com/MrZen287/zensetting-patches/releases/tag/v2.0.47) (2026-12-03)

Hỗ trợ Zalo 26.11.01.

- **Danh sách ghi âm** có bộ lọc cuộc gọi đến/đi và tìm theo tên, kể cả khi gõ không dấu. Màn ngoài gom bản ghi theo hội thoại, chạm để xổ danh sách. Màn trong có hai cột để chọn hội thoại và xem các bản ghi.
- **Zen Setting** có bố cục hai cột trên màn trong. Công tắc **Giao diện Zalo mặc định** khôi phục giao diện gốc và tắt các tính năng có công tắc. Các tính năng luôn bật vẫn hoạt động.
- **Avatar và thanh tab** có công tắc riêng. Thanh tiêu đề chat hiển thị avatar và nhãn phân loại, dùng bộ hiển thị avatar gốc của Zalo cho nhóm.
- **Dock Zen mập mờ** sáng nhẹ hơn ở giao diện sáng. Chỉ báo Tin nhắn lấy số chưa đọc từ tab Tất cả và dock loại bỏ chấm đỏ ở Khám phá.

## [2.0.46](https://github.com/MrZen287/zensetting-patches/releases/tag/v2.0.46) (2026-12-03)

- Bug fix.

## [2.0.45](https://github.com/MrZen287/zensetting-patches/releases/tag/v2.0.45) (2026-12-03)

Hỗ trợ Zalo 26.11.01.

- Ghi cuộc gọi video 1–1 thành MP4 có hình và tiếng. Video mặc định ghi thủ công. Chạm logo Zalo để bắt đầu hoặc dừng ghi thủ công trên cả cuộc gọi thoại và video. Có công tắc tự ghi riêng cho hai loại cuộc gọi.
- Lưu bản ghi theo hội thoại. Khi lưu MP4 thất bại, Zen thử lưu âm thanh và loại các đoạn đã tạm dừng.
- Danh sách ghi âm hiển thị icon camera cạnh IN/OUT, có nền bo góc đồng màu. Mở MP4 bằng nút Phát và quay lại danh sách bằng Back. Căn giữa nút quay lại và Phát/Tạm dừng. Hộp xác nhận xóa có góc bo, viền mờ và màu theo giao diện.
- Ba nút khôi phục phông chữ và âm thanh dùng cùng nền với hàng tương ứng trong Zen Setting.
- Nhấn giữ avatar trong Tin nhắn để chọn GIF, chọn ảnh động có sẵn hoặc dùng lại avatar Zalo. Popup có icon, viền liền qua mũi tên và đổi hướng khi mở phía trên. Tên cạnh avatar dùng 22 sp và độ đậm 850 trên Android 9 trở lên.
- Dock Liquid Glass đồng bộ thứ tự icon, kích thước và hiệu ứng chỉ báo với Blur nhẹ. Các lớp Liquid Glass dùng chung bảng chỉnh độ mờ, khúc xạ, độ phủ màu và ánh cầu vồng.
- Tab phân loại có bảng 8 màu mới, áp dụng cho gạch chân và nhãn hội thoại của Zen.

## [2.0.43](https://github.com/MrZen287/zensetting-patches/releases/tag/v2.0.43) (2026-12-02)

- Tách giao diện thanh tab và dock giữa Blur nhẹ và Liquid Glass. Dock hiển thị icon căn giữa.
- Đưa phễu sang trái ở cả hai giao diện, căn icon theo tab Tất cả và giữ kết quả lọc của Zalo.
- Hiện nhãn màu trên hội thoại đã phân loại. Chạm lại tab đang chọn để đổi màu bằng bảng vạch màu.
- Giữ avatar ở đầu tab Tin nhắn để chọn GIF cục bộ hoặc dùng lại avatar Zalo.
- Đồng bộ nền nút quay lại trong Zen Setting và chỉnh dấu cộng cuối thanh tab.

Hỗ trợ Zalo 26.11.01.

## [2.0.42](https://github.com/MrZen287/zensetting-patches/releases/tag/v2.0.42) (2026-12-02)

- Dock Blur giữ tâm icon cố định, căn vùng chạm theo từng icon và ẩn nhãn dưới icon. Vuốt trong dock dùng hiệu ứng kính di chuyển, co giãn nhẹ và giữ đích khi thả. Vuốt trong vùng nội dung Tin nhắn vẫn chuyển tab hội thoại khi bật Lướt thanh tab.
- Thêm công tắc bóng đổ avatar và tên tài khoản trong Zen Setting, kèm tùy chỉnh độ đậm và độ mờ.
- Ghi âm tự động thử lại khi khởi động thất bại. Nếu bộ mã hóa ngừng trả dữ liệu, bản ghi được lưu dưới dạng WAV.
- Tab hội thoại lưu riêng theo tài khoản. Cấu hình cũ được chuyển cho tài khoản đầu tiên dùng tính năng sau cập nhật.
- Quy trình phát hành yêu cầu unit test đạt trước khi ký và phát hành.

Hỗ trợ Zalo 26.11.01.

## [2.0.41](https://github.com/MrZen287/zensetting-patches/releases/tag/v2.0.41) (2026-12-02)

- Chạm avatar trên tab Tin nhắn để mở trang cá nhân. Chạm tên tài khoản để mở **QR của tôi** theo luồng QR của Zalo. Bỏ hiệu ứng ba ngôi sao trên avatar.
- Căn giữa chữ trong các tab hội thoại, chỉnh lề tab **Tất cả** và căn hai nút **+** thẳng hàng.
- Vuốt thanh tab có quán tính, giảm tốc và co giãn ở mép. Vẫn có thể chạm để chọn tab.
- Thêm công tắc **Sao băng viền tab** trong **Zen Setting → Hội thoại**, kèm tùy chỉnh màu, độ trong suốt và thời gian mỗi vòng. Mặc định bật, xanh Zalo, trong suốt 70%, 5,2 giây mỗi vòng.
- Chỉnh chiều cao ô trong lưới **Liên hệ đã tìm** để tên hiển thị tối đa hai dòng.

Hỗ trợ Zalo 26.11.01.

## [2.0.40](https://github.com/MrZen287/zensetting-patches/releases/tag/v2.0.40) (2026-12-02)

- Sửa lỗi công tắc **Chặn @All trong nhóm đã tắt thông báo** không hiện khi mở Zen Setting trực tiếp từ tab Cá nhân. Công tắc mặc định tắt.

## [2.0.39](https://github.com/MrZen287/zensetting-patches/releases/tag/v2.0.39) (2026-12-02)

- Chặn quảng cáo Zalo Video mặc định, không cần bật công tắc.
- Thêm công tắc tắt thông báo @All và thông báo bắt buộc trong các nhóm đã tắt thông báo. Mặc định tắt.
- Zen Setting hiển thị thông tin bản vá đang dùng và báo khi có bản mới.
- Liquid Glass mặc định tắt. Các công tắc thành phần chỉ xuất hiện khi bật Liquid Glass.
- Ghi âm cuộc gọi có hai chế độ loại trừ nhau: **Ghi tự động** và **Ghi thủ công**. Chế độ thủ công hiển thị nút đỏ trên màn hình cuộc gọi. Đã bỏ mục chuyển bản ghi vào bộ nhớ trong và mẫu tên tệp.
- Bỏ tùy chọn Ẩn Danh bạ. Tab Danh bạ xuất hiện trở lại kể cả khi từng bị ẩn ở bản trước.

Hỗ trợ **Zalo 26.11.01** trên **Android ARM64**. Các tính năng chặn quảng cáo Zalo Video và tắt thông báo @All dựa trên Nezumi 1.9.0.

## [2.0.38](https://github.com/MrZen287/zensetting-patches/releases/tag/v2.0.38) (2026-12-02)

Khôi phục mặc định theo Zen 2.0.35 cho lượt cài mới. Khi nâng cấp, chỉ đặt công tắc chính Liquid Glass về tắt một lần. Các lựa chọn đã lưu khác được giữ. Giữ bản sửa màu tiêu đề Zen Setting.

## [2.0.37](https://github.com/MrZen287/zensetting-patches/releases/tag/v2.0.37) (2026-12-02)

Khi cài mới hoặc nâng cấp lên 2.0.37, Zen đặt lại các công tắc về tắt một lần và dùng bố cục mặc định. Có thể bật từng mục trong Zen Setting. Các bản vá luôn hoạt động và không có công tắc vẫn được giữ.

## [2.0.36](https://github.com/MrZen287/zensetting-patches/releases/tag/v2.0.36) (2026-12-02)

Sửa cách Zen Setting đọc màu tiêu đề. Nếu giao diện Zalo cung cấp ảnh nền thay cho tài nguyên màu, Zen dùng màu dự phòng. Hỗ trợ Zalo 26.11.01 trên Android ARM64.

## [2.0.35](https://github.com/MrZen287/zensetting-patches/releases/tag/v2.0.35) (2026-12-02)

Sửa cách Zen Setting đọc màu tiêu đề. Khi giao diện Zalo cung cấp ảnh nền thay cho màu, Zen dùng màu dự phòng.

Avatar đầu màn Tin nhắn có kích thước 44 dp và được căn lại theo cột avatar hội thoại. Blur nhẹ bật mặc định. Hỗ trợ Zalo 26.11.01 trên Android ARM64.

## [2.0.34](https://github.com/MrZen287/zensetting-patches/tree/v2.0.34) (2026-12-02)

### Thay đổi trong 2.0.34

- Kéo trực tiếp trên thanh phân loại để cuộn qua các tab. Chạm để chọn. Vuốt ngang trong danh sách hội thoại để chuyển tab khi bật Lướt thanh tab.
- Giới hạn vùng vẽ của tab cuộn để chữ không chồng lên tab Tất cả.
- Icon của tab đang chọn trên dock lớn hơn 25%.
- Blur nhẹ vẫn bật mặc định. Hỗ trợ Zalo 26.11.01 trên Android ARM64.

### Danh sách 48 bản vá

- **Biểu tượng tìm kiếm lấp lánh** — Đổi hiệu ứng kính lúp khi có tin nhắn ẩn.
- **Bảng chọn cảm xúc** — Mở rộng lựa chọn cảm xúc cho tin nhắn.
- **Bỏ giới hạn tin nhắn nhanh** — Bỏ giới hạn số lượng mẫu tin nhắn nhanh.
- **Bỏ giới hạn tuổi media khi sao lưu** — Bỏ giới hạn theo thời gian của tệp media khi sao lưu.
- **Bỏ quyền mã quảng cáo** — Xóa quyền truy cập mã quảng cáo Android.
- **Chặn quảng cáo** — Tắt các vị trí quảng cáo được bản vá hỗ trợ.
- **Cửa sổ chat nổi** — Hiện cửa sổ chat nổi thay cho bong bóng Android.
- **Ghi âm cuộc gọi** — Ghi âm tự động hoặc chạm nút ghi âm tròn trên màn hình cuộc gọi để ghi thủ công. Mở bản ghi từ hội thoại.
- **Giữ quyền mở media hết hạn** — Giữ khả năng mở ảnh và video còn lưu trên máy.
- **Giữ tin nhắn đã thu hồi** — Giữ bản tin nhắn đã nhận trên thiết bị khi người gửi thu hồi.
- **Gửi ảnh chất lượng gốc** — Thêm tùy chọn gửi ảnh dưới dạng tệp gốc.
- **Lưu ảnh và video** — Thêm tùy chọn lưu ảnh và video từ các màn hình được hỗ trợ.
- **Lưới liên hệ đã tìm** — Hiển thị tối đa 10 liên hệ đã tìm trong Global Search V3 theo lưới 5 cột × 2 hàng, giữ thao tác mở liên hệ và sửa lịch sử.
- **Lọc thông báo khuyến mãi** — Ẩn các thông báo quảng bá được nhận diện.
- **Menu hội thoại kính lỏng** — Làm mờ nền menu khi nhấn giữ một hội thoại. Dùng cùng công tắc Kính lỏng trong Zen Setting.
- **Màn chat kính lỏng** — Áp dụng kính lỏng cho thanh đầu cuộc trò chuyện và thanh soạn tin và màn tìm kiếm, dùng chung thông số với dock trong Zen Setting.
- **Mở liên kết bằng trình duyệt ngoài** — Mở liên kết trong trình duyệt của thiết bị.
- **Nhật ký lỗi Zen** — Ghi lỗi và cho phép xuất nhật ký trong Zen Setting.
- **Nền đen màn hình gọi** — Thêm tùy chọn nền đen khi gọi ở chế độ tối.
- **Sao lưu Drive qua microG** — Hỗ trợ đăng nhập và sao lưu Google Drive khi dùng microG.
- **Tab hội thoại tùy chọn** — Ghim tab Tất cả để xem mọi hội thoại theo màu nhóm. Tạo tối đa 8 tab tùy chỉnh, có huy hiệu đỏ báo tin chưa đọc riêng và tổng số ở Tất cả. Nhấn giữ tab để đổi tên, kéo thả sắp xếp hoặc chọn xóa nhiều tab. Nhấn giữ hội thoại rồi chọn Chuyển sang tab… để mở bảng thư mục trượt bên phải và chuyển ngay khi chạm tên tab. Chạm ngoài để lùi từng tầng. Thanh tab và các bảng chọn dùng kính nhẹ theo chế độ sáng hoặc tối. Bấm tab để hiện sao vàng trong 3 giây. Khi bật tính năng, ẩn tab Khác, mục Chuyển sang Khác và nút phễu. Bật hoặc tắt trong Zen Setting → Hội thoại, rồi khởi động lại Zalo.
- **Thanh điều hướng kính lỏng** — Biến thanh tab thành dock nổi, làm mờ nội dung cuộn phía sau. Có thể bật, tắt và tùy chỉnh trong Zen Setting.
- **Thông báo tin nhắn người lạ** — Cho phép nhận thông báo khi người lạ nhắn tin.
- **Tùy chỉnh bảo vệ trò chuyện** — Thêm tùy chọn điều chỉnh giới hạn bảo vệ trong hội thoại.
- **Tùy chỉnh âm báo** — Đổi âm báo tin nhắn và nhạc chuông cuộc gọi.
- **Tương thích chữ ký APK** — Bản vá phụ thuộc cho APK Zalo được ký lại bằng Morphe.
- **Tạo bản Zalo thứ hai** — Đổi tên gói để cài song song với Zalo hiện có.
- **Tắt thu thập dữ liệu chẩn đoán** — Tắt gửi dữ liệu đo lường và báo cáo lỗi tự động.
- **Viền sao băng cho avatar** — Thêm viền ánh sáng chuyển động và tùy chọn màu.
- **Xem trạng thái hoạt động riêng tư** — Tùy chỉnh việc chia sẻ trạng thái hoạt động của bạn.
- **Đánh dấu đã đọc từ thông báo** — Thêm thao tác đánh dấu đã đọc ngay trên thông báo.
- **Định dạng chữ trong tin nhắn** — Thêm nút Aa để in đậm, nghiêng, gạch chân, đổi cỡ chữ, màu và tạo danh sách ngay trong ô soạn tin.
- **Đổi biểu tượng Zalo** — Chọn biểu tượng Gốc, Thiên nhiên, Glitch, Pixel hoặc dùng ảnh của bạn. Biểu tượng màn hình mở và thông báo thay đổi theo lựa chọn.
- **Đổi phông chữ** — Dùng phông chữ tùy chọn trong Zalo.
- **Ẩn Business Box** — Ẩn Business Box trong tab Tin nhắn.
- **Ẩn Media Box** — Ẩn Media Box trong tab Tin nhắn.
- **Ẩn hội thoại zStyle** — Ẩn hội thoại zStyle khỏi danh sách tin nhắn.
- **Ẩn nội dung tài trợ** — Ẩn các vị trí nội dung tài trợ được nhận diện.
- **Ẩn quảng cáo Nhật ký** — Ẩn quảng cáo trên trang Nhật ký.
- **Ẩn quảng cáo trong Tin nhắn** — Ẩn vị trí quảng cáo trong danh sách hội thoại.
- **Ẩn tab điều hướng** — Chọn các tab muốn ẩn trên thanh điều hướng.
- **Ẩn thông báo kết thúc cuộc gọi** — Ẩn thông báo nhỏ khi bên kia kết thúc cuộc gọi.
- **Ẩn trạng thái đang nhập** — Thêm tùy chọn ẩn báo hiệu đang nhập tin nhắn.
- **Ẩn trạng thái đã nhận** — Thêm tùy chọn ẩn xác nhận đã nhận tin.
- **Ẩn trạng thái đã xem** — Thêm tùy chọn ẩn xác nhận đã xem tin nhắn.
- **Ẩn tài khoản OA** — Tùy chỉnh hiển thị hội thoại OA trong tab Tin nhắn.
- **Ẩn zBusiness và zStyle** — Ẩn zBusiness và zStyle trong tab Cá nhân và thêm lối vào Zen Setting.

## [2.0.33](https://github.com/MrZen287/zensetting-patches/tree/v2.0.33) (2026-12-02)

### Giao diện

- **Blur nhẹ bật mặc định.** Vào Zen Setting → Giao diện để chọn Blur nhẹ, Liquid Glass hoặc giao diện Zalo mặc định.
- Thanh phân loại dùng chung màu nền, mức mờ, viền và bóng với dock Blur. Tab đang chọn có viền và bóng riêng. Hai mép khung thanh tab cách đều nhau.
- Dock Blur có icon chưa chọn màu đen ở giao diện sáng và màu trắng ở giao diện tối. Huy hiệu Tin nhắn có quầng đỏ nháy chậm đến khi hết tin chưa đọc.
- Đầu màn Tin nhắn có avatar, tên và ba nút Tìm kiếm, QR và dấu cộng. Chạm avatar để hiện ba sao trong 10 giây.
- Tab hội thoại hỗ trợ đổi tên, kéo thả, chuyển hội thoại và đếm tin chưa đọc. Global Search V3 hiện tối đa 10 liên hệ gần đây.

Hỗ trợ **Zalo 26.11.01 trên Android ARM64**.

### Danh sách 48 bản vá

- **Biểu tượng tìm kiếm lấp lánh** — Đổi hiệu ứng kính lúp khi có tin nhắn ẩn.
- **Bảng chọn cảm xúc** — Mở rộng lựa chọn cảm xúc cho tin nhắn.
- **Bỏ giới hạn tin nhắn nhanh** — Bỏ giới hạn số lượng mẫu tin nhắn nhanh.
- **Bỏ giới hạn tuổi media khi sao lưu** — Bỏ giới hạn theo thời gian của tệp media khi sao lưu.
- **Bỏ quyền mã quảng cáo** — Xóa quyền truy cập mã quảng cáo Android.
- **Chặn quảng cáo** — Tắt các vị trí quảng cáo được bản vá hỗ trợ.
- **Cửa sổ chat nổi** — Hiện cửa sổ chat nổi thay cho bong bóng Android.
- **Ghi âm cuộc gọi** — Ghi âm tự động hoặc chạm nút ghi âm tròn trên màn hình cuộc gọi để ghi thủ công. Mở bản ghi từ hội thoại.
- **Giữ quyền mở media hết hạn** — Giữ khả năng mở ảnh và video còn lưu trên máy.
- **Giữ tin nhắn đã thu hồi** — Giữ bản tin nhắn đã nhận trên thiết bị khi người gửi thu hồi.
- **Gửi ảnh chất lượng gốc** — Thêm tùy chọn gửi ảnh dưới dạng tệp gốc.
- **Lưu ảnh và video** — Thêm tùy chọn lưu ảnh và video từ các màn hình được hỗ trợ.
- **Lưới liên hệ đã tìm** — Hiển thị tối đa 10 liên hệ đã tìm trong Global Search V3 theo lưới 5 cột × 2 hàng, giữ thao tác mở liên hệ và sửa lịch sử.
- **Lọc thông báo khuyến mãi** — Ẩn các thông báo quảng bá được nhận diện.
- **Menu hội thoại kính lỏng** — Làm mờ nền menu khi nhấn giữ một hội thoại. Dùng cùng công tắc Kính lỏng trong Zen Setting.
- **Màn chat kính lỏng** — Áp dụng kính lỏng cho thanh đầu cuộc trò chuyện và thanh soạn tin và màn tìm kiếm, dùng chung thông số với dock trong Zen Setting.
- **Mở liên kết bằng trình duyệt ngoài** — Mở liên kết trong trình duyệt của thiết bị.
- **Nhật ký lỗi Zen** — Ghi lỗi và cho phép xuất nhật ký trong Zen Setting.
- **Nền đen màn hình gọi** — Thêm tùy chọn nền đen khi gọi ở chế độ tối.
- **Sao lưu Drive qua microG** — Hỗ trợ đăng nhập và sao lưu Google Drive khi dùng microG.
- **Tab hội thoại tùy chọn** — Ghim tab Tất cả để xem mọi hội thoại theo màu nhóm. Tạo tối đa 8 tab tùy chỉnh, có huy hiệu đỏ báo tin chưa đọc riêng và tổng số ở Tất cả. Nhấn giữ tab để đổi tên, kéo thả sắp xếp hoặc chọn xóa nhiều tab. Nhấn giữ hội thoại rồi chọn Chuyển sang tab… để mở bảng thư mục trượt bên phải và chuyển ngay khi chạm tên tab. Chạm ngoài để lùi từng tầng. Thanh tab và các bảng chọn dùng kính nhẹ theo chế độ sáng hoặc tối. Bấm tab để hiện sao vàng trong 3 giây. Khi bật tính năng, ẩn tab Khác, mục Chuyển sang Khác và nút phễu. Bật hoặc tắt trong Zen Setting → Hội thoại, rồi khởi động lại Zalo.
- **Thanh điều hướng kính lỏng** — Biến thanh tab thành dock nổi, làm mờ nội dung cuộn phía sau. Có thể bật, tắt và tùy chỉnh trong Zen Setting.
- **Thông báo tin nhắn người lạ** — Cho phép nhận thông báo khi người lạ nhắn tin.
- **Tùy chỉnh bảo vệ trò chuyện** — Thêm tùy chọn điều chỉnh giới hạn bảo vệ trong hội thoại.
- **Tùy chỉnh âm báo** — Đổi âm báo tin nhắn và nhạc chuông cuộc gọi.
- **Tương thích chữ ký APK** — Bản vá phụ thuộc cho APK Zalo được ký lại bằng Morphe.
- **Tạo bản Zalo thứ hai** — Đổi tên gói để cài song song với Zalo hiện có.
- **Tắt thu thập dữ liệu chẩn đoán** — Tắt gửi dữ liệu đo lường và báo cáo lỗi tự động.
- **Viền sao băng cho avatar** — Thêm viền ánh sáng chuyển động và tùy chọn màu.
- **Xem trạng thái hoạt động riêng tư** — Tùy chỉnh việc chia sẻ trạng thái hoạt động của bạn.
- **Đánh dấu đã đọc từ thông báo** — Thêm thao tác đánh dấu đã đọc ngay trên thông báo.
- **Định dạng chữ trong tin nhắn** — Thêm nút Aa để in đậm, nghiêng, gạch chân, đổi cỡ chữ, màu và tạo danh sách ngay trong ô soạn tin.
- **Đổi biểu tượng Zalo** — Chọn biểu tượng Gốc, Thiên nhiên, Glitch, Pixel hoặc dùng ảnh của bạn. Biểu tượng màn hình mở và thông báo thay đổi theo lựa chọn.
- **Đổi phông chữ** — Dùng phông chữ tùy chọn trong Zalo.
- **Ẩn Business Box** — Ẩn Business Box trong tab Tin nhắn.
- **Ẩn Media Box** — Ẩn Media Box trong tab Tin nhắn.
- **Ẩn hội thoại zStyle** — Ẩn hội thoại zStyle khỏi danh sách tin nhắn.
- **Ẩn nội dung tài trợ** — Ẩn các vị trí nội dung tài trợ được nhận diện.
- **Ẩn quảng cáo Nhật ký** — Ẩn quảng cáo trên trang Nhật ký.
- **Ẩn quảng cáo trong Tin nhắn** — Ẩn vị trí quảng cáo trong danh sách hội thoại.
- **Ẩn tab điều hướng** — Chọn các tab muốn ẩn trên thanh điều hướng.
- **Ẩn thông báo kết thúc cuộc gọi** — Ẩn thông báo nhỏ khi bên kia kết thúc cuộc gọi.
- **Ẩn trạng thái đang nhập** — Thêm tùy chọn ẩn báo hiệu đang nhập tin nhắn.
- **Ẩn trạng thái đã nhận** — Thêm tùy chọn ẩn xác nhận đã nhận tin.
- **Ẩn trạng thái đã xem** — Thêm tùy chọn ẩn xác nhận đã xem tin nhắn.
- **Ẩn tài khoản OA** — Tùy chỉnh hiển thị hội thoại OA trong tab Tin nhắn.
- **Ẩn zBusiness và zStyle** — Ẩn zBusiness và zStyle trong tab Cá nhân và thêm lối vào Zen Setting.

## [2.0.32](https://github.com/MrZen287/zensetting-patches/tree/v2.0.32) (2026-12-02)

### Giao diện và cách dùng

- **Blur nhẹ bật mặc định.** Vào Zen Setting → Giao diện để chọn Blur nhẹ, Liquid Glass hoặc Giao diện Zalo mặc định. Liquid Glass có công tắc riêng cho Dock, Chat, Thanh tab và Tin nhắn.
- **Dock Blur** rộng 75%, có viền mỏng, tab đang chọn sáng hơn và có bóng nhẹ. Icon chưa chọn màu đen ở giao diện sáng, màu trắng ở giao diện tối. Huy hiệu Tin nhắn có quầng đỏ nhỏ, nháy chậm đến khi hết tin chưa đọc.
- **Đầu màn Tin nhắn** có avatar, tên và ba nút Tìm kiếm, QR, dấu cộng. Chạm avatar để hiện ba sao trong 10 giây. Kính lúp lấp lánh khi có tin nhắn ẩn.
- **Tab hội thoại tùy chọn** hỗ trợ đổi tên, kéo thả, chuyển hội thoại qua menu và đếm tin chưa đọc. Mục Tất cả hiển thị màu của hội thoại đã phân loại.
- **Global Search V3** hiển thị tối đa 10 liên hệ gần đây theo lưới 5 cột × 2 hàng.

Hỗ trợ **Zalo 26.11.01 trên Android ARM64**.

### Danh sách 48 bản vá có trong gói

- **Biểu tượng tìm kiếm lấp lánh** — Đổi hiệu ứng kính lúp khi có tin nhắn ẩn.
- **Bảng chọn cảm xúc** — Mở rộng lựa chọn cảm xúc cho tin nhắn.
- **Bỏ giới hạn tin nhắn nhanh** — Bỏ giới hạn số lượng mẫu tin nhắn nhanh.
- **Bỏ giới hạn tuổi media khi sao lưu** — Bỏ giới hạn theo thời gian của tệp media khi sao lưu.
- **Bỏ quyền mã quảng cáo** — Xóa quyền truy cập mã quảng cáo Android.
- **Chặn quảng cáo** — Tắt các vị trí quảng cáo được bản vá hỗ trợ.
- **Cửa sổ chat nổi** — Hiện cửa sổ chat nổi thay cho bong bóng Android.
- **Ghi âm cuộc gọi** — Ghi âm tự động hoặc chạm nút ghi âm tròn trên màn hình cuộc gọi để ghi thủ công. Mở bản ghi từ hội thoại.
- **Giữ quyền mở media hết hạn** — Giữ khả năng mở ảnh và video còn lưu trên máy.
- **Giữ tin nhắn đã thu hồi** — Giữ bản tin nhắn đã nhận trên thiết bị khi người gửi thu hồi.
- **Gửi ảnh chất lượng gốc** — Thêm tùy chọn gửi ảnh dưới dạng tệp gốc.
- **Lưu ảnh và video** — Thêm tùy chọn lưu ảnh và video từ các màn hình được hỗ trợ.
- **Lưới liên hệ đã tìm** — Hiển thị tối đa 10 liên hệ đã tìm trong Global Search V3 theo lưới 5 cột × 2 hàng, giữ thao tác mở liên hệ và sửa lịch sử.
- **Lọc thông báo khuyến mãi** — Ẩn các thông báo quảng bá được nhận diện.
- **Menu hội thoại kính lỏng** — Làm mờ nền menu khi nhấn giữ một hội thoại. Dùng cùng công tắc Kính lỏng trong Zen Setting.
- **Màn chat kính lỏng** — Áp dụng kính lỏng cho thanh đầu cuộc trò chuyện và thanh soạn tin và màn tìm kiếm, dùng chung thông số với dock trong Zen Setting.
- **Mở liên kết bằng trình duyệt ngoài** — Mở liên kết trong trình duyệt của thiết bị.
- **Nhật ký lỗi Zen** — Ghi lỗi và cho phép xuất nhật ký trong Zen Setting.
- **Nền đen màn hình gọi** — Thêm tùy chọn nền đen khi gọi ở chế độ tối.
- **Sao lưu Drive qua microG** — Hỗ trợ đăng nhập và sao lưu Google Drive khi dùng microG.
- **Tab hội thoại tùy chọn** — Ghim tab Tất cả để xem mọi hội thoại theo màu nhóm. Tạo tối đa 8 tab tùy chỉnh, có huy hiệu đỏ báo tin chưa đọc riêng và tổng số ở Tất cả. Nhấn giữ tab để đổi tên, kéo thả sắp xếp hoặc chọn xóa nhiều tab. Nhấn giữ hội thoại rồi chọn Chuyển sang tab… để mở bảng thư mục trượt bên phải và chuyển ngay khi chạm tên tab. Chạm ngoài để lùi từng tầng. Thanh tab và các bảng chọn dùng kính nhẹ theo chế độ sáng hoặc tối. Bấm tab để hiện sao vàng trong 3 giây. Khi bật tính năng, ẩn tab Khác, mục Chuyển sang Khác và nút phễu. Bật hoặc tắt trong Zen Setting → Hội thoại, rồi khởi động lại Zalo.
- **Thanh điều hướng kính lỏng** — Biến thanh tab thành dock nổi, làm mờ nội dung cuộn phía sau. Có thể bật, tắt và tùy chỉnh trong Zen Setting.
- **Thông báo tin nhắn người lạ** — Cho phép nhận thông báo khi người lạ nhắn tin.
- **Tùy chỉnh bảo vệ trò chuyện** — Thêm tùy chọn điều chỉnh giới hạn bảo vệ trong hội thoại.
- **Tùy chỉnh âm báo** — Đổi âm báo tin nhắn và nhạc chuông cuộc gọi.
- **Tương thích chữ ký APK** — Bản vá phụ thuộc cho APK Zalo được ký lại bằng Morphe.
- **Tạo bản Zalo thứ hai** — Đổi tên gói để cài song song với Zalo hiện có.
- **Tắt thu thập dữ liệu chẩn đoán** — Tắt gửi dữ liệu đo lường và báo cáo lỗi tự động.
- **Viền sao băng cho avatar** — Thêm viền ánh sáng chuyển động và tùy chọn màu.
- **Xem trạng thái hoạt động riêng tư** — Tùy chỉnh việc chia sẻ trạng thái hoạt động của bạn.
- **Đánh dấu đã đọc từ thông báo** — Thêm thao tác đánh dấu đã đọc ngay trên thông báo.
- **Định dạng chữ trong tin nhắn** — Thêm nút Aa để in đậm, nghiêng, gạch chân, đổi cỡ chữ, màu và tạo danh sách ngay trong ô soạn tin.
- **Đổi biểu tượng Zalo** — Chọn biểu tượng Gốc, Thiên nhiên, Glitch, Pixel hoặc dùng ảnh của bạn. Biểu tượng màn hình mở và thông báo thay đổi theo lựa chọn.
- **Đổi phông chữ** — Dùng phông chữ tùy chọn trong Zalo.
- **Ẩn Business Box** — Ẩn Business Box trong tab Tin nhắn.
- **Ẩn Media Box** — Ẩn Media Box trong tab Tin nhắn.
- **Ẩn hội thoại zStyle** — Ẩn hội thoại zStyle khỏi danh sách tin nhắn.
- **Ẩn nội dung tài trợ** — Ẩn các vị trí nội dung tài trợ được nhận diện.
- **Ẩn quảng cáo Nhật ký** — Ẩn quảng cáo trên trang Nhật ký.
- **Ẩn quảng cáo trong Tin nhắn** — Ẩn vị trí quảng cáo trong danh sách hội thoại.
- **Ẩn tab điều hướng** — Chọn các tab muốn ẩn trên thanh điều hướng.
- **Ẩn thông báo kết thúc cuộc gọi** — Ẩn thông báo nhỏ khi bên kia kết thúc cuộc gọi.
- **Ẩn trạng thái đang nhập** — Thêm tùy chọn ẩn báo hiệu đang nhập tin nhắn.
- **Ẩn trạng thái đã nhận** — Thêm tùy chọn ẩn xác nhận đã nhận tin.
- **Ẩn trạng thái đã xem** — Thêm tùy chọn ẩn xác nhận đã xem tin nhắn.
- **Ẩn tài khoản OA** — Tùy chỉnh hiển thị hội thoại OA trong tab Tin nhắn.
- **Ẩn zBusiness và zStyle** — Ẩn zBusiness và zStyle trong tab Cá nhân và thêm lối vào Zen Setting.

## [2.0.31](https://github.com/MrZen287/zensetting-patches/tree/v2.0.31) (2026-12-02)

- Blur nhẹ bật mặc định. Có công tắc riêng để chọn Liquid Glass hoặc giao diện Zalo mặc định.
- Đầu màn Tin nhắn có avatar, tên và cụm nút Tìm kiếm, QR và dấu cộng. Chạm avatar để hiện ba ngôi sao trong 10 giây.
- Dock Blur gọn, có viền mỏng và nền nổi cho tab đang chọn. Huy hiệu Tin nhắn có quầng đỏ nháy nhẹ đến khi đọc hết.
- Thanh phân loại giữ màu từng tab. Global Search V3 hiển thị tối đa 10 liên hệ gần đây.

## [2.0.30](https://github.com/MrZen287/zensetting-patches/tree/v2.0.30) (2026-12-02)

- Đưa avatar và tên hồ sơ lên đầu màn Tin nhắn.
- Thu gọn tìm kiếm thành nút kính lúp, căn đều với QR và dấu cộng.
- Thêm bóng nhẹ cho tên hồ sơ.

## [2.0.29](https://github.com/MrZen287/zensetting-patches/tree/v2.0.29) (2026-12-02)

- Lưới liên hệ đã tìm hiển thị tối đa 20 liên hệ trong 5 cột và 4 hàng.
- Tăng chiều cao thanh tìm kiếm kính và đường kính các nút tròn đi kèm thêm 4 px.

## [2.0.28](https://github.com/MrZen287/zensetting-patches/tree/v2.0.28) (2026-12-02)

- Thêm nhóm Liquid Glass trong Zen Setting với công tắc riêng cho dock, màn Tin nhắn và thanh tab.
- Áp dụng kính cho đầu cuộc trò chuyện, ô soạn tin và màn tìm kiếm. Căn lại tên, trạng thái truy cập, nút ảnh và khoảng cách các cụm điều khiển.
- Thêm tùy chọn lướt ngang để đổi tab hội thoại với nội dung và miếng kính trượt đồng bộ.
- Đổi tên Pro Setting thành Zen Setting và đưa mục Bản ghi cuộc gọi lên đầu.

## [2.0.12](https://github.com/MrZen287/zensetting-patches/releases/tag/v2.0.12) (2026-12-01)

- Danh sách ghi âm có giao diện mới, chia sẻ toàn bộ, ô chọn bên trái, nút xóa bên phải và tên tệp tiếng Việt không dấu.
- Danh bạ có thanh lọc kính, hiệu ứng kính ở hàng chữ cái ghim và nút Nhóm viền tròn.
- Ô tìm kiếm và thanh tab cao 36 dp. Tab Tin nhắn đồng chiều rộng và mờ dần ở mép cuộn.
- Hiện lại zCloud trong tab Tôi.

## [2.0.7](https://github.com/MrZen287/zensetting-patches/releases/tag/v2.0.7) (2026-12-01) · Zalo Liquid Glass

Zalo Liquid Glass cho Zalo 26.11.01 trên Android ARM64.

- Dock nổi căn giữa, thu còn khoảng 80% chiều rộng. Thứ tự Danh bạ → Tin nhắn → Khám phá → Tôi. Mở mặc định Tin nhắn.
- Kính xanh trượt giữa các tab hội thoại. Dock có sao lấp lánh khi chạm hoặc kéo để đổi tab. Thêm kính cho thanh tìm kiếm chính, QR và dấu cộng.
- Giữ huy hiệu số tin chưa đọc, bỏ quầng đỏ. Ẩn huy hiệu N đỏ ở Khám phá.
- Thanh soạn xếp theo thứ tự … → Aa → mic → ảnh, giữ kích thước gốc của mic.
- Mặc định kính mới gồm độ mờ 8 dp, khúc xạ 24 dp, độ phủ sáng 80% và ánh cầu vồng 100%.

## [2.0.6](https://github.com/MrZen287/zensetting-patches/releases/tag/v2.0.6) (2026-12-01)

### Tính năng và sửa lỗi

Hỗ trợ Zalo **26.11.01** trên Android ARM64.

- **Ghi âm cuộc gọi** có hai chế độ. Bật công tắc để tự ghi. Tắt công tắc để hiện nút tròn trên màn gọi. Bấm một lần để bắt đầu, bấm lần nữa để dừng. Sóng đỏ lan từ nút trong 3 giây khi bắt đầu ghi thành công.
- Sửa lỗi văng khi đóng màn gọi sau khi ghi âm thủ công.
- Màn Tin nhắn mặc định mở tab **Tất cả**. Thanh tab dùng giao diện kính của Zen 2.0.5.
- Gộp hai công tắc **Ẩn tab Khám phá** trong Pro Setting thành một.

## [2.0.5](https://github.com/MrZen287/zensetting-patches/releases/tag/v2.0.5) (2026-11-30)

### Tính năng và sửa lỗi

Hỗ trợ Zalo **26.11.01** trên Android ARM64.

- **Chuyển sang tab…** nằm đầu menu nhấn giữ. Bảng thư mục bên phải trượt mở, các mục hiện lần lượt và đóng với hiệu ứng mờ dần.
- Chạm ngoài bảng thư mục để quay lại menu nhấn giữ. Chạm ngoài lần nữa để về danh sách tin nhắn.
- Ẩn tab **Khác**, mục chuyển sang **Khác** và nút lọc khi bật tab hội thoại tùy chọn. Các hội thoại vẫn xem được trong **Tất cả**.
- Thanh tab và các bảng chọn dùng tông kính trầm hơn ở chế độ tối.

## [2.0.4](https://github.com/MrZen287/zensetting-patches/releases/tag/v2.0.4) (2026-11-30)

### Tính năng và sửa lỗi

Hỗ trợ Zalo **26.11.01** trên Android ARM64.

- Thêm công tắc **Tab hội thoại tùy chọn** trong **Pro Setting → Hội thoại**. Khởi động lại Zalo để áp dụng.
- Đưa hiệu ứng kính trên thanh tab về kiểu nhẹ của 2.0.3 Internal 1.
- Đồng bộ bảng **Chuyển hội thoại vào tab** với bảng **Tuỳ chọn**, gồm tiêu đề xanh và nền kính theo màu từng tab.

## [2.0.3](https://github.com/MrZen287/zensetting-patches/releases/tag/v2.0.3) (2026-11-30)

### Tính năng và sửa lỗi

Hỗ trợ Zalo **26.11.01** trên Android ARM64.

- Thanh tab bo tròn hơn, có lớp kính bóng và viền sáng theo màu từng tab. Tab **Tất cả** dùng kính xanh Zalo.
- Danh sách tab trong **Tuỳ chọn** dùng cùng hiệu ứng kính.
- Điều chỉnh lớp hiển thị thanh tab để tránh dòng hội thoại đầu che mép dưới.

## [2.0.2](https://github.com/MrZen287/zensetting-patches/releases/tag/v2.0.2) (2026-11-30)

### Tính năng và sửa lỗi

Hỗ trợ Zalo **26.11.01** trên Android ARM64.

- Ghim tab **Tất cả** màu xanh Zalo. Hội thoại trong tab này có màu của nhóm tương ứng. **Ưu tiên** và **Khác** nằm sau các tab tùy chỉnh.
- Huy hiệu đỏ hiển thị số tin chưa đọc trên từng tab. **Tất cả** cộng số tin từ các tab và dùng huy hiệu cùng kích thước.
- Nhấn giữ tab để mở **Tuỳ chọn**, đổi tên, kéo tay nắm **☰** để sắp xếp hoặc nhấn giữ một dòng để chọn xóa nhiều tab.
- Bấm một tab để hiện sao vàng trong 3 giây.

## [2.0.1](https://github.com/MrZen287/zensetting-patches/releases/tag/v2.0.1) (2026-11-30)

### Tính năng và sửa lỗi

Hỗ trợ Zalo **26.11.01** (Android ARM64).

- Thêm tối đa 8 tab hội thoại tùy chỉnh, mỗi tab có tên, màu và số tin chưa đọc riêng.
- Nhấn giữ hội thoại → **Thêm vào tab** để chuyển. Dấu **+** được ghim cạnh nút lọc.
- Nhấn giữ tab → **Sắp xếp tab**, kéo tay nắm **☰** lên hoặc xuống. Thứ tự tự lưu khi thả.
- Popup **Đổi tên tab** và **Sắp xếp tab** dùng cùng khung bo góc và đầu đề xanh.
- Sửa lỗi danh sách không tải lại khi quay về tab gốc, số tin chưa đọc hiển thị sai và lỗi văng app khi thả tab.

# Nhật ký Nezumi trước khi tách nhánh

## [1.8.0](https://github.com/Nezumi-2711/morphe-patches/compare/v1.7.0...v1.8.0) (2026-11-27)

### 🐛 Bug Fixes

* **zalo:** always record hook hits so the export sees every process ([c12dba0](https://github.com/Nezumi-2711/morphe-patches/commit/c12dba0b5baf95b6f922fcae6753340769174a1a))
* **zalo:** keep hook branches valid when bug-log breadcrumbs are injected ([3ea64ed](https://github.com/Nezumi-2711/morphe-patches/commit/3ea64ed470177e54335a8443f51f7b37b3abeb18))
* **zalo:** log previously swallowed exceptions ([dcd4f0f](https://github.com/Nezumi-2711/morphe-patches/commit/dcd4f0f6d9517a090b37fe465d52a615a38896b8))
* **zalo:** log root cause of Drive token refresh failures ([67b4321](https://github.com/Nezumi-2711/morphe-patches/commit/67b43214deb6c3997031ad2253530644175844b6))
* **zalo:** log why recalled messages are not kept ([7504ce1](https://github.com/Nezumi-2711/morphe-patches/commit/7504ce1d640b26a011822f575eef36fc352d14d5))
* **zalo:** refresh Messages list when hiding Media/Business Box or ads ([32050e7](https://github.com/Nezumi-2711/morphe-patches/commit/32050e7b2d4b979b077c4d109df49666bbc4bfb8))

### ✨ New Features

* **zalo:** add bug log patch ([cb5e8a6](https://github.com/Nezumi-2711/morphe-patches/commit/cb5e8a66d1472f08a62a248cd65a538d1f172657))
* **zalo:** add call recording for 1-1 voice and video calls ([414d585](https://github.com/Nezumi-2711/morphe-patches/commit/414d585ce26af182408c46ec5006e7c7cdbf21ae))
* **zalo:** add Mark as read action to notifications ([b15822e](https://github.com/Nezumi-2711/morphe-patches/commit/b15822e9d28a02a78b75cb81d8df3550e800bb82)), closes [#47](https://github.com/Nezumi-2711/morphe-patches/issues/47)
* **zalo:** add option to hide the Mark as read toolbar button ([f6de137](https://github.com/Nezumi-2711/morphe-patches/commit/f6de137177df8877e9473674594737ce1b998e10)), closes [#54](https://github.com/Nezumi-2711/morphe-patches/issues/54)
* **zalo:** add true-black call screen toggle ([6c31b10](https://github.com/Nezumi-2711/morphe-patches/commit/6c31b10ed79a33bf710c1c400a1a572e494ae0c1)), closes [#51](https://github.com/Nezumi-2711/morphe-patches/issues/51)
* **zalo:** always record errors and crashes, add export summary ([00a49ef](https://github.com/Nezumi-2711/morphe-patches/commit/00a49efe7864238c55a137a925d4e0afd861af9e))
* **zalo:** bypass conversation protection to unblock sharing ([1371ef3](https://github.com/Nezumi-2711/morphe-patches/commit/1371ef34617a01dc0652dd017f94d651a326c48a)), closes [#45](https://github.com/Nezumi-2711/morphe-patches/issues/45)
* **zalo:** dim call screen in AMOLED dark theme ([3f26ef7](https://github.com/Nezumi-2711/morphe-patches/commit/3f26ef7cfe0aa2c7e11e9120db171f4d0e9b4f4a)), closes [#51](https://github.com/Nezumi-2711/morphe-patches/issues/51)
* **zalo:** open links in external browser ([f6526cb](https://github.com/Nezumi-2711/morphe-patches/commit/f6526cb497c53c38f095ede99f01ba582edaa1e1)), closes [#50](https://github.com/Nezumi-2711/morphe-patches/issues/50)
* **zalo:** prompt to restart after changing custom font ([43cd551](https://github.com/Nezumi-2711/morphe-patches/commit/43cd55151c3d60a2922f326721d439c42201478d))
* **zalo:** record applied patches and hook hits in bug log ([7c9e977](https://github.com/Nezumi-2711/morphe-patches/commit/7c9e9772868722b4efd218014b376486065c9617))
* **zalo:** save feed, post and Zalo Video media ([bdd6bdc](https://github.com/Nezumi-2711/morphe-patches/commit/bdd6bdcd85ded373bad79d610940add9eb6c19b4)), closes [#46](https://github.com/Nezumi-2711/morphe-patches/issues/46)
* **zalo:** save profile avatar, cover, Story and Zalo Video to gallery ([e530781](https://github.com/Nezumi-2711/morphe-patches/commit/e530781699167fa53d64d2c3aa4deb8e54140c77)), closes [#46](https://github.com/Nezumi-2711/morphe-patches/issues/46)
* **zalo:** unlimited local quick messages ([832c908](https://github.com/Nezumi-2711/morphe-patches/commit/832c908bacd467d37e4fc58b9000d06705abf00d)), closes [#48](https://github.com/Nezumi-2711/morphe-patches/issues/48)

## [1.8.0-dev.6](https://github.com/Nezumi-2711/morphe-patches/compare/v1.8.0-dev.5...v1.8.0-dev.6) (2026-11-27)

### ✨ New Features

* **zalo:** add option to hide the Mark as read toolbar button ([f6de137](https://github.com/Nezumi-2711/morphe-patches/commit/f6de137177df8877e9473674594737ce1b998e10)), closes [#54](https://github.com/Nezumi-2711/morphe-patches/issues/54)

## [1.8.0-dev.5](https://github.com/Nezumi-2711/morphe-patches/compare/v1.8.0-dev.4...v1.8.0-dev.5) (2026-11-27)

### 🐛 Bug Fixes

* **zalo:** always record hook hits so the export sees every process ([c12dba0](https://github.com/Nezumi-2711/morphe-patches/commit/c12dba0b5baf95b6f922fcae6753340769174a1a))
* **zalo:** keep hook branches valid when bug-log breadcrumbs are injected ([3ea64ed](https://github.com/Nezumi-2711/morphe-patches/commit/3ea64ed470177e54335a8443f51f7b37b3abeb18))
* **zalo:** log previously swallowed exceptions ([dcd4f0f](https://github.com/Nezumi-2711/morphe-patches/commit/dcd4f0f6d9517a090b37fe465d52a615a38896b8))
* **zalo:** refresh Messages list when hiding Media/Business Box or ads ([32050e7](https://github.com/Nezumi-2711/morphe-patches/commit/32050e7b2d4b979b077c4d109df49666bbc4bfb8))

### ✨ New Features

* **zalo:** always record errors and crashes, add export summary ([00a49ef](https://github.com/Nezumi-2711/morphe-patches/commit/00a49efe7864238c55a137a925d4e0afd861af9e))
* **zalo:** prompt to restart after changing custom font ([43cd551](https://github.com/Nezumi-2711/morphe-patches/commit/43cd55151c3d60a2922f326721d439c42201478d))
* **zalo:** record applied patches and hook hits in bug log ([7c9e977](https://github.com/Nezumi-2711/morphe-patches/commit/7c9e9772868722b4efd218014b376486065c9617))

## [1.8.0-dev.4](https://github.com/Nezumi-2711/morphe-patches/compare/v1.8.0-dev.3...v1.8.0-dev.4) (2026-11-26)

### ✨ New Features

* **zalo:** add Mark as read action to notifications ([b15822e](https://github.com/Nezumi-2711/morphe-patches/commit/b15822e9d28a02a78b75cb81d8df3550e800bb82)), closes [#47](https://github.com/Nezumi-2711/morphe-patches/issues/47)
* **zalo:** add true-black call screen toggle ([6c31b10](https://github.com/Nezumi-2711/morphe-patches/commit/6c31b10ed79a33bf710c1c400a1a572e494ae0c1)), closes [#51](https://github.com/Nezumi-2711/morphe-patches/issues/51)

## [1.8.0-dev.3](https://github.com/Nezumi-2711/morphe-patches/compare/v1.8.0-dev.2...v1.8.0-dev.3) (2026-11-26)

### 🐛 Bug Fixes

* **zalo:** log root cause of Drive token refresh failures ([67b4321](https://github.com/Nezumi-2711/morphe-patches/commit/67b43214deb6c3997031ad2253530644175844b6))
* **zalo:** log why recalled messages are not kept ([7504ce1](https://github.com/Nezumi-2711/morphe-patches/commit/7504ce1d640b26a011822f575eef36fc352d14d5))

### ✨ New Features

* **zalo:** save feed, post and Zalo Video media ([bdd6bdc](https://github.com/Nezumi-2711/morphe-patches/commit/bdd6bdcd85ded373bad79d610940add9eb6c19b4)), closes [#46](https://github.com/Nezumi-2711/morphe-patches/issues/46)

## [1.8.0-dev.2](https://github.com/Nezumi-2711/morphe-patches/compare/v1.8.0-dev.1...v1.8.0-dev.2) (2026-11-25)

### ✨ New Features

* **zalo:** add bug log patch ([cb5e8a6](https://github.com/Nezumi-2711/morphe-patches/commit/cb5e8a66d1472f08a62a248cd65a538d1f172657))
* **zalo:** dim call screen in AMOLED dark theme ([3f26ef7](https://github.com/Nezumi-2711/morphe-patches/commit/3f26ef7cfe0aa2c7e11e9120db171f4d0e9b4f4a)), closes [#51](https://github.com/Nezumi-2711/morphe-patches/issues/51)
* **zalo:** open links in external browser ([f6526cb](https://github.com/Nezumi-2711/morphe-patches/commit/f6526cb497c53c38f095ede99f01ba582edaa1e1)), closes [#50](https://github.com/Nezumi-2711/morphe-patches/issues/50)

## [1.8.0-dev.1](https://github.com/Nezumi-2711/morphe-patches/compare/v1.7.0...v1.8.0-dev.1) (2026-11-24)

### ✨ New Features

* **zalo:** add call recording for 1-1 voice and video calls ([414d585](https://github.com/Nezumi-2711/morphe-patches/commit/414d585ce26af182408c46ec5006e7c7cdbf21ae))
* **zalo:** bypass conversation protection to unblock sharing ([1371ef3](https://github.com/Nezumi-2711/morphe-patches/commit/1371ef34617a01dc0652dd017f94d651a326c48a)), closes [#45](https://github.com/Nezumi-2711/morphe-patches/issues/45)
* **zalo:** save profile avatar, cover, Story and Zalo Video to gallery ([e530781](https://github.com/Nezumi-2711/morphe-patches/commit/e530781699167fa53d64d2c3aa4deb8e54140c77)), closes [#46](https://github.com/Nezumi-2711/morphe-patches/issues/46)
* **zalo:** unlimited local quick messages ([832c908](https://github.com/Nezumi-2711/morphe-patches/commit/832c908bacd467d37e4fc58b9000d06705abf00d)), closes [#48](https://github.com/Nezumi-2711/morphe-patches/issues/48)

## [1.7.0](https://github.com/Nezumi-2711/morphe-patches/compare/v1.6.0...v1.7.0) (2026-11-23)

### 🐛 Bug Fixes

* **zalo:** keep Drive photo backup working under microG ([73d40d5](https://github.com/Nezumi-2711/morphe-patches/commit/73d40d534c1cd6ee2e64755128419232d6abb1da))
* **zalo:** keep OA hidden when an incoming message caches a blank profile ([861947a](https://github.com/Nezumi-2711/morphe-patches/commit/861947a60c183d4fb0e5d0c70ca53a3d513e3cb9))

### ✨ New Features

* **zalo:** add AMOLED dark theme patch ([f4e10c9](https://github.com/Nezumi-2711/morphe-patches/commit/f4e10c90b71113c21d2668bca598f0ecbf20a1d1))
* **zalo:** enable all patches by default except Clone package ([7e6a25e](https://github.com/Nezumi-2711/morphe-patches/commit/7e6a25e6dc446c22bc2241aabf5b86f107d48009))
* **zalo:** restyle Nezumi's Settings with Zalo switches and leading icons ([9ae7416](https://github.com/Nezumi-2711/morphe-patches/commit/9ae7416536357d2938d6b2cbced2bf8853b0310e))

## [1.7.0-dev.3](https://github.com/Nezumi-2711/morphe-patches/compare/v1.7.0-dev.2...v1.7.0-dev.3) (2026-11-23)

### 🐛 Bug Fixes

* **zalo:** keep OA hidden when an incoming message caches a blank profile ([861947a](https://github.com/Nezumi-2711/morphe-patches/commit/861947a60c183d4fb0e5d0c70ca53a3d513e3cb9))

## [1.7.0-dev.2](https://github.com/Nezumi-2711/morphe-patches/compare/v1.7.0-dev.1...v1.7.0-dev.2) (2026-11-23)

### 🐛 Bug Fixes

* **zalo:** keep Drive photo backup working under microG ([73d40d5](https://github.com/Nezumi-2711/morphe-patches/commit/73d40d534c1cd6ee2e64755128419232d6abb1da))

### ✨ New Features

* **zalo:** add AMOLED dark theme patch ([f4e10c9](https://github.com/Nezumi-2711/morphe-patches/commit/f4e10c90b71113c21d2668bca598f0ecbf20a1d1))

## [1.7.0-dev.1](https://github.com/Nezumi-2711/morphe-patches/compare/v1.6.0...v1.7.0-dev.1) (2026-11-23)

### ✨ New Features

* **zalo:** enable all patches by default except Clone package ([7e6a25e](https://github.com/Nezumi-2711/morphe-patches/commit/7e6a25e6dc446c22bc2241aabf5b86f107d48009))
* **zalo:** restyle Nezumi's Settings with Zalo switches and leading icons ([9ae7416](https://github.com/Nezumi-2711/morphe-patches/commit/9ae7416536357d2938d6b2cbced2bf8853b0310e))

## [1.6.0](https://github.com/Nezumi-2711/morphe-patches/compare/v1.5.0...v1.6.0) (2026-11-23)

### 🐛 Bug Fixes

* **zalo:** keep OA accounts hidden after relaunch ([3f2d5ed](https://github.com/Nezumi-2711/morphe-patches/commit/3f2d5edd38e83d486406a092c5644a9bf3c553da))
* **zalo:** stop hide read receipts from altering message deletion ([82ae3bd](https://github.com/Nezumi-2711/morphe-patches/commit/82ae3bde4dbad8eaec9696e31958a64151cb3044))

### ✨ New Features

* **zalo:** add Mark as read button to chat toolbar ([84528a2](https://github.com/Nezumi-2711/morphe-patches/commit/84528a2b074faf9a7d942769f98814b2fe2de305))
* **zalo:** add optional feed ad hiding ([fbbff95](https://github.com/Nezumi-2711/morphe-patches/commit/fbbff9588e524fe0d9ad9043dbcc17754aa6a738))
* **zalo:** add patch to hide OA accounts ([2439f3e](https://github.com/Nezumi-2711/morphe-patches/commit/2439f3e9ad0cd44c495aeb89844a56dd9890bf99))
* **zalo:** hide ads in Messages ([d1389fd](https://github.com/Nezumi-2711/morphe-patches/commit/d1389fd67e82cdc5ac3d9f54652a1ff0afa3d598))
* **zalo:** split OA hide and mute into separate options ([3e0fe87](https://github.com/Nezumi-2711/morphe-patches/commit/3e0fe870d47bf42d03c57bcfcbac23cf0eb15b29))
* **zalo:** unlock original photo quality and select it by default ([3e518e2](https://github.com/Nezumi-2711/morphe-patches/commit/3e518e230a95cecec954b16cca4b81556f353425))

### 🚀 Updated App Support

* **zalo:** add support for Zalo 26.11.01 ([7c310d9](https://github.com/Nezumi-2711/morphe-patches/commit/7c310d90d9c7de0b162db4cd2fdf675d1a877f24))

## [1.6.0-dev.6](https://github.com/Nezumi-2711/morphe-patches/compare/v1.6.0-dev.5...v1.6.0-dev.6) (2026-11-23)

### ✨ New Features

* **zalo:** split OA hide and mute into separate options ([3e0fe87](https://github.com/Nezumi-2711/morphe-patches/commit/3e0fe870d47bf42d03c57bcfcbac23cf0eb15b29))
* **zalo:** unlock original photo quality and select it by default ([3e518e2](https://github.com/Nezumi-2711/morphe-patches/commit/3e518e230a95cecec954b16cca4b81556f353425))

## [1.6.0-dev.5](https://github.com/Nezumi-2711/morphe-patches/compare/v1.6.0-dev.4...v1.6.0-dev.5) (2026-11-22)

### 🐛 Bug Fixes

* **zalo:** stop hide read receipts from altering message deletion ([82ae3bd](https://github.com/Nezumi-2711/morphe-patches/commit/82ae3bde4dbad8eaec9696e31958a64151cb3044))

### ✨ New Features

* **zalo:** add Mark as read button to chat toolbar ([84528a2](https://github.com/Nezumi-2711/morphe-patches/commit/84528a2b074faf9a7d942769f98814b2fe2de305))

### 🚀 Updated App Support

* **zalo:** add support for Zalo 26.11.01 ([7c310d9](https://github.com/Nezumi-2711/morphe-patches/commit/7c310d90d9c7de0b162db4cd2fdf675d1a877f24))

## [1.6.0-dev.4](https://github.com/Nezumi-2711/morphe-patches/compare/v1.6.0-dev.3...v1.6.0-dev.4) (2026-11-13)

### ✨ New Features

* **zalo:** hide ads in Messages ([d1389fd](https://github.com/Nezumi-2711/morphe-patches/commit/d1389fd67e82cdc5ac3d9f54652a1ff0afa3d598))

## [1.6.0-dev.3](https://github.com/Nezumi-2711/morphe-patches/compare/v1.6.0-dev.2...v1.6.0-dev.3) (2026-11-11)

### 🐛 Bug Fixes

* **zalo:** keep OA accounts hidden after relaunch ([3f2d5ed](https://github.com/Nezumi-2711/morphe-patches/commit/3f2d5edd38e83d486406a092c5644a9bf3c553da))

## [1.6.0-dev.2](https://github.com/Nezumi-2711/morphe-patches/compare/v1.6.0-dev.1...v1.6.0-dev.2) (2026-11-11)

### ✨ New Features

* **zalo:** add patch to hide OA accounts ([2439f3e](https://github.com/Nezumi-2711/morphe-patches/commit/2439f3e9ad0cd44c495aeb89844a56dd9890bf99))

## [1.6.0-dev.1](https://github.com/Nezumi-2711/morphe-patches/compare/v1.5.0...v1.6.0-dev.1) (2026-11-10)

### ✨ New Features

* **zalo:** add optional feed ad hiding ([fbbff95](https://github.com/Nezumi-2711/morphe-patches/commit/fbbff9588e524fe0d9ad9043dbcc17754aa6a738))

## [1.5.0](https://github.com/Nezumi-2711/morphe-patches/compare/v1.4.0...v1.5.0) (2026-11-10)

### 🐛 Bug Fixes

* **zalo:** locate native signer branch structurally ([170fc4d](https://github.com/Nezumi-2711/morphe-patches/commit/170fc4d154162e7b9f8599df70fad991acaed922))

### ✨ New Features

* add customizable Zalo notification and ringtone sounds ([b2e1b58](https://github.com/Nezumi-2711/morphe-patches/commit/b2e1b583107199f82e688cd05d5e50188dc8e5f9))
* **zalo:** add hide business box patch ([342b58e](https://github.com/Nezumi-2711/morphe-patches/commit/342b58e15f60aeb960a01512299d1af2b57aa400))
* **zalo:** label retained recalled messages ([a79c4b2](https://github.com/Nezumi-2711/morphe-patches/commit/a79c4b20172879a5587150442c9e36635f08764e))

## [1.5.0-dev.3](https://github.com/Nezumi-2711/morphe-patches/compare/v1.5.0-dev.2...v1.5.0-dev.3) (2026-11-09)

### ✨ New Features

* **zalo:** add hide business box patch ([342b58e](https://github.com/Nezumi-2711/morphe-patches/commit/342b58e15f60aeb960a01512299d1af2b57aa400))

## [1.5.0-dev.2](https://github.com/Nezumi-2711/morphe-patches/compare/v1.5.0-dev.1...v1.5.0-dev.2) (2026-11-09)

### ✨ New Features

* add customizable Zalo notification and ringtone sounds ([b2e1b58](https://github.com/Nezumi-2711/morphe-patches/commit/b2e1b583107199f82e688cd05d5e50188dc8e5f9))

## [1.5.0-dev.1](https://github.com/Nezumi-2711/morphe-patches/compare/v1.4.0...v1.5.0-dev.1) (2026-11-08)

### 🐛 Bug Fixes

* **zalo:** locate native signer branch structurally ([170fc4d](https://github.com/Nezumi-2711/morphe-patches/commit/170fc4d154162e7b9f8599df70fad991acaed922))

### ✨ New Features

* **zalo:** add "Keep recalled messages" patch to preserve received messages and locally available photos after they are recalled ([a79c4b2](https://github.com/Nezumi-2711/morphe-patches/commit/a79c4b20172879a5587150442c9e36635f08764e))

## [1.4.0](https://github.com/Nezumi-2711/morphe-patches/compare/v1.3.0...v1.4.0) (2026-11-05)

### 🐛 Bug Fixes

* drop legacy Zalo version support ([a32f638](https://github.com/Nezumi-2711/morphe-patches/commit/a32f638f869860b0b217c9691a476a7f385aee62))
* group Nezumi navigation settings ([cc499a5](https://github.com/Nezumi-2711/morphe-patches/commit/cc499a586e0a7a0a7f43027ec68e4421809612c8))
* validate bundle signing key ([65fce28](https://github.com/Nezumi-2711/morphe-patches/commit/65fce28a3b7cee3ee8e950d222e929a9c2c6d2ec))
* **zalo:** scope Nezumi Settings to selected patches ([323d0d2](https://github.com/Nezumi-2711/morphe-patches/commit/323d0d2c150b597b32db6932a1d08aeaee4086fc))

### ✨ New Features

* sign patch bundle releases ([23bbf06](https://github.com/Nezumi-2711/morphe-patches/commit/23bbf06b2a67a9c37a833c0c9f39e48f27a41cf6))
* **zalo:** add Discovery tab setting ([fa5fc71](https://github.com/Nezumi-2711/morphe-patches/commit/fa5fc71f4bfe79dbcec9947034a90c6ea742accf))

## [1.4.0-dev.5](https://github.com/Nezumi-2711/morphe-patches/compare/v1.4.0-dev.4...v1.4.0-dev.5) (2026-11-05)

### 🐛 Bug Fixes

* validate bundle signing key ([65fce28](https://github.com/Nezumi-2711/morphe-patches/commit/65fce28a3b7cee3ee8e950d222e929a9c2c6d2ec))

## [1.4.0-dev.4](https://github.com/Nezumi-2711/morphe-patches/compare/v1.4.0-dev.3...v1.4.0-dev.4) (2026-11-05)

### ✨ New Features

* sign patch bundle releases ([23bbf06](https://github.com/Nezumi-2711/morphe-patches/commit/23bbf06b2a67a9c37a833c0c9f39e48f27a41cf6))

## [1.4.0-dev.3](https://github.com/Nezumi-2711/morphe-patches/compare/v1.4.0-dev.2...v1.4.0-dev.3) (2026-11-05)

### 🐛 Bug Fixes

* drop legacy Zalo version support ([a32f638](https://github.com/Nezumi-2711/morphe-patches/commit/a32f638f869860b0b217c9691a476a7f385aee62))

## [1.4.0-dev.2](https://github.com/Nezumi-2711/morphe-patches/compare/v1.4.0-dev.1...v1.4.0-dev.2) (2026-11-05)

### 🐛 Bug Fixes

* group Nezumi navigation settings ([cc499a5](https://github.com/Nezumi-2711/morphe-patches/commit/cc499a586e0a7a0a7f43027ec68e4421809612c8))

## [1.4.0-dev.1](https://github.com/Nezumi-2711/morphe-patches/compare/v1.3.1-dev.1...v1.4.0-dev.1) (2026-11-04)

### ✨ New Features

* **zalo:** add Discovery tab setting ([fa5fc71](https://github.com/Nezumi-2711/morphe-patches/commit/fa5fc71f4bfe79dbcec9947034a90c6ea742accf))

## [1.3.1-dev.1](https://github.com/Nezumi-2711/morphe-patches/compare/v1.3.0...v1.3.1-dev.1) (2026-11-03)

### 🐛 Bug Fixes

* **zalo:** scope Nezumi Settings to selected patches ([323d0d2](https://github.com/Nezumi-2711/morphe-patches/commit/323d0d2c150b597b32db6932a1d08aeaee4086fc))

## [1.3.0](https://github.com/Nezumi-2711/morphe-patches/compare/v1.2.1...v1.3.0) (2026-10-31)

### ✨ New Features

* **zalo:** add configurable clone package patch ([065c7ae](https://github.com/Nezumi-2711/morphe-patches/commit/065c7aef8354768babf9ef0e2874f3282817c6d3)), closes [#12](https://github.com/Nezumi-2711/morphe-patches/issues/12)
* **zalo:** add view online status privately patch ([0f38271](https://github.com/Nezumi-2711/morphe-patches/commit/0f38271a7a2969ea9ebd7a01b523477a024d5e83))

## [1.3.0-dev.2](https://github.com/Nezumi-2711/morphe-patches/compare/v1.3.0-dev.1...v1.3.0-dev.2) (2026-10-31)

### ✨ New Features

* **zalo:** add view online status privately patch ([0f38271](https://github.com/Nezumi-2711/morphe-patches/commit/0f38271a7a2969ea9ebd7a01b523477a024d5e83))

## [1.3.0-dev.1](https://github.com/Nezumi-2711/morphe-patches/compare/v1.2.1...v1.3.0-dev.1) (2026-10-30)

### ✨ New Features

* **zalo:** add configurable clone package patch ([065c7ae](https://github.com/Nezumi-2711/morphe-patches/commit/065c7aef8354768babf9ef0e2874f3282817c6d3)), closes [#12](https://github.com/Nezumi-2711/morphe-patches/issues/12)

## [1.2.1](https://github.com/Nezumi-2711/morphe-patches/compare/v1.2.0...v1.2.1) (2026-10-30)

### 🚀 Updated App Support

* **zalo:** add support for Zalo 26.10.02 ([1ccc836](https://github.com/Nezumi-2711/morphe-patches/commit/1ccc836ee26f45e9c5bd9578ded7a7c9c973decf))

## [1.2.1-dev.1](https://github.com/Nezumi-2711/morphe-patches/compare/v1.2.0...v1.2.1-dev.1) (2026-10-30)

### 🚀 Updated App Support

* **zalo:** add support for Zalo 26.10.02 ([1ccc836](https://github.com/Nezumi-2711/morphe-patches/commit/1ccc836ee26f45e9c5bd9578ded7a7c9c973decf))

## [1.2.0](https://github.com/Nezumi-2711/morphe-patches/compare/v1.1.0...v1.2.0) (2026-10-22)

### 🐛 Bug Fixes

* **zalo:** apply custom font to OA article titles ([4a893d7](https://github.com/Nezumi-2711/morphe-patches/commit/4a893d77aeb2ecb75ccbd91ed071d42127259a29))
* **zalo:** follow internal dark theme in Nezumi settings ([99ec85d](https://github.com/Nezumi-2711/morphe-patches/commit/99ec85db801b0345eebe0b295a85d04696d9fc0b))
* **zalo:** match Nezumi settings row styling ([0279308](https://github.com/Nezumi-2711/morphe-patches/commit/027930851a52dc56b3466ba190b1e2ecd36aefce))

### ✨ New Features

* **zalo:** add custom font support across native UI ([a01f220](https://github.com/Nezumi-2711/morphe-patches/commit/a01f22091ff13c413fc73d9b555737aff1e68d45))
* **zalo:** add optional Media Box hiding ([e3ac79d](https://github.com/Nezumi-2711/morphe-patches/commit/e3ac79df1c83897a91eb19109740d677669284ce))

## [1.2.0-dev.4](https://github.com/Nezumi-2711/morphe-patches/compare/v1.2.0-dev.3...v1.2.0-dev.4) (2026-10-22)

### 🐛 Bug Fixes

* **zalo:** match Nezumi settings row styling ([0279308](https://github.com/Nezumi-2711/morphe-patches/commit/027930851a52dc56b3466ba190b1e2ecd36aefce))

## [1.2.0-dev.3](https://github.com/Nezumi-2711/morphe-patches/compare/v1.2.0-dev.2...v1.2.0-dev.3) (2026-10-22)

### 🐛 Bug Fixes

* **zalo:** apply custom font to OA article titles ([4a893d7](https://github.com/Nezumi-2711/morphe-patches/commit/4a893d77aeb2ecb75ccbd91ed071d42127259a29))

## [1.2.0-dev.2](https://github.com/Nezumi-2711/morphe-patches/compare/v1.2.0-dev.1...v1.2.0-dev.2) (2026-10-21)

### ✨ New Features

* **zalo:** add optional Media Box hiding ([e3ac79d](https://github.com/Nezumi-2711/morphe-patches/commit/e3ac79df1c83897a91eb19109740d677669284ce))

## [1.2.0-dev.1](https://github.com/Nezumi-2711/morphe-patches/compare/v1.1.1-dev.1...v1.2.0-dev.1) (2026-10-21)

### ✨ New Features

* **zalo:** add custom font support across native UI ([a01f220](https://github.com/Nezumi-2711/morphe-patches/commit/a01f22091ff13c413fc73d9b555737aff1e68d45))

## [1.1.1-dev.1](https://github.com/Nezumi-2711/morphe-patches/compare/v1.1.0...v1.1.1-dev.1) (2026-10-21)

### 🐛 Bug Fixes

* **zalo:** follow internal dark theme in Nezumi settings ([99ec85d](https://github.com/Nezumi-2711/morphe-patches/commit/99ec85db801b0345eebe0b295a85d04696d9fc0b))

## [1.1.0](https://github.com/Nezumi-2711/morphe-patches/compare/v1.0.1...v1.1.0) (2026-10-20)

### 🐛 Bug Fixes

* avoid Zalo chat info crash on non-option rows ([59b6f9a](https://github.com/Nezumi-2711/morphe-patches/commit/59b6f9a9964b203dc13a580487efbb7ccfb763d0))

### ✨ New Features

* **zalo:** combine Drive media backup with microG support ([2db444b](https://github.com/Nezumi-2711/morphe-patches/commit/2db444bb74456b6664203bff0f90613e0500488a))

## [1.1.0-dev.2](https://github.com/Nezumi-2711/morphe-patches/compare/v1.1.0-dev.1...v1.1.0-dev.2) (2026-10-20)

### 🐛 Bug Fixes

* avoid Zalo chat info crash on non-option rows ([59b6f9a](https://github.com/Nezumi-2711/morphe-patches/commit/59b6f9a9964b203dc13a580487efbb7ccfb763d0))

## [1.1.0-dev.1](https://github.com/Nezumi-2711/morphe-patches/compare/v1.0.1...v1.1.0-dev.1) (2026-10-20)

### ✨ New Features

* **zalo:** combine Drive media backup with microG support ([2db444b](https://github.com/Nezumi-2711/morphe-patches/commit/2db444bb74456b6664203bff0f90613e0500488a))

## [1.0.1](https://github.com/Nezumi-2711/morphe-patches/compare/v1.0.0...v1.0.1) (2026-10-18)

### 🐛 Bug Fixes

* **zalo:** apply native signature fix with feature patches ([8c0cf4f](https://github.com/Nezumi-2711/morphe-patches/commit/8c0cf4fe2e6f942da8f5cd6d5cc1d8745cf91b62))

## [1.0.1-dev.1](https://github.com/Nezumi-2711/morphe-patches/compare/v1.0.0...v1.0.1-dev.1) (2026-10-18)

### 🐛 Bug Fixes

* **zalo:** apply native signature fix with feature patches ([8c0cf4f](https://github.com/Nezumi-2711/morphe-patches/commit/8c0cf4fe2e6f942da8f5cd6d5cc1d8745cf91b62))

## 1.0.0 (2026-10-18)

### ✨ New Features

* add Zalo patches and Nezumi repository configuration ([648dbab](https://github.com/Nezumi-2711/morphe-patches/commit/648dbab494b484f78b53e7b65a00f495eb78dc60))
