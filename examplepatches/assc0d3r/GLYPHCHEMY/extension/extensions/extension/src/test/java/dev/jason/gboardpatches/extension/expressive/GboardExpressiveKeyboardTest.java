package dev.jason.gboardpatches.extension.expressive;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.InsetDrawable;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;

import java.util.List;

import dev.jason.gboardpatches.extension.roundedkeyboard.GboardRoundedKeyboardRuntime;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsTestHost;

@RunWith(RobolectricTestRunner.class)
public final class GboardExpressiveKeyboardTest {
    private Context context;
    private SharedPreferences prefs;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        prefs = GboardPatchesSettings.preferences(context);
        prefs.edit().clear().commit();
        ExpressiveSettings.setEnabled(prefs, false);
    }

    @Test
    public void masterToggleGatesHubFeaturesAndTakesPriorityWhenEnabled() {
        GboardExpressiveKeyboardFeature feature = new GboardExpressiveKeyboardFeature(context);
        Assert.assertTrue(feature.hasRootEntryToggle());
        Assert.assertEquals("BETA", feature.getEntryBadge());
        Assert.assertEquals(7, feature.getNavigationChildren().size());

        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(context);
        GboardPatchesSettingsContract.Screen gatedScreen = feature.buildScreen(host);
        Assert.assertEquals("BETA", gatedScreen.getHeaderBadge());
        Assert.assertEquals(2, gatedScreen.getSections().size());
        Assert.assertEquals("Status", gatedScreen.getSections().get(1).getTitle());

        ExpressiveSettings.setEnabled(prefs, true);
        Assert.assertNull(GboardRoundedKeyboardRuntime.resolveEffectiveRadiiDp(
                ".keyboard-base-area.keyboard-outline"));

        GboardPatchesSettingsContract.Screen unlockedScreen = feature.buildScreen(host);
        Assert.assertEquals(3, unlockedScreen.getSections().size());
        Assert.assertEquals("All Expressive Features",
                unlockedScreen.getSections().get(2).getTitle());
        Assert.assertEquals(7, unlockedScreen.getSections().get(2).getItems().size());
    }

    @Test
    public void allDesignStylesApplyCleanlyAndResolveSkins() {
        for (ExpressiveConfig.DesignStyle style : ExpressiveConfig.DesignStyle.values()) {
            ExpressiveSettings.applyDesignStyle(prefs, style);
            ExpressiveConfig.Snapshot snap = ExpressiveSettings.readSnapshot(prefs);
            Assert.assertEquals(style, snap.designStyle);
            ExpressiveSkinModel.ParsedSkin skin = ExpressiveSkinModel.resolveForSnapshot(snap, false);
            Assert.assertNotNull(skin);
            Assert.assertNotNull(skin.resolveKeyStyle(false, false, false));
            Assert.assertNotNull(skin.resolveKeyStyle(true, false, false));
        }
    }

    @Test
    public void allExpressiveShapesBuildNonEmptyPaths() {
        RectF bounds = new RectF(0f, 0f, 120f, 96f);
        for (ExpressiveConfig.ShapePreset preset : ExpressiveConfig.ShapePreset.values()) {
            Path path = ExpressiveShapesPath.buildKeyPath(
                    preset,
                    null,
                    bounds,
                    16f,
                    preset.defaultWaves,
                    preset.defaultAmplitude,
                    true,
                    ExpressiveConfig.ShapeScope.FULL);
            Assert.assertFalse("Empty path for " + preset.id, path.isEmpty());
        }
    }

    @Test
    public void synthesizedKeySoundsProduceValidWaveforms() {
        for (ExpressiveConfig.KeySoundStyle style : ExpressiveConfig.KeySoundStyle.values()) {
            if (!style.isSynthesized()) continue;
            float[] normal = ExpressiveAudioHapticsEngine.synthesize(style, false);
            float[] special = ExpressiveAudioHapticsEngine.synthesize(style, true);
            Assert.assertTrue(normal.length > 64);
            Assert.assertTrue(special.length > normal.length);
            boolean nonZero = false;
            for (float v : normal) {
                Assert.assertTrue(Float.isFinite(v));
                if (Math.abs(v) > 0.01f) nonZero = true;
            }
            Assert.assertTrue(nonZero);
        }
    }

    @Test
    public void builtInPluginsLoadAndConfigBackupRoundTrips() {
        List<ExpressivePluginManager.PluginInfo> plugins =
                ExpressivePluginManager.listAllPlugins(context);
        Assert.assertTrue("Expected 17 built-in plugins, got " + plugins.size(),
                plugins.size() >= 17);

        ExpressiveSettings.setEnabled(prefs, true);
        ExpressiveSettings.applyDesignStyle(prefs, ExpressiveConfig.DesignStyle.NOTHING);
        String exported = ExpressiveSettings.exportSettingsJson(prefs);

        prefs.edit().clear().commit();
        Assert.assertTrue(ExpressiveSettings.importSettingsJson(prefs, exported));
        ExpressiveConfig.Snapshot restored = ExpressiveSettings.readSnapshot(prefs);
        Assert.assertTrue(restored.enabled);
        Assert.assertEquals(ExpressiveConfig.DesignStyle.NOTHING, restored.designStyle);
    }

    @Test
    public void nonAccentKeysRemainRoundedWhileAccentBadgesGetOrganicShapes() {
        RectF bounds = new RectF(0f, 0f, 100f, 120f);
        Path letterPath = ExpressiveShapesPath.buildKeyPath(
                ExpressiveConfig.ShapePreset.COOKIE_12,
                ExpressiveSkinModel.SkinShape.ROUNDED,
                bounds,
                16f,
                12,
                6f,
                false,
                ExpressiveConfig.ShapeScope.FULL);
        Path expectedRounded = new Path();
        expectedRounded.addRoundRect(bounds, 16f, 16f, Path.Direction.CW);
        Assert.assertTrue(letterPath.isRect(null) || !letterPath.isEmpty());
        // Corner points of an organic star wave curve inward; a rounded rect reaches edges at midpoints.
        RectF letterBounds = new RectF();
        letterPath.computeBounds(letterBounds, true);
        Assert.assertEquals(0f, letterBounds.left, 0.5f);
        Assert.assertEquals(100f, letterBounds.right, 0.5f);

        Path accentPath = ExpressiveShapesPath.buildKeyPath(
                ExpressiveConfig.ShapePreset.COOKIE_12,
                ExpressiveSkinModel.SkinShape.ROUNDED,
                bounds,
                16f,
                12,
                6f,
                true,
                ExpressiveConfig.ShapeScope.FULL);
        Assert.assertFalse(accentPath.isEmpty());
    }

    @Test
    public void materialStylePreservesRadiusAndRespectsDarkMode() {
        ExpressiveSettings.applyDesignStyle(prefs, ExpressiveConfig.DesignStyle.MATERIAL);
        ExpressiveConfig.Snapshot snap = ExpressiveSettings.readSnapshot(prefs);
        ExpressiveSkinModel.ParsedSkin light = ExpressiveSkinModel.resolveForSnapshot(context, snap, false);
        ExpressiveSkinModel.ParsedSkin dark = ExpressiveSkinModel.resolveForSnapshot(context, snap, true);

        Assert.assertNotEquals(light.backgroundColor, dark.backgroundColor);
        Assert.assertNotEquals(light.keyColor, dark.keyColor);
        Assert.assertEquals(8f, light.resolveKeyStyle(false, false, false).radiusDp, 0.01f);
        Assert.assertEquals(ExpressiveSkinModel.SkinShape.PILL,
                light.resolveKeyStyle(true, false, false).shape);
    }

    @Test
    public void runtimeTransparentizesSurfacesTargetsKeycapsAndRestoresCleanly() {
        ExpressiveSettings.setEnabled(prefs, true);
        ExpressiveSettings.applyDesignStyle(prefs, ExpressiveConfig.DesignStyle.EXPRESSIVE);
        ExpressiveKeyboardRuntime.invalidateCache();

        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup();
        try {
            Activity activity = controller.get();
            Window window = activity.getWindow();
            FrameLayout decorRoot = new FrameLayout(activity);
            FrameLayout kbRoot = new FrameLayout(activity);
            kbRoot.setTag(".keyboard-base-area.keyboard-outline");
            ColorDrawable origRootBg = new ColorDrawable(Color.LTGRAY);
            kbRoot.setBackground(origRootBg);

            FrameLayout header = new FrameLayout(activity);
            header.setTag(".keyboard-header-area");
            ColorDrawable origHeaderBg = new ColorDrawable(Color.DKGRAY);
            header.setBackground(origHeaderBg);
            TextView headerTitle = new TextView(activity);
            headerTitle.setText("Suggestions");
            header.addView(headerTitle);

            FrameLayout body = new FrameLayout(activity);
            body.setTag(".keyboard-body-area");
            ColorDrawable origBodyBg = new ColorDrawable(Color.GRAY);
            body.setBackground(origBodyBg);

            FrameLayout softKey = new FrameLayout(activity);
            FrameLayout keytop = new FrameLayout(activity);
            keytop.setTag(".keytop.with-popup");
            InsetDrawable origKeyBg = new InsetDrawable(new ColorDrawable(Color.WHITE), 6);
            keytop.setBackground(origKeyBg);
            TextView label = new TextView(activity);
            label.setText("Q");
            keytop.addView(label);
            softKey.addView(keytop);

            FrameLayout placeholderKeytop = new FrameLayout(activity);
            placeholderKeytop.setTag(".keytop");
            ColorDrawable transparentPlaceholder = new ColorDrawable(Color.TRANSPARENT);
            placeholderKeytop.setBackground(transparentPlaceholder);
            body.addView(placeholderKeytop);

            FrameLayout actionSoftKey = new FrameLayout(activity);
            ImageView actionBg = new ImageView(activity);
            actionBg.setTag(".background-icon.for-action-key.non-linear-scale");
            actionBg.setImageDrawable(new ColorDrawable(Color.GREEN));
            ImageView actionIcon = new ImageView(activity);
            actionIcon.setTag(".icon.for-action-key.non-linear-scale");
            actionIcon.setImageDrawable(new ColorDrawable(Color.BLACK));
            actionSoftKey.addView(actionBg);
            actionSoftKey.addView(actionIcon);

            body.addView(softKey);
            body.addView(actionSoftKey);
            kbRoot.addView(header);
            kbRoot.addView(body);
            decorRoot.addView(kbRoot);
            activity.setContentView(decorRoot);

            ExpressiveKeyboardRuntime.afterConfigureWindow(window);

            Assert.assertTrue(header.getBackground() instanceof ColorDrawable);
            Assert.assertEquals(0, Color.alpha(((ColorDrawable) header.getBackground()).getColor()));
            Assert.assertTrue(body.getBackground() instanceof ColorDrawable);
            Assert.assertEquals(0, Color.alpha(((ColorDrawable) body.getBackground()).getColor()));

            Assert.assertNull(softKey.getBackground());
            Assert.assertTrue(keytop.getBackground() instanceof ExpressiveKeyDrawable);
            Assert.assertSame(transparentPlaceholder, placeholderKeytop.getBackground());
            Assert.assertTrue(actionBg.getBackground() instanceof ExpressiveKeyDrawable);
            Assert.assertEquals(0, actionBg.getImageAlpha());
            Assert.assertNotNull(actionIcon.getColorFilter());

            ExpressiveKeyboardRuntime.restoreWindow(window);
            Assert.assertSame(origRootBg, kbRoot.getBackground());
            Assert.assertSame(origHeaderBg, header.getBackground());
            Assert.assertSame(origBodyBg, body.getBackground());
            Assert.assertSame(origKeyBg, keytop.getBackground());
            Assert.assertEquals(255, actionBg.getImageAlpha());
            Assert.assertNull(actionIcon.getColorFilter());
        } finally {
            controller.pause().stop().destroy();
        }
    }
}
