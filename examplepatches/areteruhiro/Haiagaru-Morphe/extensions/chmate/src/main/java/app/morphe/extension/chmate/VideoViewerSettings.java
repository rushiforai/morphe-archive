package app.morphe.extension.chmate;

import android.app.Activity;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.*;

public final class VideoViewerSettings {
    static final String HOLD_SPEED="videoHoldDoubleSpeed",TAP_CONTROLS="videoTapControls",CHMATE_GESTURES="videoChmateGestures",
            X_GIF_AUTOPLAY="xMp4GifAutoplay",INLINE_GIF="inlineGifAutoplay",
            INLINE_WIFI="inlineGifWifiOnly",INLINE_LIMIT="inlineGifLimit",INLINE_MB="inlineGifMaxMb",
            MEDIA_SWIPE="mediaSwipeNavigation",GIF_AUTOPLAY="gifAutoplay",GIF_NATIVE="gifUseNativeViewer",GIF_DEDICATED="gifDedicatedViewerEnabled",
            VIDEO_NATIVE="videoUseNativeViewer",THREAD_MEDIA="mediaSwipeWholeThread",LETTERBOX_TOUCH="videoLetterboxTouch";
    static final boolean VIDEO_AUTOPLAY_DEFAULT=false, GIF_AUTOPLAY_DEFAULT=false;
    static final String THREAD_VIDEO_POLICY="mediaSwipeThreadVideoPolicy";
    static final String THREAD_SPLIT_AXES="mediaSwipeThreadSplitAxes";
    static final int THREAD_VIDEO_DEFAULT=0, THREAD_VIDEO_SKIP=1, THREAD_VIDEO_INTERNAL=2;
    static int threadVideoPolicy(Context context){
        if(!VideoPlaybackDestination.supported(context)||!VideoPlaybackDestination.external(context)
                ||!prefs(context).getBoolean(THREAD_MEDIA,false))return THREAD_VIDEO_DEFAULT;
        int value=prefs(context).getInt(THREAD_VIDEO_POLICY,THREAD_VIDEO_DEFAULT);
        return value==THREAD_VIDEO_SKIP||value==THREAD_VIDEO_INTERNAL?value:THREAD_VIDEO_DEFAULT;
    }
    private VideoViewerSettings() { }
    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("io.github.areteruhiro.chmate.haiagaru.ui-config", 0);
    }
    static int skipSeconds(Context context) {
        int value = prefs(context).getInt("videoDoubleTapSeconds", 10);
        return value == 5 || value == 15 || value == 30 || value == 60 ? value : 10;
    }
    static boolean youtubeEnabled(Context context) {
        return prefs(context).getBoolean("videoYoutubeEnabled", true);
    }
    static boolean inlineNetworkAllowed(Context context){
        if(!prefs(context).getBoolean(INLINE_WIFI,false))return true;
        return MobileMediaPolicy.wifiTransportAvailable();
    }
    static int inlineLimit(Context context){return Math.max(1,Math.min(8,prefs(context).getInt(INLINE_LIMIT,2)));}
    static int inlineMaxMb(Context context){return Math.max(1,Math.min(64,prefs(context).getInt(INLINE_MB,8)));}
    static boolean xGif(String url) {
        try {
            java.net.URI uri=java.net.URI.create(url);
            return "video.twimg.com".equalsIgnoreCase(uri.getHost()) && uri.getUserInfo()==null
                    && uri.getPath()!=null && uri.getPath().startsWith("/tweet_video/")
                    && uri.getPath().toLowerCase(java.util.Locale.ROOT).endsWith(".mp4");
        } catch (RuntimeException invalid) { return false; }
    }
    static boolean autoplay(Context context,String url) {
        return xGif(url) ? prefs(context).getBoolean(X_GIF_AUTOPLAY,true)
                : prefs(context).getBoolean("videoAutoplay",VIDEO_AUTOPLAY_DEFAULT);
    }
    static boolean nativeGif(Context context){
        SharedPreferences settings=prefs(context);
        if(settings.contains(GIF_DEDICATED))return !settings.getBoolean(GIF_DEDICATED,false);
        if(settings.contains(GIF_NATIVE))return settings.getBoolean(GIF_NATIVE,false);
        return true;
    }
    static boolean nativeVideo(Context context){
        if (VideoPlaybackDestination.supported(context)) return VideoPlaybackDestination.mode(context) == VideoPlaybackDestination.STANDARD;
        SharedPreferences settings=prefs(context);
        return !settings.getBoolean("videoViewerEnabled",true)||settings.getBoolean(VIDEO_NATIVE,false);
    }
    static void addSettingsButton(LinearLayout layout, Activity activity) {
        Button button = new Button(activity);
        button.setText("画像・GIF・動画ビューアの操作設定");
        button.setTag(SettingsProfiles.CHANGE_MARKER_KEYS_TAG, new String[]{
                ViewerCornerControls.BACK,ViewerCornerControls.MORE,"videoSwipeBrightness","videoSwipeVolume",
                "videoAutoplay",GIF_DEDICATED,VideoPlaybackDestination.MODE,VideoPlaybackDestination.APP,
                THREAD_MEDIA,THREAD_VIDEO_POLICY,THREAD_SPLIT_AXES,X_GIF_AUTOPLAY,INLINE_WIFI,INLINE_GIF,INLINE_LIMIT,INLINE_MB,GIF_AUTOPLAY,
                HOLD_SPEED,TAP_CONTROLS,CHMATE_GESTURES,MEDIA_SWIPE,LETTERBOX_TOUCH,"videoDoubleTapSeek",
                "videoDoubleTapSeconds","videoYoutubeEnabled",MediaViewerBackGesture.DOUBLE_BACK});
        SettingsProfiles.observeRowSetting(GIF_DEDICATED,!nativeGif(activity),false);
        if (VideoPlaybackDestination.supported(activity))
            SettingsProfiles.observeRowSetting(VideoPlaybackDestination.MODE,VideoPlaybackDestination.mode(activity),VideoPlaybackDestination.STANDARD);
        button.setEnabled(VideoViewerActivity.installed(activity));
        button.setOnClickListener(v -> show(activity));
        SettingsSection.searchForm(button, () -> form(activity), label -> show(activity,label));
        layout.addView(button);
    }
    private static LinearLayout form(Activity activity) {
        SharedPreferences prefs = prefs(activity);
        LinearLayout body = new LinearLayout(activity); body.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * activity.getResources().getDisplayMetrics().density);
        body.setPadding(pad, pad, pad, pad);
        cornerSetting(body, activity, "戻るボタンの位置", ViewerCornerControls.BACK, 1);
        cornerSetting(body, activity, "︙メニューの位置", ViewerCornerControls.MORE, 0);
        Switch brightness = toggle(body, activity, "左半分の上下スワイプで明るさ調整", prefs.getBoolean("videoSwipeBrightness", false));
        Switch volume = toggle(body, activity, "右半分の上下スワイプで音量調整", prefs.getBoolean("videoSwipeVolume", false));
        Switch autoplay = toggle(body, activity, "動画を開いたら自動再生する", prefs.getBoolean("videoAutoplay", VIDEO_AUTOPLAY_DEFAULT));
        LiveSettings.Toggle nativeGif=new LiveSettings.Toggle(activity);
        nativeGif.setText("GIF専用ビューアを使う");nativeGif.setChecked(!nativeGif(activity));
        body.addView(nativeGif);
        Switch nativeVideo=VideoPlaybackDestination.supported(activity) ? null : toggle(body,activity,"動画をHaiagaru専用ビューアで開かない",prefs.getBoolean(VIDEO_NATIVE,false));
        if (nativeVideo == null) VideoPlaybackDestination.addSettings(body, activity);
        Switch threadMedia=toggle(body,activity,"サムネイルから全レスの画像・GIF・動画へ移動",prefs.getBoolean(THREAD_MEDIA,false));
        Switch splitAxes=OptionalRuntimeAssets.supported(activity)
                ?toggle(body,activity,"横スワイプは同じレス、縦スワイプは全レスへ移動",prefs.getBoolean(THREAD_SPLIT_AXES,false)):null;
        Spinner threadVideo=null;
        if(VideoPlaybackDestination.supported(activity)){
            int policy=prefs.getInt(THREAD_VIDEO_POLICY,THREAD_VIDEO_DEFAULT);
            threadVideo=Haiagaru.addSpinner(body,activity,"全レス移動中の動画（外部アプリ設定時）",
                    new String[]{"設定した外部アプリで開く","動画をスキップする","全レス移動中だけ内部プレイヤーで開く"},
                    policy>=0&&policy<=2?policy:0);
            TextView explanation=new TextView(activity);
            explanation.setText("全レスのメディアを連続移動するときに適用します。動画をスキップすると前後の画像・GIFへ移動します。内部プレイヤーはHaiagaru専用ビューアを使います。通常の動画再生先は変更しません。");
            body.addView(explanation);
        }
        Switch xGifAutoplay=toggle(body,activity,"X MP4 GIFを自動再生する（開いた後）",prefs.getBoolean(X_GIF_AUTOPLAY,true));
        Switch inlineWifi=toggle(body,activity,"スレ内GIFの自動再生はWi-Fi接続時のみ",prefs.getBoolean(INLINE_WIFI,false));
        Switch inlineGif=toggle(body,activity,"GIFを開かずにスレ内で自動再生する（X MP4 GIFも対象）",prefs.getBoolean(INLINE_GIF,false));
        TextView inlineHelp=new TextView(activity);inlineHelp.setText("スレ内再生は画面に見えているレスが対象です。同時再生数と通常GIFの取得サイズ上限は下の項目で変更できます。通常のGIFリンクとX投稿のGIFが対象です。通信量・電池消費が増えます。画面外や他のアプリへ移動すると停止します。");body.addView(inlineHelp);
        numberSetting(body,activity,"スレ内GIFの同時再生数（1〜8件）",INLINE_LIMIT,inlineLimit(activity),1,8);
        numberSetting(body,activity,"スレ内の通常GIFのファイルサイズ上限（1〜64MiB）",INLINE_MB,inlineMaxMb(activity),1,64);
        Switch gifAutoplay=toggle(body,activity,"GIFを開いたら自動再生する",prefs.getBoolean(GIF_AUTOPLAY,GIF_AUTOPLAY_DEFAULT));
        Switch holdSpeed=toggle(body,activity,"動画の長押し中は2倍速で再生する",prefs.getBoolean(HOLD_SPEED,true));
        Switch tapControls=toggle(body,activity,"動画のタップで再生バーを表示・非表示",prefs.getBoolean(TAP_CONTROLS,true));
        Switch nativeGestures=toggle(body,activity,"動画ビューアでChMateのジェスチャーを使う",prefs.getBoolean(CHMATE_GESTURES,true));
        Switch mediaSwipe=toggle(body,activity,"左右スワイプで同じレスの画像・GIF・動画へ移動",prefs.getBoolean(MEDIA_SWIPE,true));
        Switch letterbox=toggle(body,activity,"動画の上下・左右の余白でもタッチ操作する",prefs.getBoolean(LETTERBOX_TOUCH,true));
        Switch doubleTap = toggle(body, activity, "左ダブルタップで巻き戻し／右ダブルタップで早送り", prefs.getBoolean("videoDoubleTapSeek", false));
        TextView label = new TextView(activity); label.setText("戻る／進む・ダブルタップで移動する秒数"); body.addView(label);
        Spinner seconds = new LiveSettings.Choice(activity);
        String[] labels = {"5秒", "10秒", "15秒", "30秒", "60秒"};
        int[] values = {5, 10, 15, 30, 60};
        seconds.setAdapter(new ArrayAdapter<>(activity, android.R.layout.simple_spinner_dropdown_item, labels));
        for (int i = 0; i < values.length; i++) if (values[i] == skipSeconds(activity)) seconds.setSelection(i);
        body.addView(seconds);
        Switch youtube = toggle(body, activity, "YouTubeをアプリ内の公式プレーヤーで開く", youtubeEnabled(activity));
        TextView note = new TextView(activity);
        note.setText("画像・GIF・動画ビューアの機能はHaiagaru本体に含まれます。動画の再生先を変更しても画像の切り替えやレスへの移動は使えます。GIF専用ビューアを使う設定は初期OFFです。YouTubeのアプリ内再生は専用ビューアを選んだ場合に利用できます。全レスへの移動は読み込み済みレスのメディアが対象で、同じレス内への移動より優先します。ChMateの「画像→タップ時の動作」で連続表示ビューアを選ぶと、全レスのメディアを連続表示します。「常に1枚目から表示」も反映します。変更は次に開くメディアから反映します。長押し2倍速や再生バーなどは専用ビューアに適用します。上下操作をオンにした側ではChMateの縦ジェスチャーより優先します。"
                + "明るさはこの画面内だけ、音量は端末のメディア音量を変更します。"
                + "YouTubeは公式Webプレーヤーの操作を使います。広告・地域制限・埋め込み制限などは回避しません。");
        body.addView(note);
        LiveSettings live=new LiveSettings(prefs,()->body.invalidate());
        live.toggle(brightness,"videoSwipeBrightness");live.toggle(volume,"videoSwipeVolume");
        live.toggle(autoplay,"videoAutoplay");live.toggle(nativeGif,GIF_DEDICATED);
        LiveSettings.Toggle doubleBack=new LiveSettings.Toggle(activity);
        doubleBack.setText("専用ビューアーを戻るジェスチャー2回で閉じる");
        doubleBack.setChecked(prefs(activity).getBoolean(MediaViewerBackGesture.DOUBLE_BACK,false));
        ((android.view.ViewGroup)nativeGif.getParent()).addView(doubleBack);
        live.toggle(doubleBack,MediaViewerBackGesture.DOUBLE_BACK);
        if (nativeVideo != null) live.toggle(nativeVideo,VIDEO_NATIVE);
        live.toggle(threadMedia,THREAD_MEDIA);
        if(splitAxes!=null)live.toggle(splitAxes,THREAD_SPLIT_AXES);
        if(threadVideo!=null)live.choice(threadVideo,THREAD_VIDEO_POLICY);
        live.toggle(xGifAutoplay,X_GIF_AUTOPLAY);live.toggle(inlineGif,INLINE_GIF);live.toggle(inlineWifi,INLINE_WIFI);
        live.toggle(gifAutoplay,GIF_AUTOPLAY);live.toggle(holdSpeed,HOLD_SPEED);live.toggle(tapControls,TAP_CONTROLS);
        live.toggle(nativeGestures,CHMATE_GESTURES);live.toggle(mediaSwipe,MEDIA_SWIPE);
        live.toggle(letterbox,LETTERBOX_TOUCH);
        live.toggle(doubleTap,"videoDoubleTapSeek");live.toggle(youtube,"videoYoutubeEnabled");
        live.choice(seconds,"videoDoubleTapSeconds",position -> values[position]);
        return body;
    }
    static void show(Activity activity){show(activity,"");}
    private static void show(Activity activity,String highlight) {
        ScrollView scroll=new ScrollView(activity);scroll.addView(form(activity));
        new HaiagaruDialog.Builder(activity).setTitle("ビューアの操作設定").setView(scroll).setSettingHighlight(highlight)
                .setSettingsForm(true)
                .setNegativeButton("戻る",null).show();
    }
    private static void numberSetting(LinearLayout body, Activity activity,String label,String key,int initial,int min,int max){
        TextView title=new TextView(activity);title.setText(label);body.addView(title);
        EditText input=new EditText(activity);input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);input.setSingleLine(true);input.setText(String.valueOf(initial));body.addView(input);
        new LiveSettings(prefs(activity),()->body.invalidate()).number(input,key,min,max);
    }
    private static void cornerSetting(LinearLayout body, Activity activity, String label, String key, int fallback){
        TextView title=new TextView(activity);title.setText(label);body.addView(title);
        Spinner choice=new LiveSettings.Choice(activity);
        choice.setAdapter(new ArrayAdapter<>(activity,android.R.layout.simple_spinner_dropdown_item,new String[]{"右上","左上","右下","左下"}));
        int value=prefs(activity).getInt(key,fallback);choice.setSelection(value>=0&&value<4?value:fallback);
        body.addView(choice);
        new LiveSettings(prefs(activity),()->body.invalidate()).choice(choice,key);
    }
    private static Switch toggle(LinearLayout body, Context context, String title, boolean checked) {
        Switch view = new LiveSettings.Toggle(context); view.setText(title); view.setChecked(checked); body.addView(view); return view;
    }
}
