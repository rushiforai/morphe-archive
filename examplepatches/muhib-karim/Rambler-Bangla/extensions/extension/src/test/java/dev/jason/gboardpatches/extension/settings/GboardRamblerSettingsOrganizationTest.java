package dev.jason.gboardpatches.extension.settings;

import android.app.Activity;
import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dev.jason.gboardpatches.extension.keyboard.GboardAmoledDarkKeyboardSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardAtMentionSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardKeyboardAppearanceSettingsGroupFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardLauncherIconSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardRamblerEnhancementsSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardRamblerKeyboardPrefs;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class GboardRamblerSettingsOrganizationTest {
    private Application app;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        SharedPreferences prefs = GboardRamblerKeyboardPrefs.preferencesOrNull(app);
        if (prefs != null) {
            prefs.edit().clear().commit();
        }
    }

    @Test
    public void registryHasNoDuplicateFeaturesAndPlacesMovedFeaturesInCorrectSections() {
        List<GboardPatchesSettingsContract.Feature> roots =
                GboardPatchesSettingsFeatureRegistry.allFeatures(app);
        Set<String> seenClasses = new HashSet<String>();
        collectUniqueFeatureClasses(roots, seenClasses);

        Assert.assertFalse(
                "AMOLED must not be registered directly at root",
                containsDirectClass(roots, GboardAmoledDarkKeyboardSettingsFeature.class));
        Assert.assertTrue(
                "AMOLED must be nested under Appearance & Theme",
                seenClasses.contains(GboardAmoledDarkKeyboardSettingsFeature.class.getName()));

        GboardKeyboardAppearanceSettingsGroupFeature appearance =
                findFirst(roots, GboardKeyboardAppearanceSettingsGroupFeature.class);
        Assert.assertNotNull(appearance);
        List<GboardPatchesSettingsContract.Feature> appearanceChildren =
                appearance.getNavigationChildren();
        Assert.assertFalse(appearanceChildren.isEmpty());
        Assert.assertTrue(
                "AMOLED must be the first child of Appearance & Theme",
                appearanceChildren.get(0) instanceof GboardAmoledDarkKeyboardSettingsFeature);

        GboardLauncherIconSettingsFeature launcher =
                findFirst(roots, GboardLauncherIconSettingsFeature.class);
        Assert.assertNotNull(launcher);
        Assert.assertEquals(
                GboardPatchesSettingsContract.ROOT_SECTION_SYSTEM,
                launcher.getRootSectionKey());

        GboardRamblerEnhancementsSettingsFeature ramblerHub =
                findFirst(roots, GboardRamblerEnhancementsSettingsFeature.class);
        Assert.assertNotNull(ramblerHub);
        Assert.assertEquals(
                GboardPatchesSettingsContract.ROOT_SECTION_VOICE_INPUT,
                ramblerHub.getRootSectionKey());
        List<GboardPatchesSettingsContract.Feature> voiceSectionFeatures =
                new ArrayList<GboardPatchesSettingsContract.Feature>();
        for (GboardPatchesSettingsContract.Feature feature : roots) {
            if (GboardPatchesSettingsContract.ROOT_SECTION_VOICE_INPUT.equals(
                    feature.getRootSectionKey())) {
                voiceSectionFeatures.add(feature);
            }
        }
        Assert.assertSame(
                "Rambler Hub must appear first under Voice & Smart Input",
                ramblerHub,
                voiceSectionFeatures.get(0));
    }

    @Test
    public void ramblerHubCommandsDispatchExplicitPackageScopedIntentsForAllSixSections() {
        GboardRamblerEnhancementsSettingsFeature feature =
                new GboardRamblerEnhancementsSettingsFeature(app);
        Assert.assertTrue(feature.isAvailable(app));

        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(app);
        GboardPatchesSettingsContract.Screen screen = feature.buildScreen(host);
        List<GboardPatchesSettingsContract.Row> rows = screen.getRows();
        Assert.assertEquals(6, rows.size());
        Assert.assertEquals("Instructions & App Rules", rows.get(4).getTitle().toString());
        Assert.assertEquals(
                "Manage per-app custom instructions and automatic rules.",
                rows.get(4).getSummary().toString());
        Assert.assertEquals("App Updates (OTA)", rows.get(5).getTitle().toString());
        Assert.assertEquals(
                "Check for Rambler Bangla releases and install verified updates.",
                rows.get(5).getSummary().toString());

        String[] expectedSections = {
                "",
                "bangla",
                "playground",
                "waveform",
                "custom_instructions",
                "updates"
        };
        for (int index = 0; index < expectedSections.length; index++) {
            Assert.assertTrue(rows.get(index) instanceof GboardPatchesSettingsContract.CommandRow);
            ((GboardPatchesSettingsContract.CommandRow) rows.get(index)).getAction().run();
            Intent started = Shadows.shadowOf(app).getNextStartedActivity();
            Assert.assertNotNull("Missing launched intent for section " + expectedSections[index],
                    started);
            Assert.assertEquals(
                    GboardRamblerKeyboardPrefs.ACTION_OPEN_RAMBLER_SETTINGS,
                    started.getAction());
            Assert.assertEquals(app.getPackageName(), started.getPackage());
            Assert.assertEquals(
                    new ComponentName(
                            app.getPackageName(),
                            GboardRamblerKeyboardPrefs.RAMBLER_ENHANCEMENTS_ACTIVITY_CLASS),
                    started.getComponent());
            Assert.assertEquals(
                    expectedSections[index],
                    started.getStringExtra(GboardRamblerKeyboardPrefs.EXTRA_RAMBLER_SECTION));
            Assert.assertTrue(
                    "Non-Activity context must include FLAG_ACTIVITY_NEW_TASK",
                    (started.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
        }
    }

    @Test
    public void ramblerSectionIntentOmitsNewTaskForActivityAndFailsClosedForNullContext() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        Intent activityIntent = GboardRamblerKeyboardPrefs.buildRamblerSectionIntent(
                activity, "personalized_strip");
        Assert.assertEquals(
                GboardRamblerKeyboardPrefs.ACTION_OPEN_RAMBLER_SETTINGS,
                activityIntent.getAction());
        Assert.assertEquals(activity.getPackageName(), activityIntent.getPackage());
        Assert.assertEquals(
                "personalized_strip",
                activityIntent.getStringExtra(GboardRamblerKeyboardPrefs.EXTRA_RAMBLER_SECTION));
        Assert.assertFalse(
                activityIntent.getBooleanExtra(GboardRamblerKeyboardPrefs.EXTRA_OPEN_MANAGER, false));
        Assert.assertEquals(0, activityIntent.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK);

        Intent openManagerIntent = GboardRamblerKeyboardPrefs.buildRamblerSectionIntent(
                activity, "personalized_strip", true);
        Assert.assertTrue(openManagerIntent.getBooleanExtra(
                GboardRamblerKeyboardPrefs.EXTRA_OPEN_MANAGER, false));

        Assert.assertFalse(GboardRamblerKeyboardPrefs.openRamblerSection(null, "bangla"));
        Assert.assertFalse(GboardRamblerKeyboardPrefs.openRamblerSection(null, "bangla", true));
    }

    @Test
    public void personalizedStripControlsPersistTogglesAndLaunchStripManager() {
        Assert.assertTrue(GboardRamblerKeyboardPrefs.readAtMentionsEnabled(app));
        Assert.assertTrue(GboardRamblerKeyboardPrefs.readHashtagsEnabled(app));
        Assert.assertTrue(GboardRamblerKeyboardPrefs.readStripMacrosEnabled(app));

        GboardAtMentionSettingsFeature feature = new GboardAtMentionSettingsFeature(app);
        Assert.assertEquals("Personalized Strip (@, /, #, Emails)", feature.getEntryTitle());
        Assert.assertTrue(feature.showRootEntryToggle());

        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(app);
        GboardPatchesSettingsContract.Screen screen = feature.buildScreen(host);
        Assert.assertEquals(2, screen.getSections().size());

        List<GboardPatchesSettingsContract.Row> stripRows = screen.getSections().get(0).getItems();
        Assert.assertEquals(6, stripRows.size());
        Assert.assertTrue(stripRows.get(0) instanceof GboardPatchesSettingsContract.ToggleRow);
        Assert.assertTrue(stripRows.get(1) instanceof GboardPatchesSettingsContract.ToggleRow);
        Assert.assertTrue(stripRows.get(2) instanceof GboardPatchesSettingsContract.ToggleRow);
        Assert.assertTrue(stripRows.get(3) instanceof GboardPatchesSettingsContract.CommandRow);
        Assert.assertTrue(stripRows.get(4) instanceof GboardPatchesSettingsContract.CommandRow);
        Assert.assertTrue(stripRows.get(5) instanceof GboardPatchesSettingsContract.DangerRow);

        GboardPatchesSettingsContract.ToggleRow hashtagsToggle =
                (GboardPatchesSettingsContract.ToggleRow) stripRows.get(1);
        GboardPatchesSettingsContract.ToggleRow macrosToggle =
                (GboardPatchesSettingsContract.ToggleRow) stripRows.get(2);
        Assert.assertTrue(hashtagsToggle.isEnabled());
        Assert.assertTrue(hashtagsToggle.isChecked());
        Assert.assertTrue(macrosToggle.isEnabled());
        Assert.assertTrue(macrosToggle.isChecked());
        Assert.assertTrue(macrosToggle.getTitle().toString().contains("/bdate"));
        Assert.assertTrue(macrosToggle.getSummary().toString().contains("/bdate"));

        hashtagsToggle.getToggleAction().accept(false);
        macrosToggle.getToggleAction().accept(false);
        Assert.assertFalse(GboardRamblerKeyboardPrefs.readHashtagsEnabled(app));
        Assert.assertFalse(GboardRamblerKeyboardPrefs.readStripMacrosEnabled(app));

        GboardPatchesSettingsContract.CommandRow manageRow =
                (GboardPatchesSettingsContract.CommandRow) stripRows.get(3);
        Assert.assertEquals(
                "Manage saved entries, pins & /snippets",
                manageRow.getTitle().toString());
        manageRow.getAction().run();
        Intent started = Shadows.shadowOf(app).getNextStartedActivity();
        Assert.assertNotNull(started);
        Assert.assertEquals(
                GboardRamblerKeyboardPrefs.ACTION_OPEN_RAMBLER_SETTINGS,
                started.getAction());
        Assert.assertEquals(
                "personalized_strip",
                started.getStringExtra(GboardRamblerKeyboardPrefs.EXTRA_RAMBLER_SECTION));
        Assert.assertTrue(
                "Manage row must pass open_manager=true",
                started.getBooleanExtra(GboardRamblerKeyboardPrefs.EXTRA_OPEN_MANAGER, false));

        // Disabling master toggle disables dependent Strip 2.0 toggles cleanly.
        ((GboardPatchesSettingsContract.ToggleRow) stripRows.get(0))
                .getToggleAction().accept(false);
        Assert.assertFalse(GboardRamblerKeyboardPrefs.readAtMentionsEnabled(app));
        GboardPatchesSettingsContract.Screen disabledScreen = feature.buildScreen(host);
        List<GboardPatchesSettingsContract.Row> disabledRows =
                disabledScreen.getSections().get(0).getItems();
        Assert.assertFalse(disabledRows.get(1).isEnabled());
        Assert.assertFalse(disabledRows.get(2).isEnabled());
    }

    @Test
    public void setLauncherIconHiddenDoesNotPersistPrefWhenPackageManagerFails() {
        Assert.assertFalse(GboardRamblerKeyboardPrefs.setLauncherIconHidden(null, true));

        Context failingCtx = new android.content.ContextWrapper(app) {
            @Override
            public android.content.pm.PackageManager getPackageManager() {
                throw new SecurityException("simulated PackageManager failure");
            }
        };
        Assert.assertFalse(GboardRamblerKeyboardPrefs.setLauncherIconHidden(failingCtx, true));
        SharedPreferences prefs = GboardRamblerKeyboardPrefs.preferencesOrNull(app);
        Assert.assertNotNull(prefs);
        Assert.assertFalse(
                "PREF_KEY_HIDE_LAUNCHER_ICON must not be written when PM fails",
                prefs.contains(GboardRamblerKeyboardPrefs.PREF_KEY_HIDE_LAUNCHER_ICON));
    }

    private static void collectUniqueFeatureClasses(
            List<GboardPatchesSettingsContract.Feature> features,
            Set<String> seenClasses) {
        for (GboardPatchesSettingsContract.Feature feature : features) {
            String className = feature.getClass().getName();
            Assert.assertTrue("Duplicate feature class in settings tree: " + className,
                    seenClasses.add(className));
            collectUniqueFeatureClasses(feature.getNavigationChildren(), seenClasses);
        }
    }

    private static boolean containsDirectClass(
            List<GboardPatchesSettingsContract.Feature> features,
            Class<?> targetClass) {
        for (GboardPatchesSettingsContract.Feature feature : features) {
            if (targetClass.isInstance(feature)) {
                return true;
            }
        }
        return false;
    }

    private static <T> T findFirst(
            List<GboardPatchesSettingsContract.Feature> features,
            Class<T> targetClass) {
        for (GboardPatchesSettingsContract.Feature feature : features) {
            if (targetClass.isInstance(feature)) {
                return targetClass.cast(feature);
            }
        }
        return null;
    }
}
