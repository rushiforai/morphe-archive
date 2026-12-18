/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import app.zaxor.aurora.AuroraHubRecovery;

/**
 * 100% clean-room KazeXor Google Maps runtime orchestrator.
 *
 * <p>Hooks cleanly into {@link Application#onCreate()} and registers standard
 * {@link Application.ActivityLifecycleCallbacks} so every KazeXor feature operates across all
 * Google Maps versions (26.44–27.x+) and Android 10–18 Beta without relying on obfuscated
 * class names.
 */
public final class MapsX0RRuntime {
    private static final String TAG_PILL = "zaxor_maps_aurora_pill";
    private static final String DEEP_LINK_SCHEME = "zaxor-maps";
    private static final String DEEP_LINK_HOST = "settings";

    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);
    private static final AtomicBoolean CRASH_RECORDER_INSTALLED = new AtomicBoolean(false);
    static final String LAST_CRASH_FILE_NAME = "maps-last-crash.txt";
    private static final int MAX_CRASH_TRACE_CHARS = 6144;
    private static final Map<Window, Boolean> OWNED_HIGH_REFRESH_WINDOWS =
            Collections.synchronizedMap(new WeakHashMap<Window, Boolean>());
    private static final Map<Window, Runnable> PENDING_REFRESH_REASSERTS =
            Collections.synchronizedMap(new WeakHashMap<Window, Runnable>());
    private static volatile Application appRef;

    private static final class Api30Display {
        static Display getDisplay(Activity activity) {
            return activity.getDisplay();
        }
    }

    private MapsX0RRuntime() {}

    /** Entry bridge invoked from Application.onCreate() by MapsPatchKernel. */
    public static void onApplicationCreate(Application app) {
        if (app == null || !INITIALIZED.compareAndSet(false, true)) return;
        appRef = app;
        installColdStartCrashRecorder(app);
        try {
            MapsApiIdentityBridge.initialize(app);
            ZaxorMapsPrefs.refresh(app);
            MapsRegionAndProxy.applyRegionOverride();
            MapsRegionAndProxy.syncJavaProxySelector();
            MapsWindowSecurity.installLifecycle(app);
            ZaxorMapsPrefs.recordHit("runtime.app_create");
            app.registerActivityLifecycleCallbacks(new LifecycleCoordinator());
            // Run non-critical disk/Binder initialization off main thread to prevent BOOT_COMPLETED ANRs.
            Thread bgInit = new Thread(() -> {
                try {
                    MapsCarHostAndEvBridge.initialize(app);
                    MapsCommunityAlertsAndOfflineEngine.refreshOfflineCacheTimestamps(app);
                    AuroraHubRecovery.registerLauncherShortcut(
                            app, "zaxor_maps_settings", "Maps Aurora", "Cài đặt Maps Aurora");
                } catch (Throwable ignored) {}
            }, "zaxor-maps-bg-init");
            bgInit.setDaemon(true);
            bgInit.start();
        } catch (Throwable ignored) {}
    }

    /**
     * Installs a chained cold-start UncaughtExceptionHandler so even early 2–3s startup crashes
     * (e.g. Android 11 Issue #118) are recorded into AuroraCrashFlightRecorder and persisted as a
     * PII-redacted trace at {@code Android/data/<pkg>/files/maps-last-crash.txt}.
     */
    public static void installColdStartCrashRecorder(final Context ctx) {
        if (ctx == null || !CRASH_RECORDER_INSTALLED.compareAndSet(false, true)) return;
        try {
            final Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
            final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
            Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
                String tName = thread != null ? thread.getName() : "unknown";
                boolean isMain = "main".equals(tName);
                try {
                    android.os.Looper mainLooper = android.os.Looper.getMainLooper();
                    if (mainLooper != null && thread != null) {
                        isMain = (thread == mainLooper.getThread());
                    }
                } catch (Throwable ignored) {}
                if (shouldContainGmsBackgroundSecurityException(tName, isMain, throwable)) {
                    // Issue #118 (Android 11 Non-Clone): stock GMS DroidGuard ("DG" HandlerThread)
                    // throws uncaught SecurityException("PackageVerificationRslt: not allowed")
                    // 2-3s after launch on re-signed APKs. Contain it on the background thread so
                    // Google Maps UI/navigation never crashes.
                    try {
                        app.zaxor.aurora.AuroraCrashFlightRecorder.recordFaultEvent(
                                appCtx, "Maps Aurora", tName + " [contained-gms]", throwable);
                    } catch (Throwable ignored) {}
                    return;
                }
                try {
                    recordUncaughtCrash(appCtx, tName, throwable);
                } catch (Throwable ignored) {}
                if (previous != null) {
                    previous.uncaughtException(thread, throwable);
                }
            });
        } catch (Throwable ignored) {}
    }

    /**
     * Returns true when a background GMS / DroidGuard thread throws a signature-verification
     * {@link SecurityException} (e.g. {@code PackageVerificationRslt: not allowed} on Non-Clone
     * re-signed Maps, Issue #118) that can be safely contained without killing the app process.
     */
    static boolean shouldContainGmsBackgroundSecurityException(
            String threadName, boolean isMainThread, Throwable throwable) {
        if (isMainThread || throwable == null) return false;
        Throwable cur = throwable;
        for (int depth = 0; cur != null && depth < 6; depth++) {
            if (cur instanceof SecurityException) {
                String msg = cur.getMessage();
                if (msg != null && (msg.contains("PackageVerificationRslt")
                        || msg.contains("Unknown calling package name")
                        || msg.contains("not allowed: pkg=")
                        || msg.contains("Calling uid")
                        || msg.contains("does not belong to")
                        || msg.contains("locationsharing")
                        || msg.contains("people.service"))) {
                    return true;
                }
            }
            cur = cur.getCause();
        }
        return false;
    }

    static String formatRedactedCrashTrace(String threadName, Throwable throwable) {
        StringBuilder sb = new StringBuilder();
        sb.append("Maps Aurora Cold-Start Crash Trace\n");
        sb.append("Android API: ").append(Build.VERSION.SDK_INT).append('\n');
        sb.append("Thread: ").append(threadName != null ? threadName : "unknown").append('\n');
        if (throwable != null) {
            java.io.StringWriter sw = new java.io.StringWriter();
            java.io.PrintWriter pw = new java.io.PrintWriter(sw);
            throwable.printStackTrace(pw);
            pw.flush();
            sb.append(sw.toString());
        } else {
            sb.append("(null throwable)\n");
        }
        String redacted = app.zaxor.aurora.AuroraRedactor.redact(sb.toString());
        if (redacted.length() > MAX_CRASH_TRACE_CHARS) {
            return redacted.substring(0, MAX_CRASH_TRACE_CHARS) + "\n...[truncated]";
        }
        return redacted;
    }

    static void recordUncaughtCrash(Context ctx, String threadName, Throwable throwable) {
        String safeThread = threadName != null && !threadName.isEmpty() ? threadName : "unknown";
        try {
            app.zaxor.aurora.AuroraCrashFlightRecorder.recordFaultEvent(ctx, "Maps Aurora", safeThread, throwable);
        } catch (Throwable ignored) {}
        if (ctx == null) return;
        try {
            String payload = formatRedactedCrashTrace(safeThread, throwable);
            java.io.File dir = ctx.getExternalFilesDir(null);
            if (dir == null) dir = ctx.getFilesDir();
            if (dir != null) {
                java.io.File out = new java.io.File(dir, LAST_CRASH_FILE_NAME);
                try (java.io.FileOutputStream fos = new java.io.FileOutputStream(out, false)) {
                    fos.write(payload.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                    fos.flush();
                }
            }
        } catch (Throwable ignored) {}
    }

    /** Resolves the installed MicroG-RE / Morphe GmsCore package name when MicroG bridge is patched. */
    public static String resolveInstalledMicrogPackage(Context ctx) {
        if (ctx == null) return null;
        PackageManager pm = ctx.getPackageManager();
        if (pm == null) return null;
        String[] candidates = {"app.revanced.android.gms", "app.morphe.android.gms"};
        for (String pkg : candidates) {
            try {
                pm.getPackageInfo(pkg, 0);
                return pkg;
            } catch (Throwable ignored) {}
        }
        return null;
    }

    /** Returns true when installed MicroG-RE / Morphe GmsCore lacks Android Location permission. */
    public static boolean isMicrogMissingLocationPermission(Context ctx) {
        if (ctx == null || !ZaxorMapsPrefs.microgCleanRoomPatched()) return false;
        String gmsPkg = resolveInstalledMicrogPackage(ctx);
        if (gmsPkg == null) return false;
        PackageManager pm = ctx.getPackageManager();
        if (pm == null) return false;
        try {
            int fine = pm.checkPermission(android.Manifest.permission.ACCESS_FINE_LOCATION, gmsPkg);
            int coarse = pm.checkPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION, gmsPkg);
            return fine != PackageManager.PERMISSION_GRANTED && coarse != PackageManager.PERMISSION_GRANTED;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Opens Android App Info for installed MicroG-RE so users can grant Location in 1 tap. */
    public static void openMicrogPermissionSettings(Context ctx) {
        if (ctx == null) return;
        String gmsPkg = resolveInstalledMicrogPackage(ctx);
        if (gmsPkg == null) gmsPkg = "app.revanced.android.gms";
        try {
            Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + gmsPkg));
            if (!(ctx instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            ctx.startActivity(intent);
            ZaxorMapsPrefs.recordHit("microg.loc_settings_opened");
        } catch (Throwable ignored) {}
    }

    /** Optional patch-injected default setter (language / config). */
    public static void applyDefault(Context ctx, String key, String value) {
        if (ctx == null || key == null || value == null) return;
        try {
            if ("maps_language".equals(key)) {
                if (!app.zaxor.aurora.AuroraConfig.hasLanguageModeStored(ctx)) {
                    MapsI18n.setLanguageMode(ctx, value);
                    app.zaxor.aurora.AuroraConfig.setLanguageMode(ctx, value);
                }
            }
        } catch (Throwable ignored) {}
    }

    /** Opens the clean-room Aurora X0R v5.1 Settings Hub Activity. */
    public static void openSettingsHub(Context ctx) {
        if (ctx == null) return;
        try {
            Intent intent = new Intent(ctx, MapsX0RSettingsActivity.class);
            if (!(ctx instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            ctx.startActivity(intent);
        } catch (Throwable ignored) {}
    }

    // -------------------------------------------------------------------------
    // Clean-Room Android SDK Static Hook Bridges (Zero Hardcoded Obfuscation)
    // -------------------------------------------------------------------------

    /** Bridges View.performHapticFeedback(int) / (int, int) calls. */
    public static boolean allowHapticFeedback() {
        if (!ZaxorMapsPrefs.disableHapticsPatched() || ZaxorMapsPrefs.isMasterPaused()) return true;
        if (ZaxorMapsPrefs.DISABLE_HAPTICS) {
            ZaxorMapsPrefs.recordHit("haptics.blocked");
            return false;
        }
        return true;
    }

    /** Bridges Activity.enterPictureInPictureMode calls. */
    public static boolean allowEnterPictureInPicture() {
        return MapsPictureInPicture.autoEnter(true);
    }

    /** Bridges Activity.onNewIntent(Intent) on MapsActivity before Maps consumes warm deep links. */
    public static void interceptNewIntent(Activity activity, Intent intent) {
        if (activity == null || intent == null) return;
        try {
            ZaxorMapsPrefs.refresh(activity);
            if (!(activity instanceof MapsX0RSettingsActivity || activity instanceof MapsOledPowerSaverActivity)) {
                MapsExternalLinks.rewriteNewIntent(activity, intent);
                MapsShortLinkExpander.maybeExpandNewIntent(activity, intent);
                if (AuroraHubRecovery.consumeOpenHubTrigger(intent, DEEP_LINK_SCHEME, DEEP_LINK_HOST)) {
                    if (!MapsAppLock.isLockedOrUnauthenticated(activity)) {
                        openSettingsHub(activity);
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    /** Bridges Activity.onBackPressed() for Double-Back-to-Exit on MapsActivity. */
    public static boolean shouldConsumeBackPress(Activity activity) {
        if (activity == null) return false;
        return MapsDoubleBackExit.shouldBlockExit(activity);
    }

    /** Post-super SurveyActivity dismissal bridge when Disable Survey Prompts is active. */
    public static boolean interceptSurveyActivity(Activity activity) {
        if (activity == null) return false;
        try {
            ZaxorMapsPrefs.refresh(activity);
            if (!ZaxorMapsPrefs.disableSurveysPatched()
                    || ZaxorMapsPrefs.isMasterPaused()
                    || !ZaxorMapsPrefs.DISABLE_SURVEYS) {
                return false;
            }
            String cls = activity.getClass().getName();
            if ("com.google.android.libraries.surveys.internal.view.SurveyActivity".equals(cls)
                    || cls.endsWith(".surveys.internal.view.SurveyActivity")) {
                activity.finish();
                ZaxorMapsPrefs.recordHit("survey.dismissed");
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static void onSurveyActivityCreated(Activity activity) {
        interceptSurveyActivity(activity);
    }

    /** Bridges LocationManager.getLastKnownLocation(String) for Virtual GPS Shield & Provider Switcher. */
    public static Location interceptLastKnownLocation(LocationManager lm, String provider) {
        String resolved = MapsDeepPrivacyAndLocationEngine.resolveLocationProvider(provider);
        return MapsVirtualLocation.getLastKnownLocation(lm, resolved);
    }

    /** Bridges LocationManager.requestLocationUpdates(String, long, float, LocationListener). */
    public static void interceptRequestLocationUpdates(
            LocationManager lm, String provider, long minTimeMs, float minDistanceM,
            android.location.LocationListener listener) {
        if (lm == null || listener == null) return;
        String resolved = MapsDeepPrivacyAndLocationEngine.resolveLocationProvider(provider);
        long effTimeMs = minTimeMs;
        float effDistM = minDistanceM;
        if (!ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.permissionPriorityPatched()
                && ZaxorMapsPrefs.POSITION_PRIORITY_MODE != MapsUniversalMediaAndAccountEngine.PRIORITY_AUTO) {
            effTimeMs = MapsUniversalMediaAndAccountEngine.resolveUpdateIntervalMs(ZaxorMapsPrefs.POSITION_PRIORITY_MODE);
            effDistM = MapsUniversalMediaAndAccountEngine.resolveMinDistanceM(ZaxorMapsPrefs.POSITION_PRIORITY_MODE);
            ZaxorMapsPrefs.recordHit("location.position_priority");
        } else if (!ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.bydAutomotivePatched()
                && ZaxorMapsPrefs.BYD_GPS_ANTI_FLICKER) {
            effTimeMs = Math.max(effTimeMs, ZaxorMapsPrefs.BYD_GPS_INTERVAL_MS);
        }
        android.location.LocationListener effective = MapsBydAutomotiveEngine.wrapLocationListener(
                MapsVirtualLocation.wrapListener(listener));
        try {
            lm.requestLocationUpdates(resolved, effTimeMs, effDistM, effective);
        } catch (IllegalArgumentException | SecurityException fallbackErr) {
            if (provider != null && !provider.equals(resolved)) {
                lm.requestLocationUpdates(provider, effTimeMs, effDistM, effective);
            } else {
                throw fallbackErr;
            }
        }
    }

    /** Bridges LocationManager.requestLocationUpdates(String, long, float, LocationListener, Looper). */
    public static void interceptRequestLocationUpdatesLooper(
            LocationManager lm, String provider, long minTimeMs, float minDistanceM,
            android.location.LocationListener listener, android.os.Looper looper) {
        if (lm == null || listener == null) return;
        String resolved = MapsDeepPrivacyAndLocationEngine.resolveLocationProvider(provider);
        long effTimeMs = minTimeMs;
        float effDistM = minDistanceM;
        if (!ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.permissionPriorityPatched()
                && ZaxorMapsPrefs.POSITION_PRIORITY_MODE != MapsUniversalMediaAndAccountEngine.PRIORITY_AUTO) {
            effTimeMs = MapsUniversalMediaAndAccountEngine.resolveUpdateIntervalMs(ZaxorMapsPrefs.POSITION_PRIORITY_MODE);
            effDistM = MapsUniversalMediaAndAccountEngine.resolveMinDistanceM(ZaxorMapsPrefs.POSITION_PRIORITY_MODE);
            ZaxorMapsPrefs.recordHit("location.position_priority");
        } else if (!ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.bydAutomotivePatched()
                && ZaxorMapsPrefs.BYD_GPS_ANTI_FLICKER) {
            effTimeMs = Math.max(effTimeMs, ZaxorMapsPrefs.BYD_GPS_INTERVAL_MS);
        }
        android.location.LocationListener effective = MapsBydAutomotiveEngine.wrapLocationListener(
                MapsVirtualLocation.wrapListener(listener));
        try {
            lm.requestLocationUpdates(resolved, effTimeMs, effDistM, effective, looper);
        } catch (IllegalArgumentException | SecurityException fallbackErr) {
            if (provider != null && !provider.equals(resolved)) {
                lm.requestLocationUpdates(provider, effTimeMs, effDistM, effective, looper);
            } else {
                throw fallbackErr;
            }
        }
    }

    /** Bridges LocationManager.removeUpdates(LocationListener) so wrapped listeners detach cleanly. */
    public static void interceptRemoveUpdates(LocationManager lm, android.location.LocationListener listener) {
        if (lm == null || listener == null) return;
        android.location.LocationListener target = MapsVirtualLocation.unwrapListener(listener);
        lm.removeUpdates(target);
        if (target != listener) {
            try {
                lm.removeUpdates(listener);
            } catch (Throwable ignored) {}
        }
    }

    /** Bridges LocationManager.isProviderEnabled(String) for Hardware GPS-Only / Network-Only mode. */
    public static boolean interceptIsProviderEnabled(LocationManager lm, String provider) {
        if (lm == null || provider == null) return false;
        if (!MapsDeepPrivacyAndLocationEngine.isProviderAllowed(provider)) {
            return false;
        }
        return lm.isProviderEnabled(provider);
    }

    /** Bridges Intent.putExtra(String, CharSequence/String) to sanitize shared Maps URLs. */
    public static String interceptSharedText(String extraKey, String value) {
        if (value == null || !Intent.EXTRA_TEXT.equals(extraKey)) return value;
        try {
            if (!ZaxorMapsPrefs.cleanSharePatched() || ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.CLEAN_SHARE) {
                return value;
            }
            String cleaned = MapsCleanShare.cleanText(value);
            if (!value.equals(cleaned)) {
                ZaxorMapsPrefs.recordHit("clean_share.sanitized");
            }
            return cleaned;
        } catch (Throwable ignored) {
            return value;
        }
    }

    /** Bridges View.performHapticFeedback(int) calls with exact DEX signature match. */
    public static boolean interceptPerformHapticFeedback(View view, int feedbackConstant) {
        if (view == null) return false;
        if (!allowHapticFeedback()) return false;
        return view.performHapticFeedback(feedbackConstant);
    }

    /** Bridges View.performHapticFeedback(int, int) calls with exact DEX signature match. */
    public static boolean interceptPerformHapticFeedback2(View view, int feedbackConstant, int flags) {
        if (view == null) return false;
        if (!allowHapticFeedback()) return false;
        return view.performHapticFeedback(feedbackConstant, flags);
    }

    /** Bridges Activity.enterPictureInPictureMode() calls. */
    @SuppressWarnings("deprecation")
    public static void interceptEnterPip(Activity activity) {
        if (activity == null) return;
        if (!MapsPictureInPicture.autoEnter(true)) {
            ZaxorMapsPrefs.recordHit("pip.blocked");
            return;
        }
        activity.enterPictureInPictureMode();
    }

    /** Bridges Activity.enterPictureInPictureMode(PictureInPictureParams) calls. */
    public static boolean interceptEnterPipParams(Activity activity, android.app.PictureInPictureParams params) {
        if (activity == null) return false;
        if (!MapsPictureInPicture.autoEnter(true)) {
            ZaxorMapsPrefs.recordHit("pip.blocked");
            return false;
        }
        return activity.enterPictureInPictureMode(params);
    }

    /** Bridges Intent.putExtra(String, String) to sanitize shared Maps URLs safely. */
    public static Intent interceptIntentPutExtraString(Intent intent, String key, String value) {
        if (intent == null) return null;
        return intent.putExtra(key, interceptSharedText(key, value));
    }

    /** Bridges Intent.putExtra(String, CharSequence) to sanitize shared Maps URLs safely. */
    public static Intent interceptIntentPutExtraCharSequence(Intent intent, String key, CharSequence value) {
        if (intent == null) return null;
        if (value == null || !Intent.EXTRA_TEXT.equals(key)) {
            return intent.putExtra(key, value);
        }
        try {
            String raw = value.toString();
            String cleaned = interceptSharedText(key, raw);
            return raw.equals(cleaned) ? intent.putExtra(key, value) : intent.putExtra(key, (CharSequence) cleaned);
        } catch (Throwable ignored) {
            return intent.putExtra(key, value);
        }
    }

    /** Bridges PackageManager.getInstallerPackageName(String) for Play Store installer spoof. */
    public static String interceptInstallerPackageName(PackageManager pm, String pkg) {
        return MapsInstallerSpoof.getInstallerPackageName(pm, pkg);
    }

    /** Bridges PackageManager.getInstallSourceInfo(String) (API 30+) with exact return type. */
    @android.annotation.TargetApi(30)
    public static android.content.pm.InstallSourceInfo interceptInstallSourceInfo(PackageManager pm, String pkg)
            throws PackageManager.NameNotFoundException {
        return MapsInstallerSpoof.getInstallSourceInfo(pm, pkg);
    }

    /** Requests highest display refresh rate (120Hz/144Hz) on supported windows without private APIs. */
    public static void applyHighRefreshRate(Activity activity) {
        if (activity == null) return;
        try {
            Window w = activity.getWindow();
            if (w == null) return;
            cancelPendingRefreshReassert(w);
            if (!ZaxorMapsPrefs.highRefreshPatched() || ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.HIGH_REFRESH) {
                if (Boolean.TRUE.equals(OWNED_HIGH_REFRESH_WINDOWS.remove(w))) {
                    WindowManager.LayoutParams lp = w.getAttributes();
                    if (lp != null && (lp.preferredDisplayModeId != 0 || lp.preferredRefreshRate != 0f)) {
                        lp.preferredDisplayModeId = 0;
                        lp.preferredRefreshRate = 0f;
                        w.setAttributes(lp);
                    }
                }
                return;
            }
            if (MapsWaveVController.isThermalCapActive(activity)) {
                return;
            }
            applyHighRefreshOnce(activity, w);
            scheduleRefreshReassert(activity, w);
        } catch (Throwable ignored) {}
    }

    private static void applyHighRefreshOnce(Activity activity, Window w) {
        if (activity == null || w == null || MapsWaveVController.isThermalCapActive(activity)) return;
        Display display = resolveDisplayCompat(activity);
        if (display == null) return;
        Display.Mode[] modes = display.getSupportedModes();
        if (modes == null || modes.length == 0) return;
        Display.Mode cur = display.getMode();
        if (cur == null) return;
        Display.Mode best = cur;
        for (Display.Mode m : modes) {
            if (m.getPhysicalWidth() == cur.getPhysicalWidth()
                    && m.getPhysicalHeight() == cur.getPhysicalHeight()
                    && m.getRefreshRate() > best.getRefreshRate()) {
                best = m;
            }
        }
        WindowManager.LayoutParams lp = w.getAttributes();
        if (lp == null) return;
        if (needsHighRefreshApply(lp.preferredDisplayModeId, lp.preferredRefreshRate, best.getModeId(), best.getRefreshRate())) {
            lp.preferredDisplayModeId = best.getModeId();
            lp.preferredRefreshRate = best.getRefreshRate();
            w.setAttributes(lp);
            OWNED_HIGH_REFRESH_WINDOWS.put(w, Boolean.TRUE);
            ZaxorMapsPrefs.recordHit("display.high_refresh");
        } else {
            OWNED_HIGH_REFRESH_WINDOWS.put(w, Boolean.TRUE);
        }
    }

    static boolean needsHighRefreshApply(int currentModeId, float currentPrefHz, int targetModeId, float targetHz) {
        if (targetModeId <= 0 || targetHz <= 0f) return false;
        return currentModeId != targetModeId || Math.abs(currentPrefHz - targetHz) > 0.5f;
    }

    @SuppressWarnings("deprecation")
    private static Display resolveDisplayCompat(Activity activity) {
        if (Build.VERSION.SDK_INT >= 30) {
            Display d = Api30Display.getDisplay(activity);
            if (d != null) return d;
        }
        WindowManager wm = activity.getWindowManager();
        return wm != null ? wm.getDefaultDisplay() : null;
    }

    private static void scheduleRefreshReassert(Activity activity, Window window) {
        View decor = window.getDecorView();
        if (decor == null) return;
        final WeakReference<Activity> ref = new WeakReference<>(activity);
        Runnable task = () -> {
            Activity a = ref.get();
            if (a == null || a.isFinishing() || a.isDestroyed()) return;
            if (!ZaxorMapsPrefs.highRefreshPatched() || ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.HIGH_REFRESH) {
                return;
            }
            Window win = a.getWindow();
            if (win != null) {
                try {
                    applyHighRefreshOnce(a, win);
                } catch (Throwable ignored) {}
            }
        };
        PENDING_REFRESH_REASSERTS.put(window, task);
        decor.postDelayed(task, 900L);
        decor.postDelayed(task, 2200L);
    }

    private static void cancelPendingRefreshReassert(Window window) {
        Runnable prev = PENDING_REFRESH_REASSERTS.remove(window);
        if (prev != null) {
            View decor = window.getDecorView();
            if (decor != null) decor.removeCallbacks(prev);
        }
    }

    private static void handleDeepLinkIfPresent(Activity activity) {
        if (activity == null || activity instanceof MapsX0RSettingsActivity) return;
        try {
            Intent intent = activity.getIntent();
            if (intent == null) return;
            if (AuroraHubRecovery.consumeOpenHubTrigger(
                    intent, DEEP_LINK_SCHEME, DEEP_LINK_HOST)) {
                if (!MapsAppLock.isLockedOrUnauthenticated(activity)) {
                    openSettingsHub(activity);
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void maybeShowFirstHubDiscoveryHint(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        if (!ZaxorMapsPrefs.auroraHubPatched() || ZaxorMapsPrefs.FLOATING_PILL) return;
        try {
            android.content.SharedPreferences prefs = activity.getApplicationContext()
                    .getSharedPreferences("zaxor_maps_runtime_hints", Context.MODE_PRIVATE);
            if (prefs.getBoolean("maps_first_hub_hint_v1", false)) return;
            prefs.edit().putBoolean("maps_first_hub_hint_v1", true).apply();
            String lang = MapsI18n.getLanguageMode(activity);
            boolean vi = "vi".equalsIgnoreCase(lang)
                    || ("auto".equalsIgnoreCase(lang)
                    && "vi".equalsIgnoreCase(java.util.Locale.getDefault().getLanguage()));
            String msg = vi
                    ? "Maps Aurora đã bật! Nhấn giữ icon app → 'Maps X0R Settings' để mở cài đặt."
                    : "Maps Aurora active! Long-press app icon → 'Maps X0R Settings' to open Hub.";
            android.widget.Toast.makeText(activity, msg, android.widget.Toast.LENGTH_LONG).show();
        } catch (Throwable ignored) {}
    }

    private static boolean hasVisibleSettingsHeader(View root, int depth, int maxY) {
        if (root == null || depth > 14 || root.getVisibility() != View.VISIBLE) return false;
        if (root instanceof android.widget.TextView) {
            CharSequence cs = ((android.widget.TextView) root).getText();
            if (cs != null) {
                String t = cs.toString().trim();
                if ("Settings".equalsIgnoreCase(t)
                        || "Cài đặt".equalsIgnoreCase(t)
                        || "Nastavení".equalsIgnoreCase(t)
                        || "Preferences".equalsIgnoreCase(t)
                        || "Navigation settings".equalsIgnoreCase(t)) {
                    int[] loc = new int[2];
                    root.getLocationOnScreen(loc);
                    if (loc[1] >= 0 && loc[1] <= maxY) return true;
                }
            }
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (hasVisibleSettingsHeader(vg.getChildAt(i), depth + 1, maxY)) return true;
            }
        }
        return false;
    }

    private static final int TAG_SETTINGS_WATCHER_KEY = 0x5A584D50;

    private static void installSettingsFragmentWatcher(final Activity activity) {
        if (activity == null || activity instanceof MapsX0RSettingsActivity || activity instanceof MapsOledPowerSaverActivity) return;
        Window w = activity.getWindow();
        final View decor = w != null ? w.getDecorView() : null;
        if (decor == null || Boolean.TRUE.equals(decor.getTag(TAG_SETTINGS_WATCHER_KEY))) return;
        decor.setTag(TAG_SETTINGS_WATCHER_KEY, Boolean.TRUE);
        final long[] lastCheckMs = new long[] { 0L };
        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        decor.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            long now = android.os.SystemClock.uptimeMillis();
            if (now - lastCheckMs[0] < 450L) return;
            lastCheckMs[0] = now;
            Activity act = actRef.get();
            if (act == null || act.isFinishing() || act.isDestroyed()) return;
            syncExclusiveSettingsEntry(act);
        });
    }

    private static void syncExclusiveSettingsEntry(final Activity activity) {
        if (activity == null || activity instanceof MapsX0RSettingsActivity || activity instanceof MapsOledPowerSaverActivity) return;
        if (!ZaxorMapsPrefs.auroraHubPatched()) return;
        try {
            boolean isSettings = app.zaxor.aurora.AuroraExclusiveSettingsEntry.isLikelySettingsScreen(
                    activity, "settings", "preference");
            if (!isSettings && activity.getWindow() != null) {
                int maxY = Math.round(200f * activity.getResources().getDisplayMetrics().density);
                isSettings = hasVisibleSettingsHeader(activity.getWindow().getDecorView(), 0, maxY);
            }
            if (isSettings) {
                String lang = MapsI18n.getLanguageMode(activity);
                boolean vi = "vi".equalsIgnoreCase(lang)
                        || ("auto".equalsIgnoreCase(lang)
                        && "vi".equalsIgnoreCase(java.util.Locale.getDefault().getLanguage()));
                int[] counts = ZaxorMapsPrefs.countActiveAndPatched();
                String sub = app.zaxor.aurora.AuroraExclusiveSettingsEntry.formatLiveSubtitle(
                        vi, counts[0], ZaxorMapsPrefs.MASTER_PAUSED);
                app.zaxor.aurora.AuroraExclusiveSettingsEntry.EntrySpec spec =
                        new app.zaxor.aurora.AuroraExclusiveSettingsEntry.EntrySpec(
                                "Maps X0R",
                                sub,
                                "APEX",
                                Color.parseColor("#14B8A6"),
                                Color.parseColor("#2563EB"),
                                ZaxorMapsPrefs.MASTER_PAUSED,
                                () -> openSettingsHub(activity)
                        );
                app.zaxor.aurora.AuroraExclusiveSettingsEntry.attachToSettingsActivity(activity, spec);
            } else {
                app.zaxor.aurora.AuroraExclusiveSettingsEntry.detachFromActivity(activity);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void attachFloatingPill(final Activity activity) {
        if (activity == null || activity instanceof MapsX0RSettingsActivity || activity instanceof MapsOledPowerSaverActivity) return;
        if (!MapsWindowSecurity.isMainMapsActivity(activity)) return;
        if (!ZaxorMapsPrefs.auroraHubPatched() || !ZaxorMapsPrefs.floatingPillPatched()) return;
        try {
            Window w = activity.getWindow();
            if (w == null) return;
            View rawDecor = w.getDecorView();
            if (!(rawDecor instanceof ViewGroup)) return;
            ViewGroup decor = (ViewGroup) rawDecor;
            View existing = decor.findViewWithTag(TAG_PILL);
            if (!ZaxorMapsPrefs.FLOATING_PILL || MapsAppLock.isLockedOrUnauthenticated(activity)) {
                if (existing != null) decor.removeView(existing);
                return;
            }
            if (existing != null) return;

            final float d = activity.getResources().getDisplayMetrics().density;
            TextView pill = new TextView(activity);
            pill.setTag(TAG_PILL);
            pill.setText("Hub");
            pill.setTextColor(Color.WHITE);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            pill.setTypeface(Typeface.DEFAULT_BOLD);
            pill.setGravity(Gravity.CENTER);
            pill.setContentDescription("Maps Aurora Control Hub");
            pill.setPadding(Math.round(10 * d), Math.round(6 * d), Math.round(10 * d), Math.round(6 * d));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xD80F172A);
            bg.setCornerRadius(18 * d);
            bg.setStroke(Math.max(1, Math.round(1.2f * d)), 0xCC14B8A6);
            pill.setBackground(bg);
            pill.setElevation(8 * d);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.END);
            // Position cleanly below Google Maps' Map Layers button (both Home & Search layouts).
            lp.topMargin = Math.round(205 * d);
            lp.rightMargin = Math.round(12 * d);

            final float[] dragState = new float[4]; // downX, downY, startTx, startTy
            final boolean[] moved = {false};
            final boolean[] longPressed = {false};
            final float touchSlop = 8f * d;
            final android.os.Handler holdHandler = new android.os.Handler(android.os.Looper.getMainLooper());
            final Runnable longPressTask = () -> {
                if (!moved[0]) {
                    longPressed[0] = true;
                    showQuickCockpitSheet(activity);
                }
            };
            pill.setOnTouchListener((v, ev) -> {
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        dragState[0] = ev.getRawX();
                        dragState[1] = ev.getRawY();
                        dragState[2] = v.getTranslationX();
                        dragState[3] = v.getTranslationY();
                        moved[0] = false;
                        longPressed[0] = false;
                        holdHandler.removeCallbacks(longPressTask);
                        holdHandler.postDelayed(longPressTask, 420L);
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx = ev.getRawX() - dragState[0];
                        float dy = ev.getRawY() - dragState[1];
                        if (Math.abs(dx) > touchSlop || Math.abs(dy) > touchSlop) {
                            moved[0] = true;
                            holdHandler.removeCallbacks(longPressTask);
                        }
                        if (moved[0]) {
                            v.setTranslationX(dragState[2] + dx);
                            v.setTranslationY(dragState[3] + dy);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        holdHandler.removeCallbacks(longPressTask);
                        if (!moved[0] && !longPressed[0]) {
                            openSettingsHub(activity);
                        }
                        return true;
                    case MotionEvent.ACTION_CANCEL:
                        holdHandler.removeCallbacks(longPressTask);
                        return true;
                    default:
                        return false;
                }
            });

            decor.addView(pill, lp);
        } catch (Throwable ignored) {}
    }

    /** Long-press 1-tap Cockpit Quick-Action Sheet over MapsActivity (strictly *Patched() gated). */
    public static void showQuickCockpitSheet(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || MapsAppLock.isLockedOrUnauthenticated(activity)) return;
        try {
            final boolean vi = "vi".equalsIgnoreCase(MapsI18n.t(activity, "vi", "en"));
            java.util.List<String> labels = new java.util.ArrayList<>();
            java.util.List<Runnable> actions = new java.util.ArrayList<>();

            // Issue #286: Expose the full 1-touch GPS Toolkit, Coordinates & Parked-Car menu directly
            // from the Main Floating Hub Pill so users do NOT have to enable the Live GPS HUD pill.
            if (!ZaxorMapsPrefs.isMasterPaused()) {
                labels.add(vi ? "Bộ công cụ GPS, Tọa độ & Đỗ xe (1 chạm)…" : "GPS Toolkit, Coordinates & Parked Car…");
                actions.add(() -> MapsLiveHud.showCoordinateActions(activity));
            }
            if (ZaxorMapsPrefs.parkingSpotPatched() && !ZaxorMapsPrefs.isMasterPaused()) {
                if (MapsParkingSpot.hasSpot(activity)) {
                    labels.add(vi ? "Sửa đồng hồ đỗ xe (" + MapsParkingSpot.hudBadge(activity) + ")"
                            : "Edit Parked-Car Timer (" + MapsParkingSpot.hudBadge(activity) + ")");
                    actions.add(() -> MapsParkingSpot.showEditTimerDialog(activity, MapsLiveHud::refreshIfAttached));
                    labels.add(vi ? "Dẫn đường quay lại xe đã đỗ" : "Walk Back to Parked Car");
                    actions.add(() -> MapsParkingSpot.navigateBack(activity));
                } else {
                    labels.add(vi ? "Lưu vị trí đỗ xe tại đây (Chọn thời gian / Không giới hạn)"
                            : "Save Parked Car Here (Choose Timer / Unlimited)");
                    actions.add(() -> {
                        android.location.Location loc = MapsLiveHud.resolveBestKnownLocation(activity);
                        if (loc == null) {
                            android.widget.Toast.makeText(activity,
                                    vi ? "Chưa có tín hiệu GPS" : "Waiting for GPS fix",
                                    android.widget.Toast.LENGTH_SHORT).show();
                            return;
                        }
                        MapsParkingSpot.showSaveSpotTimerDialog(activity, loc.getLatitude(), loc.getLongitude(), MapsLiveHud::refreshIfAttached);
                    });
                }
            }

            if (ZaxorMapsPrefs.windshieldHudPatched() && !ZaxorMapsPrefs.isMasterPaused()) {
                labels.add(MapsWindshieldHudProjector.isActive()
                        ? (vi ? "Tắt Chiếu Gương Kính Lái (Windshield HUD)" : "Exit Windshield HUD Mirror")
                        : (vi ? "Chiếu Gương Kính Lái OLED (Windshield HUD)" : "Launch Windshield HUD Mirror"));
                actions.add(() -> MapsWindshieldHudProjector.toggle(activity));
            }
            if (ZaxorMapsPrefs.oledPowerSaverPatched() && !ZaxorMapsPrefs.isMasterPaused()) {
                labels.add(vi ? "Mở Buồng lái Siêu Tiết kiệm Pin OLED (#000000)" : "Launch OLED Driving Power-Saver");
                actions.add(() -> MapsOledPowerSaverActivity.launch(activity));
            }
            if (ZaxorMapsPrefs.gForceTelemetryPatched() && !ZaxorMapsPrefs.isMasterPaused()) {
                labels.add(vi ? "Mở G-Force, Góc Nghiêng & Sprint Studio" : "Open G-Force, Lean & Sprint Studio");
                actions.add(() -> MapsCornerAndGForceTelemetryEngine.showDialog(activity));
            }
            if (ZaxorMapsPrefs.routeOptimizerAlarmPatched() && !ZaxorMapsPrefs.isMasterPaused()) {
                labels.add(vi ? "Tối ưu Lộ trình Đa điểm (TSP 2-Opt Offline)" : "Multi-Stop Route Optimizer (TSP 2-Opt)");
                actions.add(() -> MapsRouteStopOptimizerAndCorridorEngine.showDialog(activity));
                labels.add(vi ? "Đặt Báo Thức Đến Điểm (Geo-Fence Offline)" : "Offline Proximity Wake-Up Alarm");
                actions.add(() -> MapsGeoFenceAndDestinationWakeAlarmEngine.showDialog(activity));
            }
            if (ZaxorMapsPrefs.gnssSkyplotPatched() && !ZaxorMapsPrefs.isMasterPaused()) {
                labels.add(vi ? "Radar Vệ tinh GNSS & Dẫn đường Hầm" : "GNSS Satellite Skyplot & Tunnel DR");
                actions.add(() -> MapsGnssSatelliteAndTunnelDeadReckoningEngine.showDialog(activity));
            }
            if (ZaxorMapsPrefs.localPlacesVaultPatched() && !ZaxorMapsPrefs.isMasterPaused()) {
                java.util.List<MapsLocalPlacesVault.SavedPlace> all = MapsLocalPlacesVault.loadPlaces(activity);
                MapsLocalPlacesVault.SavedPlace home = MapsLocalPlacesVault.findShortcut(all, MapsLocalPlacesVault.CAT_HOME);
                if (home != null) {
                    labels.add(vi ? "Dẫn đường 1 chạm về Nhà (Home)" : "1-Tap Navigate Home");
                    actions.add(() -> MapsLocalPlacesVault.launchRoute(activity, home));
                }
                MapsLocalPlacesVault.SavedPlace work = MapsLocalPlacesVault.findShortcut(all, MapsLocalPlacesVault.CAT_WORK);
                if (work != null) {
                    labels.add(vi ? "Dẫn đường 1 chạm tới Cơ quan (Work)" : "1-Tap Navigate Work");
                    actions.add(() -> MapsLocalPlacesVault.launchRoute(activity, work));
                }
            }
            if (ZaxorMapsPrefs.emergencySosPatched() && !ZaxorMapsPrefs.isMasterPaused()) {
                labels.add(vi ? "Thẻ Cấp Cứu SOS Tọa độ GPS" : "Emergency SOS GPS Card");
                actions.add(() -> MapsSosCard.show(activity, MapsLiveHud.resolveBestKnownLocation(activity)));
            }
            if (ZaxorMapsPrefs.cleanSharePatched() && !ZaxorMapsPrefs.isMasterPaused()) {
                labels.add(vi ? "Chuyển Link Maps Đã Chép → Chuẩn Tọa Độ geo:" : "Convert Clipboard Maps Link → Universal geo: URI");
                actions.add(() -> MapsCoordToolkit.copyClipboardAsGeoUri(activity));
            }
            labels.add(vi ? "Mở Trung tâm Điều khiển Maps Aurora" : "Open Full Maps Aurora Control Hub");
            actions.add(() -> openSettingsHub(activity));
            labels.add(ZaxorMapsPrefs.isMasterPaused()
                    ? (vi ? "Tiếp tục Maps Aurora (Bỏ Master Pause)" : "Resume Maps Aurora (Exit Master Pause)")
                    : (vi ? "Tạm dừng toàn bộ (Master Pause)" : "Master Pause (Stock Behavior)"));
            actions.add(() -> {
                ZaxorMapsPrefs.setMasterPaused(activity, !ZaxorMapsPrefs.isMasterPaused());
                syncActivityRuntimeOnStateChange(activity);
            });

            android.app.AlertDialog dlg = new android.app.AlertDialog.Builder(activity)
                    .setTitle(vi ? "Bảng Điều Khiển Nhanh Maps Aurora" : "Maps Aurora Quick Cockpit Sheet")
                    .setItems(labels.toArray(new String[0]), (d, which) -> {
                        if (which >= 0 && which < actions.size()) actions.get(which).run();
                    })
                    .setNegativeButton(vi ? "Đóng" : "Close", null)
                    .create();
            MapsWindowSecurity.secureDialog(activity, dlg);
            dlg.show();
            ZaxorMapsPrefs.recordHit("cockpit.quick_sheet");
        } catch (Throwable ignored) {}
    }

    /** Immediately synchronizes active window/HUD/theme controllers after a live in-place state toggle (e.g. Quick Sheet Master Pause). */
    static void syncActivityRuntimeOnStateChange(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            ZaxorMapsPrefs.refresh(activity);
            MapsPrivacyShield.onResume(activity);
            if (activity instanceof MapsX0RSettingsActivity || activity instanceof MapsOledPowerSaverActivity) return;
            MapsMapUiTweaks.applyToActivity(activity);
            applyHighRefreshRate(activity);
            MapsKeepAwake.apply(activity);
            MapsDisplayControl.onResume(activity);
            MapsScreenComfort.apply(activity);
            MapsLiveHud.onResume(activity);
            MapsWaveVController.onActivityResume(activity);
            MapsSpeedCameraRadar.onForegroundResume(activity);
            MapsFloatingMediaStrip.onForegroundResume(activity);
            MapsWindshieldHudProjector.syncOverlay(activity, MapsLiveHud.getLastLocation());
            MapsViewDeclutterAndZoomEngine.onActivityResume(activity);
            MapsThemeAndShapeEngine.apply(activity);
            MapsNavLayoutPolishAndPoiEngine.onActivityResume(activity);
            MapsVehicleAvatarAndFreeformEngine.onActivityResume(activity);
            MapsUniversalMediaAndAccountEngine.onActivityResume(activity);
            MapsExternalDisplayAndAutoProEngine.onActivityResume(activity);
            MapsBydAutomotiveEngine.onActivityResume(activity);
            MapsRegionAndChromeUltraEngine.onActivityResume(activity);
            MapsJoystickAndEphemeralEngine.onActivityResume(activity);
            MapsSectionControlAndWeatherEngine.onActivityResume(activity);
            MapsGloveLockAndHardwareEngine.onActivityResume(activity);
            MapsDoubleBackExit.syncPredictiveBack(activity);
            MapsCarHostAndEvBridge.initialize(activity);
            attachFloatingPill(activity);
        } catch (Throwable ignored) {}
    }

    private static final class LifecycleCoordinator implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
            try {
                if (interceptSurveyActivity(activity)) return;
                ZaxorMapsPrefs.refresh(activity);
                MapsAndroid18CompatGuard.applySafeEdgeToEdgeCutout(activity.getWindow());
                if (!(activity instanceof MapsX0RSettingsActivity || activity instanceof MapsOledPowerSaverActivity)) {
                    MapsMapUiTweaks.applyToActivity(activity);
                    MapsExternalLinks.rewriteActivityIntent(activity);
                    MapsShortLinkExpander.maybeExpandActivityIntent(activity);
                    MapsDoubleBackExit.syncPredictiveBack(activity);
                }
                handleDeepLinkIfPresent(activity);
            } catch (Throwable ignored) {}
        }

        @Override
        public void onActivityStarted(Activity activity) {}

        @Override
        public void onActivityResumed(Activity activity) {
            try {
                ZaxorMapsPrefs.refresh(activity);
                MapsAppLock.onResume(activity);
                MapsPrivacyShield.onResume(activity);
                if (activity instanceof MapsX0RSettingsActivity || activity instanceof MapsOledPowerSaverActivity) return;
                MapsExternalLinks.rewriteActivityIntent(activity);
                MapsShortLinkExpander.maybeExpandActivityIntent(activity);
                handleDeepLinkIfPresent(activity);
                MapsMapUiTweaks.applyToActivity(activity);
                if (ZaxorMapsPrefs.ttsEnhancePatched()) {
                    MapsTtsEnhancement.warmUp(activity);
                }
                applyHighRefreshRate(activity);
                MapsKeepAwake.apply(activity);
                MapsDisplayControl.onResume(activity);
                MapsScreenComfort.apply(activity);
                MapsLiveHud.onResume(activity);
                MapsGpxRecorder.onActivityResume(activity);
                MapsTripComputer.onActivityResume(activity);
                MapsSpeedLimitAlert.onActivityResume(activity);
                MapsDrivingGuard.onActivityResume(activity);
                MapsThermalShield.onActivityResume(activity);
                MapsWaveVController.onActivityResume(activity);
                MapsVietmapWidget.onForegroundResume(activity);
                MapsSpeedCameraRadar.onForegroundResume(activity);
                MapsFloatingMediaStrip.onForegroundResume(activity);
                MapsWindshieldHudProjector.syncOverlay(activity, MapsLiveHud.getLastLocation());
                MapsCornerAndGForceTelemetryEngine.onActivityResume(activity);
                MapsGnssSatelliteAndTunnelDeadReckoningEngine.onActivityResume(activity);
                MapsViewDeclutterAndZoomEngine.onActivityResume(activity);
                MapsThemeAndShapeEngine.apply(activity);
                MapsNavLayoutPolishAndPoiEngine.onActivityResume(activity);
                MapsVehicleAvatarAndFreeformEngine.onActivityResume(activity);
                MapsUniversalMediaAndAccountEngine.onActivityResume(activity);
                MapsExternalDisplayAndAutoProEngine.onActivityResume(activity);
                MapsBydAutomotiveEngine.onActivityResume(activity);
                MapsRegionAndChromeUltraEngine.onActivityResume(activity);
                MapsJoystickAndEphemeralEngine.onActivityResume(activity);
                MapsSectionControlAndWeatherEngine.onActivityResume(activity);
                MapsGloveLockAndHardwareEngine.onActivityResume(activity);
                MapsDoubleBackExit.syncPredictiveBack(activity);
                MapsApiIdentityBridge.maybeRequestMicroGLocationFromForeground(activity);
                attachFloatingPill(activity);
                syncExclusiveSettingsEntry(activity);
                installSettingsFragmentWatcher(activity);
                maybeShowFirstHubDiscoveryHint(activity);
                if (activity.getWindow() != null) {
                    activity.getWindow().getDecorView().postDelayed(
                            () -> syncExclusiveSettingsEntry(activity), 650L);
                }
                app.zaxor.aurora.AuroraExclusiveSettingsEntry.ensureLauncherShortcut(
                        activity,
                        "kazexor_maps_settings",
                        "Maps X0R",
                        "Maps X0R Settings Hub",
                        DEEP_LINK_SCHEME + "://" + DEEP_LINK_HOST,
                        MapsX0RSettingsActivity.class.getName()
                );
                if (app.zaxor.aurora.AuroraExclusiveSettingsEntry.consumeOpenHubIntent(activity)
                        && activity.getWindow() != null) {
                    activity.getWindow().getDecorView().post(() -> openSettingsHub(activity));
                }
            } catch (Throwable ignored) {}
        }

        @Override
        public void onActivityPaused(Activity activity) {
            try {
                MapsAppLock.onPause(activity);
                MapsPrivacyShield.onPause(activity);
                if (activity instanceof MapsX0RSettingsActivity || activity instanceof MapsOledPowerSaverActivity) return;
                Window w = activity.getWindow();
                if (w != null) cancelPendingRefreshReassert(w);
                MapsKeepAwake.cancelPending(activity);
                MapsScreenComfort.onPause(activity);
                MapsLiveHud.onPause(activity);
                MapsGpxRecorder.onActivityPause(activity);
                MapsTripComputer.onActivityPause(activity);
                MapsSpeedLimitAlert.onActivityPause(activity);
                MapsDrivingGuard.onActivityPause(activity);
                MapsThermalShield.onActivityPause(activity);
                MapsVietmapWidget.onForegroundPause();
                MapsSpeedCameraRadar.onForegroundPause(activity);
                MapsFloatingMediaStrip.onForegroundPause(activity);
                MapsCornerAndGForceTelemetryEngine.onActivityPause();
                MapsGnssSatelliteAndTunnelDeadReckoningEngine.onActivityPause();
                MapsViewDeclutterAndZoomEngine.onActivityPause(activity);
                MapsThemeAndShapeEngine.onActivityPause(activity);
                MapsNavLayoutPolishAndPoiEngine.onActivityPause(activity);
                MapsVehicleAvatarAndFreeformEngine.onActivityPause(activity);
                MapsUniversalMediaAndAccountEngine.onActivityPause(activity);
                MapsExternalDisplayAndAutoProEngine.onActivityPause(activity);
                MapsBydAutomotiveEngine.onActivityPause(activity);
                MapsRegionAndChromeUltraEngine.onActivityPause(activity);
                MapsJoystickAndEphemeralEngine.onActivityPause(activity);
                MapsSectionControlAndWeatherEngine.onActivityPause(activity);
                MapsGloveLockAndHardwareEngine.onActivityPause(activity);
            } catch (Throwable ignored) {}
        }

        @Override
        public void onActivityStopped(Activity activity) {
            try {
                MapsAppLock.onStop(activity);
            } catch (Throwable ignored) {}
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

        @Override
        public void onActivityDestroyed(Activity activity) {
            try {
                if (activity != null) {
                    Window w = activity.getWindow();
                    if (w != null) {
                        cancelPendingRefreshReassert(w);
                        OWNED_HIGH_REFRESH_WINDOWS.remove(w);
                    }
                    MapsKeepAwake.cancelPending(activity);
                }
                MapsAppLock.onActivityDestroyed(activity);
                MapsDoubleBackExit.unregisterPredictiveBack(activity);
                MapsWaveVController.onActivityDestroyed(activity);
                MapsJoystickAndEphemeralEngine.onActivityDestroyed(activity);
            } catch (Throwable ignored) {}
        }
    }
}
