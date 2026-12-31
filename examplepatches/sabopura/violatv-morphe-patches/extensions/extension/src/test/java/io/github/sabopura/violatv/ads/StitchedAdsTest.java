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
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.zip.GZIPOutputStream;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Totals;

/** A stream's ads are played from a second session without ads, under the stream's numbers, and the player goes back after. */
public class StitchedAdsTest {
    private static final String USHER = "https://usher.ttvnw.net/api/channel/hls/cohhcarnage.m3u8?allow_source=true&token=MINE&sig=abc&play_session_id=1&p=5";
    private static final String MAIN_1080 = "https://apn11.playlist.ttvnw.net/v1/playlist/main1080.m3u8";
    private static final String FEED_1080 = "https://apn11.playlist.ttvnw.net/v1/playlist/feed1080.m3u8";
    private static final String FRONT_1080 = "https://apn11.playlist.ttvnw.net/v1/playlist/front1080.m3u8";
    private static final String PBYP_360 = "https://apn11.playlist.ttvnw.net/v1/playlist/pbyp360.m3u8";
    private static final String MAIN_MASTER = "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + MAIN_1080 + "\n"
            + "#EXT-X-STREAM-INF:BANDWIDTH=630000,RESOLUTION=640x360,VIDEO=\"360p30\"\nhttps://apn11.playlist.ttvnw.net/v1/playlist/main360.m3u8\n";
    interface HttpsOpener {
        java.net.HttpURLConnection open(java.net.URL url) throws IOException;
    }

    private static volatile HttpsOpener activeHttps;
    private static final java.net.URL REAL_HTTPS;

    static {
        try {
            REAL_HTTPS = new java.net.URL("https://127.0.0.1/");
        } catch (java.net.MalformedURLException impossible) {
            throw new AssertionError(impossible);
        }
        try {
            java.net.URL.setURLStreamHandlerFactory(protocol -> !"https".equals(protocol) ? null : new java.net.URLStreamHandler() {
                @Override protected int getDefaultPort() {
                    return 443;
                }

                @Override protected java.net.URLConnection openConnection(java.net.URL u) throws IOException {
                    HttpsOpener opener = activeHttps;
                    if (opener != null) return opener.open(u);
                    if (Thread.currentThread().getName().startsWith("ViolaTV-AdRace")) {
                        throw new java.io.InterruptedIOException("race test ended");
                    }
                    return new java.net.URL(REAL_HTTPS, u.toExternalForm()).openConnection();
                }
            });
        } catch (Error alreadyInstalled) {
            // Already registered in this test JVM.
        }
    }

