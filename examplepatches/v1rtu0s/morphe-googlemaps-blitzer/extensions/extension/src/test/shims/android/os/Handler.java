package android.os;

/**
 * Deterministic Handler shim backed by test Looper queue.
 */
public class Handler {
    public interface Callback {
        boolean handleMessage(Object msg);
    }

    private final Looper looper;

    public Handler() {
        this.looper = Looper.getMainLooper();
    }

    public Handler(Looper looper) {
        this.looper = looper != null ? looper : Looper.getMainLooper();
    }

    public Handler(Looper looper, Callback callback) {
        this(looper);
    }

    public final Looper getLooper() {
        return looper;
    }

    public final boolean post(Runnable r) {
        return looper.enqueue(r, null, SystemClock.elapsedRealtime());
    }

    public final boolean postDelayed(Runnable r, long delayMillis) {
        long due = SystemClock.elapsedRealtime() + Math.max(0L, delayMillis);
        return looper.enqueue(r, null, due);
    }

    public final boolean postAtTime(Runnable r, long uptimeMillis) {
        return looper.enqueue(r, null, uptimeMillis);
    }

    public final boolean postAtTime(Runnable r, Object token, long uptimeMillis) {
        return looper.enqueue(r, token, uptimeMillis);
    }

    public final void removeCallbacks(Runnable r) {
        looper.remove(r, null);
    }

    public final void removeCallbacks(Runnable r, Object token) {
        looper.remove(r, token);
    }

    public final void removeCallbacksAndMessages(Object token) {
        looper.remove(null, token);
    }
}
