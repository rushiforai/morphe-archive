package e.e.a;
import android.graphics.Canvas;
import android.widget.*;
class ControllerFadeQA13{
 static int n;
 static void ok(boolean x,String why){n++;if(!x)throw new AssertionError(n+" "+why);}
 static InfoPending312 prepare(boolean drawn){
  PendingRoute13.fresh();PendingRoute13.c.showLoading311();
  InfoPending312 prior=(InfoPending312)PendingRoute13.c.infoLoading266;
  if(drawn)prior.onDraw(new Canvas());
  return prior;
 }
 static void valid(FrameLayout target){var c=PendingRoute13.c;c.content=(FrameLayout)target.getParent();c.host.currentId="current";c.active=new SavedTabs227$Tab();c.active.id="current";c.active.videoHistory248=new VideoTabHistory248();c.active.videoHistory248.entry=new VideoTabHistory248$Entry();c.active.videoHistory248.entry.page=1;PendingRoute13.store.tab=c.active;PendingRoute13.store.selected="current";}
 public static void main(String[] args){
  for(int page:new int[]{0,1,2}){
   InfoPending312 p=prepare(true);var c=PendingRoute13.c;var root=PendingRoute13.root;FrameLayout target=new FrameLayout(PendingRoute13.a);target.window=root.window;root.addView(target,null);target.w=700;target.h=1000;valid(target);
   c.finishInfo313(target,page);ok(c.infoLoading266==null&&!p.visible312(),"pending retired");
   ok(c.hasInfoFade313(target)==(page==1),"only verified INFO page decor fade");
   if(page==1){ok(c.infoFade313.get()==p&&target.observer.listeners.size()==1,"weak fade reference");ok(target.observer.fire()&&target.overlay.items.size()==1,"first draw not blocked");}
   else ok(c.infoFade313==null&&target.observer.listeners.isEmpty(),"no player/related overlay");
   c.clearInfoFade313();ok(c.infoFade313==null&&target.overlay.items.isEmpty()&&target.observer.listeners.isEmpty(),"new request/rollback cleanup");c.clearInfoFade313();
  }
  InfoPending312 p=prepare(false);var c=PendingRoute13.c;var root=PendingRoute13.root;FrameLayout target=new FrameLayout(PendingRoute13.a);root.addView(target,null);target.window=root.window;valid(target);c.finishInfo313(target,1);
  ok(c.infoFade313==null&&!c.hasInfoFade313(target)&&target.observer.listeners.isEmpty(),"no fake flash if old panel never rendered");
  c.infoFade313=new java.lang.ref.WeakReference<>(null);c.clearInfoFade313();ok(c.infoFade313==null,"GC'd ref cleanup");
  p=prepare(true);c=PendingRoute13.c;target=new FrameLayout(PendingRoute13.a);root=PendingRoute13.root;root.addView(target,null);target.window=root.window;valid(target);c.finishInfo313(target,1);c.clearInfoFade313();ok(!p.fading313(target)&&target.observer.listeners.isEmpty(),"cancel before first draw");
  for(int fail=0;fail<6;fail++){
   p=prepare(true);c=PendingRoute13.c;target=new FrameLayout(PendingRoute13.a);root=PendingRoute13.root;root.addView(target,null);target.window=root.window;valid(target);
   c.finishInfo313(target,1);ok(c.hasInfoFade313(target),"handoff accepted, later owner change");
   switch(fail){case 0:PendingRoute13.store.selected="other";break;case 1:c.host.currentId="other";break;case 2:PendingRoute13.store.tab=new SavedTabs227$Tab();PendingRoute13.store.tab.id="current";break;case 3:c.active.videoHistory248.entry.page=0;break;case 4:TabPager233.states.put(PendingRoute13.a,new Object());break;case 5:root.removeView(target);root.addView(target,null);c.content=new FrameLayout(PendingRoute13.a);break;}
   ok(target.observer.fire()&&target.overlay.items.isEmpty()&&!c.hasInfoFade313(target),"stale route/current/drag rejects overlay");
   c.clearInfoFade313();
  }
  System.out.println("PASS "+n+" actual controller handoff/weak ownership/new request cleanup assertions; not rendering or real Back dispatch");
 }
}
