package app.morphe.extension.syncforreddit.ultra;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;
import androidx.preference.Preference;

import app.morphe.extension.shared.Logger;

/**
 * Two settings rows that open the lists of the users a reader has painted and tagged.
 *
 * <p>The rows open {@link UsersPage}, a page of the settings drawn exactly as Sync's own list
 * sheet is. Holding the Paint or Tag chip on a profile still opens the sheet itself.
 *
 * <p><b>The lists are Sync's, and were always on the device.</b> Each is a searchable sheet of
 * names, with the paint's colour or the tag's words beside each one, and a name in it can be
 * changed, removed, or opened as a profile. Sync offered them from two rows on its Ultra screen,
 * which this bundle hides because the rest of that screen needs Sync's servers, and from a long
 * press on a profile's Paint or Tag chip, which nothing says is there. So the lists were
 * reachable and nobody could find them (issue #76).
 *
 * <p>The sheets' own classes are written into {@link #paintsSheet()} and {@link #tagsSheet()}
 * by the patch, which finds them by the words at the top of each. Sync's helper builds a sheet
 * from its class, so nothing else is needed to show one.
 *
 * @noinspection unused
 */
public final class PaintsAndTags {
    /** The row that opens the list of painted users. */
    private static final String PAINTS_KEY = "sync_up_users_painted";

    /** The row that opens the list of tagged users. */
    private static final String TAGS_KEY = "sync_up_users_tagged";

    /**
     * What a list's own menu offers that only ever spoke to Sync's servers.
     *
     * <p><i>Force refresh</i> asks those servers for the list again, and <i>Import local</i> sends
     * the list kept by an older version of Sync up to them. Neither touches what is on the
     * phone, and both fail where nothing answers. <i>Clear all</i> stays: the patch points it at
     * Sync's own clearing on the phone.
     */
    private static final String FORCE_REFRESH = "Force refresh";

    private static final String IMPORT_LOCAL = "Import local";

    private PaintsAndTags() {}

    /**
     * @return The sheet listing painted users. Written by the patch; null in a build where it
     *         was not.
     */
    @Nullable
    public static Class<?> paintsSheet() {
        return null;
    }

    /**
     * @return The sheet listing tagged users. Written by the patch; null in a build where it was
     *         not.
     */
    @Nullable
    public static Class<?> tagsSheet() {
        return null;
    }

    /** @return The sheet that asks whom to paint. Written by the patch. */
    @Nullable
    public static Class<?> paintAdder() {
        return null;
    }

    /** @return The sheet that adds or changes a tag. Written by the patch. */
    @Nullable
    public static Class<?> tagEditor() {
        return null;
    }

    /** @return Sync's "Clear all user paints?" confirmation. Written by the patch. */
    @Nullable
    public static Class<?> paintsClearer() {
        return null;
    }

    /** @return Sync's "Clear all user tags?" confirmation. Written by the patch. */
    @Nullable
    public static Class<?> tagsClearer() {
        return null;
    }

    /**
     * @return Whether a paint is drawn over a name at all.
     *
     *         <p>Answered yes by <i>Unlock Sync Ultra</i>, which is what draws one. Without it a
     *         list of paints would list colours nobody sees, so its row is not shown.
     */
    public static boolean paintsAreDrawn() {
        return false;
    }

    /**
     * @return Always yes. Put where a list's <i>Clear all</i> asks whether the copy is paid for,
     *         which otherwise says <i>TODO</i> and does nothing.
     */
    public static boolean yes() {
        return true;
    }

    /** Called as a settings screen finishes loading its rows, whichever screen that is. */
    public static void settle(pa.d screen) {
        try {
            ready(screen.y(PAINTS_KEY), paintsSheet(), UsersPage.PAINTED, paintsAreDrawn());
            ready(screen.y(TAGS_KEY), tagsSheet(), UsersPage.TAGGED, true);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "users: could not ready the rows: " + ex);
        }
    }

    private static void ready(@Nullable Preference row, @Nullable Class<?> sheet, int page,
                              boolean wanted) {
        if (row == null) {
            // Every other screen in the app, which is the ordinary case.
            return;
        }
        if (sheet == null || !wanted) {
            row.H0(false);
            return;
        }
        row.H0(true);
        row.A0(tapped -> {
            open(tapped.k(), sheet, page);
            return true;
        });
    }

    /**
     * Opens the page of the list, drawn like the sheet but filling the settings, the way a row
     * leading to a screen does. Only outside Sync's settings window, where there is no page to
     * open, is the sheet itself shown.
     */
    private static void open(Context context, Class<?> sheet, int page) {
        Activity where = activityOf(context);
        if (UsersPage.open(where, page)) {
            return;
        }
        FragmentManager manager = managerOf(where);
        if (manager == null) {
            Logger.printInfo(() -> "users: no window to show " + sheet.getSimpleName() + " on");
            return;
        }
        s9.g.f(sheet, manager);
        Logger.printDebug(() -> "users: showed " + sheet.getSimpleName());
    }

    /**
     * Takes out what a list's own menu offers that needs Sync's servers.
     *
     * <p>Called just before the menu is shown, with every entry already in it. The entries are
     * matched on their words, which Sync writes as literals rather than as string resources, so
     * they are the same in every language.
     */
    public static void onlyOnThePhone(Menu menu) {
        try {
            for (int at = 0; at < menu.size(); at++) {
                MenuItem item = menu.getItem(at);
                CharSequence title = item.getTitle();
                if (title == null) {
                    continue;
                }
                String words = title.toString();
                if (words.equals(FORCE_REFRESH) || words.startsWith(IMPORT_LOCAL)) {
                    item.setVisible(false);
                }
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "users: could not trim a list's menu: " + ex);
        }
    }

    @Nullable
    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) {
                return (Activity) context;
            }
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    /**
     * @return The activity's fragment manager, found by shape: androidx's accessor is renamed
     *         with everything else, and the framework's own answers a different type, so a public
     *         method taking nothing and answering this one is it.
     */
    @Nullable
    private static FragmentManager managerOf(@Nullable Activity where) {
        if (where == null) {
            return null;
        }
        for (java.lang.reflect.Method each : where.getClass().getMethods()) {
            if (each.getParameterTypes().length == 0
                    && FragmentManager.class.isAssignableFrom(each.getReturnType())) {
                try {
                    FragmentManager found = (FragmentManager) each.invoke(where);
                    if (found != null) {
                        return found;
                    }
                } catch (Throwable ignored) {
                    // Not that one. Try the next.
                }
            }
        }
        return null;
    }
}
