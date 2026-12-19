package io.github.sabopura.violatv.ads;

import io.github.sabopura.violatv.Fields;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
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
        proxy.when(() -> PlaylistProxy.answers(anyString())).thenReturn(answers);
    }

    @Test
    public void onWithAProxyThatAnswersTheStreamsPlaylistComesFromTheProxy() {
        address("https://proxy.example/{channel}");
        proxyAnswers(true);
        assertEquals("https://proxy.example/some_channel", PlaylistProxy.url(request));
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
        assertEquals("https://as.luminous.dev/live/some_channel" + PlaylistProxy.QUERY, PlaylistProxy.url(request));
        assertEquals(USHER, PlaylistProxy.usherOf("https://as.luminous.dev/live/some_channel" + PlaylistProxy.QUERY));
        assertEquals(VIDEO, PlaylistProxy.usherOf(VIDEO));
        assertNull(PlaylistProxy.usherOf(null));

        // If the viewer picked perfprod_asia and it is down, "always" mode automatically fails over to luminous_asia!
        Fields.proxyUnchecked();
        Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "perfprod_asia");
        proxy.when(() -> PlaylistProxy.answers(anyString())).thenAnswer(c -> ((String) c.getArgument(0)).contains("luminous.dev"));
        String failedOver = PlaylistProxy.url(request);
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
        proxy.when(() -> PlaylistProxy.answers(anyString())).thenAnswer(c -> ((String) c.getArgument(0)).contains("backup.example"));
        assertEquals("https://backup.example/live/some_channel", PlaylistProxy.url(request));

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
    public void aProxyThatAnswersIsCheckedAgainOnlyAfterAMinute() {
        proxyAnswers(true);
        assertTrue(PlaylistProxy.reachable("https://p.example/a", 1_000_000));
        assertTrue(PlaylistProxy.reachable("https://p.example/b", 1_000_000 + PlaylistProxy.UP_MILLIS - 1));
        proxy.verify(() -> PlaylistProxy.answers(anyString()), times(1));
        assertTrue(PlaylistProxy.reachable("https://p.example/c", 1_000_000 + PlaylistProxy.UP_MILLIS));
        proxy.verify(() -> PlaylistProxy.answers(anyString()), times(2));
    }

    @Test
    public void aProxyFoundDownIsLeftOutForFiveMinutesThenTriedAgain() {
        proxyAnswers(false);
        assertFalse(PlaylistProxy.reachable("https://p.example/a", 1_000_000));
        proxyAnswers(true);
        assertFalse(PlaylistProxy.reachable("https://p.example/a", 1_000_000 + PlaylistProxy.DOWN_MILLIS - 1));
        proxy.verify(() -> PlaylistProxy.answers(anyString()), times(1));
        assertTrue(PlaylistProxy.reachable("https://p.example/a", 1_000_000 + PlaylistProxy.DOWN_MILLIS));
        assertTrue("up again, it is no longer counted down", PlaylistProxy.reachable("https://p.example/a", 1_000_000 + PlaylistProxy.DOWN_MILLIS + 1));
        proxy.verify(() -> PlaylistProxy.answers(anyString()), times(2));
    }

    @Test
    public void aNewProxyAddressIsCheckedAtOnce() {
        proxyAnswers(false);
        assertFalse(PlaylistProxy.reachable("https://old.example/a", 1_000_000));
        proxyAnswers(true);
        assertTrue(PlaylistProxy.reachable("https://new.example/a", 1_000_001));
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
            assertTrue(PlaylistProxy.answers(url));
            assertTrue("offline", PlaylistProxy.answers(url));
            assertFalse("refused", PlaylistProxy.answers(url));
            assertFalse("failed", PlaylistProxy.answers(url));
            answering.join(5000);
        }
    }

    @Test
    public void aServerThatTakesTheConnectionButNeverAnswersIsLeftAfterTheCheck() throws Exception {
        proxy.close();
        try (ServerSocket server = new ServerSocket(0, 1, java.net.InetAddress.getLoopbackAddress())) {
            java.util.List<java.net.Socket> held =java.util.Collections.synchronizedList(new java.util.ArrayList<>());
            Thread taking = new Thread(() -> {
                try {
                    held.add(server.accept());
                } catch (IOException closed) {
                    // The test is over.
                }
            });
            taking.start();
            String url = "http://127.0.0.1:" + server.getLocalPort() + "/live/a";
            java.util.concurrent.FutureTask<Boolean> check = new java.util.concurrent.FutureTask<>(() -> PlaylistProxy.answers(url));
            Thread checking = new Thread(check);
            checking.setDaemon(true);
            checking.start();
            try {
                // IVS waits on this check: it ends, as a proxy that is down, soon after its time is up.
                assertFalse(check.get(PlaylistProxy.CHECK_MILLIS + 3_000, java.util.concurrent.TimeUnit.MILLISECONDS));
            } finally {
                for (java.net.Socket socket : held) socket.close();
            }
        }
    }

    @Test
    public void anUnreachableOrBrokenAddressDoesntConnect() {
        proxy.close();
        assertFalse(PlaylistProxy.answers("https://127.0.0.1:9/"));
        assertFalse("not an address", PlaylistProxy.answers("no address"));
        assertFalse("not HTTP", PlaylistProxy.answers("file:///nothing"));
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
        assertEquals("https://proxy.example/some_channel", PlaylistProxy.url(request));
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
        assertNull("preset mode rejects non-Twitch variant hosts",
                PlaylistProxy.variantUrl("https://proxy.example:8443/v1/playlist/a.m3u8", master));
        address("https://proxy.example:8443/{channel}");
        assertEquals("https://proxy.example:8443/v1/playlist/a.m3u8",
                PlaylistProxy.variantUrl("https://proxy.example:8443/v1/playlist/a.m3u8", master));
        assertNull(PlaylistProxy.variantUrl("https://other.example/v1/playlist/a.m3u8", master));
        assertNull(PlaylistProxy.variantUrl("https://proxy.example:8443/v1/playlist/a.m3u8", null));
    }

    @Test
    public void unpatchedTheBridgeGivesNoAddress() {
        proxy.close();
        assertNull(PlaylistProxy.urlOf(request));
    }
}
