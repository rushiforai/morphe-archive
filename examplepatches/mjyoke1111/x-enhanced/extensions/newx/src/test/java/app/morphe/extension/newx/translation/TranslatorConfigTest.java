package app.morphe.extension.newx.translation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.junit.Test;

public final class TranslatorConfigTest {
    @Test
    public void sameLanguageHandlesRegionalVariantsAndChineseScripts() {
        assertTrue(TranslatorConfig.sameTranslationLanguage("en", "en-AU"));
        assertTrue(TranslatorConfig.sameTranslationLanguage("pt", "pt-BR"));
        assertTrue(TranslatorConfig.sameTranslationLanguage("zh-CN", "zh-Hans"));
        assertTrue(TranslatorConfig.sameTranslationLanguage("zh-TW", "zh-HK"));
        assertFalse(TranslatorConfig.sameTranslationLanguage("zh-CN", "zh-TW"));
        assertFalse(TranslatorConfig.sameTranslationLanguage("zh-Hans", "zh-Hant"));
        assertFalse(TranslatorConfig.sameTranslationLanguage("zh", "zh-TW"));
        assertTrue(TranslatorConfig.sameTranslationLanguage("zh", "zh-CN"));
        assertTrue(TranslatorConfig.sameTranslationLanguage("zh", "zh"));
        assertFalse(TranslatorConfig.sameTranslationLanguage("en", "fr"));
        assertFalse(TranslatorConfig.sameTranslationLanguage(null, "en"));
    }

    @Test
    public void legacyAndroidIso639CodesCanonicalizeCleanly() {
        assertEquals("id", TranslatorConfig.primaryLanguage("in"));
        assertEquals("id", TranslatorConfig.primaryLanguage("in-ID"));
        assertEquals("he", TranslatorConfig.primaryLanguage("iw"));
        assertEquals("he", TranslatorConfig.primaryLanguage("iw-IL"));
        assertEquals("yi", TranslatorConfig.primaryLanguage("ji"));

        assertEquals("id", TranslatorConfig.normalizeLanguage("in"));
        assertEquals("id-ID", TranslatorConfig.normalizeLanguage("in_ID"));
        assertEquals("he", TranslatorConfig.normalizeLanguage("iw"));
        assertEquals("yi", TranslatorConfig.normalizeLanguage("ji"));

        assertTrue(TranslatorConfig.sameTranslationLanguage("in", "id"));
        assertTrue(TranslatorConfig.sameTranslationLanguage("iw", "he"));
        assertTrue(TranslatorConfig.sameTranslationLanguage("ji", "yi"));
    }

    @Test
    public void normalizeLanguageFiltersNonLinguisticXCodes() {
        assertNull(TranslatorConfig.normalizeLanguage("und"));
        assertNull(TranslatorConfig.normalizeLanguage("zxx"));
        assertNull(TranslatorConfig.normalizeLanguage("qme"));
        assertNull(TranslatorConfig.normalizeLanguage("qam"));
        assertNull(TranslatorConfig.normalizeLanguage("qht"));
        assertNull(TranslatorConfig.normalizeLanguage("qst"));
        assertNull(TranslatorConfig.normalizeLanguage("art"));
        assertNull(TranslatorConfig.normalizeLanguage("   "));
        assertEquals("pt-BR", TranslatorConfig.normalizeLanguage("pt_BR"));
        assertEquals("bn", TranslatorConfig.normalizeLanguage("bn"));
    }

