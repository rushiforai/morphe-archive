package e.e.a;
import android.animation.*; import android.view.*; import android.app.*; import android.os.Build;
public final class MotionProbe {
 static int n;
 static void ok(boolean b,String w){n++;if(!b)throw new AssertionError(w);}
 static void near(double a,double b,double e,String w){ok(Math.abs(a-b)<=e,w);}
 static void tracks(){
   double peak=0;
   for(int hz:new int[]{60,90,120}){
    ExpressiveMotion264$Track tr=new ExpressiveMotion264$Track();tr.to(1);float last=0;
    for(int frame=0;frame<=hz;frame++){
     float f=Math.min(1f,frame*1000f/(hz*360f));tr.step(f);
     ok(last<=tr.opacity && tr.opacity>=0 && tr.opacity<=1,"bounded monotone effects");
     last=tr.opacity; peak=Math.max(peak,tr.x);
    }
    near(tr.x,1,0,"end exact");near(tr.v,0,0,"end velocity zero");
    tr.snap(0);tr.to(1);
    for(int i=0;i<30;i++){
      tr.step(.18f);float x=tr.x,a=tr.opacity;double v=tr.v;float target=(i%2==0?0:1);
      tr.to(target);tr.step(0);near(tr.x,x,0,"continuous position");near(tr.opacity,a,0,"continuous alpha");near(tr.v,v,0,"continuous velocity");
      tr.step(.0001f);near((tr.x-x)/(.0001*360/1000),v,.06,"one-sided derivative at reversal");
    }
    tr.step(1);near(tr.x,1,0,"retarget finishes exact");
   }
   ok(peak>1.01 && peak<1.11,"fast spatial overshoot");
   for(int k=0;k<=18;k++){
    float u=(k/18f);float ref=0;
    for(int hz:new int[]{60,90,120}){
     ExpressiveMotion264$Track tr=new ExpressiveMotion264$Track();tr.to(1);
     for(int i=0;i*1000.0/hz < 360*u;i++)tr.step((float)(i*1000.0/hz/360));
     tr.step(u);if(hz==60)ref=tr.x;else near(ref,tr.x,0,"same elapsed independent of cadence");
    }
   }
   float ef=-1,ind=-1;boolean over=false;
   for(int i=0;i<=100;i++){float x=i/100f,e=ExpressiveMotion264.effects().getInterpolation(x),g=ExpressiveMotion264.indicator().getInterpolation(x);
     ok(e>=ef && e<=1 && g>=ind && g<=1,"bounded indicator + effects"); ef=e;ind=g;
     over|=ExpressiveMotion264.spatial().getInterpolation(x)>1f;
   }
   ok(over && ef==1 && ind==1,"spatial and effects differ");
 }
 static void fab(){
   PlaylistMenu262.Fab v=new PlaylistMenu262.Fab();View content=new View();FabMenuMotionD4 p=new FabMenuMotionD4(content,100,v);
   p.frame(0);p.enter();ValueAnimator a=p.animation;ok(a!=null && a.started && a.duration==360 && v.expanded,"open immediate state");
   a.at(.20f);float x=v.reveal,op=content.alpha;double speed=p.track264.v;Animator.AnimatorListener old=a.listener;
   p.dismiss();ValueAnimator b=p.animation;ok(a.canceled && b!=a && !v.expanded,"first close");
   ok(!p.focus && !p.touch && p.updates==1,"close releases input before next frame");p.dismiss();ok(p.updates==1,"one back/outside event changes modality only once");
   old.onAnimationEnd(a);p.onAnimationUpdate(a);ok(p.animation==b && !p.done,"stale end/update dropped");
   b.at(0f);near(v.reveal,x,0,"reverse from rendered shape");near(content.alpha,op,0,"reverse from opacity");near(p.track264.v,speed,0,"reverse from rendered velocity");
   b.at(.20f);FabMenuMotionD4.toggle264(p);ok(b.canceled && v.expanded && !p.closing,"double-toggle reopens");
   ok(p.focus && p.touch && p.updates==2,"genuine reopen only restores modal input");
   ok(p.claim() && !p.claim(),"command immediate only once");
   ValueAnimator close=p.animation;FabMenuMotionD4.toggle264(p);ok(p.animation==close && p.closing,"cannot reopen claimed");
   ok(!p.focus && !p.touch && p.updates==3,"claimed action never re-acquires input");
   close.end();near(v.reveal,0,0,"terminal shape");ok(p.done && p.dismissed==1 && p.animation==null,"closed exactly once");
   p.finish();ok(p.dismissed==1,"idempotent finish");
   p=new FabMenuMotionD4(content,100,v);p.enter();a=p.animation;v.windowVisibility=4;a.at(.4f);
   ok(p.done && a.canceled && p.animation==null,"window hidden stops even while opening");v.windowVisibility=0;
   p=new FabMenuMotionD4(content,100,v);ValueAnimator.enabled=false;p.enter();ok(p.animation==null && v.reveal==1 && content.alpha==1,"motion disabled immediate");p.dismiss();ok(p.done && p.dismissed==1,"disabled dismiss");
   ValueAnimator.enabled=true;Build.VERSION.SDK_INT=25;int reads=ValueAnimator.enabledReads;
   ok(!ExpressiveMotion264.enabled(v) && reads==ValueAnimator.enabledReads,"pre26 API not called");Build.VERSION.SDK_INT=26;
   android.view.accessibility.AccessibilityManager am=new android.view.accessibility.AccessibilityManager();am.touch=true;v.ctx.service=am;
   ok(!ExpressiveMotion264.enabled(v),"touch exploration instant");
 }
 static void dialog(){
  AlertDialog d=new AlertDialog();View c=d.window.content; c.attached=false;
  DialogEntrance264.start(d,false);DialogEntrance264.start(d,false);
  ok(c.hooks.size()==1 && c.observer.obs.size()==1,"one pending observer before attachment");
  ViewTreeObserver old=c.observer;c.attached=true;c.observer=new ViewTreeObserver();c.observer.obs.addAll(old.obs);old.live=false;
  c.observer.draw();ok(FlatUi191.animated==1 && FlatUi191.exit==1 && c.hooks.isEmpty() && c.observer.obs.isEmpty(),"first traversal after attach");
  DialogEntrance264.start(d,false);ok(FlatUi191.animated==1,"does not rerun after restyle");
  d=new AlertDialog();c=d.window.content;c.attached=false;DialogEntrance264.start(d,false);ViewTreeObserver.OnPreDrawListener stale=c.observer.obs.get(0);
  c.detach();stale.onPreDraw();ok(c.hooks.isEmpty() && c.tags.isEmpty() && FlatUi191.animated==1,"detached or stale observer inert");
  d=new AlertDialog();c=d.window.content;c.attached=false;DialogEntrance264.start(d,true);d.showing=false;c.attached=true;c.observer.draw();
  ok(FlatUi191.animated==1 && c.tags.isEmpty(),"dismissed before first draw");
  d=new AlertDialog();d.window.a.windowAnimations=1;DialogEntrance264.start(d,true);ok(FlatUi191.animated==1,"native glass owns window transition");
  d.window.a.windowAnimations=0;DialogEntrance264.start(d,true);ok(FlatUi191.animated==2 && FlatUi191.exit==1,"glass content only, no exit takeover");
  d=new AlertDialog();d.window.content.shown=false;DialogEntrance264.start(d,false);ok(FlatUi191.animated==2,"hidden dialog no work");
 }
 public static void main(String[] args){tracks();fab();dialog();System.out.println("actual DEX spring/clock, FAB owner/interrupt and first-draw/Glass dialog assertions: "+n+" PASS");}
}
