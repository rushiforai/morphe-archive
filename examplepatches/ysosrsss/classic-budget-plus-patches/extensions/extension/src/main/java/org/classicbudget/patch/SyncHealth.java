package org.classicbudget.patch;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteDatabaseLockedException;
import android.preference.PreferenceManager;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.json.JSONException;
import org.json.JSONObject;

/** Budget-scoped observations from the original diff exporter and sync result. */
public final class SyncHealth {
    static final String PREFS = "cb-sync-health";
    static final ExecutorService READER = Executors.newSingleThreadExecutor();
    static final long PENDING_GRACE = TimeUnit.MINUTES.toMillis(5);
    /** A change set left out again this long after the first time is not just late. */
    static final long INCOMING_GRACE = TimeUnit.MINUTES.toMillis(10);
    private static final int SKIPPED_KEPT = 300;
    /** What the running import left out, by the version each change set ends with ("B-123"). */
    private static final TreeSet<String> SKIPPED = new TreeSet<>();
    private static final String RESULT = "com.youneedabudget.ynab.intent.extra.BACKGROUND_OP_RESULT";
    private static final String EXCEPTION = "com.youneedabudget.ynab.intent.extra.EXCEPTION";
    private static final String DROPBOX_RECONNECT = "dropboxReconnect";

    private SyncHealth() { }

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static String selected(Context context) {
        String id = PreferenceManager.getDefaultSharedPreferences(context).getString("lastBudget", null);
        return database(context, id) != null ? id : null;
    }

    private static File database(Context context, String id) {
        if (id == null || !id.endsWith("#dropbox") || id.indexOf('/') >= 0 || id.indexOf('\\') >= 0) return null;
        File file = context.getDatabasePath(id);
        return file.isFile() ? file : null;
    }

    private static String key(String backend, String id, String field) {
        return backend + ":" + id + ":" + field;
    }

    public static void beforeExport(Context context, String id) {
        try {
            if (database(context, id) == null) return;
            PlusDiagnostics.record(context, PlusDiagnostics.Event.SYNC_EXPORT_STARTED);
            String backend = backend();
            Counts counts = counts(context, id);
            prefs(context).edit().putInt(key(backend, id, "before"), counts == null ? -1 : counts.total())
                .putLong(key(backend, id, "attempt"), System.currentTimeMillis()).apply();
        } catch (RuntimeException ignored) {
            // Diagnostics cannot interrupt the original exporter.
        }
    }

    public static void afterExport(Context context, String id, Throwable failure) {
        try {
            if (database(context, id) == null) return;
            PlusDiagnostics.record(context, failure == null ? PlusDiagnostics.Event.SYNC_EXPORT_OK
                : PlusDiagnostics.Event.SYNC_EXPORT_FAILED);
            String backend = backend();
            SharedPreferences state = prefs(context);
            SharedPreferences.Editor update = state.edit().putBoolean(key(backend, id, "sendFailed"), failure != null);
            int before = state.getInt(key(backend, id, "before"), -1);
            Counts remaining = failure != null || before == 0 ? null : counts(context, id);
            if (remaining != null && remaining.total() == 0 && before > 0)
                update.putLong(key(backend, id, "sendOk"), System.currentTimeMillis());
            // Nothing waits any more, so the next unsent entry starts its own five minutes.
            if (failure == null && (before == 0 || remaining != null && remaining.total() == 0))
                update.remove(key(backend, id, "pendingSince"));
            update.remove(key(backend, id, "before")).apply();
        } catch (RuntimeException ignored) {
            // Preserve the native outcome if local status storage fails.
        }
    }

    /** The original importer starts looking through the change sets of other devices. */
    public static void importStarted() {
        synchronized (SKIPPED) {
            SKIPPED.clear();
        }
    }

