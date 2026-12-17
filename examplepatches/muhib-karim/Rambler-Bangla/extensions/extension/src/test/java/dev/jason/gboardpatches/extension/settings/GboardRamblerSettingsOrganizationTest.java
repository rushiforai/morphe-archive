package dev.jason.gboardpatches.extension.settings;

import android.app.Activity;
import android.app.Application;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;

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

import dev.jason.gboardpatches.extension.developeroptions.GboardDeveloperOptionsSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardAmoledDarkKeyboardSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardAtMentionSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardBluetoothAudioLatencySettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardFloatingVoiceToolbarSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardRamblerCustomInstructionsSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardHelpFeedbackSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardKeyboardAppearanceSettingsGroupFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardKeyboardToolsSettingsGroupFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardLauncherIconSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardRamblerEnhancementsSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardRamblerKeyboardPrefs;
import dev.jason.gboardpatches.extension.keyboard.GboardRamblerUpdatesSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardRowSwipeUndoSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardWaveformAnimationSettingsFeature;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSettingsFeature;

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
        SharedPreferences waveformPrefs = GboardRamblerKeyboardPrefs.waveformPreferencesOrNull(app);
        if (waveformPrefs != null) {
            waveformPrefs.edit().clear().commit();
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

        GboardKeyboardToolsSettingsGroupFeature tools =
                findFirst(roots, GboardKeyboardToolsSettingsGroupFeature.class);
        Assert.assertNotNull(tools);
        List<GboardPatchesSettingsContract.Feature> toolsChildren =
                tools.getNavigationChildren();
        Assert.assertTrue(toolsChildren.size() >= 2);
        Assert.assertTrue(
                "Top Row Swipe must be first under Keyboard Tools",
                toolsChildren.get(0) instanceof GboardTopRowSwipeSettingsFeature);
        Assert.assertTrue(
                "Row 2 & 3 Swipe Undo & Redo must sit right under Top Row Swipe",
                toolsChildren.get(1) instanceof GboardRowSwipeUndoSettingsFeature);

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
                "Rambler Hub must appear first under Rambler & Voice",
                ramblerHub,
                voiceSectionFeatures.get(0));
        GboardFloatingVoiceToolbarSettingsFeature floatingVoice =
                findFirst(roots, GboardFloatingVoiceToolbarSettingsFeature.class);
        Assert.assertNotNull(floatingVoice);
        Assert.assertSame(
                "Floating Voice Toolbar & Orb must sit right below Rambler Hub",
                floatingVoice,
                voiceSectionFeatures.get(1));
        GboardWaveformAnimationSettingsFeature waveform =
                findFirst(roots, GboardWaveformAnimationSettingsFeature.class);
        Assert.assertNotNull(waveform);
        Assert.assertSame(
                "Waveform & Orb Animations must sit right below Floating Voice Toolbar & Orb",
                waveform,
                voiceSectionFeatures.get(2));

        List<GboardPatchesSettingsContract.Feature> systemSectionFeatures =
                new ArrayList<GboardPatchesSettingsContract.Feature>();
        for (GboardPatchesSettingsContract.Feature feature : roots) {
            if (GboardPatchesSettingsContract.ROOT_SECTION_SYSTEM.equals(
                    feature.getRootSectionKey())) {
                systemSectionFeatures.add(feature);
            }
        }
        GboardRamblerUpdatesSettingsFeature updates =
                findFirst(roots, GboardRamblerUpdatesSettingsFeature.class);
        GboardHelpFeedbackSettingsFeature helpFeedback =
                findFirst(roots, GboardHelpFeedbackSettingsFeature.class);
        GboardDeveloperOptionsSettingsFeature devOptions =
                findFirst(roots, GboardDeveloperOptionsSettingsFeature.class);
        Assert.assertNotNull(updates);
        Assert.assertNotNull(helpFeedback);
        Assert.assertNotNull(devOptions);
        int updatesIndex = systemSectionFeatures.indexOf(updates);
        int helpIndex = systemSectionFeatures.indexOf(helpFeedback);
        int devIndex = systemSectionFeatures.indexOf(devOptions);
        Assert.assertEquals(
                "Help & feedback must sit directly below App Updates",
                updatesIndex + 1,
                helpIndex);
        Assert.assertEquals(
                "Developer options must sit directly below Help & feedback",
                helpIndex + 1,
                devIndex);
    }

    @Test
    public void rootScreenPlacesRamblerAndVoiceSectionFirstWhenPresent() {
        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(app);
        GboardPatchesSettingsContract.Screen rootScreen =
                GboardPatchesSettingsActivity.createRootScreen(
                        host,
                        GboardPatchesSettingsFeatureRegistry.allFeatures(app),
                        "muhib-karim",
                        "40.3.0",
                        () -> {
                        },
                        () -> {
                        });

        List<GboardPatchesSettingsContract.Section> sections = rootScreen.getSections();
        Assert.assertEquals(4, sections.size());
        Assert.assertEquals("Rambler & Voice", sections.get(0).getTitle());
        Assert.assertEquals("Keyboard", sections.get(1).getTitle());
        Assert.assertEquals("Clipboard & Sharing", sections.get(2).getTitle());
        Assert.assertEquals("System & Preferences", sections.get(3).getTitle());

        List<GboardPatchesSettingsContract.Row> voiceRows = sections.get(0).getItems();
        Assert.assertTrue(voiceRows.size() >= 3);
        Assert.assertEquals("Rambler Bangla & Voice", voiceRows.get(0).getTitle().toString());
        Assert.assertEquals(
                "Floating Voice Toolbar & Orb", voiceRows.get(1).getTitle().toString());
        Assert.assertEquals("Waveform & Orb Animations", voiceRows.get(2).getTitle().toString());
        Assert.assertEquals("Custom Instructions", voiceRows.get(3).getTitle().toString());

        List<GboardPatchesSettingsContract.Row> systemRows = sections.get(3).getItems();
        GboardPatchesSettingsContract.NavigationRow helpRow = null;
        for (GboardPatchesSettingsContract.Row row : systemRows) {
            if (row instanceof GboardPatchesSettingsContract.NavigationRow
                    && "Help & feedback".equals(row.getTitle().toString())) {
                helpRow = (GboardPatchesSettingsContract.NavigationRow) row;
                break;
            }
        }
        Assert.assertNotNull("Help & feedback row missing from System & Preferences", helpRow);
        Assert.assertEquals("GitHub", helpRow.getTrailingText());
    }

    @Test
    public void floatingVoiceToolbarOpensDirectlyIntoVoiceOrbAndReflectsLiveBadges() {
        GboardFloatingVoiceToolbarSettingsFeature feature =
                new GboardFloatingVoiceToolbarSettingsFeature(app);
        Assert.assertTrue(feature.isAvailable(app));
        Assert.assertEquals("Vertical", feature.getEntryBadge(app));

        SharedPreferences prefs = GboardRamblerKeyboardPrefs.preferencesOrNull(app);
        Assert.assertNotNull(prefs);
        prefs.edit()
                .putString(
                        GboardRamblerKeyboardPrefs.PREF_KEY_FLOATING_TOOLBAR_ORIENTATION,
                        GboardRamblerKeyboardPrefs.FLOATING_ORIENTATION_HORIZONTAL)
                .commit();
        Assert.assertEquals("Horizontal", feature.getEntryBadge(app));

        prefs.edit()
                .putBoolean(GboardRamblerKeyboardPrefs.PREF_KEY_FLOATING_TOOLBAR_SHRUNK, true)
                .commit();
        Assert.assertEquals("Orb", feature.getEntryBadge(app));

        prefs.edit()
                .putBoolean(
                        GboardRamblerKeyboardPrefs.PREF_KEY_FLOATING_VOICE_TOOLBAR_ENABLED,
                        false)
                .commit();
        Assert.assertEquals("Off", feature.getEntryBadge(app));

        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(app);
        Assert.assertTrue(
                "Floating Voice Toolbar entry must not show a duplicate intermediate submenu",
                feature.buildScreen(host).getRows().isEmpty());

        feature.openRootEntry(host);
        Intent started = Shadows.shadowOf(app).getNextStartedActivity();
        Assert.assertNotNull("Missing launched intent for Floating Voice Toolbar", started);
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
                GboardFloatingVoiceToolbarSettingsFeature.SECTION_VOICE_ORB,
                started.getStringExtra(GboardRamblerKeyboardPrefs.EXTRA_RAMBLER_SECTION));
        Assert.assertTrue(
                "Non-Activity context must include FLAG_ACTIVITY_NEW_TASK",
                (started.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
    }

    @Test
    public void customInstructionsCardOpensDirectlyAndBluetoothLatencyPersists() {
        GboardRamblerCustomInstructionsSettingsFeature ci =
                new GboardRamblerCustomInstructionsSettingsFeature(app);
        Assert.assertTrue(ci.isAvailable(app));
        Assert.assertEquals("Prompts", ci.getEntryBadge(app));

        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(app);
        ci.openRootEntry(host);
        Intent started = Shadows.shadowOf(app).getNextStartedActivity();
        Assert.assertNotNull(started);
        Assert.assertEquals(
                GboardRamblerCustomInstructionsSettingsFeature.SECTION_CUSTOM_INSTRUCTIONS,
                started.getStringExtra(GboardRamblerKeyboardPrefs.EXTRA_RAMBLER_SECTION));

        GboardBluetoothAudioLatencySettingsFeature bt =
                new GboardBluetoothAudioLatencySettingsFeature(app);
        Assert.assertTrue(bt.isAvailable(app));
        Assert.assertEquals("0ms", bt.getEntryBadge(app));
        GboardRamblerKeyboardPrefs.writeBluetoothAudioMode(
                app, GboardRamblerKeyboardPrefs.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST);
        Assert.assertEquals("Earbuds", bt.getEntryBadge(app));
        GboardRamblerKeyboardPrefs.writeBluetoothScoKeepWarmSec(app, 60);
        Assert.assertEquals(60, GboardRamblerKeyboardPrefs.readBluetoothScoKeepWarmSec(app));
    }

    @Test
    public void waveformAnimationsOpensDirectlyIntoWaveformSectionAndReflectsLiveBadges() {
        GboardWaveformAnimationSettingsFeature feature =
                new GboardWaveformAnimationSettingsFeature(app);
        Assert.assertTrue(feature.isAvailable(app));
        Assert.assertEquals("Dot Scope", feature.getEntryBadge(app));

        SharedPreferences waveformPrefs =
                GboardRamblerKeyboardPrefs.waveformPreferencesOrNull(app);
        Assert.assertNotNull(waveformPrefs);
        waveformPrefs.edit()
                .putString(
                        GboardRamblerKeyboardPrefs.PREF_KEY_WAVEFORM_LISTENING_STYLE,
                        GboardRamblerKeyboardPrefs.WAVEFORM_LISTENING_AURORA_WAVE)
                .commit();
        Assert.assertEquals("Aurora", feature.getEntryBadge(app));

        waveformPrefs.edit()
                .putString(
                        GboardRamblerKeyboardPrefs.PREF_KEY_WAVEFORM_LISTENING_STYLE,
                        GboardRamblerKeyboardPrefs.WAVEFORM_LISTENING_STOCK)
                .commit();
        Assert.assertEquals("Stock", feature.getEntryBadge(app));

        waveformPrefs.edit()
                .putString(
                        GboardRamblerKeyboardPrefs.PREF_KEY_WAVEFORM_LISTENING_STYLE,
                        GboardRamblerKeyboardPrefs.WAVEFORM_LISTENING_STOCK_GRADIENT)
                .commit();
        Assert.assertEquals("Gradient", feature.getEntryBadge(app));

        waveformPrefs.edit()
                .putString(
                        GboardRamblerKeyboardPrefs.PREF_KEY_WAVEFORM_LISTENING_STYLE,
                        "experimental_custom_shader")
                .commit();
        Assert.assertEquals("Custom", feature.getEntryBadge(app));

        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(app);
        Assert.assertTrue(
                "Waveform entry must not show a duplicate intermediate submenu",
                feature.buildScreen(host).getRows().isEmpty());

        feature.openRootEntry(host);
        Intent started = Shadows.shadowOf(app).getNextStartedActivity();
        Assert.assertNotNull("Missing launched intent for Waveform Animations", started);
        Assert.assertEquals(
                GboardRamblerKeyboardPrefs.ACTION_OPEN_RAMBLER_SETTINGS,
                started.getAction());
        Assert.assertEquals(
                GboardWaveformAnimationSettingsFeature.SECTION_WAVEFORM,
                started.getStringExtra(GboardRamblerKeyboardPrefs.EXTRA_RAMBLER_SECTION));
        Assert.assertTrue(
                "Non-Activity context must include FLAG_ACTIVITY_NEW_TASK",
                (started.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
    }

    @Test
    public void helpFeedbackOpensGitHubIssuesDirectlyAndFailsGracefullyWithoutBrowser() {
        GboardHelpFeedbackSettingsFeature feature = new GboardHelpFeedbackSettingsFeature(app);
        Assert.assertTrue(feature.isAvailable(app));
        Assert.assertEquals("Help & feedback", feature.getEntryTitle());
        Assert.assertEquals("GitHub", feature.getEntryBadge(app));

        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(app);
        Assert.assertTrue(
                "Help & feedback entry must not show an intermediate submenu",
                feature.buildScreen(host).getRows().isEmpty());

        feature.openRootEntry(host);
        Intent started = Shadows.shadowOf(app).getNextStartedActivity();
        Assert.assertNotNull("Missing launched intent for Help & feedback", started);
        Assert.assertEquals(Intent.ACTION_VIEW, started.getAction());
        Assert.assertEquals(
                Uri.parse(GboardHelpFeedbackSettingsFeature.GITHUB_ISSUES_URL),
                started.getData());
        Assert.assertTrue(
                "Non-Activity context must include FLAG_ACTIVITY_NEW_TASK",
                (started.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);

        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        Intent activityIntent = GboardHelpFeedbackSettingsFeature.buildIssuesIntent(activity);
        Assert.assertEquals(0, activityIntent.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK);

        Context noBrowserContext = new android.content.ContextWrapper(app) {
            @Override
            public void startActivity(Intent intent) {
                throw new ActivityNotFoundException("No browser installed");
            }
        };
        List<String> shownMessages = new ArrayList<String>();
        GboardPatchesSettingsTestHost failingHost =
                new GboardPatchesSettingsTestHost(noBrowserContext) {
                    @Override
                    public void showMessage(String message) {
                        shownMessages.add(message);
                    }
                };
        feature.openRootEntry(failingHost);
        Assert.assertEquals(1, shownMessages.size());
        Assert.assertEquals("No browser found to open GitHub Issues.", shownMessages.get(0));
    }

    @Test
    public void ramblerHubOpensDirectlyOnRootTapWithoutIntermediateSubmenu() {
        GboardRamblerEnhancementsSettingsFeature feature =
                new GboardRamblerEnhancementsSettingsFeature(app);
        Assert.assertTrue(feature.isAvailable(app));

        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(app);
        GboardPatchesSettingsContract.Screen screen = feature.buildScreen(host);
        Assert.assertTrue(
                "Rambler root entry must not show a duplicate intermediate submenu",
                screen.getRows().isEmpty());

        feature.openRootEntry(host);
        Intent started = Shadows.shadowOf(app).getNextStartedActivity();
        Assert.assertNotNull("Missing launched intent for Rambler Hub", started);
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
                GboardRamblerEnhancementsSettingsFeature.SECTION_HUB,
                started.getStringExtra(GboardRamblerKeyboardPrefs.EXTRA_RAMBLER_SECTION));
        Assert.assertTrue(
                "Non-Activity context must include FLAG_ACTIVITY_NEW_TASK",
                (started.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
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

    @Test
    public void rowSwipeUndoSettingsScreenPersistsMasterToggleModeAndActiveRows() {
        Assert.assertFalse(GboardRamblerKeyboardPrefs.readRowSwipeUndoEnabled(app));
        Assert.assertEquals(
                GboardRamblerKeyboardPrefs.ROW_SWIPE_MODE_UNDO_REDO,
                GboardRamblerKeyboardPrefs.readRowSwipeUndoMode(app));
        Assert.assertEquals(
                GboardRamblerKeyboardPrefs.ROW_SWIPE_ROWS_BOTH,
                GboardRamblerKeyboardPrefs.readRowSwipeUndoRows(app));

        GboardRowSwipeUndoSettingsFeature feature = new GboardRowSwipeUndoSettingsFeature(app);
        Assert.assertTrue(feature.isAvailable(app));
        Assert.assertTrue(feature.showRootEntryToggle());
        Assert.assertNull(feature.isEntryActive(null));
        Assert.assertEquals(Boolean.FALSE, feature.isEntryActive(app));

        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(app);
        GboardPatchesSettingsContract.Screen initial = feature.buildScreen(host);
        List<GboardPatchesSettingsContract.Row> rows = initial.getSections().get(0).getItems();
        Assert.assertEquals(3, rows.size());
        Assert.assertFalse(rows.get(1).isEnabled());
        Assert.assertFalse(rows.get(2).isEnabled());

        ((GboardPatchesSettingsContract.ToggleRow) rows.get(0)).getToggleAction().accept(true);
        Assert.assertTrue(GboardRamblerKeyboardPrefs.readRowSwipeUndoEnabled(app));
        Assert.assertEquals(Boolean.TRUE, feature.isEntryActive(app));

        GboardPatchesSettingsContract.Screen enabledScreen = feature.buildScreen(host);
        List<GboardPatchesSettingsContract.Row> enabledRows =
                enabledScreen.getSections().get(0).getItems();
        Assert.assertTrue(enabledRows.get(1).isEnabled());
        Assert.assertTrue(enabledRows.get(2).isEnabled());

        Assert.assertTrue(GboardRamblerKeyboardPrefs.writeRowSwipeUndoMode(
                app, GboardRamblerKeyboardPrefs.ROW_SWIPE_MODE_DELETE_WORD));
        Assert.assertTrue(GboardRamblerKeyboardPrefs.writeRowSwipeUndoRows(
                app, GboardRamblerKeyboardPrefs.ROW_SWIPE_ROWS_SECOND_ONLY));
        Assert.assertEquals(
                GboardRamblerKeyboardPrefs.ROW_SWIPE_MODE_DELETE_WORD,
                GboardRamblerKeyboardPrefs.readRowSwipeUndoMode(app));
        Assert.assertEquals(
                GboardRamblerKeyboardPrefs.ROW_SWIPE_ROWS_SECOND_ONLY,
                GboardRamblerKeyboardPrefs.readRowSwipeUndoRows(app));
    }

    @Test
    public void perAppAutocorrectFeatureLivesUnderKeyboardToolsAndPersistsSettings() {
        Application app = RuntimeEnvironment.getApplication();
        GboardKeyboardToolsSettingsGroupFeature tools =
                new GboardKeyboardToolsSettingsGroupFeature(app);
        dev.jason.gboardpatches.extension.keyboard.GboardPerAppAutocorrectSettingsFeature feature =
                findFirst(
                        tools.getNavigationChildren(),
                        dev.jason.gboardpatches.extension.keyboard.GboardPerAppAutocorrectSettingsFeature.class);
        Assert.assertNotNull(
                "Per-App Autocorrect Disable must be inside Typing Tools & Gestures",
                feature);
        Assert.assertNull(feature.getEntryBadge(app));
        Assert.assertEquals(Boolean.FALSE, feature.isEntryActive(app));

        GboardRamblerKeyboardPrefs.writePerAppAutocorrectEnabled(app, true);
        GboardRamblerKeyboardPrefs.writePerAppAutocorrectPackages(
                app, new java.util.LinkedHashSet<String>(
                        java.util.Arrays.asList("com.whatsapp", "com.termux")));
        Assert.assertEquals("2 apps", feature.getEntryBadge(app));
        Assert.assertEquals(Boolean.TRUE, feature.isEntryActive(app));

        GboardRamblerKeyboardPrefs.writePerAppAutocorrectMode(
                app, GboardRamblerKeyboardPrefs.AUTOCORRECT_MODE_FORCE_OFF);
        Assert.assertEquals("All OFF", feature.getEntryBadge(app));

        GboardPatchesSettingsContract.Screen screen =
                feature.buildScreen(new GboardPatchesSettingsTestHost(app));
        Assert.assertEquals(3, screen.getSections().size());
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
