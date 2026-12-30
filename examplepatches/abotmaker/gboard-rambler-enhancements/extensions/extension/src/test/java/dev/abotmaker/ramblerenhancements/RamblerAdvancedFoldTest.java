package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;

/** The "Advanced" folds must never hide something a user changed or searched for. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class RamblerAdvancedFoldTest {
    private boolean cursorFeature;
    private boolean writingTools;
    private Context context;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        cursorFeature = RamblerDynamicConfig.FEATURE_CURSOR_EDITING;
        writingTools = RamblerDynamicConfig.FEATURE_WRITING_TOOLS;
        RamblerEnhancementsTest.setAllFeatureFlagsForUiTest(true);
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = true;
    }

    @After
    public void tearDown() {
        RamblerEnhancementsTest.setAllFeatureFlagsForUiTest(false);
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = writingTools;
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = cursorFeature;
    }

    private RamblerEnhancementsActivity openBehavior(String highlightKey) {
        Intent intent = new Intent(context, RamblerEnhancementsActivity.class)
                .putExtra(RamblerEnhancementsActivity.EXTRA_SECTION,
                        RamblerEnhancementsActivity.SECTION_BEHAVIOR);
        if (highlightKey != null) {
            intent.putExtra(RamblerEnhancementsActivity.EXTRA_HIGHLIGHT_KEY, highlightKey);
        }
        return Robolectric.buildActivity(RamblerEnhancementsActivity.class, intent)
                .setup()
                .get();
    }

    private static int foldVisibility(RamblerEnhancementsActivity activity) {
        View body = activity.getContentContainerForTesting()
                .findViewWithTag("advanced_body_behavior");
        assertNotNull(body);
        return body.getVisibility();
    }

    @Test
    public void foldedByDefaultAndOpensOnTap() {
        RamblerEnhancementsActivity activity = openBehavior(null);
        assertEquals(View.GONE, foldVisibility(activity));

        activity.findRegisteredRowForTesting("advanced_behavior").performClick();
        assertEquals(View.VISIBLE, foldVisibility(activity));
    }

    @Test
    public void staysClosedButSaysHowManySettingsInsideWereChanged() {
        RamblerEnhancementsSettings.writeSmartCursorAfterEditEnabled(
                context, !RamblerEnhancementsSettings.DEFAULT_SMART_CURSOR_AFTER_EDIT);

        RamblerEnhancementsActivity activity = openBehavior(null);

        assertEquals(View.GONE, foldVisibility(activity));
        assertTrue(hasText(activity.findRegisteredRowForTesting("advanced_behavior"), "1 changed"));
    }

    @Test
    public void opensForASearchResultInside() {
        assertEquals(View.VISIBLE, foldVisibility(openBehavior("reselect_after_edit")));
    }

    private View openServiceWindow() {
        RamblerWritingToolsDialogs.showByokConfigDialog(
                Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup().get(), () -> { });
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        return Shadows.shadowOf(dialog).getView();
    }

    @Test
    public void serviceWindowHidesServerFieldsForAStandardSetup() {
        assertEquals(View.GONE,
                openServiceWindow().findViewWithTag("byok_advanced").getVisibility());
    }

    @Test
    public void serviceWindowStaysClosedButSaysACustomModelIsInside() {
        RamblerWritingToolsByokClient.writeConfig(context, new RamblerWritingToolsByokClient.Config(
                true,
                RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                "key",
                RamblerWritingToolsByokClient.GROQ_BASE_URL,
                "some-other-model"));

        View window = openServiceWindow();

        assertEquals(View.GONE, window.findViewWithTag("byok_advanced").getVisibility());
        TextView toggle = window.findViewWithTag("byok_advanced_toggle");
        assertTrue(toggle.getText().toString().endsWith("changed"));
        toggle.performClick();
        assertEquals(View.VISIBLE, window.findViewWithTag("byok_advanced").getVisibility());
    }

    private static void type(View window, String tag, String text) {
        ((TextView) window.findViewWithTag(tag)).setText(text);
    }

    @Test
    public void serviceWindowSavesMoreKeysAndBackupsInTheTappedOrder() {
        saveGroq(true);
        View window = openServiceWindow();
        assertEquals("Backup services: Off",
                ((TextView) window.findViewWithTag("byok_backup_toggle")).getText().toString());
        assertEquals(View.GONE, window.findViewWithTag("byok_backups").getVisibility());

        window.findViewWithTag("byok_add_key").performClick();
        type(window, "byok_extra_key_0", "key-2");
        window.findViewWithTag("byok_backup_toggle").performClick();
        assertEquals(View.GONE, window.findViewWithTag("byok_backup_groq").getVisibility());
        assertTrue(((TextView) window.findViewWithTag("byok_main_is_no_backup")).getText()
                .toString().startsWith("Groq is your main service."));
        window.findViewWithTag("byok_backup_openrouter").performClick();
        type(window, "byok_backup_key_openrouter", "router");
        window.findViewWithTag("byok_backup_gemini").performClick();
        assertEquals("Backup services: OpenRouter, Gemini",
                ((TextView) window.findViewWithTag("byok_backup_toggle")).getText().toString());

        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        assertTrue("Gemini still needs a key", dialog.isShowing());
        type(window, "byok_backup_key_gemini", "gem");
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        assertFalse(dialog.isShowing());

        RamblerWritingToolsByokClient.Config saved =
                RamblerWritingToolsByokClient.readConfig(context);
        assertEquals("key", saved.apiKey);
        assertEquals(java.util.Collections.singletonList("key-2"), saved.extraKeys);
        assertEquals("OpenRouter", saved.backup.serviceName());
        assertEquals("gem", saved.backup.backup.apiKey);
    }

    @Test
    public void promptEditorStartsOnTheUsualServiceAndAsksForAMissingKey() {
        saveGroq(true);
        RamblerWritingToolsDialogs.showPromptEditorDialog(
                Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup().get(),
                new RamblerWritingToolsPrompts.SavedPrompt("p1", "Long", "Make it long"),
                null, null);
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        View window = Shadows.shadowOf(dialog).getView();
        assertEquals("Usual (Groq)",
                ((TextView) window.findViewWithTag("prompt_service_")).getText().toString());
        assertEquals(View.GONE, window.findViewWithTag("prompt_service_key").getVisibility());

        window.findViewWithTag("prompt_service_gemini").performClick();
        assertEquals(View.VISIBLE, window.findViewWithTag("prompt_service_key").getVisibility());
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        assertTrue(dialog.isShowing());
        type(window, "prompt_service_key", "gem");
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        assertFalse(dialog.isShowing());

        assertEquals("gemini",
                RamblerWritingToolsPrompts.serviceForInstruction(context, "Make it long"));
        assertEquals("gem", RamblerWritingToolsByokClient.readProviderApiKey(context, "gemini"));
        assertEquals("The usual service stays", "key",
                RamblerWritingToolsByokClient.readConfig(context).apiKey);
    }

    @Test
    public void promptEditorNeverCutsAPromptThatIsTooLong() {
        RamblerWritingToolsDialogs.showPromptEditorDialog(
                Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup().get(),
                new RamblerWritingToolsPrompts.SavedPrompt("p1", "Slang", "Use slang"),
                null, null);
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        View window = Shadows.shadowOf(dialog).getView();
        TextView note = window.findViewWithTag("prompt_length_note");
        ViewGroup form = (ViewGroup) note.getParent();
        EditText prompt = (EditText) form.getChildAt(form.indexOfChild(note) - 1);
        assertEquals("Use slang", prompt.getText().toString());
        assertEquals(View.GONE, note.getVisibility());

        prompt.setText("a".repeat(8001));
        assertEquals(View.VISIBLE, note.getVisibility());
        assertEquals("This prompt is too long: 8,001 characters. The most is 8,000.",
                note.getText().toString());
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        assertTrue("Nothing is saved or lost", dialog.isShowing());
        assertEquals(8001, prompt.getText().length());
        assertTrue(RamblerWritingToolsPrompts.readPrompts(context).isEmpty());

        prompt.setText("a".repeat(8000));
        assertTrue(note.getText().toString().startsWith("8,000 of 8,000 characters."));
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        assertFalse(dialog.isShowing());
        assertEquals("a".repeat(8000),
                RamblerWritingToolsPrompts.readPrompts(context).get(0).instruction);
    }

    private RamblerEnhancementsActivity openSection(String section) {
        return Robolectric.buildActivity(
                RamblerEnhancementsActivity.class,
                new Intent(context, RamblerEnhancementsActivity.class)
                        .putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, section))
                .setup()
                .get();
    }

    private void saveGroq(boolean enabled) {
        RamblerWritingToolsByokClient.writeConfig(context, new RamblerWritingToolsByokClient.Config(
                enabled,
                RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                "key",
                RamblerWritingToolsByokClient.GROQ_BASE_URL,
                RamblerWritingToolsByokClient.GROQ_DEFAULT_MODEL));
    }

    @Test
    public void rewritePageSaysWhoDoesTheEditsAndTurnsAPausedServiceOn() {
        RamblerEnhancementsActivity page =
                openSection(RamblerEnhancementsActivity.SECTION_WRITING_TOOLS);
        View row = page.findRegisteredRowForTesting("writing_tools_byok_config");
        assertTrue(hasText(row, "Edits use: Google's AI"));

        saveGroq(false);
        page = openSection(RamblerEnhancementsActivity.SECTION_WRITING_TOOLS);
        row = page.findRegisteredRowForTesting("writing_tools_byok_config");
        assertTrue(hasText(row, "Edits use: Google's AI"));
        row.performClick();

        assertTrue(RamblerWritingToolsByokClient.readConfig(context).isReady());
        assertTrue(hasText(
                page.findRegisteredRowForTesting("writing_tools_byok_config"), "Edits use: Groq"));
    }

    @Test
    public void translationAsksBeforeTurningThePausedServiceOn() {
        saveGroq(false);
        RamblerEnhancementsActivity page = openSection(RamblerEnhancementsActivity.SECTION_POST_AI);

        page.findRegisteredRowForTesting("voice_translate").performClick();
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        assertNotNull(dialog);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        assertFalse(RamblerEnhancementsSettings.readVoiceTranslateEnabled(context));
        assertFalse(RamblerWritingToolsByokClient.readConfig(context).enabled);

        page.findRegisteredRowForTesting("voice_translate").performClick();
        ShadowAlertDialog.getLatestAlertDialog()
                .getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        assertTrue(RamblerEnhancementsSettings.readVoiceTranslateEnabled(context));
        assertTrue(RamblerWritingToolsByokClient.readConfig(context).isReady());
    }

    /** Types a key into the open service window and saves it. */
    private AlertDialog saveKeyInOpenWindow(String key) {
        AlertDialog window = ShadowAlertDialog.getLatestAlertDialog();
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        ((TextView) Shadows.shadowOf(window).getView().findViewWithTag("byok_api_key")).setText(key);
        window.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        AlertDialog latest = ShadowAlertDialog.getLatestAlertDialog();
        return latest == window ? null : latest;
    }

    private void forgetQuickActionsChoice() {
        RamblerEnhancementsSettings.preferencesOrNull(context).edit()
                .remove(RamblerEnhancementsSettings.PREF_KEY_POST_ACTION_CHIPS_ENABLED).commit();
    }

    @Test
    public void firstKeyTurnsOnQuickActionsAndOnlyOffersTheAutomaticOnes() {
        forgetQuickActionsChoice();
        openServiceWindow();
        AlertDialog ready = saveKeyInOpenWindow("key");

        assertNotNull(ready);
        View options = Shadows.shadowOf(ready).getView();
        assertNotNull(options.findViewWithTag("ai_ready_voice_translate"));
        assertNotNull(options.findViewWithTag("ai_ready_custom_post_prompts"));
        assertTrue(RamblerEnhancementsSettings.readPostActionChipsEnabled(context));
        assertFalse(RamblerEnhancementsSettings.readVoiceTranslateEnabled(context));
        assertFalse(RamblerEnhancementsSettings.readCustomPostPromptsEnabled(context));

        // Changing the key later is not a first time.
        RamblerEnhancementsSettings.writePostActionChipsEnabled(context, false);
        openServiceWindow();
        assertTrue(saveKeyInOpenWindow("key2") == null);
        assertFalse(RamblerEnhancementsSettings.readPostActionChipsEnabled(context));
    }

    @Test
    public void firstKeyLeavesQuickActionsOffIfTheUserTurnedThemOff() {
        RamblerEnhancementsSettings.writePostActionChipsEnabled(context, false);
        openServiceWindow();
        assertNotNull(saveKeyInOpenWindow("key"));
        assertFalse(RamblerEnhancementsSettings.readPostActionChipsEnabled(context));
    }

    @Test
    public void translationTurnsOnOnceTheMissingKeyIsSaved() {
        RamblerEnhancementsActivity page = openSection(RamblerEnhancementsActivity.SECTION_POST_AI);
        page.findRegisteredRowForTesting("voice_translate").performClick();
        ShadowAlertDialog.getLatestAlertDialog()
                .getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        assertFalse(RamblerEnhancementsSettings.readVoiceTranslateEnabled(context));

        page.findRegisteredRowForTesting("voice_translate").performClick();
        assertTrue("No extra window on the way", saveKeyInOpenWindow("key") == null);
        assertTrue(RamblerEnhancementsSettings.readVoiceTranslateEnabled(context));
        assertFalse(RamblerEnhancementsSettings.readCustomPostPromptsEnabled(context));
    }

    private static boolean hasText(View view, String text) {
        if (view instanceof TextView && text.contentEquals(((TextView) view).getText())) {
            return true;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (hasText(group.getChildAt(i), text)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Test
    public void spokenTemplatesAreBackOnScreenUnderAdvanced() {
        boolean productivity = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        try {
            RamblerEnhancementsActivity activity = Robolectric.buildActivity(
                    RamblerEnhancementsActivity.class,
                    new Intent(context, RamblerEnhancementsActivity.class)
                            .putExtra(RamblerEnhancementsActivity.EXTRA_SECTION,
                                    RamblerEnhancementsActivity.SECTION_POST_AI)
                            .putExtra(RamblerEnhancementsActivity.EXTRA_HIGHLIGHT_KEY,
                                    "spoken_templates"))
                    .setup()
                    .get();

            assertEquals(View.VISIBLE, activity.getContentContainerForTesting()
                    .findViewWithTag("advanced_body_templates").getVisibility());
            assertNotNull(activity.findRegisteredRowForTesting("spoken_templates"));
        } finally {
            RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = productivity;
        }
    }

    @Test
    public void searchStillFindsSettingsByTheirOldNames() {
        String[] oldNames = {
                "voice snippet", "send suffix", "search suffix", "auto-search", "auto-sync contact",
                "auto-learn", "waveform presets", "find & replace", "smart hybrid", "strict word guard",
                "survive rotation", "max duration", "export", "sandbox", "report a problem",
                "\u0441\u043d\u0438\u043f\u043f\u0435\u0442", "\u0441\u043d\u0456\u043f\u0435\u0442"};
        boolean[] saved = {
                RamblerDynamicConfig.FEATURE_WAVEFORM,
                RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS,
                RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY,
                RamblerDynamicConfig.FEATURE_CONTACT_NAMES,
                RamblerDynamicConfig.FEATURE_CURSOR_EDITING,
                RamblerDynamicConfig.FEATURE_APP_CONTEXT,
                RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS,
                RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON,
                RamblerDynamicConfig.FEATURE_ROTATION_GRACE};
        RamblerEnhancementsTest.setAllFeatureFlagsForUiTest(true);
        RamblerDynamicConfig.FEATURE_ROTATION_GRACE = true;
        try {
            for (String name : oldNames) {
                assertTrue(name, !RamblerSettingsCatalog.filterSettings(name).isEmpty());
            }
        } finally {
            RamblerDynamicConfig.FEATURE_WAVEFORM = saved[0];
            RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS = saved[1];
            RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = saved[2];
            RamblerDynamicConfig.FEATURE_CONTACT_NAMES = saved[3];
            RamblerDynamicConfig.FEATURE_CURSOR_EDITING = saved[4];
            RamblerDynamicConfig.FEATURE_APP_CONTEXT = saved[5];
            RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = saved[6];
            RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON = saved[7];
            RamblerDynamicConfig.FEATURE_ROTATION_GRACE = saved[8];
        }
    }
}
