import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Locale;

/** Interleave both applied-DEX projections in one JVM on the same calling thread.
 * Builds and reflection setup are excluded. One reflective call per 250k samples
 * on both sides, not per sample. Use taskset when available. */
public class PairedClock264 {
    static final int N = 250_000;
    static final java.lang.management.ThreadMXBean cpu=ManagementFactory.getThreadMXBean();
    static final com.sun.management.ThreadMXBean mem=(com.sun.management.ThreadMXBean)cpu;
    static final long tid=Thread.currentThread().getId();
    static class Side implements AutoCloseable {
        final URLClassLoader loader;
        final Method fn;
        final Object rig;
        Side(String dir) throws Exception {
            loader=new URLClassLoader(new URL[]{new File(dir).toURI().toURL()},ClassLoader.getPlatformClassLoader());
            Class<?> cl=Class.forName("e.e.a.ClockProbe$Rig",true,loader);
            Constructor<?> ct=cl.getDeclaredConstructor(boolean.class);ct.setAccessible(true);rig=ct.newInstance(false);
            fn=Class.forName("e.e.a.ClockResume264",true,loader).getDeclaredMethod("batch",cl,int.class);
            fn.setAccessible(true);
        }
        int measure(String label,int pair) throws Exception {
            long b=mem.getThreadAllocatedBytes(tid),c=cpu.getCurrentThreadCpuTime(),n=System.nanoTime();
            int digest=(Integer)fn.invoke(null,rig,N);
            long elapsed=System.nanoTime()-n,used=cpu.getCurrentThreadCpuTime()-c,alloc=mem.getThreadAllocatedBytes(tid)-b;
            if(pair>=0)System.out.printf(Locale.ROOT,"%d,%s,%.3f,%.3f,%.4f,%d%n",pair,label,(double)elapsed/N,(double)used/N,(double)alloc/N,digest);
            return digest;
        }
        public void close() throws Exception {loader.close();}
    }
    public static void main(String[] args) throws Exception {
        if(!cpu.isCurrentThreadCpuTimeSupported()||!mem.isThreadAllocatedMemorySupported())
            throw new IllegalStateException("Current thread counters unavailable");
        if(!cpu.isThreadCpuTimeEnabled())cpu.setThreadCpuTimeEnabled(true);
        if(!mem.isThreadAllocatedMemoryEnabled())mem.setThreadAllocatedMemoryEnabled(true);
        try(Side a=new Side(args[0]);Side b=new Side(args[1])) {
            System.out.println("pair,side,wall_ns,thread_cpu_ns,thread_bytes,digest");
            for(int i=-8;i<24;i++){
                int da,db;
                if((i&1)==0){da=a.measure("old",i); db=b.measure("new",i);}
                else{db=b.measure("new",i); da=a.measure("old",i);}
                if(da!=db)throw new AssertionError("capture digest changed");
            }
        }
    }
}
