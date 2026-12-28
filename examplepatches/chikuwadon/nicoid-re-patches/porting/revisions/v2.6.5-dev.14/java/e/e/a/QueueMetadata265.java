package e.e.a;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.SpannableString;
import java.lang.ref.WeakReference;
import java.util.*;
import java.util.concurrent.*;
import org.json.JSONArray;
import org.json.JSONObject;

/** Metadata-only projection. Never changes a source row, saved playlist or queue occurrence. */
final class QueueMetadata265 {
    static final class Meta {
        final String thumb,owner; final long seconds;
        Meta(String t,long s,String o){thumb=t==null?"":t;seconds=s;owner=o==null?"":o;}
        boolean present(){return !thumb.isEmpty()||seconds>0||!owner.isEmpty();}
        boolean complete(){return !thumb.isEmpty()&&seconds>0;}
    }
    static final Meta EMPTY=new Meta("",-1,"");
    static String safeThumb(String url){
        if(url==null||url.length()>4096)return "";
        if(url.startsWith("http://"))url="https://"+url.substring(7);
        return MediaArtwork248.validCdn(url)?url:"";
    }
    static long seconds(Object row){
        // Actual v6.49 x1.length setter stores a Spanned in field d.
        if(row instanceof x1){
            x1 r=(x1)row;
            return r.d==null?-1:PlaylistSummary262.seconds(r.d.toString());
        }
        return PlaylistSummary262.seconds(ListActions.value(row,"length"));
    }
    static String thumb(Object row){
        if(row instanceof x1){String url=((x1)row).c;return url==null?"":url;}
        return QueueUi120.first(row,"thumbnailurl","thumbnailUrl","thumbnail");
    }
    static Meta fromRow(Object row){return new Meta(safeThumb(thumb(row)),seconds(row),VideoRows191.owner(row));}
    static Meta merge(Meta a,Meta b){
        if(a==null||!a.present())return b==null?EMPTY:b;
        if(b==null||!b.present()||a.complete()&&!a.owner.isEmpty())return a;
        String t=a.thumb.isEmpty()?b.thumb:a.thumb,o=a.owner.isEmpty()?b.owner:a.owner;
        long n=a.seconds>0?a.seconds:b.seconds;
        return t.equals(a.thumb)&&o.equals(a.owner)&&n==a.seconds?a:new Meta(t,n,o);
    }
    static String playlistId(JSONObject v){
        if(v==null)return "";
        String id=v.optString("videoId","");
        if(!VideoTabHistory248.isVideoId(id))return "";
        String url=v.optString("url","");
        return id.equals(HistoryRules.id(url))?id:"";
    }
    static Meta fromPlaylist(String id,JSONObject v){
        if(!VideoTabHistory248.isVideoId(id)||!id.equals(playlistId(v)))return EMPTY;
        return new Meta(safeThumb(v.optString("thumbnail","")),PlaylistSummary262.seconds(v.optString("length","")),v.optString("owner",""));
    }
    static Meta fromWatch(String id,JSONObject data){
        if(!VideoTabHistory248.isVideoId(id)||!DetailData.matchesWatch(data,id))return EMPTY;
        JSONObject v=data.optJSONObject("video");if(v==null)return EMPTY;
        long n=v.optLong("duration",v.optLong("lengthSeconds",-1));
        if(n<=0||n>Integer.MAX_VALUE)n=-1;
        JSONObject owner=data.optJSONObject("owner");if(owner==null)owner=data.optJSONObject("channel");
        return new Meta(safeThumb(VideoDetails.thumbnail(v)),n,owner==null?"":owner.optString("nickname",owner.optString("name","")));
    }
    private static x1 fill(x1 row,Meta m){
        if(row==null||m==null)return row;
        if(!m.thumb.isEmpty())row.c=m.thumb;
        if(m.seconds>0)row.a("length",new SpannableString(PlaylistSummary262.time(m.seconds)));
        if(!m.owner.isEmpty())row.y=m.owner;
        return row;
    }
    // Entry in actual PlaylistQueueD6.run after source JSON/actual list row identity comparison.
    static x1 playlistRow(String url,String title,JSONObject original){
        String id=HistoryRules.id(url);return fill(PlaylistQueueD6.row(url,title),fromPlaylist(id,original));
    }

