package app.morphe.extension.syncforreddit.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * Reads the settings this bundle's patches add, from wherever Sync is keeping them.
 *
 * <p>Sync keeps a set for each account signed in, in a file named after that account, and points
 * its settings screens at it. Reading the file an app has by default finds nothing those screens
 * ever wrote, which is what once made every added setting look unset.
 *
 * @noinspection unused
 */
public final class SyncUpSettings {
    private SyncUpSettings() {}

    /** @return What the checkbox with this key is set to. */
    public static boolean flag(String key, boolean fallback) {
        SharedPreferences settings = store();
        if (settings == null) {
            return fallback;
        }
        Object held = StyleLocks.locked(settings, key);
        if (held instanceof Boolean) return (Boolean) held;
        try {
            return settings.getBoolean(key, fallback);
        } catch (ClassCastException ex) {
            // Written by something else under the same name; the default is the safer answer.
            Logger.printInfo(() -> "settings: could not read " + key + ": " + ex);
            return fallback;
        }
    }

    /**
     * A setting Sync stores as text even though it is a number, which is how its own list
     * settings are written.
     */
    public static int number(String key, int fallback) {
        SharedPreferences settings = store();
        if (settings == null) {
            return fallback;
        }
        Object locked = StyleLocks.locked(settings, key);
        if (locked instanceof Integer) return (Integer) locked;
        try {
            String held = settings.getString(key, null);
            return held == null || held.isEmpty() ? fallback : Integer.parseInt(held.trim());
        } catch (Exception ex) {
            Logger.printInfo(() -> "settings: could not read " + key + ": " + ex);
            return fallback;
        }
    }

    /**
     * A number kept as a number, or as text by an older build, so either reads.
     */
    public static int count(String key, int fallback) {
        SharedPreferences settings = store();
        Object locked = StyleLocks.locked(settings, key);
        if (locked instanceof Integer) return (Integer) locked;
        if (settings == null || !settings.contains(key)) {
            return fallback;
        }
        try {
            return settings.getInt(key, fallback);
        } catch (ClassCastException notANumber) {
            return number(key, fallback);
        }
    }

    /**
     * @return What the list this key belongs to is set to, as it was written.
     *
     * <p>A list preference stores whichever of its values was chosen, as a string, so a shape or
     * a style is read back by name rather than as a number.
     */
    public static String word(String key, String fallback) {
        SharedPreferences settings = store();
        if (settings == null) {
            return fallback;
        }
        Object locked = StyleLocks.locked(settings, key);
        if (locked instanceof String) return (String) locked;
        try {
            String held = settings.getString(key, null);
            return held == null || held.isEmpty() ? fallback : held.trim();
        } catch (Exception ex) {
            Logger.printInfo(() -> "settings: could not read " + key + ": " + ex);
            return fallback;
        }
    }

    /**
     * Held for as long as the app runs: the settings keep only a weak hold on a listener, and
     * one that is not kept anywhere is collected and stops being told anything.
     */
    private static final java.util.List<SharedPreferences.OnSharedPreferenceChangeListener>
            listening = new java.util.ArrayList<>();

    /**
     * Calls back when a setting whose name starts with this changes, so that something showing
     * it does not have to wait to be asked again.
     */
    public static void whenChanged(String prefix, Runnable what) {
        SharedPreferences settings = store();
        if (settings == null) {
            return;
        }
        try {
            SharedPreferences.OnSharedPreferenceChangeListener told = (changed, key) -> {
                if (key == null || !key.startsWith(prefix)) {
                    return;
                }
                Logger.printDebug(() -> "settings: " + key + " changed");
                what.run();
            };
            synchronized (listening) {
                listening.add(told);
            }
            settings.registerOnSharedPreferenceChangeListener(told);
            Logger.printDebug(() -> "settings: listening for " + prefix + "*");
        } catch (Exception ex) {
            Logger.printInfo(() -> "settings: could not listen for " + prefix + "*: " + ex);
        }
    }

