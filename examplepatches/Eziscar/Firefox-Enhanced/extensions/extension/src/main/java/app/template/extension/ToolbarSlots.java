package app.template.extension;

import android.app.Application;
import android.content.Context;

/** The user's choice of button for each place in the toolbar and navigation bar. */
public final class ToolbarSlots {
    private ToolbarSlots() {}

    static final String PREFS = "toolbar_slots";
    /** Firefox builds the navigation bar left to right and ends with the menu. */
    private static int position;

    public static Enum<?> nav(Enum<?> action) {
        if (action.name().equals("Menu")) {
            position = 0;
            return action;
        }
        int slot = position++;
        return slot < 4 ? chosen("nav_" + slot, action) : action;
    }

    public static Enum<?> bar(Enum<?> action, boolean shortcut) {
        if (shortcut) return chosen("bar_0", action);
        return action.name().equals("TabCounter") ? chosen("bar_1", action) : action;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Enum<?> chosen(String slot, Enum<?> usual) {
        try {
            Application app = (Application) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            String name = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(slot, "");
            if (name.isEmpty()) return usual;
            // The homepage has its own list of buttons, with other names for two of them.
            if (usual.getDeclaringClass().getSimpleName().equals("HomeToolbarAction")) {
                if (name.equals("Homepage")) name = "FakeHomepage";
                if (name.equals("Share")) name = "FakeShare";
                if (name.equals("Bookmark")) name = "FakeBookmark";
                if (name.equals("Translate")) name = "FakeTranslate";
            }
            return Enum.valueOf((Class) usual.getDeclaringClass(), name);
        } catch (Exception e) {
            return usual;
        }
    }
}
