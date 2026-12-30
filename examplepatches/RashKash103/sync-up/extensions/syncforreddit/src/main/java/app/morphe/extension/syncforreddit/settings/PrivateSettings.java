package app.morphe.extension.syncforreddit.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import androidx.annotation.Nullable;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.morphe.extension.shared.Logger;

/**
 * Every setting of ours that is a secret, and the one rule they all follow: <b>a secret never
 * lives in Sync's own settings files.</b>
 *
 * <p>Sync's Backup walks its settings files and writes every key out, and so do the automatic
 * backups and the S3 backups this bundle adds. That file is then handed to whoever is helping,
 * copied between devices, and uploaded. Anything kept beside Sync's own settings travels with it.
 * The translation keys were kept there, and a reader's DeepL key was found written out in plain
 * text in an ordinary backup.
 *
 * <p>So a secret is kept in a file of our own, which Sync has never heard of and therefore never
 * writes out, and is registered here. Registering it does three things:
 *
 * <ul>
 *   <li>Every backup drops it, whichever way the backup is written ({@link #withoutPrivate}).
 *   <li>Where it was registered with a home, a copy an older build left in any of Sync's files
 *       is moved into that home once, as the app starts, and taken out of Sync's
 *       ({@link #sweep}).
 *   <li>Anything that writes a report or a log treats it as something to remove.
 * </ul>
 *
 * <p>A secret whose class already moves itself out of Sync's files — the client id, a PIN — is
 * registered without a home: it is dropped from backups and never touched by the sweep, so the
 * class's own migration stays the only thing that moves it.
 *
 * @noinspection unused
 */
public final class PrivateSettings {
    /** Where the translation services' keys are kept. */
    public static final String TRANSLATION_KEYS = "sync_up_translate_keys";

    /** Where the Imgur redirects keep what a backup must not carry. */
    public static final String REDIRECTS = "sync_up_redirects";

    /** Kept by their own classes, in files of their own. Dropped from backups; never moved. */
    private static final String OWN_MIGRATION = null;

    /**
     * What a private value is, which decides how anything showing or reporting it hides it.
     *
     * <p>{@link #SECRET} is taken out wherever it appears. {@link #SERVER} is an address of a
     * server the reader runs, so its host is hidden as {@code [your server]} as well. {@link
     * #REPEATS} only lists again what a {@code SERVER} key already holds, mixed in with public
     * addresses that have to stay readable, so it is left to that key.
     */
    public enum Kind {
        SECRET,
        SERVER,
        REPEATS,
    }

    /** Key, or a prefix ending in {@code |}, to the file it lives in, where the sweep moves it. */
    private static final Map<String, String> REGISTERED = new LinkedHashMap<>();

    /** Every key's own file, whether or not the sweep moves it. */
    private static final Map<String, String> FILE_OF = new LinkedHashMap<>();

    private static final Map<String, Kind> KIND_OF = new LinkedHashMap<>();

    private static void register(String key, String file, boolean swept, Kind kind) {
        REGISTERED.put(key, swept ? file : OWN_MIGRATION);
        FILE_OF.put(key, file);
        KIND_OF.put(key, kind);
    }

