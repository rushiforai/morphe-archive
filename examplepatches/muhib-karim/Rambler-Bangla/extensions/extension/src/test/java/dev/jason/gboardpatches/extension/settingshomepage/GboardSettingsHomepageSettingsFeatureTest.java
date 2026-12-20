package dev.jason.gboardpatches.extension.settingshomepage;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.TestHost;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.util.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) @Config(sdk = 35) public final class GboardSettingsHomepageSettingsFeatureTest {
    @Test public void forceNewModeUsesMorpheSectionsAndStatusBlocks() {
        InMemoryPrefs preferences = new InMemoryPrefs();
        preferences.edit().putString(GboardSettingsHomepageSettings.PREF_KEY_MODE, GboardSettingsHomepageSettings.MODE_FORCE_NEW).apply();
        TestHost host = new TestHost(preferences);
        GboardPatchesSettingsContract.Screen screen = new GboardSettingsHomepageSettingsFeature().buildScreen(host);
        assertEquals(Arrays.asList("Style", "Current state"), sectionTitles(screen.getSections()));
        assertEquals("SelectorRow", screen.getSections().get(0).getItems().get(0).getClass().getSimpleName());
        assertEquals("DetailRow", screen.getSections().get(1).getItems().get(0).getClass().getSimpleName());
        assertEquals(1, screen.getStatusBlocks().size()); assertEquals("Compatibility safeguard", screen.getStatusBlocks().get(0).getTitle());
    }
    @Test public void screenPreservesAutoNewLegacyLabelsPreviewsAndPersistentSelection() {
        InMemoryPrefs preferences = new InMemoryPrefs(); TestHost host = new TestHost(preferences);
        GboardPatchesSettingsContract.Screen screen = new GboardSettingsHomepageSettingsFeature().buildScreen(host);
        GboardPatchesSettingsContract.SelectorRow selector = (GboardPatchesSettingsContract.SelectorRow) screen.getSections().get(0).getItems().get(0);
        assertEquals("Auto", selector.getCurrentValue());
        assertEquals(GboardPatchesSettingsContract.PreviewLayout.STACKED, selector.getPreviewSpec().getLayout());
        assertEquals(2, selector.getPreviewSpec().getMediaItems().size());
        assertEquals("settings-previews/settingshomepage/settings_style_new.jpg", ((GboardPatchesSettingsContract.PreviewImage) selector.getPreviewSpec().getMediaItems().get(0)).getAssetPath());
        assertEquals("New style", selector.getPreviewSpec().getMediaItems().get(0).getCaption());
        assertEquals("settings-previews/settingshomepage/settings_style_legacy.jpg", ((GboardPatchesSettingsContract.PreviewImage) selector.getPreviewSpec().getMediaItems().get(1)).getAssetPath());
        assertEquals("Legacy style", selector.getPreviewSpec().getMediaItems().get(1).getCaption()); selector.getAction().run();
        assertArrayEquals(new String[] {
            "Auto", "New", "Legacy"
        }, host.choiceLabels);
        assertArrayEquals(new String[] {
            GboardSettingsHomepageSettings.MODE_AUTO, GboardSettingsHomepageSettings.MODE_FORCE_NEW, GboardSettingsHomepageSettings.MODE_FORCE_LEGACY
        }, host.choiceValues);
        host.choiceConsumer.accept(GboardSettingsHomepageSettings.MODE_FORCE_LEGACY);
        assertEquals(GboardSettingsHomepageSettings.MODE_FORCE_LEGACY, preferences.getString(GboardSettingsHomepageSettings.PREF_KEY_MODE, null));
        GboardPatchesSettingsContract.Screen rebuilt = new GboardSettingsHomepageSettingsFeature().buildScreen(host);
        GboardPatchesSettingsContract.SelectorRow rebuiltSelector = (GboardPatchesSettingsContract.SelectorRow) rebuilt.getSections().get(0).getItems().get(0);
        assertEquals("Legacy", rebuiltSelector.getCurrentValue());
    }
    @Test public void newSelectionArmsTheExistingTenSecondWindowAndPersistsItsMode() {
        InMemoryPrefs preferences = new InMemoryPrefs(); TestHost host = new TestHost(preferences);
        GboardPatchesSettingsContract.Screen screen = new GboardSettingsHomepageSettingsFeature().buildScreen(host);
        GboardPatchesSettingsContract.SelectorRow selector = (GboardPatchesSettingsContract.SelectorRow) screen.getSections().get(0).getItems().get(0);
        long before = System.currentTimeMillis(); selector.getAction().run(); host.choiceConsumer.accept(GboardSettingsHomepageSettings.MODE_FORCE_NEW);
        long expiresAt = preferences.getLong(GboardSettingsHomepageSettings.PREF_KEY_FORCE_NEW_TRIAL_EXPIRES_AT, 0L);
        assertEquals(GboardSettingsHomepageSettings.MODE_FORCE_NEW, preferences.getString(GboardSettingsHomepageSettings.PREF_KEY_MODE, null));
        assertTrue(preferences.getBoolean(GboardSettingsHomepageSettings.PREF_KEY_FORCE_NEW_TRIAL_ARMED, false));
        assertFalse(preferences.getBoolean(GboardSettingsHomepageSettings.PREF_KEY_FORCE_NEW_TRIAL_EXPIRED, true));
        assertTrue(expiresAt >= before + 9_900L); assertTrue(expiresAt <= System.currentTimeMillis() + 10_000L);
        assertFalse(preferences.getBoolean(GboardSettingsHomepageSettings.PREF_KEY_FORCE_NEW_GUARD_PENDING, true));
    }
    private static List<String> sectionTitles(List<GboardPatchesSettingsContract.Section> sections) {
        List<String> titles = new ArrayList<>();
        for (GboardPatchesSettingsContract.Section section : sections) { titles.add(section.getTitle()); }
        return titles;
    }
}
