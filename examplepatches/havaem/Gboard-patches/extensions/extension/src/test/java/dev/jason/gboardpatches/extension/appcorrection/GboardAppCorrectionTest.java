package dev.jason.gboardpatches.extension.appcorrection;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.inputmethod.EditorInfo;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.List;

import dev.jason.gboardpatches.extension.appsuggestions.GboardAppSuggestionsRuntime;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsTestHost;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public final class GboardAppCorrectionTest {
    @Test public void onlyAppsPickedOnTheSettingsPageLoseAutocorrect() {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        assertFalse(GboardAppCorrectionRuntime.isOff(null));
        assertFalse(GboardAppCorrectionRuntime.isOff(new EditorInfo()));
        // Typing in an app also offers it in the picker.
        assertFalse(GboardAppCorrectionRuntime.isOff(editor("com.termux")));

        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(context) {
            @Override public void showMultiChoiceDialog(String title, String[] labels,
                    String[] values, boolean[] initiallySelected, String positiveLabel,
                    GboardPatchesSettingsContract.StringListConsumer valueConsumer) {
                assertEquals(List.of("com.termux"), List.of(values));
                valueConsumer.accept(List.of(values));
            }
        };
        ((GboardPatchesSettingsContract.ActionRow) new GboardAppCorrectionSettingsFeature(context)
                .buildScreen(host).getRows().get(1)).getAction().run();
        assertTrue(GboardAppCorrectionRuntime.isOff(editor("com.termux")));
        assertFalse(GboardAppCorrectionRuntime.isOff(editor("com.notes")));
        assertTrue("Suggestions stay", GboardAppSuggestionsRuntime.filter(
                editor("com.termux"), true));

        preferences.edit().putBoolean(
                GboardAppCorrectionRuntime.APPS.enabledKey, false).commit();
        assertFalse(GboardAppCorrectionRuntime.isOff(editor("com.termux")));
    }

    private static EditorInfo editor(String packageName) {
        EditorInfo editor = new EditorInfo();
        editor.packageName = packageName;
        return editor;
    }
}
