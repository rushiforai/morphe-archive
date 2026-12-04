load('common.js');
function execute() {
    var book = ceBook();
    if (!book || !book.id) return Response.success({});
    return Response.success({
        clear_cache:{name:'Dọn cache truyện này',description:'Xóa các bản biên tập AI đã lưu của truyện đang mở để giải phóng dung lượng hoặc biên tập lại từ đầu. Giữ chương gốc, bộ nhớ tên và cấu hình. Đọc lại sẽ gọi AI (có thể tốn token).',script:'clear-cache.js'},
        test_connection:{name:'Kiểm tra kết nối AI',description:'Gửi 1 lượt rất ngắn tới nguồn/model đang chọn để thử khóa, endpoint và model trước khi biên tập. Tốn vài token; được tính vào thống kê.',script:'test-connection.js'},
        check_language:{name:'Kiểm tra điều kiện ngôn ngữ',description:'Không gọi API, không mất token. Kiểm tra ngôn ngữ sách và ngôn ngữ đích để biết vì sao chương chưa hiển thị bản biên tập.',script:'check-language.js'},
        export_memory:{name:'Xuất bộ nhớ dùng chung',description:'Chép tên nhân vật, địa điểm, thuật ngữ đã học của truyện này vào bộ nhớ dùng chung, để nhập sang truyện khác (vd truyện cùng bộ/cùng tác giả). Không gọi API.',script:'export-memory.js'},
        import_memory:{name:'Nhập bộ nhớ dùng chung',description:'Thêm các mục trong bộ nhớ dùng chung vào truyện đang mở, không ghi đè mục đã có. Không gọi API.',script:'import-memory.js'},
        import_names:{name:'Nhập danh sách tên',description:'Nhập các dòng tên convert=tên chuẩn đã dán trong cài đặt truyện (ghi đè tên đã học), và lấy thêm tên trong từ điển Names của vBook cho truyện này (không ghi đè). Không gọi API.',script:'import-names.js'}
    });
}
