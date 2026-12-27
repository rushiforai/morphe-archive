#!/usr/bin/env python3
"""Execute exact candidate/baseline DEX opcodes on JVM; Android view/clock/drawing boundaries are small stand-ins, not device measurements."""
import sys,subprocess,zipfile,tempfile,hashlib
from pathlib import Path
base,candidate,enc,ecj=map(lambda p:Path(p).resolve(),sys.argv[1:5])
sys.path.insert(0,str(enc))
from enjarify.parsedex import DexFile
from enjarify.mutf8 import decode
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
project={
'ReorderMotion98':({'videoTarget'},{'sourceIndex'}),
'RowShift264':None,'ListSignal264':None,'InfoSplitLayout265$Chevron':None,
'SearchSuggestions$CandidateAdapter':({'<init>','set'},{'context','values'})}
stubs={
'android/content/Context':'public class Context {}',
'android/graphics/Rect':'public class Rect {public int width(){return 20;} public int height(){return 20;} public float exactCenterX(){return 10;} public float exactCenterY(){return 10;}}',
'android/graphics/ColorFilter':'public class ColorFilter {}',
'android/graphics/Paint':'public class Paint {public enum Cap {ROUND} public enum Style {STROKE} public Paint(int f){} public void setColor(int x){} public void setStrokeWidth(float x){} public void setStrokeCap(Cap x){} public void setStyle(Style x){} public void setAlpha(int x){} public ColorFilter setColorFilter(ColorFilter x){return x;}}',
'android/graphics/Canvas':'public class Canvas {public float side,mid; public int lines; public void drawLine(float a,float b,float c,float d,Paint p){if((lines++ & 1)==0){side=b;mid=d;}}}',
'android/graphics/drawable/Drawable':'public abstract class Drawable { public interface Callback{} public Callback cb; android.graphics.Rect b=new android.graphics.Rect(); public Callback getCallback(){return cb;} public android.graphics.Rect getBounds(){return b;} public void invalidateSelf(){} }',
'android/animation/TimeInterpolator':'public interface TimeInterpolator {float getInterpolation(float t);}',
'android/animation/ValueAnimator':'public class ValueAnimator {public interface AnimatorUpdateListener {void onAnimationUpdate(ValueAnimator a);} public static ValueAnimator last; private float t; private boolean on; private AnimatorUpdateListener l; public static ValueAnimator ofFloat(float... f){return last=new ValueAnimator();} public void addUpdateListener(AnimatorUpdateListener l){this.l=l;} public ValueAnimator setDuration(long d){return this;} public void setInterpolator(TimeInterpolator t){} public float getAnimatedFraction(){return t;} public boolean isStarted(){return on;} public void cancel(){on=false;} public void start(){on=true; tick(0);} public void tick(float x){if(on){t=x;l.onAnimationUpdate(this);if(x==1)on=false;}}}',
'android/text/TextUtils':'public class TextUtils {public static boolean equals(CharSequence a,CharSequence b){return a==b||a!=null&&a.toString().contentEquals(b);} public static boolean isEmpty(CharSequence a){return a==null||a.length()==0;}}',
'android/view/animation/Transformation':'public class Transformation {}',
'android/view/animation/Interpolator':'public interface Interpolator extends android.animation.TimeInterpolator {}',
'android/view/animation/Animation':'public class Animation {public long ms;public boolean ended,fill; public void setDuration(long x){ms=x;}public void setInterpolator(Interpolator x){}public void setFillAfter(boolean x){fill=x;}public boolean hasEnded(){return ended;} protected void applyTransformation(float t,Transformation x){} }',
'android/view/animation/AlphaAnimation':'public class AlphaAnimation extends Animation {public float from,to;public AlphaAnimation(float f,float t){from=f;to=t;} }',
'android/view/animation/TranslateAnimation':'public class TranslateAnimation extends Animation {public float x1,x2,y1,y2;public TranslateAnimation(float a,float b,float c,float d){x1=a;x2=b;y1=c;y2=d;} }',
'android/view/View':'public class View implements android.graphics.drawable.Drawable.Callback {public boolean allow=true,visible=true,activated;public float rotation;public int top,h,starts;public android.view.animation.Animation a;public android.view.animation.Animation getAnimation(){return a;}public void clearAnimation(){a=null;}public void startAnimation(android.view.animation.Animation b){a=b;starts++;}public int getTop(){return top;}public int getHeight(){return h;}public void setRotation(float x){rotation=x;}public float getRotation(){return rotation;}public boolean isActivated(){return activated;} }',
'android/widget/ImageButton':'public class ImageButton extends android.view.View {public android.graphics.drawable.Drawable icon;public android.graphics.drawable.Drawable getDrawable(){return icon;}}',
'android/widget/PopupWindow':'public class PopupWindow {public boolean showing;public boolean isShowing(){return showing;}}',
'android/widget/ListView':'public class ListView extends android.view.View {public int first,visits;public android.view.View[] rows;public int getFirstVisiblePosition(){return first;}public int getChildCount(){return rows.length;}public android.view.View getChildAt(int i){visits++;return rows[i];} }',
'android/widget/TextView':'public class TextView extends android.view.View {public CharSequence text=""; public int writes;public CharSequence getText(){return text;}public void setText(CharSequence s){text=s;writes++;} }',
'android/widget/BaseAdapter':'public class BaseAdapter {public int notifications;public void notifyDataSetChanged(){notifications++;}}',
'android/widget/Filterable':'public interface Filterable {}',
'e/e/a/ExpressiveMotion264':'class ExpressiveMotion264 {static final android.view.animation.Interpolator f=x->x;static float scale=1; static long duration(android.view.View v,long d){return startEnabled(v)?Math.round(d*scale):0;} static boolean startEnabled(android.view.View v){return v.allow&&v.visible&&scale>0;}static boolean visible(android.view.View v){return v.visible;}static boolean enabled(android.view.View v){return startEnabled(v);}static android.view.animation.Interpolator fastEffects(){return f;}static android.view.animation.Interpolator fastSpatial(){return f;}}',
'e/e/a/SplitState44':'class SplitState44 {static void update(android.view.View v,android.widget.PopupWindow p){if(v instanceof android.widget.ImageButton){v.activated=p!=null&&p.isShowing();v.setRotation(v.activated?180f:0f);}}}'
}
def read(asset):
 if zipfile.is_zipfile(asset):
  with zipfile.ZipFile(asset) as z:return z.read('nicoid/helpers.mpe')
 return asset.read_bytes()
