"""Project actual Back adapter, inline owner gates and pending Glass selection to JVM. Android renderer and navigation engine are doubles."""
import ast, re, sys, subprocess, tempfile, zipfile
from pathlib import Path
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options

def run(*args):subprocess.run([str(a) for a in args],check=True)
def project(dex,names,out):
 got=set()
 for cls in DexFile(Path(dex).read_bytes()).classes:
  name=cls.name.decode()
  if name not in names:continue
  p=out/(name+'.class');p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(writeclass.toClassFile(cls,options.NONE));got.add(name)
 assert got==set(names),got
def meth(s,n):
 return re.search(r'^\.method[^\n]* '+n+r'\([^\n]*\n.*?^\.end method$',s,re.M|re.S).group()
src_path, oldqa, ecj, cp = sys.argv[1:5]
S=ast.literal_eval(next(n.value for n in ast.parse(Path(oldqa).read_text()).body if isinstance(n,ast.Assign) and any(isinstance(t,ast.Name) and t.id=='S' for t in n.targets)))
S['android/app/Activity']=S['android/app/Activity'].replace('class Activity{','class Activity extends android.content.Context{public int commits;public void onBackPressed(){commits++;}')
S['android/content/Context']='public class Context{public boolean motion=true;}'
S['android/app/AlertDialog']='public class AlertDialog{}'
S['android/content/SharedPreferences']='public interface SharedPreferences {boolean getBoolean(String key,boolean fallback);}'
S['android/preference/PreferenceManager']='public class PreferenceManager{public static android.content.SharedPreferences getDefaultSharedPreferences(android.content.Context c){return (k,d)->c.motion;}}'
S['android/os/IBinder']='public interface IBinder{}'
S['android/view/ViewParent']='public interface ViewParent{}'
S['android/animation/ValueAnimator']='public class ValueAnimator{}'
S['android/graphics/Rect']='public class Rect{}'
S['android/widget/ScrollView']='public class ScrollView extends android.view.ViewGroup{}'
S['android/widget/ListView']='public class ListView extends android.view.ViewGroup{}'
S['android/view/View']=S['android/view/View'].replace('class View{','''class View{
 public Object tag;public boolean selected=true,secure=false; public ViewGroup parent;
 public android.content.Context context; public android.os.IBinder token=new android.os.IBinder(){};
 public ViewParent getParent(){return parent;}public Object getTag(){return tag;}public Object getTag(int i){return tag;}public boolean isSelected(){return selected;}
 public View getRootView(){return parent==null?this:parent.getRootView();}
 public android.content.Context getContext(){return context;}
 public android.os.IBinder getWindowToken(){return getRootView().token;}
 public View findViewWithTag(Object t){return java.util.Objects.equals(t,tag)?this:null;}
 public View findViewById(int i){return null;}
''')
S['android/view/ViewGroup']=S['android/view/ViewGroup'].replace('class ViewGroup extends View{','''class ViewGroup extends View implements ViewParent{
 public java.util.ArrayList<View> children=new java.util.ArrayList<>();
 public void add(View v){children.add(v);v.parent=this;v.context=context;}
 public View getChildAt(int i){return i>=children.size()?null:children.get(i);}
 public View findViewWithTag(Object t){View r=super.findViewWithTag(t);if(r!=null)return r;for(View v:children){r=v.findViewWithTag(t);if(r!=null)return r;}return null;}
''')
S['e/e/a/MultiTabs227']='public class MultiTabs227{static class Host{int generation=1;android.widget.LinearLayout strip=new android.widget.LinearLayout();}}'
S['e/e/a/VideoTabHistory248']='public class VideoTabHistory248{static class Entry{int page=1;} Entry entry=new Entry();Entry current(){return entry;}}'
S['e/e/a/SavedTabs227']='public class SavedTabs227{static class Tab{String id="tab";VideoTabHistory248 videoHistory248=new VideoTabHistory248();}}'
S['e/e/a/TabRoutes228']='public class TabRoutes228{static java.lang.ref.WeakReference<android.app.Activity> foreground=new java.lang.ref.WeakReference<>(null);}'
S['e/e/a/TabPager233']='public class TabPager233{static final java.util.WeakHashMap<android.app.Activity,Drag> states=new java.util.WeakHashMap<>();static class Drag{boolean claimed;android.animation.ValueAnimator animator;}}'
S['e/e/a/VideoBack']='''public class VideoBack implements java.lang.reflect.InvocationHandler {final android.app.Activity a;VideoBack(android.app.Activity a){this.a=a;}public Object invoke(Object p,java.lang.reflect.Method m,Object[] args){if("onBackInvoked".equals(m.getName())){a.onBackPressed();return null;}if("hashCode".equals(m.getName()))return System.identityHashCode(p);if("equals".equals(m.getName()))return p==args[0];return "back";}}'''
S['e/e/a/VideoTabInlineController248$Request']='public class VideoTabInlineController248$Request{}'
S['e/e/a/LocalPlaylists']='public class LocalPlaylists{static java.util.Map PAGES=new java.util.HashMap();static class Page{android.widget.LinearLayout root;String folder;CatalogReorder98 catalog98;android.widget.ListView videoList;}}'
S['e/e/a/CatalogReorder98']='public class CatalogReorder98{android.widget.ScrollView scroll;}'
S['e/e/a/PlaylistGlassD4']='public class PlaylistGlassD4{static boolean under(android.view.View a,android.view.View b){return true;}}'
S['e/e/a/UiDialogs']='public class UiDialogs{static android.view.View glassVisibleList25(android.view.View v,int n,int[] b,android.graphics.Rect r){return v;}}'
with tempfile.TemporaryDirectory() as tmp:
 d=Path(tmp);src=d/'src';out=d/'classes';out.mkdir()
 path=Path(src_path); dex=d/'actual.dex'
 dex.write_bytes(zipfile.ZipFile(path).read('nicoid/helpers.mpe') if zipfile.is_zipfile(path) else path.read_bytes())
 tree=d/'tree';run('java','-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','28','-j','1','--classes','Le/e/a/VideoTabInlineController248;,Le/e/a/SelectionSurface263;',dex,'-o',tree)
 c=(tree/'e/e/a/VideoTabInlineController248.smali').read_text()
 g=(tree/'e/e/a/SelectionSurface263.smali').read_text()
 has='predictiveRoute312()' in c
 for k,v in S.items():
  p=src/(k+'.java');p.parent.mkdir(parents=True,exist_ok=True);p.write_text('package '+k.rsplit('/',1)[0].replace('/','.')+';\n'+v)
 project(dex,{'e/e/a/PredictiveBack264'},out)
 if has:
  # Retain actual 5 controller methods; other native behavior is an input fixture.
  methods=['predictiveRoute312','predictiveLabel312','predictiveGeneration312','registerBack248','unregisterBack248']
  ctl=''' .class public Le/e/a/VideoTabInlineController248;
.super Ljava/lang/Object;
.field public owner:Landroid/app/Activity;
.field public host:Le/e/a/MultiTabs227$Host;
.field public active:Le/e/a/SavedTabs227$Tab;
.field public switching:Z
.field public fullscreen:Z
.field public fullscreenInfo:Z
.field public pending:Le/e/a/VideoTabInlineController248$Request;
.field public choice:Landroid/app/AlertDialog;
.field public platformBack248:[Ljava/lang/Object;
.field public mounted:Z
.field public living:Z
.field public ready:Z
.field public static panel:Landroid/view/View;
.method public constructor <init>()V
 .registers 1
 invoke-direct {p0}, Ljava/lang/Object;-><init>()V
 return-void
.end method
.method private live()Z
 .registers 2
 iget-boolean v0,p0,Le/e/a/VideoTabInlineController248;->living:Z
 return v0
.end method
.method private mountedVideo()Z
 .registers 2
 iget-boolean v0,p0,Le/e/a/VideoTabInlineController248;->mounted:Z
 return v0
.end method
.method splitInfoEntry265()Le/e/a/VideoTabHistory248$Entry;
 .registers 2
 iget-boolean v0,p0,Le/e/a/VideoTabInlineController248;->ready:Z
 if-eqz v0,:no
 invoke-virtual {p0},Le/e/a/VideoTabInlineController248;->predictiveRoute312()Le/e/a/VideoTabHistory248$Entry;
 move-result-object v0
 return-object v0
 :no
 const/4 v0,0
 return-object v0
.end method
.method private static logFailure(Ljava/lang/Throwable;)V
 .registers 1
 return-void
.end method
.method static pendingInfo312(Landroid/app/Activity;)Landroid/view/View;
 .registers 2
 sget-object v0,Le/e/a/VideoTabInlineController248;->panel:Landroid/view/View;
 return-object v0
.end method
'''.lstrip()
  for n in methods:ctl+='\n'+meth(c,n).replace('.method private ','.method public ',1)+'\n'
  # Test source choice, not canvas or security of the renderer. Those guards are unchanged.
  glass=''' .class public Le/e/a/SelectionSurface263;
.super Ljava/lang/Object;
.field public swipeSource:Landroid/view/View;
.field public row:Landroid/view/View;
.field public budget:[I
.field public visible:Landroid/graphics/Rect;
.method public constructor <init>()V
 .registers 1
 invoke-direct {p0},Ljava/lang/Object;-><init>()V
 return-void
.end method
'''.lstrip()+'\n'+meth(g,'source').replace('.method private ','.method public ',1)
  (d/'Ctl.smali').write_text(ctl);(d/'Glass.smali').write_text(glass)
  run('java','-cp',cp,'com.android.tools.smali.smali.Main','a','-a','28',d/'Ctl.smali',d/'Glass.smali','-o',d/'subset.dex')
  project(d/'subset.dex',{'e/e/a/VideoTabInlineController248','e/e/a/SelectionSurface263'},out)
 else:
  # baseline existing Live callback verification only (new type methods absent).
  S['e/e/a/VideoTabInlineController248']='public class VideoTabInlineController248{}'
  (src/'e/e/a/VideoTabInlineController248.java').write_text('package e.e.a;'+S['e/e/a/VideoTabInlineController248'])
 paths=[Path(__file__).with_name('AdvancedProbe.java')]
 if has:paths.append(Path(__file__).with_name('Probe.java'))
 run('java','-jar',ecj,'-1.8','-nowarn','-proc:none','-cp',out,'-d',out,*src.rglob('*.java'),*paths)
 run('java','-Xverify:all','-cp',out,'e.e.a.AdvancedProbe','back')
 if has:run('java','-Xverify:all','-cp',out,'e.e.a.Probe')
