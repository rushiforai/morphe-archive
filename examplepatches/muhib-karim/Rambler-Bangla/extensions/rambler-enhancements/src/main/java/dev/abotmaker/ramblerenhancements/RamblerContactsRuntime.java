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
 * Adds the phone's contact names to Rambler's {@code MUSE_STATS} biasing list.
 *
 * <p>Hooked from {@code AgenticDictationExtension.<init>} (never touching {@code hU()}), so it
 * coexists cleanly alongside upstream GboardWu.</p>
 */
public final class RamblerContactsRuntime {
    private static volatile Handler cachedContactsMainHandler;
    private static final String TAG = "RamblerContacts";
    static final int MAX_NAME_LENGTH = RamblerMuseStatsBridge.MAX_WORD_LENGTH;
    /**
     * Upper bound on contact names seeded into Rambler's biasing dictionary.
     *
     * <p>Was 1000, which on a large address book seeded every contact: a thousand names then
     * compete with every word the speaker says, and dictation starts returning them instead of the
     * intended word. A hundred covers the people anyone actually dictates about.</p>
     */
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

    public enum SyncStatus {
        ADDED,
        UP_TO_DATE,
        NO_PERMISSION,
        STORE_NOT_READY,
        BUSY,
        ERROR
    }

    public static final class SyncResult {
        private final SyncStatus status;
        private final int addedCount;

        public SyncResult(SyncStatus status, int addedCount) {
            this.status = status;
            this.addedCount = addedCount;
        }

        public SyncStatus getStatus() {
            return status;
        }

        public int getAddedCount() {
            return addedCount;
        }
    }

    public interface SyncCallback {
        void onComplete(SyncResult result);
    }

    private RamblerContactsRuntime() {
    }

    /**
     * Called from {@code AgenticDictationExtension.<init>(Context, ...)}; also hydrates
     * {@link RamblerFlagRuntime} with the real Context on first startup.
     */
    public static void onRamblerStart(Context context) {
        if (context == null) {
            return;
        }
        RamblerFlagRuntime.seedAndRefreshIfNeeded(context);
        if (!RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
            return;
        }
        if (!RamblerTextPipeline.isUserUnlockedSafely(context)) {
            return;
        }
        if (!RUNNING.compareAndSet(false, true)) {
            return;
        }
        final Context app = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        Thread worker = new Thread(() -> {
            try {
                seed(app, READY_ATTEMPTS, READY_INTERVAL_MS);
            } catch (Throwable error) {
                Log.w(TAG, "Adding contact names to Rambler failed", error);
            } finally {
                RUNNING.set(false);
            }
        }, "rambler-enhancements-contacts");
        worker.setDaemon(true);
        try {
            worker.start();
        } catch (Throwable startError) {
            RUNNING.set(false);
            Log.w(TAG, "Starting contact sync thread failed", startError);
        }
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
        final Context app = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        Thread worker = new Thread(() -> {
            SyncResult result;
            try {
                result = seed(app, MANUAL_SYNC_ATTEMPTS, MANUAL_SYNC_INTERVAL_MS);
            } catch (Throwable error) {
                Log.w(TAG, "Manual contact sync failed", error);
                result = new SyncResult(SyncStatus.ERROR, 0);
            } finally {
                RUNNING.set(false);
            }
            dispatchCallback(callback, result);
        }, "rambler-enhancements-contacts-sync");
        worker.setDaemon(true);
        try {
            worker.start();
        } catch (Throwable startError) {
            RUNNING.set(false);
            Log.w(TAG, "Starting manual contact sync thread failed", startError);
            dispatchCallback(callback, new SyncResult(SyncStatus.ERROR, 0));
        }
    }

    private static void dispatchCallback(SyncCallback callback, SyncResult result) {
        if (callback == null) {
            return;
        }
        Looper mainLooper = null;
        try {
            mainLooper = Looper.getMainLooper();
        } catch (Throwable ignored) {
        }
        if (mainLooper != null) {
            Handler h = cachedContactsMainHandler;
            if (h == null || h.getLooper() != mainLooper) {
                h = new Handler(mainLooper);
                cachedContactsMainHandler = h;
            }
            h.post(() -> {
                try {
                    callback.onComplete(result);
                } catch (Throwable err) {
                    Log.w(TAG, "Contact sync callback failed", err);
                }
            });
        } else {
            callback.onComplete(result);
        }
    }

    public static boolean hasContactsPermission(Context context) {
        if (context == null) {
            return false;
        }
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
            seededSnapshot = new HashSet<String>(
                    RamblerEnhancementsSettings.readSeededContacts(context));
        }
        int remainingBudget = Math.max(0, MAX_NAMES - seededSnapshot.size());
        if (remainingBudget <= 0) {
            return new SyncResult(SyncStatus.UP_TO_DATE, 0);
        }

