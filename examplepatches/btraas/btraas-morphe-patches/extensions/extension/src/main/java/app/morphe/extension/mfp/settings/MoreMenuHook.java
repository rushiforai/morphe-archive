package app.morphe.extension.mfp.settings;

import android.content.Context;
import android.content.Intent;

import java.util.List;

import app.morphe.extension.shared.Logger;

/**
 * Adds a Morphe settings entry to the More menu by reusing the
 * More menu item that is only shown in debug builds of the app.
 */
@SuppressWarnings({"unused", "unchecked", "rawtypes"})
public final class MoreMenuHook {
    private static final String MORPHE_MENU_ITEM = "DEBUG_MENU";

    /**
     * Injection point. Called after the More menu items are added.
     */
    public static void addMorpheItem(List list) {
        try {
            if (list.isEmpty()) return;
            Class enumClass = list.get(0).getClass();
            if (!enumClass.isEnum()) enumClass = enumClass.getSuperclass();
            Object item = Enum.valueOf(enumClass, MORPHE_MENU_ITEM);
            if (!list.contains(item)) list.add(item);
        } catch (Exception ex) {
            Logger.printException(() -> "addMorpheItem failure", ex);
        }
    }

    /**
     * Injection point. Called when a More menu item is clicked.
     *
     * @return If the click was handled.
     */
    public static boolean onItemClick(Enum<?> item, Context context) {
        if (item == null || !MORPHE_MENU_ITEM.equals(item.name())) return false;

        MorpheSettingsActivity.rememberNightMode(context);
        Intent intent = new Intent(context, MorpheSettingsActivity.class);
        if (!(context instanceof android.app.Activity)) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        context.startActivity(intent);
        return true;
    }
}
