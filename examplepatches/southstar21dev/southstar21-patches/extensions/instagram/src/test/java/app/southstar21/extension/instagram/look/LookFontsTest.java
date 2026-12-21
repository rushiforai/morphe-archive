package app.southstar21.extension.instagram.look;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.nio.charset.StandardCharsets;

public class LookFontsTest {
    private static int cut(String text, int n) {
        return LookFonts.utf8Start(text.getBytes(StandardCharsets.UTF_8), n);
    }

    @Test
    public void keepsWholeCharacters() {
        assertEquals(3, cut("abc", 3));
        // "é" is two bytes, "€" three, the emoji four.
        assertEquals(3, cut("aé", 3));
        assertEquals(4, cut("a€", 4));
        assertEquals(5, cut("a\uD83D\uDE00", 5));
    }

    @Test
    public void dropsACharacterCutOff() {
        assertEquals(1, cut("aé", 2));
        assertEquals(1, cut("a€", 2));
        assertEquals(1, cut("a€", 3));
        assertEquals(1, cut("a\uD83D\uDE00", 4));
    }
}
