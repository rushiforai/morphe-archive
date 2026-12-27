package e.e.a;
import android.app.Activity;
import android.view.*;
import android.widget.*;
public class PendingRoute13 {
 static int n, fallback,refresh;
 static Activity a;static FrameLayout root,wrapper;
 static LinearLayout parent;
 static View body,bar;static ViewGroup real;
 static VideoTabInlineController248 c;static SavedTabs227 store; public static VideoTabInlineController248 ownerFor(Activity owner){return owner==a?c:null;}
 static void ok(boolean x,String msg){n++;if(!x)throw new AssertionError(n+" "+msg);}
 static void fresh(){
  fallback=refresh=0;store=new SavedTabs227();TabPager233.states.clear();a=new Activity();root=new FrameLayout(a);root.w=720;root.h=1500;a.root=root;
  parent=new LinearLayout(a);parent.id=0x7f0800dd;root.addView(parent,null);parent.w=720;parent.h=1500;
  wrapper=new FrameLayout(a);wrapper.id=0x7f0801d2;parent.addView(wrapper,null);wrapper.w=720;wrapper.h=1200;wrapper.y=120;
  real=new RelativeLayout(a);wrapper.addView(real,null);real.w=720;real.h=1200;real.y=120;
  body=wrapper;bar=new View(a);bar.w=720;bar.h=60;bar.y=1440;parent.addView(bar,null);
  real.window=body.window=bar.window=parent.window=root.window;
  c=new VideoTabInlineController248();c.owner=a;c.host=new MultiTabs227$Host();c.host.a=a;c.host.body=body;c.host.bar=bar;
  c.host.parent=parent;c.host.frame=wrapper.id;c.host.current=real;
  c.valid=true;c.pending=new VideoTabInlineController248$Request();c.pending.page=1;c.pending.id="sm100";c.pending.title="Title";
 }
 static View pill(Activity a){if(!(a.root instanceof FrameLayout)||!a.root.isAttachedToWindow())return null;fallback++;TextView v=new TextView(a);v.setText("old pill");((FrameLayout)a.root).addView(v,new FrameLayout.LayoutParams(-2,-2,17));return v;}
 static void removePill(View v){if(v!=null&&v.getParent() instanceof ViewGroup)((ViewGroup)v.getParent()).removeView(v);}
 static void glass(View v){refresh++;}
 public static Object fragmentInvoke(Object o,String name,Class<?>[] types,Object[] args){ok(name.equals("V")&&types.length==0&&args.length==0,"same fragment getter");return o;}
 static void finish(){c.hideInfoLoading266();ok(c.infoLoading266==null,"no field leak");for(View v:real.children)ok(v.getImportantForAccessibility()!=4,"no suppressed fragment children");ok(real.getImportantForAccessibility()==1&&wrapper.getImportantForAccessibility()==1,"restore a11y");}
 static boolean hasOpaque(){return c.infoLoading266 instanceof InfoPending312 && ((InfoPending312)c.infoLoading266).visible312();}
 static void expected(boolean fixed,String label){
  c.showLoading311();
  if(!fixed)ok(fallback==1&&!hasOpaque(),label+" old fallback");
  else ok(fallback==0&&hasOpaque()&&c.infoLoading266.getParent()==real,label+" local actual root no legacy label");
  c.showLoading311();if(!fixed)ok(fallback==1,"old retained label");else ok(fallback==0&&hasOpaque(),"single opaque loading");
  finish();
 }
 public static void main(String[] argv){
  boolean fixed=!argv[0].equals("old");fresh();c.showLoading311();ok(hasOpaque()&&fallback==0,"normal");View one=c.infoLoading266;c.showLoading311();ok(c.infoLoading266==one,"no duplicate");finish();
  fresh();c.host.body=null;expected(fixed,"null stale host.body");
  fresh();c.host.body=new View(a);expected(fixed,"different root");
  fresh();View hidden=new View(a);hidden.visibility=8;parent.addView(hidden,null);c.host.body=hidden;expected(fixed,"hidden cached body");
  fresh();View wrong=new View(a);wrong.w=0;wrong.h=1000;parent.addView(wrong,null);c.host.body=wrong;expected(fixed,"zero sized body");
  fresh();c.valid=false;c.showLoading311();ok(c.infoLoading266==null&&fallback==0,"no stale request UI");
  fresh();c.pending.page=0;c.showLoading311();ok(c.infoLoading266==null&&fallback==0,"player unaffected");
  fresh();c.pending=null;c.showLoading311();ok(c.infoLoading266==null&&fallback==0,"no request");
  fresh();c.area=new VideoTabContentArea248();c.area.value=new FrameLayout(a);c.area.value.w=0;parent.addView(c.area.value,null);expected(fixed,"shown empty slot while list selected");
  // Measured or not, active fragment hierarchy is stable even if outer body width is stale.
  fresh();real.w=0;real.h=0;wrapper.w=0;wrapper.h=0;expected(fixed,"all pending measurement while real fragment attached");
  // Genuine missing owner must keep the existing safe nonmodal fallback; after attach upgrade it exactly once.
  fresh();c.host.body=null;c.host.current=null;c.showLoading311();ok(fallback==1&&!hasOpaque(),"genuinely absent owner");
  View prior=c.infoLoading266;c.host.current=real;c.showLoading311();
  if(fixed){ok(hasOpaque()&&fallback==1&&prior.getParent()==null,"upgrade recorded pill to actual root");ok(c.infoLoading266.getParent()==real,"new real content root");}
  else ok(c.infoLoading266==prior,"old retains pill after fragment attach");
  finish();
  // Active inline video requires parent-verified slot; never accidentally overlay sibling list.
  fresh();c.active=new SavedTabs227$Tab();c.area=new VideoTabContentArea248();c.area.value=new FrameLayout(a);parent.addView(c.area.value,null);c.area.value.w=0;c.area.value.h=0;c.showLoading311();
  if(fixed)ok(hasOpaque()&&fallback==0&&c.infoLoading266.getParent()==c.area.value,"verified slot accepts unmeasured");
  else ok(fallback==1&&!hasOpaque(),"old unmeasured slot fallback");
  finish();
  fresh();c.active=new SavedTabs227$Tab();c.area=new VideoTabContentArea248();c.area.value=new FrameLayout(a);root.addView(c.area.value,null);c.showLoading311();
  if(fixed)ok(!hasOpaque()&&fallback==1,"reject foreign video slot");
  finish();
  System.out.println("PASS "+n+" real controller show/hide and helper projection: "+(fixed?"fixed":"old fallback reproduced")+", no Android renderer");
 }
}
