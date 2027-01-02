package dev.roa.extension.github;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.morphe.extension.shared.Logger;

/**
 * Punto de entrada opcional para el dock flotante [gh+] (desactivado por defecto).
 * Todos los ajustes, menús de repo/archivo y Trending viven integrados de forma nativa
 * dentro de SettingsFragment, RepositoryDetailFragment, RepositoryFileFragment y ExploreTrendingFragment.
 */
@SuppressWarnings("unused")
public final class RoaEntryPoints {
    private static final String DOCK_TAG = "roa_tui_dock";
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final int MAX_RETRIES = 6;
    private static final long RETRY_DELAY_MS = 150L;

    private static boolean dockExpanded = false;

    public static void onMainActivityReady(Activity activity) {
        try {
            if (activity == null) return;
            RoaSettings.init(activity);
            if (!RoaSettings.isFeaturePatched(RoaSettings.FEATURE_DOCK)) {
                return;
            }
            MAIN_HANDLER.post(() -> attachOrRefreshDockWithRetry(activity, 0));
        } catch (Throwable ex) {
            Logger.printException(() -> "onMainActivityReady failure", ex);
        }
    }

    private static void attachOrRefreshDockWithRetry(Activity activity, int attempt) {
        try {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            if (activity.getWindow() == null) {
                if (attempt < MAX_RETRIES) {
                    MAIN_HANDLER.postDelayed(() -> attachOrRefreshDockWithRetry(activity, attempt + 1), RETRY_DELAY_MS);
                }
                return;
            }
            View root = activity.findViewById(android.R.id.content);
            if (!(root instanceof FrameLayout)) {
                if (attempt < MAX_RETRIES) {
                    MAIN_HANDLER.postDelayed(() -> attachOrRefreshDockWithRetry(activity, attempt + 1), RETRY_DELAY_MS);
                }
                return;
            }
            attachOrRefreshDock(activity);
        } catch (Exception ex) {
            Logger.printException(() -> "attachOrRefreshDockWithRetry failure", ex);
        }
    }

    private static void attachOrRefreshDock(Activity activity) {
        try {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            View root = activity.findViewById(android.R.id.content);
            if (!(root instanceof FrameLayout)) {
                return;
            }
            FrameLayout content = (FrameLayout) root;
            View existing = content.findViewWithTag(DOCK_TAG);
            if (existing != null) {
                content.removeView(existing);
            }

            boolean dockPatched = RoaSettings.isFeaturePatched(RoaSettings.FEATURE_DOCK);
            if (!dockPatched || !RoaSettings.DOCK_ENABLED.get()) {
                return;
            }

            boolean expanded = dockExpanded || !RoaSettings.DOCK_COMPACT.get();

            LinearLayout dock = new LinearLayout(activity);
            dock.setTag(DOCK_TAG);
            dock.setOrientation(LinearLayout.HORIZONTAL);
            dock.setGravity(Gravity.CENTER_VERTICAL);
            dock.setBackground(MochaUi.leftAccentBox(activity, MochaUi.CRUST, MochaUi.MAUVE, MochaUi.MAUVE));
            dock.setElevation(MochaUi.dp(activity, 10));

            int bp = MochaUi.dp(activity, 9);
            int by = MochaUi.dp(activity, 6);
            dock.setPadding(MochaUi.dp(activity, 3), 0, 0, 0);

            if (expanded) {
                if (RoaSettings.isFeaturePatched(RoaSettings.FEATURE_TRENDING) && RoaSettings.TRENDING_ENABLED.get()) {
                    TextView trendBtn = dockButton(activity, "trend", MochaUi.MAUVE, bp, by,
                            v -> TrendingFeedDialog.show(activity));
                    dock.addView(trendBtn);
                    dock.addView(dockDivider(activity));
                }
                if (RoaSettings.isFeaturePatched(RoaSettings.FEATURE_WEB_BRIDGE) && RoaSettings.WEB_BRIDGE_ENABLED.get()) {
                    TextView webBtn = dockButton(activity, "web", MochaUi.BLUE, bp, by,
                            v -> WebHubDialog.show(activity));
                    dock.addView(webBtn);
                    dock.addView(dockDivider(activity));
                }
                TextView cfgBtn = dockButton(activity, "cfg", MochaUi.SUBTEXT0, bp, by,
                        v -> RoaSettingsDialog.show(activity, () -> attachOrRefreshDock(activity)));
                dock.addView(cfgBtn);

                if (RoaSettings.DOCK_COMPACT.get()) {
                    dock.addView(dockDivider(activity));
                    TextView foldBtn = dockButton(activity, "×", MochaUi.OVERLAY0, bp, by, v -> {
                        dockExpanded = false;
                        attachOrRefreshDock(activity);
                    });
                    dock.addView(foldBtn);
                }
            } else {
                TextView pill = dockButton(activity, "gh+", MochaUi.MAUVE, bp, by, v -> {
                    dockExpanded = true;
                    attachOrRefreshDock(activity);
                });
                pill.setOnLongClickListener(v -> {
                    RoaSettingsDialog.show(activity, () -> attachOrRefreshDock(activity));
                    return true;
                });
                dock.addView(pill);
            }

            String pos = RoaSettings.DOCK_POSITION.get();
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            if ("top_right".equals(pos)) {
                lp.gravity = Gravity.TOP | Gravity.END;
                lp.topMargin = MochaUi.dp(activity, 92);
                lp.rightMargin = MochaUi.dp(activity, 10);
            } else if ("bottom_left".equals(pos)) {
                lp.gravity = Gravity.BOTTOM | Gravity.START;
                lp.bottomMargin = MochaUi.dp(activity, 96);
                lp.leftMargin = MochaUi.dp(activity, 10);
            } else {
                lp.gravity = Gravity.BOTTOM | Gravity.END;
                lp.bottomMargin = MochaUi.dp(activity, 96);
                lp.rightMargin = MochaUi.dp(activity, 10);
            }

            content.addView(dock, lp);
        } catch (Throwable ex) {
            Logger.printException(() -> "attachOrRefreshDock failure", ex);
        }
    }

    private static TextView dockButton(Activity activity, String label, int color, int px, int py, View.OnClickListener onClick) {
        TextView tv = MochaUi.monoText(activity, label, 11f, color, true);
        tv.setPadding(px, py, px, py);
        tv.setClickable(true);
        tv.setFocusable(true);
        tv.setOnClickListener(onClick);
        return tv;
    }

    private static View dockDivider(Activity activity) {
        View div = new View(activity);
        div.setBackgroundColor(MochaUi.SURFACE0);
        div.setLayoutParams(new LinearLayout.LayoutParams(MochaUi.dp(activity, 1), MochaUi.dp(activity, 18)));
        return div;
    }

    private RoaEntryPoints() {
    }
}
