package app.larptok.extension.custom;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;

import app.larptok.extension.LarptokLog;

/**
 * Switches TikTok's launcher icon between the icons the patch added: one activity-alias per
 * icon, exactly one of them enabled. The launcher picks up the change after a few seconds.
 */
public final class IconSwitcher {
    /** Kept in step with the patch's icon list. */
    public static final String[] KEYS = {"original", "gold", "white", "mono", "neon", "ocean", "sunset", "larptok",
            "money", "craft", "royale", "winter", "summer", "autumn", "spring"};
    /** Enabled in the manifest: the launcher shows it until another is picked. Kept in step with the patch. */
    public static final String DEFAULT = "larptok";
    public static final String[] LABELS = {"Original", "Gold", "Weiß", "Mono", "Neon", "Ozean", "Sunset", "Larptok",
            "Money", "Minecraft", "Fortnite", "Winter", "Sommer", "Herbst", "Frühling"};

    private IconSwitcher() {
    }

    private static ComponentName alias(Context context, String key) {
        String name = "app.larptok.icon." + Character.toUpperCase(key.charAt(0)) + key.substring(1);
        return new ComponentName(context.getPackageName(), name);
    }

    /** Whether the patch added the icons (an older build has no aliases). */
    public static boolean available(Context context) {
        try {
            context.getPackageManager().getActivityInfo(alias(context, KEYS[0]), PackageManager.MATCH_DISABLED_COMPONENTS);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean reconciled;

    /**
     * After an update that changed the default icon: an icon picked before stays the only one, the
     * new default (enabled by the manifest) is switched off next to it.
     */
    public static void reconcile(Context context) {
        if (reconciled || context == null) return;
        reconciled = true;
        try {
            PackageManager pm = context.getPackageManager();
            boolean picked = false;
            for (String key : KEYS) {
                if (!key.equals(DEFAULT) && pm.getComponentEnabledSetting(alias(context, key))
                        == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                    picked = true;
                    break;
                }
            }
            ComponentName fallback = alias(context, DEFAULT);
            if (picked && pm.getComponentEnabledSetting(fallback) != PackageManager.COMPONENT_ENABLED_STATE_DISABLED) {
                pm.setComponentEnabledSetting(fallback, PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP);
                app.larptok.extension.LarptokLog.i("App icon: kept the picked icon, default switched off");
            }
        } catch (Throwable t) {
            app.larptok.extension.LarptokLog.e("App icon: reconcile", t);
        }
    }

    /** The icon the launcher shows now. */
    public static String current(Context context) {
        PackageManager pm = context.getPackageManager();
        for (String key : KEYS) {
            if (pm.getComponentEnabledSetting(alias(context, key)) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                return key;
            }
        }
        return DEFAULT;
    }

    /** Enables [key]'s alias first, then disables every other, so there is always one icon. */
    public static void select(Context context, String key) {
        try {
            PackageManager pm = context.getPackageManager();
            pm.setComponentEnabledSetting(alias(context, key), PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP);
            for (String other : KEYS) {
                if (other.equals(key)) continue;
                int state = other.equals(DEFAULT) ? PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                        : PackageManager.COMPONENT_ENABLED_STATE_DEFAULT; // Off in the manifest.
                pm.setComponentEnabledSetting(alias(context, other), state, PackageManager.DONT_KILL_APP);
            }
            LarptokLog.i("App icon: " + key);
        } catch (Throwable t) {
            LarptokLog.e("Could not change the app icon", t);
        }
    }

    /** What [key]'s icon looks like, for the Hub. */
    public static Drawable preview(Context context, String key) {
        try {
            // The application's own icon stays TikTok's; only the aliases carry Larptok's.
            if ("original".equals(key)) return context.getPackageManager().getApplicationIcon(context.getPackageName());
            int id = context.getResources().getIdentifier("larptok_icon_" + key, "mipmap", context.getPackageName());
            return id == 0 ? null : context.getResources().getDrawable(id, context.getTheme());
        } catch (Throwable t) {
            return null;
        }
    }
}
