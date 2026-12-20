package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;
import dev.abotmaker.ramblerenhancements.RamblerSherpaAsrEngine.TimedTranscript;
import dev.abotmaker.ramblerenhancements.RamblerSherpaAsrEngine.TimedWord;
import java.util.*;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
public final class RamblerBilingualFusionEngineTest {
    private static final Set<String> TEST_EN = Set.of(
            "a", "i", "if", "in", "is", "it", "at", "to", "on", "of", "the", "are", "not", "so", "for", "now",
            "speak", "english", "what", "happens", "testing", "offline", "mode", "right", "office", "meeting", "final",
            "file", "email", "mixed", "mix", "keyboard", "things", "coming", "format", "accuracy", "drop", "actually",
            "fast", "into", "automotive", "booster", "pic", "near", "can", "put", "ban", "label", "high", "shop", "keep",
            "dictation");

    private static final Set<String> TEST_BN = Set.of(
            "এখন", "পুরোটা", "বাংলায়", "বলতেছি", "দেখি", "বাংলা", "বুঝে", "নাকি", "সব", "কিছু", "সবকিছু", "বুঝলে", "তো",
            "ভালোই", "হয়", "ভাষা", "বলতে", "মোটামুটি", "বুঝতে", "পারে", "কিন্তু", "আরও", "বাড়াতে", "হবে", "অনেক",
            "মিস", "করতেছে", "আরে", "ভাই", "আমি", "দ্রুত", "কথা", "বলি", "যদি", "ঠিকমতো", "না", "ধরে", "তাহলে",
            "কোনো", "কাজই", "সেটা", "ইংলিশ", "মিশাই", "কাজ", "আজকে", "এ", "নতুন", "প্রজেক্ট", "নিয়ে", "আছে",
            "টা", "করে", "দিও", "চলে", "আসতেছে", "আর", "বললে", "ড্রপ", "অ্যাকিউরেসি");

    private static final Map<String, String> TEST_G2P = Map.ofEntries(
            Map.entry("offline", "অফলাইন"),
            Map.entry("mode", "মোড"),
            Map.entry("office", "অফিস"),
            Map.entry("meeting", "মিটিং"),
            Map.entry("final", "ফাইনাল"),
            Map.entry("file", "ফাইল"),
            Map.entry("email", "ইমেইল"),
            Map.entry("keyboard", "কিবোর্ড"),
            Map.entry("mix", "মিক্স"),
            Map.entry("mixed", "মিক্সড"),
            Map.entry("english", "ইংলিশ"),
            Map.entry("dictation", "ডিকটেশন"),
            Map.entry("accuracy", "অ্যাকিউরেসি"),
            Map.entry("actually", "অ্যাকচুয়ালি"),
            Map.entry("fast", "ফাস্ট"),
            Map.entry("drop", "ড্রপ"),
            Map.entry("automotive", "অটোমোটিভ"),
            Map.entry("booster", "বুস্টার"),
            Map.entry("into", "ইন্টু"),
            Map.entry("label", "লেবেল"),
            Map.entry("format", "ফরম্যাট"));

    private static final RamblerBilingualFusionEngine.Lexicon LEX = new RamblerBilingualFusionEngine.Lexicon() {
        @Override public boolean isEnglishWord(String lower) { return TEST_EN.contains(lower); }
        @Override public boolean isBanglaWord(String bnWord) { return TEST_BN.contains(bnWord); }
        @Override public String englishToPhoneticBangla(String lower) { return TEST_G2P.get(lower); }
    };

