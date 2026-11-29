load('common.js');
function execute() {
    try {
        var book=ceBook(),lines=['Thống kê cục bộ; chỉ token/chi phí API báo. Thiếu usage không tính là 0. Chi phí chỉ có khi API báo usage.cost; đơn vị theo API. Không phải hóa đơn.'],groups=[{name:'Tất cả truyện',id:null}];
        if(book && book.id)groups.push({name:'Truyện này',id:String(book.id)});
        for(var i=0;i<groups.length;i++) { lines.push(groups[i].name+':');var totals=ceUsageTotals(groups[i].id,false),any=false;
            for(var key in totals){any=true;var t=totals[key];lines.push(key+': '+t.requests+' lượt; '+t.tokens+' token đã báo (vào '+t.input+', ra '+t.output+'); '+t.missing+' lượt thiếu token; chi phí '+t.cost+' đã báo; '+t.costMissing+' lượt chưa rõ chi phí.');}
            if(!any)lines.push('Chưa ghi nhận lượt gọi.');
        }
        lines.push('Giới hạn hôm nay: '+ceConfig('daily_request_limit','0')+' lượt / '+ceConfig('daily_token_limit','0')+' token (0 = không giới hạn). Kiểm tra trước từng lượt; có thể vượt do một lượt hoặc gọi đồng thời. Không gồm máy khác/lịch sử trước bản này.');
        return Response.success(lines.join('\n'));
    }catch(e){return Response.error('Không đọc được thống kê: '+String(e.message));}
}
