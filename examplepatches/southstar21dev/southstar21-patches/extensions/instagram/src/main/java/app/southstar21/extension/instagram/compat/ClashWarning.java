package app.southstar21.extension.instagram.compat;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.app.DialogFragment;
import android.app.Fragment;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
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

import java.lang.ref.WeakReference;

import app.southstar21.extension.instagram.InstagramHooks;
import app.southstar21.extension.instagram.settings.Icons;

/**
 * A banner the moment a HushGram setting known to clash with these patches is turned on, usually
 * in HushGram's own settings: it says what goes wrong, and the setting can be kept on or turned
 * straight back off. Only for clashes that are real right now (the patch it breaks is on), and
 * gone as soon as the setting is off again.
 */
final class ClashWarning {
    private static final int ORANGE = 0xFFFF9500;
    private static final int ACCENT = 0xFF0A84FF;
    /** HushGram's settings dialog, shown over Instagram in a window of its own. */
    private static final String HUSHGRAM_DIALOG = "hushgram_settings";

    private static boolean watching;
    private static WeakReference<Activity> resumed = new WeakReference<>(null);
    private static WeakReference<View> shown = new WeakReference<>(null);
    private static String shownKey;
    /** The clashes on when last looked at, so changing one that's on already (3 to 5 seconds) isn't news. */
    private static final java.util.Set<String> wasOn = new java.util.HashSet<>();

    /** Held here: SharedPreferences only keeps weak references to its listeners. */
    private static final SharedPreferences.OnSharedPreferenceChangeListener LISTENER = (prefs, key) -> {
        try {
            changed(key);
        } catch (Throwable t) {
            Log.e(InstagramHooks.TAG, "Clash warning failed", t);
        }
    };

    private ClashWarning() {
    }

    /** Starts watching HushGram's settings. Safe to call again. */
    static void watch(Activity activity) {
        resumed = new WeakReference<>(activity);
        if (watching) return;
        SharedPreferences prefs = HushGram.preferences();
        if (prefs == null) return;
        watching = true;
        for (Compatibility.Clash clash : Compatibility.active()) wasOn.add(clash.key);
        prefs.registerOnSharedPreferenceChangeListener(LISTENER);
        activity.getApplication().registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity a) {
                resumed = new WeakReference<>(a);
            }

            @Override
            public void onActivityCreated(Activity a, Bundle state) {
            }

            @Override
            public void onActivityStarted(Activity a) {
            }

            @Override
            public void onActivityPaused(Activity a) {
            }

