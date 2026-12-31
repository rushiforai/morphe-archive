package io.github.sabopura.violatv.ads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.TreeSet;

import org.junit.Test;

/** Twitch's playlists, as its servers send them, are read, searched for ads and served renumbered. */
public class PlaylistTest {
    /** A media playlist of [titles] from segment [live] on (its session numbering from [media]), as Twitch writes one. */
    static String media(long media, long live, String... titles) {
        StringBuilder out = new StringBuilder("#EXTM3U\n#EXT-X-VERSION:3\n#EXT-X-TARGETDURATION:6\n")
                .append("#EXT-X-MEDIA-SEQUENCE:").append(media).append('\n');
        if (live >= 0) out.append("#EXT-X-TWITCH-LIVE-SEQUENCE:").append(live).append('\n');
        out.append("#EXT-X-DATERANGE:ID=\"playlist-session-1\",CLASS=\"twitch-session\",START-DATE=\"2026-11-26T15:01:34.650Z\",X-TV-TWITCH-SESSIONID=\"1\"\n")
                .append("#EXT-X-DATERANGE:ID=\"assignment\",CLASS=\"twitch-assignment\",START-DATE=\"2026-11-26T15:01:34.650Z\",X-TV-TWITCH-SERVING-ID=\"s\"\n")
                .append("#EXT-X-DATERANGE:ID=\"trigger-1\",CLASS=\"twitch-trigger\",START-DATE=\"2026-11-26T15:01:34.650Z\",X-TV-TWITCH-TRIGGER-URL=\"https://spade.twitch.tv/track\"\n");
        boolean ad = false;
        for (String title : titles) ad |= !title.startsWith("live");
        if (ad) {
            out.append("#EXT-X-DATERANGE:ID=\"ad\",CLASS=\"twitch-stitched-ad\",START-DATE=\"2026-11-26T15:01:04.137Z\",DURATION=30\n")
                    .append("#EXT-X-DATERANGE:ID=\"q\",CLASS=\"twitch-ad-quartile\",START-DATE=\"2026-11-26T15:01:04.137Z\"\n")
                    .append("#EXT-X-DATERANGE:ID=\"s\",CLASS=\"twitch-stream-source\",START-DATE=\"2026-11-26T15:01:04.137Z\",X-TV-TWITCH-STREAM-SOURCE=\"Amazon\"\n");
        } else {
            out.append("#EXT-X-DATERANGE:ID=\"s\",CLASS=\"twitch-stream-source\",START-DATE=\"2026-11-26T15:01:04.137Z\",X-TV-TWITCH-STREAM-SOURCE=\"live\"\n");
        }
        for (int i = 0; i < titles.length; i++) {
            out.append("#EXT-X-PROGRAM-DATE-TIME:2026-11-26T15:01:").append(10 + 2 * i).append(".137Z\n")
                    .append("#EXTINF:2.000,").append(titles[i]).append('\n')
                    .append("https://edge.ttvnw.net/v1/segment/").append(titles[i]).append(live >= 0 ? live + i : media + i).append(".ts\n");
        }
        return out.append("#EXT-X-TWITCH-PREFETCH:https://edge.ttvnw.net/v1/segment/next.ts\n").toString();
    }

    @Test
    public void segmentsAreNumberedByTheStreamAndAdsAreFoundByTheirTitles() {
        Playlist playlist = Playlist.read(media(500, 1000, "live", "live", "Amazon|123", "Amazon|124"));
        assertEquals(4, playlist.segments.size());
        assertEquals(1000, playlist.segments.get(0).sequence);
        assertEquals(1003, playlist.last());
        assertTrue(playlist.adAfter(1001));
        assertFalse(playlist.adAfter(1003));
        assertTrue(playlist.hasAd());
        assertEquals(Collections.singletonList("#EXT-X-TWITCH-PREFETCH:https://edge.ttvnw.net/v1/segment/next.ts"), playlist.tail);
        Playlist plain = Playlist.read(media(7, -1, "live", ""));
        assertEquals(8, plain.last());
        assertFalse(plain.hasAd());
        assertEquals(-1, Playlist.read("#EXTM3U\n").last());
    }

