package dev.mozkey.bridge;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Test;

public class WordMakerTest {
    private static final Map<String, String> SPLITS = new HashMap<>();
    static {
        SPLITS.put("豊穣 ほうじょう", "1:2,1:3");
        SPLITS.put("釜敷 かまし", "1:2,1:1");
        SPLITS.put("大学 だいがく", "1:2,1:2");
        SPLITS.put("来年 らいねん", "1:2,1:2");
        SPLITS.put("未来 みらい", "1:1,1:2");
        SPLITS.put("豊大 とよひろ", "1:2,1:2");
        SPLITS.put("釜式 かましき", "1:2,1:2");
        SPLITS.put("東京駅前 とうきょうえきまえ", "1:2,1:3,1:2,1:2");
    }
    private static final WordMaker.Splitter SPLITTER =
        (k, r) -> SPLITS.getOrDefault(k + " " + r, "");

    private final WordMaker maker = new WordMaker();
    private long now = 1000;

    private WordMaker.Word commit(String before, String after, String... valueReading) {
        List<String[]> segs = new ArrayList<>();
        for (int i = 0; i < valueReading.length; i += 2) {
            segs.add(new String[] {valueReading[i], valueReading[i + 1]});
        }
        return maker.committed(before, next, segs, after, now += 1000);
    }

    private String next = "";  // the text after the cursor

    private WordMaker.Word see(String before) {
        return maker.observe(before, next, now += 1000);
    }

    private static void is(WordMaker.Word w, String value, String reading) {
        assertNotNull(w);
        assertEquals(value, w.value);
        assertEquals(reading, WordMaker.reading(w, SPLITTER));
    }

    @Test public void endCutThenAnotherWord() {
        assertNull(commit("", "", "豊穣", "ほうじょう"));
        is(commit("豊", "", "大", "だい"), "豊大", "ほうだい");
    }

    @Test public void spacesAfterEachCommit() {
        commit("担当は", " ", "豊穣", "ほうじょう");
        assertNull(see("担当は豊穣"));
        assertNull(see("担当は豊"));
        is(commit("担当は豊", "\u3000", "大", "だい"), "豊大", "ほうだい");
    }

    @Test public void secondWordCutToo() {
        commit("", "", "豊穣", "ほうじょう");
        is(commit("豊", "", "大学", "だいがく"), "豊大学", "ほうだいがく");
        is(see("豊大"), "豊大", "ほうだい");
        assertTrue(maker.wordGone);
        assertNull(see("豊"));
        assertTrue(maker.wordGone);
        is(commit("豊", "", "来", "らい"), "豊来", "ほうらい");
    }

    @Test public void frontCut() {
        commit("", "", "未来", "みらい");
        is(commit("来", "", "夢", "ゆめ"), "来夢", "らいゆめ");
    }

    @Test public void restOfTheSentenceIsNotTheWord() {
        commit("", "", "豊穣", "ほうじょう");
        is(commit("豊", "", "大さんが", "だいさんが", "来た", "きた"), "豊大", "ほうだい");
        assertNull(commit("豊大さんが来た", "", "ので", "ので"));
    }

    @Test public void sentenceGoesOnAfterTheWord() {
        commit("", "", "豊穣", "ほうじょう");
        commit("豊", "", "大学", "だいがく");
        see("豊大");
        assertNull(commit("豊大", "", "先生が", "せんせいが"));
    }

    @Test public void thirdCharacter() {
        commit("", "", "豊穣", "ほうじょう");
        commit("豊", "", "来年", "らいねん");
        see("豊来");
        is(commit("豊来", "", "夢", "ゆめ"), "豊来夢", "ほうらいゆめ");
    }

    @Test public void readingTriedBefore() {
        maker.tried("ここあ", now);
        commit("", "", "心臓", "しんぞう");
        WordMaker.Word w = commit("心", "", "愛", "あい");
        assertEquals("", WordMaker.reading(w, SPLITTER));  // 心臓 cannot be split here
        maker.forget();
        maker.tried("とよひろ", now);
        maker.tried("ほうだ", now);
        commit("", "", "豊穣", "ほうじょう");
        is(commit("豊", "", "大", "だい"), "豊大", "とよひろ");
    }