            @Override
            public void onActivityStopped(Activity a) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity a, Bundle state) {
            }

            @Override
            public void onActivityDestroyed(Activity a) {
            }
        });
    }

    private static void changed(String key) {
        if (key == null || !key.startsWith("hushgram_")) return;
        Compatibility.Clash clash = Compatibility.activeFor(key);
        if (clash == null) {
            wasOn.remove(key);
            // Turned off again (here or by the banner): the banner goes with it.
            if (key.equals(shownKey)) dismiss();
            return;
        }
        if (!wasOn.add(key)) return;
        Activity activity = resumed.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        ViewGroup host = host(activity);
        if (host == null) return;
        dismiss();
        View banner = build(activity, clash);
        host.addView(banner);
        shown = new WeakReference<>(banner);
        shownKey = clash.key;
    }

    private static void dismiss() {
        View banner = shown.get();
        if (banner != null && banner.getParent() instanceof ViewGroup) ((ViewGroup) banner.getParent()).removeView(banner);
        shown = new WeakReference<>(null);
        shownKey = null;
    }

    /** HushGram's settings dialog's window when it's open, or else the activity's. */
    @SuppressWarnings("deprecation")
    private static ViewGroup host(Activity activity) {
        Fragment fragment = activity.getFragmentManager().findFragmentByTag(HUSHGRAM_DIALOG);
        if (fragment instanceof DialogFragment) {
            Dialog dialog = ((DialogFragment) fragment).getDialog();
            if (dialog != null && dialog.isShowing() && dialog.getWindow() != null
                    && dialog.getWindow().getDecorView() instanceof ViewGroup) {
                return (ViewGroup) dialog.getWindow().getDecorView();
            }
        }
        View decor = activity.getWindow().getDecorView();
        return decor instanceof ViewGroup ? (ViewGroup) decor : null;
    }

    private static View build(Activity activity, Compatibility.Clash clash) {
        float density = activity.getResources().getDisplayMetrics().density;
        boolean dark = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        int primary = dark ? 0xFFF5F5F5 : Color.BLACK;
        int secondary = dark ? 0xFF98989F : 0xFF6C6C70;

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(density, 14), dp(density, 14), dp(density, 14), dp(density, 6));
        GradientDrawable background = new GradientDrawable();
        background.setColor(dark ? 0xFF2C2C2E : Color.WHITE);
        background.setCornerRadius(dp(density, 18));
        card.setBackground(background);
        card.setElevation(dp(density, 10));
        // Touches stay on the card, never reaching the settings under it.
        card.setClickable(true);

        LinearLayout top = new LinearLayout(activity);
        top.setOrientation(LinearLayout.HORIZONTAL);
        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(Icons.tile(Icons.Glyph.WARNING, ORANGE, density));
        top.addView(icon, new LinearLayout.LayoutParams(dp(density, 28), dp(density, 28)));

        LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams labelsParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        labelsParams.leftMargin = dp(density, 10);
        top.addView(labels, labelsParams);
        String title = "Known to clash with southstar21 Patches";
        labels.addView(label(activity, title, 15, primary, true));
        String summary = clash.setting + " can cause glitches with them. " + clash.problem
                + " You can keep it on if you like.";
        TextView body = label(activity, summary, 13, secondary, false);
        body.setPadding(0, dp(density, 3), 0, 0);
        labels.addView(body);
        card.addView(top);

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END);
        TextView turnOff = button(activity, "Turn off", density);
        TextView keep = button(activity, "Keep it on", density);
        keep.setTypeface(Typeface.DEFAULT_BOLD);
        actions.addView(turnOff);
        actions.addView(keep);
        LinearLayout.LayoutParams actionsParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actionsParams.topMargin = dp(density, 4);
        card.addView(actions, actionsParams);

        keep.setOnClickListener(v -> dismiss());
        turnOff.setOnClickListener(v -> {
            dismiss();
            // HushGram's own switch follows, since it listens to the same settings.
            boolean restart = Compatibility.turnOff(clash);
            if (restart) {
                android.widget.Toast.makeText(activity, "Turned off. Restart Instagram for it to take effect.",
                        android.widget.Toast.LENGTH_LONG).show();
            }
        });

        card.setContentDescription(title + ". " + summary);
        int margin = dp(density, 12);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM);
        params.leftMargin = margin;
        params.rightMargin = margin;
        params.bottomMargin = margin + bottomInset(activity);
        card.setLayoutParams(params);
        return card;
    }

    private static TextView label(Activity activity, String value, int sp, int color, boolean bold) {
        TextView text = new TextView(activity);
        text.setText(value);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        text.setTextColor(color);
        if (bold) text.setTypeface(Typeface.DEFAULT_BOLD);
        return text;
    }

    private static TextView button(Activity activity, String value, float density) {
        TextView text = new TextView(activity);
        text.setText(value);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        text.setTextColor(ACCENT);
        text.setPadding(dp(density, 12), dp(density, 10), dp(density, 12), dp(density, 10));
        TypedValue ripple = new TypedValue();
        if (activity.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, ripple, true)) {
            text.setBackgroundResource(ripple.resourceId);
        }
        text.setClickable(true);
        return text;
    }

    @SuppressWarnings("deprecation")
    private static int bottomInset(Activity activity) {
        WindowInsets insets = activity.getWindow().getDecorView().getRootWindowInsets();
        return insets == null ? 0 : insets.getSystemWindowInsetBottom();
    }

    private static int dp(float density, int value) {
        return Math.round(value * density);
    }
}
