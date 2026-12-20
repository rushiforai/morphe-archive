package app.template.extension;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import java.io.*;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;

/** Separate small persistent files, no changes to the original Cinemana cache. */
public final class DownloadArtwork65 {
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    private static final ThreadPoolExecutor IO=new ThreadPoolExecutor(1,1,30,TimeUnit.SECONDS,new ArrayBlockingQueue<>(96));
    private static final Set<String> RUNNING=Collections.synchronizedSet(new HashSet<>());
    private static final Map<String,Long> MISSES=new ConcurrentHashMap<>();
    private static final Map<String,Bitmap> MEM=new LinkedHashMap<String,Bitmap>(32,.75f,true){
        protected boolean removeEldestEntry(Map.Entry<String,Bitmap> e){return size()>32;}
    };
    private static final Map<String,List<WeakReference<Downloads65.Artwork>>> WAITERS=new HashMap<>();
    private DownloadArtwork65(){}
    private static void rememberMiss(String key){
        if(MISSES.size()>=512)MISSES.clear();
        MISSES.put(key,System.currentTimeMillis()+300000);
    }
    private static String get(Object o,String n){return TmdbImages.field(o,n);}
    private static int number(Object o,String n){return TmdbImages.number(get(o,n));}
    private static String key(String id){try{byte[] hash=MessageDigest.getInstance("SHA-256").digest(id.getBytes("UTF-8"));StringBuilder b=new StringBuilder();for(byte x:hash)b.append(String.format(Locale.ROOT,"%02x",x&255));return b.toString();}catch(Exception e){return "";}}
    // Native download registration gives the exact episode metadata, before the page goes away.
    public static void capture(Object owner,Object model){try{
        if(!"2".equals(get(model,"kind")))return;
        Field f=owner.getClass().getDeclaredField("b");f.setAccessible(true);Context c=((Context)f.get(owner)).getApplicationContext();
        if(c.getResources().getConfiguration().smallestScreenWidthDp<600)return;
        String id=get(model,"nb");int s=number(model,"season"),e=number(model,"episodeNummer");
        TmdbImages.Media media=new TmdbImages.Media(model);String k=key(id);
        if(!id.isEmpty()&&!k.isEmpty()&&e>0)load(c,k,media,s,e,null);
    }catch(Throwable e){Downloads65.log("art capture "+e.getClass().getSimpleName());}}
    static void bind(Downloads65.Artwork a,Object record){
        String id=get(record,"id"),k="2".equals(get(record,"kind"))&&!id.isEmpty()?key(id):"";
        if(!k.equals(a.key)){a.key=k;a.setPicture(null);}
        if(k.isEmpty())return;
        Bitmap b; synchronized(MEM){b=MEM.get(k);}if(b!=null){a.setPicture(b);return;}
        if(a.picture!=null)return;
        load(a.getContext().getApplicationContext(),k,new TmdbImages.Media(record),number(record,"season"),number(record,"episodeNumber"),a);
    }
    private static void load(Context c,String k,TmdbImages.Media media,int season,int episode,Downloads65.Artwork a){
        Long miss=MISSES.get(k);if(miss!=null&&miss>System.currentTimeMillis())return;
        synchronized(WAITERS){
            if(a!=null){List<WeakReference<Downloads65.Artwork>> q=WAITERS.get(k);if(q==null){q=new ArrayList<>();WAITERS.put(k,q);}boolean found=false;for(WeakReference<Downloads65.Artwork> ref:q)if(ref.get()==a)found=true;if(!found)q.add(new WeakReference<>(a));}
            if(!RUNNING.add(k))return;
        }
        try{IO.execute(()->{Bitmap b=null;try{
            File dir=new File(c.getFilesDir(),"morphe_download_art65");if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("mkdir");
            File file=new File(dir,k+".jpg");
            if(file.isFile())b=BitmapFactory.decodeFile(file.getPath());
            if(b==null&&episode>0){
                byte[] data=TmdbImages.downloadStill65(c,media,season,episode);
                if(data!=null){
                    Bitmap src=BitmapFactory.decodeByteArray(data,0,data.length);
                    if(src!=null){int w=Math.min(src.getWidth(),300),h=Math.max(1,Math.round(src.getHeight()*(w/(float)src.getWidth())));
                        Bitmap small=Bitmap.createScaledBitmap(src,w,h,true);
                        ByteArrayOutputStream out=new ByteArrayOutputStream();for(int quality=72;quality>=30;quality-=14){out.reset();small.compress(Bitmap.CompressFormat.JPEG,quality,out);if(out.size()<=48*1024)break;}
                        if(out.size()>0&&out.size()<=48*1024){File tmp=new File(dir,k+".part");try(FileOutputStream stream=new FileOutputStream(tmp)){out.writeTo(stream);}if(tmp.renameTo(file)){b=small;trim(dir);}else tmp.delete();}
                    }
                }
            }
            if(b!=null){synchronized(MEM){MEM.put(k,b);}MISSES.remove(k);}
            else rememberMiss(k);
        }catch(Throwable e){rememberMiss(k);Downloads65.log("art fallback "+e.getClass().getSimpleName());}
        finally{deliver(k,b);}
        });}catch(RejectedExecutionException e){deliver(k,null);}
    }
    private static void deliver(String k,Bitmap b){List<WeakReference<Downloads65.Artwork>> list;synchronized(WAITERS){RUNNING.remove(k);list=WAITERS.remove(k);}if(list!=null&&b!=null)MAIN.post(()->{for(WeakReference<Downloads65.Artwork> ref:list){Downloads65.Artwork a=ref.get();if(a!=null&&k.equals(a.key))a.setPicture(b);}});}
    private static void trim(File dir){
        File[] files=dir.listFiles((d,n)->n.endsWith(".jpg"));if(files==null)return;long total=0;for(File f:files)total+=f.length();
        if(total<=64L*1024*1024)return;Arrays.sort(files,Comparator.comparingLong(File::lastModified));for(File f:files){long n=f.length();if(f.delete())total-=n;if(total<=60L*1024*1024)break;}
    }
}