    @Test public void shortenedReading() {
        List<WordMaker.Part> parts = new ArrayList<>();
        parts.add(new WordMaker.Part("心", "こころ", 0, 1));
        parts.add(new WordMaker.Part("愛", "あい", 0, 1));
        List<String> tried = new ArrayList<>();
        tried.add("こころあ");  // the same reading half typed
        tried.add("ここあ");
        assertEquals("ここあ", WordMaker.reading(new WordMaker.Word("心愛", parts, tried), SPLITTER));
    }

    @Test public void committedAndDeletedWholeIsTried() {
        commit("", "", "砲台", "とよひろ");
        see("");
        commit("", "", "豊穣", "ほうじょう");
        is(commit("豊", "", "大", "だい"), "豊大", "とよひろ");
    }

    @Test public void ordinaryCorrections() {
        commit("", "", "今日は", "きょうは");
        assertNull(commit("今日", "", "会議", "かいぎ"));  // a particle mended
        maker.forget();
        commit("", "", "明日", "あした", "会議", "かいぎ");
        assertNull(commit("明日", "", "仕事", "しごと"));  // a whole segment typed again
        maker.forget();
        commit("", "", "豊穣", "ほうじょう");
        assertNull(commit("豊", "", "かな", "かな"));
        maker.forget();
        commit("", "", "豊穣", "ほうじょう");
        assertNull(commit("豊", "", "OK", "ok"));
        maker.forget();
        commit("", "", "食べる", "たべる");
        assertNull(commit("食べ", "", "物", "もの"));
    }

    @Test public void cursorElsewhereForgets() {
        commit("", "", "豊穣", "ほうじょう");
        see("まったく別の文");
        assertFalse(maker.following());
        assertNull(commit("豊", "", "大", "だい"));
    }

    @Test public void tooLate() {
        commit("", "", "豊穣", "ほうじょう");
        see("豊");
        now += 600_000;
        assertNull(commit("豊", "", "大", "だい"));
    }

    @Test public void longTextBefore() {
        String s = "";
        for (int i = 0; i < 20; i++) s += "長い文章" + i;
        String cut = s.substring(s.length() - WordMaker.WINDOW);
        commit(cut, "", "豊穣", "ほうじょう");
        String left = s + "豊";
        is(commit(left.substring(left.length() - WordMaker.WINDOW), "", "大", "だい"), "豊大", "ほうだい");
    }

    /** The cursor goes to between [before] and [after], or something is deleted there. */
    private WordMaker.Word see(String before, String after) {
        next = after;
        return see(before);
    }

    @Test public void insideASentence() {  // the user's: 釜敷きの風呂 -> 釜式の風呂
        commit("", "", "釜敷きの", "かましきの", "風呂", "ふろ");
        assertNull(see("釜敷き", "の風呂"));
        assertFalse(maker.wordGone);
        assertNull(see("釜敷", "の風呂"));
        assertNull(see("釜", "の風呂"));
        is(commit("釜", "", "式", "しき"), "釜式", "かましき");
        assertNull(see("釜式の風呂", ""));  // the cursor moves on: nothing is deleted
        assertFalse(maker.wordGone);
        assertTrue(maker.following());
    }

    @Test public void frontReplaced() {
        commit("", "", "電気釜の", "でんきがまの", "風呂", "ふろ");
        see("電気", "釜の風呂");
        see("", "釜の風呂");
        is(commit("", "", "鉄", "てつ"), "鉄釜", "");  // 電気釜 is not split here
        maker.forget();
        see("", "");
        commit("", "", "豊穣", "ほうじょう");
        see("", "穣");
        is(commit("", "", "五", "ご"), "五穣", "ごじょう");
    }

    @Test public void frontReplacedWithOkurigana() {
        commit("", "", "電気釜", "でんきがま");
        see("", "釜");
        WordMaker.Word w = commit("", "", "焚き", "たき");
        assertEquals("焚き釜", w.value);
        maker.forget();
        see("", "");
        commit("", "", "電気釜", "でんきがま");
        see("", "釜");
        assertNull(commit("", "", "彼の", "かれの"));  // not one word with what follows
    }

