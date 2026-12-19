/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.music.patches.misc;

import static app.morphe.extension.music.patches.misc.AutoSongVersionPatch.requestWebRemix;
import static app.morphe.extension.music.patches.misc.EnableAudioVideoSwitchPatch.NEXT_URL;
import static app.morphe.extension.music.patches.misc.EnableAudioVideoSwitchPatch.SEARCH_URL;
import static app.morphe.extension.music.patches.misc.EnableAudioVideoSwitchPatch.VIDEO_TYPE;
import static app.morphe.extension.music.patches.misc.EnableAudioVideoSwitchPatch.isVideoId;

import androidx.annotation.Nullable;

import org.json.JSONObject;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import app.morphe.extension.music.patches.misc.SongVideoCounterpart.Panel;
import app.morphe.extension.music.patches.misc.SongVideoCounterpart.Resolution;
import app.morphe.extension.music.patches.misc.SongVideoCounterpart.Track;

/**
 * The official music video of a song, found without the user: the audio/video switch's own lookup
 * ({@link EnableAudioVideoSwitchPatch}) with no question put to anyone. A version that was linked or chosen before, or
 * that YouTube Music itself links to the song in the up next panel, is taken as it is; otherwise one search for the
 * title and the artist, taken only when exactly one result is the same recording ({@link SongVideoCounterpart}:
 * same title, a matching artist, the same kind of version, a plausible length) and the length of the song the caller
 * holds is plausible for it too. Several matches and versions that only may be the same recording are declined, so a
 * different cut is never taken for the song. Never changes the pairs the audio/video switch keeps.
 */
public final class SongVideoLookup {
    /** How many songs without a video the process remembers, so that a resumed list does not ask for them again. */
    private static final int MAX_DECLINED = 400;

    /**
     * @param videoId The music video, or null when there is none; then {@code how} is the reason.
     * @param seconds The length of the video, 0 when not known.
     * @param how     {@code pair} (confirmed before), {@code linked} (YouTube Music's own link) or {@code search}.
     */
    public record Found(@Nullable String videoId, int seconds, String how) {
        static Found none(String reason) {
            return new Found(null, 0, reason);
        }
    }

    /** The two requests of the lookup. */
    interface Responses {
        JSONObject next(String videoId) throws Exception;

        JSONObject search(String query, String filter) throws Exception;
    }

    private record Song(String id, int seconds) {}

    private static final class Declined {
        static final Map<Song, Found> songs = Collections.synchronizedMap(new LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<Song, Found> eldest) {
                return size() > MAX_DECLINED;
            }
        });
    }

    private SongVideoLookup() {
    }

    /**
     * The official music video of the song {@code songId}. Asks YouTube Music, so it must not run on the main thread.
     *
     * @param songSeconds The length of the downloaded song, 0 when not known.
     * @throws Exception The request failed; nothing is remembered then, so a later call asks again.
     */
    public static Found officialVideoOf(String songId, int songSeconds) throws Exception {
        String remembered = SongVideoPairs.rememberedPartner(songId);
        if (remembered != null && isVideoId(remembered) && !remembered.equals(songId)) {
            return new Found(remembered, 0, "pair");
        }

        Song song = new Song(songId, songSeconds);
        Found declined = Declined.songs.get(song);
        if (declined != null) return declined;

        Found found = find(songId, songSeconds, WEB_REMIX);
        if (found.videoId() == null) Declined.songs.put(song, found);
        return found;
    }

    private static final Responses WEB_REMIX = new Responses() {
        @Override
        public JSONObject next(String videoId) throws Exception {
            return requestWebRemix(NEXT_URL, new JSONObject().put("videoId", videoId).put("isAudioOnly", true));
        }

        @Override
        public JSONObject search(String query, String filter) throws Exception {
            return requestWebRemix(SEARCH_URL, new JSONObject().put("query", query).put("params", filter));
        }
    };

    static Found find(String songId, int songSeconds, Responses responses) throws Exception {
        Panel panel = SongVideoCounterpart.readPanel(responses.next(songId), songId);
        Track current = panel.current();
        if (current == null) return Found.none("the song is not in its up next panel");
        if (!VIDEO_TYPE.equals(SongVideoCounterpart.wantedType(current))) {
            return Found.none("not a song (" + current.type() + ")");
        }

        Track linked = SongVideoCounterpart.linkedVersion(panel, VIDEO_TYPE);
        if (linked != null) return new Found(linked.videoId(), linked.seconds(), "linked");

        String query = SongVideoCounterpart.searchQuery(current);
        if (query.isEmpty()) return Found.none("the song has no title to search for");

        Resolution resolution = SongVideoCounterpart.match(current, SongVideoCounterpart.searchTracks(
                responses.search(query, SongVideoCounterpart.searchFilter(VIDEO_TYPE))));
        switch (resolution.kind()) {
            case EXACT:
                Track video = resolution.first();
                return SongVideoCounterpart.similarLength(songSeconds, video.seconds())
                        ? new Found(video.videoId(), video.seconds(), "search")
                        : Found.none("the video " + video.videoId() + " is " + video.seconds()
                        + " s long, the song " + songSeconds + " s");
            case CHOICE:
                return Found.none("several videos may be the song");
            default:
                return Found.none("the search found no video of the song");
        }
    }
}
