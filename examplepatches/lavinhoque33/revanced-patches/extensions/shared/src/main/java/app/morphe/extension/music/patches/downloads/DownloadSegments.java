/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-22.
 */
package app.morphe.extension.music.patches.downloads;

import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;

import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.music.sponsorblock.SponsorBlockSettings;
import app.morphe.extension.music.sponsorblock.objects.SegmentCategory;
import app.morphe.extension.music.sponsorblock.objects.SponsorSegment;
import app.morphe.extension.music.sponsorblock.requests.SBRequester;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/** Download work never waits for SponsorBlock, and playback never queues behind a library scan. */
public final class DownloadSegments {
    private static final SharedPreferences.OnSharedPreferenceChangeListener listener = (preferences, key) -> {
        if (Settings.SAVE_DOWNLOAD_SEGMENTS.key.equals(key) || Settings.SB_ENABLED.key.equals(key)
                || Settings.SB_API_URL.key.equals(key) || changedCategory(key)) {
            // Category preferences rebuild the request list after saving the individual setting.
            Utils.runOnMainThread(DownloadSegments::backfill);
        }
    };

    private static boolean changedCategory(String key) {
        if (key == null || !key.startsWith("sb_") || !enabled()) return false;
        for (var category : SegmentCategory.categoriesWithoutUnsubmitted()) {
            if (category.behaviorSetting.key.equals(key)) return true;
        }
        return false;
    }

    private record Request(String id, String server, String categories) {}

    private static final class Files {
        static final SavedSkipTimes times = new SavedSkipTimes(
                new File(Utils.getContext().getNoBackupFilesDir(), "rvx_download_segments"));
    }

    private static final class Storage {
        static final ConcurrentHashMap<Request, FutureTask<SponsorSegment[]>> requests = new ConcurrentHashMap<>();
        static final Set<String> pending = ConcurrentHashMap.newKeySet();
        static final ExecutorService worker = Executors.newSingleThreadExecutor(task -> {
            Thread thread = new Thread(task, "DownloadSegments");
            thread.setPriority(Thread.MIN_PRIORITY);
            return thread;
        });
        static final CoalescedRunner scan = new CoalescedRunner(worker, DownloadSegments::scan);
    }

    private DownloadSegments() {}

    /** Enabled only when both the Downloads and SponsorBlock patches were installed. */
    public static boolean supported() {
        return false;
    }

    private static boolean enabled() {
        return supported() && Settings.SAVE_DOWNLOAD_SEGMENTS.get() && Settings.SB_ENABLED.get();
    }

    static void install() {
        if (!supported()) return;
        Setting.preferences.preferences.registerOnSharedPreferenceChangeListener(listener);
        backfill();
    }

    static void backfill() {
        if (!enabled()) return;
        SponsorBlockSettings.initialize();
        Storage.scan.request();
    }

    private static boolean retained(String id) {
        return OfflineCopyStore.has(id) || VideoCopyStore.has(id);
    }

    private static void scan() {
        if (!enabled() || !Utils.isNetworkConnected()) return;
        OfflineCopyStore.loadPlaybackData();
        VideoCopyStore.loadPlaybackData();
        // The extended video cut needs its own timestamps, even when the online queue names the song.
        for (String id : VideoCopyStore.pairs().keySet()) onStored(id);
        for (String id : RawAudioStore.copyIds()) onStored(id);
    }

    static void onStored(String id) {
        if (!enabled() || !RawAudioFiles.validId(id) || !Storage.pending.add(id)) return;
        Storage.worker.execute(() -> {
            try {
                String categories = SegmentCategory.sponsorBlockAPIFetchCategories;
                String server = Settings.SB_API_URL.get();
                if (!enabled() || !retained(id) || "[]".equals(categories)
                        || Files.times.fresh(id, server, categories, System.currentTimeMillis())
                        || !Utils.isNetworkConnected()) return;
                fetch(new Request(id, server, categories), true);
                Thread.sleep(300); // Space out bulk requests like the downloaded lyrics worker.
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            } finally {
                Storage.pending.remove(id);
            }
        });
    }

    /** Share a current lookup, but never wait in the scan queue when the playing item needs a request. */
    @Nullable
    private static SponsorSegment[] fetch(Request request, boolean background) {
        var task = Storage.requests.computeIfAbsent(request,
                key -> new FutureTask<>(() -> fetchAndStore(key, background)));
        task.run();
        try {
            return task.get();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException ex) {
            Logger.printDebug(() -> "DownloadSegments: lookup failed for " + request.id(), ex);
        } finally {
            if (task.isDone()) Storage.requests.remove(request, task);
        }
        return null;
    }

    /** Never publish a late reply over a removal, or an error over good offline data. */
    @Nullable
    private static SponsorSegment[] fetchAndStore(Request request, boolean background) {
        String id = request.id();
        var segments = SBRequester.fetchSegments(request.server(), id, request.categories(), background);
        if (segments == null) return null;
        synchronized (Files.times) {
            if (!enabled() || !retained(id) || !request.server().equals(Settings.SB_API_URL.get())
                    || !request.categories().equals(SegmentCategory.sponsorBlockAPIFetchCategories)) return null;
            try {
                Files.times.write(id, request.server(), request.categories(), segments);
                Logger.printDebug(() -> "DownloadSegments: saved " + segments.length + " for " + id);
            } catch (IOException failure) {
                Logger.printDebug(() -> "DownloadSegments: could not save " + id, failure);
            }
        }
        return segments;
    }

    /** No I/O. The queue ID and the ID owning the soundtrack can differ in either direction. */
    public static String timeline(String id) {
        if (!StreamSwap.supported()) return id;
        String audio = PlaybackSourceInspector.activeAudioId(id);
        if (audio == null) audio = StreamSwapSources.audioId(id);
        return audio == null ? id : audio;
    }

    /** The controller owns the current playback request. A cached hit can be used even during reconnect. */
    @Nullable
    public static SponsorSegment[] forPlayback(String id) {
        String server = Settings.SB_API_URL.get();
        String categories = SegmentCategory.sponsorBlockAPIFetchCategories;
        if ("[]".equals(categories)) return new SponsorSegment[0];
        if (!enabled() || !RawAudioFiles.validId(id) || !retained(id)) {
            return Utils.isNetworkConnected() ? SBRequester.fetchSegments(server, id, categories, false) : null;
        }
        SponsorSegment[] saved = Files.times.read(id, server);
        if (saved != null) {
            Logger.printDebug(() -> "DownloadSegments: read " + saved.length + " for " + id);
            onStored(id);
            return saved;
        }
        if (!Utils.isNetworkConnected()) return null;
        return fetch(new Request(id, server, categories), false);
    }

    static void removed(String id) {
        if (!supported() || !RawAudioFiles.validId(id)) return;
        synchronized (Files.times) {
            if (!retained(id)) Files.times.delete(id);
        }
    }

    static void cleanup() {
        if (!supported()) return;
        OfflineCopyStore.loadPlaybackData();
        VideoCopyStore.loadPlaybackData();
        Files.times.retainOnly(DownloadSegments::retained);
    }

    static void clear() {
        if (supported()) Files.times.retainOnly(id -> false);
    }
}
