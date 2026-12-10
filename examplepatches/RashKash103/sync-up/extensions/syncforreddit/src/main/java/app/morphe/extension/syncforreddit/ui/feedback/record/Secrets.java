package app.morphe.extension.syncforreddit.ui.feedback.record;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.preference.PreferenceManager;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.settings.PrivateSettings;

/**
 * Everything this copy holds that a report must not, gathered so that {@link Scrub} can take it
 * out.
 *
 * <p><b>This reads private things in order to remove them, and nothing it reads is ever
 * written anywhere.</b> It is the one place in the report path that looks at the settings files
 * in bulk, and that is the point: a secret that is not known cannot be found in a log. What it
 * gathers lives only in the {@link Scrub} it builds, which is used and dropped.
 *
 * <ul>
 *   <li>Every value in every file of ours that {@link PrivateSettings} keeps secrets in: keys,
 *       passwords, passphrases, certificates, and the addresses of servers the reader runs,
 *       whose hosts are taken out as well as the whole address.
 *   <li>Every account name and refresh token in Sync's own account table.
 *   <li>Every value Sync itself keeps out of its own backups — the account name, the purchase
 *       token, the location — since Sync already decided those were not to travel.
 * </ul>
 */
public final class Secrets {
    /** Hosts that are everybody's, and never the reader's own. */
    private static final String[] EVERYBODYS = {
            "reddit.com", "redd.it", "redditmedia.com", "redditstatic.com", "imgur.com",
    };

    /** Values in our files that are plainly not secrets: switches and small numbers. */
    private static final int SHORTEST = 6;

    private Secrets() {}

    /** @return A scrubber that knows everything this copy holds. */
    public static Scrub of(Context context) {
        Set<String> secrets = new LinkedHashSet<>();
        Set<String> names = new LinkedHashSet<>();
        Set<String> hosts = new LinkedHashSet<>();
        if (context == null) {
            return new Scrub(secrets, names, hosts);
        }

        // Every file the registry says a secret lives in, read whole: anything kept beside a
        // secret is treated as one. A patch that registers a new secret is covered here, in the
        // log, and on the screen during a recording, with nothing else to change.
        for (String file : PrivateSettings.files()) {
            try {
                SharedPreferences ours = context.getSharedPreferences(file, Context.MODE_PRIVATE);
                for (Map.Entry<String, ?> each : ours.getAll().entrySet()) {
                    if ("sync_up_s3_region".equals(each.getKey())) {
                        // A region names a data centre or, in Garage, a word from its config,
                        // never anything of the reader's. Hidden, it took "Garage" out of the
                        // S3 screen's own words.
                        continue;
                    }
                    switch (PrivateSettings.kindOf(each.getKey())) {
                        case REPEATS:
                            // Only repeats a server key's addresses, beside public ones that
                            // have to stay readable.
                            break;
                        case SERVER:
                            gather(each.getValue(), secrets, hosts);
                            break;
                        default:
                            gather(each.getValue(), secrets, null);
                            break;
                    }
                }
            } catch (Throwable ex) {
                Logger.printInfo(() -> "record: could not read " + file + " to clean with: " + ex);
            }
        }

        accounts(context, names, secrets);
        whatSyncKeepsBack(context, names, secrets);

        try {
            if (t7.z.i()) {
                String signedIn = t7.z.a();
                if (signedIn != null) {
                    names.add(signedIn);
                }
            }
        } catch (Throwable ignored) {
            // Too early, or nobody signed in.
        }
        return new Scrub(secrets, names, hosts);
    }

    private static void gather(Object value, Set<String> secrets, Set<String> hosts) {
        if (value instanceof Set) {
            for (Object each : (Set<?>) value) {
                gather(each, secrets, hosts);
            }
            return;
        }
        if (!(value instanceof String)) {
            return;
        }
        String text = ((String) value).trim();
        if (text.length() < SHORTEST) {
            return;
        }
        secrets.add(text);
        // A list is kept one to a line, and a certificate runs over many: each line is a value
        // that can turn up on its own.
        for (String line : text.split("\\r?\\n")) {
            String trimmed = line.trim();
            if (trimmed.length() >= SHORTEST) {
                secrets.add(trimmed);
                if (hosts != null && (trimmed.contains("://")
                        || trimmed.matches("[A-Za-z0-9.-]+\\.[A-Za-z]{2,}(:\\d+)?"))) {
                    String host = Scrub.hostOf(trimmed);
                    if (!host.isEmpty() && !isEverybodys(host)) {
                        hosts.add(host);
                    }
                }
            }
        }
    }

    private static boolean isEverybodys(String host) {
        for (String each : EVERYBODYS) {
            if (host.equals(each) || host.endsWith("." + each)) {
                return true;
            }
        }
        return false;
    }

    /** Every account Sync has signed in, from its own table. */
    private static void accounts(Context context, Set<String> names, Set<String> secrets) {
        for (String database : context.databaseList()) {
            if (database.endsWith("-journal") || database.endsWith("-wal")
                    || database.endsWith("-shm")) {
                continue;
            }
            File path = context.getDatabasePath(database);
            SQLiteDatabase opened = null;
            Cursor rows = null;
            try {
                opened = SQLiteDatabase.openDatabase(path.getPath(), null,
                        SQLiteDatabase.OPEN_READONLY);
                rows = opened.rawQuery("SELECT name FROM sqlite_master WHERE type='table' "
                        + "AND name='tbl_accounts'", null);
                boolean has = rows.moveToFirst();
                rows.close();
                rows = null;
                if (!has) {
                    continue;
                }
                rows = opened.rawQuery(
                        "SELECT account_name, account_refresh_token FROM tbl_accounts", null);
                while (rows.moveToNext()) {
                    String name = rows.getString(0);
                    String token = rows.getString(1);
                    if (name != null) {
                        names.add(name);
                    }
                    if (token != null) {
                        secrets.add(token);
                    }
                }
            } catch (Throwable ex) {
                Logger.printDebug(() -> "record: " + database + " holds no accounts: " + ex);
            } finally {
                if (rows != null) {
                    rows.close();
                }
                if (opened != null) {
                    opened.close();
                }
            }
        }
    }

    /**
     * What Sync drops from its own backups, read from the settings it keeps them in. Sync's
     * rule is asked rather than copied: whatever it decides is not to travel is not to be
     * reported either.
     */
    private static void whatSyncKeepsBack(Context context, Set<String> names,
                                          Set<String> secrets) {
        List<SharedPreferences> files = new ArrayList<>();
        files.add(PreferenceManager.getDefaultSharedPreferences(context));
        try {
            files.add(t7.z.g("PreferencesBackupFragment"));
        } catch (Throwable ignored) {
            // One set of settings for everyone.
        }
        for (SharedPreferences file : files) {
            if (file == null) {
                continue;
            }
            try {
                for (Map.Entry<String, ?> each : file.getAll().entrySet()) {
                    String key = each.getKey();
                    Object value = each.getValue();
                    if (key == null || !(value instanceof String)) {
                        continue;
                    }
                    if (key.equals("username")) {
                        // Its default is the words "Logged out", which is nobody's name.
                        if (!"Logged out".equals(value)) {
                            names.add((String) value);
                        }
                    } else if (key.contains("token") || pa.q.j4(key)) {
                        String text = ((String) value).trim();
                        if (text.length() >= SHORTEST && !text.startsWith("{")
                                && !text.startsWith("[")) {
                            secrets.add(text);
                        }
                    }
                }
            } catch (Throwable ex) {
                Logger.printInfo(() -> "record: could not read Sync's settings to clean with: "
                        + ex);
            }
        }
    }
}
