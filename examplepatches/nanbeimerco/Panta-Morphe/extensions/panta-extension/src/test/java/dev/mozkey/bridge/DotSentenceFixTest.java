package dev.mozkey.bridge;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import dev.mozkey.bridge.meltype.CompositionDetector;
import dev.mozkey.bridge.meltype.DictionaryLoader;
import dev.mozkey.bridge.meltype.LanguageMemory;
import dev.mozkey.bridge.meltype.ReadingLattice;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.List;
import org.junit.BeforeClass;
import org.junit.Test;

/** Prevents a Japanese sentence before '。' from turning into an English domain/filename. */
public class DotSentenceFixTest {
    private static CompositionDetector detector;

    @BeforeClass public static void load() throws Exception {
        try (InputStream in = new FileInputStream("../../patches/src/main/resources/panta/meltype/meltype_dict.zip")) {
            detector = new CompositionDetector(DictionaryLoader.fromZipStream(in));
        }
    }

    private static String read(String raw, boolean isFinal, Boolean precedingEnglish) {
        StringBuilder b = new StringBuilder();
        for (ReadingLattice.CompositionSegment s : detector.segmentForBridge(
                new LanguageMemory.View(new LanguageMemory(null), null),
                raw, isFinal, precedingEnglish, null, false, false, false, false)) {
            b.append(s.isEnglish ? "[" + s.raw + "]" : s.kana + s.pending);
        }
        return b.toString();
    }

    private static String read(String raw) {
        return read(raw, false, null);
    }

    private static void assertNotSwallowed(String raw, Boolean precedingEnglish) {
        List<ReadingLattice.CompositionSegment> segs = detector.segmentForBridge(
            new LanguageMemory.View(new LanguageMemory(null), null),
            raw, false, precedingEnglish, null, false, false, false, false);
        String out = read(raw, false, precedingEnglish);
        for (ReadingLattice.CompositionSegment s : segs) {
            assertFalse("Swallowed sentence across dot for " + raw + " (pe=" + precedingEnglish + "): " + out,
                s.isEnglish && s.raw.matches(".*[a-z]\\..*"));
        }
    }

    @Test public void phoneBugGoHoukokuGebni() {
        assertEquals("ごほうこくありがとうございます。げb", read("gohoukokuarigatougozaimasu.geb"));
        assertEquals("ごほうこくありがとうございます。[gebn]", read("gohoukokuarigatougozaimasu.gebn"));
        assertEquals("ごほうこくありがとうございます。[geb]に", read("gohoukokuarigatougozaimasu.gebni"));
    }

    @Test public void longJapaneseSentenceWithRealExtension() {
        for (String ext : new String[] {"org", "txt", "apk", "jp"}) {
            String raw = "gohoukokuarigatougozaimasu." + ext;
            assertNotSwallowed(raw, null);
            assertNotSwallowed(raw, Boolean.TRUE);
        }
    }

    @Test public void twoSentencesWithoutTypo() {
        for (String s : new String[] {
            "desu.a", "desu.o", "desu.as", "arigatou.a", "arigatou.ap",
            "shimasita.a", "shimasita.ru", "desu.ko", "desu.so", "desu.ma",
            "tanosikatta.netto"
        }) {
            assertNotSwallowed(s, null);
        }
        assertEquals("たのしかった[.net]と", read("tanosikatta.netto"));
    }

    @Test public void shortSentenceWithNextSentenceTypo() {
        for (String s : new String[] {
            "desu.gebn", "arigatou.gebn", "houkoku.gebn", "kakunin.kkn",
            "ryoukai.tsb", "shuseishimasita.kkn",
            "soudayo.ekg", "soudano.ekg", "soukana.ekg", "soudakedo.ekg"
        }) {
            assertNotSwallowed(s, null);
        }
    }

    @Test public void multiDotAcrossSentences() {
        assertEquals("です。げんいんはとくていできました。[txt]", read("desu.genninnhatokuteidekimasita.txt"));
    }

    @Test public void realDomainsAndFilenamesPreserved() {
        for (String s : new String[] {
            "hatena.ne.jp", "rakuten.co.jp", "qiita.com", "panta.apk",
            "shashin.jpg", "houkoku.pdf", "kakeibo.xlsx", "houkoku.docx",
            "settei.json", "kakunin.log", "seigyo.rs", "nikki.md",
            "libfoo.a", "libfoo.so", "main.o", "main.go", "java.io",
            "hatena.ne.jp/entry", "houkoku.tar.gz",
            "youtu.be", "tanaka.me", "jimaku.srt", "kyouka.ipynb", "zenn.dev"
        }) {
            assertEquals("[" + s + "]", read(s));
        }
        assertEquals("[zenn.dev]", read("zenn.dev", true, null));
        assertEquals("[koushin.zip]", read("koushin.zip", true, null));
    }

    @Test public void particlesAfterDomainsAndFilenames() {
        assertEquals("[panta.apk]を", read("panta.apkwo"));
        assertEquals("[houkoku.pdf]を", read("houkoku.pdfwo"));
        assertEquals("[shashin.jpg]を", read("shashin.jpgwo"));
        assertEquals("[hatena.ne.jp]に", read("hatena.ne.jpni"));
        assertEquals("[qiita.com]で", read("qiita.comde"));
        assertEquals("[song.mp3]をきく", read("song.mp3wokiku"));
    }
}
