load('common.js');
// Drop this book's saved AI edits so the next read edits again (e.g. after changing prompt or names).
// Never touches original chapters, the names memory, settings or API keys.
function execute() {
    var book = ceBook();
    if (!book || !book.id) return Response.error('Mở hành động từ truyện cần dọn cache.');
    try {
        var r = ceClearCache(String(book.id));
        if (!r.removed) return Response.success('Truyện này chưa có bản biên tập nào được lưu.');
        return Response.success('Đã xóa ' + r.removed + ' bản biên tập đã lưu của truyện này. Chương gốc, bộ nhớ tên và cấu hình được giữ. Lần đọc tới sẽ gọi AI lại (có thể tốn token).');
    } catch (e) { return Response.error('Không dọn được cache: ' + String(e.message || e)); }
}
