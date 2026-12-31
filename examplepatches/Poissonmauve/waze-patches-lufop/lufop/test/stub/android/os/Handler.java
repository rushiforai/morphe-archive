package android.os;

/** Runs at once what is posted, and forgets what is postponed. */
public class Handler {
    public Handler(Looper l) {
    }

    public final boolean post(Runnable r) {
        r.run();
        return true;
    }

    public final boolean postDelayed(Runnable r, long ms) {
        return true;
    }

    public final void removeCallbacks(Runnable r) {
    }
}
