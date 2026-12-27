"""Executed DEX control slices (not an Android, rendering, or assistive-technology test)."""
from pathlib import Path
import argparse,re,sys,zipfile,subprocess,tempfile
HERE=Path(__file__).resolve().parent
# Deliberately small doubles: View/Drawable geometry, MDC construction boundaries and native frame delivery.
STUBS={
'android.os.Build':'public class Build {public static class VERSION {public static int SDK_INT=37;} }',
'android.os.IBinder':'public interface IBinder {}',
'android.content.Context':'public class Context {public int color=0xfffcfcfc,accent=0xff116699; public android.view.accessibility.AccessibilityManager am=new android.view.accessibility.AccessibilityManager();public Object getSystemService(String s){return am;}public android.content.res.Resources getResources(){return new android.content.res.Resources();}}',
'android.content.res.Resources':'public class Resources {public android.util.DisplayMetrics getDisplayMetrics(){return new android.util.DisplayMetrics();}}',
'android.util.DisplayMetrics':'public class DisplayMetrics {public float density=1;}',
'android.content.res.ColorStateList':'public class ColorStateList { public static ColorStateList valueOf(int v){return new ColorStateList();}}',
'android.animation.TimeInterpolator':'public interface TimeInterpolator {float getInterpolation(float u);}',
'android.view.animation.Interpolator':'public interface Interpolator extends android.animation.TimeInterpolator{}',
'android.view.accessibility.AccessibilityManager':'public class AccessibilityManager {public boolean explore;public boolean isTouchExplorationEnabled(){return explore;}}',
'android.animation.StateListAnimator':'public class StateListAnimator{}',
'android.animation.ValueAnimator':'''public class ValueAnimator {public static boolean on=true;public static int made,starts;public static ValueAnimator last;boolean active;float fraction;AnimatorUpdateListener listener;TimeInterpolator interpolator;
public interface AnimatorUpdateListener {void onAnimationUpdate(ValueAnimator a);}public static boolean areAnimatorsEnabled(){return on;}
public static ValueAnimator ofFloat(float... f){made++;return last=new ValueAnimator();}public ValueAnimator setDuration(long d){if(d<=0)throw new AssertionError();return this;}public void setInterpolator(TimeInterpolator i){interpolator=i;}
public void addUpdateListener(AnimatorUpdateListener l){listener=l;}public void start(){starts++;active=true;tick(0);}public void cancel(){active=false;}public boolean isStarted(){return active;}
public void tick(float f){if(active){fraction=interpolator==null?f:interpolator.getInterpolation(f);listener.onAnimationUpdate(this);if(f==1)active=false;}}public float getAnimatedFraction(){return fraction;}}''',
'android.graphics.Rect':'''public class Rect {public int left=0,top=0,right=120,bottom=48;public boolean isEmpty(){return width()<=0||height()<=0;}public int width(){return right-left;}public int height(){return bottom-top;}}''',
'android.graphics.ColorFilter':'public class ColorFilter{}',
'android.graphics.Paint':'''public class Paint {public enum Style {STROKE,FILL} public Style style;public int color,alpha;public float width; public Paint(int n){}public void setStyle(Style s){style=s;}public void setColor(int c){color=c;}public void setAlpha(int v){alpha=v;}public ColorFilter setColorFilter(ColorFilter f){return f;}public void setStrokeWidth(float v){width=v;}}''',
'android.graphics.Canvas':'''public class Canvas {public float radius=-1,ring;public int ringInk,layers,alpha;public void drawRoundRect(float l,float t,float r,float b,float x,float y,Paint p){if(l>r||t>b||x<0||y<0||x>(r-l)*.51||y>(b-t)*.51)throw new AssertionError("bounds");layers++;if(p.style==Paint.Style.FILL){radius=x;alpha=p.alpha;}else {ring=p.width;ringInk=p.color;}}}''',
'android.graphics.drawable.Drawable':'''public class Drawable {public interface Callback{}public Callback callback;public android.graphics.Rect bounds=new android.graphics.Rect();public boolean vis=true;public boolean isVisible(){return vis;}public boolean setVisible(boolean v,boolean r){boolean old=vis;vis=v;return old!=v;}public android.graphics.Rect getBounds(){return bounds;}public Callback getCallback(){return callback;}public void invalidateSelf(){}public void jumpToCurrentState(){}public void draw(android.graphics.Canvas c){}public void setAlpha(int a){} public boolean setState(int[] s){return onStateChange(s);}protected boolean onStateChange(int[] s){return false;}}''',
'android.graphics.drawable.ColorDrawable':'public class ColorDrawable extends Drawable {public ColorDrawable(int c){}}',
'android.graphics.drawable.GradientDrawable':'public class GradientDrawable extends Drawable {public float radius;public int color;public void setCornerRadius(float r){radius=r;}public void setColor(int c){color=c;}}',
'android.graphics.drawable.RippleDrawable':'public class RippleDrawable extends Drawable {public Drawable content;public RippleDrawable(android.content.res.ColorStateList c,Drawable x,Drawable mask){content=x;}}',
'android.text.TextUtils':'public class TextUtils {public enum TruncateAt {END}}',
'android.view.View':'''public class View implements android.graphics.drawable.Drawable.Callback {public boolean attached=true,shown=true,enabled=true;public int window,minimum,minwidth;public int getMinimumWidth(){return minwidth;}public void setMinimumWidth(int n){minwidth=n;}public Object tag;public android.content.Context c;public android.graphics.drawable.Drawable bg;public View(android.content.Context c){this.c=c;}public boolean isAttachedToWindow(){return attached;}public boolean isShown(){return shown;}public boolean isEnabled(){return enabled;}public android.content.Context getContext(){return c;}public int getWindowVisibility(){return window;}public android.os.IBinder getWindowToken(){return attached?new android.os.IBinder(){}:null;}public int getMinimumHeight(){return minimum;}public void setMinimumHeight(int h){minimum=h;}public void setTag(Object t){tag=t;}public void setElevation(float v){}public void setStateListAnimator(android.animation.StateListAnimator a){}public void setBackgroundTintList(android.content.res.ColorStateList l){}public void setBackground(android.graphics.drawable.Drawable d){bg=d;d.callback=this;}}''',
'android.widget.TextView':'''public class TextView extends android.view.View {public String text;public float sp;public int minh,max,mw; public int getMinWidth(){return mw;}public void setMinWidth(int w){mw=w;}public TextView(android.content.Context c){super(c);}public void setText(CharSequence s){text=s.toString();}public void setTextColor(int v){}public void setTextSize(float v){sp=v;}public void setAllCaps(boolean b){}public void setSingleLine(boolean b){}public void setMaxLines(int n){max=n;}public void setEllipsize(android.text.TextUtils.TruncateAt t){}public void setMinHeight(int x){minh=x;}public int getMinHeight(){return minh;}}''',
'android.widget.Button':'public class Button extends TextView {public Button(android.content.Context c){super(c);}}',
'android.widget.CompoundButton':'public class CompoundButton extends Button {public boolean checked;public CompoundButton(android.content.Context c){super(c);}public void setChecked(boolean v){checked=v;}public void setButtonTintList(android.content.res.ColorStateList x){}}',
'android.widget.CheckBox':'public class CheckBox extends CompoundButton {public CheckBox(android.content.Context c){super(c);}}',
'android.widget.LinearLayout':'public class LinearLayout extends android.view.View {public android.view.View last;public LinearLayout(android.content.Context c){super(c);}public void addView(android.view.View v){last=v;}}',
'android.widget.PopupWindow':'public class PopupWindow {public int dismissed;public void dismiss(){dismissed++;}}',
'e.e.a.UiDialogs':'class UiDialogs {static int surface(android.content.Context c){return c.color;}static int accent(android.content.Context c){return c.accent;}}',
'e.e.a.PanelUi':'class PanelUi {static int ink(android.content.Context c){return c.color==0xfffcfcfc?0xff000000:-1;}static int dp(android.content.Context c,int d){return d;}}',
'e.e.a.UiStrings':'class UiStrings {static String translate(String s){return "loc:"+s;}}',
'e.e.a.FeedMaterialButtons276':'''class FeedMaterialButtons276 {static int mode,calls;static android.widget.Button createClear(android.content.Context c,String s){calls++;if(mode==1)return null;if(mode==2)throw new LinkageError();if(mode==3)throw new IllegalArgumentException();android.widget.Button b=new android.widget.Button(c);b.tag="dialog";b.setText(s);return b;}}''',
'e.e.a.RankingMaterialCheck44':'class RankingMaterialCheck44 {static int calls;static android.widget.CheckBox create(android.content.Context c){calls++;return new android.widget.CheckBox(c);}}',
'e.e.a.RankingCheck44':'class RankingCheck44 {static int calls;static android.widget.CheckBox create(android.content.Context c){calls++;return new android.widget.CheckBox(c);}}',
'e.e.a.M3Close43':'class M3Close43 {static void rankingCheck(android.widget.CompoundButton c){}}',
}
def blobs(p):
    if not zipfile.is_zipfile(p):return [p.read_bytes()]
    with zipfile.ZipFile(p) as z:
        keys=['nicoid/helpers.mpe','nicoid/material-slider.mpe'] if 'nicoid/helpers.mpe' in z.namelist() else [k for k in z.namelist() if re.fullmatch(r'classes\d*\.dex',k)]
        return [z.read(k) for k in keys]