    @Test
    public void validateCustomEnforcesPerTypeRequirementsAndAllowsKeylessOpenAi() {
        TranslatorConfig.CustomProvider openai = TranslatorConfig.validateCustom(
                "id-1",
                TranslatorConfig.CustomType.OPENAI,
                " DeepSeek ",
                "https://api.deepseek.com/v1/chat/completions///",
                " deepseek-chat ",
                " sk-123 ",
                " Translate to {target} from {source} "
        );
        assertEquals("DeepSeek", openai.name);
        assertEquals("https://api.deepseek.com/v1", openai.url);
        assertEquals("deepseek-chat", openai.model);
        assertEquals("sk-123", openai.apiKey);
        assertEquals("Translate to {target} from {source}", openai.systemPrompt);

        TranslatorConfig.CustomProvider ollama = TranslatorConfig.validateCustom(
                null,
                TranslatorConfig.CustomType.OPENAI,
                "Ollama Local",
                "http://localhost:11434/v1/chat/completions",
                "qwen2.5:7b",
                ""
        );
        assertEquals("http://localhost:11434/v1", ollama.url);
        assertEquals("", ollama.apiKey);
        assertTrue(TranslatorConfig.isLocalUrl(ollama.url));
        assertFalse(TranslatorConfig.isLocalUrl("https://api.openai.com/v1"));
        assertTrue(TranslatorConfig.isLocalUrl("http://192.168.1.50:11434/v1"));
        assertTrue(TranslatorConfig.isLocalUrl("http://172.16.0.5:8000/v1"));
        assertFalse(TranslatorConfig.isLocalUrl("http://172.32.0.5:8000/v1"));

        TranslatorConfig.CustomProvider deepl = TranslatorConfig.validateCustom(
                null,
                TranslatorConfig.CustomType.DEEPL,
                "DeepL Free",
                "ignored",
                "ignored",
                "abc:fx",
                "ignored prompt"
        );
        assertNotNull(deepl.id);
        assertEquals("", deepl.url);
        assertEquals("", deepl.model);
        assertEquals("", deepl.systemPrompt);

        TranslatorConfig.CustomProvider libre = TranslatorConfig.validateCustom(
                null,
                TranslatorConfig.CustomType.LIBRETRANSLATE,
                "Self-hosted",
                "http://127.0.0.1:5000/translate/",
                "",
                ""
        );
        assertEquals("http://127.0.0.1:5000", libre.url);

        TranslatorConfig.CustomProvider anthropic = TranslatorConfig.validateCustom(
                "a1",
                TranslatorConfig.CustomType.ANTHROPIC,
                " Claude Haiku ",
                "https://api.anthropic.com/v1/messages///",
                " claude-haiku-4-5 ",
                " sk-ant-123 ",
                " Translate into {target} "
        );
        assertEquals("Claude Haiku", anthropic.name);
        assertEquals("https://api.anthropic.com", anthropic.url);
        assertEquals("claude-haiku-4-5", anthropic.model);
        assertEquals("sk-ant-123", anthropic.apiKey);
        assertEquals("Translate into {target}", anthropic.systemPrompt);
        assertTrue(TranslatorConfig.providerFor(anthropic) instanceof AnthropicProvider);

        assertEquals(
                "https://proxy.example.com/claude",
                TranslatorConfig.normalizeCustomUrl(
                        TranslatorConfig.CustomType.ANTHROPIC,
                        "https://proxy.example.com/claude/v1/"
                )
        );
        TranslatorConfig.CustomProvider localAnthropic = TranslatorConfig.validateCustom(
                null,
                TranslatorConfig.CustomType.ANTHROPIC,
                "Local Claude Proxy",
                "http://localhost:8080/v1/messages",
                "claude-haiku-4-5",
                ""
        );
        assertEquals("http://localhost:8080", localAnthropic.url);
        assertEquals("", localAnthropic.apiKey);

        TranslatorConfig.CustomProvider gemini = TranslatorConfig.validateCustom(
                "g1",
                TranslatorConfig.CustomType.GEMINI,
                " Gemini Flash ",
                "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent",
                " gemini-2.5-flash ",
                " AIza-test ",
                " Translate from {source} to {target} "
        );
        assertEquals("Gemini Flash", gemini.name);
        assertEquals("https://generativelanguage.googleapis.com", gemini.url);
        assertEquals("gemini-2.5-flash", gemini.model);
        assertEquals("AIza-test", gemini.apiKey);
        assertEquals("Translate from {source} to {target}", gemini.systemPrompt);
        assertTrue(TranslatorConfig.providerFor(gemini) instanceof GeminiProvider);

        assertEquals(
                "https://generativelanguage.googleapis.com",
                TranslatorConfig.normalizeCustomUrl(
                        TranslatorConfig.CustomType.GEMINI,
                        "https://generativelanguage.googleapis.com/v1beta/"
                )
        );
        TranslatorConfig.CustomProvider localGemini = TranslatorConfig.validateCustom(
                null,
                TranslatorConfig.CustomType.GEMINI,
                "Local Gemini Proxy",
                "http://127.0.0.1:9000/v1beta",
                "gemini-2.5-flash-lite",
                ""
        );
        assertEquals("http://127.0.0.1:9000", localGemini.url);

        TranslatorConfig.CustomProvider deeplx = TranslatorConfig.validateCustom(
                "dx1",
                TranslatorConfig.CustomType.DEEPLX,
                "My DeepLX",
                "https://deeplx.example.com/v1/translate///",
                "ignored-model",
                "tok-123",
                "ignored-prompt"
        );
        assertEquals("https://deeplx.example.com/v1/translate", deeplx.url);
        assertEquals("", deeplx.model);
        assertEquals("", deeplx.systemPrompt);
        assertEquals("tok-123", deeplx.apiKey);
        assertTrue(TranslatorConfig.providerFor(deeplx) instanceof DeepLxProvider);

        TranslatorConfig.CustomProvider keylessDeeplx = TranslatorConfig.validateCustom(
                null,
                TranslatorConfig.CustomType.DEEPLX,
                "Local DeepLX",
                "http://localhost:1188",
                "",
                ""
        );
        assertEquals("http://localhost:1188", keylessDeeplx.url);

        TranslatorConfig.CustomProvider lingva = TranslatorConfig.validateCustom(
                "lv1",
                TranslatorConfig.CustomType.LINGVA,
                "Self-hosted Lingva",
                "https://lingva.example.com/api/v1///",
                "ignored-model",
                "",
                "ignored-prompt"
        );
        assertEquals("https://lingva.example.com", lingva.url);
        assertEquals("", lingva.model);
        assertEquals("", lingva.systemPrompt);
        assertTrue(TranslatorConfig.providerFor(lingva) instanceof LingvaProvider);

        assertThrows(IllegalArgumentException.class, () -> TranslatorConfig.validateCustom(
                null, TranslatorConfig.CustomType.OPENAI, "", "https://example.com", "m", "k"));
        assertThrows(IllegalArgumentException.class, () -> TranslatorConfig.validateCustom(
                null, TranslatorConfig.CustomType.OPENAI, "N", "ftp://bad", "m", "k"));
        assertThrows(IllegalArgumentException.class, () -> TranslatorConfig.validateCustom(
                null, TranslatorConfig.CustomType.OPENAI, "N", "https://example.com", "", "k"));
        assertThrows(IllegalArgumentException.class, () -> TranslatorConfig.validateCustom(
                null, TranslatorConfig.CustomType.DEEPL, "N", "", "", ""));
        assertThrows(IllegalArgumentException.class, () -> TranslatorConfig.validateCustom(
                null, TranslatorConfig.CustomType.ANTHROPIC, "Claude", "https://api.anthropic.com", "", "sk-ant"));
        assertThrows(IllegalArgumentException.class, () -> TranslatorConfig.validateCustom(
                null, TranslatorConfig.CustomType.ANTHROPIC, "Claude", "https://api.anthropic.com", "claude-haiku-4-5", ""));
        assertThrows(IllegalArgumentException.class, () -> TranslatorConfig.validateCustom(
                null, TranslatorConfig.CustomType.GEMINI, "Gemini", "https://generativelanguage.googleapis.com", "", "AIza"));
        assertThrows(IllegalArgumentException.class, () -> TranslatorConfig.validateCustom(
                null, TranslatorConfig.CustomType.GEMINI, "Gemini", "https://generativelanguage.googleapis.com", "gemini-2.5-flash", ""));
        assertThrows(IllegalArgumentException.class, () -> TranslatorConfig.validateCustom(
                null, TranslatorConfig.CustomType.DEEPLX, "DeepLX", "not-a-url", "", ""));
        assertThrows(IllegalArgumentException.class, () -> TranslatorConfig.validateCustom(
                null, TranslatorConfig.CustomType.LINGVA, "Lingva", "ftp://lingva.ml", "", ""));
    }

