package app.morphe.extension.yahoofantasy.settings;

import android.app.Activity;
import android.content.Context;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Logger;

/**
 * Adds a "Morphe settings" row to the app's Settings screen.
 */
@SuppressWarnings({"unused", "unchecked", "rawtypes"})
public final class SettingsRowHook {
    private static final String ROW_TITLE = "Morphe settings";

    /**
     * The class of a plain row of the Settings screen, with a (String title, Runnable onClick)
     * constructor. Modified during patching.
     */
    private static String rowClass() {
        return "";
    }

    /**
     * Injection point. Called when the presenter of the Settings screen has built its list.
     */
    public static void addMorpheRow(Object presenter) {
        try {
            Class<?> row = Class.forName(rowClass(), true, presenter.getClass().getClassLoader());
            Constructor<?> constructor = row.getDeclaredConstructor(String.class, Runnable.class);

            List list = null;
            Context context = null;
            for (Field field : presenter.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                Object value = field.get(presenter);
                if (value instanceof ArrayList && !((ArrayList) value).isEmpty()
                        && row.isInstance(((ArrayList) value).get(0))) {
                    list = (List) value;
                } else if (value instanceof Activity) {
                    context = (Context) value;
                }
            }
            if (list == null || context == null) {
                Logger.printDebug(() -> "Settings list or context not found");
                return;
            }
            final Context finalContext = context;
            Runnable open = () -> MorpheSettingsActivity.open(finalContext);
            list.add(Math.min(1, list.size()), constructor.newInstance(ROW_TITLE, open));
        } catch (Exception ex) {
            Logger.printException(() -> "addMorpheRow failure", ex);
        }
    }
}
