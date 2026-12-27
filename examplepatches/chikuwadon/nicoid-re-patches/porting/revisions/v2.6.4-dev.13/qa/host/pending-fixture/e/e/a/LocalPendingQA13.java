package e.e.a;
import android.app.Activity;
import android.os.Build;
import android.view.*;
import android.widget.*;
import androidx.fragment.app.FragmentContainerView;
public class LocalPendingQA13 {
 static int n;
 static Activity a;
 static FrameLayout root,wrapper;
 static LinearLayout host;
 static ViewGroup anchor;
 static View bar,toolbar,mini,c1,c2;
 static void ok(boolean x,String label){n++;if(!x)throw new AssertionError(n+" "+label);}
 static void fresh(boolean rel){
   a=new Activity();root=new FrameLayout(a);a.root=root;root.w=1000;root.h=1900;
   host=new LinearLayout(a);host.id=0x7f0800dd;root.addView(host,null);
   wrapper=new FrameLayout(a);wrapper.id=0x7f0801d2;host.addView(wrapper,null);
   bar=new View(a);toolbar=new View(a);mini=new View(a);host.addView(bar,null);host.addView(toolbar,null);root.addView(mini,null);a.toolbar=toolbar;
   anchor=rel?new RelativeLayout(a):new FrameLayout(a);
   wrapper.addView(anchor,new FrameLayout.LayoutParams(-1,-1,17));
   c1=new View(a);c2=new View(a);anchor.addView(c1,null);anchor.addView(c2,null);c1.access=3;c2.access=2;c1.z=7.5f;c2.z=2;
   anchor.window=wrapper.window=host.window=root.window=bar.window=toolbar.window=mini.window=c1.window=c2.window;
   anchor.w=anchor.h=0;
 }
 static InfoPending312 show(){return (InfoPending312)InfoPending312.show(a,anchor,bar,"Test","sm1");}
 static void verified(InfoPending312 p,boolean rel){
   ok(p!=null&&p.visible312(),"pending exists even unmeasured");
   ok(p.getParent()==anchor&&anchor.getChildAt(anchor.getChildCount()-1)==p,"new local last child");
   ok(anchor.getImportantForAccessibility()==1&&p.getImportantForAccessibility()==1,"parent not hidden, pending a11y");
   ok(c1.access==4&&c2.access==4,"prior children only hidden");
   ok(bar.access==1&&toolbar.access==1&&mini.access==1,"chrome/overlay not changed");
   ok(root.getChildAt(1)==mini&&wrapper.getChildAt(0)==anchor,"mini overlay order and parent intact");
   ok(p.layout.width==-1&&p.layout.height==-1,"match parent");
   ok(rel?(p.layout instanceof RelativeLayout.LayoutParams):(p.layout instanceof FrameLayout.LayoutParams),"appropriate LayoutParams");
   ok(p.z==(Build.VERSION.SDK_INT>=21?7.5f:0),"z no unsupported API call");
   ok(p.color==0xff222222&&p.onTouchEvent(new MotionEvent()),"opaque + touch consumption");
  }
 static void released(InfoPending312 p){
   ok(!p.visible312()&&anchor.getChildCount()==2&&c1.access==3&&c2.access==2&&anchor.access==1,"release children+own parent exactly");
   ok(anchor.attachObservers.isEmpty()&&anchor.layoutObservers.isEmpty(),"listener cleanup");
 }
 public static void main(String[] argv){
  for(int api:new int[]{26,28,32,35,36})for(boolean rel:new boolean[]{true,false}){
   Build.VERSION.SDK_INT=api;fresh(rel);
   var p=show();verified(p,rel);anchor.w=720;anchor.h=1200;anchor.layoutChanged();verified(p,rel);p.release();released(p);p.release();released(p);
  }
  fresh(true);var p=show();anchor.detach();released(p);
  fresh(false);p=show();c1.access=1;p.release();ok(c1.access==1&&c2.access==2,"don't override later A11y owner");
  fresh(true);anchor.failAdd=true;ok(show()==null&&anchor.getChildCount()==2&&c1.access==3&&c2.access==2,"local add rejection at unmeasured viewport fully cleans");
  fresh(true);anchor.failAdd=true;anchor.addBeforeFailure=true;ok(show()==null&&anchor.getChildCount()==2&&c1.access==3&&c2.access==2,"partial add rejection fully cleans");
  fresh(true);wrapper.removeView(anchor);ok(show()==null,"foreign or detached");
  fresh(false);anchor.visibility=8;ok(show()==null,"hidden old root");
  fresh(false);wrapper.removeView(anchor);FragmentContainerView fr=new FragmentContainerView(a);wrapper.addView(fr,null);fr.w=300;fr.h=700;fr.y=80;anchor=fr;fr.window=root.window;p=show();ok(fr.nonFragmentAttempts==0&&p!=null&&p.getParent()==root,"fragment-only container avoids illegal local insertion");p.release();
  fresh(false);root.w=0;root.h=0;ok(show()!=null,"local doesn't read stale decor rectangle");
  System.out.println("PASS "+n+" actual helper local Relative/Frame layout, measured/unmeasured, chrome siblings, API26-36, A11y/z-order, cleanup and guarded fallback");
 }
}
