"""Run applied selection surface bytecode and original PageGlass257 pixel blur with tiny Android draw doubles.
Usage: python test_band.py applied.apk enjarify_dir android-host-jars out_dir [candidate-overlay.dex]
"""
import sys,re,zipfile,subprocess as sp
from pathlib import Path
apk,enjar,jars,w=map(lambda x:Path(x).resolve(),sys.argv[1:5])
w.mkdir(parents=True,exist_ok=True);c=w/'cls';c.mkdir(exist_ok=True);s=w/'src'
sys.path.insert(0,str(enjar))
from enjarify.parsedex import DexFile
from enjarify.mutf8 import decode
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
def cmd(*a):sp.run([str(v) for v in a],check=True)
def src(n,t):
 p=s/(n+'.java');p.parent.mkdir(parents=True,exist_ok=True);p.write_text('package '+n.rsplit('/',1)[0].replace('/','.')+';\n'+t)
def scan(b):
 for cl in DexFile(b).classes:
  name=decode(cl.name)
  if name=='e/e/a/SelectionSurface263':
   dest=c/(name+'.class');dest.parent.mkdir(parents=True,exist_ok=True);dest.write_bytes(writeclass.toClassFile(cl,options.NONE))
  if name=='e/e/a/PageGlass257':
   (w/'page.dex').write_bytes(b)
with zipfile.ZipFile(apk) as z:
 for f in z.namelist():
  if re.fullmatch(r'classes\d*\.dex',f):scan(z.read(f))
