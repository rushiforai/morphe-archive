package app.morphe.extension.syncforreddit.ui.actions;

import android.app.Activity;
import android.content.Context;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * Actions of our own, offered anywhere Sync offers one of its own.
 *
 * <p>Sync keeps its actions as a numbered table — `ActionsManager` answers what each number is
 * called, which icon it draws with and whether the reader left it turned on — and everything that
 * offers an action stores only the number. Both of this bundle's own action lists, the floating
 * button's extra actions and the navigation bar's buttons, already work that way.
 *
 * <p>So an action of ours is simply a number the table has never heard of. The three questions
 * are answered here before Sync is asked, and what carries an action out is answered the same
 * way. <b>Sync throws `RuntimeException("Unknown action")` for a number it does not know</b>, so
 * every one of those answers has to come first rather than fall through.
 *
 * <p>Ours start at {@link #FIRST}, far above anything Sync numbers, so the two can never collide
 * however many actions either side grows.
 *
 * <p>Adding one is three lines: a number here, a case in each of the three answers, and
 * something to do in {@link #perform}. It then appears in every list of ours without those lists
 * knowing anything about it.
 *
 * @noinspection unused
 */
public final class SyncUpActions {
    /** Where ours begin. Sync's own stop in the twenties and have for every version of it. */
    public static final int FIRST = 1000;

    /** Reporting a problem with Sync, or with the patches. */
    public static final int REPORT_A_PROBLEM = FIRST;

    /** Sorting the feed in front, as its toolbar's sort button does (issue #84). */
    public static final int SORT_POSTS = FIRST + 1;

    private SyncUpActions() {}

    /** @return Whether this number is one of ours rather than one of Sync's. */
    public static boolean ours(int action) {
        return action >= FIRST;
    }

    /**
     * @return What the action is called, or null where it is not ours. A line break is where
     *         Sync breaks a name across two lines, which is what the bar and the sheet both do.
     */
    @Nullable
    public static String nameOf(int action) {
        if (action == REPORT_A_PROBLEM) {
            return "Report a\nproblem";
        }
        if (action == SORT_POSTS) {
            return "Sort\nposts";
        }
        return null;
    }

    /**
     * @return The drawable to draw it with, or 0 where it is not ours.
     *         <p>A real vector that Sync still draws itself, so the resource shrinker left it
     *         whole — and a bar tints an action's icon from the colours it is handed, so one
     *         with a flat fill still follows the theme there.
     */
    public static int iconOf(int action) {
        if (!ours(action)) {
            return 0;
        }
        try {
            Context context = Utils.getContext();
            if (context == null) {
                return 0;
            }
            // Sort is the toolbar's own icon, which the icon sets draw as theirs.
            String name = action == SORT_POSTS ? "outline_sort_24" : "outline_report_24";
            return context.getResources().getIdentifier(
                    name, "drawable", context.getPackageName());
        } catch (Throwable ex) {
            Logger.printInfo(() -> "actions: no icon for " + action + ": " + ex);
            return 0;
        }
    }

    /**
     * Carries one of ours out.
     *
     * @return Whether it was ours, in which case Sync must not go on to look the number up.
     */
    public static boolean perform(Activity where, int action) {
        if (!ours(action)) {
            return false;
        }
        try {
            if (action == REPORT_A_PROBLEM && where != null) {
                app.morphe.extension.syncforreddit.ui.feedback.Problems.offerHere(
                        where,
                        app.morphe.extension.syncforreddit.ui.feedback.Problems.Area.APP,
                        null);
            } else if (action == SORT_POSTS) {
                app.morphe.extension.syncforreddit.ui.sort.Sorts.posts(where);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "actions: could not carry out " + action + ": " + ex);
        }
        // Ours either way: a number Sync has never heard of must not reach its own lookup.
        return true;
    }
}
