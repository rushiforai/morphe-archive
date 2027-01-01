import io, os, zipfile, sys, json, importlib.util, subprocess
from pathlib import Path
import argparse, tempfile
ps=argparse.ArgumentParser(description='Exercise the actual MPP scheduler, style preference listener and display controller; Android service boundaries are controlled.')
ps.add_argument('mpp',type=Path);ps.add_argument('cache',type=Path);ps.add_argument('--repo',type=Path);ps.add_argument('--baseline',action='store_true');ps.add_argument('--helper',type=Path);ps.add_argument('--native',type=Path)
args=ps.parse_args()
d=Path(__file__).resolve().parent
r=args.repo or next(p for p in d.parents if (p/'porting/tests/current_runtime_regression.py').is_file())
c=args.cache.resolve();m=args.mpp;fixed=not args.baseline
spec=importlib.util.spec_from_file_location('currentcomment',r/'porting/revisions/v2.6.7-dev.2/comment/verify.py'); v=importlib.util.module_from_spec(spec);spec.loader.exec_module(v)
sys.path.insert(0,str(v.legacy.test_inputs(c,json.loads(v.legacy.CACHE_MANIFEST.read_text()))));from enjarify import dalvikformats
od=dalvikformats.decode
def dec(s,p,o):
 n,a=od(s,p,o)
 if o==0x17 and 2**31<=a[-1]<2**32:a[-1]-=2**32
 return n,a
dalvikformats.decode=dec
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
v.METHODS.update({'CommentDisplay':None,'CommentRate221':None,'t':{'<init>','b'},'u':{'<init>','b'},'CommentStyle$Entry':None,'CommentStyle':None,'CommentStyle$$ExternalSyntheticLambda0':None}); temp=tempfile.TemporaryDirectory(prefix='comment-owner-');w=Path(temp.name)
v.FIELDS.pop('t',None)
with zipfile.ZipFile(m) as z:blobs=[z.read('nicoid/helpers.mpe'),z.read('nicoid/method-delta.dex')]
if args.native:blobs.insert(0,args.native.read_bytes())
if args.helper:blobs.insert(0,args.helper.read_bytes())
v.project(blobs,w,{'CommentFrames','CommentDisplay','CommentRate221','CommentMotion','CommentStyle','CommentStyle$$ExternalSyntheticLambda0','CommentStyle$Entry','t','u'})
bspec=importlib.util.spec_from_file_location('fpsbackup',r/'porting/revisions/v2.6.8-dev.15/comment_current.py')
bc=importlib.util.module_from_spec(bspec);bspec.loader.exec_module(bc)
with zipfile.ZipFile(m) as z:
 allblobs=[z.read(n) for n in z.namelist() if n.startswith('nicoid/') and n.endswith('.mpe')]
 with zipfile.ZipFile(io.BytesIO(z.read('nicoid/cast-sdk.zip'))) as sdk:allblobs.extend(sdk.read(n) for n in sdk.namelist() if n.endswith('.dex'))
