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
}
