/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.aurora;

import org.junit.After;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class AuroraMultiLangDictionaryTest {

    @After
    public void tearDown() {
        AuroraI18n.clearForTests();
    }

    @Test
    public void supportsAtLeast55PackedAnd58TotalFullFeatureLanguages() {
        assertTrue("Expected >= 55 packed languages, got " + AuroraMultiLangDictionary.LANGUAGE_COUNT,
                AuroraMultiLangDictionary.LANGUAGE_COUNT >= 55);
        assertTrue("Expected >= 58 total full-feature languages, got " + AuroraMultiLangDictionary.TOTAL_WITH_CORE_COUNT,
                AuroraMultiLangDictionary.TOTAL_WITH_CORE_COUNT >= 58);
        assertEquals(AuroraMultiLangDictionary.LANGUAGE_COUNT,
                AuroraMultiLangDictionary.supportedPackCodes().size());
    }

    @Test
    public void traditionalChineseUsesStrictTaiwaneseTerminologyWithZeroSimplifiedLeaks() {
        assertEquals("zh-tw", AuroraMultiLangDictionary.resolvePackCode("zh-TW"));
        assertEquals("zh-tw", AuroraMultiLangDictionary.resolvePackCode("zh-Hant-TW"));
        assertEquals("zh-hk", AuroraMultiLangDictionary.resolvePackCode("zh-HK"));
        assertEquals("zh-cn", AuroraMultiLangDictionary.resolvePackCode("zh-CN"));

        String twRecall = AuroraI18n.localize("zh-TW", "Anti-Recall", "Chống thu hồi");
        String cnRecall = AuroraI18n.localize("zh-CN", "Anti-Recall", "Chống thu hồi");
        assertTrue("zh-TW Anti-Recall should use Traditional 訊息/收回: " + twRecall,
                twRecall.contains("收回") || twRecall.contains("訊息"));
        assertTrue("zh-CN Anti-Recall should use Simplified 撤回: " + cnRecall,
                cnRecall.contains("撤回"));
        assertNotEquals("zh-TW and zh-CN must stay distinct", twRecall, cnRecall);

        String twStories = AuroraI18n.localize("zh-TW", "Stories", "Tin");
        assertTrue("zh-TW Stories should be 限時動態: " + twStories, twStories.contains("限時動態"));
        String twReceipt = AuroraI18n.localize("zh-TW", "Hide Read Receipts", "Ẩn đã xem");
        assertTrue("zh-TW Read Receipts should use 已讀回條: " + twReceipt, twReceipt.contains("已讀回條"));
        assertFalse("zh-TW must never contain Simplified 执", twReceipt.contains("执"));
    }

    @Test
    public void majorGlobalLanguagesTranslateFeatureTitlesCleanly() {
        assertNotEquals("Hide Ads", AuroraI18n.localize("ja", "Hide Ads", "Ẩn quảng cáo"));
        assertNotEquals("Hide Ads", AuroraI18n.localize("ko", "Hide Ads", "Ẩn quảng cáo"));
        assertNotEquals("Hide Ads", AuroraI18n.localize("ar", "Hide Ads", "Ẩn quảng cáo"));
        assertNotEquals("Hide Ads", AuroraI18n.localize("ru", "Hide Ads", "Ẩn quảng cáo"));
        assertNotEquals("Hide Ads", AuroraI18n.localize("es", "Hide Ads", "Ẩn quảng cáo"));
        assertNotEquals("Hide Ads", AuroraI18n.localize("de", "Hide Ads", "Ẩn quảng cáo"));
        assertNotEquals("Hide Ads", AuroraI18n.localize("fr", "Hide Ads", "Ẩn quảng cáo"));
        assertNotEquals("Hide Ads", AuroraI18n.localize("pt-BR", "Hide Ads", "Ẩn quảng cáo"));
        assertNotEquals("Hide Ads", AuroraI18n.localize("id", "Hide Ads", "Ẩn quảng cáo"));
        assertNotEquals("Hide Ads", AuroraI18n.localize("th", "Hide Ads", "Ẩn quảng cáo"));
        assertNotEquals("Hide Ads", AuroraI18n.localize("hi", "Hide Ads", "Ẩn quảng cáo"));
        assertEquals("Ẩn quảng cáo", AuroraI18n.localize("vi", "Hide Ads", "Ẩn quảng cáo"));
        assertEquals("Hide Ads", AuroraI18n.localize("en", "Hide Ads", "Ẩn quảng cáo"));
    }

    @Test
    public void dualLanguageSubtitleAndCrossLanguageSearchAndBiDiWork() {
        AuroraI18n.setDualLanguageEnabled(true);
        String dual = AuroraI18n.localize("zh-TW", "Hide Ads", "Ẩn quảng cáo");
        assertTrue("Dual-language output must contain localized + English: " + dual,
                dual.contains("隱藏廣告") && dual.contains("Hide Ads"));

        AuroraI18n.setDualLanguageEnabled(false);
        assertTrue(AuroraI18n.matchesCrossLanguage("ghost", "隱身模式", "Ghost Mode", "Chế độ ẩn danh", "ghost_mode"));
        assertTrue(AuroraI18n.matchesCrossLanguage("an danh", "隱身模式", "Ghost Mode", "Chế độ ẩn danh", "ghost_mode"));
        assertTrue(AuroraI18n.matchesCrossLanguage("隱身", "隱身模式", "Ghost Mode", "Chế độ ẩn danh", "ghost_mode"));
        assertFalse(AuroraI18n.matchesCrossLanguage("watermark", "隱身模式", "Ghost Mode", "Chế độ ẩn danh", "ghost_mode"));

        String iso = AuroraTextSafety.isolateBiDi("v1.154.0");
        assertTrue(iso.startsWith("\u2066") && iso.endsWith("\u2069"));
    }

    @Test
    public void hubLabelsAreWhollyTranslatedOrWhollyEnglish() {
        for (String row : AuroraHubStrings.ROWS) {
            assertEquals(row, AuroraHubStrings.KEYS.length + 1, row.split("\\|").length);
        }
        assertEquals("تفعيل الكل", AuroraI18n.localize("ar", "Enable all", "Bật tất cả"));
        assertEquals("Hide Ads zyzzyva", AuroraI18n.localize("ar", "Hide Ads zyzzyva", "x"));
    }
}

