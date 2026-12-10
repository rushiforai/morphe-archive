package app.morphe.extension.syncforreddit.settings;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.text.format.DateUtils;

import androidx.annotation.Nullable;
import androidx.documentfile.provider.DocumentFile;
import androidx.preference.Preference;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.OutputStream;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * Backs the settings up into Sync's own backup folder without being asked each time.
 *
 * <p><b>This writes Sync's backup, not one of ours.</b> The app already owns every part of it:
 * the folder a reader chose through the system picker, the permission on it that outlives a
 * restart, the file name with the date in it, the rule saying which settings may be carried, and
 * the JSON the Restore row reads back. What it has never had is anything to press the button, so
 * that is the whole of what is added — the file this writes is indistinguishable from the one
 * <i>Backup now</i> writes, and Sync's own <i>Restore from backup</i> lists it beside the rest.
 *
 * <p><b>Nothing of it is reimplemented, deliberately.</b> `pa.q.j4` is the key filter, and it is
 * asked rather than copied: it drops the account's name, the purchase token, the cached
 * subreddit icons, and the device's last known position, and a copy of that list here would be a
 * copy that goes stale. The same goes for the folder, which is reached through `h8.a` so that a
 * reader who moves it moves this with it.
 *
 * <p><b>Where it goes is where the reader put it.</b> If that folder is inside Drive, Dropbox,
 * Nextcloud, or anything else with a document provider, that app syncs it like any other file
 * and the backup leaves the device without this bundle knowing anything about any of them. If it
 * is an ordinary folder, the backup stays on the phone. Either way the choice was made on Sync's
 * own screen, and nothing here moves it.
 *
 * @noinspection unused
 */
public final class AutoBackup {
    /** Whether to write one without being asked. */
    public static final String AUTO = "sync_up_backup_auto";

    /** How many days to leave between them, as the string a list preference stores. */
    public static final String EVERY = "sync_up_backup_every";

    /** How many to keep in the folder, where 0 means every one of them. */
    public static final String KEEP = "sync_up_backup_keep";

    /** What Sync calls its backups, which is what makes one of ours one of its. */
    private static final String PREFIX = "sync_backup_";

    private static final String SUFFIX = ".txt";

    /** The date in the name, in Sync's own spelling, which is what sorts the folder. */
    private static final String STAMP = "yyyyMMdd-HHmmss";

    /** The name Sync's backup screen opens its settings under. */
    private static final String ASKING = "PreferencesBackupFragment";

    /** Our own file, which Sync neither reads nor writes, so this never travels in a backup. */
    private static final String STORE = "sync_up_backup";

    /** When the last one was written, per account, since the settings are per account too. */
    private static final String WRITTEN = "written-";

    private static final long A_DAY = 24L * 60 * 60 * 1000;

    /** Once per process: the app's way in is built again by a fold and by an account change. */
    private static boolean looked;

    private AutoBackup() {}

    public static boolean isPatchIncluded() {
        // Overridden by patch.
        return false;
    }

    // region What the reader asked for

    /** @return Whether a backup is wanted without being asked for. Off until it is turned on. */
    static boolean wanted() {
        return SyncUpSettings.flag(AUTO, false);
    }

    /** @return How long to leave between them, never less than a day. */
    private static long every() {
        int days = 7;
        try {
            days = Integer.parseInt(SyncUpSettings.word(EVERY, "7"));
        } catch (NumberFormatException ex) {
            Logger.printInfo(() -> "backup: how often is not a number, taking a week");
        }
        return Math.max(1, days) * A_DAY;
    }