    @Test
    public void aRealPrerollIsNumberedFromWhereTheStreamComesBack() {
        Playlist preroll = Playlist.read(StitchedAdsTest.captured(0, "site"));
        assertTrue(preroll.hasAd());
        assertFalse(preroll.segments.get(0).numbered);
        assertTrue(preroll.adAfter(Long.MAX_VALUE));
        Playlist ending = Playlist.read(StitchedAdsTest.captured(26, "site"));
        Playlist.Segment back = ending.segments.get(16);
        assertEquals("live", back.title);
        assertEquals(70386, back.sequence);
        assertEquals("Amazon|1", ending.segments.get(15).title);
        assertEquals(70385, ending.lastAd());
        assertTrue(ending.segments.get(0).numbered);
        assertFalse(ending.adAfter(70386));
        Playlist after = Playlist.read(StitchedAdsTest.captured(27, "site"));
        assertEquals(70387, after.segments.get(0).sequence);
        assertEquals(-1, after.lastAd());
    }

    @Test
    public void cuttingTheRecordedPrerollAdvancesTheWindowClockByItsExactDuration() {
        // The 16 ad segments last 30.235s. Twitch's own untrimmed poll 27 starts one live segment later.
        String elapsed = "#EXT-X-TWITCH-ELAPSED-SECS:";
        for (int poll = 13; poll <= 26; poll++) {
            Playlist playlist = Playlist.read(StitchedAdsTest.captured(poll, "site"));
            String live = playlist.serve(70386, new TreeSet<>(), Collections.emptySet(), true, true);
            assertTrue("poll " + poll, live.contains(elapsed + "140772.235\n"));
            assertFalse(live.contains(elapsed + "140742.000\n"));
            assertTrue(live.contains("#EXT-X-TWITCH-TOTAL-SECS:" + (140772 + 2 * (playlist.last() - 70385)) + ".235\n"));
            assertTrue(playlist.serve(0, new TreeSet<>(), Collections.emptySet(), false, false)
                    .contains(elapsed + "140742.000\n"));
        }
        String later = Playlist.read(StitchedAdsTest.captured(26, "site")).serve(70387, new TreeSet<>(), Collections.emptySet(), true, false);
        assertTrue(later.contains(elapsed + "140774.235\n"));
        assertTrue(Playlist.read(StitchedAdsTest.captured(27, "site")).head.contains(elapsed + "140774.235"));
    }

    @Test
    public void anInvalidTimeLeavesTheOriginalWindowClockIntact() {
        String elapsed = "#EXT-X-TWITCH-ELAPSED-SECS:82.100\n";
        String text = media(0, 100, "Amazon|1", "Amazon|2", "live").replace("#EXTM3U\n", "#EXTM3U\n" + elapsed);
        for (String invalid : Arrays.asList("#EXTINF:NaN,Amazon|1", "#EXTINF:1e999,Amazon|1", "")) {
            Playlist broken = Playlist.read(text.replace("#EXTINF:2.000,Amazon|1", invalid));
            assertTrue(broken.serve(102, new TreeSet<>(), Collections.emptySet(), true, true).contains(elapsed));
        }
        Playlist broken = Playlist.read(text.replace("82.100", "invalid"));
        assertTrue(broken.serve(102, new TreeSet<>(), Collections.emptySet(), true, true)
                .contains("#EXT-X-TWITCH-ELAPSED-SECS:invalid\n"));
    }

    @Test
    public void anotherSessionIsServedUnderTheStreamsNumbersWithoutItsSessionOrAdCues() {
        String served = Playlist.read(media(42, 1000, "live", "live", "live")).serve(1001, new TreeSet<>(), Collections.emptySet(), true, true);
        assertTrue(served.contains("#EXT-X-MEDIA-SEQUENCE:1001\n#EXT-X-TWITCH-LIVE-SEQUENCE:1001\n"));
        assertFalse(served.contains("segment/live1000.ts"));
        assertTrue(served.contains("segment/live1001.ts"));
        assertFalse(served.contains("twitch-session"));
        assertFalse(served.contains("twitch-assignment"));
        assertFalse("foreign backup session never overwrites viewer's signed-in trigger URL", served.contains("twitch-trigger"));
        assertTrue(served.contains("X-TV-TWITCH-STREAM-SOURCE=\"live\""));
        assertTrue(served.endsWith("#EXT-X-TWITCH-PREFETCH:https://edge.ttvnw.net/v1/segment/next.ts\n"));
        assertFalse(served.contains("DISCONTINUITY"));
    }

