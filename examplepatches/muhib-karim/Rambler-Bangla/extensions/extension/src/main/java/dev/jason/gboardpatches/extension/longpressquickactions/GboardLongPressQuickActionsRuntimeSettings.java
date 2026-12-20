package dev.jason.gboardpatches.extension.longpressquickactions;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.util.Log;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

public final class GboardLongPressQuickActionsRuntimeSettings {
    private static final long CACHE_WINDOW_MS = 1_000L;
    private static final String TAG = "GboardPatches", LOG_PREFIX = "[gboard-long-press-quick-actions-settings-18.5.4] ";
    private static final Object SETTINGS_LOCK = new Object();
    private static final AtomicInteger FAILURE_LOG_COUNT = new AtomicInteger();
    private static volatile Snapshot cachedSnapshot, snapshotOverrideForTest;
    private static volatile Context applicationContext;

    private GboardLongPressQuickActionsRuntimeSettings() {}

    public static boolean isEnabled() { return readBool(s -> s.enabled, "failed to resolve runtime settings", false); }
    public static boolean isGlobeDragEnabled() { return readBool(s -> s.enabled && s.globeDragEnabled, "failed to resolve globe-drag runtime settings", false); }
    public static boolean isSelectAllWhenUnselectedEnabled() { return readBool(s -> s.enabled && s.selectAllWhenUnselected, "failed to resolve select-all runtime settings", false); }
    public static boolean isShortcutFirst() { return readBool(s -> s.shortcutFirst, "failed to resolve shortcut placement runtime settings", GboardLongPressShortcutPlacement.isFirst(null)); }

    private static boolean readBool(Predicate<Snapshot> reader, String err, boolean fallback) {
        try { return reader.test(snapshot()); } catch (Throwable f) { logFailure(err, f); return fallback; }
    }

    static Snapshot snapshot() {
        Snapshot ov = snapshotOverrideForTest; if (ov != null) return ov;
        long now = SystemClock.elapsedRealtime(); Snapshot c = cachedSnapshot;
        if (isFresh(c, now)) return c;
        synchronized (SETTINGS_LOCK) {
            Snapshot cur = cachedSnapshot; if (isFresh(cur, now)) return cur;
            return cachedSnapshot = loadSnapshot(cur, now);
        }
    }

    static Snapshot snapshotFromPreferences(SharedPreferences p, long loadedAtMs) {
        if (p == null) return new Snapshot(loadedAtMs, false, false, false, GboardLongPressShortcutPlacement.isFirst(null), "unavailable");
        return new Snapshot(loadedAtMs, GboardLongPressQuickActionsSettings.readEnabled(p),
                GboardLongPressQuickActionsSettings.readGlobeDragEnabled(p),
                GboardLongPressQuickActionsSettings.readSelectAllWhenUnselected(p),
                GboardLongPressShortcutPlacement.isFirst(GboardLongPressQuickActionsSettings.readShortcutPlacement(p)), "local");
    }

    static void setEnabledOverrideForTest(boolean enabled) { setOverrideForTest(enabled, true); }
    static void setOverrideForTest(boolean enabled, boolean globeDrag) { setOverrideForTest(enabled, globeDrag, false); }
    static void setOverrideForTest(boolean enabled, boolean globeDrag, boolean selectAll) {
        setOverrideForTest(enabled, globeDrag, selectAll, GboardLongPressShortcutPlacement.isFirst(null));
    }
    static void setOverrideForTest(boolean enabled, boolean globeDrag, boolean selectAll, boolean shortcutFirst) {
        snapshotOverrideForTest = new Snapshot(0L, enabled, globeDrag, selectAll, shortcutFirst, "test");
    }
    static void clearEnabledOverrideForTest() {
        snapshotOverrideForTest = null; cachedSnapshot = null; applicationContext = null; FAILURE_LOG_COUNT.set(0);
    }

    private static Snapshot loadSnapshot(Snapshot prev, long nowMs) {
        Context ctx = resolveContext();
        if (ctx != null) {
            try {
                SharedPreferences prefs = GboardPatchesSettings.preferences(ctx);
                GboardLongPressQuickActionsSettings.ensureDefault(prefs);
                return snapshotFromPreferences(prefs, nowMs);
            } catch (Throwable f) { logFailure("failed to read local settings", f); }
        }
        return prev != null
                ? new Snapshot(nowMs, prev.enabled, prev.globeDragEnabled, prev.selectAllWhenUnselected, prev.shortcutFirst, "last-known")
                : snapshotFromPreferences(null, nowMs);
    }

    private static boolean isFresh(Snapshot s, long now) { return s != null && now - s.loadedAtElapsedMs <= CACHE_WINDOW_MS; }

    private static Context resolveContext() {
        Context c = applicationContext; if (c != null) return c;
        Context r = reflectedAppContext("android.app.ActivityThread", "currentApplication");
        if (r == null) r = reflectedAppContext("android.app.AppGlobals", "getInitialApplication");
        return applicationContext = r;
    }

    private static Context reflectedAppContext(String className, String methodName) {
        try {
            Method m = GboardReflect.findMethod(GboardReflect.classOrNull(className, null), methodName);
            Object v = m == null ? null : m.invoke(null);
            if (!(v instanceof Application ctx)) return null;
            Context app = ctx.getApplicationContext();
            return app != null ? app : ctx;
        } catch (Throwable f) { logFailure("failed to resolve application context via " + className, f); return null; }
    }

    private static void logFailure(String msg, Throwable f) {
        try { if (FAILURE_LOG_COUNT.incrementAndGet() <= 6) Log.w(TAG, LOG_PREFIX + msg, f); } catch (Throwable ignored) {}
    }

    static final class Snapshot {
        final long loadedAtElapsedMs; final boolean enabled, globeDragEnabled, selectAllWhenUnselected, shortcutFirst; final String source;
        Snapshot(long loadedAtMs, boolean enabled, boolean globeDrag, boolean selectAll, boolean shortcutFirst, String source) {
            this.loadedAtElapsedMs = loadedAtMs; this.enabled = enabled; this.globeDragEnabled = globeDrag;
            this.selectAllWhenUnselected = selectAll; this.shortcutFirst = shortcutFirst; this.source = source == null ? "unknown" : source;
        }
    }
}
