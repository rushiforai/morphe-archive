load('common.js');
// One tiny request to the selected source: checks key, endpoint and model before editing real chapters.
// It goes through the normal paid-source lock, daily limits and usage ledger, so it is counted like any call.
function execute() {
    var started = new Date().getTime(), ctx;
    try {
        var options = ceSettings();
        ctx = options.providerCtx;
        var reply = ceProviderRequest('Đây là lượt kiểm tra kết nối. Trả JSON duy nhất {"text":"ok"}.', 'Kiểm tra.', ctx, options.bookId);
        return Response.success('Kết nối được ' + ctx.label + ' [' + (ctx.remote || '—') + '] sau ' + (new Date().getTime() - started) +
            ' ms. Phản hồi: ' + String(reply.text).replace(/\s+/g, ' ').substring(0, 60) + '. Lượt thử được tính vào thống kê và hạn mức.');
    } catch (e) {
        return Response.error('Chưa dùng được ' + (ctx ? ctx.label + ' [' + (ctx.remote || '—') + ']' : 'nguồn đang chọn') + ': ' + String(e.message || e));
    }
}