    /**
     * The importer leaves a change set out when it cannot read it or when an earlier one is missing. The original
     * writes that only to its log and tries again at every sync, and everything later from that device waits too.
     */
    public static void importSkipped(Object item) {
        try {
            String name = ((File) DeviceCatalog.field(item, "a")).getName();
            String change = name.substring(name.lastIndexOf('_') + 1).replaceFirst("\\.ydiff$", "");
            synchronized (SKIPPED) {
                if (change.matches("[A-Z]{1,3}-[0-9]+")) SKIPPED.add(change);
            }
        } catch (Exception | LinkageError ignored) {
            // Only a warning; the original import goes on.
        }
    }

    /** What this sync left out, with the first and the last time; a change set that was loaded or removed is forgotten. */
    private static String leftOut(String stored) throws JSONException {
        JSONObject before = object(stored), now = new JSONObject();
        long time = System.currentTimeMillis();
        synchronized (SKIPPED) {
            for (String change : SKIPPED) {
                if (now.length() == SKIPPED_KEPT) break;
                JSONObject entry = before.optJSONObject(change);
                if (entry == null || entry.optLong("since") > time) entry = new JSONObject().put("since", time);
                now.put(change, entry.put("last", time));
            }
        }
        return now.length() == 0 ? null : now.toString();
    }

    private static JSONObject object(String stored) {
        try {
            return stored == null ? new JSONObject() : new JSONObject(stored);
        } catch (JSONException damaged) {
            return new JSONObject();
        }
    }

    /** Devices whose changes this phone keeps leaving out, except those the user asked not to be told about. */
    private static List<Missing> missing(Context context, String id, String stored) {
        JSONObject all = object(stored);
        TreeMap<String, long[]> devices = new TreeMap<>();
        for (Iterator<String> keys = all.keys(); keys.hasNext();) {
            String change = keys.next();
            JSONObject entry = all.optJSONObject(change);
            if (entry == null || entry.optBoolean("hidden") || change.indexOf('-') < 1
                || entry.optLong("last") - entry.optLong("since") < INCOMING_GRACE) continue;
            String letter = change.substring(0, change.indexOf('-'));
            long[] seen = devices.get(letter);
            if (seen == null) devices.put(letter, seen = new long[]{0, Long.MAX_VALUE});
            seen[0]++;
            seen[1] = Math.min(seen[1], entry.optLong("since"));
        }
        List<Missing> result = new ArrayList<>();
        if (devices.isEmpty()) return result;
        String folder = folder(context, id);
        java.util.Map<String, String> names = DeviceNames.all(context);
        for (java.util.Map.Entry<String, long[]> device : devices.entrySet()) {
            String letter = device.getKey(), name = names.get(letter);
            if (name == null || name.isEmpty()) name = folder == null ? "" : DeviceCatalog.get(context, folder, letter).optString("friendlyName");
            result.add(new Missing(letter, name, (int) device.getValue()[0], device.getValue()[1]));
        }
        return result;
    }

    private static String folder(Context context, String id) {
        try {
            return BudgetFile.read(context.getDatabasePath(id), BudgetFile.PATIENCE, db -> {
                try (Cursor row = db.rawQuery("SELECT value FROM keyValue WHERE name='budgetFolder'", null)) {
                    return row.moveToFirst() ? row.getString(0) : null;
                }
            });
        } catch (Exception unavailable) {
            return null;
        }
    }

    /** "Hide this warning": quiet about these change sets; a later one from the same device warns again. */
    static void hideMissing(Context context, Snapshot status) {
        String field = key(status.backend, status.id, "skipped");
        JSONObject all = object(prefs(context).getString(field, null));
        for (Iterator<String> keys = all.keys(); keys.hasNext();) {
            JSONObject entry = all.optJSONObject(keys.next());
            try {
                if (entry != null) entry.put("hidden", true);
            } catch (JSONException impossible) {
                return;
            }
        }
        prefs(context).edit().putString(field, all.toString()).apply();
    }

