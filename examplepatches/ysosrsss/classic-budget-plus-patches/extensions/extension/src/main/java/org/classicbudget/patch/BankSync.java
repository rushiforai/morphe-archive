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
    /** Background choices in minutes; 0 = off. Default: on every start, at most every 15 minutes. */
    static final int[] INTERVALS = {15, 360, 720, 1440, 0};
    static String[] intervalLabels() { return new String[] {tr("On every open (at most every 15 min)", "Przy każdym otwarciu (najwyżej co 15 min)"), tr("Every 6 hours", "Co 6 godzin"), tr("Every 12 hours", "Co 12 godzin"),
        tr("Once a day", "Raz na dobę"), tr("Off", "Wyłączone")}; }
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
        return prefs(context).getInt("sync_interval", INTERVALS[0]);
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
                running = start(app, wide);
            }
        }
        Snapshot result = await(running);
        // The joined download was for another budget or did not read the whole window: ask once more.
        if (joined && (!key.equals(result.budgetKey) || (wide && !result.wide))) {
            synchronized (BankSync.class) {
                running = start(app, wide);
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
                final FutureTask<Snapshot> running = start(app, false);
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

    private static FutureTask<Snapshot> start(final Context app, final boolean wide) {
        FutureTask<Snapshot> created = new FutureTask<>(() -> fetch(app, wide));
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

    private static Snapshot fetch(Context context, boolean wide) throws Exception {
        BankImportStore store = BankImportStore.open(context);
        EnableBankingClient client = EnableBankingStore.client(context);
        SharedPreferences prefs = prefs(context);
        Snapshot snapshot = new Snapshot();
        snapshot.budgetKey = store.key;
        snapshot.wide = wide;
        String to = BankImportStore.today(0);
        for (Map.Entry<String, Object> connection : EnableBankingStore.connections(context).entrySet()) {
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
                try {
                    raw.transactions = client.transactions(raw.uid, raw.from, to);
                } catch (EnableBankingCore.BankException refused) {
                    if (String.valueOf(refused.getMessage()).contains("HTTP 429")) {
                        prefs.edit().putBoolean(limitedKey(raw.bank), true).apply();
                    }
                    throw refused;
                }
                try {
                    raw.balances = client.balances(raw.uid);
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
        return snapshot;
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
