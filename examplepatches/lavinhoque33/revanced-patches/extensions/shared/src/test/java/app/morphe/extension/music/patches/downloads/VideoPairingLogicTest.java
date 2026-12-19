/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-11-28.
 * Modified by lavinhoque33, 2026-11-26.
 * Written by lavinhoque33, 2026-11-09.
 */
package app.morphe.extension.music.patches.downloads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class VideoPairingLogicTest {
    private static VideoPairingLogic.Song song(String id, long seconds, String title) {
        return new VideoPairingLogic.Song(id, seconds, title, "Artist");
    }

    private static WatchQueueLogic.NextItem item(int index, String id, String type, String length, String title) {
        return new WatchQueueLogic.NextItem(index, "plain", id, type, title, "Artist", length, "", "", "", "");
    }

    private static VideoPairingLogic.Result pair(List<VideoPairingLogic.Song> songs,
                                                 List<WatchQueueLogic.NextItem> queue) {
        return VideoPairingLogic.pair(songs, queue, ignored -> false);
    }

    @Test public void explicitSameIdOfficialVideoIsSavedEvenWithAMissingOrReorderedQueueRow() {
        VideoPairingLogic.Result result = pair(
                List.of(song("aaaaaaaaaaa", 200, "First"), song("bbbbbbbbbbb", 200, "Second"),
                        song("ccccccccccc", 200, "Third")),
                List.of(item(0, "ccccccccccc", "ATV", "3:20", "Third"),
                        item(1, "aaaaaaaaaaa", "OMV", "3:20", "First")));

        assertNull(result.skipReason());
        assertEquals(List.of(new VideoPairingLogic.Pair("aaaaaaaaaaa", "aaaaaaaaaaa")), result.pairs());
        assertEquals(VideoPairingLogic.BY_OFFICIAL_VIDEO, result.decisions().get(0).by());
        assertEquals(VideoPairingLogic.BY_NONE, result.decisions().get(1).by());
        assertEquals(VideoPairingLogic.BY_SAME, result.decisions().get(2).by());
    }

    @Test public void savedOfficialVideoTypeCanFillAMissingQueueRow() {
        VideoPairingLogic.Song video = song("aaaaaaaaaaa", 200, "First");
        VideoPairingLogic.Song song = song("bbbbbbbbbbb", 200, "Second");
        VideoPairingLogic.Result result = VideoPairingLogic.pair(
                List.of(video, song), List.of(), video.videoId()::equals);

        assertNull(result.skipReason());
        assertEquals(List.of(new VideoPairingLogic.Pair(video.videoId(), video.videoId())), result.pairs());
    }

    @Test public void anUnpairedSongGetsItsOfficialVideoWithoutLookingUpVideoOrPodcastRows() throws Exception {
        var beatIt = song("kOn-HdEg6AQ", 258, "Beat It");
        var video = song("vvvvvvvvvvv", 200, "Music video");
        var podcast = song("ppppppppppp", 120, "Podcast");
        var queued = pair(List.of(beatIt, video, podcast), List.of(
                item(0, beatIt.videoId(), "ATV", "4:18", beatIt.title()),
                item(1, video.videoId(), "OMV", "3:20", video.title()),
                item(2, podcast.videoId(), "PODCAST_EPISODE", "2:00", podcast.title())));

        var result = VideoPairingLogic.complete(queued, List.of(beatIt, video, podcast), song -> {
            assertEquals(beatIt, song);
            return new VideoPairingLogic.Lookup("oRdxUFDoQe0", 299, "search");
        }, () -> false);

        assertEquals(List.of(new VideoPairingLogic.Pair(beatIt.videoId(), "oRdxUFDoQe0"),
                new VideoPairingLogic.Pair(video.videoId(), video.videoId())), result.pairs());
        assertEquals("lookup-search", result.decisions().get(0).by());
    }

    @Test public void lookupCannotTakeAnotherRowsVideoOrAssignAVideoTwice() throws Exception {
        var first = song("aaaaaaaaaaa", 200, "First");
        var second = song("bbbbbbbbbbb", 200, "Second");
        var third = song("ccccccccccc", 200, "Third");
        var video = song("vvvvvvvvvvv", 200, "Music video");
        var songs = List.of(first, second, third, video);
        var queued = pair(songs, List.of(
                item(0, first.videoId(), "ATV", "3:20", first.title()),
                item(1, second.videoId(), "ATV", "3:20", second.title()),
                item(2, third.videoId(), "ATV", "3:20", third.title()),
                item(3, video.videoId(), "OMV", "3:20", video.title())));

        var result = VideoPairingLogic.complete(queued, songs, song -> new VideoPairingLogic.Lookup(
                song.equals(first) ? video.videoId() : "ooooooooooo", 200, "linked"), () -> false);

        assertEquals(List.of(new VideoPairingLogic.Pair(second.videoId(), "ooooooooooo"),
                new VideoPairingLogic.Pair(video.videoId(), video.videoId())), result.pairs());
    }

    @Test public void failedAndAmbiguousLookupsLeaveSongsAudioOnlyAndStopPreventsFurtherRequests() throws Exception {
        var first = song("aaaaaaaaaaa", 200, "First");
        var second = song("bbbbbbbbbbb", 200, "Second");
        var third = song("ccccccccccc", 200, "Third");
        var songs = List.of(first, second, third);
        var queued = pair(songs, List.of(
                item(0, first.videoId(), "ATV", "3:20", first.title()),
                item(1, second.videoId(), "ATV", "3:20", second.title()),
                item(2, third.videoId(), "ATV", "3:20", third.title())));
        var requested = new ArrayList<VideoPairingLogic.Song>();

        var result = VideoPairingLogic.complete(queued, songs, song -> {
            requested.add(song);
            if (song.equals(first)) throw new IOException("offline");
            return new VideoPairingLogic.Lookup(null, 0, "several possible videos");
        }, () -> requested.size() == 2);

        assertEquals(List.of(first, second), requested);
        assertTrue(result.pairs().isEmpty());
        assertTrue(result.decisions().get(0).reason().contains("lookup failed"));
        assertTrue(result.decisions().get(1).reason().contains("several possible videos"));
    }

    @Test public void aVideoAddedDirectlyToAPlaylistIsAnExactIdCandidateEvenWhenItIsNotAnOfficialVideo() {
        for (String type : List.of("UGC", "SHOULDER")) {
            VideoPairingLogic.Result result = pair(
                    List.of(song("tE_ZUGPGAFM", 245, "Peel Session")),
                    List.of(item(0, "tE_ZUGPGAFM", type, "4:05", "Peel Session")));

            assertEquals(List.of(new VideoPairingLogic.Pair("tE_ZUGPGAFM", "tE_ZUGPGAFM")), result.pairs());
            assertEquals(VideoPairingLogic.BY_VIDEO_ROW, result.decisions().get(0).by());
            assertEquals(245, result.decisions().get(0).videoSeconds());
        }
    }

    @Test public void aMixedPlaylistPairsTheVideoRowAndTheLinkedOmvAndKeepsEveryAudioTrackAudioOnly() {
        WatchQueueLogic.NextItem linked = new WatchQueueLogic.NextItem(1, "wrapper", "bbbbbbbbbbb", "ATV", "Second",
                "Artist", "3:20", "vvvvvvvvvvv", "OMV", "3:21", "bbbbbbbbbbb");
        VideoPairingLogic.Result result = pair(
                List.of(song("aaaaaaaaaaa", 200, "First"), song("bbbbbbbbbbb", 200, "Second"),
                        song("tE_ZUGPGAFM", 245, "Third"), song("dddddddddd_", 200, "Fourth")),
                List.of(item(0, "aaaaaaaaaaa", "ATV", "3:20", "First"), linked,
                        item(2, "tE_ZUGPGAFM", "UGC", "4:05", "Third"),
                        item(3, "dddddddddd_", "ATV", "3:20", "Fourth")));

        assertEquals(List.of(new VideoPairingLogic.Pair("bbbbbbbbbbb", "vvvvvvvvvvv"),
                new VideoPairingLogic.Pair("tE_ZUGPGAFM", "tE_ZUGPGAFM")), result.pairs());
        assertEquals(VideoPairingLogic.BY_SAME, result.decisions().get(0).by());
        assertEquals(VideoPairingLogic.BY_COUNTERPART, result.decisions().get(1).by());
        assertEquals(VideoPairingLogic.BY_VIDEO_ROW, result.decisions().get(2).by());
        assertEquals(VideoPairingLogic.BY_SAME, result.decisions().get(3).by());
    }

    @Test public void anAudioTrackStaysAudioOnlyWhateverTheSavedResponseSays() {
        VideoPairingLogic.Result result = VideoPairingLogic.pair(
                List.of(song("aaaaaaaaaaa", 200, "Art track")),
                List.of(item(0, "aaaaaaaaaaa", "ATV", "3:20", "Art track")),
                ignored -> {
                    throw new AssertionError("a row the queue types is never decided by its saved response");
                });

        assertTrue(result.pairs().isEmpty());
        assertEquals(VideoPairingLogic.BY_SAME, result.decisions().get(0).by());
        assertEquals("not a video row, type ATV", result.decisions().get(0).reason());
    }

    @Test public void aRowTheQueueGivesNoTypeIsAVideoOnlyWhenItsSavedResponseSaysSo() {
        VideoPairingLogic.Song video = song("tE_ZUGPGAFM", 245, "Peel Session");
        List<WatchQueueLogic.NextItem> untyped = List.of(item(0, "tE_ZUGPGAFM", "", "4:05", "Peel Session"));

        VideoPairingLogic.Result saidVideo = VideoPairingLogic.pair(List.of(video), untyped, video.videoId()::equals);
        VideoPairingLogic.Result saidNothing = VideoPairingLogic.pair(List.of(video), untyped, ignored -> false);

        assertEquals(List.of(new VideoPairingLogic.Pair("tE_ZUGPGAFM", "tE_ZUGPGAFM")), saidVideo.pairs());
        assertEquals(VideoPairingLogic.BY_VIDEO_ROW, saidVideo.decisions().get(0).by());
        assertTrue(saidNothing.pairs().isEmpty());
        assertEquals("not a video row, type missing", saidNothing.decisions().get(0).reason());
    }

    @Test public void onlyTheTypesThatAreVideosCountAsVideoRows() {
        for (String type : List.of("OMV", "UGC", "SHOULDER")) assertTrue(type, VideoPairingLogic.isVideoRowType(type));
        for (String type : List.of("ATV", "OFFICIAL_SOURCE_MUSIC", "PRIVATELY_OWNED_TRACK", "LIVE_STREAM",
                "PODCAST_EPISODE", "")) {
            assertFalse(type, VideoPairingLogic.isVideoRowType(type));
        }
        assertFalse(VideoPairingLogic.isVideoRowType(null));

        // The numeric types of a player response: 1 ATV, 2 OMV, 3 UGC, 4 shoulder video, then audio-like ones.
        for (int type : new int[]{2, 3, 4}) {
            assertTrue(String.valueOf(type), VideoPairingLogic.isVideoRowTypeCode(type));
        }
        for (int type : new int[]{0, 1, 5, 6, 7, 8, 9}) {
            assertFalse(String.valueOf(type), VideoPairingLogic.isVideoRowTypeCode(type));
        }
    }

    @Test public void positionalFallbackRequiresMatchingTitleArtistAndDuration() {
        VideoPairingLogic.Song song = song("aaaaaaaaaaa", 233, "Homesick");
        assertEquals(VideoPairingLogic.BY_RECORDING, pair(List.of(song),
                List.of(item(0, "vvvvvvvvvvv", "OMV", "3:28", "Homesick [Official Video]")))
                .decisions().get(0).by());

        for (WatchQueueLogic.NextItem rejected : List.of(
                item(0, "vvvvvvvvvvv", "OMV", "3:28", "A different track"),
                item(0, "vvvvvvvvvvv", "OMV", "3:28", "Homesick (Live)"),
                item(0, "vvvvvvvvvvv", "OMV", "9:59", "Homesick"),
                item(0, "vvvvvvvvvvv", "OMV", "", "Homesick"),
                item(0, "vvvvvvvvvvv", "ATV", "3:53", "Homesick"),
                new WatchQueueLogic.NextItem(0, "plain", "vvvvvvvvvvv", "OMV", "Homesick",
                        "Another Artist", "3:28", "", "", "", ""))) {
            assertTrue(pair(List.of(song), List.of(rejected)).pairs().isEmpty());
        }
    }

    @Test public void anExactIdCannotBeClaimedAsAnotherRowsPositionalMatch() {
        VideoPairingLogic.Result result = pair(
                List.of(song("aaaaaaaaaaa", 200, "Same title"), song("bbbbbbbbbbb", 200, "Same title")),
                List.of(item(0, "bbbbbbbbbbb", "OMV", "3:20", "Same title"),
                        item(1, "", "", "3:20", "Same title")));

        assertEquals(List.of(new VideoPairingLogic.Pair("bbbbbbbbbbb", "bbbbbbbbbbb")), result.pairs());
    }

    @Test public void aMissingQueueItemDisablesPositionalButNotTypedCounterpartPairing() {
        VideoPairingLogic.Song a = song("aaaaaaaaaaa", 200, "First");
        VideoPairingLogic.Song b = song("bbbbbbbbbbb", 200, "Second");
        WatchQueueLogic.NextItem linkedB = new WatchQueueLogic.NextItem(0, "wrapper", "vvvvvvvvvvv", "OMV",
                "First", "Artist", "3:20", b.videoId(), "ATV", "3:20", b.videoId());

        assertEquals(List.of(new VideoPairingLogic.Pair(b.videoId(), linkedB.videoId())),
                pair(List.of(a, b), List.of(linkedB)).pairs());
    }

    @Test public void anItemThatNamesTheSongAsItsCounterpartIsPairedWithoutLookingAtTitleOrLength() {
        VideoPairingLogic.Song song = song("aaaaaaaaaaa", 100, "Homesick");
        WatchQueueLogic.NextItem video = new WatchQueueLogic.NextItem(0, "wrapper", "vvvvvvvvvvv", "OMV", "Clip",
                "A", "9:00", "aaaaaaaaaaa", "ATV", "1:40", "aaaaaaaaaaa");
        WatchQueueLogic.NextItem songFirst = new WatchQueueLogic.NextItem(0, "wrapper", "aaaaaaaaaaa", "ATV",
                "Homesick", "A", "1:40", "wwwwwwwwwww", "OMV", "9:00", "");

        VideoPairingLogic.Result first = pair(List.of(song), List.of(video));
        VideoPairingLogic.Result second = pair(List.of(song), List.of(songFirst));

        assertEquals(List.of(new VideoPairingLogic.Pair("aaaaaaaaaaa", "vvvvvvvvvvv")), first.pairs());
        assertEquals(List.of(new VideoPairingLogic.Pair("aaaaaaaaaaa", "wwwwwwwwwww")), second.pairs());
        assertEquals(VideoPairingLogic.BY_COUNTERPART, second.decisions().get(0).by());
        assertEquals(540, second.decisions().get(0).videoSeconds());
    }

    @Test public void titlesAreComparedWithoutCaseAccentsSuffixesAndFeaturing() {
        assertEquals("beyonce halo", VideoPairingLogic.normalizeTitle("Beyonc\u00e9 Halo (Official Video)"));
        assertEquals("never gonna give you up", VideoPairingLogic.normalizeTitle(
                "Never Gonna Give You Up [Remastered 2022]"));
        assertEquals("homesick", VideoPairingLogic.normalizeTitle("Homesick (feat. Someone)"));
        assertEquals("homesick", VideoPairingLogic.normalizeTitle("Homesick feat. Someone Else"));
        assertEquals("homesick", VideoPairingLogic.normalizeTitle("HOMESICK - Official Music Video"));
        assertEquals("what s up", VideoPairingLogic.normalizeTitle("What's  Up?"));
        assertEquals("", VideoPairingLogic.normalizeTitle(null));
        assertEquals("", VideoPairingLogic.normalizeTitle("(Official Video)"));
        assertTrue(VideoPairingLogic.sameTitle("Cr\u00e8me Br\u00fbl\u00e9e", "creme brulee (Lyric Video)"));
        assertFalse(VideoPairingLogic.sameTitle("", ""));
        assertFalse(VideoPairingLogic.sameTitle("Halo", "Halo Part 2"));
    }

    @Test public void lengthTextsAreParsedInMinutesAndHours() {
        assertEquals(214, VideoPairingLogic.lengthSeconds("3:34"));
        assertEquals(5, VideoPairingLogic.lengthSeconds("0:05"));
        assertEquals(3723, VideoPairingLogic.lengthSeconds("1:02:03"));
        assertEquals(214, VideoPairingLogic.lengthSeconds(" 3:34 "));
        assertEquals(-1, VideoPairingLogic.lengthSeconds(""));
        assertEquals(-1, VideoPairingLogic.lengthSeconds("214"));
        assertEquals(-1, VideoPairingLogic.lengthSeconds("3:"));
        assertEquals(-1, VideoPairingLogic.lengthSeconds("a:bc"));
        assertEquals(-1, VideoPairingLogic.lengthSeconds("1:2:3:4"));
        assertEquals(-1, VideoPairingLogic.lengthSeconds(null));
    }
}
