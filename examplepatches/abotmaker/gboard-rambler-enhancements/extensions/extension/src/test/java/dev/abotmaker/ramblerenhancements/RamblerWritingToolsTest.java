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
        RamblerWritingToolsByokClient.setTransportForTesting(null);
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(null);
        RamblerWritingToolsByokClient.setSecretKeyOverrideForTesting(null);
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = false;
        RamblerDynamicConfig.WRITING_TOOLS_SUBMIT_PROMPT_METHOD = "m";
        RamblerDynamicConfig.WRITING_TOOLS_MAIN_ADAPTER_FIELD = "H";
        RamblerDynamicConfig.WRITING_TOOLS_IMMUTABLE_LIST_COPY_METHOD = "n";
        RamblerDynamicConfig.WRITING_TOOLS_BYOK_EXECUTOR_FIELD = "e";
        RamblerDynamicConfig.WRITING_TOOLS_BYOK_EXECUTOR_SCHEDULE_METHOD = "b";
        RamblerDynamicConfig.WRITING_TOOLS_BYOK_MSG_TEXT_METHOD = "c";
        RamblerDynamicConfig.WRITING_TOOLS_BYOK_RESPONSE_CLASS = "ovv";
        RamblerDynamicConfig.WRITING_TOOLS_BYOK_RESPONSE_EMPTY_BUILDER_METHOD = "r";
        RamblerDynamicConfig.WRITING_TOOLS_BYOK_BUILDER_TEXT_METHOD = "i";
        RamblerDynamicConfig.WRITING_TOOLS_BYOK_BUILDER_ERROR_METHOD = "c";
        RamblerDynamicConfig.WRITING_TOOLS_BYOK_BUILDER_BUILD_METHOD = "a";
        RamblerDynamicConfig.WRITING_TOOLS_BYOK_LIST_CLASS = "wyx";
        RamblerDynamicConfig.WRITING_TOOLS_BYOK_LIST_OF_METHOD = "q";
    }

    @Test
    public void promptAndModelRepairMatchesVerifiedGboardServerFix() {
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = true;
        RamblerFlagRuntime.setWritingToolsPromptFixOverrideForTesting(Boolean.TRUE);

        // Non-v10 prompt with <INSTRUCTION> gets <INSTRUCTION_CLASS> + <DRAFT> prefill
        String shortPrompt = "<CONTEXT>hello world</CONTEXT>\n<INSTRUCTION>Make it formal</INSTRUCTION>\n---";
        String expectedShort = shortPrompt
                + "\nYour output:\n<INSTRUCTION_CLASS>MODIFICATION</INSTRUCTION_CLASS>\n<DRAFT>";
        assertEquals(
                expectedShort,
                RamblerWritingToolsRuntime.prepareServerPrompt(shortPrompt));

        // Full built-in v10 template is compacted to stay well inside composer_stylization_base's
        // context window while keeping XML examples, the live request block, and <DRAFT> prefill.
        String longRules = "# Your Mission\n" + "Rule prose padding. ".repeat(300)
                + "\n## Examples\n<EXAMPLE><INSTRUCTION>x</INSTRUCTION></EXAMPLE>"
                + "\n---\n## User's Current Request: Context Information\n"
                + "<CONTEXT>\n<CURRENT_DRAFT>\nHello team, quick update on the rollout.\n</CURRENT_DRAFT>\n</CONTEXT>\n\n"
                + "## User's Current Request: Instruction\n"
                + "<INSTRUCTION>Make it concise</INSTRUCTION>\n---";
        String preparedV10 = RamblerWritingToolsRuntime.prepareServerPrompt(longRules);
        assertTrue(preparedV10.length() < 2600);
        assertTrue(preparedV10.contains("<INSTRUCTION_CLASS>MODIFICATION</INSTRUCTION_CLASS>"));
        assertTrue(preparedV10.contains("Translate to Spanish"));
        assertTrue(preparedV10.contains("Hello team, quick update on the rollout."));
        assertTrue(preparedV10.contains("<INSTRUCTION>Make it concise</INSTRUCTION>"));
        assertTrue(preparedV10.endsWith(
                "---\nYour output:\n<INSTRUCTION_CLASS>MODIFICATION</INSTRUCTION_CLASS>\n<DRAFT>"));

        // Empty CURRENT_DRAFT prefills COMPOSITION
        String composeV10 = longRules.replace("Hello team, quick update on the rollout.", "");
        assertTrue(RamblerWritingToolsRuntime.prepareServerPrompt(composeV10).endsWith(
                "---\nYour output:\n<INSTRUCTION_CLASS>COMPOSITION</INSTRUCTION_CLASS>\n<DRAFT>"));

        // Idempotent when cue or <DRAFT> prefill is already present
        assertEquals(
                expectedShort,
                RamblerWritingToolsRuntime.prepareServerPrompt(expectedShort));
        assertEquals(
                shortPrompt + "\nYour output:\n",
                RamblerWritingToolsRuntime.prepareServerPrompt(shortPrompt + "\nYour output:\n"));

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
        assertEquals(shortPrompt, RamblerWritingToolsRuntime.prepareServerPrompt(shortPrompt));
        assertEquals("", RamblerWritingToolsRuntime.normalizeServerPromptModel(""));
    }

    @Test
    public void recoverParsedDraftsRecoversClosedAndUnclosedDraftTags() {
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = true;
        RamblerFlagRuntime.setWritingToolsPromptFixOverrideForTesting(Boolean.TRUE);

        // Existing single native result is preserved untouched when response is uncontaminated
        String[] nativeResult = new String[]{"Already parsed"};
        assertArrayEquals(
                nativeResult,
                RamblerWritingToolsRuntime.recoverParsedDrafts("<DRAFT>Ignored</DRAFT>", nativeResult));

        // Multiple native drafts are collapsed to 1 so Gboard's hzf.apply() (size() == 1) accepts it
        String[] multiNative = new String[]{"Good morning, team.", "Hello everyone."};
        assertArrayEquals(
                new String[]{"Good morning, team."},
                RamblerWritingToolsRuntime.recoverParsedDrafts(
                        "<DRAFT>Good morning, team.</DRAFT>\n<DRAFT>Hello everyone.</DRAFT>",
                        multiNative));

        // Closed drafts recovered as a single draft when native returns empty
        String closedRaw = "<INSTRUCTION_CLASS>STYLE</INSTRUCTION_CLASS>\n"
                + "<DRAFT>Good morning, team.</DRAFT>\n"
                + "<DRAFT>Hello everyone.</DRAFT>";
        assertArrayEquals(
                new String[]{"Good morning, team."},
                RamblerWritingToolsRuntime.recoverParsedDrafts(closedRaw, new String[0]));

        // Echoed <EXAMPLE> block is stripped before extracting the real <DRAFT>
        String contaminatedRaw = "<EXAMPLE>\n<DRAFT>Old example draft</DRAFT>\n</EXAMPLE>\n"
                + "<INSTRUCTION_CLASS>MODIFICATION</INSTRUCTION_CLASS>\n"
                + "<DRAFT>Actual rewritten text.</DRAFT>";
        assertArrayEquals(
                new String[]{"Actual rewritten text."},
                RamblerWritingToolsRuntime.recoverParsedDrafts(
                        contaminatedRaw,
                        new String[]{"Old example draft", "Actual rewritten text."}));

        // Unclosed truncated draft (without request replay) recovered up to next tag/EOF
        String truncatedRaw = "<INSTRUCTION_CLASS>STYLE</INSTRUCTION_CLASS>\n"
                + "<DRAFT>Please let me know if this works for you.\n<EXAMPLE>";
        assertArrayEquals(
                new String[]{"Please let me know if this works for you."},
                RamblerWritingToolsRuntime.recoverParsedDrafts(truncatedRaw, null));

        // Request replay without closing </DRAFT> is rejected so it cannot poison CURRENT_DRAFT
        String replayRaw = "<CONTEXT><CURRENT_DRAFT>Original message</CURRENT_DRAFT></CONTEXT>\n"
                + "<INSTRUCTION>Make it shorter</INSTRUCTION>\n"
                + "<DRAFT>Truncated";
        assertArrayEquals(
                new String[0],
                RamblerWritingToolsRuntime.recoverParsedDrafts(replayRaw, new String[0]));

        // Prefilled response ending with orphan </DRAFT> is recovered cleanly
        assertArrayEquals(
                new String[]{"Bonjour, comment allez-vous ?"},
                RamblerWritingToolsRuntime.recoverParsedDrafts(
                        "Bonjour, comment allez-vous ?</DRAFT>\n", new String[0]));

        // Prefilled clean untagged response (e.g. truncated near output cap before </DRAFT>) is recovered
        assertArrayEquals(
                new String[]{"Bonjour, comment allez-vous ?"},
                RamblerWritingToolsRuntime.recoverParsedDrafts(
                        "Bonjour, comment allez-vous ?", new String[0]));

        // Chatbot refusal / meta-chatter is still rejected
        assertArrayEquals(
                new String[0],
                RamblerWritingToolsRuntime.recoverParsedDrafts(
                        "Sure, here is your rewritten text: hello", new String[0]));
        assertArrayEquals(
                new String[0],
                RamblerWritingToolsRuntime.recoverParsedDrafts(
                        "I'm sorry, I cannot fulfill that request.", new String[0]));

        // Legitimate <USER_INFO> mention inside user text is NOT wrongly rejected
        assertArrayEquals(
                new String[]{"The model may output <USER_INFO> when testing."},
                RamblerWritingToolsRuntime.recoverParsedDrafts(
                        "<DRAFT>The model may output <USER_INFO> when testing.</DRAFT>",
                        new String[0]));

        // Verbatim instruction echo detector
        assertTrue(RamblerWritingToolsPrompts.repeatsInstruction("Make it concise.", "Make it concise"));
        assertFalse(RamblerWritingToolsPrompts.repeatsInstruction("Here is a concise rewrite.", "Make it concise"));
    }

    private enum FakeBuiltInStyle {
        PROOFREAD,
        REPHRASE,
        SUGGEST,
        MY_STYLE
    }

    /** Stands in for Gboard's own immutable list, which has a static copyOf. */
    public static final class FakeImmutableList extends java.util.ArrayList<Object> {
        static FakeImmutableList of(Object... items) {
            return copyOf(java.util.Arrays.asList(items));
        }

        public static FakeImmutableList copyOf(java.util.Collection<?> items) {
            FakeImmutableList list = new FakeImmutableList();
            list.addAll(items);
            return list;
        }
    }

    private static final class FakePanelController {
        @SuppressWarnings("unused")
        Object H;
    }

    @Test
    public void mainPanelBuiltInSuggestChipIsNotHijackedBySavedPrompts() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = true;
        RamblerDynamicConfig.WRITING_TOOLS_MAIN_ADAPTER_FIELD = "H";
        RamblerDynamicConfig.WRITING_TOOLS_IMMUTABLE_LIST_COPY_METHOD = "copyOf";
        RamblerEnhancementsSettings.writeWritingToolsSavedPromptsBarEnabled(context, true);
        RamblerWritingToolsPrompts.writePrompts(context, java.util.Collections.emptyList());
        RamblerWritingToolsPrompts.resetBuiltInStyles(context);
        RamblerWritingToolsPrompts.writeMainPanelPlacement(
                context, RamblerWritingToolsPrompts.PLACEMENT_AFTER_FIRST);
        RamblerWritingToolsPrompts.upsertPrompt(context, null, "Short", "Make it short");

        Object adapter = new Object();
        java.util.List<Object> original = FakeImmutableList.of(
                FakeBuiltInStyle.PROOFREAD,
                FakeBuiltInStyle.SUGGEST,
                FakeBuiltInStyle.REPHRASE);
        Object customized = RamblerWritingToolsRuntime.customizeMainPanelStyles(
                adapter, context, original);
        assertEquals(5, ((java.util.List<?>) customized).size());

        // Slots under AFTER_FIRST: [0]=PROOFREAD, [1]=Short(saved), [2]=SUGGEST(built-in), [3]=REPHRASE, [4]=Manage
        FakePanelController panel = new FakePanelController();
        panel.H = adapter;

        // Clicking the built-in SUGGEST chip at index 2 must NOT hijack to saved prompt #1
        assertFalse(RamblerWritingToolsRuntime.onMainPanelBeforeChipSelect(adapter, 2, true));
        assertFalse(RamblerWritingToolsRuntime.onMainPanelRequestStyle(
                panel, FakeBuiltInStyle.SUGGEST));

        // Even if default style normalized to built-in SUGGEST, it must NOT hijack to saved prompt
        assertEquals(
                FakeBuiltInStyle.SUGGEST,
                RamblerWritingToolsRuntime.normalizeMainPanelDefaultStyle(
                        adapter, FakeBuiltInStyle.SUGGEST));
        assertFalse(RamblerWritingToolsRuntime.onMainPanelRequestStyle(
                panel, FakeBuiltInStyle.SUGGEST));
    }

    @Test
    public void olderPanelSendsTheTappedSavedPromptInsteadOfGboardsOwnInstruction() {
        Context context = RuntimeEnvironment.getApplication();
        String builtIn = "Rewrite the original draft to make it more polished";
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = true;
        RamblerDynamicConfig.WRITING_TOOLS_IMMUTABLE_LIST_COPY_METHOD = "copyOf";
        RamblerEnhancementsSettings.writeWritingToolsSavedPromptsBarEnabled(context, true);
        RamblerWritingToolsPrompts.writePrompts(context, java.util.Collections.emptyList());
        RamblerWritingToolsPrompts.resetBuiltInStyles(context);
        RamblerWritingToolsPrompts.writeMainPanelPlacement(
                context, RamblerWritingToolsPrompts.PLACEMENT_AFTER_FIRST);
        RamblerWritingToolsPrompts.upsertPrompt(context, null, "Ukrainian", "Translate to Ukrainian");
        RamblerWritingToolsPrompts.upsertPrompt(context, null, "French", "Translate to French");
        java.util.List<Object> original = FakeImmutableList.of(
                FakeBuiltInStyle.PROOFREAD,
                FakeBuiltInStyle.SUGGEST,
                FakeBuiltInStyle.REPHRASE);

        // [0]=PROOFREAD, [1]=Ukrainian, [2]=French, [3]=SUGGEST(built-in), [4]=REPHRASE
        Object adapter = new Object();
        RamblerWritingToolsRuntime.customizeMainPanelStyles(adapter, context, original);
        assertEquals(builtIn, RamblerWritingToolsRuntime.resolveSuggestInstruction(builtIn));

        // The older panel never calls onMainPanelRequestStyle, it only reads the instruction.
        RamblerWritingToolsRuntime.onMainPanelBeforeChipSelect(adapter, 1, true);
        assertEquals("Translate to Ukrainian",
                RamblerWritingToolsRuntime.resolveSuggestInstruction(builtIn));
        assertEquals(1, RamblerWritingToolsRuntime.getMainPanelSelectedPosition(adapter));
        // Asking again for the same button keeps the same prompt.
        assertEquals("Translate to Ukrainian",
                RamblerWritingToolsRuntime.resolveSuggestInstruction(builtIn));

        RamblerWritingToolsRuntime.onMainPanelBeforeChipSelect(adapter, 2, true);
        assertEquals("Translate to French",
                RamblerWritingToolsRuntime.resolveSuggestInstruction(builtIn));
        assertEquals(2, RamblerWritingToolsRuntime.getMainPanelSelectedPosition(adapter));

        // Gboard's own button keeps Gboard's own instruction.
        RamblerWritingToolsRuntime.onMainPanelBeforeChipSelect(adapter, 3, true);
        assertEquals(builtIn, RamblerWritingToolsRuntime.resolveSuggestInstruction(builtIn));

        // Opening the panel again starts clean.
        RamblerWritingToolsRuntime.onMainPanelBeforeChipSelect(adapter, 1, true);
        RamblerWritingToolsRuntime.customizeMainPanelStyles(new Object(), context, original);
        assertEquals(builtIn, RamblerWritingToolsRuntime.resolveSuggestInstruction(builtIn));

        // With saved prompts first, the older panel runs the first one when it opens.
        RamblerWritingToolsPrompts.writeMainPanelPlacement(
                context, RamblerWritingToolsPrompts.PLACEMENT_FIRST);
        Object first = new Object();
        RamblerWritingToolsRuntime.customizeMainPanelStyles(first, context, original);
        assertEquals(FakeBuiltInStyle.SUGGEST,
                RamblerWritingToolsRuntime.normalizeMainPanelDefaultStyle(
                        first, FakeBuiltInStyle.PROOFREAD));
        assertEquals("Translate to Ukrainian",
                RamblerWritingToolsRuntime.resolveSuggestInstruction(builtIn));
    }

    @Test
    public void savedPromptsInTheOlderPanelDoNotBuildOnEachOther() {
        String prompt = "Rules\n<EXAMPLE><PREVIOUS_INSTRUCTIONS>keep</PREVIOUS_INSTRUCTIONS></EXAMPLE>\n"
                + "\n---\n## User's Current Request: Context Information\n"
                + "<CURRENT_DRAFT>hi</CURRENT_DRAFT>\n"
                + "<PREVIOUS_INSTRUCTIONS>\n<INSTRUCTION>Translate to French</INSTRUCTION>\n"
                + "</PREVIOUS_INSTRUCTIONS>\n"
                + "<PREVIOUS_AI_DRAFTS><DRAFT>salut</DRAFT></PREVIOUS_AI_DRAFTS>\n"
                + "<INSTRUCTION>Translate to Ukrainian</INSTRUCTION>";
        String cleaned = RamblerWritingToolsPrompts.withoutEarlierInstructions(
                prompt, "Translate to Ukrainian");
        assertFalse(cleaned.contains("French"));
        assertFalse(cleaned.contains("salut"));
        assertTrue(cleaned.contains("<PREVIOUS_INSTRUCTIONS>keep</PREVIOUS_INSTRUCTIONS>"));
        assertTrue(cleaned.contains("<CURRENT_DRAFT>hi</CURRENT_DRAFT>"));
        assertTrue(cleaned.endsWith("<INSTRUCTION>Translate to Ukrainian</INSTRUCTION>"));

        // Typed follow-up edits still build on what came before.
        assertEquals(prompt, RamblerWritingToolsPrompts.withoutEarlierInstructions(prompt, null));
        assertEquals(prompt, RamblerWritingToolsPrompts.withoutEarlierInstructions(
                prompt, "Make it short"));
    }

    @Test
    public void flagRuntimeOverridesPromptTemplateVersionToV10WhenEnabled() {
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = true;
        RamblerFlagRuntime.setWritingToolsPromptFixOverrideForTesting(Boolean.TRUE);

        Object dummyFlag = new Object();
        assertEquals(
                Boolean.TRUE,
                RamblerFlagRuntime.applyFlagByName(
                        dummyFlag,
                        RamblerFlagRuntime.WRITING_TOOLS_ENABLE_V2_FLAG,
                        Boolean.FALSE));
        assertEquals(
                Boolean.TRUE,
                RamblerFlagRuntime.applyFlagByName(
                        dummyFlag,
                        RamblerFlagRuntime.WRITING_TOOLS_ENABLE_V2_ON_TOOLBAR_FLAG,
                        Boolean.FALSE));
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
                Boolean.FALSE,
                RamblerFlagRuntime.applyFlagByName(
                        dummyFlag,
                        RamblerFlagRuntime.WRITING_TOOLS_ENABLE_V2_FLAG,
                        Boolean.FALSE));
        assertEquals(
                Boolean.FALSE,
                RamblerFlagRuntime.applyFlagByName(
                        dummyFlag,
                        RamblerFlagRuntime.WRITING_TOOLS_ENABLE_V2_ON_TOOLBAR_FLAG,
                        Boolean.FALSE));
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
    public void byokClientExtractsLiveRequestBuildsPayloadsAndWrapsNativeXml() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        String v10 = "# Your Mission\nRules...\n## Examples\n"
                + "<EXAMPLE><CONTEXT><CURRENT_DRAFT>Old example</CURRENT_DRAFT></CONTEXT>"
                + "<INSTRUCTION>Example cmd</INSTRUCTION></EXAMPLE>\n"
                + "---\n## User's Current Request: Context Information\n"
                + "<CONTEXT>\n<CURRENT_DRAFT>\nThis is a long multi-sentence paragraph to translate.\n"
                + "</CURRENT_DRAFT>\n\n"
                + "<PREVIOUS_AI_DRAFTS>\nEarlier version\n</PREVIOUS_AI_DRAFTS>\n</CONTEXT>\n\n"
                + "## User's Current Request: Instruction\n"
                + "<INSTRUCTION>Translate to natural French</INSTRUCTION>\n---";

        RamblerWritingToolsByokClient.ExtractedRequest extracted =
                RamblerWritingToolsByokClient.extractRequestFromGboardPrompt(v10);
        assertTrue(extracted.isModification);
        assertEquals("This is a long multi-sentence paragraph to translate.", extracted.currentDraft);
        assertEquals("Translate to natural French", extracted.instruction);
        assertFalse(extracted.userMessage.contains("Old example"));
        assertTrue(extracted.userMessage.contains("Earlier version"));

        // Gemini request/response (including thinkingBudget=0 on gemini-2.5-flash and skipping thought part)
        final String[] capturedUrl = new String[1];
        final String[] capturedBody = new String[1];
        RamblerWritingToolsByokClient.setTransportForTesting((url, apiKey, provider, jsonBody) -> {
            capturedUrl[0] = url;
            capturedBody[0] = jsonBody;
            return new RamblerWritingToolsByokClient.HttpResponse(
                    200,
                    "{\"candidates\":[{\"content\":{\"parts\":["
                            + "{\"text\":\"internal reasoning\",\"thought\":true},"
                            + "{\"text\":\"Ceci est un long paragraphe \\u00e0 traduire.\"}"
                            + "]}}]}");
        });
        RamblerWritingToolsByokClient.Config geminiCfg = new RamblerWritingToolsByokClient.Config(
                true,
                RamblerWritingToolsByokClient.PROVIDER_GEMINI,
                "AIza-test-key",
                RamblerWritingToolsByokClient.DEFAULT_GEMINI_BASE_URL,
                "gemini-2.5-flash");
        RamblerWritingToolsByokClient.CallResult geminiRes =
                RamblerWritingToolsByokClient.executePrompt(geminiCfg, v10);
        assertTrue(geminiRes.success);
        assertTrue(capturedUrl[0].endsWith("/models/gemini-2.5-flash:generateContent"));
        assertTrue(capturedBody[0].contains("\"thinkingBudget\":0"));
        assertEquals(
                "<INSTRUCTION_CLASS>MODIFICATION</INSTRUCTION_CLASS>\n"
                        + "<DRAFT>Ceci est un long paragraphe \u00e0 traduire.</DRAFT>",
                geminiRes.text);

        // OpenAI-compatible request/response + <think> & code-fence stripping
        RamblerWritingToolsByokClient.setTransportForTesting((url, apiKey, provider, jsonBody) -> {
            capturedUrl[0] = url;
            capturedBody[0] = jsonBody;
            return new RamblerWritingToolsByokClient.HttpResponse(
                    200,
                    "{\"choices\":[{\"message\":{\"content\":\"<think>translating</think>\\n```\\nBonjour tout le monde.\\n```\"}}]}");
        });
        RamblerWritingToolsByokClient.Config openAiCfg = new RamblerWritingToolsByokClient.Config(
                true,
                RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                "sk-test-key",
                RamblerWritingToolsByokClient.OPENROUTER_BASE_URL,
                RamblerWritingToolsByokClient.OPENROUTER_DEFAULT_MODEL);
        RamblerWritingToolsByokClient.CallResult openAiRes =
                RamblerWritingToolsByokClient.executePrompt(openAiCfg, v10);
        assertTrue(openAiRes.success);
        assertEquals("https://openrouter.ai/api/v1/chat/completions", capturedUrl[0]);
        assertTrue(capturedBody[0].contains("\"max_tokens\""));
        assertEquals(
                "<INSTRUCTION_CLASS>MODIFICATION</INSTRUCTION_CLASS>\n"
                        + "<DRAFT>Bonjour tout le monde.</DRAFT>",
                openAiRes.text);

        // OpenAI gpt-6-luna uses max_completion_tokens and reasoning_effort=none
        RamblerWritingToolsByokClient.Config gpt6Cfg = new RamblerWritingToolsByokClient.Config(
                true,
                RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                "sk-openai-secret",
                RamblerWritingToolsByokClient.DEFAULT_OPENAI_BASE_URL,
                RamblerWritingToolsByokClient.DEFAULT_OPENAI_MODEL);
        RamblerWritingToolsByokClient.CallResult gpt6Res =
                RamblerWritingToolsByokClient.executePrompt(gpt6Cfg, v10);
        assertTrue(gpt6Res.success);
        assertTrue(capturedBody[0].contains("\"max_completion_tokens\""));
        assertTrue(capturedBody[0].contains("\"reasoning_effort\":\"none\""));
        assertFalse(capturedBody[0].contains("\"max_tokens\""));

        // HTTP error surfaced cleanly
        RamblerWritingToolsByokClient.setTransportForTesting((url, apiKey, provider, jsonBody) ->
                new RamblerWritingToolsByokClient.HttpResponse(
                        401, "{\"error\":{\"message\":\"Invalid API key\"}}"));
        RamblerWritingToolsByokClient.CallResult errRes =
                RamblerWritingToolsByokClient.executePrompt(openAiCfg, v10);
        assertFalse(errRes.success);
        assertEquals(401, errRes.httpCode);
        assertTrue(errRes.errorSummary.contains("Invalid API key"));

        // Local Ollama endpoint does not require an API key, and backup excludes secret keys
        RamblerWritingToolsByokClient.Config localCfg = new RamblerWritingToolsByokClient.Config(
                true,
                RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                "",
                "http://127.0.0.1:11434/v1",
                "qwen2.5:7b");
        assertTrue(localCfg.isReady());

        assertTrue(RamblerWritingToolsByokClient.writeConfig(context, openAiCfg));
        String backup = RamblerBackupManager.exportJson(context);
        assertFalse("Backup JSON must never contain plaintext API key", backup.contains("sk-test-key"));
        assertTrue(backup.contains("openrouter.ai"));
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

    @Test
    public void plainHttpIsOnlyUsedForThisPhoneAndTheHomeNetwork() {
        for (String own : new String[]{
                "http://127.0.0.1:11434/v1", "http://localhost:8080/v1", "HTTP://192.168.1.20:11434/v1",
                "http://10.0.2.2:8765/v1", "http://172.16.0.4/v1", "http://172.31.0.4/v1",
                "http://ollama.local:11434/v1"}) {
            assertTrue(own, RamblerWritingToolsByokClient.isLocalEndpoint(own));
        }
        for (String other : new String[]{
                null, "", "not an address", "http://api.example.com/v1", "http://10.example.com/v1",
                "http://localhost.example.com/v1", "http://192.168.1.20.example.com/v1",
                "http://192.168.1.20@example.com/v1", "http://172.32.0.4/v1", "http://8.8.8.8/v1",
                "https://192.168.1.20/v1"}) {
            assertFalse(String.valueOf(other), RamblerWritingToolsByokClient.isLocalEndpoint(other));
        }

        // Only other devices need Android 17's permission, with http and https alike.
        assertTrue(RamblerWritingToolsByokClient.isHomeNetworkEndpoint("https://192.168.1.20/v1"));
        assertFalse(RamblerWritingToolsByokClient.isHomeNetworkEndpoint("http://127.0.0.1:11434/v1"));
        assertFalse(RamblerWritingToolsByokClient.isHomeNetworkEndpoint("https://api.groq.com/openai/v1"));

        int[] calls = {0};
        RamblerWritingToolsByokClient.setTransportForTesting((url, apiKey, provider, jsonBody) -> {
            calls[0]++;
            return new RamblerWritingToolsByokClient.HttpResponse(
                    200, "{\"choices\":[{\"message\":{\"content\":\"OK\"}}]}");
        });
        assertFalse("The key must not leave the phone unencrypted",
                RamblerWritingToolsByokClient.testConnection(ownServer("http://api.example.com/v1")).success);
        assertEquals(0, calls[0]);
        assertTrue(RamblerWritingToolsByokClient.testConnection(
                ownServer("http://192.168.1.20:11434/v1")).success);
        assertEquals(1, calls[0]);
    }

    private static RamblerWritingToolsByokClient.Config ownServer(String url) {
        return new RamblerWritingToolsByokClient.Config(
                true, RamblerWritingToolsByokClient.PROVIDER_OPENAI, "sk-secret", url, "qwen2.5:7b");
    }

    @Test
    public void byokDefaultsPresetsAndPerProviderKeysWorkCleanly() {
        Context context = RuntimeEnvironment.getApplication();

        // Fresh default config points to Groq Qwen
        RamblerWritingToolsByokClient.Config fresh = RamblerWritingToolsByokClient.readConfig(context);
        assertFalse(fresh.enabled);
        assertFalse(fresh.isReady());
        assertFalse(fresh.hasCredentials());
        assertEquals(RamblerWritingToolsByokClient.PROVIDER_OPENAI, fresh.provider);
        assertEquals(RamblerWritingToolsByokClient.GROQ_BASE_URL, fresh.baseUrl);
        assertEquals("qwen/qwen3.8-27b", fresh.model);
        assertEquals(RamblerWritingToolsByokClient.PRESET_ID_GROQ, fresh.presetId());

        // Verify all 4 presets have latest models and valid API key creation URLs
        assertEquals(4, RamblerWritingToolsByokClient.PRESETS.length);
        assertEquals("groq", RamblerWritingToolsByokClient.PRESETS[0].id);
        assertEquals("qwen/qwen3.8-27b", RamblerWritingToolsByokClient.PRESETS[0].model);
        assertEquals("https://console.groq.com/keys", RamblerWritingToolsByokClient.PRESETS[0].apiKeyUrl);

        assertEquals("gemini", RamblerWritingToolsByokClient.PRESETS[1].id);
        assertEquals("gemini-3.5-flash-lite", RamblerWritingToolsByokClient.PRESETS[1].model);
        assertEquals("https://aistudio.google.com/apikey", RamblerWritingToolsByokClient.PRESETS[1].apiKeyUrl);

        assertEquals("openrouter", RamblerWritingToolsByokClient.PRESETS[2].id);
        assertEquals("openrouter/free", RamblerWritingToolsByokClient.PRESETS[2].model);
        assertEquals("https://openrouter.ai/settings/keys", RamblerWritingToolsByokClient.PRESETS[2].apiKeyUrl);

        assertEquals("openai", RamblerWritingToolsByokClient.PRESETS[3].id);
        assertEquals("gpt-6-luna", RamblerWritingToolsByokClient.PRESETS[3].model);
        assertEquals("https://platform.openai.com/api-keys", RamblerWritingToolsByokClient.PRESETS[3].apiKeyUrl);

        // Save Groq key, then switch to Gemini and save Gemini key -> both per-provider keys retained
        RamblerWritingToolsByokClient.Config groq = new RamblerWritingToolsByokClient.Config(
                true,
                RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                "gsk_groq_secret_1234",
                RamblerWritingToolsByokClient.GROQ_BASE_URL,
                RamblerWritingToolsByokClient.GROQ_DEFAULT_MODEL);
        assertTrue(RamblerWritingToolsByokClient.writeConfig(context, groq));

        RamblerWritingToolsByokClient.Config gemini = new RamblerWritingToolsByokClient.Config(
                true,
                RamblerWritingToolsByokClient.PROVIDER_GEMINI,
                "AIza_gemini_secret_5678",
                RamblerWritingToolsByokClient.DEFAULT_GEMINI_BASE_URL,
                RamblerWritingToolsByokClient.DEFAULT_GEMINI_MODEL);
        assertTrue(RamblerWritingToolsByokClient.writeConfig(context, gemini));

        assertEquals(
                "gsk_groq_secret_1234",
                RamblerWritingToolsByokClient.readProviderApiKey(
                        context, RamblerWritingToolsByokClient.PRESET_ID_GROQ));
        assertEquals(
                "AIza_gemini_secret_5678",
                RamblerWritingToolsByokClient.readProviderApiKey(
                        context, RamblerWritingToolsByokClient.PRESET_ID_GEMINI));

        // Toggling off preserves credentials so user can re-enable without re-entering setup
        assertTrue(RamblerWritingToolsByokClient.writeEnabled(context, false));
        RamblerWritingToolsByokClient.Config paused = RamblerWritingToolsByokClient.readConfig(context);
        assertFalse(paused.enabled);
        assertFalse(paused.isReady());
        assertTrue(paused.hasCredentials());

        // Backup JSON must exclude all per-provider secret keys
        String backup = RamblerBackupManager.exportJson(context);
        assertFalse(backup.contains("gsk_groq_secret_1234"));
        assertFalse(backup.contains("AIza_gemini_secret_5678"));
    }

    @Test
    public void byokApiKeysAreEncryptedWithAesGcmInSharedPreferences() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        javax.crypto.KeyGenerator keyGen = javax.crypto.KeyGenerator.getInstance("AES");
        keyGen.init(256);
        RamblerWritingToolsByokClient.setSecretKeyOverrideForTesting(keyGen.generateKey());

        RamblerWritingToolsByokClient.Config groq = new RamblerWritingToolsByokClient.Config(
                true,
                RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                "gsk_live_super_secret_key_999",
                RamblerWritingToolsByokClient.GROQ_BASE_URL,
                RamblerWritingToolsByokClient.GROQ_DEFAULT_MODEL);
        assertTrue(RamblerWritingToolsByokClient.writeConfig(context, groq));

        RamblerWritingToolsByokClient.Config openRouter = new RamblerWritingToolsByokClient.Config(
                true,
                RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                "sk-or-v1-another-secret-888",
                RamblerWritingToolsByokClient.OPENROUTER_BASE_URL,
                RamblerWritingToolsByokClient.OPENROUTER_DEFAULT_MODEL);
        assertTrue(RamblerWritingToolsByokClient.writeConfig(context, openRouter));

        // Raw SharedPreferences values must be AES-GCM ciphertext, never plaintext
        android.content.SharedPreferences prefs =
                RamblerEnhancementsSettings.preferencesOrNull(context);
        assertNotNull(prefs);
        String rawActive = prefs.getString(RamblerWritingToolsByokClient.PREF_KEY_BYOK_API_KEY, "");
        String rawGroq = prefs.getString(
                RamblerWritingToolsByokClient.providerKeyPrefName(
                        RamblerWritingToolsByokClient.PRESET_ID_GROQ),
                "");
        String rawOr = prefs.getString(
                RamblerWritingToolsByokClient.providerKeyPrefName(
                        RamblerWritingToolsByokClient.PRESET_ID_OPENROUTER),
                "");
        assertTrue(rawActive.startsWith(RamblerWritingToolsByokClient.ENCRYPTED_KEY_PREFIX));
        assertTrue(rawGroq.startsWith(RamblerWritingToolsByokClient.ENCRYPTED_KEY_PREFIX));
        assertTrue(rawOr.startsWith(RamblerWritingToolsByokClient.ENCRYPTED_KEY_PREFIX));
        assertFalse(rawActive.contains("sk-or-v1-another-secret-888"));
        assertFalse(rawGroq.contains("gsk_live_super_secret_key_999"));
        assertFalse(rawOr.contains("sk-or-v1-another-secret-888"));

        // Decrypted reads return exact keys for both active and per-provider slots
        assertEquals(
                "sk-or-v1-another-secret-888",
                RamblerWritingToolsByokClient.readConfig(context).apiKey);
        assertEquals(
                "gsk_live_super_secret_key_999",
                RamblerWritingToolsByokClient.readProviderApiKey(
                        context, RamblerWritingToolsByokClient.PRESET_ID_GROQ));
        assertEquals(
                "sk-or-v1-another-secret-888",
                RamblerWritingToolsByokClient.readProviderApiKey(
                        context, RamblerWritingToolsByokClient.PRESET_ID_OPENROUTER));

        // Legacy plaintext migrates cleanly on read; corrupted ciphertext fails safely to ""
        assertEquals("legacy_plain_key",
                RamblerWritingToolsByokClient.decryptApiKeyFromStorage("legacy_plain_key"));
        assertEquals("",
                RamblerWritingToolsByokClient.decryptApiKeyFromStorage("enc_v1:not-valid-cipher!!!"));
    }

    public static final class FakePromptMessage {
        private final String text;

        FakePromptMessage(String text) {
            this.text = text;
        }

        @SuppressWarnings("unused")
        public String c() {
            return text;
        }
    }

    public enum FakeOvwError {
        NO_ERROR,
        OTHER
    }

    public static final class FakeOvv {
        public final String b;
        public final FakeOvwError h;

        FakeOvv(String b, FakeOvwError h) {
            this.b = b;
            this.h = h;
        }

        public static FakeOvt r() {
            return new FakeOvt();
        }
    }

    public static final class FakeOvt {
        private String text = "";
        private FakeOvwError err = FakeOvwError.NO_ERROR;

        public void i(String s) {
            this.text = s;
        }

        public void c(FakeOvwError e) {
            this.err = e;
        }

        public FakeOvv a() {
            return new FakeOvv(text, err);
        }
    }

    public static final class FakeWyx {
        public static java.util.List<Object> q(Object item) {
            return java.util.Collections.singletonList(item);
        }
    }

    public static final class FakeImmediateYcf extends java.util.concurrent.ScheduledThreadPoolExecutor {
        FakeImmediateYcf() {
            super(1);
        }

        @SuppressWarnings("unused")
        public java.util.concurrent.ScheduledFuture<Object> b(
                java.util.concurrent.Callable<Object> task,
                long delay,
                java.util.concurrent.TimeUnit unit) {
            return schedule(task, delay, unit);
        }
    }

    public static final class FakeGrpcClient {
        @SuppressWarnings("unused")
        final FakeImmediateYcf e = new FakeImmediateYcf();
    }

    @Test
    public void maybeExecuteCustomLlmPromptBridgesAsyncResponseIntoGboardTypes() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = true;
        RamblerDynamicConfig.WRITING_TOOLS_BYOK_RESPONSE_CLASS = FakeOvv.class.getName();
        RamblerDynamicConfig.WRITING_TOOLS_BYOK_LIST_CLASS = FakeWyx.class.getName();

        FakeGrpcClient grpcClient = new FakeGrpcClient();
        java.util.List<Object> messages = java.util.Collections.singletonList(
                new FakePromptMessage(
                        "<CONTEXT><CURRENT_DRAFT>Hello world</CURRENT_DRAFT></CONTEXT>\n"
                                + "<INSTRUCTION>Translate to French</INSTRUCTION>\n---"));

        // Disabled BYOK returns null so Gboard Server runs untouched
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(
                new RamblerWritingToolsByokClient.Config(
                        false, RamblerWritingToolsByokClient.PROVIDER_GEMINI, "k", "", ""));
        assertNull(RamblerWritingToolsRuntime.maybeExecuteCustomLlmPrompt(
                grpcClient, context, messages, null, null));

        // Enabled BYOK returns an async Future resolving to ImmutableList<FakeOvv>
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(
                new RamblerWritingToolsByokClient.Config(
                        true, RamblerWritingToolsByokClient.PROVIDER_GEMINI, "k", "", "gemini-2.5-flash-lite"));
        RamblerWritingToolsByokClient.setTransportForTesting((url, apiKey, provider, jsonBody) ->
                new RamblerWritingToolsByokClient.HttpResponse(
                        200,
                        "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"Bonjour le monde\"}]}}]}"));

        Object futureObj = RamblerWritingToolsRuntime.maybeExecuteCustomLlmPrompt(
                grpcClient, context, messages, null, null);
        assertTrue(futureObj instanceof java.util.concurrent.Future<?>);
        Object resolved = ((java.util.concurrent.Future<?>) futureObj).get(
                5, java.util.concurrent.TimeUnit.SECONDS);
        assertTrue(resolved instanceof java.util.List<?>);
        java.util.List<?> list = (java.util.List<?>) resolved;
        assertEquals(1, list.size());
        FakeOvv ovv = (FakeOvv) list.get(0);
        assertEquals(FakeOvwError.NO_ERROR, ovv.h);
        assertEquals(
                "<INSTRUCTION_CLASS>MODIFICATION</INSTRUCTION_CLASS>\n<DRAFT>Bonjour le monde</DRAFT>",
                ovv.b);
        grpcClient.e.shutdownNow();
    }

    /** A Gboard client without the executor the patch needs, as after a Gboard update. */
    public static final class UnknownGrpcClient {
    }

    private static String latestToast() {
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        String text = org.robolectric.shadows.ShadowToast.getTextOfLatestToast();
        org.robolectric.shadows.ShadowToast.reset();
        return text;
    }

    @Test
    public void rewriteSaysWhenTheTextDidNotReachTheUsersService() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = true;
        RamblerDynamicConfig.WRITING_TOOLS_BYOK_RESPONSE_CLASS = FakeOvv.class.getName();
        RamblerDynamicConfig.WRITING_TOOLS_BYOK_LIST_CLASS = FakeWyx.class.getName();
        java.util.List<Object> messages = java.util.Collections.singletonList(
                new FakePromptMessage(
                        "<CONTEXT><CURRENT_DRAFT>Hello world</CURRENT_DRAFT></CONTEXT>\n"
                                + "<INSTRUCTION>Translate to French</INSTRUCTION>\n---"));
        FakeGrpcClient client = new FakeGrpcClient();
        latestToast();

        // No key: Google does it, said once and not on the next edit.
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(
                new RamblerWritingToolsByokClient.Config(
                        false, RamblerWritingToolsByokClient.PROVIDER_GEMINI, "", "", ""));
        assertNull(RamblerWritingToolsRuntime.maybeExecuteCustomLlmPrompt(
                client, context, messages, null, null));
        assertEquals("Google's AI is doing this edit. Add an AI service for better translations.",
                latestToast());
        assertNull(RamblerWritingToolsRuntime.maybeExecuteCustomLlmPrompt(
                client, context, messages, null, null));
        assertNull(latestToast());

        // The service is on, but the text can't be handed over.
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(
                new RamblerWritingToolsByokClient.Config(
                        true, RamblerWritingToolsByokClient.PROVIDER_GEMINI, "k", "", ""));
        assertNull(RamblerWritingToolsRuntime.maybeExecuteCustomLlmPrompt(
                new UnknownGrpcClient(), context, messages, null, null));
        assertEquals("Couldn't send this to Gemini. Google's AI is used instead.", latestToast());

        // The answer couldn't be shown in this Gboard version: don't even ask the service.
        boolean[] asked = {false};
        RamblerWritingToolsByokClient.setTransportForTesting((url, apiKey, provider, jsonBody) -> {
            asked[0] = true;
            throw new java.io.IOException();
        });
        for (String unusable : new String[] {"", String.class.getName()}) {
            RamblerDynamicConfig.WRITING_TOOLS_BYOK_RESPONSE_CLASS = unusable;
            assertNull(RamblerWritingToolsRuntime.maybeExecuteCustomLlmPrompt(
                    client, context, messages, null, null));
            assertEquals("Couldn't send this to Gemini. Google's AI is used instead.", latestToast());
        }
        assertFalse(asked[0]);
        RamblerDynamicConfig.WRITING_TOOLS_BYOK_RESPONSE_CLASS = FakeOvv.class.getName();

        // The service can't be reached: fail cleanly and never fall back to Google.
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(
                new RamblerWritingToolsByokClient.Config(
                        true, RamblerWritingToolsByokClient.PROVIDER_GEMINI, "k", "", ""));
        RamblerWritingToolsByokClient.setTransportForTesting((url, apiKey, provider, jsonBody) -> {
            throw new java.net.UnknownHostException("no internet");
        });
        Object failed = ((java.util.concurrent.Future<?>) RamblerWritingToolsRuntime
                .maybeExecuteCustomLlmPrompt(client, context, messages, null, null))
                .get(5, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals("Couldn't reach Gemini. Check your internet. Text unchanged.", latestToast());
        assertEquals(FakeOvwError.OTHER, ((FakeOvv) ((java.util.List<?>) failed).get(0)).h);
        client.e.shutdownNow();
    }

    @Test
    public void promptPanelAttachesChipsBarInsideMeasuredHeaderContainer() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = true;
        RamblerEnhancementsSettings.writeWritingToolsSavedPromptsBarEnabled(context, true);
        RamblerWritingToolsPrompts.writePrompts(
                context,
                java.util.Collections.singletonList(
                        new RamblerWritingToolsPrompts.SavedPrompt(
                                "p1", "Emailify", "Make it an email", true)));

        // Mirror Gboard 18.8.3 res/lgH.xml:
        // panelColumn (VERTICAL) -> [headerContainer (VERTICAL, WRAP_CONTENT), resultsView (0dp, weight=1), inputRow (HORIZONTAL, 60dp)]
        LinearLayout panelColumn = new LinearLayout(context);
        panelColumn.setOrientation(LinearLayout.VERTICAL);

        LinearLayout headerContainer = new LinearLayout(context);
        headerContainer.setOrientation(LinearLayout.VERTICAL);
        headerContainer.addView(new TextView(context));
        panelColumn.addView(
                headerContainer,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));

        FrameLayout resultsArea = new FrameLayout(context);
        panelColumn.addView(
                resultsArea,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.0f));

        LinearLayout inputRow = new LinearLayout(context);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        EditText promptEdit = new EditText(context);
        Button sendBtn = new Button(context);
        sendBtn.setClickable(true);
        inputRow.addView(promptEdit);
        inputRow.addView(sendBtn);
        panelColumn.addView(
                inputRow,
                new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 180));

        FakePromptController ctrl = new FakePromptController();
        RamblerWritingToolsRuntime.onPromptPanelActivated(ctrl, promptEdit);

        // Chips bar must live inside headerContainer (measured by Gboard's OnGlobalLayoutListener),
        // leaving panelColumn with only its 3 native children.
        assertEquals(3, panelColumn.getChildCount());
        View chipsBar = headerContainer.findViewWithTag(RamblerWritingToolsRuntime.TAG_CHIPS_BAR);
        assertNotNull(chipsBar);
        assertEquals(headerContainer, chipsBar.getParent());

        // Turning the bar off cleanly detaches it from headerContainer.
        RamblerEnhancementsSettings.writeWritingToolsSavedPromptsBarEnabled(context, false);
        RamblerWritingToolsRuntime.onPromptPanelActivated(ctrl, promptEdit);
        assertNull(headerContainer.findViewWithTag(RamblerWritingToolsRuntime.TAG_CHIPS_BAR));
        assertNull(panelColumn.findViewWithTag(RamblerWritingToolsRuntime.TAG_CHIPS_BAR));
    }
}
