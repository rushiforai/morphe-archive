package e.e.a;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.view.View;
import com.sauzask.nicoid.NicoidDownloadCache;
import java.io.File;
import java.lang.ref.WeakReference;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/** A presentation-only, one-shot capability follows the actual cache worker, never a video-ID match. */
public final class CacheResult265 {
    private static final String NONCE="nicoid_cache_motion265";
    private static final long TTL=2L*60*60*1000;
    private static final int LIMIT=64, FILE_LIMIT=32768;
    private static final Object LOCK=new Object();
    private static final LinkedHashMap<String,Pending> pending=new LinkedHashMap<>();
    private static final WeakHashMap<View,MenuOutcome265.Ticket> latest=new WeakHashMap<>();
    private static final WeakHashMap<MenuOutcome265.Ticket,Boolean> claimed=new WeakHashMap<>();
    private static final ThreadLocal<Op> dispatch=new ThreadLocal<>(), worker=new ThreadLocal<>();
    private static Op active;
    private CacheResult265(){}
    private static final class Pending {
        final MenuOutcome265.Ticket ticket;
        final long time=SystemClock.elapsedRealtime();
        Pending(MenuOutcome265.Ticket ticket){this.ticket=ticket;}
    }
    private static final class Op {
        final MenuOutcome265.Ticket ticket;
        final WeakReference<NicoidDownloadCache> service;
        final WeakReference<Intent> intent;
        WeakReference<Object> owner;
        boolean dispatched,metadata,running,retired,packIndex,packCommitted,verified,packed,mp4Response;
        File marker,mp4,archive;
        String root;
        long bytes,archiveSize,mp4Expected;
        List<?> created;
        Op(Pending p,NicoidDownloadCache s,Intent i){ticket=p.ticket;service=new WeakReference<>(s);intent=new WeakReference<>(i);}
    }
    private static String eligible(Context ctx,Intent i){
        if(ctx==null||i==null||!i.getBooleanExtra("cache",true)||i.getBooleanExtra("isstop",false)
                ||i.hasExtra("nicoid_mp4_job115"))return null;
        ComponentName c=i.getComponent();
        if(c==null||!ctx.getPackageName().equals(c.getPackageName())
                ||!NicoidDownloadCache.class.getName().equals(c.getClassName()))return null;
        String id=i.getStringExtra("id");
        return id!=null&&id.length()<=32&&VideoTabHistory248.isVideoId(id)&&id.equals(HistoryRules.id(id))?id:null;
    }
    private static boolean generation(MenuOutcome265.Ticket t,Context ctx){
        return t.generation==SessionCookies194.generation314(ctx);
    }
    private static View source(MenuOutcome265.Ticket t){Object v=t.source.get();return v instanceof View?(View)v:null;}
    private static boolean latest(MenuOutcome265.Ticket t){
        View v=source(t);return v!=null&&latest.get(v)==t;
    }
    private static void prune(long now){
        Iterator<Pending> it=pending.values().iterator();
        while(it.hasNext()){
            Pending p=it.next();
            if(now-p.time>TTL||!latest(p.ticket))it.remove();
        }
        while(pending.size()>=LIMIT){Iterator<String> keys=pending.keySet().iterator();keys.next();keys.remove();}
    }
    /** Runs only immediately before the native positive-confirm service dispatch. */
    public static void mark(Context ctx,Intent i){
        try{
            String id=eligible(ctx,i);
            if(id==null||i.hasExtra(NONCE))return;
            MenuOutcome265.Ticket t=ResultMotion265.takeCache(ctx,id);
            if(t==null)return;
            View v=source(t);if(v==null||!v.isAttachedToWindow())return;
            String nonce=UUID.randomUUID().toString();
            synchronized(LOCK){
                if(claimed.put(t,Boolean.TRUE)!=null)return;
                latest.put(v,t);prune(SystemClock.elapsedRealtime());
                i.putExtra(NONCE,nonce);pending.put(nonce,new Pending(t));
            }
        }catch(RuntimeException ignored){}
    }
    /** One slot corresponds to the actual native serial service admission, including untracked jobs. */
    public static void admit(NicoidDownloadCache s,Intent i){
        synchronized(LOCK){
            active=null;
            try{
                String id=eligible(s,i),nonce=i==null?null:i.getStringExtra(NONCE);
                if(nonce==null)return;
                i.removeExtra(NONCE);
                Pending p=pending.remove(nonce);
                if(p!=null&&id!=null&&id.equals(p.ticket.id)&&latest(p.ticket)
                        &&SystemClock.elapsedRealtime()-p.time<=TTL&&generation(p.ticket,s))active=new Op(p,s,i);
            }catch(RuntimeException ignored){}
        }
    }
    /** Cancelling work suppresses all noncommitted operation tickets; no effect on actual cancellation. */
    public static void cancel(){
        synchronized(LOCK){active=null;pending.clear();}
    }
    public static void cancelExplicit(){synchronized(LOCK){active=null;pending.clear();latest.clear();}}
    private static boolean live(Op o,NicoidDownloadCache s){
        return o!=null&&active==o&&!o.retired&&o.service.get()==s&&s.g
                &&o.ticket.id.equals(NicoidDownloadCache.t)&&NicoidDownloadCache.v
                &&CacheControl110.active(s)&&latest(o.ticket);
    }
    private static Op takeDispatch(NicoidDownloadCache s,Intent i){
        synchronized(LOCK){
            Op o=active;
            if(!live(o,s)||o.dispatched||o.intent.get()!=i)return null;
            o.dispatched=true;return o;
        }
    }
    public static void beginDispatch(NicoidDownloadCache s,Intent i){
        Op o=null;try{o=takeDispatch(s,i);}catch(RuntimeException ignored){}
        if(o==null)dispatch.remove();else dispatch.set(o);
    }
    public static void endDispatch(){dispatch.remove();}
    public static void bind(Object owner,NicoidDownloadCache s,boolean metadata){
        try{synchronized(LOCK){
            Op o=dispatch.get();
            if(owner!=null&&live(o,s)&&o.owner==null){
                o.owner=new WeakReference<>(owner);o.metadata=metadata;
            }
        }}catch(RuntimeException ignored){}
    }
    public static void transfer(Object owner,Object previous){
        try{synchronized(LOCK){
            Op o=active;
            if(o!=null&&o.metadata&&o.owner!=null&&o.owner.get()==previous&&!o.running&&owner!=null){
                NicoidDownloadCache s=o.service.get();
                if(s!=null&&live(o,s)){o.owner=new WeakReference<>(owner);o.metadata=false;}
            }
        }}catch(RuntimeException ignored){}
    }
    private static boolean notCancelled(){
        try{CacheControl110.check();return !Thread.currentThread().isInterrupted();}
        catch(Exception ignored){return false;}
    }
    private static Op takeWorker(Object owner,NicoidDownloadCache s){
        synchronized(LOCK){
            Op o=active;
            if(!live(o,s)||o.metadata||o.running||o.owner==null||o.owner.get()!=owner
                    ||!generation(o.ticket,s)||!notCancelled())return null;
            o.running=true;return o;
        }
    }
    /** The exact native worker's existing synchronous call, with all arguments and failures unchanged. */
    public static void download(Object owner,NicoidDownloadCache s,String url,String cookie){
        Op o=null;try{o=takeWorker(owner,s);}catch(RuntimeException ignored){}
        Op old=worker.get();if(o==null)worker.remove();else worker.set(o);
        try{
            s.a(url,cookie);
            if(o!=null)try{complete(o,s);}catch(RuntimeException ignored){}
        }finally{
            if(o!=null)synchronized(LOCK){o.retired=true;o.created=null;o.marker=null;o.mp4=null;o.archive=null;if(active==o)active=null;}
            if(old==null)worker.remove();else worker.set(old);
        }
    }
    private static boolean validStage(Op o){
        if(o==null||!o.running||o.retired)return false;
        synchronized(LOCK){NicoidDownloadCache s=o.service.get();return s!=null&&live(o,s)&&notCancelled();}
    }
    private static boolean identity(File f,String root,String name){
        return f!=null&&name.equals(f.getName())&&f.getParent()!=null&&root.equals(new File(f.getParent()).getAbsolutePath());
    }
    private static boolean file(File f){return f!=null&&f.isFile()&&f.length()>0;}
    private static boolean expected(Op o,File f){
        if(f==null||o.root==null||f.getName().endsWith(".partial"))return false;
        String n=f.getName();
        return identity(f,o.root,n)&&(n.equals(o.ticket.id+".m3u8")||n.startsWith(o.ticket.id+"_asset_"));
    }
    /** Only after the NEW HLS marker is closed. Early reuse does not reach this site. */
    public static void hlsWritten(File marker,long bytes,List<?> created){
        try{
            Op o=worker.get();if(!validStage(o)||bytes<65536||created==null||created.size()>FILE_LIMIT
                    ||marker==null||!(o.ticket.id+".mp4").equals(marker.getName())
                    ||marker.getParent()==null||!file(marker))return;
            o.marker=marker;o.root=new File(marker.getParent()).getAbsolutePath();o.bytes=bytes;o.created=created;
        }catch(RuntimeException ignored){}
    }
    /** Reuses the already-read authoritative archive index before native rename, not a new file scan. */
    public static void packIndex(Map<?,?> index){
        try{
            Op o=worker.get();if(!validStage(o)||o.created==null||index==null)return;
            boolean main=false;long assets=0;
            for(Object value:o.created){
                if(!(value instanceof File))return;
                File f=(File)value;
                if(f.getName().endsWith(".partial"))continue;
                if(!expected(o,f))return;
                Object entry=index.get(f.getName());
                if(!(entry instanceof CachePackIndex.Entry)||((CachePackIndex.Entry)entry).size<=0)return;
                long size=((CachePackIndex.Entry)entry).size;
                if(f.getName().equals(o.ticket.id+".m3u8"))main=true;
                else{if(size>Long.MAX_VALUE-assets)return;assets+=size;}
            }
            o.packIndex=main&&assets>=o.bytes;
        }catch(RuntimeException ignored){}
    }
    /** Native pack rename + normal verified commit only. Native exception/no-op paths do not reach it. */
    public static void packCommitted(String root,String id,long bytes){
        try{
            Op o=worker.get();
            if(validStage(o)&&o.packIndex&&id.equals(o.ticket.id)&&sameRoot(o,root,bytes)){
                File archive=new CacheFile(root,id+".ncache");
                if(archive.isFile()&&(o.archiveSize=archive.length())>0){o.archive=archive;o.packCommitted=true;}
            }
        }catch(RuntimeException ignored){}
    }
    private static boolean sameRoot(Op o,String root,long bytes){
        return o.root!=null&&root!=null&&o.root.equals(new File(root).getAbsolutePath())&&o.bytes==bytes;
    }
    /** Fresh loose stores: prove every created final resource remains present; never infer from bytes alone. */
    private static boolean loose(Op o){
        boolean main=false;long assets=0;
        for(Object value:o.created){
            if(!(value instanceof File))return false;
            File f=(File)value;
            if(f.getName().endsWith(".partial"))continue;
            if(!expected(o,f)||!f.isFile())return false;
            long size=f.length();if(size<=0)return false;
            if(f.getName().equals(o.ticket.id+".m3u8"))main=true;
            else{if(size>Long.MAX_VALUE-assets)return false;assets+=size;}
        }
        return main&&assets>=o.bytes;
    }
    public static void hlsDone(String root,String id,long bytes){
        try{
            Op o=worker.get();
            if(!validStage(o)||o.created==null||!o.ticket.id.equals(id)||!sameRoot(o,root,bytes)||!file(o.marker))return;
            o.packed=CacheFolders.virtual(new File(root));o.verified=!o.packed||o.packCommitted;
            if(o.packed)o.created=null;
        }catch(RuntimeException ignored){}
    }
    public static boolean tracked(){return worker.get()!=null;}
    /** Presentation gate on the actual existing response; does not read media or change transport. */
    public static void mp4Response(int code,String type,String range,long resume){
        try{
            Op o=worker.get();if(!validStage(o))return;
            o.mp4Response=false;o.mp4Expected=0;
            if(type==null||resume<0)return;
            int semi=type.indexOf(';');
            String media=(semi<0?type:type.substring(0,semi)).trim().toLowerCase(Locale.ROOT);
            if(!(media.startsWith("video/")||media.startsWith("audio/")||media.equals("application/mp4")
                    ||media.equals("application/octet-stream")||media.equals("binary/octet-stream")))return;
            if(code==200){if(resume==0)o.mp4Response=true;return;}
            if(code!=206||range==null)return;
            String r=range.trim();
            if(!r.startsWith("bytes "))return;
            int dash=r.indexOf('-',6),slash=r.indexOf('/',dash+1);
            if(dash<0||slash<=dash+1)return;
            long start=Long.parseLong(r.substring(6,dash)),end=Long.parseLong(r.substring(dash+1,slash)),total=Long.parseLong(r.substring(slash+1));
            if(start==resume&&total>resume&&end==total-1){o.mp4Response=true;o.mp4Expected=total;}
        }catch(RuntimeException ignored){}
    }
    /** Native actual final rename result, never global progress or an already-existing file. */
    public static void mp4Renamed(NicoidDownloadCache s,File f,boolean renamed,long bytes){
        try{
            Op o=worker.get();if(!renamed||bytes<=0||!validStage(o)||!o.mp4Response||(o.mp4Expected!=0&&bytes!=o.mp4Expected)||o.service.get()!=s
                    ||f==null||!(o.ticket.id+".mp4").equals(f.getName())||!f.isFile()||f.length()!=bytes)return;
            o.mp4=f;o.bytes=bytes;o.verified=true;
        }catch(RuntimeException ignored){}
    }
    public static void failed(){Op o=worker.get();if(o!=null)o.verified=false;}
    private static void complete(Op o,NicoidDownloadCache s){
        if(!o.verified||!notCancelled()||!generation(o.ticket,s))return;
        if(o.mp4!=null){if(!o.mp4.isFile()||o.mp4.length()!=o.bytes)return;}
        else{
            if(!file(o.marker))return;
            if(o.packed){if(o.archive==null||!o.archive.isFile()||o.archive.length()!=o.archiveSize)return;}
            else if(o.created==null||!loose(o))return;
        }
        synchronized(LOCK){
            if(!live(o,s)||!notCancelled())return;
            o.retired=true;active=null;
        }
        View v=source(o.ticket);if(v==null)return;
        MenuOutcome265.Ticket t=o.ticket;
        v.post(()->{
            synchronized(LOCK){
                if(!latest(t))return;
                latest.remove(t.source.get());
            }
            // Existing exact fragment/binding/epoch/account/reduced-motion gate.
            MenuOutcome265.success(t);
        });
    }
}
