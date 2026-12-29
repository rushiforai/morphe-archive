package app.voidhack.extension.applemusic.library;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.widget.LinearLayout;
import android.widget.Toast;

import app.voidhack.extension.applemusic.appearance.ChoiceSettingsPage;
import app.voidhack.extension.applemusic.appearance.SettingsPage;
import app.voidhack.extension.applemusic.menus.MenuVisibility;

import java.util.ArrayList;
import java.util.List;

final class MenuSettings {
    // Each preference key is paired with Apple's localized label for that destination.
    private static final String[][] NAVIGATION = {
            {"nav_home", "listen_now", "top_level_home_page"},
            {"nav_new", "new_tab_name", "top_level_new_page"},
            {"nav_radio", "radio", "top_level_radio_page"},
            {"nav_library", "setting_library", "top_level_library_page"},
            {"nav_search", "search", "top_level_search_page"}
    };
    private MenuSettings() {}

    static String title(Activity activity) {
        return text(activity, "navigation");
    }

    private static String text(Activity activity, String key) {
        return activity.getString(LibraryStrings.id(activity, "string", "voidhack_menu_" + key));
    }

    private static String tabLabel(Activity activity, String[] tab) {
        return activity.getString(LibraryStrings.id(activity, "string", tab[1]));
    }

    static void addMinimizedLeftTabRow(SettingsPage page, LinearLayout group, Runnable refresh) {
        Activity activity = page.activity;
        SharedPreferences preferences = PatchSettings.appearancePreferences(activity);
        String title = PatchSettings.label(activity, "minimized_left_tab");
        List<String> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        entries.add("");
        labels.add(PatchSettings.label(activity, "current_tab"));
        for (String[] tab : NAVIGATION) {
            if (MenuVisibility.hidden(tab[0])) continue;
            entries.add(tab[2]);
            labels.add(tabLabel(activity, tab));
        }
        String saved = preferences.getString(PatchSettings.MINIMIZED_LEFT_TAB, "");
        int selected = Math.max(0, entries.indexOf(saved));
        page.addActionRow(group, title, labels.get(selected), () -> {
            ChoiceSettingsPage picker = new ChoiceSettingsPage(activity, title, PatchSettings.backLabel(activity),
                    labels, selected, PatchSettings.label(activity, "minimized_left_tab_hint"),
                    index -> preferences.edit().putString(PatchSettings.MINIMIZED_LEFT_TAB, entries.get(index)).apply());
            picker.dialog.setOnDismissListener(dialog -> refresh.run());
        });
    }

    static void open(Activity activity, Runnable refresh) {
        String[] keys = new String[NAVIGATION.length];
        boolean[] visible = new boolean[keys.length];
        String[] labels = new String[keys.length];
        for (int index = 0; index < keys.length; index++) {
            keys[index] = NAVIGATION[index][0];
            labels[index] = tabLabel(activity, NAVIGATION[index]);
            visible[index] = !MenuVisibility.hidden(keys[index]);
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

    private static boolean anyVisible(boolean[] visible) {
        for (boolean item : visible) if (item) return true;
        return false;
    }
}
