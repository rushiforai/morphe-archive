// Run on isolated patched 191 or 242 packages. Uses public fixture posts only.
rpc.exports.run = () => new Promise((resolve, reject) => Java.perform(() => {
    try {
    const app = Java.use('android.app.ActivityThread').currentApplication();
    const pkg = String(app.getPackageName());
    if (!/^app\.haiagaru\.verify\.adflash(191|242)$/.test(pkg)) throw Error('isolated test app required');
    const version = pkg.slice(-3), prefix = 'app.morphe.extension.chmate.';
    const parser = Java.use(prefix + 'XMediaAttachments');
    const metadata = Java.use(prefix + 'XPostMetadata');
    const preferences = app.getSharedPreferences('io.github.areteruhiro.chmate.haiagaru.ui-config', 0);
    const key = 'xMediaFallbackEnabled';
    const saved = preferences.getAll();
    const results = [];
    const check = (condition, label, detail = '') => results.push({label, ok: Boolean(condition), detail});
    const urls = (value, id) => value == null ? [] : Array.from(parser.fromJson(value, id), String);
    const photoId = '863141727439278080', gifId = '1989826585013424339';
    const expectedPhoto = 'https://pbs.twimg.com/media/C_p-0mTVwAAiVRw.jpg?name=orig';
    const expectedGif = 'https://video.twimg.com/tweet_video/G51IpxIXsAAZGU0.mp4';
    const poster = 'https://pbs.twimg.com/tweet_video_thumb/G51IpxIXsAAZGU0.jpg';
    const fx = (id, media, author = {}) => JSON.stringify({code:200,tweet:{id,media,author}});
    try {
        const fixture = fx(photoId, {all:[{type:'photo',url:expectedPhoto},{type:'photo',url:'https://evil.example/a.jpg'},
            {type:'gif',url:expectedGif,thumbnail_url:poster,variants:[{content_type:'video/mp4',url:'https://i.imgur.com/a.mp4',bitrate:2000}]}]});
        const normalized = parser.fromFxJson(fixture, photoId);
        check(JSON.stringify(urls(normalized, photoId)) === JSON.stringify([expectedPhoto,poster,expectedGif]), 'photo/GIF order and CDN allowlist');
        check(parser.fromFxJson(fixture, gifId) === null, 'mismatched post rejected');
        check(parser.fromFxJson(fx(photoId, {photos:[{type:'photo',url:expectedPhoto}]},{protected:true}), photoId) === null, 'protected post rejected');
        check(urls(parser.fromFxJson(fx(photoId,{photos:[{type:'photo',url:expectedPhoto}]}),photoId),photoId).length === 1, 'photo array fallback');
        check(urls(parser.fromFxJson(fx(photoId,{}),photoId),photoId).length === 0, 'empty post valid');
        preferences.edit().putBoolean(key,false).commit();
        metadata.clear();
        check(!metadata.fallbackEnabled(), 'fallback disabled');
        const official = metadata.fetch(photoId);
        const officialUrls = urls(official,photoId);
        check(official === null || officialUrls.length > 0, 'official path valid or unavailable', JSON.stringify(officialUrls));
        preferences.edit().putBoolean(key,true).putInt('urlImageFetchPolicy',0).putInt('urlVideoFetchMode',1).commit();
        check(metadata.fallbackEnabled(), 'fallback enabled');
        const photo = urls(metadata.fetch(photoId),photoId);
        check(photo.length === 3 && photo.includes(expectedPhoto), 'live X three-photo metadata', JSON.stringify(photo));
        const gif = urls(metadata.fetch(gifId),gifId);
        check(gif.includes(expectedGif) && gif.includes(poster), 'live X GIF and poster', JSON.stringify(gif));
        const videoId = '2107828483158392869';
        const video = urls(metadata.fetch(videoId),videoId);
        check(video.some(url=>url.includes('/720x1280/')) && video.some(url=>url.includes('/amplify_video_thumb/')),
            'live X video highest bitrate and thumbnail', JSON.stringify(video));
        const modelType = Java.use(version==='191'?'o.processAdDisplayErrorPostbackForUserError':'o.KeJ11');
        const body = 'https://x.com/unkochan1234567/status/' + photoId;
        const model = version==='191' ? modelType.$new.overload('int','java.lang.String','java.lang.String','java.lang.String','java.lang.String').call(modelType,1,'','','',body)
            : modelType.$new.overload('java.lang.String','java.lang.String','java.lang.String','java.lang.String').call(modelType,'','','',body);
        const methods = model.getClass().getDeclaredMethods();
        const returnType = version==='191'?'[Ljava.lang.String;':'[Ljava.lang.CharSequence;';
        const getter = Array.from(methods).find(m=>String(m.getReturnType().getName())===returnType&&m.getParameterCount()===0&&!Java.use('java.lang.reflect.Modifier').isStatic(m.getModifiers()));
        if(!getter)throw Error('native attachment getter missing');
        getter.setAccessible(true);
        let attachments=[];
        for(let i=0;i<30;i++) {
            const value=getter.invoke(model,Java.array('java.lang.Object',[]));
            if(value!==null) {
                const array = Java.use('java.lang.reflect.Array');
                attachments = Array.from({length:array.getLength(value)},(_,index)=>String(array.get(value,index)));
            }
            if(attachments.some(url=>url.includes('C_p-0mTVwAAiVRw')))break;
            Java.use('java.lang.Thread').sleep(500);
        }
        check(attachments.filter(url=>url.includes('pbs.twimg.com/media/')).length===3, 'native response thumbnail projection',JSON.stringify(attachments));
    } finally {
        const e=preferences.edit();
        for(const pref of [key,'urlImageFetchPolicy','urlVideoFetchMode']) {
            if(!saved.containsKey(pref))e.remove(pref);
            else if(pref===key)e.putBoolean(pref,Java.cast(saved.get(pref),Java.use('java.lang.Boolean')).booleanValue());
            else e.putInt(pref,Java.cast(saved.get(pref),Java.use('java.lang.Integer')).intValue());
        }
        e.commit();metadata.clear();
    }
    resolve({version,results});
    } catch(error) { reject(Error(error.stack || error)); }
}));