    @Test
    public void excludedLanguagesParsingAndMatchingRespectChineseScripts() {
        Set<String> excluded = TranslatorConfig.parseExcludedLanguages("en, ja , zh-TW, und, ");
        assertEquals(new HashSet<>(Arrays.asList("en", "ja", "zh-TW")), excluded);
        assertTrue(TranslatorConfig.isLanguageExcluded("en-AU", excluded));
        assertTrue(TranslatorConfig.isLanguageExcluded("ja", excluded));
        assertTrue(TranslatorConfig.isLanguageExcluded("zh-HK", excluded));
        assertFalse(TranslatorConfig.isLanguageExcluded("zh-CN", excluded));
        assertFalse(TranslatorConfig.isLanguageExcluded("fr", excluded));
        assertFalse(TranslatorConfig.isLanguageExcluded(null, excluded));
    }

    @Test
    public void unicodeScriptDetectionIdentifiesForeignScriptsAndRespectsExclusions() {
        assertTrue(TranslatorConfig.hasDistinctForeignScript("こんにちは世界", "en"));
        assertTrue(TranslatorConfig.hasDistinctForeignScript("カタカナテスト", "en"));
        assertTrue(TranslatorConfig.hasDistinctForeignScript("안녕하세요 세계", "en"));
        assertTrue(TranslatorConfig.hasDistinctForeignScript("今天天气真好", "en"));
        assertTrue(TranslatorConfig.hasDistinctForeignScript("Привет мир", "en"));
        assertTrue(TranslatorConfig.hasDistinctForeignScript("مرحبا بالعالم", "en"));
        assertTrue(TranslatorConfig.hasDistinctForeignScript("नमस्ते दुनिया", "en"));
        assertTrue(TranslatorConfig.hasDistinctForeignScript("สวัสดีชาวโลก", "en"));

        // Strip URLs and @mentions so ASCII links do not mask foreign scripts or trigger translation.
        assertTrue(TranslatorConfig.hasDistinctForeignScript("https://example.com/abc @alice こんにちは", "en"));
        assertFalse(TranslatorConfig.hasDistinctForeignScript("https://example.com/abc @alice 12345!", "en"));
        assertFalse(TranslatorConfig.hasDistinctForeignScript("Hello world from X", "en"));

        // Japanese with kana is distinct from Chinese even when Han characters are present.
        assertTrue(TranslatorConfig.hasDistinctForeignScript("今日は東京の天気が良い", "zh-CN"));
        assertFalse(TranslatorConfig.hasDistinctForeignScript(
                "今日は東京の天気が良い", "zh-CN", Collections.singleton("ja")));
        assertTrue(TranslatorConfig.hasDistinctForeignScript(
                "今日は東京の天気が良い", "en", Collections.singleton("zh-CN")));
        assertFalse(TranslatorConfig.hasDistinctForeignScript(
                "今天天气真好", "en", Collections.singleton("zh-CN")));
    }

