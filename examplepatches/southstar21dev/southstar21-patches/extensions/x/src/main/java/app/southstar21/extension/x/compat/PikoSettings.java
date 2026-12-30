package app.southstar21.extension.x.compat;

import java.lang.reflect.Method;

/** Piko's settings for the new X, through its own list of them: only what its patches put into this app is on it. */
final class PikoSettings {
    private static final String CLASS = "app.morphe.extension.crimera.settings.SettingsRegistry";

    private static boolean looked;
    private static Method registered, bool, text;

    private PikoSettings() {
    }

    private static synchronized boolean there() {
        if (looked) return text != null;
        looked = true;
        try {
            // Only there with Piko's patches for the new X; its other extensions share the list's class.
            Class.forName("app.morphe.extension.newx.settings.NewXSettingsActivity", false, PikoSettings.class.getClassLoader());
            Class<?> list = Class.forName(CLASS);
            registered = list.getMethod("isRegistered", String.class);
            bool = list.getMethod("getBooleanOrDefault", String.class, boolean.class);
            text = list.getMethod("getStringOrDefault", String.class, String.class);
        } catch (Throwable t) {
            text = null;
        }
        return text != null;
    }

    private static boolean lookedAtDrawer;
    private static Method drawerTitle;

    /** The name of Piko's own row in X's sidebar, or null while it has none there. */
    static String drawerTitle() {
        try {
            if (!lookedAtDrawer) {
                lookedAtDrawer = true;
                if (there()) {
                    drawerTitle = Class.forName("app.morphe.extension.newx.misc.DrawerTabOpener").getMethod("getPikoSettingsTitle");
                }
            }
            return drawerTitle == null ? null : (String) drawerTitle.invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }

    static boolean installed() {
        return there();
    }

    /** Whether the patch that brings the setting {@code id} is in this app. */
    static boolean has(String id) {
        try {
            return there() && (Boolean) registered.invoke(null, id);
        } catch (Throwable t) {
            return false;
        }
    }

    static boolean on(String id) {
        try {
            return has(id) && (Boolean) bool.invoke(null, id, false);
        } catch (Throwable t) {
            return false;
        }
    }

    static String text(String id, String otherwise) {
        try {
            return has(id) ? (String) text.invoke(null, id, otherwise) : otherwise;
        } catch (Throwable t) {
            return otherwise;
        }
    }
}
