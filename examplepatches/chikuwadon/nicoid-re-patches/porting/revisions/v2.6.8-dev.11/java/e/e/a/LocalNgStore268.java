package e.e.a;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceManager;
import org.json.*;
import java.lang.reflect.Field;
import java.util.*;

/** Separate local preference; no network/account writes. Changes are transactional. */
final class LocalNgStore268 {
    static final String KEY="nicoid_local_ng_rules_268";
    static final String EMPTY="{\"schema\":1,\"enabled\":true,\"rules\":[]}";
    private static final Map<SharedPreferences,Snapshot> CACHE=new WeakHashMap<>();
    private static final Map<Object,Batch> BATCHES=new WeakHashMap<>();
    private static final Map<Class<?>,Field[]> FIELDS=new WeakHashMap<>();
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    private static final Runnable EXPIRE=()->{ synchronized(LocalNgStore268.class){scheduleExpiry();} refresh(); };
    private static final SharedPreferences.OnSharedPreferenceChangeListener CHANGE=(p,k)->{
        if(k==null||KEY.equals(k)) {
            synchronized(LocalNgStore268.class){CACHE.remove(p);}
            refresh();
        }
    };
    static final class Snapshot {
        final boolean enabled,valid;
        final LocalNgRules268 plan;
        Snapshot(boolean enabled,List<LocalNgRules268.Rule> rows,boolean valid){this.enabled=enabled;this.valid=valid;plan=new LocalNgRules268(enabled,rows);}
    }
    private static final class Batch {
        final String video;
        final Map<String,Integer> counts;
        final List<String> hidden;
        Batch(String video,Map<String,Integer> counts,List<String> hidden){this.video=video;this.counts=counts;this.hidden=hidden;}
    }
    private static final WeakHashMap<NicoliveData.Chat,Boolean> LIVE_SEEN=new WeakHashMap<>();
    private static final Map<String,Integer> LIVE_COUNTS=new HashMap<>();
    private static String liveVideo="";
    private static final ArrayDeque<String> LIVE_HIDDEN=new ArrayDeque<>();

