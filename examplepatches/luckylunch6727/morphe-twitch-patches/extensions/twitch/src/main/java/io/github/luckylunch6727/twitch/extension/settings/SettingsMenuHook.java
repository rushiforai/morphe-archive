package io.github.luckylunch6727.twitch.extension.settings;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import io.github.luckylunch6727.twitch.extension.shared.Logger;
import io.github.luckylunch6727.twitch.extension.shared.Settings;
import io.github.luckylunch6727.twitch.extension.shared.Utils;

@SuppressWarnings("unused")
public final class SettingsMenuHook {
    private static final String ENTRY_TAG = "morphe_twitch_settings_entry";

    private SettingsMenuHook() {
    }

    /**
     * Injection point. Called after the app has filled the settings menu.
     */
    public static void addEntry(ViewGroup container) {
        try {
            Logger.d("Settings menu rendered");
            if (container == null || container.findViewWithTag(ENTRY_TAG) != null) return;
            Context context = container.getContext();
            Settings.init(context);

            ViewGroup group = inflateGroup(context, container);
            TextView row = new TextView(context);
            row.setTag(ENTRY_TAG);
            row.setText(Utils.str("Morphe Twitch パッチの設定", "Morphe Twitch patches settings"));
            row.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinHeight(Utils.dp(context, 56));
            int horizontal = Utils.dp(context, 16);
            row.setPadding(horizontal, 0, horizontal, 0);
            applyThemeStyle(context, row);
            row.setOnClickListener(v -> SettingsDialog.show(v.getContext()));

            group.addView(row, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            container.addView(group);
        } catch (Throwable t) {
            Logger.e("Could not add the settings entry", t);
        }
    }

    /**
     * Injection point. Called with the view of the settings screen built with Compose.
     * Its content cannot be changed from here, so the row is added below it.
     *
     * @return A layout with the settings screen and the row, or the given view if that fails.
     */
    public static View wrapSettingsView(View content) {
        if (content == null) return null;
        try {
            Context context = content.getContext();
            Settings.init(context);

            LinearLayout wrapper = new LinearLayout(context);
            wrapper.setOrientation(LinearLayout.VERTICAL);
            wrapper.addView(content, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

            View divider = new View(context);
            divider.setBackgroundColor(textColor(context));
            divider.setAlpha(0.15f);
            wrapper.addView(divider, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Utils.dp(context, 1))));

            TextView row = createRow(context);
            row.setBackgroundColor(backgroundColor(context));
            wrapper.addView(row, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // The app draws behind the navigation bar, so keep the row above it.
            int basePadding = row.getPaddingBottom();
            row.setOnApplyWindowInsetsListener((v, insets) -> {
                int bottom = insets.getSystemWindowInsetBottom();
                v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), basePadding + bottom);
                return insets;
            });
            Logger.d("Settings screen wrapped");
            return wrapper;
        } catch (Throwable t) {
            Logger.e("Could not add the settings entry to the settings screen", t);
            return content;
        }
    }

    private static TextView createRow(Context context) {
        TextView row = new TextView(context);
        row.setTag(ENTRY_TAG);
        row.setText(Utils.str("Morphe Twitch パッチの設定", "Morphe Twitch patches settings"));
        row.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinHeight(Utils.dp(context, 56));
        int horizontal = Utils.dp(context, 16);
        row.setPadding(horizontal, 0, horizontal, 0);
        row.setTextColor(textColor(context));
        row.setOnClickListener(v -> SettingsDialog.show(v.getContext()));
        return row;
    }

    private static boolean isNightMode(Context context) {
        int mode = context.getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        return mode == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }

    private static int textColor(Context context) {
        return isNightMode(context) ? 0xFFEFEFF1 : 0xFF0E0E10;
    }

    private static int backgroundColor(Context context) {
        return isNightMode(context) ? 0xFF0E0E10 : 0xFFFFFFFF;
    }

    /** Uses the app's own group layout so the row looks like the other groups. */
    private static ViewGroup inflateGroup(Context context, ViewGroup container) {
        int layout = Utils.resourceId(context, "layout", "settings_menu_group");
        if (layout != 0) {
            View view = LayoutInflater.from(context).inflate(layout, container, false);
            if (view instanceof ViewGroup) return (ViewGroup) view;
        }
        LinearLayout fallback = new LinearLayout(context);
        fallback.setOrientation(LinearLayout.VERTICAL);
        return fallback;
    }

    private static void applyThemeStyle(Context context, TextView row) {
        TypedArray attributes = context.obtainStyledAttributes(new int[]{
                android.R.attr.textColorPrimary,
                android.R.attr.selectableItemBackground,
        });
        try {
            if (attributes.hasValue(0)) row.setTextColor(attributes.getColorStateList(0));
            row.setBackground(attributes.getDrawable(1));
        } finally {
            attributes.recycle();
        }
    }
}
