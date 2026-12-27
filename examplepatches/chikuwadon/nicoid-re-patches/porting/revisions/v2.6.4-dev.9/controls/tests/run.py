#!/usr/bin/env python3
"""Project actual helper DEX with Enjarify, exercise layout/lifecycle contracts on JVM stubs.
The stock layout methods' cancellation/refresh semantics are represented at the Android boundary.
Final APK linkage and device rendering remain separate checks."""
import sys,subprocess,zipfile,tempfile,hashlib
from pathlib import Path
asset,enc,ecj=map(lambda p:Path(p).resolve(),sys.argv[1:4])
sys.path.insert(0,str(enc))
from enjarify.parsedex import DexFile
from enjarify.mutf8 import decode
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
project={'e/e/a/RefreshMotion264','e/e/a/ListSignal264'}
stubs={
'android/content/Context':'public class Context { public android.view.accessibility.AccessibilityManager am=new android.view.accessibility.AccessibilityManager(); public Object getSystemService(String x){return am;} }',
'android/view/accessibility/AccessibilityManager':'public class AccessibilityManager { public boolean explore; public boolean isTouchExplorationEnabled(){return explore;} }',
'android/graphics/Color':'public class Color {public static int alpha(int c){return c>>>24;}}',
'android/graphics/Rect':'public class Rect {public int w=40,h=40;public int width(){return w;}public int height(){return h;}public float exactCenterX(){return w/2f;}public float exactCenterY(){return h/2f;}}',
'android/graphics/ColorFilter':'public class ColorFilter {}',
'android/graphics/Paint':'public class Paint {public enum Cap{ROUND}public enum Join{ROUND}public enum Style{STROKE,FILL}public static final int ANTI_ALIAS_FLAG=1;public int color,alpha;public Paint(int f){}public void setColor(int x){color=x;}public void setStrokeWidth(float x){}public void setStrokeCap(Cap x){}public void setStrokeJoin(Join x){}public void setStyle(Style x){}public void setAlpha(int x){alpha=x;}public ColorFilter setColorFilter(ColorFilter x){return x;}}',
'android/graphics/Canvas':'public class Canvas {public float corner,rotation;public int shape,lines,dots,depth,color,alpha;public int save(){return ++depth;}public void restoreToCount(int n){depth=n-1;}public void rotate(float a,float b,float c){rotation=a;}public void drawLine(float a,float b,float c,float d,Paint p){finite(a,b,c,d);lines++;}public void drawCircle(float a,float b,float c,Paint p){finite(a,b,c);dots++;}public void drawRoundRect(float a,float b,float c,float d,float e,float f,Paint p){finite(a,b,c,d,e,f);if(c<a||d<b||e<0||2*e>c-a+.001f)throw new AssertionError("bad rect");corner=e;shape++;color=p.color;alpha=p.alpha;}private void finite(float... x){for(float f:x)if(!Float.isFinite(f))throw new AssertionError("bad coordinate");}}',
'android/graphics/drawable/Drawable':'public abstract class Drawable {private boolean visible=true;public int invalidations;private android.graphics.Rect b=new android.graphics.Rect();public android.graphics.Rect getBounds(){return b;}public boolean isVisible(){return visible;}public boolean setVisible(boolean v,boolean r){boolean x=v!=visible;visible=v;return x;}public void invalidateSelf(){invalidations++;}public abstract void draw(android.graphics.Canvas c);}',
'android/animation/TimeInterpolator':'public interface TimeInterpolator {float getInterpolation(float t);}',
'android/animation/Animator':'public class Animator {public void removeAllListeners(){} }',
'android/animation/ValueAnimator':'public class ValueAnimator extends Animator {public static final int INFINITE=-1;public interface AnimatorUpdateListener {void onAnimationUpdate(ValueAnimator a);}public static int creates,starts,cancels;private float t;private boolean on;private AnimatorUpdateListener l;public static ValueAnimator ofFloat(float... f){return new ValueAnimator();}public ValueAnimator(){creates++;}public void removeAllUpdateListeners(){l=null;}public void addUpdateListener(AnimatorUpdateListener l){if(this.l!=null)throw new AssertionError("duplicate");this.l=l;}public ValueAnimator setDuration(long d){return this;}public void setInterpolator(TimeInterpolator t){}public void setRepeatCount(int r){}public float getAnimatedFraction(){return t;}public boolean isStarted(){return on;}public boolean isRunning(){return on;}public void cancel(){if(on)cancels++;on=false;}public void start(){on=true;starts++;tick(0);}public void tick(float x){if(on){t=x;if(l!=null)l.onAnimationUpdate(this);}}}',
'android/view/animation/Interpolator':'public interface Interpolator extends android.animation.TimeInterpolator {}',
'android/view/animation/LinearInterpolator':'public class LinearInterpolator implements Interpolator {public float getInterpolation(float x){return x;}}',
'android/view/animation/Animation':'public class Animation {public long ms;public boolean ended,fill;public Interpolator interpolator;public void setDuration(long x){ms=x;}public void setInterpolator(Interpolator x){interpolator=x;}public void setFillAfter(boolean x){fill=x;}public boolean hasEnded(){return ended;}}',
'android/view/animation/AlphaAnimation':'public class AlphaAnimation extends Animation {public float from,to;public AlphaAnimation(float f,float t){from=f;to=t;}}',
'android/view/View':'public class View {public static final int VISIBLE=0,GONE=8;public boolean allow=true,shown=true;public int starts,visibility,writes,haptic;private android.content.Context ctx=new android.content.Context();public android.content.Context getContext(){return ctx;}public android.view.animation.Animation a;public android.view.animation.Animation getAnimation(){return a;}public void clearAnimation(){a=null;}public void startAnimation(android.view.animation.Animation b){a=b;starts++;}public int getVisibility(){return visibility;}public void setVisibility(int s){visibility=s;writes++;}public boolean performHapticFeedback(int x){haptic++;return true;}}',
'android/view/ViewGroup':'public class ViewGroup extends View {}',
'android/widget/ListView':'public class ListView extends android.view.ViewGroup {}',
'android/widget/TextView':'public class TextView extends android.view.View {public CharSequence text="";public CharSequence getText(){return text;}public void setText(CharSequence s){text=s;}}',
'android/text/TextUtils':'public class TextUtils {public static boolean equals(CharSequence a,CharSequence b){return a==b||a!=null&&a.toString().contentEquals(b);}public static boolean isEmpty(CharSequence a){return a==null||a.length()==0;}}',
'd/u/a/a':'public class a extends android.view.View {private android.graphics.drawable.Drawable glyph; public android.graphics.drawable.Drawable getDrawable(){return glyph;}public void setImageDrawable(android.graphics.drawable.Drawable d){glyph=d;}}',
'd/u/a/d':'public class d extends android.graphics.drawable.Drawable {public static class a{public int u=0xff4080f0;} public final a a=new a(); public android.animation.Animator d=new android.animation.ValueAnimator();private int alpha=255; public d(android.content.Context c){} public void a(int n){}public void setAlpha(int x){alpha=x;}public int getAlpha(){return alpha;}public void setColorFilter(android.graphics.ColorFilter f){}public void setArrowScale(float f){}public void setArrowEnabled(boolean x){}public void start(){}public boolean isRunning(){return false;}public void stop(){((android.animation.ValueAnimator)d).cancel();}public void draw(android.graphics.Canvas c){} }',
'androidx/swiperefreshlayout/widget/SwipeRefreshLayout':'public class SwipeRefreshLayout extends android.view.ViewGroup {public d.u.a.d C;public d.u.a.a v=new d.u.a.a();public final android.view.animation.Animation N=new android.view.animation.Animation();public boolean q,refreshing;public int r,reset,cancels,requests;public SwipeRefreshLayout(){C=new d.u.a.d(getContext());v.setImageDrawable(C);}public boolean isRefreshing(){return refreshing;}public void c(){reset++;C.stop();v.clearAnimation();}public void a(float distance){if(distance>64){refreshing=true;requests++;}else{cancels++;N.ms=200;v.startAnimation(N);C.setArrowEnabled(false);}}}',
'e/e/a/ExpressiveMotion264':'class ExpressiveMotion264 {static final android.view.animation.Interpolator f=x->x;static float scale=1;static boolean saver;static long duration(android.view.View v,long d){return startEnabled(v)?Math.round(d*scale):0;}static boolean visible(android.view.View v){return v.shown&&v.getVisibility()==0;}static boolean enabled(android.view.View v){return visible(v)&&v.allow&&scale>0;}static boolean startEnabled(android.view.View v){return enabled(v)&&!saver;}static android.view.animation.Interpolator fastEffects(){return f;}static android.view.animation.Interpolator fastSpatial(){return f;}}',
'e/e/a/FeedRefresh209':'class FeedRefresh209 {android.view.ViewGroup swipe;}',
'e/e/a/Refresh192$Session':'class Refresh192$Session {java.util.ArrayList old; android.widget.ListView list;}'
}
def read():
 if zipfile.is_zipfile(asset):
  with zipfile.ZipFile(asset) as z:return z.read('nicoid/helpers.mpe')
 return asset.read_bytes()
with tempfile.TemporaryDirectory() as temp:
 root=Path(temp);cp=root/'classes';src=root/'src'; cp.mkdir();src.mkdir()
 found=set()
 for c in DexFile(read()).classes:
  name=decode(c.name)
  if name not in project: continue
  path=cp/(name+'.class');path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(writeclass.toClassFile(c,options.NONE));found.add(name)
 assert found==project, found
 for name,body in stubs.items():
  f=(src/name).with_suffix('.java');f.parent.mkdir(parents=True,exist_ok=True);f.write_text('package '+name.rsplit('/',1)[0].replace('/','.')+'; '+body)
 (src/'e/e/a/Cases.java').write_bytes(Path(__file__).with_name('Cases.java').read_bytes())
 java=['java','-XX:-UsePerfData','-Xmx420m']
 subprocess.run(java+['-jar',str(ecj),'-17','-nowarn','-proc:none','-cp',str(cp),'-d',str(cp),*[str(f) for f in src.rglob('*.java')]],check=True)
 subprocess.run(java+['-Xverify:all','-cp',str(cp),'e.e.a.Cases'],check=True)
 print('Candidate SHA-256',hashlib.sha256(asset.read_bytes()).hexdigest())
