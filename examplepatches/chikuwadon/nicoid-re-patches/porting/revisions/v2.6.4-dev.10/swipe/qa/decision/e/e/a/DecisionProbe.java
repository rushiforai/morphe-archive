package e.e.a;import java.lang.reflect.*;import android.app.Activity;import android.animation.Animator;
class DecisionProbe{
 static String log;
 public static void main(String[]args)throws Exception{
 Class<?> c=Class.forName("e.e.a.TabPager233$1");Constructor<?> ctor=c.getDeclaredConstructors()[0];ctor.setAccessible(true);Method end=c.getDeclaredMethod("onAnimationEnd",Animator.class);end.setAccessible(true);
 int n=0;for(int page=-1;page<=1;page++)for(int flags=0;flags<16;flags++){
 Activity a=new Activity();boolean accept=(flags&1)!=0;a.dead=(flags&2)!=0;a.fin=(flags&4)!=0;TabPager233.bound=(flags&8)!=0;
 TabPager233.Drag d=new TabPager233.Drag();d.host=new MultiTabs227.Host();d.stage=new android.widget.FrameLayout();d.origin=new SavedTabs227.Tab();d.origin.page=page;SavedTabs227.Tab dst=new SavedTabs227.Tab();dst.id="target";
 log="";end.invoke(ctor.newInstance(accept,a,d,dst),new Object[]{null});
 boolean proceed=accept&&!a.dead&&!a.fin&&TabPager233.bound;
 String expect=proceed?("reset "+(page==1?"remember ":"")+"select:target "):"";
 if(!expect.equals(log)||d.released==proceed)throw new AssertionError(n+" "+expect+" != "+log);n++;
 }System.out.println("Projected commit listener: "+n+" origin type/accepted/cancelled/owner destroyed/finishing/stale binding cases; only eligible INFO remembers, strictly after reset and before select.");}
}
