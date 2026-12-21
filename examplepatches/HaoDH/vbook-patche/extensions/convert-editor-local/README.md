## 1.7.1

- Dòng “Lỗi gần nhất” hiện nội dung lỗi thật kèm thời gian. Thêm ngôn ngữ nguồn “Việt Convert” (vi-convert).

## 1.13.0

- **Dịch thẳng từ tiếng Trung (raw)**: thêm ngôn ngữ nguồn “Tiếng Trung (raw)”. Extension cũng tự nhận ra chương chủ yếu là chữ Hán. Chương tiếng Trung được dịch hẳn sang tiếng Việt tự nhiên, tên riêng theo âm Hán Việt, dịch cả tiêu đề chương.
- Sửa lỗi chương tiếng Trung luôn báo “dài bất thường”: bản dịch tiếng Việt thường dài gấp 3–6 lần số chữ Hán, nên trước đây bị loại dù AI đã dịch xong. Giờ giới hạn được nới riêng cho chương tiếng Trung, và chương còn sót nhiều chữ Hán sẽ bị loại.
- Chương Việt convert giữ nguyên prompt và cache như trước.

## 1.12.2

- Sửa nhận nhầm từ tiếng Việt bắt đầu bằng X (Xin, Xem, Xa, Xong, Xe…) là tên pinyin. Bản 1.12.1 vì thế gọi AI thêm 1 lượt cho gần như mọi chương, làm chương dịch lâu gấp đôi và dễ quá thời gian chờ hoặc chạm hạn mức.

## 1.12.1

- **Sửa tên bị đổi sang pinyin**: AI đôi khi viết tên theo phiên âm (vd “Shen đại ca” thay cho “Thẩm đại ca”). Prompt giờ dặn rõ giữ tên Hán Việt. Nếu kết quả vẫn còn tên kiểu Shen, Zhang, Xiao mà bản convert không có, extension gọi thêm 1 lượt ngắn để thay bằng tên trong bản convert. Tên pinyin không còn được học vào bộ nhớ, và mục cũ lỡ lưu dạng pinyin bị bỏ qua.
- **Hết báo lỗi cũ sau khi dịch thành công**: dòng “Lỗi gần nhất” trong menu AI được xóa khi một chương biên tập xong, thay vì giữ mãi lỗi của lần trước.

## Nâng cấp 1.6.0 (chất lượng bản dịch)

Các tính năng giống bản cloud 1.12.0: hành động **Nhập danh sách tên** (từ danh sách bạn dán và từ điển Names của vBook), bộ nhớ giới tính và vai vế nhân vật, văn mẫu riêng cho từng truyện, tùy chọn biên tập cả tiêu đề chương (tắt mặc định) và chuẩn hóa tên trong mục lục mà không gọi AI.

## 1.5.1 (metadata 12)

- **Chế độ dễ nghe TTS chuyển sang tắt mặc định** (cài đặt nâng cao). Văn bản hiển thị đúng như model biên tập.

## Nâng cấp 1.5.0 (metadata 11)

- **Bộ nhớ xưng hô**: model ghi lại cách từng cặp nhân vật xưng hô, gửi lại khi cả hai cùng xuất hiện. Sửa ở “Bộ nhớ xưng hô của truyện” (mục nâng cao).

## Nâng cấp 1.4.0 (metadata 10)

Đồng bộ từ bản cloud 1.10.0. Không cần gỡ extension; cache và bộ nhớ tên được giữ nguyên.

- **Chế độ dễ nghe (TTS)**, bật mặc định: khi hiển thị, gộp dấu …/!!!/???, bỏ dòng kẻ trang trí và emoji, đổi dấu câu/ngoặc Trung sang dấu Việt, đọc `%`, `3~5`, `km/kg/cm/mm` và số La Mã sau tầng/cấp/quyển. Cache vẫn giữ bản gốc của model.
- **Model trả văn bản thuần** (mặc định bật): dễ hơn cho model nhỏ, hết lỗi “trả sai JSON”. Vẫn nhận kiểu JSON cũ. Khi bật, JSON mode không được gửi.
- **Giữ mạch giữa các chương**: chương có số nhận khoảng 600 ký tự cuối chương trước làm ngữ cảnh chỉ đọc; nửa sau của chương bị chia đôi cũng nhận đoạn cuối nửa đầu.
- **Chuẩn hóa tên sau biên tập**: tên trong bộ nhớ còn sót dạng convert được thay bằng dạng đã lưu.
- **Prompt cố định đứng trước**: server local (llama.cpp, LM Studio) dùng lại phần đầu prompt đã xử lý, chương sau bắt đầu nhanh hơn.

## Giữ tên chương

Giữ nguyên dòng tiêu đề chương, chỉ gửi thân chương cho AI. Cache cũ vẫn dùng được; không cần xóa dữ liệu hoặc API key.

## Menu AI Controls7

Trong menu chương: **Biên tập lại chương này** yêu cầu xác nhận; **Lỗi / thống kê AI** không gọi API. Cần cập nhật cả APK và extension để dùng. Bản dịch được app lưu vào kho chương và đánh dấu dịch sau khi ghi thành công, giữ bản gốc. Không gỡ extension để cập nhật.

# Cập nhật 1.3.0

Cache gọn hơn (không lưu lại bản sao chương gốc, cache cũ tự thu gọn) và hành động **Dọn cache truyện này** để xóa các bản biên tập đã lưu của truyện đang mở.

# Cập nhật 1.2.0

Dùng chung các cải tiến chất lượng với bản nhiều nguồn: bộ nhớ học cả cách viết đã biên tập và ưu tiên tên xuất hiện nhiều, chặn kết quả lặp/còn chữ Hán/mất dấu, nhận thêm dạng tiêu đề chương, ví dụ mẫu cho model local (tắt ở mục nâng cao), cấu hình `temperature`, và hành động **Kiểm tra kết nối AI**. Giữ nguyên cache.

