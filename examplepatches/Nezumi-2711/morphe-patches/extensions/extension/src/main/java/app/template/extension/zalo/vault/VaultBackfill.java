package app.template.extension.zalo.vault;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/**
 * Catch-up scan of Zalo's chat database for media ZVault never queued. Media is queued only from
 * the message and download hooks, so anything received while they failed (e.g. a device whose
 * system rejected the bridge) was never backed up. Runs once per process start, 30 s after launch,
 * on its own background thread, when one of two triggers is pending:
 * <ul>
 * <li>the one-time catch-up after updating to this version: since the last upload, minus an hour;</li>
 * <li>{@link VaultConfig#HOOK_FAILING_SINCE}: since hooks started failing, minus an hour.</li>
 * </ul>
 * "Back up now" runs the same scan on demand, since the feature was turned on.
 * Never further back than 30 days. Each eligible conversation is read page by page and every media
 * message goes through the same {@link ZVault#describe} path as the hook; the store skips media
 * already queued or uploaded, so an interrupted scan simply runs again from the start next time.
 */
final class VaultBackfill {
    private VaultBackfill() { }

    private static final String TAG = VaultServices.TAG;
    private static final long HOUR = 60 * 60_000L;
    private static final long MAX_AGE = 30 * 24 * HOUR;
    private static final long START_DELAY_S = 30;
    private static final int PAGE = 200;
    /** Same types as {@link ZVault#isMediaType}: photo, photo, voice, video, file. */
    static final long[] MEDIA_TYPES = {3, 4, 6, 19, 22};

    private static boolean scheduled;
    /** A scan is running in this process (the stored start time may be left over from a killed one). */
    private static volatile boolean running;

    static boolean running() {
        return running;
    }

    /** From {@link VaultWorker#scheduleStart}, main process only: one attempt per process start. */
    static synchronized void scheduleStart() {
        if (scheduled) return;
        scheduled = true;
        VaultServices.BACKFILL.schedule(VaultBackfill::runSafely, START_DELAY_S, TimeUnit.SECONDS);
    }

    /** Why a scan stopped before it covered every conversation; it runs again on the next start. */
    private static final class Aborted extends Exception {
        Aborted(String reason) {
            super(reason, null, false, false);
        }
    }

    private static void runSafely() {
        Context context = VaultServices.context();
        if (context == null || !VaultServices.isMainProcess()) return;
        SharedPreferences prefs = VaultConfig.prefs(context);
        guarded(prefs, () -> run(context, prefs));
    }

    /**
     * For "Back up now", on the backfill thread: everything since the feature was turned on, at most 30 days.
     * Rows are stamped {@code enqueued}. The automatic triggers stay as they are. True when it covered everything.
     */
    static boolean runManual(long enqueued) {
        Context context = VaultServices.context();
        if (context == null || !VaultServices.isMainProcess()) return false;
        SharedPreferences prefs = VaultConfig.prefs(context);
        return guarded(prefs, () -> {
            long floor = System.currentTimeMillis() - MAX_AGE;
            scan(context, prefs, Math.max(prefs.getLong(VaultConfig.ENABLED_AT, floor), floor), "manual", enqueued);
        });
    }

    private interface Scan {
        void run() throws Aborted;
    }

    private static boolean guarded(SharedPreferences prefs, Scan scan) {
        try {
            scan.run();
            return true;
        } catch (Aborted aborted) {
            NezumiLog.i(Patch.CHAT_FILE_KEEPER, TAG, "backfill aborted: " + aborted.getMessage());
        } catch (LinkageError failure) {
            ZVault.bridgeFailed();
            NezumiLog.e(Patch.CHAT_FILE_KEEPER, TAG, "backfill failed", failure);
        } catch (RuntimeException failure) {
            NezumiLog.e(Patch.CHAT_FILE_KEEPER, TAG, "backfill failed", failure);
        } finally {
            running = false;
            try {
                if (prefs.getLong(VaultConfig.BACKFILL_RUNNING_SINCE, 0) != 0) {
                    prefs.edit().putLong(VaultConfig.BACKFILL_RUNNING_SINCE, 0).apply();
                }
            } catch (RuntimeException ignored) {
                // Status only.
            }
        }
        return false;
    }