    @Test
    public void theSessionsOwnPlaylistKeepsItsAdCuesWhileItsAdsAreServed() {
        Playlist ads = Playlist.read(media(1000, 1000, "live", "Amazon|1"));
        String kept = ads.serve(0, new TreeSet<>(), Collections.emptySet(), false, false);
        assertTrue(kept.contains("twitch-stitched-ad"));
        assertTrue(kept.contains("twitch-session"));
        assertTrue(kept.contains("twitch-trigger"));
        String gone = ads.serve(0, new TreeSet<>(), Collections.emptySet(), true, false);
        assertFalse(gone.contains("twitch-stitched-ad"));
        assertFalse(gone.contains("twitch-ad-quartile"));
        assertFalse(gone.contains("X-TV-TWITCH-STREAM-SOURCE=\"Amazon\""));
        assertTrue(gone.contains("twitch-assignment"));
        assertTrue("viewer's own signed-in watch-time trigger URL stays intact on own session", gone.contains("twitch-trigger"));
        assertFalse(Playlist.dropped("#EXT-X-DATERANGE:ID=\"x\",START-DATE=\"2026\"", true, true));
        assertFalse(Playlist.dropped("#EXT-X-DATERANGE:ID=\"x\",CLASS=\"twitch-stream-source\"", true, false));
    }

    @Test
    public void aChangeOfPictureSizeIsMarkedAndCountedOnceItLeaves() {
        Playlist playlist = Playlist.read(media(1000, 1000, "live", "live", "live"));
        String marked = playlist.serve(0, new TreeSet<>(Arrays.asList(999L, 1001L)), Collections.emptySet(), true, false);
        assertTrue(marked.contains("#EXT-X-MEDIA-SEQUENCE:1000\n#EXT-X-DISCONTINUITY-SEQUENCE:1\n"));
        assertTrue(marked.contains("#EXT-X-DISCONTINUITY\n#EXT-X-DATERANGE") || marked.contains("#EXT-X-DISCONTINUITY\n#EXT-X-PROGRAM-DATE-TIME:2026-11-26T15:01:12"));
        // Twitch's own discontinuities (around its ads) are kept while its ads are, and the ones it says have
        // left still count; without the ads they go.
        Playlist own = Playlist.read("#EXTM3U\n#EXT-X-MEDIA-SEQUENCE:5\n#EXT-X-DISCONTINUITY-SEQUENCE:2\n#EXT-X-DISCONTINUITY\n#EXTINF:2.000,live\nhttps://a/5.ts\n");
        assertEquals(2, own.discontinuities);
        String served = own.serve(0, new TreeSet<>(Collections.singletonList(4L)), Collections.emptySet(), false, false);
        assertTrue(served.contains("#EXT-X-DISCONTINUITY-SEQUENCE:3\n#EXT-X-DISCONTINUITY\n#EXTINF"));
        String clean = own.serve(0, new TreeSet<>(Collections.singletonList(4L)), Collections.emptySet(), true, false);
        assertTrue(clean.contains("#EXT-X-MEDIA-SEQUENCE:5\n#EXT-X-DISCONTINUITY-SEQUENCE:1\n#EXTINF"));
        // A window past the playlist's end starts after its last segment.
        assertTrue(own.serve(9, new TreeSet<>(), Collections.emptySet(), true, false).contains("#EXT-X-MEDIA-SEQUENCE:9\n"));
    }

