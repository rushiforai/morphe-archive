package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.UserManager;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowUserManager;

import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Robolectric UI lifecycle, all-section rendering, landscape rotation, accessibility
 * font scaling, Hub Settings Search, scroll preservation, and Direct Boot locked-user
 * migration test suite for {@link RamblerEnhancementsActivity} and startup runtimes.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerUiRotationAndDirectBootTest {

    private boolean prevWaveform;
    private boolean prevCustomInstructions;
    private boolean prevPersonalDictionary;
    private boolean prevContactNames;
    private boolean prevCursorEditing;
    private boolean prevAppContext;
    private boolean prevProductivity;
    private boolean prevBanglaLite;
    private boolean prevBanglaPhonetic;
    private boolean prevRamblerExtras;
    private boolean prevHiddenFlags;
    private boolean prevAtMention;
    private boolean prevAmoled;
    private boolean prevClipboardReorder;
    private boolean prevVoiceOrb;
    private boolean prevRowSwipeUndo;
    private float prevFontScale;

    @Before
    public void setUp() throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        UserManager um = (UserManager) app.getSystemService(Context.USER_SERVICE);
        if (um != null) {
            Shadows.shadowOf(um).setUserUnlocked(true);
        }

        prevWaveform = RamblerDynamicConfig.FEATURE_WAVEFORM;
        prevCustomInstructions = RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS;
        prevPersonalDictionary = RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY;
        prevContactNames = RamblerDynamicConfig.FEATURE_CONTACT_NAMES;
        prevCursorEditing = RamblerDynamicConfig.FEATURE_CURSOR_EDITING;
        prevAppContext = RamblerDynamicConfig.FEATURE_APP_CONTEXT;
        prevProductivity = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        prevBanglaLite = RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT;
        prevBanglaPhonetic = RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC;
        prevRamblerExtras = RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS;
        prevHiddenFlags = RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS;
        prevAtMention = RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS;
        prevAmoled = RamblerDynamicConfig.FEATURE_AMOLED_DARK_KEYBOARD;
        prevClipboardReorder = RamblerDynamicConfig.FEATURE_CLIPBOARD_REORDER;
        prevVoiceOrb = RamblerDynamicConfig.FEATURE_VOICE_ORB;
        prevRowSwipeUndo = RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO;
        prevFontScale = app.getResources().getConfiguration().fontScale;

        setAllDynamicFeatures(true);
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(app);
        if (prefs != null) {
            prefs.edit().clear().commit();
        }
        RamblerEnhancementsSettings.writeAutoCheckUpdates(app, false);
        resetHiddenFlagMigrationState();
    }

    @After
    public void tearDown() throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        UserManager um = (UserManager) app.getSystemService(Context.USER_SERVICE);
        if (um != null) {
            Shadows.shadowOf(um).setUserUnlocked(true);
        }

        RamblerDynamicConfig.FEATURE_WAVEFORM = prevWaveform;
        RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS = prevCustomInstructions;
        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = prevPersonalDictionary;
        RamblerDynamicConfig.FEATURE_CONTACT_NAMES = prevContactNames;
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = prevCursorEditing;
        RamblerDynamicConfig.FEATURE_APP_CONTEXT = prevAppContext;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = prevProductivity;
        RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT = prevBanglaLite;
        RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = prevBanglaPhonetic;
        RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS = prevRamblerExtras;
        RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS = prevHiddenFlags;
        RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = prevAtMention;
        RamblerDynamicConfig.FEATURE_AMOLED_DARK_KEYBOARD = prevAmoled;
        RamblerDynamicConfig.FEATURE_CLIPBOARD_REORDER = prevClipboardReorder;
        RamblerDynamicConfig.FEATURE_VOICE_ORB = prevVoiceOrb;
        RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO = prevRowSwipeUndo;

        Configuration cfg = app.getResources().getConfiguration();
        cfg.fontScale = prevFontScale > 0f ? prevFontScale : 1.0f;

        RamblerEnhancementsActivity.resetOtaStateForTesting();
        RamblerTextPipeline.clearForTesting();
        RamblerDictationStats.clearForTesting();
        RamblerFlagRuntime.clearForTesting();
        RamblerCustomInstructionRules.clearForTesting();
        resetHiddenFlagMigrationState();

        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(app);
        if (prefs != null) {
            prefs.edit().clear().commit();
        }
    }

    @Test
    public void hubAndAllMajorSectionsRenderCleanlyWithoutCrash() {
        ActivityController<RamblerEnhancementsActivity> hubController =
                Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup();
        RamblerEnhancementsActivity hub = hubController.get();
        ShadowLooper.idleMainLooper();

        assertNull("Default launch must open Hub", hub.getActiveSectionForTesting());
        assertEquals("Rambler Enhancements", hub.getTitle().toString());
        String hubText = collectAllText(hub.findViewById(android.R.id.content));
        assertTrue(hubText.contains("Rambler Bangla (engine & modes)"));
        assertTrue(hubText.contains("Live Dictation Playground"));
        assertTrue(hubText.contains("Voice animations"));
        assertFalse(hubText.contains("(Hex)"));
        assertTrue(hubText.contains("Voice Toolbar"));
        assertTrue(hubText.contains("Dictation & reliability"));

        View searchInput = hub.findViewById(android.R.id.content)
                .findViewWithTag(RamblerEnhancementsActivity.TAG_HUB_SEARCH_INPUT);
        assertTrue("Hub must render Settings Search EditText", searchInput instanceof EditText);
        View searchResults = hub.findViewById(android.R.id.content)
                .findViewWithTag(RamblerEnhancementsActivity.TAG_HUB_SEARCH_RESULTS);
        assertNotNull(searchResults);
        assertEquals("Search results must be hidden when query is empty (zero-clutter Hub)",
                View.GONE, searchResults.getVisibility());

        String[] sections = {
                RamblerEnhancementsActivity.SECTION_BANGLA,
                RamblerEnhancementsActivity.SECTION_AI_ENGINE,
                RamblerEnhancementsActivity.SECTION_VOICE_ORB,
                RamblerEnhancementsActivity.SECTION_BEHAVIOR,
                RamblerEnhancementsActivity.SECTION_CUSTOM_INSTRUCTIONS,
                RamblerEnhancementsActivity.SECTION_PRODUCTIVITY,
                RamblerEnhancementsActivity.SECTION_DICTIONARY,
                RamblerEnhancementsActivity.SECTION_HISTORY,
                RamblerEnhancementsActivity.SECTION_HISTORY_LIST,
                RamblerEnhancementsActivity.SECTION_PLAYGROUND,
                RamblerEnhancementsActivity.SECTION_WAVEFORM,
                RamblerEnhancementsActivity.SECTION_PERSONALIZED_STRIP,
                RamblerEnhancementsActivity.SECTION_UPDATES
        };

        Application app = RuntimeEnvironment.getApplication();
        for (String section : sections) {
            Intent intent = new Intent(app, RamblerEnhancementsActivity.class);
            intent.putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, section);
            ActivityController<RamblerEnhancementsActivity> secCtrl =
                    Robolectric.buildActivity(RamblerEnhancementsActivity.class, intent);
            if (RamblerEnhancementsActivity.SECTION_WAVEFORM.equals(section)) {
                // SECTION_WAVEFORM mounts an animated Choreographer preview view that reschedules
                // vsync frames indefinitely under Robolectric's paused looper if visible()+idleMainLooper() runs.
                secCtrl.create().start().resume();
            } else {
                secCtrl.setup();
                ShadowLooper.idleMainLooper();
            }
            RamblerEnhancementsActivity act = secCtrl.get();

            assertEquals("Section mismatch for " + section, section, act.getActiveSectionForTesting());
            assertEquals("Title mismatch for " + section,
                    RamblerEnhancementsActivity.titleForSection(section),
                    act.getTitle().toString());
            String text = collectAllText(act.findViewById(android.R.id.content));
            assertFalse("Rendered section must not be empty: " + section, text.trim().isEmpty());
            secCtrl.pause().stop().destroy();
        }

        hubController.pause().stop().destroy();
    }

    @Test
    public void landscapeRotationRecreatePreservesActiveSectionAndBackStack() {
        ActivityController<RamblerEnhancementsActivity> controller =
                Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup();
        RamblerEnhancementsActivity activity = controller.get();
        ShadowLooper.idleMainLooper();

        // Navigate Hub -> Bangla -> Optional Cloud AI
        activity.openSectionForTesting(RamblerEnhancementsActivity.SECTION_BANGLA);
        assertEquals(RamblerEnhancementsActivity.SECTION_BANGLA, activity.getActiveSectionForTesting());
        activity.openSectionForTesting(RamblerEnhancementsActivity.SECTION_AI_ENGINE);
        assertEquals(RamblerEnhancementsActivity.SECTION_AI_ENGINE, activity.getActiveSectionForTesting());

        // Simulate landscape rotation + Activity recreation
        Configuration landscape = new Configuration(activity.getResources().getConfiguration());
        landscape.orientation = Configuration.ORIENTATION_LANDSCAPE;
        controller.configurationChange(landscape);
        controller.recreate();
        ShadowLooper.idleMainLooper();

        RamblerEnhancementsActivity recreated = controller.get();
        assertEquals("Active section must survive rotation & recreate()",
                RamblerEnhancementsActivity.SECTION_AI_ENGINE,
                recreated.getActiveSectionForTesting());
        assertEquals(
                RamblerEnhancementsActivity.titleForSection(RamblerEnhancementsActivity.SECTION_AI_ENGINE),
                recreated.getTitle().toString());

        // Back-stack must unwind AI Engine -> Bangla -> Hub -> finish
        recreated.onBackPressed();
        assertEquals("First Back must return to SECTION_BANGLA",
                RamblerEnhancementsActivity.SECTION_BANGLA,
                recreated.getActiveSectionForTesting());
        assertFalse(recreated.isFinishing());

        recreated.onBackPressed();
        assertNull("Second Back must return to Hub", recreated.getActiveSectionForTesting());
        assertFalse(recreated.isFinishing());

        recreated.onBackPressed();
        assertTrue("Back on Hub must finish Activity", recreated.isFinishing());
    }

    @Test
    public void refreshUiPreservesScrollPositionOnSameSectionAndResetsOnNavigation() {
        Application app = RuntimeEnvironment.getApplication();
        Intent intent = new Intent(app, RamblerEnhancementsActivity.class);
        intent.putExtra(RamblerEnhancementsActivity.EXTRA_SECTION,
                RamblerEnhancementsActivity.SECTION_BEHAVIOR);
        ActivityController<RamblerEnhancementsActivity> controller =
                Robolectric.buildActivity(RamblerEnhancementsActivity.class, intent).setup();
        RamblerEnhancementsActivity activity = controller.get();
        ShadowLooper.idleMainLooper();

        ScrollView scroll = activity.getRootScrollViewForTesting();
        assertNotNull(scroll);
        View child = scroll.getChildAt(0);
        assertNotNull(child);
        child.setMinimumHeight(2000);
        scroll.measure(
                View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY));
        scroll.layout(0, 0, 1080, 400);

        scroll.scrollTo(0, 320);
        assertEquals("ScrollView must scroll to 320px", 320, scroll.getScrollY());

        // Flipping a toggle calls refreshUi(false) — scroll position must be preserved!
        activity.refreshUiForTesting(false);
        ShadowLooper.idleMainLooper();
        assertEquals("refreshUi(false) must preserve scrollY without jumping to top",
                320, scroll.getScrollY());

        // Navigating to a different section calls refreshUi(true) — scroll resets to 0
        activity.openSectionForTesting(RamblerEnhancementsActivity.SECTION_BANGLA);
        ShadowLooper.idleMainLooper();
        assertEquals("Opening a new section must reset scrollY to 0", 0, scroll.getScrollY());

        controller.pause().stop().destroy();
    }

    @Test
    public void fontScale150AccessibilityScalingRendersWithoutCrash() {
        ActivityController<RamblerEnhancementsActivity> controller =
                Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup();
        ShadowLooper.idleMainLooper();

        Configuration largeFont = new Configuration(
                controller.get().getResources().getConfiguration());
        largeFont.fontScale = 1.5f;
        controller.configurationChange(largeFont);
        ShadowLooper.idleMainLooper();

        RamblerEnhancementsActivity activity = controller.get();
        assertEquals(1.5f, activity.getResources().getConfiguration().fontScale, 0.01f);
        assertTrue(collectAllText(activity.findViewById(android.R.id.content))
                .contains("Rambler Bangla (engine & modes)"));

        String[] checkSections = {
                RamblerEnhancementsActivity.SECTION_BANGLA,
                RamblerEnhancementsActivity.SECTION_BEHAVIOR,
                RamblerEnhancementsActivity.SECTION_PLAYGROUND,
                RamblerEnhancementsActivity.SECTION_WAVEFORM
        };
        for (String sec : checkSections) {
            activity.openSectionForTesting(sec);
            ShadowLooper.idleMainLooper();
            assertEquals(sec, activity.getActiveSectionForTesting());
            assertFalse(collectAllText(activity.findViewById(android.R.id.content)).trim().isEmpty());
        }

        controller.pause().stop().destroy();
    }

    @Test
    public void hubLiveSettingsSearchFindsRowsAcrossSectionsAndNavigatesDirectly() {
        // Verify static search index directly across key user queries
        assertSearchContainsSection("punctuation", RamblerEnhancementsActivity.SECTION_BANGLA);
        assertSearchContainsSection("spacebar", RamblerEnhancementsActivity.SECTION_BEHAVIOR);
        assertSearchContainsSection("cloud", RamblerEnhancementsActivity.SECTION_AI_ENGINE);
        assertSearchContainsSection("voice", RamblerEnhancementsActivity.SECTION_VOICE_ORB);
        assertSearchContainsSection("haptics", RamblerEnhancementsActivity.SECTION_BEHAVIOR);
        assertSearchContainsSection("sounds", RamblerEnhancementsActivity.SECTION_BEHAVIOR);
        assertSearchContainsSection("toolbar", RamblerEnhancementsActivity.SECTION_VOICE_ORB);
        assertSearchContainsSection("locale", RamblerEnhancementsActivity.SECTION_CUSTOM_INSTRUCTIONS);
        assertTrue("AMOLED now lives in Patches -> Appearance & Theme, not Rambler Hub",
                RamblerEnhancementsActivity.searchSettings("amoled").isEmpty());
        assertSearchContainsSection("itn", RamblerEnhancementsActivity.SECTION_BANGLA);
        assertSearchContainsSection("snippets", RamblerEnhancementsActivity.SECTION_PRODUCTIVITY);
        assertSearchContainsSection("updates", RamblerEnhancementsActivity.SECTION_UPDATES);
        assertSearchContainsSection("strip", RamblerEnhancementsActivity.SECTION_PERSONALIZED_STRIP);
        assertTrue(RamblerEnhancementsActivity.searchSettings("").isEmpty());
        assertTrue(RamblerEnhancementsActivity.searchSettings("   ").isEmpty());

        // Interactive Hub search UI flow
        ActivityController<RamblerEnhancementsActivity> controller =
                Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup();
        RamblerEnhancementsActivity hub = controller.get();
        ShadowLooper.idleMainLooper();

        View root = hub.findViewById(android.R.id.content);
        EditText searchInput = (EditText) root.findViewWithTag(
                RamblerEnhancementsActivity.TAG_HUB_SEARCH_INPUT);
        View clearBtn = root.findViewWithTag(RamblerEnhancementsActivity.TAG_HUB_SEARCH_CLEAR);
        LinearLayout resultsBox = (LinearLayout) root.findViewWithTag(
                RamblerEnhancementsActivity.TAG_HUB_SEARCH_RESULTS);
        View hubBody = root.findViewWithTag(RamblerEnhancementsActivity.TAG_HUB_BODY);

        assertNotNull(searchInput);
        assertNotNull(clearBtn);
        assertNotNull(resultsBox);
        assertNotNull(hubBody);
        assertEquals(View.GONE, clearBtn.getVisibility());
        assertEquals(View.VISIBLE, hubBody.getVisibility());

        // Type "haptics" -> Hub hides, clear button shows, matching Behavior card appears
        searchInput.setText("haptics");
        assertEquals(View.VISIBLE, clearBtn.getVisibility());
        assertEquals(View.GONE, hubBody.getVisibility());
        assertEquals(View.VISIBLE, resultsBox.getVisibility());
        assertTrue("Expected at least 1 search result for 'haptics'", resultsBox.getChildCount() >= 1);
        assertTrue(collectAllText(resultsBox).contains("Dictation haptics"));

        // Clear restores zero-clutter Hub
        clearBtn.performClick();
        assertEquals("", searchInput.getText().toString());
        assertEquals(View.GONE, clearBtn.getVisibility());
        assertEquals(View.GONE, resultsBox.getVisibility());
        assertEquals(View.VISIBLE, hubBody.getVisibility());

        // Type "punctuation" and tap matching result -> jumps straight into SECTION_BANGLA
        searchInput.setText("punctuation");
        assertTrue(resultsBox.getChildCount() >= 1);
        View banglaMatch = resultsBox.findViewWithTag(RamblerEnhancementsActivity.SECTION_BANGLA);
        assertNotNull("Search for 'punctuation' must include a SECTION_BANGLA card", banglaMatch);
        banglaMatch.performClick();
        ShadowLooper.idleMainLooper();

        assertEquals("Tapping search result must open target section directly",
                RamblerEnhancementsActivity.SECTION_BANGLA,
                hub.getActiveSectionForTesting());

        controller.pause().stop().destroy();
    }

    @Test
    public void directBootLockedUserDefersMigrationWithoutErasingCeKeysThenCompletesOnUnlock()
            throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        UserManager um = (UserManager) app.getSystemService(Context.USER_SERVICE);
        assertNotNull(um);
        ShadowUserManager shadowUm = Shadows.shadowOf(um);

        // 1. Seed pre-upgrade CE preferences while unlocked
        shadowUm.setUserUnlocked(true);
        RamblerEnhancementsSettings.writeAppendOnly(app, true);
        RamblerEnhancementsSettings.writeNativeVoiceToolbarEnabled(app, true);
        RamblerEnhancementsSettings.writeAutoCollapseOnMic(app, true);
        RamblerEnhancementsSettings.writeDirectToVoiceToolbar(app, true);
        RamblerEnhancementsSettings.writeByokCleanupEnabled(app, true);
        RamblerEnhancementsSettings.writeDirectAsrEnabled(app, true);
        SharedPreferences cePrefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(app);
        assertNotNull(cePrefs);
        cePrefs.edit()
                .remove(RamblerEnhancementsSettings.PREF_KEY_V3801_DEFAULTS_MIGRATED)
                .remove(RamblerEnhancementsSettings.PREF_KEY_V3901_DEFAULTS_MIGRATED)
                .remove(RamblerEnhancementsSettings.PREF_KEY_V4010_DEFAULTS_MIGRATED)
                .commit();

        // 2. Lock device (Direct Boot before first unlock)
        shadowUm.setUserUnlocked(false);
        resetHiddenFlagMigrationState();

        assertFalse(RamblerEnhancementsSettings.isCredentialStorageUnlocked(app));
        assertNull(RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(app));

        // Startup bootstrap while locked must NOT crash and must defer v38.0.1 / v39.0.1 / v40.1.0 migrations
        RamblerHiddenFlagOverrideRuntime.applyAtStartupIfNeeded(app);
        assertFalse("Migration must defer while user is locked in Direct Boot",
                isPostUnlockMigrationChecked());
        assertFalse("Direct v38.0.1 migrate call must return false while locked",
                RamblerEnhancementsSettings.migrateV3801DefaultsIfNeeded(app));
        assertFalse("Direct v39.0.1 migrate call must return false while locked",
                RamblerEnhancementsSettings.migrateV3901DefaultsIfNeeded(app));
        assertFalse("Direct v40.1.0 migrate call must return false while locked",
                RamblerEnhancementsSettings.migrateV4010DefaultsIfNeeded(app));

        // Calling ensurePostUnlockMigrationIfNeeded while STILL locked must also defer cleanly
        RamblerHiddenFlagOverrideRuntime.ensurePostUnlockMigrationIfNeeded(app);
        assertFalse("Post-unlock guard must stay pending until unlock",
                isPostUnlockMigrationChecked());

        // 3. Unlock device: verify CE keys were NEVER erased while locked, then run post-unlock migration
        shadowUm.setUserUnlocked(true);
        assertTrue("Unrelated CE preference must survive locked Direct Boot untouched",
                RamblerEnhancementsSettings.readAppendOnly(app));
        assertTrue("Legacy toggle must still be intact before post-unlock migration runs",
                RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app));

        RamblerHiddenFlagOverrideRuntime.ensurePostUnlockMigrationIfNeeded(app);
        assertTrue("Post-unlock migration flag must mark complete after unlock",
                isPostUnlockMigrationChecked());

        // v38.0.1 cleared unconfigured cloud toggles & auto-collapse; v40.1.0 disables retired Seamless voice typing
        assertFalse(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app));
        assertFalse(RamblerEnhancementsSettings.readAutoCollapseOnMic(app));
        assertFalse(RamblerEnhancementsSettings.readDirectToVoiceToolbar(app));
        assertFalse(RamblerEnhancementsSettings.readByokCleanupEnabled(app));
        assertFalse(RamblerEnhancementsSettings.readDirectAsrEnabled(app));
        // Unrelated user setting preserved
        assertTrue("Unrelated CE preference must remain intact after migration",
                RamblerEnhancementsSettings.readAppendOnly(app));

        // 4. Subsequent post-unlock calls are strict O(1) no-ops (never overwrite later changes)
        RamblerEnhancementsSettings.writeNativeVoiceToolbarEnabled(app, true);
        RamblerHiddenFlagOverrideRuntime.ensurePostUnlockMigrationIfNeeded(app);
        assertTrue("Explicit user write after one-time migration must be preserved",
                RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app));
        RamblerEnhancementsSettings.writeNativeVoiceToolbarEnabled(app, false);
    }

    private static void assertSearchContainsSection(String query, String expectedSection) {
        List<RamblerEnhancementsActivity.SettingsSearchEntry> results =
                RamblerEnhancementsActivity.searchSettings(query);
        assertFalse("Expected search results for query: " + query, results.isEmpty());
        boolean found = false;
        for (RamblerEnhancementsActivity.SettingsSearchEntry entry : results) {
            if (expectedSection.equals(entry.section)) {
                found = true;
                break;
            }
        }
        assertTrue("Expected query '" + query + "' to match section " + expectedSection, found);
    }

    private static void setAllDynamicFeatures(boolean enabled) {
        RamblerDynamicConfig.FEATURE_WAVEFORM = enabled;
        RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS = enabled;
        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = enabled;
        RamblerDynamicConfig.FEATURE_CONTACT_NAMES = enabled;
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = enabled;
        RamblerDynamicConfig.FEATURE_APP_CONTEXT = enabled;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = enabled;
        RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT = enabled;
        RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = enabled;
        RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS = enabled;
        RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS = enabled;
        RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = enabled;
        RamblerDynamicConfig.FEATURE_AMOLED_DARK_KEYBOARD = enabled;
        RamblerDynamicConfig.FEATURE_CLIPBOARD_REORDER = enabled;
        RamblerDynamicConfig.FEATURE_VOICE_ORB = enabled;
        RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO = enabled;
    }

    private static void resetHiddenFlagMigrationState() throws Exception {
        Field boot = RamblerHiddenFlagOverrideRuntime.class.getDeclaredField("BOOTSTRAPPED");
        boot.setAccessible(true);
        ((AtomicBoolean) boot.get(null)).set(false);
        Field postUnlock =
                RamblerHiddenFlagOverrideRuntime.class.getDeclaredField("V3801_POST_UNLOCK_CHECKED");
        postUnlock.setAccessible(true);
        ((AtomicBoolean) postUnlock.get(null)).set(false);
    }

    private static boolean isPostUnlockMigrationChecked() throws Exception {
        Field postUnlock =
                RamblerHiddenFlagOverrideRuntime.class.getDeclaredField("V3801_POST_UNLOCK_CHECKED");
        postUnlock.setAccessible(true);
        return ((AtomicBoolean) postUnlock.get(null)).get();
    }

    private static String collectAllText(View root) {
        if (root == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        collectAllTextInto(root, sb);
        return sb.toString();
    }

    private static void collectAllTextInto(View view, StringBuilder out) {
        if (view.getVisibility() != View.VISIBLE) {
            return;
        }
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            if (text != null) {
                out.append(text).append('\n');
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collectAllTextInto(group.getChildAt(i), out);
            }
        }
    }
}
