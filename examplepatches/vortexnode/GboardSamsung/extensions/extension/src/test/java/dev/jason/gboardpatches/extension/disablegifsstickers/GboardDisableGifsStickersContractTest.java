package dev.jason.gboardpatches.extension.disablegifsstickers;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
public final class GboardDisableGifsStickersContractTest {
    @Test
    public void flagOverridesDisableGifAndStickerSuggestionsWhenEnabled() {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences prefs = GboardPatchesSettings.preferences(context);
        prefs.edit().clear().commit();

        Assert.assertFalse(GboardDisableGifsStickersSettings.DEFAULT_ENABLED);
        Assert.assertSame(Boolean.TRUE, GboardDisableGifsStickersRuntime.applyFlagValue(
                "enable_sticker_predictions_while_typing", Boolean.TRUE, prefs));

        GboardDisableGifsStickersSettings.writeEnabled(prefs, true);
        Assert.assertSame(Boolean.FALSE, GboardDisableGifsStickersRuntime.applyFlagValue(
                "enable_sticker_predictions_while_typing", Boolean.TRUE, prefs));
        Assert.assertSame(Boolean.FALSE, GboardDisableGifsStickersRuntime.applyFlagValue(
                "enable_contextual_gif_search_query_suggestion", Boolean.TRUE, prefs));
        Assert.assertSame(Boolean.TRUE, GboardDisableGifsStickersRuntime.applyFlagValue(
                "hide_custom_sticker_tab", Boolean.FALSE, prefs));
        Assert.assertSame(Boolean.TRUE, GboardDisableGifsStickersRuntime.applyFlagValue(
                "unrelated_flag", Boolean.TRUE, prefs));

        GboardDisableGifsStickersSettings.writeEnabled(prefs, false);
        Assert.assertSame(Boolean.TRUE, GboardDisableGifsStickersRuntime.applyFlagValue(
                "enable_sticker_predictions_while_typing", Boolean.TRUE, prefs));
        Assert.assertSame(Boolean.FALSE, GboardDisableGifsStickersRuntime.applyFlagValue(
                "hide_custom_sticker_tab", Boolean.FALSE, prefs));
    }

    @Test
    public void policyIdentifiesHiddenAccessPointsAndExpressionTabs() {
        Assert.assertTrue(GboardDisableGifsStickersPolicy.isHiddenAccessPoint("gif_search"));
        Assert.assertTrue(GboardDisableGifsStickersPolicy.isHiddenAccessPoint("sticker"));
        Assert.assertFalse(GboardDisableGifsStickersPolicy.isHiddenAccessPoint("clipboard"));

        Assert.assertTrue(GboardDisableGifsStickersPolicy.isHiddenExpressionTab("gif_search_result"));
        Assert.assertTrue(GboardDisableGifsStickersPolicy.isHiddenExpressionTab("sticker_search_result"));
        Assert.assertFalse(GboardDisableGifsStickersPolicy.isHiddenExpressionTab("smiley"));
        Assert.assertFalse(GboardDisableGifsStickersPolicy.isHiddenExpressionTab("emoticon"));
    }

    @Test
    public void settingsFeatureBuildsToggleScreenAndMarksRestartKey() {
        Context context = RuntimeEnvironment.getApplication();
        GboardDisableGifsStickersSettingsFeature feature =
                new GboardDisableGifsStickersSettingsFeature(context);
        GboardPatchesSettingsContract.Screen screen =
                feature.buildScreenForState(true, enabled -> { });
        Assert.assertFalse(screen.getSections().isEmpty());
        GboardPatchesSettingsContract.ToggleRow row =
                (GboardPatchesSettingsContract.ToggleRow) screen.getSections().get(0).getItems().get(0);
        Assert.assertEquals(
                GboardDisableGifsStickersSettings.PREF_KEY_ENABLED,
                row.getRestartKey());
    }

    @Test
    public void perTabBlockingSeparatesGifsAndStickersIndependently() {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences prefs = GboardPatchesSettings.preferences(context);
        prefs.edit().clear().commit();
        GboardDisableGifsStickersSettings.writeEnabled(prefs, true);

        java.util.Set<String> onlyGifHidden = java.util.Collections.singleton("gif_search_result");
        Assert.assertSame(Boolean.FALSE, GboardDisableGifsStickersRuntime.applyFlagValue(
                "enable_tenor_trending_gifs", Boolean.TRUE, prefs, onlyGifHidden));
        Assert.assertSame(Boolean.TRUE, GboardDisableGifsStickersRuntime.applyFlagValue(
                "enable_sticker_predictions_while_typing", Boolean.TRUE, prefs, onlyGifHidden));
        Assert.assertTrue(GboardDisableGifsStickersPolicy.isHiddenAccessPoint("gif_search", true, false));
        Assert.assertFalse(GboardDisableGifsStickersPolicy.isHiddenAccessPoint("sticker", true, false));

        java.util.Set<String> onlyStickerHidden = java.util.Collections.singleton("sticker_search_result");
        Assert.assertSame(Boolean.TRUE, GboardDisableGifsStickersRuntime.applyFlagValue(
                "enable_tenor_trending_gifs", Boolean.TRUE, prefs, onlyStickerHidden));
        Assert.assertSame(Boolean.FALSE, GboardDisableGifsStickersRuntime.applyFlagValue(
                "enable_sticker_predictions_while_typing", Boolean.TRUE, prefs, onlyStickerHidden));
        Assert.assertSame(Boolean.TRUE, GboardDisableGifsStickersRuntime.applyFlagValue(
                "hide_custom_sticker_tab", Boolean.FALSE, prefs, onlyStickerHidden));
    }

    @Test
    public void legacyDisableGifsStickersMigratesHiddenTabsWithoutDataLoss() {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences mainPrefs = GboardPatchesSettings.preferences(context);
        mainPrefs.edit().clear().commit();
        dev.jason.gboardpatches.extension.symbolfooter.GboardSymbolFooterOrderSettings
                .preferences(context).edit().clear().commit();

        GboardDisableGifsStickersSettings.writeEnabled(mainPrefs, true);
        java.util.Set<String> migrated =
                dev.jason.gboardpatches.extension.symbolfooter.GboardSymbolFooterOrderSettings
                        .readHiddenTabs(context);
        Assert.assertTrue(migrated.contains("gif_search_result"));
        Assert.assertTrue(migrated.contains("sticker_search_result"));
        Assert.assertFalse(migrated.contains("smiley"));
    }
}
