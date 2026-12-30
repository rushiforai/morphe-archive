package app.morphe.extension.newx.translation;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Collections;

public final class LanguageDetectorTest {
    @Test
    public void detectsForeignScriptsAndMixedTechPosts() {
        assertTrue(LanguageDetector.shouldAutoTranslateText("DeepSeek V4.1 Flash 1214 免费可用", "en", Collections.emptySet()));
        assertTrue(LanguageDetector.shouldAutoTranslateText("Claude Sonnet 4.5 + Gemini 2.5 Flash 评测对比", "en", Collections.emptySet()));
        assertTrue(LanguageDetector.shouldAutoTranslateText("支持 DeepSeek V4.1 Flash 1214", "en", Collections.emptySet()));
        assertTrue(LanguageDetector.shouldAutoTranslateText("বাংলা ভাষা খুব সুন্দর", "en", Collections.emptySet()));
        assertTrue(LanguageDetector.shouldAutoTranslateText("தமிழ் மொழி இனிமையானது", "en", Collections.emptySet()));
        assertTrue(LanguageDetector.shouldAutoTranslateText("မြန်မာဘာသာစကား", "en", Collections.emptySet()));

        assertFalse(LanguageDetector.shouldAutoTranslateText(
                "DeepSeek V4.1 Flash 1214 免费可用", "en", Collections.singleton("zh-CN")));
    }

    @Test
    public void detectsSameScriptChineseArabicAndCyrillicVariants() {
        // Simplified vs Traditional Chinese.
        assertTrue(LanguageDetector.shouldAutoTranslateText(
                "這個軟件開發團隊非常關注用戶體驗與質量", "zh-CN", Collections.emptySet()));
        assertFalse(LanguageDetector.shouldAutoTranslateText(
                "这个软件开发团队非常关注用户体验与质量", "zh-CN", Collections.emptySet()));
        assertTrue(LanguageDetector.shouldAutoTranslateText(
                "这个软件开发团队非常关注用户体验与质量", "zh-TW", Collections.emptySet()));
        assertFalse(LanguageDetector.shouldAutoTranslateText(
                "這個軟件開發團隊非常關注用戶體驗與質量", "zh-TW", Collections.emptySet()));
        assertFalse(LanguageDetector.shouldAutoTranslateText(
                "這個軟件開發團隊非常關注用戶體驗與質量", "zh-CN", Collections.singleton("zh-TW")));

        // Arabic vs Persian vs Urdu.
        assertTrue(LanguageDetector.shouldAutoTranslateText(
                "پروژه جدید برای یادگیری ماشین بسیار جالب است", "ar", Collections.emptySet()));
        assertTrue(LanguageDetector.shouldAutoTranslateText(
                "یہ نیا فیچر بہت اچھا اور تیز ہے", "ar", Collections.emptySet()));
        assertFalse(LanguageDetector.shouldAutoTranslateText(
                "یہ نیا فیچر بہت اچھا اور تیز ہے", "ur", Collections.emptySet()));
        assertFalse(LanguageDetector.shouldAutoTranslateText(
                "پروژه جدید برای یادگیری ماشین بسیار جالب است", "ar", Collections.singleton("fa")));

        // Russian vs Ukrainian / Serbian / Kazakh.
        assertTrue(LanguageDetector.shouldAutoTranslateText(
                "Сьогодні чудовий день для оновлення додатку", "ru", Collections.emptySet()));
        assertFalse(LanguageDetector.shouldAutoTranslateText(
                "Сьогодні чудовий день для оновлення додатку", "uk", Collections.emptySet()));
        assertFalse(LanguageDetector.shouldAutoTranslateText(
                "Сьогодні чудовий день для оновлення додатку", "ru", Collections.singleton("uk")));
        assertTrue(LanguageDetector.shouldAutoTranslateText(
                "Бүгін біздің қалада ауа райы өте жақсы", "ru", Collections.emptySet()));
    }

