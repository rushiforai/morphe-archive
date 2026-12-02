package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.After;
import org.junit.Test;

public final class RamblerSwiftKeyStripCaseTest {
    @After
    public void tearDown() {
        RamblerSwiftKeyStripCase.resetForTesting();
    }

    @Test
    public void stripFollowsSwiftKeyShiftAndCapsLock() {
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_TITLE);
        List<String> title = RamblerSwiftKeyStripCase.buildCaseCandidates("say hello", "", 5);
        assertNotNull(title);
        assertEquals("Hello", title.get(0));

        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_UPPER);
        List<String> upper = RamblerSwiftKeyStripCase.buildCaseCandidates("say hello", "", 5);
        assertNotNull(upper);
        assertEquals("HELLO", upper.get(0));

        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_NONE);
        assertNull(RamblerSwiftKeyStripCase.buildCaseCandidates("say hello", "", 5));
    }

    @Test
    public void mentionsEmailsDigitIdsBanglaAndEmojiAreNeverRecased() {
        assertFalse(RamblerSwiftKeyStripCase.isRecasable("@username"));
        assertFalse(RamblerSwiftKeyStripCase.isRecasable("user@example.com"));
        assertFalse(RamblerSwiftKeyStripCase.isRecasable("alex@example.com"));
        assertFalse(RamblerSwiftKeyStripCase.isRecasable("11alex"));
        assertFalse(RamblerSwiftKeyStripCase.isRecasable("বাংলা"));
        assertFalse(RamblerSwiftKeyStripCase.isRecasable("hello😀"));
        assertFalse(RamblerSwiftKeyStripCase.isRecasable("12345"));

        assertTrue(RamblerSwiftKeyStripCase.isRecasable("hello"));
        assertTrue(RamblerSwiftKeyStripCase.isRecasable("iPhone"));
        assertEquals("Hello", RamblerSwiftKeyStripCase.applyCase("hello", RamblerSwiftKeyStripCase.CASE_TITLE));
        assertEquals("HELLO", RamblerSwiftKeyStripCase.applyCase("hello", RamblerSwiftKeyStripCase.CASE_UPPER));
        assertEquals("বাংলা", RamblerSwiftKeyStripCase.applyCase("বাংলা", RamblerSwiftKeyStripCase.CASE_UPPER));
    }

    @Test
    public void midWordStripChangeCoversWholeWordNotJustTypedPrefix() {
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_TITLE);
        List<String> candidates = RamblerSwiftKeyStripCase.buildCaseCandidates("say he", "llo world", 5);
        assertNotNull(candidates);
        assertEquals("Hello", candidates.get(0));
    }

    @Test
    public void stripCaseModeAcceptsEveryCycleStep() {
        RamblerSwiftKeyStripCase.resetForTesting();
        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE,
                RamblerSwiftKeyStripCase.currentShiftCaseMode());
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_TITLE);
        assertEquals(RamblerSwiftKeyStripCase.CASE_TITLE,
                RamblerSwiftKeyStripCase.currentShiftCaseMode());
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_UPPER);
        assertEquals(RamblerSwiftKeyStripCase.CASE_UPPER,
                RamblerSwiftKeyStripCase.currentShiftCaseMode());
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_NONE);
        assertEquals("the third step must return to lowercase, not stick", 
                RamblerSwiftKeyStripCase.CASE_NONE,
                RamblerSwiftKeyStripCase.currentShiftCaseMode());
    }

    @Test
    public void offersEveryCasingAtOnceSoTheStripIsNotLeftWithOneWord() {
        RamblerSwiftKeyStripCase.resetForTesting();
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_TITLE);
        List<String> title = RamblerSwiftKeyStripCase.buildCaseCandidates("say hello", "", 3);
        assertNotNull(title);
        assertEquals(3, title.size());
        assertEquals("Hello", title.get(0));
        assertTrue(title.contains("HELLO"));

        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_UPPER);
        List<String> upper = RamblerSwiftKeyStripCase.buildCaseCandidates("say hello", "", 3);
        assertNotNull(upper);
        assertEquals(3, upper.size());
        assertEquals("HELLO", upper.get(0));

        RamblerSwiftKeyStripCase.resetForTesting();
    }

    @Test
    public void committedWordGetsATrailingSpaceLikeGboardsOwnSuggestions() {
        assertTrue(RamblerAtMentionStripRuntime.needsTrailingSpace(null));
        assertTrue(RamblerAtMentionStripRuntime.needsTrailingSpace(""));
        assertTrue(RamblerAtMentionStripRuntime.needsTrailingSpace("next"));
        assertFalse("already separated", RamblerAtMentionStripRuntime.needsTrailingSpace(" next"));
        assertFalse("punctuation stays glued", RamblerAtMentionStripRuntime.needsTrailingSpace(","));
        assertFalse(RamblerAtMentionStripRuntime.needsTrailingSpace("."));
        assertTrue("an opening bracket is a word boundary, so a space is right",
                RamblerAtMentionStripRuntime.needsTrailingSpace("("));
    }

    @Test
    public void applyCaseNoneDowncastsUpperAndMixedWords() {
        assertEquals("hello",
                RamblerSwiftKeyStripCase.applyCase("Hello", RamblerSwiftKeyStripCase.CASE_NONE));
        assertEquals("bangla",
                RamblerSwiftKeyStripCase.applyCase("BANGLA", RamblerSwiftKeyStripCase.CASE_NONE));
        assertEquals("Hello",
                RamblerSwiftKeyStripCase.applyCase("hello", RamblerSwiftKeyStripCase.CASE_TITLE));
        assertEquals("HELLO",
                RamblerSwiftKeyStripCase.applyCase("hello", RamblerSwiftKeyStripCase.CASE_UPPER));
    }
}