    static {
        // Translation. Kept in Sync's per-account file until this was found.
        register("sync_up_translate_deepl_key", TRANSLATION_KEYS, true, Kind.SECRET);
        register("sync_up_translate_google_key", TRANSLATION_KEYS, true, Kind.SECRET);

        // Rimgo instances typed in by hand, which may be the reader's own server, and the three
        // keys that name them again: the ones chosen, the one that last worked, and the ones
        // given a certificate. Kept in Sync's per-account file until this was found.
        register("sync_up_redirect_imgur_rimgo_own", REDIRECTS, true, Kind.SERVER);
        for (String key : new String[]{"sync_up_redirect_imgur_rimgo_chosen",
                "sync_up_redirect_imgur_rimgo_last",
                // The instances a certificate was attached to, which names them all again.
                "sync_up_redirect_imgur_rimgo_certified"}) {
            register(key, REDIRECTS, true, Kind.REPEATS);
        }

        // The online AI checks' OpenAI key and Google service account, in sync_up_ai_keys.
        register("sync_up_ai_openai_key", "sync_up_ai_keys", true, Kind.SECRET);
        register("sync_up_ai_google_account", "sync_up_ai_keys", true, Kind.SECRET);

        // The client, in sync_up_client. ClientSettings moves its own.
        for (String key : new String[]{"sync_up_client_id", "sync_up_redirect_uri",
                "sync_up_user_agent", "sync_up_imgur_client_id"}) {
            register(key, "sync_up_client", false, Kind.SECRET);
        }

        // A PIN, in sync_up_locks.
        register("sync_up_pin", "sync_up_locks", false, Kind.SECRET);
        register("sync_up_pin_salt", "sync_up_locks", false, Kind.SECRET);

        // S3, in sync_up_s3. The endpoint and bucket say where the reader keeps things.
        register("sync_up_s3_endpoint", "sync_up_s3", false, Kind.SERVER);
        for (String key : new String[]{"sync_up_s3_bucket", "sync_up_s3_access_key",
                "sync_up_s3_secret_key", "sync_up_s3_passphrase"}) {
            register(key, "sync_up_s3", false, Kind.SECRET);
        }

        // The Imgur proxy and Rimgo certificates, in sync_up_redirects.
        register("sync_up_redirect_imgur_proxy_address", REDIRECTS, false, Kind.SERVER);
        for (String key : new String[]{"sync_up_redirect_imgur_proxy_user",
                "sync_up_redirect_imgur_proxy_password",
                "sync_up_redirect_imgur_proxy_certificate",
                "sync_up_redirect_imgur_proxy_certificate_password",
                "sync_up_redirect_imgur_rimgo_cert|", "sync_up_redirect_imgur_rimgo_cert_pw|"}) {
            register(key, REDIRECTS, false, Kind.SECRET);
        }

        // A mirror's own server, in sync_up_servers.
        for (String site : new String[]{"sync_up_instagram", "sync_up_x"}) {
            for (String part : new String[]{"_instance", "_user", "_password", "_certificate",
                    "_certificate_password"}) {
                register(site + part, "sync_up_servers", false,
                        part.equals("_instance") ? Kind.SERVER : Kind.SECRET);
            }
        }
    }

    /** @return Every file of ours a secret is kept in, which is everything to read to hide them. */
    public static java.util.Set<String> files() {
        return new java.util.LinkedHashSet<>(FILE_OF.values());
    }

    /**
     * @return What a key holds, or {@link Kind#SECRET} for a key in one of those files that is
     *         not registered by name: anything kept beside secrets is treated as one.
     */
    public static Kind kindOf(String key) {
        if (key != null) {
            for (Map.Entry<String, Kind> each : KIND_OF.entrySet()) {
                String registered = each.getKey();
                if (registered.endsWith("|") ? key.startsWith(registered)
                        : key.equals(registered)) {
                    return each.getValue();
                }
            }
        }
        return Kind.SECRET;
    }

    private static volatile boolean swept;

    private PrivateSettings() {}

    /** @return Whether this key is a secret of ours. */
    public static boolean isPrivate(@Nullable String key) {
        if (key == null) {
            return false;
        }
        for (String registered : REGISTERED.keySet()) {
            if (registered.endsWith("|") ? key.startsWith(registered) : key.equals(registered)) {
                return true;
            }
        }
        return false;
    }

    /** @return Every registered key and prefix, for anything that has to scrub them. */
    public static List<String> registered() {
        return new ArrayList<>(REGISTERED.keySet());
    }

    /**
     * Put in front of whatever writes settings out.
     *
     * @return What is stored, less every secret. The map handed in is not written to.
     */
    public static Map<String, ?> withoutPrivate(@Nullable Map<String, ?> stored) {
        if (stored == null) {
            return null;
        }
        try {
            Map<String, Object> kept = new HashMap<>();
            int dropped = 0;
            for (Map.Entry<String, ?> each : stored.entrySet()) {
                if (isPrivate(each.getKey())) {
                    dropped++;
                } else {
                    kept.put(each.getKey(), each.getValue());
                }
            }
            if (dropped > 0) {
                final int count = dropped;
                Logger.printInfo(() -> "private: kept " + count + " secrets out of a backup");
            }
            // Left behind, then, and said so: a marker for each thing that was set up, so that a
            // copy restored from this can say what did not come with it.
            RestoredWithout.mark(kept);
            return kept;
        } catch (Exception ex) {
            // Never hand back what was asked about, since it is exactly what may hold one.
            Logger.printInfo(() -> "private: could not filter a backup, writing nothing", ex);
            return new HashMap<>();
        }
    }

    /** @return A secret, from its own file, moving it there first if an older build left it. */
    public static String text(Context context, String key) {
        String home = REGISTERED.get(key);
        if (context == null || home == null) {
            return "";
        }
        try {
            SharedPreferences ours = context.getSharedPreferences(home, Context.MODE_PRIVATE);
            String held = ours.getString(key, "");
            if (held != null && !held.isEmpty()) {
                return held;
            }
            // Not moved yet: the sweep runs off the drawing thread as the app starts, and this
            // may be asked first.
            for (SharedPreferences syncs : syncsFirst(context)) {
                String left = moveOut(syncs, ours, key);
                if (!left.isEmpty()) {
                    return left;
                }
            }
        } catch (Exception ex) {
            Logger.printInfo(() -> "private: could not read " + key + ": " + ex);
        }
        return "";
    }

