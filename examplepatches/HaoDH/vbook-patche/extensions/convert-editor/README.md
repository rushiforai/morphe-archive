## 1.17.0

- **Dịch danh sách truyện tiếng Trung ở trang khám phá/tìm kiếm**: tên truyện, tác giả, thể loại, nhãn có chữ Hán được DeepSeek dịch, tên theo âm Hán Việt, thể loại theo tên quen dùng (玄幻 → Huyền huyễn). Kết quả lưu dùng chung cho mọi truyện nên mỗi dòng chỉ tốn token một lần. Chữ tiếng Việt không gọi AI; lỗi thì giữ nguyên văn. Tắt được bằng “Dịch danh sách truyện tiếng Trung”.

## 1.16.1

- **Ổn định hơn khi DeepSeek quá tải**: lỗi 5xx/429 (DeepSeek không tính phí) được thử lại 1 lần thay vì báo lỗi ngay.
- Thời gian chờ mặc định của DeepSeek tăng từ 3 lên 5 phút: chương tiếng Trung dài thường mất 2–4 phút, trước đây dễ bị cắt khi đã tính phí.
- Không gọi trùng một chương: khi APK không khóa được chương (app gốc hoặc nguồn cài mới), lượt đến sau chờ kết quả của lượt đang chạy thay vì gọi DeepSeek lần nữa.
- Chương đã dịch xong vẫn hiển thị khi máy không lưu được cache hoặc bộ nhớ tên (trước đây báo lỗi dù đã tính phí).

## 1.16.0

- **Dịch trang chi tiết truyện tiếng Trung**: tên truyện, tác giả, giới thiệu, truyện gợi ý và bình luận có chữ Hán được DeepSeek dịch sang tiếng Việt, tên theo âm Hán Việt (陈不语 → Trần Bất Ngữ). Mỗi đoạn lưu lại nên chỉ tốn token một lần. Chữ đã là tiếng Việt không gọi AI; lỗi thì giữ nguyên văn. Tắt được bằng “Dịch tên truyện, tác giả, giới thiệu tiếng Trung”.

## 1.15.0

- **Dịch tên chương tiếng Trung trong danh mục**: trước đây danh mục chỉ thay tên nhân vật theo bộ nhớ, nên truyện raw tiếng Trung vẫn hiện “第1章 …” dù nội dung đã dịch. Giờ tên chương có chữ Hán được DeepSeek dịch theo lô khoảng 40 tên một lượt (lô đầu tự lấy thêm các chương kế tiếp), lưu lại từng tên nên mỗi tên chỉ tốn token một lần. Tên dịch phải giữ đúng số chương, không thì giữ tên gốc. Tắt được bằng “Dịch tên chương trong mục lục”.
- Tên chương đã là tiếng Việt (truyện convert) vẫn như cũ: không gọi AI, chỉ thay tên theo bộ nhớ.

## 1.14.0

- **Chỉ còn DeepSeek**: bỏ Gemini, OpenRouter, Groq, Cloudflare, Tùy chỉnh và PC LAN cùng các công tắc liên quan (cho phép nguồn trả phí, dự phòng, chuỗi nguồn miễn phí). Bộ chọn model chỉ còn DeepSeek Flash và DeepSeek V4 Pro. Ai đang chọn model khác sẽ tự chuyển sang DeepSeek Flash. Cache DeepSeek cũ được giữ nguyên.
- **Lỗi gần nhất có chi tiết**: màn thống kê và menu AI hiện nội dung lỗi thật kèm thời gian. Thông báo “Biên tập AI chưa thành công” của APK không cho biết lý do, nên muốn biết vì sao thì xem ở đây.
- Khóa chương của APK không còn làm hỏng chương đã dịch xong: nếu cầu nối APK lỗi ở bước lấy hoặc trả khóa, extension ghi log và vẫn trả bản biên tập (trước đây báo lỗi dù DeepSeek đã dịch xong).
- Thêm ngôn ngữ nguồn “Việt Convert” (vi-convert) theo chuẩn mới của vBook.

## 1.13.0

- **Dịch thẳng từ tiếng Trung (raw)**: thêm ngôn ngữ nguồn “Tiếng Trung (raw)”. Extension cũng tự nhận ra chương chủ yếu là chữ Hán. Chương tiếng Trung được dịch hẳn sang tiếng Việt tự nhiên, tên riêng theo âm Hán Việt, dịch cả tiêu đề chương.
- Sửa lỗi chương tiếng Trung luôn báo “dài bất thường”: bản dịch tiếng Việt thường dài gấp 3–6 lần số chữ Hán, nên trước đây bị loại dù AI đã dịch xong. Giờ giới hạn được nới riêng cho chương tiếng Trung, và chương còn sót nhiều chữ Hán sẽ bị loại.
- Chương Việt convert giữ nguyên prompt và cache như trước.