    @Test public void middleReplaced() {
        SPLITS.put("東京駅 とうきょうえき", "1:2,1:3,1:2");
        commit("", "", "東京駅", "とうきょうえき");
        see("東京", "駅");
        see("東", "駅");
        is(commit("東", "", "西", "ざい"), "東西駅", "とうざいえき");
    }

    @Test public void prefixOnlyRemoved() {
        commit("", "", "お茶", "おちゃ");
        see("", "茶");
        assertNull(commit("", "", "新", "しん"));
    }

    @Test public void wholeSegmentReplacedInTheMiddle() {
        commit("", "", "明日の", "あしたの", "会議", "かいぎ", "室", "しつ");
        see("明日の", "室");
        assertNull(commit("明日の", "", "応接", "おうせつ"));
    }

    @Test public void kanjiByKanji() {
        assertNull(commit("", "", "亜", "あ"));
        is(commit("亜", "", "里", "り"), "亜里", "あり");
        is(commit("亜里", "", "沙", "さ"), "亜里沙", "ありさ");
        maker.forget();
        commit("", "", "私", "わたし");
        assertNull(commit("私", "", "今", "いま"));
        maker.forget();
        commit("", " ", "亜", "あ");
        assertNull(commit("亜 ", "", "里", "り"));
        maker.forget();
        commit("", "", "亜", "あ");
        now += 600_000;
        assertNull(commit("亜", "", "里", "り"));
        maker.forget();
        assertNull(commit("", "", "亜", "あ", "里", "り"));  // one sentence
    }

    @Test public void typedAgainInPieces() {
        commit("", "", "釜敷き", "かましき");
        see("");
        assertNull(commit("", "", "釜", "かま"));
        is(commit("釜", "", "式", "しき"), "釜式", "かましき");
    }

    @Test public void typedAgainInPiecesMatches() {
        maker.tried("かましきいしのみち", now);
        commit("", "", "釜", "かま");
        is(commit("釜", "", "敷石の", "しきいしの"), "釜敷石", "かましきいし");
        maker.forget();
        commit("", "", "釜", "かま");  // nothing tried
        assertNull(commit("釜", "", "敷石", "しきいし"));
        maker.forget();
        maker.tried("あしたかいぎ", now);
        commit("", "", "明日", "あした");
        assertNull(commit("明日", "", "会議", "かいぎ"));
    }

    @Test public void okuriganaStays() {
        commit("", "", "釜敷き", "かましき");
        is(commit("釜", "", "焚き", "たき"), "釜焚き", "かまたき");
        maker.forget();
        commit("", "", "釜敷き", "かましき");
        is(commit("釜", "", "焚きの", "たきの"), "釜焚き", "かまたき");
        for (String[] s : new String[][] {{"焚いた", "たいた"}, {"焚いて", "たいて"}, {"焚く", "たく"},
                {"白い", "しろい"}, {"新しい", "あたらしい"}}) {
            maker.forget();
            commit("", "", "釜敷き", "かましき");
            assertNull(s[0], commit("釜", "", s[0], s[1]));
        }
        maker.forget();
        commit("", "", "釜敷き", "かましき");
        is(commit("釜", "", "洗い", "あらい"), "釜洗い", "かまあらい");
    }

    @Test public void textNotTypedHereIsLeftAlone() {
        see("昔の豊穣", "の話");
        see("昔の豊", "の話");
        assertNull(commit("昔の豊", "", "大", "だい"));
    }

    @Test public void longTextOnBothSides() {
        String l = "", r = "の";
        for (int i = 0; i < 30; i++) { l += "前の文" + i; r += "後の文" + i; }
        next = r.substring(0, WordMaker.WINDOW);
        commit(l.substring(l.length() - WordMaker.WINDOW), "", "釜敷き", "かましき");
        String b = l + "釜";
        is(commit(b.substring(b.length() - WordMaker.WINDOW), "", "式", "しき"), "釜式", "かましき");
    }

