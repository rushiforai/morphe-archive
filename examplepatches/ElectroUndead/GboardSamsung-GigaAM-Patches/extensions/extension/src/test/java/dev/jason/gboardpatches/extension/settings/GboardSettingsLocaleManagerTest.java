package dev.jason.gboardpatches.extension.settings;

import org.junit.Assert;
import org.junit.Test;

import java.util.Locale;

public final class GboardSettingsLocaleManagerTest {
    @Test
    public void systemPreferenceSelectsSupportedDeviceLocales() {
        Assert.assertEquals("ru", GboardSettingsLocaleManager.resolveEffectiveLanguageTag(
                GboardSettingsLocaleManager.LANGUAGE_SYSTEM, Locale.forLanguageTag("ru-RU")));
        Assert.assertEquals("de", GboardSettingsLocaleManager.resolveEffectiveLanguageTag(
                GboardSettingsLocaleManager.LANGUAGE_SYSTEM, Locale.GERMANY));
        Assert.assertEquals("ja", GboardSettingsLocaleManager.resolveEffectiveLanguageTag(
                GboardSettingsLocaleManager.LANGUAGE_SYSTEM, Locale.JAPAN));
        Assert.assertEquals("zh", GboardSettingsLocaleManager.resolveEffectiveLanguageTag(
                GboardSettingsLocaleManager.LANGUAGE_SYSTEM, Locale.forLanguageTag("zh-CN")));
        Assert.assertEquals("id", GboardSettingsLocaleManager.resolveEffectiveLanguageTag(
                GboardSettingsLocaleManager.LANGUAGE_SYSTEM, Locale.forLanguageTag("in-ID")));
        Assert.assertEquals(20, GboardSettingsLocaleManager.SUPPORTED_LANGUAGES.size());
    }

    @Test
    public void systemPreferenceFallsBackToEnglishForUnsupportedLocales() {
        Assert.assertEquals("en", GboardSettingsLocaleManager.resolveEffectiveLanguageTag(
                GboardSettingsLocaleManager.LANGUAGE_SYSTEM, Locale.US));
        Assert.assertEquals("en", GboardSettingsLocaleManager.resolveEffectiveLanguageTag(
                GboardSettingsLocaleManager.LANGUAGE_SYSTEM, Locale.forLanguageTag("sv-SE")));
        Assert.assertEquals("en", GboardSettingsLocaleManager.resolveEffectiveLanguageTag(
                GboardSettingsLocaleManager.LANGUAGE_SYSTEM, Locale.forLanguageTag("fi-FI")));
    }

    @Test
    public void explicitOverrideTakesPrecedenceOverDeviceLocale() {
        Assert.assertEquals("ru", GboardSettingsLocaleManager.resolveEffectiveLanguageTag(
                "ru", Locale.US));
        Assert.assertEquals("es", GboardSettingsLocaleManager.resolveEffectiveLanguageTag(
                "es", Locale.forLanguageTag("ru-RU")));
        Assert.assertEquals("en", GboardSettingsLocaleManager.resolveEffectiveLanguageTag(
                "en", Locale.forLanguageTag("ru-RU")));
    }

    @Test
    public void legacyOrUnknownPreferencesNormalizeToSystem() {
        Assert.assertEquals(GboardSettingsLocaleManager.LANGUAGE_SYSTEM,
                GboardSettingsLocaleManager.normalizePreferenceValue("zh-Hant"));
        Assert.assertEquals(GboardSettingsLocaleManager.LANGUAGE_SYSTEM,
                GboardSettingsLocaleManager.normalizePreferenceValue("sv"));
        Assert.assertEquals(GboardSettingsLocaleManager.LANGUAGE_SYSTEM,
                GboardSettingsLocaleManager.normalizePreferenceValue(null));
        Assert.assertEquals(GboardSettingsLocaleManager.LANGUAGE_SYSTEM,
                GboardSettingsLocaleManager.normalizePreferenceValue(""));
    }
}