def main():
    ap=argparse.ArgumentParser();ap.add_argument('subject',type=Path);ap.add_argument('enjarify',type=Path);ap.add_argument('ecj',type=Path);ap.add_argument('--baseline',action='store_true');ap.add_argument('--support',type=Path,action='append',default=[]);a=ap.parse_args()
    sys.path.insert(0,str(a.enjarify.resolve()))
    from enjarify.parsedex import DexFile
    from enjarify.mutf8 import decode
    from enjarify.jvm import writeclass
    from enjarify.jvm.optimization import options
    def index(paths,unique=False):
        out={}
        for p in paths:
            for data in blobs(p):
                for cl in DexFile(data).classes:
                    n=decode(cl.name)
                    if n.startswith('e/e/a/'):
                        if unique and n[6:] in out: raise ValueError('duplicate in subject: '+n)
                        out[n[6:]]=cl
        return out
    required={'PlaylistVisualD2':{'ripple','dp','shape','surface','ink','contrast','lum','mix','accent','legible'},'InfoSplitGlass265':{'lambda$0'},'InfoSplitGlass265$Choice':None,'AmbientSettings$Editor':{'check'}}
    if not a.baseline:required.update(ExpressiveControl264=None,MorphCommand264=None,ExpressiveMotion264=None)
    classes=index(a.support); subject=index([a.subject],True);classes.update(subject)
    for k in required:
        if k not in subject and k not in {'InfoSplitGlass265$Choice','ExpressiveMotion264'}:raise ValueError('not in subject: '+k)
    with tempfile.TemporaryDirectory() as td:
        w=Path(td); src=w/'src'; dest=w/'cls'; dest.mkdir(); dest.joinpath('e/e/a').mkdir(parents=True)
        for name,pick in required.items():
            c=classes[name];c.parseData()
            if pick:
                c.data.methods=[m for m in c.data.methods if decode(m.id.name) in pick]
                assert {decode(m.id.name) for m in c.data.methods}==pick
                c.data.fields=[f for f in c.data.fields if name=='AmbientSettings$Editor' and decode(f.id.name) in {'c','tint'}]
            (dest/('e/e/a/'+name+'.class')).write_bytes(writeclass.toClassFile(c,options.NONE))
        for fq,body in STUBS.items():
            p=src/(fq.replace('.','/')+'.java');p.parent.mkdir(parents=True,exist_ok=True);p.write_text('package '+fq.rsplit('.',1)[0]+';\n'+body)
        subprocess.run(['java','-jar',str(a.ecj),'-8','-nowarn','-proc:none','-cp',str(dest),'-d',str(dest),*(str(p) for p in src.rglob('*.java')),str(HERE/'ControlProbe.java')], check=True)
        subprocess.run(['java','-Xverify:all','-cp',str(dest),'e.e.a.ControlProbe','base' if a.baseline else 'candidate'],check=True)
if __name__=='__main__':main()
