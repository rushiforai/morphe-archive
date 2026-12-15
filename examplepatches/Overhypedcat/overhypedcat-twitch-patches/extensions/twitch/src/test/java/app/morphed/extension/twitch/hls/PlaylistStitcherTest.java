package app.morphed.extension.twitch.hls;

import org.junit.Test;

import app.morphed.extension.twitch.Playlists;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class PlaylistStitcherTest {
    private final PlaylistStitcher stitcher = new PlaylistStitcher();

    private String process(String text, String source) {
        return stitcher.process(MediaPlaylist.parse(text), text, source);
    }

    @Test
    public void passesCleanPlaylistThroughUntouched() {
        String text = Playlists.media("n", 100, "llll", false);

        assertSame(text, process(text, PlaylistStitcher.NATIVE));
        assertFalse(stitcher.isRewriting());
    }

    @Test
    public void stripsAdSegmentsAndMarkers() {
        process(Playlists.media("n", 100, "llll", false), PlaylistStitcher.NATIVE);
        String out = process(Playlists.media("n", 102, "llaa", true), PlaylistStitcher.NATIVE);

        assertTrue(out.contains("#EXT-X-MEDIA-SEQUENCE:102\n"));
        assertTrue(out.contains(Playlists.segment("n", 103)));
        assertFalse(out.contains("/ads/"));
        assertFalse(out.contains("stitched-ad"));
        assertFalse(out.contains("#EXT-X-TWITCH-PREFETCH"));
        assertTrue(stitcher.isRewriting());
    }

    @Test
    public void liveContentAfterAdsContinuesTheSequence() {
        process(Playlists.media("n", 100, "llll", false), PlaylistStitcher.NATIVE);
        process(Playlists.media("n", 102, "llaa", true), PlaylistStitcher.NATIVE);
        String out = process(Playlists.media("n", 104, "aall", true), PlaylistStitcher.NATIVE);

        assertTrue(out.contains("#EXT-X-MEDIA-SEQUENCE:104\n"));
        assertTrue(out.contains("#EXT-X-DISCONTINUITY\n#EXT-X-PROGRAM-DATE-TIME"));
        int first = out.indexOf(Playlists.segment("n", 106));
        int second = out.indexOf(Playlists.segment("n", 107));
        assertTrue(first > 0 && second > first);
    }

    @Test
    public void discontinuitySequenceCountsDiscontinuitiesThatSlidOut() {
        process(Playlists.media("n", 100, "llll", false), PlaylistStitcher.NATIVE);
        process(Playlists.media("n", 102, "llaa", true), PlaylistStitcher.NATIVE);
        process(Playlists.media("n", 104, "aall", true), PlaylistStitcher.NATIVE);
        String out = process(Playlists.media("n", 108, "ll", false), PlaylistStitcher.NATIVE);

        assertTrue(out.contains("#EXT-X-MEDIA-SEQUENCE:106\n"));
        assertTrue(out.contains("#EXT-X-DISCONTINUITY-SEQUENCE:1\n"));
        assertFalse(out.contains("#EXT-X-DISCONTINUITY\n"));
    }

    @Test
    public void switchingToBackupSkipsContentAlreadyPlayed() {
        process(Playlists.media("n", 100, "llll", false), PlaylistStitcher.NATIVE);
        // Backup has different segment URLs but covers the same moments in time.
        String out = process(Playlists.media("b", 101, "llll", false), "backup:popout");

        assertTrue(out.contains("#EXT-X-MEDIA-SEQUENCE:104\n"));
        assertTrue(out.contains("#EXT-X-DISCONTINUITY\n"));
        assertTrue(out.contains(Playlists.segment("b", 104)));
        assertFalse(out.contains(Playlists.segment("b", 103)));
    }

    @Test
    public void keepsBackupSequenceStableAcrossPolls() {
        process(Playlists.media("n", 100, "llll", false), PlaylistStitcher.NATIVE);
        process(Playlists.media("b", 101, "llll", false), "backup:popout");
        String out = process(Playlists.media("b", 102, "llll", false), "backup:popout");

        assertTrue(out.contains("#EXT-X-MEDIA-SEQUENCE:104\n"));
        assertTrue(out.contains(Playlists.segment("b", 104)));
        assertTrue(out.contains(Playlists.segment("b", 105)));
    }

    @Test
    public void repeatsLastPlaylistWhenNothingNewIsPlayable() {
        process(Playlists.media("n", 100, "llll", false), PlaylistStitcher.NATIVE);
        String stripped = process(Playlists.media("n", 102, "llaa", true), PlaylistStitcher.NATIVE);
        String out = process(Playlists.media("n", 104, "aaaa", true), PlaylistStitcher.NATIVE);

        assertEquals(stripped, out);
    }

    @Test
    public void initSegmentSurvivesWhenItsFirstSegmentIsSkipped() {
        process(Playlists.withInitSegment(Playlists.media("n", 100, "llll", false), "n"), PlaylistStitcher.NATIVE);
        // The backup's first segments overlap what was played and are skipped, but its init segment is still needed.
        String out = process(Playlists.withInitSegment(Playlists.media("b", 101, "llll", false), "b"), "backup:popout");

        int map = out.indexOf(Playlists.map("b"));
        int segment = out.indexOf(Playlists.segment("b", 104));
        assertTrue(map > 0 && map < segment);
        assertFalse(out.contains(Playlists.map("n")));
    }

    @Test
    public void initSegmentIsRepeatedWhenSwitchingBackToNative() {
        process(Playlists.withInitSegment(Playlists.media("n", 100, "llll", false), "n"), PlaylistStitcher.NATIVE);
        process(Playlists.withInitSegment(Playlists.media("b", 101, "llll", false), "b"), "backup:popout");
        String out = process(Playlists.withInitSegment(Playlists.media("n", 103, "llll", false), "n"), PlaylistStitcher.NATIVE);

        assertTrue(out.contains(Playlists.map("n")));
        assertTrue(out.indexOf(Playlists.map("n")) < out.indexOf(Playlists.segment("n", 105)));
    }

    @Test
    public void lateClockDoesNotStallForever() {
        process(Playlists.media("n", 100, "llll", false), PlaylistStitcher.NATIVE);
        // A backup whose timestamps lag far behind: every segment looks already played.
        String lagging = Playlists.media("b", 50, "llll", false);
        String first = process(lagging, "backup:autoplay");
        process(lagging, "backup:autoplay");
        process(lagging, "backup:autoplay");
        String out = process(lagging, "backup:autoplay");

        assertFalse(first.contains(Playlists.segment("b", 53)));
        assertTrue(out.contains(Playlists.segment("b", 53)));
    }

    @Test
    public void keepsPrefetchWhenRewrittenPlaylistIsClean() {
        process(Playlists.media("n", 100, "llll", false), PlaylistStitcher.NATIVE);
        process(Playlists.media("n", 102, "llaa", true), PlaylistStitcher.NATIVE);
        String out = process(Playlists.media("n", 106, "llll", false), PlaylistStitcher.NATIVE);

        assertTrue(out.contains("#EXT-X-TWITCH-PREFETCH:"));
    }

    @Test
    public void forgetsOldSegmentsOnStreamsWithoutAds() {
        // A day without ads would otherwise remember every segment URL the stream ever had.
        for (long sequence = 100; sequence < 5_100; sequence++) {
            process(Playlists.media("n", sequence, "llll", false), PlaylistStitcher.NATIVE);
        }

        assertTrue("remembered " + stitcher.rememberedSegments(), stitcher.rememberedSegments() <= 1_210);
        assertFalse(stitcher.isRewriting());
        // The newest segments are still known, so a stream that moves servers is still recognised.
        assertTrue(stitcher.recognises(MediaPlaylist.parse(Playlists.media("n", 5_099, "llll", false))));
    }

    @Test
    public void manyAdSegmentsDoNotAddADiscontinuityWhereThereIsNone() {
        process(Playlists.media("n", 100, "llll", false), PlaylistStitcher.NATIVE);
        // A long ad: 600 different ad segments seen, the most the stitcher remembers.
        for (long sequence = 104; sequence <= 700; sequence++) {
            process(Playlists.media("n", sequence, "aaaa", true), PlaylistStitcher.NATIVE);
        }
        // One more new ad segment goes past that limit, as live content comes back (705).
        process(Playlists.media("n", 701, "aaaal", true), PlaylistStitcher.NATIVE);
        String next = process(Playlists.media("n", 702, "aaall", true), PlaylistStitcher.NATIVE);

        // Ad segments 702 to 704 were seen before: only 705 starts after a cut, 706 simply follows it.
        assertTrue(next.contains(Playlists.segment("n", 706)));
        assertEquals(1, next.split("#EXT-X-DISCONTINUITY\n", -1).length - 1);
    }

    @Test
    public void anAdServedEmptyKeepsItsSegmentsWithoutItsTags() {
        process(Playlists.media("n", 100, "llll", false), PlaylistStitcher.NATIVE);
        String text = Playlists.media("n", 102, "llaa", true) + "#EXT-X-TWITCH-PREFETCH:https://edge.example/n/106.ts\n";

        String out = stitcher.process(MediaPlaylist.parse(text), text, PlaylistStitcher.NATIVE, true);

        assertTrue("the timeline goes on", out.contains("/ads/n105.ts"));
        assertFalse("the app starts no ad of its own", out.contains("stitched-ad"));
        assertFalse("no prefetch past the ad", out.contains("PREFETCH"));
        assertFalse(stitcher.isRewriting());
    }

    @Test
    public void midStitchAnAdThatPlaysIsNumberedOn() {
        process(Playlists.media("n", 100, "llll", false), PlaylistStitcher.NATIVE);
        process(Playlists.media("n", 102, "llaa", true), "backup:site"); // (a copy served: stitching)
        String text = Playlists.media("n", 104, "aaaa", true);

        String out = stitcher.process(MediaPlaylist.parse(text), text, PlaylistStitcher.NATIVE, true);

        assertTrue(out.contains("/ads/n107.ts"));
        assertTrue(stitcher.isRewriting());
    }

    @Test
    public void anAdCanBeHeldBackOnlyWhenThePlayerHasSomethingToWaitOn() {
        MediaPlaylist preRoll = MediaPlaylist.parse(Playlists.media("n", 100, "aaaa", true));
        assertFalse("a pre-roll on a fresh player: nothing to wait on", stitcher.canHoldBack(preRoll));
        assertTrue("live segments beside the ad", stitcher.canHoldBack(MediaPlaylist.parse(Playlists.media("n", 100, "llaa", true))));
        process(Playlists.media("n", 100, "llll", false), PlaylistStitcher.NATIVE);
        assertTrue("its last playlist is served again", stitcher.canHoldBack(preRoll));
    }

    /** Twitch's real layout: each stitched-ad marker right before its ad's first segment, dated at it. */
    private static String realLayout(long first, String kinds) {
        String text = Playlists.media("n", first, kinds, false);
        int ad = kinds.indexOf('a');
        if (ad < 0) return text;
        String at = "#EXT-X-PROGRAM-DATE-TIME:" + java.time.Instant.ofEpochMilli(Playlists.time(first + ad));
        String marker = "#EXT-X-DATERANGE:ID=\"stitched-ad-" + (first + ad) + "\",CLASS=\"twitch-stitched-ad\",START-DATE=\""
                + java.time.Instant.ofEpochMilli(Playlists.time(first + ad)) + "\",DURATION=10.000";
        int where = text.indexOf(at);
        int line = text.lastIndexOf('\n', where - 2) + 1; // (before its discontinuity, as Twitch puts it)
        return text.substring(0, line) + marker + "\n" + text.substring(line);
    }

    @Test
    public void aPollOlderThanWhatThePlayerHasGivesTheLastPlaylistAgain() {
        process(realLayout(100, "llll"), PlaylistStitcher.NATIVE);
        process(realLayout(102, "llaa"), PlaylistStitcher.NATIVE);
        String newer = process(realLayout(104, "aall"), PlaylistStitcher.NATIVE);
        // a slow poll that outlived the newer one: only segments the player has, older than its newest
        String older = process(realLayout(101, "llla"), PlaylistStitcher.NATIVE);
        assertSame(newer, older);
        // a newer one after it goes on as usual
        String next = process(realLayout(106, "llll"), PlaylistStitcher.NATIVE);
        assertTrue(next.contains(Playlists.segment("n", 109)));
    }
}