    @Test
    public void mixedScriptDetectionTranslatesCjkWithLatinTokensAndRespectsExclusions() {
        // Mixed Chinese + Latin tokens where Latin ties or exceeds Han character count.
        assertTrue(TranslatorConfig.hasDistinctForeignScript("还要激活esim?", "en"));
        assertTrue(TranslatorConfig.hasDistinctForeignScript("eSIM那步最容易卡吧", "en"));
        assertTrue(TranslatorConfig.hasDistinctForeignScript("1u成本真低", "en"));
        assertTrue(TranslatorConfig.hasDistinctForeignScript("iPhone 16 Pro 真的很好用", "en"));
        assertTrue(TranslatorConfig.hasDistinctForeignScript("iPhone 16 Pro Max 真的很好用", "en"));
        assertTrue(TranslatorConfig.hasDistinctForeignScript("DeepSeek V4.1 Flash 1214 免费可用", "en"));
        assertTrue(TranslatorConfig.hasDistinctForeignScript("Claude Sonnet 4.5 + Gemini 2.5 Flash 评测对比", "en"));

        // Pure English and English with negligible stray symbols stay untranslated.
        assertFalse(TranslatorConfig.hasDistinctForeignScript("Hello world", "en"));
        assertFalse(TranslatorConfig.hasDistinctForeignScript("I love α particles", "en"));
        assertFalse(TranslatorConfig.hasDistinctForeignScript(
                "In Japanese people often say はい when agreeing with someone in conversation", "en"));

        // Excluding Chinese suppresses mixed Chinese + Latin when target is English.
        assertFalse(TranslatorConfig.hasDistinctForeignScript(
                "还要激活esim?", "en", Collections.singleton("zh-CN")));
        assertFalse(TranslatorConfig.hasDistinctForeignScript(
                "iPhone 16 Pro 真的很好用", "en", Collections.singleton("zh-CN")));

        // Excluding Russian prevents a mostly-Russian message with two CJK chars from translating.
        assertFalse(TranslatorConfig.hasDistinctForeignScript(
                "Это длинный русский текст про один термин 你好 сегодня", "en", Collections.singleton("ru")));
    }

