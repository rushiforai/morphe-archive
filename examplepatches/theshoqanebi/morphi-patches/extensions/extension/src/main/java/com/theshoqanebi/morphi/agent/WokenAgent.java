package com.theshoqanebi.morphi.agent;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;

/** The life of the agent's own process. Everything runs on the main thread. */
final class WokenAgent {
    /** Data Explorer binds right after the activity has answered. */
    private static final long BIND_TIMEOUT_MS = 20000;

    /** Waking again replaces the binding, which looks like a short gap. */
    private static final long UNBIND_DELAY_MS = 1000;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Runnable STOP_IF_UNBOUND = WokenAgent::stopIfUnbound;

    private static boolean bound;
    private static Agent current;
    private static Agent next;

    private WokenAgent() {}

    static void start(Context context, int port, Ticket ticket)
            throws PackageManager.NameNotFoundException {
        next = new Agent(context, Settings.read(context), port, null, ticket);
        if (current == null) startNext();
        else current.stop();
        checkBinding(BIND_TIMEOUT_MS);
    }

    static void setBound(boolean value) {
        bound = value;
        if (value) MAIN.removeCallbacks(STOP_IF_UNBOUND);
        else checkBinding(UNBIND_DELAY_MS);
    }

    private static void checkBinding(long delay) {
        MAIN.removeCallbacks(STOP_IF_UNBOUND);
        if (!bound) MAIN.postDelayed(STOP_IF_UNBOUND, delay);
    }

    private static void stopIfUnbound() {
        next = null;
        if (current == null) end();
        else current.stop();
    }

    private static void startNext() {
        Agent agent = next;
        current = agent;
        next = null;
        Thread thread =
                new Thread(
                        () -> {
                            agent.run();
                            MAIN.post(WokenAgent::finished);
                        },
                        "morphi-agent");
        thread.start();
    }

    private static void finished() {
        current = null;
        if (next != null) startNext();
        else end();
    }

    private static void end() {
        // Android ends the process itself when ZArchiver is done with it.
        if (!FilesProvider.isUsed()) Process.killProcess(Process.myPid());
    }
}