    // Only metadata values (no original Views/rows) retained until canonical queue attaches.
    // Key is weak: a discarded D5 launch never retains a full source list.
    private static final WeakHashMap<PlaylistTabD5.Session,HashMap<String,Meta>> staged=new WeakHashMap<>();
    static void captureTab(PlaylistTabD5.Session tab,Object row,String id){
        if(tab==null||!VideoTabHistory248.isVideoId(id))return;
        Meta m=fromRow(row);if(!m.present())return;
        HashMap<String,Meta> map=staged.get(tab);
        if(map==null){map=new HashMap<>();staged.put(tab,map);}
        map.put(id,merge(map.get(id),m));
    }
    static ArrayList rows(PlaylistTabD5.Session tab,ArrayList source){
        HashMap<String,Meta> map=staged.remove(tab);if(map==null)map=new HashMap<>();
        // Frame/raw rows often already carry metadata. Match by canonical video ID,
        // not by index, since the D5 snapshot is the sole authoritative order.
        if(source!=null)for(Object row:source){
            String id=QueueSession265.id(row);if(id==null)continue;
            Meta old=map.get(id);if(old!=null&&old.complete()&&!old.owner.isEmpty())continue;
            Meta m=fromRow(row);if(m.present())map.put(id,merge(old,m));
        }
        ArrayList rows=new ArrayList(tab.ids.size());
        for(int i=0;i<tab.ids.size();i++){
            String id=(String)tab.ids.get(i);
            rows.add(fill(PlaylistQueueD6.row("https://www.nicovideo.jp/watch/"+id,(String)tab.titles.get(i)),map.get(id)));
        }
        return rows;
    }

