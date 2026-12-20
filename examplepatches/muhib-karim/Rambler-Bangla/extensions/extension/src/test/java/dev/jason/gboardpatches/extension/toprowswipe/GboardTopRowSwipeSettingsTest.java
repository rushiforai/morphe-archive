package dev.jason.gboardpatches.extension.toprowswipe;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.*;
import static org.junit.Assert.*;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.TestHost;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.*;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSettings.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import android.content.SharedPreferences;
import java.lang.reflect.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import org.junit.Test;
public final class GboardTopRowSwipeSettingsTest {
    @Test public void defaultSlotsUseTenPlainEmojiConfigs() {
        List<SlotText> slots = GboardTopRowSwipeSettings.defaultSlots(); assertEquals(10, slots.size()); assertEquals("😀", slots.get(0).displayText);
        assertEquals("😀", slots.get(0).commitText); assertFalse(slots.get(0).isJavaScript); assertEquals("", slots.get(0).scriptText);
        assertEquals(1000, slots.get(0).timeoutMs); assertEquals("😊", slots.get(9).displayText); assertEquals("😊", slots.get(9).commitText);
        assertFalse(slots.get(9).isJavaScript); assertEquals("", slots.get(9).scriptText); assertEquals(1000, slots.get(9).timeoutMs);
    }
    @Test public void defaultsUseCanonicalSnippetsScriptsPrefixAndMigrateLegacyKeys() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardTopRowSwipeSettings.ensureDefaults(preferences);
        assertTrue(preferences.contains(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_ENABLED));
        assertTrue(preferences.contains(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_TOOLBAR_PANEL_ENABLED));
        assertTrue(preferences.contains(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_GROUPS_JSON));
        assertTrue(preferences.contains(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_ACTIONS_JSON));
        assertTrue(preferences.contains(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_GLOBAL_JAVA_SCRIPT));
        assertTrue(preferences.contains(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_JS_RESPONSE_BODY_LIMIT_BYTES));
        assertTrue(preferences.contains(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_JS_TIMEOUT_MAX_MS));
        assertTrue(preferences.contains(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_JS_MEMORY_LIMIT_BYTES));
        assertTrue(preferences.contains(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_JS_MAX_STACK_BYTES));
        assertTrue(preferences.contains(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_GESTURE_ENABLED));
        assertFalse(GboardTopRowSwipeSettings.readSwipeGestureEnabled(preferences));
        assertTrue(preferences.contains(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_SWIPE_GROUP_ID));
        assertEquals(GboardTopRowSwipeSettings.DEFAULT_GROUP_ID, GboardTopRowSwipeSettings.readSwipeGroupId(preferences));
        assertTrue(preferences.contains(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_ZHUYIN_ENABLED));
        assertTrue(preferences.contains(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_ENGLISH_QWERTY_ENABLED));
        assertFalse(preferences.contains("pref_top_row_swipe_gesture_enabled")); assertFalse(preferences.contains("pref_top_row_swipe_group_id"));
        assertFalse(preferences.contains("pref_top_row_swipe_zhuyin_enabled"));
        assertFalse(preferences.contains("pref_top_row_swipe_english_qwerty_enabled"));
        // Verify legacy pref_top_row_swipe_* keys migrate cleanly into pref_snippets_scripts_*
        InMemoryPrefs legacy = new InMemoryPrefs();
        legacy.edit().putBoolean("pref_top_row_swipe_enabled", false).putBoolean("pref_top_row_swipe_gesture_enabled", true).putString("pref_top_row_swipe_swipe_group_id", GboardTopRowSwipeSettings.SWIPE_GROUP_ID_ALL).putBoolean("pref_top_row_swipe_zhuyin_enabled", true).putBoolean("pref_top_row_swipe_toolbar_panel_enabled", true).putInt("pref_top_row_swipe_panel_columns", 3).putString("pref_top_row_swipe_global_java_script", "const migrated = 1;").apply();
        GboardTopRowSwipeSettings.ensureDefaults(legacy); assertFalse(GboardTopRowSwipeSettings.readEnabled(legacy));
        assertTrue(GboardTopRowSwipeSettings.readSwipeGestureEnabled(legacy));
        assertEquals(GboardTopRowSwipeSettings.SWIPE_GROUP_ID_ALL, GboardTopRowSwipeSettings.readSwipeGroupId(legacy));
        assertTrue(GboardTopRowSwipeSettings.readZhuyinEnabled(legacy)); assertEquals(3, GboardTopRowSwipeSettings.readPanelColumns(legacy));
        assertEquals("const migrated = 1;", GboardTopRowSwipeSettings.readGlobalJavaScript(legacy));
        assertFalse(legacy.contains("pref_top_row_swipe_enabled")); assertFalse(legacy.contains("pref_top_row_swipe_gesture_enabled"));
        assertFalse(legacy.contains("pref_top_row_swipe_swipe_group_id")); assertFalse(legacy.contains("pref_top_row_swipe_zhuyin_enabled"));
    }
    @Test public void writesIndividualLayoutToggles() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardTopRowSwipeSettings.ensureDefaults(preferences);
        GboardTopRowSwipeSettings.writeZhuyinEnabled(preferences, false); GboardTopRowSwipeSettings.writeEnglishQwertyEnabled(preferences, false);
        assertFalse(GboardTopRowSwipeSettings.readZhuyinEnabled(preferences));
        assertFalse(GboardTopRowSwipeSettings.readEnglishQwertyEnabled(preferences));
    }
    @Test public void readsAndWritesGlobalJavaScript() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardTopRowSwipeSettings.ensureDefaults(preferences);
        assertEquals("", GboardTopRowSwipeSettings.readGlobalJavaScript(preferences));
        String globalJavaScript = "function helper(value) {\n  return value.toUpperCase();\n}";
        GboardTopRowSwipeSettings.writeGlobalJavaScript(preferences, globalJavaScript);
        assertEquals(globalJavaScript, GboardTopRowSwipeSettings.readGlobalJavaScript(preferences));
    }
    @Test public void readsAndWritesJavaScriptRuntimeLimits() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardTopRowSwipeSettings.ensureDefaults(preferences);
        JavaScriptRuntimeLimits defaults = GboardTopRowSwipeSettings.readJavaScriptRuntimeLimits(preferences);
        assertEquals(GboardTopRowSwipeSettings.DEFAULT_RESPONSE_BODY_LIMIT_BYTES, defaults.responseBodyLimitBytes);
        assertEquals(GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MAX_MS, defaults.timeoutMaxMs);
        assertEquals(GboardTopRowSwipeSettings.DEFAULT_MEMORY_LIMIT_BYTES, defaults.memoryLimitBytes);
        assertEquals(GboardTopRowSwipeSettings.DEFAULT_MAX_STACK_BYTES, defaults.maxStackBytes);
        JavaScriptRuntimeLimits updated = new JavaScriptRuntimeLimits(2 * 1024 * 1024, 12_000, 16 * 1024 * 1024, 1024 * 1024);
        GboardTopRowSwipeSettings.writeJavaScriptRuntimeLimits(preferences, updated);
        JavaScriptRuntimeLimits stored = GboardTopRowSwipeSettings.readJavaScriptRuntimeLimits(preferences);
        assertEquals(updated.responseBodyLimitBytes, stored.responseBodyLimitBytes); assertEquals(updated.timeoutMaxMs, stored.timeoutMaxMs);
        assertEquals(updated.memoryLimitBytes, stored.memoryLimitBytes); assertEquals(updated.maxStackBytes, stored.maxStackBytes);
    }
    @Test public void defaultSlotReturnsMatchingDefaultTextForIndex() {
        SlotText first = GboardTopRowSwipeSettings.defaultSlot(0); SlotText last = GboardTopRowSwipeSettings.defaultSlot(9);
        assertEquals("😀", first.displayText); assertEquals("😀", first.commitText); assertEquals("😊", last.displayText); assertEquals("😊", last.commitText);
    }
    @Test public void sanitizesPlainSlotsToDefaultsAndDropsJavaScriptBehavior() {
        List<SlotText> slots = GboardTopRowSwipeSettings.sanitizeSlots(Arrays.asList("", "A"), Arrays.asList("ignored", ""), Arrays.asList(Boolean.FALSE, Boolean.FALSE), Arrays.asList(" return 'no'; ", " return 'still no'; "), Arrays.asList(Integer.valueOf(0), Integer.valueOf(6000)));
        assertEquals(10, slots.size()); assertEquals("😀", slots.get(0).displayText); assertEquals("ignored", slots.get(0).commitText);
        assertFalse(slots.get(0).isJavaScript); assertEquals("", slots.get(0).scriptText); assertEquals(1000, slots.get(0).timeoutMs);
        assertEquals("A", slots.get(1).displayText); assertEquals("A", slots.get(1).commitText); assertFalse(slots.get(1).isJavaScript);
        assertEquals("", slots.get(1).scriptText); assertEquals(1000, slots.get(1).timeoutMs); assertEquals("😂", slots.get(2).displayText);
        assertEquals("😂", slots.get(2).commitText);
    }
    @Test public void sanitizesJavaScriptSlotsWithTrimmedScriptAndClampedTimeout() {
        List<SlotText> slots = GboardTopRowSwipeSettings.sanitizeSlots(Arrays.asList(" JS ", ""), Arrays.asList("ignored commit", "fallback commit"), Arrays.asList(Boolean.TRUE, Boolean.TRUE), Arrays.asList(" return input; ", "   "), Arrays.asList(Integer.valueOf(6000), Integer.valueOf(0)));
        assertEquals("JS", slots.get(0).displayText); assertEquals("ignored commit", slots.get(0).commitText); assertTrue(slots.get(0).isJavaScript);
        assertEquals("return input;", slots.get(0).scriptText); assertEquals(6000, slots.get(0).timeoutMs); assertEquals("😁", slots.get(1).displayText);
        assertEquals("fallback commit", slots.get(1).commitText); assertTrue(slots.get(1).isJavaScript); assertEquals("", slots.get(1).scriptText);
        assertEquals(1, slots.get(1).timeoutMs);
    }
    @Test public void malformedTimeoutFallsBackToDefault() {
        List<SlotText> slots = GboardTopRowSwipeSettings.sanitizeSlots(Arrays.asList("JS"), Arrays.asList("unused"), Arrays.asList(Boolean.TRUE), Arrays.asList("return 1;"), Arrays.asList((Integer) null));
        assertEquals(1000, slots.get(0).timeoutMs);
    }
    @Test public void changingDisplayAutoFillsCommitWhenCommitWasStillMirrored() {
        SlotText edited = GboardTopRowSwipeSettings.resolveEditedSlot("😀", "😀", "哈", "😀", false); assertEquals("哈", edited.displayText);
        assertEquals("哈", edited.commitText);
    }
    @Test public void manuallyEditedCommitCanMatchOldMirroredDisplay() {
        SlotText edited = GboardTopRowSwipeSettings.resolveEditedSlot("😀", "😀", "哈", "😀", true); assertEquals("哈", edited.displayText);
        assertEquals("😀", edited.commitText);
    }
    @Test public void changingDisplayDoesNotOverwriteCustomizedCommit() {
        SlotText edited = GboardTopRowSwipeSettings.resolveEditedSlot("😀", "custom sentence", "哈", "custom sentence", true);
        assertEquals("哈", edited.displayText); assertEquals("custom sentence", edited.commitText);
    }
    @Test public void blankCommitSavesCurrentDisplayText() {
        SlotText edited = GboardTopRowSwipeSettings.resolveEditedSlot("😀", "custom sentence", "哈", "", false); assertEquals("哈", edited.displayText);
        assertEquals("哈", edited.commitText);
    }
    @Test public void dialogTreatsBlankCommitEditAsAutoFillAgain() {
        assertTrue(GboardTopRowSwipeSlotEditorDialog.commitManuallyEditedAfterUserEdit("custom sentence"));
        assertFalse(GboardTopRowSwipeSlotEditorDialog.commitManuallyEditedAfterUserEdit(""));
        assertFalse(GboardTopRowSwipeSlotEditorDialog.commitManuallyEditedAfterUserEdit("   "));
    }
    @Test public void dialogPlainSaveDropsJavaScriptFieldsAndKeepsAutoFillBehavior() {
        SlotText current = new SlotText("JS", "fallback", true, "return 1;", 2000);
        SlotText edited = GboardTopRowSwipeSlotEditorDialog.slotFromEditorFields(current, false, "Plain", "fallback", "return input;", "3000", false);
        assertEquals("Plain", edited.displayText); assertEquals("fallback", edited.commitText); assertFalse(edited.isJavaScript);
        assertEquals("", edited.scriptText); assertEquals(1000, edited.timeoutMs);
    }
    @Test public void dialogJavaScriptSaveUsesScriptFieldsWithoutPrefixContractAndClampsTimeout() {
        SlotText current = new SlotText("A", "A");
        SlotText edited = GboardTopRowSwipeSlotEditorDialog.slotFromEditorFields(current, true, "JS", "ignored", "return input + '!';", "7500", true);
        assertEquals("JS", edited.displayText); assertEquals("ignored", edited.commitText); assertTrue(edited.isJavaScript);
        assertEquals("return input + '!';", edited.scriptText); assertEquals(7500, edited.timeoutMs);
        SlotText minEdited = GboardTopRowSwipeSlotEditorDialog.slotFromEditorFields(current, true, "JS", "ignored", "return input;", "0", true);
        assertEquals(1, minEdited.timeoutMs);
    }
    @Test public void dialogJavaScriptTestInputUsesSelectedRangeWhenAvailable() {
        assertEquals("500", GboardTopRowSwipeSlotEditorDialog.testInputFromSelection("500USD", 0, 3));
        assertEquals("500", GboardTopRowSwipeSlotEditorDialog.testInputFromSelection("500USD", 0, 3));
        assertEquals("", GboardTopRowSwipeSlotEditorDialog.testInputFromSelection("500USD", 2, 2));
        assertEquals("", GboardTopRowSwipeSlotEditorDialog.testInputFromSelection("500USD", 2, 2));
        assertEquals("", GboardTopRowSwipeSlotEditorDialog.testInputFromSelection("500USD", -1, 3));
    }
    @Test public void dialogJavaScriptTestResultMessageShowsOutputStatus() {
        assertEquals("Output: hello", GboardTopRowSwipeSlotEditorDialog.testResultMessage(true, false, true, "hello", null));
        assertEquals("Finished: no output", GboardTopRowSwipeSlotEditorDialog.testResultMessage(true, false, false, null, null));
        assertEquals("Timed out", GboardTopRowSwipeSlotEditorDialog.testResultMessage(false, true, false, null, "timeout"));
        assertEquals("Failed: boom", GboardTopRowSwipeSlotEditorDialog.testResultMessage(false, false, false, null, "boom"));
    }
    @Test public void slotSummarySeparatesPlainAndJavaScriptSlots() {
        assertEquals("Display: 哈\nInput: 輸入", GboardTopRowSwipeSettingsFeature.slotSummary(new SlotText("哈", "輸入")));
        String summary = GboardTopRowSwipeSettingsFeature.slotSummary(new SlotText("JS", "fallback", true, "return input + '!';\nreturn 'unused';", 2500));
        assertContainsAll(summary, "Display: JS", "JavaScript", "Timeout: 2500 ms");
        assertContainsNone(summary, "Uses selected text input", "No input required");
        assertTrue(summary.contains("Script: return input + '!'; return 'unused';"));
        assertFalse(summary.contains("js:"));
    }
    @Test public void buildScreenUsesSectionedLayoutAndDisablesSubordinateRowsWhenMasterSwitchIsOff() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardTopRowSwipeSettings.ensureDefaults(preferences);
        GboardTopRowSwipeSettings.writeEnabled(preferences, false); GboardTopRowSwipeSettingsFeature feature = new GboardTopRowSwipeSettingsFeature();
        Screen screen = feature.buildScreen(host(preferences)); assertEquals(6, screen.getSections().size());
        assertEquals("General", screen.getSections().get(0).getTitle()); assertEquals("Floating panel", screen.getSections().get(1).getTitle());
        assertEquals("Top-row horizontal swipe", screen.getSections().get(2).getTitle());
        assertEquals("JavaScript", screen.getSections().get(3).getTitle()); assertEquals("Transfer", screen.getSections().get(4).getTitle());
        assertEquals("JavaScript Guide", screen.getSections().get(5).getTitle()); assertNull(screen.getSections().get(5).getDescription());
        assertEquals("Enabled", screen.getRows().get(0).getTitle()); assertTrue(screen.getRows().get(0).isEnabled());
        assertEquals("Manage actions & groups", screen.getRows().get(1).getTitle()); assertTrue(screen.getRows().get(1) instanceof NavigationRow);
        assertEquals("Toolbar panel button", screen.getRows().get(2).getTitle()); assertTrue(screen.getRows().get(2).isRestartRequired());
        assertEquals(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_TOOLBAR_PANEL_ENABLED, screen.getRows().get(2).getRestartKey());
        assertEquals("Auto-close panel after tap", screen.getRows().get(3).getTitle()); assertEquals("Panel columns", screen.getRows().get(4).getTitle());
        assertEquals("Top-row horizontal swipe", screen.getRows().get(5).getTitle());
        assertEquals("Top-row swipe group", screen.getRows().get(6).getTitle()); assertTrue(screen.getRows().get(6) instanceof SelectorRow);
        assertEquals("English QWERTY", screen.getRows().get(7).getTitle()); assertEquals("Zhuyin", screen.getRows().get(8).getTitle());
        assertEquals("Script persistent storage", screen.getRows().get(11).getTitle());
        for (int index = 1; index < 14; index++) {
            assertFalse("Row should be disabled when master switch is off: " + screen.getRows().get(index).getTitle(), screen.getRows().get(index).isEnabled());
        }
        assertEquals("Host APIs", screen.getRows().get(14).getTitle()); assertTrue(screen.getRows().get(14) instanceof NavigationRow);
        assertEquals("Examples", screen.getRows().get(15).getTitle()); assertTrue(screen.getRows().get(15) instanceof NavigationRow);
        assertEquals("Execution Model", screen.getRows().get(16).getTitle());
        assertEquals("Use input for selected text. Return a string to commit it. Each tap starts a fresh QuickJS runtime.", screen.getRows().get(16).getSummary());
        assertEquals("Return & Commit", screen.getRows().get(17).getTitle()); assertEquals("Limits & Fail-Closed", screen.getRows().get(18).getTitle());
        assertEquals("QuickJS-NG Documentation", screen.getRows().get(19).getTitle());
        for (int index = 14; index <= 19; index++) {
            assertTrue("Guide row should stay readable when master switch is off: " + screen.getRows().get(index).getTitle(), screen.getRows().get(index).isEnabled());
        }
        assertEquals(3, feature.getNavigationChildren().size());
        assertTrue(feature.getNavigationChildren().get(0) instanceof GboardTopRowSwipeActionsFeature);
        assertTrue(feature.getNavigationChildren().get(1) instanceof GboardTopRowHostApiDocsFeature);
        assertTrue(feature.getNavigationChildren().get(2) instanceof GboardTopRowExamplesFeature);
    }
    @Test public void examplesSubPageFiltersByCategoryAndKeyword() {
        List<GboardTopRowSwipeSlotActions.JavaScriptExampleSnippet> all = GboardTopRowSwipeSlotActions.buildJavaScriptExamples(GboardTopRowSwipeStrings.from(null));
        assertEquals(15, all.size());
        assertEquals(2, GboardTopRowExamplesFeature.filterExamples(all, GboardTopRowExamplesFeature.CATEGORY_BASICS, "").size());
        assertEquals(7, GboardTopRowExamplesFeature.filterExamples(all, GboardTopRowExamplesFeature.CATEGORY_HOST_APIS, "").size());
        assertEquals(4, GboardTopRowExamplesFeature.filterExamples(all, GboardTopRowExamplesFeature.CATEGORY_NETWORK, "").size());
        assertEquals(2, GboardTopRowExamplesFeature.filterExamples(all, GboardTopRowExamplesFeature.CATEGORY_UTILS, "").size());
        assertEquals(1, GboardTopRowExamplesFeature.filterExamples(all, GboardTopRowExamplesFeature.CATEGORY_HOST_APIS, "showSingleChoice").size());
        assertEquals(1, GboardTopRowExamplesFeature.filterExamples(all, GboardTopRowExamplesFeature.CATEGORY_HOST_APIS, "showMultiChoice").size());
        List<GboardTopRowSwipeSlotActions.JavaScriptExampleSnippet> ipMatches = GboardTopRowExamplesFeature.filterExamples(all, GboardTopRowExamplesFeature.CATEGORY_ALL, "ipify");
        assertEquals(1, ipMatches.size()); assertEquals("Current IP", ipMatches.get(0).title);
        List<GboardTopRowSwipeSlotActions.JavaScriptExampleSnippet> storageMatches = GboardTopRowExamplesFeature.filterExamples(all, GboardTopRowExamplesFeature.CATEGORY_HOST_APIS, "storage.set");
        assertEquals(2, storageMatches.size());
        List<GboardTopRowSwipeSlotActions.JavaScriptExampleSnippet> cursorMatches = GboardTopRowExamplesFeature.filterExamples(all, GboardTopRowExamplesFeature.CATEGORY_HOST_APIS, "moveCursor");
        assertEquals(1, cursorMatches.size());
    }
    @Test public void hostApiDocsCatalogCoversAllNewApisAndUtilitiesCategory() {
        List<GboardTopRowHostApiDocsFeature.ApiDocEntry> catalog = GboardTopRowHostApiDocsFeature.buildCatalog(GboardTopRowSwipeStrings.from(null));
        assertEquals(34, catalog.size());
        assertEquals(8, GboardTopRowHostApiDocsFeature.filterCatalog(catalog, GboardTopRowHostApiDocsFeature.CATEGORY_IO, "").size());
        assertEquals(4, GboardTopRowHostApiDocsFeature.filterCatalog(catalog, GboardTopRowHostApiDocsFeature.CATEGORY_HTTP, "").size());
        assertEquals(8, GboardTopRowHostApiDocsFeature.filterCatalog(catalog, GboardTopRowHostApiDocsFeature.CATEGORY_CURSOR, "").size());
        assertEquals(6, GboardTopRowHostApiDocsFeature.filterCatalog(catalog, GboardTopRowHostApiDocsFeature.CATEGORY_UTILS, "").size());
        assertEquals(1, GboardTopRowHostApiDocsFeature.filterCatalog(catalog, GboardTopRowHostApiDocsFeature.CATEGORY_ALL, "httpFetch").size());
        assertEquals(1, GboardTopRowHostApiDocsFeature.filterCatalog(catalog, GboardTopRowHostApiDocsFeature.CATEGORY_ALL, "formatDate").size());
        assertEquals(1, GboardTopRowHostApiDocsFeature.filterCatalog(catalog, GboardTopRowHostApiDocsFeature.CATEGORY_ALL, "getEditorInfo").size());
        assertEquals(1, GboardTopRowHostApiDocsFeature.filterCatalog(catalog, GboardTopRowHostApiDocsFeature.CATEGORY_IO, "showSingleChoice").size());
        assertEquals(1, GboardTopRowHostApiDocsFeature.filterCatalog(catalog, GboardTopRowHostApiDocsFeature.CATEGORY_IO, "showMultiChoice").size());
    }
    @Test public void panelColumnsSupportOneToTenRangeForTablets() {
        assertEquals(1, GboardTopRowSwipeSettings.sanitizePanelColumns(0)); assertEquals(1, GboardTopRowSwipeSettings.sanitizePanelColumns(1));
        assertEquals(5, GboardTopRowSwipeSettings.sanitizePanelColumns(5)); assertEquals(8, GboardTopRowSwipeSettings.sanitizePanelColumns(8));
        assertEquals(10, GboardTopRowSwipeSettings.sanitizePanelColumns(10)); assertEquals(10, GboardTopRowSwipeSettings.sanitizePanelColumns(99));
        GboardTopRowFloatingPanelRuntime.PanelState tabletState = new GboardTopRowFloatingPanelRuntime.PanelState(true, true, 10, Collections.emptyList(), Collections.emptyList(), "");
        assertEquals(10, tabletState.columnsPerRow);
    }
    @Test public void hostApiDocsCatalogFiltersByCategoryAndKeyword() {
        List<GboardTopRowHostApiDocsFeature.ApiDocEntry> all = GboardTopRowHostApiDocsFeature.buildCatalog(GboardTopRowSwipeStrings.from(null));
        assertTrue(all.size() >= 18);
        List<GboardTopRowHostApiDocsFeature.ApiDocEntry> storageApis = GboardTopRowHostApiDocsFeature.filterCatalog(all, GboardTopRowHostApiDocsFeature.CATEGORY_STORAGE, "");
        assertEquals(6, storageApis.size());
        List<GboardTopRowHostApiDocsFeature.ApiDocEntry> cursorMatches = GboardTopRowHostApiDocsFeature.filterCatalog(all, GboardTopRowHostApiDocsFeature.CATEGORY_ALL, "moveCursor");
        assertEquals(1, cursorMatches.size()); assertEquals("moveCursor(offset)", cursorMatches.get(0).signature);
    }
    @Test public void applyExampleToActionOverwritesTargetSlotAsJavaScriptPreservingGroup() {
        List<SlotText> original = Arrays.asList(new SlotText("s1", "default", "😀", "😀", false, "", 1000), new SlotText("s2", "work", "Note", "Note", false, "", 2500));
        List<SlotText> updated = GboardTopRowSwipeSlotActions.applyExampleToAction(original, "s2", "Current IP", "return httpGet(\"https://api.ipify.org\");");
        assertEquals(2, updated.size()); assertEquals("😀", updated.get(0).displayText); assertFalse(updated.get(0).isJavaScript);
        SlotText target = updated.get(1); assertEquals("s2", target.id); assertEquals("work", target.groupId);
        assertEquals("Current IP", target.displayText); assertTrue(target.isJavaScript);
        assertEquals("return httpGet(\"https://api.ipify.org\");", target.scriptText);
        assertEquals(2500, target.timeoutMs);
    }
    @Test public void reorderingGroupsSyncsActionsAndTopTenSwipeSlots() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardTopRowSwipeSettings.ensureDefaults(preferences);
        List<ActionGroup> groups = Arrays.asList(new ActionGroup("default", ""), new ActionGroup("work", "Work"));
        GboardTopRowSwipeSettings.writeGroups(preferences, groups); List<SlotText> actions = new ArrayList<>();
        for (int i = 0; i < 8; i++) { actions.add(new SlotText("d" + i, "default", "D" + i, "D" + i, false, "", 1000)); }
        for (int i = 0; i < 4; i++) { actions.add(new SlotText("w" + i, "work", "W" + i, "W" + i, false, "", 1000)); }
        GboardTopRowSwipeSettings.writeActions(preferences, actions);
        // Move "work" ahead of "default".
        GboardTopRowSwipeSettings.writeGroups(preferences, Arrays.asList(new ActionGroup("work", "Work"), new ActionGroup("default", "")));
        List<SlotText> updatedActions = GboardTopRowSwipeSettings.readActions(preferences); assertEquals(12, updatedActions.size());
        assertEquals("W0", updatedActions.get(0).displayText); assertEquals("W3", updatedActions.get(3).displayText);
        assertEquals("D0", updatedActions.get(4).displayText);
        // Default swipe group is "default": moving "work" ahead keeps top-row swipe strictly on "default"
        // so adding or reordering scripts in other groups never displaces default top-row emojis/slots.
        List<SlotText> defaultOnlySlots = GboardTopRowSwipeSettings.readSlots(preferences); assertEquals(10, defaultOnlySlots.size());
        assertEquals("D0", defaultOnlySlots.get(0).displayText); assertEquals("D7", defaultOnlySlots.get(7).displayText);
        assertEquals("😉", defaultOnlySlots.get(8).displayText); assertEquals("😊", defaultOnlySlots.get(9).displayText);
        // Selecting "work" binds the top-row swipe slots exclusively to "work".
        GboardTopRowSwipeSettings.writeSwipeGroupId(preferences, "work"); List<SlotText> workSlots = GboardTopRowSwipeSettings.readSlots(preferences);
        assertEquals(10, workSlots.size()); assertEquals("W0", workSlots.get(0).displayText); assertEquals("W3", workSlots.get(3).displayText);
        assertEquals("😃", workSlots.get(4).displayText);
        // Selecting All groups restores cross-group first-10 ordering.
        GboardTopRowSwipeSettings.writeSwipeGroupId(preferences, GboardTopRowSwipeSettings.SWIPE_GROUP_ID_ALL);
        List<SlotText> topTen = GboardTopRowSwipeSettings.readSlots(preferences); assertEquals(10, topTen.size());
        assertEquals("W0", topTen.get(0).displayText); assertEquals("W3", topTen.get(3).displayText); assertEquals("D0", topTen.get(4).displayText);
        assertEquals("D5", topTen.get(9).displayText);
        // Deleting the currently bound swipe group cleanly falls back to "default".
        GboardTopRowSwipeSettings.writeSwipeGroupId(preferences, "work"); assertEquals("work", GboardTopRowSwipeSettings.readSwipeGroupId(preferences));
        GboardTopRowSwipeSettings.writeGroups(preferences, Collections.singletonList(new ActionGroup("default", "")));
        assertEquals(GboardTopRowSwipeSettings.DEFAULT_GROUP_ID, GboardTopRowSwipeSettings.readSwipeGroupId(preferences));
    }
    @Test public void swipeGroupSelectorExportsImportsAndScopesActionBadges() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardTopRowSwipeSettings.ensureDefaults(preferences);
        List<ActionGroup> groups = Arrays.asList(new ActionGroup("scripts", "Scripts"), new ActionGroup("default", ""));
        GboardTopRowSwipeSettings.writeGroups(preferences, groups);
        List<SlotText> actions = Arrays.asList(new SlotText("s1", "scripts", "AI", "AI", true, "return 'ok';", 1000), new SlotText("d1", "default", "😀", "😀", false, "", 1000), new SlotText("d2", "default", "😂", "😂", false, "", 1000));
        GboardTopRowSwipeSettings.writeActions(preferences, actions); GboardTopRowSwipeSettings.writeSwipeGestureEnabled(preferences, true);
        // With swipe group bound to "default", Scripts group has NO Top row badge even though it is first.
        GboardTopRowSwipeActionsFeature actionsFeature = new GboardTopRowSwipeActionsFeature(); actionsFeature.setSelectedGroupId("scripts");
        Screen scriptsScreen = actionsFeature.buildScreen(host(preferences));
        assertEquals("#1", scriptsScreen.getSections().get(2).getItems().get(0).getTitle().toString()); actionsFeature.setSelectedGroupId("default");
        Screen defaultScreen = actionsFeature.buildScreen(host(preferences));
        assertTrue(defaultScreen.getSections().get(2).getItems().get(0).getTitle().toString().contains("Top row #1"));
        assertTrue(defaultScreen.getSections().get(2).getItems().get(1).getTitle().toString().contains("Top row #2"));
        // Main settings screen renders Top-row swipe group SelectorRow showing active group name.
        GboardTopRowSwipeSettingsFeature settingsFeature = new GboardTopRowSwipeSettingsFeature();
        Screen mainScreen = settingsFeature.buildScreen(host(preferences)); SelectorRow groupRow = (SelectorRow) mainScreen.getRows().get(6);
        assertEquals("Top-row swipe group", groupRow.getTitle()); assertEquals("Default", groupRow.getCurrentValue()); assertTrue(groupRow.isEnabled());
        // Switching to "scripts" updates SelectorRow label and moves badges to "scripts".
        GboardTopRowSwipeSettings.writeSwipeGroupId(preferences, "scripts"); mainScreen = settingsFeature.buildScreen(host(preferences));
        assertEquals("Scripts", ((SelectorRow) mainScreen.getRows().get(6)).getCurrentValue()); actionsFeature.setSelectedGroupId("scripts");
        scriptsScreen = actionsFeature.buildScreen(host(preferences));
        assertTrue(scriptsScreen.getSections().get(2).getItems().get(0).getTitle().toString().contains("Top row #1"));
        actionsFeature.setSelectedGroupId("default"); defaultScreen = actionsFeature.buildScreen(host(preferences));
        assertEquals("#1", defaultScreen.getSections().get(2).getItems().get(0).getTitle().toString());
        // Export / import preserves swipeGroupId cleanly.
        String exported = GboardTopRowSwipeSettings.exportSettings("", GboardTopRowSwipeSettings.defaultJavaScriptRuntimeLimits(), groups, GboardTopRowSwipeSettings.DEFAULT_PANEL_COLUMNS, "scripts", actions);
        ExportedSettings parsed = GboardTopRowSwipeSettings.parseExportedSettings(exported); assertEquals("scripts", parsed.swipeGroupId);
        InMemoryPrefs importedPrefs = new InMemoryPrefs(); GboardTopRowSwipeSettings.ensureDefaults(importedPrefs);
        GboardTopRowSwipeSettings.writeImportedSettings(importedPrefs, parsed);
        assertEquals("scripts", GboardTopRowSwipeSettings.readSwipeGroupId(importedPrefs));
        RuntimeSettings runtime = GboardTopRowSwipeSettings.readStrictRuntimeSettings(importedPrefs); assertTrue(runtime.available);
        assertEquals("scripts", runtime.swipeGroupId); assertEquals("AI", runtime.slots.get(0).displayText);
        // Importing a hand-crafted backup whose custom group ID collides with SWIPE_GROUP_ID_ALL ("__all__")
        // migrates that custom group to a disjoint ID so it remains independently selectable.
        String collidingBackup = "{\n" + "  \"format\": \"gboardpatches.snippets-scripts\",\n" + "  \"version\": 1,\n" + "  \"swipeGroupId\": \"__all__\",\n" + "  \"groups\": [\n" + "    {\"id\": \"default\", \"name\": \"\"},\n" + "    {\"id\": \"__all__\", \"name\": \"CustomAll\"}\n" + "  ],\n" + "  \"actions\": [\n" + "    {\"id\": \"d1\", \"groupId\": \"default\", \"displayText\": \"D1\", \"commitText\": \"D1\"},\n" + "    {\"id\": \"c1\", \"groupId\": \"__all__\", \"displayText\": \"C1\", \"commitText\": \"C1\"}\n" + "  ]\n" + "}";
        ExportedSettings migrated = GboardTopRowSwipeSettings.parseExportedSettings(collidingBackup); assertEquals(2, migrated.groups.size());
        String customGroupId = migrated.groups.get(1).id; assertFalse(GboardTopRowSwipeSettings.SWIPE_GROUP_ID_ALL.equals(customGroupId));
        assertEquals("CustomAll", migrated.groups.get(1).name); assertEquals(customGroupId, migrated.slots.get(1).groupId);
        assertEquals(GboardTopRowSwipeSettings.SWIPE_GROUP_ID_ALL, migrated.swipeGroupId);
        List<SlotText> customOnly = GboardTopRowSwipeSettings.resolveSwipeSlots(migrated.slots, migrated.groups, customGroupId, 30_000);
        assertEquals("C1", customOnly.get(0).displayText);
    }
    @Test public void addExampleAsNewActionAppendsToSelectedGroupWithoutReplacingExistingSlots() {
        List<SlotText> original = Arrays.asList(new SlotText("s1", "default", "😀", "😀", false, "", 1000), new SlotText("s2", "default", "😂", "😂", false, "", 1000));
        List<SlotText> updated = GboardTopRowSwipeSlotActions.addExampleAsNewAction(original, "scripts", "Study Prompt", "return showSingleChoice('T', ['A']);");
        assertEquals(3, updated.size()); assertEquals("😀", updated.get(0).displayText); assertEquals("😂", updated.get(1).displayText);
        SlotText added = updated.get(2); assertEquals("scripts", added.groupId); assertEquals("Study Prompt", added.displayText);
        assertTrue(added.isJavaScript); assertEquals("return showSingleChoice('T', ['A']);", added.scriptText);
        assertFalse("s1".equals(added.id) || "s2".equals(added.id));
    }
    @Test public void reorderActionsByGroupOrdersOnlyReordersTargetGroup() {
        List<ActionGroup> groups = Arrays.asList(new ActionGroup("default", ""), new ActionGroup("work", "Work"));
        List<SlotText> actions = Arrays.asList(new SlotText("d1", "default", "D1", "D1", false, "", 1000), new SlotText("d2", "default", "D2", "D2", false, "", 1000), new SlotText("w1", "work", "W1", "W1", false, "", 1000), new SlotText("w2", "work", "W2", "W2", false, "", 1000));
        Map<String, List<String>> orders = new HashMap<>(); orders.put("work", Arrays.asList("w2", "w1"));
        List<SlotText> reordered = GboardTopRowSwipeSettings.reorderActionsByGroupOrders(actions, groups, orders); assertEquals(4, reordered.size());
        assertEquals("d1", reordered.get(0).id); assertEquals("d2", reordered.get(1).id); assertEquals("w2", reordered.get(2).id);
        assertEquals("w1", reordered.get(3).id);
    }
    @Test public void actionsSubScreenFiltersActionsBySelectedGroup() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardTopRowSwipeSettings.ensureDefaults(preferences);
        GboardTopRowSwipeSettings.writeGroups(preferences, Arrays.asList(new ActionGroup("default", ""), new ActionGroup("ai", "AI")));
        GboardTopRowSwipeSettings.writeActions(preferences, Arrays.asList(new SlotText("d1", "default", "😀", "😀", false, "", 1000), new SlotText("a1", "ai", "Sum", "Sum", false, "", 1000), new SlotText("a2", "ai", "Fix", "Fix", false, "", 1000)));
        GboardTopRowSwipeActionsFeature subFeature = new GboardTopRowSwipeActionsFeature();
        Screen defaultScreen = subFeature.buildScreen(host(preferences)); assertEquals(3, defaultScreen.getSections().size());
        assertEquals(4, defaultScreen.getSections().get(1).getItems().size());
        assertEquals("Reset slots", defaultScreen.getSections().get(1).getItems().get(3).getTitle());
        assertEquals(1, defaultScreen.getSections().get(2).getItems().size());
        assertEquals("#1", defaultScreen.getSections().get(2).getItems().get(0).getTitle().toString());
        assertTrue(defaultScreen.getSections().get(2).getItems().get(0).getSummary().contains("😀")); subFeature.setSelectedGroupId("ai");
        Screen aiScreen = subFeature.buildScreen(host(preferences)); assertEquals(2, aiScreen.getSections().get(2).getItems().size());
        assertEquals("#1", aiScreen.getSections().get(2).getItems().get(0).getTitle().toString());
        assertTrue(aiScreen.getSections().get(2).getItems().get(0).getSummary().contains("Sum"));
        assertEquals("#2", aiScreen.getSections().get(2).getItems().get(1).getTitle().toString());
        assertTrue(aiScreen.getSections().get(2).getItems().get(1).getSummary().contains("Fix"));
    }
    @Test public void toolbarPanelRowIncludesImagePreviewAndNoSwipeSectionExists() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardTopRowSwipeSettings.ensureDefaults(preferences);
        GboardTopRowSwipeSettingsFeature feature = new GboardTopRowSwipeSettingsFeature(); Screen screen = feature.buildScreen(host(preferences));
        Row enabledRow = screen.getSections().get(0).getItems().get(0); assertEquals("Enabled", enabledRow.getTitle());
        assertNull(enabledRow.getPreviewSpec()); Row toolbarPanelRow = screen.getSections().get(1).getItems().get(0);
        assertEquals("Toolbar panel button", toolbarPanelRow.getTitle()); assertNotNull(toolbarPanelRow.getPreviewSpec());
        assertEquals("Toolbar panel button", toolbarPanelRow.getPreviewSpec().getTitle());
        assertEquals(1, toolbarPanelRow.getPreviewSpec().getMediaItems().size());
        assertTrue(toolbarPanelRow.getPreviewSpec().getMediaItems().get(0) instanceof PreviewImage);
        PreviewImage panelPreviewImage = (PreviewImage) toolbarPanelRow.getPreviewSpec().getMediaItems().get(0);
        assertEquals("settings-previews/keyboard/gboard_top_row_toolbar_panel_preview.png", panelPreviewImage.getAssetPath());
        assertEquals("", panelPreviewImage.getCaption()); assertEquals("Top-row horizontal swipe", screen.getSections().get(2).getTitle());
        assertEquals("JavaScript", screen.getSections().get(3).getTitle());
    }
    @Test public void toolbarPanelPreviewAssetExists() {
        assertTrue(Files.exists(java.nio.file.Path.of("../../patches/src/main/resources/settings-previews/keyboard/" + "gboard_top_row_toolbar_panel_preview.png")));
    }
    @Test public void slotPreferenceKeysAreOneBasedAndZeroPadded() {
        assertEquals("pref_top_row_swipe_slot_01_display", GboardTopRowSwipeSettings.displayPreferenceKey(0));
        assertEquals("pref_top_row_swipe_slot_10_commit", GboardTopRowSwipeSettings.commitPreferenceKey(9));
        assertEquals("pref_top_row_swipe_slot_01_is_js", GboardTopRowSwipeSettings.isJavaScriptPreferenceKey(0));
        assertEquals("pref_top_row_swipe_slot_10_script", GboardTopRowSwipeSettings.scriptPreferenceKey(9));
        assertEquals("pref_top_row_swipe_slot_01_timeout", GboardTopRowSwipeSettings.timeoutPreferenceKey(0));
    }
    @Test public void nullSlotListsFallBackToDefaults() {
        List<SlotText> slots = GboardTopRowSwipeSettings.sanitizeSlots(null, Collections.emptyList()); assertEquals(10, slots.size());
        assertEquals("😀", slots.get(0).displayText); assertEquals("😊", slots.get(9).commitText);
    }
    @Test public void resetSlotRestoresOnlyTheSelectedSlot() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardTopRowSwipeSettings.writeSlots(preferences, customSlots());
        GboardTopRowSwipeSettings.resetSlot(preferences, 2); List<SlotText> slots = GboardTopRowSwipeSettings.readSlots(preferences);
        assertEquals("D1", slots.get(0).displayText); assertEquals("C1", slots.get(0).commitText); assertEquals("😂", slots.get(2).displayText);
        assertEquals("😂", slots.get(2).commitText); assertEquals("D4", slots.get(3).displayText); assertEquals("C4", slots.get(3).commitText);
    }
    @Test public void exportedSlotsRoundTripExplicitSlotConfigs() {
        List<SlotText> slots = Arrays.asList(new SlotText("哈", "輸入一句話"), new SlotText("JS", "commit ignored", true, " return input + '!'; ", 6000), new SlotText("B", "Beta"), new SlotText("C", "Gamma"), new SlotText("D", "Delta"), new SlotText("E", "Line 1\nLine 2"), new SlotText("F", "value=with=equals"), new SlotText("G", "value:with:colon"), new SlotText("H", "value\\with\\slash"), new SlotText("I", "Final"));
        String exported = GboardTopRowSwipeSettings.exportSlots(slots); List<SlotText> parsed = GboardTopRowSwipeSettings.parseExportedSlots(exported);
        assertTrue(exported.trim().startsWith("{"));
        assertContainsAll(exported, "\"format\": \"gboardpatches.snippets-scripts\"", "\"version\": 1", "\"displayText\"", "\"commitText\"");
        assertContainsAll(exported, "\"isJavaScript\"", "\"scriptText\"", "\"timeoutMs\""); assertFalse(exported.contains("\"requiresInput\""));
        assertTrue(exported.contains("\"actions\"")); assertFalse(exported.contains("\"slots\"")); assertEquals(10, parsed.size());
        assertEquals("哈", parsed.get(0).displayText); assertEquals("輸入一句話", parsed.get(0).commitText); assertFalse(parsed.get(0).isJavaScript);
        assertEquals("", parsed.get(0).scriptText); assertEquals(1000, parsed.get(0).timeoutMs); assertEquals("JS", parsed.get(1).displayText);
        assertEquals("commit ignored", parsed.get(1).commitText); assertTrue(parsed.get(1).isJavaScript);
        assertEquals("return input + '!';", parsed.get(1).scriptText); assertEquals(6000, parsed.get(1).timeoutMs);
        assertEquals("Line 1\nLine 2", parsed.get(5).commitText); assertEquals("value=with=equals", parsed.get(6).commitText);
        assertEquals("value:with:colon", parsed.get(7).commitText); assertEquals("value\\with\\slash", parsed.get(8).commitText);
    }
    @Test public void importSupportsLegacyCustomTopRowExportFormat() {
        String legacyExport = """
                {
                  "format": "gboardpatches.top-row-swipe.slots",
                  "version": 3,
                  "panelColumns": 4,
                  "globalJavaScript": "const legacyHelper = 42;",
                  "groups": [
                    {"id": "default", "name": ""},
                    {"id": "work", "name": "Work"}
                  ],
                  "slots": [
                    {"id": "slot_01", "groupId": "default", "displayText": "Hi", "commitText": "Hello", "isJavaScript": false, "scriptText": "", "timeoutMs": 1000, "autoUseAllInput": false},
                    {"id": "slot_02", "groupId": "work", "displayText": "JS", "commitText": "JS", "isJavaScript": true, "scriptText": "return 'ok';", "timeoutMs": 2000, "autoUseAllInput": true}
                  ]
                }
                """;
        ExportedSettings parsed = GboardTopRowSwipeSettings.parseExportedSettings(legacyExport); assertEquals(4, parsed.panelColumns);
        assertEquals("const legacyHelper = 42;", parsed.globalJavaScript); assertEquals(2, parsed.groups.size()); assertEquals(2, parsed.slots.size());
        assertEquals("Hi", parsed.slots.get(0).displayText); assertEquals("Hello", parsed.slots.get(0).commitText);
        assertEquals("work", parsed.slots.get(1).groupId); assertTrue(parsed.slots.get(1).isJavaScript); assertTrue(parsed.slots.get(1).autoUseAllInput);
    }
    @Test public void exportedJavaScriptScriptTextEscapesAndRoundTripsSpecialCharacters() {
        String script = "const text = \"quote=\\\" backslash=\\\\\";\n" + "const tab = \"\t\";\r" + "const separators = \"\u2028\u2029\";\n" + "return input + text + tab + separators;";
        List<SlotText> slots = new ArrayList<>(GboardTopRowSwipeSettings.defaultSlots()); slots.set(1, new SlotText("JS", "fallback", true, script, 1234));
        String exported = GboardTopRowSwipeSettings.exportSlots(slots); List<SlotText> parsed = GboardTopRowSwipeSettings.parseExportedSlots(exported);
        assertContainsAll(exported, "quote=\\\\\\\"", "backslash=\\\\\\\\", "\\n", "\\r", "\\t", "\\u2028", "\\u2029");
        assertEquals(script.trim(), parsed.get(1).scriptText); assertTrue(parsed.get(1).isJavaScript); assertEquals(1234, parsed.get(1).timeoutMs);
    }
    @Test public void exportedSettingsRoundTripGlobalJavaScript() {
        String globalJavaScript = "function oai(prompt) {\n" + "  return prompt.toUpperCase();\n" + "}";
        JavaScriptRuntimeLimits javaScriptRuntimeLimits = new JavaScriptRuntimeLimits(2 * 1024 * 1024, 12_000, 16 * 1024 * 1024, 1024 * 1024);
        List<SlotText> slots = new ArrayList<>(GboardTopRowSwipeSettings.defaultSlots());
        slots.set(0, new SlotText("JS", "fallback", true, "return oai(input);", 2500));
        String exported = GboardTopRowSwipeSettings.exportSettings(globalJavaScript, javaScriptRuntimeLimits, slots);
        ExportedSettings parsed = GboardTopRowSwipeSettings.parseExportedSettings(exported);
        assertContainsAll(exported, "\"globalJavaScript\"", "\"responseBodyLimitBytes\"", "\"timeoutMaxMs\"", "\"memoryLimitBytes\"");
        assertContainsAll(exported, "\"maxStackBytes\""); assertEquals(globalJavaScript, parsed.globalJavaScript);
        assertEquals(javaScriptRuntimeLimits.responseBodyLimitBytes, parsed.javaScriptRuntimeLimits.responseBodyLimitBytes);
        assertEquals(javaScriptRuntimeLimits.timeoutMaxMs, parsed.javaScriptRuntimeLimits.timeoutMaxMs);
        assertEquals(javaScriptRuntimeLimits.memoryLimitBytes, parsed.javaScriptRuntimeLimits.memoryLimitBytes);
        assertEquals(javaScriptRuntimeLimits.maxStackBytes, parsed.javaScriptRuntimeLimits.maxStackBytes); assertEquals(10, parsed.slots.size());
        assertEquals("JS", parsed.slots.get(0).displayText); assertTrue(parsed.slots.get(0).isJavaScript);
        assertEquals("return oai(input);", parsed.slots.get(0).scriptText); assertEquals(2500, parsed.slots.get(0).timeoutMs);
    }
    @Test public void importedLegacySettingsWithoutGlobalJavaScriptDefaultToBlank() {
        String exported = "{\n" + "  \"format\": \"gboardpatches.top-row-swipe.slots\",\n" + "  \"version\": 3,\n" + "  \"slots\": [\n" + "    {\"displayText\": \"一\", \"commitText\": \"一\"},\n" + "    {\"displayText\": \"二\"},\n" + "    {\"displayText\": \"三\"},\n" + "    {\"displayText\": \"四\"},\n" + "    {\"displayText\": \"五\"},\n" + "    {\"displayText\": \"六\"},\n" + "    {\"displayText\": \"七\"},\n" + "    {\"displayText\": \"八\"},\n" + "    {\"displayText\": \"九\"},\n" + "    {\"displayText\": \"十\"}\n" + "  ]\n" + "}";
        ExportedSettings parsed = GboardTopRowSwipeSettings.parseExportedSettings(exported); assertEquals("", parsed.globalJavaScript);
        assertEquals(GboardTopRowSwipeSettings.DEFAULT_RESPONSE_BODY_LIMIT_BYTES, parsed.javaScriptRuntimeLimits.responseBodyLimitBytes);
        assertEquals(GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MAX_MS, parsed.javaScriptRuntimeLimits.timeoutMaxMs); assertEquals(10, parsed.slots.size());
        assertEquals("一", parsed.slots.get(0).commitText);
    }
    @Test public void parseExportedSettingsRejectsPresentButWrongFieldTypes() {
        String exported = exportedSettingsTextForImportTests();
        assertImportRejected(replaceFirstLiteral(exported, "\"globalJavaScript\": \"function helper(value) { return value; }\"", "\"globalJavaScript\": true"));
        assertImportRejected(replaceFirstLiteral(exported, "\"commitText\": \"commit ignored\"", "\"commitText\": false"));
        assertImportRejected(replaceFirstLiteral(exported, "\"isJavaScript\": true", "\"isJavaScript\": \"true\""));
        assertImportRejected(replaceFirstLiteral(exported, "\"timeoutMs\": 2500", "\"timeoutMs\": \"2500\""));
    }
    @Test public void importedBlankPlainSlotFallsBackToDisplay() {
        String exported = "{\n" + "  \"format\": \"gboardpatches.top-row-swipe.slots\",\n" + "  \"version\": 3,\n" + "  \"slots\": [\n" + "    {\"displayText\": \"一\", \"commitText\": \"\"," + " \"isJavaScript\": false},\n" + "    {\"displayText\": \"二\"},\n" + "    {\"displayText\": \"三\"},\n" + "    {\"displayText\": \"四\"},\n" + "    {\"displayText\": \"五\"},\n" + "    {\"displayText\": \"六\"},\n" + "    {\"displayText\": \"七\"},\n" + "    {\"displayText\": \"八\"},\n" + "    {\"displayText\": \"九\"},\n" + "    {\"displayText\": \"十\"}\n" + "  ]\n" + "}";
        List<SlotText> parsed = GboardTopRowSwipeSettings.parseExportedSlots(exported); assertEquals("一", parsed.get(0).displayText);
        assertEquals("一", parsed.get(0).commitText); assertEquals("十", parsed.get(9).commitText);
    }
    @Test public void importedSettingsWriteSlotsAndGlobalJavaScriptAtomically() throws Exception {
        InMemoryPrefs preferences = new InMemoryPrefs(); List<SlotText> initialSlots = customSlots();
        GboardTopRowSwipeSettings.writeSlots(preferences, initialSlots); GboardTopRowSwipeSettings.writeGlobalJavaScript(preferences, "old helper");
        preferences.setFailOnApplyNumber(preferences.getApplyCount() + 1);
        ExportedSettings imported = GboardTopRowSwipeSettings.parseExportedSettings(exportedSettingsTextForImportTests());
        try {
            invokeWriteImportedSettings(preferences, imported); fail("Expected injected apply failure.");
        } catch (RuntimeException expected) { assertEquals("Injected apply failure", expected.getMessage()); }
        List<SlotText> storedSlots = GboardTopRowSwipeSettings.readSlots(preferences); assertEquals(3, preferences.getApplyCount());
        assertEquals("D1", storedSlots.get(0).displayText); assertEquals("C1", storedSlots.get(0).commitText);
        assertEquals("old helper", GboardTopRowSwipeSettings.readGlobalJavaScript(preferences));
    }
    @Test(expected = IllegalArgumentException.class) public void importRejectsOldVersionFormat() {
        String exported = "{\n" + "  \"format\": \"gboardpatches.top-row-swipe.slots\",\n" + "  \"version\": 1,\n" + "  \"slots\": [\n" + "    {\"display\": \"一\", \"commit\": \"一\"},\n" + "    {\"display\": \"二\"},\n" + "    {\"display\": \"三\"},\n" + "    {\"display\": \"四\"},\n" + "    {\"display\": \"五\"},\n" + "    {\"display\": \"六\"},\n" + "    {\"display\": \"七\"},\n" + "    {\"display\": \"八\"},\n" + "    {\"display\": \"九\"},\n" + "    {\"display\": \"十\"}\n" + "  ]\n" + "}";
        GboardTopRowSwipeSettings.parseExportedSlots(exported);
    }
    @Test(expected = IllegalArgumentException.class) public void importRejectsUnknownLegacyFormat() {
        String exported = "{\n" + "  \"format\": \"legacy.gboard.top-row-swipe.slots\",\n" + "  \"version\": 2,\n" + "  \"slots\": [\n" + "    {\"displayText\": \"一\"},\n" + "    {\"displayText\": \"二\"},\n" + "    {\"displayText\": \"三\"},\n" + "    {\"displayText\": \"四\"},\n" + "    {\"displayText\": \"五\"},\n" + "    {\"displayText\": \"六\"},\n" + "    {\"displayText\": \"七\"},\n" + "    {\"displayText\": \"八\"},\n" + "    {\"displayText\": \"九\"},\n" + "    {\"displayText\": \"十\"}\n" + "  ]\n" + "}";
        GboardTopRowSwipeSettings.parseExportedSlots(exported);
    }
    @Test(expected = IllegalArgumentException.class) public void importRejectsNonIntegerVersion() {
        String exported = "{\n" + "  \"format\": \"gboardpatches.top-row-swipe.slots\",\n" + "  \"version\": 1.5,\n" + "  \"slots\": [\n" + "    {\"displayText\": \"一\"},\n" + "    {\"displayText\": \"二\"},\n" + "    {\"displayText\": \"三\"},\n" + "    {\"displayText\": \"四\"},\n" + "    {\"displayText\": \"五\"},\n" + "    {\"displayText\": \"六\"},\n" + "    {\"displayText\": \"七\"},\n" + "    {\"displayText\": \"八\"},\n" + "    {\"displayText\": \"九\"},\n" + "    {\"displayText\": \"十\"}\n" + "  ]\n" + "}";
        GboardTopRowSwipeSettings.parseExportedSlots(exported);
    }
    @Test public void strictRuntimeSettingsRejectMalformedPersistedValues() {
        Map<String, Object> values = validPersistedRuntimeValues();
        assertTrue(GboardTopRowSwipeSettings.strictRuntimeSettingsFromValues(values).available);
        values.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ENABLED, "maybe");
        assertFalse(GboardTopRowSwipeSettings.strictRuntimeSettingsFromValues(values).available); values = validPersistedRuntimeValues();
        values.put(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_TOOLBAR_PANEL_ENABLED, "maybe");
        assertFalse(GboardTopRowSwipeSettings.strictRuntimeSettingsFromValues(values).available); values = validPersistedRuntimeValues();
        values.put(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_PANEL_COLUMNS, "wide");
        assertFalse(GboardTopRowSwipeSettings.strictRuntimeSettingsFromValues(values).available); values = validPersistedRuntimeValues();
        values.put(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_GROUPS_JSON, 123);
        assertFalse(GboardTopRowSwipeSettings.strictRuntimeSettingsFromValues(values).available); values = validPersistedRuntimeValues();
        values.put(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_SWIPE_GROUP_ID, 123);
        assertFalse(GboardTopRowSwipeSettings.strictRuntimeSettingsFromValues(values).available); values = validPersistedRuntimeValues();
        values.put(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_ACTIONS_JSON, Boolean.TRUE);
        assertFalse(GboardTopRowSwipeSettings.strictRuntimeSettingsFromValues(values).available); values = validPersistedRuntimeValues();
        values.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GLOBAL_JAVA_SCRIPT, Boolean.TRUE);
        assertFalse(GboardTopRowSwipeSettings.strictRuntimeSettingsFromValues(values).available); values = validPersistedRuntimeValues();
        values.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_TIMEOUT_MAX_MS, "slow");
        assertFalse(GboardTopRowSwipeSettings.strictRuntimeSettingsFromValues(values).available); values = validPersistedRuntimeValues();
        values.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_MEMORY_LIMIT_BYTES, Boolean.TRUE);
        assertFalse(GboardTopRowSwipeSettings.strictRuntimeSettingsFromValues(values).available);
    }
    @Test public void strictRuntimeSettingsExposeSanitizedExplicitSlotConfigs() {
        Map<String, Object> values = validPersistedRuntimeValues(); values.put(GboardTopRowSwipeSettings.displayPreferenceKey(0), " JS ");
        values.put(GboardTopRowSwipeSettings.commitPreferenceKey(0), "ignored commit");
        values.put(GboardTopRowSwipeSettings.isJavaScriptPreferenceKey(0), Boolean.TRUE);
        values.put(GboardTopRowSwipeSettings.scriptPreferenceKey(0), " return input; ");
        values.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_TIMEOUT_MAX_MS, Integer.valueOf(1500));
        values.put(GboardTopRowSwipeSettings.timeoutPreferenceKey(0), Integer.valueOf(6000));
        RuntimeSettings runtimeSettings = GboardTopRowSwipeSettings.strictRuntimeSettingsFromValues(values); assertTrue(runtimeSettings.available);
        assertEquals("JS", runtimeSettings.slots.get(0).displayText); assertEquals("ignored commit", runtimeSettings.slots.get(0).commitText);
        assertTrue(runtimeSettings.slots.get(0).isJavaScript); assertEquals("return input;", runtimeSettings.slots.get(0).scriptText);
        assertEquals(1500, runtimeSettings.slots.get(0).timeoutMs);
    }
    @Test public void strictRuntimeSettingsExposeGlobalJavaScript() {
        Map<String, Object> values = validPersistedRuntimeValues();
        String globalJavaScript = "function helper(value) { return value; }";
        values.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GLOBAL_JAVA_SCRIPT, globalJavaScript);
        RuntimeSettings runtimeSettings = GboardTopRowSwipeSettings.strictRuntimeSettingsFromValues(values); assertTrue(runtimeSettings.available);
        assertEquals(globalJavaScript, runtimeSettings.globalJavaScript);
    }
    @Test public void strictRuntimeSettingsExposeJavaScriptRuntimeLimits() {
        Map<String, Object> values = validPersistedRuntimeValues();
        values.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_RESPONSE_BODY_LIMIT_BYTES, Integer.valueOf(2 * 1024 * 1024));
        values.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_TIMEOUT_MAX_MS, Integer.valueOf(12_000));
        values.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_MEMORY_LIMIT_BYTES, Integer.valueOf(16 * 1024 * 1024));
        values.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_MAX_STACK_BYTES, Integer.valueOf(1024 * 1024));
        RuntimeSettings runtimeSettings = GboardTopRowSwipeSettings.strictRuntimeSettingsFromValues(values); assertTrue(runtimeSettings.available);
        assertEquals(2 * 1024 * 1024, runtimeSettings.javaScriptRuntimeLimits.responseBodyLimitBytes);
        assertEquals(12_000, runtimeSettings.javaScriptRuntimeLimits.timeoutMaxMs);
        assertEquals(16 * 1024 * 1024, runtimeSettings.javaScriptRuntimeLimits.memoryLimitBytes);
        assertEquals(1024 * 1024, runtimeSettings.javaScriptRuntimeLimits.maxStackBytes);
    }
    @Test public void copiesLocalMirrorValuesIntoRemotePreferencesGroup() {
        InMemoryPrefs localPreferences = new InMemoryPrefs(); GboardTopRowSwipeSettings.ensureDefaults(localPreferences);
        GboardTopRowSwipeSettings.writeEnabled(localPreferences, true); GboardTopRowSwipeSettings.writeToolbarPanelEnabled(localPreferences, true);
        GboardTopRowSwipeSettings.writePanelAutoClose(localPreferences, false);
        GboardTopRowSwipeSettings.writeGlobalJavaScript(localPreferences, "function helper(value) { return value; }");
        GboardTopRowSwipeSettings.writeJavaScriptRuntimeLimits(localPreferences, new JavaScriptRuntimeLimits(2 * 1024 * 1024, 20_000, 16 * 1024 * 1024, 1024 * 1024));
        GboardTopRowSwipeSettings.writeSlot(localPreferences, 0, new SlotText("JS", "commit ignored", true, "return input;", 2500));
        InMemoryPrefs remotePreferences = new InMemoryPrefs();
        assertTrue(GboardTopRowSwipeSettings.copyToRemotePreferences(localPreferences, remotePreferences));
        assertEquals("true", remotePreferences.getString(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_ENABLED, null));
        assertEquals("true", remotePreferences.getString(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_TOOLBAR_PANEL_ENABLED, null));
        assertEquals(GboardTopRowSwipeSettings.DEFAULT_SWIPE_GROUP_ID, remotePreferences.getString(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_SWIPE_GROUP_ID, null));
        assertEquals("false", remotePreferences.getString(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_PANEL_AUTO_CLOSE, null));
        assertEquals("function helper(value) { return value; }", remotePreferences.getString(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_GLOBAL_JAVA_SCRIPT, null));
        assertEquals(Integer.toString(2 * 1024 * 1024), remotePreferences.getString(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_JS_RESPONSE_BODY_LIMIT_BYTES, null));
        assertEquals("20000", remotePreferences.getString(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_JS_TIMEOUT_MAX_MS, null));
        assertEquals(Integer.toString(16 * 1024 * 1024), remotePreferences.getString(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_JS_MEMORY_LIMIT_BYTES, null));
        assertEquals(Integer.toString(1024 * 1024), remotePreferences.getString(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_JS_MAX_STACK_BYTES, null));
        assertFalse(remotePreferences.contains("pref_top_row_swipe_zhuyin_enabled"));
        assertFalse(remotePreferences.contains("pref_top_row_swipe_english_qwerty_enabled"));
        RuntimeSettings remote = GboardTopRowSwipeSettings.readStrictRuntimeSettings(remotePreferences); assertTrue(remote.available);
        assertFalse(remote.panelAutoClose); assertEquals("JS", remote.actions.get(0).displayText); assertTrue(remote.actions.get(0).isJavaScript);
        assertEquals(2500, remote.actions.get(0).timeoutMs);
    }
    @Test public void sourceUsesContextBasedWritersFromSettingsFeature() throws Exception {
        String normalizedSource = readCombinedSettingsSources("GboardTopRowSwipeScreenBuilder.java", "GboardTopRowSwipeSlotRows.java", "GboardTopRowSwipeSlotActions.java").replaceAll("\\s+", " ");
        assertFalse(normalizedSource.contains("static void markStructure("));
        assertContainsAll(normalizedSource, "GboardTopRowSwipeSettings.writeEnabled(context, value)");
        assertContainsAll(normalizedSource, "GboardTopRowSwipeSettings.writeToolbarPanelEnabled(context, value)");
        assertContainsAll(normalizedSource, "GboardTopRowSwipeSettings.writePanelAutoClose(context, value)");
        assertContainsAll(normalizedSource, "GboardTopRowSwipeSettings.writeGlobalJavaScript(context,");
        assertContainsAll(normalizedSource, "GboardTopRowSwipeSettings.writeJavaScriptRuntimeLimits(context,");
        assertContainsAll(normalizedSource, "GboardTopRowSwipeSettings.writeImportedSettings(context, imported)");
    }
    @Test public void settingsFeatureSourceUsesDedicatedJavaScriptSectionAndRuntimeLimitsRow() throws Exception {
        String normalizedSource = readCombinedSettingsSources("GboardTopRowSwipeScreenBuilder.java", "GboardTopRowSwipeSlotRows.java").replaceAll("\\s+", " ");
        assertFalse(normalizedSource.contains("static void markStructure("));
        assertContainsAll(normalizedSource, "strings.sectionJavaScript", "new ShowJavaScriptRuntimeLimitsAction(");
        assertContainsAll(normalizedSource, "new GboardPatchesSettingsContract.SelectorRow( strings.javaScriptRuntimeLimitsTitle");
        assertContainsAll(normalizedSource, "new GboardPatchesSettingsContract.Section( strings.sectionJavaScript, javaScriptRows)");
    }
    @Test public void runtimeLimitsDialogSourceAddsContentPadding() throws Exception {
        String source = readMainSource("toprowswipe/" + "GboardTopRowSwipeSlotActions.java");
        assertContainsAll(source, "int dialogHorizontalPadding = dp(activity, 20);", "int dialogVerticalPadding = dp(activity, 16);");
        assertContainsAll(source, "content.setPadding(dialogHorizontalPadding, dialogVerticalPadding,");
    }
    @Test public void globalJavaScriptEditorSourceUsesLockedCompactPreviewBehavior() throws Exception {
        String source = readMainSource("toprowswipe/" + "GboardTopRowSwipeSlotActions.java");
        assertContainsAll(source, "Typeface.SANS_SERIF", "setKeyListener(null)", "setHorizontallyScrolling(true)");
        assertContainsAll(source, "setHorizontalScrollBarEnabled(true)", "editorLockedState", "editorUnlockedState", "showSoftInputForEditor");
        assertContainsAll(source, "setShowSoftInputOnFocus(", "setTextIsSelectable(true)", "setOnFocusChangeListener", "FLAG_ALT_FOCUSABLE_IM");
        assertContainsAll(source, "showSoftInputForEditor(input, true)", "showSoftInputForEditor(input, false)");
        assertContainsNone(source, "editorUnlockButton", "editorLockButton");
    }
    @Test public void globalJavaScriptEditorClearButtonOnlyClearsDraftUntilUserSaves() throws Exception {
        String source = readMainSource("toprowswipe/" + "GboardTopRowSwipeSlotActions.java");
        String marker = "dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(" + "GboardTopRowSwipeUiSafety.click(";
        int start = source.indexOf(marker); assertTrue(start >= 0);
        int end = source.indexOf("}));", start);
        assertTrue(end > start); String neutralHandler = source.substring(start, end); assertTrue(neutralHandler.contains("input.setText(\"\");"));
        assertContainsNone(neutralHandler, "writeGlobalJavaScript", "safeRefresh(host)", "dialog.dismiss()");
    }
    @Test public void slotJavaScriptEditorSourceUsesLockedCompactPreviewBehavior() throws Exception {
        String source = readMainSource("toprowswipe/" + "GboardTopRowSwipeSlotEditorDialog.java");
        assertContainsAll(source, "Typeface.SANS_SERIF", "setKeyListener(null)", "setHorizontallyScrolling(true)");
        assertContainsAll(source, "setHorizontalScrollBarEnabled(true)", "editorLockedState", "editorUnlockedState", "showSoftInputForEditor");
        assertContainsAll(source, "setShowSoftInputOnFocus(", "setTextIsSelectable(true)", "setOnFocusChangeListener");
        assertContainsAll(source, "showSoftInputForEditor(scriptInput, true)", "showSoftInputForEditor(input, false)");
        assertContainsNone(source, "editorUnlockButton", "editorLockButton", "Typeface.MONOSPACE");
    }
    @Test public void slotJavaScriptEditorSourceAllowsLongPressCopyForTestOutput() throws Exception {
        String source = readMainSource("toprowswipe/" + "GboardTopRowSwipeSlotEditorDialog.java");
        assertContainsAll(source, "testResult.setTextIsSelectable(true);", "testResult.setLongClickable(true);");
    }
    @Test public void slotJavaScriptEditorSourceKeepsTestControlsVisibleWithIme() throws Exception {
        String source = readMainSource("toprowswipe/" + "GboardTopRowSwipeSlotEditorDialog.java");
        assertContainsAll(source, "container.setPadding(dp(24), dp(8), dp(24), dp(24));");
        assertContainsAll(source, "dialog.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);");
        assertContainsAll(source, "dialog.getWindow().setSoftInputMode(", "WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE");
        assertContainsAll(source, "revealViewNearKeyboard(testButton);", "revealViewNearKeyboard(testResult);");
        assertContainsAll(source, "scrollView.smoothScrollTo(0, targetScrollY);");
    }
    @Test public void slotEditorResetButtonOnlyResetsDraftUntilUserSaves() throws Exception {
        String source = readMainSource("toprowswipe/" + "GboardTopRowSwipeSlotEditorDialog.java");
        String marker = "dialog.getButton(AlertDialog.BUTTON_NEUTRAL)"; int start = source.indexOf(marker); assertTrue(start >= 0);
        int end = source.indexOf("});", start);
        assertTrue(end > start); String neutralHandler = source.substring(start, end);
        assertTrue(neutralHandler.contains("controller.resetToDefaultSlot(slotIndex);"));
        assertContainsNone(neutralHandler, "saveCallback.onSave", "dialog.dismiss()");
    }
    @Test public void examplesGuideSourceUsesClipboardCopyDialogAndOfficialOpenAiResponsesEndpoint() throws Exception {
        String actionsSource = readMainSource("toprowswipe/" + "GboardTopRowSwipeSlotActions.java");
        String rowSource = readMainSource("toprowswipe/" + "GboardTopRowSwipeSlotRows.java");
        assertTrue(rowSource.contains("openFeature(host, examplesTarget)"));
        assertContainsAll(actionsSource, "ClipboardManager clipboardManager", "ClipData.newPlainText(", "https://api.openai.com/v1/responses");
        assertContainsAll(actionsSource, "gpt-5.5", "https://api.ipify.org?format=json");
        assertContainsAll(actionsSource, "https://timeapi.io/api/Time/current/zone?timeZone=Europe/London");
    }
    @Test public void javaScriptGuideSourceUsesHostApisTitleAndRemovesCommitTextWarning() throws Exception {
        String source = readMainSource("toprowswipe/" + "GboardTopRowSwipeStrings.java");
        String english = new String(Files.readAllBytes(modulePath("src/main/settings-text/" + "values" + "/gboard_settings_strings.xml")), StandardCharsets.UTF_8);
        assertTrue(source.contains("R.string.gboard_patches_top_row_js_guide_http_title"));
        assertContainsAll(english, "<string name=\"gboard_patches_top_row_js_guide_http_title\">Host APIs</string>");
        assertContainsAll(english, "Browse all 34 built-in Host APIs covering I/O, interactive pop-ups, HTTP, clipboard, cursor, " + "persistent storage, and offline utilities.");
        assertContainsAll(english, "Beyond standard QuickJS features, this patch provides these extra host APIs:");
        assertFalse(source.contains("JavaScript slot commitText is not the execution result."));
        assertFalse(english.contains("JavaScript slot commitText is not the execution result."));
    }
    @Test public void examplesGuideSourceUsesHorizontallyScrollableCodeBlocks() throws Exception {
        String source = readMainSource("toprowswipe/" + "GboardTopRowSwipeSlotActions.java");
        assertContainsAll(source, "HorizontalScrollView", "codeView.setHorizontallyScrolling(true);", "codeView.setHorizontalScrollBarEnabled(true);");
        assertContainsAll(source, "codeScrollView.addView(codeView");
    }
    @Test public void examplesGuideSourceUsesThemeAwareMetaTextAndCollapsibleCodeBlocks() throws Exception {
        String source = readMainSource("toprowswipe/" + "GboardTopRowSwipeSlotActions.java");
        assertContainsAll(source, "ExampleCardPalette palette = ExampleCardPalette.from(activity);", "titleView.setTextColor(palette.titleColor);");
        assertContainsAll(source, "summaryView.setTextColor(palette.summaryColor);", "codeView.setTextColor(palette.codeColor);");
        assertContainsNone(source, "titleView.setTextColor(Color.WHITE);", "summaryView.setTextColor(Color.WHITE);");
        assertContainsAll(source, "EXAMPLE_CODE_COLLAPSED_MAX_LINES", "buildExampleCodeToggleButton(activity, strings);");
        assertContainsAll(source, "example.codeLineCount() > EXAMPLE_CODE_COLLAPSED_MAX_LINES");
        assertContainsAll(source, "codeView.setMaxLines(EXAMPLE_CODE_COLLAPSED_MAX_LINES);");
        assertContainsAll(source, "toggleButton.setText(strings.javaScriptGuideExamplesExpandButton);");
        assertContainsAll(source, "toggleButton.setText(strings.javaScriptGuideExamplesCollapseButton);");
        GboardTopRowSwipeSlotActions.ExampleCardPalette light = GboardTopRowSwipeSlotActions.ExampleCardPalette.forNightMode(false);
        GboardTopRowSwipeSlotActions.ExampleCardPalette dark = GboardTopRowSwipeSlotActions.ExampleCardPalette.forNightMode(true);
        assertTrue(light.titleColor != dark.titleColor); assertTrue(light.summaryColor != dark.summaryColor);
        assertTrue(light.codeColor != dark.codeColor);
    }
    @Test public void javaScriptExamplesStartWithBasicHelloWorldAndReturnInputSnippets() throws Exception {
        List<?> examples = buildJavaScriptExamples(); assertEquals(15, examples.size());
        assertEquals("Hello World", readExampleField(examples.get(0), "title"));
        assertEquals("return \"Hello World!\";", readExampleField(examples.get(0), "code"));
        assertEquals("Return Input", readExampleField(examples.get(1), "title")); assertEquals("return input;", readExampleField(examples.get(1), "code"));
        assertEquals("Current IP", readExampleField(examples.get(2), "title"));
    }
    @Test public void unitAutoConversionExampleSupportsBidirectionalWeightAndTemperature() throws Exception {
        List<?> examples = buildJavaScriptExamples(); String code = readExampleField(examples.get(6), "code");
        assertContainsAll(code, "text.match(/^(-?\\d+(?:\\.\\d+)?)\\s*(lbs?)$/i)", "text.match(/^(-?\\d+(?:\\.\\d+)?)\\s*(kgs?)$/i)");
        assertContainsAll(code, "text.match(/^(-?\\d+(?:\\.\\d+)?)\\s*°?\\s*F$/i)", "text.match(/^(-?\\d+(?:\\.\\d+)?)\\s*°?\\s*C$/i)");
        assertContainsAll(code, "return kg.toFixed(2) + \"kg\";", "return lbs.toFixed(2) + \"lbs\";", "return celsius.toFixed(1) + \"C\";");
        assertContainsAll(code, "return fahrenheit.toFixed(1) + \"F\";");
    }
    @Test public void sourceSplitsSettingsStoreImportExportAndPreviewDataResponsibilities() throws Exception {
        String source = readMainSource("toprowswipe/" + "GboardTopRowSwipeSettings.java"); String normalizedSource = source.replaceAll("\\s+", " ");
        String storeSource = readMainSource("toprowswipe/" + "GboardTopRowSwipeSettingsStore.java").replaceAll("\\s+", " ");
        String importExportSource = readMainSource("toprowswipe/" + "GboardTopRowSwipeSettingsImportExport.java").replaceAll("\\s+", " ");
        String previewDataSource = readMainSource("toprowswipe/" + "GboardTopRowSwipeSettingsPreviewData.java").replaceAll("\\s+", " ");
        assertContainsAll(source, "GboardTopRowSwipeSettingsStore.", "GboardTopRowSwipeSettingsImportExport.", "GboardTopRowSwipeSettingsPreviewData.");
        assertContainsAll(storeSource, "strictRuntimeSettingsFromValues(Map<String, ?> values)");
        assertContainsAll(storeSource, "copyToRemotePreferences(SharedPreferences localPreferences, SharedPreferences remotePreferences)");
        assertContainsAll(importExportSource, "exportSettings(String globalJavaScript", "parseExportedSettings(String text)");
        assertContainsAll(previewDataSource, "defaultSlots()");
        assertContainsAll(previewDataSource, "sanitizeSlots(List<String> displays, List<String> commits, List<Boolean> isJavaScripts, List<String> scripts, List<Integer> timeouts, int timeoutMaxMs)");
        assertContainsAll(previewDataSource, "resolveEditedSlot(String oldDisplay, String oldCommit, String newDisplay, String requestedCommit, boolean commitManuallyEdited)");
        assertContainsNone(normalizedSource, "private static final String REMOTE_SYNC_THREAD_NAME", "private static final String EXPORT_FORMAT_KEY");
        assertContainsNone(normalizedSource, "private static final List<String> DEFAULT_TEXTS", "new JsonParser(text).parse()");
        assertContainsNone(normalizedSource, "preferences.contains(PREF_KEY_TOP_ROW_SWIPE_ENABLED)", "REMOTE_SYNC_REQUEST_VERSION.incrementAndGet()");
        assertTrue(Files.exists(modulePath("src/main/java/dev/jason/gboardpatches/extension/" + "toprowswipe/GboardTopRowSwipeSettingsStore.java")));
        assertTrue(Files.exists(modulePath("src/main/java/dev/jason/gboardpatches/extension/" + "toprowswipe/GboardTopRowSwipeSettingsImportExport.java")));
        assertTrue(Files.exists(modulePath("src/main/java/dev/jason/gboardpatches/extension/" + "toprowswipe/GboardTopRowSwipeSettingsPreviewData.java")));
    }
    @Test public void sourceSplitsSettingsFeatureScreenBuilderSlotRowsAndSlotActions() throws Exception {
        String source = readMainSource("toprowswipe/" + "GboardTopRowSwipeSettingsFeature.java");
        String screenBuilderSource = readMainSource("toprowswipe/" + "GboardTopRowSwipeScreenBuilder.java");
        String slotRowsSource = readMainSource("toprowswipe/" + "GboardTopRowSwipeSlotRows.java");
        String slotActionsSource = readMainSource("toprowswipe/" + "GboardTopRowSwipeSlotActions.java");
        assertContainsAll(source, "GboardTopRowSwipeScreenBuilder.", "GboardTopRowSwipeSlotRows.", "GboardTopRowSwipeSlotActions.");
        assertTrue(source.replace("\r\n", "\n").contains("return GboardTopRowSwipeScreenBuilder.buildScreen(\n" + "                host, actionsFeature, hostApiDocsFeature, examplesFeature);"));
        assertTrue(source.contains("return GboardTopRowSwipeSlotRows.slotSummary(slot);"));
        assertContainsNone(source, "private static final class ShowSlotEditorAction", "private static final class ShowGlobalJavaScriptEditorAction");
        assertContainsNone(source, "private static final class ShowJavaScriptRuntimeLimitsAction");
        assertContainsNone(source, "private static final class ShowJavaScriptGuideDialogAction");
        assertContainsNone(source, "private static final class ShowJavaScriptExamplesDialogAction", "private static final class ExportSlotsAction");
        assertContainsNone(source, "private static final class ImportSlotsAction", "private static final class ResetSlotsAction");
        assertContainsNone(source, "showGlobalJavaScriptDialog(", "showJavaScriptRuntimeLimitsDialog(", "buildJavaScriptExamples(");
        assertContainsNone(source, "import android.app.AlertDialog;", "import android.widget.EditText;", "import android.widget.HorizontalScrollView;");
        assertContainsNone(source, "import android.widget.Toast;"); assertFalse(screenBuilderSource.contains("markStructure("));
        assertFalse(slotRowsSource.contains("markStructure(")); assertFalse(slotActionsSource.contains("markStructure("));
        assertContainsAll(screenBuilderSource, "static GboardPatchesSettingsContract.Screen buildScreen(", "buildErrorScreen(");
        assertContainsAll(screenBuilderSource, "new GboardPatchesSettingsContract.Section(");
        assertContainsAll(slotRowsSource, "static List<GboardPatchesSettingsContract.Row> buildGeneralRows(");
        assertContainsAll(slotRowsSource, "static List<GboardPatchesSettingsContract.Row> buildFloatingPanelRows(");
        assertFalse(slotRowsSource.contains("buildSwipeGestureRows(")); assertTrue(slotRowsSource.contains("static String slotSummary("));
        assertContainsAll(slotActionsSource, "static final class ShowSlotEditorAction", "static final class ShowGlobalJavaScriptEditorAction");
        assertContainsAll(slotActionsSource, "static final class ShowJavaScriptRuntimeLimitsAction");
        assertContainsAll(slotActionsSource, "static final class ShowJavaScriptGuideDialogAction");
        assertContainsAll(slotActionsSource, "static final class ShowJavaScriptExamplesDialogAction", "static final class ExportSlotsAction");
        assertContainsAll(slotActionsSource, "static final class ImportSlotsAction", "static final class ResetSlotsAction");
        assertContainsAll(slotActionsSource, "static List<JavaScriptExampleSnippet> buildJavaScriptExamples(");
        assertTrue(Files.exists(modulePath("src/main/java/dev/jason/gboardpatches/extension/" + "toprowswipe/GboardTopRowSwipeScreenBuilder.java")));
        assertTrue(Files.exists(modulePath("src/main/java/dev/jason/gboardpatches/extension/" + "toprowswipe/GboardTopRowSwipeSlotRows.java")));
        assertTrue(Files.exists(modulePath("src/main/java/dev/jason/gboardpatches/extension/" + "toprowswipe/GboardTopRowSwipeSlotActions.java")));
    }
    @Test public void autoUseAllInputPersistsAcrossActionsRemoteSyncImportExportAndEditorHelpers() {
        InMemoryPrefs local = new InMemoryPrefs(); GboardTopRowSwipeSettings.ensureDefaults(local);
        List<SlotText> actions = new ArrayList<>(GboardTopRowSwipeSettings.readActions(local));
        actions.set(0, new SlotText("slot_01", GboardTopRowSwipeSettings.DEFAULT_GROUP_ID, "Upper", "Upper", true, "return input.toUpperCase();", 2000, true));
        actions.set(1, new SlotText("slot_02", GboardTopRowSwipeSettings.DEFAULT_GROUP_ID, "Plain", "Plain", false, "", 1000, true));
        GboardTopRowSwipeSettings.writeActions(local, actions); List<SlotText> reread = GboardTopRowSwipeSettings.readActions(local);
        assertTrue(reread.get(0).autoUseAllInput); assertFalse(reread.get(1).autoUseAllInput); InMemoryPrefs remote = new InMemoryPrefs();
        assertTrue(GboardTopRowSwipeSettings.copyToRemotePreferences(local, remote));
        RuntimeSettings strict = GboardTopRowSwipeSettings.readStrictRuntimeSettings(remote); assertTrue(strict.available);
        assertTrue(strict.slots.get(0).autoUseAllInput); assertTrue(strict.actions.get(0).autoUseAllInput);
        assertFalse(strict.slots.get(1).autoUseAllInput);
        // Legacy persisted maps without auto_all_input keys remain valid and default to false
        RuntimeSettings legacyStrict = GboardTopRowSwipeSettings.strictRuntimeSettingsFromValues(validPersistedRuntimeValues());
        assertTrue(legacyStrict.available); assertFalse(legacyStrict.slots.get(0).autoUseAllInput);
        String exported = GboardTopRowSwipeSettings.exportSettings("", GboardTopRowSwipeSettings.defaultJavaScriptRuntimeLimits(), GboardTopRowSwipeSettings.defaultGroups(), GboardTopRowSwipeSettings.DEFAULT_PANEL_COLUMNS, reread);
        ExportedSettings parsed = GboardTopRowSwipeSettings.parseExportedSettings(exported); assertTrue(parsed.slots.get(0).autoUseAllInput);
        assertFalse(parsed.slots.get(1).autoUseAllInput);
        SlotText edited = GboardTopRowSwipeSlotEditorDialog.slotFromEditorFields(reread.get(0), true, "Upper", "Upper", "return input.toUpperCase();", "2000", false, 30_000, true);
        assertTrue(edited.autoUseAllInput);
        assertEquals("hello world", GboardTopRowSwipeSlotEditorDialog.testInputFromSelection("hello world", 5, 5, true));
        assertEquals("world", GboardTopRowSwipeSlotEditorDialog.testInputFromSelection("hello world", 6, 11, true));
        assertEquals("", GboardTopRowSwipeSlotEditorDialog.testInputFromSelection("hello world", 5, 5, false));
    }
    @Test public void topRowCopyAndRowPreviewAdjustmentsAreApplied() throws Exception {
        String slotRowsSource = readMainSource("toprowswipe/" + "GboardTopRowSwipeSlotRows.java");
        String actionsFeatureSource = readMainSource("toprowswipe/" + "GboardTopRowSwipeActionsFeature.java");
        assertFalse(slotRowsSource.contains("javaScriptRuntimeLimitsCurrentValue(")); assertFalse(actionsFeatureSource.contains("groupsOverviewSummary("));
        assertTrue(actionsFeatureSource.contains("strings.manageGroupsSummary"));
        String zhHant = new String(Files.readAllBytes(modulePath("src/main/settings-text/" + "values-b+zh+Hant" + "/gboard_settings_strings.xml")), StandardCharsets.UTF_8);
        assertContainsNone(zhHant, "適合手機與平板", "突破 10 格限制"); assertTrue(zhHant.contains("gboard_patches_top_row_editor_auto_use_all_input"));
    }
    @Test public void resetGroupSlotsPreservesOtherGroupsAndHandlesDefaultAndCustomGroups() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardTopRowSwipeSettings.ensureDefaults(preferences);
        GboardTopRowSwipeSettings.writeGroups(preferences, Arrays.asList(new ActionGroup("default", "My Default"), new ActionGroup("work", "Work"), new ActionGroup("ai", "AI")));
        GboardTopRowSwipeSettings.writeActions(preferences, Arrays.asList(new SlotText("custom_d1", "default", "Hi", "Hello", false, "", 1000), new SlotText("slot_01", "work", "Sig", "Best regards", false, "", 1000), new SlotText("w2", "work", "Addr", "123 St", false, "", 1000), new SlotText("a1", "ai", "Fix", "Fix", true, "return input;", 2000)));
        // 1. Resetting default group restores 10 default emojis without touching Work/AI or group names.
        GboardTopRowSwipeSettings.resetGroupSlots(preferences, GboardTopRowSwipeSettings.DEFAULT_GROUP_ID);
        List<ActionGroup> groupsAfterDefaultReset = GboardTopRowSwipeSettings.readGroups(preferences); assertEquals(3, groupsAfterDefaultReset.size());
        assertEquals("My Default", groupsAfterDefaultReset.get(0).name); assertEquals("work", groupsAfterDefaultReset.get(1).id);
        assertEquals("ai", groupsAfterDefaultReset.get(2).id);
        List<SlotText> actionsAfterDefaultReset = GboardTopRowSwipeSettings.readActions(preferences); assertEquals(13, actionsAfterDefaultReset.size());
        assertEquals("😀", actionsAfterDefaultReset.get(0).displayText); assertEquals("😊", actionsAfterDefaultReset.get(9).displayText);
        assertEquals("work", actionsAfterDefaultReset.get(10).groupId); assertEquals("slot_01", actionsAfterDefaultReset.get(10).id);
        assertEquals("Sig", actionsAfterDefaultReset.get(10).displayText); assertEquals("w2", actionsAfterDefaultReset.get(11).id);
        assertEquals("a1", actionsAfterDefaultReset.get(12).id);
        // Ensure all action IDs remain unique despite slot_01 already being used in "work".
        Set<String> uniqueIds = new HashSet<>();
        for (SlotText action : actionsAfterDefaultReset) { assertTrue("Duplicate action id: " + action.id, uniqueIds.add(action.id)); }
        // 2. Resetting a custom group clears only that group's actions while preserving the group itself.
        GboardTopRowSwipeSettings.resetGroupSlots(preferences, "work");
        List<ActionGroup> groupsAfterCustomReset = GboardTopRowSwipeSettings.readGroups(preferences); assertEquals(3, groupsAfterCustomReset.size());
        assertEquals("work", groupsAfterCustomReset.get(1).id);
        List<SlotText> actionsAfterCustomReset = GboardTopRowSwipeSettings.readActions(preferences); assertEquals(11, actionsAfterCustomReset.size());
        for (SlotText action : actionsAfterCustomReset) { assertFalse("Work group should have no actions after reset", "work".equals(action.groupId)); }
        assertEquals("a1", actionsAfterCustomReset.get(10).id);
        // 3. Legacy resetSlots() must never delete custom groups.
        GboardTopRowSwipeSettings.resetSlots(preferences); assertEquals(3, GboardTopRowSwipeSettings.readGroups(preferences).size());
        assertEquals(11, GboardTopRowSwipeSettings.readActions(preferences).size());
        // 4. Clearing the only populated custom group keeps all groups and restores default fallback.
        GboardTopRowSwipeSettings.writeActions(preferences, Collections.singletonList(new SlotText("a1", "ai", "Fix", "Fix", true, "return input;", 2000)));
        GboardTopRowSwipeSettings.resetGroupSlots(preferences, "ai"); assertEquals(3, GboardTopRowSwipeSettings.readGroups(preferences).size());
        List<SlotText> fallbackActions = GboardTopRowSwipeSettings.readActions(preferences); assertEquals(10, fallbackActions.size());
        for (SlotText action : fallbackActions) { assertEquals(GboardTopRowSwipeSettings.DEFAULT_GROUP_ID, action.groupId); }
        // 5. Remote sync mirrors the per-group reset accurately.
        InMemoryPrefs remote = new InMemoryPrefs(); assertTrue(GboardTopRowSwipeSettings.copyToRemotePreferences(preferences, remote));
        RuntimeSettings runtime = GboardTopRowSwipeSettings.readStrictRuntimeSettings(remote); assertTrue(runtime.available);
        assertEquals(3, runtime.groups.size()); assertEquals(10, runtime.actions.size());
    }
    private static Map<String, Object> validPersistedRuntimeValues() {
        Map<String, Object> values = new HashMap<>(); values.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ENABLED, Boolean.TRUE);
        values.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ZHUYIN_ENABLED, Boolean.TRUE);
        values.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ENGLISH_QWERTY_ENABLED, Boolean.TRUE);
        values.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GLOBAL_JAVA_SCRIPT, "");
        values.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_RESPONSE_BODY_LIMIT_BYTES, Integer.valueOf(GboardTopRowSwipeSettings.DEFAULT_RESPONSE_BODY_LIMIT_BYTES));
        values.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_TIMEOUT_MAX_MS, Integer.valueOf(GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MAX_MS));
        values.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_MEMORY_LIMIT_BYTES, Integer.valueOf(GboardTopRowSwipeSettings.DEFAULT_MEMORY_LIMIT_BYTES));
        values.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_MAX_STACK_BYTES, Integer.valueOf(GboardTopRowSwipeSettings.DEFAULT_MAX_STACK_BYTES));
        List<SlotText> defaults = GboardTopRowSwipeSettings.defaultSlots();
        for (int index = 0; index < GboardTopRowSwipeSettings.SLOT_COUNT; index++) {
            SlotText slot = defaults.get(index); values.put(GboardTopRowSwipeSettings.displayPreferenceKey(index), slot.displayText);
            values.put(GboardTopRowSwipeSettings.commitPreferenceKey(index), slot.commitText);
            values.put(GboardTopRowSwipeSettings.isJavaScriptPreferenceKey(index), Boolean.valueOf(slot.isJavaScript));
            values.put(GboardTopRowSwipeSettings.scriptPreferenceKey(index), slot.scriptText);
            values.put(GboardTopRowSwipeSettings.timeoutPreferenceKey(index), Integer.valueOf(slot.timeoutMs));
        }
        return values;
    }
    private static String exportedSettingsTextForImportTests() {
        List<SlotText> slots = new ArrayList<>(GboardTopRowSwipeSettings.defaultSlots());
        slots.set(0, new SlotText("JS", "commit ignored", true, "return helper(input);", 2500));
        return GboardTopRowSwipeSettings.exportSettings("function helper(value) { return value; }", slots);
    }
    private static String replaceFirstLiteral(String text, String target, String replacement) {
        int index = text.indexOf(target);
        if (index < 0) { fail("Target not found in export text: " + target); }
        return text.substring(0, index) + replacement + text.substring(index + target.length());
    }
    private static void assertImportRejected(String exported) {
        try {
            GboardTopRowSwipeSettings.parseExportedSettings(exported); fail("Expected imported settings to be rejected.");
        } catch (IllegalArgumentException expected) { }
    }
    private static void invokeWriteImportedSettings(SharedPreferences preferences, ExportedSettings imported) throws Exception {
        Method method = dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSettings.class.getDeclaredMethod("writeImportedSettings", SharedPreferences.class, dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSettings.ExportedSettings.class);
        method.setAccessible(true);
        try {
            method.invoke(null, preferences, imported);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getTargetException();
            if (cause instanceof RuntimeException runtimeException) { throw runtimeException; }
            if (cause instanceof Error error) { throw error; }
            throw new RuntimeException(cause);
        }
    }
    private static List<?> buildJavaScriptExamples() throws Exception {
        Method method = dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSlotActions.class.getDeclaredMethod("buildJavaScriptExamples", dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeStrings.class);
        method.setAccessible(true);
        return (List<?>) method.invoke(null, dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeStrings.from(null));
    }
    private static Host host(SharedPreferences p) {
        return new TestHost(p) {
            @Override public void showManagedDialog(ManagedDialogAction a) {
                if (a != null) a.show(() -> {});
            }
        };
    }
    private static String readCombinedSettingsSources(String... files) {
        StringBuilder sb = new StringBuilder();
        for (String f : files) sb.append(readMainSource("toprowswipe/" + f)).append('\n');
        return sb.toString();
    }
    private static String readExampleField(Object example, String name) throws Exception {
        Field field = example.getClass().getDeclaredField(name); field.setAccessible(true); return (String) field.get(example);
    }
    private static List<SlotText> customSlots() {
        List<SlotText> slots = new ArrayList<>();
        for (int index = 0; index < GboardTopRowSwipeSettings.SLOT_COUNT; index++) {
            int oneBased = index + 1; slots.add(new SlotText("D" + oneBased, "C" + oneBased));
        }
        return slots;
    }
}
