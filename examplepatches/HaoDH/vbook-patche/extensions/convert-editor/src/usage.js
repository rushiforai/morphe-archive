load('common.js');
function execute() {
    try {
        var book=ceBook();
        return Response.success(ceUsageReport(book && book.id ? String(book.id) : ''));
    }catch(e){return Response.error('Không đọc được thống kê: '+String(e.message));}
}