## 1.12.2

- Sửa nhận nhầm từ tiếng Việt bắt đầu bằng X (Xin, Xem, Xa, Xong, Xe…) là tên pinyin. Bản 1.12.1 vì thế gọi AI thêm 1 lượt cho gần như mọi chương, làm chương dịch lâu gấp đôi và dễ quá thời gian chờ hoặc chạm hạn mức.

## 1.12.1

- **Sửa tên bị đổi sang pinyin**: AI đôi khi viết tên theo phiên âm (vd “Shen đại ca” thay cho “Thẩm đại ca”). Prompt giờ dặn rõ giữ tên Hán Việt. Nếu kết quả vẫn còn tên kiểu Shen, Zhang, Xiao mà bản convert không có, extension gọi thêm 1 lượt ngắn để thay bằng tên trong bản convert. Tên pinyin không còn được học vào bộ nhớ, và mục cũ lỡ lưu dạng pinyin bị bỏ qua.
- **Hết báo lỗi cũ sau khi dịch thành công**: dòng “Lỗi gần nhất” trong menu AI được xóa khi một chương biên tập xong, thay vì giữ mãi lỗi của lần trước.

## Nâng cấp 1.12.0 (chất lượng bản dịch)

Không cần gỡ extension; cache, API key và bộ nhớ tên được giữ nguyên. Chương đã lưu chỉ biên tập lại khi bạn đặt văn mẫu hoặc bật sửa tiêu đề.

- **Nhập danh sách tên**: dán vào ô “Danh sách tên nhập nhanh” của truyện, mỗi dòng `tên convert=tên chuẩn` (thêm `=place` hoặc `=term` cho địa điểm, thuật ngữ; nhiều mục trên một dòng thì cách nhau bằng `;`), rồi chạy hành động **Nhập danh sách tên**. Tên dán vào sẽ ghi đè tên đã học. Hành động này cũng lấy thêm các tên trong từ điển Names của vBook cho truyện đó mà không ghi đè. Không gọi API.
- **Nhớ giới tính và vai vế nhân vật**: khi chương nói rõ, AI ghi lại thông tin như “Lâm Thanh: nữ, sư tỷ của Tiêu Viêm”. Ở các chương sau có nhân vật đó, thông tin được gửi kèm để AI chọn đúng hắn/nàng, huynh/tỷ thay vì đoán. Bạn sửa được trong “Bộ nhớ giới tính / vai vế nhân vật” ở mục nâng cao.
- **Văn mẫu của truyện**: dán 1–3 đoạn văn bạn thích (tối đa 1500 ký tự) để AI bắt chước giọng văn, nhịp câu và cách xưng hô. Để trống thì không dùng.
- **Biên tập cả tiêu đề chương** (nâng cao, tắt mặc định): AI sửa tiêu đề cho tự nhiên. Tiêu đề mới chỉ được nhận khi vẫn đúng số chương.
- **Chuẩn hóa tên trong mục lục** (bật mặc định): tên nhân vật và địa điểm trong mục lục được thay theo bộ nhớ, không gọi AI.

## 1.11.1

- **Chế độ dễ nghe TTS chuyển sang tắt mặc định** và nằm trong cài đặt nâng cao. Văn bản hiển thị đúng như AI biên tập, không còn tự đổi %, km, số La Mã hay dấu câu. Chỉ bật nếu nghe truyện bằng giọng đọc.

## Nâng cấp 1.11.0

- **Lý do lỗi trong thống kê**: mỗi lượt lỗi ghi loại lỗi (hết hạn mức ngày, giới hạn theo phút, quá tải, sai key, hết số dư, bị cắt, kết quả bị loại). Màn thống kê có dòng **Lý do lỗi 7 ngày**. Kết quả bị loại không còn tính là “xong”.
- **Thử nguồn miễn phí khác trước khi trả phí** (bật mặc định): nguồn đang chọn hết hạn mức/quá tải thì thử lần lượt Gemini, Groq, Cloudflare, OpenRouter :free đã nhập khóa, rồi mới tới dự phòng DeepSeek. Lỗi sai key vẫn báo thẳng. Thứ tự chỉnh ở mục nâng cao.
- **Ngân sách DeepSeek mỗi tháng (USD)**: chạm mức thì dừng gọi DeepSeek; thống kê hiện đã dùng bao nhiêu / ngân sách.
- **Bộ nhớ xưng hô**: AI ghi lại cách từng cặp nhân vật xưng hô (vd Lâm Động nói với Tiêu Viêm: ta – ngươi), gửi lại khi cả hai cùng xuất hiện để các chương nhất quán. Sửa ở “Bộ nhớ xưng hô của truyện” (mục nâng cao).

