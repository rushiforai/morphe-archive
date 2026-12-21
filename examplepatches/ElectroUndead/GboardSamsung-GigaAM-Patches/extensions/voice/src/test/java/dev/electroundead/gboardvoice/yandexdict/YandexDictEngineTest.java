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
    }
}
