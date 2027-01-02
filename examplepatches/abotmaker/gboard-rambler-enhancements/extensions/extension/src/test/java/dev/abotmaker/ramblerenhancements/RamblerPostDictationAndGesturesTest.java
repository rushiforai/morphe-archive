package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.os.SystemClock;
import android.text.InputType;
import android.view.MotionEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public class RamblerPostDictationAndGesturesTest {
    private Context context;
    private long nowElapsedMs;

    @Before
    public void setUp() {
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        context = RuntimeEnvironment.getApplication();
        nowElapsedMs = 10_000L;
        RamblerSpacebarTrigger.resetForTesting();
        RamblerSpacebarTrigger.setClockForTesting(() -> nowElapsedMs);
        RamblerPostDictationByok.clearForTesting();
        RamblerTextPipeline.clearForTesting();
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(null);
        RamblerEnhancementsSettings.writeSpacebarLongPressRamblerEnabled(context, true);
        RamblerEnhancementsSettings.writeSpacebarLongPressMode(
                context, RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD);
        RamblerEnhancementsSettings.writeSpacebarGesturesEnabled(context, false);
        RamblerEnhancementsSettings.writeVoiceTranslateEnabled(context, false);
        RamblerEnhancementsSettings.writeVoiceTranslateDefaultLang(context, "");
        RamblerEnhancementsSettings.writeDynamicTemplatesEnabled(context, false);
        RamblerEnhancementsSettings.writePostActionChipsEnabled(context, false);
        RamblerEnhancementsSettings.preferencesOrNull(context)
                .edit()
                .remove(RamblerEnhancementsSettings.PREF_KEY_POST_ACTION_CHIPS_MODE)
                .remove(RamblerEnhancementsSettings.PREF_KEY_POST_ACTION_CHIPS_AUTO_TIMEOUT_SEC)
                .remove(RamblerPostDictationByok.PREF_KEY_POST_ACTION_CHIPS_JSON)
                .commit();
        RamblerPostDictationByok.writeTranslationRules(context, Collections.emptyList());
        RamblerPostDictationByok.writeTemplates(context, Collections.emptyList());
        RamblerPostDictationByok.writeCustomPrompts(context, Collections.emptyList());
    }

    @After
    public void tearDown() {
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = false;
        RamblerSpacebarTrigger.resetForTesting();
        RamblerPauseResumeRuntime.resetForTesting();
        RamblerDictationHaptics.setObserverForTesting(null);
        RamblerDictationStats.clearForTesting();
        RamblerPostDictationByok.clearForTesting();
        RamblerTextPipeline.clearForTesting();
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(null);
    }

    // ---- Spacebar directional gestures ----

    @Test
    public void spacebarGesturesDefaultOnAndBackupRoundTrips() {
        RamblerEnhancementsSettings.preferencesOrNull(context)
                .edit()
                .remove(RamblerEnhancementsSettings.PREF_KEY_SPACEBAR_GESTURES_ENABLED)
                .commit();
        assertTrue(RamblerEnhancementsSettings.readSpacebarGesturesEnabled(context));
        assertTrue(RamblerEnhancementsSettings.writeSpacebarGesturesEnabled(context, false));

        String json = RamblerBackupManager.exportJson(context);
        assertTrue(json.contains("\"spacebarGesturesEnabled\": false"));

        RamblerEnhancementsSettings.writeSpacebarGesturesEnabled(context, true);
        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(context, json);
        assertTrue(res.success);
        assertFalse(RamblerEnhancementsSettings.readSpacebarGesturesEnabled(context));
    }

    @Test
    public void evaluateArmedGestureRespectsThresholdsAndDominantAxis() {
        assertEquals(
                RamblerSpacebarGestureOverlay.ARMED_NONE,
                RamblerSpacebarTrigger.evaluateArmedGesture(40f, 30f, 100f, 80f));
        assertEquals(
                RamblerSpacebarGestureOverlay.ARMED_CANCEL,
                RamblerSpacebarTrigger.evaluateArmedGesture(110f, 20f, 100f, 80f));
        assertEquals(
                RamblerSpacebarGestureOverlay.ARMED_LOCK,
                RamblerSpacebarTrigger.evaluateArmedGesture(20f, 90f, 100f, 80f));
        // Both reached: stronger normalized drag wins.
        assertEquals(
                RamblerSpacebarGestureOverlay.ARMED_LOCK,
                RamblerSpacebarTrigger.evaluateArmedGesture(105f, 120f, 100f, 80f));
    }

    @Test
    public void slideLeftCancelsViaAbortAndSlideUpLocksHandsFree() {
        FakeAgentic agentic = new FakeAgentic();
        FakeLangPicker picker = new FakeLangPicker(context);
        RamblerDynamicConfig.SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD = "getKeyData";
        RamblerDynamicConfig.SPACEBAR_LP_EVENT_ACTION_FIELD = "action";
        RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_CODE_FIELD = "code";
        RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_DATA_FIELD = "data";
        RamblerDynamicConfig.SPACEBAR_LP_EXT_GET_CONTEXT_METHOD = "getContext";
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = FakeAgentic.class.getName();
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = "isActive";
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD = "trigger";
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_ABORT_METHOD = "abortSession";
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD = "uiManager";
        RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD = "getState";

        RamblerSpacebarTrigger.onAgenticExtensionCreated(agentic);
        RamblerEnhancementsSettings.writeSpacebarGesturesEnabled(context, true);

        FrameLayout keyboard = new FrameLayout(context);
        keyboard.layout(0, 0, 1080, 600);

        // 1. Trigger spacebar start, slide left past threshold, release -> aborts (not trigger stop).
        assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(picker, new FakeEvent(-10022, "space")));
        assertEquals(1, agentic.triggerCount);
        agentic.uiManager.state = FakeUiState.LISTENING;

        long down = SystemClock.uptimeMillis();
        MotionEvent m0 = MotionEvent.obtain(down, down, MotionEvent.ACTION_MOVE, 540f, 520f, 0);
        assertFalse(RamblerSpacebarTrigger.onKeyboardTouchEvent(keyboard, m0));
        m0.recycle();

        MotionEvent mLeft = MotionEvent.obtain(down, down + 80, MotionEvent.ACTION_MOVE, 120f, 520f, 0);
        assertTrue(RamblerSpacebarTrigger.onKeyboardTouchEvent(keyboard, mLeft));
        mLeft.recycle();

        MotionEvent upLeft = MotionEvent.obtain(down, down + 120, MotionEvent.ACTION_UP, 120f, 520f, 0);
        assertTrue(RamblerSpacebarTrigger.onKeyboardTouchEvent(keyboard, upLeft));
        upLeft.recycle();
        assertEquals(1, agentic.abortCount);
        assertEquals(1, agentic.triggerCount);

        // 2. Trigger again, slide up past threshold, release -> stays hands-free (neither abort nor stop).
        agentic.uiManager.state = FakeUiState.IDLING;
        assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(picker, new FakeEvent(-10022, "space")));
        assertEquals(2, agentic.triggerCount);
        agentic.uiManager.state = FakeUiState.LISTENING;

        MotionEvent u0 = MotionEvent.obtain(down, down + 200, MotionEvent.ACTION_MOVE, 540f, 520f, 0);
        assertFalse(RamblerSpacebarTrigger.onKeyboardTouchEvent(keyboard, u0));
        u0.recycle();

        MotionEvent mUp = MotionEvent.obtain(down, down + 260, MotionEvent.ACTION_MOVE, 540f, 180f, 0);
        assertTrue(RamblerSpacebarTrigger.onKeyboardTouchEvent(keyboard, mUp));
        mUp.recycle();

        MotionEvent upLock = MotionEvent.obtain(down, down + 300, MotionEvent.ACTION_UP, 540f, 180f, 0);
        assertTrue(RamblerSpacebarTrigger.onKeyboardTouchEvent(keyboard, upLock));
        upLock.recycle();
        assertEquals(1, agentic.abortCount);
        assertEquals(2, agentic.triggerCount);
    }

    // ---- Post-dictation BYOK Voice Translation & Dynamic Templates ----

    @Test
    public void translationRuleResolutionPrefersPerAppOverDefault() {
        RamblerEnhancementsSettings.writeVoiceTranslateEnabled(context, true);
        RamblerEnhancementsSettings.writeVoiceTranslateDefaultLang(context, "Spanish");
        RamblerPostDictationByok.upsertTranslationRule(
                context,
                new RamblerPostDictationByok.TranslationRule(
                        "wa",
                        Collections.singletonList("com.whatsapp"),
                        "English",
                        RamblerPostDictationByok.STYLE_CASUAL,
                        true,
                        true));

        RamblerPostDictationByok.TranslationRule wa =
                RamblerPostDictationByok.resolveTranslationRule(context, "com.whatsapp");
        assertNotNull(wa);
        assertEquals("English", wa.targetLanguage);
        assertTrue(wa.bilingual);
        assertEquals(RamblerPostDictationByok.STYLE_CASUAL, wa.style);

        RamblerPostDictationByok.TranslationRule other =
                RamblerPostDictationByok.resolveTranslationRule(context, "com.other.app");
        assertNotNull(other);
        assertEquals("Spanish", other.targetLanguage);
        assertFalse(other.bilingual);
    }

    @Test
    public void dynamicTemplateMatchesLongestTriggerAndCombinesTranslation() {
        List<RamblerPostDictationByok.DynamicTemplate> templates = Arrays.asList(
                new RamblerPostDictationByok.DynamicTemplate(
                        "t1", "Bug", "bug report", "Summary: {{summary}}", true, true),
                new RamblerPostDictationByok.DynamicTemplate(
                        "t2", "Detailed Bug", "bug report detailed", "Detail: {{detail}}", true, true));

        RamblerPostDictationByok.MatchedTemplate matched =
                RamblerPostDictationByok.matchTemplate("Bug report detailed: app crashes on launch", templates);
        assertNotNull(matched);
        assertEquals("t2", matched.template.id);
        assertEquals("app crashes on launch", matched.spokenBody);

        RamblerEnhancementsSettings.writeVoiceTranslateEnabled(context, true);
        RamblerEnhancementsSettings.writeVoiceTranslateDefaultLang(context, "English");
        RamblerEnhancementsSettings.writeDynamicTemplatesEnabled(context, true);
        RamblerPostDictationByok.writeTemplates(context, templates);

        RamblerPostDictationByok.Task task =
                RamblerPostDictationByok.planTask(context, "bug report: login fails", "com.example");
        assertNotNull(task);
        assertEquals(RamblerPostDictationByok.Task.KIND_TEMPLATE, task.kind);
        assertTrue(task.systemPrompt.contains("English"));
        assertTrue(task.systemPrompt.contains("leave the field value blank"));
        assertTrue(task.userMessage.contains("login fails"));
    }

    @Test
    public void maybeRunAsyncReplacesTextDefersActionAndSkipsWhenCursorMoved() {
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(
                new RamblerWritingToolsByokClient.Config(
                        true,
                        RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                        "sk-test-secret",
                        RamblerWritingToolsByokClient.GROQ_BASE_URL,
                        RamblerWritingToolsByokClient.GROQ_DEFAULT_MODEL));
        RamblerEnhancementsSettings.writeVoiceTranslateEnabled(context, true);
        RamblerEnhancementsSettings.writeVoiceTranslateDefaultLang(context, "English");

        EditorInfo editor = new EditorInfo();
        editor.packageName = "com.whatsapp";
        editor.fieldId = 42;
        editor.inputType = InputType.TYPE_CLASS_TEXT;

        AtomicReference<String> beforeCursor = new AtomicReference<>("Hi, kal milte hain");
        AtomicInteger deleted = new AtomicInteger();
        AtomicReference<String> inserted = new AtomicReference<>();
        AtomicInteger actionFired = new AtomicInteger();
        AtomicReference<String> toasted = new AtomicReference<>();

        RamblerPostDictationByok.EditorBridge bridge = new RamblerPostDictationByok.EditorBridge() {
            @Override
            public String readTextBeforeCursor(Object pcn, int length) {
                return beforeCursor.get();
            }

            @Override
            public boolean replaceBeforeCursor(Object pcn, int deleteCount, String replacement) {
                deleted.set(deleteCount);
                inserted.set(replacement);
                return true;
            }

            @Override
            public void dispatchAction(Object pcn, int imeAction) {
                actionFired.set(imeAction);
            }
        };

        // 1. Success replaces exact committed span and fires deferred IME action.
        RamblerPostDictationByok.setOverridesForTesting(
                (cfg, task) -> RamblerWritingToolsByokClient.CallResult.ok("Let's meet tomorrow", 200, 100),
                bridge,
                (ctx, msg) -> toasted.set(msg),
                true);
        assertTrue(RamblerPostDictationByok.maybeRunAsync(
                context, new Object(), editor, "com.whatsapp", "kal milte hain", EditorInfo.IME_ACTION_SEND));
        assertEquals("kal milte hain".length(), deleted.get());
        assertEquals("Let's meet tomorrow", inserted.get());
        assertEquals(EditorInfo.IME_ACTION_SEND, actionFired.get());
        assertNull(toasted.get());

        // 2. Cursor moved before response -> skips overwrite and warns via toast.
        deleted.set(0);
        inserted.set(null);
        actionFired.set(0);
        beforeCursor.set("something completely different");
        assertTrue(RamblerPostDictationByok.maybeRunAsync(
                context, new Object(), editor, "com.whatsapp", "kal milte hain", EditorInfo.IME_ACTION_SEND));
        assertEquals(0, deleted.get());
        assertNull(inserted.get());
        assertEquals(0, actionFired.get());
        assertNotNull(toasted.get());

        // 3. Failure keeps original text and does not fire auto-send.
        toasted.set(null);
        beforeCursor.set("kal milte hain");
        AtomicBoolean failedCalled = new AtomicBoolean();
        RamblerPostDictationByok.setOverridesForTesting(
                (cfg, task) -> {
                    failedCalled.set(true);
                    return RamblerWritingToolsByokClient.CallResult.fail("HTTP 429", 429, 80);
                },
                bridge,
                (ctx, msg) -> toasted.set(msg),
                true);
        assertTrue(RamblerPostDictationByok.maybeRunAsync(
                context, new Object(), editor, "com.whatsapp", "kal milte hain", EditorInfo.IME_ACTION_SEND));
        assertTrue(failedCalled.get());
        assertEquals(0, deleted.get());
        assertEquals(0, actionFired.get());
        assertTrue(toasted.get().startsWith("Groq limit reached"));

        // 4. Same-field reactivation does not bump generation; trailing space mismatch still matches.
        assertEquals("hello".length(), RamblerPostDictationByok.matchTailDeleteLength("say hello", "hello"));
        assertEquals("hello ".length(), RamblerPostDictationByok.matchTailDeleteLength("say hello ", "hello"));
        assertEquals("hello".length(), RamblerPostDictationByok.matchTailDeleteLength("say hello", "hello "));
        assertEquals(0, RamblerPostDictationByok.matchTailDeleteLength("other text", "hello"));

        EditorInfo sameField = new EditorInfo();
        sameField.packageName = "com.whatsapp";
        sameField.fieldId = 42;
        sameField.inputType = InputType.TYPE_CLASS_TEXT;
        RamblerPostDictationByok.onFieldChanged(sameField);
        RamblerPostDictationByok.setOverridesForTesting(
                (cfg, task) -> {
                    // Simulate keyboard reload on same field while request is in flight.
                    RamblerPostDictationByok.onFieldChanged(sameField);
                    return RamblerWritingToolsByokClient.CallResult.ok("Updated", 200, 50);
                },
                bridge,
                (ctx, msg) -> toasted.set(msg),
                true);
        beforeCursor.set("kal milte hain");
        deleted.set(0);
        inserted.set(null);
        assertTrue(RamblerPostDictationByok.maybeRunAsync(
                context, new Object(), editor, "com.whatsapp", "kal milte hain", 0));
        assertEquals("Updated", inserted.get());

        // 5. Trailing-period strip is re-applied to the translated output when enabled.
        RamblerEnhancementsSettings.writeStripTrailingPeriod(context, true);
        RamblerPostDictationByok.setOverridesForTesting(
                (cfg, task) -> RamblerWritingToolsByokClient.CallResult.ok("Bonjour tout le monde.", 200, 40),
                bridge,
                (ctx, msg) -> toasted.set(msg),
                true);
        beforeCursor.set("hello everyone.");
        deleted.set(0);
        inserted.set(null);
        assertTrue(RamblerPostDictationByok.maybeRunAsync(
                context, new Object(), editor, "com.whatsapp", "hello everyone.", 0));
        assertEquals("Bonjour tout le monde", inserted.get());
        RamblerEnhancementsSettings.writeStripTrailingPeriod(context, false);
    }

    @Test
    public void appWritingRulesAreForwardedWithTargetLanguagePrecedence() {
        assertTrue(RamblerEnhancementsSettings.readByokApplyAppRulesEnabled(context));
        RamblerEnhancementsSettings.writeVoiceTranslateEnabled(context, true);
        RamblerEnhancementsSettings.writeVoiceTranslateDefaultLang(context, "French");

        RamblerPostDictationByok.TranslationRule rule =
                new RamblerPostDictationByok.TranslationRule(
                        "fr", Collections.emptyList(), "French", RamblerPostDictationByok.STYLE_NATURAL, false, true);
        String prompt = RamblerPostDictationByok.buildTranslateSystemPrompt(
                rule, "Use informal tu form. Keep replies concise with no emojis.");
        assertTrue(prompt.contains("Use informal tu form."));
        assertTrue(prompt.contains("NEVER override the target output language \"French\""));

        RamblerEnhancementsSettings.writeByokApplyAppRulesEnabled(context, false);
        assertNull(RamblerPostDictationByok.resolveAppStyleRules(context, "com.whatsapp"));
        RamblerEnhancementsSettings.writeByokApplyAppRulesEnabled(context, true);
    }

    @Test
    public void customPromptsRespectPriorityAndCombineWithTranslation() {
        List<RamblerPostDictationByok.CustomPrompt> prompts = Arrays.asList(
                new RamblerPostDictationByok.CustomPrompt(
                        "global", "Shorten", "Shorten slightly", "", Collections.emptyList(), true),
                new RamblerPostDictationByok.CustomPrompt(
                        "slack", "Slack bullets", "Format as Slack bullets", "", Collections.singletonList("com.slack"), true),
                new RamblerPostDictationByok.CustomPrompt(
                        "email", "Polite email", "Rewrite as polite email", "email", Collections.emptyList(), true));

        // 1. Trigger beats app-scoped always-on.
        RamblerPostDictationByok.MatchedCustomPrompt triggered =
                RamblerPostDictationByok.matchCustomPrompt("Email: tell Sarah thanks for the update", "com.slack", prompts);
        assertNotNull(triggered);
        assertEquals("email", triggered.customPrompt.id);
        assertEquals("tell Sarah thanks for the update", triggered.spokenBody);

        // 2. App-scoped always-on beats global always-on.
        RamblerPostDictationByok.MatchedCustomPrompt scoped =
                RamblerPostDictationByok.matchCustomPrompt("shipped the fix today", "com.slack", prompts);
        assertNotNull(scoped);
        assertEquals("slack", scoped.customPrompt.id);

        // 3. Global always-on fallback.
        RamblerPostDictationByok.MatchedCustomPrompt fallback =
                RamblerPostDictationByok.matchCustomPrompt("shipped the fix today", "com.other", prompts);
        assertNotNull(fallback);
        assertEquals("global", fallback.customPrompt.id);

        // 4. Combined prompt + translation produces ONE task with both instructions.
        RamblerEnhancementsSettings.writeCustomPostPromptsEnabled(context, true);
        RamblerPostDictationByok.writeCustomPrompts(context, prompts);
        RamblerEnhancementsSettings.writeVoiceTranslateEnabled(context, true);
        RamblerEnhancementsSettings.writeVoiceTranslateDefaultLang(context, "French");

        RamblerPostDictationByok.Task task =
                RamblerPostDictationByok.planTask(context, "shipped the fix today", "com.slack");
        assertNotNull(task);
        assertEquals(RamblerPostDictationByok.Task.KIND_CUSTOM_PROMPT, task.kind);
        assertTrue(task.systemPrompt.contains("Format as Slack bullets"));
        assertTrue(task.systemPrompt.contains("write the final result in French"));

        // 5. Backup round-trip includes customPrompts & toggle.
        String backup = RamblerBackupManager.exportJson(context);
        assertTrue(backup.contains("\"customPostPromptsEnabled\": true"));
        assertTrue(backup.contains("\"customPrompts\""));
        RamblerEnhancementsSettings.writeCustomPostPromptsEnabled(context, false);
        RamblerPostDictationByok.writeCustomPrompts(context, Collections.emptyList());
        assertTrue(RamblerBackupManager.importJson(context, backup).success);
        assertTrue(RamblerEnhancementsSettings.readCustomPostPromptsEnabled(context));
        assertEquals(3, RamblerPostDictationByok.readCustomPrompts(context).size());
    }

    @Test
    public void backupRoundTripsTranslationRulesAndTemplatesWithoutSecrets() {
        RamblerEnhancementsSettings.writeVoiceTranslateEnabled(context, true);
        RamblerEnhancementsSettings.writeVoiceTranslateDefaultLang(context, "French");
        RamblerEnhancementsSettings.writeDynamicTemplatesEnabled(context, true);
        RamblerPostDictationByok.upsertTranslationRule(
                context,
                new RamblerPostDictationByok.TranslationRule(
                        "tr_1", Collections.singletonList("com.whatsapp"), "English", "casual", true, true));
        RamblerPostDictationByok.writeTemplates(context, RamblerPostDictationByok.starterTemplates());

        String backup = RamblerBackupManager.exportJson(context);
        assertFalse(backup.contains("sk-test-secret"));
        assertTrue(backup.contains("\"translationRules\""));
        assertTrue(backup.contains("\"dynamicTemplates\""));

        RamblerEnhancementsSettings.writeVoiceTranslateEnabled(context, false);
        RamblerEnhancementsSettings.writeVoiceTranslateDefaultLang(context, "");
        RamblerEnhancementsSettings.writeDynamicTemplatesEnabled(context, false);
        RamblerEnhancementsSettings.writePostActionChipsEnabled(context, false);
        RamblerEnhancementsSettings.preferencesOrNull(context)
                .edit()
                .remove(RamblerEnhancementsSettings.PREF_KEY_POST_ACTION_CHIPS_MODE)
                .remove(RamblerEnhancementsSettings.PREF_KEY_POST_ACTION_CHIPS_AUTO_TIMEOUT_SEC)
                .remove(RamblerPostDictationByok.PREF_KEY_POST_ACTION_CHIPS_JSON)
                .commit();
        RamblerPostDictationByok.writeTranslationRules(context, Collections.emptyList());
        RamblerPostDictationByok.writeTemplates(context, Collections.emptyList());
        RamblerPostDictationByok.writeCustomPrompts(context, Collections.emptyList());

        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(context, backup);
        assertTrue(res.success);
        assertTrue(RamblerEnhancementsSettings.readVoiceTranslateEnabled(context));
        assertEquals("French", RamblerEnhancementsSettings.readVoiceTranslateDefaultLang(context));
        assertTrue(RamblerEnhancementsSettings.readDynamicTemplatesEnabled(context));
        assertEquals(1, RamblerPostDictationByok.readTranslationRules(context).size());
        assertEquals(3, RamblerPostDictationByok.readTemplates(context).size());
    }

    @Test
    public void onDemandActionChipsSwapCacheRevertAndGuardWork() {
        RamblerEnhancementsSettings.preferencesOrNull(context)
                .edit()
                .remove(RamblerEnhancementsSettings.PREF_KEY_POST_ACTION_CHIPS_ENABLED)
                .commit();
        assertFalse(RamblerEnhancementsSettings.readPostActionChipsEnabled(context));

        RamblerWritingToolsByokClient.setConfigOverrideForTesting(
                new RamblerWritingToolsByokClient.Config(
                        true,
                        RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                        "sk-test-secret",
                        RamblerWritingToolsByokClient.GROQ_BASE_URL,
                        RamblerWritingToolsByokClient.GROQ_DEFAULT_MODEL));
        RamblerEnhancementsSettings.writePostActionChipsEnabled(context, true);
        RamblerEnhancementsSettings.writePostActionChipsMode(
                context, RamblerEnhancementsSettings.POST_ACTION_CHIPS_MODE_AUTO);
        RamblerPostDictationByok.writeActionChips(
                context,
                Arrays.asList(
                        new RamblerPostDictationByok.ActionChip(
                                "tr_french",
                                RamblerPostDictationByok.ActionChip.KIND_TRANSLATE,
                                "French",
                                "French"),
                        new RamblerPostDictationByok.ActionChip(
                                RamblerPostDictationByok.CHIP_BUILTIN_SHORTEN,
                                RamblerPostDictationByok.ActionChip.KIND_INLINE_PROMPT,
                                "Shorten",
                                "Make this shorter.")));

        EditorInfo editor = new EditorInfo();
        editor.packageName = "com.whatsapp";
        editor.fieldId = 77;
        editor.inputType = InputType.TYPE_CLASS_TEXT;

        AtomicReference<String> buffer = new AtomicReference<>("Hi, hello everyone ");
        AtomicInteger runnerCalls = new AtomicInteger();
        AtomicReference<String> lastToast = new AtomicReference<>();
        AtomicBoolean returnUnchanged = new AtomicBoolean(false);
        List<String> userMessages = new ArrayList<>();
        RamblerPostDictationByok.EditorBridge bridge = new RamblerPostDictationByok.EditorBridge() {
            @Override
            public String readTextBeforeCursor(Object pcn, int length) {
                return buffer.get();
            }

            @Override
            public boolean replaceBeforeCursor(Object pcn, int deleteCount, String replacement) {
                String cur = buffer.get();
                if (deleteCount <= 0 || deleteCount > cur.length()) {
                    return false;
                }
                buffer.set(cur.substring(0, cur.length() - deleteCount) + replacement);
                return true;
            }

            @Override
            public void dispatchAction(Object pcn, int imeAction) {
            }
        };
        RamblerPostDictationByok.setOverridesForTesting(
                (cfg, task) -> {
                    runnerCalls.incrementAndGet();
                    userMessages.add(task.userMessage);
                    if (returnUnchanged.get()) {
                        return RamblerWritingToolsByokClient.CallResult.ok(task.userMessage, 200, 40);
                    }
                    if ("French".equals(task.label)) {
                        return RamblerWritingToolsByokClient.CallResult.ok("Bonjour tout le monde", 200, 70);
                    }
                    return RamblerWritingToolsByokClient.CallResult.ok("Hi all", 200, 60);
                },
                bridge,
                (ctx, msg) -> lastToast.set(msg),
                true);

        // 1. Skipped on password field.
        EditorInfo pw = new EditorInfo();
        pw.packageName = "com.whatsapp";
        pw.fieldId = 78;
        pw.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        assertFalse(RamblerPostDictationByok.maybeRunAsync(
                context, new Object(), pw, "com.whatsapp", "hello everyone", 0));
        assertFalse(RamblerPostDictationByok.hasActiveActionBar());

        // 2. Skipped when deferredImeAction != 0.
        assertFalse(RamblerPostDictationByok.maybeRunAsync(
                context, new Object(), editor, "com.whatsapp", "hello everyone", EditorInfo.IME_ACTION_SEND));
        assertFalse(RamblerPostDictationByok.hasActiveActionBar());

        // 3. Enabled with no auto-rule: returns false, arms bar without pending undo.
        assertFalse(RamblerPostDictationByok.maybeRunAsync(
                context, new Object(), editor, "com.whatsapp", "hello everyone", 0));
        assertTrue(RamblerPostDictationByok.hasActiveActionBar());
        assertFalse(RamblerPostDictationByok.hasPendingUndo());
        assertEquals(0, runnerCalls.get());

        // 4. Trigger French -> 1 runner call on whole text box, replaces whole buffer, arms undo.
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, "tr_french"));
        assertEquals(1, runnerCalls.get());
        assertEquals("Hi, hello everyone", userMessages.get(0));
        assertEquals("Bonjour tout le monde", buffer.get());
        assertNull("The new text speaks for itself", lastToast.get());
        assertTrue(RamblerPostDictationByok.hasPendingUndo());

        // 5. Revert to Original -> 0 calls, restores exact original including trailing space.
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, null));
        assertEquals(1, runnerCalls.get());
        assertEquals("Hi, hello everyone ", buffer.get());
        assertNull("The new text speaks for itself", lastToast.get());

        // 6. Re-trigger French -> 0 calls (cache hit).
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, "tr_french"));
        assertEquals(1, runnerCalls.get());
        assertEquals("Bonjour tout le monde", buffer.get());
        assertNull("The new text speaks for itself", lastToast.get());

        // 7. Trigger Shorten -> transforms original whole box (NOT French).
        assertTrue(RamblerPostDictationByok.triggerActionChip(
                context, RamblerPostDictationByok.CHIP_BUILTIN_SHORTEN));
        assertEquals(2, runnerCalls.get());
        assertEquals("Hi, hello everyone", userMessages.get(1));
        assertEquals("Hi all", buffer.get());
        assertNull("The new text speaks for itself", lastToast.get());

        // 8. Revert restores exact original again.
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, null));
        assertEquals("Hi, hello everyone ", buffer.get());
        assertNull("The new text speaks for itself", lastToast.get());

        // 9. Re-apply Shorten, then manual edit -> refuses overwrite and clears session.
        assertTrue(RamblerPostDictationByok.triggerActionChip(
                context, RamblerPostDictationByok.CHIP_BUILTIN_SHORTEN));
        assertEquals(2, runnerCalls.get());
        assertEquals("Hi all", buffer.get());
        assertNull("The new text speaks for itself", lastToast.get());
        buffer.set("Hi all folks");
        assertFalse(RamblerPostDictationByok.triggerActionChip(context, "tr_french"));
        assertEquals("Hi all folks", buffer.get());
        assertFalse(RamblerPostDictationByok.hasActiveActionBar());
        assertEquals("Not changed, because you edited the text or moved the cursor.", lastToast.get());

        // 10. Unchanged output shows "No changes needed".
        buffer.set("hello everyone");
        returnUnchanged.set(true);
        assertFalse(RamblerPostDictationByok.maybeRunAsync(
                context, new Object(), editor, "com.whatsapp", "hello everyone", 0));
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, "tr_french"));
        assertEquals("No changes needed", lastToast.get());

        // 11. onNewDictationStarted() clears active session.
        assertTrue(RamblerPostDictationByok.hasActiveActionBar());
        RamblerPostDictationByok.onNewDictationStarted();
        assertFalse(RamblerPostDictationByok.hasActiveActionBar());
    }

    @Test
    public void defaultToolbarOnlyModeTimeoutSettingAndBackupRoundTripWork() {
        RamblerEnhancementsSettings.preferencesOrNull(context)
                .edit()
                .remove(RamblerEnhancementsSettings.PREF_KEY_POST_ACTION_CHIPS_ENABLED)
                .remove(RamblerEnhancementsSettings.PREF_KEY_POST_ACTION_CHIPS_MODE)
                .remove(RamblerEnhancementsSettings.PREF_KEY_POST_ACTION_CHIPS_AUTO_TIMEOUT_SEC)
                .commit();

        assertEquals(
                RamblerEnhancementsSettings.POST_ACTION_CHIPS_MODE_TOOLBAR,
                RamblerEnhancementsSettings.readPostActionChipsMode(context));
        assertEquals(7, RamblerEnhancementsSettings.readPostActionChipsAutoTimeoutSeconds(context));
        assertEquals(7000L, RamblerEnhancementsSettings.readPostActionChipsAutoTimeoutMs(context));
        assertEquals(7, RamblerEnhancementsSettings.normalizePostActionChipsAutoTimeoutSeconds(0));
        assertEquals(3, RamblerEnhancementsSettings.normalizePostActionChipsAutoTimeoutSeconds(1));
        assertEquals(60, RamblerEnhancementsSettings.normalizePostActionChipsAutoTimeoutSeconds(120));

        RamblerWritingToolsByokClient.setConfigOverrideForTesting(
                new RamblerWritingToolsByokClient.Config(
                        true,
                        RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                        "sk-test-secret",
                        RamblerWritingToolsByokClient.GROQ_BASE_URL,
                        RamblerWritingToolsByokClient.GROQ_DEFAULT_MODEL));
        RamblerEnhancementsSettings.writePostActionChipsEnabled(context, true);
        assertFalse(RamblerEnhancementsSettings.isPostActionChipsAutoAfterDictation(context));

        EditorInfo editor = new EditorInfo();
        editor.packageName = "com.whatsapp";
        editor.fieldId = 101;
        editor.inputType = InputType.TYPE_CLASS_TEXT;
        RamblerPostDictationByok.setOverridesForTesting(
                (cfg, task) -> RamblerWritingToolsByokClient.CallResult.ok("Hello world", 200, 40),
                new RamblerPostDictationByok.EditorBridge() {
                    @Override
                    public String readTextBeforeCursor(Object pcn, int length) {
                        return "namaste duniya";
                    }

                    @Override
                    public boolean replaceBeforeCursor(Object pcn, int deleteCount, String replacement) {
                        return true;
                    }

                    @Override
                    public void dispatchAction(Object pcn, int imeAction) {
                    }
                },
                (ctx, msg) -> {
                },
                true);

        // Toolbar-only default does NOT auto-pop chips after dictation.
        assertFalse(RamblerPostDictationByok.maybeRunAsync(
                context, new Object(), editor, "com.whatsapp", "namaste duniya", 0));
        assertFalse(RamblerPostDictationByok.hasActiveActionBar());

        // Auto-translate still arms Original undo even while mode is toolbar-only.
        RamblerEnhancementsSettings.writeVoiceTranslateEnabled(context, true);
        RamblerEnhancementsSettings.writeVoiceTranslateDefaultLang(context, "English");
        assertTrue(RamblerPostDictationByok.maybeRunAsync(
                context, new Object(), editor, "com.whatsapp", "namaste duniya", 0));
        assertTrue(RamblerPostDictationByok.hasPendingUndo());

        // Backup round-trips mode & custom Auto timeout seconds.
        RamblerEnhancementsSettings.writePostActionChipsMode(
                context, RamblerEnhancementsSettings.POST_ACTION_CHIPS_MODE_AUTO);
        RamblerEnhancementsSettings.writePostActionChipsAutoTimeoutSeconds(context, 15);
        String backup = RamblerBackupManager.exportJson(context);
        assertTrue(backup.contains("\"postActionChipsMode\": \"auto\""));
        assertTrue(backup.contains("\"postActionChipsAutoTimeoutSeconds\": 15"));

        RamblerEnhancementsSettings.writePostActionChipsMode(
                context, RamblerEnhancementsSettings.POST_ACTION_CHIPS_MODE_TOOLBAR);
        RamblerEnhancementsSettings.writePostActionChipsAutoTimeoutSeconds(context, 5);
        assertTrue(RamblerBackupManager.importJson(context, backup).success);
        assertEquals(
                RamblerEnhancementsSettings.POST_ACTION_CHIPS_MODE_AUTO,
                RamblerEnhancementsSettings.readPostActionChipsMode(context));
        assertEquals(15, RamblerEnhancementsSettings.readPostActionChipsAutoTimeoutSeconds(context));
    }

    @Test
    public void toolbarToggleWorksOnTypedSelectedLiveEditsAndDismissesWhenEmpty() {
        RamblerWritingToolsByokClient.Config readyCfg = new RamblerWritingToolsByokClient.Config(
                true,
                RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                "sk-test-secret",
                RamblerWritingToolsByokClient.GROQ_BASE_URL,
                RamblerWritingToolsByokClient.GROQ_DEFAULT_MODEL);
        RamblerEnhancementsSettings.writePostActionChipsEnabled(context, true);
        RamblerEnhancementsSettings.writePostActionChipsMode(
                context, RamblerEnhancementsSettings.POST_ACTION_CHIPS_MODE_TOOLBAR);
        RamblerPostDictationByok.writeActionChips(
                context,
                Arrays.asList(
                        new RamblerPostDictationByok.ActionChip(
                                "tr_french",
                                RamblerPostDictationByok.ActionChip.KIND_TRANSLATE,
                                "French",
                                "French"),
                        new RamblerPostDictationByok.ActionChip(
                                RamblerPostDictationByok.CHIP_BUILTIN_SHORTEN,
                                RamblerPostDictationByok.ActionChip.KIND_INLINE_PROMPT,
                                "Shorten",
                                "Make this shorter.")));

        EditorInfo editor = new EditorInfo();
        editor.packageName = "com.whatsapp";
        editor.fieldId = 202;
        editor.inputType = InputType.TYPE_CLASS_TEXT;

        AtomicReference<String> before = new AtomicReference<>("Hello team");
        AtomicReference<String> after = new AtomicReference<>("");
        AtomicReference<String> selected = new AtomicReference<>("");
        AtomicReference<String> lastToast = new AtomicReference<>();
        List<String> sent = new ArrayList<>();
        Object fakeEditor = new Object();

        RamblerPostDictationByok.EditorBridge bridge = new RamblerPostDictationByok.EditorBridge() {
            @Override
            public String readSelectedText(Object pcn) {
                return selected.get();
            }

            @Override
            public boolean replaceSelection(Object pcn, String replacement) {
                String sel = selected.get();
                if (sel == null || sel.isEmpty()) {
                    return false;
                }
                before.set(before.get() + replacement);
                selected.set("");
                return true;
            }

            @Override
            public String readTextBeforeCursor(Object pcn, int length) {
                return before.get();
            }

            @Override
            public boolean replaceBeforeCursor(Object pcn, int deleteCount, String replacement) {
                String b = before.get();
                if (deleteCount <= 0 || deleteCount > b.length()) {
                    return false;
                }
                before.set(b.substring(0, b.length() - deleteCount) + replacement);
                return true;
            }

            @Override
            public RamblerPostDictationByok.FullSurrounding readFullSurrounding(Object pcn, int maxLength) {
                return new RamblerPostDictationByok.FullSurrounding(before.get(), after.get());
            }

            @Override
            public boolean replaceSurrounding(
                    Object pcn, int deleteBefore, int deleteAfter, String replacement) {
                String b = before.get();
                String a = after.get();
                if (deleteBefore < 0 || deleteBefore > b.length()
                        || deleteAfter < 0 || deleteAfter > a.length()) {
                    return false;
                }
                before.set(b.substring(0, b.length() - deleteBefore) + replacement);
                after.set(a.substring(deleteAfter));
                return true;
            }

            @Override
            public void dispatchAction(Object pcn, int imeAction) {
            }
        };

        RamblerPostDictationByok.setOverridesForTesting(
                (cfg, task) -> {
                    sent.add(task.userMessage);
                    if ("French".equals(task.label)) {
                        return RamblerWritingToolsByokClient.CallResult.ok(
                                "Bonjour [" + task.userMessage + "]", 200, 40);
                    }
                    return RamblerWritingToolsByokClient.CallResult.ok(
                            "Short [" + task.userMessage + "]", 200, 35);
                },
                bridge,
                (ctx, msg) -> lastToast.set(msg),
                true);
        RamblerPostDictationByok.setToolbarOverridesForTesting(fakeEditor, editor);

        // 1. Guards: unconfigured BYOK, password field, empty box, too long.
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(
                new RamblerWritingToolsByokClient.Config(
                        false, RamblerWritingToolsByokClient.PROVIDER_OPENAI, "", "", ""));
        assertFalse(RamblerPostDictationByok.toggleFromToolbar(context));
        assertEquals("Set up an AI service in Rambler settings first.", lastToast.get());

        RamblerWritingToolsByokClient.setConfigOverrideForTesting(readyCfg);
        EditorInfo pw = new EditorInfo();
        pw.packageName = "com.whatsapp";
        pw.fieldId = 203;
        pw.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        RamblerPostDictationByok.setToolbarOverridesForTesting(fakeEditor, pw);
        assertFalse(RamblerPostDictationByok.toggleFromToolbar(context));
        assertEquals("Quick actions are disabled in password fields.", lastToast.get());

        RamblerPostDictationByok.setToolbarOverridesForTesting(fakeEditor, editor);
        before.set("   ");
        assertFalse(RamblerPostDictationByok.toggleFromToolbar(context));
        assertEquals("Type or select some text first.", lastToast.get());

        before.set("x".repeat(2600));
        assertFalse(RamblerPostDictationByok.toggleFromToolbar(context));
        assertEquals("Text is too long (select up to 2,500 characters).", lastToast.get());

        // 2. Typed text whole-box transform + Original revert.
        before.set("Hello team");
        assertTrue(RamblerPostDictationByok.toggleFromToolbar(context));
        assertTrue(RamblerPostDictationByok.hasActiveActionBar());
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, "tr_french"));
        assertEquals("Bonjour [Hello team]", before.get());
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, null));
        assertEquals("Hello team", before.get());

        // 3. Live edit while sticky bar stays open -> next chip tap reads fresh text.
        before.set("Hello team tomorrow");
        assertTrue(RamblerPostDictationByok.triggerActionChip(
                context, RamblerPostDictationByok.CHIP_BUILTIN_SHORTEN));
        assertEquals("Hello team tomorrow", sent.get(sent.size() - 1));
        assertEquals("Short [Hello team tomorrow]", before.get());

        // 4. Text box cleared (simulates Send) -> sticky check auto-dismisses.
        before.set("");
        assertTrue(RamblerPostDictationByok.checkStickySessionEmptyForTesting());
        assertFalse(RamblerPostDictationByok.hasActiveActionBar());

        // 5. Highlighted selection replaces only selection, reverts cleanly, then second tap toggles OFF.
        before.set("Keep ");
        selected.set("this part");
        after.set(" untouched.");
        assertTrue(RamblerPostDictationByok.toggleFromToolbar(context));
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, "tr_french"));
        assertEquals("Keep Bonjour [this part]", before.get());
        assertEquals(" untouched.", after.get());
        assertTrue(RamblerPostDictationByok.triggerActionChip(
                context, RamblerPostDictationByok.CHIP_BUILTIN_SHORTEN));
        assertEquals("this part", sent.get(sent.size() - 1));
        assertEquals("Keep Short [this part]", before.get());
        assertEquals(" untouched.", after.get());
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, null));
        assertEquals("Keep this part", before.get());
        assertEquals(" untouched.", after.get());

        assertTrue(RamblerPostDictationByok.toggleFromToolbar(context));
        assertFalse(RamblerPostDictationByok.hasActiveActionBar());
    }

    @Test
    public void stickyToolbarReapplyingSameChipAfterTypingPreservesBothSentences() {
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(
                new RamblerWritingToolsByokClient.Config(
                        true,
                        RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                        "sk-test-secret",
                        RamblerWritingToolsByokClient.GROQ_BASE_URL,
                        RamblerWritingToolsByokClient.GROQ_DEFAULT_MODEL));
        RamblerEnhancementsSettings.writePostActionChipsEnabled(context, true);
        RamblerEnhancementsSettings.writePostActionChipsMode(
                context, RamblerEnhancementsSettings.POST_ACTION_CHIPS_MODE_TOOLBAR);
        RamblerPostDictationByok.writeActionChips(
                context,
                Collections.singletonList(
                        new RamblerPostDictationByok.ActionChip(
                                "tr_french",
                                RamblerPostDictationByok.ActionChip.KIND_TRANSLATE,
                                "French",
                                "French")));

        EditorInfo editor = new EditorInfo();
        editor.packageName = "com.whatsapp";
        editor.fieldId = 210;
        editor.inputType = InputType.TYPE_CLASS_TEXT;

        AtomicReference<String> before = new AtomicReference<>("Hello");
        AtomicReference<String> after = new AtomicReference<>("");
        List<String> sent = new ArrayList<>();
        Object fakeEditor = new Object();

        RamblerPostDictationByok.EditorBridge bridge = new RamblerPostDictationByok.EditorBridge() {
            @Override
            public String readTextBeforeCursor(Object pcn, int length) {
                return before.get();
            }

            @Override
            public boolean replaceBeforeCursor(Object pcn, int deleteCount, String replacement) {
                return replaceSurrounding(pcn, deleteCount, 0, replacement);
            }

            @Override
            public RamblerPostDictationByok.FullSurrounding readFullSurrounding(Object pcn, int maxLength) {
                return new RamblerPostDictationByok.FullSurrounding(before.get(), after.get());
            }

            @Override
            public boolean replaceSurrounding(
                    Object pcn, int deleteBefore, int deleteAfter, String replacement) {
                String b = before.get();
                String a = after.get();
                if (deleteBefore < 0 || deleteBefore > b.length()
                        || deleteAfter < 0 || deleteAfter > a.length()) {
                    return false;
                }
                before.set(b.substring(0, b.length() - deleteBefore) + replacement);
                after.set(a.substring(deleteAfter));
                return true;
            }

            @Override
            public void dispatchAction(Object pcn, int imeAction) {
            }
        };

        RamblerPostDictationByok.setOverridesForTesting(
                (cfg, task) -> {
                    sent.add(task.userMessage);
                    return RamblerWritingToolsByokClient.CallResult.ok(
                            "Bonjour [" + task.userMessage + "]", 200, 30);
                },
                bridge,
                (ctx, msg) -> {
                },
                true);
        RamblerPostDictationByok.setToolbarOverridesForTesting(fakeEditor, editor);

        assertTrue(RamblerPostDictationByok.toggleFromToolbar(context));
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, "tr_french"));
        assertEquals("Bonjour [Hello]", before.get());
        assertEquals("tr_french", RamblerPostDictationByok.activeChipIdForTesting());

        // Type another English sentence and immediately re-tap French without waiting for poll.
        before.set("Bonjour [Hello]. How are you?");
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, "tr_french"));
        assertEquals("Bonjour [Hello]. How are you?", sent.get(1));
        assertEquals("Bonjour [Bonjour [Hello]. How are you?]", before.get());

        // Original restores both sentences intact.
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, null));
        assertEquals("Bonjour [Hello]. How are you?", before.get());

        // Re-apply French (cache hit -> active), append a third sentence, and trigger sticky check.
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, "tr_french"));
        assertEquals("tr_french", RamblerPostDictationByok.activeChipIdForTesting());
        before.set("Bonjour [Bonjour [Hello]. How are you?] Third sentence.");
        assertFalse(RamblerPostDictationByok.checkStickySessionEmptyForTesting());
        assertTrue(RamblerPostDictationByok.hasActiveActionBar());
        assertEquals(null, RamblerPostDictationByok.activeChipIdForTesting());
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, "tr_french"));
        assertEquals(
                "Bonjour [Bonjour [Hello]. How are you?] Third sentence.",
                sent.get(2));

        // Empty box must close the sticky bar (never false-match 0 == 0).
        before.set("");
        assertTrue(RamblerPostDictationByok.checkStickySessionEmptyForTesting());
        assertFalse(RamblerPostDictationByok.hasActiveActionBar());

        // Non-bilingual translate prompt guides mixed-language preservation.
        RamblerPostDictationByok.TranslationRule rule = new RamblerPostDictationByok.TranslationRule(
                "r1",
                Collections.emptyList(),
                "French",
                RamblerPostDictationByok.STYLE_NATURAL,
                false,
                true);
        String prompt = RamblerPostDictationByok.buildTranslateSystemPrompt(rule);
        assertTrue(prompt.contains("already in French and other parts are in another language"));
        assertTrue(prompt.contains("keep the French parts and translate the rest"));
    }

    @Test
    public void reflectiveEditorBridgeFinishesComposingAndFallsBackViaExtractedText() {
        RamblerPostDictationByok.EditorBridge bridge =
                RamblerPostDictationByok.defaultEditorBridgeForTesting();

        class RecordingInputConnection extends android.view.inputmethod.InputConnectionWrapper {
            final List<String> calls = new ArrayList<>();
            boolean deleteResult = true;
            android.view.inputmethod.ExtractedText extractedToReturn;
            boolean setSelectionResult = true;

            RecordingInputConnection() {
                super(null, false);
            }

            @Override
            public boolean beginBatchEdit() {
                calls.add("beginBatchEdit");
                return true;
            }

            @Override
            public boolean endBatchEdit() {
                calls.add("endBatchEdit");
                return true;
            }

            @Override
            public boolean finishComposingText() {
                calls.add("finishComposingText");
                return true;
            }

            @Override
            public boolean deleteSurroundingText(int beforeLength, int afterLength) {
                calls.add("deleteSurroundingText:" + beforeLength + ":" + afterLength);
                return deleteResult;
            }

            @Override
            public android.view.inputmethod.ExtractedText getExtractedText(
                    android.view.inputmethod.ExtractedTextRequest request, int flags) {
                calls.add("getExtractedText");
                return extractedToReturn;
            }

            @Override
            public boolean setSelection(int start, int end) {
                calls.add("setSelection:" + start + ":" + end);
                return setSelectionResult;
            }

            @Override
            public boolean commitText(CharSequence text, int newCursorPosition) {
                calls.add("commitText:" + text);
                return true;
            }
        }

        // Case A: finishComposingText runs before deleteSurroundingText and commitText.
        RecordingInputConnection icA = new RecordingInputConnection();
        assertTrue(bridge.replaceSurrounding(icA, 5, 2, "Bonjour"));
        assertEquals(
                Arrays.asList(
                        "beginBatchEdit",
                        "finishComposingText",
                        "deleteSurroundingText:5:2",
                        "commitText:Bonjour",
                        "endBatchEdit"),
                icA.calls);

        // Case B: deleteSurroundingText fails, ExtractedText exact-length fallback succeeds.
        RecordingInputConnection icB = new RecordingInputConnection();
        icB.deleteResult = false;
        android.view.inputmethod.ExtractedText et = new android.view.inputmethod.ExtractedText();
        et.text = "abcdefg";
        icB.extractedToReturn = et;
        assertTrue(bridge.replaceSurrounding(icB, 5, 2, "Bonjour"));
        assertEquals(
                Arrays.asList(
                        "beginBatchEdit",
                        "finishComposingText",
                        "deleteSurroundingText:5:2",
                        "getExtractedText",
                        "setSelection:0:7",
                        "commitText:Bonjour",
                        "endBatchEdit"),
                icB.calls);

        // Case C: deleteSurroundingText fails and ExtractedText is null -> returns false, no commitText.
        RecordingInputConnection icC = new RecordingInputConnection();
        icC.deleteResult = false;
        icC.extractedToReturn = null;
        assertFalse(bridge.replaceSurrounding(icC, 5, 2, "Bonjour"));
        assertFalse(icC.calls.contains("commitText:Bonjour"));

        // Case D: deleteSurroundingText fails and ExtractedText length mismatches -> returns false, no commitText.
        RecordingInputConnection icD = new RecordingInputConnection();
        icD.deleteResult = false;
        android.view.inputmethod.ExtractedText wrongEt = new android.view.inputmethod.ExtractedText();
        wrongEt.text = "abc";
        icD.extractedToReturn = wrongEt;
        assertFalse(bridge.replaceSurrounding(icD, 5, 2, "Bonjour"));
        assertFalse(icD.calls.contains("commitText:Bonjour"));
    }

    @Test
    public void appliedActionChipReleasesHighlightBackToIdleColor() {
        android.app.Activity activity = org.robolectric.Robolectric
                .buildActivity(android.app.Activity.class).setup().get();
        String prevBgMethod = RamblerDynamicConfig.STYLED_INFLATER_BG_COLOR_METHOD;
        String prevFgMethod = RamblerDynamicConfig.STYLED_INFLATER_FG_COLOR_METHOD;
        RamblerWidgetThemeHelper.clearForTesting();

        try {
            RamblerDynamicConfig.STYLED_INFLATER_BG_COLOR_METHOD = "bg";
            RamblerDynamicConfig.STYLED_INFLATER_FG_COLOR_METHOD = "fg";

            RamblerEnhancementsTest.FakeStyledLayoutInflater inflater =
                    new RamblerEnhancementsTest.FakeStyledLayoutInflater();
            inflater.fgColors.put(".icon.for-header-icon", 0xFFE3E3E3);
            inflater.bgColors.put(".keyboard-header-area", 0xFF121212);
            inflater.bgColors.put(".bg-chip-item-suggestion", 0xFF2B2C2F);
            inflater.bgColors.put(".bg-chip-item-suggestion:selected", 0xFFD2E3FC);
            inflater.fgColors.put(".chip-item-suggestion-text:selected", 0xFF181B22);

            Context themedContext = new android.content.ContextWrapper(activity) {
                @Override
                public Object getSystemService(String name) {
                    if (Context.LAYOUT_INFLATER_SERVICE.equals(name)) {
                        return inflater;
                    }
                    return super.getSystemService(name);
                }
            };

            android.widget.LinearLayout holder = new android.widget.LinearLayout(themedContext);
            holder.setOrientation(android.widget.LinearLayout.VERTICAL);
            FrameLayout header = new FrameLayout(themedContext);
            holder.addView(header, new android.widget.LinearLayout.LayoutParams(400, 50));
            FrameLayout body = new FrameLayout(themedContext);
            holder.addView(body, new android.widget.LinearLayout.LayoutParams(400, 300));
            activity.setContentView(holder);
            int exact = android.view.View.MeasureSpec.EXACTLY;
            holder.measure(android.view.View.MeasureSpec.makeMeasureSpec(400, exact),
                    android.view.View.MeasureSpec.makeMeasureSpec(350, exact));
            holder.layout(0, 0, 400, 350);

            RamblerPostDictationUndoChip.rememberKeyboardView(header);
            RamblerPostDictationUndoChip.showActionBar(
                    themedContext,
                    Collections.singletonList(
                            new RamblerPostDictationUndoChip.ChipItem("cp_genz", "genz")),
                    "cp_genz",
                    null,
                    true,
                    null,
                    id -> {
                    },
                    null,
                    false);
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();

            android.widget.LinearLayout wrapper = (android.widget.LinearLayout) holder.getChildAt(0);
            android.widget.LinearLayout capsule =
                    wrapper.findViewWithTag("rambler_post_ai_undo_capsule");
            android.widget.HorizontalScrollView scroll =
                    (android.widget.HorizontalScrollView) capsule.getChildAt(1);
            android.widget.LinearLayout row = (android.widget.LinearLayout) scroll.getChildAt(0);
            android.widget.TextView genzBtn = (android.widget.TextView) row.getChildAt(1);

            assertEquals(0xFFD2E3FC, rippleFillColor(genzBtn));
            assertEquals(0xFF181B22, genzBtn.getCurrentTextColor());
            assertTrue(RamblerPostDictationUndoChip.isAppliedHighlightPendingForTesting());

            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
                    .idleFor(java.time.Duration.ofMillis(
                            RamblerPostDictationUndoChip.APPLIED_HIGHLIGHT_MS));
            assertEquals(0xFF2B2C2F, rippleFillColor(genzBtn));
            assertEquals(0xFFE3E3E3, genzBtn.getCurrentTextColor());
            assertFalse(RamblerPostDictationUndoChip.isAppliedHighlightPendingForTesting());
        } finally {
            RamblerPostDictationUndoChip.clearForTesting();
            RamblerWidgetThemeHelper.clearForTesting();
            RamblerDynamicConfig.STYLED_INFLATER_BG_COLOR_METHOD = prevBgMethod;
            RamblerDynamicConfig.STYLED_INFLATER_FG_COLOR_METHOD = prevFgMethod;
        }
    }

    /** The problem report must not repeat box text, the typed prompt or an API's error text. */
    @Test
    public void customPromptRunsLeaveNoUserTextInTheProblemReport() {
        String marker = "Zebrafish";
        RamblerLog.clear(context);
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(
                new RamblerWritingToolsByokClient.Config(
                        true,
                        RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                        "sk-test-secret",
                        RamblerWritingToolsByokClient.GROQ_BASE_URL,
                        RamblerWritingToolsByokClient.GROQ_DEFAULT_MODEL));
        RamblerEnhancementsSettings.writePostActionChipsEnabled(context, true);

        EditorInfo editor = new EditorInfo();
        editor.packageName = "com.whatsapp";
        editor.fieldId = 311;
        editor.inputType = InputType.TYPE_CLASS_TEXT;
        AtomicReference<String> box = new AtomicReference<>(marker + " box text");
        AtomicReference<Boolean> succeed = new AtomicReference<>(true);

        RamblerPostDictationByok.EditorBridge bridge = new RamblerPostDictationByok.EditorBridge() {
            @Override
            public String readTextBeforeCursor(Object pcn, int length) {
                return box.get();
            }

            @Override
            public boolean replaceBeforeCursor(Object pcn, int deleteCount, String replacement) {
                return replaceSurrounding(pcn, deleteCount, 0, replacement);
            }

            @Override
            public RamblerPostDictationByok.FullSurrounding readFullSurrounding(
                    Object pcn, int maxLength) {
                return new RamblerPostDictationByok.FullSurrounding(box.get(), "");
            }

            @Override
            public boolean replaceSurrounding(
                    Object pcn, int deleteBefore, int deleteAfter, String replacement) {
                box.set(replacement);
                return true;
            }

            @Override
            public void dispatchAction(Object pcn, int imeAction) {
            }
        };
        RamblerPostDictationByok.setOverridesForTesting(
                (cfg, task) -> succeed.get()
                        ? RamblerWritingToolsByokClient.CallResult.ok(marker + " reply", 200, 30)
                        : RamblerWritingToolsByokClient.CallResult.fail(
                                "HTTP 400: cannot process " + marker, 400, 30),
                bridge,
                (ctx, msg) -> {
                },
                true);
        RamblerPostDictationByok.setToolbarOverridesForTesting(new Object(), editor);

        assertTrue(RamblerPostDictationByok.toggleFromToolbar(context));
        assertTrue(RamblerPostDictationByok.openCustomPromptInput(context));
        assertTrue(RamblerPostDictationByok.triggerCustomPrompt(context, marker + " prompt"));
        succeed.set(false);
        RamblerPostDictationByok.triggerCustomPrompt(context, marker + " second prompt");

        String report = RamblerDebugReport.build(context);
        assertTrue(report, report.contains("chip ok"));
        assertTrue(report, report.contains("err=HTTP 400"));
        assertFalse(report, report.contains(marker));
    }

    @Test
    public void inlineCustomPromptTransformsCurrentTextChainsWithChipsAndGuardsDictation() {
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(
                new RamblerWritingToolsByokClient.Config(
                        true,
                        RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                        "sk-test-secret",
                        RamblerWritingToolsByokClient.GROQ_BASE_URL,
                        RamblerWritingToolsByokClient.GROQ_DEFAULT_MODEL));
        RamblerEnhancementsSettings.writePostActionChipsEnabled(context, true);
        RamblerEnhancementsSettings.writePostActionChipsMode(
                context, RamblerEnhancementsSettings.POST_ACTION_CHIPS_MODE_TOOLBAR);
        RamblerPostDictationByok.writeActionChips(
                context,
                Collections.singletonList(
                        new RamblerPostDictationByok.ActionChip(
                                "tr_french",
                                RamblerPostDictationByok.ActionChip.KIND_TRANSLATE,
                                "French",
                                "French")));

        EditorInfo editor = new EditorInfo();
        editor.packageName = "com.whatsapp";
        editor.fieldId = 310;
        editor.inputType = InputType.TYPE_CLASS_TEXT;

        AtomicReference<String> before = new AtomicReference<>("Hello team");
        AtomicReference<String> after = new AtomicReference<>("");
        List<String> sentUsers = new ArrayList<>();
        List<String> sentSystems = new ArrayList<>();
        Object fakeEditor = new Object();

        RamblerPostDictationByok.EditorBridge bridge = new RamblerPostDictationByok.EditorBridge() {
            @Override
            public String readTextBeforeCursor(Object pcn, int length) {
                return before.get();
            }

            @Override
            public boolean replaceBeforeCursor(Object pcn, int deleteCount, String replacement) {
                return replaceSurrounding(pcn, deleteCount, 0, replacement);
            }

            @Override
            public RamblerPostDictationByok.FullSurrounding readFullSurrounding(Object pcn, int maxLength) {
                return new RamblerPostDictationByok.FullSurrounding(before.get(), after.get());
            }

            @Override
            public boolean replaceSurrounding(
                    Object pcn, int deleteBefore, int deleteAfter, String replacement) {
                String b = before.get();
                String a = after.get();
                if (deleteBefore < 0 || deleteBefore > b.length()
                        || deleteAfter < 0 || deleteAfter > a.length()) {
                    return false;
                }
                before.set(b.substring(0, b.length() - deleteBefore) + replacement);
                after.set(a.substring(deleteAfter));
                return true;
            }

            @Override
            public void dispatchAction(Object pcn, int imeAction) {
            }
        };

        RamblerPostDictationByok.setOverridesForTesting(
                (cfg, task) -> {
                    sentUsers.add(task.userMessage);
                    sentSystems.add(task.systemPrompt);
                    return RamblerWritingToolsByokClient.CallResult.ok(
                            "[" + task.label + ":" + task.userMessage + "]", 200, 30);
                },
                bridge,
                (ctx, msg) -> {
                },
                true);
        RamblerPostDictationByok.setToolbarOverridesForTesting(fakeEditor, editor);

        assertTrue(RamblerPostDictationByok.toggleFromToolbar(context));
        assertTrue(RamblerPostDictationByok.openCustomPromptInput(context));

        // Internal EditTextOnKeyboard activation fired by Gboard's setInputConnectionProvider must
        // NOT dismiss the prompt box or clobber activeEditorInfo.
        EditorInfo internalEditor = new EditorInfo();
        internalEditor.packageName = "dev.jason.com.google.android.inputmethod.latin";
        internalEditor.fieldId = 999;
        internalEditor.inputType = InputType.TYPE_CLASS_TEXT;
        RamblerTextPipeline.onExtensionActivate(null, internalEditor);
        assertTrue(RamblerPostDictationByok.hasActiveActionBar());
        assertTrue(RamblerPostDictationByok.isCustomPromptInputActive());
        assertEquals("com.whatsapp", RamblerTextPipeline.activeEditorInfoOrNull().packageName);

        // Voice dictation invoked to speak the prompt must NOT dismiss or run BYOK on the prompt.
        RamblerPostDictationByok.onNewDictationStarted();
        assertTrue(RamblerPostDictationByok.hasActiveActionBar());
        assertFalse(RamblerPostDictationByok.maybeRunAsync(
                context, fakeEditor, editor, "com.whatsapp", "make it formal", 0));
        assertTrue(sentUsers.isEmpty());

        // First custom prompt transforms current box text.
        assertTrue(RamblerPostDictationByok.triggerCustomPrompt(context, "make it formal"));
        assertEquals("Hello team", sentUsers.get(0));
        assertTrue(sentSystems.get(0).contains("make it formal"));
        assertEquals("[Custom:Hello team]", before.get());
        assertEquals(
                RamblerPostDictationByok.CUSTOM_PROMPT_CHIP_ID,
                RamblerPostDictationByok.activeChipIdForTesting());

        // Second custom prompt chains against the updated text, while Original still reverts to initial text.
        assertTrue(RamblerPostDictationByok.triggerCustomPrompt(context, "shorten to 2 words"));
        assertEquals("[Custom:Hello team]", sentUsers.get(1));
        assertTrue(sentSystems.get(1).contains("shorten to 2 words"));
        assertEquals("[Custom:[Custom:Hello team]]", before.get());

        assertTrue(RamblerPostDictationByok.triggerActionChip(context, null));
        assertEquals("Hello team", before.get());

        // Opening and cancelling leaves the session open and active.
        assertTrue(RamblerPostDictationByok.openCustomPromptInput(context));
        RamblerPostDictationByok.cancelCustomPromptInput(context);
        assertTrue(RamblerPostDictationByok.hasActiveActionBar());

        // A real app/field switch from InputMethodService.onStartInputView closes and detaches.
        assertTrue(RamblerPostDictationByok.openCustomPromptInput(context));
        EditorInfo otherAppEditor = new EditorInfo();
        otherAppEditor.packageName = "com.google.android.gm";
        otherAppEditor.fieldId = 555;
        otherAppEditor.inputType = InputType.TYPE_CLASS_TEXT;
        RamblerPostDictationByok.onImeStartInputView(null, otherAppEditor);
        assertFalse(RamblerPostDictationByok.hasActiveActionBar());
        assertFalse(RamblerPostDictationByok.isCustomPromptInputActive());
    }

    @Test
    public void customPromptUpdatesWorkingBaseForPresetChipsWhileOriginalRevertsAllAndPromptOverridesAppRules() {
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(
                new RamblerWritingToolsByokClient.Config(
                        true,
                        RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                        "sk-test-secret",
                        RamblerWritingToolsByokClient.GROQ_BASE_URL,
                        RamblerWritingToolsByokClient.GROQ_DEFAULT_MODEL));
        RamblerEnhancementsSettings.writePostActionChipsEnabled(context, true);
        RamblerEnhancementsSettings.writePostActionChipsMode(
                context, RamblerEnhancementsSettings.POST_ACTION_CHIPS_MODE_TOOLBAR);
        RamblerPostDictationByok.writeActionChips(
                context,
                Arrays.asList(
                        new RamblerPostDictationByok.ActionChip(
                                "tr_french",
                                RamblerPostDictationByok.ActionChip.KIND_TRANSLATE,
                                "French",
                                "French"),
                        new RamblerPostDictationByok.ActionChip(
                                RamblerPostDictationByok.CHIP_BUILTIN_SHORTEN,
                                RamblerPostDictationByok.ActionChip.KIND_INLINE_PROMPT,
                                "Shorten",
                                "Shorten it.")));

        EditorInfo editor = new EditorInfo();
        editor.packageName = "com.whatsapp";
        editor.fieldId = 320;
        editor.inputType = InputType.TYPE_CLASS_TEXT;

        AtomicReference<String> before = new AtomicReference<>("Hello team");
        AtomicReference<String> after = new AtomicReference<>("");
        List<String> sentUsers = new ArrayList<>();
        Object fakeEditor = new Object();

        RamblerPostDictationByok.EditorBridge bridge = new RamblerPostDictationByok.EditorBridge() {
            @Override
            public String readTextBeforeCursor(Object pcn, int length) {
                return before.get();
            }

            @Override
            public boolean replaceBeforeCursor(Object pcn, int deleteCount, String replacement) {
                return replaceSurrounding(pcn, deleteCount, 0, replacement);
            }

            @Override
            public RamblerPostDictationByok.FullSurrounding readFullSurrounding(
                    Object pcn, int maxLength) {
                return new RamblerPostDictationByok.FullSurrounding(before.get(), after.get());
            }

            @Override
            public boolean replaceSurrounding(
                    Object pcn, int deleteBefore, int deleteAfter, String replacement) {
                String b = before.get();
                String a = after.get();
                if (deleteBefore < 0 || deleteBefore > b.length()
                        || deleteAfter < 0 || deleteAfter > a.length()) {
                    return false;
                }
                before.set(b.substring(0, b.length() - deleteBefore) + replacement);
                after.set(a.substring(deleteAfter));
                return true;
            }

            @Override
            public void dispatchAction(Object pcn, int imeAction) {
            }
        };

        RamblerPostDictationByok.setOverridesForTesting(
                (cfg, task) -> {
                    sentUsers.add(task.userMessage);
                    return RamblerWritingToolsByokClient.CallResult.ok(
                            "[" + task.label + ":" + task.userMessage + "]", 200, 20);
                },
                bridge,
                (ctx, msg) -> {
                },
                true);
        RamblerPostDictationByok.setToolbarOverridesForTesting(fakeEditor, editor);

        // 1. Preset -> Preset -> Preset shares originalText and uses 0 ms cache hit.
        assertTrue(RamblerPostDictationByok.toggleFromToolbar(context));
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, "tr_french"));
        assertEquals("[French:Hello team]", before.get());
        assertTrue(RamblerPostDictationByok.triggerActionChip(
                context, RamblerPostDictationByok.CHIP_BUILTIN_SHORTEN));
        assertEquals("[Shorten:Hello team]", before.get());
        assertEquals(2, sentUsers.size());
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, "tr_french"));
        assertEquals("[French:Hello team]", before.get());
        assertEquals(2, sentUsers.size());

        // 2. [✎] updates working chipBaseText and clears preset cache, while Original keeps initial text.
        assertTrue(RamblerPostDictationByok.triggerCustomPrompt(context, "add I'll be late"));
        assertEquals("[Custom:[French:Hello team]]", before.get());
        assertEquals(3, sentUsers.size());
        String customResult = before.get();

        // Preset after [✎] runs fresh on customResult instead of reverting to Hello team or stale cache.
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, "tr_french"));
        assertEquals(4, sentUsers.size());
        assertEquals(customResult, sentUsers.get(3));
        assertEquals("[French:" + customResult + "]", before.get());

        // Second preset also runs against customResult (not French output), and re-tapping French hits cache.
        assertTrue(RamblerPostDictationByok.triggerActionChip(
                context, RamblerPostDictationByok.CHIP_BUILTIN_SHORTEN));
        assertEquals(5, sentUsers.size());
        assertEquals(customResult, sentUsers.get(4));
        assertEquals("[Shorten:" + customResult + "]", before.get());

        assertTrue(RamblerPostDictationByok.triggerActionChip(context, "tr_french"));
        assertEquals(5, sentUsers.size());
        assertEquals("[French:" + customResult + "]", before.get());

        // 3. Original restores very first starting text and resets chipBaseText + cache.
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, null));
        assertEquals("Hello team", before.get());
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, "tr_french"));
        assertEquals(6, sentUsers.size());
        assertEquals("Hello team", sentUsers.get(5));
        assertEquals("[French:Hello team]", before.get());

        // 4. Custom prompt system prompt explicitly prioritizes user instruction over app style rules.
        RamblerPostDictationByok.CustomPrompt adHoc = new RamblerPostDictationByok.CustomPrompt(
                RamblerPostDictationByok.CUSTOM_PROMPT_CHIP_ID,
                "Custom",
                "Translate to Hindi",
                "",
                Collections.emptyList(),
                true);
        String sysPrompt = RamblerPostDictationByok.buildCustomPromptSystemPrompt(
                adHoc, null, "Always write in casual English.");
        assertTrue(sysPrompt.contains("unless the instruction asks to change them"));
        assertTrue(sysPrompt.contains("User instruction (highest priority):"));
        assertTrue(sysPrompt.contains("only when they do not conflict with the user instruction above"));
    }

    @Test
    public void customPromptPencilButtonOpensFreshInputRoutesProviderAndReleasesPulse() {
        android.app.Activity activity = org.robolectric.Robolectric
                .buildActivity(android.app.Activity.class).setup().get();
        String prevBgMethod = RamblerDynamicConfig.STYLED_INFLATER_BG_COLOR_METHOD;
        String prevFgMethod = RamblerDynamicConfig.STYLED_INFLATER_FG_COLOR_METHOD;
        RamblerWidgetThemeHelper.clearForTesting();

        try {
            RamblerDynamicConfig.STYLED_INFLATER_BG_COLOR_METHOD = "bg";
            RamblerDynamicConfig.STYLED_INFLATER_FG_COLOR_METHOD = "fg";

            RamblerEnhancementsTest.FakeStyledLayoutInflater inflater =
                    new RamblerEnhancementsTest.FakeStyledLayoutInflater();
            inflater.fgColors.put(".icon.for-header-icon", 0xFFE3E3E3);
            inflater.bgColors.put(".keyboard-header-area", 0xFF121212);
            inflater.bgColors.put(".bg-chip-item-suggestion", 0xFF2B2C2F);
            inflater.bgColors.put(".bg-chip-item-suggestion:selected", 0xFFD2E3FC);
            inflater.fgColors.put(".chip-item-suggestion-text:selected", 0xFF181B22);

            Context themedContext = new android.content.ContextWrapper(activity) {
                @Override
                public Object getSystemService(String name) {
                    if (Context.LAYOUT_INFLATER_SERVICE.equals(name)) {
                        return inflater;
                    }
                    return super.getSystemService(name);
                }
            };

            android.widget.LinearLayout holder = new android.widget.LinearLayout(themedContext);
            holder.setOrientation(android.widget.LinearLayout.VERTICAL);
            FrameLayout header = new FrameLayout(themedContext);
            holder.addView(header, new android.widget.LinearLayout.LayoutParams(400, 50));
            FrameLayout body = new FrameLayout(themedContext);
            holder.addView(body, new android.widget.LinearLayout.LayoutParams(400, 300));
            activity.setContentView(holder);
            int exact = android.view.View.MeasureSpec.EXACTLY;
            holder.measure(android.view.View.MeasureSpec.makeMeasureSpec(400, exact),
                    android.view.View.MeasureSpec.makeMeasureSpec(350, exact));
            holder.layout(0, 0, 400, 350);

            int[] attachCalls = new int[] {0};
            int[] detachCalls = new int[] {0};
            int[] cancelCalls = new int[] {0};
            List<Boolean> promptActiveDuringDetach = new ArrayList<>();
            List<String> submitted = new ArrayList<>();
            RamblerPostDictationUndoChip.InputProviderRouter router =
                    new RamblerPostDictationUndoChip.InputProviderRouter() {
                        @Override
                        public boolean attach(
                                android.inputmethodservice.InputMethodService service,
                                android.view.View providerView) {
                            attachCalls[0]++;
                            return true;
                        }

                        @Override
                        public void detach(android.inputmethodservice.InputMethodService service) {
                            promptActiveDuringDetach.add(
                                    RamblerPostDictationUndoChip.isPromptInputActive());
                            detachCalls[0]++;
                        }
                    };
            RamblerPostDictationUndoChip.PromptActionCallback promptCb =
                    new RamblerPostDictationUndoChip.PromptActionCallback() {
                        @Override
                        public boolean onOpenPrompt() {
                            return true;
                        }

                        @Override
                        public void onSubmitPrompt(String promptText) {
                            submitted.add(promptText);
                        }

                        @Override
                        public void onCancelPrompt() {
                            cancelCalls[0]++;
                        }
                    };

            RamblerPostDictationUndoChip.setInputProviderRouterOverrideForTesting(router);
            RamblerPostDictationUndoChip.rememberKeyboardView(header);
            RamblerPostDictationUndoChip.showActionBar(
                    themedContext,
                    Collections.singletonList(
                            new RamblerPostDictationUndoChip.ChipItem("tr_fr", "French")),
                    null,
                    null,
                    false,
                    null,
                    id -> {
                    },
                    null,
                    true,
                    promptCb);
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            holder.measure(android.view.View.MeasureSpec.makeMeasureSpec(400, exact),
                    android.view.View.MeasureSpec.makeMeasureSpec(350, exact));
            holder.layout(0, 0, 400, 350);

            android.widget.LinearLayout wrapper = (android.widget.LinearLayout) holder.getChildAt(0);
            android.widget.LinearLayout capsule =
                    wrapper.findViewWithTag("rambler_post_ai_undo_capsule");
            assertEquals(3, capsule.getChildCount());
            android.view.View closeBtn = capsule.getChildAt(0);
            android.widget.HorizontalScrollView scroll =
                    (android.widget.HorizontalScrollView) capsule.getChildAt(1);
            android.widget.LinearLayout row = (android.widget.LinearLayout) scroll.getChildAt(0);
            android.view.View pencilBtn = capsule.getChildAt(2);
            assertEquals(RamblerPostDictationUndoChip.CUSTOM_PROMPT_BTN_TAG, pencilBtn.getTag());
            assertEquals(closeBtn.getLayoutParams().width, pencilBtn.getLayoutParams().width);
            assertEquals(closeBtn.getLayoutParams().height, pencilBtn.getLayoutParams().height);
            assertEquals(0, row.getPaddingRight());
            assertEquals(0xFF2B2C2F, rippleFillColor(pencilBtn));
            assertEquals(0, detachCalls[0]);

            // Tap pencil -> opens fresh empty prompt input, routes provider, ignores body touch & timer.
            assertTrue(pencilBtn.performClick());
            assertTrue(RamblerPostDictationUndoChip.isPromptInputActive());
            assertFalse(RamblerPostDictationUndoChip.isAutoDismissScheduledForTesting());
            assertEquals(1, attachCalls[0]);

            android.widget.EditText input =
                    capsule.findViewWithTag(RamblerPostDictationUndoChip.PROMPT_INPUT_TAG);
            android.view.View sendBtn =
                    capsule.findViewWithTag(RamblerPostDictationUndoChip.PROMPT_SEND_TAG);
            assertNotNull(input);
            assertNotNull(sendBtn);
            assertEquals("", input.getText().toString());
            assertFalse(sendBtn.isEnabled());

            android.view.MotionEvent down = android.view.MotionEvent.obtain(
                    0L, 0L, android.view.MotionEvent.ACTION_DOWN, 10f, 10f, 0);
            try {
                RamblerPostDictationUndoChip.onKeyboardKeyTouchDown(body, down);
            } finally {
                down.recycle();
            }
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            assertTrue(RamblerPostDictationUndoChip.isShowing());
            assertTrue(RamblerPostDictationUndoChip.isPromptInputActive());

            input.setText("make it concise");
            assertTrue(sendBtn.isEnabled());
            assertEquals(0xFF2B2C2F, rippleFillColor(sendBtn));
            int detachesBeforeSubmit = detachCalls[0];
            assertTrue(sendBtn.performClick());
            assertFalse(RamblerPostDictationUndoChip.isPromptInputActive());
            assertEquals(detachesBeforeSubmit + 1, detachCalls[0]);
            assertEquals(Boolean.TRUE, promptActiveDuringDetach.get(promptActiveDuringDetach.size() - 1));
            assertEquals(Collections.singletonList("make it concise"), submitted);

            // Busy state shows Custom spinner pill and disables pencil button without spurious detach.
            int detachesBeforeBusy = detachCalls[0];
            RamblerPostDictationUndoChip.showActionBar(
                    themedContext,
                    Collections.singletonList(
                            new RamblerPostDictationUndoChip.ChipItem("tr_fr", "French")),
                    null,
                    RamblerPostDictationByok.CUSTOM_PROMPT_CHIP_ID,
                    false,
                    null,
                    id -> {
                    },
                    null,
                    false,
                    promptCb);
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            assertEquals(detachesBeforeBusy, detachCalls[0]);
            wrapper = (android.widget.LinearLayout) holder.getChildAt(0);
            capsule = wrapper.findViewWithTag("rambler_post_ai_undo_capsule");
            scroll = (android.widget.HorizontalScrollView) capsule.getChildAt(1);
            row = (android.widget.LinearLayout) scroll.getChildAt(0);
            pencilBtn = capsule.getChildAt(2);
            assertEquals(2, row.getChildCount());
            assertFalse(pencilBtn.isEnabled());
            assertTrue(pencilBtn.getAlpha() < 1f);

            // Applied state pulses pencil button accent color then releases back to idle.
            RamblerPostDictationUndoChip.showActionBar(
                    themedContext,
                    Collections.singletonList(
                            new RamblerPostDictationUndoChip.ChipItem("tr_fr", "French")),
                    RamblerPostDictationByok.CUSTOM_PROMPT_CHIP_ID,
                    null,
                    true,
                    null,
                    id -> {
                    },
                    null,
                    false,
                    promptCb);
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            wrapper = (android.widget.LinearLayout) holder.getChildAt(0);
            capsule = wrapper.findViewWithTag("rambler_post_ai_undo_capsule");
            pencilBtn = capsule.getChildAt(2);
            assertEquals(0xFFD2E3FC, rippleFillColor(pencilBtn));
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
                    .idleFor(java.time.Duration.ofMillis(
                            RamblerPostDictationUndoChip.APPLIED_HIGHLIGHT_MS));
            assertEquals(0xFF2B2C2F, rippleFillColor(pencilBtn));

            // Reopening starts completely fresh (empty), and Back detaches provider and notifies cancel.
            assertTrue(pencilBtn.performClick());
            input = capsule.findViewWithTag(RamblerPostDictationUndoChip.PROMPT_INPUT_TAG);
            android.view.View backBtn =
                    capsule.findViewWithTag(RamblerPostDictationUndoChip.PROMPT_BACK_TAG);
            assertEquals("", input.getText().toString());
            int detachesBeforeBack = detachCalls[0];
            assertTrue(backBtn.performClick());
            assertEquals(detachesBeforeBack + 1, detachCalls[0]);
            assertEquals(1, cancelCalls[0]);
            assertFalse(RamblerPostDictationUndoChip.isPromptInputActive());

            int detachesBeforeDismiss = detachCalls[0];
            RamblerPostDictationUndoChip.dismiss();
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            assertEquals(detachesBeforeDismiss, detachCalls[0]);
        } finally {
            RamblerPostDictationUndoChip.clearForTesting();
            RamblerWidgetThemeHelper.clearForTesting();
            RamblerDynamicConfig.STYLED_INFLATER_BG_COLOR_METHOD = prevBgMethod;
            RamblerDynamicConfig.STYLED_INFLATER_FG_COLOR_METHOD = prevFgMethod;
        }
    }

    @Test
    public void dictatingCustomPromptPreservesHostEditorInfoSkipsSideEffectsAndApplies() {
        boolean prevCustomInstr = RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS;
        boolean prevProdTools = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        String prevCtxField = RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD;
        String prevEditorField = RamblerDynamicConfig.AGENTIC_EDITOR_INFO_FIELD;
        String prevPcnGetter = RamblerDynamicConfig.PCN_GET_EDITOR_INFO_METHOD;
        String prevPcnPerform = RamblerDynamicConfig.PCN_PERFORM_ACTION_METHOD;
        boolean prevHistory = RamblerEnhancementsSettings.readHistoryEnabled(context);
        boolean prevStrip = RamblerEnhancementsSettings.readStripTrailingPeriod(context);
        boolean prevVoiceSend = RamblerEnhancementsSettings.readVoiceSendEnabled(context);
        String prevVoiceSendTriggers = RamblerEnhancementsSettings.readVoiceSendTriggers(context);

        try {
            RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS = true;
            RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
            RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD = "ctx";
            RamblerDynamicConfig.AGENTIC_EDITOR_INFO_FIELD = "editorInfo";
            RamblerDynamicConfig.PCN_GET_EDITOR_INFO_METHOD = "getEditorInfo";
            RamblerDynamicConfig.PCN_PERFORM_ACTION_METHOD = "performEditorAction";

            RamblerEnhancementsSettings.writeHistoryEnabled(context, true);
            RamblerEnhancementsSettings.writeStripTrailingPeriod(context, true);
            RamblerEnhancementsSettings.writeVoiceSendEnabled(context, true);
            RamblerEnhancementsSettings.writeVoiceSendTriggers(context, "hit send");
            RamblerTextPipeline.clearHistory(context);

            RamblerWritingToolsByokClient.setConfigOverrideForTesting(
                    new RamblerWritingToolsByokClient.Config(
                            true,
                            RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                            "sk-test-secret",
                            RamblerWritingToolsByokClient.GROQ_BASE_URL,
                            RamblerWritingToolsByokClient.GROQ_DEFAULT_MODEL));
            RamblerEnhancementsSettings.writePostActionChipsEnabled(context, true);
            RamblerEnhancementsSettings.writePostActionChipsMode(
                    context, RamblerEnhancementsSettings.POST_ACTION_CHIPS_MODE_TOOLBAR);
            RamblerPostDictationByok.writeActionChips(
                    context,
                    Collections.singletonList(
                            new RamblerPostDictationByok.ActionChip(
                                    "tr_french",
                                    RamblerPostDictationByok.ActionChip.KIND_TRANSLATE,
                                    "French",
                                    "French")));

            EditorInfo hostEditor = new EditorInfo();
            hostEditor.packageName = "com.whatsapp";
            hostEditor.fieldId = 310;
            hostEditor.inputType = InputType.TYPE_CLASS_TEXT;

            EditorInfo internalEditor = new EditorInfo();
            internalEditor.packageName = "dev.jason.com.google.android.inputmethod.latin";
            internalEditor.fieldId = 999;
            internalEditor.inputType = InputType.TYPE_CLASS_TEXT;
            internalEditor.imeOptions = EditorInfo.IME_ACTION_SEND;

            RamblerFlagRuntime.seedApplicationContext(context);
            RamblerFlagRuntime.onActivePackageChanged(context, "com.whatsapp");

            AtomicReference<String> before = new AtomicReference<>("Hello team");
            AtomicReference<String> after = new AtomicReference<>("");
            List<String> sentUsers = new ArrayList<>();
            List<String> sentSystems = new ArrayList<>();
            List<Integer> dispatchedActions = new ArrayList<>();
            Object fakeEditor = new Object();

            RamblerPostDictationByok.EditorBridge bridge = new RamblerPostDictationByok.EditorBridge() {
                @Override
                public String readTextBeforeCursor(Object pcn, int length) {
                    return before.get();
                }

                @Override
                public boolean replaceBeforeCursor(Object pcn, int deleteCount, String replacement) {
                    return replaceSurrounding(pcn, deleteCount, 0, replacement);
                }

                @Override
                public RamblerPostDictationByok.FullSurrounding readFullSurrounding(
                        Object pcn, int maxLength) {
                    return new RamblerPostDictationByok.FullSurrounding(before.get(), after.get());
                }

                @Override
                public boolean replaceSurrounding(
                        Object pcn, int deleteBefore, int deleteAfter, String replacement) {
                    String b = before.get();
                    String a = after.get();
                    if (deleteBefore < 0 || deleteBefore > b.length()
                            || deleteAfter < 0 || deleteAfter > a.length()) {
                        return false;
                    }
                    before.set(b.substring(0, b.length() - deleteBefore) + replacement);
                    after.set(a.substring(deleteAfter));
                    return true;
                }

                @Override
                public void dispatchAction(Object pcn, int imeAction) {
                    dispatchedActions.add(imeAction);
                }
            };

            RamblerPostDictationByok.setOverridesForTesting(
                    (cfg, task) -> {
                        sentUsers.add(task.userMessage);
                        sentSystems.add(task.systemPrompt);
                        return RamblerWritingToolsByokClient.CallResult.ok(
                                "[" + task.label + ":" + task.userMessage + "]", 200, 30);
                    },
                    bridge,
                    (ctx, msg) -> {
                    },
                    true);
            RamblerPostDictationByok.setToolbarOverridesForTesting(fakeEditor, hostEditor);
            RamblerTextPipeline.setActionDispatcherForTesting(
                    (pcn, action) -> dispatchedActions.add(action));

            assertTrue(RamblerPostDictationByok.toggleFromToolbar(context));
            assertTrue(RamblerPostDictationByok.openCustomPromptInput(context));

            // 1. Dictating into EditTextOnKeyboard strips <custom_instruction> and preserves
            //    RamblerFlagRuntime's active host package.
            Object fakeExt = new Object() {
                final Context ctx = context;
                final EditorInfo editorInfo = internalEditor;
            };
            RamblerCustomInstructionRules.setDefaultInstructionOverrideForTesting(
                    "Always reply in French");
            android.os.Bundle bundle = new android.os.Bundle();
            ArrayList<String> prefs = new ArrayList<>();
            prefs.add("<app_context>com.whatsapp</app_context>");
            prefs.add(RamblerCustomInstructionRules.wrapCustomInstruction("Always reply in French"));
            bundle.putStringArrayList(
                    RamblerCustomInstructionRules.BUNDLE_USER_PREFERENCES_KEY, prefs);

            RamblerCustomInstructionRules.captureSessionContext(fakeExt);
            RamblerCustomInstructionRules.applyPerAppCustomInstruction(bundle);
            ArrayList<String> afterPrefs = bundle.getStringArrayList(
                    RamblerCustomInstructionRules.BUNDLE_USER_PREFERENCES_KEY);
            assertNotNull(afterPrefs);
            assertEquals(Collections.singletonList("<app_context>com.whatsapp</app_context>"),
                    afterPrefs);
            assertEquals("com.whatsapp", RamblerFlagRuntime.getActivePackageName());

            // 2. Committing dictated prompt via processCommitText must preserve host EditorInfo
            //    and skip trailing-period stripping, voice-send, and history recording.
            Object fakePcn = new Object() {
                public EditorInfo getEditorInfo() {
                    return internalEditor;
                }

                public void performEditorAction(int action) {
                    dispatchedActions.add(action);
                }
            };
            String committed = RamblerTextPipeline.processCommitText(
                    fakePcn, "make it formal hit send.");
            assertEquals("make it formal hit send.", committed);
            assertTrue(dispatchedActions.isEmpty());
            assertTrue(RamblerTextPipeline.readHistory(context).isEmpty());
            assertEquals("com.whatsapp", RamblerTextPipeline.activeEditorInfoOrNull().packageName);

            // 3. Submitting the dictated custom prompt immediately succeeds instead of skipping.
            assertTrue(RamblerPostDictationByok.triggerCustomPrompt(context, "make it formal."));
            assertEquals(Collections.singletonList("Hello team"), sentUsers);
            assertTrue(sentSystems.get(0).contains("make it formal."));
            assertEquals("[Custom:Hello team]", before.get());
        } finally {
            RamblerCustomInstructionRules.clearForTesting();
            RamblerFlagRuntime.clearForTesting();
            RamblerTextPipeline.clearHistory(context);
            RamblerEnhancementsSettings.writeHistoryEnabled(context, prevHistory);
            RamblerEnhancementsSettings.writeStripTrailingPeriod(context, prevStrip);
            RamblerEnhancementsSettings.writeVoiceSendEnabled(context, prevVoiceSend);
            RamblerEnhancementsSettings.writeVoiceSendTriggers(context, prevVoiceSendTriggers);
            RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS = prevCustomInstr;
            RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = prevProdTools;
            RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD = prevCtxField;
            RamblerDynamicConfig.AGENTIC_EDITOR_INFO_FIELD = prevEditorField;
            RamblerDynamicConfig.PCN_GET_EDITOR_INFO_METHOD = prevPcnGetter;
            RamblerDynamicConfig.PCN_PERFORM_ACTION_METHOD = prevPcnPerform;
        }
    }

    @Test
    public void stickyModeHasNoTimeoutAndIgnoresTouchesWhileAutoUsesConfiguredTimer() {
        org.robolectric.android.controller.ActivityController<android.app.Activity> ctrl =
                org.robolectric.Robolectric.buildActivity(android.app.Activity.class).setup();
        android.app.Activity activity = ctrl.get();
        android.widget.LinearLayout root = new android.widget.LinearLayout(activity);
        root.setOrientation(android.widget.LinearLayout.VERTICAL);
        android.view.View header = new android.view.View(activity);
        header.setLayoutParams(new android.widget.LinearLayout.LayoutParams(400, 50));
        android.view.View body = new android.view.View(activity);
        body.setLayoutParams(new android.widget.LinearLayout.LayoutParams(400, 260));
        root.addView(header);
        root.addView(body);
        activity.setContentView(root);
        int exact = android.view.View.MeasureSpec.EXACTLY;
        root.measure(android.view.View.MeasureSpec.makeMeasureSpec(400, exact),
                android.view.View.MeasureSpec.makeMeasureSpec(310, exact));
        root.layout(0, 0, 400, 310);

        RamblerPostDictationUndoChip.rememberKeyboardView(header);
        RamblerPostDictationUndoChip.rememberKeyboardView(body);

        // Sticky mode: NO timer, ignores both header and body ACTION_DOWN.
        RamblerPostDictationUndoChip.showActionBar(
                activity,
                Collections.singletonList(new RamblerPostDictationUndoChip.ChipItem("tr_fr", "French")),
                null,
                null,
                false,
                null,
                id -> {
                },
                null,
                false);
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        assertTrue(RamblerPostDictationUndoChip.isShowing());
        assertTrue(RamblerPostDictationUndoChip.isStickyModeForTesting());
        assertFalse(RamblerPostDictationUndoChip.isAutoDismissScheduledForTesting());

        android.view.MotionEvent down = android.view.MotionEvent.obtain(
                0L, 0L, android.view.MotionEvent.ACTION_DOWN, 10f, 10f, 0);
        try {
            RamblerPostDictationUndoChip.onKeyboardKeyTouchDown(header, down);
            RamblerPostDictationUndoChip.onKeyboardKeyTouchDown(body, down);
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            assertTrue(RamblerPostDictationUndoChip.isShowing());

            // Auto mode: timer IS scheduled, header touch ignored, body touch dismisses.
            RamblerEnhancementsSettings.writePostActionChipsAutoTimeoutSeconds(context, 12);
            RamblerPostDictationUndoChip.showActionBar(
                    activity,
                    Collections.singletonList(new RamblerPostDictationUndoChip.ChipItem("tr_fr", "French")),
                    null,
                    null,
                    false,
                    null,
                    id -> {
                    },
                    null,
                    true);
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            assertTrue(RamblerPostDictationUndoChip.isShowing());
            assertFalse(RamblerPostDictationUndoChip.isStickyModeForTesting());
            assertTrue(RamblerPostDictationUndoChip.isAutoDismissScheduledForTesting());

            RamblerPostDictationUndoChip.onKeyboardKeyTouchDown(header, down);
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            assertTrue(RamblerPostDictationUndoChip.isShowing());

            RamblerPostDictationUndoChip.onKeyboardKeyTouchDown(body, down);
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            assertFalse(RamblerPostDictationUndoChip.isShowing());
        } finally {
            down.recycle();
            RamblerPostDictationUndoChip.clearForTesting();
        }
    }

    @Test
    public void actionChipsBarMountsInToolbarWithGboardThemeAndNoEmojis() {
        android.app.Activity activity = org.robolectric.Robolectric
                .buildActivity(android.app.Activity.class).setup().get();
        String prevBgMethod = RamblerDynamicConfig.STYLED_INFLATER_BG_COLOR_METHOD;
        String prevFgMethod = RamblerDynamicConfig.STYLED_INFLATER_FG_COLOR_METHOD;
        RamblerWidgetThemeHelper.clearForTesting();
        RamblerPostDictationUndoChip.clearForTesting();

        try {
            RamblerDynamicConfig.STYLED_INFLATER_BG_COLOR_METHOD = "bg";
            RamblerDynamicConfig.STYLED_INFLATER_FG_COLOR_METHOD = "fg";
            RamblerFlagRuntime.seedApplicationContext(activity);

            RamblerEnhancementsTest.FakeStyledLayoutInflater inflater =
                    new RamblerEnhancementsTest.FakeStyledLayoutInflater();
            inflater.bgColors.put(".keyboard-header-area", 0xFF121212);
            inflater.bgColors.put(".bg-chip-item-suggestion", 0xFF2B2C2F);
            inflater.bgColors.put(".bg-chip-item-suggestion:selected", 0xFFD2E3FC);
            inflater.fgColors.put(".chip-item-suggestion-text", 0xFFE3E3E3);
            inflater.fgColors.put(".chip-item-suggestion-text:selected", 0xFF181B22);
            inflater.fgColors.put(".icon.for-header-icon", 0xFFE3E3E3);

            Context themedContext = new android.content.ContextWrapper(activity) {
                @Override
                public Object getSystemService(String name) {
                    if (Context.LAYOUT_INFLATER_SERVICE.equals(name)) {
                        return inflater;
                    }
                    return super.getSystemService(name);
                }
            };

            // 1. Stacked KeyboardHolder path (primary): inserts temporary row above headerHolder
            //    without hiding Undo/Screenshot chips, and matches live rendered chip color.
            android.widget.LinearLayout holder = new android.widget.LinearLayout(themedContext);
            holder.setOrientation(android.widget.LinearLayout.VERTICAL);
            activity.setContentView(holder);

            FrameLayout headerHolder = new FrameLayout(themedContext);
            FrameLayout header = new FrameLayout(themedContext);
            headerHolder.addView(header, new FrameLayout.LayoutParams(400, 50));
            holder.addView(headerHolder, new android.widget.LinearLayout.LayoutParams(400, 50));

            android.view.View liveUndoChip = new android.view.View(themedContext);
            android.graphics.drawable.GradientDrawable liveChipBg =
                    new android.graphics.drawable.GradientDrawable();
            liveChipBg.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
            liveChipBg.setColor(0xFF232427);
            liveUndoChip.setBackground(liveChipBg);
            header.addView(liveUndoChip, new FrameLayout.LayoutParams(80, 34));

            FrameLayout bodyHolder = new FrameLayout(themedContext);
            FrameLayout body = new FrameLayout(themedContext);
            bodyHolder.addView(body, new FrameLayout.LayoutParams(400, 300));
            holder.addView(bodyHolder, new android.widget.LinearLayout.LayoutParams(400, 300));

            int exact = android.view.View.MeasureSpec.EXACTLY;
            holder.measure(android.view.View.MeasureSpec.makeMeasureSpec(400, exact),
                    android.view.View.MeasureSpec.makeMeasureSpec(350, exact));
            holder.layout(0, 0, 400, 350);

            // Simulate Spacebar dictation reporting the tall QWERTY body view.
            RamblerPostDictationUndoChip.rememberKeyboardView(body);
            RamblerPostDictationUndoChip.showActionBar(
                    themedContext,
                    Arrays.asList(
                            new RamblerPostDictationUndoChip.ChipItem("tr_french", "French"),
                            new RamblerPostDictationUndoChip.ChipItem("cp_genz", "genz"),
                            new RamblerPostDictationUndoChip.ChipItem("builtin_grammar", "Fix grammar")),
                    "cp_genz",
                    null,
                    true,
                    null,
                    id -> {
                    },
                    null);
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();

            assertEquals(3, holder.getChildCount());
            android.widget.LinearLayout stackedWrapper =
                    (android.widget.LinearLayout) holder.getChildAt(0);
            assertEquals("rambler_post_ai_undo_chip", stackedWrapper.getTag());
            org.junit.Assert.assertSame(headerHolder, holder.getChildAt(1));
            assertEquals(android.view.View.VISIBLE, headerHolder.getVisibility());

            android.widget.LinearLayout capsule =
                    stackedWrapper.findViewWithTag("rambler_post_ai_undo_capsule");
            assertNotNull(capsule);
            assertEquals(0, stackedWrapper.getPaddingLeft());
            assertEquals(0, stackedWrapper.getPaddingRight());
            assertEquals(48, capsule.getLayoutParams().height);
            android.graphics.drawable.GradientDrawable capsuleBg =
                    (android.graphics.drawable.GradientDrawable) capsule.getBackground();
            assertEquals(0xFF121212, capsuleBg.getColor().getDefaultColor());

            android.widget.HorizontalScrollView stackedScroll =
                    (android.widget.HorizontalScrollView) capsule.getChildAt(1);
            android.widget.LinearLayout stackedRow =
                    (android.widget.LinearLayout) stackedScroll.getChildAt(0);
            assertEquals(4, stackedRow.getChildCount());
            android.widget.TextView sOrig = (android.widget.TextView) stackedRow.getChildAt(0);
            android.widget.TextView sFr = (android.widget.TextView) stackedRow.getChildAt(1);
            android.widget.TextView sGenz = (android.widget.TextView) stackedRow.getChildAt(2);
            android.widget.TextView sGrammar = (android.widget.TextView) stackedRow.getChildAt(3);

            assertEquals(0xFF232427, rippleFillColor(sFr));
            assertEquals(0xFFE3E3E3, sFr.getCurrentTextColor());
            assertEquals(0xFFD2E3FC, rippleFillColor(sGenz));
            assertEquals(0xFF181B22, sGenz.getCurrentTextColor());

            for (android.widget.TextView tv : Arrays.asList(sOrig, sFr, sGenz, sGrammar)) {
                String txt = tv.getText().toString();
                assertFalse("Unexpected tick/arrow symbol in chip: " + txt,
                        txt.contains("\u2713") || txt.contains("\u2192")
                                || txt.contains("\u21BA") || txt.contains("\u21BB"));
            }

            RamblerPostDictationUndoChip.dismiss();
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            assertEquals(2, holder.getChildCount());
            org.junit.Assert.assertSame(headerHolder, holder.getChildAt(0));

            // 1b. Measure BalanceScrollView symmetry padding (40px when fitting, 0px when overflowing)
            //     and verify deferred live Undo chip theme refresh at +180 ms.
            header.removeView(liveUndoChip);
            RamblerPostDictationUndoChip.showActionBar(
                    themedContext,
                    Arrays.asList(
                            new RamblerPostDictationUndoChip.ChipItem("tr_fr", "Fr"),
                            new RamblerPostDictationUndoChip.ChipItem("tr_de", "De")),
                    null,
                    null,
                    false,
                    null,
                    id -> {
                    },
                    null);
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();

            holder.measure(android.view.View.MeasureSpec.makeMeasureSpec(400, exact),
                    android.view.View.MeasureSpec.makeMeasureSpec(400, exact));
            holder.layout(0, 0, 400, 400);

            android.widget.LinearLayout fitWrapper = (android.widget.LinearLayout) holder.getChildAt(0);
            android.widget.LinearLayout fitCapsule =
                    fitWrapper.findViewWithTag("rambler_post_ai_undo_capsule");
            android.widget.HorizontalScrollView fitScroll =
                    (android.widget.HorizontalScrollView) fitCapsule.getChildAt(1);
            android.widget.LinearLayout fitRow = (android.widget.LinearLayout) fitScroll.getChildAt(0);
            assertEquals(40, fitRow.getPaddingRight());
            assertEquals(0xFF2B2C2F, rippleFillColor(fitRow.getChildAt(0)));

            // Add live Undo chip after initial mount -> +200 ms refresh updates chip shade in place.
            header.addView(liveUndoChip, new FrameLayout.LayoutParams(80, 34));
            holder.measure(android.view.View.MeasureSpec.makeMeasureSpec(400, exact),
                    android.view.View.MeasureSpec.makeMeasureSpec(400, exact));
            holder.layout(0, 0, 400, 400);
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
                    .idleFor(java.time.Duration.ofMillis(200));

            fitWrapper = (android.widget.LinearLayout) holder.getChildAt(0);
            fitCapsule = fitWrapper.findViewWithTag("rambler_post_ai_undo_capsule");
            fitScroll = (android.widget.HorizontalScrollView) fitCapsule.getChildAt(1);
            fitRow = (android.widget.LinearLayout) fitScroll.getChildAt(0);
            assertEquals(0xFF232427, rippleFillColor(fitRow.getChildAt(0)));

            // 6 long chips overflowing 400px -> BalanceScrollView drops trailing padding to 0.
            RamblerPostDictationUndoChip.showActionBar(
                    themedContext,
                    Arrays.asList(
                            new RamblerPostDictationUndoChip.ChipItem("c1", "Translate this message into French now"),
                            new RamblerPostDictationUndoChip.ChipItem("c2", "Translate this message into German now"),
                            new RamblerPostDictationUndoChip.ChipItem("c3", "Fix grammar and spelling carefully now"),
                            new RamblerPostDictationUndoChip.ChipItem("c4", "Rewrite in a professional tone today"),
                            new RamblerPostDictationUndoChip.ChipItem("c5", "Shorten this message concisely today"),
                            new RamblerPostDictationUndoChip.ChipItem("c6", "Make this sound casual and friendly")),
                    null,
                    null,
                    false,
                    null,
                    id -> {
                    },
                    null);
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            holder.measure(android.view.View.MeasureSpec.makeMeasureSpec(400, exact),
                    android.view.View.MeasureSpec.makeMeasureSpec(400, exact));
            holder.layout(0, 0, 400, 400);
            android.widget.LinearLayout overWrapper = (android.widget.LinearLayout) holder.getChildAt(0);
            android.widget.LinearLayout overCapsule =
                    overWrapper.findViewWithTag("rambler_post_ai_undo_capsule");
            android.widget.HorizontalScrollView overScroll =
                    (android.widget.HorizontalScrollView) overCapsule.getChildAt(1);
            android.widget.LinearLayout overRow = (android.widget.LinearLayout) overScroll.getChildAt(0);
            assertEquals(0, overRow.getPaddingRight());

            RamblerPostDictationUndoChip.dismiss();
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();

            // 1c. Full-width tinted child surface beats stale inflater .keyboard-header-area,
            //     and translucent .bg-chip-item-suggestion composites over barBg.
            inflater.bgColors.put(".keyboard-header-area", 0xFF282828);
            inflater.bgColors.put(".bg-chip-item-suggestion", 0x24FFFFFF);
            FrameLayout tintedHeader = new FrameLayout(themedContext);
            android.view.View tintedPill = new android.view.View(themedContext);
            android.graphics.drawable.GradientDrawable whitePill =
                    new android.graphics.drawable.GradientDrawable();
            whitePill.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
            whitePill.setColor(0xFFFFFFFF);
            tintedPill.setBackground(whitePill);
            tintedPill.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF121212));
            tintedHeader.addView(tintedPill, new FrameLayout.LayoutParams(400, 50));
            activity.setContentView(tintedHeader);
            tintedHeader.measure(android.view.View.MeasureSpec.makeMeasureSpec(400, exact),
                    android.view.View.MeasureSpec.makeMeasureSpec(50, exact));
            tintedHeader.layout(0, 0, 400, 50);

            RamblerWidgetThemeHelper.ToolbarChipPalette tintedPal =
                    RamblerWidgetThemeHelper.resolveToolbarChipColors(tintedHeader);
            assertEquals(0xFF121212, tintedPal.barBg);
            int expectedR = (255 * 0x24 + 0x12 * (255 - 0x24) + 127) / 255;
            assertTrue("Expected composited chip channel near " + expectedR + ", got "
                    + android.graphics.Color.red(tintedPal.chipBg),
                    Math.abs(android.graphics.Color.red(tintedPal.chipBg) - expectedR) <= 1);
            assertTrue("Expected neutral grey chip, got #" + Integer.toHexString(tintedPal.chipBg),
                    android.graphics.Color.red(tintedPal.chipBg) == android.graphics.Color.green(tintedPal.chipBg)
                            && android.graphics.Color.green(tintedPal.chipBg) == android.graphics.Color.blue(tintedPal.chipBg));

            // Restore inflater colors for overlay fallback assertions.
            inflater.bgColors.put(".keyboard-header-area", 0xFF121212);
            inflater.bgColors.put(".bg-chip-item-suggestion", 0xFF2B2C2F);

            // 2. Overlay fallback path (no vertical LinearLayout wrapping header).
            RamblerPostDictationUndoChip.clearForTesting();
            FrameLayout root = new FrameLayout(themedContext);
            activity.setContentView(root);
            FrameLayout ovHeader = new FrameLayout(themedContext);
            FrameLayout.LayoutParams ovHeaderLp = new FrameLayout.LayoutParams(400, 50);
            ovHeaderLp.topMargin = 200;
            root.addView(ovHeader, ovHeaderLp);

            android.view.View leftEdge = new android.view.View(themedContext);
            ovHeader.addView(leftEdge, new FrameLayout.LayoutParams(48, 50));
            android.view.View rightEdge = new android.view.View(themedContext);
            FrameLayout.LayoutParams rightLp = new FrameLayout.LayoutParams(48, 50);
            rightLp.leftMargin = 352;
            ovHeader.addView(rightEdge, rightLp);

            FrameLayout ovBody = new FrameLayout(themedContext);
            FrameLayout.LayoutParams ovBodyLp = new FrameLayout.LayoutParams(400, 300);
            ovBodyLp.topMargin = 250;
            root.addView(ovBody, ovBodyLp);

            root.measure(android.view.View.MeasureSpec.makeMeasureSpec(400, exact),
                    android.view.View.MeasureSpec.makeMeasureSpec(600, exact));
            root.layout(0, 0, 400, 600);

            RamblerPostDictationUndoChip.rememberKeyboardView(ovBody);
            RamblerPostDictationUndoChip.showActionBar(
                    themedContext,
                    Arrays.asList(
                            new RamblerPostDictationUndoChip.ChipItem("tr_french", "French"),
                            new RamblerPostDictationUndoChip.ChipItem("cp_genz", "genz"),
                            new RamblerPostDictationUndoChip.ChipItem("builtin_grammar", "Fix grammar")),
                    "cp_genz",
                    null,
                    true,
                    null,
                    id -> {
                    },
                    null);
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();

            FrameLayout content = activity.findViewById(android.R.id.content);
            android.widget.LinearLayout tray = content.findViewWithTag("rambler_post_ai_undo_chip");
            assertNotNull(tray);
            FrameLayout.LayoutParams trayLp = (FrameLayout.LayoutParams) tray.getLayoutParams();
            assertTrue("Expected tray topMargin in header band [200..210], got " + trayLp.topMargin,
                    trayLp.topMargin >= 200 && trayLp.topMargin <= 210);
            assertTrue("Expected leftMargin >= 46, got " + trayLp.leftMargin, trayLp.leftMargin >= 46);
            assertTrue("Expected right edge <= 352, got " + (trayLp.leftMargin + trayLp.width),
                    trayLp.leftMargin + trayLp.width <= 352);

            android.graphics.drawable.GradientDrawable trayBg =
                    (android.graphics.drawable.GradientDrawable) tray.getBackground();
            assertEquals(0xFF121212, trayBg.getColor().getDefaultColor());

            android.widget.HorizontalScrollView scroll =
                    (android.widget.HorizontalScrollView) tray.getChildAt(1);
            android.widget.LinearLayout row = (android.widget.LinearLayout) scroll.getChildAt(0);
            assertEquals(4, row.getChildCount());
            assertEquals(0xFF2B2C2F, rippleFillColor(row.getChildAt(1)));
            assertEquals(0xFFE3E3E3, ((android.widget.TextView) row.getChildAt(1)).getCurrentTextColor());
            assertEquals(0xFFD2E3FC, rippleFillColor(row.getChildAt(2)));
            assertEquals(0xFF181B22, ((android.widget.TextView) row.getChildAt(2)).getCurrentTextColor());
        } finally {
            RamblerPostDictationUndoChip.clearForTesting();
            RamblerWidgetThemeHelper.clearForTesting();
            RamblerFlagRuntime.clearForTesting();
            RamblerDynamicConfig.STYLED_INFLATER_BG_COLOR_METHOD = prevBgMethod;
            RamblerDynamicConfig.STYLED_INFLATER_FG_COLOR_METHOD = prevFgMethod;
        }
    }

    @Test
    @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
    public void toolbarThemeSamplingHonorsColorFilterAndCustomDraw() {
        android.app.Activity activity = org.robolectric.Robolectric
                .buildActivity(android.app.Activity.class).setup().get();
        String prevBgMethod = RamblerDynamicConfig.STYLED_INFLATER_BG_COLOR_METHOD;
        String prevFgMethod = RamblerDynamicConfig.STYLED_INFLATER_FG_COLOR_METHOD;
        RamblerWidgetThemeHelper.clearForTesting();

        try {
            RamblerDynamicConfig.STYLED_INFLATER_BG_COLOR_METHOD = "bg";
            RamblerDynamicConfig.STYLED_INFLATER_FG_COLOR_METHOD = "fg";

            RamblerEnhancementsTest.FakeStyledLayoutInflater inflater =
                    new RamblerEnhancementsTest.FakeStyledLayoutInflater();
            inflater.fgColors.put(".icon.for-header-icon", 0xFFE3E3E3);
            inflater.bgColors.put(".keyboard-header-area", 0xFF282828);
            inflater.bgColors.put(".bg-chip-item-suggestion", 0x24FFFFFF);

            Context themedContext = new android.content.ContextWrapper(activity) {
                @Override
                public Object getSystemService(String name) {
                    if (Context.LAYOUT_INFLATER_SERVICE.equals(name)) {
                        return inflater;
                    }
                    return super.getSystemService(name);
                }
            };

            int exact = android.view.View.MeasureSpec.EXACTLY;
            int expectedR = (255 * 0x24 + 0x12 * (255 - 0x24) + 127) / 255;

            // 1. ColorFilter-tinted RippleDrawable + LayerDrawable (mask at layer 0, background at layer 1).
            android.graphics.drawable.GradientDrawable innerWhite =
                    new android.graphics.drawable.GradientDrawable();
            innerWhite.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
            innerWhite.setColor(0xFFFFFFFF);
            android.graphics.drawable.LayerDrawable layerBg =
                    new android.graphics.drawable.LayerDrawable(
                            new android.graphics.drawable.Drawable[] {innerWhite});
            layerBg.setLayerInset(0, 2, 2, 2, 2);
            layerBg.setColorFilter(new android.graphics.PorterDuffColorFilter(
                    0xFF121212, android.graphics.PorterDuff.Mode.SRC_IN));
            android.graphics.drawable.GradientDrawable maskShape =
                    new android.graphics.drawable.GradientDrawable();
            maskShape.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
            maskShape.setColor(0xFFFFFFFF);
            android.graphics.drawable.RippleDrawable filteredRipple =
                    new android.graphics.drawable.RippleDrawable(
                            android.content.res.ColorStateList.valueOf(0x26FFFFFF), null, null);
            filteredRipple.addLayer(maskShape);
            filteredRipple.setId(0, android.R.id.mask);
            filteredRipple.addLayer(layerBg);
            filteredRipple.setId(1, android.R.id.background);

            FrameLayout filteredHeader = new FrameLayout(themedContext);
            android.view.View filteredBgView = new android.view.View(themedContext);
            filteredBgView.setBackground(filteredRipple);
            filteredHeader.addView(filteredBgView, new FrameLayout.LayoutParams(400, 50));
            activity.setContentView(filteredHeader);
            filteredHeader.measure(android.view.View.MeasureSpec.makeMeasureSpec(400, exact),
                    android.view.View.MeasureSpec.makeMeasureSpec(50, exact));
            filteredHeader.layout(0, 0, 400, 50);

            RamblerWidgetThemeHelper.ToolbarChipPalette filteredPal =
                    RamblerWidgetThemeHelper.resolveToolbarChipColors(filteredHeader);
            assertEquals(0xFF121212, filteredPal.barBg);
            assertTrue("Expected composited chip channel near " + expectedR + ", got "
                    + android.graphics.Color.red(filteredPal.chipBg),
                    Math.abs(android.graphics.Color.red(filteredPal.chipBg) - expectedR) <= 1);
            assertTrue("Expected neutral grey chip, got #" + Integer.toHexString(filteredPal.chipBg),
                    android.graphics.Color.red(filteredPal.chipBg) == android.graphics.Color.green(filteredPal.chipBg)
                            && android.graphics.Color.green(filteredPal.chipBg) == android.graphics.Color.blue(filteredPal.chipBg));

            // 2. Custom onDraw-only header surface via sampleViewSurfaceByDraw.
            FrameLayout customDrawHeader = new FrameLayout(themedContext) {
                @Override
                protected void onDraw(android.graphics.Canvas canvas) {
                    canvas.drawColor(0xFF1A1E24);
                }
            };
            customDrawHeader.setWillNotDraw(false);
            activity.setContentView(customDrawHeader);
            customDrawHeader.measure(android.view.View.MeasureSpec.makeMeasureSpec(400, exact),
                    android.view.View.MeasureSpec.makeMeasureSpec(50, exact));
            customDrawHeader.layout(0, 0, 400, 50);

            RamblerWidgetThemeHelper.ToolbarChipPalette drawnPal =
                    RamblerWidgetThemeHelper.resolveToolbarChipColors(customDrawHeader);
            assertEquals(0xFF1A1E24, drawnPal.barBg);

            // 3. Gboard res/upu.xml sibling .keyboard-background behind transparent header hierarchy.
            FrameLayout baseArea = new FrameLayout(themedContext);
            baseArea.setTag(".keyboard-base-area.keyboard-outline");
            android.view.View keyboardBg = new android.view.View(themedContext);
            keyboardBg.setBackground(new android.graphics.drawable.ColorDrawable(0xFF121212));
            baseArea.addView(keyboardBg, new FrameLayout.LayoutParams(400, 350));

            android.widget.LinearLayout holder = new android.widget.LinearLayout(themedContext);
            holder.setOrientation(android.widget.LinearLayout.VERTICAL);
            FrameLayout headerHolder = new FrameLayout(themedContext);
            FrameLayout transparentHeader = new FrameLayout(themedContext);
            headerHolder.addView(transparentHeader, new FrameLayout.LayoutParams(400, 50));
            holder.addView(headerHolder, new android.widget.LinearLayout.LayoutParams(400, 50));
            FrameLayout bodyHolder = new FrameLayout(themedContext);
            holder.addView(bodyHolder, new android.widget.LinearLayout.LayoutParams(400, 300));
            baseArea.addView(holder, new FrameLayout.LayoutParams(400, 350));

            activity.setContentView(baseArea);
            baseArea.measure(android.view.View.MeasureSpec.makeMeasureSpec(400, exact),
                    android.view.View.MeasureSpec.makeMeasureSpec(350, exact));
            baseArea.layout(0, 0, 400, 350);

            RamblerWidgetThemeHelper.ToolbarChipPalette siblingPal =
                    RamblerWidgetThemeHelper.resolveToolbarChipColors(transparentHeader);
            assertEquals(0xFF121212, siblingPal.barBg);
            assertTrue("Expected composited chip channel near " + expectedR + ", got "
                    + android.graphics.Color.red(siblingPal.chipBg),
                    Math.abs(android.graphics.Color.red(siblingPal.chipBg) - expectedR) <= 1);
            assertTrue("Expected neutral grey chip, got #" + Integer.toHexString(siblingPal.chipBg),
                    android.graphics.Color.red(siblingPal.chipBg) == android.graphics.Color.green(siblingPal.chipBg)
                            && android.graphics.Color.green(siblingPal.chipBg) == android.graphics.Color.blue(siblingPal.chipBg));

            // 4. Translucent dark-glass surface (0x801E1E1E) composites over Color.BLACK -> ~0xFF0F0F0F,
            //    while stackedBarBg/stackedChipBg preserve raw translucent ARGB for HWUI parity.
            inflater.bgColors.put(".keyboard-header-area", 0xFF1E1E1E);
            inflater.bgColors.put(".bg-chip-item-suggestion", 0x1AFFFFFF);
            FrameLayout translucentHeader = new FrameLayout(themedContext);
            translucentHeader.setBackground(new android.graphics.drawable.ColorDrawable(0x801E1E1E));
            activity.setContentView(translucentHeader);
            translucentHeader.measure(android.view.View.MeasureSpec.makeMeasureSpec(400, exact),
                    android.view.View.MeasureSpec.makeMeasureSpec(50, exact));
            translucentHeader.layout(0, 0, 400, 50);

            RamblerWidgetThemeHelper.ToolbarChipPalette translucentPal =
                    RamblerWidgetThemeHelper.resolveToolbarChipColors(translucentHeader);
            assertTrue("Expected composited translucent bar near 0xFF0F0F0F, got #"
                    + Integer.toHexString(translucentPal.barBg),
                    Math.abs(android.graphics.Color.red(translucentPal.barBg) - 0x0F) <= 1
                            && Math.abs(android.graphics.Color.green(translucentPal.barBg) - 0x0F) <= 1
                            && Math.abs(android.graphics.Color.blue(translucentPal.barBg) - 0x0F) <= 1);
            assertEquals(0x80, android.graphics.Color.alpha(translucentPal.stackedBarBg));
            assertTrue("Expected raw translucent stackedBarBg RGB near 0x1E, got #"
                    + Integer.toHexString(translucentPal.stackedBarBg),
                    Math.abs(android.graphics.Color.red(translucentPal.stackedBarBg) - 0x1E) <= 1
                            && Math.abs(android.graphics.Color.green(translucentPal.stackedBarBg) - 0x1E) <= 1
                            && Math.abs(android.graphics.Color.blue(translucentPal.stackedBarBg) - 0x1E) <= 1);
            assertEquals(0xFF, android.graphics.Color.alpha(translucentPal.chipBg));
            assertEquals(0x1AFFFFFF, translucentPal.stackedChipBg);

            // 5. Deeply nested live Undo chip at depth 8 (matching res/a4X.xml -> res/Y-P.xml).
            inflater.bgColors.put(".bg-chip-item-suggestion", 0xFF2B2C2F);
            FrameLayout deepHeader = new FrameLayout(themedContext);
            deepHeader.setBackground(new android.graphics.drawable.ColorDrawable(0xFF121212));
            FrameLayout cursor = deepHeader;
            for (int d = 0; d < 7; d++) {
                FrameLayout next = new FrameLayout(themedContext);
                cursor.addView(next, new FrameLayout.LayoutParams(400, 50));
                cursor = next;
            }
            android.view.View deepUndoChip = new android.view.View(themedContext);
            android.graphics.drawable.GradientDrawable deepChipBg =
                    new android.graphics.drawable.GradientDrawable();
            deepChipBg.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
            deepChipBg.setColor(0xFF232427);
            deepUndoChip.setBackground(deepChipBg);
            cursor.addView(deepUndoChip, new FrameLayout.LayoutParams(80, 34));
            activity.setContentView(deepHeader);
            deepHeader.measure(android.view.View.MeasureSpec.makeMeasureSpec(400, exact),
                    android.view.View.MeasureSpec.makeMeasureSpec(50, exact));
            deepHeader.layout(0, 0, 400, 50);

            RamblerWidgetThemeHelper.ToolbarChipPalette deepPal =
                    RamblerWidgetThemeHelper.resolveToolbarChipColors(deepHeader);
            assertEquals(0xFF232427, deepPal.chipBg);
            assertEquals(0xFF121212, deepPal.stackedBarBg);
            assertEquals(0xFF232427, deepPal.stackedChipBg);
        } finally {
            RamblerWidgetThemeHelper.clearForTesting();
            RamblerDynamicConfig.STYLED_INFLATER_BG_COLOR_METHOD = prevBgMethod;
            RamblerDynamicConfig.STYLED_INFLATER_FG_COLOR_METHOD = prevFgMethod;
        }
    }

    private static int rippleFillColor(android.view.View view) {
        android.graphics.drawable.RippleDrawable rd =
                (android.graphics.drawable.RippleDrawable) view.getBackground();
        android.graphics.drawable.GradientDrawable gd =
                (android.graphics.drawable.GradientDrawable) rd.getDrawable(0);
        return gd.getColor().getDefaultColor();
    }

    @Test
    public void onDemandActionChipsFullBoxMidCursorAndLongDocFallbackWork() {
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(
                new RamblerWritingToolsByokClient.Config(
                        true,
                        RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                        "sk-test-secret",
                        RamblerWritingToolsByokClient.GROQ_BASE_URL,
                        RamblerWritingToolsByokClient.GROQ_DEFAULT_MODEL));
        RamblerEnhancementsSettings.writePostActionChipsEnabled(context, true);
        RamblerEnhancementsSettings.writePostActionChipsMode(
                context, RamblerEnhancementsSettings.POST_ACTION_CHIPS_MODE_AUTO);
        RamblerPostDictationByok.writeActionChips(
                context,
                Collections.singletonList(
                        new RamblerPostDictationByok.ActionChip(
                                "tr_french",
                                RamblerPostDictationByok.ActionChip.KIND_TRANSLATE,
                                "French",
                                "French")));

        EditorInfo editor = new EditorInfo();
        editor.packageName = "com.whatsapp";
        editor.fieldId = 90;
        editor.inputType = InputType.TYPE_CLASS_TEXT;

        AtomicReference<String> before = new AtomicReference<>("First sentence. Second sentence.");
        AtomicReference<String> after = new AtomicReference<>(" Trailing note.");
        List<String> sentMessages = new ArrayList<>();

        RamblerPostDictationByok.EditorBridge bridge = new RamblerPostDictationByok.EditorBridge() {
            @Override
            public String readTextBeforeCursor(Object pcn, int length) {
                return before.get();
            }

            @Override
            public boolean replaceBeforeCursor(Object pcn, int deleteCount, String replacement) {
                return replaceSurrounding(pcn, deleteCount, 0, replacement);
            }

            @Override
            public RamblerPostDictationByok.FullSurrounding readFullSurrounding(Object pcn, int maxLength) {
                return new RamblerPostDictationByok.FullSurrounding(before.get(), after.get());
            }

            @Override
            public boolean replaceSurrounding(
                    Object pcn, int deleteBefore, int deleteAfter, String replacement) {
                String b = before.get();
                String a = after.get();
                if (deleteBefore < 0 || deleteBefore > b.length()
                        || deleteAfter < 0 || deleteAfter > a.length()) {
                    return false;
                }
                before.set(b.substring(0, b.length() - deleteBefore) + replacement);
                after.set(a.substring(deleteAfter));
                return true;
            }

            @Override
            public void dispatchAction(Object pcn, int imeAction) {
            }
        };

        RamblerPostDictationByok.setOverridesForTesting(
                (cfg, task) -> {
                    sentMessages.add(task.userMessage);
                    if (task.userMessage.startsWith("First sentence.")) {
                        return RamblerWritingToolsByokClient.CallResult.ok(
                                "Premiere phrase. Deuxieme phrase. Note finale.", 200, 50);
                    }
                    return RamblerWritingToolsByokClient.CallResult.ok("derniere phrase.", 200, 40);
                },
                bridge,
                (ctx, msg) -> {
                },
                true);

        // 1. Multi-commit with cursor mid-box -> sends whole box, replaces before + after, reverts all.
        assertFalse(RamblerPostDictationByok.maybeRunAsync(
                context, new Object(), editor, "com.whatsapp", "Second sentence.", 0));
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, "tr_french"));
        assertEquals("First sentence. Second sentence. Trailing note.", sentMessages.get(0));
        assertEquals("Premiere phrase. Deuxieme phrase. Note finale.", before.get());
        assertEquals("", after.get());

        assertTrue(RamblerPostDictationByok.triggerActionChip(context, null));
        assertEquals("First sentence. Second sentence. Trailing note.", before.get());
        assertEquals("", after.get());

        // 2. Long-document safety guard (> 2,500 chars) -> falls back to last dictation only.
        String longPrefix = "a".repeat(2600);
        before.set(longPrefix + "last sentence.");
        after.set("");
        assertFalse(RamblerPostDictationByok.maybeRunAsync(
                context, new Object(), editor, "com.whatsapp", "last sentence.", 0));
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, "tr_french"));
        assertEquals("last sentence.", sentMessages.get(1));
        assertEquals(longPrefix + "derniere phrase.", before.get());
    }

    @Test
    public void actionChipsBackupAndFilteringWork() {
        RamblerPostDictationByok.writeCustomPrompts(
                context,
                Arrays.asList(
                        new RamblerPostDictationByok.CustomPrompt(
                                "cp_on", "Bullets", "Use bullets", "", Collections.emptyList(), true),
                        new RamblerPostDictationByok.CustomPrompt(
                                "cp_off", "Paused", "Should drop", "", Collections.emptyList(), false)));

        // Raw JSON with deleted prompt, disabled prompt, and 7 valid items -> filtered and capped at 6.
        String raw = "["
                + "{\"id\":\"cp_del\",\"kind\":\"custom_prompt\",\"label\":\"Deleted\",\"value\":\"missing\"},"
                + "{\"id\":\"cp_dis\",\"kind\":\"custom_prompt\",\"label\":\"Paused\",\"value\":\"cp_off\"},"
                + "{\"id\":\"tr_french\",\"kind\":\"translate\",\"label\":\"French\",\"value\":\"French\"},"
                + "{\"id\":\"cp_keep\",\"kind\":\"custom_prompt\",\"label\":\"Old\",\"value\":\"cp_on\"},"
                + "{\"id\":\"builtin_polish\",\"kind\":\"inline_prompt\",\"label\":\"Polish\",\"value\":\"Polish it\"},"
                + "{\"id\":\"builtin_shorten\",\"kind\":\"inline_prompt\",\"label\":\"Shorten\",\"value\":\"Shorten it\"},"
                + "{\"id\":\"builtin_professional\",\"kind\":\"inline_prompt\",\"label\":\"Professional\",\"value\":\"Pro\"},"
                + "{\"id\":\"builtin_casual\",\"kind\":\"inline_prompt\",\"label\":\"Casual\",\"value\":\"Casual\"},"
                + "{\"id\":\"builtin_grammar\",\"kind\":\"inline_prompt\",\"label\":\"Fix grammar\",\"value\":\"Grammar\"}"
                + "]";
        RamblerEnhancementsSettings.preferencesOrNull(context)
                .edit()
                .putString(RamblerPostDictationByok.PREF_KEY_POST_ACTION_CHIPS_JSON, raw)
                .commit();

        List<RamblerPostDictationByok.ActionChip> effective =
                RamblerPostDictationByok.resolveEffectiveActionChips(context);
        assertEquals(RamblerPostDictationByok.MAX_ACTION_CHIPS, effective.size());
        assertEquals(6, effective.size());
        assertEquals("tr_french", effective.get(0).id);
        assertEquals("cp_keep", effective.get(1).id);
        assertEquals("Bullets", effective.get(1).label);
        assertEquals(RamblerPostDictationByok.CHIP_BUILTIN_POLISH, effective.get(2).id);
        assertEquals(RamblerPostDictationByok.CHIP_BUILTIN_SHORTEN, effective.get(3).id);
        assertEquals(RamblerPostDictationByok.CHIP_BUILTIN_PROFESSIONAL, effective.get(4).id);
        assertEquals(RamblerPostDictationByok.CHIP_BUILTIN_CASUAL, effective.get(5).id);

        // Backup round-trip preserves enabled flag and pinned chips without leaking secrets.
        RamblerEnhancementsSettings.writePostActionChipsEnabled(context, true);
        RamblerPostDictationByok.writeActionChips(context, effective);
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(
                new RamblerWritingToolsByokClient.Config(
                        true,
                        RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                        "sk-secret-do-not-export",
                        RamblerWritingToolsByokClient.GROQ_BASE_URL,
                        RamblerWritingToolsByokClient.GROQ_DEFAULT_MODEL));

        String backup = RamblerBackupManager.exportJson(context);
        assertFalse(backup.contains("sk-secret-do-not-export"));
        assertTrue(backup.contains("\"postActionChipsEnabled\": true"));
        assertTrue(backup.contains("\"postActionChips\""));

        RamblerEnhancementsSettings.writePostActionChipsEnabled(context, false);
        RamblerPostDictationByok.writeActionChips(context, Collections.emptyList());

        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(context, backup);
        assertTrue(res.success);
        assertTrue(RamblerEnhancementsSettings.readPostActionChipsEnabled(context));
        List<RamblerPostDictationByok.ActionChip> restored =
                RamblerPostDictationByok.readActionChips(context);
        assertEquals(6, restored.size());
        assertEquals("tr_french", restored.get(0).id);
        assertEquals("cp_keep", restored.get(1).id);
        assertEquals(RamblerPostDictationByok.CHIP_BUILTIN_CASUAL, restored.get(5).id);
    }

    // ---- Test fakes ----

    enum FakeAction {
        LONG_PRESS
    }

    enum FakeUiState {
        IDLING,
        LISTENING,
        PROCESSING
    }

    @Test
    public void postDictationUndoPingPongAndGuardsWork() {
        RamblerEnhancementsSettings.writeVoiceTranslateEnabled(context, true);
        RamblerEnhancementsSettings.writeVoiceTranslateDefaultLang(context, "English");
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(
                new RamblerWritingToolsByokClient.Config(
                        true,
                        RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                        "sk-test-secret",
                        RamblerWritingToolsByokClient.GROQ_BASE_URL,
                        RamblerWritingToolsByokClient.GROQ_DEFAULT_MODEL));

        EditorInfo editor = new EditorInfo();
        editor.packageName = "com.whatsapp";
        editor.fieldId = 42;
        editor.inputType = EditorInfo.TYPE_CLASS_TEXT;

        AtomicReference<String> buffer = new AtomicReference<>("Hi, kal milte hain ");
        RamblerPostDictationByok.EditorBridge bridge = new RamblerPostDictationByok.EditorBridge() {
            @Override
            public String readTextBeforeCursor(Object pcn, int length) {
                return buffer.get();
            }

            @Override
            public boolean replaceBeforeCursor(Object pcn, int deleteCount, String replacement) {
                String cur = buffer.get();
                if (deleteCount <= 0 || deleteCount > cur.length()) {
                    return false;
                }
                buffer.set(cur.substring(0, cur.length() - deleteCount) + replacement);
                return true;
            }

            @Override
            public void dispatchAction(Object pcn, int imeAction) {
            }
        };
        RamblerPostDictationByok.setOverridesForTesting(
                (cfg, task) -> RamblerWritingToolsByokClient.CallResult.ok("Let's meet tomorrow", 120, 90),
                bridge,
                (ctx, msg) -> {
                },
                true);

        // 1. Voice Send (deferredImeAction != 0) must not arm undo.
        assertTrue(RamblerPostDictationByok.maybeRunAsync(
                context, new Object(), editor, "com.whatsapp", "kal milte hain", EditorInfo.IME_ACTION_SEND));
        assertFalse(RamblerPostDictationByok.hasPendingUndo());

        // 2. Normal dictation arms undo and ping-pongs exact original <-> AI text.
        buffer.set("Hi, kal milte hain ");
        assertTrue(RamblerPostDictationByok.maybeRunAsync(
                context, new Object(), editor, "com.whatsapp", "kal milte hain", 0));
        assertEquals("Hi, Let's meet tomorrow", buffer.get());
        assertTrue(RamblerPostDictationByok.hasPendingUndo());

        assertTrue(RamblerPostDictationByok.toggleLastSwap(context));
        assertEquals("Hi, kal milte hain ", buffer.get());
        assertTrue(RamblerPostDictationByok.hasPendingUndo());

        assertTrue(RamblerPostDictationByok.toggleLastSwap(context));
        assertEquals("Hi, Let's meet tomorrow", buffer.get());
        assertTrue(RamblerPostDictationByok.hasPendingUndo());

        // 3. User edits text -> undo refuses to overwrite and clears itself.
        buffer.set("Hi, Let's meet tomorrow afternoon");
        assertFalse(RamblerPostDictationByok.toggleLastSwap(context));
        assertEquals("Hi, Let's meet tomorrow afternoon", buffer.get());
        assertFalse(RamblerPostDictationByok.hasPendingUndo());

        // 4. Switching to a different editor field clears pending undo.
        buffer.set("kal milte hain");
        assertTrue(RamblerPostDictationByok.maybeRunAsync(
                context, new Object(), editor, "com.whatsapp", "kal milte hain", 0));
        assertTrue(RamblerPostDictationByok.hasPendingUndo());
        EditorInfo other = new EditorInfo();
        other.packageName = "org.telegram.messenger";
        other.fieldId = 99;
        RamblerPostDictationByok.onFieldChanged(other);
        assertFalse(RamblerPostDictationByok.hasPendingUndo());
    }

    @Test
    public void pauseResumeHelpersAndDefaultSettingWork() {
        RamblerEnhancementsSettings.preferencesOrNull(context)
                .edit()
                .remove(RamblerEnhancementsSettings.PREF_KEY_PAUSE_RESUME_ENABLED)
                .commit();
        assertTrue(RamblerEnhancementsSettings.readPauseResumeEnabled(context));
        // Someone who turned it off keeps it off
        assertTrue(RamblerEnhancementsSettings.writePauseResumeEnabled(context, false));
        assertFalse(RamblerEnhancementsSettings.readPauseResumeEnabled(context));
        assertTrue(RamblerEnhancementsSettings.writePauseResumeEnabled(context, true));
        assertTrue(RamblerEnhancementsSettings.readPauseResumeEnabled(context));

        assertEquals("00:00", RamblerPauseResumeRuntime.formatDuration(0L));
        assertEquals("00:14", RamblerPauseResumeRuntime.formatDuration(14_900L));
        assertEquals("01:05", RamblerPauseResumeRuntime.formatDuration(65_000L));

        // 1. Normal sentence join.
        assertEquals(
                "First sentence. Second sentence.",
                RamblerPauseResumeRuntime.joinSegments(
                        Arrays.asList("First sentence.", "Second sentence."), null));

        // 2. Mid-sentence dangling connector strips period and lowercases ordinary next word.
        assertEquals(
                "I wanted to ask you about the meeting tomorrow.",
                RamblerPauseResumeRuntime.joinSegments(
                        Arrays.asList("I wanted to ask you about.", "The meeting tomorrow."), null));

        // 3. Preserve "I", contractions, and acronyms after dangling connector.
        assertEquals(
                "I think that I'm ready.",
                RamblerPauseResumeRuntime.joinSegments(
                        Arrays.asList("I think that.", "I'm ready."), null));
        assertEquals(
                "Please check the API response.",
                RamblerPauseResumeRuntime.joinSegments(
                        Arrays.asList("Please check the.", "API response."), null));

        // 4. Preserve ellipses and dotted abbreviations.
        assertEquals(
                "Wait... Done.",
                RamblerPauseResumeRuntime.joinSegments(
                        Arrays.asList("Wait...", "Done."), null));
        assertEquals(
                "Meet Dr. Smith.",
                RamblerPauseResumeRuntime.joinSegments(
                        Arrays.asList("Meet Dr.", "Smith."), null));

        // 5. Append-only OFF prefix deduplication.
        assertEquals(
                "Hello how are you. I am fine.",
                RamblerPauseResumeRuntime.joinSegments(
                        Arrays.asList("Hello how are you.", "Hello I am fine."), "Hello "));

        // 6. Swipe-right gesture evaluation returns ARMED_PAUSE.
        assertEquals(
                RamblerSpacebarGestureOverlay.ARMED_PAUSE,
                RamblerSpacebarTrigger.evaluateArmedGesture(0f, 10f, 90f, 70f, 55f, 70f));
        assertEquals(
                RamblerSpacebarGestureOverlay.ARMED_CANCEL,
                RamblerSpacebarTrigger.evaluateArmedGesture(90f, 0f, 0f, 70f, 55f, 70f));
        assertEquals(
                RamblerSpacebarGestureOverlay.ARMED_LOCK,
                RamblerSpacebarTrigger.evaluateArmedGesture(0f, 70f, 0f, 70f, 55f, 70f));
    }

    @Test
    public void pauseResumeLiveSegmentStateMachineWorks() {
        RamblerPauseResumeRuntime.resetForTesting();
        RamblerPauseResumeRuntime.setClockForTesting(() -> nowElapsedMs);

        AtomicInteger stopCalls = new AtomicInteger();
        AtomicReference<Object> deliveredResult = new AtomicReference<>();
        AtomicReference<String> deliveredJoined = new AtomicReference<>();

        RamblerRotationRuntime.Host host = new RamblerRotationRuntime.Host() {
            @Override
            public Enum<?> ramblerRotationUiState() {
                return FakeUiState.LISTENING;
            }

            @Override
            public boolean ramblerRotationStop() {
                stopCalls.incrementAndGet();
                return true;
            }

            @Override
            public void ramblerRotationFinish(boolean delayed) {
            }

            @Override
            public String ramblerRotationText(Object result) {
                return result == null ? null : result.toString();
            }

            @Override
            public void ramblerRotationDeliver(Object result, Object mode, String extra) {
                deliveredResult.set(result);
                deliveredJoined.set(RamblerPauseResumeRuntime.consumeAndJoinWithFinal(
                        result.toString(), null));
            }
        };

        // Pause -> captures Segment 1 quietly without delivering early.
        RamblerPauseResumeRuntime.onListeningStarted();
        nowElapsedMs += 4000L;
        assertTrue(RamblerPauseResumeRuntime.pauseFromHost(context, host));
        assertEquals(1, stopCalls.get());
        assertEquals(RamblerPauseResumeRuntime.State.PAUSING_SEGMENT, RamblerPauseResumeRuntime.getState());
        assertTrue(RamblerRotationRuntime.onVoiceText(host, "I wanted to ask about.", null, null));
        assertEquals(RamblerPauseResumeRuntime.State.PAUSED, RamblerPauseResumeRuntime.getState());
        assertEquals(4000L, RamblerPauseResumeRuntime.currentElapsedSpeakingMs());
        assertNull(deliveredResult.get());

        // Second pause captures empty silence -> must NOT overwrite lastResult or lose Segment 1.
        assertTrue(RamblerPauseResumeRuntime.pauseFromHost(context, host));
        assertTrue(RamblerRotationRuntime.onVoiceText(host, "   ", null, null));
        assertEquals(RamblerPauseResumeRuntime.State.PAUSED, RamblerPauseResumeRuntime.getState());

        // Finish while paused delivers immediately via ramblerRotationDeliver.
        RamblerPauseResumeRuntime.finishAndCommit(context);
        assertEquals(RamblerPauseResumeRuntime.State.IDLE, RamblerPauseResumeRuntime.getState());
        assertEquals("I wanted to ask about.", deliveredResult.get());
        assertEquals("I wanted to ask about.", deliveredJoined.get());

        // Pause -> Resume -> Live Finish joins both segments once and resets to IDLE.
        RamblerPauseResumeRuntime.onListeningStarted();
        assertTrue(RamblerPauseResumeRuntime.pauseFromHost(context, host));
        assertTrue(RamblerRotationRuntime.onVoiceText(host, "I wanted to ask about.", null, null));
        assertEquals(RamblerPauseResumeRuntime.State.PAUSED, RamblerPauseResumeRuntime.getState());
        // Simulate entering RESUMED_LISTENING via resumeLiveSession fallback with active fake agentic.
        FakeAgentic fakeAgentic = new FakeAgentic();
        String prevClass = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS;
        String prevActive = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD;
        String prevTrigger = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD;
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = FakeAgentic.class.getName();
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = "isActive";
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD = "trigger";
        try {
            RamblerSpacebarTrigger.onAgenticExtensionCreated(fakeAgentic);
            assertTrue(RamblerPauseResumeRuntime.resumeLiveSession(context));
        } finally {
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = prevClass;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = prevActive;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD = prevTrigger;
        }
        assertEquals(1, fakeAgentic.triggerCount);
        assertEquals(RamblerPauseResumeRuntime.State.RESUMED_LISTENING, RamblerPauseResumeRuntime.getState());
        assertTrue(RamblerPauseResumeRuntime.hasPendingJoinSegments());
        assertEquals(
                "I wanted to ask about the schedule.",
                RamblerPauseResumeRuntime.consumeAndJoinWithFinal("The schedule.", null));
        assertEquals(RamblerPauseResumeRuntime.State.IDLE, RamblerPauseResumeRuntime.getState());
        assertFalse(RamblerPauseResumeRuntime.hasPendingJoinSegments());

        // Cancel discards buffered segments cleanly.
        RamblerPauseResumeRuntime.onListeningStarted();
        assertTrue(RamblerPauseResumeRuntime.pauseFromHost(context, host));
        assertTrue(RamblerRotationRuntime.onVoiceText(host, "Draft to discard", null, null));
        RamblerPauseResumeRuntime.cancelAndDiscard();
        assertEquals(RamblerPauseResumeRuntime.State.IDLE, RamblerPauseResumeRuntime.getState());
        assertFalse(RamblerPauseResumeRuntime.hasPendingJoinSegments());
    }

    private enum VoiceError {
        RECOGNITION_NETWORK_ERROR,
        EMPTY_RESULT
    }

    private static void voiceError(VoiceError reason) {
        RamblerDictationStats.onVoiceErrorBegin(reason);
        RamblerDictationStats.onVoiceErrorFinished();
    }

    private FakeHostAgentic pausedAfter(String words) {
        RamblerPauseResumeRuntime.resetForTesting();
        RamblerDictationStats.clearForTesting();
        FakeHostAgentic host = new FakeHostAgentic();
        RamblerDictationStats.onVoiceStart();
        assertTrue(RamblerPauseResumeRuntime.pauseFromHost(context, host));
        if (words != null) {
            assertTrue(RamblerRotationRuntime.onVoiceText(host, words, null, null));
        }
        return host;
    }

    private static void runDelayed() {
        org.robolectric.shadows.ShadowLooper.idleMainLooper(
                2 * RamblerPauseResumeRuntime.RETURN_TO_PAUSED_DELAY_MS, TimeUnit.MILLISECONDS);
    }

    @Test
    public void pausedWordsSurviveAnotherTextField() {
        pausedAfter("First part.");
        RamblerPauseResumeRuntime.onFieldLeft();
        RamblerPauseResumeRuntime.onFieldChanged();
        assertEquals(RamblerPauseResumeRuntime.State.PAUSED, RamblerPauseResumeRuntime.getState());

        // Resumed there, then left again before saying anything that could be used.
        assertTrue(RamblerPauseResumeRuntime.prepareResumeForExternalTrigger());
        RamblerDictationStats.onVoiceStart();
        RamblerPauseResumeRuntime.onFieldLeft();
        RamblerDictationStats.onVoiceAbort();
        runDelayed();
        assertEquals(RamblerPauseResumeRuntime.State.PAUSED, RamblerPauseResumeRuntime.getState());

        // Gboard's own cancel button drops everything, so nothing turns up in the next dictation.
        assertTrue(RamblerPauseResumeRuntime.prepareResumeForExternalTrigger());
        RamblerPauseResumeRuntime.onListeningStarted();
        RamblerDictationStats.onVoiceAbort();
        runDelayed();
        assertEquals(RamblerPauseResumeRuntime.State.IDLE, RamblerPauseResumeRuntime.getState());
        assertFalse(RamblerPauseResumeRuntime.hasPendingJoinSegments());
    }

    @Test
    public void failedPauseLeavesTheRetryToGboardAndJoinsItsWords() {
        // Nothing earlier: Gboard's retry inserts the words like any other dictation.
        pausedAfter(null);
        voiceError(VoiceError.RECOGNITION_NETWORK_ERROR);
        assertEquals(RamblerPauseResumeRuntime.State.IDLE, RamblerPauseResumeRuntime.getState());

        FakeHostAgentic host = pausedAfter("First part.");
        assertTrue(RamblerPauseResumeRuntime.prepareResumeForExternalTrigger());
        RamblerDictationStats.onVoiceStart();
        assertTrue(RamblerPauseResumeRuntime.pauseFromHost(context, host));
        voiceError(VoiceError.RECOGNITION_NETWORK_ERROR);
        assertFalse(RamblerPauseResumeRuntime.isPausedOrPausing());
        assertEquals("First part. Second part.",
                RamblerPauseResumeRuntime.consumeAndJoinWithFinal("Second part.", null));
        assertEquals(RamblerPauseResumeRuntime.State.IDLE, RamblerPauseResumeRuntime.getState());
    }

    @Test
    public void sayingNothingAfterResumingGoesBackToPaused() {
        pausedAfter("First part.");
        assertTrue(RamblerPauseResumeRuntime.prepareResumeForExternalTrigger());
        RamblerDictationStats.onVoiceStart();
        voiceError(VoiceError.EMPTY_RESULT);
        assertEquals(RamblerPauseResumeRuntime.State.PAUSED, RamblerPauseResumeRuntime.getState());

        assertTrue(RamblerPauseResumeRuntime.prepareResumeForExternalTrigger());
        RamblerDictationStats.onVoiceStart();
        RamblerDictationStats.onVoiceStop();
        runDelayed();
        assertEquals(RamblerPauseResumeRuntime.State.PAUSED, RamblerPauseResumeRuntime.getState());
    }

    @Test
    public void slowPausedPartIsStillAdded() {
        FakeHostAgentic host = pausedAfter(null);
        org.robolectric.shadows.ShadowLooper.idleMainLooper(
                RamblerPauseResumeRuntime.PAUSE_CAPTURE_TIMEOUT_MS + 1, TimeUnit.MILLISECONDS);
        assertEquals(RamblerPauseResumeRuntime.State.PAUSED, RamblerPauseResumeRuntime.getState());
        assertTrue(RamblerRotationRuntime.onVoiceText(host, "Slow part.", null, null));
        assertFalse(RamblerRotationRuntime.onVoiceText(host, "Something else.", null, null));
        RamblerPauseResumeRuntime.finishAndCommit(context);
        assertEquals("Slow part.", host.deliveredJoined);
    }

    @Test
    public void wordsGboardDidNotInsertStayPaused() {
        FakeHostAgentic host = pausedAfter("First part.");
        host.refuseDelivery = true;
        RamblerPauseResumeRuntime.finishAndCommit(context);
        assertEquals(RamblerPauseResumeRuntime.State.PAUSED, RamblerPauseResumeRuntime.getState());
        host.refuseDelivery = false;
        RamblerPauseResumeRuntime.finishAndCommit(context);
        assertEquals("First part.", host.deliveredJoined);
        assertEquals(RamblerPauseResumeRuntime.State.IDLE, RamblerPauseResumeRuntime.getState());
    }

    @Test
    public void spacebarResumeAfterPausePreservesBufferedSegment() {
        RamblerPauseResumeRuntime.resetForTesting();
        RamblerPauseResumeRuntime.setClockForTesting(() -> nowElapsedMs);

        FakeAgentic fakeAgentic = new FakeAgentic();
        FakeLangPicker picker = new FakeLangPicker(context);
        String prevGetKey = RamblerDynamicConfig.SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD;
        String prevAction = RamblerDynamicConfig.SPACEBAR_LP_EVENT_ACTION_FIELD;
        String prevCode = RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_CODE_FIELD;
        String prevData = RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_DATA_FIELD;
        String prevExtCtx = RamblerDynamicConfig.SPACEBAR_LP_EXT_GET_CONTEXT_METHOD;
        String prevClass = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS;
        String prevActive = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD;
        String prevTrigger = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD;
        String prevUiField = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD;
        String prevUiState = RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD;
        boolean prevFeature = RamblerDynamicConfig.FEATURE_PAUSE_RESUME;

        RamblerDynamicConfig.SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD = "getKeyData";
        RamblerDynamicConfig.SPACEBAR_LP_EVENT_ACTION_FIELD = "action";
        RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_CODE_FIELD = "code";
        RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_DATA_FIELD = "data";
        RamblerDynamicConfig.SPACEBAR_LP_EXT_GET_CONTEXT_METHOD = "getContext";
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = FakeAgentic.class.getName();
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = "isActive";
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD = "trigger";
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD = "uiManager";
        RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD = "getState";
        RamblerDynamicConfig.FEATURE_PAUSE_RESUME = true;
        RamblerEnhancementsSettings.writePauseResumeEnabled(context, true);

        RamblerRotationRuntime.Host host = new RamblerRotationRuntime.Host() {
            @Override
            public Enum<?> ramblerRotationUiState() {
                return FakeUiState.LISTENING;
            }

            @Override
            public boolean ramblerRotationStop() {
                return true;
            }

            @Override
            public void ramblerRotationFinish(boolean delayed) {
            }

            @Override
            public String ramblerRotationText(Object result) {
                return result == null ? null : result.toString();
            }

            @Override
            public void ramblerRotationDeliver(Object result, Object mode, String extra) {
            }
        };

        try {
            RamblerSpacebarTrigger.onAgenticExtensionCreated(fakeAgentic);

            // 1. Pause Segment 1 -> resume via Spacebar hold -> join preserves Segment 1.
            RamblerPauseResumeRuntime.onListeningStarted();
            assertTrue(RamblerPauseResumeRuntime.pauseFromHost(context, host));
            assertTrue(RamblerRotationRuntime.onVoiceText(host, "First part about.", null, null));
            assertEquals(RamblerPauseResumeRuntime.State.PAUSED, RamblerPauseResumeRuntime.getState());

            assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(picker, new FakeEvent(-10022, "space")));
            assertEquals(1, fakeAgentic.triggerCount);
            assertEquals(RamblerPauseResumeRuntime.State.RESUMED_LISTENING, RamblerPauseResumeRuntime.getState());
            assertTrue(RamblerPauseResumeRuntime.hasPendingJoinSegments());
            assertEquals(
                    "First part about the second part.",
                    RamblerPauseResumeRuntime.consumeAndJoinWithFinal("The second part.", null));
            assertEquals(RamblerPauseResumeRuntime.State.IDLE, RamblerPauseResumeRuntime.getState());

            // 2. While PAUSING_SEGMENT, Spacebar hold queues resume without aborting Segment 1.
            RamblerPauseResumeRuntime.onListeningStarted();
            assertTrue(RamblerPauseResumeRuntime.pauseFromHost(context, host));
            assertEquals(RamblerPauseResumeRuntime.State.PAUSING_SEGMENT, RamblerPauseResumeRuntime.getState());
            assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(picker, new FakeEvent(-10022, "space")));
            assertTrue(RamblerRotationRuntime.onVoiceText(host, "Queued part.", null, null));
            assertEquals(RamblerPauseResumeRuntime.State.PAUSED, RamblerPauseResumeRuntime.getState());

            // 3. RamblerPauseButton.update on LISTENING preserves buffered segment instead of discarding.
            FrameLayout root = new FrameLayout(context);
            android.view.View rightAnchor = new android.view.View(context);
            rightAnchor.setId(0x7f0b1234);
            root.addView(rightAnchor);
            RamblerPauseButton.update(root, null, 0, 0x7f0b1234, FakeUiState.LISTENING);
            assertEquals(RamblerPauseResumeRuntime.State.RESUMED_LISTENING, RamblerPauseResumeRuntime.getState());
            assertTrue(RamblerPauseResumeRuntime.hasPendingJoinSegments());
            assertEquals(
                    "Queued part. Final part.",
                    RamblerPauseResumeRuntime.consumeAndJoinWithFinal("Final part.", null));
        } finally {
            RamblerDynamicConfig.SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD = prevGetKey;
            RamblerDynamicConfig.SPACEBAR_LP_EVENT_ACTION_FIELD = prevAction;
            RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_CODE_FIELD = prevCode;
            RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_DATA_FIELD = prevData;
            RamblerDynamicConfig.SPACEBAR_LP_EXT_GET_CONTEXT_METHOD = prevExtCtx;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = prevClass;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = prevActive;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD = prevTrigger;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD = prevUiField;
            RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD = prevUiState;
            RamblerDynamicConfig.FEATURE_PAUSE_RESUME = prevFeature;
        }
    }

    @Test
    public void pauseResumeHapticsAreDeduplicatedAndSuppressFalseError() {
        RamblerPauseResumeRuntime.resetForTesting();
        RamblerDictationStats.clearForTesting();
        RamblerFlagRuntime.seedApplicationContext(context);
        RamblerEnhancementsSettings.writeDictationHapticsEnabled(context, true);

        List<RamblerDictationHaptics.Cue> cues = new ArrayList<>();
        RamblerDictationHaptics.setObserverForTesting(cues::add);
        RamblerDictationStats.setDelayedSchedulerForTesting(
                new RamblerDictationStats.DelayedScheduler() {
                    @Override
                    public void schedule(Runnable action, long delayMs) {
                        action.run();
                    }

                    @Override
                    public void cancelAll() {
                    }
                });

        RamblerRotationRuntime.Host host = new RamblerRotationRuntime.Host() {
            @Override
            public Enum<?> ramblerRotationUiState() {
                return FakeUiState.LISTENING;
            }

            @Override
            public boolean ramblerRotationStop() {
                return true;
            }

            @Override
            public void ramblerRotationFinish(boolean delayed) {
            }

            @Override
            public String ramblerRotationText(Object result) {
                return result == null ? null : result.toString();
            }

            @Override
            public void ramblerRotationDeliver(Object result, Object mode, String extra) {
            }
        };

        RamblerDictationStats.onVoiceStart();
        assertTrue(RamblerPauseResumeRuntime.pauseFromHost(context, host));
        RamblerDictationStats.onListeningStop();
        assertTrue(RamblerRotationRuntime.onVoiceText(host, "Buffered segment.", null, null));
        RamblerDictationStats.onVoiceStop();

        assertEquals(
                Arrays.asList(
                        RamblerDictationHaptics.Cue.START,
                        RamblerDictationHaptics.Cue.PAUSE),
                cues);

        RamblerEnhancementsSettings.writeDictationHapticsEnabled(context, false);
        RamblerDictationHaptics.playPauseCue(context);
        RamblerDictationHaptics.playDetentCue(context);
        assertEquals(2, cues.size());
    }

    private enum PauseButtonTestState {
        IDLING,
        WAITING,
        LISTENING,
        PROCESSING
    }

    @Test
    public void pauseButtonAppearsOnWaitingReusesOnListeningAndReservesSpace() {
        android.app.Activity activity = org.robolectric.Robolectric
                .buildActivity(android.app.Activity.class).setup().get();
        boolean prevFeature = RamblerDynamicConfig.FEATURE_PAUSE_RESUME;
        boolean prevEnabled = RamblerEnhancementsSettings.readPauseResumeEnabled(activity);
        try {
            RamblerDynamicConfig.FEATURE_PAUSE_RESUME = true;
            RamblerEnhancementsSettings.writePauseResumeEnabled(activity, true);

            FrameLayout bar = new FrameLayout(activity);
            activity.setContentView(bar);
            android.view.View waveform = new android.view.View(activity);
            android.view.View rightAnchor = new android.view.View(activity);
            rightAnchor.setId(android.view.View.generateViewId());
            bar.addView(waveform, new FrameLayout.LayoutParams(600, 100));
            FrameLayout.LayoutParams rightLp = new FrameLayout.LayoutParams(56, 100);
            rightLp.leftMargin = 544;
            bar.addView(rightAnchor, rightLp);

            RamblerPauseButton.update(bar, waveform, 0, rightAnchor.getId(), PauseButtonTestState.WAITING);
            assertEquals(3, bar.getChildCount());
            RamblerPauseButton pauseBtn = (RamblerPauseButton) bar.getChildAt(2);

            int exact = android.view.View.MeasureSpec.EXACTLY;
            bar.measure(android.view.View.MeasureSpec.makeMeasureSpec(600, exact),
                    android.view.View.MeasureSpec.makeMeasureSpec(100, exact));
            bar.layout(0, 0, 600, 100);
            pauseBtn.onPreDraw();

            assertEquals(android.view.View.VISIBLE, pauseBtn.getVisibility());
            assertEquals(rightAnchor.getLeft(), pauseBtn.getX() + pauseBtn.getWidth(), 0f);
            float[] insets = new float[2];
            RamblerPauseButton.reserveWaveformSpace(waveform, 1f, insets);
            assertEquals(600f - pauseBtn.getX(), insets[1], 0f);

            RamblerPauseButton.update(bar, waveform, 0, rightAnchor.getId(), PauseButtonTestState.LISTENING);
            assertEquals(3, bar.getChildCount());
            org.junit.Assert.assertSame(pauseBtn, bar.getChildAt(2));

            RamblerPauseButton.update(bar, waveform, 0, rightAnchor.getId(), PauseButtonTestState.PROCESSING);
            assertEquals(2, bar.getChildCount());

            RamblerPauseButton.update(bar, waveform, 0, rightAnchor.getId(), PauseButtonTestState.WAITING);
            assertEquals(3, bar.getChildCount());
            RamblerPauseButton.update(bar, waveform, 0, rightAnchor.getId(), PauseButtonTestState.IDLING);
            assertEquals(2, bar.getChildCount());
        } finally {
            RamblerEnhancementsSettings.writePauseResumeEnabled(activity, prevEnabled);
            RamblerDynamicConfig.FEATURE_PAUSE_RESUME = prevFeature;
        }
    }

    @Test
    public void visualWaveformInsetsTrimInlineTouchPaddingSymmetrically() {
        android.app.Activity activity = org.robolectric.Robolectric
                .buildActivity(android.app.Activity.class).setup().get();
        android.util.DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
        float prevDensity = metrics.density;
        boolean prevMinFlag = RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON;
        boolean prevPauseFlag = RamblerDynamicConfig.FEATURE_PAUSE_RESUME;
        boolean prevPauseEnabled = RamblerEnhancementsSettings.readPauseResumeEnabled(activity);
        try {
            metrics.density = 1.0f;
            RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON = true;
            RamblerDynamicConfig.FEATURE_PAUSE_RESUME = true;
            RamblerFlagRuntime.setMinimizeKeyboardButtonOverrideForTesting(true);
            RamblerEnhancementsSettings.writePauseResumeEnabled(activity, true);

            FrameLayout bar = new FrameLayout(activity);
            activity.setContentView(bar);
            android.view.View leftKey = new android.view.View(activity);
            leftKey.setId(android.view.View.generateViewId());
            bar.addView(leftKey, new FrameLayout.LayoutParams(46, 100));

            android.view.View rightKey = new android.view.View(activity);
            rightKey.setId(android.view.View.generateViewId());
            FrameLayout.LayoutParams rightLp = new FrameLayout.LayoutParams(46, 100);
            rightLp.leftMargin = 354;
            bar.addView(rightKey, rightLp);

            int exact = android.view.View.MeasureSpec.EXACTLY;
            bar.measure(android.view.View.MeasureSpec.makeMeasureSpec(400, exact),
                    android.view.View.MeasureSpec.makeMeasureSpec(100, exact));
            bar.layout(0, 0, 400, 100);

            float[] insets = new float[2];
            float baseFade = RamblerWaveformRuntime.computeVisualEdgeInsetsDp(bar, 400.0f, 1.0f, insets);
            assertEquals(46.0f, insets[0], 0.01f);
            assertEquals(46.0f, insets[1], 0.01f);
            assertEquals(28.0f, baseFade, 0.01f);

            RamblerCloseButton.update(bar, bar, leftKey.getId(), PauseButtonTestState.WAITING, () -> {});
            RamblerPauseButton.update(bar, bar, leftKey.getId(), rightKey.getId(), PauseButtonTestState.WAITING);
            bar.measure(android.view.View.MeasureSpec.makeMeasureSpec(400, exact),
                    android.view.View.MeasureSpec.makeMeasureSpec(100, exact));
            bar.layout(0, 0, 400, 100);
            for (int i = 0; i < bar.getChildCount(); i++) {
                android.view.View child = bar.getChildAt(i);
                if (child instanceof RamblerCloseButton c) {
                    c.onPreDraw();
                } else if (child instanceof RamblerPauseButton p) {
                    p.onPreDraw();
                }
            }

            float trimmedFade = RamblerWaveformRuntime.computeVisualEdgeInsetsDp(bar, 400.0f, 1.0f, insets);
            assertEquals(79.0f, insets[0], 0.01f);
            assertEquals(79.0f, insets[1], 0.01f);
            assertEquals(18.0f, trimmedFade, 0.01f);
        } finally {
            RamblerFlagRuntime.setMinimizeKeyboardButtonOverrideForTesting(null);
            RamblerEnhancementsSettings.writePauseResumeEnabled(activity, prevPauseEnabled);
            RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON = prevMinFlag;
            RamblerDynamicConfig.FEATURE_PAUSE_RESUME = prevPauseFlag;
            metrics.density = prevDensity;
        }
    }

    private static final class FakeHostAgentic implements RamblerRotationRuntime.Host {
        boolean refuseDelivery;
        String deliveredJoined;

        @Override
        public Enum<?> ramblerRotationUiState() {
            return PauseButtonTestState.LISTENING;
        }

        @Override
        public boolean ramblerRotationStop() {
            return true;
        }

        @Override
        public void ramblerRotationFinish(boolean delayed) {
        }

        @Override
        public String ramblerRotationText(Object result) {
            return result == null ? null : result.toString();
        }

        @Override
        public void ramblerRotationDeliver(Object result, Object mode, String extra) {
            if (refuseDelivery) {
                return;
            }
            deliveredJoined = RamblerPauseResumeRuntime.consumeAndJoinWithFinal(
                    result == null ? null : result.toString(), null);
        }

        @SuppressWarnings("unused")
        public boolean isActive() {
            return true;
        }
    }

    @Test
    public void pausedBarPreservesHeaderDarkColorAndIncludesMinimizeToggle() {
        android.app.Activity activity = org.robolectric.Robolectric
                .buildActivity(android.app.Activity.class).setup().get();
        String prevBgMethod = RamblerDynamicConfig.STYLED_INFLATER_BG_COLOR_METHOD;
        String prevFgMethod = RamblerDynamicConfig.STYLED_INFLATER_FG_COLOR_METHOD;
        String prevAgenticClass = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS;
        String prevActiveMethod = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD;
        boolean prevMinFlag = RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON;
        boolean prevPauseFlag = RamblerDynamicConfig.FEATURE_PAUSE_RESUME;
        boolean prevPauseEnabled = RamblerEnhancementsSettings.readPauseResumeEnabled(activity);

        List<Boolean> toggleCalls = new ArrayList<>();
        RamblerWidgetThemeHelper.clearForTesting();
        RamblerPauseResumeRuntime.resetForTesting();
        RamblerPauseButton.accessoryModeToggleOverrideForTesting = toggleCalls::add;

        try {
            RamblerDynamicConfig.STYLED_INFLATER_BG_COLOR_METHOD = "bg";
            RamblerDynamicConfig.STYLED_INFLATER_FG_COLOR_METHOD = "fg";
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = FakeHostAgentic.class.getName();
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = "isActive";
            RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON = true;
            RamblerDynamicConfig.FEATURE_PAUSE_RESUME = true;
            RamblerFlagRuntime.setMinimizeKeyboardButtonOverrideForTesting(true);
            RamblerEnhancementsSettings.writePauseResumeEnabled(activity, true);

            RamblerEnhancementsTest.FakeStyledLayoutInflater inflater =
                    new RamblerEnhancementsTest.FakeStyledLayoutInflater();
            inflater.fgColors.put(".icon", 0xFFE3E3E3);
            inflater.bgColors.put(".keyboard-header-area", 0xFF121212);
            inflater.bgColors.put(".widget-inner-for-al-rambler", 0xFF3D3F39);

            Context themedContext = new android.content.ContextWrapper(activity) {
                @Override
                public Object getSystemService(String name) {
                    if (Context.LAYOUT_INFLATER_SERVICE.equals(name)) {
                        return inflater;
                    }
                    return super.getSystemService(name);
                }
            };

            FrameLayout content = new FrameLayout(themedContext);
            activity.setContentView(content);
            FrameLayout header = new FrameLayout(themedContext);
            header.setPadding(12, 0, 12, 0);
            content.addView(header, new FrameLayout.LayoutParams(400, 48));

            android.view.View leftKey = new android.view.View(themedContext);
            leftKey.setId(android.view.View.generateViewId());
            header.addView(leftKey, new FrameLayout.LayoutParams(48, 48));

            android.view.View rightKey = new android.view.View(themedContext);
            rightKey.setId(android.view.View.generateViewId());
            FrameLayout.LayoutParams rightLp = new FrameLayout.LayoutParams(48, 48);
            rightLp.leftMargin = 328;
            header.addView(rightKey, rightLp);

            // 1. resolveHeaderPillColor picks #121212 from .keyboard-header-area, ignoring #3D3F39.
            assertEquals(0xFF121212, RamblerWidgetThemeHelper.resolveHeaderPillColor(header, true));

            // 1b. Untinted white oval (.background-icon.for-mic) falls back to dark #4E5256;
            //     explicit dark tintList is honored.
            android.view.View micBg = new android.view.View(themedContext);
            micBg.setTag(".background-icon.for-mic");
            android.graphics.drawable.GradientDrawable whiteOval =
                    new android.graphics.drawable.GradientDrawable();
            whiteOval.setShape(android.graphics.drawable.GradientDrawable.OVAL);
            whiteOval.setColor(0xFFFFFFFF);
            micBg.setBackground(whiteOval);
            FrameLayout micAnchor = new FrameLayout(themedContext);
            micAnchor.addView(micBg);
            assertEquals(0xFF4E5256, RamblerWidgetThemeHelper.resolveCircleButtonBackgroundColor(micAnchor, true));
            micBg.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF565D5D));
            assertEquals(0xFF565D5D, RamblerWidgetThemeHelper.resolveCircleButtonBackgroundColor(micAnchor, true));

            int exact = android.view.View.MeasureSpec.EXACTLY;
            content.measure(android.view.View.MeasureSpec.makeMeasureSpec(400, exact),
                    android.view.View.MeasureSpec.makeMeasureSpec(200, exact));
            content.layout(0, 0, 400, 200);

            FakeHostAgentic host = new FakeHostAgentic();
            RamblerSpacebarTrigger.onAgenticExtensionCreated(host);
            RamblerPauseResumeRuntime.onListeningStarted();
            RamblerCloseButton.update(header, header, leftKey.getId(), PauseButtonTestState.WAITING, () -> {});
            RamblerPauseButton.update(header, header, leftKey.getId(), rightKey.getId(), PauseButtonTestState.WAITING);

            RamblerPauseButton pauseBtn = null;
            for (int i = 0; i < header.getChildCount(); i++) {
                android.view.View child = header.getChildAt(i);
                if (child instanceof RamblerCloseButton c) {
                    c.onPreDraw();
                } else if (child instanceof RamblerPauseButton p) {
                    pauseBtn = p;
                    p.onPreDraw();
                }
            }
            org.junit.Assert.assertNotNull(pauseBtn);

            // 2. Pause mounts synchronously directly inside padded header (no Looper.idle()),
            //    with transparent outer wrapper, flat #121212 pill, and all 4 buttons.
            assertTrue(pauseBtn.performClick());
            assertTrue(RamblerRotationRuntime.onVoiceText(host, "Keep this segment.", null, null));

            FrameLayout pausedBar = header.findViewWithTag("rambler_pause_resume_bar");
            org.junit.Assert.assertNotNull(pausedBar);
            org.junit.Assert.assertSame(header, pausedBar.getParent());
            assertEquals(12, pausedBar.getLeft());
            assertEquals(376, pausedBar.getWidth());
            org.junit.Assert.assertNull(pausedBar.getBackground());
            assertEquals(6, pausedBar.getChildCount());
            android.view.View pillView = pausedBar.getChildAt(0);
            assertTrue(pillView.getBackground() instanceof android.graphics.drawable.GradientDrawable);
            android.graphics.drawable.GradientDrawable pillBg =
                    (android.graphics.drawable.GradientDrawable) pillView.getBackground();
            assertEquals(0xFF121212, pillBg.getColor().getDefaultColor());
            FrameLayout.LayoutParams pillLp = (FrameLayout.LayoutParams) pillView.getLayoutParams();
            assertEquals(android.view.ViewGroup.LayoutParams.MATCH_PARENT, pillLp.width);
            assertEquals(android.view.ViewGroup.LayoutParams.MATCH_PARENT, pillLp.height);
            assertEquals(0, pillLp.leftMargin);
            assertEquals(0, pillLp.rightMargin);

            // 3. Tapping (⌄) minimizes without discarding buffered paused segment.
            android.view.View minimizeBtn = pausedBar.getChildAt(1);
            assertTrue(minimizeBtn.performClick());
            assertEquals(java.util.Collections.singletonList(Boolean.TRUE), toggleCalls);
            assertEquals(RamblerPauseResumeRuntime.State.PAUSED, RamblerPauseResumeRuntime.getState());
            org.junit.Assert.assertNull(header.findViewWithTag("rambler_pause_resume_bar"));
            header.setVisibility(android.view.View.GONE);

            // 4. Collapsed widget layout mounts minimized Paused bar directly on WRAP_CONTENT widget
            //    with explicit pixel bounds (never MATCH_PARENT) and forwards touch events via
            //    RamblerCloseButton.dispatchTouchEvent to (⌃⌃).
            FrameLayout widgetFrame = new FrameLayout(themedContext);
            widgetFrame.setBackground(new android.graphics.drawable.ColorDrawable(0xFF121212));
            content.addView(widgetFrame, new FrameLayout.LayoutParams(
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT));
            widgetFrame.measure(android.view.View.MeasureSpec.makeMeasureSpec(260, exact),
                    android.view.View.MeasureSpec.makeMeasureSpec(48, exact));
            widgetFrame.layout(0, 0, 260, 48);

            RamblerPauseButton.onCollapsedWidgetLayout(widgetFrame);
            FrameLayout miniPausedBar = widgetFrame.findViewWithTag("rambler_pause_resume_bar");
            org.junit.Assert.assertNotNull(miniPausedBar);
            org.junit.Assert.assertSame(widgetFrame, miniPausedBar.getParent());
            assertEquals(6, miniPausedBar.getChildCount());
            android.view.ViewGroup.LayoutParams miniLp = miniPausedBar.getLayoutParams();
            assertTrue("Minimized bar width must be explicit px, not MATCH_PARENT", miniLp.width > 0);
            assertTrue("Minimized bar height must be explicit px, not MATCH_PARENT", miniLp.height > 0);
            widgetFrame.measure(
                    android.view.View.MeasureSpec.makeMeasureSpec(1200, android.view.View.MeasureSpec.AT_MOST),
                    android.view.View.MeasureSpec.makeMeasureSpec(2400, android.view.View.MeasureSpec.AT_MOST));
            assertTrue("WRAP_CONTENT widget must not blow up to full screen height",
                    widgetFrame.getMeasuredHeight() <= 72);
            widgetFrame.layout(0, 0, widgetFrame.getMeasuredWidth(), widgetFrame.getMeasuredHeight());

            android.graphics.drawable.GradientDrawable miniPillBg =
                    (android.graphics.drawable.GradientDrawable) miniPausedBar.getChildAt(0).getBackground();
            assertEquals(0xFF121212, miniPillBg.getColor().getDefaultColor());

            android.view.View expandBtn = miniPausedBar.getChildAt(1);
            float tapX = miniPausedBar.getX() + expandBtn.getLeft() + expandBtn.getWidth() * 0.5f;
            float tapY = miniPausedBar.getY() + expandBtn.getTop() + expandBtn.getHeight() * 0.5f;
            android.view.MotionEvent down = android.view.MotionEvent.obtain(
                    10, 10, android.view.MotionEvent.ACTION_DOWN, tapX, tapY, 0);
            android.view.MotionEvent up = android.view.MotionEvent.obtain(
                    10, 20, android.view.MotionEvent.ACTION_UP, tapX, tapY, 0);
            try {
                assertTrue(RamblerCloseButton.dispatchTouchEvent(widgetFrame, down));
                assertTrue(RamblerCloseButton.dispatchTouchEvent(widgetFrame, up));
            } finally {
                down.recycle();
                up.recycle();
            }
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            assertEquals(Arrays.asList(Boolean.TRUE, Boolean.FALSE), toggleCalls);
            assertEquals(RamblerPauseResumeRuntime.State.PAUSED, RamblerPauseResumeRuntime.getState());

            // 5. Maximize mounts the Paused bar back onto header at 0ms even while header is still GONE.
            FrameLayout restoredBar = header.findViewWithTag("rambler_pause_resume_bar");
            org.junit.Assert.assertNotNull(restoredBar);
            org.junit.Assert.assertSame(header, restoredBar.getParent());
            assertEquals(12, restoredBar.getLeft());
            assertEquals(376, restoredBar.getWidth());

            // 6. Once header becomes VISIBLE again, tapping (✓) Done via RamblerCloseButton.dispatchTouchEvent
            //    delivers and joins the preserved buffered segment cleanly.
            header.setVisibility(android.view.View.VISIBLE);
            content.measure(android.view.View.MeasureSpec.makeMeasureSpec(400, exact),
                    android.view.View.MeasureSpec.makeMeasureSpec(200, exact));
            content.layout(0, 0, 400, 200);
            restoredBar = header.findViewWithTag("rambler_pause_resume_bar");
            org.junit.Assert.assertNotNull(restoredBar);
            android.view.View doneBtn = restoredBar.getChildAt(3);
            float doneX = restoredBar.getX() + doneBtn.getLeft() + doneBtn.getWidth() * 0.5f;
            float doneY = restoredBar.getY() + doneBtn.getTop() + doneBtn.getHeight() * 0.5f;
            android.view.MotionEvent doneDown = android.view.MotionEvent.obtain(
                    30, 30, android.view.MotionEvent.ACTION_DOWN, doneX, doneY, 0);
            android.view.MotionEvent doneUp = android.view.MotionEvent.obtain(
                    30, 40, android.view.MotionEvent.ACTION_UP, doneX, doneY, 0);
            try {
                assertTrue(RamblerCloseButton.dispatchTouchEvent(header, doneDown));
                assertTrue(RamblerCloseButton.dispatchTouchEvent(header, doneUp));
            } finally {
                doneDown.recycle();
                doneUp.recycle();
            }
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            assertEquals("Keep this segment.", host.deliveredJoined);
            assertEquals(RamblerPauseResumeRuntime.State.IDLE, RamblerPauseResumeRuntime.getState());
            org.junit.Assert.assertNull(header.findViewWithTag("rambler_pause_resume_bar"));
        } finally {
            RamblerPauseButton.accessoryModeToggleOverrideForTesting = null;
            RamblerPauseButton.dismissPausedBar();
            RamblerPauseResumeRuntime.resetForTesting();
            RamblerWidgetThemeHelper.clearForTesting();
            RamblerFlagRuntime.setMinimizeKeyboardButtonOverrideForTesting(null);
            RamblerEnhancementsSettings.writePauseResumeEnabled(activity, prevPauseEnabled);
            RamblerDynamicConfig.STYLED_INFLATER_BG_COLOR_METHOD = prevBgMethod;
            RamblerDynamicConfig.STYLED_INFLATER_FG_COLOR_METHOD = prevFgMethod;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = prevAgenticClass;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = prevActiveMethod;
            RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON = prevMinFlag;
            RamblerDynamicConfig.FEATURE_PAUSE_RESUME = prevPauseFlag;
        }
    }

    private static final class FakeSyncAbortAgentic implements RamblerRotationRuntime.Host {
        FrameLayout header;
        int leftKeyId;
        int rightKeyId;
        int triggerCount;

        @Override
        public Enum<?> ramblerRotationUiState() {
            return PauseButtonTestState.WAITING;
        }

        @Override
        public boolean ramblerRotationStop() {
            RamblerDictationStats.onVoiceAbort();
            RamblerDictationStats.onVoiceStop();
            RamblerPauseButton.update(header, header, leftKeyId, rightKeyId, PauseButtonTestState.IDLING);
            return true;
        }

        @Override
        public void ramblerRotationFinish(boolean delayed) {
        }

        @Override
        public String ramblerRotationText(Object result) {
            return result == null ? null : result.toString();
        }

        @Override
        public void ramblerRotationDeliver(Object result, Object mode, String extra) {
        }

        @SuppressWarnings("unused")
        public boolean isActive() {
            return true;
        }

        @SuppressWarnings("unused")
        public boolean trigger() {
            triggerCount++;
            return true;
        }
    }

    @Test
    public void syncAbortDuringWaitingPauseSettlesImmediatelyWithoutCancelHapticOrDoubleMount() {
        android.app.Activity activity = org.robolectric.Robolectric
                .buildActivity(android.app.Activity.class).setup().get();
        String prevClass = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS;
        String prevActive = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD;
        String prevTrigger = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD;
        boolean prevFeature = RamblerDynamicConfig.FEATURE_PAUSE_RESUME;
        boolean prevEnabled = RamblerEnhancementsSettings.readPauseResumeEnabled(activity);
        boolean prevHaptics = RamblerEnhancementsSettings.readDictationHapticsEnabled(activity);

        List<RamblerDictationHaptics.Cue> cues = new ArrayList<>();
        RamblerPauseResumeRuntime.resetForTesting();
        RamblerDictationStats.clearForTesting();
        RamblerDictationHaptics.setObserverForTesting(cues::add);

        try {
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = FakeSyncAbortAgentic.class.getName();
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = "isActive";
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD = "trigger";
            RamblerDynamicConfig.FEATURE_PAUSE_RESUME = true;
            RamblerFlagRuntime.seedApplicationContext(activity);
            RamblerEnhancementsSettings.writePauseResumeEnabled(activity, true);
            RamblerEnhancementsSettings.writeDictationHapticsEnabled(activity, true);

            FrameLayout header = new FrameLayout(activity);
            activity.setContentView(header);
            android.view.View leftKey = new android.view.View(activity);
            leftKey.setId(android.view.View.generateViewId());
            header.addView(leftKey, new FrameLayout.LayoutParams(48, 48));
            android.view.View rightKey = new android.view.View(activity);
            rightKey.setId(android.view.View.generateViewId());
            FrameLayout.LayoutParams rightLp = new FrameLayout.LayoutParams(48, 48);
            rightLp.leftMargin = 352;
            header.addView(rightKey, rightLp);

            int exact = android.view.View.MeasureSpec.EXACTLY;
            header.measure(android.view.View.MeasureSpec.makeMeasureSpec(400, exact),
                    android.view.View.MeasureSpec.makeMeasureSpec(48, exact));
            header.layout(0, 0, 400, 48);

            FakeSyncAbortAgentic agentic = new FakeSyncAbortAgentic();
            agentic.header = header;
            agentic.leftKeyId = leftKey.getId();
            agentic.rightKeyId = rightKey.getId();
            RamblerSpacebarTrigger.onAgenticExtensionCreated(agentic);

            RamblerDictationStats.onVoiceStart();
            RamblerPauseButton.update(header, header, leftKey.getId(), rightKey.getId(), PauseButtonTestState.WAITING);
            RamblerPauseButton pauseBtn = null;
            for (int i = 0; i < header.getChildCount(); i++) {
                if (header.getChildAt(i) instanceof RamblerPauseButton p) {
                    pauseBtn = p;
                    p.onPreDraw();
                }
            }
            org.junit.Assert.assertNotNull(pauseBtn);
            assertTrue(pauseBtn.performClick());

            // Must settle immediately to PAUSED at 0 ms with NO Cancel haptic and single bar mount.
            assertEquals(RamblerPauseResumeRuntime.State.PAUSED, RamblerPauseResumeRuntime.getState());
            assertEquals(
                    Arrays.asList(RamblerDictationHaptics.Cue.START, RamblerDictationHaptics.Cue.PAUSE),
                    cues);
            int barCount = 0;
            FrameLayout pausedBar = null;
            for (int i = 0; i < header.getChildCount(); i++) {
                if ("rambler_pause_resume_bar".equals(header.getChildAt(i).getTag())) {
                    barCount++;
                    pausedBar = (FrameLayout) header.getChildAt(i);
                }
            }
            assertEquals(1, barCount);
            org.junit.Assert.assertNotNull(pausedBar);

            // Tapping Play (▶) immediately triggers resume without waiting for any timeout.
            String resumeCd = RamblerText.get(activity, R.string.rambler_pause_resume_cd);
            android.view.View playBtn = null;
            for (int i = 0; i < pausedBar.getChildCount(); i++) {
                android.view.View child = pausedBar.getChildAt(i);
                if (resumeCd.equals(String.valueOf(child.getContentDescription()))) {
                    playBtn = child;
                    break;
                }
            }
            org.junit.Assert.assertNotNull(playBtn);
            assertTrue(playBtn.isEnabled());
            assertTrue(playBtn.performClick());
            assertEquals(1, agentic.triggerCount);
            assertEquals(RamblerPauseResumeRuntime.State.RESUMED_LISTENING, RamblerPauseResumeRuntime.getState());
        } finally {
            RamblerDictationHaptics.setObserverForTesting(null);
            RamblerPauseButton.dismissPausedBar();
            RamblerPauseResumeRuntime.resetForTesting();
            RamblerDictationStats.clearForTesting();
            RamblerFlagRuntime.clearForTesting();
            RamblerEnhancementsSettings.writePauseResumeEnabled(activity, prevEnabled);
            RamblerEnhancementsSettings.writeDictationHapticsEnabled(activity, prevHaptics);
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = prevClass;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = prevActive;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD = prevTrigger;
            RamblerDynamicConfig.FEATURE_PAUSE_RESUME = prevFeature;
        }
    }

    @Test
    public void syncVoiceStopGraceNotCancelledByCaptureTimeoutAndResumeDefersWhileBusy() {
        String prevClass = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS;
        String prevActive = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD;
        String prevTrigger = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD;
        String prevUiField = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD;
        String prevUiState = RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD;
        boolean prevFeature = RamblerDynamicConfig.FEATURE_PAUSE_RESUME;

        RamblerPauseResumeRuntime.resetForTesting();
        RamblerDictationStats.clearForTesting();

        try {
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = FakeAgentic.class.getName();
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = "isActive";
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD = "trigger";
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD = "uiManager";
            RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD = "getState";
            RamblerDynamicConfig.FEATURE_PAUSE_RESUME = true;

            // 1. Synchronous onVoiceStop() during ramblerRotationStop() without abort must NOT be
            //    cancelled by scheduleCaptureTimeout() — settles after VOICE_STOP_GRACE_MS (80 ms).
            RamblerRotationRuntime.Host syncStopHost = new RamblerRotationRuntime.Host() {
                @Override
                public Enum<?> ramblerRotationUiState() {
                    return FakeUiState.LISTENING;
                }

                @Override
                public boolean ramblerRotationStop() {
                    RamblerPauseResumeRuntime.onVoiceStop();
                    return true;
                }

                @Override
                public void ramblerRotationFinish(boolean delayed) {
                }

                @Override
                public String ramblerRotationText(Object result) {
                    return result == null ? null : result.toString();
                }

                @Override
                public void ramblerRotationDeliver(Object result, Object mode, String extra) {
                }
            };
            RamblerPauseResumeRuntime.onListeningStarted();
            assertTrue(RamblerPauseResumeRuntime.pauseFromHost(context, syncStopHost));
            assertEquals(RamblerPauseResumeRuntime.State.PAUSING_SEGMENT, RamblerPauseResumeRuntime.getState());
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
                    .idleFor(java.time.Duration.ofMillis(RamblerPauseResumeRuntime.VOICE_STOP_GRACE_MS));
            assertEquals(RamblerPauseResumeRuntime.State.PAUSED, RamblerPauseResumeRuntime.getState());

            // 2. After onVoiceText arrives while voiceStop has not fired yet and agentic is PROCESSING,
            //    resumeLiveSession defers until onVoiceStop arrives.
            RamblerPauseResumeRuntime.resetForTesting();
            FakeAgentic fakeAgentic = new FakeAgentic();
            RamblerSpacebarTrigger.onAgenticExtensionCreated(fakeAgentic);
            RamblerRotationRuntime.Host normalHost = new RamblerRotationRuntime.Host() {
                @Override
                public Enum<?> ramblerRotationUiState() {
                    return FakeUiState.LISTENING;
                }

                @Override
                public boolean ramblerRotationStop() {
                    return true;
                }

                @Override
                public void ramblerRotationFinish(boolean delayed) {
                }

                @Override
                public String ramblerRotationText(Object result) {
                    return result == null ? null : result.toString();
                }

                @Override
                public void ramblerRotationDeliver(Object result, Object mode, String extra) {
                }
            };
            RamblerPauseResumeRuntime.onListeningStarted();
            assertTrue(RamblerPauseResumeRuntime.pauseFromHost(context, normalHost));
            fakeAgentic.uiManager.state = FakeUiState.PROCESSING;
            assertTrue(RamblerRotationRuntime.onVoiceText(normalHost, "Part one.", null, null));
            assertEquals(RamblerPauseResumeRuntime.State.PAUSED, RamblerPauseResumeRuntime.getState());

            assertTrue(RamblerPauseResumeRuntime.resumeLiveSession(context));
            assertEquals(0, fakeAgentic.triggerCount);
            assertTrue(RamblerPauseResumeRuntime.isResumePending());

            fakeAgentic.uiManager.state = FakeUiState.IDLING;
            RamblerPauseResumeRuntime.onVoiceStop();
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            assertEquals(1, fakeAgentic.triggerCount);
            assertEquals(RamblerPauseResumeRuntime.State.RESUMED_LISTENING, RamblerPauseResumeRuntime.getState());
            assertFalse(RamblerPauseResumeRuntime.isResumePending());
        } finally {
            RamblerPauseResumeRuntime.resetForTesting();
            RamblerDictationStats.clearForTesting();
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = prevClass;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = prevActive;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD = prevTrigger;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD = prevUiField;
            RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD = prevUiState;
            RamblerDynamicConfig.FEATURE_PAUSE_RESUME = prevFeature;
        }
    }

    @Test
    public void maximizeAfterDetachAndVoiceStopReattachesPausedBarWithoutWidgetFlash() {
        android.app.Activity activity = org.robolectric.Robolectric
                .buildActivity(android.app.Activity.class).setup().get();
        String prevBgMethod = RamblerDynamicConfig.STYLED_INFLATER_BG_COLOR_METHOD;
        String prevFgMethod = RamblerDynamicConfig.STYLED_INFLATER_FG_COLOR_METHOD;
        String prevAgenticClass = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS;
        String prevActiveMethod = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD;
        boolean prevMinFlag = RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON;
        boolean prevPauseFlag = RamblerDynamicConfig.FEATURE_PAUSE_RESUME;
        boolean prevPauseEnabled = RamblerEnhancementsSettings.readPauseResumeEnabled(activity);

        List<Boolean> toggleCalls = new ArrayList<>();
        RamblerWidgetThemeHelper.clearForTesting();
        RamblerPauseResumeRuntime.resetForTesting();
        RamblerPauseButton.accessoryModeToggleOverrideForTesting = toggleCalls::add;

        try {
            RamblerDynamicConfig.STYLED_INFLATER_BG_COLOR_METHOD = "bg";
            RamblerDynamicConfig.STYLED_INFLATER_FG_COLOR_METHOD = "fg";
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = FakeHostAgentic.class.getName();
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = "isActive";
            RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON = true;
            RamblerDynamicConfig.FEATURE_PAUSE_RESUME = true;
            RamblerFlagRuntime.seedApplicationContext(activity);
            RamblerFlagRuntime.setMinimizeKeyboardButtonOverrideForTesting(true);
            RamblerEnhancementsSettings.writePauseResumeEnabled(activity, true);

            RamblerEnhancementsTest.FakeStyledLayoutInflater inflater =
                    new RamblerEnhancementsTest.FakeStyledLayoutInflater();
            inflater.fgColors.put(".icon", 0xFFE3E3E3);
            inflater.bgColors.put(".keyboard-header-area", 0xFF121212);

            Context themedContext = new android.content.ContextWrapper(activity) {
                @Override
                public Object getSystemService(String name) {
                    if (Context.LAYOUT_INFLATER_SERVICE.equals(name)) {
                        return inflater;
                    }
                    return super.getSystemService(name);
                }
            };

            FrameLayout content = new FrameLayout(themedContext);
            activity.setContentView(content);
            FrameLayout header = new FrameLayout(themedContext);
            header.setPadding(12, 0, 12, 0);
            content.addView(header, new FrameLayout.LayoutParams(400, 48));

            android.view.View leftKey = new android.view.View(themedContext);
            leftKey.setId(android.view.View.generateViewId());
            header.addView(leftKey, new FrameLayout.LayoutParams(48, 48));

            android.view.View rightKey = new android.view.View(themedContext);
            rightKey.setId(android.view.View.generateViewId());
            FrameLayout.LayoutParams rightLp = new FrameLayout.LayoutParams(48, 48);
            rightLp.leftMargin = 328;
            header.addView(rightKey, rightLp);

            int exact = android.view.View.MeasureSpec.EXACTLY;
            content.measure(android.view.View.MeasureSpec.makeMeasureSpec(400, exact),
                    android.view.View.MeasureSpec.makeMeasureSpec(200, exact));
            content.layout(0, 0, 400, 200);

            FakeHostAgentic host = new FakeHostAgentic();
            RamblerSpacebarTrigger.onAgenticExtensionCreated(host);
            RamblerPauseResumeRuntime.onListeningStarted();
            RamblerCloseButton.update(header, header, leftKey.getId(), PauseButtonTestState.WAITING, () -> {});
            RamblerPauseButton.update(header, header, leftKey.getId(), rightKey.getId(), PauseButtonTestState.WAITING);

            RamblerPauseButton pauseBtn = null;
            for (int i = 0; i < header.getChildCount(); i++) {
                android.view.View child = header.getChildAt(i);
                if (child instanceof RamblerCloseButton c) {
                    c.onPreDraw();
                } else if (child instanceof RamblerPauseButton p) {
                    pauseBtn = p;
                    p.onPreDraw();
                }
            }
            org.junit.Assert.assertNotNull(pauseBtn);
            assertTrue(pauseBtn.performClick());

            // Minimize and detach the full keyboard header (matching accessory mode).
            FrameLayout pausedBar = header.findViewWithTag("rambler_pause_resume_bar");
            org.junit.Assert.assertNotNull(pausedBar);
            assertTrue(pausedBar.getChildAt(1).performClick());
            assertEquals(java.util.Collections.singletonList(Boolean.TRUE), toggleCalls);
            content.removeView(header);
            assertFalse(header.isAttachedToWindow());

            // Collapsed widget mounts compact Paused bar.
            FrameLayout widgetFrame = new FrameLayout(themedContext);
            widgetFrame.setBackground(new android.graphics.drawable.ColorDrawable(0xFF121212));
            content.addView(widgetFrame, new FrameLayout.LayoutParams(260, 48));
            widgetFrame.measure(android.view.View.MeasureSpec.makeMeasureSpec(260, exact),
                    android.view.View.MeasureSpec.makeMeasureSpec(48, exact));
            widgetFrame.layout(0, 0, 260, 48);
            RamblerPauseButton.onCollapsedWidgetLayout(widgetFrame);
            FrameLayout miniPausedBar = widgetFrame.findViewWithTag("rambler_pause_resume_bar");
            org.junit.Assert.assertNotNull(miniPausedBar);

            // Tap (⌃⌃) Maximize while full header is detached.
            android.view.View expandBtn = miniPausedBar.getChildAt(1);
            float tapX = miniPausedBar.getX() + expandBtn.getLeft() + expandBtn.getWidth() * 0.5f;
            float tapY = miniPausedBar.getY() + expandBtn.getTop() + expandBtn.getHeight() * 0.5f;
            android.view.MotionEvent down = android.view.MotionEvent.obtain(
                    10, 10, android.view.MotionEvent.ACTION_DOWN, tapX, tapY, 0);
            android.view.MotionEvent up = android.view.MotionEvent.obtain(
                    10, 20, android.view.MotionEvent.ACTION_UP, tapX, tapY, 0);
            try {
                assertTrue(RamblerCloseButton.dispatchTouchEvent(widgetFrame, down));
                assertTrue(RamblerCloseButton.dispatchTouchEvent(widgetFrame, up));
            } finally {
                down.recycle();
                up.recycle();
            }
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            assertEquals(Arrays.asList(Boolean.TRUE, Boolean.FALSE), toggleCalls);
            org.junit.Assert.assertNull(header.findViewWithTag("rambler_pause_resume_bar"));

            // Closing onLayout on WidgetSoftKeyboardView must NOT ghost-remount minimized bar.
            RamblerPauseButton.onCollapsedWidgetLayout(widgetFrame);
            org.junit.Assert.assertNull(widgetFrame.findViewWithTag("rambler_pause_resume_bar"));

            // Segment finalizes and onVoiceStop fires before full header finishes re-attaching.
            assertTrue(RamblerRotationRuntime.onVoiceText(host, "Detached maximize segment.", null, null));
            RamblerPauseResumeRuntime.onVoiceStop();
            assertEquals(RamblerPauseResumeRuntime.State.PAUSED, RamblerPauseResumeRuntime.getState());

            // Re-attaching full header mounts Paused bar immediately without any update() call.
            content.addView(header, new FrameLayout.LayoutParams(400, 48));
            FrameLayout restoredBar = header.findViewWithTag("rambler_pause_resume_bar");
            org.junit.Assert.assertNotNull(restoredBar);
            org.junit.Assert.assertSame(header, restoredBar.getParent());

            // Tap (✓) Done delivers the preserved segment cleanly.
            content.measure(android.view.View.MeasureSpec.makeMeasureSpec(400, exact),
                    android.view.View.MeasureSpec.makeMeasureSpec(200, exact));
            content.layout(0, 0, 400, 200);
            android.view.View doneBtn = restoredBar.getChildAt(3);
            float doneX = restoredBar.getX() + doneBtn.getLeft() + doneBtn.getWidth() * 0.5f;
            float doneY = restoredBar.getY() + doneBtn.getTop() + doneBtn.getHeight() * 0.5f;
            android.view.MotionEvent doneDown = android.view.MotionEvent.obtain(
                    30, 30, android.view.MotionEvent.ACTION_DOWN, doneX, doneY, 0);
            android.view.MotionEvent doneUp = android.view.MotionEvent.obtain(
                    30, 40, android.view.MotionEvent.ACTION_UP, doneX, doneY, 0);
            try {
                assertTrue(RamblerCloseButton.dispatchTouchEvent(header, doneDown));
                assertTrue(RamblerCloseButton.dispatchTouchEvent(header, doneUp));
            } finally {
                doneDown.recycle();
                doneUp.recycle();
            }
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            assertEquals("Detached maximize segment.", host.deliveredJoined);
            assertEquals(RamblerPauseResumeRuntime.State.IDLE, RamblerPauseResumeRuntime.getState());
            org.junit.Assert.assertNull(header.findViewWithTag("rambler_pause_resume_bar"));
        } finally {
            RamblerPauseButton.accessoryModeToggleOverrideForTesting = null;
            RamblerPauseButton.dismissPausedBar();
            RamblerPauseResumeRuntime.resetForTesting();
            RamblerWidgetThemeHelper.clearForTesting();
            RamblerFlagRuntime.clearForTesting();
            RamblerEnhancementsSettings.writePauseResumeEnabled(activity, prevPauseEnabled);
            RamblerDynamicConfig.STYLED_INFLATER_BG_COLOR_METHOD = prevBgMethod;
            RamblerDynamicConfig.STYLED_INFLATER_FG_COLOR_METHOD = prevFgMethod;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = prevAgenticClass;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = prevActiveMethod;
            RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON = prevMinFlag;
            RamblerDynamicConfig.FEATURE_PAUSE_RESUME = prevPauseFlag;
        }
    }

    static final class FakeKeyData {
        final int code;
        final Object data;

        FakeKeyData(int code, Object data) {
            this.code = code;
            this.data = data;
        }
    }

    static final class FakeEvent {
        final FakeAction action = FakeAction.LONG_PRESS;
        final FakeKeyData keyData;

        FakeEvent(int code, Object data) {
            this.keyData = new FakeKeyData(code, data);
        }

        FakeKeyData getKeyData() {
            return keyData;
        }
    }

    static final class FakeUiManager {
        FakeUiState state = FakeUiState.IDLING;

        FakeUiState getState() {
            return state;
        }
    }

    static final class FakeAgentic {
        final FakeUiManager uiManager = new FakeUiManager();
        int triggerCount;
        int abortCount;

        boolean isActive() {
            return true;
        }

        boolean trigger() {
            triggerCount++;
            return true;
        }

        void abortSession() {
            abortCount++;
        }
    }

    static final class FakeLangPicker {
        final Context context;

        FakeLangPicker(Context context) {
            this.context = context;
        }

        Context getContext() {
            return context;
        }
    }
}
