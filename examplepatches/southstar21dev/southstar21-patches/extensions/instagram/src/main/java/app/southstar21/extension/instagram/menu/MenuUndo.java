package app.southstar21.extension.instagram.menu;

import static app.southstar21.extension.instagram.menu.SettingsMenu.currentValue;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import app.southstar21.extension.instagram.menu.MenuUndo;
import app.southstar21.extension.instagram.menu.SettingsMenu;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.settings.Settings;
import app.southstar21.extension.shared.settings.Tr;

/** The menu's Undo toast, and resetting settings with an Undo. */
final class MenuUndo {
    private final SettingsMenu menu;

    MenuUndo(SettingsMenu menu) {
        this.menu = menu;
    }

    View undoBar, undoDrain;
    private TextView undoText;
    private Runnable undoAction;
    private final Runnable hideUndoLater = this::hideUndo;

    /**
     * The Undo toast: the same floating glass bar as the restart bar, what happened on the left
     * and Undo on a soft pill at the right.
     */
    View buildUndoBar() {
        Fluid.Palette p = Fluid.Palette.of(menu.activity);
        Fluid.Glass glass = new Fluid.Glass(menu.activity, p, Fluid.Glass.BAR);
        glass.setSource(menu.pages);
        glass.setPadding(dp(7), dp(7), dp(7), dp(7));
        glass.setClickable(true);
        LinearLayout bar = new LinearLayout(menu.activity);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        glass.addView(bar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        undoText = Fluid.text(menu.activity, "", 15, p.text, Fluid.MEDIUM);
        undoText.setSingleLine(true);
        undoText.setEllipsize(TextUtils.TruncateAt.END);
        undoText.setPaddingRelative(dp(14), 0, 0, 0);
        bar.addView(undoText, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView undo = Fluid.text(menu.activity, "Undo", 15, p.accentInk, Fluid.BOLD);
        undo.setGravity(Gravity.CENTER);
        undo.setPadding(dp(22), 0, dp(22), 0);
        undo.setBackground(Fluid.pill(p.dark ? 0x26FFFFFF : 0xE6FFFFFF));
        undo.setOnClickListener(v -> {
            Runnable action = undoAction;
            // Taken first: a second tap while the bar fades out does nothing.
            undoAction = null;
            hideUndo();
            if (action != null) action.run();
        });
        Fluid.press(undo, 0.97f, 0.97f);
        LinearLayout.LayoutParams undoLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(46));
        undoLp.setMarginStart(dp(10));
        bar.addView(undo, undoLp);
        return glass;
    }

    /**
     * How long the Undo bar stays. Four seconds was too short to read the bar and reach for its
     * button, so a late tap found it gone and the reset stayed. Longer still if the phone's
     * accessibility settings ask for more time to act.
     */
    private int undoTimeoutMs() {
        int base = 8000;
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            android.view.accessibility.AccessibilityManager am = (android.view.accessibility.AccessibilityManager)
                    menu.activity.getSystemService(Context.ACCESSIBILITY_SERVICE);
            if (am != null) {
                return Math.max(base, am.getRecommendedTimeoutMillis(base,
                        android.view.accessibility.AccessibilityManager.FLAG_CONTENT_TEXT
                                | android.view.accessibility.AccessibilityManager.FLAG_CONTENT_CONTROLS));
            }
        }
        return base;
    }

    /** Shows {@code message} with an Undo button for {@link #undoTimeoutMs()}. */
    private void showUndo(String message, Runnable undo) {
        undoAction = undo;
        // As far in from the sides as the restart bar.
        FrameLayout.LayoutParams undoLp = (FrameLayout.LayoutParams) undoBar.getLayoutParams();
        if (undoLp.leftMargin != dp(16) || undoLp.rightMargin != dp(16)) {
            undoLp.leftMargin = undoLp.rightMargin = dp(16);
            undoBar.setLayoutParams(undoLp);
        }
        undoText.setText(Tr.t(message));
        menu.root.removeCallbacks(hideUndoLater);
        positionUndoBar();
        undoBar.animate().cancel();
        undoBar.setVisibility(View.VISIBLE);
        undoBar.setAlpha(0f);
        undoBar.setTranslationY(dp(24));
        undoBar.animate().translationY(0f).alpha(1f).setDuration(Motion.LONG).setInterpolator(Motion.SPRING).start();
        menu.root.postDelayed(hideUndoLater, undoTimeoutMs());
    }

    private void hideUndo() {
        menu.root.removeCallbacks(hideUndoLater);
        if (undoBar.getVisibility() != View.VISIBLE) {
            undoAction = null;
            return;
        }
        // Undo still works while the bar is fading out: it's on screen, so a tap on it counts.
        // Showing it again cancels this, end action included.
        undoBar.animate().cancel();
        undoBar.animate().translationY(dp(24)).alpha(0f).setDuration(Motion.BASE).setInterpolator(Motion.SPRING)
                .withEndAction(() -> {
                    undoAction = null;
                    undoBar.setVisibility(View.GONE);
                }).start();
    }

    /**
     * Saves a text field that's being edited, as leaving it does. Rebuilding the page takes the
     * field away, and losing focus then would save its text over what was just reset or restored.
     */
    void commitFocusedEdit() {
        View focused = menu.root == null ? null : menu.root.findFocus();
        if (focused != null) focused.clearFocus();
    }

    /** Keeps the Undo bar above the restart banner when both show. */
    void positionUndoBar() {
        if (undoBar == null) return;
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) undoBar.getLayoutParams();
        int banner = menu.restartBanner.getHeight() > 0 ? menu.restartBanner.getHeight() : dp(64);
        int bottom = menu.bannerShown ? dp(12) + banner + dp(8) : dp(12);
        if (lp.bottomMargin == bottom) return;
        lp.bottomMargin = bottom;
        undoBar.setLayoutParams(lp);
    }

    /**
     * Resets {@code settings} right away, without asking first, and offers to undo it: their
     * stored values are kept until the Undo bar goes.
     */
    void resetWithUndo(List<Setting> settings, String message, Runnable reset) {
        commitFocusedEdit();
        boolean anyChanged = false;
        for (Setting s : settings) {
            if (s.isChanged()) anyChanged = true;
        }
        if (!anyChanged) {
            Toast.makeText(menu.activity, Tr.t("Everything here is already at its default."), Toast.LENGTH_SHORT).show();
            return;
        }
        Settings.Snapshot snapshot = new Settings.Snapshot(settings);
        Map<Setting, Object> before = restartValues(settings);
        reset.run();
        // Counted like any other change: a reset that lands back where a setting started leaves the bar.
        for (Map.Entry<Setting, Object> e : before.entrySet()) menu.trackChange(e.getKey(), e.getValue(), currentValue(e.getKey()));
        menu.replaceTop();
        showUndo(message, () -> {
            commitFocusedEdit();
            Map<Setting, Object> reset2 = restartValues(settings);
            snapshot.restore();
            for (Map.Entry<Setting, Object> e : reset2.entrySet()) menu.trackChange(e.getKey(), e.getValue(), currentValue(e.getKey()));
            menu.replaceTop();
        });
    }

    /** The values now of those of {@code settings} that need a restart, to count a reset's changes. */
    static Map<Setting, Object> restartValues(List<Setting> settings) {
        Map<Setting, Object> values = new java.util.LinkedHashMap<>();
        for (Setting s : settings) if (s.requiresRestart) values.put(s, currentValue(s));
        return values;
    }

    private int dp(float value) {
        return menu.dp(value);
    }
}
