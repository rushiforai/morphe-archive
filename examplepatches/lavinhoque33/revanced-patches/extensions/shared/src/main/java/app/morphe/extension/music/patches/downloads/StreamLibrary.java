/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import static app.morphe.extension.shared.utils.StringRef.str;

import java.io.File;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.morphe.extension.music.patches.downloads.OfflineLibraryLogic.SourceRow;
import app.morphe.extension.shared.utils.StringRef;
import app.morphe.extension.shared.utils.Utils;

/** One disk snapshot per Library query. Shared media counts once per source, not per song occurrence. */
final class StreamLibrary {
    static final String PREFIX = "↓ ";
    private final Map<String, Long> audio = new HashMap<>();
    private final Map<String, Long> videos = new HashMap<>();
    private final Map<String, Long> sizes = new HashMap<>();
    private final Map<String, Long> dates = new HashMap<>();
    private final Map<String, Long> recent = new HashMap<>();
    private final Map<String, List<String>> lists;
    private long art;
    private long metadata;
    private long media;

    StreamLibrary() {
        lists = OfflineCopyStore.copyTrackLists();
        Map<String, String> pairs = VideoCopyStore.pairs();
        File base = Utils.getContext().getFilesDir();
        for (String name : List.of("rvx_raw", "rvx_video", "rvx_offline")) {
            File[] files = new File(base, name).listFiles();
            if (files == null) continue;
            for (File file : files) {
                String path = file.getName();
                int dot = path.indexOf('.');
                if (dot <= 0 || dot == path.length() - 1 || path.endsWith(".part") || !file.isFile()) continue;
                long bytes = file.length();
                String id = path.substring(0, dot);
                String suffix = path.substring(dot + 1);
                if (suffix.equals("thumb")) art += bytes;
                else if (suffix.equals("video") || suffix.equals("audio") || Character.isDigit(suffix.charAt(0))) {
                    media += bytes;
                } else metadata += bytes;
                if (name.equals("rvx_video")) videos.merge(pairs.getOrDefault(id, id), bytes, Long::sum);
                else audio.merge(id, bytes, Long::sum);
            }
        }
        for (var source : OfflineCopyStore.sources()) {
            String id = source.id();
            dates.put(id, source.updatedAt());
            long size = 0;
            long played = 0;
            for (String key : new HashSet<>(lists.getOrDefault(id, List.of()))) {
                size += audio.getOrDefault(key, 0L) + videos.getOrDefault(key, 0L);
                played = Math.max(played, StreamTransfers.played.getOrDefault(key, 0L));
            }
            sizes.put(id, size);
            recent.put(id, played);
        }
    }

    static String mb(long bytes) { return StreamDownloads.megabytes(bytes, Locale.getDefault()) + " MB"; }

    String summary(StreamDownloads.Summary summary) {
        return str("morphe_music_transfer_breakdown", mb(summary.bytes()), mb(summary.videoBytes()),
                mb(art), mb(metadata));
    }

    String shelf(String title) {
        int active = StreamTransfers.active().size();
        return title + " · " + mb(media + art + metadata)
                + (active > 0 ? " · " + str("morphe_music_transfer_active", active) : "");
    }

    void sort(List<SourceRow> rows) {
        Comparator<SourceRow> order = switch (StreamTransfers.options().getInt("sort", 0)) {
            case 1 -> Comparator.comparing(SourceRow::title, String.CASE_INSENSITIVE_ORDER);
            case 2 -> descending(sizes);
            case 3 -> descending(recent);
            default -> descending(dates);
        };
        rows.sort(order);
    }

    private static Comparator<SourceRow> descending(Map<String, Long> values) {
        return Comparator.comparingLong((SourceRow row) -> values.getOrDefault(row.sourceId(), 0L)).reversed();
    }

    String subtitle(SourceRow row, String count) {
        String id = row.sourceId();
        if (OfflineReplay.SONGS.equals(id)) return count;
        if (OfflineReplay.MIXES.equals(id)) return str("morphe_music_mixes_row_summary");
        var job = StreamTransfers.list(id);
        if (job != null) return PREFIX + job.detail();

        List<String> tracks = lists.getOrDefault(id, List.of());
        int available = PlaylistPage.availableCount(tracks);
        boolean pending = row.availableCount() < available || DownloadedMarkers.hasPendingDownload(id);
        String summary = PlaylistText.libraryCount(row.availableCount(), available, tracks.size(), pending,
                count, StringRef::str);
        if (pending) {
            String action = str(PlaylistPause.isPaused(id) ? "morphe_music_playlist_paused"
                    : "morphe_music_downloads_resume");
            return PREFIX + action + " · " + summary;
        }
        return summary + " · " + mb(sizes.getOrDefault(id, 0L));
    }

    String details(OfflineSourceStore.Source source) {
        String id = source.id();
        var removal = CopyOwnership.removing(id, lists, RawAudioStore.individualIds(), RawAudioStore.copyIds());
        long free = 0;
        for (String copy : removal.deleteCopies()) free += audio.getOrDefault(copy, 0L) + videos.getOrDefault(copy, 0L);
        for (String copy : removal.deleteVideos()) free += videos.getOrDefault(copy, 0L);
        int missing = 0;
        int metadataMissing = 0;
        int ready = 0;
        int unavailable = 0;
        for (String copy : lists.getOrDefault(id, List.of())) {
            if (!PlaylistPage.isAvailable(copy)) {
                unavailable++;
                continue;
            }
            if (RawAudioStore.find(copy) == null) missing++;
            else if (!OfflineCopyStore.has(copy)) metadataMissing++;
            else ready++;
        }
        var prefs = StreamTransfers.options();
        long time = prefs.getLong("sync:" + id, source.updatedAt());
        String date = java.text.DateFormat.getDateTimeInstance().format(new java.util.Date(time));
        return str("morphe_music_transfer_details", mb(sizes.getOrDefault(id, 0L)), mb(free), ready, missing,
                metadataMissing, unavailable, prefs.getInt("videos:" + id, 0), date);
    }
}
