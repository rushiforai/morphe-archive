package app.czyeru.extension.simpletimetracker;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

/**
 * A "Morphe" row in Simple Time Tracker's settings that opens a sheet built from the app's own settings rows.
 * The row reuses SettingsBlock.RateUs, whose Play Store row the Hide Rate Us patch removes.
 */
@SuppressWarnings({"unused", "unchecked", "rawtypes"})
public final class MorpheSettings {
    private static final String TAG = "MorpheSettings";
    private static final String SETTINGS = "com.example.util.simpletimetracker.feature_settings.";

    private static final String[][] ROWS = {
            {MaterialYou.ACCENTS, "Material You accents", "Buttons, tabs and highlights follow your wallpaper colors."},
            {MaterialYou.SURFACES, "Material You backgrounds", "Backgrounds, cards and sheets get a wallpaper tint. Turn off to keep AMOLED black."},
            {MaterialYou.MATERIAL3, "Material 3 components", "Material 3 switches, buttons, dialogs and cards."},
            {MaterialYou.SHAPES, "Expressive shapes", "Rounder activity cards, buttons, input fields and setting cards."},
    };

    private MorpheSettings() {
    }

    /** Appends the Morphe row after the rating block's top cap. */
    public static void addEntry(List list) {
        try {
            Class block = Class.forName(SETTINGS + "api.SettingsBlock");
            Class color = Class.forName(SETTINGS + "views.SettingsTextColor");
            Object normal = Class.forName(SETTINGS + "views.SettingsTextColor$Default").getField("INSTANCE").get(null);
            Class text = Class.forName(SETTINGS + "views.SettingsTextViewData");
            Object data = text.getConstructor(block, String.class, String.class, color, String.class, color,
                    boolean.class, boolean.class, boolean.class, boolean.class).newInstance(
                    Enum.valueOf(block, "RateUs"), "Morphe", "Material You, Material 3 and shapes",
                    normal, "", normal, true, true, true, true);

            Activity activity = MaterialYou.resumedActivity();
            int icon = activity == null ? 0
                    : activity.getResources().getIdentifier("palette", "drawable", activity.getPackageName());
            int tint = MaterialYou.dynamicColorAvailable() && activity != null
                    ? activity.getColor(android.R.color.system_accent1_400)
                    : 0xFFAB47BC; // Material purple 400, next to the app's amber and orange row icons.
            Object row = Class.forName(SETTINGS + "views.SettingsTextWithIconViewData")
                    .getConstructor(text, int.class, int.class).newInstance(data, icon, tint);
            list.add(Math.min(1, list.size()), row);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.e(TAG, "Could not add the settings row", e);
        }
    }

    /** Replaces the click on the RateUs block. */
    public static void open() {
        Activity activity = MaterialYou.resumedActivity();
        if (activity == null || activity.isFinishing()) return;
        activity.runOnUiThread(() -> show(activity));
    }

    private static void show(Activity activity) {
        LayoutInflater inflater = LayoutInflater.from(activity);
        SharedPreferences prefs = MaterialYou.prefs(activity);
        boolean[] changed = {false};

        LinearLayout sheet = new LinearLayout(activity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setBackground(attrDrawable(activity, "appDialogBackground"));
        sheet.setPadding(dp(activity, 8), dp(activity, 16), dp(activity, 8), dp(activity, 24));

        TextView title = new TextView(activity);
        title.setText("Morphe");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(attrColor(activity, "appTextPrimaryColor"));
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        title.setPadding(0, 0, 0, dp(activity, 8));
        sheet.addView(title);

        sheet.addView(inflate(inflater, activity, "item_settings_top", sheet));
        for (int i = 0; i < ROWS.length; i++) {
            String key = ROWS[i][0];
            boolean available = MaterialYou.dynamicColorAvailable()
                    || !(key.equals(MaterialYou.ACCENTS) || key.equals(MaterialYou.SURFACES));
            View row = inflate(inflater, activity, "item_settings_checkbox", sheet);
            TextView name = row.findViewById(id(activity, "tvItemSettingsTitle"));
            TextView hint = row.findViewById(id(activity, "tvItemSettingsSubtitle"));
            CompoundButton box = row.findViewById(id(activity, "checkboxItemSettings"));
            name.setText(ROWS[i][1]);
            hint.setText(available ? ROWS[i][2] : "Needs Android 12 or newer.");
            hint.setVisibility(View.VISIBLE);
            if (i == ROWS.length - 1) row.findViewById(id(activity, "viewItemSettingsDivider")).setVisibility(View.GONE);

            box.setChecked(available && prefs.getBoolean(key, true));
            box.setEnabled(available);
            box.setOnCheckedChangeListener((button, checked) -> {
                prefs.edit().putBoolean(key, checked).apply();
                changed[0] = true;
            });
            if (available) row.setOnClickListener(v -> box.toggle());
            sheet.addView(row);
        }
        sheet.addView(inflate(inflater, activity, "item_settings_bottom", sheet));

        TextView note = new TextView(activity);
        note.setText("The app restarts when you close this sheet after a change.");
        note.setTextColor(attrColor(activity, "appTextHintColor"));
        note.setGravity(Gravity.CENTER_HORIZONTAL);
        note.setPadding(dp(activity, 16), dp(activity, 8), dp(activity, 16), 0);
        sheet.addView(note);

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(sheet);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.BOTTOM);
        }
        dialog.setOnDismissListener(d -> {
            if (changed[0]) restart(activity);
        });
        dialog.show();
    }

    /** View models cache colors they resolved from the theme, so a recreate is not enough: restart the process. */
    private static void restart(Activity activity) {
        Intent launch = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
        if (launch == null) {
            activity.recreate();
            return;
        }
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(launch);
        Runtime.getRuntime().exit(0);
    }

    private static View inflate(LayoutInflater inflater, Context context, String layout, ViewGroup parent) {
        return inflater.inflate(context.getResources().getIdentifier(layout, "layout", context.getPackageName()),
                parent, false);
    }

    private static int id(Context context, String name) {
        return context.getResources().getIdentifier(name, "id", context.getPackageName());
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static TypedArray attr(Context context, String name) {
        int attr = context.getResources().getIdentifier(name, "attr", context.getPackageName());
        return context.obtainStyledAttributes(new int[]{attr});
    }

    private static int attrColor(Context context, String name) {
        TypedArray array = attr(context, name);
        try {
            return array.getColor(0, Color.GRAY);
        } finally {
            array.recycle();
        }
    }

    private static android.graphics.drawable.Drawable attrDrawable(Context context, String name) {
        TypedArray array = attr(context, name);
        try {
            return array.getDrawable(0);
        } finally {
            array.recycle();
        }
    }
}
