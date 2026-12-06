package app.southstar21.extension.instagram.compat;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.WeakHashMap;

import app.southstar21.extension.instagram.InstagramHooks;
import app.southstar21.extension.instagram.settings.Icons;
import app.southstar21.extension.instagram.settings.SettingsMenu;

/**
 * A badge at the bottom of the screen while HushGram's Glass tab bar clashes with the
 * navigation bar. That clash hides the tab bar, and with it the way to the patches menu on the
 * profile, so a toast isn't enough: the badge stays until it's fixed, and tapping it opens the
 * menu on the Compatibility page. Once it's turned off, the bar only comes back after a restart,
 * so the badge then offers that.
 */
final class ClashBadge {
    private static final int ORANGE = 0xFFFF9500;
    private static final int GREEN = 0xFF34C759;

    private enum State { NONE, AFTER_RESTART, HIDDEN, FIXED }

    /** Whether the clash was on when Instagram started, which is when HushGram applies it. */
    private static Boolean onAtLaunch;
    private static final WeakHashMap<Activity, View> shown = new WeakHashMap<>();

    private ClashBadge() {
    }

    /** Shows, changes or removes the badge to match the clash. Called whenever Instagram gets focus. */
    static void update(Activity activity) {
        try {
            boolean on = Compatibility.glassTabBarClash();
            if (onAtLaunch == null) onAtLaunch = on;
            State state = onAtLaunch ? (on ? State.HIDDEN : State.FIXED) : (on ? State.AFTER_RESTART : State.NONE);

            View old = shown.get(activity);
            if (old != null && state.equals(old.getTag())) return;
            if (old != null) {
                ((ViewGroup) old.getParent()).removeView(old);
                shown.remove(activity);
            }
            if (state == State.NONE) return;

            View badge = build(activity, state);
            badge.setTag(state);
            ((ViewGroup) activity.getWindow().getDecorView()).addView(badge);
            shown.put(activity, badge);
        } catch (Throwable t) {
            Log.e(InstagramHooks.TAG, "Clash badge failed", t);
        }
    }

    private static View build(Activity activity, State state) {
        float density = activity.getResources().getDisplayMetrics().density;
        boolean dark = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;

        LinearLayout pill = new LinearLayout(activity);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(dp(density, 10), dp(density, 10), dp(density, 16), dp(density, 10));
        GradientDrawable background = new GradientDrawable();
        background.setColor(dark ? 0xFF2C2C2E : Color.WHITE);
        background.setCornerRadius(dp(density, 22));
        pill.setBackground(background);
        pill.setElevation(dp(density, 8));
        pill.setClickable(true);

        boolean fixed = state == State.FIXED;
        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(Icons.tile(fixed ? Icons.Glyph.CHECK : Icons.Glyph.WARNING,
                fixed ? GREEN : ORANGE, density));
        pill.addView(icon, new LinearLayout.LayoutParams(dp(density, 28), dp(density, 28)));

        LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams labelsParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        labelsParams.leftMargin = dp(density, 10);
        pill.addView(labels, labelsParams);

        String title;
        String summary;
        if (state == State.HIDDEN) {
            title = "HushGram's Glass tab bar is hiding the tab bar";
            summary = "It clashes with southstar21 Patches. Tap to fix it.";
        } else if (state == State.AFTER_RESTART) {
            title = "You turned on a clashing tab bar";
            summary = "HushGram's Glass tab bar hides the tab bar after a restart. Tap to fix it.";
        } else {
            title = "Glass tab bar is off";
            summary = "Tap to restart Instagram and bring the tab bar back.";
        }
        labels.addView(label(activity, title, 14, dark ? 0xFFF5F5F5 : Color.BLACK, true));
        labels.addView(label(activity, summary, 13, dark ? 0xFF98989F : 0xFF6C6C70, false));
        pill.setContentDescription(title + ". " + summary);

        pill.setOnClickListener(v -> {
            if (fixed) app.southstar21.extension.instagram.settings.RestartSplash.restart(activity);
            else SettingsMenu.showCompatibility(activity);
        });

        int margin = dp(density, 16);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        params.leftMargin = margin;
        params.rightMargin = margin;
        params.bottomMargin = margin + bottomInset(activity);
        pill.setLayoutParams(params);
        return pill;
    }

    private static TextView label(Activity activity, String value, int sp, int color, boolean bold) {
        TextView text = new TextView(activity);
        text.setText(value);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        text.setTextColor(color);
        if (bold) text.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        return text;
    }

    private static int bottomInset(Activity activity) {
        WindowInsets insets = activity.getWindow().getDecorView().getRootWindowInsets();
        return insets == null ? 0 : insets.getSystemWindowInsetBottom();
    }

    private static int dp(float density, int value) {
        return Math.round(value * density);
    }
}
