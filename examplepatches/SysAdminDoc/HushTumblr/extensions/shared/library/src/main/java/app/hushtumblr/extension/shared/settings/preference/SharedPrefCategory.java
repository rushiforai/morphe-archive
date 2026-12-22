/*
 * Forked from https://github.com/SysAdminDoc/HushPinterest at debdac4 (GPL-3.0),
 * modified for HushTumblr (Tumblr), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Forked from MorpheApp/morphe-patches (GPL-3.0), by way of
 * icysymmetra/tiktok-patches-for-morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Imported carrying no notice of its own. Morphe hard forked ReVanced, so parts of
 * this file may originate there.
 */
package app.hushtumblr.extension.shared.settings.preference;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceFragment;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Objects;

import app.hushtumblr.extension.shared.Logger;
import app.hushtumblr.extension.shared.Utils;

/**
 * Shared categories, and helper methods.
 * <p>
 * The various save methods store numbers as Strings,
 * which is required if using {@link PreferenceFragment}.
 * <p>
 * If saved numbers will not be used with a preference fragment,
 * then store the primitive numbers using the {@link #preferences} itself.
 */
public class SharedPrefCategory {
    @NonNull
    public final String name;
    @NonNull
    public final SharedPreferences preferences;

    public SharedPrefCategory(@NonNull String name) {
        this.name = Objects.requireNonNull(name);
        preferences = Objects.requireNonNull(Utils.getContext()).getSharedPreferences(name, Context.MODE_PRIVATE);
    }

    private void removeConflictingPreferenceKeyValue(@NonNull String key) {
        Logger.printException(() -> "Found conflicting preference: " + key);
        try {
            removeKey(key);
        } catch (RuntimeException failure) {
            Logger.printException(() -> "Could not remove conflicting preference: " + key, failure);
        }
    }

    private boolean canWrite() {
        if (Utils.isMainProcess()) return true;
        Logger.printInfo(() -> "Ignored persistent write from a secondary process: " + name);
        return false;
    }

    @SuppressLint("ApplySharedPref") // Must use commit to ensure default value is not saved to preferences.
    private void saveObjectAsString(@NonNull String key, @Nullable Object value) {
        if (!canWrite()) return;
        requireCommit(key,
                preferences.edit().putString(key, (value == null ? null : value.toString())).commit());
    }

    @SuppressLint("ApplySharedPref") // Must use commit to ensure default value is not saved to preferences.
    public void clear() {
        if (!canWrite()) return;
        requireCommit("all values", preferences.edit().clear().commit());
    }

    /**
     * Removes any preference data type that has the specified key.
     */
    @SuppressLint("ApplySharedPref") // Must use commit to ensure default value is not saved to preferences.
    public void removeKey(@NonNull String key) {
        if (!canWrite()) return;
        requireCommit(key, preferences.edit().remove(Objects.requireNonNull(key)).commit());
    }

    @SuppressLint("ApplySharedPref") // Must use commit to ensure default value is not saved to preferences.
    public void saveBoolean(@NonNull String key, boolean value) {
        if (!canWrite()) return;
        requireCommit(key, preferences.edit().putBoolean(key, value).commit());
    }

    private void requireCommit(@NonNull String key, boolean committed) {
        if (!committed) {
            throw new IllegalStateException("Could not persist preference " + key + " in " + name);
        }
    }

    /**
     * @param value a NULL parameter removes the value from the preferences
     */
    public void saveEnumAsString(@NonNull String key, @Nullable Enum<?> value) {
        saveObjectAsString(key, value);
    }

    /**
     * @param value a NULL parameter removes the value from the preferences
     */
    public void saveIntegerString(@NonNull String key, @Nullable Integer value) {
        saveObjectAsString(key, value);
    }

    /**
     * @param value a NULL parameter removes the value from the preferences
     */
    public void saveLongString(@NonNull String key, @Nullable Long value) {
        saveObjectAsString(key, value);
    }

    /**
     * @param value a NULL parameter removes the value from the preferences
     */
    public void saveString(@NonNull String key, @Nullable String value) {
        saveObjectAsString(key, value);
    }

