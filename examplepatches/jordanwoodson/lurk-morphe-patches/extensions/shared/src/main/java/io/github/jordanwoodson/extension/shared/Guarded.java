package io.github.jordanwoodson.extension.shared;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * For Lurk's code that the app runs on its own threads: hooks, listeners and posted tasks. Whatever goes wrong in
 * it is logged, and the app goes on as if Lurk weren't there. A device can differ in ways no test has seen
 * (issue 142), and none of Lurk's extras is worth the app.
 */
public final class Guarded {
    /** What has failed since the app started: each is written once, since a hook can run on every frame. */
    private static final Set<String> FAILED = Collections.synchronizedSet(new HashSet<>());

    private Guarded() {
    }

    /** Runs {@code action}. */
    public static void run(String what, Runnable action) {
        try {
            action.run();
        } catch (Throwable t) {
            failed(what, t);
        }
    }

    /** {@code action} for a listener, a view's queue or a thread. */
    public static Runnable task(String what, Runnable action) {
        return () -> run(what, action);
    }

    /** A handler of the main thread whose tasks can't take the app down. */
    public static Handler handler(String what) {
        return new Handler(Looper.getMainLooper()) {
            @Override
            public void dispatchMessage(Message message) {
                try {
                    super.dispatchMessage(message);
                } catch (Throwable t) {
                    failed(what, t);
                }
            }
        };
    }

    /** Writes a failure: its kind and place. Its message can hold what the viewer sees, so that is left out. */
    public static void failed(String what, Throwable failure) {
        if (!FAILED.add(what)) return;
        StackTraceElement[] trace = failure.getStackTrace();
        String place = trace.length == 0 ? "" : " at " + trace[0].getClassName() + "." + trace[0].getMethodName();
        for (StackTraceElement frame : trace) {
            // The first line of Lurk's own, below what it called.
            if (!frame.getClassName().startsWith("io.github.jordanwoodson.") || frame.getClassName().endsWith(".Guarded")) continue;
            if (frame != trace[0]) place += ", from " + frame.getFileName() + ":" + frame.getLineNumber();
            break;
        }
        Logger.w(what + " failed and was skipped: " + failure.getClass().getName() + place);
    }
}
