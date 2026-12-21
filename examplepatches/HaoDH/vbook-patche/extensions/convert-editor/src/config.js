load('common.js');
function execute() {
    var book = ceBook(), id = book && book.id ? String(book.id) : '';
    var instructionsKey = id ? 'instructions_' + id : 'instructions';
    var glossaryKey = id ? 'glossary_' + id : 'glossary';
    for (var style in CE_STYLES) {
        if (!Object.prototype.hasOwnProperty.call(CE_STYLES, style)) continue;
        if (localDatabase.get('', CE_PROMPT_TABLE, style) === null || localDatabase.get('', CE_PROMPT_TABLE, style) === undefined)
            localDatabase.upsert('', CE_PROMPT_TABLE, style, CE_STYLES[style]);
    }
    var config = {
        prepare_count:{title:'Số chương kế tiếp cần chuẩn bị',subtitle:'1–10, mặc định 3. Dùng trong hành động Chuẩn bị N chương kế tiếp; bắt đầu sau chương đang đọc, chỉ dùng chương đã tải. Không tự chạy nền.',default:'3',mode:'input',format:'number'},
        api_key:{title:'DeepSeek API key',subtitle:'Bắt buộc. Lấy tại platform.deepseek.com/api_keys. Chỉ gọi api.deepseek.com. Không chia sẻ khóa API.',default:'',mode:'input',format:'text'},
        fallback_deepseek:{title:'Tự chuyển sang DeepSeek khi nguồn free hết hạn mức',subtitle:'Tắt mặc định. Khi bật cùng Cho phép nguồn có thể tính phí và có DeepSeek key: có thể dùng DeepSeek Flash nếu nguồn chính hết hạn mức ngày/quá tải hoặc trả kết quả lỗi/bị cắt. Giới hạn theo phút được chờ rồi thử lại trên cùng nguồn. Thiếu khóa/endpoint/model và lỗi HTTP 401/402/403 báo trực tiếp, không chuyển DeepSeek. Mỗi lượt dự phòng có thể tính phí.',default:'false',mode:'toggle'},
        allow_paid:{title:'Cho phép nguồn có thể tính phí',subtitle:'Tắt mặc định: chặn DeepSeek, tùy chỉnh và OpenRouter không có đuôi :free. Dự phòng cần bật riêng. Gemini/Groq/Cloudflare phụ thuộc gói tài khoản của bạn; không bảo đảm hóa đơn 0.',default:'false',mode:'toggle'},
        monthly_budget_usd:{title:'Ngân sách DeepSeek mỗi tháng (USD)',subtitle:'0 = không giới hạn. Ví dụ 1 hoặc 0.5. Trước mỗi lượt DeepSeek, so với chi phí ước tính tháng này theo bảng giá; chạm mức thì dừng và báo lỗi, không gọi thêm. Là ước tính, không phải hóa đơn.',default:'0',mode:'input',format:'text'},
        free_chain:{title:'Thử các nguồn miễn phí khác trước khi trả phí',subtitle:'Bật mặc định. Khi nguồn đang chọn hết hạn mức/quá tải/trả kết quả lỗi, thử lần lượt các nguồn miễn phí đã nhập khóa (Gemini, Groq, Cloudflare, OpenRouter :free) trước khi dùng dự phòng DeepSeek. Nguồn chưa nhập khóa được bỏ qua.',default:'true',mode:'toggle'},
        free_chain_order:{title:'Thứ tự nguồn miễn phí dự phòng',subtitle:'Danh sách ID model cách nhau bằng dấu phẩy. Mặc định: gemini-flash-lite,groq-free,cloudflare-free,openrouter-free.',default:'gemini-flash-lite,groq-free,cloudflare-free,openrouter-free',mode:'input',format:'text'},
        daily_request_limit:{title:'Giới hạn lượt gọi AI mỗi ngày trên máy',subtitle:'0 = không giới hạn. Tính cả thử lại/chia nhỏ/dự phòng, không tính cache. Ngày theo đồng hồ máy. Gọi đồng thời có thể vượt; không phải hạn mức hóa đơn.',default:'0',mode:'input',format:'number'},
        daily_token_limit:{title:'Giới hạn token đã báo mỗi ngày trên máy',subtitle:'0 = không giới hạn. Kiểm tra trước mỗi lượt; một lượt có thể vượt số còn lại. Thiếu usage sẽ dừng lượt tiếp khi bật giới hạn. Không phải hạn mức hóa đơn.',default:'0',mode:'input',format:'number'},
        reedit_chapter:{title:'Mục chương biên tập lại',subtitle:'Số thứ tự mục lục từ 1; để trống dùng chương hiện tại. Xem tên chương trong hành động trước khi chạy. Giữ cache cũ đến khi thành công.',default:'',mode:'input',format:'number'},
        auto_split:{title:'Tự chia nhỏ khi chương bị cắt',subtitle:'Khi model trả kết quả bị cắt vì chương quá dài, tự chia đôi chương và biên tập từng nửa rồi ghép lại, thay vì phải chuyển sang DeepSeek. Giữ nguyên nguồn đang dùng.',default:'true',mode:'toggle'},
        gemini_api_key:{title:'Gemini API key (miễn phí)',subtitle:'Lấy tại aistudio.google.com/apikey. Dùng khi chọn model Gemini. Lưu ý: dữ liệu bản free có thể được Google dùng để huấn luyện.',default:'',mode:'input',format:'text'},
        openrouter_api_key:{title:'OpenRouter API key',subtitle:'Lấy tại openrouter.ai/keys. Dùng khi chọn model OpenRouter.',default:'',mode:'input',format:'text'},
        openrouter_model:{title:'ID model OpenRouter',subtitle:'Ví dụ model miễn phí: deepseek/deepseek-chat-v3.1:free hoặc qwen/qwen3-coder:free. Dán đúng ID model từ openrouter.ai/models.',default:'',mode:'input',format:'text'},
        groq_api_key:{title:'Groq API key (miễn phí)',subtitle:'Lấy tại console.groq.com/keys. Dùng khi chọn model Groq.',default:'',mode:'input',format:'text'},
        groq_model:{title:'ID model Groq',subtitle:'Ví dụ: openai/gpt-oss-120b hoặc qwen/qwen3-32b. Xem danh sách tại console.groq.com/docs/models.',default:'openai/gpt-oss-120b',mode:'input',format:'text'},
        cloudflare_account_id:{title:'Cloudflare Account ID',subtitle:'Dùng khi chọn model Cloudflare Workers AI. Lấy ở dash.cloudflare.com (trang Workers & Pages). Endpoint được dựng từ ID này.',default:'',mode:'input',format:'text'},
        cloudflare_api_key:{title:'Cloudflare API token (miễn phí)',subtitle:'Token có quyền Workers AI, tạo ở dash.cloudflare.com/profile/api-tokens. Dùng khi chọn model Cloudflare.',default:'',mode:'input',format:'text'},
        cloudflare_model:{title:'ID model Cloudflare',subtitle:'Ví dụ: @cf/meta/llama-3.3-70b-instruct-fp8-fast, @cf/qwen/qwen2.5-coder-32b-instruct. Xem developers.cloudflare.com/workers-ai/models.',default:'@cf/meta/llama-3.3-70b-instruct-fp8-fast',mode:'input',format:'text'},
        custom_base_url:{title:'Endpoint tùy chỉnh (OpenAI-compatible)',subtitle:'Dùng khi chọn model Tùy chỉnh. Nhập base URL (vd https://host/v1) hoặc đầy đủ .../chat/completions. Z.ai: https://api.z.ai/api/paas/v4. Local llama.cpp: http://127.0.0.1:8080',default:'',mode:'input',format:'text'},
        custom_api_key:{title:'API key cho endpoint tùy chỉnh',subtitle:'Khóa Bearer gửi tới endpoint tùy chỉnh ở trên. Server local không cần key thì nhập ký tự bất kỳ (vd: local).',default:'',mode:'input',format:'text'},
        custom_model:{title:'ID model cho endpoint tùy chỉnh',subtitle:'Ví dụ: glm-4.6-flash, hoặc tên model đang chạy trên server local.',default:'',mode:'input',format:'text'},
        custom_json_mode:{title:'Dùng JSON mode cho nguồn Tùy chỉnh',subtitle:'Bật: gửi response_format JSON (hợp API lớn). Tắt khi dùng server local như llama.cpp hay model không hỗ trợ JSON mode, để tránh lỗi trả sai JSON.',default:'true',mode:'toggle'},
        lan_base_url:{title:'Địa chỉ PC local (LAN)',subtitle:'Dùng khi chọn model “PC local (LAN)”. Nhập IP:port của PC chạy model, vd http://192.168.1.10:8080 (llama.cpp) hoặc http://192.168.1.10:11434/v1 (Ollama). Điện thoại và PC phải cùng wifi.',default:'',mode:'input',format:'text'},
        lan_model:{title:'ID model PC local (LAN)',subtitle:'Tên model đang chạy trên PC. Với llama.cpp nhập gì cũng được (server bỏ qua). Với Ollama nhập đúng tên model, vd qwen3.5:9b.',default:'',mode:'input',format:'text'},
        lan_json_mode:{title:'Dùng JSON mode cho PC local (LAN)',subtitle:'Mặc định tắt vì llama.cpp thường không theo response_format. Bật nếu server local của bạn hỗ trợ JSON mode (một số bản Ollama).',default:'false',mode:'toggle'},
        lan_api_key:{title:'API key cho PC local (LAN) (nếu có)',subtitle:'Hầu hết server local không cần key, để trống là được. Chỉ nhập nếu bạn đặt API key cho server (vd llama-server --api-key).',default:'',mode:'input',format:'text'},
        request_timeout:{title:'Thời gian chờ mỗi chương (giây)',subtitle:'Để trống dùng mặc định: 600 giây cho PC local, 180 giây cho nguồn trên mạng. Tăng nếu model local chạy chậm trên CPU. Tối đa 1800.',default:'',mode:'input',format:'number'},
        temperature:{title:'Độ sáng tạo (temperature)',subtitle:'0–2, để trống = 0.2 (bám sát bản gốc). Tăng nhẹ (0.4–0.7) nếu câu văn quá cứng. Đổi giá trị sẽ tạo kết quả mới cho chương chưa lưu với giá trị đó.',default:'',mode:'input',format:'text'},
        few_shot:{title:'Thêm ví dụ mẫu cho model nhỏ',subtitle:'Gửi kèm 3 cặp câu convert → biên tập cho Groq, Cloudflare, Tùy chỉnh và PC local để model nhỏ hiểu cách sửa. Không áp dụng cho DeepSeek/Gemini/OpenRouter. Không làm mất cache.',default:'true',mode:'toggle'},
        tts_friendly:{title:'Chế độ dễ nghe khi đọc bằng TTS (tắt mặc định)',subtitle:'Chỉ bật nếu nghe truyện bằng giọng đọc: viết lại một số ký hiệu (%, km, số La Mã) thành chữ. Làm sạch văn bản khi hiển thị để giọng đọc trơn hơn: gộp dấu …/!!!/???, bỏ dòng kẻ trang trí và emoji, đổi dấu câu/ngoặc Trung sang dấu Việt, đọc %, km, kg, số La Mã sau tầng/cấp/quyển. Không gọi AI, không đổi cache; tắt là thấy lại bản gốc của AI.',default:'false',mode:'toggle'},
        plain_output:{title:'AI trả văn bản thuần (không bọc JSON)',subtitle:'Bật: AI trả thẳng toàn văn, không phải bọc cả chương trong JSON nên bớt token và không còn lỗi “trả sai JSON”. Vẫn nhận kết quả JSON kiểu cũ. Tắt để quay về JSON mode. Không làm mất cache.',default:'true',mode:'toggle'},
        reasoning_effort:{title:'Mức suy nghĩ của model (reasoning)',subtitle:'Để trống = tự động: Gemini Flash và Groq gpt-oss dùng low, Groq Qwen3 dùng none, để tiết kiệm hạn mức và chạy nhanh hơn. off = không gửi. Hoặc nhập none/minimal/low/medium/high. Model không nhận tham số này sẽ tự gửi lại không kèm.',default:'',mode:'input',format:'text'},
        chapter_context:{title:'Giữ mạch giữa các chương',subtitle:'Gửi kèm khoảng 600 ký tự cuối chương trước (đã biên tập) để giữ tên, xưng hô và giọng kể. Chỉ dùng khi tiêu đề có số chương (Chương 12…) và chương trước đã biên tập. Tốn thêm khoảng 250 token mỗi chương. Không làm mất cache.',default:'true',mode:'toggle'},
        normalize_names:{title:'Chuẩn hóa tên sau biên tập',subtitle:'Nếu tên nhân vật/địa điểm trong bộ nhớ còn sót dạng convert trong kết quả, tự thay bằng dạng đã lưu. Không gọi AI thêm.',default:'true',mode:'toggle'},
        edit_titles:{title:'Biên tập cả tiêu đề chương',subtitle:'Tắt mặc định. Bật: gửi tiêu đề cùng chương để AI sửa cho tự nhiên; chỉ nhận tiêu đề mới khi còn đúng số chương, không thì giữ tiêu đề gốc. Chương đã lưu sẽ được biên tập lại khi đọc (tốn token); tắt chế độ gộp chương ngắn.',default:'false',mode:'toggle'},
        fix_pinyin:{title:'Sửa tên bị đổi sang pinyin',subtitle:'Bật mặc định. Nếu bản biên tập còn tên kiểu Shen, Zhang, Xiao mà bản convert không có, gọi thêm 1 lượt ngắn cùng nguồn để thay bằng tên Hán Việt trong bản convert. Chỉ tốn token khi gặp lỗi này.',default:'true',mode:'toggle'},
        toc_translate:{title:'Dịch tên chương trong mục lục',subtitle:'Bật mặc định. Tiêu đề chương tiếng Trung trong danh mục được AI dịch theo lô khoảng 40 tiêu đề một lượt và lưu lại, mỗi tiêu đề chỉ tốn token một lần (rất ít). Tiêu đề đã là tiếng Việt (convert) không gọi AI. Giữ đúng số chương; lỗi thì giữ tiêu đề gốc.',default:'true',mode:'toggle'},
        detail_translate:{title:'Dịch tên truyện, tác giả, giới thiệu tiếng Trung',subtitle:'Bật mặc định. Trang chi tiết của truyện raw (tên truyện, tác giả, giới thiệu, bình luận) được AI dịch sang tiếng Việt, tên theo âm Hán Việt; lưu lại nên mỗi đoạn chỉ tốn token một lần. Chữ đã là tiếng Việt không gọi AI; lỗi thì giữ nguyên văn.',default:'true',mode:'toggle'},
        discovery_translate:{title:'Dịch danh sách truyện tiếng Trung (khám phá, tìm kiếm)',subtitle:'Bật mặc định. Tên truyện, tác giả, thể loại tiếng Trung ở trang khám phá/tìm kiếm được AI dịch, tên theo âm Hán Việt; lưu lại dùng chung mọi truyện nên mỗi dòng chỉ tốn token một lần. Chữ tiếng Việt không gọi AI; lỗi thì giữ nguyên văn.',default:'true',mode:'toggle'},
        toc_names:{title:'Chuẩn hóa tên trong mục lục',subtitle:'Thay tên nhân vật/địa điểm trong tiêu đề mục lục bằng dạng đã lưu trong bộ nhớ. Không gọi AI, không tốn token.',default:'true',mode:'toggle'},
        review_pass:{title:'Soát lại chương nghi lỗi',subtitle:'Tắt mặc định. Khi bật: nếu bản biên tập ngắn hơn 70% hoặc dài hơn 150% bản gốc, gọi thêm 1 lượt cùng nguồn để bổ sung ý thiếu/sửa lặp. Tốn thêm khoảng gấp đôi token cho chương đó. Lỗi thì giữ bản nháp.',default:'false',mode:'toggle'},
        batch_short:{title:'Gộp chương ngắn khi chuẩn bị hàng loạt',subtitle:'Trong hành động Chuẩn bị N chương: gộp tối đa 4 chương ngắn (mỗi chương ≤ 3000 ký tự) vào 1 lượt gọi để tiết kiệm lượt và prompt. Kết quả sai dấu chương thì tự biên tập lại từng chương. Cần bật AI trả văn bản thuần.',default:'true',mode:'toggle'},
        offpeak_batch:{title:'Chỉ chuẩn bị hàng loạt ngoài giờ cao điểm DeepSeek',subtitle:'Giờ cao điểm DeepSeek giá gấp đôi: '+cePeakLabel()+'. Bật để hành động Chuẩn bị N chương từ chối chạy bằng DeepSeek trong giờ này. Không ảnh hưởng đọc từng chương.',default:'false',mode:'toggle'},
        remote_catalog:{title:'Cập nhật danh sách model và giá từ xa',subtitle:'Mỗi ngày tải 1 file nhỏ từ repo vbook-patche để cập nhật ID model DeepSeek/Gemini, bảng giá và giờ cao điểm DeepSeek mà không cần ra bản extension mới. Không gửi dữ liệu nào đi. Tắt để chỉ dùng giá trị có sẵn.',default:'true',mode:'toggle'},
        use_memory:{title:'Dùng bộ nhớ cục bộ',subtitle:'Áp dụng tên nhân vật, địa điểm, thuật ngữ đã lưu của từng truyện. Chỉ gửi các mục liên quan trong đoạn.',default:'true',mode:'toggle'},
        auto_memory:{title:'Tự ghi nhớ trong lúc biên tập',subtitle:'Lấy tối đa 8 tên/thuật ngữ từ chính lượt biên tập, không gọi thêm API riêng. Không tự sửa mục đã lưu.',default:'true',mode:'toggle'},
        shared_glossary:{title:'Tên / thuật ngữ dùng chung (mọi truyện)',subtitle:'Áp dụng cho tất cả truyện. Ví dụ: cách xưng hô, tên riêng, thuật ngữ muốn thống nhất. Bản riêng của từng truyện ưu tiên hơn khi khác nhau.',default:'',mode:'input',format:'text'},
        ce_shared_memory:{title:'Bộ nhớ dùng chung (xuất/nhập giữa truyện)',subtitle:'Nơi chứa tên/thuật ngữ khi dùng chức năng Xuất/Nhập bộ nhớ dùng chung. Key dạng loại|tên (character/place/term). Có thể sửa hoặc xóa tại đây.',mode:'database'},
        system_prompt:{title:'Prompt hệ thống biên tập',subtitle:'Tùy chỉnh như DeepSeek Translate. Biến: {source_language}, {target_language}, {style_prompt}, {source_prompt}, {custom_instruction}, {memory_prompt}. Gửi nguyên chương; AI tự nối/tách đoạn theo ngữ cảnh. Quy ước JSON được thêm tự động.',default:ceDefaultSystemPrompt(),mode:'input',format:'text'},
        editing_prompts:{title:'Prompt phong cách biên tập',subtitle:'Dùng chung cho các truyện. Để trống bookId; key là ID phong cách (natural, wuxia, modern hoặc ID mới), value là prompt. Phong cách mới hiện trong bộ chọn.',mode:'database'},
    };
    config[instructionsKey] = {title:id?'Yêu cầu biên tập riêng cho truyện':'Yêu cầu biên tập mặc định',subtitle:'Ví dụ: giữ ta/ngươi, không đổi tên nhân vật. Đổi yêu cầu: tải lại chương để bỏ cache của vBook.',default:'',mode:'input',format:'text'};
    config[glossaryKey] = {title:id?'Tên / thuật ngữ của truyện này':'Tên / thuật ngữ mặc định',subtitle:'Yêu cầu thủ công ưu tiên hơn mục học tự động. Có thể ghi cách xưng hô hoặc tên cần giữ.',default:'',mode:'input',format:'text'};
    if (id) {
        config['name_list_' + id] = {title:'Danh sách tên nhập nhanh',subtitle:'Mỗi dòng (hoặc cách nhau bằng ;): tên convert=tên chuẩn, thêm =place hoặc =term nếu là địa điểm/thuật ngữ. Vd: Lâm động=Lâm Động; thanh vân tông=Thanh Vân Tông=place. Rồi chạy hành động “Nhập danh sách tên”; tên dán ở đây ghi đè tên đã học.',default:'',mode:'input',format:'text'};
        config['style_sample_' + id] = {title:'Văn mẫu của truyện',subtitle:'Dán 1–3 đoạn văn bạn thích (tối đa 1500 ký tự, vd một đoạn bản dịch chuẩn) để AI bắt chước giọng văn, nhịp câu, xưng hô. Để trống = không dùng. Đổi văn mẫu sẽ biên tập lại các chương đọc sau đó (tốn token).',default:'',mode:'input',format:'text'};
    }
    if (id) {
        config.ce_characters = {title:'Bộ nhớ nhân vật của truyện',subtitle:'Key: tên/biệt danh trong bản convert; value: cách viết muốn giữ. Tự học không ghi đè mục đã có.',mode:'database'};
        config.ce_places = {title:'Bộ nhớ địa điểm của truyện',subtitle:'Key: tên trong bản convert; value: cách viết chuẩn. Mỗi truyện lưu riêng.',mode:'database'};
        config.ce_address = {title:'Bộ nhớ xưng hô của truyện',subtitle:'Key: người nói|người nghe (vd Lâm Động|Tiêu Viêm); value: cách xưng – gọi (vd ta – ngươi). Tự học từ lượt biên tập, không ghi đè mục đã có; chỉ gửi khi cả hai tên có trong chương.',mode:'database'};
        config.ce_people = {title:'Bộ nhớ giới tính / vai vế nhân vật',subtitle:'Key: tên nhân vật như trong bản biên tập; value: giới tính và vai vế (vd nữ, sư tỷ của Tiêu Viêm). Tự học khi chương nói rõ, không ghi đè mục đã có; chỉ gửi khi nhân vật có trong chương.',mode:'database'};
        config.ce_terms = {title:'Bộ nhớ thuật ngữ / tổ chức',subtitle:'Cảnh giới, công pháp, tông môn… Key: tên gốc; value: cách viết muốn dùng.',mode:'database'};
        config['memory_revision_' + id] = {title:'Phiên bản bộ nhớ của truyện',subtitle:'Mặc định 1. Sau khi sửa tên thủ công, tăng số này nếu muốn biên tập lại cả các đoạn đã lưu; có thể tốn API. Sau đó tải lại chương.',default:'1',mode:'input',format:'number'};
    }
    config.ce_advanced = {title:'Hiện cài đặt nâng cao',subtitle:'Đang cấu hình: '+ceModelInfo(ceDefaultModel()).name+'. Đổi model trong cài đặt dịch của vBook, rồi mở lại cấu hình extension.',default:'false',mode:'toggle'};
    if (ceNativeQueueControls()) { delete config.prepare_count; delete config.batch_short; delete config.offpeak_batch; }
    if (ceNativeMenuSupported()) delete config.reedit_chapter;
    var provider = ceModelInfo(ceDefaultModel()).provider;
    var providerFields = {
        deepseek:['api_key'], gemini:['gemini_api_key'],
        openrouter:['openrouter_api_key','openrouter_model'], groq:['groq_api_key','groq_model'],
        cloudflare:['cloudflare_account_id','cloudflare_api_key','cloudflare_model'],
        custom:['custom_base_url','custom_api_key','custom_model','custom_json_mode'],
        lan:['lan_base_url','lan_api_key','lan_model','lan_json_mode']
    };
    for (var source in providerFields) {
        if (source === provider || (source === 'deepseek' && ceConfig('fallback_deepseek','false') === 'true')) continue;
        for (var f=0; f<providerFields[source].length; f++) delete config[providerFields[source][f]];
    }
    if (ceConfig('ce_advanced','false') !== 'true') {
        var advanced = ['fix_pinyin','edit_titles','toc_names','tts_friendly','free_chain_order','plain_output','reasoning_effort','chapter_context','normalize_names','review_pass','batch_short','offpeak_batch','remote_catalog','temperature','few_shot','daily_request_limit','daily_token_limit','auto_split','request_timeout','auto_memory','shared_glossary','ce_shared_memory','system_prompt','editing_prompts'];
        for (var n=0; n<advanced.length; n++) delete config[advanced[n]];
        if (id) {
            delete config.ce_characters; delete config.ce_places; delete config.ce_terms; delete config.ce_address; delete config.ce_people;
            delete config['memory_revision_' + id];
        }
    }
    // DeepSeek-only build: the other sources and their fallback/free-chain switches are hidden.
    var notDeepSeek = ['fallback_deepseek','allow_paid','free_chain','free_chain_order','few_shot','reasoning_effort',
        'gemini_api_key','openrouter_api_key','openrouter_model','groq_api_key','groq_model','cloudflare_account_id','cloudflare_api_key','cloudflare_model',
        'custom_base_url','custom_api_key','custom_model','custom_json_mode','lan_base_url','lan_api_key','lan_model','lan_json_mode'];
    for (var x = 0; x < notDeepSeek.length; x++) delete config[notDeepSeek[x]];
    return Response.success(config);
}
