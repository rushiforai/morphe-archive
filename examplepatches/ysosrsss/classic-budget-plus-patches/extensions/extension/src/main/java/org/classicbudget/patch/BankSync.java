package org.classicbudget.patch;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;

/**
 * One download from the bank for the open budget, shared by the drawer (background, on app start) and the bank
 * screen: a screen opened during a download waits for it instead of asking the bank again, and a download younger
 * than FRESH_MS is reused. Only bank data is fetched here; planning against the register stays with the caller.
 */
final class BankSync {
    private static String tr(String en, String pl) { return PlusLang.tr(en, pl); }
    private BankSync() { }

    /** A download this young is shown as it is (Actual's shortest automatic interval). */
    static final long FRESH_MS = 15L * 60 * 1000;
    /** Actual Budget's window (getAccountSyncStartDate): 89 days ago until today inclusive. */
    static final int SYNC_DAYS_BACK = 89;
    /** After a clean check, the next download starts this many days before it: late bookings still arrive. */
    static final int CHECKPOINT_OVERLAP = 7;
    /** Background choices in minutes; 0 = off. */
    static final int[] INTERVALS = {15, 360, 720, 1440, 0};
    /**
     * Default: once a day. A background download has no PSU headers, and many banks allow about four of those a day
     * (two accounts = two downloads each); the person's own downloads carry them and are not limited that way.
     */
    static final int DEFAULT_INTERVAL = 1440;
    static String[] intervalLabels() { return new String[] {tr("On every open (at most every 15 min)", "Przy każdym otwarciu (najwyżej co 15 min)"), tr("Every 6 hours", "Co 6 godzin"), tr("Every 12 hours", "Co 12 godzin"),
        tr("Once a day", "Raz na dobę"),
        // Nothing in the background; "From bank" in the menu or "Download" on the bank screen still downloads.
        tr("Only on demand (tap “From bank”)", "Tylko na żądanie (stuknij „Z banku”)")}; }
    /** A bank that refused with HTTP 429 is asked at most this often in the background (PSD2: often 4 times a day). */
    static final int LIMITED_MINUTES = 360;

    static final class Raw {
        String bank, uid, hash, guid, from, to;
        Map<String, Object> account;
        /** The window starts at a clean checkpoint instead of 90 days back. */
        boolean checkpoint;
        List<Map<String, Object>> transactions = new ArrayList<>();
        List<Map<String, Object>> balances = new ArrayList<>();
        String balanceError = "";
    }

    static final class Snapshot {
        String budgetKey;
        long time;
        boolean wide;
        List<Raw> raws = new ArrayList<>();
    }

    private static Snapshot last;
    private static FutureTask<Snapshot> task;

    static SharedPreferences prefs(Context context) {
        return EnableBankingStore.prefs(context);
    }

    static int interval(Context context) {
        return prefs(context).getInt("sync_interval", DEFAULT_INTERVAL);
    }

    static String intervalLabel(Context context) {
        int minutes = interval(context);
        for (int i = 0; i < INTERVALS.length; i++) if (INTERVALS[i] == minutes) return intervalLabels()[i];
        return minutes + " min";
    }

    private static String limitedKey(String bank) {
        return "sync_limited|" + bank;
    }

    /** Banks that refused with HTTP 429; the background asks them at most every LIMITED_MINUTES. */
    static List<String> limitedBanks(Context context) {
        List<String> out = new ArrayList<>();
        for (String bank : EnableBankingStore.connections(context).keySet()) {
            if (prefs(context).getBoolean(limitedKey(bank), false)) out.add(bank);
        }
        return out;
    }

    /**
     * Bank data for the open budget. Joins a running download; reuses one younger than FRESH_MS unless {@code force};
     * {@code wide} ignores the checkpoint and reads the whole 90 days.
     */
    static Snapshot obtain(Context context, boolean force, boolean wide) throws Exception {
        final Context app = context.getApplicationContext();
        String key = BankImportStore.open(app).key;
        FutureTask<Snapshot> running;
        boolean joined = false;
        synchronized (BankSync.class) {
            if (task != null && !task.isDone()) {
                running = task;
                joined = true;
            } else if (!force && !wide && last != null && key.equals(last.budgetKey)
                && System.currentTimeMillis() - last.time < FRESH_MS) {
                return last;
            } else {
                running = start(app, wide, true);
            }
        }
        Snapshot result = await(running);
        // The joined download was for another budget or did not read the whole window: ask once more.
        if (joined && (!key.equals(result.budgetKey) || (wide && !result.wide))) {
            synchronized (BankSync.class) {
                running = start(app, wide, true);
            }
            result = await(running);
        }
        return result;
    }

