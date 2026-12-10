package app.morphe.extension.syncforreddit.settings;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.text.InputType;
import android.text.format.DateUtils;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;
import androidx.preference.Preference;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.syncforreddit.mirror.MirrorAlerts;

/**
 * Sends Sync's backup to a bucket in S3-compatible storage, and restores one from there.
 *
 * <p><b>The same backup, somewhere else.</b> What is sent is exactly what Sync's own
 * <i>Backup now</i> writes and what the automatic backup writes into the folder — the same keys,
 * the same filter, the same JSON — so a file taken out of the bucket by hand restores through
 * Sync's own <i>Restore from backup</i> as well, unless it was encrypted.
 *
 * <p><b>Restoring is Sync's own restore, done again.</b> Sync reads the file, skips whatever
 * {@code pa.q.j4} says a backup must not carry, writes each key back as its own type, and
 * shows its <i>Settings restored</i> sheet offering a restart. This does the same, in the same
 * order, into the same settings, and then shows that same sheet — so a restore from the bucket
 * merges exactly as one from a file does, and an older backup missing keys restores as it
 * always has.
 *
 * <p><b>Each account's backups are kept in a folder of its own</b>, named for the account, and
 * where the build asked for it a reader is only offered their own account's. That is a
 * courtesy and not a lock: everyone shares the key to the bucket, and the key can read all of
 * it.
 *
 * @noinspection unused
 */
public final class S3Backup {
    /** Whether automatic backups are sent here as well, kept with the rest of the account's. */
    public static final String AUTO = "sync_up_s3_auto";

    private static final String HELP = "sync_up_s3_help";
    private static final String TEST = "sync_up_s3_test";
    private static final String NOW = "sync_up_s3_backup_now";
    private static final String RESTORE = "sync_up_s3_restore";

    /** What Sync calls its backups, so that one taken out of the bucket reads as one. */
    private static final String PREFIX = "sync_backup_";
    private static final String STAMP = "yyyyMMdd-HHmmss";
    private static final String PLAIN = ".txt";
    private static final String SEALED = ".txt.enc";

    /** The folder a backup goes in where nobody is signed in. */
    private static final String SIGNED_OUT = "signed-out";

    /** Whose backup a key is, and when it was written: `<folder>/<account>/sync_backup_<stamp>`. */
    private static final Pattern A_BACKUP = Pattern.compile(
            "(?:^|/)([^/]+)/" + PREFIX + "(\\d{8}-\\d{6})(\\.txt(?:\\.enc)?)$");

    /** The name Sync's backup screen opens its settings under. */
    private static final String ASKING = "PreferencesBackupFragment";

    /** Our own file, holding when the last automatic one went and whether it failed. */
    private static final String STATE = "sync_up_s3_state";
    private static final String SENT = "sent-";
    private static final String FAILED = "failed";
    private static final String FAILED_AT = "failed-at";

    /** How far the typing fields are held off the edges of a dialog, in dp. */
    private static final int AN_EDGE = 20;

    /** At most this many are offered to restore from; the rest are older still. */
    private static final int OFFERED = 100;

    private S3Backup() {}

    public static boolean isPatchIncluded() {
        // Overridden by patch.
        return false;
    }

    // region Where a backup goes

    /**
     * @return Whoever is signed in, in lower case, or null where nobody is.
     *
     *         <p>Asked of Sync directly rather than through {@link SyncUpSettings#account()},
     *         which answers null for an account whose own settings file has not been set up
     *         yet — a signed-in reader whose backups would then have gone under
     *         <i>signed-out</i>, and been offered to nobody once they had a file of their own.
     */
    @Nullable
    private static String account() {
        try {
            String whose = t7.z.a();
            return whose == null || whose.trim().isEmpty() ? null : whose.trim();
        } catch (Throwable ex) {
            return null;
        }
    }

    private static String accountFolder() {
        String whose = account();
        return whose == null ? SIGNED_OUT : whose;
    }

    private static String keyFor(Date when, boolean sealed) {
        return S3Settings.folder() + "/" + accountFolder() + "/" + PREFIX
                + new SimpleDateFormat(STAMP, Locale.US).format(when)
                + (sealed ? SEALED : PLAIN);
    }

