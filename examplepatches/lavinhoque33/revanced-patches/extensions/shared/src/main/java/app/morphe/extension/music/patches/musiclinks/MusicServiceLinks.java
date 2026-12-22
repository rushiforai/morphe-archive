/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6548
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.music.patches.musiclinks;

import static app.morphe.extension.music.patches.misc.AutoSongVersionPatch.PLAYER_URL;
import static app.morphe.extension.music.patches.misc.EnableAudioVideoSwitchPatch.AUDIO_TYPE;
import static app.morphe.extension.music.patches.misc.EnableAudioVideoSwitchPatch.VIDEO_TYPE;

import android.net.Uri;

import androidx.annotation.Nullable;

import org.json.JSONObject;

import java.util.Locale;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.music.patches.misc.AutoSongVersionPatch;
import app.morphe.extension.shared.requests.Requester;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * Finds the link of a YouTube Music song on another music service. Spotify, Deezer and Apple Music
 * links open the song, or a search of it if none is found. TIDAL links always open a search, as
 * finding the song itself needs an account.
 */
final class MusicServiceLinks {

    enum Service {
        SPOTIFY("Spotify"),
        APPLE_MUSIC("Apple Music"),
        DEEZER("Deezer"),
        TIDAL("TIDAL");

        final String displayName;

        Service(String displayName) {
            this.displayName = displayName;
        }
    }

    /** A YouTube Music, YouTube or youtu.be link of a video. */
    private static final Pattern VIDEO_LINK = Pattern.compile(
            "https?://(?:(?:music|www|m)\\.)?(?:youtube\\.com/watch\\?(?:\\S*&)?v=|youtu\\.be/)([\\w-]{11})");

    /** Words of a music video title that are not the song title, such as "(Official Music Video)". */
    private static final Pattern VIDEO_TITLE_EXTRA = Pattern.compile(
            "\\s*[(\\[][^)\\]]*\\b(?:official|video|audio|lyrics?|visuali[sz]er|clip)\\b[^)\\]]*[)\\]]",
            Pattern.CASE_INSENSITIVE);

    private static final String DEFAULT_COUNTRY = "us";

    /**
     * A service that cannot be reached is retried for each of its addresses, which takes much longer
     * than the timeouts of one connection. The search link is copied instead after this long.
     */
    private static final long FIND_SONG_TIMEOUT_MILLISECONDS = 8_000;

    private record Song(String title, String artist) {
    }

    private MusicServiceLinks() {
    }

    /**
     * @return ID of the video of the first YouTube Music or YouTube link in the text, or null if
     *         there is none.
     */
    @Nullable
    static String findVideoId(@Nullable CharSequence text) {
        if (text == null) return null;

        Matcher video = VIDEO_LINK.matcher(text);
        return video.find() ? video.group(1) : null;
    }

    /**
     * @return The song title of a music video title, such as without "(Official Music Video)".
     */
    static String songTitle(String videoTitle) {
        return VIDEO_TITLE_EXTRA.matcher(videoTitle).replaceAll("").trim();
    }

    /**
     * @return Link of the song on the service, or null if the video is not a song or a music video,
     *         such as a podcast episode.
     */
    @Nullable
    static String findLink(Service service, String videoId) throws Exception {
        Song song = readSong(videoId);
        if (song == null) return null;

        Future<String> lookup = Utils.submitOnBackgroundThread(() -> findSong(service, song));
        try {
            String link = lookup.get(FIND_SONG_TIMEOUT_MILLISECONDS, TimeUnit.MILLISECONDS);
            if (link != null) return link;
        } catch (Exception ex) {
            // The service can be unavailable, and the search link needs no request.
            lookup.cancel(true);
            Logger.printInfo(() -> "Could not find " + song + " on " + service.displayName, ex);
        }

        return searchLink(service, song.title(), song.artist(), getCountry());
    }

    /**
     * @return Link of the song itself, or null if it is not found.
     */
    @Nullable
    private static String findSong(Service service, Song song) throws Exception {
        return switch (service) {
            case SPOTIFY -> SpotifyLinks.findSong(song.title(), song.artist());
            case APPLE_MUSIC -> AppleMusicLinks.findSong(song.title(), song.artist(), getCountry());
            case DEEZER -> DeezerLinks.findSong(song.title(), song.artist());
            case TIDAL -> null;
        };
    }

    /**
     * @param country Country of the Apple Music store, such as "fr".
     * @return Link that searches the song on the service.
     */
    static String searchLink(Service service, String title, String artist, String country) {
        String query = Uri.encode(MusicLinks.query(title, artist));

        return switch (service) {
            // The mobile website of Spotify only searches the segment after "results", while the
            // desktop one searches "results". Links shared from a phone are mostly opened on one.
            case SPOTIFY -> "https://open.spotify.com/search/results/" + query;
            case APPLE_MUSIC -> "https://music.apple.com/" + country + "/search?term=" + query;
            case DEEZER -> "https://www.deezer.com/search/" + query;
            case TIDAL -> "https://tidal.com/search?q=" + query;
        };
    }

    /**
     * @return Country of the Apple Music store. Regions such as "419" (Latin America) have none.
     */
    private static String getCountry() {
        String country = Requester.getAppLocale().getCountry().toLowerCase(Locale.ROOT);

        return country.length() == 2 ? country : DEFAULT_COUNTRY;
    }

    @Nullable
    private static Song readSong(String videoId) throws Exception {
        JSONObject details = AutoSongVersionPatch.requestWebRemix(PLAYER_URL, new JSONObject().put("videoId", videoId))
                .getJSONObject("videoDetails");
        String type = details.optString("musicVideoType");
        if (!type.equals(AUDIO_TYPE) && !type.equals(VIDEO_TYPE)) return null;

        return new Song(songTitle(details.getString("title")), details.getString("author"));
    }
}
