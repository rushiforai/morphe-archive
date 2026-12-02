package app.glassworks.extension.tidal.settings;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.util.Log;

/**
 * The app's name and icon in the launcher. The "App name and icon" patch adds one launcher entry
 * (activity alias) per name and icon, with only TIDAL's own enabled; choosing another enables its
 * entry and disables the rest. The choice is kept by Android, so it needs no preference.
 * <p>
 * The names and order must match {@code AppBrandingPatch.kt}.
 */
final class AppBranding {

    private static final String TAG = "Glassworks";

    static final String[] NAME_LABELS = {"TIDAL", "Glassworks", "TIDAL Glassworks"};
    static final String[] ICON_LABELS = {"Original", "Inverted", "Aurora", "Frosted"};

    private static final String[] NAME_IDS = {"Tidal", "Glassworks", "TidalGlassworks"};
    private static final String[] ICON_IDS = {"Original", "Inverted", "Aurora", "Frosted"};

    /** TIDAL's own launcher entry, used for the default name and icon. */
    private static final String ORIGINAL_ALIAS = "com.aspiro.wamp.LoginFragmentActivity";

    private AppBranding() {
    }

    static int getNameIndex(Context context) {
        return Math.max(0, current(context)) / ICON_IDS.length;
    }

    static int getIconIndex(Context context) {
        return Math.max(0, current(context)) % ICON_IDS.length;
    }

    static void setName(Context context, int nameIndex) {
        select(context, nameIndex, getIconIndex(context));
    }

    static void setIcon(Context context, int iconIndex) {
        select(context, getNameIndex(context), iconIndex);
    }

    private static String aliasName(int nameIndex, int iconIndex) {
        return nameIndex == 0 && iconIndex == 0 ? ORIGINAL_ALIAS
                : "app.glassworks.launcher." + NAME_IDS[nameIndex] + ICON_IDS[iconIndex];
    }

    /**
     * Turns TIDAL's launcher entry back on if no entry is enabled, such as when an update removed
     * the chosen one. Called when the app starts.
     */
    static void ensureLauncherEntry(Context context) {
        if (current(context) < 0) {
            select(context, 0, 0);
        }
    }

    /** Index ({@code name * icons + icon}) of the enabled launcher entry, or -1 if none is. */
    private static int current(Context context) {
        PackageManager packageManager = context.getPackageManager();
        for (int name = 0; name < NAME_IDS.length; name++) {
            for (int icon = 0; icon < ICON_IDS.length; icon++) {
                int state;
                try {
                    state = packageManager.getComponentEnabledSetting(
                            new ComponentName(context, aliasName(name, icon)));
                } catch (Exception e) {
                    continue;
                }
                // Only TIDAL's entry is enabled by default; the others are disabled in the manifest.
                boolean enabled = state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                        || (state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && name == 0 && icon == 0);
                if (enabled) {
                    return name * ICON_IDS.length + icon;
                }
            }
        }
        return -1;
    }

    private static void select(Context context, int nameIndex, int iconIndex) {
        PackageManager packageManager = context.getPackageManager();
        String selected = aliasName(nameIndex, iconIndex);
        try {
            // Enable the new entry first, so there is always one in the launcher.
            packageManager.setComponentEnabledSetting(new ComponentName(context, selected),
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
            for (int name = 0; name < NAME_IDS.length; name++) {
                for (int icon = 0; icon < ICON_IDS.length; icon++) {
                    String alias = aliasName(name, icon);
                    if (!alias.equals(selected)) {
                        packageManager.setComponentEnabledSetting(new ComponentName(context, alias),
                                PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Could not change the launcher entry", e);
        }
    }
}
