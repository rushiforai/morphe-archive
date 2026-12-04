load('common.js');
function execute() {
    var book = ceBook();
    if (!book || !book.id) return Response.error('Mở cài đặt extension từ truyện cần nhập tên để dùng chức năng này.');
    var id = String(book.id), names = null;
    try { names = localBook.getNames(); } catch (e) { names = null; }
    var r = ceImportNameList(id, ceConfig('name_list_' + id, ''), names);
    if (!r.added && !r.updated && !r.app && !r.same)
        return Response.error(r.skipped ? 'Không nhập được dòng nào (' + r.skipped + ' dòng sai dạng). Mỗi dòng: tên convert=tên chuẩn, có thể thêm =place hoặc =term.'
            : 'Chưa có gì để nhập. Dán danh sách vào ô “Danh sách tên nhập nhanh” trong cài đặt truyện (mỗi dòng tên convert=tên chuẩn), hoặc thêm tên trong từ điển Names của vBook.');
    var parts = [];
    if (r.added) parts.push('thêm ' + r.added + ' tên');
    if (r.updated) parts.push('sửa ' + r.updated + ' tên đã có');
    if (r.app) parts.push('lấy ' + r.app + ' tên từ từ điển Names của vBook');
    if (r.same) parts.push(r.same + ' tên đã đúng sẵn');
    if (r.skipped) parts.push('bỏ qua ' + r.skipped + ' dòng sai dạng');
    return Response.success('Đã nhập: ' + parts.join(', ') + '. Áp dụng từ chương đọc tiếp theo; muốn sửa cả chương đã lưu thì tăng “Phiên bản bộ nhớ của truyện” rồi tải lại chương. Không gọi API.');
}
