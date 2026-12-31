// Device regression on isolated packages only. The original app's preferences are untouched.
const P='app.morphe.extension.chmate.';
function main(action) {
    return new Promise((resolve,reject)=>Java.perform(()=>Java.scheduleOnMainThread(()=>{
        try { resolve(action()); } catch(e) { reject(Error(e.stack||e)); }
    })));
}
function app() {
    const value=Java.use('android.app.ActivityThread').currentApplication();
    if(!/^app\.haiagaru\.verify\.viewersettings(191|242)$/.test(String(value.getPackageName())))
        throw Error('Isolated viewer settings test package required');
    return value;
}
function activity() {
    app();
    const thread=Java.use('android.app.ActivityThread').currentActivityThread();
    const field=thread.getClass().getDeclaredField('mActivities');field.setAccessible(true);
    const records=Java.cast(field.get(thread),Java.use('java.util.Map')).values().iterator();
    while(records.hasNext()) {
        const record=records.next(), f=record.getClass().getDeclaredField('activity');f.setAccessible(true);
        const candidate=Java.cast(f.get(record),Java.use('android.app.Activity'));
        if(candidate!==null&&!candidate.isFinishing()&&!candidate.isDestroyed())return Java.retain(candidate);
    }
    throw Error('No test activity');
}
function views(root) {
    const Group=Java.use('android.view.ViewGroup'), result=[];
    function walk(v) {
        result.push(v);
        if(Group.class.isInstance(v)) {
            const group=Java.cast(v,Group);
            for(let i=0;i<group.getChildCount();i++)walk(group.getChildAt(i));
        }
    }
    walk(root);return result;
}
function label(view) {
    const Text=Java.use('android.widget.TextView');
    return Text.class.isInstance(view)?String(Java.cast(view,Text).getText()):'';
}
const defaults={viewerBackCorner:1,viewerMoreCorner:0,videoSwipeBrightness:false,videoSwipeVolume:false,
    videoAutoplay:false,gifDedicatedViewerEnabled:false,videoPlaybackDestination:0,videoPlaybackApp:'',
    mediaSwipeWholeThread:false,xMp4GifAutoplay:true,inlineGifWifiOnly:false,inlineGifAutoplay:false,
    inlineGifLimit:2,inlineGifMaxMb:8,gifAutoplay:false,videoHoldDoubleSpeed:true,videoTapControls:true,
    videoChmateGestures:true,mediaSwipeNavigation:true,videoLetterboxTouch:true,videoDoubleTapSeek:false,
    videoDoubleTapSeconds:10,videoYoutubeEnabled:true,mediaViewerDoubleBack:false};
