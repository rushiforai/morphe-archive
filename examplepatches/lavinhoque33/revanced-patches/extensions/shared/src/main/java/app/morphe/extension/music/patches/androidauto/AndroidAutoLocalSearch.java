/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.androidauto;

import android.support.v4.media.MediaBrowserCompat;
import android.support.v4.media.MediaDescriptionCompat;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import app.morphe.extension.music.patches.androidauto.AndroidAutoLocalSearchMatcher.Found;
import app.morphe.extension.music.patches.androidauto.AndroidAutoLocalSearchMatcher.Playlist;
import app.morphe.extension.music.patches.androidauto.AndroidAutoLocalSearchMatcher.Song;
import app.morphe.extension.music.patches.androidauto.AndroidAutoSearchResponseParser.ResultCategory;
import app.morphe.extension.music.patches.downloads.OfflineStreamBrowse;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;

/**
 * Android Auto search over the songs downloaded to this device: the stream copies and the device-file downloads.
 * Its rows are the ones the downloaded playlists already show, so a tap goes through the same play path: stream
 * copies play from their local copy while offline and online keep every online feature, device files play from
 * their file. Reads the disk; for a worker thread.
 */
final class AndroidAutoLocalSearch {
    /** What a row needs besides its title; one of the two cover sources is set. */
    private record Hit(String mediaId, String subtitle, @Nullable String streamCoverId,
                       @Nullable AndroidAutoDownloadsData.Track fileCover) {}

    private AndroidAutoLocalSearch() {}

    /** The matching songs, then the downloaded playlists holding them, as Android Auto rows. Never null. */
    static List<MediaBrowserCompat.MediaItem> search(@Nullable String query) {
        if (query == null || query.trim().isEmpty()) return List.of();

        List<Song<Hit>> songs = new ArrayList<>();
        List<Playlist<Hit>> playlists = new ArrayList<>();
        collectStreamCopies(songs, playlists);
        collectDeviceFiles(songs, playlists);
        Found<Hit> found = AndroidAutoLocalSearchMatcher.search(query, songs, playlists);

        Logger.printDebug(() -> "AA search local songs=" + found.songs().size() + " lists=" + found.playlists().size());
        return items(found);
    }

    /** Only while Android Auto lists the stream copies at all: the same switch as its playlists. */
    private static void collectStreamCopies(List<Song<Hit>> songs, List<Playlist<Hit>> playlists) {
        if (!AndroidAutoDownloadsFolder.streamEnabled()) return;

        String account = AndroidAutoPlaylistFolder.account();
        Map<String, String> aliases = OfflineStreamBrowse.aliases();
        var rows = AndroidAutoPlaylists.merge(AndroidAutoPlaylistFolder.snapshot(),
                AndroidAutoPlaylistFolder.sources(), false);
        for (AndroidAutoPlaylists.Row row : rows) {
            if (row.source() == null) continue;

            String listId = row.entry().id();
            String listMediaId = AndroidAutoPlaylistChildren.listId(account, listId);
            playlists.add(new Playlist<>(listMediaId, new Hit(listMediaId, "", row.source().coverVideoId(), null),
                    listTitle(row)));
            List<OfflineStreamBrowse.Track> tracks = OfflineStreamBrowse.tracksOf(row.source().id());
            for (int index = 0; index < tracks.size(); index++) {
                OfflineStreamBrowse.Track track = tracks.get(index);
                // Only copies that play: a song without its copy is listed in its playlist but cannot be played.
                if (!track.ready() || track.title().isEmpty() || track.title().equals(track.videoId())) continue;

                String mediaId = trackMediaId(account, listId, track.videoId(), index);
                if (mediaId == null) continue;

                String coverId = aliases.getOrDefault(track.videoId(), track.videoId());
                songs.add(new Song<>(new Hit(mediaId, track.artist(), coverId, null), listMediaId, track.title(),
                        track.artist()));
            }
        }
    }

    /** The same title the downloaded playlists list shows for this row. */
    private static String listTitle(AndroidAutoPlaylists.Row row) {
        if (AndroidAutoPlaylists.SONGS.equals(row.entry().id())) {
            return AndroidAutoPlaylistFolder.text("downloaded_songs");
        }

        String title = row.entry().title();
        return title.isEmpty() ? ResourceUtils.getString("morphe_music_offline_library_untitled") : title;
    }

    @Nullable
    private static String trackMediaId(String account, String listId, String videoId, int index) {
        try {
            return AndroidAutoPlaylistChildren.trackId(account, listId, videoId, index);
        } catch (IllegalArgumentException ex) {
            Logger.printDebug(() -> "AA search skips a song with an unusable id: " + videoId);
            return null;
        }
    }

    private static void collectDeviceFiles(List<Song<Hit>> songs, List<Playlist<Hit>> playlists) {
        for (AndroidAutoDownloadsData.Playlist playlist : AndroidAutoDownloadsFolder.readPlaylists()) {
            String listMediaId = AndroidAutoDownloadsData.playlistId(playlist.id());
            playlists.add(new Playlist<>(listMediaId, new Hit(listMediaId, playlist.tracks().size() + " "
                    + ResourceUtils.getString("morphe_music_android_auto_downloaded_playlists_tracks"), null,
                    AndroidAutoDownloadsArtworkData.coverTrack(playlist)), playlist.title()));
            int count = playlist.tracks().size();
            for (int index = 0; index < count; index++) {
                AndroidAutoDownloadsData.Track track = playlist.tracks().get(index);
                String subtitle = track.album().isEmpty() ? track.artist() : track.artist() + " · " + track.album();
                songs.add(new Song<>(new Hit(AndroidAutoDownloadsData.playId(playlist.id(), index, count), subtitle,
                        null, track), listMediaId, track.title(), track.artist()));
            }
        }
    }

    private static List<MediaBrowserCompat.MediaItem> items(Found<Hit> found) {
        AndroidAutoPatch.PreparedItems items = new AndroidAutoPatch.PreparedItems();
        var artwork = new AndroidAutoDownloadsArtwork.Batch();
        String songsHeading = ResourceUtils.getString(ResultCategory.SONGS.titleResource);
        for (Song<Hit> song : found.songs()) {
            items.add(description(items, artwork, song.handle(), song.title(), true, songsHeading), true);
        }
        String playlistsHeading = ResourceUtils.getString(ResultCategory.PLAYLISTS.titleResource);
        for (Playlist<Hit> playlist : found.playlists()) {
            items.add(description(items, artwork, playlist.handle(), playlist.title(), false, playlistsHeading), false);
        }
        artwork.finish(items.size());
        return items;
    }

    private static MediaDescriptionCompat description(AndroidAutoPatch.PreparedItems items,
            AndroidAutoDownloadsArtwork.Batch artwork, Hit hit, String title, boolean playable, String heading) {
        var extras = items.extras(playable, heading);
        return hit.fileCover() != null
                ? artwork.description(hit.mediaId(), title, hit.subtitle(), extras, hit.fileCover())
                : artwork.streamDescription(hit.mediaId(), title, hit.subtitle(), extras, hit.streamCoverId());
    }
}
