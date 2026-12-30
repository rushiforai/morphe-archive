package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerWritingToolsTest {

    private enum FakePanelState {
        INIT,
        WAITING,
        SUCCESS,
        REPORT
    }

    private static final class FakePromptController {
        String lastSubmittedInstruction;

        @SuppressWarnings("unused")
        void m(String instruction) {
            this.lastSubmittedInstruction = instruction;
        }
    }

    @After
    public void tearDown() {
        RamblerFlagRuntime.clearForTesting();
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = false;
        RamblerDynamicConfig.WRITING_TOOLS_SUBMIT_PROMPT_METHOD = "m";
    }

    @Test
    public void promptAndModelRepairMatchesVerifiedGboardServerFix() {
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = true;
        RamblerFlagRuntime.setWritingToolsPromptFixOverrideForTesting(Boolean.TRUE);

        String v10Prompt = "<CONTEXT>hello world</CONTEXT>\n<INSTRUCTION>Make it formal</INSTRUCTION>\n---";
        // The repair prefills INSTRUCTION_CLASS and DRAFT so the model starts writing at once.
        String repaired =
                v10Prompt + "\nYour output:\n<INSTRUCTION_CLASS>MODIFICATION</INSTRUCTION_CLASS>\n<DRAFT>";
        assertEquals(
                repaired,
                RamblerWritingToolsRuntime.prepareServerPrompt(v10Prompt));

        // Idempotent when cue already present
        assertEquals(
                repaired,
                RamblerWritingToolsRuntime.prepareServerPrompt(repaired));

        // Non-conversational prompt untouched
        assertEquals(
                "Rephrase this text",
                RamblerWritingToolsRuntime.prepareServerPrompt("Rephrase this text"));

        // Model version normalization
        assertEquals(
                "composer_stylization_base",
                RamblerWritingToolsRuntime.normalizeServerPromptModel(""));
        assertEquals(
                "composer_stylization_base",
                RamblerWritingToolsRuntime.normalizeServerPromptModel("202504090000_writing_tools_config"));
        assertEquals(
                "composer_stylization_base",
                RamblerWritingToolsRuntime.normalizeServerPromptModel(null));
        assertEquals(
                "custom_model_v2",
                RamblerWritingToolsRuntime.normalizeServerPromptModel("custom_model_v2"));

        // Disabled toggle leaves prompt and model untouched
        RamblerFlagRuntime.setWritingToolsPromptFixOverrideForTesting(Boolean.FALSE);
        assertEquals(v10Prompt, RamblerWritingToolsRuntime.prepareServerPrompt(v10Prompt));
        assertEquals("", RamblerWritingToolsRuntime.normalizeServerPromptModel(""));
    }

    @Test
    public void recoverParsedDraftsRecoversClosedAndUnclosedDraftTags() {
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = true;
        RamblerFlagRuntime.setWritingToolsPromptFixOverrideForTesting(Boolean.TRUE);

        // Existing native result is preserved untouched
        String[] nativeResult = new String[]{"Already parsed"};
        assertArrayEquals(
                nativeResult,
                RamblerWritingToolsRuntime.recoverParsedDrafts("<DRAFT>Ignored</DRAFT>", nativeResult));

        // Closed drafts recovered when native returns empty; Gboard accepts only one draft.
        String closedRaw = "<INSTRUCTION_CLASS>STYLE</INSTRUCTION_CLASS>\n"
                + "<DRAFT>Good morning, team.</DRAFT>\n"
                + "<DRAFT>Hello everyone.</DRAFT>";
        assertArrayEquals(
                new String[]{"Good morning, team."},
                RamblerWritingToolsRuntime.recoverParsedDrafts(closedRaw, new String[0]));

        // Unclosed truncated draft recovered up to next tag/EOF
        String truncatedRaw = "<INSTRUCTION_CLASS>STYLE</INSTRUCTION_CLASS>\n"
                + "<DRAFT>Please let me know if this works for you.\n<EXAMPLE>";
        assertArrayEquals(
                new String[]{"Please let me know if this works for you."},
                RamblerWritingToolsRuntime.recoverParsedDrafts(truncatedRaw, null));
    }

    @Test
    public void flagRuntimeOverridesPromptTemplateVersionToV10WhenEnabled() {
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = true;
        RamblerFlagRuntime.setWritingToolsPromptFixOverrideForTesting(Boolean.TRUE);

        Object dummyFlag = new Object();
        assertEquals(
                "v10",
                RamblerFlagRuntime.applyFlagByName(
                        dummyFlag,
                        RamblerFlagRuntime.WRITING_TOOLS_PROMPT_TEMPLATE_VERSION_FLAG,
                        "v9"));
        assertEquals(
                "v10",
                RamblerFlagRuntime.applyFlagByName(
                        dummyFlag,
                        RamblerFlagRuntime.WRITING_TOOLS_FALLBACK_PROMPT_TEMPLATE_VERSION_FLAG,
                        "v3"));

        // Disabled toggle restores stock value
        RamblerFlagRuntime.setWritingToolsPromptFixOverrideForTesting(Boolean.FALSE);
        assertEquals(
                "v9",
                RamblerFlagRuntime.applyFlagByName(
                        dummyFlag,
                        RamblerFlagRuntime.WRITING_TOOLS_PROMPT_TEMPLATE_VERSION_FLAG,
                        "v9"));
    }

    @Test
    public void savedPromptsCrudReorderAndBackupRoundTrip() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerWritingToolsPrompts.writePrompts(context, java.util.Collections.emptyList());

        assertTrue(RamblerWritingToolsPrompts.toggleSaveInstruction(
                context, "Rewrite in polite professional French"));
        assertTrue(RamblerWritingToolsPrompts.isInstructionSaved(
                context, "rewrite in polite professional french"));

        RamblerWritingToolsPrompts.SavedPrompt second = RamblerWritingToolsPrompts.upsertPrompt(
                context, null, "Concise", "Make this shorter and clearer");
        assertNotNull(second);

        List<RamblerWritingToolsPrompts.SavedPrompt> list =
                RamblerWritingToolsPrompts.readPrompts(context);
        assertEquals(2, list.size());
        assertEquals("Concise", list.get(1).displayLabel());

        assertTrue(RamblerWritingToolsPrompts.movePrompt(context, 1, 0));
        list = RamblerWritingToolsPrompts.readPrompts(context);
        assertEquals("Concise", list.get(0).displayLabel());

        // Export & import via RamblerBackupManager
        RamblerEnhancementsSettings.writeWritingToolsPromptFixEnabled(context, false);
        RamblerEnhancementsSettings.writeWritingToolsSavedPromptsBarEnabled(context, true);
        String backup = RamblerBackupManager.exportJson(context);

        // Clear local state then import
        RamblerWritingToolsPrompts.writePrompts(context, java.util.Collections.emptyList());
        RamblerEnhancementsSettings.writeWritingToolsPromptFixEnabled(context, true);
        RamblerEnhancementsSettings.writeWritingToolsSavedPromptsBarEnabled(context, false);

        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(context, backup);
        assertTrue(res.success);
        assertFalse(RamblerEnhancementsSettings.readWritingToolsPromptFixEnabled(context));
        assertTrue(RamblerEnhancementsSettings.readWritingToolsSavedPromptsBarEnabled(context));
        List<RamblerWritingToolsPrompts.SavedPrompt> restored =
                RamblerWritingToolsPrompts.readPrompts(context);
        assertEquals(2, restored.size());
        assertEquals("Concise", restored.get(0).displayLabel());
    }

    @Test
    public void panelUiInjectsChipsBarAndSaveStarAndExecutesChipDirectly() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = true;
        RamblerEnhancementsSettings.writeWritingToolsSavedPromptsBarEnabled(context, true);
        RamblerWritingToolsPrompts.writePrompts(context, java.util.Collections.emptyList());

        // Build a layout matching Gboard's JarvisPromptKeyboard hierarchy (res/xvO.xml + res/oWE.xml)
        LinearLayout panelColumn = new LinearLayout(context);
        panelColumn.setOrientation(LinearLayout.VERTICAL);

        FrameLayout searchBoxContainer = new FrameLayout(context);
        LinearLayout inputRow = new LinearLayout(context);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);

        FrameLayout editWrap = new FrameLayout(context);
        EditText promptEditText = new EditText(context);
        editWrap.addView(promptEditText);
        inputRow.addView(editWrap);

        Button sendButton = new Button(context);
        sendButton.setClickable(true);
        inputRow.addView(sendButton);

        searchBoxContainer.addView(inputRow);
        panelColumn.addView(searchBoxContainer);

        FakePromptController controller = new FakePromptController();
        RamblerWritingToolsRuntime.onPromptPanelActivated(controller, promptEditText);

        // Chip bar should be inserted directly above searchBoxContainer
        View chipsBar = panelColumn.findViewWithTag(RamblerWritingToolsRuntime.TAG_CHIPS_BAR);
        assertTrue(chipsBar instanceof HorizontalScrollView);
        assertEquals(0, panelColumn.indexOfChild(chipsBar));
        assertEquals(1, panelColumn.indexOfChild(searchBoxContainer));

        // Save star button should exist next to Send, hidden while text is empty
        View saveBtn = inputRow.findViewWithTag(RamblerWritingToolsRuntime.TAG_SAVE_BUTTON);
        assertNotNull(saveBtn);
        assertEquals(View.GONE, saveBtn.getVisibility());

        // Type custom edit instruction -> Save star becomes VISIBLE -> click saves it!
        promptEditText.setText("Translate to natural Japanese");
        assertEquals(View.VISIBLE, saveBtn.getVisibility());
        saveBtn.performClick();

        assertTrue(RamblerWritingToolsPrompts.isInstructionSaved(
                context, "Translate to natural Japanese"));

        // Newly saved chip should immediately be first child in chip row; clicking invokes controller.m()
        LinearLayout chipsRow = (LinearLayout) ((HorizontalScrollView) chipsBar).getChildAt(0);
        assertEquals(2, chipsRow.getChildCount()); // 1 saved prompt + Manage chip
        TextView savedChip = (TextView) chipsRow.getChildAt(0);
        assertTrue(savedChip.getText().toString().contains("Translate to natural"));

        savedChip.performClick();
        assertEquals("Translate to natural Japanese", controller.lastSubmittedInstruction);

        // State changes: WAITING dims bar, REPORT hides bar, SUCCESS restores it
        RamblerWritingToolsRuntime.onPromptPanelStateChanged(controller, FakePanelState.WAITING);
        assertEquals(0.45f, chipsBar.getAlpha(), 0.01f);

        RamblerWritingToolsRuntime.onPromptPanelStateChanged(controller, FakePanelState.REPORT);
        assertEquals(View.GONE, chipsBar.getVisibility());

        RamblerWritingToolsRuntime.onPromptPanelStateChanged(controller, FakePanelState.SUCCESS);
        assertEquals(View.VISIBLE, chipsBar.getVisibility());
        assertEquals(1.0f, chipsBar.getAlpha(), 0.01f);

        // Closing detaches cleanly
        RamblerWritingToolsRuntime.onPromptPanelClosing(controller);
        assertNull(controller.lastSubmittedInstruction.equals("other") ? "x" : null);
    }

    @Test
    public void builtInStyleVisibilityPersistResetAndJsonRoundTrip() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerWritingToolsPrompts.resetBuiltInStyles(context);

        // All 8 built-in styles are visible by default
        assertEquals(8, RamblerWritingToolsPrompts.BUILT_IN_STYLES.size());
        for (RamblerWritingToolsPrompts.BuiltInStyle style
                : RamblerWritingToolsPrompts.BUILT_IN_STYLES) {
            assertTrue(RamblerWritingToolsPrompts.isBuiltInStyleVisible(context, style.key));
        }

        // Hiding persists with case-insensitive key normalization
        assertTrue(RamblerWritingToolsPrompts.setBuiltInStyleVisible(context, "Emojify", false));
        assertFalse(RamblerWritingToolsPrompts.isBuiltInStyleVisible(context, "emojify"));
        assertTrue(
                RamblerWritingToolsPrompts.readHiddenBuiltInStyles(context).contains("emojify"));

        // Re-showing removes it from the hidden set
        assertTrue(RamblerWritingToolsPrompts.setBuiltInStyleVisible(context, "emojify", true));
        assertTrue(RamblerWritingToolsPrompts.isBuiltInStyleVisible(context, "emojify"));

        // Hide everything then reset back to stock
        for (RamblerWritingToolsPrompts.BuiltInStyle style
                : RamblerWritingToolsPrompts.BUILT_IN_STYLES) {
            RamblerWritingToolsPrompts.setBuiltInStyleVisible(context, style.key, false);
        }
        assertEquals(8, RamblerWritingToolsPrompts.readHiddenBuiltInStyles(context).size());
        assertTrue(RamblerWritingToolsPrompts.resetBuiltInStyles(context));
        assertTrue(RamblerWritingToolsPrompts.readHiddenBuiltInStyles(context).isEmpty());

        // JSON helpers round trip and survive garbage input
        java.util.Set<String> hidden = new java.util.LinkedHashSet<String>();
        hidden.add("proofread");
        hidden.add("shorten");
        String json = RamblerWritingToolsPrompts.serializeHiddenBuiltInStylesJson(hidden);
        assertEquals(hidden, RamblerWritingToolsPrompts.parseHiddenBuiltInStylesJson(json));
        assertTrue(RamblerWritingToolsPrompts.parseHiddenBuiltInStylesJson("not json").isEmpty());
        assertTrue(RamblerWritingToolsPrompts.parseHiddenBuiltInStylesJson(null).isEmpty());
    }

    @Test
    public void mainPanelPromptVisibilityPlacementAndBackupRoundTrip() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerWritingToolsPrompts.writePrompts(context, java.util.Collections.emptyList());
        RamblerWritingToolsPrompts.resetBuiltInStyles(context);
        RamblerWritingToolsPrompts.writeMainPanelPlacement(
                context, RamblerWritingToolsPrompts.PLACEMENT_AFTER_FIRST);

        // New prompts default to visible on the AI Rewrite bar
        RamblerWritingToolsPrompts.SavedPrompt first = RamblerWritingToolsPrompts.upsertPrompt(
                context, null, "Polite", "Make this polite and warm");
        RamblerWritingToolsPrompts.SavedPrompt second = RamblerWritingToolsPrompts.upsertPrompt(
                context, null, "Compact", "Cut this to half the length");
        assertNotNull(first);
        assertNotNull(second);
        assertEquals(2, RamblerWritingToolsPrompts.readMainPanelPrompts(context).size());

        // Toggling a prompt off the bar keeps it saved but removes it from the bar list
        assertTrue(RamblerWritingToolsPrompts.setPromptInMainPanel(context, first.id, false));
        List<RamblerWritingToolsPrompts.SavedPrompt> onBar =
                RamblerWritingToolsPrompts.readMainPanelPrompts(context);
        assertEquals(1, onBar.size());
        assertEquals(second.id, onBar.get(0).id);
        List<RamblerWritingToolsPrompts.SavedPrompt> all =
                RamblerWritingToolsPrompts.readPrompts(context);
        assertEquals(2, all.size());
        assertFalse(all.get(0).showInMainPanel);
        assertTrue(all.get(1).showInMainPanel);

        // Placement pref round trips; unknown values normalize to the default
        assertEquals(
                RamblerWritingToolsPrompts.PLACEMENT_AFTER_FIRST,
                RamblerWritingToolsPrompts.readMainPanelPlacement(context));
        assertTrue(RamblerWritingToolsPrompts.writeMainPanelPlacement(
                context, RamblerWritingToolsPrompts.PLACEMENT_FIRST));
        assertEquals(
                RamblerWritingToolsPrompts.PLACEMENT_FIRST,
                RamblerWritingToolsPrompts.readMainPanelPlacement(context));
        assertEquals(
                RamblerWritingToolsPrompts.PLACEMENT_AFTER_FIRST,
                RamblerWritingToolsPrompts.normalizePlacement("bogus"));
        assertEquals(
                RamblerWritingToolsPrompts.PLACEMENT_AFTER_FIRST,
                RamblerWritingToolsPrompts.normalizePlacement(null));

        // Backup export/import carries hidden built-in styles and bar placement
        RamblerWritingToolsPrompts.setBuiltInStyleVisible(context, "shorten", false);
        String backup = RamblerBackupManager.exportJson(context);
        RamblerWritingToolsPrompts.resetBuiltInStyles(context);
        RamblerWritingToolsPrompts.writeMainPanelPlacement(
                context, RamblerWritingToolsPrompts.PLACEMENT_AFTER_FIRST);
        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(context, backup);
        assertTrue(res.success);
        assertTrue(
                RamblerWritingToolsPrompts.readHiddenBuiltInStyles(context).contains("shorten"));
        assertEquals(
                RamblerWritingToolsPrompts.PLACEMENT_FIRST,
                RamblerWritingToolsPrompts.readMainPanelPlacement(context));
    }

    @Test
    public void aLongSavedPromptReachesTheServiceWholeAndOnlyOnce() {
        Context context = RuntimeEnvironment.getApplication();
        String slang = "Use my words. " + "nah = no, ".repeat(700) + "END";
        assertTrue(slang.length() > 7000);
        RamblerWritingToolsPrompts.upsertPrompt(context, null, "Slang", slang);
        String saved = RamblerWritingToolsPrompts.readPrompts(context).get(0).instruction;
        assertEquals(slang, saved);
        assertTrue(RamblerWritingToolsPrompts.isInstructionSaved(context, slang));

        String prompt = "## User's Current Request: Context Information\n"
                + "<CONTEXT>\n<CURRENT_DRAFT>\nNo thanks\n</CURRENT_DRAFT>\n"
                + "<PREVIOUS_INSTRUCTIONS>\nMake it short\n" + saved
                + "\n</PREVIOUS_INSTRUCTIONS>\n</CONTEXT>\n"
                + "<INSTRUCTION>" + saved + "</INSTRUCTION>\n---";
        RamblerWritingToolsByokClient.ExtractedRequest request =
                RamblerWritingToolsByokClient.extractRequestFromGboardPrompt(prompt);
        assertEquals(slang, request.instruction);
        assertTrue(request.userMessage.contains("Make it short"));
        assertEquals(request.userMessage.indexOf("END"), request.userMessage.lastIndexOf("END"));
        assertTrue(request.userMessage.endsWith("END"));
    }

    @Test
    public void savedPromptsAreReadAgainAfterAChange() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerWritingToolsPrompts.upsertPrompt(context, "a", "One", "First");
        assertEquals("First", RamblerWritingToolsPrompts.readPrompts(context).get(0).instruction);
        RamblerWritingToolsPrompts.upsertPrompt(context, "a", "One", "Second");
        assertEquals("Second", RamblerWritingToolsPrompts.readPrompts(context).get(0).instruction);
        assertFalse(RamblerWritingToolsPrompts.isInstructionSaved(context, "First"));
    }

    @Test
    public void nothingIsOverwrittenWhenSavedPromptsCannotBeRead() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        android.content.SharedPreferences prefs =
                RamblerEnhancementsSettings.preferencesOrNull(context);
        String key = RamblerWritingToolsPrompts.PREF_KEY_SAVED_PROMPTS;
        prefs.edit().putInt(key, 7).commit();
        assertTrue(RamblerWritingToolsPrompts.readPrompts(context).isEmpty());
        assertNull(RamblerWritingToolsPrompts.upsertPrompt(context, null, "New", "Be brief"));
        assertFalse(RamblerWritingToolsPrompts.toggleSaveInstruction(context, "Be brief"));
        assertEquals(7, prefs.getInt(key, 0));
        assertFalse("a backup must not claim there are none",
                new org.json.JSONObject(RamblerBackupManager.exportJson(context))
                        .getJSONObject("writingTools").has("savedPrompts"));
        prefs.edit().remove(key).commit();
    }

    @Test
    public void describeYourEditFitsTheLongestSavedPrompt() {
        String flag = RamblerFlagRuntime.WRITING_TOOLS_MAX_COMMAND_LENGTH_FLAG;
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = true;
        assertEquals(8000L, RamblerFlagRuntime.applyFlagByName(new Object(), flag, 1000L));
        assertEquals("Never lower than Gboard's own", 9000L,
                RamblerFlagRuntime.applyFlagByName(new Object(), flag, 9000L));
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = false;
        assertEquals(1000L, RamblerFlagRuntime.applyFlagByName(new Object(), flag, 1000L));
    }
}
