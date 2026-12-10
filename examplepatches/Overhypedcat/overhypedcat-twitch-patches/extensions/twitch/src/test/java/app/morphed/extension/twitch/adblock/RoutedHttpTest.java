package app.morphed.extension.twitch.adblock;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import app.morphed.extension.twitch.Playlists;

public class RoutedHttpTest {
    /** Answers every request, noting it as "name METHOD url". */
    private static final class Recording implements Http {
        final String name;
        final List<String> asked;
        final String master;
        boolean fails;

        Recording(String name, List<String> asked, String master) {
            this.name = name;
            this.asked = asked;
            this.master = master;
        }

        @Override
        public Response get(String url, Map<String, String> headers) throws IOException {
            asked.add(name + " GET " + url);
            if (fails) throw new IOException("timed out");
            return new Response(200, url.contains("usher.") ? master : "#EXTM3U\n");
        }

        @Override
        public Response post(String url, Map<String, String> headers, String body) throws IOException {
            asked.add(name + " POST " + body);
            if (fails) throw new IOException("timed out");
            return new Response(200, "{}");
        }
    }

    private static final String MASTER = Playlists.master("https://weaver.example/vpn-1440.m3u8");
    private static final Map<String, String> NONE = Collections.emptyMap();

    @Test
    public void anUnlockedStreamsCopiesGoThroughTheTunnelOthersDirect() throws IOException {
        List<String> asked = new ArrayList<>();
        Recording direct = new Recording("direct", asked, MASTER), vpn = new Recording("vpn", asked, MASTER);
        RoutedHttp http = new RoutedHttp(direct, channel -> channel.equals("unlocked") ? vpn : null, Logger.NONE);
        http.post("https://gql.twitch.tv/gql", NONE, "{\"variables\":{\"login\":\"Unlocked\"}}");
        http.post("https://gql.twitch.tv/gql", NONE, "{\"variables\":{\"login\":\"other\"}}");
        http.get("https://usher.ttvnw.net/api/channel/hls/unlocked.m3u8?sig=a", NONE);
        http.get("https://weaver.example/vpn-1440.m3u8", NONE); // (named by the answer through the tunnel)
        http.get("https://usher.ttvnw.net/api/v2/channel/hls/other.m3u8?sig=b", NONE);
        http.get("https://weaver.example/elsewhere.m3u8", NONE);
        assertEquals(java.util.Arrays.asList(
                "vpn POST {\"variables\":{\"login\":\"Unlocked\"}}",
                "direct POST {\"variables\":{\"login\":\"other\"}}",
                "vpn GET https://usher.ttvnw.net/api/channel/hls/unlocked.m3u8?sig=a",
                "vpn GET https://weaver.example/vpn-1440.m3u8",
                "direct GET https://usher.ttvnw.net/api/v2/channel/hls/other.m3u8?sig=b",
                "direct GET https://weaver.example/elsewhere.m3u8"), asked);
    }

    @Test
    public void aTunnelThatFailsIsAskedAroundDirectly() throws IOException {
        List<String> asked = new ArrayList<>();
        Recording direct = new Recording("direct", asked, MASTER), vpn = new Recording("vpn", asked, MASTER);
        vpn.fails = true;
        List<String> log = new ArrayList<>();
        Logger logger = new Logger() {
            @Override
            public void log(String message) {
                log.add(message);
            }
        };
        RoutedHttp http = new RoutedHttp(direct, channel -> vpn, logger);
        assertEquals(200, http.get("https://usher.ttvnw.net/api/channel/hls/a.m3u8", NONE).status);
        assertEquals(200, http.post("https://gql.twitch.tv/gql", NONE, "{\"login\":\"a\"}").status);
        // (after the failure the channel goes direct a while: not each request waiting out the tunnel)
        assertEquals(java.util.Arrays.asList("vpn GET https://usher.ttvnw.net/api/channel/hls/a.m3u8",
                "direct GET https://usher.ttvnw.net/api/channel/hls/a.m3u8", "direct POST {\"login\":\"a\"}"), asked);
        assertEquals(1, log.size());
    }

    @Test
    public void afterATunnelFailureTheChannelGoesDirectForAMinute() throws IOException {
        List<String> asked = new ArrayList<>();
        Recording direct = new Recording("direct", asked, MASTER), vpn = new Recording("vpn", asked, MASTER);
        vpn.fails = true;
        RoutedHttp http = new RoutedHttp(direct, channel -> vpn, Logger.NONE);
        long[] clock = {0};
        http.clock = () -> clock[0];
        http.post("https://gql.twitch.tv/gql", NONE, "{\"login\":\"a\"}");
        vpn.fails = false;
        clock[0] = RoutedHttp.REST_MS - 1;
        http.post("https://gql.twitch.tv/gql", NONE, "{\"login\":\"a\"}");
        clock[0] = RoutedHttp.REST_MS;
        http.post("https://gql.twitch.tv/gql", NONE, "{\"login\":\"a\"}");
        assertEquals(java.util.Arrays.asList("vpn POST {\"login\":\"a\"}", "direct POST {\"login\":\"a\"}",
                "direct POST {\"login\":\"a\"}", "vpn POST {\"login\":\"a\"}"), asked);
    }
}
