package e.e.a;
import android.app.Activity;
import android.app.AlertDialog;
import android.view.*;
import android.widget.*;
import android.window.*;
import android.os.Build;
import java.lang.ref.WeakReference;

public class Probe {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("check "+n);}
 static void eq(float a,float b){check(Math.abs(a-b)<.00001f);}
 static void start(OnBackAnimationCallback c,int edge){c.onBackStarted(new BackEvent(0,edge));}
 static void step(OnBackAnimationCallback c,float p,int e){c.onBackProgressed(new BackEvent(p,e));}
 public static void main(String[] ignored){
  Activity a=new Activity();VideoTabInlineController248 c=new VideoTabInlineController248();
  c.owner=a;c.host=new MultiTabs227.Host();c.active=new SavedTabs227.Tab();c.mounted=c.living=c.ready=true;
  TabRoutes228.foreground=new WeakReference<>(a);
  c.host.strip.context=a;LinearLayout chip=new LinearLayout(),row=new LinearLayout();TextView title=new TextView(),other=new TextView();
  chip.tag=c.active.id;c.host.strip.add(chip);chip.add(row);row.add(title);row.add(other);
  Build.VERSION.SDK_INT=32;c.registerBack248();check(c.platformBack248==null);
  Build.VERSION.SDK_INT=33;c.registerBack248();check(!(c.platformBack248[1] instanceof OnBackAnimationCallback));
  ((OnBackInvokedCallback)c.platformBack248[1]).onBackInvoked();check(a.commits==1);c.unregisterBack248();
  Build.VERSION.SDK_INT=34;c.registerBack248();OnBackAnimationCallback back=(OnBackAnimationCallback)c.platformBack248[1];
  c.registerBack248();check(c.platformBack248[1]==back&&a.dispatcher.regs==2);
  start(back,0);step(back,.75f,0);eq(title.x,12);eq(title.alpha,.8875f);eq(other.x,0);back.onBackCancelled();eq(title.x,0);eq(title.alpha,1);check(a.commits==1&&title.hooks.isEmpty());
  start(back,1);step(back,.5f,1);eq(title.x,-8);step(back,.2f,1);eq(title.x,-3.2f);back.onBackInvoked();eq(title.x,0);check(a.commits==2);
  back.onBackInvoked();back.onBackInvoked();check(a.commits==4);
  // Route/generation change after started+clear: no late back to a different tab.
  start(back,0);step(back,.5f,0);PredictiveBack264.clear(c.platformBack248);c.host.generation++;back.onBackInvoked();check(a.commits==4);eq(title.x,0);back.onBackInvoked();check(a.commits==5);
  start(back,0);step(back,1,0);c.active.videoHistory248.entry=new VideoTabHistory248.Entry();step(back,1,0);eq(title.x,0);back.onBackInvoked();check(a.commits==5);
  // Visual policy does not intercept an ordinary committed back.
  for(int i=0;i<11;i++){
   a.motion=i!=0;ExpressiveMotion264.allowed=i!=1;a.window.p.flags=i==2?8192:0;c.fullscreen=i==3;c.fullscreenInfo=i==4;c.ready=i!=5;chip.selected=i!=6;title.attached=i!=7;a.focus=i!=8;c.active.videoHistory248.entry.page=i==9?2:1;c.switching=i==10;
   start(back,0);step(back,.7f,0);eq(title.x,0);back.onBackCancelled();check(title.hooks.isEmpty());
  }
  a.motion=true;ExpressiveMotion264.allowed=true;a.window.p.flags=0;c.fullscreen=c.fullscreenInfo=c.switching=false;c.ready=true;chip.selected=true;title.attached=true;a.focus=true;c.active.videoHistory248.entry.page=1;
  TabPager233.Drag drag=new TabPager233.Drag();drag.claimed=true;TabPager233.states.put(a,drag);start(back,0);step(back,.5f,0);eq(title.x,0);back.onBackCancelled();TabPager233.states.clear();
  start(back,0);step(back,.5f,0);title.detach();eq(title.x,0);check(title.hooks.isEmpty());title.attached=true;back.onBackCancelled();
  start(back,0);step(back,.5f,0);a.window.p.flags=8192;step(back,1,0);eq(title.x,0);back.onBackCancelled();a.window.p.flags=0;
  start(back,0);step(back,.5f,0);c.unregisterBack248();eq(title.x,0);check(c.platformBack248==null&&a.dispatcher.current==null);back.onBackInvoked();check(a.commits==5);
  c.registerBack248();back=(OnBackAnimationCallback)c.platformBack248[1];start(back,0);step(back,.5f,0);
  a.dispatcher.failCleanup=true;c.unregisterBack248();check(c.platformBack248!=null&&c.platformBack248[1]==back);eq(title.x,0);back.onBackInvoked();check(a.commits==5);int regs=a.dispatcher.regs;c.registerBack248();check(a.dispatcher.regs==regs);a.dispatcher.failCleanup=false;c.unregisterBack248();
  // Glass: pending panel outranks old visible list, but never another root or active swipe.
  SelectionSurface263 s=new SelectionSurface263();LinearLayout root=new LinearLayout(),old=new LinearLayout(),panel=new LinearLayout(),otherRoot=new LinearLayout();root.context=a;otherRoot.context=a;s.row=new View();root.add(s.row);root.add(old);root.add(panel);s.row.tag=old;VideoTabInlineController248.panel=panel;
  check(s.source()==panel);panel.shown=false;check(s.source()==old);panel.shown=true;panel.attached=false;check(s.source()==old);panel.attached=true;otherRoot.add(panel);check(s.source()==old);root.add(panel);s.swipeSource=old;check(s.source()==old);s.swipeSource=null;VideoTabInlineController248.panel=null;check(s.source()==old);
  System.out.println("Inline predictive back and pending Glass source checks passed: "+n);
 }
}
