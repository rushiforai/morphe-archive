package app.morphe.extension.tiktok.stickers;

import android.app.Activity;
import android.content.Context;
import android.os.SystemClock;
import android.util.Log;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/** Coordinates sticker discovery, conversion, publication, and WhatsApp confirmation. */
final class StickerTransferCoordinator {
    private static final String TAG = "MorpheStickers";
    private static final Object LOCK = new Object();
    private static Job currentJob;

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "morphe-stickers");
        thread.setDaemon(true);
        return thread;
    });

    private StickerTransferCoordinator() {}

    private static final class Job {
        final Context appContext;
        final WeakReference<StickersSubpageActivity> page;
        final StickerCancellation cancellation = new StickerCancellation();

        Job(Context appContext, StickersSubpageActivity page) {
            this.appContext = appContext;
            this.page = new WeakReference<>(page);
        }
    }

    static void prepare(Activity activity) {
        if (!(activity instanceof StickersSubpageActivity)) return;
        final StickersSubpageActivity page = (StickersSubpageActivity) activity;
        Context app = page.getApplicationContext();
        if (app == null) app = page;
        final Job job = new Job(app, page);
        synchronized (LOCK) {
            if (currentJob != null && !currentJob.cancellation.isCancelled()) return;
            if (currentJob != null) currentJob.cancellation.cancel();
            currentJob = job;
        }
        final Context appContext = app;
        WORKER.execute(() -> run(appContext, job));
    }

    static void cancel(Activity activity) {
        synchronized (LOCK) {
            if (currentJob != null && currentJob.page.get() == activity) {
                currentJob.cancellation.cancel();
            }
        }
    }

    static void showCurrentPacks(StickersSubpageActivity page) {
        Context app = page.getApplicationContext();
        if (app == null) app = page;
        try {
            String uid = StickerAccount.currentUid();
            if (uid == null) {
                page.setPackSummaries(new ArrayList<>());
                return;
            }
            StickerStore.Generation generation = StickerStore.loadGenerationForAccount(app, uid);
            page.setPackSummaries(StickerStore.summaries(generation));
        } catch (Throwable error) {
            page.setPackSummaries(new ArrayList<>());
        }
    }

    private static void run(Context app, Job job) {
        final long runStartedAt = SystemClock.elapsedRealtime();
        StickerCancellation cancellation = job.cancellation;
        File staging = null;
        File workDir = null;
        boolean published = false;
        boolean cancelled = false;
        List<StickerStore.PackSummary> summaries = null;
        String errorMessage = null;
        try {
            cancellation.throwIfCancelled();
            String uid = StickerAccount.requireUid();
            if (!WhatsAppLauncher.isInstalled(app)) {
                throw new StickerException("WhatsApp isn't installed.");
            }
            postProgress(job, "Checking saved stickers\u2026");
            StickerRepository.LoadResult loaded = StickerRepository.load(app, cancellation,
                    message -> postProgress(job, message));
            cancellation.throwIfCancelled();
            List<StickerRepository.Favorite> favorites = loaded.favorites;
            if (favorites.isEmpty()) {
                throw new StickerException("You have no saved stickers.");
            }
            if (favorites.size() < StickerContract.MIN_STICKERS_PER_PACK) {
                throw new StickerException("You need at least 3 saved stickers to make a sticker pack.");
            }
            String currentUid = StickerAccount.requireUid();
            if (!uid.equals(currentUid)) {
                throw new StickerFatalException("TikTok account changed. Try again.");
            }
            StickerStore.Index index = StickerStore.loadOrCreateIndex(app);
            String accountScope = StickerContract.accountScope(index.salt, uid);
            int[] counts = StickerContract.splitPackCounts(favorites.size());
            if (counts == null) {
                throw new StickerException("You need at least 3 saved stickers to make a sticker pack.");
            }
            final File cacheDir = StickerStore.cacheDir(app, accountScope);
            staging = StickerStore.newStagingDir(app);
            workDir = new File(app.getCacheDir(), "morphe_stickers_work_" + StickerUtil.randomHex(6));
            if (!workDir.mkdirs() && !workDir.isDirectory()) {
                throw new StickerException("Could not prepare sticker packs.");
            }
            final File stagingDir = staging;
            final File workDirFinal = workDir;
            final int total = favorites.size();
            final File[] cacheFiles = new File[total];
            final Set<String> activeCacheFiles = new HashSet<>();
            for (int i = 0; i < total; i++) {
                File cacheFile = StickerStore.cacheStickerFile(cacheDir, favorites.get(i).identity());
                cacheFiles[i] = cacheFile;
                activeCacheFiles.add(cacheFile.getName());
            }
            final int[] packForIndex = new int[total];
            final int[] stickerForIndex = new int[total];
            final int[] packOffsets = new int[counts.length];
            int offset = 0;
            for (int packIndex = 0; packIndex < counts.length; packIndex++) {
                packOffsets[packIndex] = offset;
                for (int stickerIndex = 0; stickerIndex < counts[packIndex]; stickerIndex++) {
                    packForIndex[offset] = packIndex;
                    stickerForIndex[offset] = stickerIndex;
                    offset++;
                }
            }
            final StickerStore.StickerRow[] rowsByIndex = new StickerStore.StickerRow[total];
            final String[] trayFiles = new String[counts.length];
            final Semaphore convertGate = new Semaphore(
                    Math.max(2, Math.min(9, Runtime.getRuntime().availableProcessors())));
            final AtomicInteger completed = new AtomicInteger(0);
            final AtomicLong fetchMillis = new AtomicLong(0);
            final AtomicLong convertMillis = new AtomicLong(0);
            final AtomicLong writeMillis = new AtomicLong(0);
            final AtomicInteger cacheHits = new AtomicInteger(0);
            final AtomicInteger cacheMisses = new AtomicInteger(0);
            final AtomicLong cacheReadMillis = new AtomicLong(0);
            final Map<String, long[]> pathStats = new HashMap<>();
            final AtomicReference<Throwable> taskFailure = new AtomicReference<>();
            final long preparationStart = SystemClock.elapsedRealtime();
            final ExecutorService tasks = Executors.newFixedThreadPool(
                    Math.min(24, Math.max(4, total)), task -> {
                        Thread thread = new Thread(task, "morphe-stickers-io");
                        thread.setDaemon(true);
                        return thread;
                    });
            List<Future<?>> futures = new ArrayList<>(total);
            boolean interrupted = false;
            try {
                for (int stickerIndex = 0; stickerIndex < total; stickerIndex++) {
                    final int favoriteIndex = stickerIndex;
                    futures.add(tasks.submit(() -> {
                        try {
                            if (taskFailure.get() != null) return;
                            cancellation.throwIfCancelled();
                            String nowUid = StickerAccount.currentUid();
                            if (nowUid == null || !nowUid.equals(uid)) {
                                throw new StickerFatalException("TikTok account changed. Try again.");
                            }
                            StickerRepository.Favorite favorite = favorites.get(favoriteIndex);
                            File cacheFile = cacheFiles[favoriteIndex];
                            long cacheStart = SystemClock.elapsedRealtime();
                            byte[] cached = StickerStore.readCachedSticker(cacheFile);
                            cacheReadMillis.addAndGet(SystemClock.elapsedRealtime() - cacheStart);
                            cancellation.throwIfCancelled();
                            if (taskFailure.get() != null) return;
                            StickerConverter.Converted converted;
                            long convertDuration = 0L;
                            if (cached != null) {
                                cacheHits.incrementAndGet();
                                converted = new StickerConverter.Converted(cached, "webp", "cache-hit");
                            } else {
                                cacheMisses.incrementAndGet();
                                long fetchStart = SystemClock.elapsedRealtime();
                                byte[] input = StickerImageLoader.fetch(app, favorite.urls,
                                        favorite.stickerType, cancellation);
                                fetchMillis.addAndGet(SystemClock.elapsedRealtime() - fetchStart);
                                cancellation.throwIfCancelled();
                                if (taskFailure.get() != null) return;
                                boolean acquired = false;
                                try {
                                    convertGate.acquire();
                                    acquired = true;
                                    cancellation.throwIfCancelled();
                                    long convertStart = SystemClock.elapsedRealtime();
                                    converted = StickerConverter.convert(input, workDirFinal, cancellation);
                                    convertDuration = SystemClock.elapsedRealtime() - convertStart;
                                    convertMillis.addAndGet(convertDuration);
                                } catch (InterruptedException interruptedTask) {
                                    Thread.currentThread().interrupt();
                                    throw new StickerCancelledException();
                                } finally {
                                    if (acquired) convertGate.release();
                                }
                                try {
                                    StickerStore.writeCachedSticker(cacheFile, converted.webp);
                                } catch (java.io.IOException ignored) {
                                    // Cache persistence is best-effort; this generation still gets
                                    // the freshly converted sticker.
                                }
                            }
                            synchronized (pathStats) {
                                long[] stats = pathStats.get(converted.path);
                                if (stats == null) {
                                    stats = new long[2];
                                    pathStats.put(converted.path, stats);
                                }
                                stats[0] += convertDuration;
                                stats[1]++;
                            }
                            cancellation.throwIfCancelled();
                            if (taskFailure.get() != null) return;
                            int packIndex = packForIndex[favoriteIndex];
                            int indexInPack = stickerForIndex[favoriteIndex];
                            long writeStart = SystemClock.elapsedRealtime();
                            String contentHash = StickerUtil.hex(StickerUtil.sha256(converted.webp), 0, 8);
                            String fileName = String.format(Locale.US, "p%02d_s%02d_%s.webp",
                                    packIndex + 1, indexInPack + 1, contentHash);
                            StickerUtil.writeFileFast(new File(stagingDir, fileName), converted.webp);
                            if (indexInPack == 0) {
                                byte[] tray = StickerConverter.makeTray(converted.webp);
                                String trayHash = StickerUtil.hex(StickerUtil.sha256(tray), 0, 8);
                                String trayFile = String.format(Locale.US, "p%02d_tray_%s.png",
                                        packIndex + 1, trayHash);
                                StickerUtil.writeFileFast(new File(stagingDir, trayFile), tray);
                                trayFiles[packIndex] = trayFile;
                            }
                            rowsByIndex[favoriteIndex] = new StickerStore.StickerRow(
                                    fileName, favorite.emoji, favorite.title);
                            writeMillis.addAndGet(SystemClock.elapsedRealtime() - writeStart);
                            int finished = completed.incrementAndGet();
                            postProgress(job, "Preparing sticker " + finished
                                    + " of " + total + "\u2026");
                        } catch (StickerCancelledException ignored) {
                            // User cancel, account change, or a sibling task failure.
                        } catch (Throwable error) {
                            if (taskFailure.compareAndSet(null, error)) {
                                cancellation.cancel();
                            }
                        }
                    }));
                }
                for (Future<?> future : futures) {
                    try {
                        future.get();
                    } catch (InterruptedException interruptedMain) {
                        interrupted = true;
                        cancellation.cancel();
                        break;
                    } catch (CancellationException ignored) {
                        // Cancelled with the rest of the batch.
                    } catch (ExecutionException failedTask) {
                        Throwable cause = failedTask.getCause();
                        if (cause != null) taskFailure.compareAndSet(null, cause);
                        cancellation.cancel();
                    }
                }
            } finally {
                tasks.shutdownNow();
                try {
                    tasks.awaitTermination(5, TimeUnit.SECONDS);
                } catch (InterruptedException interruptedCleanup) {
                    interrupted = true;
                    cancellation.cancel();
                }
                if (interrupted) Thread.currentThread().interrupt();
            }
            Throwable failure = taskFailure.get();
            if (failure != null) {
                if (failure instanceof StickerException) throw (StickerException) failure;
                if (failure instanceof Exception) throw (Exception) failure;
                throw new StickerException("Could not prepare sticker packs.", failure);
            }
            cancellation.throwIfCancelled();

            List<StickerStore.Pack> packs = new ArrayList<>();
            for (int packIndex = 0; packIndex < counts.length; packIndex++) {
                int count = counts[packIndex];
                List<StickerStore.StickerRow> rows = new ArrayList<>(count);
                for (int stickerIndex = 0; stickerIndex < count; stickerIndex++) {
                    StickerStore.StickerRow row = rowsByIndex[packOffsets[packIndex] + stickerIndex];
                    if (row == null) throw new StickerException("Could not prepare sticker packs.");
                    rows.add(row);
                }
                String trayFile = trayFiles[packIndex];
                if (trayFile == null) throw new StickerException("Could not prepare sticker packs.");
                String packId = StickerContract.packId(index.salt, uid, packIndex);
                String packName = StickerContract.PACK_NAME_PREFIX + (packIndex + 1);
                String version = packVersion(packId, packName, trayFile, rows);
                packs.add(new StickerStore.Pack(packId, packName, version, trayFile, true, rows));
            }
            cancellation.throwIfCancelled();
            String beforePublish = StickerAccount.requireUid();
            if (!uid.equals(beforePublish)) {
                throw new StickerFatalException("TikTok account changed. Try again.");
            }
            StickerStore.Generation generation = new StickerStore.Generation(
                    StickerUtil.randomHex(16), accountScope, System.currentTimeMillis(), staging, packs);
            StickerStore.writeManifest(staging, generation);
            StickerStore.validateStaging(staging, generation);
            cancellation.throwIfCancelled();
            beforePublish = StickerAccount.requireUid();
            if (!uid.equals(beforePublish)) {
                throw new StickerFatalException("TikTok account changed. Try again.");
            }
            StickerStore.publish(app, staging, generation);
            published = true;
            StickerStore.pruneCache(cacheDir, activeCacheFiles);
            summaries = StickerStore.summaries(generation);
            long finishedAt = SystemClock.elapsedRealtime();
            StringBuilder pathSummary = new StringBuilder();
            synchronized (pathStats) {
                for (Map.Entry<String, long[]> entry : pathStats.entrySet()) {
                    pathSummary.append(' ').append(entry.getKey()).append('=')
                            .append(entry.getValue()[0]).append("ms/").append(entry.getValue()[1]);
                }
            }
            Log.i(TAG, "Prepared " + total + " stickers in "
                    + (finishedAt - preparationStart) + " ms prep, "
                    + (finishedAt - runStartedAt) + " ms total (sum fetch "
                    + fetchMillis.get() + " ms, convert " + convertMillis.get()
                    + " ms, write " + writeMillis.get() + " ms, cache hits "
                    + cacheHits.get() + " misses " + cacheMisses.get()
                    + " read " + cacheReadMillis.get() + " ms;"
                    + pathSummary + ";" + StickerConverter.drainPhaseSummary() + ")");
        } catch (StickerCancelledException cancelledError) {
            cancelled = true;
        } catch (StickerException error) {
            errorMessage = error.getMessage();
            if (errorMessage == null || errorMessage.trim().isEmpty()) {
                errorMessage = "Could not prepare sticker packs.";
            }
            Log.w(TAG, "Sticker preparation failed: " + ReflectUtil.sanitizeDiagnostic(errorMessage)
                    + (error.getCause() == null ? "" : " (" + error.getCause().getClass().getSimpleName() + ")"));
        } catch (Throwable error) {
            Log.w(TAG, "Sticker preparation failed: " + error.getClass().getSimpleName());
            errorMessage = "Could not prepare sticker packs.";
        } finally {
            if (!published) StickerUtil.deleteRecursively(staging);
            StickerUtil.deleteRecursively(workDir);
            synchronized (LOCK) {
                if (currentJob == job) currentJob = null;
            }
            final String finalError = errorMessage;
            final List<StickerStore.PackSummary> finalSummaries = summaries;
            final boolean wasCancelled = cancelled;
            StickersSubpageActivity page = job.page.get();
            if (page != null) {
                page.runOnUiThread(() -> {
                    if (page.isFinishing() || page.isDestroyed()) return;
                    if (wasCancelled) {
                        page.onPreparationFinished();
                    } else if (finalError != null) {
                        page.onPreparationError(finalError);
                    } else if (finalSummaries != null) {
                        page.onPreparationSuccess(finalSummaries);
                    } else {
                        page.onPreparationFinished();
                    }
                });
            }
        }
    }

    private static void postProgress(Job job, String message) {
        final StickersSubpageActivity page = job.page.get();
        if (page == null) return;
        page.runOnUiThread(() -> {
            if (!page.isFinishing() && !page.isDestroyed()) page.onPreparationProgress(message);
        });
    }

    private static String packVersion(String packId, String packName, String trayFile,
                                      List<StickerStore.StickerRow> rows) {
        StringBuilder builder = new StringBuilder();
        builder.append(packId).append('\n').append(packName).append('\n')
                .append(trayFile).append('\n').append("animated=1\n");
        for (StickerStore.StickerRow row : rows) {
            builder.append(row.fileName).append('\n')
                    .append(row.emoji == null ? "" : row.emoji).append('\n')
                    .append(row.accessibility == null ? "" : row.accessibility).append('\n');
        }
        return StickerUtil.sha256Hex(builder.toString());
    }
}
