"""Exercise actual candidate method bodies from a helper DEX, MPP or patched APK on the JVM.
View/Looper/Animator/window are doubles; this proves control flow and math, not ART, FPS, or pixels."""
import argparse, zipfile, sys, re, subprocess
from pathlib import Path
def java_source(path, decl):
    cls=path.rsplit('/',1)[-1]
    pkg=path.rsplit('/',1)[0].replace('/','.')
    return f'package {pkg};\n'+decl
STUB={
 'android/os/Build':'public class Build {public static class VERSION {public static int SDK_INT=26;}}',
 'android/os/IBinder':'public interface IBinder {}',
 'android/content/Context':'public class Context {public Object service; public Object getSystemService(String n){return service;}}',
 'android/view/accessibility/AccessibilityManager':'public class AccessibilityManager {public boolean touch; public boolean isTouchExplorationEnabled(){return touch;}}',
 'android/animation/TimeInterpolator':'public interface TimeInterpolator {float getInterpolation(float x);}',
 'android/view/animation/Interpolator':'public interface Interpolator extends android.animation.TimeInterpolator {}',
 'android/animation/Animator':'public class Animator {public interface AnimatorListener {void onAnimationEnd(Animator a);}}',
 'android/animation/AnimatorListenerAdapter':'public class AnimatorListenerAdapter implements Animator.AnimatorListener {public void onAnimationEnd(Animator a){}}',
 'android/animation/ValueAnimator':'''public class ValueAnimator extends Animator {
   public static boolean enabled=true; public static int enabledReads; public static boolean areAnimatorsEnabled(){enabledReads++;return enabled;}
   public interface AnimatorUpdateListener {void onAnimationUpdate(ValueAnimator a);}
   public static ValueAnimator ofFloat(float... values){return new ValueAnimator();}
   public long duration; public boolean canceled, started; public float f;
   public AnimatorListener listener; public AnimatorUpdateListener update;
   public ValueAnimator setDuration(long d){duration=d;return this;} public void setInterpolator(TimeInterpolator t){}
   public void addListener(AnimatorListener l){listener=l;} public void addUpdateListener(AnimatorUpdateListener u){update=u;}
   public void removeAllListeners(){listener=null;} public void removeAllUpdateListeners(){update=null;}
   public void start(){started=true;} public void cancel(){canceled=true;if(listener!=null)listener.onAnimationEnd(this);}
   public float getAnimatedFraction(){return f;} public void at(float x){f=x;if(update!=null)update.onAnimationUpdate(this);}
   public void end(){at(1);if(listener!=null)listener.onAnimationEnd(this);}
 }''',
 'android/view/ViewTreeObserver':'''public class ViewTreeObserver {
 public interface OnPreDrawListener{boolean onPreDraw();}
 public boolean live=true; public java.util.ArrayList<OnPreDrawListener> obs=new java.util.ArrayList<>();
 public boolean isAlive(){return live;}public void addOnPreDrawListener(OnPreDrawListener p){obs.add(p);}
 public void removeOnPreDrawListener(OnPreDrawListener p){obs.remove(p);} public void draw(){for(OnPreDrawListener p:new java.util.ArrayList<>(obs))p.onPreDraw();}
 }''',
 'android/view/View':'''public class View {
 public interface OnAttachStateChangeListener {void onViewAttachedToWindow(View v);void onViewDetachedFromWindow(View v);}
 public android.content.Context ctx=new android.content.Context(); public android.content.Context getContext(){return ctx;}
 public boolean attached=true,shown=true;public int windowVisibility=0;public float alpha=1,dy;public int invalidates;
 public View root=this;public View getRootView(){return root;}public boolean isAttachedToWindow(){return attached;}
 static android.os.IBinder token=new android.os.IBinder(){};public android.os.IBinder getWindowToken(){return attached?token:null;}
 public boolean isShown(){return shown;}public int getWindowVisibility(){return windowVisibility;}
 public void setAlpha(float x){alpha=x;}public void setTranslationY(float x){dy=x;}public void invalidate(){invalidates++;}
 public ViewTreeObserver observer=new ViewTreeObserver();public ViewTreeObserver getViewTreeObserver(){return observer;}
 public java.util.Map<Integer,Object> tags=new java.util.HashMap<>();public Object getTag(int i){return tags.get(i);}
 public void setTag(int i,Object x){if(x==null)tags.remove(i);else tags.put(i,x);}
 public java.util.ArrayList<OnAttachStateChangeListener> hooks=new java.util.ArrayList<>();
 public void addOnAttachStateChangeListener(OnAttachStateChangeListener l){hooks.add(l);}
 public void removeOnAttachStateChangeListener(OnAttachStateChangeListener l){hooks.remove(l);}
 public void detach(){attached=false;for(OnAttachStateChangeListener l:new java.util.ArrayList<>(hooks))l.onViewDetachedFromWindow(this);}
 }''',
 'android/view/WindowManager':'public interface WindowManager {class LayoutParams {public int windowAnimations;}}',
 'android/view/Window':'''public class Window {public View decor=new View(),content=new View();
 public Window(){content.root=decor;} public View peekDecorView(){return decor;}
 public View findViewById(int id){return id==0x1020002?content:null;} public WindowManager.LayoutParams a=new WindowManager.LayoutParams();
 public WindowManager.LayoutParams getAttributes(){return a;}}''',
 'android/app/Dialog':'public class Dialog {public boolean showing=true; public android.view.Window window=new android.view.Window();public boolean isShowing(){return showing;}public android.view.Window getWindow(){return window;}}',
 'android/app/AlertDialog':'public class AlertDialog extends Dialog {}',
 'android/transition/Transition':'public class Transition {}',
 'android/widget/PopupWindow':'''public class PopupWindow {public boolean showing=true;public int dismissed, updates; public boolean focus=true,touch=true; public void setFocusable(boolean f){focus=f;}public void setTouchable(boolean t){touch=t;}public void update(){updates++;}
 public PopupWindow(android.view.View v,int w,int h,boolean f){} public boolean isShowing(){return showing;}
 public void dismiss(){showing=false;dismissed++;}public void setAnimationStyle(int a){}
 public void setEnterTransition(android.transition.Transition t){}public void setExitTransition(android.transition.Transition t){}}''',
 'e/e/a/FlatUi191':'''class FlatUi191 {static int animated,exit; public static void dialog233(android.app.Dialog d){animated++;d.window.content.setTag(0x7e023332,true);}public static void dialogExit240(android.app.Dialog d){exit++;}}''',
 'e/e/a/PlaylistMenu262':'''class PlaylistMenu262 {static int dp(android.content.Context c,int v){return v;}
 static class Fab extends android.view.View {public boolean expanded; public float reveal;void state(boolean x){expanded=x;}void morph264(float x){reveal=x;}}}'''
}
NAMES={'e/e/a/'+s for s in ('FabMenuMotionD4','FabMenuMotionD4$1','DialogEntrance264','ExpressiveMotion264','ExpressiveMotion264$Track')}
def dexes(path):
 if zipfile.is_zipfile(path):
  with zipfile.ZipFile(path) as z:
   keys=['nicoid/helpers.mpe'] if 'nicoid/helpers.mpe' in z.namelist() else [n for n in z.namelist() if re.fullmatch(r'classes\d*\.dex',n)]
   return [z.read(k) for k in keys]
 return [path.read_bytes()]
