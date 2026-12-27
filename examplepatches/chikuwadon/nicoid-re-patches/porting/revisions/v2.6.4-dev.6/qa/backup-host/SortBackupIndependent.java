package e.e.a;
import java.util.*;
import org.json.*;
public final class SortBackupIndependent {
 static final String folder="12345678-1234-1234-1234-123456789abc";
 static final String sort="nicoid_local_playlist_sort_"+folder;
 static int checks,failures;
 static void ok(boolean value,String label){checks++;if(!value){failures++;System.out.println("FAIL "+label);}}
 static String valid(String fields){return "{\"folders\":[{\"id\":\""+folder+"\",\"name\":\"Test\",\"group\":\"\"}],\"groups\":[],\"videos\":[{\"id\":\"entry-a\",\"videoId\":\"sm123\",\"url\":\"https://www.nicovideo.jp/watch/sm123\",\"folder\":\""+folder+"\""+fields+"}]}";}
 static boolean accepted(Map<String,Object> v){
  try{PlaylistBackup213.validate(v);return true;}
  catch(Exception e){return false;}
 }
 static void sorts(boolean old){
  for(int i=-1;i<=16;i++){
   Map<String,Object> p=new LinkedHashMap<>();p.put("nicoid_local_playlists_v1",valid(",\"length\":\"2:15\",\"posttime\":\"2026/11/01 01:02:03\""));p.put(sort,i);
   boolean want=i>=0&&i<=(old?3:14);
   boolean actual=accepted(p);ok(actual==want,"playlist sort "+i+" accepted="+actual);
   if(i>=4&&i<=14)System.out.println("playlist sort "+i+" accepted="+actual);
  }
  for(Object n:new Object[]{"4",4L,4.0f,Boolean.TRUE}){
   Map<String,Object> p=new HashMap<>();p.put(sort,n);ok(!accepted(p),"wrong type "+n.getClass().getSimpleName());
  }
 }
 static void unfiled(boolean old){
   String key="nicoid_local_playlist_sort_";
   for(int i=-1;i<=15;i++){
    Map<String,Object> p=new HashMap<>();p.put(key,i);
    ok(accepted(p)==(old||(i>=0&&i<=14)),"unfiled range "+i);
   }
   Map<String,Object> p=new HashMap<>();p.put(key,"3");ok(accepted(p)==old,"unfiled wrong type");
 }
 static void metadata(){
  // Missing and empty display metadata are valid and cannot be the sole export failure.
  String[] allowed={"",",\"length\":\"\",\"posttime\":\"\"",",\"length\":\"2:15\"",",\"posttime\":\"2026/11/01 01:02:03\"",",\"length\":\"2:15\",\"posttime\":\"2026/11/01 01:02:03\""};
  for(String v:allowed){
   Map<String,Object> p=new HashMap<>();String s=valid(v);p.put("nicoid_local_playlists_v1",s);ok(accepted(p),"valid metadata "+v);ok(s.equals(p.get("nicoid_local_playlists_v1")),"validate never rewrites data");
  }
  for(String v:new String[]{",\"length\":null",",\"length\":135",",\"posttime\":null",",\"posttime\":1234567890",",\"posttime\":{}"}){
   Map<String,Object> p=new HashMap<>();p.put("nicoid_local_playlists_v1",valid(v));ok(!accepted(p),"non-string metadata rejected "+v);
  }
  Map<String,Object> legacyEmpty=new HashMap<>();legacyEmpty.put("nicoid_local_playlists_v1","{}");ok(accepted(legacyEmpty),"legacy omitted arrays normalized by real data parser");
  for(String s:new String[]{"{broken","{\"folders\":\"not-array\"}",valid("").replace("sm123\"", "nonsense\"")}){
    Map<String,Object> p=new HashMap<>();p.put("nicoid_local_playlists_v1",s);ok(!accepted(p),"bad playlist structure");
  }
 }
 static Object row(String id,String len,long date)throws Exception{
   Class<?> c=Class.forName("e.e.a.BulkVideoActions215$Video");
   java.lang.reflect.Constructor<?> make=c.getDeclaredConstructor(String.class,String.class,String.class,String.class,String.class);make.setAccessible(true);
   Object x=make.newInstance(id,"https://www.nicovideo.jp/watch/"+id,"title_"+id,"owner","https://example.invalid/thumb");
   java.lang.reflect.Field l=c.getDeclaredField("length263"),d=c.getDeclaredField("posted262");l.setAccessible(true);d.setAccessible(true);l.set(x,len);d.setLong(x,date);return x;
 }
 @SuppressWarnings({"rawtypes","unchecked"}) static void bulk()throws Exception{
   String empty="{\"folders\":[{\"id\":\""+folder+"\",\"name\":\"Test\",\"group\":\"\"}],\"groups\":[],\"videos\":[]}";
   LocalPlaylistData data=new LocalPlaylistData(empty);ArrayList rows=new ArrayList();
   long date=1764547200000L;
   rows.add(row("sm111","2:15",date));rows.add(row("sm222","",0));rows.add(row("sm333",null,0));
   int[] counts=new int[2];PlaylistDates262.bulk(rows,folder,counts,data);
   ok(counts[0]==3&&counts[1]==0,"3 selected rows persisted");
   String saved=data.toString();JSONObject parsed=new JSONObject(saved);JSONArray items=parsed.getJSONArray("videos");
   ok(items.length()==3,"all three saved");
   JSONObject known=items.getJSONObject(0);ok("2:15".equals(known.optString("length")),"known length preserved");ok(known.optLong("postedAt")==date,"known date preserved as separate timestamp");
   for(int i=1;i<3;i++){JSONObject u=items.getJSONObject(i);ok(!u.has("length")||u.optString("length").isEmpty(),"unknown not invented as duration");ok(u.optLong("postedAt")==0,"unknown date not replaced with add date");}
   Map<String,Object> prefs=new HashMap<>();prefs.put("nicoid_local_playlists_v1",saved);ok(accepted(prefs),"actual bulk output valid for export");
   data=new LocalPlaylistData(saved);rows.clear();rows.add(row("sm111","",0));rows.add(row("sm222","3:45",date+1000));
   counts=new int[2];PlaylistDates262.bulk(rows,folder,counts,data);
   ok(counts[0]==0&&counts[1]==2,"duplicate count and no new identities");
   items=new JSONObject(data.toString()).getJSONArray("videos");known=items.getJSONObject(0);
   ok("2:15".equals(known.optString("length"))&&known.optLong("postedAt")==date,"less complete duplicate must not overwrite known metadata");
   JSONObject filled=items.getJSONObject(1);ok("3:45".equals(filled.optString("length"))&&filled.optLong("postedAt")==date+1000,"new known metadata backfills duplicate");
   prefs.put("nicoid_local_playlists_v1",data.toString());ok(accepted(prefs),"all actual duplicate paths validate");
 }
 static final String PLAY="nicoid_local_playlists_v1", TITLES="nicoid_video_title_overrides";
 static void roundtrip(boolean old)throws Exception{
   android.content.Context source=new android.content.Context();Prefs prefs=new Prefs();
   String payload=valid(",\"length\":\"\",\"posttime\":\"\"");
   prefs.data.put(PLAY,payload);prefs.data.put(sort,old?3:14);prefs.data.put("nicoid_local_playlist_sort_",7);prefs.data.put("app_lang","2");
   prefs.data.put("save_playback_position",true);prefs.data.put("save_cookie","TEST_NOT_SECRET_COOKIE");prefs.data.put("token","TEST_NOT_SECRET_TOKEN");prefs.data.put("user_id","TEST_NOT_SECRET_UID");
   Prefs titles=(Prefs)source.getSharedPreferences(TITLES,0);titles.data.put("sm123","custom title");
   // The actual SettingsBackup.known entry registers these string types before picking.
   // Model only this UI initialization boundary, leave actual serialization untouched.
   SettingsBackupData.TYPES.put(PLAY,"string"); SettingsBackupData.TYPES.put(TITLES,"string"); SettingsBackupData.TYPES.put("app_lang","string");
   Map<String,?> snap=PlaylistBackup213.snapshot(source,prefs);
   ok(payload.equals(snap.get(PLAY)),"snapshot keeps exact raw playlist string");
   ok(Objects.equals(snap.get(sort),old?3:14),"snapshot exact sort");
   JSONObject document=SettingsBackupData.encode(snap);JSONObject settings=document.getJSONObject("settings");
   ok(settings.has(PLAY)&&settings.has(sort)&&settings.has(TITLES),"backup includes playlist/sort/title");
   ok(settings.has("nicoid_local_playlist_sort_")!=old,"unfiled sort included only after fix");
   String encoded=document.toString();
   ok(!encoded.contains("TEST_NOT_SECRET_COOKIE")&&!encoded.contains("TEST_NOT_SECRET_TOKEN")&&!encoded.contains("TEST_NOT_SECRET_UID"),"nonportable private data excluded");
   PlaylistBackup213.prepareImport(document);Map<String,Object> decoded=SettingsBackupData.decode(document);
   ok(payload.equals(decoded.get(PLAY))&&Objects.equals(decoded.get(sort),old?3:14),"actual decode preserves playlist/sort");
   android.content.Context dst=new android.content.Context();Prefs target=new Prefs();target.data.put("untouched","keep");
   Prefs targetTitles=(Prefs)dst.getSharedPreferences(TITLES,0);targetTitles.data.put("sm999","Old title");
   ok(PlaylistBackup213.restore(dst,target,decoded),"actual settings+playlist restore succeeds");
   ok(payload.equals(target.data.get(PLAY))&&Objects.equals(target.data.get(sort),old?3:14),"restored playlist data and exact sort");
   ok("keep".equals(target.data.get("untouched"))&&"custom title".equals(targetTitles.data.get("sm123"))&&!targetTitles.data.containsKey("sm999"),"custom titles/control unchanged");
   ok(!target.data.containsKey(TITLES),"private title map not copied to default prefs");
   if(!old)ok(Objects.equals(target.data.get("nicoid_local_playlist_sort_"),7),"unfiled sort exact roundtrip");
 }
 static void failureRestore(boolean old)throws Exception{
   for(boolean withTitle:new boolean[]{false,true}){
    android.content.Context ctx=new android.content.Context();Prefs target=new Prefs();target.data.put("app_lang","old");target.data.put("save_playback_position",true);target.data.put("untouched","old-value");
    Prefs custom=(Prefs)ctx.getSharedPreferences(TITLES,0);custom.data.put("sm999","original");
    Map<String,Object> updates=new LinkedHashMap<>();updates.put("app_lang","new");updates.put("save_playback_position",false);updates.put(sort,3);
    if(withTitle)updates.put(TITLES,"{\"sm123\":\"replacement\"}");
    target.failNext=true;target.afterFailedMemoryWrite=()->{target.data.put("app_lang","concurrent");target.data.put("untouched","external");};
    ok(!PlaylistBackup213.restore(ctx,target,updates),"commit=false reported failure");
    ok("concurrent".equals(target.data.get("app_lang"))&&"external".equals(target.data.get("untouched")),"concurrent and unrelated edits survive");
    boolean restored=Boolean.TRUE.equals(target.data.get("save_playback_position"))&&!target.data.containsKey(sort);
    ok(restored!=old,"failed in-memory write restored="+restored+" old="+old);
    ok("original".equals(custom.data.get("sm999"))&&!custom.data.containsKey("sm123"),"custom title rollback");
   }
 }
 static void inertia(boolean old)throws Exception{
   android.content.Context ctx=new android.content.Context();Prefs target=new Prefs();
   String key=PlayerSettings.inertiaKey();String duration="floating_player_inertia_duration_ms";
   target.data.put(key,true);target.data.put(duration,400);
   Map<String,Object> updates=new HashMap<>();updates.put(key,false);target.failNext=true;
   ok(!PlaylistBackup213.restore(ctx,target,updates),"legacy inertia failed restore");
   ok((Boolean.TRUE.equals(target.data.get(key))&&Objects.equals(target.data.get(duration),400))!=old,"legacy implicit remove reverted only by candidate");
 }
 static void saf(boolean old)throws Exception{
   byte[] payload="test-only-content".getBytes(java.nio.charset.StandardCharsets.UTF_8);
   String[] modes={"ok","modeFile","modeArg","modeNull","permission","bothNull","writeFail","flushFail","closeFail","readDenied","readNull","readMismatch","readShort","extraByte"};
   for(String kind:modes){
    android.app.Activity a=new android.app.Activity();a.resolver.condition=kind;android.os.Handler.posted.clear();android.util.Log.messages.clear();
    boolean success=BackupExport262.picked(a,android.net.Uri.parse("content://synthetic/document"),payload);
    boolean negotiation=kind.equals("modeFile")||kind.equals("modeArg")||kind.equals("modeNull");
    boolean want=kind.equals("ok")||(!old&&negotiation)||(old&&kind.startsWith("read"))||old&&kind.equals("extraByte");
    ok(success==want,"SAF "+kind+" status "+success);
    ok(a.resolver.deletes==0,"SAF never deletes original provider document");
    int expected=(!old&&(negotiation||kind.equals("bothNull")))?2:1;
    ok(a.resolver.modes.size()==expected,"SAF "+kind+" open count");
    if(success)ok(java.util.Arrays.equals(payload,a.resolver.bytes)&&a.resolver.closed,"SAF successful bytes");
    if(!old)ok(a.resolver.readCalls==((want||kind.startsWith("read")||kind.equals("extraByte"))?1:0),"SAF readback "+kind);
    ok(android.os.Handler.posted.size()==(success?0:1),"single fallback only on failure");
    if(!old&&!success&&android.os.Handler.posted.size()==1){
      Object cb=android.os.Handler.posted.get(0);java.lang.reflect.Field field=cb.getClass().getDeclaredField("val$bytes");field.setAccessible(true);
      ok(java.util.Arrays.equals(payload,(byte[])field.get(cb)),"fallback retains exact generated bytes");
    }
    if(!old)for(String message:android.util.Log.messages)ok(!message.contains("SYNTH_PRIVATE_URI")&&!message.contains("synthetic/document"),"safe diagnostics excludes provider string");
   }
   for(android.net.Uri uri:new android.net.Uri[]{null,android.net.Uri.parse("file:///private/example"),android.net.Uri.parse("https://example.invalid/x")}){
    android.app.Activity a=new android.app.Activity();android.os.Handler.posted.clear();
    ok(!BackupExport262.picked(a,uri,payload)&&a.resolver.modes.isEmpty(),"unsupported URI never opened");
   }
   for(int size:new int[]{0,16*1024*1024+1}){android.app.Activity a=new android.app.Activity();android.os.Handler.posted.clear();ok(!BackupExport262.picked(a,android.net.Uri.parse("content://synthetic/document"),new byte[size])&&a.resolver.modes.isEmpty(),"invalid size no write");}
 }
 static void readyBoundary(boolean old)throws Exception{
   Class<?> picker=Class.forName("e.e.a.SettingsBackup$Picker");java.lang.reflect.Method ready=picker.getDeclaredMethod("hostReady252",android.app.Activity.class);ready.setAccessible(true);
   for(int sdk:new int[]{16,17,18,19,26,29,37}){
    if(old&&sdk<17)continue; // old baseline lacked this guard; supported device baseline is API26.
    android.os.Build.VERSION.SDK_INT=sdk;android.app.Activity a=new android.app.Activity();
    ok(BackupExport262.ready(a)&&Boolean.TRUE.equals(ready.invoke(null,a)),"live API"+sdk);
    ok(a.destroyedQueries==(sdk>=17?2:0),"API gate avoids unavailable methods "+sdk);
    a.finishing=true;ok(!BackupExport262.ready(a)&&Boolean.FALSE.equals(ready.invoke(null,a)),"finishing Activity rejects "+sdk);
    if(sdk>=17){a.finishing=false;a.destroyed=true;ok(!BackupExport262.ready(a)&&Boolean.FALSE.equals(ready.invoke(null,a)),"destroyed Activity rejects "+sdk);}
   }
   android.os.Build.VERSION.SDK_INT=29;
 }
 static void compact(boolean old)throws Exception{
   if(old)return;
   android.content.Context ctx=new android.content.Context();Prefs prefs=new Prefs();
   String payload=valid(",\"title\":\"日本語\",\"length\":\"\",\"posttime\":\"\"");
   prefs.data.put(PLAY,payload);prefs.data.put(sort,14);prefs.data.put("nicoid_local_playlist_sort_",7);prefs.data.put("token","TEST_ONLY_CREDENTIAL");
   Map<String,?> before=prefs.getAll();
   java.lang.reflect.Method create=BackupExport262.class.getDeclaredMethod("createBytes",android.content.Context.class,android.content.SharedPreferences.class);create.setAccessible(true);byte[] blob=(byte[])create.invoke(null,ctx,prefs);String text=new String(blob,java.nio.charset.StandardCharsets.UTF_8);
   ok(text.indexOf('\n')<0&&text.contains("日本語")&&!text.contains("TEST_ONLY_CREDENTIAL"),"shared compact UTF8 no secret");
   JSONObject doc=new JSONObject(text);PlaylistBackup213.prepareImport(doc);
   Map<String,Object> decoded=SettingsBackupData.decode(doc);
   ok(payload.equals(decoded.get(PLAY))&&Objects.equals(decoded.get(sort),14)&&Objects.equals(decoded.get("nicoid_local_playlist_sort_"),7),"shared bytes preserve exact metadata and sort");
   ok(before.equals(prefs.getAll()),"creating portable bytes never mutates stored settings");
 }
 public static void main(String[] args)throws Exception{boolean old=args.length>0&&args[0].equals("baseline");try{sorts(old);unfiled(old);metadata();bulk();roundtrip(old);failureRestore(old);inertia(old);saf(old);readyBoundary(old);compact(old);}finally{LocalPlaylists.finish();}System.out.println("checks="+checks+" failures="+failures);if(failures!=0)throw new AssertionError("unexpected backup contract");}
}
