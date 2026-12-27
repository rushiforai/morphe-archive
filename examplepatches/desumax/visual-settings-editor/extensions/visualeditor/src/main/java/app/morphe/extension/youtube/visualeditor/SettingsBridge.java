/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.visualeditor;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.EnumSetting;
import app.morphe.extension.shared.settings.FloatSetting;
import app.morphe.extension.shared.settings.IntegerSetting;
import app.morphe.extension.shared.settings.LongSetting;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.StringSetting;

/**
 * Reads and writes the real Morphe settings through the same Setting API the regular screens use.
 * The editor keeps no copy of any setting, so whatever is changed here is exactly what the regular
 * Morphe screens would have changed, and every patch keeps reading its own setting as before.
 */
final class SettingsBridge {

    @Nullable
    static Setting<?> setting(@Nullable String key) {
        return key == null ? null : Setting.getSettingFromPath(key);
    }

    /**
     * Saves a value as a string, the way the regular screens save list and text preferences.
     * Settings that ask the user to confirm a change ask here too, before saving.
     *
     * @param after Run once the value is saved, or the confirmation is declined.
     */
    void save(Context context, String key, String newValue, Runnable after) {
        Setting<?> s = setting(key);
        if (s == null || newValue.equals(String.valueOf(s.get()))) {
            after.run();
            return;
        }
        // Morphe has this setting switched off right now (its parent is off, or it is not supported
        // here): its own list would not let it change, so neither does the editor. The page gets
        // the kept value back.
        if (!s.isAvailable()) {
            after.run();
            return;
        }
        if (s.userDialogMessage != null && !newValue.equals(String.valueOf(s.defaultValue))) {
            try {
                new AlertDialog.Builder(context)
                        .setMessage(s.userDialogMessage.toString())
                        .setPositiveButton(android.R.string.ok, (d, w) -> {
                            saveConfirmed(s, newValue);
                            after.run();
                        })
                        .setNegativeButton(android.R.string.cancel, (d, w) -> after.run())
                        .setOnCancelListener(d -> after.run())
                        .show();
                return;
            } catch (Exception ex) {
                Logger.printException(() -> "Visual editor: confirmation dialog failed", ex);
            }
        }
        saveConfirmed(s, newValue);
        after.run();
    }

    /**
     * Saves a value whose confirmation the page has already shown, in its own design, with the same
     * text ({@code confirm} in the metadata). {@link #save} keeps asking for every other caller.
     */
    void saveConfirmedByPage(String key, String newValue, Runnable after) {
        Setting<?> s = setting(key);
        if (s != null && !newValue.equals(String.valueOf(s.get())) && s.isAvailable()) saveConfirmed(s, newValue);
        after.run();
    }

    /**
     * Saves one value of many the page changes together (a reset, an undo, an import): like Morphe's own import, without
     * asking and also while the setting is switched off, so a setting is put back whatever order its parent comes in.
     */
    void saveBulk(String key, String newValue, Runnable after) {
        Setting<?> s = setting(key);
        if (s != null && !newValue.equals(String.valueOf(s.get()))) saveConfirmed(s, newValue);
        after.run();
    }

    /**
     * {@link #saveBulk} for all values of such a change at once, with one write of Morphe's settings file: each
     * Setting.saveFromString writes the whole file and waits for the disk (300 settings held the app for most of a second).
     * A value Morphe refuses is logged and leaves the others alone.
     */
    static void saveAll(Map<Setting<?>, String> values) {
        Map<Setting<?>, String> before = new LinkedHashMap<>(); // set here, with the value each had
        List<Setting<?>> alone = new ArrayList<>(); // saved by Morphe itself, one by one
        try {
            // (protected; the public privateSetValueFromString writes the file itself for a value that is the default)
            Method setValue = Setting.class.getDeclaredMethod("setValueFromString", String.class);
            setValue.setAccessible(true);
            SharedPreferences prefs = Setting.preferences.preferences;
            SharedPreferences.Editor file = prefs.edit();
            for (Map.Entry<Setting<?>, String> e : values.entrySet()) {
                Setting<?> s = e.getKey();
                Object was = s.get();
                if (e.getValue().equals(String.valueOf(was))) continue;
                if (!writtenAsKnown(s)) {
                    alone.add(s);
                    continue;
                }
                try {
                    setValue.invoke(s, e.getValue());
                } catch (InvocationTargetException ex) {
                    Logger.printException(() -> "Visual editor: could not save " + s.key + ": " + e.getValue(), ex.getCause());
                    continue;
                }
                Object now = s.get();
                if (now.equals(was)) continue;
                before.put(s, String.valueOf(was));
                // as Setting.saveFromString and each setting's saveToPreferences write it
                if (s.isSetToDefault()) file.remove(s.key);
                else if (now instanceof Boolean b) file.putBoolean(s.key, b);
                else file.putString(s.key, now.toString());
            }
            PendingChanges.saved(before);
            // (a commit that failed is written again by the next one, even an empty one)
            if (!before.isEmpty() && !file.commit() && !prefs.edit().commit()) {
                Logger.printException(() -> "Visual editor: could not write Morphe's settings file");
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            // (a Morphe without one of these) Each value goes back, or saveFromString would see no change to write
            Logger.printDebug(() -> "Visual editor: settings are saved one by one: " + ex);
            for (Map.Entry<Setting<?>, String> e : before.entrySet()) {
                try {
                    Setting.privateSetValueFromString(e.getKey(), e.getValue());
                } catch (RuntimeException | LinkageError ex2) {
                    Logger.printException(() -> "Visual editor: could not put back " + e.getKey().key, ex2);
                }
            }
            alone = new ArrayList<>(values.keySet());
        }
        for (Setting<?> s : alone) {
            String value = values.get(s);
            if (!value.equals(String.valueOf(s.get()))) saveConfirmed(s, value);
        }
    }

    /** Morphe's own kinds of setting, whose way into the file {@link #saveAll} knows; any other kind saves itself. */
    private static boolean writtenAsKnown(Setting<?> s) {
        Class<?> c = s.getClass();
        return c == BooleanSetting.class || c == EnumSetting.class || c == StringSetting.class
                || c == IntegerSetting.class || c == LongSetting.class || c == FloatSetting.class;
    }

    private static void saveConfirmed(Setting<?> s, String newValue) {
        try {
            PendingChanges.beforeSave(s, String.valueOf(s.get()));
            s.saveFromString(newValue);
            PendingChanges.afterSave(s);
            // No AbstractPreferenceFragment.setRestartNeeded() here: Morphe then forces a restart
            // when its settings close, which would undo "Save for later". The editor asks itself.
        } catch (RuntimeException | LinkageError ex) {
            // LinkageError: an older Morphe build without a method this one calls (saveFromString)
            Logger.printException(() -> "Visual editor: could not save " + s.key + ": " + newValue, ex);
        }
    }
}
