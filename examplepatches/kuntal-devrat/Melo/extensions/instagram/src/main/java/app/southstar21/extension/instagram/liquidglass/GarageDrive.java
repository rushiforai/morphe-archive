package app.southstar21.extension.instagram.liquidglass;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.os.Build;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import app.southstar21.extension.shared.settings.Motion;
import java.util.HashMap;
import java.util.Map;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.liquidglass.GlassGarage.Part;

/** The garage's Play, Test drive and Apply buttons, and its toasts. */
final class GarageDrive {
    private final GlassGarage garage;

    GarageDrive(GlassGarage garage) {
        this.garage = garage;
    }

    void startSweep(Part part, IntSetting s) {
        if (garage.sweeping != null) {
            // Play again stops it; Play on another setting moves the sweep there.
            boolean same = garage.sweeping == part;
            stopSweep();
            if (same) return;
        }
        garage.setFocus(part);
        int orig = garage.value(s);
        int[] range = NavbarStyle.demoRange(s);
        int lo = range[0], hi = range[1];
        garage.sweeping = part;
        garage.sweep = ValueAnimator.ofFloat(0f, 1f);
        garage.sweep.setDuration(3000);
        garage.sweep.setInterpolator(new android.view.animation.LinearInterpolator());
        garage.sweep.addUpdateListener(a -> {
            float f = (float) a.getAnimatedValue();
            float v;
            if (f < 1 / 3f) v = orig + (hi - orig) * ease(f * 3);
            else if (f < 2 / 3f) v = hi + (lo - hi) * ease((f - 1 / 3f) * 3);
            else v = lo + (orig - lo) * ease((f - 2 / 3f) * 3);
            garage.set(s, Math.round(v));
        });
        garage.sweep.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                garage.set(s, orig);
                garage.sweeping = null;
                garage.sweep = null;
                garage.refresh();
                garage.releaseFocus();
            }
        });
        garage.sweep.start();
        garage.refresh();
    }

    private static float ease(float t) {
        return t < 0.5f ? 2 * t * t : 1 - (float) Math.pow(-2 * t + 2, 2) / 2;
    }

    void stopSweep() {
        if (garage.sweep != null) garage.sweep.end();
    }

    /** The floating glass bar at the bottom: Test drive, and Apply. */
    View buttons() {
        Fluid.Glass bar = new Fluid.Glass(garage.activity, garage.pal, Fluid.Glass.BAR);
        bar.setSource(garage.partsScroll);
        bar.setPadding(dp(7), dp(7), dp(7), dp(7));
        LinearLayout row = new LinearLayout(garage.activity);
        TextView drive = Fluid.button(garage.activity, garage.pal, "Test drive", false, this::testDrive);
        drive.setSingleLine(true);
        row.addView(drive, new LinearLayout.LayoutParams(0, dp(52), 1f));
        garage.applyButton = Fluid.button(garage.activity, garage.pal, "Apply", true, () -> {
            stopSweep();
            if (garage.changes() > 0) apply();
        });
        garage.applyButton.setSingleLine(true);
        garage.applyButton.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(52), 1.25f);
        lp.setMarginStart(dp(10));
        row.addView(garage.applyButton, lp);
        bar.addView(row, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return bar;
    }

    /** Drives the bar for a few seconds: the feed rushes past and the selection hops along the tabs. */
    private void testDrive() {
        if (garage.driving) return;
        garage.driving = true;
        garage.setFocus(null);
        // Straight away: with nothing focused, setFocus leaves the line alone.
        garage.yourBarNew.endCompare(120);
        garage.driveLabel.setVisibility(View.VISIBLE);
        garage.driveLabel.setAlpha(0f);
        garage.driveLabel.animate().alpha(1f).setDuration(Motion.SHORT).start();
        garage.preview.feedSpeed(4f);
        int start = garage.preview.selectedTab();
        int[] order = {1, 2, 3, 4, 3};
        for (int i = 0; i <= order.length; i++) {
            int tab = i < order.length ? garage.preview.demoTab(order[i]) : start;
            garage.handler.postDelayed(() -> garage.preview.selectTab(tab), 350L + i * 520L);
        }
        garage.handler.postDelayed(() -> {
            garage.preview.feedSpeed(1f);
            garage.driving = false;
            // The tag goes first, then the line comes back: its handle and tags share that corner.
            garage.driveLabel.animate().alpha(0f).setDuration(160).withEndAction(() -> {
                garage.driveLabel.setVisibility(View.GONE);
                if (!garage.driving) garage.yourBarNew.syncWipe();
            }).start();
        }, 350L + order.length * 520L);
    }

    /** Why the bar shows none of the garage now, or null when it's the glass. */
    static String solidNote() {
        if (LiquidGlassNavBarPatch.SOLID.get()) {
            return "Your bar is Solid: what you apply here shows once you pick Liquid Glass on the Navigation bar page.";
        }
        if (LiquidGlassNavBarPatch.solidNow()) {
            return "Your bar is Solid while another app's setting clashes with the glass (see Compatibility): "
                    + "what you apply here shows once that's off.";
        }
        return null;
    }

    /** Stores the draft on the bar, with a few seconds to undo it. */
    void apply() {
        // Play's sweep puts its values in the draft: the setting goes back first.
        stopSweep();
        Map<String, Integer> before = new HashMap<>(garage.saved);
        NavbarStyle.store(garage.draft);
        garage.saved = new HashMap<>(garage.draft);
        garage.refresh();
        garage.yourBarNew.fitStage();
        garage.applyButton.performHapticFeedback(Build.VERSION.SDK_INT >= 30
                ? HapticFeedbackConstants.CONFIRM : HapticFeedbackConstants.CLOCK_TICK);
        showToast(LiquidGlassNavBarPatch.solidNow() ? "Applied, for when the bar is glass" : "Applied to your bar", () -> {
            NavbarStyle.store(before);
            garage.saved = before;
            garage.refresh();
            garage.yourBarNew.fitStage();
        });
    }

    private View toast;

    void showToast(String message, Runnable undo) {
        if (toast != null) garage.root.removeView(toast);
        LinearLayout bar = new LinearLayout(garage.activity);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackground(Fluid.card(garage.activity, garage.pal, 24));
        bar.setPaddingRelative(dp(18), dp(4), dp(6), dp(4));
        bar.setElevation(dp(10));
        bar.addView(garage.text(message, 15, garage.textColor, false), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView undoText = garage.text("Undo", 15, garage.accentInk, true);
        undoText.setPadding(dp(14), dp(13), dp(14), dp(13));
        garage.pressable(undoText);
        bar.addView(undoText);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        // Over the floating bar on the garage, over the save button on the builds page.
        lp.setMargins(dp(16) + garage.insetLeft, 0, dp(16) + garage.insetRight, garage.insetBottom + dp(garage.buildsPanel.buildsPage != null ? 82 : 96));
        garage.root.addView(bar, lp);
        toast = bar;
        Runnable hide = () -> {
            if (toast != bar) return;
            bar.animate().translationY(dp(40)).alpha(0f).setDuration(200)
                    .withEndAction(() -> garage.root.removeView(bar)).start();
            toast = null;
        };
        undoText.setOnClickListener(v -> {
            undo.run();
            hide.run();
        });
        bar.setTranslationY(dp(60));
        bar.animate().translationY(0f).setDuration(380).setInterpolator(Motion.SPRING).start();
        // Said out loud for TalkBack, and up as long as the user asked Android to keep such notes.
        bar.announceForAccessibility(message);
        long showFor = 4000;
        android.view.accessibility.AccessibilityManager a11y = (android.view.accessibility.AccessibilityManager)
                garage.activity.getSystemService(android.content.Context.ACCESSIBILITY_SERVICE);
        if (a11y != null && Build.VERSION.SDK_INT >= 29) {
            showFor = a11y.getRecommendedTimeoutMillis(4000,
                    android.view.accessibility.AccessibilityManager.FLAG_CONTENT_TEXT
                            | android.view.accessibility.AccessibilityManager.FLAG_CONTENT_CONTROLS);
        }
        garage.handler.postDelayed(hide, showFor);
    }

    private int dp(float value) {
        return garage.dp(value);
    }
}