bc.verify.legacy.project(allblobs,w,{'e/e/a/'+n for n in ['SettingsBackupData','MiniGeometry263','FlatUi191','PlaybackPreferences','VideoMiniPlayer$Placement']},include_nested=True)
S=dict(bc.verify.STUBS);S.pop('e/e/a/CommentDisplay.java')
S['android/content/Context.java']='package android.content;public class Context{public Context getApplicationContext(){return this;}}'
S['android/graphics/Typeface.java']='package android.graphics;public class Typeface{public boolean isItalic(){return false;}public static Typeface create(Typeface b,int s){return b;}public static Typeface create(Typeface b,int w,boolean it){return b;}}'
S['android/graphics/Paint.java']='package android.graphics;public class Paint{public Typeface t;public Paint(int flags){}public void setFakeBoldText(boolean b){}public Typeface getTypeface(){return t;}public Typeface setTypeface(Typeface tf){t=tf;return t;}}'
S['android/graphics/Color.java']='package android.graphics;public class Color{public static int rgb(int r,int g,int b){return r<<16|g<<8|b;}}'
S['e/e/a/l3/c.java']='package e.e.a.l3;public class c{}'
S['e/e/a/v.java']='package e.e.a;public class v{}'
S['e/e/a/n0.java']='package e.e.a;public class n0{}'
S['android/view/TextureView.java']=S['android/view/TextureView.java'].replace('public TextureView','public interface SurfaceTextureListener{} public void setSurfaceTextureListener(SurfaceTextureListener x){}public void setOpaque(boolean b){}public TextureView')
S['e/e/a/CommentFonts194.java']='package e.e.a;public class CommentFonts194{public static android.graphics.Typeface current(android.content.Context c){return null;}}'
S['e/e/a/FontSelection195.java']='package e.e.a;public class FontSelection195{public static boolean isFontKey(String k){return false;}}'
S['android/view/Choreographer.java']=S['android/view/Choreographer.java'].replace('public static int pending()', 'public static FrameCallback first(){return queue.get(0);}public static int pending()')
S['android/os/Build.java']='package android.os;public class Build {public static class VERSION {public static int SDK_INT=37;}}'
S['android/os/SystemClock.java']=S['android/os/SystemClock.java'].replace('public static long uptimeMillis()', 'public static long now=100000;public static long elapsedRealtime(){return now;} public static long uptimeMillis()')
S['android/os/Handler.java']=S['android/os/Handler.java'].replace('public void removeCallbacks','public boolean postDelayed(Runnable r,long t){queue.add(r);return true;} public static void reverse(){java.util.Collections.reverse(queue);} public void removeCallbacks')
S['android/content/ContextWrapper.java']='package android.content;public class ContextWrapper extends Context {public Context getBaseContext(){return this;}}'
S['android/app/Activity.java']='package android.app;public class Activity extends android.content.ContextWrapper {public android.view.Window w=new android.view.Window(); public android.view.Window getWindow(){return w;}}'
S['android/view/WindowManager.java']='package android.view;public interface WindowManager {class LayoutParams{public float preferredRefreshRate;public int preferredDisplayModeId;}}'
S['android/view/Window.java']='package android.view; public class Window{public int writes;WindowManager.LayoutParams a=new WindowManager.LayoutParams();public WindowManager.LayoutParams getAttributes(){return a;}public void setAttributes(WindowManager.LayoutParams p){writes++;a=p;}}'
S['android/view/Display.java']='''package android.view;public class Display{public float rate=60;public Mode[] modes={new Mode(60),new Mode(90),new Mode(120)};public float getRefreshRate(){return rate;}public Mode getMode(){return modes[0];}public Mode[] getSupportedModes(){return modes;}public static class Mode{int h;public Mode(int n){h=n;}public float getRefreshRate(){return h;}public int getModeId(){return h;}public int getPhysicalWidth(){return 100;}public int getPhysicalHeight(){return 100;}}}'''
S['android/graphics/SurfaceTexture.java']='package android.graphics;public class SurfaceTexture{public float hint=-1;public int releases;public boolean throwing;}'
S['android/view/Surface.java']='''package android.view;public class Surface{final android.graphics.SurfaceTexture t;public Surface(android.graphics.SurfaceTexture s){t=s;}public boolean isValid(){return t!=null;}public void release(){t.releases++;}public void setFrameRate(float f,int c){if(t.throwing)throw new IllegalStateException();t.hint=f;}}'''
S['android/view/SurfaceHolder.java']=S['android/view/SurfaceHolder.java'].replace('interface Callback','Surface getSurface();default void addCallback(Callback c){}default void setFormat(int f){}interface Callback')
S['android/view/SurfaceView.java']=S['android/view/SurfaceView.java'].replace('public SurfaceView','public void setZOrderMediaOverlay(boolean b){} public SurfaceHolder getHolder(){return new SurfaceHolder(){public Surface getSurface(){return null;}public android.graphics.Canvas lockCanvas(){return null;}public void unlockCanvasAndPost(android.graphics.Canvas c){}};}public SurfaceView')
S['android/view/TextureView.java']=S['android/view/TextureView.java'].replace('public boolean isAvailable(){return true;}','public android.graphics.SurfaceTexture t=new android.graphics.SurfaceTexture();public android.graphics.SurfaceTexture getSurfaceTexture(){return t;}public boolean isAvailable(){return t!=null;}')
S['android/view/View.java']=S['android/view/View.java'].replace('public int draws;', 'public float hint;public void setRequestedFrameRate(float f){hint=f;} public int getWidth(){return 100;}public int getHeight(){return 100;}public int draws;')
S['android/content/SharedPreferences.java']=S['android/content/SharedPreferences.java'].replace('String getString','default boolean contains(String k){return false;}String getString').replace('String getString','interface OnSharedPreferenceChangeListener{void onSharedPreferenceChanged(SharedPreferences p,String key);}void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l);void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l); String getString')
S['android/preference/PreferenceManager.java']='''package android.preference; import android.content.*;import java.util.*;public class PreferenceManager{public static Object value;public static boolean cast=true;public static final Set<SharedPreferences.OnSharedPreferenceChangeListener> listeners=new HashSet<>();public static SharedPreferences prefs=new SharedPreferences(){public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l){listeners.add(l);}public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l){listeners.remove(l);}public String getString(String k,String fallback){return !k.equals("comment_fps") || value==null?fallback:(String)value;}public boolean getBoolean(String k,boolean fallback){return k.equals("comment_cast_min")?cast:fallback;}};public static SharedPreferences getDefaultSharedPreferences(Context c){return prefs;}public static void change(Object v){value=v;for(SharedPreferences.OnSharedPreferenceChangeListener l:new HashSet<>(listeners))l.onSharedPreferenceChanged(prefs,"comment_fps");}}'''
for n,t in S.items():
 p=w/'src'/n;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(t)
cmd=['java','-jar',str(c/'deps/ecj.jar'),'-8','-nowarn','-proc:none','-cp',str(w)+':'+str(c/'deps/api28.jar'),'-d',str(w),*map(str,(w/'src').rglob('*.java')),str(d/'Harness.java'),str(d/'ExtraBackup.java')]
subprocess.run(cmd,check=True);subprocess.run(['java','-Xverify:all','-cp',str(w)+':'+str(c/'deps/api28.jar'),'e.e.a.Harness',str(fixed)],check=True)

bb=w/'backupbounds';bb.mkdir();sb=r/'porting/revisions/v2.6.4-dev.6/qa/backup-host/stubs'
subprocess.run(['java','-jar',str(c/'deps/ecj.jar'),'-8','-nowarn','-proc:none','-cp',str(w)+os.pathsep+str(c/'deps/api28.jar'),'-d',str(bb),*map(str,sorted(sb.rglob('*.java')))],check=True)
subprocess.run(['java','-Xverify:all','-cp',os.pathsep.join(map(str,(bb,w,c/'deps/api28.jar'))),'e.e.a.ExtraBackup'],check=True)
temp.cleanup()
