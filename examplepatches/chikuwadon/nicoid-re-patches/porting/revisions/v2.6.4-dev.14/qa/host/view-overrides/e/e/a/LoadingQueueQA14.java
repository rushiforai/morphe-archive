package e.e.a;
import android.animation.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;

public class LoadingQueueQA14{
 static int n;
 static void ok(boolean b,String s){++n;if(!b)throw new AssertionError(s);}
 static Drawable old(){return new Drawable(){public void draw(Canvas c){} public void setAlpha(int n){} public void setColorFilter(ColorFilter f){} public int getOpacity(){return 0;}};}
 static void frame(float f){android.os.SystemClock.now+=1000;for(var a:java.util.List.copyOf(ValueAnimator.active))a.tick(f);}
 static LoadingMotion314 load(ProgressBar p){return (LoadingMotion314)p.getIndeterminateDrawable();}
 static void cancel(ProgressBar p){load(p).stop();p.detach();}
 public static void main(String[] args){
  Context ctx=new Context();int[] ids={0x7f080160,0x7f080161,0x7f0800a5,0x7f0801d8,0x7f0800d2,0x7f080099};
  for(int id:ids){
   ProgressBar b=new ProgressBar(ctx);b.id=id;
   b.setIndeterminate(false);Drawable prior=old();b.setIndeterminateDrawable(prior);
   LoadingMotion314.nativeRole(b);ok(b.getIndeterminateDrawable()==prior,"determinate preserved");
   b.setIndeterminate(true);LoadingMotion314.nativeRole(b);LoadingMotion314 d=load(b);
   ok(d!=null&&d.isRunning(),"native loading animation");
   ok(b.observer.globals.size()==1&&b.attachObservers.size()==1,"one native owner");
   LoadingMotion314.nativeRole(b);ok(d==load(b)&&b.observer.globals.size()==1&&b.attachObservers.size()==1,"idempotent");
   d.setBounds(0,0,40,40);
   for(float x:new float[]{0,.01f,.25f,.5f,.75f,.99f,1f}){
    frame(x);Canvas c=new Canvas();d.draw(c);ok(c.shapes==1&&c.depth==0&&c.style==Paint.Style.FILL&&c.radius>0,"one bounded filled glyph");
   }
   b.setVisibility(View.INVISIBLE);b.observer.global();ok(!d.isRunning(),"hidden stops");
   b.setVisibility(View.VISIBLE);b.observer.global();ok(d.isRunning(),"show restart");
   b.windowVisibility=4;frame(.1f);ok(!d.isRunning(),"window hidden stops");
   b.windowVisibility=0;b.observer.global();ok(d.isRunning(),"window visible starts");
   b.detach();ok(!d.isRunning()&&b.observer.globals.isEmpty(),"detached stops and no global observer");
   b.attach();ok(d.isRunning()&&b.observer.globals.size()==1,"reattach restart once");
   d.stop();b.observer.global();ok(!d.isRunning(),"real request stop preserved");
   d.start();ok(d.isRunning(),"explicit new request starts");
   ExpressiveMotion264.system=false;frame(.5f);ok(!d.isRunning(),"system animation disabled while running");
   ExpressiveMotion264.system=true;d.setVisible(true,true);ok(d.isRunning(),"motion enabled on next requested visibility");
   // power-saver changing mid-flight must stop if promised by effective engine policy
   ExpressiveMotion264.power=false;frame(.5f);
   if(args.length>0&&args[0].equals("check-power"))ok(!d.isRunning(),"low-power transition stops");
   ExpressiveMotion264.power=true;
   d.setVisible(true,true);
   d.stop();b.setIndeterminateDrawable(prior);b.observer.global();ok(!d.isRunning()&&b.observer.globals.isEmpty()&&b.attachObservers.isEmpty(),"replacement cleanup observers");
  }
  FrameLayout list=new FrameLayout(ctx);ProgressBar pb=new ProgressBar(ctx);pb.id=ids[2];list.addView(pb,null);LoadingMotion314.nativeTree(list);ok(load(pb).isRunning(),"nativeTree bounded known-role attach");cancel(pb);
  TextView center=new TextView(ctx);center.setText("Loading");center.w=320;center.h=800;
  LoadingMotion314 centered=LoadingMotion314.centered(center);Canvas cc=new Canvas();centered.drawCentered(cc);
  ok(cc.shapes==1&&Math.abs((cc.left+cc.right)/2-160)<.01&&Math.abs((cc.top+cc.bottom)/2-400)<.01,"viewport centered glyph");
  LoadingMotion314.freeze(center);
  for(int id:new int[]{0,-1,0x7f08020d,0x7f080218,0x7f0800fc,0x7f08002f,12345}){
   ProgressBar p=new ProgressBar(ctx);p.id=id;Drawable old=old();p.setIndeterminateDrawable(old);
   LoadingMotion314.nativeRole(p);ok(p.getIndeterminateDrawable()==old,"unknown native role untouched");
  }
  class Child extends ProgressBar{Child(){super(ctx);}}
  Child seeklike=new Child();seeklike.id=ids[0];Drawable prior=old();seeklike.setIndeterminateDrawable(prior);LoadingMotion314.nativeRole(seeklike);LoadingMotion314.circular(seeklike);ok(seeklike.getIndeterminateDrawable()==prior,"subclass untouched");
  ExpressiveMotion264.allowed=false;
  ProgressBar staticBar=LoadingMotion314.create(ctx);ok(!load(staticBar).isRunning(),"effects-disabled static");
  load(staticBar).setBounds(0,0,40,40);Canvas c=new Canvas();load(staticBar).draw(c);ok(c.shapes==1&&c.rotate==0,"effects-disabled still draws static");
  cancel(staticBar);ExpressiveMotion264.allowed=true;
  for(boolean hide:new boolean[]{false,true}){
    TextView t=new TextView(ctx);Drawable left=old(),right=old();t.setText("Loading");t.setContentDescription("prev");t.setCompoundDrawables(left,null,right,null);
    LoadingMotion314.label(t,hide);
    LoadingMotion314 d=(LoadingMotion314)t.getCompoundDrawables()[hide?1:0];
    ok(d!=null&&d.isRunning(),"label loading starts");
    if(hide)ok(t.getText().length()==0&&"Loading".contentEquals(t.getContentDescription()),"a11y loading description");
    else ok("Loading".contentEquals(t.getText())&&t.getCompoundDrawables()[2]==right,"visible label and existing action preserved");
    LoadingMotion314.label(t,hide);ok(t.watchers.size()==1&&t.attachObservers.size()==1,"label idempotent");
    t.setVisibility(View.INVISIBLE);t.observer.global();ok(!d.isRunning(),"label hidden stops");
    t.setVisibility(View.VISIBLE);t.observer.global();ok(d.isRunning(),"label resume");
    t.setText("retry");ok(t.getCompoundDrawables()[0]==left&&t.getCompoundDrawables()[2]==right,"error state restores own prior icon");
    ok("retry".contentEquals(t.getText())&&!d.isRunning()&&t.watchers.isEmpty()&&t.attachObservers.isEmpty()&&t.observer.globals.isEmpty(),"error text remains and listeners released");
  }
  ProgressBar unsupported=new ProgressBar(ctx);unsupported.id=ids[0];Drawable nativeOld=old();unsupported.setIndeterminateDrawable(nativeOld);unsupported.failTint=true;
  LoadingMotion314.nativeRole(unsupported);ok(unsupported.getIndeterminateDrawable()==nativeOld&&unsupported.attachObservers.isEmpty()&&unsupported.observer.globals.isEmpty(),"replace failure restores original and releases observers");
  TextView toggled=new TextView(ctx);toggled.setText("working");Drawable prev=old();toggled.setCompoundDrawables(prev,null,null,null);LoadingMotion314.labelWhen(toggled,true);
  LoadingMotion314 td=(LoadingMotion314)toggled.getCompoundDrawables()[0];ok(td!=null&&td.isRunning(),"explicit busy true");
  LoadingMotion314.labelWhen(toggled,false);ok(toggled.getCompoundDrawables()[0]==prev&&!td.isRunning()&&toggled.watchers.isEmpty(),"busy false explicitly clears");
  TextView changed=new TextView(ctx);changed.setText("Loading");changed.setContentDescription("previous");
  LoadingMotion314.label(changed,true);changed.setContentDescription("new state");changed.setText("error");
  ok("new state".contentEquals(changed.getContentDescription()),"different owner description untouched");
  TextView pending=new TextView(ctx);pending.setText("Loading");LoadingMotion314.label(pending,true);
  LoadingMotion314 d=(LoadingMotion314)pending.getCompoundDrawables()[1];
  ok(d.isRunning(),"pending animation");
  LoadingMotion314.freeze(pending);ok(!d.isRunning()&&pending.watchers.isEmpty()&&pending.observer.globals.isEmpty()&&pending.attachObservers.isEmpty(),"fade freezes pending");
  pending.detach();pending.attach();d.setVisible(true,true);d.start();frame(.5f);ok(!d.isRunning(),"frozen handoff never restarts");
  // Release all test owners, including draw-only and invalid roles.
  ok(ValueAnimator.active.isEmpty(),"no orphan animation");
  System.out.println("LoadingQueueQA14 "+n+" checks: exact helper DEX, Android doubles, synthetic requests");
 }
}
