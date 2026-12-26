package app.patchlab.settings;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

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
    private static final String SETTINGS_TITLE_ES = "Opciones de PatchLab";
    private static final String SETTINGS_TITLE_EN = "PatchLab Settings";
    private static final String SETTINGS_SUMMARY_ES = "Descargas, Rendimiento, Reproductor, Audio, RYD, Smart Feed y más";
    private static final String SETTINGS_SUMMARY_EN = "Downloads, Performance, Player, Audio, RYD, Smart Feed & more";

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

    public static void onSettingsActivityCreate(final Activity activity) {
        if (activity == null) return;
        try {
            PatchLabPrefs.init(activity);
            PatchLabDiagnostics.install(activity);
            applyAmoledWindowIfEnabled(activity);
            scheduleLocalizeSettingsEntry(activity);
        } catch (Throwable ignored) {
        }
    }

    public static void scheduleLocalizeSettingsEntry(final Context ctx) {
        if (!(ctx instanceof Activity)) return;
        final Activity act = (Activity) ctx;
        try {
            View decor = act.getWindow() != null ? act.getWindow().getDecorView() : null;
            if (decor == null) return;
            Runnable pass = new Runnable() {
                @Override
                public void run() {
                    try {
                        if (act.isFinishing() || act.isDestroyed()) return;
                        View root = act.getWindow() != null ? act.getWindow().getDecorView() : null;
                        if (root != null) {
                            localizeSettingsViews(root, PatchLabPrefs.isSpanishUi());
                        }
                    } catch (Throwable ignored) {
                    }
                }
            };
            decor.post(pass);
            decor.postDelayed(pass, 350L);
            decor.postDelayed(pass, 900L);
        } catch (Throwable ignored) {
        }
    }

    private static void localizeSettingsViews(View view, boolean spanish) {
        if (view instanceof TextView) {
            TextView tv = (TextView) view;
            CharSequence cs = tv.getText();
            if (cs != null) {
                String text = cs.toString();
                if (SETTINGS_TITLE_ES.equals(text) || SETTINGS_TITLE_EN.equals(text)) {
                    String want = spanish ? SETTINGS_TITLE_ES : SETTINGS_TITLE_EN;
                    if (!want.equals(text)) tv.setText(want);
                } else if (SETTINGS_SUMMARY_ES.equals(text) || SETTINGS_SUMMARY_EN.equals(text)) {
                    String want = spanish ? SETTINGS_SUMMARY_ES : SETTINGS_SUMMARY_EN;
                    if (!want.equals(text)) tv.setText(want);
                }
            }
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                localizeSettingsViews(vg.getChildAt(i), spanish);
            }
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