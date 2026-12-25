package e.e.a;
import com.sauzask.nicoid.*;import com.devbrackets.android.exomedia.listener.OnPreparedListener;
public class MiniProbeOld {
 public static void main(String[] a)throws Exception{
   NicoidPopupViewService s=new NicoidPopupViewService();
   Class<?> c=Class.forName("com.sauzask.nicoid.NicoidPopupViewService$c");
   ((OnPreparedListener)c.getConstructors()[0].newInstance(s)).onPrepared();
   if(s.e.starts!=1)throw new AssertionError("old prepare did not force start");
   s.e.playing=false;s.c.run.run();if(s.e.starts!=2)throw new AssertionError("old retry did not force start");
   System.out.println("OLD: actual prepared callback requested start with paused input; retry started again after pause. Starts=2");
 }
}
