package dev.jason.gboardpatches.extension.settings;
import android.app.Activity;
import android.app.Application;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.*;
import java.util.*;
import dev.jason.gboardpatches.extension.developeroptions.GboardDeveloperOptionsSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardAmoledDarkKeyboardSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardAtMentionSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardAkkhorLayoutSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardRidmikBanglaSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardBluetoothAudioLatencySettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardFloatingVoiceToolbarSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardRamblerCustomInstructionsSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardHelpFeedbackSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardKeyboardAppearanceSettingsGroupFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardKeyboardLayoutSettingsGroupFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardKeyboardToolsSettingsGroupFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardLauncherIconSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardRamblerEnhancementsSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardRamblerKeyboardPrefs;
import dev.jason.gboardpatches.extension.keyboard.GboardRamblerUpdatesSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardRowSwipeUndoSettingsFeature;
import dev.jason.gboardpatches.extension.keyboard.GboardWaveformAnimationSettingsFeature;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSettingsFeature;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) @Config(sdk = 33, manifest = Config.NONE) @ConscryptMode(ConscryptMode.Mode.OFF) public final class GboardRamblerSettingsOrganizationTest {
    private Application app;
    @Before public void setUp() {
        app = RuntimeEnvironment.getApplication(); SharedPreferences prefs = GboardRamblerKeyboardPrefs.preferencesOrNull(app);
        if (prefs != null) { prefs.edit().clear().commit(); }
        SharedPreferences waveformPrefs = GboardRamblerKeyboardPrefs.waveformPreferencesOrNull(app);
        if (waveformPrefs != null) { waveformPrefs.edit().clear().commit(); }
    }
    @Test public void registryHasNoDuplicateFeaturesAndPlacesMovedFeaturesInCorrectSections() {
        List<GboardPatchesSettingsContract.Feature> roots = GboardPatchesSettingsFeatureRegistry.allFeatures(app);
        Set<String> seenClasses = new HashSet<String>(); collectUniqueFeatureClasses(roots, seenClasses);
        assertFalse("AMOLED must not be registered directly at root", containsDirectClass(roots, GboardAmoledDarkKeyboardSettingsFeature.class));
        assertTrue("AMOLED must be nested under Appearance & Theme", seenClasses.contains(GboardAmoledDarkKeyboardSettingsFeature.class.getName()));
        GboardKeyboardAppearanceSettingsGroupFeature appearance = findFirst(roots, GboardKeyboardAppearanceSettingsGroupFeature.class);
        assertNotNull(appearance); List<GboardPatchesSettingsContract.Feature> appearanceChildren = appearance.getNavigationChildren();
        assertFalse(appearanceChildren.isEmpty());
        assertTrue("AMOLED must be the first child of Appearance & Theme", appearanceChildren.get(0) instanceof GboardAmoledDarkKeyboardSettingsFeature);
        GboardKeyboardToolsSettingsGroupFeature tools = findFirst(roots, GboardKeyboardToolsSettingsGroupFeature.class); assertNotNull(tools);
        List<GboardPatchesSettingsContract.Feature> toolsChildren = tools.getNavigationChildren(); assertTrue(toolsChildren.size() >= 2);
        assertTrue("Top Row Swipe must be first under Keyboard Tools", toolsChildren.get(0) instanceof GboardTopRowSwipeSettingsFeature);
        assertTrue("Row 2 & 3 Swipe Undo & Redo must sit right under Top Row Swipe", toolsChildren.get(1) instanceof GboardRowSwipeUndoSettingsFeature);
        GboardLauncherIconSettingsFeature launcher = findFirst(roots, GboardLauncherIconSettingsFeature.class); assertNotNull(launcher);
        assertEquals(GboardPatchesSettingsContract.ROOT_SECTION_SYSTEM, launcher.getRootSectionKey());
        GboardRamblerEnhancementsSettingsFeature ramblerHub = findFirst(roots, GboardRamblerEnhancementsSettingsFeature.class); assertNotNull(ramblerHub);
        assertEquals(GboardPatchesSettingsContract.ROOT_SECTION_VOICE_INPUT, ramblerHub.getRootSectionKey());
        List<GboardPatchesSettingsContract.Feature> voiceSectionFeatures = new ArrayList<GboardPatchesSettingsContract.Feature>();
        for (GboardPatchesSettingsContract.Feature feature : roots) {
            if (GboardPatchesSettingsContract.ROOT_SECTION_VOICE_INPUT.equals(feature.getRootSectionKey())) { voiceSectionFeatures.add(feature); }
        }
        assertSame("Rambler Hub must appear first under Rambler & Voice", ramblerHub, voiceSectionFeatures.get(0));
        GboardFloatingVoiceToolbarSettingsFeature floatingVoice = findFirst(roots, GboardFloatingVoiceToolbarSettingsFeature.class);
        assertNotNull(floatingVoice);
        assertSame("Floating Voice Toolbar & Orb must sit right below Rambler Hub", floatingVoice, voiceSectionFeatures.get(1));
        GboardWaveformAnimationSettingsFeature waveform = findFirst(roots, GboardWaveformAnimationSettingsFeature.class); assertNotNull(waveform);
        assertSame("Waveform & Orb Animations must sit right below Floating Voice Toolbar & Orb", waveform, voiceSectionFeatures.get(2));
        List<GboardPatchesSettingsContract.Feature> systemSectionFeatures = new ArrayList<GboardPatchesSettingsContract.Feature>();
        for (GboardPatchesSettingsContract.Feature feature : roots) {
            if (GboardPatchesSettingsContract.ROOT_SECTION_SYSTEM.equals(feature.getRootSectionKey())) { systemSectionFeatures.add(feature); }
        }
        GboardRamblerUpdatesSettingsFeature updates = findFirst(roots, GboardRamblerUpdatesSettingsFeature.class);
        GboardHelpFeedbackSettingsFeature helpFeedback = findFirst(roots, GboardHelpFeedbackSettingsFeature.class);
        GboardDeveloperOptionsSettingsFeature devOptions = findFirst(roots, GboardDeveloperOptionsSettingsFeature.class); assertNotNull(updates);
        assertNotNull(helpFeedback); assertNotNull(devOptions); int updatesIndex = systemSectionFeatures.indexOf(updates);
        int helpIndex = systemSectionFeatures.indexOf(helpFeedback); int devIndex = systemSectionFeatures.indexOf(devOptions);
        assertEquals("Help & feedback must sit directly below App Updates", updatesIndex + 1, helpIndex);
        assertEquals("Developer options must sit directly below Help & feedback", helpIndex + 1, devIndex);
    }
    @Test public void rootScreenPlacesRamblerAndVoiceSectionFirstWhenPresent() {
        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(app);
        GboardPatchesSettingsContract.Screen rootScreen = GboardPatchesSettingsActivity.createRootScreen(host, GboardPatchesSettingsFeatureRegistry.allFeatures(app), "muhib-karim", "40.3.0", () -> { }, () -> { });
        List<GboardPatchesSettingsContract.Section> sections = rootScreen.getSections(); assertEquals(4, sections.size());
        assertEquals("Rambler & Voice", sections.get(0).getTitle()); assertEquals("Keyboard", sections.get(1).getTitle());
        assertEquals("Clipboard & Sharing", sections.get(2).getTitle()); assertEquals("System & Preferences", sections.get(3).getTitle());
        List<GboardPatchesSettingsContract.Row> voiceRows = sections.get(0).getItems(); assertTrue(voiceRows.size() >= 3);
        assertEquals("Rambler Bangla & Voice", voiceRows.get(0).getTitle().toString());
        assertEquals("Floating Voice Toolbar & Orb", voiceRows.get(1).getTitle().toString());
        assertEquals("Waveform & Orb Animations", voiceRows.get(2).getTitle().toString());
        assertEquals("Custom Instructions", voiceRows.get(3).getTitle().toString());
        List<GboardPatchesSettingsContract.Row> systemRows = sections.get(3).getItems(); GboardPatchesSettingsContract.NavigationRow helpRow = null;
        for (GboardPatchesSettingsContract.Row row : systemRows) {
            if (row instanceof GboardPatchesSettingsContract.NavigationRow && "Help & feedback".equals(row.getTitle().toString())) {
                helpRow = (GboardPatchesSettingsContract.NavigationRow) row; break;
            }
        }
        assertNotNull("Help & feedback row missing from System & Preferences", helpRow); assertEquals("GitHub", helpRow.getTrailingText());
    }
    @Test public void floatingVoiceToolbarOpensDirectlyIntoVoiceOrbAndReflectsLiveBadges() {
        GboardFloatingVoiceToolbarSettingsFeature feature = new GboardFloatingVoiceToolbarSettingsFeature(app); assertTrue(feature.isAvailable(app));
        assertEquals("Vertical", feature.getEntryBadge(app)); SharedPreferences prefs = GboardRamblerKeyboardPrefs.preferencesOrNull(app);
        assertNotNull(prefs);
        prefs.edit().putString(GboardRamblerKeyboardPrefs.PREF_KEY_FLOATING_TOOLBAR_ORIENTATION, GboardRamblerKeyboardPrefs.FLOATING_ORIENTATION_HORIZONTAL).commit();
        assertEquals("Horizontal", feature.getEntryBadge(app));
        prefs.edit().putBoolean(GboardRamblerKeyboardPrefs.PREF_KEY_FLOATING_TOOLBAR_SHRUNK, true).commit();
        assertEquals("Orb", feature.getEntryBadge(app));
        prefs.edit().putBoolean(GboardRamblerKeyboardPrefs.PREF_KEY_FLOATING_VOICE_TOOLBAR_ENABLED, false).commit();
        assertEquals("Off", feature.getEntryBadge(app)); GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(app);
        assertTrue("Floating Voice Toolbar entry must not show a duplicate intermediate submenu", feature.buildScreen(host).getRows().isEmpty());
        feature.openRootEntry(host); Intent started = Shadows.shadowOf(app).getNextStartedActivity();
        assertNotNull("Missing launched intent for Floating Voice Toolbar", started);
        assertEquals(GboardRamblerKeyboardPrefs.ACTION_OPEN_RAMBLER_SETTINGS, started.getAction());
        assertEquals(app.getPackageName(), started.getPackage());
        assertEquals(new ComponentName(app.getPackageName(), GboardRamblerKeyboardPrefs.RAMBLER_ENHANCEMENTS_ACTIVITY_CLASS), started.getComponent());
        assertEquals(GboardFloatingVoiceToolbarSettingsFeature.SECTION_VOICE_ORB, started.getStringExtra(GboardRamblerKeyboardPrefs.EXTRA_RAMBLER_SECTION));
        assertTrue("Non-Activity context must include FLAG_ACTIVITY_NEW_TASK", (started.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
    }
    @Test public void customInstructionsCardOpensDirectlyAndBluetoothLatencyPersists() {
        GboardRamblerCustomInstructionsSettingsFeature ci = new GboardRamblerCustomInstructionsSettingsFeature(app); assertTrue(ci.isAvailable(app));
        assertEquals("Prompts", ci.getEntryBadge(app)); GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(app);
        ci.openRootEntry(host); Intent started = Shadows.shadowOf(app).getNextStartedActivity(); assertNotNull(started);
        assertEquals(GboardRamblerCustomInstructionsSettingsFeature.SECTION_CUSTOM_INSTRUCTIONS, started.getStringExtra(GboardRamblerKeyboardPrefs.EXTRA_RAMBLER_SECTION));
        GboardBluetoothAudioLatencySettingsFeature bt = new GboardBluetoothAudioLatencySettingsFeature(app); assertTrue(bt.isAvailable(app));
        assertEquals("0ms", bt.getEntryBadge(app));
        GboardRamblerKeyboardPrefs.writeBluetoothAudioMode(app, GboardRamblerKeyboardPrefs.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST);
        assertEquals("Earbuds", bt.getEntryBadge(app)); GboardRamblerKeyboardPrefs.writeBluetoothScoKeepWarmSec(app, 60);
        assertEquals(60, GboardRamblerKeyboardPrefs.readBluetoothScoKeepWarmSec(app));
    }
    @Test public void waveformAnimationsOpensDirectlyIntoWaveformSectionAndReflectsLiveBadges() {
        GboardWaveformAnimationSettingsFeature feature = new GboardWaveformAnimationSettingsFeature(app); assertTrue(feature.isAvailable(app));
        assertEquals("Dot Scope", feature.getEntryBadge(app)); SharedPreferences waveformPrefs = GboardRamblerKeyboardPrefs.waveformPreferencesOrNull(app);
        assertNotNull(waveformPrefs);
        waveformPrefs.edit().putString(GboardRamblerKeyboardPrefs.PREF_KEY_WAVEFORM_LISTENING_STYLE, GboardRamblerKeyboardPrefs.WAVEFORM_LISTENING_AURORA_WAVE).commit();
        assertEquals("Aurora", feature.getEntryBadge(app));
        waveformPrefs.edit().putString(GboardRamblerKeyboardPrefs.PREF_KEY_WAVEFORM_LISTENING_STYLE, GboardRamblerKeyboardPrefs.WAVEFORM_LISTENING_STOCK).commit();
        assertEquals("Stock", feature.getEntryBadge(app));
        waveformPrefs.edit().putString(GboardRamblerKeyboardPrefs.PREF_KEY_WAVEFORM_LISTENING_STYLE, GboardRamblerKeyboardPrefs.WAVEFORM_LISTENING_STOCK_GRADIENT).commit();
        assertEquals("Gradient", feature.getEntryBadge(app));
        waveformPrefs.edit().putString(GboardRamblerKeyboardPrefs.PREF_KEY_WAVEFORM_LISTENING_STYLE, "experimental_custom_shader").commit();
        assertEquals("Custom", feature.getEntryBadge(app)); GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(app);
        assertTrue("Waveform entry must not show a duplicate intermediate submenu", feature.buildScreen(host).getRows().isEmpty());
        feature.openRootEntry(host); Intent started = Shadows.shadowOf(app).getNextStartedActivity();
        assertNotNull("Missing launched intent for Waveform Animations", started);
        assertEquals(GboardRamblerKeyboardPrefs.ACTION_OPEN_RAMBLER_SETTINGS, started.getAction());
        assertEquals(GboardWaveformAnimationSettingsFeature.SECTION_WAVEFORM, started.getStringExtra(GboardRamblerKeyboardPrefs.EXTRA_RAMBLER_SECTION));
        assertTrue("Non-Activity context must include FLAG_ACTIVITY_NEW_TASK", (started.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
    }
    @Test public void helpFeedbackOpensInAppScreenWithAnonymousLogsAndIssueActions() {
        GboardHelpFeedbackSettingsFeature feature = new GboardHelpFeedbackSettingsFeature(app);
        assertTrue(feature.isAvailable(app));
        assertEquals("Help & feedback", feature.getEntryTitle());
        assertEquals("GitHub", feature.getEntryBadge(app));
        GboardPatchesSettings.writeHelpFeedbackIncludeAnonymousLogs(app, true);
        assertTrue(GboardPatchesSettings.readHelpFeedbackIncludeAnonymousLogs(app));

        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(app);
        feature.openRootEntry(host);
        assertSame("Help & feedback root tap must open the in-app screen", feature, host.getOpenedFeature());

        java.lang.reflect.Method setOverrides = null;
        java.lang.reflect.Method resetOverrides = null;
        try {
            Class<?> collectorCls = Class.forName("dev.jason.gboardpatches.extension.helpfeedback.GboardAnonymousDiagnosticsCollector");
            Class<?> logcatCls = Class.forName("dev.jason.gboardpatches.extension.helpfeedback.GboardAnonymousDiagnosticsCollector$LogcatReader");
            Class<?> exitCls = Class.forName("dev.jason.gboardpatches.extension.helpfeedback.GboardAnonymousDiagnosticsCollector$ExitReasonReader");
            setOverrides = collectorCls.getDeclaredMethod("setTestOverridesForTesting", logcatCls, exitCls, java.util.concurrent.Executor.class);
            setOverrides.setAccessible(true);
            resetOverrides = collectorCls.getDeclaredMethod("resetTestOverridesForTesting");
            resetOverrides.setAccessible(true);
            Object fakeLogcat = java.lang.reflect.Proxy.newProxyInstance(logcatCls.getClassLoader(), new Class<?>[] {logcatCls},
                    (p, m, a) -> Collections.singletonList("W/GboardPatches(1): test warning"));
            Object fakeExits = java.lang.reflect.Proxy.newProxyInstance(exitCls.getClassLoader(), new Class<?>[] {exitCls},
                    (p, m, a) -> Collections.emptyList());
            setOverrides.invoke(null, fakeLogcat, fakeExits, (java.util.concurrent.Executor) Runnable::run);

            String[] exportedName = new String[1];
            String[] exportedText = new String[1];
            GboardPatchesSettingsTestHost actionHost = new GboardPatchesSettingsTestHost(app) {
                @Override public void createTextDocument(String fileName, String mimeType, String text, Runnable completionAction) {
                    exportedName[0] = fileName;
                    exportedText[0] = text;
                    if (completionAction != null) completionAction.run();
                }
            };
            GboardPatchesSettingsContract.Screen screen = feature.buildScreen(actionHost);
            assertEquals(3, screen.getSections().size());
            List<GboardPatchesSettingsContract.Row> reportRows = screen.getSections().get(0).getItems();
            List<GboardPatchesSettingsContract.Row> logRows = screen.getSections().get(1).getItems();
            assertEquals(4, reportRows.size());
            assertEquals(4, logRows.size());
            assertEquals(1, screen.getSections().get(2).getItems().size());

            // Toggle ON -> Report a bug includes &logs=
            ((GboardPatchesSettingsContract.CommandRow) reportRows.get(0)).getAction().run();
            Intent bugWithLogs = Shadows.shadowOf(app).getNextStartedActivity();
            assertNotNull(bugWithLogs);
            assertEquals(Intent.ACTION_VIEW, bugWithLogs.getAction());
            assertEquals("bug_report.yml", bugWithLogs.getData().getQueryParameter("template"));
            assertNotNull(bugWithLogs.getData().getQueryParameter("logs"));
            assertTrue((bugWithLogs.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);

            // Toggle OFF -> persists and Report a bug omits &logs=
            GboardPatchesSettingsContract.ToggleRow includeToggle = (GboardPatchesSettingsContract.ToggleRow) logRows.get(0);
            assertTrue(includeToggle.isChecked());
            includeToggle.getToggleAction().accept(false);
            assertFalse(GboardPatchesSettings.readHelpFeedbackIncludeAnonymousLogs(app));
            ((GboardPatchesSettingsContract.CommandRow) reportRows.get(0)).getAction().run();
            Intent bugNoLogs = Shadows.shadowOf(app).getNextStartedActivity();
            assertNotNull(bugNoLogs);
            assertEquals("bug_report.yml", bugNoLogs.getData().getQueryParameter("template"));
            assertNull(bugNoLogs.getData().getQueryParameter("logs"));

            // Restore ON -> Voice report + Feature request
            includeToggle.getToggleAction().accept(true);
            assertTrue(GboardPatchesSettings.readHelpFeedbackIncludeAnonymousLogs(app));
            ((GboardPatchesSettingsContract.CommandRow) reportRows.get(1)).getAction().run();
            Intent voiceIntent = Shadows.shadowOf(app).getNextStartedActivity();
            assertNotNull(voiceIntent);
            assertEquals("bangla_voice_report.yml", voiceIntent.getData().getQueryParameter("template"));
            assertNotNull(voiceIntent.getData().getQueryParameter("logs"));

            ((GboardPatchesSettingsContract.CommandRow) reportRows.get(2)).getAction().run();
            Intent featureIntent = Shadows.shadowOf(app).getNextStartedActivity();
            assertNotNull(featureIntent);
            assertEquals("feature_request.yml", featureIntent.getData().getQueryParameter("template"));
            assertNull(featureIntent.getData().getQueryParameter("logs"));

            // Copy anonymous logs
            ((GboardPatchesSettingsContract.CommandRow) logRows.get(2)).getAction().run();
            android.content.ClipboardManager cm = app.getSystemService(android.content.ClipboardManager.class);
            assertNotNull(cm);
            assertNotNull(cm.getPrimaryClip());
            assertTrue(cm.getPrimaryClip().getItemAt(0).getText().toString().contains("Rambler Bangla:"));

            // Export anonymous logs (.txt)
            ((GboardPatchesSettingsContract.CommandRow) logRows.get(3)).getAction().run();
            assertEquals("rambler-bangla-anonymous-logs.txt", exportedName[0]);
            assertNotNull(exportedText[0]);
            assertTrue(exportedText[0].contains("test warning"));

            Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
            Intent activityIntent = GboardHelpFeedbackSettingsFeature.buildIssuesIntent(activity);
            assertEquals(0, activityIntent.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK);

            Context noBrowserContext = new android.content.ContextWrapper(app) {
                @Override public void startActivity(Intent intent) { throw new ActivityNotFoundException("No browser installed"); }
            };
            List<String> shownMessages = new ArrayList<String>();
            GboardPatchesSettingsTestHost failingHost = new GboardPatchesSettingsTestHost(noBrowserContext) {
                @Override public void showMessage(String message) { shownMessages.add(message); }
            };
            GboardPatchesSettingsContract.Screen failingScreen = feature.buildScreen(failingHost);
            ((GboardPatchesSettingsContract.ActionRow) failingScreen.getSections().get(0).getItems().get(3)).getAction().run();
            assertEquals(1, shownMessages.size());
            assertEquals("No browser found to open GitHub Issues.", shownMessages.get(0));
        } catch (Exception e) {
            throw new AssertionError("Help & feedback test failed", e);
        } finally {
            if (resetOverrides != null) {
                try { resetOverrides.invoke(null); } catch (Throwable ignored) { }
            }
        }
    }
    @Test public void ramblerHubOpensDirectlyOnRootTapWithoutIntermediateSubmenu() {
        GboardRamblerEnhancementsSettingsFeature feature = new GboardRamblerEnhancementsSettingsFeature(app); assertTrue(feature.isAvailable(app));
        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(app);
        GboardPatchesSettingsContract.Screen screen = feature.buildScreen(host);
        assertTrue("Rambler root entry must not show a duplicate intermediate submenu", screen.getRows().isEmpty()); feature.openRootEntry(host);
        Intent started = Shadows.shadowOf(app).getNextStartedActivity(); assertNotNull("Missing launched intent for Rambler Hub", started);
        assertEquals(GboardRamblerKeyboardPrefs.ACTION_OPEN_RAMBLER_SETTINGS, started.getAction());
        assertEquals(app.getPackageName(), started.getPackage());
        assertEquals(new ComponentName(app.getPackageName(), GboardRamblerKeyboardPrefs.RAMBLER_ENHANCEMENTS_ACTIVITY_CLASS), started.getComponent());
        assertEquals(GboardRamblerEnhancementsSettingsFeature.SECTION_HUB, started.getStringExtra(GboardRamblerKeyboardPrefs.EXTRA_RAMBLER_SECTION));
        assertTrue("Non-Activity context must include FLAG_ACTIVITY_NEW_TASK", (started.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
    }
    @Test public void ramblerSectionIntentOmitsNewTaskForActivityAndFailsClosedForNullContext() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        Intent activityIntent = GboardRamblerKeyboardPrefs.buildRamblerSectionIntent(activity, "personalized_strip");
        assertEquals(GboardRamblerKeyboardPrefs.ACTION_OPEN_RAMBLER_SETTINGS, activityIntent.getAction());
        assertEquals(activity.getPackageName(), activityIntent.getPackage());
        assertEquals("personalized_strip", activityIntent.getStringExtra(GboardRamblerKeyboardPrefs.EXTRA_RAMBLER_SECTION));
        assertFalse(activityIntent.getBooleanExtra(GboardRamblerKeyboardPrefs.EXTRA_OPEN_MANAGER, false));
        assertEquals(0, activityIntent.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK);
        Intent openManagerIntent = GboardRamblerKeyboardPrefs.buildRamblerSectionIntent(activity, "personalized_strip", true);
        assertTrue(openManagerIntent.getBooleanExtra(GboardRamblerKeyboardPrefs.EXTRA_OPEN_MANAGER, false));
        assertFalse(GboardRamblerKeyboardPrefs.openRamblerSection(null, "bangla"));
        assertFalse(GboardRamblerKeyboardPrefs.openRamblerSection(null, "bangla", true));
    }
    @Test public void personalizedStripControlsPersistTogglesAndLaunchStripManager() {
        assertTrue(GboardRamblerKeyboardPrefs.readAtMentionsEnabled(app)); assertTrue(GboardRamblerKeyboardPrefs.readHashtagsEnabled(app));
        assertTrue(GboardRamblerKeyboardPrefs.readStripMacrosEnabled(app));
        GboardAtMentionSettingsFeature feature = new GboardAtMentionSettingsFeature(app);
        assertEquals("Personalized Strip (@, /, #, Emails)", feature.getEntryTitle()); assertTrue(feature.showRootEntryToggle());
        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(app);
        GboardPatchesSettingsContract.Screen screen = feature.buildScreen(host); assertEquals(2, screen.getSections().size());
        List<GboardPatchesSettingsContract.Row> stripRows = screen.getSections().get(0).getItems(); assertEquals(6, stripRows.size());
        assertTrue(stripRows.get(0) instanceof GboardPatchesSettingsContract.ToggleRow);
        assertTrue(stripRows.get(1) instanceof GboardPatchesSettingsContract.ToggleRow);
        assertTrue(stripRows.get(2) instanceof GboardPatchesSettingsContract.ToggleRow);
        assertTrue(stripRows.get(3) instanceof GboardPatchesSettingsContract.CommandRow);
        assertTrue(stripRows.get(4) instanceof GboardPatchesSettingsContract.CommandRow);
        assertTrue(stripRows.get(5) instanceof GboardPatchesSettingsContract.DangerRow);
        GboardPatchesSettingsContract.ToggleRow hashtagsToggle = (GboardPatchesSettingsContract.ToggleRow) stripRows.get(1);
        GboardPatchesSettingsContract.ToggleRow macrosToggle = (GboardPatchesSettingsContract.ToggleRow) stripRows.get(2);
        assertTrue(hashtagsToggle.isEnabled()); assertTrue(hashtagsToggle.isChecked()); assertTrue(macrosToggle.isEnabled());
        assertTrue(macrosToggle.isChecked()); assertTrue(macrosToggle.getTitle().toString().contains("/bdate"));
        assertTrue(macrosToggle.getSummary().toString().contains("/bdate")); hashtagsToggle.getToggleAction().accept(false);
        macrosToggle.getToggleAction().accept(false); assertFalse(GboardRamblerKeyboardPrefs.readHashtagsEnabled(app));
        assertFalse(GboardRamblerKeyboardPrefs.readStripMacrosEnabled(app));
        GboardPatchesSettingsContract.CommandRow manageRow = (GboardPatchesSettingsContract.CommandRow) stripRows.get(3);
        assertEquals("Manage saved entries, pins & /snippets", manageRow.getTitle().toString()); manageRow.getAction().run();
        Intent started = Shadows.shadowOf(app).getNextStartedActivity(); assertNotNull(started);
        assertEquals(GboardRamblerKeyboardPrefs.ACTION_OPEN_RAMBLER_SETTINGS, started.getAction());
        assertEquals("personalized_strip", started.getStringExtra(GboardRamblerKeyboardPrefs.EXTRA_RAMBLER_SECTION));
        assertTrue("Manage row must pass open_manager=true", started.getBooleanExtra(GboardRamblerKeyboardPrefs.EXTRA_OPEN_MANAGER, false));
        // Disabling master toggle disables dependent Strip 2.0 toggles cleanly.
        ((GboardPatchesSettingsContract.ToggleRow) stripRows.get(0)).getToggleAction().accept(false);
        assertFalse(GboardRamblerKeyboardPrefs.readAtMentionsEnabled(app));
        GboardPatchesSettingsContract.Screen disabledScreen = feature.buildScreen(host);
        List<GboardPatchesSettingsContract.Row> disabledRows = disabledScreen.getSections().get(0).getItems();
        assertFalse(disabledRows.get(1).isEnabled()); assertFalse(disabledRows.get(2).isEnabled());
    }
    @Test public void setLauncherIconHiddenDoesNotPersistPrefWhenPackageManagerFails() {
        assertFalse(GboardRamblerKeyboardPrefs.setLauncherIconHidden(null, true));
        Context failingCtx = new android.content.ContextWrapper(app) {
            @Override public android.content.pm.PackageManager getPackageManager() { throw new SecurityException("simulated PackageManager failure"); }
        };
        assertFalse(GboardRamblerKeyboardPrefs.setLauncherIconHidden(failingCtx, true));
        SharedPreferences prefs = GboardRamblerKeyboardPrefs.preferencesOrNull(app); assertNotNull(prefs);
        assertFalse("PREF_KEY_HIDE_LAUNCHER_ICON must not be written when PM fails", prefs.contains(GboardRamblerKeyboardPrefs.PREF_KEY_HIDE_LAUNCHER_ICON));
    }
    @Test public void rowSwipeUndoSettingsScreenPersistsMasterToggleModeAndActiveRows() {
        assertFalse(GboardRamblerKeyboardPrefs.readRowSwipeUndoEnabled(app));
        assertEquals(GboardRamblerKeyboardPrefs.ROW_SWIPE_MODE_UNDO_REDO, GboardRamblerKeyboardPrefs.readRowSwipeUndoMode(app));
        assertEquals(GboardRamblerKeyboardPrefs.ROW_SWIPE_ROWS_BOTH, GboardRamblerKeyboardPrefs.readRowSwipeUndoRows(app));
        GboardRowSwipeUndoSettingsFeature feature = new GboardRowSwipeUndoSettingsFeature(app); assertTrue(feature.isAvailable(app));
        assertTrue(feature.showRootEntryToggle()); assertNull(feature.isEntryActive(null)); assertEquals(Boolean.FALSE, feature.isEntryActive(app));
        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(app);
        GboardPatchesSettingsContract.Screen initial = feature.buildScreen(host);
        List<GboardPatchesSettingsContract.Row> rows = initial.getSections().get(0).getItems(); assertEquals(3, rows.size());
        assertFalse(rows.get(1).isEnabled()); assertFalse(rows.get(2).isEnabled());
        ((GboardPatchesSettingsContract.ToggleRow) rows.get(0)).getToggleAction().accept(true);
        assertTrue(GboardRamblerKeyboardPrefs.readRowSwipeUndoEnabled(app)); assertEquals(Boolean.TRUE, feature.isEntryActive(app));
        GboardPatchesSettingsContract.Screen enabledScreen = feature.buildScreen(host);
        List<GboardPatchesSettingsContract.Row> enabledRows = enabledScreen.getSections().get(0).getItems(); assertTrue(enabledRows.get(1).isEnabled());
        assertTrue(enabledRows.get(2).isEnabled());
        assertTrue(GboardRamblerKeyboardPrefs.writeRowSwipeUndoMode(app, GboardRamblerKeyboardPrefs.ROW_SWIPE_MODE_DELETE_WORD));
        assertTrue(GboardRamblerKeyboardPrefs.writeRowSwipeUndoRows(app, GboardRamblerKeyboardPrefs.ROW_SWIPE_ROWS_SECOND_ONLY));
        assertEquals(GboardRamblerKeyboardPrefs.ROW_SWIPE_MODE_DELETE_WORD, GboardRamblerKeyboardPrefs.readRowSwipeUndoMode(app));
        assertEquals(GboardRamblerKeyboardPrefs.ROW_SWIPE_ROWS_SECOND_ONLY, GboardRamblerKeyboardPrefs.readRowSwipeUndoRows(app));
    }
    @Test public void perAppAutocorrectFeatureLivesUnderKeyboardToolsAndPersistsSettings() {
        Application app = RuntimeEnvironment.getApplication();
        GboardKeyboardToolsSettingsGroupFeature tools = new GboardKeyboardToolsSettingsGroupFeature(app);
        dev.jason.gboardpatches.extension.keyboard.GboardPerAppAutocorrectSettingsFeature feature = findFirst(tools.getNavigationChildren(), dev.jason.gboardpatches.extension.keyboard.GboardPerAppAutocorrectSettingsFeature.class);
        assertNotNull("Per-App Autocorrect Disable must be inside Typing Tools & Gestures", feature); assertNull(feature.getEntryBadge(app));
        assertEquals(Boolean.FALSE, feature.isEntryActive(app)); GboardRamblerKeyboardPrefs.writePerAppAutocorrectEnabled(app, true);
        GboardRamblerKeyboardPrefs.writePerAppAutocorrectPackages(app, new java.util.LinkedHashSet<String>(java.util.Arrays.asList("com.whatsapp", "com.termux")));
        assertEquals("2 apps", feature.getEntryBadge(app)); assertEquals(Boolean.TRUE, feature.isEntryActive(app));
        GboardRamblerKeyboardPrefs.writePerAppAutocorrectMode(app, GboardRamblerKeyboardPrefs.AUTOCORRECT_MODE_FORCE_OFF);
        assertEquals("All OFF", feature.getEntryBadge(app));
        GboardPatchesSettingsContract.Screen screen = feature.buildScreen(new GboardPatchesSettingsTestHost(app));
        assertEquals(3, screen.getSections().size());
    }
    @Test public void akkhorZwnjToggleLivesUnderKeyboardLayoutsAndPersists() {
        GboardKeyboardLayoutSettingsGroupFeature layouts = new GboardKeyboardLayoutSettingsGroupFeature(app);
        GboardAkkhorLayoutSettingsFeature feature = findFirst(layouts.getNavigationChildren(), GboardAkkhorLayoutSettingsFeature.class);
        assertNotNull("Akkhor ZWNJ/ZWJ settings must be inside Keyboard Layouts", feature);
        assertTrue(feature.isAvailable(app));
        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(app);
        GboardPatchesSettingsContract.Screen screen = feature.buildScreen(host);
        GboardPatchesSettingsContract.ToggleRow toggle = (GboardPatchesSettingsContract.ToggleRow) screen.getSections().get(0).getItems().get(0);
        assertFalse("ZWNJ/ZWJ key must be hidden by default", toggle.isChecked());
        toggle.getToggleAction().accept(true);
        assertTrue(GboardRamblerKeyboardPrefs.readAkkhorZwnjKeyEnabled(app));
        toggle.getToggleAction().accept(false);
        assertFalse(GboardRamblerKeyboardPrefs.readAkkhorZwnjKeyEnabled(app));
    }
    @Test public void ridmikBanglaSuiteLivesUnderKeyboardLayoutsAndPersists() {
        GboardKeyboardLayoutSettingsGroupFeature layouts = new GboardKeyboardLayoutSettingsGroupFeature(app);
        GboardRidmikBanglaSettingsFeature feature = findFirst(layouts.getNavigationChildren(), GboardRidmikBanglaSettingsFeature.class);
        assertNotNull("Ridmik Bangla settings must be inside Keyboard Layouts", feature);
        assertTrue(feature.isAvailable(app));
        GboardPatchesSettingsContract.Screen screen = feature.buildScreen(new GboardPatchesSettingsTestHost(app));
        assertEquals(3, screen.getSections().size());
        GboardPatchesSettingsContract.ToggleRow livePreview = (GboardPatchesSettingsContract.ToggleRow) screen.getSections().get(1).getItems().get(0);
        assertTrue(livePreview.isChecked());
        livePreview.getToggleAction().accept(false);
        assertFalse(GboardRamblerKeyboardPrefs.readAvroLivePreviewEnabled(app));
        livePreview.getToggleAction().accept(true);
        assertTrue(GboardRamblerKeyboardPrefs.readAvroLivePreviewEnabled(app));
        GboardPatchesSettingsContract.ToggleRow oldKar = (GboardPatchesSettingsContract.ToggleRow) screen.getSections().get(2).getItems().get(1);
        assertFalse(oldKar.isChecked());
        oldKar.getToggleAction().accept(true);
        assertTrue(GboardRamblerKeyboardPrefs.readFixedOldKarOrderEnabled(app));
    }
    private static void collectUniqueFeatureClasses(List<GboardPatchesSettingsContract.Feature> features, Set<String> seenClasses) {
        for (GboardPatchesSettingsContract.Feature feature : features) {
            String className = feature.getClass().getName();
            assertTrue("Duplicate feature class in settings tree: " + className, seenClasses.add(className));
            collectUniqueFeatureClasses(feature.getNavigationChildren(), seenClasses);
        }
    }
    private static boolean containsDirectClass(List<GboardPatchesSettingsContract.Feature> features, Class<?> targetClass) {
        for (GboardPatchesSettingsContract.Feature feature : features) {
            if (targetClass.isInstance(feature)) { return true; }
        }
        return false;
    }
    private static <T> T findFirst(List<GboardPatchesSettingsContract.Feature> features, Class<T> targetClass) {
        for (GboardPatchesSettingsContract.Feature feature : features) {
            if (targetClass.isInstance(feature)) { return targetClass.cast(feature); }
        }
        return null;
    }
}
