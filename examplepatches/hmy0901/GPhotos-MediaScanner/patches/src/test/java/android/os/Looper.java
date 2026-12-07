package android.os;

public class Looper {
    private static Thread mainThread = null;
    private final Thread thread;

    private Looper(Thread thread) {
        this.thread = thread;
    }

    public static void setMainThreadForTest(Thread t) {
        mainThread = t;
    }

    public static Looper getMainLooper() {
        return mainThread != null ? new Looper(mainThread) : null;
    }

    public Thread getThread() {
        return thread;
    }
}
