"""Execute actual MPP Creator resolver/menu definitions on a host with controlled UI/network/account doubles."""
from pathlib import Path
import sys, subprocess, tempfile, zipfile
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
before,after,ecj,jsonjar=map(Path,sys.argv[1:5])
S={
'android/content/Context':'public class Context{}',
'android/content/DialogInterface':'public interface DialogInterface{interface OnDismissListener{void onDismiss(DialogInterface d);}interface OnClickListener{void onClick(DialogInterface d,int which);}}',
'android/content/SharedPreferences':'public interface SharedPreferences{boolean getBoolean(String key,boolean fallback);}',
'android/content/Intent':'''public class Intent{
 public static final String ACTION_VIEW="android.intent.action.VIEW";public String data,component;
 private final java.util.Map<String,String> extras=new java.util.HashMap<>();
 public Intent(String action,android.net.Uri u){data=u.toString();}
 public Intent setClassName(Context a,String c){component=c;return this;}
 public Intent putExtra(String k,String v){extras.put(k,v);return this;}
 public String getDataString(){return data;}public String getStringExtra(String key){return extras.get(key);}
 public void removeExtra(String k){extras.remove(k);}
}''',
'android/content/ActivityNotFoundException':'public class ActivityNotFoundException extends RuntimeException{}',
'android/R':'public final class R{public static final class string{public static final int cancel=17039360;}}',
'android/net/Uri':'''public class Uri{
 final String value;private Uri(String v){value=v;}public static Uri parse(String v){return new Uri(v);}
 public String toString(){return value;}public String getHost(){return java.net.URI.create(value).getHost();}
 public java.util.List<String> getPathSegments(){return java.util.Arrays.asList(java.net.URI.create(value).getPath().substring(1).split("/"));}
}''',
'android/os/Build':'public final class Build{public static class VERSION{public static int SDK_INT=34;}}',
'android/os/Bundle':'public class Bundle{public java.util.Map<String,String> m=new java.util.HashMap<>();public String getString(String k){return m.get(k);}public void putString(String k,String v){m.put(k,v);}}',
'android/os/SystemClock':'public final class SystemClock{public static long now=1000;public static long elapsedRealtime(){return now;}}',
'android/os/Looper':'public final class Looper{static Looper instance=new Looper();public static boolean main=true;public static Looper getMainLooper(){return instance;}public static Looper myLooper(){return main?instance:null;}}',
'android/os/Handler':'public class Handler{public java.util.ArrayDeque<Runnable> q=new java.util.ArrayDeque<>();public boolean post(Runnable r){q.add(r);return true;}public void drain(){while(!q.isEmpty())q.remove().run();}}',
'android/app/Application':'''public class Application extends android.content.Context{
 public java.util.ArrayList<ActivityLifecycleCallbacks> callbacks=new java.util.ArrayList<>();
 public interface ActivityLifecycleCallbacks{void onActivityCreated(Activity a,android.os.Bundle b);void onActivityStarted(Activity a);void onActivityResumed(Activity a);void onActivityPaused(Activity a);void onActivityStopped(Activity a);void onActivitySaveInstanceState(Activity a,android.os.Bundle b);void onActivityDestroyed(Activity a);}
 public void registerActivityLifecycleCallbacks(ActivityLifecycleCallbacks c){callbacks.add(c);}
 public void unregisterActivityLifecycleCallbacks(ActivityLifecycleCallbacks c){callbacks.remove(c);}
 public void pause(Activity a){for(ActivityLifecycleCallbacks c:new java.util.ArrayList<>(callbacks))c.onActivityPaused(a);}
}''',
'android/app/Activity':'''public class Activity extends android.content.Context{
 public final Application app=new Application();public int starts,finished;
 public boolean dead=false;public android.content.Intent intent;
 public boolean isFinishing(){return finished>0;}public boolean isDestroyed(){return dead;}
 public Application getApplication(){return app;}
 public android.content.Intent getIntent(){return intent;}public void startActivity(android.content.Intent i){starts++;intent=i;}
 public void finish(){finished++;}
}''',
'android/app/AlertDialog':'''public class AlertDialog implements android.content.DialogInterface{
 public static AlertDialog shown;public static int shows,closes;public android.content.DialogInterface.OnDismissListener listener;
 public static class Builder{public Builder setTitle(CharSequence title){return this;}public Builder setView(android.view.View v){return this;}public Builder setNegativeButton(int id,android.content.DialogInterface.OnClickListener l){return this;}public AlertDialog create(){return new AlertDialog();}}
 public void setCancelable(boolean b){}public void setOnDismissListener(android.content.DialogInterface.OnDismissListener l){listener=l;}
 public void show(){shown=this;shows++;}
 public void dismiss(){if(shown==this){shown=null;closes++;}if(listener!=null)listener.onDismiss(this);}
}''',
'android/view/View':'public class View{public View(){}public void setContentDescription(CharSequence s){}public boolean post(Runnable r){e.e.a.Test.post(r);return true;}}',
'android/view/Gravity':'public final class Gravity{public static final int CENTER=17;}',
'android/view/ViewGroup':'public class ViewGroup extends View{public static class LayoutParams{}}',
'android/widget/FrameLayout':'public class FrameLayout extends android.view.ViewGroup{public FrameLayout(android.content.Context c){}public void setPadding(int a,int b,int c,int d){}public static class LayoutParams extends android.view.ViewGroup.LayoutParams{public LayoutParams(int a,int b,int c){}}public void addView(android.view.View v,android.view.ViewGroup.LayoutParams p){}}',
'android/widget/ProgressBar':'public class ProgressBar extends android.view.View{}',
'android/widget/Toast':'public class Toast{public static Toast makeText(android.content.Context c,CharSequence s,int n){return new Toast();}public void show(){e.e.a.Test.errors++;}}',
'android/util/LruCache':'''public class LruCache<K,V>{
 private final java.util.LinkedHashMap<K,V> m=new java.util.LinkedHashMap<>(16,.75f,true);
 private final int max;public LruCache(int n){max=n;}public V get(K k){return m.get(k);}
 public V put(K k,V v){V old=m.put(k,v);while(m.size()>max)m.remove(m.keySet().iterator().next());return old;}public void evictAll(){m.clear();}
}''',
'android/view/Menu':'public interface Menu{MenuItem add(int g,int i,int o,CharSequence s);}',
'android/view/MenuItem':'public interface MenuItem{}',
'e/e/a/MenuOptions119':'public class MenuOptions119{static android.content.SharedPreferences prefs(android.content.Context c){return (k,v)->v;}static String key(int n){return "k";}}',
'e/e/a/ListActions':'public class ListActions{static class Action{int id;Action(android.view.MenuItem i,Runnable r){}}}',
'e/e/a/PanelUi':'public class PanelUi{static int dp(android.content.Context c,int n){return n;}static String tr(android.content.Context c,String a,String b,String d){return a;}}',
'e/e/a/FeedbackHud219':'public class FeedbackHud219{static android.widget.Toast makeText(android.content.Context c,CharSequence t,int n){return new android.widget.Toast();}}',
'e/e/a/UiDialogs':'public class UiDialogs{static android.app.AlertDialog.Builder builder(android.content.Context c){return new android.app.AlertDialog.Builder();}static void show(android.app.AlertDialog d){d.show();}}',
'e/e/a/LoadingMotion314':'public class LoadingMotion314{static android.widget.ProgressBar create(android.content.Context c){return new android.widget.ProgressBar();}}',
'e/e/a/SessionCookies194':'public class SessionCookies194{static long epoch=1;static boolean signed=true;static long generation314(android.content.Context c){return epoch;}static boolean hasSession257(android.content.Context c){return signed;}}',
'e/e/a/TabRoutes228':'public class TabRoutes228{static java.lang.ref.WeakReference<android.app.Activity> foreground=new java.lang.ref.WeakReference<>(null);}',
'e/e/a/MultiTabs227':'public class MultiTabs227{static java.util.Map<android.app.Activity,Host> HOSTS=new java.util.HashMap<>();static android.os.Handler MAIN=new android.os.Handler();static class Host{int generation;String currentId;}}',
'e/e/a/NetworkTask':'''public class NetworkTask{
 static java.util.ArrayDeque<NetworkTask> work=new java.util.ArrayDeque<>();boolean cancelled;Runnable r;
 void cancel(){cancelled=true;}boolean cancelled(){return cancelled;}
 void start(java.util.concurrent.ExecutorService e,Runnable r){this.r=r;work.add(this);}
 static void pump(){android.os.Looper.main=false;while(!work.isEmpty()){NetworkTask t=work.remove();if(!t.cancelled)t.r.run();}android.os.Looper.main=true;}
}''',
'e/e/a/VideoDetails':'public class VideoDetails{static java.util.concurrent.ExecutorService access$4(){return null;}static void open(android.content.Context c,String url){Test.last=url;Test.opens++;}}',
'e/e/a/ChannelPage':'public class ChannelPage{static void launch(android.content.Context c,org.json.JSONObject j){Test.last=j.optString("id");Test.opens++;}}',
'e/e/a/VideoMetadata192':'public class VideoMetadata192{static int fetch;static org.json.JSONObject response;static java.io.IOException failure;static org.json.JSONObject watch(String id,NetworkTask n)throws Exception{fetch++;if(failure!=null)throw failure;return response;}}',
'e/e/a/Review181':'public class Review181{static org.json.JSONObject latest(){return null;}static Object field(Object o,String key)throws Exception{java.lang.reflect.Field f=o.getClass().getDeclaredField(key);f.setAccessible(true);return f.get(o);}}',
'e/e/a/PaidVideos':'public class PaidVideos{static boolean watchRequired(org.json.JSONObject j){org.json.JSONObject p=j.optJSONObject("payment");if(p==null)return false;org.json.JSONObject v=p.optJSONObject("video");return v!=null&&(v.optBoolean("isPpv")||v.optBoolean("isAdmission")||v.optBoolean("isPremium")||v.optBoolean("isContinuationBenefit"));}}',
'com/sauzask/nicoid/NicoidVideoInfoActivity':'public class NicoidVideoInfoActivity extends android.app.Activity{}',
}
def raw(p):
 return zipfile.ZipFile(p).read('nicoid/helpers.mpe') if zipfile.is_zipfile(p) else p.read_bytes()