    /** One backup in the bucket. */
    static final class Held implements Comparable<Held> {
        final String key;
        final String account;
        final String stamp;
        final boolean sealed;

        Held(String key, String account, String stamp, boolean sealed) {
            this.key = key;
            this.account = account;
            this.stamp = stamp;
            this.sealed = sealed;
        }

        @Nullable
        static Held read(String key, String folder) {
            if (!key.startsWith(folder + "/")) {
                return null;
            }
            Matcher matched = A_BACKUP.matcher(key.substring(folder.length() + 1));
            if (!matched.matches()) {
                return null;
            }
            return new Held(key, matched.group(1), matched.group(2),
                    SEALED.equals(matched.group(3)));
        }

        @Nullable
        Date when() {
            try {
                return new SimpleDateFormat(STAMP, Locale.US).parse(stamp);
            } catch (Exception ex) {
                return null;
            }
        }

        /** Newest first, and within one moment by account so the order is always the same. */
        @Override
        public int compareTo(Held other) {
            int byTime = other.stamp.compareTo(stamp);
            return byTime != 0 ? byTime : account.compareTo(other.account);
        }
    }

    // endregion

    // region Sending one

    /**
     * Writes one backup into the bucket.
     *
     * @return The key it was written under.
     */
    private static String send(String text) throws Exception {
        S3Client client = S3Client.fromSettings();
        byte[] body = text.getBytes(StandardCharsets.UTF_8);
        String passphrase = S3Settings.passphrase();
        boolean sealing = !passphrase.isEmpty();
        if (sealing) {
            body = S3Crypt.encrypt(body, passphrase);
        }
        String key = keyFor(new Date(), sealing);
        client.put(key, body, sealing ? "application/octet-stream" : "text/plain; charset=utf-8");
        Logger.printInfo(() -> "s3: sent a backup of " + text.length() + " characters"
                + (sealing ? ", encrypted" : ""));
        prune(client);
        return key;
    }

    /**
     * Takes this account's oldest backups away where more are kept than were asked for.
     *
     * <p>The same number the automatic backup keeps in the folder, and the same default of
     * keeping every one. Only this account's, and only what is named exactly as a backup:
     * whatever else is in the bucket is the reader's own business.
     */
    private static void prune(S3Client client) {
        int keeping = AutoBackup.keep();
        if (keeping <= 0) {
            return;
        }
        try {
            String folder = S3Settings.folder();
            List<Held> ours = new ArrayList<>();
            for (String key : client.list(folder + "/" + accountFolder() + "/")) {
                Held held = Held.read(key, folder);
                if (held != null) {
                    ours.add(held);
                }
            }
            if (ours.size() <= keeping) {
                return;
            }
            Collections.sort(ours);
            int taken = 0;
            for (int at = keeping; at < ours.size(); at++) {
                client.delete(ours.get(at).key);
                taken++;
            }
            int gone = taken;
            Logger.printInfo(() -> "s3: took " + gone + " older backups away, keeping " + keeping);
        } catch (Exception ex) {
            Logger.printInfo(() -> "s3: could not tidy the bucket: " + ex);
        }
    }

    /** @return Whether automatic backups are to be sent here, and there is somewhere to send. */
    static boolean wantedAutomatically() {
        return SyncUpSettings.flag(AUTO, false) && S3Settings.configured();
    }

    /**
     * Sends an automatic backup, on the thread that is already writing one.
     *
     * @return Whether it went.
     */
    static boolean sendAutomatically(String text) {
        try {
            send(text);
            SharedPreferences state = state();
            if (state != null) {
                state.edit().putLong(SENT + accountFolder(), System.currentTimeMillis())
                        .remove(FAILED).remove(FAILED_AT).apply();
            }
            return true;
        } catch (Exception ex) {
            String why = reason(ex);
            Logger.printInfo(() -> "s3: an automatic backup did not go: " + why);
            SharedPreferences state = state();
            if (state != null) {
                state.edit().putString(FAILED, why)
                        .putLong(FAILED_AT, System.currentTimeMillis()).apply();
            }
            return false;
        }
    }

