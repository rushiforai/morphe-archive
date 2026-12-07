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
        proxy.when(() -> PlaylistProxy.urlOf(request)).thenThrow(ivs).thenReturn(USHER);
        try {
            PlaylistProxy.url(request);
            org.junit.Assert.fail("IVS's own error is IVS's");
        } catch (IllegalStateException thrown) {
            assertTrue(thrown == ivs);
        }
        proxy.verify(() -> PlaylistProxy.urlOf(request), times(1));
        assertFalse(Guard.failed(Features.ADS_PLAYLIST_PROXY));
    }

    @Test
    public void aPresetIsUsedUntilTheViewerPicksTheirOwn() {
        proxyAnswers(true);
        assertEquals("https://lb-as.cdn-perfprod.com/live/some_channel" + PlaylistProxy.QUERY, PlaylistProxy.url(request));
        Switches.choose(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, "luminous_europe");
        assertEquals("https://eu.luminous.dev/live/{channel}" + PlaylistProxy.QUERY, PlaylistProxy.address());
        // Every preset is one of the choice's options, and every option but the viewer's own is a preset.
        java.util.List<String> values = new java.util.ArrayList<>(java.util.Arrays.asList(Features.CHOICE_VALUES[Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER]));
        for (String[] preset : PlaylistProxy.PRESETS) assertTrue(preset[0], values.remove(preset[0]));
        assertEquals(java.util.List.of("custom"), values);
    }

    @Test
    public void theAddressIsTheFirstHttpsLine() {
        address();
        assertNull(PlaylistProxy.address());
        address("http://plain.example/", "  https://proxy.example/{url}  ", "https://second.example/");
        assertEquals("https://proxy.example/{url}", PlaylistProxy.address());
        address("ftp://nothing.example/");
        assertNull(PlaylistProxy.address());
    }

    @Test
    public void theProxyGetsTheChannelTheWholeAddressOrTwitchsPath() throws IOException {
        assertEquals("https://p.example/live/some_channel.m3u8", PlaylistProxy.proxied(USHER, "https://p.example/live/{channel}.m3u8"));
        assertEquals("https://p.example/?u=https%3A%2F%2Fusher.ttvnw.net%2Fapi%2Fchannel%2Fhls%2Fsome_channel.m3u8%3Ftoken%3Dt%26sig%3Ds",
                PlaylistProxy.proxied(USHER, "https://p.example/?u={url}"));
        assertEquals("https://p.example/api/channel/hls/some_channel.m3u8?token=t&sig=s", PlaylistProxy.proxied(USHER, "https://p.example/"));
        assertEquals("https://p.example/base/api/v2/channel/hls/other.m3u8", PlaylistProxy.proxied(USHER_V2, "https://p.example/base"));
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
    public void unpatchedTheBridgeGivesNoAddress() {
        proxy.close();
        assertNull(PlaylistProxy.urlOf(request));
    }
}
