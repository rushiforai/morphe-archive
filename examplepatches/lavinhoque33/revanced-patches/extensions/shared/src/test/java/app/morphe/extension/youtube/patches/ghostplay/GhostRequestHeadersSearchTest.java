/*
 * Copyright (C) 2026 lavinhoque33.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.ghostplay;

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

import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;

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

        assertSame(headers, GhostRequestHeaders.searchHeaders(headers, false));
        assertAccountRemoved(GhostRequestHeaders.searchHeaders(headers, true));
        // Nothing to remove, nothing to copy.
        Map<String, String> minimal = Map.of("Content-Type", "application/json");
        assertSame(minimal, GhostRequestHeaders.searchHeaders(minimal, true));
    }
}
