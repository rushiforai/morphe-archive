package app.template.extension;

import android.content.Context;
import android.media.MediaMetadataRetriever;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;
import android.view.View;
import java.io.File;
import java.io.FileInputStream;
import java.lang.ref.WeakReference;
import java.util.*;
import java.util.concurrent.*;

/** Read only the downloaded local video, never a remote URL or the original cache. */
final class DownloadDuration67 {
    private static final int TOKEN=0x7e670002;
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    private static final ThreadPoolExecutor IO=new ThreadPoolExecutor(1,1,30,TimeUnit.SECONDS,new ArrayBlockingQueue<>(64));
    private static final Map<String,DurationEntry> CACHE=new LinkedHashMap<String,DurationEntry>(64,.75f,true){
        @Override protected boolean removeEldestEntry(Map.Entry<String,DownloadDuration67.DurationEntry> e){return size()>512;}
    };
    private static final Map<String,List<WeakReference<TextView>>> WAITERS=new HashMap<>();
    private static final class DurationEntry {
        final String duration;final long expires;
        DurationEntry(String d){duration=d;expires=System.currentTimeMillis()+(d.isEmpty()?30000L:900000L);}
    }
    private static final class Binding {
        final String key,prefix;
        Binding(String k,String p){key=k;prefix=p;}
    }
    private DownloadDuration67(){}
    static String format(long millis){
        if(millis<=0)return "";
        long minutes=Math.max(1,millis/60000),h=minutes/60,m=minutes%60;
        return h==0?m+"m":h+"h"+(m==0?"":" "+m+"m");
    }
    static String line(String prefix,String duration){
        return prefix.isEmpty()?duration:duration.isEmpty()?prefix:prefix+"  •  "+duration;
    }
    static void clear(TextView v){v.setTag(TOKEN,null);}
    private static void show(TextView v,Binding b,String duration){
        String text=line(b.prefix,duration);
        // Keep the season/episode first even with an Arabic layout direction.
        if(!text.isEmpty()){
            if(v.getTextDirection()==View.TEXT_DIRECTION_RTL){
                // RTL paragraph, each Latin token isolated in its own LTR run.
                text="\u200f"+(b.prefix.isEmpty()?"":("\u202a"+b.prefix+"\u202c"+(duration.isEmpty()?"":"  •  ")))+
                    (duration.isEmpty()?"":"\u202a"+duration+"\u202c")+"\u200f";
            }else text="\u200e"+text+"\u200e";
        }
        if(!text.contentEquals(v.getText()))v.setText(text);
        v.setVisibility(text.isEmpty()?View.GONE:View.VISIBLE);
    }
    static void bind(TextView v,String prefix,String id,String path,int size){
        String key=id+"\n"+path+"\n"+size;
        Binding b=new Binding(key,prefix);v.setTag(TOKEN,b);
        DurationEntry cached=CACHE.get(key);
        if(cached!=null&&cached.expires>System.currentTimeMillis()){show(v,b,cached.duration);return;}
        show(v,b,"");
        if(path.isEmpty())return;
        List<WeakReference<TextView>> waiting=WAITERS.get(key);
        if(waiting!=null){
            for(Iterator<WeakReference<TextView>> it=waiting.iterator();it.hasNext();){
                TextView w=it.next().get();if(w==v)return;if(w==null)it.remove();
            }
            waiting.add(new WeakReference<>(v));return;
        }
        waiting=new ArrayList<>();waiting.add(new WeakReference<>(v));WAITERS.put(key,waiting);
        Context c=v.getContext().getApplicationContext();
        try{IO.execute(()->{
            String result="";
            try{result=read(c,path);}catch(Throwable e){Downloads65.log("Stage67 duration "+e.getClass().getSimpleName());}
            final String value=result;
            MAIN.post(()->finish(key,value));
        });}catch(RejectedExecutionException e){WAITERS.remove(key);}
    }
    private static void finish(String key,String duration){
        CACHE.put(key,new DurationEntry(duration));
        List<WeakReference<TextView>> views=WAITERS.remove(key);if(views==null)return;
        for(WeakReference<TextView> ref:views){
            TextView v=ref.get();if(v==null)continue;
            Object token=v.getTag(TOKEN);
            if(token instanceof Binding&&key.equals(((Binding)token).key))show(v,(Binding)token,duration);
        }
    }
    private static String read(Context c,String path)throws Exception{
        File file=new File(path);
        // Exactly the fallback implemented by CinemanaDownloadItem.b in APK 5.3.3.
        if(!file.isFile())file=new File(c.getFilesDir().getAbsolutePath()+"/downloads/"+path);
        if(!file.isFile()||file.length()==0)return "";
        MediaMetadataRetriever retriever=new MediaMetadataRetriever();
        try(FileInputStream input=new FileInputStream(file)){
            retriever.setDataSource(input.getFD());
            String value=retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            return value==null?"":format(Long.parseLong(value));
        }finally{try{retriever.release();}catch(Throwable ignored){}}
    }
}
