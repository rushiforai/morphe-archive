package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.provider.Settings;
import android.view.View;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;
import org.robolectric.shadows.ShadowSystemClock;

import java.time.Duration;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerWaveformStylesTest {
    private static final String[] NEW_LISTENING_STYLES = {
            RamblerWaveformSettings.LISTENING_LIQUID_RIBBON,
            RamblerWaveformSettings.LISTENING_SPECTRUM_BARS,
            RamblerWaveformSettings.LISTENING_AURORA_WAVE,
            RamblerWaveformSettings.LISTENING_VOICE_FILAMENT,
            RamblerWaveformSettings.LISTENING_PARTICLE_STREAM,
            RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR,
            RamblerWaveformSettings.LISTENING_CLAUDE_SPARK,
            RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT,
            RamblerWaveformSettings.LISTENING_SIRI_AURA,
            RamblerWaveformSettings.LISTENING_LIQUID_GLASS,
            RamblerWaveformSettings.LISTENING_MATRIX_WAVE,
            RamblerWaveformSettings.LISTENING_MATRIX_CORNER,
            RamblerWaveformSettings.LISTENING_MATRIX_FRAME,
            RamblerWaveformSettings.LISTENING_MATRIX_DIAMOND,
            RamblerWaveformSettings.LISTENING_MATRIX_SPARKLE,
            RamblerWaveformSettings.LISTENING_PLASMA_FILAMENT,
            RamblerWaveformSettings.LISTENING_PLASMA_RIPPLES,
            RamblerWaveformSettings.LISTENING_PLASMA_HALO,
            RamblerWaveformSettings.LISTENING_PLASMA_VORTEX,
            RamblerWaveformSettings.LISTENING_PLASMA_FLARE,
            RamblerWaveformSettings.LISTENING_SPHERE_FIBONACCI,
            RamblerWaveformSettings.LISTENING_SPHERE_MORPH,
            RamblerWaveformSettings.LISTENING_SPHERE_MERIDIAN,
            RamblerWaveformSettings.LISTENING_SPHERE_SWARM,
            RamblerWaveformSettings.LISTENING_SPHERE_GYRO,
    };

    private static final String[] NEW_PROCESSING_STYLES = {
            RamblerWaveformSettings.PROCESSING_COMET_ORBIT,
            RamblerWaveformSettings.PROCESSING_THINKING_WAVE,
            RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE,
            RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER,
            RamblerWaveformSettings.PROCESSING_PERPLEXITY_SONAR,
            RamblerWaveformSettings.PROCESSING_CLAUDE_SPARK,
            RamblerWaveformSettings.PROCESSING_GEMINI_STARLIGHT,
            RamblerWaveformSettings.PROCESSING_SIRI_AURA,
            RamblerWaveformSettings.PROCESSING_LIQUID_GLASS,
            RamblerWaveformSettings.PROCESSING_MATRIX_WAVE,
            RamblerWaveformSettings.PROCESSING_MATRIX_CORNER,
            RamblerWaveformSettings.PROCESSING_MATRIX_FRAME,
            RamblerWaveformSettings.PROCESSING_MATRIX_DIAMOND,
            RamblerWaveformSettings.PROCESSING_MATRIX_SPARKLE,
            RamblerWaveformSettings.PROCESSING_PLASMA_FILAMENT,
            RamblerWaveformSettings.PROCESSING_PLASMA_RIPPLES,
            RamblerWaveformSettings.PROCESSING_PLASMA_HALO,
            RamblerWaveformSettings.PROCESSING_PLASMA_VORTEX,
            RamblerWaveformSettings.PROCESSING_PLASMA_FLARE,
            RamblerWaveformSettings.PROCESSING_SPHERE_FIBONACCI,
            RamblerWaveformSettings.PROCESSING_SPHERE_MORPH,
            RamblerWaveformSettings.PROCESSING_SPHERE_MERIDIAN,
            RamblerWaveformSettings.PROCESSING_SPHERE_SWARM,
            RamblerWaveformSettings.PROCESSING_SPHERE_GYRO,
    };

    private static final String[] ALL_LISTENING_STYLES = {
            RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
            RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE,
            RamblerWaveformSettings.LISTENING_LIQUID_RIBBON,
            RamblerWaveformSettings.LISTENING_SPECTRUM_BARS,
            RamblerWaveformSettings.LISTENING_AURORA_WAVE,
            RamblerWaveformSettings.LISTENING_VOICE_FILAMENT,
            RamblerWaveformSettings.LISTENING_PARTICLE_STREAM,
            RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR,
            RamblerWaveformSettings.LISTENING_CLAUDE_SPARK,
            RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT,
            RamblerWaveformSettings.LISTENING_SIRI_AURA,
            RamblerWaveformSettings.LISTENING_LIQUID_GLASS,
            RamblerWaveformSettings.LISTENING_MATRIX_WAVE,
            RamblerWaveformSettings.LISTENING_MATRIX_CORNER,
            RamblerWaveformSettings.LISTENING_MATRIX_FRAME,
            RamblerWaveformSettings.LISTENING_MATRIX_DIAMOND,
            RamblerWaveformSettings.LISTENING_MATRIX_SPARKLE,
            RamblerWaveformSettings.LISTENING_PLASMA_FILAMENT,
            RamblerWaveformSettings.LISTENING_PLASMA_RIPPLES,
            RamblerWaveformSettings.LISTENING_PLASMA_HALO,
            RamblerWaveformSettings.LISTENING_PLASMA_VORTEX,
            RamblerWaveformSettings.LISTENING_PLASMA_FLARE,
            RamblerWaveformSettings.LISTENING_SPHERE_FIBONACCI,
            RamblerWaveformSettings.LISTENING_SPHERE_MORPH,
            RamblerWaveformSettings.LISTENING_SPHERE_MERIDIAN,
            RamblerWaveformSettings.LISTENING_SPHERE_SWARM,
            RamblerWaveformSettings.LISTENING_SPHERE_GYRO,
            RamblerWaveformSettings.LISTENING_STOCK,
            RamblerWaveformSettings.LISTENING_STOCK_GRADIENT,
    };

    private static final String[] ALL_PROCESSING_STYLES = {
            RamblerWaveformSettings.PROCESSING_FLOW,
            RamblerWaveformSettings.PROCESSING_PULSE,
            RamblerWaveformSettings.PROCESSING_SWEEP,
            RamblerWaveformSettings.PROCESSING_COMET_ORBIT,
            RamblerWaveformSettings.PROCESSING_THINKING_WAVE,
            RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE,
            RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER,
            RamblerWaveformSettings.PROCESSING_PERPLEXITY_SONAR,
            RamblerWaveformSettings.PROCESSING_CLAUDE_SPARK,
            RamblerWaveformSettings.PROCESSING_GEMINI_STARLIGHT,
            RamblerWaveformSettings.PROCESSING_SIRI_AURA,
            RamblerWaveformSettings.PROCESSING_LIQUID_GLASS,
            RamblerWaveformSettings.PROCESSING_MATRIX_WAVE,
            RamblerWaveformSettings.PROCESSING_MATRIX_CORNER,
            RamblerWaveformSettings.PROCESSING_MATRIX_FRAME,
            RamblerWaveformSettings.PROCESSING_MATRIX_DIAMOND,
            RamblerWaveformSettings.PROCESSING_MATRIX_SPARKLE,
            RamblerWaveformSettings.PROCESSING_PLASMA_FILAMENT,
            RamblerWaveformSettings.PROCESSING_PLASMA_RIPPLES,
            RamblerWaveformSettings.PROCESSING_PLASMA_HALO,
            RamblerWaveformSettings.PROCESSING_PLASMA_VORTEX,
            RamblerWaveformSettings.PROCESSING_PLASMA_FLARE,
            RamblerWaveformSettings.PROCESSING_SPHERE_FIBONACCI,
            RamblerWaveformSettings.PROCESSING_SPHERE_MORPH,
            RamblerWaveformSettings.PROCESSING_SPHERE_MERIDIAN,
            RamblerWaveformSettings.PROCESSING_SPHERE_SWARM,
            RamblerWaveformSettings.PROCESSING_SPHERE_GYRO,
    };

    @Before
    public void setUp() {
        RamblerWaveformRuntime.clearForTesting();
        RamblerLegacyWaveformRuntime.clearForTesting();
        RamblerDynamicConfig.DRAWABLE_SHADER_FIELD = "g";
        RamblerDynamicConfig.DRAWABLE_CORNER_RADIUS_FIELD = "h";
        RamblerDynamicConfig.SHADER_PROCESSING_FIELD = "g";
        RamblerDynamicConfig.SHADER_COLLAPSING_FIELD = "h";
        RamblerDynamicConfig.SHADER_EXIT_FADE_FIELD = "j";
        RamblerDynamicConfig.SHADER_GLOBAL_ALPHA_FIELD = "k";
        Settings.Global.putFloat(
                RuntimeEnvironment.getApplication().getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1.0f);
    }

    @After
    public void tearDown() {
        RamblerLegacyWaveformRuntime.clearForTesting();
        RamblerWaveformRuntime.clearForTesting();
        Settings.Global.putFloat(
                RuntimeEnvironment.getApplication().getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1.0f);
    }

    @Test
    public void settingsNormalizeAndClassifyAllNewStyles() {
        for (String style : NEW_LISTENING_STYLES) {
            assertEquals(style, RamblerWaveformSettings.normalizeListeningStyle(style));
            RamblerWaveformSettings.SettingsSnapshot snap = snapshot(
                    style, RamblerWaveformSettings.PROCESSING_FLOW,
                    "#34D399", "#A78BFA", RamblerWaveformSettings.GLOW_LOOK_STRIP);
            assertEquals(style, snap.getListeningStyle());
            assertFalse(snap.isGboardDefault());
        }
        for (String style : NEW_PROCESSING_STYLES) {
            assertEquals(style, RamblerWaveformSettings.normalizeProcessingStyle(style));
            RamblerWaveformSettings.SettingsSnapshot snap = snapshot(
                    RamblerWaveformSettings.LISTENING_LIQUID_RIBBON, style,
                    "#34D399", "#A78BFA", RamblerWaveformSettings.GLOW_LOOK_STRIP);
            assertEquals(style, snap.getProcessingStyle());
            assertFalse("Standalone processing style must not route through dot-scope",
                    snap.isHexDotScopeProcessing());
        }
        assertTrue(snapshot(
                RamblerWaveformSettings.LISTENING_LIQUID_RIBBON,
                RamblerWaveformSettings.PROCESSING_FLOW,
                "#34D399", "#A78BFA", RamblerWaveformSettings.GLOW_LOOK_STRIP)
                .isHexDotScopeProcessing());
        assertTrue(snapshot(
                RamblerWaveformSettings.LISTENING_LIQUID_RIBBON,
                RamblerWaveformSettings.PROCESSING_PULSE,
                "#34D399", "#A78BFA", RamblerWaveformSettings.GLOW_LOOK_STRIP)
                .isHexDotScopeProcessing());
        assertTrue(snapshot(
                RamblerWaveformSettings.LISTENING_LIQUID_RIBBON,
                RamblerWaveformSettings.PROCESSING_SWEEP,
                "#34D399", "#A78BFA", RamblerWaveformSettings.GLOW_LOOK_STRIP)
                .isHexDotScopeProcessing());
    }

    @Test
    public void allNewListeningStylesRenderInDarkLightBothGlowLooksAndThemeAuto() {
        Rect bounds = new Rect(0, 0, 720, 128);
        String[] glowLooks = {
                RamblerWaveformSettings.GLOW_LOOK_STRIP,
                RamblerWaveformSettings.GLOW_LOOK_IOS_HALO,
        };
        String[] colors = {
                "#34D399",
                RamblerWaveformSettings.COLOR_THEME_AUTO,
        };
        boolean[] darkModes = {true, false};

        for (String style : NEW_LISTENING_STYLES) {
            for (boolean isDark : darkModes) {
                for (String glowLook : glowLooks) {
                    for (String color : colors) {
                        RamblerWaveformEngine engine = new RamblerWaveformEngine();
                        RamblerWaveformSettings.SettingsSnapshot snap = snapshot(
                                style, RamblerWaveformSettings.PROCESSING_COMET_ORBIT,
                                color, color, glowLook);
                        CountingCanvas canvas = new CountingCanvas();
                        boolean painted = false;
                        for (int frame = 0; frame < 8; frame++) {
                            painted = engine.drawFrame(
                                    canvas, bounds, 2.0f, 24.0f, 18.0f, 18.0f, 22.0f,
                                    isDark, Color.parseColor("#4285F4"), snap,
                                    HexDotScopeSimulation.Stage.RECORDING,
                                    1.0f / 60.0f, 0.75f, -14.0f, 1.0f, false, 0.0f);
                        }
                        assertTrue("Expected " + style + " to paint (dark=" + isDark
                                + ", glow=" + glowLook + ", color=" + color + ")", painted);
                        assertTrue("Expected " + style + " to emit draw ops",
                                canvas.drawOps > 0);
                        assertTrue("Expected " + style + " to clip rounded bounds",
                                canvas.clipOps > 0);
                    }
                }
            }
        }
    }

    @Test
    public void allNewProcessingStylesRenderInDarkLightBothGlowLooksAndThemeAuto() {
        Rect bounds = new Rect(0, 0, 720, 128);
        String[] glowLooks = {
                RamblerWaveformSettings.GLOW_LOOK_STRIP,
                RamblerWaveformSettings.GLOW_LOOK_IOS_HALO,
        };
        String[] colors = {
                "#A78BFA",
                RamblerWaveformSettings.COLOR_THEME_AUTO,
        };
        boolean[] darkModes = {true, false};

        for (String style : NEW_PROCESSING_STYLES) {
            for (boolean isDark : darkModes) {
                for (String glowLook : glowLooks) {
                    for (String color : colors) {
                        RamblerWaveformEngine engine = new RamblerWaveformEngine();
                        RamblerWaveformSettings.SettingsSnapshot snap = snapshot(
                                RamblerWaveformSettings.LISTENING_LIQUID_RIBBON, style,
                                color, color, glowLook);
                        CountingCanvas canvas = new CountingCanvas();
                        boolean painted = false;
                        for (int frame = 0; frame < 8; frame++) {
                            painted = engine.drawFrame(
                                    canvas, bounds, 2.0f, 24.0f, 18.0f, 18.0f, 22.0f,
                                    isDark, Color.parseColor("#4285F4"), snap,
                                    HexDotScopeSimulation.Stage.PROCESSING,
                                    1.0f / 60.0f, 0.45f, -32.0f, 1.0f, false, 0.0f);
                        }
                        assertTrue("Expected " + style + " to paint (dark=" + isDark
                                + ", glow=" + glowLook + ", color=" + color + ")", painted);
                        assertTrue("Expected " + style + " to emit draw ops",
                                canvas.drawOps > 0);
                        assertTrue("Expected " + style + " to clip rounded bounds",
                                canvas.clipOps > 0);
                    }
                }
            }
        }
    }

    @Test
    public void reduceMotionRendersCleanlyAndSuppressesCommitSweep() {
        Rect bounds = new Rect(0, 0, 640, 112);
        RamblerWaveformEngine engine = new RamblerWaveformEngine();
        for (String listening : NEW_LISTENING_STYLES) {
            RamblerWaveformSettings.SettingsSnapshot snap = snapshot(
                    listening, RamblerWaveformSettings.PROCESSING_COMET_ORBIT,
                    "#22D3EE", "#F472B6", RamblerWaveformSettings.GLOW_LOOK_IOS_HALO);
            CountingCanvas first = new CountingCanvas();
            CountingCanvas second = new CountingCanvas();
            assertTrue(engine.drawFrame(
                    first, bounds, 2.0f, 18.0f, 16.0f, 16.0f, 20.0f,
                    true, Color.BLUE, snap, HexDotScopeSimulation.Stage.RECORDING,
                    1.0f / 60.0f, 0.7f, -18.0f, 1.0f, true, 0.5f));
            assertTrue(engine.drawFrame(
                    second, bounds, 2.0f, 18.0f, 16.0f, 16.0f, 20.0f,
                    true, Color.BLUE, snap, HexDotScopeSimulation.Stage.RECORDING,
                    1.0f / 60.0f, 0.7f, -18.0f, 1.0f, true, 0.5f));
            assertTrue(first.drawOps > 0);
            assertEquals("reduceMotion should keep draw op count stable across identical ticks",
                    first.drawOps, second.drawOps);
        }
        for (String processing : NEW_PROCESSING_STYLES) {
            RamblerWaveformSettings.SettingsSnapshot snap = snapshot(
                    RamblerWaveformSettings.LISTENING_SPECTRUM_BARS, processing,
                    "#22D3EE", "#F472B6", RamblerWaveformSettings.GLOW_LOOK_STRIP);
            CountingCanvas first = new CountingCanvas();
            CountingCanvas second = new CountingCanvas();
            assertTrue(engine.drawFrame(
                    first, bounds, 2.0f, 18.0f, 16.0f, 16.0f, 20.0f,
                    false, Color.BLUE, snap, HexDotScopeSimulation.Stage.PROCESSING,
                    1.0f / 60.0f, 0.0f, -60.0f, 1.0f, true, 0.5f));
            assertTrue(engine.drawFrame(
                    second, bounds, 2.0f, 18.0f, 16.0f, 16.0f, 20.0f,
                    false, Color.BLUE, snap, HexDotScopeSimulation.Stage.PROCESSING,
                    1.0f / 60.0f, 0.0f, -60.0f, 1.0f, true, 0.5f));
            assertTrue(first.drawOps > 0);
            assertEquals(first.drawOps, second.drawOps);
        }
    }

    @Test
    public void runtimeTransitionsCommitSweepAndFailFalseOnZeroOpacity() {
        RamblerDynamicConfig.DRAWABLE_SHADER_FIELD = "shader";
        RamblerDynamicConfig.DRAWABLE_CORNER_RADIUS_FIELD = "radius";
        RamblerDynamicConfig.SHADER_PROCESSING_FIELD = "proc";
        RamblerDynamicConfig.SHADER_COLLAPSING_FIELD = "collapse";
        RamblerDynamicConfig.SHADER_EXIT_FADE_FIELD = "exitFade";
        RamblerDynamicConfig.SHADER_GLOBAL_ALPHA_FIELD = "alpha";

        Context context = RuntimeEnvironment.getApplication();
        FrameLayout header = new FrameLayout(context);
        header.layout(0, 0, 960, 128);
        FakeShaderDrawable drawable = new FakeShaderDrawable();
        drawable.setBounds(0, 0, 960, 128);

        RamblerWaveformRuntime.onVoiceStart();
        RamblerWaveformRuntime.onAttach(header, drawable);
        RamblerWaveformRuntime.onSpeechLevel(80, drawable, header);
        RamblerWaveformRuntime.setSnapshotOverrideForTesting(snapshot(
                RamblerWaveformSettings.LISTENING_AURORA_WAVE,
                RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER,
                "#34D399", "#A78BFA", RamblerWaveformSettings.GLOW_LOOK_IOS_HALO));

        CountingCanvas recCanvas = new CountingCanvas();
        assertTrue(RamblerWaveformRuntime.maybeDraw(drawable, recCanvas));
        assertTrue(recCanvas.drawOps > 0);

        drawable.shader.proc = true;
        CountingCanvas procCanvas = new CountingCanvas();
        assertTrue(RamblerWaveformRuntime.maybeDraw(drawable, procCanvas));
        assertTrue(procCanvas.drawOps > 0);

        // Trigger commit sweep via onDictationCommitted and confirm additional sweep overlay paints
        RamblerWaveformRuntime.onDictationCommitted();
        ShadowSystemClock.advanceBy(Duration.ofMillis(90));
        CountingCanvas sweepCanvas = new CountingCanvas();
        assertTrue(RamblerWaveformRuntime.maybeDraw(drawable, sweepCanvas));
        assertTrue(sweepCanvas.drawOps > 0);

        // Native boolean exitFade transition also renders cleanly during collapse
        RamblerWaveformRuntime.onVoiceAbort();
        drawable.shader.collapse = true;
        drawable.shader.exitFade = true;
        drawable.shader.alpha = 0.4f;
        CountingCanvas exitCanvas = new CountingCanvas();
        assertTrue(RamblerWaveformRuntime.maybeDraw(drawable, exitCanvas));
        assertTrue(exitCanvas.drawOps > 0);

        // Zero external opacity during collapse must return false so Gboard's bar is never blanked
        drawable.shader.alpha = 0.0f;
        assertFalse(RamblerWaveformRuntime.maybeDraw(drawable, new CountingCanvas()));
    }

    @Test
    public void legacyDrawableRendersNewStylesAndHaltsSpinUnderReduceMotion() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerLegacyWaveformRuntime.setSdkOverrideForTesting(31);
        RamblerWaveformRuntime.setSnapshotOverrideForTesting(snapshot(
                RamblerWaveformSettings.LISTENING_PARTICLE_STREAM,
                RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE,
                "#38BDF8", "#C084FC", RamblerWaveformSettings.GLOW_LOOK_STRIP));

        FrameLayout host = new FrameLayout(context);
        host.layout(0, 0, 600, 120);
        RamblerLegacyWaveformRuntime.onSessionStart();
        RamblerLegacyWaveformRuntime.onListeningLevel(host, 75);

        Drawable bg = host.getBackground();
        assertTrue(bg instanceof RamblerLegacyWaveformDrawable);
        RamblerLegacyWaveformDrawable legacy = (RamblerLegacyWaveformDrawable) bg;
        legacy.setBounds(0, 0, 600, 120);

        final int[] invalidations = {0};
        legacy.setCallback(new Drawable.Callback() {
            @Override
            public void invalidateDrawable(Drawable who) {
                invalidations[0]++;
            }

            @Override
            public void scheduleDrawable(Drawable who, Runnable what, long when) {
            }

            @Override
            public void unscheduleDrawable(Drawable who, Runnable what) {
            }
        });

        Canvas bitmapCanvas = new Canvas(Bitmap.createBitmap(600, 120, Bitmap.Config.ARGB_8888));
        legacy.draw(bitmapCanvas);
        assertTrue("Active legacy drawable should schedule next frame when animations enabled",
                invalidations[0] > 0);

        // Switch to processing stage and enable reduce motion (ANIMATOR_DURATION_SCALE = 0)
        RamblerLegacyWaveformRuntime.onProcessing(host);
        Settings.Global.putFloat(
                context.getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE,
                0.0f);
        // Advance beyond CONTEXT_META_TTL_MS (2000 ms) so cached reduce-motion refreshes
        ShadowSystemClock.advanceBy(Duration.ofMillis(2_500));
        invalidations[0] = 0;
        legacy.draw(bitmapCanvas);
        assertEquals("Reduce motion must stop self-invalidation spin on legacy drawable",
                0, invalidations[0]);

        RamblerLegacyWaveformRuntime.onStop(host);
    }

    @Test
    public void previewViewAndDialogSnapshotSupportEveryStyle() {
        Context context = RuntimeEnvironment.getApplication();
        RamblerWaveformPreviewView preview = new RamblerWaveformPreviewView(context);
        int wSpec = View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.EXACTLY);
        int hSpec = View.MeasureSpec.makeMeasureSpec(112, View.MeasureSpec.EXACTLY);
        preview.measure(wSpec, hSpec);
        preview.layout(0, 0, 640, 112);

        Canvas canvas = new Canvas(Bitmap.createBitmap(640, 112, Bitmap.Config.ARGB_8888));
        RamblerWaveformSettings.SettingsSnapshot base = RamblerWaveformSettings.defaultSnapshot();

        for (String listening : ALL_LISTENING_STYLES) {
            RamblerWaveformSettings.SettingsSnapshot chosen =
                    RamblerWaveformDialogs.snapshotForAnimationChoice(base, listening, false);
            assertEquals(listening, chosen.getListeningStyle());
            preview.setPreviewState(chosen, HexDotScopeSimulation.Stage.RECORDING);
            preview.draw(canvas);
        }

        for (String processing : ALL_PROCESSING_STYLES) {
            RamblerWaveformSettings.SettingsSnapshot chosen =
                    RamblerWaveformDialogs.snapshotForAnimationChoice(base, processing, true);
            assertEquals(processing, chosen.getProcessingStyle());
            preview.setPreviewState(chosen, HexDotScopeSimulation.Stage.PROCESSING);
            preview.draw(canvas);
        }

        // Verify all 3 AI Brand color themes render cleanly on both brand & classic animations
        String[] brandColors = {
                RamblerWaveformSettings.COLOR_BRAND_GEMINI,
                RamblerWaveformSettings.COLOR_BRAND_CLAUDE,
                RamblerWaveformSettings.COLOR_BRAND_PERPLEXITY
        };
        for (String brandColor : brandColors) {
            assertTrue(RamblerWaveformSettings.isBrandColor(brandColor));
            assertEquals(brandColor, RamblerWaveformSettings.normalizeColorValue(brandColor));
            RamblerWaveformSettings.SettingsSnapshot classicWithBrand = snapshot(
                    RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
                    RamblerWaveformSettings.PROCESSING_FLOW,
                    brandColor,
                    brandColor,
                    RamblerWaveformSettings.GLOW_LOOK_IOS_HALO);
            preview.setPreviewState(classicWithBrand, HexDotScopeSimulation.Stage.RECORDING);
            preview.draw(canvas);
            preview.setPreviewState(classicWithBrand, HexDotScopeSimulation.Stage.PROCESSING);
            preview.draw(canvas);
        }
    }

    @Test
    public void backupRoundTripsNewListeningAndProcessingStyles() {
        Context context = RuntimeEnvironment.getApplication();
        assertTrue(RamblerWaveformSettings.writeListeningStyle(
                context, RamblerWaveformSettings.LISTENING_VOICE_FILAMENT));
        assertTrue(RamblerWaveformSettings.writeProcessingStyle(
                context, RamblerWaveformSettings.PROCESSING_THINKING_WAVE));

        String exported = RamblerBackupManager.exportJson(context);

        assertTrue(RamblerWaveformSettings.writeListeningStyle(
                context, RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE));
        assertTrue(RamblerWaveformSettings.writeProcessingStyle(
                context, RamblerWaveformSettings.PROCESSING_FLOW));

        RamblerBackupManager.ImportResult result = RamblerBackupManager.importJson(context, exported);
        assertTrue(result.message, result.success);

        RamblerWaveformSettings.SettingsSnapshot restored = RamblerWaveformSettings.snapshot(context);
        assertEquals(RamblerWaveformSettings.LISTENING_VOICE_FILAMENT, restored.getListeningStyle());
        assertEquals(RamblerWaveformSettings.PROCESSING_THINKING_WAVE, restored.getProcessingStyle());
    }

    @Test
    public void allFifteenFullAreaStylesFillFullBoundsAndSupportOrbToolbarAndGrid() {
        assertEquals(15, RamblerWaveformSettings.FULL_AREA_STUDIO_STYLES.length);
        assertEquals(29, ALL_LISTENING_STYLES.length);
        assertEquals(27, ALL_PROCESSING_STYLES.length);

        Rect barBounds = new Rect(0, 0, 720, 128);
        RectF orbBounds = new RectF(16f, 16f, 144f, 144f);
        RectF hPillBounds = new RectF(16f, 16f, 576f, 128f);
        RectF vPillBounds = new RectF(16f, 16f, 128f, 496f);

        RamblerAiBrandWaveformRenderer.OrbBrandAnimator orbAnimator =
                new RamblerAiBrandWaveformRenderer.OrbBrandAnimator();

        for (String style : RamblerWaveformSettings.FULL_AREA_STUDIO_STYLES) {
            assertTrue("Expected isFullAreaStyle=true for " + style, RamblerWaveformSettings.isFullAreaStyle(style));
            assertFalse("Brand check must remain false for " + style, RamblerWaveformSettings.isBrandStyle(style));

            RamblerWaveformSettings.SettingsSnapshot snap = new RamblerWaveformSettings.SettingsSnapshot(
                    style, style, RamblerWaveformSettings.COLOR_HEX_DEFAULT,
                    RamblerWaveformSettings.COLOR_HEX_DEFAULT,
                    RamblerWaveformSettings.GLOW_LOOK_STRIP, 3.5f, 1.2f, 1.1f, true);

            for (HexDotScopeSimulation.Stage stage : new HexDotScopeSimulation.Stage[]{
                    HexDotScopeSimulation.Stage.RECORDING, HexDotScopeSimulation.Stage.PROCESSING}) {
                RamblerWaveformEngine engine = new RamblerWaveformEngine();
                BoundsTrackingCanvas canvas = new BoundsTrackingCanvas();
                boolean painted = false;
                for (int f = 0; f < 10; f++) {
                    canvas.resetBounds();
                    painted = engine.drawFrame(
                            canvas, barBounds, 2.0f, 24.0f, 0.0f, 0.0f, 0.0f,
                            true, Color.parseColor("#4285F4"), snap, stage,
                            1.0f / 60.0f, 0.78f, -14.0f, 1.0f, false, 0.0f);
                }
                String label = style + "/" + stage;
                assertTrue("Expected full-area bar draw for " + label, painted);
                assertTrue("Expected draw ops for " + label, canvas.drawOps > 0);
                assertTrue("Expected left-edge coverage for " + label + " (minX=" + canvas.minX + ")",
                        canvas.minX < barBounds.width() * 0.15f);
                assertTrue("Expected right-edge coverage for " + label + " (maxX=" + canvas.maxX + ")",
                        canvas.maxX > barBounds.width() * 0.85f);
                assertTrue("Expected top-edge coverage for " + label + " (minY=" + canvas.minY + ")",
                        canvas.minY < barBounds.height() * 0.30f);
                assertTrue("Expected bottom-edge coverage for " + label + " (maxY=" + canvas.maxY + ")",
                        canvas.maxY > barBounds.height() * 0.70f);
            }

            for (int orbStage : new int[]{
                    RamblerBorderWaveformRenderer.STAGE_LISTENING,
                    RamblerBorderWaveformRenderer.STAGE_PROCESSING}) {
                BoundsTrackingCanvas orbCanvas = new BoundsTrackingCanvas();
                assertTrue("Expected orb centerpiece for " + style,
                        orbAnimator.drawActiveOrbCenterpiece(orbCanvas, orbBounds, 2.0f, true,
                                Color.BLUE, snap, orbStage, 1.0f / 60.0f, 0.7f, false));
                assertTrue(orbCanvas.drawOps > 0);

                BoundsTrackingCanvas hPillCanvas = new BoundsTrackingCanvas();
                assertTrue("Expected horizontal toolbar glow for " + style,
                        orbAnimator.drawActiveToolbarSurface(hPillCanvas, hPillBounds, 56f, 2.0f, true,
                                Color.BLUE, snap, orbStage, 1.0f / 60.0f, 0.7f, false));
                assertTrue(hPillCanvas.drawOps > 0);

                BoundsTrackingCanvas vPillCanvas = new BoundsTrackingCanvas();
                assertTrue("Expected vertical toolbar glow for " + style,
                        orbAnimator.drawActiveToolbarSurface(vPillCanvas, vPillBounds, 56f, 2.0f, false,
                                Color.BLUE, snap, orbStage, 1.0f / 60.0f, 0.7f, false));
                assertTrue(vPillCanvas.drawOps > 0);
            }
        }

        // Grid view layout, rendering, visibility pause, and 15-tile hit testing
        Context context = RuntimeEnvironment.getApplication();
        RamblerFullAreaStyleGridView grid = new RamblerFullAreaStyleGridView(context);
        grid.setSelectionState(RamblerWaveformSettings.LISTENING_PLASMA_VORTEX,
                RamblerWaveformSettings.COLOR_HEX_DEFAULT, false);
        int wSpec = View.MeasureSpec.makeMeasureSpec(680, View.MeasureSpec.EXACTLY);
        int hSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        grid.measure(wSpec, hSpec);
        assertTrue(grid.getMeasuredWidth() == 680);
        assertTrue(grid.getMeasuredHeight() > 200);
        grid.layout(0, 0, grid.getMeasuredWidth(), grid.getMeasuredHeight());

        Bitmap gridBmp = Bitmap.createBitmap(grid.getWidth(), grid.getHeight(), Bitmap.Config.ARGB_8888);
        try {
            grid.draw(new Canvas(gridBmp));
        } finally {
            gridBmp.recycle();
        }
        grid.onWindowVisibilityChanged(View.GONE);
        assertFalse(grid.isAnimatingForTesting());

        assertEquals(-1, grid.hitTestTileIndex(0f, 0f));
        int hitsFound = 0;
        for (int idx = 0; idx < RamblerWaveformSettings.FULL_AREA_STUDIO_STYLES.length; idx++) {
            int r = idx / RamblerFullAreaStyleGridView.COLS;
            int c = idx % RamblerFullAreaStyleGridView.COLS;
            float x = (c + 0.5f) * (grid.getWidth() / (float) RamblerFullAreaStyleGridView.COLS);
            float y = (r + 0.5f) * (grid.getHeight() / (float) RamblerFullAreaStyleGridView.ROWS);
            int hit = grid.hitTestTileIndex(x, y);
            if (hit == idx) {
                hitsFound++;
            }
        }
        assertTrue("Expected most sampled tile centers to hit exact grid cells (" + hitsFound + "/15)",
                hitsFound >= 12);

        // applyFullAreaStyle writes style, turns fullBarGlow on, clears BRAND_* colors, and round-trips backup
        assertTrue(RamblerWaveformSettings.writeListeningColor(context, RamblerWaveformSettings.COLOR_BRAND_GEMINI));
        assertTrue(RamblerWaveformSettings.writeFullBarGlowEnabled(context, false));
        assertTrue(RamblerWaveformSettings.applyFullAreaStyle(
                context, RamblerWaveformSettings.LISTENING_PLASMA_VORTEX, false));
        RamblerWaveformSettings.SettingsSnapshot applied = RamblerWaveformSettings.snapshot(context);
        assertEquals(RamblerWaveformSettings.LISTENING_PLASMA_VORTEX, applied.getListeningStyle());
        assertEquals(RamblerWaveformSettings.PROCESSING_PLASMA_VORTEX, applied.getProcessingStyle());
        assertEquals(RamblerWaveformSettings.COLOR_HEX_DEFAULT, applied.getListeningColorValue());
        assertTrue(applied.isFullBarGlowEnabled());

        // Dialog snapshot helper clears BRAND_* color when switching to a Full-Area style
        RamblerWaveformSettings.SettingsSnapshot withBrand = snapshot(
                RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT,
                RamblerWaveformSettings.PROCESSING_GEMINI_STARLIGHT,
                RamblerWaveformSettings.COLOR_BRAND_GEMINI,
                RamblerWaveformSettings.COLOR_BRAND_GEMINI,
                RamblerWaveformSettings.GLOW_LOOK_IOS_HALO);
        RamblerWaveformSettings.SettingsSnapshot picked = RamblerWaveformDialogs.snapshotForAnimationChoice(
                withBrand, RamblerWaveformSettings.LISTENING_SPHERE_GYRO, false);
        assertEquals(RamblerWaveformSettings.LISTENING_SPHERE_GYRO, picked.getListeningStyle());
        assertEquals(RamblerWaveformSettings.COLOR_HEX_DEFAULT, picked.getListeningColorValue());

        // Backup round-trips Full-Area styles
        assertTrue(RamblerWaveformSettings.writeProcessingStyle(context, RamblerWaveformSettings.PROCESSING_SPHERE_GYRO));
        String backup = RamblerBackupManager.exportJson(context);
        assertTrue(RamblerWaveformSettings.writeListeningStyle(context, RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE));
        assertTrue(RamblerWaveformSettings.writeProcessingStyle(context, RamblerWaveformSettings.PROCESSING_FLOW));
        assertTrue(RamblerBackupManager.importJson(context, backup).success);
        RamblerWaveformSettings.SettingsSnapshot backupRestored = RamblerWaveformSettings.snapshot(context);
        assertEquals(RamblerWaveformSettings.LISTENING_PLASMA_VORTEX, backupRestored.getListeningStyle());
        assertEquals(RamblerWaveformSettings.PROCESSING_SPHERE_GYRO, backupRestored.getProcessingStyle());
    }

    @Test
    public void allVisualStyleGalleryAndOverhauledDialogRenderAndHitTestCleanly() {
        assertEquals(RamblerWaveformSettings.COLOR_HEX_DEFAULT,
                RamblerWaveformDialogs.gridPreviewColorSpec(RamblerWaveformSettings.COLOR_BRAND_CLAUDE));
        assertEquals(RamblerWaveformSettings.COLOR_HEX_DEFAULT,
                RamblerWaveformDialogs.gridPreviewColorSpec(RamblerWaveformSettings.COLOR_BRAND_GEMINI));
        assertEquals(RamblerWaveformSettings.COLOR_THEME_AUTO,
                RamblerWaveformDialogs.gridPreviewColorSpec(RamblerWaveformSettings.COLOR_THEME_AUTO));
        assertEquals("#22D3EE", RamblerWaveformDialogs.gridPreviewColorSpec("#22D3EE"));

        // Verify 3D Sphere thumbnails keep crisp dot radii at high density (3.0f) instead of giant blobs
        RamblerFullAreaWaveformRenderer areaRenderer = new RamblerFullAreaWaveformRenderer();
        RectF thumbBox = new RectF(10f, 10f, 170f, 170f);
        for (String sphereStyle : new String[]{
                RamblerWaveformSettings.LISTENING_SPHERE_FIBONACCI,
                RamblerWaveformSettings.LISTENING_SPHERE_MERIDIAN,
                RamblerWaveformSettings.LISTENING_SPHERE_SWARM,
                RamblerWaveformSettings.LISTENING_SPHERE_GYRO}) {
            BoundsTrackingCanvas circleCanvas = new BoundsTrackingCanvas();
            areaRenderer.drawSquareThumbnail(circleCanvas, thumbBox, 3.0f, true, Color.BLUE,
                    sphereStyle, RamblerWaveformSettings.COLOR_HEX_DEFAULT, 1.4f, 0.72f, false, false);
            assertTrue("Expected circle ops for " + sphereStyle, circleCanvas.drawOps > 0);
            assertTrue("Expected crisp dot radii <= 5.5px at 3x density for " + sphereStyle
                            + " (maxCircleRadius=" + circleCanvas.maxCircleRadius + ")",
                    circleCanvas.maxCircleRadius > 0.5f && circleCanvas.maxCircleRadius <= 5.5f);
        }

        // Exercise all 3 visual tile galleries across Listening & Processing
        Context context = RuntimeEnvironment.getApplication();
        String[][] galleries = {
                {
                        RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR,
                        RamblerWaveformSettings.LISTENING_CLAUDE_SPARK,
                        RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT,
                        RamblerWaveformSettings.LISTENING_SIRI_AURA,
                        RamblerWaveformSettings.LISTENING_LIQUID_GLASS
                },
                {
                        RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
                        RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE,
                        RamblerWaveformSettings.LISTENING_LIQUID_RIBBON,
                        RamblerWaveformSettings.LISTENING_SPECTRUM_BARS,
                        RamblerWaveformSettings.LISTENING_AURORA_WAVE,
                        RamblerWaveformSettings.LISTENING_VOICE_FILAMENT,
                        RamblerWaveformSettings.LISTENING_PARTICLE_STREAM,
                        RamblerWaveformSettings.LISTENING_STOCK,
                        RamblerWaveformSettings.LISTENING_STOCK_GRADIENT
                },
                {
                        RamblerWaveformSettings.PROCESSING_FLOW,
                        RamblerWaveformSettings.PROCESSING_PULSE,
                        RamblerWaveformSettings.PROCESSING_SWEEP,
                        RamblerWaveformSettings.PROCESSING_COMET_ORBIT,
                        RamblerWaveformSettings.PROCESSING_THINKING_WAVE,
                        RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE,
                        RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER
                }
        };
        int[] cols = {5, 5, 4};
        boolean[] procFlags = {false, false, true};

        for (int g = 0; g < galleries.length; g++) {
            String[] styles = galleries[g];
            String[] labels = new String[styles.length];
            for (int i = 0; i < styles.length; i++) {
                labels[i] = "S" + i;
            }
            RamblerVisualStyleGridView grid = new RamblerVisualStyleGridView(
                    context, styles, labels, cols[g], procFlags[g], "Test gallery " + g);
            grid.setSelectionState(styles[0], RamblerWaveformSettings.COLOR_HEX_DEFAULT);
            int wSpec = View.MeasureSpec.makeMeasureSpec(680, View.MeasureSpec.EXACTLY);
            int hSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
            grid.measure(wSpec, hSpec);
            assertEquals(680, grid.getMeasuredWidth());
            assertTrue(grid.getMeasuredHeight() > 80);
            grid.layout(0, 0, grid.getMeasuredWidth(), grid.getMeasuredHeight());

            Bitmap bmp = Bitmap.createBitmap(grid.getWidth(), grid.getHeight(), Bitmap.Config.ARGB_8888);
            try {
                grid.draw(new Canvas(bmp));
            } finally {
                bmp.recycle();
            }
            grid.onWindowVisibilityChanged(View.GONE);
            assertFalse(grid.isAnimatingForTesting());
            assertEquals(-1, grid.hitTestTileIndex(0f, 0f));

            int gridRows = (styles.length + cols[g] - 1) / cols[g];
            int hits = 0;
            for (int i = 0; i < styles.length; i++) {
                int r = i / cols[g];
                int c = i % cols[g];
                float x = (c + 0.5f) * (grid.getWidth() / (float) cols[g]);
                float y = (r + 0.42f) * (grid.getHeight() / (float) gridRows);
                if (grid.hitTestTileIndex(x, y) == i) {
                    hits++;
                }
            }
            assertTrue("Expected nearly all tile centers to hit (" + hits + "/" + styles.length + ")",
                    hits >= styles.length - 1);
        }
    }

    private static RamblerWaveformSettings.SettingsSnapshot snapshot(
            String listening,
            String processing,
            String listeningColor,
            String processingColor,
            String glowLook) {
        return new RamblerWaveformSettings.SettingsSnapshot(
                listening,
                processing,
                listeningColor,
                processingColor,
                glowLook,
                3.0f,
                1.4f,
                1.2f);
    }

    private static final class BoundsTrackingCanvas extends CountingCanvas {
        private final RectF pathBounds = new RectF();
        float minX = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY;
        float minY = Float.POSITIVE_INFINITY;
        float maxY = Float.NEGATIVE_INFINITY;
        float maxCircleRadius = 0.0f;

        void resetBounds() {
            drawOps = 0;
            clipOps = 0;
            minX = Float.POSITIVE_INFINITY;
            maxX = Float.NEGATIVE_INFINITY;
            minY = Float.POSITIVE_INFINITY;
            maxY = Float.NEGATIVE_INFINITY;
            maxCircleRadius = 0.0f;
        }

        private void expand(float l, float t, float r, float b) {
            minX = Math.min(minX, Math.min(l, r));
            maxX = Math.max(maxX, Math.max(l, r));
            minY = Math.min(minY, Math.min(t, b));
            maxY = Math.max(maxY, Math.max(t, b));
        }

        @Override
        public void drawCircle(float cx, float cy, float radius, Paint paint) {
            super.drawCircle(cx, cy, radius, paint);
            if (radius > 0.0f) {
                maxCircleRadius = Math.max(maxCircleRadius, radius);
                expand(cx - radius, cy - radius, cx + radius, cy + radius);
            }
        }

        @Override
        public void drawPath(Path path, Paint paint) {
            super.drawPath(path, paint);
            if (path != null) {
                path.computeBounds(pathBounds, true);
                if (pathBounds.width() > 0f || pathBounds.height() > 0f) {
                    expand(pathBounds.left, pathBounds.top, pathBounds.right, pathBounds.bottom);
                }
            }
        }

        @Override
        public void drawRect(float left, float top, float right, float bottom, Paint paint) {
            super.drawRect(left, top, right, bottom, paint);
            expand(left, top, right, bottom);
        }

        @Override
        public void drawRect(Rect r, Paint paint) {
            super.drawRect(r, paint);
            if (r != null) expand(r.left, r.top, r.right, r.bottom);
        }

        @Override
        public void drawRect(RectF rect, Paint paint) {
            super.drawRect(rect, paint);
            if (rect != null) expand(rect.left, rect.top, rect.right, rect.bottom);
        }

        @Override
        public void drawRoundRect(RectF rect, float rx, float ry, Paint paint) {
            super.drawRoundRect(rect, rx, ry, paint);
            if (rect != null) expand(rect.left, rect.top, rect.right, rect.bottom);
        }

        @Override
        public void drawRoundRect(float left, float top, float right, float bottom, float rx, float ry, Paint paint) {
            super.drawRoundRect(left, top, right, bottom, rx, ry, paint);
            expand(left, top, right, bottom);
        }

        @Override
        public void drawLine(float startX, float startY, float stopX, float stopY, Paint paint) {
            super.drawLine(startX, startY, stopX, stopY, paint);
            expand(startX, startY, stopX, stopY);
        }

        @Override
        public void drawOval(RectF oval, Paint paint) {
            super.drawOval(oval, paint);
            if (oval != null && oval.width() > 0.0f && oval.height() > 0.0f) {
                expand(oval.left, oval.top, oval.right, oval.bottom);
            }
        }

        @Override
        public void drawArc(RectF oval, float startAngle, float sweepAngle, boolean useCenter, Paint paint) {
            drawOps++;
            if (oval != null && oval.width() > 0.0f && oval.height() > 0.0f) {
                expand(oval.left, oval.top, oval.right, oval.bottom);
            }
        }
    }

    private static class CountingCanvas extends Canvas {
        int drawOps;
        int clipOps;

        @Override
        public boolean clipPath(Path path) {
            clipOps++;
            return true;
        }

        @Override
        public void drawCircle(float cx, float cy, float radius, Paint paint) {
            if (radius > 0.0f) {
                drawOps++;
            }
        }

        @Override
        public void drawPath(Path path, Paint paint) {
            if (path != null) {
                drawOps++;
            }
        }

        @Override
        public void drawRect(float left, float top, float right, float bottom, Paint paint) {
            drawOps++;
        }

        @Override
        public void drawRect(Rect r, Paint paint) {
            drawOps++;
        }

        @Override
        public void drawRect(RectF rect, Paint paint) {
            drawOps++;
        }

        @Override
        public void drawRoundRect(RectF rect, float rx, float ry, Paint paint) {
            drawOps++;
        }

        @Override
        public void drawRoundRect(
                float left, float top, float right, float bottom, float rx, float ry, Paint paint) {
            drawOps++;
        }

        @Override
        public void drawLine(float startX, float startY, float stopX, float stopY, Paint paint) {
            drawOps++;
        }

        @Override
        public void drawOval(RectF oval, Paint paint) {
            if (oval != null && oval.width() > 0.0f && oval.height() > 0.0f) {
                drawOps++;
            }
        }
    }

    @SuppressWarnings("unused")
    private static final class FakeShaderDrawable extends Drawable {
        public final FakeShaderState shader = new FakeShaderState();
        public float radius = 24.0f;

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
    private static final class FakeShaderState {
        public boolean proc = false;
        public boolean collapse = false;
        public boolean exitFade = false;
        public float alpha = 1.0f;
    }
}
