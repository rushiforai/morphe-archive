"""Execute DEX-projected callback and exact MiniSession apply methods with Android doubles.
Usage: python -B test_advanced.py BEFORE_SMALI AFTER_SMALI DONOR_DEX ENJARIFY SMALI_CP ECJ OUT
The mini probe extracts only apply(F), not Android rendering, playback, or lifecycle code.
"""
from pathlib import Path
import re, subprocess, sys
before, after, donor, enjarify, smali_cp, ecj, out = sys.argv[1:]
sys.path.insert(0,enjarify)
from enjarify.parsedex import DexFile
from enjarify.mutf8 import decode
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
out=Path(out); out.mkdir(parents=True,exist_ok=False)
src=out/'src'; classes=out/'classes'; classes.mkdir()
def project(dex, names, dest):
    got=set()
    for c in DexFile(Path(dex).read_bytes()).classes:
        name=decode(c.name)
        if name not in names: continue
        q=dest/(name+'.class'); q.parent.mkdir(parents=True,exist_ok=True)
        q.write_bytes(writeclass.toClassFile(c, options.NONE))
        got.add(name)
    assert got==set(names), got
project(donor,{'e/e/a/PredictiveBack264'},classes)
S={
'android/os/Build': 'public class Build {public static class VERSION{public static int SDK_INT=34;}}',
'android/util/Log':'public class Log{public static int w(String a,String b,Throwable t){return 0;}}',
'android/util/DisplayMetrics':'public class DisplayMetrics{public float density=2f;}',
'android/content/res/Resources':'public class Resources{public android.util.DisplayMetrics getDisplayMetrics(){return new android.util.DisplayMetrics();}}',
'android/view/WindowManager':'public interface WindowManager{class LayoutParams{public static final int FLAG_SECURE=8192;public int flags;}}',
'android/view/Window':'public class Window{public final WindowManager.LayoutParams p=new WindowManager.LayoutParams(); public WindowManager.LayoutParams getAttributes(){return p;}}',
'android/window/BackEvent':'public class BackEvent{final float p;final int e;public BackEvent(float p,int e){this.p=p;this.e=e;} public float getProgress(){return p;}public int getSwipeEdge(){return e;}}',
'android/window/OnBackInvokedCallback':'public interface OnBackInvokedCallback{void onBackInvoked();}',
'android/window/OnBackAnimationCallback':'public interface OnBackAnimationCallback extends OnBackInvokedCallback{void onBackStarted(BackEvent e);void onBackProgressed(BackEvent e);void onBackCancelled();}',
'android/window/OnBackInvokedDispatcher':'''public class OnBackInvokedDispatcher{
 public OnBackInvokedCallback current;public int regs,unregs;public boolean failAnimation, failCleanup;
 public void registerOnBackInvokedCallback(int p,OnBackInvokedCallback c){if(p!=0||current!=null)throw new AssertionError("duplicate/priority");current=c;regs++;if(failAnimation&&c instanceof OnBackAnimationCallback)throw new IllegalStateException();}
 public void unregisterOnBackInvokedCallback(OnBackInvokedCallback c){if(failCleanup)throw new IllegalStateException();if(current==c)current=null;unregs++;}
}''',
'android/app/Activity':'''public class Activity{
 public boolean focus=true,finishing=false,destroyed=false,settings=false;
 public final android.view.Window window=new android.view.Window();public final android.window.OnBackInvokedDispatcher dispatcher=new android.window.OnBackInvokedDispatcher();
 public boolean hasWindowFocus(){return focus;} public boolean isFinishing(){return finishing;} public boolean isDestroyed(){return destroyed;}
 public ClassLoader getClassLoader(){return getClass().getClassLoader();}public android.view.Window getWindow(){return window;}public android.window.OnBackInvokedDispatcher getOnBackInvokedDispatcher(){return dispatcher;}
}''',
'android/view/View':'''public class View{
 public static final int VISIBLE=0;public boolean attached=true,shown=true;public int visibility=0,h=10,requests=0;public float alpha=1,x=0;
 public ViewGroup.LayoutParams params;public java.util.ArrayList<OnAttachStateChangeListener> hooks=new java.util.ArrayList<>();
 public interface OnAttachStateChangeListener{void onViewAttachedToWindow(View v);void onViewDetachedFromWindow(View v);}
 public void addOnAttachStateChangeListener(OnAttachStateChangeListener l){hooks.add(l);}
 public void removeOnAttachStateChangeListener(OnAttachStateChangeListener l){hooks.remove(l);}
 public void detach(){attached=false;for(OnAttachStateChangeListener l:new java.util.ArrayList<>(hooks))l.onViewDetachedFromWindow(this);}
 public boolean isAttachedToWindow(){return attached;}public boolean isShown(){return shown;} public int getWindowVisibility(){return visibility;}
 public float getAlpha(){return alpha;}public void setAlpha(float v){alpha=v;}public float getTranslationX(){return x;}public void setTranslationX(float v){x=v;}
 public android.content.res.Resources getResources(){return new android.content.res.Resources();}
 public int getHeight(){return h;}public ViewGroup.LayoutParams getLayoutParams(){return params;}public void setLayoutParams(ViewGroup.LayoutParams p){params=p;requests++;}
}''',
'android/view/ViewGroup':'''public class ViewGroup extends View{
 public static class LayoutParams{public int height;}
 public static class MarginLayoutParams extends LayoutParams{public int topMargin;}
}''',
'android/widget/FrameLayout':'''public class FrameLayout extends android.view.ViewGroup{
 public static class LayoutParams extends android.view.ViewGroup.MarginLayoutParams{public int gravity;}
}''',
'android/widget/TextView':'public class TextView extends android.view.View{}',
'android/widget/LinearLayout':'public class LinearLayout extends android.view.ViewGroup{}',
'e/e/a/ExpressiveMotion264':'public final class ExpressiveMotion264{static boolean allowed=true;public static boolean startEnabled(android.view.View v){return allowed;}public static boolean enabled(android.view.View v){return allowed;}}',
'e/e/a/NicoliveActivity':'''public class NicoliveActivity extends android.app.Activity implements java.lang.reflect.InvocationHandler {
 android.widget.TextView heading=new android.widget.TextView();boolean watching=true,fullscreen=false;Object[] registration;int commits;
 public Object invoke(Object p, java.lang.reflect.Method m,Object[] a){switch(m.getName()){
 case "onBackInvoked": if(registration!=null && registration[1]==p&&!isFinishing()&&!isDestroyed()) commits++;return null;
 case "hashCode":return System.identityHashCode(p);case "equals":return a[0]==p;case "toString":return "back";default:return null;}}
}''',
'e/e/a/PlatformBackRegistration':'''public final class PlatformBackRegistration{
 public static Object[] register(android.app.Activity a,java.lang.reflect.InvocationHandler h,Object[] active){
 if(active!=null||android.os.Build.VERSION.SDK_INT<33)return active;
 android.window.OnBackInvokedCallback p=(android.window.OnBackInvokedCallback)java.lang.reflect.Proxy.newProxyInstance(a.getClassLoader(),new Class<?>[]{android.window.OnBackInvokedCallback.class},h);
 a.dispatcher.registerOnBackInvokedCallback(0,p);try{return new Object[]{a.dispatcher,p,android.window.OnBackInvokedDispatcher.class.getMethod("unregisterOnBackInvokedCallback",android.window.OnBackInvokedCallback.class)};}catch(Exception e){throw new AssertionError(e);}}
 public static void unregister(Object[] r){try{if(r!=null)((java.lang.reflect.Method)r[2]).invoke(r[0],r[1]);}catch(Exception ignored){}}
}''',
'e/e/a/MiniState225':'public class MiniState225{public float fraction;}',
'e/e/a/MiniSession225':'public class MiniSession225{public static boolean settings(android.app.Activity a){return a.settings;}}',
'e/e/a/VideoMiniPlayer':'public class VideoMiniPlayer{public static boolean floating=false; public static boolean layoutFloating(android.widget.FrameLayout f){return floating;}}',
}
for name,s in S.items():
    path=src/(name+'.java'); path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text("package "+name.rsplit('/',1)[0].replace('/','.')+";\n"+s)
