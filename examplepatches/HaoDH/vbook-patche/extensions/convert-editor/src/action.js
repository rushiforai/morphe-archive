load('common.js');
function execute() {
    var book = ceBook();
    if (!book || !book.id) return Response.success({});
    var description;
    try {
        var chapters = ceChapters(), range = ceRange(chapters);
        description = 'Mục ' + range.from + ': ' + ceTitle(chapters[range.from - 1]) + '\nĐến mục ' + range.to + ': ' + ceTitle(chapters[range.to - 1]) +
            '\nTổng ' + (range.to - range.from + 1) + ' chương. Gửi nguyên từng chương; AI tự sửa ngắt dòng. Lượt chưa lưu dùng nguồn đã chọn và chính sách chi phí trong cấu hình. Có thể dừng và chạy lại; bản gốc giữ nguyên.';
    } catch (e) { description = String(e.message); }
    var reedit;
    var next;
    try { var toc=ceChapters(),nr=ceNextRange(toc);next='Chuẩn bị '+(nr.to-nr.from)+' chương sau vị trí đang đọc, mục '+(nr.from+1)+'–'+nr.to+'. Chỉ dùng chương đã tải; chạy lần lượt khi bấm Bắt đầu, không tự chạy nền. Dùng cache và hạn mức AI hiện tại.';if(nr.from===nr.to)next='Đã ở cuối truyện; không có chương kế tiếp.'; }catch(e){next=String(e.message);}
    try { var target=ceReeditTarget(ceChapters()); reedit='Mục '+target.number+': '+ceTitle(target.item)+'. Gọi AI lại đúng mục này; giữ cache cũ đến khi thành công. Giữ bản gốc và bộ nhớ tên.'; }catch(e){reedit=String(e.message);}
    return Response.success({
        prepare_next:{name:'Chuẩn bị N chương kế tiếp',description:next,script:'prepare-next.js'},
        usage:{name:'Thống kê token / chi phí AI',description:'Theo ngày, nguồn và truyện; đánh dấu thiếu usage. Không gọi AI.',script:'usage.js'},
        reedit:{name:'Biên tập lại một chương',description:reedit,script:'reedit.js'},
        check_language:{name:'Kiểm tra điều kiện ngôn ngữ',description:'Không gọi API, không mất token. Kiểm tra ngôn ngữ sách và ngôn ngữ đích để biết vì sao chương chưa hiển thị bản biên tập.',script:'check-language.js'},
        edit_range:{name:'Biên tập khoảng chương A–B',description:description,script:'batch.js'},
        export_memory:{name:'Xuất bộ nhớ dùng chung',description:'Chép tên nhân vật, địa điểm, thuật ngữ đã học của truyện này vào bộ nhớ dùng chung, để nhập sang truyện khác (vd truyện cùng bộ/cùng tác giả). Không gọi API.',script:'export-memory.js'},
        import_memory:{name:'Nhập bộ nhớ dùng chung',description:'Thêm các mục trong bộ nhớ dùng chung vào truyện đang mở, không ghi đè mục đã có. Không gọi API.',script:'import-memory.js'}
    });
}