    @Test
    public void displayLanguageNameFormatsPresetsAndCustomTags() {
        assertEquals("Device language", TranslatorConfig.displayLanguageName(""));
        assertEquals("Japanese", TranslatorConfig.displayLanguageName("ja"));
        assertEquals("Bengali", TranslatorConfig.displayLanguageName("bn"));
        String custom = TranslatorConfig.displayLanguageName("es-MX");
        assertTrue(custom.contains("es-MX"));
    }

    @Test
    public void expandedTargetLanguagesCoverWorldLanguagesAndValidScripts() {
        java.util.List<String[]> choices = TranslatorConfig.targetLanguageChoices();
        assertTrue("Expected 110+ language choices, got " + choices.size(), choices.size() >= 110);
        assertEquals("", choices.get(0)[0]);
        assertEquals("Device language", choices.get(0)[1]);

        java.util.List<String[]> selectable = TranslatorConfig.selectableLanguages();
        assertEquals(choices.size() - 1, selectable.size());

        Set<String> seenTags = new HashSet<>();
        for (String[] entry : selectable) {
            String tag = entry[0];
            assertFalse("Blank tag in selectableLanguages", tag.trim().isEmpty());
            assertTrue("Duplicate preset language tag: " + tag, seenTags.add(tag));
            assertNotNull("Missing script mapping for preset language: " + tag, TranslatorConfig.scriptsForLanguage(tag));
        }

        for (String expected : Arrays.asList(
                "bn", "ur", "fa", "ta", "te", "ms", "sw", "am", "he", "el",
                "sv", "no", "cs", "ro", "hu", "sr", "sr-Latn", "yue", "ckb",
                "en-GB", "fr-CA", "pt-PT", "es-419", "my", "km", "bo", "or"
        )) {
            assertTrue("Expected preset language missing: " + expected, seenTags.contains(expected));
        }
    }
}
