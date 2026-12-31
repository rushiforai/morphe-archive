package e.e.a;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceManager;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;

/** One versioned setting per marked video. Only explicit mutations commit; playback never writes. */
final class Bookmarks268 {
    static final String PREFIX="nicoid_bookmarks_v1_";
    static final int MAX_BYTES=16*1024*1024;
    // Thread expires after idle; views/caller Activities are never cached by the store.
    private static final ExecutorService IO=new ThreadPoolExecutor(0,1,10,TimeUnit.SECONDS,new LinkedBlockingQueue<Runnable>());
    static final class Mark {
        final long ms,created; final String name,memo;
        Mark(long ms,long created,String name,String memo){this.ms=ms;this.created=created;this.name=name;this.memo=memo;}
    }
    static final class Group {
        final String video,title,thumb; final List<Mark> rows;
        Group(String video,String title,String thumb,List<Mark> rows){this.video=video;this.title=title;this.thumb=thumb;this.rows=Collections.unmodifiableList(new ArrayList<>(rows));}
    }
    interface Result {void done(List<Group> groups,String status);}
    interface Work {Reply run(SharedPreferences p) throws Exception;}
    static final class Reply {
        final String status;final List<Group> groups;
        Reply(String s,List<Group> groups){status=s;this.groups=groups;}
    }
    static Reply reply(String status,Group g){return new Reply(status,g==null?Collections.emptyList():Collections.singletonList(g));}
    static boolean isBackupKey(String key){return key!=null&&key.startsWith(PREFIX)&&VideoTabHistory248.isVideoId(key.substring(PREFIX.length()));}
    static void validateBackup(String key,Object value)throws IOException{
        if(key==null||!key.startsWith(PREFIX))return;
        if(!isBackupKey(key)||!(value instanceof String))throw new IOException("Invalid bookmark key or type");
        Group g=read(key.substring(PREFIX.length()),(String)value);if(g.rows.isEmpty())throw new IOException("Invalid empty bookmark group");
    }
    private static SharedPreferences prefs(Context c){return PreferenceManager.getDefaultSharedPreferences(c);}
    private static void check(boolean b)throws IOException {if(!b)throw new IOException("Invalid bookmark data");}
    private static final Set<SharedPreferences> OBSERVED=Collections.newSetFromMap(new WeakHashMap<>());
    private static final SharedPreferences.OnSharedPreferenceChangeListener PREF_CHANGE=(p,k)->{
        if(k==null||isBackupKey(k)){String video=k==null?null:k.substring(PREFIX.length());BookMarkers268.changed(video);BookmarkUi268.changed(video);}};
    private static void observe(SharedPreferences p){if(OBSERVED.add(p))p.registerOnSharedPreferenceChangeListener(PREF_CHANGE);}
    static String text(Object o,int max)throws IOException {
        check(o instanceof String);String s=(String)o;check(s.length()<=max);
        for(int i=0;i<s.length();i++){char c=s.charAt(i);
            if(Character.isHighSurrogate(c)){check(++i<s.length()&&Character.isLowSurrogate(s.charAt(i)));}
            else check(!Character.isLowSurrogate(c));}
        return s;
    }
    static String thumb(String s){if(s==null||s.length()>2048||s.indexOf('?')>=0||s.indexOf('#')>=0||s.indexOf('@')>=0||!s.startsWith("https://"))return "";
        return QueueMetadata265.safeThumb(s);}
    private static String string(android.util.JsonReader in,int limit)throws IOException {
        check(in.peek()==android.util.JsonToken.STRING);return text(in.nextString(),limit);
    }
    private static long integer(android.util.JsonReader in,long max)throws IOException {
        check(in.peek()==android.util.JsonToken.NUMBER);String raw=in.nextString();check(raw.length()>0&&raw.length()<=19);
        for(int i=0;i<raw.length();i++)check(raw.charAt(i)>='0'&&raw.charAt(i)<='9');
        try{long n=Long.parseLong(raw);check(n<=max);return n;}catch(NumberFormatException ex){throw new IOException("Invalid bookmark number",ex);}
    }
    static Group read(String video,String raw)throws IOException{
        check(VideoTabHistory248.isVideoId(video));if(raw==null)return new Group(video,"","",Collections.emptyList());
        check(raw.length()<=MAX_BYTES);
        // Stream just our fixed-depth schema; never build or recurse through an untrusted JSON tree.
        try(android.util.JsonReader in=new android.util.JsonReader(new java.io.StringReader(raw))){
            in.setLenient(false);in.beginArray();check(integer(in,1)==1);String t=string(in,512),u=string(in,2048);
            check(u.equals(thumb(u)));in.beginArray();ArrayList<Mark> rows=new ArrayList<>();long prev=-1;
            while(in.hasNext()){in.beginArray();long ms=integer(in,Integer.MAX_VALUE),created=integer(in,Long.MAX_VALUE);
                check(ms>prev);prev=ms;rows.add(new Mark(ms,created,string(in,256),string(in,2048)));in.endArray();}
            in.endArray();in.endArray();check(!rows.isEmpty()&&in.peek()==android.util.JsonToken.END_DOCUMENT);
            return new Group(video,t,u,rows);
        }catch(IllegalStateException ex){throw new IOException("Invalid bookmark record",ex);}
    }
    static String write(Group g)throws IOException{
        check(VideoTabHistory248.isVideoId(g.video));check(g.thumb.equals(thumb(g.thumb)));text(g.title,512);check(!g.rows.isEmpty());
        JSONArray rows=new JSONArray();long prev=-1;
        for(Mark m:g.rows){check(m.ms>=0&&m.ms<=Integer.MAX_VALUE&&prev<m.ms&&m.created>=0);prev=m.ms;
            rows.put(new JSONArray().put(m.ms).put(m.created).put(text(m.name,256)).put(text(m.memo,2048)));}
        String raw=new JSONArray().put(1).put(g.title).put(g.thumb).put(rows).toString();check(raw!=null&&raw.length()<=MAX_BYTES);return raw;
    }
    static Group get(SharedPreferences p,String v)throws IOException{check(VideoTabHistory248.isVideoId(v));return read(v,p.getString(PREFIX+v,null));}
    static int find(List<Mark> rows,long ms){int lo=0,hi=rows.size()-1;while(lo<=hi){int m=(lo+hi)>>>1;long t=rows.get(m).ms;if(t<ms)lo=m+1;else if(t>ms)hi=m-1;else return m;}return -lo-1;}
    private static Reply save(SharedPreferences p,Group g)throws IOException {
        String key=PREFIX+g.video;SharedPreferences.Editor ed=p.edit();if(g.rows.isEmpty())ed.remove(key);else ed.putString(key,write(g));
        check(ed.commit());return new Reply("ok",g.rows.isEmpty()?Collections.emptyList():Collections.singletonList(g));
    }
    private static void work(Context c,Result cb,boolean mutation,Work task){
        final Context app=c.getApplicationContext();final Handler main=new Handler(Looper.getMainLooper());
        IO.execute(()->{Reply reply;
            try{SharedPreferences pref=prefs(app);observe(pref);if(mutation){
                synchronized(FeatureBackup272.LOCK){reply=task.run(pref);}
            }else reply=task.run(pref);}catch(Exception error){reply=reply("io",null);}
            final Reply r=reply;main.post(()->{if(cb!=null)cb.done(r.groups,r.status);});
        });
    }
    static void load(Context c,String v,Result cb){work(c,cb,false,p->reply("ok",get(p,v)));}
    static void all(Context c,Result cb){work(c,cb,false,p->{
        ArrayList<Group> groups=new ArrayList<>();
        for(Map.Entry<String,?> e:p.getAll().entrySet())if(e.getKey().startsWith(PREFIX)){
            if(!isBackupKey(e.getKey())||!(e.getValue() instanceof String))throw new IOException("Invalid bookmark group");
            groups.add(read(e.getKey().substring(PREFIX.length()),(String)e.getValue()));}
        groups.sort(Comparator.comparing(g->g.video));return new Reply("ok",groups);});}
    static void add(Context c,String v,String title,String image,long ms,Result cb){work(c,cb,true,p->{
        if(!VideoTabHistory248.isVideoId(v)||ms<0||ms>Integer.MAX_VALUE)return reply("invalid",null);
        Group g=get(p,v);int idx=find(g.rows,ms);if(idx>=0)return reply("duplicate",g);
        ArrayList<Mark> rows=new ArrayList<>(g.rows);rows.add(-idx-1,new Mark(ms,System.currentTimeMillis(),"",""));
        String t=title==null||title.isEmpty()||title.equals(v)||title.length()>512?g.title:title;
        String u=thumb(image);return save(p,new Group(v,t,u.isEmpty()?g.thumb:u,rows));});}
    static void edit(Context c,String v,long ms,String name,String memo,Result cb){work(c,cb,true,p->{
        if(name==null||memo==null||name.length()>256||memo.length()>2048)return reply("invalid",null);
        Group g=get(p,v);int i=find(g.rows,ms);if(i<0)return reply("missing",g);
        Mark old=g.rows.get(i);if(name.equals(old.name)&&memo.equals(old.memo))return reply("ok",g);
        ArrayList<Mark> rows=new ArrayList<>(g.rows);rows.set(i,new Mark(ms,old.created,name,memo));return save(p,new Group(v,g.title,g.thumb,rows));});}
    static void delete(Context c,String v,long[] positions,Result cb){deleteBatch(c,Collections.singletonMap(v,positions),cb);}
    static void deleteBatch(Context c,Map<String,long[]> selected,Result cb){
        // Copy before enqueue: changing selection while I/O is pending cannot widen the operation.
        final LinkedHashMap<String,long[]> ids=new LinkedHashMap<>();
        if(selected!=null)for(Map.Entry<String,long[]> e:selected.entrySet())ids.put(e.getKey(),e.getValue()==null?new long[0]:e.getValue().clone());
        work(c,cb,true,p->{SharedPreferences.Editor ed=p.edit();ArrayList<Group> after=new ArrayList<>();if(ids.isEmpty())return reply("missing",null);
            for(Map.Entry<String,long[]> e:ids.entrySet()){
                String v=e.getKey();Group g=get(p,v);long[] times=e.getValue();if(times.length==0)return reply("missing",g);
                HashSet<Long> rm=new HashSet<>();for(long ms:times){if(find(g.rows,ms)<0)return reply("missing",g);rm.add(ms);}
                ArrayList<Mark> rows=new ArrayList<>();for(Mark m:g.rows)if(!rm.contains(m.ms))rows.add(m);
                if(rows.isEmpty()){ed.remove(PREFIX+v);continue;}
                Group out=new Group(v,g.title,g.thumb,rows);ed.putString(PREFIX+v,write(out));after.add(out);
            }
            check(ed.commit());return new Reply("ok",after);});
    }
}
