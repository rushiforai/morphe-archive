"""Production icon/ticket classes across deterministic synthetic Android lifecycle and drawing.
Usage: motion_menu.py <actual compiled classes dir> <ecj.jar>. No real account/data writes or Android FPS claim.
"""
import sys,subprocess,tempfile
from pathlib import Path
T={
'android.R':'public class R {public static class attr{public static final int state_enabled=16842910,state_pressed=16842919,state_selected=16842913,state_focused=16842908;}}',
'android.content.Context':'public class Context {}',
'android.app.Activity':'public class Activity extends android.content.Context {}',
'android.app.AlertDialog':'public class AlertDialog{public boolean showing=true;public android.view.Window window;public boolean isShowing(){return showing;}public android.view.Window getWindow(){return window;}}',
'android.os.Build':'public class Build{public static class VERSION{public static int SDK_INT=28;}}',
'android.os.Looper':'public class Looper{static final Looper MAIN=new Looper();public static Looper current=MAIN;public static Looper getMainLooper(){return MAIN;}public static Looper myLooper(){return current;}}',
'android.os.Handler':'public class Handler{public static java.util.ArrayList<Runnable> posted=new java.util.ArrayList<>();public Handler(Looper l){}public boolean post(Runnable r){posted.add(r);return true;}public static void drain(){while(!posted.isEmpty())posted.remove(0).run();}}',
'android.text.TextUtils':'public class TextUtils{public static boolean equals(CharSequence a,CharSequence b){return java.util.Objects.equals(a==null?null:a.toString(),b==null?null:b.toString());}}',
'android.content.res.ColorStateList':'public class ColorStateList{public int color;public static ColorStateList valueOf(int v){ColorStateList c=new ColorStateList();c.color=v;return c;}}',
'android.util.SparseArray':'public class SparseArray<E>{java.util.LinkedHashMap<Integer,E> map=new java.util.LinkedHashMap<>(); public SparseArray(int n){} public E get(int n){return map.get(n);}public void put(int n,E e){map.put(n,e);}public void remove(int n){map.remove(n);}public int size(){return map.size();}public E valueAt(int i){return new java.util.ArrayList<E>(map.values()).get(i);}}',
'android.graphics.Rect':'public class Rect{public int left,top,right,bottom;public boolean isEmpty(){return width()<=0||height()<=0;}public int width(){return right-left;}public int height(){return bottom-top;}public float exactCenterX(){return (left+right)*.5f;}public float exactCenterY(){return (top+bottom)*.5f;}}',
'android.graphics.ColorFilter':'public class ColorFilter{}',
'android.graphics.Color':'public class Color{public static final int TRANSPARENT=0,WHITE=-1;}',
'android.graphics.PorterDuff':'public class PorterDuff{public enum Mode{SRC_IN}}',
'android.graphics.Paint':'public class Paint{public static final int ANTI_ALIAS_FLAG=1;public enum Cap{ROUND}public enum Join{ROUND}public enum Style{STROKE} public int alpha=255,color;public ColorFilter filter;public Paint(int n){} public void setStrokeCap(Cap c){}public void setStrokeJoin(Join j){}public void setColor(int c){color=c;}public void setAlpha(int a){alpha=a;}public ColorFilter setColorFilter(ColorFilter f){filter=f;return f;}public void setStrokeWidth(float w){}public void setStyle(Style s){}}',
'android.graphics.Path':'public class Path{public void moveTo(float x,float y){}public void cubicTo(float a,float b,float c,float d,float e,float f){}}',
'android.graphics.Canvas':'''public class Canvas{public int saves,lines,rects,arcs,circles,paths,transforms;public float rotation,scale=1;public int alpha;
 public int save(){return ++saves;}public void restoreToCount(int n){saves=n-1;}public boolean clipRect(int a,int b,int c,int d){return true;}
 public void translate(float x,float y){if(x!=0||y!=0)transforms++;}public void rotate(float r,float x,float y){if(r!=0)transforms++;rotation=r;}public void scale(float x,float y,float a,float b){if(x!=1||y!=1)transforms++;scale=x;}public void scale(float x,float y){scale(x,y,0,0);}
 public void drawLine(float a,float b,float c,float d,Paint p){lines++;alpha=p.alpha;}public void drawCircle(float a,float b,float c,Paint p){circles++;}public void drawPath(Path p,Paint a){paths++;}
 public void drawArc(float a,float b,float c,float d,float e,float f,boolean g,Paint p){arcs++;}public void drawRoundRect(float a,float b,float c,float d,float e,float f,Paint p){rects++;}
}''',
'android.graphics.drawable.Drawable':'''public class Drawable {
 public interface Callback{void invalidateDrawable(Drawable who);void scheduleDrawable(Drawable who,Runnable what,long when);void unscheduleDrawable(Drawable who,Runnable what);}
 public abstract static class ConstantState{public abstract Drawable newDrawable();}
 public android.graphics.Rect bounds=new android.graphics.Rect();public Callback callback;int[] state=new int[0];int level,direction,alpha=255;boolean visible=true;
 android.graphics.ColorFilter filter;public android.content.res.ColorStateList tint;public android.graphics.PorterDuff.Mode mode;
 public void draw(android.graphics.Canvas c){}public void setBounds(int l,int t,int r,int b){bounds.left=l;bounds.top=t;bounds.right=r;bounds.bottom=b;onBoundsChange(bounds);}public void setBounds(android.graphics.Rect r){setBounds(r.left,r.top,r.right,r.bottom);}
 public android.graphics.Rect getBounds(){return bounds;}protected void onBoundsChange(android.graphics.Rect b){}
 public void setCallback(Callback c){callback=c;}public ConstantState getConstantState(){return null;}
 public void invalidateSelf(){if(callback!=null)callback.invalidateDrawable(this);}public void scheduleSelf(Runnable r,long when){if(callback!=null)callback.scheduleDrawable(this,r,when);}public void unscheduleSelf(Runnable r){if(callback!=null)callback.unscheduleDrawable(this,r);}
 public boolean setVisible(boolean v,boolean restart){boolean old=visible;visible=v;return old!=v;}public boolean isVisible(){return visible;}
 public boolean setState(int[] s){state=s;return onStateChange(s);}public int[] getState(){return state;}protected boolean onStateChange(int[] s){return false;}public boolean isStateful(){return false;}
 public boolean setLevel(int v){level=v;return onLevelChange(v);}public int getLevel(){return level;}protected boolean onLevelChange(int v){return false;}
 public boolean setLayoutDirection(int dir){direction=dir;return onLayoutDirectionChanged(dir);}public int getLayoutDirection(){return direction;}public boolean onLayoutDirectionChanged(int dir){return false;}
 public int getIntrinsicWidth(){return 24;}public int getIntrinsicHeight(){return 24;}public int getOpacity(){return -3;}
 public void setAlpha(int a){alpha=a;}public int getAlpha(){return alpha;}public void setColorFilter(android.graphics.ColorFilter f){filter=f;}public android.graphics.ColorFilter getColorFilter(){return filter;}public void setTint(int c){}public void setTintList(android.content.res.ColorStateList c){tint=c;}public void setTintMode(android.graphics.PorterDuff.Mode m){mode=m;}public void jumpToCurrentState(){}
}''',
'android.graphics.drawable.Animatable':'public interface Animatable{void start();void stop();boolean isRunning();}',
'android.graphics.drawable.ColorDrawable':'public class ColorDrawable extends Drawable{public final int color;public ColorDrawable(int c){color=c;}}',
'android.graphics.drawable.GradientDrawable':'public class GradientDrawable extends ColorDrawable{public GradientDrawable(int color){super(color);}}',
'android.graphics.drawable.StateListDrawable':'''public class StateListDrawable extends Drawable{public final java.util.ArrayList<int[]> specs=new java.util.ArrayList<>();public final java.util.ArrayList<Drawable> values=new java.util.ArrayList<>();public void addState(int[] s,Drawable d){specs.add(s);values.add(d);}
 public Drawable pick(int... keys){for(int i=0;i<specs.size();i++){boolean ok=true;for(int v:specs.get(i)){boolean found=false;for(int k:keys)if(k==Math.abs(v))found=true;if(found!=(v>0))ok=false;}if(ok)return values.get(i);}throw new AssertionError();}}''',
'android.graphics.drawable.RippleDrawable':'public class RippleDrawable extends Drawable{public android.content.res.ColorStateList color;public Drawable content,mask;public RippleDrawable(android.content.res.ColorStateList c,Drawable d,Drawable m){color=c;content=d;mask=m;}public void setColor(android.content.res.ColorStateList c){color=c;}}',
'android.animation.Animator':'public class Animator{public interface AnimatorListener{void onAnimationEnd(Animator a);}}',
'android.animation.AnimatorListenerAdapter':'public class AnimatorListenerAdapter implements Animator.AnimatorListener{public void onAnimationEnd(Animator a){}}',
'android.view.animation.Interpolator':'public interface Interpolator extends android.animation.TimeInterpolator{}',
'android.animation.TimeInterpolator':'public interface TimeInterpolator{float getInterpolation(float f);}',
'android.animation.ValueAnimator':'''public class ValueAnimator extends Animator{
 public interface AnimatorUpdateListener{void onAnimationUpdate(ValueAnimator a);}
 public static ValueAnimator last;public static int starts;public boolean started;public float f;public long duration;
 AnimatorUpdateListener listener;Animator.AnimatorListener end;
 public static ValueAnimator ofFloat(float... x){return new ValueAnimator();}
 public void addUpdateListener(AnimatorUpdateListener l){listener=l;}public void addListener(Animator.AnimatorListener l){end=l;}public void setInterpolator(TimeInterpolator t){}
 public ValueAnimator setDuration(long l){duration=l;return this;}public boolean isStarted(){return started;}public float getAnimatedFraction(){return f;}
 public void start(){started=true;starts++;last=this;tick(0);}public void cancel(){if(started){started=false;if(end!=null)end.onAnimationEnd(this);}}
 public void tick(float frame){if(started){f=frame;listener.onAnimationUpdate(this);if(frame==1&&started)cancel();}}
}''',
'android.view.ViewParent':'public interface ViewParent{ViewParent getParent();}',
'android.view.Window':'public class Window{public View decor;public View getDecorView(){return decor;}}',
'android.view.View':'''public class View implements ViewParent{
 public interface OnAttachStateChangeListener{void onViewAttachedToWindow(View v);void onViewDetachedFromWindow(View v);}
 public java.util.ArrayList<OnAttachStateChangeListener> listeners=new java.util.ArrayList<>();public boolean attached=true,enabled=true,shown=true,clipped=false,selected=false,relative;
 public int invalidations,left,top,right,bottom;public ViewParent parent;public android.content.Context c;public android.graphics.drawable.Drawable background,foreground;
 public View(android.content.Context c){this.c=c;}public android.content.Context getContext(){return c;}public boolean isEnabled(){return enabled;}public boolean isAttachedToWindow(){return attached;}public boolean isSelected(){return selected;}
 public boolean getGlobalVisibleRect(android.graphics.Rect r){return !clipped&&shown&&attached;}public void invalidate(){invalidations++;}public boolean post(Runnable r){android.os.Handler.posted.add(r);return true;}
 public void addOnAttachStateChangeListener(OnAttachStateChangeListener l){listeners.add(l);}public void removeOnAttachStateChangeListener(OnAttachStateChangeListener l){listeners.remove(l);}
 public void attach(boolean at){attached=at;for(OnAttachStateChangeListener l:new java.util.ArrayList<>(listeners)){if(at)l.onViewAttachedToWindow(this);else l.onViewDetachedFromWindow(this);}}public ViewParent getParent(){return parent;}
 public boolean isPaddingRelative(){return relative;}public int getPaddingLeft(){return left;}public int getPaddingStart(){return left;}public int getPaddingTop(){return top;}public int getPaddingRight(){return right;}public int getPaddingEnd(){return right;}public int getPaddingBottom(){return bottom;}
 public void setPadding(int l,int t,int r,int b){relative=false;left=l;top=t;right=r;bottom=b;}public void setPaddingRelative(int l,int t,int r,int b){setPadding(l,t,r,b);relative=true;}
 public android.graphics.drawable.Drawable getBackground(){return background;}public void setBackground(android.graphics.drawable.Drawable d){background=d;setPadding(0,0,0,0);}public void setForeground(android.graphics.drawable.Drawable d){foreground=d;}
}''',
'android.view.ViewGroup':'public class ViewGroup extends View{public java.util.ArrayList<View> child=new java.util.ArrayList<>();public ViewGroup(android.content.Context c){super(c);}public void add(View v){child.add(v);v.parent=this;}public int getChildCount(){return child.size();}public View getChildAt(int i){return child.get(i);}}',
'android.widget.TextView':'public class TextView extends android.view.View{public TextView(android.content.Context c){super(c);}public CharSequence text="";public CharSequence getText(){return text;}}',
'android.widget.ImageView':'public class ImageView extends android.view.View{public ImageView(android.content.Context c){super(c);}}',
'com.sauzask.nicoid.NicoidVideoFragment':'public class NicoidVideoFragment{public String b0="sm1";}',
'e.e.a.ExpressiveMotion264':'class ExpressiveMotion264{static boolean allowed=true;static boolean visible(android.view.View v){return v.attached&&v.shown;}static boolean startEnabled(android.view.View v){return allowed&&visible(v);} static android.view.animation.Interpolator fastEffects(){return f->f;}}',
'e.e.a.UiDialogs':'class UiDialogs{static int actionTextAccent(android.content.Context c){return 0xff00ff00;}static int glassTabSelection36(android.content.Context c,int n){return 0x48000000|n;}}',
'e.e.a.PlayerPanel310':'class PlayerPanel310{static class Glyph extends android.graphics.drawable.Drawable{int id;android.graphics.Paint p=new android.graphics.Paint(1);int draws;Glyph(int id){this.id=id;}public void draw(android.graphics.Canvas c){draws++;}}}',
'e.e.a.SessionCookies194':'class SessionCookies194{static long epoch;static long generation314(android.content.Context c){return epoch;}}',
'e.e.a.Review181':'class Review181{static Object field(Object o,String s){try{return o.getClass().getField(s).get(o);}catch(Exception e){throw new RuntimeException(e);}}}',
'e.e.a.HistoryRules':'class HistoryRules{static String id(String s){return s==null?"":s;}}',
'e.e.a.VideoTabHistory248':'class VideoTabHistory248{static boolean isVideoId(String s){return s.matches("sm[0-9]+");}}',
'e.e.a.FeedbackHud219':'class FeedbackHud219{static android.app.Activity activity(android.content.Context c){return c instanceof android.app.Activity?(android.app.Activity)c:null;}}',
'e.e.a.MorphCommand264':'class MorphCommand264 extends android.graphics.drawable.Drawable{MorphCommand264(android.content.Context c,int f,int r,boolean n){}}',
'e.e.a.PressFeedback':'class PressFeedback{static boolean night;static int neutral(android.content.Context c){return night?0xffffff:0x2a2a2a;}}',
'e.e.a.PlaylistVisualD2':'class PlaylistVisualD2{static int mix(int a,int b,int n){return a;}static int surface(android.content.Context c){return 0xff000000;}static android.graphics.drawable.GradientDrawable shape(android.content.Context c,int color,int radius){return new android.graphics.drawable.GradientDrawable(color);}}',
'e.e.a.MotionMenuTest':'''import android.view.*;import android.widget.*;import android.app.*;import android.animation.*;import android.graphics.*;import android.graphics.drawable.*;import android.os.*;import com.sauzask.nicoid.NicoidVideoFragment;
public class MotionMenuTest{
 static int n;
 static void ck(boolean b){if(!b)throw new AssertionError("check "+(n+1));n++;}
 static long starts(){return ValueAnimator.starts;}static void tick(float f){ValueAnimator.last.tick(f);}
 static int clr(Drawable d){return ((ColorDrawable)d).color;}
 static void near(float x,float y){ck(Math.abs(x-y)<.0001f);}
 public static void main(String[] args){
  Activity host=new Activity();int[] roles={1,2,3,4,5,6,7,8,9,10,11,12,14,15,16,17,18,19,20,22,23,24,25,26,27,28,29,30,31,32,33};
  for(int role:roles){
   View v=new View(host);Drawable g=IconMotion265.wrap(v,new PlayerPanel310.Glyph(role),role);g.setBounds(0,0,24,24);
   long before=starts();IconMotion265.baseline(v,role,0);IconMotion265.state(v,role,1);ck(starts()==before+1);tick(.5f);near(IconMotion265.fraction(v,role,1),.5f);
   IconMotion265.state(v,role,1);ck(starts()==before+1);
   Canvas c=new Canvas();g.draw(c);ck(c.saves==0);
   IconMotion265.state(v,role,0);near(IconMotion265.fraction(v,role,0),.5f);tick(.5f);near(IconMotion265.fraction(v,role,0),.25f);tick(1);near(IconMotion265.fraction(v,role,0),0);ck(!ValueAnimator.last.started);near(IconMotion265.motionFrame(v,role),1);
   before=starts();v.enabled=false;IconMotion265.pressed(v,role,true);ck(starts()==before);v.enabled=true;v.clipped=true;IconMotion265.pulse(v,role,0);ck(starts()==before);
   v.clipped=false;ExpressiveMotion264.allowed=false;IconMotion265.pulse(v,role,0);ck(starts()==before);ExpressiveMotion264.allowed=true;
   IconMotion265.pulse(v,role,0);ck(starts()==before+1);v.clipped=true;tick(.5f);ck(!ValueAnimator.last.started);v.clipped=false;
   IconMotion265.pulse(v,role,0);v.attach(false);ck(!ValueAnimator.last.started);v.attach(true);
  }
  View v=new View(host);Drawable base=new PlayerPanel310.Glyph(11);base.setBounds(1,2,23,24);
  Drawable w=IconMotion265.wrap(v,base,11);ck(w.getBounds().left==1&&w.getBounds().bottom==24);ck(w==IconMotion265.wrap(v,w,11));
  w.setBounds(2,3,24,25);w.setAlpha(64);w.setLevel(7);w.setTintList(android.content.res.ColorStateList.valueOf(7));w.setLayoutDirection(1);ColorFilter filter=new ColorFilter();w.setColorFilter(filter);
  Drawable second=new PlayerPanel310.Glyph(11);ck(w==IconMotion265.wrap(v,second,11));ck(second.getAlpha()==64&&second.getBounds().top==3&&second.getLevel()==7&&second.tint.color==7&&second.getLayoutDirection()==1&&second.getColorFilter()==filter);ck(base.callback==null);
  Drawable aux=IconMotion265.wrap(v,new PlayerPanel310.Glyph(14),14);ck(IconMotion265.boundRole(v)==11);aux.setBounds(0,0,24,24);IconMotion265.pulse(v,14,0);ck(ValueAnimator.last.started);IconMotion265.wrap(v,new PlayerPanel310.Glyph(9),9);ck(!ValueAnimator.last.started&&IconMotion265.boundRole(v)==9);
  v=new View(host);IconMotion265.baseline(v,4,1);IconMotion265.pressed(v,4,true);ck(IconMotion265.direction(v,4)==-1);IconMotion265.pressed(v,4,false);IconMotion265.baseline(v,4,0);IconMotion265.pressed(v,4,true);ck(IconMotion265.direction(v,4)==1);IconMotion265.stop(v);
  v=new View(host);IconMotion265.baseline(v,33,0);IconMotion265.state(v,33,1);ck(ValueAnimator.last.duration==180);long before=starts();IconMotion265.pulse(v,33,2);ck(starts()==before);
  for(int role:new int[]{17,18,19,9,16})for(boolean night:new boolean[]{true,false}){
   PressFeedback.night=night;v=new View(host);v.setPaddingRelative(1,2,3,4);IconMotion265.wrap(v,new PlayerPanel310.Glyph(role),role);NeutralHighlight265.player(v,8,role);NeutralHighlight265.player(v,8);
   RippleDrawable r=(RippleDrawable)v.background;StateListDrawable s=(StateListDrawable)r.content;boolean toggle=role==17||role==18||role==19;
   ck(clr(s.pick(android.R.attr.state_enabled,android.R.attr.state_selected))==(toggle?0:0x30000000|PressFeedback.neutral(host)));ck(clr(s.pick(android.R.attr.state_selected))==0);ck(r.color.color==(0x30000000|PressFeedback.neutral(host)));ck(v.relative&&v.left==1&&v.top==2&&v.right==3&&v.bottom==4);ck(v.foreground==null);
  }
  // Reference-video timing shape: independent normalized raw clock and visible two-sided spring.
  for(int role:roles){
   near(IconMotion265.profile(role,0),0);near(IconMotion265.profile(role,1),0);
   ck(IconMotion265.profile(role,.18f)<-.55f);near(IconMotion265.profile(role,.44f),1);
   ck(IconMotion265.profile(role,.73f)<-.15f);
   ck(IconMotion265.length(role,0)>=(role==33?180:250));ck(IconMotion265.length(role,1)>=(role==33?180:320));
  }
  near(IconMotion265.wave(.1f,.2f,.5f),0);near(IconMotion265.wave(.6f,.2f,.5f),1);near(IconMotion265.wave(1,.2f,.5f),0);
  v=new View(host);IconMotion265.baseline(v,19,0);IconMotion265.state(v,19,1);tick(.45f);ck(IconMotion265.rotation(v,19)>90f);
  float oldAngle=IconMotion265.rotation(v,19),oldStroke=IconMotion265.displacement(v,19),oldFraction=IconMotion265.fraction(v,19,1);
  before=starts();IconMotion265.pulse(v,19,0);ck(starts()==before);near(IconMotion265.rotation(v,19),oldAngle);
  IconMotion265.state(v,19,0);near(IconMotion265.rotation(v,19),oldAngle);near(IconMotion265.displacement(v,19),oldStroke);near(IconMotion265.fraction(v,19,0),oldFraction);
  tick(.45f);ck(IconMotion265.rotation(v,19)<-90f);tick(1);near(IconMotion265.rotation(v,19),0);near(IconMotion265.displacement(v,19),0);
  v=new View(host);IconMotion265.baseline(v,18,0);IconMotion265.state(v,18,1);tick(.44f);
  Canvas bounded=new Canvas();int restore=IconMotion265.beginInset(bounded,v,18,12,12,24,.80f,.80f);ck(bounded.scale>1.20f&&bounded.scale<=1.25f);IconMotion265.end(bounded,restore);ck(bounded.saves==0);
  Canvas conservative=new Canvas();restore=IconMotion265.begin(conservative,v,18,12,12,24);ck(conservative.scale<=1);IconMotion265.end(conservative,restore);
  // Track no-op repeated press retains the active phase and does not restart the animator.
  v=new View(host);IconMotion265.pressed(v,17,true);tick(.44f);float on=IconMotion265.strength(v,17);before=starts();IconMotion265.pulse(v,17,0);ck(starts()==before);near(IconMotion265.strength(v,17),on);tick(1);near(IconMotion265.strength(v,17),0);
  // Both Cast arcs and the compressed phase remain continuous at immediate state reversal.
  v=new View(host);IconMotion265.baseline(v,16,0);IconMotion265.state(v,16,1);tick(.44f);
  float ci=IconMotion265.castWave(v,16,0),co=IconMotion265.castWave(v,16,1),cp=IconMotion265.castWave(v,16,2);
  ck(ci>.8f&&co>.5f&&cp>0);IconMotion265.state(v,16,0);
  near(IconMotion265.castWave(v,16,0),ci);near(IconMotion265.castWave(v,16,1),co);near(IconMotion265.castWave(v,16,2),cp);
  tick(.14f);ci=IconMotion265.castWave(v,16,0);co=IconMotion265.castWave(v,16,1);cp=IconMotion265.castWave(v,16,2);IconMotion265.state(v,16,1);
  near(IconMotion265.castWave(v,16,0),ci);near(IconMotion265.castWave(v,16,1),co);near(IconMotion265.castWave(v,16,2),cp);
  tick(1);for(int channel=0;channel<3;channel++)near(IconMotion265.castWave(v,16,channel),0);
  IconMotion265.state(v,16,0);tick(.44f);v.attach(false);for(int channel=0;channel<3;channel++)near(IconMotion265.castWave(v,16,channel),0);
  v.attach(true);ExpressiveMotion264.allowed=false;IconMotion265.state(v,16,1);for(int channel=0;channel<3;channel++)near(IconMotion265.castWave(v,16,channel),0);ExpressiveMotion264.allowed=true;
  // Native keyboard click dispatch starts both existing SAVE glyphs, no new auxiliary or duplicate.
  v=new View(host);IconMotion265.wrap(v,new PlayerPanel310.Glyph(11),11);before=starts();IconMotion265.pulse(v,11,0);ck(starts()==before+1);near(IconMotion265.motionFrame(v,14),1);
  IconMotion265.stop(v);IconMotion265.wrap(v,new PlayerPanel310.Glyph(14),14);before=starts();IconMotion265.pulse(v,11,0);ck(starts()==before+2);ck(IconMotion265.motionFrame(v,11)<1&&IconMotion265.motionFrame(v,14)<1);
  IconMotion265.pulse(v,11,0);ck(starts()==before+2);IconMotion265.stop(v);before=starts();IconMotion265.pulse(v,11,2);ck(starts()==before+1);near(IconMotion265.motionFrame(v,14),1);
  // Accepted submit starts before busy disable; invalid disabled submissions start nothing.
  v=new View(host);IconMotion265.wrap(v,new PlayerPanel310.Glyph(12),12);before=starts();v.enabled=false;IconMotion265.acceptedSend(v);ck(starts()==before);
  v.enabled=true;IconMotion265.acceptedSend(v);ck(starts()==before+1);v.enabled=false;tick(.5f);ck(ValueAnimator.last.started);near(IconMotion265.motionFrame(v,12),.5f);tick(1);ck(!ValueAnimator.last.started);
  // All exact constituent geometry is exercised at 0, midpoint, 1 with no unbalanced canvas restores.
  for(int role:new int[]{1,2,3,4,5,6,7,8,9,10,11,12,14,15,16,17,18,19,20}){Drawable glyph=new PlayerPanel310.Glyph(role);glyph.setBounds(0,0,24,24);for(float f:new float[]{0,.5f,1}){Canvas c=new Canvas();ck(MenuGlyphSegments265.draw(c,glyph,role,f,1,1));ck(c.saves==0);ck(c.lines+c.circles+c.arcs+c.rects+c.paths>0);}}
  // Confirmed check is drawn only at success, incl accepted send after input automatically disabled.
  for(int role:new int[]{1,5,6,7,9,11,12}){v=new View(host);PlayerPanel310.Glyph glyph=new PlayerPanel310.Glyph(role);w=IconMotion265.wrap(v,glyph,role);w.setBounds(0,0,24,24);w.setAlpha(77);if(role==12)v.enabled=false;IconMotion265.pulse(v,role,2);tick(.5f);Canvas c=new Canvas();w.draw(c);ck(c.lines==2&&c.alpha==77&&glyph.draws==0);tick(1);w.draw(c);ck(glyph.draws==1);}
  ViewGroup root=new ViewGroup(host);v=new View(host);root.add(v);IconMotion265.wrap(v,new PlayerPanel310.Glyph(9),9);NicoidVideoFragment fragment=new NicoidVideoFragment();MenuOutcome265.bind(root,fragment);
  ck(MenuOutcome265.capture(host,9,"sm1")==null);
  MenuOutcome265.begin(v,9,fragment);ck(MenuOutcome265.capture(host,8,"sm1")==null);ck(MenuOutcome265.capture(new Activity(),9,"sm1")==null);ck(MenuOutcome265.capture(host,9,"sm2")==null);
  MenuOutcome265.Ticket t=MenuOutcome265.capture(host,9,"sm1");ck(t!=null);ck(MenuOutcome265.capture(host,9,"sm1")==null);
  before=starts();MenuOutcome265.success(t);ck(starts()==before+1);MenuOutcome265.success(t);ck(starts()==before+1);
  t=MenuOutcome265.capture(v,9,"sm1");SessionCookies194.epoch++;before=starts();MenuOutcome265.success(t);ck(starts()==before);
  t=MenuOutcome265.capture(v,9,"sm1");fragment.b0="sm2";MenuOutcome265.success(t);ck(starts()==before);fragment.b0="sm1";
  t=MenuOutcome265.capture(v,9,"sm1");v.attach(false);v.attach(true);MenuOutcome265.success(t);ck(starts()==before);
  t=MenuOutcome265.capture(v,9,"sm1");ViewGroup other=new ViewGroup(host);other.add(v);MenuOutcome265.success(t);ck(starts()==before);root.add(v);
  MenuOutcome265.begin(v,9,fragment);Handler.drain();ck(MenuOutcome265.capture(host,9,"sm1")==null);
  MenuOutcome265.begin(v,9,fragment);MenuOutcome265.end();ck(MenuOutcome265.capture(host,9,"sm1")==null);Handler.drain();
  AlertDialog dialog=new AlertDialog();dialog.window=new Window();dialog.window.decor=new View(host);View command=new View(host);IconMotion265.wrap(command,new PlayerPanel310.Glyph(22),22);
  before=starts();MenuOutcome265.commandOpen(command,dialog);ck(starts()==before+1);tick(1);near(IconMotion265.fraction(command,22,1),1);MenuOutcome265.commandOpen(command,dialog);ck(starts()==before+1);
  dialog.window.decor.attach(false);ck(starts()==before+2);tick(.5f);near(IconMotion265.fraction(command,22,0),.5f);tick(1);near(IconMotion265.fraction(command,22,0),0);
  System.out.println("Actual IconMotion265/MenuOutcome265/NeutralHighlight265: "+n+" checks");
 }
}'''
}
if __name__=='__main__':
    compiled=str(Path(sys.argv[1]).resolve())
    if len(sys.argv)>3:compiled+=':'+str(Path(sys.argv[3]).resolve())
    with tempfile.TemporaryDirectory(prefix='motion-menu-') as t:
        p=Path(t); paths=[]
        for q,s in T.items():
            f=p/'src'/(q.replace('.','/')+'.java');f.parent.mkdir(parents=True,exist_ok=True);f.write_text('package '+q.rsplit('.',1)[0]+';\n'+s);paths.append(f)
        out=p/'classes';out.mkdir()
        subprocess.run(['java','-jar',str(Path(sys.argv[2]).resolve()),'-nowarn','-source','1.8','-target','1.8','-classpath',str(compiled),'-d',str(out),*map(str,paths)],check=True)
        subprocess.run(['java','-classpath',str(out)+':'+str(compiled),'e.e.a.MotionMenuTest'],check=True)
