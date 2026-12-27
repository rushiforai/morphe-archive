package e.e.a;
import android.os.Build;
import android.window.*;
import android.app.Activity;
import android.widget.*;
import android.view.*;
import java.lang.reflect.*;
public class AdvancedProbe {
 static int tests;
 static void check(boolean b){tests++;if(!b)throw new AssertionError("check "+tests);}
 static void eq(float got,float want){check(Math.abs(got-want)<0.00001f);}
 static OnBackAnimationCallback register(NicoliveActivity a){
   a.registration=PredictiveBack264.register(a,a,a.registration);
   return (OnBackAnimationCallback)a.registration[1];
 }
 static void clean(NicoliveActivity a){a.registration=PredictiveBack264.unregister(a.registration);}
 static void back(){
   NicoliveActivity a=new NicoliveActivity();
   Build.VERSION.SDK_INT=32;check(PredictiveBack264.register(a,a,null)==null&&a.dispatcher.regs==0);
   Build.VERSION.SDK_INT=33;a.registration=PredictiveBack264.register(a,a,null);check(!(a.registration[1] instanceof OnBackAnimationCallback));
   ((OnBackInvokedCallback)a.registration[1]).onBackInvoked();check(a.commits==1);clean(a);
   Build.VERSION.SDK_INT=34;OnBackAnimationCallback c=register(a);check(register(a)==c&&a.dispatcher.regs==2);
   c.onBackStarted(new BackEvent(0,0));c.onBackProgressed(new BackEvent(.75f,0));eq(a.heading.x,12);eq(a.heading.alpha,.8875f);
   c.onBackCancelled();check(a.commits==1&&a.heading.hooks.isEmpty());eq(a.heading.x,0);eq(a.heading.alpha,1);
   c.onBackProgressed(new BackEvent(1,0));eq(a.heading.x,0);
   c.onBackStarted(new BackEvent(0,1));c.onBackProgressed(new BackEvent(2f,1));eq(a.heading.x,-16);
   c.onBackInvoked();check(a.commits==2);eq(a.heading.x,0);eq(a.heading.alpha,1);
   c.onBackInvoked();c.onBackInvoked();check(a.commits==4); // legacy button commits without progress
   c.onBackStarted(new BackEvent(0,0));c.onBackProgressed(new BackEvent(.5f,0));a.focus=false;
   PredictiveBack264.clear(a.registration);eq(a.heading.x,0);a.focus=true;
   c.onBackStarted(new BackEvent(0,0));c.onBackProgressed(new BackEvent(.5f,0));a.heading.detach();eq(a.heading.x,0);
   check(a.heading.hooks.isEmpty());a.heading.attached=true;
   c.onBackStarted(new BackEvent(0,0));c.onBackProgressed(new BackEvent(.5f,0));a.heading.x=99;
   c.onBackCancelled();eq(a.heading.x,99);eq(a.heading.alpha,1);a.heading.x=0;
   for(int i=0;i<4;i++){
     a.fullscreen=i==0;a.watching=i!=1;ExpressiveMotion264.allowed=i!=2;a.window.p.flags=i==3?8192:0;
     c.onBackStarted(new BackEvent(0,0));c.onBackProgressed(new BackEvent(1,0));eq(a.heading.x,0);
     c.onBackCancelled();
   }
   a.fullscreen=false;a.watching=true;ExpressiveMotion264.allowed=true;a.window.p.flags=0;
   c.onBackStarted(new BackEvent(0,0));c.onBackProgressed(new BackEvent(.5f,0));c.onBackProgressed(new BackEvent(Float.NaN,0));eq(a.heading.x,0);
   c.onBackStarted(new BackEvent(0,0));TextView old=a.heading;c.onBackProgressed(new BackEvent(.5f,0));a.heading=new TextView();
   c.onBackProgressed(new BackEvent(1,0));eq(old.x,0);eq(a.heading.x,0);
   c.onBackStarted(new BackEvent(0,0));c.onBackProgressed(new BackEvent(1,0));clean(a);eq(a.heading.x,0);
   c.onBackInvoked();check(a.commits==4&&a.dispatcher.current==null);
   a.dispatcher.failAnimation=true;a.registration=PredictiveBack264.register(a,a,null);check(!(a.registration[1] instanceof OnBackAnimationCallback)&&a.dispatcher.current==a.registration[1]);clean(a);
   a.dispatcher.failCleanup=true;a.registration=PredictiveBack264.register(a,a,null);check(a.registration[1] instanceof OnBackAnimationCallback&&a.dispatcher.current==a.registration[1]);Object[] retained=a.registration;clean(a);check(a.registration==retained);
   OnBackAnimationCallback stale=(OnBackAnimationCallback)retained[1];stale.onBackInvoked();check(a.commits==4);
   int regs=a.dispatcher.regs;a.registration=PredictiveBack264.register(a,a,a.registration);
   check(a.registration==retained&&a.dispatcher.regs==regs);stale.onBackInvoked();check(a.commits==5);
   a.dispatcher.failCleanup=false;clean(a);check(a.registration==null&&a.dispatcher.current==null);
   a.dispatcher.failAnimation=false;
   c=register(a);c.onBackStarted(new BackEvent(0,0));c.onBackProgressed(new BackEvent(.5f,0));ExpressiveMotion264.allowed=false;c.onBackProgressed(new BackEvent(.75f,0));eq(a.heading.x,0);eq(a.heading.alpha,1);clean(a);
   System.out.println("Predictive Back "+tests+" checks passed");
 }
 static void set(Class<?> c,Object o,String n,Object v)throws Exception{c.getField(n).set(o,v);}
 static void mini() throws Exception{
   Class<?> c=Class.forName("e.e.a.MiniSession225$Session");
   Object o=c.getConstructor().newInstance();
   FrameLayout p=new FrameLayout(),container=new FrameLayout();p.params=new FrameLayout.LayoutParams();
   FrameLayout.LayoutParams params=(FrameLayout.LayoutParams)p.params;
   params.height=48;params.topMargin=452;params.gravity=80;p.h=48;
   Activity a=new Activity();MiniState225 ms=new MiniState225();LinearLayout row=new LinearLayout();View shade=new View();
   ViewGroup.LayoutParams original=new ViewGroup.LayoutParams();original.height=350;
   set(c,o,"panel",p);set(c,o,"content",container);set(c,o,"state",ms);set(c,o,"host",a);set(c,o,"miniHeight",48);set(c,o,"normalHeight",350);set(c,o,"originalParams",original);set(c,o,"row",row);set(c,o,"shade",shade);
   Method m=c.getDeclaredMethod("apply",float.class);m.setAccessible(true);
   java.util.Random r=new java.util.Random(2649);long digest=0;float f=0;
   for(int i=0;i<1600;i++){
     // Three repeated callbacks can arrive before the next layout.
     if(i%3==0)f=r.nextInt(201)/200f;
     container.h=i/400%2==0?500:800;
     if(i%11==0)p.h=params.height;
     a.settings=i>=1450&&i<1490;VideoMiniPlayer.floating=i>=1500&&i<1550;
     m.invoke(o,f);
     digest=digest*31+params.height;digest=digest*31+params.topMargin;digest=digest*31+params.gravity;digest=digest*31+Float.floatToIntBits(ms.fraction);digest=digest*31+Float.floatToIntBits(row.alpha);digest=digest*31+Float.floatToIntBits(shade.alpha);
   }
   System.out.println(digest+" "+p.requests);
 }
 public static void main(String[] args)throws Exception{if(args[0].equals("back"))back();else mini();}
}