    /** Started from the drawer: downloads in the background when the chosen interval has passed. */
    static void maybeInBackground(Context context) {
        final Context app = context.getApplicationContext();
        try {
            if (EnableBankingStore.connections(app).isEmpty()) return;
            int minutes = interval(app);
            if (minutes <= 0) return;
            if (!limitedBanks(app).isEmpty()) minutes = Math.max(minutes, LIMITED_MINUTES);
            long since = System.currentTimeMillis() - prefs(app).getLong("sync_time", 0);
            if (since >= 0 && since < minutes * 60_000L) return;
            synchronized (BankSync.class) {
                if (task != null && !task.isDone()) return;
                final FutureTask<Snapshot> running = start(app, false, false);
                new Thread(() -> {
                    try {
                        Snapshot snapshot = running.get();
                        EnableBankingActivity.summarizeSnapshot(app, snapshot);
                    } catch (Exception failed) {
                        // A background download never interrupts the user; the bank screen shows the reason.
                        prefs(app).edit().putString("drawer_summary", tr("From bank · download failed", "Z banku · nie udało się pobrać")).apply();
                    }
                }).start();
            }
        } catch (Exception unavailable) {
            // No open budget yet or no connection: nothing to do in the background.
        }
    }

    /** {@code present}: the person asked for this download now (PSU headers); false in the background. */
    private static FutureTask<Snapshot> start(final Context app, final boolean wide, final boolean present) {
        FutureTask<Snapshot> created = new FutureTask<>(() -> fetch(app, wide, present));
        task = created;
        new Thread(created).start();
        return created;
    }

    private static Snapshot await(FutureTask<Snapshot> running) throws Exception {
        try {
            return running.get();
        } catch (ExecutionException failed) {
            Throwable cause = failed.getCause();
            if (cause instanceof Exception) throw (Exception) cause;
            throw failed;
        }
    }

    private static Snapshot fetch(Context context, boolean wide, boolean present) throws Exception {
        BankImportStore store = BankImportStore.open(context);
        EnableBankingClient client = EnableBankingStore.client(context);
        SharedPreferences prefs = prefs(context);
        Snapshot snapshot = new Snapshot();
        snapshot.budgetKey = store.key;
        snapshot.wide = wide;
        String to = BankImportStore.today(0);
        for (Map.Entry<String, Object> connection : EnableBankingStore.connections(context).entrySet()) {
            Map<String, String> psu = null;
            boolean psuAsked = false;
            for (Map<String, Object> account : EnableBankingStore.accounts(connection.getValue())) {
                String guid = prefs.getString(EnableBankingActivity.mapKey(store.key, account), "");
                BankImportStore.Account target = guid.isEmpty() ? null : store.account(guid);
                if (target == null) continue;
                Object uid = account.get("uid");
                Object hash = account.get("identification_hash");
                if (!(uid instanceof String) || !(hash instanceof String)) {
                    throw new EnableBankingCore.BankException(tr("No stable account identification: ", "Brak stabilnej identyfikacji rachunku: ") + connection.getKey());
                }
                Raw raw = new Raw();
                raw.bank = connection.getKey();
                raw.account = account;
                raw.uid = (String) uid;
                raw.hash = (String) hash;
                raw.guid = guid;
                raw.to = to;
                raw.from = window(store, prefs, target.id, raw, wide);
                if (present && !psuAsked) {
                    psuAsked = true;
                    psu = PsuHeaders.forBank(context, client, raw.bank, connection.getValue());
                }
                try {
                    try {
                        raw.transactions = client.transactions(raw.uid, raw.from, to, psu);
                    } catch (EnableBankingCore.BankException rejected) {
                        // The bank or Enable Banking did not accept our PSU headers (HTTP 400/422): remember it for
                        // this bank and ask once more as before, without them. Never after 429 or 401.
                        String text = String.valueOf(rejected.getMessage());
                        if (psu == null || !(text.contains("HTTP 422") || text.contains("HTTP 400"))) throw rejected;
                        prefs.edit().putBoolean(PsuHeaders.offKey(raw.bank), true).apply();
                        psu = null;
                        raw.transactions = client.transactions(raw.uid, raw.from, to, null);
                    }
                } catch (EnableBankingCore.BankException refused) {
                    if (String.valueOf(refused.getMessage()).contains("HTTP 429")) {
                        prefs.edit().putBoolean(limitedKey(raw.bank), true).apply();
                    }
                    throw refused;
                }
                try {
                    raw.balances = client.balances(raw.uid, psu);
                } catch (Exception unavailable) {
                    // The balance is a check only: the transactions are still reviewed without it.
                    raw.balanceError = unavailable.getMessage() == null ? unavailable.getClass().getSimpleName() : unavailable.getMessage();
                }
                snapshot.raws.add(raw);
            }
        }
        snapshot.time = System.currentTimeMillis();
        prefs.edit().putLong("sync_time", snapshot.time).apply();
        synchronized (BankSync.class) {
            last = snapshot;
        }
        save(context, snapshot);
        return snapshot;
    }

