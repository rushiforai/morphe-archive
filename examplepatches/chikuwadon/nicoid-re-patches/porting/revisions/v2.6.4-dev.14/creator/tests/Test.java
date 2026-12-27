package e.e.a;
import android.app.*;
import android.os.*;
import android.view.View;
import org.json.*;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;

public class Test {
 public static int errors,opens,n;public static String last;
 public static void post(Runnable r){MultiTabs227.MAIN.post(r);}
 static void check(boolean b){n++;if(!b)throw new AssertionError("check "+n);}
 static JSONObject video(String id,String owner,String channel)throws Exception{
   JSONObject j=new JSONObject().put("video",new JSONObject().put("id",id));
   if(owner!=null)j.put("owner",new JSONObject().put("id",owner));
   if(channel!=null)j.put("channel",new JSONObject().put("id",channel));
   return j;
 }
 static Activity host(){Activity a=new Activity();TabRoutes228.foreground=new WeakReference<>(a);return a;}
 static void menu(Activity a,String id)throws Exception{Constructor<?> c=UploaderMenu277.class.getDeclaredConstructor(Activity.class,String.class);c.setAccessible(true);((Runnable)c.newInstance(a,id)).run();}
 static void done(){NetworkTask.pump();MultiTabs227.MAIN.drain();}
 static void change(){SessionCookies194.epoch++;}
 static void baseline()throws Exception{Activity a=host();menu(a,"sm1");check(a.starts==1&&opens==0);System.out.println("dev13 cold: native info launches=1, direct creator launches=0");}
 static class Frag {Activity b0;Bundle i0;Frag(Activity a,String video){b0=a;i0=new Bundle();i0.putString("videoId",video);i0.putString("videoUserId","999");}}
 static com.sauzask.nicoid.NicoidVideoInfoActivity legacy(Activity original,String id)throws Exception{
   TabRoutes228.foreground=new WeakReference<>(original);
   UploaderMenu277.legacyOpen314(original,id,SessionCookies194.epoch);
   com.sauzask.nicoid.NicoidVideoInfoActivity a=new com.sauzask.nicoid.NicoidVideoInfoActivity();
   a.intent=original.intent;TabRoutes228.foreground=new WeakReference<>(a);return a;
 }
 static void candidate()throws Exception{
   Activity a=host();MultiTabs227.Host h=new MultiTabs227.Host();h.currentId="tab";MultiTabs227.HOSTS.put(a,h);
   VideoMetadata192.response=video("sm1","123",null);
   menu(a,"sm1");check(a.starts==0&&opens==0&&AlertDialog.shown!=null&&a.app.callbacks.size()==1);
   menu(a,"sm1");check(NetworkTask.work.size()==1);done();check(opens==1&&last.endsWith("/123")&&VideoMetadata192.fetch==1&&a.starts==0&&a.app.callbacks.isEmpty()&&AlertDialog.shown==null);
   menu(a,"sm1");check(opens==2&&VideoMetadata192.fetch==1&&AlertDialog.shown==null);
   change();menu(a,"sm1");done();check(opens==3&&VideoMetadata192.fetch==2);
   SystemClock.now+=31001;menu(a,"sm1");done();check(VideoMetadata192.fetch==3);
   VideoMetadata192.response=video("sm2","111","ch456");menu(a,"sm2");done();check(last.equals("ch456")&&a.starts==0);
   VideoMetadata192.response=video("sm9","333",null);
   int op=opens; menu(a,"sm3");done();check(opens==op&&a.starts==0);
   // account and tab generation changes discard pending result and no cache insertion.
   VideoMetadata192.response=video("sm4","222",null);menu(a,"sm4");NetworkTask.pump();change();MultiTabs227.MAIN.drain();check(opens==op&&a.app.callbacks.isEmpty());
   menu(a,"sm4");NetworkTask.pump();h.generation++;MultiTabs227.MAIN.drain();check(opens==op&&a.app.callbacks.isEmpty());
   menu(a,"sm4");a.app.pause(a);done();check(opens==op&&AlertDialog.shown==null&&a.app.callbacks.isEmpty());
   menu(a,"sm4");AlertDialog.shown.dismiss();done();check(opens==op&&AlertDialog.shown==null);
   menu(a,"sm4");done();check(opens==op+1&&last.endsWith("/222"));op=opens;
   VideoMetadata192.failure=new java.io.IOException("HTTP 403");SessionCookies194.signed=false;menu(a,"sm5");done();check(a.starts==0&&opens==op&&AlertDialog.shown==null);
   SessionCookies194.signed=true;change();menu(a,"sm5");done();check(a.starts==1&&opens==op&&a.intent.component.equals("com.sauzask.nicoid.NicoidVideoInfoActivity"));
   VideoMetadata192.failure=new java.io.IOException("HTTP 429");menu(a,"sm6");done();check(a.starts==1&&opens==op);
   VideoMetadata192.failure=null;VideoMetadata192.response=video("sm7","555",null);menu(a,"sm7");Activity x=host();done();check(opens==op);
   TabRoutes228.foreground=new WeakReference<>(a);
   // Exact metadata and restrictions (actual projected creator() and DetailData.matchesWatch).
   check("u:12".equals(UploaderResolve314.creator("sm7",video("sm7","12",null))));
   check("ch78".equals(UploaderResolve314.creator("sm7",video("sm7","12","78"))));
   check(UploaderResolve314.creator("sm7",video("sm6","12",null))==null);
   check(UploaderResolve314.creator("sm7",video("sm7","12","bad"))==null);
   check(UploaderResolve314.creator("sm7",video("sm7","../../",null))==null);
   JSONObject restricted=video("sm7","12",null).put("reasonCode","HARMFUL_VIDEO");
   check(UploaderResolve314.creator("sm7",restricted)==null);
   JSONObject paid=video("sm7","12",null).put("payment",new JSONObject().put("video",new JSONObject().put("isPpv",true)));
   check(UploaderResolve314.creator("sm7",paid)==null);
   JSONObject alias=video("so78","12",null).put("client",new JSONObject().put("watchId","786"));
   check("u:12".equals(UploaderResolve314.creator("786",alias)));
   check(UploaderResolve314.creator("sm7",video("sm7","0",null))==null);
   check(UploaderResolve314.creator("sm7",video("sm7","12","ch0"))==null);
   check(UploaderResolve314.creator("sm7",video("sm7","12",null).put("channel","malformed"))==null);
   check("u:12".equals(UploaderResolve314.creator("sm7",video("sm7","12",null).put("reasonCode",JSONObject.NULL))));
   // Actual old fallback callback must match request, token, foreground, epoch and serial.
   com.sauzask.nicoid.NicoidVideoInfoActivity info=legacy(a,"sm88");
   int nopen=opens;
   UploaderMenu277.onDetails(new Frag(info,"sm89"),new View()); MultiTabs227.MAIN.drain();check(opens==nopen);
   info=legacy(a,"sm88");UploaderMenu277.onDetails(new Frag(info,"sm88"),new View()); change(); MultiTabs227.MAIN.drain();check(opens==nopen);
   info=legacy(a,"sm88");UploaderMenu277.onDetails(new Frag(info,"sm88"),new View()); UploaderMenu277.invalidateLegacy314();MultiTabs227.MAIN.drain();check(opens==nopen);
   info=legacy(a,"sm88");TabRoutes228.foreground=new WeakReference<>(a);UploaderMenu277.onDetails(new Frag(info,"sm88"),new View());TabRoutes228.foreground=new WeakReference<>(info);MultiTabs227.MAIN.drain();check(opens==nopen+1&&last.endsWith("/999")&&info.finished==1);
   TabRoutes228.foreground=new WeakReference<>(a);
   VideoMetadata192.response=video("sm90","12","bad");int oldStarts=a.starts;
   menu(a,"sm90");done();check(a.starts==oldStarts);
   VideoMetadata192.failure=new java.io.IOException("Missing video metadata");menu(a,"sm91");done();check(a.starts==oldStarts);
   VideoMetadata192.failure=new java.io.IOException("Request rejected");menu(a,"sm92");done();check(a.starts==oldStarts);
   VideoMetadata192.failure=null;
   // LRU bound independent of the normal list's cache. No new request on 12 retained, 13th evicts oldest.
   change();int f=VideoMetadata192.fetch;
   for(int i=1;i<=13;i++){String id="sm"+(100+i);VideoMetadata192.response=video(id,"123",null);menu(a,id);done();}
   check(VideoMetadata192.fetch==f+13);menu(a,"sm102");check(VideoMetadata192.fetch==f+13);
   VideoMetadata192.response=video("sm101","123",null);menu(a,"sm101");done();check(VideoMetadata192.fetch==f+14);
   System.out.println("dev14 cold: native info launches=0, guest metadata=1, direct creator launches=1. Warm: metadata=0. "+n+" checks passed");
 }
 public static void main(String[] args)throws Exception{if(args[0].equals("before"))baseline();else candidate();}
}
