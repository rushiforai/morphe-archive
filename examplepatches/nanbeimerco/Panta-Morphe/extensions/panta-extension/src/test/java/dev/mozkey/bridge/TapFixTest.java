package dev.mozkey.bridge;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import dev.mozkey.bridge.meltype.CompositionDetector;
import dev.mozkey.bridge.meltype.DictionaryLoader;
import dev.mozkey.bridge.meltype.LanguageMemory;
import java.io.FileInputStream;
import java.io.InputStream;
import org.junit.BeforeClass;
import org.junit.Test;

/** Which letters the typo correction by taps leaves alone, as English. */
public class TapFixTest {
    private static CompositionDetector detector;

    @BeforeClass public static void load() throws Exception {
        try (InputStream in = new FileInputStream("../../patches/src/main/resources/panta/meltype/meltype_dict.zip")) {
            detector = new CompositionDetector(DictionaryLoader.fromZipStream(in));
        }
    }

    /** The letter that breaks the romaji is marked by a bar after it. */
    private static boolean breaks(String marked) {
        int at = marked.indexOf('|');
        return detector.words.breaksInEnglish(new LanguageMemory.View(null, false), marked.replace("|", ""), at - 1);
    }

    @Test public void breakInEnglish() {
        for (String s : new String[] {"googl|w", "st|ora", "tw|itt", "kyouhast|ora", "Googl|e",
            "tenkidagoogl|ekaisya", "kyouhast|oredekau"}) {
            assertTrue(s, breaks(s));
        }
        for (String s : new String[] {"hahs|i", "wasurrt|", "nanndws|uka", "tabemasn|enn", "kyouhahs|i", "ks|aku"}) {
            assertFalse(s, breaks(s));
        }
    }

    @Test public void notLoadedYet() {
        assertEquals("1", new String(MeltypeBridge.englishWordStartForNative(new byte[] {'k', 's', '\t'})));
    }
}
