package app.ezorith.extension.bing;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.TypedArray;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/**
 * "Morphe Settings" in Bing's settings, under Advanced: an on/off switch for each applied patch.
 * <p>
 * Patches call {@link #isEnabled(String)} before changing the app's behavior, and register their
 * key in {@link #registerPatches()} so that only applied patches are listed.
 */
@SuppressWarnings("unused")
public final class MorpheSettings {

    /** The settingName of the settings row the patch adds. */
    public static final String SETTING_NAME = "morphe_settings";

    public static final String TITLE = "Morphe Settings";

    private static final String PREFERENCES_NAME = "morphe_settings";

    /** Key, title and description of every patch that can be switched off. */
    private static final String[][] PATCHES = {
            {
                    "remove_wallpaper_watermark",
                    "Remove wallpaper watermark",
                    "Hide the Bing logo in the bottom-right corner of the live wallpaper.",
            },
            {
                    "center_wallpaper",
                    "Center wallpaper",
                    "Center the live wallpaper instead of aligning it to the left edge.",
            },
            {
                    "always_show_todays_image",
                    "Always show today's image",
                    "Show Bing's image of the day instead of cycling back through the past week.",
            },
    };

    private static Context applicationContext;

    private MorpheSettings() {
    }

    private static final java.util.Set<String> INCLUDED_PATCHES = new java.util.HashSet<>();

    private static boolean includedPatchesRegistered;

    /**
     * Each applied patch adds a call to {@link #include(String)} with its key at the start of
     * this method. It returns a value only so the compiled method has a register to use.
     */
    private static Object registerPatches() {
        return null;
    }

    public static void include(String key) {
        INCLUDED_PATCHES.add(key);
    }

    /** Whether the patch with this key was applied. */
    private static synchronized boolean isIncluded(String key) {
        if (!includedPatchesRegistered) {
            includedPatchesRegistered = true;
            registerPatches();
        }
        return INCLUDED_PATCHES.contains(key);
    }

    /** Whether the user left this patch switched on. Patches are on unless switched off. */
    public static boolean isEnabled(String key) {
        try {
            SharedPreferences preferences = getPreferences(null);
            return preferences == null || preferences.getBoolean(key, true);
        } catch (Exception e) {
            return true;
        }
    }

    /** Icon of the settings row: Bing's own settings gear, or none if it can't be found. */
    public static Integer getIconResId() {
        try {
            Context context = getApplicationContext(null);
            if (context == null) return null;
            int id = context.getResources()
                    .getIdentifier("sapphire_ic_settings", "drawable", context.getPackageName());
            return id == 0 ? null : id;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Called first when a settings row is clicked.
     *
     * @return true if the click was handled here and Bing should ignore it.
     */
    public static boolean onSettingClick(View view, String settingName) {
        if (!SETTING_NAME.equals(settingName) || view == null) return false;
        try {
            showDialog(view.getContext());
        } catch (Exception e) {
            android.util.Log.e("MorpheSettings", "Could not show Morphe Settings", e);
        }
        return true;
    }

    private static void showDialog(Context context) {
        SharedPreferences preferences = getPreferences(context);
        float density = context.getResources().getDisplayMetrics().density;
        int padding = Math.round(24 * density);

        LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(padding, Math.round(8 * density), padding, Math.round(8 * density));

        int secondaryTextColor = getSecondaryTextColor(context);
        int shown = 0;
        for (String[] patch : PATCHES) {
            final String key = patch[0];
            if (!isIncluded(key)) continue;
            shown++;

            Switch toggle = new Switch(context);
            toggle.setText(patch[1]);
            toggle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            toggle.setChecked(preferences == null || preferences.getBoolean(key, true));
            toggle.setPadding(0, Math.round(12 * density), 0, 0);
            toggle.setOnCheckedChangeListener((button, checked) -> {
                if (preferences != null) preferences.edit().putBoolean(key, checked).apply();
            });
            list.addView(toggle);

            TextView description = new TextView(context);
            description.setText(patch[2]);
            description.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            description.setTextColor(secondaryTextColor);
            description.setPadding(0, Math.round(2 * density), Math.round(56 * density), Math.round(8 * density));
            list.addView(description);
        }

        TextView note = new TextView(context);
        note.setText(shown == 0
                ? "No patches with settings were applied."
                : "Wallpaper changes apply the next time Bing sets the wallpaper.");
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        note.setTextColor(secondaryTextColor);
        note.setPadding(0, Math.round(12 * density), 0, 0);
        list.addView(note);

        ScrollView scrollView = new ScrollView(context);
        scrollView.addView(list);

        new AlertDialog.Builder(context, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(TITLE)
                .setView(scrollView)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private static int getSecondaryTextColor(Context context) {
        TypedArray attributes = context.obtainStyledAttributes(
                android.R.style.Theme_DeviceDefault_Dialog_Alert,
                new int[]{android.R.attr.textColorSecondary});
        try {
            return attributes.getColor(0, 0xFF888888);
        } finally {
            attributes.recycle();
        }
    }

    private static SharedPreferences getPreferences(Context context) {
        Context applicationContext = getApplicationContext(context);
        if (applicationContext == null) return null;
        return applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    private static Context getApplicationContext(Context context) {
        if (applicationContext == null) {
            if (context != null) {
                applicationContext = context.getApplicationContext();
            } else {
                try {
                    applicationContext = (Context) Class.forName("android.app.ActivityThread")
                            .getMethod("currentApplication")
                            .invoke(null);
                } catch (Exception ignored) {
                    // Not available: callers fall back to defaults.
                }
            }
        }
        return applicationContext;
    }
}
