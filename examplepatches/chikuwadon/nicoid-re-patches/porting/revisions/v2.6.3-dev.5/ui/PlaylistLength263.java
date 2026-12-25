package e.e.a;
import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.os.SystemClock;
import android.preference.PreferenceManager;
import java.lang.ref.WeakReference;
import java.util.*;
import java.util.function.Consumer;
import org.json.*;

/** Recover only proven durations; use the existing serialized store for the final update. */
final class PlaylistLength263 implements Runnable, LocalPlaylists.Edit, Consumer<Boolean> {
    private static final String KEY="nicoid_local_playlists_v1";
    private static final long RETRY_MS=120000L;
    private static boolean busy;
    private static WeakReference<String> last=new WeakReference<String>(null);
    private static long then;
    final String snapshot;
    final Context app;
    final WeakReference<LocalPlaylists.Page> page;
    final Map<String,Long> disk=new HashMap<String,Long>();
    int changed;
    PlaylistLength263(LocalPlaylists.Page p,String snapshot) {
        this.app=p.a.getApplicationContext();this.page=new WeakReference<LocalPlaylists.Page>(p);this.snapshot=snapshot;
    }
    static boolean missing(String value){return PlaylistSummary262.seconds(value)<=0;}
    static JSONObject put(JSONObject row,String key,String value)throws JSONException {
        if (!"length".equals(key)) return row.put(key,value);
        long t=PlaylistSummary262.seconds(value);
        return t>0 && missing(row.optString(key))?row.put(key,PlaylistSummary262.time(t)):row;
    }
    static void queue(LocalPlaylists.Page p) {
        if(p==null || p.a==null)return;
        String s;
        try{s=PreferenceManager.getDefaultSharedPreferences(p.a).getString(KEY,"{}");}
        catch(ClassCastException badPreference){return;}
        if(s==null)return;
        long now=SystemClock.elapsedRealtime();
        synchronized (PlaylistLength263.class) {
            if(busy||(last.get()==s && now>=then && now-then<RETRY_MS))return;
            last=new WeakReference<String>(s);then=now;busy=true;
        }
        try {Thread t=new Thread(new PlaylistLength263(p,s),"nicoid-playlist-duration");t.setDaemon(true);t.start();}
        catch(RuntimeException e){end();}
    }
    private static synchronized void end(){busy=false;}
    static String identity(JSONObject j){
        if(j==null)return "";
        String id=j.optString("videoId","");
        if(id.length()==0||id.length()>40||!id.equals(HistoryRules.id(j.optString("url",""))))return "";
        // The normal store already validates these values; keep the boundary
        // even when called with partially imported or synthetic old records.
        int i=0;if(id.startsWith("sm")||id.startsWith("nm")||id.startsWith("so")||id.startsWith("ss"))i=2;
        if(i==id.length())return "";
        for(;i<id.length();i++){char ch=id.charAt(i);if(ch<'0'||ch>'9')return "";}
        return id;
    }
    static Map<String,Long> donors(JSONArray a){
        Map<String,Long> m=new HashMap<String,Long>();
        for(int i=0;i<a.length();i++){JSONObject j=a.optJSONObject(i);if(j==null)continue;
            String id=identity(j);if(id.isEmpty())continue;long t=PlaylistSummary262.seconds(j.optString("length"));
            if(t<=0)continue;
            Long old=m.get(id);m.put(id,old==null||old.longValue()==t?t:-1L);
        }return m;
    }
    static int fill(JSONArray a,Map<String,Long> cache)throws JSONException {
        Map<String,Long> saved=donors(a);int n=0;
        for(int i=0;i<a.length();i++){JSONObject j=a.optJSONObject(i);
            if(j==null||!missing(j.optString("length")))continue;
            String id=identity(j);if(id.isEmpty())continue; Long t=cache.get(id);
            if(t==null||t<=0)t=saved.get(id);
            if(t!=null&&t>0){j.put("length",PlaylistSummary262.time(t));n++;}
        }
        return n;
    }
    public void run(){
        boolean submitted=false;
        try{
            // Worker owns this immutable snapshot. Per-ID reads are local, capped by
            // the existing cache reader. No HTTP, UI thread disk scans or direct DB writes.
            LocalPlaylistData before=new LocalPlaylistData(snapshot);
            Set<String> ids=new HashSet<String>();
            for(int i=0;i<before.videos.length();i++){
                JSONObject j=before.videos.optJSONObject(i);
                if(j!=null && missing(j.optString("length"))){String id=identity(j);if(!id.isEmpty())ids.add(id);}
            }
            if(ids.isEmpty())return;
            for(String id:ids)try{
                // LocalPlaylistData validates both videoId and its matching /watch/ URL.
                Bundle b=CachedPlayback.metadata(app,id);
                long t=b==null?-1:PlaylistSummary262.seconds(b.getString("length"));
                if(t>0)disk.put(id,t);
            }catch(Exception ignored){} // No cached metadata is a normal offline state.
            if(fill(before.videos,disk)==0)return;
            LocalPlaylists.change(app,this,this);submitted=true;
        }catch(Exception ignored){}finally{if(!submitted)end();}
    }
    public void apply(LocalPlaylistData current)throws Exception {
        // Recompute donors in the current snapshot. A concurrent delete/copy/move
        // or restore is never replayed, and an existing nonempty duration wins.
        changed=fill(current.videos,disk);
    }
    public void accept(Boolean ok) {
        end();
        LocalPlaylists.Page p=page.get();
        if(!Boolean.TRUE.equals(ok)||changed==0||p==null)return;
        Activity a=p.a;
        if(a==null||a.isFinishing()||a.isDestroyed()||LocalPlaylists.PAGES.get(a)!=p
           ||p.root==null||!p.root.isAttachedToWindow()||!p.root.isShown()
           ||p.selecting||p.reordering||p.reorderSaving||(p.createPopup!=null&&p.createPopup.isShowing())
           ||(p.catalog98!=null&&p.catalog98.selecting))return;
        // render saves/restores scroll position through the app's own path.
        p.render();
    }
}
