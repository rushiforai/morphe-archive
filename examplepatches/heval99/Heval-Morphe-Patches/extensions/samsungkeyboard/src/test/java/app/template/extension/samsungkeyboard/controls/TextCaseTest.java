package app.template.extension.samsungkeyboard.controls;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.Locale;

/** The order of the cases and where a word starts. */
public class TextCaseTest {
    private static final Locale ENGLISH = Locale.ENGLISH;
    private static final Locale TURKISH = new Locale("tr");

    @Test
    public void smallThenTitleThenCapitalsAndAround() {
        assertEquals("Hello World", TextCase.next("hello world", ENGLISH));
        assertEquals("HELLO WORLD", TextCase.next("Hello World", ENGLISH));
        assertEquals("hello world", TextCase.next("HELLO WORLD", ENGLISH));
    }

    @Test
    public void mixedLettersBecomeSmallFirst() {
        assertEquals("hello world", TextCase.next("Hello world", ENGLISH));
        assertEquals("iphone", TextCase.next("iPhone", ENGLISH));
    }

    @Test
    public void everyTextGoesAroundWithoutGettingStuck() {
        for (String text : new String[] {"a", "A", "1a", "a b", "x-ray 3d", "straße", "ß", "άλφα", "привет мир"}) {
            String now = text.toLowerCase(ENGLISH);
            boolean capitals = false;
            for (int i = 0; i < 3; i++) {
                String next = TextCase.next(now, ENGLISH);
                assertTrue(text, next != null && !next.equals(now));
                now = next;
                capitals |= now.equals(now.toUpperCase(ENGLISH));
            }
            assertTrue(text, capitals);
        }
    }

    @Test
    public void textWithoutCaseStaysAsItIs() {
        for (String text : new String[] {"123", "...", " ", "\u4f60\u597d", "\uD83D\uDE00"}) assertNull(text, TextCase.next(text, ENGLISH));
    }

    @Test
    public void wordsStartAfterSpacesAndSignsButNotInsideAWord() {
        assertEquals("Don't Stop", TextCase.next("don't stop", ENGLISH));
        assertEquals("It\u2019s (New) Rock-And-Roll", TextCase.next("it\u2019s (new) rock-and-roll", ENGLISH));
        assertEquals("'Quoted' 2nd Line\nNext", TextCase.next("'quoted' 2nd line\nnext", ENGLISH));
        // An accent as a character of its own.
        assertEquals("Cafe\u0301s", TextCase.next("cafe\u0301s", ENGLISH));
    }

    @Test
    public void theLanguageDecidesAboutTheTurkishI() {
        assertEquals("\u0130zmir I\u015f\u0131k", TextCase.next("izmir \u0131\u015f\u0131k", TURKISH));
        assertEquals("\u0130ZM\u0130R", TextCase.next("\u0130zmir", TURKISH));
        assertEquals("izmir", TextCase.next("\u0130ZM\u0130R", TURKISH));
        assertEquals("Izmir", TextCase.next("izmir", ENGLISH));
    }

    private static void assertTrue(String message, boolean condition) {
        org.junit.Assert.assertTrue(message, condition);
    }
}
