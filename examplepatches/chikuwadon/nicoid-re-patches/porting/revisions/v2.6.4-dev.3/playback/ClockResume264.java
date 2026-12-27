package e.e.a;

import android.os.SystemClock;
import java.util.Locale;

/** Runs the projected DEX; no real codec, GPU, network, Choreographer or post. */
public final class ClockResume264 {
    static int checks, stale;
    static volatile int sink;
    static void check(boolean condition, String name) {
        checks++;
        if (!condition) throw new AssertionError(name);
    }
    static void restored(boolean old, int expected, int actual, float speed, long gap) {
        checks++;
        if (old) {
            int previous = expected + (int)(Math.min(100,gap) * speed);
            if (actual != previous) throw new AssertionError("unclassified baseline "+actual+" expected "+previous);
            if (actual != expected) stale++;
        } else if (actual != expected) throw new AssertionError("resume "+actual+" expected "+expected);
    }
    static void transitions(boolean old) throws Exception {
        for(boolean surf : new boolean[]{false,true}) for(float rate : new float[]{.25f,1,1.5f,2,3})
        for(int reason=0;reason<5;reason++) for(long gap : new long[]{8,37,140,15_000})
        for(boolean publicApi : new boolean[]{false,true}) {
            ClockProbe.Rig r=new ClockProbe.Rig(surf);
            Object target=r.renderer(surf);
            r.fake.pos=7_000; r.fake.speed=rate;
            check(CommentClock.capture(target,1_000).position==7_000,"initial");
            check(CommentClock.capture(target,1_040).position>7_000,"positive interpolation");
            if (reason < 3) r.fake.state=new int[]{1,2,4}[reason]; // IDLE, BUFFERING, ENDED
            else if (reason==3) r.fake.suppress=1;
            else r.fake.intent=false;
            check(!CommentClock.capture(target,1_080).playing,"freeze");
            r.fake.state=3; r.fake.suppress=0; r.fake.intent=true; SystemClock.now=1_080 + gap;
            int pos = publicApi ? CommentClock.position(target) : CommentClock.capture(target,SystemClock.now).position;
            restored(old,7_000,pos,rate,gap);
            check(CommentClock.capture(target,SystemClock.now+40).position>7_000,"continues after reanchor");
            r.fake.pos=4_000;
            check(CommentClock.capture(target,SystemClock.now+70).position==4_000,"backwards seek still resets");
        }
    }
    public static final class ForeignView {
        public float getPlaybackSpeed() { return 1.5f; }
    }
    public static final class ForeignSource {
        public ForeignView a = new ForeignView();
        public long a() { return 23_456L; }
        public boolean c() { return true; }
    }
    public static final class ForeignRenderer { public ForeignSource E=new ForeignSource(); }
    static void foreign() {
        ForeignRenderer f=new ForeignRenderer();
        check(CommentClock.capture(f,10).position==23_456,"foreign position (long)");
        check(CommentClock.playing(f)&&CommentClock.rate(f)==1.5f,"foreign flag + rate");
        f.E=null;
        check(!CommentClock.capture(f,100).playing,"missing foreign");
        check(CommentClock.position(f)==0,"legacy missing provider semantics");
    }
    static int batch(ClockProbe.Rig r, int n) {
        int sum=0;
        for(int i=0;i<n;i++) {
            r.fake.pos=20_000+i;
            CommentClock$Sample s=CommentClock.capture(r.texture,50_000L+i);
            sum+=s.position+(s.playing?1:0);
        }
        return sum;
    }
    public static void main(String[] args) throws Exception {
        if ("bench".equals(args[0])) {
            ClockProbe.Rig r=new ClockProbe.Rig(false);
            for(int i=0;i<3;i++) sink=batch(r,100_000);
            java.lang.management.ThreadMXBean t = java.lang.management.ManagementFactory.getThreadMXBean();
            com.sun.management.ThreadMXBean m = (com.sun.management.ThreadMXBean)t;
            long id=Thread.currentThread().getId();
            if (!t.isCurrentThreadCpuTimeSupported() || !m.isThreadAllocatedMemorySupported())
                throw new IllegalStateException("Benchmark requires current thread CPU/allocation counters");
            if (!t.isThreadCpuTimeEnabled()) t.setThreadCpuTimeEnabled(true);
            if (!m.isThreadAllocatedMemoryEnabled()) m.setThreadAllocatedMemoryEnabled(true);
            long bytes=m.getThreadAllocatedBytes(id),cpu=t.getCurrentThreadCpuTime(),ns=System.nanoTime();
            sink=batch(r,1_000_000);
            long elapsed=System.nanoTime()-ns, used=t.getCurrentThreadCpuTime()-cpu, allocated=m.getThreadAllocatedBytes(id)-bytes;
            System.out.printf(Locale.ROOT,"nsPerCapture=%.3f cpuNsPerCapture=%.3f bytesPerCapture=%.4f digest=%d%n",
                              elapsed/1e6,used/1e6,allocated/1e6,sink);
        } else {
            transitions("old".equals(args[0])); foreign();
            System.out.println("checks="+checks+" staleResume="+stale);
        }
    }
}
