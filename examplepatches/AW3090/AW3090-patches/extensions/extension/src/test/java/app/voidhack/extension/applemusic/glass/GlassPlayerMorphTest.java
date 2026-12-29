package app.voidhack.extension.applemusic.glass;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class GlassPlayerMorphTest {
    private final GlassPlayerMorph frame = new GlassPlayerMorph();

    @Test public void aFastFinishAfterALongDragStartsOnceBeforeTheNativeStop() {
        frame.trackReturn(1f, 0, true);
        frame.trackReturn(0.34f, 1200, true);
        assertTrue(frame.trackReturn(0.03f, 1280, true));
        assertEquals(1f, frame.returnStrength, 0f);
        assertFalse(frame.trackReturn(0.01f, 1320, true));
        assertFalse(frame.trackReturn(0f, 1380, true));
        assertFalse(frame.trackReturn(0f, 1400, true));
        assertEquals(1f, frame.returnStrength, 0f);
    }

    @Test public void aSlowFinishOrSkippedFramesDoNotKickTheStationaryPill() {
        frame.trackReturn(1f, 0, true);
        frame.trackReturn(0.33f, 60, true);
        frame.trackReturn(0.18f, 315, true);
        assertFalse(frame.trackReturn(0.04f, 385, true));
        assertFalse(frame.trackReturn(0f, 395, true));
        frame.trackReturn(1f, 400, true);
        assertFalse(frame.trackReturn(0f, 450, true));
        assertEquals(0f, frame.returnStrength, 0f);
    }

    @Test public void cancelledOpeningAndInterruptedDismissalDiscardMomentum() {
        frame.trackReturn(0.35f, 0, true);
        assertFalse(frame.trackReturn(0.03f, 80, true));
        frame.trackReturn(1f, 200, true);
        frame.trackReturn(0.33f, 300, true);
        assertTrue(frame.trackReturn(0.03f, 450, true));
        assertTrue(frame.returnStrength > 0f && frame.returnStrength < 1f);
        frame.trackReturn(0.12f, 460, true);
        assertEquals(0f, frame.returnStrength, 0f);
        assertFalse(frame.trackReturn(0.02f, 510, true));
    }

    @Test public void disablingMotionCancelsTheReturnEvenWhenTheSheetKeepsMoving() {
        frame.trackReturn(1f, 0, true);
        frame.trackReturn(0.35f, 120, true);
        assertTrue(frame.trackReturn(0.03f, 200, true));
        frame.trackReturn(0.02f, 220, false);
        assertEquals(0f, frame.returnStrength, 0f);
        assertFalse(frame.trackReturn(0f, 250, true));
    }

    @Test public void tappingDuringTheDipBlendsItOutWithoutRestartingIt() {
        frame.trackReturn(1f, 0, true);
        frame.trackReturn(0.36f, 100, true);
        assertTrue(frame.trackReturn(0.02f, 180, true));
        frame.trackReturn(0f, 220, true);
        assertFalse(frame.trackReturn(0.01f, 240, true));
        assertTrue(frame.returnStrength > 0.95f);
        frame.trackReturn(0.06f, 260, true);
        assertEquals(0.5f, frame.returnStrength, 0.01f);
        assertFalse(frame.trackReturn(0.02f, 280, true));
        assertEquals(0.5f, frame.returnStrength, 0.01f);
        frame.trackReturn(0.15f, 300, true);
        assertEquals(0f, frame.returnStrength, 0f);
    }

    @Test public void artworkLeadsThePillInOneSmoothDipWithoutASecondKick() {
        float pill = 0f;
        float artwork = 0f;
        for (int i = 0; i <= 300; i++) {
            float t = i / 300f;
            float nextPill = GlassPlayerMorph.pillDip(t) * 96f;
            float nextArtwork = GlassPlayerMorph.artworkDip(t) * 96f;
            assertTrue(i <= 150 ? nextPill >= pill : nextPill <= pill);
            assertTrue(i <= 100 ? nextArtwork >= artwork : nextArtwork <= artwork);
            if (i == 100) assertEquals(20f, nextArtwork, 0.01f);
            if (i == 150) assertEquals(9f, nextPill, 0.01f);
            if (i == 1 || i == 300) {
                assertEquals(pill, nextPill, 0.015f);
                assertEquals(artwork, nextArtwork, 0.015f);
            }
            pill = nextPill;
            artwork = nextArtwork;
        }
        assertEquals(0f, pill, 0f);
        assertEquals(0f, artwork, 0f);
    }

    @Test public void progressCanBeInitializedFromTheLaidOutSheet() {
        assertEquals(1f, GlassPlayerMorph.progressAt(16, 16, 816), 0f);
        assertEquals(0.995f, GlassPlayerMorph.progressAt(20, 16, 816), 0.00001f);
        assertEquals(0.5f, GlassPlayerMorph.progressAt(416, 16, 816), 0f);
        assertEquals(0f, GlassPlayerMorph.progressAt(816, 16, 816), 0f);
        assertEquals(0f, GlassPlayerMorph.progressAt(900, 16, 816), 0f);
        assertEquals(0f, GlassPlayerMorph.progressAt(0, 0, 0), 0f);
    }

    @Test public void halfExpandedOutlineInterpolatesFromTheRestingPill() {
        assertTrue(update(0.5f));
        assertEquals(4, frame.left);
        assertEquals(6, frame.top);
        assertEquals(386, frame.right);
        assertEquals(437, frame.bottom);
        assertEquals(15f, frame.radius, 0f);
        assertEquals(128, frame.metadataAlpha);
        assertEquals(0, frame.glassAlpha);
        assertEquals(0, frame.miniAlpha);
    }

    @Test public void glassAndMetadataFadeMonotonicallyDuringDismissal() {
        int previousGlass = 0;
        int previousMetadata = 255;
        for (int i = 99; i > 0; i--) {
            assertTrue(update(i / 100f));
            assertTrue(frame.glassAlpha >= previousGlass);
            assertTrue(frame.metadataAlpha <= previousMetadata);
            assertEquals(0, frame.miniAlpha);
            previousGlass = frame.glassAlpha;
            previousMetadata = frame.metadataAlpha;
        }
        assertEquals(254, previousGlass);
        assertEquals(0, previousMetadata);
    }

    @Test public void directionChangesDoNotChangeTheFrameAtTheSameProgress() {
        assertTrue(update(0.14f));
        int alpha = frame.glassAlpha;
        float radius = frame.radius;
        assertEquals(128, alpha);
        assertTrue(update(0.04f));
        assertTrue(update(0.14f));
        assertEquals(alpha, frame.glassAlpha);
        assertEquals(radius, frame.radius, 0f);
    }

    @Test public void bothEndpointsRestoreTheirNativeLayersEvenWhenSkippedTo() {
        assertFalse(update(1f));
        assertEquals(0, frame.miniAlpha);
        assertEquals(255, frame.metadataAlpha);
        assertFalse(update(0f));
        assertEquals(255, frame.miniAlpha);
        assertEquals(0, frame.glassAlpha);
        assertEquals(0, frame.metadataAlpha);
        assertTrue(update(0.1f));
        assertFalse(update(1f));
        assertEquals(0, frame.miniAlpha);
        assertEquals(0, frame.glassAlpha);
    }

    @Test public void reducedMotionAndMissingGeometryLeaveMiniGlassAvailable() {
        assertFalse(frame.update(0.2f, false, 8, 12, 376, 72, 396, 802));
        assertEquals(255, frame.miniAlpha);
        assertEquals(0, frame.glassAlpha);
        assertFalse(frame.update(0.2f, true, 0, 0, 0, 0, 396, 802));
        assertEquals(255, frame.miniAlpha);
        assertEquals(0, frame.glassAlpha);
        assertTrue(update(0.2f));
        assertEquals(0, frame.miniAlpha);
        assertTrue(frame.glassAlpha > 0);
    }

    private boolean update(float progress) {
        return frame.update(progress, true, 8, 12, 376, 72, 396, 802);
    }
}
