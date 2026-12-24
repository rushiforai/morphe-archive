package app.template.extension.zalo.vault;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.messages.OfficialAccounts;
import app.template.extension.zalo.vault.crypto.StreamingAead;

/**
 * Backup side: the persistent queue, Zalo-driven downloads, encryption and upload.
 *
 * <p>Flow per item: enqueue on arrival, then on the worker thread load the message, use the local
 * file when Zalo already has it, else start Zalo's own AUTO_DOWNLOAD and wait for its completion
 * event; then encrypt, HEAD (skip when present), PUT, and record it as uploaded. A file only
 * downloaded for the backup is deleted again afterwards. Wi-Fi only (when set) with at most two
 * parallel uploads; an item waiting more than 3 days (2 days for files of 100 MB or more) may use
 * mobile data.
 */
final class VaultWorker {
    private VaultWorker() { }

    private static final String TAG = VaultServices.TAG;
    private static final long MINUTE = 60_000L;
    private static final long HOUR = 60 * MINUTE;
    private static final long DAY = 24 * HOUR;
    static final long LARGE_FILE = 100L * 1024 * 1024;
    static final long DOWNLOAD_TIMEOUT = 30 * MINUTE;
    /** Rows of one tick, and Zalo downloads running for the backup at a time. */
    static final int BATCH = 50;
    /** How often a manual run looks whether it is done. */
    private static final long WATCH_MS = 3_000;
    private static final int MAX_ATTEMPTS = 8;

    private static final ConcurrentLinkedQueue<ZVault.Media> INCOMING = new ConcurrentLinkedQueue<>();
    private static final Set<String> IN_FLIGHT = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static ScheduledFuture<?> pendingKick;
    private static boolean started;
    /** "Back up now" is in effect until this time: the queue goes on without waiting for the next tick. */
    private static volatile long manualUntil;
    /** During it, files queued up to this time may use mobile data (the user said so); 0 when not. */
    private static volatile long mobileDataFor;
    /** Held strongly so the network callback stays registered. */
    private static ConnectivityManager.NetworkCallback networkCallback;

    /** From install: starts the periodic tick shortly after launch, main process only. */
    static synchronized void scheduleStart() {
        if (started) return;
        started = true;
        VaultServices.WORKER.execute(VaultWorker::abandonDownloads);
        VaultServices.WORKER.scheduleWithFixedDelay(VaultWorker::tickSafely, 45, 15 * 60, TimeUnit.SECONDS);
        VaultServices.WORKER.schedule(VaultWorker::registerNetworkCallback, 45, TimeUnit.SECONDS);
        VaultBackfill.scheduleStart();
    }

