package app.voidhack.extension.applemusic.quality;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class PlaybackBadgeTest {
    private final PlaybackBadge hires = new PlaybackBadge(42, "Antithese", 3, 24, 96000, "alac", false);
    private final PlaybackBadge aac = new PlaybackBadge(43, "PARADOX", 0, 0, 44100, "mp4a-latm", false);
    private final PlaybackBadge stale = new PlaybackBadge(42, "Antithese", 0, 0, 44100, "mp4a-latm", false);
    private final PlaybackBadge empty = new PlaybackBadge(42, "Antithese", -1, -1, -1, null, false);

    @Test
    public void confirmedAacOffersTheSheetOnlyWhenBothStockBadgesAreHidden() {
        PlaybackBadge decoded = PlaybackBadge.decoded(43, "PARADOX", 43L, -1, 0, 44100, "mp4a-latm", null);
        assertSame(decoded, aac.resolve(hires, decoded, hires, true));
        assertTrue(decoded.showAac(false, true, true));
        assertFalse(decoded.showAac(true, true, true));
        assertFalse(decoded.showAac(false, false, true));
        assertFalse(aac.showAac(false, true, false));
        assertFalse(new PlaybackBadge(43, "PARADOX", 3, 24, 96000, "aac", false).showAac(false, true, true));
    }

    @Test
    public void coldStartUsesOnlyAnExactPausedSnapshotAndPreservesTheStockBadgeOnResume() {
        PlaybackBadge restored = empty.resolve(null, null, hires, false);
        assertSame(hires, restored);
        assertSame(hires, stale.resolve(restored, null, null, true));
        assertSame(empty, empty.resolve(null, null, hires, true));
        assertSame(empty, empty.resolve(null, null, aac, false));
        PlaybackBadge reused = new PlaybackBadge(42, "Other", -1, -1, -1, null, false);
        assertSame(reused, reused.resolve(null, null, hires, false));
        assertSame(stale, stale.resolve(null, null, hires, false));
        assertFalse(stale.showAac(false, true, false));
    }

    @Test
    public void adjacentAndConflictingAacCannotBecomeConfirmedPlayback() {
        assertNull(PlaybackBadge.decoded(42, "Antithese", 43L, -1, 0, 44100, "mp4a-latm", null));
        assertNull(PlaybackBadge.decoded(42, "Antithese", PlaybackBadge.eventQueue(null, 42), -1, 0, 44100, "mp4a-latm", null));
        assertNull(PlaybackBadge.decoded(42, "Antithese", PlaybackBadge.eventQueue(0L, 43), -1, 0, 44100, "mp4a-latm", null));
        assertNull(PlaybackBadge.decoded(42, "Antithese", 42L, 3, 0, 44100, "mp4a-latm", null));
        assertSame(hires, stale.resolve(hires, aac, null, true));
    }

    @Test
    public void activeRendererCanRecoverMissingOrStaleSessionWithoutDowngradingStock() {
        PlaybackBadge decoded = PlaybackBadge.decoded(42, "Antithese", 42L, -1, 24, 96000, "alac", null);
        assertEquals(AudioQualityModels.VARIANT_HI_RES_LOSSLESS, decoded.variant);
        assertSame(decoded, stale.resolve(null, decoded, null, true));
        assertSame(decoded, empty.resolve(null, decoded, null, true));
        assertFalse(decoded.showAac(false, true, true));
        PlaybackBadge lossless = new PlaybackBadge(42, "Antithese", 2, 16, 44100, "alac", false);
        PlaybackBadge atmos = new PlaybackBadge(42, "Antithese", 4, 0, 48000, "eac3-joc", false);
        for (PlaybackBadge stock : new PlaybackBadge[]{hires, lossless, atmos}) {
            assertSame(stock, stock.resolve(stale, stale, stale, true));
            assertSame(stock, stale.resolve(null, stock, stale, true));
            assertFalse(stock.showAac(false, true, true));
        }
    }

    @Test
    public void partialStockFormatOrVariantIsNotAnEmptySession() {
        PlaybackBadge codec = new PlaybackBadge(42, "Antithese", -1, -1, -1, "", false);
        PlaybackBadge variant = new PlaybackBadge(42, "Antithese", 1, -1, -1, null, false);
        PlaybackBadge rate = new PlaybackBadge(42, "Antithese", -1, -1, 44100, null, false);
        for (PlaybackBadge partial : new PlaybackBadge[]{codec, variant, rate}) {
            assertSame(partial, partial.resolve(null, null, hires, false));
        }
    }

    @Test
    public void queueSwitchInBothDirectionsDoesNotCarryThePreviousCodec() {
        PlaybackBadge next = aac.resolve(hires, hires, hires, true);
        assertSame(aac, next);
        assertFalse(next.showAac(false, true, false));
        PlaybackBadge decoded = PlaybackBadge.decoded(43, "PARADOX", PlaybackBadge.eventQueue(0L, 43), -1, 0, 44100, "audio/mp4a-latm", null);
        next = aac.resolve(next, decoded, hires, true);
        assertSame(decoded, next);
        assertTrue(next.showAac(false, true, true));
        assertSame(hires, hires.resolve(next, decoded, decoded, true));
        assertSame(hires, stale.resolve(next, hires, decoded, true));
    }

    @Test
    public void mixedSessionWithStaleVariantAndRealCodecCanRecoverOnlyToNativeQuality() {
        PlaybackBadge mixed = new PlaybackBadge(42, "Antithese", 1, 24, 96000, "alac", false);
        assertSame(hires, mixed.resolve(null, hires, null, true));
        assertSame(mixed, mixed.resolve(null, stale, null, true));
        assertSame(hires, empty.resolve(hires, null, stale, false));
        assertFalse(mixed.showAac(false, true, true));
    }
}
