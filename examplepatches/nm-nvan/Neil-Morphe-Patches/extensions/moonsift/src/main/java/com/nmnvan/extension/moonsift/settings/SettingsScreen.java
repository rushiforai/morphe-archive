package com.nmnvan.extension.moonsift.settings;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/**
 * Full-screen settings page, shown as a Dialog so no Activity has to be declared in the manifest.
 */
public final class SettingsScreen {

    public static final String TITLE = "Morphe Patches";

    private SettingsScreen() {
    }

    /**
     * @param onClose called when the screen closes, so the page can reload with the new settings.
     */
    public static void show(Activity activity, Runnable onClose) {
        boolean dark = Settings.isSystemDark(activity);
        Dialog dialog = new Dialog(activity, dark
                ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar);

        int background = dark ? Color.rgb(0x1A, 0x1A, 0x1A) : Color.WHITE;
        int primary = dark ? Color.rgb(0xE6, 0xE6, 0xE6) : Color.rgb(0x1B, 0x1C, 0x1E);
        int secondary = dark ? Color.rgb(0xA0, 0xA3, 0xA8) : Color.rgb(0x5F, 0x63, 0x68);
        int divider = dark ? Color.rgb(0x33, 0x33, 0x36) : Color.rgb(0xE3, 0xE5, 0xE8);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(background);
        root.setFitsSystemWindows(true);

        LinearLayout header = new LinearLayout(activity);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(activity, 8), dp(activity, 8), dp(activity, 16), dp(activity, 8));
        TextView back = new TextView(activity);
        back.setText("←");
        back.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        back.setTextColor(primary);
        back.setPadding(dp(activity, 12), dp(activity, 4), dp(activity, 12), dp(activity, 4));
        back.setContentDescription("Back");
        back.setOnClickListener(v -> dialog.dismiss());
        header.addView(back);
        TextView title = new TextView(activity);
        title.setText(TITLE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(primary);
        header.addView(title);
        root.addView(header);

        TextView note = new TextView(activity);
        note.setText("The page reloads with your changes when you close this screen.");
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        note.setTextColor(secondary);
        note.setPadding(dp(activity, 20), dp(activity, 4), dp(activity, 20), dp(activity, 12));
        root.addView(note);

        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        int shown = 0;
        for (Settings.Feature feature : Settings.Feature.values()) {
            if (!feature.isIncluded()) continue;
            if (shown++ > 0) list.addView(divider(activity, divider));
            list.addView(featureRow(activity, feature, primary, secondary));
        }
        if (PatchFlags.darkMode()) {
            if (shown++ > 0) list.addView(divider(activity, divider));
            list.addView(darkModeRow(activity, primary, secondary));
        }
        if (shown == 0) {
            TextView empty = new TextView(activity);
            empty.setText("No settings available. Include patches that have settings when patching the app.");
            empty.setTextColor(secondary);
            empty.setPadding(dp(activity, 20), dp(activity, 16), dp(activity, 20), dp(activity, 16));
            list.addView(empty);
        }

        dialog.setContentView(root);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setBackgroundDrawable(new ColorDrawable(background));
        }
        dialog.setOnDismissListener(d -> {
            if (onClose != null) onClose.run();
        });
        dialog.show();
    }

    private static View featureRow(Activity activity, Settings.Feature feature, int primary, int secondary) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(activity, 20), dp(activity, 14), dp(activity, 16), dp(activity, 14));

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(text(activity, feature.title, 16, primary, true));
        TextView summary = text(activity, feature.summary, 13, secondary, false);
        summary.setPadding(0, dp(activity, 2), 0, 0);
        texts.addView(summary);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Switch toggle = new Switch(activity);
        toggle.setChecked(feature.isEnabled(activity));
        toggle.setOnCheckedChangeListener((b, checked) -> feature.setEnabled(activity, checked));
        row.addView(toggle);
        row.setOnClickListener(v -> toggle.toggle());
        return row;
    }

    private static View darkModeRow(Activity activity, int primary, int secondary) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(activity, 20), dp(activity, 14), dp(activity, 16), dp(activity, 14));
        box.addView(text(activity, "Dark mode", 16, primary, true));
        TextView summary = text(activity, "A dark grey theme for the whole app. Not pure black.", 13, secondary, false);
        summary.setPadding(0, dp(activity, 2), 0, dp(activity, 6));
        box.addView(summary);

        RadioGroup group = new RadioGroup(activity);
        String[] labels = {"Follow system", "Light", "Dark"};
        String[] values = {Settings.DARK_SYSTEM, Settings.DARK_LIGHT, Settings.DARK_DARK};
        String current = Settings.getDarkMode(activity);
        for (int i = 0; i < labels.length; i++) {
            RadioButton button = new RadioButton(activity);
            button.setId(View.generateViewId());
            button.setText(labels[i]);
            button.setTextColor(primary);
            group.addView(button);
            if (values[i].equals(current)) group.check(button.getId());
            final String value = values[i];
            button.setOnClickListener(v -> Settings.setDarkMode(activity, value));
        }
        box.addView(group);
        return box;
    }

    private static TextView text(Activity activity, String value, int sp, int color, boolean bold) {
        TextView view = new TextView(activity);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT_BOLD);
        return view;
    }

    private static View divider(Activity activity, int color) {
        View view = new View(activity);
        view.setBackgroundColor(color);
        view.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 1)));
        return view;
    }

    private static int dp(Activity activity, int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                activity.getResources().getDisplayMetrics()));
    }
}
