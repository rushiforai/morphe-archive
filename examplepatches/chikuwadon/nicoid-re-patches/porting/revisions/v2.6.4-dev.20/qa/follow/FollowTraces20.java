package e.e.a;
import android.widget.*;import android.preference.PreferenceManager;import com.sauzask.nicoid.*;import java.util.*;
public class FollowTraces20 {
 static int checks;
 public static class Item{public long d;Item(long n){d=n;}}
 static void ck(boolean b,String s){checks++;if(!b)throw new AssertionError(s);}
 static final class Fixture{
 NicoidCommentListFragment f=new NicoidCommentListFragment();NicoidVideoFragment v=new NicoidVideoFragment();ListView list=new ListView();CheckBox button=new CheckBox();
 CommentListExtras$Follow follow=new CommentListExtras$Follow(f,list);
 CommentListExtras$3 scroll=new CommentListExtras$3(follow);CommentListExtras$4 attach=new CommentListExtras$4(follow,list);
 Fixture(){f.b0=v;follow.toggle=button;follow.sortControl=new Spinner();button.changed=b->{try{var m=CommentListExtras.class.getDeclaredMethod("lambda$install$4",CommentListExtras$Follow.class,CompoundButton.class,boolean.class);m.setAccessible(true);m.invoke(null,follow,button,b);}catch(Exception e){throw new AssertionError(e);}};button.setChecked(true);}
 void set(long[] values,boolean reset){f.e0.clear();for(long x:values)f.e0.add(x==Long.MAX_VALUE?new Object():new Item(x));if(reset)follow.positions=null;}
 void step(long t){v.a0.position=t;list.queued.remove(follow);list.target=-1;follow.run();}
 long[] actual(){return f.e0.stream().mapToLong(CommentListExtras::time).toArray();}
 void checkPosition(long t,String tag){long[] pos=actual();int expected=CommentFollowRules.nearest(pos,t);step(t);ck(list.target==(t<0||expected<0?-1:expected+list.headers),tag+" "+t+" index="+list.target+" expected="+expected);ck(list.queued.contains(follow), "active tick");}
 }
 static void cases(){Fixture x=new Fixture();Random r=new Random(76432);
 long[][] edges={{},{0},{10,10,10,11},{-1,0,10,Long.MAX_VALUE},{Long.MAX_VALUE,0,0},{999,1,21,5},{0,500,400,1000},{1,1000,Long.MAX_VALUE/10+1}};
 for(long[] y:edges){x.set(y,true);for(long t:new long[]{-1,0,9,10,11,99,100,101,110,500,999,1000,3999,50000,Long.MAX_VALUE})x.checkPosition(t,"edge");}
 for(int k=0;k<220;k++){int count=r.nextInt(1000);long[] p=new long[count];long t=0;for(int i=0;i<count;i++){t+=r.nextInt(5);p[i]=t;}if(k%3==1)for(int i=0;i<count;i++){int ix=r.nextInt(count);long a=p[i];p[i]=p[ix];p[ix]=a;}if(k%3==2 && count>0)p[r.nextInt(count)]=Long.MAX_VALUE;x.set(p,true);for(int t0=0;t0<24;t0++)x.checkPosition(r.nextInt(22000),"random");}
 x.set(new long[]{10,20,30},true);x.checkPosition(250,"initial");
 // In the app bNative replaces the data, install() executes sort() on the existing follow.
 x.set(new long[]{0,1,2},false);x.follow.sort();ck(x.follow.positions==null,"real sort invalidates same count");x.checkPosition(25,"replacement");
 x.follow.sort();x.checkPosition(11,"tie after explicit sort");
 // Native manual scroll only: touch scroll=1 disables, no fling/programmatic changes.
 x.scroll.onScrollStateChanged(x.list,2);ck(x.button.checked&&x.list.queued.contains(x.follow),"programmatic");
 x.scroll.onScrollStateChanged(x.list,0);ck(x.button.checked,"idle");
 x.scroll.onScrollStateChanged(x.list,1);ck(!x.button.checked&&!x.list.queued.contains(x.follow),"touch stop and cancel");
 ck(PreferenceManager.values.get("nicoid_comment_auto_follow_v1")==Boolean.FALSE,"persist off");
 x.step(100);ck(x.list.target==-1&&!x.list.queued.contains(x.follow),"off remains stopped");
 x.button.setChecked(true);x.checkPosition(15,"resume");ck(PreferenceManager.values.get("nicoid_comment_auto_follow_v1"),"persist on");
 x.attach.onViewDetachedFromWindow(x.list);ck(!x.follow.active&&!x.list.queued.contains(x.follow),"detach");
 x.attach.onViewAttachedToWindow(x.list);ck(x.follow.active&&x.list.queued.contains(x.follow),"reattach");
 x.list.attached=false;x.step(100);ck(x.list.target==-1&&!x.list.queued.contains(x.follow),"not attached");
 x.list.attached=true;x.list.shown=false;x.step(100);ck(x.list.target==-1&&x.list.queued.contains(x.follow),"hidden no alignment");
 x.list.shown=true;x.checkPosition(5,"visible again");
 x.follow.retired264=true;x.attach.onViewDetachedFromWindow(x.list);x.attach.onViewAttachedToWindow(x.list);ck(!x.follow.active&&!x.list.queued.contains(x.follow),"retired never resumes");
 // Native audio-only player vs local VideoView vs Cast clock.
 Fixture z=new Fixture();z.set(new long[]{0,10,20},true);a3 a=new a3();a.c0.position=150;z.f.b0=a;z.step(1000);ck(z.list.target==3,"native audio");
 z.f.b0=z.v;CastControls218.active=true;CastControls218.remotePosition=250;z.step(0);ck(z.list.target==4,"remote clock");CastControls218.active=false;
 z.step(25);ck(z.list.target==2,"local clock");z.f.b0=null;z.step(1000);ck(z.list.target==-1,"missing clock");
 }
 public static long bench(int mode,int size,int repeats){
  Fixture f=new Fixture();long[] s=new long[size];for(int i=0;i<size;i++)s[i]=i*3;f.set(s,true);
  if(mode==1){s[size/2]=0;f.set(s,true);} // actual unsorted fallback
  f.step(0);long sum=0;java.lang.management.ThreadMXBean th=java.lang.management.ManagementFactory.getThreadMXBean();long before=th.getCurrentThreadCpuTime();
  for(int i=0;i<repeats;i++){if(mode==2)f.follow.positions=null;long t=(i*13L)%(size*30L);f.step(t);sum+=f.list.target;}
  if(sum<0)throw new AssertionError("invalid bench");
  return th.getCurrentThreadCpuTime()-before;
 }
 public static void main(String[] args){cases();System.out.println("follow exact row/lifecycle checks="+checks+" no actual Android drawing/clock");}
}
