package app.template.extension.guardian;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class WordMatcherTest {
    private static boolean matches(String words, String text) {
        return new WordMatcher(words).matches(text);
    }

    @Test
    public void onlyWholeWords() {
        assertTrue(matches("war", "The war goes on"));
        assertTrue(matches("war", "War: what now?"));
        assertTrue(matches("war", "An end to war"));
        assertTrue(matches("war", "The post-war years"));
        assertFalse(matches("war", "A warning to Warsaw"));
        assertFalse(matches("war", "Software"));
        assertFalse(matches("war", "war2"));
    }

    @Test
    public void capitalsDoNotMatter() {
        assertTrue(matches("TRUMP", "trump speaks"));
        assertTrue(matches("trump", "TRUMP SPEAKS"));
        assertTrue(matches("ærø", "Færgen til ÆRØ"));
    }

    @Test
    public void accentedLettersAreLetters() {
        assertTrue(matches("Pelé", "PELÉ remembered"));
        assertTrue(matches("Mbappé", "Kylian Mbappé’s return"));
        assertFalse("the word goes on", matches("caf", "The café"));
        assertFalse("another word", matches("Pele", "Pelé remembered"));
        // The same letter as one character and as a letter with an accent behind it.
        assertTrue(matches("Pel\u00e9", "Pele\u0301 remembered"));
        assertTrue(matches("Pele\u0301", "Pel\u00e9 remembered"));
        assertFalse("the accent belongs to the word", matches("Pele", "Pele\u0301 remembered"));
    }

    @Test
    public void severalWordsAndPhrases() {
        String words = " trump, prince  harry;\nOasis ,, ";
        assertTrue(matches(words, "Oasis are back"));
        assertTrue(matches(words, "Prince\u00a0Harry in court"));
        assertTrue(matches(words, "Trump"));
        assertFalse(matches(words, "Harry the prince"));
    }

    @Test
    public void bothApostrophes() {
        assertTrue(matches("don't look up", "Don’t look up: a review"));
        assertTrue(matches("don’t look up", "Don't Look Up"));
        assertTrue(matches("trump", "Trump’s plan"));
    }

    @Test
    public void signsInAWordAreNotAPattern() {
        assertTrue(matches("C++", "Learning C++ at 60"));
        assertFalse(matches("a.c", "abc"));
        assertFalse(matches("(.*)", "anything"));
        assertTrue(matches("\\E.*", "the \\E.* one"));
        assertFalse(matches("\\E.*", "the E one"));
    }

    @Test
    public void markupIsNotAWord() {
        assertTrue(matches("trump", "<strong>Trump</strong> speaks"));
        assertFalse(matches("strong", "<strong>Trump</strong> speaks"));
        assertFalse(matches("amp", "Marks &amp; Spencer"));
        assertTrue(matches("spencer", "Marks &amp; Spencer"));
    }

    @Test
    public void nothingToFind() {
        for (String words : new String[] {null, "", "  ", ",;\n", "-, '"}) {
            assertTrue(new WordMatcher(words).isEmpty());
            assertFalse(matches(words, "- ' anything, ;"));
        }
        assertFalse(matches("trump", null));
        assertFalse(matches("trump", ""));
    }
}
