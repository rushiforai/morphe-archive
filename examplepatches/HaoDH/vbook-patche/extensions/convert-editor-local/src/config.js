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
        local_base_url:{title:'Địa chỉ server model (IP:port)',subtitle:'Server chạy trên máy bạn. LM Studio: http://IP-PC:1234/v1 (bật “Serve on Local Network”). llama.cpp: http://IP-PC:8080 (chạy --host 0.0.0.0). Ollama: http://IP-PC:11434/v1. Điện thoại và PC phải cùng wifi. Lấy IP bằng ipconfig.',default:'',mode:'input',format:'text'},
        local_model:{title:'ID / tên model',subtitle:'Tên model đang chạy trên server. LM Studio/llama.cpp có thể để “local-model” hoặc để trống (server dùng model đang nạp). Ollama nhập đúng tên, vd qwen3.5:9b.',default:'',mode:'input',format:'text'},
        local_json_mode:{title:'Dùng JSON mode',subtitle:'Mặc định tắt vì llama.cpp/LM Studio thường không theo response_format. Bật nếu server của bạn hỗ trợ JSON mode (vài bản Ollama).',default:'false',mode:'toggle'},
        local_api_key:{title:'API key (nếu server yêu cầu)',subtitle:'Phần lớn server local không cần key — để trống là được. Chỉ nhập nếu bạn đặt API key cho server (vd llama-server --api-key).',default:'',mode:'input',format:'text'},
        request_timeout:{title:'Thời gian chờ mỗi chương (giây)',subtitle:'Để trống dùng mặc định 600 giây. Tăng nếu model chạy chậm trên CPU. Tối đa 1800.',default:'',mode:'input',format:'number'},
        auto_split:{title:'Tự chia nhỏ khi chương bị cắt',subtitle:'Khi model trả kết quả bị cắt vì chương quá dài (context nhỏ), tự chia đôi chương và biên tập từng nửa trên cùng server rồi ghép lại.',default:'true',mode:'toggle'},
        temperature:{title:'Độ sáng tạo (temperature)',subtitle:'0–2, để trống = 0.2 (bám sát bản gốc). Tăng nhẹ (0.4–0.7) nếu câu văn quá cứng. Đổi giá trị sẽ tạo kết quả mới cho chương chưa lưu với giá trị đó.',default:'',mode:'input',format:'text'},
        few_shot:{title:'Thêm ví dụ mẫu cho model nhỏ',subtitle:'Gửi kèm 3 cặp câu convert → biên tập cho Groq, Cloudflare, Tùy chỉnh và PC local để model nhỏ hiểu cách sửa. Không áp dụng cho DeepSeek/Gemini/OpenRouter. Không làm mất cache.',default:'true',mode:'toggle'},
        tts_friendly:{title:'Chế độ dễ nghe khi đọc bằng TTS (tắt mặc định)',subtitle:'Chỉ bật nếu nghe truyện bằng giọng đọc: viết lại một số ký hiệu (%, km, số La Mã) thành chữ. Làm sạch văn bản khi hiển thị để giọng đọc trơn hơn: gộp dấu …/!!!/???, bỏ dòng kẻ trang trí và emoji, đổi dấu câu/ngoặc Trung sang dấu Việt, đọc %, km, kg, số La Mã sau tầng/cấp/quyển. Không gọi model, không đổi cache; tắt là thấy lại bản gốc của model.',default:'false',mode:'toggle'},
        plain_output:{title:'Model trả văn bản thuần (không bọc JSON)',subtitle:'Bật: model trả thẳng toàn văn, dễ hơn cho model nhỏ và không còn lỗi “trả sai JSON”. Vẫn nhận kết quả JSON kiểu cũ. Bật mục này thì JSON mode không được gửi. Không làm mất cache.',default:'true',mode:'toggle'},
        chapter_context:{title:'Giữ mạch giữa các chương',subtitle:'Gửi kèm khoảng 600 ký tự cuối chương trước (đã biên tập) để giữ tên, xưng hô và giọng kể. Chỉ dùng khi tiêu đề có số chương (Chương 12…) và chương trước đã biên tập. Không làm mất cache.',default:'true',mode:'toggle'},
        normalize_names:{title:'Chuẩn hóa tên sau biên tập',subtitle:'Nếu tên nhân vật/địa điểm trong bộ nhớ còn sót dạng convert trong kết quả, tự thay bằng dạng đã lưu. Không gọi model thêm.',default:'true',mode:'toggle'},
        edit_titles:{title:'Biên tập cả tiêu đề chương',subtitle:'Tắt mặc định. Bật: gửi tiêu đề cùng chương để AI sửa cho tự nhiên; chỉ nhận tiêu đề mới khi còn đúng số chương, không thì giữ tiêu đề gốc. Chương đã lưu sẽ được biên tập lại khi đọc (tốn token); tắt chế độ gộp chương ngắn.',default:'false',mode:'toggle'},
        fix_pinyin:{title:'Sửa tên bị đổi sang pinyin',subtitle:'Bật mặc định. Nếu bản biên tập còn tên kiểu Shen, Zhang, Xiao mà bản convert không có, gọi thêm 1 lượt ngắn cùng nguồn để thay bằng tên Hán Việt trong bản convert. Chỉ tốn token khi gặp lỗi này.',default:'true',mode:'toggle'},
        toc_names:{title:'Chuẩn hóa tên trong mục lục',subtitle:'Thay tên nhân vật/địa điểm trong tiêu đề mục lục bằng dạng đã lưu trong bộ nhớ. Không gọi AI, không tốn token.',default:'true',mode:'toggle'},
        use_memory:{title:'Dùng bộ nhớ cục bộ',subtitle:'Áp dụng tên nhân vật, địa điểm, thuật ngữ đã lưu của từng truyện. Chỉ gửi các mục liên quan trong đoạn.',default:'true',mode:'toggle'},
        auto_memory:{title:'Tự ghi nhớ trong lúc biên tập',subtitle:'Lấy tối đa 8 tên/thuật ngữ từ chính lượt biên tập, không gọi thêm lượt riêng. Không tự sửa mục đã lưu.',default:'true',mode:'toggle'},
        shared_glossary:{title:'Tên / thuật ngữ dùng chung (mọi truyện)',subtitle:'Áp dụng cho tất cả truyện. Ví dụ: cách xưng hô, tên riêng, thuật ngữ muốn thống nhất. Bản riêng của từng truyện ưu tiên hơn khi khác nhau.',default:'',mode:'input',format:'text'},
        ce_shared_memory:{title:'Bộ nhớ dùng chung (xuất/nhập giữa truyện)',subtitle:'Nơi chứa tên/thuật ngữ khi dùng chức năng Xuất/Nhập bộ nhớ dùng chung. Key dạng loại|tên (character/place/term). Có thể sửa hoặc xóa tại đây.',mode:'database'},
        system_prompt:{title:'Prompt hệ thống biên tập',subtitle:'Biến: {source_language}, {target_language}, {style_prompt}, {source_prompt}, {custom_instruction}, {memory_prompt}. Gửi nguyên chương; AI tự nối/tách đoạn theo ngữ cảnh. Quy ước JSON được thêm tự động.',default:ceDefaultSystemPrompt(),mode:'input',format:'text'},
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
    config.ce_advanced = {title:'Hiện cài đặt nâng cao',subtitle:'Hiện prompt và bộ nhớ tên dùng chung; cài đặt đã lưu vẫn áp dụng khi ẩn.',default:'false',mode:'toggle'};
    if (ceConfig('ce_advanced','false') !== 'true') {
        var advanced = ['fix_pinyin','edit_titles','toc_names','tts_friendly','plain_output','chapter_context','normalize_names','temperature','few_shot','auto_memory','shared_glossary','ce_shared_memory','system_prompt','editing_prompts'];
        for (var i=0; i<advanced.length; i++) delete config[advanced[i]];
        if (id) {
            delete config.ce_characters; delete config.ce_places; delete config.ce_terms; delete config.ce_address; delete config.ce_people;
            delete config['memory_revision_' + id];
        }
    }
    return Response.success(config);
}
