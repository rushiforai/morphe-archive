package dev.jason.gboardpatches.extension.toolbarroundchips;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
public final class GboardSmoothSuggestionsSettingsTest {
    private Context context;
    private SharedPreferences preferences;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        preferences = context.getSharedPreferences("smooth_suggestions_test", Context.MODE_PRIVATE);
        preferences.edit().clear().commit();
        GboardPatchesSettings.setStorage(ignored -> preferences);
        GboardToolbarRoundChipsSettings.invalidateCache();
    }

    @After
    public void tearDown() {
        GboardPatchesSettings.setStorage(null);
        GboardToolbarRoundChipsSettings.invalidateCache();
    }

    @Test
    public void defaultsToEnabledSoftWaveAndPersistsSelection() {
        assertTrue(GboardToolbarRoundChipsSettings.readSmoothSuggestionsEnabled(preferences));
        assertEquals(
                GboardToolbarRoundChipsSettings.SUGGESTION_STYLE_SOFT_WAVE,
                GboardToolbarRoundChipsSettings.readSmoothSuggestionsStyle(preferences));

        assertTrue(GboardToolbarRoundChipsSettings.writeSmoothSuggestionsEnabled(context, false));
        assertTrue(GboardToolbarRoundChipsSettings.writeSmoothSuggestionsStyle(
                context, GboardToolbarRoundChipsSettings.SUGGESTION_STYLE_TILT));

        assertFalse(GboardToolbarRoundChipsSettings.readSmoothSuggestionsEnabled(preferences));
        assertEquals(
                GboardToolbarRoundChipsSettings.SUGGESTION_STYLE_TILT,
                GboardToolbarRoundChipsSettings.readSmoothSuggestionsStyle(preferences));
    }

    @Test
    public void clampsStoredAndWrittenStylesToSupportedRange() {
        preferences.edit()
                .putInt(GboardToolbarRoundChipsSettings.PREF_KEY_SMOOTH_SUGGESTIONS_STYLE, -4)
                .commit();
        assertEquals(
                GboardToolbarRoundChipsSettings.SUGGESTION_STYLE_SOFT_WAVE,
                GboardToolbarRoundChipsSettings.readSmoothSuggestionsStyle(preferences));

        assertTrue(GboardToolbarRoundChipsSettings.writeSmoothSuggestionsStyle(context, 99));
        assertEquals(
                GboardToolbarRoundChipsSettings.SUGGESTION_STYLE_SLIDE,
                GboardToolbarRoundChipsSettings.readSmoothSuggestionsStyle(preferences));
    }

    @Test
    public void identifiesOnlyCandidateKeyTags() {
        assertTrue(GboardSmoothSuggestionsRuntime.hasCandidateTag(
                "gboard.for-candidate-key"));
        assertTrue(GboardSmoothSuggestionsRuntime.hasCandidateTag(
                "gboard.candidates-area"));
        assertFalse(GboardSmoothSuggestionsRuntime.hasCandidateTag("gboard.toolbar-key"));
        assertFalse(GboardSmoothSuggestionsRuntime.hasCandidateTag(new Object()));

        View view = new View(context);
        view.setTag("gboard.for-candidate-key");
        assertTrue(GboardSmoothSuggestionsRuntime.isCandidateView(view));
    }
}
