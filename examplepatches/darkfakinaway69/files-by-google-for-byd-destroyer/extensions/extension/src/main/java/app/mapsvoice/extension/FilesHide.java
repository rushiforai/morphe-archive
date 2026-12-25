package app.mapsvoice.extension;

import android.content.Context;
import android.content.res.Resources;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.PopupMenu;

/**
 * Hides Files by Google's Safe folder menu entries ("Move to Safe folder", "Move out of Safe folder", "Show/Hide Safe
 * folder"), for the "Disable Safe folder" patch. The patch sends every menu inflate and every MenuItem.setVisible in
 * Files through here, so these entries stay hidden even when Files shows them later.
 */
@SuppressWarnings("unused")
public final class FilesHide {
    private static final String[] SAFE_FOLDER_ITEMS = {
            "move_into_safe_folder", "move_out_of_safe_folder", "show_hide_safe_folder_option",
    };
    private static final String FILES_PACKAGE = "com.google.android.apps.nbu.files";

    private static int[] hiddenIds;
    /** Set while inflateMenu runs the inflater's own code, so the patched inflate doesn't come back here. */
    private static final ThreadLocal<Boolean> inflating = new ThreadLocal<>();

    private FilesHide() {
    }

    public static MenuItem setVisible(MenuItem item, boolean visible) {
        return item.setVisible(visible && !isHidden(item));
    }

    /** Start of setVisible in Files' own menu item classes: the visibility to use. */
    public static boolean visible(MenuItem item, boolean visible) {
        return visible && !isHidden(item);
    }

    /**
     * Start of inflate(int, Menu) in Files' own MenuInflater classes. True: done here (inflated, Safe folder entries
     * hidden), the method returns. False: this is the inflater's own run, from here, and its code goes on.
     */
    public static boolean inflateMenu(MenuInflater inflater, int menuRes, Menu menu) {
        if (inflating.get() != null) return false;
        inflating.set(Boolean.TRUE);
        try {
            inflater.inflate(menuRes, menu);
        } finally {
            inflating.remove();
        }
        hideIn(menu);
        return true;
    }

    public static void inflate(MenuInflater inflater, int menuRes, Menu menu) {
        inflater.inflate(menuRes, menu);
        hideIn(menu);
    }

    public static void inflate(PopupMenu popup, int menuRes) {
        popup.inflate(menuRes);
        hideIn(popup.getMenu());
    }

    private static void hideIn(Menu menu) {
        if (menu == null) return;
        try {
            for (int i = 0; i < menu.size(); i++) {
                MenuItem item = menu.getItem(i);
                if (isHidden(item)) item.setVisible(false);
                if (item.hasSubMenu()) hideIn(item.getSubMenu());
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean isHidden(MenuItem item) {
        if (item == null) return false;
        int id = item.getItemId();
        if (id == 0 || id == -1) return false;
        for (int hidden : ids()) if (hidden == id) return true;
        return false;
    }

    private static int[] ids() {
        int[] ids = hiddenIds;
        if (ids != null) return ids;
        ids = new int[SAFE_FOLDER_ITEMS.length];
        try {
            Context context = (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            Resources res = context.getResources();
            for (int i = 0; i < ids.length; i++) {
                // The app's package name may be changed by other patches; its resources keep Files' own.
                int id = res.getIdentifier(SAFE_FOLDER_ITEMS[i], "id", FILES_PACKAGE);
                if (id == 0) id = res.getIdentifier(SAFE_FOLDER_ITEMS[i], "id", context.getPackageName());
                ids[i] = id;
            }
        } catch (Throwable t) {
            return new int[0];
        }
        hiddenIds = ids;
        return ids;
    }
}
