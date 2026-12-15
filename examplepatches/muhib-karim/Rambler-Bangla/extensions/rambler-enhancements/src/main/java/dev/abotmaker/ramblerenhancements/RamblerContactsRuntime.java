package dev.abotmaker.ramblerenhancements;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Handler;
import android.os.Looper;
import android.provider.ContactsContract;
import android.util.Log;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Seeds the phone's contact names into Rambler's {@code MUSE_STATS} biasing list.
 * Hooked from {@code AgenticDictationExtension.<init>} so it coexists cleanly alongside GboardWu.
 */
public final class RamblerContactsRuntime {
    private static volatile Handler cachedContactsMainHandler;
    private static final String TAG = "RamblerContacts";
    static final int MAX_NAME_LENGTH = RamblerMuseStatsBridge.MAX_WORD_LENGTH;
    /** Cap at 100 names so contact biasing does not drown out regular dictated vocabulary. */
    static final int MAX_NAMES = 100;
    static final int MAX_CONTACTS_SCAN = 2000;
    static final int READY_ATTEMPTS = 5;
    static final long READY_INTERVAL_MS = 300L;
    private static final long MAX_BACKOFF_MS = 3000L;
    private static final int MANUAL_SYNC_ATTEMPTS = 3;
    private static final long MANUAL_SYNC_INTERVAL_MS = 250L;

    private static final AtomicBoolean RUNNING = new AtomicBoolean();
    private static final Object SEEDED_MEMORY_LOCK = new Object();
    private static long seededResetEpoch = 0L;

    public enum SyncStatus { ADDED, UP_TO_DATE, NO_PERMISSION, STORE_NOT_READY, BUSY, ERROR }

    public static final class SyncResult {
        private final SyncStatus status;
        private final int addedCount;

        public SyncResult(SyncStatus status, int addedCount) {
            this.status = status;
            this.addedCount = addedCount;
        }

        public SyncStatus getStatus() { return status; }
        public int getAddedCount() { return addedCount; }
    }

    public interface SyncCallback {
        void onComplete(SyncResult result);
    }

    private RamblerContactsRuntime() {}

    public static void onRamblerStart(Context context) {
        if (context == null) return;
        RamblerFlagRuntime.seedAndRefreshIfNeeded(context);
        if (!RamblerDynamicConfig.FEATURE_CONTACT_NAMES
                || !RamblerTextPipeline.isUserUnlockedSafely(context)
                || !RUNNING.compareAndSet(false, true)) {
            return;
        }
        launchSyncWorker(context, "rambler-enhancements-contacts",
                READY_ATTEMPTS, READY_INTERVAL_MS, null, "Adding contact names to Rambler failed");
    }

    public static void syncNowAsync(Context context, SyncCallback callback) {
        if (context == null) {
            dispatchCallback(callback, new SyncResult(SyncStatus.ERROR, 0));
            return;
        }
        if (!hasContactsPermission(context)) {
            dispatchCallback(callback, new SyncResult(SyncStatus.NO_PERMISSION, 0));
            return;
        }
        if (!RUNNING.compareAndSet(false, true)) {
            dispatchCallback(callback, new SyncResult(SyncStatus.BUSY, 0));
            return;
        }
        launchSyncWorker(context, "rambler-enhancements-contacts-sync",
                MANUAL_SYNC_ATTEMPTS, MANUAL_SYNC_INTERVAL_MS, callback, "Manual contact sync failed");
    }

    private static void launchSyncWorker(
            Context context, String threadName, int attempts, long intervalMs,
            SyncCallback callback, String failMsg) {
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        Thread worker = new Thread(() -> {
            SyncResult result;
            try {
                result = seed(app, attempts, intervalMs);
            } catch (Throwable error) {
                Log.w(TAG, failMsg, error);
                result = new SyncResult(SyncStatus.ERROR, 0);
            } finally {
                RUNNING.set(false);
            }
            dispatchCallback(callback, result);
        }, threadName);
        worker.setDaemon(true);
        try {
            worker.start();
        } catch (Throwable startError) {
            RUNNING.set(false);
            Log.w(TAG, "Starting contact sync thread failed", startError);
            dispatchCallback(callback, new SyncResult(SyncStatus.ERROR, 0));
        }
    }

