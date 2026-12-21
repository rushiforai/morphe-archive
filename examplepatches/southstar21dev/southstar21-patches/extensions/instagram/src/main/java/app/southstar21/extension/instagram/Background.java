package app.southstar21.extension.instagram;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The one place the extension starts background work. Two shared pools of named daemon threads:
 * {@link #run} for short work, a few at a time, and {@link #runLong} for work that can take
 * minutes (a network call, a font download) or must never wait behind other work (a disconnect).
 * {@link #post} hands a result back to the main thread.
 * <p>
 * The static state of the patches is confined to the main thread by convention. {@link
 * #assertMain} checks it at a few entry points when asked to ({@code adb shell setprop
 * log.tag.southstar21-bg DEBUG}); it only logs, once per place, and never throws.
 */
public final class Background {
    private static final String TAG = "southstar21-bg";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService SHORT = pool(new ThreadPoolExecutor(3, 3, 30, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(), factory("southstar21-bg")));
    private static final ExecutorService LONG = pool(new ThreadPoolExecutor(0, Integer.MAX_VALUE, 30,
            TimeUnit.SECONDS, new SynchronousQueue<>(), factory("southstar21-long")));
    private static final Set<String> reported = ConcurrentHashMap.newKeySet();

    private Background() {
    }

    /** Short work, at most three at a time, in the order it was handed in. */
    public static void run(Runnable work) {
        SHORT.execute(work);
    }

    /** Work that can take long, or must start at once: it always gets a thread of its own. */
    public static void runLong(Runnable work) {
        LONG.execute(work);
    }

    /** Runs [work] on the main thread, after whatever is queued there already. */
    public static void post(Runnable work) {
        MAIN.post(work);
    }

    /** True on the main thread. */
    public static boolean onMain() {
        return Looper.myLooper() == Looper.getMainLooper();
    }

    /** Logs once for [where] if this is not the main thread. Off unless the log tag is set to DEBUG. */
    public static void assertMain(String where) {
        if (onMain() || !Log.isLoggable(TAG, Log.DEBUG)) return;
        if (reported.add(where)) Log.w(TAG, where + " ran off the main thread: " + Thread.currentThread().getName());
    }

    private static ExecutorService pool(ThreadPoolExecutor pool) {
        pool.allowCoreThreadTimeOut(true);
        return pool;
    }

    private static ThreadFactory factory(String name) {
        AtomicInteger count = new AtomicInteger();
        return r -> {
            Thread t = new Thread(r, name + "-" + count.incrementAndGet());
            t.setDaemon(true);
            return t;
        };
    }
}
