/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.shared;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;

import java.lang.ref.WeakReference;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;

/** Reflection helpers for Zalo's runtime: app context, signed-in account, language, coroutines. */
public final class ZaloEnv {
    private ZaloEnv() { }

    private static volatile WeakReference<Activity> topActivityRef = new WeakReference<>(null);
    private static volatile WeakReference<Activity> resumedActivityRef = new WeakReference<>(null);
    private static volatile boolean lifecycleTrackerRegistered;
    private static volatile long lastActivityPausedAtMs;

    /** Timestamp (epoch ms) of the most recent {@code onActivityPaused} observed by the tracker. */
    public static long lastActivityPausedAtMs() {
        return lastActivityPausedAtMs;
    }

    /** Ensures a lightweight Application.ActivityLifecycleCallbacks tracks the top resumed Activity. */
    public static void ensureActivityTracking(Context context) {
        if (lifecycleTrackerRegistered || context == null) return;
        Application app = context instanceof Application
            ? (Application) context
            : (context.getApplicationContext() instanceof Application
                ? (Application) context.getApplicationContext()
                : null);
        if (app == null) return;
        synchronized (ZaloEnv.class) {
            if (lifecycleTrackerRegistered) return;
            lifecycleTrackerRegistered = true;
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity a, Bundle b) { topActivityRef = new WeakReference<>(a); }
                @Override public void onActivityStarted(Activity a) { topActivityRef = new WeakReference<>(a); }
                @Override public void onActivityResumed(Activity a) {
                    topActivityRef = new WeakReference<>(a);
                    resumedActivityRef = new WeakReference<>(a);
                }
                @Override public void onActivityPaused(Activity a) {
                    lastActivityPausedAtMs = System.currentTimeMillis();
                    if (resumedActivityRef.get() == a) resumedActivityRef = new WeakReference<>(null);
                }
                @Override public void onActivityStopped(Activity a) {
                    if (resumedActivityRef.get() == a) resumedActivityRef = new WeakReference<>(null);
                }
                @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
                @Override public void onActivityDestroyed(Activity a) {
                    if (topActivityRef.get() == a) topActivityRef = new WeakReference<>(null);
                    if (resumedActivityRef.get() == a) resumedActivityRef = new WeakReference<>(null);
                }
            });
        }
    }

    /** Returns the currently resumed foreground Activity (never a stopped background Activity), or null. */
    public static Activity resumedActivity(Context fallbackContext) {
        ensureActivityTracking(fallbackContext != null ? fallbackContext : appContext(Patch.CORE));
        Activity resumed = resumedActivityRef.get();
        if (resumed != null && !resumed.isFinishing() && !resumed.isDestroyed()) {
            return resumed;
        }
        return null;
    }

    /** Returns the current foreground Activity if alive, or null. */
    public static Activity topActivity(Context fallbackContext) {
        Activity direct = activityOf(fallbackContext);
        if (direct != null && !direct.isFinishing() && !direct.isDestroyed()) return direct;
        Activity tracked = topActivityRef.get();
        if (tracked != null && !tracked.isFinishing() && !tracked.isDestroyed()) return tracked;
        Context ctx = fallbackContext != null ? fallbackContext : appContext(Patch.CORE);
        ensureActivityTracking(ctx);
        try {
            Class<?> at = ZaloReflectCache.findClass("android.app.ActivityThread");
            java.lang.reflect.Method curAt = ZaloReflectCache.findPublicMethod(at, "currentActivityThread");
            Object thread = curAt != null ? curAt.invoke(null) : null;
            if (thread != null) {
                java.lang.reflect.Field f = ZaloReflectCache.findField(at, "mActivities");
                Object map = f != null ? f.get(thread) : null;
                if (map instanceof java.util.Map) {
                    for (Object record : ((java.util.Map<?, ?>) map).values()) {
                        if (record == null) continue;
                        java.lang.reflect.Field pausedF = ZaloReflectCache.findField(record.getClass(), "paused");
                        if (pausedF != null && !pausedF.getBoolean(record)) {
                            java.lang.reflect.Field actF = ZaloReflectCache.findField(record.getClass(), "activity");
                            Object act = actF != null ? actF.get(record) : null;
                            if (act instanceof Activity) {
                                Activity a = (Activity) act;
                                if (!a.isFinishing() && !a.isDestroyed()) {
                                    topActivityRef = new WeakReference<>(a);
                                    return a;
                                }
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) { }
        return null;
    }

    public static void collectNativeFlow(Object flow) throws ReflectiveOperationException {
        Class<?> ioSchedulerCls = ZaloReflectCache.findClass("kotlinx.coroutines.scheduling.DefaultIoScheduler");
        java.lang.reflect.Field ioField = ZaloReflectCache.findPublicField(ioSchedulerCls, "c");
        if (ioField == null) {
            throw new NoSuchFieldException("DefaultIoScheduler.c");
        }
        Object ioContext = ioField.get(null);
        Class<?> scopeClass = ZaloReflectCache.findClass("kotlinx.coroutines.CoroutineScope");
        Class<?> scopeKtClass = ZaloReflectCache.findClass("kotlinx.coroutines.CoroutineScopeKt");
        if (scopeClass == null || scopeKtClass == null) {
            throw new ClassNotFoundException("kotlinx.coroutines.CoroutineScope");
        }
        Object scope = null;
        for (java.lang.reflect.Method method : scopeKtClass.getMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (java.lang.reflect.Modifier.isStatic(method.getModifiers()) && types.length == 1
                && types[0].isInstance(ioContext) && scopeClass.isAssignableFrom(method.getReturnType())) {
                scope = method.invoke(null, ioContext);
                break;
            }
        }
        Class<?> flowClass = ZaloReflectCache.findClass("kotlinx.coroutines.flow.Flow");
        Class<?> flowKtClass = ZaloReflectCache.findClass("kotlinx.coroutines.flow.FlowKt");
        Class<?> jobClass = ZaloReflectCache.findClass("kotlinx.coroutines.Job");
        if (flowClass == null || flowKtClass == null || jobClass == null) {
            throw new ClassNotFoundException("kotlinx.coroutines.flow.FlowKt");
        }
        for (java.lang.reflect.Method method : flowKtClass.getMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (scope != null && java.lang.reflect.Modifier.isStatic(method.getModifiers())
                && types.length == 2 && types[0] == flowClass && types[1] == scopeClass
                && jobClass.isAssignableFrom(method.getReturnType())) {
                method.invoke(null, flow, scope);
                return;
            }
        }
        throw new NoSuchMethodException("launchIn");
    }

    /** The signed-in Zalo uid; {@code caller} is the patch a lookup failure is logged under. */
    public static String currentAccount(Patch caller) {
        try {
            Class<?> coreUtil = ZaloReflectCache.findClass("com.zing.zalocore.CoreUtility");
            java.lang.reflect.Field field = ZaloReflectCache.findPublicField(coreUtil, "i");
            if (field == null) {
                throw new NoSuchFieldException("CoreUtility.i");
            }
            Object account = field.get(null);
            return account instanceof String ? (String) account : null;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ZaxorLog.swallowedOnce(caller, "ZaloEnv", "current account unavailable (CoreUtility.i)", failure);
            return null;
        }
    }

    /** Zalo's application context; {@code caller} is the patch a lookup failure is logged under. */
    public static Context appContext(Patch caller) {
        try {
            Class<?> mainApp = ZaloReflectCache.findClass("com.zing.zalo.MainApplication");
            java.lang.reflect.Method getter = ZaloReflectCache.findPublicMethod(mainApp, "getAppContext");
            if (getter == null) {
                throw new NoSuchMethodException("MainApplication.getAppContext");
            }
            return (Context) getter.invoke(null);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ZaxorLog.swallowedOnce(caller, "ZaloEnv", "app context unavailable (MainApplication.getAppContext)", failure);
            return null;
        }
    }

    public static Activity activityOf(Context context) {
        Context current = context;
        while (current instanceof android.content.ContextWrapper) {
            if (current instanceof Activity) return (Activity) current;
            Context base = ((android.content.ContextWrapper) current).getBaseContext();
            if (base == current) break;
            current = base;
        }
        return current instanceof Activity ? (Activity) current : null;
    }

    private static java.util.Locale primaryConfigLocale(Context context) {
        if (context == null) return null;
        try {
            android.content.res.Configuration cfg = context.getResources().getConfiguration();
            android.os.LocaleList list = cfg.getLocales();
            if (list != null && !list.isEmpty()) {
                return list.get(0);
            }
        } catch (RuntimeException ignored) { }
        return null;
    }

    public static boolean isTurkish(Context context) {
        String override = "";
        if (context != null) {
            try {
                override = app.zaxor.extension.zalo.settings.ZaxorPrefs.languageOverride(context);
            } catch (RuntimeException ignored) { }
        }
        app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(override.isEmpty() ? app.zaxor.aurora.AuroraI18n.LANG_AUTO : override);
        if (!override.isEmpty()) return app.zaxor.aurora.AuroraI18n.isTurkish(override);
        // Keep Auto mode mutually exclusive with Zalo's explicit in-app language (x8s.b).
        try {
            Class<?> langCls = ZaloReflectCache.findClass("x8s");
            java.lang.reflect.Field langField = ZaloReflectCache.findPublicField(langCls, "b");
            Object language = langField != null ? langField.get(null) : null;
            if ("vi".equals(language) || "en".equals(language)) return false;
            if ("tr".equals(language)) return true;
        } catch (ReflectiveOperationException | SecurityException ignored) { }
        java.util.Locale locale = primaryConfigLocale(context);
        if (locale != null && locale.getLanguage() != null && !locale.getLanguage().isEmpty()) {
            return "tr".equalsIgnoreCase(locale.getLanguage());
        }
        java.util.Locale fallback = java.util.Locale.getDefault();
        return fallback != null && "tr".equalsIgnoreCase(fallback.getLanguage());
    }

    /** Translates English UI labels to Turkish when Turkish mode is active for Zalo X0R. */
    public static String localizeIfTurkish(Context context, String text) {
        if (text == null || text.isEmpty()) return text;
        if (!isTurkish(context)) return text;
        return app.zaxor.aurora.AuroraI18n.translateEnToTr(text);
    }

    public static boolean isVietnamese(Patch caller, Context context) {
        if (context != null) {
            try {
                String override = app.zaxor.extension.zalo.settings.ZaxorPrefs.languageOverride(context);
                app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(
                    override.isEmpty() ? app.zaxor.aurora.AuroraI18n.LANG_AUTO : override);
                if (!override.isEmpty()) return app.zaxor.aurora.AuroraI18n.isVietnamese(override);
            } catch (RuntimeException ignored) { }
        }
        try {
            Class<?> langCls = ZaloReflectCache.findClass("x8s");
            java.lang.reflect.Field langField = ZaloReflectCache.findPublicField(langCls, "b");
            if (langField == null) {
                throw new NoSuchFieldException("x8s.b");
            }
            Object language = langField.get(null);
            if ("vi".equals(language)) return true;
            if ("en".equals(language) || "tr".equals(language)) return false;
        } catch (ReflectiveOperationException | SecurityException failure) {
            ZaxorLog.swallowedOnce(caller, "ZaloEnv", "Zalo language unavailable (x8s.b), using system locale", failure);
        }
        java.util.Locale locale = primaryConfigLocale(context);
        if (locale != null && locale.getLanguage() != null && !locale.getLanguage().isEmpty()) {
            return "vi".equalsIgnoreCase(locale.getLanguage());
        }
        java.util.Locale fallback = java.util.Locale.getDefault();
        return fallback != null && "vi".equalsIgnoreCase(fallback.getLanguage());
    }
}