    private static void dispatchCallback(SyncCallback callback, SyncResult result) {
        if (callback == null) return;
        Looper mainLooper = null;
        try { mainLooper = Looper.getMainLooper(); } catch (Throwable ignored) {}
        if (mainLooper == null) {
            callback.onComplete(result);
            return;
        }
        Handler h = cachedContactsMainHandler;
        if (h == null || h.getLooper() != mainLooper) {
            h = new Handler(mainLooper);
            cachedContactsMainHandler = h;
        }
        h.post(() -> {
            try { callback.onComplete(result); }
            catch (Throwable err) { Log.w(TAG, "Contact sync callback failed", err); }
        });
    }

    public static boolean hasContactsPermission(Context context) {
        if (context == null) return false;
        try {
            return context.checkSelfPermission(Manifest.permission.READ_CONTACTS)
                    == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable error) {
            return false;
        }
    }

    public static int readSeededCount(Context context) {
        synchronized (SEEDED_MEMORY_LOCK) {
            return RamblerEnhancementsSettings.readSeededContacts(context).size();
        }
    }

    public static boolean resetSeededMemory(Context context) {
        synchronized (SEEDED_MEMORY_LOCK) {
            seededResetEpoch++;
            return RamblerEnhancementsSettings.clearSeededContacts(context);
        }
    }

    private static SyncResult seed(Context context, int attempts, long intervalMs)
            throws InterruptedException {
        if (!hasContactsPermission(context)) {
            Log.i(TAG, "Contacts access not granted; no contact names added");
            return new SyncResult(SyncStatus.NO_PERMISSION, 0);
        }
        final long startEpoch;
        final Set<String> seededSnapshot;
        synchronized (SEEDED_MEMORY_LOCK) {
            startEpoch = seededResetEpoch;
            seededSnapshot = new HashSet<>(RamblerEnhancementsSettings.readSeededContacts(context));
        }
        int remainingBudget = Math.max(0, MAX_NAMES - seededSnapshot.size());
        if (remainingBudget <= 0) return new SyncResult(SyncStatus.UP_TO_DATE, 0);

        List<String> contactNames = null;
        int maxAttempts = Math.max(1, attempts);
        for (int i = 0; i < maxAttempts; i++) {
            sleepBackoff(i, intervalMs);
            List<String> existing = RamblerMuseStatsBridge.readWords(context);
            if (existing == null) continue;
            int dictRoom = Math.max(0, RamblerMuseStatsBridge.MAX_WORDS - existing.size());
            if (dictRoom <= 0) {
                Log.i(TAG, "MUSE_STATS dictionary at " + RamblerMuseStatsBridge.MAX_WORDS
                        + "-word ceiling; stopping contact sync");
                return new SyncResult(SyncStatus.UP_TO_DATE, 0);
            }
            if (contactNames == null) contactNames = readContactNames(context);
            Set<String> alreadyKnown = new HashSet<>(seededSnapshot.size() + existing.size());
            alreadyKnown.addAll(seededSnapshot);
            alreadyKnown.addAll(existing);
            LinkedHashSet<String> batch = selectNewNames(
                    contactNames, alreadyKnown, Math.min(remainingBudget, dictRoom));
            if (batch.isEmpty()) return new SyncResult(SyncStatus.UP_TO_DATE, 0);
            if (!RamblerMuseStatsBridge.addWords(context, batch)) {
                if (RamblerMuseStatsBridge.isAtCeiling(context)) {
                    Log.i(TAG, "MUSE_STATS dictionary reached ceiling during contact sync");
                    return new SyncResult(SyncStatus.UP_TO_DATE, 0);
                }
                continue;
            }
            LinkedHashSet<String> actuallyAdded = computeActuallyAdded(
                    batch, existing, RamblerMuseStatsBridge.readWords(context));
            if (actuallyAdded.isEmpty()) return new SyncResult(SyncStatus.UP_TO_DATE, 0);
            synchronized (SEEDED_MEMORY_LOCK) {
                if (seededResetEpoch == startEpoch) {
                    Set<String> updated = new HashSet<>(RamblerEnhancementsSettings.readSeededContacts(context));
                    updated.addAll(actuallyAdded);
                    RamblerEnhancementsSettings.writeSeededContacts(context, updated);
                }
            }
            Log.i(TAG, "Added " + actuallyAdded.size() + " contact names to Rambler voice dictionary");
            return new SyncResult(SyncStatus.ADDED, actuallyAdded.size());
        }
        Log.w(TAG, "MUSE_STATS store not ready; contact names will be synced on a later start");
        return new SyncResult(SyncStatus.STORE_NOT_READY, 0);
    }