    public static void finished(Context context, String id, Intent result) {
        try {
            if (database(context, id) == null || result == null) return;
            String backend = backend();
            SharedPreferences state = prefs(context);
            SharedPreferences.Editor update = state.edit();
            if (result.getBooleanExtra(RESULT, false)) {
                PlusDiagnostics.record(context, PlusDiagnostics.Event.SYNC_OK);
                update.putLong(key(backend, id, "syncOk"), System.currentTimeMillis()).remove(key(backend, id, "problem"));
                if ("dropbox".equals(backend)) update.remove(DROPBOX_RECONNECT);
                try {
                    String skipped = key(backend, id, "skipped");
                    update.putString(skipped, leftOut(state.getString(skipped, null)));
                } catch (JSONException impossible) {
                    // The result of the sync matters more.
                }
            } else {
                Object value = result.getSerializableExtra(EXCEPTION);
                String kind = problem(value instanceof Throwable ? (Throwable) value : null);
                // Reading says it in words for the setup screen, so the kind comes from the stop itself.
                if (kind == null && "webdav".equals(backend) && DavProvider.authenticationBlocked())
                    kind = DavProvider.authenticationStatus() == 429 ? "limit" : "auth";
                if (kind == null) kind = state.getBoolean(key(backend, id, "sendFailed"), false) ? "send" : "receive";
                update.putString(key(backend, id, "problem"), kind);
                switch (kind) {
                    case "auth": PlusDiagnostics.record(context, PlusDiagnostics.Event.SYNC_AUTH); break;
                    case "limit": PlusDiagnostics.record(context, PlusDiagnostics.Event.SYNC_LIMIT); break;
                    case "files": PlusDiagnostics.record(context, PlusDiagnostics.Event.SYNC_FILE_CONFLICT); break;
                    case "send": PlusDiagnostics.record(context, PlusDiagnostics.Event.SYNC_SEND_FAILED); break;
                    default: PlusDiagnostics.record(context, PlusDiagnostics.Event.SYNC_RECEIVE_FAILED); break;
                }
            }
            update.apply();
        } catch (RuntimeException ignored) {
            // The result still goes to the original app.
        }
    }

    /** Called immediately before the native service unlinks a rejected Dropbox token. */
    public static void dropboxRejected(Context context) {
        try {
            if ("dropbox".equals(backend())) {
                PlusDiagnostics.record(context, PlusDiagnostics.Event.SYNC_AUTH);
                prefs(context).edit().putBoolean(DROPBOX_RECONNECT, true).apply();
            }
        } catch (RuntimeException unavailable) {
            // Leave the original unlink and recovery flow intact.
        }
    }

    static boolean needsDropboxReconnect(Context context) {
        return "dropbox".equals(backend()) && prefs(context).getBoolean(DROPBOX_RECONNECT, false);
    }

    static String problem(Throwable error) {
        for (int depth = 0; error != null && depth < 8; depth++, error = error.getCause()) {
            if (error.getClass().getName().equals("com.dropbox.core.r")) return "auth";
            // The original has just made the budget read only: its copy is behind this phone's own registration
            // (e.g. data restored from an older Android backup). Another sync cannot help, only a new import.
            if (error.getClass().getName().equals("com.youneedabudget.ynab.core.cloud.d")) return "reload";
            String message = error.getMessage();
            if (message == null) continue;
            if (message.contains("LOCAL_SYNC_CONFLICT_REQUIRES_REVIEW") || message.contains("SAF_SYNC_CONFLICT")) return "files";
            if (message.contains("AUTHENTICATION_STOPPED_HTTP_401")) return "auth";
            if (message.contains("AUTHENTICATION_STOPPED_HTTP_429")) return "limit";
            if ("AUTHENTICATION_STOPPED".equals(message)) {
                return DavProvider.authenticationStatus() == 429 ? "limit" : "auth";
            }
        }
        return null;
    }

