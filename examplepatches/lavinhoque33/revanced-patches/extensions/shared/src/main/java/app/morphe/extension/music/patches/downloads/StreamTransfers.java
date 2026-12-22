/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BooleanSupplier;

import app.morphe.extension.shared.utils.OfflineProgress;
import app.morphe.extension.shared.utils.Utils;

/** Only unfinished individual requests are durable here. Playlists always use PlaylistPause and the source store. */
final class StreamTransfers {
    private static final Map<String, Job> jobs = new ConcurrentHashMap<>();
    private static final ThreadLocal<Job> current = new ThreadLocal<>();
    private static final Object slots = new Object();
    private static int running;
    static final StreamBudget budget = new StreamBudget();
    static volatile int limit;
    static volatile int parallel = 2;
    static volatile boolean wifi;
    private static boolean initialized;
    private static volatile boolean pending;

    // Session only: sorting a shelf must not create a private playback history on disk.
    static final Map<String, Long> played = new ConcurrentHashMap<>();
    static boolean hasSingles() { return pending; }
    static final String PREFIX = "playlist:";

    private StreamTransfers() {}

    static SharedPreferences options() {
        return Utils.getContext().getSharedPreferences("rvx_stream_controls", Context.MODE_PRIVATE);
    }

    static SharedPreferences singles() {
        return Utils.getContext().getSharedPreferences("rvx_stream_queue", Context.MODE_PRIVATE);
    }

    static synchronized void load() {
        if (initialized) return;
        pending = !singles().getAll().isEmpty();
        limit = options().getInt("limit", 0);
        parallel = options().getInt("parallel", 2);
        wifi = options().getBoolean("wifi", false);
        app.morphe.extension.music.shared.VideoInformation.addVideoIdListener(id -> {
            var registry = DownloadedMarkers.loadedRegistry();
            if (registry != null && registry.isDownloaded(id)) {
                played.put(registry.canonicalId(id), System.currentTimeMillis());
            }
        });
        MixHistory.listen();
        initialized = true;
    }

    static void restore() {
        load();
        if (!LocalDownloadManager.downloadMode().streamCopy()) return;
        for (var entry : singles().getAll().entrySet()) {
            String id = entry.getKey();
            if (jobs.containsKey(id)) continue;
            String value = entry.getValue().toString();
            if ((value.startsWith("Q") || value.startsWith("q")) && DownloadNetwork.eligibleWifi() != null) {
                LocalDownloadManager.resumeSingle(id, true);
            } else {
                PlaylistPause.showPaused(Utils.getContext(), id, value.substring(1));
            }
        }
    }

    static Job register(DownloadKeepAlive.Hold hold, boolean single, boolean replace) {
        load();
        Job job = new Job(hold, single);
        if (jobs.putIfAbsent(hold.key(), job) != null) return null;
        job.replace = replace;
        if (single) job.persist("Q");
        Utils.runOnMainThread(job::tick);
        DownloadedMarkers.onPlaylistActivityChanged();
        return job;
    }

    static Job current() { return current.get(); }
    static boolean replacing() {
        Job task = current.get();
        return task != null && task.replace;
    }
    static Job single(String id) { return jobs.get(id); }
    static Job list(String id) { return jobs.get(PREFIX + id); }
    static ArrayList<Job> active() { return new ArrayList<>(jobs.values()); }

    static Job track(String id) {
        Job single = jobs.get(id);
        if (single != null) return single;
        for (Job job : jobs.values()) if (id.equals(job.track)) return job;
        return null;
    }

    static boolean busy() { return !jobs.isEmpty(); }

    static void pause(String id) {
        synchronized (PlaylistSync.MUTATION) {
            Job job = single(id);
            if (job == null || job.stopped || job.finished) return;
            job.persist("P");
            job.stopped = true;
            DownloadNetwork.wakeWaiters();
            PlaylistPause.showPaused(Utils.getContext(), id, job.title());
        }
    }

    static void cancel(String id) {
        synchronized (PlaylistSync.MUTATION) {
            Job job = single(id);
            if (job != null) job.stopped = true;
            singles().edit().remove(id).commit();
            pending = !singles().getAll().isEmpty();
            PlaylistPause.dismiss(id);
            clearFiles(id);
            DownloadNetwork.wakeWaiters();
        }
        DownloadedMarkers.onPlaylistActivityChanged();
    }

