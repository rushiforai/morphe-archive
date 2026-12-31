/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.shared;

import android.app.Activity;
import app.zaxor.extension.zalo.messages.ZaloDynamicIsland;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import app.zaxor.extension.zalo.settings.SessionHealth;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.call.CallConfirmation;
import app.zaxor.extension.zalo.ui.VoiceModeAccessibility;

/** Reflection helpers for Zalo's runtime: app context, signed-in account, language, coroutines. */
public final class ZaloEnv {
    private ZaloEnv() { }

    private static volatile WeakReference<Activity> topActivityRef = new WeakReference<>(null);
    private static volatile WeakReference<Activity> resumedActivityRef = new WeakReference<>(null);
    private static volatile WeakReference<Application> trackedApplication = new WeakReference<>(null);
    private static volatile Context cachedAppContext;
    private static Application.ActivityLifecycleCallbacks tracker;
    private static volatile long lastActivityPausedAtMs;

    /** Timestamp (epoch ms) of the most recent {@code onActivityPaused} observed by the tracker. */
    public static long lastActivityPausedAtMs() {
        return lastActivityPausedAtMs;
    }

    /** Caches the Application context from early startup hooks before MainApplication.getAppContext() is ready. */
    public static void rememberAppContext(Context context) {
        if (context == null) return;
        Context app = context instanceof Application ? context : context.getApplicationContext();
        if (app != null) {
            cachedAppContext = app;
        } else if (cachedAppContext == null) {
            cachedAppContext = context;
        }
    }

    /** Ensures a lightweight Application.ActivityLifecycleCallbacks tracks the top resumed Activity. */
    public static void ensureActivityTracking(Context context) {
        if (context == null) return;
        rememberAppContext(context);
        Application app = context instanceof Application
            ? (Application) context
            : (context.getApplicationContext() instanceof Application
                ? (Application) context.getApplicationContext()
                : null);
        if (app == null || trackedApplication.get() == app) return;
        synchronized (ZaloEnv.class) {
            Application previous = trackedApplication.get();
            if (previous == app) return;
            Application.ActivityLifecycleCallbacks next = new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity a, Bundle b) { topActivityRef = new WeakReference<>(a); }
                @Override public void onActivityStarted(Activity a) { topActivityRef = new WeakReference<>(a); }
                @Override public void onActivityResumed(Activity a) {
                    topActivityRef = new WeakReference<>(a);
                    resumedActivityRef = new WeakReference<>(a);
                    SessionHealth.resumed(a);
                    VoiceModeAccessibility.attachToActivity(a);
                    CallConfirmation.attachContactsCallGuard(a);
                }
                @Override public void onActivityPaused(Activity a) {
                    lastActivityPausedAtMs = System.currentTimeMillis();
                    if (resumedActivityRef.get() == a) resumedActivityRef = new WeakReference<>(null);
                    ZaloDynamicIsland.dismissActiveCapsuleNow();
                }
                @Override public void onActivityStopped(Activity a) {
                    if (resumedActivityRef.get() == a) resumedActivityRef = new WeakReference<>(null);
                }
                @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
                @Override public void onActivityDestroyed(Activity a) {
                    if (topActivityRef.get() == a) topActivityRef = new WeakReference<>(null);
                    if (resumedActivityRef.get() == a) resumedActivityRef = new WeakReference<>(null);
                }
            };
            app.registerActivityLifecycleCallbacks(next);
            if (previous != null && tracker != null) previous.unregisterActivityLifecycleCallbacks(tracker);
            topActivityRef = new WeakReference<>(null);
            resumedActivityRef = new WeakReference<>(null);
            lastActivityPausedAtMs = 0L;
            tracker = next;
            trackedApplication = new WeakReference<>(app);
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

