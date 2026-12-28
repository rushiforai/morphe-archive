"""Run actual compiled QualityLabel265 against Android-like layout/paint, ViewOverlay, spans
and lifecycle. Usage: quality_label.py <compiled classes> <ecj.jar>. No decoder/network claim."""
from pathlib import Path
import sys,subprocess,tempfile
T={
'android.os.Looper':'public class Looper{private static final Looper MAIN=new Looper();public static Looper myLooper(){return MAIN;}public static Looper getMainLooper(){return MAIN;}}',
'android.content.Context':'public class Context{public final android.view.accessibility.AccessibilityManager access=new android.view.accessibility.AccessibilityManager();public Object getSystemService(String s){return access;}}',
'android.view.accessibility.AccessibilityManager':'''public class AccessibilityManager{
 public interface TouchExplorationStateChangeListener{void onTouchExplorationStateChanged(boolean enabled);}
 public boolean active;public final java.util.ArrayList<TouchExplorationStateChangeListener> listeners=new java.util.ArrayList<>();
 public boolean isTouchExplorationEnabled(){return active;}public boolean addTouchExplorationStateChangeListener(TouchExplorationStateChangeListener l){return listeners.add(l);}public boolean removeTouchExplorationStateChangeListener(TouchExplorationStateChangeListener l){return listeners.remove(l);}
 public void set(boolean b){active=b;for(TouchExplorationStateChangeListener l:new java.util.ArrayList<>(listeners))l.onTouchExplorationStateChanged(b);}
}''',
'android.graphics.Rect':'public class Rect{}',
'android.graphics.ColorFilter':'public class ColorFilter{}',
'android.graphics.Typeface':'public class Typeface{}',
'android.graphics.PixelFormat':'public class PixelFormat{public static final int TRANSLUCENT=-3;}',
'android.graphics.Paint':'''public class Paint {
 public int color=0xffeeeeee,alpha=255,shadow;public float size=14,radius,dx,dy;public Typeface typeface=new Typeface();
 public Paint(){}public Paint(Paint p){color=p.color;alpha=p.alpha;size=p.size;typeface=p.typeface;radius=p.radius;dx=p.dx;dy=p.dy;shadow=p.shadow;}
 public void setColor(int c){color=c;alpha=c>>>24;}public int getAlpha(){return alpha;}public void setAlpha(int a){alpha=a;}
 public float getTextSize(){return size;}public Typeface getTypeface(){return typeface;}public float measureText(String s){return s.length()*size*.5f;}
 public void setShadowLayer(float r,float x,float y,int c){radius=r;dx=x;dy=y;shadow=c;}public void clearShadowLayer(){radius=0;shadow=0;}
}''',
'android.graphics.Canvas':'public class Canvas{public String text;public float x,y;public int alpha,shadow,draws;public void drawText(String s,float x,float y,Paint p){this.text=s;this.x=x;this.y=y;alpha=p.alpha;shadow=p.shadow;draws++;}}',
'android.graphics.drawable.Drawable':'public abstract class Drawable{public int left,top,right,bottom,invalidations;public abstract void draw(android.graphics.Canvas c);public void setBounds(int l,int t,int r,int b){left=l;top=t;right=r;bottom=b;}public void invalidateSelf(){invalidations++;}public abstract void setAlpha(int n);public abstract void setColorFilter(android.graphics.ColorFilter f);public abstract int getOpacity();}',
'android.text.TextPaint':'public class TextPaint extends android.graphics.Paint{public TextPaint(android.graphics.Paint p){super(p);}}',
'android.text.Spanned':'public interface Spanned extends CharSequence{int SPAN_EXCLUSIVE_EXCLUSIVE=33;int getSpanStart(Object o);int getSpanEnd(Object o);}',
'android.text.Spannable':'public interface Spannable extends Spanned{void setSpan(Object o,int start,int end,int flags);void removeSpan(Object o);}',
'android.text.SpannableString':'''public class SpannableString implements Spannable {
 final String text;public Object span;public int a,z;public SpannableString(CharSequence s){text=s.toString();}
 public int length(){return text.length();}public char charAt(int p){return text.charAt(p);}public CharSequence subSequence(int a,int b){return text.substring(a,b);}public String toString(){return text;}
 public void setSpan(Object o,int a,int z,int flags){span=o;this.a=a;this.z=z;}public int getSpanStart(Object o){return span==o?a:-1;}public int getSpanEnd(Object o){return span==o?z:-1;}public void removeSpan(Object o){if(span==o)span=null;}
}''',
'android.text.TextUtils':'public class TextUtils{public static boolean equals(CharSequence a,CharSequence b){return java.util.Objects.equals(a==null?null:a.toString(),b==null?null:b.toString());}}',
'android.text.style.CharacterStyle':'public abstract class CharacterStyle{public abstract void updateDrawState(android.text.TextPaint p);}',
'android.text.style.UpdateAppearance':'public interface UpdateAppearance{}',
'android.text.method.TransformationMethod':'public interface TransformationMethod{CharSequence getTransformation(CharSequence source,android.view.View v);}',
'android.text.Layout':'''public class Layout {
 public final CharSequence text;public int width,lines=1,ellipsis,dir=1;public boolean rtl;public float size;
 public Layout(CharSequence t,int w,float s){text=t;width=w;size=s;}
 public CharSequence getText(){return text;}public int getLineCount(){return lines;}public int getEllipsisCount(int n){return ellipsis;}public int getParagraphDirection(int l){return dir;}public boolean isRtlCharAt(int i){return rtl;}
 public float getPrimaryHorizontal(int i){return (width-text.length()*size*.5f)*.5f+i*size*.5f;}public int getWidth(){return width;}public int getLineBaseline(int n){return 15;}
}''',
'android.view.ViewOverlay':'''public class ViewOverlay {
 public final java.util.ArrayList<android.graphics.drawable.Drawable> layers=new java.util.ArrayList<>();
 public void add(android.graphics.drawable.Drawable d){layers.add(d);}public void remove(android.graphics.drawable.Drawable d){layers.remove(d);}
 public android.graphics.Canvas draw(){android.graphics.Canvas c=new android.graphics.Canvas();for(android.graphics.drawable.Drawable d:new java.util.ArrayList<>(layers))d.draw(c);return c;}
}''',
'android.view.View':'''public class View {
 public interface OnAttachStateChangeListener{void onViewAttachedToWindow(View v);void onViewDetachedFromWindow(View v);}
 public android.content.Context context;public boolean attached=true,enabled=true,shown=true,clipped=false;public int invalidations,width=120,height=44,scrollX,scrollY;public Object tag;public CharSequence description;
 public View(android.content.Context c){context=c;}public android.content.Context getContext(){return context;}public boolean isEnabled(){return enabled;}public boolean isAttachedToWindow(){return attached;}public boolean getGlobalVisibleRect(android.graphics.Rect r){return !clipped&&shown&&attached;}
 public int getWidth(){return width;}public int getHeight(){return height;}public int getScrollX(){return scrollX;}public int getScrollY(){return scrollY;}
 public Object getTag(){return tag;}public void setContentDescription(CharSequence d){description=d;}public CharSequence getContentDescription(){return description;}public void invalidate(){invalidations++;}
 public final ViewOverlay overlay=new ViewOverlay();public ViewOverlay getOverlay(){return overlay;}
 public final java.util.ArrayList<OnAttachStateChangeListener> listeners=new java.util.ArrayList<>();public void addOnAttachStateChangeListener(OnAttachStateChangeListener l){listeners.add(l);}
 public void attach(boolean at){attached=at;for(OnAttachStateChangeListener l:new java.util.ArrayList<>(listeners)){if(at)l.onViewAttachedToWindow(this);else l.onViewDetachedFromWindow(this);}}
 public final java.util.ArrayList<Runnable> posted=new java.util.ArrayList<>();public boolean post(Runnable r){posted.add(r);return true;}public void drain(){while(!posted.isEmpty())posted.remove(0).run();}
}''',
'android.widget.TextView':'''public class TextView extends android.view.View {
 public int sets,lines=1,ellipsis,dir=1,padLeft=3,padRight=3,padTop=7,layoutWidthOverride=0;public boolean rtl,dropSpan;public CharSequence text="";
 public final android.text.TextPaint paint=new android.text.TextPaint(new android.graphics.Paint());
 public TextView(android.content.Context c){super(c);}public void setText(CharSequence s){text=s;sets++;}public CharSequence getText(){return text;}
 public android.text.Layout getLayout(){CharSequence value=dropSpan?text.toString():text;android.text.Layout l=new android.text.Layout(value,layoutWidthOverride>0?layoutWidthOverride:width-padLeft-padRight,paint.size);l.lines=lines;l.ellipsis=ellipsis;l.dir=dir;l.rtl=rtl;return l;}
 public android.text.method.TransformationMethod getTransformationMethod(){return dropSpan?(s,v)->s.toString():null;}
 public int getCompoundPaddingLeft(){return padLeft;}public int getCompoundPaddingRight(){return padRight;}public int getTotalPaddingTop(){return padTop;}public android.text.TextPaint getPaint(){return paint;}
 public int getCurrentTextColor(){return paint.color;}public float getTextSize(){return paint.size;}public android.graphics.Typeface getTypeface(){return paint.typeface;}
 public float getShadowRadius(){return paint.radius;}public float getShadowDx(){return paint.dx;}public float getShadowDy(){return paint.dy;}public int getShadowColor(){return paint.shadow;}
 public android.text.TextPaint suffixPaint(){android.text.TextPaint p=new android.text.TextPaint(paint);if(text instanceof android.text.SpannableString){Object span=((android.text.SpannableString)text).span;if(span instanceof android.text.style.CharacterStyle)((android.text.style.CharacterStyle)span).updateDrawState(p);}return p;}
}''',
'android.widget.Button':'public class Button extends TextView{public Button(android.content.Context c){super(c);}}',
'android.animation.Animator':'public class Animator{public interface AnimatorListener{void onAnimationEnd(Animator a);}}',
'android.animation.AnimatorListenerAdapter':'public class AnimatorListenerAdapter implements Animator.AnimatorListener{public void onAnimationEnd(Animator a){}}',
'android.animation.TimeInterpolator':'public interface TimeInterpolator{float getInterpolation(float x);}',
'android.animation.ValueAnimator':'''public class ValueAnimator extends Animator {
 public interface AnimatorUpdateListener{void onAnimationUpdate(ValueAnimator a);}public static ValueAnimator last;public static int starts;public boolean started;public float f;public long duration;
 public AnimatorUpdateListener update;public AnimatorListener end;
 public static ValueAnimator ofFloat(float... x){return new ValueAnimator();}public void setInterpolator(TimeInterpolator t){}public void addListener(AnimatorListener a){end=a;}public void addUpdateListener(AnimatorUpdateListener u){update=u;}public ValueAnimator setDuration(long l){duration=l;return this;}public boolean isStarted(){return started;}public float getAnimatedFraction(){return f;}
 public void start(){last=this;starts++;started=true;tick(0);}public void cancel(){if(started){started=false;if(end!=null)end.onAnimationEnd(this);}}public void tick(float x){if(started){f=x;update.onAnimationUpdate(this);if(x>=1&&started)cancel();}}
}''',
'com.sauzask.nicoid.NicoidVideoFragment':'public class NicoidVideoFragment{public String b0="sm1";}',
'com.sauzask.nicoid.NicoidPopupViewService':'public class NicoidPopupViewService{public String f="sm2";}',
'e.e.a.ExpressiveMotion264':'class ExpressiveMotion264{static boolean system=true,allowed=true;static boolean visible(android.view.View v){return v.shown&&v.attached;}static boolean systemEnabled(){return system;}static boolean startEnabled(android.view.View v){return allowed&&system&&visible(v)&&!v.getContext().access.active;}}',
'e.e.a.QualityLabelTest':'''import android.widget.Button;import android.content.Context;import android.animation.ValueAnimator;import android.graphics.Canvas;import android.text.*;import com.sauzask.nicoid.*;
public class QualityLabelTest {
 static int checks;
 static void ck(boolean b){if(!b)throw new AssertionError("check "+(checks+1));checks++;}
 static void eq(Object a,Object b){ck(java.util.Objects.equals(a,b));}
 static void tick(float f){ValueAnimator.last.tick(f);}static int starts(){return ValueAnimator.starts;}
 static Button top(Context c){Button b=new Button(c);b.tag="modern-quality";b.description="画質";return b;}
 static boolean active(Button b){return b.overlay.layers.size()==1;}
 static void cleared(Button b,String value){eq(b.getText().toString(),value);ck(b.overlay.layers.isEmpty());ck(b.suffixPaint().getAlpha()==b.paint.getAlpha());ck(b.context.access.listeners.isEmpty());}
 static void top(Button b,String v,Object owner){QualityLabel265.top(b,v,owner,0);}
 static void menu(Button b,String v,Object owner){QualityLabel265.menu(b,v,owner,"画質",true);}
 public static void main(String[] args){
  Context c=new Context();NicoidVideoFragment f=new NicoidVideoFragment();Button b=top(c);
  b.paint.setShadowLayer(2,1,1,0xff000000);
  int began=starts();top(b,"720p",f);cleared(b,"720p");eq(b.description.toString(),"画質 720p");int sets=b.sets;top(b,"720p",f);ck(starts()==began&&b.sets==sets);
  top(b,"1080p",f);eq(b.getText().toString(),"1080p");eq(b.description.toString(),"画質 1080p");ck(active(b));ck(starts()==began+1);ck(ValueAnimator.last.duration==210);ck(b.suffixPaint().getAlpha()==0&&b.suffixPaint().shadow==0);
  Canvas old=b.overlay.draw();eq(old.text,"720p");ck(old.alpha==255&&old.y==22&&old.x>0&&old.shadow==0xff000000);int count=b.sets;
  top(b,"1080p",f);ck(b.sets==count&&active(b)&&starts()==began+1);
  tick(.17f);old=b.overlay.draw();eq(old.text,"720p");ck(old.alpha>0&&old.alpha<255&&b.suffixPaint().getAlpha()==0&&old.shadow>>>24<255);
  tick(.34f);old=b.overlay.draw();ck(old.draws==0&&b.suffixPaint().getAlpha()==0);
  tick(.7f);old=b.overlay.draw();ck(old.draws==0&&b.suffixPaint().getAlpha()>0&&b.suffixPaint().getAlpha()<255&&b.suffixPaint().shadow>>>24<255);
  tick(1);cleared(b,"1080p");ck(b.sets==count);eq(b.description.toString(),"画質 1080p");
  Button m=new Button(c);menu(m,"画質 720p",f);began=starts();menu(m,"画質 1080p",f);ck(active(m)&&starts()==began+1);eq(m.description.toString(),"画質 1080p");ck(((SpannableString)m.text).a==3&&((SpannableString)m.text).z==8);old=m.overlay.draw();eq(old.text,"720p");ck(old.y==22);tick(1);cleared(m,"画質 1080p");
  // Same owner rollback stops both surfaces, suppresses next changed actual value once.
  top(b,"480p",f);ck(active(b));QualityLabel265.failed(f);cleared(b,"480p");began=starts();top(b,"1080p",f);menu(m,"画質 720p",f);ck(starts()==began);cleared(b,"1080p");cleared(m,"画質 720p");
  top(b,"480p",f);ck(active(b));tick(.4f);top(b,"360p",f);cleared(b,"360p");eq(b.description.toString(),"画質 360p");
  top(b,"720p",f);ck(active(b));f.b0="sm2";tick(.35f);cleared(b,"720p");began=starts();top(b,"1080p",f);ck(starts()==began);cleared(b,"1080p");
  top(b,"720p",f);ck(active(b));b.attach(false);cleared(b,"720p");b.attach(true);began=starts();top(b,"360p",f);ck(starts()==began);cleared(b,"360p");
  // Auto, disabled, offscreen, reduced/system-off and unsupported geometry never flash stale paint.
  for(String v:new String[]{"自動","1080p","bad","720p"}){began=starts();top(b,v,f);cleared(b,v);ck(starts()==began);}
  b.enabled=false;began=starts();top(b,"480p",f);cleared(b,"480p");ck(starts()==began);b.enabled=true;b.clipped=true;top(b,"720p",f);cleared(b,"720p");ck(starts()==began);b.clipped=false;
  ExpressiveMotion264.allowed=false;top(b,"1080p",f);cleared(b,"1080p");ck(starts()==began);ExpressiveMotion264.allowed=true;
  b.ellipsis=1;top(b,"720p",f);cleared(b,"720p");ck(starts()==began);b.ellipsis=0;b.dir=-1;top(b,"480p",f);cleared(b,"480p");ck(starts()==began);b.dir=1;b.lines=2;top(b,"720p",f);cleared(b,"720p");ck(starts()==began);b.lines=1;
  b.dropSpan=true;top(b,"1080p",f);cleared(b,"1080p");ck(starts()==began);b.dropSpan=false;
  top(b,"720p",f);ck(active(b));tick(.7f);b.paint.size=20;tick(.8f);cleared(b,"720p");b.paint.size=14;
  top(b,"1080p",f);ck(active(b));c.access.set(true);cleared(b,"1080p");c.access.set(false);
  top(b,"720p",f);ck(active(b));ExpressiveMotion264.system=false;tick(.25f);cleared(b,"720p");ExpressiveMotion264.system=true;
  top(b,"1080p",f);ck(active(b));b.setText("external");tick(.3f);cleared(b,"external");
  top(b,"720p",f);cleared(b,"720p");top(b,"480p",f);ck(active(b));b.ellipsis=1;b.overlay.draw();ck(b.suffixPaint().getAlpha()==255&&b.posted.size()>0);
  b.ellipsis=0;top(b,"1080p",f);ck(active(b));b.drain();ck(active(b));eq(b.getText().toString(),"1080p");tick(1);cleared(b,"1080p");
  NicoidPopupViewService popup=new NicoidPopupViewService();Button p=new Button(c);p.description="quality existing";QualityLabel265.popup(p,"720p",popup);QualityLabel265.popup(p,"1080p",popup);ck(active(p));eq(p.description.toString(),"quality existing");popup.f="sm3";tick(.3f);cleared(p,"1080p");
  QualityLabel265.menu(m,"画質",f,"画質",false);cleared(m,"画質");began=starts();menu(m,"画質 720p",f);ck(starts()==began);cleared(m,"画質 720p");
  Button other=top(c);other.description="画質 720p";other.setText("720p");top(other,"1080p",f);eq(other.description.toString(),"画質 1080p");cleared(other,"1080p");
  // Popup single-line VERY_WIDE Layout may exceed physical slot even without scrollX.
  Button wide=top(c);top(wide,"720p",f);wide.layoutWidthOverride=100000;
  began=starts();top(wide,"1080p",f);cleared(wide,"1080p");ck(starts()==began);wide.layoutWidthOverride=0;
  top(wide,"720p",f);ck(active(wide));wide.layoutWidthOverride=100000;
  ck(wide.overlay.draw().draws==0);wide.drain();cleared(wide,"720p");
  // A shorter new suffix can fit the actual slot while the old wide suffix does not.
  Button narrow=new Button(c);narrow.width=62;narrow.padLeft=3;narrow.padRight=3;menu(narrow,"画質 1080p",f);
  menu(narrow,"画質 720p",f);ck(active(narrow));ck(narrow.overlay.draw().draws==0);narrow.drain();cleared(narrow,"画質 720p");
  // A locale/title prefix change is not a resolution change; keep current value instant.
  began=starts();QualityLabel265.menu(m,"Quality 720p",f,"Quality",true);ck(starts()==began);cleared(m,"Quality 720p");
  QualityLabel265.menu(m,"Quality 1080p",f,"Quality",true);ck(active(m)&&starts()==began+1);tick(1);cleared(m,"Quality 1080p");
  Button speed=top(c);QualityLabel265.top(speed,"1.5x",f,1);cleared(speed,"1.5x");
  System.out.println("Actual QualityLabel265 layout/paint/owner/rollback: "+checks+" assertions");
 }
}'''
}
if __name__=='__main__':
    with tempfile.TemporaryDirectory(prefix='quality-label-') as tmp:
        r=Path(tmp);out=r/'classes';out.mkdir();files=[]
        for q,s in T.items():
            p=r/'src'/(q.replace('.','/')+'.java');p.parent.mkdir(parents=True,exist_ok=True);p.write_text("package "+q.rsplit('.',1)[0]+";\n"+s);files.append(str(p))
        compiled=str(Path(sys.argv[1]).resolve())
        subprocess.run(['java','-jar',str(Path(sys.argv[2]).resolve()),'-nowarn','-source','1.8','-target','1.8','-classpath',compiled,'-d',str(out),*files],check=True)
        subprocess.run(['java','-classpath',str(out)+':'+compiled,'e.e.a.QualityLabelTest'],check=True)
