package app.morphe.extension.swiftkey.mods.visual;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class KeyDrawHookClampTest {

    @Test
    public void clampOffsetAxis_normalBounds_allowsFreeShiftAndClampsEdges() {
        // item [30, 75] inside [2, 98]: minDelta = -28, maxDelta = +23
        assertEquals(0f, KeyDrawHook.clampOffsetAxis(0f, 30f, 75f, 2f, 98f), 0.001f);
        assertEquals(-10f, KeyDrawHook.clampOffsetAxis(-10f, 30f, 75f, 2f, 98f), 0.001f);
        assertEquals(12f, KeyDrawHook.clampOffsetAxis(12f, 30f, 75f, 2f, 98f), 0.001f);
        assertEquals(-28f, KeyDrawHook.clampOffsetAxis(-40f, 30f, 75f, 2f, 98f), 0.001f);
        assertEquals(23f, KeyDrawHook.clampOffsetAxis(40f, 30f, 75f, 2f, 98f), 0.001f);
    }

    @Test
    public void clampOffsetAxis_oversizedItem_allowsShiftInsteadOfFreezing() {
        // item [-5, 105] larger than [2, 98]: minDelta = +7, maxDelta = -7
        assertEquals(0f, KeyDrawHook.clampOffsetAxis(0f, -5f, 105f, 2f, 98f), 0.001f);
        assertEquals(-5f, KeyDrawHook.clampOffsetAxis(-5f, -5f, 105f, 2f, 98f), 0.001f);
        assertEquals(5f, KeyDrawHook.clampOffsetAxis(5f, -5f, 105f, 2f, 98f), 0.001f);
        assertEquals(-7f, KeyDrawHook.clampOffsetAxis(-20f, -5f, 105f, 2f, 98f), 0.001f);
        assertEquals(7f, KeyDrawHook.clampOffsetAxis(20f, -5f, 105f, 2f, 98f), 0.001f);
    }

    @Test
    public void hintNormScale_matchesTopRowHintsAcrossRuAndEn() {
        KeyDrawHook.resetHintNormState();
        boolean[] raised = new boolean[1];

        // Letter key establishes reference hint size (30.5f).
        assertEquals(1f, KeyDrawHook.updateAndComputeHintNormScale(1L, "а", 120, 30.5f, raised), 0.001f);
        assertFalse(raised[0]);

        // RU top-row digit "2" shrunk to 27.8f scales up to match 30.5f.
        float ruScale = KeyDrawHook.updateAndComputeHintNormScale(1L, "2", 102, 27.8f, raised);
        assertEquals(30.5f / 27.8f, ruScale, 0.001f);
        assertEquals(30.5f, 27.8f * ruScale, 0.01f);

        // EN top-row digit "2" at 30.0f scales up to the exact same effective size.
        float enScale = KeyDrawHook.updateAndComputeHintNormScale(1L, "2", 102, 30.0f, raised);
        assertEquals(30.5f / 30.0f, enScale, 0.001f);
        assertEquals(30.5f, 30.0f * enScale, 0.01f);

        // Higher letter-row hint raises reference and signals redraw.
        assertEquals(1f, KeyDrawHook.updateAndComputeHintNormScale(1L, "q", 120, 32.0f, raised), 0.001f);
        assertTrue(raised[0]);
        assertEquals(32.0f / 27.8f, KeyDrawHook.updateAndComputeHintNormScale(1L, "2", 102, 27.8f, raised), 0.001f);
    }

    @Test
    public void hintNormScale_ignoresPunctuationCapsRatioAndResetsOnThemeOrHeightChange() {
        KeyDrawHook.resetHintNormState();
        boolean[] raised = new boolean[1];

        // Seed reference with a letter key.
        assertEquals(1f, KeyDrawHook.updateAndComputeHintNormScale(1L, "f", 120, 30.0f, raised), 0.001f);

        // Punctuation key must not pollute reference or be scaled.
        assertEquals(1f, KeyDrawHook.updateAndComputeHintNormScale(1L, ".", 120, 48.0f, raised), 0.001f);
        assertFalse(raised[0]);
        assertEquals(30.0f / 28.0f, KeyDrawHook.updateAndComputeHintNormScale(1L, "-", 102, 28.0f, raised), 0.001f);

        // Very small hint size is capped at 1.22x.
        assertEquals(1.22f, KeyDrawHook.updateAndComputeHintNormScale(1L, "3", 102, 20.0f, raised), 0.001f);

        // Theme sequence change resets reference.
        assertEquals(1f, KeyDrawHook.updateAndComputeHintNormScale(2L, "f", 120, 26.0f, raised), 0.001f);
        assertEquals(26.0f / 24.0f, KeyDrawHook.updateAndComputeHintNormScale(2L, "2", 102, 24.0f, raised), 0.001f);

        // Significant letter key height change (>4px) resets reference.
        assertEquals(1f, KeyDrawHook.updateAndComputeHintNormScale(2L, "f", 140, 22.0f, raised), 0.001f);
        assertEquals(1f, KeyDrawHook.updateAndComputeHintNormScale(2L, "2", 118, 22.0f, raised), 0.001f);
    }

    @Test
    public void resolveEffectiveMainLabel_decouplesSpacebarFromLanguageKey() {
        // Dedicated language-switch key keeps its language label (never remapped to SwiftKey).
        assertEquals("En", KeyDrawHook.resolveEffectiveMainLabel("En", false, false, 90, 100));
        assertEquals("Ru", KeyDrawHook.resolveEffectiveMainLabel("Ru", false, false, 90, 100));
        assertEquals("ru", KeyDrawHook.resolveEffectiveMainLabel("ru", false, false, 110, 100));

        // Spacebar showing the language indicator always resolves to "SwiftKey".
        assertEquals("SwiftKey", KeyDrawHook.resolveEffectiveMainLabel("ru", true, false, 320, 100));
        assertEquals("SwiftKey", KeyDrawHook.resolveEffectiveMainLabel("en", true, false, 320, 100));

        // Wide spacebar fallback catches unlabeled spacebar drawables displaying language text.
        assertEquals("SwiftKey", KeyDrawHook.resolveEffectiveMainLabel("ru", false, false, 320, 100));
        assertEquals("SwiftKey", KeyDrawHook.resolveEffectiveMainLabel("EN", false, false, 280, 100));

        // Other keys keep their normal target labels.
        assertEquals("SwiftKey", KeyDrawHook.resolveEffectiveMainLabel("SwiftKey", false, false, 320, 100));
        assertEquals("a", KeyDrawHook.resolveEffectiveMainLabel("a", false, false, 90, 100));
        assertEquals("PAD:5", KeyDrawHook.resolveEffectiveMainLabel("5", false, true, 120, 100));
    }
}
