"""Run real prepared/retry callbacks and floating geometry from DEX on JVM with small Android device doubles.
Usage: old.apk new.apk tools enjarify out [helper.dex delta.dex substitute for not-yet-applied candidate]
"""
from pathlib import Path
from zipfile import ZipFile
import sys,re,subprocess as sp,zipfile
old,new,tools,ej,out,*overlay=[Path(x).resolve() for x in sys.argv[1:]]
sys.path.insert(0,str(ej))
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
here=Path(__file__).resolve().parent
for variant,src in [('old',old),('new',new)]:
 w=out/variant;c=w/'classes';j=w/'java';c.mkdir(parents=True,exist_ok=True);j.mkdir(parents=True,exist_ok=True)
 service='com/sauzask/nicoid/NicoidPopupViewService'
 include={service+'$c',*[('e/e/a/'+n) for n in ('MiniPolicy263','MiniGeometry263','ModernPopupProbe','VideoMiniPlayer$Placement')]}
 if variant=='new':include.add('e/e/a/Media3VideoPlayer')
 pool={}
 with ZipFile(src) as z:
  payloads=[z.read(n) for n in z.namelist() if re.fullmatch(r'classes\d*\.dex',n)]
 if variant=='new' and overlay: payloads.extend(f.read_bytes() for f in overlay)
 for blob in payloads:
  for cl in DexFile(blob).classes:
   name=cl.name.decode('ascii',errors='ignore')
   if name in include:pool[name]=cl
 for name,cl in pool.items():
  if name=='e/e/a/Media3VideoPlayer':
   # Keep the unmodified implementation of this one source-intent predicate; avoid requiring a decoder for this JVM branch.
   cl.parseData();cl.super=b'java/lang/Object';cl.interfaces=[]
   cl.data.methods=[m for m in cl.data.methods if m.id.name==b'mayContinue263']
   cl.data.fields=[f for f in cl.data.fields if f.id.name in (b'player',b'released')]
  if name==service+'$c' and overlay and variant=='new': # use actual ctor from base APK; delta only contains onPrepared
   orig=None
   with ZipFile(src) as z:
    for n in z.namelist():
     if re.fullmatch(r'classes\d*\.dex',n):
      orig=next((k for k in DexFile(z.read(n)).classes if k.name==cl.name),None)
      if orig:break
   orig.parseData();cl.parseData();cl.data.fields=orig.data.fields
   cl.data.methods=[m for m in orig.data.methods if m.id.name==b'<init>']+cl.data.methods
  f=c/(name+'.class');f.parent.mkdir(parents=True,exist_ok=True);f.write_bytes(writeclass.toClassFile(cl,options.NONE))
 def stub(n,body):
  pkg,cls=n.rsplit('.',1);f=j/(n.replace('.','/')+'.java');f.parent.mkdir(exist_ok=True,parents=True)
  f.write_text('package '+pkg+';'+body.replace('@name',cls))
 stubs={
 'android.content.Context':'public class @name {public android.content.res.Resources getResources(){return new android.content.res.Resources();}}',
 'android.content.Intent':'public class @name {public java.util.HashMap<String,Object> m=new java.util.HashMap<>();public boolean hasExtra(String k){return m.containsKey(k);} public String getStringExtra(String k){return (String)m.get(k);} public Intent putExtra(String k,boolean v){m.put(k,v);return this;} public boolean getBooleanExtra(String k,boolean d){return m.containsKey(k)?(Boolean)m.get(k):d;}}',
 'android.os.Looper':'public class @name {public static Looper getMainLooper(){return null;}}',
 'android.os.Handler':'public class @name {public Runnable run;public Handler(Looper l){} public boolean postDelayed(Runnable r,long t){run=r;return true;}public void removeCallbacks(Runnable r){if(run==r)run=null;}}',
 'android.os.Build':'public class @name {public static class VERSION{public static int SDK_INT=28;}}',
 'android.util.Log':'public class @name {public static int i(String t,String m){return 0;}}',
 'android.util.DisplayMetrics':'public class @name {public static float densityInput=1;public float density=densityInput;}',
 'android.content.res.Resources':'public class @name {public android.util.DisplayMetrics getDisplayMetrics(){return new android.util.DisplayMetrics();}}',
 'android.graphics.Rect':'public class @name {public int left,top,right,bottom;public Rect(){}public Rect(int l,int t,int r,int b){set(l,t,r,b);}public void set(int l,int t,int r,int b){left=l;top=t;right=r;bottom=b;}public int width(){return right-left;}public int height(){return bottom-top;}public void setEmpty(){set(0,0,0,0);}public boolean isEmpty(){return width()<=0||height()<=0;}public void offset(int x,int y){left+=x;right+=x;top+=y;bottom+=y;}public boolean intersect(Rect r){return intersect(r.left,r.top,r.right,r.bottom);}public boolean intersect(int l,int t,int r,int b){if(left>=r||l>=right||top>=b||t>=bottom)return false;set(Math.max(left,l),Math.max(top,t),Math.min(right,r),Math.min(bottom,b));return true;}}',
 'android.view.WindowInsets':'public class @name {public int[] in={0,0,0,0};public int getSystemWindowInsetLeft(){return in[0];}public int getSystemWindowInsetTop(){return in[1];}public int getSystemWindowInsetRight(){return in[2];}public int getSystemWindowInsetBottom(){return in[3];}public DisplayCutout getDisplayCutout(){return null;}}',
 'android.view.View':'public class @name {public ViewGroup par;public int w=400,h=700,pl,pr,pt,pb,ox,oy;public WindowInsets in=new WindowInsets();public android.graphics.Rect visible=new android.graphics.Rect(0,0,400,700);public ViewParent getParent(){return par;}public android.content.Context getContext(){return new android.content.Context();}public android.content.res.Resources getResources(){return getContext().getResources();}public int getWidth(){return w;}public int getHeight(){return h;}public int getPaddingTop(){return pt;}public int getPaddingBottom(){return pb;}public int getPaddingLeft(){return pl;}public int getPaddingRight(){return pr;}public boolean isAttachedToWindow(){return true;}public View getRootView(){return this;}public void getLocationOnScreen(int[] a){a[0]=ox;a[1]=oy;}public void getWindowVisibleDisplayFrame(android.graphics.Rect r){r.set(visible.left,visible.top,visible.right,visible.bottom);}public WindowInsets getRootWindowInsets(){if(android.os.Build.VERSION.SDK_INT<23)throw new AssertionError();return in;}public void setVisibility(int n){}public int getLeft(){return 0;}public int getTop(){return 0;}public void setTranslationX(float x){}public void setTranslationY(float x){} public ViewGroup.LayoutParams lp;public ViewGroup.LayoutParams getLayoutParams(){return lp;}public void setLayoutParams(ViewGroup.LayoutParams l){lp=l;}}',
 'android.view.ViewParent':'public interface @name {}',
 'android.view.ViewGroup':'public class @name extends View implements ViewParent {public static class LayoutParams{public int width,height;}}',
 'android.widget.FrameLayout':'public class @name extends android.view.ViewGroup {public FrameLayout(){lp=new LayoutParams();}public static class LayoutParams extends android.view.ViewGroup.LayoutParams{public int leftMargin,topMargin,rightMargin,bottomMargin,gravity;public void setMargins(int l,int t,int r,int b){leftMargin=l;topMargin=t;rightMargin=r;bottomMargin=b;}}}',
 'android.widget.ProgressBar':'public class @name extends android.view.View {}',
 'android.app.Service':'public class @name extends android.content.Context {}',
 'android.content.SharedPreferences':'public interface @name {boolean getBoolean(String k,boolean d);int getInt(String k,int d);Editor edit();interface Editor{Editor putInt(String k,int v);void apply();}}',
 'android.preference.PreferenceManager':'public class @name implements android.content.SharedPreferences,android.content.SharedPreferences.Editor {public static final PreferenceManager P=new PreferenceManager();public java.util.HashMap<String,Object> m=new java.util.HashMap<>();public static android.content.SharedPreferences getDefaultSharedPreferences(android.content.Context c){return P;}public boolean getBoolean(String k,boolean d){return m.containsKey(k)?(Boolean)m.get(k):d;}public int getInt(String k,int d){return m.containsKey(k)?(Integer)m.get(k):d;}public android.content.SharedPreferences.Editor edit(){return this;}public android.content.SharedPreferences.Editor putInt(String k,int v){m.put(k,v);return this;}public void apply(){}}',
 'com.devbrackets.android.exomedia.ui.widget.VideoView':'public class @name extends android.view.View {public int starts;public long position=12345;public boolean playing;public boolean isPlaying(){return playing;}public long getDuration(){return 99000;}public long getCurrentPosition(){return position;}public void start(){starts++;playing=true;}}',
 'com.devbrackets.android.exomedia.listener.OnPreparedListener':'public interface @name{void onPrepared();}',
 'com.sauzask.nicoid.NicoidPopupViewService':'public class @name extends android.app.Service {public String f="sm9";public boolean directPopup=true;public com.devbrackets.android.exomedia.ui.widget.VideoView e=new com.devbrackets.android.exomedia.ui.widget.VideoView();public android.widget.ProgressBar H=new android.widget.ProgressBar();public android.os.Handler c=new android.os.Handler(null);public static e.e.a.n0 h0=new e.e.a.n0();public static e.e.a.v k0;public static boolean p0;public static void a(NicoidPopupViewService s){} }',
 'e.e.a.n0':'public class @name {public boolean c;}','e.e.a.v':'public class @name {public e.e.a.l3.b c;}',
 'e.e.a.l3.b':'public interface @name {boolean a(e.e.a.n0 c,boolean d);}',
 'e.e.a.PlaylistServiceReadyD6':'public class @name {public static boolean admit(com.sauzask.nicoid.NicoidPopupViewService s,Object o,int i){return true;}public static boolean local(Object o){return false;}public static n0 renderer(com.sauzask.nicoid.NicoidPopupViewService s,n0 n){return n;}}',
 'e.e.a.ModernDebug':'public class @name {public static void record(String s){}}','e.e.a.PopupBackground217':'public class @name {public static boolean currentPopup(Object s,Object p,String id){return true;}}',
 'e.e.a.ModernEnhancements':'public class @name {public static void prepared(Object o){}}','e.e.a.PopupAspect214':'public class @name {public static void changed(Object o){}}',
 'e.e.a.PopupSwitch216':'public class @name {public static void servicePrepared116(Object o){}}','e.e.a.DirectBackground235':'public class @name {public static void prepared(Object o){}}',
 'e.e.a.TabPlayback110':'public class @name {public static void attach(Object o,boolean b){}}','e.e.a.PlaybackSession':'public class @name {public static boolean allowRetry(Object o){return true;}}',
 'e.e.a.Media3VideoPlayer':'public class @name {boolean mayContinue263(){return false;}}','e.e.a.Dev139':'public class @name {static Media3VideoPlayer player(android.view.View v){return null;}}',
 'e.e.a.PlaybackState':'public class @name {public static boolean isPlaying(Object q){return ((com.devbrackets.android.exomedia.ui.widget.VideoView)q).isPlaying();}}',
 'e.e.a.Media3PlaybackHandoff':'public class @name {public static boolean isBinding(Object v){return false;}public static void startPopup(android.view.View v){((com.devbrackets.android.exomedia.ui.widget.VideoView)v).start();}}',
 'e.e.a.PanelUi':'public class @name {public static String tr(android.content.Context c,String a,String b,String d){return a;}}'}
 if variant=='new':
  del stubs['e.e.a.Media3VideoPlayer']
  stubs['androidx.media3.exoplayer.ExoPlayer']='public interface @name {int getPlaybackState();boolean getPlayWhenReady();int getPlaybackSuppressionReason();}'
  stubs['e.e.a.Dev139']='public class @name {static Media3VideoPlayer testEngine;static Media3VideoPlayer player(android.view.View v){return testEngine;}}'
 if variant=='old':stubs['e.e.a.MiniPolicy263']='public class @name {static void enter(android.app.Service s,android.content.Intent i){}}'
 for n,b in stubs.items():stub(n,b)
 cp=str(c)+':'+str(tools/'deps/api28.jar')
 srcfile=here/('MiniProbe'+('Old' if variant=='old' else '')+'.java')
 sp.run(['java','-jar',str(tools/'deps/ecj.jar'),'-nowarn','-proc:none','-1.8','-cp',cp,'-d',str(c),*map(str,j.rglob('*.java')),str(srcfile)],check=True)
 sp.run(['java','-ea','-Xverify:all','-cp',cp,'e.e.a.'+srcfile.stem],check=True)