        List<String> contactNames = null;
        int maxAttempts = Math.max(1, attempts);
        for (int i = 0; i < maxAttempts; i++) {
            if (i > 0 && intervalMs > 0L) {
                long delay = Math.min(MAX_BACKOFF_MS, intervalMs << Math.min(i - 1, 4));
                Thread.sleep(delay);
            }
            List<String> existing = RamblerMuseStatsBridge.readWords(context);
            if (existing == null) {
                continue;
            }
            int dictRoom = Math.max(0, RamblerMuseStatsBridge.MAX_WORDS - existing.size());
            if (dictRoom <= 0) {
                // Store IS ready, simply at its 500-word ceiling — stop immediately.
                Log.i(TAG, "MUSE_STATS dictionary at " + RamblerMuseStatsBridge.MAX_WORDS
                        + "-word ceiling; stopping contact sync");
                return new SyncResult(SyncStatus.UP_TO_DATE, 0);
            }
            if (contactNames == null) {
                contactNames = readContactNames(context);
            }
            Set<String> alreadyKnown = new HashSet<String>(seededSnapshot.size() + existing.size());
            alreadyKnown.addAll(seededSnapshot);
            alreadyKnown.addAll(existing);
            int limit = Math.min(remainingBudget, dictRoom);
            LinkedHashSet<String> batch = selectNewNames(contactNames, alreadyKnown, limit);
            if (batch.isEmpty()) {
                return new SyncResult(SyncStatus.UP_TO_DATE, 0);
            }
            boolean added = RamblerMuseStatsBridge.addWords(context, batch);
            if (!added) {
                if (RamblerMuseStatsBridge.isAtCeiling(context)) {
                    Log.i(TAG, "MUSE_STATS dictionary reached ceiling during contact sync");
                    return new SyncResult(SyncStatus.UP_TO_DATE, 0);
                }
                continue;
            }
            List<String> afterWords = RamblerMuseStatsBridge.readWords(context);
            LinkedHashSet<String> actuallyAdded =
                    computeActuallyAdded(batch, existing, afterWords);
            if (actuallyAdded.isEmpty()) {
                return new SyncResult(SyncStatus.UP_TO_DATE, 0);
            }
            synchronized (SEEDED_MEMORY_LOCK) {
                if (seededResetEpoch == startEpoch) {
                    Set<String> updated = new HashSet<String>(
                            RamblerEnhancementsSettings.readSeededContacts(context));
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
            LinkedHashSet<String> attempted,
            List<String> beforeWords,
            List<String> afterWords) {
        if (afterWords == null) {
            return attempted;
        }
        Set<String> beforeLower = new HashSet<String>(beforeWords.size() * 2 + 1);
        for (String w : beforeWords) {
            if (w != null) {
                beforeLower.add(w.trim().toLowerCase(Locale.ROOT));
            }
        }
        Set<String> afterLower = new HashSet<String>(afterWords.size() * 2 + 1);
        for (String w : afterWords) {
            if (w != null) {
                afterLower.add(w.trim().toLowerCase(Locale.ROOT));
            }
        }
        LinkedHashSet<String> added = new LinkedHashSet<String>();
        for (String candidate : attempted) {
            String key = candidate.toLowerCase(Locale.ROOT);
            if (afterLower.contains(key) && !beforeLower.contains(key)) {
                added.add(candidate);
            }
        }
        return added;
    }

    interface Attempt {
        boolean run();
    }

    static boolean addWhenReady(Attempt attempt, int attempts, long intervalMs)
            throws InterruptedException {
        for (int i = 0; i < attempts; i++) {
            if (i > 0 && intervalMs > 0L) {
                long delay = Math.min(MAX_BACKOFF_MS, intervalMs << Math.min(i - 1, 4));
                Thread.sleep(delay);
            }
            if (attempt.run()) {
                return true;
            }
        }
        return false;
    }

    private static List<String> readContactNames(Context context) {
        List<String> names = new ArrayList<String>();
        String[] projection = {ContactsContract.Contacts.DISPLAY_NAME_PRIMARY};
        String selection = ContactsContract.Contacts.DISPLAY_NAME_PRIMARY + " IS NOT NULL AND "
                + ContactsContract.Contacts.DISPLAY_NAME_PRIMARY + " != ''";
        try (Cursor cursor = context.getContentResolver().query(
                ContactsContract.Contacts.CONTENT_URI,
                projection,
                selection,
                null,
                ContactsContract.Contacts.STARRED + " DESC, "
                        + ContactsContract.Contacts.DISPLAY_NAME_PRIMARY + " ASC")) {
            if (cursor == null) {
                return names;
            }
            int scanned = 0;
            while (cursor.moveToNext() && scanned < MAX_CONTACTS_SCAN) {
                scanned++;
                String displayName = cursor.getString(0);
                if (displayName != null && !displayName.isEmpty()) {
                    names.add(displayName);
                }
            }
        } catch (Throwable error) {
            Log.w(TAG, "Reading Android contacts failed", error);
        }
        return names;
    }

    static LinkedHashSet<String> selectNewNames(
            Collection<String> names,
            Set<String> alreadySeeded,
            int limit) {
        LinkedHashSet<String> picked = new LinkedHashSet<String>();
        if (limit <= 0 || names == null) {
            return picked;
        }
        Set<String> seen = new HashSet<String>();
        if (alreadySeeded != null) {
            for (String seededName : alreadySeeded) {
                if (seededName != null) {
                    seen.add(seededName.toLowerCase(Locale.ROOT));
                }
            }
        }
        for (String raw : names) {
            if (picked.size() >= limit) {
                break;
            }
            if (raw == null) {
                continue;
            }
            String name = raw.trim().replaceAll("\\s+", " ");
            if (name.isEmpty() || name.length() > MAX_NAME_LENGTH
                    || name.contains("@") || !hasLetter(name)) {
                continue;
            }
            if (seen.add(name.toLowerCase(Locale.ROOT))) {
                picked.add(name);
            }
        }
        return picked;
    }

    private static boolean hasLetter(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (Character.isLetter(text.charAt(i))) {
                return true;
            }
        }
        return false;
    }
}
