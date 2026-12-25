package e.e.a;
import org.json.*;
import java.util.*;
public class MoveGate {
 static int assertions,fail;
 static void ck(boolean b,String why){assertions++;if(!b){fail++;System.out.println("FAIL "+why);}}
 static class Store implements PlaylistStorage$Persistence {
 String raw;boolean failWrite;int writes,rollbacks;
 Store(String r){raw=r;}
 public String read(){return raw;}
 public boolean write(String val){writes++;raw=val;return !failWrite;}
 public void restore(String val){rollbacks++;raw=val;}
 }
 static JSONObject row(String reg,String vid,String folder,String length,long posted)throws Exception{
 JSONObject r=new JSONObject().put("id",reg).put("videoId",vid).put("url","https://www.nicovideo.jp/watch/"+vid).put("folder",folder).put("title",reg).put("date",123456789L).put("unknownFutureKey","keep-"+reg);
 if(length!=null)r.put("length",length);
 if(posted>0)r.put("postedAt",posted);
 return r;
 }
 static String raw(JSONObject... rows)throws Exception{
 JSONArray folders=new JSONArray();for(String s:new String[]{"A","B","C"})folders.put(new JSONObject().put("id",s).put("name",s));
 JSONArray v=new JSONArray();for(JSONObject r:rows)v.put(r);return new JSONObject().put("groups",new JSONArray()).put("folders",folders).put("videos",v).toString();
 }
 static Set<String> set(String... ids){return new HashSet<>(Arrays.asList(ids));}
 static JSONObject find(LocalPlaylistData data,String id)throws Exception{for(int i=0;i<data.videos.length();i++){JSONObject r=data.videos.getJSONObject(i);if(id.equals(r.getString("id")))return r;}return null;}
 static <E extends Throwable> void sneaky(Throwable t)throws E{throw (E)t;}
 static void uiMove(Set<String> ids,String target,LocalPlaylistData d){
 try{
 java.lang.reflect.Method m=Class.forName("e.e.a.LocalPlaylists$Page").getDeclaredMethod("lambda$36",Set.class,String.class,LocalPlaylistData.class);m.setAccessible(true);
 m.invoke(null,ids,target,d); }catch(java.lang.reflect.InvocationTargetException e){MoveGate.<RuntimeException>sneaky(e.getCause());}catch(Exception e){throw new AssertionError(e);}
 }
 static void move(Store db,Set<String> ids,String target)throws Exception{
 // Exact UI-selected move lambda -> synchronized PlaylistStorage transaction.
 ck(PlaylistStorage.update(db,data->uiMove(ids,target,data)),"commit");
 }
 static LocalPlaylistData parse(Store db)throws Exception{return new LocalPlaylistData(db.raw);}
 static void order(LocalPlaylistData d,String... expected)throws Exception{ck(d.videos.length()==expected.length,"row count");for(int i=0;i<expected.length;i++)ck(expected[i].equals(d.videos.getJSONObject(i).getString("id")),"relative order "+i);}
 static void metadata(JSONObject r,long len,long posted,String why){ck(PlaylistSummary262.seconds(r.optString("length"))==len,why+" length");ck(PlaylistDates262.canonical(r)==posted,why+" posted");}
 static void same(JSONObject r,String id,String folder)throws Exception{ck(r!=null&&id.equals(r.getString("id"))&&folder.equals(r.optString("folder")),"same registration and folder");ck(r.getLong("date")==123456789L,"registration time unchanged");ck(r.getString("title").equals(id)&&r.getString("unknownFutureKey").equals("keep-"+id),"other metadata unchanged");}
 public static void main(String[] args)throws Exception{
 final long P=1700000000000L,Q=1700000001000L;
 // single selected + same video in target; donor exists only in removed row.
 Store s=new Store(raw(row("src","sm100","A","1:23",P),row("dst","sm100","B",null,0),row("other","sm200","C",null,0)));
 move(s,set("src"),"B");LocalPlaylistData d=parse(s);order(d,"dst","other");JSONObject dest=find(d,"dst");same(dest,"dst","B");metadata(dest,83,P,"unique donor survives");
 JSONObject other=find(d,"other");same(other,"other","C");ck(!other.has("length")&&!other.has("postedAt"),"unrelated unknown unchanged");
 // destination known even if source differs, never overwrite or reorder.
 s=new Store(raw(row("dst","sm100","B","2:34",Q),row("src","sm100","A","1:23",P)));move(s,set("src"),"B");d=parse(s);order(d,"dst");metadata(find(d,"dst"),154,Q,"destination priority");
 // Conflicting donors from any registration forbid guessing.
 s=new Store(raw(row("a","sm100","A","1:23",P),row("b","sm100","C","2:34",Q),row("dst","sm100","B",null,0)));move(s,set("a"),"B");d=parse(s);order(d,"b","dst");ck(!find(d,"dst").has("length")&&!find(d,"dst").has("postedAt"),"conflict remains unknown");
 // Same video selected from distinct folders into empty target; reverse winner remains.
 s=new Store(raw(row("a","sm100","A","1:23",P),row("untouched","sm200","B",null,0),row("b","sm100","C",null,0)));
 move(s,set("a","b"),"B");d=parse(s);order(d,"untouched","b");same(find(d,"b"),"b","B");metadata(find(d,"b"),83,P,"multiple selected donation");
 // No collision must not alter or populate old unknown from other arbitrary folders.
 s=new Store(raw(row("a","sm100","A",null,0),row("other","sm100","C","3:45",Q)));move(s,set("a"),"B");d=parse(s);order(d,"a","other");ck(!find(d,"a").has("length")&&!find(d,"a").has("postedAt"),"ordinary move pure");
 // One field conflict, other unambiguous; independent.
 s=new Store(raw(row("a","sm100","A","1:23",P),row("b","sm100","C","2:34",P),row("dst","sm100","B",null,0)));move(s,set("a"),"B");d=parse(s);ck(!find(d,"dst").has("length"),"length conflict unchanged");ck(PlaylistDates262.canonical(find(d,"dst"))==P,"unambiguous posted independently preserved");
 // Same-owner in-place selection + unselected winner; untouched duplicates preserve rows.
 s=new Store(raw(row("selected","sm100","B","1:23",P),row("dst","sm100","B",null,0),row("other","sm100","C",null,0)));
 move(s,set("selected"),"B");d=parse(s);order(d,"dst","other");metadata(find(d,"dst"),83,P,"same target duplicate");ck(!find(d,"other").has("length")&&!find(d,"other").has("postedAt"),"other matching folder untouched");
 // Write failure restores original raw store and identities; validated reopen.
 s=new Store(raw(row("src","sm100","A","1:23",P),row("dst","sm100","B",null,0)));String before=s.raw;s.failWrite=true;ck(!PlaylistStorage.update(s,x->uiMove(set("src"),"B",x)),"failed storage commit");ck(s.raw.equals(before)&&s.rollbacks==1,"exact rollback");order(parse(s),"src","dst");
 // Invalid target rejected before modification.
 s=new Store(before);try{PlaylistStorage.update(s,x->uiMove(set("src"),"MISSING",x));ck(false,"invalid target");}catch(Exception ex){ck(ex instanceof JSONException&&s.raw.equals(before)&&s.writes==0,"invalid target leaves store");}
 // Explicit deletion is not move; no metadata propagation.
 s=new Store(before);ck(PlaylistStorage.update(s,x->x.delete(set("src"))),"explicit delete");d=parse(s);order(d,"dst");ck(!find(d,"dst").has("length")&&!find(d,"dst").has("postedAt"),"no changes to explicit delete");
 System.out.println("ASSERTIONS "+assertions+" FAILED "+fail);if(fail!=0)System.exit(1);
 }
}
