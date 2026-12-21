load('common.js');
function execute(text, from, to, source, model, style) {
    var command=source==='haodhAiInfo'||source==='haodhUsage'||source==='haodhReedit';
    if(command && !ceNativeMenuSupported())return Response.error('Thao tác cần APK AI Controls7.');
    try {
        if(source==='haodhAiInfo')return Response.success('HaoDH-AI7:1');
        if(source==='haodhUsage')return Response.success(ceNativeUsage());
        if(source==='haodhReedit')return Response.success(ceEdit(text,ceChineseSource(ceSettings(model,style),text,from),true));
        if (source === 'tableOfContent' && text) { try { return Response.success(ceTocNames(text, ceSettings(model, style))); } catch (e0) { return Response.success(text); } }
        if (!text || source && source !== 'chapterContent') return Response.success(text || '');
        return Response.success(ceEdit(text,ceChineseSource(ceSettings(model,style),text,from)));
    } catch(e) { ceRecordError(e);return Response.error(String(e.message || 'Không biên tập được chương.')); }
}
