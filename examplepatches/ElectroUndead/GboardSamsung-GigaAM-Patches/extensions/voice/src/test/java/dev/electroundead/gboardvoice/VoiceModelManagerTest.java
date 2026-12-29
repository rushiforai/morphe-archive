package dev.electroundead.gboardvoice;

import org.junit.Test;
import static org.junit.Assert.*;

public class VoiceModelManagerTest {
    @Test
    public void multilingualVariantsMapToExpectedFilesAndUrls() {
        assertEquals(VoiceModelManager.FILE_DEFAULT, VoiceModelManager.getFileName(VoiceSettings.VARIANT_DEFAULT));
        assertEquals(VoiceModelManager.FILE_10K, VoiceModelManager.getFileName(VoiceSettings.VARIANT_10K));
        assertEquals(VoiceModelManager.FILE_MULTI_V2_Q4, VoiceModelManager.getFileName(VoiceSettings.VARIANT_MULTI_V2_Q4));
        assertEquals(VoiceModelManager.FILE_MULTI_V2_Q8, VoiceModelManager.getFileName(VoiceSettings.VARIANT_MULTI_V2_Q8));

        assertTrue(VoiceModelManager.getDownloadUrl(VoiceSettings.VARIANT_MULTI_V2_Q4)
                .endsWith("/gigaam-multilingual-v2-e2e-rnnt-Q4_K_M.gguf"));
        assertTrue(VoiceModelManager.getDownloadUrl(VoiceSettings.VARIANT_MULTI_V2_Q8)
                .endsWith("/gigaam-multilingual-v2-e2e-rnnt-Q8_0.gguf"));

        assertTrue(VoiceModelManager.getMinValidBytes(VoiceSettings.VARIANT_MULTI_V2_Q4) >= 400L * 1024L * 1024L);
        assertTrue(VoiceModelManager.getMinValidBytes(VoiceSettings.VARIANT_MULTI_V2_Q8) >= 750L * 1024L * 1024L);
    }

    @Test
    public void multilingualVariantPredicateMatchesOnlyMultiV2() {
        assertFalse(VoiceSettings.isMultilingualVariant(VoiceSettings.VARIANT_DEFAULT));
        assertFalse(VoiceSettings.isMultilingualVariant(VoiceSettings.VARIANT_10K));
        assertTrue(VoiceSettings.isMultilingualVariant(VoiceSettings.VARIANT_MULTI_V2_Q4));
        assertTrue(VoiceSettings.isMultilingualVariant(VoiceSettings.VARIANT_MULTI_V2_Q8));
    }

    @Test
    public void multilingualLanguageListHasAutoAnd21Languages() {
        assertEquals(22, VoiceModelManager.MULTILINGUAL_LANGUAGES.length);
        assertEquals(VoiceSettings.GIGAAM_MULTI_LANG_AUTO, VoiceModelManager.MULTILINGUAL_LANGUAGES[0][0]);
        assertTrue(VoiceModelManager.getMultilingualLanguageLabel("auto").contains("Автоопределение"));
        assertTrue(VoiceModelManager.getMultilingualLanguageLabel("uz").contains("Oʻzbekcha"));
        assertTrue(VoiceModelManager.getMultilingualLanguageLabel("pl").contains("Polski"));
    }
}