    static SharedPreferences prefs(Context c){return PreferenceManager.getDefaultSharedPreferences(c);}
    static Snapshot parse(String raw) throws JSONException {
        JSONObject doc=new JSONObject(raw);
        if(doc.getInt("schema")!=1)throw new JSONException("unsupported schema");
        boolean enabled=doc.getBoolean("enabled");JSONArray rows=doc.getJSONArray("rules");
        List<LocalNgRules268.Rule> result=new ArrayList<>();
        for(int i=0;i<rows.length();i++){
            JSONObject r=rows.getJSONObject(i);
            result.add(new LocalNgRules268.Rule(r.getString("id"),LocalNgRules268.Kind.valueOf(r.getString("kind")),LocalNgRules268.Mode.valueOf(r.getString("mode")),r.getString("source"),r.getString("video"),r.getBoolean("enabled"),r.getLong("expiresAt")));
        }
        return new Snapshot(enabled,result,true);
    }
    static String encode(boolean enabled,Collection<LocalNgRules268.Rule> rows) throws JSONException {
        JSONArray result=new JSONArray();
        for(LocalNgRules268.Rule r:rows)result.put(new JSONObject().put("id",r.id).put("kind",r.kind.name()).put("mode",r.mode.name()).put("source",r.source).put("video",r.video).put("enabled",r.enabled).put("expiresAt",r.expiresAt));
        return new JSONObject().put("schema",1).put("enabled",enabled).put("rules",result).toString();
    }
    static synchronized Snapshot current(SharedPreferences p){
        Snapshot result=CACHE.get(p);
        if(result==null){
            try{result=parse(p.getString(KEY,EMPTY));}catch(IllegalArgumentException|ClassCastException|JSONException e){result=new Snapshot(false,Collections.emptyList(),false);}
            p.registerOnSharedPreferenceChangeListener(CHANGE);CACHE.put(p,result);scheduleExpiry();
        }
        return result;
    }
    static synchronized boolean replace(SharedPreferences p,Snapshot expected,boolean enabled,Collection<LocalNgRules268.Rule> rows){
        if(current(p)!=expected||!expected.valid)return false;
        try{
            String encoded=encode(enabled,rows);Snapshot next=parse(encoded);
            if(!p.edit().putString(KEY,encoded).commit())return false;
            CACHE.put(p,next);scheduleExpiry();refresh();return true;
        }catch(IllegalArgumentException|JSONException e){return false;}
    }
    static synchronized boolean restore(SharedPreferences p,String raw){
        try{Snapshot next=parse(raw);String normalized=encode(next.enabled,next.plan.rules());if(!p.edit().putString(KEY,normalized).commit())return false;CACHE.put(p,next);scheduleExpiry();refresh();return true;}catch(IllegalArgumentException|JSONException e){return false;}
    }
    static boolean valid(String stored){try{parse(stored);return true;}catch(IllegalArgumentException|JSONException e){return false;}}
    static void validateBackup(String key,Object value) throws java.io.IOException {if(KEY.equals(key)&&(!(value instanceof String)||!valid((String)value)))throw new java.io.IOException("Invalid local NG rules");}
    private static void refresh(){MAIN.removeCallbacks(CommentNg255.refresh);MAIN.post(CommentNg255.refresh);}
    private static void scheduleExpiry(){
        MAIN.removeCallbacks(EXPIRE);long now=System.currentTimeMillis(),next=Long.MAX_VALUE;
        for(Snapshot s:CACHE.values())if(s.enabled)for(LocalNgRules268.Rule r:s.plan.rules())if(r.enabled&&r.expiresAt>now)next=Math.min(next,r.expiresAt);
        if(next!=Long.MAX_VALUE)MAIN.postDelayed(EXPIRE,Math.max(1,next-now));
    }
    private static String[] comment(Object row){
        if(row==null)return null;
        try{Class<?> type=row.getClass();Field[] f=FIELDS.get(type);
            if(f==null){if(!"e.e.a.q".equals(type.getName()))return null;f=new Field[]{type.getDeclaredField("a"),type.getDeclaredField("c"),type.getDeclaredField("b")};for(Field field:f)field.setAccessible(true);FIELDS.put(type,f);}
            return new String[]{(String)f[0].get(row),(String)f[1].get(row),(String)f[2].get(row)};
        }catch(ReflectiveOperationException|ClassCastException|SecurityException e){return null;}
    }
    static synchronized String[] fields(Object row){return comment(row);}
    static String body(Object row){synchronized(LocalNgStore268.class){String[] a=comment(row);return a==null?null:a[0];}}
    static String user(Object row){synchronized(LocalNgStore268.class){String[] a=comment(row);return a==null?null:a[1];}}
    static String commands(Object row){synchronized(LocalNgStore268.class){String[] a=comment(row);return a==null?null:a[2];}}
    @SuppressWarnings({"rawtypes","unchecked"})
    static synchronized ArrayList filter(Object owner,ArrayList visible){
        if(!(owner instanceof d0)||visible==null)return visible;
        d0 m=(d0)owner;if(m.K==null)return visible;
        Snapshot s=current(prefs(m.K));if(!s.enabled||s.plan.rules().isEmpty()){BATCHES.remove(owner);return visible;}
        String video=m.d;long now=System.currentTimeMillis();ArrayList out=null;
        Map<String,Integer> counts=new HashMap<>();List<String> hidden=new ArrayList<>();
        for(int i=0;i<visible.size();i++){
            Object row=visible.get(i);String[] fields=row==null?null:comment(row);
            Set<String> matched=fields==null?Collections.emptySet():s.plan.matches(video,fields[0],fields[1],fields[2],now);
            if(!matched.isEmpty()){
                for(String id:matched)counts.put(id,counts.getOrDefault(id,0)+1);
                if(fields[0]!=null)hidden.add(fields[0]);
                if(out==null){out=new ArrayList(visible.size()-1);out.addAll(visible.subList(0,i));}
            }else if(out!=null)out.add(row);
        }
        BATCHES.put(owner,new Batch(video,counts,hidden));return out==null?visible:out;
    }
    static synchronized boolean live(NicoliveNg ng,NicoliveData.Chat chat){
        Snapshot s=current(ng.prefs);if(!s.enabled||s.plan.rules().isEmpty())return false;
        NicoliveService service=NicoliveService.active;String id=service!=null&&service.ng==ng?service.id:"";
        if(!Objects.equals(id,liveVideo)){LIVE_SEEN.clear();LIVE_COUNTS.clear();LIVE_HIDDEN.clear();liveVideo=id;}
        Set<String> matched=s.plan.matches(id,chat.text,chat.user,CommentNg255.commands(chat),System.currentTimeMillis());
        if(!matched.isEmpty()&&LIVE_SEEN.put(chat,Boolean.TRUE)==null){
            for(String rule:matched)LIVE_COUNTS.put(rule,LIVE_COUNTS.getOrDefault(rule,0)+1);
            if(chat.text!=null){LIVE_HIDDEN.addLast(chat.text);if(LIVE_HIDDEN.size()>200)LIVE_HIDDEN.removeFirst();}
        }
        return !matched.isEmpty();
    }
    static synchronized int count(String id,String video){
        int total=0;Set<String> visited=new HashSet<>();
        for(Batch b:BATCHES.values())if((video==null||video.equals(b.video))&&visited.add(b.video))total+=b.counts.getOrDefault(id,0);
        if(video==null||video.equals(liveVideo))total+=LIVE_COUNTS.getOrDefault(id,0);return total;
    }
    static synchronized List<String> hidden(String video){
        List<String> result=new ArrayList<>();Set<String> visited=new HashSet<>();
        for(Batch b:BATCHES.values())if((video==null||video.equals(b.video))&&visited.add(b.video))result.addAll(b.hidden);
        if(video==null||video.equals(liveVideo))result.addAll(LIVE_HIDDEN);return result;
    }
}
