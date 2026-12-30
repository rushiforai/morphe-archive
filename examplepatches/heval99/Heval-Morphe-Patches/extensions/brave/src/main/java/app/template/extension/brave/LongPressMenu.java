package app.template.extension.brave;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * "Choose long-press menu entries": hides the switched-off entries of Brave's menu for links, pictures, videos and pages,
 * and shows the list to choose from. Never throws into Brave's code; the stock menu is shown when something is unknown.
 */
public final class LongPressMenu {
    private static final String PREFS = "heval_brave_long_press_menu";
    private static final String KEY_HIDDEN = "hidden";
    private static final String TITLE = "heval_long_press_menu";

    private LongPressMenu() { }

    /** Called with the menu's groups right after Brave built them. */
    @SuppressWarnings("unchecked")
    public static List<?> filter(List<?> groups, Activity activity) {
        try {
            Set<String> hidden = hiddenKeys(activity);
            if (hidden.isEmpty()) return groups;
            Resources resources = activity.getResources();
            return LongPressMenuChoices.filter((List<Object>) groups, LongPressMenuChoices.hiddenNames(hidden),
                    entry -> nameOf(resources, entry));
        } catch (Throwable ignored) {
            return groups;
        }
    }

    private static String nameOf(Resources resources, Object entry) {
        try {
            return resources.getResourceEntryName(menuId(entry, null));
        } catch (Throwable ignored) {
            return null; // not a known entry: it stays
        }
    }

    /** The menu id of an entry. Filled in by the patch, which only uses the two parameter registers. */
    private static int menuId(Object entry, Object scratch) {
        return 0;
    }

    /** Title of the page menu row. */
    public static int titleId(Context context) {
        try {
            int id = context.getResources().getIdentifier(TITLE, "string", context.getPackageName());
            if (id != 0) return id;
        } catch (Throwable ignored) {
            // fall through
        }
        return android.R.string.untitled;
    }

    /** Called when the page menu row is chosen. */
    public static void choose(Activity activity) {
        try {
            boolean[] shown = LongPressMenuChoices.shown(hiddenKeys(activity));
            new AlertDialog.Builder(activity)
                    .setTitle("Show in long-press menu")
                    .setMultiChoiceItems(LongPressMenuChoices.labels(), shown, (dialog, which, on) -> shown[which] = on)
                    .setPositiveButton(android.R.string.ok, (dialog, which) -> save(activity, LongPressMenuChoices.hiddenKeys(shown)))
                    .setNeutralButton("Show all", (dialog, which) -> save(activity, Collections.emptySet()))
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        } catch (Throwable ignored) {
            // never break the menu
        }
    }

    private static Set<String> hiddenKeys(Context context) {
        return new HashSet<>(prefs(context).getStringSet(KEY_HIDDEN, Collections.emptySet()));
    }

    private static void save(Context context, Set<String> hidden) {
        try {
            prefs(context).edit().putStringSet(KEY_HIDDEN, hidden).apply();
        } catch (Throwable ignored) {
            // the earlier choice stays
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
