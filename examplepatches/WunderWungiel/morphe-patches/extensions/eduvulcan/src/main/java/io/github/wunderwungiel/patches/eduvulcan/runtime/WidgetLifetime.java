package io.github.wunderwungiel.patches.eduvulcan.runtime;

import android.content.BroadcastReceiver;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import java.util.IdentityHashMap;
import java.util.Map;

/** Keeps the real Messages widget receiver alive until its Flutter callbacks finish. */
public final class WidgetLifetime {
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final ThreadLocal<Refresh> dispatching = new ThreadLocal<>();
    private static final Map<Object, Refresh> callbacks = new IdentityHashMap<>();

    private WidgetLifetime() { }

    public static synchronized void begin(BroadcastReceiver receiver, Intent intent) {
        try {
            dispatching.remove();
            String action = intent.getAction();
            if (!"android.appwidget.action.APPWIDGET_UPDATE".equals(action) &&
                !"android.appwidget.action.APPWIDGET_UPDATE_OPTIONS".equals(action)) return;
            BroadcastReceiver.PendingResult result = receiver.goAsync();
            if (result == null) return;
            Refresh refresh = new Refresh(result);
            dispatching.set(refresh);
            long timeoutMs = (intent.getFlags() & Intent.FLAG_RECEIVER_FOREGROUND) != 0 ? 8000 : 30000;
            main.postDelayed(refresh.timeout, timeoutMs);
        } catch (RuntimeException ex) {
            ErrorLog.log("Cannot keep the widget receiver alive", ex);
        }
    }

    /** The native callback is constructed synchronously inside onReceive, before invoking either engine. */
    public static synchronized void track(Object callback) {
        try {
            Refresh refresh = dispatching.get();
            if (refresh == null || refresh.finished) return;
            callbacks.put(callback, refresh);
            refresh.outstanding++;
        } catch (RuntimeException ex) {
            ErrorLog.log("Cannot track the widget callback", ex);
        }
    }

    public static synchronized void endDispatch() {
        try {
            Refresh refresh = dispatching.get();
            dispatching.remove();
            if (refresh == null) return;
            refresh.dispatched = true;
            if (refresh.outstanding == 0) finish(refresh);
        } catch (RuntimeException ex) {
            ErrorLog.log("Cannot end the widget broadcast", ex);
        }
    }

    public static synchronized void complete(Object callback) {
        try {
            Refresh refresh = callbacks.remove(callback);
            if (refresh == null) return;
            refresh.outstanding--;
            if (refresh.dispatched && refresh.outstanding == 0) finish(refresh);
        } catch (RuntimeException ex) {
            ErrorLog.log("Cannot complete the widget callback", ex);
        }
    }

    private static synchronized void finish(Refresh refresh) {
        if (refresh.finished) return;
        refresh.finished = true;
        callbacks.values().removeIf(value -> value == refresh);
        main.removeCallbacks(refresh.timeout);
        refresh.result.finish();
    }

    private static final class Refresh {
        final BroadcastReceiver.PendingResult result;
        final Runnable timeout = () -> finish(this);
        int outstanding;
        boolean dispatched;
        boolean finished;

        Refresh(BroadcastReceiver.PendingResult result) {
            this.result = result;
        }
    }
}