    @Nullable
    private static SharedPreferences state() {
        Context context = Utils.getContext();
        if (context == null) {
            return null;
        }
        try {
            return context.getSharedPreferences(STATE, Context.MODE_PRIVATE);
        } catch (Exception ex) {
            return null;
        }
    }

    private static String reason(Exception ex) {
        if (ex instanceof S3Client.Failure || ex instanceof S3Crypt.WrongPassphrase) {
            return ex.getMessage();
        }
        return "Something went wrong: " + ex;
    }

    // endregion

    // region Restoring one

    /** @return The backups this reader may restore, newest first. */
    private static List<Held> restorable() throws Exception {
        S3Client client = S3Client.fromSettings();
        String folder = S3Settings.folder();
        String prefix = S3Settings.perAccount()
                ? folder + "/" + accountFolder() + "/"
                : folder + "/";
        List<Held> found = new ArrayList<>();
        for (String key : client.list(prefix)) {
            Held held = Held.read(key, folder);
            if (held == null) {
                continue;
            }
            // Asked again of each one rather than trusting the prefix: an account named as a
            // prefix of another's must not be offered the other's.
            if (S3Settings.perAccount() && !held.account.equals(accountFolder())) {
                continue;
            }
            found.add(held);
        }
        Collections.sort(found);
        return found.size() > OFFERED ? new ArrayList<>(found.subList(0, OFFERED)) : found;
    }

