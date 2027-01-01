package app.voidhack.extension.applemusic.quality;

import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static app.voidhack.extension.applemusic.quality.AudioQualityModels.*;
import static app.voidhack.extension.applemusic.quality.PlaybackQualityPolicy.*;
import static org.junit.Assert.*;

public class PlaybackQualityPolicyTest {
    private static final int[] MODES = {DEFAULT, BEST_QUALITY, ATMOS, BINAURAL};
    private static final int[] APP_TIERS = {
            VARIANT_HIGH_EFFICIENCY, VARIANT_HIGH_QUALITY, VARIANT_LOSSLESS, VARIANT_HI_RES_LOSSLESS
    };
    private static final boolean[] BOTH = {false, true};

    @Test
    public void eachToggleChangesPreparedConfigurationEvenInDefaultMode() {
        Set<Integer> configurations = new HashSet<>();
        for (int mode : MODES) {
            for (boolean cap : BOTH) {
                for (boolean match : BOTH) {
                    PlaybackQualityPolicy policy = new PlaybackQualityPolicy(mode, cap, match);
                    assertTrue(configurations.add(policy.configuration()));
                    assertEquals(policy.configuration(), new PlaybackQualityPolicy(mode, cap, match).configuration());
                    assertEquals(mode != DEFAULT && !cap, policy.overrideAppQuality());
                }
            }
        }
        assertEquals(0, new PlaybackQualityPolicy(DEFAULT, false, false).configuration());
    }

    @Test
    public void outputOnlyFiltersHiResAboveKnownDeviceMaximum() {
        for (int mode : MODES) {
            PlaybackQualityPolicy match = new PlaybackQualityPolicy(mode, false, true);
            for (int output : new int[]{32000, 44100, 48000}) {
                assertFalse(match.exceedsOutput(-1, output));
                assertFalse(match.exceedsOutput(44100, output));
                assertFalse(match.exceedsOutput(48000, output));
                assertTrue(match.exceedsOutput(88200, output));
            }
            assertFalse(match.exceedsOutput(96000, 96000));
            assertTrue(match.exceedsOutput(176400, 96000));
            assertFalse(match.exceedsOutput(192000, 192000));
            assertTrue(match.exceedsOutput(384000, 192000));
            assertFalse(match.exceedsOutput(192000, 0));
            assertFalse(new PlaybackQualityPolicy(mode, true, false).exceedsOutput(192000, 48000));
        }
    }

    @Test
    public void fallbackKeepsEveryPlayableInCapTrackAcrossGroupsAndPreservesRendererFlags() {
        PlaybackQualityPolicy policy = new PlaybackQualityPolicy(BEST_QUALITY, true, true);
        int[][] support = {{20, 4}, {4, 12, 0}};
        PlaybackQualityPolicy.TrackFilter filter = policy.trackFilter(false, support, VARIANT_HI_RES_LOSSLESS, 96000);
        filter.consider(0, 0, true, false, 192000, 0);
        filter.consider(0, 1, true, false, 96000, 0);
        filter.consider(1, 0, true, false, 176400, 0);
        filter.consider(1, 1, false, true, 44100, 256000);
        int[][] result = filter.result();
        assertTrue(result[0][0] < 0);
        assertEquals(0, result[0][0] & 7);
        assertEquals(4, result[0][1]);
        assertTrue(result[1][0] < 0);
        assertEquals(12, result[1][1]);
        assertEquals(0, result[1][2] & 7);
        assertArrayEquals(new int[]{20, 4}, support[0]);
        assertArrayEquals(new int[]{4, 12, 0}, support[1]);
    }

    @Test
    public void fallbackOnlyRestoresTheLowestPlayableRateWhenEveryTrackExceedsEitherCap() {
        for (boolean app : BOTH) {
            PlaybackQualityPolicy policy = new PlaybackQualityPolicy(DEFAULT, app, !app);
            PlaybackQualityPolicy.TrackFilter filter = policy.trackFilter(false, new int[][]{{4, 4}, {4, 0}}, VARIANT_LOSSLESS, 48000);
            filter.consider(0, 0, true, false, 192000, 0);
            filter.consider(0, 1, true, false, 96000, 0);
            filter.consider(1, 0, true, false, 88200, 0);
            int[][] result = filter.result();
            assertTrue(result[0][0] < 0);
            assertTrue(result[0][1] < 0);
            assertEquals(4, result[1][0]);
            assertEquals(0, result[1][1] & 7);
        }
    }

