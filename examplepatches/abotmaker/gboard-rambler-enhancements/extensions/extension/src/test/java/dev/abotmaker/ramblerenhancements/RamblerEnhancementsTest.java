package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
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
import android.media.AudioManager;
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
import java.util.Locale;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerEnhancementsTest {
    @After
    public void tearDown() {
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = false;
        RamblerWaveformRuntime.clearForTesting();
        RamblerFlagRuntime.clearForTesting();
        RamblerPreferenceLauncher.clearForTesting();
        RamblerPatchesHostBridge.clearForTesting();
        RamblerCustomInstructionRules.clearForTesting();
        RamblerTextPipeline.clearForTesting();
        RamblerDictationStats.clearForTesting();
        RamblerDictationSounds.clearForTesting();
        RamblerLearnedFixesTracker.clearForTesting();
        RamblerMuseStatsBridge.setBackendForTesting(null);
        setAllFeatureFlagsForUiTest(false);
        RamblerWaveformPreviewView.disableAutoTickForTesting = false;
        RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD = "b";
        RamblerDynamicConfig.AGENTIC_EDITOR_INFO_FIELD = "h";
        RamblerDynamicConfig.PCN_GET_EDITOR_INFO_METHOD = "k";
        RamblerDynamicConfig.PCN_PERFORM_ACTION_METHOD = "y";
        RamblerDynamicConfig.PCN_SURROUNDING_TEXT_METHOD = "l";
        RamblerDynamicConfig.PDX_BEFORE_CURSOR_METHOD = "n";
        RamblerDynamicConfig.PDX_AFTER_CURSOR_METHOD = "m";
        RamblerDynamicConfig.FEATURE_WAVEFORM = false;
        RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS = false;
        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = false;
        RamblerDynamicConfig.FEATURE_CONTACT_NAMES = false;
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = false;
        RamblerDynamicConfig.FEATURE_APP_CONTEXT = false;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = false;
        RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON = false;
        RamblerDynamicConfig.FLAG_NAME_FIELD = "a";
        RamblerDynamicConfig.FLAG_RECOMPUTE_METHOD = "x";
        RamblerDynamicConfig.FLAG_NOTIFY_METHOD = "t";
        RamblerDynamicConfig.FLAG_MANAGER_CLASS = "okf";
        RamblerDynamicConfig.FLAG_EDITOR_FACTORY_METHOD = "g";
        RamblerDynamicConfig.FLAG_LAYER_ENUM_CLASS = "olk";
        RamblerDynamicConfig.FLAG_EDITOR_SET_BOOL_METHOD = "e";
        RamblerDynamicConfig.MUSE_STATS_EXTRA_DELETE_FIELDS = "";
        RamblerDynamicConfig.DRAWABLE_SHADER_FIELD = "e";
        RamblerDynamicConfig.DRAWABLE_CORNER_RADIUS_FIELD = "h";
        RamblerDynamicConfig.SHADER_PROCESSING_FIELD = "l";
        RamblerDynamicConfig.SHADER_COLLAPSING_FIELD = "i";
        RamblerDynamicConfig.SHADER_EXIT_FADE_FIELD = "j";
        RamblerDynamicConfig.SHADER_GLOBAL_ALPHA_FIELD = "o";
        RamblerDynamicConfig.PREF_KEY_FIELD = "r";
        RamblerDynamicConfig.PREF_SET_VISIBLE_METHOD = "W";
    }

    @Test
    public void dictationHapticsFollowListeningCallbacksAndTouchFeedbackSetting() {
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        Application app = RuntimeEnvironment.getApplication();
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
        // using USAGE_ALARM so Android doesn't silently mute it.
        ShadowVibrator.reset();
        vibrator.setHasVibrator(true);
        Settings.System.putInt(app.getContentResolver(), Settings.System.HAPTIC_FEEDBACK_ENABLED, 0);
        RamblerDictationStats.onVoiceStart();
        assertTrue(vibrator.isVibrating());
        VibrationAttributes fallbackAttributes =
                (VibrationAttributes) vibrator.getVibrationAttributesFromLastVibration();
        assertEquals(VibrationAttributes.USAGE_ALARM, fallbackAttributes.getUsage());

        // Missing VIBRATE permission must fail silently without vibrating.
        ShadowVibrator.reset();
        vibrator.setHasVibrator(true);
        Settings.System.putInt(app.getContentResolver(), Settings.System.HAPTIC_FEEDBACK_ENABLED, 1);
        Shadows.shadowOf(app).denyPermissions(Manifest.permission.VIBRATE);
        RamblerDictationStats.onVoiceStart();
        assertFalse(vibrator.isVibrating());
    }

    @Test
    public void dictationSoundsSynthesizeCleanPcmAcrossAllStylesAndCues() {
        String[] styles = {
                RamblerEnhancementsSettings.SOUND_STYLE_SOFT,
                RamblerEnhancementsSettings.SOUND_STYLE_CLICK,
                RamblerEnhancementsSettings.SOUND_STYLE_WOOD,
                RamblerEnhancementsSettings.SOUND_STYLE_THOCK,
                RamblerEnhancementsSettings.SOUND_STYLE_CLASSIC
        };
        for (String style : styles) {
            for (RamblerDictationSounds.Cue cue : RamblerDictationSounds.Cue.values()) {
                short[] pcm = RamblerDictationSounds.synthesizePcm(style, cue);
                assertTrue("Missing PCM for " + style + "/" + cue, pcm != null && pcm.length > 400);
                assertTrue("PCM unexpectedly long for " + style + "/" + cue,
                        pcm.length < RamblerDictationSounds.SAMPLE_RATE_HZ / 4);
                int maxAbs = 0;
                for (short sample : pcm) {
                    int abs = Math.abs((int) sample);
                    if (abs > maxAbs) {
                        maxAbs = abs;
                    }
                }
                assertTrue("Silent PCM for " + style + "/" + cue, maxAbs > 4000);
                assertTrue("Clipped PCM for " + style + "/" + cue, maxAbs <= 32767);
            }
        }
    }

    @Test
    public void smaliHookedClassesAndEntrypointsArePublic() throws Exception {
        // Gboard's obfuscated classes live in the default package, so every class invoked directly
        // from injected Smali bytecode MUST be public (otherwise ART throws IllegalAccessError).
        Class<?>[] hookedClasses = {
                RamblerDynamicConfig.class,
                RamblerFlagRuntime.class,
                RamblerContactsRuntime.class,
                RamblerWaveformRuntime.class,
                RamblerPreferenceLauncher.class,
                RamblerCustomInstructionRules.class,
                RamblerTextPipeline.class,
                RamblerDictationStats.class,
                RamblerDictationSounds.class,
                RamblerToolbarAccessPoint.class,
                RamblerSpacebarTrigger.class,
                RamblerLearnedFixesTracker.class,
                RamblerPatchesHostBridge.class,
                RamblerWidgetThemeHelper.class,
                RamblerEnhancementsActivity.class
        };
        for (Class<?> cls : hookedClasses) {
            assertTrue(
                    "Smali-hooked class must be public: " + cls.getName(),
                    java.lang.reflect.Modifier.isPublic(cls.getModifiers()));
        }
        java.lang.reflect.Method[] staticEntrypoints = {
                RamblerDictationSounds.class.getMethod("shouldSuppressStockVoiceSound"),
                RamblerPatchesHostBridge.class.getMethod("install", Application.class),
                RamblerPreferenceLauncher.class.getMethod(
                        "syncVoiceSettingsVisibilityFromSelector", boolean.class, Object.class),
                RamblerPreferenceLauncher.class.getMethod(
                        "syncVoiceSettingsVisibilityFromFragment", Object.class),
                RamblerFlagRuntime.class.getMethod("overrideRamblerAlToolbar", boolean.class),
                RamblerFlagRuntime.class.getMethod("overrideRamblerToolbarAtCursor", boolean.class),
                RamblerWidgetThemeHelper.class.getMethod(
                        "ensureCollapsedWidgetTheme", android.view.View.class)
        };
        for (java.lang.reflect.Method method : staticEntrypoints) {
            assertTrue(java.lang.reflect.Modifier.isPublic(method.getModifiers()));
            assertTrue(java.lang.reflect.Modifier.isStatic(method.getModifiers()));
        }
    }

    @Test
    public void dictationSoundsRespectRingerModeHeadphonesAndFullLifecycle() {
        Application app = RuntimeEnvironment.getApplication();
        RamblerFlagRuntime.seedApplicationContext(app);
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;

        final java.util.List<String> played = new java.util.ArrayList<String>();
        RamblerDictationSounds.setPlayerOverrideForTesting(
                (style, cue, gain, pcm) -> played.add(style + ":" + cue.name()));

        // Disabled by default -> silent and stock voice sound is NOT suppressed.
        assertFalse(RamblerEnhancementsSettings.readDictationSoundsEnabled(app));
        assertFalse(RamblerDictationSounds.shouldSuppressStockVoiceSound());
        RamblerDictationSounds.setRingerModeOverrideForTesting(AudioManager.RINGER_MODE_NORMAL);
        RamblerDictationSounds.setHeadphonesOverrideForTesting(false);
        RamblerDictationStats.onVoiceStart();
        assertTrue(played.isEmpty());

        // Enable Sounds with Wood style & Subtle volume -> suppresses Gboard's stock mic chime.
        assertTrue(RamblerEnhancementsSettings.writeDictationSoundsEnabled(app, true));
        assertTrue(RamblerDictationSounds.shouldSuppressStockVoiceSound());
        assertTrue(RamblerEnhancementsSettings.writeDictationSoundsStyle(
                app, RamblerEnhancementsSettings.SOUND_STYLE_WOOD));
        assertTrue(RamblerEnhancementsSettings.writeDictationSoundsVolume(
                app, RamblerEnhancementsSettings.SOUND_VOLUME_SUBTLE));

        // Silent ringer mutes cues even with headphones.
        RamblerDictationSounds.setRingerModeOverrideForTesting(AudioManager.RINGER_MODE_SILENT);
        RamblerDictationSounds.setHeadphonesOverrideForTesting(true);
        assertFalse(RamblerDictationSounds.shouldPlayLiveCue(app));

        // Vibrate ringer mutes phone speaker, but allows connected earbuds.
        RamblerDictationSounds.setRingerModeOverrideForTesting(AudioManager.RINGER_MODE_VIBRATE);
        RamblerDictationSounds.setHeadphonesOverrideForTesting(false);
        assertFalse(RamblerDictationSounds.shouldPlayLiveCue(app));
        RamblerDictationSounds.setHeadphonesOverrideForTesting(true);
        assertTrue(RamblerDictationSounds.shouldPlayLiveCue(app));

        // Headphones-only toggle gates normal ringer on phone speaker.
        RamblerDictationSounds.setRingerModeOverrideForTesting(AudioManager.RINGER_MODE_NORMAL);
        assertTrue(RamblerEnhancementsSettings.writeDictationSoundsHeadphonesOnly(app, true));
        RamblerDictationSounds.setHeadphonesOverrideForTesting(false);
        assertFalse(RamblerDictationSounds.shouldPlayLiveCue(app));
        RamblerDictationSounds.setHeadphonesOverrideForTesting(true);
        assertTrue(RamblerDictationSounds.shouldPlayLiveCue(app));

        // Controlled clock + delayed scheduler for lifecycle verification.
        final long[] elapsed = {1000L};
        final long[] wall = {100_000L};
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
        final Runnable[] pendingNoText = {null};
        RamblerDictationStats.setDelayedSchedulerForTesting(
                new RamblerDictationStats.DelayedScheduler() {
                    @Override
                    public void schedule(Runnable action, long delayMs) {
                        pendingNoText[0] = action;
                    }

                    @Override
                    public void cancelAll() {
                        pendingNoText[0] = null;
                    }
                });

        // 1. Normal commit fires Start -> Done ONLY (no sound on stop), even when Stats is OFF.
        RamblerEnhancementsSettings.writeStatsEnabled(app, false);
        played.clear();
        RamblerDictationStats.onVoiceStart();
        elapsed[0] += 900L;
        RamblerDictationStats.onListeningStop();
        elapsed[0] += 400L;
        wall[0] += 1300L;
        RamblerDictationStats.onDictationCommitted(app, "Hello world");
        RamblerDictationStats.onVoiceStop();
        assertNull("Committed session must not arm No-Text fallback", pendingNoText[0]);
        assertEquals(Arrays.asList("wood:START", "wood:DONE"), played);

        // 2. Emoji-only commit still fires Done (text WAS inserted).
        played.clear();
        elapsed[0] += 1000L;
        wall[0] += 2000L;
        RamblerDictationStats.onVoiceStart();
        elapsed[0] += 500L;
        RamblerDictationStats.onListeningStop();
        elapsed[0] += 300L;
        RamblerDictationStats.onDictationCommitted(app, "\uD83D\uDC4D");
        assertEquals(Arrays.asList("wood:START", "wood:DONE"), played);

        // 3. Manual Cancel (abortVoiceSession) stays silent after Start.
        played.clear();
        elapsed[0] += 1000L;
        RamblerDictationStats.onVoiceStart();
        elapsed[0] += 400L;
        RamblerDictationStats.onVoiceAbort();
        RamblerDictationStats.onListeningStop();
        RamblerDictationStats.onVoiceStop();
        assertNull(pendingNoText[0]);
        assertEquals(Collections.singletonList("wood:START"), played);

        // 4. Silent Auto-Retry stays quiet during retry, then fires Done when retry commits.
        played.clear();
        elapsed[0] += 1000L;
        wall[0] += 2000L;
        RamblerDictationStats.onVoiceStart();
        elapsed[0] += 600L;
        RamblerDictationStats.onListeningStop();
        elapsed[0] += 300L;
        RamblerDictationStats.onVoiceErrorBegin();
        RamblerDictationStats.onVoiceErrorPendingRetry();
        RamblerDictationStats.onVoiceErrorFinished();
        RamblerDictationStats.onVoiceStop();
        assertNull("Pending auto-retry must suppress No-Text fallback", pendingNoText[0]);
        assertEquals(Collections.singletonList("wood:START"), played);
        elapsed[0] += 500L;
        RamblerDictationStats.onDictationCommitted(app, "Recovered text");
        assertEquals(Arrays.asList("wood:START", "wood:DONE"), played);

        // 5. Real error / empty / silent stop stay silent (no Done sound when no text inserted).
        played.clear();
        elapsed[0] += 1000L;
        RamblerDictationStats.onVoiceStart();
        elapsed[0] += 500L;
        RamblerDictationStats.onListeningStop();
        elapsed[0] += 400L;
        RamblerDictationStats.onVoiceErrorBegin();
        RamblerDictationStats.onVoiceErrorFinished();
        assertEquals(Collections.singletonList("wood:START"), played);

        played.clear();
        elapsed[0] += 1000L;
        RamblerDictationStats.onVoiceStart();
        elapsed[0] += 500L;
        RamblerDictationStats.onListeningStop();
        elapsed[0] += 400L;
        RamblerDictationStats.onDictationCommitted(app, "   ");
        RamblerDictationStats.onVoiceStop();
        assertTrue("Empty session still arms No-Text haptic fallback", pendingNoText[0] != null);
        pendingNoText[0].run();
        assertEquals(Collections.singletonList("wood:START"), played);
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

    @Test
    public void commitWaveformAnimationUsesChosenColorAndResetsCleanly() {
        // 1. Verify HexDotScopeSimulation commit sweep preserves chosen color (e.g. Coral #FF614F)
        //    with zero foreign green tint, produces upward lift + bloom, and honors reduceMotion.
        HexDotScopeSimulation sim = new HexDotScopeSimulation();
        sim.configureForBounds(600, 120, 2.0f, 3.0f);
        for (int i = 0; i < 30; i++) {
            sim.advance(1.0f / 60.0f, HexDotScopeSimulation.Stage.PROCESSING, true, -80.0f, false);
        }
        HexDotScopeRenderer renderer = new HexDotScopeRenderer();
        android.graphics.Rect bounds = new android.graphics.Rect(0, 0, 600, 120);
        RamblerWaveformSettings.SettingsSnapshot coralSnapshot =
                new RamblerWaveformSettings.SettingsSnapshot(
                        RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
                        RamblerWaveformSettings.PROCESSING_FLOW,
                        "#FF614F",
                        "#FF614F",
                        RamblerWaveformSettings.GLOW_LOOK_STRIP,
                        3.0f,
                        1.2f,
                        1.0f);

        RecordingCanvas preCommitCanvas = new RecordingCanvas();
        renderer.draw(preCommitCanvas, bounds, 2.0f, 16.0f, 24.0f, 24.0f, 20.0f,
                true, Color.parseColor("#4285F4"), coralSnapshot, sim, 1.0f);

        sim.triggerCommitPulse();
        for (int i = 0; i < 5; i++) {
            sim.advance(1.0f / 60.0f, HexDotScopeSimulation.Stage.DONE, true, -80.0f, false);
        }
        assertTrue(sim.isCommitPulseActive());
        assertTrue("Expected positive commit bloom mid-sweep", sim.getCommitBloom() > 0.5f);
        assertTrue("Expected upward commit lift mid-sweep", sim.getCommitLiftDp() < -2.0f);

        RecordingCanvas commitCanvas = new RecordingCanvas();
        renderer.draw(commitCanvas, bounds, 2.0f, 16.0f, 24.0f, 24.0f, 20.0f,
                true, Color.parseColor("#4285F4"), coralSnapshot, sim, 1.0f);
        assertTrue("Commit animation should render dots", commitCanvas.circleCount > 40);
        assertTrue("Commit animation should keep chosen coral hue", commitCanvas.redDominantDots > 40);
        assertEquals("Commit animation must not inject foreign green tint",
                0, commitCanvas.greenDominantDots);
        assertTrue("Commit animation should lift average dot Y upward",
                commitCanvas.averageY() < preCommitCanvas.averageY() - 2.0f);

        // Verify reduceMotion disables vertical lift while keeping commit bloom.
        sim.advance(1.0f / 60.0f, HexDotScopeSimulation.Stage.DONE, true, -80.0f, true);
        assertEquals(0.0f, sim.getCommitLiftDp(), 1e-4f);

        // 2. Verify RamblerWaveformRuntime arms commit via Productivity Tools hook and resets on
        //    onVoiceStart / onVoiceAbort.
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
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
        RamblerWaveformRuntime.setSnapshotOverrideForTesting(coralSnapshot);
        Canvas drawCanvas = new Canvas(Bitmap.createBitmap(1080, 144, Bitmap.Config.ARGB_8888));

        drawable.renamedShader.renamedProc = true;
        assertTrue(RamblerWaveformRuntime.maybeDraw(drawable, drawCanvas));
        assertFalse(RamblerWaveformRuntime.isCommitActiveForTesting(drawable));

        RamblerWaveformRuntime.onDictationCommitted();
        drawable.renamedShader.renamedFade = true;
        drawable.renamedShader.renamedAlpha = 0.7f;
        assertTrue(RamblerWaveformRuntime.maybeDraw(drawable, drawCanvas));
        assertTrue(RamblerWaveformRuntime.isCommitActiveForTesting(drawable));

        RamblerWaveformRuntime.onVoiceStart();
        drawable.renamedShader.renamedProc = false;
        drawable.renamedShader.renamedFade = false;
        drawable.renamedShader.renamedAlpha = 1.0f;
        assertTrue(RamblerWaveformRuntime.maybeDraw(drawable, drawCanvas));
        assertFalse(RamblerWaveformRuntime.isCommitActiveForTesting(drawable));

        // 3. Verify standalone Waveform mode (without Productivity Tools) triggers commit on
        //    processing -> exitFade, but NOT on listening cancel (collapsing without processing).
        RamblerWaveformRuntime.clearForTesting();
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = false;
        RamblerWaveformRuntime.setSnapshotOverrideForTesting(coralSnapshot);
        RenamedRamblerDrawable standalone = new RenamedRamblerDrawable();
        standalone.setBounds(0, 0, 1080, 144);
        RamblerWaveformRuntime.onAttach(header, standalone);

        // Cancel from listening: collapsing=true, processing=false -> must NOT trigger commit.
        assertTrue(RamblerWaveformRuntime.maybeDraw(standalone, drawCanvas));
        standalone.renamedShader.renamedCollapse = true;
        assertTrue(RamblerWaveformRuntime.maybeDraw(standalone, drawCanvas));
        assertFalse(RamblerWaveformRuntime.isCommitActiveForTesting(standalone));

        // Commit from processing: processing=true -> exitFade=true -> MUST trigger commit.
        standalone.renamedShader.renamedCollapse = false;
        standalone.renamedShader.renamedProc = true;
        assertTrue(RamblerWaveformRuntime.maybeDraw(standalone, drawCanvas));
        assertFalse(RamblerWaveformRuntime.isCommitActiveForTesting(standalone));
        standalone.renamedShader.renamedFade = true;
        standalone.renamedShader.renamedAlpha = 0.8f;
        assertTrue(RamblerWaveformRuntime.maybeDraw(standalone, drawCanvas));
        assertTrue(RamblerWaveformRuntime.isCommitActiveForTesting(standalone));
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
        // Field 1 (0x0A, len=3, "Hex") + Field 4 (0x22, len=10, "USER_ADDED")
        assertEquals(17, encoded.length);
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
    public void contactAutoSyncPersistsOffAcrossResetAndBackupRoundTrip() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        prefs.edit().clear().commit();

        // Off by default so curated manual dictionaries are never crowded out on startup/update.
        assertFalse(RamblerEnhancementsSettings.readAutoSyncContactsEnabled(context));

        // Auto-sync refuses to run when disabled.
        RamblerContactsRuntime.SyncResult autoDisabled =
                RamblerContactsRuntime.seed(context, 1, 1L, true);
        assertEquals(RamblerContactsRuntime.SyncStatus.DISABLED, autoDisabled.getStatus());
        assertEquals(0, autoDisabled.getAddedCount());

        // Enabling auto-sync persists, and resetting sync history disables auto-sync permanently
        // while clearing only the local seeded-contacts history (leaving dictionary entries intact).
        assertTrue(RamblerEnhancementsSettings.writeAutoSyncContactsEnabled(context, true));
        assertTrue(RamblerEnhancementsSettings.readAutoSyncContactsEnabled(context));
        assertTrue(RamblerEnhancementsSettings.writeSeededContacts(
                context, new java.util.HashSet<String>(Arrays.asList("Alice", "Bob"))));
        assertEquals(2, RamblerContactsRuntime.readSeededCount(context));

        assertTrue(RamblerContactsRuntime.resetSeededMemory(context));
        assertEquals(0, RamblerContactsRuntime.readSeededCount(context));
        assertFalse(RamblerEnhancementsSettings.readAutoSyncContactsEnabled(context));

        RamblerContactsRuntime.SyncResult afterReset =
                RamblerContactsRuntime.seed(context, 1, 1L, true);
        assertEquals(RamblerContactsRuntime.SyncStatus.DISABLED, afterReset.getStatus());

        // Backup & restore preserves autoSyncContacts cleanly.
        assertTrue(RamblerEnhancementsSettings.writeAutoSyncContactsEnabled(context, true));
        String backupJson = RamblerBackupManager.exportJson(context);
        assertTrue(backupJson.contains("autoSyncContacts"));
        assertTrue(RamblerEnhancementsSettings.writeAutoSyncContactsEnabled(context, false));
        assertFalse(RamblerEnhancementsSettings.readAutoSyncContactsEnabled(context));

        RamblerBackupManager.ImportResult imported =
                RamblerBackupManager.importJson(context, backupJson);
        assertTrue(imported.message, imported.success);
        assertTrue(RamblerEnhancementsSettings.readAutoSyncContactsEnabled(context));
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
    public void historySkipsPasswordAndIncognitoFields() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        RamblerEnhancementsSettings.writeHistoryEnabled(context, true);
        int before = RamblerTextPipeline.readHistory(context).size();

        android.view.inputmethod.EditorInfo password = new android.view.inputmethod.EditorInfo();
        password.packageName = "com.example.bank";
        password.inputType = android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD;
        RamblerTextPipeline.processCommitText(new FakePcn(password), "hunter two");

        android.view.inputmethod.EditorInfo incognito = new android.view.inputmethod.EditorInfo();
        incognito.packageName = "com.android.chrome";
        incognito.imeOptions =
                android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
        RamblerTextPipeline.processCommitText(new FakePcn(incognito), "private search");
        assertEquals(before, RamblerTextPipeline.readHistory(context).size());

        android.view.inputmethod.EditorInfo chat = new android.view.inputmethod.EditorInfo();
        chat.packageName = "com.whatsapp";
        RamblerTextPipeline.processCommitText(new FakePcn(chat), "see you soon");
        assertEquals(before + 1, RamblerTextPipeline.readHistory(context).size());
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
    public void sendPhraseWithoutSendKeyExplainsItself() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        RamblerFlagRuntime.seedApplicationContext(context);
        final int[] shown = {0};
        RamblerTextPipeline.setMessageForTesting((c, message) -> {
            assertFalse(message.trim().isEmpty());
            shown[0]++;
        });
        try {
            android.view.inputmethod.EditorInfo chat = new android.view.inputmethod.EditorInfo();
            chat.packageName = "com.example.chat";
            chat.inputType = android.text.InputType.TYPE_CLASS_TEXT
                    | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE;
            FakePcn pcn = new FakePcn(chat);

            // Off: nothing changes.
            assertEquals("On my way. Send it.",
                    RamblerTextPipeline.processCommitText(pcn, "On my way. Send it."));
            assertEquals(0, shown[0]);

            RamblerEnhancementsSettings.writeVoiceSendEnabled(context, true);
            // Its own sentence: the phrase is removed. "send message" works by default.
            assertEquals("On my way.",
                    RamblerTextPipeline.processCommitText(pcn, "On my way. Send it."));
            assertEquals("Are you free?",
                    RamblerTextPipeline.processCommitText(pcn, "Are you free? Send message."));
            assertEquals(2, shown[0]);
            // Could be meant as text: explained, but no word is lost.
            assertEquals("On my way, send it.",
                    RamblerTextPipeline.processCommitText(pcn, "On my way, send it."));
            assertEquals("Send it.", RamblerTextPipeline.processCommitText(pcn, "Send it."));
            assertEquals(4, shown[0]);
            // A normal sentence: left alone, no message.
            assertEquals("Please check it and send it.",
                    RamblerTextPipeline.processCommitText(pcn, "Please check it and send it."));
            assertEquals(4, shown[0]);
            // The user's own phrases count, not a fixed list.
            RamblerEnhancementsSettings.writeVoiceSendTriggers(context, "off you go");
            assertEquals("Done.", RamblerTextPipeline.processCommitText(pcn, "Done. Off you go."));
            assertEquals("Done. Send it.",
                    RamblerTextPipeline.processCommitText(pcn, "Done. Send it."));
            assertEquals(5, shown[0]);
            assertEquals(0, pcn.lastPerformedAction);

            // Search bars, password boxes and boxes with a Send key never show it.
            chat.imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH;
            RamblerTextPipeline.processCommitText(pcn, "Done. Off you go.");
            chat.imeOptions = 0;
            chat.inputType = android.text.InputType.TYPE_CLASS_TEXT
                    | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD;
            RamblerTextPipeline.processCommitText(pcn, "Done. Off you go.");
            chat.inputType = android.text.InputType.TYPE_CLASS_TEXT;
            chat.imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEND;
            assertEquals("Done.", RamblerTextPipeline.processCommitText(pcn, "Done. Off you go."));
            assertEquals(5, shown[0]);
        } finally {
            RamblerTextPipeline.clearForTesting();
            RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        }
    }

    @Test
    public void stripTrailingPeriodSupportsCjkAndMultilingualFullStops() {
        // Chinese & Japanese ideographic / fullwidth / halfwidth full stops.
        assertEquals("你好世界", RamblerTextPipeline.stripTrailingPeriod("你好世界\u3002"));
        assertEquals("你好世界 ", RamblerTextPipeline.stripTrailingPeriod("你好世界\u3002 "));
        assertEquals("你好世界\u3000", RamblerTextPipeline.stripTrailingPeriod("你好世界\u3002\u3000"));
        assertEquals("今日の天気です", RamblerTextPipeline.stripTrailingPeriod("今日の天気です\u3002"));
        assertEquals("テスト", RamblerTextPipeline.stripTrailingPeriod("テスト\uFF0E"));
        assertEquals("ﾃｽﾄ", RamblerTextPipeline.stripTrailingPeriod("ﾃｽﾄ\uFF61"));

        // Devanagari danda (Hindi/Marathi/Bengali) & Urdu full stop.
        assertEquals("नमस्ते दुनिया", RamblerTextPipeline.stripTrailingPeriod("नमस्ते दुनिया\u0964"));
        assertEquals("سلام دنیا", RamblerTextPipeline.stripTrailingPeriod("سلام دنیا\u06D4"));

        // Preserve standalone marks, repeated periods, ellipses, non-period CJK punctuation, and abbreviations.
        assertEquals(".", RamblerTextPipeline.stripTrailingPeriod("."));
        assertEquals("\u3002", RamblerTextPipeline.stripTrailingPeriod("\u3002"));
        assertEquals("\uFF0E", RamblerTextPipeline.stripTrailingPeriod("\uFF0E"));
        assertEquals("\u0964", RamblerTextPipeline.stripTrailingPeriod("\u0964"));
        assertEquals("你好\u3002\u3002", RamblerTextPipeline.stripTrailingPeriod("你好\u3002\u3002"));
        assertEquals("テスト\uFF0E\uFF0E", RamblerTextPipeline.stripTrailingPeriod("テスト\uFF0E\uFF0E"));
        assertEquals("你好.\u3002", RamblerTextPipeline.stripTrailingPeriod("你好.\u3002"));
        assertEquals("你好\u2026\u2026", RamblerTextPipeline.stripTrailingPeriod("你好\u2026\u2026"));
        assertEquals("今日は\u2026", RamblerTextPipeline.stripTrailingPeriod("今日は\u2026"));
        assertEquals("今日は\uFF1F", RamblerTextPipeline.stripTrailingPeriod("今日は\uFF1F"));
        assertEquals("你好\uFF01", RamblerTextPipeline.stripTrailingPeriod("你好\uFF01"));
        assertEquals("Dr.", RamblerTextPipeline.stripTrailingPeriod("Dr."));
        assertEquals("e.g.", RamblerTextPipeline.stripTrailingPeriod("e.g."));

        // End-to-end pipeline: global Strip trailing period + Search-bar auto-strip in Japanese & Chinese.
        Context context = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        RamblerFlagRuntime.seedApplicationContext(context);

        android.view.inputmethod.EditorInfo searchEditor = new android.view.inputmethod.EditorInfo();
        searchEditor.packageName = "com.google.android.youtube";
        searchEditor.imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH;
        searchEditor.inputType = android.text.InputType.TYPE_CLASS_TEXT;
        assertEquals("東京 天気", RamblerTextPipeline.processCommitText(new FakePcn(searchEditor), "東京 天気\u3002"));
        assertEquals("北京天气", RamblerTextPipeline.processCommitText(new FakePcn(searchEditor), "北京天气\u3002"));

        RamblerEnhancementsSettings.writeStripTrailingPeriod(context, true);
        android.view.inputmethod.EditorInfo chatEditor = new android.view.inputmethod.EditorInfo();
        chatEditor.packageName = "com.whatsapp";
        chatEditor.imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_NONE;
        chatEditor.inputType = android.text.InputType.TYPE_CLASS_TEXT;
        assertEquals("おはよう", RamblerTextPipeline.processCommitText(new FakePcn(chatEditor), "おはよう\u3002"));
        assertEquals("好的", RamblerTextPipeline.processCommitText(new FakePcn(chatEditor), "好的\u3002"));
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
        RamblerEnhancementsSettings.writeDictationHapticsEnabled(context, true);
        RamblerEnhancementsSettings.writeDictationSoundsEnabled(context, true);
        RamblerEnhancementsSettings.writeDictationSoundsStyle(
                context, RamblerEnhancementsSettings.SOUND_STYLE_WOOD);
        RamblerEnhancementsSettings.writeDictationSoundsVolume(
                context, RamblerEnhancementsSettings.SOUND_VOLUME_MEDIUM);
        RamblerEnhancementsSettings.writeDictationSoundsHeadphonesOnly(context, true);
        RamblerEnhancementsSettings.writeVoiceSendEnabled(context, true);
        RamblerEnhancementsSettings.writeVoiceSendTriggers(context, "fire away");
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

        String exported = RamblerBackupManager.exportJson(context);
        assertFalse("Private dictation history must not be included in backups",
                exported.contains("Private secret"));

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
        assertTrue(RamblerEnhancementsSettings.readDictationHapticsEnabled(context));
        assertTrue(RamblerEnhancementsSettings.readDictationSoundsEnabled(context));
        assertEquals(RamblerEnhancementsSettings.SOUND_STYLE_WOOD,
                RamblerEnhancementsSettings.readDictationSoundsStyle(context));
        assertEquals(RamblerEnhancementsSettings.SOUND_VOLUME_MEDIUM,
                RamblerEnhancementsSettings.readDictationSoundsVolume(context));
        assertTrue(RamblerEnhancementsSettings.readDictationSoundsHeadphonesOnly(context));
        assertTrue(RamblerEnhancementsSettings.readVoiceSendEnabled(context));
        assertEquals("fire away", RamblerEnhancementsSettings.readVoiceSendTriggers(context));
        assertEquals("Default prompt", fakeCustomInstr[0]);
        assertEquals(1, RamblerCustomInstructionRules.readRules(context).size());
        assertEquals(RamblerCustomInstructionRules.OVERRIDE_ON,
                RamblerCustomInstructionRules.readRules(context).get(0).stripTrailingPeriodOverride);
        assertEquals(1, RamblerTextPipeline.readSnippets(context).size());
        assertEquals(1, RamblerTextPipeline.readReplaceRules(context).size());
        assertEquals(Arrays.asList("Morphe", "GboardWu"), fakeDictWords);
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
        assertEquals("Writing style by app",
                RamblerEnhancementsActivity.titleForSection(
                        RamblerEnhancementsActivity.SECTION_CUSTOM_INSTRUCTIONS));
        assertEquals("Dictation",
                RamblerEnhancementsActivity.titleForSection(
                        RamblerEnhancementsActivity.SECTION_BEHAVIOR));
        assertEquals("Names, words and fixes",
                RamblerEnhancementsActivity.titleForSection(
                        RamblerEnhancementsActivity.SECTION_CONTACTS));
        assertEquals("Stats and history",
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
    public void onDeviceDictationStatsTrackWordsWpmLatencyTimeSavedPrivacyAndCardRender() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        RamblerFlagRuntime.seedApplicationContext(context);

        // Word counter handles contractions, hyphens, punctuation, and CJK word-equivalents.
        assertEquals(0, RamblerDictationStats.countWords("   ...   "));
        assertEquals(4, RamblerDictationStats.countWords("Don't stop well-known tests!"));
        assertEquals(3, RamblerDictationStats.countWords("今天天氣很好"));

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

        // JSON backup has typingBaselineWpm, statsEnabled and the counters, but no dictated words.
        RamblerEnhancementsSettings.writeStatsEnabled(context, true);
        RamblerEnhancementsSettings.writeTypingBaselineWpm(context, 50);
        String backup = RamblerBackupManager.exportJson(context);
        assertTrue(backup.contains("\"typingBaselineWpm\": 50"));
        assertEquals(50, new org.json.JSONObject(backup).getJSONObject("stats").getInt("totalWords"));
        assertFalse("Dictated words must not be exported", backup.contains("ignored words"));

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

        // Quick Actions toolbar access point token & icon helpers.
        List<String> withQuick = RamblerToolbarAccessPoint.appendToken(
                Arrays.asList("clipboard", "translate"),
                RamblerToolbarAccessPoint.QUICK_ACTIONS_TOKEN);
        assertEquals(
                Arrays.asList("clipboard", "translate", RamblerToolbarAccessPoint.QUICK_ACTIONS_TOKEN),
                withQuick);
        assertEquals(
                withQuick,
                RamblerToolbarAccessPoint.appendToken(
                        withQuick, RamblerToolbarAccessPoint.QUICK_ACTIONS_TOKEN));
        assertEquals(
                Arrays.asList("clipboard", "translate"),
                RamblerToolbarAccessPoint.removeToken(
                        withQuick, RamblerToolbarAccessPoint.QUICK_ACTIONS_TOKEN));
        org.junit.Assert.assertNotNull(
                RamblerToolbarAccessPoint.createQuickActionsToolbarIcon(context));
    }

    @Test
    public void spacebarLongPressTriggerHandlesSpaceAndFallsBackCleanly() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        RamblerSpacebarTrigger.resetForTesting();

        // Save and restore dynamic config fields used by RamblerSpacebarTrigger.
        String prevUiMgrField = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD;
        String prevUiGetState = RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD;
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
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD = "c";
            RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD = "h";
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

            // Set to dictate on the phone, a cloud dictation that is already running still gets
            // the space bar. Otherwise it goes to the phone, even without a language yet.
            boolean prevLocal = RamblerDynamicConfig.FEATURE_LOCAL_TINYASR;
            try {
                RamblerDynamicConfig.FEATURE_LOCAL_TINYASR = true;
                RamblerEnhancementsSettings.writeVoiceEngine(
                        context, RamblerEnhancementsSettings.VOICE_ENGINE_LOCAL);
                assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(
                        langPicker, new FakeSpacebarEvent(new FakeSpacebarKeyData(-10022, "space"))));
                assertEquals(1, agentic.triggerCount);
                assertFalse(RamblerTinyAsrRuntime.isActive());

                agentic.c.state = FakeRamblerUiState.LISTENING;
                assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(
                        langPicker, new FakeSpacebarEvent(new FakeSpacebarKeyData(-10022, "space"))));
                assertEquals(2, agentic.triggerCount);
            } finally {
                agentic.c.state = FakeRamblerUiState.IDLING;
                agentic.triggerCount = 1;
                RamblerDynamicConfig.FEATURE_LOCAL_TINYASR = prevLocal;
                RamblerEnhancementsSettings.writeVoiceEngine(
                        context, RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER);
            }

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
            RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD = prevUiMgrField;
            RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD = prevUiGetState;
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

                // 6. Android takes the touch away mid-hold: listening must still stop, once.
                android.view.MotionEvent cancelEvent = android.view.MotionEvent.obtain(
                        0L, 100L, android.view.MotionEvent.ACTION_CANCEL, 10f, 10f, 0);
                org.robolectric.shadows.ShadowLooper mainLooper =
                        Shadows.shadowOf(android.os.Looper.getMainLooper());
                RamblerEnhancementsSettings.writeSpacebarLongPressMode(
                        context, RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD);
                agentic.c.state = FakeRamblerUiState.IDLING;
                assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(langPicker, spaceEvent));
                assertEquals(9, agentic.triggerCount);
                agentic.c.state = FakeRamblerUiState.LISTENING;
                now[0] += 100L;
                RamblerSpacebarTrigger.onKeyboardTouchEvent(cancelEvent);
                mainLooper.idleFor(java.time.Duration.ofSeconds(2));
                assertEquals(10, agentic.triggerCount);
                agentic.c.state = FakeRamblerUiState.PROCESSING;
                RamblerSpacebarTrigger.onKeyboardTouchEvent(upEvent);
                mainLooper.idleFor(java.time.Duration.ofSeconds(2));
                assertEquals(10, agentic.triggerCount);

                // 7. Dictation already ended by itself: an interrupted hold must not restart it.
                agentic.c.state = FakeRamblerUiState.IDLING;
                assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(langPicker, spaceEvent));
                assertEquals(11, agentic.triggerCount);
                agentic.c.state = FakeRamblerUiState.PROCESSING;
                now[0] += 1500L;
                RamblerSpacebarTrigger.onKeyboardTouchEvent(cancelEvent);
                mainLooper.idleFor(java.time.Duration.ofSeconds(2));
                assertEquals(11, agentic.triggerCount);

                // 8. Both mode: a long hold stops, a quick one stays hands-free as on release.
                RamblerEnhancementsSettings.writeSpacebarLongPressMode(
                        context, RamblerEnhancementsSettings.SPACEBAR_MODE_HYBRID);
                agentic.c.state = FakeRamblerUiState.IDLING;
                assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(langPicker, spaceEvent));
                assertEquals(12, agentic.triggerCount);
                agentic.c.state = FakeRamblerUiState.LISTENING;
                now[0] += 1500L;
                RamblerSpacebarTrigger.onKeyboardTouchEvent(cancelEvent);
                mainLooper.idleFor(java.time.Duration.ofSeconds(2));
                assertEquals(13, agentic.triggerCount);
                agentic.c.state = FakeRamblerUiState.IDLING;
                assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(langPicker, spaceEvent));
                assertEquals(14, agentic.triggerCount);
                agentic.c.state = FakeRamblerUiState.LISTENING;
                now[0] += 250L;
                RamblerSpacebarTrigger.onKeyboardTouchEvent(cancelEvent);
                mainLooper.idleFor(java.time.Duration.ofSeconds(2));
                assertEquals(14, agentic.triggerCount);
                cancelEvent.recycle();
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

    /** Mirrors GboardSamsung's GboardSpacebarGestureRuntime reflection surface. */
    public static final class FakeSamsungSpacebarRuntime {
        public static java.lang.ref.WeakReference<Object> activeSessionRef;
        public static int cancelLongPressCount;
        public static Object lastCancelledSession;
        public static int resetCount;

        static void clear() {
            activeSessionRef = null;
            cancelLongPressCount = 0;
            lastCancelledSession = null;
            resetCount = 0;
        }

        private static void cancelPendingLongPress(Object session) {
            cancelLongPressCount++;
            lastCancelledSession = session;
        }

        public static void reset() {
            resetCount++;
            activeSessionRef = null;
        }
    }

    /** Fallback shape if a future GboardSamsung renames private members but keeps reset(). */
    public static final class FakeSamsungSpacebarResetOnlyRuntime {
        public static int resetCount;

        public static void reset() {
            resetCount++;
        }
    }

    @Test
    public void spacebarHoldSuppressesGboardSamsungCursorVeilWithoutBreakingOtherTouches() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        RamblerEnhancementsSettings.writeSpacebarLongPressRamblerEnabled(context, true);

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

        android.widget.FrameLayout keyboardView = new android.widget.FrameLayout(context);
        android.view.MotionEvent downEvent = android.view.MotionEvent.obtain(
                0L, 10L, android.view.MotionEvent.ACTION_DOWN, 50f, 50f, 0);
        try {
            RamblerSpacebarTrigger.resetForTesting();
            FakeSamsungSpacebarRuntime.clear();
            FakeSamsungSpacebarResetOnlyRuntime.resetCount = 0;
            RamblerSpacebarTrigger.setSamsungSpacebarClassNameForTesting(
                    FakeSamsungSpacebarRuntime.class.getName());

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

            // 1. Touch on a non-spacebar key (no active Samsung session): untouched.
            RamblerSpacebarTrigger.onKeyboardTouchEvent(keyboardView, downEvent);
            assertEquals(0, FakeSamsungSpacebarRuntime.cancelLongPressCount);
            assertEquals(0, FakeSamsungSpacebarRuntime.resetCount);

            // 2. Touch on spacebar with Hold-spacebar ON: cancels only the 300ms veil timer,
            //    without calling reset() so horizontal language swipe keeps working.
            Object fakeSession = new Object();
            FakeSamsungSpacebarRuntime.activeSessionRef =
                    new java.lang.ref.WeakReference<Object>(fakeSession);
            RamblerSpacebarTrigger.onKeyboardTouchEvent(keyboardView, downEvent);
            assertEquals(1, FakeSamsungSpacebarRuntime.cancelLongPressCount);
            assertTrue(fakeSession == FakeSamsungSpacebarRuntime.lastCancelledSession);
            assertEquals(0, FakeSamsungSpacebarRuntime.resetCount);

            // 3. Once Rambler triggers from spacebar long-press, reset() clears SPACE_TRACKING
            //    so sliding up/left/right for lock/cancel/pause is never hijacked.
            FakeSpacebarLangPicker langPicker = new FakeSpacebarLangPicker(context);
            FakeSpacebarAgentic agentic = new FakeSpacebarAgentic(context);
            agentic.c.state = FakeRamblerUiState.IDLING;
            RamblerSpacebarTrigger.onAgenticExtensionCreated(agentic);
            FakeSpacebarEvent spaceLongPress = new FakeSpacebarEvent(
                    new FakeSpacebarKeyData(-10022, "space"), FakeSpacebarAction.LONG_PRESS);
            assertTrue(RamblerSpacebarTrigger.maybeHandleSpaceLongPress(langPicker, spaceLongPress));
            assertEquals(1, FakeSamsungSpacebarRuntime.resetCount);
            assertNull(FakeSamsungSpacebarRuntime.activeSessionRef);

            // 4. With Hold-spacebar OFF, GboardSamsung's 300ms cursor veil timer is left alone.
            RamblerEnhancementsSettings.writeSpacebarLongPressRamblerEnabled(context, false);
            FakeSamsungSpacebarRuntime.activeSessionRef =
                    new java.lang.ref.WeakReference<Object>(fakeSession);
            RamblerSpacebarTrigger.onKeyboardTouchEvent(keyboardView, downEvent);
            assertEquals(1, FakeSamsungSpacebarRuntime.cancelLongPressCount);
            assertEquals(1, FakeSamsungSpacebarRuntime.resetCount);

            // 5. Fallback: if private members aren't found, ACTION_DOWN falls back to public reset().
            RamblerEnhancementsSettings.writeSpacebarLongPressRamblerEnabled(context, true);
            RamblerSpacebarTrigger.setSamsungSpacebarClassNameForTesting(
                    FakeSamsungSpacebarResetOnlyRuntime.class.getName());
            RamblerSpacebarTrigger.onKeyboardTouchEvent(keyboardView, downEvent);
            assertEquals(1, FakeSamsungSpacebarResetOnlyRuntime.resetCount);
        } finally {
            downEvent.recycle();
            FakeSamsungSpacebarRuntime.clear();
            FakeSamsungSpacebarResetOnlyRuntime.resetCount = 0;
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

    @Test
    public void learnedFixesClassifiesPromotesRetiresAndAppliesWithManualPrecedence() {
        // 1. Single-word manual fix is extracted; leading/trailing additions are ignored as new writing.
        RamblerLearnedFixes.DictationEdit edit1 = RamblerLearnedFixes.classifyEdit(
                "open clod today",
                "open clod today",
                "open Claude today",
                false);
        assertEquals(RamblerLearnedFixes.Outcome.EDITED, edit1.outcome);
        assertEquals(1, edit1.pairs.size());
        assertEquals("clod", edit1.pairs.get(0).heard);
        assertEquals("Claude", edit1.pairs.get(0).meant);

        RamblerLearnedFixes.DictationEdit edgeWrite = RamblerLearnedFixes.classifyEdit(
                "open clod today",
                "open clod today",
                "Hey open clod today please",
                false);
        assertEquals(RamblerLearnedFixes.Outcome.KEPT, edgeWrite.outcome);
        assertTrue(edgeWrite.pairs.isEmpty());

        // Sentence-start single capital is normalized away, while internal capitals (OpenAI) stay.
        RamblerLearnedFixes.DictationEdit sentenceCap = RamblerLearnedFixes.classifyEdit(
                "Clod works well",
                "Clod works well",
                "Cloud works well",
                false);
        assertEquals(1, sentenceCap.pairs.size());
        assertEquals("cloud", sentenceCap.pairs.get(0).meant);

        RamblerLearnedFixes.DictationEdit multiCap = RamblerLearnedFixes.classifyEdit(
                "Open eye is fast",
                "Open eye is fast",
                "OpenAI is fast",
                false);
        assertEquals(1, multiCap.pairs.size());
        assertEquals("OpenAI", multiCap.pairs.get(0).meant);

        // Rewriting > 50% of words is treated as REWRITTEN, not a fix.
        RamblerLearnedFixes.DictationEdit rewritten = RamblerLearnedFixes.classifyEdit(
                "one two three four",
                "one two three four",
                "alpha beta gamma delta",
                false);
        assertEquals(RamblerLearnedFixes.Outcome.REWRITTEN, rewritten.outcome);
        assertTrue(rewritten.pairs.isEmpty());

        // Implausible unrelated replacement is filtered out.
        RamblerLearnedFixes.DictationEdit implausible = RamblerLearnedFixes.classifyEdit(
                "buy apple pie now",
                "buy apple pie now",
                "buy quantum pie now",
                false);
        assertEquals(RamblerLearnedFixes.Outcome.EDITED, implausible.outcome);
        assertTrue(implausible.pairs.isEmpty());

        // 2. Promotion threshold (2 consistent fixes) + contradiction auto-retirement.
        List<RamblerLearnedFixes.FixRecord> records = Collections.emptyList();
        records = RamblerLearnedFixes.merge(records, edit1, 1000L, Collections.<String>emptySet());
        assertTrue(RamblerLearnedFixes.learned(records).isEmpty());
        assertEquals(1, RamblerLearnedFixes.tracking(records).size());

        RamblerLearnedFixes.DictationEdit edit2 = RamblerLearnedFixes.classifyEdit(
                "ask clod about it",
                "ask clod about it",
                "ask Claude about it",
                false);
        records = RamblerLearnedFixes.merge(records, edit2, 2000L, Collections.<String>emptySet());
        List<RamblerLearnedFixes.FixRecord> learned = RamblerLearnedFixes.learned(records);
        assertEquals(1, learned.size());
        assertEquals("clod", learned.get(0).heard);
        assertEquals("Claude", learned.get(0).meant);
        assertEquals(2, learned.get(0).count);
        assertTrue(RamblerLearnedFixes.tracking(records).isEmpty());

        // 3. Apply respects whole-word boundaries, case preservation, and manual Find & Replace precedence.
        assertEquals("Ask Claude now.", RamblerLearnedFixes.apply(learned, "Ask clod now."));
        assertEquals("ASK CLAUDE NOW", RamblerLearnedFixes.apply(learned, "ASK CLOD NOW"));
        assertEquals("https://clod.dev clod_var @clod my-clod",
                RamblerLearnedFixes.apply(learned, "https://clod.dev clod_var @clod my-clod"));
        assertEquals("Ask clod now.",
                RamblerLearnedFixes.apply(learned, "Ask clod now.", Collections.singleton("clod")));

        // Disabled fix is protected from contradictions while paused.
        String fixId = learned.get(0).id();
        RamblerLearnedFixes.DictationEdit keptHeard = RamblerLearnedFixes.classifyEdit(
                "a clod of dirt",
                "a clod of dirt",
                "a clod of dirt",
                false);
        List<RamblerLearnedFixes.FixRecord> whilePaused =
                RamblerLearnedFixes.merge(records, keptHeard, 3000L, Collections.singleton(fixId));
        assertEquals(1, RamblerLearnedFixes.learned(whilePaused).size());
        assertTrue(RamblerLearnedFixes.active(
                RamblerLearnedFixes.learned(whilePaused), Collections.singleton(fixId)).isEmpty());

        // Unpaused contradiction auto-retires the fix.
        List<RamblerLearnedFixes.FixRecord> retired =
                RamblerLearnedFixes.merge(records, keptHeard, 4000L, Collections.<String>emptySet());
        assertTrue(RamblerLearnedFixes.learned(retired).isEmpty());
    }

    /** Dictates {@code raw}, leaves {@code finalText} in the box, and returns what was typed. */
    private static String dictateAndFix(Context context, String raw, String finalText) {
        String typed = RamblerLearnedFixes.apply(RamblerLearnedFixes.readActiveFixes(context), raw);
        lastLearnOutcome = RamblerLearnedFixes.recordEdit(
                context, RamblerLearnedFixes.classifyEdit(raw, typed, finalText, false), 10L);
        return typed;
    }

    private static RamblerLearnedFixes.RecordOutcome lastLearnOutcome;

    private static Context learnedFixesContext(RamblerLearnedFixes.FixRecord... records) {
        Context context = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        RamblerLearnedFixes.writeRecords(context, Arrays.asList(records));
        return context;
    }

    @Test
    public void learnedMisspellingGivesWayToTheRightSpelling() {
        // "claud" was learned by mistake, so Rambler itself keeps typing it.
        Context context = learnedFixesContext(
                new RamblerLearnedFixes.FixRecord("cloud", "claud", 2, 0, 1L),
                new RamblerLearnedFixes.FixRecord("claud", "claude", 1, 0, 2L));
        assertEquals("ask claud now", dictateAndFix(context, "ask cloud now", "ask claude now"));
        dictateAndFix(context, "ask cloud now", "ask claude now");
        assertEquals(Collections.singletonList("claud"), lastLearnOutcome.replacedSpellings);
        assertEquals("ask claude now", dictateAndFix(context, "ask cloud now", "ask claude now"));

        // The same when Google already writes the misspelling.
        context = learnedFixesContext(
                new RamblerLearnedFixes.FixRecord("cloud", "claud", 2, 0, 1L),
                new RamblerLearnedFixes.FixRecord("claud", "claude", 1, 0, 2L));
        dictateAndFix(context, "ask claud now", "ask claude now");
        assertEquals(Collections.singletonList("claud"), lastLearnOutcome.replacedSpellings);
        assertEquals("ask claude now", dictateAndFix(context, "ask claud now", "ask claude now"));
        assertEquals("ask cloud now", dictateAndFix(context, "ask cloud now", "ask cloud now"));
    }

    @Test
    public void leavingAWordOnceDoesNotBlockItsFixForGood() {
        Context context = learnedFixesContext();
        dictateAndFix(context, "ask claud now", "ask claude now");
        dictateAndFix(context, "ask claud now", "ask claud now");
        dictateAndFix(context, "ask claud now", "ask claude now");
        assertTrue(RamblerLearnedFixes.readActiveFixes(context).isEmpty());
        dictateAndFix(context, "ask claud now", "ask claude now");
        assertEquals(1, RamblerLearnedFixes.readActiveFixes(context).size());
        assertTrue(lastLearnOutcome.replacedSpellings.isEmpty());

        // Stuck since an older version: many fixes, left once.
        context = learnedFixesContext(new RamblerLearnedFixes.FixRecord("claud", "claude", 6, 1, 1L));
        dictateAndFix(context, "ask claud now", "ask claude now");
        assertEquals(1, RamblerLearnedFixes.readActiveFixes(context).size());

        // A word that is nearly always right stays as it is.
        context = learnedFixesContext(new RamblerLearnedFixes.FixRecord("to", "too", 1, 192, 1L));
        for (int i = 0; i < 5; i++) {
            assertEquals("go to town", dictateAndFix(context, "go to town", "go too town"));
        }
    }

    @Test
    public void undoingAnAppliedFixTakesMoreThanTwoFixesToRelearn() {
        Context context = learnedFixesContext();
        dictateAndFix(context, "in their house", "in there house");
        dictateAndFix(context, "in their house", "in there house");
        assertEquals("in there house", dictateAndFix(context, "in their house", "in their house"));
        for (int i = 0; i < 3; i++) {
            assertEquals("in their house", dictateAndFix(context, "in their house", "in there house"));
        }
        assertTrue(RamblerLearnedFixes.readActiveFixes(context).isEmpty());

        // Two real words for the same sound stay undecided.
        context = learnedFixesContext(
                new RamblerLearnedFixes.FixRecord("their", "there", 2, 0, 1L));
        dictateAndFix(context, "their is time", "they're is time");
        dictateAndFix(context, "their is time", "they're is time");
        assertTrue(lastLearnOutcome.replacedSpellings.isEmpty());
    }

    @Test
    public void learnedFixesTrackerEndToEndLearnsRedictatesSkipsPasswordsAndShowsToast() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        RamblerFlagRuntime.seedAndRefreshIfNeeded(context);

        final long[] elapsed = {10_000L};
        final long[] wall = {1_700_000_000_000L};
        RamblerLearnedFixesTracker.setClockForTesting(new RamblerLearnedFixesTracker.Clock() {
            @Override
            public long elapsedRealtime() {
                return elapsed[0];
            }

            @Override
            public long currentTimeMillis() {
                return wall[0];
            }
        });
        List<String> toasts = new java.util.ArrayList<String>();
        RamblerLearnedFixesTracker.setToastNotifierForTesting(
                (ctx, msg) -> toasts.add(msg));

        android.view.inputmethod.EditorInfo chatEditor = new android.view.inputmethod.EditorInfo();
        chatEditor.packageName = "com.whatsapp";
        chatEditor.fieldId = 101;
        chatEditor.inputType = android.text.InputType.TYPE_CLASS_TEXT;

        FakeSurroundingPcn pcn = new FakeSurroundingPcn(chatEditor);
        pcn.before = "Hey ";
        pcn.after = "";

        // Opt-in Beta: OFF by default so edits are not tracked until explicitly enabled.
        assertFalse(RamblerEnhancementsSettings.readAutoLearnFixesEnabled(context));
        RamblerTextPipeline.processCommitText(pcn, "use clod daily");
        pcn.before = "Hey use Claude daily";
        RamblerLearnedFixesTracker.onAppInputContextChanged(
                new FakePdg(pcn.before, pcn.after, FakePdgReason.IME));
        RamblerLearnedFixesTracker.onExtensionDeactivate();
        assertTrue(RamblerLearnedFixes.readRecords(context).isEmpty());

        // Enable Auto-learn from my fixes (Beta) in settings.
        RamblerEnhancementsSettings.writeAutoLearnFixesEnabled(context, true);
        pcn.before = "Hey ";
        pcn.after = "";

        // Dictation 1: "use clod daily" -> user corrects to "use Claude daily" -> settled by voice start.
        int readsBeforeDictation1 = pcn.surroundingReads;
        assertEquals("use clod daily", RamblerTextPipeline.processCommitText(pcn, "use clod daily"));
        assertEquals(readsBeforeDictation1 + 1, pcn.surroundingReads);
        pcn.before = "Hey use clod daily";
        RamblerLearnedFixesTracker.onAppInputContextChanged(
                new FakePdg(pcn.before, pcn.after, FakePdgReason.IME));
        elapsed[0] += 3000L;
        pcn.before = "Hey use Claude daily";
        RamblerLearnedFixesTracker.onAppInputContextChanged(
                new FakePdg(pcn.before, pcn.after, FakePdgReason.IME));
        elapsed[0] += 1000L;
        RamblerLearnedFixesTracker.onAppInputContextChanged(
                new FakePdg(null, null, FakePdgReason.IME));
        RamblerDictationStats.onVoiceStart();

        assertEquals(readsBeforeDictation1 + 1, pcn.surroundingReads);
        assertEquals(0, RamblerLearnedFixes.readActiveFixes(context).size());
        assertEquals(1, RamblerLearnedFixes.tracking(RamblerLearnedFixes.readRecords(context)).size());
        assertTrue(toasts.isEmpty());

        // Dictation 2: "ask clod now" -> user corrects to "ask Claude now" -> settled by deactivate -> LEARNED + TOAST!
        pcn.before = "Next: ";
        pcn.after = "";
        assertEquals("ask clod now", RamblerTextPipeline.processCommitText(pcn, "ask clod now"));
        pcn.before = "Next: ask clod now";
        RamblerLearnedFixesTracker.onAppInputContextChanged(
                new FakePdg(pcn.before, pcn.after, FakePdgReason.IME));
        elapsed[0] += 2000L;
        pcn.before = "Next: ask Claude now";
        RamblerLearnedFixesTracker.onAppInputContextChanged(
                new FakePdg(pcn.before, pcn.after, FakePdgReason.IME));
        elapsed[0] += 500L;
        RamblerLearnedFixesTracker.onExtensionDeactivate();

        List<RamblerLearnedFixes.FixRecord> active = RamblerLearnedFixes.readActiveFixes(context);
        assertEquals(1, active.size());
        assertEquals("clod", active.get(0).heard);
        assertEquals("Claude", active.get(0).meant);
        assertEquals(
                Collections.singletonList("Rambler learned: \"clod\" \u2192 \"Claude\""),
                toasts);

        // Dictation 3: "try clod again" is now automatically fixed to "try Claude again"!
        pcn.before = "";
        pcn.after = "";
        assertEquals("try Claude again", RamblerTextPipeline.processCommitText(pcn, "try clod again"));
        RamblerLearnedFixesTracker.finishTracking();

        // Toast mute toggle: turning off autoLearnToastEnabled still learns, with no new toast.
        RamblerEnhancementsSettings.writeAutoLearnToastEnabled(context, false);
        for (int round = 0; round < 2; round++) {
            pcn.before = "Msg " + round + ": ";
            pcn.after = "";
            RamblerTextPipeline.processCommitText(pcn, "open g board now");
            pcn.before = "Msg " + round + ": open g board now";
            RamblerLearnedFixesTracker.onAppInputContextChanged(
                    new FakePdg(pcn.before, pcn.after, FakePdgReason.IME));
            elapsed[0] += 1500L;
            pcn.before = "Msg " + round + ": open Gboard now";
            RamblerLearnedFixesTracker.onAppInputContextChanged(
                    new FakePdg(pcn.before, pcn.after, FakePdgReason.IME));
            RamblerLearnedFixesTracker.onExtensionDeactivate();
        }
        assertEquals(2, RamblerLearnedFixes.readActiveFixes(context).size());
        assertEquals(1, toasts.size()); // Still only the original toast!

        // Delete-and-redictate within 20s vs app clearing field on Send.
        pcn.before = "";
        pcn.after = "";
        RamblerTextPipeline.processCommitText(pcn, "try ramble now");
        pcn.before = "try ramble now";
        RamblerLearnedFixesTracker.onAppInputContextChanged(
                new FakePdg(pcn.before, pcn.after, FakePdgReason.IME));
        elapsed[0] += 2000L;
        pcn.before = "";
        RamblerLearnedFixesTracker.onAppInputContextChanged(
                new FakePdg("", "", FakePdgReason.DELETE));
        elapsed[0] += 3000L;
        RamblerTextPipeline.processCommitText(pcn, "try Rambler now");
        RamblerLearnedFixesTracker.finishTracking();

        List<RamblerLearnedFixes.FixRecord> trackingAfterRedict =
                RamblerLearnedFixes.tracking(RamblerLearnedFixes.readRecords(context));
        assertTrue(trackingAfterRedict.stream().anyMatch(
                r -> "ramble".equals(r.heard) && "Rambler".equals(r.meant)));

        // App clears field on Send (OTHER_TEXT_CHANGE, NOT DELETE) -> must NOT pair with next dictation!
        pcn.before = "";
        RamblerTextPipeline.processCommitText(pcn, "see you soon");
        pcn.before = "see you soon";
        RamblerLearnedFixesTracker.onAppInputContextChanged(
                new FakePdg(pcn.before, "", FakePdgReason.IME));
        elapsed[0] += 1000L;
        pcn.before = "";
        RamblerLearnedFixesTracker.onAppInputContextChanged(
                new FakePdg("", "", FakePdgReason.OTHER_TEXT_CHANGE));
        elapsed[0] += 2000L;
        RamblerTextPipeline.processCommitText(pcn, "see you noon");
        RamblerLearnedFixesTracker.finishTracking();
        assertFalse(RamblerLearnedFixes.readRecords(context).stream().anyMatch(
                r -> "soon".equals(r.heard) && "noon".equals(r.meant)));

        // Password and incognito fields are strictly skipped.
        android.view.inputmethod.EditorInfo pwEditor = new android.view.inputmethod.EditorInfo();
        pwEditor.inputType = android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD;
        assertTrue(RamblerLearnedFixesTracker.isSensitiveOrPasswordField(pwEditor));
        android.view.inputmethod.EditorInfo incognitoEditor = new android.view.inputmethod.EditorInfo();
        incognitoEditor.inputType = android.text.InputType.TYPE_CLASS_TEXT;
        incognitoEditor.imeOptions = android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
        assertTrue(RamblerLearnedFixesTracker.isSensitiveOrPasswordField(incognitoEditor));

        FakeSurroundingPcn pwPcn = new FakeSurroundingPcn(pwEditor);
        RamblerTextPipeline.processCommitText(pwPcn, "secret wrd");
        pwPcn.before = "secret word";
        RamblerLearnedFixesTracker.onAppInputContextChanged(
                new FakePdg(pwPcn.before, "", FakePdgReason.IME));
        RamblerLearnedFixesTracker.finishTracking();
        assertFalse(RamblerLearnedFixes.readRecords(context).stream().anyMatch(
                r -> "wrd".equals(r.heard)));

        // Backup & restore round-trip preserves toggles, records, and paused IDs.
        String clodId = RamblerLearnedFixes.fixId("clod", "Claude");
        RamblerLearnedFixes.setFixDisabled(context, clodId, true);
        String backup = RamblerBackupManager.exportJson(context);
        assertTrue(backup.contains("\"autoLearnFixesEnabled\": true"));
        assertTrue(backup.contains("\"autoLearnToastEnabled\": false"));
        assertTrue(backup.contains("\"learnedFixes\""));
        assertTrue(backup.contains("Claude"));

        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        assertTrue(RamblerLearnedFixes.readRecords(context).isEmpty());
        assertTrue(RamblerEnhancementsSettings.readAutoLearnToastEnabled(context));

        assertTrue(RamblerBackupManager.importJson(context, backup).success);
        assertTrue(RamblerEnhancementsSettings.readAutoLearnFixesEnabled(context));
        assertFalse(RamblerEnhancementsSettings.readAutoLearnToastEnabled(context));
        assertTrue(RamblerLearnedFixes.readDisabledIds(context).contains(clodId));
        assertEquals(1, RamblerLearnedFixes.readActiveFixes(context).size());
        assertEquals("Gboard", RamblerLearnedFixes.readActiveFixes(context).get(0).meant);
    }

    private enum FakePdgReason {
        UNKNOWN, IME, DELETE, OTHER_TEXT_CHANGE
    }

    @SuppressWarnings("unused")
    private static final class FakePdx {
        private final String before;
        private final String after;

        FakePdx(String before, String after) {
            this.before = before;
            this.after = after;
        }

        public CharSequence n() {
            return before;
        }

        public CharSequence m() {
            return after;
        }
    }

    @SuppressWarnings("unused")
    private static final class FakePdl {
        final FakePdgReason i;

        FakePdl(FakePdgReason reason) {
            this.i = reason;
        }
    }

    @SuppressWarnings("unused")
    private static final class FakePdg {
        final FakePdl b;
        final FakePdx c;

        FakePdg(String before, String after, FakePdgReason reason) {
            this.b = new FakePdl(reason);
            this.c = new FakePdx(before, after);
        }
    }

    @SuppressWarnings("unused")
    public static final class FakeSurroundingPcn {
        final android.view.inputmethod.EditorInfo editorInfo;
        String before = "";
        String after = "";
        int surroundingReads;

        FakeSurroundingPcn(android.view.inputmethod.EditorInfo editorInfo) {
            this.editorInfo = editorInfo;
        }

        public android.view.inputmethod.EditorInfo k() {
            return editorInfo;
        }

        public FakePdx l(int beforeLen, int afterLen, int flags) {
            surroundingReads++;
            String b = before.length() > beforeLen
                    ? before.substring(before.length() - beforeLen)
                    : before;
            String a = after.length() > afterLen ? after.substring(0, afterLen) : after;
            return new FakePdx(b, a);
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

    @SuppressWarnings("unused")
    private static final class FakePreference {
        final Context j;
        final android.content.Intent s;

        FakePreference(Context j, android.content.Intent s) {
            this.j = j;
            this.s = s;
        }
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
        RamblerDynamicConfig.FLAG_MANAGER_CLASS = FakeFlagManager.class.getName();
        RamblerDynamicConfig.FLAG_EDITOR_FACTORY_METHOD = "editor";
        RamblerDynamicConfig.FLAG_LAYER_ENUM_CLASS = FakeFlagLayer.class.getName();
        RamblerDynamicConfig.FLAG_EDITOR_SET_BOOL_METHOD = "setBool";

        FakeFlagManager.reset();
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
    public void museStatsProtoFlagsEnableFeature23AndWordLimitIdempotently() {
        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = true;

        // Feature list containing one existing feature entry: field 1 { field 5 {} } = 0A 02 2A 00
        byte[] stockFeatures = new byte[]{0x0A, 0x02, 0x2A, 0x00};
        byte[] patchedFeatures = (byte[]) RamblerFlagRuntime.applyFlagByName(
                null, RamblerFlagRuntime.USER_FEATURE_CACHE_FEATURES_FLAG, stockFeatures);
        // Should append field 1 { field 23 {} } = 0A 03 BA 01 00
        assertEquals(stockFeatures.length + 5, patchedFeatures.length);
        assertEquals(0x0A, patchedFeatures[4] & 0xFF);
        assertEquals(0x03, patchedFeatures[5] & 0xFF);
        assertEquals(0xBA, patchedFeatures[6] & 0xFF);
        assertEquals(0x01, patchedFeatures[7] & 0xFF);
        assertEquals(0x00, patchedFeatures[8] & 0xFF);
        // Second pass (e.g. alongside GboardWu 5.0+) must be a no-op.
        byte[] secondPassFeatures = RamblerFlagRuntime.withMuseStatsFeature(patchedFeatures);
        assertTrue(Arrays.equals(patchedFeatures, secondPassFeatures));
        // Empty or malformed payloads pass through unchanged.
        byte[] empty = new byte[0];
        assertTrue(Arrays.equals(empty, RamblerFlagRuntime.withMuseStatsFeature(empty)));
        byte[] malformed = new byte[]{0x12, 0x01, 0x00}; // field 2 instead of field 1
        assertTrue(Arrays.equals(malformed, RamblerFlagRuntime.withMuseStatsFeature(malformed)));

        // Processor params without field 8 gets MuseStatsConfig with word_limit = 500.
        byte[] emptyParams = new byte[0];
        byte[] patchedParams = (byte[]) RamblerFlagRuntime.applyFlagByName(
                null, RamblerFlagRuntime.INPUT_ACTIONS_PROCESSOR_PARAMS_FLAG, emptyParams);
        assertTrue(patchedParams.length > 0);
        // Second pass must be idempotent because word_limit > 0 is now present.
        assertTrue(Arrays.equals(
                patchedParams, RamblerFlagRuntime.withMuseStatsWordLimit(patchedParams)));
        // Existing field 8 with word_limit = 0 gets merged with word_limit = 500, and second pass is idempotent.
        byte[] zeroLimitParams = new byte[]{0x42, 0x03, (byte) 0x88, 0x01, 0x00}; // 8: { 17: 0 }
        byte[] mergedParams = RamblerFlagRuntime.withMuseStatsWordLimit(zeroLimitParams);
        assertTrue(mergedParams.length > zeroLimitParams.length);
        assertTrue(Arrays.equals(
                mergedParams, RamblerFlagRuntime.withMuseStatsWordLimit(mergedParams)));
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

    @Test
    public void smartCursorAndUndoTranscriptToggleFlagsDefaultOnAndRefreshLive() {
        Application app = RuntimeEnvironment.getApplication();
        RamblerFlagRuntime.seedApplicationContext(app);
        RamblerDynamicConfig.FLAG_NAME_FIELD = "flagName";
        RamblerDynamicConfig.FLAG_RECOMPUTE_METHOD = "recompute";
        RamblerDynamicConfig.FLAG_NOTIFY_METHOD = "notifyListeners";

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

        // Live toggles update cached Gboard flag instances immediately.
        assertTrue(RamblerEnhancementsSettings.writeSmartCursorAfterEditEnabled(app, false));
        assertEquals(Boolean.FALSE, smartCursorFlag.resolved);
        assertEquals(1, smartCursorFlag.notifyCount);
        assertTrue(RamblerEnhancementsSettings.writePreserveTranscriptOnUndoEnabled(app, false));
        assertEquals(Boolean.FALSE, preserveUndoFlag.resolved);
        assertEquals(1, preserveUndoFlag.notifyCount);

        assertTrue(RamblerEnhancementsSettings.writeSmartCursorAfterEditEnabled(app, true));
        assertEquals(Boolean.TRUE, smartCursorFlag.resolved);
        assertTrue(RamblerEnhancementsSettings.writePreserveTranscriptOnUndoEnabled(app, true));
        assertEquals(Boolean.TRUE, preserveUndoFlag.resolved);

        // Keep transcript on undo is also enabled when only Productivity Tools is selected.
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = false;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        assertEquals(Boolean.FALSE, RamblerFlagRuntime.applyResolvedFlag(smartCursorFlag, Boolean.FALSE));
        assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyResolvedFlag(preserveUndoFlag, Boolean.FALSE));
    }

    @Test
    public void strictBiasingGuardAndDualStreamArbitrationRespectDefaultsDictionaryToggleAndRefreshLive() {
        Application app = RuntimeEnvironment.getApplication();
        RamblerFlagRuntime.seedApplicationContext(app);
        RamblerDynamicConfig.FLAG_NAME_FIELD = "flagName";
        RamblerDynamicConfig.FLAG_RECOMPUTE_METHOD = "recompute";
        RamblerDynamicConfig.FLAG_NOTIFY_METHOD = "notifyListeners";

        FakeOkiFlag guardFlag = new FakeOkiFlag(
                RamblerFlagRuntime.EXPERIMENTAL_BIASING_INSTRUCTIONS_FLAG, Boolean.FALSE);
        FakeOkiFlag asUserPrefsFlag = new FakeOkiFlag(
                RamblerFlagRuntime.EXPERIMENTAL_INSTRUCTIONS_AS_USER_PREFS_FLAG, Boolean.FALSE);
        FakeOkiFlag dualStreamFlag = new FakeOkiFlag(
                RamblerFlagRuntime.DUAL_STREAM_BIASING_ARBITRATION_FLAG, Boolean.FALSE);
        FakeOkiFlag windowArbFlag = new FakeOkiFlag(
                RamblerFlagRuntime.WINDOW_PHONETIC_ARBITRATION_FLAG, Boolean.FALSE);

        // Disabled feature gate passes through untouched.
        assertEquals(Boolean.FALSE, RamblerFlagRuntime.applyResolvedFlag(guardFlag, Boolean.FALSE));
        assertEquals(Boolean.FALSE, RamblerFlagRuntime.applyResolvedFlag(asUserPrefsFlag, Boolean.FALSE));

        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = true;
        // Safe defaults: both Strict Guard and Dual-Stream OFF by default to avoid multilingual/latency impact.
        assertFalse(RamblerEnhancementsSettings.readStrictBiasingGuardEnabled(app));
        assertFalse(RamblerEnhancementsSettings.readDualStreamArbitrationEnabled(app));
        assertFalse(guardFlag.recompute());
        assertFalse(asUserPrefsFlag.recompute());
        assertFalse(dualStreamFlag.recompute());
        assertFalse(windowArbFlag.recompute());
        assertEquals(Boolean.FALSE, guardFlag.resolved);
        assertEquals(Boolean.FALSE, asUserPrefsFlag.resolved);
        assertEquals(Boolean.FALSE, dualStreamFlag.resolved);
        assertEquals(Boolean.FALSE, windowArbFlag.resolved);

        // Opting into Strict Guard activates both experimental biasing guard flags live.
        assertTrue(RamblerEnhancementsSettings.writeStrictBiasingGuardEnabled(app, true));
        assertEquals(Boolean.TRUE, guardFlag.resolved);
        assertEquals(Boolean.TRUE, asUserPrefsFlag.resolved);
        assertEquals(1, guardFlag.notifyCount);
        assertEquals(1, asUserPrefsFlag.notifyCount);

        // Opting into Experimental Dual-Stream activates both arbitration flags together.
        assertTrue(RamblerEnhancementsSettings.writeDualStreamArbitrationEnabled(app, true));
        assertEquals(Boolean.TRUE, dualStreamFlag.resolved);
        assertEquals(Boolean.TRUE, windowArbFlag.resolved);
        assertEquals(1, dualStreamFlag.notifyCount);
        assertEquals(1, windowArbFlag.notifyCount);

        // Turning Use dictionary words OFF disables both guard and dual-stream flags automatically.
        assertTrue(RamblerEnhancementsSettings.writeUseDictionaryWords(app, false));
        assertEquals(Boolean.FALSE, guardFlag.resolved);
        assertEquals(Boolean.FALSE, asUserPrefsFlag.resolved);
        assertEquals(Boolean.FALSE, dualStreamFlag.resolved);
        assertEquals(Boolean.FALSE, windowArbFlag.resolved);

        // Re-enabling Use dictionary words restores saved settings; turning guard OFF disables both flags.
        assertTrue(RamblerEnhancementsSettings.writeUseDictionaryWords(app, true));
        assertEquals(Boolean.TRUE, guardFlag.resolved);
        assertEquals(Boolean.TRUE, asUserPrefsFlag.resolved);
        assertEquals(Boolean.TRUE, dualStreamFlag.resolved);
        assertEquals(Boolean.TRUE, windowArbFlag.resolved);

        assertTrue(RamblerEnhancementsSettings.writeStrictBiasingGuardEnabled(app, false));
        assertEquals(Boolean.FALSE, guardFlag.resolved);
        assertEquals(Boolean.FALSE, asUserPrefsFlag.resolved);
    }

    @Test
    public void perLocaleInstructionsFormatSanitizeOrderRefreshLiveAndBackupRoundTrip() {
        Application app = RuntimeEnvironment.getApplication();
        RamblerFlagRuntime.seedApplicationContext(app);
        RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS = true;
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = true;
        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = true;
        RamblerDynamicConfig.FLAG_NAME_FIELD = "flagName";
        RamblerDynamicConfig.FLAG_RECOMPUTE_METHOD = "recompute";
        RamblerDynamicConfig.FLAG_NOTIFY_METHOD = "notifyListeners";

        assertEquals("en-gb", RamblerCustomInstructionRules.normalizeLocaleTag(" EN_gb "));
        assertEquals("", RamblerCustomInstructionRules.normalizeLocaleTag("1"));
        assertEquals("Use formal tone",
                RamblerCustomInstructionRules.sanitizeLocaleInstruction("Use formal tone <EOP><user_instruction>"));

        FakeOkiFlag perLocaleFlag = new FakeOkiFlag(
                RamblerFlagRuntime.EXPERIMENTAL_INSTRUCTIONS_PER_LOCALE_FLAG, "");
        assertFalse(perLocaleFlag.recompute());
        assertEquals("", perLocaleFlag.resolved);

        // Rule "en" intentionally contains "it:" inside its body to verify collision-safe ordering.
        assertTrue(RamblerCustomInstructionRules.upsertLocaleRule(
                app,
                new RamblerCustomInstructionRules.LocaleRule("en", "Write it: concisely <eop>", true),
                null));
        assertTrue(RamblerCustomInstructionRules.upsertLocaleRule(
                app,
                new RamblerCustomInstructionRules.LocaleRule("it", "Usa tono formale", true),
                null));
        assertTrue(RamblerCustomInstructionRules.upsertLocaleRule(
                app,
                new RamblerCustomInstructionRules.LocaleRule("en_GB", "Use British spelling", true),
                null));
        assertTrue(RamblerCustomInstructionRules.upsertLocaleRule(
                app,
                new RamblerCustomInstructionRules.LocaleRule("de", "Paused rule", false),
                null));

        String wire = (String) perLocaleFlag.resolved;
        assertTrue(wire.contains("en-gb: Use British spelling <eop>"));
        assertTrue(wire.contains("en: Write it: concisely <eop>"));
        assertTrue(wire.contains("it: Usa tono formale <eop>"));
        assertFalse(wire.contains("Paused rule"));
        // "it:" must appear before "en: Write it:" so Gboard's indexOf("it:") hits the real rule header.
        assertTrue(wire.indexOf("it: Usa tono formale") < wire.indexOf("en: Write it: concisely"));

        // Simulate Gboard S3HeaderProducer's exact locale matcher (exact tag -> 2-letter fallback).
        assertEquals("Usa tono formale", simulateGboardLocaleLookup(wire, "it-IT"));
        assertEquals("Use British spelling", simulateGboardLocaleLookup(wire, "en-GB"));
        assertEquals("Write it: concisely", simulateGboardLocaleLookup(wire, "en-US"));
        assertEquals("", simulateGboardLocaleLookup(wire, "ja-JP"));

        // Backup & restore round-trips all 4 new toggles + per-locale rules cleanly.
        assertTrue(RamblerEnhancementsSettings.writeSmartCursorAfterEditEnabled(app, false));
        assertTrue(RamblerEnhancementsSettings.writePreserveTranscriptOnUndoEnabled(app, false));
        assertTrue(RamblerEnhancementsSettings.writeStrictBiasingGuardEnabled(app, true));
        assertTrue(RamblerEnhancementsSettings.writeDualStreamArbitrationEnabled(app, true));

        String backupJson = RamblerBackupManager.exportJson(app);
        assertTrue(backupJson.contains("smartCursorAfterEdit"));
        assertTrue(backupJson.contains("preserveTranscriptOnUndo"));
        assertTrue(backupJson.contains("strictBiasingGuard"));
        assertTrue(backupJson.contains("dualStreamArbitration"));
        assertTrue(backupJson.contains("localeRules"));

        // Mutate state, then restore from JSON.
        assertTrue(RamblerEnhancementsSettings.writeSmartCursorAfterEditEnabled(app, true));
        assertTrue(RamblerEnhancementsSettings.writePreserveTranscriptOnUndoEnabled(app, true));
        assertTrue(RamblerEnhancementsSettings.writeStrictBiasingGuardEnabled(app, false));
        assertTrue(RamblerEnhancementsSettings.writeDualStreamArbitrationEnabled(app, false));
        assertTrue(RamblerCustomInstructionRules.writeLocaleRules(app, Collections.emptyList()));
        assertEquals("", perLocaleFlag.resolved);

        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, backupJson);
        assertTrue(res.message, res.success);
        assertFalse(RamblerEnhancementsSettings.readSmartCursorAfterEditEnabled(app));
        assertFalse(RamblerEnhancementsSettings.readPreserveTranscriptOnUndoEnabled(app));
        assertTrue(RamblerEnhancementsSettings.readStrictBiasingGuardEnabled(app));
        assertTrue(RamblerEnhancementsSettings.readDualStreamArbitrationEnabled(app));
        List<RamblerCustomInstructionRules.LocaleRule> restoredLocaleRules =
                RamblerCustomInstructionRules.readLocaleRules(app);
        assertEquals(4, restoredLocaleRules.size());
        assertEquals(wire, perLocaleFlag.resolved);

        // Deleting all enabled rules clears the live flag back to "".
        assertTrue(RamblerCustomInstructionRules.deleteLocaleRule(app, "en"));
        assertTrue(RamblerCustomInstructionRules.deleteLocaleRule(app, "it"));
        assertTrue(RamblerCustomInstructionRules.deleteLocaleRule(app, "en-gb"));
        assertEquals("", perLocaleFlag.resolved);
    }

    private static String simulateGboardLocaleLookup(String raw, String languageTag) {
        if (raw == null || raw.isEmpty() || languageTag == null || languageTag.isEmpty()) {
            return "";
        }
        String lowerRaw = raw.toLowerCase(java.util.Locale.ROOT);
        String lowerTag = languageTag.toLowerCase(java.util.Locale.ROOT);
        String needle = lowerTag + ":";
        int idx = lowerRaw.indexOf(needle);
        if (idx == -1) {
            if (lowerTag.length() >= 2) {
                lowerTag = lowerTag.substring(0, 2);
            }
            needle = lowerTag + ":";
            idx = lowerRaw.indexOf(needle);
        }
        if (idx == -1) {
            return "";
        }
        String sub = raw.substring(idx + needle.length());
        int end = sub.toLowerCase(java.util.Locale.ROOT).indexOf("<eop>");
        return (end != -1 ? sub.substring(0, end) : sub).trim();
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

    @SuppressWarnings("unused")
    @Test
    public void stoppingBeforeSpeechIsHeardKeepsTheRecording() {
        FakeOkiFlag flag = new FakeOkiFlag(RamblerFlagRuntime.KEEP_EARLY_STOP_FLAG, Boolean.FALSE);
        boolean before = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        try {
            RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
            flag.recompute();
            assertEquals(Boolean.TRUE, flag.resolved);
            RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = false;
            flag.recompute();
            assertEquals(Boolean.FALSE, flag.resolved);
        } finally {
            RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = before;
        }
    }

    @Test
    public void flagCheckReadsTheValueInUseAndNotTheDefault() {
        String before = RamblerDynamicConfig.FLAG_VALUE_METHOD;
        String name = RamblerBaseFeatures.AGENTIC_DICTATION_FLAG;
        FakeOkiFlag flag = new FakeOkiFlag(name, Boolean.FALSE);
        try {
            flag.recompute();
            flag.resolved = Boolean.TRUE; // GboardWu turned it on
            RamblerDynamicConfig.FLAG_VALUE_METHOD = "valueInUse";
            assertEquals(Boolean.TRUE, RamblerFlagRuntime.readBooleanFlag(name));
            RamblerDynamicConfig.FLAG_VALUE_METHOD = "";
            assertNull(RamblerFlagRuntime.readBooleanFlag(name));
        } finally {
            RamblerDynamicConfig.FLAG_VALUE_METHOD = before;
        }
    }

    /** Same shape as Gboard's own flag interface: three getters that look alike. */
    public interface FakeFlagGetters {
        Object defaultValue();

        Object overrideValue();

        Object valueInUse();
    }

    private static final class FakeOkiFlag implements FakeFlagGetters {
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

        @Override
        public Object defaultValue() {
            return rawValue;
        }

        @Override
        public Object overrideValue() {
            return null;
        }

        @Override
        public Object valueInUse() {
            return resolved;
        }
    }

    private static final class RecordingCanvas extends Canvas {
        int circleCount;
        int clipCount;
        int greenDominantDots;
        int redDominantDots;
        double sumY;

        float averageY() {
            return circleCount > 0 ? (float) (sumY / circleCount) : 0.0f;
        }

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
                sumY += cy;
                int r = Color.red(color);
                int g = Color.green(color);
                int b = Color.blue(color);
                if (g > r && g > b) {
                    greenDominantDots++;
                }
                if (r > g && r > b) {
                    redDominantDots++;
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

    @Test
    public void materialYouPaletteAndUiKitPrimitivesRenderCleanly() {
        Context context = RuntimeEnvironment.getApplication();

        RamblerWaveformDialogs.Palette dynamicPal = RamblerWaveformDialogs.palette(context);
        assertTrue(Color.alpha(dynamicPal.background) == 255);
        assertTrue(Color.alpha(dynamicPal.primary) == 255);
        assertTrue(Color.alpha(dynamicPal.accent) == 255);
        assertTrue(Color.alpha(dynamicPal.onAccent) == 255);

        RamblerWaveformDialogs.Palette darkFallback = RamblerWaveformDialogs.staticPalette(true);
        RamblerWaveformDialogs.Palette lightFallback = RamblerWaveformDialogs.staticPalette(false);
        assertTrue(darkFallback.isDark);
        assertFalse(lightFallback.isDark);
        assertTrue(darkFallback.background != lightFallback.background);

        // Custom Material 3 PillSwitchView
        RamblerUiKit.PillSwitchView pillSwitch = new RamblerUiKit.PillSwitchView(context);
        int[] changeCount = {0};
        boolean[] lastState = {false};
        pillSwitch.setCheckedSilent(false);
        pillSwitch.setOnCheckedChangeListener((view, checked) -> {
            changeCount[0]++;
            lastState[0] = checked;
        });
        pillSwitch.setCheckedSilent(true);
        assertEquals(0, changeCount[0]);
        assertTrue(pillSwitch.isChecked());

        pillSwitch.performClick();
        assertEquals(1, changeCount[0]);
        assertFalse(lastState[0]);
        assertFalse(pillSwitch.isChecked());

        pillSwitch.measure(
                android.view.View.MeasureSpec.makeMeasureSpec(200, android.view.View.MeasureSpec.AT_MOST),
                android.view.View.MeasureSpec.makeMeasureSpec(100, android.view.View.MeasureSpec.AT_MOST));
        pillSwitch.layout(0, 0, pillSwitch.getMeasuredWidth(), pillSwitch.getMeasuredHeight());
        Bitmap swBmp = Bitmap.createBitmap(
                Math.max(1, pillSwitch.getMeasuredWidth()),
                Math.max(1, pillSwitch.getMeasuredHeight()),
                Bitmap.Config.ARGB_8888);
        pillSwitch.draw(new Canvas(swBmp));

        // M3 Expressive grouped card corner assignment across dynamic visibility
        android.widget.LinearLayout group = RamblerUiKit.createCardGroup(context, false);
        android.view.View v1 = new android.view.View(context);
        android.view.View v2 = new android.view.View(context);
        android.view.View v3 = new android.view.View(context);
        group.addView(v1, new android.widget.LinearLayout.LayoutParams(-1, -2));
        group.addView(v2, new android.widget.LinearLayout.LayoutParams(-1, -2));
        group.addView(v3, new android.widget.LinearLayout.LayoutParams(-1, -2));
        RamblerUiKit.updateGroupCorners(context, group);
        assertEquals(RamblerUiKit.CardPosition.TOP, RamblerUiKit.getCardPosition(v1));
        assertEquals(RamblerUiKit.CardPosition.MIDDLE, RamblerUiKit.getCardPosition(v2));
        assertEquals(RamblerUiKit.CardPosition.BOTTOM, RamblerUiKit.getCardPosition(v3));

        v2.setVisibility(android.view.View.GONE);
        v3.setVisibility(android.view.View.GONE);
        RamblerUiKit.updateGroupCorners(context, group);
        assertEquals(RamblerUiKit.CardPosition.SINGLE, RamblerUiKit.getCardPosition(v1));

        // Every procedural VectorIconView draws cleanly
        Bitmap iconBmp = Bitmap.createBitmap(48, 48, Bitmap.Config.ARGB_8888);
        Canvas iconCanvas = new Canvas(iconBmp);
        for (RamblerUiKit.IconType type : RamblerUiKit.IconType.values()) {
            RamblerUiKit.VectorIconView icon =
                    new RamblerUiKit.VectorIconView(context, type, dynamicPal.accent);
            icon.layout(0, 0, 48, 48);
            icon.draw(iconCanvas);
        }
    }

    @Test
    public void behaviorSectionNoFlickerInPlaceTogglesAndInlineChoiceChips() {
        setAllFeatureFlagsForUiTest(true);
        Context appCtx = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.writeDictationSoundsEnabled(appCtx, false);
        RamblerEnhancementsSettings.writeDictationSoundsStyle(
                appCtx, RamblerEnhancementsSettings.SOUND_STYLE_SOFT);
        RamblerEnhancementsSettings.writeDictationSoundsVolume(
                appCtx, RamblerEnhancementsSettings.SOUND_VOLUME_SUBTLE);
        RamblerEnhancementsSettings.writeSpacebarLongPressRamblerEnabled(appCtx, false);
        RamblerEnhancementsSettings.writeSpacebarLongPressMode(
                appCtx, RamblerEnhancementsSettings.SPACEBAR_MODE_HYBRID);

        java.util.List<String> playedCues = new java.util.ArrayList<String>();
        RamblerDictationSounds.setRingerModeOverrideForTesting(AudioManager.RINGER_MODE_NORMAL);
        RamblerDictationSounds.setPlayerOverrideForTesting((style, cue, gain, pcm) ->
                playedCues.add(style + ":" + cue.name()));

        android.content.Intent intent = new android.content.Intent(
                appCtx, RamblerEnhancementsActivity.class);
        intent.putExtra(
                RamblerEnhancementsActivity.EXTRA_SECTION,
                RamblerEnhancementsActivity.SECTION_BEHAVIOR);
        org.robolectric.android.controller.ActivityController<RamblerEnhancementsActivity> ctrl =
                org.robolectric.Robolectric.buildActivity(RamblerEnhancementsActivity.class, intent)
                        .setup();
        RamblerEnhancementsActivity activity = ctrl.get();

        android.view.View soundsRowBefore = activity.findRegisteredRowForTesting("dictation_sounds");
        android.view.View soundStyleRow = activity.findRegisteredRowForTesting("sound_style");
        android.view.View soundVolumeRow = activity.findRegisteredRowForTesting("sound_volume");
        android.view.View headphonesRow = activity.findRegisteredRowForTesting("headphones_only");
        assertEquals(android.view.View.GONE, soundStyleRow.getVisibility());
        assertEquals(android.view.View.GONE, soundVolumeRow.getVisibility());
        assertEquals(android.view.View.GONE, headphonesRow.getVisibility());

        // Toggle Dictation sounds ON in place -> NO view hierarchy teardown!
        RamblerUiKit.PillSwitchView soundsSwitch =
                soundsRowBefore.findViewWithTag("switch_dictation_sounds");
        soundsSwitch.performClick();
        assertTrue(RamblerEnhancementsSettings.readDictationSoundsEnabled(appCtx));
        assertTrue(
                "Toggling Dictation sounds must update in place without recreating rows",
                soundsRowBefore == activity.findRegisteredRowForTesting("dictation_sounds"));
        assertEquals(android.view.View.VISIBLE, soundStyleRow.getVisibility());
        assertEquals(android.view.View.VISIBLE, soundVolumeRow.getVisibility());
        assertEquals(android.view.View.VISIBLE, headphonesRow.getVisibility());
        assertTrue(playedCues.contains("soft:START"));

        // Tap inline "Thock" style chip -> saves immediately & plays Start cue
        playedCues.clear();
        android.view.View thockChip = findViewWithText(soundStyleRow, "Thock");
        assertTrue(thockChip != null);
        ((android.view.View) thockChip.getParent()).performClick();
        assertEquals(
                RamblerEnhancementsSettings.SOUND_STYLE_THOCK,
                RamblerEnhancementsSettings.readDictationSoundsStyle(appCtx));
        assertTrue(playedCues.contains("thock:START"));

        // Tap inline "▶ Commit" preview pill -> plays Commit (DONE) cue
        playedCues.clear();
        android.view.View commitBtn = soundStyleRow.findViewWithTag("sound_style_commit_preview");
        assertTrue(commitBtn != null);
        commitBtn.performClick();
        assertTrue(playedCues.contains("thock:DONE"));

        // Tap inline "Crisp" sound volume chip -> maps to SOUND_VOLUME_LOUD and previews
        playedCues.clear();
        android.view.View crispChip = findViewWithText(soundVolumeRow, "Crisp");
        assertTrue(crispChip != null);
        ((android.view.View) crispChip.getParent()).performClick();
        assertEquals(
                RamblerEnhancementsSettings.SOUND_VOLUME_LOUD,
                RamblerEnhancementsSettings.readDictationSoundsVolume(appCtx));
        assertTrue(playedCues.contains("thock:START"));

        // Toggle Long-press spacebar ON in place, then pick inline "Hold" chip
        android.view.View spacebarRow = activity.findRegisteredRowForTesting("spacebar_long_press");
        android.view.View spacebarModeRow = activity.findRegisteredRowForTesting("spacebar_mode");
        assertEquals(android.view.View.GONE, spacebarModeRow.getVisibility());
        spacebarRow.performClick();
        assertTrue(RamblerEnhancementsSettings.readSpacebarLongPressRamblerEnabled(appCtx));
        assertEquals(android.view.View.VISIBLE, spacebarModeRow.getVisibility());
        android.view.View holdChip = findViewWithText(spacebarModeRow, "Hold");
        assertTrue(holdChip != null);
        ((android.view.View) holdChip.getParent()).performClick();
        assertEquals(
                RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD,
                RamblerEnhancementsSettings.readSpacebarLongPressMode(appCtx));

        // Toggle Dictation sounds OFF in place -> dependent rows collapse cleanly
        soundsSwitch.performClick();
        assertFalse(RamblerEnhancementsSettings.readDictationSoundsEnabled(appCtx));
        assertEquals(android.view.View.GONE, soundStyleRow.getVisibility());
        assertEquals(android.view.View.GONE, soundVolumeRow.getVisibility());
        assertEquals(android.view.View.GONE, headphonesRow.getVisibility());

        ctrl.pause().stop().destroy();
    }

    @Test
    public void waveformSectionSegmentedPreviewCommitStageAndOneTapPresets() {
        setAllFeatureFlagsForUiTest(true);
        RamblerWaveformPreviewView.disableAutoTickForTesting = true;
        Context appCtx = RuntimeEnvironment.getApplication();
        RamblerWaveformSettings.writePreset(
                appCtx, RamblerSettingsCatalog.findPresetById("hex_pearl").snapshot);

        android.content.Intent intent = new android.content.Intent(
                appCtx, RamblerEnhancementsActivity.class);
        intent.putExtra(
                RamblerEnhancementsActivity.EXTRA_SECTION,
                RamblerEnhancementsActivity.SECTION_WAVEFORM);
        org.robolectric.android.controller.ActivityController<RamblerEnhancementsActivity> ctrl =
                org.robolectric.Robolectric.buildActivity(RamblerEnhancementsActivity.class, intent)
                        .setup();
        RamblerEnhancementsActivity activity = ctrl.get();

        android.widget.LinearLayout content = activity.getContentContainerForTesting();
        RamblerWaveformPreviewView previewBefore = content.findViewWithTag("waveform_live_preview");
        android.view.View segmentBar = content.findViewWithTag("waveform_stage_segment");
        assertTrue(previewBefore != null && segmentBar != null);
        assertEquals(HexDotScopeSimulation.Stage.RECORDING, previewBefore.getPreviewStage());

        // Tap Processing and Commit segments -> keeps same preview instance alive!
        findViewWithText(segmentBar, "Processing").performClick();
        assertTrue(previewBefore == content.findViewWithTag("waveform_live_preview"));
        assertEquals(HexDotScopeSimulation.Stage.PROCESSING, previewBefore.getPreviewStage());

        findViewWithText(segmentBar, "Done").performClick();
        assertTrue(previewBefore == content.findViewWithTag("waveform_live_preview"));
        assertEquals(HexDotScopeSimulation.Stage.DONE, previewBefore.getPreviewStage());

        // Verify Commit Sweep preview draws cleanly across frames
        previewBefore.layout(0, 0, 600, 120);
        Bitmap bmp = Bitmap.createBitmap(600, 120, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        for (int i = 0; i < 6; i++) {
            previewBefore.draw(canvas);
        }

        // Tap "Ocean Glow" 1-tap preset -> updates snapshot & live preview in place
        android.view.View presetsCard = activity.findRegisteredRowForTesting("waveform_presets");
        android.view.View oceanText = findViewWithText(presetsCard, "Ocean Glow");
        assertTrue(oceanText != null);
        ((android.view.View) oceanText.getParent()).performClick();

        RamblerWaveformSettings.SettingsSnapshot afterOcean = RamblerWaveformSettings.snapshot(appCtx);
        assertEquals(RamblerWaveformSettings.PRESET_CYAN, afterOcean.getListeningColorValue());
        assertEquals(RamblerWaveformSettings.PRESET_AGENT_BLUE, afterOcean.getProcessingColorValue());
        assertEquals(RamblerWaveformSettings.PROCESSING_PULSE, afterOcean.getProcessingStyle());
        assertEquals(RamblerWaveformSettings.GLOW_LOOK_IOS_HALO, afterOcean.getGlowLook());
        assertEquals("ocean_glow", RamblerSettingsCatalog.findMatchingPresetId(afterOcean));
        assertTrue(previewBefore == content.findViewWithTag("waveform_live_preview"));

        // Tap "Neon Matrix" 1-tap preset -> applies Hex Android Wave + Emerald
        android.view.View neonText = findViewWithText(presetsCard, "Neon Matrix");
        assertTrue(neonText != null);
        ((android.view.View) neonText.getParent()).performClick();
        RamblerWaveformSettings.SettingsSnapshot afterNeon = RamblerWaveformSettings.snapshot(appCtx);
        assertEquals(RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE, afterNeon.getListeningStyle());
        assertEquals(RamblerWaveformSettings.PRESET_EMERALD, afterNeon.getListeningColorValue());
        assertEquals("neon_matrix", RamblerSettingsCatalog.findMatchingPresetId(afterNeon));

        ctrl.pause().stop().destroy();
    }

    @Test
    public void hubSettingsSearchDeepJumpAndTryRamblerSandboxWithSearchBarMode() {
        setAllFeatureFlagsForUiTest(true);
        Context appCtx = RuntimeEnvironment.getApplication();

        // Search catalog relevance checks
        assertFalse(RamblerSettingsCatalog.filterSettings("thock").isEmpty());
        assertEquals("sound_style", RamblerSettingsCatalog.filterSettings("thock").get(0).key);
        assertFalse(RamblerSettingsCatalog.filterSettings("ocean").isEmpty());
        assertEquals("waveform_presets", RamblerSettingsCatalog.filterSettings("ocean").get(0).key);
        assertFalse(RamblerSettingsCatalog.filterSettings("sandbox").isEmpty());
        assertEquals(
                RamblerSettingsCatalog.KEY_TRY_SANDBOX,
                RamblerSettingsCatalog.filterSettings("sandbox").get(0).key);

        org.robolectric.android.controller.ActivityController<RamblerEnhancementsActivity> hubCtrl =
                org.robolectric.Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup();
        RamblerEnhancementsActivity hub = hubCtrl.get();
        android.widget.LinearLayout content = hub.getContentContainerForTesting();

        android.widget.EditText searchInput = content.findViewWithTag("hub_search_input");
        android.view.View hubBody = content.findViewWithTag("hub_body_container");
        android.view.View searchResults = content.findViewWithTag("hub_search_results");
        assertEquals(android.view.View.VISIBLE, hubBody.getVisibility());
        assertEquals(android.view.View.GONE, searchResults.getVisibility());

        // Typing into Hub search bar filters in place
        searchInput.setText("spacebar");
        assertEquals(android.view.View.GONE, hubBody.getVisibility());
        assertEquals(android.view.View.VISIBLE, searchResults.getVisibility());
        assertTrue(findViewWithText(searchResults, "Space bar mode") != null);

        // Clearing search returns cleanly to Hub body
        searchInput.setText("");
        assertEquals(android.view.View.VISIBLE, hubBody.getVisibility());
        assertEquals(android.view.View.GONE, searchResults.getVisibility());

        // Collapsible "Try Rambler here" sandbox + Search bar mode toggle
        android.view.View sandboxHeader = content.findViewWithTag("try_sandbox_header");
        android.view.View sandboxBody = content.findViewWithTag("try_sandbox_body");
        android.widget.EditText sandboxInput = content.findViewWithTag("try_sandbox_input");
        android.view.View searchModeToggle = content.findViewWithTag("try_sandbox_search_mode_toggle");
        android.widget.TextView feedbackView = content.findViewWithTag("try_sandbox_feedback");
        android.view.View clearBtn = content.findViewWithTag("try_sandbox_clear");

        assertEquals(android.view.View.GONE, sandboxBody.getVisibility());
        sandboxHeader.performClick();
        assertEquals(android.view.View.VISIBLE, sandboxBody.getVisibility());

        // Multi-line draft text flattens cleanly when switching into Search bar mode
        sandboxInput.setText("weather\nin tokyo");
        searchModeToggle.performClick();
        assertEquals("weather in tokyo", sandboxInput.getText().toString());
        android.view.inputmethod.EditorInfo outAttrs = new android.view.inputmethod.EditorInfo();
        sandboxInput.onCreateInputConnection(outAttrs);
        assertEquals(
                android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH,
                outAttrs.imeOptions & android.view.inputmethod.EditorInfo.IME_MASK_ACTION);
        assertTrue(RamblerTextPipeline.isSearchBarField(outAttrs));

        sandboxInput.onEditorAction(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        assertEquals(android.view.View.VISIBLE, feedbackView.getVisibility());
        assertTrue(feedbackView.getText().toString().contains("weather in tokyo"));

        clearBtn.performClick();
        assertEquals("", sandboxInput.getText().toString());
        assertEquals(android.view.View.GONE, feedbackView.getVisibility());
        hubCtrl.pause().stop().destroy();

        // Deep-jump fallback highlight: jump to sound_style while sounds are OFF -> highlights dictation_sounds
        RamblerEnhancementsSettings.writeDictationSoundsEnabled(appCtx, false);
        android.content.Intent deepIntent = new android.content.Intent(
                appCtx, RamblerEnhancementsActivity.class);
        deepIntent.putExtra(
                RamblerEnhancementsActivity.EXTRA_SECTION,
                RamblerEnhancementsActivity.SECTION_BEHAVIOR);
        deepIntent.putExtra(RamblerEnhancementsActivity.EXTRA_HIGHLIGHT_KEY, "sound_style");
        deepIntent.putExtra(
                RamblerEnhancementsActivity.EXTRA_FALLBACK_HIGHLIGHT_KEY, "dictation_sounds");
        org.robolectric.android.controller.ActivityController<RamblerEnhancementsActivity> deepCtrl =
                org.robolectric.Robolectric.buildActivity(RamblerEnhancementsActivity.class, deepIntent)
                        .setup();
        RamblerEnhancementsActivity deepAct = deepCtrl.get();
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).runOneTask();
        android.view.View fallbackRow = deepAct.findRegisteredRowForTesting("dictation_sounds");
        assertTrue(fallbackRow.isSelected());
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
                .idleFor(java.time.Duration.ofMillis(2000));
        assertFalse(fallbackRow.isSelected());
        deepCtrl.pause().stop().destroy();
    }

    @Test
    public void historyListPillTouchTargetsAndUndoDeleteRestoration() {
        setAllFeatureFlagsForUiTest(true);
        Context appCtx = RuntimeEnvironment.getApplication();
        RamblerTextPipeline.clearHistory(appCtx);
        RamblerTextPipeline.recordHistory(appCtx, "com.example.one", "First dictated line", 1000L);
        RamblerTextPipeline.recordHistory(appCtx, "com.example.two", "Second dictated line", 5000L);
        RamblerTextPipeline.recordHistory(appCtx, "com.example.three", "Third dictated line", 9000L);
        assertEquals(3, RamblerTextPipeline.readHistory(appCtx).size());

        android.content.Intent intent = new android.content.Intent(
                appCtx, RamblerEnhancementsActivity.class);
        intent.putExtra(
                RamblerEnhancementsActivity.EXTRA_SECTION,
                RamblerEnhancementsActivity.SECTION_HISTORY_LIST);
        org.robolectric.android.controller.ActivityController<RamblerEnhancementsActivity> ctrl =
                org.robolectric.Robolectric.buildActivity(RamblerEnhancementsActivity.class, intent)
                        .setup();
        RamblerEnhancementsActivity activity = ctrl.get();
        android.widget.LinearLayout content = activity.getContentContainerForTesting();

        android.view.View listBox = content.findViewWithTag("history_list_box");
        android.view.View fixBtn = listBox.findViewWithTag("history_fix_btn");
        android.view.View delBtn = listBox.findViewWithTag("history_delete_btn");
        android.view.View undoBanner = content.findViewWithTag("history_undo_banner");
        android.view.View undoBtn = content.findViewWithTag("history_undo_button");

        int minTouchPx = RamblerWaveformDialogs.dp(activity, 36);
        assertTrue("Fix & learn pill must be >= 36dp tall", fixBtn.getMinimumHeight() >= minTouchPx);
        assertTrue("Delete pill must be >= 36dp tall", delBtn.getMinimumHeight() >= minTouchPx);
        assertEquals(android.view.View.GONE, undoBanner.getVisibility());

        // Delete top entry -> persists deletion and reveals inline Undo banner
        delBtn.performClick();
        assertEquals(2, RamblerTextPipeline.readHistory(appCtx).size());
        assertEquals(android.view.View.VISIBLE, undoBanner.getVisibility());

        // Tap Undo -> restores exact deleted entry at original top position
        undoBtn.performClick();
        assertEquals(android.view.View.GONE, undoBanner.getVisibility());
        List<RamblerTextPipeline.HistoryEntry> restored = RamblerTextPipeline.readHistory(appCtx);
        assertEquals(3, restored.size());
        assertEquals("Third dictated line", restored.get(0).text);
        assertEquals("com.example.three", restored.get(0).packageName);

        ctrl.pause().stop().destroy();
    }

    static void setAllFeatureFlagsForUiTest(boolean enabled) {
        RamblerDynamicConfig.FEATURE_WAVEFORM = enabled;
        RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS = enabled;
        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = enabled;
        RamblerDynamicConfig.FEATURE_CONTACT_NAMES = enabled;
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = enabled;
        RamblerDynamicConfig.FEATURE_APP_CONTEXT = enabled;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = enabled;
        RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON = enabled;
    }

    @Test
    public void starterTemplatesAutoUpdateSwitchingModesPreserveCustomValuesAndTrackActiveChip() {
        setAllFeatureFlagsForUiTest(true);
        Context appCtx = RuntimeEnvironment.getApplication();
        android.content.Intent intent = new android.content.Intent(
                appCtx, RamblerEnhancementsActivity.class);
        intent.putExtra(
                RamblerEnhancementsActivity.EXTRA_SECTION,
                RamblerEnhancementsActivity.SECTION_CUSTOM_INSTRUCTIONS);
        org.robolectric.android.controller.ActivityController<RamblerEnhancementsActivity> ctrl =
                org.robolectric.Robolectric.buildActivity(RamblerEnhancementsActivity.class, intent)
                        .setup();
        RamblerEnhancementsActivity activity = ctrl.get();

        // 1. Default custom instruction starter templates: active chip tracks selection and clears on edit
        activity.findRegisteredRowForTesting("default_instruction").performClick();
        android.app.AlertDialog defDialog =
                org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();
        assertTrue(defDialog != null && defDialog.isShowing());
        android.view.View defRoot = defDialog.getWindow().getDecorView();
        android.view.View britishChip = findViewWithText(defRoot, "British English");
        android.view.View bulletChip = findViewWithText(defRoot, "Bullet notes");
        assertTrue(britishChip != null && bulletChip != null);
        assertFalse(britishChip.isSelected());
        assertFalse(bulletChip.isSelected());
        britishChip.performClick();
        android.widget.EditText defInput = findFirstEditText(defRoot);
        assertTrue(defInput.getText().toString().contains("British English"));
        assertTrue(britishChip.isSelected());
        assertFalse(bulletChip.isSelected());
        bulletChip.performClick();
        assertTrue(defInput.getText().toString().contains("bullet points"));
        assertFalse(britishChip.isSelected());
        assertTrue(bulletChip.isSelected());
        defInput.setText("My custom prompt");
        assertFalse(bulletChip.isSelected());
        defDialog.dismiss();

        // 2. Per-App rule editor: Rule name auto-updates across template switches, preserves custom names
        RamblerAppRuleDialogs.showRuleEditorDialog(
                activity,
                null,
                "",
                "",
                Collections.<RamblerCustomInstructionRules.AppEntry>emptyList(),
                Collections.<String, String>emptyMap(),
                rule -> {},
                null);
        android.app.AlertDialog ruleDialog =
                org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();
        assertTrue(ruleDialog != null && ruleDialog.isShowing());
        android.view.View ruleRoot = ruleDialog.getWindow().getDecorView();
        java.util.List<android.widget.EditText> ruleEdits = findAllEditTexts(ruleRoot);
        assertTrue(ruleEdits.size() >= 2);
        android.widget.EditText ruleNameInput = ruleEdits.get(0);
        android.widget.EditText ruleInstrInput = ruleEdits.get(1);

        android.view.View casualChip = findViewWithText(ruleRoot, "Casual chat");
        android.view.View workChip = findViewWithText(ruleRoot, "Work email");
        android.view.View techChip = findViewWithText(ruleRoot, "Technical");
        android.view.View notesChip = findViewWithText(ruleRoot, "Bullet notes");
        android.view.View cleanChip = findViewWithText(ruleRoot, "Clean & concise");
        assertFalse(casualChip.isSelected());

        casualChip.performClick();
        assertEquals("Casual chat", ruleNameInput.getText().toString());
        assertTrue(ruleInstrInput.getText().toString().contains("conversational"));
        assertTrue(casualChip.isSelected());
        assertFalse(workChip.isSelected());

        // Switching starter templates must auto-update Rule name (reproduces reported bug)
        workChip.performClick();
        assertEquals("Work email", ruleNameInput.getText().toString());
        assertTrue(ruleInstrInput.getText().toString().contains("professional prose"));
        assertFalse(casualChip.isSelected());
        assertTrue(workChip.isSelected());

        techChip.performClick();
        assertEquals("Technical", ruleNameInput.getText().toString());
        assertTrue(techChip.isSelected());
        assertFalse(workChip.isSelected());

        // User-typed custom Rule name must be preserved when switching templates
        ruleNameInput.setText("Slack team");
        notesChip.performClick();
        assertEquals("Slack team", ruleNameInput.getText().toString());
        assertTrue(ruleInstrInput.getText().toString().contains("bullet points"));
        assertTrue(notesChip.isSelected());

        // Manual edit to instruction clears active template chip selection
        ruleInstrInput.setText("Custom Slack style");
        assertFalse(notesChip.isSelected());

        // Clearing Rule name re-enables auto-fill on next template tap
        ruleNameInput.setText("");
        cleanChip.performClick();
        assertEquals("Clean & concise", ruleNameInput.getText().toString());
        assertTrue(cleanChip.isSelected());
        ruleDialog.dismiss();

        // 3. Per-Language rule editor: switching language templates updates tag; switching to generic restores prior tag
        RamblerAppRuleDialogs.showLocaleRuleEditorDialog(activity, null, rule -> {}, null);
        android.app.AlertDialog localeDialog =
                org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();
        assertTrue(localeDialog != null && localeDialog.isShowing());
        android.view.View localeRoot = localeDialog.getWindow().getDecorView();
        java.util.List<android.widget.EditText> localeEdits = findAllEditTexts(localeRoot);
        assertTrue(localeEdits.size() >= 2);
        android.view.View ukLocaleChip = findViewWithText(localeRoot, "British English");
        android.view.View esLocaleChip = findViewWithText(localeRoot, "Spanish (casual)");
        android.view.View genericLocaleChip = findViewWithText(localeRoot, "Clean & concise");

        ukLocaleChip.performClick();
        assertEquals("en-gb", localeEdits.get(0).getText().toString());
        assertTrue(ukLocaleChip.isSelected());

        esLocaleChip.performClick();
        assertEquals("es", localeEdits.get(0).getText().toString());
        assertTrue(localeEdits.get(1).getText().toString().contains("español"));
        assertFalse(ukLocaleChip.isSelected());
        assertTrue(esLocaleChip.isSelected());

        // Switching from Spanish to language-neutral Clean & concise clears auto-filled "es" back to ""
        genericLocaleChip.performClick();
        assertEquals("", localeEdits.get(0).getText().toString());
        assertTrue(genericLocaleChip.isSelected());

        // User-entered locale tag is kept when tapping Clean & concise
        localeEdits.get(0).setText("ja");
        genericLocaleChip.performClick();
        assertEquals("ja", localeEdits.get(0).getText().toString());
        localeDialog.dismiss();

        // Editing existing locale rule restores original tag if user browses a language template then switches to Clean & concise
        RamblerAppRuleDialogs.showLocaleRuleEditorDialog(
                activity,
                new RamblerCustomInstructionRules.LocaleRule("ja", "Existing Japanese prompt", true),
                rule -> {},
                null);
        android.app.AlertDialog editLocaleDialog =
                org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();
        android.view.View editLocaleRoot = editLocaleDialog.getWindow().getDecorView();
        java.util.List<android.widget.EditText> editLocaleEdits = findAllEditTexts(editLocaleRoot);
        findViewWithText(editLocaleRoot, "German (formal)").performClick();
        assertEquals("de", editLocaleEdits.get(0).getText().toString());
        findViewWithText(editLocaleRoot, "Clean & concise").performClick();
        assertEquals("ja", editLocaleEdits.get(0).getText().toString());
        editLocaleDialog.dismiss();

        // 4. Snippet editor: switching templates updates trigger & expansion, preserves custom trigger
        RamblerProductivityDialogs.showSnippetEditorDialog(activity, null, rule -> {}, null);
        android.app.AlertDialog snipDialog =
                org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();
        assertTrue(snipDialog != null && snipDialog.isShowing());
        android.view.View snipRoot = snipDialog.getWindow().getDecorView();
        java.util.List<android.widget.EditText> snipEdits = findAllEditTexts(snipRoot);
        assertTrue(snipEdits.size() >= 2);
        android.view.View calChip = findViewWithText(snipRoot, "Calendar link");
        android.view.View phoneChip = findViewWithText(snipRoot, "Phone");
        android.view.View emailChip = findViewWithText(snipRoot, "Email");

        calChip.performClick();
        assertEquals("my calendar", snipEdits.get(0).getText().toString());
        assertTrue(snipEdits.get(1).getText().toString().startsWith("https://"));
        assertTrue(calChip.isSelected());

        phoneChip.performClick();
        assertEquals("my phone", snipEdits.get(0).getText().toString());
        assertTrue(snipEdits.get(1).getText().toString().contains("555"));
        assertFalse(calChip.isSelected());
        assertTrue(phoneChip.isSelected());

        // Custom spoken trigger must not be clobbered when picking a starter expansion template
        snipEdits.get(0).setText("work email");
        emailChip.performClick();
        assertEquals("work email", snipEdits.get(0).getText().toString());
        assertEquals("name@example.com", snipEdits.get(1).getText().toString());
        assertTrue(emailChip.isSelected());
        snipEdits.get(1).setText("custom@company.com");
        assertFalse(emailChip.isSelected());
        snipDialog.dismiss();

        ctrl.pause().stop().destroy();
    }

    private static android.view.View findViewWithText(android.view.View root, String text) {
        if (root == null || text == null) {
            return null;
        }
        if (root instanceof android.widget.TextView) {
            CharSequence cs = ((android.widget.TextView) root).getText();
            if (cs != null && text.equals(cs.toString())) {
                return root;
            }
        }
        if (root instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                android.view.View found = findViewWithText(vg.getChildAt(i), text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static android.widget.EditText findFirstEditText(android.view.View root) {
        java.util.List<android.widget.EditText> all = findAllEditTexts(root);
        return all.isEmpty() ? null : all.get(0);
    }

    private static java.util.List<android.widget.EditText> findAllEditTexts(android.view.View root) {
        java.util.List<android.widget.EditText> out = new java.util.ArrayList<android.widget.EditText>();
        collectEditTexts(root, out);
        return out;
    }

    private static void collectEditTexts(
            android.view.View node, java.util.List<android.widget.EditText> out) {
        if (node == null) {
            return;
        }
        if (node instanceof android.widget.EditText) {
            out.add((android.widget.EditText) node);
            return;
        }
        if (node instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectEditTexts(vg.getChildAt(i), out);
            }
        }
    }

    @Test
    public void voiceTypingEntryVisibilityTracksRamblerVsStandardSelection() {
        RamblerDynamicConfig.PREF_KEY_FIELD = "r";
        RamblerDynamicConfig.PREF_SET_VISIBLE_METHOD = "W";

        FakeVoicePreferenceGroup screen = new FakeVoicePreferenceGroup(null, "voice_screen");
        FakeVoicePreferenceGroup modeCategory = new FakeVoicePreferenceGroup(screen, "voice_mode_cat");
        FakeVoiceTwoStatePref jetsonPref =
                new FakeVoiceTwoStatePref(modeCategory, RamblerPreferenceLauncher.KEY_DICTATION_TYPE_JETSON, false);
        FakeVoiceTwoStatePref traditionalPref =
                new FakeVoiceTwoStatePref(modeCategory, "dictation_type_traditional", true);
        modeCategory.children.add(jetsonPref);
        modeCategory.children.add(traditionalPref);

        FakeVoicePreferenceGroup entryCategory = new FakeVoicePreferenceGroup(
                screen, RamblerPreferenceLauncher.KEY_VOICE_ENTRY_CATEGORY);
        FakeVoiceTwoStatePref entryPref = new FakeVoiceTwoStatePref(
                entryCategory, RamblerPreferenceLauncher.KEY_VOICE_ENTRY_PREFERENCE, false);
        entryCategory.children.add(entryPref);

        screen.children.add(modeCategory);
        screen.children.add(entryCategory);
        FakeVoiceSettingsFragment fragment = new FakeVoiceSettingsFragment(screen);

        // Initial unified layout load with Standard selected -> Rambler Enhancements entry hides.
        assertTrue(entryCategory.visible);
        assertTrue(entryPref.visible);
        RamblerPreferenceLauncher.syncVoiceSettingsVisibilityFromFragment(fragment);
        assertFalse(entryCategory.visible);
        assertFalse(entryPref.visible);

        // User selects Rambler -> Rambler Enhancements entry appears immediately.
        jetsonPref.checked = true;
        traditionalPref.checked = false;
        RamblerPreferenceLauncher.syncVoiceSettingsVisibilityFromSelector(true, jetsonPref);
        assertTrue(entryCategory.visible);
        assertTrue(entryPref.visible);

        // User switches back to Standard -> Rambler Enhancements entry disappears automatically.
        jetsonPref.checked = false;
        traditionalPref.checked = true;
        RamblerPreferenceLauncher.syncVoiceSettingsVisibilityFromSelector(false, jetsonPref);
        assertFalse(entryCategory.visible);
        assertFalse(entryPref.visible);

        // Re-opening Voice typing while Rambler is selected restores visibility on initial setup.
        jetsonPref.checked = true;
        RamblerPreferenceLauncher.syncVoiceSettingsVisibilityFromFragment(fragment);
        assertTrue(entryCategory.visible);
        assertTrue(entryPref.visible);
    }

    @Test
    public void patchesHostBridgeInjectsTopSectionOnRootHidesOnSubpageAndSearchAndLaunchesHub() {
        Application app = RuntimeEnvironment.getApplication();
        // Idempotent lifecycle registration on Application startup.
        RamblerPatchesHostBridge.install(app);
        RamblerPatchesHostBridge.install(app);

        org.robolectric.android.controller.ActivityController<FakePatchesHostActivity> ctrl =
                org.robolectric.Robolectric.buildActivity(FakePatchesHostActivity.class).setup();
        FakePatchesHostActivity host = ctrl.get();

        android.widget.TextView featuresSection = new android.widget.TextView(host);
        featuresSection.setText("Features");
        host.panelContainer.addView(featuresSection);

        assertTrue(RamblerPatchesHostBridge.attachToPatchesActivity(host));
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();

        // Top section is injected at index 0 above GboardWu's Features section.
        assertEquals(2, host.panelContainer.getChildCount());
        android.view.View topSection = host.panelContainer.getChildAt(0);
        assertEquals(RamblerPatchesHostBridge.TOP_SECTION_TAG, topSection.getTag());
        assertTrue(findViewWithText(topSection, RamblerPatchesHostBridge.SECTION_TITLE) != null);
        assertTrue(findViewWithText(topSection, RamblerPatchesHostBridge.CARD_TITLE) != null);
        assertEquals(featuresSection, host.panelContainer.getChildAt(1));

        // Tapping the injected card launches RamblerEnhancementsActivity explicitly.
        android.view.View topCard = topSection.findViewWithTag(RamblerPatchesHostBridge.TOP_CARD_TAG);
        assertTrue(topCard != null);
        topCard.performClick();
        android.content.Intent launched = Shadows.shadowOf(host).getNextStartedActivity();
        assertTrue(launched != null);
        assertEquals(RamblerPreferenceLauncher.ACTION_OPEN_SETTINGS, launched.getAction());
        assertEquals(
                RamblerEnhancementsActivity.class.getName(),
                launched.getComponent().getClassName());

        // Navigating to a GboardWu feature subpage removes the root-only top section.
        host.rootScreen = false;
        host.panelContainer.removeAllViews();
        android.widget.TextView subpageView = new android.widget.TextView(host);
        subpageView.setText("Subpage");
        host.panelContainer.addView(subpageView);
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        assertEquals(1, host.panelContainer.getChildCount());
        assertNull(host.panelContainer.findViewWithTag(RamblerPatchesHostBridge.TOP_SECTION_TAG));

        // Opening search also keeps the top section hidden.
        host.rootScreen = true;
        host.searching = true;
        host.panelContainer.removeAllViews();
        android.widget.TextView searchView = new android.widget.TextView(host);
        searchView.setText("Search");
        host.panelContainer.addView(searchView);
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        assertEquals(1, host.panelContainer.getChildCount());
        assertNull(host.panelContainer.findViewWithTag(RamblerPatchesHostBridge.TOP_SECTION_TAG));

        // Returning to root screen re-injects our dedicated top section at index 0.
        host.rootScreen = true;
        host.searching = false;
        host.panelContainer.removeAllViews();
        host.panelContainer.addView(featuresSection);
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        assertEquals(2, host.panelContainer.getChildCount());
        assertEquals(
                RamblerPatchesHostBridge.TOP_SECTION_TAG,
                host.panelContainer.getChildAt(0).getTag());

        ctrl.pause().stop().destroy();
    }

    @Test
    public void hubScreenDisplaysAbotmakerSubtitleAndOpensGitHubAndXLinks() {
        setAllFeatureFlagsForUiTest(true);
        Context appCtx = RuntimeEnvironment.getApplication();

        org.robolectric.android.controller.ActivityController<RamblerEnhancementsActivity> hubCtrl =
                org.robolectric.Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup();
        RamblerEnhancementsActivity hub = hubCtrl.get();

        android.view.View decor = hub.getWindow().getDecorView();
        android.widget.TextView subtitleView = decor.findViewWithTag("topbar_subtitle");
        assertTrue("Hub top bar should display abotmaker patches subtitle", subtitleView != null);
        assertEquals(RamblerEnhancementsActivity.HUB_SUBTITLE, subtitleView.getText().toString());

        android.widget.LinearLayout content = hub.getContentContainerForTesting();
        android.view.ViewGroup hubBody = content.findViewWithTag("hub_body_container");
        assertEquals("Stats stay at the top of the main screen",
                "hub_stats_card", hubBody.getChildAt(0).getTag());
        android.view.ViewGroup statsCard = (android.view.ViewGroup) hubBody.getChildAt(0);
        android.view.View historyRow = statsCard.getChildAt(statsCard.getChildCount() - 1);
        assertEquals("stats_card_history_row", historyRow.getTag());
        historyRow.performClick();
        assertEquals(RamblerEnhancementsActivity.SECTION_HISTORY_LIST,
                Shadows.shadowOf(hub).getNextStartedActivity()
                        .getStringExtra(RamblerEnhancementsActivity.EXTRA_SECTION));
        assertTrue(findViewWithText(content, "Help") != null);
        android.view.View githubRow = content.findViewWithTag("hub_github_issues_row");
        android.view.View xRow = content.findViewWithTag("hub_x_follow_row");
        assertTrue(githubRow != null && xRow != null);
        assertTrue(findViewWithText(githubRow, "Issues & feedback on GitHub") != null);
        assertTrue(findViewWithText(xRow, "Follow me on X") != null);
        assertTrue(findViewWithText(xRow, "The best way to say thanks (@akhileshutup)") != null);

        githubRow.performClick();
        android.content.Intent githubIntent = Shadows.shadowOf(hub).getNextStartedActivity();
        assertTrue(githubIntent != null);
        assertEquals(android.content.Intent.ACTION_VIEW, githubIntent.getAction());
        assertEquals(
                android.net.Uri.parse(RamblerEnhancementsActivity.GITHUB_ISSUES_URL),
                githubIntent.getData());

        xRow.performClick();
        android.content.Intent xIntent = Shadows.shadowOf(hub).getNextStartedActivity();
        assertTrue(xIntent != null);
        assertEquals(android.content.Intent.ACTION_VIEW, xIntent.getAction());
        assertEquals(
                android.net.Uri.parse(RamblerEnhancementsActivity.X_PROFILE_URL),
                xIntent.getData());
        hubCtrl.pause().stop().destroy();

        // Sub-pages omit the Hub subtitle so section headers stay focused.
        android.content.Intent subIntent = new android.content.Intent(
                appCtx, RamblerEnhancementsActivity.class);
        subIntent.putExtra(
                RamblerEnhancementsActivity.EXTRA_SECTION,
                RamblerEnhancementsActivity.SECTION_WAVEFORM);
        RamblerWaveformPreviewView.disableAutoTickForTesting = true;
        org.robolectric.android.controller.ActivityController<RamblerEnhancementsActivity> subCtrl =
                org.robolectric.Robolectric.buildActivity(RamblerEnhancementsActivity.class, subIntent)
                        .setup();
        assertNull(subCtrl.get().getWindow().getDecorView().findViewWithTag("topbar_subtitle"));
        subCtrl.pause().stop().destroy();
    }

    @SuppressWarnings("unused")
    private static final class FakeVoicePreferenceGroup {
        final FakeVoicePreferenceGroup parent;
        final String r;
        final java.util.List<Object> children = new java.util.ArrayList<Object>();
        boolean visible = true;

        FakeVoicePreferenceGroup(FakeVoicePreferenceGroup parent, String key) {
            this.parent = parent;
            this.r = key;
        }

        public void W(boolean visible) {
            this.visible = visible;
        }
    }

    @SuppressWarnings("unused")
    private static final class FakeVoiceTwoStatePref {
        final FakeVoicePreferenceGroup parent;
        final String r;
        boolean checked;
        boolean visible = true;

        FakeVoiceTwoStatePref(FakeVoicePreferenceGroup parent, String key, boolean checked) {
            this.parent = parent;
            this.r = key;
            this.checked = checked;
        }

        public boolean isChecked() {
            return checked;
        }

        public void W(boolean visible) {
            this.visible = visible;
        }
    }

    @SuppressWarnings("unused")
    private static final class FakeVoiceSettingsFragment {
        private final FakeVoicePreferenceGroup screen;

        FakeVoiceSettingsFragment(FakeVoicePreferenceGroup screen) {
            this.screen = screen;
        }

        FakeVoicePreferenceGroup getPreferenceScreen() {
            return screen;
        }
    }

    @SuppressWarnings("unused")
    public static final class FakePatchesHostActivity extends android.app.Activity {
        android.widget.LinearLayout panelContainer;
        FakeHostPalette palette;
        boolean rootScreen = true;
        boolean searching = false;

        @Override
        protected void onCreate(android.os.Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            palette = new FakeHostPalette();
            panelContainer = new android.widget.LinearLayout(this);
            panelContainer.setOrientation(android.widget.LinearLayout.VERTICAL);
            setContentView(panelContainer);
        }

        private boolean isShowingRootScreen() {
            return rootScreen;
        }

        private boolean isSearching() {
            return searching;
        }
    }

    @SuppressWarnings("unused")
    private static final class FakeHostPalette {
        final int surface = 0xFF1E1F22;
        final int accent = 0xFF8AB4F8;
        final int accentContainer = 0xFF284777;
        final int onAccentContainer = 0xFFD6E3FF;
        final int textPrimary = 0xFFE8EAED;
        final int textSecondary = 0xFF9AA0A6;
    }

    @Test
    public void minimizeKeyboardButtonOverridesAlToolbarAndCursorFlagsAndRoundTripsBackup()
            throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        RamblerFlagRuntime.seedApplicationContext(app);

        // 1. When patch hook is inactive, interceptors pass stock/GboardWu values through untouched
        //    and the setting stays hidden from Hub search.
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON = false;
        assertTrue(RamblerFlagRuntime.overrideRamblerAlToolbar(true));
        assertFalse(RamblerFlagRuntime.overrideRamblerAlToolbar(false));
        assertTrue(RamblerFlagRuntime.overrideRamblerToolbarAtCursor(true));
        assertTrue(RamblerSettingsCatalog.filterSettings("minimize keyboard").stream()
                .noneMatch(item -> "minimize_keyboard_button".equals(item.key)));

        // 2. With no saved preference, enable the Rambler bar and its collapse control.
        RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON = true;
        RamblerDynamicConfig.FLAG_NAME_FIELD = "flagName";
        RamblerDynamicConfig.FLAG_RECOMPUTE_METHOD = "recompute";
        RamblerDynamicConfig.FLAG_NOTIFY_METHOD = "notifyListeners";
        assertTrue(RamblerEnhancementsSettings.readMinimizeKeyboardButtonEnabled(app));
        FakeOkiFlag jetsonToolbarFlag = new FakeOkiFlag(
                RamblerFlagRuntime.JETSON_IN_TOOLBAR_FLAG, Boolean.FALSE);
        assertFalse(RamblerFlagRuntime.overrideRamblerAlToolbar(true));
        assertFalse(RamblerFlagRuntime.overrideRamblerAlToolbar(false));
        assertFalse(RamblerFlagRuntime.overrideRamblerToolbarAtCursor(true));
        assertEquals(
                Boolean.TRUE,
                RamblerFlagRuntime.applyResolvedFlag(jetsonToolbarFlag, Boolean.FALSE));

        // 3. An explicit opt-out preserves the stock or GboardWu values.
        assertTrue(RamblerEnhancementsSettings.writeMinimizeKeyboardButtonEnabled(app, false));
        assertFalse(RamblerEnhancementsSettings.readMinimizeKeyboardButtonEnabled(app));
        assertTrue(RamblerFlagRuntime.overrideRamblerAlToolbar(true));
        assertFalse(RamblerFlagRuntime.overrideRamblerAlToolbar(false));
        assertTrue(RamblerFlagRuntime.overrideRamblerToolbarAtCursor(true));
        assertEquals(
                Boolean.FALSE,
                RamblerFlagRuntime.applyResolvedFlag(jetsonToolbarFlag, Boolean.FALSE));

        // 4. Search catalog & Dictation behavior screen expose the toggle row.
        assertTrue(RamblerSettingsCatalog.filterSettings("minimize keyboard").stream()
                .anyMatch(item -> "minimize_keyboard_button".equals(item.key)));
        android.content.Intent intent = new android.content.Intent(
                app, RamblerEnhancementsActivity.class);
        intent.putExtra(
                RamblerEnhancementsActivity.EXTRA_SECTION,
                RamblerEnhancementsActivity.SECTION_BEHAVIOR);
        org.robolectric.android.controller.ActivityController<RamblerEnhancementsActivity> ctrl =
                org.robolectric.Robolectric.buildActivity(RamblerEnhancementsActivity.class, intent)
                        .setup();
        assertTrue(ctrl.get().findRegisteredRowForTesting("minimize_keyboard_button") != null);

        // 5. JSON backup & restore preserves the explicit opt-out.
        String exported = RamblerBackupManager.exportJson(app);
        org.json.JSONObject exportedBehavior = new org.json.JSONObject(exported)
                .getJSONObject("behavior");
        assertFalse(exportedBehavior.getBoolean("minimizeKeyboardButton"));
        assertTrue(RamblerEnhancementsSettings.writeMinimizeKeyboardButtonEnabled(app, true));
        assertTrue(RamblerEnhancementsSettings.readMinimizeKeyboardButtonEnabled(app));
        assertFalse(RamblerFlagRuntime.overrideRamblerAlToolbar(true));

        RamblerBackupManager.ImportResult imported = RamblerBackupManager.importJson(app, exported);
        assertTrue(imported.success);
        assertFalse(RamblerEnhancementsSettings.readMinimizeKeyboardButtonEnabled(app));
        assertTrue(RamblerFlagRuntime.overrideRamblerAlToolbar(true));
    }

    @Test
    public void ramblerCloseCancelsOnceAndLeavesTheBarAndExpandKeyAvailable() {
        android.app.Activity activity = org.robolectric.Robolectric
                .buildActivity(android.app.Activity.class).setup().get();
        RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON = true;
        RamblerFlagRuntime.setMinimizeKeyboardButtonOverrideForTesting(false);
        FrameLayout bar = new FrameLayout(activity);
        activity.setContentView(bar);
        android.view.View waveform = new android.view.View(activity);
        android.view.View expand = new android.view.View(activity);
        expand.setId(android.view.View.generateViewId());
        int[] cancelCount = {0};
        int[] expandCount = {0};
        expand.setOnClickListener(view -> expandCount[0]++);
        bar.addView(waveform, new FrameLayout.LayoutParams(600, 100));
        bar.addView(expand, new FrameLayout.LayoutParams(56, 100));
        Runnable cancel = () -> cancelCount[0]++;

        RamblerCloseButton.update(bar, waveform, expand.getId(), CloseTestState.LISTENING, cancel);
        assertEquals(2, bar.getChildCount());
        RamblerFlagRuntime.setMinimizeKeyboardButtonOverrideForTesting(true);

        RamblerCloseButton.update(bar, waveform, expand.getId(), CloseTestState.IDLING, cancel);
        assertEquals(2, bar.getChildCount());
        RamblerCloseButton.update(bar, waveform, expand.getId(), CloseTestState.WAITING, cancel);
        RamblerCloseButton.update(bar, waveform, expand.getId(), CloseTestState.LISTENING, cancel);
        assertEquals(3, bar.getChildCount());
        RamblerCloseButton close = (RamblerCloseButton) bar.getChildAt(2);
        int exact = android.view.View.MeasureSpec.EXACTLY;
        bar.measure(android.view.View.MeasureSpec.makeMeasureSpec(600, exact),
                android.view.View.MeasureSpec.makeMeasureSpec(100, exact));
        bar.layout(0, 0, 600, 100);
        close.onPreDraw();
        assertEquals(expand.getRight(), close.getX(), 0f);
        float[] insets = new float[2];
        RamblerCloseButton.reserveWaveformSpace(waveform, 1f, insets);
        assertEquals(close.getX() + close.getWidth(), insets[0], 0f);

        expand.setTranslationX(544);
        close.onPreDraw();
        assertEquals(544f, close.getX() + close.getWidth(), 0f);
        RamblerCloseButton.reserveWaveformSpace(waveform, 1f, insets);
        assertEquals(600f - close.getX(), insets[1], 0f);
        expand.setTranslationX(0);
        close.onPreDraw();

        android.view.MotionEvent expandDown = android.view.MotionEvent.obtain(
                0, 0, android.view.MotionEvent.ACTION_DOWN, 10, 50, 0);
        android.view.MotionEvent closeDown = android.view.MotionEvent.obtain(
                1, 1, android.view.MotionEvent.ACTION_DOWN, close.getX() + 10, close.getY() + 10, 0);
        android.view.MotionEvent closeUp = android.view.MotionEvent.obtain(
                1, 2, android.view.MotionEvent.ACTION_UP, close.getX() + 10, close.getY() + 10, 0);
        try {
            assertFalse(RamblerCloseButton.dispatchTouchEvent(bar, expandDown));
            assertTrue(RamblerCloseButton.dispatchTouchEvent(bar, closeDown));
            assertTrue(RamblerCloseButton.dispatchTouchEvent(bar, closeUp));
            Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            assertEquals(1, cancelCount[0]);
            assertEquals(2, bar.getChildCount());
            assertTrue(bar.isShown());
            assertTrue(expand.performClick());
            assertEquals(1, expandCount[0]);
            assertFalse(RamblerCloseButton.dispatchTouchEvent(bar, closeDown));
        } finally {
            expandDown.recycle();
            closeDown.recycle();
            closeUp.recycle();
        }
    }

    private enum CloseTestState {
        IDLING, WAITING, LISTENING
    }

    @Test
    public void collapsedWidgetThemeFixesUnthemedWhitePillAndPreservesProperlyThemedPill() {
        Application app = RuntimeEnvironment.getApplication();
        String prevBgMethod = RamblerDynamicConfig.STYLED_INFLATER_BG_COLOR_METHOD;
        String prevFgMethod = RamblerDynamicConfig.STYLED_INFLATER_FG_COLOR_METHOD;
        RamblerWidgetThemeHelper.clearForTesting();
        try {
            RamblerDynamicConfig.STYLED_INFLATER_BG_COLOR_METHOD = "bg";
            RamblerDynamicConfig.STYLED_INFLATER_FG_COLOR_METHOD = "fg";

            // 1. Dark custom/AMOLED theme where WidgetSoftKeyboardView + inner container kept XML
            //    @android:color/white (#FFFFFF) while icons are light gray (#EBEBEB).
            FakeStyledLayoutInflater amoledInflater = new FakeStyledLayoutInflater();
            amoledInflater.fgColors.put(".icon", 0xFFEBEBEB);
            amoledInflater.bgColors.put(".keyboard-header-area", 0xFF141414);
            Context amoledContext = new android.content.ContextWrapper(app) {
                @Override
                public Object getSystemService(String name) {
                    if (Context.LAYOUT_INFLATER_SERVICE.equals(name)) {
                        return amoledInflater;
                    }
                    return super.getSystemService(name);
                }
            };

            android.widget.FrameLayout root = new android.widget.FrameLayout(amoledContext);
            root.setBackground(new android.graphics.drawable.ColorDrawable(android.graphics.Color.WHITE));
            root.layout(0, 0, 1080, 144);
            android.widget.FrameLayout inner = new android.widget.FrameLayout(amoledContext);
            inner.setBackground(new android.graphics.drawable.ColorDrawable(android.graphics.Color.WHITE));
            root.addView(inner);

            RamblerWidgetThemeHelper.applyCollapsedWidgetTheme(root);

            assertNull("Stray white ColorDrawable on inner container must be cleared", inner.getBackground());
            assertTrue(
                    "Root pill background must be replaced with themed PillBackgroundDrawable",
                    root.getBackground() instanceof RamblerWidgetThemeHelper.PillBackgroundDrawable);
            RamblerWidgetThemeHelper.PillBackgroundDrawable pill =
                    (RamblerWidgetThemeHelper.PillBackgroundDrawable) root.getBackground();
            assertEquals(0xFF141414, pill.fillColor);
            assertEquals("Very dark pill should get a subtle hairline outline", 0x2EFFFFFF, pill.strokeColor);
            assertEquals(72.0f, pill.cornerRadiusPx, 0.5f);

            // Repeated layout pass with unchanged theme/height must reuse the same drawable (no realloc).
            RamblerWidgetThemeHelper.applyCollapsedWidgetTheme(root);
            org.junit.Assert.assertSame(pill, root.getBackground());

            // 2. Active custom waveform drawable on inner container must NEVER be cleared.
            Drawable fakeWaveform = new android.graphics.drawable.ShapeDrawable();
            inner.setBackground(fakeWaveform);
            RamblerWidgetThemeHelper.applyCollapsedWidgetTheme(root);
            org.junit.Assert.assertSame(fakeWaveform, inner.getBackground());

            // 3. Dark gradient theme where .keyboard-header-area / .keyboard-body-area are transparent (0)
            //    falls through to .widget-inner-for-al-rambler.
            FakeStyledLayoutInflater gradientInflater = new FakeStyledLayoutInflater();
            gradientInflater.fgColors.put(".icon", 0xFFEBEBEB);
            gradientInflater.bgColors.put(".keyboard-header-area", 0x00000000);
            gradientInflater.bgColors.put(".keyboard-body-area", 0x00000000);
            gradientInflater.bgColors.put(".widget-inner-for-al-rambler", 0xFF2B323C);
            Context gradientContext = new android.content.ContextWrapper(app) {
                @Override
                public Object getSystemService(String name) {
                    if (Context.LAYOUT_INFLATER_SERVICE.equals(name)) {
                        return gradientInflater;
                    }
                    return super.getSystemService(name);
                }
            };
            android.widget.FrameLayout gradientRoot = new android.widget.FrameLayout(gradientContext);
            gradientRoot.setBackground(new android.graphics.drawable.ColorDrawable(android.graphics.Color.WHITE));
            gradientRoot.layout(0, 0, 1080, 144);
            RamblerWidgetThemeHelper.applyCollapsedWidgetTheme(gradientRoot);
            RamblerWidgetThemeHelper.PillBackgroundDrawable gradientPill =
                    (RamblerWidgetThemeHelper.PillBackgroundDrawable) gradientRoot.getBackground();
            assertEquals(0xFF2B323C, gradientPill.fillColor);

            // 4. Already properly themed Dynamic Color Dark (#333A42 with #E3E2E6 icons) &
            //    Light Material (#FFFFFF with #1F1F1F icons) are left untouched.
            android.graphics.drawable.ColorDrawable stockDarkBg =
                    new android.graphics.drawable.ColorDrawable(0xFF333A42);
            android.widget.FrameLayout stockDarkRoot = new android.widget.FrameLayout(amoledContext);
            stockDarkRoot.setBackground(stockDarkBg);
            RamblerWidgetThemeHelper.applyCollapsedWidgetTheme(stockDarkRoot);
            org.junit.Assert.assertSame(stockDarkBg, stockDarkRoot.getBackground());

            FakeStyledLayoutInflater lightInflater = new FakeStyledLayoutInflater();
            lightInflater.fgColors.put(".icon", 0xFF1F1F1F);
            Context lightContext = new android.content.ContextWrapper(app) {
                @Override
                public Object getSystemService(String name) {
                    if (Context.LAYOUT_INFLATER_SERVICE.equals(name)) {
                        return lightInflater;
                    }
                    return super.getSystemService(name);
                }
            };
            android.graphics.drawable.ColorDrawable stockLightBg =
                    new android.graphics.drawable.ColorDrawable(android.graphics.Color.WHITE);
            android.widget.FrameLayout stockLightRoot = new android.widget.FrameLayout(lightContext);
            stockLightRoot.setBackground(stockLightBg);
            RamblerWidgetThemeHelper.applyCollapsedWidgetTheme(stockLightRoot);
            org.junit.Assert.assertSame(stockLightBg, stockLightRoot.getBackground());
        } finally {
            RamblerWidgetThemeHelper.clearForTesting();
            RamblerDynamicConfig.STYLED_INFLATER_BG_COLOR_METHOD = prevBgMethod;
            RamblerDynamicConfig.STYLED_INFLATER_FG_COLOR_METHOD = prevFgMethod;
        }
    }

    @SuppressWarnings("unused")
    public static final class FakeStyledLayoutInflater {
        final java.util.Map<String, Integer> bgColors = new java.util.HashMap<String, Integer>();
        final java.util.Map<String, Integer> fgColors = new java.util.HashMap<String, Integer>();

        public android.content.res.ColorStateList bg(String tag) {
            Integer color = bgColors.get(tag);
            return color == null ? null : android.content.res.ColorStateList.valueOf(color);
        }

        public android.content.res.ColorStateList fg(String tag) {
            Integer color = fgColors.get(tag);
            return color == null ? null : android.content.res.ColorStateList.valueOf(color);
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
