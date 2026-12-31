package e.e.a;
import android.content.*;import android.preference.PreferenceManager;import java.lang.ref.WeakReference;import java.io.*;import java.util.*;import org.json.*;
import org.junit.*;import org.junit.runner.RunWith;import org.robolectric.*;import org.robolectric.annotation.*;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) @Config(sdk=34,manifest=Config.NONE)
public class SeriesDataCases {
 Context c;SharedPreferences prefs;
 static class Owner {final Context c;String id="sm1";final Media3VideoPlayer p=new Media3VideoPlayer();Owner(Context x){c=x;}}
 @Before public void prepare(){SessionCookies194.scope++;c=RuntimeEnvironment.getApplication();prefs=PreferenceManager.getDefaultSharedPreferences(c);prefs.edit().clear().commit();VideoDetails.gets=0;}
 static JSONObject ep(String id,boolean playable)throws Exception{return new JSONObject().put("video",new JSONObject().put("id",id).put("title",id).put("isPlayable",playable));}
 static JSONObject page(int n,JSONArray rows)throws Exception{JSONObject d=new JSONObject().put("items",rows);if(n>=0)d.put("totalCount",n);return new JSONObject().put("data",d);}
 void clear() {SeriesProgress268.restored();prefs.edit().clear().commit();}
 @Test public void playlistEnvelope()throws Exception{
   JSONObject data=new JSONObject().put("id",new JSONObject().put("type","series").put("value","123"))
       .put("meta",new JSONObject().put("ownerName","投稿者").put("title","シリーズ"))
       .put("totalCount",1).put("items",new JSONArray().put(new JSONObject().put("watchId","sm1").put("content",new JSONObject().put("id","sm1").put("title","動画"))));
   VideoDetails.response=new JSONObject().put("data",data);
   SeriesProgress268.Catalog cat=SeriesProgress268.load(c,"123",true,new NetworkTask());
   assertEquals("投稿者",cat.owner);assertEquals("シリーズ",cat.title);assertEquals("sm1",cat.episodes.get(0).id);
   for(String type:new String[]{"series","mylist"}){data.getJSONObject("id").put("type",type).put("value",type.equals("series")?"999":"123");
       try{SeriesProgress268.load(c,"123",true,new NetworkTask());fail();}catch(IOException expected){}}
   assertSame(cat,SeriesProgress268.cached("123"));
 }
 @Test public void pagingAndGeneration()throws Exception{
   NetworkTask task=new NetworkTask();VideoDetails.response=page(4,new JSONArray().put(ep("sm9",true)).put(ep("sm2",false)));
   SeriesProgress268.Catalog one=SeriesProgress268.load(c,"123",false,task);
   assertEquals(1,VideoDetails.gets);assertTrue(VideoDetails.url.endsWith("page=1"));assertFalse(one.completeList);
   assertSame(one,SeriesProgress268.load(c,"123",false,task));assertEquals(1,VideoDetails.gets);
   assertTrue(SeriesProgress268.mark(c,"sm9",true));VideoDetails.response=page(4,new JSONArray().put(JSONObject.NULL).put(ep("sm4",true)));
   SeriesProgress268.Catalog c2=SeriesProgress268.more(c,"123",task);assertEquals(2,VideoDetails.gets);assertTrue(c2.completeList);
   SeriesProgress268.ViewState v=SeriesProgress268.view(c,c2);assertEquals("sm2",v.rows.get(v.first).id);
   assertFalse(v.rows.get(v.first).available);assertEquals("sm4",v.rows.get(v.next).id);assertEquals(1,v.done);
   assertFalse(SeriesProgress268.fresh(one));assertSame(c2,SeriesProgress268.more(c,"123",task));assertEquals(2,VideoDetails.gets);
   long ticket=SeriesProgress268.begin("123",1);SessionCookies194.scope++;assertNull(SeriesProgress268.mergePage(c,"123","","",1,0,new JSONArray(),ticket));assertFalse(SeriesProgress268.fresh(c2));
   long t=SeriesProgress268.begin("123",1);assertNull(SeriesProgress268.mergePage(c,"123","","",1,2,new JSONArray().put(ep("sm1",true)).put(ep("sm1",true)),t));
   VideoDetails.response=page(-1,new JSONArray().put(ep("sm1",true)));one=SeriesProgress268.load(c,"123",true,task);assertFalse(one.completeList);assertEquals(-1,one.total);
   VideoDetails.response=page(-1,new JSONArray());c2=SeriesProgress268.more(c,"123",task);assertTrue(c2.completeList);assertEquals(1,c2.total);
   assertTrue(SeriesProgress268.mark(c,"sm1",true));v=SeriesProgress268.view(c,c2);assertEquals(-1,v.first);assertEquals(-1,v.next);
   assertTrue(SeriesProgress268.register(c,"123","A",""));assertTrue(SeriesProgress268.unregister(c,"123"));assertEquals(1,SeriesProgress268.view(c,c2).done);
   int old=VideoDetails.gets;task.stopped=true;try{SeriesProgress268.load(c,"123",true,task);fail();}catch(InterruptedIOException ignored){}assertEquals(old,VideoDetails.gets);
 }
 @Test public void historyNotProofOfEnd()throws Exception{
   VideoDetails.response=page(2,new JSONArray().put(ep("sm1",true)).put(ep("sm2",true)));
   File dir=new File(c.getFilesDir(),"nicoid");dir.mkdirs();File f=new File(dir,"history.json");try(FileWriter w=new FileWriter(f)){w.write("[{\"videourl\":\"sm1\",\"posttime\":1234}]");}
   VideoMarks119.watched(c).edit().putLong("sm2",9000).putLong("sm2_duration",9000).commit();
   SeriesProgress268.Catalog cat=SeriesProgress268.load(c,"11",true,new NetworkTask());SeriesProgress268.ViewState v=SeriesProgress268.view(c,cat);
   assertEquals(1,v.rows.get(0).state);assertEquals(0,v.rows.get(0).position);assertEquals(8000,v.rows.get(1).position);assertEquals(1,v.rows.get(1).state);assertEquals(1234,v.lastViewed);
   assertTrue(SeriesProgress268.mark(c,"sm1",false));assertEquals(0,SeriesProgress268.view(c,cat).rows.get(0).state);assertTrue(f.exists());
 }
 @Test public void actualEndOnlyAndSamePlaybackGeneration()throws Exception{
   clear();Owner o=new Owner(c);QueueSession265.State s=new QueueSession265.State();s.owner=new WeakReference<>(o);s.engine=new WeakReference<>(o.p);
   SeriesProgress268.observe("sm1","123");SeriesProgress268.playerState(s,o.p,4); // unattested END
   SeriesProgress268.playerState(s,o.p,3);s.order.occ++;SeriesProgress268.playerState(s,o.p,4); // stale occurrence
   SeriesProgress268.playerState(s,o.p,3);o.p.terminalSeekD5=true;SeriesProgress268.playerState(s,o.p,4);o.p.terminalSeekD5=false;
   SeriesProgress268.playerState(s,o.p,3);SeriesProgress268.playerState(s,o.p,1);SeriesProgress268.playerState(s,o.p,4); // released source
   drain();assertNull(prefs.getString(SeriesProgress268.MARKS,null));
   SeriesProgress268.playerState(s,o.p,3);SeriesProgress268.playerState(s,o.p,4);drain();assertEquals("[\"2sm1\"]",prefs.getString(SeriesProgress268.MARKS,""));
   SeriesProgress268.mark(c,"sm1",false);SeriesProgress268.playerState(s,o.p,3);SeriesProgress268.playerState(s,o.p,4);drain();assertEquals("[\"0sm1\"]",prefs.getString(SeriesProgress268.MARKS,""));
   clear();SeriesProgress268.playerState(s,o.p,3);SeriesProgress268.playerState(s,o.p,4);drain();assertNull(prefs.getString(SeriesProgress268.MARKS,null));
   SeriesProgress268.observe("sm1","123");synchronized(FeatureBackup272.LOCK){SeriesProgress268.playerState(s,o.p,3);SeriesProgress268.playerState(s,o.p,4);SeriesProgress268.restored();}
   drain();assertNull(prefs.getString(SeriesProgress268.MARKS,null));assertTrue(SeriesProgress268.saved(c).isEmpty());
 }
 static void drain()throws Exception{java.lang.reflect.Field w=SeriesProgress268.class.getDeclaredField("WRITE");w.setAccessible(true);((java.util.concurrent.ExecutorService)w.get(null)).submit(()->{}).get(5,java.util.concurrent.TimeUnit.SECONDS);}
}
