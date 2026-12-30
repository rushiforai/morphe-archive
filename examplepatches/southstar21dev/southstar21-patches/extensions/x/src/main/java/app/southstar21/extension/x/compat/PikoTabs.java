package app.southstar21.extension.x.compat;

import java.lang.reflect.Method;

/**
 * Piko's "NewX: Customize navigation bar" can put another page in a tab's place. Piko changes what X's own bar
 * draws for it, which ours doesn't draw, so this asks Piko for the same. Order and hidden tabs come with
 * X's own list, and a tap goes through X, where Piko takes it.
 */
public final class PikoTabs {
    private static final String CLASS = "app.morphe.extension.newx.misc.NavBarReplacement";

    private static boolean looked;
    private static Method icon, label, badge;

    private PikoTabs() {
    }

    private static synchronized boolean there() {
        if (looked) return icon != null;
        looked = true;
        try {
            Class<?> piko = Class.forName(CLASS);
            label = piko.getMethod("overrideLabel", Object.class, String.class);
            badge = piko.getMethod("shouldClearBadge", Object.class);
            icon = piko.getMethod("overrideIcon", Object.class, Object.class);
        } catch (Throwable t) {
            // Not in this app.
            icon = null;
        }
        return icon != null;
    }

    /** X's icon object of the page that is in {@code tab}'s place, or null for the tab itself. */
    public static Object icon(Object tab) {
        return there() ? ask(icon, null, tab, null) : null;
    }

    public static String label(Object tab, String own) {
        return there() ? (String) ask(label, own, tab, own) : own;
    }

    public static boolean hidesBadge(Object tab) {
        return there() && (Boolean) ask(badge, false, tab);
    }

    private static Object ask(Method what, Object otherwise, Object... with) {
        try {
            return what.invoke(null, with);
        } catch (Throwable t) {
            return otherwise;
        }
    }
}
