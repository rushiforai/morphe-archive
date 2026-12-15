package app.morphed.extension.twitch.hls;

import org.junit.Test;

import java.util.Arrays;
import java.util.LinkedHashSet;

import app.morphed.extension.twitch.Playlists;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AdMarkersTest {
    @Test
    public void detectsStitchedAdDateRange() {
        assertTrue(AdMarkers.hasAdTags(Playlists.AD_DATERANGE));
    }

    @Test
    public void detectsCueOut() {
        assertTrue(AdMarkers.hasAdTags("#EXT-X-CUE-OUT:30"));
    }

    @Test
    public void ignoresSessionMetadata() {
        String line = "#EXT-X-DATERANGE:ID=\"source-1\",CLASS=\"twitch-stream-source\",START-DATE=\"2026-10-28T12:00:00Z\"";
        assertFalse(AdMarkers.hasAdTags(line));
        assertFalse(AdMarkers.isAdTagLine(line));
    }

    @Test
    public void adTagLinesIncludeCueInAndTrackingAttributes() {
        assertTrue(AdMarkers.isAdTagLine("#EXT-X-CUE-IN"));
        assertTrue(AdMarkers.isAdTagLine("#EXT-X-DATERANGE:ID=\"x\",X-TV-TWITCH-AD-URL=\"https://ads\""));
        assertFalse(AdMarkers.isAdTagLine("https://edge.example/stitched-ad/1.ts"));
    }

    @Test
    public void suspiciousMarkersFindNewAdClassesAndTags() {
        String text = "#EXTM3U\n"
                + "#EXT-X-DATERANGE:ID=\"a\",CLASS=\"twitch-video-ad\",START-DATE=\"2026-10-28T12:00:00Z\"\n"
                + "#EXT-X-SPLICE-POINT:1\n"
                + "#EXT-X-DATERANGE:ID=\"b\",CLASS=\"twitch-stream-source\",START-DATE=\"2026-10-28T12:00:00Z\"\n";

        assertEquals(new LinkedHashSet<>(Arrays.asList("CLASS=\"twitch-video-ad\"", "#EXT-X-SPLICE-POINT")),
                AdMarkers.suspiciousMarkers(text));
    }

    @Test
    public void lingeringQuartileBeaconIsNotSuspicious() {
        String text = "#EXTM3U\n#EXT-X-DATERANGE:ID=\"q\",CLASS=\"twitch-ad-quartile\",START-DATE=\"2026-10-28T12:00:00Z\","
                + "X-TV-TWITCH-AD-QUARTILE=\"2\",X-TV-TWITCH-AD-URL=\"https://ads.example\"\n";

        assertTrue(AdMarkers.suspiciousMarkers(text).isEmpty());
        assertFalse(AdMarkers.hasAdTags(text));
        assertTrue(AdMarkers.isAdTagLine(text.split("\n")[1]));
    }

    @Test
    public void adClassesMatchWhereverClassStandsInTheLine() {
        assertTrue(AdMarkers.hasAdTags("#EXT-X-DATERANGE:ID=\"m\",CLASS=\"twitch-maf-ad\",START-DATE=\"2026-10-28T12:00:00Z\""));
        assertTrue(AdMarkers.hasAdTags("#EXT-X-DATERANGE:CLASS=\"twitch-maf-ad\",ID=\"m\""));
    }

    @Test
    public void theTriggerMarkerEveryStreamCarriesIsNoAd() {
        String trigger = "#EXT-X-DATERANGE:ID=\"t\",CLASS=\"twitch-trigger\",START-DATE=\"2026-10-28T12:00:00Z\","
                + "X-TV-TWITCH-TRIGGER-URL=\"https://euc13.playlist.ttvnw.net/trigger/x\"";
        assertFalse(AdMarkers.hasAdTags(trigger));
        assertFalse(AdMarkers.isAdTagLine(trigger));
        assertTrue("nor a marker to report as unknown", AdMarkers.suspiciousMarkers(trigger).isEmpty());
    }

    @Test
    public void ordinaryPlaylistHasNoSuspiciousMarkers() {
        assertTrue(AdMarkers.suspiciousMarkers(Playlists.media("n", 100, "llll", false)
                + "#EXT-X-PRELOAD-HINT:TYPE=PART,URI=\"x\"\n").isEmpty());
    }

    @Test
    public void recognisesAdSegmentUrls() {
        assertTrue(AdMarkers.isAdSegmentUrl("https://edge.example/adsquared/1.ts"));
        assertFalse(AdMarkers.isAdSegmentUrl("https://edge.example/live/1.ts"));
        // Placeholders are not ads by themselves: Twitch also serves them when a stream hiccups.
        assertFalse(AdMarkers.isAdSegmentUrl("https://edge.example/_404/1.ts"));
        assertTrue(AdMarkers.isPlaceholderUrl("https://edge.example/_404/1.ts"));
        assertTrue(AdMarkers.isPlaceholderUrl("https://edge.example/processing/1.ts"));
    }

    @Test
    public void cueInLeftAfterItsAdIsNotSuspicious() {
        String text = Playlists.media("n", 100, "llll", false).replace("#EXT-X-VERSION:3\n", "#EXT-X-VERSION:3\n#EXT-X-CUE-IN\n");

        assertTrue(AdMarkers.suspiciousMarkers(text).isEmpty());
    }

    @Test
    public void adWordCheckGivesTheSameAnswerEveryTime() {
        for (int round = 0; round < 3; round++) {
            assertTrue(AdMarkers.hasAdWord("EXT-X-TWITCH-AD-BREAK"));
            assertTrue(AdMarkers.hasAdWord("twitch-maf-ad"));
            assertFalse(AdMarkers.hasAdWord("EXT-X-PROGRAM-DATE-TIME"));
            assertFalse(AdMarkers.hasAdWord("twitch-session"));
        }
        // Many different names (more than are cached) still get the right answer.
        for (int i = 0; i < 1_000; i++) {
            assertEquals(i % 2 == 0, AdMarkers.hasAdWord(i % 2 == 0 ? "EXT-X-AD-" + i : "EXT-X-OTHER-" + i));
        }
    }

    private static String withAds(String dateranges) {
        String media = app.morphed.extension.twitch.Playlists.media("n", 100, "llaa", false);
        return media.replace("#EXT-X-TWITCH-ELAPSED-SECS:100.0\n", "#EXT-X-TWITCH-ELAPSED-SECS:100.0\n" + dateranges);
    }

    @Test
    public void adLeftIsTheAnnouncedEndPastTheNewestSegment() {
        // segments 100-103 start at START + 200..206 s, 2 s each: the newest ends at START + 208 s
        String start = java.time.Instant.ofEpochMilli(app.morphed.extension.twitch.Playlists.time(102)).toString();
        String text = withAds("#EXT-X-DATERANGE:ID=\"a\",CLASS=\"twitch-stitched-ad\",START-DATE=\"" + start
                + "\",DURATION=30\n");
        assertEquals(26_000, AdMarkers.adLeftMs(MediaPlaylist.parse(text), text));
    }

    @Test
    public void aBreakOfSeveralAdsIsAsLongAsItsFirstAdSaysTheWholeBreakIs() {
        String start = java.time.Instant.ofEpochMilli(app.morphed.extension.twitch.Playlists.time(102)).toString();
        String text = withAds("#EXT-X-DATERANGE:ID=\"a\",CLASS=\"twitch-stitched-ad\",START-DATE=\"" + start
                + "\",DURATION=20,X-TV-TWITCH-AD-POD-POSITION=\"0\",X-TV-TWITCH-AD-POD-FILLED-DURATION=\"62\"\n");
        assertEquals(58_000, AdMarkers.adLeftMs(MediaPlaylist.parse(text), text));
        // (the filled duration of a later ad in the break is not the whole break's)
        String later = text.replace("POD-POSITION=\"0\"", "POD-POSITION=\"1\"");
        assertEquals(16_000, AdMarkers.adLeftMs(MediaPlaylist.parse(later), later));
    }

    @Test
    public void aLaterLongerAdsMarkerDoesNotOutlastTheFirstAdsWholeBreak() {
        String start = java.time.Instant.ofEpochMilli(app.morphed.extension.twitch.Playlists.time(102)).toString();
        String text = withAds("#EXT-X-DATERANGE:ID=\"a\",CLASS=\"twitch-stitched-ad\",START-DATE=\"" + start
                + "\",DURATION=20,X-TV-TWITCH-AD-POD-POSITION=\"0\",X-TV-TWITCH-AD-POD-FILLED-DURATION=\"30\"\n"
                + "#EXT-X-DATERANGE:ID=\"b\",CLASS=\"twitch-stitched-ad\",START-DATE=\"" + start
                + "\",DURATION=90,X-TV-TWITCH-AD-POD-POSITION=\"1\"\n");
        assertEquals(26_000, AdMarkers.adLeftMs(MediaPlaylist.parse(text), text));
    }

    @Test
    public void withoutAnAnnouncedEndTheLastAdSegmentListedIsTheEndOrNothingIsKnown() {
        String text = withAds("#EXT-X-DATERANGE:ID=\"a\",CLASS=\"twitch-stitched-ad\"\n");
        assertEquals("the ads reach the newest segment", 0, AdMarkers.adLeftMs(MediaPlaylist.parse(text), text));
        String live = app.morphed.extension.twitch.Playlists.media("n", 100, "llll", false);
        assertEquals(Long.MIN_VALUE, AdMarkers.adLeftMs(MediaPlaylist.parse(live), live));
    }

    @Test
    public void aDurationThatIsNoNumberCountsAsNone() {
        assertEquals(0, AdMarkers.seconds("1.2.3"));
        assertEquals(0, AdMarkers.seconds("."));
        assertEquals(30_500, AdMarkers.seconds("30.5"));
    }
}
