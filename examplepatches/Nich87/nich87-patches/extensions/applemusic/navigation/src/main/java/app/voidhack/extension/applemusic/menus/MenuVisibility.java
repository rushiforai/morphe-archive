package app.voidhack.extension.applemusic.menus;

import app.voidhack.extension.applemusic.shared.NavigationTabHelper;

import android.content.Context;
import android.content.SharedPreferences;

public final class MenuVisibility {
    private static volatile SharedPreferences preferences;

    private MenuVisibility() {}

    public static void initialize(Context context) {
        preferences = context.getSharedPreferences("voidhack_menu_visibility", Context.MODE_PRIVATE);
        NavigationTabHelper.initialize(context);
    }

    public static boolean hidden(String key) {
        SharedPreferences store = preferences;
        return store != null && store.getBoolean(key, false);
    }

    public static void save(Context context, String[] keys, boolean[] visible) {
        if (preferences == null) initialize(context);
        SharedPreferences.Editor editor = preferences.edit();
        for (int index = 0; index < keys.length; index++) {
            if (visible[index]) editor.remove(keys[index]);
            else editor.putBoolean(keys[index], true);
        }
        editor.apply();
    }
}
