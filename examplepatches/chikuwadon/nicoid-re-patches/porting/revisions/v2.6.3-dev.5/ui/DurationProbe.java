package e.e.a;
import java.util.*;import org.json.*;import java.lang.reflect.*;
public class DurationProbe{
 public static final class Row {public String y="owner"; public HashMap<String,Object> data=new HashMap<String,Object>();public Object a(String s){return data.get(s);}
  Row(String id,String len){data.put("isselect",true);data.put("videourl","https://www.nicovideo.jp/watch/"+id);data.put("title",id);data.put("thumbnail","");data.put("length",len);}
 }
 static int n; static void ok(boolean b,String why){n++;if(!b)throw new AssertionError(why);}
 static void add(LocalPlaylistData d,String folder,String id,String len)throws Exception{
  DurationBridge.add(folder,"https://www.nicovideo.jp/watch/"+id,id,"","",new Row(id,len),d);
 }
 static JSONObject row(LocalPlaylistData d,String folder,String id)throws Exception{
  for(int i=0;i<d.videos.length();i++){JSONObject j=d.videos.getJSONObject(i);if(id.equals(j.optString("videoId")) && folder.equals(j.optString("folder")))return j;}return null;
 }
 public static void main(String[] args)throws Exception{
  boolean before=args[0].equals("old");
  LocalPlaylistData d=new LocalPlaylistData("{}");String f=d.folder("A"),g=d.folder("B"),h=d.folder("C");
  add(d,f,"sm111","2:15");JSONObject j=row(d,f,"sm111");String key=j.getString("id");long dt=j.getLong("date");
  add(d,f,"sm111","");String got=j.optString("length");ok(d.videos.length()==1,"duplicate");ok(j.getString("id").equals(key)&&j.getLong("date")==dt,"stable entry ID and timestamp");
  if(before){ok(got.isEmpty(),"dev4 single duplicate erased duration");System.out.println("dev.4 reproduces duplicate registration erasing 2:15 ("+n+")");return;}
  ok(got.equals("2:15"),"single unknown cannot erase saved duration");
  add(d,f,"sm111","99:99");ok(j.getString("length").equals("2:15"),"invalid candidate must not replace known");
  add(d,f,"sm222","");add(d,g,"sm222","2:01");add(d,h,"sm222","3:00");add(d,f,"so333","");add(d,g,"so333","9:00");
  add(d,f,"sm444","0:00");add(d,f,"sm555","2:59");add(d,h,"sm444","");
  Map<String,Long> disk=new HashMap<String,Long>();
  ok(DurationBridge.fill(d.videos,disk)==1,"unambiguous donor only");
  ok(row(d,f,"so333").getString("length").equals("9:00"),"matching cross-folder donor");ok(PlaylistSummary262.seconds(row(d,f,"sm222").optString("length"))<0,"conflict remains unknown");
  disk.put("sm222",300L);disk.put("sm444",3661L);disk.put("sm555",10L);ok(DurationBridge.fill(d.videos,disk)==3,"positive cache wins, fills duplicates, only blanks");
  ok(j.getString("length").equals("2:15")&&row(d,f,"sm555").getString("length").equals("2:59"),"known not overwritten");ok(row(d,f,"sm222").getString("length").equals("5:00"),"cache first");ok(row(d,h,"sm444").getString("length").equals("1:01:01"),"format >1 hour");ok(DurationBridge.fill(d.videos,disk)==0,"idempotent");
  int cp=PlaylistTransfer100.transfer(d.folders,d.videos,Arrays.asList(key),f,g,true);ok(cp==1 && row(d,g,"sm111").getString("length").equals("2:15")&&!key.equals(row(d,g,"sm111").getString("id")),"copy creates distinct registration preserving length");
  int mv=PlaylistTransfer100.transfer(d.folders,d.videos,Arrays.asList(key),f,h,false);ok(mv==1&&key.equals(row(d,h,"sm111").getString("id"))&&row(d,f,"sm111")==null,"move keeps identity");ok(row(d,h,"sm111").getString("length").equals("2:15"),"move preserves length");
  String persisted=d.toString(); LocalPlaylistData back=new LocalPlaylistData(persisted);
  ok(back.videos.length()==d.videos.length()&&row(back,h,"sm444").getString("length").equals("1:01:01"),"restart validated store");
  long[] total=(long[])PlaylistSummary262.index(back.videos).get(h);ok(total[0]==3&&total[1]==3&&total[2]==180+3661+135,"all known total");
  add(back,h,"sm666","");long[] partial=(long[])PlaylistSummary262.index(back.videos).get(h);ok(partial[0]==4&&partial[1]==3,"unknown never counted as zero in complete summary");
  // Real multipick storage entry: both recognized and missing source metadata,
  // preservation on duplicate and replacement of a historical zero placeholder.
  LocalPlaylistData bulk=new LocalPlaylistData("{}"); String bf=bulk.folder("Bulk");
  BulkVideoActions215$Video v=new BulkVideoActions215$Video("sm771","https://www.nicovideo.jp/watch/sm771","A","","");
  BulkVideoActions215$Video u=new BulkVideoActions215$Video("sm772","https://www.nicovideo.jp/watch/sm772","B","","");
  v.length263="7:00";u.length263="";ArrayList list=new ArrayList();list.add(v);list.add(u);
  PlaylistDates262.bulk(list,bf,new int[2],bulk);ok(bulk.videos.length()==2&&row(bulk,bf,"sm771").getString("length").equals("7:00"),"multi selection duration persisted");ok(row(bulk,bf,"sm772").optString("length").equals(""),"multi unknown remains unknown");
  row(bulk,bf,"sm772").put("length","0:00");v.length263="";u.length263="0:31";PlaylistDates262.bulk(list,bf,new int[2],bulk);
  ok(bulk.videos.length()==2&&row(bulk,bf,"sm771").getString("length").equals("7:00")&&row(bulk,bf,"sm772").getString("length").equals("0:31"),"multi duplicate/zero handling");
  Map<String,Object> backup=new HashMap<String,Object>();backup.put("nicoid_local_playlists_v1",bulk.toString());
  PlaylistBackup213.validate(backup);LocalPlaylistData imported=new LocalPlaylistData((String)backup.get("nicoid_local_playlists_v1"));ok(row(imported,bf,"sm772").getString("length").equals("0:31"),"real backup validation + parsed imported store");
  final Map<String,Object> prefsData=new HashMap<String,Object>();
  final ClassLoader loader=DurationProbe.class.getClassLoader();
  final Object ed=Proxy.newProxyInstance(loader,new Class[]{android.content.SharedPreferences.Editor.class},new InvocationHandler(){public Object invoke(Object x,Method m,Object[] args){String name=m.getName();if(name.equals("commit"))return true;if(name.startsWith("put")){prefsData.put((String)args[0],args[1]);return x;}if(name.equals("remove")){prefsData.remove(args[0]);return x;}throw new AssertionError(name);}});
  android.content.SharedPreferences prefs=(android.content.SharedPreferences)Proxy.newProxyInstance(loader,new Class[]{android.content.SharedPreferences.class},new InvocationHandler(){public Object invoke(Object x,Method m,Object[] args){String name=m.getName();if(name.equals("edit"))return ed;if(name.equals("getAll"))return prefsData;if(name.equals("contains"))return prefsData.containsKey(args[0]);throw new AssertionError(name);}});
  try{ok(PlaylistBackup213.restore(null,prefs,backup),"public restore via actual writer + SettingsBackup.apply");LocalPlaylistData restored=new LocalPlaylistData((String)prefsData.get("nicoid_local_playlists_v1"));long[] rt=(long[])PlaylistSummary262.index(restored.videos).get(bf);ok(rt[0]==2&&rt[1]==2&&rt[2]==451,"restored sum and exact count");}
  finally{Field wf=LocalPlaylists.class.getDeclaredField("WRITES");wf.setAccessible(true);((java.util.concurrent.ExecutorService)wf.get(null)).shutdownNow();}
  JSONArray unsafe=new JSONArray();for(String bad:new String[]{"","not-id","sm999"}){String broken="https://www.nicovideo.jp/watch/so222";unsafe.put(new JSONObject().put("videoId",bad).put("url",broken).put("length","1:24"));unsafe.put(new JSONObject().put("videoId",bad).put("url",broken).put("length",""));disk.put(bad,84L);}
  ok(DurationBridge.fill(unsafe,disk)==0,"empty/malformed/mismatched donor is ignored");
  System.out.println("PASS "+n+" product-DEX duration, single/duplicate, cache/collision, copy/move, restart, sums");
 }
}
