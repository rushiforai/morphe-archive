package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import java.util.List;
import org.junit.Test;

public final class RamblerEnglishPhraseSuggesterTest {
    @Test public void wantedToSuggestsPhraseContinuations() {
        List<RamblerBanglaContextSuggester.ContextSuggestion> got = RamblerEnglishPhraseSuggester.suggest("I wanted to", 3);
        assertFalse(got.isEmpty());
        assertEquals("say that", got.get(0).label);
        assertEquals("to say that", got.get(0).commitText);
        assertEquals(2, got.get(0).deleteCount);
    }

    @Test public void trailingWhitespaceAndBanglaPrefixHandledCleanly() {
        assertEquals("say that", RamblerEnglishPhraseSuggester.suggest("I wanted to  ", 1).get(0).label);
        assertTrue(RamblerEnglishPhraseSuggester.suggest("আমি ", 3).isEmpty());
    }

    @Test public void sentenceEndingsFollowCompleteAndPartiallyTypedPhrases() {
        var typed = RamblerEnglishPhraseSuggester.suggest("Hi! I wanted to Sa", 1);
        assertEquals(1, typed.size());
        assertEquals("say that", typed.get(0).label);
        assertEquals("Say that", typed.get(0).commitText);
        assertEquals(2, typed.get(0).deleteCount);
        assertEquals("tell you that", RamblerEnglishPhraseSuggester.suggest("I wanted to te", 1).get(0).label);
        var ending = RamblerEnglishPhraseSuggester.suggest("I wanted to say that ", 1).get(0);
        assertEquals("I really appreciate it.", ending.commitText);
        assertEquals(0, ending.deleteCount);
        assertEquals("send me the link?", RamblerEnglishPhraseSuggester.suggest("Could you please ", 1).get(0).label);
        assertEquals("hearing from you.", RamblerEnglishPhraseSuggester.suggest("Looking forward to he", 1).get(0).label);
    }

    @Test public void contractionsPreserveTypedCaseAndApostrophe() {
        var phrase = RamblerEnglishPhraseSuggester.suggest("I’m", 1).get(0);
        assertEquals("I’m on my way", phrase.commitText);
        assertEquals(3, phrase.deleteCount);
        assertEquals("thank you for your help.", RamblerEnglishPhraseSuggester.suggest("I'd like to ", 1).get(0).label);
    }

    @Test public void noMatchesAcrossBoundariesOrUnrelatedWords() {
        for (String text : new String[]{"I wanted to\n", "I wanted\nto ", "I wanted to. ", "I wanted to xyz",
                "I wanted to sa ", "I wanted to আমি", "আমিI wanted to ", "@can you ", "https://can you "}) {
            assertTrue(text, RamblerEnglishPhraseSuggester.suggest(text, 3).isEmpty());
        }
        assertTrue(RamblerEnglishPhraseSuggester.suggest(null, 1).isEmpty());
        assertTrue(RamblerEnglishPhraseSuggester.suggest("I wanted to", 0).isEmpty());
    }
}