    @Test
    public void aMasterGivesItsRenditionsAndTheOneMostLikeAnother() {
        Master master = Master.read("#EXTM3U\n"
                + "#EXT-X-MEDIA:TYPE=VIDEO,GROUP-ID=\"chunked\",NAME=\"1080p60 (source)\"\n"
                + "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,CODECS=\"avc1\",VIDEO=\"chunked\",FRAME-RATE=60.000\n"
                + "https://p/1080.m3u8\n"
                + "#EXT-X-STREAM-INF:BANDWIDTH=3422999,RESOLUTION=1280x720,VIDEO=\"720p60\"\n"
                + "https://p/720.m3u8\n"
                + "#EXT-X-STREAM-INF:BANDWIDTH=3000000,RESOLUTION=1280x720,VIDEO=\"720p30\"\n"
                + "https://p/720b.m3u8\n"
                + "#EXT-X-STREAM-INF:BANDWIDTH=160000,CODECS=\"mp4a.40.2\",VIDEO=\"audio_only\"\n"
                + "https://p/audio.m3u8\n");
        assertEquals(4, master.variants.size());
        Master.Variant source = master.variants.get(0);
        assertEquals("https://p/1080.m3u8", source.url);
        assertEquals(1080, source.height);
        assertEquals("chunked", source.video);
        assertSame(source, master.like(new Master.Variant("x", "chunked", 0, 0, "")));
        Master small = Master.read("#EXT-X-STREAM-INF:BANDWIDTH=630000,RESOLUTION=640x360,VIDEO=\"360p30\"\nhttps://q/360.m3u8\n"
                + "#EXT-X-STREAM-INF:BANDWIDTH=230000,RESOLUTION=284x160,VIDEO=\"160p30\"\nhttps://q/160.m3u8\n"
                + "#EXT-X-STREAM-INF:BANDWIDTH=160000,VIDEO=\"audio_only\"\nhttps://q/audio.m3u8\n");
        assertEquals("https://q/360.m3u8", small.like(source).url);
        assertEquals("https://p/720.m3u8", master.like(new Master.Variant("x", "", 720, 0, "")).url);
        assertEquals("https://q/audio.m3u8", small.like(new Master.Variant("x", "audio_only", 0, 0, "")).url);
        assertNull(Master.read("").like(source));

        // Codec parsing & codec-compatible variant selection (Enhanced Broadcasting HEVC / AV1 vs H.264).
        assertEquals("avc1", Master.videoCodec("avc3.64002a,mp4a.40.2"));
        assertEquals("hevc", Master.videoCodec("hev1.1.6.L120.90,mp4a.40.2"));
        assertEquals("hevc", Master.videoCodec("hvc1.1.6.L120.90"));
        assertEquals("av01", Master.videoCodec("av01.0.08M.08,mp4a.40.2"));
        assertEquals("", Master.videoCodec("mp4a.40.2"));
        assertEquals("", new Master.Variant("u", "", 1080, 0, null).codec);
        Master mixed = Master.read("#EXTM3U\n"
                + "#EXT-X-STREAM-INF:BANDWIDTH=8000000,RESOLUTION=2560x1440,CODECS=\"hvc1.1.6.L120.90,mp4a.40.2\",VIDEO=\"chunked\"\nhttps://p/1440hevc.m3u8\n"
                + "#EXT-X-STREAM-INF:BANDWIDTH=6000000,RESOLUTION=1920x1080,CODECS=\"avc1.64002a,mp4a.40.2\",VIDEO=\"1080p60\"\nhttps://p/1080avc.m3u8\n");
        Master.Variant wantedAvc = new Master.Variant("x", "chunked", 1080, 6000000, "avc1");
        assertEquals("prefers matching video codec family over mismatched codec with same name",
                "https://p/1080avc.m3u8", mixed.like(wantedAvc).url);
        Master.Variant wantedAv1 = new Master.Variant("x", "chunked", 1440, 8000000, "av01");
        assertEquals("falls back to closest variant when no matching codec exists",
                "https://p/1440hevc.m3u8", mixed.like(wantedAv1).url);

        // Carrying #EXT-X-MAP across sliced segments for fMP4 (HEVC/AV1) playlists.
        String fmp4 = "#EXTM3U\n#EXT-X-VERSION:6\n#EXT-X-TARGETDURATION:2\n#EXT-X-MEDIA-SEQUENCE:10\n#EXT-X-TWITCH-LIVE-SEQUENCE:10\n"
                + "#EXT-X-PROGRAM-DATE-TIME:2026-11-26T15:01:10.000Z\n#EXT-X-MAP:URI=\"https://edge.ttvnw.net/init.mp4\"\n#EXTINF:2.000,live\nhttps://edge.ttvnw.net/10.m4s\n"
                + "#EXT-X-PROGRAM-DATE-TIME:2026-11-26T15:01:12.000Z\n#EXTINF:2.000,live\nhttps://edge.ttvnw.net/11.m4s\n"
                + "#EXT-X-PROGRAM-DATE-TIME:2026-11-26T15:01:14.000Z\n#EXT-X-MAP:URI=\"https://edge.ttvnw.net/init2.mp4\"\n#EXTINF:2.000,live\nhttps://edge.ttvnw.net/12.m4s\n";
        String sliced = Playlist.read(fmp4).serve(11, new TreeSet<>(), Collections.emptySet(), true, false);
        assertTrue("carried init segment is emitted before first kept segment", sliced.contains("#EXT-X-MAP:URI=\"https://edge.ttvnw.net/init.mp4\"\n#EXT-X-PROGRAM-DATE-TIME:2026-11-26T15:01:12"));
        String slicedWithOwnMap = Playlist.read(fmp4).serve(12, new TreeSet<>(), Collections.emptySet(), true, false);
        assertFalse("old carried map is not emitted when first kept segment already has its own MAP",
                slicedWithOwnMap.contains("init.mp4"));
        assertTrue(slicedWithOwnMap.contains("init2.mp4"));

        // Ad fMP4 #EXT-X-MAP (even when placed before PROGRAM-DATE-TIME) must NOT leak onto subsequent live TS segments,
        // and a #EXT-X-DISCONTINUITY resets carriedMap.
        String adFmp4ToLiveTs = "#EXTM3U\n#EXT-X-VERSION:6\n#EXT-X-TARGETDURATION:2\n#EXT-X-MEDIA-SEQUENCE:10\n#EXT-X-TWITCH-LIVE-SEQUENCE:10\n"
                + "#EXT-X-MAP:URI=\"https://ad.example/ad-init.mp4\"\n#EXT-X-PROGRAM-DATE-TIME:2026-11-26T15:01:10.000Z\n#EXTINF:2.000,Amazon|1\nhttps://ad.example/10.m4s\n"
                + "#EXT-X-DISCONTINUITY\n#EXT-X-PROGRAM-DATE-TIME:2026-11-26T15:01:12.000Z\n#EXTINF:2.000,live\nhttps://edge.ttvnw.net/11.ts\n";
        String liveAfterAd = Playlist.read(adFmp4ToLiveTs).serve(11, new TreeSet<>(), Collections.emptySet(), true, false);
        assertFalse("ad init MAP never leaks into live TS segment", liveAfterAd.contains("ad-init.mp4"));

        // Skipped live fMP4 -> skipped discontinuity -> live TS: carriedMap is cleared across the skipped discontinuity.
        String liveDiscTs = "#EXTM3U\n#EXT-X-VERSION:6\n#EXT-X-TARGETDURATION:2\n#EXT-X-MEDIA-SEQUENCE:10\n#EXT-X-TWITCH-LIVE-SEQUENCE:10\n"
                + "#EXT-X-MAP:URI=\"https://edge.ttvnw.net/old-init.mp4\"\n#EXTINF:2.000,live\nhttps://edge.ttvnw.net/10.m4s\n"
                + "#EXT-X-DISCONTINUITY\n#EXTINF:2.000,live\nhttps://edge.ttvnw.net/11.ts\n"
                + "#EXTINF:2.000,live\nhttps://edge.ttvnw.net/12.ts\n";
        assertFalse("discontinuity on first kept segment blocks stale carried MAP",
                Playlist.read(liveDiscTs).serve(11, new TreeSet<>(), Collections.emptySet(), true, false).contains("old-init.mp4"));
        assertFalse("discontinuity in skipped segment clears carried MAP",
                Playlist.read(liveDiscTs).serve(12, new TreeSet<>(), Collections.emptySet(), true, false).contains("old-init.mp4"));
        // Even with withoutAds=false, a skipped ad MAP before a discontinuity does not leak.
        assertFalse(Playlist.read(adFmp4ToLiveTs).serve(11, new TreeSet<>(), Collections.emptySet(), false, false).contains("ad-init.mp4"));

        // When breaks inserts #EXT-X-DISCONTINUITY on the first kept segment, carriedMap follows right after #EXT-X-DISCONTINUITY.
        String slicedWithBreak = Playlist.read(fmp4).serve(11, new TreeSet<>(Collections.singletonList(11L)), Collections.emptySet(), true, false);
        assertTrue("carried MAP is emitted immediately after synthetic discontinuity",
                slicedWithBreak.contains("#EXT-X-DISCONTINUITY\n#EXT-X-MAP:URI=\"https://edge.ttvnw.net/init.mp4\"\n"));

        // A skipped segment with #EXT-X-DISCONTINUITY followed by a new live #EXT-X-MAP carries the new MAP to the next kept segment.
        String discThenNewMap = "#EXTM3U\n#EXT-X-VERSION:6\n#EXT-X-TARGETDURATION:2\n#EXT-X-MEDIA-SEQUENCE:10\n#EXT-X-TWITCH-LIVE-SEQUENCE:10\n"
                + "#EXT-X-MAP:URI=\"https://ad.example/ad-init.mp4\"\n#EXTINF:2.000,Amazon|1\nhttps://ad.example/10.m4s\n"
                + "#EXT-X-DISCONTINUITY\n#EXT-X-MAP:URI=\"https://edge.ttvnw.net/live-init.mp4\"\n#EXTINF:2.000,live\nhttps://edge.ttvnw.net/11.m4s\n"
                + "#EXTINF:2.000,live\nhttps://edge.ttvnw.net/12.m4s\n";
        String carriedNew = Playlist.read(discThenNewMap).serve(12, new TreeSet<>(), Collections.emptySet(), true, false);
        assertFalse(carriedNew.contains("ad-init.mp4"));
        assertTrue(carriedNew.contains("#EXT-X-MAP:URI=\"https://edge.ttvnw.net/live-init.mp4\"\n#EXTINF:2.000,live\nhttps://edge.ttvnw.net/12.m4s"));
    }

