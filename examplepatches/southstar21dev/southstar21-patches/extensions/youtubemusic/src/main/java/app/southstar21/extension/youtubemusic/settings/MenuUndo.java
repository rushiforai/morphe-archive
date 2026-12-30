package app.southstar21.extension.youtubemusic.settings;

import android.app.Activity;
import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Motion;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import app.southstar21.extension.shared.settings.Tr;

/** The menu's undo bar, after a reset. */
@SuppressWarnings("deprecation")
final class MenuUndo {
    private final SettingsMenu menu;
    private final Activity activity;
    private TextView undoText;
    private Runnable undoAction;

    private final Runnable hideUndoLater = this::hideUndo;

    MenuUndo(SettingsMenu menu) {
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
     * The Undo toast: the same floating glass bar as the restart bar, what happened on the left
     * and Undo on a soft pill at the right.
     */
    View buildUndoBar() {
        Fluid.Palette p = pal();
        Fluid.Glass glass = new Fluid.Glass(activity, p, Fluid.Glass.BAR);
        glass.setSource(menu.pages);
        glass.setPadding(dp(7), dp(7), dp(7), dp(7));
        glass.setClickable(true);
        LinearLayout bar = new LinearLayout(activity);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        glass.addView(bar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        undoText = Fluid.text(activity, "", 15, p.text, Fluid.MEDIUM);
        undoText.setSingleLine(true);
        undoText.setEllipsize(TextUtils.TruncateAt.END);
        undoText.setPaddingRelative(dp(14), 0, 0, 0);
        bar.addView(undoText, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView undo = Fluid.text(activity, "Undo", 15, p.accent, Fluid.BOLD);
        undo.setGravity(Gravity.CENTER);
        undo.setPadding(dp(22), 0, dp(22), 0);
        undo.setBackground(Fluid.pill(0x26FFFFFF));
        undo.setOnClickListener(v -> {
            Runnable action = undoAction;
            hideUndo();
            if (action != null) action.run();
        });
        Fluid.press(undo, SettingsMenu.PRESS_BUTTON, SettingsMenu.PRESS_BUTTON);
        LinearLayout.LayoutParams undoLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(46));
        undoLp.setMarginStart(dp(10));
        bar.addView(undo, undoLp);
        return glass;
    }

    /**
     * How long the Undo bar stays: long enough to read it and reach for its button, and longer if
     * the phone's accessibility settings ask for more time to act.
     */
    private int undoTimeoutMs() {
        int base = 8000;
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            android.view.accessibility.AccessibilityManager am = (android.view.accessibility.AccessibilityManager)
                    activity.getSystemService(Context.ACCESSIBILITY_SERVICE);
            if (am != null) {
                return Math.max(base, am.getRecommendedTimeoutMillis(base,
                        android.view.accessibility.AccessibilityManager.FLAG_CONTENT_TEXT
                                | android.view.accessibility.AccessibilityManager.FLAG_CONTENT_CONTROLS));
            }
        }
        return base;
    }

    /** Shows {@code message} with an Undo button for {@link #undoTimeoutMs()}. */
    void showUndo(String message, Runnable undo) {
        undoAction = undo;
        undoText.setText(Tr.t(message));
        menu.root.removeCallbacks(hideUndoLater);
        positionUndoBar();
        menu.undoBar.animate().cancel();
        menu.undoBar.setVisibility(View.VISIBLE);
        menu.undoBar.setAlpha(0f);
        menu.undoBar.setTranslationY(dp(24));
        menu.undoBar.animate().translationY(0f).alpha(1f).setDuration(Motion.LONG).setInterpolator(Motion.SPRING).start();
        menu.root.postDelayed(hideUndoLater, undoTimeoutMs());
    }

    private void hideUndo() {
        menu.root.removeCallbacks(hideUndoLater);
        undoAction = null;
        if (menu.undoBar.getVisibility() != View.VISIBLE) return;
        menu.undoBar.animate().cancel();
        menu.undoBar.animate().translationY(dp(24)).alpha(0f).setDuration(Motion.BASE).setInterpolator(Motion.SPRING)
                .withEndAction(() -> menu.undoBar.setVisibility(View.GONE)).start();
    }

    /** Keeps the Undo bar above the restart banner when both show. */
    void positionUndoBar() {
        if (menu.undoBar == null) return;
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) menu.undoBar.getLayoutParams();
        int banner = menu.restartBanner.getHeight() > 0 ? menu.restartBanner.getHeight() : dp(64);
        int bottom = menu.restart.bannerShown ? dp(12) + banner + dp(8) : dp(12);
        if (lp.bottomMargin == bottom) return;
        lp.bottomMargin = bottom;
        menu.undoBar.setLayoutParams(lp);
    }

    /**
     * Resets {@code patch} right away, without asking first, and offers to undo it: the values are
     * kept until the Undo bar goes.
     */
    void resetWithUndo(PatchSettings patch) {
        boolean anyChanged = false;
        for (Setting s : patch.settings()) if (s.isChanged()) anyChanged = true;
        if (!anyChanged) {
            // What isn't a setting (the Library's noted filter) still goes, as the reset note says.
            patch.resetExtras();
            Toast.makeText(activity, Tr.t(patch.hasExtras() ? "Everything here is already at its default. What it "
                    + "remembered is forgotten." : "Everything here is already at its default."), Toast.LENGTH_SHORT).show();
            return;
        }
        Map<Setting, Object> snapshot = patch.snapshot();
        List<Setting> settings = new ArrayList<>(snapshot.keySet());
        Map<Setting, Object> before = MenuRestart.restartValues(settings);
        patch.reset(activity);
        // Counted like any other change: a reset that lands back where a setting started leaves the bar.
        for (Map.Entry<Setting, Object> e : before.entrySet()) menu.restart.trackChange(e.getKey(), e.getValue(), e.getKey().value());
        menu.replaceTop();
        showUndo(Tr.f("%s reset to defaults", Tr.t(patch.title)), () -> {
            Map<Setting, Object> reset = MenuRestart.restartValues(settings);
            patch.restore(snapshot, activity);
            for (Map.Entry<Setting, Object> e : reset.entrySet()) menu.restart.trackChange(e.getKey(), e.getValue(), e.getKey().value());
            menu.replaceTop();
        });
    }
}
