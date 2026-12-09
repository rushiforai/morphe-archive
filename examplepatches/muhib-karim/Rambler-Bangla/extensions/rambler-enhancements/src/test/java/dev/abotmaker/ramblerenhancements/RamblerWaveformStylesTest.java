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

    private static final class CountingCanvas extends Canvas {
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
