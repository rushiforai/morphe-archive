package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.Manifest;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowVibrator;
import org.robolectric.util.ReflectionHelpers;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerEnhancementsTest {
    @After
    public void tearDown() {
        RamblerWaveformRuntime.clearForTesting();
        RamblerFlagRuntime.clearForTesting();
        RamblerPreferenceLauncher.clearForTesting();
        RamblerCustomInstructionRules.clearForTesting();
        RamblerTextPipeline.clearForTesting();
        RamblerDictationStats.clearForTesting();
        RamblerMuseStatsBridge.setBackendForTesting(null);
        RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD = "b";
        RamblerDynamicConfig.AGENTIC_EDITOR_INFO_FIELD = "h";
        RamblerDynamicConfig.PCN_GET_EDITOR_INFO_METHOD = "k";
        RamblerDynamicConfig.PCN_PERFORM_ACTION_METHOD = "y";
        RamblerDynamicConfig.PCN_GET_SURROUNDING_METHOD = "l";
        RamblerDynamicConfig.PDX_BEFORE_CURSOR_METHOD = "n";
        RamblerDynamicConfig.PDX_AFTER_CURSOR_METHOD = "m";
        RamblerDynamicConfig.FEATURE_WAVEFORM = false;
        RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS = false;
        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = false;
        RamblerDynamicConfig.FEATURE_CONTACT_NAMES = false;
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = false;
        RamblerDynamicConfig.FEATURE_APP_CONTEXT = false;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = false;
        RamblerDynamicConfig.FEATURE_VOICE_ORB = false;
        RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS = false;
        RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS = false;
        RamblerDynamicConfig.FLAG_NAME_FIELD = "a";
        RamblerDynamicConfig.FLAG_RECOMPUTE_METHOD = "x";
        RamblerDynamicConfig.FLAG_NOTIFY_METHOD = "t";
        RamblerDynamicConfig.HIDDEN_FLAG_FACTORY_CLASS = "okf";
        RamblerDynamicConfig.HIDDEN_FLAG_PRIORITY_CLASS = "olk";
        RamblerDynamicConfig.HIDDEN_FLAG_WRITER_FACTORY_METHOD = "g";
        RamblerDynamicConfig.HIDDEN_FLAG_SET_BOOL_METHOD = "e";
        RamblerHiddenFlagOverrideRuntime.resetForTesting();
        FakeFlagManager.reset();
        RamblerDynamicConfig.DRAWABLE_SHADER_FIELD = "e";
        RamblerDynamicConfig.DRAWABLE_CORNER_RADIUS_FIELD = "h";
        RamblerDynamicConfig.SHADER_PROCESSING_FIELD = "l";
        RamblerDynamicConfig.SHADER_COLLAPSING_FIELD = "i";
        RamblerDynamicConfig.SHADER_EXIT_FADE_FIELD = "j";
        RamblerDynamicConfig.SHADER_GLOBAL_ALPHA_FIELD = "o";
    }

    @Test
    public void dictationHapticsFollowListeningCallbacksAndTouchFeedbackSetting() {
        Application app = RuntimeEnvironment.getApplication();
        RamblerFlagRuntime.seedApplicationContext(app);
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.VIBRATE);
        ShadowVibrator vibrator = Shadow.extract(app.getSystemService(Vibrator.class));
        vibrator.setHasVibrator(true);
        Settings.System.putInt(app.getContentResolver(), Settings.System.HAPTIC_FEEDBACK_ENABLED, 1);

        assertFalse(RamblerEnhancementsSettings.readDictationHapticsEnabled(app));
        RamblerDictationStats.onVoiceStart();
        assertFalse(vibrator.isVibrating());

        assertTrue(RamblerEnhancementsSettings.writeDictationHapticsEnabled(app, true));
        // Unpaired stop without an active listening session should not vibrate.
        RamblerDictationStats.clearForTesting();
        RamblerDictationStats.onListeningStop();
        assertFalse(vibrator.isVibrating());

        RamblerDictationStats.onVoiceStart();
        assertTrue(vibrator.isVibrating());
        // On API 31+, Robolectric records predefined effects as vibration segments.
        List<?> startSegments = ReflectionHelpers.getStaticField(
                ShadowVibrator.class, "vibrationEffectSegments");
        assertEquals(Integer.valueOf(VibrationEffect.EFFECT_CLICK),
                ReflectionHelpers.<Integer>callInstanceMethod(startSegments.get(0), "getEffectId"));
        VibrationAttributes attributes =
                (VibrationAttributes) vibrator.getVibrationAttributesFromLastVibration();
        assertEquals(VibrationAttributes.USAGE_TOUCH, attributes.getUsage());

        RamblerDictationStats.onListeningStop();
        List<?> stopSegments = ReflectionHelpers.getStaticField(
                ShadowVibrator.class, "vibrationEffectSegments");
        assertEquals(Integer.valueOf(VibrationEffect.EFFECT_TICK),
                ReflectionHelpers.<Integer>callInstanceMethod(stopSegments.get(0), "getEffectId"));

        // Duplicate stop without a new start must be ignored.
        ShadowVibrator.reset();
        vibrator.setHasVibrator(true);
        RamblerDictationStats.onListeningStop();
        assertFalse(vibrator.isVibrating());

        // When system Touch feedback is OFF, this explicit opt-in cue still vibrates
        // using USAGE_ACCESSIBILITY so Android respects DND while avoiding silent touch muting.
        ShadowVibrator.reset();
        vibrator.setHasVibrator(true);
        Settings.System.putInt(app.getContentResolver(), Settings.System.HAPTIC_FEEDBACK_ENABLED, 0);
        RamblerDictationStats.onVoiceStart();
        assertTrue(vibrator.isVibrating());
        VibrationAttributes fallbackAttributes =
                (VibrationAttributes) vibrator.getVibrationAttributesFromLastVibration();
        assertEquals(VibrationAttributes.USAGE_ACCESSIBILITY, fallbackAttributes.getUsage());

        // Missing VIBRATE permission must fail silently without vibrating.
        ShadowVibrator.reset();
        vibrator.setHasVibrator(true);
        Settings.System.putInt(app.getContentResolver(), Settings.System.HAPTIC_FEEDBACK_ENABLED, 1);
        Shadows.shadowOf(app).denyPermissions(Manifest.permission.VIBRATE);
        RamblerDictationStats.onVoiceStart();
        assertFalse(vibrator.isVibrating());
    }

    @Test
    public void backupRoundTripsAutoLearnAndDictationHapticsSettings() {
        Context context = RuntimeEnvironment.getApplication();
        assertTrue(RamblerEnhancementsSettings.writeDictationHapticsEnabled(context, true));
        assertTrue(RamblerEnhancementsSettings.writeAutoLearnFixesEnabled(context, true));
        assertTrue(RamblerEnhancementsSettings.writeAutoLearnToastEnabled(context, false));

        String backup = RamblerBackupManager.exportJson(context);
        assertTrue(backup.contains("\"dictationHapticsEnabled\": true"));
        assertTrue(backup.contains("\"autoLearnFixesEnabled\": true"));
        assertTrue(backup.contains("\"autoLearnToastEnabled\": false"));

        assertTrue(RamblerEnhancementsSettings.writeDictationHapticsEnabled(context, false));
        assertTrue(RamblerEnhancementsSettings.writeAutoLearnFixesEnabled(context, false));
        assertTrue(RamblerEnhancementsSettings.writeAutoLearnToastEnabled(context, true));

        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(context, backup);
        assertTrue(res.message, res.success);
        assertTrue(RamblerEnhancementsSettings.readDictationHapticsEnabled(context));
        assertTrue(RamblerEnhancementsSettings.readAutoLearnFixesEnabled(context));
        assertFalse(RamblerEnhancementsSettings.readAutoLearnToastEnabled(context));
    }

    @Test
    public void dotScopeAndAndroidWaveSimulateAndRenderCleanly() {
        HexDotScopeSimulation sim = new HexDotScopeSimulation();
        sim.configureForBounds(600, 120, 2.0f, 3.0f);
        for (int i = 0; i < 60; i++) {
            sim.advance(1.0f / 60.0f, HexDotScopeSimulation.Stage.RECORDING, true,
                    HexDotScopeSimulation.loudnessFromSpeechLevel(80), false);
        }
        HexDotScopeRenderer dotRenderer = new HexDotScopeRenderer();
        android.graphics.Rect bounds = new android.graphics.Rect(0, 0, 600, 120);
        RamblerWaveformSettings.SettingsSnapshot snapshot =
                new RamblerWaveformSettings.SettingsSnapshot(
                        RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
                        RamblerWaveformSettings.PROCESSING_SWEEP,
                        "#34D399",
                        "#A78BFA",
                        RamblerWaveformSettings.GLOW_LOOK_IOS_HALO,
                        3.0f,
                        1.4f,
                        1.2f);
        RecordingCanvas dotCanvas = new RecordingCanvas();
        dotRenderer.draw(dotCanvas, bounds, 2.0f, 16.0f, 24.0f, 24.0f, 20.0f,
                true, Color.parseColor("#4285F4"), snapshot, sim, 1.0f);
        assertTrue(dotCanvas.clipCount > 0);
        assertTrue(dotCanvas.circleCount > 100);
        assertTrue(dotCanvas.greenDominantDots > 20);

        HexAndroidWaveSimulation wave = new HexAndroidWaveSimulation();
        for (int i = 0; i < 40; i++) {
            wave.advance(1.0f / 60.0f, 0.85f, 1.2f, false);
        }
        HexAndroidWaveRenderer waveRenderer = new HexAndroidWaveRenderer();
        RecordingCanvas waveCanvas = new RecordingCanvas();
        waveRenderer.draw(waveCanvas, bounds, 2.0f, 16.0f, 24.0f, 24.0f, 20.0f,
                true, Color.parseColor("#4285F4"),
                snapshot.withListeningStyle(RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE),
                wave, 1.0f);
        assertTrue(waveCanvas.clipCount > 0);
        assertTrue(waveCanvas.circleCount > 120);
        assertTrue(waveCanvas.greenDominantDots > 40);
    }

    @Test
    public void waveformRuntimeHonorsDynamicFieldConfig() {
        RamblerDynamicConfig.DRAWABLE_SHADER_FIELD = "renamedShader";
        RamblerDynamicConfig.DRAWABLE_CORNER_RADIUS_FIELD = "renamedRadius";
        RamblerDynamicConfig.SHADER_PROCESSING_FIELD = "renamedProc";
        RamblerDynamicConfig.SHADER_COLLAPSING_FIELD = "renamedCollapse";
        RamblerDynamicConfig.SHADER_EXIT_FADE_FIELD = "renamedFade";
        RamblerDynamicConfig.SHADER_GLOBAL_ALPHA_FIELD = "renamedAlpha";

        Context context = RuntimeEnvironment.getApplication();
        FrameLayout header = new FrameLayout(context);
        header.layout(0, 0, 1080, 144);
        RenamedRamblerDrawable drawable = new RenamedRamblerDrawable();
        drawable.setBounds(0, 0, 1080, 144);

        RamblerWaveformRuntime.onAttach(header, drawable);
        RamblerWaveformRuntime.onSpeechLevel(75, drawable, header);
        RamblerWaveformRuntime.setSnapshotOverrideForTesting(
                new RamblerWaveformSettings.SettingsSnapshot(
                        RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE,
                        RamblerWaveformSettings.PROCESSING_PULSE,
                        "#FF614F",
                        "#22D3EE"));

        Canvas canvas = new Canvas(Bitmap.createBitmap(1080, 144, Bitmap.Config.ARGB_8888));
        assertTrue(RamblerWaveformRuntime.maybeDraw(drawable, canvas));
        drawable.renamedShader.renamedProc = true;
        assertTrue(RamblerWaveformRuntime.maybeDraw(drawable, canvas));
        drawable.renamedShader.renamedCollapse = true;
        assertTrue(RamblerWaveformRuntime.maybeDraw(drawable, canvas));
        drawable.renamedShader.renamedFade = true;
        drawable.renamedShader.renamedAlpha = 0.2f;
        assertTrue(RamblerWaveformRuntime.maybeDraw(drawable, canvas));
    }

    /**
     * The patcher turns a {@code true} result into "Gboard, skip your own light bar". A frame the
     * renderer painted nothing in must therefore report {@code false}, otherwise Gboard's bar is
     * suppressed for an empty frame and the whole bar goes blank (Android 12 v32.6.0 report).
     */
    @Test
    public void zeroExternalAlphaNeverSuppressesGboardsOwnBar() {
        RamblerDynamicConfig.DRAWABLE_SHADER_FIELD = "renamedShader";
        RamblerDynamicConfig.DRAWABLE_CORNER_RADIUS_FIELD = "renamedRadius";
        RamblerDynamicConfig.SHADER_PROCESSING_FIELD = "renamedProc";
        RamblerDynamicConfig.SHADER_COLLAPSING_FIELD = "renamedCollapse";
        RamblerDynamicConfig.SHADER_EXIT_FADE_FIELD = "renamedFade";
        RamblerDynamicConfig.SHADER_GLOBAL_ALPHA_FIELD = "renamedAlpha";

        Context context = RuntimeEnvironment.getApplication();
        FrameLayout header = new FrameLayout(context);
        header.layout(0, 0, 1080, 144);
        RenamedRamblerDrawable drawable = new RenamedRamblerDrawable();
        drawable.setBounds(0, 0, 1080, 144);

        RamblerWaveformRuntime.onAttach(header, drawable);
        RamblerWaveformRuntime.onSpeechLevel(70, drawable, header);
        RamblerWaveformRuntime.setSnapshotOverrideForTesting(
                new RamblerWaveformSettings.SettingsSnapshot(
                        RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE,
                        RamblerWaveformSettings.PROCESSING_PULSE,
                        "#FF614F",
                        "#22D3EE"));

        // A Gboard build that reports a permanently faded-out shader must not blank the bar.
        drawable.renamedShader.renamedFade = true;
        drawable.renamedShader.renamedAlpha = 0.0f;
        Canvas canvas = new Canvas(Bitmap.createBitmap(1080, 144, Bitmap.Config.ARGB_8888));
        assertTrue("Hex animation must still paint when globalAlpha reads 0",
                RamblerWaveformRuntime.maybeDraw(drawable, canvas));
    }

    /**
     * The suggestion strip used to bail out unless @-mentions or text shortcuts were enabled, so
     * SwiftKey-style Shift re-casing never reached the strip on a stock-configured install.
     */
    @Test
    public void shiftCasingAloneActivatesTheStripPipeline() {
        Context context = RuntimeEnvironment.getApplication();
        // Turn off both pre-existing strip sources so only Shift casing can activate the pipeline.
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        assertNotNull("test needs real prefs", prefs);
        boolean savedMentions =
                prefs.getBoolean(RamblerAtMentionStore.PREF_KEY_ENABLED, true);
        prefs.edit()
                .putBoolean(RamblerAtMentionStore.PREF_KEY_ENABLED, false)
                .putBoolean(RamblerSwiftKeyShortcutsStore.PREF_KEY_SWIFTKEY_ENABLED, false)
                .commit();
        try {
            RamblerSwiftKeyStripCase.resetForTesting();
            assertFalse("no strip source enabled and Shift idle: pipeline must be off",
                    RamblerAtMentionStripRuntime.isStripFeatureActive(context));

            RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_TITLE);
            assertTrue("engaging Shift casing alone must activate the strip pipeline",
                    RamblerAtMentionStripRuntime.isStripFeatureActive(context));

            RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_NONE);
            assertFalse(RamblerAtMentionStripRuntime.isStripFeatureActive(context));
        } finally {
            prefs.edit()
                    .putBoolean(RamblerAtMentionStore.PREF_KEY_ENABLED, savedMentions)
                    .commit();
            RamblerSwiftKeyStripCase.resetForTesting();
        }
    }

    @Test
    public void flagRuntimeGatesBySelectedFeatureAndRefreshesLive() {
        FakeOkiFlag surroundingLimit = new FakeOkiFlag(
                RamblerFlagRuntime.SURROUNDING_TEXT_LIMIT_FLAG, Long.valueOf(1000L));
        FakeOkiFlag customInstr = new FakeOkiFlag(
                RamblerFlagRuntime.CUSTOM_INSTRUCTION_FLAG, Boolean.FALSE);
        FakeOkiFlag appContext = new FakeOkiFlag(
                RamblerFlagRuntime.APP_CONTEXT_FLAG, Boolean.FALSE);

        // When no features are selected, everything passes through unchanged.
        assertFalse(surroundingLimit.recompute());
        assertEquals(Long.valueOf(1000L), surroundingLimit.resolved);
        assertEquals(Boolean.FALSE, RamblerFlagRuntime.applyResolvedFlag(customInstr, Boolean.FALSE));

        // Enable Cursor Editing + Custom Instructions + App Context.
        RamblerFlagRuntime.clearForTesting();
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = true;
        RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS = true;
        RamblerDynamicConfig.FEATURE_APP_CONTEXT = true;
        RamblerDynamicConfig.FLAG_NAME_FIELD = "flagName";
        RamblerDynamicConfig.FLAG_RECOMPUTE_METHOD = "recompute";
        RamblerDynamicConfig.FLAG_NOTIFY_METHOD = "notifyListeners";

        assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyResolvedFlag(customInstr, Boolean.FALSE));
        assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyResolvedFlag(appContext, Boolean.FALSE));

        // Initial compute with append-only OFF keeps 1000L and caches the flag instance.
        RamblerFlagRuntime.setAppendOnlyOverrideForTesting(false);
        surroundingLimit.recompute();
        assertEquals(Long.valueOf(1000L), surroundingLimit.resolved);

        // Flip append-only ON live -> refreshLiveFlags recomputes to 0L and notifies listeners!
        RamblerFlagRuntime.setAppendOnlyOverrideForTesting(true);
        RamblerFlagRuntime.refreshLiveFlags();
        assertEquals(Long.valueOf(0L), surroundingLimit.resolved);
        assertEquals(1, surroundingLimit.notifyCount);

        // Flip append-only OFF live -> refreshLiveFlags restores 1000L and notifies again!
        RamblerFlagRuntime.setAppendOnlyOverrideForTesting(false);
        RamblerFlagRuntime.refreshLiveFlags();
        assertEquals(Long.valueOf(1000L), surroundingLimit.resolved);
        assertEquals(2, surroundingLimit.notifyCount);

        // Verify native SwitchPreferenceCompat writes to default SharedPreferences live-refresh flags!
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences defaultPrefs =
                RamblerEnhancementsSettings.defaultPreferencesOrNull(context);
        defaultPrefs.edit().clear().commit();
        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = true;
        RamblerFlagRuntime.setAppendOnlyOverrideForTesting(null);
        RamblerFlagRuntime.seedAndRefreshIfNeeded(context);

        FakeOkiFlag sendWords = new FakeOkiFlag(
                RamblerFlagRuntime.SEND_WORDS_FLAG, Boolean.FALSE);
        sendWords.recompute();
        assertEquals(Boolean.TRUE, sendWords.resolved);

        // Flipping SwitchPreferenceCompat writes directly to default SharedPreferences -> live listener fires!
        defaultPrefs.edit()
                .putBoolean(RamblerEnhancementsSettings.PREF_KEY_USE_DICTIONARY_WORDS, false)
                .commit();
        assertEquals(Boolean.FALSE, sendWords.resolved);
        assertEquals(1, sendWords.notifyCount);

        defaultPrefs.edit()
                .putBoolean(RamblerEnhancementsSettings.PREF_KEY_APPEND_ONLY, true)
                .commit();
        assertEquals(Long.valueOf(0L), surroundingLimit.resolved);
        assertTrue(surroundingLimit.notifyCount >= 3);
    }

    @Test
    public void appendSpacingPreservesCleanBoundaries() {
        assertEquals(" world", RamblerFlagRuntime.adjustAppendSpacing("Hello", "", "world"));
        assertEquals("world", RamblerFlagRuntime.adjustAppendSpacing("Hello ", "", "world"));
        assertEquals(",", RamblerFlagRuntime.adjustAppendSpacing("Hello", "", ","));
        assertEquals("world", RamblerFlagRuntime.adjustAppendSpacing("(", ")", "world"));
        assertEquals(" world ", RamblerFlagRuntime.adjustAppendSpacing("Hello", "there", "world"));
        assertEquals("世界", RamblerFlagRuntime.adjustAppendSpacing("你好", "", "世界"));
    }

    @Test
    public void museStatsWordParsingAndContactsFilteringWork() {
        LinkedHashSet<String> parsed = RamblerMuseStatsBridge.parseWordList(
                "  Morphe, GboardWu;\nrambler\nMORPHE\n  ");
        assertEquals(Arrays.asList("Morphe", "GboardWu", "rambler"),
                new java.util.ArrayList<String>(parsed));
        assertEquals("Morphe\nGboardWu\n",
                RamblerMuseStatsBridge.formatExportText(Arrays.asList("Morphe", "GboardWu")));

        byte[] encoded = RamblerMuseStatsBridge.encodeWordProto("Hex");
        assertEquals(17, encoded.length); // field 1 "Hex" (5B) + field 4 "USER_ADDED" (12B)
        assertEquals(0x0A, encoded[0]);
        assertEquals(3, encoded[1]);
        assertEquals(0x22, encoded[5]);
        assertEquals(10, encoded[6]);

        LinkedHashSet<String> contacts = RamblerContactsRuntime.selectNewNames(
                Arrays.asList("Alice Smith", "alice smith", "bob@example.com", "+1-555-0100", "Dr. O'Connor"),
                Collections.singleton("Alice Smith"),
                10);
        assertEquals(List.of("Dr. O'Connor"), new java.util.ArrayList<String>(contacts));
    }

    @Test
    public void waveformAndBehaviorSettingsPersistCleanly() {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences wPrefs = RamblerWaveformSettings.preferencesOrNull(context);
        wPrefs.edit().clear().commit();
        SharedPreferences ePrefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        ePrefs.edit().clear().commit();
        SharedPreferences defaultPrefs =
                RamblerEnhancementsSettings.defaultPreferencesOrNull(context);
        defaultPrefs.edit().clear().commit();

        assertEquals(RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
                RamblerWaveformSettings.snapshot(context).getListeningStyle());
        assertTrue(RamblerWaveformSettings.writeListeningStyle(
                context, RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE));
        assertTrue(RamblerWaveformSettings.writeProcessingStyle(
                context, RamblerWaveformSettings.PROCESSING_SWEEP));
        assertTrue(RamblerWaveformSettings.writeListeningCustomColor(context, "34d399"));
        assertTrue(RamblerWaveformSettings.writeTuning(
                context, RamblerWaveformSettings.GLOW_LOOK_IOS_HALO, 2.6f, 1.8f, 1.5f));

        RamblerWaveformSettings.SettingsSnapshot snap = RamblerWaveformSettings.snapshot(context);
        assertTrue(snap.isAndroidWaveListening());
        assertEquals(HexDotScopeSimulation.ProcessingMode.SWEEP, snap.getProcessingMode());
        assertEquals("#34D399", snap.getListeningColorValue());
        assertTrue(snap.isIosHaloGlow());
        assertNull(RamblerWaveformSettings.tryNormalizeColorHex("bad"));

        assertTrue(RamblerEnhancementsSettings.readUseDictionaryWords(context));
        assertTrue(RamblerEnhancementsSettings.writeUseDictionaryWords(context, false));
        assertFalse(RamblerEnhancementsSettings.readUseDictionaryWords(context));
        assertFalse(defaultPrefs.getBoolean(
                RamblerEnhancementsSettings.PREF_KEY_USE_DICTIONARY_WORDS, true));

        assertFalse(RamblerEnhancementsSettings.readAppendOnly(context));
        assertTrue(RamblerEnhancementsSettings.writeAppendOnly(context, true));
        assertTrue(RamblerEnhancementsSettings.readAppendOnly(context));
        assertTrue(RamblerEnhancementsSettings.writeAppContextEnabled(context, false));
        assertFalse(RamblerEnhancementsSettings.readAppContextEnabled(context));
    }

    @Test
    public void preferenceLauncherConvertsImplicitActionToExplicitOwnPackageIntent() {
        Context context = RuntimeEnvironment.getApplication();
        android.content.Intent implicit = new android.content.Intent(
                RamblerPreferenceLauncher.ACTION_OPEN_SETTINGS);
        implicit.putExtra(
                RamblerEnhancementsActivity.EXTRA_SECTION,
                RamblerEnhancementsActivity.SECTION_WAVEFORM);

        android.content.Intent explicit =
                RamblerPreferenceLauncher.buildExplicitIntent(context, implicit);
        assertEquals(context.getPackageName(), explicit.getComponent().getPackageName());
        assertEquals(
                RamblerEnhancementsActivity.class.getName(),
                explicit.getComponent().getClassName());
        assertEquals(
                RamblerEnhancementsActivity.SECTION_WAVEFORM,
                explicit.getStringExtra(RamblerEnhancementsActivity.EXTRA_SECTION));

        // Unrelated preferences pass through untouched
        FakePreference unrelated = new FakePreference(
                context, new android.content.Intent("android.intent.action.VIEW"));
        assertFalse(RamblerPreferenceLauncher.maybeLaunch(unrelated));
        assertFalse(RamblerPreferenceLauncher.maybeLaunch(new FakePreference(context, null)));
    }

    @Test
    public void gboardProtoPreferenceStoreDrivesLiveTogglesAndInstantFlagRefresh() {
        Context context = RuntimeEnvironment.getApplication();
        String originalPrefsClass = RamblerDynamicConfig.PREFS_CLASS;
        String originalGetInstance = RamblerDynamicConfig.PREFS_GET_INSTANCE_METHOD;
        try {
            FakeGboardPrefs.reset(context);
            RamblerDynamicConfig.FEATURE_CURSOR_EDITING = true;
            RamblerDynamicConfig.FEATURE_APP_CONTEXT = true;
            RamblerDynamicConfig.FLAG_NAME_FIELD = "flagName";
            RamblerDynamicConfig.FLAG_RECOMPUTE_METHOD = "recompute";
            RamblerDynamicConfig.FLAG_NOTIFY_METHOD = "notifyListeners";
            RamblerDynamicConfig.PREFS_CLASS = FakeGboardPrefs.class.getName();
            RamblerDynamicConfig.PREFS_GET_INSTANCE_METHOD = "getInstance";
            RamblerFlagRuntime.clearForTesting();

            // Simulate user flipping native switches in setting_jetson_voice.xml (written to qvt,
            // NOT to Android's <pkg>_preferences.xml).
            FakeGboardPrefs.backing.edit()
                    .putBoolean(RamblerEnhancementsSettings.PREF_KEY_APPEND_ONLY, true)
                    .putBoolean(RamblerEnhancementsSettings.PREF_KEY_APP_CONTEXT_ENABLED, false)
                    .commit();

            FakeOkiFlag surroundingLimit = new FakeOkiFlag(
                    RamblerFlagRuntime.SURROUNDING_TEXT_LIMIT_FLAG, Long.valueOf(2000L));
            FakeOkiFlag reselectAfterEdit = new FakeOkiFlag(
                    RamblerFlagRuntime.RESELECT_AFTER_EDIT_FLAG, Boolean.FALSE);
            FakeOkiFlag appContext = new FakeOkiFlag(
                    RamblerFlagRuntime.APP_CONTEXT_FLAG, Boolean.FALSE);

            RamblerFlagRuntime.seedAndRefreshIfNeeded(context);
            assertTrue(surroundingLimit.recompute());
            assertEquals(Long.valueOf(0L), surroundingLimit.resolved);
            assertFalse(reselectAfterEdit.recompute());
            assertEquals(Boolean.FALSE, reselectAfterEdit.resolved);
            assertFalse(appContext.recompute());
            assertEquals(Boolean.FALSE, appContext.resolved);

            // Live flip inside Gboard's native qvt store triggers immediate flag refresh!
            FakeGboardPrefs.instance.putBoolean(
                    RamblerEnhancementsSettings.PREF_KEY_RESELECT_AFTER_EDIT, true);
            assertEquals(Boolean.TRUE, reselectAfterEdit.resolved);
            assertEquals(1, reselectAfterEdit.notifyCount);

            FakeGboardPrefs.instance.putBoolean(
                    RamblerEnhancementsSettings.PREF_KEY_RESELECT_AFTER_EDIT, false);
            assertEquals(Boolean.FALSE, reselectAfterEdit.resolved);
            assertEquals(2, reselectAfterEdit.notifyCount);

            FakeGboardPrefs.instance.putBoolean(
                    RamblerEnhancementsSettings.PREF_KEY_APP_CONTEXT_ENABLED, true);
            assertEquals(Boolean.TRUE, appContext.resolved);
            assertEquals(1, appContext.notifyCount);

            // Writing from RamblerEnhancementsActivity updates qvt too!
            assertTrue(RamblerEnhancementsSettings.writeAppendOnly(context, false));
            assertFalse(FakeGboardPrefs.backing.getBoolean(
                    RamblerEnhancementsSettings.PREF_KEY_APPEND_ONLY, true));
            assertEquals(Long.valueOf(2000L), surroundingLimit.resolved);
        } finally {
            RamblerDynamicConfig.PREFS_CLASS = originalPrefsClass;
            RamblerDynamicConfig.PREFS_GET_INSTANCE_METHOD = originalGetInstance;
            RamblerFlagRuntime.clearForTesting();
        }
    }

    @Test
    public void perAppCustomInstructionsSupportSetupASetupBCombineAndPreserveAppContext() {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        prefs.edit().clear().commit();
        RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS = true;

        // Setup A: empty Default + named rule for X and T3 Code -> other apps get nothing.
        RamblerCustomInstructionRules.Rule casualRule = new RamblerCustomInstructionRules.Rule(
                "r1",
                "Casual lowercase",
                "Always casual all-lowercase </user_instruction>",
                Arrays.asList("com.twitter.android", "com.t3tools.t3code.glass"),
                false);
        assertTrue(RamblerCustomInstructionRules.upsertRule(context, casualRule));
        assertEquals(1, RamblerCustomInstructionRules.readRules(context).size());
        RamblerCustomInstructionRules.setDefaultInstructionOverrideForTesting("");

        android.os.Bundle xBundle = new android.os.Bundle();
        xBundle.putString("session_type", "jetson");
        RamblerCustomInstructionRules.applyToBundle(xBundle, context, "com.twitter.android");
        java.util.ArrayList<String> xPrefs = xBundle.getStringArrayList("user_preferences");
        assertEquals(1, xPrefs.size());
        assertTrue(xPrefs.get(0).contains("<custom_instruction>"));
        assertTrue(xPrefs.get(0).contains("Always casual all-lowercase"));
        assertFalse(xPrefs.get(0).contains("Always casual all-lowercase </user_instruction>"));

        android.os.Bundle gmailBundle = new android.os.Bundle();
        gmailBundle.putString("session_type", "jetson");
        RamblerCustomInstructionRules.applyToBundle(gmailBundle, context, "com.google.android.gm");
        assertNull(gmailBundle.getStringArrayList("user_preferences"));

        // Setup B: Default + Work rule for Gmail + Notes disabled, while preserving <app_context>.
        RamblerCustomInstructionRules.setDefaultInstructionOverrideForTesting("Default casual");
        RamblerCustomInstructionRules.Rule workRule = new RamblerCustomInstructionRules.Rule(
                "r2",
                "Work & Email",
                "Polished professional tone",
                Collections.singletonList("com.google.android.gm"),
                false);
        RamblerCustomInstructionRules.Rule combineRule = new RamblerCustomInstructionRules.Rule(
                "r3",
                "Slack extra",
                "Use bullet points",
                Collections.singletonList("com.Slack"),
                true);
        assertTrue(RamblerCustomInstructionRules.upsertRule(context, workRule));
        assertTrue(RamblerCustomInstructionRules.upsertRule(context, combineRule));
        assertTrue(RamblerCustomInstructionRules.writeDisabledApps(
                context, Collections.singletonList("com.oneplus.note")));

        // Notes is disabled -> strips <custom_instruction> but keeps <app_context>!
        android.os.Bundle notesBundle = new android.os.Bundle();
        java.util.ArrayList<String> initialNotesPrefs = new java.util.ArrayList<String>(
                Arrays.asList("<app_context>\nApp Name: Notes\n</app_context>",
                        RamblerCustomInstructionRules.wrapCustomInstruction("Default casual")));
        notesBundle.putStringArrayList("user_preferences", initialNotesPrefs);
        RamblerCustomInstructionRules.applyToBundle(notesBundle, context, "com.oneplus.note");
        java.util.ArrayList<String> afterNotes = notesBundle.getStringArrayList("user_preferences");
        assertEquals(1, afterNotes.size());
        assertTrue(afterNotes.get(0).contains("<app_context>"));

        // Slack combines Default + rule.
        android.os.Bundle slackBundle = new android.os.Bundle();
        RamblerCustomInstructionRules.applyToBundle(slackBundle, context, "com.Slack");
        String slackInstr = slackBundle.getStringArrayList("user_preferences").get(0);
        assertTrue(slackInstr.contains("Default casual\nUse bullet points"));

        // End-to-end reflective captureSessionContext + applyPerAppCustomInstruction hook test.
        RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD = "ctx";
        RamblerDynamicConfig.AGENTIC_EDITOR_INFO_FIELD = "editor";
        android.view.inputmethod.EditorInfo gmailEditor = new android.view.inputmethod.EditorInfo();
        gmailEditor.packageName = "com.google.android.gm";
        FakeAgenticExtension fakeExt = new FakeAgenticExtension(context, gmailEditor);
        android.os.Bundle hookedBundle = new android.os.Bundle();
        RamblerCustomInstructionRules.captureSessionContext(fakeExt);
        RamblerCustomInstructionRules.applyPerAppCustomInstruction(hookedBundle);
        String hookedInstr = hookedBundle.getStringArrayList("user_preferences").get(0);
        assertTrue(hookedInstr.contains("Polished professional tone"));
        assertFalse(hookedInstr.contains("Default casual"));
    }

    @Test
    public void handsFreeVoiceSendSearchSnippetsFindReplaceStripPeriodAndHistoryWork() {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        prefs.edit().clear().commit();
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        RamblerFlagRuntime.seedApplicationContext(context);

        // Configure snippets, find/replace, strip trailing period, and voice send/search.
        RamblerEnhancementsSettings.writeVoiceSendEnabled(context, true);
        RamblerEnhancementsSettings.writeVoiceSendTriggers(context, "hit send, send it");
        RamblerEnhancementsSettings.writeVoiceSearchEnabled(context, true);
        RamblerEnhancementsSettings.writeVoiceSearchTriggers(context, "hit search");
        RamblerEnhancementsSettings.writeStripTrailingPeriod(context, true);
        RamblerEnhancementsSettings.writeHistoryEnabled(context, true);

        RamblerTextPipeline.upsertSnippet(
                context,
                new RamblerTextPipeline.SnippetRule(
                        "s1", "my email", "alex.dev+work@example.com", true));
        RamblerTextPipeline.upsertSnippet(
                context,
                new RamblerTextPipeline.SnippetRule(
                        "s2", "dollar tag", "$100\\cash", true));
        RamblerTextPipeline.upsertReplaceRule(
                context,
                new RamblerTextPipeline.ReplaceRule(
                        "rep1", "g board", "Gboard", false, false, null, true));
        RamblerTextPipeline.upsertReplaceRule(
                context,
                new RamblerTextPipeline.ReplaceRule(
                        "rep2", "\\bPR (\\d+)\\b", "PR#$1", true, false,
                        Collections.singletonList("com.Slack"), true));

        // 1. WhatsApp chat WITH IME_ACTION_SEND: strips ", hit send.", expands snippet, fires SEND.
        android.view.inputmethod.EditorInfo whatsappSend = new android.view.inputmethod.EditorInfo();
        whatsappSend.packageName = "com.whatsapp";
        whatsappSend.imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEND;

        final int[] dispatchedAction = {0};
        FakePcn fakePcn = new FakePcn(whatsappSend);
        RamblerTextPipeline.setActionDispatcherForTesting((p, action) -> {
            dispatchedAction[0] = action;
            RamblerTextPipeline.invokePerformEditorAction(p, action);
        });

        String out1 = RamblerTextPipeline.processCommitText(
                fakePcn, "Pls send g board details to my email, hit send.");
        assertEquals("Pls send Gboard details to alex.dev+work@example.com", out1);
        assertEquals(android.view.inputmethod.EditorInfo.IME_ACTION_SEND, dispatchedAction[0]);
        assertEquals(android.view.inputmethod.EditorInfo.IME_ACTION_SEND, fakePcn.lastPerformedAction);

        // 2. Same WhatsApp chat, normal message mentioning "send" WITHOUT trigger -> does NOT send!
        dispatchedAction[0] = 0;
        fakePcn.lastPerformedAction = 0;
        String out2 = RamblerTextPipeline.processCommitText(fakePcn, "Pls send me the money.");
        assertEquals("Pls send me the money", out2); // trailing period stripped!
        assertEquals(0, dispatchedAction[0]);

        // 3. Notes app (NO Send IME action) -> saying "hit send" does NOT strip or trigger!
        android.view.inputmethod.EditorInfo notesEditor = new android.view.inputmethod.EditorInfo();
        notesEditor.packageName = "com.oneplus.note";
        notesEditor.imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_NONE;
        FakePcn notesPcn = new FakePcn(notesEditor);
        String out3 = RamblerTextPipeline.processCommitText(notesPcn, "Remember to hit send...");
        assertEquals("Remember to hit send...", out3); // ellipsis preserved!
        assertEquals(0, notesPcn.lastPerformedAction);

        // 4. Multi-line field with IME_FLAG_NO_ENTER_ACTION -> NEVER triggers Send!
        android.view.inputmethod.EditorInfo noEnterSend = new android.view.inputmethod.EditorInfo();
        noEnterSend.packageName = "com.twitter.android";
        noEnterSend.imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEND
                | android.view.inputmethod.EditorInfo.IME_FLAG_NO_ENTER_ACTION;
        FakePcn xPcn = new FakePcn(noEnterSend);
        String out4 = RamblerTextPipeline.processCommitText(xPcn, "Draft tweet, hit send.");
        assertEquals("Draft tweet, hit send", out4);
        assertEquals(0, xPcn.lastPerformedAction);

        // 5. Search bar with IME_ACTION_SEARCH -> strips trigger and fires SEARCH!
        android.view.inputmethod.EditorInfo searchEditor = new android.view.inputmethod.EditorInfo();
        searchEditor.packageName = "com.android.chrome";
        searchEditor.imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH;
        FakePcn chromePcn = new FakePcn(searchEditor);
        String out5 = RamblerTextPipeline.processCommitText(chromePcn, "weather in tokyo, hit search.");
        assertEquals("weather in tokyo", out5);
        assertEquals(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH, chromePcn.lastPerformedAction);

        // 6. Per-app regex replace + literal $/\ snippet safety + abbreviation preservation.
        android.view.inputmethod.EditorInfo slackEditor = new android.view.inputmethod.EditorInfo();
        slackEditor.packageName = "com.Slack";
        FakePcn slackPcn = new FakePcn(slackEditor);
        String out6 = RamblerTextPipeline.processCommitText(
                slackPcn, "Merged PR 42 with dollar tag e.g.");
        assertEquals("Merged PR#42 with $100\\cash e.g.", out6);

        // 7. Standalone "Hit send." -> empty text commit + fires SEND!
        fakePcn.lastPerformedAction = 0;
        String out7 = RamblerTextPipeline.processCommitText(fakePcn, "Hit send.");
        assertEquals("", out7);
        assertEquals(android.view.inputmethod.EditorInfo.IME_ACTION_SEND, fakePcn.lastPerformedAction);

        // 8. Local dictation history recorded non-empty commits (newest first) & supports delete/clear.
        List<RamblerTextPipeline.HistoryEntry> hist = RamblerTextPipeline.readHistory(context);
        assertEquals(6, hist.size()); // out7 was empty so not stored
        assertEquals("Merged PR#42 with $100\\cash e.g.", hist.get(0).text);
        assertEquals("com.Slack", hist.get(0).packageName);
        assertTrue(RamblerTextPipeline.deleteHistoryEntry(context, hist.get(0).id));
        assertEquals(5, RamblerTextPipeline.readHistory(context).size());
        assertTrue(RamblerTextPipeline.clearHistory(context));
        assertTrue(RamblerTextPipeline.readHistory(context).isEmpty());
    }

    @Test
    public void perAppBehaviorOverridesRetryAndSessionDurationRefreshLiveFlags() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        RamblerEnhancementsSettings.defaultPreferencesOrNull(context).edit().clear().commit();
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = true;
        RamblerDynamicConfig.FEATURE_APP_CONTEXT = true;
        RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS = true;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        RamblerDynamicConfig.FLAG_NAME_FIELD = "flagName";
        RamblerDynamicConfig.FLAG_RECOMPUTE_METHOD = "recompute";
        RamblerDynamicConfig.FLAG_NOTIFY_METHOD = "notifyListeners";
        RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD = "ctx";

        // Global defaults: Append-only OFF, App context ON, Strip trailing period OFF.
        RamblerEnhancementsSettings.writeAppendOnly(context, false);
        RamblerEnhancementsSettings.writeAppContextEnabled(context, true);
        RamblerEnhancementsSettings.writeStripTrailingPeriod(context, false);

        // Behavior-only app rule for X: force Append-only ON, App context OFF, Strip period ON.
        RamblerCustomInstructionRules.upsertRule(
                context,
                new RamblerCustomInstructionRules.Rule(
                        "x_beh",
                        "X behavior",
                        "",
                        Collections.singletonList("com.twitter.android"),
                        false,
                        RamblerCustomInstructionRules.OVERRIDE_ON,
                        RamblerCustomInstructionRules.OVERRIDE_OFF,
                        RamblerCustomInstructionRules.OVERRIDE_ON));

        FakeOkiFlag surroundingLimit = new FakeOkiFlag(
                RamblerFlagRuntime.SURROUNDING_TEXT_LIMIT_FLAG, Long.valueOf(2000L));
        FakeOkiFlag appContext = new FakeOkiFlag(
                RamblerFlagRuntime.APP_CONTEXT_FLAG, Boolean.FALSE);
        FakeOkiFlag autoRetry = new FakeOkiFlag(
                RamblerFlagRuntime.AUTO_PARALLEL_RETRY_FLAG, Boolean.FALSE);
        FakeOkiFlag pcmCache = new FakeOkiFlag(
                RamblerFlagRuntime.PCM_AUDIO_CACHING_FLAG, Boolean.FALSE);
        FakeOkiFlag maxSession = new FakeOkiFlag(
                RamblerFlagRuntime.MAX_SESSION_DURATION_FLAG, Long.valueOf(300L));

        RamblerFlagRuntime.seedAndRefreshIfNeeded(context);
        surroundingLimit.recompute();
        appContext.recompute();
        autoRetry.recompute();
        pcmCache.recompute();
        maxSession.recompute();

        assertEquals(Long.valueOf(2000L), surroundingLimit.resolved);
        assertEquals(Boolean.TRUE, appContext.resolved);
        assertEquals(Boolean.FALSE, autoRetry.resolved);
        assertEquals(Long.valueOf(300L), maxSession.resolved);

        // Activate in X -> live flags flip immediately before session starts!
        android.view.inputmethod.EditorInfo xEd = new android.view.inputmethod.EditorInfo();
        xEd.packageName = "com.twitter.android";
        RamblerTextPipeline.onExtensionActivate(new FakeAgenticExtension(context, xEd), xEd);
        assertEquals(Long.valueOf(0L), surroundingLimit.resolved);
        assertEquals(Boolean.FALSE, appContext.resolved);
        assertTrue(RamblerTextPipeline.shouldStripTrailingPeriod(context, "com.twitter.android"));

        // Switch to Notes -> flags immediately revert to global defaults!
        android.view.inputmethod.EditorInfo notesEd = new android.view.inputmethod.EditorInfo();
        notesEd.packageName = "com.oneplus.note";
        RamblerTextPipeline.onExtensionActivate(new FakeAgenticExtension(context, notesEd), notesEd);
        assertEquals(Long.valueOf(2000L), surroundingLimit.resolved);
        assertEquals(Boolean.TRUE, appContext.resolved);
        assertFalse(RamblerTextPipeline.shouldStripTrailingPeriod(context, "com.oneplus.note"));

        // Toggle Auto parallel retry + Longer dictation session (10 min = 600s) -> live refresh!
        assertTrue(RamblerEnhancementsSettings.writeAutoParallelRetryEnabled(context, true));
        assertEquals(Boolean.TRUE, autoRetry.resolved);
        assertEquals(Boolean.TRUE, pcmCache.resolved);

        assertTrue(RamblerEnhancementsSettings.writeMaxSessionSeconds(context, 600));
        assertEquals(Long.valueOf(600L), maxSession.resolved);
        assertTrue(RamblerEnhancementsSettings.writeMaxSessionSeconds(context, 0));
        assertEquals(Long.valueOf(300L), maxSession.resolved);
    }

    @Test
    public void backupManagerRoundTripsAllSettingsCleanly() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerWaveformSettings.preferencesOrNull(context).edit().clear().commit();
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        RamblerEnhancementsSettings.defaultPreferencesOrNull(context).edit().clear().commit();

        final java.util.List<String> fakeDictWords = new java.util.ArrayList<String>(
                Arrays.asList("Morphe", "GboardWu"));
        final String[] fakeCustomInstr = {"Default prompt"};
        RamblerMuseStatsBridge.setBackendForTesting(new RamblerMuseStatsBridge.Backend() {
            @Override
            public List<String> readWords(Context c) {
                return new java.util.ArrayList<String>(fakeDictWords);
            }

            @Override
            public boolean addWords(Context c, java.util.Collection<String> words) {
                for (String w : words) {
                    if (!fakeDictWords.contains(w)) {
                        fakeDictWords.add(w);
                    }
                }
                return true;
            }

            @Override
            public boolean removeWord(Context c, String word) {
                return fakeDictWords.remove(word);
            }

            @Override
            public boolean clearAllWords(Context c) {
                fakeDictWords.clear();
                return true;
            }

            @Override
            public String readCustomInstruction(Context c) {
                return fakeCustomInstr[0];
            }

            @Override
            public boolean writeCustomInstruction(Context c, String value) {
                fakeCustomInstr[0] = value;
                return true;
            }
        });

        RamblerWaveformSettings.writeListeningStyle(
                context, RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE);
        RamblerWaveformSettings.writeListeningCustomColor(context, "#22D3EE");
        RamblerEnhancementsSettings.writeAppendOnly(context, true);
        RamblerEnhancementsSettings.writeAutoParallelRetryEnabled(context, true);
        RamblerEnhancementsSettings.writeMaxSessionSeconds(context, 900);
        RamblerEnhancementsSettings.writeVoiceSendEnabled(context, true);
        RamblerEnhancementsSettings.writeVoiceSendTriggers(context, "fire away");
        RamblerEnhancementsSettings.writeVoiceControlCommandsEnabled(context, false);
        RamblerEnhancementsSettings.writeNativeVoiceToolbarEnabled(context, true);
        RamblerEnhancementsSettings.writeAutoCollapseOnMic(context, true);
        RamblerEnhancementsSettings.writeDirectToVoiceToolbar(context, true);
        RamblerEnhancementsSettings.writeFloatingVoiceToolbarEnabled(context, false);
        RamblerEnhancementsSettings.writeFloatingToolbarOrientation(
                context, RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL);
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(context, true);
        RamblerEnhancementsSettings.writeFloatingToolbarAutoStart(context, true);
        RamblerEnhancementsSettings.writeOrbBackspaceChipMode(
                context, RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_ALWAYS);
        RamblerEnhancementsSettings.writeRadialWheelQuickActionsEnabled(context, true);
        RamblerWaveformSettings.writeOrbBorderFollowsWaveform(context, false);
        RamblerWaveformSettings.writeOrbListeningStyle(
                context, RamblerWaveformSettings.LISTENING_AURORA_WAVE);
        RamblerWaveformSettings.writeOrbProcessingStyle(
                context, RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER);
        RamblerWaveformSettings.writeOrbListeningCustomColor(context, "#34D399");
        RamblerWaveformSettings.writeOrbProcessingCustomColor(context, "#A78BFA");
        RamblerCustomInstructionRules.upsertRule(
                context,
                new RamblerCustomInstructionRules.Rule(
                        "r1", "Chat", "Casual", Collections.singletonList("com.whatsapp"),
                        false, RamblerCustomInstructionRules.OVERRIDE_ON,
                        RamblerCustomInstructionRules.OVERRIDE_INHERIT,
                        RamblerCustomInstructionRules.OVERRIDE_ON));
        RamblerTextPipeline.upsertSnippet(
                context, new RamblerTextPipeline.SnippetRule("sn1", "sig", "Best, Alex", true));
        RamblerTextPipeline.upsertReplaceRule(
                context, new RamblerTextPipeline.ReplaceRule(
                        "rp1", "teh", "the", false, false, null, true));
        RamblerTextPipeline.recordHistory(context, "com.whatsapp", "Private secret", 1234L);
        com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings
                .setBanglaDigitsEnabled(context, false);

        String exported = RamblerBackupManager.exportJson(context);
        assertFalse("Private dictation history must not be included in backups",
                exported.contains("Private secret"));
        assertTrue(exported.contains("\"banglaDigitsEnabled\": false"));
        assertTrue(exported.contains("\"nativeVoiceToolbarEnabled\": true"));
        assertTrue(exported.contains("\"autoCollapseOnMic\": true"));
        assertTrue(exported.contains("\"directToVoiceToolbar\": true"));
        assertTrue(exported.contains("\"floatingVoiceToolbarEnabled\": false"));
        assertTrue(exported.contains("\"floatingToolbarOrientation\": \"horizontal\""));
        assertTrue(exported.contains("\"floatingToolbarShrunk\": true"));
        assertTrue(exported.contains("\"floatingToolbarAutoStart\": true"));
        assertTrue(exported.contains("\"orbBackspaceChipMode\": \"always\""));
        assertTrue(exported.contains("\"radialWheelQuickActionsEnabled\": true"));
        assertTrue(exported.contains("\"voiceControlCommandsEnabled\": false"));
        assertTrue(exported.contains("\"orbBorderFollowsWaveform\": false"));
        assertTrue(exported.contains("\"orbListeningStyle\": \"aurora_wave\""));
        assertTrue(exported.contains("\"orbProcessingStyle\": \"prism_shimmer\""));

        // Wipe everything and re-import!
        RamblerWaveformSettings.preferencesOrNull(context).edit().clear().commit();
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        RamblerEnhancementsSettings.defaultPreferencesOrNull(context).edit().clear().commit();
        fakeDictWords.clear();
        fakeCustomInstr[0] = "";

        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(context, exported);
        assertTrue(res.message, res.success);
        assertEquals(RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE,
                RamblerWaveformSettings.snapshot(context).getListeningStyle());
        assertEquals("#22D3EE",
                RamblerWaveformSettings.snapshot(context).getListeningColorValue());
        assertTrue(RamblerEnhancementsSettings.readAppendOnly(context));
        assertTrue(RamblerEnhancementsSettings.readAutoParallelRetryEnabled(context));
        assertEquals(900, RamblerEnhancementsSettings.readMaxSessionSeconds(context));
        assertTrue(RamblerEnhancementsSettings.readVoiceSendEnabled(context));
        assertEquals("fire away", RamblerEnhancementsSettings.readVoiceSendTriggers(context));
        assertFalse(RamblerEnhancementsSettings.readVoiceControlCommandsEnabled(context));
        // Optional Google Seamless voice typing & v40.2.0 Floating Toolbar / Orb prefs round-trip cleanly.
        assertTrue(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(context));
        assertTrue(RamblerEnhancementsSettings.readAutoCollapseOnMic(context));
        assertTrue(RamblerEnhancementsSettings.readDirectToVoiceToolbar(context));
        assertFalse(RamblerEnhancementsSettings.readFloatingVoiceToolbarEnabled(context));
        assertEquals(
                RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL,
                RamblerEnhancementsSettings.readFloatingToolbarOrientation(context));
        assertTrue(RamblerEnhancementsSettings.readFloatingToolbarShrunk(context));
        assertTrue(RamblerEnhancementsSettings.readFloatingToolbarAutoStart(context));
        assertEquals(
                RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_ALWAYS,
                RamblerEnhancementsSettings.readOrbBackspaceChipMode(context));
        assertTrue(RamblerEnhancementsSettings.readRadialWheelQuickActionsEnabled(context));
        assertFalse(RamblerWaveformSettings.readOrbBorderFollowsWaveform(context));
        RamblerWaveformSettings.SettingsSnapshot restoredOrb =
                RamblerWaveformSettings.orbBorderSnapshot(context);
        assertEquals(RamblerWaveformSettings.LISTENING_AURORA_WAVE, restoredOrb.getListeningStyle());
        assertEquals(
                RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER, restoredOrb.getProcessingStyle());
        assertEquals("#34D399", restoredOrb.getListeningColorValue());
        assertEquals("#A78BFA", restoredOrb.getProcessingColorValue());
        assertEquals("Default prompt", fakeCustomInstr[0]);
        assertEquals(1, RamblerCustomInstructionRules.readRules(context).size());
        assertEquals(RamblerCustomInstructionRules.OVERRIDE_ON,
                RamblerCustomInstructionRules.readRules(context).get(0).stripTrailingPeriodOverride);
        assertEquals(1, RamblerTextPipeline.readSnippets(context).size());
        assertEquals(1, RamblerTextPipeline.readReplaceRules(context).size());
        assertEquals(Arrays.asList("Morphe", "GboardWu"), fakeDictWords);
        assertFalse(com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings
                .isBanglaDigitsEnabled(context));
        com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings
                .setBanglaDigitsEnabled(context, true);
    }

    @Test
    public void settingsHubAndSectionNormalizationAvoidDuplication() {
        assertEquals(RamblerEnhancementsActivity.SECTION_DICTIONARY,
                RamblerEnhancementsActivity.normalizeSection(
                        RamblerEnhancementsActivity.SECTION_CONTACTS));
        assertEquals(RamblerEnhancementsActivity.SECTION_BEHAVIOR,
                RamblerEnhancementsActivity.normalizeSection(
                        RamblerEnhancementsActivity.SECTION_BEHAVIOR));
        assertNull(RamblerEnhancementsActivity.normalizeSection(""));
        assertNull(RamblerEnhancementsActivity.normalizeSection("unknown"));

        assertEquals("Rambler Enhancements",
                RamblerEnhancementsActivity.titleForSection(null));
        assertEquals("Instructions & app rules",
                RamblerEnhancementsActivity.titleForSection(
                        RamblerEnhancementsActivity.SECTION_CUSTOM_INSTRUCTIONS));
        assertEquals("Dictation & reliability",
                RamblerEnhancementsActivity.titleForSection(
                        RamblerEnhancementsActivity.SECTION_BEHAVIOR));
        assertEquals("Voice dictionary & contacts",
                RamblerEnhancementsActivity.titleForSection(
                        RamblerEnhancementsActivity.SECTION_CONTACTS));
        assertEquals("Dictation stats & history",
                RamblerEnhancementsActivity.titleForSection(
                        RamblerEnhancementsActivity.SECTION_HISTORY));
        assertEquals(RamblerEnhancementsActivity.SECTION_HISTORY_LIST,
                RamblerEnhancementsActivity.normalizeSection(
                        RamblerEnhancementsActivity.SECTION_HISTORY_LIST));
        assertEquals("Dictation history",
                RamblerEnhancementsActivity.titleForSection(
                        RamblerEnhancementsActivity.SECTION_HISTORY_LIST));
    }

    @Test
    public void onDeviceDictationStatsTrackWordsWpmLatencyTimeSavedPrivacyAndCardRender() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        RamblerFlagRuntime.seedApplicationContext(context);

        // Word counter handles contractions, hyphens, punctuation, and CJK accurately.
        assertEquals(0, RamblerDictationStats.countWords("   ...   "));
        assertEquals(4, RamblerDictationStats.countWords("Don't stop well-known tests!"));
        assertEquals(6, RamblerDictationStats.countWords("今天天氣很好"));

        final long[] elapsed = {10_000L};
        final long[] wall = {1_795_600_000_000L}; // Day 1
        RamblerDictationStats.setClockForTesting(new RamblerDictationStats.Clock() {
            @Override
            public long elapsedRealtime() {
                return elapsed[0];
            }

            @Override
            public long currentTimeMillis() {
                return wall[0];
            }
        });

        android.view.inputmethod.EditorInfo ed = new android.view.inputmethod.EditorInfo();
        ed.packageName = "com.whatsapp";
        FakePcn pcn = new FakePcn(ed);

        // Session 1: 20 words spoken over 8,000 ms (150 WPM), 600 ms cloud latency.
        RamblerDictationStats.onVoiceStart();
        elapsed[0] += 8_000L;
        RamblerDictationStats.onListeningStop();
        elapsed[0] += 600L;
        String s1 = "one two three four five six seven eight nine ten "
                + "eleven twelve thirteen fourteen fifteen sixteen seventeen eighteen nineteen twenty";
        RamblerTextPipeline.processCommitText(pcn, s1);

        RamblerDictationStats.StatsSnapshot snap1 = RamblerDictationStats.readSnapshot(context);
        assertEquals(20L, snap1.totalWords);
        assertEquals(1L, snap1.totalSessions);
        assertEquals(150, snap1.averageWpm());
        assertEquals(150, snap1.bestWpm);
        assertEquals(600L, snap1.averageLatencyMs());
        assertEquals(600L, snap1.lastLatencyMs);
        // At 40 WPM baseline: 20 words = 30,000 ms typing - (8,000 + 600) ms = 21,400 ms saved!
        assertEquals(21_400L, snap1.estimatedTimeSavedMs(40));
        assertEquals("21s", RamblerDictationStats.formatTimeSaved(snap1.estimatedTimeSavedMs(40), true));
        assertEquals("600 ms", RamblerDictationStats.formatLatency(snap1.averageLatencyMs()));

        // Session 2 on next calendar day: 30 words over 12,000 ms (150 WPM), 1,400 ms latency.
        // Turning OFF text history must NOT stop anonymous stats tracking!
        RamblerEnhancementsSettings.writeHistoryEnabled(context, false);
        wall[0] += 86_400_000L; // +1 day
        elapsed[0] += 5_000L;
        RamblerDictationStats.onVoiceStart();
        elapsed[0] += 12_000L;
        RamblerDictationStats.onListeningStop();
        elapsed[0] += 1_400L;
        RamblerTextPipeline.processCommitText(pcn, s1 + " alpha beta gamma delta epsilon zeta eta theta iota kappa");

        RamblerDictationStats.StatsSnapshot snap2 = RamblerDictationStats.readSnapshot(context);
        assertEquals(50L, snap2.totalWords);
        assertEquals(2L, snap2.totalSessions);
        assertEquals(150, snap2.averageWpm()); // (50 * 60000) / 20000 = 150
        assertEquals(1000L, snap2.averageLatencyMs()); // (600 + 1400) / 2 = 1000
        assertEquals("1.00s", RamblerDictationStats.formatLatency(snap2.averageLatencyMs()));
        assertEquals(1400L, snap2.lastLatencyMs);
        // Daily counters rolled over cleanly for Day 2!
        assertEquals(30L, snap2.todayWordsFor(RamblerDictationStats.currentDayKey()));
        assertEquals(1L, snap2.todaySessionsFor(RamblerDictationStats.currentDayKey()));
        // Typing 50 words @ 40 WPM = 75,000 ms; actual = 20,000 + 2,000 = 22,000 ms -> 53,000 ms saved!
        assertEquals(53_000L, snap2.estimatedTimeSavedMs(40));

        // Disabling stats tracking ignores new commits cleanly.
        RamblerEnhancementsSettings.writeStatsEnabled(context, false);
        elapsed[0] += 2_000L;
        RamblerDictationStats.onVoiceStart();
        elapsed[0] += 3_000L;
        RamblerDictationStats.onListeningStop();
        elapsed[0] += 500L;
        RamblerTextPipeline.processCommitText(pcn, "ignored words while paused");
        assertEquals(50L, RamblerDictationStats.readSnapshot(context).totalWords);
        assertEquals(2L, RamblerDictationStats.readSnapshot(context).totalSessions);

        // JSON backup preserves typingBaselineWpm & statsEnabled but NEVER exports private counters!
        RamblerEnhancementsSettings.writeStatsEnabled(context, true);
        RamblerEnhancementsSettings.writeTypingBaselineWpm(context, 50);
        String backup = RamblerBackupManager.exportJson(context);
        assertTrue(backup.contains("\"typingBaselineWpm\": 50"));
        assertFalse("Private stats counters must not be exported", backup.contains("totalSpeakingMs"));
        assertFalse("Private stats counters must not be exported", backup.contains("latencySamples"));

        // Compact & full stats cards inflate cleanly in Robolectric with non-empty child views.
        android.widget.LinearLayout compactCard =
                RamblerStatsCardView.buildCard(context, true, () -> {}, null);
        android.widget.LinearLayout fullCard =
                RamblerStatsCardView.buildCard(context, false, null, () -> {});
        assertTrue(compactCard.getChildCount() >= 4);
        assertTrue(fullCard.getChildCount() >= 5);

        // Reset clears all counters cleanly.
        assertTrue(RamblerDictationStats.resetStats(context));
        RamblerDictationStats.StatsSnapshot cleared = RamblerDictationStats.readSnapshot(context);
        assertTrue(cleared.isEmpty());
        assertEquals(0L, cleared.totalWords);
        assertEquals(0, cleared.averageWpm());
        assertEquals("—", RamblerDictationStats.formatTimeSaved(0L, false));
    }

    @Test
    public void fixAndLearnAndToolbarAccessPointWorkCleanly() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();

        // Tokenization strips outer punctuation while preserving identifiers and contractions.
        List<String> tokens = RamblerFixAndLearnDialog.tokenizeForChips(
                "Check \"std_allocations\", don't forget morphy!");
        assertEquals(Arrays.asList("Check", "std_allocations", "don't", "forget", "morphy"), tokens);

        // Learned replace rules deduplicate in-place for matching find + scope, while keeping
        // app-scoped rules distinct from global rules.
        RamblerFixAndLearnDialog.upsertLearnedReplaceRule(context, "morphy", "Morphe", "");
        RamblerFixAndLearnDialog.upsertLearnedReplaceRule(context, "MORPHY", "MorpheApp", "");
        RamblerFixAndLearnDialog.upsertLearnedReplaceRule(
                context, "morphy", "MorpheX", "com.twitter.android");
        List<RamblerTextPipeline.ReplaceRule> rules = RamblerTextPipeline.readReplaceRules(context);
        assertEquals(2, rules.size());
        assertEquals("MorpheApp", rules.get(0).replace);
        assertTrue(rules.get(0).packages.isEmpty());
        assertEquals("MorpheX", rules.get(1).replace);
        assertEquals(Collections.singletonList("com.twitter.android"), rules.get(1).packages);

        // Toolbar Access Point token list, icon drawing, launch intent, and setting persistence.
        assertTrue(RamblerEnhancementsSettings.readToolbarButtonEnabled(context));
        List<String> expanded = RamblerToolbarAccessPoint.appendToken(
                Arrays.asList("clipboard", "translate"));
        assertEquals(Arrays.asList("clipboard", "translate", RamblerToolbarAccessPoint.TOKEN),
                expanded);
        assertEquals(expanded, RamblerToolbarAccessPoint.appendToken(expanded));
        assertEquals(Arrays.asList("clipboard", "translate"),
                RamblerToolbarAccessPoint.removeToken(expanded));
        org.junit.Assert.assertNotNull(RamblerToolbarAccessPoint.createRamblerToolbarIcon(context));
        android.content.Intent launch = RamblerToolbarAccessPoint.buildLaunchIntent(context);
        assertEquals(RamblerEnhancementsActivity.class.getName(),
                launch.getComponent().getClassName());
        assertTrue((launch.getFlags() & android.content.Intent.FLAG_ACTIVITY_NEW_TASK) != 0);

        RamblerEnhancementsSettings.writeToolbarButtonEnabled(context, false);
        assertFalse(RamblerEnhancementsSettings.readToolbarButtonEnabled(context));
        String backup = RamblerBackupManager.exportJson(context);
        assertTrue(backup.contains("\"toolbarButtonEnabled\": false"));
        RamblerEnhancementsSettings.writeToolbarButtonEnabled(context, true);
        assertTrue(RamblerBackupManager.importJson(context, backup).success);
        assertFalse(RamblerEnhancementsSettings.readToolbarButtonEnabled(context));
    }

    @Test
    public void spacebarLongPressTriggerHandlesSpaceAndFallsBackCleanly() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        RamblerSpacebarTrigger.resetForTesting();

        // Save and restore dynamic config fields used by RamblerSpacebarTrigger.
        String prevCtxField = RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD;
        String prevGetKeyData = RamblerDynamicConfig.SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD;
        String prevCodeField = RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_CODE_FIELD;
        String prevDataField = RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_DATA_FIELD;
        String prevExtCtx = RamblerDynamicConfig.SPACEBAR_LP_EXT_GET_CONTEXT_METHOD;
        String prevIsActive = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD;
        String prevTrigger = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD;
        String prevAgenticClass = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS;
        try {
            RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD = "b";
            RamblerDynamicConfig.SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD = "g";
            RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_CODE_FIELD = "c";
            RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_DATA_FIELD = "e";
            RamblerDynamicConfig.SPACEBAR_LP_EXT_GET_CONTEXT_METHOD = "ac";
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = "ag";
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD = "C";
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = FakeSpacebarAgentic.class.getName();

            FakeSpacebarLangPicker langPicker = new FakeSpacebarLangPicker(context);
            FakeSpacebarAgentic agentic = new FakeSpacebarAgentic(context);
            RamblerSpacebarTrigger.onAgenticExtensionCreated(agentic);

            // Enabled by default and clears NO_IME_PICKER so single-language users get spacebar long-press.
            assertTrue(RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(context));
            assertTrue(RamblerSpacebarTrigger.shouldClearNoImePickerState(langPicker));

            // Spacebar long-press (-10022, "space") invokes AgenticDictationExtension.C() and consumes event.
            assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(
                    langPicker, new FakeSpacebarEvent(new FakeSpacebarKeyData(-10022, "space"))));
            assertEquals(1, agentic.triggerCount);

            // Floating globe long-press (-10022, "floating_globe") and Globe tap (-10011) pass through untouched.
            assertFalse(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(
                    langPicker, new FakeSpacebarEvent(new FakeSpacebarKeyData(-10022, "floating_globe"))));
            assertFalse(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(
                    langPicker, new FakeSpacebarEvent(new FakeSpacebarKeyData(-10011, "space"))));
            assertFalse(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(
                    langPicker, new FakeSpacebarEvent(new FakeSpacebarKeyData(62, " "))));
            assertEquals(1, agentic.triggerCount);

            // Inactive Rambler (e.g. password field) or rejected trigger falls back cleanly to stock picker.
            agentic.active = false;
            assertFalse(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(
                    langPicker, new FakeSpacebarEvent(new FakeSpacebarKeyData(-10022, "space"))));
            assertEquals(1, agentic.triggerCount);
            agentic.active = true;
            agentic.triggerResult = false;
            assertFalse(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(
                    langPicker, new FakeSpacebarEvent(new FakeSpacebarKeyData(-10022, "space"))));
            assertEquals(2, agentic.triggerCount);
            agentic.triggerResult = true;

            // Turning the toggle OFF disables both the event hook and the NO_IME_PICKER override,
            // and survives JSON backup export/import round-trip.
            RamblerEnhancementsSettings.writeSpacebarLongPressRamblerEnabled(context, false);
            assertFalse(RamblerSpacebarTrigger.shouldClearNoImePickerState(langPicker));
            assertFalse(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(
                    langPicker, new FakeSpacebarEvent(new FakeSpacebarKeyData(-10022, "space"))));
            assertEquals(2, agentic.triggerCount);

            RamblerEnhancementsSettings.writeSpacebarLongPressMode(
                    context, RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD);
            String backup = RamblerBackupManager.exportJson(context);
            assertTrue(backup.contains("\"spacebarLongPressRamblerEnabled\": false"));
            assertTrue(backup.contains("\"spacebarLongPressMode\": \"hold\""));
            RamblerEnhancementsSettings.writeSpacebarLongPressRamblerEnabled(context, true);
            RamblerEnhancementsSettings.writeSpacebarLongPressMode(
                    context, RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE);
            assertTrue(RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(context));
            assertEquals(RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE,
                    RamblerEnhancementsSettings.readSpacebarLongPressMode(context));
            assertTrue(RamblerBackupManager.importJson(context, backup).success);
            assertFalse(RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(context));
            assertEquals(RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD,
                    RamblerEnhancementsSettings.readSpacebarLongPressMode(context));
        } finally {
            RamblerSpacebarTrigger.resetForTesting();
            RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD = prevCtxField;
            RamblerDynamicConfig.SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD = prevGetKeyData;
            RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_CODE_FIELD = prevCodeField;
            RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_DATA_FIELD = prevDataField;
            RamblerDynamicConfig.SPACEBAR_LP_EXT_GET_CONTEXT_METHOD = prevExtCtx;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = prevIsActive;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD = prevTrigger;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = prevAgenticClass;
        }
    }

    @Test
    public void spacebarLongPressModesHybridHoldAndToggleBehaveCorrectly() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        RamblerSpacebarTrigger.resetForTesting();

        String prevCtxField = RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD;
        String prevGetKeyData = RamblerDynamicConfig.SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD;
        String prevCodeField = RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_CODE_FIELD;
        String prevDataField = RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_DATA_FIELD;
        String prevExtCtx = RamblerDynamicConfig.SPACEBAR_LP_EXT_GET_CONTEXT_METHOD;
        String prevIsActive = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD;
        String prevTrigger = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD;
        String prevAgenticClass = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS;
        String prevUiMgrField = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD;
        String prevUiGetState = RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD;
        try {
            RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD = "b";
            RamblerDynamicConfig.SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD = "g";
            RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_CODE_FIELD = "c";
            RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_DATA_FIELD = "e";
            RamblerDynamicConfig.SPACEBAR_LP_EXT_GET_CONTEXT_METHOD = "ac";
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = "ag";
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD = "C";
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = FakeSpacebarAgentic.class.getName();
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD = "c";
            RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD = "h";

            final long[] now = {10_000L};
            RamblerSpacebarTrigger.setClockForTesting(() -> now[0]);

            FakeSpacebarLangPicker langPicker = new FakeSpacebarLangPicker(context);
            FakeSpacebarAgentic agentic = new FakeSpacebarAgentic(context);
            RamblerSpacebarTrigger.onAgenticExtensionCreated(agentic);
            FakeSpacebarEvent spaceEvent =
                    new FakeSpacebarEvent(new FakeSpacebarKeyData(-10022, "space"));

            android.view.MotionEvent upEvent = android.view.MotionEvent.obtain(
                    0L, 100L, android.view.MotionEvent.ACTION_UP, 10f, 10f, 0);
            try {
                // Default mode is Smart Hybrid.
                assertEquals(RamblerEnhancementsSettings.SPACEBAR_MODE_HYBRID,
                        RamblerEnhancementsSettings.readSpacebarLongPressMode(context));

                // 1. Smart Hybrid + quick release (<600ms) -> stays hands-free (does NOT stop).
                agentic.c.state = FakeRamblerUiState.IDLING;
                assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(langPicker, spaceEvent));
                assertEquals(1, agentic.triggerCount);
                agentic.c.state = FakeRamblerUiState.LISTENING;
                now[0] += 250L;
                RamblerSpacebarTrigger.onKeyboardTouchEvent(upEvent);
                assertEquals(1, agentic.triggerCount);

                // Second long-press while LISTENING stops hands-free session and does NOT arm release.
                assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(langPicker, spaceEvent));
                assertEquals(2, agentic.triggerCount);
                agentic.c.state = FakeRamblerUiState.IDLING;
                now[0] += 1000L;
                RamblerSpacebarTrigger.onKeyboardTouchEvent(upEvent);
                assertEquals(2, agentic.triggerCount);

                // 2. Smart Hybrid + sustained hold (>=600ms) -> release stops & transcribes!
                agentic.c.state = FakeRamblerUiState.IDLING;
                assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(langPicker, spaceEvent));
                assertEquals(3, agentic.triggerCount);
                agentic.c.state = FakeRamblerUiState.LISTENING;
                now[0] += 1500L;
                RamblerSpacebarTrigger.onKeyboardTouchEvent(upEvent);
                assertEquals(4, agentic.triggerCount);

                // 3. Guard: if Rambler already transitioned to PROCESSING or IDLING before release,
                //    releasing does NOT re-trigger C()!
                agentic.c.state = FakeRamblerUiState.IDLING;
                assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(langPicker, spaceEvent));
                assertEquals(5, agentic.triggerCount);
                agentic.c.state = FakeRamblerUiState.PROCESSING;
                now[0] += 1500L;
                RamblerSpacebarTrigger.onKeyboardTouchEvent(upEvent);
                assertEquals(5, agentic.triggerCount);

                // 4. Hold to talk (Push-to-Talk): even a short 100ms hold stops on release!
                RamblerEnhancementsSettings.writeSpacebarLongPressMode(
                        context, RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD);
                agentic.c.state = FakeRamblerUiState.IDLING;
                assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(langPicker, spaceEvent));
                assertEquals(6, agentic.triggerCount);
                agentic.c.state = FakeRamblerUiState.LISTENING;
                now[0] += 100L;
                RamblerSpacebarTrigger.onKeyboardTouchEvent(upEvent);
                assertEquals(7, agentic.triggerCount);

                // 5. Toggle (Hands-free): long hold + release NEVER stops automatically.
                RamblerEnhancementsSettings.writeSpacebarLongPressMode(
                        context, RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE);
                agentic.c.state = FakeRamblerUiState.IDLING;
                assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(langPicker, spaceEvent));
                assertEquals(8, agentic.triggerCount);
                agentic.c.state = FakeRamblerUiState.LISTENING;
                now[0] += 3000L;
                RamblerSpacebarTrigger.onKeyboardTouchEvent(upEvent);
                assertEquals(8, agentic.triggerCount);
            } finally {
                upEvent.recycle();
            }
        } finally {
            RamblerSpacebarTrigger.resetForTesting();
            RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD = prevCtxField;
            RamblerDynamicConfig.SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD = prevGetKeyData;
            RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_CODE_FIELD = prevCodeField;
            RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_DATA_FIELD = prevDataField;
            RamblerDynamicConfig.SPACEBAR_LP_EXT_GET_CONTEXT_METHOD = prevExtCtx;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = prevIsActive;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD = prevTrigger;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = prevAgenticClass;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD = prevUiMgrField;
            RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD = prevUiGetState;
        }
    }

    @Test
    public void spacebarLongPressWorksWithCursorTrackpadEnabledAndPreservesSwipeTrackpad() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        RamblerSpacebarTrigger.resetForTesting();

        String prevCtxField = RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD;
        String prevGetKeyData = RamblerDynamicConfig.SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD;
        String prevActionField = RamblerDynamicConfig.SPACEBAR_LP_EVENT_ACTION_FIELD;
        String prevCodeField = RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_CODE_FIELD;
        String prevDataField = RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_DATA_FIELD;
        String prevExtCtx = RamblerDynamicConfig.SPACEBAR_LP_EXT_GET_CONTEXT_METHOD;
        String prevIsActive = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD;
        String prevTrigger = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD;
        String prevAgenticClass = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS;
        String prevUiMgrField = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD;
        String prevUiGetState = RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD;
        try {
            RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD = "b";
            RamblerDynamicConfig.SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD = "g";
            RamblerDynamicConfig.SPACEBAR_LP_EVENT_ACTION_FIELD = "a";
            RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_CODE_FIELD = "c";
            RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_DATA_FIELD = "e";
            RamblerDynamicConfig.SPACEBAR_LP_EXT_GET_CONTEXT_METHOD = "ac";
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = "ag";
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD = "C";
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = FakeSpacebarAgentic.class.getName();
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD = "c";
            RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD = "h";

            final long[] now = {20_000L};
            RamblerSpacebarTrigger.setClockForTesting(() -> now[0]);

            FakeSpacebarLangPicker langPicker = new FakeSpacebarLangPicker(context);
            FakeSpacebarAgentic agentic = new FakeSpacebarAgentic(context);
            RamblerSpacebarTrigger.onAgenticExtensionCreated(agentic);

            FakeSpacebarEvent trackpadSpaceLongPress = new FakeSpacebarEvent(
                    new FakeSpacebarKeyData(-10004, "free_cursor"), FakeSpacebarAction.LONG_PRESS);
            FakeSpacebarEvent trackpadButtonTap = new FakeSpacebarEvent(
                    new FakeSpacebarKeyData(-10004, "free_cursor"), FakeSpacebarAction.PRESS);
            FakeSpacebarEvent otherSwitchKeyboard = new FakeSpacebarEvent(
                    new FakeSpacebarKeyData(-10004, "symbol"), FakeSpacebarAction.LONG_PRESS);
            FakeSpacebarEvent swipeTrackpadEvent = new FakeSpacebarEvent(
                    new FakeSpacebarKeyData(-10104, new FakeFreeCursorPayload()),
                    FakeSpacebarAction.PRESS);

            android.view.MotionEvent upEvent = android.view.MotionEvent.obtain(
                    0L, 100L, android.view.MotionEvent.ACTION_UP, 10f, 10f, 0);
            try {
                // Dedicated Trackpad button tap (PRESS) and non-free_cursor keyboard switches pass through.
                assertFalse(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(langPicker, trackpadButtonTap));
                assertFalse(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(langPicker, otherSwitchKeyboard));
                // Swiping Spacebar for 2D Cursor Trackpad (-10104) passes through when idle.
                assertFalse(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(langPicker, swipeTrackpadEvent));
                assertEquals(0, agentic.triggerCount);

                // Stationary Spacebar long-press when Cursor Trackpad is enabled dispatches
                // (-10004, "free_cursor", LONG_PRESS) -> starts Rambler and arms hold-release!
                agentic.c.state = FakeRamblerUiState.IDLING;
                assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(langPicker, trackpadSpaceLongPress));
                assertEquals(1, agentic.triggerCount);

                // While still holding Spacebar in Smart Hybrid / Hold-to-Talk mode, slight thumb drift
                // emitting (-10104, free_cursor payload) is suppressed so Trackpad doesn't hijack dictation.
                agentic.c.state = FakeRamblerUiState.LISTENING;
                assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(langPicker, swipeTrackpadEvent));
                assertEquals(1, agentic.triggerCount);

                // Releasing after >= 600ms stops listening & transcribes, and disarms the mid-hold guard.
                now[0] += 1200L;
                RamblerSpacebarTrigger.onKeyboardTouchEvent(upEvent);
                assertEquals(2, agentic.triggerCount);

                // After release, swiping Spacebar for 2D Cursor Trackpad works again!
                assertFalse(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(langPicker, swipeTrackpadEvent));
                assertEquals(2, agentic.triggerCount);

                // Turning the Spacebar toggle OFF restores stock long-press Trackpad behavior.
                RamblerEnhancementsSettings.writeSpacebarLongPressRamblerEnabled(context, false);
                assertFalse(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(langPicker, trackpadSpaceLongPress));
                assertEquals(2, agentic.triggerCount);
            } finally {
                upEvent.recycle();
            }
        } finally {
            RamblerSpacebarTrigger.resetForTesting();
            RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD = prevCtxField;
            RamblerDynamicConfig.SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD = prevGetKeyData;
            RamblerDynamicConfig.SPACEBAR_LP_EVENT_ACTION_FIELD = prevActionField;
            RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_CODE_FIELD = prevCodeField;
            RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_DATA_FIELD = prevDataField;
            RamblerDynamicConfig.SPACEBAR_LP_EXT_GET_CONTEXT_METHOD = prevExtCtx;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = prevIsActive;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD = prevTrigger;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = prevAgenticClass;
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD = prevUiMgrField;
            RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD = prevUiGetState;
        }
    }

    @Test
    public void searchBarStripPeriodAndAppScopedAutoSearchWorkSafely() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        RamblerEnhancementsSettings.defaultPreferencesOrNull(context).edit().clear().commit();
        RamblerTextPipeline.clearForTesting();
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        RamblerDynamicConfig.PCN_GET_EDITOR_INFO_METHOD = "k";
        RamblerDynamicConfig.PCN_PERFORM_ACTION_METHOD = "y";
        RamblerFlagRuntime.seedApplicationContext(context);

        final int[] dispatchCount = {0};
        final int[] lastDispatched = {0};
        RamblerTextPipeline.setActionDispatcherForTesting((p, action) -> {
            dispatchCount[0]++;
            lastDispatched[0] = action;
            RamblerTextPipeline.invokePerformEditorAction(p, action);
        });

        try {
            // Defaults: search-bar period strip ON, global period strip OFF, Auto-Search OFF, apps empty.
            assertTrue(RamblerEnhancementsSettings.readSearchStripTrailingPeriod(context));
            assertFalse(RamblerEnhancementsSettings.readStripTrailingPeriod(context));
            assertFalse(RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(context));
            assertTrue(RamblerEnhancementsSettings.readAutoSearchApps(context).isEmpty());

            // 1. Auto-strip period in IME_ACTION_SEARCH fields while preserving abbreviations & normal fields.
            android.view.inputmethod.EditorInfo ytSearch = new android.view.inputmethod.EditorInfo();
            ytSearch.packageName = "com.google.android.youtube";
            ytSearch.imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH;
            ytSearch.inputType = android.text.InputType.TYPE_CLASS_TEXT;
            FakePcn ytPcn = new FakePcn(ytSearch);
            assertEquals("lofi hip hop", RamblerTextPipeline.processCommitText(ytPcn, "lofi hip hop."));
            assertEquals("Dr.", RamblerTextPipeline.processCommitText(ytPcn, "Dr."));
            assertEquals("wait...", RamblerTextPipeline.processCommitText(ytPcn, "wait..."));
            assertEquals(0, dispatchCount[0]); // Auto-search still OFF

            // Browser Omnibox (IME_ACTION_GO + TYPE_TEXT_VARIATION_URI) strips trailing period too.
            android.view.inputmethod.EditorInfo chromeOmnibox = new android.view.inputmethod.EditorInfo();
            chromeOmnibox.packageName = "com.android.chrome";
            chromeOmnibox.imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_GO;
            chromeOmnibox.inputType = android.text.InputType.TYPE_CLASS_TEXT
                    | android.text.InputType.TYPE_TEXT_VARIATION_URI;
            FakePcn chromeOmniPcn = new FakePcn(chromeOmnibox);
            assertEquals("best ramen near me",
                    RamblerTextPipeline.processCommitText(chromeOmniPcn, "best ramen near me."));
            assertEquals(0, dispatchCount[0]);

            // Ordinary chat/note/web-form fields keep their trailing period when global strip is OFF.
            android.view.inputmethod.EditorInfo noteField = new android.view.inputmethod.EditorInfo();
            noteField.packageName = "com.oneplus.note";
            noteField.imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_NONE;
            noteField.inputType = android.text.InputType.TYPE_CLASS_TEXT;
            assertEquals("Hello world.",
                    RamblerTextPipeline.processCommitText(new FakePcn(noteField), "Hello world."));

            android.view.inputmethod.EditorInfo chromeWebInput = new android.view.inputmethod.EditorInfo();
            chromeWebInput.packageName = "com.android.chrome";
            chromeWebInput.imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_GO;
            chromeWebInput.inputType = android.text.InputType.TYPE_CLASS_TEXT
                    | android.text.InputType.TYPE_TEXT_VARIATION_WEB_EDIT_TEXT;
            assertEquals("Hello form.",
                    RamblerTextPipeline.processCommitText(new FakePcn(chromeWebInput), "Hello form."));

            // 2. Turn Auto-Search ON with NO selected apps -> MUST NOT fire anywhere!
            RamblerEnhancementsSettings.writeAutoSearchOnCommitEnabled(context, true);
            assertEquals("cats", RamblerTextPipeline.processCommitText(ytPcn, "cats."));
            assertEquals(0, dispatchCount[0]);

            // 3. User selects Chrome, YouTube, Play Store, and Settings.
            RamblerEnhancementsSettings.writeAutoSearchApps(
                    context,
                    Arrays.asList(
                            "com.android.chrome",
                            "com.google.android.youtube",
                            "com.android.vending",
                            "com.android.settings"));

            // YouTube search bar -> strips period & fires IME_ACTION_SEARCH!
            assertEquals("android 16 tips",
                    RamblerTextPipeline.processCommitText(ytPcn, "android 16 tips."));
            assertEquals(1, dispatchCount[0]);
            assertEquals(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH, lastDispatched[0]);
            assertEquals(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH, ytPcn.lastPerformedAction);

            // Play Store & Settings search bars -> fire IME_ACTION_SEARCH!
            android.view.inputmethod.EditorInfo playSearch = new android.view.inputmethod.EditorInfo();
            playSearch.packageName = "com.android.vending";
            playSearch.imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH;
            FakePcn playPcn = new FakePcn(playSearch);
            assertEquals("firefox", RamblerTextPipeline.processCommitText(playPcn, "firefox."));
            assertEquals(2, dispatchCount[0]);
            assertEquals(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH, playPcn.lastPerformedAction);

            android.view.inputmethod.EditorInfo settingsSearch = new android.view.inputmethod.EditorInfo();
            settingsSearch.packageName = "com.android.settings";
            settingsSearch.imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH;
            FakePcn settingsPcn = new FakePcn(settingsSearch);
            assertEquals("bluetooth", RamblerTextPipeline.processCommitText(settingsPcn, "bluetooth."));
            assertEquals(3, dispatchCount[0]);
            assertEquals(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH, settingsPcn.lastPerformedAction);

            // Chrome Omnibox (IME_ACTION_GO + URI) -> strips period & fires IME_ACTION_GO!
            assertEquals("weather tokyo",
                    RamblerTextPipeline.processCommitText(chromeOmniPcn, "weather tokyo."));
            assertEquals(4, dispatchCount[0]);
            assertEquals(android.view.inputmethod.EditorInfo.IME_ACTION_GO, chromeOmniPcn.lastPerformedAction);

            // Chrome ordinary web form <input type="text"> (IME_ACTION_GO + WEB_EDIT_TEXT) -> MUST NOT fire!
            FakePcn webFormPcn = new FakePcn(chromeWebInput);
            assertEquals("John Doe.", RamblerTextPipeline.processCommitText(webFormPcn, "John Doe."));
            assertEquals(4, dispatchCount[0]);
            assertEquals(0, webFormPcn.lastPerformedAction);

            // Chrome password / multi-line / numeric IME_ACTION_GO -> MUST NOT fire!
            android.view.inputmethod.EditorInfo multiLineUri = new android.view.inputmethod.EditorInfo();
            multiLineUri.packageName = "com.android.chrome";
            multiLineUri.imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_GO;
            multiLineUri.inputType = android.text.InputType.TYPE_CLASS_TEXT
                    | android.text.InputType.TYPE_TEXT_VARIATION_URI
                    | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE;
            assertEquals("multiline.", RamblerTextPipeline.processCommitText(new FakePcn(multiLineUri), "multiline."));
            assertEquals(4, dispatchCount[0]);

            // Selected app (YouTube) non-search comment box (IME_ACTION_SEND) -> MUST NOT fire!
            android.view.inputmethod.EditorInfo ytComment = new android.view.inputmethod.EditorInfo();
            ytComment.packageName = "com.google.android.youtube";
            ytComment.imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEND;
            ytComment.inputType = android.text.InputType.TYPE_CLASS_TEXT;
            assertEquals("Great video.", RamblerTextPipeline.processCommitText(new FakePcn(ytComment), "Great video."));
            assertEquals(4, dispatchCount[0]);

            // Unselected app (WhatsApp) even with IME_ACTION_SEARCH -> strips period but MUST NOT auto-search!
            android.view.inputmethod.EditorInfo waSearch = new android.view.inputmethod.EditorInfo();
            waSearch.packageName = "com.whatsapp";
            waSearch.imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH;
            FakePcn waSearchPcn = new FakePcn(waSearch);
            assertEquals("dinner receipt",
                    RamblerTextPipeline.processCommitText(waSearchPcn, "dinner receipt."));
            assertEquals(4, dispatchCount[0]);
            assertEquals(0, waSearchPcn.lastPerformedAction);

            // IME_FLAG_NO_ENTER_ACTION -> MUST NOT auto-search even in selected app!
            android.view.inputmethod.EditorInfo noEnterSearch = new android.view.inputmethod.EditorInfo();
            noEnterSearch.packageName = "com.google.android.youtube";
            noEnterSearch.imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH
                    | android.view.inputmethod.EditorInfo.IME_FLAG_NO_ENTER_ACTION;
            assertEquals("no enter",
                    RamblerTextPipeline.processCommitText(new FakePcn(noEnterSearch), "no enter."));
            assertEquals(4, dispatchCount[0]);

            // Empty / whitespace commit -> MUST NOT auto-search!
            assertEquals("   ", RamblerTextPipeline.processCommitText(ytPcn, "   "));
            assertEquals(4, dispatchCount[0]);

            // Voice Search suffix + Auto-Search together -> fires ONCE (no double submit)!
            RamblerEnhancementsSettings.writeVoiceSearchEnabled(context, true);
            assertEquals("pizza nearby",
                    RamblerTextPipeline.processCommitText(ytPcn, "pizza nearby, hit search."));
            assertEquals(5, dispatchCount[0]);

            // Per-app stripTrailingPeriod OVERRIDE_OFF overrides search-bar period strip.
            RamblerCustomInstructionRules.upsertRule(
                    context,
                    new RamblerCustomInstructionRules.Rule(
                            "keep_dot",
                            "Keep period",
                            "",
                            Collections.singletonList("com.google.android.youtube"),
                            false,
                            RamblerCustomInstructionRules.OVERRIDE_INHERIT,
                            RamblerCustomInstructionRules.OVERRIDE_INHERIT,
                            RamblerCustomInstructionRules.OVERRIDE_OFF));
            assertEquals("keep my dot.",
                    RamblerTextPipeline.processCommitText(ytPcn, "keep my dot."));
            assertEquals(6, dispatchCount[0]); // Auto-search still works

            // Turning searchStripTrailingPeriod OFF keeps trailing periods in unselected/non-overridden search bars.
            RamblerEnhancementsSettings.writeSearchStripTrailingPeriod(context, false);
            assertEquals("keep period.",
                    RamblerTextPipeline.processCommitText(playPcn, "keep period."));
            assertEquals(7, dispatchCount[0]);

            // 4. JSON Backup & Restore round-trip preserves all 3 search-bar settings.
            String backup = RamblerBackupManager.exportJson(context);
            assertTrue(backup.contains("\"searchStripTrailingPeriod\": false"));
            assertTrue(backup.contains("\"autoSearchOnCommitEnabled\": true"));
            assertTrue(backup.contains("com.android.chrome"));
            assertTrue(backup.contains("com.google.android.youtube"));

            RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
            assertTrue(RamblerEnhancementsSettings.readSearchStripTrailingPeriod(context));
            assertFalse(RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(context));
            assertTrue(RamblerEnhancementsSettings.readAutoSearchApps(context).isEmpty());

            assertTrue(RamblerBackupManager.importJson(context, backup).success);
            assertFalse(RamblerEnhancementsSettings.readSearchStripTrailingPeriod(context));
            assertTrue(RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(context));
            assertEquals(
                    new java.util.LinkedHashSet<String>(Arrays.asList(
                            "com.android.chrome",
                            "com.google.android.youtube",
                            "com.android.vending",
                            "com.android.settings")),
                    RamblerEnhancementsSettings.readAutoSearchApps(context));
        } finally {
            RamblerTextPipeline.clearForTesting();
        }
    }

    @SuppressWarnings("unused")
    private static class FakeAbstractExtension {
        private final Context ctx;
        boolean active = true;

        FakeAbstractExtension(Context ctx) {
            this.ctx = ctx;
        }

        public Context ac() {
            return ctx;
        }

        public boolean ag() {
            return active;
        }
    }

    @SuppressWarnings("unused")
    private static final class FakeSpacebarLangPicker extends FakeAbstractExtension {
        FakeSpacebarLangPicker(Context ctx) {
            super(ctx);
        }
    }

    private enum FakeRamblerUiState {
        IDLING, WAITING, LISTENING, PROCESSING, ERROR
    }

    @SuppressWarnings("unused")
    private static final class FakeRamblerUiManager {
        FakeRamblerUiState state = FakeRamblerUiState.IDLING;

        public FakeRamblerUiState h() {
            return state;
        }
    }

    @SuppressWarnings("unused")
    private static final class FakeSpacebarAgentic extends FakeAbstractExtension {
        final Context b;
        final FakeRamblerUiManager c = new FakeRamblerUiManager();
        int triggerCount;
        boolean triggerResult = true;

        FakeSpacebarAgentic(Context ctx) {
            super(ctx);
            this.b = ctx;
        }

        public boolean C() {
            triggerCount++;
            return triggerResult;
        }
    }

    private enum FakeSpacebarAction {
        PRESS, LONG_PRESS
    }

    private static final class FakeFreeCursorPayload {
        @Override
        public String toString() {
            return "KeyboardTypeAndPayload(keyboardType=free_cursor, payload=MotionEvent)";
        }
    }

    @SuppressWarnings("unused")
    private static final class FakeSpacebarEvent {
        final FakeSpacebarAction a;
        final FakeSpacebarKeyData kd;

        FakeSpacebarEvent(FakeSpacebarKeyData kd) {
            this(kd, FakeSpacebarAction.LONG_PRESS);
        }

        FakeSpacebarEvent(FakeSpacebarKeyData kd, FakeSpacebarAction action) {
            this.kd = kd;
            this.a = action;
        }

        public FakeSpacebarKeyData g() {
            return kd;
        }
    }

    @SuppressWarnings("unused")
    private static final class FakeSpacebarKeyData {
        final int c;
        final Object e;

        FakeSpacebarKeyData(int c, Object e) {
            this.c = c;
            this.e = e;
        }
    }

    @SuppressWarnings("unused")
    public static final class FakePcn {
        final android.view.inputmethod.EditorInfo editorInfo;
        int lastPerformedAction;

        FakePcn(android.view.inputmethod.EditorInfo editorInfo) {
            this.editorInfo = editorInfo;
        }

        public android.view.inputmethod.EditorInfo k() {
            return editorInfo;
        }

        public void y(int action) {
            lastPerformedAction = action;
        }
    }

    @SuppressWarnings("unused")
    private static final class FakeAgenticExtension {
        final Context ctx;
        final android.view.inputmethod.EditorInfo editor;

        FakeAgenticExtension(Context ctx, android.view.inputmethod.EditorInfo editor) {
            this.ctx = ctx;
            this.editor = editor;
        }
    }

    @SuppressWarnings("unused")
    public interface FakeGboardPrefListener {
        void onPrefChanged(FakeGboardPrefs prefs, String key);
    }

    @SuppressWarnings("unused")
    public static final class FakeGboardPrefs {
        static FakeGboardPrefs instance;
        static SharedPreferences backing;
        final java.util.function.Supplier<SharedPreferences> e = () -> backing;
        private final java.util.Map<String, java.util.List<FakeGboardPrefListener>> listeners =
                new java.util.HashMap<String, java.util.List<FakeGboardPrefListener>>();

        static void reset(Context context) {
            backing = context.getSharedPreferences("fake_gboard_proto_prefs", Context.MODE_PRIVATE);
            backing.edit().clear().commit();
            instance = new FakeGboardPrefs();
        }

        public static FakeGboardPrefs getInstance(Context context) {
            return instance;
        }

        public void registerListener(FakeGboardPrefListener listener, String key) {
            listeners.computeIfAbsent(key, k -> new java.util.ArrayList<FakeGboardPrefListener>())
                    .add(listener);
        }

        public void putBoolean(String key, boolean value) {
            backing.edit().putBoolean(key, value).commit();
            java.util.List<FakeGboardPrefListener> list = listeners.get(key);
            if (list != null) {
                for (FakeGboardPrefListener l : list) {
                    l.onPrefChanged(this, key);
                }
            }
        }
    }

    @Test
    public void waveformSettingsCacheHitsSamePrefsAndInvalidatesOnWrite() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerWaveformSettings.preferencesOrNull(context).edit().clear().commit();
        RamblerWaveformSettings.writeListeningStyle(
                context, RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE);

        RamblerWaveformSettings.SettingsSnapshot first = RamblerWaveformSettings.snapshot(context);
        RamblerWaveformSettings.SettingsSnapshot second = RamblerWaveformSettings.snapshot(context);
        assertTrue("Repeated snapshot reads must hit cache", first == second);

        assertTrue(RamblerWaveformSettings.writeListeningStyle(
                context, RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE));
        RamblerWaveformSettings.SettingsSnapshot third = RamblerWaveformSettings.snapshot(context);
        assertTrue("Write must invalidate snapshot cache", first != third);
        assertTrue(third.isAndroidWaveListening());
    }

    @Test
    public void autoUpdaterParsesNestedAssetObjectsAndHonorsPreCancelledFlag()
            throws InterruptedException {
        Context context = RuntimeEnvironment.getApplication();
        String json = "{"
                + "\"tag_name\": \"v33.0.0\","
                + "\"html_url\": \"https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v33.0.0\","
                + "\"author\": {\"login\": \"maintainer\", \"meta\": {\"id\": 1}},"
                + "\"body\": \"Release {with braces} and details\","
                + "\"assets\": ["
                + "{\"name\": \"patches-33.0.0.mpp\", \"size\": 1024, "
                + "\"browser_download_url\": \"https://github.com/muhib-karim/Rambler-Bangla/releases/download/v33.0.0/patches-33.0.0.mpp\"},"
                + "{\"name\": \"RamblerBangla-v33.0.0-gboard-18.5.4-arm64-v8a.apk\", \"size\": 52428800, "
                + "\"browser_download_url\": \"https://github.com/muhib-karim/Rambler-Bangla/releases/download/v33.0.0/RamblerBangla-v33.0.0-gboard-18.5.4-arm64-v8a.apk\"},"
                + "{\"name\": \"SHA256SUMS.txt\", \"size\": 256, "
                + "\"browser_download_url\": \"https://github.com/muhib-karim/Rambler-Bangla/releases/download/v33.0.0/SHA256SUMS.txt\"}"
                + "]"
                + "}";
        RamblerAutoUpdater.ReleaseInfo info = RamblerAutoUpdater.parseLatestReleaseJson(json);
        assertNotNull(info);
        assertEquals("v33.0.0", info.tagName);
        assertEquals("RamblerBangla-v33.0.0-gboard-18.5.4-arm64-v8a.apk", info.apkName);
        assertEquals(52428800L, info.apkSizeBytes);
        assertTrue(info.hasDirectApk());
        assertTrue(info.sha256SumsUrl.endsWith("/SHA256SUMS.txt"));

        java.io.File staleApk = new java.io.File(context.getCacheDir(), "rambler-bangla-update.apk");
        if (staleApk.exists()) {
            //noinspection ResultOfMethodCallIgnored
            staleApk.delete();
        }
        java.util.concurrent.atomic.AtomicBoolean cancelFlag =
                new java.util.concurrent.atomic.AtomicBoolean(true);
        final int[] callbacks = {0};
        RamblerAutoUpdater.downloadAndVerifyAsync(
                context,
                info,
                cancelFlag,
                new RamblerAutoUpdater.DownloadCallback() {
                    @Override
                    public void onProgress(int percent, long downloadedBytes, long totalBytes) {
                        callbacks[0]++;
                    }

                    @Override
                    public void onReadyToInstall(java.io.File verifiedApk, String sha256Hex) {
                        callbacks[0]++;
                    }

                    @Override
                    public void onError(String message) {
                        callbacks[0]++;
                    }
                });
        Thread.sleep(150L);
        assertEquals(0, callbacks[0]);
        assertFalse(staleApk.exists());
    }

    @Test
    public void dictationStatsAndTextPipelineHonorSensitiveGateAndBengaliDari() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        RamblerDictationStats.resetStats(context);
        RamblerTextPipeline.clearHistory(context);
        RamblerFlagRuntime.seedApplicationContext(context);

        assertEquals(4, RamblerDictationStats.countWords("বাংলায় আমি ভালো আছি"));
        assertEquals("এটা পাঠাও",
                RamblerTextPipeline.stripMatchingSuffix(
                        "এটা পাঠাও, hit send\u0964",
                        Collections.singletonList("hit send")));
        assertEquals("আমি ভালো আছি",
                RamblerTextPipeline.stripTrailingPeriod("আমি ভালো আছি\u0964"));
        assertEquals("\u0964", RamblerTextPipeline.stripTrailingPeriod("\u0964"));

        boolean prevProd = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        boolean prevBangla = RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC;
        try {
            RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
            RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = false;
            RamblerEnhancementsSettings.writeHistoryEnabled(context, true);

            android.view.inputmethod.EditorInfo incognito = new android.view.inputmethod.EditorInfo();
            incognito.packageName = "com.example.vault";
            incognito.imeOptions = android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
            String out = RamblerTextPipeline.processCommitText(
                    new FakePcn(incognito), "Private vault note one two.");
            assertEquals("Private vault note one two.", out);
            assertEquals(0L, RamblerDictationStats.readSnapshot(context).totalWords);
            assertTrue(RamblerTextPipeline.readHistory(context).isEmpty());
        } finally {
            RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = prevProd;
            RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = prevBangla;
            RamblerDictationStats.resetStats(context);
            RamblerTextPipeline.clearHistory(context);
        }
    }

    @Test
    public void atMentionAutoLearnSkipsBareNumbersAndReplaceEntriesRefreshesCache() {
        Context context = RuntimeEnvironment.getApplication();
        List<String> autoTokens = RamblerAtMentionStore.extractAutoLearnableTokens(
                "ping @username or 11alex@example.com code 24x7support pin 482910 year 2026 time 5pm ");
        assertTrue(autoTokens.contains("@username"));
        assertTrue(autoTokens.contains("11alex@example.com"));
        assertTrue(autoTokens.contains("24x7support"));
        assertFalse(autoTokens.contains("482910"));
        assertFalse(autoTokens.contains("2026"));
        assertFalse(autoTokens.contains("5pm"));

        try {
            RamblerAtMentionStore.replaceEntries(
                    context,
                    Collections.singletonList(
                            new RamblerAtMentionStore.Entry("@username", 3, 5000L)));
            List<RamblerAtMentionStore.Entry> readBack = RamblerAtMentionStore.readEntries(context);
            assertEquals(1, readBack.size());
            assertEquals("@username", readBack.get(0).token);

            RamblerAtMentionStore.recordPendingToken(context, "alice@company.org");
            assertEquals(1, RamblerAtMentionStore.recordManualTokensFromText(context, "01711223344"));
            RamblerAtMentionStore.resetCacheForTesting();
            List<RamblerAtMentionStore.Entry> reloaded = RamblerAtMentionStore.readEntries(context);
            assertEquals(4, reloaded.size());
            // Most recently recorded entries appear first so Settings preview reflects new entries.
            assertTrue(
                    "01711223344".equals(reloaded.get(0).token)
                            || "@company.org".equals(reloaded.get(0).token));
        } finally {
            RamblerAtMentionStore.replaceEntries(
                    context, Collections.<RamblerAtMentionStore.Entry>emptyList());
            RamblerAtMentionStore.resetCacheForTesting();
        }
    }

    @Test
    public void backupManagerRoundTripsExpandedSectionsCachesAndPendingFlush() {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        prefs.edit().clear().commit();
        RamblerEnhancementsSettings.defaultPreferencesOrNull(context).edit().clear().commit();
        RamblerLearnedFixes.clearAll(context);
        RamblerAtMentionStore.replaceEntries(
                context, Collections.<RamblerAtMentionStore.Entry>emptyList());
        RamblerSwiftKeyShortcutsStore.clearAll(context);

        final List<String> dictWords = new java.util.ArrayList<String>(
                Collections.singletonList("RamblerWord"));
        final boolean[] addWordsOk = {true};
        RamblerMuseStatsBridge.setBackendForTesting(new RamblerMuseStatsBridge.Backend() {
            @Override
            public List<String> readWords(Context c) {
                return new java.util.ArrayList<String>(dictWords);
            }

            @Override
            public boolean addWords(Context c, java.util.Collection<String> words) {
                if (!addWordsOk[0]) {
                    return false;
                }
                dictWords.addAll(words);
                return true;
            }

            @Override
            public boolean removeWord(Context c, String word) {
                return dictWords.remove(word);
            }

            @Override
            public boolean clearAllWords(Context c) {
                dictWords.clear();
                return true;
            }

            @Override
            public String readCustomInstruction(Context c) {
                return "";
            }

            @Override
            public boolean writeCustomInstruction(Context c, String value) {
                return true;
            }
        });

        try {
            com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings
                    .setEnabled(context, false);
            List<RamblerLearnedFixes.EditPair> pairs = Collections.singletonList(
                    new RamblerLearnedFixes.EditPair("বারি", "বারি", "বাড়ি"));
            RamblerLearnedFixes.DictationEdit dEdit = new RamblerLearnedFixes.DictationEdit(
                    RamblerLearnedFixes.Outcome.EDITED,
                    pairs,
                    1,
                    1,
                    Collections.<List<String>>emptyList());
            RamblerLearnedFixes.recordEdit(context, dEdit, 1000L);
            RamblerLearnedFixes.recordEdit(context, dEdit, 2000L);
            assertEquals(1, RamblerLearnedFixes.readActiveFixes(context).size());

            RamblerAtMentionStore.replaceEntries(
                    context,
                    Collections.singletonList(
                            new RamblerAtMentionStore.Entry("@username", 4, 2000L)));
            RamblerSwiftKeyShortcutsStore.putShortcut(context, "!hi", "Hello");
            prefs.edit().putBoolean(
                    "pref_rambler_hidden_flag_enable_email_provider_completion", false).commit();

            String exported = RamblerBackupManager.exportJson(context);

            // Reset state and fail dictionary restore on first import to exercise pending staging.
            com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings
                    .setEnabled(context, true);
            RamblerLearnedFixes.clearAll(context);
            RamblerAtMentionStore.replaceEntries(
                    context, Collections.<RamblerAtMentionStore.Entry>emptyList());
            RamblerSwiftKeyShortcutsStore.clearAll(context);
            prefs.edit().putBoolean(
                    "pref_rambler_hidden_flag_enable_email_provider_completion", true).commit();
            dictWords.clear();
            addWordsOk[0] = false;

            RamblerBackupManager.ImportResult res =
                    RamblerBackupManager.importJson(context, exported);
            assertTrue(res.message, res.success);
            assertFalse(com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings
                    .isEnabled(context));
            assertEquals(1, RamblerLearnedFixes.readActiveFixes(context).size());
            assertEquals(1, RamblerAtMentionStore.readEntries(context).size());
            assertEquals("@username", RamblerAtMentionStore.readEntries(context).get(0).token);
            assertEquals(1, RamblerSwiftKeyShortcutsStore.readShortcuts(context).size());
            assertFalse(prefs.getBoolean(
                    "pref_rambler_hidden_flag_enable_email_provider_completion", true));
            assertNotNull(prefs.getString(
                    RamblerBackupManager.PREF_KEY_PENDING_RESTORE_WORDS, null));

            // Cooldown gate after failed flush, then forced flush clears pending words.
            assertEquals(0, RamblerBackupManager.flushPendingDictionaryWords(context, false));
            addWordsOk[0] = true;
            assertEquals(0, RamblerBackupManager.flushPendingDictionaryWords(context, false));
            assertEquals(1, RamblerBackupManager.flushPendingDictionaryWords(context, true));
            assertNull(prefs.getString(
                    RamblerBackupManager.PREF_KEY_PENDING_RESTORE_WORDS, null));
            assertTrue(dictWords.contains("RamblerWord"));
        } finally {
            com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings
                    .setEnabled(context, true);
            RamblerLearnedFixes.clearAll(context);
            RamblerAtMentionStore.replaceEntries(
                    context, Collections.<RamblerAtMentionStore.Entry>emptyList());
            RamblerSwiftKeyShortcutsStore.clearAll(context);
            prefs.edit().clear().commit();
        }
    }

    @Test
    public void clipboardReorderTwoPhaseImageRenameNeverOverwritesAndUsesWeakHolder() {
        long[] temps = RamblerClipboardReorderRuntime.computeNonCollidingTempTimestamps(
                3, new long[]{1000L, 2000L, 3000L});
        assertEquals(3, temps.length);
        java.util.Set<Long> seen = new java.util.HashSet<Long>(
                Arrays.asList(1000L, 2000L, 3000L));
        for (long t : temps) {
            assertTrue("Temp timestamp must be positive", t > 0L);
            assertTrue("Temp timestamp must be unique & non-colliding: " + t, seen.add(t));
        }

        // Near Long.MAX_VALUE boundary still yields valid positive non-colliding timestamps.
        long[] edgeTemps = RamblerClipboardReorderRuntime.computeNonCollidingTempTimestamps(
                2, new long[]{Long.MAX_VALUE - 1L, Long.MAX_VALUE});
        assertEquals(2, edgeTemps.length);
        assertTrue(edgeTemps[0] > 0L && edgeTemps[1] > 0L && edgeTemps[0] != edgeTemps[1]);

        // Swap two image clips [B@1000 -> 2000, A@2000 -> 1000] + one text clip [T@500 -> 600].
        // Two-phase staging must NEVER rename an image onto an occupied timestamp.
        final Object clipB = new Object();
        final Object clipA = new Object();
        final Object clipT = new Object();
        final java.util.Map<Long, String> diskFiles = new java.util.HashMap<Long, String>();
        diskFiles.put(1000L, "image-B-bytes");
        diskFiles.put(2000L, "image-A-bytes");
        final java.util.Map<Object, Long> clipTimestamps = new java.util.HashMap<Object, Long>();
        clipTimestamps.put(clipB, 1000L);
        clipTimestamps.put(clipA, 2000L);
        clipTimestamps.put(clipT, 500L);

        List<RamblerClipboardReorderRuntime.ClipTimestampUpdate> updates = Arrays.asList(
                new RamblerClipboardReorderRuntime.ClipTimestampUpdate(clipB, 1000L, 2000L, true),
                new RamblerClipboardReorderRuntime.ClipTimestampUpdate(clipA, 2000L, 1000L, true),
                new RamblerClipboardReorderRuntime.ClipTimestampUpdate(clipT, 500L, 600L, false));

        List<Object> updated = RamblerClipboardReorderRuntime.executeTwoPhaseUpdates(
                updates,
                new long[]{1000L, 2000L, 500L},
                new RamblerClipboardReorderRuntime.TimestampRenamer() {
                    @Override
                    public boolean renameImageClip(Object clip, long newMillis) {
                        assertFalse("Image rename must never overwrite occupied target " + newMillis,
                                diskFiles.containsKey(Long.valueOf(newMillis)));
                        Long oldTs = clipTimestamps.get(clip);
                        assertNotNull(oldTs);
                        String payload = diskFiles.remove(oldTs);
                        assertNotNull("Source image file missing at " + oldTs, payload);
                        diskFiles.put(Long.valueOf(newMillis), payload);
                        clipTimestamps.put(clip, Long.valueOf(newMillis));
                        return true;
                    }

                    @Override
                    public void setTextClipTimestamp(Object clip, long newMillis) {
                        clipTimestamps.put(clip, Long.valueOf(newMillis));
                    }
                });

        assertEquals(3, updated.size());
        assertEquals("image-B-bytes", diskFiles.get(2000L));
        assertEquals("image-A-bytes", diskFiles.get(1000L));
        assertEquals(Long.valueOf(2000L), clipTimestamps.get(clipB));
        assertEquals(Long.valueOf(1000L), clipTimestamps.get(clipA));
        assertEquals(Long.valueOf(600L), clipTimestamps.get(clipT));

        // DragSession holds activeHolder via WeakReference to prevent WeakHashMap value->key leak.
        RamblerClipboardReorderRuntime.DragSession session =
                new RamblerClipboardReorderRuntime.DragSession();
        Object holder = new Object();
        session.setActiveHolder(holder);
        assertNotNull(session.activeHolder);
        assertTrue(session.getActiveHolder() == holder);
        session.setActiveHolder(null);
        assertNull(session.getActiveHolder());
    }

    @Test
    public void autoUpdaterPrefersRamblerBanglaApkGuardsBackwardClockAndEnforcesSingleFlight() {
        String jsonTrailingOtherApk = "{"
                + "\"tag_name\":\"v37.1.0\","
                + "\"html_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v37.1.0\","
                + "\"body\":\"Notes\","
                + "\"assets\":["
                + "{\"name\":\"RamblerBangla-v37.1.0-gboard-18.5.4-arm64-v8a.apk\",\"size\":90000000,"
                + "\"browser_download_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/download/v37.1.0/RamblerBangla-v37.1.0-gboard-18.5.4-arm64-v8a.apk\"},"
                + "{\"name\":\"helper-debug.apk\",\"size\":1000,"
                + "\"browser_download_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/download/v37.1.0/helper-debug.apk\"}"
                + "]}";
        RamblerAutoUpdater.ReleaseInfo first =
                RamblerAutoUpdater.parseLatestReleaseJson(jsonTrailingOtherApk);
        assertNotNull(first);
        assertEquals("RamblerBangla-v37.1.0-gboard-18.5.4-arm64-v8a.apk", first.apkName);

        String jsonLeadingOtherApk = "{"
                + "\"tag_name\":\"v37.1.0\","
                + "\"html_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v37.1.0\","
                + "\"body\":\"Notes\","
                + "\"assets\":["
                + "{\"name\":\"helper-debug.apk\",\"size\":1000,"
                + "\"browser_download_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/download/v37.1.0/helper-debug.apk\"},"
                + "{\"name\":\"RamblerBangla-v37.1.0-gboard-18.5.4-arm64-v8a.apk\",\"size\":90000000,"
                + "\"browser_download_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/download/v37.1.0/RamblerBangla-v37.1.0-gboard-18.5.4-arm64-v8a.apk\"}"
                + "]}";
        RamblerAutoUpdater.ReleaseInfo second =
                RamblerAutoUpdater.parseLatestReleaseJson(jsonLeadingOtherApk);
        assertNotNull(second);
        assertEquals("RamblerBangla-v37.1.0-gboard-18.5.4-arm64-v8a.apk", second.apkName);

        // Backward clock jump (nowMs < lastMs) must trigger an update check instead of starving.
        assertTrue(RamblerAutoUpdater.shouldAutoCheckNow(0L, 1000L));
        assertTrue(RamblerAutoUpdater.shouldAutoCheckNow(5_000_000L, 1_000_000L));
        assertFalse(RamblerAutoUpdater.shouldAutoCheckNow(1_000_000L, 1_000_000L + 60_000L));
        assertTrue(RamblerAutoUpdater.shouldAutoCheckNow(
                1_000_000L, 1_000_000L + RamblerAutoUpdater.AUTO_CHECK_INTERVAL_MS));

        // Single-flight guard rejects a second concurrent download cleanly.
        Context context = RuntimeEnvironment.getApplication();
        final String[] errorMsg = {null};
        RamblerAutoUpdater.setDownloadInProgressForTesting(true);
        try {
            RamblerAutoUpdater.downloadAndVerifyAsync(
                    context,
                    first,
                    new java.util.concurrent.atomic.AtomicBoolean(false),
                    new RamblerAutoUpdater.DownloadCallback() {
                        @Override
                        public void onProgress(int percent, long downloadedBytes, long totalBytes) {
                        }

                        @Override
                        public void onReadyToInstall(java.io.File verifiedApk, String sha256Hex) {
                        }

                        @Override
                        public void onError(String message) {
                            errorMsg[0] = message;
                        }
                    });
        } finally {
            RamblerAutoUpdater.setDownloadInProgressForTesting(false);
        }
        assertNotNull(errorMsg[0]);
        assertTrue(errorMsg[0].toLowerCase(java.util.Locale.US).contains("already in progress"));
    }

    @Test
    public void backupManagerRoundTripsAllSwiftKeySettingsAndBatchesShortcuts() {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        prefs.edit().clear().commit();
        RamblerSwiftKeyShortcutsStore.resetCacheForTesting();
        try {
            prefs.edit()
                    .putBoolean(RamblerSwiftKeyShortcutsStore.PREF_KEY_SWIFTKEY_ENABLED, true)
                    .putBoolean(RamblerSwiftKeyShortcutsStore.PREF_KEY_SHORTCUTS_ENABLED, true)
                    .putBoolean(RamblerBackupManager.PREF_KEY_SWIFTKEY_SHIFT_CASE, true)
                    .putBoolean(RamblerBackupManager.PREF_KEY_SWIFTKEY_PUNCT_TRIM, true)
                    .putBoolean(RamblerBackupManager.PREF_KEY_SWIFTKEY_TYPING_STATS, true)
                    .putBoolean(RamblerBackupManager.PREF_KEY_SWIFTKEY_AUTO_SPACE, false)
                    .putBoolean(RamblerBackupManager.PREF_KEY_SWIFTKEY_QUICK_PREDICT_SPACE, true)
                    .putBoolean(RamblerBackupManager.PREF_KEY_SWIFTKEY_BACKSPACE_UNDO, true)
                    .putBoolean(RamblerBackupManager.PREF_KEY_SWIFTKEY_AUTO_CAP_I, true)
                    .putBoolean(RamblerBackupManager.PREF_KEY_SWIFTKEY_SHORTCUT_SPACE_EXPAND, true)
                    .commit();
            RamblerSwiftKeyShortcutsStore.replaceShortcuts(
                    context,
                    Arrays.asList(
                            new RamblerSwiftKeyShortcutsStore.Shortcut("!a", "Alpha"),
                            new RamblerSwiftKeyShortcutsStore.Shortcut("!b", "Beta")));

            String json = RamblerBackupManager.exportJson(context);
            assertTrue(json.contains("\"swiftKeyEnabled\": true"));
            assertTrue(json.contains("\"shortcutsEnabled\": true"));
            assertTrue(json.contains("\"shiftCaseEnabled\": true"));
            assertTrue(json.contains("\"punctTrimEnabled\": true"));
            assertTrue(json.contains("\"typingStatsEnabled\": true"));
            assertTrue(json.contains("\"autoSpaceEnabled\": false"));
            assertTrue(json.contains("\"quickPredictSpaceEnabled\": true"));
            assertTrue(json.contains("\"backspaceUndoEnabled\": true"));
            assertTrue(json.contains("\"autoCapIEnabled\": true"));
            assertTrue(json.contains("\"shortcutSpaceExpandEnabled\": true"));

            // Flip all values and clear shortcuts, then import and verify complete restoration.
            prefs.edit()
                    .putBoolean(RamblerSwiftKeyShortcutsStore.PREF_KEY_SWIFTKEY_ENABLED, false)
                    .putBoolean(RamblerSwiftKeyShortcutsStore.PREF_KEY_SHORTCUTS_ENABLED, false)
                    .putBoolean(RamblerBackupManager.PREF_KEY_SWIFTKEY_SHIFT_CASE, false)
                    .putBoolean(RamblerBackupManager.PREF_KEY_SWIFTKEY_PUNCT_TRIM, false)
                    .putBoolean(RamblerBackupManager.PREF_KEY_SWIFTKEY_TYPING_STATS, false)
                    .putBoolean(RamblerBackupManager.PREF_KEY_SWIFTKEY_AUTO_SPACE, true)
                    .putBoolean(RamblerBackupManager.PREF_KEY_SWIFTKEY_QUICK_PREDICT_SPACE, false)
                    .putBoolean(RamblerBackupManager.PREF_KEY_SWIFTKEY_BACKSPACE_UNDO, false)
                    .putBoolean(RamblerBackupManager.PREF_KEY_SWIFTKEY_AUTO_CAP_I, false)
                    .putBoolean(RamblerBackupManager.PREF_KEY_SWIFTKEY_SHORTCUT_SPACE_EXPAND, false)
                    .commit();
            RamblerSwiftKeyShortcutsStore.clearAll(context);
            assertEquals(0, RamblerSwiftKeyShortcutsStore.countShortcuts(context));

            RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(context, json);
            assertTrue(res.message, res.success);
            assertTrue(prefs.getBoolean(RamblerSwiftKeyShortcutsStore.PREF_KEY_SWIFTKEY_ENABLED, false));
            assertTrue(prefs.getBoolean(RamblerSwiftKeyShortcutsStore.PREF_KEY_SHORTCUTS_ENABLED, false));
            assertTrue(prefs.getBoolean(RamblerBackupManager.PREF_KEY_SWIFTKEY_SHIFT_CASE, false));
            assertTrue(prefs.getBoolean(RamblerBackupManager.PREF_KEY_SWIFTKEY_PUNCT_TRIM, false));
            assertTrue(prefs.getBoolean(RamblerBackupManager.PREF_KEY_SWIFTKEY_TYPING_STATS, false));
            assertFalse(prefs.getBoolean(RamblerBackupManager.PREF_KEY_SWIFTKEY_AUTO_SPACE, true));
            assertTrue(prefs.getBoolean(RamblerBackupManager.PREF_KEY_SWIFTKEY_QUICK_PREDICT_SPACE, false));
            assertTrue(prefs.getBoolean(RamblerBackupManager.PREF_KEY_SWIFTKEY_BACKSPACE_UNDO, false));
            assertTrue(prefs.getBoolean(RamblerBackupManager.PREF_KEY_SWIFTKEY_AUTO_CAP_I, false));
            assertTrue(prefs.getBoolean(RamblerBackupManager.PREF_KEY_SWIFTKEY_SHORTCUT_SPACE_EXPAND, false));
            assertEquals(2, RamblerSwiftKeyShortcutsStore.countShortcuts(context));
        } finally {
            RamblerSwiftKeyShortcutsStore.clearAll(context);
            RamblerSwiftKeyShortcutsStore.resetCacheForTesting();
            prefs.edit().clear().commit();
        }
    }

    @Test
    public void directBootLockedGuardsAtMentionWritesAndReloadsSwiftKeyShortcutsOnUnlock() {
        DirectBootSimulatedContext simCtx =
                new DirectBootSimulatedContext(RuntimeEnvironment.getApplication());
        RamblerAtMentionStore.resetCacheForTesting();
        RamblerSwiftKeyShortcutsStore.resetCacheForTesting();
        try {
            // 1. Seed CE storage while unlocked.
            simCtx.locked = false;
            RamblerAtMentionStore.replaceEntries(
                    simCtx,
                    Collections.singletonList(
                            new RamblerAtMentionStore.Entry("@ceHandle", 3, 5000L)));
            assertTrue(RamblerSwiftKeyShortcutsStore.putShortcut(simCtx, "!ce", "CeValue"));
            RamblerAtMentionStore.resetCacheForTesting();
            RamblerSwiftKeyShortcutsStore.resetCacheForTesting();

            // 2. Lock (Direct Boot): writes must be ignored; DE fallback reads return empty.
            simCtx.locked = true;
            RamblerAtMentionStore.clearAll(simCtx);
            RamblerAtMentionStore.replaceEntries(
                    simCtx,
                    Collections.singletonList(
                            new RamblerAtMentionStore.Entry("@deHandle", 1, 1000L)));
            assertTrue(RamblerSwiftKeyShortcutsStore.readShortcuts(simCtx).isEmpty());
            assertFalse(RamblerSwiftKeyShortcutsStore.putShortcut(simCtx, "!de", "DeValue"));

            // 3. Unlock (CE available): WITHOUT resetting cache, both stores reload CE data!
            simCtx.locked = false;
            List<RamblerAtMentionStore.Entry> mentions = RamblerAtMentionStore.readEntries(simCtx);
            assertEquals(1, mentions.size());
            assertEquals("@ceHandle", mentions.get(0).token);

            List<RamblerSwiftKeyShortcutsStore.Shortcut> shortcuts =
                    RamblerSwiftKeyShortcutsStore.readShortcuts(simCtx);
            assertEquals(1, shortcuts.size());
            assertEquals("!ce", shortcuts.get(0).trigger);
            assertEquals("CeValue", shortcuts.get(0).expansion);
        } finally {
            simCtx.locked = false;
            RamblerAtMentionStore.clearAll(simCtx);
            RamblerAtMentionStore.resetCacheForTesting();
            RamblerSwiftKeyShortcutsStore.clearAll(simCtx);
            RamblerSwiftKeyShortcutsStore.resetCacheForTesting();
        }
    }

    @Test
    public void activityBoundedSafReadAndSectionNavigatorBackStackWork() {
        byte[] exact = "hello".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        RamblerEnhancementsActivity.BoundedReadResult ok =
                RamblerEnhancementsActivity.readBoundedUtf8(
                        new java.io.ByteArrayInputStream(exact), 5);
        assertFalse(ok.tooLarge);
        assertFalse(ok.readError);
        assertEquals("hello", ok.content);

        byte[] overLimit = "hello!".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        RamblerEnhancementsActivity.BoundedReadResult rejected =
                RamblerEnhancementsActivity.readBoundedUtf8(
                        new java.io.ByteArrayInputStream(overLimit), 5);
        assertTrue(rejected.tooLarge);
        assertEquals("", rejected.content);
        assertEquals(5 * 1024 * 1024, RamblerEnhancementsActivity.MAX_SAF_READ_BYTES);

        // In-activity Back/Up stack: Hub -> History -> HistoryList -> Back -> History -> Back -> Hub -> exit.
        RamblerEnhancementsActivity.SectionNavigator nav =
                new RamblerEnhancementsActivity.SectionNavigator();
        nav.setRoot(null);
        assertNull(nav.current());
        assertTrue(nav.navigateTo(RamblerEnhancementsActivity.SECTION_HISTORY));
        assertEquals(RamblerEnhancementsActivity.SECTION_HISTORY, nav.current());
        assertTrue(nav.navigateTo(RamblerEnhancementsActivity.SECTION_HISTORY_LIST));
        assertEquals(RamblerEnhancementsActivity.SECTION_HISTORY_LIST, nav.current());

        // Verify save/restore round-trip preserves stack order across rotation.
        RamblerEnhancementsActivity.SectionNavigator restored =
                new RamblerEnhancementsActivity.SectionNavigator();
        restored.restore(nav.current(), nav.snapshotBackStack());
        assertEquals(RamblerEnhancementsActivity.SECTION_HISTORY_LIST, restored.current());
        assertTrue(restored.navigateBack());
        assertEquals(RamblerEnhancementsActivity.SECTION_HISTORY, restored.current());
        assertTrue(restored.navigateBack());
        assertNull(restored.current());
        assertFalse(restored.navigateBack());
    }

    @Test
    public void settingsBridgeDisambiguatesRegisterVsUnregisterAndReadBooleanAvoidsGetAll() {
        Context context = RuntimeEnvironment.getApplication();
        final SharedPreferences delegate =
                context.getSharedPreferences("read_bool_getall_test", Context.MODE_PRIVATE);
        delegate.edit().clear().commit();
        final int[] getAllCalls = {0};
        SharedPreferences countingPrefs = (SharedPreferences) java.lang.reflect.Proxy.newProxyInstance(
                SharedPreferences.class.getClassLoader(),
                new Class<?>[]{SharedPreferences.class},
                (proxy, method, args) -> {
                    if ("getAll".equals(method.getName())) {
                        getAllCalls[0]++;
                    }
                    try {
                        return method.invoke(delegate, args);
                    } catch (java.lang.reflect.InvocationTargetException e) {
                        throw e.getCause();
                    }
                });

        // Missing key must NOT allocate/call getAll().
        assertNull(RamblerEnhancementsSettings.readBooleanOrNull(countingPrefs, "missing_key"));
        assertEquals(0, getAllCalls[0]);

        // Boolean key must NOT call getAll().
        delegate.edit().putBoolean("bool_key", true).commit();
        assertEquals(Boolean.TRUE,
                RamblerEnhancementsSettings.readBooleanOrNull(countingPrefs, "bool_key"));
        assertEquals(0, getAllCalls[0]);

        // String-encoded boolean falls back to getAll() only on ClassCastException.
        delegate.edit().putString("str_key", "true").commit();
        assertEquals(Boolean.TRUE,
                RamblerEnhancementsSettings.readBooleanOrNull(countingPrefs, "str_key"));
        assertEquals(1, getAllCalls[0]);

        String originalPrefsClass = RamblerDynamicConfig.PREFS_CLASS;
        String originalGetInstance = RamblerDynamicConfig.PREFS_GET_INSTANCE_METHOD;
        try {
            // 1. Disambiguates registerListener vs aUnregisterListener even when unregister sorts first.
            FakeGboardPrefsWithUnregister.reset(context);
            RamblerDynamicConfig.PREFS_CLASS = FakeGboardPrefsWithUnregister.class.getName();
            RamblerDynamicConfig.PREFS_GET_INSTANCE_METHOD = "getInstance";
            RamblerEnhancementsSettings.clearGboardBridgeForTesting();

            final int[] callbacks = {0};
            assertTrue(RamblerEnhancementsSettings.registerGboardToggleListener(
                    context, () -> callbacks[0]++));
            assertEquals(0, FakeGboardPrefsWithUnregister.instance.unregisterCalls);
            assertTrue(FakeGboardPrefsWithUnregister.instance.registerCalls > 0);
            FakeGboardPrefsWithUnregister.instance.putBoolean(
                    RamblerEnhancementsSettings.PREF_KEY_APPEND_ONLY, true);
            assertEquals(1, callbacks[0]);

            // 2. Ambiguous obfuscated pair (a vs b) falls back cleanly to backing SharedPreferences.
            FakeAmbiguousObfuscatedPrefs.reset(context);
            RamblerDynamicConfig.PREFS_CLASS = FakeAmbiguousObfuscatedPrefs.class.getName();
            RamblerEnhancementsSettings.clearGboardBridgeForTesting();

            final int[] backingCallbacks = {0};
            assertTrue(RamblerEnhancementsSettings.registerGboardToggleListener(
                    context, () -> backingCallbacks[0]++));
            assertEquals(0, FakeAmbiguousObfuscatedPrefs.instance.aCalls);
            assertEquals(0, FakeAmbiguousObfuscatedPrefs.instance.bCalls);
            FakeAmbiguousObfuscatedPrefs.backing.edit()
                    .putBoolean(RamblerEnhancementsSettings.PREF_KEY_APPEND_ONLY, true)
                    .commit();
            assertEquals(1, backingCallbacks[0]);
        } finally {
            RamblerDynamicConfig.PREFS_CLASS = originalPrefsClass;
            RamblerDynamicConfig.PREFS_GET_INSTANCE_METHOD = originalGetInstance;
            RamblerEnhancementsSettings.clearGboardBridgeForTesting();
            delegate.edit().clear().commit();
        }
    }

    @Test
    public void waveformExitFadeAtZeroAlphaDoesNotFlashBright() {
        RamblerDynamicConfig.DRAWABLE_SHADER_FIELD = "renamedShader";
        RamblerDynamicConfig.DRAWABLE_CORNER_RADIUS_FIELD = "renamedRadius";
        RamblerDynamicConfig.SHADER_PROCESSING_FIELD = "renamedProc";
        RamblerDynamicConfig.SHADER_COLLAPSING_FIELD = "renamedCollapse";
        RamblerDynamicConfig.SHADER_EXIT_FADE_FIELD = "renamedFade";
        RamblerDynamicConfig.SHADER_GLOBAL_ALPHA_FIELD = "renamedAlpha";

        Context context = RuntimeEnvironment.getApplication();
        FrameLayout header = new FrameLayout(context);
        header.layout(0, 0, 1080, 144);
        RenamedRamblerDrawable drawable = new RenamedRamblerDrawable();
        drawable.setBounds(0, 0, 1080, 144);

        RamblerWaveformRuntime.onAttach(header, drawable);
        RamblerWaveformRuntime.onSpeechLevel(70, drawable, header);
        RamblerWaveformRuntime.setSnapshotOverrideForTesting(
                new RamblerWaveformSettings.SettingsSnapshot(
                        RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE,
                        RamblerWaveformSettings.PROCESSING_PULSE,
                        "#FF614F",
                        "#22D3EE"));

        Canvas canvas = new Canvas(Bitmap.createBitmap(1080, 144, Bitmap.Config.ARGB_8888));
        // Active recording with zero alpha still clamps to 1.0f so bar isn't blanked.
        drawable.renamedShader.renamedCollapse = false;
        drawable.renamedShader.renamedAlpha = 0.0f;
        assertTrue(RamblerWaveformRuntime.maybeDraw(drawable, canvas));

        // Mid-exit fade with positive alpha continues painting smoothly.
        drawable.renamedShader.renamedCollapse = true;
        drawable.renamedShader.renamedFade = true;
        drawable.renamedShader.renamedAlpha = 0.25f;
        assertTrue(RamblerWaveformRuntime.maybeDraw(drawable, canvas));

        // Collapsing exit fade reaching 0.0f must NOT clamp back to 1.0f and flash bright.
        drawable.renamedShader.renamedAlpha = 0.0f;
        assertFalse("Collapsing zero-alpha exit frame must not flash full brightness",
                RamblerWaveformRuntime.maybeDraw(drawable, canvas));
    }

    @Test
    public void versionIs3710AndBackupRoundTripsSlashCommandsWith5MbCap() throws Exception {
        assertEquals("40.22.0", RamblerAutoUpdater.CURRENT_VERSION);

        Context context = RuntimeEnvironment.getApplication();
        RamblerAtMentionStore.resetCacheForTesting();
        try {
            RamblerAtMentionStore.replaceEntries(
                    context,
                    Arrays.asList(
                            new RamblerAtMentionStore.Entry("/swarm", 5, 8000L),
                            new RamblerAtMentionStore.Entry("/compact", 3, 7000L),
                            new RamblerAtMentionStore.Entry("@username", 4, 6000L),
                            new RamblerAtMentionStore.Entry("+8801712345678", 2, 5000L)));

            // Runtime candidate resolution supplies /commands normally and fails closed when sensitive=true.
            RamblerAtMentionStripRuntime.ResolvedCandidates active =
                    RamblerAtMentionStripRuntime.resolveCandidatesForInput(
                            context, "run /sw", "", 5, false, false);
            assertNotNull(active);
            assertEquals(1, active.specs.size());
            assertEquals("/swarm", active.specs.get(0).text);
            assertNull(RamblerAtMentionStripRuntime.resolveCandidatesForInput(
                    context, "run /sw", "", 5, false, true));

            String json = RamblerBackupManager.exportJson(context);
            org.json.JSONArray exportedEntries = new org.json.JSONObject(json)
                    .getJSONObject("atMentions")
                    .getJSONArray("entries");
            java.util.Set<String> exportedTokens = new java.util.HashSet<String>();
            for (int i = 0; i < exportedEntries.length(); i++) {
                exportedTokens.add(exportedEntries.getJSONObject(i).getString("token"));
            }
            assertTrue(exportedTokens.contains("/swarm"));
            assertTrue(exportedTokens.contains("/compact"));

            RamblerAtMentionStore.clearAll(context);
            assertEquals(0, RamblerAtMentionStore.countLearned(context));

            RamblerBackupManager.ImportResult imported = RamblerBackupManager.importJson(context, json);
            assertTrue(imported.message, imported.success);
            List<RamblerAtMentionStore.Entry> restored = RamblerAtMentionStore.readEntries(context);
            assertEquals(4, restored.size());
            boolean hasSwarm = false;
            boolean hasCompact = false;
            for (RamblerAtMentionStore.Entry e : restored) {
                if ("/swarm".equals(e.token)) hasSwarm = true;
                if ("/compact".equals(e.token)) hasCompact = true;
            }
            assertTrue(hasSwarm);
            assertTrue(hasCompact);

            // Direct importJson 5 MB size guard rejects oversized payloads fail-closed.
            char[] big = new char[RamblerBackupManager.MAX_BACKUP_JSON_BYTES + 16];
            Arrays.fill(big, 'a');
            RamblerBackupManager.ImportResult tooLarge =
                    RamblerBackupManager.importJson(context, new String(big));
            assertFalse(tooLarge.success);
            assertTrue(tooLarge.message.toLowerCase(java.util.Locale.US).contains("too large"));
        } finally {
            RamblerAtMentionStore.clearAll(context);
            RamblerAtMentionStore.resetCacheForTesting();
        }

        // Personalized strip section navigation & title are wired cleanly.
        assertEquals(RamblerEnhancementsActivity.SECTION_PERSONALIZED_STRIP,
                RamblerEnhancementsActivity.normalizeSection(
                        RamblerEnhancementsActivity.SECTION_PERSONALIZED_STRIP));
        assertTrue(RamblerEnhancementsActivity.titleForSection(
                RamblerEnhancementsActivity.SECTION_PERSONALIZED_STRIP).contains("/"));
        RamblerEnhancementsActivity.SectionNavigator nav =
                new RamblerEnhancementsActivity.SectionNavigator();
        nav.setRoot(null);
        assertFalse(nav.canGoBack());
        assertTrue(nav.navigateTo(RamblerEnhancementsActivity.SECTION_PERSONALIZED_STRIP));
        assertTrue(nav.canGoBack());
        assertTrue(nav.navigateBack());
        assertFalse(nav.canGoBack());
    }

    @Test
    public void voiceOrbSettingsDefaultsLiveKeysSectionAndLegacyBackupCompat() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        try {
            // 1. Defaults (both normal unlocked context and null context):
            //    Legacy Seamless voice typing is OFF by default in v40.1.0; Floating Voice Toolbar is ON.
            assertFalse(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(context));
            assertFalse(RamblerEnhancementsSettings.readAutoCollapseOnMic(context));
            assertFalse(RamblerEnhancementsSettings.readDirectToVoiceToolbar(context));
            assertTrue(RamblerEnhancementsSettings.readFloatingVoiceToolbarEnabled(context));
            assertEquals(RamblerEnhancementsSettings.FLOATING_ORIENTATION_VERTICAL,
                    RamblerEnhancementsSettings.readFloatingToolbarOrientation(context));
            assertFalse(RamblerEnhancementsSettings.readFloatingToolbarShrunk(context));
            assertFalse(RamblerEnhancementsSettings.readFloatingToolbarAutoStart(context));
            assertEquals(RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO,
                    RamblerEnhancementsSettings.readOrbBackspaceChipMode(context));
            assertEquals(RamblerEnhancementsSettings.DEFAULT_ORB_IDLE_DIM_ALPHA,
                    RamblerEnhancementsSettings.readOrbIdleDimAlpha(context), 0.001f);
            assertEquals(RamblerEnhancementsSettings.DEFAULT_FLOATING_TOOLBAR_BUTTON_ORDER,
                    RamblerEnhancementsSettings.readFloatingToolbarButtonOrder(context));
            assertTrue(RamblerEnhancementsSettings.readOrbSideDockEnabled(context));
            assertFalse(RamblerEnhancementsSettings.readRadialWheelQuickActionsEnabled(context));
            assertTrue(RamblerEnhancementsSettings.readVoiceControlCommandsEnabled(context));

            assertFalse(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(null));
            assertFalse(RamblerEnhancementsSettings.readAutoCollapseOnMic(null));
            assertFalse(RamblerEnhancementsSettings.readDirectToVoiceToolbar(null));
            assertTrue(RamblerEnhancementsSettings.readFloatingVoiceToolbarEnabled(null));
            assertEquals(RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO,
                    RamblerEnhancementsSettings.readOrbBackspaceChipMode(null));
            assertEquals(RamblerEnhancementsSettings.DEFAULT_ORB_IDLE_DIM_ALPHA,
                    RamblerEnhancementsSettings.readOrbIdleDimAlpha(null), 0.001f);
            assertEquals(RamblerEnhancementsSettings.DEFAULT_FLOATING_TOOLBAR_BUTTON_ORDER,
                    RamblerEnhancementsSettings.readFloatingToolbarButtonOrder(null));
            assertTrue(RamblerEnhancementsSettings.readOrbSideDockEnabled(null));
            assertFalse(RamblerEnhancementsSettings.readRadialWheelQuickActionsEnabled(null));
            assertTrue(RamblerEnhancementsSettings.readVoiceControlCommandsEnabled(null));

            // 1b. Independent Orb & Toolbar perimeter waveform settings
            RamblerWaveformSettings.preferencesOrNull(context).edit().clear().commit();
            assertTrue(RamblerWaveformSettings.readOrbBorderFollowsWaveform(context));
            assertTrue(RamblerWaveformSettings.writeListeningStyle(
                    context, RamblerWaveformSettings.LISTENING_LIQUID_RIBBON));
            assertTrue(RamblerWaveformSettings.writeTuning(
                    context, RamblerWaveformSettings.GLOW_LOOK_IOS_HALO, 2.8f, 1.6f, 1.4f));
            assertEquals(
                    RamblerWaveformSettings.LISTENING_LIQUID_RIBBON,
                    RamblerWaveformSettings.orbBorderSnapshot(context).getListeningStyle());

            // Switching match OFF exposes independent Orb snapshot with unified tuning
            assertTrue(RamblerWaveformSettings.writeOrbBorderFollowsWaveform(context, false));
            RamblerWaveformSettings.SettingsSnapshot orbDefaultCustom =
                    RamblerWaveformSettings.orbBorderSnapshot(context);
            assertEquals(
                    RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
                    orbDefaultCustom.getListeningStyle());
            assertEquals(
                    RamblerWaveformSettings.PROCESSING_COMET_ORBIT,
                    orbDefaultCustom.getProcessingStyle());
            assertEquals(RamblerWaveformSettings.GLOW_LOOK_IOS_HALO, orbDefaultCustom.getGlowLook());
            assertEquals(2.8f, orbDefaultCustom.getDotSpacingDp(), 0.01f);
            assertEquals(1.6f, orbDefaultCustom.getGlowIntensity(), 0.01f);
            assertEquals(1.4f, orbDefaultCustom.getVoiceResponse(), 0.01f);

            assertTrue(RamblerWaveformSettings.writeOrbListeningStyle(
                    context, RamblerWaveformSettings.LISTENING_PARTICLE_STREAM));
            assertTrue(RamblerWaveformSettings.writeOrbProcessingStyle(
                    context, RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE));
            assertTrue(RamblerWaveformSettings.writeOrbListeningColor(
                    context, RamblerWaveformSettings.PRESET_CORAL));
            assertTrue(RamblerWaveformSettings.writeOrbProcessingCustomColor(context, "112233"));
            SharedPreferences wPrefs = RamblerWaveformSettings.preferencesOrNull(context);
            assertEquals(
                    RamblerWaveformSettings.PRESET_CORAL,
                    RamblerWaveformSettings.readOrbListeningColorSelection(wPrefs));
            assertEquals(
                    RamblerWaveformSettings.COLOR_SELECTION_CUSTOM,
                    RamblerWaveformSettings.readOrbProcessingColorSelection(wPrefs));
            assertEquals("#112233", RamblerWaveformSettings.readOrbProcessingCustomColor(wPrefs));
            RamblerWaveformSettings.SettingsSnapshot orbCustomized =
                    RamblerWaveformSettings.orbBorderSnapshot(context);
            assertEquals(
                    RamblerWaveformSettings.LISTENING_PARTICLE_STREAM,
                    orbCustomized.getListeningStyle());
            assertEquals(
                    RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE,
                    orbCustomized.getProcessingStyle());
            assertEquals(RamblerWaveformSettings.PRESET_CORAL, orbCustomized.getListeningColorValue());
            assertEquals("#112233", orbCustomized.getProcessingColorValue());
            RamblerWaveformSettings.preferencesOrNull(context).edit().clear().commit();

            // 2. Active Voice Toolbar keys are registered as live toggle keys
            assertTrue(RamblerEnhancementsSettings.isLiveToggleKey(
                    RamblerEnhancementsSettings.PREF_KEY_NATIVE_VOICE_TOOLBAR));
            assertTrue(RamblerEnhancementsSettings.isLiveToggleKey(
                    RamblerEnhancementsSettings.PREF_KEY_AUTO_COLLAPSE_ON_MIC));
            assertTrue(RamblerEnhancementsSettings.isLiveToggleKey(
                    RamblerEnhancementsSettings.PREF_KEY_DIRECT_TO_VOICE_TOOLBAR));

            // 3. Backwards compatibility: older backup omitting these keys leaves current values intact
            RamblerEnhancementsSettings.writeAutoCollapseOnMic(context, true);
            String legacyBackup = "{\"schemaVersion\":1,\"behavior\":{\"stripTrailingPeriod\":true}}";
            RamblerBackupManager.ImportResult legacyRes =
                    RamblerBackupManager.importJson(context, legacyBackup);
            assertTrue(legacyRes.message, legacyRes.success);
            assertTrue(RamblerEnhancementsSettings.readAutoCollapseOnMic(context));

            // 4. SECTION_VOICE_ORB routing, title, and navigation
            assertEquals(RamblerEnhancementsActivity.SECTION_VOICE_ORB,
                    RamblerEnhancementsActivity.normalizeSection(
                            RamblerEnhancementsActivity.SECTION_VOICE_ORB));
            assertEquals("Floating Voice Toolbar",
                    RamblerEnhancementsActivity.titleForSection(
                            RamblerEnhancementsActivity.SECTION_VOICE_ORB));
            RamblerEnhancementsActivity.SectionNavigator nav =
                    new RamblerEnhancementsActivity.SectionNavigator();
            nav.setRoot(null);
            assertTrue(nav.navigateTo(RamblerEnhancementsActivity.SECTION_VOICE_ORB));
            assertEquals(RamblerEnhancementsActivity.SECTION_VOICE_ORB, nav.current());
            assertTrue(nav.navigateBack());
            assertNull(nav.current());

            // 5. Voice toolbar hidden flag catalog stays deduplicated from legacy 8/5 catalogs
            assertEquals(8, RamblerHiddenFlagOverrideRuntime.entries().size());
            assertEquals(5, RamblerHiddenFlagOverrideRuntime.voiceEntries().size());
            List<RamblerHiddenFlagOverrideRuntime.Entry> voiceToolbar =
                    RamblerHiddenFlagOverrideRuntime.voiceToolbarEntries();
            assertEquals(4, voiceToolbar.size());
            java.util.Set<String> vtNames = new java.util.HashSet<String>();
            for (RamblerHiddenFlagOverrideRuntime.Entry entry : voiceToolbar) {
                vtNames.add(entry.flagName);
            }
            assertTrue(vtNames.contains("config_global_direct_to_dictation"));
            assertTrue(vtNames.contains("show_direct_to_dictation_access_point"));
            assertTrue(vtNames.contains("auto_collapse_keyboard_on_first_mic_tap"));
            assertTrue(vtNames.contains("enable_global_direct_to_voice_toolbar"));
        } finally {
            RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        }
    }

    @Test
    public void v3801StartupPreloadSkipOnEnglishMigrationAndDeclutteredAiUi() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        boolean prevPhonetic = RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC;
        boolean prevLite = RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT;
        try {
            // 1. Decluttered plain-English section title
            assertEquals("Optional Cloud AI (API Key)",
                    RamblerEnhancementsActivity.titleForSection(
                            RamblerEnhancementsActivity.SECTION_AI_ENGINE));

            // 2. English keyboard must NEVER trigger Bangla preload on keyboard open
            RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = true;
            RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT = true;
            com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix
                    .setActiveGboardKeyboard("en-US", "qwerty");
            assertFalse("English keyboard must skip Bangla preloading",
                    RamblerTextPipeline.shouldPreloadBanglaForCurrentKeyboard(context));

            // 3. One-time v38.0.1 upgrade migration clears legacy Seamless Voice Toolbar & unconfigured AI toggles
            RamblerEnhancementsSettings.writeNativeVoiceToolbarEnabled(context, true);
            RamblerEnhancementsSettings.writeAutoCollapseOnMic(context, true);
            RamblerEnhancementsSettings.writeDirectToVoiceToolbar(context, true);
            RamblerEnhancementsSettings.writeByokCleanupEnabled(context, true);
            RamblerEnhancementsSettings.writeDirectAsrEnabled(context, true);
            assertTrue(RamblerEnhancementsSettings.migrateV3801DefaultsIfNeeded(context));
            assertFalse(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(context));
            assertFalse(RamblerEnhancementsSettings.readAutoCollapseOnMic(context));
            assertFalse(RamblerEnhancementsSettings.readDirectToVoiceToolbar(context));
            assertFalse("Unconfigured BYOK cleanup must reset OFF on upgrade",
                    RamblerEnhancementsSettings.readByokCleanupEnabled(context));
            assertFalse("Unconfigured Direct ASR must reset OFF on upgrade to restore Spacebar Rambler+",
                    RamblerEnhancementsSettings.readDirectAsrEnabled(context));

            // 4. Migration is strictly one-time: explicit user opt-in afterwards is preserved
            RamblerEnhancementsSettings.writeNativeVoiceToolbarEnabled(context, true);
            assertFalse(RamblerEnhancementsSettings.migrateV3801DefaultsIfNeeded(context));
            assertTrue(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(context));

            // 5. Configured API key users keep BYOK & Direct ASR enabled across migration
            RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
            RamblerEnhancementsSettings.writeByokApiKey(context, "AIza-test-key");
            RamblerEnhancementsSettings.writeByokCleanupEnabled(context, true);
            RamblerEnhancementsSettings.writeDirectAsrEnabled(context, true);
            assertTrue(RamblerEnhancementsSettings.migrateV3801DefaultsIfNeeded(context));
            assertTrue(RamblerEnhancementsSettings.readByokCleanupEnabled(context));
            assertTrue(RamblerEnhancementsSettings.readDirectAsrEnabled(context));

            // 6. One-time v39.0.1 upgrade migration restores Google's native Voice Toolbar in grid menu
            //    while keeping auto-collapse OFF, and preserves explicit user opt-out afterwards.
            assertFalse(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(context));
            assertFalse(RamblerEnhancementsSettings.readDirectToVoiceToolbar(context));
            assertTrue(RamblerEnhancementsSettings.migrateV3901DefaultsIfNeeded(context));
            assertTrue(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(context));
            assertTrue(RamblerEnhancementsSettings.readDirectToVoiceToolbar(context));
            assertFalse(RamblerEnhancementsSettings.readAutoCollapseOnMic(context));

            RamblerEnhancementsSettings.writeNativeVoiceToolbarEnabled(context, false);
            assertFalse(RamblerEnhancementsSettings.migrateV3901DefaultsIfNeeded(context));
            assertFalse(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(context));

            // 7. One-time v40.1.0 upgrade migration clears legacy Seamless voice typing flags
            //    for upgrading v40.0.0 users so only the single Floating Voice Toolbar entry remains.
            RamblerEnhancementsSettings.writeNativeVoiceToolbarEnabled(context, true);
            RamblerEnhancementsSettings.writeAutoCollapseOnMic(context, true);
            RamblerEnhancementsSettings.writeDirectToVoiceToolbar(context, true);
            assertTrue(RamblerEnhancementsSettings.migrateV4010DefaultsIfNeeded(context));
            assertFalse(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(context));
            assertFalse(RamblerEnhancementsSettings.readAutoCollapseOnMic(context));
            assertFalse(RamblerEnhancementsSettings.readDirectToVoiceToolbar(context));
            assertFalse(RamblerEnhancementsSettings.migrateV4010DefaultsIfNeeded(context));
        } finally {
            RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = prevPhonetic;
            RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT = prevLite;
            com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix
                    .setActiveGboardKeyboard(null, null);
            RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        }
    }

    @Test
    public void clipboardTwoPhaseHandlesPartialFailureDuplicateOriginsAndUnchangedImages() {
        // 1. Partial failure in Phase 1: clipA moves to temp, clipB fails to leave 2000L.
        //    clipA must roll back to 1000L instead of staying pinned +1h in the future.
        final Object clipA = new Object();
        final Object clipB = new Object();
        final java.util.Map<Object, Long> tsMap = new java.util.HashMap<Object, Long>();
        tsMap.put(clipA, 1000L);
        tsMap.put(clipB, 2000L);
        List<RamblerClipboardReorderRuntime.ClipTimestampUpdate> swap = Arrays.asList(
                new RamblerClipboardReorderRuntime.ClipTimestampUpdate(clipA, 1000L, 2000L, true),
                new RamblerClipboardReorderRuntime.ClipTimestampUpdate(clipB, 2000L, 1000L, true));
        RamblerClipboardReorderRuntime.executeTwoPhaseUpdates(
                swap,
                new long[]{1000L, 2000L},
                new long[0],
                new RamblerClipboardReorderRuntime.TimestampRenamer() {
                    @Override
                    public boolean renameImageClip(Object clip, long newMillis) {
                        if (clip == clipB) {
                            return false;
                        }
                        tsMap.put(clip, Long.valueOf(newMillis));
                        return true;
                    }

                    @Override
                    public void setTextClipTimestamp(Object clip, long newMillis) {
                    }
                });
        assertEquals("Partially failed swap must roll clipA back to originalMillis",
                Long.valueOf(1000L), tsMap.get(clipA));
        assertEquals(Long.valueOf(2000L), tsMap.get(clipB));

        // 2. Duplicate originalMillis + cross-section unchanged image clip at 1999L:
        //    clip1 moves 2000->temp, clip2 fails to leave 2000, target 1999L is occupied by
        //    unchanged image clip -> clip1 must NOT overwrite 1999L or 2000L and must fall back
        //    below minExistingPos (never +1h future).
        final Object clip1 = new Object();
        final Object clip2 = new Object();
        final java.util.Map<Object, Long> dupMap = new java.util.HashMap<Object, Long>();
        dupMap.put(clip1, 2000L);
        dupMap.put(clip2, 2000L);
        List<RamblerClipboardReorderRuntime.ClipTimestampUpdate> dupUpdates = Arrays.asList(
                new RamblerClipboardReorderRuntime.ClipTimestampUpdate(clip1, 2000L, 1999L, true),
                new RamblerClipboardReorderRuntime.ClipTimestampUpdate(clip2, 2000L, 2001L, true));
        RamblerClipboardReorderRuntime.executeTwoPhaseUpdates(
                dupUpdates,
                new long[]{2000L, 2000L, 1999L},
                new long[]{1999L},
                new RamblerClipboardReorderRuntime.TimestampRenamer() {
                    @Override
                    public boolean renameImageClip(Object clip, long newMillis) {
                        if (clip == clip2) {
                            return false;
                        }
                        assertFalse("Must never overwrite unchanged image clip at 1999L",
                                newMillis == 1999L);
                        assertFalse("Must never overwrite duplicate clip2 still at 2000L",
                                newMillis == 2000L);
                        dupMap.put(clip, Long.valueOf(newMillis));
                        return true;
                    }

                    @Override
                    public void setTextClipTimestamp(Object clip, long newMillis) {
                    }
                });
        long finalClip1Ts = dupMap.get(clip1).longValue();
        assertTrue("Fallback must stay below min existing timestamp (not +1h future), got " + finalClip1Ts,
                finalClip1Ts > 0L && finalClip1Ts < 1999L);
    }

    @Test
    public void nativeBiasingOverrideSyncsBidirectionallyWithUseDictionaryWords() {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences ePrefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        ePrefs.edit().clear().commit();
        SharedPreferences defaultPrefs =
                RamblerEnhancementsSettings.defaultPreferencesOrNull(context);
        defaultPrefs.edit().clear().commit();

        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = true;
        RamblerDynamicConfig.FLAG_NAME_FIELD = "flagName";
        RamblerDynamicConfig.FLAG_RECOMPUTE_METHOD = "recompute";
        RamblerDynamicConfig.FLAG_NOTIFY_METHOD = "notifyListeners";
        RamblerDynamicConfig.HIDDEN_FLAG_FACTORY_CLASS = FakeFlagManager.class.getName();
        RamblerDynamicConfig.HIDDEN_FLAG_PRIORITY_CLASS = FakeFlagLayer.class.getName();
        RamblerDynamicConfig.HIDDEN_FLAG_WRITER_FACTORY_METHOD = "editor";
        RamblerDynamicConfig.HIDDEN_FLAG_SET_BOOL_METHOD = "setBool";

        FakeFlagManager.reset();
        RamblerHiddenFlagOverrideRuntime.resetForTesting();
        RamblerFlagRuntime.seedApplicationContext(context);

        // Existing user preference (false) is preserved when Gboard's native OVERRIDE layer is unset.
        assertTrue(RamblerEnhancementsSettings.writeUseDictionaryWords(context, false));
        FakeFlagManager.reset(); // simulate fresh upgrade where Gboard native OVERRIDE was never set
        RamblerEnhancementsSettings.writeLastNativeBiasingOverride(context, "");
        FakeLayeredOkiFlag biasingFlag = new FakeLayeredOkiFlag(
                RamblerFlagRuntime.SEND_WORDS_FLAG, Boolean.FALSE);
        FakeFlagManager.targetFlag = biasingFlag;
        biasingFlag.recompute();
        assertEquals(Boolean.FALSE, biasingFlag.resolved);
        assertFalse(RamblerEnhancementsSettings.readUseDictionaryWords(context));

        // 1. User toggles Gboard's native "Remember corrected words" ON -> adopts & persists true
        //    in a single recompute (no listener re-entry double-recompute).
        int beforeNativeOn = biasingFlag.recomputeCount;
        biasingFlag.setNativeOverride(Boolean.TRUE);
        assertEquals(beforeNativeOn + 1, biasingFlag.recomputeCount);
        assertEquals(Boolean.TRUE, biasingFlag.resolved);
        assertTrue(RamblerEnhancementsSettings.readUseDictionaryWords(context));

        // 2. User toggles Gboard's native "Remember corrected words" OFF -> adopts & persists false
        //    in a single recompute (no listener re-entry double-recompute).
        int beforeNativeOff = biasingFlag.recomputeCount;
        biasingFlag.setNativeOverride(Boolean.FALSE);
        assertEquals(beforeNativeOff + 1, biasingFlag.recomputeCount);
        assertEquals(Boolean.FALSE, biasingFlag.resolved);
        assertFalse(RamblerEnhancementsSettings.readUseDictionaryWords(context));

        // 3. Open Rambler Enhancements from a preference screen hosting a live sibling
        //    OverrideFlagPreference -> flipping "Use dictionary words" immediately updates the
        //    live switch UI so pressing Back shows the synced state without reopening the screen.
        FakePreferenceGroup rootScreen = new FakePreferenceGroup(null);
        FakePreferenceGroup nativeCategory = new FakePreferenceGroup(rootScreen);
        FakePreferenceGroup ramblerCategory = new FakePreferenceGroup(rootScreen);
        rootScreen.children.add(nativeCategory);
        rootScreen.children.add(ramblerCategory);
        FakeOverrideFlagPreference liveNativeSwitch =
                new FakeOverrideFlagPreference(nativeCategory, "enable_user_contact_biasing=false", false);
        nativeCategory.children.add(liveNativeSwitch);
        FakeChildPreference clickedRamblerEntry = new FakeChildPreference(ramblerCategory);
        ramblerCategory.children.add(clickedRamblerEntry);
        RamblerPreferenceLauncher.captureSiblingBiasingSwitch(clickedRamblerEntry);

        assertTrue(RamblerEnhancementsSettings.writeUseDictionaryWords(context, true));
        assertTrue(liveNativeSwitch.checked);
        assertEquals(1, liveNativeSwitch.uiUpdateCount);
        assertEquals(Boolean.TRUE, biasingFlag.layers[FakeFlagLayer.OVERRIDE.slot]);
        assertEquals(Boolean.TRUE, biasingFlag.resolved);
        assertTrue(RamblerEnhancementsSettings.readUseDictionaryWords(context));

        // 4. User returns to Gboard's native switch and flips it OFF again -> still syncs back OFF
        //    with zero nested recompute.
        int beforeSecondOff = biasingFlag.recomputeCount;
        biasingFlag.setNativeOverride(Boolean.FALSE);
        assertEquals(beforeSecondOff + 1, biasingFlag.recomputeCount);
        assertEquals(Boolean.FALSE, biasingFlag.resolved);
        assertFalse(RamblerEnhancementsSettings.readUseDictionaryWords(context));
    }

    @Test
    public void smartCursorAndUndoTranscriptToggleFlagsDefaultOnAndRefreshLive() throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.preferencesOrNull(app).edit().clear().commit();
        RamblerEnhancementsSettings.defaultPreferencesOrNull(app).edit().clear().commit();
        RamblerFlagRuntime.seedApplicationContext(app);
        RamblerDynamicConfig.FLAG_NAME_FIELD = "flagName";
        RamblerDynamicConfig.FLAG_RECOMPUTE_METHOD = "recompute";
        RamblerDynamicConfig.FLAG_NOTIFY_METHOD = "notifyListeners";

        assertTrue(RamblerEnhancementsSettings.isLiveToggleKey(
                RamblerEnhancementsSettings.PREF_KEY_PRESERVE_TRANSCRIPT_ON_UNDO));
        assertEquals(
                RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG,
                RamblerFlagRuntime.PRESERVE_REWRITTEN_TEXT_ON_REVERT_FLAG);

        FakeOkiFlag smartCursorFlag = new FakeOkiFlag(
                RamblerFlagRuntime.POSITION_CURSOR_AFTER_LAST_DIFF_FLAG, Boolean.FALSE);
        FakeOkiFlag preserveUndoFlag = new FakeOkiFlag(
                RamblerFlagRuntime.PRESERVE_REWRITTEN_TEXT_ON_REVERT_FLAG, Boolean.FALSE);

        // With features disabled, both flags pass through untouched.
        assertEquals(Boolean.FALSE, RamblerFlagRuntime.applyResolvedFlag(smartCursorFlag, Boolean.FALSE));
        assertEquals(Boolean.FALSE, RamblerFlagRuntime.applyResolvedFlag(preserveUndoFlag, Boolean.FALSE));

        // Recommended UX defaults: both ON when Cursor-Aware Editing is enabled.
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = true;
        assertTrue(RamblerEnhancementsSettings.readSmartCursorAfterEditEnabled(app));
        assertTrue(RamblerEnhancementsSettings.readPreserveTranscriptOnUndoEnabled(app));
        assertTrue(smartCursorFlag.recompute());
        assertEquals(Boolean.TRUE, smartCursorFlag.resolved);
        assertTrue(preserveUndoFlag.recompute());
        assertEquals(Boolean.TRUE, preserveUndoFlag.resolved);

        // Live toggles update cached Gboard flag instances immediately and keep hidden flag mirror synced.
        assertTrue(RamblerEnhancementsSettings.writeSmartCursorAfterEditEnabled(app, false));
        assertEquals(Boolean.FALSE, smartCursorFlag.resolved);
        assertEquals(1, smartCursorFlag.notifyCount);
        assertTrue(RamblerEnhancementsSettings.writePreserveTranscriptOnUndoEnabled(app, false));
        assertEquals(Boolean.FALSE, preserveUndoFlag.resolved);
        assertEquals(1, preserveUndoFlag.notifyCount);
        assertFalse(RamblerHiddenFlagOverrideRuntime.isEnabled(
                app, RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG, true));

        // Backup export & import round-trips preserveTranscriptOnUndo cleanly in both behavior & hiddenFlags.
        String backupJson = RamblerBackupManager.exportJson(app);
        org.json.JSONObject root = new org.json.JSONObject(backupJson);
        assertFalse(root.getJSONObject("behavior").getBoolean("preserveTranscriptOnUndo"));
        assertFalse(root.getJSONObject("hiddenFlags").getBoolean(
                RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG));

        assertTrue(RamblerEnhancementsSettings.writeSmartCursorAfterEditEnabled(app, true));
        assertEquals(Boolean.TRUE, smartCursorFlag.resolved);
        assertTrue(RamblerEnhancementsSettings.writePreserveTranscriptOnUndoEnabled(app, true));
        assertEquals(Boolean.TRUE, preserveUndoFlag.resolved);
        assertTrue(RamblerHiddenFlagOverrideRuntime.isEnabled(
                app, RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG, false));

        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, backupJson);
        assertTrue(res.message, res.success);
        assertFalse(RamblerEnhancementsSettings.readPreserveTranscriptOnUndoEnabled(app));
        assertFalse(RamblerHiddenFlagOverrideRuntime.isEnabled(
                app, RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG, true));
        assertEquals(Boolean.FALSE, preserveUndoFlag.resolved);

        // Upstream-style backup with only behavior.preserveTranscriptOnUndo (no hiddenFlags) restores cleanly.
        String upstreamOnlyBackup =
                "{\"schemaVersion\":1,\"behavior\":{\"preserveTranscriptOnUndo\":true}}";
        RamblerBackupManager.ImportResult upRes =
                RamblerBackupManager.importJson(app, upstreamOnlyBackup);
        assertTrue(upRes.message, upRes.success);
        assertTrue(RamblerEnhancementsSettings.readPreserveTranscriptOnUndoEnabled(app));
        assertTrue(RamblerHiddenFlagOverrideRuntime.isEnabled(
                app, RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG, false));
        assertEquals(Boolean.TRUE, preserveUndoFlag.resolved);

        // Legacy v40.4.0 backup with only hiddenFlags.rambler_preserve_rewritten_text_on_revert restores cleanly.
        String legacyHiddenOnlyBackup =
                "{\"schemaVersion\":1,\"hiddenFlags\":{\"rambler_preserve_rewritten_text_on_revert\":false}}";
        RamblerBackupManager.ImportResult legRes =
                RamblerBackupManager.importJson(app, legacyHiddenOnlyBackup);
        assertTrue(legRes.message, legRes.success);
        assertFalse(RamblerEnhancementsSettings.readPreserveTranscriptOnUndoEnabled(app));
        assertEquals(Boolean.FALSE, preserveUndoFlag.resolved);

        // Restore ON and verify Keep transcript on undo also works when only Productivity Tools or Hidden Flags is selected.
        assertTrue(RamblerEnhancementsSettings.writePreserveTranscriptOnUndoEnabled(app, true));
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = false;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        assertEquals(Boolean.FALSE, RamblerFlagRuntime.applyResolvedFlag(smartCursorFlag, Boolean.FALSE));
        assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyResolvedFlag(preserveUndoFlag, Boolean.FALSE));

        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = false;
        RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS = true;
        assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyResolvedFlag(preserveUndoFlag, Boolean.FALSE));
    }

    @SuppressWarnings("unused")
    public enum FakeFlagLayer {
        DEFAULT(0),
        PHENOTYPE(1),
        OVERRIDE(4);

        public final int slot;

        FakeFlagLayer(int slot) {
            this.slot = slot;
        }
    }

    @SuppressWarnings("unused")
    public static final class FakeFlagEditor {
        public void setBool(String flagName, boolean value) {
            if (FakeFlagManager.targetFlag != null
                    && flagName.equals(FakeFlagManager.targetFlag.flagName)) {
                FakeFlagManager.targetFlag.setNativeOverride(Boolean.valueOf(value));
            }
        }
    }

    @SuppressWarnings("unused")
    public static final class FakeFlagManager {
        static FakeLayeredOkiFlag targetFlag;

        static void reset() {
            targetFlag = null;
        }

        public static FakeFlagEditor editor(FakeFlagLayer layer) {
            return new FakeFlagEditor();
        }
    }

    @SuppressWarnings("unused")
    private static final class FakePreferenceGroup {
        final FakePreferenceGroup parent;
        final java.util.List<Object> children = new java.util.ArrayList<Object>();

        FakePreferenceGroup(FakePreferenceGroup parent) {
            this.parent = parent;
        }
    }

    @SuppressWarnings("unused")
    private static final class FakeChildPreference {
        final FakePreferenceGroup parent;

        FakeChildPreference(FakePreferenceGroup parent) {
            this.parent = parent;
        }
    }

    @SuppressWarnings("unused")
    private static final class FakeOverrideFlagPreference {
        final FakePreferenceGroup parent;
        final String key;
        boolean checked;
        int uiUpdateCount;

        FakeOverrideFlagPreference(FakePreferenceGroup parent, String key, boolean initial) {
            this.parent = parent;
            this.key = key;
            this.checked = initial;
        }

        public void k(boolean z) {
            this.checked = z;
            this.uiUpdateCount++;
            if (FakeFlagManager.targetFlag != null) {
                FakeFlagManager.targetFlag.setNativeOverride(Boolean.valueOf(z));
            }
        }
    }

    @SuppressWarnings("unused")
    private static final class FakeLayeredOkiFlag {
        private static final FakeFlagLayer[] LAYERS = FakeFlagLayer.values();
        final String flagName;
        final Object[] layers = new Object[7];
        boolean[] ignored;
        Object resolved;
        int notifyCount;
        int recomputeCount;

        FakeLayeredOkiFlag(String flagName, Object defaultValue) {
            this.flagName = flagName;
            this.layers[FakeFlagLayer.DEFAULT.slot] = defaultValue;
            this.resolved = defaultValue;
        }

        void setNativeOverride(Boolean value) {
            this.layers[FakeFlagLayer.OVERRIDE.slot] = value;
            if (recompute()) {
                notifyListeners();
            }
        }

        boolean recompute() {
            recomputeCount++;
            Object raw = layers[FakeFlagLayer.OVERRIDE.slot] != null
                    ? layers[FakeFlagLayer.OVERRIDE.slot]
                    : layers[FakeFlagLayer.DEFAULT.slot];
            Object next = RamblerFlagRuntime.applyResolvedFlag(this, raw);
            boolean changed = resolved == null ? next != null : !resolved.equals(next);
            resolved = next;
            return changed;
        }

        void notifyListeners() {
            notifyCount++;
        }
    }

    private static final class DirectBootSimulatedContext extends android.content.ContextWrapper {
        boolean locked;
        private final android.content.ContextWrapper deContext;

        DirectBootSimulatedContext(Context base) {
            super(base);
            this.deContext = new android.content.ContextWrapper(base) {
                @Override
                public Context getApplicationContext() {
                    return this;
                }

                @Override
                public SharedPreferences getSharedPreferences(String name, int mode) {
                    return super.getSharedPreferences("de_sim_" + name, mode);
                }
            };
        }

        @Override
        public Context getApplicationContext() {
            return this;
        }

        @Override
        public SharedPreferences getSharedPreferences(String name, int mode) {
            if (locked) {
                throw new IllegalStateException("Simulated Direct Boot: CE storage locked");
            }
            return super.getSharedPreferences("ce_sim_" + name, mode);
        }

        @Override
        public Context createDeviceProtectedStorageContext() {
            return deContext;
        }
    }

    @SuppressWarnings("unused")
    public interface FakeGboardPrefListenerWithUnreg {
        void onPrefChanged(FakeGboardPrefsWithUnregister prefs, String key);
    }

    @SuppressWarnings("unused")
    public static final class FakeGboardPrefsWithUnregister {
        static FakeGboardPrefsWithUnregister instance;
        static SharedPreferences backing;
        final java.util.function.Supplier<SharedPreferences> e = () -> backing;
        int unregisterCalls;
        int registerCalls;
        private final java.util.Map<String, java.util.List<FakeGboardPrefListenerWithUnreg>> listeners =
                new java.util.HashMap<String, java.util.List<FakeGboardPrefListenerWithUnreg>>();

        static void reset(Context context) {
            backing = context.getSharedPreferences("fake_gboard_unreg_prefs", Context.MODE_PRIVATE);
            backing.edit().clear().commit();
            instance = new FakeGboardPrefsWithUnregister();
        }

        public static FakeGboardPrefsWithUnregister getInstance(Context context) {
            return instance;
        }

        // Deliberately named to sort alphabetically BEFORE registerListener.
        public void aUnregisterListener(FakeGboardPrefListenerWithUnreg listener, String key) {
            unregisterCalls++;
        }

        public void registerListener(FakeGboardPrefListenerWithUnreg listener, String key) {
            registerCalls++;
            listeners.computeIfAbsent(key, k -> new java.util.ArrayList<FakeGboardPrefListenerWithUnreg>())
                    .add(listener);
        }

        public void putBoolean(String key, boolean value) {
            backing.edit().putBoolean(key, value).commit();
            java.util.List<FakeGboardPrefListenerWithUnreg> list = listeners.get(key);
            if (list != null) {
                for (FakeGboardPrefListenerWithUnreg l : list) {
                    l.onPrefChanged(this, key);
                }
            }
        }
    }

    @SuppressWarnings("unused")
    public interface FakeObfuscatedPrefListener {
        void a(FakeAmbiguousObfuscatedPrefs prefs, String key);
    }

    @SuppressWarnings("unused")
    public static final class FakeAmbiguousObfuscatedPrefs {
        static FakeAmbiguousObfuscatedPrefs instance;
        static SharedPreferences backing;
        final java.util.function.Supplier<SharedPreferences> e = () -> backing;
        int aCalls;
        int bCalls;

        static void reset(Context context) {
            backing = context.getSharedPreferences("fake_obf_prefs", Context.MODE_PRIVATE);
            backing.edit().clear().commit();
            instance = new FakeAmbiguousObfuscatedPrefs();
        }

        public static FakeAmbiguousObfuscatedPrefs getInstance(Context context) {
            return instance;
        }

        public void a(FakeObfuscatedPrefListener listener, String key) {
            aCalls++;
        }

        public void b(FakeObfuscatedPrefListener listener, String key) {
            bCalls++;
        }
    }

    @SuppressWarnings("unused")
    private static final class FakePreference {
        final Context j;
        final android.content.Intent s;

        FakePreference(Context j, android.content.Intent s) {
            this.j = j;
            this.s = s;
        }
    }

    @SuppressWarnings("unused")
    private static final class FakeOkiFlag {
        final String flagName;
        final Object rawValue;
        Object resolved;
        int notifyCount;

        FakeOkiFlag(String flagName, Object rawValue) {
            this.flagName = flagName;
            this.rawValue = rawValue;
            this.resolved = rawValue;
        }

        boolean recompute() {
            Object next = RamblerFlagRuntime.applyResolvedFlag(this, rawValue);
            boolean changed = resolved == null ? next != null : !resolved.equals(next);
            resolved = next;
            return changed;
        }

        void notifyListeners() {
            notifyCount++;
        }
    }

    private static final class RecordingCanvas extends Canvas {
        int circleCount;
        int clipCount;
        int greenDominantDots;

        @Override
        public boolean clipPath(android.graphics.Path path) {
            clipCount++;
            return true;
        }

        @Override
        public void drawCircle(float cx, float cy, float radius, android.graphics.Paint paint) {
            if (paint == null || radius <= 0.0f) {
                return;
            }
            int color = paint.getColor();
            if (Color.alpha(color) > 0) {
                circleCount++;
                int r = Color.red(color);
                int g = Color.green(color);
                int b = Color.blue(color);
                if (g > r && g > b) {
                    greenDominantDots++;
                }
            }
        }
    }

    @SuppressWarnings("unused")
    private static final class RenamedRamblerDrawable extends Drawable {
        public final RenamedShaderState renamedShader = new RenamedShaderState();
        public float renamedRadius = 32.0f;

        @Override
        public void draw(Canvas canvas) {
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    @SuppressWarnings("unused")
    private static final class RenamedShaderState {
        public boolean renamedProc = false;
        public boolean renamedCollapse = false;
        public boolean renamedFade = false;
        public float renamedAlpha = 1.0f;
    }
}
