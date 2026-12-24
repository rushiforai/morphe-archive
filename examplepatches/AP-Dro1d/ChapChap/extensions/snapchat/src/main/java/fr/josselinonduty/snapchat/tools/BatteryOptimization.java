package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;

import fr.josselinonduty.snapchat.Prefs;

/**
 * Battery-optimization exemption helper for the background Auto-Snap / streak / score scheduler.
 * Shows a one-time prompt on first launch after install and exposes the same request from the
 * panel (Tools -> Background & reliability).
 */
public final class BatteryOptimization {
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static boolean promptScheduled;

    private BatteryOptimization() {}

    /** True when Android will let Snapchat's alarms and headless WebView runs through Doze. */
    public static boolean isIgnoring(Context context) {
        if (context == null || Build.VERSION.SDK_INT < 23) return true;
        try {
            PowerManager pm = (PowerManager) context.getApplicationContext().getSystemService(Context.POWER_SERVICE);
            return pm != null && pm.isIgnoringBatteryOptimizations(context.getPackageName());
        } catch (Throwable t) {
            return false;
        }
    }

    public static String statusLabel(Context context) {
        return isIgnoring(context) ? "Unrestricted" : "Optimized (may delay background runs)";
    }

    /** Direct system dialog ("Allow Snapchat to run in the background?"). */
    public static Intent requestIntent(Context context) {
        if (Build.VERSION.SDK_INT < 23) return null;
        try {
            Intent i = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.parse("package:" + context.getPackageName()));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            return i;
        } catch (Throwable t) {
            return null;
        }
    }

    /** Battery optimization list (fallback when the direct dialog is unavailable). */
    public static Intent listIntent() {
        try {
            Intent i = new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            return i;
        } catch (Throwable t) {
            return null;
        }
    }

    private static Intent appDetailsIntent(Context context) {
        try {
            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + context.getPackageName()));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            return i;
        } catch (Throwable t) {
            return null;
        }
    }

    /** Opens the exemption UI, falling back from the direct dialog to the settings list. */
    public static void openRequest(Context context) {
        if (context == null) return;
        Intent[] chain = {requestIntent(context), listIntent(), appDetailsIntent(context)};
        for (Intent i : chain) {
            if (i == null) continue;
            try {
                context.startActivity(i);
                return;
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * One-time onboarding prompt. Called from ModOverlay when the first Snapchat activity resumes.
     * Persists BATTERY_PROMPT_DONE as soon as the dialog is shown so it never nags again; the
     * toggle stays available in the panel afterwards. The activity's own window is used so the
     * dialog appears over Snapchat, not as a floating overlay.
     */
    public static void maybePromptOnFirstRun(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        if (Build.VERSION.SDK_INT < 23) return;
        try {
            Context app = activity.getApplicationContext();
            Prefs.init(app);
            if (!Prefs.getBool(Prefs.SHOW_BATTERY_PROMPT, true)) return;
            if (Prefs.getBool(Prefs.BATTERY_PROMPT_DONE, false)) return;
            if (isIgnoring(app)) {
                Prefs.setBool(Prefs.BATTERY_PROMPT_DONE, true);
                return;
            }
            synchronized (BatteryOptimization.class) {
                if (promptScheduled) return;
                promptScheduled = true;
            }
            final java.lang.ref.WeakReference<Activity> ref = new java.lang.ref.WeakReference<>(activity);
            main.postDelayed(() -> {
                Activity a = ref.get();
                if (a == null || a.isFinishing() || a.isDestroyed()) {
                    synchronized (BatteryOptimization.class) {
                        promptScheduled = false;
                    }
                    return;
                }
                try {
                    if (Prefs.getBool(Prefs.BATTERY_PROMPT_DONE, false)) return;
                    Prefs.setBool(Prefs.BATTERY_PROMPT_DONE, true);
                    showPrompt(a);
                } catch (Throwable ignored) {
                }
            }, 1300L);
        } catch (Throwable ignored) {
        }
    }

    private static void showPrompt(final Activity activity) {
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Keep SnapTweaks running in the background"))
                .setMessage(Loc.t("Auto-Snap, streaks and the Snapscore sender are scheduled alarms that run ")
                        + Loc.t("headless inside Snapchat — they never touch your screen or open a window.\n\n")
                        + Loc.t("Samsung's battery saver can delay or stop them when Snapchat is in the background. ")
                        + Loc.t("Allow Snapchat to ignore battery optimization so runs fire on time.\n\n")
                        + Loc.t("You can change this anytime in SnapTweaks → Tools → Background & reliability."))
                .setPositiveButton(Loc.t("Allow"), (d, w) -> openRequest(activity))
                .setNegativeButton(Loc.t("Later"), null)
                .show();
    }
}
