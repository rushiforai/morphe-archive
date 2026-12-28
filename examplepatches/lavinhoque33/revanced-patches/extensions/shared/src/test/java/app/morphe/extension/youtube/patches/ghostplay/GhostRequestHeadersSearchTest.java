/*
 * Copyright (C) 2026 lavinhoque33.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.ghostplay;

import static app.morphe.extension.youtube.patches.utils.ProtoNode.concat;
import static app.morphe.extension.youtube.patches.utils.ProtoNode.encodeMessage;
import static app.morphe.extension.youtube.patches.utils.ProtoNode.encodeString;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.pm.PackageInfo;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;

/**
 * The account must not see a search of a Ghost session, but only that search: suggestions, browsing, playback
 * and every search outside a session keep the account, whatever the playback settings say.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28,
        instrumentedPackages = "app.morphe.extension.youtube.patches.ghostplay.GhostRequestHeadersSearchTest")
public class GhostRequestHeadersSearchTest {
    private static final String SEARCH = "https://youtubei.googleapis.com/youtubei/v1/search?prettyPrint=false";
    private static final String WATCH_TIME = "https://www.youtube.com/api/stats/watchtime?docid=dQw4w9WgXcQ";

    @Before
    public void setUp() throws Exception {
        var application = RuntimeEnvironment.getApplication();
        var packageInfo = new PackageInfo();
        packageInfo.packageName = application.getPackageName();
        packageInfo.applicationInfo = application.getApplicationInfo();
        packageInfo.versionName = "21.39.525";
        shadowOf(application.getPackageManager()).installPackage(packageInfo);

        Field context = Utils.class.getDeclaredField("context");
        context.setAccessible(true);
        context.set(null, application);

        // The session is not reset by the first check of the test process.
        Settings.GHOST_PLAY_PERSIST_MODE.save(true);
        setPlaybackSettings(false, false, false);
        Settings.GHOST_PLAY_MODE_ACTIVE.save(false);
    }

    @After
    public void tearDown() {
        setPlaybackSettings(false, false, false);
        Settings.GHOST_PLAY_MODE_ACTIVE.save(false);
    }

    private static void setPlaybackSettings(boolean anonymize, boolean autoShorts, boolean autoSearch) {
        Settings.GHOST_PLAY_ANONYMIZE_REQUESTS.save(anonymize);
        Settings.GHOST_PLAY_AUTO_SHORTS.save(autoShorts);
        Settings.GHOST_PLAY_AUTO_SEARCH.save(autoSearch);
    }

    private static Map<String, String> accountHeaders() {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Authorization", "test-authorization");
        headers.put("Cookie", "test-cookie");
        headers.put("X-Goog-Visitor-Id", "test-visitor");
        headers.put("X-Goog-PageId", "test-page");
        headers.put("X-Goog-AuthUser", "0");
        headers.put("Content-Type", "application/json");
        headers.put("X-YouTube-Client-Version", "test-version");
        return headers;
    }

    private static void assertAccountRemoved(Map<String, String> headers) {
        assertEquals(Map.of("Content-Type", "application/json", "X-YouTube-Client-Version", "test-version"), headers);
    }

    private static void forEveryPlaybackSetting(Runnable check) {
        for (int bits = 0; bits < 8; bits++) {
            setPlaybackSettings((bits & 1) != 0, (bits & 2) != 0, (bits & 4) != 0);
            check.run();
        }
    }

    @Test
    public void matchesOnlyTheExactFirstPartySearchEndpoint() {
        for (String url : new String[]{
                SEARCH,
                "https://youtubei.googleapis.com/youtubei/v1/search",
                "https://youtubei.googleapis.com:443/youtubei/v1/search?key=x",
                "https://www.youtube.com/youtubei/v1/search?prettyPrint=false",
                "https://m.youtube.com/youtubei/v1/search",
                "https://youtube.com/youtubei/v1/search",
                "HTTPS://YOUTUBEI.GOOGLEAPIS.COM/youtubei/v1/search",
                // The query is not parsed, so characters that a parser rejects there do not hide the request.
                "https://youtubei.googleapis.com/youtubei/v1/search?q=a b#fragment",
        }) {
            assertTrue(url, GhostRequestHeaders.isSearchRequest(url));
        }

        for (String url : new String[]{
                null,
                "",
                "not a url",
                "https://[bad/youtubei/v1/search",
                "/youtubei/v1/search",
                "http://youtubei.googleapis.com/youtubei/v1/search",
                "https://youtubei.googleapis.com:8443/youtubei/v1/search",
                "https://user@youtubei.googleapis.com/youtubei/v1/search",
                "https://youtube.com@evil.com/youtubei/v1/search",
                "https://evil.com/youtubei/v1/search",
                "https://evilyoutube.com/youtubei/v1/search",
                "https://youtube.com.evil.com/youtubei/v1/search",
                "https://youtubei.googleapis.com.evil.com/youtubei/v1/search",
                "https://x.youtubei.googleapis.com/youtubei/v1/search",
                "https://youtubei.googleapis.com/youtubei/v1/search/extra",
                "https://youtubei.googleapis.com/youtubei/v1/search_suggestions",
                "https://youtubei.googleapis.com/youtubei/v1/music/search",
                "https://youtubei.googleapis.com/youtubei/v1/browse",
                "https://youtubei.googleapis.com/youtubei/v1/next?u=/youtubei/v1/search",
                "https://suggestqueries-clients6.youtube.com/complete/search?client=youtube&q=a",
                "https://www.youtube.com/results?search_query=a",
        }) {
            assertFalse(String.valueOf(url), GhostRequestHeaders.isSearchRequest(url));
        }
    }

    @Test
    public void ghostSessionRemovesTheAccountFromSearchWhateverThePlaybackSettings() {
        Settings.GHOST_PLAY_MODE_ACTIVE.save(true);

        forEveryPlaybackSetting(() -> {
            Map<String, String> original = accountHeaders();

            assertAccountRemoved(GhostPlayPatch.overrideHeaders(SEARCH, original, null));
            // The request of the app itself is not changed in place.
            assertEquals(accountHeaders(), original);
        });
    }

    @Test
    public void searchOutsideAGhostSessionKeepsTheAccount() {
        forEveryPlaybackSetting(() -> {
            Map<String, String> headers = accountHeaders();

            assertSame(headers, GhostPlayPatch.overrideHeaders(SEARCH, headers, null));
        });
    }

    @Test
    public void unrelatedRequestsKeepTheAccountDuringAGhostSession() {
        Settings.GHOST_PLAY_MODE_ACTIVE.save(true);

        forEveryPlaybackSetting(() -> {
            for (String url : new String[]{
                    "https://youtubei.googleapis.com/youtubei/v1/browse",
                    "https://youtubei.googleapis.com/youtubei/v1/music/search",
                    "https://suggestqueries-clients6.youtube.com/complete/search?client=youtube&q=a",
                    "https://youtube.com.evil.com/youtubei/v1/search",
                    "http://youtubei.googleapis.com/youtubei/v1/search",
            }) {
                Map<String, String> headers = accountHeaders();
                assertSame(url, headers, GhostPlayPatch.overrideHeaders(url, headers, null));
            }
        });
    }

    @Test
    public void playbackRequestsStillFollowThePlaybackSettings() {
        Settings.GHOST_PLAY_MODE_ACTIVE.save(true);

        setPlaybackSettings(true, false, false);
        assertAccountRemoved(GhostPlayPatch.overrideHeaders(WATCH_TIME, accountHeaders(), null));

        // The search that is protected on its own does not make playback anonymous.
        setPlaybackSettings(false, false, false);
        Map<String, String> headers = accountHeaders();
        assertSame(headers, GhostPlayPatch.overrideHeaders(WATCH_TIME, headers, null));
    }

    @Test
    public void onlyASessionOrAnActiveTimerIsAGhostSessionForSearch() {
        // A video that waits to play in Ghost mode is not a session, whatever the playback settings are.
        GhostPlayPatch.prepareExternalGhostLaunch("dQw4w9WgXcQ");
        setPlaybackSettings(true, true, true);

        Map<String, String> headers = accountHeaders();
        assertSame(headers, GhostPlayPatch.overrideHeaders(SEARCH, headers, null));
        GhostPlayPatch.cancelGhostLaunch("dQw4w9WgXcQ");

        // The timer ends exactly at its end and never exists without one.
        assertTrue(GhostPlayPatch.timerActive(999, 1_000));
        assertFalse(GhostPlayPatch.timerActive(1_000, 1_000));
        assertFalse(GhostPlayPatch.timerActive(1_001, 1_000));
        assertFalse(GhostPlayPatch.timerActive(0, 0));
        assertFalse(GhostPlayPatch.timerActive(5, 0));
    }

    @Test
    public void searchHeadersAreStrippedOnlyForAGhostSession() {
        Map<String, String> headers = accountHeaders();

        assertSame(headers, GhostRequestHeaders.searchHeaders(headers, false, null));
        assertAccountRemoved(GhostRequestHeaders.searchHeaders(headers, true, null));
        // Nothing to remove, nothing to copy.
        Map<String, String> minimal = Map.of("Content-Type", "application/json");
        assertSame(minimal, GhostRequestHeaders.searchHeaders(minimal, true, null));
    }

    private static final String API = "https://youtubei.googleapis.com/youtubei/v1/";
    private static final String VIDEO = "dQw4w9WgXcQ";

    private static byte[] context(boolean signedIn) throws IOException {
        byte[] client = encodeString(2, "client");
        byte[] user = encodeString(1, "language");
        if (signedIn) {
            client = concat(client, new byte[]{(byte) 0xd8, 6, 1}); // field 107: requires authentication
            user = concat(user, encodeString(3, "brand-account"));
        }
        return encodeMessage(1, concat(encodeMessage(1, client), encodeMessage(3, user)));
    }

    private static byte[] gzip(byte[] body) throws IOException {
        var bytes = new ByteArrayOutputStream();
        try (var output = new GZIPOutputStream(bytes)) {
            output.write(body);
        }
        return bytes.toByteArray();
    }

    private static byte[] anonymousBody(String url, byte[] body) {
        Map<String, String> original = accountHeaders();
        original.put("content-Length", Integer.toString(body.length));
        var headers = GhostPlayPatch.overrideHeaders(url, original, body);
        assertAccountRemoved(headers);
        assertTrue(original.containsKey("Authorization"));
        return GhostPlayPatch.overrideRequestBody(headers, body);
    }

    private static void assertSignedIn(String url, byte[] body) {
        var headers = accountHeaders();
        assertSame(headers, GhostPlayPatch.overrideHeaders(url, headers, body));
        assertSame(body, GhostPlayPatch.overrideRequestBody(headers, body));
    }

    @Test
    public void searchIsPrivateWithoutMakingPlaybackOrTheFeedAnonymous() throws Exception {
        Settings.GHOST_PLAY_MODE_ACTIVE.save(true);
        byte[] query = encodeString(2, "private query");
        byte[] search = concat(context(true), query);
        assertArrayEquals(concat(context(false), query), anonymousBody(SEARCH, search));
        assertArrayEquals(concat(context(true), query), search);
        assertSignedIn(API + "player", concat(context(true), encodeString(2, VIDEO)));

        setPlaybackSettings(true, false, false);
        byte[] page = concat(context(true), encodeString(8, "continuation"));
        assertSignedIn(API + "browse?prettyPrint=false", page);
        assertSignedIn(API + "like/like", page);
        assertSignedIn(API + "playlist/edit", page);
        // Field 3 of the decoded /next token is 6 for comments, 7 is not a known account action.
        assertSignedIn(API + "next", gzip(concat(context(true), encodeString(8, "GAY%3D"))));
        byte[] ambiguous = concat(encodeString(2, VIDEO), encodeString(8, "GAY%3D"));
        assertArrayEquals(concat(context(false), ambiguous),
                anonymousBody(API + "next", concat(context(true), ambiguous)));
        byte[] unknown = encodeString(8, "GAc%3D");
        assertArrayEquals(concat(context(false), unknown),
                anonymousBody(API + "next", concat(context(true), unknown)));
    }

    @Test
    public void compressedWatchAndShortsRemoveNestedAccountRequirements() throws Exception {
        Settings.GHOST_PLAY_MODE_ACTIVE.save(true);
        setPlaybackSettings(true, false, false);
        byte[] video = encodeString(2, VIDEO);
        byte[] player = concat(context(true), video);
        byte[] anonymous = concat(context(false), video);

        for (String endpoint : new String[]{"get_watch", "reel/reel_item_watch"}) {
            boolean watch = endpoint.equals("get_watch");
            byte[] other = encodeMessage(3, player);
            byte[] body = concat(context(true), encodeMessage(2, player), other);
            byte[] expected = concat(context(false), encodeMessage(2, anonymous),
                    watch ? encodeMessage(3, anonymous) : other);
            byte[] result = anonymousBody(API + endpoint, gzip(body));
            try (var input = new GZIPInputStream(new ByteArrayInputStream(result))) {
                assertArrayEquals(expected, input.readAllBytes());
            }
        }
    }

    @Test
    public void oneOffOnlyAnonymizesTheRequestedVideoAndDoesNotLeakIntoLaterRequests() throws Exception {
        setPlaybackSettings(true, false, false);
        byte[] video = encodeString(2, VIDEO);
        byte[] player = concat(context(true), video);
        GhostPlayPatch.prepareExternalGhostLaunch(VIDEO);
        try {
            assertSignedIn(API + "player", concat(context(true), encodeString(2, "abcdefghijk")));
            assertSignedIn(SEARCH, player);
            assertArrayEquals(concat(context(false), video), anonymousBody(API + "player", player));
        } finally {
            GhostPlayPatch.cancelGhostLaunch(VIDEO);
        }
        assertSignedIn(API + "player", player);
    }

    @Test
    public void privateSearchWithoutCredentialsStillDropsTheBrandAccountAndRecomputesLength() throws Exception {
        Settings.GHOST_PLAY_MODE_ACTIVE.save(true);
        byte[] body = context(true);
        var original = Map.of("Content-Length", Integer.toString(body.length));
        var headers = GhostPlayPatch.overrideHeaders(SEARCH, original, body);
        assertTrue(headers.isEmpty());
        assertArrayEquals(context(false), GhostPlayPatch.overrideRequestBody(headers, body));

        byte[] clean = context(false);
        var minimized = GhostPlayPatch.overrideHeaders(SEARCH, original, clean);
        assertSame(original, minimized);
        assertSame(clean, GhostPlayPatch.overrideRequestBody(minimized, clean));
    }

    @Test
    public void malformedRequestsNeverRestoreAccountHeadersOrChangeThePayload() {
        Settings.GHOST_PLAY_MODE_ACTIVE.save(true);
        setPlaybackSettings(true, false, false);
        for (byte[] body : new byte[][]{{0x12, 0x7f}, {0x1f, (byte) 0x8b, 0}}) {
            for (String url : new String[]{SEARCH, API + "next", API + "player"}) {
                var headers = GhostPlayPatch.overrideHeaders(url, accountHeaders(), body);
                assertAccountRemoved(headers);
                assertSame(body, GhostPlayPatch.overrideRequestBody(headers, body));
            }
        }
    }
}
