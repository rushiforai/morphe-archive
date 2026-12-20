package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.provider.Settings;
import android.view.View;
import android.widget.FrameLayout;
import dev.abotmaker.ramblerenhancements.RamblerTestFixtures.*;
import dev.abotmaker.ramblerenhancements.RamblerTestFixtures.RecordingCanvas;
import dev.abotmaker.ramblerenhancements.RamblerWaveformSettings.SettingsSnapshot;
import java.time.Duration;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.shadows.ShadowSystemClock;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerWaveformStylesTest {
    @Before public void setUp() {
        RamblerWaveformRuntime.clearForTesting(); RamblerLegacyWaveformRuntime.clearForTesting();
        RamblerTestFixtures.setupShaderFieldsShort();
        RamblerDynamicConfig.SHADER_PROCESSING_FIELD = "g"; RamblerDynamicConfig.SHADER_COLLAPSING_FIELD = "h";
        RamblerDynamicConfig.SHADER_EXIT_FADE_FIELD = "j"; RamblerDynamicConfig.SHADER_GLOBAL_ALPHA_FIELD = "k";
        RamblerDynamicConfig.DRAWABLE_SHADER_FIELD = "g"; RamblerDynamicConfig.DRAWABLE_CORNER_RADIUS_FIELD = "h";
        Settings.Global.putFloat(RuntimeEnvironment.getApplication().getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
    }

    @After public void tearDown() {
        RamblerLegacyWaveformRuntime.clearForTesting(); RamblerWaveformRuntime.clearForTesting();
        Settings.Global.putFloat(RuntimeEnvironment.getApplication().getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
    }

    private static SettingsSnapshot snap(String l, String p, String lc, String pc, String glow) {
        return new SettingsSnapshot(l, p, lc, pc, glow, 3f, 1.4f, 1.2f);
    }

    @Test public void settingsNormalizeAndClassifyAllNewStyles() {
        for (String style : RamblerTestFixtures.NEW_LISTENING_STYLES) {
            assertEquals(style, RamblerWaveformSettings.normalizeListeningStyle(style));
            SettingsSnapshot s = snap(style, RamblerWaveformSettings.PROCESSING_FLOW, "#34D399", "#A78BFA", RamblerWaveformSettings.GLOW_LOOK_STRIP);
            assertEquals(style, s.getListeningStyle()); assertFalse(s.isGboardDefault());
        }
        for (String style : RamblerTestFixtures.NEW_PROCESSING_STYLES) {
            assertEquals(style, RamblerWaveformSettings.normalizeProcessingStyle(style));
            SettingsSnapshot s = snap(RamblerWaveformSettings.LISTENING_LIQUID_RIBBON, style, "#34D399", "#A78BFA", RamblerWaveformSettings.GLOW_LOOK_STRIP);
            assertEquals(style, s.getProcessingStyle()); assertFalse(s.isHexDotScopeProcessing());
        }
        for (String p : new String[]{RamblerWaveformSettings.PROCESSING_FLOW, RamblerWaveformSettings.PROCESSING_PULSE, RamblerWaveformSettings.PROCESSING_SWEEP})
            assertTrue(snap(RamblerWaveformSettings.LISTENING_LIQUID_RIBBON, p, "#34D399", "#A78BFA", RamblerWaveformSettings.GLOW_LOOK_STRIP).isHexDotScopeProcessing());
    }

    @Test public void allNewListeningStylesRenderInDarkLightBothGlowLooksAndThemeAuto() {
        renderStyleMatrix(RamblerTestFixtures.NEW_LISTENING_STYLES, false, "#34D399", HexDotScopeSimulation.Stage.RECORDING, 0.75f, -14f);
    }

    @Test public void allNewProcessingStylesRenderInDarkLightBothGlowLooksAndThemeAuto() {
        renderStyleMatrix(RamblerTestFixtures.NEW_PROCESSING_STYLES, true, "#A78BFA", HexDotScopeSimulation.Stage.PROCESSING, 0.45f, -32f);
    }

    private static void renderStyleMatrix(String[] styles, boolean proc, String customCol, HexDotScopeSimulation.Stage stage, float amp, float db) {
        Rect bounds = new Rect(0, 0, 720, 128);
        String[] glows = {RamblerWaveformSettings.GLOW_LOOK_STRIP, RamblerWaveformSettings.GLOW_LOOK_IOS_HALO};
        String[] colors = {customCol, RamblerWaveformSettings.COLOR_THEME_AUTO};
        for (String style : styles) for (boolean dark : new boolean[]{true, false}) for (String glow : glows) for (String col : colors) {
            RamblerWaveformEngine eng = new RamblerWaveformEngine();
            SettingsSnapshot s = proc ? snap(RamblerWaveformSettings.LISTENING_LIQUID_RIBBON, style, col, col, glow) : snap(style, RamblerWaveformSettings.PROCESSING_COMET_ORBIT, col, col, glow);
            RecordingCanvas c = new RecordingCanvas(); boolean painted = false;
            for (int f = 0; f < 8; f++) painted = eng.drawFrame(c, bounds, 2f, 24f, 18f, 18f, 22f, dark, Color.parseColor("#4285F4"), s, stage, 1f / 60f, amp, db, 1f, false, 0f);
            assertTrue(style + "/" + dark + "/" + glow + "/" + col, painted && c.drawOps > 0 && c.clipCount > 0);
        }
    }

    @Test public void reduceMotionRendersCleanlyAndSuppressesCommitSweep() {
        Rect bounds = new Rect(0, 0, 640, 112); RamblerWaveformEngine eng = new RamblerWaveformEngine();
        for (String l : RamblerTestFixtures.NEW_LISTENING_STYLES) {
            SettingsSnapshot s = snap(l, RamblerWaveformSettings.PROCESSING_COMET_ORBIT, "#22D3EE", "#F472B6", RamblerWaveformSettings.GLOW_LOOK_IOS_HALO);
            RecordingCanvas a = new RecordingCanvas(), b = new RecordingCanvas();
            assertTrue(eng.drawFrame(a, bounds, 2f, 18f, 16f, 16f, 20f, true, Color.BLUE, s, HexDotScopeSimulation.Stage.RECORDING, 1f / 60f, 0.7f, -18f, 1f, true, 0.5f));
            assertTrue(eng.drawFrame(b, bounds, 2f, 18f, 16f, 16f, 20f, true, Color.BLUE, s, HexDotScopeSimulation.Stage.RECORDING, 1f / 60f, 0.7f, -18f, 1f, true, 0.5f));
            assertTrue(a.drawOps > 0); assertEquals(a.drawOps, b.drawOps);
        }
        for (String p : RamblerTestFixtures.NEW_PROCESSING_STYLES) {
            SettingsSnapshot s = snap(RamblerWaveformSettings.LISTENING_SPECTRUM_BARS, p, "#22D3EE", "#F472B6", RamblerWaveformSettings.GLOW_LOOK_STRIP);
            RecordingCanvas a = new RecordingCanvas(), b = new RecordingCanvas();
            assertTrue(eng.drawFrame(a, bounds, 2f, 18f, 16f, 16f, 20f, false, Color.BLUE, s, HexDotScopeSimulation.Stage.PROCESSING, 1f / 60f, 0f, -60f, 1f, true, 0.5f));
            assertTrue(eng.drawFrame(b, bounds, 2f, 18f, 16f, 16f, 20f, false, Color.BLUE, s, HexDotScopeSimulation.Stage.PROCESSING, 1f / 60f, 0f, -60f, 1f, true, 0.5f));
            assertTrue(a.drawOps > 0); assertEquals(a.drawOps, b.drawOps);
        }
    }

    @Test public void runtimeTransitionsCommitSweepAndFailFalseOnZeroOpacity() {
        RamblerTestFixtures.setupShaderFieldsShort();
        Context ctx = RuntimeEnvironment.getApplication(); FrameLayout hdr = new FrameLayout(ctx); hdr.layout(0, 0, 960, 128);
        FakeShaderDrawable d = new FakeShaderDrawable(); d.setBounds(0, 0, 960, 128);
        RamblerWaveformRuntime.onVoiceStart(); RamblerWaveformRuntime.onAttach(hdr, d); RamblerWaveformRuntime.onSpeechLevel(80, d, hdr);
        RamblerWaveformRuntime.setSnapshotOverrideForTesting(snap(RamblerWaveformSettings.LISTENING_AURORA_WAVE, RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER, "#34D399", "#A78BFA", RamblerWaveformSettings.GLOW_LOOK_IOS_HALO));

        for (boolean proc : new boolean[]{false, true}) {
            d.shader.proc = proc; RecordingCanvas c = new RecordingCanvas();
            assertTrue(RamblerWaveformRuntime.maybeDraw(d, c)); assertTrue(c.drawOps > 0);
        }
        RamblerWaveformRuntime.onDictationCommitted(); ShadowSystemClock.advanceBy(Duration.ofMillis(90));
        RecordingCanvas sw = new RecordingCanvas(); assertTrue(RamblerWaveformRuntime.maybeDraw(d, sw)); assertTrue(sw.drawOps > 0);

        RamblerWaveformRuntime.onVoiceAbort(); d.shader.collapse = true; d.shader.exitFade = true; d.shader.alpha = 0.4f;
        RecordingCanvas ex = new RecordingCanvas(); assertTrue(RamblerWaveformRuntime.maybeDraw(d, ex)); assertTrue(ex.drawOps > 0);
        d.shader.alpha = 0f;
        assertFalse(RamblerWaveformRuntime.maybeDraw(d, new RecordingCanvas()));
    }

    @Test public void legacyDrawableRendersNewStylesAndHaltsSpinUnderReduceMotion() {
        Context ctx = RuntimeEnvironment.getApplication();
        RamblerLegacyWaveformRuntime.setSdkOverrideForTesting(31);
        RamblerWaveformRuntime.setSnapshotOverrideForTesting(snap(RamblerWaveformSettings.LISTENING_PARTICLE_STREAM, RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE, "#38BDF8", "#C084FC", RamblerWaveformSettings.GLOW_LOOK_STRIP));
        FrameLayout host = new FrameLayout(ctx); host.layout(0, 0, 600, 120);
        RamblerLegacyWaveformRuntime.onSessionStart(); RamblerLegacyWaveformRuntime.onListeningLevel(host, 75);
        assertTrue(host.getBackground() instanceof RamblerLegacyWaveformDrawable);
        RamblerLegacyWaveformDrawable legacy = (RamblerLegacyWaveformDrawable) host.getBackground(); legacy.setBounds(0, 0, 600, 120);
        final int[] inv = {0};
        legacy.setCallback(new Drawable.Callback() {
            @Override public void invalidateDrawable(Drawable who) { inv[0]++; }
            @Override public void scheduleDrawable(Drawable who, Runnable what, long when) {}
            @Override public void unscheduleDrawable(Drawable who, Runnable what) {}
        });
        Canvas bmp = new Canvas(Bitmap.createBitmap(600, 120, Bitmap.Config.ARGB_8888));
        legacy.draw(bmp); assertTrue(inv[0] > 0);
        RamblerLegacyWaveformRuntime.onProcessing(host);
        Settings.Global.putFloat(ctx.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 0f);
        ShadowSystemClock.advanceBy(Duration.ofMillis(2_500)); inv[0] = 0; legacy.draw(bmp);
        assertEquals(0, inv[0]);
        RamblerLegacyWaveformRuntime.onStop(host);
    }

    @Test public void previewViewAndDialogSnapshotSupportEveryStyle() {
        Context ctx = RuntimeEnvironment.getApplication();
        RamblerWaveformPreviewView preview = new RamblerWaveformPreviewView(ctx); RamblerTestFixtures.layoutView(preview, 640, 112);
        Canvas c = new Canvas(Bitmap.createBitmap(640, 112, Bitmap.Config.ARGB_8888)); SettingsSnapshot base = RamblerWaveformSettings.defaultSnapshot();
        for (String l : RamblerTestFixtures.ALL_LISTENING_STYLES) {
            SettingsSnapshot ch = RamblerWaveformDialogs.snapshotForAnimationChoice(base, l, false);
            assertEquals(l, ch.getListeningStyle()); preview.setPreviewState(ch, HexDotScopeSimulation.Stage.RECORDING); preview.draw(c);
        }
        for (String p : RamblerTestFixtures.ALL_PROCESSING_STYLES) {
            SettingsSnapshot ch = RamblerWaveformDialogs.snapshotForAnimationChoice(base, p, true);
            assertEquals(p, ch.getProcessingStyle()); preview.setPreviewState(ch, HexDotScopeSimulation.Stage.PROCESSING); preview.draw(c);
        }
        for (String bc : new String[]{RamblerWaveformSettings.COLOR_BRAND_GEMINI, RamblerWaveformSettings.COLOR_BRAND_CLAUDE, RamblerWaveformSettings.COLOR_BRAND_PERPLEXITY}) {
            assertTrue(RamblerWaveformSettings.isBrandColor(bc)); assertEquals(bc, RamblerWaveformSettings.normalizeColorValue(bc));
            SettingsSnapshot cs = snap(RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE, RamblerWaveformSettings.PROCESSING_FLOW, bc, bc, RamblerWaveformSettings.GLOW_LOOK_IOS_HALO);
            preview.setPreviewState(cs, HexDotScopeSimulation.Stage.RECORDING); preview.draw(c);
            preview.setPreviewState(cs, HexDotScopeSimulation.Stage.PROCESSING); preview.draw(c);
        }
    }

    @Test public void backupRoundTripsNewListeningAndProcessingStyles() {
        Context ctx = RuntimeEnvironment.getApplication();
        assertTrue(RamblerWaveformSettings.writeListeningStyle(ctx, RamblerWaveformSettings.LISTENING_VOICE_FILAMENT));
        assertTrue(RamblerWaveformSettings.writeProcessingStyle(ctx, RamblerWaveformSettings.PROCESSING_THINKING_WAVE));
        String exp = RamblerBackupManager.exportJson(ctx);
        assertTrue(RamblerWaveformSettings.writeListeningStyle(ctx, RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE));
        assertTrue(RamblerWaveformSettings.writeProcessingStyle(ctx, RamblerWaveformSettings.PROCESSING_FLOW));
        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(ctx, exp);
        assertTrue(res.message, res.success);
        SettingsSnapshot restored = RamblerWaveformSettings.snapshot(ctx);
        assertEquals(RamblerWaveformSettings.LISTENING_VOICE_FILAMENT, restored.getListeningStyle());
        assertEquals(RamblerWaveformSettings.PROCESSING_THINKING_WAVE, restored.getProcessingStyle());
    }

    @Test public void allFifteenFullAreaStylesFillFullBoundsAndSupportOrbToolbarAndGrid() {
        assertEquals(15, RamblerWaveformSettings.FULL_AREA_STUDIO_STYLES.length);
        assertEquals(29, RamblerTestFixtures.ALL_LISTENING_STYLES.length);
        assertEquals(27, RamblerTestFixtures.ALL_PROCESSING_STYLES.length);
        Rect bar = new Rect(0, 0, 720, 128); RectF orbB = new RectF(16, 16, 144, 144), hB = new RectF(16, 16, 576, 128), vB = new RectF(16, 16, 128, 496);
        RamblerAiBrandWaveformRenderer.OrbBrandAnimator anim = new RamblerAiBrandWaveformRenderer.OrbBrandAnimator();

        for (String style : RamblerWaveformSettings.FULL_AREA_STUDIO_STYLES) {
            assertTrue(RamblerWaveformSettings.isFullAreaStyle(style)); assertFalse(RamblerWaveformSettings.isBrandStyle(style));
            SettingsSnapshot s = new SettingsSnapshot(style, style, RamblerWaveformSettings.COLOR_HEX_DEFAULT, RamblerWaveformSettings.COLOR_HEX_DEFAULT, RamblerWaveformSettings.GLOW_LOOK_STRIP, 3.5f, 1.2f, 1.1f, true);
            for (HexDotScopeSimulation.Stage st : new HexDotScopeSimulation.Stage[]{HexDotScopeSimulation.Stage.RECORDING, HexDotScopeSimulation.Stage.PROCESSING}) {
                RamblerWaveformEngine eng = new RamblerWaveformEngine(); RecordingCanvas c = new RecordingCanvas(); boolean painted = false;
                for (int f = 0; f < 10; f++) { c.resetCounts(); painted = eng.drawFrame(c, bar, 2f, 24f, 0f, 0f, 0f, true, Color.parseColor("#4285F4"), s, st, 1f / 60f, 0.78f, -14f, 1f, false, 0f); }
                assertTrue(style + "/" + st, painted && c.drawOps > 0 && c.minX < bar.width() * 0.15f && c.maxX > bar.width() * 0.85f && c.minY < bar.height() * 0.30f && c.maxY > bar.height() * 0.70f);
            }
            for (int ost : new int[]{RamblerBorderWaveformRenderer.STAGE_LISTENING, RamblerBorderWaveformRenderer.STAGE_PROCESSING}) {
                RecordingCanvas oc = new RecordingCanvas(), hc = new RecordingCanvas(), vc = new RecordingCanvas();
                assertTrue(anim.drawActiveOrbCenterpiece(oc, orbB, 2f, true, Color.BLUE, s, ost, 1f / 60f, 0.7f, false) && oc.drawOps > 0);
                assertTrue(anim.drawActiveToolbarSurface(hc, hB, 56f, 2f, true, Color.BLUE, s, ost, 1f / 60f, 0.7f, false) && hc.drawOps > 0);
                assertTrue(anim.drawActiveToolbarSurface(vc, vB, 56f, 2f, false, Color.BLUE, s, ost, 1f / 60f, 0.7f, false) && vc.drawOps > 0);
            }
        }
        Context ctx = RuntimeEnvironment.getApplication();
        RamblerFullAreaStyleGridView grid = new RamblerFullAreaStyleGridView(ctx);
        grid.setSelectionState(RamblerWaveformSettings.LISTENING_PLASMA_VORTEX, RamblerWaveformSettings.COLOR_HEX_DEFAULT, false);
        grid.measure(View.MeasureSpec.makeMeasureSpec(680, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        assertEquals(680, grid.getMeasuredWidth()); assertTrue(grid.getMeasuredHeight() > 200);
        grid.layout(0, 0, grid.getMeasuredWidth(), grid.getMeasuredHeight());
        RamblerTestFixtures.drawBitmap(grid).recycle();
        grid.onWindowVisibilityChanged(View.GONE); assertFalse(grid.isAnimatingForTesting()); assertEquals(-1, grid.hitTestTileIndex(0f, 0f));
        int hits = 0;
        for (int i = 0; i < RamblerWaveformSettings.FULL_AREA_STUDIO_STYLES.length; i++) {
            float x = ((i % RamblerFullAreaStyleGridView.COLS) + 0.5f) * (grid.getWidth() / (float) RamblerFullAreaStyleGridView.COLS);
            float y = ((i / RamblerFullAreaStyleGridView.COLS) + 0.5f) * (grid.getHeight() / (float) RamblerFullAreaStyleGridView.ROWS);
            if (grid.hitTestTileIndex(x, y) == i) hits++;
        }
        assertTrue(hits >= 12);

        assertTrue(RamblerWaveformSettings.writeListeningColor(ctx, RamblerWaveformSettings.COLOR_BRAND_GEMINI));
        assertTrue(RamblerWaveformSettings.writeFullBarGlowEnabled(ctx, false));
        assertTrue(RamblerWaveformSettings.applyFullAreaStyle(ctx, RamblerWaveformSettings.LISTENING_PLASMA_VORTEX, false));
        SettingsSnapshot appSnap = RamblerWaveformSettings.snapshot(ctx);
        assertEquals(RamblerWaveformSettings.LISTENING_PLASMA_VORTEX, appSnap.getListeningStyle());
        assertEquals(RamblerWaveformSettings.PROCESSING_PLASMA_VORTEX, appSnap.getProcessingStyle());
        assertEquals(RamblerWaveformSettings.COLOR_HEX_DEFAULT, appSnap.getListeningColorValue()); assertTrue(appSnap.isFullBarGlowEnabled());

        SettingsSnapshot picked = RamblerWaveformDialogs.snapshotForAnimationChoice(
                snap(RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT, RamblerWaveformSettings.PROCESSING_GEMINI_STARLIGHT, RamblerWaveformSettings.COLOR_BRAND_GEMINI, RamblerWaveformSettings.COLOR_BRAND_GEMINI, RamblerWaveformSettings.GLOW_LOOK_IOS_HALO),
                RamblerWaveformSettings.LISTENING_SPHERE_GYRO, false);
        assertEquals(RamblerWaveformSettings.LISTENING_SPHERE_GYRO, picked.getListeningStyle()); assertEquals(RamblerWaveformSettings.COLOR_HEX_DEFAULT, picked.getListeningColorValue());

        assertTrue(RamblerWaveformSettings.writeProcessingStyle(ctx, RamblerWaveformSettings.PROCESSING_SPHERE_GYRO));
        String backup = RamblerBackupManager.exportJson(ctx);
        assertTrue(RamblerWaveformSettings.writeListeningStyle(ctx, RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE));
        assertTrue(RamblerWaveformSettings.writeProcessingStyle(ctx, RamblerWaveformSettings.PROCESSING_FLOW));
        assertTrue(RamblerBackupManager.importJson(ctx, backup).success);
        SettingsSnapshot br = RamblerWaveformSettings.snapshot(ctx);
        assertEquals(RamblerWaveformSettings.LISTENING_PLASMA_VORTEX, br.getListeningStyle());
        assertEquals(RamblerWaveformSettings.PROCESSING_SPHERE_GYRO, br.getProcessingStyle());
    }

    @Test public void allVisualStyleGalleryAndOverhauledDialogRenderAndHitTestCleanly() {
        assertEquals(RamblerWaveformSettings.COLOR_HEX_DEFAULT, RamblerWaveformDialogs.gridPreviewColorSpec(RamblerWaveformSettings.COLOR_BRAND_CLAUDE));
        assertEquals(RamblerWaveformSettings.COLOR_HEX_DEFAULT, RamblerWaveformDialogs.gridPreviewColorSpec(RamblerWaveformSettings.COLOR_BRAND_GEMINI));
        assertEquals(RamblerWaveformSettings.COLOR_THEME_AUTO, RamblerWaveformDialogs.gridPreviewColorSpec(RamblerWaveformSettings.COLOR_THEME_AUTO));
        assertEquals("#22D3EE", RamblerWaveformDialogs.gridPreviewColorSpec("#22D3EE"));

        RamblerFullAreaWaveformRenderer area = new RamblerFullAreaWaveformRenderer(); RectF box = new RectF(10, 10, 170, 170);
        for (String sp : new String[]{RamblerWaveformSettings.LISTENING_SPHERE_FIBONACCI, RamblerWaveformSettings.LISTENING_SPHERE_MERIDIAN, RamblerWaveformSettings.LISTENING_SPHERE_SWARM, RamblerWaveformSettings.LISTENING_SPHERE_GYRO}) {
            RecordingCanvas c = new RecordingCanvas();
            area.drawSquareThumbnail(c, box, 3f, true, Color.BLUE, sp, RamblerWaveformSettings.COLOR_HEX_DEFAULT, 1.4f, 0.72f, false, false);
            assertTrue(c.drawOps > 0 && c.maxCircleRadius > 0.5f && c.maxCircleRadius <= 5.5f);
        }
        Context ctx = RuntimeEnvironment.getApplication();
        String[][] galleries = {
            {RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR, RamblerWaveformSettings.LISTENING_CLAUDE_SPARK, RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT, RamblerWaveformSettings.LISTENING_SIRI_AURA, RamblerWaveformSettings.LISTENING_LIQUID_GLASS},
            {RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE, RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE, RamblerWaveformSettings.LISTENING_LIQUID_RIBBON, RamblerWaveformSettings.LISTENING_SPECTRUM_BARS, RamblerWaveformSettings.LISTENING_AURORA_WAVE, RamblerWaveformSettings.LISTENING_VOICE_FILAMENT, RamblerWaveformSettings.LISTENING_PARTICLE_STREAM, RamblerWaveformSettings.LISTENING_STOCK, RamblerWaveformSettings.LISTENING_STOCK_GRADIENT},
            {RamblerWaveformSettings.PROCESSING_FLOW, RamblerWaveformSettings.PROCESSING_PULSE, RamblerWaveformSettings.PROCESSING_SWEEP, RamblerWaveformSettings.PROCESSING_COMET_ORBIT, RamblerWaveformSettings.PROCESSING_THINKING_WAVE, RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE, RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER}
        };
        int[] cols = {5, 5, 4}; boolean[] procs = {false, false, true};
        for (int g = 0; g < galleries.length; g++) {
            String[] styles = galleries[g], labels = new String[styles.length];
            for (int i = 0; i < styles.length; i++) labels[i] = "S" + i;
            RamblerVisualStyleGridView grid = new RamblerVisualStyleGridView(ctx, styles, labels, cols[g], procs[g], "Test gallery " + g);
            grid.setSelectionState(styles[0], RamblerWaveformSettings.COLOR_HEX_DEFAULT);
            grid.measure(View.MeasureSpec.makeMeasureSpec(680, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            assertEquals(680, grid.getMeasuredWidth()); assertTrue(grid.getMeasuredHeight() > 80);
            grid.layout(0, 0, grid.getMeasuredWidth(), grid.getMeasuredHeight());
            RamblerTestFixtures.drawBitmap(grid).recycle();
            grid.onWindowVisibilityChanged(View.GONE); assertFalse(grid.isAnimatingForTesting()); assertEquals(-1, grid.hitTestTileIndex(0f, 0f));
            int rows = (styles.length + cols[g] - 1) / cols[g], hits = 0;
            for (int i = 0; i < styles.length; i++) {
                float x = ((i % cols[g]) + 0.5f) * (grid.getWidth() / (float) cols[g]), y = ((i / cols[g]) + 0.42f) * (grid.getHeight() / (float) rows);
                if (grid.hitTestTileIndex(x, y) == i) hits++;
            }
            assertTrue(hits >= styles.length - 1);
        }
    }
}
