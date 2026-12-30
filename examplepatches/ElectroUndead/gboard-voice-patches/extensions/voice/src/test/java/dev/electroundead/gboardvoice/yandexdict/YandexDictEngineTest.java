package dev.electroundead.gboardvoice.yandexdict;

import java.io.File;
import java.util.List;
import org.junit.Assert;
import org.junit.Test;

public class YandexDictEngineTest {
    @Test
    public void loadsCleanYdicAndCompletesRussianPrefixes() throws Exception {
        File f = new File("C:\\Users\\ElectroUndead\\OpenBot\\Shared\\GboardDictTest\\yandex_max_ru.ydic");
        if (!f.isFile()) {
            return;
        }
        YandexDictEngine engine = YandexDictEngine.openFile(f);
        Assert.assertTrue(engine.getWordCount() >= 100000);

        List<String> priv = engine.lookupPrefix("прив", 5);
        Assert.assertFalse("Expected completions for прив", priv.isEmpty());
        for (String w : priv) {
            Assert.assertTrue(w.startsWith("прив"));
        }

        List<String> rab = engine.lookupPrefix("работ", 5);
        Assert.assertFalse("Expected completions for работ", rab.isEmpty());
        for (String w : rab) {
            Assert.assertTrue(w.startsWith("работ"));
        }

        // Regression: MAX_PREFIX_SCAN=2048 previously stopped inside "приб..." ("приболела", "прибыл")
        // and never reached high-frequency "привет" across 40k+ words starting with "при".
        List<String> pri = engine.lookupPrefix("при", 3);
        Assert.assertEquals(3, pri.size());
        Assert.assertEquals("Expected 'привет' as #1 for 'при', got " + pri, "привет", pri.get(0));

        List<String> pr = engine.lookupPrefix("пр", 3);
        Assert.assertEquals("Expected 'привет' as #1 for 'пр', got " + pr, "привет", pr.get(0));

        List<String> p1 = engine.lookupPrefix("п", 3);
        Assert.assertEquals(3, p1.size());
        Assert.assertTrue("Expected 'привет' in top-3 for 'п', got " + p1, p1.contains("привет"));

        // Regression: typo "приает" and unfinished typo "приае" must suggest "привет" in strip.
        List<String> typoFull = engine.lookupCorrections("приает", 3, 10000);
        Assert.assertFalse("Expected corrections for приает", typoFull.isEmpty());
        Assert.assertEquals("Expected 'привет' as #1 correction for 'приает', got " + typoFull, "привет", typoFull.get(0));
        Assert.assertEquals("привет", engine.findCorrection("приает", 13000));

        List<String> typoPartial = engine.lookupCorrections("приае", 3, 10000);
        Assert.assertFalse("Expected corrections for приае", typoPartial.isEmpty());
        Assert.assertEquals("Expected 'привет' as #1 correction for 'приае', got " + typoPartial, "привет", typoPartial.get(0));

        Assert.assertEquals("спасибо", engine.findCorrection("спасибт", 13000));
        Assert.assertEquals("привет", engine.findCorrection("привте", 13000));
        Assert.assertEquals("хорошо", engine.findCorrection("харошо", 13000));
        Assert.assertEquals("здравствуйте", engine.findCorrection("здравсвуйте", 13000));
        Assert.assertEquals("программа", engine.findCorrection("праграмма", 13000));

        // Combined strip lookup: typo with ultra-rare prefix ("малоко" -> "малокомплектные")
        // surfaces high-frequency 1-edit correction ("молоко") first, while genuine rare
        // prefix ("приаргун") still completes normally.
        List<String> maloko = engine.lookupSuggestions("малоко", 3, 10000);
        Assert.assertFalse(maloko.isEmpty());
        Assert.assertEquals("Expected 'молоко' as #1 for 'малоко', got " + maloko, "молоко", maloko.get(0));

        List<String> priargun = engine.lookupSuggestions("приаргун", 3, 10000);
        Assert.assertFalse(priargun.isEmpty());
        Assert.assertEquals("приаргунск", priargun.get(0));

        List<String> stripTypo = engine.lookupSuggestions("приает", 3, 10000);
        Assert.assertEquals("привет", stripTypo.get(0));
    }
}
