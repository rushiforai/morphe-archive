package app.voidhack.extension.applemusic.menus;

import app.voidhack.extension.applemusic.shared.LibraryStrings;
import app.voidhack.extension.applemusic.shared.NavigationTabHelper;
import app.voidhack.extension.applemusic.settings.SettingsSection;

import android.app.Activity;
import android.app.AlertDialog;
import android.widget.LinearLayout;
import android.widget.Toast;

import app.voidhack.extension.applemusic.appearance.SettingsPage;
public final class MenuSettings {
    // Each preference key is paired with Apple's localized label for that destination.
    private static final String[][] NAVIGATION = NavigationTabHelper.NAVIGATION;
    private MenuSettings() {}

    public static String title(Activity activity) {
        return text(activity, "navigation");
    }

    private static String text(Activity activity, String key) {
        return activity.getString(LibraryStrings.id(activity, "string", "voidhack_menu_" + key));
    }

    private static String tabLabel(Activity activity, String[] tab) {
        return activity.getString(LibraryStrings.id(activity, "string", tab[1]));
    }

    public static void addMinimizedLeftTabRow(SettingsPage page, LinearLayout group, Runnable refresh) {
        NavigationTabHelper.addMinimizedLeftTabRow(page, group, refresh);
    }

    public static void open(Activity activity, Runnable refresh) {
        String[] keys = new String[NAVIGATION.length];
        boolean[] visible = new boolean[keys.length];
        String[] labels = new String[keys.length];
        for (int index = 0; index < keys.length; index++) {
            keys[index] = NAVIGATION[index][0];
            labels[index] = tabLabel(activity, NAVIGATION[index]);
            visible[index] = !NavigationTabHelper.hidden(keys[index]);
        }
        new AlertDialog.Builder(activity)
                .setTitle(title(activity))
                .setMultiChoiceItems(labels, visible, (dialog, index, checked) -> {
                    visible[index] = checked;
                    if (!anyVisible(visible)) {
                        visible[index] = true;
                        ((AlertDialog) dialog).getListView().setItemChecked(index, true);
                        Toast.makeText(activity, text(activity, "keep_one"), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    MenuVisibility.save(activity, keys, visible);
                    refresh.run();
                    Toast.makeText(activity, text(activity, "restart"), Toast.LENGTH_LONG).show();
                })
                .show();
    }

    public static void contributeSettings(SettingsSection section) {
        section.addEntry(title(section.activity), () -> open(section.activity, section.refresh));
    }

    private static boolean anyVisible(boolean[] visible) {
        for (boolean item : visible) if (item) return true;
        return false;
    }
}