    private static void abandonDownloads() {
        try {
            if (VaultServices.context() == null || !VaultServices.active()) return;
            int count = VaultServices.store().abandonDownloads();
            if (count > 0) NezumiLog.i(Patch.CHAT_FILE_KEEPER, TAG, "requeued " + count + " downloads of a previous process");
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "requeue failed", failure);
        }
    }

    static synchronized void kick(long delayMs) {
        if (pendingKick != null && !pendingKick.isDone()) return;
        pendingKick = VaultServices.WORKER.schedule(VaultWorker::tickSafely, delayMs, TimeUnit.MILLISECONDS);
    }

    /**
     * "Back up now", a full run: every waiting file at once, stuck downloads asked for again, then the scan for
     * missed files and the message backup. {@code mobileData} lets what is queued up to now (and what the scan
     * finds) use mobile data although "Wi-Fi only" is on; files that arrive later, and later runs, do not.
     * Ignored while a run goes on.
     */
    static void runNow(boolean mobileData) {
        long start = System.currentTimeMillis();
        if (!VaultManualRun.begin(start)) return;
        // shortcut: an hour covers one sitting; what is left then waits for Wi-Fi again.
        manualUntil = start + HOUR;
        mobileDataFor = mobileData ? start : 0;
        VaultServices.WORKER.execute(() -> {
            try {
                VaultStore store = VaultServices.store();
                VaultManualRun.lostBefore = store.lostCount();
                VaultManualRun.skippedBefore = store.skippedCount();
                store.retryAllNow();
                requeueStuckDownloads(store, start);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "manual retry failed", failure);
            } finally {
                // Before the tick, which may queue an automatic message backup on the same thread.
                VaultServices.BACKFILL.execute(() -> manualJobs(start, mobileData));
                tickSafely();
                watchManualRun();
            }
        });
    }

    /** Downloads started a while ago that Zalo is not running any more would otherwise sit out their timeout. */
    private static void requeueStuckDownloads(VaultStore store, long now) {
        for (VaultStore.Item item : store.unfinished(Integer.MAX_VALUE)) {
            if (item.state != VaultStore.DOWNLOADING || now - item.downloadStarted <= VaultManualRun.STUCK) continue;
            try {
                Object message = ZVaultBridge.loadMessage(
                    ZVaultBridge.newMessageId(item.cid, item.gid, item.owner, item.sender));
                if (message == null || !ZVaultBridge.isDownloading(message)) store.requeue(item);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "stuck download not checked", failure);
            }
        }
    }

    /** On the backfill thread: the scan, then the messages. Each handles its own failures. */
    private static void manualJobs(long start, boolean mobileData) {
        boolean scanned = false;
        boolean messages = false;
        try {
            try {
                scanned = VaultBackfill.runManual(start);
            } finally {
                VaultServices.WORKER.execute(VaultWorker::tickSafely);
                messages = TextBackup.runManual(mobileData);
            }
        } finally {
            VaultManualRun.jobsDone(start, !scanned, !messages);
        }
    }

    /** On the worker thread, every few seconds during a manual run: counts, keeps the queue going, ends the run. */
    private static void watchManualRun() {
        // Read before the rows: the scan queues its files before it is done.
        boolean jobsDone = VaultManualRun.jobsDone();
        int left = -1;
        try {
            Context context = VaultServices.context();
            boolean on = context != null && VaultServices.active();
            boolean online = on && VaultServices.online(context);
            boolean wifi = on && VaultServices.onWifi(context);
            boolean wifiOnly = on && VaultConfig.wifiOnly(context);
            long now = System.currentTimeMillis();
            List<VaultStore.Item> rows = VaultServices.store().unfinished(Integer.MAX_VALUE);
            int active = 0;
            if (on) {
                for (VaultStore.Item item : rows) {
                    if (VaultManualRun.active(item, IN_FLIGHT.contains(item.key()), online, wifi, wifiOnly, now)) active++;
                }
            }
            left = active;
            VaultManualRun.left(left);
            // A tick takes a batch; after one without uploads nothing else would start the next.
            if (left > 0 && online && IN_FLIGHT.isEmpty() && !select(rows, IN_FLIGHT, wifi, wifiOnly, now).isEmpty()) tickSafely();
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "manual run not checked", failure);
        }
        if (VaultManualRun.finished(jobsDone, left, VaultManualRun.startedAt(), System.currentTimeMillis())) {
            endManualRun();
        } else {
            VaultServices.WORKER.schedule(VaultWorker::watchManualRun, WATCH_MS, TimeUnit.MILLISECONDS);
        }
    }

    private static void endManualRun() {
        VaultManualRun.Outcome outcome = new VaultManualRun.Outcome();
        outcome.messagesFailed = VaultManualRun.messagesFailed();
        outcome.scanFailed = VaultManualRun.scanFailed();
        try {
            VaultStore store = VaultServices.store();
            // Attempts were reset at the start: a row with one has failed in this run.
            for (VaultStore.Item item : store.unfinished(Integer.MAX_VALUE)) {
                if (item.attempts > 0) outcome.failed++;
                else outcome.waiting++;
            }
            long skipped = VaultManualRun.skippedBefore;
            if (skipped >= 0) outcome.failed += Math.max(0, store.skippedCount() - skipped);
            long lost = VaultManualRun.lostBefore;
            if (lost >= 0) outcome.lost = Math.max(0, store.lostCount() - lost);
        } catch (RuntimeException failure) {
            outcome.unknown = true;
            NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "manual run result unavailable", failure);
        }
        VaultManualRun.end(outcome);
    }

    /** "Wi-Fi only" holds {@code item} back: no Wi-Fi, not waiting for days, and not allowed by {@link #runNow}. */
    static boolean waitsForWifi(VaultStore.Item item, boolean wifi, boolean wifiOnly, long now) {
        return wifiOnly && !wifi && !escalated(item, now) && !(now < manualUntil && item.enqueued <= mobileDataFor);
    }

    private static void registerNetworkCallback() {
        Context context = VaultServices.context();
        if (context == null || networkCallback != null) return;
        try {
            ConnectivityManager manager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (manager == null) return;
            ConnectivityManager.NetworkCallback callback = new ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(Network network) {
                    kick(20_000);
                }
            };
            manager.registerDefaultNetworkCallback(callback);
            networkCallback = callback;
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "network callback unavailable", failure);
        }
    }

    // ==================== queue input ====================

    /** From the message hook thread: no I/O here, the worker persists it. */
    static void enqueue(ZVault.Media media) {
        INCOMING.add(media);
        VaultServices.WORKER.execute(VaultWorker::drainIncoming);
        kick(30_000);
    }

    private static void drainIncoming() {
        Context context = VaultServices.context();
        if (context == null) return;
        Map<String, VaultConfig.Override> overrides = VaultConfig.overrides(context);
        int groupLimit = VaultConfig.groupLimit(context);
        long now = System.currentTimeMillis();
        ZVault.Media media;
        while ((media = INCOMING.poll()) != null) {
            try {
                if (!eligible(context, media.owner, overrides, groupLimit)) continue;
                VaultServices.store().enqueue(item(media, now));
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "enqueue failed", failure);
            }
        }
    }

    /**
     * Backfill: persists media of conversations the caller already checked with {@link #eligible}, on
     * the caller's thread and without a kick (the caller kicks once at the end). Returns how many were
     * new; media already queued or uploaded, or deleted from the server by the user, is skipped. {@code now} is stamped as their enqueue time.
     */
    static int enqueueAll(List<ZVault.Media> batch, long now) {
        VaultStore store = VaultServices.store();
        byte[] salt = VaultConfig.vaultSalt(VaultServices.context());
        int added = 0;
        for (ZVault.Media media : batch) {
            if (salt != null && store.isDeleted(VaultKeys.objectKey(salt, media.owner, media.gid, 0))) continue;
            if (store.enqueue(item(media, now))) added++;
        }
        return added;
    }

    private static VaultStore.Item item(ZVault.Media media, long now) {
        VaultStore.Item item = new VaultStore.Item();
        item.owner = media.owner;
        item.gid = media.gid;
        item.cid = media.cid;
        item.sender = media.sender;
        item.type = media.type;
        item.msgTs = media.timestamp > 0 ? media.timestamp : now;
        item.enqueued = now;
        return item;
    }

    /**
     * Whether media of {@code owner} is backed up: an {@link VaultConfig#EXCLUDE} override never is, an
     * {@link VaultConfig#INCLUDE} override always is (also above the group limit), otherwise
     * {@link #backedUpByDefault}. Official Accounts are always skipped, overrides included.
     */
    static boolean eligible(Context context, String owner, Map<String, VaultConfig.Override> overrides, int groupLimit) {
        String mode = VaultConfig.overrideMode(overrides, owner);
        if (VaultConfig.EXCLUDE.equals(mode)) return false;
        if (!owner.startsWith("group_") && OfficialAccounts.isOfficialAccount(context, owner)) return false;
        if (VaultConfig.INCLUDE.equals(mode)) return true;
        return backedUpByDefault(context, owner, groupLimit);
    }

    /** Without an override: every conversation except OA and groups above the member limit. */
    static boolean backedUpByDefault(Context context, String owner, int groupLimit) {
        if (owner.startsWith("group_")) {
            int members = groupMembers(owner);
            // Unknown size (group not cached yet) is backed up rather than silently dropped.
            return members < 0 || members <= groupLimit;
        }
        return !OfficialAccounts.isOfficialAccount(context, owner);
    }

    /** Member count of a group conversation, -1 when unknown. May hit SQLite. */
    static int groupMembers(String owner) {
        try {
            return ZVaultBridge.groupMemberCount(owner);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "group size unavailable", failure);
            return -1;
        }
    }

    /**
     * After a per-conversation change: when the conversation is no longer backed up, drops its waiting
     * queue items right away (anything already uploaded stays in the vault). Worker thread.
     */
    static void purgeIfIneligible(String owner) {
        VaultServices.WORKER.execute(() -> {
            try {
                Context context = VaultServices.context();
                if (context == null || owner == null) return;
                if (eligible(context, owner, VaultConfig.overrides(context), VaultConfig.groupLimit(context))) return;
                int dropped = VaultServices.store().deleteUnfinished(owner);
                if (dropped > 0) NezumiLog.i(Patch.CHAT_FILE_KEEPER, TAG, "dropped " + dropped + " queued item(s) of an excluded conversation");
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "queue purge failed", failure);
            }
        });
    }

    /** From Zalo's download tracker: the queued item's file is now on disk. */
    static void onDownloaded(ZVault.Media media, String savedPath) {
        VaultServices.WORKER.execute(() -> {
            try {
                VaultStore store = VaultServices.store();
                VaultStore.Item item = store.find(media.owner, media.gid);
                if (item == null) return;
                File file = savedPath == null ? null : new File(savedPath);
                if (file == null || !file.isFile()) return;
                store.markReady(media.owner, media.gid, savedPath, file.length());
                kick(2_000);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "download completion failed", failure);
            }
        });
    }

    // ==================== tick ====================

    private static void tickSafely() {
        try {
            tick();
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.e(Patch.CHAT_FILE_KEEPER, TAG, "worker tick failed", failure);
        }
    }

    private static void tick() {
        Context context = VaultServices.context();
        if (context == null || !VaultServices.isMainProcess()) return;
        if (!VaultServices.active()) {
            ZVaultJobService.sync(context);
            return;
        }
        drainIncoming();
        ZVaultJobService.sync(context);
        VaultStore store = VaultServices.store();
        long now = System.currentTimeMillis();
        store.prune(now - 30 * DAY);
        VaultRestore.evict(null);
        VaultNotifier.check(context, store, now);
        if (!VaultServices.online(context)) return;
        try {
            VaultKeys.migrateSalt(context);
        } catch (IOException failure) {
            NezumiLog.w(Patch.CHAT_FILE_KEEPER, TAG, "salt migration deferred: " + describe(failure));
        }
        if (TextBackup.enabled(context)) {
            TextRestore.resume(context);
            TextBackup.schedule();
        }
        boolean wifi = VaultServices.onWifi(context);
        boolean wifiOnly = VaultConfig.wifiOnly(context);
        Map<String, VaultConfig.Override> overrides = VaultConfig.overrides(context);
        int groupLimit = VaultConfig.groupLimit(context);
        Map<String, Boolean> eligibleOwners = new HashMap<>();
        List<VaultStore.Item> rows = new ArrayList<>();
        for (VaultStore.Item item : store.unfinished(Integer.MAX_VALUE)) {
            // Settings may have changed since it was queued (override, group limit, group size).
            Boolean allowed = eligibleOwners.get(item.owner);
            if (allowed == null) {
                allowed = eligible(context, item.owner, overrides, groupLimit);
                eligibleOwners.put(item.owner, allowed);
            }
            if (!allowed && item.nextTry <= now && !IN_FLIGHT.contains(item.key())) {
                store.delete(item);
                continue;
            }
            rows.add(item);
        }
        for (VaultStore.Item item : select(rows, IN_FLIGHT, wifi, wifiOnly, now)) {
            try {
                process(context, store, item, now);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "queue item failed", failure);
                store.retryLater(item, VaultStore.PENDING, now + backoff(item.attempts), "internal error");
            }
        }
    }

    /**
     * The rows one tick works on, of the unfinished rows given oldest first: due ones that can move now, at most
     * {@link #BATCH}. Rows uploading, downloading within the timeout or waiting for Wi-Fi are left out, so they never
     * hold back the ones behind them; pending rows are only taken while Zalo has fewer than {@link #BATCH} downloads.
     */
    static List<VaultStore.Item> select(List<VaultStore.Item> rows, Set<String> inFlight, boolean wifi, boolean wifiOnly, long now) {
        int downloads = 0;
        for (VaultStore.Item item : rows) {
            if (downloading(item, now)) downloads++;
        }
        List<VaultStore.Item> out = new ArrayList<>();
        for (VaultStore.Item item : rows) {
            if (out.size() >= BATCH) break;
            if (item.nextTry > now || inFlight.contains(item.key()) || downloading(item, now)
                || waitsForWifi(item, wifi, wifiOnly, now)) continue;
            if (item.state == VaultStore.PENDING) {
                if (downloads >= BATCH) continue;
                downloads++;
            }
            out.add(item);
        }
        return out;
    }

    /** Zalo's download for this row is within its timeout. */
    private static boolean downloading(VaultStore.Item item, long now) {
        return item.state == VaultStore.DOWNLOADING && now - item.downloadStarted < DOWNLOAD_TIMEOUT;
    }

    /**
     * One background run for {@link ZVaultJobService}, on the job's own thread: ticks the queue,
     * then waits while uploads are in flight or Zalo is downloading queued media for the backup,
     * ticking again every 30 s so finished downloads get uploaded, until done or out of budget.
     */
    static void runBatch(long budgetMs) {
        long end = System.currentTimeMillis() + budgetMs;
        scheduleStart();
        awaitTick();
        long nextTick = System.currentTimeMillis() + 30_000;
        while (System.currentTimeMillis() < end) {
            try {
                Thread.sleep(5_000);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                return;
            }
            long now = System.currentTimeMillis();
            if (IN_FLIGHT.isEmpty() && !waitingForDownload(now)) break;
            if (now >= nextTick) {
                awaitTick();
                nextTick = now + 30_000;
            }
        }
        awaitTick();
        while (!IN_FLIGHT.isEmpty() && System.currentTimeMillis() < end) {
            try {
                Thread.sleep(2_000);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        TextBackup.await(end - System.currentTimeMillis());
    }

    private static void awaitTick() {
        try {
            VaultServices.WORKER.submit(VaultWorker::tickSafely).get(2, TimeUnit.MINUTES);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (java.util.concurrent.ExecutionException | java.util.concurrent.TimeoutException failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "batch tick did not finish", failure);
        }
    }

    /** A queued item whose Zalo download ZVault started is still within its timeout. */
    private static boolean waitingForDownload(long now) {
        for (VaultStore.Item item : VaultServices.store().unfinished(200)) {
            if (item.state == VaultStore.DOWNLOADING && now - item.downloadStarted < DOWNLOAD_TIMEOUT) return true;
        }
        return false;
    }

    /** Waited long enough to use mobile data. */
    static boolean escalated(VaultStore.Item item, long now) {
        long limit = item.size >= LARGE_FILE ? 2 * DAY : 3 * DAY;
        return now - item.enqueued > limit;
    }

    private static long backoff(int attempts) {
        return Math.min(6 * HOUR, 5 * MINUTE << Math.min(attempts, 10));
    }

    private static void process(Context context, VaultStore store, VaultStore.Item item, long now) {
        byte[] salt = VaultConfig.vaultSalt(context);
        if (salt != null && store.isDeleted(VaultKeys.objectKey(salt, item.owner, item.gid, 0))) {
            // The user deleted it from the server.
            store.delete(item);
            return;
        }
        if (item.state == VaultStore.READY && item.path != null && new File(item.path).isFile()) {
            upload(context, item);
            return;
        }
        if (item.state == VaultStore.DOWNLOADING && now - item.downloadStarted < DOWNLOAD_TIMEOUT) return;
        Object message = ZVaultBridge.loadMessage(
            ZVaultBridge.newMessageId(item.cid, item.gid, item.owner, item.sender));
        if (message == null) {
            if (item.attempts + 1 >= MAX_ATTEMPTS) store.setState(item, VaultStore.SKIPPED, "message not found");
            else store.retryLater(item, VaultStore.PENDING, now + backoff(item.attempts), "message not found");
            return;
        }
        String path = existing(ZVaultBridge.savedPath(message));
        if (path == null) path = existing(ZVaultBridge.downloadPath(message));
        if (path != null) {
            store.markReady(item.owner, item.gid, path, new File(path).length());
            item.state = VaultStore.READY;
            item.path = path;
            upload(context, item);
            return;
        }
        if (ZVault.rolledByAge(message)) {
            store.setState(item, VaultStore.LOST, "rolled before backup");
            return;
        }
        if (item.state == VaultStore.DOWNLOADING) {
            // Timed out waiting for Zalo's download.
            store.retryLater(item, VaultStore.PENDING, now + backoff(item.attempts), "download timeout");
            return;
        }
        if (item.attempts >= MAX_ATTEMPTS) {
            store.setState(item, VaultStore.SKIPPED, "download kept failing");
            return;
        }
        if (ZVaultBridge.isDownloading(message)) {
            store.postpone(item, now + 5 * MINUTE);
            return;
        }
        store.markDownloading(item, now);
        ZVaultBridge.startDownload(message);
    }

    private static String existing(String path) {
        return path != null && !path.isEmpty() && new File(path).isFile() ? path : null;
    }

    // ==================== upload ====================

    private static void upload(Context context, VaultStore.Item item) {
        if (!IN_FLIGHT.add(item.key())) return;
        VaultServices.UPLOADS.execute(() -> {
            try {
                uploadNow(context, item);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.CHAT_FILE_KEEPER, TAG, "upload crashed", failure);
            } finally {
                IN_FLIGHT.remove(item.key());
                // A tick takes a batch; "Back up now" goes straight on to the next ones.
                if (IN_FLIGHT.isEmpty() && System.currentTimeMillis() < manualUntil) kick(1_000);
            }
        });
    }

    private static void uploadNow(Context context, VaultStore.Item item) {
        VaultStore store = VaultServices.store();
        long now = System.currentTimeMillis();
        File file = new File(item.path);
        if (!file.isFile()) {
            store.retryLater(item, VaultStore.PENDING, now, "local file disappeared");
            return;
        }
        long size = file.length();
        if (size > VaultConfig.maxFileBytes(context)) {
            store.setState(item, VaultStore.SKIPPED, "larger than the size limit");
            return;
        }
        item.size = size;
        if (waitsForWifi(item, VaultServices.onWifi(context), VaultConfig.wifiOnly(context), now)) return;
        byte[] key = VaultConfig.vaultKey(context);
        byte[] salt = VaultConfig.vaultSalt(context);
        S3Client client = VaultServices.client(context);
        if (key == null || salt == null || client == null) return;
        String objectKey = VaultKeys.objectKey(salt, item.owner, item.gid, 0);
        byte[] associated = objectKey.getBytes(StandardCharsets.UTF_8);
        try {
            if (!client.exists(objectKey)) {
                client.put(objectKey, StreamingAead.ciphertextLength(size), S3Client.UNSIGNED_PAYLOAD, out -> {
                    try (InputStream in = new BufferedInputStream(new FileInputStream(file), 64 * 1024)) {
                        long written = StreamingAead.encrypt(key, associated, in, out);
                        if (written != size) throw new IOException("file changed during upload");
                    }
                });
            }
            store.markUploaded(item.owner, item.gid, size, item.type, item.path, System.currentTimeMillis());
            VaultServices.rememberVaulted(item.owner, item.gid);
            VaultConfig.prefs(context).edit().putLong(VaultConfig.LAST_UPLOAD, System.currentTimeMillis()).apply();
            recordSuccess(context);
            if (item.prefetched) {
                // Downloaded only for the backup; the user never opened it, so free the space again.
                if (!file.delete()) NezumiLog.w(Patch.CHAT_FILE_KEEPER, TAG, "could not delete prefetched file");
            }
            NezumiLog.i(Patch.CHAT_FILE_KEEPER, TAG, "uploaded type=" + item.type + " bytes=" + size);
        } catch (IOException failure) {
            boolean server = !(failure.getMessage() != null && failure.getMessage().contains("file changed"));
            recordFailure(context, failure, server);
            store.retryLater(item, VaultStore.READY, now + backoff(item.attempts), describe(failure));
            NezumiLog.w(Patch.CHAT_FILE_KEEPER, TAG, "upload failed: " + describe(failure));
        }
    }

    // ==================== status ====================

    static void recordSuccess(Context context) {
        SharedPreferences prefs = VaultConfig.prefs(context);
        if (prefs.getLong(VaultConfig.FAILING_SINCE, 0) != 0 || prefs.getBoolean(VaultConfig.FAILURE_NOTIFIED, false)) {
            prefs.edit().putLong(VaultConfig.FAILING_SINCE, 0).putBoolean(VaultConfig.FAILURE_NOTIFIED, false).apply();
        }
    }

    /** Records the last error for the status line; server/connection failures start the 6-hour clock. */
    static void recordFailure(Context context, Exception failure, boolean server) {
        if (context == null) return;
        SharedPreferences prefs = VaultConfig.prefs(context);
        long now = System.currentTimeMillis();
        SharedPreferences.Editor editor = prefs.edit()
            .putString(VaultConfig.LAST_ERROR, describe(failure))
            .putLong(VaultConfig.LAST_ERROR_AT, now);
        if (server && prefs.getLong(VaultConfig.FAILING_SINCE, 0) == 0) editor.putLong(VaultConfig.FAILING_SINCE, now);
        editor.apply();
    }

    /** Short, secret-free description of a failure. */
    static String describe(Exception failure) {
        if (failure instanceof S3Client.S3Exception) {
            S3Client.S3Exception s3 = (S3Client.S3Exception) failure;
            return s3.isAuthFailure() ? "access denied (" + s3.status + ")" : "server error " + s3.status;
        }
        if (failure instanceof VaultKeys.WrongPassphraseException) return "wrong passphrase";
        if (failure instanceof GeneralSecurityException) return "decryption failed";
        if (failure instanceof java.net.UnknownHostException) return "server not found";
        if (failure instanceof java.net.SocketTimeoutException) return "timed out";
        if (failure instanceof javax.net.ssl.SSLException) return "TLS error";
        if (failure instanceof java.net.ConnectException) return "cannot connect";
        String message = failure.getMessage();
        return failure.getClass().getSimpleName() + (message != null && message.length() < 60 ? ": " + message : "");
    }

    static List<VaultStore.Uploaded> recentUploads(int limit) {
        return VaultServices.store().recentUploaded(limit);
    }
}
