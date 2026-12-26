package dev.mozkey.bridge;

import static org.junit.Assert.assertEquals;

import dev.mozkey.bridge.meltype.RomajiDetector;
import org.junit.Test;

/** www, as Mozc's romaji table has it. */
public class RomajiWwwTest {
    private static String kana(String raw, boolean isFinal) {
        RomajiDetector.TokenizedInput t = new RomajiDetector().tokenize(raw, isFinal);
        StringBuilder b = new StringBuilder();
        for (RomajiDetector.CompositionUnit u : t.units) b.append(u.kana);
        return b + "|" + t.pending;
    }

    @Test
    public void laughing() {
        assertEquals("くさ|w", kana("kusaw", false));
        assertEquals("くさ|ww", kana("kusaww", false));
        assertEquals("くさw|ww", kana("kusawww", false));
        assertEquals("くさww|ww", kana("kusawwww", false));
        assertEquals("くさwww", kana("kusawww", true).split("\\|")[0]);
        assertEquals("くさwww", new RomajiDetector().convertLenient("kusawww", true));
        assertEquals("くさWWW", kana("kusaWWW", true).split("\\|")[0]);
    }

    @Test
    public void theRestAsBefore() {
        assertEquals("っわ|", kana("wwa", false));
        assertEquals("wっわ|", kana("wwwa", false));
        assertEquals("がっこう|", kana("gakkou", false));
        assertEquals("www。えぁ", kana("www.exa", true).split("\\|")[0]);
        assertEquals("わ|", kana("wa", false));
    }
}
