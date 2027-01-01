package app.mcpengu.extension.sbraccount;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * One shared {@code AUDIO_BECOMING_NOISY} receiver for every tab's {@code MediaHandler}.
 *
 * Samsung's MediaHandler registers a per-tab BroadcastReceiver in its constructor. Android
 * caps registered receivers per process at 1000 (ActivityManagerService throws
 * "Too many receivers, total of 1000"), so with the 99-tab limit removed the browser crashed
 * creating roughly the 930th tab. Each tab's receiver stays in this list and gets the system
 * broadcast through a single process-wide receiver instead.
 */
public final class SamsungMediaBridge {
    private static final String TAG = "app.mcpengu.sbr.Media";
    private static final String ACTION_NOISY = "android.media.AUDIO_BECOMING_NOISY";
    private static final CopyOnWriteArrayList<BroadcastReceiver> sReceivers =
            new CopyOnWriteArrayList<>();
    private static volatile boolean sHubRegistered;

    private static final BroadcastReceiver HUB = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent == null || !ACTION_NOISY.equals(intent.getAction())) return;
            for (BroadcastReceiver r : sReceivers) {
                try {
                    r.onReceive(context, intent);
                } catch (Throwable ignored) {
                }
            }
        }
    };

    private SamsungMediaBridge() {
    }

    private static Field noisyField(Object handler) throws NoSuchFieldException {
        Field f = handler.getClass().getDeclaredField("mBecomeNoisyReceive");
        f.setAccessible(true);
        return f;
    }

    private static Context contextOf(Object handler) {
        try {
            Field f = handler.getClass().getDeclaredField("mActivity");
            f.setAccessible(true);
            Object v = f.get(handler);
            if (v instanceof Context) {
                Context c = (Context) v;
                Context app = c.getApplicationContext();
                return app != null ? app : c;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** Replacement for MediaHandler.initBecomeNoisyReceiver(): list the tab's receiver here. */
    public static void registerNoisy(Object handler) {
        if (handler == null) return;
        try {
            Object v = noisyField(handler).get(handler);
            if (!(v instanceof BroadcastReceiver)) return;
            BroadcastReceiver r = (BroadcastReceiver) v;
            if (!sReceivers.contains(r)) {
                sReceivers.add(r);
            }
            ensureHubRegistered(contextOf(handler));
        } catch (Throwable t) {
            Log.w(TAG, "registerNoisy failed", t);
        }
    }

    private static void ensureHubRegistered(Context ctx) {
        if (sHubRegistered || ctx == null) return;
        synchronized (SamsungMediaBridge.class) {
            if (sHubRegistered) return;
            try {
                IntentFilter filter = new IntentFilter(ACTION_NOISY);
                filter.setPriority(999);
                Class<?> cu = Class.forName(
                        "com.sec.android.app.sbrowser.common.device.ContextUtils", false,
                        SamsungMediaBridge.class.getClassLoader());
                Method m = cu.getMethod("registerExportedBroadcastReceiver",
                        Context.class, BroadcastReceiver.class, IntentFilter.class);
                m.invoke(null, ctx, HUB, filter);
                sHubRegistered = true;
            } catch (Throwable t) {
                Log.w(TAG, "noisy hub register failed", t);
            }
        }
    }

    /**
     * Called at the start of MediaHandler.removeObservers(): unlist the tab's receiver and clear
     * the field so the stock body skips its unregisterReceiver() (the receiver was never
     * registered with the system directly).
     */
    public static void beforeRemoveObservers(Object handler) {
        if (handler == null) return;
        try {
            Field f = noisyField(handler);
            Object v = f.get(handler);
            if (v instanceof BroadcastReceiver) {
                sReceivers.remove(v);
            }
            f.set(handler, null);
        } catch (Throwable t) {
            Log.w(TAG, "beforeRemoveObservers failed", t);
        }
    }
}
