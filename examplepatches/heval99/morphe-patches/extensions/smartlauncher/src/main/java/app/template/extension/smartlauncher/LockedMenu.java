package app.template.extension.smartlauncher;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "App menu while locked" (#311). While editing is locked, a long press on an app shows the lock sheet, or the app's
 * shortcuts alone when it has some. With the switch on, the two long press handlers ask {@link #staysLocked} and open the
 * menu for apps, and the menu asks {@link #keep} which rows it may show. Rows that change the home screen or the drawer
 * stay out, and the lock itself is never touched, so everything else that reads it (drag, widgets, folders) is still
 * locked. Every error means "locked", as in the stock app.
 */
@SuppressWarnings("unused")
public final class LockedMenu {
    /** The Patch settings id; AppMenuWhileLockedPatch.kt registers the same one. */
    static final String ID = "smartlauncher.menu_while_locked";

    /** The last menu that kept rows, and those rows, which the menu itself holds. Menus are only built on the main thread. */
    private static WeakReference<Object> lastMenu = new WeakReference<>(null);
    private static WeakReference<List<Object>> lastRows = new WeakReference<>(null);

    private LockedMenu() {
    }

    /** Called by both long press handlers with the lock they just read and the pressed item. */
    public static boolean staysLocked(boolean locked, Object item) {
        if (!locked) return false;
        try {
            return !HevalSettings.isEnabled(ID) || !isApp(item);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(ID, failure);
            return true;
        }
    }

    /**
     * Called by the menu, only while editing is locked, with the rows it is about to drop: first the icons beside the title,
     * then the rows below it. Returns what to show, or null for the stock empty list.
     */
    public static List<Object> keep(Object menu, List<?> rows) {
        try {
            if (rows == null || !HevalSettings.isEnabled(ID)) return null;
            return orLast(menu, filter(rows, new Rows() {
                @Override
                public boolean isAllowed(Object row) {
                    return LockedMenu.isAllowed(label(row));
                }
            }));
        } catch (Throwable failure) {
            HevalSettings.reportFailure(ID, failure);
            return null;
        }
    }

    /**
     * The menu draws its title icons only together with a row, and closes when it has neither rows, shortcuts nor
     * notifications. A home icon keeps no row, only Get details beside the title, so that one becomes its row.
     */
    static List<Object> orLast(Object menu, List<Object> kept) {
        if (kept.isEmpty()) {
            List<Object> last = lastMenu.get() == menu ? lastRows.get() : null;
            return last != null ? last : kept;
        }
        lastMenu = new WeakReference<>(menu);
        lastRows = new WeakReference<>(kept);
        return kept;
    }

    interface Rows {
        boolean isAllowed(Object row);
    }

    static List<Object> filter(List<?> rows, Rows rule) {
        List<Object> kept = new ArrayList<>();
        for (Object row : rows) {
            if (row != null && rule.isAllowed(row)) kept.add(row);
        }
        return kept;
    }

    /** Placeholder: the patch makes it say whether a long-pressed home or drawer item is an app. */
    static boolean isApp(Object item) {
        throw new IllegalStateException("App menu while locked: isApp was not patched");
    }

    /** Placeholder: the patch makes it return the string resource id of a menu row's label, 0 for anything else. */
    static int label(Object row) {
        throw new IllegalStateException("App menu while locked: label was not patched");
    }

    /** Placeholder: the patch makes it answer true for the labels of the rows that change nothing in the layout. */
    static boolean isAllowed(int label) {
        throw new IllegalStateException("App menu while locked: isAllowed was not patched");
    }
}
