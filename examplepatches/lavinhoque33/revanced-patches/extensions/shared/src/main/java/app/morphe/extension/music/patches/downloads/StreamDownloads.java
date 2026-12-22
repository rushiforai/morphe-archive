/*
 * Modified by lavin33, 2026-12-04.
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-11-28.
 * Modified by lavinhoque33, 2026-11-26.
 * Modified by lavinhoque33, 2026-11-19.
 * Modified by lavinhoque33, 2026-11-17.
 * Modified by lavinhoque33, 2026-11-12.
 * Written by lavinhoque33, 2026-11-07.
 * Modified by lavinhoque33, 2026-11-10
 */
package app.morphe.extension.music.patches.downloads;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * Management of the private stream copies of Play downloads locally. They are invisible in Device files and the
 * library, so the settings page needs its own way to see what they take and to delete them. Both calls do disk
 * work and must be made off the main thread.
 */
public final class StreamDownloads {
    /**
     * How many stream copies exist and how many bytes of audio they hold, and how many of them also have a video
     * copy and the bytes of those.
     */
    public record Summary(int count, long bytes, int videos, long videoBytes) {
        public long totalBytes() {
            return bytes + videoBytes;
        }
    }

    /** How many of the stream copies have stored data, so can play with no network, out of all of them. */
    public record Readiness(int ready, int total) {}

    /** What the Delete all row offers, by what is saved and what Stream work still runs or waits to resume. */
    public enum DeleteAll {
        /** Nothing is saved and no Stream download runs or waits. */
        NOTHING,
        /** Delete the saved copies. Stream downloads that run or wait are canceled with them. */
        DELETE,
        /** Nothing is saved yet, but a Stream download runs or waits to resume: cancel it. */
        CANCEL
    }

    private StreamDownloads() {}

    /** Whether playback has a private audio/alias or playlist video copy. A worker thread only. */
    public static boolean hasStreamCopy(String videoId) throws Exception {
        return VideoCopyStore.find(videoId) != null || RawAudioStore.find(videoId) != null;
    }

    /**
     * The id of the stream copy that plays for the video: the video's own, or the song's when the video is its
     * music video. Null when the video has no copy. A worker thread only.
     */
    @Nullable
    public static String copyIdOf(String videoId) {
        if (!StreamSwap.supported()) return null;

        OfflineCopyStore.loadPlaybackData();
        VideoCopyStore.loadPlaybackData();
        String songId = VideoCopyStore.songOf(videoId);
        String copyId = OfflineReplay.canonicalCopyId(songId == null ? videoId : songId);
        return OfflineCopyStore.has(copyId) ? copyId : null;
    }

    public static Summary summary() {
        RawAudioFiles.Stats stats = RawAudioStore.stats();
        VideoCopyFiles.Stats videos = VideoCopyStore.stats();
        return new Summary(stats.count(), stats.bytes(), videos.count(), videos.bytes());
    }

    /**
     * Whether Stream downloads run or wait to resume: a playlist download that runs or was interrupted and is
     * pending, or a song being saved. It may have saved no copy yet. Reads preferences: off the main thread.
     */
    public static boolean hasStreamWork() {
        return PlaylistDownloads.anyStreamRunning() || !StreamTransfers.singles().getAll().isEmpty()
                || !DownloadedMarkers.pendingPlaylistIds().isEmpty();
    }

    /** What Delete all offers: the saved copies, or else the Stream work that has saved none yet. */
    public static DeleteAll deleteAllOf(Summary summary, boolean streamWork) {
        if (summary.count() > 0) return DeleteAll.DELETE;

        return streamWork ? DeleteAll.CANCEL : DeleteAll.NOTHING;
    }

    /** Turns a string key and its format arguments into text: {@code StringRef::str} in the app. */
    public interface Words {
        String text(String key, Object... args);
    }

    /** The string that sums the stream downloads up. Its first argument is {@link #savedText}. */
    static String summaryKey(Summary summary, DeleteAll offer) {
        if (offer == DeleteAll.CANCEL) return "morphe_music_stream_downloads_pending_summary";
        if (summary.count() == 0) return "morphe_music_stream_downloads_none";
        return "morphe_music_stream_downloads_summary";
    }

