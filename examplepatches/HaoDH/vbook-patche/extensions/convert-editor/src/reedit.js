load('common.js');
function execute() {
    try {
        var book=ceBook(); if(!book || !book.id)return Response.error('Mở hành động từ truyện cần biên tập lại.');
        var target=ceReeditTarget(ceChapters()), content=localBook.getChapterContent(Number(target.item.position));
        var raw=content && content.content && (content.content.raw || content.content['']);
        if(!raw || !cePlainText(raw))return Response.error('Mục '+target.number+' chưa có nội dung gốc trên máy.');
        ceEdit(String(raw),ceSettings(),true);
        return Response.success('Đã biên tập lại mục '+target.number+': '+ceTitle(target.item)+'. Tải lại chương trong trình đọc để xem kết quả.');
    }catch(e){return Response.error(String(e.message)+' Bản đã lưu trước đó được giữ nếu lượt mới chưa thành công.');}
}
