package io.github.slyakotdev.extension.weathernetwork;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/** The in-app Patch settings dialog and its entry rows. */
@SuppressWarnings({"unused", "deprecation"})
public final class PatchSettings {
    private static final String TITLE = "Patch settings";
    private static final int BACKGROUND = 0xFF121212;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int TEXT_SECONDARY = 0xFFB8B8B8;
    private static final int ACCENT = 0xFFFFEA53;
    private static final String OVERLAY_TAG = "slyakot_patch_settings_overlay";

    private final Activity activity;
    private final Resources resources;

    private PatchSettings(Activity activity) {
        this.activity = activity;
        this.resources = activity.getResources();
    }

    /** Opens the Patch settings dialog. */
    public static void open(Activity activity) {
        new PatchSettings(activity).show();
    }

    /** Adds a "Patch settings" row at the bottom of the Weather Network 7.18 Compose settings page. */
    public static View wrapSettingsView(View content) {
        Activity activity = activityFrom(content.getContext());
        if (activity == null) {
            return content;
        }
        PatchSettings settings = new PatchSettings(activity);
        LinearLayout wrapper = new LinearLayout(content.getContext());
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setBackgroundColor(settings.color(
                "fragment_settings_background", settings.defaultBackground()));
        wrapper.setPadding(0, 0, 0, settings.dp(16));
        wrapper.addView(content, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        View divider = new View(content.getContext());
        divider.setBackgroundColor(0x33FFFFFF);
        wrapper.addView(divider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, settings.dp(1))));
        wrapper.addView(createRow(activity), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, settings.dp(56)));
        wrapper.setOnApplyWindowInsetsListener((view, insets) -> {
            int bottom;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                bottom = insets.getInsets(WindowInsets.Type.systemBars()).bottom;
            } else {
                bottom = insets.getSystemWindowInsetBottom();
            }
            view.setPadding(0, 0, 0, settings.dp(16) + bottom);
            return insets;
        });
        wrapper.requestApplyInsets();
        return wrapper;
    }

    /** A native row for the React Native settings screen (or any native screen). */
    static View createRow(Activity activity) {
        PatchSettings settings = new PatchSettings(activity);
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(settings.dp(16), 0, settings.dp(16), 0);
        row.setBackgroundColor(settings.color(
                "fragment_settings_background", settings.defaultBackground()));
        row.setClickable(true);
        row.setFocusable(true);

        TextView label = new TextView(activity);
        label.setText(TITLE);
        label.setTextColor(settings.color(
                "color_on_background", settings.defaultText()));
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        row.addView(label, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView arrow = new TextView(activity);
        arrow.setText("›");
        arrow.setTextColor(settings.isNightMode() ? TEXT_SECONDARY : 0xFF666666);
        arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        row.addView(arrow);

        row.setOnClickListener(view -> open(activity));
        return row;
    }

    private boolean isNightMode() {
        if (PatchPreferences.isTrueBlackOled()) {
            return true;
        }
        int mode = resources.getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    private int defaultBackground() {
        return isNightMode() ? BACKGROUND : 0xFFF5F5F5;
    }

    private int defaultText() {
        return isNightMode() ? TEXT : 0xFF000000;
    }

    /** Creates the overlay row shown at the bottom of the RN Settings screen. */
    static View createOverlayRow(Activity activity) {
        View row = createRow(activity);
        row.setTag(OVERLAY_TAG);
        row.setElevation(dp(activity, 8));
        return row;
    }

    static String overlayTag() {
        return OVERLAY_TAG;
    }

    private void show() {
        Dialog dialog = new Dialog(activity);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(BACKGROUND));
        }

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BACKGROUND);
        root.setPadding(dp(20), dp(16), dp(20), dp(16));

        TextView title = new TextView(activity);
        title.setText(TITLE);
        title.setTextColor(TEXT);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView subtitle = new TextView(activity);
        subtitle.setText("Changes apply after restarting the app.");
        subtitle.setTextColor(TEXT_SECONDARY);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        subtitle.setPadding(0, dp(4), 0, dp(12));
        root.addView(subtitle);

        ScrollView scroll = new ScrollView(activity);
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        addSwitch(list, "Weather-only mode",
                "Hide the News and Video tabs and surfaces; open Weather for their links.",
                PatchPreferences.isWeatherOnly(), PatchPreferences.WEATHER_ONLY);
        Switch trueBlack = addSwitch(list, "True black OLED",
                "Force dark mode and use pure black backgrounds; alerts keep their colours.",
                PatchPreferences.isTrueBlackOled(), PatchPreferences.TRUE_BLACK_OLED);
        Switch greyTiles = addSwitch(list, "Dark grey tiles",
                "With True black OLED: keep tiles dark grey so they stand out. "
                        + "Turn off for pure black tiles.",
                PatchPreferences.isDarkGreyTiles(), PatchPreferences.DARK_GREY_TILES);
        setRowEnabled(greyTiles, trueBlack.isChecked());
        // The native 7.18 home page draws its sky differently, so only 8.0 has this option.
        Switch homeSky = PatchUi.supportsHomeSky() ? addSwitch(list, "Sky on the home page",
                "With True black OLED: show the sky at the top of the home page, "
                        + "fading into black.",
                PatchPreferences.isHomeSky(), PatchPreferences.HOME_SKY) : null;
        if (homeSky != null) {
            setRowEnabled(homeSky, trueBlack.isChecked());
        }
        trueBlack.setOnCheckedChangeListener((CompoundButton button, boolean on) -> {
            PatchPreferences.set(PatchPreferences.TRUE_BLACK_OLED, on);
            setRowEnabled(greyTiles, on);
            if (homeSky != null) {
                setRowEnabled(homeSky, on);
            }
        });

        Button restart = new Button(activity);
        restart.setText("Restart app");
        restart.setAllCaps(false);
        restart.setTextColor(Color.BLACK);
        restart.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable buttonBackground = new GradientDrawable();
        buttonBackground.setColor(ACCENT);
        buttonBackground.setCornerRadius(dp(24));
        restart.setBackground(buttonBackground);
        LinearLayout.LayoutParams restartParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        restartParams.topMargin = dp(12);
        restart.setOnClickListener(view -> {
            dialog.dismiss();
            restart(activity);
        });
        root.addView(restart, restartParams);

        Button close = new Button(activity);
        close.setText("Close");
        close.setAllCaps(false);
        close.setTextColor(TEXT);
        close.setBackgroundColor(Color.TRANSPARENT);
        close.setOnClickListener(view -> dialog.dismiss());
        root.addView(close, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(44)));

        dialog.setContentView(root);
        dialog.show();
        if (window != null) {
            window.setLayout((int) (resources.getDisplayMetrics().widthPixels * 0.92f),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private static void setRowEnabled(Switch toggle, boolean enabled) {
        toggle.setEnabled(enabled);
        View row = (View) toggle.getParent();
        row.setEnabled(enabled);
        row.setAlpha(enabled ? 1f : 0.4f);
    }

    private Switch addSwitch(LinearLayout parent, String label, String description,
                             boolean checked, String key) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(10), 0, dp(10));

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(activity);
        title.setText(label);
        title.setTextColor(TEXT);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        texts.addView(title);
        TextView detail = new TextView(activity);
        detail.setText(description);
        detail.setTextColor(TEXT_SECONDARY);
        detail.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        texts.addView(detail);
        row.addView(texts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        Switch toggle = new Switch(activity);
        toggle.setChecked(checked);
        toggle.setContentDescription(label);
        toggle.setOnCheckedChangeListener((CompoundButton button, boolean on) ->
                PatchPreferences.set(key, on));
        row.addView(toggle);
        row.setOnClickListener(view -> toggle.toggle());
        parent.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return toggle;
    }

    /** Restarts the app cleanly. */
    static void restart(Context context) {
        Context app = context.getApplicationContext();
        try {
            Class<?> phoenix = Class.forName("com.jakewharton.processphoenix.ProcessPhoenix");
            try {
                phoenix.getMethod("triggerRebirth", Context.class).invoke(null, app);
                return;
            } catch (NoSuchMethodException ignored) {
                // 8.0 ships an R8-minified ProcessPhoenix.
                phoenix.getMethod("b", Context.class).invoke(null, app);
                return;
            }
        } catch (Throwable ignored) {
            // 7.18 does not bundle ProcessPhoenix.
        }
        if (context instanceof Activity) {
            // Recreate the activity so the patched hooks pick up the new preferences. This
            // avoids Android 16's background-activity-launch restrictions on alarm restarts.
            ((Activity) context).recreate();
            return;
        }
        Intent launch = app.getPackageManager().getLaunchIntentForPackage(app.getPackageName());
        if (launch != null) {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            try {
                app.startActivity(launch);
            } catch (Throwable ignored) {
                // Last resort: nothing else can be done without a visible activity.
            }
        }
        Runtime.getRuntime().exit(0);
    }

    static Activity activityFrom(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            current = ((ContextWrapper) current).getBaseContext();
        }
        return null;
    }

    private int color(String name, int fallback) {
        int id = resources.getIdentifier(name, "color", activity.getPackageName());
        if (id != 0) {
            try {
                return activity.getColor(id);
            } catch (Throwable ignored) {
                // Fall back to the built-in colour.
            }
        }
        return fallback;
    }

    private int dp(int value) {
        return Math.round(value * resources.getDisplayMetrics().density);
    }

    private static int dp(Activity activity, int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }
}
