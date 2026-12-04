package e.e.a;

/** Startup only: use actual delivered bytes, never inflate a cold default. */
public final class Startup235 {
    private Startup235() {}
    public static long estimate235(long old,long bytes,long elapsed,float median) {
        if(old<=0 || old>1500000L || bytes<262144L || bytes>=524288L
                || elapsed<100L || elapsed>=2000L || !(median>0f) || Float.isInfinite(median))
            return old;
        long aggregate=bytes*8000L/elapsed;
        long candidate=(long)(Math.min((double)median,(double)aggregate)*0.85d);
        candidate=Math.min(20000000L,candidate);
        return candidate>=old*2L?candidate:old;
    }
    public static boolean headroom235(int previousHeight,int targetHeight,int targetBitrate,long allocated,float speed) {
        return previousHeight>0 && previousHeight<=240 && targetHeight>=360
                && targetBitrate>0 && speed==1f && allocated>=2L*targetBitrate;
    }
}
