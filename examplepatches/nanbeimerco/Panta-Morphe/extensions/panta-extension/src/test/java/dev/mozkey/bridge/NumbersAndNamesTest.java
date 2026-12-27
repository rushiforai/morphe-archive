package dev.mozkey.bridge;

import static org.junit.Assert.assertEquals;

import dev.mozkey.bridge.meltype.CompositionDetector;
import dev.mozkey.bridge.meltype.DictionaryLoader;
import dev.mozkey.bridge.meltype.LanguageMemory;
import dev.mozkey.bridge.meltype.ReadingLattice;
import java.io.FileInputStream;
import java.io.InputStream;
import org.junit.BeforeClass;
import org.junit.Test;

/** A dot before digits, and extensions with a digit in them. */
public class NumbersAndNamesTest {
    private static CompositionDetector detector;

    @BeforeClass public static void load() throws Exception {
        try (InputStream in = new FileInputStream("../../patches/src/main/resources/panta/meltype/meltype_dict.zip")) {
            detector = new CompositionDetector(DictionaryLoader.fromZipStream(in));
        }
    }

    /** English between brackets, Japanese as kana. */
    private static String read(String raw) {
        StringBuilder b = new StringBuilder();
        for (ReadingLattice.CompositionSegment s : detector.segmentForBridge(
                new LanguageMemory.View(new LanguageMemory(null), null), raw, false, null, null, false, false, false, false)) {
            b.append(s.isEnglish ? "[" + s.raw + "]" : s.kana + s.pending);
        }
        return b.toString();
    }

    @Test public void aNumberAfterADotIsNoName() {
        assertEquals("。10いこうでは", read(".10ikoudeha"));
        assertEquals("。5いじょう", read(".5ijou"));
        for (String s : new String[] {".5in", ".5min", ".5px", ".3gp", ".mp3", ".gitignore"}) assertEquals("[" + s + "]", read(s));
    }

    @Test public void aParticleAfterAnExtension() {
        assertEquals("[song.mp3]をきく", read("song.mp3wokiku"));
        assertEquals("[song.mp4]にする", read("song.mp4nisuru"));
        assertEquals("[file.7z]をかいとう", read("file.7zwokaitou"));
        assertEquals("[archive.tar.bz2]をあける", read("archive.tar.bz2woakeru"));
        for (String s : new String[] {"song.mp3", "archive.7z", "movie.m4a", "clip.h264", "video.3gp", "x.mp3player"}) {
            assertEquals("[" + s + "]", read(s));
        }
        assertEquals("[readme.md]をよむ", read("readme.mdwoyomu"));
    }
}
