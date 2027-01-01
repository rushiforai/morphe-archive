"""Exercise actual emitted Shorts feed control flow and recommendation JSON parsing
against deterministic HTTP responses; UI, scheduler, credential access and Android
platform methods are limited doubles. No external network or new dependencies.
Run with the standard 6 current candidate verification arguments.
"""
from pathlib import Path
import sys,subprocess,re,tempfile,json
parent,candidate,cache,helper,material,native=map(Path,sys.argv[1:])
root=Path(__file__).resolve().parent
repo=Path(__file__).resolve().parents[4]
sys.path.insert(0,str(repo/'porting/tests'))
from current_runtime_regression import test_inputs,CACHE_MANIFEST
projector=test_inputs(cache,json.loads(CACHE_MANIFEST.read_text()))
android=cache/'deps/api28.jar'
temp=tempfile.TemporaryDirectory(dir=candidate.parent)
work=Path(temp.name)
src=work/'smali/e/e/a';src.mkdir(parents=True,exist_ok=True)
methods={
 'ModernShorts':{'<clinit>','append','cancelRequest','cancelPrefetch277','clearSearch','cooldown277','complete','cookie','fillInitialHome','lambda$2','lambda$9','lambda$12','lambda$28','lambda$29','launch','loadFeed','loadMoreHome','log','remember','renderHome','request','scopeHome277','thumbnail'},
 'ModernShorts$Item':None,'ModernShorts$Feed':None,'ModernShorts$State':None,'ModernShorts$Home':None,'ModernShorts$Result':None,
 'ModernShorts$$ExternalSyntheticLambda7':None,'ModernShorts$$ExternalSyntheticLambda8':None,'ModernShorts$$ExternalSyntheticLambda10':None,'ModernShorts$$ExternalSyntheticLambda28':None,'ModernShorts$$ExternalSyntheticLambda29':None,
 'ShortsBrowser':{'<clinit>','appended','commentCount277','date','filters','firstIndex277','lambda$static$0','lambda$static$1','lambda$static$2','merge','nextAnchor','randomRank','response'},
 'ShortsBrowser$1':None,'ShortsBrowser$$ExternalSyntheticLambda3':None,'ShortsBrowser$$ExternalSyntheticLambda4':None,'ShortsBrowser$$ExternalSyntheticLambda5':None
}
# Test-only leaves (not counted as product validation).
bridge={
 'cookie':'.registers 1\n    invoke-static {}, Le/e/a/FeedFixture;->account()Ljava/lang/String;\n    move-result-object v0\n    return-object v0',
 'renderHome':'.registers 3\n    invoke-static {p0,p1,p2}, Le/e/a/FeedFixture;->render(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V\n    return-void',
 'launch':'.registers 3\n    invoke-static {p0,p1,p2}, Le/e/a/FeedFixture;->launch(Ljava/lang/Object;Ljava/lang/Object;I)V\n    return-void',
 'log':'.registers 1\n    return-void'
}
# Need lambda$8 as a possible resumeRequest (not invoked in fixture, but valid).
methods['ModernShorts'].add('lambda$8')
for owner,wanted in methods.items():
 path=helper/'e/e/a'/(owner+'.smali')
 s=path.read_text()
 def f(m):
  name=m.group().splitlines()[0].rsplit(' ',1)[-1].split('(')[0]
  if wanted is not None and name not in wanted:return ''
  if owner=='ShortsBrowser' and name=='<clinit>':return m.group().splitlines()[0]+'\n    .registers 1\n    new-instance v0, Ljava/util/WeakHashMap;\n    invoke-direct {v0}, Ljava/util/WeakHashMap;-><init>()V\n    sput-object v0, Le/e/a/ShortsBrowser;->randomSeeds:Ljava/util/WeakHashMap;\n    return-void\n.end method'
  if owner=='ModernShorts' and name in bridge:return m.group().splitlines()[0]+'\n    '+bridge[name]+'\n.end method'
  return m.group()
 s=re.sub(r'(?ms)^\.method [^\n]+\n.*?^\.end method',f,s)
 (src/(owner+'.smali')).write_text(s)
subprocess.run(['java','-cp',str(cache/'new/*'),'com.android.tools.smali.smali.Main','assemble','--api','26','-o',str(work/'test.dex'),str(work/'smali')],check=True)
sys.path.insert(0,str(projector))
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
proj=work/'proj';proj.mkdir(exist_ok=True)
for c in DexFile((work/'test.dex').read_bytes()).classes:
 c.parseData();n=c.name.decode();p=proj/(n+'.class');p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(writeclass.toClassFile(c,options.NONE))
