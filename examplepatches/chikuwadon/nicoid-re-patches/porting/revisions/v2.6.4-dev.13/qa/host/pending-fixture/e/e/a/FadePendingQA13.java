package e.e.a;
import android.app.Activity;
import android.graphics.Canvas;
import android.preference.PreferenceManager;
import android.provider.Settings;
import android.view.*;
import android.webkit.WebView;
import android.widget.*;
class FadePendingQA13 {
 static int n;static Activity a;static FrameLayout root,source,dest;static InfoPending312 p;static View child,bar;
 static void ok(boolean f,String why){n++;if(!f)throw new AssertionError(n+" "+why);}
 static void fresh(boolean draw,boolean release){
  a=new Activity();a.root=root=new FrameLayout(a);source=new FrameLayout(a);dest=new FrameLayout(a);bar=new View(a);child=new View(a);
  root.addView(source,null);root.addView(dest,null);root.addView(bar,null);source.addView(child,null);
  root.window=source.window=dest.window=bar.window=child.window;
  dest.w=720;dest.h=1300;ExpressiveMotion264.allowed=true;PreferenceManager.animations=true;Settings.Global.duration=Settings.Global.transition=1;
  VideoTabInlineController248.current=true;VideoTabInlineController248.refreshes=0;
  p=(InfoPending312)InfoPending312.show(a,source,bar,"Actual","sm123");ok(p!=null,"source pending");
  if(draw)p.onDraw(new Canvas());
  if(release)p.release();
 }
 static void clean(String why){
  ok(!p.fading313(dest)&&dest.overlay.items.isEmpty()&&dest.observer.listeners.isEmpty()&&dest.attachObservers.isEmpty()&&dest.layoutObservers.isEmpty()&&dest.delayed.isEmpty(),why);
 }
 static void started(){ok(p.handoff313(a,dest),"eligible handoff");ok(dest.overlay.items.isEmpty()&&dest.observer.listeners.size()==1&&dest.delayMs==420,"first real preDraw pending, cleanup only timeout");}
 static void predraw(){ok(dest.observer.fire(),"preDraw never blocks first draw");}
 static void added(){ok(dest.overlay.items.size()==1&&dest.overlay.items.get(0)==p&&p.alpha==.85f&&p.anim.duration==120&&p.anim.started,"decorative fading only");ok(dest.access==1&&child.access==1&&p.access==4&&p.liveRegion==0,"source restored, target accessible, overlay inert");}
 public static void main(String[] argv){
  fresh(false,true);ok(!p.handoff313(a,dest),"no presented frame no fake animation");clean("nonpresented");
  fresh(true,false);ok(!p.handoff313(a,dest),"not released");p.release();clean("original owner");
  fresh(true,true);started();predraw();added();p.anim.finish();clean("success animator end");ok(VideoTabInlineController248.refreshes==1,"one final Glass refresh");ok(p.alpha==0f,"end opacity");
  fresh(true,true);started();p.endFade313();clean("cancel before predraw");
  fresh(true,true);started();predraw();added();p.endFade313();clean("cancel active transition");
  fresh(true,true);started();predraw();added();dest.detach();clean("detach active");
  fresh(true,true);started();dest.detach();clean("detach before draw");
  fresh(true,true);started();predraw();added();dest.w=300;dest.layoutChanged();clean("rotation/resize");
  fresh(true,true);started();p.run();clean("timeout if no first draw");
  fresh(true,true);started();predraw();added();p.run();clean("cleanup if no animator end");
  fresh(true,true);dest.rejectPost=true;ok(!p.handoff313(a,dest),"post reject");clean("post reject");
  fresh(true,true);dest.observer.alive=false;ok(!p.handoff313(a,dest),"dead observer");clean("dead observer");
  fresh(true,true);a.window.params.flags=8192;ok(!p.handoff313(a,dest),"secure");clean("secure");
  fresh(true,true);ExpressiveMotion264.allowed=false;ok(!p.handoff313(a,dest),"reduced/disabled policy");clean("policy");
  fresh(true,true);PreferenceManager.animations=false;ok(!p.handoff313(a,dest),"user disabled");clean("pref");
  for(float ratio:new float[]{0,-1,Float.NaN,Float.POSITIVE_INFINITY,11}){
   fresh(true,true);Settings.Global.duration=ratio;ok(!p.handoff313(a,dest),"animator scale invalid/off");clean("scale");
   fresh(true,true);Settings.Global.transition=ratio;ok(!p.handoff313(a,dest),"transition scale invalid/off");clean("scale");
  }
  fresh(true,true);dest.window=new android.os.IBinder(){};ok(!p.handoff313(a,dest),"other window");clean("other window");
  fresh(true,true);root.removeView(dest);ok(!p.handoff313(a,dest),"different root/detached");clean("orphan");
  fresh(true,true);started();dest.w=0;predraw();clean("zero bounds no artificial wait");
  fresh(true,true);started();ExpressiveMotion264.allowed=false;predraw();clean("policy changes before frame");
  fresh(true,true);started();a.window.params.flags=8192;predraw();clean("secure changes before frame");
  fresh(true,true);started();PreferenceManager.animations=false;predraw();clean("user pref changes before frame");
  fresh(true,true);started();VideoTabInlineController248.current=false;predraw();clean("logical route changed before preDraw");
  fresh(true,true);started();a.windowFocus=false;predraw();clean("window focus lost before frame");
  fresh(true,true);started();a.destroyed=true;predraw();clean("owner destroyed before frame");
  fresh(true,true);started();dest.window=new android.os.IBinder(){};predraw();clean("new window token before frame");
  for(int k=0;k<3;k++){
   fresh(true,true);FrameLayout nested=new FrameLayout(a);nested.visibility=8;dest.addView(nested,null);nested.addView(k==0?new SurfaceView(a):k==1?new TextureView(a):new WebView(a),null);started();predraw();clean("even hidden media subtree rejects");
  }
  fresh(true,true);FrameLayout q=dest;for(int i=0;i<20;i++){FrameLayout inner=new FrameLayout(a);q.addView(inner,null);q=inner;}started();predraw();clean("bounded depth");
  fresh(true,true);for(int i=0;i<515;i++)dest.addView(new View(a),null);started();predraw();clean("bounded traversal");
  fresh(true,true);started();dest.overlay.rejectAdd=true;predraw();clean("overlay add exception");
  // A real Overlay may throw after partially adding; fail closed must not leave a visible overlay.
  fresh(true,true);started();dest.overlay.rejectAdd=true;dest.overlay.partialAdd=true;predraw();clean("partial add exception");
  fresh(true,true);started();predraw();added();dest.overlay.rejectRemove=true;p.endFade313();ok(p.alpha==0f&&!p.fading313(dest)&&dest.attachObservers.isEmpty(),"remove failure visually inert");
  System.out.println("PASS "+n+" actual decorative pending handoff lifecycle/policy/cleanup assertions; stubs, not GPU or Android gesture");
 }
}