def dump(d,cp,old):
 found=set()
 for c in DexFile(d).classes:
  name=decode(c.name)
  if not name.startswith('e/e/a/'):continue
  n=name[6:]
  if n not in project or old and n!='ReorderMotion98':continue
  cut=project[n]
  if cut:
   c.parseData()
   c.data.methods=[m for m in c.data.methods if decode(m.id.name) in cut[0]]
   c.data.fields=[f for f in c.data.fields if decode(f.id.name) in cut[1]]
  if old:c.name=b'e/e/a/ReorderMotion98'
  path=cp/(name+'.class');path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(writeclass.toClassFile(c,options.NONE));found.add(n)
 assert found==({'ReorderMotion98'} if old else set(project)),found
with tempfile.TemporaryDirectory() as temp:
 root=Path(temp); cp=root/'cand';old=root/'old';src=root/'src'; old.mkdir(); cp.mkdir();src.mkdir()
 for n,body in stubs.items():
  f=(src/n).with_suffix('.java');f.parent.mkdir(parents=True,exist_ok=True);f.write_text('package '+n.rsplit('/',1)[0].replace('/','.')+'; '+body)
 (src/'e/e/a/Cases.java').write_bytes(Path(__file__).with_name('Cases.java').read_bytes())
 dump(read(candidate),cp,False); dump(read(base),old,True)
 java=['java','-XX:-UsePerfData','-Xmx420m']
 subprocess.run(java+['-jar',str(ecj),'-17','-nowarn','-proc:none','-cp',str(cp),'-d',str(cp),*[str(f) for f in src.rglob('*.java')]],check=True)
 for label,classpath in [('baseline',str(old)+':'+str(cp)),('candidate',str(cp))]:
  subprocess.run(java+['-Xverify:all','-cp',classpath,'e.e.a.Cases',label],check=True)
 print('Candidate SHA-256',hashlib.sha256(candidate.read_bytes()).hexdigest())
