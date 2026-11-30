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
}
