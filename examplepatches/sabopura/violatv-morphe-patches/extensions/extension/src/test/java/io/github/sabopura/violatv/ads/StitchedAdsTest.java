package io.github.sabopura.violatv.ads;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import com.amazonaws.ivs.net.ByteBufferConsumer;
import com.amazonaws.ivs.net.Request;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.zip.GZIPOutputStream;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/** A stream's ads are played from a second session without ads, under the stream's numbers, and the player goes back after. */
public class StitchedAdsTest {
    private static final String USHER = "https://usher.ttvnw.net/api/channel/hls/cohhcarnage.m3u8?allow_source=true&token=MINE&sig=abc&play_session_id=1&p=5";
    private static final String MAIN_1080 = "https://apn11.playlist.ttvnw.net/v1/playlist/main1080.m3u8";
    private static final String FEED_1080 = "https://apn11.playlist.ttvnw.net/v1/playlist/feed1080.m3u8";
    private static final String FRONT_1080 = "https://apn11.playlist.ttvnw.net/v1/playlist/front1080.m3u8";
    private static final String PBYP_360 = "https://apn11.playlist.ttvnw.net/v1/playlist/pbyp360.m3u8";
    private static final String MAIN_MASTER = "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + MAIN_1080 + "\n"
            + "#EXT-X-STREAM-INF:BANDWIDTH=630000,RESOLUTION=640x360,VIDEO=\"360p30\"\nhttps://apn11.playlist.ttvnw.net/v1/playlist/main360.m3u8\n";
    /** What the services answer, by address (a GraphQL query by its player type); a missing one fails as a 403 does. */
    private final java.util.Map<String, String> answers = new java.util.HashMap<>();
    private final List<String> asked = new ArrayList<>();

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        io.github.sabopura.violatv.core.Switches.reset();
        io.github.sabopura.violatv.Fields.proxyUnchecked();
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        switches(true);
        io.github.sabopura.violatv.core.Switches.list(Features.LIST_ADS_SUPPORT_CHANNELS_CHANNELS);
        StitchedAds.RENDITIONS.clear();
        StitchedAds.avoidedAt = 0;
        StitchedAds.AVOIDED_ON.clear();
        StitchedAds.lastWinnerType = null;
        StitchedAds.lastWinnerAt = 0;
        StitchedAds.PLAYER_AD_EPOCH.clear();
    }

    private static void switches(boolean on) throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.ADS_STITCHED] = on;
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    /** How long each answer takes, in milliseconds (a slow network). */
    private long slow;

    private String answer(String url, String post) throws IOException {
        try {
            Thread.sleep(slow);
        } catch (InterruptedException woken) {
            Thread.currentThread().interrupt();
        }
        String key;
        if (post == null) {
            key = url.replaceAll("play_session_id=\\w+", "play_session_id=new");
        } else {
            key = "gql:unknown";
            for (String type : StitchedAds.BACKUP_TYPES) {
                String playerType = StitchedAds.playerTypeOf(type);
                String platform = StitchedAds.platformFor(type);
                if (post.contains("playerType: \\\"" + playerType + "\\\"") && post.contains("platform: \\\"" + platform + "\\\"")) {
                    key = "gql:" + type;
                    break;
                }
            }
        }
        asked.add(key);
        String answer = answers.get(key);
        if (answer == null) throw new IOException(url + " answered 403");
        return answer;
    }

    private static String token(String value) {
        return "{\"data\":{\"streamPlaybackAccessToken\":{\"value\":\"" + value + "\",\"signature\":\"s" + value + "\"}}}";
    }

    private static String backupUsher(String token) {
        return "https://usher.ttvnw.net/api/channel/hls/cohhcarnage.m3u8?allow_source=true&p=5&token=" + token + "&sig=s" + token + "&play_session_id=new";
    }

    /** IVS reads [body] at [url] through the hooked consumer; what the player got, or null when IVS was left to read it. */
    private Request play(String url, byte[] body) {
        Request request = new Request(url);
        try (MockedStatic<StitchedAds> ads = mockStatic(StitchedAds.class, CALLS_REAL_METHODS)) {
            ads.when(() -> StitchedAds.urlOf(any())).thenAnswer(call -> ((Request) call.getArgument(0)).url);
            ads.when(() -> StitchedAds.lockOf(any())).thenAnswer(call -> ((Request) call.getArgument(0)).lock);
            ads.when(() -> StitchedAds.cancelled(any())).thenAnswer(call -> ((Request) call.getArgument(0)).cancelled);
            ads.when(() -> StitchedAds.fetchText(anyString(), any())).thenAnswer(call -> answer(call.getArgument(0), call.getArgument(1)));
            ads.when(() -> StitchedAds.fetchText(anyString(), any(), org.mockito.ArgumentMatchers.anyInt(), org.mockito.ArgumentMatchers.anyLong()))
                    .thenAnswer(call -> answer(call.getArgument(0), call.getArgument(1)));
            ads.when(() -> StitchedAds.fetchText(anyString(), any(), org.mockito.ArgumentMatchers.anyInt(), org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.anyBoolean()))
                    .thenAnswer(call -> answer(call.getArgument(0), call.getArgument(1)));
            boolean taken = StitchedAds.consume(ByteBufferConsumer.of(request, ByteBufferConsumer.provider(body, 7000, null)), request.callback());
            return taken ? request : null;
        }
    }

    private String played(String url, String body) {
        Request request = play(url, body.getBytes(StandardCharsets.UTF_8));
        if (request == null) return null;
        assertEquals(Boolean.TRUE, request.lasts.get(request.lasts.size() - 1));
        return new String(request.body.toByteArray(), StandardCharsets.UTF_8);
    }

    @Test
    public void aBreakIsPlayedFromASessionWithoutAdsAndThePlayerGoesBackAfter() {
        assertEquals(MAIN_MASTER, played(USHER, MAIN_MASTER));
        assertEquals(2, StitchedAds.RENDITIONS.size());
        String live = PlaylistTest.media(1000, 1000, "live", "live", "live");
        assertEquals(live, played(MAIN_1080, live));
        assertTrue(asked.isEmpty());
        assertFalse("no break was avoided yet", StitchedAds.avoiding());

        answers.put("gql:mobile_feed", token("FEED"));
        answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
        answers.put(FEED_1080, PlaylistTest.media(77, 1001, "live", "live", "live", "live"));
        String served = played(MAIN_1080, PlaylistTest.media(1001, 1001, "live", "live", "Amazon|1", "Amazon|2"));
        assertTrue(served.contains("#EXT-X-MEDIA-SEQUENCE:1001\n"));
        assertTrue(served.contains("segment/live1004.ts"));
        assertFalse(served.contains("Amazon"));
        assertFalse(served.contains("twitch-assignment"));
        assertFalse(served.contains("DISCONTINUITY"));
        assertEquals(Arrays.asList("gql:mobile_feed", backupUsher("FEED"), FEED_1080), asked);
        assertTrue("a break is being avoided (A9 reads it)", StitchedAds.avoiding());
        assertTrue("on its channel", StitchedAds.avoiding(StitchedAds.channelOf(USHER)));
        assertFalse(StitchedAds.avoiding("someone_else"));
        StitchedAds.avoidedAt = StitchedAds.now() - StitchedAds.AVOIDING_MILLIS;
        assertFalse("the last one served long ago", StitchedAds.avoiding());

        // The break goes on: the open session serves it.
        answers.put(FEED_1080, PlaylistTest.media(78, 1002, "live", "live", "live", "live"));
        assertTrue(played(MAIN_1080, PlaylistTest.media(1002, 1002, "Amazon|1", "Amazon|2", "Amazon|3", "Amazon|4")).contains("segment/live1005.ts"));
        assertEquals(4, asked.size());

        // The stream is back: the player's own session, still under the stream's numbers.
        String back = played(MAIN_1080, PlaylistTest.media(2000, 1004, "Amazon|3", "live", "live"));
        // The ad the player already has the stream for (1004) is not served again.
        assertTrue(back.contains("#EXT-X-MEDIA-SEQUENCE:1005\n#EXT-X-TWITCH-LIVE-SEQUENCE:1005\n"));
        assertTrue(back.contains("twitch-session"));
        assertFalse(back.contains("twitch-stitched-ad"));
        assertEquals(4, asked.size());
    }

    /** A playlist of the real preroll captured from Twitch on 2026-11-27 (stitched/preroll), [source] "site" or "feed". */
    static String captured(int poll, String source) {
        try (java.io.InputStream in = StitchedAdsTest.class.getClassLoader().getResourceAsStream(String.format("stitched/preroll/%03d-%s.m3u8", poll, source))) {
            return new String(StitchedAds.all(in, StitchedAds.MOST), StandardCharsets.UTF_8);
        } catch (IOException missing) {
            throw new AssertionError(missing);
        }
    }

    @Test
    public void aRealPrerollIsPlayedFromTheSecondSessionAndThePlayerGoesBackWhenTheStreamDoes() {
        played(USHER, MAIN_MASTER);
        answers.put("gql:mobile_feed", token("FEED"));
        answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
        long start = -1;
        long last = -1;
        int fromFeed = 0;
        for (int poll = 0; poll < 30; poll++) {
            answers.put(FEED_1080, captured(poll, "feed"));
            String served = played(MAIN_1080, captured(poll, "site"));
            assertFalse("poll " + poll, served.contains("Amazon"));
            assertFalse("poll " + poll, served.contains("twitch-stitched-ad"));
            Playlist playlist = Playlist.read(served);
            long first = playlist.segments.get(0).sequence;
            assertTrue("poll " + poll + " went back to " + first, first >= start);
            assertTrue("poll " + poll + " left a gap after " + last, first <= last + 1 || last < 0);
            for (Playlist.Segment segment : playlist.segments) assertTrue(segment.numbered && segment.title.equals("live"));
            start = first;
            last = Math.max(last, playlist.last());
            // Twitch lists the whole preroll at once and adds the stream behind it; once the player's own session
            // lists the stream past what the player got from the second one (poll 13), it serves the rest.
            if (poll < 13) assertTrue("poll " + poll, served.contains("feed.example") && !served.contains("site.example"));
            else assertTrue("poll " + poll, served.contains("site.example") && !served.contains("feed.example"));
            if (served.contains("feed.example")) fromFeed++;
        }
        assertEquals(13, fromFeed);
        // One second session for the whole break: its permission and its list of qualities, then its playlist each time.
        assertEquals(Arrays.asList("gql:mobile_feed", backupUsher("FEED")), asked.subList(0, 2));
        assertEquals(15, asked.size());
    }

    @Test
    public void aSessionThatGetsAdsTooGivesWayOnTheFirstPollToTheSmallerOneWithAMarkWhereThePictureChanges() {
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(1000, 1000, "live", "live"));
        // mobile_feed gets ads too; popout and frontpage 403; autoplay (360p) is clean: poll #1 serves autoplay without ever leaking ads!
        answers.put("gql:mobile_feed", token("FEED"));
        answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
        answers.put(FEED_1080, PlaylistTest.media(1001, 1001, "live", "Amazon|1", "Amazon|2"));
        answers.put("gql:autoplay", token("PBYP"));
        answers.put(backupUsher("PBYP"), "#EXT-X-STREAM-INF:BANDWIDTH=630000,RESOLUTION=640x360,VIDEO=\"360p30\"\n" + PBYP_360 + "\n");
        answers.put(PBYP_360, PlaylistTest.media(1001, 1001, "live", "live", "live", "live"));
        // The player had up to 1001: the smaller picture starts at 1002 on the very first ad poll, marked, with zero ad cues.
        String small = played(MAIN_1080, PlaylistTest.media(1001, 1001, "live", "Amazon|1", "Amazon|2"));
        assertTrue("ad-bearing mobile_feed moves on to the next full-picture type on the same poll", asked.contains("gql:popout"));
        assertFalse(small.contains("twitch-stitched-ad"));
        assertFalse(small.contains("Amazon"));
        assertTrue(small.contains("#EXT-X-DISCONTINUITY\n#EXT-X-PROGRAM-DATE-TIME:2026-11-26T15:01:12"));
        // Back to the full picture after 1004: marked where it starts, 1005, once that is in the playlist.
        String full = played(MAIN_1080, PlaylistTest.media(1001, 1001, "live", "live", "live"));
        assertTrue(full.contains("#EXT-X-DISCONTINUITY\n#EXT-X-PROGRAM-DATE-TIME:2026-11-26T15:01:12"));
        String later = played(MAIN_1080, PlaylistTest.media(1003, 1003, "live", "live", "live"));
        assertTrue(later.contains("#EXT-X-MEDIA-SEQUENCE:1003\n"));
        assertTrue(later.contains("#EXT-X-DISCONTINUITY\n#EXT-X-PROGRAM-DATE-TIME:2026-11-26T15:01:14"));
        // A window never starts before the last one did.
        assertTrue(played(MAIN_1080, PlaylistTest.media(1002, 1002, "live", "live", "live", "live")).contains("#EXT-X-MEDIA-SEQUENCE:1003\n"));

        // Once the stream was back to live, refused types were cleared: a later mid-roll tries mobile_feed again first!
        answers.put(FEED_1080, PlaylistTest.media(90, 1006, "live", "live", "live"));
        String midroll = played(MAIN_1080, PlaylistTest.media(1006, 1006, "Amazon|1", "Amazon|2"));
        assertFalse(midroll.contains("Amazon"));
        assertEquals("mobile_feed", StitchedAds.RENDITIONS.get(MAIN_1080).stream.backup.type);
    }

    @Test
    public void anOpenBackupSessionThatLaterGetsAdsOrFailsSwitchesImmediatelyToAnotherType() {
        played(USHER, MAIN_MASTER);
        answers.put("gql:mobile_feed", token("FEED"));
        answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
        answers.put(FEED_1080, PlaylistTest.media(50, 1001, "live", "live"));
        assertFalse(played(MAIN_1080, PlaylistTest.media(1001, 1001, "Amazon|1", "Amazon|2")).contains("Amazon"));

        // On poll 2, the open mobile_feed session suddenly brings ads too; frontpage is clean and takes over at once.
        answers.put(FEED_1080, PlaylistTest.media(51, 1002, "Amazon|1", "Amazon|2"));
        answers.put("gql:frontpage", token("FRONT"));
        answers.put(backupUsher("FRONT"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FRONT_1080 + "\n");
        answers.put(FRONT_1080, PlaylistTest.media(61, 1002, "live", "live", "live"));
        String switched = played(MAIN_1080, PlaylistTest.media(1002, 1002, "Amazon|2", "Amazon|3"));
        assertFalse(switched.contains("Amazon"));
        StitchedAds.Stream stream = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
        assertEquals("frontpage", stream.backup.type);

        // On poll 3 (past 1004, which poll 2 already served), frontpage's media playlist 403s, and autoplay takes over.
        answers.remove(FRONT_1080);
        answers.put("gql:autoplay", token("PBYP"));
        answers.put(backupUsher("PBYP"), "#EXT-X-STREAM-INF:BANDWIDTH=630000,RESOLUTION=640x360,VIDEO=\"360p30\"\n" + PBYP_360 + "\n");
        answers.put(PBYP_360, PlaylistTest.media(71, 1005, "live", "live", "live"));
        assertFalse(played(MAIN_1080, PlaylistTest.media(1005, 1005, "Amazon|3", "Amazon|4")).contains("Amazon"));
        assertEquals("autoplay", stream.backup.type);

        // An open backup whose master has no video variant like the player's is dropped too.
        stream.backup = new StitchedAds.Backup("popout", Master.read("#EXT-X-STREAM-INF:BANDWIDTH=160000,VIDEO=\"audio_only\"\nhttps://a/audio.m3u8\n"));
        stream.restUntil = StitchedAds.now() + StitchedAds.REST_MILLIS;
        assertTrue(played(MAIN_1080, PlaylistTest.media(1007, 1007, "Amazon|5", "Amazon|6")).contains("Amazon"));
    }

    @Test
    public void aChannelYouSupportGetsItsAdsAsTwitchServesThem() {
        SupportTest.support("CohhCarnage");
        played(USHER, MAIN_MASTER);
        String ads = PlaylistTest.media(1000, 1000, "live", "Amazon|1");
        assertEquals(ads, played(MAIN_1080, ads));
        ads = PlaylistTest.media(1001, 1001, "Amazon|1", "Amazon|2");
        assertEquals(ads, played(MAIN_1080, ads));
        assertTrue("no second session is asked for", asked.isEmpty());

        // Taken off the list during a break, the next playlist is served from a session without ads.
        SupportTest.support();
        answers.put("gql:mobile_feed", token("FEED"));
        answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
        answers.put(FEED_1080, PlaylistTest.media(77, 1002, "live", "live"));
        assertFalse(played(MAIN_1080, PlaylistTest.media(1002, 1002, "Amazon|2", "Amazon|3")).contains("Amazon"));
        // Back on the list: the ads play again, under the stream's numbers the player now has.
        SupportTest.support("cohhcarnage");
        String served = played(MAIN_1080, PlaylistTest.media(1004, 1004, "Amazon|3", "Amazon|4"));
        assertTrue(served.contains("Amazon"));
        assertEquals(3, asked.size());
    }

    @Test
    public void withoutASessionTheAdsPlayAndAreRetriedAfterRestExpires() {
        played(USHER, MAIN_MASTER);
        String ads = PlaylistTest.media(1000, 1000, "live", "Amazon|1");
        assertEquals(ads, played(MAIN_1080, ads));
        assertEquals(Arrays.asList("gql:mobile_feed", "gql:site-ios", "gql:site-ps5", "gql:popout", "gql:frontpage", "gql:embed",
                "gql:thunderdome", "gql:picture-by-picture", "gql:autoplay"), asked);
        ads = PlaylistTest.media(1001, 1001, "Amazon|1", "Amazon|2");
        assertEquals(ads, played(MAIN_1080, ads));
        assertEquals(StitchedAds.BACKUP_TYPES.length, asked.size());

        // Once the rest period expires, refused types clear and all candidates are tried again (audio-only / empty masters skipped).
        StitchedAds.Stream stream = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
        stream.refused.add("mobile_feed");
        stream.restUntil = StitchedAds.now() - 1;
        answers.put("gql:mobile_feed", token("FEED"));
        answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=160000,VIDEO=\"audio_only\"\nhttps://a/audio.m3u8\n");
        answers.put("gql:frontpage", token("FRONT"));
        answers.put(backupUsher("FRONT"), "#EXTM3U\n");
        ads = PlaylistTest.media(1002, 1002, "Amazon|2", "Amazon|3");
        assertEquals(ads, played(MAIN_1080, ads));
        assertNull(stream.backup);
        assertTrue(stream.restUntil > StitchedAds.now() - 1000);
    }

    @Test
    public void whatIsntAStreamsPlaylistIsLeftToIvs() throws ReflectiveOperationException {
        assertNull(play("https://edge.ttvnw.net/v1/segment/1.ts", new byte[] {1}));
        assertNull(play("https://vod.ttvnw.net/index.m3u8", new byte[] {1}));
        assertNull(play(null, new byte[] {1}));
        switches(false);
        assertNull(play(USHER, MAIN_MASTER.getBytes(StandardCharsets.UTF_8)));
        assertTrue(StitchedAds.RENDITIONS.isEmpty());
        switches(true);
        played(USHER, MAIN_MASTER);
        switches(false);
        assertNull(play(MAIN_1080, new byte[] {1}));
        assertNull(StitchedAds.channelOf("not an address"));
        assertNull(StitchedAds.channelOf("https://usher.ttvnw.net/api/vod/hls/1.m3u8"));
        assertNull(StitchedAds.channelOf("https://usher.ttvnw.net/api/channel/hls/x.json"));
        assertNull(StitchedAds.channelOf("https://usher.ttvnw.net"));
        assertEquals("cohhcarnage", StitchedAds.channelOf("https://usher.ttvnw.net/api/v2/channel/hls/cohhcarnage.m3u8?x=1"));
    }

    @Test
    public void aZippedBodyIsServedZipped() throws IOException {
        ByteArrayOutputStream zipped = new ByteArrayOutputStream();
        try (OutputStream zip = new GZIPOutputStream(zipped)) {
            zip.write(MAIN_MASTER.getBytes(StandardCharsets.UTF_8));
        }
        Request request = play(USHER, zipped.toByteArray());
        assertArrayEquals(zipped.toByteArray(), request.body.toByteArray());
        assertEquals(2, StitchedAds.RENDITIONS.size());
        byte[] again = StitchedAds.bytes("text", zipped.toByteArray());
        assertEquals("text", StitchedAds.text(again));
        assertFalse(StitchedAds.zipped(new byte[] {0x1f}));
    }

    @Test
    public void aZippedBodyLargerThanMostOnceUnzippedIsRefused() throws IOException {
        // A small zip of a huge text was unzipped whole (QA 1.1.0, R3-21; Q6-V10: unzipping without the limit passed every test).
        ByteArrayOutputStream zipped = new ByteArrayOutputStream();
        try (OutputStream zip = new GZIPOutputStream(zipped)) {
            zip.write(new byte[StitchedAds.MOST + 1]);
        }
        try {
            StitchedAds.text(zipped.toByteArray());
            throw new AssertionError("a body past MOST once unzipped was read");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("longer than " + StitchedAds.MOST));
        }
    }

    @Test
    public void aBodyThatCantBeReadOrAPlayerThatLeftIsHandledAsIvsWould() throws ReflectiveOperationException {
        Request failing = new Request(USHER);
        try (MockedStatic<StitchedAds> ads = mockStatic(StitchedAds.class, CALLS_REAL_METHODS)) {
            ads.when(() -> StitchedAds.urlOf(any())).thenAnswer(call -> ((Request) call.getArgument(0)).url);
            ads.when(() -> StitchedAds.lockOf(any())).thenAnswer(call -> ((Request) call.getArgument(0)).lock);
            ads.when(() -> StitchedAds.cancelled(any())).thenAnswer(call -> ((Request) call.getArgument(0)).cancelled);
            assertTrue(StitchedAds.consume(ByteBufferConsumer.of(failing, ByteBufferConsumer.provider(new byte[0], 1, new IOException("reset"))), failing.callback()));
            assertEquals("reset", failing.errors.get(0).getMessage());
            Request cancelled = new Request(USHER);
            cancelled.cancelled = true;
            assertTrue(StitchedAds.consume(ByteBufferConsumer.of(cancelled, ByteBufferConsumer.provider(new byte[] {1}, 1, null)), cancelled.callback()));
            assertEquals(0, cancelled.body.size());
            StitchedAds.fail(cancelled, cancelled.callback(), new Error("gone"));
            assertTrue(cancelled.errors.isEmpty());
            StitchedAds.fail(failing, failing.callback(), new Error("wrapped"));
            assertEquals("wrapped", failing.errors.get(1).getCause().getMessage());
            // Something that isn't IVS's consumer: the feature turns off, IVS goes on.
            assertFalse(StitchedAds.consume("not a consumer", failing.callback()));
            assertTrue(Guard.failed(Features.ADS_STITCHED));
            StitchedAds.fail(failing, "not a callback", new IOException("x"));
            // A callback that can't take the body: the feature turns off.
            reset();
            assertTrue(StitchedAds.consume(ByteBufferConsumer.of(failing, ByteBufferConsumer.provider(new byte[] {3}, 1, null)), "not a callback"));
            assertTrue(Guard.failed(Features.ADS_STITCHED));
            // A body that is no playlist at all is still served as it came.
            reset();
            Request odd = new Request(USHER);
            ads.when(() -> StitchedAds.opened(anyString(), any())).thenThrow(new IllegalStateException("odd"));
            assertTrue(StitchedAds.consume(ByteBufferConsumer.of(odd, ByteBufferConsumer.provider(new byte[] {1, 2}, 1, null)), odd.callback()));
            assertArrayEquals(new byte[] {1, 2}, odd.body.toByteArray());
        }
    }

    @Test
    public void requestsGoOverHttpAndOnlyA200CountsAndAdMetadataIsStrippedFromBackupMaster() throws IOException {
        try (ServerSocket server = serve("HTTP/1.1 200 OK\r\nContent-Length: 2\r\nConnection: close\r\n\r\nok",
                "HTTP/1.1 200 OK\r\nContent-Length: 4\r\nConnection: close\r\n\r\npost",
                "HTTP/1.1 403 Forbidden\r\nContent-Length: 0\r\nConnection: close\r\n\r\n",
                "HTTP/1.1 200 OK\r\nContent-Length: 6\r\nConnection: close\r\n\r\nlonger",
                "HTTP/1.1 200 OK\r\nContent-Length: " + (StitchedAds.MOST + 1) + "\r\nConnection: close\r\n\r\n"
                        + new String(new char[StitchedAds.MOST + 1]).replace('\0', 'x'))) {
            String base = "http://127.0.0.1:" + server.getLocalPort();
            assertEquals("ok", StitchedAds.fetchText(base + "/get", null));
            assertEquals("post", StitchedAds.fetchText(base + "/gql", "{}"));
            try {
                StitchedAds.fetchText(base + "/denied", null);
                throw new AssertionError("a 403 was taken");
            } catch (IOException expected) {
                assertTrue(expected.getMessage().endsWith("answered 403"));
            }
            try {
                StitchedAds.fetchText(base + "/long", null, 5);
                throw new AssertionError("a body past its limit was read");
            } catch (IOException expected) {
                assertTrue(expected.getMessage().contains("longer than 5 bytes"));
            }
            // Without a limit of its own, an answer stops at MOST: a playlist is a few kB (QA 1.1.0, R3-21).
            try {
                StitchedAds.fetchText(base + "/huge", null);
                throw new AssertionError("a body past MOST was read");
            } catch (IOException expected) {
                assertTrue(expected.getMessage().contains("longer than " + StitchedAds.MOST + " bytes"));
            }
        }
        assertTrue(StitchedAds.backupMaster("https://u/a.m3u8", new String[] {"t+1", "s"}).startsWith("https://u/a.m3u8?token=t%2B1&sig=s&play_session_id="));
        String cleaned = StitchedAds.backupMaster(
                "https://u/a.m3u8?allow_source=true&&acmb=eyJNb2JpbGVBZElkIjoiMSJ9&force_preroll=true&force_creative_id=9&cache_buster=7&token=old&sig=old&play_session_id=old",
                new String[] {"new", "snew"});
        assertTrue(cleaned.startsWith("https://u/a.m3u8?allow_source=true&token=new&sig=snew&play_session_id="));
        assertFalse(cleaned.contains("acmb="));
        assertFalse(cleaned.contains("force_preroll"));
        assertFalse(cleaned.contains("cache_buster"));
    }

    @Test
    public void openingTheSecondSessionStopsAtItsTimeAndTheAdsPlay() throws Exception {
        long before = StitchedAds.openMillis;
        StitchedAds.openMillis = 20;
        try {
            assertEquals(MAIN_MASTER, played(USHER, MAIN_MASTER));
            // A slow network: the first type's token comes late and its master not at all; the next type isn't tried.
            slow = 60;
            answers.put("gql:mobile_feed", token("FEED"));
            answers.put("gql:popout", token("FRONT"));
            answers.put("gql:autoplay", token("PBYP"));
            String ads = PlaylistTest.media(1001, 1001, "live", "live", "Amazon|1", "Amazon|2");
            assertEquals(ads, played(MAIN_1080, ads));
            assertFalse(asked.contains("gql:popout"));
            assertFalse(asked.contains("gql:autoplay"));
        } finally {
            StitchedAds.openMillis = before;
            slow = 0;
        }
        // Past its time, a read isn't even begun.
        try {
            StitchedAds.fetchText("http://127.0.0.1:9/never", null, StitchedAds.MOST, StitchedAds.now() - 1);
            throw new AssertionError("a read past its time was begun");
        } catch (IOException expected) {
            assertTrue(expected.getMessage(), expected.getMessage().contains("no time left"));
        }
    }

    @Test
    public void aReadKeepsToTheTimeLeftOfItsSession() throws Exception {
        // The second session for stitched ads stops at five seconds: a read near its end may not wait its own three
        // seconds, nor take the whole trickle's time (QA 1.1.0, Q13b: neither was tested).
        try (java.net.ServerSocket server = new java.net.ServerSocket(0, 2, java.net.InetAddress.getByName("127.0.0.1"))) {
            Thread answers = new Thread(() -> {
                try (java.net.Socket silent = server.accept()) {
                    Thread.sleep(StitchedAds.TIMEOUT_MILLIS + 500);
                } catch (IOException | InterruptedException closed) {
                    // The reader gave up, or the test ended.
                }
            });
            answers.start();
            String base = "http://127.0.0.1:" + server.getLocalPort();
            long start = StitchedAds.now();
            try {
                StitchedAds.fetchText(base + "/silent", null, StitchedAds.MOST, start + 400);
                throw new AssertionError("a server that never answered was waited for");
            } catch (IOException expected) {
                assertTrue("waited " + (StitchedAds.now() - start) + " ms", StitchedAds.now() - start < StitchedAds.TIMEOUT_MILLIS - 1000);
            }
            answers.interrupt();
            answers.join(5000);
        }
        try (java.net.ServerSocket server = new java.net.ServerSocket(0, 1, java.net.InetAddress.getByName("127.0.0.1"))) {
            Thread trickle = new Thread(() -> {
                try (java.net.Socket client = server.accept()) {
                    java.io.OutputStream out = client.getOutputStream();
                    out.write("HTTP/1.1 200 OK\r\nContent-Length: 40\r\nConnection: close\r\n\r\n".getBytes(StandardCharsets.UTF_8));
                    for (int i = 0; i < 40; i++) {
                        out.write('x');
                        out.flush();
                        Thread.sleep(50);
                    }
                } catch (IOException | InterruptedException closed) {
                    // The reader gave up.
                }
            });
            trickle.start();
            try {
                StitchedAds.fetchText("http://127.0.0.1:" + server.getLocalPort() + "/slow", null, StitchedAds.MOST, StitchedAds.now() + 400);
                throw new AssertionError("an answer trickling past the session's end was taken");
            } catch (IOException expected) {
                assertTrue(expected.getMessage(), expected.getMessage().contains("slower than"));
            }
            trickle.join(5000);
        }
    }

    @Test
    public void anAnswerTricklingInPastItsTimeIsAFailure() throws Exception {
        // Each piece came within the read timeout, so the whole could take for ever (QA 1.1.0, Q6-V6).
        long before = StitchedAds.totalMillis;
        StitchedAds.totalMillis = 300;
        try (java.net.ServerSocket server = new java.net.ServerSocket(0, 1, java.net.InetAddress.getByName("127.0.0.1"))) {
            Thread trickle = new Thread(() -> {
                try (java.net.Socket client = server.accept()) {
                    java.io.OutputStream out = client.getOutputStream();
                    out.write("HTTP/1.1 200 OK\r\nContent-Length: 40\r\nConnection: close\r\n\r\n".getBytes(StandardCharsets.UTF_8));
                    for (int i = 0; i < 40; i++) {
                        out.write('x');
                        out.flush();
                        Thread.sleep(50);
                    }
                } catch (IOException | InterruptedException closed) {
                    // The reader gave up.
                }
            });
            trickle.start();
            try {
                StitchedAds.fetchText("http://127.0.0.1:" + server.getLocalPort() + "/slow", null);
                throw new AssertionError("an answer trickling past its time was taken");
            } catch (IOException expected) {
                assertTrue(expected.getMessage(), expected.getMessage().contains("slower than 300 ms"));
            }
            trickle.join(5000);
        } finally {
            StitchedAds.totalMillis = before;
        }
    }

    @Test
    public void aPlaylistFromIvsLargerThanMostIsAFailure() throws Throwable {
        // Read whole before, then made a String: a playlist larger than any real one held the memory (QA 1.1.0, Q6-V6).
        try {
            StitchedAds.read(ByteBufferConsumer.provider(new byte[StitchedAds.MOST + 1], 16 * 1024, null));
            throw new AssertionError("a playlist past MOST was read");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("longer than " + StitchedAds.MOST));
        }
        assertEquals(StitchedAds.MOST, StitchedAds.read(ByteBufferConsumer.provider(new byte[StitchedAds.MOST], 16 * 1024, null)).length);
    }

    /** A server on this computer that answers [answers] in turn, one connection each. */
    private static ServerSocket serve(String... answers) throws IOException {
        ServerSocket server = new ServerSocket(0, 3, InetAddress.getLoopbackAddress());
        Thread thread = new Thread(() -> {
            for (String answer : answers) {
                try (Socket client = server.accept()) {
                    BufferedReader request = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
                    int length = 0;
                    for (String line; (line = request.readLine()) != null && !line.isEmpty(); ) {
                        if (line.toLowerCase(java.util.Locale.ROOT).startsWith("content-length:")) length = Integer.parseInt(line.substring(15).trim());
                    }
                    for (int i = 0; i < length; i++) request.read();
                    OutputStream out = client.getOutputStream();
                    out.write(answer.getBytes(StandardCharsets.UTF_8));
                    out.flush();
                } catch (IOException closed) {
                    return;
                }
            }
        });
        thread.setDaemon(true);
        thread.start();
        return server;
    }

    @Test
    public void aStreamsBreakIsStillAvoidedAfterSeveralOtherStreamsOpenedTheirRenditions() {
        played(USHER, MAIN_MASTER);
        // Streams watched together (a collab's, the previews) open about ten renditions each.
        for (int stream = 0; stream < 7; stream++) {
            StringBuilder master = new StringBuilder("#EXTM3U\n");
            for (int height = 0; height < 10; height++) {
                master.append("#EXT-X-STREAM-INF:BANDWIDTH=").append(100000 + height).append(",RESOLUTION=640x").append(160 + height)
                        .append('\n').append("https://apn11.playlist.ttvnw.net/v1/playlist/other").append(stream).append('_').append(height).append(".m3u8\n");
            }
            played("https://usher.ttvnw.net/api/channel/hls/nightowl" + stream + ".m3u8?allow_source=true&token=T&sig=s&play_session_id=1&p=5", master.toString());
        }
        answers.put("gql:mobile_feed", token("FEED"));
        answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
        answers.put(FEED_1080, PlaylistTest.media(77, 1001, "live", "live", "live", "live"));
        String served = played(MAIN_1080, PlaylistTest.media(1001, 1001, "live", "live", "Amazon|1", "Amazon|2"));
        assertTrue("the first stream's break is served without ads", served != null && !served.contains("Amazon"));
        // Active renditions stay in the LRU cache even after >128 other renditions open later.
        for (int stream = 7; stream < 13; stream++) {
            StringBuilder master = new StringBuilder("#EXTM3U\n");
            for (int height = 0; height < 10; height++) {
                master.append("#EXT-X-STREAM-INF:BANDWIDTH=").append(100000 + height).append(",RESOLUTION=640x").append(160 + height)
                        .append('\n').append("https://apn11.playlist.ttvnw.net/v1/playlist/other").append(stream).append('_').append(height).append(".m3u8\n");
            }
            played("https://usher.ttvnw.net/api/channel/hls/nightowl" + stream + ".m3u8?allow_source=true&token=T&sig=s&play_session_id=1&p=5", master.toString());
        }
        assertTrue(StitchedAds.RENDITIONS.containsKey(MAIN_1080));
        assertFalse("untouched older rendition is evicted first",
                StitchedAds.RENDITIONS.containsKey("https://apn11.playlist.ttvnw.net/v1/playlist/main360.m3u8"));
    }

    @Test
    public void gqlPostsCarryAnEphemeralSignedOutDeviceIdAndOnDemandProxyTakesOverOnlyDuringAds() throws Exception {
        assertEquals(32, StitchedAds.DEVICE_ID.length());
        assertTrue(StitchedAds.DEVICE_ID.matches("[0-9a-f]{32}"));
        List<String> headers = new ArrayList<>();
        try (ServerSocket server = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            Thread reader = new Thread(() -> {
                try (Socket client = server.accept()) {
                    BufferedReader request = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
                    int length = 0;
                    for (String line; (line = request.readLine()) != null && !line.isEmpty(); ) {
                        headers.add(line);
                        if (line.toLowerCase(java.util.Locale.ROOT).startsWith("content-length:")) length = Integer.parseInt(line.substring(15).trim());
                    }
                    for (int i = 0; i < length; i++) request.read();
                    client.getOutputStream().write("HTTP/1.1 200 OK\r\nContent-Length: 2\r\nConnection: close\r\n\r\nok".getBytes(StandardCharsets.UTF_8));
                } catch (IOException closed) {
                    // Closed.
                }
            });
            reader.setDaemon(true);
            reader.start();
            assertEquals("ok", StitchedAds.fetchText("http://127.0.0.1:" + server.getLocalPort() + "/gql", "{}"));
            reader.join(5000);
        }
        assertTrue(headers.stream().anyMatch(h -> h.equalsIgnoreCase("X-Device-Id: " + StitchedAds.DEVICE_ID)));
        assertTrue(headers.stream().anyMatch(h -> h.equalsIgnoreCase("Client-ID: " + StitchedAds.CLIENT_ID)));

        // Web / iOS / PS5 player profiles send their matching platform with Twitch's web Client-ID and no X-Device-Id.
        assertEquals("android", StitchedAds.platformFor("mobile_feed"));
        assertEquals("android", StitchedAds.platformFor("autoplay"));
        assertEquals("ios", StitchedAds.platformFor("site-ios"));
        assertEquals("ps5", StitchedAds.platformFor("site-ps5"));
        assertEquals("site", StitchedAds.playerTypeOf("site-ios"));
        assertEquals("site", StitchedAds.playerTypeOf("site-ps5"));
        assertEquals("picture-by-picture", StitchedAds.playerTypeOf("picture-by-picture"));
        assertEquals("web", StitchedAds.platformFor("popout"));
        assertEquals("web", StitchedAds.platformFor("frontpage"));
        assertEquals("web", StitchedAds.platformFor("embed"));
        assertEquals("web", StitchedAds.platformFor("thunderdome"));
        assertEquals("web", StitchedAds.platformFor("picture-by-picture"));
        List<String> webHeaders = new ArrayList<>();
        try (ServerSocket server = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            Thread reader = new Thread(() -> {
                try (Socket client = server.accept()) {
                    BufferedReader request = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
                    int length = 0;
                    for (String line; (line = request.readLine()) != null && !line.isEmpty(); ) {
                        webHeaders.add(line);
                        if (line.toLowerCase(java.util.Locale.ROOT).startsWith("content-length:")) length = Integer.parseInt(line.substring(15).trim());
                    }
                    for (int i = 0; i < length; i++) request.read();
                    client.getOutputStream().write("HTTP/1.1 200 OK\r\nContent-Length: 2\r\nConnection: close\r\n\r\nok".getBytes(StandardCharsets.UTF_8));
                } catch (IOException closed) {
                    // Closed.
                }
            });
            reader.setDaemon(true);
            reader.start();
            assertEquals("ok", StitchedAds.fetchText("http://127.0.0.1:" + server.getLocalPort() + "/gql", "{}", StitchedAds.MOST, StitchedAds.now() + 5000, true));
            reader.join(5000);
        }
        assertTrue(webHeaders.stream().anyMatch(h -> h.equalsIgnoreCase("Client-ID: " + StitchedAds.WEB_CLIENT_ID)));
        assertFalse(webHeaders.stream().anyMatch(h -> h.toLowerCase(java.util.Locale.ROOT).startsWith("x-device-id:")));
        try (MockedStatic<StitchedAds> ads = mockStatic(StitchedAds.class, CALLS_REAL_METHODS)) {
            List<Boolean> webFlags = new ArrayList<>();
            List<String> bodies = new ArrayList<>();
            ads.when(() -> StitchedAds.fetchText(anyString(), any(), org.mockito.ArgumentMatchers.anyInt(), org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.anyBoolean()))
                    .thenAnswer(call -> {
                        bodies.add(call.getArgument(1));
                        webFlags.add(call.getArgument(4));
                        return token("T");
                    });
            StitchedAds.token("cohhcarnage", "frontpage", StitchedAds.now() + 5000);
            StitchedAds.token("cohhcarnage", "mobile_feed", StitchedAds.now() + 5000);
            StitchedAds.token("cohhcarnage", "site-ios", StitchedAds.now() + 5000);
            StitchedAds.token("cohhcarnage", "site-ps5", StitchedAds.now() + 5000);
            assertEquals(Arrays.asList(Boolean.TRUE, Boolean.FALSE, Boolean.TRUE, Boolean.TRUE), webFlags);
            assertTrue(bodies.get(0).contains("platform: \\\"web\\\""));
            assertTrue(bodies.get(1).contains("platform: \\\"android\\\""));
            assertTrue(bodies.get(2).contains("platform: \\\"ios\\\"") && bodies.get(2).contains("playerType: \\\"site\\\""));
            assertTrue(bodies.get(3).contains("platform: \\\"ps5\\\"") && bodies.get(3).contains("playerType: \\\"site\\\""));
        }

        String perfMaster = "https://lb-as.cdn-perfprod.com/live/cohhcarnage" + PlaylistProxy.QUERY;
        String lumAsMaster = "https://as.luminous.dev/live/cohhcarnage" + PlaylistProxy.QUERY;
        String lumEuMaster = "https://eu.luminous.dev/live/cohhcarnage" + PlaylistProxy.QUERY;
        String perf1080 = "https://euc11.playlist.ttvnw.net/v1/playlist/perf1080.m3u8";
        String lumAs1080 = "https://euc11.playlist.ttvnw.net/v1/playlist/lumas1080.m3u8";
        try (MockedStatic<PlaylistProxy> proxy = mockStatic(PlaylistProxy.class, CALLS_REAL_METHODS)) {
            proxy.when(() -> PlaylistProxy.answers(anyString())).thenReturn(true);
            played(USHER, MAIN_MASTER);
            // Proxy is off at first: all direct types fail, ads play (adServed = true), and restUntil is set.
            String firstAd = PlaylistTest.media(1000, 1000, "live", "Amazon|1");
            assertEquals(firstAd, played(MAIN_1080, firstAd));
            StitchedAds.Stream stream = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
            assertTrue(stream.restUntil > StitchedAds.now());

            // Viewer enables the proxy mid-break with perfprod_asia selected, AND perfprod_asia carries ads while luminous_asia is clean:
            // multi-preset failover skips perfprod_asia and rescues via luminous_asia on the VERY SAME poll, stamping a live source cue + discontinuity!
            io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, true);
            io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "perfprod_asia");
            answers.put(perfMaster, "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080\n" + perf1080 + "\n");
            answers.put(perf1080, PlaylistTest.media(400, 1001, "Amazon|1", "Amazon|2"));
            answers.put(lumAsMaster, "#EXTM3U\n"
                    + "#EXT-X-STREAM-INF:BANDWIDTH=8000000,RESOLUTION=1920x1080\nhttps://untrusted.example/bad.m3u8\n"
                    + "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + lumAs1080 + "\n");
            answers.put(lumAs1080, PlaylistTest.media(500, 1001, "live", "live"));
            String rescued = played(MAIN_1080, PlaylistTest.media(1001, 1001, "Amazon|1", "Amazon|2"));
            assertFalse(rescued.contains("Amazon"));
            assertTrue("mid-break rescue marks discontinuity and live source cue at served+1 (1002), not already-played 1001",
                    rescued.contains("#EXT-X-DISCONTINUITY\n"));
            assertTrue(rescued.contains("ID=\"source-live-1002\""));
            assertFalse(rescued.contains("ID=\"source-live-1001\""));
            assertEquals(StitchedAds.PROXY_TYPE, stream.backup.type);
            // Reloading while segment 1002 is STILL in the sliding HLS window preserves ID="source-live-1002" (RFC 8216)!
            answers.put(lumAs1080, PlaylistTest.media(500, 1001, "live", "live", "live"));
            String reloaded = played(MAIN_1080, PlaylistTest.media(1001, 1001, "Amazon|1", "Amazon|2", "Amazon|3"));
            assertTrue("boundary cue stays attached while segment 1002 remains in the window", reloaded.contains("ID=\"source-live-1002\""));
            assertFalse(reloaded.contains("ID=\"source-live-1003\""));

            // Turning the proxy off mid-break drops the proxy backup immediately.
            io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, false);
            assertTrue(played(MAIN_1080, PlaylistTest.media(1003, 1003, "Amazon|2", "Amazon|3")).contains("Amazon"));
            assertNull(stream.backup);

            // Turn the proxy back on: rescues again, then drops the proxy session once the ad break ends (!ads).
            io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, true);
            answers.put(lumAs1080, PlaylistTest.media(502, 1004, "live", "live"));
            assertFalse(played(MAIN_1080, PlaylistTest.media(1004, 1004, "Amazon|3", "Amazon|4")).contains("Amazon"));
            assertEquals(StitchedAds.PROXY_TYPE, stream.backup.type);
            assertFalse(played(MAIN_1080, PlaylistTest.media(1006, 1006, "live", "live")).contains("Amazon"));
            assertNull("proxy session is released once the break ends so normal playback stays direct", stream.backup);

            // Warming promotion: all presets start with a cold preroll (ad-only) on poll 1, then warming session gets live segments after its ads on poll 2!
            io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "luminous_asia");
            answers.put(lumAs1080, PlaylistTest.media(510, 1008, "Amazon|1", "Amazon|2"));
            answers.put(lumEuMaster, "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080\nhttps://untrusted.example/only.m3u8\n");
            assertTrue(played(MAIN_1080, PlaylistTest.media(1008, 1008, "Amazon|1", "Amazon|2")).contains("Amazon"));
            assertTrue(!stream.warming.isEmpty() && StitchedAds.PROXY_TYPE.equals(stream.warming.get(0).type));
            // Poll 2 (still inside restUntil!): warming session's preroll ends and numbered live segments follow its old ads!
            answers.put(lumAs1080, PlaylistTest.media(510, 1008, "Amazon|1", "Amazon|2", "live", "live"));
            String promoted = played(MAIN_1080, PlaylistTest.media(1008, 1008, "Amazon|1", "Amazon|2", "Amazon|3", "Amazon|4"));
            assertFalse("warming session promoted as soon as live segments follow its ads", promoted.contains("Amazon"));
            assertTrue(promoted.contains("segment/live1010.ts"));
            assertTrue(promoted.contains("#EXT-X-DISCONTINUITY"));
            assertTrue(promoted.contains("X-TV-TWITCH-STREAM-SOURCE=\"live\""));
            assertTrue(stream.warming.isEmpty());
            assertEquals(StitchedAds.PROXY_TYPE, stream.backup.type);
            // Poll 3: subsequent live polls on the rescued stream do NOT re-inject the transition live cue or discontinuity!
            answers.put(lumAs1080, PlaylistTest.media(513, 1011, "live"));
            String steadyRescued = played(MAIN_1080, PlaylistTest.media(1011, 1011, "Amazon|3", "Amazon|4"));
            assertFalse(steadyRescued.contains("ID=\"source-live-"));
            assertFalse(steadyRescued.contains("#EXT-X-DISCONTINUITY\n"));

            // End break, then test remaining proxySession & warming failure branches (variant error, 404 offline vs 403/500 down, proxy turned off while warming).
            played(MAIN_1080, PlaylistTest.media(1012, 1012, "live"));
            answers.remove(lumAs1080);
            answers.remove(perf1080);
            assertTrue(played(MAIN_1080, PlaylistTest.media(1013, 1013, "Amazon|1", "Amazon|2")).contains("Amazon"));

            // Direct warming session + fetchWarming failure + proxy turned off while proxy was warming + warming with no matching video variant.
            stream.refused.clear();
            stream.restUntil = 0;
            io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, false);
            answers.put("gql:mobile_feed", token("FEED"));
            answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
            answers.put(FEED_1080, PlaylistTest.media(600, 1014, "Amazon|1", "Amazon|2"));
            assertTrue(played(MAIN_1080, PlaylistTest.media(1014, 1014, "Amazon|1", "Amazon|2")).contains("Amazon"));
            assertEquals("mobile_feed", stream.warming.get(0).type);
            answers.remove(FEED_1080);
            assertTrue("broken warming playlist is dropped cleanly", played(MAIN_1080, PlaylistTest.media(1015, 1015, "Amazon|2", "Amazon|3")).contains("Amazon"));
            assertTrue(stream.warming.isEmpty());

            stream.warming.add(new StitchedAds.Backup("mobile_feed", Master.read("#EXT-X-STREAM-INF:BANDWIDTH=160000,VIDEO=\"audio_only\"\nhttps://a/audio.m3u8\n")));
            assertTrue(played(MAIN_1080, PlaylistTest.media(1016, 1016, "Amazon|3", "Amazon|4")).contains("Amazon"));
            assertTrue(stream.warming.isEmpty());

            stream.warming.add(new StitchedAds.Backup(StitchedAds.PROXY_TYPE, "proxy:https://as.luminous.dev",
                    Master.read("#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080\n" + lumAs1080 + "\n")));
            assertTrue("turning proxy off drops a warming proxy session too",
                    played(MAIN_1080, PlaylistTest.media(1017, 1017, "Amazon|4", "Amazon|5")).contains("Amazon"));
            assertTrue(stream.warming.isEmpty());

            // 404 from a proxy (channel offline) does NOT mark the proxy host down, whereas 403/500 DOES mark it down.
            io.github.sabopura.violatv.Fields.proxyUnchecked();
            io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, true);
            io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "custom");
            Field listsField = Settings.class.getDeclaredField("lists");
            listsField.setAccessible(true);
            String[][] lists = ((String[][]) listsField.get(null)).clone();
            String custom404 = "https://custom404.example/live/{channel}";
            lists[Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS] = new String[] {custom404};
            listsField.set(null, lists);
            StitchedAds.Rendition rend = StitchedAds.RENDITIONS.get(MAIN_1080);
            try (MockedStatic<StitchedAds> ads = mockStatic(StitchedAds.class, CALLS_REAL_METHODS)) {
                ads.when(() -> StitchedAds.fetchText(anyString(), any(), org.mockito.ArgumentMatchers.anyInt(), org.mockito.ArgumentMatchers.anyLong()))
                        .thenThrow(new IOException("https://custom404.example/live/cohhcarnage answered 404"));
                assertNull(StitchedAds.proxySession(stream, rend, "https://custom404.example/live/cohhcarnage", StitchedAds.now() + 5000));
                assertFalse("404 channel offline does not mark the proxy server down",
                        PlaylistProxy.down("https://custom404.example/live/cohhcarnage", StitchedAds.now()));
                ads.when(() -> StitchedAds.fetchText(anyString(), any(), org.mockito.ArgumentMatchers.anyInt(), org.mockito.ArgumentMatchers.anyLong()))
                        .thenThrow(new IOException("https://custom404.example/live/cohhcarnage answered 429"));
                assertNull(StitchedAds.proxySession(stream, rend, "https://custom404.example/live/cohhcarnage", StitchedAds.now() + 5000));
                assertTrue("429 rate-limit marks the proxy server down",
                        PlaylistProxy.down("https://custom404.example/live/cohhcarnage", StitchedAds.now()));
            }

            // "always" mode stream opened through a proxy is ALSO tracked by StitchedAds via PlaylistProxy.usherOf and rescued if that proxy serves ads!
            io.github.sabopura.violatv.Fields.proxyUnchecked();
            io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_WHEN, PlaylistProxy.WHEN_ALWAYS);
            io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "perfprod_asia");
            PlaylistProxy.ORIGINS.put(perfMaster, USHER);
            String alwaysMain = "https://euc11.playlist.ttvnw.net/v1/playlist/always1080.m3u8";
            played(perfMaster, "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + alwaysMain + "\n");
            answers.clear();
            answers.put(lumAsMaster, "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + lumAs1080 + "\n");
            answers.put(lumAs1080, PlaylistTest.media(700, 2001, "live", "live"));
            String alwaysRescued = played(alwaysMain, PlaylistTest.media(2001, 2001, "Amazon|1", "Amazon|2"));
            assertFalse("always-mode stream fails over to healthy preset when initial proxy gets ads", alwaysRescued.contains("Amazon"));
            io.github.sabopura.violatv.Fields.proxyUnchecked();
        }
    }

    @Test
    public void winnerMemoryCustomProxyPriorityPresetOverLowResAndCodecDiscontinuityWorkTogether() throws Exception {
        // 1. Session winner memory promotes a clean full-picture type (embed) to #1 on subsequent breaks until WINNER_MILLIS expires.
        played(USHER, MAIN_MASTER);
        answers.put("gql:embed", token("EMB"));
        answers.put(backupUsher("EMB"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,CODECS=\"avc1.64002a\",VIDEO=\"chunked\"\n" + FRONT_1080 + "\n");
        answers.put(FRONT_1080, PlaylistTest.media(50, 1001, "live", "live"));
        assertFalse(played(MAIN_1080, PlaylistTest.media(1001, 1001, "Amazon|1", "Amazon|2")).contains("Amazon"));
        assertEquals("embed", StitchedAds.lastWinnerType);
        // End break and open a fresh stream: embed is tried FIRST (1 GQL ask instead of 4)!
        played(MAIN_1080, PlaylistTest.media(1003, 1003, "live", "live"));
        StitchedAds.RENDITIONS.get(MAIN_1080).stream.backup = null;
        asked.clear();
        answers.put(FRONT_1080, PlaylistTest.media(52, 1005, "live", "live"));
        assertFalse(played(MAIN_1080, PlaylistTest.media(1005, 1005, "Amazon|1", "Amazon|2")).contains("Amazon"));
        assertEquals("gql:embed", asked.get(0));
        // Expired winner or non-matching range returns default order; low-res types are not full-picture.
        assertFalse(StitchedAds.isFullPictureType("autoplay"));
        assertEquals("thunderdome", StitchedAds.orderedTypes(StitchedAds.FULL_PICTURE_TYPES, StitchedAds.BACKUP_TYPES.length).get(0));
        StitchedAds.lastWinnerAt = StitchedAds.now() - StitchedAds.WINNER_MILLIS;
        assertEquals("mobile_feed", StitchedAds.orderedTypes(0, StitchedAds.FULL_PICTURE_TYPES).get(0));

        // 2. Custom proxy with $channel in ads_only mode is tried FIRST (before any direct GQL asks), and falls back to direct if custom fails.
        reset();
        asked.clear();
        answers.clear();
        played(USHER, MAIN_MASTER);
        io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, true);
        io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_WHEN, "ads_only");
        io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "custom");
        Field listsField = Settings.class.getDeclaredField("lists");
        listsField.setAccessible(true);
        String[][] lists = ((String[][]) listsField.get(null)).clone();
        lists[Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS] = new String[] {
                "https://eu2.luminous.dev/live/$channel?allow_source=true&allow_audio_only=true&fast_bread=true"
        };
        listsField.set(null, lists);
        String eu2Master = "https://eu2.luminous.dev/live/cohhcarnage?allow_source=true&allow_audio_only=true&fast_bread=true";
        String eu2_1080 = "https://euc12.playlist.ttvnw.net/v1/playlist/eu2_1080.m3u8";
        answers.put(eu2Master, "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,CODECS=\"avc1.64002a\",VIDEO=\"chunked\"\n" + eu2_1080 + "\n");
        answers.put(eu2_1080, PlaylistTest.media(80, 2001, "live", "live"));
        assertFalse(played(MAIN_1080, PlaylistTest.media(2001, 2001, "Amazon|1", "Amazon|2")).contains("Amazon"));
        assertEquals("custom proxy was tried first with zero GQL token asks", Arrays.asList(eu2Master, eu2_1080), asked);

        // If custom proxy fails, falls back to direct types seamlessly.
        played(MAIN_1080, PlaylistTest.media(2003, 2003, "live", "live"));
        answers.remove(eu2Master);
        answers.put("gql:mobile_feed", token("FEED"));
        answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
        answers.put(FEED_1080, PlaylistTest.media(82, 2005, "live", "live"));
        assertFalse(played(MAIN_1080, PlaylistTest.media(2005, 2005, "Amazon|1", "Amazon|2")).contains("Amazon"));
        assertEquals("mobile_feed", StitchedAds.RENDITIONS.get(MAIN_1080).stream.backup.type);

        // 3. Built-in preset proxy rescues at 1080p BEFORE downgrading to 360p autoplay when full-picture direct types fail.
        reset();
        asked.clear();
        answers.clear();
        played(USHER, MAIN_MASTER);
        io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, true);
        io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_WHEN, "ads_only");
        io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "luminous_asia");
        String lumMaster = "https://as.luminous.dev/live/cohhcarnage" + PlaylistProxy.QUERY;
        String lum1080 = "https://eun13.playlist.ttvnw.net/v1/playlist/lum1080.m3u8";
        answers.put(lumMaster, "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + lum1080 + "\n");
        answers.put(lum1080, PlaylistTest.media(90, 3001, "live", "live"));
        answers.put("gql:autoplay", token("PBYP"));
        answers.put(backupUsher("PBYP"), "#EXT-X-STREAM-INF:BANDWIDTH=630000,RESOLUTION=640x360,VIDEO=\"360p30\"\n" + PBYP_360 + "\n");
        answers.put(PBYP_360, PlaylistTest.media(90, 3001, "live", "live"));
        assertFalse(played(MAIN_1080, PlaylistTest.media(3001, 3001, "Amazon|1", "Amazon|2")).contains("Amazon"));
        assertEquals("preset 1080p proxy beats 360p autoplay fallback", StitchedAds.PROXY_TYPE, StitchedAds.RENDITIONS.get(MAIN_1080).stream.backup.type);

        // 4. Same-height codec switch (1080p HEVC -> 1080p H.264) inserts #EXT-X-DISCONTINUITY even at served == 0 boundary.
        reset();
        asked.clear();
        answers.clear();
        String hevcMaster = "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,CODECS=\"hvc1.1.6.L120.90,mp4a.40.2\",VIDEO=\"chunked\"\n" + MAIN_1080 + "\n";
        played(USHER, hevcMaster);
        played(MAIN_1080, PlaylistTest.media(0, 0, "live"));
        assertEquals(0L, StitchedAds.RENDITIONS.get(MAIN_1080).served);
        answers.put("gql:mobile_feed", token("FEED"));
        answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,CODECS=\"avc1.64002a,mp4a.40.2\",VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
        answers.put(FEED_1080, PlaylistTest.media(0, 0, "live", "live", "live"));
        String codecSwitched = played(MAIN_1080, PlaylistTest.media(0, 0, "live", "Amazon|1", "Amazon|2"));
        assertTrue("switching HEVC to AVC at identical 1080p from served == 0 inserts discontinuity",
                codecSwitched.contains("#EXT-X-DISCONTINUITY\n"));
        // Return leg: ad break ends and main 1080p HEVC resumes after 1080p AVC backup -> discontinuity before segment 3!
        String codecReturned = played(MAIN_1080, PlaylistTest.media(2, 2, "live", "live", "live"));
        assertTrue("returning from AVC backup to HEVC main at identical 1080p inserts discontinuity",
                codecReturned.contains("#EXT-X-DISCONTINUITY\n#EXT-X-PROGRAM-DATE-TIME:2026-11-26T15:01:12"));

        // 5. A slow custom proxy exhausting openMillis does NOT trigger a 10s restUntil lockout (and skips 2nd custom URL past deadline).
        long savedOpen = StitchedAds.openMillis;
        try {
            reset();
            asked.clear();
            answers.clear();
            played(USHER, MAIN_MASTER);
            io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, true);
            io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_WHEN, "ads_only");
            io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "custom");
            String[][] twoCustom = lists.clone();
            twoCustom[Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS] = new String[] {
                    "https://eu2.luminous.dev/live/$channel?allow_source=true&allow_audio_only=true&fast_bread=true",
                    "https://backup2.example/live/$channel"
            };
            listsField.set(null, twoCustom);
            StitchedAds.openMillis = 20;
            slow = 40;
            answers.put("gql:mobile_feed", token("FEED"));
            answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
            answers.put(FEED_1080, PlaylistTest.media(10, 4006, "live", "live"));
            // Poll 1: custom proxy #1 fails slowly and consumes openMillis; #2 breaks at deadline; restUntil stays 0.
            assertTrue(played(MAIN_1080, PlaylistTest.media(4004, 4004, "Amazon|3", "Amazon|4")).contains("Amazon"));
            assertFalse("second custom proxy skipped once proxyUntil elapsed", asked.contains("https://backup2.example/live/cohhcarnage"));
            assertEquals("no 10s lockout after slow custom proxy exhausted deadline", 0L, StitchedAds.RENDITIONS.get(MAIN_1080).stream.restUntil);
            // Poll 2: immediate fallback to direct mobile_feed!
            slow = 0;
            StitchedAds.openMillis = savedOpen;
            assertFalse("next poll rescues via direct mobile_feed without waiting 10s",
                    played(MAIN_1080, PlaylistTest.media(4006, 4006, "Amazon|5", "Amazon|6")).contains("Amazon"));
            assertEquals("mobile_feed", StitchedAds.RENDITIONS.get(MAIN_1080).stream.backup.type);

            // 6. Similarly, a preset proxy exhausting openMillis does NOT lock out thunderdome/autoplay low-res fallback.
            reset();
            asked.clear();
            answers.clear();
            played(USHER, MAIN_MASTER);
            io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, true);
            io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_WHEN, "ads_only");
            io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "luminous_asia");
            StitchedAds.openMillis = 20;
            slow = 15;
            answers.put("gql:thunderdome", token("PBYP"));
            answers.put(backupUsher("PBYP"), "#EXT-X-STREAM-INF:BANDWIDTH=1200000,RESOLUTION=852x480,VIDEO=\"480p30\"\n" + PBYP_360 + "\n");
            answers.put(PBYP_360, PlaylistTest.media(10, 5003, "live", "live"));
            // Poll 1: directFull fails slowly -> preset proxy tries and fails past until -> restUntil stays 0.
            assertTrue(played(MAIN_1080, PlaylistTest.media(5001, 5001, "Amazon|1", "Amazon|2")).contains("Amazon"));
            assertEquals(0L, StitchedAds.RENDITIONS.get(MAIN_1080).stream.restUntil);
            // Poll 2: falls back to thunderdome immediately!
            slow = 0;
            StitchedAds.openMillis = savedOpen;
            assertFalse(played(MAIN_1080, PlaylistTest.media(5003, 5003, "Amazon|3", "Amazon|4")).contains("Amazon"));
            assertEquals("thunderdome", StitchedAds.RENDITIONS.get(MAIN_1080).stream.backup.type);

            // 7. Dec 2026 platform profiles (site-ios / site-ps5 / picture-by-picture) & multi-lane FIFO warming pool promotion.
            StitchedAds.openMillis = savedOpen;
            reset();
            asked.clear();
            answers.clear();
            played(USHER, MAIN_MASTER);
            // Poll 1: mobile_feed and site-ios both start with cold prerolls; BOTH are kept in warming pool.
            answers.put("gql:mobile_feed", token("FEED"));
            answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
            answers.put(FEED_1080, PlaylistTest.media(700, 6001, "Amazon|1", "Amazon|2"));
            answers.put("gql:site-ios", token("IOS"));
            answers.put(backupUsher("IOS"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FRONT_1080 + "\n");
            answers.put(FRONT_1080, PlaylistTest.media(710, 6001, "Amazon|1", "Amazon|2"));
            assertTrue(played(MAIN_1080, PlaylistTest.media(6001, 6001, "Amazon|1", "Amazon|2")).contains("Amazon"));
            StitchedAds.Stream multi = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
            assertEquals("both mobile_feed and site-ios are tracked in the warming pool", 2, multi.warming.size());
            // Dedup, MAX_WARMING cap, and FIFO proxy priority (proxy1 stays #0 even when proxy2..proxy4 arrive).
            Master dummy = Master.read("#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
            StitchedAds.rememberWarming(multi, new StitchedAds.Backup("mobile_feed", dummy));
            assertEquals(2, multi.warming.size());
            StitchedAds.rememberWarming(multi, new StitchedAds.Backup("site-ps5", dummy));
            StitchedAds.rememberWarming(multi, new StitchedAds.Backup("popout", dummy));
            assertEquals(StitchedAds.MAX_WARMING, multi.warming.size());
            StitchedAds.rememberWarming(multi, new StitchedAds.Backup(StitchedAds.PROXY_TYPE, "proxy:https://p1.example", dummy));
            StitchedAds.rememberWarming(multi, new StitchedAds.Backup(StitchedAds.PROXY_TYPE, "proxy:https://p2.example", dummy));
            assertEquals(Arrays.asList("proxy:https://p1.example", "proxy:https://p2.example", "mobile_feed"),
                    Arrays.asList(multi.warming.get(0).key, multi.warming.get(1).key, multi.warming.get(2).key));
            StitchedAds.rememberWarming(multi, new StitchedAds.Backup(StitchedAds.PROXY_TYPE, "proxy:https://p3.example", dummy));
            StitchedAds.rememberWarming(multi, new StitchedAds.Backup(StitchedAds.PROXY_TYPE, "proxy:https://p4.example", dummy));
            assertEquals("4th proxy does not evict #1 proxy; FIFO order preserved",
                    Arrays.asList("proxy:https://p1.example", "proxy:https://p2.example", "proxy:https://p3.example"),
                    Arrays.asList(multi.warming.get(0).key, multi.warming.get(1).key, multi.warming.get(2).key));

            // Replace warming with [mobile_feed, site-ios]; if promoteWarming hits openMillis right when restUntil expired,
            // refused is NOT cleared and warming is NOT discarded!
            multi.warming.clear();
            multi.warming.add(new StitchedAds.Backup("mobile_feed", Master.read("#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080\n" + FEED_1080 + "\n")));
            multi.warming.add(new StitchedAds.Backup("site-ios", Master.read("#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080\n" + FRONT_1080 + "\n")));
            multi.restUntil = StitchedAds.now() - 1;
            StitchedAds.openMillis = 0;
            assertTrue(played(MAIN_1080, PlaylistTest.media(6002, 6002, "Amazon|2", "Amazon|3")).contains("Amazon"));
            assertFalse("warming pool survives an expired-deadline poll", multi.warming.isEmpty());
            assertFalse("refused is not wiped when promoteWarming exhausted deadline", multi.refused.isEmpty());

            // Poll next with full budget & active restUntil: site-ios finishes preroll first -> promoted, restUntil cleared, winner recorded!
            StitchedAds.openMillis = savedOpen;
            multi.restUntil = StitchedAds.now() + StitchedAds.REST_MILLIS;
            answers.put(FRONT_1080, PlaylistTest.media(710, 6001, "Amazon|1", "Amazon|2", "Amazon|3", "live", "live"));
            String iosRescued = played(MAIN_1080, PlaylistTest.media(6003, 6003, "Amazon|3", "Amazon|4", "Amazon|5"));
            assertFalse("faster-clearing site-ios warming session rescues stream immediately", iosRescued.contains("Amazon"));
            assertEquals("site-ios", multi.backup.type);
            assertEquals("site-ios", StitchedAds.lastWinnerType);
            assertEquals("promoting a warming session clears stale restUntil so immediate failover stays unblocked", 0L, multi.restUntil);
            assertTrue(multi.warming.isEmpty());
            // Verify immediate failover works right after warming promotion if the promoted backup suddenly fails!
            answers.remove(FRONT_1080);
            answers.put("gql:site-ps5", token("PS5"));
            answers.put(backupUsher("PS5"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
            answers.put(FEED_1080, PlaylistTest.media(720, 6006, "live", "live"));
            assertFalse("immediate failover to site-ps5 succeeds because restUntil was reset on promotion",
                    played(MAIN_1080, PlaylistTest.media(6006, 6006, "Amazon|6", "Amazon|7")).contains("Amazon"));
            assertEquals("site-ps5", multi.backup.type);

            // Full-picture direct candidates returning ads and exhausting openMillis make refused progress -> no 10s lockout,
            // so Poll 2 reaches picture-by-picture low-res fallback (and promoting low-res does not overwrite lastWinnerType).
            reset();
            asked.clear();
            answers.clear();
            played(USHER, MAIN_MASTER);
            StitchedAds.lastWinnerType = "site-ios";
            StitchedAds.lastWinnerAt = StitchedAds.now();
            answers.put("gql:site-ios", token("IOS"));
            answers.put(backupUsher("IOS"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FRONT_1080 + "\n");
            answers.put(FRONT_1080, PlaylistTest.media(10, 7001, "Amazon|1", "Amazon|2"));
            answers.put("gql:picture-by-picture", token("PBP"));
            answers.put(backupUsher("PBP"), "#EXT-X-STREAM-INF:BANDWIDTH=630000,RESOLUTION=640x360,VIDEO=\"360p30\"\n" + PBYP_360 + "\n");
            answers.put(PBYP_360, PlaylistTest.media(10, 7003, "live", "live"));
            StitchedAds.openMillis = 25;
            slow = 15;
            assertTrue(played(MAIN_1080, PlaylistTest.media(7001, 7001, "Amazon|1", "Amazon|2")).contains("Amazon"));
            assertEquals("refused progress during openMillis avoids 10s lockout before trying low-res", 0L, StitchedAds.RENDITIONS.get(MAIN_1080).stream.restUntil);
            slow = 0;
            StitchedAds.openMillis = savedOpen;
            assertFalse(played(MAIN_1080, PlaylistTest.media(7003, 7003, "Amazon|3", "Amazon|4")).contains("Amazon"));
            assertEquals("picture-by-picture", StitchedAds.RENDITIONS.get(MAIN_1080).stream.backup.type);
            assertEquals("low-res backup does not overwrite full-picture lastWinnerType", "site-ios", StitchedAds.lastWinnerType);

            // 8. Fold7 kato_junichi0817 regression: unnumbered 30s preroll -> warming promotes at live seq 9405 ->
            //    (a) main exits preroll 1-2 segments behind backup (9407 < served 9409) -> stays on backup, never drops it;
            //    (b) backup later hiccups while main is still unnumbered preroll (0..14 < first 9406) -> re-serves lastServed, NEVER a 0-segment M3U8;
            //    (c) once main catches up (>= served), resumes cleanly; genuine #EXT-X-ENDLIST still passes through.
            reset();
            asked.clear();
            answers.clear();
            played(USHER, MAIN_MASTER);
            String unnumberedPreroll = StitchedAdsTest.captured(0, "site");
            answers.put("gql:mobile_feed", token("FEED"));
            answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
            answers.put(FEED_1080, PlaylistTest.media(10, 9400, "Amazon|1", "Amazon|2"));
            // Poll 1: main is unnumbered preroll, mobile_feed warming.
            assertTrue(played(MAIN_1080, unnumberedPreroll).contains("Amazon"));
            // Poll 2: warming promotes with numbered live 9405..9409!
            answers.put(FEED_1080, PlaylistTest.media(10, 9403, "Amazon|1", "Amazon|2", "live", "live", "live", "live", "live"));
            String rescued = played(MAIN_1080, unnumberedPreroll);
            assertFalse(rescued.contains("Amazon"));
            assertTrue(rescued.contains("segment/live9405.ts"));
            // Poll 3: main exits preroll with ads 9404..9406 + live 9407 (behind backup's served 9409) -> stays on backup!
            answers.put(FEED_1080, PlaylistTest.media(12, 9406, "live", "live", "live", "live", "live"));
            String stayedOnBackup = played(MAIN_1080, PlaylistTest.media(0, 9404, "Amazon|1", "Amazon|2", "Amazon|3", "live"));
            assertTrue("keeps playing backup until main's live edge reaches served", stayedOnBackup.contains("segment/live9410.ts"));
            assertEquals("mobile_feed", StitchedAds.RENDITIONS.get(MAIN_1080).stream.backup.type);
            // Poll 4: backup suddenly fails while main is unnumbered preroll (0..14 < first 9406) -> NEVER serves 0-segment M3U8!
            answers.remove(FEED_1080);
            answers.remove("gql:mobile_feed");
            String heldWindow = played(MAIN_1080, unnumberedPreroll);
            assertEquals("re-serves last valid live playlist instead of a 0-segment playlist that ends IVS playback", stayedOnBackup, heldWindow);
            assertTrue(heldWindow.contains("#EXTINF:"));
            // Poll 5: main catches up with live 9408..9412 -> resumes main cleanly!
            String backToMain = played(MAIN_1080, PlaylistTest.media(9408, 9408, "live", "live", "live", "live", "live"));
            assertTrue(backToMain.contains("segment/live9412.ts"));
            // Poll 6: genuine #EXT-X-ENDLIST (even behind first) passes through so real stream end still works.
            String realEnd = played(MAIN_1080, PlaylistTest.media(9400, 9400, "live") + "#EXT-X-ENDLIST\n");
            assertTrue(realEnd.contains("#EXT-X-ENDLIST"));

            // 9. Emulator dakillzor + fresh-audit regressions:
            //    (a) IVS delivers twitch-stitched-ad via StreamAds.cue BEFORE backup takes over on poll 1 (adServed=false)
            //        -> per-channel PLAYER_AD_EPOCH stamps DISCONTINUITY followed by source-live-<seq> ONCE (not repeated on same epoch);
            //    (b) Backup drops mid-break so MAIN plays ads (adServed=true), then MAIN exits ads on a renumbered rendition
            //        -> adServed is NOT cleared before rendition.serve(), so source-live-<seq> is stamped at served+1;
            //    (c) Multi-segment live sliding window mid-roll rescue stamps served+1 (NOT the oldest segment in the 30s window!),
            //        and waits if backup hasn't reached served+1 yet;
            //    (d) Unnumbered preroll -> numbered live jump also stamps live edge so IVS live-edge seek still receives source-live;
            //    (e) Per-channel PLAYER_AD_EPOCH isolates concurrent players (channel B's ad cue never injects discontinuities into live channel A)
            //        and bounds map size at 32 entries.
            reset();
            asked.clear();
            answers.clear();
            played(USHER, MAIN_MASTER);
            StitchedAds.notePlayerAdCue("cohhcarnage");
            answers.put("gql:mobile_feed", token("FEED"));
            answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
            answers.put(FEED_1080, PlaylistTest.media(10, 49825, "live", "live"));
            String firstClean = played(MAIN_1080, PlaylistTest.media(49824, 49824, "Amazon|1", "Amazon|2"));
            int cueAt = firstClean.indexOf("ID=\"source-live-49825\",CLASS=\"twitch-stream-source\"");
            int discAt = firstClean.indexOf("#EXT-X-DISCONTINUITY\n");
            assertTrue("stamps live-source cue when IVS already entered ad before backup took over", cueAt > 0);
            assertTrue("stamped live-source cue precedes DISCONTINUITY matching Twitch's own HLS boundary format",
                    discAt > cueAt);
            // Same ad cue epoch on next poll does not stamp a duplicate live cue on 49827 while player is still settling.
            answers.put(FEED_1080, PlaylistTest.media(12, 49827, "live", "live"));
            String secondClean = played(MAIN_1080, PlaylistTest.media(49826, 49826, "Amazon|3", "Amazon|4"));
            assertFalse("same ad epoch does not stamp a second live cue", secondClean.contains("source-live-49827"));
            // Another channel's ad cue or an unknown-channel (null/empty) ad cue does NOT inject a discontinuity into cohhcarnage!
            StitchedAds.notePlayerAdCue("other_channel");
            StitchedAds.notePlayerAdCue(null);
            StitchedAds.notePlayerAdCue("");
            StitchedAds.notePlayerLiveCue(null);
            StitchedAds.notePlayerLiveCue("");
            assertEquals(0, StitchedAds.playerAdEpoch(""));
            answers.put(FEED_1080, PlaylistTest.media(14, 49828, "live", "live"));
            String isolated = played(MAIN_1080, PlaylistTest.media(49828, 49828, "Amazon|5", "Amazon|6"));
            assertFalse("another or unknown channel's ad cue never injects a live cue or discontinuity into cohhcarnage",
                    isolated.contains("source-live-49829") || isolated.contains("#EXT-X-DISCONTINUITY\n"));
            StitchedAds.notePlayerLiveCue("cohhcarnage");
            assertEquals(0, StitchedAds.playerAdEpoch("cohhcarnage"));
            assertEquals(0, StitchedAds.playerAdEpoch(null));
            assertTrue("other_channel remains tracked independently", StitchedAds.playerAdEpoch("other_channel") > 0);
            // A backup playlist carrying #EXT-X-ENDLIST is rejected so it can never terminate live playback;
            // meanwhile, dropping back from an active 1080p backup mid-break inserts DISCONTINUITY at served+1
            // and carries the mid-roll stitched-ad cue even though backup already advanced first past the ad's start!
            answers.put(FEED_1080, PlaylistTest.media(16, 49829, "live", "live") + "#EXT-X-ENDLIST\n");
            answers.remove("gql:mobile_feed");
            String midAdMain = "#EXTM3U\n#EXT-X-VERSION:3\n#EXT-X-TARGETDURATION:2\n#EXT-X-MEDIA-SEQUENCE:49826\n#EXT-X-TWITCH-LIVE-SEQUENCE:49826\n"
                    + "#EXT-X-PROGRAM-DATE-TIME:2026-12-17T23:07:58.000Z\n#EXTINF:2.000,live\nhttps://m/49826.ts\n"
                    + "#EXT-X-DATERANGE:ID=\"stitched-ad-mid\",CLASS=\"twitch-stitched-ad\",START-DATE=\"2026-12-17T23:08:00.000Z\",DURATION=30.000\n"
                    + "#EXT-X-DISCONTINUITY\n"
                    + "#EXT-X-PROGRAM-DATE-TIME:2026-12-17T23:08:00.000Z\n#EXTINF:2.000,Amazon|5\nhttps://m/49827.ts\n"
                    + "#EXT-X-PROGRAM-DATE-TIME:2026-12-17T23:08:02.000Z\n#EXTINF:2.000,Amazon|6\nhttps://m/49828.ts\n"
                    + "#EXT-X-PROGRAM-DATE-TIME:2026-12-17T23:08:04.000Z\n#EXTINF:2.000,Amazon|7\nhttps://m/49829.ts\n"
                    + "#EXT-X-PROGRAM-DATE-TIME:2026-12-17T23:08:06.000Z\n#EXTINF:2.000,Amazon|8\nhttps://m/49830.ts\n";
            String backupLost = played(MAIN_1080, midAdMain);
            assertFalse("backup #EXT-X-ENDLIST never leaks to IVS", backupLost.contains("#EXT-X-ENDLIST"));
            assertTrue("backup lost mid-break falls back to main ad segments", backupLost.contains("Amazon"));
            assertTrue("backup lost mid-break still delivers stitched-ad cue so A2 covers the ad",
                    backupLost.contains("ID=\"stitched-ad-mid\""));
            assertTrue("backup lost mid-break inserts DISCONTINUITY before returning to main ad segments",
                    backupLost.contains("#EXT-X-DISCONTINUITY\n"));
            for (int ch = 0; ch < 33; ch++) StitchedAds.notePlayerAdCue("ch" + ch);
            assertTrue("PLAYER_AD_EPOCH stays bounded", StitchedAds.PLAYER_AD_EPOCH.size() <= 32);
            StitchedAds.PLAYER_AD_EPOCH.clear();
            String mainResumed = played(MAIN_1080, PlaylistTest.media(49831, 49831, "live", "live"));
            assertTrue("returning to live on a renumbered rendition after main played ads stamps source-live cue at 49831",
                    mainResumed.contains("ID=\"source-live-49831\",CLASS=\"twitch-stream-source\""));

            // Real multi-segment sliding window mid-roll rescue: live 1000..1005 -> ad at 1006 -> backup 1001..1006 (lagging, waits!)
            // -> next poll backup 1002..1007 -> stamps source-live-1007 & DISCONTINUITY at 1007 (NOT at oldest 1002!).
            reset();
            asked.clear();
            answers.clear();
            played(USHER, MAIN_MASTER);
            played(MAIN_1080, PlaylistTest.media(1000, 1000, "live", "live", "live", "live", "live", "live"));
            // Mid-roll starts at 1006; no backup ready yet -> adServed=true, served=1006, first=1001.
            assertTrue(played(MAIN_1080, PlaylistTest.media(1001, 1001, "live", "live", "live", "live", "live", "Amazon|1")).contains("Amazon"));
            StitchedAds.RENDITIONS.get(MAIN_1080).stream.restUntil = 0;
            StitchedAds.RENDITIONS.get(MAIN_1080).stream.refused.clear();
            // Backup opens at 1001..1006 (still at served=1006, no segment >= 1007 yet): does NOT burn adServed on old segment 1001!
            answers.put("gql:mobile_feed", token("FEED"));
            answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
            answers.put(FEED_1080, PlaylistTest.media(20, 1001, "live", "live", "live", "live", "live", "live"));
            String laggingRescue = played(MAIN_1080, PlaylistTest.media(1001, 1001, "live", "live", "live", "live", "live", "Amazon|1"));
            assertFalse("lagging backup does not prematurely burn live cue on stale segment 1001", laggingRescue.contains("source-live-1001"));
            // Next poll: backup advances to 1002..1007 -> stamps source-live-1007 right at the live transition!
            answers.put(FEED_1080, PlaylistTest.media(21, 1002, "live", "live", "live", "live", "live", "live"));
            String midrollRescued = played(MAIN_1080, PlaylistTest.media(1002, 1002, "live", "live", "live", "live", "Amazon|1", "Amazon|2"));
            assertTrue("mid-roll rescue stamps live cue at served+1 (1007)", midrollRescued.contains("ID=\"source-live-1007\""));
            assertFalse("mid-roll rescue never stamps live cue on oldest window segment 1002", midrollRescued.contains("ID=\"source-live-1002\""));

            // Unnumbered preroll (0..5) -> numbered live jump (5000..5005) stamps both 5000 and live edge 5005.
            reset();
            asked.clear();
            answers.clear();
            played(USHER, MAIN_MASTER);
            String preroll = StitchedAdsTest.captured(0, "site");
            assertTrue(played(MAIN_1080, preroll).contains("Amazon"));
            StitchedAds.RENDITIONS.get(MAIN_1080).stream.restUntil = 0;
            StitchedAds.RENDITIONS.get(MAIN_1080).stream.refused.clear();
            answers.put("gql:mobile_feed", token("FEED"));
            answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
            answers.put(FEED_1080, PlaylistTest.media(10, 5000, "live", "live", "live", "live", "live", "live"));
            String jumped = played(MAIN_1080, preroll);
            assertTrue(jumped.contains("ID=\"source-live-5000\""));
            assertTrue("sequence jump also stamps live edge 5005 for IVS live-edge seek", jumped.contains("ID=\"source-live-5005\""));
        } finally {
            StitchedAds.openMillis = savedOpen;
            slow = 0;
        }
    }

    @Test
    public void theBridgesReadNothingUntilThePatchFillsThem() {
        assertNull(StitchedAds.urlOf("request"));
        assertNull(StitchedAds.lockOf("request"));
        assertFalse(StitchedAds.cancelled("request"));
    }
}
