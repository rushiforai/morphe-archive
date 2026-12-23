package dev.jason.gboardpatches.extension.appsuggestions;

import static org.junit.Assert.assertArrayEquals;

import android.content.Context;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.LinkedHashMap;
import java.util.Map;

import dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsTestHost;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public final class GboardAppSuggestionsSettingsFeatureTest {
    @Test public void packageNamesShowOnlyForAppsWithTheSameName() {
        Context context = RuntimeEnvironment.getApplication();
        Map<String, String> recent = new LinkedHashMap<>();
        recent.put("com.termux", "Termux");
        recent.put("com.a", "Notes");
        recent.put("com.b", "Notes");
        GboardPatchesSettings.preferencesOrNull(context).edit().putString(
                GboardAppSuggestionsRuntime.PREF_RECENT_APPS,
                GboardManualIncognitoSettings.encodeApps(recent)).commit();
        String[][] shown = new String[1][];
        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(context) {
            @Override public void showMultiChoiceDialog(String title, String[] labels,
                    String[] values, boolean[] initiallySelected, String positiveLabel,
                    GboardPatchesSettingsContract.StringListConsumer valueConsumer) {
                shown[0] = labels;
            }
        };
        ((GboardPatchesSettingsContract.ActionRow) new GboardAppSuggestionsSettingsFeature(context)
                .buildScreen(host).getRows().get(1)).getAction().run();
        assertArrayEquals(new String[] {"Termux", "Notes\ncom.a", "Notes\ncom.b"}, shown[0]);
    }
}
