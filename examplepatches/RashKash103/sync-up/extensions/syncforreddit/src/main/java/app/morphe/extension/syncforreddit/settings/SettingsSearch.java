package app.morphe.extension.syncforreddit.settings;

import android.content.Context;
import android.content.res.Resources;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * What the settings search needs that cannot be written down at patch time.
 *
 * <p><b>Sync's search reaches a fixed list of twenty-five screens and nothing else.</b> Its
 * index is built by walking each of those screens' XML, and every screen this bundle writes --
 * the mirrors, the translation screen, the redirect screens -- is simply not on that list, so a
 * reader searching for a row of ours on one of them is told there is no such setting. Two of
 * Sync's own screens are off the list as well, and this bundle put rows on both: the client
 * credentials on <i>Everything else</i>, and <i>Log out on exit</i> on <i>Privacy</i>, a row
 * that was shipped inside a category nothing ever made visible.
 *
 * <p>The patch adds a screen to that index by calling Sync's own two methods -- the one that
 * reads a screen's rows into a list, and the one that searches a list -- once more per screen.
 * Both take a resource id and a list, and <b>neither can be written down</b>: a resource this
 * bundle adds has no id until the table is rebuilt, so there is nothing for the patch to
 * compile against. Everything here is therefore looked up by name at the moment it is wanted.
 *
 * @noinspection unused
 */
public final class SettingsSearch {
    /** One list per screen, which Sync fills once and then searches on every keystroke. */
    private static final Map<String, ArrayList<Object>> LISTS = new HashMap<>();

    private SettingsSearch() {}

    /**
     * @return The list for this screen, emptied first.
     *
     *         <p>Emptied because the screen that holds the search is built afresh every time it
     *         is opened, and the rows are read into the list as it is built -- so a list kept
     *         from last time would hand the reader every row twice.
     */
    public static ArrayList<Object> emptied(String screen) {
        ArrayList<Object> rows = found(screen);
        rows.clear();
        return rows;
    }

    /** @return The list for this screen as it stands, never null. */
    public static synchronized ArrayList<Object> found(String screen) {
        ArrayList<Object> rows = LISTS.get(screen);
        if (rows == null) {
            rows = new ArrayList<>();
            LISTS.put(screen, rows);
        }
        return rows;
    }

    /** @return The id of one of this bundle's own settings screens, by the name of its file. */
    public static int xmlFor(String screen) {
        return identifier(screen, "xml");
    }

    /**
     * @return Which screen of the settings this is, as the app numbers them.
     *
     *         <p>It is the number a row leading to the screen carries, so a search result that
     *         is tapped opens exactly what the row would have.
     */
    public static int modeFor(String integerName) {
        try {
            Resources resources = resources();
            int id = identifier(integerName, "integer");
            return id == 0 ? 0 : resources.getInteger(id);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "search: could not tell which screen " + integerName
                    + " is: " + ex);
            return 0;
        }
    }

    /**
     * @return A drawable to draw beside a result, which is <b>never</b> nothing.
     *
     *         <p>Sync draws a result's icon by loading the id it was handed and tinting it, with
     *         nothing in between, so an id of zero takes the whole search down rather than
     *         leaving one result plain. The patch only ever names a drawable it has already read
     *         -- most of the app's are stubs the resource shrinker left behind -- and this
     *         answers with one of the framework's own if even that is gone.
     */
    public static int iconFor(String drawableName) {
        int id = identifier(drawableName, "drawable");
        if (id != 0) {
            try {
                if (resources().getDrawable(id) != null) {
                    return id;
                }
            } catch (Throwable ex) {
                Logger.printInfo(() -> "search: " + drawableName + " would not draw: " + ex);
            }
        }
        return android.R.drawable.ic_menu_preferences;
    }

    private static int identifier(String name, String kind) {
        try {
            Context context = Utils.getContext();
            return context == null
                    ? 0
                    : context.getResources().getIdentifier(name, kind, context.getPackageName());
        } catch (Throwable ex) {
            Logger.printInfo(() -> "search: could not find the " + kind + " " + name + ": " + ex);
            return 0;
        }
    }

    private static Resources resources() {
        return Utils.getContext().getResources();
    }
}