    /** @return How many to leave in the folder, or 0 to leave every one of them. */
    static int keep() {
        try {
            return Math.max(0, Integer.parseInt(SyncUpSettings.word(KEEP, "0")));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    /** @return Our own file, or null where it cannot be reached. */
    @Nullable
    private static SharedPreferences ours() {
        Context context = Utils.getContext();
        if (context == null) {
            return null;
        }
        try {
            return context.getSharedPreferences(STORE, Context.MODE_PRIVATE);
        } catch (Exception ex) {
            Logger.printInfo(() -> "backup: could not reach what was last written: " + ex);
            return null;
        }
    }

    /**
     * @return When the last automatic backup was written for the account now signed in, or 0.
     *
     *         <p><b>Per account, because the backup is.</b> Sync points the settings framework
     *         at whichever account is signed in, so a backup is that account's settings and no
     *         other's. One moment remembered for the whole app would leave the second account
     *         waiting out the first's week before anything of theirs was ever written.
     */
    static long lastWritten() {
        SharedPreferences store = ours();
        if (store == null) {
            return 0;
        }
        try {
            return store.getLong(WRITTEN + SyncUpSettings.account(), 0);
        } catch (Exception ex) {
            return 0;
        }
    }

    private static void noteWritten(long when) {
        SharedPreferences store = ours();
        if (store != null) {
            store.edit().putLong(WRITTEN + SyncUpSettings.account(), when).apply();
        }
    }

    // endregion

    // region Writing one

    /**
     * Called as the app opens: writes a backup where one is due.
     *
     * <p>Nothing is shown from here, and nothing may be. The activity is built again when a
     * foldable is opened and again when the account is changed, so anything that puts up a
     * window here puts it up over and over — and a dialog shown while an activity is being
     * created has taken this app down before now. This is a file write on a background thread
     * and nothing else.
     */
    public static void atAppOpen(Activity activity) {
        if (!isPatchIncluded() || looked) {
            return;
        }
        looked = true;
        Utils.runOnBackgroundThread(() -> {
            try {
                if (!wanted()) {
                    return;
                }
                // The folder is chosen on Sync's own screen, through the system picker, and this
                // has no business asking for it: a reader who has never set one up has not asked
                // for a folder to be filled. S3 is the other place a backup can go, and either
                // is enough on its own.
                boolean toFolder = h8.a.c();
                boolean toS3 = S3Backup.isPatchIncluded() && S3Backup.wantedAutomatically();
                if (!toFolder && !toS3) {
                    Logger.printInfo(() -> "backup: nowhere has been chosen, so none written");
                    return;
                }
                long since = System.currentTimeMillis() - lastWritten();
                if (since < every()) {
                    return;
                }
                boolean written = toFolder && writeOne();
                if (toS3 && S3Backup.sendAutomatically(asText())) {
                    written = true;
                }
                if (written) {
                    noteWritten(System.currentTimeMillis());
                }
            } catch (Exception ex) {
                Logger.printInfo(() -> "backup: could not be thought about: " + ex);
            }
        });
    }

    /**
     * Writes one backup into Sync's folder, as Sync's own button does.
     *
     * @return Whether one was written.
     */
    private static boolean writeOne() {
        Context context = Utils.getContext();
        if (context == null) {
            return false;
        }
        try {
            JSONObject carrying = settings();
            int keys = carrying.length();

            String named = PREFIX + new SimpleDateFormat(STAMP, Locale.US).format(new Date());
            DocumentFile file = h8.a.b(named);
            if (file == null) {
                Logger.printInfo(() -> "backup: the folder would not take " + named);
                return false;
            }

            Uri at = file.getUri();
            try (OutputStream to = context.getContentResolver().openOutputStream(at)) {
                if (to == null) {
                    Logger.printInfo(() -> "backup: nothing to write " + named + " into");
                    return false;
                }
                // Four spaces, as Sync writes it, so that a reader opening one of each cannot
                // tell them apart.
                to.write(carrying.toString(4).getBytes(Charset.forName("UTF-8")));
            }

            Logger.printInfo(() -> "backup: wrote " + named + SUFFIX + " with " + keys
                    + " settings");
            prune();
            return true;
        } catch (Exception ex) {
            Logger.printInfo(() -> "backup: could not be written: " + ex);
            return false;
        }
    }

    /** @return The settings a backup carries, written out as Sync writes them. */
    static String asText() throws org.json.JSONException {
        // Four spaces, as Sync writes it, so that a reader opening one of each cannot tell them
        // apart.
        return settings().toString(4);
    }

    /**
     * @return The settings a backup carries, in the shape Sync's own Restore reads.
     *
     *         <p>A string, a boolean, a number, and a set of strings are the five things the
     *         framework keeps, and each goes in as itself so that reading one back asks for what
     *         it is. Anything else is left out rather than written as its own description, which
     *         is what Sync does with it too.
     */
    private static JSONObject settings() {
        JSONObject out = new JSONObject();
        SharedPreferences from = t7.z.g(ASKING);
        Map<String, ?> all = PrivateSettings.withoutPrivate(CompleteBackups.withDefaults(from.getAll()));
        for (Map.Entry<String, ?> each : all.entrySet()) {
            String key = each.getKey();
            Object value = each.getValue();
            try {
                if (key == null || value == null || pa.q.j4(key)) {
                    continue;
                }
                if (value instanceof Float || value instanceof String
                        || value instanceof Boolean || value instanceof Long
                        || value instanceof Integer) {
                    out.put(key, value);
                } else if (value instanceof Set) {
                    JSONArray among = new JSONArray();
                    for (Object one : (Set<?>) value) {
                        among.put(one);
                    }
                    out.put(key, among);
                }
            } catch (Exception ex) {
                Logger.printInfo(() -> "backup: left " + key + " out: " + ex);
            }
        }
        return out;
    }

    // endregion

    // region Keeping the folder from filling up

    /**
     * Takes the oldest backups away where more are being kept than were asked for.
     *
     * <p><b>Only ever the ones this bundle would have written, and only when a number was
     * named.</b> The folder is the reader's own and may hold anything at all, so nothing is
     * taken that is not named exactly as Sync names a backup, and the default is to keep every
     * one of them: a reader who has not asked for old backups to go does not lose any.
     */
    private static void prune() {
        int keeping = keep();
        if (keeping <= 0) {
            return;
        }
        Context context = Utils.getContext();
        if (context == null) {
            return;
        }
        try {
            DocumentFile folder = DocumentFile.fromTreeUri(context, h8.a.a());
            if (folder == null) {
                return;
            }
            DocumentFile[] held = folder.listFiles();
            if (held == null) {
                return;
            }
            List<DocumentFile> backups = new ArrayList<>();
            for (DocumentFile one : held) {
                String name = one.getName();
                if (name != null && name.startsWith(PREFIX) && name.endsWith(SUFFIX)) {
                    backups.add(one);
                }
            }
            if (backups.size() <= keeping) {
                return;
            }
            // The date is in the name and is written widest part first, so sorting the names
            // sorts the backups. Nothing here reads a file to find out how old it is.
            Collections.sort(backups, (one, other) ->
                    String.valueOf(one.getName()).compareTo(String.valueOf(other.getName())));
            int taking = backups.size() - keeping;
            int taken = 0;
            for (int at = 0; at < taking; at++) {
                if (backups.get(at).delete()) {
                    taken++;
                }
            }
            int gone = taken;
            Logger.printInfo(() -> "backup: took " + gone + " older backups away, keeping "
                    + keeping);
        } catch (Exception ex) {
            Logger.printInfo(() -> "backup: could not tidy the folder: " + ex);
        }
    }

    // endregion

    // region The rows

    /**
     * Wires the rows, where this is the screen that holds them.
     *
     * <p>Only the summary is written: the switch and the two lists are Sync's own kinds of row
     * and keep themselves, and the two lists follow the switch through `android:dependency`,
     * which works because the switch is a checkbox.
     */
    public static void settle(pa.d screen) {
        if (screen == null || !isPatchIncluded()) {
            return;
        }
        try {
            Preference row = screen.y(AUTO);
            if (row == null) {
                // Some other screen of the settings; nothing here belongs to it.
                return;
            }
            row.D0(said());
        } catch (Exception ex) {
            Logger.printInfo(() -> "backup: could not word the automatic row: " + ex);
        }
    }

    /**
     * @return What the switch reads under its name.
     *
     *         <p><b>It never says on or off, and that is the point.</b> The switch beside it
     *         says which, and this is written as the screen loads rather than as the switch is
     *         tapped — so a summary carrying the state read `Off.` under a switch that had just
     *         been turned on, until the screen was left and opened again. What goes here is the
     *         thing a switch cannot show: that there is no folder yet, or when the last one was
     *         written.
     */
    private static String said() {
        if (!h8.a.c() && !(S3Backup.isPatchIncluded() && S3Backup.wantedAutomatically())) {
            if (S3Backup.isPatchIncluded()) {
                return "Choose a backup directory above, or send backups to S3 below. Until "
                        + "one of them is set up, nothing is written.";
            }
            return "Choose a backup directory above first. Backups are written into the folder "
                    + "you pick there.";
        }
        long last = lastWritten();
        if (last <= 0) {
            return "Back up on its own as well as when you tap Backup now.";
        }
        return "The last automatic backup was written "
                + DateUtils.getRelativeTimeSpanString(
                        last, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS) + ".";
    }

    // endregion

}