if len(sys.argv)>5:scan(Path(sys.argv[5]).read_bytes())
cmd('java','-cp',str(jars/'*'),'org.jf.baksmali.Main','d','--classes','Le/e/a/PageGlass257;','-a','28',w/'page.dex','-o',w/'sm')
m=(w/'sm/e/e/a/PageGlass257.smali').read_text().split('.method static blur(',1)[1].split('.end method',1)[0]
p=w/'real';p.mkdir(exist_ok=True)
(p/'Blur.smali').write_text('.class Le/e/a/Blur;\n.super Ljava/lang/Object;\n.method static blur('+m+'.end method\n')
cmd('java','-cp',str(jars/'*'),'org.jf.smali.Main','a','-a','28',p,'-o',w/'blur.dex')
cl=next(iter(DexFile((w/'blur.dex').read_bytes()).classes));(c/'e/e/a/Blur.class').write_bytes(writeclass.toClassFile(cl,options.NONE))
src('android/os/SystemClock','public class SystemClock{public static long now;public static long uptimeMillis(){return now;}}')
src('android/content/Context','public class Context{}')
src('android/app/Activity','public class Activity extends android.content.Context{}')
src('android/content/res/Resources','public class Resources{public android.util.DisplayMetrics getDisplayMetrics(){return new android.util.DisplayMetrics();}}')
src('android/util/DisplayMetrics','public class DisplayMetrics{public float density=3f;}')
src('android/graphics/Rect','''public class Rect{public int left,top,right,bottom; public void set(Rect r){set(r.left,r.top,r.right,r.bottom);}public void set(int l,int t,int r,int b){left=l;top=t;right=r;bottom=b;} public void offset(int x,int y){left+=x;right+=x;top+=y;bottom+=y;} public int width(){return right-left;}public int height(){return bottom-top;}public boolean equals(Object x){if(!(x instanceof Rect))return false;Rect r=(Rect)x;return r.left==left&&r.right==right&&r.top==top&&r.bottom==bottom;} public boolean intersect(Rect r){int l=Math.max(left,r.left),t=Math.max(top,r.top),rr=Math.min(right,r.right),bb=Math.min(bottom,r.bottom);if(l>=rr||t>=bb)return false;set(l,t,rr,bb);return true;}}''')
src('android/graphics/RectF','public class RectF{public void set(Rect r){}}')
src('android/graphics/Paint','public class Paint{public Paint(int flags){}public void setAlpha(int a){}}')
src('android/graphics/Bitmap','''public class Bitmap{public enum Config{ARGB_8888}; int w,h;public int[] pix; static public Bitmap createBitmap(int w,int h,Config x){Bitmap b=new Bitmap();b.w=w;b.h=h;b.pix=new int[w*h];return b;}public int getWidth(){return w;}public int getHeight(){return h;}public void eraseColor(int x){java.util.Arrays.fill(pix,x);}public void getPixels(int[] a,int o,int stride,int x,int y,int w,int h){System.arraycopy(pix,0,a,0,a.length);}public void setPixels(int[] a,int o,int stride,int x,int y,int w,int h){System.arraycopy(a,0,pix,0,a.length);}}''')
src('android/graphics/Canvas','''public class Canvas{public Bitmap im;public int[] sampled;public int w,h,draws;public boolean hw=true; public Canvas(){}public Canvas(Bitmap b){im=b;hw=false;}public boolean isHardwareAccelerated(){return hw;}public int save(){return 0;}public void restoreToCount(int s){}public void translate(float x,float y){}public void scale(float x,float y){}public void drawBitmap(Bitmap b,Rect source,Rect dest,Paint p){sampled=b.pix.clone();w=b.getWidth();h=b.getHeight();draws++;}}''')
src('android/graphics/drawable/Drawable','''public class Drawable{public android.graphics.Rect bounds=new android.graphics.Rect();public android.graphics.Rect getBounds(){return bounds;}public int getAlpha(){return 255;}public void draw(android.graphics.Canvas c){}}''')
src('android/graphics/drawable/InsetDrawable','public class InsetDrawable extends Drawable{public InsetDrawable(Drawable f,int i){}}')
src('android/view/ViewTreeObserver','''public class ViewTreeObserver {public interface OnGlobalLayoutListener{void onGlobalLayout();}public interface OnScrollChangedListener{void onScrollChanged();} public int linked;public boolean isAlive(){return true;}public void addOnGlobalLayoutListener(OnGlobalLayoutListener x){linked++;}public void addOnScrollChangedListener(OnScrollChangedListener x){linked++;}public void removeOnScrollChangedListener(OnScrollChangedListener x){linked--;}public void removeOnGlobalLayoutListener(OnGlobalLayoutListener x){linked--;}}''')
src('android/view/ViewParent','public interface ViewParent{}')
src('android/view/View','''import android.graphics.*;import android.graphics.drawable.*;public class View implements ViewParent{
 public interface OnAttachStateChangeListener{void onViewAttachedToWindow(View v);void onViewDetachedFromWindow(View v);}
 public View root=this,parent,child;public int x,y,w=320,h=80,request;public boolean shown=true,allowed=true;public Object tag;public Drawable bg;public android.content.Context ctx=new android.content.Context();
 public java.util.Map<Integer,Object> tags=new java.util.HashMap<Integer,Object>();public ViewTreeObserver tree=new ViewTreeObserver();public View getRootView(){return root;}public ViewParent getParent(){return parent;}public View findViewById(int i){return child;}public boolean isShown(){return shown;}public boolean isAttachedToWindow(){return shown;}public Object getTag(){return tag;}public Object getTag(int i){return tags.get(i);}public void setTag(int i,Object v){tags.put(i,v);}public Drawable getBackground(){return bg;}public boolean getLocalVisibleRect(Rect r){r.set(0,0,w,h);return shown;}public void getLocationOnScreen(int[] a){a[0]=x;a[1]=y;}public int getScrollX(){return 0;}public int getScrollY(){return 0;}public android.content.Context getContext(){return ctx;}public android.content.res.Resources getResources(){return new android.content.res.Resources();}public void postInvalidateDelayed(long delay){request++;}public ViewTreeObserver getViewTreeObserver(){return tree;}public void addOnAttachStateChangeListener(OnAttachStateChangeListener l){}public void removeOnAttachStateChangeListener(OnAttachStateChangeListener l){}
 public ViewGroup.LayoutParams getLayoutParams(){return null;}public void setLayoutParams(ViewGroup.LayoutParams p){}public float getTranslationZ(){return 0;}public void setTranslationZ(float z){}public int getHeight(){return h;}}''')