    public static void put(Context context, String key, @Nullable String value) {
        String home = REGISTERED.get(key);
        if (context == null || home == null) {
            Logger.printInfo(() -> "private: " + key + " has nowhere of its own to go");
            return;
        }
        try {
            SharedPreferences.Editor editing =
                    context.getSharedPreferences(home, Context.MODE_PRIVATE).edit();
            if (value == null || value.trim().isEmpty()) {
                editing.remove(key);
            } else {
                editing.putString(key, value.trim());
            }
            editing.apply();
        } catch (Exception ex) {
            Logger.printInfo(() -> "private: could not write " + key + ": " + ex);
        }
    }

    /**
     * Called as the app starts. Moves every secret registered with a home out of every one of
     * Sync's settings files, once a process, off the drawing thread.
     *
     * <p><b>Every file, not only the signed-in account's.</b> Sync keeps a settings file per
     * account, and a secret written while another account was signed in sits in that one; a
     * backup made after switching to it would carry it.
     */
    public static void sweep(Context context) {
        if (swept || context == null) {
            return;
        }
        swept = true;
        final Context app = context.getApplicationContext() == null
                ? context : context.getApplicationContext();
        new Thread(() -> {
            try {
                int moved = 0;
                for (SharedPreferences syncs : everySyncFile(app)) {
                    for (Map.Entry<String, String> each : REGISTERED.entrySet()) {
                        if (each.getValue() == null || !syncs.contains(each.getKey())) {
                            continue;
                        }
                        moveOut(syncs, app.getSharedPreferences(each.getValue(),
                                Context.MODE_PRIVATE), each.getKey());
                        moved++;
                    }
                }
                if (moved > 0) {
                    final int count = moved;
                    Logger.printInfo(() -> "private: moved " + count
                            + " secrets out of Sync's own settings");
                }
            } catch (Throwable ex) {
                Logger.printInfo(() -> "private: could not sweep Sync's settings: " + ex);
            }
        }, "sync-up-private").start();
    }

    /**
     * Takes a secret out of one of Sync's files and into ours, keeping what is already ours.
     *
     * @return What was moved, or the empty string where there was nothing.
     */
    private static String moveOut(SharedPreferences syncs, SharedPreferences ours, String key) {
        if (!syncs.contains(key)) {
            return "";
        }
        String left = "";
        try {
            Object held = syncs.getAll().get(key);
            left = held instanceof String ? ((String) held).trim() : "";
        } catch (Exception ignored) {
            // Not a string, which a secret of ours never is. It is removed all the same.
        }
        String already = ours.getString(key, "");
        if (!left.isEmpty() && (already == null || already.isEmpty())) {
            // Committed rather than applied: the copy in Sync's file goes next, and the two
            // must not be able to end in the other order.
            ours.edit().putString(key, left).commit();
        }
        syncs.edit().remove(key).apply();
        return already == null || already.isEmpty() ? left : already;
    }

    /** The signed-in account's file first, then the app-wide one: the order a key is wanted in. */
    private static List<SharedPreferences> syncsFirst(Context context) {
        List<SharedPreferences> files = new ArrayList<>();
        try {
            if (t7.z.i()) {
                String named = t7.z.a();
                if (named != null && !named.isEmpty()) {
                    files.add(context.getSharedPreferences(named, Context.MODE_PRIVATE));
                }
            }
        } catch (Throwable ignored) {
            // Too early for Sync to say, or one set of settings for everyone.
        }
        files.add(PreferenceManager.getDefaultSharedPreferences(context));
        return files;
    }

    /** The signed-in account's file, the app-wide one, and every other settings file there is. */
    private static List<SharedPreferences> everySyncFile(Context context) {
        List<SharedPreferences> files = syncsFirst(context);
        File folder = new File(context.getApplicationInfo().dataDir, "shared_prefs");
        File[] there = folder.listFiles();
        if (there == null) {
            return files;
        }
        for (File each : there) {
            String name = each.getName();
            if (!name.endsWith(".xml")) {
                continue;
            }
            name = name.substring(0, name.length() - ".xml".length());
            // Ours, and the patches library's, are never Sync's.
            if (name.startsWith("sync_up_") || name.startsWith("morphe")) {
                continue;
            }
            SharedPreferences file = context.getSharedPreferences(name, Context.MODE_PRIVATE);
            if (!files.contains(file)) {
                files.add(file);
            }
        }
        return files;
    }
}
