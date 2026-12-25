package dev.mozkey.bridge;

import static org.junit.Assert.assertEquals;

import dev.mozkey.bridge.meltype.CompositionDetector;
import dev.mozkey.bridge.meltype.DictionaryLoader;
import dev.mozkey.bridge.meltype.LanguageMemory;
import dev.mozkey.bridge.meltype.ReadingLattice;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import org.junit.Test;

/** Once dorumagedonn is known to be Japanese, a capital after it no longer cuts it up. */
public class LearnedHeadTest {
    private static String read(CompositionDetector d, LanguageMemory m, String raw, Boolean before) {
        StringBuilder b = new StringBuilder();
        for (ReadingLattice.CompositionSegment s : d.segmentForBridge(new LanguageMemory.View(m, before),
                raw, false, before, null, false, false, false, false)) {
            b.append(s.isEnglish ? s.raw : s.kana + s.pending).append('|');
        }
        return b.toString();
    }

    @Test public void capitalAfterALearnedWord() throws Exception {
        File zip = new File("../../patches/src/main/resources/panta/meltype/meltype_dict.zip");
        CompositionDetector d;
        try (InputStream in = new FileInputStream(zip)) {
            d = new CompositionDetector(DictionaryLoader.fromZipStream(in));
        }
        LanguageMemory m = new LanguageMemory(null);
        String[] others = {"kyouhaiOS", "kyouhaiPhonewokau", "Rosewoyomu", "dorumagedonn", "donnQuixote", "asaX"};
        StringBuilder was = new StringBuilder(), is = new StringBuilder();
        for (String o : others) was.append(read(d, m, o, false)).append(' ');
        System.out.println("before " + read(d, m, "dorumagedonnX", false) + " " + was);
        m.remember("dorumagedonn", false, true, false);
        for (String o : others) is.append(read(d, m, o, false)).append(' ');
        System.out.println("after " + read(d, m, "kyouhadorumagedonnXwo", false) + " " + is);
        assertEquals("どるまげどん|X|", read(d, m, "dorumagedonnX", false));
        assertEquals("どるまげどん|X|と|", read(d, m, "dorumagedonnXto", false));
        assertEquals("the others as before", was.toString(), is.toString());
    }
}