# Cập nhật 1.1.1

Đã bỏ biên tập khoảng A–B; dùng tải chương theo mô hình dịch của vBook. Giữ nguyên định danh, khóa đã lưu và cache. Chỉ hiện cấu hình của nguồn AI đang chọn; bật mục nâng cao để chỉnh prompt/bộ nhớ và giới hạn nếu có.

# Local AI – Biên tập truyện convert 1.5.1

Bản **chỉ chạy local** của extension biên tập truyện convert: dùng một model AI chạy ngay trên máy bạn (Ollama, llama.cpp, LM Studio), điện thoại gọi qua **wifi LAN**. **Miễn phí, riêng tư, không gọi dịch vụ ngoài và không có fallback trả phí** — nếu server local không kết nối được, extension báo lỗi rõ ràng chứ không âm thầm dùng API khác.

Đây là extension riêng, cài song song được với bản nhiều nguồn (`DeepSeek – Biên tập truyện convert`). Cấu hình và bộ nhớ của hai bản tách biệt.

## Cập nhật / cài trong vBook

1. Thêm hoặc làm mới nguồn: https://raw.githubusercontent.com/HaoDH/vbook-patche/main/extensions/plugin.json
2. Cài **Local AI – Biên tập truyện convert** (metadata version **9**).
3. Trong cài đặt dịch của truyện: nguồn **Việt convert (QT/Hán Việt)**, đích **Tiếng Việt – biên tập**, model **Local (PC qua LAN)**.

Đường dẫn ZIP cố định: https://raw.githubusercontent.com/HaoDH/vbook-patche/main/extensions/convert-editor-local.zip

## 1. Dựng server trên PC

Chọn một trong các cách (tất cả đều là API chuẩn OpenAI):

- **LM Studio:** tab Developer → nạp model (vd Qwen3.5-9B), bật **Start Server** và **"Serve on Local Network"**. Endpoint `http://IP-PC:1234/v1` (port có thể khác, xem log server).
- **llama.cpp:** `llama-server -m <model.gguf> --host 0.0.0.0 --port 8080 -ngl 999 -c 8192 -fa`. Endpoint `http://IP-PC:8080`.
- **Ollama:** đặt `OLLAMA_HOST=0.0.0.0` rồi `ollama run qwen3.5:9b`. Endpoint `http://IP-PC:11434/v1`.

Điểm quan trọng: server phải nghe **0.0.0.0** (không phải 127.0.0.1) thì điện thoại mới gọi được. Lấy IP máy bằng `ipconfig` (dòng IPv4). Mở firewall Windows cho cổng tương ứng:
`New-NetFirewallRule -DisplayName "LocalAI LAN" -Direction Inbound -Protocol TCP -LocalPort 8080 -Action Allow`

Kiểm tra nhanh: trên điện thoại cùng wifi mở trình duyệt vào `http://IP-PC:PORT/v1/models` — ra JSON là thông.

Model gợi ý cho máy có GPU ~10 GB: **Qwen3.5-9B Q4_K_M** (tiếng Việt tự nhiên, bám prompt tốt).

## 2. Cấu hình trong extension

Mở cài đặt extension:

- **Địa chỉ server model (IP:port):** vd `http://192.168.1.10:1234/v1` (LM Studio) hoặc `http://192.168.1.10:8080` (llama.cpp). Với LM Studio/Ollama cần có `/v1`; từ bản 1.0.2 nếu bạn chỉ nhập `IP:port` thì extension tự thêm `/v1`. Nếu server báo "Unexpected endpoint" trong log tức là thiếu `/v1`.
- **ID / tên model:** LM Studio/llama.cpp để trống hoặc `local-model`; Ollama nhập đúng tên (vd `qwen3.5:9b`).
- **Dùng JSON mode:** để **tắt** (llama.cpp/LM Studio thường không theo JSON mode).
- **API key:** để trống (server local không cần).
- **Thời gian chờ mỗi chương:** mặc định 600 giây; tăng nếu model chạy chậm trên CPU.

## Tính năng biên tập

Giống bản nhiều nguồn: gửi **nguyên chương trong một lượt** để AI đủ ngữ cảnh và tự sửa ngắt dòng; lưu toàn chương theo truyện (bảng `edited_chapters`); bộ nhớ tên nhân vật/địa điểm/thuật ngữ theo truyện và **xuất/nhập dùng chung** giữa các truyện; **phong cách theo thể loại** (kiếm hiệp, ngôn tình, cung đấu, huyền huyễn…); **glossary dùng chung** mọi truyện; **tự chia nhỏ** chương khi model trả kết quả bị cắt (context nhỏ), chia đôi rồi biên tập từng nửa trên cùng server. Để xử lý nhiều chương, dùng chức năng tải theo model dịch sẵn có của vBook. Bật **Hiện cài đặt nâng cao** để sửa prompt và bộ nhớ. Ẩn mục không xóa cài đặt hay bản đã lưu.

Khác bản nhiều nguồn: chỉ một nguồn local, **không có DeepSeek và không fallback**. Lỗi kết nối server sẽ hiện trong Nhật ký (`Local Editor 1.0.2: server …`) thay vì tự dùng nguồn khác.

## Kiểm tra

```text
node --test tests/editor.test.cjs
```

Không phải sản phẩm chính thức của vBook, LM Studio, Ollama hay llama.cpp.

## 1.0.2
On a compatible HaoDH native build, foreground and background local editing share a chapter lock and recheck the saved result before sending another local request. Older APKs retain their previous behavior. Provider defaults and local-only restrictions remain unchanged.