    /**
     * Reads a backup out of the bucket and merges it into the settings, exactly as Sync's own
     * restore does.
     *
     * @return How many settings were written.
     */
    private static int restore(Held held) throws Exception {
        if (S3Settings.perAccount() && !held.account.equals(accountFolder())) {
            // The list never offers one, and this is the second of the two places that say no.
            throw new S3Client.Failure("That backup belongs to another account.");
        }
        byte[] body = S3Client.fromSettings().get(held.key);
        if (S3Crypt.isEncrypted(body)) {
            String passphrase = S3Settings.passphrase();
            if (passphrase.isEmpty()) {
                throw new S3Client.Failure("This backup is encrypted. Set the encryption "
                        + "passphrase it was made with first.");
            }
            try {
                body = S3Crypt.decrypt(body, passphrase);
            } catch (java.security.GeneralSecurityException ex) {
                // Marked as one of ours and too short or damaged to be opened at all.
                throw new S3Client.Failure("That file is not a settings backup.");
            }
        }

        JSONObject backup;
        try {
            backup = new JSONObject(new String(body, StandardCharsets.UTF_8));
        } catch (Exception ex) {
            throw new S3Client.Failure("That file is not a settings backup.");
        }

        SharedPreferences.Editor editing = t7.z.g(ASKING).edit();
        int written = 0;
        Iterator<String> keys = backup.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            Object value = backup.opt(key);
            if (key == null || value == null || pa.q.j4(key)) {
                continue;
            }
            if (value instanceof Integer) {
                editing.putInt(key, (Integer) value);
            } else if (value instanceof String) {
                editing.putString(key, (String) value);
            } else if (value instanceof Boolean) {
                editing.putBoolean(key, (Boolean) value);
            } else if (value instanceof Float) {
                editing.putFloat(key, (Float) value);
            } else if (value instanceof Long) {
                editing.putLong(key, (Long) value);
            } else if (value instanceof JSONArray) {
                JSONArray among = (JSONArray) value;
                java.util.HashSet<String> set = new java.util.HashSet<>();
                for (int at = 0; at < among.length(); at++) {
                    set.add(among.getString(at));
                }
                editing.putStringSet(key, set);
            } else {
                // A Double among them is what Sync leaves out too: it never wrote one.
                Logger.printInfo(() -> "s3: left " + key + " out, as Sync would");
                continue;
            }
            written++;
        }
        editing.apply();
        int count = written;
        Logger.printInfo(() -> "s3: restored " + count + " settings");
        return count;
    }

    // endregion

    // region The rows

    /** Wires the rows, where this is a screen that holds them. */
    public static void settle(pa.d screen) {
        if (screen == null || !isPatchIncluded()) {
            return;
        }
        try {
            if (screen.y(S3Settings.ENDPOINT) == null && screen.y(NOW) == null) {
                // Some other screen of the settings; nothing here belongs to it.
                return;
            }
            for (String key : S3Settings.ALL) {
                Preference row = screen.y(key);
                if (row != null) {
                    wire(screen, row, key);
                }
            }
            action(screen, HELP, () -> {
                Context context = contextOf(screen);
                if (context != null) {
                    app.morphe.extension.syncforreddit.help.Help.show(context, "s3-backups");
                }
            });
            action(screen, TEST, () -> test(screen));
            action(screen, NOW, () -> backUpNow(screen));
            action(screen, RESTORE, () -> chooseOne(screen));
            sayWhatTheActionsNeed(screen);
        } catch (Exception ex) {
            Logger.printInfo(() -> "s3: could not wire the rows: " + ex);
        }
    }

    private static void action(pa.d screen, String key, Runnable what) {
        Preference row = screen.y(key);
        if (row == null) {
            return;
        }
        row.A0(tapped -> {
            what.run();
            return true;
        });
    }

    /**
     * The three actions and the switch are of no use until there is somewhere to reach.
     *
     * <p>Asked again after every change, not only as the screen loads: the last key typed in
     * is what makes them usable, and a reader should not have to leave and come back to use
     * them.
     */
    private static void sayWhatTheActionsNeed(pa.d screen) {
        Preference auto = screen.y(AUTO);
        if (auto != null) {
            auto.D0(autoSaid());
        }
        boolean ready = S3Settings.configured();
        for (String key : new String[]{TEST, NOW, RESTORE, AUTO}) {
            Preference row = screen.y(key);
            if (row != null) {
                row.q0(ready);
            }
        }
    }

    private static void wire(pa.d screen, Preference row, String key) {
        Runnable changed = () -> {
            row.D0(said(key));
            sayWhatTheActionsNeed(screen);
        };
        row.D0(said(key));
        if (S3Settings.locked()) {
            // Faded, and saying why, rather than answering a tap with nothing.
            row.q0(false);
            return;
        }
        row.q0(true);
        row.A0(tapped -> {
            if (S3Settings.PATH_STYLE.equals(key)) {
                String wanted = S3Settings.pathStyle() ? "false" : "true";
                String given = S3Settings.bakedFor(key).trim();
                if (wanted.equalsIgnoreCase(given.isEmpty() ? "false" : given)) {
                    // Back to what the build gave, or to the default, rather than a typed copy
                    // of it: a switch has no Clear button, so this is how it is handed back.
                    S3Settings.reset(key);
                } else {
                    S3Settings.set(key, wanted);
                }
                changed.run();
            } else {
                ask(tapped, key, changed);
            }
            return true;
        });
    }

    private static String titleOf(String key) {
        switch (key) {
            case S3Settings.ENDPOINT:
                return "Endpoint";
            case S3Settings.REGION:
                return "Region";
            case S3Settings.BUCKET:
                return "Bucket";
            case S3Settings.FOLDER:
                return "Folder in the bucket";
            case S3Settings.ACCESS_KEY:
                return "Access key ID";
            case S3Settings.SECRET_KEY:
                return "Secret access key";
            case S3Settings.PASSPHRASE:
                return "Encryption passphrase";
            default:
                return "";
        }
    }

    private static String hintOf(String key) {
        switch (key) {
            case S3Settings.ENDPOINT:
                return "https://s3.example.com";
            case S3Settings.REGION:
                return S3Settings.DEFAULT_REGION;
            case S3Settings.FOLDER:
                return S3Settings.DEFAULT_FOLDER;
            default:
                return "";
        }
    }

    /**
     * What a row reads under its name.
     *
     * <p><b>A sensitive value is never shown, wherever it came from.</b> One given when
     * patching says so and nothing more, so nobody holding the phone can read the key to the
     * bucket off the screen; one typed in the app is treated the same, since whoever typed it
     * already knows it.
     */
    static String said(String key) {
        String value = S3Settings.value(key);
        boolean baked = S3Settings.isBaked(key);
        String locked = S3Settings.locked() ? " Locked by whoever patched this app." : "";

        if (S3Settings.PATH_STYLE.equals(key)) {
            return (S3Settings.pathStyle()
                    ? "On. The bucket is named in the path, as most self-hosted storage needs."
                    : "Off. The bucket is named in the host name, as Amazon S3 expects.")
                    + (baked ? " Set while patching." : "") + locked;
        }

        if (S3Settings.isSensitive(key)) {
            if (value.isEmpty()) {
                return (S3Settings.PASSPHRASE.equals(key)
                        ? "Not set, so backups are sent unencrypted."
                        : "Not set.") + locked;
            }
            String set = baked ? "Set while patching." : "Set.";
            if (S3Settings.PASSPHRASE.equals(key)) {
                set += " Backups are encrypted before they are sent.";
            }
            return set + locked;
        }

        if (value.isEmpty()) {
            if (S3Settings.REGION.equals(key)) {
                return S3Settings.DEFAULT_REGION + " (the default)" + locked;
            }
            if (S3Settings.FOLDER.equals(key)) {
                return S3Settings.DEFAULT_FOLDER + " (the default)" + locked;
            }
            return "Not set." + locked;
        }
        // What is actually used, rather than what was typed: a folder written with slashes
        // round it, or an endpoint without its scheme, reads as what requests will ask for.
        if (S3Settings.ENDPOINT.equals(key)) {
            value = S3Settings.endpoint();
        } else if (S3Settings.FOLDER.equals(key)) {
            value = S3Settings.folder();
        }
        return value + (baked ? " (set while patching)" : "") + locked;
    }

    private static void ask(Preference row, String key, Runnable changed) {
        // A field holding a secret is not put on a screen that is being recorded.
        if (app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.refuseEditing(row.k())) {
            return;
        }
        Context context = row.k();
        boolean sensitive = S3Settings.isSensitive(key);
        boolean twice = S3Settings.PASSPHRASE.equals(key);

        LinearLayout around = new LinearLayout(context);
        around.setOrientation(LinearLayout.VERTICAL);
        int edge = Math.round(AN_EDGE * context.getResources().getDisplayMetrics().density);
        around.setPadding(edge, edge / 2, edge, 0);

        EditText typing = field(context, key);
        if (sensitive) {
            // Never filled in with what is held: a field is somewhere it can be read off.
            typing.setHint(S3Settings.value(key).isEmpty() ? titleOf(key) : "Type a new one");
        } else {
            typing.setText(S3Settings.value(key));
            typing.setSelection(typing.getText().length());
            typing.setHint(hintOf(key));
        }
        around.addView(typing);

        EditText again = null;
        if (twice) {
            // A passphrase mistyped once is a backup nobody can open, so it is typed twice.
            again = field(context, key);
            again.setHint("The same again");
            around.addView(again);
        }
        EditText confirming = again;

        AlertDialog.Builder asking = new AlertDialog.Builder(context)
                .setTitle(titleOf(key))
                .setView(around)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    String typed = typing.getText().toString();
                    if (sensitive && typed.isEmpty()) {
                        // An empty secret field is leaving it as it was, not clearing it: the
                        // field starts empty on purpose. Clearing is its own button.
                        return;
                    }
                    if (confirming != null && !typed.equals(confirming.getText().toString())) {
                        tell(context, titleOf(key),
                                "The two did not match, so nothing was changed.");
                        return;
                    }
                    S3Settings.set(key, typed);
                    changed.run();
                });

        if (S3Settings.isTyped(key)) {
            boolean back = !S3Settings.bakedFor(key).trim().isEmpty();
            asking.setNeutralButton(back ? "Use the patched one" : "Clear", (dialog, which) -> {
                S3Settings.reset(key);
                changed.run();
            });
        }

        AlertDialog prompt = asking.create();
        if (prompt.getWindow() != null) {
            prompt.getWindow().setSoftInputMode(
                    WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
        typing.requestFocus();
        prompt.show();
        app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.shown(prompt);
    }

    private static EditText field(Context context, String key) {
        EditText typing = new EditText(context);
        typing.setSingleLine(true);
        int kind = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS;
        if (S3Settings.SECRET_KEY.equals(key) || S3Settings.PASSPHRASE.equals(key)) {
            kind = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        } else if (S3Settings.ACCESS_KEY.equals(key)) {
            kind = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD;
        } else if (S3Settings.ENDPOINT.equals(key)) {
            kind = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI;
        }
        typing.setInputType(kind);
        return typing;
    }

    /** What the automatic switch says: what a switch cannot, which is how the last one went. */
    private static String autoSaid() {
        if (!S3Settings.configured()) {
            return "Set the storage up above first.";
        }
        if (!AutoBackup.wanted()) {
            return "Works with Back up automatically above, which has to be on as well.";
        }
        SharedPreferences state = state();
        String failed = state == null ? null : state.getString(FAILED, null);
        if (failed != null) {
            return "The last one did not go: " + failed;
        }
        long sent = state == null ? 0 : state.getLong(SENT + accountFolder(), 0);
        if (sent <= 0) {
            return "Each automatic backup is sent here as well.";
        }
        long now = System.currentTimeMillis();
        if (now - sent < DateUtils.MINUTE_IN_MILLIS) {
            // DateUtils says "0 minutes ago" for anything inside the first minute.
            return "The last automatic backup was sent just now.";
        }
        return "The last automatic backup was sent "
                + DateUtils.getRelativeTimeSpanString(
                        sent, now, DateUtils.MINUTE_IN_MILLIS) + ".";
    }

    // endregion

    // region The three actions

    private static void test(pa.d screen) {
        Context context = contextOf(screen);
        if (context == null) {
            return;
        }
        working(context, "Testing the connection", () -> {
            S3Client client = S3Client.fromSettings();
            String folder = S3Settings.folder();
            boolean own = S3Settings.perAccount();
            String prefix = own ? folder + "/" + accountFolder() + "/" : folder + "/";
            int count = 0;
            for (String key : client.list(prefix)) {
                Held held = Held.read(key, folder);
                // Only what this reader could restore: where restoring is kept to an account's
                // own, another account's backups are not this reader's to count.
                if (held != null && (!own || held.account.equals(accountFolder()))) {
                    count++;
                }
            }
            String backups = count == 1 ? "1 backup" : count + " backups";
            return "Connected to " + S3Settings.bucket() + ". "
                    + (own ? "This account has " + backups
                            : backups + (count == 1 ? " is" : " are"))
                    + " in " + folder + ".";
        });
    }

    private static void backUpNow(pa.d screen) {
        Context context = contextOf(screen);
        if (context == null) {
            return;
        }
        working(context, "Backing up", () -> {
            send(AutoBackup.asText());
            return "Backup complete." + (S3Settings.passphrase().isEmpty()
                    ? "" : " It was encrypted before it was sent.");
        });
    }

    private static void chooseOne(pa.d screen) {
        Context context = contextOf(screen);
        if (context == null) {
            return;
        }
        AlertDialog waiting = waiting(context, "Looking for backups");
        Utils.runOnBackgroundThread(() -> {
            try {
                List<Held> found = restorable();
                Utils.runOnMainThread(() -> {
                    dismiss(waiting);
                    offer(screen, context, found);
                });
            } catch (Exception ex) {
                String why = reason(ex);
                Utils.runOnMainThread(() -> {
                    dismiss(waiting);
                    tell(context, "Restore from S3", why);
                });
            }
        });
    }

    private static void offer(pa.d screen, Context context, List<Held> found) {
        if (found.isEmpty()) {
            tell(context, "Restore from S3", S3Settings.perAccount()
                    ? "This account has no backups in " + S3Settings.bucket() + " yet."
                    : "There are no backups in " + S3Settings.bucket() + " yet.");
            return;
        }
        boolean showWhose = !S3Settings.perAccount();
        String[] named = new String[found.size()];
        for (int at = 0; at < found.size(); at++) {
            named[at] = describe(context, found.get(at), showWhose);
        }
        app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.show(new AlertDialog.Builder(context)
                .setTitle("Restore from S3")
                .setItems(named, (dialog, which) -> confirm(screen, context, found.get(which),
                        named[which]))
                .setNegativeButton("Cancel", null)
                );
    }

    private static String describe(Context context, Held held, boolean showWhose) {
        Date when = held.when();
        String date = when == null ? held.stamp : DateUtils.formatDateTime(context,
                when.getTime(), DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_YEAR
                        | DateUtils.FORMAT_SHOW_TIME | DateUtils.FORMAT_ABBREV_MONTH);
        StringBuilder out = new StringBuilder(date);
        if (showWhose) {
            out.append(" · ").append(SIGNED_OUT.equals(held.account)
                    ? "signed out" : "u/" + held.account);
        }
        if (held.sealed) {
            out.append(" · encrypted");
        }
        return out.toString();
    }

    private static void confirm(pa.d screen, Context context, Held held, String named) {
        app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.show(new AlertDialog.Builder(context)
                .setTitle("Restore this backup?")
                .setMessage(named + "\n\nIts settings are written over the ones in use now. "
                        + "Anything it does not mention is left as it is.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Restore", (dialog, which) -> {
                    AlertDialog waiting = waiting(context, "Restoring");
                    Utils.runOnBackgroundThread(() -> {
                        try {
                            restore(held);
                            Utils.runOnMainThread(() -> {
                                dismiss(waiting);
                                restored(screen, context);
                            });
                        } catch (Exception ex) {
                            String why = reason(ex);
                            Utils.runOnMainThread(() -> {
                                dismiss(waiting);
                                tell(context, "Restore from S3", why);
                            });
                        }
                    });
                })
                );
    }

    /** Ends where Sync's own restore ends: its sheet, offering to restart. */
    private static void restored(pa.d screen, Context context) {
        try {
            FragmentManager manager = MirrorAlerts.managerOf(screen);
            if (manager != null) {
                s9.g.f(t9.l.class, manager);
                return;
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "s3: could not show Sync's restored sheet: " + ex);
        }
        tell(context, "Settings restored", "Restart the app for every setting to take effect.");
    }

    // endregion

    // region Saying how it went

    private interface Work {
        String run() throws Exception;
    }

    /** Does something on a background thread, with a dialog up while it does. */
    private static void working(Context context, String title, Work work) {
        AlertDialog waiting = waiting(context, title);
        Utils.runOnBackgroundThread(() -> {
            String said;
            try {
                said = work.run();
            } catch (Exception ex) {
                said = reason(ex);
            }
            String saying = said;
            Utils.runOnMainThread(() -> {
                dismiss(waiting);
                tell(context, title, saying);
            });
        });
    }

    private static AlertDialog waiting(Context context, String title) {
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage("One moment…")
                .setCancelable(false)
                .create();
        dialog.show();
        app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.shown(dialog);
        return dialog;
    }

    private static void dismiss(AlertDialog dialog) {
        try {
            dialog.dismiss();
        } catch (Exception ignored) {
            // The screen went while this was working; there is nothing left to take down.
        }
    }

    private static void tell(Context context, String title, String message) {
        try {
            app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.show(new AlertDialog.Builder(context)
                    .setTitle(title)
                    .setMessage(message)
                    .setPositiveButton(android.R.string.ok, null)
                    );
        } catch (Exception ex) {
            Logger.printInfo(() -> "s3: could not say " + message + ": " + ex);
        }
    }

    @Nullable
    private static Context contextOf(pa.d screen) {
        Preference any = screen.y(NOW);
        if (any == null) {
            any = screen.y(S3Settings.ENDPOINT);
        }
        return any == null ? null : any.k();
    }

    // endregion

    // region The alert

    /** @return What is worth saying at the top of the settings: an automatic send that failed. */
    public static List<SettingsAlert> whatIsWrong() {
        List<SettingsAlert> saying = new ArrayList<>();
        if (!isPatchIncluded() || !SyncUpSettings.flag(AUTO, false)) {
            return saying;
        }
        SharedPreferences state = state();
        String failed = state == null ? null : state.getString(FAILED, null);
        if (failed == null) {
            return saying;
        }
        long at = state.getLong(FAILED_AT, 0);
        // Named for the moment it failed, so putting one away does not put the next one away.
        saying.add(new SettingsAlert("s3-backup-failed:" + at, SettingsAlert.Level.WARNING,
                "The automatic backup to S3 did not go", failed, null));
        return saying;
    }

    // endregion
}
