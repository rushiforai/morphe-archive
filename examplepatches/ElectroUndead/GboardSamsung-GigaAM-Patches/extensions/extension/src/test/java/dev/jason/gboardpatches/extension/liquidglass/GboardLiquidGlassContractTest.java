package dev.jason.gboardpatches.extension.liquidglass;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import dev.jason.gboardpatches.extension.frostedglass.GboardFrostedGlassSettings;
import dev.jason.gboardpatches.extension.keyeffects.GboardKeyEffectsSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsTestHost;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
public final class GboardLiquidGlassContractTest {
    @Test
    public void enablingLiquidGlassKeepsKeyEffectsAndCustomSoundsButDisablesFrostedAndAmoled() {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences prefs = GboardPatchesSettings.preferences(context);
        prefs.edit().clear().commit();

        GboardKeyEffectsSettings.writeEffectsMasterEnabled(context, true);
        GboardKeyEffectsSettings.writeCustomSoundEnabled(context, true);
        GboardFrostedGlassSettings.writeEnabled(context, true);
        Assert.assertTrue(GboardFrostedGlassSettings.readEnabled(prefs));
        Assert.assertFalse(GboardFrostedGlassSettings.readAmoledBlackEnabled(prefs));

        // Enabling AMOLED must disable Frosted Glass and Liquid Glass.
        GboardFrostedGlassSettings.writeAmoledBlackEnabled(context, true);
        Assert.assertTrue(GboardKeyEffectsSettings.isEffectsMasterEnabled(context));
        Assert.assertTrue(GboardKeyEffectsSettings.isCustomSoundEnabled(context));
        Assert.assertFalse(GboardFrostedGlassSettings.readEnabled(prefs));
        Assert.assertFalse(GboardLiquidGlassSettings.isEnabled(context));
        Assert.assertTrue(GboardFrostedGlassSettings.readAmoledBlackEnabled(prefs));

        // Enabling Liquid Glass must disable both Frosted Glass and AMOLED.
        Assert.assertTrue(GboardLiquidGlassSettings.writeEnabled(context, true));
        Assert.assertTrue(GboardLiquidGlassSettings.isEnabled(context));
        Assert.assertTrue(GboardKeyEffectsSettings.isEffectsMasterEnabled(context));
        Assert.assertFalse(GboardFrostedGlassSettings.readEnabled(prefs));
        Assert.assertFalse(GboardFrostedGlassSettings.readAmoledBlackEnabled(prefs));
        Assert.assertTrue(GboardKeyEffectsSettings.isCustomSoundEnabled(context));

        // Enabling Frosted Glass must disable both Liquid Glass and AMOLED.
        Assert.assertTrue(GboardFrostedGlassSettings.writeEnabled(context, true));
        Assert.assertTrue(GboardFrostedGlassSettings.readEnabled(prefs));
        Assert.assertFalse(GboardLiquidGlassSettings.isEnabled(context));
        Assert.assertFalse(GboardFrostedGlassSettings.readAmoledBlackEnabled(prefs));

        Assert.assertTrue(GboardLiquidGlassSettings.writeEnabled(context, true));
        Assert.assertTrue(GboardKeyEffectsSettings.writeEffectsMasterEnabled(context, true));
        Assert.assertTrue(GboardKeyEffectsSettings.isEffectsMasterEnabled(context));
        Assert.assertTrue(GboardLiquidGlassSettings.isEnabled(context));
    }

