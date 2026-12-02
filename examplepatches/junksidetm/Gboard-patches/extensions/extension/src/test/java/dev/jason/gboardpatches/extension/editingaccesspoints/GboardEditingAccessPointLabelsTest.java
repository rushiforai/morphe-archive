package dev.jason.gboardpatches.extension.editingaccesspoints;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardSettingsLocaleManager;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
public class GboardEditingAccessPointLabelsTest {
    private Context context;
    private SharedPreferences preferences;

    @Before public void setUp() {
        context = RuntimeEnvironment.getApplication();
        preferences = context.getSharedPreferences("editing_ap_labels_test", Context.MODE_PRIVATE);
        preferences.edit().clear().commit();
        GboardPatchesSettings.setStorage(ignored -> preferences);
    }

    @After public void tearDown() {
        GboardPatchesSettings.setStorage(null);
    }

    @Test public void labelsAlwaysResolveToEnglishRegardlessOfPreference() {
        useLanguage("zh-Hant");
        for (EditorAction action : EditorAction.values()) {
            assertEquals(GboardEditingAccessPointsContribution.label(action),
                    GboardEditingAccessPointsContribution.label(context, action));
        }
    }

    @Test public void englishEntriesMatchTheFallbackLabels() {
        useLanguage("en");
        for (EditorAction action : EditorAction.values()) {
            assertEquals(GboardEditingAccessPointsContribution.label(action),
                    GboardEditingAccessPointsContribution.label(context, action));
        }
    }

    @Test public void englishTranslatesEveryLabel() {
        for (EditorAction action : EditorAction.values()) {
            String label = GboardSettingsText.getInLanguage(
                    GboardEditingAccessPointsContribution.labelRes(action), "en");
            assertEquals(GboardEditingAccessPointsContribution.label(action), label);
        }
    }

    @Test public void tabFollowsGboardsKeyName() {
        int labelRes = GboardEditingAccessPointsContribution.labelRes(EditorAction.TAB);
        assertEquals("Tab", GboardSettingsText.getInLanguage(labelRes, "en"));
    }

    @Test public void unavailableSettingsFallBackToTheDeviceLanguage() {
        GboardPatchesSettings.setStorage(ignored -> null);
        assertEquals("Copy", GboardEditingAccessPointsContribution.label(context, EditorAction.COPY));
    }

    private void useLanguage(String tag) {
        preferences.edit().putString(GboardPatchesSettings.PREF_KEY_SETTINGS_UI_LANGUAGE, tag).commit();
    }
}