## Thống kê gọn 1.10.1

- **Thống kê token / chi phí AI** hiện mỗi ngày một dòng (mới nhất trước, tối đa 14 ngày): mỗi nguồn ghi số lượt, số lượt xong, lỗi, thiếu usage, token và tiền ước tính DeepSeek.
- Lượt DeepSeek cũ (trước 1.9.0) giờ cũng có tiền ước tính, tính từ token đã ghi theo giá cao điểm, đánh dấu (≤) vì là mức trần.
- Dòng **Tổng** và **Truyện này** có thêm chi phí trung bình mỗi lượt xong. Không gọi AI.

## Nâng cấp 1.10.0

Không cần gỡ extension; cache, API key và bộ nhớ tên được giữ nguyên.

- **Chế độ dễ nghe (TTS)**, bật mặc định ở cấu hình cơ bản: khi hiển thị, gộp dấu …/!!!/???, bỏ dòng kẻ trang trí và emoji, đổi dấu câu/ngoặc Trung sang dấu Việt, đọc `%`, `3~5`, `km/kg/cm/mm` và số La Mã sau tầng/cấp/quyển. Chỉ xử lý lúc hiển thị, cache vẫn giữ nguyên bản AI.
- **Giảm suy nghĩ của model**: Gemini Flash và Groq gpt-oss gửi `reasoning_effort=low`, Groq Qwen3 gửi `none`, tiết kiệm hạn mức free và nhanh hơn. Gemini Flash-Lite và DeepSeek không đổi. Model nào từ chối tham số sẽ tự gửi lại không kèm. Chỉnh ở mục nâng cao.
- **Prompt thân thiện với cache DeepSeek**: phần cố định đứng trước, bộ nhớ tên và ngữ cảnh của từng chương đứng sau để nhiều token tính giá cache hơn.
- **AI trả văn bản thuần** (mặc định bật): không bọc cả chương trong JSON nên bớt token và hết lỗi “trả sai JSON”. Tên học được nằm sau dòng `@@TERMS@@`. Vẫn nhận kiểu JSON cũ; chữ ký cache không đổi.
- **Giữ mạch giữa các chương**: chương có số (Chương 12…) nhận khoảng 600 ký tự cuối của chương trước đã biên tập làm ngữ cảnh chỉ đọc.
- **Chuẩn hóa tên sau biên tập**: tên nhân vật/địa điểm trong bộ nhớ còn sót dạng convert được thay bằng dạng đã lưu, không gọi AI thêm.
- **Danh sách model, giá và giờ cao điểm cập nhật từ xa**: mỗi ngày tải `catalog.json` trong repo (không gửi dữ liệu nào), kiểm tra chặt; tắt được ở mục nâng cao.
- **Giờ cao điểm DeepSeek**: thống kê cho biết giờ cao điểm theo giờ máy và hiện đang cao hay thấp điểm. Tùy chọn chặn hành động Chuẩn bị N chương bằng DeepSeek trong giờ cao điểm (APK cũ).
- **Gộp chương ngắn** khi Chuẩn bị N chương (APK cũ): tối đa 4 chương ≤ 3000 ký tự trong 1 lượt; sai dấu chương thì tự làm lại từng chương.
- **Soát lại chương nghi lỗi** (tắt mặc định): bản biên tập ngắn hơn 70% hoặc dài hơn 150% bản gốc được soát thêm 1 lượt; lỗi thì giữ bản nháp.
- Kiểm thử tự động chạy trên GitHub cho mỗi thay đổi trong `extensions/`.

## Giữ tên chương

Giữ nguyên dòng tiêu đề chương, chỉ gửi thân chương cho AI. Cache cũ vẫn dùng được; không cần xóa dữ liệu hoặc API key.

## Menu AI Controls7

Trong menu chương: **Biên tập lại chương này** yêu cầu xác nhận; **Lỗi / thống kê AI** không gọi API. Cần cập nhật cả APK và extension để dùng. Bản dịch được app lưu vào kho chương và đánh dấu dịch sau khi ghi thành công, giữ bản gốc. Không gỡ extension để cập nhật.

## Cache gọn và chi phí DeepSeek 1.9.0

- Bản biên tập lưu trên máy không còn chứa bản sao chương gốc và prompt, chỉ còn dấu vân tay 128-bit cùng độ dài chương. Cache cũ vẫn dùng được và tự thu gọn ở lần đọc đầu tiên, không gọi AI lại.
- Hành động mới **Dọn cache truyện này**: xóa các bản biên tập đã lưu của truyện đang mở. Chương gốc, bộ nhớ tên, cấu hình và API key được giữ. Đọc lại sẽ gọi AI.
- Thống kê ước tính chi phí DeepSeek bằng USD theo bảng giá niêm yết (kiểm tra ngày 2026-11-30): có tính giá token trùng cache và giờ cao điểm/thấp điểm. Đây chỉ là ước tính, không phải hóa đơn. Nếu API tự báo chi phí thì dùng số của API.

