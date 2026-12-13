package app.template.extension.telegram;

import android.app.Activity;
import android.content.Intent;
import android.widget.ImageView;
import android.view.View;
import java.lang.reflect.Field;
import java.util.ArrayList;

/** Native Telegram Settings row metadata and click bridge for Telegram 13.4.6. */
public final class MorpheSettingsEntry {
    private static final int SETTINGS_ROW_ID = 0x4d4f5250;
    private static final String SETTINGS_TITLE = "Morphe Settings";
    private static final String SETTINGS_SUBTITLE = "Automatic forwarding and custom options";

    private MorpheSettingsEntry() {
    }

    public static int nativeSettingsRowId() {
        return SETTINGS_ROW_ID;
    }

    public static int nativeSettingsIconResourceId() {
        return android.R.drawable.ic_menu_preferences;
    }

    public static String nativeSettingsTitle() {
        return SETTINGS_TITLE;
    }

    public static String nativeSettingsSubtitle() {
        return SETTINGS_SUBTITLE;
    }

    /** Insert the row immediately before Telegram's native Account row (ID 1). */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void insertBeforeAccountSettingsRow(ArrayList rows, Object morpheRow) {
        if (rows == null || morpheRow == null) return;
        try {
            Field idField = findField(morpheRow.getClass(), "d");
            if (idField == null || idField.getType() != Integer.TYPE) {
                throw new NoSuchFieldException("Telegram Settings row ID field d:I");
            }
            idField.setAccessible(true);
            for (Object existing : rows) {
                if (existing != null && morpheRow.getClass().isInstance(existing) &&
                        idField.getInt(existing) == SETTINGS_ROW_ID) {
                    return;
                }
            }
            for (int i = 0; i < rows.size(); i++) {
                Object row = rows.get(i);
                if (row == null || !morpheRow.getClass().isInstance(row)) continue;
                if (idField.getInt(row) == 1) {
                    rows.add(i, morpheRow);
                    android.util.Log.i("MorpheSettingsEntry",
                            "Inserted Morphe Settings before Telegram Account row at index " + i);
                    return;
                }
            }
            rows.add(0, morpheRow);
            android.util.Log.w("MorpheSettingsEntry",
                    "Telegram Account row ID 1 not found; inserted Morphe Settings at index 0");
        } catch (Throwable error) {
            android.util.Log.e("MorpheSettingsEntry",
                    "Could not insert Morphe Settings into Telegram native Settings list", error);
            throw new IllegalStateException("Could not insert Morphe Settings row", error);
        }
    }

    /** Clear Telegram's themed icon tint only for the reserved Morphe row. */
    public static void applyNativeSettingsIconAfterColors(View rowView, Object rowModel) {
        if (rowView == null || rowModel == null) return;
        try {
            Field idField = findField(rowModel.getClass(), "d");
            if (idField == null || idField.getType() != Integer.TYPE) return;
            idField.setAccessible(true);
            if (idField.getInt(rowModel) != SETTINGS_ROW_ID) return;
            Field iconField = findField(rowView.getClass(), "d");
            if (iconField == null || !ImageView.class.isAssignableFrom(iconField.getType())) {
                throw new NoSuchFieldException("Telegram Settings row icon field d:ImageView");
            }
            iconField.setAccessible(true);
            Object value = iconField.get(rowView);
            if (!(value instanceof ImageView)) {
                throw new IllegalStateException("Morphe Settings row icon ImageView is unavailable");
            }
            ImageView icon = (ImageView) value;
            icon.setImageResource(nativeSettingsIconResourceId());
            icon.setImageTintList(null);
            icon.clearColorFilter();
            android.util.Log.i("MorpheSettingsEntry",
                    "Applied untinted Android Preferences icon to native Morphe Settings row");
        } catch (Throwable error) {
            android.util.Log.e("MorpheSettingsEntry",
                    "Could not clear Telegram tint for Morphe Settings icon", error);
        }
    }

    public static void openFromNative(Activity activity) {
        if (activity == null) {
            android.util.Log.e("MorpheSettingsEntry", "Cannot open Morphe Settings: host Activity is null");
            return;
        }
        android.util.Log.i("MorpheSettingsEntry", "Opening Morphe Settings from Telegram native Settings");
        Intent intent = new Intent(activity, MorpheSettingsActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        activity.startActivity(intent);
    }

    private static Field findField(Class<?> type, String name) {
        Class<?> current = type;
        while (current != null) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
