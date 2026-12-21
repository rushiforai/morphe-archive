package app.southstar21.extension.instagram.settings;

import android.content.SharedPreferences;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * The layout of the patches' preference files and the one-time moves between its versions.
 * <p>
 * Version 1 splits what used to share the settings file. The settings file keeps only settings,
 * so resetting or reporting them never meets anything else; bookkeeping (what was seen, the
 * mascot's state, the bar's first-run choice) goes to the state file, and the Community sign-in
 * to a file of its own. The garage's welcome flag joins the state file too.
 */
final class StorageMigration {
    /** The layout the files are in once {@link #migrate} has run. */
    static final int VERSION = 1;
    /** Where the version is kept, in the state file. */
    static final String VERSION_KEY = "storage_version";

    /** Bookkeeping that used to sit in the settings file. */
    static final Set<String> STATE_KEYS = new HashSet<>(Arrays.asList(
            "whats_new_seen_version",
            "liquid_glass_solid_default",
            "compat_hushgram_seen",
            "compat_kept_theirs",
            "community_consent",
            "community_agreed_version",
            "community_agreed_at",
            "community_account_asked",
            "community_added",
            "community_install_header",
            "community_bugs_cache"));
    /** Every key with this prefix is the mascot's state, not a setting. */
    static final String STATE_PREFIX = "mascot_state_";
    /** The Community sign-in and the install's id, which used to sit in the settings file. */
    static final Set<String> ACCOUNT_KEYS = new HashSet<>(Arrays.asList(
            "community_token",
            "community_token_server",
            "community_account",
            "community_install"));
    /** The garage's welcome flag: its own file's key before, the state file's after. */
    static final String GARAGE_WELCOMED_OLD = "welcomed", GARAGE_WELCOMED = "garage_welcomed";

    private StorageMigration() {
    }

    /**
     * Brings the files up to {@link #VERSION}; true once they are there. Safe to run again, also
     * after it was cut short: a value is copied only where the new file doesn't have it yet, and
     * taken out of the old one only once the copy is on disk. The version is written last.
     * {@code garage} may be null.
     */
    static boolean migrate(SharedPreferences settings, SharedPreferences state, SharedPreferences account,
                           SharedPreferences garage) {
        if (state.getInt(VERSION_KEY, 0) >= VERSION) return true;
        Map<String, Object> toState = new LinkedHashMap<>();
        Map<String, Object> toAccount = new LinkedHashMap<>();
        for (Map.Entry<String, ?> entry : settings.getAll().entrySet()) {
            String key = entry.getKey();
            if (key == null || entry.getValue() == null) continue;
            if (ACCOUNT_KEYS.contains(key)) toAccount.put(key, entry.getValue());
            else if (STATE_KEYS.contains(key) || key.startsWith(STATE_PREFIX)) toState.put(key, entry.getValue());
        }
        if (!move(settings, account, toAccount)) return false;
        if (!move(settings, state, toState)) return false;
        if (garage != null && garage.contains(GARAGE_WELCOMED_OLD)) {
            if (!state.contains(GARAGE_WELCOMED)
                    && !state.edit().putBoolean(GARAGE_WELCOMED, garage.getBoolean(GARAGE_WELCOMED_OLD, false)).commit()) {
                return false;
            }
            if (!garage.edit().remove(GARAGE_WELCOMED_OLD).commit()) return false;
        }
        return state.edit().putInt(VERSION_KEY, VERSION).commit();
    }

    /** Copies {@code values} into {@code to} where it has none of its own yet, then drops them from {@code from}. */
    @SuppressWarnings("unchecked")
    private static boolean move(SharedPreferences from, SharedPreferences to, Map<String, Object> values) {
        if (values.isEmpty()) return true;
        SharedPreferences.Editor copy = to.edit();
        Set<String> moved = new HashSet<>();
        boolean copied = false;
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if (to.contains(key)) {
                // Copied by a run that was cut short before it could drop the old one.
                moved.add(key);
                continue;
            }
            if (value instanceof Boolean) copy.putBoolean(key, (Boolean) value);
            else if (value instanceof Integer) copy.putInt(key, (Integer) value);
            else if (value instanceof Long) copy.putLong(key, (Long) value);
            else if (value instanceof Float) copy.putFloat(key, (Float) value);
            else if (value instanceof String) copy.putString(key, (String) value);
            else if (value instanceof Set) copy.putStringSet(key, (Set<String>) value);
            else continue;
            moved.add(key);
            copied = true;
        }
        if (copied && !copy.commit()) return false;
        if (moved.isEmpty()) return true;
        SharedPreferences.Editor drop = from.edit();
        for (String key : moved) drop.remove(key);
        return drop.commit();
    }
}
