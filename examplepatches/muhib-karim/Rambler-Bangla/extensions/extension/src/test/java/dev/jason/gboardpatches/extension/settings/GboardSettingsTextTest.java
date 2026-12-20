package dev.jason.gboardpatches.extension.settings;
import android.content.Context;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import java.lang.reflect.*;
import dev.jason.gboardpatches.extension.R;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) public final class GboardSettingsTextTest {
    @Test public void nullContextRemainsSafeForStaticFeatureInitialization() {
        assertEquals("Search settings", GboardSettingsText.get(null, R.string.gboard_patches_search_title));
    }
    @Test public void runtimeTextFollowsPatchLanguagePreference() {
        Context context = RuntimeEnvironment.getApplication();
        GboardPatchesSettings.preferences(context).edit().putString(GboardPatchesSettings.PREF_KEY_SETTINGS_UI_LANGUAGE, GboardSettingsLocaleManager.LANGUAGE_ENGLISH).commit();
        assertEquals("Choose theme source", GboardSettingsText.get(context, R.string.gboard_patches_custom_theme_source_chooser_title));
        assertEquals("Create from photo", GboardSettingsText.get(context, R.string.gboard_patches_custom_theme_source_photo));
        assertEquals("Import theme (.zip)", GboardSettingsText.get(context, R.string.gboard_patches_custom_theme_source_zip));
        assertEquals("Choose a theme to import", GboardSettingsText.get(context, R.string.gboard_patches_custom_theme_choose_import));
        GboardPatchesSettings.preferences(context).edit().putString(GboardPatchesSettings.PREF_KEY_SETTINGS_UI_LANGUAGE, GboardSettingsLocaleManager.LANGUAGE_TRADITIONAL_CHINESE).commit();
        assertEquals("選擇主題來源", GboardSettingsText.get(context, R.string.gboard_patches_custom_theme_source_chooser_title));
        assertEquals("選擇要匯入的主題", GboardSettingsText.get(context, R.string.gboard_patches_custom_theme_choose_import));
    }
    @Test public void authoritativeCopyResolvesBothLocalesWithoutCallerFallback() {
        assertEquals("Search settings", GboardSettingsText.resolveStableTextForTesting(R.string.gboard_patches_search_title, "en"));
        assertEquals("搜尋設定", GboardSettingsText.resolveStableTextForTesting(R.string.gboard_patches_search_title, "zh-Hant"));
    }
    @Test public void localeNormalizationAndFormattingStayBehindTheSeam() {
        assertEquals("跟隨系統（繁體中文）", GboardSettingsText.resolveStableTextForTesting(R.string.gboard_patches_language_system_value, "zh-TW", "繁體中文"));
        assertEquals("System default (English)", GboardSettingsText.resolveStableTextForTesting(R.string.gboard_patches_language_system_value, "th-TH", "English"));
    }
    @Test public void authorityEliminatesLegacyCallerFallbackDrift() {
        assertEquals("", GboardSettingsText.resolveStableTextForTesting(R.string.gboard_patches_group_keyboard_header_summary, "en"));
        assertEquals("Controls Gboard AI Writing Tools availability, keyboard support, " + "and backend routing.", GboardSettingsText.resolveStableTextForTesting(R.string.gboard_patches_ai_writing_tools_summary, "en"));
    }
    @Test public void quantityProjectionUsesTheSameLocaleAuthority() {
        assertEquals("1 minute", GboardSettingsText.resolveStableQuantityForTesting(R.plurals.gboard_patches_minutes, "en", 1));
        assertEquals("2 minutes", GboardSettingsText.resolveStableQuantityForTesting(R.plurals.gboard_patches_minutes, "en", 2));
        assertEquals("2 分鐘", GboardSettingsText.resolveStableQuantityForTesting(R.plurals.gboard_patches_minutes, "zh-Hant", 2));
    }
    @Test public void everyGeneratedSettingsStringHasEnglishAndTraditionalChineseCoverage() throws Exception {
        for (Field field : R.string.class.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers()) || field.getType() != int.class) { continue; }
            int resId = field.getInt(null);
            assertNotNull(field.getName() + " missing English settings text", GboardSettingsText.resolveStableTextForTesting(resId, "en"));
            assertNotNull(field.getName() + " missing zh-Hant settings text", GboardSettingsText.resolveStableTextForTesting(resId, "zh-Hant"));
        }
    }
}