    /**
     * Resolves the signed-in Zalo user's real display name (never a raw numeric UID) from Zalo's
     * live {@code ContactProfile} singleton ({@code nsb.M}/{@code nsb.N} -> {@code d}) or the
     * persisted {@code CurrentUserExtendProfile} JSON ({@code x8s.R()}). Returns {@code null}
     * when unavailable or before login hydration finishes (Issue #114).
     */
    public static String currentDisplayName(Patch caller) {
        String uid = currentAccount(caller);
        try {
            Class<?> globalData = ZaloReflectCache.findClass("nsb");
            if (globalData != null) {
                for (String fieldName : new String[] { "M", "N" }) {
                    java.lang.reflect.Field profileField = ZaloReflectCache.findPublicField(globalData, fieldName);
                    if (profileField == null) continue;
                    Object profile = profileField.get(null);
                    if (profile == null) continue;
                    java.lang.reflect.Field dpnField = ZaloReflectCache.findPublicField(profile.getClass(), "d");
                    if (dpnField == null) continue;
                    Object rawName = dpnField.get(profile);
                    if (rawName instanceof String) {
                        String trimmed = ((String) rawName).trim();
                        if (!trimmed.isEmpty() && (uid == null || !trimmed.equals(uid))) {
                            // Prefer profile matching active UID when both M and N exist.
                            if ("N".equals(fieldName) && uid != null && !uid.isEmpty()) {
                                java.lang.reflect.Field uidField = ZaloReflectCache.findPublicField(profile.getClass(), "c");
                                Object profUid = uidField != null ? uidField.get(profile) : null;
                                if (profUid instanceof String && !((String) profUid).isEmpty() && !uid.equals(profUid)) {
                                    continue;
                                }
                            }
                            return trimmed;
                        }
                    }
                }
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ZaxorLog.swallowedOnce(caller, "ZaloEnv", "current profile display name unavailable (nsb.M)", failure);
        }
        try {
            Class<?> prefCls = ZaloReflectCache.findClass("x8s");
            java.lang.reflect.Method getter = ZaloReflectCache.findPublicMethod(prefCls, "R");
            if (getter != null && java.lang.reflect.Modifier.isStatic(getter.getModifiers())) {
                Object json = getter.invoke(null);
                if (json instanceof String) {
                    String parsed = extractDisplayNameFromProfileJson((String) json);
                    if (parsed != null && !parsed.isEmpty() && (uid == null || !parsed.equals(uid))) {
                        return parsed;
                    }
                }
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ZaxorLog.swallowedOnce(caller, "ZaloEnv", "extended profile display name unavailable (x8s.R)", failure);
        }
        return null;
    }

    /** Pure JSON display-name extractor for {@code CurrentUserExtendProfile} payloads (unit-testable). */
    public static String extractDisplayNameFromProfileJson(String rawJson) {
        if (rawJson == null) return null;
        String trimmed = rawJson.trim();
        if (trimmed.isEmpty() || trimmed.charAt(0) != '{') return null;
        for (String key : new String[] { "dpn", "displayName", "display_name", "zaloName", "zalo_name", "name" }) {
            String value = extractJsonStringValue(trimmed, key);
            if (value != null) {
                String clean = value.trim();
                if (!clean.isEmpty()) return clean;
            }
        }
        return null;
    }

    private static String extractJsonStringValue(String json, String key) {
        String needle = "\"" + key + "\"";
        int idx = 0;
        while ((idx = json.indexOf(needle, idx)) >= 0) {
            int pos = idx + needle.length();
            while (pos < json.length() && Character.isWhitespace(json.charAt(pos))) pos++;
            if (pos >= json.length() || json.charAt(pos) != ':') {
                idx += needle.length();
                continue;
            }
            pos++;
            while (pos < json.length() && Character.isWhitespace(json.charAt(pos))) pos++;
            if (pos >= json.length() || json.charAt(pos) != '"') {
                idx += needle.length();
                continue;
            }
            pos++;
            StringBuilder out = new StringBuilder();
            boolean escaped = false;
            while (pos < json.length()) {
                char c = json.charAt(pos++);
                if (escaped) {
                    if (c == 'u' && pos + 4 <= json.length()) {
                        try {
                            out.append((char) Integer.parseInt(json.substring(pos, pos + 4), 16));
                            pos += 4;
                        } catch (NumberFormatException ignored) {
                            out.append(c);
                        }
                    } else {
                        out.append(c);
                    }
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == '"') {
                    return out.toString();
                } else {
                    out.append(c);
                }
            }
            return null;
        }
        return null;
    }

    /** Zalo's application context; {@code caller} is the patch a lookup failure is logged under. */
    public static Context appContext(Patch caller) {
        Throwable lookupFailure = null;
        try {
            Class<?> mainApp = ZaloReflectCache.findClass("com.zing.zalo.MainApplication");
            java.lang.reflect.Method getter = ZaloReflectCache.findPublicMethod(mainApp, "getAppContext");
            if (getter == null) {
                throw new NoSuchMethodException("MainApplication.getAppContext");
            }
            Context resolved = (Context) getter.invoke(null);
            if (resolved != null) {
                cachedAppContext = resolved;
                return resolved;
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            lookupFailure = failure;
        }
        Context fallback = app.zaxor.extension.zalo.settings.ZaxorPrefs.appContext();
        if (fallback != null) {
            return fallback;
        }
        Context cached = cachedAppContext;
        if (cached != null) return cached;
        if (lookupFailure != null) {
            ZaxorLog.swallowedOnce(caller, "ZaloEnv", "app context unavailable (MainApplication.getAppContext)", lookupFailure);
        }
        return null;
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

    private static volatile long turkishCacheTsMs;
    private static volatile boolean turkishCacheVal;

    public static boolean isTurkish(Context context) {
        long now = android.os.SystemClock.uptimeMillis();
        if (now - turkishCacheTsMs < 1000L && turkishCacheTsMs != 0L) {
            return turkishCacheVal;
        }
        boolean result = resolveTurkishUncached(context);
        turkishCacheVal = result;
        turkishCacheTsMs = now;
        return result;
    }

    private static boolean resolveTurkishUncached(Context context) {
        String override = "";
        if (context != null) {
            try {
                override = app.zaxor.extension.zalo.settings.ZaxorPrefs.languageOverride(context);
            } catch (RuntimeException ignored) { }
        }
        app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(override.isEmpty() ? app.zaxor.aurora.AuroraI18n.LANG_AUTO : override);
        if (!override.isEmpty()) return app.zaxor.aurora.AuroraI18n.isTurkish(override);
        return "tr".equalsIgnoreCase(resolveAutoLanguage(context, nativeLanguageField()));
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
        return "vi".equalsIgnoreCase(resolveAutoLanguage(context, nativeLanguageField()));
    }

    private static Field nativeLanguageField() {
        return ZaloReflectCache.findPublicField(ZaloReflectCache.findClass("x8s"), "b");
    }

    // The host field is optional and obfuscated. A missing or incompatible field must not
    // prevent activity resume or notification startup; use the app configuration instead.
    static String resolveAutoLanguage(Context context, Field nativeField) {
        if (nativeField != null && Modifier.isStatic(nativeField.getModifiers())
                && nativeField.getType() == String.class) {
            try {
                String language = (String) nativeField.get(null);
                if ("vi".equals(language) || "en".equals(language) || "tr".equals(language)) {
                    return language;
                }
            } catch (ReflectiveOperationException | SecurityException | LinkageError ignored) { }
        }
        java.util.Locale locale = primaryConfigLocale(context);
        if (locale != null && !locale.getLanguage().isEmpty()) {
            return locale.getLanguage();
        }
        return java.util.Locale.getDefault().getLanguage();
    }
}