    /** The listeners each view asked for, kept for as long as the view's screen is open. */
    private static final java.util.Map<android.view.View,
            java.util.List<SharedPreferences.OnSharedPreferenceChangeListener>> owned =
            new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * The same, for something belonging to one view: kept only as long as the view's screen is
     * open, rather than for the life of the process. Android holds these listeners weakly, so the
     * plain form keeps each one in a list of its own, and a listener holding a view kept the
     * view, and its whole screen, in memory for good.
     */
    public static void whenChanged(String prefix, android.view.View owner, Runnable what) {
        SharedPreferences settings = store();
        if (settings == null || owner == null) {
            return;
        }
        try {
            SharedPreferences.OnSharedPreferenceChangeListener told = (changed, key) -> {
                if (key == null || !key.startsWith(prefix)) {
                    return;
                }
                what.run();
            };
            synchronized (owned) {
                java.util.List<SharedPreferences.OnSharedPreferenceChangeListener> held =
                        owned.get(owner);
                if (held == null) {
                    held = new java.util.ArrayList<>();
                    owned.put(owner, held);
                }
                held.add(told);
            }
            settings.registerOnSharedPreferenceChangeListener(told);
        } catch (Exception ex) {
            Logger.printInfo(() -> "settings: could not listen for " + prefix + "*: " + ex);
        }
    }

    /** Says what each key was read as, and whether it was ever written. */
    public static void report(String what, String... keys) {
        SharedPreferences settings = store();
        if (settings == null) {
            Logger.printInfo(() -> what + ": no settings to read");
            return;
        }
        StringBuilder read = new StringBuilder();
        for (String key : keys) {
            Object held = settings.getAll().get(key);
            read.append(key).append('=').append(held == null ? "unset" : held).append(' ');
        }
        Logger.printDebug(() -> what + ": " + read + "in " + name());
    }

    /** Which settings file is in use, for as long as that is in question. */
    private static String name() {
        String whose = account();
        return whose == null ? "the default" : whose;
    }

    /**
     * @return Whose settings are in use, or null where Sync is keeping one set for everyone.
     *
     * <p>Sync names the file after the account, so this is also the name of the file. Anything
     * recording which settings it is holding wants this rather than the file itself.
     */
    @Nullable
    public static String account() {
        try {
            if (!t7.z.i()) {
                return null;
            }
            String whose = t7.z.a();
            return whose == null || whose.isEmpty() ? null : whose;
        } catch (Throwable ex) {
            return null;
        }
    }

    /**
     * @return Whether Sync can say whose settings are in use yet. It cannot as the app starts, and
     *         anything read then is read from the settings shared by every account instead.
     */
    public static boolean ready() {
        try {
            t7.z.i();
            return true;
        } catch (Throwable notYet) {
            return false;
        }
    }

    /** The signed-in account's own settings, once it has any, since they are read every frame. */
    private static final class Held {
        final String signedIn;
        final SharedPreferences settings;

        Held(String signedIn, SharedPreferences settings) {
            this.signedIn = signedIn;
            this.settings = settings;
        }
    }

    private static volatile Held held;

    /** @return Who is signed in, as Sync holds the name, or null. */
    private static String signedIn() {
        try {
            return com.laurencedawson.reddit_sync.singleton.a.d().h();
        } catch (Throwable ex) {
            return null;
        }
    }

    /** @return Where Sync keeps the settings in use, which is a file per account. */
    public static SharedPreferences store() {
        Context context = Utils.getContext();
        if (context == null) {
            return null;
        }
        String signedIn = signedIn();
        Held known = held;
        // The same account as last time, and its own file already set up, which is never undone.
        if (known != null && signedIn != null && known.signedIn.equals(signedIn)) {
            return known.settings;
        }
        try {
            String named = null;
            try {
                if (t7.z.i()) {
                    named = t7.z.a();
                }
            } catch (Throwable ex) {
                // An older or newer Sync that keeps one set of settings for everyone.
                Logger.printInfo(() -> "settings: could not tell which are in use: " + ex);
            }
            if (named == null || named.isEmpty()) {
                return PreferenceManager.getDefaultSharedPreferences(context);
            }
            SharedPreferences settings =
                    context.getSharedPreferences(named, Context.MODE_PRIVATE);
            if (signedIn != null && named.equalsIgnoreCase(signedIn)) {
                held = new Held(signedIn, settings);
            }
            return settings;
        } catch (Exception ex) {
            Logger.printInfo(() -> "settings: could not be reached: " + ex);
            return null;
        }
    }
}
