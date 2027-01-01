package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.app.Application;
import android.content.*;
import android.content.res.Configuration;
import android.os.UserManager;
import android.view.View;
import android.widget.*;

import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;
import org.robolectric.shadows.*;

import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerUiRotationAndDirectBootTest {
    private boolean prevWaveform, prevCustomInstructions, prevPersonalDictionary, prevContactNames,
            prevCursorEditing, prevAppContext, prevProductivity, prevBanglaLite, prevBanglaPhonetic,
            prevRamblerExtras, prevHiddenFlags, prevAtMention, prevAmoled, prevClipboardReorder,
            prevVoiceOrb, prevRowSwipeUndo;
    private float prevFontScale;

    @Before
    public void setUp() throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        UserManager um = (UserManager) app.getSystemService(Context.USER_SERVICE);
        if (um != null) Shadows.shadowOf(um).setUserUnlocked(true);
        prevWaveform = RamblerDynamicConfig.FEATURE_WAVEFORM; prevCustomInstructions = RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS;
        prevPersonalDictionary = RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY; prevContactNames = RamblerDynamicConfig.FEATURE_CONTACT_NAMES;
        prevCursorEditing = RamblerDynamicConfig.FEATURE_CURSOR_EDITING; prevAppContext = RamblerDynamicConfig.FEATURE_APP_CONTEXT;
        prevProductivity = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS; prevBanglaLite = RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT;
        prevBanglaPhonetic = RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC; prevRamblerExtras = RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS;
        prevHiddenFlags = RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS; prevAtMention = RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS;
        prevAmoled = RamblerDynamicConfig.FEATURE_AMOLED_DARK_KEYBOARD; prevClipboardReorder = RamblerDynamicConfig.FEATURE_CLIPBOARD_REORDER;
        prevVoiceOrb = RamblerDynamicConfig.FEATURE_VOICE_ORB; prevRowSwipeUndo = RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO;
        prevFontScale = app.getResources().getConfiguration().fontScale;
        setAllDynamicFeatures(true);
        SharedPreferences p = RamblerEnhancementsSettings.preferencesOrNull(app);
        if (p != null) p.edit().clear().commit();
        SharedPreferences gb = RamblerEnhancementsSettings.gboardPatchesPreferencesCredentialOnlyOrNull(app);
        if (gb != null) gb.edit().clear().commit();
        RamblerEnhancementsSettings.writeAutoCheckUpdates(app, false);
        resetHiddenFlagMigrationState();
    }

    @After
    public void tearDown() throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        UserManager um = (UserManager) app.getSystemService(Context.USER_SERVICE);
        if (um != null) Shadows.shadowOf(um).setUserUnlocked(true);
        RamblerDynamicConfig.FEATURE_WAVEFORM = prevWaveform; RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS = prevCustomInstructions;
        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = prevPersonalDictionary; RamblerDynamicConfig.FEATURE_CONTACT_NAMES = prevContactNames;
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = prevCursorEditing; RamblerDynamicConfig.FEATURE_APP_CONTEXT = prevAppContext;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = prevProductivity; RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT = prevBanglaLite;
        RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = prevBanglaPhonetic; RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS = prevRamblerExtras;
        RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS = prevHiddenFlags; RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = prevAtMention;
        RamblerDynamicConfig.FEATURE_AMOLED_DARK_KEYBOARD = prevAmoled; RamblerDynamicConfig.FEATURE_CLIPBOARD_REORDER = prevClipboardReorder;
        RamblerDynamicConfig.FEATURE_VOICE_ORB = prevVoiceOrb; RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO = prevRowSwipeUndo;
        Configuration cfg = app.getResources().getConfiguration(); cfg.fontScale = prevFontScale > 0f ? prevFontScale : 1.0f;
        RamblerEnhancementsActivity.resetOtaStateForTesting(); RamblerTextPipeline.clearForTesting();
        RamblerDictationStats.clearForTesting(); RamblerFlagRuntime.clearForTesting(); RamblerCustomInstructionRules.clearForTesting();
        resetHiddenFlagMigrationState();
        SharedPreferences p = RamblerEnhancementsSettings.preferencesOrNull(app);
        if (p != null) p.edit().clear().commit();
        SharedPreferences gb = RamblerEnhancementsSettings.gboardPatchesPreferencesCredentialOnlyOrNull(app);
        if (gb != null) gb.edit().clear().commit();
    }

    @Test
    public void hubAndAllMajorSectionsRenderCleanlyWithoutCrash() {
        Application app = RuntimeEnvironment.getApplication();
        ActivityController<RamblerEnhancementsActivity> hubCtrl = Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup();
        RamblerEnhancementsActivity hub = hubCtrl.get();
        ShadowLooper.idleMainLooper();
        assertNull(hub.getActiveSectionForTesting());
        assertEquals("Rambler Enhancements", hub.getTitle().toString());
        String hubText = RamblerTestFixtures.collectVisibleText(hub.findViewById(android.R.id.content));
        for (String s : new String[]{"Detailed menu", "Rambler Bangla (engine & modes)", "Live Dictation Playground", "Voice animations", "Voice Toolbar"})
            assertTrue(hubText.contains(s));
        assertFalse(hubText.contains("Dictation & reliability"));
        assertFalse(hubText.contains("(Hex)"));
        assertTrue(hub.findViewById(android.R.id.content).findViewWithTag(RamblerEnhancementsActivity.TAG_HUB_SEARCH_INPUT) instanceof EditText);
        View searchResults = hub.findViewById(android.R.id.content).findViewWithTag(RamblerEnhancementsActivity.TAG_HUB_SEARCH_RESULTS);
        assertNotNull(searchResults); assertEquals(View.GONE, searchResults.getVisibility());

        // Detailed mode exposes all remaining Hub rows cleanly without crash.
        assertTrue(RamblerEnhancementsSettings.writeDetailedMenuEnabled(app, true));
        hub.refreshUiForTesting(true);
        ShadowLooper.idleMainLooper();
        String detailedHubText = RamblerTestFixtures.collectVisibleText(hub.findViewById(android.R.id.content));
        for (String s : new String[]{"Dictation & reliability", "Instructions & app rules", "Voice dictionary & contacts", "Dictation stats & history"})
            assertTrue(detailedHubText.contains(s));
        assertTrue(RamblerEnhancementsSettings.writeDetailedMenuEnabled(app, false));

        for (String section : new String[]{
                RamblerEnhancementsActivity.SECTION_BANGLA, RamblerEnhancementsActivity.SECTION_AI_ENGINE, RamblerEnhancementsActivity.SECTION_VOICE_ORB,
                RamblerEnhancementsActivity.SECTION_BEHAVIOR, RamblerEnhancementsActivity.SECTION_CUSTOM_INSTRUCTIONS, RamblerEnhancementsActivity.SECTION_PRODUCTIVITY,
                RamblerEnhancementsActivity.SECTION_DICTIONARY, RamblerEnhancementsActivity.SECTION_HISTORY, RamblerEnhancementsActivity.SECTION_HISTORY_LIST,
                RamblerEnhancementsActivity.SECTION_PLAYGROUND, RamblerEnhancementsActivity.SECTION_WAVEFORM, RamblerEnhancementsActivity.SECTION_PERSONALIZED_STRIP,
                RamblerEnhancementsActivity.SECTION_UPDATES
        }) {
            Intent in = new Intent(app, RamblerEnhancementsActivity.class).putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, section);
            ActivityController<RamblerEnhancementsActivity> c = Robolectric.buildActivity(RamblerEnhancementsActivity.class, in);
            if (RamblerEnhancementsActivity.SECTION_WAVEFORM.equals(section)) c.create().start().resume();
            else { c.setup(); ShadowLooper.idleMainLooper(); }
            RamblerEnhancementsActivity act = c.get();
            assertEquals(section, act.getActiveSectionForTesting());
            assertEquals(RamblerEnhancementsActivity.titleForSection(section), act.getTitle().toString());
            assertFalse(RamblerTestFixtures.collectVisibleText(act.findViewById(android.R.id.content)).trim().isEmpty());
            c.pause().stop().destroy();
        }
        hubCtrl.pause().stop().destroy();
    }

    @Test
    public void landscapeRotationRecreatePreservesActiveSectionAndBackStack() {
        ActivityController<RamblerEnhancementsActivity> ctrl = Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup();
        RamblerEnhancementsActivity act = ctrl.get(); ShadowLooper.idleMainLooper();
        act.openSectionForTesting(RamblerEnhancementsActivity.SECTION_BANGLA);
        assertEquals(RamblerEnhancementsActivity.SECTION_BANGLA, act.getActiveSectionForTesting());
        act.openSectionForTesting(RamblerEnhancementsActivity.SECTION_AI_ENGINE);
        assertEquals(RamblerEnhancementsActivity.SECTION_AI_ENGINE, act.getActiveSectionForTesting());

        Configuration landscape = new Configuration(act.getResources().getConfiguration());
        landscape.orientation = Configuration.ORIENTATION_LANDSCAPE;
        ctrl.configurationChange(landscape); ctrl.recreate(); ShadowLooper.idleMainLooper();
        RamblerEnhancementsActivity rec = ctrl.get();
        assertEquals(RamblerEnhancementsActivity.SECTION_AI_ENGINE, rec.getActiveSectionForTesting());
        assertEquals(RamblerEnhancementsActivity.titleForSection(RamblerEnhancementsActivity.SECTION_AI_ENGINE), rec.getTitle().toString());

        rec.onBackPressed(); assertEquals(RamblerEnhancementsActivity.SECTION_BANGLA, rec.getActiveSectionForTesting()); assertFalse(rec.isFinishing());
        rec.onBackPressed(); assertNull(rec.getActiveSectionForTesting()); assertFalse(rec.isFinishing());
        rec.onBackPressed(); assertTrue(rec.isFinishing());
    }

    @Test
    public void refreshUiPreservesScrollPositionOnSameSectionAndResetsOnNavigation() {
        Intent in = new Intent(RuntimeEnvironment.getApplication(), RamblerEnhancementsActivity.class).putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, RamblerEnhancementsActivity.SECTION_BEHAVIOR);
        ActivityController<RamblerEnhancementsActivity> ctrl = Robolectric.buildActivity(RamblerEnhancementsActivity.class, in).setup();
        RamblerEnhancementsActivity act = ctrl.get(); ShadowLooper.idleMainLooper();
        ScrollView scroll = act.getRootScrollViewForTesting(); assertNotNull(scroll);
        View child = scroll.getChildAt(0); assertNotNull(child); child.setMinimumHeight(2000);
        RamblerTestFixtures.layoutView(scroll, 1080, 400);
        scroll.scrollTo(0, 320); assertEquals(320, scroll.getScrollY());
        act.refreshUiForTesting(false); ShadowLooper.idleMainLooper(); assertEquals(320, scroll.getScrollY());
        act.openSectionForTesting(RamblerEnhancementsActivity.SECTION_BANGLA); ShadowLooper.idleMainLooper(); assertEquals(0, scroll.getScrollY());
        ctrl.pause().stop().destroy();
    }

    @Test
    public void fontScale150AccessibilityScalingRendersWithoutCrash() {
        ActivityController<RamblerEnhancementsActivity> ctrl = Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup();
        ShadowLooper.idleMainLooper();
        Configuration large = new Configuration(ctrl.get().getResources().getConfiguration()); large.fontScale = 1.5f;
        ctrl.configurationChange(large); ShadowLooper.idleMainLooper();
        RamblerEnhancementsActivity act = ctrl.get();
        assertEquals(1.5f, act.getResources().getConfiguration().fontScale, 0.01f);
        assertTrue(RamblerTestFixtures.collectVisibleText(act.findViewById(android.R.id.content)).contains("Rambler Bangla (engine & modes)"));
        for (String sec : new String[]{RamblerEnhancementsActivity.SECTION_BANGLA, RamblerEnhancementsActivity.SECTION_BEHAVIOR, RamblerEnhancementsActivity.SECTION_PLAYGROUND, RamblerEnhancementsActivity.SECTION_WAVEFORM}) {
            act.openSectionForTesting(sec); ShadowLooper.idleMainLooper();
            assertEquals(sec, act.getActiveSectionForTesting());
            assertFalse(RamblerTestFixtures.collectVisibleText(act.findViewById(android.R.id.content)).trim().isEmpty());
        }
        ctrl.pause().stop().destroy();
    }

    @Test
    public void hubLiveSettingsSearchFindsRowsAcrossSectionsAndNavigatesDirectly() {
        String[][] queries = {
                {"punctuation", RamblerEnhancementsActivity.SECTION_BANGLA}, {"spacebar", RamblerEnhancementsActivity.SECTION_BEHAVIOR},
                {"cloud", RamblerEnhancementsActivity.SECTION_AI_ENGINE}, {"voice", RamblerEnhancementsActivity.SECTION_VOICE_ORB},
                {"haptics", RamblerEnhancementsActivity.SECTION_BEHAVIOR}, {"sounds", RamblerEnhancementsActivity.SECTION_BEHAVIOR},
                {"toolbar", RamblerEnhancementsActivity.SECTION_VOICE_ORB}, {"locale", RamblerEnhancementsActivity.SECTION_CUSTOM_INSTRUCTIONS},
                {"itn", RamblerEnhancementsActivity.SECTION_BANGLA}, {"snippets", RamblerEnhancementsActivity.SECTION_PRODUCTIVITY},
                {"updates", RamblerEnhancementsActivity.SECTION_UPDATES}, {"strip", RamblerEnhancementsActivity.SECTION_PERSONALIZED_STRIP}
        };
        for (String[] q : queries) assertSearchContainsSection(q[0], q[1]);
        assertTrue(RamblerEnhancementsActivity.searchSettings("amoled").isEmpty());
        assertTrue(RamblerEnhancementsActivity.searchSettings("").isEmpty());
        assertTrue(RamblerEnhancementsActivity.searchSettings("   ").isEmpty());

        ActivityController<RamblerEnhancementsActivity> ctrl = Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup();
        RamblerEnhancementsActivity hub = ctrl.get(); ShadowLooper.idleMainLooper();
        View root = hub.findViewById(android.R.id.content);
        EditText input = (EditText) root.findViewWithTag(RamblerEnhancementsActivity.TAG_HUB_SEARCH_INPUT);
        View clear = root.findViewWithTag(RamblerEnhancementsActivity.TAG_HUB_SEARCH_CLEAR);
        LinearLayout results = (LinearLayout) root.findViewWithTag(RamblerEnhancementsActivity.TAG_HUB_SEARCH_RESULTS);
        View body = root.findViewWithTag(RamblerEnhancementsActivity.TAG_HUB_BODY);
        assertNotNull(input); assertNotNull(clear); assertNotNull(results); assertNotNull(body);
        assertEquals(View.GONE, clear.getVisibility()); assertEquals(View.VISIBLE, body.getVisibility());

        input.setText("haptics");
        assertEquals(View.VISIBLE, clear.getVisibility()); assertEquals(View.GONE, body.getVisibility()); assertEquals(View.VISIBLE, results.getVisibility());
        assertTrue(results.getChildCount() >= 1 && RamblerTestFixtures.collectVisibleText(results).contains("Dictation haptics"));

        clear.performClick();
        assertEquals("", input.getText().toString());
        assertEquals(View.GONE, clear.getVisibility()); assertEquals(View.GONE, results.getVisibility()); assertEquals(View.VISIBLE, body.getVisibility());

        input.setText("punctuation"); assertTrue(results.getChildCount() >= 1);
        View match = results.findViewWithTag(RamblerEnhancementsActivity.SECTION_BANGLA); assertNotNull(match);
        match.performClick(); ShadowLooper.idleMainLooper();
        assertEquals(RamblerEnhancementsActivity.SECTION_BANGLA, hub.getActiveSectionForTesting());
        ctrl.pause().stop().destroy();
    }

    @Test
    public void directBootLockedUserDefersMigrationWithoutErasingCeKeysThenCompletesOnUnlock() throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        ShadowUserManager um = Shadows.shadowOf((UserManager) app.getSystemService(Context.USER_SERVICE));
        um.setUserUnlocked(true);
        RamblerEnhancementsSettings.writeAppendOnly(app, true);
        RamblerEnhancementsSettings.writeNativeVoiceToolbarEnabled(app, true);
        RamblerEnhancementsSettings.writeAutoCollapseOnMic(app, true);
        RamblerEnhancementsSettings.writeDirectToVoiceToolbar(app, true);
        RamblerEnhancementsSettings.writeByokCleanupEnabled(app, true);
        RamblerEnhancementsSettings.writeDirectAsrEnabled(app, true);
        SharedPreferences ce = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(app); assertNotNull(ce);
        ce.edit().remove(RamblerEnhancementsSettings.PREF_KEY_V3801_DEFAULTS_MIGRATED)
                .remove(RamblerEnhancementsSettings.PREF_KEY_V3901_DEFAULTS_MIGRATED)
                .remove(RamblerEnhancementsSettings.PREF_KEY_V4010_DEFAULTS_MIGRATED).commit();

        um.setUserUnlocked(false); resetHiddenFlagMigrationState();
        assertFalse(RamblerEnhancementsSettings.isCredentialStorageUnlocked(app));
        assertNull(RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(app));
        RamblerHiddenFlagOverrideRuntime.applyAtStartupIfNeeded(app);
        assertFalse(isPostUnlockMigrationChecked());
        assertFalse(RamblerEnhancementsSettings.migrateV3801DefaultsIfNeeded(app));
        assertFalse(RamblerEnhancementsSettings.migrateV3901DefaultsIfNeeded(app));
        assertFalse(RamblerEnhancementsSettings.migrateV4010DefaultsIfNeeded(app));
        RamblerHiddenFlagOverrideRuntime.ensurePostUnlockMigrationIfNeeded(app);
        assertFalse(isPostUnlockMigrationChecked());

        um.setUserUnlocked(true);
        assertTrue(RamblerEnhancementsSettings.readAppendOnly(app));
        assertTrue(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app));
        RamblerHiddenFlagOverrideRuntime.ensurePostUnlockMigrationIfNeeded(app);
        assertTrue(isPostUnlockMigrationChecked());
        assertFalse(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app));
        assertFalse(RamblerEnhancementsSettings.readAutoCollapseOnMic(app));
        assertFalse(RamblerEnhancementsSettings.readDirectToVoiceToolbar(app));
        assertFalse(RamblerEnhancementsSettings.readByokCleanupEnabled(app));
        assertFalse(RamblerEnhancementsSettings.readDirectAsrEnabled(app));
        assertTrue(RamblerEnhancementsSettings.readAppendOnly(app));

        RamblerEnhancementsSettings.writeNativeVoiceToolbarEnabled(app, true);
        RamblerHiddenFlagOverrideRuntime.ensurePostUnlockMigrationIfNeeded(app);
        assertTrue(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app));
        RamblerEnhancementsSettings.writeNativeVoiceToolbarEnabled(app, false);
    }

    private static void assertSearchContainsSection(String q, String exp) {
        List<RamblerEnhancementsActivity.SettingsSearchEntry> res = RamblerEnhancementsActivity.searchSettings(q);
        assertFalse(res.isEmpty());
        boolean found = false;
        for (RamblerEnhancementsActivity.SettingsSearchEntry e : res) if (exp.equals(e.section)) { found = true; break; }
        assertTrue("Expected query '" + q + "' -> " + exp, found);
    }

    private static void setAllDynamicFeatures(boolean en) {
        RamblerDynamicConfig.FEATURE_WAVEFORM = en; RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS = en;
        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = en; RamblerDynamicConfig.FEATURE_CONTACT_NAMES = en;
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = en; RamblerDynamicConfig.FEATURE_APP_CONTEXT = en;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = en; RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT = en;
        RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = en; RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS = en;
        RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS = en; RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = en;
        RamblerDynamicConfig.FEATURE_AMOLED_DARK_KEYBOARD = en; RamblerDynamicConfig.FEATURE_CLIPBOARD_REORDER = en;
        RamblerDynamicConfig.FEATURE_VOICE_ORB = en; RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO = en;
    }

    private static void resetHiddenFlagMigrationState() throws Exception {
        for (String name : new String[]{"BOOTSTRAPPED", "V3801_POST_UNLOCK_CHECKED"}) {
            Field f = RamblerHiddenFlagOverrideRuntime.class.getDeclaredField(name); f.setAccessible(true);
            ((AtomicBoolean) f.get(null)).set(false);
        }
    }

    private static boolean isPostUnlockMigrationChecked() throws Exception {
        Field f = RamblerHiddenFlagOverrideRuntime.class.getDeclaredField("V3801_POST_UNLOCK_CHECKED"); f.setAccessible(true);
        return ((AtomicBoolean) f.get(null)).get();
    }
}
