"""Execute projected NavigationEntrance264 from real MPP, APK, or donor DEX using Android doubles.
Usage: python test_navigation.py SUBJECT ENJARIFY ECJ OUT --base-probe PATH_TO_dev4/motion/test_motion.py
Controls use linear scheme doubles to test ownership and gating, not Android screenshots or FPS.
"""
from pathlib import Path
import subprocess, sys, importlib.util, argparse
p=argparse.ArgumentParser(description=__doc__)
for n in ("subject","enjarify","ecj","out"):p.add_argument(n,type=Path)
p.add_argument('--base-probe',type=Path,default=Path(__file__).resolve().parents[2]/'v2.6.4-dev.4/motion/test_motion.py')
a=p.parse_args(); spec=importlib.util.spec_from_file_location('stub264',a.base_probe)
base=importlib.util.module_from_spec(spec);spec.loader.exec_module(base)
sys.path.insert(0,str(a.enjarify.resolve()))
from enjarify.parsedex import DexFile
from enjarify.mutf8 import decode
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
src=a.out/'src';cls=a.out/'classes';cls.mkdir(parents=True,exist_ok=False)
n='e/e/a/NavigationEntrance264'; found=0
for b in base.dexes(a.subject):
 for c in DexFile(b).classes:
  if decode(c.name)==n:
   d=cls/(n+'.class');d.parent.mkdir(parents=True,exist_ok=True);d.write_bytes(writeclass.toClassFile(c,options.NONE));found+=1
if found!=1:raise RuntimeError('missing/duplicated motion owner')
S=dict(base.STUB)
def extra(k,code):S[k]=S[k][:S[k].rindex('}')]+code+'}'
extra('android/content/Context','public android.content.ContentResolver getContentResolver(){return new android.content.ContentResolver();}')
extra('android/view/View','''public android.view.ViewGroup parent;public android.view.ViewParent getParent(){return parent;}public int dir,vis,w=480;public float x;public boolean transientState;
 public android.view.animation.Animation animation;
 public android.content.res.Resources getResources(){return new android.content.res.Resources();}
 public float getAlpha(){return alpha;}public int getWidth(){return w;}public boolean hasTransientState(){return transientState;}
 public float getTranslationX(){return x;} public void setTranslationX(float q){x=q;}
 public int getVisibility(){return vis;}public int getLayoutDirection(){return dir;}
 public android.view.animation.Animation getAnimation(){return animation;}public void startAnimation(android.view.animation.Animation a){animation=a;}
 public void attach(){attached=true;for(OnAttachStateChangeListener l:new java.util.ArrayList<>(hooks))l.onViewAttachedToWindow(this);}
''')
extra('android/animation/ValueAnimator','''public void removeUpdateListener(AnimatorUpdateListener a){if(a==update)update=null;}
 public void removeListener(AnimatorListener a){if(listener==a)listener=null;}public boolean isRunning(){return started&&!canceled;}''')
S.update({
'android/content/ContentResolver':'public class ContentResolver {}',
'android/util/DisplayMetrics':'public class DisplayMetrics {public float density=2f;}',
'android/content/res/Resources':'public class Resources {public android.util.DisplayMetrics getDisplayMetrics(){return new android.util.DisplayMetrics();}}',
'android/provider/Settings':'public class Settings {public static class Global {public static float transition=1,scale=1;public static boolean fail;public static float getFloat(android.content.ContentResolver c,String k,float d){if(fail)throw new SecurityException();return "transition_animation_scale".equals(k)?transition:scale;}}}',
'android/view/animation/Animation':'public class Animation {public boolean ended,fill;public long duration;public boolean hasEnded(){return ended;}public void setDuration(long d){duration=d;}public void setFillAfter(boolean b){fill=b;}public void setInterpolator(Interpolator i){}}',
'android/view/animation/AlphaAnimation':'public class AlphaAnimation extends Animation {public float from,to;public AlphaAnimation(float f,float t){from=f;to=t;}}',
'android/view/ViewGroup':'public class ViewGroup extends View implements ViewParent {public java.util.ArrayList<View> children=new java.util.ArrayList<>();public int getChildCount(){return children.size();}public View getChildAt(int i){return children.get(i);}}',
'android/view/ViewParent':'public interface ViewParent {}',
'android/widget/LinearLayout':'public class LinearLayout extends android.view.ViewGroup {}',
'android/widget/ScrollView':'public class ScrollView extends android.view.ViewGroup {}',
'e/e/a/LocalPlaylists':'class LocalPlaylists {static class Page {android.widget.LinearLayout root; String folder; android.widget.ListView videoList; CatalogReorder98 catalog98;}}',
'e/e/a/CatalogReorder98':'class CatalogReorder98 {android.widget.ScrollView scroll;}',
'android/widget/ListView':'public class ListView extends android.view.ViewGroup {}',
'android/widget/TextView':'public class TextView extends android.view.View {}',
'e/e/a/UiDialogs':'class UiDialogs {static boolean glass,sample;static boolean glassPref27(android.content.Context c,String k){return glass;}static boolean glassMaySample24(android.content.Context c){return sample;}}',
'e/e/a/ExpressiveMotion264':'''final class ExpressiveMotion264 {static boolean off,save;
 static android.view.animation.Interpolator linear=x->x;
 static boolean systemEnabled(){return !off&&android.os.Build.VERSION.SDK_INT>=26;}
 static boolean enabled(android.view.View v){return systemEnabled()&&v.attached&&v.shown&&v.windowVisibility==0;}
 static long duration(android.view.View v,long base){if(!startEnabled(v)||android.provider.Settings.Global.fail)return 0;
 float s=android.provider.Settings.Global.scale;if(!(s>0 && s<=10))return 0;return Math.round(base*(double)s);}
 static boolean startEnabled(android.view.View v){return v!=null&&enabled(v)&&!save;}
 static android.view.animation.Interpolator fastEffects(){return linear;}static android.view.animation.Interpolator indicator(){return linear;}}'''
})
for k,s in S.items():
 d=src/(k+'.java');d.parent.mkdir(parents=True,exist_ok=True);d.write_text(base.java_source(k,s))
subprocess.run(['java','-jar',str(a.ecj),'-1.8','-nowarn','-proc:none','-cp',str(cls),'-d',str(cls),*map(str,src.rglob('*.java')),str(Path(__file__).with_name('NavigationProbe.java'))],check=True)
subprocess.run(['java','-Xverify:all','-cp',str(cls),'e.e.a.NavigationProbe'],check=True)