    @Test
    public void resolvedAssetWinsOverDownloadMetadataAndNetworkDecision() {
        PlaybackQualityPolicy policy = new PlaybackQualityPolicy(BEST_QUALITY, false, true);
        assertFalse(policy.shouldStreamInstead(VARIANT_HI_RES_LOSSLESS, VARIANT_HI_RES_LOSSLESS, 48000, false));
        int[][] support = {{4, 4}};
        // The file lookup failed despite the metadata. The actual period contains a stream.
        assertEquals(0, policy.selectedDownloadType(2, false));
        PlaybackQualityPolicy.TrackFilter filter = policy.trackFilter(false, support, VARIANT_HI_RES_LOSSLESS, 48000);
        filter.consider(0, 0, true, false, 192000, 0);
        filter.consider(0, 1, true, false, 48000, 0);
        assertTrue(filter.result()[0][0] < 0);
        assertEquals(2, policy.selectedDownloadType(2, true));
        assertNull(policy.trackFilter(true, support, VARIANT_HI_RES_LOSSLESS, 48000));
        assertEquals(2, new PlaybackQualityPolicy(DEFAULT, false, false).selectedDownloadType(2, false));
    }

    @Test
    public void routeChangesAdvancePreparedConfigurationOncePerEffectiveCapAfterSelection() {
        PlaybackQualityPolicy match = new PlaybackQualityPolicy(DEFAULT, false, true);
        PlaybackQualityPolicy off = new PlaybackQualityPolicy(DEFAULT, true, false);
        Selection selection = new Selection();
        int initial = selection.configuration(match);
        assertFalse(selection.routeChanged(match, 48000));
        selection.selected(match, 192000);
        assertFalse(selection.routeChanged(match, 192000));
        assertTrue(selection.routeChanged(match, 44100));
        int changed = selection.configuration(match);
        // A re-preparation can temporarily expose the previous device while replacing the sink.
        selection.selected(match, 192000);
        assertEquals(48000, selection.appliedCap());
        assertNotEquals(initial, changed);
        assertFalse(selection.routeChanged(match, 44100));
        assertFalse(selection.routeChanged(match, 48000));
        assertFalse(selection.routeChanged(off, 192000));
        assertEquals(changed, selection.configuration(match));
        assertTrue(selection.routeChanged(match, 192000));
        assertTrue(selection.routeChanged(match, 0));
        assertFalse(selection.routeChanged(match, -1));
        assertTrue(selection.routeChanged(match, 48000));
        selection.reset();
        assertFalse(selection.routeChanged(match, 96000));
        selection.selected(off, 48000);
        assertFalse(selection.routeChanged(off, 96000));
    }

    @Test
    public void unknownOutputNeverCreatesAnImplicitLosslessCeiling() {
        PlaybackQualityPolicy match = new PlaybackQualityPolicy(DEFAULT, false, true);
        assertEquals(0, outputCap(0));
        assertEquals(0, outputCap(-1));
        assertNull(match.trackFilter(false, new int[][]{{4}}, VARIANT_HI_RES_LOSSLESS, 0));
        assertTrue(match.allowsCachedStereo(VARIANT_HI_RES_LOSSLESS, true, 192000, 0, 0));
    }

    @Test
    public void stereoCacheHonorsNativeAacAndLosslessTiersForEveryMode() {
        for (int mode : MODES) {
            for (int tier : APP_TIERS) {
                PlaybackQualityPolicy cap = new PlaybackQualityPolicy(mode, true, false);
                assertTrue(cap.allowsCachedStereo(tier, false, 44100, 64000, 48000));
                assertEquals(tier != VARIANT_HIGH_EFFICIENCY,
                        cap.allowsCachedStereo(tier, false, 44100, 256000, 48000));
                assertEquals(tier >= VARIANT_LOSSLESS, cap.allowsCachedStereo(tier, true, 48000, 0, 48000));
                assertEquals(tier == VARIANT_HI_RES_LOSSLESS,
                        cap.allowsCachedStereo(tier, true, 192000, 0, 48000));
                PlaybackQualityPolicy original = new PlaybackQualityPolicy(mode, false, false);
                assertTrue(original.allowsCachedStereo(tier, true, 192000, 0, 48000));
            }
        }
    }

    @Test
    public void stricterOfAppAndOutputCapsWins() {
        PlaybackQualityPolicy both = new PlaybackQualityPolicy(BEST_QUALITY, true, true);
        assertFalse(both.allowsCachedStereo(VARIANT_HIGH_QUALITY, true, 44100, 0, 192000));
        assertTrue(both.allowsCachedStereo(VARIANT_LOSSLESS, true, 48000, 0, 192000));
        assertFalse(both.allowsCachedStereo(VARIANT_LOSSLESS, true, 96000, 0, 192000));
        assertFalse(both.allowsCachedStereo(VARIANT_HI_RES_LOSSLESS, true, 96000, 0, 48000));
        assertTrue(both.allowsCachedStereo(VARIANT_HI_RES_LOSSLESS, true, 192000, 0, 192000));
        assertTrue(both.allowsCachedStereo(VARIANT_HI_RES_LOSSLESS, true, 192000, 0, 0));
    }

