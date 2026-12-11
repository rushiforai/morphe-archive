package app.patchlab.settings;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;

import app.patchlab.youtube.diag.PatchLabDiagnostics;
import app.patchlab.youtube.downloads.DownloadManagerPanel;
import app.patchlab.youtube.perf.PerformanceEngine;
import app.patchlab.youtube.player.AdvancedPlayerController;
import app.patchlab.youtube.ryd.RydEngine;

/**
 * Unified lifecycle entry point invoked from MainActivity & SettingsActivity hooks.
 */
public final class PatchLabBootstrap {
    private static final String TAG = "PatchLab";

    private PatchLabBootstrap() {}

    public static void onMainActivityCreate(Activity activity) {
        if (activity == null) return;
        try {
            PatchLabPrefs.init(activity);
            PatchLabDiagnostics.install(activity);
            PerformanceEngine.init(activity);
            RydEngine.attachActivity(activity);
            AdvancedPlayerController.attachActivity(activity);
            DownloadManagerPanel.onActivityResumed(activity);
            applyAmoledWindowIfEnabled(activity);
            Log.i(TAG, "PatchLab YouTube v" + PatchLabPrefs.BUNDLE_VERSION + " initialized");
        } catch (Throwable t) {
            Log.w(TAG, "Bootstrap init error: " + t.getMessage());
        }
    }

    public static void onMainActivityResume(Activity activity) {
        if (activity == null) return;
        try {
            RydEngine.attachActivity(activity);
            AdvancedPlayerController.attachActivity(activity);
            DownloadManagerPanel.onActivityResumed(activity);
            applyAmoledWindowIfEnabled(activity);
        } catch (Throwable ignored) {
        }
    }

    public static void onSettingsActivityCreate(Activity activity) {
        if (activity == null) return;
        try {
            PatchLabPrefs.init(activity);
            PatchLabDiagnostics.install(activity);
            applyAmoledWindowIfEnabled(activity);
        } catch (Throwable ignored) {
        }
    }

    public static void applyAmoledWindowIfEnabled(Activity activity) {
        if (activity == null || !PatchLabPrefs.isAmoledTheme()) return;
        try {
            if (activity.getWindow() != null) {
                activity.getWindow().setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                activity.getWindow().setNavigationBarColor(Color.BLACK);
                activity.getWindow().setStatusBarColor(Color.BLACK);
            }
        } catch (Throwable ignored) {
        }
    }
}