    private static String kana(String... s) {
        List<String[]> l = new ArrayList<>();
        for (String x : s) l.add(x.split("/", -1));
        StringBuilder b = new StringBuilder();
        for (WordMaker.Word w : WordMaker.kanaWords(l)) {
            b.append(b.length() > 0 ? ", " : "").append(w.value).append(' ')
                .append(WordMaker.reading(w, SPLITTER)).append(w.chosen ? " chosen" : "");
        }
        return b.length() == 0 ? null : b.toString();
    }

    @Test public void namesInKana() {
        assertEquals("レイペンバー れいぺんばー chosen", kana("レイペンバー/れいぺんばー/m"));
        assertEquals("レイペンバー れいぺんばー chosen", kana("レイペンバーは/れいぺんばーは/mは", "死んだ/しんだ"));
        assertEquals("れいぺんばー れいぺんばー chosen", kana("れいぺんばー/れいぺんばー/m"));
        assertEquals("reipenba- れいぺんばー chosen", kana("彼/かれ", "reipenba-/れいぺんばー/m"));
        assertEquals("レイペンバー れいぺんばー", kana("レイペンバーが/れいぺんばーが"));
        assertEquals("レイ・ペンバー れいぺんばー chosen", kana("レイ・ペンバー/れいぺんばー"));
        assertEquals("レイ・ペンバー れいぺんばー chosen", kana("レイ・/れい", "ペンバーは/ぺんばーは"));
        assertEquals("ライトヤガミ らいとやがみ chosen", kana("ライトヤガミ/らいとやがみ/m"));
    }

    @Test public void notNamesInKana() {
        assertNull(kana("れいぺんばー/れいぺんばー"));       // hiragana by itself: any sentence
        assertNull(kana("零篇バー/れいぺんばー/m"));
        assertNull(kana("思っている/おもっている/m"));
        assertNull(kana("ペンが/ぺんが"));                  // too short
        assertNull(kana("ググって/ぐぐって"));
        // Left to the dictionary, after the one merged.
        assertEquals("レイペンバー れいぺんばー chosen, テスト てすと",
            kana("テストした/てすとした", "レイペンバー/れいぺんばー/m"));
        assertNull(kana("hello/hello"));
        assertNull(kana("・・・/・・・"));
    }

    @Test public void madeByDeleting() {  // the user's: 月 + 読む, ときわ荘 -> 月読荘
        commit("", "", "月", "つき");
        commit("月", "", "読む", "よむ");
        is(see("月読"), "月読", "つきよみ");
        assertNull(commit("月読", "", "ときわ荘", "ときわそう"));
        see("月読とき", "荘");
        see("月読と", "荘");
        is(see("月読", "荘"), "月読荘", "つきよみそう");
        maker.forget();
        see("", "");
        commit("", "", "月読", "つきよみ");
        assertNull(commit("月読", "", "トキワ荘", "ときわそう"));
        WordMaker.Word w = see("月読", "荘");
        assertEquals("月読荘", w.value);
        see("月", "荘");
        assertTrue(maker.wordGone);
    }

    @Test public void deletedOutOfOneSentence() {  // the user's: 東京科学大 -> 東科大
        String[][] cuts = {{"東京科学大", "とうきょうかがくだい"},
            {"東京", "とうきょう", "科学", "かがく", "大", "だい"},
            {"東京", "とうきょう", "科学大", "かがくだい"}};
        for (String[] s : cuts) {
            for (int order = 0; order < 2; order++) {
                next = "";
                maker.forget();
                see("");
                assertNull(commit("", "", s));
                if (order == 0) {
                    next = "科学大";
                    see("東");
                    next = "大";
                    see("東科学");
                    assertEquals("東科大", see("東科").value);
                } else {
                    next = "大";
                    see("東京科");
                    next = "科大";
                    assertEquals("東科大", see("東").value);
                }
            }
        }
    }

