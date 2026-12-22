package dev.jason.gboardpatches.extension.editingaccesspoints;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Flips Gboard's own Auto-correction setting (Settings → Text correction). Gboard reads its
 * default preferences from device-protected storage and listens to them, so the change applies
 * to the next word without reopening the keyboard.
 */
public final class GboardAutocorrectToggle {
    static final String KEY = "pref_key_auto_correction";

    private GboardAutocorrectToggle() { }

    public static boolean toggle(Context context) {
        Context storage = context.createDeviceProtectedStorageContext();
        SharedPreferences preferences = storage.getSharedPreferences(
                context.getPackageName() + "_preferences", Context.MODE_PRIVATE);
        boolean enabled = !preferences.getBoolean(KEY, true);
        if (!preferences.edit().putBoolean(KEY, enabled).commit()) return false;
        Toast.makeText(context, GboardSettingsText.get(context, enabled
                        ? R.string.gboard_edit_ap_autocorrect_on
                        : R.string.gboard_edit_ap_autocorrect_off), Toast.LENGTH_SHORT).show();
        return true;
    }
}
