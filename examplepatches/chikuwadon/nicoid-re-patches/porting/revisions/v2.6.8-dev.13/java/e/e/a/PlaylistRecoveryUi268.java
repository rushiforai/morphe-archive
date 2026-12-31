package e.e.a;

import android.app.*;
import android.content.*;
import android.preference.PreferenceManager;
import android.widget.*;
import android.view.Menu;
import java.util.*;
import org.json.*;

/** A valid hidden row is not an orphan. Never writes to the user's NG rules or exposes titles without a tap. */
final class PlaylistRecoveryUi268 {
    private static String tr(Context c,String ja,String en,String zh){return PanelUi.tr(c,ja,en,zh);}
    private static void button(LocalPlaylists.Page p,String text,Runnable tap){
        Button b=DialogCommandCompat283.neutral(p.a,text); b.setMinHeight(PanelUi.dp(p.a,48));
        b.setOnClickListener(v->tap.run());PressFeedback.apply(b);p.root.addView(b);
    }
    private static String close(Context c){return tr(c,"閉じる","Close","關閉");}
    private static String cancel(Context c){return tr(c,"キャンセル","Cancel","取消");}
    private static void message(LocalPlaylists.Page p,String text){
        Context c=PlaybackSession.dialogContext(p.a);
        UiDialogs.show(UiDialogs.builder(c).setMessage(text).setPositiveButton(close(c),null).create());
    }
    static void detail(LocalPlaylists.Page p,int hidden) {
        // The existing loop counts only records in this folder rejected by ContentFilter.
        // Search and sort do not participate; do not scan the store a second time on navigation.
        PlaylistDetailD2.header(p);
        if("".equals(p.folder)&&!p.reordering)button(p,tr(p.a,"未分類の動画を整理","Manage unfiled videos","整理未分類影片"),()->unfiled(p));
        if(p.folder==null||p.reordering||hidden<=0)return;
        final String folder=p.folder;
        String label=tr(p.a,"登録 "+(p.visible.size()+hidden)+"本 / 表示 "+p.visible.size()+"本 · 非表示を確認","Saved "+(p.visible.size()+hidden)+" / Visible "+p.visible.size()+" · Review hidden","已登錄 "+(p.visible.size()+hidden)+" / 顯示 "+p.visible.size()+" · 查看隱藏");
        button(p,label,()->{
            if(!folder.equals(p.folder))return;
            // Re-read on the writer, not from a possibly stale list or the current search results.
            LocalPlaylists.readOnWorker265(()->{
                String[] names;
                try{
                    LocalPlaylistData current=LocalPlaylists.read(p.a);
                    ContentFilter.Rules rules=ContentFilter.rules(p.a);ArrayList<String> rows=new ArrayList<>();
                    for(int i=0;i<current.videos.length();i++){JSONObject r=current.videos.getJSONObject(i);
                        if(folder.equals(r.optString("folder",""))&&rules.blocked(r.optString("title"),r.optString("owner"))){
                            String title=r.optString("title");rows.add(title.isEmpty()?r.getString("videoId"):title);
                        }
                    }names=rows.toArray(new String[0]);
                }catch(Exception unavailable){names=null;}
                final String[] result=names;
                p.a.runOnUiThread(()->{if(!current(p)||!folder.equals(p.folder))return;
                    Context c=PlaybackSession.dialogContext(p.a);
                    if(result==null){message(p,tr(c,"読み込みに失敗しました。登録内容は変更していません","Could not read videos. Nothing was changed","無法讀取影片，未變更登錄內容"));return;}
                    if(result.length==0){p.render();return;}
                    UiDialogs.show(UiDialogs.builder(c).setTitle(tr(c,"フィルターで非表示の動画","Videos hidden by filter","篩選器隱藏的影片"))
                       .setItems(result,null).setPositiveButton(close(c),null).create());
                });
            });
        });
    }
    static boolean current(LocalPlaylists.Page p){return !p.a.isFinishing()&&!p.a.isDestroyed()&&p.root.isAttachedToWindow();}
    private static final class Prefs implements PlaylistRepair268.Store{
        final SharedPreferences prefs;Prefs(Context c){prefs=PreferenceManager.getDefaultSharedPreferences(c);}
        public String get(String k){return prefs.getString(k,null);}
        public boolean set(String live,String backup,String stamp){
            SharedPreferences.Editor ed=prefs.edit().putString(PlaylistRepair268.KEY,live);
            if(backup==null)ed.remove(PlaylistRepair268.BACK).remove(PlaylistRepair268.AFTER);
            else ed.putString(PlaylistRepair268.BACK,backup).putString(PlaylistRepair268.AFTER,stamp);
            return ed.commit();
        }
    }
    static void reset(LocalPlaylists.Page p){
        Context c=PlaybackSession.dialogContext(p.a);
        LocalPlaylists.readOnWorker265(()->{
            PlaylistRepair268.Plan result=null;
            try{result=PlaylistRepair268.reset(new Prefs(p.a).get(PlaylistRepair268.KEY));}catch(Exception ignored){}
            final PlaylistRepair268.Plan plan=result;
            p.a.runOnUiThread(()->{if(!current(p))return;
                if(plan==null){message(p,tr(c,"初期化できません","Could not reset playlists","無法重設播放清單"));return;}
                UiDialogs.show(UiDialogs.builder(c).setTitle(tr(c,"プレイリストを初期化しますか？","Reset playlists?","要重設播放清單嗎？"))
                    .setMessage(tr(c,"端末のプレイリスト・フォルダー・動画登録をすべて初期化します。動画キャッシュ、視聴履歴、マイリストは変更しません。元のデータはバックアップします","All local playlists, folders and entries will be reset. Cached videos, history and account lists are unchanged. The original data will be backed up","將重設所有本機播放清單、資料夾與項目，不變更快取影片、觀看記錄或帳號清單，並備份原始資料"))
                    .setNegativeButton(cancel(c),null).setPositiveButton(tr(c,"初期化","Reset","重設"),(d,w)->save(p,plan,false)).create());
            });
        });
    }
    static void damaged(LocalPlaylists.Page p){
        button(p,tr(p.a,"保存データを確認","Inspect saved playlists","檢查已儲存的播放清單"),()->preview(p));
        button(p,tr(p.a,"プレイリストを初期化","Reset playlists","重設播放清單"),()->reset(p));
    }
    static final int REPAIR_ITEM=0x7e026813,UNDO_ITEM=0x7e026814;
    static void options(LocalPlaylists.Page p,Menu menu){
        menu.add(0,REPAIR_ITEM,0,tr(p.a,"プレイリストの修復・初期化","Repair or reset playlists","修復或重設播放清單")).setOnMenuItemClickListener(item->{manage(p);return true;});
        if(!PlaylistRepair268.canUndo(new Prefs(p.a)))return;
        menu.add(0,UNDO_ITEM,0,tr(p.a,"修復を元に戻す","Undo playlist repair","復原播放清單修復")).setOnMenuItemClickListener(item->{
            Context c=PlaybackSession.dialogContext(p.a);
            UiDialogs.show(UiDialogs.builder(c).setTitle(tr(c,"修復前の状態に戻しますか？","Restore the state before repair?","還原至修復前的狀態？"))
                .setMessage(tr(c,"修復後にプレイリストが変わっている場合は元に戻しません","No changes will be made if playlists were edited after repair","如果修復後播放清單已變更，則不會還原"))
                .setNegativeButton(cancel(c),null).setPositiveButton(tr(c,"元に戻す","Undo","還原"),(dlg,w)->save(p,null,true)).create());return true;
        });
    }
    static void manage(LocalPlaylists.Page p){
        Context c=PlaybackSession.dialogContext(p.a);
        String[] actions={tr(c,"保存データを確認","Inspect saved playlists","檢查已儲存的播放清單"),tr(c,"プレイリストを初期化","Reset playlists","重設播放清單")};
        UiDialogs.show(UiDialogs.builder(c).setItems(actions,(d,i)->{if(i==0)preview(p);else reset(p);}).setNegativeButton(cancel(c),null).create());
    }
    static void preview(LocalPlaylists.Page p){
        LocalPlaylists.readOnWorker265(()->{
            PlaylistRepair268.Plan result=null;
            try{String s=new Prefs(p.a).get(PlaylistRepair268.KEY);if(s!=null)result=PlaylistRepair268.inspect(s);}catch(Exception unknown){}
            final PlaylistRepair268.Plan plan=result;
            p.a.runOnUiThread(()->{if(!current(p))return;Context c=PlaybackSession.dialogContext(p.a);
                if(plan==null){message(p,tr(c,"安全に復元・整理できる形式ではありません。元のデータを保持しています","This format cannot be safely repaired. The original data has been kept","無法安全修復此格式，已保留原始資料"));return;}
                if(plan.restored+plan.cleared==0){message(p,tr(c,"修復が必要な保存データは見つかりませんでした","No saved data requires repair","未找到需要修復的儲存資料"));return;}
                String summary=tr(c,"復元できる動画: "+plan.restored+"本\nID・URLがない登録: "+plan.cleared+"件",
                    "Recoverable videos: "+plan.restored+"\nEntries without ID or URL: "+plan.cleared,
                    "可復原的影片："+plan.restored+" 部\n沒有 ID 或網址的項目："+plan.cleared);
                String explain=plan.cleared>0?tr(c,"ID・URLがない登録だけをクリアします。ほかの動画は削除しません","Only entries without either an ID or a URL will be cleared. Other videos will not be removed","只會清除沒有 ID 或網址的項目，不會移除其他影片"):"";
                String title=tr(c,"プレイリストの修復","Repair playlists","修復播放清單");
                String action=plan.cleared>0?tr(c,"確認してクリア","Confirm cleanup","確認清除"):tr(c,"復元","Restore","復原");
                String prior=tr(c,"変更前のデータは端末内にバックアップします","The original data will be backed up on this device","變更前的資料將備份到此裝置");
                UiDialogs.show(UiDialogs.builder(c).setTitle(title).setMessage(summary+"\n\n"+(explain.isEmpty()?"":explain+"\n")+prior)
                  .setNegativeButton(cancel(c),null).setPositiveButton(action,(dialog,w)->save(p,plan,false)).create());
            });
        });
    }
    private static void save(LocalPlaylists.Page p,PlaylistRepair268.Plan plan,boolean undo){
        LocalPlaylists.readOnWorker265(()->{
            boolean saved=false;
            try{synchronized(PlaylistStorage.class){saved=PlaylistRepair268.write(new Prefs(p.a),plan,undo);}}catch(Exception failed){}
            final boolean ok=saved;
            p.a.runOnUiThread(()->{if(!current(p))return;
                if(ok){p.folder=null;p.group=null;p.sortFolder=null;p.detailFolderD2=null;p.detailQueryD2="";p.selecting=false;p.selected.clear();p.reordering=false;p.render();}
                else message(p,tr(p.a,"変更できませんでした。保存状態を確認してから再試行してください","Could not apply changes. Check the saved data and try again","無法套用變更，請確認已儲存的資料後再試一次"));
            });
        });
    }
    static void unfiled(LocalPlaylists.Page p){
        Context c=PlaybackSession.dialogContext(p.a);
        String[] options={tr(c,"プレイリストに復元","Restore to playlist","復原至播放清單"),tr(c,"未分類の登録を削除","Remove unfiled entries","刪除未分類項目")};
        UiDialogs.show(UiDialogs.builder(c).setTitle(tr(c,"未分類の動画","Unfiled videos","未分類影片")).setItems(options,(d,index)->{
            LocalPlaylists.readOnWorker265(()->{
                PlaylistRepair268.Plan result=null;
                try{String raw=new Prefs(p.a).get(PlaylistRepair268.KEY);if(raw!=null)result=PlaylistRepair268.unfiled(raw,tr(c,"復元したプレイリスト","Recovered playlist","已復原播放清單"),index==1);}catch(Exception failure){}
                PlaylistRepair268.Plan plan=result;
                p.a.runOnUiThread(()->{if(!current(p)||!"".equals(p.folder))return;
                    if(plan==null){message(p,tr(c,"保存データを変更できません","Could not modify saved data","無法修改已儲存資料"));return;}
                    if(plan.restored+plan.cleared==0){p.folder=null;p.group=null;p.render();return;}
                    String text=tr(c,(plan.restored+plan.cleared)+"件の未分類の登録が対象です。変更前のデータをバックアップします",
                        (plan.restored+plan.cleared)+" unfiled entries will be affected. The original data will be backed up",
                        "將處理 "+(plan.restored+plan.cleared)+" 個未分類項目，並備份原始資料");
                    UiDialogs.show(UiDialogs.builder(c).setTitle(options[index]).setMessage(text).setNegativeButton(cancel(c),null)
                        .setPositiveButton(options[index],(dlg,w)->save(p,plan,false)).create());
                });
            });
        }).setNegativeButton(cancel(c),null).create());
    }
    // The previous confirm unconditionally unfiled all videos. Ask explicitly, preserving the old
    // keep-videos action and deleting only the selected playlist's memberships when requested.
    static void deletePlaylist(Activity a,String id,String name,Runnable changed){
        if(id==null||id.isEmpty())return;
        Context c=PlaybackSession.dialogContext(a);
        String keep=tr(c,"動画を保持","Keep videos","保留影片"),delete=tr(c,"動画の登録も削除","Also remove video entries","同時刪除影片項目");
        UiDialogs.show(UiDialogs.builder(c).setTitle(tr(c,"プレイリストを削除しますか？","Delete playlist?","刪除播放清單？"))
            .setMessage(name+"\n"+tr(c,"動画を保持すると未分類に移動します","Keeping videos moves them to Unfiled","保留影片會移至未分類"))
            .setNegativeButton(cancel(c),null).setNeutralButton(keep,(d,w)->removePlaylist(a,id,false,changed))
            .setPositiveButton(delete,(d,w)->removePlaylist(a,id,true,changed)).create());
    }
    static void removePlaylist(Activity a,String id,boolean clear,Runnable changed){
        LocalPlaylists.readOnWorker265(()->{
            boolean saved=false;
            try{synchronized(PlaylistStorage.class){
                Prefs prefs=new Prefs(a);String raw=prefs.get(PlaylistRepair268.KEY);LocalPlaylistData data=new LocalPlaylistData(raw);
                if(clear){Set<String> ids=new HashSet<>();for(int n=0;n<data.videos.length();n++){JSONObject row=data.videos.getJSONObject(n);if(id.equals(row.optString("folder")))ids.add(row.getString("id"));}data.delete(ids);}
                data.removeFolder(id);
                saved=PlaylistRepair268.write(prefs,new PlaylistRepair268.Plan(raw,data.toString(),0,0),false);
            }}catch(Exception failed){}
            final boolean ok=saved;
            a.runOnUiThread(()->{if(a.isFinishing()||a.isDestroyed())return;if(ok)changed.run();else Toast.makeText(a,tr(a,"削除できませんでした","Could not delete playlist","無法刪除播放清單"),Toast.LENGTH_SHORT).show();});
        });
    }
    private PlaylistRecoveryUi268(){}
}