# Stub sources include only platform/credential/transport/UI leaf interfaces.
fs=work/'fixtures';fs.mkdir(exist_ok=True)
stubs={
 'android/content/Context.java':'package android.content; public class Context {}',
 'android/app/Activity.java':'package android.app; public class Activity extends android.content.Context { public boolean finishing; public boolean isFinishing(){return finishing;} }',
 'android/os/Looper.java':'package android.os; public class Looper {public static Looper getMainLooper(){return new Looper();}}',
 'android/os/Handler.java':'package android.os; public class Handler {public Handler(Looper l){} public boolean post(Runnable r){r.run();return true;}}',
 'android/os/SystemClock.java':'package android.os; public class SystemClock {public static long time=100;public static long elapsedRealtime(){return time;}}',
 'android/view/View.java':'package android.view; public class View { public int visibility;public void setVisibility(int v){visibility=v;} }',
 'android/widget/ProgressBar.java':'package android.widget; public class ProgressBar extends android.view.View {}',
 'android/widget/TextView.java':'package android.widget; public class TextView extends android.view.View {public CharSequence text; public void setText(CharSequence s){text=s;} }',
 'android/widget/Button.java':'package android.widget; public class Button extends TextView {}',
 'android/widget/ImageButton.java':'package android.widget; public class ImageButton extends Button {}',
 'android/widget/EditText.java':'package android.widget; public class EditText extends TextView {}',
 'android/widget/LinearLayout.java':'package android.widget; public class LinearLayout extends android.view.View {}',
 'android/widget/AbsListView.java':'package android.widget; public class AbsListView extends android.view.View { public interface OnScrollListener { void onScroll(AbsListView v,int f,int n,int t);void onScrollStateChanged(AbsListView v,int s);}}',
 'android/widget/ListAdapter.java':'package android.widget; public interface ListAdapter {}',
 'android/widget/GridView.java':'package android.widget; public class GridView extends AbsListView { public ListAdapter adapter; public ListAdapter getAdapter(){return adapter;} }',
 'android/util/Log.java':'package android.util; public class Log {public static int d(String a,String b){return 0;}}',
 'android/net/Uri.java':'package android.net; public class Uri { public static String encode(String s){return s;} }',
 'e/e/a/ContentFilter.java':'package e.e.a; import android.content.Context; import org.json.JSONObject; public class ContentFilter { public static Rules rules(Context c){return new Rules();} public static String owner(JSONObject o){return "";} public static class Rules {public boolean blocked(String t,String c){return "blocked".equals(t);}}}',
 'e/e/a/PaidVideos.java':'package e.e.a; import org.json.JSONObject; public class PaidVideos {public static boolean required(String id){return false;}public static void remember(JSONObject x){}}',
 'e/e/a/ShortsRules.java':'package e.e.a; public class ShortsRules {public static boolean videoId(String s){return s!=null&&s.matches("(sm|so|nm)[0-9]+");}}',
 'e/e/a/ShortsCard274.java':'package e.e.a; import org.json.JSONObject; public class ShortsCard274 {public static String posted(JSONObject a,JSONObject b,String c){return c;}}',
 'e/e/a/ShortsChrome274.java':'package e.e.a; import android.widget.*; public class ShortsChrome274 {public static class Anchor{} public static Anchor capture(GridView g){return new Anchor();}public static void restore(GridView g,Anchor a){}public static void loading(TextView t,boolean b){t.setText("loading");}}',
 'e/e/a/ShortsHomeUi.java':'package e.e.a; import android.widget.*;public class ShortsHomeUi {public static void moreStatus(TextView t,boolean b){t.setText(b?"error":"end");}}',
 'e/e/a/NetworkTask.java':'''package e.e.a; import java.net.*; import java.util.*;import java.util.concurrent.*;
 public class NetworkTask {public static ArrayDeque<Runnable> todo=new ArrayDeque<>();boolean canceled;
 public void start(ExecutorService e,Runnable r){todo.add(r);}public boolean cancelled(){return canceled;}
 public void cancel(){canceled=true;}public boolean bind(HttpURLConnection c){return !canceled;}public void release(HttpURLConnection c){} }''',
 'nicoid/network238/ReadOnlyConnection239.java':'''package nicoid.network238; import java.net.*;public class ReadOnlyConnection239 {
 public static URLConnection openShortsGet(URL u,String cookie){return e.e.a.FeedFixture.open(u,cookie);} }'''
}
# A minimal actual-ABI method for metadata read; fixture leaves duration/views
# untested, and actual date/commentCount277 is always called by the parser.
# Compile a narrow stub class via smali to use actual Item type, no Java nested ABI ambiguity.
stubs['e/e/a/ShortsHomeUi.java']=stubs['e/e/a/ShortsHomeUi.java'].replace('public static void moreStatus','public static void readMeta(ModernShorts$Item i,org.json.JSONObject j){} public static void moreStatus')
stubs['e/e/a/ShortsBrowser$Cards.java']='package e.e.a; public class ShortsBrowser$Cards implements android.widget.ListAdapter { public java.util.List items=new java.util.ArrayList();}'
for path,code in stubs.items():
 p=fs/path;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(code)
classes=work/'classes';classes.mkdir(exist_ok=True)
subprocess.run(['java','-jar',str(cache/'deps/ecj.jar'),'-8','-nowarn','-proc:none','-cp',str(proj)+':'+str(android),'-d',str(classes)]+[str(p) for p in fs.rglob('*.java')]+[str(root/'FeedFixture.java')],check=True)
subprocess.run(['java','-Xmx128m','-cp',str(classes)+':'+str(proj)+':'+str(android),'e.e.a.FeedFixture'],check=True)

temp.cleanup()