    // ---------------------------------------------------------------- the last download on the phone

    /**
     * The last download survives Android closing Plus: "From bank" shows it at once and the person refreshes on
     * demand. App-private storage that Android backup leaves out (no-backup folder), like the budget it belongs to.
     */
    private static java.io.File file(Context context) {
        return new java.io.File(context.getApplicationContext().getNoBackupFilesDir(), "cb-bank-last.json");
    }

    private static void save(Context context, Snapshot snapshot) {
        try {
            Map<String, Object> out = new java.util.LinkedHashMap<>();
            out.put("budget", snapshot.budgetKey);
            out.put("time", snapshot.time);
            out.put("wide", snapshot.wide);
            List<Object> raws = new ArrayList<>();
            for (Raw r : snapshot.raws) {
                Map<String, Object> m = new java.util.LinkedHashMap<>();
                m.put("bank", r.bank); m.put("uid", r.uid); m.put("hash", r.hash); m.put("guid", r.guid);
                m.put("from", r.from); m.put("to", r.to); m.put("checkpoint", r.checkpoint);
                m.put("account", r.account); m.put("transactions", r.transactions); m.put("balances", r.balances);
                m.put("balanceError", r.balanceError);
                raws.add(m);
            }
            out.put("raws", raws);
            java.io.File target = file(context), temp = new java.io.File(target.getPath() + ".tmp");
            try (java.io.FileOutputStream stream = new java.io.FileOutputStream(temp)) {
                stream.write(EnableBankingCore.Json.write(out).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            }
            if (!temp.renameTo(target)) temp.delete();
        } catch (Exception ignored) {
            // Without the file the next "From bank" simply downloads again.
        }
    }

    @SuppressWarnings("unchecked")
    private static Snapshot load(Context context) {
        java.io.File f = file(context);
        if (!f.isFile()) return null;
        try {
            byte[] bytes = new byte[(int) f.length()];
            try (java.io.FileInputStream in = new java.io.FileInputStream(f)) {
                int read = 0;
                while (read < bytes.length) { int n = in.read(bytes, read, bytes.length - read); if (n < 0) break; read += n; }
            }
            Map<String, Object> in = (Map<String, Object>) EnableBankingCore.Json.parse(new String(bytes, java.nio.charset.StandardCharsets.UTF_8));
            Snapshot s = new Snapshot();
            s.budgetKey = (String) in.get("budget");
            s.time = ((Number) in.get("time")).longValue();
            s.wide = Boolean.TRUE.equals(in.get("wide"));
            for (Object o : (List<Object>) in.get("raws")) {
                Map<String, Object> m = (Map<String, Object>) o;
                Raw r = new Raw();
                r.bank = (String) m.get("bank"); r.uid = (String) m.get("uid"); r.hash = (String) m.get("hash");
                r.guid = (String) m.get("guid"); r.from = (String) m.get("from"); r.to = (String) m.get("to");
                r.checkpoint = Boolean.TRUE.equals(m.get("checkpoint"));
                r.account = (Map<String, Object>) m.get("account");
                for (Object t : (List<Object>) m.get("transactions")) r.transactions.add((Map<String, Object>) t);
                for (Object b : (List<Object>) m.get("balances")) r.balances.add((Map<String, Object>) b);
                Object error = m.get("balanceError");
                r.balanceError = error == null ? "" : (String) error;
                s.raws.add(r);
            }
            return s;
        } catch (Exception broken) {
            f.delete();
            return null;
        }
    }

    /** Whether a last download may exist for showing at once (cheap: memory or the file). */
    static boolean hasSaved(Context context) {
        synchronized (BankSync.class) {
            if (last != null) return true;
        }
        return file(context).isFile();
    }

    /** The last download for the open budget, whatever its age; null when there is none. */
    static Snapshot saved(Context context) throws Exception {
        String key = BankImportStore.open(context.getApplicationContext()).key;
        synchronized (BankSync.class) {
            if (last != null && key.equals(last.budgetKey)) return last;
        }
        Snapshot loaded = load(context);
        if (loaded == null || !key.equals(loaded.budgetKey)) return null;
        synchronized (BankSync.class) {
            if (last == null || last.time < loaded.time) last = loaded;
            return last;
        }
    }

    /** When the newest download finished (background included). */
    static long lastTime(Context context) {
        return prefs(context).getLong("sync_time", 0);
    }

    /** Disconnecting a bank or removing the key: the saved list goes too. */
    static void forget(Context context) {
        synchronized (BankSync.class) {
            last = null;
        }
        file(context).delete();
    }

    /**
     * "Compare from": the person's chosen first day for one YNAB account (guid), "" = the whole 90 days. Bank lines
     * and unconfirmed YNAB entries before it are left out, so an account kept by hand until now starts clean.
     */
    static String startKey(String budgetKey, String guid) {
        return "start|" + budgetKey + "|" + guid;
    }

    static String start(Context context, String budgetKey, String guid) {
        return prefs(context).getString(startKey(budgetKey, guid), "");
    }

    static void setStart(Context context, String budgetKey, String guid, String date) {
        SharedPreferences.Editor edit = prefs(context).edit();
        if (date == null || date.isEmpty()) edit.remove(startKey(budgetKey, guid));
        else edit.putString(startKey(budgetKey, guid), date);
        // A new start makes the old checkpoint meaningless: read the (shorter) window again.
        edit.putBoolean(mismatchKey(budgetKey, guid), true).commit();
    }

    static String cleanKey(String budgetKey, String hash) {
        return "clean|" + budgetKey + "|" + hash;
    }

    static String mismatchKey(String budgetKey, String guid) {
        return "mismatch|" + budgetKey + "|" + guid;
    }

    /**
     * As Actual: 90 days, never before the account's oldest entry. After a clean check (balance equal, nothing to do,
     * nothing unconfirmed) the window starts CHECKPOINT_OVERLAP days before it, but reaches back to any entry the bank
     * has not confirmed yet; a balance difference or {@code wide} reads the whole 90 days again.
     */
    private static String window(BankImportStore store, SharedPreferences prefs, long accountId, Raw raw, boolean wide) {
        String from = BankImportStore.today(SYNC_DAYS_BACK);
        String oldest = store.oldestEntry(accountId);
        if (oldest != null && oldest.compareTo(from) > 0) from = oldest;
        // "Compare from" chosen by the person: also "Download the last 90 days" (wide) does not reach before it.
        String chosen = prefs.getString(startKey(store.key, raw.guid), "");
        if (chosen.compareTo(from) > 0) from = chosen;
        String clean = prefs.getString(cleanKey(store.key, raw.hash), "");
        boolean mismatch = prefs.getBoolean(mismatchKey(store.key, raw.guid), false);
        if (wide || mismatch || clean.isEmpty()) return from;
        String start = EnableBankingActivity.shift(clean, -CHECKPOINT_OVERLAP);
        if (start.compareTo(from) <= 0) return from;
        String open = store.earliestUnconfirmed(accountId, from);
        if (open != null && open.compareTo(start) < 0) start = open;
        raw.checkpoint = true;
        return start;
    }
}
