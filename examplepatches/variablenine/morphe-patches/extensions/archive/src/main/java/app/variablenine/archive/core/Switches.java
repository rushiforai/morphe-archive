package app.variablenine.archive.core;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * What somebody switched off in the settings. Everything is on until it is switched off,
 * and stays on in an app that has no screen to switch it off on: the switches are shown
 * in the settings screen of the Morphe patches for Reddit, which is in the app only if
 * one of those patches was applied as well ({@code SettingsScreen}).
 *
 * <p>The switches are kept in a file of their own, apart from the app's settings and from
 * Morphe's. It is read once, by whoever asks first, and then answered from memory: the
 * question is asked for every request the app sends.</p>
 */
public final class Switches {

    /** One thing that can be switched off. The key is what it is saved under, and never changes. */
    public enum Switch {
        /** A profile's lists of posts and of comments are filled from the archive. */
        PROFILE("profile"),
        /** The sign behind the name at the top of a profile that keeps things off it. */
        PROFILE_MARK("profile_mark"),
        /** The sign of what became of a post, in its row of a list. */
        ROW_SIGNS("row_signs"),
        /** Comments that are gone get their text back. */
        COMMENTS("comments"),
        /** Comments that are gone and that Reddit lists no more are looked for under each post. */
        UNLISTED("unlisted"),
        /** A post that is gone gets its text back on its page. */
        POST_TEXT("post_text"),
        /** The earlier text of an edited post or comment. */
        EDITS("edits"),
        /** The names of deleted accounts, and the note on suspended ones. */
        NAMES("names"),
        /** Posts that are gone are put back into a community's list by New. */
        COMMUNITY_NEW("community_new"),
        /** The entry "Removed" in a community's sort menu, and the list it leads to. */
        COMMUNITY_REMOVED("community_removed"),
        /** The short messages about what the archive did not answer or does not have. */
        MESSAGES("messages"),
        /** A comment that is being written is drawn the way its markdown will come out. */
        PREVIEW("preview");

        final String key;

        Switch(String key) {
            this.key = key;
        }
    }

    private static final String FILE = "variablenine_archive";

    private static final Object LOCK = new Object();
    private static volatile Context context;
    /** One bit for each switch that is off. */
    private static volatile int off;
    private static volatile boolean read;

    private Switches() {
    }

    public static void attach(Context app) {
        if (app == null) return;
        Context application = app.getApplicationContext();
        synchronized (LOCK) {
            context = application != null ? application : app;
            read = false;
        }
    }

    /** Whether it is on. Never throws, and says yes where it cannot be told. */
    public static boolean on(Switch which) {
        if (!read) load();
        return (off & 1 << which.ordinal()) == 0;
    }

    /** Whether at least one of them is on. */
    public static boolean any(Switch... which) {
        for (Switch one : which) {
            if (on(one)) return true;
        }
        return false;
    }

    /** Switches it, for now and for the next time the app runs. */
    public static void set(Switch which, boolean on) {
        synchronized (LOCK) {
            if (!read) load();
            int bit = 1 << which.ordinal();
            off = on ? off & ~bit : off | bit;
            try {
                Context app = context;
                if (app != null) {
                    app.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putBoolean(which.key, on).apply();
                }
            } catch (Throwable t) {
                Log.w("switch not saved", t);
            }
        }
    }

    private static void load() {
        synchronized (LOCK) {
            if (read) return;
            int bits = 0;
            try {
                Context app = context;
                if (app != null) {
                    SharedPreferences saved = app.getSharedPreferences(FILE, Context.MODE_PRIVATE);
                    for (Switch which : Switch.values()) {
                        if (!saved.getBoolean(which.key, true)) bits |= 1 << which.ordinal();
                    }
                }
            } catch (Throwable t) {
                // A file that cannot be read switches nothing off.
                bits = 0;
                Log.w("switches not read", t);
            }
            off = bits;
            read = true;
        }
    }

    /** For tests: as in an app in which nothing was ever switched. */
    static void forget() {
        synchronized (LOCK) {
            context = null;
            off = 0;
            read = false;
        }
    }
}
