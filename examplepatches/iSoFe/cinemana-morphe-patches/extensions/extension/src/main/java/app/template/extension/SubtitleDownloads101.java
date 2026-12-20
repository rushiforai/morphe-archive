package app.template.extension;

import android.content.Context;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

/** Hooks only native download-loop input and completion notification creation.
 * Never modifies the VideoModel, native subtitle DB, playback or file paths. */
public final class SubtitleDownloads101 {
    private static final String SUBTITLE="com.shabakaty.cinemana.domain.models.local.Subtitle";
    private static final Map<String,Stamp> TASKS=new LinkedHashMap<String,Stamp>(32,.75f,true){
        @Override protected boolean removeEldestEntry(Map.Entry<String,Stamp> e){return size()>512;}
    };
    private static final class Stamp {
        final String title,url;
        Stamp(String t,String u){title=t;url=u;}
    }
    private SubtitleDownloads101(){}
    private static Object field(Object o,String name)throws Exception{
        for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{
            Field f=c.getDeclaredField(name);f.setAccessible(true);return f.get(o);
        }catch(NoSuchFieldException ignored){}
        throw new NoSuchFieldException(name);
    }
    private static String str(Object o,String name)throws Exception{
        Object v=field(o,name);return v instanceof String?(String)v:"";
    }
    private static Object invoke(Object o,String name)throws Exception{
        for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{
            Method m=c.getDeclaredMethod(name);m.setAccessible(true);return m.invoke(o);
        }catch(NoSuchMethodException ignored){}
        throw new NoSuchMethodException(name);
    }
    public static List<?> filter(Object scope,List<?> original){
        if(original==null||original.isEmpty())return original;
        try{
            Context c=SeasonDownload.headlessContext(scope);
            if(c==null){Object ctx=invoke(scope,"f");if(ctx instanceof Context)c=(Context)ctx;}
            if(c==null)return original;
            int mode=Preferences84.get(c,Preferences84.Option.DOWNLOAD_SUBTITLE_LANGUAGE);
            List<Object> selected=new ArrayList<>();
            Object model=field(scope,"r");
            String title=String.valueOf(invoke(model,"d"));
            int res=c.getResources().getIdentifier("subtitle_for_txt","string",c.getPackageName());
            for(Object row:original){
                if(row==null||!row.getClass().getName().equals(SUBTITLE))return original;
                String type=str(row,"type"),name=str(row,"name");
                if(!DownloadPolicy101.allow(mode,type,name))continue;
                selected.add(row);
                String id=str(row,"id"),url=str(row,"file");
                // Native m() downloads nonblank VTT only. Track precisely that
                // original ID, formatted title and URL for notification identity.
                if(res!=0&&"vtt".equals(str(row,"extention"))&&!id.isEmpty()&&!url.trim().isEmpty()){
                    String label=c.getString(res,name,title);
                    synchronized(TASKS){TASKS.put(id,new Stamp(label,url));}
                }
            }
            return mode==DownloadPolicy101.ALL?original:selected;
        }catch(Throwable ignored){return original;}
    }
    public static boolean suppressCompletion(Object coroutine,Object record){
        try{
            if(record==null||!record.getClass().getName().equals("com.shabakaty.downloader.pw0"))return false;
            Object owner=field(coroutine,"w");
            Object raw=field(owner,"b");
            if(!(raw instanceof Context))return false;
            Context c=(Context)raw;
            if(Preferences84.enabled(c,Preferences84.Option.SUBTITLE_NOTIFICATIONS))return false;
            String id=str(record,"s"),title=str(record,"u"),url=str(record,"v"),path=str(record,"x");
            if(id.isEmpty()||title.isEmpty())return false;
            synchronized(TASKS){
                Stamp s=TASKS.get(id);
                if(s!=null&&s.title.equals(title)&&s.url.equals(url)&&!url.isEmpty())return true;
            }
            // In a new process the native, unlocalized subtitle_for_txt
            // format and an actual subtitle extension jointly prove type.
            if(title.contains(" subtitle for ")&&(DownloadPolicy101.subtitlePath(path)||DownloadPolicy101.subtitlePath(url)))return true;
        }catch(Throwable ignored){}
        return false; // fail open, never suppress an unverified video notification
    }
}
