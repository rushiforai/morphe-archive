/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.settings;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Locale;

import app.morphe.extension.shared.Utils;

/** Sync's active account preferences, shared by its settings screens and extension hooks. */
public final class SyncPreferences {
    private static volatile String activeName;
    private static volatile SharedPreferences activeStore;

    private SyncPreferences() {
    }

    public static String preferenceName() {
        return null; // Replaced with Sync's account-store accessor by the patch.
    }

    /** Sync's settings shared by every account, such as the selected account and its token. */
    public static SharedPreferences global() {
        Context context = Utils.getContext();
        return context.getSharedPreferences(globalName(context), Context.MODE_PRIVATE);
    }

    // The default settings file, which PreferenceManager would open.
    private static String globalName(Context context) {
        return context.getPackageName() + "_preferences";
    }

    public static SharedPreferences active() {
        Context context = Utils.getContext();
        String name = preferenceName();
        if (name == null) name = globalName(context);
        SharedPreferences store = activeStore;
        if (name.equals(activeName) && store != null) return store;
        synchronized (SyncPreferences.class) {
            if (!name.equals(activeName) || activeStore == null) {
                store = context.getSharedPreferences(name, Context.MODE_PRIVATE);
                PreferenceMigrations.migrate(store);
                activeStore = store;
                activeName = name;
            }
            return activeStore;
        }
    }

    /** Any account's settings store, named the way {@link #active()} names the selected one's. */
    public static SharedPreferences forAccount(String account) {
        String name = account.toLowerCase(Locale.ENGLISH);
        if (name.equals(preferenceName())) return active();
        return Utils.getContext().getSharedPreferences(name, Context.MODE_PRIVATE);
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        return active().getBoolean(key, defaultValue);
    }
}
