package dev.jason.gboardpatches.extension.swiftkey;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.After;
import org.junit.Test;

public final class GboardSwiftKeyRuntimeTest {
    @After
    public void tearDown() {
        GboardSwiftKeyRuntime.resetForTesting();
    }

    @Test
    public void shiftTapCyclesStripCaseLikeSwiftKey() {
        // lower -> Title -> UPPER -> lower, one step per tap.
        assertEquals(GboardSwiftKeyRuntime.CASE_TITLE,
                GboardSwiftKeyRuntime.nextCaseModeOnShiftTap(GboardSwiftKeyRuntime.CASE_NONE, -1L));
        assertEquals(GboardSwiftKeyRuntime.CASE_UPPER,
                GboardSwiftKeyRuntime.nextCaseModeOnShiftTap(GboardSwiftKeyRuntime.CASE_TITLE, 120L));
        assertEquals(GboardSwiftKeyRuntime.CASE_NONE,
                GboardSwiftKeyRuntime.nextCaseModeOnShiftTap(GboardSwiftKeyRuntime.CASE_UPPER, 120L));
        // A slow second tap must still advance to UPPER, not reset: a normal-paced double tap is
        // the common way people reach WORD, and the old rule silently dropped it to lowercase.
        assertEquals(GboardSwiftKeyRuntime.CASE_UPPER,
                GboardSwiftKeyRuntime.nextCaseModeOnShiftTap(GboardSwiftKeyRuntime.CASE_TITLE, 900L));
        assertEquals(GboardSwiftKeyRuntime.CASE_UPPER,
                GboardSwiftKeyRuntime.nextCaseModeOnShiftTap(GboardSwiftKeyRuntime.CASE_TITLE, -1L));
    }

    @Test
    public void stripReCasesOnlyWhenShiftIsActive() {
        GboardSwiftKeyRuntime.WordSpan span =
                GboardSwiftKeyRuntime.extractTouchingWord("say hello", "");
        assertEquals("hello", span.word);
        assertEquals(5, span.leftLen);
        assertEquals(0, span.rightLen);
        assertEquals(null, GboardSwiftKeyRuntime.extractTouchingWord("say hello ", ""));
        assertEquals(null, GboardSwiftKeyRuntime.extractTouchingWord("say 12345", ""));
    }

    @Test
    public void smartSpaceTrimOnlyTrimsSingleSpaceAfterWord() {
        assertTrue(GboardSwiftKeyRuntime.shouldTrimSpaceBeforePunctuation("hello ", ','));
        assertTrue(GboardSwiftKeyRuntime.shouldTrimSpaceBeforePunctuation("hello ", '.'));
        assertTrue(GboardSwiftKeyRuntime.shouldTrimSpaceBeforePunctuation("বাংলা ", '?'));
        assertTrue(GboardSwiftKeyRuntime.shouldTrimSpaceBeforePunctuation("(ok) ", '!'));
        assertFalse(GboardSwiftKeyRuntime.shouldTrimSpaceBeforePunctuation("hello", ','));
        assertFalse(GboardSwiftKeyRuntime.shouldTrimSpaceBeforePunctuation("hello  ", ','));
        assertFalse(GboardSwiftKeyRuntime.shouldTrimSpaceBeforePunctuation("hello, ", '.'));
        assertFalse(GboardSwiftKeyRuntime.shouldTrimSpaceBeforePunctuation(" ", ','));
        assertFalse(GboardSwiftKeyRuntime.shouldTrimSpaceBeforePunctuation("hello ", 'a'));
    }

    @Test
    public void typingStatsAutocorrectionHeuristic() {
        assertTrue(GboardSwiftKeyRuntime.isAutocorrection("helo", "hello"));
        assertFalse(GboardSwiftKeyRuntime.isAutocorrection("hello", "hello"));
        assertFalse(GboardSwiftKeyRuntime.isAutocorrection("Hello", "hello"));
        assertFalse(GboardSwiftKeyRuntime.isAutocorrection(null, "hello"));
        assertEquals("hello", GboardSwiftKeyRuntime.lastWordBeforeTrailingBreak("say hello. "));
        assertEquals(null, GboardSwiftKeyRuntime.lastWordBeforeTrailingBreak("say hello"));
    }

    @Test
    public void stripCaseResetAndSessionBoundaryResyncShiftState() {
        GboardSwiftKeyRuntime.syncCaseModeFromStrip(GboardSwiftKeyRuntime.CASE_UPPER);
        assertEquals(GboardSwiftKeyRuntime.CASE_UPPER, GboardSwiftKeyRuntime.currentCaseMode());

        // When the strip resets to CASE_NONE after tapping a re-cased suggestion, the mirrored
        // caseMode must reset too so the very next Shift tap advances to CASE_TITLE.
        GboardSwiftKeyRuntime.syncCaseModeFromStrip(GboardSwiftKeyRuntime.CASE_NONE);
        assertEquals(GboardSwiftKeyRuntime.CASE_NONE, GboardSwiftKeyRuntime.currentCaseMode());
        assertEquals(GboardSwiftKeyRuntime.CASE_TITLE,
                GboardSwiftKeyRuntime.nextCaseModeOnShiftTap(
                        GboardSwiftKeyRuntime.currentCaseMode(), -1L));

        // Keyboard hide / input-view change clears transient Shift state cleanly.
        GboardSwiftKeyRuntime.syncCaseModeFromStrip(GboardSwiftKeyRuntime.CASE_UPPER);
        GboardSwiftKeyRuntime.onKeyboardSessionReset();
        assertEquals(GboardSwiftKeyRuntime.CASE_NONE, GboardSwiftKeyRuntime.currentCaseMode());

        // Invalid modes normalize safely to CASE_NONE.
        GboardSwiftKeyRuntime.syncCaseModeFromStrip(99);
        assertEquals(GboardSwiftKeyRuntime.CASE_NONE, GboardSwiftKeyRuntime.currentCaseMode());
    }
}
