package app.template.extension;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Main-thread journal of unsubmitted download intents only. Native DB owns registered transfers. */
final class QueueStore100 {
    private static final int LIMIT=2000;
    static final class Entry {
        final String key,id,kind,number,title,resolution,name;
        final int season,quality;
        final boolean exact;
        Entry(String key,String id,String kind,String number,String title,int season,int quality,boolean exact,String resolution,String name){
            this.key=key;this.id=id;this.kind=kind;this.number=number;this.title=title;
            this.season=season;this.quality=quality;this.exact=exact;this.resolution=resolution;this.name=name;
            if(!valid())throw new IllegalArgumentException("queue fields");
        }
        private boolean valid(){
            return bounded(key,300)&&!key.isEmpty()&&bounded(id,128)&&!id.isEmpty()&&!"0".equals(id)
                &&("1".equals(kind)||"2".equals(kind))&&bounded(number,32)&&bounded(title,512)
                &&season>=0&&season<=100000&&quality>=-1&&quality<=4320&&bounded(resolution,128)&&bounded(name,128)
                &&(!exact||!resolution.isEmpty()||!name.isEmpty())&&(exact||("2".equals(kind)&&quality>0));
        }
        JSONObject json()throws Exception{return new JSONObject().put("group",key).put("id",id).put("kind",kind)
            .put("episode",number).put("title",title).put("season",season).put("height",quality)
            .put("exact",exact).put("resolution",resolution).put("name",name);}
        static Entry parse(JSONObject o)throws Exception{return new Entry(o.getString("group"),o.getString("id"),
            o.getString("kind"),o.getString("episode"),o.getString("title"),o.getInt("season"),o.getInt("height"),
            o.getBoolean("exact"),o.getString("resolution"),o.getString("name"));}
    }
    private static boolean bounded(String s,int n){return s!=null&&s.length()<=n;}
    private static SharedPreferences prefs(Context c,String owner)throws Exception{
        if(owner==null||!owner.startsWith("user:")||owner.length()<=5)throw new IllegalArgumentException("account");
        byte[] hash=MessageDigest.getInstance("SHA-256").digest(owner.getBytes(StandardCharsets.UTF_8));
        StringBuilder key=new StringBuilder("morphe_pending100_");
        for(byte b:hash){key.append(Character.forDigit((b&255)>>>4,16));key.append(Character.forDigit(b&15,16));}
        return c.getApplicationContext().getSharedPreferences(key.toString(),Context.MODE_PRIVATE);
    }
    static List<Entry> read(Context c,String owner)throws Exception{
        String raw=prefs(c,owner).getString("v1","[]");
        if(raw==null||raw.length()>4000000)throw new IllegalStateException("queue journal size");
        JSONArray list=new JSONArray(raw);
        if(list.length()>LIMIT)throw new IllegalStateException("queue journal limit");
        List<Entry> out=new ArrayList<>();Set<String> ids=new HashSet<>();
        for(int i=0;i<list.length();i++){
            Entry entry=Entry.parse(list.getJSONObject(i));
            if(!ids.add(entry.id))throw new IllegalStateException("duplicate journal item");
            out.add(entry);
        }
        return out;
    }
    private static boolean write(Context c,String owner,List<Entry> entries)throws Exception{
        if(entries.size()>LIMIT)return false;
        JSONArray a=new JSONArray();for(Entry entry:entries)a.put(entry.json());
        return prefs(c,owner).edit().putString("v1",a.toString()).commit();
    }
    static boolean add(Context c,String owner,List<Entry> items)throws Exception{
        List<Entry> entries=read(c,owner);Set<String> ids=new HashSet<>();
        for(Entry e:entries)ids.add(e.id);
        for(Entry e:items){if(!ids.add(e.id))return false;entries.add(e);}
        if(write(c,owner,entries))return true;
        // A failed SharedPreferences commit may have changed the in-memory
        // copy. Roll back the request that was not accepted by our scheduler.
        entries.removeIf(e->items.stream().anyMatch(x->x.id.equals(e.id)));
        write(c,owner,entries);
        return false;
    }
    static boolean remove(Context c,String owner,String id)throws Exception{
        List<Entry> entries=read(c,owner);
        entries.removeIf(e->e.id.equals(id));
        // Always commit: a previous failed commit can make an item disappear
        // from SharedPreferences memory before disk has been updated.
        return write(c,owner,entries);
    }
}