## Chất lượng biên tập 1.8.0

- Bộ nhớ tự học lưu cả cách viết: AI trả `[loại, dạng convert, dạng đã dùng]`, nên tên được học theo đúng dạng đã biên tập. Phản hồi kiểu cũ vẫn dùng được.
- Bộ nhớ gửi trước những tên xuất hiện nhiều nhất trong chương (tối đa 16 mục).
- Từ chối thêm kết quả dài gấp 3 bản gốc, lặp một câu nhiều lần, còn nhiều chữ Hán, hoặc mất dấu tiếng Việt.
- Nhận thêm dòng tiêu đề "Đệ … chương", "Chương mười hai", "第12章", "Phiên ngoại 3".
- Ví dụ mẫu convert → biên tập cho model nhỏ (Groq, Cloudflare, Tùy chỉnh, PC local); tắt ở mục nâng cao. Không làm mất cache.
- Cấu hình `temperature` (nâng cao), mặc định 0.2. Chỉ giá trị khác 0.2 mới tạo kết quả mới.
- Hành động **Kiểm tra kết nối AI**: 1 lượt rất ngắn để thử khóa, endpoint và model.

## An toàn chi phí 1.7.3

- Thiếu API key, endpoint hoặc ID model của nguồn đang chọn: báo lỗi ngay, không tự chuyển sang DeepSeek trả phí.
- Lỗi 429 do giới hạn theo phút (Gemini, Groq, OpenRouter): chờ theo thời gian API báo (tối đa 60 giây, 2 lần) rồi thử lại cùng nguồn. Chỉ hết hạn mức ngày mới dùng dự phòng DeepSeek. Nếu app không hỗ trợ chờ, giữ cách cũ.
- Lỗi 5xx: chờ 2 rồi 5 giây giữa các lần thử lại.
- Lỗi mạng hoặc lỗi HTTP không có usage được ghi là "lượt lỗi", không còn khóa giới hạn token cả ngày. Lượt thành công mà thiếu usage vẫn dừng như trước.
- Chương rõ ràng vượt ngân sách đầu ra của nguồn (vd Cloudflare 8192 token) được chia đôi trước khi gửi, tránh trả tiền cho kết quả bị cắt. Nửa sau nhận đoạn cuối nửa trước làm ngữ cảnh để giữ tên và xưng hô.

# DeepSeek – Biên tập truyện convert 1.11.1

Biên tập bản convert tiếng Việt thành tiếng Việt tự nhiên bằng DeepSeek, Gemini, OpenRouter, Groq, Cloudflare, API tương thích hoặc model trên PC qua LAN. Gửi nguyên chương để AI có đủ ngữ cảnh và tự sửa ngắt dòng; không ép giữ số đoạn.

## Cập nhật trong vBook

Làm mới nguồn https://raw.githubusercontent.com/HaoDH/vbook-patche/main/extensions/plugin.json rồi cập nhật extension lên metadata **31**. Không gỡ extension. Tên, nguồn và URL ZIP giữ nguyên để giữ cấu hình, API key và bộ nhớ.

URL ZIP cố định: https://raw.githubusercontent.com/HaoDH/vbook-patche/main/extensions/convert-editor.zip

## Chọn model và cấu hình

1. Trong cài đặt dịch của truyện, chọn extension này, nguồn **Việt convert (QT/Hán Việt)** và model AI mong muốn.
2. Chọn đích **Tiếng Việt – biên tập** (mã `qaa`). Truyện đã chọn đích `vi` cũ vẫn chạy để tương thích, nhưng nên chọn lại đích này.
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

Kết quả rỗng, JSON lỗi, bị cắt, quá ngắn, quá dài/lặp, còn nhiều chữ Hán hoặc mất dấu tiếng Việt bị từ chối. Chương bị cắt có thể chia đôi và thử lại trên cùng nguồn nếu bật tính năng này. Bản hợp lệ cũ được giữ khi xử lý lỗi. AI vẫn có thể sửa sai hoặc bỏ ý; không có kiểm chứng ngữ nghĩa đầy đủ.

Hướng dẫn PC qua LAN: [LOCAL-LAN.md](LOCAL-LAN.md). Extension Local riêng không có fallback cloud.

## Kiểm tra

Chạy `node --test tests/editor.test.cjs`. Kiểm thử dùng khóa giả/phản hồi giả, không gọi API trả phí. Bản APK AI6 được kiểm tra build, chữ ký và đối chiếu DEX; không kiểm tra trên điện thoại theo yêu cầu người dùng.