    @Test public void quickDeletionsStepByStep() {  // each change watched, offered once at the end
        see("");
        commit("", "", "東京科学大", "とうきょうかがくだい");
        String[][] steps = {{"東京", "科学大"}, {"東", "科学大"}, {"東科", "学大"}, {"東科学", "大"}, {"東科", "大"}};
        for (String[] s : steps) maker.watch(s[0], s[1], now += 150);
        assertEquals("東科大", maker.settled().value);
        assertNull(maker.settled());
        maker.watch("東", "大", now += 150);
        maker.watch("", "", now += 150);  // all of it deleted
        assertNull(maker.settled());
    }

    @Test public void deletedOutOfTheWordMade() {  // the user's: 九紋竜 -> 公園紋竜 -> 公紋竜
        see("");
        commit("", "", "九紋竜", "くもんりゅう");
        next = "紋竜";
        see("");
        assertEquals("公園紋竜", commit("", "", "公園", "こうえん").value);
        assertEquals("公紋竜", see("公").value);
    }

    @Test public void mendingOneSentence() {
        see("");
        commit("", "", "東京の", "とうきょうの", "大学", "だいがく");
        next = "大学";
        assertNull(see("東京"));
        maker.forget();
        next = "";
        see("");
        commit("", "", "今日", "きょう", "会議", "かいぎ", "資料", "しりょう");
        next = "資料";
        assertNull(see("今日"));
        maker.forget();
        next = "";
        see("");
        commit("", "", "昨日", "きのう", "食べた", "たべた", "寿司", "すし");
        next = "寿司";
        assertNull(see("昨日食べ"));
    }

    @Test public void endThenCommitAfterDeleting() {
        commit("", "", "月", "つき");
        commit("月", "", "読む", "よむ");
        see("月読");
        assertEquals("月読荘", commit("月読", "", "荘", "そう").value);
    }

    @Test public void bothEndsDeleted() {
        commit("", "", "豊穣", "ほうじょう");
        commit("豊穣", "", "大学", "だいがく");
        is(see("豊", "大学"), "豊大学", "ほうだいがく");
        is(see("豊大", ""), "豊大", "ほうだい");
        assertTrue(maker.wordGone);
        maker.forget();
        see("", "");
        commit("", "", "豊穣", "ほうじょう");
        commit("豊穣", "", "大学", "だいがく");
        see("豊", "大学");
        is(commit("豊", "", "来", "らい"), "豊来", "ほうらい");  // typed in between after all
    }

    @Test public void deletingThatMakesNoWord() {
        commit("", "", "明日の", "あしたの");
        commit("明日の", "", "会議室", "かいぎしつ");
        assertNull(see("明日の", "室"));
        maker.forget();
        see("", "");
        commit("", "", "東京", "とうきょう", "会議室", "かいぎしつ");
        assertNull(see("東京", "室"));  // one sentence
        maker.forget();
        see("", "");
        commit("", "", "東京", "とうきょう");
        commit("東京", "", "お茶", "おちゃ");
        assertNull(see("東京", "茶"));
        maker.forget();
        see("", "");
        commit("", "", "東京", "とうきょう");
        commit("東京", "", "読む", "よむ");
        assertNull(see("東京読"));
    }

    @Test public void kanaLeftInFront() {
        commit("", "", "お豊穣", "おほうじょう");
        is(commit("お豊", "", "大", "だい"), "豊大", "ほうだい");
    }

    @Test public void okurigana() {
        assertEquals("ゆた", WordMaker.partReading(new WordMaker.Part("豊か", "ゆたか", 0, 1), SPLITTER));
        assertEquals("よみ", WordMaker.partReading(new WordMaker.Part("読む", "よむ", 0, 1), SPLITTER));
        assertEquals("はや", WordMaker.partReading(new WordMaker.Part("早く", "はやく", 0, 1), SPLITTER));
        assertEquals("ひと", WordMaker.partReading(new WordMaker.Part("一つ", "ひとつ", 0, 1), SPLITTER));
        assertNull(WordMaker.partReading(new WordMaker.Part("今日", "きょう", 0, 1), SPLITTER));
    }
}