src('android/view/ViewGroup','public class ViewGroup extends View{public static class LayoutParams{}public int getChildCount(){return 0;}public View getChildAt(int i){return null;}}')
for n in ('LinearLayout','ScrollView','ListView'):src('android/widget/'+n,'public class '+n+' extends android.view.ViewGroup{public static class LayoutParams extends android.view.ViewGroup.LayoutParams{public int bottomMargin,topMargin;}}')
src('e/e/a/Platform','''import android.view.*;import android.graphics.*;import android.widget.*;import android.content.*;import java.util.*;
class SelectionFooter288 extends LinearLayout{}
class PageGlass257 {static int captures,flip;static boolean allowed(View v){return v.allowed;}static boolean playback(Context c){return false;}static void band(View v,Canvas c,RectF r,float f,int i){throw new AssertionError("media path for list");}static void drawSource(View v,Canvas c){captures++;Bitmap b=c.im;for(int y=0;y<b.getHeight();y++)for(int x=0;x<b.getWidth();x++)b.pix[y*b.getWidth()+x]=((x+y)%2==flip?0xffff0000:0xff0000ff);}static void blur(int[] a,int[] b,int w,int h,int r){Blur.blur(a,b,w,h,r);}}
class UiDialogs{static boolean allow=true,pref=true,tree=true;static int glassStrength22(Context c){return 100;}static boolean glassMaySample24(Context c){return allow;}static boolean glassPref27(Context c,String s){return pref;}static boolean glassStatic24(View v,int d,int[] b){return tree;}static void glassBlend23(int[] a,int[] b,int s){}static int surface(Context c){return 0xffeeeeee;}static View glassVisibleList25(View b,int d,int[] cap,Rect clip){return b;}}
class PlaylistGlassD4{static boolean under(View child,View root){for(View p=child;p!=null;p=p.parent)if(p==root)return true;return false;}}
class LocalPlaylists {static Map PAGES=new HashMap();static class Page{LinearLayout root;String folder;CatalogReorder98 catalog98;ListView videoList;}}class CatalogReorder98{ScrollView scroll;}''')
src('e/e/a/BandProbe','''import android.graphics.*;import android.view.*;import android.graphics.drawable.*;public class BandProbe{
 static int n;static void ok(boolean v,String message){n++;if(!v)throw new AssertionError(message);}
 public static void main(String[] args){
 for(int pass=0;pass<3;pass++){android.os.SystemClock.now=1000;PageGlass257.captures=0;UiDialogs.pref=UiDialogs.tree=UiDialogs.allow=true;
 View row=pass==2?new SelectionFooter288():new View(),list=new android.widget.ListView(),root=new View();row.tag=pass==0?"selection-header":"nicoid-video-tabs";row.root=list.root=root;root.child=list;row.x=list.x=45;row.y=138;list.y=132;list.h=745;list.w=row.w=1080;row.h=97;
 Drawable face=new Drawable();Drawable b=SelectionSurface263.wrap(row,face);ok(b instanceof SelectionSurface263,"selection/tab shared sampler");row.bg=b;b.bounds.set(0,0,row.w,row.h);
 Canvas out=new Canvas();b.draw(out);ok(PageGlass257.captures==1&&out.draws==1,"real list drawn instead of video lookup");ok(out.w<=144&&out.h<=48,"capped pixel storage");ok((out.sampled[out.w/2]&0xff)>0&&((out.sampled[out.w/2]>>>16)&255)>0,"real pixel blur combines red and blue");ok(row.tree.linked==2,"scroll/layout observers");
 SelectionSurface263 s=(SelectionSurface263)b;s.onScrollChanged();b.draw(out);ok(PageGlass257.captures==1,"rate limit");android.os.SystemClock.now+=150;PageGlass257.flip=1;b.draw(out);ok(PageGlass257.captures==2,"scroll recapture");
 int was=out.draws;list.y=500;s.onGlobalLayout();android.os.SystemClock.now+=200;b.draw(out);ok(out.draws==was,"do not synthesize under physical spacer");list.y=132;s.onGlobalLayout();UiDialogs.tree=false;android.os.SystemClock.now+=200;b.draw(out);ok(out.draws==was,"untrusted/WebView subtree rejected");UiDialogs.tree=true;row.allowed=false;android.os.SystemClock.now+=200;b.draw(out);ok(out.draws==was&&row.tree.linked==0,"secure-window fallback and cleanup");row.allowed=true;UiDialogs.allow=false;b.draw(out);ok(out.draws==was,"reduced-power/API fallback");UiDialogs.allow=true;UiDialogs.pref=false;b.draw(out);ok(out.draws==was,"glass disabled");UiDialogs.pref=true;android.os.SystemClock.now+=200;b.draw(out);s.onViewDetachedFromWindow(row);ok(row.tree.linked==0,"detach ends observers");}
 System.out.println("PASS "+n+" real-DEX sampled-band/blur, pixel budget, scroll, bounds, unsafe/secure, fallback and detach checks");}}''')
cmd('java','-jar',jars/'ecj.jar','-1.8','-nowarn','-cp',str(c)+':'+str(jars/'android.jar'),'-d',c,*s.rglob('*.java'))
cmd('java','-Xverify:all','-cp',str(c)+':'+str(jars/'android.jar'),'e.e.a.BandProbe')
