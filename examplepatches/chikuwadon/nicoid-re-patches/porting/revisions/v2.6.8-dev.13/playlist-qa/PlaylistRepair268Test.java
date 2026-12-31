package e.e.a;
import java.util.*;
import org.json.*;

public final class PlaylistRepair268Test {
    static int checks;
    static void ok(boolean b,String label){if(!b)throw new AssertionError(label);checks++;}
    static JSONObject row(String key,String id,String folder,String length)throws Exception{
        return new JSONObject().put("id",key).put("videoId",id).put("url","https://www.nicovideo.jp/watch/"+id)
            .put("folder",folder).put("title","Hidden title").put("length",length);
    }
    static String raw(JSONArray rows)throws Exception{
        return new JSONObject().put("groups",new JSONArray().put(new JSONObject().put("id","G").put("name","group")))
          .put("folders",new JSONArray().put(new JSONObject().put("id","F").put("group","G").put("name","named")))
          .put("videos",rows).put("futureTopKey","retain").toString();
    }
    static final class Mem implements PlaylistRepair268.Store{
        String live,back,hash;int calls;boolean fail,throwsNow;
        Mem(String s){live=s;}
        public String get(String k){return k.equals(PlaylistRepair268.KEY)?live:k.equals(PlaylistRepair268.BACK)?back:hash;}
        public boolean set(String a,String b,String h){live=a;back=b;hash=h;calls++;if(throwsNow){throwsNow=false;throw new IllegalStateException();}if(fail){fail=false;return false;}return true;}
    }
    static void refuse(JSONObject r)throws Exception{
        try{PlaylistRepair268.inspect(raw(new JSONArray().put(r)));throw new AssertionError("Ambiguous state accepted: "+r);}catch(JSONException expected){checks++;}
    }
    public static void main(String[] args)throws Exception{
        JSONArray rows=new JSONArray();
        for(int i=0;i<21;i++){JSONObject r=row("K"+i,"sm"+(100+i),"",i==20?"17:15":"6:00");if(i%2==0)r.remove("folder");rows.put(r);}
        rows.put(row("named-key","so222","F","1:30").put("title","visible").put("futureRowKey","retain").put("date",98));
        String intact=raw(rows);LocalPlaylistData data=new LocalPlaylistData(intact);
        long[] sum=(long[])PlaylistSummary262.index(data.videos).get("");
        ok(sum[0]==21&&sum[1]==21&&sum[2]==8235,"exact screenshot catalog 21/2:17:15");
        String rules="[{\"category\":0,\"value\":\"Hidden title\",\"mode\":\"exact\",\"enabled\":true}]";
        int blocked=0,display=0,named=0;
        for(int i=0;i<data.videos.length();i++){
            JSONObject r=data.videos.getJSONObject(i);
            if(!r.optString("folder","").isEmpty()){named++;continue;}
            if(ContentFilterId193.blocked(rules,r.optString("title"),r.optString("owner"),null))blocked++;else display++;
        }
        ok(blocked==21&&display==0&&named==1,"21 filtered, actual packaged matcher, named distinct");
        PlaylistRepair268.Plan valid=PlaylistRepair268.inspect(intact);
        Mem mem=new Mem(intact);
        ok(valid.restored==0&&valid.cleared==0&&!PlaylistRepair268.write(mem,valid,false)&&mem.calls==0,"valid filtered/search/empty rows never cleaned");
        PlaylistRepair268.Plan rescue=PlaylistRepair268.unfiled(intact,"Recovered",false);
        LocalPlaylistData restored=new LocalPlaylistData(rescue.after);
        ok(rescue.restored==21&&rescue.cleared==0&&restored.videos.length()==22,"recover all unfiled entries");
        for(int i=0;i<21;i++)ok(!restored.videos.getJSONObject(i).optString("folder").isEmpty(),"assigned legacy row");
        ok(restored.videos.getJSONObject(21).toString().equals(rows.getJSONObject(21).toString()),"named membership untouched");
        PlaylistRepair268.Plan purge=PlaylistRepair268.unfiled(intact,"Recovered",true);
        ok(purge.cleared==21&&new LocalPlaylistData(purge.after).videos.length()==1,"explicit clear only unfiled");
        Mem cleanup=new Mem(intact);
        ok(PlaylistRepair268.write(cleanup,purge,false)&&cleanup.back.equals(intact),"cleanup backed up");
        ok(PlaylistRepair268.write(cleanup,null,true)&&cleanup.live.equals(intact),"cleanup byte-for-byte undo");
        for(String v:new String[]{"{}","{\"videos\":[]}"})ok(PlaylistRepair268.inspect(v).after.equals(v),"valid empty unchanged");
        JSONObject a=row("KeyA","sm13","F","12:31").put("date",99).put("posttime","old").put("thumbnail","https://example.invalid/sample");a.remove("videoId");
        JSONObject b=row("KeyB","so14","","1:12");b.remove("url");
        JSONObject c=row("KeyC","ss15","F","").put("url","https://nico.ms/ss15");c.remove("id");
        JSONObject ghost=new JSONObject().put("id","row-key-D").put("folder","F").put("title","old").put("length","1:00");
        JSONArray mixed=new JSONArray().put(rows.getJSONObject(21)).put(a).put(ghost).put(b).put(c);
        String old=raw(mixed);
        PlaylistRepair268.Plan plan=PlaylistRepair268.inspect(old);
        ok(plan.restored==3&&plan.cleared==1,"mixed preview counts");
        JSONObject repaired=new JSONObject(plan.after);JSONArray result=repaired.getJSONArray("videos");
        ok(result.length()==4&&result.getJSONObject(0).toString().equals(rows.getJSONObject(21).toString()),"all valid fields order retained");
        ok(result.getJSONObject(1).getString("videoId").equals("sm13")&&result.getJSONObject(1).getString("id").equals("KeyA")&&result.getJSONObject(1).getString("posttime").equals("old")&&result.getJSONObject(1).getLong("date")==99,"restore metadata+identity");
        ok(result.getJSONObject(2).getString("url").equals("https://www.nicovideo.jp/watch/so14")&&result.getJSONObject(2).getString("folder").isEmpty(),"canonical URL unfiled");
        ok(result.getJSONObject(3).getString("url").equals("https://www.nicovideo.jp/watch/ss15")&&!result.getJSONObject(3).getString("id").isEmpty()&&result.getJSONObject(3).getString("folder").equals("F"),"recovered named row, internal key only");
        ok(new LocalPlaylistData(plan.after).videos.length()==4&&repaired.getString("futureTopKey").equals("retain"),"existing strict store/backup contract");
        JSONObject bare=row("old","sm23","F","").put("url","sm23");bare.remove("videoId");
        String repairedBare=PlaylistRepair268.inspect(raw(new JSONArray().put(bare))).after;
        ok(new JSONObject(repairedBare).getJSONArray("videos").getJSONObject(0).getString("url").equals("https://www.nicovideo.jp/watch/sm23"),"bare legacy URL evidence canonicalized for repaired row");
        JSONObject bad=row("x","sm1","F","");bad.remove("id");bad.put("url","https://outside.invalid/watch/sm1");refuse(bad);
        JSONObject conflict=row("x","sm1","F","");conflict.put("url","https://www.nicovideo.jp/watch/sm2");refuse(conflict);
        JSONObject g1=new JSONObject(ghost.toString()).put("videoinfo",new JSONObject().put("id","sm13"));refuse(g1);
        refuse(new JSONObject(ghost.toString()).put("videoinfo","{\"videoId\":\"sm13\"}"));
        refuse(new JSONObject(ghost.toString()).put("title","sm13"));
        refuse(new JSONObject(ghost.toString()).put("thumbnail","https://thumb.invalid/i=13"));
        refuse(new JSONObject(ghost.toString()).put("otherField","sm13"));
        refuse(new JSONObject(ghost.toString()).put("folder","missing"));
        String dup=raw(new JSONArray().put(a).put(a));try{PlaylistRepair268.inspect(dup);throw new AssertionError("duplicate");}catch(JSONException expected){checks++;}
        try{PlaylistRepair268.inspect("{truncated");throw new AssertionError("invalid JSON");}catch(JSONException expected){checks++;}
        mem=new Mem(old);ok(!PlaylistRepair268.canUndo(mem),"no backup: undo hidden");ok(mem.calls==0,"no writes during preview");
        mem.live=intact;ok(!PlaylistRepair268.write(mem,plan,false)&&mem.live.equals(intact)&&mem.calls==0,"concurrent save retained");
        mem.live=old;mem.fail=true;ok(!PlaylistRepair268.write(mem,plan,false)&&mem.live.equals(old)&&mem.back==null,"write failure rollback");
        mem.throwsNow=true;try{PlaylistRepair268.write(mem,plan,false);throw new AssertionError("throw");}catch(IllegalStateException expected){ok(mem.live.equals(old)&&mem.back==null,"exception rollback");}
        ok(PlaylistRepair268.write(mem,plan,false)&&mem.back.equals(old)&&mem.live.equals(plan.after),"atomic backup and save");
        ok(PlaylistRepair268.canUndo(mem),"exact snapshot: undo visible");mem.live=intact;ok(!PlaylistRepair268.canUndo(mem),"stale snapshot: undo hidden");ok(!PlaylistRepair268.write(mem,null,true)&&mem.live.equals(intact),"undo cannot overwrite later edits");
        mem.live=plan.after;ok(PlaylistRepair268.write(mem,null,true)&&mem.live.equals(old)&&mem.back==null&&mem.hash==null,"byte-for-byte undo");ok(!PlaylistRepair268.canUndo(mem),"used backup: undo hidden");
        for(String value:new String[]{intact,old,"{truncated"}){
            PlaylistRepair268.Plan reset=PlaylistRepair268.reset(value);
            LocalPlaylistData empty=new LocalPlaylistData(reset.after);
            ok(empty.videos.length()==0&&empty.folders.length()==0&&empty.groups.length()==0,"explicit reset only playlist store");
            Mem resetMem=new Mem(value);
            ok(PlaylistRepair268.write(resetMem,reset,false)&&resetMem.back.equals(value),"reset backup");
            ok(PlaylistRepair268.write(resetMem,null,true)&&resetMem.live.equals(value),"reset undo exact bytes");
        }
        System.out.println("PLAYLIST_REPAIR_PASS "+checks+" cases, catalog 21/8235s: filtered 21, visible 0, stored unchanged");
    }
}