    /** The title of the question that asks whether to delete the copies or to cancel the pending work. */
    public static String confirmTitleKey(DeleteAll offer) {
        return offer == DeleteAll.CANCEL ? "morphe_music_stream_downloads_cancel_title"
                : "morphe_music_stream_downloads_delete_title";
    }

    /** The string that asks whether to delete the copies or to cancel the pending work. */
    static String confirmMessageKey(DeleteAll offer) {
        return offer == DeleteAll.CANCEL ? "morphe_music_stream_downloads_cancel_message"
                : "morphe_music_stream_downloads_delete_message";
    }

    /** The message that says it is done. Its first argument is {@link #copiesText}. */
    static String doneKey(DeleteAll offer) {
        return offer == DeleteAll.CANCEL ? "morphe_music_stream_downloads_canceled"
                : "morphe_music_stream_downloads_deleted";
    }

    /** How many songs, as words: exactly one is singular. */
    static String songsKey(int count) {
        return count == 1 ? "morphe_music_stream_downloads_count_song_one"
                : "morphe_music_stream_downloads_count_songs";
    }

    /** How many stream downloads, as words: exactly one is singular. */
    static String copiesKey(int count) {
        return count == 1 ? "morphe_music_stream_downloads_count_copy_one"
                : "morphe_music_stream_downloads_count_copies";
    }

    /** How many videos, as words: exactly one is singular. */
    static String videosKey(int count) {
        return count == 1 ? "morphe_music_stream_downloads_count_video_one"
                : "morphe_music_stream_downloads_count_videos";
    }

    /** The number of stream downloads as words, such as "1 stream download" or "12 stream downloads". */
    static String copiesText(int count, Words words) {
        return words.text(copiesKey(count), count);
    }

    /** The number of songs as words, such as "1 song" or "12 songs". */
    static String songsText(int count, Words words) {
        return words.text(songsKey(count), count);
    }

    /** The number of videos as words, such as "1 video" or "12 videos". */
    static String videosText(int count, Words words) {
        return words.text(videosKey(count), count);
    }

    /**
     * What is saved as words: the songs, and the videos as well when there are some, such as "10 songs and
     * 1 video". {@code asCopies} names the first count "stream downloads" instead of "songs".
     */
    static String savedText(Summary summary, boolean asCopies, Words words) {
        String first = asCopies ? copiesText(summary.count(), words) : songsText(summary.count(), words);
        if (summary.videos() == 0) return first;

        return words.text("morphe_music_stream_downloads_count_and", first, videosText(summary.videos(), words));
    }

    /** How many songs can play with no network, such as "Offline ready: 3 of 12 songs" ({@code total} above 0). */
    public static String readinessText(Readiness readiness, Words words) {
        return words.text("morphe_music_open_downloads_ready", readiness.ready(),
                songsText(readiness.total(), words));
    }

    /** The summary row: what is saved and what it takes, or what is pending. */
    public static String summaryText(Summary summary, DeleteAll offer, Words words, Locale locale) {
        String key = summaryKey(summary, offer);
        if (summary.count() == 0) return words.text(key);

        return words.text(key, savedText(summary, false, words), megabytes(summary.totalBytes(), locale));
    }

    /** The question that asks whether to delete the copies or to cancel the pending work. */
    public static String confirmMessage(Summary summary, DeleteAll offer, Words words, Locale locale) {
        String key = confirmMessageKey(offer);
        if (offer == DeleteAll.CANCEL) return words.text(key);

        return words.text(key, savedText(summary, true, words), megabytes(summary.totalBytes(), locale));
    }

    /** The toast that says the copies were deleted or the pending work canceled. */
    public static String doneText(DeleteAll offer, int deleted, Words words) {
        String key = doneKey(offer);
        if (offer == DeleteAll.CANCEL) return words.text(key);

        return words.text(key, copiesText(deleted, words));
    }

    /** Megabytes with one decimal, as the summary and the delete question show them. */
    public static String megabytes(long bytes, Locale locale) {
        return String.format(locale, "%.1f", bytes / (1024.0 * 1024.0));
    }