    /**
     * What [key] holds, as the very object it was written as, or null when nothing is. The same
     * answer as {@code preferences.getAll().get(key)} without copying every other key to get it.
     * SharedPreferences has no untyped read of one key, and each typed getter throws
     * ClassCastException on a value of another type, so the right one is found by trying.
     */
    @Nullable
    public Object getStored(@NonNull String key) {
        if (!preferences.contains(key)) return null;
        try {
            return preferences.getString(key, null);
        } catch (ClassCastException anotherType) {
            // Settings store strings and booleans, so those two are tried first.
        }
        try {
            return stillThere(key, preferences.getBoolean(key, false));
        } catch (ClassCastException anotherType) {
            // An older build's number, or a value no setting wrote.
        }
        try {
            return stillThere(key, preferences.getInt(key, 0));
        } catch (ClassCastException anotherType) {
            // Next type.
        }
        try {
            return stillThere(key, preferences.getLong(key, 0L));
        } catch (ClassCastException anotherType) {
            // Next type.
        }
        try {
            return stillThere(key, preferences.getFloat(key, 0f));
        } catch (ClassCastException anotherType) {
            return preferences.getStringSet(key, null);
        }
    }

    /** A typed getter answers its default for a key removed since it was found, which is no value. */
    @Nullable
    private Object stillThere(@NonNull String key, @NonNull Object stored) {
        return preferences.contains(key) ? stored : null;
    }

    @NonNull
    public String getString(@NonNull String key, @NonNull String _default) {
        Objects.requireNonNull(_default);
        try {
            return preferences.getString(key, _default);
        } catch (ClassCastException ex) {
            // Value stored is a completely different type (should never happen).
            removeConflictingPreferenceKeyValue(key);
            return _default;
        }
    }

    @NonNull
    public <T extends Enum<?>> T getEnum(@NonNull String key, @NonNull T _default) {
        Objects.requireNonNull(_default);
        try {
            String enumName = preferences.getString(key, null);
            if (enumName != null) {
                try {
                    // noinspection unchecked
                    // The declaring class: a constant with a body of its own is an instance of an
                    // anonymous subclass, which valueOf() refuses as not an enum.
                    return (T) Enum.valueOf((Class) _default.getDeclaringClass(), enumName);
                } catch (IllegalArgumentException ex) {
                    // Info level to allow removing enum values in the future without showing any user errors.
                    Logger.printInfo(() -> "Using default, and ignoring unknown enum value: "  + enumName);
                    try {
                        removeKey(key);
                    } catch (RuntimeException failure) {
                        // The default still answers; the stale name is removed on a later read.
                        Logger.printException(() -> "Could not remove unknown enum value: " + key, failure);
                    }
                }
            }
        } catch (ClassCastException ex) {
            // Value stored is a completely different type (should never happen).
            removeConflictingPreferenceKeyValue(key);
        }
        return _default;
    }

    public boolean getBoolean(@NonNull String key, boolean _default) {
        try {
            return preferences.getBoolean(key, _default);
        } catch (ClassCastException ex) {
            // Value stored is a completely different type (should never happen).
            removeConflictingPreferenceKeyValue(key);
            return _default;
        }
    }

    @NonNull
    public Integer getIntegerString(@NonNull String key, @NonNull Integer _default) {
        try {
            String value = preferences.getString(key, null);
            if (value != null) {
                return Integer.valueOf(value);
            }
        } catch (ClassCastException | NumberFormatException ex) {
            try {
                // Old data previously stored as primitive.
                return preferences.getInt(key, _default);
            } catch (ClassCastException ex2) {
                // Value stored is a completely different type (should never happen).
                removeConflictingPreferenceKeyValue(key);
            }
        }
        return _default;
    }

    @NonNull
    public Long getLongString(@NonNull String key, @NonNull Long _default) {
        try {
            String value = preferences.getString(key, null);
            if (value != null) {
                return Long.valueOf(value);
            }
        } catch (ClassCastException | NumberFormatException ex) {
            try {
                return preferences.getLong(key, _default);
            } catch (ClassCastException ex2) {
                removeConflictingPreferenceKeyValue(key);
            }
        }
        return _default;
    }

    @NonNull
    public Float getFloatString(@NonNull String key, @NonNull Float _default) {
        try {
            String value = preferences.getString(key, null);
            if (value != null) {
                return Float.valueOf(value);
            }
        } catch (ClassCastException | NumberFormatException ex) {
            try {
                return preferences.getFloat(key, _default);
            } catch (ClassCastException ex2) {
                removeConflictingPreferenceKeyValue(key);
            }
        }
        return _default;
    }

    @NonNull
    @Override
    public String toString() {
        return name;
    }
}
