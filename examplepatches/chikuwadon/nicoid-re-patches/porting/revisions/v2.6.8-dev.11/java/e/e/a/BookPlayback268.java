package e.e.a;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import java.lang.ref.WeakReference;

/** Uses the native tab/Intent's own target+playposition on launch. No delayed global ID seek. */
final class BookPlayback268 {
    private static Ticket ticket;
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    static QueueSession265.State owner(Object o,String id){
        QueueSession265.State s=QueueSession265.displayed();
        if(!VideoTabHistory248.isVideoId(id)||!QueueSession265.editable(s)||!QueueSession265.belongs(s,o)
                ||s.popup||s.ownerEpoch!=s.order.playEpoch()||!id.equals(s.order.currentVideo())||CastQueue265.active(s)
                ||TabKeepD7.retired(o)||!id.equals(HistoryRules.id(String.valueOf(QueueSession265.field(o,"b0")))))return null;
        return s;
    }
    private static Media3VideoPlayer engine(QueueSession265.State s){
        if(s==null)return null;Object e=s.engine.get();
        return e instanceof Media3VideoPlayer&&(e==VideoTabInlineController248.engineD7(QueueSession265.field(s.owner.get(),"a0")))
            &&!((Media3VideoPlayer)e).isBindingRetainedView()&&((Media3VideoPlayer)e).readyForTab248()?(Media3VideoPlayer)e:null;
    }
    static long position(Object o,String id){Media3VideoPlayer e=engine(owner(o,id));if(e==null)return -1;
        long ms=e.getCurrentPosition();return ms>=0&&ms<=Integer.MAX_VALUE&&ms<=e.getDuration()?ms:-1;}
    static boolean seek(Object o,String id,long ms){Media3VideoPlayer e=engine(owner(o,id));if(e==null||ms<0||ms>Integer.MAX_VALUE||ms>e.getDuration())return false;
        e.seekTo(ms);return true;}
    private static SessionOrder265.Item row(Object o,String id){
        QueueSession265.State s=owner(o,id);if(s==null)return null;int i=s.order.currentPosition();
        SessionOrder265.Item r=i<0||i>=s.order.size()?null:s.order.item(i);return r!=null&&id.equals(r.video)?r:null;
    }
    static String title(Object o,String v){SessionOrder265.Item r=row(o,v);
        if(r==null)return "";String t=QueueSession265.title(r);if(t!=null&&!t.equals(v)&&!t.isEmpty())return t;
        Object nativeTitle=QueueSession265.field(o,"c0");if(nativeTitle instanceof String&&!((String)nativeTitle).isEmpty()&&!"null".equals(nativeTitle))return (String)nativeTitle;
        Object page=QueueSession265.displayed().page.get();if(page instanceof SavedTabs227.Tab){
            SavedTabs227.Tab tab=(SavedTabs227.Tab)page;VideoTabHistory248.Entry item=tab.videoHistory248==null?null:tab.videoHistory248.current();
            if(item!=null&&v.equals(item.videoId))return item.title;}
        return v;
    }
    static String thumb(Object o,String v){SessionOrder265.Item r=row(o,v);if(r==null)return "";
        String t=QueueMetadata265.thumb(r.row);if(t!=null&&!t.isEmpty())return t;
        QueueMetadata265.Cached data=QueueMetadata265.cached(v);return data==null?"":data.meta.thumb;
    }
    static boolean open(Activity a,String id,String title,long ms){
        if(a==null||a.isFinishing()||a.isDestroyed()||!VideoTabHistory248.isVideoId(id)||ms<0||ms>Integer.MAX_VALUE)return false;
        cancel();
        try{
            MultiTabs227.Host h=(MultiTabs227.Host)MultiTabs227.HOSTS.get(a);
            if(h!=null&&MultiTabs227.enabled()){
                SavedTabs227 tabs=MultiTabs227.data();SavedTabs227.Tab match=null;
                for(Object item:tabs.tabs){SavedTabs227.Tab t=(SavedTabs227.Tab)item;
                    if(!VideoTabPersistence248.valid(t)||t.videoHistory248==null)continue;
                    VideoTabHistory248.Entry en=t.videoHistory248.current();if(en!=null&&en.page==0&&id.equals(en.videoId)){
                        match=t;if(t.id.equals(tabs.selected))break;
                    }}
                if(match!=null){
                    String source=tabs.selected;int before=h.generation;Ticket t=new Ticket(h,match,id,ms,source);ticket=t;
                    h.select(match.id);t.generation=h.generation;t.arming=false;
                    // Cold selection commits tabs.selected only during install(), not at tap time.
                    if(!match.id.equals(tabs.selected)&&before==h.generation){cancel();return false;}
                    // Reused active/parked tabs may already be ready. A cold restore completes on a
                    // queue bind/ready callback, and never seeks a different tab/video or later visit.
                    if(!consume()&&ticket==t)MAIN.postDelayed(t,30000L);
                    return true;
                }
            }
            Intent target=new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.nicovideo.jp/watch/"+id))
              .setClassName(a.getPackageName(),"com.sauzask.nicoid.NicoidVideoActivity")
              .putExtra("title",title==null?"":title).putExtra("playposition",(int)ms);
            VideoTabInlineController248.startFromList(a,target);return true;
        }catch(RuntimeException e){cancel();return false;}
    }
    private static final class Ticket implements Runnable{
        final WeakReference<MultiTabs227.Host> host;final WeakReference<SavedTabs227.Tab> tab;final String id,source;int generation;boolean arming=true;WeakReference<Object> mounted;final long ms;
        Ticket(MultiTabs227.Host h,SavedTabs227.Tab t,String id,long ms,String source){this.source=source;host=new WeakReference<>(h);tab=new WeakReference<>(t);generation=h.generation;this.id=id;this.ms=ms;}
        boolean belongs(){MultiTabs227.Host h=host.get();SavedTabs227.Tab t=tab.get();
            return h!=null&&t!=null&&!h.a.isFinishing()&&!h.a.isDestroyed()&&h.generation==generation&&MultiTabs227.data().find(t.id)==t
                &&(t.id.equals(MultiTabs227.data().selected)||java.util.Objects.equals(source,MultiTabs227.data().selected))
                &&t.videoHistory248!=null&&t.videoHistory248.current()!=null&&id.equals(t.videoHistory248.current().videoId)&&t.videoHistory248.current().page==0;}
        public void run(){if(ticket!=this)return;boolean active=belongs();cancel();if(active){
            MultiTabs227.Host h=host.get();if(h==null)return;Activity a=h.a;Toast.makeText(a,PanelUi.tr(a,"再生位置に移動できませんでした","Could not jump to this position","無法移至播放位置"),Toast.LENGTH_SHORT).show();}}
    }
    static void cancel(){Ticket old=ticket;ticket=null;if(old!=null)MAIN.removeCallbacks(old);}
    static void mounted(MultiTabs227.Host host,Object fragment){Ticket t=ticket;
        if(t==null||host==null||fragment==null||host!=t.host.get()||t.tab.get()==null||!t.tab.get().id.equals(host.currentId))return;
        t.mounted=new WeakReference<>(fragment);if(!t.arming)consume();}
    static boolean consume(){Ticket t=ticket;if(t==null||t.arming)return false;if(!t.belongs()){cancel();return false;}
        SavedTabs227.Tab target=t.tab.get();
        if(target==null||!target.id.equals(MultiTabs227.data().selected))return false;
        QueueSession265.State s=QueueSession265.displayed();Media3VideoPlayer e=null;
        if(s!=null&&s.page.get()==target)e=engine(owner(s.owner.get(),t.id));
        // A parked paused engine can be remounted without emitting another queue/READY event.
        // Accept it only when the controller itself confirms the foreground tab and fragment.
        Object f=t.mounted==null?null:t.mounted.get();MultiTabs227.Host host=t.host.get();
        if(e==null&&f!=null&&host!=null&&!TabKeepD7.retired(f)&&VideoTabInlineController248.ownerD5(host.a,f)==target
                &&t.id.equals(HistoryRules.id(String.valueOf(QueueSession265.field(f,"b0"))))){
            Media3VideoPlayer mounted=VideoTabInlineController248.engineD7(QueueSession265.field(f,"a0"));
            if(mounted!=null&&!mounted.isBindingRetainedView()&&mounted.readyForTab248()
                &&(s==null||s.engine.get()!=mounted||owner(f,t.id)!=null))e=mounted;}
        if(e==null)return false;
        if(t.ms>e.getDuration()){t.run();return true;}cancel();e.seekTo(t.ms);return true;
    }
    static void bound(QueueSession265.State s){BookMarkers268.bound(s);
        if(ticket!=null&&!consume()){final Ticket t=ticket;if(t!=null)MAIN.post(()->{if(ticket==t)consume();});}}
    static void state(Object e,int playback){BookMarkers268.state(e,playback);
        if(ticket!=null&&playback==3){QueueSession265.State s=QueueSession265.displayed();if(s!=null&&s.engine.get()==e)consume();}}
    static void released(Object e){BookMarkers268.release(e);}
}
