load('common.js');
function execute() {
    var book = ceBook();
    if (!book || !book.id) return Response.success({});
    var reedit;
    var next;
    try { var toc=ceChapters(),nr=ceNextRange(toc);next='Chuẩn bị '+(nr.to-nr.from)+' chương sau vị trí đang đọc, mục '+(nr.from+1)+'–'+nr.to+'. Chỉ dùng chương đã tải; chạy lần lượt khi bấm Bắt đầu, không tự chạy nền. Dùng cache và hạn mức AI hiện tại.';if(nr.from===nr.to)next='Đã ở cuối truyện; không có chương kế tiếp.'; }catch(e){next=String(e.message);}
    try { var target=ceReeditTarget(ceChapters()); reedit='Mục '+target.number+': '+ceTitle(target.item)+'. Gọi AI lại đúng mục này; giữ cache cũ đến khi thành công. Giữ bản gốc và bộ nhớ tên.'; }catch(e){reedit=String(e.message);}
    var actions = {
        prepare_next:{name:'Chuẩn bị N chương kế tiếp',description:next,script:'prepare-next.js'},
        clear_cache:{name:'Dọn cache truyện này',description:'Xóa các bản biên tập AI đã lưu của truyện đang mở để giải phóng dung lượng hoặc biên tập lại từ đầu. Giữ chương gốc, bộ nhớ tên và cấu hình. Đọc lại sẽ gọi AI (có thể tốn token).',script:'clear-cache.js'},
        test_connection:{name:'Kiểm tra kết nối AI',description:'Gửi 1 lượt rất ngắn tới nguồn/model đang chọn để thử khóa, endpoint và model trước khi biên tập. Tốn vài token; được tính vào thống kê.',script:'test-connection.js'},
        usage:{name:'Thống kê token / chi phí AI',description:'Theo ngày, nguồn và truyện; đánh dấu thiếu usage. Không gọi AI.',script:'usage.js'},
        reedit:{name:'Biên tập lại một chương',description:reedit,script:'reedit.js'},
        check_language:{name:'Kiểm tra điều kiện ngôn ngữ',description:'Không gọi API, không mất token. Kiểm tra ngôn ngữ sách và ngôn ngữ đích để biết vì sao chương chưa hiển thị bản biên tập.',script:'check-language.js'},
        export_memory:{name:'Xuất bộ nhớ dùng chung',description:'Chép tên nhân vật, địa điểm, thuật ngữ đã học của truyện này vào bộ nhớ dùng chung, để nhập sang truyện khác (vd truyện cùng bộ/cùng tác giả). Không gọi API.',script:'export-memory.js'},
        import_memory:{name:'Nhập bộ nhớ dùng chung',description:'Thêm các mục trong bộ nhớ dùng chung vào truyện đang mở, không ghi đè mục đã có. Không gọi API.',script:'import-memory.js'},
        import_names:{name:'Nhập danh sách tên',description:'Nhập các dòng tên convert=tên chuẩn đã dán trong cài đặt truyện (ghi đè tên đã học), và lấy thêm tên trong từ điển Names của vBook cho truyện này (không ghi đè). Không gọi API.',script:'import-names.js'}
    };
    if (ceNativeQueueControls()) delete actions.prepare_next;
    if (ceNativeMenuSupported()) delete actions.reedit;
    return Response.success(actions);
}