let host;
rpc.exports.run=()=>main(()=>{
    host=activity();
    const Profiles=Java.use(P+'SettingsProfiles'), V=Java.use(P+'VideoViewerSettings'),
        H=Java.use(P+'Haiagaru'), Preset=Java.use(P+'MinimalSetup'), Destination=Java.use(P+'VideoPlaybackDestination');
    const prefs=Profiles.prefs(host), results=[];
    const check=(ok,label,detail='')=>results.push({ok:Boolean(ok),label,detail});
    function form(){return V.form(host);}
    function get(root,key){return views(root).find(v=>String(Profiles.changedSettingKey(v))===key);}
    function button(root){return views(root).find(v=>label(v)==='画像・GIF・動画ビューアの操作設定');}
    function verifyPreset(name){
        const root=form(),parent=H.settingsCategory(host,'MEDIA'), changed=Profiles.customizedKeys(host);
        const marks=Object.keys(defaults).filter(key=>changed.contains(key));
        check(marks.length===0,name+' viewer markers zero',marks.join(','));
        check(!Profiles.hasChangedSetting(button(parent),changed),name+' group marker clear');
        check(Destination.mode(host)===0,name+' standard video destination');
        return root;
    }
    check(Profiles.resetDefaults(host),'factory reset');
    let root=verifyPreset('factory');
    const parent=H.settingsCategory(host,'MEDIA');
    check(!get(parent,'videoPlaybackDestination')&&!get(parent,'videoPlaybackApp'),'duplicate playback controls removed');
    check(Object.keys(defaults).every(key=>Boolean(get(root,key))),'all 24 viewer controls registered');
    const Switch=Java.use('android.widget.Switch'), Spinner=Java.use('android.widget.Spinner'), Edit=Java.use('android.widget.EditText');
    const values={};
    for(const key of Object.keys(defaults)) {
        const v=get(root,key);
        if(Switch.class.isInstance(v)) values[key]=Java.cast(v,Switch).isChecked();
        else if(Spinner.class.isInstance(v)) {
            const pos=Java.cast(v,Spinner).getSelectedItemPosition();
            values[key]=key==='videoDoubleTapSeconds'?[5,10,15,30,60][pos]:pos;
        } else if(Edit.class.isInstance(v)) {
            values[key]=key==='inlineGifLimit'?V.inlineLimit(host):V.inlineMaxMb(host);
            const text=Java.cast(v,Edit).getText();
            check(Java.use('android.text.TextUtils').equals(text,Java.use('java.lang.String').$new(String(values[key]))),key+' displayed default');
        }
        else values[key]=String(prefs.getString(key,''));
    }
    check(Object.keys(defaults).every(key=>defaults[key]===values[key]),'factory defaults match connected device',JSON.stringify(values));
    check(!V.autoplay(host,'https://example.invalid/video.mp4')&&V.autoplay(host,'https://video.twimg.com/tweet_video/test.mp4'),'runtime video and X GIF autoplay distinct');
    const group=button(parent);
    function checkMark(key,test){const changed=Profiles.customizedKeys(host);check(changed.contains(key)===test,key+(test?' marked':' cleared'));check(Profiles.hasChangedSetting(group,changed)===test,'group '+(test?'marked':'cleared')+' by '+key);}
    const toggle=Java.cast(get(root,'videoAutoplay'),Switch);toggle.performClick();check(prefs.getBoolean('videoAutoplay',false),'toggle writes');checkMark('videoAutoplay',true);toggle.performClick();checkMark('videoAutoplay',false);
    const corner=Java.cast(get(root,'viewerBackCorner'),Spinner);
    function select(control,index){control.setSelection(index);control.getOnItemSelectedListener().onItemSelected(control,null,index,index);}
    select(corner,2);check(prefs.getInt('viewerBackCorner',1)===2,'corner writes');checkMark('viewerBackCorner',true);select(corner,1);checkMark('viewerBackCorner',false);
    const seconds=Java.cast(get(root,'videoDoubleTapSeconds'),Spinner);
    select(seconds,3);check(prefs.getInt('videoDoubleTapSeconds',10)===30,'seek seconds writes actual value');checkMark('videoDoubleTapSeconds',true);select(seconds,1);checkMark('videoDoubleTapSeconds',false);
    const number=Java.cast(get(root,'inlineGifLimit'),Edit);
    function enter(value){number.setText.overload('java.lang.CharSequence','android.widget.TextView$BufferType').call(number,Java.use('java.lang.String').$new(value),Java.use('android.widget.TextView$BufferType').EDITABLE.value);}
    enter('4');check(prefs.getInt('inlineGifLimit',2)===4,'numeric writes');checkMark('inlineGifLimit',true);
    enter('9');check(prefs.getInt('inlineGifLimit',2)===4,'invalid number rejected');
    enter('2');checkMark('inlineGifLimit',false);
    const playback=Java.cast(get(root,'videoPlaybackDestination'),Spinner);select(playback,1);check(Destination.mode(host)===1,'playback destination changes');checkMark('videoPlaybackDestination',true);select(playback,0);checkMark('videoPlaybackDestination',false);
    const gif=Java.cast(get(root,'gifDedicatedViewerEnabled'),Switch);gif.performClick();check(!V.nativeGif(host),'dedicated GIF writes');checkMark('gifDedicatedViewerEnabled',true);gif.performClick();checkMark('gifDedicatedViewerEnabled',false);
    Preset.applyPreset(host,false);verifyPreset('recommended');
    Preset.applyPreset(host,true);verifyPreset('adsOnly');
    check(Profiles.resetDefaults(host),'factory restored');verifyPreset('factory again');
    return {version:String(app().getPackageName()).slice(-3),results};
});
rpc.exports.show=()=>main(()=>{
    const H=Java.use(P+'Haiagaru'), V=Java.use(P+'VideoViewerSettings');
    host=activity();V.show(host);return true;
});