    @Test
    public void aPlaylistWhoseAdBreakJustEndedIsCleanAsSoonAsLiveSegmentsFollowItsAdsAndMidBreakRescueStampsALiveCue() {
        Playlist clean = Playlist.read(media(10, 100, "live", "live"));
        assertTrue(clean.cleanAfter(-1, -1));
        assertTrue(clean.cleanAfter(100, 101));
        assertFalse("empty 0-segment playlist is never clean", Playlist.read("#EXTM3U\n#EXT-X-MEDIA-SEQUENCE:100\n").cleanAfter(-1, -1));
        assertFalse("stale ad-free playlist entirely behind first is rejected", clean.cleanAfter(102, 105));

        Playlist preroll = Playlist.read(StitchedAdsTest.captured(0, "site"));
        assertFalse("unfinished unnumbered preroll has no live segments yet", preroll.cleanAfter(-1, -1));

        Playlist enteringMidroll = Playlist.read(media(10, 100, "live", "Amazon|1", "Amazon|2"));
        assertFalse("ads at the end of the window mean the break is still ongoing", enteringMidroll.cleanAfter(100, 99));

        Playlist breakJustEnded = Playlist.read(StitchedAdsTest.captured(13, "site"));
        assertTrue("numbered live segment 70386 after ad 70385 is ready immediately", breakJustEnded.cleanAfter(-1, -1));
        assertFalse("already served 70386 needs a newer live segment when choosing a candidate", breakJustEnded.cleanAfter(70386, 70386));
        assertTrue("an already-open backup reloading 1.3s later before 70387 is published stays clean", breakJustEnded.cleanReload(70386));
        // 013-site already has its own twitch-stream-source=live cue on segment 70386: liveCues does not duplicate it.
        String nativeBoundary = breakJustEnded.serve(70386, new TreeSet<>(Collections.singletonList(70386L)), Collections.singleton(70386L), true, true);
        assertEquals(nativeBoundary.indexOf("X-TV-TWITCH-STREAM-SOURCE=\"live\""),
                nativeBoundary.lastIndexOf("X-TV-TWITCH-STREAM-SOURCE=\"live\""));

        // A clean foreign playlist rescued mid-break gets a twitch-stream-source=live cue stamped on the boundary segment across reloads.
        Playlist multi = Playlist.read(media(10, 100, "live", "live", "live"));
        String rescued = multi.serve(101, new TreeSet<>(Collections.singletonList(101L)), Collections.singleton(101L), true, true);
        assertTrue(rescued.contains("ID=\"source-live-101\",CLASS=\"twitch-stream-source\",START-DATE=\"2026-11-26T15:01:12.137Z\",END-ON-NEXT=YES,X-TV-TWITCH-STREAM-SOURCE=\"live\"\n#EXT-X-DISCONTINUITY\n"));
        assertFalse("only the boundary segment carries the synthetic cue", rescued.contains("ID=\"source-live-102\""));

        // A bare playlist without PROGRAM-DATE-TIME still serves cleanly on liveCues without crashing.
        Playlist bare = Playlist.read("#EXTM3U\n#EXT-X-MEDIA-SEQUENCE:5\n#EXT-X-TWITCH-LIVE-SEQUENCE:5\n#EXT-X-DATERANGE:ID=\"other\",CLASS=\"timestamp\"\n#EXTINF:2.000,live\nhttps://a/5.ts\n");
        String bareServed = bare.serve(5, new TreeSet<>(), Collections.singleton(5L), true, true);
        assertFalse(bareServed.contains("source-live-5"));
        assertNull(Playlist.programDateTime(bare.segments.get(0)));
        assertFalse(Playlist.hasLiveSourceCue(bare.segments.get(0)));
        Playlist oddCue = Playlist.read("#EXTM3U\n#EXT-X-MEDIA-SEQUENCE:5\n#EXT-X-DATERANGE:ID=\"s\",CLASS=\"twitch-stream-source\",X-TV-TWITCH-STREAM-SOURCE=\"ad\"\n#EXTINF:2.000,live\nhttps://a/5.ts\n");
        assertFalse(Playlist.hasLiveSourceCue(oddCue.segments.get(0)));

        // hasSegmentsFrom, canResume, and ended (#EXT-X-ENDLIST) protect against premature return / 0-segment playlists.
        assertTrue(clean.hasSegmentsFrom(101));
        assertFalse(clean.hasSegmentsFrom(102));
        assertFalse(preroll.canResume(70386, 70388));
        assertTrue("breakJustEnded (live 70386) resumes when served <= 70386", breakJustEnded.canResume(70386, 70386));
        assertFalse("breakJustEnded (live 70386) waits while backup is already ahead at 70388", breakJustEnded.canResume(70386, 70388));
        assertFalse("breakJustEnded cannot resume if first is already past its last live segment", breakJustEnded.canResume(70387, 70388));
        assertTrue("pure live playlist without ads can resume as soon as live segments exist at/past first", clean.canResume(100, 105));
        Playlist ended = Playlist.read(media(10, 100, "live") + "#EXT-X-ENDLIST\n");
        assertTrue(ended.ended);
        assertFalse("ended backup playlist (#EXT-X-ENDLIST) is never accepted as clean", ended.cleanAfter(-1, -1));
        assertFalse("cleanReload rejects empty, ended, unnumbered preroll, ongoing midroll, or stale playlists",
                Playlist.read("#EXTM3U\n").cleanReload(0) || ended.cleanReload(0) || preroll.cleanReload(0)
                        || enteringMidroll.cleanReload(100) || clean.cleanReload(105) || breakJustEnded.cleanReload(70387));
        assertTrue("cleanReload accepts ad-free playlist with segments at/past first", clean.cleanReload(100));

        // Mid-roll fallback after backup loss: when first advances past the ad's start segment, the dropped segment's
        // twitch-stitched-ad DATERANGE is carried onto the first kept ad segment so A2 still mutes/covers the ad,
        // unless that kept segment is already live, already has its own ad cue, or a dropped live segment intervened.
        String midroll = "#EXTM3U\n"
                + "#EXT-X-VERSION:3\n"
                + "#EXT-X-TARGETDURATION:2\n"
                + "#EXT-X-MEDIA-SEQUENCE:100\n"
                + "#EXT-X-TWITCH-LIVE-SEQUENCE:100\n"
                + "#EXT-X-PROGRAM-DATE-TIME:2026-12-17T23:07:38.000Z\n"
                + "#EXTINF:2.000,live\nhttps://s/100.ts\n"
                + "#EXT-X-DATERANGE:ID=\"stitched-ad-1\",CLASS=\"twitch-stitched-ad\",START-DATE=\"2026-12-17T23:07:40.000Z\",DURATION=30.000\n"
                + "#EXT-X-DISCONTINUITY\n"
                + "#EXT-X-PROGRAM-DATE-TIME:2026-12-17T23:07:40.000Z\n"
                + "#EXTINF:2.000,Amazon|1\nhttps://s/101.ts\n"
                + "#EXT-X-PROGRAM-DATE-TIME:2026-12-17T23:07:42.000Z\n"
                + "#EXTINF:2.000,Amazon|2\nhttps://s/102.ts\n"
                + "#EXT-X-DATERANGE:ID=\"stitched-ad-2\",CLASS=\"twitch-stitched-ad\",START-DATE=\"2026-12-17T23:07:44.000Z\",DURATION=15.000\n"
                + "#EXT-X-PROGRAM-DATE-TIME:2026-12-17T23:07:44.000Z\n"
                + "#EXTINF:2.000,Amazon|3\nhttps://s/103.ts\n"
                + "#EXT-X-PROGRAM-DATE-TIME:2026-12-17T23:07:46.000Z\n"
                + "#EXTINF:2.000,live\nhttps://s/104.ts\n";
        Playlist mid = Playlist.read(midroll);
        String carried = mid.serve(102, new TreeSet<>(), Collections.emptySet(), false, false);
        assertTrue("carried stitched-ad cue reaches IVS when first skips segment 101", carried.contains("ID=\"stitched-ad-1\""));
        assertTrue("carried cue sits before segment 102", carried.indexOf("ID=\"stitched-ad-1\"") < carried.indexOf("https://s/102.ts"));
        String nextAdOwnCue = mid.serve(103, new TreeSet<>(), Collections.emptySet(), false, false);
        assertFalse("kept segment with its own stitched-ad cue does not duplicate the earlier ad's cue",
                nextAdOwnCue.contains("ID=\"stitched-ad-1\""));
        assertTrue(nextAdOwnCue.contains("ID=\"stitched-ad-2\""));
        String backToLive = mid.serve(104, new TreeSet<>(), Collections.emptySet(), false, false);
        assertFalse("live kept segment does not receive carried stitched-ad cue", backToLive.contains("CLASS=\"twitch-stitched-ad\""));
        // If a dropped live segment follows a dropped ad segment, carriedAdCue is cleared before a later ad.
        String twoBreaks = "#EXTM3U\n#EXT-X-MEDIA-SEQUENCE:199\n#EXT-X-TWITCH-LIVE-SEQUENCE:199\n"
                + "#EXTINF:2.000,live\nhttps://s/199.ts\n"
                + "#EXT-X-DATERANGE:ID=\"old-ad\",CLASS=\"twitch-stitched-ad\",START-DATE=\"2026-12-17T23:00:00.000Z\"\n"
                + "#EXTINF:2.000,Amazon|1\nhttps://s/200.ts\n"
                + "#EXTINF:2.000,live\nhttps://s/201.ts\n"
                + "#EXTINF:2.000,Amazon|2\nhttps://s/202.ts\n";
        String clearedAfterLive = Playlist.read(twoBreaks).serve(202, new TreeSet<>(), Collections.emptySet(), false, false);
        assertFalse("a dropped live segment clears any earlier carried ad cue", clearedAfterLive.contains("ID=\"old-ad\""));
    }

    @Test
    public void aServerAndPlayerBoundaryAtTheSameSegmentOnlyResetsTheDecoderOnce() {
        String boundary = "#EXT-X-DISCONTINUITY\n";
        for (boolean clean : new boolean[]{false, true}) {
            String raw = media(10, 52, clean ? "live" : "Amazon|1");
            String marked = raw.replace("#EXT-X-PROGRAM-DATE-TIME:", boundary + "#EXT-X-PROGRAM-DATE-TIME:");
            for (String source : new String[]{raw, marked}) {
                String output = Playlist.read(source).serve(52, Collections.singleton(52L), Collections.emptySet(), clean, false);
                assertEquals(1, Collections.frequency(Arrays.asList(output.split("\n")), "#EXT-X-DISCONTINUITY"));
                assertTrue(output.indexOf(boundary) < output.indexOf("#EXTINF:"));
            }
        }
    }
}
