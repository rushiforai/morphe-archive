package app.voidhack.extension.applemusic.library;

import android.app.Activity;
import android.app.AlertDialog;
import android.util.Log;
import android.widget.Toast;

import app.voidhack.extension.applemusic.menus.MenuVisibility;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class MenuSettings {
    // Each preference key is paired with Apple's localized label for that destination.
    private static final String[][] NAVIGATION = {
            {"nav_home", "listen_now"}, {"nav_new", "new_tab_name"}, {"nav_radio", "radio"},
            {"nav_library", "setting_library"}, {"nav_search", "search"}
    };
    private MenuSettings() {}

    public static List<?> withMenus(List<?> items) {
        Activity activity = LibrarySettings.activity();
        if (activity == null || activity.isFinishing()) return items;
        try {
            String title = text(activity, "navigation");
            Object action = LibrarySettings.settingsAction(title, () -> open(title));
            Object category = MusicReflection.create("com.apple.android.music.settings2.model.b$a",
                    text(activity, "title"), Collections.singletonList(action), null, 58);
            List<Object> result = new ArrayList<>(items);
            result.add(Math.min(1, result.size()), category);
            return result;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            Log.w("AppleMusicMenus", "Could not create menu settings", exception);
            return items;
        }
    }

    private static String text(Activity activity, String key) {
        return activity.getString(LibraryStrings.id(activity, "string", "voidhack_menu_" + key));
    }

    private static void open(String title) {
        Activity activity = LibrarySettings.activity();
        if (activity == null || activity.isFinishing()) return;
        String[] keys = new String[NAVIGATION.length];
        boolean[] visible = new boolean[keys.length];
        String[] labels = new String[keys.length];
        for (int index = 0; index < keys.length; index++) {
            keys[index] = NAVIGATION[index][0];
            labels[index] = activity.getString(LibraryStrings.id(activity, "string", NAVIGATION[index][1]));
            visible[index] = !MenuVisibility.hidden(keys[index]);
        }
        new AlertDialog.Builder(activity)
                .setTitle(title)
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
                    Toast.makeText(activity, text(activity, "restart"), Toast.LENGTH_LONG).show();
                })
                .show();
    }

    private static boolean anyVisible(boolean[] visible) {
        for (boolean item : visible) if (item) return true;
        return false;
    }
}
