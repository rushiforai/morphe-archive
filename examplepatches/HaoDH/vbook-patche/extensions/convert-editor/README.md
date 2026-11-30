## Giữ tên chương

Giữ nguyên dòng tiêu đề chương, chỉ gửi thân chương cho AI. Cache cũ vẫn dùng được; không cần xóa dữ liệu hoặc API key.

## Menu AI Controls7

Trong menu chương: **Biên tập lại chương này** yêu cầu xác nhận; **Lỗi / thống kê AI** không gọi API. Cần cập nhật cả APK và extension để dùng. Bản dịch được app lưu vào kho chương và đánh dấu dịch sau khi ghi thành công, giữ bản gốc. Không gỡ extension để cập nhật.

# DeepSeek – Biên tập truyện convert 1.7.2

Biên tập bản convert tiếng Việt thành tiếng Việt tự nhiên bằng DeepSeek, Gemini, OpenRouter, Groq, Cloudflare, API tương thích hoặc model trên PC qua LAN. Gửi nguyên chương để AI có đủ ngữ cảnh và tự sửa ngắt dòng; không ép giữ số đoạn.

## Cập nhật trong vBook

Làm mới nguồn https://raw.githubusercontent.com/HaoDH/vbook-patche/main/extensions/plugin.json rồi cập nhật extension lên metadata **24**. Không gỡ extension. Tên, nguồn và URL ZIP giữ nguyên để giữ cấu hình, API key và bộ nhớ.

URL ZIP cố định: https://raw.githubusercontent.com/HaoDH/vbook-patche/main/extensions/convert-editor.zip

## Chọn model và cấu hình

1. Trong cài đặt dịch của truyện, chọn extension này, nguồn **Việt convert (QT/Hán Việt)** và model AI mong muốn.
2. Đích **Tiếng Việt – biên tập (vi)** dành cho APK AI Controls; đích **qaa** giữ tương thích APK khác.
3. Mở cấu hình extension. Dòng dưới **Hiện cài đặt nâng cao** cho biết model đang cấu hình; chỉ hiện khóa/endpoint của nguồn đó. Đổi model trong app rồi mở lại cấu hình.
4. Nhập khóa của nguồn đang chọn. Các khóa nguồn khác vẫn được lưu khi bị ẩn.
5. Tải lại chương bằng chế độ dịch để xem bản biên tập.

AI Controls7 đọc trực tiếp model đã chọn của app, bỏ qua ô model cũ từng lưu trong extension. APK cũ dùng lựa chọn đã lưu/đã dùng gần nhất khi không có cầu nối mới. Mặc định mới là Gemini Flash-Lite; vẫn cần khóa hợp lệ và hạn mức từ nhà cung cấp. Extension không bảo đảm API miễn phí hoặc model luôn có sẵn.

## App và extension phụ trách gì?

- **App:** chọn model, tải khoảng chương theo mô hình dịch, vị trí đọc và hàng đợi chuẩn bị 3/5 chương.
- **Extension:** gọi AI, prompt, văn phong, bộ nhớ tên, cache và thống kê/hạn mức.
- Không còn biên tập khoảng A–B riêng. Dùng tải chương của app.
- Khi APK báo hỗ trợ hàng đợi, ẩn thao tác và số chương chuẩn bị thủ công trong extension. APK cũ vẫn có thao tác này; chỉ xử lý chương đã tải khi người dùng bắt đầu.
- Trên AI Controls7, dùng **Biên tập lại chương này** trong menu chương; có xác nhận trước khi gọi AI. APK cũ vẫn có hành động **Biên tập lại một chương** trong extension: bỏ qua cache của đúng chương, chỉ thay sau kết quả hợp lệ. Để trống số mục dùng chương đọc gần nhất; bản gốc và cache cũ được giữ nếu lỗi.

## Cấu hình cơ bản và nâng cao

Cơ bản gồm khóa/endpoint của nguồn đang chọn, yêu cầu riêng, tên/thuật ngữ riêng, bật bộ nhớ và chính sách nguồn trả phí/dự phòng. Chọn văn phong trong bộ chọn phong cách của app.

Bật **Hiện cài đặt nâng cao** để chỉnh prompt hệ thống, prompt phong cách, tự học tên, bảng bộ nhớ, bộ nhớ dùng chung, thời gian chờ, chia nhỏ khi bị cắt và giới hạn lượt/token.

Prompt hệ thống hỗ trợ `{source_language}`, `{target_language}`, `{style_prompt}`, `{source_prompt}`, `{custom_instruction}`, `{memory_prompt}`. Quy ước JSON được thêm tự động. Không yêu cầu giữ nguyên số đoạn hay ngắt dòng sai của bản convert.

Bộ nhớ tách theo truyện, chỉ gửi mục liên quan. Tự học tối đa 8 mục từ chính lượt biên tập, không gọi thêm API riêng và không tự ghi đè tên đã lưu. Xuất/nhập bộ nhớ dùng chung vẫn có trong hành động extension. Sau khi chỉnh prompt hoặc tên thủ công, tải lại chương; tăng phiên bản bộ nhớ nếu muốn tạo kết quả mới cho cấu hình đó.

## Chi phí, cache và lỗi

Nguồn có thể tính phí bị khóa mặc định. Muốn dùng DeepSeek hoặc API tùy chỉnh phải bật cho phép nguồn trả phí. Dự phòng DeepSeek bật riêng; lỗi khóa 401/403 không tự chuyển sang DeepSeek. Hạn mức của nguồn miễn phí phụ thuộc tài khoản nhà cung cấp.

Thống kê chỉ dùng token/chi phí API trả về, không lưu khóa hay nội dung chương. Giới hạn ngày trên máy là mức kiểm soát tốt nhất có thể, không phải hạn mức hóa đơn: một lượt hoặc các lượt đồng thời vẫn có thể vượt. Thiếu usage được đánh dấu không rõ.

Cache phụ thuộc nội dung, model và cấu hình. Đọc kết quả đã lưu không gọi AI. Trang đọc, tải chương và hàng đợi dùng lại kết quả khi đầu vào sau chuẩn hóa khớp; dữ liệu khác nhau do cách nguồn/app chia nội dung có thể làm giảm khả năng dùng lại. Bản cập nhật này giữ nguyên chữ ký cache.

Kết quả rỗng, JSON lỗi, bị cắt hoặc quá ngắn bị từ chối. Chương bị cắt có thể chia đôi và thử lại trên cùng nguồn nếu bật tính năng này. Bản hợp lệ cũ được giữ khi xử lý lỗi. AI vẫn có thể sửa sai hoặc bỏ ý; không có kiểm chứng ngữ nghĩa đầy đủ.

Hướng dẫn PC qua LAN: [LOCAL-LAN.md](LOCAL-LAN.md). Extension Local riêng không có fallback cloud.

## Kiểm tra

Chạy `node --test tests/editor.test.cjs`. Kiểm thử dùng khóa giả/phản hồi giả, không gọi API trả phí. Bản APK AI6 được kiểm tra build, chữ ký và đối chiếu DEX; không kiểm tra trên điện thoại theo yêu cầu người dùng.