    @Test
    public void detectsSameScriptLatinLanguagesWithoutEnglishFalsePositives() {
        // Foreign Latin languages -> English.
        assertTrue(LanguageDetector.shouldAutoTranslateText(
                "¿Qué opinas sobre esta nueva actualización para todos los usuarios?", "en", Collections.emptySet()));
        assertTrue(LanguageDetector.shouldAutoTranslateText(
                "C'est une excellente mise à jour pour les utilisateurs de cette application.", "en", Collections.emptySet()));
        assertTrue(LanguageDetector.shouldAutoTranslateText(
                "Das ist eine sehr gute Aktualisierung für alle Nutzer und Entwickler.", "en", Collections.emptySet()));
        assertTrue(LanguageDetector.shouldAutoTranslateText(
                "Não acredito que essa atualização ficou tão rápida e fácil de usar!", "en", Collections.emptySet()));
        assertTrue(LanguageDetector.shouldAutoTranslateText(
                "Questo aggiornamento è molto veloce anche per chi usa il telefono tutti i giorni.", "en", Collections.emptySet()));
        assertTrue(LanguageDetector.shouldAutoTranslateText(
                "Ini adalah pembaruan yang sangat bagus untuk semua pengguna tidak hanya di ponsel.", "en", Collections.emptySet()));
        assertTrue(LanguageDetector.shouldAutoTranslateText(
                "Bu güncelleme çok hızlı çalışıyor ve gerçekten harika olmuş.", "en", Collections.emptySet()));
        assertTrue(LanguageDetector.shouldAutoTranslateText(
                "Cập nhật mới này rất nhanh và dễ sử dụng cho mọi người.", "en", Collections.emptySet()));
        assertTrue(LanguageDetector.shouldAutoTranslateText(
                "Ta nowa aktualizacja działa bardzo szybko i jest świetna dla użytkowników.", "en", Collections.emptySet()));
        assertTrue(LanguageDetector.shouldAutoTranslateText(
                "Dit is een hele goede nieuwe update voor iedereen met deze app.", "en", Collections.emptySet()));

        // English -> non-English Latin target.
        assertTrue(LanguageDetector.shouldAutoTranslateText(
                "This update is really fast and works great for everyone who tried it.", "es", Collections.emptySet()));
        assertTrue(LanguageDetector.shouldAutoTranslateText(
                "This update is really fast and works great for everyone who tried it.", "fr", Collections.emptySet()));

        // Excluded Latin languages stay untouched.
        assertFalse(LanguageDetector.shouldAutoTranslateText(
                "¿Qué opinas sobre esta nueva actualización para todos los usuarios?", "en", Collections.singleton("es")));
        assertFalse(LanguageDetector.shouldAutoTranslateText(
                "C'est une excellente mise à jour pour les utilisateurs de cette application.", "en", Collections.singleton("fr")));

        // Plain English, tech names, slang, and loanwords must NOT trigger false positives when target is English.
        assertFalse(LanguageDetector.shouldAutoTranslateText("Hello world from X", "en", Collections.emptySet()));
        assertFalse(LanguageDetector.shouldAutoTranslateText(
                "woah didn't expect ember 1.1 to be > argon", "en", Collections.emptySet()));
        assertFalse(LanguageDetector.shouldAutoTranslateText(
                "I went to a café and updated my résumé before the meeting.", "en", Collections.emptySet()));
        assertFalse(LanguageDetector.shouldAutoTranslateText(
                "DeepSeek V4.1 Flash 1214 API Key", "en", Collections.emptySet()));
        assertFalse(LanguageDetector.shouldAutoTranslateText(
                "https://example.com/news @alice 12345!", "en", Collections.emptySet()));
    }

    @Test
    public void conflictsWithTextScriptCatchesMisTaggedChineseAndForeignScripts() {
        // Pure-Han Chinese mis-tagged as Japanese ("ja") must conflict.
        assertTrue(LanguageDetector.conflictsWithTextScript("ja", "新用户福利：赠送 30 天 Plus 会员"));
        // Real Japanese with Hiragana/Katakana does NOT conflict with "ja".
        assertFalse(LanguageDetector.conflictsWithTextScript("ja", "今日は東京の天気が良いです"));

        // Non-Latin posts mis-tagged as English conflict; English does not.
        assertTrue(LanguageDetector.conflictsWithTextScript("en", "eSIM那步最容易卡吧"));
        assertTrue(LanguageDetector.conflictsWithTextScript("en", "Привет мир, как дела сегодня?"));
        assertFalse(LanguageDetector.conflictsWithTextScript("en", "Just a normal English post"));

        // English post mis-tagged as Chinese conflicts.
        assertTrue(LanguageDetector.conflictsWithTextScript("zh-CN", "This is clearly written in English"));
        assertFalse(LanguageDetector.conflictsWithTextScript(null, "新用户福利"));
    }
}
