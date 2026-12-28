// extensions/netflix/src/test/java/app/zaxor/extension/netflix/NetflixPlaybackPolicyTest.java
// Java / Pure JVM JUnit 4 / Behavioral tests for KazeXor Netflix GenreCatalog, AutoSkipper, and RotationLock

package app.zaxor.extension.netflix;

import android.content.pm.ActivityInfo;
import android.net.NetworkCapabilities;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public final class NetflixPlaybackPolicyTest {

    static final class FakeIntroState {}
    static final class FakeRecapState {}
    static final class FakeOtherState {}

    /** Netflix renames Function0.invoke; 74920 calls it {@code c}. */
    interface RenamedFunction0 {
        Object c();
    }

    static final class FakeSkipLambda implements RenamedFunction0 {
        @SuppressWarnings("unused")
        final Object state;
        final AtomicInteger invocations = new AtomicInteger(0);

        FakeSkipLambda(Object state) {
            this.state = state;
        }

        @Override
        public Object c() {
            invocations.incrementAndGet();
            return null;
        }
    }

    @Before
    public void setUp() {
        NetflixSettings.clearTestState();
        NetflixAutoSkipper.resetForTest();
        NetflixRotationLock.resetForTest();
    }

    @After
    public void tearDown() {
        NetflixAutoSkipper.resetForTest();
        NetflixRotationLock.resetForTest();
        NetflixSettings.clearTestState();
    }

    @Test
    public void genreCatalog_parsesJsonFiltersMultiTokenGroupsFavoritesAndPicksRandom() {
        String sample = "{\n"
                + "  \"schema\": \"kazexor-netflix-genres-v1\",\n"
                + "  \"groups\": [\"Anime\", \"Sci-Fi & Fantasy\"],\n"
                + "  \"genres\": [\n"
                + "    {\"id\": \"7424\", \"name\": \"Anime\", \"group\": \"Anime\"},\n"
                + "    {\"id\": \"2729\", \"name\": \"Anime Sci-Fi\", \"group\": \"Anime\"},\n"
                + "    {\"id\": \"7424\", \"name\": \"Duplicate Should Be Ignored\", \"group\": \"Anime\"},\n"
                + "    {\"id\": \"bad_id\", \"name\": \"Invalid Non-Numeric\", \"group\": \"Anime\"},\n"
                + "    {\"id\": \"1964512\", \"name\": \"Cyberpunk\", \"group\": \"Sci-Fi & Fantasy\"}\n"
                + "  ]\n"
                + "}";

        NetflixGenreCatalog.CatalogData data = NetflixGenreCatalog.parseCatalogJson(sample);
        assertEquals(2, data.groups.size());
        assertEquals(3, data.entries.size());

        // Multi-token search matches "anime" + "2729"
        List<NetflixGenreCatalog.GenreEntry> tokenHits = NetflixGenreCatalog.filter(
                data.entries, NetflixGenreCatalog.GROUP_ALL, "anime 2729", null, false);
        assertEquals(1, tokenHits.size());
        assertEquals("2729", tokenHits.get(0).id);

        // Group filter isolates Sci-Fi & Fantasy
        List<NetflixGenreCatalog.GenreEntry> scifiHits = NetflixGenreCatalog.filter(
                data.entries, "Sci-Fi & Fantasy", "", null, false);
        assertEquals(1, scifiHits.size());
        assertEquals("Cyberpunk", scifiHits.get(0).name);

        // Favorites filter
        Set<String> favs = new HashSet<>(Collections.singletonList("1964512"));
        List<NetflixGenreCatalog.GenreEntry> favHits = NetflixGenreCatalog.filter(
                data.entries, NetflixGenreCatalog.GROUP_ALL, "", favs, true);
        assertEquals(1, favHits.size());
        assertEquals("1964512", favHits.get(0).id);

        // Deterministic random pick & URL formatting
        NetflixGenreCatalog.GenreEntry picked = NetflixGenreCatalog.pickRandom(data.entries, new Random(42L));
        assertNotNull(picked);
        assertTrue(NetflixGenreCatalog.buildGenreUrl(picked.id).startsWith("https://www.netflix.com/browse/genre/"));

        // Invalid schema returns empty catalog cleanly
        assertTrue(NetflixGenreCatalog.parseCatalogJson("{\"schema\":\"wrong\"}").entries.isEmpty());
    }

    @Test
    public void autoSkipper_classifiesSegmentsAppliesCooldownsAndRespectsConflicts() {
        NetflixSettings.markApplied(NetflixPatchFeature.AUTO_SKIP.id);
        NetflixSettings.markApplied(NetflixPatchFeature.DISABLE_AUTOPLAY.id);
        NetflixSettings.markApplied(NetflixPatchFeature.DISABLE_POST_PLAY_SHRINK.id);

        NetflixAutoSkipper.configure(
                FakeIntroState.class.getName(),
                FakeRecapState.class.getName()
        );

        AtomicLong nowMs = new AtomicLong(10_000L);
        NetflixAutoSkipper.setTestHooks(nowMs::get, Runnable::run);

        FakeIntroState intro = new FakeIntroState();
        FakeRecapState recap = new FakeRecapState();
        FakeOtherState other = new FakeOtherState();

        assertEquals(NetflixAutoSkipper.SegmentKind.INTRO, NetflixAutoSkipper.classifySkipState(intro));
        assertEquals(NetflixAutoSkipper.SegmentKind.RECAP, NetflixAutoSkipper.classifySkipState(recap));
        assertEquals(NetflixAutoSkipper.SegmentKind.CUSTOM, NetflixAutoSkipper.classifySkipState(other));

        // OFF suppresses skip execution
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.AUTO_SKIP, false);
        FakeSkipLambda introLambda = new FakeSkipLambda(intro);
        NetflixAutoSkipper.onSkipCta(introLambda, intro);
        assertEquals(0, introLambda.invocations.get());

        // ON fires once, debounces duplicate recomposition within 1s, then fires again after cooldown
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.AUTO_SKIP, true);
        NetflixSettings.setSkipIntros(true);
        NetflixSettings.setSkipRecaps(false);

        NetflixAutoSkipper.onSkipCta(introLambda, intro);
        assertEquals(1, introLambda.invocations.get());

        nowMs.set(10_500L);
        NetflixAutoSkipper.onSkipCta(introLambda, intro);
        assertEquals(1, introLambda.invocations.get());

        nowMs.set(11_500L);
        NetflixAutoSkipper.onSkipCta(introLambda, intro);
        assertEquals(2, introLambda.invocations.get());

        // Recap disabled does not fire
        FakeSkipLambda recapLambda = new FakeSkipLambda(recap);
        NetflixAutoSkipper.onSkipCta(recapLambda, recap);
        assertEquals(0, recapLambda.invocations.get());

        // Next Episode conflicts with DISABLE_POST_PLAY_SHRINK and DISABLE_AUTOPLAY(disableNextEpisode)
        NetflixSettings.setAutoNextEpisode(true);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.DISABLE_POST_PLAY_SHRINK, true);
        assertFalse(NetflixAutoSkipper.isSegmentAllowed(NetflixAutoSkipper.SegmentKind.NEXT_EPISODE));

        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.DISABLE_POST_PLAY_SHRINK, false);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.DISABLE_AUTOPLAY, true);
        NetflixSettings.setDisableNextEpisode(true);
        assertFalse(NetflixAutoSkipper.isSegmentAllowed(NetflixAutoSkipper.SegmentKind.NEXT_EPISODE));

        NetflixSettings.setDisableNextEpisode(false);
        assertTrue(NetflixAutoSkipper.isSegmentAllowed(NetflixAutoSkipper.SegmentKind.NEXT_EPISODE));
        FakeSkipLambda nextEpLambda = new FakeSkipLambda(other);
        NetflixAutoSkipper.onNextEpisodeCta(nextEpLambda);
        assertEquals(1, nextEpLambda.invocations.get());
    }

    @Test
    public void rotationLock_policyResolvesCustomModesAndSensorToUserMappings() {
        // Respect rotation lock converts sensor variants to user variants
        assertEquals(
                ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE,
                NetflixRotationLock.computeEffectiveOrientation(
                        true, false, NetflixRotationLock.ORIENT_DEFAULT, true,
                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE)
        );
        assertEquals(
                ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT,
                NetflixRotationLock.computeEffectiveOrientation(
                        false, false, NetflixRotationLock.ORIENT_DEFAULT, true,
                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT)
        );
        assertEquals(
                ActivityInfo.SCREEN_ORIENTATION_FULL_USER,
                NetflixRotationLock.computeEffectiveOrientation(
                        true, false, NetflixRotationLock.ORIENT_DEFAULT, true,
                        ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR)
        );

        // When OFF, original requested orientation passes through untouched
        assertEquals(
                ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE,
                NetflixRotationLock.computeEffectiveOrientation(
                        true, false, NetflixRotationLock.ORIENT_DEFAULT, false,
                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE)
        );

        // Custom player orientation overrides only PlayerActivity
        assertEquals(
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
                NetflixRotationLock.computeEffectiveOrientation(
                        true, true, NetflixRotationLock.ORIENT_PORTRAIT, true,
                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE)
        );
        assertEquals(
                ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE,
                NetflixRotationLock.computeEffectiveOrientation(
                        false, true, NetflixRotationLock.ORIENT_PORTRAIT, true,
                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE)
        );
    }

    @Test
    public void networkTransportPolicy_hidesVpnSpoofsWifiAndMasksCellularCleanly() {
        // VPN hiding suppresses TRANSPORT_VPN regardless of Wi-Fi spoof
        assertFalse(NetflixRuntime.evaluateNetworkTransport(NetworkCapabilities.TRANSPORT_VPN, true, true, false));
        assertTrue(NetflixRuntime.evaluateNetworkTransport(NetworkCapabilities.TRANSPORT_VPN, true, false, false));
        assertFalse(NetflixRuntime.evaluateNetworkTransport(NetworkCapabilities.TRANSPORT_VPN, false, false, true));

        // Wi-Fi spoofing forces TRANSPORT_WIFI=true and TRANSPORT_CELLULAR=false
        assertTrue(NetflixRuntime.evaluateNetworkTransport(NetworkCapabilities.TRANSPORT_WIFI, false, false, true));
        assertFalse(NetflixRuntime.evaluateNetworkTransport(NetworkCapabilities.TRANSPORT_CELLULAR, true, false, true));
        assertTrue(NetflixRuntime.evaluateNetworkTransport(NetworkCapabilities.TRANSPORT_CELLULAR, true, false, false));

        // Non-targeted transports (e.g. Ethernet) pass through verbatim
        assertTrue(NetflixRuntime.evaluateNetworkTransport(NetworkCapabilities.TRANSPORT_ETHERNET, true, true, true));
        assertFalse(NetflixRuntime.evaluateNetworkTransport(NetworkCapabilities.TRANSPORT_ETHERNET, false, true, true));
    }

    @Test
    public void forcedUpdateFilters_overrideVersionAndLifeDaysWhenActive() {
        NetflixSettings.markApplied(NetflixPatchFeature.BYPASS_FORCED_UPDATE.id);

        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.BYPASS_FORCED_UPDATE, false);
        assertEquals(50900, NetflixRuntime.filterForcedUpdateInt(50900));
        assertEquals(365, NetflixRuntime.filterMaxAppLifeDays(365));
        assertTrue(NetflixRuntime.filterForcedUpdateBool(true));

        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.BYPASS_FORCED_UPDATE, true);
        assertEquals(0, NetflixRuntime.filterForcedUpdateInt(50900));
        assertEquals(Integer.MAX_VALUE, NetflixRuntime.filterMaxAppLifeDays(365));
        assertFalse(NetflixRuntime.filterForcedUpdateBool(true));
        assertFalse(NetflixRuntime.filterForcedUpdateBool(false));
    }
}
