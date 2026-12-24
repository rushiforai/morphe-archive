/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */
package app.morphe.extension.music.patches.animatedartwork;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AnimatedArtworkTest {
    private static final String PLAYLIST = "https://example.test/art/list.m3u8";

    @Test
    public void sessionVideoIdMustMatchLoadedVideoEvenWithIdenticalTitles() {
        ArtworkTrackIdentity previous = new ArtworkTrackIdentity("aaaaaaaaaaa", "Same title", "Luna");
        ArtworkTrackIdentity next = new ArtworkTrackIdentity("bbbbbbbbbbb", "Same title", "Luna");

        assertFalse(next.matchesMetadata("aaaaaaaaaaa", "bbbbbbbbbbb", previous, null));
        assertTrue(next.matchesMetadata("bbbbbbbbbbb", "aaaaaaaaaaa", previous, null));
        assertFalse(next.matchesMetadata(null, "bbbbbbbbbbb", previous, null));
    }

    @Test
    public void sessionWithoutVideoIdWaitsForTheNewVideoAndTitle() {
        ArtworkTrackIdentity previous = new ArtworkTrackIdentity("aaaaaaaaaaa", "First", "Luna");
        ArtworkTrackIdentity oldVideoNewTitle = new ArtworkTrackIdentity("aaaaaaaaaaa", "Second", "Luna");
        ArtworkTrackIdentity newVideoOldTitle = new ArtworkTrackIdentity("bbbbbbbbbbb", "First", "Luna");
        ArtworkTrackIdentity next = new ArtworkTrackIdentity("bbbbbbbbbbb", "Second", "Luna");

        assertFalse(oldVideoNewTitle.matchesMetadata(null, "aaaaaaaaaaa", previous, null));
        assertFalse(newVideoOldTitle.matchesMetadata(null, "bbbbbbbbbbb", previous, null));
        assertFalse(next.matchesMetadata(null, "aaaaaaaaaaa", previous, null));
        assertTrue(next.matchesMetadata(null, "bbbbbbbbbbb", previous, null));
    }

    @Test
    public void restoredSongRejectsStaleAnonymousMetadataAndCanCorrectAnEarlyWrongTitle() {
        var stale = new ArtworkTrackIdentity("song", "Previous", "Artist");
        var actual = new ArtworkTrackIdentity("song", "Current", "Artist");

        assertFalse(stale.matchesMetadata(null, "song", null, "Current"));
        assertTrue(actual.matchesMetadata(null, "song", stale, "Current"));
        assertFalse(actual.matchesMetadata("other", "song", stale, "Current"));
        assertFalse(actual.matchesMetadata(null, "other", stale, "Current"));
    }

    @Test
    public void appleCatalogRanksExactTitleAndRejectsPodcastLengthAndWrongArtist() throws Exception {
        JSONObject response = new JSONObject("""
                {"results":{"songs":{"data":[
                  {"id":"single", "attributes":{"name":"Étoile (Live)", "artistName":"Luna",
                    "albumName":"Étoile - Single", "durationInMillis":184000}},
                  {"id":"wrong-artist", "attributes":{"name":"Étoile", "artistName":"Mira",
                    "albumName":"Minuit", "durationInMillis":184000}},
                  {"id":"episode", "attributes":{"name":"Étoile", "artistName":"Luna",
                    "albumName":"Minuit", "durationInMillis":2420000}},
                  {"id":"album", "attributes":{"name":"Étoile", "artistName":"Luna",
                    "albumName":"Minuit", "durationInMillis":184000}},
                  {"id":"blank", "attributes":{"artistName":"Luna", "durationInMillis":184000}}
                ]}}}
                """);
        assertEquals(List.of("album", "single"),
                AppleMusicCatalog.parseCandidates(response, "Etoile", "Luna", 180000).stream()
                        .map(candidate -> candidate.song().optString("id"))
                        .toList());
    }

    @Test
    public void appleMotionUrlPrefersSquareAndIgnoresNonHttps() throws Exception {
        JSONObject editorial = new JSONObject("""
                {
                  "motionDetailSquare":{"video":"http://example.test/old.m3u8",
                                        "hlsUrl":"https://example.test/square.m3u8"},
                  "motionDetailTall":{"video":"https://example.test/tall.m3u8"}
                }
                """);
        assertEquals("https://example.test/square.m3u8", AppleMusicCatalog.getMotionArtworkUrl(editorial));
        editorial.remove("motionDetailSquare");
        assertEquals("https://example.test/tall.m3u8", AppleMusicCatalog.getMotionArtworkUrl(editorial));
        editorial.remove("motionDetailTall");
        assertNull(AppleMusicCatalog.getMotionArtworkUrl(editorial));
    }

    @Test
    public void yandexSelectionDoesNotShowOtherEditionWhenBestMatchHasNoVideo() throws Exception {
        JSONObject response = new JSONObject("""
                {"result":{"tracks":{"results":[
                 {"title":"Звезда", "version":"Live", "durationMs":182000,
                  "artists":[{"name":"Луна"}], "backgroundVideoUri":"https://example.test/live.mp4"},
                 {"title":"Звезда", "durationMs":171000,
                  "artists":[{"name":"Луна"}], "backgroundVideoUri":"https://example.test/short.mp4"},
                 {"title":"Звезда", "durationMs":182000,
                  "artists":[{"name":"Луна"}], "albums":[{"title":"Ночь"}]}
                ]}}}
                """);
        assertNull(YandexMusicCatalog.parseVideoShot(response, "Звезда", "Луна", 182000));
        response.getJSONObject("result").getJSONObject("tracks").getJSONArray("results").getJSONObject(2)
                .put("backgroundVideoUri", "https://example.test/album.mp4");
        assertEquals("https://example.test/album.mp4",
                YandexMusicCatalog.parseVideoShot(response, "Звезда", "Луна", 182000));
    }

    @Test
    public void durationAllowsRoundingWithoutSelectingAnotherTrack() {
        assertTrue(ArtworkDuration.matches(180000, 175000));
        assertFalse(ArtworkDuration.matches(180000, 174999));
        assertTrue(ArtworkDuration.matches(0, 180000));
        assertTrue(ArtworkDuration.matches(180000, 0));
    }

    @Test
    public void hlsPrefersAvcThenHighestUsefulHeightAndSkipsDanglingVariant() throws Exception {
        String master = """
                #EXTM3U
                #EXT-X-STREAM-INF:RESOLUTION=720x720,CODECS="avc1.640020,mp4a.40.2"
                720/stream.m3u8
                #EXT-X-STREAM-INF:RESOLUTION=1440x1440,CODECS="avc1.640032"
                /large.m3u8
                #EXT-X-STREAM-INF:RESOLUTION=1080x1080,CODECS="hvc1.2"
                hevc.m3u8
                #EXT-X-STREAM-INF:RESOLUTION=1080x1080,CODECS="avc1.640032"
                #EXT-X-STREAM-INF:RESOLUTION=1080x1080,CODECS="avc1.640032"
                1080/stream.m3u8
                """;
        assertEquals(List.of(
                "https://example.test/art/1080/stream.m3u8",
                "https://example.test/art/720/stream.m3u8",
                "https://example.test/large.m3u8",
                "https://example.test/art/hevc.m3u8"), HlsDownloader.parseVariantUrls(PLAYLIST, master));
    }

    @Test
    public void hlsResolvesInitAndConsecutiveByteRanges() throws Exception {
        String media = """
                #EXTM3U
                #EXT-X-MAP:URI="segments.mp4",BYTERANGE="32@0"
                #EXTINF:1.2,
                #EXT-X-BYTERANGE:15@32
                segments.mp4
                #EXTINF:1.2,
                #EXT-X-BYTERANGE:21
                segments.mp4
                #EXTINF:1.2,
                tail.m4s
                """;
        List<String> segments = new ArrayList<>();
        HlsDownloader.parseSegments(PLAYLIST, media, (url, range) ->
                segments.add(url + " " + (range == null ? "full" : range.toHttpRange())));
        assertEquals(List.of(
                "https://example.test/art/segments.mp4 0-31",
                "https://example.test/art/segments.mp4 32-46",
                "https://example.test/art/segments.mp4 47-67",
                "https://example.test/art/tail.m4s full"), segments);
    }

    @Test
    public void hlsDeclinesEncryptedPlaylistsBeforeReadingAnySegment() {
        String encrypted = """
                #EXTM3U
                #EXT-X-MAP:URI="init.mp4"
                #EXT-X-KEY:METHOD=SAMPLE-AES,URI="protected.key"
                #EXTINF:2,
                video.m4s
                """;
        assertThrows(IOException.class, () -> HlsDownloader.parseSegments(PLAYLIST, encrypted,
                (url, range) -> { throw new AssertionError("Protected playlist requested " + url); }));
    }

    @Test
    public void playbackInteractionRestartsFiveSecondsAndClosingCancelsPendingHide() {
        ArtworkControlsTimeout timeout = new ArtworkControlsTimeout();
        assertTrue(timeout.restart(100));
        assertEquals(1, timeout.remaining(5099));
        assertFalse(timeout.restart(5000));
        assertEquals(4900, timeout.remaining(5100));
        assertEquals(0, timeout.remaining(10000));
        timeout.cancel();
        assertEquals(-1, timeout.remaining(15000));
        assertTrue(timeout.restart(20000));
        assertEquals(5000, timeout.remaining(20000));
    }
}