    // The anonymous public metadata result is small and shared. No auth cookies,
    // player/watch payloads, user-saved list or Activity references in this cache.
    private static final class Cached {
        final Meta meta; final long until;
        Cached(Meta m,long u){meta=m;until=u;}
    }
    private static final LinkedHashMap<String,Cached> publicCache=new LinkedHashMap<>(64,.75f,true);
    private static final int CACHE_LIMIT=256;
    static synchronized Cached cached(String id){
        Cached c=publicCache.get(id);
        if(c!=null&&SystemClock.elapsedRealtime()>=c.until){publicCache.remove(id);return null;}
        return c;
    }
    static synchronized void remember(String id,Meta m,long ttl){
        publicCache.put(id,new Cached(m,SystemClock.elapsedRealtime()+ttl));
        while(publicCache.size()>CACHE_LIMIT)publicCache.remove(publicCache.keySet().iterator().next());
    }
    private static final ThreadPoolExecutor WORK=new ThreadPoolExecutor(0,1,20,TimeUnit.SECONDS,new LinkedBlockingQueue<Runnable>(4));
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    static final class Resolver {
        final WeakReference<QueueDialog265> dialog;
        final Context app;final long epoch,orderGeneration;
        final HashMap<String,Meta> values=new HashMap<>();
        final HashSet<String> needed=new HashSet<>();
        final Runnable pump=this::pump;
        NetworkTask task;
        boolean localStarted,localDone,closed,scheduled,remoteBlocked;
        long nextAt;
        Resolver(QueueDialog265 u){
            dialog=new WeakReference<>(u);app=u.c.getApplicationContext();
            epoch=SessionCookies194.generation314(app);orderGeneration=u.state.order.generation();
        }
        QueueDialog265 live(){
            QueueDialog265 u=dialog.get();
            return !closed&&u!=null&&u.state==QueueSession265.displayed()&&u.state.order.generation()==orderGeneration?u:null;
        }
        Meta meta(String id){Meta m=values.get(id);return m==null?EMPTY:m;}
        void need(String id){if(!localStarted&&VideoTabHistory248.isVideoId(id))needed.add(id);}
        void afterScan(){
            if(localStarted||closed||live()==null)return;
            localStarted=true;
            if(needed.isEmpty()){localDone=true;schedule();return;}
            final HashSet<String> ids=new HashSet<>(needed);needed.clear();
            final NetworkTask work=new NetworkTask();task=work;
            try{work.start(WORK,()->{
                HashMap<String,Meta> found=new HashMap<>();
                try{
                    // Local store and existing watch/series caches only, off UI thread.
                    if(app!=null&&!work.cancelled()){
                        JSONArray entries=LocalPlaylists.read(app).videos;
                        for(int i=0;i<entries.length()&&!work.cancelled();i++){
                            JSONObject v=entries.optJSONObject(i);String id=playlistId(v);
                            if(ids.contains(id)){Meta m=fromPlaylist(id,v);if(m.present())found.put(id,merge(found.get(id),m));}
                        }
                    }
                }catch(RuntimeException invalid){/* Corrupt/unavailable local store is not edited. */}
                for(String id:ids){
                    if(work.cancelled())break;
                    Meta m=found.get(id);
                    if(m==null||!m.complete()){
                        try{
                            String detail=VideoDetails.queueMetadataCache265(id,epoch);
                            if(detail!=null){
                                JSONObject data=new JSONObject(detail);
                                if(SessionCookies194.same314(epoch))m=merge(m,fromWatch(id,data));
                            }
                            Cached cached=cached(id);if(cached!=null)m=merge(m,cached.meta);
                            if(m.present())found.put(id,m);
                        }catch(Exception invalid){/* Invalid existing cache entry is not a result. */}
                    }
                }
                MAIN.post(()->{
                    QueueDialog265 u=live();
                    if(task!=work||work.cancelled()||u==null||!SessionCookies194.same314(epoch))return;
                    task=null;localDone=true;apply(found);schedule();
                });
            });}catch(RejectedExecutionException unavailable){task=null;localDone=true;remoteBlocked=true;}
        }
        void apply(Map<String,Meta> found){
            QueueDialog265 u=live();if(u==null)return;
            u.refreshSummary();
            boolean changed=false;
            for(Map.Entry<String,Meta> e:found.entrySet()){
                Meta old=meta(e.getKey()),m=merge(old,e.getValue());
                if(old!=m){values.put(e.getKey(),m);u.learned(e.getKey(),m.seconds);changed=true;}
            }
            if(changed){u.notifyDataSetChanged();u.displaySummary();}
        }
        void schedule(){
            QueueDialog265 u=live();
            if(u==null||!localDone||remoteBlocked||task!=null||scheduled||!u.list.isAttachedToWindow()||!u.list.isShown())return;
            scheduled=true;MAIN.postDelayed(pump,Math.max(0,nextAt-SystemClock.elapsedRealtime()));
        }
        void pump(){
            scheduled=false;QueueDialog265 u=live();
            if(u==null||remoteBlocked||task!=null||!u.list.isAttachedToWindow()||!u.list.isShown()||u.list.getChildCount()==0)return;
            if(!SessionCookies194.same314(epoch)){close();return;}
            // Only the current playback item and actually visible rows. No whole-queue GET sweep.
            int current=u.state.order.currentPosition(),lo=u.list.getFirstVisiblePosition(),hi=Math.min(u.getCount()-1,u.list.getLastVisiblePosition());
            String id=pick(u,current);
            for(int i=Math.max(0,lo);id==null&&i<=hi;i++)if(i!=current)id=pick(u,i);
            if(id==null)return;
            final String video=id;final NetworkTask work=new NetworkTask();task=work;
            // Suppress duplicate request even when the previous dialog was cancelled/reopened.
            remember(video,EMPTY,60000);nextAt=SystemClock.elapsedRealtime()+500;
            try{work.start(WORK,()->{
                Meta m=EMPTY;boolean blocked=false;
                try{
                    if(!work.cancelled()&&SessionCookies194.same314(epoch))m=fromWatch(video,VideoMetadata192.watch(video,work));
                }catch(Exception e){
                    String message=e.getMessage();
                    // Unavailable/restricted item is local to this ID. Transport, rate-limit or
                    // other errors stop this dialog's automatic fallback; never retry auth.
                    blocked=message==null||!(message.equals("HTTP 404")||message.equals("HTTP 403")||message.equals("HTTP 401")||message.equals("Missing video metadata"));
                }
                final Meta result=m;final boolean stop=blocked;
                if(!work.cancelled()&&SessionCookies194.same314(epoch))remember(video,result,result.present()?600000:60000);
                MAIN.post(()->{
                    if(task!=work||work.cancelled()||live()==null||!SessionCookies194.same314(epoch))return;
                    task=null;remoteBlocked=stop;apply(Collections.singletonMap(video,result));schedule();
                });
            });}catch(RejectedExecutionException unavailable){task=null;remoteBlocked=true;}
        }
        String pick(QueueDialog265 u,int pos){
            if(pos<0||pos>=u.getCount())return null;
            SessionOrder265.Item i=u.getItem(pos);
            if(u.secondsFor(i)>0&&!u.thumbFor(i).isEmpty())return null;
            Cached previous=cached(i.video);
            if(previous==null)return VideoTabHistory248.isVideoId(i.video)?i.video:null;
            if(previous.meta.present())apply(Collections.singletonMap(i.video,previous.meta));
            return null;
        }
        void close(){
            closed=true;MAIN.removeCallbacks(pump);scheduled=false;needed.clear();values.clear();
            if(task!=null){task.cancel();task=null;}
        }
    }
}
