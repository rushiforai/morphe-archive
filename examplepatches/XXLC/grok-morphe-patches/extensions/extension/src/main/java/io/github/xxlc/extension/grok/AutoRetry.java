package io.github.xxlc.extension.grok;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Queues Imagine generations that failed with Grok's "too many media generations in progress"
 * error and retries them one at a time through the app's own Retry action, with growing delays.
 */
public final class AutoRetry {
    private static final String TAG = "GrokAutoRetry";
    private static final String BUSY_ERROR = ".ConcurrencyLimitException";
    private static final int MAX_ATTEMPTS = 6;
    private static final long BASE_DELAY_MS = 5_000;
    private static final long MAX_DELAY_MS = 60_000;
    private static final long GAP_MS = 3_000;
    private static final long FORGET_MS = 10 * 60_000;

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());
    /** Post id to the time (elapsedRealtime) it becomes due, in the order the failures arrived. */
    private static final LinkedHashMap<Object, Long> QUEUE = new LinkedHashMap<>();
    /** Post id to {attempts used, last failure time}; reset after FORGET_MS without a failure. */
    private static final Map<Object, long[]> ATTEMPTS = new HashMap<>();
    private static final Runnable TICK = AutoRetry::tick;

    /** Every post view model created so far; each keeps its own container, so all are tried. */
    private static final List<WeakReference<Object>> VIEW_MODELS = new ArrayList<>();
    private static String retryMethodName;
    private static boolean tickScheduled;

    private AutoRetry() {
    }

    /** Remembers a post view model whose retry method re-sends a held failed placeholder. */
    public static void attach(Object model, String methodName) {
        synchronized (AutoRetry.class) {
            Iterator<WeakReference<Object>> it = VIEW_MODELS.iterator();
            while (it.hasNext()) {
                if (it.next().get() == null) {
                    it.remove();
                }
            }
            VIEW_MODELS.add(new WeakReference<>(model));
            retryMethodName = methodName;
        }
        Log.i(TAG, "attached view model, total " + VIEW_MODELS.size());
    }

    /** Called after Grok holds a failed placeholder. Queues it when the error is the busy error. */
    public static void onHeld(Object postId, Object error) {
        try {
            if (postId == null || error == null || !error.getClass().getName().endsWith(BUSY_ERROR)) {
                return;
            }
            int attempt;
            long delay;
            synchronized (AutoRetry.class) {
                long now = SystemClock.elapsedRealtime();
                long[] state = ATTEMPTS.get(postId);
                if (state == null || now - state[1] > FORGET_MS) {
                    state = new long[] {0, now};
                    ATTEMPTS.put(postId, state);
                }
                if (state[0] >= MAX_ATTEMPTS) {
                    return; // Give up; the manual Retry button stays on the error screen.
                }
                state[0]++;
                state[1] = now;
                attempt = (int) state[0];
                delay = Math.min(BASE_DELAY_MS << (attempt - 1), MAX_DELAY_MS);
                QUEUE.put(postId, now + delay);
                scheduleTick(delay);
            }
            Log.i(TAG, "queued " + postId + " attempt " + attempt + " in " + delay + " ms");
            Notify.autoRetry(attempt, MAX_ATTEMPTS, delay / 1000);
        } catch (Throwable t) {
            Log.w(TAG, "Could not queue retry", t);
        }
    }

    // Caller holds the class lock.
    private static void scheduleTick(long delayMs) {
        if (!tickScheduled) {
            tickScheduled = true;
            HANDLER.postDelayed(TICK, delayMs);
        }
    }

    private static void tick() {
        Object postId = null;
        List<Object> models = new ArrayList<>();
        String methodName;
        synchronized (AutoRetry.class) {
            tickScheduled = false;
            long now = SystemClock.elapsedRealtime();
            long earliest = Long.MAX_VALUE;
            Iterator<Map.Entry<Object, Long>> it = QUEUE.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<Object, Long> entry = it.next();
                if (entry.getValue() <= now) {
                    postId = entry.getKey();
                    it.remove();
                    break;
                }
                earliest = Math.min(earliest, entry.getValue());
            }
            if (postId == null) {
                if (earliest != Long.MAX_VALUE) {
                    scheduleTick(earliest - now);
                }
                return;
            }
            for (WeakReference<Object> ref : VIEW_MODELS) {
                Object model = ref.get();
                if (model != null) {
                    models.add(model);
                }
            }
            methodName = retryMethodName;
            if (!QUEUE.isEmpty()) {
                scheduleTick(GAP_MS);
            }
        }
        retry(models, methodName, postId);
    }

    private static void retry(List<Object> models, String methodName, Object postId) {
        Log.i(TAG, "retrying " + postId + " on " + models.size() + " view models");
        if (methodName == null) {
            return;
        }
        // Retry reads the view model's own container and does nothing when it has no held item for
        // this post, so calling every instance is safe; only the screen that owns the item acts.
        for (Object model : models) {
            try {
                for (Method method : model.getClass().getDeclaredMethods()) {
                    Class<?>[] types = method.getParameterTypes();
                    if (method.getName().equals(methodName) && types.length == 1
                            && types[0].isInstance(postId)) {
                        method.setAccessible(true);
                        method.invoke(model, postId);
                        break;
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "Retry failed", t);
            }
        }
    }
}