    @Test
    public void bestQualityKeepsStereoDownloadsAtOrAboveTheEffectiveTier() {
        for (int tier : APP_TIERS) {
            for (boolean cap : BOTH) {
                for (boolean match : BOTH) {
                    PlaybackQualityPolicy policy = new PlaybackQualityPolicy(BEST_QUALITY, cap, match);
                    for (int output : new int[]{0, 44100, 48000, 96000, 192000}) {
                        boolean aac = cap && tier <= VARIANT_HIGH_QUALITY;
                        boolean needsHiRes = (!cap || tier == VARIANT_HI_RES_LOSSLESS)
                                && (!match || output == 0 || output > 48000);
                        assertEquals(!aac, policy.shouldStreamInstead(VARIANT_HIGH_EFFICIENCY, tier, output, true));
                        assertEquals(!aac, policy.shouldStreamInstead(VARIANT_HIGH_QUALITY, tier, output, true));
                        assertEquals(needsHiRes, policy.shouldStreamInstead(VARIANT_LOSSLESS, tier, output, true));
                        assertFalse(policy.shouldStreamInstead(VARIANT_HI_RES_LOSSLESS, tier, output, true));
                        assertTrue(policy.shouldStreamInstead(VARIANT_DOLBY_ATMOS, tier, output, true));
                        assertTrue(policy.shouldStreamInstead(VARIANT_DOLBY_AUDIO, tier, output, false));
                        assertTrue(policy.shouldStreamInstead(VARIANT_UNKNOWN, tier, output, true));
                    }
                }
            }
        }
    }

    @Test
    public void periodSourcesSurviveEqualIdReplacementAndStayBounded() {
        PeriodSources sources = new PeriodSources();
        sources.record(new String("period-1"), true);
        assertTrue(sources.isDownloaded(new String("period-1")));
        sources.record(new String("period-1"), false);
        assertFalse(sources.isDownloaded(new String("period-1")));
        assertFalse(sources.isDownloaded(null));
        for (int i = 0; i < 80; i++) sources.record("evict-" + i, true);
        assertFalse(sources.isDownloaded("evict-0"));
        assertTrue(sources.isDownloaded("evict-79"));
    }

    @Test
    public void losslessDownloadInBestQualityArmsRouteRefreshForDacUpgrade() {
        PlaybackQualityPolicy match = new PlaybackQualityPolicy(BEST_QUALITY, false, true);
        PlaybackQualityPolicy capLossless = new PlaybackQualityPolicy(BEST_QUALITY, true, true);
        assertTrue(match.usesOutputForDownload(VARIANT_LOSSLESS, VARIANT_UNKNOWN));
        assertTrue(capLossless.usesOutputForDownload(VARIANT_LOSSLESS, VARIANT_HI_RES_LOSSLESS));
        assertFalse(capLossless.usesOutputForDownload(VARIANT_LOSSLESS, VARIANT_LOSSLESS));
        assertFalse(match.usesOutputForDownload(VARIANT_HI_RES_LOSSLESS, VARIANT_UNKNOWN));

        Selection selection = new Selection();
        int initial = selection.configuration(match);
        selection.selected(match, 48000);
        assertFalse(match.shouldStreamInstead(VARIANT_LOSSLESS, VARIANT_UNKNOWN, 48000, false));
        assertTrue(selection.routeChanged(match, 192000));
        assertNotEquals(initial, selection.configuration(match));
        assertTrue(match.shouldStreamInstead(VARIANT_LOSSLESS, VARIANT_UNKNOWN, 192000, false));
        assertTrue(selection.routeChanged(match, 48000));
        assertFalse(match.shouldStreamInstead(VARIANT_LOSSLESS, VARIANT_UNKNOWN, 48000, false));
    }

    @Test
    public void capsNeverReplaceTheSpatialOrDefaultDownloadPolicy() {
        for (boolean cap : BOTH) {
            for (boolean match : BOTH) {
                PlaybackQualityPolicy nativeMode = new PlaybackQualityPolicy(DEFAULT, cap, match);
                PlaybackQualityPolicy binaural = new PlaybackQualityPolicy(BINAURAL, cap, match);
                PlaybackQualityPolicy atmos = new PlaybackQualityPolicy(ATMOS, cap, match);
                for (int tier : APP_TIERS) {
                    for (int download = VARIANT_UNKNOWN; download <= VARIANT_DOLBY_AUDIO; download++) {
                        assertFalse(nativeMode.shouldStreamInstead(download, tier, 48000, true));
                        assertTrue(binaural.shouldStreamInstead(download, tier, 48000, false));
                        assertFalse(atmos.shouldStreamInstead(download, tier, 48000, false));
                        assertEquals(download != VARIANT_DOLBY_ATMOS,
                                atmos.shouldStreamInstead(download, tier, 48000, true));
                    }
                }
            }
        }
    }
}