    @Test
    public void sliderValuesAreClampedAndResetRestoresDefaults() {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences prefs = GboardPatchesSettings.preferences(context);
        prefs.edit().clear().commit();

        GboardLiquidGlassSettings.writeEdgeIntensity(context, 999);
        GboardLiquidGlassSettings.writeTintIntensity(context, 1);
        GboardLiquidGlassSettings.writeDispersion(context, -50);
        GboardLiquidGlassSettings.writeDenseGrid(context, true);
        Assert.assertFalse(GboardLiquidGlassSettings.readPopupOpacityEnabled(prefs));
        GboardLiquidGlassSettings.writePopupOpacityEnabled(context, true);
        GboardLiquidGlassSettings.writePopupOpacity(context, 150);

        Assert.assertEquals(100, GboardLiquidGlassSettings.readEdgeIntensity(prefs));
        Assert.assertEquals(20, GboardLiquidGlassSettings.readTintIntensity(prefs));
        Assert.assertEquals(0, GboardLiquidGlassSettings.readDispersion(prefs));
        Assert.assertTrue(GboardLiquidGlassSettings.readDenseGrid(prefs));
        Assert.assertTrue(GboardLiquidGlassSettings.readPopupOpacityEnabled(prefs));
        Assert.assertEquals(100, GboardLiquidGlassSettings.readPopupOpacity(prefs));

        GboardLiquidGlassSettings.resetToDefaults(context);
        Assert.assertEquals(GboardLiquidGlassSettings.DEFAULT_EDGE_INTENSITY,
                GboardLiquidGlassSettings.readEdgeIntensity(prefs));
        Assert.assertEquals(GboardLiquidGlassSettings.DEFAULT_TINT_INTENSITY,
                GboardLiquidGlassSettings.readTintIntensity(prefs));
        Assert.assertEquals(GboardLiquidGlassSettings.DEFAULT_DISPERSION,
                GboardLiquidGlassSettings.readDispersion(prefs));
        Assert.assertEquals(GboardLiquidGlassSettings.DEFAULT_DENSE_GRID,
                GboardLiquidGlassSettings.readDenseGrid(prefs));
        Assert.assertFalse(GboardLiquidGlassSettings.readPopupOpacityEnabled(prefs));
        Assert.assertEquals(GboardLiquidGlassSettings.DEFAULT_POPUP_OPACITY,
                GboardLiquidGlassSettings.readPopupOpacity(prefs));

        GboardLiquidGlassSettingsFeature feature = new GboardLiquidGlassSettingsFeature(context);
        GboardPatchesSettingsContract.Screen screen =
                feature.buildScreen(new GboardPatchesSettingsTestHost(context));
        Assert.assertEquals(1, screen.getSections().size());
        Assert.assertEquals(18, screen.getSections().get(0).getItems().size());
    }

    @Test
    public void keyDrawableModeSettersDoNotInvalidateWhenStateIsUnchanged() {
        Context context = RuntimeEnvironment.getApplication();
        android.view.View host = new android.view.View(context);
        host.layout(0, 0, 100, 80);
        GboardLiquidGlassKeyDrawable drawable = new GboardLiquidGlassKeyDrawable(
                host, host, true, false, false, 92, 78, 64, false, false);
        drawable.setBounds(0, 0, 100, 80);

        final int[] invalidations = {0};
        drawable.setCallback(new android.graphics.drawable.Drawable.Callback() {
            @Override
            public void invalidateDrawable(android.graphics.drawable.Drawable who) {
                invalidations[0]++;
            }

            @Override
            public void scheduleDrawable(android.graphics.drawable.Drawable who, Runnable what, long when) {
            }

            @Override
            public void unscheduleDrawable(android.graphics.drawable.Drawable who, Runnable what) {
            }
        });

        drawable.setPanelMode(28f);
        Assert.assertEquals(1, invalidations[0]);
        drawable.setPanelMode(28f);
        drawable.setPanelMode(28f);
        Assert.assertEquals("Repeated setPanelMode with same radius must not invalidate", 1, invalidations[0]);

        drawable.setAccessPointItemMode(28f);
        Assert.assertEquals(2, invalidations[0]);
        drawable.setAccessPointItemMode(28f);
        Assert.assertEquals("Repeated setAccessPointItemMode must not invalidate", 2, invalidations[0]);

        drawable.setRoundAccentMode(0);
        Assert.assertEquals(3, invalidations[0]);
        drawable.setRoundAccentMode(0);
        drawable.setRoundAccentMode(0);
        Assert.assertEquals("Repeated setRoundAccentMode must not invalidate", 3, invalidations[0]);

        drawable.setPopupPanelMode(24f);
        Assert.assertEquals(4, invalidations[0]);
        drawable.setPopupPanelMode(24f);
        Assert.assertEquals("Repeated setPopupPanelMode must not invalidate", 4, invalidations[0]);
    }

    @Test
    public void onWindowHiddenStopsTiltAndAnimationsCleanly() {
        Context context = RuntimeEnvironment.getApplication();
        GboardLiquidGlassRuntime.onWindowShown(context);
        GboardLiquidGlassRuntime.onWindowHidden(context);
        Assert.assertFalse(GboardLiquidGlassShader.shaderBroken);
    }
}