    static void clear() {
        played.clear();
        for (String id : singles().getAll().keySet()) cancel(id);
    }

    private static File directory(String id) {
        return new File(Utils.getContext().getFilesDir(), "rvx_pending/" + id);
    }

    private static void clearFiles(String id) {
        File directory = directory(id);
        File[] files = directory.listFiles();
        if (files != null) for (File file : files) file.delete();
        directory.delete();
    }

    static final class Job implements AutoCloseable {
        final DownloadKeepAlive.Hold hold;
        final boolean single;
        final String id;
        volatile String track;
        volatile String stats = "";
        boolean replace;
        java.util.Set<String> replaceAudio = java.util.Set.of();
        java.util.Set<String> replaceVideo = java.util.Set.of();
        volatile boolean stopped;
        volatile boolean finished;
        volatile boolean queued = true;
        volatile boolean waiting;
        volatile int percent;
        volatile String stage = "";
        private final OfflineProgress meter = new OfflineProgress();
        private volatile AtomicLong bytes;
        private volatile long length;
        private boolean acquired;

        Job(DownloadKeepAlive.Hold hold, boolean single) {
            this.hold = hold;
            this.single = single;
            id = single ? hold.key() : hold.key().substring(PREFIX.length());
        }

        String title() { return hold.title() == null ? id : hold.title(); }

        void persist(String state) {
            pending = true;
            singles().edit().putString(id, (replace ? state.toLowerCase(java.util.Locale.ROOT) : state)
                    + title()).apply();
        }

        void start(BooleanSupplier cancelled) throws InterruptedException, IOException {
            current.set(this);
            synchronized (slots) {
                while (running >= parallel && !cancelled.getAsBoolean() && !stopped) slots.wait(200);
                if (stopped || cancelled.getAsBoolean()) throw new IOException("Transfer stopped");
                acquired = true;
                running++;
                queued = false;
            }
        }

        File partial(String copyId, int itag, long size, long modified) throws IOException {
            File dir = directory(id);
            if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("Cannot create download directory");
            File data = new File(dir, copyId + "-" + itag + "-" + size + "-" + modified + ".part");
            if (data.createNewFile()) new File(data.getPath() + ".ranges").delete();
            return data;
        }

        void begin(String videoId, AtomicLong counter, long total) {
            if (single) synchronized (PlaylistSync.MUTATION) {
                if (!stopped) persist("Q");
            }
            track = videoId;
            stats = "";
            length = total;
            meter.reset(counter.get(), System.nanoTime());
            bytes = counter;
            DownloadedMarkers.onPlaylistActivityChanged();
        }

        void end() {
            bytes = null;
            stats = "";
            track = null;
            DownloadedMarkers.onPlaylistActivityChanged();
        }

        String detail() {
            if (queued) return str("morphe_music_transfer_queued");
            if (waiting) return str("morphe_music_downloads_waiting_for_connection");
            if (stats.isEmpty()) return stage.isEmpty() ? str("morphe_music_downloads_starting") : stage;
            return single || stage.isEmpty() ? stats : stage + " · " + stats;
        }

        private void tick() {
            if (jobs.get(hold.key()) != this || stopped || finished) return;
            AtomicLong counter = bytes;
            if (counter != null && !waiting) {
                long done = counter.get();
                long total = length;
                meter.sample(done, System.nanoTime());
                int value = total <= 0 ? -1 : (int) Math.min(99, done * 100 / total);
                stats = meter.text(done, total, value, "ETA");
                if (single) percent = value;
                hold.display(title(), percent, detail());
            } else if (queued) hold.display(title(), -1, detail());
            StreamIndicators.refresh(this);
            Utils.runOnMainThreadDelayed(this::tick, 1000);
        }

        @Override public void close() {
            current.remove();
            if (acquired) synchronized (slots) {
                running--;
                slots.notifyAll();
            }
            synchronized (PlaylistSync.MUTATION) {
                if (single && finished) {
                    singles().edit().remove(id).apply();
                    pending = !singles().getAll().isEmpty();
                    clearFiles(id);
                    PlaylistPause.dismiss(id);
                } else if (single && !stopped) persist("F");
                else if (single && !singles().contains(id)) clearFiles(id);
                jobs.remove(hold.key(), this);
            }
            DownloadedMarkers.onPlaylistActivityChanged();
            StreamDownloads.readinessChanged();
        }
    }
}
