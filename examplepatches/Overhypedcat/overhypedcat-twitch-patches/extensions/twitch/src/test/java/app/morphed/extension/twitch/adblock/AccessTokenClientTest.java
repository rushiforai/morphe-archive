package app.morphed.extension.twitch.adblock;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class AccessTokenClientTest {
    @Test
    public void requestBodyUsesWebPlatformForSourceTypes() {
        String body = AccessTokenClient.requestBody("somechannel", "popout");

        assertTrue(body.contains("\"login\":\"somechannel\""));
        assertTrue(body.contains("\"playerType\":\"popout\""));
        assertTrue(body.contains("\"platform\":\"web\""));
        assertTrue(body.contains("\"sha256Hash\":\""));
    }

    @Test
    public void requestBodyUsesAndroidPlatformForAutoplay() {
        assertTrue(AccessTokenClient.requestBody("somechannel", "autoplay").contains("\"platform\":\"android\""));
    }

    @Test
    public void aTypeSaysThePlayerWhereItPlaysAndWhetherItAsksLoggedOut() {
        AccessTokenClient.Type type = AccessTokenClient.Type.of("picture-by-picture@android~anon");
        assertEquals("picture-by-picture", type.playerType);
        assertEquals("android", type.platform);
        assertTrue(type.anon);
        assertEquals("web", AccessTokenClient.Type.of("embed").platform);
        assertFalse(AccessTokenClient.Type.of("site@ios").anon);
        assertTrue(AccessTokenClient.requestBody("c", "site@ios").contains("\"playerType\":\"site\",\"platform\":\"ios\""));
        assertTrue(AccessTokenClient.requestBody("c", "autoplay~anon").contains("\"platform\":\"android\""));
    }

    @Test
    public void withTheLoginAnAskGoesAsTheAndroidAppAndLoggedOutOnPurposeAsADeviceOfItsOwn() throws Exception {
        FakeHttp http = new FakeHttp();
        http.postResponses.put("PlaybackAccessToken", FakeHttp.tokenResponse("site"));
        List<String> log = new ArrayList<>();
        AccessTokenClient client = new AccessTokenClient(http, "dev", "anondev", () -> "secret-login", log::add);

        client.fetch("c", "site@android");
        Map<String, String> loggedIn = http.postHeaders.get(0);
        assertEquals(AccessTokenClient.ANDROID_CLIENT_ID, loggedIn.get("Client-ID"));
        assertEquals("OAuth secret-login", loggedIn.get("Authorization"));
        assertEquals("dev", loggedIn.get("X-Device-Id"));

        client.fetch("c", "autoplay~anon");
        Map<String, String> anon = http.postHeaders.get(1);
        assertNull(anon.get("Authorization"));
        assertEquals("anondev", anon.get("X-Device-Id"));
        assertFalse(AccessTokenClient.ANDROID_CLIENT_ID.equals(anon.get("Client-ID")));

        // the log says which headers went, never their values
        assertEquals(2, log.size());
        assertTrue(log.get(0), log.get(0).endsWith("(sent Authorization, X-Device-Id)"));
        for (String line : log) assertFalse(line, line.contains("secret-login") || line.contains("anondev"));
    }

    @Test
    public void aLoginTwitchRefusesIsAskedAgainLoggedOut() throws Exception {
        FakeHttp http = new FakeHttp();
        http.postResponses.put("PlaybackAccessToken", FakeHttp.tokenResponse("site"));
        http.refuse = headers -> headers.containsKey("Authorization");
        List<String> log = new ArrayList<>();
        String[] login = {"stale-login"};
        AccessTokenClient client = new AccessTokenClient(http, "dev", "anondev", () -> login[0], log::add);
        long[] now = {0};
        client.clock = () -> now[0];

        assertEquals("sig-site", client.fetch("c", "site@android").signature);
        assertEquals(2, http.postHeaders.size());
        Map<String, String> again = http.postHeaders.get(1);
        assertNull(again.get("Authorization"));
        assertEquals(AccessTokenClient.CLIENT_ID, again.get("Client-ID"));
        assertEquals("dev", again.get("X-Device-Id"));
        assertTrue(log.get(0), log.get(0).contains("the login was refused (401)"));
        for (String line : log) assertFalse(line, line.contains("stale-login"));

        // the refused login isn't tried again: the next ask goes logged out at once
        client.fetch("c", "site@android");
        assertEquals(3, http.postHeaders.size());
        assertNull(http.postHeaders.get(2).get("Authorization"));

        // tried again after a while
        now[0] += AccessTokenClient.REFUSED_LOGIN_MS;
        http.refuse = null;
        client.fetch("c", "site@android");
        assertEquals("OAuth stale-login", http.postHeaders.get(3).get("Authorization"));

        // or at once when the app has another login
        http.refuse = headers -> "OAuth stale-login".equals(headers.get("Authorization"));
        now[0] += 1;
        client.fetch("c", "site@android"); // (refused again: remembered)
        login[0] = "new-login";
        client.fetch("c", "site@android");
        assertEquals("OAuth new-login", http.postHeaders.get(http.postHeaders.size() - 1).get("Authorization"));
    }

    @Test
    public void anAskRefusedLoggedOutIsNotAskedAgain() throws Exception {
        FakeHttp http = new FakeHttp();
        http.refuse = headers -> true;
        assertNull(new AccessTokenClient(http, "dev", "anondev", () -> null, Logger.NONE).fetch("c", "site"));
        assertEquals(1, http.postHeaders.size());
    }

    @Test
    public void loggedOutTheLoginTypesAskAsTheWebsite() throws Exception {
        FakeHttp http = new FakeHttp();
        http.postResponses.put("PlaybackAccessToken", FakeHttp.tokenResponse("site"));
        new AccessTokenClient(http, "dev", "anondev", () -> null, Logger.NONE).fetch("c", "site@android");
        Map<String, String> headers = http.postHeaders.get(0);
        assertNull(headers.get("Authorization"));
        assertEquals("dev", headers.get("X-Device-Id"));
    }

    @Test
    public void aTokenIsDescribedByWhatTwitchMadeOfTheAskWithoutTheViewersId() {
        String described = AccessTokenClient.describe("{\"user_id\":12345,\"show_ads\":false,\"server_ads\":true,"
                + "\"subscriber\":false,\"player_type\":\"site\",\"platform\":\"android\",\"user_ip\":\"1.2.3.4\"}");
        assertEquals("logged in, show_ads false, server_ads true, hide_ads -, turbo -, subscriber false, as site/android",
                described);
        assertFalse(described.contains("12345") || described.contains("1.2.3.4"));
        assertTrue(AccessTokenClient.describe("{\"user_id\":null}").startsWith("logged out"));
        assertEquals("unreadable", AccessTokenClient.describe("not json"));
    }

    @Test
    public void parsesTokenWithEscapedJsonValue() {
        AccessTokenClient.Token token = AccessTokenClient.parse(FakeHttp.tokenResponse("site"));

        assertEquals("{\"player_type\":\"site\"}", token.value);
        assertEquals("sig-site", token.signature);
    }

    @Test
    public void missingTokenIsNull() {
        assertNull(AccessTokenClient.parse("{\"errors\":[{\"message\":\"server error\"}]}"));
        assertNull(AccessTokenClient.parse("{\"data\":{\"streamPlaybackAccessToken\":null}}"));
    }

    @Test
    public void usherUrlSwapsTokenAndKeepsOtherParameters() {
        AccessTokenClient.Token token = AccessTokenClient.parse(FakeHttp.tokenResponse("site"));
        String url = BackupStreamFinder.usherUrl("https://usher.ttvnw.net/api/v2/channel/hls/x.m3u8?token=old&a=1&sig=old", token);

        assertEquals("https://usher.ttvnw.net/api/v2/channel/hls/x.m3u8?a=1&sig=sig-site"
                + "&token=%7B%22player_type%22%3A%22site%22%7D", url);
    }
}
