package dev.mozkey.bridge;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Map;
import java.util.function.Function;
import org.junit.Test;

public class WordPlaceTest {
    private static final Function<String, String> KANA = Map.of("dorumagedonn", "どるまげどん",
        "kyouhai", "きょうはい", "yo", "よ", "hyoutenkan", "ひょうてんかん")::get;

    @Test public void japaneseUpToACapital() {
        assertArrayEquals(new String[] {"どるまげどん", "X"}, WordPlace.head("dorumagedonnX", KANA));
        assertArrayEquals(new String[] {"きょうはい", "OS"}, WordPlace.head("kyouhaiOS", KANA));
        for (String s : new String[] {"iOS", "eSIM", "dorumagedonn", "Rose", "iPhone", "X", "", "yoX", "どX"}) {
            assertNull(s, WordPlace.head(s, KANA));
        }
    }

    @Test public void readingOfASegment() {
        assertEquals("ひょうてんかん", WordPlace.reading("ひょうてんかん", KANA));
        assertEquals("ひょうてんかん", WordPlace.reading("hyoutenkan", KANA));
        assertEquals("どるまげどんX", WordPlace.reading("dorumagedonnX", KANA));
        assertEquals("どるまげどんX", WordPlace.reading("どるまげどんX", KANA));
        assertEquals("どるまげどん", WordPlace.kana("どるまげどんX"));
        assertEquals("", WordPlace.reading("Rose", KANA));
        assertEquals("", WordPlace.reading("3じ", KANA));
        assertEquals("", WordPlace.reading("", KANA));
    }

    /** The fields open without the particle the grammar tells, and without letters at the end. */
    @Test public void whatTheFieldsBeginWith() {
        // value, reading, what the engine tells (null: it does not know the word), the fields
        String[][] all = {{"木漏れ日コーヒー", "こもれびこーひー", null, "木漏れ日コーヒー", "こもれびこーひー"},
            {"九紋竜を", "くもんりゅうを", null, "九紋竜", "くもんりゅう"},
            {"九紋竜からは", "くもんりゅうからは", null, "九紋竜", "くもんりゅう"},
            {"木の", "きの", null, "木の", "きの"}, {"食べに", "たべに", null, "食べに", "たべに"},
            {"ドルマゲドンX", "どるまげどんX", null, "ドルマゲドン", "どるまげどん"},
            {"九紋竜", "", null, "九紋竜", ""},
            {"木を", "きを", "を", "木", "き"}, {"木の", "きの", "の", "木", "き"},
            {"祭りを", "まつりを", "を", "祭り", "まつり"}, {"さくらを", "さくらを", "を", "さくら", "さくら"},
            {"又は", "または", "", "又は", "または"}, {"我が", "わが", "", "我が", "わが"},
            {"食べに", "たべに", "", "食べに", "たべに"}, {"手伝って", "てつだって", "", "手伝って", "てつだって"},
            {"木", "きを", "を", "木", "きを"}};
        for (String[] a : all) {
            String p = WordPlace.particle(a[0], a[1], a[2]);
            assertArrayEquals(a[0], new String[] {a[3], a[4]}, WordPlace.start(a[0], a[1], p));
        }
    }

    /** [value] read [full], ending with [grammar] as the engine has it, is registered as [word]. */
    private static void place(String value, String full, String grammar, String reading, String word,
            String spec) {
        String p = WordPlace.particle(value, full, grammar);
        assertEquals(spec, WordPlace.spec(value, full, p, reading, word).replace('\n', '|').replace('\t', ':'));
    }

    @Test public void theRestStays() {
        place("票転換", "ひょうてんかん", "", "ひょうてんかん", "標点間", "K:ひょうてんかん:標点間");
        place("票転換を", "ひょうてんかんを", "を", "ひょうてんかん", "標点間", "K:ひょうてんかん:標点間|K:を:を");
        place("お票転換", "おひょうてんかん", "", "ひょうてんかん", "標点間", "K:お:お|K:ひょうてんかん:標点間");
        place("票転換方法", "ひょうてんかんほうほう", "", "ひょうてんかん", "標点間", "K:ひょうてんかん:標点間|A:ほうほう");
        place("dorumagedonnX", "どるまげどんX", null, "どるまげどん", "ドルマゲドン", "K:どるまげどん:ドルマゲドン|K:X:X");
        place("木の", "きの", "の", "き", "樹", "K:き:樹|K:の:の");
    }

    /** A particle that was not in the fields stays, whatever the reading was corrected to. */
    @Test public void theReadingCorrected() {
        place("標点間を", "ひょうてんあいだを", null, "ひょうてんかん", "標点間", "K:ひょうてんかん:標点間|K:を:を");
        place("九紋竜を", "くもんりゅうを", null, "こうもんりゅう", "公紋竜", "K:こうもんりゅう:公紋竜|K:を:を");
        place("木を", "きを", "を", "きみ", "木実", "K:きみ:木実|K:を:を");
        place("木の", "きの", "の", "きみ", "木実", "K:きみ:木実|K:の:の");
        place("祭りを", "まつりを", "を", "さいれい", "祭礼", "K:さいれい:祭礼|K:を:を");
        place("木に", "きに", "に", "くに", "国", "K:くに:国|K:に:に");
        place("ドルマX", "どるまX", null, "どらま", "ドラマ", "K:どらま:ドラマ|K:X:X");
        place("Rose", "", null, "ろーず", "薔薇", "K:ろーず:薔薇");
    }

    /** Typed into both fields, or part of the reading typed: it is of the word. */
    @Test public void theParticleOfTheWord() {
        place("標点間を", "ひょうてんあいだを", null, "ひょうてんかんを", "標点間を", "K:ひょうてんかんを:標点間を");
        place("木の", "きの", "の", "きのこ", "茸", "K:きのこ:茸");
        place("木の", "きの", "の", "きの", "紀乃", "K:きの:紀乃");
        place("青空の", "あおぞらの", "の", "あおぞらの", "青空乃", "K:あおぞらの:青空乃");
        // It stood in the fields, and was corrected with the rest.
        place("食べに", "たべに", "", "たべもの", "食べ物", "K:たべもの:食べ物");
        place("又は", "または", "", "またした", "股下", "K:またした:股下");
    }

    /** What the sentence loses is shown before it is registered. */
    @Test public void whatIsLostIsShown() {
        assertEquals(true, WordPlace.loses("働きを", "はたらきを", "作業"));
        assertEquals(true, WordPlace.loses("木の", "きの", "紀乃"));
        assertEquals(false, WordPlace.loses("働きを", "はたらきを", "作業を"));
        assertEquals(false, WordPlace.loses("木漏れ日", "こもれび", "珈琲"));
    }
}
