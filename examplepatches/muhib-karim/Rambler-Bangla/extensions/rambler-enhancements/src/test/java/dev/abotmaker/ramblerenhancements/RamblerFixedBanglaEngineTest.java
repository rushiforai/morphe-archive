package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import org.junit.Test;

/** Unit tests for Probhat / Jatiya (2018) / Jatiya fixed-layout smart Bengali typing transforms. */
public final class RamblerFixedBanglaEngineTest {
    private static RamblerRidmikSettings.Config cfg(
            boolean autoVowel, boolean oldKar, boolean oldReph, boolean autoChandra, boolean tradKar) {
        return new RamblerRidmikSettings.Config(
                true, true, true, true, true, autoVowel, oldKar, oldReph, autoChandra, tradKar);
    }

    private static String run(RamblerRidmikSettings.Config c, String... keys) {
        RamblerFixedBanglaEngine e = new RamblerFixedBanglaEngine();
        for (String k : keys) e.input(k, c);
        return e.flushAndReset(c);
    }

    @Test
    public void autoVowelFormsIndependentVowels() {
        RamblerRidmikSettings.Config c = cfg(true, false, true, true, false);
        assertEquals("আ", run(c, "া"));
        assertEquals("আ", run(c, "্", "া"));
        assertEquals("কাআ", run(c, "ক", "া", "্", "া"));
        assertEquals("ই", run(c, "ি"));
        assertEquals("উ", run(c, "্", "ু"));
        assertEquals("া", run(cfg(false, false, false, false, false), "া"));
    }

    @Test
    public void oldKarOrderHandlesPreBaseKarsConjunctsPholasAndNukta() {
        RamblerRidmikSettings.Config c = cfg(true, true, true, true, false);
        assertEquals("কি", run(c, "ি", "ক"));
        assertEquals("কে", run(c, "ে", "ক"));
        assertEquals("কৈ", run(c, "ৈ", "ক"));
        assertEquals("কো", run(c, "ে", "ক", "া"));
        assertEquals("কৌ", run(c, "ে", "ক", "\u09D7"));
        assertEquals("ক্ষি", run(c, "ি", "ক", "্", "ষ"));
        assertEquals("ক্রি", run(c, "ি", "ক", "\u09CD\u09B0"));
        assertEquals("ক্যি", run(c, "ি", "ক", "\u09CD\u09AF"));
        assertEquals("\u09A1\u09BC\u09BF", run(c, "ি", "\u09A1\u09BC"));
    }

    @Test
    public void oldStyleRephMovesBeforeConsonantAndConjunctClusters() {
        RamblerRidmikSettings.Config c = cfg(true, false, true, true, false);
        assertEquals("র্ক", run(c, "ক", "র্"));
        assertEquals("র্ক্ত", run(c, "ক", "্", "ত", "র্"));
        assertEquals("র্\u09A1\u09BC", run(c, "\u09A1\u09BC", "র্"));
        assertEquals("কর্", run(cfg(true, false, false, true, false), "ক", "র্"));
    }

    @Test
    public void yaPholaAfterRaInsertsZwj() {
        RamblerRidmikSettings.Config c = cfg(true, false, true, true, false);
        assertEquals("র\u200D্য", run(c, "র", "\u09CD\u09AF"));
    }

    @Test
    public void autoChandraReordersAfterKarIncludingNuktaConsonants() {
        RamblerRidmikSettings.Config c = cfg(true, false, true, true, false);
        assertEquals("কাঁ", run(c, "ক", "ঁ", "া"));
        assertEquals("\u09A1\u09BC\u09BE\u0981", run(c, "\u09A1\u09BC", "ঁ", "া"));
    }

    @Test
    public void traditionalKarInsertsZwnjBeforeLigatureMakingKars() {
        RamblerRidmikSettings.Config c = cfg(true, false, true, true, true);
        assertEquals("ক\u200Cু", run(c, "ক", "ু"));
        assertEquals("ক\u200Cূ", run(c, "ক", "ূ"));
        assertEquals("ক\u200Cৃ", run(c, "ক", "ৃ"));
    }

    @Test
    public void backspaceClearsPendingKarAndBufferCleanly() {
        RamblerRidmikSettings.Config c = cfg(true, true, true, true, false);
        RamblerFixedBanglaEngine e = new RamblerFixedBanglaEngine();
        e.input("ি", c);
        assertTrue(e.isComposing());
        assertTrue(e.backspace());
        assertFalse(e.isComposing());
        assertFalse(e.backspace());

        e.input("ক", c);
        e.input("া", c);
        assertTrue(e.backspace());
        assertEquals("ক", e.composingText());
    }
}