for label, asset in [('before',before),('after',after)]:
 with tempfile.TemporaryDirectory() as td:
  d=Path(td);out=d/'out';out.mkdir();src=d/'src'
  wanted={'e/e/a/UploaderMenu277','e/e/a/UploaderMenu277$Deliver','e/e/a/DetailData'}
  if label=='after':wanted.add('e/e/a/UploaderResolve314')
  got=set()
  for c in DexFile(raw(asset)).classes:
   name=c.name.decode()
   if name in wanted:
    p=out/(name+'.class');p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(writeclass.toClassFile(c,options.NONE));got.add(name)
  if got!=wanted and wanted-got=={'e/e/a/DetailData'}:
   for c in DexFile(raw(before)).classes:
    if c.name.decode()=='e/e/a/DetailData':
     p=out/'e/e/a/DetailData.class';p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(writeclass.toClassFile(c,options.NONE));got.add('e/e/a/DetailData')
  assert wanted==got,(wanted,got)
  for k,v in S.items():
   p=src/(k+'.java');p.parent.mkdir(parents=True,exist_ok=True);p.write_text('package '+k.rsplit('/',1)[0].replace('/','.')+';\n'+v)
  test=(Path(__file__).with_name('Test.java').read_text())
  if label=='before':
   a=test.index(' static class Frag ')
   b=test.index(' public static void main',a)
   test=test[:a]+test[b:]
   test=test.replace('candidate();','throw new AssertionError();')
  probe=src/'e/e/a/Test.java';probe.write_text(test)
  cp=f'{out}:{jsonjar}'
  subprocess.run(['java','-jar',str(ecj),'-1.8','-proc:none','-nowarn','-cp',cp,'-d',str(out),*map(str,src.rglob('*.java'))],check=True)
  subprocess.run(['java','-Xverify:all','-cp',cp,'e.e.a.Test',label],check=True)
