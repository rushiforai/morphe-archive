package io.github.sabopura.violatv.ads;

import io.github.sabopura.violatv.Fields;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;

/** A live stream's master playlist fetched through the picked proxy while it answers, from Twitch otherwise. */
public class PlaylistProxyTest {
    private static final String MASTER = "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=1\nhttps://apn.playlist.ttvnw.net/v/1\n";
    private static final String USHER = "https://usher.ttvnw.net/api/channel/hls/some_channel.m3u8?token=t&sig=s";
    private static final String USHER_V2 = "https://usher.ttvnw.net/api/v2/channel/hls/other.m3u8";
    private static final String VIDEO = "https://usher.ttvnw.net/vod/12345.m3u8?token=t";
    private final Object request = new Object();
    private MockedStatic<PlaylistProxy> proxy;

    @Before
    public void start() {
        Switches.reset();
        Switches.set(Features.CORE_SELF_REPAIR, true);
        Switches.set(Features.ADS_PLAYLIST_PROXY, true);
        Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_WHEN, PlaylistProxy.WHEN_ALWAYS);
        Fields.proxyUnchecked();
        proxy = mockStatic(PlaylistProxy.class, CALLS_REAL_METHODS);
        proxy.when(() -> PlaylistProxy.urlOf(request)).thenReturn(USHER);
    }

    @After
    public void stop() {
        if (!proxy.isClosed()) proxy.close();
        PlaylistProxy.HttpProbe.transport = PlaylistProxy.HttpProbe::open;
        Fields.proxyUnchecked();
        Switches.reset();
    }

    /** The viewer's own address, picked, with [lines] in its list. */
    private static void address(String... lines) {
        Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "custom");
        try {
            Field field = Settings.class.getDeclaredField("lists");
            field.setAccessible(true);
            String[][] lists = ((String[][]) field.get(null)).clone();
            lists[Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS] = lines;
            field.set(null, lists);
        } catch (ReflectiveOperationException missing) {
            throw new AssertionError(missing);
        }
    }

    private void proxyAnswers(boolean answers) {
        proxy.when(() -> PlaylistProxy.answers(anyString())).thenReturn(answers ? MASTER : "");
    }

    @Test
    public void onWithAProxyThatAnswersTheStreamsPlaylistComesFromTheProxy() {
        address("https://proxy.example/{channel}");
        proxyAnswers(true);
        assertEquals(USHER, PlaylistProxy.url(request));
        assertEquals("https://proxy.example/some_channel", PlaylistProxy.ROUTED.get(request).url);
        proxy.verify(() -> PlaylistProxy.answers("https://proxy.example/some_channel"));
    }

    @Test
    public void aChannelYouSupportPlaysFromTwitch() {
        address("https://proxy.example/{channel}");
        proxyAnswers(true);
        SupportTest.support("Some_Channel");
        assertEquals(USHER, PlaylistProxy.url(request));
        proxy.verify(() -> PlaylistProxy.answers(anyString()), never());
    }

    @Test
    public void offTheAddressIsTwitchsAndTheProxyIsNeverAsked() {
        Switches.set(Features.ADS_PLAYLIST_PROXY, false);
        address("https://proxy.example/{channel}");
        assertEquals(USHER, PlaylistProxy.url(request));
        proxy.verify(() -> PlaylistProxy.answers(anyString()), never());
    }

    @Test
    public void aProxyThatDoesntAnswerLeavesTheStreamOnTwitch() {
        address("https://proxy.example/{channel}");
        proxyAnswers(false);
        assertEquals(USHER, PlaylistProxy.url(request));
    }

    @Test
    public void withoutAnAddressOrForOtherAddressesNothingChanges() {
        address();
        proxyAnswers(true);
        assertEquals(USHER, PlaylistProxy.url(request));
        address("https://proxy.example/{channel}");
        proxy.when(() -> PlaylistProxy.urlOf(request)).thenReturn(VIDEO);
        assertEquals("a video's playlist stays on Twitch", VIDEO, PlaylistProxy.url(request));
        proxy.verify(() -> PlaylistProxy.answers(anyString()), never());
    }

    @Test
    public void aFailingHookKeepsTwitchsAddressAndTurnsTheProxyOff() {
        address("https://proxy.example/{channel}");
        proxy.when(() -> PlaylistProxy.answers(anyString())).thenThrow(new IllegalStateException("network"));
        assertEquals(USHER, PlaylistProxy.url(request));
        assertTrue(Guard.failed(Features.ADS_PLAYLIST_PROXY));
        assertEquals("once off, Twitch's address without a check", USHER, PlaylistProxy.url(request));
        proxy.verify(() -> PlaylistProxy.answers(anyString()), times(1));
    }

    @Test
    public void aReadThatFailsGoesOnToIvsOnceAndLeavesTheProxyOn() {
        IllegalStateException ivs = new IllegalStateException("ivs");
        AssertionError ivsErr = new AssertionError("ivs-err");
        proxy.when(() -> PlaylistProxy.urlOf(request)).thenThrow(ivs).thenThrow(ivsErr).thenReturn(USHER);
        try {
            PlaylistProxy.url(request);
            org.junit.Assert.fail("IVS's own error is IVS's");
        } catch (IllegalStateException thrown) {
            assertTrue(thrown == ivs);
        }
        try {
            PlaylistProxy.url(request);
            org.junit.Assert.fail("IVS's own Error is IVS's");
        } catch (AssertionError thrown) {
            assertTrue(thrown == ivsErr);
        }
        proxy.verify(() -> PlaylistProxy.urlOf(request), times(2));
        assertFalse(Guard.failed(Features.ADS_PLAYLIST_PROXY));
        // An Error thrown AFTER urlOf succeeded is caught by Guard.failed rather than propagated to IVS.
        address("https://proxy.example/{channel}");
        proxy.when(() -> PlaylistProxy.answers(anyString())).thenThrow(new AssertionError("proxy-err"));
        assertEquals(USHER, PlaylistProxy.url(request));
        assertTrue(Guard.failed(Features.ADS_PLAYLIST_PROXY));
    }

    @Test
    public void aPresetIsUsedAndFailsOverAcrossHealthyPresetsUntilTheViewerPicksTheirOwn() {
        proxyAnswers(true);
        assertEquals(USHER, PlaylistProxy.url(request));
        assertEquals("https://as.luminous.dev/live/some_channel" + PlaylistProxy.QUERY, PlaylistProxy.ROUTED.get(request).url);
        assertEquals(USHER, PlaylistProxy.usherOf("https://as.luminous.dev/live/some_channel" + PlaylistProxy.QUERY));
        assertEquals(VIDEO, PlaylistProxy.usherOf(VIDEO));
        assertNull(PlaylistProxy.usherOf(null));

        // If the viewer picked perfprod_asia and it is down, "always" mode automatically fails over to luminous_asia!
        Fields.proxyUnchecked();
        Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "perfprod_asia");
        proxy.when(() -> PlaylistProxy.answers(anyString())).thenAnswer(c -> ((String) c.getArgument(0)).contains("luminous.dev") ? MASTER : "");
        assertEquals(USHER, PlaylistProxy.url(request));
        String failedOver = PlaylistProxy.ROUTED.get(request).url;
        assertEquals("https://as.luminous.dev/live/some_channel" + PlaylistProxy.QUERY, failedOver);
        assertTrue(PlaylistProxy.down("https://lb-as.cdn-perfprod.com/live/some_channel", StitchedAds.now()));
        assertFalse(PlaylistProxy.down("https://as.luminous.dev/live/some_channel", StitchedAds.now()));

        Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "luminous_europe");
        assertEquals("https://eu.luminous.dev/live/{channel}" + PlaylistProxy.QUERY, PlaylistProxy.address());
        // Every preset is one of the choice's options, and every option but the viewer's own is a preset.
        java.util.List<String> values = new java.util.ArrayList<>(java.util.Arrays.asList(Features.CHOICE_VALUES[Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER]));
        for (String[] preset : PlaylistProxy.PRESETS) assertTrue(preset[0], values.remove(preset[0]));
        assertEquals(java.util.List.of("custom"), values);

        // Bounded caches evict the least-recently-used origin without growing unbounded.
        PlaylistProxy.ORIGINS.clear();
        for (int i = 0; i < 32; i++) {
            PlaylistProxy.ORIGINS.put("https://p.example/" + i, USHER);
            PlaylistProxy.note("https://host" + i + ".example/live", i % 2 == 0, StitchedAds.now());
        }
        assertEquals(USHER, PlaylistProxy.usherOf("https://p.example/0"));
        for (int i = 32; i < 40; i++) {
            PlaylistProxy.ORIGINS.put("https://p.example/" + i, USHER);
            PlaylistProxy.note("https://host" + i + ".example/live", i % 2 == 0, StitchedAds.now());
        }
        assertTrue(PlaylistProxy.ORIGINS.size() <= 32);
        assertEquals("recently read origin stays in the LRU cache", USHER, PlaylistProxy.usherOf("https://p.example/0"));
        assertEquals("older untouched origin is evicted", "https://p.example/1", PlaylistProxy.usherOf("https://p.example/1"));
    }

    @Test
    public void repeatedFailuresCannotKeepAnUnboundedListOfHosts() {
        long now = StitchedAds.now();
        for (int i = 0; i < 33; i++) PlaylistProxy.note("https://host" + i + ".example/live", false, now);
        assertFalse(PlaylistProxy.down("https://host0.example/next", now));
        assertTrue(PlaylistProxy.down("https://host32.example/next", now));
    }

    @Test
    public void theAddressIsTheFirstHttpsLine() {
        address();
        assertNull(PlaylistProxy.address());
        address("http://plain.example/", "  https://proxy.example/{url}  ", "https://second.example/");
        assertEquals("https://proxy.example/{url}", PlaylistProxy.address());
        address("ftp://nothing.example/");
        assertNull(PlaylistProxy.address());
        // Bare host/path (Xtra / PurpleTV style) is normalized to https:// (with lowercase host), while invalid / unsafe inputs are rejected.
        address("EU2.luminous.dev/live/$channel?allow_source=true&allow_audio_only=true&fast_bread=true",
                "HTTPS://eu2.luminous.dev/live/$channel?allow_source=true&allow_audio_only=true&fast_bread=true",
                "backup.example:8443/live/$channel");
        assertEquals("https://eu2.luminous.dev/live/$channel?allow_source=true&allow_audio_only=true&fast_bread=true",
                PlaylistProxy.address());
        assertEquals(java.util.List.of(
                "https://eu2.luminous.dev/live/$channel?allow_source=true&allow_audio_only=true&fast_bread=true",
                "https://backup.example:8443/live/$channel"),
                PlaylistProxy.addresses());
        assertEquals("https://eu2.luminous.dev", PlaylistProxy.hostOf("HTTPS://EU2.Luminous.DEV/live/ch"));
        assertTrue("status deduplicates identical normalized URLs", PlaylistProxy.customStatus(false).contains("2 custom URL(s) ready"));
        assertNull(PlaylistProxy.normalizeCustom(null));
        assertNull(PlaylistProxy.normalizeCustom("   "));
        assertNull(PlaylistProxy.normalizeCustom("https://proxy.example/has space/$channel"));
        assertNull(PlaylistProxy.normalizeCustom("https://proxy.example/live/\u200B$channel"));
        assertNull(PlaylistProxy.normalizeCustom("javascript:alert(1)"));
        assertNull(PlaylistProxy.normalizeCustom("localhost/live/$channel"));
        assertNull(PlaylistProxy.normalizeCustom("https://user@proxy.example/live/$channel"));
        assertNull(PlaylistProxy.normalizeCustom("https://[::1/live/$channel"));
        assertNull(PlaylistProxy.normalizeCustom("https:///live/$channel"));
        assertNull(PlaylistProxy.normalizeCustom("https://proxy.example/live?allow_source=true"));
        assertNull(PlaylistProxy.normalizeCustom("https://proxy.example/live#frag"));
        assertNull(PlaylistProxy.normalizeCustom("https://proxy.example:99999/live/$channel"));
        assertEquals("https://proxy.example", PlaylistProxy.normalizeCustom("proxy.example"));
        assertEquals("https://eu2.luminous.dev/live/$channel", PlaylistProxy.normalizeCustom("\u3000eu2.luminous.dev/live/$channel\u3000"));
    }

    @Test
    public void theProxyGetsTheChannelTheWholeAddressOrTwitchsPath() throws IOException {
        assertEquals("https://p.example/live/some_channel.m3u8", PlaylistProxy.proxied(USHER, "https://p.example/live/{channel}.m3u8"));
        assertEquals("https://eu2.luminous.dev/live/some_channel?allow_source=true&allow_audio_only=true&fast_bread=true",
                PlaylistProxy.proxied(USHER, "https://eu2.luminous.dev/live/$channel?allow_source=true&allow_audio_only=true&fast_bread=true"));
        assertEquals("https://p.example/live/some_channel?q=1", PlaylistProxy.proxied(USHER, "https://p.example/live/${channel}?q=1"));
        assertEquals("https://p.example/live/some_channel", PlaylistProxy.proxied(USHER, "https://p.example/live/[channel]"));
        assertEquals("https://p.example/live/some_channel", PlaylistProxy.proxied(USHER, "https://p.example/live/%s"));
        assertEquals("https://p.example/?u=https%3A%2F%2Fusher.ttvnw.net%2Fapi%2Fchannel%2Fhls%2Fsome_channel.m3u8%3Ftoken%3Dt%26sig%3Ds",
                PlaylistProxy.proxied(USHER, "https://p.example/?u={url}"));
        assertEquals("https://p.example/?u=https%3A%2F%2Fusher.ttvnw.net%2Fapi%2Fchannel%2Fhls%2Fsome_channel.m3u8%3Ftoken%3Dt%26sig%3Ds",
                PlaylistProxy.proxied(USHER, "https://p.example/?u=$url"));
        assertEquals("https://p.example/?u=https%3A%2F%2Fusher.ttvnw.net%2Fapi%2Fchannel%2Fhls%2Fsome_channel.m3u8%3Ftoken%3Dt%26sig%3Ds",
                PlaylistProxy.proxied(USHER, "https://p.example/?u=${url}"));
        String mixedTemplate = "https://p.example/live/$channel?orig={url}";
        assertEquals(mixedTemplate, PlaylistProxy.normalizeCustom(mixedTemplate));
        assertEquals("https://p.example/live/some_channel?orig=https%3A%2F%2Fusher.ttvnw.net%2Fapi%2Fchannel%2Fhls%2Fsome_channel.m3u8%3Ftoken%3Dt%26sig%3Ds",
                PlaylistProxy.proxied(USHER, mixedTemplate));
        assertEquals("https://p.example/api/channel/hls/some_channel.m3u8?token=t&sig=s", PlaylistProxy.proxied(USHER, "https://p.example/"));
        assertEquals("https://p.example/base/api/v2/channel/hls/other.m3u8", PlaylistProxy.proxied(USHER_V2, "https://p.example/base"));
        assertNull("query without placeholder is rejected instead of gluing usher path onto query",
                PlaylistProxy.proxied(USHER, "https://p.example/live?allow_source=true"));
        assertNull("fragment without placeholder is rejected",
                PlaylistProxy.proxied(USHER, "https://p.example/live#frag"));
    }

    @Test
    public void multipleCustomUrlsFailOverInOrderAndStatusReportsValidationInBothLanguages() {
        address("eu2.luminous.dev/live/$channel?allow_source=true", "backup.example/live/$channel");
        proxy.when(() -> PlaylistProxy.answers(anyString())).thenAnswer(c -> ((String) c.getArgument(0)).contains("backup.example") ? MASTER : "");
        assertEquals(USHER, PlaylistProxy.url(request));
        assertEquals("https://backup.example/live/some_channel", PlaylistProxy.ROUTED.get(request).url);

        // In "always" mode with multiple custom URLs, failover during an ad break offers only the remaining custom URL(s), never presets.
        io.github.sabopura.violatv.Fields.proxyUnchecked();
        Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_WHEN, PlaylistProxy.WHEN_ALWAYS);
        assertEquals(java.util.List.of("https://backup.example/live/some_channel"),
                PlaylistProxy.forBreakCandidates(USHER, "https://eu2.luminous.dev/live/some_channel?allow_source=true"));

        android.widget.TextView out = org.mockito.Mockito.mock(android.widget.TextView.class);
        Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "luminous_asia");
        PlaylistProxy.status(false, out);
        org.mockito.Mockito.verify(out).setVisibility(android.view.View.GONE);

        address();
        PlaylistProxy.status(false, out);
        PlaylistProxy.status(true, out);
        assertTrue(PlaylistProxy.customStatus(false).contains("$channel"));
        assertTrue(PlaylistProxy.customStatus(true).contains("$channel"));

        address("http://plain.example/$channel");
        assertTrue(PlaylistProxy.customStatus(false).contains("No valid URL"));
        assertTrue(PlaylistProxy.customStatus(true).contains("有効な URL がありません"));

        address("http://plain.example/$channel", "eu2.luminous.dev/live/$channel");
        assertTrue(PlaylistProxy.customStatus(false).contains("1 custom URL(s) ready (1 invalid"));
        assertTrue(PlaylistProxy.customStatus(true).contains("無効な 1 行"));

        address("eu2.luminous.dev/live/$channel", "backup.example/live/{channel}");
        assertTrue(PlaylistProxy.customStatus(false).contains("2 custom URL(s) ready (tried in order)"));
        assertTrue(PlaylistProxy.customStatus(true).contains("上から順に試します"));
    }

    @Test
    public void nothingButALiveMasterPlaylistGoesToTheProxy() throws IOException {
        assertNull(PlaylistProxy.proxied(VIDEO, "https://p.example/"));
        assertNull(PlaylistProxy.proxied("https://gql.twitch.tv/gql", "https://p.example/"));
        assertNull(PlaylistProxy.proxied(null, "https://p.example/"));
        assertNull(PlaylistProxy.proxied(USHER, null));
    }

    @Test
    public void eachOpenChecksItsOwnMasterEvenWithinTheSameMinute() {
        proxyAnswers(true);
        assertEquals(MASTER, PlaylistProxy.loadMaster("https://p.example/a", 1_000_000));
        assertEquals(MASTER, PlaylistProxy.loadMaster("https://p.example/a", 1_059_999));
        proxy.verify(() -> PlaylistProxy.answers(anyString()), times(2));
        assertEquals(MASTER, PlaylistProxy.loadMaster("https://p.example/a", 1_060_000));
        proxy.verify(() -> PlaylistProxy.answers(anyString()), times(3));
    }

    @Test
    public void oneLivePlaylistCannotAuthorizeAnotherChannelOnTheSameServer() {
        proxyAnswers(true);
        assertEquals(MASTER, PlaylistProxy.loadMaster("https://p.example/a", 1_000_000));
        proxyAnswers(false);
        assertNull(PlaylistProxy.loadMaster("https://p.example/b", 1_000_001));
        proxy.verify(() -> PlaylistProxy.answers("https://p.example/b"));
    }

    @Test
    public void aProxyFoundDownIsLeftOutForFiveMinutesThenTriedAgain() {
        proxyAnswers(false);
        assertNull(PlaylistProxy.loadMaster("https://p.example/a", 1_000_000));
        // First single miss rests only RETRY_DOWN_MILLIS (15s) before getting a second chance.
        assertNull(PlaylistProxy.loadMaster("https://p.example/a", 1_000_000 + PlaylistProxy.RETRY_DOWN_MILLIS - 1));
        proxy.verify(() -> PlaylistProxy.answers(anyString()), times(1));
        // Second consecutive miss escalates cooldown to full DOWN_MILLIS (5 minutes).
        long secondMissAt = 1_000_000 + PlaylistProxy.RETRY_DOWN_MILLIS;
        assertNull(PlaylistProxy.loadMaster("https://p.example/a", secondMissAt));
        proxy.verify(() -> PlaylistProxy.answers(anyString()), times(2));
        proxyAnswers(true);
        assertNull(PlaylistProxy.loadMaster("https://p.example/a", secondMissAt + PlaylistProxy.DOWN_MILLIS - 1));
        proxy.verify(() -> PlaylistProxy.answers(anyString()), times(2));
        assertEquals(MASTER, PlaylistProxy.loadMaster("https://p.example/a", secondMissAt + PlaylistProxy.DOWN_MILLIS));
        assertEquals("up again, consecutive failures reset", MASTER, PlaylistProxy.loadMaster("https://p.example/a", secondMissAt + PlaylistProxy.DOWN_MILLIS + 1));
        proxy.verify(() -> PlaylistProxy.answers(anyString()), times(4));
    }

    @Test
    public void aNewProxyAddressIsCheckedAtOnce() {
        proxyAnswers(false);
        assertNull(PlaylistProxy.loadMaster("https://old.example/a", 1_000_000));
        proxyAnswers(true);
        assertEquals(MASTER, PlaylistProxy.loadMaster("https://new.example/a", 1_000_001));
        proxy.verify(() -> PlaylistProxy.answers(anyString()), times(2));
    }

    @Test
    public void theHostIsTheSchemeNameAndPort() {
        assertEquals("https://p.example:8443", PlaylistProxy.hostOf("https://p.example:8443/live?x=1"));
        assertEquals("https://p.example", PlaylistProxy.hostOf("https://p.example?x=1"));
        assertEquals("https://p.example", PlaylistProxy.hostOf("https://p.example#top"));
        assertEquals("https://p.example", PlaylistProxy.hostOf("https://p.example"));
    }

    @Test
    public void aServerThatAnswersAPlaylistOrOfflineIsUsableButNotOneThatRefuses() throws Exception {
        proxy.close();
        String[] statuses = {"200 OK", "404 Not Found", "403 Forbidden", "502 Bad Gateway"};
        try (ServerSocket server = new ServerSocket(0, statuses.length, java.net.InetAddress.getLoopbackAddress())) {
            Thread answering = new Thread(() -> {
                for (String status : statuses) {
                    try (java.net.Socket client = server.accept()) {
                        java.io.BufferedReader asked = new java.io.BufferedReader(new java.io.InputStreamReader(client.getInputStream(), java.nio.charset.StandardCharsets.US_ASCII));
                        for (String line = asked.readLine(); line != null && !line.isEmpty(); line = asked.readLine()) {
                            // The request's headers are read and dropped.
                        }
                        client.getOutputStream().write(("HTTP/1.1 " + status + "\r\nContent-Length: 0\r\nConnection: close\r\n\r\n")
                                .getBytes(java.nio.charset.StandardCharsets.US_ASCII));
                    } catch (IOException closed) {
                        return;
                    }
                }
            });
            answering.start();
            String url = "http://127.0.0.1:" + server.getLocalPort() + "/live/a";
            assertTrue(PlaylistProxy.HttpProbe.open(url).ok);
            assertTrue("offline", PlaylistProxy.HttpProbe.open(url).ok);
            assertFalse("refused", PlaylistProxy.HttpProbe.open(url).ok);
            assertFalse("failed", PlaylistProxy.HttpProbe.open(url).ok);
            answering.join(5000);
        }
    }

    @Test
    public void aServerThatTakesTheConnectionButNeverAnswersIsLeftAfterTheCheck() throws Exception {
        proxy.close();
        try (ServerSocket server = new ServerSocket(0, 1, java.net.InetAddress.getLoopbackAddress())) {
            java.util.List<java.net.Socket> held = new java.util.concurrent.CopyOnWriteArrayList<>();
            Thread taking = new Thread(() -> {
                try {
                    held.add(server.accept());
                    held.add(server.accept());
                } catch (IOException closed) {
                    // The test is over.
                }
            });
            taking.start();
            String url = "http://127.0.0.1:" + server.getLocalPort() + "/live/a";
            java.util.concurrent.FutureTask<String> check = new java.util.concurrent.FutureTask<>(() -> PlaylistProxy.answers(url));
            java.util.concurrent.FutureTask<Boolean> status = new java.util.concurrent.FutureTask<>(() -> PlaylistProxy.HttpProbe.open(url).ok);
            Thread probing = new Thread(status);
            probing.setDaemon(true);
            probing.start();
            Thread checking = new Thread(check);
            checking.setDaemon(true);
            checking.start();
            try {
                // IVS waits on this check: it ends, as a proxy that is down, soon after its time is up.
                assertEquals("", check.get(PlaylistProxy.CHECK_MILLIS + 3_000, java.util.concurrent.TimeUnit.MILLISECONDS));
                assertFalse(status.get(PlaylistProxy.CHECK_MILLIS + 3_000, java.util.concurrent.TimeUnit.MILLISECONDS));
                assertEquals(2, held.size());
            } finally {
                for (java.net.Socket socket : held) socket.close();
            }
        }
    }

    @Test
    public void anUnreachableOrBrokenAddressDoesntConnect() {
        proxy.close();
        assertEquals("", PlaylistProxy.answers("https://127.0.0.1:9/"));
        assertEquals("not an address", "", PlaylistProxy.answers("no address"));
        assertEquals("not HTTP", "", PlaylistProxy.answers("file:///nothing"));
    }

    @Test
    public void onlyDuringAdsKeepsStreamOpensOnTwitchAndServesBreaksWhileStitchedAdsIsOn() {
        Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_WHEN, "ads_only");
        address("https://proxy.example/{channel}");
        proxyAnswers(true);
        assertEquals("normal stream open stays direct on Twitch", USHER, PlaylistProxy.url(request));
        proxy.verify(() -> PlaylistProxy.answers(anyString()), never());
        assertEquals(java.util.List.of("https://proxy.example/some_channel"), PlaylistProxy.forBreakCandidates(USHER, null));
        assertTrue("non-live address is never proxied for a break", PlaylistProxy.forBreakCandidates(VIDEO, null).isEmpty());

        Fields.proxyUnchecked();
        PlaylistProxy.note("https://proxy.example/some_channel", false, StitchedAds.now());
        assertTrue("a proxy recently found down gives no candidates for a break without re-asking", PlaylistProxy.forBreakCandidates(USHER, null).isEmpty());
        PlaylistProxy.note("https://proxy.example/some_channel", true, StitchedAds.now());
        assertEquals(java.util.List.of("https://proxy.example/some_channel"), PlaylistProxy.forBreakCandidates(USHER, null));

        Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_WHEN, PlaylistProxy.WHEN_ALWAYS);
        Fields.proxyUnchecked();
        proxyAnswers(true);
        assertTrue("in always mode without an opened proxy, break candidates need no separate open", PlaylistProxy.forBreakCandidates(USHER, null).isEmpty());
        assertTrue("custom URL in always mode offers no extra break candidates once already opened",
                PlaylistProxy.forBreakCandidates(USHER, "https://proxy.example/some_channel").isEmpty());

        // Built-in presets offer ordered multi-region failover candidates (excluding any down host or already-opened proxy).
        Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "perfprod_asia");
        PlaylistProxy.note("https://eu.luminous.dev/live/some_channel", false, StitchedAds.now());
        assertEquals(java.util.List.of("https://as.luminous.dev/live/some_channel" + PlaylistProxy.QUERY),
                PlaylistProxy.forBreakCandidates(USHER, "https://lb-as.cdn-perfprod.com/live/some_channel" + PlaylistProxy.QUERY));
        address();
        assertTrue(PlaylistProxy.addresses().isEmpty());

        // When A1 (StitchedAds) is off, mid-stream switching cannot run, so "ads_only" falls back to proxying at open.
        address("https://proxy.example/{channel}");
        Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_WHEN, "ads_only");
        Switches.set(Features.ADS_STITCHED, false);
        assertEquals(USHER, PlaylistProxy.url(request));
        assertEquals("https://proxy.example/some_channel", PlaylistProxy.ROUTED.get(request).url);
        assertTrue(PlaylistProxy.forBreakCandidates(USHER, null).isEmpty());

        Switches.set(Features.ADS_STITCHED, true);
        Switches.set(Features.ADS_PLAYLIST_PROXY, false);
        assertTrue(PlaylistProxy.forBreakCandidates(USHER, null).isEmpty());

        Switches.set(Features.ADS_PLAYLIST_PROXY, true);
        Fields.proxyUnchecked();
        proxy.when(() -> PlaylistProxy.address()).thenThrow(new IllegalStateException("broken"));
        assertTrue(PlaylistProxy.forBreakCandidates(USHER, null).isEmpty());
        assertTrue(Guard.failed(Features.ADS_PLAYLIST_PROXY));
    }

    @Test
    public void onlyHttpsMediaPlaylistsOnTwitchOrThePickedCustomProxyHostAreAccepted() {
        String master = "https://proxy.example:8443/live/some_channel";
        assertNull(PlaylistProxy.variantUrl(null, master));
        assertNull(PlaylistProxy.variantUrl("https://[::1", master));
        assertNull(PlaylistProxy.variantUrl("http://euc11.playlist.ttvnw.net/v1/playlist/a.m3u8", master));
        assertNull(PlaylistProxy.variantUrl("https:///v1/playlist/a.m3u8", master));
        assertNull(PlaylistProxy.variantUrl("https://user@euc11.playlist.ttvnw.net/v1/playlist/a.m3u8", master));
        assertNull(PlaylistProxy.variantUrl("https://euc11.playlist.ttvnw.net:8443/v1/playlist/a.m3u8", master));
        assertEquals("https://playlist.ttvnw.net/v1/playlist/a.m3u8",
                PlaylistProxy.variantUrl("https://playlist.ttvnw.net/v1/playlist/a.m3u8", master));
        assertEquals("https://euc11.playlist.ttvnw.net/v1/playlist/a.m3u8",
                PlaylistProxy.variantUrl("https://euc11.playlist.ttvnw.net/v1/playlist/a.m3u8", master));
        assertNull("preset mode rejects non-Twitch variant hosts and relative paths",
                PlaylistProxy.variantUrl("https://proxy.example:8443/v1/playlist/a.m3u8", master));
        assertNull(PlaylistProxy.variantUrl("/v1/playlist/a.m3u8", master));
        assertNull(PlaylistProxy.variantUrl("//euc11.playlist.ttvnw.net/v1/playlist/a.m3u8", master));
        assertNull(PlaylistProxy.variantUrl("/v1/playlist/a.m3u8", null));
        address("https://proxy.example:8443/{channel}");
        assertEquals("https://proxy.example:8443/v1/playlist/a.m3u8",
                PlaylistProxy.variantUrl("https://proxy.example:8443/v1/playlist/a.m3u8", master));
        assertEquals("https://proxy.example:8443/v1/playlist/rel.m3u8",
                PlaylistProxy.variantUrl("/v1/playlist/rel.m3u8", master));
        assertEquals("relative path with :// inside query resolves cleanly against masterUrl",
                "https://proxy.example:8443/playlist?src=https://euc11.playlist.ttvnw.net/v1/playlist/a.m3u8",
                PlaylistProxy.variantUrl("/playlist?src=https://euc11.playlist.ttvnw.net/v1/playlist/a.m3u8", master));
        assertEquals("https://proxy.example:8443/live/chunks/1080p.m3u8",
                PlaylistProxy.variantUrl("chunks/1080p.m3u8", master));
        assertTrue(PlaylistProxy.allowsHost("https://proxy.example:8443"));
        assertFalse("preset hosts are disallowed while Custom URL is selected", PlaylistProxy.allowsHost("https://as.luminous.dev"));
        assertFalse(PlaylistProxy.allowsHost(null));
        Switches.set(Features.ADS_PLAYLIST_PROXY, false);
        assertFalse(PlaylistProxy.allowsHost("https://proxy.example:8443"));
        Switches.set(Features.ADS_PLAYLIST_PROXY, true);
        assertEquals("https://edge1.proxy.example/v1/playlist/a.m3u8",
                PlaylistProxy.variantUrl("https://edge1.proxy.example/v1/playlist/a.m3u8", master));
        assertEquals("https://edge1.proxy.example:8443/v1/playlist/a.m3u8",
                PlaylistProxy.variantUrl("https://edge1.proxy.example:8443/v1/playlist/a.m3u8", master));
        assertNull("subdomain on unrelated port is rejected",
                PlaylistProxy.variantUrl("https://edge1.proxy.example:9443/v1/playlist/a.m3u8", master));
        assertNull("single-label master host never matches subdomains",
                PlaylistProxy.variantUrl("https://edge.localhost/v1/a.m3u8", "https://localhost/live/ch"));
        assertNull("non-https masterUrl rejects subdomain fallback",
                PlaylistProxy.variantUrl("https://edge1.proxy.example/v1/a.m3u8", "http://proxy.example/live/ch"));
        assertNull("masterUrl without host rejects subdomain fallback",
                PlaylistProxy.variantUrl("https://edge1.proxy.example/v1/a.m3u8", "https:///live/ch"));
        assertNull("malformed relative path returns null cleanly",
                PlaylistProxy.variantUrl("bad path/a.m3u8", master));
        assertNull(PlaylistProxy.variantUrl("https://other.example/v1/playlist/a.m3u8", master));
        assertNull(PlaylistProxy.variantUrl("https://proxy.example:8443/v1/playlist/a.m3u8", null));
    }

    @Test
    public void proxyHealthDistinguishesTemporaryOutagesFromLongTermDeprecationAndNeverPersistsSecretCustomUrls() throws Exception {
        io.github.sabopura.violatv.core.MemoryPreferences healthStore = new io.github.sabopura.violatv.core.MemoryPreferences();
        android.content.Context ctx = org.mockito.Mockito.mock(android.content.Context.class);
        android.content.Context appCtx = org.mockito.Mockito.mock(android.content.Context.class);
        org.mockito.Mockito.when(ctx.getApplicationContext()).thenReturn(appCtx);
        org.mockito.Mockito.when(ctx.getSharedPreferences(org.mockito.ArgumentMatchers.eq(PlaylistProxy.HEALTH_FILE), org.mockito.ArgumentMatchers.anyInt()))
                .thenReturn(healthStore);
        org.mockito.Mockito.when(appCtx.getSharedPreferences(org.mockito.ArgumentMatchers.eq(PlaylistProxy.HEALTH_FILE), org.mockito.ArgumentMatchers.anyInt()))
                .thenReturn(healthStore);

        // Unconfigured context (getSharedPreferences == null) and null context do not throw.
        android.content.Context bareCtx = org.mockito.Mockito.mock(android.content.Context.class);
        assertEquals("Not checked", PlaylistProxy.lastCheckedLabelAt(bareCtx, false, 1_000_000L));
        assertEquals("未確認", PlaylistProxy.lastCheckedLabel(null, true));
        PlaylistProxy.noteProbe("https://as.luminous.dev/live/ch", new PlaylistProxy.ProbeResult(true, 404, 120), 100L, 1_000L, bareCtx);
        Fields.proxyUnchecked();

        // HostHealth decode guards against null, wrong arity, and non-numeric values.
        assertNull(PlaylistProxy.HostHealth.decode(null));
        assertNull(PlaylistProxy.HostHealth.decode("1,200,50"));
        assertNull(PlaylistProxy.HostHealth.decode("1,abc,50,1000,1,1"));
        PlaylistProxy.HostHealth decoded = PlaylistProxy.HostHealth.decode("0,403,850,9000,2,5");
        org.junit.Assert.assertNotNull(decoded);
        assertFalse(decoded.lastOk);
        assertEquals(403, decoded.lastCode);
        assertEquals(850, decoded.lastMs);
        assertEquals(9000L, decoded.wallAt);
        assertEquals(2, decoded.okCount);
        assertEquals(5, decoded.totalCount);

        // Initial unchecked state: 4 normal presets and Custom URL are selectable; PerfProd North America is bottom/non-recommended and locked.
        assertEquals(5, PlaylistProxy.PRESET_COUNT);
        assertEquals("luminous_asia", PlaylistProxy.presetValue(0));
        assertEquals("perfprod_north_america", PlaylistProxy.presetValue(4));
        PlaylistProxy.OptionInfo lumUncheckedJa = PlaylistProxy.optionInfoAt(ctx, "luminous_asia", true, 1_000L, 10_000L);
        assertEquals(PlaylistProxy.STATE_UNCHECKED, lumUncheckedJa.state);
        assertTrue(lumUncheckedJa.selectable);
        assertTrue(lumUncheckedJa.summary.contains("普段は安定稼働"));
        PlaylistProxy.OptionInfo euOccasionalEn = PlaylistProxy.optionInfoAt(ctx, "perfprod_europe", false, 1_000L, 10_000L);
        assertEquals(PlaylistProxy.STATE_UNCHECKED, euOccasionalEn.state);
        assertTrue(euOccasionalEn.selectable);
        assertTrue(euOccasionalEn.summary.contains("99% yearly"));
        PlaylistProxy.OptionInfo naInitialJa = PlaylistProxy.optionInfoAt(ctx, "perfprod_north_america", true, 1_000L, 10_000L);
        assertEquals(PlaylistProxy.STATE_DOWN_LONG, naInitialJa.state);
        assertFalse("long-term dead preset is locked against accidental selection", naInitialJa.selectable);
        assertTrue(naInitialJa.summary.contains("長期停止中"));
        PlaylistProxy.OptionInfo naInitialEn = PlaylistProxy.optionInfoAt(ctx, "perfprod_north_america", false, 1_000L, 10_000L);
        assertFalse(naInitialEn.selectable);
        assertTrue(naInitialEn.summary.contains("Long-term outage"));
        PlaylistProxy.OptionInfo unknown = PlaylistProxy.optionInfoAt(ctx, "unknown_option", false, 1_000L, 10_000L);
        assertEquals(PlaylistProxy.STATE_UNCHECKED, unknown.state);
        assertTrue(unknown.selectable);
        assertNull(PlaylistProxy.activeFallbackNotice(ctx, true));

        // Saved perfprod_north_america automatically puts healthy leading presets FIRST in addresses() and shows long-term notice.
        Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "perfprod_north_america");
        java.util.List<String> demotedOrder = PlaylistProxy.addresses();
        assertEquals("https://as.luminous.dev/live/{channel}" + PlaylistProxy.QUERY, demotedOrder.get(0));
        assertEquals("https://lb-na.cdn-perfprod.com/live/{channel}" + PlaylistProxy.QUERY, demotedOrder.get(demotedOrder.size() - 1));
        assertTrue(PlaylistProxy.activeFallbackNotice(ctx, true).contains("長期停止中"));
        assertTrue(PlaylistProxy.activeFallbackNotice(ctx, false).contains("long-term outage"));

        // canProbeCustom accepts only pure channel-placeholder templates (never {url} or bare hosts that need Twitch tokens).
        assertTrue(PlaylistProxy.canProbeCustom("https://as.luminous.dev/live/{channel}" + PlaylistProxy.QUERY));
        assertTrue(PlaylistProxy.canProbeCustom("https://eu2.luminous.dev/live/$channel"));
        assertFalse(PlaylistProxy.canProbeCustom("https://p.example/?u={url}"));
        assertFalse(PlaylistProxy.canProbeCustom("https://p.example/live/$channel?orig={url}"));
        assertFalse(PlaylistProxy.canProbeCustom("https://p.example/"));

        // When a built-in preset is selected (!customPicked), saved custom URLs are NEVER contacted by checkAllAsync.
        java.util.List<String> contacted = java.util.Collections.synchronizedList(new java.util.ArrayList<>());
        PlaylistProxy.HttpProbe.transport = u -> {
            contacted.add(u);
            return new PlaylistProxy.ProbeResult(true, 404, 200);
        };
        address("https://saved-secret.example/{channel}?k=1");
        Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "luminous_asia");
        java.util.concurrent.CountDownLatch presetOnlyDone = new java.util.concurrent.CountDownLatch(1);
        Runnable presetOnlyListener = presetOnlyDone::countDown;
        PlaylistProxy.addListener(presetOnlyListener);
        assertTrue(PlaylistProxy.checkAllAsync(ctx, Runnable::run));
        assertTrue(presetOnlyDone.await(5, java.util.concurrent.TimeUnit.SECONDS));
        PlaylistProxy.removeListener(presetOnlyListener);
        for (String hit : contacted) {
            assertFalse("saved custom URL must never be contacted while a preset is selected: " + hit, hit.contains("saved-secret"));
        }
        Fields.proxyUnchecked();
        healthStore.edit().clear().apply();

        // Custom URL optionInfo & customStatus: 4 channel URLs + 1 {url} + 1 bare host -> probes only first 3 channel URLs, never blacklisting {url}/bare host!
        address("https://secret1.example/{channel}?k=1",
                "https://urlonly.example/?u={url}",
                "https://barehost.example",
                "https://secret2.example/{channel}?k=2",
                "https://secret3.example/{channel}?k=3",
                "https://secret4.example/{channel}?k=4");
        assertNull("custom selection never shows preset fallback banner", PlaylistProxy.activeFallbackNotice(ctx, false));
        assertTrue(PlaylistProxy.optionInfo(ctx, "custom", true).summary.contains("6 件設定済み"));
        assertTrue(PlaylistProxy.optionInfo(ctx, "custom", false).summary.contains("6 configured"));

        // Mock HttpProbe.transport across all worker threads: luminous_asia/europe/perfprod_asia answer, perfprod_europe times out, perfprod_na 403, secret1/2 answer.
        contacted.clear();
        PlaylistProxy.HttpProbe.transport = u -> {
            contacted.add(u);
            if (u.contains("as.luminous.dev")) return new PlaylistProxy.ProbeResult(true, 404, 480);
            if (u.contains("eu.luminous.dev")) return new PlaylistProxy.ProbeResult(true, 200, 0);
            if (u.contains("lb-as.cdn-perfprod.com")) return new PlaylistProxy.ProbeResult(true, 404, 620);
            if (u.contains("lb-eu.cdn-perfprod.com")) return new PlaylistProxy.ProbeResult(false, 0, 3000);
            if (u.contains("lb-na.cdn-perfprod.com")) return new PlaylistProxy.ProbeResult(false, 403, 820);
            if (u.contains("secret1.example")) return new PlaylistProxy.ProbeResult(true, 200, 320);
            if (u.contains("secret2.example")) return new PlaylistProxy.ProbeResult(true, 200, 180);
            if (u.contains("secret3.example")) return null;
            return new PlaylistProxy.ProbeResult(false, 502, 500);
        };

        java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
        Runnable doneListener = done::countDown;
        PlaylistProxy.addListener(doneListener);
        assertTrue(PlaylistProxy.checkAllAsync(ctx, Runnable::run));
        assertTrue(done.await(5, java.util.concurrent.TimeUnit.SECONDS));
        PlaylistProxy.removeListener(doneListener);
        assertFalse(PlaylistProxy.isChecking());
        for (String hit : contacted) {
            assertFalse("{url} proxy must not be synthetically probed: " + hit, hit.contains("urlonly.example"));
            assertFalse("bare-host proxy must not be synthetically probed: " + hit, hit.contains("barehost.example"));
            assertFalse("4th channel proxy past MAX_CUSTOM_PROBES must not be probed: " + hit, hit.contains("secret4.example"));
        }
        assertFalse(PlaylistProxy.down("https://urlonly.example/?u=x", StitchedAds.now()));
        assertFalse(PlaylistProxy.down("https://barehost.example/api/channel/hls/ch.m3u8", StitchedAds.now()));

        // Custom URL shows fastest 180 ms in both optionInfo and customStatus, AND secret URLs are NEVER persisted to SharedPreferences!
        assertTrue(PlaylistProxy.optionInfo(ctx, "custom", true).summary.contains("180 ms"));
        assertTrue(PlaylistProxy.optionInfo(ctx, "custom", false).summary.contains("180 ms"));
        assertTrue(PlaylistProxy.customStatus(true).contains("応答確認済み（180 ms）"));
        assertTrue(PlaylistProxy.customStatus(false).contains("Answering (180 ms)"));
        address("bad line", "https://secret2.example/{channel}?k=2");
        assertTrue(PlaylistProxy.customStatus(true).contains("応答確認済み（180 ms）"));
        assertTrue(PlaylistProxy.customStatus(false).contains("Answering (180 ms)"));
        for (String savedKey : healthStore.getAll().keySet()) {
            assertFalse("secret custom host must never be written to disk: " + savedKey, savedKey.contains("secret"));
        }

        // All custom URLs failing reports unreachable in optionInfo and customStatus, while keeping Custom URL selectable.
        PlaylistProxy.noteProbe("https://failcustom.example/live/ch", new PlaylistProxy.ProbeResult(false, 502, 200),
                StitchedAds.now(), System.currentTimeMillis(), ctx);
        address("https://failcustom.example/{channel}");
        PlaylistProxy.OptionInfo failedCustomJa = PlaylistProxy.optionInfo(ctx, "custom", true);
        assertEquals(PlaylistProxy.STATE_DOWN_TEMP, failedCustomJa.state);
        assertTrue(failedCustomJa.selectable);
        assertTrue(failedCustomJa.summary.contains("応答なし"));
        assertTrue(PlaylistProxy.optionInfo(ctx, "custom", false).summary.contains("Unreachable"));
        assertTrue(PlaylistProxy.customStatus(true).contains("応答なし"));
        assertTrue(PlaylistProxy.customStatus(false).contains("Unreachable"));
        address();
        assertEquals(PlaylistProxy.STATE_UNCHECKED, PlaylistProxy.optionInfo(ctx, "custom", true).state);
        assertEquals(PlaylistProxy.STATE_UNCHECKED, PlaylistProxy.optionInfo(ctx, "custom", false).state);

        // Online presets show latency (when >0) and success tally; temporary outage locks selection while framing usual reliability!
        long nowMono = StitchedAds.now();
        long nowWall = System.currentTimeMillis();
        PlaylistProxy.OptionInfo lumOnlineJa = PlaylistProxy.optionInfoAt(ctx, "luminous_asia", true, nowMono, nowWall);
        assertEquals(PlaylistProxy.STATE_ONLINE, lumOnlineJa.state);
        assertTrue(lumOnlineJa.selectable);
        assertTrue(lumOnlineJa.summary.contains("480 ms"));
        assertTrue(lumOnlineJa.summary.contains("成功 1/1"));
        PlaylistProxy.OptionInfo lumEuOnlineEn = PlaylistProxy.optionInfoAt(ctx, "luminous_europe", false, nowMono, nowWall);
        assertEquals(PlaylistProxy.STATE_ONLINE, lumEuOnlineEn.state);
        assertFalse("0 ms omits parenthesized latency", lumEuOnlineEn.summary.contains("0 ms"));

        PlaylistProxy.OptionInfo ppEuDownJa = PlaylistProxy.optionInfoAt(ctx, "perfprod_europe", true, nowMono, nowWall);
        assertEquals(PlaylistProxy.STATE_DOWN_TEMP, ppEuDownJa.state);
        assertFalse("temporarily unreachable preset is locked while healthy alternatives exist", ppEuDownJa.selectable);
        assertTrue(ppEuDownJa.summary.contains("一時応答なし"));
        assertTrue(ppEuDownJa.summary.contains("年間99%"));
        PlaylistProxy.OptionInfo ppEuDownEn = PlaylistProxy.optionInfoAt(ctx, "perfprod_europe", false, nowMono, nowWall);
        assertFalse(ppEuDownEn.selectable);
        assertTrue(ppEuDownEn.summary.contains("Temporarily unreachable"));

        // HTTP error code is shown on both temporary and long-term outages; activeFallbackNotice reassures viewers on perfprod_europe.
        PlaylistProxy.noteProbe("https://lb-eu.cdn-perfprod.com/live/twitch", new PlaylistProxy.ProbeResult(false, 502, 400),
                nowMono, nowWall, ctx);
        assertTrue(PlaylistProxy.optionInfoAt(ctx, "perfprod_europe", true, nowMono, nowWall).summary.contains("HTTP 502"));
        assertTrue(PlaylistProxy.optionInfoAt(ctx, "perfprod_europe", false, nowMono, nowWall).summary.contains("HTTP 502"));
        assertTrue(PlaylistProxy.optionInfoAt(ctx, "perfprod_north_america", true, nowMono, nowWall).summary.contains("HTTP 403"));
        assertTrue(PlaylistProxy.optionInfoAt(ctx, "perfprod_north_america", false, nowMono, nowWall).summary.contains("HTTP 403"));
        Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "perfprod_europe");
        assertTrue(PlaylistProxy.activeFallbackNotice(ctx, true).contains("一時応答がないため"));
        assertTrue(PlaylistProxy.activeFallbackNotice(ctx, false).contains("temporarily unreachable"));
        Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "luminous_asia");
        assertNull(PlaylistProxy.activeFallbackNotice(ctx, true));

        // After TEMP_LOCK_MILLIS (30m) and monotonic cooldown, a prior temporary outage stays amber ("last check") but unlocks selection.
        long laterMono = nowMono + PlaylistProxy.DOWN_MILLIS + 1_000L;
        long laterWall = nowWall + PlaylistProxy.TEMP_LOCK_MILLIS + 1_000L;
        PlaylistProxy.OptionInfo ppEuStaleJa = PlaylistProxy.optionInfoAt(ctx, "perfprod_europe", true, laterMono, laterWall);
        assertEquals(PlaylistProxy.STATE_DOWN_TEMP, ppEuStaleJa.state);
        assertTrue(ppEuStaleJa.selectable);
        assertTrue(ppEuStaleJa.summary.contains("前回は応答なし"));
        assertTrue(PlaylistProxy.optionInfoAt(ctx, "perfprod_europe", false, laterMono, laterWall).summary.contains("Unreachable last check"));

        // Reloading from SharedPreferences after process restart restores built-in preset history (ignoring corrupt entries and keeping newer in-memory entries).
        Fields.proxyUnchecked();
        healthStore.edit().putString("perfprod_asia", "corrupt_entry").apply();
        PlaylistProxy.noteProbe("https://eu.luminous.dev/live/twitch", new PlaylistProxy.ProbeResult(true, 200, 210), nowMono, nowWall, null);
        PlaylistProxy.OptionInfo reloadedLum = PlaylistProxy.optionInfo(ctx, "luminous_asia", false);
        assertEquals(PlaylistProxy.STATE_ONLINE, reloadedLum.state);
        assertTrue(reloadedLum.summary.contains("480 ms"));
        // Subsequent note without explicit ms preserves prior measured latency when still online.
        PlaylistProxy.note("https://as.luminous.dev/live/twitch", true, nowMono + 10L);
        assertTrue(PlaylistProxy.optionInfo(ctx, "luminous_asia", true).summary.contains("480 ms"));

        // When ALL 4 normal presets fail at once (device offline), selection is NOT locked out; if deprecated answers, it unlocks and serves as alternative.
        for (int i = 0; i < 4; i++) {
            PlaylistProxy.noteProbe(PlaylistProxy.replacePlaceholders(PlaylistProxy.PRESETS[i][1], PlaylistProxy.CHANNEL_TOKENS, "twitch"),
                    new PlaylistProxy.ProbeResult(false, 0, 3000), nowMono, nowWall, ctx);
        }
        PlaylistProxy.OptionInfo allOfflineJa = PlaylistProxy.optionInfoAt(ctx, "luminous_asia", true, nowMono, nowWall);
        assertTrue("offline device never locks out all normal presets", allOfflineJa.selectable);
        assertTrue(allOfflineJa.summary.contains("端末の通信を確認"));
        assertTrue(PlaylistProxy.optionInfoAt(ctx, "luminous_asia", false, nowMono, nowWall).summary.contains("Check device connection"));

        // If perfprod_north_america ever answers fresh, it turns STATE_ONLINE, becomes selectable, is placed first when picked, and counts as an alternative.
        PlaylistProxy.noteProbe("https://lb-na.cdn-perfprod.com/live/twitch",
                new PlaylistProxy.ProbeResult(true, 200, 640), nowMono, nowWall, ctx);
        PlaylistProxy.OptionInfo naBackJa = PlaylistProxy.optionInfoAt(ctx, "perfprod_north_america", true, nowMono, nowWall);
        assertEquals(PlaylistProxy.STATE_ONLINE, naBackJa.state);
        assertTrue(naBackJa.selectable);
        assertTrue(naBackJa.summary.contains("640 ms"));
        assertTrue(PlaylistProxy.optionInfoAt(ctx, "perfprod_north_america", false, nowMono, nowWall).summary.contains("Answering again"));
        assertFalse("online deprecated preset acts as live alternative so down normal preset locks",
                PlaylistProxy.optionInfoAt(ctx, "luminous_asia", false, nowMono, nowWall).selectable);
        Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "perfprod_north_america");
        assertEquals("https://lb-na.cdn-perfprod.com/live/{channel}" + PlaylistProxy.QUERY, PlaylistProxy.addresses().get(0));
        // Once DEPRECATED_FRESH_MILLIS expires (or if down() holds), deprecated reverts to STATE_DOWN_LONG.
        assertEquals(PlaylistProxy.STATE_DOWN_LONG,
                PlaylistProxy.optionInfoAt(ctx, "perfprod_north_america", false, laterMono, nowWall + PlaylistProxy.DEPRECATED_FRESH_MILLIS + 1L).state);
        PlaylistProxy.note("https://lb-na.cdn-perfprod.com/live/twitch", false, nowMono + 5L);
        assertEquals(PlaylistProxy.STATE_DOWN_LONG,
                PlaylistProxy.optionInfoAt(ctx, "perfprod_north_america", false, nowMono + 6L, nowWall).state);

        // Relative timestamps cover <1m, minutes, hours, and days in both languages.
        Fields.write(PlaylistProxy.class, "lastCheckedAt", 1_000_000L);
        assertEquals("たった今確認", PlaylistProxy.lastCheckedLabelAt(ctx, true, 1_000_000L + 30_000L));
        assertEquals("Checked just now", PlaylistProxy.lastCheckedLabelAt(ctx, false, 1_000_000L + 30_000L));
        assertEquals("5 分前に確認", PlaylistProxy.lastCheckedLabelAt(ctx, true, 1_000_000L + 5 * 60_000L));
        assertEquals("Checked 5m ago", PlaylistProxy.lastCheckedLabelAt(ctx, false, 1_000_000L + 5 * 60_000L));
        assertEquals("2 時間前に確認", PlaylistProxy.lastCheckedLabelAt(ctx, true, 1_000_000L + 2 * 3_600_000L));
        assertEquals("Checked 2h ago", PlaylistProxy.lastCheckedLabelAt(ctx, false, 1_000_000L + 2 * 3_600_000L));
        assertEquals("3 日前に確認", PlaylistProxy.lastCheckedLabelAt(ctx, true, 1_000_000L + 3 * 86_400_000L));
        assertEquals("Checked 3d ago", PlaylistProxy.lastCheckedLabelAt(ctx, false, 1_000_000L + 3 * 86_400_000L));

        // Single-flight guard on checkAllAsync + null getApplicationContext fallback + single shared deadline across hung workers + joinQuietly interrupt.
        ((java.util.concurrent.atomic.AtomicBoolean) Fields.read(PlaylistProxy.class, "CHECKING")).set(true);
        assertTrue(PlaylistProxy.isChecking());
        assertFalse(PlaylistProxy.checkAllAsync(bareCtx, Runnable::run));
        ((java.util.concurrent.atomic.AtomicBoolean) Fields.read(PlaylistProxy.class, "CHECKING")).set(false);
        java.util.concurrent.CountDownLatch bareDone = new java.util.concurrent.CountDownLatch(1);
        Runnable bareListener = bareDone::countDown;
        PlaylistProxy.addListener(bareListener);
        assertTrue(PlaylistProxy.checkAllAsync(bareCtx, Runnable::run));
        assertTrue(bareDone.await(5, java.util.concurrent.TimeUnit.SECONDS));
        PlaylistProxy.removeListener(bareListener);
        assertTrue(PlaylistProxy.checkAllAsync(null, Runnable::run));
        while (PlaylistProxy.isChecking()) Thread.sleep(5);

        // 5 blocked workers share a single 70ms deadline rather than waiting 5 * 70ms sequentially.
        java.util.concurrent.CountDownLatch releaseHung = new java.util.concurrent.CountDownLatch(1);
        PlaylistProxy.HttpProbe.transport = u -> {
            try {
                releaseHung.await(2, java.util.concurrent.TimeUnit.SECONDS);
            } catch (InterruptedException ignored) {
            }
            return null;
        };
        PlaylistProxy.probeJoinMillis = 70L;
        long beforeHung = System.nanoTime();
        PlaylistProxy.checkAllNow(bareCtx);
        long hungElapsedMs = (System.nanoTime() - beforeHung) / 1_000_000L;
        releaseHung.countDown();
        assertTrue("5 hung workers must share one deadline (< 280ms), elapsed=" + hungElapsedMs, hungElapsedMs < 280L);

        Thread sleeper = new Thread(() -> {
            try {
                Thread.sleep(5_000L);
            } catch (InterruptedException ignored) {
            }
        });
        sleeper.setDaemon(true);
        sleeper.start();
        Thread.currentThread().interrupt();
        PlaylistProxy.joinQuietly(sleeper, 1_000L);
        assertTrue("joinQuietly preserves thread interrupt flag", Thread.interrupted());
        sleeper.interrupt();
    }

    @Test
    public void unpatchedTheBridgeGivesNoAddress() {
        proxy.close();
        assertNull(PlaylistProxy.urlOf(request));
    }

    @Test
    public void aStatusCheckForAnOfflineChannelDoesNotAuthorizeALiveRoute() {
        address("https://proxy.example/{channel}");
        PlaylistProxy.noteProbe("https://proxy.example/twitch", new PlaylistProxy.ProbeResult(true, 404, 90),
                StitchedAds.now(), System.currentTimeMillis(), null);
        assertFalse(PlaylistProxy.down("https://proxy.example/twitch", StitchedAds.now()));
        proxyAnswers(false);
        assertEquals(USHER, PlaylistProxy.url(request));
        proxy.verify(() -> PlaylistProxy.answers("https://proxy.example/some_channel"));
    }

    @Test
    public void aLiveRouteMustServeAUsableMasterEvenWhenTheStatusPageWorks() throws Exception {
        proxy.close();
        String[] replies = {"<html>not a playlist</html>", "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=1\nhttps://untrusted.example/stream\n", "",
                "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=1,RESOLUTION=640x360\nhttps://apn.playlist.ttvnw.net/live/1\n"};
        try (ServerSocket server = new ServerSocket(0, replies.length, java.net.InetAddress.getLoopbackAddress())) {
            Thread answering = new Thread(() -> {
                for (String body : replies) {
                    try (java.net.Socket client = server.accept()) {
                        java.io.BufferedReader in = new java.io.BufferedReader(new java.io.InputStreamReader(client.getInputStream(), java.nio.charset.StandardCharsets.US_ASCII));
                        for (String line = in.readLine(); line != null && !line.isEmpty(); line = in.readLine()) {
                            // Consume the request headers.
                        }
                        String status = body.isEmpty() ? "404 Not Found" : "200 OK";
                        client.getOutputStream().write(("HTTP/1.1 " + status + "\r\nContent-Length: " + body.length() + "\r\nConnection: close\r\n\r\n" + body)
                                .getBytes(java.nio.charset.StandardCharsets.US_ASCII));
                    } catch (IOException closed) {
                        return;
                    }
                }
            });
            answering.start();
            String url = "http://127.0.0.1:" + server.getLocalPort() + "/live/a";
            assertEquals("", PlaylistProxy.answers(url));
            assertEquals("", PlaylistProxy.answers(url));
            assertNull(PlaylistProxy.loadMaster(url, StitchedAds.now()));
            assertFalse("one offline channel is not an outage", PlaylistProxy.down(url, StitchedAds.now()));
            assertEquals(replies[3], PlaylistProxy.loadMaster(url + "b", StitchedAds.now()));
            answering.join(5000);
        }
    }

    @Test
    public void anInvalidStatusAddressIsReportedAsUnreachable() {
        PlaylistProxy.ProbeResult result = PlaylistProxy.HttpProbe.open("missing scheme");
        assertFalse(result.ok);
        assertEquals(0, result.code);
        assertTrue(result.ms > 0);
    }

    @Test
    public void aRedirectMustNotReachItsTargetEvenFromTheStatusCheck() throws Exception {
        proxy.close();
        try (ServerSocket server = new ServerSocket(0, 4, java.net.InetAddress.getLoopbackAddress())) {
            String url = "http://127.0.0.1:" + server.getLocalPort() + "/";
            java.util.concurrent.atomic.AtomicInteger redirected = new java.util.concurrent.atomic.AtomicInteger();
            Thread answering = new Thread(() -> {
                while (!server.isClosed()) {
                    try (java.net.Socket client = server.accept()) {
                        java.io.BufferedReader in = new java.io.BufferedReader(new java.io.InputStreamReader(client.getInputStream()));
                        boolean target = in.readLine().contains("/other");
                        while (!in.readLine().isEmpty()) { }
                        if (target) redirected.incrementAndGet();
                        String status = target ? "200 OK" : "302 Found\r\nLocation: " + url + "other";
                        client.getOutputStream().write(("HTTP/1.1 " + status + "\r\nContent-Length: 0\r\nConnection: close\r\n\r\n")
                                .getBytes(java.nio.charset.StandardCharsets.US_ASCII));
                    } catch (IOException closed) {
                        return;
                    }
                }
            });
            answering.setDaemon(true);
            answering.start();
            assertEquals("", PlaylistProxy.answers(url));
            assertFalse(PlaylistProxy.HttpProbe.open(url).ok);
            assertEquals(0, redirected.get());
        }
    }
}
