package e.e.a;
import android.os.SystemClock;
import android.graphics.Canvas;
import java.lang.management.ManagementFactory;
import java.util.Arrays;
public final class GlassFrameBenchmark {
 static final com.sun.management.ThreadMXBean cpu=(com.sun.management.ThreadMXBean)ManagementFactory.getThreadMXBean();
 static final long tid=Thread.currentThread().getId();
 static long bytes(){return cpu.isThreadAllocatedMemorySupported()?cpu.getThreadAllocatedBytes(tid):-1;}
 static double med(double[] a){double[] b=a.clone();Arrays.sort(b);return b[b.length/2];}
 static void trial(int hz,int n,boolean result) throws Exception{
   Canvas.copyPixels=true;
   GlassFrameIndependent.Trial t=new GlassFrameIndependent.Trial("nicoid-video-tabs",true);
   java.lang.reflect.Field[] tracked=new java.lang.reflect.Field[4];Object[] objects=new Object[4];
   String[] names={"pixels","tiny","first","second"};
   for(int i=0;i<4;i++){tracked[i]=SelectionSurface263.class.getDeclaredField(names[i]);tracked[i].setAccessible(true);objects[i]=tracked[i].get(t.surface);if(objects[i]==null)throw new AssertionError("empty initial sample cache");}
   Canvas.copyPixels=false; // exclude the original test double's display-side clone from the measurement
   int count=PageGlass257.captures,posts=t.row.posts,invalid=t.row.invalidations;
   long a=bytes(),start=cpu.getCurrentThreadCpuTime();
   for(int i=1;i<=n;i++){
     SystemClock.now=1000+(1000L*i+hz/2)/hz;PageGlass257.solid=GlassFrameIndependent.color(i);
     t.event(false);t.row.dispatch();t.draw();
   }
   long cpuNs=cpu.getCurrentThreadCpuTime()-start,allocated=bytes()-a;
   for(int i=0;i<4;i++)if(tracked[i].get(t.surface)!=objects[i])throw new AssertionError("steady-state sample buffer reallocation: "+names[i]);
   if(result)System.out.printf("bench,%d,%d,%d,%d,%d,%.2f,%.2f,%d,%d%n",hz,n,PageGlass257.captures-count,t.row.posts-posts,t.row.invalidations-invalid,cpuNs/(double)n,allocated/(double)n,t.canvas.w,t.canvas.h);
   Canvas.copyPixels=true;
 }
 public static void main(String[] argv)throws Exception{
   if(!cpu.isCurrentThreadCpuTimeSupported())throw new AssertionError("thread CPU unavailable");
   cpu.setThreadCpuTimeEnabled(true);
   if(cpu.isThreadAllocatedMemorySupported())cpu.setThreadAllocatedMemoryEnabled(true);
   for(int hz:new int[]{60,90,120}){
     for(int i=0;i<3;i++)trial(hz,hz*10,false);
     for(int j=0;j<7;j++)trial(hz,hz*10,true);
   }
 }
}
