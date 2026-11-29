package io.github.sabopura.violatv.ads;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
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
    private static final String PBYP_360 = "https://apn11.playlist.ttvnw.net/v1/playlist/pbyp360.m3u8";
    private static final String MAIN_MASTER = "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + MAIN_1080 + "\n"
            + "#EXT-X-STREAM-INF:BANDWIDTH=630000,RESOLUTION=640x360,VIDEO=\"360p30\"\nhttps://apn11.playlist.ttvnw.net/v1/playlist/main360.m3u8\n";
    /** What the services answer, by address (a GraphQL query by its player type); a missing one fails as a 403 does. */
    private final java.util.Map<String, String> answers = new java.util.HashMap<>();
    private final List<String> asked = new ArrayList<>();

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        switches(true);
        StitchedAds.RENDITIONS.clear();
    }

    private static void switches(boolean on) throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.ADS_STITCHED] = on;
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    private String answer(String url, String post) throws IOException {
        String key = post == null ? url.replaceAll("play_session_id=\\w+", "play_session_id=new") : post.contains("mobile_feed") ? "gql:mobile_feed" : "gql:picture-by-picture";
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
            return new String(StitchedAds.all(in), StandardCharsets.UTF_8);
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
    public void aSessionThatGetsAdsTooGivesWayToTheSmallerOneWithAMarkWhereThePictureChanges() {
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(1000, 1000, "live", "live"));
        answers.put("gql:mobile_feed", token("FEED"));
        answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
        answers.put(FEED_1080, PlaylistTest.media(1000, 1000, "live", "Amazon|1", "Amazon|2"));
        String ads = PlaylistTest.media(1000, 1000, "live", "live", "Amazon|1");
        assertTrue(played(MAIN_1080, ads).contains("twitch-stitched-ad"));
        answers.put("gql:picture-by-picture", token("PBYP"));
        answers.put(backupUsher("PBYP"), "#EXT-X-STREAM-INF:BANDWIDTH=630000,RESOLUTION=640x360,VIDEO=\"360p30\"\n" + PBYP_360 + "\n");
        answers.put(PBYP_360, PlaylistTest.media(1001, 1001, "live", "live", "live", "live"));
        // The player has up to 1002: the smaller picture starts at 1003, marked.
        String small = played(MAIN_1080, PlaylistTest.media(1001, 1001, "live", "Amazon|1", "Amazon|2"));
        assertTrue(small.contains("#EXT-X-DISCONTINUITY\n#EXT-X-PROGRAM-DATE-TIME:2026-11-26T15:01:14"));
        // Back to the full picture after 1004: marked where it starts, 1005, once that is in the playlist.
        String full = played(MAIN_1080, PlaylistTest.media(1001, 1001, "live", "live", "live"));
        assertTrue(full.contains("#EXT-X-DISCONTINUITY\n#EXT-X-PROGRAM-DATE-TIME:2026-11-26T15:01:14"));
        String later = played(MAIN_1080, PlaylistTest.media(1003, 1003, "live", "live", "live"));
        assertTrue(later.contains("#EXT-X-MEDIA-SEQUENCE:1003\n"));
        assertTrue(later.contains("#EXT-X-DISCONTINUITY\n#EXT-X-PROGRAM-DATE-TIME:2026-11-26T15:01:10"));
        assertTrue(later.contains("#EXT-X-DISCONTINUITY\n#EXT-X-PROGRAM-DATE-TIME:2026-11-26T15:01:14"));
        // A window never starts before the last one did.
        assertTrue(played(MAIN_1080, PlaylistTest.media(1002, 1002, "live", "live", "live", "live")).contains("#EXT-X-MEDIA-SEQUENCE:1003\n"));
    }

    @Test
    public void withoutASessionTheAdsPlayAndNoneIsAskedForAWhile() {
        played(USHER, MAIN_MASTER);
        String ads = PlaylistTest.media(1000, 1000, "live", "Amazon|1");
        assertEquals(ads, played(MAIN_1080, ads));
        assertEquals(Arrays.asList("gql:mobile_feed", "gql:picture-by-picture"), asked);
        ads = PlaylistTest.media(1001, 1001, "Amazon|1", "Amazon|2");
        assertEquals(ads, played(MAIN_1080, ads));
        assertEquals(2, asked.size());
        // A session that opens but whose playlist can't be had is closed, and the ads play.
        StitchedAds.Stream stream = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
        stream.restUntil = 0;
        answers.put("gql:mobile_feed", token("FEED"));
        answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
        ads = PlaylistTest.media(1002, 1002, "Amazon|2", "Amazon|3");
        assertEquals(ads, played(MAIN_1080, ads));
        assertTrue(asked.contains(FEED_1080));
        assertNull(stream.backup);
        // A session whose renditions are none like the player's (only sound) serves nothing.
        answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=160000,VIDEO=\"audio_only\"\nhttps://a/audio.m3u8\n");
        ads = PlaylistTest.media(1003, 1003, "Amazon|3", "Amazon|4");
        assertEquals(ads, played(MAIN_1080, ads));
        // One whose master lists nothing counts as none, and then none is asked for a while.
        stream.backup = null;
        answers.put(backupUsher("FEED"), "#EXTM3U\n");
        ads = PlaylistTest.media(1004, 1004, "Amazon|4", "Amazon|5");
        assertEquals(ads, played(MAIN_1080, ads));
        assertTrue(stream.restUntil > 0);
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
    public void requestsGoOverHttpAndOnlyA200Counts() throws IOException {
        try (ServerSocket server = serve("HTTP/1.1 200 OK\r\nContent-Length: 2\r\nConnection: close\r\n\r\nok",
                "HTTP/1.1 200 OK\r\nContent-Length: 4\r\nConnection: close\r\n\r\npost",
                "HTTP/1.1 403 Forbidden\r\nContent-Length: 0\r\nConnection: close\r\n\r\n")) {
            String base = "http://127.0.0.1:" + server.getLocalPort();
            assertEquals("ok", StitchedAds.fetchText(base + "/get", null));
            assertEquals("post", StitchedAds.fetchText(base + "/gql", "{}"));
            try {
                StitchedAds.fetchText(base + "/denied", null);
                throw new AssertionError("a 403 was taken");
            } catch (IOException expected) {
                assertTrue(expected.getMessage().endsWith("answered 403"));
            }
        }
        assertTrue(StitchedAds.backupMaster("https://u/a.m3u8", new String[] {"t+1", "s"}).startsWith("https://u/a.m3u8?token=t%2B1&sig=s&play_session_id="));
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
    public void theBridgesReadNothingUntilThePatchFillsThem() {
        assertNull(StitchedAds.urlOf("request"));
        assertNull(StitchedAds.lockOf("request"));
        assertFalse(StitchedAds.cancelled("request"));
    }
}
