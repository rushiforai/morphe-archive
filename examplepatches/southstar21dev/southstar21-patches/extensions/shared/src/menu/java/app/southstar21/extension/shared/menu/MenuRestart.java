package app.southstar21.extension.shared.menu;

import android.app.Activity;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.southstar21.extension.shared.bar.Setting;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.RestartSplash;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import app.southstar21.extension.shared.settings.Tr;

/** The menu's restart banner, counting the changes that wait for the app to restart. */
@SuppressWarnings("deprecation")
final class MenuRestart {
    private final PatchesMenu menu;
    private final Activity activity;
    /**
     * Each restart setting's value when it was first changed since the app started, by key.
     * Kept while the app runs, not just while the menu is open: a change made before the menu was
     * closed still waits for the restart when it opens again. A restart starts them afresh.
     */
    private static final Map<String, Object> restartOriginal = new HashMap<>();
    private TextView restartTitle, restartSummary;

    MenuRestart(PatchesMenu menu) {
        this.menu = menu;
        this.activity = menu.activity;
    }

    private int dp(float value) {
        return menu.dp(value);
    }

    private Fluid.Palette pal() {
        return menu.pal();
    }

    /**
     * The floating glass bar at the bottom: how many changes wait for a restart, which ones, and
     * Restart, over the page scrolling under it.
     */
    View build() {
        Fluid.Palette kit = pal();
        Fluid.Glass glass = new Fluid.Glass(activity, kit, Fluid.Glass.BAR);
        glass.setSource(menu.pages);
        glass.setPadding(dp(7), dp(7), dp(7), dp(7));
        glass.setClickable(true);
        LinearLayout bar = new LinearLayout(activity);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        glass.addView(bar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setPaddingRelative(dp(14), 0, 0, 0);
        restartTitle = Fluid.text(activity, "Restart required", 15, kit.text, Fluid.SEMIBOLD);
        restartTitle.setSingleLine(true);
        restartTitle.setEllipsize(TextUtils.TruncateAt.END);
        labels.addView(restartTitle);
        restartSummary = Fluid.text(activity, Tr.f("Some changes apply after %s restarts.", menu.app.name()), 12, kit.sub,
                Typeface.DEFAULT);
        restartSummary.setSingleLine(true);
        restartSummary.setEllipsize(TextUtils.TruncateAt.END);
        restartSummary.setPadding(0, dp(3), 0, 0);
        labels.addView(restartSummary);
        bar.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView[] restart = new TextView[1];
        restart[0] = Fluid.button(activity, kit, "Restart", true, () -> {
            // Answers the tap at once: the button says what's happening before the app closes.
            restart[0].setText(Tr.t("Restarting"));
            restart[0].setEnabled(false);
            restart[0].postDelayed(() -> RestartSplash.restart(activity, PatchesMenu.splash(menu.app)), 120);
        });
        restart[0].setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        restart[0].setPadding(dp(22), 0, dp(22), 0);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(46));
        lp.setMarginStart(dp(10));
        bar.addView(restart[0], lp);
        return glass;
    }

    /**
     * Notes a change of {@code setting} from {@code before} to {@code after}. A setting that needs a
     * restart counts in the banner until it's back where it was when first changed here.
     */
    void trackChange(Setting setting, Object before, Object after) {
        if (!setting.requiresRestart) return;
        if (!restartOriginal.containsKey(setting.key)) restartOriginal.put(setting.key, before);
        boolean changed;
        if (Objects.equals(restartOriginal.get(setting.key), after)) {
            changed = PatchesMenu.restartChanged.remove(setting.key) != null;
        } else {
            changed = !PatchesMenu.restartChanged.containsKey(setting.key);
            PatchesMenu.restartChanged.put(setting.key, setting.title);
        }
        // A reset goes through every restart setting of a page: one that stays as it was mustn't
        // stop the bar on its way out, or it stays behind, half there and still taking taps.
        if (changed) updateRestartBanner();
    }

    /**
     * Notes a change made outside these settings (another bundle's, from Compatibility)
     * that applies after a restart, so the restart bar counts it.
     */
    void markRestartNeeded(String key, String title) {
        if (PatchesMenu.restartChanged.put(key, title) == null) updateRestartBanner();
    }

    /** Drops a change noted by {@link #markRestartNeeded} that was put back since. */
    void forgetRestartNeeded(String key) {
        if (PatchesMenu.restartChanged.remove(key) != null) updateRestartBanner();
    }

    boolean bannerShown;

    /** On a bar just made: there or not, with the changes noted so far, without moving in. */
    void showAsIs() {
        bannerShown = false;
        menu.restartBanner.setVisibility(View.GONE);
        if (PatchesMenu.restartChanged.isEmpty()) return;
        updateRestartBanner();
        menu.restartBanner.animate().cancel();
        menu.restartBanner.setAlpha(1f);
        menu.restartBanner.setTranslationY(0f);
    }

    void updateRestartBanner() {
        int count = PatchesMenu.restartChanged.size();
        boolean show = count > 0;
        if (count > 0) {
            restartTitle.setText(Tr.n(count, "1 change waits for a restart", "%s changes wait for a restart"));
            java.util.List<String> changedNames = new java.util.ArrayList<>();
            for (String name : PatchesMenu.restartChanged.values()) changedNames.add(Tr.t(name));
            restartSummary.setText(TextUtils.join(", ", changedNames));
        } else {
            restartTitle.setText(Tr.t("Restart required"));
            restartSummary.setText((Tr.f("Some changes apply after %s restarts.", menu.app.name())));
        }
        if (!show && !bannerShown) {
            menu.undo.positionUndoBar();
            return;
        }
        menu.restartBanner.animate().cancel();
        if (show && !bannerShown) {
            menu.restartBanner.setVisibility(View.VISIBLE);
            menu.restartBanner.setAlpha(0f);
            menu.restartBanner.setTranslationY(dp(60));
            menu.restartBanner.animate().alpha(1f).translationY(0f).setDuration(460).setInterpolator(Motion.SPRING).start();
        } else if (show) {
            menu.restartBanner.setAlpha(1f);
            menu.restartBanner.setTranslationY(0f);
            // The count changed: the words blink softly, nothing grows.
            restartTitle.animate().cancel();
            restartTitle.setAlpha(0.35f);
            restartTitle.animate().alpha(1f).setDuration(Motion.STANDARD).setInterpolator(Motion.EASE).start();
        } else if (bannerShown) {
            menu.restartBanner.animate().alpha(0f).translationY(dp(80)).setDuration(240).setInterpolator(Motion.EASE)
                    .withEndAction(() -> menu.restartBanner.setVisibility(View.GONE)).start();
        }
        bannerShown = show;
        menu.undo.positionUndoBar();
    }

    /** The values now of those of {@code settings} that need a restart, to count a reset's changes. */
    static Map<Setting, Object> restartValues(List<Setting> settings) {
        Map<Setting, Object> values = new LinkedHashMap<>();
        for (Setting s : settings) if (s.requiresRestart) values.put(s, Values.get(s));
        return values;
    }
}
