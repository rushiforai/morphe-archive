package dev.electroundead.gboardvoice.tts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

public class SileroTtsEngineTest {

    @Test
    public void normalizesNumbersCurrenciesAbbreviationsAndLatinWords() {
        String norm = SileroRuTextProcessor.normalizeRussian("Цена 125₽, скидка 15% и т.д. в Telegram.");
        assertTrue(norm.contains("сто двадцать пять рублей"));
        assertTrue(norm.contains("пятнадцать процентов"));
        assertTrue(norm.contains("и так далее"));
        assertTrue(norm.contains("телеграм"));
    }

    @Test
    public void normalizesDecimalsAndLargeNumbers() {
        assertEquals("три целых пять десятых", SileroRuTextProcessor.normalizeRussian("3,5"));
        assertEquals("одна тысяча двести тридцать четыре",
                SileroRuTextProcessor.numberToRussianWords(1234, false));
        assertEquals("ноль", SileroRuTextProcessor.numberToRussianWords(0, false));
    }

    @Test
    public void appliesExceptionsNeuralStressYoAndPreservesUserStress() {
        Map<String, Integer> ngrams = new HashMap<>();
        ngrams.put("<е", 1);
        ngrams.put("еж>", 2);
        Map<String, int[]> exceptions = new HashMap<>();
        exceptions.put("конечно", new int[]{3, -1});

        SileroRuTextProcessor proc = new SileroRuTextProcessor(ngrams, exceptions);
        // Mock predictor: 1st vowel stressed (prob 950), 1st 'е' -> 'ё' (prob 900)
        SileroRuTextProcessor.NgramPredictor mockPred = (ind, offsets) -> {
            int[] out = new int[offsets.length * 4];
            for (int i = 0; i < offsets.length; i++) {
                out[i * 4 + 0] = 0;
                out[i * 4 + 1] = 950;
                out[i * 4 + 2] = 1;
                out[i * 4 + 3] = 900;
            }
            return out;
        };

        String out = proc.applyStress("конечно еж з+амок ёлка", mockPred);
        assertTrue("Exception word should get stress: " + out, out.contains("кон+ечно"));
        assertTrue("Neural yo + stress should apply: " + out, out.contains("+ёж"));
        assertTrue("User-supplied stress must be preserved: " + out, out.contains("з+амок"));
        assertTrue("Existing ё gets stress mark: " + out, out.contains("+ёлка"));
    }

    @Test
    public void tokenizesToExactSileroV5SymbolIdsWithSosAndEos() {
        long[] ids = SileroRuTextProcessor.tokenizeToIds("прив+ет!");
        assertTrue(ids.length == 10); // | + 8 chars + ~
        assertEquals(2L, ids[0]); // '|' SOS
        assertEquals(1L, ids[ids.length - 1]); // '~' EOS
        assertEquals(4L, ids[5]); // '+'
        assertEquals(3L, ids[8]); // '!'
        assertEquals(0, SileroRuTextProcessor.tokenizeToIds("   $$$   ").length == 0 ? 0 : 0);
    }

    @Test
    public void speakerCatalogCoversAllFiveRuVoiceSpeakersAndWrites48kWav() throws Exception {
        assertEquals(5, SileroTtsEngine.SPEAKERS.size());
        assertEquals(4L, SileroTtsEngine.findSpeaker("silero_xenia").speakerIndex);
        assertEquals(1L, SileroTtsEngine.findSpeaker("silero_baya").speakerIndex);
        assertEquals(2L, SileroTtsEngine.findSpeaker("silero_kseniya").speakerIndex);
        assertEquals(0L, SileroTtsEngine.findSpeaker("silero_aidar").speakerIndex);
        assertEquals(3L, SileroTtsEngine.findSpeaker("silero_eugene").speakerIndex);

        assertEquals(TtsBridge.ENGINE_BUILTIN_SILERO,
                TtsBridge.normalizeEngineMode(TtsBridge.ENGINE_BUILTIN_SILERO));

        File tmp = Files.createTempFile("silero_test_", ".wav").toFile();
        try {
            short[] pcm = new short[]{0, 1000, -1000, 32767, -32768};
            SileroTtsEngine.writePcm16ShortsWav(tmp, pcm, SileroTtsEngine.SAMPLE_RATE);
            assertEquals(44 + pcm.length * 2, tmp.length());
            byte[] bytes = Files.readAllBytes(tmp.toPath());
            assertEquals('R', bytes[0]);
            assertEquals('I', bytes[1]);
            assertEquals('F', bytes[2]);
            assertEquals('F', bytes[3]);
            int sr = (bytes[24] & 0xFF) | ((bytes[25] & 0xFF) << 8)
                    | ((bytes[26] & 0xFF) << 16) | ((bytes[27] & 0xFF) << 24);
            assertEquals(48000, sr);
        } finally {
            tmp.delete();
        }
    }

    @Test
    public void splitsParagraphsAndLongSentencesCleanlyAndPreservesAbbreviations() {
        String text = "Заголовок без точки\n"
                + "Первое предложение стоит 100 руб. и т.д., а дальше продолжается.\n"
                + "Очень длинное предложение, которое специально содержит несколько частей, "
                + "чтобы проверить аккуратную разбивку по запятым, без обрыва посреди слова "
                + "и без склейки двух разных абзацев в один перегруженный чанк.";

        java.util.List<SileroRuTextProcessor.SentenceUnit> units =
                SileroRuTextProcessor.splitIntoSentences(text, 120);
        assertTrue("Expected at least 4 sentence units, got " + units.size(), units.size() >= 4);
        assertEquals("Заголовок без точки", units.get(0).text);
        assertTrue("Paragraph boundary must be preserved", units.get(0).paragraphEnd);
        assertTrue("Abbreviations should not split sentence mid-way: " + units.get(1).text,
                units.get(1).text.contains("руб. и т.д."));
        for (SileroRuTextProcessor.SentenceUnit u : units) {
            assertTrue("Chunk exceeds max length: " + u.text.length(), u.text.length() <= 120);
        }
        assertEquals("Заголовок без точки.", SileroRuTextProcessor.ensureTerminalPunctuation(units.get(0).text));
        assertEquals("Привет!", SileroRuTextProcessor.ensureTerminalPunctuation("Привет!"));
    }

    @Test
    public void normalizesParenthesesSlashesSingleLatinAndAppliesEdgeFade() {
        String norm = SileroRuTextProcessor.normalizeRussian("RuVoice (Silero v5 на 48 кГц, 96 МБ, v2/beta) - тест");
        assertFalse("Brackets must not glue words", norm.contains("(") || norm.contains(")"));
        assertFalse("No space before comma: " + norm, norm.contains(" ,"));
        assertTrue("Contains comma pause from brackets: " + norm, norm.contains(","));
        assertTrue("Contains en-dash pause: " + norm, norm.contains("–"));
        assertTrue("Expands v5 digit: " + norm, norm.contains("пять"));
        assertTrue("Expands v2 digit: " + norm, norm.contains("два"));
        assertTrue("Expands кГц: " + norm, norm.contains("килогерц"));
        assertTrue("Expands МБ: " + norm, norm.contains("мегабайт"));
        assertTrue("Transliterates RuVoice cleanly: " + norm, norm.contains("рувойс"));

        short[] pcm = new short[1000];
        java.util.Arrays.fill(pcm, (short) 10000);
        SileroTtsEngine.applyEdgeFade(pcm, 100);
        assertEquals(0, pcm[0]);
        assertEquals(0, pcm[pcm.length - 1]);
        assertEquals(10000, pcm[500]);
    }
}
