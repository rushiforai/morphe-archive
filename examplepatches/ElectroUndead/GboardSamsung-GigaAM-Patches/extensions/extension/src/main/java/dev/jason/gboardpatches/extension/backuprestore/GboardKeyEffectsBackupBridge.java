package dev.jason.gboardpatches.extension.backuprestore;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Map;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/**
 * Mirrors all Keys Cafe visual effect & custom key sound preference keys
 * ({@code pref_key_effects_*} and {@code pref_custom_key_sounds_*}) from
 * {@link GboardPatchesSettings#PREF_FILE} into a dedicated backup module so users can
 * selectively back up and restore their keyboard effects and sound settings.
 */
public final class GboardKeyEffectsBackupBridge {
    public static final String MIRROR_PREF_FILE = "gboard_patches_key_effects_backup_mirror";
    private static final String PREFIX_KEY_EFFECTS = "pref_key_effects_";
    private static final String PREFIX_CUSTOM_SOUNDS = "pref_custom_key_sounds_";

    private GboardKeyEffectsBackupBridge() {
    }

    static boolean isKeyEffectsPreferenceKey(String key) {
        return key != null
                && (key.startsWith(PREFIX_KEY_EFFECTS) || key.startsWith(PREFIX_CUSTOM_SOUNDS));
    }

    public static void snapshotToMirror(Context context, SharedPreferences mirror) {
        if (context == null || mirror == null) {
            return;
        }
        try {
            SharedPreferences core = GboardPatchesSettings.openPreferences(
                    context, GboardPatchesSettings.PREF_FILE);
            SharedPreferences.Editor editor = mirror.edit();
            editor.clear();
            if (core != null) {
                Map<String, ?> all = core.getAll();
                if (all != null) {
                    for (Map.Entry<String, ?> entry : all.entrySet()) {
                        String key = entry.getKey();
                        Object value = entry.getValue();
                        if (!isKeyEffectsPreferenceKey(key) || value == null) {
                            continue;
                        }
                        putTyped(editor, key, value);
                    }
                }
            }
            editor.commit();
        } catch (Throwable ignored) {
        }
    }

    public static boolean restoreFromMirror(Context context) {
        return restoreFromMirror(context, false);
    }

    public static boolean restoreFromMirror(Context context, boolean merge) {
        if (context == null) {
            return false;
        }
        try {
            SharedPreferences mirror = GboardPatchesSettings.openPreferences(
                    context, MIRROR_PREF_FILE);
            SharedPreferences core = GboardPatchesSettings.openPreferences(
                    context, GboardPatchesSettings.PREF_FILE);
            if (mirror == null || core == null) {
                return false;
            }
            Map<String, ?> all = mirror.getAll();
            SharedPreferences.Editor editor = core.edit();
            if (!merge) {
                Map<String, ?> existing = core.getAll();
                if (existing != null) {
                    for (String key : existing.keySet()) {
                        if (isKeyEffectsPreferenceKey(key)) {
                            editor.remove(key);
                        }
                    }
                }
            }
            if (all != null) {
                for (Map.Entry<String, ?> entry : all.entrySet()) {
                    String key = entry.getKey();
                    Object value = entry.getValue();
                    if (!isKeyEffectsPreferenceKey(key) || value == null) {
                        continue;
                    }
                    if (merge && core.contains(key)) {
                        continue;
                    }
                    putTyped(editor, key, value);
                }
            }
            return editor.commit();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void putTyped(SharedPreferences.Editor editor, String key, Object value) {
        if (value instanceof Boolean b) {
            editor.putBoolean(key, b);
        } else if (value instanceof Integer i) {
            editor.putInt(key, i);
        } else if (value instanceof Long l) {
            editor.putLong(key, l);
        } else if (value instanceof Float f) {
            editor.putFloat(key, f);
        } else if (value instanceof String s) {
            editor.putString(key, s);
        }
    }
}
