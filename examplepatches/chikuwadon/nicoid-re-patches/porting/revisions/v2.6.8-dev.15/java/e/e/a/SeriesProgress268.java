package e.e.a;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.util.JsonReader;
import android.util.JsonToken;
import android.preference.PreferenceManager;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;

/** Manual series shelf and completion decisions. No playback log, timer or background network. */
final class SeriesProgress268 {
    static final String SAVED="nicoid_series_saved_268", MARKS="nicoid_series_marks_268";
    static final int UNSEEN=0, IN_PROGRESS=1, DONE=2, SIZE=20;
    private static final int MAX=16*1024*1024;
    private static final ExecutorService WRITE=new ThreadPoolExecutor(0,1,10,TimeUnit.SECONDS,new LinkedBlockingQueue<Runnable>());
    static final class Saved {
        final String id,title,thumb; final long added;
        Saved(String i,String t,String u,long a){id=i;title=t;thumb=u;added=a;}
    }
    /** Entries returned by the official endpoint, in response order, including inaccessible slots. */
    static final class Ep {
        final String id,title,thumb; final boolean available; final JSONObject video;
        Ep(String i,String t,String u,boolean ok,JSONObject v){id=i;title=t;thumb=u;available=ok;video=v;}
    }
    static final class Catalog {
        final String id,title,thumb; volatile String owner=""; final long scope,time; final int page,total; final boolean completeList;
        final List<Ep> episodes;
        Catalog(String i,String t,String u,long g,int p,int n,boolean f,List<Ep> e){id=i;title=t;thumb=u;scope=g;page=p;total=n;completeList=f;episodes=Collections.unmodifiableList(e);time=SystemClock.elapsedRealtime();}
    }
    static final class Row {
        final String id,title,thumb;final long position,duration;final int state;final boolean available;final JSONObject video;
        Row(Ep e,int s,long p,long d){id=e.id;title=e.title;thumb=e.thumb;available=e.available;video=e.video;state=s;position=p;duration=d;}
    }
    static final class ViewState {
        final List<Row> rows;final int total,done,first,next;final boolean completeList;final long lastViewed;
        ViewState(List<Row> r,int n,int d,int f,int nx,boolean all,long time){rows=Collections.unmodifiableList(r);total=n;done=d;first=f;next=nx;completeList=all;lastViewed=time;}
    }
    private static boolean sid(String s){return digits(s,0)&&s.charAt(0)!='0';}
    private static boolean digits(String s,int a){if(s==null||s.length()<=a||s.length()-a>20)return false;for(int i=a;i<s.length();i++){char c=s.charAt(i);if(c<'0'||c>'9')return false;}return true;}
    private static boolean vid(String s){return s!=null&&(digits(s,0)||((s.startsWith("sm")||s.startsWith("so")||s.startsWith("nm")||s.startsWith("ss"))&&digits(s,2)));}
    private static String str(JSONObject j,String k){Object v=j==null?null:j.opt(k);return v instanceof String?(String)v:"";}
    private static void check(boolean b)throws IOException{if(!b)throw new IOException("Invalid local series data");}
    private static String artwork(String s){if(s==null||s.length()>2048||!s.startsWith("https://")||s.indexOf('?')>=0||s.indexOf('#')>=0||s.indexOf('@')>=0)return ""; return QueueMetadata265.safeThumb(s);}
    private static String name(String s){return s==null?"":s.length()>1024?s.substring(0,Character.isHighSurrogate(s.charAt(1023))?1023:1024):s;}
    private static String saneString(Object v,int max)throws IOException{return Bookmarks268.text(v,max);}
    static boolean isBackupKey(String k){return SAVED.equals(k)||MARKS.equals(k);}
    private static SharedPreferences prefs(Context c){return PreferenceManager.getDefaultSharedPreferences(c);}
    private static String raw(SharedPreferences p,String k)throws IOException{try{return p.getString(k,"[]");}catch(ClassCastException e){throw new IOException("Invalid series preference",e);}}
    private static JsonReader reader(String s)throws IOException{check(s!=null&&s.length()<=MAX);JsonReader r=new JsonReader(new StringReader(s));r.setLenient(false);r.beginArray();return r;}
    private static String string(JsonReader in,int max)throws IOException{check(in.peek()==JsonToken.STRING);return saneString(in.nextString(),max);}
    private static LinkedHashMap<String,Saved> shelves(String s)throws Exception{
        LinkedHashMap<String,Saved> map=new LinkedHashMap<>();
        try(JsonReader in=reader(s)){while(in.hasNext()){in.beginArray();String id=string(in,20),title=string(in,1024),thumb=string(in,2048);
            check(in.peek()==JsonToken.NUMBER);String n=in.nextString();check(digits(n,0));long added=Long.parseLong(n);in.endArray();
            check(sid(id)&&thumb.equals(artwork(thumb))&&map.put(id,new Saved(id,title,thumb,added))==null);}
            in.endArray();check(in.peek()==JsonToken.END_DOCUMENT);}
        return map;
    }
    // 0 manual unseen; 1 manual done; 2 genuine ended. No absolute time, duration or viewing log.
    private static HashMap<String,Integer> marks(String s)throws Exception{
        HashMap<String,Integer> m=new HashMap<>();try(JsonReader in=reader(s)){while(in.hasNext()){String item=string(in,23);check(item.length()>1);int code=item.charAt(0)-'0';
            String id=item.substring(1);check(code>=0&&code<=2&&vid(id)&&m.put(id,code)==null);}in.endArray();check(in.peek()==JsonToken.END_DOCUMENT);}return m;
    }
    static void validateBackup(String key,Object value)throws IOException{
        if(!isBackupKey(key))return;check(value instanceof String);
        try{if(SAVED.equals(key))shelves((String)value);else marks((String)value);}catch(Exception e){throw new IOException("Invalid series backup",e);}
    }
    static List<Saved> saved(Context c){try{return new ArrayList<>(shelves(raw(prefs(c),SAVED)).values());}catch(Exception e){return Collections.emptyList();}}
    static boolean isRegistered(Context c,String id){for(Saved g:saved(c))if(g.id.equals(id))return true;return false;}
    static boolean register(Context c,String id,String title,String thumb){return writeShelf(c,id,title,thumb,false);}
    static boolean unregister(Context c,String id){return writeShelf(c,id,"","",true);}
    private static boolean writeShelf(Context c,String id,String text,String image,boolean remove){
        if(c==null||!sid(id))return false;synchronized(FeatureBackup272.LOCK){try{SharedPreferences p=prefs(c);LinkedHashMap<String,Saved> m=shelves(raw(p,SAVED));Saved old=m.get(id);
            if(remove){if(old==null)return true;m.remove(id);}else{String title=saneString(name(text),1024),thumb=artwork(image);if(old!=null){if(title.isEmpty())title=old.title;if(thumb.isEmpty())thumb=old.thumb;if(title.equals(old.title)&&thumb.equals(old.thumb))return true;}
                m.put(id,new Saved(id,title,thumb,old==null?System.currentTimeMillis():old.added));}
            JSONArray a=new JSONArray();for(Saved x:m.values())a.put(new JSONArray().put(x.id).put(x.title).put(x.thumb).put(x.added));String out=a.toString();check(out.length()<=MAX);
            return p.edit().putString(SAVED,out).commit();}catch(Exception e){return false;}}
    }
    static boolean mark(Context c,String id,boolean done){return set(c,id,done?1:0);}
    private static boolean set(Context c,String id,int kind){
        if(c==null||!vid(id))return false;synchronized(FeatureBackup272.LOCK){try{SharedPreferences p=prefs(c);HashMap<String,Integer> m=marks(raw(p,MARKS));Integer prev=m.get(id);if(prev!=null&&(kind==2||prev==kind))return true;
            m.put(id,kind);JSONArray a=new JSONArray();for(String v:new TreeSet<>(m.keySet()))a.put(Integer.toString(m.get(v))+v);String out=a.toString();check(out.length()<=MAX);return p.edit().putString(MARKS,out).commit();
        }catch(Exception e){return false;}}
    }
    static long generation(){return SessionCookies194.currentGeneration314();}
    private static long lastScope=Long.MIN_VALUE,serial;private static volatile long restoreEpoch;
    static synchronized void restored(){restoreEpoch++;ARMS.clear();MEMBERS.clear();CATALOG.clear();TICKETS.clear();}
    private static final LinkedHashMap<String,Catalog> CATALOG=new LinkedHashMap<>(16,.75f,true);
    private static final LinkedHashMap<String,Long> TICKETS=new LinkedHashMap<>();
    private static final LinkedHashMap<String,String> MEMBERS=new LinkedHashMap<>(128,.75f,true);
    private static void scope(){long now=generation();if(lastScope!=now){lastScope=now;CATALOG.clear();TICKETS.clear();MEMBERS.clear();ARMS.clear();}}
    private static <T> void trim(Map<String,T> m,int lim){while(m.size()>lim)m.remove(m.keySet().iterator().next());}
    static synchronized void observe(String video,String series){scope();if(vid(video)&&sid(series)){MEMBERS.put(video,series);trim(MEMBERS,2048);}}
    static synchronized long begin(String id,int page){scope();if(!sid(id)||page<1||page>1000)return 0;long t=++serial;TICKETS.put(id,t);trim(TICKETS,32);return t;}
    static synchronized Catalog cached(String id){scope();return CATALOG.get(id);}
    static synchronized boolean fresh(Catalog c){return c!=null&&cached(c.id)==c;}
    static boolean blocked(JSONObject j){if(j==null)return true;
        if(j.optBoolean("isDeleted")||j.optBoolean("isPrivate")||j.optBoolean("isUnavailable")||j.optBoolean("isHidden")||(j.has("isPlayable")&&!j.optBoolean("isPlayable",true)))return true;
        String s=str(j,"status");return "deleted".equalsIgnoreCase(s)||"private".equalsIgnoreCase(s)||"unavailable".equalsIgnoreCase(s);}
    private static Ep episode(JSONObject outer){
        JSONObject video=CreatorData.video(outer);String id="",t="",u="";boolean ok=false;
        if(video!=null){String i=str(video,"id");if(!vid(i))i=str(video,"watchId");if(!vid(i))i=str(video,"globalId");
            String url=DetailData.target(video);if(!vid(i)&&url!=null&&HistoryRules.watchUrl(url,true))i=HistoryRules.id(url);
            id=vid(i)?i:"";t=name(str(video,"title"));u=artwork(DetailData.thumbnail(video));ok=!id.isEmpty()&&!blocked(outer)&&!blocked(video);
        }
        return new Ep(id,t,u,ok,video);
    }
    static synchronized Catalog mergePage(Context c,String id,String title,String thumb,int page,int total,JSONArray items,long ticket){
        scope();Long t=TICKETS.get(id);if(t==null||t!=ticket||!sid(id)||page<1||items==null||items.length()>SIZE||total < -1)return null;
        Catalog old=CATALOG.get(id);if(page>1&&(old==null||old.page!=page-1||old.completeList))return null;
        // Never synthesize a coherent catalog from incompatible versions of the upstream series.
        if(page>1&&old.total>=0&&total>=0&&old.total!=total)return null;
        List<Ep> es=page==1?new ArrayList<>():new ArrayList<>(old.episodes);HashSet<String> ids=new HashSet<>();for(Ep e:es)if(!e.id.isEmpty())ids.add(e.id);
        for(int i=0;i<items.length();i++){Ep e=episode(items.optJSONObject(i));if(!e.id.isEmpty()&&!ids.add(e.id))return null;es.add(e);}
        if(page>1&&total<0)total=old.total;
        if(total>=0&&(es.size()>total||items.length()==0&&es.size()!=total))return null;
        boolean end=total>=0?es.size()==total:items.length()==0;
        if(end&&total<0)total=es.size();
        String h=name(title),u=artwork(thumb);if(old!=null&&h.isEmpty())h=old.title;if(old!=null&&u.isEmpty())u=old.thumb;
        Catalog result=new Catalog(id,h,u,lastScope,page,total,end,es);CATALOG.put(id,result);trim(CATALOG,8);int weight=0;for(Catalog item:CATALOG.values())weight+=item.episodes.size();
        Iterator<Map.Entry<String,Catalog>> ci=CATALOG.entrySet().iterator();while(weight>4096&&CATALOG.size()>1&&ci.hasNext()){Map.Entry<String,Catalog> oldest=ci.next();if(!oldest.getKey().equals(id)){weight-=oldest.getValue().episodes.size();ci.remove();}}TICKETS.remove(id);
        for(int i=Math.max(0,es.size()-items.length());i<es.size();i++)if(!es.get(i).id.isEmpty())observe(es.get(i).id,id);
        return result;
    }
    static Catalog load(Context c,String id,boolean refresh,NetworkTask task)throws Exception{
        // Both surfaces share the single series IO executor. Check the cache when work runs.
        Catalog old=cached(id);if(!refresh&&old!=null&&SystemClock.elapsedRealtime()-old.time<=300000)return old;
        return fetch(c,id,1,task);
    }
    static Catalog more(Context c,String id,NetworkTask task)throws Exception{Catalog old=cached(id);if(old!=null&&old.completeList)return old;return fetch(c,id,old==null?1:old.page+1,task);}
    static void verifyIdentity(JSONObject object,String id)throws IOException{
        if(!object.has("id"))return;
        JSONObject key=object.optJSONObject("id");
        if(key!=null){
            if("series".equals(key.optString("type"))&&id.equals(key.optString("value")))return;
        }else if(id.equals(object.optString("id")))return;
        throw new IOException("Unexpected series ID");
    }
    private static Catalog fetch(Context c,String id,int page,NetworkTask task)throws Exception{
        long t=begin(id,page);if(t==0||task==null||task.cancelled())throw new InterruptedIOException();
        JSONObject data=VideoDetails.request("https://nvapi.nicovideo.jp/v1/playlist/series/"+id+"?pageSize="+SIZE+"&page="+page,"GET",false,task).getJSONObject("data");
        if(task.cancelled())throw new InterruptedIOException();
        JSONObject detail=data.optJSONObject("detail");if(detail==null)detail=data.optJSONObject("series");if(detail==null)detail=data;
        verifyIdentity(data,id);
        if(detail!=data)verifyIdentity(detail,id);
        JSONObject meta=data.optJSONObject("meta");if(meta==null)meta=detail;
        String author=str(meta,"ownerName");
        JSONObject owner=detail.optJSONObject("owner");
        if(owner!=null&&owner.optJSONObject("user")!=null)owner=owner.optJSONObject("user");
        if(author.isEmpty())author=str(owner,"nickname");
        if(author.isEmpty())author=str(owner,"name");
        Catalog previous=cached(id);
        JSONArray items=data.getJSONArray("items");int n=data.optInt("totalCount",-1);
        if(n<0&&data.has("hasNext")&&!data.optBoolean("hasNext",true)){Catalog base=cached(id);if(page==1||base!=null&&base.page==page-1)n=(page==1?0:base.episodes.size())+items.length();}
        Catalog result=mergePage(c,id,meta.optString("title",str(detail,"title")),meta.optString("thumbnailUrl",str(detail,"thumbnailUrl")),page,n,items,t);
        if(result==null)throw new IOException("Stale or inconsistent series page");
        result.owner=name(author.isEmpty()&&previous!=null?previous.owner:author);
        return result;
    }
    // Reuse the native local history (including encrypted/moved CacheFile), by path and file version.
    // Its posttime is the local viewing timestamp, not proof that playback finished.
    private static String historyPath="";private static long historyLength=-1,historyModified=-1;
    private static Map<String,Long> hist=Collections.emptyMap();
    private static final Object HIST_LOCK=new Object();
    static Map<String,Long> history(Context c){synchronized(HIST_LOCK){
        try{File dir=new File(CacheFolders.privateRoot(c),"nicoid");CacheFile f=new CacheFile(dir.toString(),"history.json");
            if(!f.isFile()){historyPath="";historyLength=-1;historyModified=-1;hist=Collections.emptyMap();return hist;}
            String path=f.getAbsolutePath();long len=f.length(),stamp=f.lastModified();
            if(path.equals(historyPath)&&len==historyLength&&stamp==historyModified)return hist;
            JSONArray a=new JSONArray(CacheInputStream.readTextRC2(f));HashMap<String,Long> h=new HashMap<>();
            for(int i=0;i<a.length();i++){JSONObject r=a.optJSONObject(i);if(r==null)continue;String url=str(r,"videourl"),id=HistoryRules.id(url);
                if(!vid(id))continue;long at=Math.max(0,r.optLong("posttime",0));Long prev=h.get(id);if(prev==null||at>prev)h.put(id,at);}
            if(f.length()!=len||f.lastModified()!=stamp)return Collections.unmodifiableMap(h);
            hist=Collections.unmodifiableMap(h);historyPath=path;historyLength=len;historyModified=stamp;return hist;
        }catch(Exception ignored){return Collections.emptyMap();}}
    }
    static ViewState view(Context c,Catalog cat){
        if(c==null||!fresh(cat))return new ViewState(Collections.emptyList(),-1,0,-1,-1,false,0);
        try{Map<String,Integer> flags=marks(raw(prefs(c),MARKS));SharedPreferences watched=VideoMarks119.watched(c);
            Map<String,Long> h=history(c);return evaluate(cat,flags,watched,h);
        }catch(Exception malformed){return new ViewState(Collections.emptyList(),-1,0,-1,-1,false,0);}
    }
    private static long stored(SharedPreferences p,String k){try{return Math.max(0,p.getLong(k,0));}catch(ClassCastException e){return 0;}}
    static ViewState evaluate(Catalog cat,Map<String,Integer> flags,SharedPreferences watched,Map<String,Long> history){
        List<Row> rows=new ArrayList<>(cat.episodes.size());int done=0,first=-1,next=-1;long last=0;
        for(Ep e:cat.episodes){String id=e.id;long p=0,d=0;Long at=history.get(id);if(at!=null)last=Math.max(last,at);
            if(!id.isEmpty()){d=stored(watched,id+"_duration");p=stored(watched,id);}
            Integer flag=flags.get(id);int state=flag!=null?(flag==0?UNSEEN:DONE):(p>0||at!=null?IN_PROGRESS:UNSEEN);
            long resume=state==IN_PROGRESS?p:0;
            // The legacy gauge rounds the last 1s up to duration. Never seek directly into END.
            if(d>0&&resume>=d)resume=Math.max(0,d-1000);
            int index=rows.size();if(state==DONE)done++;else if(first<0)first=index;else if(next<0&&e.available)next=index;
            rows.add(new Row(e,state,resume,d));}
        return new ViewState(rows,cat.total,done,first,next,cat.completeList,last);
    }
    private static final class Arm {
        final String video;final Object state;final long epoch,scope,seq,occurrence;
        Arm(String v,Object s,long e,long g,long seq,long occ){video=v;state=s;epoch=e;scope=g;this.seq=seq;occurrence=occ;}
        boolean matches(String v,Object s,long e,long g,long n,long oc){return state==s&&epoch==e&&scope==g&&seq==n&&occurrence==oc&&video.equals(v);}
    }
    private static final Map<Object,Arm> ARMS=new WeakHashMap<>();
    /** Runs only after current engine/non-Cast guard, before queue advancement. Never navigates or seeks. */
    static void playerState(QueueSession265.State s,Object engine,int state){
        if(s==null||!(engine instanceof Media3VideoPlayer))return;
        if(state==1){synchronized(SeriesProgress268.class){ARMS.remove(engine);}return;}
        if(state!=3&&state!=4)return;
        Media3VideoPlayer player=(Media3VideoPlayer)engine;
        if(player.terminalSeekD5||player.releasedD7()||player.isCompletedReturn()||player.isBindingRetainedView()||player.isScrubbing()){
            synchronized(SeriesProgress268.class){ARMS.remove(engine);}return;}
        if(state==3&&!player.isPlaying())return;
        try{
            if(s.engine==null||s.engine.get()!=engine||s.order==null||s.owner==null)return;
            Object owner=s.owner.get();if(owner==null||TabKeepD7.retired(owner)||s.ownerEpoch!=s.order.playEpoch())return;
            String id=s.order.currentVideo();if(!vid(id))return;
            long g=generation(),epoch=s.ownerEpoch,seq=s.order.generation(),occ=s.order.current();
            synchronized(SeriesProgress268.class){scope();Arm current=ARMS.get(engine);
                if(state==3&&current!=null&&current.matches(id,s,epoch,g,seq,occ))return;
                if(state==4&&(current==null||!current.matches(id,s,epoch,g,seq,occ)))return;
            }
            Object source=QueueSession265.field(owner,s.popup?"e":"a0");if(VideoTabInlineController248.engineD7(source)!=engine)return;
            String nativeId=HistoryRules.id(String.valueOf(QueueSession265.field(owner,s.popup?"f":"b0")));if(!id.equals(nativeId))return;
            Object ctx=s.popup?owner:QueueSession265.field(owner,"A1");if(!(ctx instanceof Context))return;
            synchronized(SeriesProgress268.class){scope();if(lastScope!=g)return;
                if(state==3){ARMS.put(engine,new Arm(id,s,epoch,g,seq,occ));return;}
                Arm armed=ARMS.remove(engine);if(armed==null||!armed.matches(id,s,epoch,g,seq,occ))return;
                ended((Context)ctx,id);
            }
        }catch(RuntimeException unavailable){/* Reject ambiguous playback identity. */}
    }
    static synchronized void ended(Context c,String id){
        scope();if(c==null||!vid(id))return;
        if(!MEMBERS.containsKey(id)){
            JSONObject confirmed=SeriesMetadata215.seriesFor267(SeriesMetadata215.cached(SeriesMetadata215.cacheKey267(id)),id);
            if(confirmed==null||!sid(confirmed.optString("id")))return;
        }
        final Context app=c.getApplicationContext();if(app==null)return;final long g=lastScope,epoch=restoreEpoch;
        WRITE.execute(()->{synchronized(FeatureBackup272.LOCK){if(generation()==g&&restoreEpoch==epoch)set(app,id,2);}});
    }
    private SeriesProgress268(){}
}
