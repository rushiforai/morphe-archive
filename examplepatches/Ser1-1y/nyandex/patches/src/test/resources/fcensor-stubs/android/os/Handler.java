package android.os;

public class Handler {
    /** What the extension posted to the main thread; the tests count it instead of running it. */
    public static final java.util.List<Runnable> POSTED = new java.util.concurrent.CopyOnWriteArrayList<>();

    public Handler(Looper looper) {
    }

    public boolean post(Runnable action) {
        return POSTED.add(action);
    }
}