def main():
 p=argparse.ArgumentParser(description=__doc__)
 for n in ('subject','enjarify','ecj','out'):p.add_argument(n,type=Path)
 p.add_argument('--dev3-helper',type=Path,help='only for testing a partial donor without unchanged listener')
 a=p.parse_args();a.out.mkdir(parents=True,exist_ok=False)
 sys.path.insert(0,str(a.enjarify.resolve()))
 from enjarify.parsedex import DexFile
 from enjarify.mutf8 import decode
 from enjarify.jvm import writeclass
 from enjarify.jvm.optimization import options
 src=a.out/'src';cls=a.out/'classes';cls.mkdir()
 found=set()
 def select(source,allowed):
  for b in dexes(source):
   for c in DexFile(b).classes:
    n=decode(c.name)
    if n not in allowed:continue
    if n in found:raise RuntimeError('duplicate '+n)
    d=cls/(n+'.class');d.parent.mkdir(parents=True,exist_ok=True);d.write_bytes(writeclass.toClassFile(c,options.NONE));found.add(n)
 select(a.subject,NAMES)
 if a.dev3_helper and NAMES-found=={'e/e/a/FabMenuMotionD4$1'}:select(a.dev3_helper,NAMES-found)
 if found!=NAMES:raise RuntimeError(str(NAMES-found))
 for k,v in STUB.items():
  d=src/(k+'.java');d.parent.mkdir(parents=True,exist_ok=True);d.write_text(java_source(k,v))
 subprocess.run(['java','-jar',str(a.ecj),'-1.8','-nowarn','-proc:none','-cp',str(cls),'-d',str(cls),*map(str,src.rglob('*.java')),str(Path(__file__).with_name('MotionProbe.java'))],check=True)
 subprocess.run(['java','-Xverify:all','-cp',str(cls),'e.e.a.MotionProbe'],check=True)
if __name__=='__main__': main()