    static Snapshot snapshot(Context context) {
        String id = selected(context);
        if (id == null) return null;
        String backend = backend();
        SharedPreferences state = prefs(context);
        Counts counts = counts(context, id, BudgetFile.PATIENCE);
        long now = System.currentTimeMillis();
        long since = state.getLong(key(backend, id, "pendingSince"), 0);
        if (counts != null) {
            if (counts.total() == 0 && since != 0) {
                state.edit().remove(key(backend, id, "pendingSince")).apply();
                since = 0;
            } else if (counts.total() > 0 && (since == 0 || since > now)) {
                since = now;
                state.edit().putLong(key(backend, id, "pendingSince"), since).apply();
            }
        }
        String problem = state.getString(key(backend, id, "problem"), null);
        List<Missing> missing = missing(context, id, state.getString(key(backend, id, "skipped"), null));
        // The original importer leaves out a change set the server refused and calls the sync successful.
        if (problem == null && "webdav".equals(backend) && DavProvider.authenticationBlocked())
            problem = DavProvider.authenticationStatus() == 429 ? "limit" : "auth";
        if (problem == null && !missing.isEmpty()) problem = "incoming";
        try {
            if (problem == null && ConflictResolution.unresolved(context, id, ConflictStore.active(context, id), BudgetFile.PATIENCE) > 0)
                problem = "conflict";
            if (problem == null && state.getBoolean(id + ConflictStore.DAMAGED, false)) problem = "conflictStore";
        } catch (SQLiteDatabaseLockedException syncing) {
            // Says nothing about the saved conflicts; the next look will tell.
        } catch (Exception unreadable) {
            if (problem == null) problem = "conflictStore";
        }
        if (problem == null && counts != null && counts.total() > 0 && now - since >= PENDING_GRACE)
            problem = "waiting";
        return new Snapshot(id, backend, counts, problem, state.getLong(key(backend, id, "syncOk"), 0),
            state.getLong(key(backend, id, "sendOk"), 0), state.getLong(key(backend, id, "attempt"), 0), missing);
    }

    private static String backend() {
        String backend = BackendSelector.chosen();
        if (BackendSelector.FOLDER.equals(backend)) return "folder";
        if (BackendSelector.WEBDAV.equals(backend)) return "webdav";
        return "dropbox";
    }

    static String backendName(String backend) {
        if ("folder".equals(backend)) return PlusLang.tr("Folder (Syncthing)", "Folder (Syncthing)");
        if ("webdav".equals(backend)) return "Koofr / WebDAV";
        return "Dropbox";
    }

    static String message(Snapshot status) {
        if (status == null || status.issue == null) return "";
        switch (status.issue) {
            case "files": return PlusLang.tr("Conflicting files in the sync folder. Review copies.",
                "Konflikt plików w folderze synchronizacji. Sprawdź kopie.");
            case "incoming": return PlusLang.tr("Some changes from another device could not be loaded.",
                "Nie udało się wczytać części zmian z innego urządzenia.");
            case "conflict": return PlusLang.tr("Different versions of a transaction. Review the conflict.",
                "Różne wersje transakcji. Sprawdź konflikt.");
            case "conflictStore": return PlusLang.tr("Saved conflict information needs review.",
                "Zapisane informacje o konfliktach wymagają sprawdzenia.");
            case "reload": return PlusLang.tr("The budget on this phone must be loaded again.",
                "Budżet na tym telefonie wymaga ponownego wczytania.");
            case "auth": return PlusLang.tr("The sync service needs a new sign-in.", "Usługa synchronizacji wymaga ponownego logowania.");
            case "limit": return PlusLang.tr("Too many requests for the server. Sync will start again by itself after a pause.",
                "Za dużo żądań dla serwera. Synchronizacja ruszy sama po przerwie.");
            case "send": return PlusLang.tr("Changes could not be sent. Check synchronization.", "Nie udało się wysłać zmian. Sprawdź synchronizację.");
            case "receive": return PlusLang.tr("Could not check for incoming changes.", "Nie udało się sprawdzić zmian z innych urządzeń.");
            default: return PlusLang.tr("Local changes still wait to sync.", "Zmiany na telefonie nadal czekają na synchronizację.");
        }
    }