    /** What the services answer, by address (a GraphQL query by its player type); a missing one fails as a 403 does. */
    private final java.util.Map<String, String> answers = new java.util.concurrent.ConcurrentHashMap<>();
    private final List<String> asked = Collections.synchronizedList(new ArrayList<>());

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        activeHttps = null;
        // A cancelled request can finish after its winner. Never let it see the next test's HTTP answers.
        awaitWorkers();
        io.github.sabopura.violatv.core.Switches.reset();
        io.github.sabopura.violatv.Fields.proxyUnchecked();
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        switches(true);
        io.github.sabopura.violatv.core.Switches.list(Features.LIST_ADS_SUPPORT_CHANNELS_CHANNELS);
        StitchedAds.RENDITIONS.clear();
        StitchedAds.STREAMS.clear();
        StitchedAds.avoidedAt = 0;
        StitchedAds.AVOIDED_ON.clear();
        StitchedAds.lastWinnerType = null;
        StitchedAds.lastWinnerAt = 0;
        StitchedAds.PLAYER_AD_EPOCH.clear();
    }

    private static void switches(boolean on) throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.ADS_STITCHED] = on;
        values[Features.ADS_PLAYLIST_PROXY] = false;
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    /** How long each answer takes, in milliseconds (a slow network). */
    private volatile long slow;

    private String answer(String url, String post) throws IOException {
        try {
            Thread.sleep(slow);
        } catch (InterruptedException woken) {
            Thread.currentThread().interrupt();
            throw new java.io.InterruptedIOException("interrupted");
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
        return "https://usher.ttvnw.net/api/channel/hls/cohhcarnage.m3u8?allow_source=true&token=" + token + "&sig=s" + token + "&play_session_id=new";
    }

    private java.net.HttpURLConnection mockHttpsConnection(java.net.URL u) {
        return mockHttpsConnection(u, null, 0);
    }

    private java.net.HttpURLConnection mockHttpsConnection(java.net.URL u, java.util.function.Predicate<String> delayPost, long delayMs) {
        return new java.net.HttpURLConnection(u) {
            private final ByteArrayOutputStream postBuf = new ByteArrayOutputStream();
            private byte[] responseBytes;
            private int code = -1;

            private void execute() throws IOException {
                if (code != -1) return;
                String post = doOutput ? new String(postBuf.toByteArray(), StandardCharsets.UTF_8) : null;
                if (post != null && delayPost != null && delayPost.test(post)) {
                    try {
                        Thread.sleep(delayMs);
                    } catch (InterruptedException woken) {
                        Thread.currentThread().interrupt();
                        throw new java.io.InterruptedIOException("interrupted");
                    }
                }
                try {
                    responseBytes = answer(url.toString(), post).getBytes(StandardCharsets.UTF_8);
                    code = 200;
                } catch (IOException denied) {
                    if (denied.getMessage() != null && denied.getMessage().endsWith("answered 403")) {
                        code = 403;
                        responseBytes = new byte[0];
                    } else {
                        throw denied;
                    }
                }
            }

            @Override public void connect() throws IOException { execute(); }
            @Override public void disconnect() {}
            @Override public boolean usingProxy() { return false; }
            @Override public OutputStream getOutputStream() { return postBuf; }
            @Override public int getResponseCode() throws IOException { execute(); return code; }
            @Override public java.io.InputStream getInputStream() throws IOException {
                execute();
                if (code != 200) throw new IOException(url + " answered " + code);
                return new java.io.ByteArrayInputStream(responseBytes);
            }
        };
    }

    /** IVS reads [body] at [url] through the hooked consumer across all 4 parallel production worker lanes. */
    private Request play(String url, byte[] body) {
        return play(url, body, this::mockHttpsConnection);
    }

    private Request play(String url, byte[] body, HttpsOpener opener) {
        return play(new Request(url), body, opener);
    }

    private Request play(Request request, byte[] body, HttpsOpener opener) {
        HttpsOpener saved = activeHttps;
        activeHttps = opener;
        try (MockedStatic<StitchedAds> ads = mockStatic(StitchedAds.class, CALLS_REAL_METHODS)) {
            ads.when(() -> StitchedAds.urlOf(any())).thenAnswer(call -> ((Request) call.getArgument(0)).url);
            ads.when(() -> StitchedAds.lockOf(any())).thenAnswer(call -> ((Request) call.getArgument(0)).lock);
            ads.when(() -> StitchedAds.cancelled(any())).thenAnswer(call -> ((Request) call.getArgument(0)).cancelled);
            boolean taken = StitchedAds.consume(ByteBufferConsumer.of(request, ByteBufferConsumer.provider(body, 7000, null)), request.callback());
            return taken ? request : null;
        } finally {
            activeHttps = saved;
        }
    }

    private String played(String url, String body) {
        Request request = play(url, body.getBytes(StandardCharsets.UTF_8));
        if (request == null) return null;
        assertEquals(Boolean.TRUE, request.lasts.get(request.lasts.size() - 1));
        return new String(request.body.toByteArray(), StandardCharsets.UTF_8);
    }

    private void candidate(String type, String key, String url, String media) {
        answers.put("gql:" + type, token(key));
        answers.put(backupUsher(key), MAIN_MASTER.replace(MAIN_1080, url));
        answers.put(url, media);
    }

    private static final String PREVIEW = USHER.replace("/api/channel/", "/api/v2/channel/").replace("MINE", "PREVIEW");

    private void openPreview(String url, String body) {
        played(PREVIEW, MAIN_MASTER.replace(MAIN_1080, url));
        played(url, body);
        played(USHER, MAIN_MASTER);
        asked.clear();
    }

    private static String previewWindow(int offset, int count) {
        String body = PlaylistTest.media(50 + offset, 9000 + offset, Collections.nCopies(count, "live").toArray(new String[0]));
        for (int i = count - 1; i >= 0; i--) {
            body = body.replace("15:01:" + (10 + 2 * i) + ".", "15:01:" + (10 + 2 * (i + offset)) + ".");
        }
        return body;
    }

    @Test
    public void repeatingTheLastPreviewDoesNotReleaseItsClock() {
        openPreview(FEED_1080, previewWindow(0, 2));
        String ads = PlaylistTest.media(0, -1, "Amazon|1");
        answers.put(FEED_1080, previewWindow(0, 3));
        String first = played(MAIN_1080, ads);
        assertTrue(first.contains("live9002.ts"));
        answers.remove(FEED_1080);
        StitchedAds.RENDITIONS.get(MAIN_1080).stream.restUntil = StitchedAds.now() + 10_000;
        assertEquals(first, played(MAIN_1080, ads));
        assertEquals(first, played(MAIN_1080, previewWindow(0, 3).replace(".137Z", ".886Z")));
        String next = played(MAIN_1080, previewWindow(0, 4).replace(".137Z", ".886Z"));
        assertFalse(next.contains("live9002.ts"));
        assertTrue(next.contains("live9003.ts"));
    }

    @Test
    public void returningAtTheSameNumberMustNotReassignTheBufferedPicture() {
        openPreview(FEED_1080, previewWindow(0, 2));
        answers.put(FEED_1080, previewWindow(0, 3));
        String first = played(MAIN_1080, PlaylistTest.media(0, -1, "Amazon|1"));
        assertTrue(first.contains("live9002.ts"));
        assertEquals(first, played(MAIN_1080, previewWindow(0, 3).replace(".137Z", ".886Z")));
        String next = played(MAIN_1080, previewWindow(0, 4).replace(".137Z", ".886Z"));
        assertFalse(next.contains("live9002.ts"));
        assertTrue(next.contains("live9003.ts"));
        assertTrue(next.contains("#EXT-X-DISCONTINUITY\n"));
    }

    @Test
    public void anExpiredOrUnstampedPreviewFallsThroughToAnotherDirectStream() throws Exception {
        for (boolean expired : new boolean[] {true, false}) {
            reset();
            openPreview(FEED_1080, previewWindow(0, 2));
            if (!expired) answers.put(FEED_1080, previewWindow(0, 3).replace("2026-11-26T15:01:14.137Z", ""));
            candidate("mobile_feed", "FRESH", FRONT_1080, previewWindow(1, 3));
            assertTrue(played(MAIN_1080, PlaylistTest.media(0, -1, "Amazon|1")).contains("live9003.ts"));
            assertEquals(FEED_1080, asked.get(0));
            assertTrue(asked.contains(FRONT_1080));
        }
    }

    @Test
    public void aFreshDirectConnectionReplacesAnExpiredDeferredPlaylist() {
        played(USHER, MAIN_MASTER);
        StitchedAds.Stream stream = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
        fillPollingSlots(stream, PlaylistTest.media(0, -1, "Amazon|1"));
        StitchedAds.rememberWarming(stream, new StitchedAds.Backup("frontpage", Master.read(MAIN_MASTER.replace(MAIN_1080, FRONT_1080))));
        candidate("frontpage", "REOPENED", FEED_1080, previewWindow(0, 3));
        assertTrue(played(MAIN_1080, PlaylistTest.media(0, -1, "Amazon|1")).contains("live9002.ts"));
        assertTrue(asked.contains(FRONT_1080));
        assertTrue(asked.indexOf("gql:frontpage") > asked.indexOf(FRONT_1080));
    }

    @Test
    public void thePreviewIsCheckedAgainOnReloadAndIsNeverAChannelWideBackup() {
        openPreview(FEED_1080, previewWindow(0, 2));
        answers.put(FEED_1080, previewWindow(0, 3));
        String ads = PlaylistTest.media(0, -1, "Amazon|1");
        assertTrue(played(MAIN_1080, ads).contains("live9002.ts"));
        answers.put(FEED_1080, previewWindow(1, 3).replace(".137Z", ".886Z"));
        candidate("mobile_feed", "FRESH", FRONT_1080, previewWindow(2, 3).replace(".137Z", ".779Z"));
        String renewed = played(MAIN_1080, ads);
        assertTrue(renewed.contains("live9004.ts"));
        assertFalse(renewed.contains("live9002.ts"));
        assertTrue(renewed.contains("#EXT-X-DISCONTINUITY\n"));
        assertFalse(renewed.contains(".886Z"));
        assertEquals(2, Collections.frequency(asked, FEED_1080));
        assertTrue(asked.contains(FRONT_1080));
    }

    @Test
    public void anEndedOrUnstampedPreviewCannotReviveAnOlderPicture() throws Exception {
        for (String latest : Arrays.asList(previewWindow(0, 3).replace("#EXT-X-PROGRAM-DATE-TIME:", "#other:"),
                previewWindow(0, 2) + "#EXT-X-ENDLIST\n")) {
            reset();
            played(PREVIEW, MAIN_MASTER.replace(MAIN_1080, FEED_1080));
            played(FEED_1080, previewWindow(0, 2));
            played(FEED_1080, latest);
            played(USHER, MAIN_MASTER);
            asked.clear();
            answers.put(FEED_1080, previewWindow(0, 2));
            candidate("mobile_feed", "FRESH", FRONT_1080, previewWindow(1, 3));
            assertTrue(played(MAIN_1080, PlaylistTest.media(0, -1, "Amazon|1")).contains("live9003.ts"));
            assertFalse(asked.contains(FEED_1080));
        }
    }

    @Test
    public void refreshingEitherMasterKeepsTheOriginalPreviewClock() {
        String previewMaster = MAIN_MASTER.replace(MAIN_1080, FEED_1080);
        played(PREVIEW, previewMaster);
        played(FEED_1080, previewWindow(0, 2));
        played(PREVIEW, previewMaster);
        played(USHER, MAIN_MASTER);
        played(USHER, MAIN_MASTER);
        answers.put(FEED_1080, previewWindow(0, 3));
        assertTrue(played(MAIN_1080, PlaylistTest.media(0, -1, "Amazon|1")).contains("live9002.ts"));
        assertEquals(Collections.singletonList(FEED_1080), asked);
    }

    @Test
    public void thePlayingPreviewBridgesANewPlayersEntirePreroll() {
        String ads = PlaylistTest.media(0, -1, "Amazon|1", "Amazon|2");
        openPreview(FEED_1080, PlaylistTest.media(50, 9000, "live", "live"));
        for (int i = 0; i < 16; i++) {
            answers.put(FEED_1080, previewWindow(i, 3));
            String body = played(MAIN_1080, ads);
            assertFalse(body.contains("Amazon"));
            assertTrue(body.contains("live" + (9002 + i) + ".ts"));
            assertFalse(body.contains("twitch-session"));
        }
        assertEquals(Collections.nCopies(16, FEED_1080), asked);
        String resumed = played(MAIN_1080, previewWindow(15, 4));
        assertTrue(resumed.contains("live9018.ts"));
        assertTrue(resumed.contains("#EXT-X-DISCONTINUITY\n"));
        assertEquals(16, asked.size());
    }

    @Test
    public void previewMustStillContainTheSameBroadcastTime() {
        String live = PlaylistTest.media(51, 9000, "live", "live");
        openPreview(FEED_1080, live);
        answers.put(FEED_1080, live.replace(".137Z", ".886Z"));
        candidate("mobile_feed", "NEW", FRONT_1080, PlaylistTest.media(1, 9001, "live", "live"));
        assertTrue(played(MAIN_1080, PlaylistTest.media(0, -1, "Amazon|1")).contains("live9002.ts"));
        assertEquals(FEED_1080, asked.get(0));
        assertTrue(asked.contains(FRONT_1080));
    }

    @Test
    public void coldStartCanUseTheAndroidPictureByPictureStream() {
        played(USHER, MAIN_MASTER);
        answers.put("gql:picture-by-picture-android", token("PBPANDROID"));
        answers.put(backupUsher("PBPANDROID"), "#EXT-X-STREAM-INF:BANDWIDTH=630000,RESOLUTION=640x360,VIDEO=\"360p30\"\n" + PBYP_360 + "\n");
        answers.put(PBYP_360, PlaylistTest.media(21, 805, "live", "live"));
        String actual = played(MAIN_1080, PlaylistTest.media(0, -1, "Amazon|1"));
        assertTrue(actual.contains("live806.ts"));
        assertFalse(actual.contains("Amazon"));
        assertEquals("android", StitchedAds.platformFor("picture-by-picture-android"));
        assertEquals("picture-by-picture", StitchedAds.playerTypeOf("picture-by-picture-android"));
        assertTrue(asked.contains(PBYP_360));
    }

    private void fillPollingSlots(StitchedAds.Stream stream, String ads) {
        for (int i = 0; i < StitchedAds.MAX_WARMING; i++) {
            String url = FEED_1080 + "?candidate=" + i;
            StitchedAds.rememberWarming(stream, new StitchedAds.Backup(StitchedAds.BACKUP_TYPES[i],
                    Master.read(MAIN_MASTER.replace(MAIN_1080, url))));
            answers.put(url, ads);
        }
    }

    @Test
    public void refreshingTheMasterDoesNotRestartADeferredPreroll() {
        played(USHER, MAIN_MASTER);
        String ads = PlaylistTest.media(0, -1, "Amazon|1");
        fillPollingSlots(StitchedAds.RENDITIONS.get(MAIN_1080).stream, ads);
        candidate("frontpage", "FP", FRONT_1080, ads);
        assertEquals(ads, played(MAIN_1080, ads));
        played(USHER, MAIN_MASTER);
        asked.clear();
        answers.remove("gql:frontpage");
        answers.put(FRONT_1080, previewWindow(0, 3));
        assertTrue(played(MAIN_1080, ads).contains("live9002.ts"));
        assertTrue(asked.contains(FRONT_1080));
        assertFalse(asked.contains("gql:frontpage"));
    }

    @Test
    public void aShortPrerollOnTheFifthProfileGetsAPollBeforeRestExpires() {
        String ads = PlaylistTest.media(0, -1, "Amazon|1", "Amazon|2");
        played(USHER, MAIN_MASTER);
        StitchedAds.Stream stream = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
        fillPollingSlots(stream, ads);
        candidate("frontpage", "FP", FRONT_1080, ads);
        assertEquals(ads, played(MAIN_1080, ads));
        stream.restUntil = StitchedAds.now() + 10_000;
        asked.clear();
        answers.put(FRONT_1080, PlaylistTest.media(0, 880, "Amazon|1", "live"));
        assertTrue(played(MAIN_1080, ads).contains("live881.ts"));
        awaitWorkers();
        assertTrue(asked.contains(FRONT_1080));
        assertTrue(asked.size() <= StitchedAds.MAX_WARMING);
        assertFalse(asked.stream().anyMatch(s -> s.startsWith("gql:")));
    }

    @Test
    public void emptyProgramTimeCannotOverrideAPrerollCounter() {
        played(USHER, MAIN_MASTER);
        String ads = PlaylistTest.media(20, -1, "Amazon|1", "Amazon|2");
        candidate("mobile_feed", "FEED", FEED_1080, ads);
        assertEquals(ads, played(MAIN_1080, ads));
        answers.put(FEED_1080, PlaylistTest.media(1, 10, "live", "live").replace("2026-11-26T15:01:12.137Z", ""));
        assertEquals(ads, played(MAIN_1080, ads));
        answers.put(FEED_1080, PlaylistTest.media(1, 10, "live", "live"));
        assertTrue(played(MAIN_1080, ads).contains("live11.ts"));
    }

    @Test
    public void aLocalPrerollCounterMustNotRejectAnEarlierBroadcastNumber() throws Exception {
        for (boolean main : new boolean[] {false, true}) {
            reset();
            played(USHER, MAIN_MASTER);
            String ads = PlaylistTest.media(20, -1, "Amazon|1", "Amazon|2");
            candidate("mobile_feed", "FEED", FEED_1080, ads);
            assertEquals(ads, played(MAIN_1080, ads));
            String live = PlaylistTest.media(21, 10, "Amazon|1", "live");
            answers.put(FEED_1080, main ? ads : live);
            String first = played(MAIN_1080, main ? live : ads);
            assertTrue(first.contains("live11.ts"));
            assertTrue(first.contains("#EXT-X-MEDIA-SEQUENCE:22\n"));
            assertFalse(first.contains("Amazon"));
            assertTrue(played(MAIN_1080, PlaylistTest.media(22, 11, "live", "live")).contains("live12.ts"));
        }
    }

    @Test
    public void theExactRetryTimeIsAlreadyEligible() {
        played(USHER, MAIN_MASTER);
        StitchedAds.Rendition r = StitchedAds.RENDITIONS.get(MAIN_1080);
        activeHttps = this::mockHttpsConnection;
        candidate("mobile_feed", "FEED", FEED_1080, previewWindow(0, 3));
        r.stream.restUntil = StitchedAds.now() + 20;
        try (MockedStatic<StitchedAds> clock = mockStatic(StitchedAds.class, CALLS_REAL_METHODS)) {
            clock.when(StitchedAds::now).thenReturn(r.stream.restUntil);
            assertEquals(1080, StitchedAds.cleanSession(r).variant.height);
        }
    }

    @Test
    public void sequenceZeroIsAlreadyPlayingAndKeepsFullPicturePriority() {
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(0, 0, "live"));
        StitchedAds.Rendition r = StitchedAds.RENDITIONS.get(MAIN_1080);
        assertEquals(0, r.served);
        candidate("mobile_feed", "FEED", FEED_1080, previewWindow(0, 3));
        candidate("autoplay", "SMALL", FRONT_1080, previewWindow(0, 3));
        activeHttps = u -> mockHttpsConnection(u, post -> post.contains("mobile_feed"), 1_500);
        long saved = StitchedAds.openMillis;
        try {
            StitchedAds.openMillis = 1_800;
            assertEquals("mobile_feed", StitchedAds.cleanSession(r).backup.type);
            assertFalse(asked.contains("gql:autoplay"));
        } finally {
            StitchedAds.openMillis = saved;
        }
    }

    @Test
    public void anEarlierFullPictureCanStillWinWhileTheFirstIsSlow() {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, previewWindow(0, 3));
        candidate("site-ios", "IOS", FRONT_1080, previewWindow(0, 3));
        activeHttps = u -> mockHttpsConnection(u, post -> post.contains("mobile_feed"), 1_300);
        StitchedAds.Ready ready = StitchedAds.cleanSession(StitchedAds.RENDITIONS.get(MAIN_1080));
        assertEquals("site-ios", ready.backup.type);
        assertFalse(asked.contains("gql:autoplay"));
    }

    @Test
    public void twoQualitiesOpeningTogetherShareOnlyTheMaster() {
        played(USHER, MAIN_MASTER);
        StitchedAds.Rendition high = StitchedAds.RENDITIONS.get(MAIN_1080);
        String small = MAIN_1080.replace("main1080", "main360");
        StitchedAds.Rendition low = StitchedAds.RENDITIONS.get(small);
        candidate("mobile_feed", "FEED", FEED_1080, previewWindow(10, 2));
        answers.put(backupUsher("FEED"), answers.get(backupUsher("FEED")).replace(small, PBYP_360));
        answers.put(PBYP_360, previewWindow(10, 3));
        activeHttps = url -> {
            if (url.toString().equals(FEED_1080)) {
                // IVS starts another quality while the first media request is still outstanding.
                StitchedAds.Ready joined = direct(low);
                assertEquals(360, joined.variant.height);
                assertEquals(9012L, joined.playlist.last());
            }
            return mockHttpsConnection(url);
        };
        StitchedAds.Ready first = direct(high);
        assertEquals(1080, first.variant.height);
        assertEquals(9011L, first.playlist.last());
        assertEquals(Arrays.asList("gql:mobile_feed", backupUsher("FEED"), PBYP_360, FEED_1080), asked);
        asked.clear();
        assertEquals(360, direct(low).variant.height);
        assertEquals(Arrays.asList("gql:mobile_feed", backupUsher("FEED"), PBYP_360), asked);
    }

    private static StitchedAds.Ready direct(StitchedAds.Rendition r) {
        return StitchedAds.openDirect(r.stream, r, "mobile_feed", StitchedAds.now() + 5_000,
                new java.util.concurrent.atomic.AtomicBoolean());
    }

    @Test
    public void aCancelledQualityDoesNotCancelTheOtherQualitysRequest() throws Exception {
        played(USHER, MAIN_MASTER);
        StitchedAds.Rendition high = StitchedAds.RENDITIONS.get(MAIN_1080);
        java.util.concurrent.CountDownLatch waiting = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CompletableFuture<Master> other = new java.util.concurrent.CompletableFuture<>() {
            @Override public Master get(long millis, java.util.concurrent.TimeUnit unit)
                    throws InterruptedException, java.util.concurrent.ExecutionException, java.util.concurrent.TimeoutException {
                waiting.countDown();
                return super.get(millis, unit);
            }
        };
        activeHttps = this::mockHttpsConnection;
        high.stream.openingMasters.put("mobile_feed", other);
        java.util.concurrent.FutureTask<Boolean> join = new java.util.concurrent.FutureTask<>(() ->
                direct(high) == null && Thread.currentThread().isInterrupted());
        Thread thread = new Thread(join);
        thread.start();
        try {
            assertTrue(waiting.await(2, java.util.concurrent.TimeUnit.SECONDS));
        } finally {
            thread.interrupt();
        }
        assertTrue(join.get(2, java.util.concurrent.TimeUnit.SECONDS));
        assertEquals(other, high.stream.openingMasters.get("mobile_feed"));
        assertFalse(other.isDone());
        assertTrue(asked.isEmpty());
        candidate("mobile_feed", "FEED", FEED_1080, previewWindow(10, 2));
        other.complete(null);
        assertEquals(1080, direct(high).variant.height);
    }

    @Test
    public void anOverlappingSearchUsesTheOtherQualitysNewlyLiveSession() throws Exception {
        played(USHER, MAIN_MASTER);
        StitchedAds.Rendition high = StitchedAds.RENDITIONS.get(MAIN_1080);
        String small = MAIN_1080.replace("main1080", "main360");
        StitchedAds.Rendition low = StitchedAds.RENDITIONS.get(small);
        StitchedAds.Stream stream = high.stream;
        stream.refused.addAll(Arrays.asList(StitchedAds.BACKUP_TYPES));
        stream.refused.remove("mobile_feed");
        stream.refused.remove("thunderdome");
        candidate("mobile_feed", "FEED", FEED_1080, previewWindow(10, 2));
        answers.put(backupUsher("FEED"), answers.get(backupUsher("FEED")).replace(small, PBYP_360));
        answers.put(PBYP_360, PlaylistTest.media(0, -1, "Amazon|1"));
        CountDownLatch lastAttempt = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        activeHttps = url -> {
            if (url.toString().equals(StitchedAds.GQL) && asked.contains(PBYP_360)) {
                lastAttempt.countDown();
                awaitResponse(release);
            }
            return mockHttpsConnection(url);
        };
        FutureTask<StitchedAds.Ready> delayed = new FutureTask<>(() -> StitchedAds.cleanSession(low));
        new Thread(delayed).start();
        try {
            assertTrue(lastAttempt.await(2, TimeUnit.SECONDS));
            assertEquals(1080, StitchedAds.cleanSession(high).variant.height);
            assertTrue(stream.warming.isEmpty());
            answers.put(PBYP_360, previewWindow(10, 3));
        } finally {
            release.countDown();
        }
        StitchedAds.Ready resumed = delayed.get(2, TimeUnit.SECONDS);
        assertEquals(0, stream.restUntil);
        assertEquals(360, resumed.variant.height);
        assertEquals(9012, resumed.playlist.last());
        assertEquals(stream.backup, resumed.backup);
        assertEquals(1, Collections.frequency(asked, "gql:mobile_feed"));
        assertEquals(2, Collections.frequency(asked, PBYP_360));
    }

    private static void awaitResponse(CountDownLatch release) throws IOException {
        try {
            if (!release.await(3, TimeUnit.SECONDS)) throw new AssertionError("expected the other request");
        } catch (InterruptedException cancelled) {
            Thread.currentThread().interrupt();
            throw new java.io.InterruptedIOException();
        }
    }

    @Test
    public void aDeniedRequestIsSharedButAnInterruptedOwnerCanBeReplaced() throws Exception {
        for (int scenario = 0; scenario < 3; scenario++) {
            boolean cancelled = scenario == 2;
            java.util.concurrent.atomic.AtomicBoolean won = new java.util.concurrent.atomic.AtomicBoolean();
            played(USHER, MAIN_MASTER);
            StitchedAds.Rendition high = StitchedAds.RENDITIONS.get(MAIN_1080);
            String small = MAIN_1080.replace("main1080", "main360");
            StitchedAds.Rendition low = StitchedAds.RENDITIONS.get(small);
            if (cancelled) {
                candidate("mobile_feed", "FEED", FEED_1080, previewWindow(10, 2));
                answers.put(backupUsher("FEED"), answers.get(backupUsher("FEED")).replace(small, PBYP_360));
                answers.put(PBYP_360, previewWindow(10, 3));
            }
            CountDownLatch started = new CountDownLatch(1);
            CountDownLatch release = new CountDownLatch(1);
            FutureTask<StitchedAds.Ready> owner = new FutureTask<>(() -> StitchedAds.openDirect(
                    high.stream, high, "mobile_feed", StitchedAds.now() + 5_000, won));
            Thread opener = new Thread(owner);
            activeHttps = url -> {
                if (Thread.currentThread() == opener && url.toString().equals(StitchedAds.GQL)) {
                    started.countDown();
                    awaitResponse(release);
                }
                if (url.toString().equals(PBYP_360)) assertEquals(1080, direct(high).variant.height);
                return mockHttpsConnection(url);
            };
            FutureTask<StitchedAds.Ready> follower = new FutureTask<>(() -> direct(low));
            opener.start();
            try {
                assertTrue(started.await(2, TimeUnit.SECONDS));
                java.util.concurrent.CompletableFuture<Master> inFlight = high.stream.openingMasters.get("mobile_feed");
                new Thread(follower).start();
                long limit = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
                while (inFlight.getNumberOfDependents() == 0 && System.nanoTime() < limit) Thread.sleep(1);
                assertTrue(inFlight.getNumberOfDependents() > 0);
                if (cancelled) opener.interrupt();
                else {
                    // Another profile can win just before the server's denial reaches the opener.
                    if (scenario == 1) won.set(true);
                    release.countDown();
                }
                assertNull(owner.get(2, TimeUnit.SECONDS));
                if (cancelled) assertEquals(360, follower.get(2, TimeUnit.SECONDS).variant.height);
                else assertNull(follower.get(2, TimeUnit.SECONDS));
                assertEquals(1, Collections.frequency(asked, "gql:mobile_feed"));
                assertTrue(high.stream.openingMasters.isEmpty());
            } finally {
                release.countDown();
                owner.cancel(true);
                follower.cancel(true);
            }
            asked.clear();
        }
    }

    @Test
    public void twoQualitiesCanFinishTheSameDeferredPreroll() {
        played(USHER, MAIN_MASTER);
        StitchedAds.Rendition high = StitchedAds.RENDITIONS.get(MAIN_1080);
        String small = MAIN_1080.replace("main1080", "main360");
        StitchedAds.Rendition low = StitchedAds.RENDITIONS.get(small);
        StitchedAds.Backup held = new StitchedAds.Backup("mobile_feed",
                Master.read(MAIN_MASTER.replace(MAIN_1080, FEED_1080).replace(small, PBYP_360)));
        high.stream.deferred.put(held.key, held);
        answers.put(FEED_1080, PlaylistTest.media(0, -1, "Amazon|1"));
        answers.put(PBYP_360, previewWindow(10, 3));
        activeHttps = url -> {
            if (url.toString().equals(FEED_1080)) {
                StitchedAds.Ready next = direct(low);
                assertFalse(asked.contains("gql:mobile_feed"));
                assertEquals(360, next.variant.height);
                StitchedAds.activateBackup(high.stream, low, next);
            }
            return mockHttpsConnection(url);
        };
        assertNull(direct(high));
        assertTrue(high.stream.deferred.isEmpty());
        assertEquals(held, high.stream.backup);
        assertEquals(Arrays.asList(PBYP_360, FEED_1080), asked);
    }

    @Test
    public void expiredDeferredMediaDoesNotTakeTheNextReturnCheck() {
        played(USHER, MAIN_MASTER);
        StitchedAds.Rendition r = StitchedAds.RENDITIONS.get(MAIN_1080);
        StitchedAds.Backup expired = new StitchedAds.Backup("mobile_feed", Master.read(MAIN_MASTER));
        r.stream.deferred.put(expired.key, expired);
        activeHttps = this::mockHttpsConnection;
        assertNull(StitchedAds.fetchWarming(r.stream, expired, MAIN_1080, StitchedAds.now() + 5_000,
                Long.MAX_VALUE, Thread.currentThread(), new java.util.concurrent.atomic.AtomicBoolean()));
        assertTrue(r.stream.deferred.isEmpty());
        StitchedAds.Backup newer = new StitchedAds.Backup(expired.key, Master.read(MAIN_MASTER));
        r.stream.deferred.put(newer.key, newer);
        assertNull(StitchedAds.fetchWarming(r.stream, expired, MAIN_1080, StitchedAds.now() + 5_000,
                Long.MAX_VALUE, Thread.currentThread(), new java.util.concurrent.atomic.AtomicBoolean()));
        assertEquals(newer, r.stream.deferred.get(newer.key));
    }

    @Test
    public void aLateSmallWinnerDoesNotReplaceTheFullPicture() {
        played(USHER, MAIN_MASTER);
        StitchedAds.Rendition high = StitchedAds.RENDITIONS.get(MAIN_1080);
        String small = MAIN_1080.replace("main1080", "main360");
        StitchedAds.Rendition low = StitchedAds.RENDITIONS.get(small);
        StitchedAds.Backup full = new StitchedAds.Backup("mobile_feed",
                Master.read(MAIN_MASTER.replace(MAIN_1080, FEED_1080).replace(small, PBYP_360)));
        high.stream.backup = full;
        StitchedAds.Backup bridge = new StitchedAds.Backup("thunderdome",
                Master.read(MAIN_MASTER.substring(MAIN_MASTER.lastIndexOf("#EXT-X-STREAM-INF:"))));
        StitchedAds.Ready next = new StitchedAds.Ready(bridge, bridge.master.like(low.variant),
                Playlist.read(previewWindow(10, 3)));
        assertEquals(next, StitchedAds.activateBackup(high.stream, low, next));
        assertEquals(full, high.stream.backup);
        answers.put(PBYP_360, previewWindow(10, 3));
        activeHttps = this::mockHttpsConnection;
        assertEquals(full, direct(low).backup);
        assertEquals(Collections.singletonList(PBYP_360), asked);
        answers.put(PBYP_360, PlaylistTest.media(0, -1, "Amazon|1"));
        assertNull(direct(low));
        answers.remove(PBYP_360);
        assertNull(direct(low));
        assertEquals(full, high.stream.backup);
        assertEquals(Arrays.asList(PBYP_360, PBYP_360, PBYP_360), asked);
        assertNull(StitchedAds.openDirect(high.stream, low, full.type, StitchedAds.now(),
                new java.util.concurrent.atomic.AtomicBoolean()));
        assertEquals(3, asked.size());
        java.util.concurrent.atomic.AtomicBoolean won = new java.util.concurrent.atomic.AtomicBoolean();
        answers.put(PBYP_360, previewWindow(10, 4));
        activeHttps = url -> {
            won.set(true);
            return mockHttpsConnection(url);
        };
        assertNull(StitchedAds.openDirect(high.stream, low, full.type, StitchedAds.now() + 5_000, won));
        assertEquals(full, high.stream.backup);
    }

    @Test
    public void aDeferredRequestKeepsItsPlaceWhenTheCallerRunsOutOfTime() {
        played(USHER, MAIN_MASTER);
        StitchedAds.Rendition r = StitchedAds.RENDITIONS.get(MAIN_1080);
        StitchedAds.Backup held = new StitchedAds.Backup("mobile_feed", Master.read(MAIN_MASTER));
        r.stream.deferred.put(held.key, held);
        activeHttps = this::mockHttpsConnection;
        assertNull(StitchedAds.openDirect(r.stream, r, held.type, StitchedAds.now() - 1,
                new java.util.concurrent.atomic.AtomicBoolean()));
        assertTrue(asked.isEmpty());
        assertEquals(held, r.stream.deferred.get(held.key));
        activeHttps = url -> {
            Thread.currentThread().interrupt();
            throw new java.io.InterruptedIOException();
        };
        try {
            assertNull(direct(r));
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
        assertEquals(held, r.stream.deferred.get(held.key));
    }

    @Test
    public void aFastSmallerWinnerDoesNotOpenEveryRemainingProfile() {
        played(USHER, MAIN_MASTER);
        StitchedAds.Rendition r = StitchedAds.RENDITIONS.get(MAIN_1080);
        r.stream.refused.addAll(Arrays.asList("site-ios", "site-ps5", "popout", "frontpage", "embed"));
        activeHttps = this::mockHttpsConnection;
        answers.put("gql:thunderdome", token("SMALL"));
        answers.put(backupUsher("SMALL"), "#EXT-X-STREAM-INF:BANDWIDTH=630000,RESOLUTION=640x360,VIDEO=\"360p30\"\n" + PBYP_360 + "\n");
        answers.put(PBYP_360, previewWindow(0, 3));
        assertEquals(360, StitchedAds.cleanSession(r).variant.height);
        awaitWorkers();
        assertEquals(Arrays.asList("gql:mobile_feed", "gql:thunderdome", backupUsher("SMALL"), PBYP_360), asked);
    }

    @Test
    public void warmCandidatesNeverWaitForAFullPictureHeadStart() {
        java.util.concurrent.CountDownLatch second = new java.util.concurrent.CountDownLatch(1);
        StitchedAds.Ready ready = new StitchedAds.Ready(null, null, Playlist.read(previewWindow(0, 3)));
        assertEquals(ready, StitchedAds.race(Arrays.asList(1, 2), StitchedAds.now() + 5_000, 0,
                new boolean[1], lane -> {
                    if (lane == 2) {
                        second.countDown();
                        return null;
                    }
                    try {
                        return second.await(1, java.util.concurrent.TimeUnit.SECONDS) ? ready : null;
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                        return null;
                    }
                }));
    }

    @Test
    public void theFullPictureWithinItsNetworkTimeoutDoesNotStartFourExtraRequests() {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, previewWindow(0, 3));
        activeHttps = u -> mockHttpsConnection(u, post -> post.contains("mobile_feed"), 2_250);
        assertEquals(1080, StitchedAds.cleanSession(StitchedAds.RENDITIONS.get(MAIN_1080)).variant.height);
        awaitWorkers();
        assertEquals(StitchedAds.FULL_PICTURE_TYPES + 2, asked.size());
        assertFalse(asked.contains("gql:autoplay"));
    }

    @Test
    public void theOnlyPlayableFullPictureCanFinishWhileSmallerOnesFail() {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, previewWindow(0, 3));
        Request first = play(MAIN_1080, PlaylistTest.media(0, -1, "Amazon|1").getBytes(StandardCharsets.UTF_8),
                u -> mockHttpsConnection(u, post -> post.contains("mobile_feed"), 3_300));
        String received = new String(first.body.toByteArray(), StandardCharsets.UTF_8);
        assertTrue(received, received.contains("live9002.ts"));
        assertEquals(1, Collections.frequency(asked, FEED_1080));
    }

    @Test
    public void frozenAudioDoesNotKeepTheOnlyPlayableProfileAfterItsOwnRetryTime() {
        String audioOnly = "#EXT-X-STREAM-INF:BANDWIDTH=32000,VIDEO=\"audio_only\"\n";
        String audio = MAIN_1080.replace("main1080", "audio_only");
        played(USHER, MAIN_MASTER + audioOnly + audio + "\n");
        played(audio, PlaylistTest.media(900, 900, "live", "live", "live"));
        answers.put("gql:mobile_feed", token("FEED"));
        answers.put(backupUsher("FEED"), audioOnly + FEED_1080 + "\n");
        answers.put(FEED_1080, PlaylistTest.media(1, 899, "Amazon|old", "live", "live"));
        String ad = PlaylistTest.media(902, 902, "live", "Amazon|1");
        assertEquals(ad, played(audio, ad));
        StitchedAds.Stream stream = StitchedAds.RENDITIONS.get(audio).stream;
        stream.audioRestUntil = StitchedAds.now() - 1;
        stream.restUntil = StitchedAds.now() + 10_000;
        answers.put(backupUsher("FEED"), audioOnly + FRONT_1080 + "\n");
        answers.put(FRONT_1080, PlaylistTest.media(10, 904, "live", "live"));
        asked.clear();
        String back = played(audio, PlaylistTest.media(903, 903, "Amazon|1", "Amazon|2"));
        assertEquals(905L, Playlist.read(back).last());
        assertFalse(Playlist.read(back).hasAd());
        assertEquals(1, Collections.frequency(asked, "gql:mobile_feed"));
    }

    @Test
    public void aFailedAudioSearchCannotDelayTheFirstVideoAfterAMasterRefresh() {
        String audio = MAIN_1080.replace("main1080", "audio_only");
        String master = MAIN_MASTER + "#EXT-X-STREAM-INF:BANDWIDTH=32000,VIDEO=\"audio_only\"\n" + audio + "\n";
        played(USHER, master);
        candidate("mobile_feed", "FEED", FEED_1080, previewWindow(0, 3));
        String ads = PlaylistTest.media(0, -1, "Amazon|1");
        assertEquals(ads, played(audio, ads));
        assertFalse(asked.contains(FEED_1080));
        awaitWorkers();
        asked.clear();
        played(USHER, master);
        assertEquals(ads, played(audio, ads));
        assertTrue(asked.isEmpty());
        StitchedAds.RENDITIONS.get(audio).stream.audioRestUntil = StitchedAds.now() - 1;
        assertEquals(ads, played(audio, ads));
        assertTrue(asked.contains("gql:mobile_feed"));
        played(USHER, master);
        assertTrue(played(MAIN_1080, ads).contains("live9002.ts"));
    }

    @Test
    public void aSlowFullPictureRequestCannotUseUpTheWholeDirectPreroll() {
        played(USHER, MAIN_MASTER);
        answers.put("gql:picture-by-picture-android", token("VIDEO"));
        answers.put(backupUsher("VIDEO"), "#EXT-X-STREAM-INF:BANDWIDTH=630000,RESOLUTION=640x360,VIDEO=\"360p30\"\n" + PBYP_360 + "\n");
        answers.put(PBYP_360, previewWindow(0, 3));
        long saved = StitchedAds.openMillis;
        try {
            StitchedAds.openMillis = 1_800;
            Request first = play(MAIN_1080, PlaylistTest.media(0, -1, "Amazon|1").getBytes(StandardCharsets.UTF_8),
                    u -> mockHttpsConnection(u, post -> post.contains("ios"), 3_000));
            String received = new String(first.body.toByteArray(), StandardCharsets.UTF_8);
            assertTrue(received, received.contains("live9002.ts"));
            assertFalse(received.contains("Amazon"));
            assertEquals(1, Collections.frequency(asked, PBYP_360));
        } finally {
            StitchedAds.openMillis = saved;
        }
    }

    @Test
    public void refreshingTheSameMasterDoesNotRestartFailedRequestsDuringAPreroll() {
        played(USHER, MAIN_MASTER);
        String ads = PlaylistTest.media(0, -1, "Amazon|1", "Amazon|2");
        candidate("mobile_feed", "FEED", FEED_1080, ads);
        assertEquals(ads, played(MAIN_1080, ads));
        awaitWorkers();
        long retryAt = StitchedAds.RENDITIONS.get(MAIN_1080).stream.restUntil;
        assertTrue(retryAt > StitchedAds.now());
        asked.clear();
        played(USHER, MAIN_MASTER);
        assertEquals(ads, played(MAIN_1080, ads));
        awaitWorkers();
        assertEquals(Collections.singletonList(FEED_1080), asked);
        assertEquals(retryAt, StitchedAds.RENDITIONS.get(MAIN_1080).stream.restUntil);
        answers.put(FEED_1080, previewWindow(0, 3));
        assertTrue(played(MAIN_1080, ads).contains("live9002.ts"));
    }

    @Test
    public void aVerifiedPreviewKeepsPlayingWithoutCheckingAnOldBackupFirst() {
        openPreview(FEED_1080, previewWindow(0, 2));
        StitchedAds.Stream stream = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
        stream.backup = new StitchedAds.Backup("mobile_feed", Master.read(MAIN_MASTER.replace(MAIN_1080, FRONT_1080)));
        String ads = PlaylistTest.media(0, -1, "Amazon|1");
        answers.put(FRONT_1080, previewWindow(10, 3));
        answers.put(FEED_1080, previewWindow(0, 3));
        assertTrue(played(MAIN_1080, ads).contains("live9002.ts"));
        answers.put(FEED_1080, previewWindow(1, 3));
        assertTrue(played(MAIN_1080, ads).contains("live9003.ts"));
        assertEquals(Arrays.asList(FEED_1080, FEED_1080), asked);
        answers.remove(FEED_1080);
        assertTrue(played(MAIN_1080, ads).contains("live9012.ts"));
        assertEquals(FRONT_1080, asked.get(asked.size() - 1));
    }

    @Test
    public void aBrokenInheritedBackupCannotHideAFreshPreview() {
        openPreview(FEED_1080, previewWindow(0, 2));
        StitchedAds.Stream stream = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
        stream.backup = new StitchedAds.Backup("mobile_feed", Master.read(MAIN_MASTER.replace(MAIN_1080, FRONT_1080)));
        answers.put(FEED_1080, previewWindow(0, 3));
        String body = played(MAIN_1080, PlaylistTest.media(0, -1, "Amazon|1"));
        assertTrue(body.contains("live9002.ts"));
        assertEquals(Collections.singletonList(FEED_1080), asked);
    }

    @Test
    public void aSupportedOrEndedPreviewIsNotOfferedToANewPlayer() {
        String window = previewWindow(0, 3);
        assertNull(Playlist.read(window + "#EXT-X-ENDLIST\n").liveEdgeTime());
        assertNull(Playlist.read("#EXTM3U\n").liveEdgeTime());
        SupportTest.support("cohhcarnage");
        played(PREVIEW, MAIN_MASTER.replace(MAIN_1080, FEED_1080));
        played(FEED_1080, window);
        io.github.sabopura.violatv.core.Switches.list(Features.LIST_ADS_SUPPORT_CHANNELS_CHANNELS);
        played(USHER, MAIN_MASTER);
        asked.clear();
        answers.put(FEED_1080, window);
        candidate("mobile_feed", "NEW", FRONT_1080, previewWindow(1, 3));
        assertTrue(played(MAIN_1080, PlaylistTest.media(0, -1, "Amazon|1")).contains("live9003.ts"));
        assertFalse(asked.contains(FEED_1080));
    }

    @Test
    public void aRepeatedAnchorCannotNameBothTheLastAdAndTheLiveEdge() {
        played(USHER, MAIN_MASTER);
        String raw = PlaylistTest.media(1, 100, "Amazon|1", "live", "live")
                .replace("#EXT-X-PROGRAM-DATE-TIME:2026-11-26T15:01:14", "#EXT-X-TWITCH-LIVE-SEQUENCE:100\n#EXT-X-PROGRAM-DATE-TIME:2026-11-26T15:01:14");
        Playlist conflicting = Playlist.read(raw);
        assertEquals(100, conflicting.lastAd());
        assertEquals(100, conflicting.last());
        assertFalse(StitchedAds.RENDITIONS.get(MAIN_1080).returningLive(conflicting));
    }

    @Test
    public void aSmallerVideoRequestDoesNotBorrowTheFullResolutionPreview() {
        openPreview(FEED_1080, previewWindow(0, 2));
        answers.put(FEED_1080, previewWindow(0, 3));
        String ads = PlaylistTest.media(0, -1, "Amazon|1");
        assertEquals(ads, played(MAIN_1080.replace("main1080", "main360"), ads));
        assertFalse(asked.contains(FEED_1080));
    }

    @Test
    public void anAudioPollCannotRetireAWorkingVideoOnlyBackup() {
        String audio = MAIN_1080.replace("main1080", "audio_only");
        played(USHER, MAIN_MASTER + "#EXT-X-STREAM-INF:BANDWIDTH=32000,VIDEO=\"audio_only\"\n" + audio + "\n");
        candidate("mobile_feed", "VIDEO", FRONT_1080, previewWindow(0, 3));
        String ads = PlaylistTest.media(0, -1, "Amazon|1");
        assertTrue(played(MAIN_1080, ads).contains("live9002.ts"));
        assertEquals(ads, played(audio, ads));
        answers.put(FRONT_1080, previewWindow(1, 3));
        assertTrue(played(MAIN_1080, ads).contains("live9003.ts"));
    }

    @Test
    public void audioCannotRemoveVideoCandidatesWaitingForTheProgram() {
        String audio = MAIN_1080.replace("main1080", "audio_only");
        played(USHER, MAIN_MASTER + "#EXT-X-STREAM-INF:BANDWIDTH=32000,VIDEO=\"audio_only\"\n" + audio + "\n");
        StitchedAds.Stream stream = StitchedAds.RENDITIONS.get(audio).stream;
        Master video = Master.read(MAIN_MASTER.replace(MAIN_1080, FRONT_1080));
        for (String type : new String[]{"site-ios", "popout", "site-ps5", "embed", "mobile_feed"}) {
            StitchedAds.Backup waiting = new StitchedAds.Backup(type, video);
            StitchedAds.rememberWarming(stream, waiting);
        }
        String ads = PlaylistTest.media(0, -1, "Amazon|1");
        assertEquals(ads, played(audio, ads));
        assertFalse(asked.contains(FRONT_1080));
        assertEquals(4, stream.warming.size());
        assertTrue(stream.deferred.containsKey("mobile_feed"));
        answers.put(FRONT_1080, previewWindow(0, 3));
        assertTrue(played(MAIN_1080, ads).contains("live9002.ts"));
    }

    @Test
    public void missingResolutionIsNotAnAudioTrack() {
        String audio = MAIN_1080.replace("main1080", "audio_only");
        String noHeight = MAIN_MASTER.replace("RESOLUTION=1920x1080,", "");
        played(PREVIEW, noHeight.replace(MAIN_1080, FEED_1080));
        played(FEED_1080, previewWindow(0, 2));
        played(USHER, MAIN_MASTER + "#EXT-X-STREAM-INF:BANDWIDTH=32000,VIDEO=\"audio_only\"\n" + audio + "\n");
        answers.put(FEED_1080, previewWindow(0, 3));
        candidate("mobile_feed", "VIDEO", FRONT_1080, previewWindow(0, 3));
        String ads = PlaylistTest.media(0, -1, "Amazon|1");
        assertEquals(ads, played(audio, ads));
        assertFalse(asked.contains(FEED_1080));
        assertFalse(asked.contains(MAIN_1080.replace("main1080", "main360")));
        assertNull(Master.read(MAIN_MASTER).like(StitchedAds.RENDITIONS.get(audio).variant));
        assertFalse(asked.contains(FRONT_1080));
    }

    @Test
    public void anAudioRequestNeverBorrowsThePlayingVideoPreview() {
        String audio = MAIN_1080.replace("main1080", "audio_only");
        played(PREVIEW, MAIN_MASTER.replace(MAIN_1080, FEED_1080));
        played(FEED_1080, previewWindow(0, 2));
        played(USHER, MAIN_MASTER + "#EXT-X-STREAM-INF:BANDWIDTH=32000,VIDEO=\"audio_only\"\n" + audio + "\n");
        answers.put(FEED_1080, previewWindow(0, 3));
        String ads = PlaylistTest.media(0, -1, "Amazon|1");
        assertTrue(played(MAIN_1080, ads).contains("live9002.ts"));
        asked.clear();
        assertEquals(ads, played(audio, ads));
        assertFalse(asked.contains(FEED_1080));

        // Audio may also be the full player's very first request.
        played(PREVIEW, MAIN_MASTER.replace(MAIN_1080, FEED_1080));
        played(FEED_1080, previewWindow(0, 2));
        played(USHER, MAIN_MASTER + "#EXT-X-STREAM-INF:BANDWIDTH=32000,VIDEO=\"audio_only\"\n" + audio + "\n");
        asked.clear();
        assertEquals(ads, played(audio, ads));
        assertFalse(asked.contains(FEED_1080));
    }

    @Test
    public void aDirectCandidateOutsideThePollingPoolCanFinishItsOriginalAd() {
        played(USHER, MAIN_MASTER);
        String ads = PlaylistTest.media(0, -1, "Amazon|1", "Amazon|2");
        StitchedAds.Rendition main = StitchedAds.RENDITIONS.get(MAIN_1080);
        StitchedAds.Stream stream = main.stream;
        fillPollingSlots(stream, ads);
        candidate("frontpage", "FP", FRONT_1080, ads);
        assertEquals(ads, played(MAIN_1080, ads));
        assertEquals(StitchedAds.MAX_WARMING, stream.warming.size());
        answers.remove("gql:frontpage");
        asked.clear();
        // No intervening poll (for instance returning to the foreground after the rest expired).
        stream.restUntil = StitchedAds.now() - 1;
        assertEquals(ads, played(MAIN_1080, ads));
        assertEquals(1, Collections.frequency(asked, FRONT_1080));
        answers.put(FRONT_1080, PlaylistTest.media(0, 880, "Amazon|1", "live"));
        stream.restUntil = StitchedAds.now() - 1;
        assertTrue(played(MAIN_1080, ads).contains("live881.ts"));
        assertEquals(2, Collections.frequency(asked, FRONT_1080));
        assertFalse(asked.contains("gql:frontpage"));
    }

    @Test
    public void anotherWarmPictureCanTakeOverWhenTheWinnerGetsAdsAgain() {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, captured(12, "site"));
        candidate("site-ios", "IOS", FRONT_1080, captured(12, "site"));
        assertTrue(Playlist.read(played(MAIN_1080, captured(0, "site"))).hasAd());
        answers.put(FEED_1080, captured(13, "site"));
        assertEquals(70386L, Playlist.read(played(MAIN_1080, captured(1, "site"))).last());
        // A cancelled concurrent poll from the previous refresh can still be finishing its read.
        awaitWorkers();
        asked.clear();
        answers.put(FRONT_1080, captured(15, "site"));
        played(MAIN_1080, captured(2, "site"));
        assertEquals("no extra requests while the active backup works", Collections.singletonList(FEED_1080), asked);
        answers.put(FEED_1080, captured(12, "site"));
        asked.clear();
        String switched = played(MAIN_1080, PlaylistTest.media(44, 70386, "Amazon|1", "Amazon|2"));
        assertFalse(Playlist.read(switched).hasAd());
        assertEquals(70388L, Playlist.read(switched).last());
        assertEquals(Arrays.asList(FEED_1080, FRONT_1080), asked);
    }

    @Test
    public void anEmptyOrEndedResponseCannotKeepALiveProfileOutOfTheNextAttempt() throws Exception {
        for (String dead : Arrays.asList("<html></html>", captured(12, "feed") + "\n#EXT-X-ENDLIST\n")) {
            reset();
            played(USHER, MAIN_MASTER);
            candidate("mobile_feed", "FEED", FEED_1080, dead);
            played(MAIN_1080, captured(0, "site"));
            StitchedAds.Stream stream = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
            assertTrue(stream.warming.isEmpty());
            stream.restUntil = StitchedAds.now() - 1;
            candidate("mobile_feed", "REOPEN", FRONT_1080, captured(12, "feed"));
            asked.clear();
            String recovered = played(MAIN_1080, captured(1, "site"));
            assertFalse(Playlist.read(recovered).hasAd());
            assertTrue(recovered.contains("feed.example"));
            assertFalse(asked.contains(FEED_1080));
        }
    }

    @Test
    public void aDeadWarmingUrlIsRetiredWithoutRetryingItEveryTwoSeconds() {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, captured(0, "site"));
        played(MAIN_1080, captured(0, "site"));
        answers.put(FEED_1080, "#EXTM3U\n#EXT-X-ENDLIST\n");
        played(MAIN_1080, captured(1, "site"));
        asked.clear();
        played(MAIN_1080, captured(2, "site"));
        assertTrue(asked.isEmpty());
        StitchedAds.RENDITIONS.get(MAIN_1080).stream.restUntil = StitchedAds.now() - 1;
        candidate("mobile_feed", "NEXT", FRONT_1080, captured(12, "feed"));
        assertFalse(Playlist.read(played(MAIN_1080, captured(3, "site"))).hasAd());
    }

    @Test
    public void anOldQualityFailureDoesNotEvictANewPictureChosenDuringTheRead() {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, captured(12, "feed"));
        played(MAIN_1080, captured(0, "site"));
        StitchedAds.Stream stream = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
        StitchedAds.Backup next = new StitchedAds.Backup("popout", Master.read(MAIN_MASTER.replace(MAIN_1080, FRONT_1080)));
        answers.put(FRONT_1080, captured(15, "site"));
        asked.clear();
        Request read = play(MAIN_1080, captured(1, "site").getBytes(StandardCharsets.UTF_8), url -> {
            if (url.toString().equals(FEED_1080)) {
                stream.backup = next;
                throw new IOException("the previous rendition expired");
            }
            return mockHttpsConnection(url);
        });
        assertTrue(stream.backup == next);
        assertEquals(70388L, Playlist.read(new String(read.body.toByteArray(), StandardCharsets.UTF_8)).last());
        assertEquals(Collections.singletonList(FRONT_1080), asked);
    }

    @Test
    public void aCandidateEndingAtTheLastPlayedAdCannotCancelARescueWithNewFrames() {
        played(USHER, MAIN_MASTER);
        String ads = PlaylistTest.media(1, 900, "Amazon|1", "Amazon|2");
        played(MAIN_1080, ads);
        StitchedAds.RENDITIONS.get(MAIN_1080).stream.restUntil = 0;
        candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(10, 900, "live", "live"));
        candidate("site-ios", "IOS", FRONT_1080, PlaylistTest.media(12, 901, "live", "live"));
        String result = played(MAIN_1080, PlaylistTest.media(2, 901, "Amazon|2", "Amazon|3"));
        assertEquals(902L, Playlist.read(result).last());
        assertTrue(result.contains("ID=\"source-live-902\""));
        assertFalse(Playlist.read(result).hasAd());
    }

    @Test
    public void aQualityJoiningAfterTheBreakUsesItsOwnLiveTailWithoutOpeningSessions() throws Exception {
        played(USHER, MAIN_MASTER);
        String window = captured(15, "site");
        String live = played(MAIN_1080, window);
        assertTrue(asked.isEmpty());
        assertFalse(live.contains("Amazon"));
        assertFalse(live.contains("twitch-stitched-ad"));
        assertTrue(live.contains("site.example"));
        assertEquals(70386L, Playlist.read(live).segments.get(0).sequence);
        assertEquals(70388L, Playlist.read(live).last());
        assertTrue(played(MAIN_1080, captured(16, "site")).contains("site.example"));
        assertTrue(asked.isEmpty());
        reset();
        played(USHER, MAIN_MASTER);
        SupportTest.support("cohhcarnage");
        assertEquals(window, played(MAIN_1080, window));
        switches(false);
        SupportTest.support();
        assertNull("IVS reads the original body directly when disabled", played(MAIN_1080, window));
        assertTrue(asked.isEmpty());
    }

    @Test
    public void anAdCounterAheadOfTheProgramCannotBuryTheFirstNewPicture() {
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(17634, 17634, "live", "live"));
        candidate("site-ios", "IOS", FRONT_1080, captured(12, "site"));
        played(MAIN_1080, PlaylistTest.media(17655, 17655, "Amazon|1", "Amazon|2"));
        asked.clear();
        answers.put(FRONT_1080, PlaylistTest.media(15, 17653, "Amazon|1", "live"));
        String back = played(MAIN_1080, PlaylistTest.media(17656, 17656, "Amazon|2", "Amazon|3"));
        assertFalse(Playlist.read(back).hasAd());
        assertTrue(back.contains("#EXT-X-MEDIA-SEQUENCE:17657\n"));
        assertTrue(back.contains("#EXT-X-TWITCH-LIVE-SEQUENCE:17654\n"));
        assertTrue(back.contains("#EXT-X-DISCONTINUITY\n"));
        assertTrue(back.contains("ID=\"source-live-17654\""));
        assertEquals(Collections.singletonList(FRONT_1080), asked);
        answers.put(FRONT_1080, PlaylistTest.media(17, 17655, "live", "live"));
        String next = played(MAIN_1080, PlaylistTest.media(17657, 17657, "Amazon|3", "Amazon|4"));
        assertTrue(next.contains("#EXT-X-MEDIA-SEQUENCE:17658\n"));
        assertEquals(17656L, Playlist.read(next).last());
        assertFalse(next.contains("Amazon"));
        String own = played(MAIN_1080, PlaylistTest.media(17661, 17656, "Amazon|4", "live"));
        assertTrue(own.contains("#EXT-X-MEDIA-SEQUENCE:17660\n"));
        assertEquals(17657L, Playlist.read(own).last());
        assertFalse(own.contains("Amazon"));
    }

    @Test
    public void aNewAnchorAfterAnUnnumberedBreakResumesTheMainWithoutReplayingAds() {
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(17662, -1, "Amazon|1", "Amazon|2"));
        asked.clear();
        String live = played(MAIN_1080, PlaylistTest.media(17663, 17659, "Amazon|2", "live"));
        assertFalse(Playlist.read(live).hasAd());
        assertTrue(live.contains("#EXT-X-MEDIA-SEQUENCE:17664\n"));
        assertTrue(live.contains("#EXT-X-TWITCH-LIVE-SEQUENCE:17660\n"));
        assertTrue(live.contains("ID=\"source-live-17660\""));
        assertTrue(asked.isEmpty());
        String more = played(MAIN_1080, PlaylistTest.media(17664, 17660, "live", "live"));
        assertTrue(more.contains("#EXT-X-MEDIA-SEQUENCE:17664\n"));
        assertEquals(17661L, Playlist.read(more).last());
    }

    @Test
    public void aStaleOrUnnumberedWindowCannotRewindTheProgramDuringABreak() {
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(900, 900, "live", "live"));
        candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(12, 900, "Amazon|1", "live"));
        played(MAIN_1080, PlaylistTest.media(901, 901, "live", "Amazon|1"));
        String ads = PlaylistTest.media(902, 902, "Amazon|1", "Amazon|2");
        assertEquals(ads, played(MAIN_1080, ads));
        answers.put(FEED_1080, PlaylistTest.media(30, -1, "Amazon|1", "live"));
        assertEquals(ads, played(MAIN_1080, ads));
        answers.put(FEED_1080, PlaylistTest.media(31, 901, "Amazon|1", "live") + "\n#EXT-X-ENDLIST\n");
        assertEquals(ads, played(MAIN_1080, ads));
    }

    @Test
    public void anUnchangingBackupGetsOneGracePeriodThenGivesWayToMovingVideo() throws Exception {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(1, 901, "live", "live"));
        String ads = PlaylistTest.media(901, 901, "Amazon|1", "Amazon|2", "Amazon|3");
        String first = played(MAIN_1080, ads);
        asked.clear();
        assertEquals(first, played(MAIN_1080, ads));
        assertEquals(Collections.singletonList(FEED_1080), asked);
        StitchedAds.Rendition r = StitchedAds.RENDITIONS.get(MAIN_1080);
        activeHttps = this::mockHttpsConnection;
        try (MockedStatic<StitchedAds> clock = mockStatic(StitchedAds.class, CALLS_REAL_METHODS)) {
            long later = StitchedAds.now() + 12_000;
            clock.when(StitchedAds::now).thenReturn(later);
            candidate("site-ios", "IOS", FRONT_1080, PlaylistTest.media(8, 903, "live", "live"));
            String next = StitchedAds.served(r, Playlist.read(ads));
            assertEquals(904L, Playlist.read(next).last());
            assertFalse(Playlist.read(next).hasAd());
            assertEquals("site-ios", r.stream.backup.type);
        }
    }

    @Test
    public void theFirstAdResponseCanAlreadyAnnounceTheProgram() throws Exception {
        for (int scenario = 0; scenario < 3; scenario++) {
            boolean announced = scenario != 0;
            boolean deferred = scenario == 2;
            String profile = deferred ? "frontpage" : "mobile_feed";
            reset();
            asked.clear();
            played(USHER, MAIN_MASTER);
            StitchedAds.Stream stream = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
            stream.refused.addAll(Arrays.asList(StitchedAds.BACKUP_TYPES));
            stream.refused.remove(profile);
            stream.refused.remove("thunderdome");
            String ad = PlaylistTest.media(0, 70384, "Amazon|1", "Amazon|2");
            String early = announced ? ad.replace("#EXT-X-TWITCH-PREFETCH:", "#EXT-X-DISCONTINUITY\n#EXT-X-TWITCH-PREFETCH:") : ad;
            if (deferred) fillPollingSlots(stream, ad);
            candidate(profile, "FEED", FEED_1080, early);
            Request request = play(MAIN_1080, captured(0, "site").getBytes(StandardCharsets.UTF_8), url -> {
                if (url.toString().equals(StitchedAds.GQL) && asked.contains(FEED_1080)) {
                    // The program arrives while the remaining candidate is checked.
                    answers.put(FEED_1080, captured(13, "site"));
                    return mockHttpsConnection(url, post -> true, StitchedAds.HEDGE_MILLIS + 40);
                }
                return mockHttpsConnection(url);
            });
            Playlist result = Playlist.read(new String(request.body.toByteArray(), StandardCharsets.UTF_8));
            assertEquals(!announced, result.hasAd());
            if (announced) assertEquals(70386L, result.last());
            assertEquals(announced ? 2 : 1, Collections.frequency(asked, FEED_1080));
            assertEquals(1, Collections.frequency(asked, "gql:" + profile));
        }
    }

    @Test
    public void anAnnouncedReturnIsCheckedOnceBeforeSendingAnotherAdAfterASlowSearch() {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, captured(0, "site"));
        played(MAIN_1080, captured(0, "site"));
        StitchedAds.Stream stream = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
        stream.restUntil = StitchedAds.now() - 1;
        asked.clear();
        String hint = PlaylistTest.media(0, 70384, "Amazon|1", "Amazon|2")
                .replace("#EXT-X-TWITCH-PREFETCH:", "#EXT-X-DISCONTINUITY\n#EXT-X-MAP:URI=\"init.mp4\"\n#EXT-X-TWITCH-PREFETCH:");
        answers.put(FEED_1080, hint);
        Request request = play(MAIN_1080, captured(2, "site").getBytes(StandardCharsets.UTF_8), url -> {
            if (url.toString().equals(StitchedAds.GQL)) {
                answers.put(FEED_1080, captured(13, "site"));
                return mockHttpsConnection(url, post -> true, 280);
            }
            return mockHttpsConnection(url);
        });
        Playlist result = Playlist.read(new String(request.body.toByteArray(), StandardCharsets.UTF_8));
        assertEquals(70386L, result.last());
        assertFalse(result.hasAd());
        assertEquals(2, Collections.frequency(asked, FEED_1080));
        assertFalse(asked.contains("gql:mobile_feed"));
    }

    @Test
    public void anAnnouncedBreakOnTheBackupOpensOneSuccessorWhileThePictureStillMoves() throws Exception {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(9, 10481, "live", "live", "live"));
        String main = PlaylistTest.media(10481, 10481, "live", "Amazon|1", "Amazon|2", "Amazon|3", "Amazon|4", "Amazon|5");
        played(MAIN_1080, main);
        StitchedAds.Rendition r = StitchedAds.RENDITIONS.get(MAIN_1080);
        candidate("site-ios", "IOS", FRONT_1080, PlaylistTest.media(11, 10483, "Amazon|1", "Amazon|2"));
        String warned = prefetchBreak(PlaylistTest.media(10, 10482, "live", "live", "live"));
        answers.put(FEED_1080, warned);
        asked.clear();
        activeHttps = this::mockHttpsConnection;
        String stillPlaying = StitchedAds.served(r, Playlist.read(main));
        assertTrue(stillPlaying.contains("live10484.ts"));
        assertFalse(stillPlaying.contains("ad1.ts"));
        assertTrue("master needed before this session turns to ads",
                r.stream.preparing.get(2, java.util.concurrent.TimeUnit.SECONDS) != null);
        assertEquals(stillPlaying, StitchedAds.served(r, Playlist.read(main)));
        assertEquals(1, Collections.frequency(asked, "gql:site-ios"));
        assertFalse(asked.contains(FRONT_1080));
        // New sessions now start with ads. Only the one opened in time has a current live picture.
        answers.remove("gql:site-ios");
        answers.put(FEED_1080, PlaylistTest.media(11, 10483, "live", "live", "Amazon|6"));
        answers.put(FRONT_1080, PlaylistTest.media(11, 10483, "live", "live", "live", "live"));
        asked.clear();
        String next = played(MAIN_1080, main);
        assertEquals(Arrays.asList(FEED_1080, FRONT_1080), asked);
        assertTrue(next.contains("live10486.ts"));
        assertFalse(Playlist.read(next).hasAd());
        assertEquals("site-ios", r.stream.backup.type);
    }

    @Test
    public void aBreakOnTheBackupCannotReplaceItsFinalProgramWithTheMainAd() throws Exception {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(10481, 10481, "live", "live", "live"));
        String main = PlaylistTest.media(10481, 10481, "live", "Amazon|1", "Amazon|2", "Amazon|3", "Amazon|4", "Amazon|5");
        assertEquals(10483L, Playlist.read(played(MAIN_1080, main)).last());
        answers.put(FEED_1080, PlaylistTest.media(10482, 10482, "live", "live", "live", "Amazon|6", "Amazon|7", "Amazon|8")
                .replace("#EXTM3U", "#EXTM3U\n#EXT-X-TWITCH-TOTAL-SECS:20970.235"));
        asked.clear();
        candidate("site-ios", "IOS", FRONT_1080, PlaylistTest.media(11, 10483, "Amazon|6", "Amazon|7"));
        activeHttps = this::mockHttpsConnection;
        String finalProgram = played(MAIN_1080, main);
        assertEquals(10484L, Playlist.read(finalProgram).last());
        assertTrue(finalProgram.contains("live10484.ts"));
        assertTrue(finalProgram.contains("#EXT-X-TWITCH-TOTAL-SECS:20964.235\n"));
        assertFalse(finalProgram.contains("Amazon"));
        assertFalse(finalProgram.contains("twitch-stitched-ad"));
        assertFalse(finalProgram.contains("PREFETCH"));
        StitchedAds.Stream stream = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
        assertEquals("site-ios", stream.preparing.get(2, java.util.concurrent.TimeUnit.SECONDS).type);
        assertEquals(Arrays.asList(FEED_1080, "gql:site-ios", backupUsher("IOS")), asked);
        String fallback = played(MAIN_1080, main);
        assertEquals(10485L, Playlist.read(fallback).segments.get(0).sequence);
        assertTrue(fallback.contains("Amazon|4"));
        assertFalse(fallback.contains("Amazon|3"));
        assertFalse(StitchedAds.RENDITIONS.get(MAIN_1080).inBreak);
    }

    @Test
    public void cancellationWhileOpeningTheBackupCannotSkipTheRetriedPicture() {
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(50, 50, "live", "live"));
        String main = PlaylistTest.media(51, 51, "live", "Amazon|1", "Amazon|2", "Amazon|3", "Amazon|4");
        Request request = new Request(MAIN_1080);
        candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(51, 51, "live", "live", "live", "live"));
        play(request, main.getBytes(StandardCharsets.UTF_8), url -> {
            if (url.toString().equals(FEED_1080)) request.cancelled = true;
            return mockHttpsConnection(url);
        });
        assertTrue(request.cancelled);
        assertEquals(0, request.body.size());
        assertEquals(51L, StitchedAds.RENDITIONS.get(MAIN_1080).served);
        assertFalse(StitchedAds.avoiding());
        assertEquals(54L, Playlist.read(played(MAIN_1080, main)).last());
    }

    @Test
    public void anAlreadyOpenButLaggingSuccessorIsNotOpenedTwicePerRefresh() throws Exception {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(9, 10481, "live", "live", "live"));
        String main = PlaylistTest.media(10481, 10481, "live", "Amazon|1", "Amazon|2", "Amazon|3", "Amazon|4", "Amazon|5");
        played(MAIN_1080, main);
        StitchedAds.Rendition r = StitchedAds.RENDITIONS.get(MAIN_1080);
        candidate("site-ios", "IOS", FRONT_1080, PlaylistTest.media(11, 10483, "live", "live"));
        answers.put(FEED_1080, prefetchBreak(PlaylistTest.media(10, 10482, "live", "live", "live")));
        activeHttps = this::mockHttpsConnection;
        StitchedAds.served(r, Playlist.read(main));
        r.stream.preparing.get(2, java.util.concurrent.TimeUnit.SECONDS);
        answers.put(FRONT_1080, PlaylistTest.media(10, 10482, "live", "live"));
        String fresh = FRONT_1080.replace("front1080", "fresh");
        candidate("site-ps5", "NEW", fresh, PlaylistTest.media(11, 10483, "live", "live", "live", "live"));
        answers.put(FEED_1080, PlaylistTest.media(11, 10483, "live", "live", "Amazon|6"));
        asked.clear();
        String next = played(MAIN_1080, main);
        assertTrue(next.contains("live10486.ts"));
        assertEquals(1, Collections.frequency(asked, FRONT_1080));
        assertFalse(asked.contains("gql:site-ios"));
        assertEquals(1, Collections.frequency(asked, fresh));
    }

    @Test
    public void anExpiredPreparedUrlCannotBlacklistAFreshMasterForThatPlayer() throws Exception {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(9, 10481, "live", "live", "live"));
        String main = PlaylistTest.media(10481, 10481, "live", "Amazon|1", "Amazon|2", "Amazon|3", "Amazon|4", "Amazon|5");
        played(MAIN_1080, main);
        StitchedAds.Rendition r = StitchedAds.RENDITIONS.get(MAIN_1080);
        candidate("site-ios", "IOS", FRONT_1080, PlaylistTest.media(11, 10483, "live", "live"));
        answers.put(FEED_1080, prefetchBreak(PlaylistTest.media(10, 10482, "live", "live", "live")));
        activeHttps = this::mockHttpsConnection;
        StitchedAds.served(r, Playlist.read(main));
        r.stream.preparing.get(2, java.util.concurrent.TimeUnit.SECONDS);
        answers.remove(FRONT_1080);
        String fresh = FRONT_1080.replace("front1080", "fresh");
        candidate("site-ios", "NEW", fresh, PlaylistTest.media(11, 10483, "live", "live", "live", "live"));
        answers.put(FEED_1080, PlaylistTest.media(11, 10483, "live", "live", "Amazon|6"));
        asked.clear();
        String next = played(MAIN_1080, main);
        assertTrue(next.contains("live10486.ts"));
        assertEquals(1, Collections.frequency(asked, FRONT_1080));
        assertEquals(1, Collections.frequency(asked, "gql:site-ios"));
        assertEquals(1, Collections.frequency(asked, fresh));
    }

    @Test
    public void aMainProgramPrefixKeepsItsOriginalHlsNumbersAfterAPreroll() {
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(10, 7000, "live", "live"));
        String main = PlaylistTest.media(11, 7001, "live", "live", "Amazon|1");
        Playlist last = Playlist.read(played(MAIN_1080, main));
        assertEquals(7002L, last.last());
        assertEquals(11L, last.mediaSequence);
        Playlist next = Playlist.read(played(MAIN_1080, main));
        assertEquals(13L, next.mediaSequence);
        assertEquals(7003L, next.last());
    }

    @Test
    public void aMissingOrLowerQualityAdvanceMasterDoesNotStopTheNormalSearch() throws Exception {
        for (int scenario : Arrays.asList(4, 3, 2, 1, 0)) {
            boolean missing = scenario == 1;
            boolean high = scenario < 2;
            boolean warming = scenario == 3;
            boolean expired = scenario == 4;
            reset();
            answers.clear();
            played(USHER, MAIN_MASTER);
            candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(9, 10481, "live", "live", "live"));
            String main = PlaylistTest.media(10481, 10481, "live", "Amazon|1", "Amazon|2", "Amazon|3", "Amazon|4", "Amazon|5");
            played(MAIN_1080, main);
            StitchedAds.Rendition r = StitchedAds.RENDITIONS.get(MAIN_1080);
            if (!missing) {
                answers.put("gql:site-ios", token("LOW"));
                answers.put(backupUsher("LOW"), "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=630000,RESOLUTION=640x360,VIDEO=\"360p30\"\n" + PBYP_360);
                answers.put(PBYP_360, PlaylistTest.media(12, 10484, "live", "live"));
            }
            answers.put(FEED_1080, prefetchBreak(PlaylistTest.media(10, 10482, "live", "live", "live")));
            activeHttps = this::mockHttpsConnection;
            assertFalse(StitchedAds.served(r, Playlist.read(main)).contains("ad1.ts"));
            try {
                assertEquals("site-ios", r.stream.preparing.get(2, java.util.concurrent.TimeUnit.SECONDS).type);
                assertFalse(missing);
            } catch (java.util.concurrent.ExecutionException expected) {
                assertTrue(missing);
            }
            asked.clear();
            if (high) candidate("site-ps5", "OTHER", FRONT_1080, PlaylistTest.media(12, 10484, "live", "live", "live"));
            answers.put(FEED_1080, PlaylistTest.media(12, 10484, "live", "Amazon|1"));
            if (warming) {
                answers.put(PBYP_360, PlaylistTest.media(12, 10484, "Amazon|1", "Amazon|2"));
                assertTrue(Playlist.read(played(MAIN_1080, main)).hasAd());
                answers.put(PBYP_360, PlaylistTest.media(14, 10486, "live", "live"));
            }
            if (expired) {
                answers.remove(PBYP_360);
                candidate("site-ios", "FRESH", FRONT_1080, PlaylistTest.media(14, 10486, "live", "live"));
            }
            Playlist next = Playlist.read(played(MAIN_1080, main));
            assertFalse(next.hasAd());
            assertEquals(high ? 10486L : warming || expired ? 10487L : 10485L, next.last());
            assertEquals(!high, asked.contains(PBYP_360));
            assertEquals(high ? "site-ps5" : "site-ios", r.stream.backup.type);
            if (!missing) assertEquals(expired, asked.contains("gql:site-ios"));
            assertNull(r.stream.preparing);
        }
    }

    @Test
    public void whenTheBackupStopsAMovingPrimaryCanFinishTheProgram() {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, prefetchBreak(PlaylistTest.media(10, 7000, "live", "live")));
        played(MAIN_1080, PlaylistTest.media(10, 7000, "Amazon|1", "Amazon|2"));
        assertTrue(StitchedAds.RENDITIONS.get(MAIN_1080).stream.preparing != null);
        String main = PlaylistTest.media(11, 7001, "live", "live", "live", "Amazon|3");
        String back = played(MAIN_1080, main);
        assertTrue(back.contains("live7003.ts"));
        assertTrue(back.contains("#EXT-X-DISCONTINUITY\n"));
        assertFalse(back.contains("Amazon"));
        assertFalse(StitchedAds.RENDITIONS.get(MAIN_1080).inBreak);
        assertTrue(played(MAIN_1080, PlaylistTest.media(14, 7004, "live")).contains("live7004.ts"));
        assertNull(StitchedAds.RENDITIONS.get(MAIN_1080).stream.preparing);
    }

    @Test
    public void theFirstNumberedProgramCanAdvanceAcrossAnAdBoundary() {
        Playlist p = Playlist.read(PlaylistTest.media(0, 0, "live", "live", "Amazon|1"));
        assertFalse(p.keepBeforeAds(-1));
        assertTrue(p.keepBeforeAds(0));
        assertEquals(1L, p.last());
        assertFalse(p.hasAd());
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(0, 0, "live"));
        String next = played(MAIN_1080, PlaylistTest.media(0, 0, "live", "live", "Amazon|1"));
        assertEquals(1L, Playlist.read(next).last());
        assertFalse(Playlist.read(next).hasAd());
        assertTrue(asked.isEmpty());
    }

    @Test
    public void delayedDeliveryCannotOverwriteANewerWindowOfTheSameQuality() {
        overlappingResponse(false);
    }

    @Test
    public void delayedAdsPastANewerProgramStillNeedProtection() {
        overlappingResponse(true);
    }

    private void overlappingResponse(boolean endsInAds) {
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(50, 50, "live", "live"));
        Request earlier = new Request(MAIN_1080);
        Request later = new Request(MAIN_1080);
        try (MockedStatic<StitchedAds> ads = mockStatic(StitchedAds.class, CALLS_REAL_METHODS)) {
            ads.when(() -> StitchedAds.urlOf(any())).thenReturn(MAIN_1080);
            ads.when(() -> StitchedAds.lockOf(any())).thenAnswer(call -> ((Request) call.getArgument(0)).lock);
            activeHttps = this::mockHttpsConnection;
            java.util.concurrent.atomic.AtomicInteger checks = new java.util.concurrent.atomic.AtomicInteger();
            ads.when(() -> StitchedAds.cancelled(any())).thenAnswer(call -> {
                if (call.getArgument(0) == earlier && checks.incrementAndGet() == 2) {
                    byte[] next = PlaylistTest.media(53, 53, "live", "live").getBytes(StandardCharsets.UTF_8);
                    StitchedAds.consume(ByteBufferConsumer.of(later,
                            ByteBufferConsumer.provider(next, 7000, null)), later.callback());
                }
                return false;
            });
            String window = endsInAds ? PlaylistTest.media(51, 51, "live", "Amazon|1", "Amazon|2", "Amazon|3", "Amazon|4", "Amazon|5")
                    : PlaylistTest.media(51, 51, "live", "live");
            byte[] first = window.getBytes(StandardCharsets.UTF_8);
            assertTrue(StitchedAds.consume(ByteBufferConsumer.of(earlier,
                    ByteBufferConsumer.provider(first, 7000, null)), earlier.callback()));
        }
        assertTrue(earlier.body.size() > 0 && later.body.size() > 0);
        StitchedAds.Rendition r = StitchedAds.RENDITIONS.get(MAIN_1080);
        assertEquals(endsInAds, r.adServed);
        assertEquals(endsInAds ? 56L : 54L, r.served);
        assertEquals(54L, r.lastProgram);
        assertEquals(endsInAds ? 56L : 54L, r.lastMedia);
        assertEquals(54L, r.stream.programThrough);
    }

    @Test
    public void aCancelledReturnCannotClaimAnAdSkipOrRenewTheHandoff() {
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(50, 50, "live", "live"));
        StitchedAds.Stream stream = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
        long old = stream.activeAt -= 120_000;
        String main = PlaylistTest.media(51, 51, "live", "Amazon|1", "live");
        Request request = new Request(MAIN_1080);
        try (MockedStatic<Totals> totals = mockStatic(Totals.class);
             MockedStatic<StitchedAds> ads = mockStatic(StitchedAds.class, CALLS_REAL_METHODS)) {
            ads.when(() -> StitchedAds.urlOf(any())).thenReturn(MAIN_1080);
            ads.when(() -> StitchedAds.lockOf(any())).thenReturn(request.lock);
            ads.when(() -> StitchedAds.cancelled(any())).thenReturn(false, true);
            assertTrue(StitchedAds.consume(ByteBufferConsumer.of(request, ByteBufferConsumer.provider(
                    main.getBytes(StandardCharsets.UTF_8), 7000, null)), request.callback()));
            assertEquals(0, request.body.size());
            totals.verifyNoInteractions();
            assertEquals(old, stream.activeAt);
        }
    }

    @Test
    public void cancellingDeliveryCannotAdvanceTheLiveWindow() {
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(50, 50, "live", "live"));
        String main = PlaylistTest.media(51, 51, "live", "live", "live", "Amazon|1", "Amazon|2");
        Request request = new Request(MAIN_1080);
        try (MockedStatic<StitchedAds> ads = mockStatic(StitchedAds.class, CALLS_REAL_METHODS)) {
            ads.when(() -> StitchedAds.urlOf(any())).thenReturn(MAIN_1080);
            ads.when(() -> StitchedAds.lockOf(any())).thenReturn(request.lock);
            ads.when(() -> StitchedAds.cancelled(any())).thenReturn(false, true);
            activeHttps = this::mockHttpsConnection;
            assertTrue(StitchedAds.consume(ByteBufferConsumer.of(request, ByteBufferConsumer.provider(
                    main.getBytes(StandardCharsets.UTF_8), 7000, null)), request.callback()));
        }
        assertEquals(0, request.body.size());
        StitchedAds.Rendition r = StitchedAds.RENDITIONS.get(MAIN_1080);
        assertEquals(51L, r.served);
        assertFalse(r.renumbered);
        assertEquals(53L, Playlist.read(played(MAIN_1080, main)).last());
    }

    @Test
    public void aBusyPoolNeverDelaysThePictureToPrepareAnotherMaster() throws Exception {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(9, 10481, "live", "live", "live"));
        String main = PlaylistTest.media(10481, 10481, "live", "Amazon|1", "Amazon|2", "Amazon|3", "Amazon|4", "Amazon|5");
        played(MAIN_1080, main);
        StitchedAds.Rendition r = StitchedAds.RENDITIONS.get(MAIN_1080);
        answers.put(FEED_1080, prefetchBreak(PlaylistTest.media(10, 10482, "live", "live", "live")));
        awaitWorkers();
        int size = StitchedAds.POOL.getMaximumPoolSize();
        java.util.concurrent.CountDownLatch parked = new java.util.concurrent.CountDownLatch(size);
        java.util.concurrent.CountDownLatch release = new java.util.concurrent.CountDownLatch(1);
        try {
            for (int i = 0; i < size; i++) {
                StitchedAds.POOL.submit(() -> {
                    parked.countDown();
                    return release.await(5, java.util.concurrent.TimeUnit.SECONDS);
                });
            }
            assertTrue(parked.await(2, java.util.concurrent.TimeUnit.SECONDS));
            asked.clear();
            activeHttps = this::mockHttpsConnection;
            String next = StitchedAds.served(r, Playlist.read(main));
            assertTrue(next.contains("live10484.ts"));
            assertFalse(next.contains("ad1.ts"));
            assertEquals(Collections.singletonList(FEED_1080), asked);
            assertNull(r.stream.preparing);
        } finally {
            release.countDown();
            awaitWorkers();
        }
    }

    private static void awaitWorkers() {
        long limit = System.nanoTime() + 2_000_000_000L;
        while (StitchedAds.POOL.getActiveCount() > 0 && System.nanoTime() < limit) Thread.yield();
        assertEquals(0, StitchedAds.POOL.getActiveCount());
    }

    @Test
    public void aCancelledRefreshCannotConsumeTheOnlyNewProgramBeforeAds() {
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(50, 50, "live", "live"));
        String main = PlaylistTest.media(51, 51, "live", "live", "live", "Amazon|1", "Amazon|2");
        Request cancelled = new Request(MAIN_1080);
        cancelled.cancelled = true;
        play(cancelled, main.getBytes(StandardCharsets.UTF_8), this::mockHttpsConnection);
        play(cancelled, PlaylistTest.media(52, 52, "Amazon|1").getBytes(StandardCharsets.UTF_8), this::mockHttpsConnection);
        assertTrue(asked.isEmpty());
        assertEquals(51L, StitchedAds.RENDITIONS.get(MAIN_1080).served);
        assertEquals(53L, Playlist.read(played(MAIN_1080, main)).last());
    }

    @Test
    public void anOldBackupMustNotFreezeAFreshPrimaryAtTheAdBoundary() {
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(50, 50, "live", "live"));
        candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(11, 50, "live", "live"));
        String main = PlaylistTest.media(51, 51, "live", "live", "live", "Amazon|1", "Amazon|2");
        String output = played(MAIN_1080, main);
        assertEquals(53L, Playlist.read(output).last());
        assertFalse(output.contains("Amazon"));
        assertFalse(StitchedAds.avoiding());
        assertFalse(output.contains("#EXT-X-DISCONTINUITY\n"));
        answers.put(FEED_1080, PlaylistTest.media(14, 53, "live", "live", "live"));
        assertEquals(55L, Playlist.read(played(MAIN_1080, main)).last());
    }

    @Test
    public void aLateMasterCannotRepopulateTheNextBreakAfterTheMainResumes() throws Exception {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(102, 102, "live", "live"));
        String ad = PlaylistTest.media(102, 102, "Amazon|1", "Amazon|2", "Amazon|3");
        played(MAIN_1080, ad);
        StitchedAds.Rendition r = StitchedAds.RENDITIONS.get(MAIN_1080);
        candidate("site-ios", "IOS", FRONT_1080, PlaylistTest.media(103, 103, "live", "live"));
        answers.put(FEED_1080, prefetchBreak(PlaylistTest.media(103, 103, "live", "live")));
        java.util.concurrent.CountDownLatch pending = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch cancelled = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch finished = new java.util.concurrent.CountDownLatch(1);
        activeHttps = url -> {
            if (!url.toString().contains("token=IOS")) return mockHttpsConnection(url);
            pending.countDown();
            try {
                Thread.sleep(4000);
            } catch (InterruptedException expected) {
                // A transport can consume the interrupt and still return a valid body.
                cancelled.countDown();
            }
            return new java.net.HttpURLConnection(url) {
                @Override public void disconnect() { finished.countDown(); }
                @Override public boolean usingProxy() { return false; }
                @Override public void connect() {}
                @Override public int getResponseCode() { return 200; }
                @Override public java.io.InputStream getInputStream() {
                    return new java.io.ByteArrayInputStream(MAIN_MASTER.getBytes(StandardCharsets.UTF_8));
                }
            };
        };
        assertEquals(104L, Playlist.read(StitchedAds.served(r, Playlist.read(ad))).last());
        assertTrue(pending.await(2, java.util.concurrent.TimeUnit.SECONDS));
        assertEquals(106L, Playlist.read(StitchedAds.served(r, Playlist.read(PlaylistTest.media(105, 105, "live", "live")))).last());
        assertTrue(cancelled.await(1, java.util.concurrent.TimeUnit.SECONDS));
        assertTrue(finished.await(1, java.util.concurrent.TimeUnit.SECONDS));
        awaitWorkers();
        synchronized (r.stream.warming) {
            assertNull(r.stream.preparing);
            assertNull(r.stream.standby);
        }
    }

    @Test
    public void thePrimaryStillOffersItsLastNewProgramWhenNoBackupOpens() {
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(50, 50, "live", "live"));
        String main = PlaylistTest.media(51, 51, "live", "live", "live", "Amazon|1", "Amazon|2");
        String finalProgram = played(MAIN_1080, main);
        assertTrue("the last live picture must not wait for a network race", asked.isEmpty());
        assertEquals(53L, Playlist.read(finalProgram).last());
        assertFalse(finalProgram.contains("Amazon"));
        assertFalse(finalProgram.contains("PREFETCH"));
        assertTrue(finalProgram.contains("playlist-session-1"));
        assertFalse(finalProgram.contains("#EXT-X-DISCONTINUITY\n"));
        assertFalse(StitchedAds.avoiding());
        asked.clear();
        String next = played(MAIN_1080, main);
        assertEquals(54L, Playlist.read(next).segments.get(0).sequence);
        assertTrue(next.contains("Amazon|1"));
        assertEquals(1, Collections.frequency(asked, "gql:mobile_feed"));
        asked.clear();
        assertTrue(played(MAIN_1080, PlaylistTest.media(55, 55, "Amazon|2", "live")).contains("live56.ts"));
        assertTrue(asked.isEmpty());
    }

    @Test
    public void trimmingTheNextPodCannotRestoreThePreviousAds() {
        played(USHER, MAIN_MASTER);
        String returned = played(MAIN_1080, prefetchBreak(PlaylistTest.media(50, 50, "Amazon|1", "live", "live")));
        assertFalse(Playlist.read(returned).hasAd());
        assertTrue(returned.contains("live52.ts"));
        assertFalse(returned.contains("ad1.ts"));
    }

    @Test
    public void noHoldOnReplayEndOrAnUnverifiedProgramBeforeAds() throws Exception {
        for (String invalid : Arrays.asList(
                PlaylistTest.media(11, 11, "live", "Amazon|1"),
                PlaylistTest.media(11, -1, "live", "live", "Amazon|1"),
                PlaylistTest.media(11, 11, "live", "live", "Amazon|1") + "#EXT-X-ENDLIST\n",
                PlaylistTest.media(11, 11, "live", "live", "Amazon|1").replace("#EXT-X-PROGRAM-DATE-TIME:", "#MISSING:"),
                PlaylistTest.media(11, 11, "live", "live", "Amazon|1").replace(",live\n", ",\n"),
                PlaylistTest.media(11, 11, "live", "Amazon|1", "live", "Amazon|2"))) {
            reset();
            played(USHER, MAIN_MASTER);
            played(MAIN_1080, PlaylistTest.media(10, 10, "live", "live"));
            assertEquals(invalid, played(MAIN_1080, invalid));
        }
        reset();
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(10, 10, "live", "live"));
        String main = PlaylistTest.media(11, 11, "live", "live", "Amazon|1");
        StitchedAds.RENDITIONS.get(MAIN_1080).stream.programThrough = 12;
        assertEquals(main, played(MAIN_1080, main));
    }

    @Test
    public void aLostBackupNeverReplacesAlreadyDeliveredProgramSegmentsWithAds() {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(15, 17635, "live", "live", "live", "live"));
        String live = played(MAIN_1080, PlaylistTest.media(17635, 17635, "live", "Amazon|1", "Amazon|2"));
        assertEquals(17638L, Playlist.read(live).last());
        answers.clear();
        String fallback = played(MAIN_1080, PlaylistTest.media(17635, 17635, "live", "Amazon|1", "Amazon|2", "Amazon|3", "Amazon|4", "Amazon|5"));
        Playlist result = Playlist.read(fallback);
        assertEquals(17639L, result.segments.get(0).sequence);
        assertEquals(17640L, result.last());
        assertTrue(Playlist.hasDiscontinuity(result.segments.get(0)));
        assertTrue(fallback.contains("twitch-stitched-ad"));
        assertFalse(fallback.contains("Amazon|1"));
        assertTrue(fallback.contains("Amazon|4"));
    }

    @Test
    public void theLastRawMediaNumberIsRespectedEvenWhenTheLiveCounterAdvances() {
        played(USHER, MAIN_MASTER);
        String ad = PlaylistTest.media(17662, 17659, "Amazon|1", "Amazon|2");
        assertEquals(ad, played(MAIN_1080, ad));
        String recovered = played(MAIN_1080, PlaylistTest.media(17663, 17660, "Amazon|2", "live", "live"));
        assertTrue(recovered.contains("#EXT-X-MEDIA-SEQUENCE:17664\n"));
        assertEquals(17661L, Playlist.read(recovered).segments.get(0).sequence);
        assertEquals(17662L, Playlist.read(recovered).last());
        assertTrue(recovered.contains("#EXT-X-DISCONTINUITY\n"));
        assertFalse(Playlist.read(recovered).hasAd());
    }

    @Test
    public void aMovingMainTailBeatsAStuckBackupEvenIfAnUnseenAdPrecedesIt() {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(10, 100, "live"));
        String first = played(MAIN_1080, PlaylistTest.media(100, 100, "Amazon|1"));
        assertEquals(100L, Playlist.read(first).last());
        asked.clear();
        String resumed = played(MAIN_1080, PlaylistTest.media(101, 101, "Amazon|2", "live"));
        assertTrue(asked.isEmpty());
        assertEquals(102L, Playlist.read(resumed).last());
        assertFalse(Playlist.read(resumed).hasAd());
        assertTrue(Playlist.hasDiscontinuity(Playlist.read(resumed).segments.get(0)));
    }

    @Test
    public void rawMediaProgressIsPreservedWhenAnAdFreeBackupTakesOver() {
        played(USHER, MAIN_MASTER);
        String ad = PlaylistTest.media(17662, 17659, "Amazon|1", "Amazon|2");
        assertEquals(ad, played(MAIN_1080, ad));
        StitchedAds.RENDITIONS.get(MAIN_1080).stream.restUntil = 0;
        candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(10, 17660, "live", "live", "live"));
        String recovered = played(MAIN_1080, PlaylistTest.media(17663, 17660, "Amazon|2", "Amazon|3"));
        assertTrue(recovered.contains("#EXT-X-MEDIA-SEQUENCE:17664\n"));
        assertEquals(17661L, Playlist.read(recovered).segments.get(0).sequence);
        assertEquals(17662L, Playlist.read(recovered).last());
        assertTrue(recovered.contains("#EXT-X-DISCONTINUITY\n"));
        assertFalse(Playlist.read(recovered).hasAd());
    }

    @Test
    public void aFrozenLiveUrlDoesNotBlockReopeningTheOnlyWorkingProfile() {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(1, 901, "live", "live"));
        String ads = PlaylistTest.media(901, 901, "Amazon|1", "Amazon|2", "Amazon|3");
        played(MAIN_1080, ads);
        StitchedAds.Rendition r = StitchedAds.RENDITIONS.get(MAIN_1080);
        activeHttps = this::mockHttpsConnection;
        try (MockedStatic<StitchedAds> clock = mockStatic(StitchedAds.class, CALLS_REAL_METHODS)) {
            long later = StitchedAds.now() + 12_000;
            clock.when(StitchedAds::now).thenReturn(later);
            assertNull(StitchedAds.cleanSession(r));
        }
        r.stream.restUntil = StitchedAds.now() - 1;
        asked.clear();
        candidate("mobile_feed", "FRESH", FRONT_1080, PlaylistTest.media(3, 903, "live", "live"));
        String recovered = played(MAIN_1080, ads);
        assertEquals(904L, Playlist.read(recovered).last());
        assertFalse(Playlist.read(recovered).hasAd());
        assertFalse(asked.contains(FEED_1080));
        assertEquals(1, Collections.frequency(asked, "gql:mobile_feed"));
    }

    @Test
    public void aLiveTailCannotReplaceAnAdAtAnAlreadyDeliveredMediaNumber() {
        played(USHER, MAIN_MASTER);
        String ad = PlaylistTest.media(100, 100, "Amazon|1", "Amazon|2");
        assertEquals(ad, played(MAIN_1080, ad));
        String recovered = played(MAIN_1080, PlaylistTest.media(101, 99, "Amazon|2", "live", "live", "live"));
        assertTrue(recovered.contains("#EXT-X-MEDIA-SEQUENCE:102\n"));
        assertEquals(1, Playlist.read(recovered).segments.size());
        assertEquals(102L, Playlist.read(recovered).last());
        assertFalse(Playlist.read(recovered).hasAd());
    }

    @Test
    public void theHandoffFollowsAnAdvancingWindowEvenWithinOneClockTick() {
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(50, 50, "live", "live"));
        StitchedAds.Rendition r = StitchedAds.RENDITIONS.get(MAIN_1080);
        r.stream.activeAt -= 120_000;
        try (MockedStatic<StitchedAds> clock = mockStatic(StitchedAds.class, CALLS_REAL_METHODS)) {
            clock.when(StitchedAds::now).thenReturn(r.advancedAt);
            clock.when(() -> StitchedAds.urlOf(any())).thenReturn(MAIN_1080);
            Request request = new Request(MAIN_1080);
            clock.when(() -> StitchedAds.lockOf(any())).thenReturn(request.lock);
            byte[] body = PlaylistTest.media(51, 51, "live", "live").getBytes(StandardCharsets.UTF_8);
            assertTrue(StitchedAds.consume(ByteBufferConsumer.of(request, ByteBufferConsumer.provider(body, 7000, null)), request.callback()));
            assertEquals(52L, r.lastProgram);
            assertEquals(r.advancedAt, r.stream.activeAt);
        }
    }

    @Test
    public void aMasterReloadKeepsTheStillMovingBackupAfterHoursOfPlayback() {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(1, 900, "live", "live"));
        String first = played(MAIN_1080, PlaylistTest.media(900, 900, "Amazon|1", "Amazon|2"));
        assertFalse(Playlist.read(first).hasAd());
        StitchedAds.Stream stream = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
        stream.activeAt -= 3 * 60 * 60_000L;
        answers.put(FEED_1080, PlaylistTest.media(2, 901, "live", "live"));
        assertEquals(902L, Playlist.read(played(MAIN_1080, PlaylistTest.media(901, 901, "Amazon|2", "Amazon|3"))).last());
        answers.remove("gql:mobile_feed");
        answers.put(FEED_1080, PlaylistTest.media(3, 902, "live", "live"));
        asked.clear();
        played(USHER, MAIN_MASTER);
        String reloaded = played(MAIN_1080, PlaylistTest.media(0, -1, "Amazon|1", "Amazon|2"));
        assertFalse(Playlist.read(reloaded).hasAd());
        assertEquals(903L, Playlist.read(reloaded).last());
        assertEquals(Collections.singletonList(FEED_1080), asked);
    }

    @Test
    public void theLastHealthyReloadDoesNotKeepAFrozenPictureAlivePastSixSeconds() {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(1, 901, "live", "live"));
        String ads = PlaylistTest.media(901, 901, "Amazon|1", "Amazon|2", "Amazon|3");
        played(MAIN_1080, ads);
        StitchedAds.Rendition r = StitchedAds.RENDITIONS.get(MAIN_1080);
        activeHttps = this::mockHttpsConnection;
        try (MockedStatic<StitchedAds> clock = mockStatic(StitchedAds.class, CALLS_REAL_METHODS)) {
            clock.when(StitchedAds::now).thenReturn(r.advancedAt + 5999);
            assertEquals(902L, StitchedAds.cleanSession(r).playlist.last());
            clock.when(StitchedAds::now).thenReturn(r.advancedAt + 6000);
            candidate("site-ios", "IOS", FRONT_1080, PlaylistTest.media(8, 903, "live", "live"));
            assertEquals(904L, StitchedAds.cleanSession(r).playlist.last());
        }
    }

    @Test
    public void theSecondBreakAddsToThePreviousCorrectionWithoutReusingANumber() {
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(100, 100, "Amazon|1", "Amazon|2"));
        String first = played(MAIN_1080, PlaylistTest.media(101, 98, "Amazon|2", "live"));
        assertTrue(first.contains("#EXT-X-MEDIA-SEQUENCE:102\n"));
        String again = played(MAIN_1080, PlaylistTest.media(103, 100, "Amazon|3", "Amazon|4", "Amazon|5"));
        assertTrue(again.contains("#EXT-X-MEDIA-SEQUENCE:103\n"));
        String more = played(MAIN_1080, PlaylistTest.media(105, 100, "Amazon|5", "live"));
        assertTrue(more.contains("#EXT-X-MEDIA-SEQUENCE:106\n"));
        assertEquals(101L, Playlist.read(more).last());
        assertFalse(Playlist.read(more).hasAd());
    }

    private static String prefetchBreak(String live) {
        return live + "#EXT-X-DATERANGE:ID=\"pod\",CLASS=\"twitch-stitched-ad\",DURATION=30\n"
                + "#EXT-X-DATERANGE:ID=\"src\",CLASS=\"twitch-stream-source\",X-TV-TWITCH-STREAM-SOURCE=\"Amazon\"\n"
                + "#EXT-X-DISCONTINUITY\n#EXT-X-TWITCH-PREFETCH:https://edge.ttvnw.net/v1/segment/ad1.ts\n"
                + "#EXT-X-TWITCH-PREFETCH:https://edge.ttvnw.net/v1/segment/ad2.ts\n";
    }

    @Test
    public void speculativeAdUrisNeverOutrunTheFirstMidrollDecision() throws Exception {
        played(USHER, MAIN_MASTER);
        String live = PlaylistTest.media(18392, 18392, "live", "live", "live");
        String announced = prefetchBreak(live);
        assertEquals(live, played(MAIN_1080, announced));
        assertEquals(live.replace("\n", "\r\n"), played(MAIN_1080, announced.replace("\n", "\r\n")));
        assertTrue(asked.isEmpty());
        assertFalse(StitchedAds.avoiding());
        candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(1, 18394, "live", "live", "live"));
        String next = played(MAIN_1080, PlaylistTest.media(18394, 18394, "live", "Amazon|1", "Amazon|2"));
        assertFalse(Playlist.read(next).hasAd());
        assertEquals(18396L, Playlist.read(next).last());
        reset();
        played(USHER, MAIN_MASTER);
        SupportTest.support("cohhcarnage");
        assertEquals(announced, played(MAIN_1080, announced));
        switches(false);
        assertNull(played(MAIN_1080, announced));
    }

    @Test
    public void theBackupCannotPrefetchItsOwnNextAdWhilePlayingTheProgram() {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, prefetchBreak(PlaylistTest.media(5, 18393, "live", "live", "live")));
        String clean = played(MAIN_1080, PlaylistTest.media(18393, 18393, "live", "Amazon|1", "Amazon|2"));
        assertFalse(clean.contains("ad1.ts"));
        assertFalse(clean.contains("ad2.ts"));
        assertFalse(clean.contains("twitch-stitched-ad"));
        assertTrue(clean.contains("/segment/next.ts"));
        assertEquals(18395L, Playlist.read(clean).last());
    }

    @Test
    public void optingOutDuringPlaybackKeepsNewAdHintsOnAnAlreadyRenumberedStream() throws Exception {
        for (boolean support : new boolean[]{false, true}) {
            reset();
            played(USHER, MAIN_MASTER);
            candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(88, 500, "live", "live"));
            assertFalse(Playlist.read(played(MAIN_1080, PlaylistTest.media(500, 500, "Amazon|1"))).hasAd());
            if (support) SupportTest.support("cohhcarnage");
            else switches(false);
            String output = played(MAIN_1080, prefetchBreak(PlaylistTest.media(501, 501, "live", "live")));
            assertTrue(output.contains("twitch-stitched-ad"));
            assertTrue(output.contains("/segment/ad1.ts"));
        }
    }

    @Test
    public void aSuccessfulFirstSwitchKeepsTheHlsClockOfAnAlreadyPlayingProgram() {
        played(USHER, MAIN_MASTER);
        String initial = PlaylistTest.media(17662, 17659, "live", "live");
        assertEquals(initial, played(MAIN_1080, initial));
        candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(10, 17660, "live", "live", "live"));
        String clean = played(MAIN_1080, PlaylistTest.media(17663, 17660, "live", "Amazon|1"));
        assertTrue(clean.contains("#EXT-X-MEDIA-SEQUENCE:17663\n"));
        assertTrue(clean.contains("#EXT-X-TWITCH-LIVE-SEQUENCE:17660\n"));
        assertEquals(17662L, Playlist.read(clean).last());
        assertFalse(Playlist.read(clean).hasAd());
        String back = played(MAIN_1080, PlaylistTest.media(17665, 17662, "live", "live"));
        assertTrue(back.contains("#EXT-X-MEDIA-SEQUENCE:17665\n"));
        assertEquals(17663L, Playlist.read(back).last());
    }

    @Test
    public void theSameMasterAndVariantKeepTheirCorrectionButANewSessionDoesNot() {
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(17662, 17659, "Amazon|1", "Amazon|2"));
        String recovered = played(MAIN_1080, PlaylistTest.media(17663, 17660, "Amazon|2", "live", "live"));
        assertTrue(recovered.contains("#EXT-X-MEDIA-SEQUENCE:17664\n"));
        played(USHER, MAIN_MASTER);
        String next = played(MAIN_1080, PlaylistTest.media(17663, 17660, "Amazon|2", "live", "live", "live"));
        assertTrue(next.contains("#EXT-X-MEDIA-SEQUENCE:17664\n"));
        assertEquals(17663L, Playlist.read(next).last());
        played(USHER + "&play_session_id=different", MAIN_MASTER);
        String other = PlaylistTest.media(17, 17, "live", "live");
        assertEquals(other, played(MAIN_1080, other));
    }

    @Test
    public void optingOutOfAnUnnumberedPrerollAdvancesInsteadOfHoldingTheLastProgram() throws Exception {
        for (boolean support : new boolean[]{false, true}) {
            reset();
            played(USHER, MAIN_MASTER);
            candidate("mobile_feed", "FEED", FEED_1080, captured(12, "feed"));
            assertEquals(70385L, Playlist.read(played(MAIN_1080, captured(0, "site"))).last());
            if (support) SupportTest.support("cohhcarnage");
            else switches(false);
            asked.clear();
            String first = played(MAIN_1080, PlaylistTest.media(0, -1, "Amazon|1", "Amazon|2"));
            String more = played(MAIN_1080, PlaylistTest.media(1, -1, "Amazon|2", "Amazon|3"));
            assertTrue(first.contains("twitch-stitched-ad"));
            assertEquals(70386L, Playlist.read(first).last());
            assertTrue(Playlist.hasDiscontinuity(Playlist.read(first).segments.get(0)));
            assertEquals(70387L, Playlist.read(more).last());
            assertFalse(more.contains("TWITCH-LIVE-SEQUENCE"));
            assertTrue(asked.isEmpty());
            String back = played(MAIN_1080, PlaylistTest.media(3, 70388, "live", "live"));
            assertFalse(Playlist.read(back).hasAd());
            assertEquals(70389L, Playlist.read(back).last());
        }
    }

    @Test
    public void anUnrecoverablePrerollCanOnlyRepeatTheLastProgramForOneGracePeriod() {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, captured(12, "feed"));
        String last = played(MAIN_1080, captured(0, "site"));
        answers.clear();
        assertEquals(last, played(MAIN_1080, captured(1, "site")));
        StitchedAds.Rendition r = StitchedAds.RENDITIONS.get(MAIN_1080);
        r.advancedAt -= 7000;
        String next = played(MAIN_1080, PlaylistTest.media(2, -1, "Amazon|2", "Amazon|3"));
        assertEquals(70386L, Playlist.read(next).last());
        assertTrue(Playlist.hasDiscontinuity(Playlist.read(next).segments.get(0)));
        assertTrue(Playlist.read(next).hasAd());
        assertTrue(next.contains("twitch-stitched-ad"));
        String again = played(MAIN_1080, PlaylistTest.media(3, -1, "Amazon|3", "Amazon|4"));
        assertEquals(70387L, Playlist.read(again).last());
        assertFalse(again.contains("TWITCH-LIVE-SEQUENCE"));
    }

    @Test
    public void anEarlierDiscontinuityCannotCutOffLegitimateProgramHints() {
        played(USHER, MAIN_MASTER);
        String live = PlaylistTest.media(900, 900, "live", "live")
                .replace("#EXT-X-TWITCH-PREFETCH:", "#EXT-X-DISCONTINUITY\n#EXT-X-MAP:URI=\"live.mp4\"\n#EXT-X-TWITCH-PREFETCH:");
        String ad = prefetchBreak(live + "#EXT-X-DISCONTINUITY\n");
        assertEquals(live, played(MAIN_1080, ad));
        assertTrue(asked.isEmpty());
    }

    @Test
    public void aFrozenCandidateThatNeverWonMustAlsoReleaseItsProfile() {
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(900, 900, "live", "live", "live"));
        candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(1, 900, "live", "live"));
        String ad = PlaylistTest.media(902, 902, "live", "Amazon|1");
        assertEquals(ad, played(MAIN_1080, ad));
        StitchedAds.Stream stream = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
        assertEquals(1, stream.warming.size());
        stream.restUntil = StitchedAds.now() - 1;
        candidate("mobile_feed", "FRESH", FRONT_1080, PlaylistTest.media(10, 904, "live", "live"));
        asked.clear();
        String back = played(MAIN_1080, PlaylistTest.media(903, 903, "Amazon|1", "Amazon|2"));
        assertFalse(Playlist.read(back).hasAd());
        assertEquals(905L, Playlist.read(back).last());
        assertEquals(1, Collections.frequency(asked, FEED_1080));
        assertEquals(1, Collections.frequency(asked, "gql:mobile_feed"));
    }

    @Test
    public void aLowerResolutionCandidateCannotDisplaceAnEqualQualityStandby() {
        played(USHER, MAIN_MASTER);
        StitchedAds.Rendition r = StitchedAds.RENDITIONS.get(MAIN_1080);
        Master same = Master.read(MAIN_MASTER.replace(MAIN_1080, FEED_1080));
        Master small = Master.read("#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=600000,RESOLUTION=640x360,VIDEO=\"360p\"\n" + FRONT_1080 + "\n");
        StitchedAds.Backup high = new StitchedAds.Backup("site-ios", same);
        StitchedAds.rememberWarming(r.stream, new StitchedAds.Backup("popout", small));
        StitchedAds.rememberWarming(r.stream, high);
        StitchedAds.Backup winner = new StitchedAds.Backup("mobile_feed", Master.read(MAIN_MASTER));
        StitchedAds.activateBackup(r.stream, r, new StitchedAds.Ready(winner, r.variant, Playlist.read(captured(15, "site"))));
        assertTrue(high == r.stream.standby);
        assertTrue(r.stream.warming.isEmpty());
        assertTrue(asked.isEmpty());
    }

    @Test
    public void aMasterRefreshDoesNotForgetWhichNumbersAlreadyPlayedTheProgram() {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(15, 17635, "live", "live", "live", "live"));
        String live = played(MAIN_1080, PlaylistTest.media(17635, 17635, "live", "Amazon|1", "Amazon|2"));
        assertEquals(17638L, Playlist.read(live).last());
        answers.clear();
        played(USHER, MAIN_MASTER);
        String fallback = played(MAIN_1080, PlaylistTest.media(17635, 17635, "live", "Amazon|1", "Amazon|2", "Amazon|3", "Amazon|4", "Amazon|5"));
        Playlist result = Playlist.read(fallback);
        assertEquals(17639L, result.segments.get(0).sequence);
        assertEquals(17640L, result.last());
        assertTrue(Playlist.hasDiscontinuity(result.segments.get(0)));
        assertTrue(fallback.contains("twitch-stitched-ad"));
    }

    @Test
    public void theMainProgramCanAdvancePastAnEntireBreakBetweenTwoPolls() {
        played(USHER, MAIN_MASTER);
        String live = PlaylistTest.media(100, 100, "live");
        assertEquals(live, played(MAIN_1080, live));
        String next = played(MAIN_1080, PlaylistTest.media(101, 101, "Amazon|1", "live"));
        assertFalse(Playlist.read(next).hasAd());
        assertEquals(102L, Playlist.read(next).last());
        assertTrue(Playlist.hasDiscontinuity(Playlist.read(next).segments.get(0)));
        assertTrue(asked.isEmpty());
    }

    @Test
    public void aPastAdInAFrozenWindowCannotKeepTheStaleUrlAlive() {
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(900, 900, "live", "live", "live"));
        candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(1, 899, "Amazon|old", "live", "live"));
        String ad = PlaylistTest.media(902, 902, "live", "Amazon|1");
        assertEquals(ad, played(MAIN_1080, ad));
        StitchedAds.Stream stream = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
        stream.restUntil = StitchedAds.now() - 1;
        candidate("mobile_feed", "FRESH", FRONT_1080, PlaylistTest.media(10, 904, "live", "live"));
        asked.clear();
        String back = played(MAIN_1080, PlaylistTest.media(903, 903, "Amazon|1", "Amazon|2"));
        assertEquals(905L, Playlist.read(back).last());
        assertFalse(Playlist.read(back).hasAd());
        assertEquals(1, Collections.frequency(asked, "gql:mobile_feed"));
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
    public void aNewBroadcastCanStartWithAnAdAtSequenceZero() {
        StitchedAds.Stream stream = new StitchedAds.Stream("test", USHER, USHER);
        StitchedAds.Rendition first = new StitchedAds.Rendition(stream, Master.read(MAIN_MASTER).variants.get(0));
        try (MockedStatic<Totals> totals = mockStatic(Totals.class)) {
            assertFalse(first.serve(Playlist.read(PlaylistTest.media(0, 0, "Amazon|1", "live")), 1080, "", true).contains("Amazon"));
            first.accepted();
            totals.verify(() -> Totals.add(Totals.ADS_SKIPPED));
        }
    }

    @Test
    public void aSkippedBreakCountsOnceAcrossQualitiesAndAPlayedFallbackDoesNotCount() {
        StitchedAds.Stream stream = new StitchedAds.Stream("test", USHER, USHER);
        Master master = Master.read(MAIN_MASTER);
        StitchedAds.Rendition high = new StitchedAds.Rendition(stream, master.variants.get(0));
        StitchedAds.Rendition low = new StitchedAds.Rendition(stream, master.variants.get(1));
        try (MockedStatic<Totals> totals = mockStatic(Totals.class)) {
            assertFalse(high.serve(Playlist.read(captured(13, "site")), 1080, "", true).contains("Amazon"));
            high.accepted();
            low.serve(Playlist.read(captured(14, "site")), 360, "", true);
            low.accepted();
            high.serve(Playlist.read(captured(15, "site")), 1080, "", true);
            high.accepted();
            totals.verify(() -> Totals.add(Totals.ADS_SKIPPED));

            Playlist next = Playlist.read(PlaylistTest.media(70390, 70390, "Amazon|2", "live"));
            low.serve(next, 360, "", true);
            low.accepted();
            high.serve(next, 1080, "", true);
            high.accepted();
            totals.verify(() -> Totals.add(Totals.ADS_SKIPPED), org.mockito.Mockito.times(2));

            Playlist fallback = Playlist.read(PlaylistTest.media(70400, 70400, "Amazon|3", "live"));
            assertTrue(high.serve(fallback, 1080, "", false).contains("Amazon"));
            high.accepted();
            high.serve(fallback, 1080, "", false);
            high.accepted();
            low.serve(fallback, 360, "", true);
            low.accepted();
            totals.verify(() -> Totals.add(Totals.ADS_SKIPPED), org.mockito.Mockito.times(2));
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

        StitchedAds.Stream resumed = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
        assertNull(resumed.backup);
        assertTrue(resumed.refused.isEmpty());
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
        List<String> expectedFull = Arrays.asList("gql:mobile_feed", "gql:site-ios", "gql:site-ps5", "gql:popout", "gql:frontpage", "gql:embed");
        List<String> expectedLow = Arrays.asList("gql:thunderdome", "gql:picture-by-picture", "gql:autoplay", "gql:picture-by-picture-android");
        assertEquals(10, asked.size());
        assertEquals("lane #0 starts with mobile_feed", "gql:mobile_feed", asked.get(0));
        assertEquals("all 6 full-picture profiles finish before low-res fallbacks start",
                new java.util.HashSet<>(expectedFull), new java.util.HashSet<>(asked.subList(0, 6)));
        assertEquals(new java.util.HashSet<>(expectedLow), new java.util.HashSet<>(asked.subList(6, 10)));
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

        // Even when one or more candidates answer 200 with ads (refused grows!) and all others finish before openMillis,
        // skipped stays false so restUntil IS set and GQL is not hammered every 2s!
        stream.restUntil = StitchedAds.now() - 1;
        answers.put("gql:site-ios", token("IOS_AD"));
        answers.put(backupUsher("IOS_AD"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FRONT_1080 + "\n");
        answers.put(FRONT_1080, PlaylistTest.media(20, 1003, "Amazon|2", "Amazon|3"));
        ads = PlaylistTest.media(1003, 1003, "Amazon|2", "Amazon|3");
        assertEquals(ads, played(MAIN_1080, ads));
        assertTrue(stream.refused.contains("site-ios"));
        assertTrue("completed all-refused/all-failed pass sets restUntil even when refused grew", stream.restUntil > StitchedAds.now());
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
            assertEquals("ok", StitchedAds.fetchText(base + "/get", null, StitchedAds.MOST));
            assertEquals("post", StitchedAds.fetchText(base + "/gql", "{}", StitchedAds.MOST));
            try {
                StitchedAds.fetchText(base + "/denied", null, StitchedAds.MOST);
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
            // At MOST, an answer stops reading past MOST bytes: a playlist is a few kB (QA 1.1.0, R3-21).
            try {
                StitchedAds.fetchText(base + "/huge", null, StitchedAds.MOST);
                throw new AssertionError("a body past MOST was read");
            } catch (IOException expected) {
                assertTrue(expected.getMessage().contains("longer than " + StitchedAds.MOST + " bytes"));
            }
        }
        assertTrue(StitchedAds.backupMaster("https://u/a.m3u8", new String[] {"t+1", "s"}).startsWith("https://u/a.m3u8?token=t%2B1&sig=s&play_session_id="));
        String cleaned = StitchedAds.backupMaster(
                "https://u/a.m3u8?allow_source=true&allow_audio_only=true&fast_bread=true&player_backend=MEDIACORE&cdm=wv&transcode_mode=cbr_v1&multigroup_video=true&include_unavailable=true&playlist_include_framerate=true&reassignments_supported=true&&p=5&lang=ja&dt=2&dmk=samsung&dmdl=SM-F966Q&os=Android&app_version=32.5.0&mobile_cellular=true&autoplayed=true&raid_id=r9&acmb=eyJNb2JpbGVBZElkIjoiMSJ9&force_preroll=true&force_creative_id=9&cache_buster=7&token=old&sig=old&play_session_id=old",
                new String[] {"new", "snew"});
        assertTrue(cleaned.startsWith("https://u/a.m3u8?allow_source=true&allow_audio_only=true&fast_bread=true&player_backend=MEDIACORE&cdm=wv&transcode_mode=cbr_v1&multigroup_video=true&include_unavailable=true&playlist_include_framerate=true&reassignments_supported=true&token=new&sig=snew&play_session_id="));
        for (String stripped : new String[] {
                "acmb=", "force_preroll", "force_creative_id", "cache_buster", "p=5", "lang=",
                "dt=", "dmk=", "dmdl=", "os=", "app_version=", "mobile_cellular=", "autoplayed=", "raid_id="
        }) {
            assertFalse("device/locale/session/ad parameter stripped: " + stripped, cleaned.contains(stripped));
        }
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
            StitchedAds.Stream stream = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
            assertTrue("dead/slow network with zero progress sets restUntil so every 2s poll does not stall",
                    stream.restUntil > StitchedAds.now());
            // Conversely, when progress WAS made on this poll (refused grew) and the remaining <=4 (or 1) low-res candidates time out,
            // restUntil stays 0 so untried candidates can run on the very next poll!
            stream.restUntil = 0;
            stream.refused.clear();
            for (int i = 1; i < StitchedAds.FULL_PICTURE_TYPES; i++) stream.refused.add(StitchedAds.BACKUP_TYPES[i]);
            slow = 0;
            answers.put("gql:mobile_feed", token("FEED"));
            answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
            answers.put(FEED_1080, PlaylistTest.media(20, 1001, "Amazon|1", "Amazon|2"));
            answers.put("gql:thunderdome", token("TD_SLOW"));
            StitchedAds.openMillis = 80;
            HttpsOpener saved = activeHttps;
            activeHttps = u -> u.toString().contains("gql.twitch.tv")
                    ? mockHttpsConnection(u, p -> p.contains("thunderdome") || p.contains("picture-by-picture") || p.contains("autoplay"), 150)
                    : mockHttpsConnection(u);
            try {
                assertNull(StitchedAds.cleanSession(StitchedAds.RENDITIONS.get(MAIN_1080)));
                assertTrue(stream.refused.contains("mobile_feed"));
                assertEquals("progress + <=WORKERS wave timeout must not lock out remaining low-res candidates", 0L, stream.restUntil);
                // Same when only 1 low-res candidate remains (single-candidate fast path in race()):
                stream.refused.remove("mobile_feed");
                stream.refused.add("thunderdome");
                stream.refused.add("picture-by-picture");
                stream.refused.add("picture-by-picture-android");
                stream.warming.clear();
                assertEquals("exactly 1 low-res candidate remains for single-candidate fast path",
                        Collections.singletonList("autoplay"),
                        StitchedAds.orderedTypes(stream, StitchedAds.FULL_PICTURE_TYPES, StitchedAds.BACKUP_TYPES.length));
                assertNull(StitchedAds.cleanSession(StitchedAds.RENDITIONS.get(MAIN_1080)));
                assertEquals("progress + 1-candidate timeout must not lock out autoplay", 0L, stream.restUntil);
            } finally {
                activeHttps = saved;
            }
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
                StitchedAds.fetchText("http://127.0.0.1:" + server.getLocalPort() + "/slow", null, StitchedAds.MOST);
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

    private interface HttpHandler {
        void handle(Socket client, String path, List<String> headers, String postBody) throws Exception;
    }

    private static ServerSocket serveConcurrent(HttpHandler handler) throws IOException {
        ServerSocket server = new ServerSocket(0, 64, InetAddress.getLoopbackAddress());
        Thread acceptLoop = new Thread(() -> {
            while (!server.isClosed()) {
                try {
                    Socket client = server.accept();
                    Thread worker = new Thread(() -> {
                        try (Socket sock = client) {
                            BufferedReader in = new BufferedReader(new InputStreamReader(sock.getInputStream(), StandardCharsets.UTF_8));
                            String requestLine = in.readLine();
                            if (requestLine == null) return;
                            String[] parts = requestLine.split(" ");
                            String path = parts.length > 1 ? parts[1] : "/";
                            List<String> headers = new ArrayList<>();
                            int length = 0;
                            for (String line; (line = in.readLine()) != null && !line.isEmpty(); ) {
                                headers.add(line);
                                if (line.toLowerCase(java.util.Locale.ROOT).startsWith("content-length:")) length = Integer.parseInt(line.substring(15).trim());
                            }
                            char[] chars = new char[length];
                            for (int got = 0, r; got < length && (r = in.read(chars, got, length - got)) > 0; got += r) {
                            }
                            handler.handle(sock, path, headers, new String(chars));
                        } catch (Exception ignored) {
                        }
                    });
                    worker.setDaemon(true);
                    worker.start();
                } catch (IOException closed) {
                    return;
                }
            }
        });
        acceptLoop.setDaemon(true);
        acceptLoop.start();
        return server;
    }

    private static void writeHttp(Socket sock, String status, String body) throws IOException {
        byte[] payload = body.getBytes(StandardCharsets.UTF_8);
        sock.getOutputStream().write(("HTTP/1.1 " + status + "\r\nContent-Length: " + payload.length + "\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        sock.getOutputStream().write(payload);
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
            assertEquals("ok", StitchedAds.fetchText("http://127.0.0.1:" + server.getLocalPort() + "/gql", "{}", StitchedAds.MOST));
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
            assertEquals("ok", StitchedAds.fetchText("http://127.0.0.1:" + server.getLocalPort() + "/gql", "{}", StitchedAds.MOST, StitchedAds.now() + 5000, "frontpage"));
            reader.join(5000);
        }
        assertTrue(webHeaders.stream().anyMatch(h -> h.equalsIgnoreCase("Client-ID: " + StitchedAds.WEB_CLIENT_ID)));
        assertTrue(webHeaders.stream().anyMatch(h -> h.equalsIgnoreCase("User-Agent: " + StitchedAds.WEB_USER_AGENT)));
        assertTrue(webHeaders.stream().anyMatch(h -> h.equalsIgnoreCase("Referer: " + StitchedAds.WEB_REFERER)));
        assertFalse(webHeaders.stream().anyMatch(h -> h.toLowerCase(java.util.Locale.ROOT).startsWith("x-device-id:")));
        try (MockedStatic<StitchedAds> ads = mockStatic(StitchedAds.class, CALLS_REAL_METHODS)) {
            List<String> profiles = new ArrayList<>();
            List<String> bodies = new ArrayList<>();
            ads.when(() -> StitchedAds.fetchText(anyString(), any(), org.mockito.ArgumentMatchers.anyInt(), org.mockito.ArgumentMatchers.anyLong(), any()))
                    .thenAnswer(call -> {
                        bodies.add(call.getArgument(1));
                        profiles.add(call.getArgument(4));
                        return token("T");
                    });
            StitchedAds.token("cohhcarnage", "frontpage", StitchedAds.now() + 5000);
            StitchedAds.token("cohhcarnage", "mobile_feed", StitchedAds.now() + 5000);
            StitchedAds.token("cohhcarnage", "site-ios", StitchedAds.now() + 5000);
            StitchedAds.token("cohhcarnage", "site-ps5", StitchedAds.now() + 5000);
            assertEquals(Arrays.asList("frontpage", "mobile_feed", "site-ios", "site-ps5"), profiles);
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
            proxy.when(() -> PlaylistProxy.answers(anyString())).thenReturn(MAIN_MASTER);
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

            // Turn the proxy back on: rescues again, and keeps the warmed full-res proxy session ready in memory across !ads
            // (serving 0 proxy segments during normal !ads playback, then rescuing the next mid-roll in 1 hop; turning proxy off drops it).
            io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, true);
            answers.put(lumAs1080, PlaylistTest.media(502, 1004, "live", "live"));
            assertFalse(played(MAIN_1080, PlaylistTest.media(1004, 1004, "Amazon|3", "Amazon|4")).contains("Amazon"));
            assertEquals(StitchedAds.PROXY_TYPE, stream.backup.type);
            assertFalse(played(MAIN_1080, PlaylistTest.media(1006, 1006, "live", "live")).contains("Amazon"));
            assertEquals("warmed full-res proxy session stays ready in memory across mid-roll breaks",
                    StitchedAds.PROXY_TYPE, stream.backup.type);
            io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, false);
            played(MAIN_1080, PlaylistTest.media(1007, 1007, "live"));
            assertNull("turning proxy off during !ads drops any cached proxy backup", stream.backup);
            io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, true);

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
                        .thenThrow(new java.io.FileNotFoundException("playlist not found"));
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
        // Refused winner is skipped for that stream; expired winner or non-matching range returns default order.
        StitchedAds.Stream curStream = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
        curStream.refused.add("embed");
        assertFalse(StitchedAds.orderedTypes(curStream, 0, StitchedAds.FULL_PICTURE_TYPES).contains("embed"));
        curStream.refused.clear();
        assertFalse(StitchedAds.isFullPictureType("autoplay"));
        assertEquals("thunderdome", StitchedAds.orderedTypes(curStream, StitchedAds.FULL_PICTURE_TYPES, StitchedAds.BACKUP_TYPES.length).get(0));
        StitchedAds.lastWinnerAt = StitchedAds.now() - StitchedAds.WINNER_MILLIS;
        assertEquals("mobile_feed", StitchedAds.orderedTypes(curStream, 0, StitchedAds.FULL_PICTURE_TYPES).get(0));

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

        // If custom proxy fails on a subsequent break, falls back to direct types seamlessly (and resolves relative custom variant URLs).
        String relCustomMaster = "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,CODECS=\"avc1.64002a\",VIDEO=\"chunked\"\n/v1/playlist/rel1080.m3u8\n";
        answers.put(eu2Master, relCustomMaster);
        answers.put("https://eu2.luminous.dev/v1/playlist/rel1080.m3u8", PlaylistTest.media(81, 2002, "live", "live"));
        StitchedAds.RENDITIONS.get(MAIN_1080).stream.backup = null;
        assertFalse(played(MAIN_1080, PlaylistTest.media(2002, 2002, "Amazon|1", "Amazon|2")).contains("Amazon"));
        played(MAIN_1080, PlaylistTest.media(2003, 2003, "live", "live"));
        answers.remove(eu2Master);
        answers.remove(eu2_1080);
        answers.remove("https://eu2.luminous.dev/v1/playlist/rel1080.m3u8");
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
            // A previously opened mobile_feed session can still be checked. Its URL must not return PS5's new picture.
            String ps5 = FEED_1080.replace("feed1080", "ps51080");
            answers.put("gql:site-ps5", token("PS5"));
            answers.put(backupUsher("PS5"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + ps5 + "\n");
            answers.put(ps5, PlaylistTest.media(720, 6006, "live", "live"));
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
            StitchedAds.openMillis = 350;
            slow = 0;
            Request pollReq = play(MAIN_1080, PlaylistTest.media(7001, 7001, "Amazon|1", "Amazon|2").getBytes(StandardCharsets.UTF_8),
                    u -> u.toString().contains("gql.twitch.tv")
                            ? mockHttpsConnection(u, p -> !p.contains("platform: \\\"ios\\\""), 500)
                            : mockHttpsConnection(u));
            assertTrue(new String(pollReq.body.toByteArray(), StandardCharsets.UTF_8).contains("Amazon"));
            assertTrue("site-ios completed its 3 hops and recorded refused progress",
                    StitchedAds.RENDITIONS.get(MAIN_1080).stream.refused.contains("site-ios"));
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
    public void midBreakLowResBridgeAutomaticallyUpgradesTo1080pAsSoonAsWarmingPrerollEndsAndSendsAuthenticPlatformHeaders() throws Exception {
        // 1. Quality Escalator: on Poll 1 of a 1080p stream's ad break, 1080p direct candidates (mobile_feed, site-ios) get cold prerolls
        //    while 360p autoplay is clean immediately. Instead of discarding the 1080p warming candidates, ViolaTV keeps them alive
        //    (pruning <=360p or audio-only warming entries) and upgrades seamlessly to 1080p mid-break with #EXT-X-DISCONTINUITY!
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(1000, 1000, "live", "live"));
        String low360 = "https://apn11.playlist.ttvnw.net/v1/playlist/low360.m3u8";
        answers.put("gql:mobile_feed", token("FEED"));
        answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
        answers.put(FEED_1080, PlaylistTest.media(10, 1001, "Amazon|1", "Amazon|2"));
        answers.put("gql:site-ios", token("IOS"));
        answers.put(backupUsher("IOS"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FRONT_1080 + "\n");
        answers.put(FRONT_1080, PlaylistTest.media(20, 1001, "Amazon|1", "Amazon|2"));
        answers.put("gql:thunderdome", token("TD"));
        answers.put(backupUsher("TD"), "#EXT-X-STREAM-INF:BANDWIDTH=630000,RESOLUTION=640x360,VIDEO=\"360p30\"\n" + low360 + "\n");
        answers.put(low360, PlaylistTest.media(30, 1001, "Amazon|1", "Amazon|2"));
        answers.put("gql:autoplay", token("AUTO"));
        answers.put(backupUsher("AUTO"), "#EXT-X-STREAM-INF:BANDWIDTH=630000,RESOLUTION=640x360,VIDEO=\"360p30\"\n" + PBYP_360 + "\n");
        answers.put(PBYP_360, PlaylistTest.media(40, 1001, "live", "live", "live"));

        // Poll 1: immediate 360p rescue at t=0s, while 1080p mobile_feed & site-ios stay in stream.warming (and <=360p/audio-only pruned)!
        String poll1 = played(MAIN_1080, PlaylistTest.media(1001, 1001, "live", "Amazon|1", "Amazon|2"));
        assertFalse(poll1.contains("Amazon"));
        StitchedAds.Rendition rend = StitchedAds.RENDITIONS.get(MAIN_1080);
        StitchedAds.Stream stream = rend.stream;
        assertEquals("autoplay", stream.backup.type);
        assertEquals(360, rend.height);
        assertEquals("both 1080p warming candidates survive while <=360p thunderdome was pruned", 2, stream.warming.size());
        stream.warming.add(new StitchedAds.Backup("audio", Master.read("#EXT-X-STREAM-INF:BANDWIDTH=160000,VIDEO=\"audio_only\"\nhttps://a/audio.m3u8\n")));
        StitchedAds.activateBackup(stream, rend, new StitchedAds.Ready(stream.backup,
                Master.read("#EXT-X-STREAM-INF:BANDWIDTH=630000,RESOLUTION=640x360,VIDEO=\"360p30\"\n" + PBYP_360 + "\n").variants.get(0),
                Playlist.read(PlaylistTest.media(40, 1001, "live", "live", "live"))));
        assertEquals(2, stream.warming.size());

        // Poll 2 (still in ad break, 1080p candidates still in preroll): keeps serving 360p smoothly without stalling.
        answers.put(PBYP_360, PlaylistTest.media(41, 1002, "live", "live", "live"));
        String poll2 = played(MAIN_1080, PlaylistTest.media(1002, 1002, "Amazon|2", "Amazon|3", "Amazon|4"));
        assertFalse(poll2.contains("Amazon"));
        assertEquals("autoplay", stream.backup.type);
        assertEquals(360, rend.height);

        // Poll 3 (still in ad break!): site-ios finishes its short preroll and exposes 1080p live segments 1005..1006!
        answers.put(FRONT_1080, PlaylistTest.media(22, 1003, "Amazon|1", "Amazon|2", "live", "live"));
        String poll3 = played(MAIN_1080, PlaylistTest.media(1003, 1003, "Amazon|3", "Amazon|4", "Amazon|5", "Amazon|6"));
        assertFalse(poll3.contains("Amazon"));
        assertEquals("escalated mid-break from 360p autoplay to 1080p site-ios", "site-ios", stream.backup.type);
        assertEquals(1080, rend.height);
        assertEquals("site-ios", StitchedAds.lastWinnerType);
        assertTrue("warming pool cleared once full 1080p resolution is reached", stream.warming.isEmpty());
        assertTrue("360p -> 1080p mid-break upgrade stamps #EXT-X-DISCONTINUITY at segment 1005",
                poll3.contains("#EXT-X-DISCONTINUITY\n#EXT-X-PROGRAM-DATE-TIME:2026-11-26T15:01:14"));
        assertTrue(poll3.contains("segment/live1006.ts"));

        // An open backup with no matching video variant (like == null) falls back cleanly without NPE,
        // and an open backup already matching a 360p viewer rendition does NOT over-promote a 1080p warming entry!
        stream.backup = new StitchedAds.Backup("audio", Master.read("#EXT-X-STREAM-INF:BANDWIDTH=160000,VIDEO=\"audio_only\"\nhttps://a/audio.m3u8\n"));
        stream.restUntil = StitchedAds.now() + 60_000;
        assertNull(StitchedAds.cleanSession(rend));
        assertNull(stream.backup);
        String main360 = "https://apn11.playlist.ttvnw.net/v1/playlist/main360.m3u8";
        String open360Url = "https://apn11.playlist.ttvnw.net/v1/playlist/open360.m3u8";
        answers.put(open360Url, PlaylistTest.media(90, 1010, "live", "live"));
        stream.backup = new StitchedAds.Backup("popout",
                Master.read("#EXT-X-STREAM-INF:BANDWIDTH=630000,RESOLUTION=640x360,VIDEO=\"360p30\"\n" + open360Url + "\n"));
        stream.warming.add(new StitchedAds.Backup("site-ios",
                Master.read("#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FRONT_1080 + "\n")));
        answers.put(FRONT_1080, PlaylistTest.media(91, 1010, "live", "live"));
        assertFalse("360p viewer rendition stays on its 360p open backup without upgrading to 1080p",
                played(main360, PlaylistTest.media(1010, 1010, "Amazon|1", "Amazon|2")).contains("Amazon"));
        assertEquals("popout", stream.backup.type);
        // An equal-height (360p == minHeight 360p) warming candidate on a 1080p viewer rendition is NEVER polled or switched to mid-break!
        stream.warming.clear();
        stream.warming.add(new StitchedAds.Backup("thunderdome",
                Master.read("#EXT-X-STREAM-INF:BANDWIDTH=630000,RESOLUTION=640x360,VIDEO=\"360p30\"\n" + PBYP_360 + "\n")));
        answers.put(PBYP_360, PlaylistTest.media(92, 1011, "live", "live"));
        answers.put(open360Url, PlaylistTest.media(93, 1011, "live", "live"));
        asked.clear();
        assertFalse(played(MAIN_1080, PlaylistTest.media(1011, 1011, "Amazon|1", "Amazon|2")).contains("Amazon"));
        assertEquals("equal-height 360p warming candidate does not trigger pointless mid-break switch", "popout", stream.backup.type);
        assertFalse("equal-height 360p warming candidate was not even polled", asked.contains(PBYP_360));

        // 2. Authentic platform headers across ALL polls (open + warming + ongoing 2-second reloads) over a REAL ServerSocket
        //    with production StitchedAds.WORKERS = 4 (unmocked fetchText across 4 real ViolaTV-AdRace threads!).
        reset();
        java.util.Map<String, List<String>> observedHeaders = new java.util.concurrent.ConcurrentHashMap<>();
        java.util.concurrent.atomic.AtomicReference<String> serverFailure = new java.util.concurrent.atomic.AtomicReference<>();
        java.util.concurrent.atomic.AtomicBoolean iosReady = new java.util.concurrent.atomic.AtomicBoolean(false);
        java.util.concurrent.atomic.AtomicBoolean ps5Hang = new java.util.concurrent.atomic.AtomicBoolean(false);
        java.util.concurrent.CountDownLatch iosAndPs5Served = new java.util.concurrent.CountDownLatch(2);
        java.util.concurrent.CountDownLatch releasePs5 = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.atomic.AtomicReference<String> baseRef = new java.util.concurrent.atomic.AtomicReference<>();
        try (ServerSocket realServer = serveConcurrent((sock, path, headers, postBody) -> {
            String base = baseRef.get();
            observedHeaders.put(path + "#" + java.util.UUID.randomUUID(), headers);
            if (path.equals("/gql")) {
                String prof = "unknown";
                for (String t : StitchedAds.BACKUP_TYPES) {
                    if (postBody.contains("playerType: \\\"" + StitchedAds.playerTypeOf(t) + "\\\"")
                            && postBody.contains("platform: \\\"" + StitchedAds.platformFor(t) + "\\\"")) {
                        prof = t;
                        break;
                    }
                }
                writeHttp(sock, "200 OK", token(prof));
            } else if (path.startsWith("/api/channel/hls/cohhcarnage.m3u8?")) {
                if (path.contains("dt=") || path.contains("os=")) serverFailure.compareAndSet(null, "usher leaked Android fingerprint: " + path);
                if (path.contains("token=thunderdome")) {
                    writeHttp(sock, "200 OK", "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=630000,RESOLUTION=640x360,VIDEO=\"360p30\"\n" + base + "/media/thunderdome.m3u8\n");
                } else if (path.contains("token=site-ios")) {
                    writeHttp(sock, "200 OK", "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + base + "/media/ios.m3u8\n");
                } else if (path.contains("token=site-ps5")) {
                    writeHttp(sock, "200 OK", "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + base + "/media/ps5.m3u8\n");
                } else {
                    writeHttp(sock, "403 Forbidden", "");
                }
            } else if (path.equals("/media/thunderdome.m3u8")) {
                iosAndPs5Served.await(2_000, java.util.concurrent.TimeUnit.MILLISECONDS);
                writeHttp(sock, "200 OK", PlaylistTest.media(50, 2001, "live", "live", "live", "live"));
            } else if (path.equals("/media/ios.m3u8")) {
                writeHttp(sock, "200 OK", iosReady.get()
                        ? PlaylistTest.media(60, 2001, "Amazon|1", "live", "live", "live", "live")
                        : PlaylistTest.media(60, 2001, "Amazon|1", "Amazon|2"));
                iosAndPs5Served.countDown();
            } else if (path.equals("/media/ps5.m3u8")) {
                if (ps5Hang.get()) {
                    releasePs5.await(5_000, java.util.concurrent.TimeUnit.MILLISECONDS);
                    return;
                }
                writeHttp(sock, "200 OK", PlaylistTest.media(70, 2001, "Amazon|1", "Amazon|2"));
                iosAndPs5Served.countDown();
            } else {
                writeHttp(sock, "403 Forbidden", "");
            }
        })) {
            int port = realServer.getLocalPort();
            String base = "http://127.0.0.1:" + port;
            baseRef.set(base);

            // Route real StitchedAds.GQL (https://gql.twitch.tv/gql) and USHER (https://usher.ttvnw.net/...) over realServer's loopback TCP socket!
            activeHttps = u -> (java.net.HttpURLConnection) new java.net.URL(
                    "http", "127.0.0.1", port, "gql.twitch.tv".equals(u.getHost()) ? "/gql" : u.getFile()).openConnection();

            String realMain1080 = base + "/media/main1080.m3u8";
            String realMaster = "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + realMain1080 + "\n";
            String usherWithFingerprint = "https://usher.ttvnw.net/api/channel/hls/cohhcarnage.m3u8?allow_source=true&dt=2&os=Android&token=MINE&sig=abc";
            try (MockedStatic<StitchedAds> ads = mockStatic(StitchedAds.class, CALLS_REAL_METHODS)) {
                ads.when(() -> StitchedAds.urlOf(any())).thenAnswer(c -> ((Request) c.getArgument(0)).url);
                ads.when(() -> StitchedAds.lockOf(any())).thenAnswer(c -> ((Request) c.getArgument(0)).lock);
                ads.when(() -> StitchedAds.cancelled(any())).thenAnswer(c -> ((Request) c.getArgument(0)).cancelled);

                Request openMaster = new Request(usherWithFingerprint);
                assertTrue(StitchedAds.consume(ByteBufferConsumer.of(openMaster, ByteBufferConsumer.provider(realMaster.getBytes(StandardCharsets.UTF_8), 7000, null)), openMaster.callback()));
                StitchedAds.Stream realStream = StitchedAds.RENDITIONS.get(realMain1080).stream;

                // Poll 1 (100% real production 4-lane engine, ZERO hand-seeded warming/refused!):
                // Full-picture types run across 4 worker lanes: site-ios and site-ps5 bring 1080p prerolls (recorded by openDirect into warming & refused!),
                // others 403, then low-res web profile thunderdome (360p) rescues immediately!
                Request r1 = new Request(realMain1080);
                byte[] ad1 = PlaylistTest.media(2001, 2001, "live", "Amazon|1", "Amazon|2").getBytes(StandardCharsets.UTF_8);
                assertTrue(StitchedAds.consume(ByteBufferConsumer.of(r1, ByteBufferConsumer.provider(ad1, 7000, null)), r1.callback()));
                assertNull(serverFailure.get());
                assertFalse(new String(r1.body.toByteArray(), StandardCharsets.UTF_8).contains("Amazon"));
                assertEquals("thunderdome", realStream.backup.type);
                assertEquals("openDirect itself recorded both 1080p ad-bearing candidates into warming", 2, realStream.warming.size());
                assertTrue(realStream.refused.contains("site-ios") && realStream.refused.contains("site-ps5"));

                // Poll 2: parallel warming polls on site-ios + site-ps5 AND ongoing media reload on thunderdome ALL keep their exact platform headers!
                observedHeaders.clear();
                Request r2 = new Request(realMain1080);
                byte[] ad2 = PlaylistTest.media(2001, 2001, "live", "Amazon|1", "Amazon|2").getBytes(StandardCharsets.UTF_8);
                assertTrue(StitchedAds.consume(ByteBufferConsumer.of(r2, ByteBufferConsumer.provider(ad2, 7000, null)), r2.callback()));
                assertFalse(new String(r2.body.toByteArray(), StandardCharsets.UTF_8).contains("Amazon"));

                boolean sawWebReloadWithWebUa = false;
                boolean sawIosWarmingWithIosUa = false;
                boolean sawPs5WarmingWithPs5Ua = false;
                for (java.util.Map.Entry<String, List<String>> entry : observedHeaders.entrySet()) {
                    if (entry.getKey().startsWith("/media/thunderdome.m3u8#")) {
                        sawWebReloadWithWebUa = entry.getValue().stream().anyMatch(h -> h.equalsIgnoreCase("User-Agent: " + StitchedAds.WEB_USER_AGENT))
                                && entry.getValue().stream().anyMatch(h -> h.equalsIgnoreCase("Referer: " + StitchedAds.WEB_REFERER));
                    } else if (entry.getKey().startsWith("/media/ios.m3u8#")) {
                        sawIosWarmingWithIosUa = entry.getValue().stream().anyMatch(h -> h.equalsIgnoreCase("User-Agent: " + StitchedAds.IOS_USER_AGENT));
                    } else if (entry.getKey().startsWith("/media/ps5.m3u8#")) {
                        sawPs5WarmingWithPs5Ua = entry.getValue().stream().anyMatch(h -> h.equalsIgnoreCase("User-Agent: " + StitchedAds.PS5_USER_AGENT));
                    }
                }
                assertTrue("Ongoing media reload on open web backup keeps WEB_USER_AGENT + WEB_REFERER", sawWebReloadWithWebUa);
                assertTrue("Parallel warming reload on site-ios keeps IOS_USER_AGENT", sawIosWarmingWithIosUa);
                assertTrue("Parallel warming reload on site-ps5 keeps PS5_USER_AGENT", sawPs5WarmingWithPs5Ua);

                // 1) Opportunistic 600ms upgrade peeks while 360p thunderdome is active (minHeight >= 0) NEVER strike out slow (>600ms) 1080p candidates!
                // 2) Full-budget parallel warming polls when no backup is open (minHeight < 0) DO evict an unresponsive candidate after 2 timeouts!
                ps5Hang.set(true);
                long savedOpenMillis = StitchedAds.openMillis;
                try {
                    StitchedAds.Backup ps5Entry = realStream.warming.stream().filter(b -> "site-ps5".equals(b.type)).findFirst().orElse(null);
                    Request peek1 = new Request(realMain1080);
                    assertTrue(StitchedAds.consume(ByteBufferConsumer.of(peek1, ByteBufferConsumer.provider(ad2, 7000, null)), peek1.callback()));
                    assertFalse("peek1 keeps serving ad-free 360p thunderdome within UPGRADE_MILLIS",
                            new String(peek1.body.toByteArray(), StandardCharsets.UTF_8).contains("Amazon"));
                    Request peek2 = new Request(realMain1080);
                    assertTrue(StitchedAds.consume(ByteBufferConsumer.of(peek2, ByteBufferConsumer.provider(ad2, 7000, null)), peek2.callback()));
                    assertFalse("peek2 keeps serving ad-free 360p thunderdome within UPGRADE_MILLIS",
                            new String(peek2.body.toByteArray(), StandardCharsets.UTF_8).contains("Amazon"));
                    assertEquals("opportunistic 600ms upgrade peeks never add timeout strikes to slow 1080p warming candidates",
                            0, ps5Entry.timeouts.get());
                    assertEquals("both 1080p warming candidates survive opportunistic 600ms upgrade peeks",
                            2, realStream.warming.size());

                    StitchedAds.Rendition realRendition = StitchedAds.RENDITIONS.get(realMain1080);
                    StitchedAds.Backup savedBackup = realStream.backup;
                    realStream.backup = null;
                    for (String type : StitchedAds.BACKUP_TYPES) realStream.refused.add(type);
                    realStream.restUntil = StitchedAds.now() + 10_000;
                    StitchedAds.openMillis = 800;
                    try {
                        assertNull(StitchedAds.cleanSession(realRendition));
                        long waitDeadline = StitchedAds.now() + 1_000;
                        while (ps5Entry != null && ps5Entry.timeouts.get() == 0 && StitchedAds.now() < waitDeadline) Thread.yield();
                        assertEquals("both warming candidates remain after 1 full-budget timeout", 2, realStream.warming.size());
                        assertEquals(1, ps5Entry.timeouts.get());

                        assertNull(StitchedAds.cleanSession(realRendition));
                        waitDeadline = StitchedAds.now() + 1_000;
                        while (realStream.warming.size() > 1 && StitchedAds.now() < waitDeadline) Thread.yield();
                        assertEquals("unresponsive parallel warming session is evicted after 2 full-budget timeouts while healthy site-ios stays",
                                1, realStream.warming.size());
                        assertEquals("site-ios", realStream.warming.get(0).type);
                    } finally {
                        realStream.backup = savedBackup;
                        realStream.restUntil = 0;
                    }
                } finally {
                    StitchedAds.openMillis = savedOpenMillis;
                    ps5Hang.set(false);
                    releasePs5.countDown();
                }

                // Surviving site-ios finishes preroll -> upgrades mid-break to 1080p (logged once, never again on steady-state 1080p reloads) -> subsequent fetchPlaylist keeps IOS_USER_AGENT!
                iosReady.set(true);
                try (MockedStatic<io.github.sabopura.violatv.core.Trace> trace = mockStatic(io.github.sabopura.violatv.core.Trace.class)) {
                    Request r3 = new Request(realMain1080);
                    byte[] ad3 = PlaylistTest.media(2002, 2002, "Amazon|1", "Amazon|2").getBytes(StandardCharsets.UTF_8);
                    assertTrue(StitchedAds.consume(ByteBufferConsumer.of(r3, ByteBufferConsumer.provider(ad3, 7000, null)), r3.callback()));
                    assertEquals("site-ios", realStream.backup.type);
                    observedHeaders.clear();
                    Request r4 = new Request(realMain1080);
                    byte[] ad4 = PlaylistTest.media(2003, 2003, "Amazon|2", "Amazon|3").getBytes(StandardCharsets.UTF_8);
                    assertTrue(StitchedAds.consume(ByteBufferConsumer.of(r4, ByteBufferConsumer.provider(ad4, 7000, null)), r4.callback()));
                    trace.verify(() -> io.github.sabopura.violatv.core.Trace.note(
                            Features.ADS_STITCHED, "upgraded the second session to site-ios (1080p) mid-break"), org.mockito.Mockito.times(1));
                }
                boolean sawIosReloadWithIosUa = observedHeaders.entrySet().stream()
                        .filter(e -> e.getKey().startsWith("/media/ios.m3u8#"))
                        .anyMatch(e -> e.getValue().stream().anyMatch(h -> h.equalsIgnoreCase("User-Agent: " + StitchedAds.IOS_USER_AGENT)));
                assertTrue("Subsequent media reload on promoted site-ios backup keeps IOS_USER_AGENT", sawIosReloadWithIosUa);

                // Late losing lane in openDirect after won==true never writes back into stream.refused or stream.warming!
                realStream.warming.clear();
                realStream.refused.clear();
                java.util.concurrent.atomic.AtomicBoolean alreadyWon = new java.util.concurrent.atomic.AtomicBoolean(true);
                iosReady.set(false);
                assertNull(StitchedAds.openDirect(realStream, StitchedAds.RENDITIONS.get(realMain1080), "site-ios", StitchedAds.now() + 5_000, alreadyWon));
                assertTrue("late losing lane after won==true leaves warming empty", realStream.warming.isEmpty());
                assertTrue("late losing lane after won==true leaves refused untouched", realStream.refused.isEmpty());
            } finally {
                activeHttps = null;
            }
        }

        // 3. Multi-line custom proxy privacy/ordering contract + mid-break failover (with workers = 4!):
        //    Even if custom URL #2 is faster than custom URL #1, URL #1 is tried exclusively while healthy (0 asks to URL #2),
        //    and if URL #1 breaks mid-ad on Poll 2, URL #2 is NOT stuck in refused and immediately takes over!
        reset();
        asked.clear();
        answers.clear();
        io.github.sabopura.violatv.Fields.proxyUnchecked();
        io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, true);
        io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_WHEN, "ads_only");
        io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "custom");
        io.github.sabopura.violatv.core.Switches.list(Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS,
                "https://first-proxy.example/live/$channel",
                "https://second-proxy.example/live/$channel");
        String firstMaster = "https://first-proxy.example/live/cohhcarnage";
        String secondMaster = "https://second-proxy.example/live/cohhcarnage";
        PlaylistProxy.note(firstMaster, true, StitchedAds.now());
        PlaylistProxy.note(secondMaster, true, StitchedAds.now());
        String firstMedia = "https://euc11.playlist.ttvnw.net/v1/playlist/first_proxy.m3u8";
        String secondMedia = "https://euc12.playlist.ttvnw.net/v1/playlist/second_proxy.m3u8";
        answers.put(firstMaster, "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + firstMedia + "\n");
        answers.put(firstMedia, PlaylistTest.media(10, 3001, "live", "live", "live"));
        answers.put(secondMaster, "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + secondMedia + "\n");
        answers.put(secondMedia, PlaylistTest.media(20, 3001, "live", "live", "live"));

        play(USHER, MAIN_MASTER.getBytes(StandardCharsets.UTF_8));
        // Poll 1: URL #1's master alone takes 420ms (> HEDGE_MILLIS 350ms), yet URL #2 is NEVER contacted!
        Request p1 = play(MAIN_1080, PlaylistTest.media(3001, 3001, "live", "Amazon|1").getBytes(StandardCharsets.UTF_8), u -> {
            if (u.toString().equals(firstMaster)) {
                try { Thread.sleep(420); } catch (InterruptedException w) {
                    Thread.currentThread().interrupt();
                    throw new java.io.InterruptedIOException("interrupted");
                }
            }
            return mockHttpsConnection(u);
        });
        assertFalse(new String(p1.body.toByteArray(), StandardCharsets.UTF_8).contains("Amazon"));
        assertEquals("only custom proxy #1 was contacted despite taking 420ms > HEDGE_MILLIS (350ms)",
                Arrays.asList(firstMaster, firstMedia), asked);
        assertFalse("winning proxy removed its key from refused",
                StitchedAds.RENDITIONS.get(MAIN_1080).stream.refused.contains(StitchedAds.proxyKey(firstMaster)));

        // Poll 2: URL #1 drops mid-break -> URL #2 immediately rescues on the same poll!
        asked.clear();
        answers.remove(firstMedia);
        answers.remove(firstMaster);
        answers.put(secondMedia, PlaylistTest.media(21, 3002, "live", "live", "live"));
        assertFalse("custom proxy #2 rescues immediately when #1 fails mid-break",
                played(MAIN_1080, PlaylistTest.media(3002, 3002, "Amazon|1", "Amazon|2")).contains("Amazon"));
        assertTrue(asked.contains(secondMaster) && asked.contains(secondMedia));

        // Two warming proxies in promoteWarming are also polled sequentially in FIFO order (never contacting proxy #2 when #1 is ready)!
        StitchedAds.Stream pStream = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
        pStream.backup = null;
        pStream.refused.add(StitchedAds.proxyKey(firstMaster));
        pStream.refused.add(StitchedAds.proxyKey(secondMaster));
        pStream.warming.clear();
        StitchedAds.rememberWarming(pStream, new StitchedAds.Backup(StitchedAds.PROXY_TYPE, StitchedAds.proxyKey(firstMaster),
                Master.read("#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + firstMedia + "\n")));
        StitchedAds.rememberWarming(pStream, new StitchedAds.Backup(StitchedAds.PROXY_TYPE, StitchedAds.proxyKey(secondMaster),
                Master.read("#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + secondMedia + "\n")));
        answers.put(firstMedia, PlaylistTest.media(15, 3004, "live", "live", "live"));
        answers.put(secondMedia, PlaylistTest.media(25, 3004, "live", "live", "live"));
        asked.clear();
        assertFalse(played(MAIN_1080, PlaylistTest.media(3004, 3004, "Amazon|1", "Amazon|2")).contains("Amazon"));
        assertEquals("warming proxy #1 promoted in FIFO order without contacting warming proxy #2",
                Collections.singletonList(firstMedia), asked);

        // If warming proxy #1 is still in ads, promoteWarming moves on sequentially to warming proxy #2!
        pStream.backup = null;
        pStream.refused.add(StitchedAds.proxyKey(firstMaster));
        pStream.refused.add(StitchedAds.proxyKey(secondMaster));
        StitchedAds.rememberWarming(pStream, new StitchedAds.Backup(StitchedAds.PROXY_TYPE, StitchedAds.proxyKey(firstMaster),
                Master.read("#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + firstMedia + "\n")));
        StitchedAds.rememberWarming(pStream, new StitchedAds.Backup(StitchedAds.PROXY_TYPE, StitchedAds.proxyKey(secondMaster),
                Master.read("#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + secondMedia + "\n")));
        answers.put(firstMedia, PlaylistTest.media(16, 3005, "Amazon|1", "Amazon|2"));
        answers.put(secondMedia, PlaylistTest.media(26, 3005, "live", "live", "live"));
        asked.clear();
        assertFalse(played(MAIN_1080, PlaylistTest.media(3005, 3005, "Amazon|1", "Amazon|2")).contains("Amazon"));
        assertEquals(Arrays.asList(firstMedia, secondMedia), asked);

        pStream.backup = null;
        pStream.refused.add(StitchedAds.proxyKey(firstMaster));
        StitchedAds.rememberWarming(pStream, new StitchedAds.Backup(StitchedAds.PROXY_TYPE, StitchedAds.proxyKey(firstMaster),
                Master.read("#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + firstMedia + "\n")));
        long savedOpen = StitchedAds.openMillis;
        StitchedAds.openMillis = -1;
        try {
            assertNull(StitchedAds.cleanSession(StitchedAds.RENDITIONS.get(MAIN_1080)));
        } finally {
            StitchedAds.openMillis = savedOpen;
            pStream.warming.clear();
        }

        // Audio-Only rendition (VIDEO="audio_only", height == 0) promotes both proxy and direct warming candidates cleanly!
        String mainAudio = "https://apn11.playlist.ttvnw.net/v1/playlist/main_audio.m3u8";
        String warmAudioProxy = "https://euc11.playlist.ttvnw.net/v1/playlist/proxy_audio.m3u8";
        String warmAudioDirect = "https://euc11.playlist.ttvnw.net/v1/playlist/direct_audio.m3u8";
        play(USHER, ("#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=160000,VIDEO=\"audio_only\"\n" + mainAudio + "\n").getBytes(StandardCharsets.UTF_8));
        StitchedAds.Stream aStream = StitchedAds.RENDITIONS.get(mainAudio).stream;
        aStream.refused.add(StitchedAds.proxyKey(firstMaster));
        aStream.refused.add("mobile_feed");
        StitchedAds.rememberWarming(aStream, new StitchedAds.Backup(StitchedAds.PROXY_TYPE, StitchedAds.proxyKey(firstMaster),
                Master.read("#EXT-X-STREAM-INF:BANDWIDTH=160000,VIDEO=\"audio_only\"\n" + warmAudioProxy + "\n")));
        StitchedAds.rememberWarming(aStream, new StitchedAds.Backup("mobile_feed",
                Master.read("#EXT-X-STREAM-INF:BANDWIDTH=160000,VIDEO=\"audio_only\"\n" + warmAudioDirect + "\n")));
        answers.put(warmAudioProxy, PlaylistTest.media(10, 4001, "Amazon|1", "Amazon|2"));
        answers.put(warmAudioDirect, PlaylistTest.media(12, 4001, "live", "live", "live"));
        assertFalse("audio_only (height==0) rendition promotes warming session cleanly",
                played(mainAudio, PlaylistTest.media(4001, 4001, "Amazon|1", "Amazon|2")).contains("Amazon"));
        assertEquals("mobile_feed", aStream.backup.type);
    }

    @Test
    public void parallelHedgedMultiLaneEngineRunsFourConcurrentWorkersAndHandlesEveryDeadlineAndInterrupt() throws Exception {
        StitchedAds.Ready winner = new StitchedAds.Ready(
                new StitchedAds.Backup("embed", Master.read("")),
                new Master.Variant(FRONT_1080, "chunked", 1080, 6995582, "avc1"),
                Playlist.read(PlaylistTest.media(1, 100, "live")));
        List<String> profiles = Arrays.asList(StitchedAds.BACKUP_TYPES);

        // 1. Deterministic 4-lane parallel execution proof (impossible to pass if WORKERS < 4; zero timing flakiness!):
        //    All 4 lanes must enter opener concurrently and meet at a CountDownLatch(4) barrier before any lane can return.
        java.util.concurrent.CountDownLatch allFourInFlight = new java.util.concurrent.CountDownLatch(4);
        java.util.concurrent.atomic.AtomicBoolean allDaemon = new java.util.concurrent.atomic.AtomicBoolean(true);
        boolean[] parallelSkipped = {false};
        assertEquals(winner, StitchedAds.race(Arrays.asList("lane0", "lane1", "lane2", "lane3"), StitchedAds.now() + 5_000, 0, parallelSkipped, candidate -> {
            if (!Thread.currentThread().isDaemon()) allDaemon.set(false);
            allFourInFlight.countDown();
            try {
                if (!allFourInFlight.await(2_000, java.util.concurrent.TimeUnit.MILLISECONDS)) return null;
            } catch (InterruptedException woken) {
                Thread.currentThread().interrupt();
                return null;
            }
            return "lane3".equals(candidate) ? winner : null;
        }));
        assertTrue("parallel worker threads must be daemon threads", allDaemon.get());
        assertFalse(parallelSkipped[0]);

        // 2. Fast #0 winner within hedge window launches ZERO extra requests (deterministic: hedge = 10_000ms).
        java.util.concurrent.atomic.AtomicInteger fastCalls = new java.util.concurrent.atomic.AtomicInteger();
        boolean[] fastSkipped = {false};
        assertEquals(winner, StitchedAds.race(profiles, StitchedAds.now() + 10_000, 10_000, fastSkipped, c -> {
            fastCalls.incrementAndGet();
            return winner;
        }));
        assertEquals("winning lane #0 inside hedgeMillis never fires lanes #1..#8", 1, fastCalls.get());

        // Early null on lane #0 immediately collapses hedgeAt to 0 and opens sibling lanes without waiting for hedgeMillis!
        java.util.concurrent.CountDownLatch wave2Barrier = new java.util.concurrent.CountDownLatch(3);
        assertEquals(winner, StitchedAds.race(Arrays.asList("miss0", "w1", "w2", "w3"), StitchedAds.now() + 5_000, 10_000, new boolean[] {false}, c -> {
            if ("miss0".equals(c)) return null;
            wave2Barrier.countDown();
            try {
                if (!wave2Barrier.await(2_000, java.util.concurrent.TimeUnit.MILLISECONDS)) return null;
            } catch (InterruptedException woken) {
                Thread.currentThread().interrupt();
                return null;
            }
            return "w3".equals(c) ? winner : null;
        }));

        // 3. RuntimeException and Error in an opener propagate so Guard.failed self-repair is never swallowed; all-null returns null.
        try {
            StitchedAds.race(Arrays.asList("boom", "ok"), StitchedAds.now() + 5_000, 0, new boolean[] {false}, c -> {
                if ("boom".equals(c)) throw new IllegalStateException("unexpected bug");
                try { Thread.sleep(200); } catch (InterruptedException ignored) {}
                return winner;
            });
            throw new AssertionError("expected RuntimeException");
        } catch (IllegalStateException expected) {
            assertEquals("unexpected bug", expected.getMessage());
        }
        try {
            StitchedAds.race(Arrays.asList("err", "ok"), StitchedAds.now() + 5_000, 0, new boolean[] {false}, c -> {
                if ("err".equals(c)) throw new AssertionError("fatal linkage error");
                try { Thread.sleep(200); } catch (InterruptedException ignored) {}
                return winner;
            });
            throw new AssertionError("expected Error");
        } catch (AssertionError expected) {
            assertEquals("fatal linkage error", expected.getMessage());
        }
        assertNull(StitchedAds.race(Arrays.asList("a", "b", "c"), StitchedAds.now() + 5_000, 5, new boolean[] {false}, c -> null));

        // 4. Empty list, single-item list, pre-expired deadline, mid-hedge deadline expiry, active-lane deadline expiry, and interrupt exit!
        assertNull(StitchedAds.race(Collections.emptyList(), StitchedAds.now() + 1_000, 10, new boolean[] {false}, c -> winner));
        assertEquals(winner, StitchedAds.race(Collections.singletonList("only"), StitchedAds.now() + 1_000, 10, new boolean[] {false}, c -> winner));

        boolean[] preExpired = {false};
        assertNull(StitchedAds.race(Arrays.asList("a", "b"), StitchedAds.now() - 1, 10, preExpired, c -> winner));
        assertTrue(preExpired[0]);

        // Lane #0 finishes right after until -> inner hedge loop sees now() >= until, marks skipped[0]=true, active==0 breaks!
        boolean[] midExpired = {false};
        long midDeadline = StitchedAds.now() + 25;
        assertNull(StitchedAds.race(Arrays.asList("a", "b", "c", "d", "e"), midDeadline, 60_000, midExpired, c -> {
            while (StitchedAds.now() < midDeadline) Thread.yield();
            return "a".equals(c) ? null : winner;
        }));
        assertTrue(midExpired[0]);

        // Active lanes block on a latch past until while queued candidates remain -> pollDone times out at until and marks skipped[0]=true!
        java.util.concurrent.CountDownLatch blockPastUntil = new java.util.concurrent.CountDownLatch(1);
        boolean[] activeExpired = {false};
        try {
            assertNull(StitchedAds.race(profiles, StitchedAds.now() + 30, 0, activeExpired, c -> {
                try { blockPastUntil.await(5_000, java.util.concurrent.TimeUnit.MILLISECONDS); } catch (InterruptedException ignored) {}
                return winner;
            }));
            assertTrue(activeExpired[0]);
        } finally {
            blockPastUntil.countDown();
        }

        // Interrupt while race is blocked inside service.poll(...) exits immediately with skipped[0]=true and interrupt flag preserved (zero CPU spin!).
        java.util.concurrent.CountDownLatch laneStarted = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch holdForInterrupt = new java.util.concurrent.CountDownLatch(1);
        boolean[] interruptedSkipped = {false};
        Thread caller = Thread.currentThread();
        Thread interrupter = new Thread(() -> {
            try {
                if (laneStarted.await(2_000, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                    Thread.sleep(15);
                    caller.interrupt();
                }
            } catch (InterruptedException ignored) {
            }
        });
        interrupter.setDaemon(true);
        interrupter.start();
        try {
            assertNull(StitchedAds.race(Arrays.asList("a", "b"), StitchedAds.now() + 60_000, 60_000, interruptedSkipped, c -> {
                laneStarted.countDown();
                try { holdForInterrupt.await(5_000, java.util.concurrent.TimeUnit.MILLISECONDS); } catch (InterruptedException ignored) {}
                return winner;
            }));
            assertTrue("interrupt exits race immediately and marks skipped", interruptedSkipped[0]);
            assertTrue("interrupt flag is preserved", Thread.interrupted());
        } finally {
            holdForInterrupt.countDown();
            interrupter.join(1_000);
            Thread.interrupted();
        }

        // 5. promoteWarming sibling cancellation protection (720p wins while 1080p is mid-fetch),
        //    warming budget starvation protection (slow preceding proxy does not strike out healthy 1080p direct warming),
        //    open==null >600ms warming rescue, and zombie-lane Hop 2/3 & post-race sealing!
        java.util.concurrent.CountDownLatch iosInFlight = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch releaseIos = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch iosExited = new java.util.concurrent.CountDownLatch(1);
        try (ServerSocket warmServer = serveConcurrent((s, path, headers, postBody) -> {
            if (path.contains("/warm1080.m3u8")) {
                iosInFlight.countDown();
                try {
                    // Hold past 200ms client read timeout so cancelled sibling fails via SocketTimeoutException (InterruptedIOException)!
                    releaseIos.await(350, java.util.concurrent.TimeUnit.MILLISECONDS);
                } finally {
                    iosExited.countDown();
                }
                return;
            }
            if (path.contains("/slowproxy.m3u8")) {
                Thread.sleep(450);
                writeHttp(s, "200 OK", PlaylistTest.media(10, 100, "Amazon|1", "Amazon|2"));
                return;
            }
            if (path.contains("/slow700.m3u8")) {
                Thread.sleep(700);
                writeHttp(s, "200 OK", PlaylistTest.media(15, 100, "live", "live"));
                return;
            }
            iosInFlight.await(2_000, java.util.concurrent.TimeUnit.MILLISECONDS);
            writeHttp(s, "200 OK", PlaylistTest.media(10, 100, "live", "live"));
        })) {
            String warmBase = "http://127.0.0.1:" + warmServer.getLocalPort();
            String warm720Url = warmBase + "/warm720.m3u8";
            String warm1080Url = warmBase + "/warm1080.m3u8";
            String slowProxyWarmUrl = warmBase + "/slowproxy.m3u8";
            String slow700WarmUrl = warmBase + "/slow700.m3u8";

            StitchedAds.Stream warmStream = new StitchedAds.Stream("cohhcarnage", USHER, null);
            warmStream.refused.add("site-ios");
            StitchedAds.Rendition warmRend = new StitchedAds.Rendition(warmStream,
                    new Master.Variant(MAIN_1080, "chunked", 1080, 6995582, "avc1"));
            warmStream.warming.add(new StitchedAds.Backup("popout",
                    Master.read("#EXT-X-STREAM-INF:BANDWIDTH=3000000,RESOLUTION=1280x720,VIDEO=\"720p60\"\n" + warm720Url + "\n")));
            StitchedAds.Backup iosWarm = new StitchedAds.Backup("site-ios",
                    Master.read("#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + warm1080Url + "\n"));
            warmStream.warming.add(iosWarm);
            long savedWarmOpen = StitchedAds.openMillis;
            StitchedAds.openMillis = 200;
            try {
                StitchedAds.Ready midUpgrade = StitchedAds.cleanSession(warmRend);
                assertEquals("popout", midUpgrade.backup.type);
                // Let site-ios hit real SocketTimeoutException (InterruptedIOException -> timedOut == true) at 200ms after popout won:
                assertTrue(iosExited.await(2_000, java.util.concurrent.TimeUnit.MILLISECONDS));
                assertEquals("cancelled higher-res 1080p warming candidate is preserved for subsequent 720p -> 1080p upgrade",
                        1, warmStream.warming.size());
                assertEquals("site-ios", warmStream.warming.get(0).type);
                assertEquals("sibling win cancellation with InterruptedIOException adds 0 timeout strikes", 0, iosWarm.timeouts.get());
            } finally {
                StitchedAds.openMillis = savedWarmOpen;
                releaseIos.countDown();
            }

            // Preceding proxy consuming 450ms of the 600ms upgrade window (<300ms left) must NOT strike out healthy 700ms 1080p direct warming across 2 polls,
            // AND if the 360p open backup dies on the same poll right after the 600ms upgrade cap expired, checkedWarming is false so full openMillis rescues onto 700ms 1080p warming!
            io.github.sabopura.violatv.Fields.proxyUnchecked();
            io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, true);
            io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_WHEN, "ads_only");
            StitchedAds.Stream budgetStream = new StitchedAds.Stream("cohhcarnage", USHER, null);
            budgetStream.refused.add("proxy:as.luminous.dev");
            budgetStream.refused.add("site-ios");
            budgetStream.backup = new StitchedAds.Backup("autoplay",
                    Master.read("#EXT-X-STREAM-INF:BANDWIDTH=630000,RESOLUTION=640x360,VIDEO=\"360p30\"\n" + warm720Url + "\n"));
            StitchedAds.Backup proxyWarm = new StitchedAds.Backup(StitchedAds.PROXY_TYPE, "proxy:as.luminous.dev",
                    Master.read("#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + slowProxyWarmUrl + "\n"));
            StitchedAds.Backup direct700Warm = new StitchedAds.Backup("site-ios",
                    Master.read("#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + slow700WarmUrl + "\n"));
            StitchedAds.rememberWarming(budgetStream, proxyWarm);
            StitchedAds.rememberWarming(budgetStream, direct700Warm);
            StitchedAds.Rendition budgetRend = new StitchedAds.Rendition(budgetStream,
                    new Master.Variant(MAIN_1080, "chunked", 1080, 6995582, "avc1"));
            assertEquals("autoplay", StitchedAds.cleanSession(budgetRend).backup.type);
            assertEquals("autoplay", StitchedAds.cleanSession(budgetRend).backup.type);
            assertEquals("budget-starved 1080p direct warming got 0 timeout strikes", 0, direct700Warm.timeouts.get());
            assertTrue("healthy 1080p direct warming was NOT evicted after 2 proxy-starved polls", budgetStream.warming.contains(direct700Warm));
            // Now 360p autoplay open backup brings ads on the VERY SAME poll where 600ms upgradeUntil ran out of time ->
            // checkedWarming is false, so remaining openMillis budget rescues onto 700ms 1080p site-ios instead of 10s lockout!
            budgetStream.warming.remove(proxyWarm);
            for (String allTypes : StitchedAds.BACKUP_TYPES) budgetStream.refused.add(allTypes);
            io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, false);
            budgetStream.backup = new StitchedAds.Backup("autoplay",
                    Master.read("#EXT-X-STREAM-INF:BANDWIDTH=630000,RESOLUTION=640x360,VIDEO=\"360p30\"\n" + slowProxyWarmUrl + "\n"));
            StitchedAds.Ready samePollRescued = StitchedAds.cleanSession(budgetRend);
            assertEquals("expired 600ms upgrade + lost 360p open re-runs full-budget warming rescue on same poll",
                    "site-ios", samePollRescued.backup.type);
            assertEquals(0L, budgetStream.restUntil);
            assertNull("fetchWarming skips HTTP completely once won==true",
                    StitchedAds.fetchWarming(budgetStream, direct700Warm, "http://127.0.0.1:9/never",
                            StitchedAds.now() + 5_000, 100L, Thread.currentThread(), new java.util.concurrent.atomic.AtomicBoolean(true)));
        }

        // 5b. POOL saturation resilience (AbortPolicy + non-blocking active>0 poll + 1-at-a-time inline fallback when active==0):
        long waitIdlePool = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(2);
        while (StitchedAds.POOL.getActiveCount() > 0 && System.nanoTime() < waitIdlePool) Thread.yield();
        int maxPool = StitchedAds.POOL.getMaximumPoolSize();
        java.util.concurrent.CountDownLatch all15Parked = new java.util.concurrent.CountDownLatch(maxPool - 1);
        java.util.concurrent.CountDownLatch releaseParked = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch sixteenthParked = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch releaseSixteenth = new java.util.concurrent.CountDownLatch(1);
        List<java.util.concurrent.Future<?>> blockers = new ArrayList<>();
        try {
            for (int i = 0; i < maxPool - 1; i++) {
                blockers.add(StitchedAds.POOL.submit(() -> {
                    all15Parked.countDown();
                    try { releaseParked.await(5_000, java.util.concurrent.TimeUnit.MILLISECONDS); } catch (InterruptedException ignored) {}
                }));
            }
            assertTrue(all15Parked.await(2_000, java.util.concurrent.TimeUnit.MILLISECONDS));
            // Counterexample A (15/16 busy): c0 takes thread #16 and wins at 50ms while hedge=10ms tries to submit c1 onto a full pool ->
            // c1 is NOT run synchronously on the caller thread, so c0's win returns immediately!
            java.util.concurrent.atomic.AtomicInteger c1Calls = new java.util.concurrent.atomic.AtomicInteger();
            StitchedAds.Ready sat15 = StitchedAds.race(Arrays.asList("c0", "c1"), StitchedAds.now() + 2_000, 10, new boolean[] {false}, c -> {
                if ("c0".equals(c)) {
                    try { Thread.sleep(45); } catch (InterruptedException ignored) {}
                    return winner;
                }
                c1Calls.incrementAndGet();
                try { Thread.sleep(1_500); } catch (InterruptedException ignored) {}
                return null;
            });
            assertEquals(winner, sat15);
            assertEquals("rejected hedge lane c1 was never run synchronously while c0 was active", 0, c1Calls.get());

            // Counterexample B (16/16 busy): active==0 runs one candidate inline at a time and stops immediately once c1 wins (c2 untouched)!
            long waitFree16 = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(1);
            while (StitchedAds.POOL.getActiveCount() >= maxPool && System.nanoTime() < waitFree16) Thread.yield();
            blockers.add(StitchedAds.POOL.submit(() -> {
                sixteenthParked.countDown();
                try { releaseSixteenth.await(5_000, java.util.concurrent.TimeUnit.MILLISECONDS); } catch (InterruptedException ignored) {}
            }));
            assertTrue(sixteenthParked.await(2_000, java.util.concurrent.TimeUnit.MILLISECONDS));
            List<String> inlineTried = Collections.synchronizedList(new ArrayList<>());
            StitchedAds.Ready sat16 = StitchedAds.race(Arrays.asList("c0", "c1", "c2"), StitchedAds.now() + 2_000, 0, new boolean[] {false}, c -> {
                inlineTried.add(c);
                return "c1".equals(c) ? winner : null;
            });
            assertEquals(winner, sat16);
            assertEquals("16/16 saturated pool tries c0 (miss) then c1 (win) inline without touching c2",
                    Arrays.asList("c0", "c1"), inlineTried);
        } finally {
            releaseSixteenth.countDown();
            releaseParked.countDown();
            for (java.util.concurrent.Future<?> b : blockers) {
                try { b.get(2_000, java.util.concurrent.TimeUnit.MILLISECONDS); } catch (Exception ignored) {}
            }
        }

        // 6. openDirect aborts before Hop 2 / Hop 3 once won is set, tryDirectTypes seals won on timeout so late lanes never pollute refused/warming,
        //    and interrupted cleanSession returns null without NPE or Guard.failed!
        StitchedAds.Stream zStream = new StitchedAds.Stream("cohhcarnage", USHER, null);
        StitchedAds.Rendition zRend = new StitchedAds.Rendition(zStream,
                new Master.Variant(MAIN_1080, "chunked", 1080, 6995582, "avc1"));
        asked.clear();
        answers.put("gql:mobile_feed", token("Z_FEED"));
        answers.put(backupUsher("Z_FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
        answers.put(FEED_1080, PlaylistTest.media(20, 1001, "Amazon|1", "Amazon|2"));
        java.util.concurrent.atomic.AtomicBoolean alreadyWon = new java.util.concurrent.atomic.AtomicBoolean(true);
        assertNull(StitchedAds.openDirect(zStream, zRend, "mobile_feed", StitchedAds.now() + 5_000, alreadyWon));
        assertTrue("won=true before Hop 1 fires zero HTTPS requests", asked.isEmpty());

        HttpsOpener savedHttps = activeHttps;
        java.util.concurrent.atomic.AtomicBoolean winAfterHop1 = new java.util.concurrent.atomic.AtomicBoolean(false);
        activeHttps = u -> {
            if (u.toString().contains("gql.twitch.tv")) winAfterHop1.set(true);
            return mockHttpsConnection(u);
        };
        try {
            assertNull(StitchedAds.openDirect(zStream, zRend, "mobile_feed", StitchedAds.now() + 5_000, winAfterHop1));
            assertEquals("won=true right after Hop 1 skips Hop 2 usher and Hop 3 media",
                    Collections.singletonList("gql:mobile_feed"), asked);

            asked.clear();
            java.util.concurrent.atomic.AtomicBoolean winAfterHop2 = new java.util.concurrent.atomic.AtomicBoolean(false);
            activeHttps = u -> {
                if (u.toString().contains("usher.ttvnw.net")) winAfterHop2.set(true);
                return mockHttpsConnection(u);
            };
            assertNull(StitchedAds.openDirect(zStream, zRend, "mobile_feed", StitchedAds.now() + 5_000, winAfterHop2));
            assertEquals("won=true right after Hop 2 skips Hop 3 media", 2, asked.size());
            assertFalse(asked.contains(FEED_1080));

            // Post-race sealing: late lane finishing Hop 3 after race() exited (e.g. caller interrupted while now() < until, so all() succeeds!)
            // must NOT write to refused or warming because tryDirectTypes's finally sealed won=true!
            java.util.concurrent.CountDownLatch hop3Entered = new java.util.concurrent.CountDownLatch(1);
            java.util.concurrent.CountDownLatch releaseHop3 = new java.util.concurrent.CountDownLatch(1);
            java.util.concurrent.CountDownLatch hop3Disconnected = new java.util.concurrent.CountDownLatch(1);
            for (int i = 1; i < StitchedAds.BACKUP_TYPES.length; i++) zStream.refused.add(StitchedAds.BACKUP_TYPES[i]);
            zStream.refused.remove("site-ios");
            activeHttps = u -> {
                if (u.toString().equals(FEED_1080)) {
                    hop3Entered.countDown();
                    long parkEnd = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(2);
                    while (releaseHop3.getCount() > 0 && System.nanoTime() < parkEnd) {
                        try { releaseHop3.await(20, java.util.concurrent.TimeUnit.MILLISECONDS); } catch (InterruptedException ignored) {}
                    }
                    Thread.interrupted();
                    byte[] adMedia = answers.get(FEED_1080).getBytes(StandardCharsets.UTF_8);
                    return new java.net.HttpURLConnection(u) {
                        @Override public void connect() {}
                        @Override public void disconnect() { hop3Disconnected.countDown(); }
                        @Override public boolean usingProxy() { return false; }
                        @Override public int getResponseCode() { return 200; }
                        @Override public java.io.InputStream getInputStream() { return new java.io.ByteArrayInputStream(adMedia); }
                    };
                }
                return mockHttpsConnection(u);
            };
            Thread zCaller = Thread.currentThread();
            Thread zInterrupter = new Thread(() -> {
                try {
                    if (hop3Entered.await(2_000, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                        Thread.sleep(15);
                        zCaller.interrupt();
                    }
                } catch (InterruptedException ignored) {
                }
            });
            zInterrupter.setDaemon(true);
            zInterrupter.start();
            try {
                assertNull(StitchedAds.cleanSession(zRend));
                assertTrue(Thread.interrupted());
                zStream.refused.clear();
                zStream.warming.clear();
                releaseHop3.countDown();
                assertTrue(hop3Disconnected.await(2_000, java.util.concurrent.TimeUnit.MILLISECONDS));
                Thread.sleep(25);
                assertFalse("sealed post-race zombie lane never writes mobile_feed back into refused", zStream.refused.contains("mobile_feed"));
                assertTrue("sealed post-race zombie lane never writes into warming", zStream.warming.isEmpty());
            } finally {
                releaseHop3.countDown();
                zInterrupter.join(1_000);
                Thread.interrupted();
            }

            // Interrupted cleanSession (both pre-interrupted and interrupted mid-promoteWarming with active 360p open + 2 warming + customProxy)
            // never destroys stream.backup / stream.warming / proxy health, never sets restUntil, and never marks ADS_STITCHED failed (G4)!
            boolean[] allSubmittedSkipped = new boolean[1];
            long allDeadline = StitchedAds.now() + 25;
            assertNull(StitchedAds.race(Arrays.asList("a", "b"), allDeadline, 0, allSubmittedSkipped, c -> {
                if ("a".equals(c)) return null;
                while (StitchedAds.now() < allDeadline) Thread.yield();
                return null;
            }));
            assertTrue("all-submitted wave expiring on final lane marks skipped[0]=true", allSubmittedSkipped[0]);

            zStream.restUntil = 0;
            zStream.refused.clear();
            Thread.currentThread().interrupt();
            try {
                assertNull(StitchedAds.cleanSession(zRend));
                assertEquals(0L, zStream.restUntil);
                assertFalse(Guard.failed(Features.ADS_STITCHED));
            } finally {
                Thread.interrupted();
            }

            io.github.sabopura.violatv.Fields.proxyUnchecked();
            io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, true);
            io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_WHEN, "ads_only");
            io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "custom");
            String customUrl = "https://int-proxy.example/live/cohhcarnage";
            io.github.sabopura.violatv.core.Switches.list(Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS, "https://int-proxy.example/live/$channel");
            PlaylistProxy.note(customUrl, true, StitchedAds.now());
            java.util.concurrent.CountDownLatch warmBothInFlight = new java.util.concurrent.CountDownLatch(2);
            java.util.concurrent.CountDownLatch reloadInFlight = new java.util.concurrent.CountDownLatch(1);
            java.util.concurrent.CountDownLatch releaseHangSock = new java.util.concurrent.CountDownLatch(1);
            try (ServerSocket hangSock = serveConcurrent((s, path, headers, postBody) -> {
                if (path.contains("/reload.m3u8")) reloadInFlight.countDown();
                else warmBothInFlight.countDown();
                releaseHangSock.await(2_000, java.util.concurrent.TimeUnit.MILLISECONDS);
            })) {
                String hangUrlA = "http://127.0.0.1:" + hangSock.getLocalPort() + "/hangA.m3u8";
                String hangUrlB = "http://127.0.0.1:" + hangSock.getLocalPort() + "/hangB.m3u8";
                String reloadUrl = "http://127.0.0.1:" + hangSock.getLocalPort() + "/reload.m3u8";

                StitchedAds.Backup active360 = new StitchedAds.Backup("autoplay",
                        Master.read("#EXT-X-STREAM-INF:BANDWIDTH=630000,RESOLUTION=640x360,VIDEO=\"360p30\"\n" + PBYP_360 + "\n"));
                StitchedAds.Backup warmA = new StitchedAds.Backup("site-ios",
                        Master.read("#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + hangUrlA + "\n"));
                StitchedAds.Backup warmB = new StitchedAds.Backup("site-ps5",
                        Master.read("#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + hangUrlB + "\n"));
                // Pre-load timeouts=1 so ANY false strike when real HttpURLConnection wakes up at readTimeout (now() >= until) would evict!
                warmA.timeouts.set(1);
                warmB.timeouts.set(1);
                zStream.backup = active360;
                zStream.warming.clear();
                zStream.warming.add(warmA);
                zStream.warming.add(warmB);
                long savedIntOpen = StitchedAds.openMillis;
                StitchedAds.openMillis = 120;
                Thread mainCaller = Thread.currentThread();
                Thread midInterrupter = new Thread(() -> {
                    try {
                        if (warmBothInFlight.await(2_000, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                            Thread.sleep(15);
                            mainCaller.interrupt();
                        }
                    } catch (InterruptedException ignored) {
                    }
                });
                midInterrupter.setDaemon(true);
                midInterrupter.start();
                try {
                    assertNull(StitchedAds.cleanSession(zRend));
                    assertTrue("caller interrupt flag preserved on exit", Thread.interrupted());
                    // Wait past the 120ms real socket readTimeout so both real HttpURLConnection workers wake up at now() >= until!
                    Thread.sleep(160);
                    assertEquals("interrupted upgrade check must NOT drop active 360p backup", active360, zStream.backup);
                    assertEquals("real-socket readTimeout after caller interrupt must NOT evict warming candidates",
                            2, zStream.warming.size());
                    assertEquals("no false timeout strike added after caller interrupt", 1, warmA.timeouts.get());
                    assertEquals("no false timeout strike added after caller interrupt", 1, warmB.timeouts.get());

                    // Also verify ongoing reload of an active 1080p backup preserves stream.backup when caller is interrupted mid-reload!
                    StitchedAds.Backup active1080 = new StitchedAds.Backup("site-ios",
                            Master.read("#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + reloadUrl + "\n"));
                    zStream.backup = active1080;
                    zStream.warming.clear();
                    Thread reloadInterrupter = new Thread(() -> {
                        try {
                            if (reloadInFlight.await(2_000, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                                Thread.sleep(15);
                                mainCaller.interrupt();
                            }
                        } catch (InterruptedException ignored) {
                        }
                    });
                    reloadInterrupter.setDaemon(true);
                    reloadInterrupter.start();
                    assertNull(StitchedAds.cleanSession(zRend));
                    assertTrue("caller interrupt flag preserved after interrupted reload", Thread.interrupted());
                    assertEquals("interrupted ongoing reload must NOT drop active 1080p backup", active1080, zStream.backup);
                    reloadInterrupter.join(1_000);
                } finally {
                    StitchedAds.openMillis = savedIntOpen;
                    releaseHangSock.countDown();
                    midInterrupter.join(1_000);
                }
            }

            try {
                StitchedAds.Backup warmA = new StitchedAds.Backup("site-ios",
                        Master.read("#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FRONT_1080 + "\n"));
                // Also test open==null interrupted right before tryProxies (and proxy warming loop interruption): custom proxy is neither marked refused nor marked down!
                zStream.backup = null;
                zStream.warming.clear();
                zStream.refused.clear();
                zStream.refused.add(StitchedAds.proxyKey(customUrl));
                zStream.refused.add("site-ios");
                zStream.warming.add(new StitchedAds.Backup(StitchedAds.PROXY_TYPE, StitchedAds.proxyKey(customUrl),
                        Master.read("#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FRONT_1080 + "\n")));
                zStream.warming.add(warmA);
                activeHttps = u -> {
                    Thread.currentThread().interrupt();
                    throw new java.io.InterruptedIOException("caller interrupted");
                };
                assertNull(StitchedAds.cleanSession(zRend));
                assertTrue(Thread.interrupted());
                assertEquals("proxy + direct warming preserved on caller interruption", 2, zStream.warming.size());
                assertEquals(0L, zStream.restUntil);

                // Direct tryProxies interruption check via customProxy with 2 entries where entry #1 interrupts caller before entry #2:
                io.github.sabopura.violatv.core.Switches.list(Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS,
                        "https://int-proxy.example/live/$channel",
                        "https://int-proxy2.example/live/$channel");
                String customUrl2 = "https://int-proxy2.example/live/cohhcarnage";
                PlaylistProxy.note(customUrl, true, StitchedAds.now());
                PlaylistProxy.note(customUrl2, true, StitchedAds.now());
                zStream.warming.clear();
                zStream.refused.clear();
                activeHttps = u -> {
                    if (u.toString().equals(customUrl)) {
                        Thread.currentThread().interrupt();
                        throw new IOException(customUrl + " answered 404");
                    }
                    return mockHttpsConnection(u);
                };
                assertNull(StitchedAds.cleanSession(zRend));
                assertTrue(Thread.interrupted());
                assertFalse("interrupted tryProxies stops before contacting custom proxy #2",
                        zStream.refused.contains(StitchedAds.proxyKey(customUrl2)));
            } finally {
                Thread.interrupted();
                io.github.sabopura.violatv.core.Switches.list(Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS);
                io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, false);
            }
        } finally {
            activeHttps = savedHttps;
        }
    }

    @Test
    public void fold7ColdPrerollWarmingSurvivesTenSecondRestExpiryConcurrentPollsAndPreloadMasterHandoff() throws Exception {
        // 1. Fold7 kato_junichi0817 cold-start regression:
        //    When a 15s cold preroll outlasts REST_MILLIS (10s), expiring restUntil at t=10s must keep active warming keys in refused
        //    (so warming sessions are NOT re-opened cold on GQL) and promoteWarming must NEVER wipe stream.warming even if refused is empty
        //    or a concurrent second rendition (ABR/preload) polls while parallel openDirect lanes are mid-flight!
        String main360 = "https://apn11.playlist.ttvnw.net/v1/playlist/main360.m3u8";
        played(USHER, MAIN_MASTER);
        answers.put("gql:mobile_feed", token("FEED"));
        answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
        answers.put(FEED_1080, PlaylistTest.media(700, 8001, "Amazon|1", "Amazon|2"));
        answers.put("gql:site-ios", token("IOS"));
        answers.put(backupUsher("IOS"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FRONT_1080 + "\n");
        answers.put(FRONT_1080, PlaylistTest.media(710, 8001, "Amazon|1", "Amazon|2"));

        // Poll 1 (t = 0s): both 1080p direct sessions start their 15s cold preroll -> enter warming, restUntil = t + 10s.
        assertTrue(played(MAIN_1080, PlaylistTest.media(8001, 8001, "Amazon|1", "Amazon|2")).contains("Amazon"));
        StitchedAds.Stream stream = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
        assertEquals(2, stream.warming.size());
        assertTrue(stream.restUntil > StitchedAds.now());

        // Poll at t = 10s (restUntil expired, 2s before 15s preroll clears at t = 12s!), WITH a concurrent second rendition polling
        // while parallel openDirect is in-flight AND even if refused is emptied:
        asked.clear();
        stream.restUntil = StitchedAds.now() - 1;
        java.util.concurrent.CountDownLatch popoutInFlight = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch concurrentDone = new java.util.concurrent.CountDownLatch(1);
        Thread concurrentAbrPoll = new Thread(() -> {
            try {
                if (popoutInFlight.await(2_000, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                    StitchedAds.cleanSession(StitchedAds.RENDITIONS.get(main360));
                }
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            } finally {
                concurrentDone.countDown();
            }
        });
        concurrentAbrPoll.setDaemon(true);
        concurrentAbrPoll.start();
        Request tenSecPoll = play(MAIN_1080, PlaylistTest.media(8002, 8002, "Amazon|2", "Amazon|3").getBytes(StandardCharsets.UTF_8), u -> {
            if (u.toString().contains("gql.twitch.tv")) {
                popoutInFlight.countDown();
                try { concurrentDone.await(2_000, java.util.concurrent.TimeUnit.MILLISECONDS); } catch (InterruptedException ignored) {}
            }
            return mockHttpsConnection(u);
        });
        concurrentAbrPoll.join(2_000);
        assertTrue(new String(tenSecPoll.body.toByteArray(), StandardCharsets.UTF_8).contains("Amazon"));
        assertFalse("already-warming mobile_feed is NOT re-opened cold at t=10s", asked.contains("gql:mobile_feed"));
        assertFalse("already-warming site-ios is NOT re-opened cold at t=10s", asked.contains("gql:site-ios"));
        assertTrue("non-warming popout WAS retried at t=10s", asked.contains("gql:popout"));
        assertEquals("concurrent rendition poll during t=10s retry window NEVER wipes 10s-warmed sessions", 2, stream.warming.size());

        // Even if refused is completely empty (e.g. after a transient network drop at t=10s), promoteWarming at t=12s still promotes!
        stream.refused.clear();
        answers.put(FEED_1080, PlaylistTest.media(700, 8001, "Amazon|1", "Amazon|2", "live", "live"));
        String twelveSecRescue = played(MAIN_1080, PlaylistTest.media(8003, 8003, "Amazon|3", "Amazon|4"));
        assertFalse("15s preroll promotes to 1080p at t=12s even after empty refused", twelveSecRescue.contains("Amazon"));
        assertEquals("mobile_feed", stream.backup.type);
        // Sub-2s IVS reload 1.3s after warming promotion (before Twitch publishes 8005, while old ads 8001..8002 remain in 30s window)
        // MUST keep mobile_feed alive instead of dropping it with "backup lost"!
        String subTwoSecReload = played(MAIN_1080, PlaylistTest.media(8003, 8003, "Amazon|3", "Amazon|4"));
        assertFalse("sub-2s reload on promoted warming backup stays on 1080p backup without dropping back to ads",
                subTwoSecReload.contains("Amazon"));
        assertEquals("mobile_feed", stream.backup.type);
        assertFalse("ad-free proxy stays opt-in by default so no channel or IP leaves Twitch unasked",
                Features.DEFAULT_ON[Features.ADS_PLAYLIST_PROXY]);
        assertEquals("ads_only", Features.CHOICE_DEFAULT[Features.CHOICE_ADS_PLAYLIST_PROXY_WHEN]);

        // 2. PreloadStore (/api/v2/channel/hls/) -> full-player (/api/channel/hls/) master handoff preserves warming & open backup
        //    within HANDOFF_MILLIS (30s), drops stale streams past HANDOFF_MILLIS, and caps STREAMS at 16 channels!
        reset();
        asked.clear();
        answers.clear();
        String preloadUsher = "https://usher.ttvnw.net/api/v2/channel/hls/cohhcarnage.m3u8?allow_source=true&token=PRE&sig=s1";
        played(preloadUsher, MAIN_MASTER);
        answers.put("gql:mobile_feed", token("FEED"));
        answers.put("https://usher.ttvnw.net/api/v2/channel/hls/cohhcarnage.m3u8?allow_source=true&token=FEED&sig=sFEED&play_session_id=new",
                "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
        answers.put(FEED_1080, PlaylistTest.media(800, 9001, "Amazon|1", "Amazon|2"));
        assertTrue(played(MAIN_1080, PlaylistTest.media(9001, 9001, "Amazon|1", "Amazon|2")).contains("Amazon"));
        assertEquals(1, StitchedAds.RENDITIONS.get(MAIN_1080).stream.warming.size());

        // Full player opens /api/channel/hls/cohhcarnage.m3u8 right after preload; warming session carries over and promotes with 0 GQL asks!
        asked.clear();
        answers.put(FEED_1080, PlaylistTest.media(800, 9001, "Amazon|1", "Amazon|2", "live", "live"));
        played(USHER, MAIN_MASTER);
        String handedOff = played(MAIN_1080, PlaylistTest.media(9002, 9002, "Amazon|2", "Amazon|3"));
        assertFalse("warming session from feed preload promotes immediately on full player open", handedOff.contains("Amazon"));
        assertFalse("handoff needed zero new GQL token requests", asked.contains("gql:mobile_feed"));
        assertEquals("mobile_feed", StitchedAds.RENDITIONS.get(MAIN_1080).stream.backup.type);

        // Expired handoff (>= HANDOFF_MILLIS) does NOT carry stale backup/warming, and STREAMS stays bounded at 16 entries.
        StitchedAds.RENDITIONS.get(MAIN_1080).stream.activeAt -= StitchedAds.HANDOFF_MILLIS;
        played(USHER, MAIN_MASTER);
        assertNull("expired previous stream does not hand off stale backup", StitchedAds.RENDITIONS.get(MAIN_1080).stream.backup);
        for (int ch = 0; ch < 17; ch++) {
            played("https://usher.ttvnw.net/api/channel/hls/chan_" + ch + ".m3u8?allow_source=true",
                    "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080\nhttps://apn11.playlist.ttvnw.net/v1/playlist/c" + ch + ".m3u8\n");
        }
        assertEquals(16, StitchedAds.STREAMS.size());

        // 3. IVS request cancellation (thread interrupt during served()) leaves Rendition sequence & adServed untouched,
        //    and a break rescued at live sequence 0 stamps source-live-0 on segment 0 (not segment 1)!
        reset();
        played(USHER, MAIN_MASTER);
        StitchedAds.Rendition zeroSeqRend = StitchedAds.RENDITIONS.get(MAIN_1080);
        zeroSeqRend.noteAdServed(true);
        String zeroLive = zeroSeqRend.serve(Playlist.read(PlaylistTest.media(0, 0, "live", "live")), 1080, "avc1", true);
        assertTrue("live cue at sequence 0 must land on segment 0, not segment 1", zeroLive.contains("ID=\"source-live-0\""));
        assertFalse(zeroLive.contains("ID=\"source-live-1\""));

        reset();
        played(USHER, MAIN_MASTER);
        StitchedAds.Rendition cancelledRend = StitchedAds.RENDITIONS.get(MAIN_1080);
        Thread.currentThread().interrupt();
        try {
            assertNull(StitchedAds.served(cancelledRend, Playlist.read(PlaylistTest.media(9500, 9500, "Amazon|1", "Amazon|2"))));
            assertFalse("cancelled poll must not mark adServed", cancelledRend.adServed);
            assertEquals("cancelled poll must not advance served sequence", -1L, cancelledRend.served);
        } finally {
            Thread.interrupted();
        }

        // 4. Short remaining poll budget (< TIMEOUT_MILLIS) cutting proxy Hop 1 or Hop 2 neither falsely marks the proxy host down
        //    for 5 minutes nor discards Hop 1's fetched Master (saving it in warming for instant Poll #2 rescue)!
        reset();
        io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, true);
        played(USHER, MAIN_MASTER);
        StitchedAds.Rendition proxyRend = StitchedAds.RENDITIONS.get(MAIN_1080);
        String lumMaster = "https://as.luminous.dev/live/cohhcarnage" + PlaylistProxy.QUERY;
        String lumMedia = "https://eun12.playlist.ttvnw.net/v1/playlist/lum1080.m3u8";
        try (MockedStatic<StitchedAds> net = mockStatic(StitchedAds.class, CALLS_REAL_METHODS)) {
            // Hop 1 cut short by tight poll deadline (< TIMEOUT_MILLIS): NOT marked down, NOT kept in refused!
            long tight1 = StitchedAds.now() + 20L;
            net.when(() -> StitchedAds.fetchText(org.mockito.ArgumentMatchers.eq(lumMaster), org.mockito.ArgumentMatchers.isNull(),
                    org.mockito.ArgumentMatchers.anyInt(), org.mockito.ArgumentMatchers.anyLong())).thenAnswer(inv -> {
                while (StitchedAds.now() < tight1) Thread.yield();
                throw new java.net.SocketTimeoutException("Read timed out");
            });
            assertNull(StitchedAds.proxySession(proxyRend.stream, proxyRend, lumMaster, tight1));
            assertFalse("tight poll deadline on Hop 1 must not falsely mark proxy down for 5 minutes",
                    PlaylistProxy.down(lumMaster, StitchedAds.now()));
            assertFalse("tight poll deadline on Hop 1 must not leave proxy key refused",
                    proxyRend.stream.refused.contains(StitchedAds.proxyKey(lumMaster)));

            // Hop 1 succeeds, Hop 2 cut short by tight poll deadline (< TIMEOUT_MILLIS): Master saved in warming for Poll #2!
            long tight2 = StitchedAds.now() + 30L;
            net.when(() -> StitchedAds.fetchText(org.mockito.ArgumentMatchers.eq(lumMaster), org.mockito.ArgumentMatchers.isNull(),
                    org.mockito.ArgumentMatchers.anyInt(), org.mockito.ArgumentMatchers.anyLong())).thenReturn(
                    "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080\n" + lumMedia + "\n");
            net.when(() -> StitchedAds.fetchText(org.mockito.ArgumentMatchers.eq(lumMedia), org.mockito.ArgumentMatchers.isNull(),
                    org.mockito.ArgumentMatchers.anyInt(), org.mockito.ArgumentMatchers.anyLong())).thenAnswer(inv -> {
                while (StitchedAds.now() < tight2) Thread.yield();
                throw new java.net.SocketTimeoutException("Read timed out");
            });
            assertNull(StitchedAds.proxySession(proxyRend.stream, proxyRend, lumMaster, tight2));
            assertEquals("Hop 2 poll-budget cut retains Hop 1 Master in warming for instant Poll #2 rescue",
                    1, proxyRend.stream.warming.size());
            assertEquals(StitchedAds.proxyKey(lumMaster), proxyRend.stream.warming.get(0).key);

            // Genuine broken media playlist (non-timeout error while time remains) is NOT added to warming.
            proxyRend.stream.warming.clear();
            proxyRend.stream.refused.clear();
            long ample = StitchedAds.now() + StitchedAds.TIMEOUT_MILLIS + 2_000L;
            net.when(() -> StitchedAds.fetchText(org.mockito.ArgumentMatchers.eq(lumMedia), org.mockito.ArgumentMatchers.isNull(),
                    org.mockito.ArgumentMatchers.anyInt(), org.mockito.ArgumentMatchers.anyLong())).thenThrow(new IOException("answered 502"));
            assertNull(StitchedAds.proxySession(proxyRend.stream, proxyRend, lumMaster, ample));
            assertTrue(proxyRend.stream.warming.isEmpty());
        } finally {
            io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, false);
            io.github.sabopura.violatv.Fields.proxyUnchecked();
        }

        // 5. Malformed external playlist (#EXT-X-MEDIA-SEQUENCE overflowing 64-bit Long) on an open backup OR warming
        //    session is evicted/dropped cleanly without tripping Guard.failed(ADS_STITCHED)!
        io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, true);
        try {
            String overflowM3u8 = "#EXTM3U\n#EXT-X-MEDIA-SEQUENCE:99999999999999999999\n#EXTINF:2.000,live\nhttps://x/1.ts\n";
            Master lumParsed = Master.read("#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080\n" + lumMedia + "\n");
            StitchedAds.Backup badBackup = new StitchedAds.Backup(StitchedAds.PROXY_TYPE, StitchedAds.proxyKey(lumMaster), lumParsed);
            proxyRend.stream.backup = badBackup;
            proxyRend.stream.warming.add(badBackup);
            answers.put(lumMedia, overflowM3u8);
            assertTrue(played(MAIN_1080, PlaylistTest.media(9600, 9600, "Amazon|1", "Amazon|2")).contains("Amazon"));
            assertFalse("malformed external playlist must never kill ADS_STITCHED", Guard.failed(Features.ADS_STITCHED));
            assertNull("malformed open backup is dropped cleanly", proxyRend.stream.backup);
            assertTrue("malformed warming entry is evicted cleanly", proxyRend.stream.warming.isEmpty());
        } finally {
            io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, false);
            io.github.sabopura.violatv.Fields.proxyUnchecked();
        }
    }

    @Test
    public void theBridgesReadNothingUntilThePatchFillsThem() {
        assertNull(StitchedAds.urlOf("request"));
        assertNull(StitchedAds.lockOf("request"));
        assertFalse(StitchedAds.cancelled("request"));

        // Also verify parallel warming proxy promotion, warming proxy retention across !ads, and primary-proxy racing when direct types are all refused.
        played(USHER, MAIN_MASTER);
        StitchedAds.Rendition rend = StitchedAds.RENDITIONS.get(MAIN_1080);
        io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, true);
        io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_WHEN, "ads_only");
        io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "luminous_asia");
        try {
            String p1Media = "https://euc11.playlist.ttvnw.net/v1/playlist/p1.m3u8";
            String p2Media = "https://euc11.playlist.ttvnw.net/v1/playlist/p2.m3u8";
            StitchedAds.Backup w1 = new StitchedAds.Backup(StitchedAds.PROXY_TYPE, "proxy:https://as.luminous.dev",
                    Master.read("#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080\n" + p1Media + "\n"));
            StitchedAds.Backup w2 = new StitchedAds.Backup(StitchedAds.PROXY_TYPE, "proxy:https://eu.luminous.dev",
                    Master.read("#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080\n" + p2Media + "\n"));
            StitchedAds.rememberWarming(rend.stream, w1);
            StitchedAds.rememberWarming(rend.stream, w2);
            // !ads preserves active warming proxy sessions and their refusal keys so they aren't re-opened cold.
            played(MAIN_1080, PlaylistTest.media(100, 100, "live", "live"));
            assertEquals(2, rend.stream.warming.size());
            assertTrue(rend.stream.refused.contains(w1.key) && rend.stream.refused.contains(w2.key));

            // Parallel warming poll promotes w2 immediately even while w1 still carries only ads!
            answers.put(p1Media, PlaylistTest.media(200, 102, "Amazon|1", "Amazon|2"));
            answers.put(p2Media, PlaylistTest.media(300, 102, "Amazon|1", "live", "live"));
            assertFalse(played(MAIN_1080, PlaylistTest.media(102, 102, "Amazon|1", "Amazon|2")).contains("Amazon"));
            assertEquals(w2.key, rend.stream.backup.key);

            // Direct types all refused + single remaining unrefused preset proxy exercises directTypes.isEmpty() in tryFullCandidates.
            rend.stream.backup = null;
            rend.stream.warming.clear();
            rend.stream.refused.clear();
            for (int i = 0; i < StitchedAds.FULL_PICTURE_TYPES; i++) rend.stream.refused.add(StitchedAds.BACKUP_TYPES[i]);
            rend.stream.refused.add("proxy:https://as.luminous.dev");
            rend.stream.refused.add("proxy:https://eu.luminous.dev");
            String perfMaster = "https://lb-as.cdn-perfprod.com/live/cohhcarnage" + PlaylistProxy.QUERY;
            String perfMedia = "https://euc11.playlist.ttvnw.net/v1/playlist/perf_only.m3u8";
            answers.put(perfMaster, "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080\n" + perfMedia + "\n");
            answers.put(perfMedia, PlaylistTest.media(400, 105, "live", "live"));
            assertFalse(played(MAIN_1080, PlaylistTest.media(105, 105, "Amazon|1", "Amazon|2")).contains("Amazon"));
            assertEquals("proxy:https://lb-as.cdn-perfprod.com", rend.stream.backup.key);

            // H3: Switching from preset to Custom URL mid-stream evicts disallowed preset backup/warming sessions in !ads,
            // cleanSession, and promoteWarming without ever contacting the old preset host.
            StitchedAds.rememberWarming(rend.stream, w1);
            io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "custom");
            io.github.sabopura.violatv.core.Switches.list(Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS, "https://my-private.example/live/$channel");
            played(MAIN_1080, PlaylistTest.media(106, 106, "live", "live"));
            assertNull("old preset backup is evicted on !ads after switching to custom URL", rend.stream.backup);
            assertTrue("old preset warming is evicted on !ads after switching to custom URL", rend.stream.warming.isEmpty());

            // Also verify cleanSession & promoteWarming evict disallowed/variant-less proxy entries directly if changed mid-break,
            // and H4: an expired warming proxy evicted by fetchWarming removes its key from stream.refused so it is re-fetched fresh!
            rend.stream.backup = new StitchedAds.Backup(StitchedAds.PROXY_TYPE, "proxy:https://as.luminous.dev", w1.master);
            StitchedAds.rememberWarming(rend.stream, w2);
            rend.stream.refused.add(w2.key);
            String customMaster = "https://my-private.example/live/cohhcarnage";
            String customExpiredMedia = "https://my-private.example/playlist/expired.m3u8";
            String customFreshMedia = "https://my-private.example/playlist/fresh.m3u8";
            StitchedAds.Backup customWarm = new StitchedAds.Backup(StitchedAds.PROXY_TYPE, "proxy:https://my-private.example",
                    Master.read("#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080\n" + customExpiredMedia + "\n"));
            StitchedAds.Backup customNoVariant = new StitchedAds.Backup(StitchedAds.PROXY_TYPE, "proxy:https://my-private.example:8443",
                    Master.read("#EXTM3U\n"));
            io.github.sabopura.violatv.core.Switches.list(Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS,
                    "https://my-private.example/live/$channel", "https://my-private.example:8443/live/$channel");
            StitchedAds.rememberWarming(rend.stream, customWarm);
            StitchedAds.rememberWarming(rend.stream, customNoVariant);
            rend.stream.refused.add(customWarm.key);
            rend.stream.refused.add(customNoVariant.key);
            // customExpiredMedia is missing from answers -> 404 eviction in fetchWarming clears customWarm.key from refused,
            // allowing cleanSession to immediately re-open customMaster fresh on the very same break!
            answers.put(customMaster, "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080\n" + customFreshMedia + "\n");
            answers.put(customFreshMedia, PlaylistTest.media(500, 108, "live", "live"));
            answers.put("https://my-private.example:8443/live/cohhcarnage", "#EXTM3U\n");
            assertFalse("expired warming custom proxy is evicted from refused and re-opened fresh on the same break",
                    played(MAIN_1080, PlaylistTest.media(108, 108, "Amazon|1", "Amazon|2")).contains("Amazon"));
            assertEquals("proxy:https://my-private.example", rend.stream.backup.key);
            assertFalse(rend.stream.refused.contains(w2.key));
            assertFalse(rend.stream.refused.contains(customNoVariant.key));
        } finally {
            io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, false);
            io.github.sabopura.violatv.Fields.proxyUnchecked();
        }
    }

    @Test
    public void aTrailingQualityPollDoesNotDiscardAnotherQualitysWarmingSession() {
        String main360 = "https://apn11.playlist.ttvnw.net/v1/playlist/main360.m3u8";
        played(USHER, MAIN_MASTER);
        answers.put("gql:mobile_feed", token("FEED"));
        answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
        answers.put(FEED_1080, PlaylistTest.media(10, 1000, "Amazon|1", "Amazon|2"));
        assertTrue(played(MAIN_1080, PlaylistTest.media(1000, 1000, "Amazon|1", "Amazon|2")).contains("Amazon"));
        asked.clear();
        String trailing = PlaylistTest.media(997, 997, "live", "live", "live");
        assertEquals(trailing, played(main360, trailing));
        answers.remove("gql:mobile_feed");
        answers.put(FEED_1080, PlaylistTest.media(11, 1001, "Amazon|2", "live", "live"));
        String rescued = played(MAIN_1080, PlaylistTest.media(1001, 1001, "Amazon|2", "Amazon|3"));
        assertTrue(rescued.contains("segment/live1003.ts"));
        assertFalse(rescued.contains("Amazon"));
        assertEquals(Collections.singletonList(FEED_1080), asked);
    }

    @Test
    public void aRegressingBackupEdgeGivesWayToTheNextLiveSession() {
        played(USHER, MAIN_MASTER);
        answers.put("gql:mobile_feed", token("FEED"));
        answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
        answers.put(FEED_1080, PlaylistTest.media(20, 1001, "live", "live", "live", "live"));
        assertTrue(played(MAIN_1080, PlaylistTest.media(1001, 1001, "Amazon|1", "Amazon|2")).contains("segment/live1004.ts"));
        answers.put(FEED_1080, PlaylistTest.media(19, 1000, "live", "live", "live"));
        answers.put("gql:frontpage", token("FRONT"));
        answers.put(backupUsher("FRONT"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FRONT_1080 + "\n");
        answers.put(FRONT_1080, PlaylistTest.media(77, 1003, "live", "live", "live"));
        String advanced = played(MAIN_1080, PlaylistTest.media(1004, 1004, "Amazon|4", "Amazon|5"));
        assertTrue(advanced.contains("segment/live1005.ts"));
        assertFalse(advanced.contains("Amazon"));
    }

    @Test
    public void oneMalformedMainResponseDoesNotDisableAvoidanceForTheNextBreak() {
        String tooBig = "999999999999999999999999";
        String malformedMaster = MAIN_MASTER.replace("6995582", tooBig);
        assertEquals(malformedMaster, played(USHER, malformedMaster));
        assertFalse(Guard.failed(Features.ADS_STITCHED));
        assertTrue(StitchedAds.RENDITIONS.containsKey("https://apn11.playlist.ttvnw.net/v1/playlist/main360.m3u8"));
        assertEquals(MAIN_MASTER, played(USHER, MAIN_MASTER));
        String malformedMedia = "#EXTM3U\n#EXT-X-MEDIA-SEQUENCE:" + tooBig + "\n#EXTINF:2.0,live\nhttps://edge.ttvnw.net/1.ts\n";
        assertEquals(malformedMedia, played(MAIN_1080, malformedMedia));
        assertFalse(Guard.failed(Features.ADS_STITCHED));
        byte[] brokenGzip = {(byte) 0x1f, (byte) 0x8b, 0};
        assertArrayEquals(brokenGzip, play(MAIN_1080, brokenGzip).body.toByteArray());
        assertFalse(Guard.failed(Features.ADS_STITCHED));
        answers.put("gql:mobile_feed", token("FEED"));
        answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
        answers.put(FEED_1080, PlaylistTest.media(20, 1001, "live", "live"));
        String rescued = played(MAIN_1080, PlaylistTest.media(1001, 1001, "Amazon|1", "Amazon|2"));
        assertTrue(rescued.contains("segment/live1002.ts"));
        assertFalse(rescued.contains("Amazon"));
    }

    @Test
    public void anOpenCustomPlaylistTracksRelativeMediaEvenWithoutAnExtension() {
        io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, true);
        io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "custom");
        io.github.sabopura.violatv.core.Switches.list(Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS, "https://custom.example/live/{channel}");
        String url = "https://custom.example/live/cohhcarnage";
        io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_WHEN, PlaylistProxy.WHEN_ALWAYS);
        String master = MAIN_MASTER.replace(MAIN_1080, "../video/1080");
        activeHttps = this::mockHttpsConnection;
        answers.put(url, master);
        Request request = new Request(USHER);
        try (MockedStatic<PlaylistProxy> proxy = mockStatic(PlaylistProxy.class, CALLS_REAL_METHODS)) {
            proxy.when(() -> PlaylistProxy.urlOf(request)).thenReturn(USHER);
            assertEquals(USHER, PlaylistProxy.url(request));
            assertEquals(url, PlaylistProxy.ROUTED.get(request).url);
        }
        Request consumed = play(request, MAIN_MASTER.getBytes(StandardCharsets.UTF_8), this::mockHttpsConnection);
        assertArrayEquals(master.replace("../video/1080", "https://custom.example/video/1080").getBytes(StandardCharsets.UTF_8),
                consumed.body.toByteArray());
        answers.put("gql:mobile_feed", token("FEED"));
        answers.put(backupUsher("FEED"), MAIN_MASTER.replace(MAIN_1080, FEED_1080));
        answers.put(FEED_1080, PlaylistTest.media(33, 1001, "live", "live"));
        String served = played("https://custom.example/video/1080", PlaylistTest.media(1, 1001, "Amazon|1"));
        assertTrue(served != null && served.contains("segment/live1002.ts"));
    }

    @Test
    public void aSuccessfulHttpStatusWithNoPlayableProxyMasterIsNotAHealthyRoute() {
        String proxy = "https://as.luminous.dev/live/cohhcarnage";
        played(USHER, MAIN_MASTER);
        StitchedAds.Rendition rendition = StitchedAds.RENDITIONS.get(MAIN_1080);
        answers.put(proxy, "<html>service unavailable</html>");
        activeHttps = this::mockHttpsConnection;
        assertNull(StitchedAds.proxySession(rendition.stream, rendition, proxy, StitchedAds.now() + 3000));
        assertTrue(rendition.stream.refused.contains(StitchedAds.proxyKey(proxy)));
        assertEquals(PlaylistProxy.STATE_UNCHECKED, PlaylistProxy.optionInfo(null, "luminous_asia", false).state);
        assertFalse(Guard.failed(Features.ADS_STITCHED));
    }

    @Test
    public void anOlderNewCandidateCannotWinWhileTheNextProfileHasCurrentLiveVideo() {
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(1, 200, "live", "live", "live"));
        answers.put("gql:mobile_feed", token("FEED"));
        answers.put(backupUsher("FEED"), MAIN_MASTER.replace(MAIN_1080, FEED_1080));
        answers.put(FEED_1080, PlaylistTest.media(10, 199, "live", "live"));
        answers.put("gql:frontpage", token("FRONT"));
        answers.put(backupUsher("FRONT"), MAIN_MASTER.replace(MAIN_1080, FRONT_1080));
        answers.put(FRONT_1080, PlaylistTest.media(20, 201, "live", "live", "live"));
        String served = played(MAIN_1080, PlaylistTest.media(2, 201, "live", "live", "Amazon|1"));
        assertTrue(served.contains("segment/live203.ts"));
        assertFalse(served.contains("Amazon"));
    }

    @Test
    public void aPresetRaceDoesNotStartAnotherNetworkBudgetAfterTheDeadline() throws Exception {
        played(USHER, MAIN_MASTER);
        io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, true);
        io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "luminous_asia");
        long budget = StitchedAds.openMillis;
        try {
            StitchedAds.openMillis = 80;
            slow = 220;
            String ad = PlaylistTest.media(1001, 1001, "Amazon|1");
            assertEquals(ad, played(MAIN_1080, ad));
            assertTrue("a preset was contacted after all the time went to the first lane: " + asked, asked.isEmpty());
        } finally {
            StitchedAds.openMillis = budget;
        }
    }

    @Test
    public void aRescuedPrerollMarksTheTimestampJumpBackToSameQualityLiveVideo() {
        played(USHER, MAIN_MASTER);
        answers.put("gql:mobile_feed", token("FEED"));
        answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
        answers.put(FEED_1080, captured(0, "site"));
        assertTrue(played(MAIN_1080, captured(0, "site")).contains("Amazon"));
        answers.put(FEED_1080, captured(12, "feed"));
        String rescued = played(MAIN_1080, captured(12, "site"));
        assertTrue(rescued.contains("feed.example"));
        assertFalse(rescued.contains("Amazon"));
        assertEquals(70385L, Playlist.read(rescued).last());
        assertTrue(rescued.contains("#EXT-X-PROGRAM-DATE-TIME:2026-11-26T16:46:52.137Z\n#EXTINF:2.000,live\nhttps://feed.example/segment"));
        // Segment 70386 starts at 52.372, before 70385 ends at 54.137, despite the identical resolution.
        for (int poll = 13; poll <= 14; poll++) {
            String resumed = played(MAIN_1080, captured(poll, "site"));
            assertFalse(resumed.contains("Amazon"));
            assertTrue(resumed.contains("site.example"));
            Playlist.Segment first = Playlist.read(resumed).segments.get(0);
            assertEquals(70386L, first.sequence);
            assertEquals("2026-11-26T16:46:52.372Z", Playlist.programDateTime(first));
            assertTrue("the first resumed segment keeps its discontinuity while it remains in the window",
                    Playlist.hasDiscontinuity(first));
            assertEquals(resumed.indexOf("#EXT-X-DISCONTINUITY\n"), resumed.lastIndexOf("#EXT-X-DISCONTINUITY\n"));
        }
        String advanced = played(MAIN_1080, captured(27, "site"));
        assertFalse(advanced.contains("#EXT-X-DISCONTINUITY\n"));
        assertTrue(advanced.contains("#EXT-X-DISCONTINUITY-SEQUENCE:2\n"));
    }

    @Test
    public void aLostSessionCanRecoverOnTheNextReloadWithoutAnotherToken() throws Exception {
        for (String interrupted : Arrays.asList(captured(11, "feed"), captured(12, "site"))) {
            reset();
            answers.clear();
            played(USHER, MAIN_MASTER);
            answers.put("gql:mobile_feed", token("FEED"));
            answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
            answers.put(FEED_1080, captured(12, "feed"));
            String clean = played(MAIN_1080, captured(9, "site"));
            assertEquals(70385L, Playlist.read(clean).last());
            answers.remove("gql:mobile_feed");
            answers.put(FEED_1080, interrupted);
            asked.clear();
            String held = played(MAIN_1080, captured(10, "site"));
            assertEquals(clean, held);
            assertEquals("no immediate second fetch of the same playlist", 1, Collections.frequency(asked, FEED_1080));
            asked.clear();
            answers.put(FEED_1080, captured(13, "site"));
            String recovered = played(MAIN_1080, captured(11, "site"));
            assertEquals("the recovering session progresses before new-token backoff expires", 70386L,
                    Playlist.read(recovered).last());
            assertFalse(recovered.contains("Amazon"));
            assertFalse(recovered.contains("twitch-stitched-ad"));
            assertEquals(Collections.singletonList(FEED_1080), asked);
        }
    }

    @Test
    public void anInterruptedBackupEndsANumberedMidrollAsSoonAsItRecovers() {
        played(USHER, MAIN_MASTER);
        answers.put("gql:mobile_feed", token("FEED"));
        answers.put(backupUsher("FEED"), "#EXT-X-STREAM-INF:BANDWIDTH=6995582,RESOLUTION=1920x1080,VIDEO=\"chunked\"\n" + FEED_1080 + "\n");
        answers.put(FEED_1080, captured(12, "feed"));
        String live = played(MAIN_1080, PlaylistTest.media(70384, 70384, "live", "Amazon|1"));
        assertEquals(70385L, Playlist.read(live).last());
        assertFalse(live.contains("Amazon"));
        answers.remove("gql:mobile_feed");
        answers.put(FEED_1080, captured(12, "site"));
        asked.clear();
        String ad = played(MAIN_1080, PlaylistTest.media(70385, 70385, "Amazon|1", "Amazon|2"));
        assertTrue(ad.contains("twitch-stitched-ad"));
        assertEquals(1, Collections.frequency(asked, FEED_1080));
        answers.put(FEED_1080, captured(15, "site"));
        asked.clear();
        String back = played(MAIN_1080, PlaylistTest.media(70386, 70386, "Amazon|2", "Amazon|3"));
        assertFalse(back.contains("Amazon"));
        assertFalse(back.contains("twitch-stitched-ad"));
        assertEquals(70388L, Playlist.read(back).last());
        assertTrue(back.contains("ID=\"source-live-70387\""));
        assertEquals(Collections.singletonList(FEED_1080), asked);
    }

    @Test
    public void anAlwaysMasterMustBeSafeAsAWholeWhileAdBreaksMaySelectASafeVariant() {
        activeHttps = this::mockHttpsConnection;
        String route = "https://as.luminous.dev/live/channel";
        String mixed = MAIN_MASTER + "#EXT-X-STREAM-INF:BANDWIDTH=500\nhttps://untrusted.example/bad\n";
        answers.put(route, mixed);
        assertEquals("", PlaylistProxy.answers(route));
        assertEquals(2, Master.fromProxy(mixed, route).variants.size());
        answers.put(route, MAIN_MASTER + "#EXT-X-MEDIA:TYPE=AUDIO,URI=\"https://untrusted.example/audio\"\n");
        assertEquals("", PlaylistProxy.answers(route));
        answers.put(route, MAIN_MASTER + "#EXT-X-SESSION-KEY:URI=https://untrusted.example/key\n");
        assertEquals("", PlaylistProxy.answers(route));
        answers.put(route, MAIN_MASTER + "#EXT-X-MEDIA:TYPE=AUDIO,URI=\"" + MAIN_1080 + "\"\n");
        assertTrue(PlaylistProxy.answers(route).contains(MAIN_1080));
    }

    @Test
    public void aChangedCachedRouteNeverPassesUntrustedUrlsToIvsEvenWithAvoidanceOff() throws Exception {
        switches(false);
        io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, true);
        io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "custom");
        io.github.sabopura.violatv.core.Switches.list(Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS, "https://custom.example/live/{channel}");
        String route = "https://custom.example/live/cohhcarnage";
        activeHttps = this::mockHttpsConnection;
        String clean = MAIN_MASTER.replace(MAIN_1080, FEED_1080);
        answers.put(route, clean);
        try (MockedStatic<PlaylistProxy> proxy = mockStatic(PlaylistProxy.class, CALLS_REAL_METHODS)) {
            Request first = new Request(USHER);
            Request second = new Request(USHER);
            proxy.when(() -> PlaylistProxy.urlOf(any())).thenReturn(USHER);
            assertEquals(USHER, PlaylistProxy.url(first));
            assertArrayEquals(clean.getBytes(StandardCharsets.UTF_8),
                    play(first, MAIN_MASTER.getBytes(StandardCharsets.UTF_8), this::mockHttpsConnection).body.toByteArray());
            assertEquals(Collections.singletonList(route), asked);
            answers.put(route, clean + "#EXT-X-STREAM-INF:BANDWIDTH=1\nhttps://untrusted.example/bad\n");
            assertEquals(USHER, PlaylistProxy.url(second));
            assertNull(PlaylistProxy.ROUTED.get(second));
            assertNull("IVS keeps the original body when both avoidance and routing are inactive",
                    play(second, MAIN_MASTER.getBytes(StandardCharsets.UTF_8), this::mockHttpsConnection));
            assertEquals(Arrays.asList(route, route), asked);
            assertTrue(PlaylistProxy.down(route, StitchedAds.now()));
            assertFalse(Guard.failed(Features.ADS_PLAYLIST_PROXY));
        }
    }

    @Test
    public void aRecentlyWorkingRouteMustFailOverBeforeIvsConsumesTheMaster() throws Exception {
        switches(false);
        io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, true);
        io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "custom");
        io.github.sabopura.violatv.core.Switches.list(Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS,
                "https://first.example/{channel}", "https://second.example/{channel}");
        String first = "https://first.example/cohhcarnage";
        String second = "https://second.example/cohhcarnage";
        String fallback = MAIN_MASTER.replace(MAIN_1080, FEED_1080);
        activeHttps = u -> {
            if (!first.equals(u.toString()) || answers.containsKey(first)) return mockHttpsConnection(u);
            return new java.net.HttpURLConnection(u) {
                @Override public void connect() {}
                @Override public void disconnect() {}
                @Override public boolean usingProxy() { return false; }
                @Override public int getResponseCode() { asked.add(first); return 500; }
            };
        };
        try (MockedStatic<PlaylistProxy> proxy = mockStatic(PlaylistProxy.class, CALLS_REAL_METHODS)) {
            proxy.when(() -> PlaylistProxy.urlOf(any())).thenReturn(USHER);
            for (boolean badBody : new boolean[] {true, false}) {
                io.github.sabopura.violatv.Fields.proxyUnchecked();
                asked.clear();
                answers.put(first, MAIN_MASTER);
                answers.put(second, fallback);
                Request earlier = new Request(USHER);
                assertEquals(USHER, PlaylistProxy.url(earlier));
                if (badBody) answers.put(first, "<html>not a master</html>");
                else answers.remove(first);
                Request later = new Request(USHER);
                assertEquals(USHER, PlaylistProxy.url(later));
                assertEquals(Arrays.asList(first, first, second), asked);
                answers.clear();
                assertArrayEquals(fallback.getBytes(StandardCharsets.UTF_8),
                        play(later, MAIN_MASTER.getBytes(StandardCharsets.UTF_8), activeHttps).body.toByteArray());
                assertArrayEquals(MAIN_MASTER.getBytes(StandardCharsets.UTF_8),
                        play(earlier, fallback.getBytes(StandardCharsets.UTF_8), activeHttps).body.toByteArray());
                assertEquals("the consumer performs no second fetch", 3, asked.size());
                assertTrue(PlaylistProxy.down(first, StitchedAds.now()));
            }
        }
    }

    @Test
    public void aProxyOnlyOpenDoesNotCreateAvoidanceState() throws Exception {
        switches(false);
        io.github.sabopura.violatv.core.Switches.set(Features.ADS_PLAYLIST_PROXY, true);
        io.github.sabopura.violatv.core.Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "custom");
        io.github.sabopura.violatv.core.Switches.list(Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS, "https://custom.example/{channel}");
        activeHttps = this::mockHttpsConnection;
        String clean = MAIN_MASTER.replace(MAIN_1080, FEED_1080);
        answers.put("https://custom.example/cohhcarnage", clean);
        Request request = new Request(USHER);
        try (MockedStatic<PlaylistProxy> proxy = mockStatic(PlaylistProxy.class, CALLS_REAL_METHODS)) {
            proxy.when(() -> PlaylistProxy.urlOf(request)).thenReturn(USHER);
            assertEquals(USHER, PlaylistProxy.url(request));
            assertArrayEquals(clean.getBytes(StandardCharsets.UTF_8),
                    play(request, MAIN_MASTER.getBytes(StandardCharsets.UTF_8), activeHttps).body.toByteArray());
            assertTrue(StitchedAds.STREAMS.isEmpty());
            assertTrue(StitchedAds.RENDITIONS.isEmpty());
        }
    }
    @Test
    public void theSameMasterKeepsTheLastUnmodifiedProgramAtTheStartOfABreak() {
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(42, 0, "live"));
        played(USHER, MAIN_MASTER);
        String firstAd = PlaylistTest.media(42, 0, "live", "live", "Amazon|1");
        String next = played(MAIN_1080, firstAd);
        assertTrue(next.contains("live1.ts"));
        assertFalse(next.contains("Amazon"));
        assertTrue(next.contains("#EXT-X-MEDIA-SEQUENCE:42\n"));
        assertTrue(asked.isEmpty());
    }

    @Test
    public void aMasterRefreshDuringAnUnmodifiedAdPreservesTheReturnCueAndClock() {
        played(USHER, MAIN_MASTER);
        String pod = PlaylistTest.media(0, -1, "Amazon|1", "Amazon|2", "Amazon|3");
        assertEquals(pod, played(MAIN_1080, pod));
        asked.clear();
        played(USHER, MAIN_MASTER);
        String resumed = played(MAIN_1080, PlaylistTest.media(3, 1, "live", "live"));
        Playlist live = Playlist.read(resumed);
        assertTrue(Playlist.hasDiscontinuity(live.segments.get(0)));
        assertTrue(resumed.contains("ID=\"source-live-2\""));
        assertEquals(3L, live.mediaSequence);
        assertTrue(asked.isEmpty());
        played(USHER.replace("play_session_id=1", "play_session_id=2"), MAIN_MASTER);
        assertFalse(StitchedAds.RENDITIONS.get(MAIN_1080).renumbered);
    }

    @Test
    public void aFinalAdCannotReplaceTheBroadcastEndWithAnotherSession() {
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(42, 5000, "Amazon|0"));
        StitchedAds.Stream stream = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
        stream.restUntil = 0;
        stream.refused.clear();
        asked.clear();
        candidate("mobile_feed", "END", FEED_1080, PlaylistTest.media(0, 5004, "live", "live"));
        String end = PlaylistTest.media(43, 5001, "live", "live", "Amazon|1", "Amazon|2")
                .replace("#EXTM3U\n", "#EXTM3U\n#EXT-X-TWITCH-TOTAL-SECS:37.5\n")
                + "#EXT-X-TWITCH-PREFETCH:https://edge.ttvnw.net/v1/segment/ad.ts\n#EXT-X-ENDLIST\n";
        String last = played(MAIN_1080, end);
        assertTrue(last.endsWith("#EXT-X-ENDLIST\n"));
        assertTrue(last.contains("#EXT-X-MEDIA-SEQUENCE:43\n"));
        assertTrue(last.contains("live5002.ts"));
        assertTrue(last.contains("#EXT-X-TWITCH-TOTAL-SECS:33.500\n"));
        assertFalse(last.contains("Amazon"));
        assertFalse(last.contains("PREFETCH"));
        assertFalse(last.contains("twitch-stitched-ad"));
        assertTrue(asked.isEmpty());
        played(USHER.replace("play_session_id=1", "play_session_id=2"), MAIN_MASTER);
        assertEquals(end, played(MAIN_1080, end));
        assertTrue(asked.isEmpty());
    }

    @Test
    public void aFinalAdEndsEvenDuringRescueAndOptOutStillPlaysIt() throws Exception {
        String ad = PlaylistTest.media(0, -1, "Amazon|1", "Amazon|2");
        String end = ad + "#EXT-X-ENDLIST\n";
        played(USHER, MAIN_MASTER);
        SupportTest.support("cohhcarnage");
        assertEquals(end, played(MAIN_1080, end));
        io.github.sabopura.violatv.core.Switches.list(Features.LIST_ADS_SUPPORT_CHANNELS_CHANNELS);
        switches(false);
        assertNull(played(MAIN_1080, end));
        switches(true);
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "LAST", FEED_1080, PlaylistTest.media(0, 912, "live", "live"));
        assertTrue(played(MAIN_1080, ad).contains("live913.ts"));
        asked.clear();
        String finished = played(MAIN_1080, PlaylistTest.media(914, 914, "Amazon|3") + "#EXT-X-ENDLIST\n");
        assertTrue(finished.endsWith("#EXT-X-ENDLIST\n"));
        assertFalse(finished.contains("Amazon"));
        assertFalse(StitchedAds.RENDITIONS.get(MAIN_1080).inBreak);
        assertTrue(asked.isEmpty());
    }

    @Test
    public void liveTransitionAndEndMarkersAreNotFutureAdWindows() {
        played(USHER, MAIN_MASTER);
        String live = PlaylistTest.media(10, 10, "live", "live");
        String hints = live + "#EXT-X-DATERANGE:ID=\"src\",CLASS=\"twitch-stream-source\",X-TV-TWITCH-STREAM-SOURCE=\"live\"\n"
                + "#EXT-X-DISCONTINUITY\n#EXT-X-TWITCH-PREFETCH:https://edge.ttvnw.net/v1/segment/after.ts\n";
        assertEquals(hints, played(MAIN_1080, hints));
        String end = prefetchBreak(live) + "#EXT-X-ENDLIST\n";
        assertEquals(end, played(MAIN_1080, end));
        assertTrue(asked.isEmpty());
    }

    @Test
    public void anUnchangedWindowCannotExtendTheHandoffLifetime() {
        played(USHER, MAIN_MASTER);
        String live = PlaylistTest.media(55, 55, "live", "live");
        played(MAIN_1080, live);
        StitchedAds.Stream stream = StitchedAds.RENDITIONS.get(MAIN_1080).stream;
        long old = stream.activeAt -= 120_000;
        assertEquals(live, played(MAIN_1080, live));
        assertEquals(old, stream.activeAt);
        String end = PlaylistTest.media(56, 56, "live", "live") + "#EXT-X-ENDLIST\n";
        assertEquals(end, played(MAIN_1080, end));
        assertEquals(old, stream.activeAt);
    }

    @Test
    public void aSecondAnchorCanCorrectAdsWithinTheSameResponse() {
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(99, 99, "live"));
        String pod = PlaylistTest.media(100, 100, "Amazon|1", "Amazon|2", "Amazon|3", "Amazon|4");
        assertEquals(pod, played(MAIN_1080, pod));
        String anotherAd = pod.replace("#EXTINF:2.000,Amazon|2", "#EXT-X-TWITCH-LIVE-SEQUENCE:99\n#EXTINF:2.000,Amazon|2");
        assertEquals(100L, Playlist.read(anotherAd).segments.get(0).sequence);
        String returnList = PlaylistTest.media(100, 100, "Amazon|1", "Amazon|2", "Amazon|3", "Amazon|4", "live", "live")
                .replace("#EXTINF:2.000,live\nhttps://edge.ttvnw.net/v1/segment/live104.ts",
                        "#EXT-X-TWITCH-LIVE-SEQUENCE:101\n#EXTINF:2.000,live\nhttps://edge.ttvnw.net/v1/segment/live104.ts");
        String delivered = played(MAIN_1080, returnList);
        Playlist next = Playlist.read(delivered);
        assertFalse(next.hasAd());
        assertEquals(102L, next.last());
        assertEquals(104L, next.mediaSequence);
        assertTrue(delivered.contains("ID=\"source-live-102\""));
        assertTrue(delivered.contains("X-TV-TWITCH-STREAM-SOURCE=\"live\""));
        assertTrue(Playlist.hasDiscontinuity(next.segments.get(0)));
    }

    @Test
    public void aCorrectedMainClockDoesNotNeedTheLastAdToStillBeInTheWindow() {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(0, 99, "live", "live"));
        String live = played(MAIN_1080, PlaylistTest.media(99, 99, "Amazon|1", "Amazon|2"));
        assertEquals(100L, Playlist.read(live).last());
        answers.clear();
        String ads = played(MAIN_1080, PlaylistTest.media(100, 100, "Amazon|2", "Amazon|3", "Amazon|4"));
        assertTrue(Playlist.read(ads).hasAd());
        assertEquals(102L, Playlist.read(ads).last());
        StitchedAds.Rendition rendition = StitchedAds.RENDITIONS.get(MAIN_1080);
        assertFalse(rendition.returningLive(Playlist.read(PlaylistTest.media(102, 101, "live"))));
        String recovery = played(MAIN_1080, PlaylistTest.media(103, 101, "live"));
        Playlist picture = Playlist.read(recovery);
        assertFalse(picture.hasAd());
        assertEquals(103L, picture.mediaSequence);
        assertEquals(101L, picture.last());
        assertTrue(recovery.contains("ID=\"source-live-101\""));
        assertTrue(Playlist.hasDiscontinuity(picture.segments.get(0)));
        assertEquals(104L, Playlist.read(played(MAIN_1080, PlaylistTest.media(104, 102, "live"))).mediaSequence);
    }

    @Test
    public void allowingAdsMidStreamStillPreservesPlaybackNumbersOnReturn() throws Exception {
        for (boolean support : new boolean[]{false, true}) {
            reset();
            played(USHER, MAIN_MASTER);
            candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(0, 99, "live", "live"));
            String live = played(MAIN_1080, PlaylistTest.media(99, 99, "Amazon|1", "Amazon|2"));
            assertEquals(100L, Playlist.read(live).last());
            if (support) SupportTest.support("cohhcarnage");
            else switches(false);
            asked.clear();
            String ads = played(MAIN_1080, PlaylistTest.media(101, 101, "Amazon|1", "Amazon|2"));
            assertTrue(Playlist.read(ads).hasAd());
            assertEquals(102L, Playlist.read(ads).last());
            String recovery = played(MAIN_1080, PlaylistTest.media(102, 100, "Amazon|2", "live"));
            assertFalse(Playlist.read(recovery).hasAd());
            assertEquals(103L, Playlist.read(recovery).mediaSequence);
            assertEquals(101L, Playlist.read(recovery).last());
            assertTrue(asked.isEmpty());
        }
    }

    @Test
    public void aShortPodCorrectedBelowTheProgramStillHasANewHlsNumber() {
        played(USHER, MAIN_MASTER);
        played(MAIN_1080, PlaylistTest.media(100, 100, "live"));
        String corrected = PlaylistTest.media(101, 101, "Amazon|1", "live")
                .replace("#EXTINF:2.000,live", "#EXT-X-TWITCH-LIVE-SEQUENCE:101\n#EXTINF:2.000,live");
        assertEquals(-1L, Playlist.read(PlaylistTest.media(0, 0, "Amazon|1", "live")).correctedAdMedia);
        assertEquals(101L, Playlist.read(corrected).correctedAdMedia);
        Playlist next = Playlist.read(played(MAIN_1080, corrected));
        assertFalse(next.hasAd());
        assertEquals(101L, next.last());
        assertTrue(Playlist.hasDiscontinuity(next.segments.get(0)));
        assertTrue(asked.isEmpty());
    }

    @Test
    public void backupLosingItsPictureWithoutAPrefetchStillPreparesTheHandoff() throws Exception {
        played(USHER, MAIN_MASTER);
        candidate("mobile_feed", "FEED", FEED_1080, PlaylistTest.media(9, 14280, "live", "live", "live"));
        String main = PlaylistTest.media(14280, 14280, "live", "Amazon|1", "Amazon|2", "Amazon|3", "Amazon|4", "Amazon|5");
        played(MAIN_1080, main);
        StitchedAds.Rendition r = StitchedAds.RENDITIONS.get(MAIN_1080);
        // The first warning is three complete ad segments in the same update as the last live one.
        answers.put(FEED_1080, PlaylistTest.media(10, 14281, "live", "live", "live", "Amazon|1", "Amazon|2", "Amazon|3"));
        candidate("site-ios", "IOS", FRONT_1080, PlaylistTest.media(11, 14282, "live", "live", "live"));
        asked.clear();
        activeHttps = this::mockHttpsConnection;
        String last = played(MAIN_1080, main);
        assertEquals(14283, Playlist.read(last).last());
        assertFalse(Playlist.read(last).hasAd());
        assertTrue("prepare before the next reload", r.stream.preparing != null);
        assertEquals("site-ios", r.stream.preparing.get(2, java.util.concurrent.TimeUnit.SECONDS).type);
        assertEquals(1, Collections.frequency(asked, "gql:site-ios"));
        assertFalse(asked.contains(FRONT_1080));
        answers.remove("gql:site-ios");
        asked.clear();
        String next = played(MAIN_1080, main);
        assertEquals(Arrays.asList(FEED_1080, FRONT_1080), asked);
        assertEquals(14284, Playlist.read(next).last());
        assertFalse(Playlist.read(next).hasAd());
        assertTrue(r.inBreak);
        assertFalse(r.adServed);
    }
}
