package e.e.a;

import java.util.WeakHashMap;

/**
 * Video time decides onset; elapsed monotonic time drives the visual clock.
 * Keep millisecond callers compatible and never accumulate time in a float.
 */
public final class CommentMotionRules {
    private static final long NS_PER_MS = 1_000_000L;
    private static final long STALL_NS = 100L * NS_PER_MS;
    private long now, advance, generation;
    private int actual = -1;
    private double visual, origin;
    private float rate = 1f;
    private boolean playing, syncSpeed;
    private final WeakHashMap<Object,Float> starts = new WeakHashMap<>();

    public void frame(long ms,int videoPosition,float speed,boolean running) {
        frame(ms,videoPosition,speed,running,false);
    }

    public void frame(long ms,int videoPosition,float speed,boolean running,boolean sync) {
        frameNanos(ms * NS_PER_MS,videoPosition,speed,running,sync);
    }

    public synchronized void frameNanos(long time,int videoPosition,float speed,boolean running,boolean sync) {
        long dt=actual<0?0:Math.max(0L,time-now);
        speed=speed>0&&!Float.isNaN(speed)&&!Float.isInfinite(speed)?speed:1f;
        // Same tolerance and backward-seek classification as the effective
        // v2.6.6 implementation, without millisecond quantisation.
        boolean changed=videoPosition!=actual;
        boolean seek=actual>=0&&changed&&(videoPosition<actual-250||
            Math.abs((double)videoPosition-actual-(running&&playing?dt/(double)NS_PER_MS*speed:0.0))>400);
        if(seek){
            generation++;starts.clear();
            visual=origin=videoPosition/10.0;
        }else if(actual<0){
            visual=origin=videoPosition/10.0;
        }else if(running&&playing){
            if(changed)advance=time;
            long remaining=Math.max(0L,STALL_NS-(now-advance));
            long interval=changed?dt:Math.min(dt,remaining);
            visual+=(sync?(double)interval*rate:(double)interval)/(10.0*NS_PER_MS);
        }
        actual=videoPosition;now=time;playing=running;rate=speed;syncSpeed=sync;
    }

    public synchronized long generation(){return generation;}
    public synchronized float position(){return (float)visual;}
    /** Main scrolling timeline is independent of absolute source time. */
    public synchronized float relativePosition(){return (float)(visual-origin);}
    public synchronized double relativePositionPrecise(){return visual-origin;}
    public synchronized boolean synchronizedSpeed(){return syncSpeed;}

    public synchronized float start(Object comment,float timestamp){
        Float stored=starts.get(comment);
        if(stored!=null)return stored;
        double age=(actual/10.0-timestamp)/Math.max(.1f,syncSpeed?1f:rate);
        float mapped=(float)(visual-age);
        if(age>=0)starts.put(comment,mapped);
        return mapped;
    }
}
