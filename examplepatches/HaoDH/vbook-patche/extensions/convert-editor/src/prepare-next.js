load('common.js');
function execute() {
    var progress={done:0},missing=[];
    try {
        var chapters=ceChapters(),range=ceNextRange(chapters);
        if(range.from===range.to)return Response.success('Đã ở cuối truyện; không có chương kế tiếp.');
        var options=ceSettings();
        if(options.providerCtx.provider==='deepseek' && ceDeepSeekPeak(new Date())) {
            if(ceConfig('offpeak_batch','false')==='true')return Response.error('Đang giờ cao điểm DeepSeek ('+cePeakLabel()+'), giá gấp đôi. Đã tắt chuẩn bị hàng loạt trong giờ này theo cấu hình; thử lại ngoài giờ cao điểm.');
            console.log('Lưu ý: đang giờ cao điểm DeepSeek ('+cePeakLabel()+'), giá gấp đôi giờ thấp điểm.');
        }
        console.log('Chuẩn bị mục '+(range.from+1)+'–'+range.to+' sau vị trí đang đọc. Chỉ dùng nội dung đã tải; không tự chạy nền.');
        var raws=[];
        for(var i=range.from;i<range.to;i++) {
            var chapter=chapters[i],content=localBook.getChapterContent(Number(chapter.position));
            var raw=content && content.content && content.content.raw;
            if(raw===undefined || raw===null)raw=content && content.content && content.content[''];
            if(!raw || !cePlainText(raw)){missing.push(i+1);console.log('Bỏ qua mục '+(i+1)+': chưa tải nội dung gốc.');continue;}
            console.log('Chuẩn bị mục '+(i+1)+': '+ceTitle(chapter));
            raws.push(String(raw));
        }
        ceEditMany(raws,options,progress);
        var result='Đã chuẩn bị/lấy từ cache '+progress.done+' chương kế tiếp. Mở bằng cùng model và văn phong để dùng kết quả.';
        return missing.length?Response.error(result+' Chưa tải mục: '+missing.join(', ')+'.'):Response.success(result);
    }catch(e){return Response.error('Dừng sau '+progress.done+' chương: '+String(e.message || e)+'. Kết quả đã lưu vẫn được giữ.');}
}
