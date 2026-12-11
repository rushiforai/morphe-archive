/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketWidgetController.java
// Java / Android API 26+ / Live widget refresh interval router with mutual AlarmManager/WorkManager cancellation

package app.zaxor.extension.locket;

import app.zaxor.aurora.AuroraReflectCache;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Controls Locket's home-screen widget background polling schedule across both WorkManager
 * ({@code >= 15 min}) and AlarmManager ({@code 1..14 min}), plus {@code 0 min} (Manual only).
 *
 * <p>Obfuscated scheduler class and method names are supplied at patch time via
 * {@link #configureReflection(String, String, String, String, String, String)} so changing the
 * interval in Settings reschedules immediately and cancels the opposing scheduler cleanly.
 */
@SuppressWarnings("unused")
public final class LocketWidgetController {

    public static final long STOCK_ALARM_INTERVAL_MS = 480_000L; // 8 minutes
    public static final long STOCK_WORK_INTERVAL_MIN = 15L;
    public static final int WORKMANAGER_MIN_MINUTES = 15;

    private static volatile String alarmClassName;
    private static volatile String alarmStartMethod;
    private static volatile String alarmStopMethod;
    private static volatile String workClassName;
    private static volatile String workScheduleMethod;
    private static volatile String workCancelMethod;

    private static volatile Constructor<?> cachedAlarmCtor;
    private static volatile Method cachedAlarmStart;
    private static volatile Method cachedAlarmStop;
    private static volatile Method cachedWorkSchedule;
    private static volatile Method cachedWorkCancel;

    private LocketWidgetController() {
    }

    /**
     * Registers patch-time fingerprinted scheduler classes & methods from {@code MainApplication.onCreate}.
     * Zero hardcoded obfuscated names live in the Java extension.
     */
    public static void configureReflection(
            String alarmCls,
            String alarmStart,
            String alarmStop,
            String workCls,
            String workSchedule,
            String workCancel
    ) {
        alarmClassName = alarmCls;
        alarmStartMethod = alarmStart;
        alarmStopMethod = alarmStop;
        workClassName = workCls;
        workScheduleMethod = workSchedule;
        workCancelMethod = workCancel;
        cachedAlarmCtor = null;
        cachedAlarmStart = null;
        cachedAlarmStop = null;
        cachedWorkSchedule = null;
        cachedWorkCancel = null;
        LocketPatchesLogger.debug("Widget", "Configured widget reflection: alarm=" + alarmCls
                + " (" + alarmStart + "/" + alarmStop + "), work=" + workCls
                + " (" + workSchedule + "/" + workCancel + ")");
    }

    /** Single-register overload ({@code "alarmCls|start|stop|workCls|sched|cancel"}) for {@code MainApplication.onCreate}. */
    public static void configureReflectionPacked(String spec) {
        if (spec == null) {
            return;
        }
        String[] parts = spec.split("\\|", -1);
        if (parts.length != 6) {
            return;
        }
        configureReflection(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]);
    }

    public static boolean isFeatureActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.WIDGET_CONTROL)
                && LocketPatchesSettings.isActive(LocketPatchFeature.WIDGET_CONTROL);
    }

    /** Returns {@code true} when Widget Stealth Open is live-enabled under Widget Control. */
    public static boolean isStealthOpenActive() {
        return isFeatureActive()
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.WIDGET_STEALTH_OPEN);
    }

    /**
     * Live-sanitizes {@code activity.getIntent()} when Widget Stealth Open is active so widget taps
     * open directly to the camera instead of auto-launching the Catch Up deck.
     */
    public static void sanitizeActivityWidgetIntent(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            sanitizeWidgetIntent(activity.getIntent());
        } catch (RuntimeException ignored) {
            // Safe fallback if invoked on an unattached activity.
        }
    }

    /**
     * Strips {@code ?type=catchup...} from incoming {@code locket://widget} intents and
     * {@code CameraSplashActivity} {@code launch_uri} extras when Widget Stealth Open is active.
     */
    public static void sanitizeWidgetIntent(Intent intent) {
        if (intent == null || !isStealthOpenActive()) {
            return;
        }
        try {
            Uri data = intent.getData();
            if (data != null) {
                String origUri = data.toString();
                String sanitized = sanitizeWidgetUriString(origUri);
                if (sanitized != null && !sanitized.equals(origUri)) {
                    intent.setData(Uri.parse(sanitized));
                    LocketPatchesLogger.info("Widget", "Stealth open stripped Catch Up query from widget URI");
                }
            }
            String launchUri = intent.getStringExtra("launch_uri");
            if (launchUri != null) {
                String sanitizedLaunch = sanitizeWidgetUriString(launchUri);
                if (sanitizedLaunch != null && !sanitizedLaunch.equals(launchUri)) {
                    intent.putExtra("launch_uri", sanitizedLaunch);
                    LocketPatchesLogger.info("Widget", "Stealth open stripped Catch Up query from launch_uri");
                }
            }
        } catch (RuntimeException ignored) {
            // Never crash activity startup on malformed third-party intents.
        }
    }

    /** Pure URI sanitizer shared by live hooks and unit verification. */
    public static String sanitizeWidgetUriString(String uri) {
        if (uri == null) {
            return null;
        }
        if (uri.startsWith("locket://widget") && uri.indexOf("type=catchup") >= 0) {
            return "locket://widget";
        }
        return uri;
    }

    /**
     * Pure scheduler decision helper: returns {@code null} when feature is inactive (use stock),
     * {@code Boolean.TRUE} when WorkManager ({@code >= 15 min}) should run, or
     * {@code Boolean.FALSE} when AlarmManager ({@code < 15 min}) or Manual ({@code 0}) applies.
     */
    public static Boolean shouldUseWorkManagerForMinutes(boolean active, int minutes) {
        if (!active) {
            return null;
        }
        return minutes >= WORKMANAGER_MIN_MINUTES ? Boolean.TRUE : Boolean.FALSE;
    }

    /** Called by hooked {@code com.locket.Locket.G->isWidgetWorkManagerEnabled()}. */
    public static Boolean shouldUseWorkManager() {
        if (!isFeatureActive()) {
            return null;
        }
        int minutes = LocketPatchesSettings.getOptionInt(LocketPatchOption.WIDGET_REFRESH_MINUTES);
        return shouldUseWorkManagerForMinutes(true, minutes);
    }

    /** Returns {@code true} when Widget Control is active and set to Manual only ({@code 0 min}). */
    public static boolean isManualOnly() {
        return isFeatureActive()
                && LocketPatchesSettings.getOptionInt(LocketPatchOption.WIDGET_REFRESH_MINUTES) == 0;
    }

    /** Interval in milliseconds for AlarmManager ({@code setRepeating}). */
    public static long getAlarmIntervalMs() {
        if (!isFeatureActive()) {
            return STOCK_ALARM_INTERVAL_MS;
        }
        int minutes = LocketPatchesSettings.getOptionInt(LocketPatchOption.WIDGET_REFRESH_MINUTES);
        minutes = LocketWaveVEngines.resolveLiveWidgetIntervalMinutes(
                LocketPatchesSettings.getAppContext(), minutes);
        if (minutes <= 0) {
            return STOCK_ALARM_INTERVAL_MS;
        }
        return (long) minutes * 60_000L;
    }

    /** Interval in milliseconds as 32-bit {@code int} for {@code Calendar.add(MILLISECOND, int)}. */
    public static int getAlarmIntervalMsInt() {
        long ms = getAlarmIntervalMs();
        return ms > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) ms;
    }

    /** Interval in minutes for WorkManager {@code PeriodicWorkRequest.Builder} ({@code >= 15 min}). */
    public static long getWorkManagerIntervalMinutes() {
        if (!isFeatureActive()) {
            return STOCK_WORK_INTERVAL_MIN;
        }
        int minutes = LocketPatchesSettings.getOptionInt(LocketPatchOption.WIDGET_REFRESH_MINUTES);
        minutes = LocketWaveVEngines.resolveLiveWidgetIntervalMinutes(
                LocketPatchesSettings.getAppContext(), minutes);
        return Math.max((long) WORKMANAGER_MIN_MINUTES, (long) minutes);
    }

    /**
     * Immediately applies the active interval (or restores stock scheduling when toggled OFF/Paused),
     * cancelling whichever scheduler is no longer in use so duplicate background wakeups never run.
     */
    public static void rescheduleNow(Context context) {
        if (context == null) {
            return;
        }
        LocketPatchesSettings.init(context);
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.WIDGET_CONTROL)) {
            return;
        }
        Context app = context.getApplicationContext();
        Context targetCtx = app != null ? app : context;
        try {
            if (!isFeatureActive()) {
                // Restore clean default: stop custom alarm and let stock WorkManager (15m) run.
                invokeStopAlarm(targetCtx);
                invokeScheduleWork(targetCtx);
                LocketPatchesLogger.info("Widget", "Restored stock widget scheduling");
                return;
            }
            int minutes = LocketPatchesSettings.getOptionInt(LocketPatchOption.WIDGET_REFRESH_MINUTES);
            minutes = LocketWaveVEngines.resolveLiveWidgetIntervalMinutes(targetCtx, minutes);
            if (minutes <= 0) {
                invokeStopAlarm(targetCtx);
                invokeCancelWork(targetCtx);
                LocketPatchesLogger.info("Widget", "Switched widget refresh to Manual only (alarm + work cancelled)");
            } else if (minutes < WORKMANAGER_MIN_MINUTES) {
                invokeCancelWork(targetCtx);
                invokeStartAlarm(targetCtx);
                LocketPatchesLogger.info("Widget", "Rescheduled widget AlarmManager every " + minutes + " min");
            } else {
                invokeStopAlarm(targetCtx);
                invokeScheduleWork(targetCtx);
                LocketPatchesLogger.info("Widget", "Rescheduled widget WorkManager every " + minutes + " min");
            }
        } catch (Exception ex) {
            LocketPatchesLogger.warn("Widget", "Live widget reschedule failed: " + ex.getMessage());
        }
    }

    private static Constructor<?> resolveAlarmCtor() throws Exception {
        Constructor<?> ctor = cachedAlarmCtor;
        if (ctor != null) {
            return ctor;
        }
        Class<?> cls = AuroraReflectCache.findClass(alarmClassName);
        ctor = cls != null ? AuroraReflectCache.findConstructor(cls, Context.class) : null;
        if (ctor == null) {
            throw new ClassNotFoundException("Alarm scheduler unavailable: " + alarmClassName);
        }
        cachedAlarmCtor = ctor;
        return ctor;
    }

    private static void invokeStartAlarm(Context ctx) throws Exception {
        if (alarmClassName == null || alarmStartMethod == null) {
            return;
        }
        Constructor<?> ctor = resolveAlarmCtor();
        Object helper = ctor.newInstance(ctx);
        Method start = cachedAlarmStart;
        if (start == null) {
            start = AuroraReflectCache.findMethod(ctor.getDeclaringClass(), alarmStartMethod);
            if (start == null) {
                return;
            }
            cachedAlarmStart = start;
        }
        start.invoke(helper);
    }

    private static void invokeStopAlarm(Context ctx) throws Exception {
        if (alarmClassName == null || alarmStopMethod == null) {
            return;
        }
        Constructor<?> ctor = resolveAlarmCtor();
        Object helper = ctor.newInstance(ctx);
        Method stop = cachedAlarmStop;
        if (stop == null) {
            stop = AuroraReflectCache.findMethod(ctor.getDeclaringClass(), alarmStopMethod);
            if (stop == null) {
                return;
            }
            cachedAlarmStop = stop;
        }
        stop.invoke(helper);
    }

    private static void invokeScheduleWork(Context ctx) throws Exception {
        if (workClassName == null || workScheduleMethod == null) {
            return;
        }
        Method m = cachedWorkSchedule;
        if (m == null) {
            Class<?> cls = AuroraReflectCache.findClass(workClassName);
            m = cls != null ? AuroraReflectCache.findMethod(cls, workScheduleMethod, Context.class) : null;
            if (m == null) {
                return;
            }
            cachedWorkSchedule = m;
        }
        m.invoke(null, ctx);
    }

    private static void invokeCancelWork(Context ctx) throws Exception {
        if (workClassName == null || workCancelMethod == null) {
            return;
        }
        Method m = cachedWorkCancel;
        if (m == null) {
            Class<?> cls = AuroraReflectCache.findClass(workClassName);
            m = cls != null ? AuroraReflectCache.findMethod(cls, workCancelMethod, Context.class) : null;
            if (m == null) {
                return;
            }
            cachedWorkCancel = m;
        }
        m.invoke(null, ctx);
    }
}