    private static Counts counts(Context context, String id) {
        return counts(context, id, BudgetFile.AT_ONCE);
    }

    private static Counts counts(Context context, String id, long patience) {
        File file = database(context, id);
        if (file == null) return null;
        try {
            return BudgetFile.read(file, patience, db -> new Counts(count(db, "txnTable"), count(db, "scheduledTxnTable"),
                // Budgeted amounts and changed categories (CategoryStore) wait in their own queues.
                count(db, "cbBudgetOutbox") + count(db, "cbCategoryOutbox"),
                count(db, "payeeTable") + count(db, "payeeLocationsTable")));
        } catch (Exception unavailable) {
            return null;
        }
    }

    private static int count(SQLiteDatabase db, String table) {
        try (Cursor schema = db.rawQuery("SELECT 1 FROM sqlite_master WHERE type='table' AND name=?",
            new String[]{table})) {
            if (!schema.moveToFirst()) return 0;
        }
        try (Cursor rows = db.rawQuery("SELECT COUNT(*) FROM " + table + " WHERE synced=0", null)) {
            rows.moveToFirst();
            return rows.getInt(0);
        }
    }

    /** Reuses the same native operation as pulling down on the overview. */
    static boolean retry(Context context, String id) {
        if (id == null || !id.equals(selected(context))) return false;
        try {
            Class<?> budgetType = Class.forName("com.youneedabudget.ynab.core.cloud.g");
            Object budget = budgetType.getMethod("d", String.class).invoke(null, id);
            Class<?> operation = Class.forName("com.youneedabudget.ynab.core.cloud.o$a");
            java.lang.reflect.Method sync = Class.forName("com.youneedabudget.ynab.core.cloud.o")
                .getDeclaredMethod("a", Context.class, budgetType, operation);
            sync.setAccessible(true);
            sync.invoke(null, context.getApplicationContext(), budget, operation.getField("a").get(null));
            return true;
        } catch (Exception unavailable) {
            return false;
        }
    }

    /** The original "Re-import now" of a read-only budget: a fresh local copy under the same device letter. */
    static Intent reload(String id) throws Exception {
        Class<?> budgetType = Class.forName("com.youneedabudget.ynab.core.cloud.g");
        Object budget = budgetType.getMethod("d", String.class).invoke(null, id);
        return (Intent) Class.forName("com.youneedabudget.ynab.core.cloud.l").getMethod("a", budgetType).invoke(null, budget);
    }

    static final class Counts {
        final int transactions, schedules, budgeting, other;

        Counts(int transactions, int schedules, int budgeting, int other) {
            this.transactions = transactions;
            this.schedules = schedules;
            this.budgeting = budgeting;
            this.other = other;
        }

        int total() { return transactions + schedules + budgeting + other; }
    }

    static final class Snapshot {
        final String id, backend, issue;
        final Counts counts;
        final long synced, sent, attempted;
        final List<Missing> missing;

        Snapshot(String id, String backend, Counts counts, String issue, long synced, long sent, long attempted, List<Missing> missing) {
            this.id = id;
            this.backend = backend;
            this.counts = counts;
            this.issue = issue;
            this.synced = synced;
            this.sent = sent;
            this.attempted = attempted;
            this.missing = missing;
        }
    }

    /** Change sets of one device that this phone keeps leaving out. */
    static final class Missing {
        final String letter, name;
        final int files;
        final long since;

        Missing(String letter, String name, int files, long since) {
            this.letter = letter;
            this.name = name;
            this.files = files;
            this.since = since;
        }
    }
}
