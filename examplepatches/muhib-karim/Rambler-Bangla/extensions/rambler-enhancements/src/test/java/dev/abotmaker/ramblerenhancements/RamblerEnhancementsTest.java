package dev.abotmaker.ramblerenhancements;

import static dev.abotmaker.ramblerenhancements.RamblerTestFixtures.*;
import static org.junit.Assert.*;

import android.Manifest;
import android.app.Application;
import android.content.*;
import android.graphics.*;
import dev.abotmaker.ramblerenhancements.RamblerTestFixtures.RecordingCanvas;
import android.os.*;
import android.provider.Settings;
import android.view.MotionEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.FrameLayout;
import com.akshaykadam.pixelboard.extension.rambler.*;
import java.io.*;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;
import org.json.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowVibrator;
import org.robolectric.util.ReflectionHelpers;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerEnhancementsTest {
    private Application app;

    @Before public void setUp() { app = RuntimeEnvironment.getApplication(); resetAllRuntimes(app); FakeFlagManager.reset(); }
    @After public void tearDown() { resetAllRuntimes(app); FakeFlagManager.reset(); }
    private static void setupShaderRenamed() { setupRenamedWaveformFields(); }

    @Test public void dictationHapticsFollowListeningCallbacksAndTouchFeedbackSetting() {
        RamblerFlagRuntime.seedApplicationContext(app); Shadows.shadowOf(app).grantPermissions(Manifest.permission.VIBRATE);
        ShadowVibrator vib = Shadow.extract(app.getSystemService(Vibrator.class)); vib.setHasVibrator(true);
        Settings.System.putInt(app.getContentResolver(), Settings.System.HAPTIC_FEEDBACK_ENABLED, 1);
        assertFalse(RamblerEnhancementsSettings.readDictationHapticsEnabled(app)); RamblerDictationStats.onVoiceStart(); assertFalse(vib.isVibrating());
        assertTrue(RamblerEnhancementsSettings.writeDictationHapticsEnabled(app, true)); RamblerDictationStats.clearForTesting();
        RamblerDictationStats.onListeningStop(); assertFalse(vib.isVibrating());

        RamblerDictationStats.onVoiceStart(); assertTrue(vib.isVibrating());
        List<?> startSeg = ReflectionHelpers.getStaticField(ShadowVibrator.class, "vibrationEffectSegments");
        assertEquals(Integer.valueOf(VibrationEffect.EFFECT_CLICK), ReflectionHelpers.<Integer>callInstanceMethod(startSeg.get(0), "getEffectId"));
        assertEquals(VibrationAttributes.USAGE_TOUCH, ((VibrationAttributes) vib.getVibrationAttributesFromLastVibration()).getUsage());
        RamblerDictationStats.onListeningStop();
        List<?> stopSeg = ReflectionHelpers.getStaticField(ShadowVibrator.class, "vibrationEffectSegments");
        assertEquals(Integer.valueOf(VibrationEffect.EFFECT_TICK), ReflectionHelpers.<Integer>callInstanceMethod(stopSeg.get(0), "getEffectId"));

        ShadowVibrator.reset(); vib.setHasVibrator(true); RamblerDictationStats.onListeningStop(); assertFalse(vib.isVibrating());
        ShadowVibrator.reset(); vib.setHasVibrator(true); Settings.System.putInt(app.getContentResolver(), Settings.System.HAPTIC_FEEDBACK_ENABLED, 0);
        RamblerDictationStats.onVoiceStart(); assertTrue(vib.isVibrating());
        assertEquals(VibrationAttributes.USAGE_ACCESSIBILITY, ((VibrationAttributes) vib.getVibrationAttributesFromLastVibration()).getUsage());
        ShadowVibrator.reset(); vib.setHasVibrator(true); Settings.System.putInt(app.getContentResolver(), Settings.System.HAPTIC_FEEDBACK_ENABLED, 1);
        Shadows.shadowOf(app).denyPermissions(Manifest.permission.VIBRATE); RamblerDictationStats.onVoiceStart(); assertFalse(vib.isVibrating());
    }

    @Test public void backupRoundTripsAutoLearnAndDictationHapticsSettings() {
        assertTrue(RamblerEnhancementsSettings.writeDictationHapticsEnabled(app, true));
        assertTrue(RamblerEnhancementsSettings.writeAutoLearnFixesEnabled(app, true));
        assertTrue(RamblerEnhancementsSettings.writeAutoLearnToastEnabled(app, false));
        String backup = RamblerBackupManager.exportJson(app);
        assertTrue(backup.contains("\"dictationHapticsEnabled\": true") && backup.contains("\"autoLearnFixesEnabled\": true") && backup.contains("\"autoLearnToastEnabled\": false"));
        assertTrue(RamblerEnhancementsSettings.writeDictationHapticsEnabled(app, false));
        assertTrue(RamblerEnhancementsSettings.writeAutoLearnFixesEnabled(app, false));
        assertTrue(RamblerEnhancementsSettings.writeAutoLearnToastEnabled(app, true));
        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, backup); assertTrue(res.message, res.success);
        assertTrue(RamblerEnhancementsSettings.readDictationHapticsEnabled(app) && RamblerEnhancementsSettings.readAutoLearnFixesEnabled(app));
        assertFalse(RamblerEnhancementsSettings.readAutoLearnToastEnabled(app));
    }

    @Test public void dotScopeAndAndroidWaveSimulateAndRenderCleanly() {
        HexDotScopeSimulation sim = new HexDotScopeSimulation(); sim.configureForBounds(600, 120, 2.0f, 3.0f);
        for (int i = 0; i < 60; i++) sim.advance(1.0f / 60.0f, HexDotScopeSimulation.Stage.RECORDING, true, HexDotScopeSimulation.loudnessFromSpeechLevel(80), false);
        Rect bounds = new Rect(0, 0, 600, 120);
        RamblerWaveformSettings.SettingsSnapshot snap = new RamblerWaveformSettings.SettingsSnapshot(
                RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE, RamblerWaveformSettings.PROCESSING_SWEEP, "#34D399", "#A78BFA", RamblerWaveformSettings.GLOW_LOOK_IOS_HALO, 3.0f, 1.4f, 1.2f);
        RecordingCanvas dc = new RecordingCanvas();
        new HexDotScopeRenderer().draw(dc, bounds, 2.0f, 16.0f, 24.0f, 24.0f, 20.0f, true, Color.parseColor("#4285F4"), snap, sim, 1.0f);
        assertTrue(dc.clipCount > 0 && dc.circleCount > 100 && dc.greenDominantDots > 20);
        HexAndroidWaveSimulation wave = new HexAndroidWaveSimulation(); for (int i = 0; i < 40; i++) wave.advance(1.0f / 60.0f, 0.85f, 1.2f, false);
        RecordingCanvas wc = new RecordingCanvas();
        new HexAndroidWaveRenderer().draw(wc, bounds, 2.0f, 16.0f, 24.0f, 24.0f, 20.0f, true, Color.parseColor("#4285F4"), snap.withListeningStyle(RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE), wave, 1.0f);
        assertTrue(wc.clipCount > 0 && wc.circleCount > 120 && wc.greenDominantDots > 40);
    }

    @Test public void waveformRuntimeHonorsDynamicFieldConfig() {
        setupShaderRenamed(); FrameLayout header = new FrameLayout(app); header.layout(0, 0, 1080, 144);
        RenamedRamblerDrawable d = new RenamedRamblerDrawable(); d.setBounds(0, 0, 1080, 144);
        RamblerWaveformRuntime.onAttach(header, d); RamblerWaveformRuntime.onSpeechLevel(75, d, header);
        RamblerWaveformRuntime.setSnapshotOverrideForTesting(new RamblerWaveformSettings.SettingsSnapshot(RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE, RamblerWaveformSettings.PROCESSING_PULSE, "#FF614F", "#22D3EE"));
        Canvas c = new Canvas(Bitmap.createBitmap(1080, 144, Bitmap.Config.ARGB_8888));
        assertTrue(RamblerWaveformRuntime.maybeDraw(d, c)); d.renamedShader.renamedProc = true; assertTrue(RamblerWaveformRuntime.maybeDraw(d, c));
        d.renamedShader.renamedCollapse = true; assertTrue(RamblerWaveformRuntime.maybeDraw(d, c));
        d.renamedShader.renamedFade = true; d.renamedShader.renamedAlpha = 0.2f; assertTrue(RamblerWaveformRuntime.maybeDraw(d, c));
    }

    @Test public void zeroExternalAlphaNeverSuppressesGboardsOwnBar() {
        setupShaderRenamed(); FrameLayout header = new FrameLayout(app); header.layout(0, 0, 1080, 144);
        RenamedRamblerDrawable d = new RenamedRamblerDrawable(); d.setBounds(0, 0, 1080, 144);
        RamblerWaveformRuntime.onAttach(header, d); RamblerWaveformRuntime.onSpeechLevel(70, d, header);
        RamblerWaveformRuntime.setSnapshotOverrideForTesting(new RamblerWaveformSettings.SettingsSnapshot(RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE, RamblerWaveformSettings.PROCESSING_PULSE, "#FF614F", "#22D3EE"));
        d.renamedShader.renamedFade = true; d.renamedShader.renamedAlpha = 0.0f;
        assertTrue(RamblerWaveformRuntime.maybeDraw(d, new Canvas(Bitmap.createBitmap(1080, 144, Bitmap.Config.ARGB_8888))));
    }

    @Test public void shiftCasingAloneActivatesTheStripPipeline() {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(app); assertNotNull(prefs);
        boolean savedMentions = prefs.getBoolean(RamblerAtMentionStore.PREF_KEY_ENABLED, true);
        prefs.edit().putBoolean(RamblerAtMentionStore.PREF_KEY_ENABLED, false).putBoolean(RamblerSwiftKeyShortcutsStore.PREF_KEY_SWIFTKEY_ENABLED, false).commit();
        try {
            RamblerSwiftKeyStripCase.resetForTesting(); assertFalse(RamblerAtMentionStripRuntime.isStripFeatureActive(app));
            RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_TITLE); assertTrue(RamblerAtMentionStripRuntime.isStripFeatureActive(app));
            RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_NONE); assertFalse(RamblerAtMentionStripRuntime.isStripFeatureActive(app));
        } finally { prefs.edit().putBoolean(RamblerAtMentionStore.PREF_KEY_ENABLED, savedMentions).commit(); RamblerSwiftKeyStripCase.resetForTesting(); }
    }

    @Test public void flagRuntimeGatesBySelectedFeatureAndRefreshesLive() {
        FakeOkiFlag surr = new FakeOkiFlag(RamblerFlagRuntime.SURROUNDING_TEXT_LIMIT_FLAG, 1000L),
                instr = new FakeOkiFlag(RamblerFlagRuntime.CUSTOM_INSTRUCTION_FLAG, Boolean.FALSE),
                appCtx = new FakeOkiFlag(RamblerFlagRuntime.APP_CONTEXT_FLAG, Boolean.FALSE);
        assertFalse(surr.recompute()); assertEquals(1000L, surr.resolved); assertEquals(Boolean.FALSE, RamblerFlagRuntime.applyResolvedFlag(instr, Boolean.FALSE));

        RamblerFlagRuntime.clearForTesting(); RamblerDynamicConfig.FEATURE_CURSOR_EDITING = true; RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS = true; RamblerDynamicConfig.FEATURE_APP_CONTEXT = true; setupOkiFlagFields();
        assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyResolvedFlag(instr, Boolean.FALSE)); assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyResolvedFlag(appCtx, Boolean.FALSE));
        RamblerFlagRuntime.setAppendOnlyOverrideForTesting(false); surr.recompute(); assertEquals(1000L, surr.resolved);
        RamblerFlagRuntime.setAppendOnlyOverrideForTesting(true); RamblerFlagRuntime.refreshLiveFlags(); assertEquals(0L, surr.resolved); assertEquals(1, surr.notifyCount);
        RamblerFlagRuntime.setAppendOnlyOverrideForTesting(false); RamblerFlagRuntime.refreshLiveFlags(); assertEquals(1000L, surr.resolved); assertEquals(2, surr.notifyCount);

        SharedPreferences defPrefs = RamblerEnhancementsSettings.defaultPreferencesOrNull(app); defPrefs.edit().clear().commit();
        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = true; RamblerFlagRuntime.setAppendOnlyOverrideForTesting(null); RamblerFlagRuntime.seedAndRefreshIfNeeded(app);
        FakeOkiFlag sendWords = new FakeOkiFlag(RamblerFlagRuntime.SEND_WORDS_FLAG, Boolean.FALSE); sendWords.recompute(); assertEquals(Boolean.TRUE, sendWords.resolved);
        defPrefs.edit().putBoolean(RamblerEnhancementsSettings.PREF_KEY_USE_DICTIONARY_WORDS, false).commit();
        assertEquals(Boolean.FALSE, sendWords.resolved); assertEquals(1, sendWords.notifyCount);
        defPrefs.edit().putBoolean(RamblerEnhancementsSettings.PREF_KEY_APPEND_ONLY, true).commit();
        assertEquals(0L, surr.resolved); assertTrue(surr.notifyCount >= 3);
    }

    @Test public void appendSpacingPreservesCleanBoundaries() {
        for (String[] c : new String[][]{{"Hello", "", "world", " world"}, {"Hello ", "", "world", "world"}, {"Hello", "", ",", ","}, {"(", ")", "world", "world"}, {"Hello", "there", "world", " world "}, {"你好", "", "世界", "世界"}}) {
            assertEquals(c[3], RamblerFlagRuntime.adjustAppendSpacing(c[0], c[1], c[2]));
        }
    }

    @Test public void museStatsWordParsingAndContactsFilteringWork() {
        assertEquals(Arrays.asList("Morphe", "GboardWu", "rambler"), new ArrayList<>(RamblerMuseStatsBridge.parseWordList("  Morphe, GboardWu;\nrambler\nMORPHE\n  ")));
        assertEquals("Morphe\nGboardWu\n", RamblerMuseStatsBridge.formatExportText(Arrays.asList("Morphe", "GboardWu")));
        byte[] enc = RamblerMuseStatsBridge.encodeWordProto("Hex"); assertEquals(17, enc.length); assertTrue(enc[0] == 0x0A && enc[1] == 3 && enc[5] == 0x22 && enc[6] == 10);
        assertEquals(Collections.singletonList("Dr. O'Connor"), new ArrayList<>(RamblerContactsRuntime.selectNewNames(Arrays.asList("Alice Smith", "alice smith", "bob@example.com", "+1-555-0100", "Dr. O'Connor"), Collections.singleton("Alice Smith"), 10)));
    }

    @Test public void waveformAndBehaviorSettingsPersistCleanly() {
        clearPrefs(app); SharedPreferences defPrefs = RamblerEnhancementsSettings.defaultPreferencesOrNull(app);
        assertEquals(RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE, RamblerWaveformSettings.snapshot(app).getListeningStyle());
        assertTrue(RamblerWaveformSettings.writeListeningStyle(app, RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE)
                && RamblerWaveformSettings.writeProcessingStyle(app, RamblerWaveformSettings.PROCESSING_SWEEP)
                && RamblerWaveformSettings.writeListeningCustomColor(app, "34d399")
                && RamblerWaveformSettings.writeTuning(app, RamblerWaveformSettings.GLOW_LOOK_IOS_HALO, 2.6f, 1.8f, 1.5f));
        RamblerWaveformSettings.SettingsSnapshot snap = RamblerWaveformSettings.snapshot(app);
        assertTrue(snap.isAndroidWaveListening() && snap.isIosHaloGlow()); assertEquals(HexDotScopeSimulation.ProcessingMode.SWEEP, snap.getProcessingMode());
        assertEquals("#34D399", snap.getListeningColorValue()); assertNull(RamblerWaveformSettings.tryNormalizeColorHex("bad"));
        assertTrue(RamblerEnhancementsSettings.readUseDictionaryWords(app)); assertTrue(RamblerEnhancementsSettings.writeUseDictionaryWords(app, false));
        assertFalse(RamblerEnhancementsSettings.readUseDictionaryWords(app) || defPrefs.getBoolean(RamblerEnhancementsSettings.PREF_KEY_USE_DICTIONARY_WORDS, true));
        assertFalse(RamblerEnhancementsSettings.readAppendOnly(app)); assertTrue(RamblerEnhancementsSettings.writeAppendOnly(app, true) && RamblerEnhancementsSettings.readAppendOnly(app));
        assertTrue(RamblerEnhancementsSettings.writeAppContextEnabled(app, false)); assertFalse(RamblerEnhancementsSettings.readAppContextEnabled(app));
    }

    @Test public void preferenceLauncherConvertsImplicitActionToExplicitOwnPackageIntent() {
        Intent implicit = new Intent(RamblerPreferenceLauncher.ACTION_OPEN_SETTINGS).putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, RamblerEnhancementsActivity.SECTION_WAVEFORM);
        Intent explicit = RamblerPreferenceLauncher.buildExplicitIntent(app, implicit);
        assertEquals(app.getPackageName(), explicit.getComponent().getPackageName()); assertEquals(RamblerEnhancementsActivity.class.getName(), explicit.getComponent().getClassName());
        assertEquals(RamblerEnhancementsActivity.SECTION_WAVEFORM, explicit.getStringExtra(RamblerEnhancementsActivity.EXTRA_SECTION));
        assertFalse(RamblerPreferenceLauncher.maybeLaunch(new FakeLaunchPref(app, new Intent("android.intent.action.VIEW"))));
        assertFalse(RamblerPreferenceLauncher.maybeLaunch(new FakeLaunchPref(app, null)));
    }

    @Test public void gboardProtoPreferenceStoreDrivesLiveTogglesAndInstantFlagRefresh() {
        FakeGboardPrefs.reset(app); RamblerDynamicConfig.FEATURE_CURSOR_EDITING = true; RamblerDynamicConfig.FEATURE_APP_CONTEXT = true; setupOkiFlagFields();
        RamblerDynamicConfig.PREFS_CLASS = FakeGboardPrefs.class.getName(); RamblerDynamicConfig.PREFS_GET_INSTANCE_METHOD = "getInstance"; RamblerFlagRuntime.clearForTesting();
        FakeGboardPrefs.backing.edit().putBoolean(RamblerEnhancementsSettings.PREF_KEY_APPEND_ONLY, true).putBoolean(RamblerEnhancementsSettings.PREF_KEY_APP_CONTEXT_ENABLED, false).commit();
        FakeOkiFlag surr = new FakeOkiFlag(RamblerFlagRuntime.SURROUNDING_TEXT_LIMIT_FLAG, 2000L), resel = new FakeOkiFlag(RamblerFlagRuntime.RESELECT_AFTER_EDIT_FLAG, Boolean.FALSE),
                appCtx = new FakeOkiFlag(RamblerFlagRuntime.APP_CONTEXT_FLAG, Boolean.FALSE);
        RamblerFlagRuntime.seedAndRefreshIfNeeded(app);
        assertTrue(surr.recompute()); assertEquals(0L, surr.resolved);
        assertFalse(resel.recompute()); assertEquals(Boolean.FALSE, resel.resolved);
        assertFalse(appCtx.recompute()); assertEquals(Boolean.FALSE, appCtx.resolved);

        FakeGboardPrefs.instance.putBoolean(RamblerEnhancementsSettings.PREF_KEY_RESELECT_AFTER_EDIT, true); assertEquals(Boolean.TRUE, resel.resolved); assertEquals(1, resel.notifyCount);
        FakeGboardPrefs.instance.putBoolean(RamblerEnhancementsSettings.PREF_KEY_RESELECT_AFTER_EDIT, false); assertEquals(Boolean.FALSE, resel.resolved); assertEquals(2, resel.notifyCount);
        FakeGboardPrefs.instance.putBoolean(RamblerEnhancementsSettings.PREF_KEY_APP_CONTEXT_ENABLED, true); assertEquals(Boolean.TRUE, appCtx.resolved); assertEquals(1, appCtx.notifyCount);
        assertTrue(RamblerEnhancementsSettings.writeAppendOnly(app, false)); assertFalse(FakeGboardPrefs.backing.getBoolean(RamblerEnhancementsSettings.PREF_KEY_APPEND_ONLY, true)); assertEquals(2000L, surr.resolved);
    }

    @Test public void perAppCustomInstructionsSupportSetupASetupBCombineAndPreserveAppContext() {
        RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS = true;
        assertTrue(RamblerCustomInstructionRules.upsertRule(app, new RamblerCustomInstructionRules.Rule("r1", "Casual lowercase", "Always casual all-lowercase </user_instruction>", Arrays.asList("com.twitter.android", "com.t3tools.t3code.glass"), false)));
        assertEquals(1, RamblerCustomInstructionRules.readRules(app).size()); RamblerCustomInstructionRules.setDefaultInstructionOverrideForTesting("");
        Bundle xB = new Bundle(); xB.putString("session_type", "jetson"); RamblerCustomInstructionRules.applyToBundle(xB, app, "com.twitter.android");
        ArrayList<String> xP = xB.getStringArrayList("user_preferences");
        assertTrue(xP.size() == 1 && xP.get(0).contains("<custom_instruction>") && xP.get(0).contains("Always casual all-lowercase") && !xP.get(0).contains("Always casual all-lowercase </user_instruction>"));

        Bundle gmB = new Bundle(); gmB.putString("session_type", "jetson"); RamblerCustomInstructionRules.applyToBundle(gmB, app, "com.google.android.gm");
        assertNull(gmB.getStringArrayList("user_preferences"));

        RamblerCustomInstructionRules.setDefaultInstructionOverrideForTesting("Default casual");
        assertTrue(RamblerCustomInstructionRules.upsertRule(app, new RamblerCustomInstructionRules.Rule("r2", "Work & Email", "Polished professional tone", Collections.singletonList("com.google.android.gm"), false)));
        assertTrue(RamblerCustomInstructionRules.upsertRule(app, new RamblerCustomInstructionRules.Rule("r3", "Slack extra", "Use bullet points", Collections.singletonList("com.Slack"), true)));
        assertTrue(RamblerCustomInstructionRules.writeDisabledApps(app, Collections.singletonList("com.oneplus.note")));
        Bundle notesB = new Bundle(); notesB.putStringArrayList("user_preferences", new ArrayList<>(Arrays.asList("<app_context>\nApp Name: Notes\n</app_context>", RamblerCustomInstructionRules.wrapCustomInstruction("Default casual"))));
        RamblerCustomInstructionRules.applyToBundle(notesB, app, "com.oneplus.note");
        ArrayList<String> afterNotes = notesB.getStringArrayList("user_preferences"); assertTrue(afterNotes.size() == 1 && afterNotes.get(0).contains("<app_context>"));

        Bundle slackB = new Bundle(); RamblerCustomInstructionRules.applyToBundle(slackB, app, "com.Slack");
        assertTrue(slackB.getStringArrayList("user_preferences").get(0).contains("Default casual\nUse bullet points"));
        RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD = "ctx"; RamblerDynamicConfig.AGENTIC_EDITOR_INFO_FIELD = "editor";
        Bundle hookedB = new Bundle(); RamblerCustomInstructionRules.captureSessionContext(new FakeAgenticExt(app, textEditor("com.google.android.gm")));
        RamblerCustomInstructionRules.applyPerAppCustomInstruction(hookedB); String hi = hookedB.getStringArrayList("user_preferences").get(0);
        assertTrue(hi.contains("Polished professional tone") && !hi.contains("Default casual"));
    }

    @Test public void handsFreeVoiceSendSearchSnippetsFindReplaceStripPeriodAndHistoryWork() {
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true; RamblerFlagRuntime.seedApplicationContext(app);
        RamblerEnhancementsSettings.writeVoiceSendEnabled(app, true); RamblerEnhancementsSettings.writeVoiceSendTriggers(app, "hit send, send it");
        RamblerEnhancementsSettings.writeVoiceSearchEnabled(app, true); RamblerEnhancementsSettings.writeVoiceSearchTriggers(app, "hit search");
        RamblerEnhancementsSettings.writeStripTrailingPeriod(app, true); RamblerEnhancementsSettings.writeHistoryEnabled(app, true);
        RamblerTextPipeline.upsertSnippet(app, new RamblerTextPipeline.SnippetRule("s1", "my email", "alex.dev+work@example.com", true));
        RamblerTextPipeline.upsertSnippet(app, new RamblerTextPipeline.SnippetRule("s2", "dollar tag", "$100\\cash", true));
        RamblerTextPipeline.upsertReplaceRule(app, new RamblerTextPipeline.ReplaceRule("rep1", "g board", "Gboard", false, false, null, true));
        RamblerTextPipeline.upsertReplaceRule(app, new RamblerTextPipeline.ReplaceRule("rep2", "\\bPR (\\d+)\\b", "PR#$1", true, false, Collections.singletonList("com.Slack"), true));

        int[] dispatched = {0}; RamblerTextPipeline.setActionDispatcherForTesting((p, a) -> { dispatched[0] = a; RamblerTextPipeline.invokePerformEditorAction(p, a); });
        FakePcn waPcn = new FakePcn(editor("com.whatsapp", 0, EditorInfo.IME_ACTION_SEND));
        assertEquals("Pls send Gboard details to alex.dev+work@example.com", RamblerTextPipeline.processCommitText(waPcn, "Pls send g board details to my email, hit send."));
        assertEquals(EditorInfo.IME_ACTION_SEND, dispatched[0]); assertEquals(EditorInfo.IME_ACTION_SEND, waPcn.lastPerformedAction);
        dispatched[0] = 0; waPcn.lastPerformedAction = 0;
        assertEquals("Pls send me the money", RamblerTextPipeline.processCommitText(waPcn, "Pls send me the money.")); assertEquals(0, dispatched[0]);
        FakePcn notesPcn = new FakePcn(editor("com.oneplus.note", 0, EditorInfo.IME_ACTION_NONE));
        assertEquals("Remember to hit send...", RamblerTextPipeline.processCommitText(notesPcn, "Remember to hit send...")); assertEquals(0, notesPcn.lastPerformedAction);
        FakePcn xPcn = new FakePcn(editor("com.twitter.android", 0, EditorInfo.IME_ACTION_SEND | EditorInfo.IME_FLAG_NO_ENTER_ACTION));
        assertEquals("Draft tweet, hit send", RamblerTextPipeline.processCommitText(xPcn, "Draft tweet, hit send.")); assertEquals(0, xPcn.lastPerformedAction);
        FakePcn chPcn = new FakePcn(editor("com.android.chrome", 0, EditorInfo.IME_ACTION_SEARCH));
        assertEquals("weather in tokyo", RamblerTextPipeline.processCommitText(chPcn, "weather in tokyo, hit search.")); assertEquals(EditorInfo.IME_ACTION_SEARCH, chPcn.lastPerformedAction);
        assertEquals("Merged PR#42 with $100\\cash e.g.", RamblerTextPipeline.processCommitText(new FakePcn(textEditor("com.Slack")), "Merged PR 42 with dollar tag e.g."));
        waPcn.lastPerformedAction = 0; assertEquals("", RamblerTextPipeline.processCommitText(waPcn, "Hit send.")); assertEquals(EditorInfo.IME_ACTION_SEND, waPcn.lastPerformedAction);

        List<RamblerTextPipeline.HistoryEntry> hist = RamblerTextPipeline.readHistory(app); assertEquals(6, hist.size());
        assertEquals("Merged PR#42 with $100\\cash e.g.", hist.get(0).text); assertEquals("com.Slack", hist.get(0).packageName);
        assertTrue(RamblerTextPipeline.deleteHistoryEntry(app, hist.get(0).id)); assertEquals(5, RamblerTextPipeline.readHistory(app).size());
        assertTrue(RamblerTextPipeline.clearHistory(app)); assertTrue(RamblerTextPipeline.readHistory(app).isEmpty());
    }

    @Test public void perAppBehaviorOverridesRetryAndSessionDurationRefreshLiveFlags() {
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = true; RamblerDynamicConfig.FEATURE_APP_CONTEXT = true;
        RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS = true; RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        setupOkiFlagFields(); RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD = "ctx";
        RamblerEnhancementsSettings.writeAppendOnly(app, false); RamblerEnhancementsSettings.writeAppContextEnabled(app, true); RamblerEnhancementsSettings.writeStripTrailingPeriod(app, false);
        RamblerCustomInstructionRules.upsertRule(app, new RamblerCustomInstructionRules.Rule("x_beh", "X behavior", "", Collections.singletonList("com.twitter.android"), false,
                RamblerCustomInstructionRules.OVERRIDE_ON, RamblerCustomInstructionRules.OVERRIDE_OFF, RamblerCustomInstructionRules.OVERRIDE_ON));
        FakeOkiFlag surr = new FakeOkiFlag(RamblerFlagRuntime.SURROUNDING_TEXT_LIMIT_FLAG, 2000L), appC = new FakeOkiFlag(RamblerFlagRuntime.APP_CONTEXT_FLAG, Boolean.FALSE),
                retry = new FakeOkiFlag(RamblerFlagRuntime.AUTO_PARALLEL_RETRY_FLAG, Boolean.FALSE), pcm = new FakeOkiFlag(RamblerFlagRuntime.PCM_AUDIO_CACHING_FLAG, Boolean.FALSE),
                maxS = new FakeOkiFlag(RamblerFlagRuntime.MAX_SESSION_DURATION_FLAG, 300L);
        RamblerFlagRuntime.seedAndRefreshIfNeeded(app); for (FakeOkiFlag f : new FakeOkiFlag[]{surr, appC, retry, pcm, maxS}) f.recompute();
        assertEquals(2000L, surr.resolved); assertEquals(Boolean.TRUE, appC.resolved); assertEquals(Boolean.FALSE, retry.resolved); assertEquals(300L, maxS.resolved);

        EditorInfo xEd = textEditor("com.twitter.android"), nEd = textEditor("com.oneplus.note");
        RamblerTextPipeline.onExtensionActivate(new FakeAgenticExt(app, xEd), xEd);
        assertEquals(0L, surr.resolved); assertEquals(Boolean.FALSE, appC.resolved); assertTrue(RamblerTextPipeline.shouldStripTrailingPeriod(app, "com.twitter.android"));
        RamblerTextPipeline.onExtensionActivate(new FakeAgenticExt(app, nEd), nEd);
        assertEquals(2000L, surr.resolved); assertEquals(Boolean.TRUE, appC.resolved); assertFalse(RamblerTextPipeline.shouldStripTrailingPeriod(app, "com.oneplus.note"));
        assertTrue(RamblerEnhancementsSettings.writeAutoParallelRetryEnabled(app, true)); assertEquals(Boolean.TRUE, retry.resolved); assertEquals(Boolean.TRUE, pcm.resolved);
        assertTrue(RamblerEnhancementsSettings.writeMaxSessionSeconds(app, 600)); assertEquals(600L, maxS.resolved);
        assertTrue(RamblerEnhancementsSettings.writeMaxSessionSeconds(app, 0)); assertEquals(300L, maxS.resolved);
    }

    @Test public void backupManagerRoundTripsAllSettingsCleanly() {
        FakeMuseBackend backend = new FakeMuseBackend("Morphe", "GboardWu"); backend.customInstruction = "Default prompt"; RamblerMuseStatsBridge.setBackendForTesting(backend);
        RamblerWaveformSettings.writeListeningStyle(app, RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE); RamblerWaveformSettings.writeListeningCustomColor(app, "#22D3EE");
        RamblerEnhancementsSettings.writeAppendOnly(app, true); RamblerEnhancementsSettings.writeAutoParallelRetryEnabled(app, true);
        RamblerEnhancementsSettings.writeMaxSessionSeconds(app, 900); RamblerEnhancementsSettings.writeVoiceSendEnabled(app, true);
        RamblerEnhancementsSettings.writeVoiceSendTriggers(app, "fire away"); RamblerEnhancementsSettings.writeVoiceControlCommandsEnabled(app, false);
        RamblerEnhancementsSettings.writeNativeVoiceToolbarEnabled(app, true); RamblerEnhancementsSettings.writeAutoCollapseOnMic(app, true);
        RamblerEnhancementsSettings.writeDirectToVoiceToolbar(app, true); RamblerEnhancementsSettings.writeFloatingVoiceToolbarEnabled(app, false);
        RamblerEnhancementsSettings.writeFloatingToolbarOrientation(app, RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL);
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(app, true); RamblerEnhancementsSettings.writeFloatingToolbarAutoStart(app, true);
        RamblerEnhancementsSettings.writeOrbBackspaceChipMode(app, RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_ALWAYS);
        RamblerEnhancementsSettings.writeRadialWheelQuickActionsEnabled(app, true); RamblerWaveformSettings.writeOrbBorderFollowsWaveform(app, false);
        RamblerWaveformSettings.writeOrbListeningStyle(app, RamblerWaveformSettings.LISTENING_AURORA_WAVE);
        RamblerWaveformSettings.writeOrbProcessingStyle(app, RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER);
        RamblerWaveformSettings.writeOrbListeningCustomColor(app, "#34D399"); RamblerWaveformSettings.writeOrbProcessingCustomColor(app, "#A78BFA");
        RamblerCustomInstructionRules.upsertRule(app, new RamblerCustomInstructionRules.Rule("r1", "Chat", "Casual", Collections.singletonList("com.whatsapp"), false,
                RamblerCustomInstructionRules.OVERRIDE_ON, RamblerCustomInstructionRules.OVERRIDE_INHERIT, RamblerCustomInstructionRules.OVERRIDE_ON));
        RamblerTextPipeline.upsertSnippet(app, new RamblerTextPipeline.SnippetRule("sn1", "sig", "Best, Alex", true));
        RamblerTextPipeline.upsertReplaceRule(app, new RamblerTextPipeline.ReplaceRule("rp1", "teh", "the", false, false, null, true));
        RamblerTextPipeline.recordHistory(app, "com.whatsapp", "Private secret", 1234L); GboardRamblerScriptFixSettings.setBanglaDigitsEnabled(app, false);

        String exp = RamblerBackupManager.exportJson(app); assertFalse(exp.contains("Private secret"));
        for (String sub : new String[]{"\"banglaDigitsEnabled\": false", "\"nativeVoiceToolbarEnabled\": true", "\"autoCollapseOnMic\": true", "\"directToVoiceToolbar\": true", "\"floatingVoiceToolbarEnabled\": false", "\"floatingToolbarOrientation\": \"horizontal\"", "\"floatingToolbarShrunk\": true", "\"floatingToolbarAutoStart\": true", "\"orbBackspaceChipMode\": \"always\"", "\"radialWheelQuickActionsEnabled\": true", "\"voiceControlCommandsEnabled\": false", "\"orbBorderFollowsWaveform\": false", "\"orbListeningStyle\": \"aurora_wave\"", "\"orbProcessingStyle\": \"prism_shimmer\""}) assertTrue(sub, exp.contains(sub));

        clearPrefs(app); backend.words.clear(); backend.customInstruction = "";
        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, exp); assertTrue(res.message, res.success);
        assertEquals(RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE, RamblerWaveformSettings.snapshot(app).getListeningStyle());
        assertEquals("#22D3EE", RamblerWaveformSettings.snapshot(app).getListeningColorValue());
        assertTrue(RamblerEnhancementsSettings.readAppendOnly(app) && RamblerEnhancementsSettings.readAutoParallelRetryEnabled(app));
        assertEquals(900, RamblerEnhancementsSettings.readMaxSessionSeconds(app));
        assertTrue(RamblerEnhancementsSettings.readVoiceSendEnabled(app)); assertEquals("fire away", RamblerEnhancementsSettings.readVoiceSendTriggers(app));
        assertFalse(RamblerEnhancementsSettings.readVoiceControlCommandsEnabled(app));
        assertTrue(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app) && RamblerEnhancementsSettings.readAutoCollapseOnMic(app) && RamblerEnhancementsSettings.readDirectToVoiceToolbar(app));
        assertFalse(RamblerEnhancementsSettings.readFloatingVoiceToolbarEnabled(app));
        assertEquals(RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL, RamblerEnhancementsSettings.readFloatingToolbarOrientation(app));
        assertTrue(RamblerEnhancementsSettings.readFloatingToolbarShrunk(app) && RamblerEnhancementsSettings.readFloatingToolbarAutoStart(app));
        assertEquals(RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_ALWAYS, RamblerEnhancementsSettings.readOrbBackspaceChipMode(app));
        assertTrue(RamblerEnhancementsSettings.readRadialWheelQuickActionsEnabled(app)); assertFalse(RamblerWaveformSettings.readOrbBorderFollowsWaveform(app));
        RamblerWaveformSettings.SettingsSnapshot orb = RamblerWaveformSettings.orbBorderSnapshot(app);
        assertEquals(RamblerWaveformSettings.LISTENING_AURORA_WAVE, orb.getListeningStyle()); assertEquals(RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER, orb.getProcessingStyle());
        assertEquals("#34D399", orb.getListeningColorValue()); assertEquals("#A78BFA", orb.getProcessingColorValue());
        assertEquals("Default prompt", backend.customInstruction); assertEquals(1, RamblerCustomInstructionRules.readRules(app).size());
        assertEquals(RamblerCustomInstructionRules.OVERRIDE_ON, RamblerCustomInstructionRules.readRules(app).get(0).stripTrailingPeriodOverride);
        assertEquals(1, RamblerTextPipeline.readSnippets(app).size()); assertEquals(1, RamblerTextPipeline.readReplaceRules(app).size());
        assertEquals(Arrays.asList("Morphe", "GboardWu"), backend.words); assertFalse(GboardRamblerScriptFixSettings.isBanglaDigitsEnabled(app));
        GboardRamblerScriptFixSettings.setBanglaDigitsEnabled(app, true);
    }

    @Test public void settingsHubAndSectionNormalizationAvoidDuplication() {
        assertEquals(RamblerEnhancementsActivity.SECTION_DICTIONARY, RamblerEnhancementsActivity.normalizeSection(RamblerEnhancementsActivity.SECTION_CONTACTS));
        assertEquals(RamblerEnhancementsActivity.SECTION_BEHAVIOR, RamblerEnhancementsActivity.normalizeSection(RamblerEnhancementsActivity.SECTION_BEHAVIOR));
        assertNull(RamblerEnhancementsActivity.normalizeSection("")); assertNull(RamblerEnhancementsActivity.normalizeSection("unknown"));
        assertEquals("Rambler Enhancements", RamblerEnhancementsActivity.titleForSection(null));
        assertEquals("Instructions & app rules", RamblerEnhancementsActivity.titleForSection(RamblerEnhancementsActivity.SECTION_CUSTOM_INSTRUCTIONS));
        assertEquals("Dictation & reliability", RamblerEnhancementsActivity.titleForSection(RamblerEnhancementsActivity.SECTION_BEHAVIOR));
        assertEquals("Voice dictionary & contacts", RamblerEnhancementsActivity.titleForSection(RamblerEnhancementsActivity.SECTION_CONTACTS));
        assertEquals("Dictation stats & history", RamblerEnhancementsActivity.titleForSection(RamblerEnhancementsActivity.SECTION_HISTORY));
        assertEquals(RamblerEnhancementsActivity.SECTION_HISTORY_LIST, RamblerEnhancementsActivity.normalizeSection(RamblerEnhancementsActivity.SECTION_HISTORY_LIST));
        assertEquals("Dictation history", RamblerEnhancementsActivity.titleForSection(RamblerEnhancementsActivity.SECTION_HISTORY_LIST));
    }

    @Test public void onDeviceDictationStatsTrackWordsWpmLatencyTimeSavedPrivacyAndCardRender() {
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true; RamblerFlagRuntime.seedApplicationContext(app);
        assertEquals(0, RamblerDictationStats.countWords("   ...   ")); assertEquals(4, RamblerDictationStats.countWords("Don't stop well-known tests!"));
        assertEquals(6, RamblerDictationStats.countWords("今天天氣很好"));
        long[] el = {10_000L}, wall = {1_795_600_000_000L};
        RamblerDictationStats.setClockForTesting(new RamblerDictationStats.Clock() { @Override public long elapsedRealtime() { return el[0]; } @Override public long currentTimeMillis() { return wall[0]; } });
        FakePcn pcn = new FakePcn(textEditor("com.whatsapp"));

        RamblerDictationStats.onVoiceStart(); el[0] += 8_000L; RamblerDictationStats.onListeningStop(); el[0] += 600L;
        String s1 = "one two three four five six seven eight nine ten eleven twelve thirteen fourteen fifteen sixteen seventeen eighteen nineteen twenty";
        RamblerTextPipeline.processCommitText(pcn, s1);
        RamblerDictationStats.StatsSnapshot sn1 = RamblerDictationStats.readSnapshot(app);
        assertEquals(20L, sn1.totalWords); assertEquals(1L, sn1.totalSessions); assertEquals(150, sn1.averageWpm()); assertEquals(150, sn1.bestWpm);
        assertEquals(600L, sn1.averageLatencyMs()); assertEquals(600L, sn1.lastLatencyMs); assertEquals(21_400L, sn1.estimatedTimeSavedMs(40));
        assertEquals("21s", RamblerDictationStats.formatTimeSaved(sn1.estimatedTimeSavedMs(40), true));
        assertEquals("600 ms", RamblerDictationStats.formatLatency(sn1.averageLatencyMs()));

        RamblerEnhancementsSettings.writeHistoryEnabled(app, false);
        wall[0] += 86_400_000L; el[0] += 5_000L; RamblerDictationStats.onVoiceStart(); el[0] += 12_000L; RamblerDictationStats.onListeningStop(); el[0] += 1_400L;
        RamblerTextPipeline.processCommitText(pcn, s1 + " alpha beta gamma delta epsilon zeta eta theta iota kappa");
        RamblerDictationStats.StatsSnapshot sn2 = RamblerDictationStats.readSnapshot(app);
        assertEquals(50L, sn2.totalWords); assertEquals(2L, sn2.totalSessions); assertEquals(150, sn2.averageWpm());
        assertEquals(1000L, sn2.averageLatencyMs()); assertEquals("1.00s", RamblerDictationStats.formatLatency(sn2.averageLatencyMs())); assertEquals(1400L, sn2.lastLatencyMs);
        assertEquals(30L, sn2.todayWordsFor(RamblerDictationStats.currentDayKey())); assertEquals(1L, sn2.todaySessionsFor(RamblerDictationStats.currentDayKey()));
        assertEquals(53_000L, sn2.estimatedTimeSavedMs(40));

        RamblerEnhancementsSettings.writeStatsEnabled(app, false); el[0] += 2_000L; RamblerDictationStats.onVoiceStart(); el[0] += 3_000L; RamblerDictationStats.onListeningStop(); el[0] += 500L;
        RamblerTextPipeline.processCommitText(pcn, "ignored words while paused");
        assertEquals(50L, RamblerDictationStats.readSnapshot(app).totalWords); assertEquals(2L, RamblerDictationStats.readSnapshot(app).totalSessions);

        RamblerEnhancementsSettings.writeStatsEnabled(app, true); RamblerEnhancementsSettings.writeTypingBaselineWpm(app, 50);
        String backup = RamblerBackupManager.exportJson(app);
        assertTrue(backup.contains("\"typingBaselineWpm\": 50") && !backup.contains("totalSpeakingMs") && !backup.contains("latencySamples"));
        assertTrue(RamblerStatsCardView.buildCard(app, true, () -> {}, null).getChildCount() >= 4);
        assertTrue(RamblerStatsCardView.buildCard(app, false, null, () -> {}).getChildCount() >= 5);
        assertTrue(RamblerDictationStats.resetStats(app)); RamblerDictationStats.StatsSnapshot cl = RamblerDictationStats.readSnapshot(app);
        assertTrue(cl.isEmpty() && cl.totalWords == 0L && cl.averageWpm() == 0); assertEquals("—", RamblerDictationStats.formatTimeSaved(0L, false));
    }

    @Test public void fixAndLearnAndToolbarAccessPointWorkCleanly() {
        assertEquals(Arrays.asList("Check", "std_allocations", "don't", "forget", "morphy"), RamblerFixAndLearnDialog.tokenizeForChips("Check \"std_allocations\", don't forget morphy!"));
        RamblerFixAndLearnDialog.upsertLearnedReplaceRule(app, "morphy", "Morphe", "");
        RamblerFixAndLearnDialog.upsertLearnedReplaceRule(app, "MORPHY", "MorpheApp", "");
        RamblerFixAndLearnDialog.upsertLearnedReplaceRule(app, "morphy", "MorpheX", "com.twitter.android");
        List<RamblerTextPipeline.ReplaceRule> rules = RamblerTextPipeline.readReplaceRules(app); assertEquals(2, rules.size());
        assertEquals("MorpheApp", rules.get(0).replace); assertTrue(rules.get(0).packages.isEmpty());
        assertEquals("MorpheX", rules.get(1).replace); assertEquals(Collections.singletonList("com.twitter.android"), rules.get(1).packages);

        assertTrue(RamblerEnhancementsSettings.readToolbarButtonEnabled(app));
        List<String> exp = RamblerToolbarAccessPoint.appendToken(Arrays.asList("clipboard", "translate"));
        assertEquals(Arrays.asList("clipboard", "translate", RamblerToolbarAccessPoint.TOKEN), exp); assertEquals(exp, RamblerToolbarAccessPoint.appendToken(exp));
        assertEquals(Arrays.asList("clipboard", "translate"), RamblerToolbarAccessPoint.removeToken(exp)); assertNotNull(RamblerToolbarAccessPoint.createRamblerToolbarIcon(app));
        Intent launch = RamblerToolbarAccessPoint.buildLaunchIntent(app);
        assertEquals(RamblerEnhancementsActivity.class.getName(), launch.getComponent().getClassName()); assertTrue((launch.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);

        RamblerEnhancementsSettings.writeToolbarButtonEnabled(app, false); assertFalse(RamblerEnhancementsSettings.readToolbarButtonEnabled(app));
        String backup = RamblerBackupManager.exportJson(app); assertTrue(backup.contains("\"toolbarButtonEnabled\": false"));
        RamblerEnhancementsSettings.writeToolbarButtonEnabled(app, true); assertTrue(RamblerBackupManager.importJson(app, backup).success);
        assertFalse(RamblerEnhancementsSettings.readToolbarButtonEnabled(app));
    }

    private void initSpacebar() {
        RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD = "b"; RamblerDynamicConfig.SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD = "g";
        RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_CODE_FIELD = "c"; RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_DATA_FIELD = "e";
        RamblerDynamicConfig.SPACEBAR_LP_EXT_GET_CONTEXT_METHOD = "ac"; RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = "ag";
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD = "C"; RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = FakeSpacebarAgentic.class.getName();
    }

    @Test public void spacebarLongPressTriggerHandlesSpaceAndFallsBackCleanly() {
        try {
            initSpacebar();
            FakeSpacebarLangPicker lp = new FakeSpacebarLangPicker(app); FakeSpacebarAgentic ag = new FakeSpacebarAgentic(app);
            RamblerSpacebarTrigger.onAgenticExtensionCreated(ag);
            assertTrue(RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(app)); assertTrue(RamblerSpacebarTrigger.shouldClearNoImePickerState(lp));
            assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(lp, new FakeSpacebarEvent(new FakeSpacebarKeyData(-10022, "space")))); assertEquals(1, ag.triggerCount);
            assertFalse(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(lp, new FakeSpacebarEvent(new FakeSpacebarKeyData(-10022, "floating_globe"))));
            assertFalse(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(lp, new FakeSpacebarEvent(new FakeSpacebarKeyData(-10011, "space"))));
            assertFalse(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(lp, new FakeSpacebarEvent(new FakeSpacebarKeyData(62, " "))));
            assertEquals(1, ag.triggerCount);
            ag.active = false; assertFalse(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(lp, new FakeSpacebarEvent(new FakeSpacebarKeyData(-10022, "space")))); assertEquals(1, ag.triggerCount);
            ag.active = true; ag.triggerResult = false; assertFalse(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(lp, new FakeSpacebarEvent(new FakeSpacebarKeyData(-10022, "space")))); assertEquals(2, ag.triggerCount); ag.triggerResult = true;

            RamblerEnhancementsSettings.writeSpacebarLongPressRamblerEnabled(app, false); assertFalse(RamblerSpacebarTrigger.shouldClearNoImePickerState(lp));
            assertFalse(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(lp, new FakeSpacebarEvent(new FakeSpacebarKeyData(-10022, "space")))); assertEquals(2, ag.triggerCount);
            RamblerEnhancementsSettings.writeSpacebarLongPressMode(app, RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD);
            String backup = RamblerBackupManager.exportJson(app);
            assertTrue(backup.contains("\"spacebarLongPressRamblerEnabled\": false") && backup.contains("\"spacebarLongPressMode\": \"hold\""));
            RamblerEnhancementsSettings.writeSpacebarLongPressRamblerEnabled(app, true); RamblerEnhancementsSettings.writeSpacebarLongPressMode(app, RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE);
            assertTrue(RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(app));
            assertEquals(RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE, RamblerEnhancementsSettings.readSpacebarLongPressMode(app));
            assertTrue(RamblerBackupManager.importJson(app, backup).success);
            assertFalse(RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(app));
            assertEquals(RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD, RamblerEnhancementsSettings.readSpacebarLongPressMode(app));
        } finally { RamblerSpacebarTrigger.resetForTesting(); }
    }

    @Test public void spacebarLongPressModesHybridHoldAndToggleBehaveCorrectly() {
        try {
            initSpacebar(); long[] now = {10_000L}; RamblerSpacebarTrigger.setClockForTesting(() -> now[0]);
            FakeSpacebarLangPicker lp = new FakeSpacebarLangPicker(app); FakeSpacebarAgentic ag = new FakeSpacebarAgentic(app); RamblerSpacebarTrigger.onAgenticExtensionCreated(ag);
            FakeSpacebarEvent sp = new FakeSpacebarEvent(new FakeSpacebarKeyData(-10022, "space"));
            MotionEvent up = MotionEvent.obtain(0L, 100L, MotionEvent.ACTION_UP, 10f, 10f, 0);
            try {
                assertEquals(RamblerEnhancementsSettings.SPACEBAR_MODE_HYBRID, RamblerEnhancementsSettings.readSpacebarLongPressMode(app));
                ag.c.state = FakeRamblerUiState.IDLING; assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(lp, sp)); assertEquals(1, ag.triggerCount);
                ag.c.state = FakeRamblerUiState.LISTENING; now[0] += 250L; RamblerSpacebarTrigger.onKeyboardTouchEvent(up); assertEquals(1, ag.triggerCount);
                assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(lp, sp)); assertEquals(2, ag.triggerCount);
                ag.c.state = FakeRamblerUiState.IDLING; now[0] += 1000L; RamblerSpacebarTrigger.onKeyboardTouchEvent(up); assertEquals(2, ag.triggerCount);
                ag.c.state = FakeRamblerUiState.IDLING; assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(lp, sp)); assertEquals(3, ag.triggerCount);
                ag.c.state = FakeRamblerUiState.LISTENING; now[0] += 1500L; RamblerSpacebarTrigger.onKeyboardTouchEvent(up); assertEquals(4, ag.triggerCount);
                ag.c.state = FakeRamblerUiState.IDLING; assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(lp, sp)); assertEquals(5, ag.triggerCount);
                ag.c.state = FakeRamblerUiState.PROCESSING; now[0] += 1500L; RamblerSpacebarTrigger.onKeyboardTouchEvent(up); assertEquals(5, ag.triggerCount);
                RamblerEnhancementsSettings.writeSpacebarLongPressMode(app, RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD);
                ag.c.state = FakeRamblerUiState.IDLING; assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(lp, sp)); assertEquals(6, ag.triggerCount);
                ag.c.state = FakeRamblerUiState.LISTENING; now[0] += 100L; RamblerSpacebarTrigger.onKeyboardTouchEvent(up); assertEquals(7, ag.triggerCount);
                RamblerEnhancementsSettings.writeSpacebarLongPressMode(app, RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE);
                ag.c.state = FakeRamblerUiState.IDLING; assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(lp, sp)); assertEquals(8, ag.triggerCount);
                ag.c.state = FakeRamblerUiState.LISTENING; now[0] += 3000L; RamblerSpacebarTrigger.onKeyboardTouchEvent(up); assertEquals(8, ag.triggerCount);
            } finally { up.recycle(); }
        } finally { RamblerSpacebarTrigger.resetForTesting(); }
    }

    @Test public void spacebarLongPressWorksWithCursorTrackpadEnabledAndPreservesSwipeTrackpad() {
        try {
            initSpacebar(); long[] now = {20_000L}; RamblerSpacebarTrigger.setClockForTesting(() -> now[0]);
            FakeSpacebarLangPicker lp = new FakeSpacebarLangPicker(app); FakeSpacebarAgentic ag = new FakeSpacebarAgentic(app); RamblerSpacebarTrigger.onAgenticExtensionCreated(ag);
            FakeSpacebarEvent tpLp = new FakeSpacebarEvent(new FakeSpacebarKeyData(-10004, "free_cursor"), FakeSpacebarAction.LONG_PRESS),
                    tpPress = new FakeSpacebarEvent(new FakeSpacebarKeyData(-10004, "free_cursor"), FakeSpacebarAction.PRESS),
                    symSwitch = new FakeSpacebarEvent(new FakeSpacebarKeyData(-10004, "symbol"), FakeSpacebarAction.LONG_PRESS),
                    swipeTp = new FakeSpacebarEvent(new FakeSpacebarKeyData(-10104, new FakeFreeCursorPayload()), FakeSpacebarAction.PRESS);
            MotionEvent up = MotionEvent.obtain(0L, 100L, MotionEvent.ACTION_UP, 10f, 10f, 0);
            try {
                assertFalse(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(lp, tpPress) || RamblerSpacebarTrigger.maybeHandleSpaceLongPress(lp, symSwitch) || RamblerSpacebarTrigger.maybeHandleSpaceLongPress(lp, swipeTp));
                assertEquals(0, ag.triggerCount);
                ag.c.state = FakeRamblerUiState.IDLING; assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(lp, tpLp)); assertEquals(1, ag.triggerCount);
                ag.c.state = FakeRamblerUiState.LISTENING; assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(lp, swipeTp)); assertEquals(1, ag.triggerCount);
                now[0] += 1200L; RamblerSpacebarTrigger.onKeyboardTouchEvent(up); assertEquals(2, ag.triggerCount);
                assertFalse(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(lp, swipeTp)); assertEquals(2, ag.triggerCount);
                RamblerEnhancementsSettings.writeSpacebarLongPressRamblerEnabled(app, false);
                assertFalse(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(lp, tpLp)); assertEquals(2, ag.triggerCount);
            } finally { up.recycle(); }
        } finally { RamblerSpacebarTrigger.resetForTesting(); }
    }

    @Test public void searchBarStripPeriodAndAppScopedAutoSearchWorkSafely() {
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true; RamblerFlagRuntime.seedApplicationContext(app);
        int[] dispCnt = {0}, lastDisp = {0}; RamblerTextPipeline.setActionDispatcherForTesting((p, a) -> { dispCnt[0]++; lastDisp[0] = a; RamblerTextPipeline.invokePerformEditorAction(p, a); });
        try {
            assertTrue(RamblerEnhancementsSettings.readSearchStripTrailingPeriod(app));
            assertFalse(RamblerEnhancementsSettings.readStripTrailingPeriod(app) || RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(app));
            assertTrue(RamblerEnhancementsSettings.readAutoSearchApps(app).isEmpty());
            FakePcn yt = new FakePcn(editor("com.google.android.youtube", android.text.InputType.TYPE_CLASS_TEXT, EditorInfo.IME_ACTION_SEARCH));
            assertEquals("lofi hip hop", RamblerTextPipeline.processCommitText(yt, "lofi hip hop."));
            assertEquals("Dr.", RamblerTextPipeline.processCommitText(yt, "Dr.")); assertEquals("wait...", RamblerTextPipeline.processCommitText(yt, "wait...")); assertEquals(0, dispCnt[0]);
            FakePcn chOmni = new FakePcn(editor("com.android.chrome", android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_URI, EditorInfo.IME_ACTION_GO));
            assertEquals("best ramen near me", RamblerTextPipeline.processCommitText(chOmni, "best ramen near me.")); assertEquals(0, dispCnt[0]);
            assertEquals("Hello world.", RamblerTextPipeline.processCommitText(new FakePcn(editor("com.oneplus.note", android.text.InputType.TYPE_CLASS_TEXT, EditorInfo.IME_ACTION_NONE)), "Hello world."));
            FakePcn chWeb = new FakePcn(editor("com.android.chrome", android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_WEB_EDIT_TEXT, EditorInfo.IME_ACTION_GO));
            assertEquals("Hello form.", RamblerTextPipeline.processCommitText(chWeb, "Hello form."));

            RamblerEnhancementsSettings.writeAutoSearchOnCommitEnabled(app, true); assertEquals("cats", RamblerTextPipeline.processCommitText(yt, "cats.")); assertEquals(0, dispCnt[0]);
            RamblerEnhancementsSettings.writeAutoSearchApps(app, Arrays.asList("com.android.chrome", "com.google.android.youtube", "com.android.vending", "com.android.settings"));
            assertEquals("android 16 tips", RamblerTextPipeline.processCommitText(yt, "android 16 tips.")); assertEquals(1, dispCnt[0]); assertEquals(EditorInfo.IME_ACTION_SEARCH, lastDisp[0]); assertEquals(EditorInfo.IME_ACTION_SEARCH, yt.lastPerformedAction);
            FakePcn play = new FakePcn(editor("com.android.vending", 0, EditorInfo.IME_ACTION_SEARCH)), sett = new FakePcn(editor("com.android.settings", 0, EditorInfo.IME_ACTION_SEARCH));
            assertEquals("firefox", RamblerTextPipeline.processCommitText(play, "firefox.")); assertEquals(2, dispCnt[0]); assertEquals(EditorInfo.IME_ACTION_SEARCH, play.lastPerformedAction);
            assertEquals("bluetooth", RamblerTextPipeline.processCommitText(sett, "bluetooth.")); assertEquals(3, dispCnt[0]); assertEquals(EditorInfo.IME_ACTION_SEARCH, sett.lastPerformedAction);
            assertEquals("weather tokyo", RamblerTextPipeline.processCommitText(chOmni, "weather tokyo.")); assertEquals(4, dispCnt[0]); assertEquals(EditorInfo.IME_ACTION_GO, chOmni.lastPerformedAction);
            assertEquals("John Doe.", RamblerTextPipeline.processCommitText(chWeb, "John Doe.")); assertEquals(4, dispCnt[0]); assertEquals(0, chWeb.lastPerformedAction);
            FakePcn mlUri = new FakePcn(editor("com.android.chrome", android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_URI | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE, EditorInfo.IME_ACTION_GO));
            assertEquals("multiline.", RamblerTextPipeline.processCommitText(mlUri, "multiline.")); assertEquals(4, dispCnt[0]);
            assertEquals("Great video.", RamblerTextPipeline.processCommitText(new FakePcn(editor("com.google.android.youtube", android.text.InputType.TYPE_CLASS_TEXT, EditorInfo.IME_ACTION_SEND)), "Great video."));
            FakePcn waS = new FakePcn(editor("com.whatsapp", 0, EditorInfo.IME_ACTION_SEARCH));
            assertEquals("dinner receipt", RamblerTextPipeline.processCommitText(waS, "dinner receipt.")); assertEquals(0, waS.lastPerformedAction);
            assertEquals("no enter", RamblerTextPipeline.processCommitText(new FakePcn(editor("com.google.android.youtube", 0, EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_ENTER_ACTION)), "no enter."));
            assertEquals("   ", RamblerTextPipeline.processCommitText(yt, "   ")); assertEquals(4, dispCnt[0]);

            RamblerEnhancementsSettings.writeVoiceSearchEnabled(app, true);
            assertEquals("pizza nearby", RamblerTextPipeline.processCommitText(yt, "pizza nearby, hit search.")); assertEquals(5, dispCnt[0]);
            RamblerCustomInstructionRules.upsertRule(app, new RamblerCustomInstructionRules.Rule("keep_dot", "Keep period", "", Collections.singletonList("com.google.android.youtube"), false,
                    RamblerCustomInstructionRules.OVERRIDE_INHERIT, RamblerCustomInstructionRules.OVERRIDE_INHERIT, RamblerCustomInstructionRules.OVERRIDE_OFF));
            assertEquals("keep my dot.", RamblerTextPipeline.processCommitText(yt, "keep my dot.")); assertEquals(6, dispCnt[0]);
            RamblerEnhancementsSettings.writeSearchStripTrailingPeriod(app, false);
            assertEquals("keep period.", RamblerTextPipeline.processCommitText(play, "keep period.")); assertEquals(7, dispCnt[0]);

            String bk = RamblerBackupManager.exportJson(app);
            assertTrue(bk.contains("\"searchStripTrailingPeriod\": false") && bk.contains("\"autoSearchOnCommitEnabled\": true") && bk.contains("com.android.chrome") && bk.contains("com.google.android.youtube"));
            RamblerEnhancementsSettings.preferencesOrNull(app).edit().clear().commit();
            assertTrue(RamblerEnhancementsSettings.readSearchStripTrailingPeriod(app) && !RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(app) && RamblerEnhancementsSettings.readAutoSearchApps(app).isEmpty());
            assertTrue(RamblerBackupManager.importJson(app, bk).success);
            assertFalse(RamblerEnhancementsSettings.readSearchStripTrailingPeriod(app)); assertTrue(RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(app));
            assertEquals(new LinkedHashSet<>(Arrays.asList("com.android.chrome", "com.google.android.youtube", "com.android.vending", "com.android.settings")), RamblerEnhancementsSettings.readAutoSearchApps(app));
        } finally { RamblerTextPipeline.clearForTesting(); }
    }

    @Test public void waveformSettingsCacheHitsSamePrefsAndInvalidatesOnWrite() {
        RamblerWaveformSettings.writeListeningStyle(app, RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE);
        RamblerWaveformSettings.SettingsSnapshot f = RamblerWaveformSettings.snapshot(app), s = RamblerWaveformSettings.snapshot(app); assertSame(f, s);
        assertTrue(RamblerWaveformSettings.writeListeningStyle(app, RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE));
        RamblerWaveformSettings.SettingsSnapshot t = RamblerWaveformSettings.snapshot(app); assertNotSame(f, t); assertTrue(t.isAndroidWaveListening());
    }

    @Test public void autoUpdaterParsesNestedAssetObjectsAndHonorsPreCancelledFlag() throws InterruptedException {
        String json = "{\"tag_name\":\"v33.0.0\",\"html_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v33.0.0\",\"author\":{\"login\":\"maintainer\",\"meta\":{\"id\":1}},\"body\":\"Release {with braces} and details\",\"assets\":[{\"name\":\"patches-33.0.0.mpp\",\"size\":1024,\"browser_download_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/download/v33.0.0/patches-33.0.0.mpp\"},{\"name\":\"RamblerBangla-v33.0.0-gboard-18.5.4-arm64-v8a.apk\",\"size\":52428800,\"browser_download_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/download/v33.0.0/RamblerBangla-v33.0.0-gboard-18.5.4-arm64-v8a.apk\"},{\"name\":\"SHA256SUMS.txt\",\"size\":256,\"browser_download_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/download/v33.0.0/SHA256SUMS.txt\"}]}";
        RamblerAutoUpdater.ReleaseInfo info = RamblerAutoUpdater.parseLatestReleaseJson(json); assertNotNull(info); assertEquals("v33.0.0", info.tagName);
        assertEquals("RamblerBangla-v33.0.0-gboard-18.5.4-arm64-v8a.apk", info.apkName); assertEquals(52428800L, info.apkSizeBytes);
        assertTrue(info.hasDirectApk() && info.sha256SumsUrl.endsWith("/SHA256SUMS.txt"));
        File stale = new File(app.getCacheDir(), "rambler-bangla-update.apk"); if (stale.exists()) stale.delete();
        int[] cbs = {0}; RamblerAutoUpdater.downloadAndVerifyAsync(app, info, new AtomicBoolean(true), new RamblerAutoUpdater.DownloadCallback() { @Override public void onProgress(int p, long d, long t) { cbs[0]++; } @Override public void onReadyToInstall(File v, String sha) { cbs[0]++; } @Override public void onError(String m) { cbs[0]++; } });
        Thread.sleep(150L); assertEquals(0, cbs[0]); assertFalse(stale.exists());
    }

    @Test public void dictationStatsAndTextPipelineHonorSensitiveGateAndBengaliDari() {
        RamblerDictationStats.resetStats(app); RamblerTextPipeline.clearHistory(app); RamblerFlagRuntime.seedApplicationContext(app);
        assertEquals(4, RamblerDictationStats.countWords("বাংলায় আমি ভালো আছি"));
        assertEquals("এটা পাঠাও", RamblerTextPipeline.stripMatchingSuffix("এটা পাঠাও, hit send\u0964", Collections.singletonList("hit send")));
        assertEquals("আমি ভালো আছি", RamblerTextPipeline.stripTrailingPeriod("আমি ভালো আছি\u0964")); assertEquals("\u0964", RamblerTextPipeline.stripTrailingPeriod("\u0964"));
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true; RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = false; RamblerEnhancementsSettings.writeHistoryEnabled(app, true);
        EditorInfo inc = editor("com.example.vault", 0, EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        assertEquals("Private vault note one two.", RamblerTextPipeline.processCommitText(new FakePcn(inc), "Private vault note one two."));
        assertEquals(0L, RamblerDictationStats.readSnapshot(app).totalWords); assertTrue(RamblerTextPipeline.readHistory(app).isEmpty());
        RamblerDictationStats.resetStats(app); RamblerTextPipeline.clearHistory(app);
    }

    @Test public void atMentionAutoLearnSkipsBareNumbersAndReplaceEntriesRefreshesCache() {
        List<String> auto = RamblerAtMentionStore.extractAutoLearnableTokens("ping @username or 11alex@example.com code 24x7support pin 482910 year 2026 time 5pm ");
        assertTrue(auto.contains("@username") && auto.contains("11alex@example.com") && auto.contains("24x7support"));
        assertFalse(auto.contains("482910") || auto.contains("2026") || auto.contains("5pm"));
        try {
            RamblerAtMentionStore.replaceEntries(app, Collections.singletonList(new RamblerAtMentionStore.Entry("@username", 3, 5000L)));
            List<RamblerAtMentionStore.Entry> rb = RamblerAtMentionStore.readEntries(app); assertEquals(1, rb.size()); assertEquals("@username", rb.get(0).token);
            RamblerAtMentionStore.recordPendingToken(app, "alice@company.org"); assertEquals(1, RamblerAtMentionStore.recordManualTokensFromText(app, "01711223344"));
            RamblerAtMentionStore.resetCacheForTesting(); List<RamblerAtMentionStore.Entry> rel = RamblerAtMentionStore.readEntries(app);
            assertEquals(4, rel.size()); assertTrue("01711223344".equals(rel.get(0).token) || "@company.org".equals(rel.get(0).token));
        } finally { RamblerAtMentionStore.replaceEntries(app, Collections.emptyList()); RamblerAtMentionStore.resetCacheForTesting(); }
    }

    @Test public void backupManagerRoundTripsExpandedSectionsCachesAndPendingFlush() {
        RamblerLearnedFixes.clearAll(app); RamblerAtMentionStore.clearAll(app); RamblerSwiftKeyShortcutsStore.clearAll(app);
        FakeMuseBackend backend = new FakeMuseBackend("RamblerWord"); RamblerMuseStatsBridge.setBackendForTesting(backend);
        try {
            GboardRamblerScriptFixSettings.setEnabled(app, false);
            RamblerLearnedFixes.DictationEdit ed = new RamblerLearnedFixes.DictationEdit(RamblerLearnedFixes.Outcome.EDITED, Collections.singletonList(new RamblerLearnedFixes.EditPair("বারি", "বারি", "বাড়ি")), 1, 1, Collections.emptyList());
            RamblerLearnedFixes.recordEdit(app, ed, 1000L); RamblerLearnedFixes.recordEdit(app, ed, 2000L); assertEquals(1, RamblerLearnedFixes.readActiveFixes(app).size());
            RamblerAtMentionStore.replaceEntries(app, Collections.singletonList(new RamblerAtMentionStore.Entry("@username", 4, 2000L)));
            RamblerSwiftKeyShortcutsStore.putShortcut(app, "!hi", "Hello");
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(app);
            prefs.edit().putBoolean("pref_rambler_hidden_flag_enable_email_provider_completion", false).commit();
            String exp = RamblerBackupManager.exportJson(app);

            GboardRamblerScriptFixSettings.setEnabled(app, true);
            RamblerLearnedFixes.clearAll(app); RamblerAtMentionStore.clearAll(app); RamblerSwiftKeyShortcutsStore.clearAll(app);
            prefs.edit().putBoolean("pref_rambler_hidden_flag_enable_email_provider_completion", true).commit(); backend.words.clear(); backend.addWordsOk = false;

            RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, exp); assertTrue(res.message, res.success);
            assertFalse(GboardRamblerScriptFixSettings.isEnabled(app)); assertEquals(1, RamblerLearnedFixes.readActiveFixes(app).size());
            assertEquals(1, RamblerAtMentionStore.readEntries(app).size()); assertEquals("@username", RamblerAtMentionStore.readEntries(app).get(0).token);
            assertEquals(1, RamblerSwiftKeyShortcutsStore.readShortcuts(app).size());
            assertFalse(prefs.getBoolean("pref_rambler_hidden_flag_enable_email_provider_completion", true));
            assertNotNull(prefs.getString(RamblerBackupManager.PREF_KEY_PENDING_RESTORE_WORDS, null));
            assertEquals(0, RamblerBackupManager.flushPendingDictionaryWords(app, false)); backend.addWordsOk = true;
            assertEquals(0, RamblerBackupManager.flushPendingDictionaryWords(app, false));
            assertEquals(1, RamblerBackupManager.flushPendingDictionaryWords(app, true));
            assertNull(prefs.getString(RamblerBackupManager.PREF_KEY_PENDING_RESTORE_WORDS, null)); assertTrue(backend.words.contains("RamblerWord"));
        } finally { GboardRamblerScriptFixSettings.setEnabled(app, true); RamblerLearnedFixes.clearAll(app); RamblerAtMentionStore.clearAll(app); RamblerSwiftKeyShortcutsStore.clearAll(app); }
    }

    @Test public void clipboardReorderTwoPhaseImageRenameNeverOverwritesAndUsesWeakHolder() {
        long[] temps = RamblerClipboardReorderRuntime.computeNonCollidingTempTimestamps(3, new long[]{1000L, 2000L, 3000L}); assertEquals(3, temps.length);
        Set<Long> seen = new HashSet<>(Arrays.asList(1000L, 2000L, 3000L)); for (long t : temps) assertTrue(t > 0L && seen.add(t));
        long[] edgeT = RamblerClipboardReorderRuntime.computeNonCollidingTempTimestamps(2, new long[]{Long.MAX_VALUE - 1L, Long.MAX_VALUE});
        assertTrue(edgeT.length == 2 && edgeT[0] > 0L && edgeT[1] > 0L && edgeT[0] != edgeT[1]);

        Object clipB = new Object(), clipA = new Object(), clipT = new Object();
        Map<Long, String> disk = new HashMap<>(); disk.put(1000L, "image-B-bytes"); disk.put(2000L, "image-A-bytes");
        Map<Object, Long> clipTs = new HashMap<>(); clipTs.put(clipB, 1000L); clipTs.put(clipA, 2000L); clipTs.put(clipT, 500L);
        List<Object> updated = RamblerClipboardReorderRuntime.executeTwoPhaseUpdates(Arrays.asList(
                new RamblerClipboardReorderRuntime.ClipTimestampUpdate(clipB, 1000L, 2000L, true),
                new RamblerClipboardReorderRuntime.ClipTimestampUpdate(clipA, 2000L, 1000L, true),
                new RamblerClipboardReorderRuntime.ClipTimestampUpdate(clipT, 500L, 600L, false)),
                new long[]{1000L, 2000L, 500L}, new RamblerClipboardReorderRuntime.TimestampRenamer() {
                    @Override public boolean renameImageClip(Object clip, long nm) { assertFalse(disk.containsKey(nm)); String p = disk.remove(clipTs.get(clip)); assertNotNull(p); disk.put(nm, p); clipTs.put(clip, nm); return true; }
                    @Override public void setTextClipTimestamp(Object clip, long nm) { clipTs.put(clip, nm); }
                });
        assertEquals(3, updated.size()); assertEquals("image-B-bytes", disk.get(2000L)); assertEquals("image-A-bytes", disk.get(1000L));
        assertEquals(Long.valueOf(2000L), clipTs.get(clipB)); assertEquals(Long.valueOf(1000L), clipTs.get(clipA)); assertEquals(Long.valueOf(600L), clipTs.get(clipT));
        RamblerClipboardReorderRuntime.DragSession s = new RamblerClipboardReorderRuntime.DragSession(); Object h = new Object(); s.setActiveHolder(h);
        assertNotNull(s.activeHolder); assertSame(h, s.getActiveHolder()); s.setActiveHolder(null); assertNull(s.getActiveHolder());
    }

    @Test public void autoUpdaterPrefersRamblerBanglaApkGuardsBackwardClockAndEnforcesSingleFlight() {
        String j1 = "{\"tag_name\":\"v37.1.0\",\"html_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v37.1.0\",\"body\":\"Notes\",\"assets\":[{\"name\":\"RamblerBangla-v37.1.0-gboard-18.5.4-arm64-v8a.apk\",\"size\":90000000,\"browser_download_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/download/v37.1.0/RamblerBangla-v37.1.0-gboard-18.5.4-arm64-v8a.apk\"},{\"name\":\"helper-debug.apk\",\"size\":1000,\"browser_download_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/download/v37.1.0/helper-debug.apk\"}]}";
        RamblerAutoUpdater.ReleaseInfo first = RamblerAutoUpdater.parseLatestReleaseJson(j1); assertEquals("RamblerBangla-v37.1.0-gboard-18.5.4-arm64-v8a.apk", first.apkName);
        String j2 = "{\"tag_name\":\"v37.1.0\",\"html_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v37.1.0\",\"body\":\"Notes\",\"assets\":[{\"name\":\"helper-debug.apk\",\"size\":1000,\"browser_download_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/download/v37.1.0/helper-debug.apk\"},{\"name\":\"RamblerBangla-v37.1.0-gboard-18.5.4-arm64-v8a.apk\",\"size\":90000000,\"browser_download_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/download/v37.1.0/RamblerBangla-v37.1.0-gboard-18.5.4-arm64-v8a.apk\"}]}";
        assertEquals("RamblerBangla-v37.1.0-gboard-18.5.4-arm64-v8a.apk", RamblerAutoUpdater.parseLatestReleaseJson(j2).apkName);
        assertTrue(RamblerAutoUpdater.shouldAutoCheckNow(0L, 1000L)); assertTrue(RamblerAutoUpdater.shouldAutoCheckNow(5_000_000L, 1_000_000L));
        assertFalse(RamblerAutoUpdater.shouldAutoCheckNow(1_000_000L, 1_060_000L)); assertTrue(RamblerAutoUpdater.shouldAutoCheckNow(1_000_000L, 1_000_000L + RamblerAutoUpdater.AUTO_CHECK_INTERVAL_MS));
        String[] err = {null}; RamblerAutoUpdater.setDownloadInProgressForTesting(true);
        try { RamblerAutoUpdater.downloadAndVerifyAsync(app, first, new AtomicBoolean(false), new RamblerAutoUpdater.DownloadCallback() { @Override public void onProgress(int p, long d, long t) {} @Override public void onReadyToInstall(File v, String sha) {} @Override public void onError(String m) { err[0] = m; } }); }
        finally { RamblerAutoUpdater.setDownloadInProgressForTesting(false); }
        assertTrue(err[0] != null && err[0].toLowerCase(Locale.US).contains("already in progress"));
    }

    @Test public void backupManagerRoundTripsAllSwiftKeySettingsAndBatchesShortcuts() {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(app);
        String[] keys = {RamblerSwiftKeyShortcutsStore.PREF_KEY_SWIFTKEY_ENABLED, RamblerSwiftKeyShortcutsStore.PREF_KEY_SHORTCUTS_ENABLED, RamblerBackupManager.PREF_KEY_SWIFTKEY_SHIFT_CASE, RamblerBackupManager.PREF_KEY_SWIFTKEY_PUNCT_TRIM, RamblerBackupManager.PREF_KEY_SWIFTKEY_TYPING_STATS, RamblerBackupManager.PREF_KEY_SWIFTKEY_AUTO_SPACE, RamblerBackupManager.PREF_KEY_SWIFTKEY_QUICK_PREDICT_SPACE, RamblerBackupManager.PREF_KEY_SWIFTKEY_BACKSPACE_UNDO, RamblerBackupManager.PREF_KEY_SWIFTKEY_AUTO_CAP_I, RamblerBackupManager.PREF_KEY_SWIFTKEY_SHORTCUT_SPACE_EXPAND};
        boolean[] vals = {true, true, true, true, true, false, true, true, true, true};
        SharedPreferences.Editor ed = prefs.edit(); for (int i = 0; i < keys.length; i++) ed.putBoolean(keys[i], vals[i]); ed.commit();
        RamblerSwiftKeyShortcutsStore.replaceShortcuts(app, Arrays.asList(new RamblerSwiftKeyShortcutsStore.Shortcut("!a", "Alpha"), new RamblerSwiftKeyShortcutsStore.Shortcut("!b", "Beta")));
        String json = RamblerBackupManager.exportJson(app);
        for (String sub : new String[]{"\"swiftKeyEnabled\": true", "\"shortcutsEnabled\": true", "\"shiftCaseEnabled\": true", "\"punctTrimEnabled\": true", "\"typingStatsEnabled\": true", "\"autoSpaceEnabled\": false", "\"quickPredictSpaceEnabled\": true", "\"backspaceUndoEnabled\": true", "\"autoCapIEnabled\": true", "\"shortcutSpaceExpandEnabled\": true"}) assertTrue(sub, json.contains(sub));
        SharedPreferences.Editor ed2 = prefs.edit(); for (int i = 0; i < keys.length; i++) ed2.putBoolean(keys[i], !vals[i]); ed2.commit();
        RamblerSwiftKeyShortcutsStore.clearAll(app); assertEquals(0, RamblerSwiftKeyShortcutsStore.countShortcuts(app));
        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, json); assertTrue(res.message, res.success);
        for (int i = 0; i < keys.length; i++) assertEquals(keys[i], vals[i], prefs.getBoolean(keys[i], !vals[i]));
        assertEquals(2, RamblerSwiftKeyShortcutsStore.countShortcuts(app));
    }

    @Test public void directBootLockedGuardsAtMentionWritesAndReloadsSwiftKeyShortcutsOnUnlock() {
        DirectBootCtx sim = new DirectBootCtx(app);
        try {
            sim.locked = false; RamblerAtMentionStore.replaceEntries(sim, Collections.singletonList(new RamblerAtMentionStore.Entry("@ceHandle", 3, 5000L)));
            assertTrue(RamblerSwiftKeyShortcutsStore.putShortcut(sim, "!ce", "CeValue")); RamblerAtMentionStore.resetCacheForTesting(); RamblerSwiftKeyShortcutsStore.resetCacheForTesting();
            sim.locked = true; RamblerAtMentionStore.clearAll(sim); RamblerAtMentionStore.replaceEntries(sim, Collections.singletonList(new RamblerAtMentionStore.Entry("@deHandle", 1, 1000L)));
            assertTrue(RamblerSwiftKeyShortcutsStore.readShortcuts(sim).isEmpty()); assertFalse(RamblerSwiftKeyShortcutsStore.putShortcut(sim, "!de", "DeValue"));
            sim.locked = false; List<RamblerAtMentionStore.Entry> m = RamblerAtMentionStore.readEntries(sim); assertEquals(1, m.size()); assertEquals("@ceHandle", m.get(0).token);
            List<RamblerSwiftKeyShortcutsStore.Shortcut> sc = RamblerSwiftKeyShortcutsStore.readShortcuts(sim); assertEquals(1, sc.size()); assertEquals("!ce", sc.get(0).trigger); assertEquals("CeValue", sc.get(0).expansion);
        } finally { sim.locked = false; RamblerAtMentionStore.clearAll(sim); RamblerAtMentionStore.resetCacheForTesting(); RamblerSwiftKeyShortcutsStore.clearAll(sim); RamblerSwiftKeyShortcutsStore.resetCacheForTesting(); }
    }

    @Test public void activityBoundedSafReadAndSectionNavigatorBackStackWork() {
        RamblerEnhancementsActivity.BoundedReadResult ok = RamblerEnhancementsActivity.readBoundedUtf8(new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8)), 5);
        assertFalse(ok.tooLarge || ok.readError); assertEquals("hello", ok.content);
        RamblerEnhancementsActivity.BoundedReadResult rej = RamblerEnhancementsActivity.readBoundedUtf8(new ByteArrayInputStream("hello!".getBytes(StandardCharsets.UTF_8)), 5);
        assertTrue(rej.tooLarge); assertEquals("", rej.content); assertEquals(5 * 1024 * 1024, RamblerEnhancementsActivity.MAX_SAF_READ_BYTES);
        RamblerEnhancementsActivity.SectionNavigator nav = new RamblerEnhancementsActivity.SectionNavigator(); nav.setRoot(null); assertNull(nav.current());
        assertTrue(nav.navigateTo(RamblerEnhancementsActivity.SECTION_HISTORY)); assertEquals(RamblerEnhancementsActivity.SECTION_HISTORY, nav.current());
        assertTrue(nav.navigateTo(RamblerEnhancementsActivity.SECTION_HISTORY_LIST)); assertEquals(RamblerEnhancementsActivity.SECTION_HISTORY_LIST, nav.current());
        RamblerEnhancementsActivity.SectionNavigator rest = new RamblerEnhancementsActivity.SectionNavigator(); rest.restore(nav.current(), nav.snapshotBackStack());
        assertEquals(RamblerEnhancementsActivity.SECTION_HISTORY_LIST, rest.current()); assertTrue(rest.navigateBack()); assertEquals(RamblerEnhancementsActivity.SECTION_HISTORY, rest.current());
        assertTrue(rest.navigateBack()); assertNull(rest.current()); assertFalse(rest.navigateBack());
    }

    @Test public void settingsBridgeDisambiguatesRegisterVsUnregisterAndReadBooleanAvoidsGetAll() {
        SharedPreferences del = app.getSharedPreferences("read_bool_getall_test", Context.MODE_PRIVATE); del.edit().clear().commit();
        int[] getAllCalls = {0};
        SharedPreferences cntPrefs = (SharedPreferences) Proxy.newProxyInstance(SharedPreferences.class.getClassLoader(), new Class<?>[]{SharedPreferences.class}, (p, m, a) -> {
            if ("getAll".equals(m.getName())) getAllCalls[0]++;
            try { return m.invoke(del, a); } catch (java.lang.reflect.InvocationTargetException e) { throw e.getCause(); }
        });
        assertNull(RamblerEnhancementsSettings.readBooleanOrNull(cntPrefs, "missing_key")); assertEquals(0, getAllCalls[0]);
        del.edit().putBoolean("bool_key", true).commit(); assertEquals(Boolean.TRUE, RamblerEnhancementsSettings.readBooleanOrNull(cntPrefs, "bool_key")); assertEquals(0, getAllCalls[0]);
        del.edit().putString("str_key", "true").commit(); assertEquals(Boolean.TRUE, RamblerEnhancementsSettings.readBooleanOrNull(cntPrefs, "str_key")); assertEquals(1, getAllCalls[0]);
        try {
            FakeGboardPrefsWithUnregister.reset(app); RamblerDynamicConfig.PREFS_CLASS = FakeGboardPrefsWithUnregister.class.getName();
            RamblerDynamicConfig.PREFS_GET_INSTANCE_METHOD = "getInstance"; RamblerEnhancementsSettings.clearGboardBridgeForTesting();
            int[] cbs = {0}; assertTrue(RamblerEnhancementsSettings.registerGboardToggleListener(app, () -> cbs[0]++));
            assertTrue(FakeGboardPrefsWithUnregister.instance.unregisterCalls == 0 && FakeGboardPrefsWithUnregister.instance.registerCalls > 0);
            FakeGboardPrefsWithUnregister.instance.putBoolean(RamblerEnhancementsSettings.PREF_KEY_APPEND_ONLY, true); assertEquals(1, cbs[0]);
            FakeAmbiguousObfuscatedPrefs.reset(app); RamblerDynamicConfig.PREFS_CLASS = FakeAmbiguousObfuscatedPrefs.class.getName(); RamblerEnhancementsSettings.clearGboardBridgeForTesting();
            int[] bCbs = {0}; assertTrue(RamblerEnhancementsSettings.registerGboardToggleListener(app, () -> bCbs[0]++));
            assertTrue(FakeAmbiguousObfuscatedPrefs.instance.aCalls == 0 && FakeAmbiguousObfuscatedPrefs.instance.bCalls == 0);
            FakeAmbiguousObfuscatedPrefs.backing.edit().putBoolean(RamblerEnhancementsSettings.PREF_KEY_APPEND_ONLY, true).commit(); assertEquals(1, bCbs[0]);
        } finally { RamblerEnhancementsSettings.clearGboardBridgeForTesting(); del.edit().clear().commit(); }
    }

    @Test public void waveformExitFadeAtZeroAlphaDoesNotFlashBright() {
        setupShaderRenamed(); FrameLayout h = new FrameLayout(app); h.layout(0, 0, 1080, 144);
        RenamedRamblerDrawable d = new RenamedRamblerDrawable(); d.setBounds(0, 0, 1080, 144);
        RamblerWaveformRuntime.onAttach(h, d); RamblerWaveformRuntime.onSpeechLevel(70, d, h);
        RamblerWaveformRuntime.setSnapshotOverrideForTesting(new RamblerWaveformSettings.SettingsSnapshot(RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE, RamblerWaveformSettings.PROCESSING_PULSE, "#FF614F", "#22D3EE"));
        Canvas c = new Canvas(Bitmap.createBitmap(1080, 144, Bitmap.Config.ARGB_8888));
        d.renamedShader.renamedCollapse = false; d.renamedShader.renamedAlpha = 0.0f; assertTrue(RamblerWaveformRuntime.maybeDraw(d, c));
        d.renamedShader.renamedCollapse = true; d.renamedShader.renamedFade = true; d.renamedShader.renamedAlpha = 0.25f; assertTrue(RamblerWaveformRuntime.maybeDraw(d, c));
        d.renamedShader.renamedAlpha = 0.0f; assertFalse(RamblerWaveformRuntime.maybeDraw(d, c));
    }

    @Test public void versionIs3710AndBackupRoundTripsSlashCommandsWith5MbCap() throws Exception {
        assertEquals("44.4.14", RamblerAutoUpdater.CURRENT_VERSION);
        try {
            RamblerAtMentionStore.replaceEntries(app, Arrays.asList(new RamblerAtMentionStore.Entry("/swarm", 5, 8000L), new RamblerAtMentionStore.Entry("/compact", 3, 7000L), new RamblerAtMentionStore.Entry("@username", 4, 6000L), new RamblerAtMentionStore.Entry("+8801712345678", 2, 5000L)));
            RamblerAtMentionStripRuntime.ResolvedCandidates act = RamblerAtMentionStripRuntime.resolveCandidatesForInput(app, "run /sw", "", 5, false, false);
            assertNotNull(act); assertEquals(1, act.specs.size()); assertEquals("/swarm", act.specs.get(0).text);
            assertNull(RamblerAtMentionStripRuntime.resolveCandidatesForInput(app, "run /sw", "", 5, false, true));
            String json = RamblerBackupManager.exportJson(app); JSONArray arr = new JSONObject(json).getJSONObject("atMentions").getJSONArray("entries");
            Set<String> tokens = new HashSet<>(); for (int i = 0; i < arr.length(); i++) tokens.add(arr.getJSONObject(i).getString("token"));
            assertTrue(tokens.contains("/swarm") && tokens.contains("/compact"));
            RamblerAtMentionStore.clearAll(app); assertEquals(0, RamblerAtMentionStore.countLearned(app));
            RamblerBackupManager.ImportResult imp = RamblerBackupManager.importJson(app, json); assertTrue(imp.message, imp.success);
            List<RamblerAtMentionStore.Entry> rest = RamblerAtMentionStore.readEntries(app); assertEquals(4, rest.size());
            Set<String> restTok = new HashSet<>(); for (RamblerAtMentionStore.Entry e : rest) restTok.add(e.token); assertTrue(restTok.contains("/swarm") && restTok.contains("/compact"));
            char[] big = new char[RamblerBackupManager.MAX_BACKUP_JSON_BYTES + 16]; Arrays.fill(big, 'a');
            RamblerBackupManager.ImportResult tooLarge = RamblerBackupManager.importJson(app, new String(big)); assertFalse(tooLarge.success); assertTrue(tooLarge.message.toLowerCase(Locale.US).contains("too large"));
        } finally { RamblerAtMentionStore.clearAll(app); RamblerAtMentionStore.resetCacheForTesting(); }
        assertEquals(RamblerEnhancementsActivity.SECTION_PERSONALIZED_STRIP, RamblerEnhancementsActivity.normalizeSection(RamblerEnhancementsActivity.SECTION_PERSONALIZED_STRIP));
        assertTrue(RamblerEnhancementsActivity.titleForSection(RamblerEnhancementsActivity.SECTION_PERSONALIZED_STRIP).contains("/"));
        RamblerEnhancementsActivity.SectionNavigator nav = new RamblerEnhancementsActivity.SectionNavigator(); nav.setRoot(null); assertFalse(nav.canGoBack());
        assertTrue(nav.navigateTo(RamblerEnhancementsActivity.SECTION_PERSONALIZED_STRIP) && nav.canGoBack() && nav.navigateBack() && !nav.canGoBack());
    }

    @Test public void voiceOrbSettingsDefaultsLiveKeysSectionAndLegacyBackupCompat() throws Exception {
        try {
            assertFalse(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app) || RamblerEnhancementsSettings.readAutoCollapseOnMic(app) || RamblerEnhancementsSettings.readDirectToVoiceToolbar(app));
            assertTrue(RamblerEnhancementsSettings.readFloatingVoiceToolbarEnabled(app));
            assertEquals(RamblerEnhancementsSettings.FLOATING_ORIENTATION_VERTICAL, RamblerEnhancementsSettings.readFloatingToolbarOrientation(app));
            assertFalse(RamblerEnhancementsSettings.readFloatingToolbarShrunk(app) || RamblerEnhancementsSettings.readFloatingToolbarAutoStart(app));
            assertEquals(RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO, RamblerEnhancementsSettings.readOrbBackspaceChipMode(app));
            assertEquals(RamblerEnhancementsSettings.DEFAULT_ORB_IDLE_DIM_ALPHA, RamblerEnhancementsSettings.readOrbIdleDimAlpha(app), 0.001f);
            assertEquals(RamblerEnhancementsSettings.DEFAULT_FLOATING_TOOLBAR_BUTTON_ORDER, RamblerEnhancementsSettings.readFloatingToolbarButtonOrder(app));
            assertTrue(RamblerEnhancementsSettings.readOrbSideDockEnabled(app) && !RamblerEnhancementsSettings.readRadialWheelQuickActionsEnabled(app) && RamblerEnhancementsSettings.readVoiceControlCommandsEnabled(app));

            assertFalse(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(null) || RamblerEnhancementsSettings.readAutoCollapseOnMic(null) || RamblerEnhancementsSettings.readDirectToVoiceToolbar(null));
            assertTrue(RamblerEnhancementsSettings.readFloatingVoiceToolbarEnabled(null));
            assertEquals(RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO, RamblerEnhancementsSettings.readOrbBackspaceChipMode(null));
            assertEquals(RamblerEnhancementsSettings.DEFAULT_ORB_IDLE_DIM_ALPHA, RamblerEnhancementsSettings.readOrbIdleDimAlpha(null), 0.001f);
            assertEquals(RamblerEnhancementsSettings.DEFAULT_FLOATING_TOOLBAR_BUTTON_ORDER, RamblerEnhancementsSettings.readFloatingToolbarButtonOrder(null));
            assertTrue(RamblerEnhancementsSettings.readOrbSideDockEnabled(null) && !RamblerEnhancementsSettings.readRadialWheelQuickActionsEnabled(null) && RamblerEnhancementsSettings.readVoiceControlCommandsEnabled(null));

            assertTrue(RamblerWaveformSettings.readOrbBorderFollowsWaveform(app));
            assertTrue(RamblerWaveformSettings.writeListeningStyle(app, RamblerWaveformSettings.LISTENING_LIQUID_RIBBON) && RamblerWaveformSettings.writeTuning(app, RamblerWaveformSettings.GLOW_LOOK_IOS_HALO, 2.8f, 1.6f, 1.4f));
            assertEquals(RamblerWaveformSettings.LISTENING_LIQUID_RIBBON, RamblerWaveformSettings.orbBorderSnapshot(app).getListeningStyle());
            assertTrue(RamblerWaveformSettings.writeOrbBorderFollowsWaveform(app, false)); RamblerWaveformSettings.SettingsSnapshot orbDef = RamblerWaveformSettings.orbBorderSnapshot(app);
            assertEquals(RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE, orbDef.getListeningStyle()); assertEquals(RamblerWaveformSettings.PROCESSING_COMET_ORBIT, orbDef.getProcessingStyle());
            assertEquals(RamblerWaveformSettings.GLOW_LOOK_IOS_HALO, orbDef.getGlowLook());
            assertTrue(Math.abs(orbDef.getDotSpacingDp() - 2.8f) < 0.01f && Math.abs(orbDef.getGlowIntensity() - 1.6f) < 0.01f && Math.abs(orbDef.getVoiceResponse() - 1.4f) < 0.01f);

            assertTrue(RamblerWaveformSettings.writeOrbListeningStyle(app, RamblerWaveformSettings.LISTENING_PARTICLE_STREAM) && RamblerWaveformSettings.writeOrbProcessingStyle(app, RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE)
                    && RamblerWaveformSettings.writeOrbListeningColor(app, RamblerWaveformSettings.PRESET_CORAL) && RamblerWaveformSettings.writeOrbProcessingCustomColor(app, "112233"));
            SharedPreferences wp = RamblerWaveformSettings.preferencesOrNull(app);
            assertEquals(RamblerWaveformSettings.PRESET_CORAL, RamblerWaveformSettings.readOrbListeningColorSelection(wp));
            assertEquals(RamblerWaveformSettings.COLOR_SELECTION_CUSTOM, RamblerWaveformSettings.readOrbProcessingColorSelection(wp)); assertEquals("#112233", RamblerWaveformSettings.readOrbProcessingCustomColor(wp));
            RamblerWaveformSettings.SettingsSnapshot orbCust = RamblerWaveformSettings.orbBorderSnapshot(app);
            assertEquals(RamblerWaveformSettings.LISTENING_PARTICLE_STREAM, orbCust.getListeningStyle()); assertEquals(RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE, orbCust.getProcessingStyle());
            assertEquals(RamblerWaveformSettings.PRESET_CORAL, orbCust.getListeningColorValue()); assertEquals("#112233", orbCust.getProcessingColorValue());
            assertTrue(RamblerEnhancementsSettings.isLiveToggleKey(RamblerEnhancementsSettings.PREF_KEY_NATIVE_VOICE_TOOLBAR) && RamblerEnhancementsSettings.isLiveToggleKey(RamblerEnhancementsSettings.PREF_KEY_AUTO_COLLAPSE_ON_MIC) && RamblerEnhancementsSettings.isLiveToggleKey(RamblerEnhancementsSettings.PREF_KEY_DIRECT_TO_VOICE_TOOLBAR));

            RamblerEnhancementsSettings.writeAutoCollapseOnMic(app, true); RamblerBackupManager.ImportResult leg = RamblerBackupManager.importJson(app, "{\"schemaVersion\":1,\"behavior\":{\"stripTrailingPeriod\":true}}");
            assertTrue(leg.message, leg.success); assertTrue(RamblerEnhancementsSettings.readAutoCollapseOnMic(app));
            assertEquals(RamblerEnhancementsActivity.SECTION_VOICE_ORB, RamblerEnhancementsActivity.normalizeSection(RamblerEnhancementsActivity.SECTION_VOICE_ORB));
            assertEquals("Floating Voice Toolbar", RamblerEnhancementsActivity.titleForSection(RamblerEnhancementsActivity.SECTION_VOICE_ORB));
            RamblerEnhancementsActivity.SectionNavigator nav = new RamblerEnhancementsActivity.SectionNavigator(); nav.setRoot(null);
            assertTrue(nav.navigateTo(RamblerEnhancementsActivity.SECTION_VOICE_ORB)); assertEquals(RamblerEnhancementsActivity.SECTION_VOICE_ORB, nav.current());
            assertTrue(nav.navigateBack()); assertNull(nav.current());
            assertEquals(8, RamblerHiddenFlagOverrideRuntime.entries().size()); assertEquals(5, RamblerHiddenFlagOverrideRuntime.voiceEntries().size());
            List<RamblerHiddenFlagOverrideRuntime.Entry> vt = RamblerHiddenFlagOverrideRuntime.voiceToolbarEntries(); assertEquals(4, vt.size());
            Set<String> vtNames = new HashSet<>(); for (RamblerHiddenFlagOverrideRuntime.Entry e : vt) vtNames.add(e.flagName);
            assertTrue(vtNames.containsAll(Arrays.asList("config_global_direct_to_dictation", "show_direct_to_dictation_access_point", "auto_collapse_keyboard_on_first_mic_tap", "enable_global_direct_to_voice_toolbar")));
        } finally { RamblerEnhancementsSettings.preferencesOrNull(app).edit().clear().commit(); }
    }

    @Test public void v3801StartupPreloadSkipOnEnglishMigrationAndDeclutteredAiUi() {
        try {
            assertEquals("Optional Cloud AI (API Key)", RamblerEnhancementsActivity.titleForSection(RamblerEnhancementsActivity.SECTION_AI_ENGINE));
            RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = true; RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT = true;
            GboardRamblerScriptFix.setActiveGboardKeyboard("en-US", "qwerty"); assertFalse(RamblerTextPipeline.shouldPreloadBanglaForCurrentKeyboard(app));
            RamblerEnhancementsSettings.writeNativeVoiceToolbarEnabled(app, true); RamblerEnhancementsSettings.writeAutoCollapseOnMic(app, true);
            RamblerEnhancementsSettings.writeDirectToVoiceToolbar(app, true); RamblerEnhancementsSettings.writeByokCleanupEnabled(app, true); RamblerEnhancementsSettings.writeDirectAsrEnabled(app, true);
            assertTrue(RamblerEnhancementsSettings.migrateV3801DefaultsIfNeeded(app));
            assertFalse(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app) || RamblerEnhancementsSettings.readAutoCollapseOnMic(app) || RamblerEnhancementsSettings.readDirectToVoiceToolbar(app) || RamblerEnhancementsSettings.readByokCleanupEnabled(app) || RamblerEnhancementsSettings.readDirectAsrEnabled(app));

            RamblerEnhancementsSettings.writeNativeVoiceToolbarEnabled(app, true);
            assertFalse(RamblerEnhancementsSettings.migrateV3801DefaultsIfNeeded(app)); assertTrue(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app));
            RamblerEnhancementsSettings.preferencesOrNull(app).edit().clear().commit();
            RamblerEnhancementsSettings.writeByokApiKey(app, "AIza-test-key"); RamblerEnhancementsSettings.writeByokCleanupEnabled(app, true); RamblerEnhancementsSettings.writeDirectAsrEnabled(app, true);
            assertTrue(RamblerEnhancementsSettings.migrateV3801DefaultsIfNeeded(app)); assertTrue(RamblerEnhancementsSettings.readByokCleanupEnabled(app) && RamblerEnhancementsSettings.readDirectAsrEnabled(app));

            assertFalse(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app) || RamblerEnhancementsSettings.readDirectToVoiceToolbar(app));
            assertTrue(RamblerEnhancementsSettings.migrateV3901DefaultsIfNeeded(app));
            assertTrue(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app) && RamblerEnhancementsSettings.readDirectToVoiceToolbar(app) && !RamblerEnhancementsSettings.readAutoCollapseOnMic(app));
            RamblerEnhancementsSettings.writeNativeVoiceToolbarEnabled(app, false); assertFalse(RamblerEnhancementsSettings.migrateV3901DefaultsIfNeeded(app) || RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app));
            RamblerEnhancementsSettings.writeNativeVoiceToolbarEnabled(app, true); RamblerEnhancementsSettings.writeAutoCollapseOnMic(app, true); RamblerEnhancementsSettings.writeDirectToVoiceToolbar(app, true);
            assertTrue(RamblerEnhancementsSettings.migrateV4010DefaultsIfNeeded(app));
            assertFalse(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app) || RamblerEnhancementsSettings.readAutoCollapseOnMic(app) || RamblerEnhancementsSettings.readDirectToVoiceToolbar(app) || RamblerEnhancementsSettings.migrateV4010DefaultsIfNeeded(app));
        } finally { clearPrefs(app); }
    }

    @Test public void clipboardTwoPhaseHandlesPartialFailureDuplicateOriginsAndUnchangedImages() {
        Object clipA = new Object(), clipB = new Object(); Map<Object, Long> tsMap = new HashMap<>(); tsMap.put(clipA, 1000L); tsMap.put(clipB, 2000L);
        RamblerClipboardReorderRuntime.executeTwoPhaseUpdates(Arrays.asList(new RamblerClipboardReorderRuntime.ClipTimestampUpdate(clipA, 1000L, 2000L, true), new RamblerClipboardReorderRuntime.ClipTimestampUpdate(clipB, 2000L, 1000L, true)),
                new long[]{1000L, 2000L}, new long[0], new RamblerClipboardReorderRuntime.TimestampRenamer() {
                    @Override public boolean renameImageClip(Object clip, long nm) { if (clip == clipB) return false; tsMap.put(clip, nm); return true; }
                    @Override public void setTextClipTimestamp(Object clip, long nm) {}
                });
        assertEquals(Long.valueOf(1000L), tsMap.get(clipA)); assertEquals(Long.valueOf(2000L), tsMap.get(clipB));
        Object clip1 = new Object(), clip2 = new Object(); Map<Object, Long> dupMap = new HashMap<>(); dupMap.put(clip1, 2000L); dupMap.put(clip2, 2000L);
        RamblerClipboardReorderRuntime.executeTwoPhaseUpdates(Arrays.asList(new RamblerClipboardReorderRuntime.ClipTimestampUpdate(clip1, 2000L, 1999L, true), new RamblerClipboardReorderRuntime.ClipTimestampUpdate(clip2, 2000L, 2001L, true)),
                new long[]{2000L, 2000L, 1999L}, new long[]{1999L}, new RamblerClipboardReorderRuntime.TimestampRenamer() {
                    @Override public boolean renameImageClip(Object clip, long nm) { if (clip == clip2) return false; assertFalse(nm == 1999L || nm == 2000L); dupMap.put(clip, nm); return true; }
                    @Override public void setTextClipTimestamp(Object clip, long nm) {}
                });
        long final1 = dupMap.get(clip1); assertTrue(final1 > 0L && final1 < 1999L);
    }

    @Test public void nativeBiasingOverrideSyncsBidirectionallyWithUseDictionaryWords() {
        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = true; setupOkiFlagFields();
        RamblerDynamicConfig.HIDDEN_FLAG_FACTORY_CLASS = FakeFlagManager.class.getName(); RamblerDynamicConfig.HIDDEN_FLAG_PRIORITY_CLASS = FakeFlagLayer.class.getName();
        RamblerDynamicConfig.HIDDEN_FLAG_WRITER_FACTORY_METHOD = "editor"; RamblerDynamicConfig.HIDDEN_FLAG_SET_BOOL_METHOD = "setBool"; RamblerFlagRuntime.seedApplicationContext(app);
        assertTrue(RamblerEnhancementsSettings.writeUseDictionaryWords(app, false)); FakeFlagManager.reset(); RamblerEnhancementsSettings.writeLastNativeBiasingOverride(app, "");
        FakeLayeredOkiFlag bf = new FakeLayeredOkiFlag(RamblerFlagRuntime.SEND_WORDS_FLAG, Boolean.FALSE); FakeFlagManager.targetFlag = bf; bf.recompute();
        assertTrue(bf.resolved.equals(Boolean.FALSE) && !RamblerEnhancementsSettings.readUseDictionaryWords(app));
        int bOn = bf.recomputeCount; bf.setNativeOverride(Boolean.TRUE); assertEquals(bOn + 1, bf.recomputeCount); assertEquals(Boolean.TRUE, bf.resolved); assertTrue(RamblerEnhancementsSettings.readUseDictionaryWords(app));
        int bOff = bf.recomputeCount; bf.setNativeOverride(Boolean.FALSE); assertEquals(bOff + 1, bf.recomputeCount); assertEquals(Boolean.FALSE, bf.resolved); assertFalse(RamblerEnhancementsSettings.readUseDictionaryWords(app));

        FakePreferenceGroup root = new FakePreferenceGroup(null), natCat = new FakePreferenceGroup(root), ramCat = new FakePreferenceGroup(root);
        root.children.add(natCat); root.children.add(ramCat); FakeOverrideFlagPreference liveSw = new FakeOverrideFlagPreference(natCat, "enable_user_contact_biasing=false", false);
        natCat.children.add(liveSw); FakeChildPreference entry = new FakeChildPreference(ramCat); ramCat.children.add(entry); RamblerPreferenceLauncher.captureSiblingBiasingSwitch(entry);
        assertTrue(RamblerEnhancementsSettings.writeUseDictionaryWords(app, true));
        assertTrue(liveSw.checked && liveSw.uiUpdateCount == 1 && Boolean.TRUE.equals(bf.layers[FakeFlagLayer.OVERRIDE.slot]) && Boolean.TRUE.equals(bf.resolved) && RamblerEnhancementsSettings.readUseDictionaryWords(app));
        int bOff2 = bf.recomputeCount; bf.setNativeOverride(Boolean.FALSE); assertEquals(bOff2 + 1, bf.recomputeCount); assertEquals(Boolean.FALSE, bf.resolved); assertFalse(RamblerEnhancementsSettings.readUseDictionaryWords(app));
    }

    @Test public void smartCursorAndUndoTranscriptToggleFlagsDefaultOnAndRefreshLive() throws Exception {
        RamblerFlagRuntime.seedApplicationContext(app); setupOkiFlagFields();
        assertTrue(RamblerEnhancementsSettings.isLiveToggleKey(RamblerEnhancementsSettings.PREF_KEY_PRESERVE_TRANSCRIPT_ON_UNDO));
        assertEquals(RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG, RamblerFlagRuntime.PRESERVE_REWRITTEN_TEXT_ON_REVERT_FLAG);
        FakeOkiFlag sc = new FakeOkiFlag(RamblerFlagRuntime.POSITION_CURSOR_AFTER_LAST_DIFF_FLAG, Boolean.FALSE), pu = new FakeOkiFlag(RamblerFlagRuntime.PRESERVE_REWRITTEN_TEXT_ON_REVERT_FLAG, Boolean.FALSE);
        assertEquals(Boolean.FALSE, RamblerFlagRuntime.applyResolvedFlag(sc, Boolean.FALSE)); assertEquals(Boolean.FALSE, RamblerFlagRuntime.applyResolvedFlag(pu, Boolean.FALSE));

        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = true;
        assertTrue(RamblerEnhancementsSettings.readSmartCursorAfterEditEnabled(app) && RamblerEnhancementsSettings.readPreserveTranscriptOnUndoEnabled(app));
        assertTrue(sc.recompute() && Boolean.TRUE.equals(sc.resolved) && pu.recompute() && Boolean.TRUE.equals(pu.resolved));
        assertTrue(RamblerEnhancementsSettings.writeSmartCursorAfterEditEnabled(app, false)); assertEquals(Boolean.FALSE, sc.resolved); assertEquals(1, sc.notifyCount);
        assertTrue(RamblerEnhancementsSettings.writePreserveTranscriptOnUndoEnabled(app, false)); assertEquals(Boolean.FALSE, pu.resolved); assertEquals(1, pu.notifyCount);
        assertFalse(RamblerHiddenFlagOverrideRuntime.isEnabled(app, RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG, true));

        String backup = RamblerBackupManager.exportJson(app); JSONObject root = new JSONObject(backup);
        assertFalse(root.getJSONObject("behavior").getBoolean("preserveTranscriptOnUndo") || root.getJSONObject("hiddenFlags").getBoolean(RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG));
        assertTrue(RamblerEnhancementsSettings.writeSmartCursorAfterEditEnabled(app, true) && Boolean.TRUE.equals(sc.resolved));
        assertTrue(RamblerEnhancementsSettings.writePreserveTranscriptOnUndoEnabled(app, true) && Boolean.TRUE.equals(pu.resolved) && RamblerHiddenFlagOverrideRuntime.isEnabled(app, RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG, false));

        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, backup); assertTrue(res.message, res.success);
        assertFalse(RamblerEnhancementsSettings.readPreserveTranscriptOnUndoEnabled(app) || RamblerHiddenFlagOverrideRuntime.isEnabled(app, RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG, true));
        assertEquals(Boolean.FALSE, pu.resolved);
        RamblerBackupManager.ImportResult up = RamblerBackupManager.importJson(app, "{\"schemaVersion\":1,\"behavior\":{\"preserveTranscriptOnUndo\":true}}");
        assertTrue(up.message, up.success && RamblerEnhancementsSettings.readPreserveTranscriptOnUndoEnabled(app) && RamblerHiddenFlagOverrideRuntime.isEnabled(app, RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG, false));
        assertEquals(Boolean.TRUE, pu.resolved);
        RamblerBackupManager.ImportResult leg = RamblerBackupManager.importJson(app, "{\"schemaVersion\":1,\"hiddenFlags\":{\"rambler_preserve_rewritten_text_on_revert\":false}}");
        assertTrue(leg.message, leg.success && !RamblerEnhancementsSettings.readPreserveTranscriptOnUndoEnabled(app)); assertEquals(Boolean.FALSE, pu.resolved);

        assertTrue(RamblerEnhancementsSettings.writePreserveTranscriptOnUndoEnabled(app, true));
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = false; RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        assertEquals(Boolean.FALSE, RamblerFlagRuntime.applyResolvedFlag(sc, Boolean.FALSE)); assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyResolvedFlag(pu, Boolean.FALSE));
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = false; RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS = true;
        assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyResolvedFlag(pu, Boolean.FALSE));
    }

    private enum FakeRamblerUiState { IDLING, WAITING, LISTENING, PROCESSING, ERROR }
    @SuppressWarnings("unused") private static final class FakeRamblerUiManager { FakeRamblerUiState state = FakeRamblerUiState.IDLING; public FakeRamblerUiState h() { return state; } }
    @SuppressWarnings("unused") private static final class FakeSpacebarAgentic {
        final Context b; final FakeRamblerUiManager c = new FakeRamblerUiManager(); boolean active = true, triggerResult = true; int triggerCount;
        FakeSpacebarAgentic(Context b) { this.b = b; }
        public Context ac() { return b; } public boolean ag() { return active; } public boolean C() { triggerCount++; return triggerResult; }
    }
    private static final class FakeFreeCursorPayload { @Override public String toString() { return "KeyboardTypeAndPayload(keyboardType=free_cursor, payload=MotionEvent)"; } }
    @SuppressWarnings("unused") private static final class FakeAgenticExt { final Context ctx; final EditorInfo editor; FakeAgenticExt(Context c, EditorInfo e) { ctx = c; editor = e; } }
    @SuppressWarnings("unused") private static final class FakeLaunchPref { final Context j; final Intent s; FakeLaunchPref(Context j, Intent s) { this.j = j; this.s = s; } }
    @SuppressWarnings("unused") public interface FakeGboardPrefListener { void onPrefChanged(FakeGboardPrefs p, String k); }
    @SuppressWarnings("unused") public static final class FakeGboardPrefs {
        static FakeGboardPrefs instance; static SharedPreferences backing; final Supplier<SharedPreferences> e = () -> backing;
        private final Map<String, List<FakeGboardPrefListener>> listeners = new HashMap<>();
        static void reset(Context c) { backing = c.getSharedPreferences("fake_gboard_proto_prefs", Context.MODE_PRIVATE); backing.edit().clear().commit(); instance = new FakeGboardPrefs(); }
        public static FakeGboardPrefs getInstance(Context c) { return instance; }
        public void registerListener(FakeGboardPrefListener l, String k) { listeners.computeIfAbsent(k, x -> new ArrayList<>()).add(l); }
        public void putBoolean(String k, boolean v) { backing.edit().putBoolean(k, v).commit(); List<FakeGboardPrefListener> ls = listeners.get(k); if (ls != null) for (FakeGboardPrefListener l : ls) l.onPrefChanged(this, k); }
    }
    @SuppressWarnings("unused") public enum FakeFlagLayer { DEFAULT(0), PHENOTYPE(1), OVERRIDE(4); public final int slot; FakeFlagLayer(int s) { slot = s; } }
    @SuppressWarnings("unused") public static final class FakeFlagEditor { public void setBool(String f, boolean v) { if (FakeFlagManager.targetFlag != null && f.equals(FakeFlagManager.targetFlag.flagName)) FakeFlagManager.targetFlag.setNativeOverride(v); } }
    @SuppressWarnings("unused") public static final class FakeFlagManager { static FakeLayeredOkiFlag targetFlag; static void reset() { targetFlag = null; } public static FakeFlagEditor editor(FakeFlagLayer l) { return new FakeFlagEditor(); } }
    @SuppressWarnings("unused") private static final class FakePreferenceGroup { final FakePreferenceGroup parent; final List<Object> children = new ArrayList<>(); FakePreferenceGroup(FakePreferenceGroup p) { parent = p; } }
    @SuppressWarnings("unused") private static final class FakeChildPreference { final FakePreferenceGroup parent; FakeChildPreference(FakePreferenceGroup p) { parent = p; } }
    @SuppressWarnings("unused") private static final class FakeOverrideFlagPreference {
        final FakePreferenceGroup parent; final String key; boolean checked; int uiUpdateCount;
        FakeOverrideFlagPreference(FakePreferenceGroup p, String k, boolean init) { parent = p; key = k; checked = init; }
        public void k(boolean z) { checked = z; uiUpdateCount++; if (FakeFlagManager.targetFlag != null) FakeFlagManager.targetFlag.setNativeOverride(z); }
    }
    @SuppressWarnings("unused") private static final class FakeLayeredOkiFlag {
        private static final FakeFlagLayer[] LAYERS = FakeFlagLayer.values(); final String flagName; final Object[] layers = new Object[7]; boolean[] ignored; Object resolved; int notifyCount, recomputeCount;
        FakeLayeredOkiFlag(String fn, Object dv) { flagName = fn; layers[FakeFlagLayer.DEFAULT.slot] = dv; resolved = dv; }
        void setNativeOverride(Boolean v) { layers[FakeFlagLayer.OVERRIDE.slot] = v; if (recompute()) notifyListeners(); }
        boolean recompute() { recomputeCount++; Object raw = layers[FakeFlagLayer.OVERRIDE.slot] != null ? layers[FakeFlagLayer.OVERRIDE.slot] : layers[FakeFlagLayer.DEFAULT.slot]; Object next = RamblerFlagRuntime.applyResolvedFlag(this, raw); boolean ch = resolved == null ? next != null : !resolved.equals(next); resolved = next; return ch; }
        void notifyListeners() { notifyCount++; }
    }
    @SuppressWarnings("unused") public interface FakeGboardPrefListenerWithUnreg { void onPrefChanged(FakeGboardPrefsWithUnregister p, String k); }
    @SuppressWarnings("unused") public static final class FakeGboardPrefsWithUnregister {
        static FakeGboardPrefsWithUnregister instance; static SharedPreferences backing; final Supplier<SharedPreferences> e = () -> backing; int unregisterCalls, registerCalls;
        private final Map<String, List<FakeGboardPrefListenerWithUnreg>> listeners = new HashMap<>();
        static void reset(Context c) { backing = c.getSharedPreferences("fake_gboard_unreg_prefs", Context.MODE_PRIVATE); backing.edit().clear().commit(); instance = new FakeGboardPrefsWithUnregister(); }
        public static FakeGboardPrefsWithUnregister getInstance(Context c) { return instance; }
        public void aUnregisterListener(FakeGboardPrefListenerWithUnreg l, String k) { unregisterCalls++; }
        public void registerListener(FakeGboardPrefListenerWithUnreg l, String k) { registerCalls++; listeners.computeIfAbsent(k, x -> new ArrayList<>()).add(l); }
        public void putBoolean(String k, boolean v) { backing.edit().putBoolean(k, v).commit(); List<FakeGboardPrefListenerWithUnreg> ls = listeners.get(k); if (ls != null) for (FakeGboardPrefListenerWithUnreg l : ls) l.onPrefChanged(this, k); }
    }
    @SuppressWarnings("unused") public interface FakeObfuscatedPrefListener { void a(FakeAmbiguousObfuscatedPrefs p, String k); }
    @SuppressWarnings("unused") public static final class FakeAmbiguousObfuscatedPrefs {
        static FakeAmbiguousObfuscatedPrefs instance; static SharedPreferences backing; final Supplier<SharedPreferences> e = () -> backing; int aCalls, bCalls;
        static void reset(Context c) { backing = c.getSharedPreferences("fake_obf_prefs", Context.MODE_PRIVATE); backing.edit().clear().commit(); instance = new FakeAmbiguousObfuscatedPrefs(); }
        public static FakeAmbiguousObfuscatedPrefs getInstance(Context c) { return instance; }
        public void a(FakeObfuscatedPrefListener l, String k) { aCalls++; } public void b(FakeObfuscatedPrefListener l, String k) { bCalls++; }
    }
}