subprocess.run(['java','-jar',ecj,'-1.8','-nowarn','-proc:none','-cp',str(classes),'-d',str(classes),*map(str,src.rglob('*.java')),str(Path(__file__).with_name('AdvancedProbe.java'))],check=True)
subprocess.run(['java','-Xverify:all','-cp',str(classes),'e.e.a.AdvancedProbe','back'],check=True)
for label,path in [('before',before),('after',after)]:
    raw=Path(path).read_text()
    meth=re.search(r'^\.method apply\(F\)V\n.*?^\.end method$',raw,re.M|re.S).group()
    fields=['panel:Landroid/widget/FrameLayout;', 'content:Landroid/widget/FrameLayout;', 'state:Le/e/a/MiniState225;', 'host:Landroid/app/Activity;', 'miniHeight:I','normalHeight:I','originalParams:Landroid/view/ViewGroup$LayoutParams;', 'row:Landroid/widget/LinearLayout;', 'shade:Landroid/view/View;']
    mini=''' .class public Le/e/a/MiniSession225$Session;
.super Ljava/lang/Object;
'''.lstrip()+'\n'.join('.field public '+f for f in fields)+'''
.method public constructor <init>()V
    .registers 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    return-void
.end method

'''+meth+'\n'
    d=out/label;d.mkdir()
    sm=d/'Mini.smali';sm.write_text(mini)
    dex=d/'probe.dex';subprocess.run(['java','-cp',smali_cp,'com.android.tools.smali.smali.Main','a','-a','28',str(sm),'-o',str(dex)],check=True)
    project(dex,{'e/e/a/MiniSession225$Session'},d)
    result=subprocess.check_output(['java','-Xverify:all','-cp',f'{d}:{classes}','e.e.a.AdvancedProbe','mini'],text=True)
    print(label,result.strip())
    if label=='before': baseline=result.split()
    else:
        assert baseline[0]==result.split()[0],(baseline,result)
        assert int(result.split()[1]) < int(baseline[1]),(baseline,result)
