package app.morphe.extension.syncforreddit.ui.feedback;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;

import androidx.annotation.Nullable;
import androidx.preference.Preference;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.settings.SettingsRows;

/**
 * The way in that does not need a post in front of you.
 *
 * <p>Every other entry point hangs off something being looked at, which is right for a picture
 * that will not load and useless for the app closing on startup. This row sits in the settings,
 * where it can be found on purpose, and offers the things that go wrong with the app itself.
 *
 * <p>The row is declared in Sync's own settings XML and left hidden there, which is how this
 * bundle adds a row without the app having to know about it. A screen that does not hold it is
 * left alone.
 *
 * @noinspection unused
 */
public final class ProblemSettings {
    /** What the row is called in `cat_root.xml`, and the only place it is looked up by. */
    private static final String KEY = "sync_up_report_problem";

    /**
     * The toggle, which is on a screen of its own.
     *
     * <p><b>Not beside the row any more.</b> Every row on the main settings screen is a way in
     * to another screen, so a bare switch among them read as a setting belonging to nothing —
     * it carries no icon either, a switch having no room for one, which made it look more
     * adrift still. It is on *Everything else* now, with the rest of what this bundle adds
     * there, so the two are looked up one at a time rather than together.
     */
    private static final String IN_MENUS = "sync_up_report_in_menus";

    private ProblemSettings() {}

    /** Called as a settings screen finishes loading its rows, whichever screen that is. */
    public static void settle(pa.d screen) {
        try {
            // On a different screen from the row, so neither may stand in for the other: an
            // early return on the row not being there left the toggle hidden for good.
            Preference inMenus = screen.y(IN_MENUS);
            if (inMenus != null) {
                inMenus.H0(true);
            }

            Preference row = screen.y(KEY);
            if (row == null) {
                // Every other screen in the app, which is the ordinary case.
                return;
            }
            row.H0(true);
            // It is the one row of ours among Sync's own ways in to a screen, which draw their
            // icons from a layout of Sync's rather than the preference library's.
            SettingsRows.alignWithSyncsOwn(row);
            row.A0(tapped -> {
                Activity where = activityOf(tapped.k());
                if (where != null) {
                    Problems.offerHere(where, Problems.Area.APP, null);
                }
                return true;
            });
            Logger.printDebug(() -> "problem: the settings row is ready");
        } catch (Throwable ex) {
            Logger.printInfo(() -> "problem: could not ready the settings row: " + ex);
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
}
