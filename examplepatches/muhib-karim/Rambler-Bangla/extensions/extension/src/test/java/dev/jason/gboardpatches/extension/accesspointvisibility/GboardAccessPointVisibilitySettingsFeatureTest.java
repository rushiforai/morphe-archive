package dev.jason.gboardpatches.extension.accesspointvisibility;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.List;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsTestHost;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class) @Config(sdk = 33, manifest = Config.NONE)
public final class GboardAccessPointVisibilitySettingsFeatureTest {
    @Test public void togglingOneRowPersistsOnlyThatTokenAndRefreshes() {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences prefs = GboardPatchesSettings.preferences(context);
        prefs.edit().remove(GboardAccessPointVisibilityRuntime.PREF_KEY_HIDDEN_TOKENS).commit();
        GboardAccessPointVisibilitySettingsFeature feature = new GboardAccessPointVisibilitySettingsFeature(context);
        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(context);
        GboardPatchesSettingsContract.Screen screen = feature.buildScreen(host);
        GboardPatchesSettingsContract.ToggleRow webSearch = null;
        for (GboardPatchesSettingsContract.Row row : screen.getRows()) {
            if (row instanceof GboardPatchesSettingsContract.ToggleRow toggle && "Web Search".equals(toggle.getTitle().toString())) webSearch = toggle;
        }
        assertTrue("Web Search toggle missing", webSearch != null);
        assertTrue(webSearch.isChecked());
        webSearch.getToggleAction().accept(false);
        assertTrue(GboardAccessPointVisibilityRuntime.isHidden(prefs, "web_search"));
        assertTrue(host.getRefreshCount() >= 1);
        GboardPatchesSettingsContract.Screen rebuilt = feature.buildScreen(host);
        for (GboardPatchesSettingsContract.Row row : rebuilt.getRows()) {
            if (row instanceof GboardPatchesSettingsContract.ToggleRow toggle && "Web Search".equals(toggle.getTitle().toString())) assertFalse(toggle.isChecked());
        }
        prefs.edit().remove(GboardAccessPointVisibilityRuntime.PREF_KEY_HIDDEN_TOKENS).commit();
    }
}
