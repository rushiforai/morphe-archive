package dev.jason.gboardpatches.extension.settings;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import java.util.Locale;
import dev.jason.gboardpatches.extension.R;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) public final class GboardSettingsLocaleFailureBoundaryTest {
    @Test public void wrapContextFallsBackToBaseWhenConfigurationCannotBeRead() {
        Context failing = new ContextWrapper(RuntimeEnvironment.getApplication()) {
            @Override public Resources getResources() { throw new IllegalStateException("resources unavailable"); }
        };
        assertSame(failing, GboardSettingsLocaleManager.wrapContext(failing));
    }
    @Test public void unknownStoredLanguageFollowsTheSystemLocale() {
        Context context = RuntimeEnvironment.getApplication();
        GboardPatchesSettings.preferences(context).edit().putString(GboardPatchesSettings.PREF_KEY_SETTINGS_UI_LANGUAGE, "xx-INVALID").commit();
        assertEquals(GboardSettingsLocaleManager.LANGUAGE_SYSTEM, GboardSettingsLocaleManager.readLanguagePreference(GboardPatchesSettings.preferences(context)));
        assertNotNull(GboardSettingsLocaleManager.wrapContext(context));
    }
    @Test public void unsupportedDeviceLocaleUsesEnglish() {
        assertEquals(GboardSettingsLocaleManager.LANGUAGE_ENGLISH, GboardSettingsLocaleManager.resolveEffectiveLanguageTag(GboardSettingsLocaleManager.LANGUAGE_SYSTEM, Locale.forLanguageTag("th-TH")));
    }
    @Test public void everySupportedLanguageHasALabelAndResolvesText() {
        String[] tags = GboardSettingsLocaleManager.supportedLanguageTags(); assertEquals(13, tags.length);
        for (String tag : tags) {
            String label = GboardSettingsLocaleManager.displayNameForLanguageTag(tag); assertFalse(tag, label == null || label.isEmpty());
            String text = GboardSettingsText.resolveStableTextForTesting(R.string.gboard_patches_search_title, tag);
            assertFalse(tag, text == null || text.isEmpty());
        }
        assertNotNull(GboardSettingsLocaleManager.displayNameForLanguageTag("xx-INVALID"));
    }
}
