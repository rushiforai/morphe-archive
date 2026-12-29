package app.morphe.extension.swiftkey.mods.theme;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * Cancels slow/blocked HTTP calls for SwiftKey's online Themes Gallery index after a short timeout
 * so the stock Themes screen falls back to local themes quickly instead of spinning indefinitely.
 */
@SuppressWarnings("unused")
public final class ThemesGalleryTimeoutHook {
    private static final long TIMEOUT_MS = 3000L;

    private static final ScheduledExecutorService EXECUTOR =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "ThemesGalleryTimeout");
                t.setDaemon(true);
                return t;
            });

    private static final Map<Object, ScheduledFuture<?>> PENDING =
            Collections.synchronizedMap(new WeakHashMap<>());

    private ThemesGalleryTimeoutHook() {}

    public static void arm(Object call) {
        if (call == null) return;
        ScheduledFuture<?> prev = PENDING.remove(call);
        if (prev != null) prev.cancel(false);
        try {
            ScheduledFuture<?> future = EXECUTOR.schedule(() -> {
                PENDING.remove(call);
                try {
                    Method cancel = call.getClass().getMethod("cancel");
                    cancel.invoke(call);
                } catch (Throwable ignored) {}
            }, TIMEOUT_MS, TimeUnit.MILLISECONDS);
            PENDING.put(call, future);
        } catch (Throwable ignored) {}
    }

    public static void disarm(Object call) {
        if (call == null) return;
        ScheduledFuture<?> future = PENDING.remove(call);
        if (future != null) future.cancel(false);
    }
}