    public static Readiness readiness() {
        return OfflineCopyStore.readiness();
    }

    private static final List<WeakReference<Runnable>> copyListeners = new CopyOnWriteArrayList<>();
    private static final CoalescedRunner copyChanges = new CoalescedRunner(Utils::runOnMainThread, () -> {
        for (WeakReference<Runnable> reference : copyListeners) {
            Runnable listener = reference.get();
            if (listener == null) copyListeners.remove(reference);
            else listener.run();
        }
    });

    public static void addCopyListener(Runnable listener) {
        copyListeners.add(new WeakReference<>(listener));
    }

    public static void removeCopyListener(Runnable listener) {
        copyListeners.removeIf(reference -> reference.get() == listener);
    }

    /** Tells visible settings rows about committed copy changes, on the main thread. */
    static void readinessChanged() {
        if (!copyListeners.isEmpty()) copyChanges.request();
    }

    /**
     * Deletes the stream copy of one song with everything stored with it (its video copy, its stored data), as the
     * song menu's Remove download does. A playlist or album that lists the song keeps its record and loses a copy.
     * Off the main thread.
     */
    public static void remove(String videoId) {
        List<String> affected = new ArrayList<>();
        synchronized (PlaylistSync.MUTATION) {
            PlaylistSync.cancel();
            for (var source : OfflineCopyStore.copyTrackLists().entrySet()) {
                if (!source.getValue().contains(videoId)) continue;
                String sourceId = source.getKey();
                affected.add(sourceId);
                PlaylistDownloads.onSourceRemoved(sourceId);
                if (DownloadedMarkers.hasPendingDownload(sourceId)) {
                    try {
                        DownloadedMarkers.onPlaylistCompleted(sourceId);
                    } catch (java.io.IOException failure) {
                        Logger.printException(() -> "Could not cancel the pending download of " + sourceId, failure);
                    }
                }
            }
            StreamTransfers.played.remove(videoId);
            MixHistory.forget(videoId);
            RawAudioStore.delete(videoId);
            readinessChanged();
        }
        affected.forEach(OfflineReplay::refreshSavedSource);
    }

    /**
     * Removes a downloaded playlist or album: deletes the copies of its songs that no other downloaded list lists
     * and that were not downloaded on their own (see {@link CopyOwnership}), and forgets the list. Off the main
     * thread.
     *
     * @return How many songs lost their copy.
     */
    public static int removeSource(String sourceId) {
        synchronized (PlaylistSync.MUTATION) {
            PlaylistDownloads.onSourceRemoved(sourceId);
            PlaylistSync.cancel();
            Map<String, List<String>> sources = OfflineCopyStore.copyTrackLists();
            CopyOwnership.Removal removal = CopyOwnership.removing(sourceId, sources, RawAudioStore.individualIds(),
                    RawAudioStore.copyIds());
            for (String videoId : removal.deleteVideos()) VideoCopyStore.deleteForSong(videoId);
            for (String videoId : removal.deleteCopies()) RawAudioStore.delete(videoId);

            StreamTransfers.options().edit().remove("videos:" + sourceId).remove("sync:" + sourceId)
                    .remove("replace:" + sourceId).apply();
            OfflineCopyStore.removeSource(sourceId);
            DownloadedMarkers.onSourceRemoved(sourceId);
            readinessChanged();
            return removal.deleteCopies().size();
        }
    }

    /**
     * Deletes every stream copy and cancels its active or pending transfers. Device files are untouched.
     *
     * @return How many copies were deleted.
     */
    public static int deleteAll() {
        synchronized (PlaylistSync.MUTATION) {
            PlaylistSync.cancel();
            PlaylistDownloads.cancelStreamRuns();
            LocalDownloadManager.cancelStreamDownloads();
            StreamTransfers.clear();
            var preferences = StreamTransfers.options();
            var edit = preferences.edit();
            for (String key : preferences.getAll().keySet()) if (key.contains(":")) edit.remove(key);
            edit.apply();
            DownloadedMarkers.forgetStreamSources();
            int removed = RawAudioStore.clearAll();
            readinessChanged();
            return removed;
        }
    }
}
