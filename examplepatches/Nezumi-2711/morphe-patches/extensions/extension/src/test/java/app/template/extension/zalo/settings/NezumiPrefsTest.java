package app.template.extension.zalo.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class NezumiPrefsTest {
    @Test
    public void modernUiKeyIsTheMergedOne() {
        assertEquals("modern_ui", NezumiPrefs.MODERN_UI);
    }

    @Test
    public void mergedModernUiIsOnOnlyWhenBothLegacyOptionsWereOn() {
        assertTrue(NezumiPrefs.mergeModernUi(true, true));
        assertFalse(NezumiPrefs.mergeModernUi(false, true));
        assertFalse(NezumiPrefs.mergeModernUi(true, false));
        assertFalse(NezumiPrefs.mergeModernUi(false, false));
    }
}