    private static LinkedHashSet<String> computeActuallyAdded(
            LinkedHashSet<String> attempted, List<String> beforeWords, List<String> afterWords) {
        if (afterWords == null) return attempted;
        Set<String> beforeLower = lowerTrimmedSet(beforeWords);
        Set<String> afterLower = lowerTrimmedSet(afterWords);
        LinkedHashSet<String> added = new LinkedHashSet<>();
        for (String candidate : attempted) {
            String key = candidate.toLowerCase(Locale.ROOT);
            if (afterLower.contains(key) && !beforeLower.contains(key)) added.add(candidate);
        }
        return added;
    }

    private static Set<String> lowerTrimmedSet(List<String> words) {
        Set<String> out = new HashSet<>(words.size() * 2 + 1);
        for (String w : words) {
            if (w != null) out.add(w.trim().toLowerCase(Locale.ROOT));
        }
        return out;
    }

    interface Attempt {
        boolean run();
    }

    static boolean addWhenReady(Attempt attempt, int attempts, long intervalMs) throws InterruptedException {
        for (int i = 0; i < attempts; i++) {
            sleepBackoff(i, intervalMs);
            if (attempt.run()) return true;
        }
        return false;
    }

    private static void sleepBackoff(int attempt, long intervalMs) throws InterruptedException {
        if (attempt > 0 && intervalMs > 0L) {
            Thread.sleep(Math.min(MAX_BACKOFF_MS, intervalMs << Math.min(attempt - 1, 4)));
        }
    }

    private static List<String> readContactNames(Context context) {
        List<String> names = new ArrayList<>();
        String col = ContactsContract.Contacts.DISPLAY_NAME_PRIMARY;
        try (Cursor cursor = context.getContentResolver().query(
                ContactsContract.Contacts.CONTENT_URI,
                new String[]{col},
                col + " IS NOT NULL AND " + col + " != ''",
                null,
                ContactsContract.Contacts.STARRED + " DESC, " + col + " ASC")) {
            if (cursor == null) return names;
            for (int scanned = 0; scanned < MAX_CONTACTS_SCAN && cursor.moveToNext(); scanned++) {
                String displayName = cursor.getString(0);
                if (displayName != null && !displayName.isEmpty()) names.add(displayName);
            }
        } catch (Throwable error) {
            Log.w(TAG, "Reading Android contacts failed", error);
        }
        return names;
    }

    static LinkedHashSet<String> selectNewNames(
            Collection<String> names, Set<String> alreadySeeded, int limit) {
        LinkedHashSet<String> picked = new LinkedHashSet<>();
        if (limit <= 0 || names == null) return picked;
        Set<String> seen = new HashSet<>();
        if (alreadySeeded != null) {
            for (String seededName : alreadySeeded) {
                if (seededName != null) seen.add(seededName.toLowerCase(Locale.ROOT));
            }
        }
        for (String raw : names) {
            if (picked.size() >= limit) break;
            if (raw == null) continue;
            String name = raw.trim().replaceAll("\\s+", " ");
            if (name.isEmpty() || name.length() > MAX_NAME_LENGTH || name.contains("@") || !hasLetter(name)) {
                continue;
            }
            if (seen.add(name.toLowerCase(Locale.ROOT))) picked.add(name);
        }
        return picked;
    }

    private static boolean hasLetter(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (Character.isLetter(text.charAt(i))) return true;
        }
        return false;
    }
}
