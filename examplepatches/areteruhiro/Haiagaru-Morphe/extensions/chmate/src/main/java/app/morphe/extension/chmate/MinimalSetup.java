package app.morphe.extension.chmate;

import android.app.*;
import android.content.*;
import android.widget.*;
import org.json.*;
import java.io.File;
import java.util.*;

/** Explicit opt-in. Never clears logs, sessions, rule contents or native settings. */
final class MinimalSetup {
    static final String PROMPT="minimalSetupPromptV1",ACTIVE="minimalSetupV1";
    static void offer(Activity a){if(!SettingsProfiles.prefs(a).getBoolean(PROMPT,false))show(a);}
    static boolean toolbarDefault(int id){return id==0x7e000001&&FeatureSwitches.enabled(ACTIVE,false);}
    static void choose(Activity a){
        new HaiagaruDialog.Builder(a).setTitle("プリセットを選択（現在："+SettingsProfiles.currentPresetLabel(a)+"）")
            .setItems(new String[]{"初期設定","おすすめプリセット","広告削除のみ"},(d,which)->{
                if(which==0)SettingsProfiles.confirmReset(a);else show(a,which==2);
            })
            .setNegativeButton("キャンセル",null).show();
    }
    static void show(Activity a){show(a,false);}
    private static void show(Activity a,boolean adsOnly){
        if(a.isFinishing()||a.isDestroyed())return;
        LinearLayout panel=new LinearLayout(a);panel.setOrientation(1);
        TextView info=new TextView(a);info.setText("おすすめ構成の項目をONにし、下記のOFF項目を無効にします。対象のHaiagaru設定で記載のない項目は初期値に戻します。認証情報、登録済みルール、履歴、ChMate標準設定は保持します。\n\n"
            +"・エッヂの記者ID表示＆NG\n・"+ReporterSearchUi.ACTION+"\n・エッヂ過去ログ検索のツールバー\n・設定リンクから設定を開く\n・端末情報以外にも何か書いてくださいを非表示（242）\n・Kyodemo／必死チェッカーの専用ビューア\n"
            +"・5ch.netのリンクを5ch.ioに変換\n・過去ログ自動取得\n・広告削除\n・ビューア\n・URLサムネイル取得\n・過去ログ検索\n・191の接続再利用抑止・代替IPへの切替高速化・進捗通知の集約\n\n"
            +"スレ一覧画像・通信量記録・ﾜｯﾁｮｲ長押しの追加項目・人気レス表示などはOFFにします。動画リンクの自動取得は「画像のみ」、動画サムネイル生成はONです（サムネイル生成時に元動画を取得する場合があります）。GIFはChMate標準に任せます。画像URLもChMate標準に任せます。Web／Xカード表示はOFFで、カード画像の自動取得設定はWi-Fi時のみです。スレ一覧画像機能自体はOFFです。\n"
            +"エキスパート設定の最適化10項目と、NG判定の連鎖照合高速化はONにします。\n\n"
            +"通信互換性の修正や安全対策は残ります。ビューアなどは該当パッチの導入が必要です。外部掲示板の利用設定とローカル自動バックアップも維持します。あとから個別に変更できます。");
        if(adsOnly)info.setText("広告削除、5ch.netから5ch.ioへのリンク変換、設定リンクから設定を開く機能、端末情報のみの投稿案内を非表示（242）をONにします。画面切替アニメーションの省略は初期値のONに戻し、その他の対象スイッチはOFFにします。画像・動画/GIFの追加自動取得、スレ一覧画像、通信量記録、ﾜｯﾁｮｲ長押し追加項目、エキスパート最適化もOFFです。その他の対象設定は初期値に戻します。外部掲示板の利用設定、ログ・認証情報・NGルール、ローカル自動バックアップの設定、ChMate標準設定は保持します。後から個別に変更できます。");
        panel.addView(info);
        Switch on=new Switch(a);on.setText(adsOnly?"広告削除だけの構成を有効にする":"最低限構成を有効にする");on.setChecked(false);panel.addView(on);
        new HaiagaruDialog.Builder(a).setTitle("Haiagaruの初期設定").setView(panel)
            .setNegativeButton("今は変更しない",(d,w)->SettingsProfiles.prefs(a).edit().putBoolean(PROMPT,true).apply())
            .setPositiveButton("決定",(d,w)->{
                if(!on.isChecked()){SettingsProfiles.prefs(a).edit().putBoolean(PROMPT,true).apply();return;}
                try{
                    applyPreset(a,adsOnly);
                    SettingsRestart.confirm(a);
                }catch(Exception e){new HaiagaruDialog.Builder(a).setTitle("設定を完了できませんでした")
                    .setMessage("一部は保存されている可能性があります。\n"+e.getMessage()).setPositiveButton("閉じる",null).show();}
            }).show();
    }
    static void applyPreset(Activity a,boolean adsOnly)throws Exception {
        SettingsProfiles.catalog(a);
        if(adsOnly){
            LightweightSetup.apply(a);
        }else{
            Map<String,Map<String,Object>> groups=SettingsProfiles.factoryChanges(a);
            groups.get(WacchoiSearchOptions.PREFS).putAll(SettingsProfiles.presetChanges(false));
            if(!SettingsProfiles.applyGroups(a,groups))throw new IllegalStateException("設定の保存に失敗しました");
            for(String name:new String[]{PosterHighlight.PREFS,ProgrammableNgController.PREFS,
                    "haiagaru.hidden-id-ng",StringReplacement.PREFS,RegisteredImageNg.PREFS}){
                if(!a.getSharedPreferences(name,0).edit().putBoolean("enabled",false).commit())
                    throw new IllegalStateException("追加機能の設定を保存できません");
            }
            if(!a.getSharedPreferences("haiagaru.mega-sync.options",0).edit().putBoolean("automatic",false).commit()
                    ||!a.getSharedPreferences("haiagaru_imgur_web",0).edit().putBoolean("enabled",false).putBoolean(ImgurWebUpload.SHOW_UPLOADS_MENU,false).commit()
                    ||!a.getSharedPreferences("haiagaru_upload_hosts",0).edit().putString("imageHost","native").putString("videoHost","native").commit())
                throw new IllegalStateException("同期・アップロード設定を保存できません");
            applyAuxiliaryOffState(a);
            updateToolbars(a);
        }
        if(!SettingsProfiles.prefs(a).edit().putBoolean(ACTIVE,!adsOnly).putBoolean(PROMPT,true).commit())throw new IllegalStateException("初期設定を保存できません");
        if(!adsOnly)SettingsProfiles.finishPreset(a,"recommended");
        for(WacchoiBackgroundJob job:WacchoiSearchService.jobs().values())if(job.running)job.cancel();
        Haiagaru.refreshBoardListAfterReadSortChange();
    }
    private static void applyAuxiliaryOffState(Context context){
        android.content.SharedPreferences.Editor actions=context.getSharedPreferences("haiagaru_response_actions",0).edit();
        for(String key:new String[]{"wacchoiLongPressSearch","wacchoiLongPressSuffixSearch","wacchoiLongPressPrefixSearch",
                "wacchoiLongPressSuffixNg","wacchoiLongPressPrefixNg","wacchoiLongPressCopyPrefix","wacchoiLongPressCopySuffix",
                WacchoiClipboard.STRIP_PARENTHESES})actions.putBoolean(key,false);
        for(int id:ResponseMenuSettings.IDS){actions.putInt("visibility."+id,2);actions.putInt("responseVisibility."+id,2);}
        if(!actions.commit())throw new IllegalStateException("レスメニュー設定を保存できません");
        if(!context.getSharedPreferences("io.github.areteruhiro.chmate.haiagaru.ui-config",0).edit()
                .putBoolean(AppTrafficUsage.ENABLED,false).putBoolean(RelatedThreads.KEY,false).commit())throw new IllegalStateException("通信量記録・関連候補を停止できません");
        if(!context.getSharedPreferences(ThreadListThumbnailSettings.PREFS,0).edit()
                .putBoolean(ThreadListThumbnailSettings.ENABLE,false).putBoolean(ThreadListThumbnailSettings.FAST_DISPLAY,false).commit())
            throw new IllegalStateException("スレ一覧画像を停止できません");
    }
    private static void updateToolbars(Context c)throws Exception{
        File[] files=new File(c.getApplicationInfo().dataDir,"shared_prefs").listFiles();if(files==null)return;
        for(File file:files){
            String name=file.getName();if(!name.endsWith(".xml"))continue;
            SharedPreferences p=c.getSharedPreferences(name.substring(0,name.length()-4),0);
            Object raw=p.getAll().get("toolbarSettings");if(!(raw instanceof String))continue;
            JSONObject root=new JSONObject((String)raw);JSONArray rows=root.optJSONArray("buttons");if(rows==null)continue;
            boolean changed=false;
            for(int i=0;i<rows.length();i++){
                JSONObject row=rows.optJSONObject(i);if(row==null)continue;int id=row.optInt("id",Integer.MIN_VALUE);
                if(isCustomToolbarAction(id)){row.put("visible",id==0x7e000001);changed=true;}
            }
            if(changed&&!p.edit().putString("toolbarSettings",root.toString()).commit())throw new IllegalStateException("ツールバー設定を保存できません");
        }
    }
    static boolean isCustomToolbarAction(int id){
        if(ToolbarIcons.index(id)>=0)return true;
        for(int action:ResponseMenuSettings.IDS)if(id==action)return true;
        return false;
    }
    private MinimalSetup(){}
}