    private static void run(Context context, SharedPreferences prefs) throws Aborted {
        long now = System.currentTimeMillis();
        long floor = now - MAX_AGE;
        boolean upgradeDone = prefs.getBoolean(VaultConfig.BACKFILL_UPGRADE_DONE, false);
        long lastUpload = prefs.getLong(VaultConfig.LAST_UPLOAD, 0);
        if (!upgradeDone && (!VaultConfig.enabled(context) || lastUpload == 0)) {
            // Never backed anything up (or switched off): nothing was missed by an update.
            prefs.edit().putBoolean(VaultConfig.BACKFILL_UPGRADE_DONE, true).apply();
            upgradeDone = true;
        }
        long hookFailingSince = prefs.getLong(VaultConfig.HOOK_FAILING_SINCE, 0);
        long since = 0;
        if (!upgradeDone) since = Math.max(lastUpload - HOUR, floor);
        if (hookFailingSince > 0) {
            long fromHooks = Math.max(hookFailingSince - HOUR, floor);
            since = since == 0 ? fromHooks : Math.min(since, fromHooks);
        }
        if (since == 0) return;
        String reason = upgradeDone ? "hook failures" : hookFailingSince > 0 ? "update, hook failures" : "update";
        long started = scan(context, prefs, since, reason, 0);

        SharedPreferences.Editor editor = prefs.edit().putBoolean(VaultConfig.BACKFILL_UPGRADE_DONE, true);
        // A hook that failed during the scan may have missed media after it: keep the trigger.
        boolean hooksClean = ZVault.lastHookFailure() < started;
        if (hookFailingSince > 0 && hooksClean) editor.putLong(VaultConfig.HOOK_FAILING_SINCE, 0);
        editor.apply();
        if (hookFailingSince > 0 && hooksClean) ZVault.hookFailureCleared();
        if (hookFailingSince > 0 && !hooksClean) NezumiLog.i(Patch.CHAT_FILE_KEEPER, TAG, "hooks still failing");
    }

    /**
     * Queues the media received since {@code since} that is not queued yet, stamped {@code enqueued} (0: when found).
     * Returns when the scan started.
     */
    private static long scan(Context context, SharedPreferences prefs, long since, String reason, long enqueued) throws Aborted {
        if (!VaultServices.active()) throw new Aborted("not set up (" + reason + ")");
        if (!ZVaultBridge.chatReady()) throw new Aborted("chat database not ready (" + reason + ")");
        String uid = ZVaultBridge.currentUid();
        if (uid == null || uid.isEmpty()) throw new Aborted("not logged in");

        long started = System.currentTimeMillis();
        running = true;
        prefs.edit().putLong(VaultConfig.BACKFILL_RUNNING_SINCE, started).apply();
        NezumiLog.i(Patch.CHAT_FILE_KEEPER, TAG, "backfill start (" + reason + "), "
            + (started - since) / HOUR + " h back");

        List<?> threads = ZVaultBridge.listThreads();
        if (threads == null) throw new Aborted("thread list unavailable");
        Map<String, VaultConfig.Override> overrides = VaultConfig.overrides(context);
        int groupLimit = VaultConfig.groupLimit(context);
        int scanned = 0;
        int skipped = 0;
        int found = 0;
        int added = 0;
        List<ZVault.Media> batch = new ArrayList<>();
        for (Object thread : threads) {
            String owner = ownerOf(thread);
            if (owner == null) continue;
            if (!VaultServices.active()) throw new Aborted("switched off");
            // Same rules as the queue (Official Accounts, per-conversation choice, group size); the
            // worker checks them again before uploading.
            if (!VaultWorker.eligible(context, owner, overrides, groupLimit)) {
                skipped++;
                continue;
            }
            batch.clear();
            // Offsets index rowid order, which new messages do not shift; sinceTs stays fixed for the pass.
            for (int offset = 0; ; offset += PAGE) {
                List<?> page = ZVaultBridge.messagesSince(owner, offset, PAGE, MEDIA_TYPES, since);
                if (page == null) throw new Aborted("message query unavailable");
                for (Object message : page) {
                    ZVault.Media media = ZVault.describe(message);
                    if (media == null || !ZVault.isMediaType(media.type) || uid.equals(media.sender)) continue;
                    batch.add(media);
                }
                if (page.size() < PAGE) break;
            }
            // An account switch closes the database (pages come back empty): stop before queueing.
            if (!uid.equals(ZVaultBridge.currentUid())) throw new Aborted("account changed");
            scanned++;
            found += batch.size();
            if (!batch.isEmpty()) added += VaultWorker.enqueueAll(batch, enqueued > 0 ? enqueued : System.currentTimeMillis());
        }
        // Empty pages also mean "database closed": only a still-open database for the same account
        // proves the scan saw everything.
        if (!ZVaultBridge.chatReady() || !uid.equals(ZVaultBridge.currentUid())) {
            if (added > 0) VaultWorker.kick(30_000);
            throw new Aborted("chat database closed during the scan, " + added + " queued so far");
        }

        prefs.edit()
            .putLong(VaultConfig.BACKFILL_DONE_AT, System.currentTimeMillis())
            .putInt(VaultConfig.BACKFILL_ADDED, added)
            .putLong(VaultConfig.BACKFILL_RUNNING_SINCE, 0)
            .apply();
        if (added > 0) VaultWorker.kick(30_000);
        NezumiLog.i(Patch.CHAT_FILE_KEEPER, TAG, "backfill done: " + threads.size() + " threads, " + scanned
            + " scanned, " + skipped + " skipped, " + found + " media, " + added + " queued");
        return started;
    }

    /** {@code group_<id>} for groups (flag 1), else the user id; null for an unusable pair. */
    static String ownerOf(Object thread) {
        Object id = ZVaultBridge.threadId(thread);
        if (!(id instanceof Number)) return null;
        int value = ((Number) id).intValue();
        if (value == 0) return null;
        Object group = ZVaultBridge.threadGroupFlag(thread);
        return group instanceof Number && ((Number) group).intValue() == 1 ? "group_" + value : String.valueOf(value);
    }
}
