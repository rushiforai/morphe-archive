package app.morphe.extension.chmate;

import android.os.Handler;
import android.os.Looper;
import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

/** Coalesce rapid input before running ChMate's incremental list search callback. */
public final class HomeSearchInput {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<Object, Runnable> PENDING = new WeakHashMap<>();
    private static final Map<Object, String> LATEST = new WeakHashMap<>();
    private static final Map<Object, Long> EDITED_AT = new WeakHashMap<>();

    /** Ignore a stale list-model echo while the user is editing a newer query. */
    public static boolean staleEcho(Object binding, String value) {
        String latest = LATEST.get(binding);
        Long time = EDITED_AT.get(binding);
        if (latest == null || time == null || latest.equals(value)
                || android.os.SystemClock.uptimeMillis() - time > 1500) return false;
        try {
            Object toolbar = NativeFields.find(binding.getClass(), "k").get(binding);
            return toolbar instanceof android.view.View
                    && Boolean.TRUE.equals(toolbar.getClass().getMethod("getMIsEditVisible").invoke(toolbar))
                    && ((android.view.View) toolbar).getRootView().findFocus() instanceof android.widget.EditText;
        } catch (ReflectiveOperationException unavailable) { return false; }
    }

    public static boolean defer(Object watcher, String query) {
        try {
            Object toolbarBinding = NativeFields.find(watcher.getClass(), "b").get(watcher);
            Object fragment = NativeFields.find(toolbarBinding.getClass(), "a").get(toolbarBinding);
            String screen = fragment.getClass().getName();
            if (!screen.equals("jp.syoboi.a2chMate.ui.home.HomeFragment")
                    && !screen.equals("jp.syoboi.a2chMate.ui.threadlist.ThreadListFragment")
                    && !screen.equals("jp.syoboi.a2chMate.ui.reslist.ResListFragment")
                    && !screen.equals("o.clearDefaultAccountAndReconnect")) return false;
            Runnable previous = PENDING.remove(watcher);
            if (previous != null) MAIN.removeCallbacks(previous);
            LATEST.put(toolbarBinding, query);
            EDITED_AT.put(toolbarBinding, android.os.SystemClock.uptimeMillis());
            if (query.isEmpty() || query.equals(NativeFields.find(toolbarBinding.getClass(), "c").get(toolbarBinding))) return false;
            Object callback = NativeFields.find(toolbarBinding.getClass(), "f").get(toolbarBinding);
            Object toolbar = NativeFields.find(toolbarBinding.getClass(), "k").get(toolbarBinding);
            WeakReference<Object> source = new WeakReference<>(watcher);
            WeakReference<Object> target = new WeakReference<>(fragment);
            java.lang.reflect.Method invoke = callback.getClass().getMethod("invoke", Object.class);
            invoke.setAccessible(true);
            Runnable task = () -> {
                Object current = source.get(), owner = target.get();
                if (current == null) return;
                PENDING.remove(current);
                try {
                    if (owner != null && Boolean.TRUE.equals(owner.getClass().getMethod("isResumed").invoke(owner))
                            && Boolean.TRUE.equals(toolbar.getClass().getMethod("getMIsEditVisible").invoke(toolbar)))
                        invoke.invoke(callback, query);
                } catch (ReflectiveOperationException error) {
                    android.util.Log.w("Haiagaru", "Incremental search callback unavailable", error);
                }
            };
            PENDING.put(watcher, task);
            MAIN.postDelayed(task, 100);
            return true;
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            return false;
        }
    }

    private HomeSearchInput() {}
}
