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
        RamblerDictationSounds.clearForTesting();
        RamblerLearnedFixesTracker.clearForTesting();
        RamblerMuseStatsBridge.setBackendForTesting(null);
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
    }

    @Test
    public void dictationHapticsFollowListeningCallbacksAndTouchFeedbackSetting() {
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
                RamblerEnhancementsActivity.class
        };
        for (Class<?> cls : hookedClasses) {
            assertTrue(
                    "Smali-hooked class must be public: " + cls.getName(),
                    java.lang.reflect.Modifier.isPublic(cls.getModifiers()));
        }
        java.lang.reflect.Method suppressMethod =
                RamblerDictationSounds.class.getMethod("shouldSuppressStockVoiceSound");
        assertTrue(java.lang.reflect.Modifier.isPublic(suppressMethod.getModifiers()));
        assertTrue(java.lang.reflect.Modifier.isStatic(suppressMethod.getModifiers()));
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
        assertEquals("use clod daily", RamblerTextPipeline.processCommitText(pcn, "use clod daily"));
        pcn.before = "Hey use clod daily";
        RamblerLearnedFixesTracker.onAppInputContextChanged(
                new FakePdg(pcn.before, pcn.after, FakePdgReason.IME));
        elapsed[0] += 3000L;
        pcn.before = "Hey use Claude daily";
        RamblerLearnedFixesTracker.onAppInputContextChanged(
                new FakePdg(pcn.before, pcn.after, FakePdgReason.IME));
        elapsed[0] += 1000L;
        RamblerDictationStats.onVoiceStart();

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

        FakeSurroundingPcn(android.view.inputmethod.EditorInfo editorInfo) {
            this.editorInfo = editorInfo;
        }

        public android.view.inputmethod.EditorInfo k() {
            return editorInfo;
        }

        public FakePdx l(int beforeLen, int afterLen, int flags) {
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
        // Recommended defaults: Strict Guard ON (with clean user_preferences path), Dual-Stream OFF.
        assertTrue(RamblerEnhancementsSettings.readStrictBiasingGuardEnabled(app));
        assertFalse(RamblerEnhancementsSettings.readDualStreamArbitrationEnabled(app));
        assertTrue(guardFlag.recompute());
        assertTrue(asUserPrefsFlag.recompute());
        assertFalse(dualStreamFlag.recompute());
        assertFalse(windowArbFlag.recompute());
        assertEquals(Boolean.TRUE, guardFlag.resolved);
        assertEquals(Boolean.TRUE, asUserPrefsFlag.resolved);
        assertEquals(Boolean.FALSE, dualStreamFlag.resolved);
        assertEquals(Boolean.FALSE, windowArbFlag.resolved);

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
        assertTrue(RamblerEnhancementsSettings.writeStrictBiasingGuardEnabled(app, false));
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
        assertTrue(RamblerEnhancementsSettings.writeStrictBiasingGuardEnabled(app, true));
        assertTrue(RamblerEnhancementsSettings.writeDualStreamArbitrationEnabled(app, false));
        assertTrue(RamblerCustomInstructionRules.writeLocaleRules(app, Collections.emptyList()));
        assertEquals("", perLocaleFlag.resolved);

        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, backupJson);
        assertTrue(res.message, res.success);
        assertFalse(RamblerEnhancementsSettings.readSmartCursorAfterEditEnabled(app));
        assertFalse(RamblerEnhancementsSettings.readPreserveTranscriptOnUndoEnabled(app));
        assertFalse(RamblerEnhancementsSettings.readStrictBiasingGuardEnabled(app));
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

    @SuppressWarnings("unused")
    private static final class RenamedShaderState {
        public boolean renamedProc = false;
        public boolean renamedCollapse = false;
        public boolean renamedFade = false;
        public float renamedAlpha = 1.0f;
    }
}
