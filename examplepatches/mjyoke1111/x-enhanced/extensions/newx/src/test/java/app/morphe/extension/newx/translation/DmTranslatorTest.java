package app.morphe.extension.newx.translation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.shared.settings.BooleanSetting;

public final class DmTranslatorTest {
    @Before
    public void resetState() throws ReflectiveOperationException {
        settings().remove(DmTranslator.DM_AUTO_SETTING);
        DmTranslator.clearStates();
        DmTranslator.clearTrackingForTest();
        TranslationCache.clear();
    }

    @After
    public void cleanupSettings() throws ReflectiveOperationException {
        settings().remove(DmTranslator.DM_AUTO_SETTING);
        DmTranslator.clearStates();
        DmTranslator.clearTrackingForTest();
    }

    @Test
    public void toggleDefaultsToOffAndLeavesOriginalTextUntouchedWhenDisabled()
            throws ReflectiveOperationException {
        assertFalse(DmTranslator.dmAutoTranslateEnabled());

        String foreign = "还要激活esim?";
        assertSame(foreign, DmTranslator.translateDmText(foreign));
        assertNull(DmTranslator.translateDmText(null));
        assertEquals("   ", DmTranslator.translateDmText("   "));

        settings().put(
                DmTranslator.DM_AUTO_SETTING,
                new BooleanSetting(DmTranslator.DM_AUTO_SETTING, true, false)
        );
        assertTrue(DmTranslator.dmAutoTranslateEnabled());
    }

    @Test
    public void scriptFilterDetectsForeignAndMixedDmsAndRespectsExcludedLanguages() {
        assertTrue(DmTranslator.shouldAutoTranslateDm("还要激活esim?", "en", Collections.emptySet()));
        assertTrue(DmTranslator.shouldAutoTranslateDm("iPhone 16 Pro 真的很好用", "en", Collections.emptySet()));
        assertTrue(DmTranslator.shouldAutoTranslateDm("DeepSeek V4.1 Flash 1214 免费可用", "en", Collections.emptySet()));
        assertTrue(DmTranslator.shouldAutoTranslateDm("こんにちは世界", "en", Collections.emptySet()));
        assertFalse(DmTranslator.shouldAutoTranslateDm("Hello world!", "en", Collections.emptySet()));
        assertFalse(DmTranslator.shouldAutoTranslateDm("woah didn't expect ember 1.1 to be > argon", "en", Collections.emptySet()));
        assertFalse(DmTranslator.shouldAutoTranslateDm("   ", "en", Collections.emptySet()));
        assertFalse(DmTranslator.shouldAutoTranslateDm(null, "en", Collections.emptySet()));
        assertFalse(DmTranslator.shouldAutoTranslateDm("こんにちは", "", Collections.emptySet()));

        // Same-script foreign DMs (Spanish / French -> English) are detected and respect exclusions.
        assertTrue(DmTranslator.shouldAutoTranslateDm(
                "¿Qué opinas sobre esta nueva actualización para todos los usuarios?",
                "en",
                Collections.emptySet()
        ));
        assertFalse(DmTranslator.shouldAutoTranslateDm(
                "¿Qué opinas sobre esta nueva actualización para todos los usuarios?",
                "en",
                Collections.singleton("es")
        ));
        assertTrue(DmTranslator.shouldAutoTranslateDm(
                "C'est une excellente mise à jour pour les utilisateurs de cette application.",
                "en",
                Collections.emptySet()
        ));

        assertFalse(DmTranslator.shouldAutoTranslateDm("还要激活esim?", "en", Collections.singleton("zh-CN")));
        assertTrue(DmTranslator.shouldAutoTranslateDm("今日は東京の天気が良い", "zh-CN", Collections.emptySet()));
        assertFalse(DmTranslator.shouldAutoTranslateDm("今日は東京の天気が良い", "zh-CN", Collections.singleton("ja")));
    }

    @Test
    public void resolveDmEntitiesClearsWhenTextChangesAndPreservesWhenUnchanged() {
        String original = "还要激活esim?";
        String translated = "Still need to activate eSIM?";
        List<String> entities = Arrays.asList("entity-1", "entity-2");

        // Identity-equal text preserves the original entities reference untouched.
        assertSame(entities, DmTranslator.resolveDmEntities(original, original, entities));
        assertNull(DmTranslator.resolveDmEntities(original, original, null));

        // Replaced text clears entities to prevent out-of-bounds AnnotatedString spans.
        List<?> cleared = DmTranslator.resolveDmEntities(original, translated, entities);
        assertTrue(cleared.isEmpty());

        // Even equal-content distinct String objects clear entities conservatively if replaced.
        List<?> clearedCopy = DmTranslator.resolveDmEntities(original, new String(original), entities);
        assertTrue(clearedCopy.isEmpty());
    }

    @Test
    public void formatDmResultHandlesBilingualSameLanguageExcludedAndUnchangedOutputs() {
        assertEquals(
                "Still need to activate eSIM?",
                DmTranslator.formatDmResult(
                        "还要激活esim?",
                        new TranslationResult("Still need to activate eSIM?", "zh"),
                        "en",
                        Collections.emptySet(),
                        false
                )
        );
        assertEquals(
                "Still need to activate eSIM?\n\n还要激活esim?",
                DmTranslator.formatDmResult(
                        "还要激活esim?",
                        new TranslationResult("Still need to activate eSIM?", "zh"),
                        "en",
                        Collections.emptySet(),
                        true
                )
        );
        // Same language as target is skipped.
        assertNull(DmTranslator.formatDmResult(
                "Hello",
                new TranslationResult("Hello", "en"),
                "en-US",
                Collections.emptySet(),
                false
        ));
        // Excluded detected language is skipped.
        assertNull(DmTranslator.formatDmResult(
                "还要激活esim?",
                new TranslationResult("Still need to activate eSIM?", "zh-CN"),
                "en",
                Collections.singleton("zh-CN"),
                false
        ));
        // Unknown source with unchanged normalized output is skipped.
        assertNull(DmTranslator.formatDmResult(
                "Hello world",
                new TranslationResult("  hello   world ", null),
                "en",
                Collections.emptySet(),
                false
        ));
    }

    @Test
    public void stateKeyIncludesProviderTargetBilingualAndText() {
        TranslationProvider google = new GoogleProvider();
        TranslationProvider bing = new BingProvider();

        String k1 = DmTranslator.dmStateKey(google, "en", false, "你好");
        String k2 = DmTranslator.dmStateKey(bing, "en", false, "你好");
        String k3 = DmTranslator.dmStateKey(google, "ja", false, "你好");
        String k4 = DmTranslator.dmStateKey(google, "en", true, "你好");
        String k5 = DmTranslator.dmStateKey(google, "en", false, "再见");

        assertNotEquals(k1, k2);
        assertNotEquals(k1, k3);
        assertNotEquals(k1, k4);
        assertNotEquals(k1, k5);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> settings() throws ReflectiveOperationException {
        Field field = SettingsRegistry.class.getDeclaredField("SETTINGS");
        field.setAccessible(true);
        return (Map<String, Object>) field.get(null);
    }
}