    private static TimedTranscript tt(TimedWord... words) {
        StringBuilder sb = new StringBuilder();
        for (TimedWord w : words) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(w.text);
        }
        return new TimedTranscript(sb.toString(), Arrays.asList(words));
    }

    private static TimedWord tw(String t, float s, float e) { return new TimedWord(t, s, e); }

    @After public void tearDown() {
        GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
    }

    @Test public void groupTokensToWordsHandlesSentencePieceAndSpaceBoundaries() {
        String[] spTokens = {"\u2581এখন", "\u2581পুরো", "টা", "\u2581বাংলায়"};
        float[] spTs = {0.10f, 0.45f, 0.62f, 0.80f};
        List<TimedWord> spWords = RamblerSherpaAsrEngine.groupTokensToWords(spTokens, spTs, 1.0f);
        assertEquals(3, spWords.size());
        assertEquals("এখন", spWords.get(0).text);
        assertEquals(1.10f, spWords.get(0).startSec, 0.001f);
        assertEquals("পুরোটা", spWords.get(1).text);
        assertEquals(1.45f, spWords.get(1).startSec, 0.001f);
        assertEquals(1.62f, spWords.get(1).endSec, 0.001f);
        assertEquals("বাংলায়", spWords.get(2).text);

        String[] spaceTokens = {" If", " I", " speak", " En", "glish", "?"};
        float[] enTs = {0.0f, 0.2f, 0.35f, 0.6f, 0.72f, 0.9f};
        List<TimedWord> enWords = RamblerSherpaAsrEngine.groupTokensToWords(spaceTokens, enTs, 0.0f);
        assertEquals(4, enWords.size());
        assertEquals("If", enWords.get(0).text);
        assertEquals("English?", enWords.get(3).text);
        assertEquals(0.6f, enWords.get(3).startSec, 0.001f);
        assertEquals(0.9f, enWords.get(3).endSec, 0.001f);
    }

    @Test public void dualPayloadRoundTripsLosslessly() {
        TimedTranscript bn = tt(tw("আজকে", 0.1f, 0.4f), tw("অফিসে", 0.45f, 0.8f));
        TimedTranscript en = tt(tw("office", 0.44f, 0.78f));
        String wire = RamblerBilingualFusionEngine.serializeDualPayload(bn, en);
        assertTrue(wire.startsWith(RamblerBilingualFusionEngine.DUAL_PAYLOAD_PREFIX));
        RamblerBilingualFusionEngine.TimedPair parsed = RamblerBilingualFusionEngine.parseDualPayload(wire);
        assertNotNull(parsed);
        assertEquals("আজকে অফিসে", parsed.bn.text);
        assertEquals(2, parsed.bn.words.size());
        assertEquals("office", parsed.en.words.get(0).text);
        assertEquals(0.44f, parsed.en.words.get(0).startSec, 0.002f);
        assertNull(RamblerBilingualFusionEngine.parseDualPayload("plain transcript"));
    }

    @Test public void pureFastBanglaProducesZeroEnglishLeaksInBothModes() {
        TimedTranscript bn4 = tt(
                tw("বাংলা", 0.1f, 0.4f), tw("ভাষা", 0.45f, 0.7f), tw("বলতে", 0.75f, 1.0f),
                tw("মোটামুটি", 1.05f, 1.4f), tw("বুঝতে", 1.45f, 1.7f), tw("পারে", 1.75f, 2.0f),
                tw("কিন্তু", 2.05f, 2.3f), tw("অ্যাকিউরেসি", 2.35f, 2.8f), tw("আরও", 2.85f, 3.1f),
                tw("বাড়াতে", 3.15f, 3.5f), tw("হবে", 3.55f, 3.8f));
        TimedTranscript en4 = tt(
                tw("Banglabashaabolt", 0.1f, 0.9f), tw("automotive", 1.0f, 1.35f), tw("booster", 1.4f, 1.7f),
                tw("pic", 1.75f, 1.95f), tw("into", 2.05f, 2.25f), tw("accuracy", 2.35f, 2.8f),
                tw("Abataoe", 2.85f, 3.4f), tw("Onkichi", 3.45f, 3.8f));

        String fusedBn = RamblerBilingualFusionEngine.fuse(bn4, en4, false, LEX);
        assertEquals(bn4.text, fusedBn);
        assertFalse(fusedBn.contains("into"));
        assertFalse(fusedBn.contains("automotive"));
        assertFalse(fusedBn.contains("booster"));

        String fusedMixNoInto = RamblerBilingualFusionEngine.fuse(bn4, en4, true, LEX);
        assertTrue(fusedMixNoInto.contains("accuracy"));
        assertFalse(fusedMixNoInto.contains("into"));
        assertFalse(fusedMixNoInto.contains("automotive"));
        assertFalse(fusedMixNoInto.contains("booster"));
        assertFalse(fusedMixNoInto.contains("pic"));
    }

    @Test public void mixModeProducesTrueMixedBanglaAndEnglishWithoutGibberish() {
        TimedTranscript bn2 = tt(
                tw("আজকে", 0.0f, 0.3f), tw("অফিসে", 0.35f, 0.68f), tw("নতুন", 0.72f, 0.98f),
                tw("প্রজেক্ট", 1.02f, 1.35f), tw("নিয়ে", 1.4f, 1.65f), tw("মিরিং", 1.7f, 2.0f),
                tw("আছে", 2.05f, 2.3f), tw("ফাইনাল", 2.35f, 2.65f), tw("ফাইল", 2.7f, 2.95f),
                tw("টা", 3.0f, 3.15f), tw("ইমেইল", 3.2f, 3.55f), tw("করে", 3.6f, 3.78f), tw("দিও", 3.82f, 4.0f));
        TimedTranscript en2 = tt(
                tw("At", 0.0f, 0.14f), tw("the", 0.15f, 0.30f), tw("office", 0.36f, 0.67f), tw("in", 0.70f, 0.85f),
                tw("Non", 0.88f, 1.05f), tw("proroject", 1.06f, 1.36f), tw("near", 1.4f, 1.65f),
                tw("meeting", 1.70f, 2.0f), tw("at,", 2.05f, 2.28f),
                tw("final", 2.35f, 2.65f), tw("file", 2.70f, 2.95f), tw("to", 3.0f, 3.15f),
                tw("email", 3.20f, 3.55f), tw("cordo", 3.60f, 4.0f));
        String out2 = RamblerBilingualFusionEngine.fuse(bn2, en2, true, LEX);
        assertFalse(out2.contains("At the"));
        assertTrue(out2.contains("আজকে"));
        assertTrue(out2.contains("office"));
        assertTrue(out2.contains("meeting"));
        assertTrue(out2.contains("final file"));
        assertTrue(out2.contains("টা"));
        assertTrue(out2.contains("email"));
        assertTrue(out2.contains("করে দিও"));

        TimedTranscript bn5 = tt(
                tw("সুই", 0.0f, 0.25f), tw("মিক্স", 0.26f, 0.5f), tw("কি", 0.52f, 0.7f), tw("বোর্ড", 0.71f, 0.95f),
                tw("ফিঙ্গা", 0.98f, 1.25f), tw("নর্থ", 1.28f, 1.5f), tw("খামিং", 1.52f, 1.78f),
                tw("মিক্সড", 1.8f, 2.1f), tw("ফরম্যাট", 2.12f, 2.45f),
                tw("সবকিছু", 2.55f, 2.9f), tw("বাংলা", 2.95f, 3.25f), tw("চলে", 3.3f, 3.55f), tw("আসতেছে", 3.6f, 3.95f));
        TimedTranscript en5 = tt(
                tw("So", 0.0f, 0.15f), tw("in", 0.16f, 0.28f), tw("mixed", 0.30f, 0.52f), tw("keyboard,", 0.54f, 0.95f),
                tw("things", 0.98f, 1.22f), tw("are", 1.24f, 1.38f), tw("not", 1.40f, 1.54f), tw("coming", 1.56f, 1.78f),
                tw("in", 1.80f, 1.92f), tw("mixed", 1.94f, 2.15f), tw("format,", 2.18f, 2.46f),
                tw("shhop", 2.58f, 3.0f), tw("Kyuanajit", 3.05f, 3.85f));
        String out5 = RamblerBilingualFusionEngine.fuse(bn5, en5, true, LEX);
        assertTrue(out5.startsWith("So in mixed keyboard"));
        assertTrue(out5.contains("things are not coming in mixed format"));
        assertTrue(out5.contains("সবকিছু বাংলা চলে আসতেছে"));
        assertFalse(out5.contains("shhop"));
        assertFalse(out5.contains("Kyuanajit"));
    }

    @Test public void fastEnglishAndGarbledLoanwordRescueWorkAcrossModes() {
        TimedTranscript bnEn = tt(
                tw("এফ", 0.0f, 0.2f), tw("আই", 0.22f, 0.38f), tw("স্পিক", 0.4f, 0.7f),
                tw("ইংলিশ", 0.72f, 1.1f), tw("নাও", 1.12f, 1.4f));
        TimedTranscript enEn = tt(
                tw("If", 0.0f, 0.2f), tw("I", 0.22f, 0.36f), tw("speak", 0.38f, 0.7f),
                tw("English", 0.72f, 1.1f), tw("now", 1.12f, 1.4f));
        assertEquals("If I speak English now", RamblerBilingualFusionEngine.fuse(bnEn, enEn, true, LEX));
        String bnModeEn = RamblerBilingualFusionEngine.fuse(bnEn, enEn, false, LEX);
        assertEquals("If I speak English now", bnModeEn);
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "bengali_bangladesh");
        String phonetic = GboardRamblerScriptFix.processVoice(null, bnModeEn);
        assertTrue("Expected phonetic Bangla output, got: " + phonetic, phonetic.matches(".*[\\u0980-\\u09FF]+.*"));

        // Single/pair garbled loanword rescue in All-Bangla (k=1): "অফলাই মুড" -> "offline mode" -> "অফলাইন মোড".
        TimedTranscript bnGarbled = tt(tw("আমি", 0.0f, 0.3f), tw("অফলাই", 0.35f, 0.7f), tw("মুড", 0.72f, 1.0f), tw("বলছি", 1.05f, 1.4f));
        TimedTranscript enClean = tt(tw("Imi", 0.0f, 0.3f), tw("offline", 0.35f, 0.7f), tw("mode", 0.72f, 1.0f), tw("bolsi", 1.05f, 1.4f));
        assertEquals("আমি offline mode বলছি", RamblerBilingualFusionEngine.fuse(bnGarbled, enClean, false, LEX));
    }

    @Test public void whisperNormalizeSupportsMultiLanguageCommaAllowlist() {
        assertEquals("bn,en", RamblerHexWhisperEngine.normalizeWhisperLanguage("bn,en"));
        assertEquals("bn,en", RamblerHexWhisperEngine.normalizeWhisperLanguage("bn, invalid, en"));
        assertEquals("bn,en,hi", RamblerHexWhisperEngine.normalizeWhisperLanguage("bn, en, hi, fr"));
        assertEquals("en", RamblerHexWhisperEngine.normalizeWhisperLanguage("en, en"));
        assertEquals("auto", RamblerHexWhisperEngine.normalizeWhisperLanguage("auto"));
        assertEquals("auto", RamblerHexWhisperEngine.normalizeWhisperLanguage("invalid, bogus"));
    }
}
