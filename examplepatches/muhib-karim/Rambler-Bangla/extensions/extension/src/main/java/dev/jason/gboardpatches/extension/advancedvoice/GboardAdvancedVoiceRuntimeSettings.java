package dev.jason.gboardpatches.extension.advancedvoice;

import android.app.Application;
import android.content.*;
import android.util.Log;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicInteger;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

public final class GboardAdvancedVoiceRuntimeSettings {
    private static final String TAG = "GboardPatches", LOG_PREFIX = "[gboard-advanced-voice-settings] ";
    private static final Object SNAPSHOT_LOCK = new Object();
    private static final AtomicInteger FAILURE_LOG_COUNT = new AtomicInteger();
    private static volatile Snapshot cachedSnapshot;
    private static volatile Boolean enabledOverrideForTest, zhTwPunctuationEnabledOverrideForTest;
    private static volatile String backendOverrideForTest;
    private static volatile Context applicationContext;

    private GboardAdvancedVoiceRuntimeSettings() {}

    public static boolean isEnabled() {
        try { return enabledOverrideForTest != null ? enabledOverrideForTest : snapshot().enabled; }
        catch (Throwable ignored) { return false; }
    }
    public static boolean isRamblerEnabled() { return false; }
    public static GboardVoiceInputMode effectiveMode() {
        Boolean ov = enabledOverrideForTest;
        return ov != null ? (ov ? GboardVoiceInputMode.ADVANCED : GboardVoiceInputMode.STANDARD) : snapshot().effectiveMode;
    }
    public static boolean isZhTwPunctuationInterventionEnabled() {
        try { return isEnabled() && (zhTwPunctuationEnabledOverrideForTest != null ? zhTwPunctuationEnabledOverrideForTest : snapshot().zhTwPunctuationEnabled); }
        catch (Throwable ignored) { return false; }
    }

    static Snapshot snapshot() {
        if (cachedSnapshot != null) return cachedSnapshot;
        synchronized (SNAPSHOT_LOCK) {
            if (cachedSnapshot != null) return cachedSnapshot;
            Snapshot loaded = loadSnapshot();
            return loaded == null ? def("transient-defaults") : (cachedSnapshot = loaded);
        }
    }

    static Snapshot snapshotFromPreferences(SharedPreferences prefs) {
        if (prefs == null) return def("defaults");
        try {
            return new Snapshot(GboardAdvancedVoiceSettings.readEnabled(prefs), GboardAdvancedVoiceSettings.readBackend(prefs),
                    GboardAdvancedVoiceSettings.readZhTwPunctuationEnabled(prefs), "local");
        } catch (Throwable f) { logFailure("failed to parse settings", f); return def("local-error"); }
    }

    public static void setEnabledOverrideForTest(boolean v) { enabledOverrideForTest = v; }
    public static void setZhTwPunctuationEnabledOverrideForTest(boolean v) { zhTwPunctuationEnabledOverrideForTest = v; }
    public static void setBackendOverrideForTest(String b) { backendOverrideForTest = b; }
    public static void clearEnabledOverrideForTest() {
        enabledOverrideForTest = null; backendOverrideForTest = null; zhTwPunctuationEnabledOverrideForTest = null;
        cachedSnapshot = null; applicationContext = null; FAILURE_LOG_COUNT.set(0);
    }
    static void invalidateCachedSnapshot() { cachedSnapshot = null; }

    static void seedApplicationContext(Context ctx) {
        if (ctx == null) return;
        Context res = ctx;
        try { Context app = ctx.getApplicationContext(); if (app != null) res = app; } catch (Throwable ignored) {}
        if (applicationContext == res) return;
        synchronized (SNAPSHOT_LOCK) { if (applicationContext != res) { applicationContext = res; cachedSnapshot = null; } }
    }

    private static Snapshot loadSnapshot() {
        Context ctx = resolveContext();
        if (ctx == null) return null;
        try {
            SharedPreferences p = GboardPatchesSettings.preferences(ctx);
            GboardAdvancedVoiceSettings.ensureDefaults(p);
            return snapshotFromPreferences(p);
        } catch (Throwable f) { logFailure("failed to read local settings", f); return null; }
    }

    private static Snapshot def(String src) {
        return new Snapshot(GboardAdvancedVoiceSettings.DEFAULT_ENABLED, GboardAdvancedVoiceSettings.DEFAULT_BACKEND,
                GboardAdvancedVoiceSettings.DEFAULT_ZH_TW_PUNCTUATION_ENABLED, src);
    }

    private static Context resolveContext() {
        if (applicationContext != null) return applicationContext;
        Context ctx = appFrom("android.app.ActivityThread", "currentApplication");
        return applicationContext = (ctx != null ? ctx : appFrom("android.app.AppGlobals", "getInitialApplication"));
    }

    private static Context appFrom(String cls, String method) {
        try {
            Method m = GboardReflect.findMethod(GboardReflect.classOrNull(cls, null), method);
            Object v = m == null ? null : m.invoke(null);
            if (!(v instanceof Application)) return null;
            Context c = (Context) v, app = c.getApplicationContext();
            return app != null ? app : c;
        } catch (Throwable f) { logFailure("failed to resolve application context via " + cls, f); return null; }
    }

    private static void logFailure(String msg, Throwable f) {
        if (FAILURE_LOG_COUNT.getAndIncrement() < 6) try { Log.w(TAG, LOG_PREFIX + msg, f); } catch (Throwable ignored) {}
    }

    static final class Snapshot {
        final boolean enabled, zhTwPunctuationEnabled;
        final String backend, source;
        final GboardVoiceInputMode effectiveMode;
        Snapshot(boolean enabled, String backend, boolean zhTwPunctuationEnabled, String source) {
            this.enabled = enabled;
            this.backend = backend == null ? GboardAdvancedVoiceSettings.DEFAULT_BACKEND : backend;
            this.effectiveMode = enabled ? GboardVoiceInputMode.ADVANCED : GboardVoiceInputMode.STANDARD;
            this.zhTwPunctuationEnabled = zhTwPunctuationEnabled;
            this.source = source == null ? "unknown" : source;
        }
        boolean isZhTwPunctuationInterventionEnabled() { return enabled && zhTwPunctuationEnabled; }
    }
}
