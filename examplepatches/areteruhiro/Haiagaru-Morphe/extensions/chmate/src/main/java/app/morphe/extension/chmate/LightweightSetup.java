package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.SharedPreferences;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.json.JSONObject;
import org.json.JSONArray;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;

/** Reversible settings preset. This does not remove bytecode hooks from an installed APK. */
final class LightweightSetup {
    private static final String STORE="haiagaru.ads-only-preset", SNAPSHOT="before";
    private static Map<String,Map<String,Object>> changes(Activity activity)throws Exception{
        SettingsProfiles.catalog(activity);
        Map<String,Map<String,Object>> groups=SettingsProfiles.factoryChanges(activity);
        Map<String,Object> settings=SettingsProfiles.presetChanges(true);
        settings.put(MinimalSetup.ACTIVE,false);
        groups.get(WacchoiSearchOptions.PREFS).putAll(settings);
        for(String name:new String[]{PosterHighlight.PREFS,ProgrammableNgController.PREFS,
                "haiagaru.hidden-id-ng","haiagaru_imgur_web",StringReplacement.PREFS,RegisteredImageNg.PREFS})
            groups.computeIfAbsent(name,k->new LinkedHashMap<>()).put("enabled",false);
        groups.get("haiagaru_imgur_web").put(ImgurWebUpload.SHOW_UPLOADS_MENU,false);
        groups.put("haiagaru.mega-sync.options",new LinkedHashMap<>(java.util.Collections.singletonMap("automatic",false)));
        Map<String,Object> hosts=new LinkedHashMap<>();hosts.put("imageHost","native");hosts.put("videoHost","native");
        groups.put("haiagaru_upload_hosts",hosts);
        Map<String,Object> actions=new LinkedHashMap<>();
        for(String key:new String[]{"wacchoiLongPressSearch","wacchoiLongPressSuffixSearch",
                "wacchoiLongPressPrefixSearch","wacchoiLongPressSuffixNg","wacchoiLongPressPrefixNg",
                "wacchoiLongPressCopyPrefix","wacchoiLongPressCopySuffix",WacchoiClipboard.STRIP_PARENTHESES})
            actions.put(key,false);
        for(int id:ResponseMenuSettings.IDS) {
            actions.put("visibility."+id,2);
            actions.put("responseVisibility."+id,2);
        }
        groups.put("haiagaru_response_actions",actions);
        Map<String,Object> uiConfig=new LinkedHashMap<>();
        uiConfig.put(AppTrafficUsage.ENABLED,false);
        uiConfig.put(RelatedThreads.KEY,false);
        groups.computeIfAbsent("io.github.areteruhiro.chmate.haiagaru.ui-config",k->new LinkedHashMap<>()).putAll(uiConfig);
        Map<String,Object> listImages=new LinkedHashMap<>();
        listImages.put(ThreadListThumbnailSettings.ENABLE,false);
        listImages.put(ThreadListThumbnailSettings.FAST_DISPLAY,false);
        groups.get(ThreadListThumbnailSettings.PREFS).putAll(listImages);
        for(Map.Entry<String,Object> option:SettingsProfiles.bakusaiDefaults().entrySet())
            if(option.getValue() instanceof Boolean)groups.get(SiteBoardGateway.PREFS).put(option.getKey(),false);
        File[] files=new File(activity.getApplicationInfo().dataDir,"shared_prefs").listFiles();
        if(files!=null)for(File file:files){
            String name=file.getName();if(!name.endsWith(".xml"))continue;
            name=name.substring(0,name.length()-4);
            Object raw=activity.getSharedPreferences(name,0).getAll().get("toolbarSettings");
            if(!(raw instanceof String))continue;
            JSONObject toolbar=new JSONObject((String)raw);JSONArray buttons=toolbar.optJSONArray("buttons");
            if(buttons==null)continue;
            boolean changed=false;
            for(int i=0;i<buttons.length();i++){
                JSONObject button=buttons.optJSONObject(i);if(button==null)continue;
                int id=button.optInt("id",Integer.MIN_VALUE);
                if(MinimalSetup.isCustomToolbarAction(id)){button.put("visible",false);changed=true;}
            }
            if(changed)groups.computeIfAbsent(name,k->new LinkedHashMap<>()).put("toolbarSettings",toolbar.toString());
        }
        return groups;
    }
    static void controls(Activity activity,LinearLayout root){
        Button apply=new Button(activity);apply.setText("プリセットを選び直す（現在："+SettingsProfiles.currentPresetLabel(activity)+"）");root.addView(apply);
        TextView help=new TextView(activity);
        help.setText("広告削除、5ch.netから5ch.ioへのリンク変換、設定リンクから設定を開く機能、端末情報のみの投稿案内を非表示（242）をONにします。画面切替アニメーションの省略は初期値のONに戻し、その他の対象スイッチはOFFにします。画像・動画/GIFの追加自動取得、スレ一覧画像、通信量記録、ﾜｯﾁｮｲ長押し追加項目、エキスパート最適化もOFFです。その他の対象設定は初期値に戻します。外部掲示板の利用設定、ログ・認証情報・NGルール、ローカル自動バックアップの設定、ChMate標準設定は保持します。元の設定へ戻せます。再起動後に反映します。");root.addView(help);
        Button restore=new Button(activity);restore.setText("プリセット適用前の設定に戻す");root.addView(restore);
        restore.setEnabled(activity.getSharedPreferences(STORE,0).contains(SNAPSHOT));
        apply.setOnClickListener(v->MinimalSetup.choose(activity));
        restore.setOnClickListener(v->new HaiagaruDialog.Builder(activity).setTitle("適用前の設定に戻す")
                .setMessage("プリセットが変更した項目を適用前に戻します。適用後に個別変更した同じ項目も元に戻ります。その他の設定は維持します。")
                .setNegativeButton("キャンセル",null).setPositiveButton("戻す",(d,w)->{
                    try{restore(activity);restore.setEnabled(false);SettingsRestart.confirm(activity);}
                    catch(Exception error){error(activity,error);}
                }).show());
    }
    static void apply(Activity activity)throws Exception{
        Map<String,Map<String,Object>> groups=changes(activity);
        SharedPreferences store=activity.getSharedPreferences(STORE,0);
        JSONObject before=new JSONObject(store.getString(SNAPSHOT,"{}"));
        if(!before.has("__baselineProfile")){
            before.put("__baselineProfile",SettingsProfiles.currentBaselineProfile(activity));
            String resolved=SettingsProfiles.currentResolvedDefaults(activity);
            if(resolved!=null)before.put("__baselineValues",resolved);
        }
        for(Map.Entry<String,Map<String,Object>> group:groups.entrySet()){
            SharedPreferences prefs=activity.getSharedPreferences(group.getKey(),0);
            JSONObject values=before.optJSONObject(group.getKey());
            if(values==null)values=new JSONObject();
            // Preserve the first value, including absence. New options in a later build
            // need their own snapshot before being changed for the first time.
            Map<String,?> original=prefs.getAll();
            for(String key:group.getValue().keySet())if(!values.has(key))
                values.put(key,original.containsKey(key)?original.get(key):JSONObject.NULL);
            before.put(group.getKey(),values);
        }
        if(!store.edit().putString(SNAPSHOT,before.toString()).commit())throw new IllegalStateException("元の設定を退避できませんでした。変更していません。");
        for(Map.Entry<String,Map<String,Object>> group:groups.entrySet()){
            SharedPreferences.Editor editor=activity.getSharedPreferences(group.getKey(),0).edit();
            for(Map.Entry<String,Object> value:group.getValue().entrySet())write(editor,value.getKey(),value.getValue());
            if(!editor.commit())throw new IllegalStateException("設定の保存に失敗しました。退避設定から戻せます。");
        }
        if(!SettingsProfiles.prefs(activity).edit().putBoolean("hideAd",true).commit())
            throw new IllegalStateException("広告削除設定の保存に失敗しました。退避設定から戻せます。");
        SettingsProfiles.finishPreset(activity,"adsOnly");
        for(WacchoiBackgroundJob job:WacchoiSearchService.jobs().values())if(job.running)job.cancel();
    }
    static void restore(Activity activity)throws Exception{
        SharedPreferences store=activity.getSharedPreferences(STORE,0);String raw=store.getString(SNAPSHOT,null);
        if(raw==null)return;
        JSONObject before=new JSONObject(raw);
        for(java.util.Iterator<String> names=before.keys();names.hasNext();){
            String name=names.next();
            if("__baselineProfile".equals(name)||"__baselineValues".equals(name))continue;
            // Old preset snapshots also contain backup.enabled. Restoring a UI
            // preset must not replace the user's current backup choice either.
            if(LocalAutoBackup.PREFS.equals(name))continue;
            JSONObject values=before.getJSONObject(name);
            SharedPreferences.Editor editor=activity.getSharedPreferences(name,0).edit();
            for(java.util.Iterator<String> keys=values.keys();keys.hasNext();){String key=keys.next();write(editor,key,values.get(key));}
            if(!editor.commit())throw new IllegalStateException("設定を復元できませんでした。退避設定は保持しています。");
        }
        SettingsProfiles.restoreBaseline(activity,before.optString("__baselineProfile","factory"),before.optString("__baselineValues",null));
        if(!store.edit().remove(SNAPSHOT).commit())throw new IllegalStateException("設定は復元しましたが退避情報を消せませんでした。");
    }
    static void write(SharedPreferences.Editor editor,String key,Object value){
        if(value==JSONObject.NULL)editor.remove(key);
        else if(value instanceof Boolean)editor.putBoolean(key,(Boolean)value);
        else if("postEditorCustomTextSizeSp".equals(key)&&value instanceof Number)editor.putFloat(key,((Number)value).floatValue());
        else if(value instanceof Integer)editor.putInt(key,(Integer)value);
        else if(value instanceof Float || value instanceof Double)editor.putFloat(key,((Number)value).floatValue());
        else if(value instanceof Long)editor.putLong(key,(Long)value);
        else if(value instanceof String)editor.putString(key,(String)value);
        else throw new IllegalArgumentException("設定の型が不正です: "+key);
    }
    private static void error(Activity activity,Exception error){
        new HaiagaruDialog.Builder(activity).setTitle("設定を完了できませんでした").setMessage(error.getMessage()).setPositiveButton("閉じる",null).show();
    }
    private LightweightSetup(){}
}
