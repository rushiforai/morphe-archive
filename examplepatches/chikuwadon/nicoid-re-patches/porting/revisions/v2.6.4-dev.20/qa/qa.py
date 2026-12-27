from pathlib import Path
import os,subprocess,sys,tempfile
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
here=Path(__file__).resolve().parent
ecj=os.environ['NICOID_ECJ_JAR']
d={
'android/app/Activity':'''public class Activity{public android.view.Window window=new android.view.Window();public boolean focus=true,alive=true;public boolean isFinishing(){return !alive;}public boolean isDestroyed(){return !alive;}public android.view.Window getWindow(){return window;}public boolean hasWindowFocus(){return focus;}}''',
'android/graphics/Bitmap':'''public class Bitmap{public int gen=1;public boolean mutable=false,recycled=false;public int getGenerationId(){return gen;}public boolean isMutable(){return mutable;}public boolean isRecycled(){return recycled;}}''',
'android/graphics/Rect':'''public class Rect{public int l,t,r,b;public boolean set(int a,int c,int d,int e){l=a;t=c;r=d;b=e;return true;}public int width(){return r-l;}public int height(){return b-t;}public int centerX(){return (l+r)/2;}public int centerY(){return (t+b)/2;}}''',
'android/graphics/Matrix':'''public class Matrix{public float x,y,s=1;public void setScale(float a,float b,float px,float py){s=a;}public boolean postTranslate(float a,float b){x=a;y=b;return true;}}''',
'android/graphics/drawable/Drawable':'public class Drawable{}',
'android/graphics/drawable/BitmapDrawable':'''public class BitmapDrawable extends Drawable{public android.graphics.Bitmap b;public BitmapDrawable(android.graphics.Bitmap b){this.b=b;}public android.graphics.Bitmap getBitmap(){return b;}}''',
'android/net/Uri':'''public class Uri{java.net.URI u;Uri(String s){u=java.net.URI.create(s);}public static Uri parse(String s){return new Uri(s);}public String getScheme(){return u.getScheme();}public String getHost(){return u.getHost();}public String getUserInfo(){return u.getUserInfo();}public int getPort(){return u.getPort();}public String getQuery(){return u.getQuery();}public String getFragment(){return u.getFragment();}public String getPath(){return u.getPath();}}''',
'android/os/Looper':'''public class Looper{static final Looper m=new Looper();public static boolean main=true;public static Looper myLooper(){return main?m:null;}public static Looper getMainLooper(){return m;}}''',
'android/os/SystemClock':'public class SystemClock{public static long now;public static long uptimeMillis(){return now;}}',
'android/os/Bundle':'public class Bundle extends java.util.HashMap<String,String>{public String getString(String k){return get(k);}}',
'android/util/DisplayMetrics':'public class DisplayMetrics{public float density=1;}',
'android/content/res/Resources':'public class Resources{public android.util.DisplayMetrics getDisplayMetrics(){return new android.util.DisplayMetrics();}}',
'android/view/WindowManager':'public interface WindowManager{class LayoutParams{public static final int FLAG_SECURE=8192;public int flags;}}',
'android/view/Window':'public class Window{public WindowManager.LayoutParams p=new WindowManager.LayoutParams();public WindowManager.LayoutParams getAttributes(){return p;}}',
'android/view/ViewParent':'public interface ViewParent{}',
'android/view/View':'''public class View implements ViewParent{
 public int id,w=50,h=40,x=1,y=2; public Object tag;public boolean shown=true,attached=true,full=true; public ViewGroup parent;public android.view.animation.Animation anim;
 public java.util.ArrayList<OnAttachStateChangeListener> listeners=new java.util.ArrayList<>();
 public interface OnAttachStateChangeListener{void onViewAttachedToWindow(View v);void onViewDetachedFromWindow(View v);}
 public int getId(){return id;}public Object getTag(){return tag;}public int getWidth(){return w;}public int getHeight(){return h;}
 public boolean isAttachedToWindow(){return attached;}public boolean isShown(){return shown;}public ViewParent getParent(){return parent;}
 public boolean getGlobalVisibleRect(android.graphics.Rect r){return r.set(x,y,x+w-(full?0:1),y+h);}
 public View findViewById(int i){return id==i?this:null;}
 public android.content.res.Resources getResources(){return new android.content.res.Resources();}
 public android.view.animation.Animation getAnimation(){return anim;}
 public void startAnimation(android.view.animation.Animation a){anim=a;}public void clearAnimation(){anim=null;}
 public void addOnAttachStateChangeListener(OnAttachStateChangeListener a){listeners.add(a);}public void removeOnAttachStateChangeListener(OnAttachStateChangeListener a){listeners.remove(a);}
 public void detach(){attached=false;for(OnAttachStateChangeListener a:new java.util.ArrayList<>(listeners))a.onViewDetachedFromWindow(this);}
}''',
'android/view/ViewGroup':'''public class ViewGroup extends View{public java.util.ArrayList<View> vs=new java.util.ArrayList<>();public int getChildCount(){return vs.size();}public View getChildAt(int i){return vs.get(i);}public void add(View v){vs.add(v);v.parent=this;}public View findViewById(int i){if(id==i)return this;for(View v:vs){View found=v.findViewById(i);if(found!=null)return found;}return null;}}''',
'android/widget/ImageView':'''public class ImageView extends android.view.View{public android.graphics.drawable.Drawable d;public android.graphics.drawable.Drawable getDrawable(){return d;}}''',
'android/widget/FrameLayout':'public class FrameLayout extends android.view.ViewGroup{}',
'android/widget/ListAdapter':'public interface ListAdapter{}',
'android/widget/ListView':'public class ListView extends android.view.ViewGroup{public ListAdapter adapter;public ListAdapter getAdapter(){return adapter;}public int getFirstVisiblePosition(){return 0;}}',
'android/view/animation/Interpolator':'public interface Interpolator{}',
'android/view/animation/Transformation':'public class Transformation{public android.graphics.Matrix m=new android.graphics.Matrix();public android.graphics.Matrix getMatrix(){return m;}public void clear(){m.s=1;m.x=m.y=0;}}',
'android/view/animation/Animation':'''public class Animation{public boolean ended;public long duration;public boolean hasEnded(){return ended;}public void setDuration(long d){duration=d;}public void setInterpolator(Interpolator i){}public void setFillAfter(boolean b){if(b)throw new AssertionError();}public void setFillEnabled(boolean b){if(b)throw new AssertionError();}public void cancel(){ended=true;}public boolean getTransformation(long at,Transformation t){if(ended)return false;float p=at/(float)duration;if(p>=1)ended=true;applyTransformation(Math.min(1,p),t);return !ended;}protected void applyTransformation(float p,Transformation t){}}''',
'e/e/a/MultiTabs227':'public class MultiTabs227{static class Host{android.app.Activity a=new android.app.Activity();android.view.View body;int generation=1;String currentId="list";}}',
'e/e/a/TabRoutes228':'public class TabRoutes228{static java.lang.ref.WeakReference<android.app.Activity> foreground;}',
'e/e/a/VideoTabInlineController248':'''public class VideoTabInlineController248{static boolean owner=true;static class Request{boolean create=true,selectionOnly,full;int page=1,generation=1;String id="sm1";} public static boolean thumbnailOwner319(android.app.Activity a,Object f,String id,int g,android.view.View v){return owner;}}''',
'e/e/a/VideoRows191':'public class VideoRows191{static String listRowVideoId256(String s){return s;}}',
'e/e/a/ExpressiveMotion264':'public class ExpressiveMotion264{static boolean enabled=true;static boolean enabled(android.view.View v){return enabled;}static boolean startEnabled(android.view.View v){return enabled;}static long duration(android.view.View v,long d){return d;}static android.view.animation.Interpolator fastSpatial(){return null;}}',
'e/e/a/b0':'public class b0 implements android.widget.ListAdapter{public java.util.ArrayList b=new java.util.ArrayList();public android.app.Activity d;}',
'e/e/a/x1':'public class x1 extends java.util.HashMap<String,Object>{public Object a(String s){return get(s);}}',
'd/e/f':'public class f extends java.util.HashMap<Object,Object>{public Object a(Object k){return get(k);}}',
'e/e/a/y0':'public class y0{public static class a extends d.e.f{}public static a f=new a();public static java.util.HashMap i=new java.util.HashMap();}',
'com/sauzask/nicoid/NicoidVideoInfoFragment':'public class NicoidVideoInfoFragment{public android.app.Activity b0;public android.os.Bundle i0=new android.os.Bundle();}',
}
with tempfile.TemporaryDirectory() as temp:
 t=Path(temp);src=t/'src';out=t/'out';out.mkdir()
 for k,v in d.items():
  p=src/(k+'.java');p.parent.mkdir(parents=True,exist_ok=True);p.write_text('package '+k.rsplit('/',1)[0].replace('/','.')+';\n'+v)
 dex=DexFile(Path(sys.argv[1]).read_bytes()); n=0
 for c in dex.classes:
  if c.name==b'e/e/a/SharedThumbnail319':
   p=out/'e/e/a/SharedThumbnail319.class';p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(writeclass.toClassFile(c,options.NONE));n+=1
 assert n==1
 subprocess.run(['java','-jar',ecj,'-1.8','-nowarn','-proc:none','-cp',str(out),'-d',str(out),*[str(p) for p in src.rglob('*.java')],str(here/'Probe.java')],check=True)
 subprocess.run(['java','-Xverify:all','-cp',str(out),'e.e.a.Probe'],check=True)
