package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
import android.os.UserManager;
import android.text.InputType;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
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
import org.robolectric.annotation.ConscryptMode;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowUserManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Comprehensive Robolectric test suite for Rambler Bangla v40.1.0:
 * <ul>
 *   <li>Seamless voice typing removal + one-time v40.1.0 migration + Direct Boot safety</li>
 *   <li>Single {@code "Voice Toolbar"} Access Point registration</li>
 *   <li>GTA 5-style Radial Selection Wheel geometry, deadzone, 1..6 languages, and edge clamping</li>
 *   <li>Shrinkable Circular Rambler+ Orb touch state machine (0ms tap, 2D drag, 220ms hold wheel)</li>
 *   <li>Full Floating Voice Toolbar (Horizontal &lt;-&gt; Vertical flip, Backspace hold-repeat,
 *       Enter/IME action, Language cycle + hold-wheel, Shrink/Expand round-trip)</li>
 *   <li>IME {@code adjustComputeInsets}, sensitive/password auto-exit, rotation, window hide,
 *       and live voice RMS / Processing / 280ms Commit Sweep transitions (incl. API 33+ hook)</li>
 * </ul>
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerFloatingVoiceToolbarTest {

    private Application app;
    private boolean prevFeatureVoiceOrb;
    private boolean prevFeatureProductivity;
    private String prevSpacebarAgenticClass;
    private String prevSpacebarIsActiveMethod;
    private String prevSpacebarTriggerMethod;
    private String prevSpacebarContextField;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        prevFeatureVoiceOrb = RamblerDynamicConfig.FEATURE_VOICE_ORB;
        prevFeatureProductivity = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        prevSpacebarAgenticClass = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS;
        prevSpacebarIsActiveMethod = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD;
        prevSpacebarTriggerMethod = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD;
        prevSpacebarContextField = RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD;

        RamblerDynamicConfig.FEATURE_VOICE_ORB = true;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;

        clearAllPrefs();
        RamblerVoiceOrbRuntime.resetForTesting();
        RamblerVoiceCommandRuntime.resetForTesting();
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(null);
        RamblerHiddenFlagOverrideRuntime.resetForTesting();
        RamblerLegacyWaveformRuntime.clearForTesting();
        RamblerWaveformRuntime.clearForTesting();
        RamblerSpacebarTrigger.resetForTesting();
        RamblerToolbarAccessPoint.clearCacheForTesting();
    }

    @After
    public void tearDown() {
        RamblerVoiceOrbRuntime.resetForTesting();
        RamblerVoiceCommandRuntime.resetForTesting();
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(null);
        RamblerHiddenFlagOverrideRuntime.resetForTesting();
        RamblerLegacyWaveformRuntime.clearForTesting();
        RamblerWaveformRuntime.clearForTesting();
        RamblerSpacebarTrigger.resetForTesting();
        RamblerToolbarAccessPoint.clearCacheForTesting();
        clearAllPrefs();

        RamblerDynamicConfig.FEATURE_VOICE_ORB = prevFeatureVoiceOrb;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = prevFeatureProductivity;
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = prevSpacebarAgenticClass;
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = prevSpacebarIsActiveMethod;
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD = prevSpacebarTriggerMethod;
        RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD = prevSpacebarContextField;
    }

    private void clearAllPrefs() {
        if (RamblerEnhancementsSettings.preferencesOrNull(app) != null) {
            RamblerEnhancementsSettings.preferencesOrNull(app).edit().clear().commit();
        }
        if (RamblerEnhancementsSettings.defaultPreferencesOrNull(app) != null) {
            RamblerEnhancementsSettings.defaultPreferencesOrNull(app).edit().clear().commit();
        }
        if (RamblerWaveformSettings.preferencesOrNull(app) != null) {
            RamblerWaveformSettings.preferencesOrNull(app).edit().clear().commit();
        }
    }

    // ---- 1. Settings Defaults, v40.1.0 Migration, Direct Boot Safety, & Backup ----

    @Test
    public void seamlessVoiceDisabledByDefaultAndV4010MigrationDisablesUpgradedPrefsSafely() {
        // Fresh install defaults: Seamless voice typing is completely OFF; Floating Toolbar is ON
        assertFalse(RamblerEnhancementsSettings.DEFAULT_NATIVE_VOICE_TOOLBAR);
        assertFalse(RamblerEnhancementsSettings.DEFAULT_DIRECT_TO_VOICE_TOOLBAR);
        assertFalse(RamblerEnhancementsSettings.DEFAULT_AUTO_COLLAPSE_ON_MIC);
        assertFalse(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app));
        assertFalse(RamblerEnhancementsSettings.readDirectToVoiceToolbar(app));
        assertFalse(RamblerEnhancementsSettings.readAutoCollapseOnMic(app));

        assertTrue(RamblerEnhancementsSettings.readFloatingVoiceToolbarEnabled(app));
        assertEquals(
                RamblerEnhancementsSettings.FLOATING_ORIENTATION_VERTICAL,
                RamblerEnhancementsSettings.readFloatingToolbarOrientation(app));
        assertFalse(RamblerEnhancementsSettings.readFloatingToolbarShrunk(app));
        assertFalse(RamblerEnhancementsSettings.readFloatingToolbarAutoStart(app));
        assertEquals(
                RamblerEnhancementsSettings.DEFAULT_FLOATING_TOOLBAR_X_FRAC,
                RamblerEnhancementsSettings.readFloatingToolbarXFrac(app),
                0.001f);
        assertEquals(
                RamblerEnhancementsSettings.DEFAULT_FLOATING_TOOLBAR_Y_FRAC,
                RamblerEnhancementsSettings.readFloatingToolbarYFrac(app),
                0.001f);
        assertTrue(RamblerEnhancementsSettings.readFloatingOrbXFrac(app) < 0f);
        assertTrue(RamblerEnhancementsSettings.readFloatingOrbYFrac(app) < 0f);

        // Simulate upgrading v40.0.0 user with all 3 Seamless prefs ON
        RamblerEnhancementsSettings.writeNativeVoiceToolbarEnabled(app, true);
        RamblerEnhancementsSettings.writeDirectToVoiceToolbar(app, true);
        RamblerEnhancementsSettings.writeAutoCollapseOnMic(app, true);

        // Lock device (Direct Boot) -> migration MUST safely defer
        UserManager um = app.getSystemService(UserManager.class);
        ShadowUserManager shadowUm = Shadows.shadowOf(um);
        shadowUm.setUserUnlocked(false);

        assertFalse(RamblerEnhancementsSettings.migrateV4010DefaultsIfNeeded(app));
        RamblerHiddenFlagOverrideRuntime.applyAtStartupIfNeeded(app);
        RamblerHiddenFlagOverrideRuntime.ensurePostUnlockMigrationIfNeeded(app);

        // Unlock -> post-unlock migration runs v40.1.0 and turns all 3 Seamless prefs OFF!
        shadowUm.setUserUnlocked(true);
        RamblerHiddenFlagOverrideRuntime.ensurePostUnlockMigrationIfNeeded(app);

        assertFalse(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app));
        assertFalse(RamblerEnhancementsSettings.readDirectToVoiceToolbar(app));
        assertFalse(RamblerEnhancementsSettings.readAutoCollapseOnMic(app));

        // Strictly one-time migration
        assertFalse(RamblerEnhancementsSettings.migrateV4010DefaultsIfNeeded(app));
    }

    @Test
    public void floatingToolbarSettingsPersistenceResetAndBackupRoundTrip() throws Exception {
        RamblerEnhancementsSettings.writeFloatingVoiceToolbarEnabled(app, false);
        RamblerEnhancementsSettings.writeFloatingToolbarOrientation(
                app, RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL);
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(app, true);
        RamblerEnhancementsSettings.writeFloatingToolbarAutoStart(app, true);
        RamblerEnhancementsSettings.writeFloatingToolbarPosition(app, 0.85f, 0.22f);
        RamblerEnhancementsSettings.writeFloatingOrbPosition(app, 0.72f, 0.64f);

        assertFalse(RamblerEnhancementsSettings.readFloatingVoiceToolbarEnabled(app));
        assertEquals(
                RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL,
                RamblerEnhancementsSettings.readFloatingToolbarOrientation(app));
        assertTrue(RamblerEnhancementsSettings.readFloatingToolbarShrunk(app));
        assertTrue(RamblerEnhancementsSettings.readFloatingToolbarAutoStart(app));
        assertEquals(0.85f, RamblerEnhancementsSettings.readFloatingToolbarXFrac(app), 0.001f);
        assertEquals(0.22f, RamblerEnhancementsSettings.readFloatingToolbarYFrac(app), 0.001f);
        assertEquals(0.72f, RamblerEnhancementsSettings.readFloatingOrbXFrac(app), 0.001f);
        assertEquals(0.64f, RamblerEnhancementsSettings.readFloatingOrbYFrac(app), 0.001f);

        // Export -> wipe -> import
        String exported = RamblerBackupManager.exportJson(app);
        assertTrue(exported.contains("\"floatingVoiceToolbarEnabled\": false"));
        assertTrue(exported.contains("\"floatingToolbarOrientation\": \"horizontal\""));
        assertTrue(exported.contains("\"floatingToolbarShrunk\": true"));
        assertTrue(exported.contains("\"floatingToolbarAutoStart\": true"));

        clearAllPrefs();
        assertTrue(RamblerEnhancementsSettings.readFloatingVoiceToolbarEnabled(app));

        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, exported);
        assertTrue(res.message, res.success);
        assertFalse(RamblerEnhancementsSettings.readFloatingVoiceToolbarEnabled(app));
        assertEquals(
                RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL,
                RamblerEnhancementsSettings.readFloatingToolbarOrientation(app));
        assertTrue(RamblerEnhancementsSettings.readFloatingToolbarShrunk(app));
        assertTrue(RamblerEnhancementsSettings.readFloatingToolbarAutoStart(app));

        // Reset positions restores toolbar default and orb sentinel (-1f)
        RamblerEnhancementsSettings.writeFloatingToolbarPosition(app, 0.9f, 0.9f);
        RamblerEnhancementsSettings.writeFloatingOrbPosition(app, 0.9f, 0.9f);
        assertTrue(RamblerEnhancementsSettings.resetFloatingToolbarPositions(app));
        assertEquals(
                RamblerEnhancementsSettings.DEFAULT_FLOATING_TOOLBAR_X_FRAC,
                RamblerEnhancementsSettings.readFloatingToolbarXFrac(app),
                0.001f);
        assertEquals(
                RamblerEnhancementsSettings.DEFAULT_FLOATING_TOOLBAR_Y_FRAC,
                RamblerEnhancementsSettings.readFloatingToolbarYFrac(app),
                0.001f);
        assertTrue(RamblerEnhancementsSettings.readFloatingOrbXFrac(app) < 0f);
        assertTrue(RamblerEnhancementsSettings.readFloatingOrbYFrac(app) < 0f);
    }

    // ---- 2. Single "Voice Toolbar" Access Point Registration ----

    @Test
    public void singleVoiceToolbarAccessPointRegistersAndRespectsToggleAndFeatureFlag() {
        assertEquals("Voice Toolbar", RamblerToolbarAccessPoint.VOICE_ORB_LABEL);
        assertTrue(RamblerToolbarAccessPoint.shouldIncludeVoiceOrb(app));

        Icon icon = RamblerToolbarAccessPoint.createVoiceToolbarIcon(app);
        assertNotNull("Voice Toolbar icon must render cleanly on Canvas", icon);

        List<String> enabledCatalog = RamblerToolbarAccessPoint.updateCatalogTokens(
                Arrays.asList("clipboard", "settings"),
                true,
                RamblerToolbarAccessPoint.shouldIncludeVoiceOrb(app),
                true);
        assertTrue(enabledCatalog.contains(RamblerToolbarAccessPoint.VOICE_ORB_TOKEN));
        assertTrue(enabledCatalog.contains(RamblerToolbarAccessPoint.TOKEN));

        // Turning off Floating Voice Toolbar removes VOICE_ORB_TOKEN cleanly
        RamblerEnhancementsSettings.writeFloatingVoiceToolbarEnabled(app, false);
        assertFalse(RamblerToolbarAccessPoint.shouldIncludeVoiceOrb(app));
        List<String> disabledCatalog = RamblerToolbarAccessPoint.updateCatalogTokens(
                enabledCatalog, true, RamblerToolbarAccessPoint.shouldIncludeVoiceOrb(app), true);
        assertFalse(disabledCatalog.contains(RamblerToolbarAccessPoint.VOICE_ORB_TOKEN));
        assertTrue(disabledCatalog.contains(RamblerToolbarAccessPoint.TOKEN));

        // Turning feature flag off also gates inclusion
        RamblerEnhancementsSettings.writeFloatingVoiceToolbarEnabled(app, true);
        RamblerDynamicConfig.FEATURE_VOICE_ORB = false;
        assertFalse(RamblerToolbarAccessPoint.shouldIncludeVoiceOrb(app));
    }

    // ---- 3. GTA 5 Radial Wheel Math, Sectors, Deadzone, & Edge Clamping ----

    @Test
    public void radialWheelMaintainsMuscleMemoryTopExpandBottomKeyboardAcrossOneToSixLanguages() {
        float deadzone = 40f;
        float probeDist = 120f;

        for (int langCount = 0; langCount <= 6; langCount++) {
            List<RamblerVoiceOrbLanguageBridge.LanguageOption> langs = createSampleLanguages(langCount);
            List<RamblerRadialWheelView.Sector> sectors =
                    RamblerRadialWheelView.buildSectors(RamblerRadialWheelView.MODE_ORB_WHEEL, langs);

            assertEquals("Expected langCount + 3 sectors for N=" + langCount,
                    langCount + 3, sectors.size());

            // Deadzone at center MUST always return -1
            assertEquals(-1, RamblerRadialWheelView.computeSectorIndex(0f, 0f, deadzone, sectors));
            assertEquals(-1, RamblerRadialWheelView.computeSectorIndex(15f, -15f, deadzone, sectors));

            // Top area split: 11 o'clock (up-left) = Expand Toolbar, 1 o'clock (up-right) = Orb Settings
            int topLeftIdx = RamblerRadialWheelView.computeSectorIndex(
                    -probeDist * 0.42f, -probeDist * 0.91f, deadzone, sectors);
            assertTrue("11 o'clock must hit a sector for N=" + langCount, topLeftIdx >= 0);
            assertEquals("11 o'clock must be Expand Toolbar for N=" + langCount,
                    RamblerRadialWheelView.TYPE_EXPAND_TOOLBAR, sectors.get(topLeftIdx).type);

            int topRightIdx = RamblerRadialWheelView.computeSectorIndex(
                    probeDist * 0.42f, -probeDist * 0.91f, deadzone, sectors);
            assertTrue("1 o'clock must hit a sector for N=" + langCount, topRightIdx >= 0);
            assertEquals("1 o'clock must be Orb Settings for N=" + langCount,
                    RamblerRadialWheelView.TYPE_OPEN_SETTINGS, sectors.get(topRightIdx).type);

            // 6 o'clock (straight down: dx=0, dy=+probeDist) MUST ALWAYS hit Full Keyboard
            int botIdx = RamblerRadialWheelView.computeSectorIndex(0f, probeDist, deadzone, sectors);
            assertTrue("6 o'clock must hit a sector for N=" + langCount, botIdx >= 0);
            assertEquals("6 o'clock must be Full Keyboard for N=" + langCount,
                    RamblerRadialWheelView.TYPE_FULL_KEYBOARD, sectors.get(botIdx).type);

            // Every single degree 0..359 must hit a sector with zero gaps/overlaps!
            float totalSweep = 0f;
            for (RamblerRadialWheelView.Sector s : sectors) {
                totalSweep += s.sweepDeg;
            }
            assertEquals("Full 360 degree coverage required for N=" + langCount, 360f, totalSweep, 0.05f);
            for (int deg = 0; deg < 360; deg++) {
                double rad = Math.toRadians(deg + 0.37);
                assertTrue("Degree " + deg + " must hit a sector for N=" + langCount,
                        RamblerRadialWheelView.computeSectorIndex(
                                (float) (Math.cos(rad) * probeDist),
                                (float) (Math.sin(rad) * probeDist),
                                deadzone,
                                sectors) >= 0);
            }

            // Every single language sector is reachable at its own midDeg!
            int langHits = 0;
            for (int i = 0; i < sectors.size(); i++) {
                RamblerRadialWheelView.Sector s = sectors.get(i);
                double rad = Math.toRadians(s.midDeg);
                float px = (float) (Math.cos(rad) * probeDist);
                float py = (float) (Math.sin(rad) * probeDist);
                assertEquals("Sector " + i + " mid-angle must hit itself (N=" + langCount + ")",
                        i, RamblerRadialWheelView.computeSectorIndex(px, py, deadzone, sectors));
                if (s.type == RamblerRadialWheelView.TYPE_LANGUAGE) {
                    langHits++;
                }
            }
            assertEquals(langCount, langHits);
        }

        // MODE_LANGUAGES_ONLY includes 6 o'clock "+ Langs" alongside all enabled languages around 360°
        List<RamblerVoiceOrbLanguageBridge.LanguageOption> fourLangs = createSampleLanguages(4);
        List<RamblerRadialWheelView.Sector> langOnly = RamblerRadialWheelView.buildSectors(
                RamblerRadialWheelView.MODE_LANGUAGES_ONLY, fourLangs);
        assertEquals(5, langOnly.size());
        assertEquals(RamblerRadialWheelView.TYPE_ADD_LANGUAGES, langOnly.get(0).type);
        int addIdx = RamblerRadialWheelView.computeSectorIndex(0f, probeDist, deadzone, langOnly);
        assertEquals("6 o'clock in MODE_LANGUAGES_ONLY must hit + Langs",
                RamblerRadialWheelView.TYPE_ADD_LANGUAGES, langOnly.get(addIdx).type);
        for (int i = 1; i < langOnly.size(); i++) {
            assertEquals(RamblerRadialWheelView.TYPE_LANGUAGE, langOnly.get(i).type);
            assertEquals(72f, langOnly.get(i).sweepDeg, 0.01f);
        }
        // Even with 0 enabled languages, MODE_LANGUAGES_ONLY exposes "+ Langs" cleanly
        List<RamblerRadialWheelView.Sector> zeroLangOnly = RamblerRadialWheelView.buildSectors(
                RamblerRadialWheelView.MODE_LANGUAGES_ONLY,
                Collections.<RamblerVoiceOrbLanguageBridge.LanguageOption>emptyList());
        assertEquals(1, zeroLangOnly.size());
        assertEquals(RamblerRadialWheelView.TYPE_ADD_LANGUAGES, zeroLangOnly.get(0).type);
    }

    @Test
    public void radialWheelEdgeAwareCenterClampingPreventsClippingOnAllFourCornersAndEdges() {
        RectF safe = new RectF(10f, 60f, 1070f, 2340f);
        float radius = 280f;
        float margin = 20f;
        float[] out = new float[2];

        float[][] edgeAnchors = {
                {0f, 0f},          // top-left corner
                {1080f, 0f},       // top-right corner
                {0f, 2400f},       // bottom-left corner
                {1080f, 2400f},    // bottom-right corner
                {540f, 0f},        // top edge
                {540f, 2400f},     // bottom edge
                {0f, 1200f},       // left edge
                {1080f, 1200f}     // right edge
        };

        for (float[] anchor : edgeAnchors) {
            RamblerRadialWheelView.clampWheelCenter(anchor[0], anchor[1], radius, margin, safe, out);
            assertTrue("Left edge must not clip for anchor " + Arrays.toString(anchor),
                    out[0] - radius >= safe.left + margin - 0.01f);
            assertTrue("Right edge must not clip for anchor " + Arrays.toString(anchor),
                    out[0] + radius <= safe.right - margin + 0.01f);
            assertTrue("Top edge must not clip for anchor " + Arrays.toString(anchor),
                    out[1] - radius >= safe.top + margin - 0.01f);
            assertTrue("Bottom edge must not clip for anchor " + Arrays.toString(anchor),
                    out[1] + radius <= safe.bottom - margin + 0.01f);
        }

        // Edge-hold neutral guard: opening at top-left corner without moving pointer stays neutral (-1)
        RamblerRadialWheelView wheel = new RamblerRadialWheelView(app);
        wheel.layout(0, 0, 1080, 2400);
        wheel.open(
                RamblerRadialWheelView.MODE_ORB_WHEEL,
                createSampleLanguages(3),
                12f,
                70f,
                safe);
        assertTrue(wheel.isWheelOpen());
        assertTrue(wheel.getWheelCenterX() > 100f);
        // Finger stays at anchor -> MUST NOT accidentally select a wedge!
        wheel.updatePointer(12f, 70f);
        assertEquals(-1, wheel.getHoveredIndex());
        assertNull(wheel.getHoveredSector());

        // Sliding up-left onto 11 o'clock of the shifted wheel selects Expand Toolbar!
        wheel.updatePointer(
                wheel.getWheelCenterX() - wheel.getEffectiveOuterRadiusPx() * 0.35f,
                wheel.getWheelCenterY() - wheel.getEffectiveOuterRadiusPx() * 0.72f);
        assertNotNull(wheel.getHoveredSector());
        assertEquals(RamblerRadialWheelView.TYPE_EXPAND_TOOLBAR, wheel.getHoveredSector().type);

        // Sliding up-right onto 1 o'clock selects Orb Settings!
        wheel.updatePointer(
                wheel.getWheelCenterX() + wheel.getEffectiveOuterRadiusPx() * 0.35f,
                wheel.getWheelCenterY() - wheel.getEffectiveOuterRadiusPx() * 0.72f);
        assertNotNull(wheel.getHoveredSector());
        assertEquals(RamblerRadialWheelView.TYPE_OPEN_SETTINGS, wheel.getHoveredSector().type);

        // Rendering wheel on Canvas completes cleanly without crashing
        Bitmap bmp = Bitmap.createBitmap(1080, 2400, Bitmap.Config.ARGB_8888);
        wheel.draw(new Canvas(bmp));
    }

    // ---- 4. Circular Orb Touch State Machine (0ms Tap, 2D Drag, 220ms Hold Wheel) ----

    @Test
    public void shrunkOrbTouchStateMachineSupportsZeroDelayTapFree2DDragAndHoldRadialWheel() {
        FakeLanguageBackend langBackend = new FakeLanguageBackend(createSampleLanguages(3));
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(langBackend);
        FakeAgenticExtension fakeAgentic = installFakeAgenticExtension();

        // Start directly in shrunk Circular Orb mode
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(app, true);
        TestImeHarness ime = createImeHarness(1080, 2400);
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app);
        ShadowLooper.idleMainLooper();

        assertTrue(RamblerVoiceOrbRuntime.isFloatingModeActive());
        assertTrue(RamblerVoiceOrbRuntime.isShrunkOrbMode());
        RamblerFloatingVoiceToolbarView orb = RamblerVoiceOrbRuntime.getToolbarViewForTesting();
        assertNotNull(orb);
        assertTrue(orb.isShrunk());
        measureAndLayoutOverlay(ime);

        // 1. Quick tap (< 220ms, < touchSlop) -> 0ms immediate Rambler+ dictation toggle!
        long t = SystemClock.uptimeMillis();
        float cx = orb.getWidth() * 0.5f;
        float cy = orb.getHeight() * 0.5f;
        dispatchLocalTouch(orb, t, t, MotionEvent.ACTION_DOWN, cx, cy);
        dispatchLocalTouch(orb, t, t + 40L, MotionEvent.ACTION_UP, cx + 1f, cy - 1f);
        assertEquals("Quick tap on Circular Orb must toggle Rambler+ immediately with 0ms delay",
                1, fakeAgentic.triggerCount.get());
        assertFalse(RamblerVoiceOrbRuntime.isRadialWheelOpen());

        // 2. Free 2D drag anywhere -> cancels wheel timer, updates margins, persists fraction & insets!
        FrameLayout.LayoutParams lpBefore = (FrameLayout.LayoutParams) orb.getLayoutParams();
        int startLeft = lpBefore.leftMargin;
        int startTop = lpBefore.topMargin;

        t += 100L;
        dispatchLocalTouch(orb, t, t, MotionEvent.ACTION_DOWN, cx, cy);
        dispatchLocalTouch(orb, t, t + 30L, MotionEvent.ACTION_MOVE, cx + 320f, cy + 260f);
        // Advancing past 220ms while dragging MUST NOT open radial wheel!
        ShadowLooper.idleMainLooper(300L, TimeUnit.MILLISECONDS);
        assertFalse(RamblerVoiceOrbRuntime.isRadialWheelOpen());
        dispatchLocalTouch(orb, t, t + 320L, MotionEvent.ACTION_UP, cx + 320f, cy + 260f);

        FrameLayout.LayoutParams lpAfter = (FrameLayout.LayoutParams) orb.getLayoutParams();
        assertTrue("Drag must move orb horizontally", lpAfter.leftMargin > startLeft + 100);
        assertTrue("Drag must move orb vertically", lpAfter.topMargin > startTop + 100);
        assertEquals(0f, orb.getTranslationX(), 0.01f);
        assertEquals(0f, orb.getTranslationY(), 0.01f);
        assertTrue("Orb X fraction must be persisted",
                RamblerEnhancementsSettings.readFloatingOrbXFrac(app) > 0.1f);
        assertTrue("Orb Y fraction must be persisted",
                RamblerEnhancementsSettings.readFloatingOrbYFrac(app) > 0.1f);
        // Dragging must NOT trigger dictation!
        assertEquals(1, fakeAgentic.triggerCount.get());

        // Insets touchableRegion immediately tracks the new dragged orb (+ split wings) bounds!
        InputMethodService.Insets insetsAfterDrag = new InputMethodService.Insets();
        RamblerVoiceOrbRuntime.adjustComputeInsets(ime.service, insetsAfterDrag);
        List<Rect> touchRectsAfterDrag = RamblerVoiceOrbRuntime.getLastTouchableRectsForTesting();
        Rect orbTouchRect = touchRectsAfterDrag.get(0);
        assertTrue("Touchable region must shift to new dragged X",
                orbTouchRect.left >= lpAfter.leftMargin - 30);
        assertTrue("Touchable region must shift to new dragged Y",
                orbTouchRect.top >= lpAfter.topMargin - 30);

        measureAndLayoutOverlay(ime);

        // 3. Hold 220ms -> opens GTA 5 Radial Wheel -> slide to Right language -> release switches language!
        t += 500L;
        dispatchLocalTouch(orb, t, t, MotionEvent.ACTION_DOWN, cx, cy);
        ShadowLooper.idleMainLooper(240L, TimeUnit.MILLISECONDS);
        assertTrue("220ms hold on orb must open GTA 5 radial wheel",
                RamblerVoiceOrbRuntime.isRadialWheelOpen());

        // While wheel is open, touchableRegion expands to full decor screen!
        InputMethodService.Insets wheelInsets = new InputMethodService.Insets();
        RamblerVoiceOrbRuntime.adjustComputeInsets(ime.service, wheelInsets);
        Rect wheelBounds = RamblerVoiceOrbRuntime.getLastTouchableBoundsForTesting();
        assertEquals(new Rect(0, 0, 1080, 2400), wheelBounds);

        RamblerRadialWheelView wheel = RamblerVoiceOrbRuntime.getRadialWheelViewForTesting();
        assertNotNull(wheel);
        // Find a non-active language sector and slide finger directly onto it!
        RamblerRadialWheelView.Sector targetLangSector = null;
        for (RamblerRadialWheelView.Sector s : wheel.getSectorsForTesting()) {
            if (s.type == RamblerRadialWheelView.TYPE_LANGUAGE && !s.activeLanguage) {
                targetLangSector = s;
                break;
            }
        }
        assertNotNull(targetLangSector);
        double langRad = Math.toRadians(targetLangSector.midDeg);
        float targetOverlayX = wheel.getWheelCenterX()
                + (float) (Math.cos(langRad) * wheel.getEffectiveOuterRadiusPx() * 0.72f);
        float targetOverlayY = wheel.getWheelCenterY()
                + (float) (Math.sin(langRad) * wheel.getEffectiveOuterRadiusPx() * 0.72f);
        float moveLocalX = cx + (targetOverlayX - (orb.getLeft() + cx));
        float moveLocalY = cy + (targetOverlayY - (orb.getTop() + cy));
        dispatchLocalTouch(orb, t, t + 260L, MotionEvent.ACTION_MOVE, moveLocalX, moveLocalY);
        dispatchLocalTouch(orb, t, t + 290L, MotionEvent.ACTION_UP, moveLocalX, moveLocalY);

        assertFalse(RamblerVoiceOrbRuntime.isRadialWheelOpen());
        assertEquals(targetLangSector.languageOption.badge, langBackend.active.badge);
        assertEquals(targetLangSector.languageOption.badge, orb.getActiveLanguageBadge());

        // 4. Hold 220ms -> slide UP-LEFT (11 o'clock) -> release expands back to Full Floating Toolbar!
        t += 500L;
        dispatchLocalTouch(orb, t, t, MotionEvent.ACTION_DOWN, cx, cy);
        ShadowLooper.idleMainLooper(240L, TimeUnit.MILLISECONDS);
        assertTrue(RamblerVoiceOrbRuntime.isRadialWheelOpen());
        float expandOverlayX = wheel.getWheelCenterX() - wheel.getEffectiveOuterRadiusPx() * 0.35f;
        float expandOverlayY = wheel.getWheelCenterY() - wheel.getEffectiveOuterRadiusPx() * 0.72f;
        float expandLocalX = cx + (expandOverlayX - (orb.getLeft() + cx));
        float expandLocalY = cy + (expandOverlayY - (orb.getTop() + cy));
        dispatchLocalTouch(orb, t, t + 260L, MotionEvent.ACTION_MOVE, expandLocalX, expandLocalY);
        dispatchLocalTouch(orb, t, t + 290L, MotionEvent.ACTION_UP, expandLocalX, expandLocalY);

        assertFalse(RamblerVoiceOrbRuntime.isRadialWheelOpen());
        assertFalse("12 o'clock on wheel must expand Orb back to Full Toolbar",
                RamblerVoiceOrbRuntime.isShrunkOrbMode());
        assertFalse(orb.isShrunk());
        assertFalse(RamblerEnhancementsSettings.readFloatingToolbarShrunk(app));
    }

    // ---- 5. Full Toolbar: Flip, Shrink + 1-Time Hint, Backspace Repeat, Enter, Language ----

    @Test
    public void fullToolbarSupportsOrientationFlipShrinkHintBackspaceRepeatEnterAndLanguageCycle() {
        FakeLanguageBackend langBackend = new FakeLanguageBackend(createSampleLanguages(3));
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(langBackend);
        TestImeHarness ime = createImeHarness(1080, 2400);
        ime.editorInfo.imeOptions = EditorInfo.IME_ACTION_SEND;

        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app);
        ShadowLooper.idleMainLooper();

        RamblerFloatingVoiceToolbarView toolbar = RamblerVoiceOrbRuntime.getToolbarViewForTesting();
        assertNotNull(toolbar);
        assertFalse(toolbar.isShrunk());
        assertTrue(toolbar.isVertical());
        assertEquals(View.GONE, ime.primaryInputView.getVisibility());
        measureAndLayoutOverlay(ime);

        // 1. Flip Vertical -> Horizontal in place
        int vertWidth = toolbar.getWidth();
        int vertHeight = toolbar.getHeight();
        assertTrue(vertHeight > vertWidth);
        tapButton(toolbar, RamblerFloatingVoiceToolbarView.BTN_FLIP_ORIENTATION);
        ShadowLooper.idleMainLooper();
        assertFalse("Flip button must switch toolbar to Horizontal", toolbar.isVertical());
        assertEquals(
                RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL,
                RamblerEnhancementsSettings.readFloatingToolbarOrientation(app));
        measureAndLayoutOverlay(ime);
        assertTrue("Horizontal toolbar must be wider than tall",
                toolbar.getWidth() > toolbar.getHeight());

        // 2. Language button single tap cycles language
        assertEquals("US", toolbar.getActiveLanguageBadge());
        tapButton(toolbar, RamblerFloatingVoiceToolbarView.BTN_LANGUAGE);
        assertEquals("\u09ac\u09be\u0982\u09b2\u09be", langBackend.active.badge);
        assertEquals("\u09ac\u09be\u0982\u09b2\u09be", toolbar.getActiveLanguageBadge());

        // 3. Backspace single tap deletes 1 char; hold repeats at 380ms + 55ms interval
        tapButton(toolbar, RamblerFloatingVoiceToolbarView.BTN_BACKSPACE);
        assertEquals(1, ime.ic.deleteCount);

        RectF bsRect = toolbar.getButtonBoundsForTesting(RamblerFloatingVoiceToolbarView.BTN_BACKSPACE);
        long t = SystemClock.uptimeMillis();
        dispatchLocalTouch(toolbar, t, t, MotionEvent.ACTION_DOWN, bsRect.centerX(), bsRect.centerY());
        ShadowLooper.idleMainLooper(510L, TimeUnit.MILLISECONDS); // 380ms + ~2x 55ms repeats
        dispatchLocalTouch(toolbar, t, t + 520L, MotionEvent.ACTION_UP, bsRect.centerX(), bsRect.centerY());
        assertTrue("Holding Backspace must trigger multiple repeated deletions (got " + ime.ic.deleteCount + ")",
                ime.ic.deleteCount >= 3);

        // Dragging away from Backspace before 380ms cancels repeat and deletes 0 extra chars
        int countBeforeDrag = ime.ic.deleteCount;
        t += 600L;
        dispatchLocalTouch(toolbar, t, t, MotionEvent.ACTION_DOWN, bsRect.centerX(), bsRect.centerY());
        dispatchLocalTouch(toolbar, t, t + 40L, MotionEvent.ACTION_MOVE, bsRect.centerX() + 120f, bsRect.centerY() + 10f);
        ShadowLooper.idleMainLooper(450L, TimeUnit.MILLISECONDS);
        dispatchLocalTouch(toolbar, t, t + 460L, MotionEvent.ACTION_UP, bsRect.centerX() + 120f, bsRect.centerY() + 10f);
        assertEquals("Dragging toolbar from Backspace must not delete characters",
                countBeforeDrag, ime.ic.deleteCount);
        measureAndLayoutOverlay(ime);

        // 4. Enter / IME Action dispatches performEditorAction(IME_ACTION_SEND), or KEYCODE_ENTER if none
        tapButton(toolbar, RamblerFloatingVoiceToolbarView.BTN_ENTER);
        assertEquals(EditorInfo.IME_ACTION_SEND, ime.ic.lastEditorAction);

        ime.editorInfo.imeOptions = EditorInfo.IME_ACTION_NONE;
        tapButton(toolbar, RamblerFloatingVoiceToolbarView.BTN_ENTER);
        assertTrue("When no IME action, Enter must send KEYCODE_ENTER", ime.ic.enterKeySent);

        // 5. Shrink to Orb shows 1-time hint pill ONCE, auto-dismisses after 3.2s
        assertFalse(RamblerEnhancementsSettings.readFloatingOrbHintShown(app));
        tapButton(toolbar, RamblerFloatingVoiceToolbarView.BTN_SHRINK);
        ShadowLooper.idleMainLooper();
        assertTrue(toolbar.isShrunk());
        assertTrue(RamblerEnhancementsSettings.readFloatingOrbHintShown(app));
        assertNotNull("First shrink must show 1-time orb hint pill",
                RamblerVoiceOrbRuntime.getHintPillViewForTesting());

        ShadowLooper.idleMainLooper(3500L, TimeUnit.MILLISECONDS);
        assertNull("Hint pill must auto-dismiss after 3.2s",
                RamblerVoiceOrbRuntime.getHintPillViewForTesting());

        // 6. Full Keyboard button (via 6 o'clock on orb wheel) exits floating mode & restores primary InputView
        measureAndLayoutOverlay(ime);
        t += 1000L;
        float cx = toolbar.getWidth() * 0.5f;
        float cy = toolbar.getHeight() * 0.5f;
        dispatchLocalTouch(toolbar, t, t, MotionEvent.ACTION_DOWN, cx, cy);
        ShadowLooper.idleMainLooper(240L, TimeUnit.MILLISECONDS);
        RamblerRadialWheelView wheel = RamblerVoiceOrbRuntime.getRadialWheelViewForTesting();
        assertTrue(RamblerVoiceOrbRuntime.isRadialWheelOpen());
        float kbOverlayX = wheel.getWheelCenterX();
        float kbOverlayY = wheel.getWheelCenterY() + wheel.getEffectiveOuterRadiusPx() * 0.75f;
        float kbLocalX = cx + (kbOverlayX - (toolbar.getLeft() + cx));
        float kbLocalY = cy + (kbOverlayY - (toolbar.getTop() + cy));
        dispatchLocalTouch(toolbar, t, t + 260L, MotionEvent.ACTION_MOVE, kbLocalX, kbLocalY);
        dispatchLocalTouch(toolbar, t, t + 290L, MotionEvent.ACTION_UP, kbLocalX, kbLocalY);

        assertFalse("6 o'clock Full Keyboard must exit floating mode",
                RamblerVoiceOrbRuntime.isFloatingModeActive());
        assertEquals("Full Gboard InputView must be restored visible",
                View.VISIBLE, ime.primaryInputView.getVisibility());
    }

    // ---- 6. IME Insets, Sensitive Auto-Exit, Rotation, Window Hide, & Live Voice RMS ----

    @Test
    public void insetsNeverResizeAppSensitiveFieldsAutoExitAndVoiceCallbacksDriveBorderAcrossAllApis() {
        TestImeHarness ime = createImeHarness(1080, 2400);

        // Inactive fast-path: adjustComputeInsets must leave insets completely untouched
        InputMethodService.Insets inactiveInsets = new InputMethodService.Insets();
        inactiveInsets.contentTopInsets = 1500;
        inactiveInsets.visibleTopInsets = 1500;
        inactiveInsets.touchableInsets = InputMethodService.Insets.TOUCHABLE_INSETS_CONTENT;
        RamblerVoiceOrbRuntime.adjustComputeInsets(ime.service, inactiveInsets);
        assertEquals(1500, inactiveInsets.contentTopInsets);
        assertEquals(InputMethodService.Insets.TOUCHABLE_INSETS_CONTENT, inactiveInsets.touchableInsets);

        // Enter floating mode
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app);
        ShadowLooper.idleMainLooper();
        measureAndLayoutOverlay(ime);

        InputMethodService.Insets activeInsets = new InputMethodService.Insets();
        RamblerVoiceOrbRuntime.adjustComputeInsets(ime.service, activeInsets);
        assertEquals("contentTopInsets must equal decorHeight so underlying app never resizes",
                2400, activeInsets.contentTopInsets);
        assertEquals("visibleTopInsets must equal decorHeight so underlying app never jumps",
                2400, activeInsets.visibleTopInsets);
        assertEquals(
                InputMethodService.Insets.TOUCHABLE_INSETS_REGION,
                activeInsets.touchableInsets);
        Rect widgetTouch = RamblerVoiceOrbRuntime.getLastTouchableBoundsForTesting();
        assertFalse(widgetTouch.isEmpty());
        assertTrue("Touchable region must stay tightly scoped around widget",
                widgetTouch.width() < 450 && widgetTouch.height() < 1200);

        // Live voice callbacks via RamblerLegacyWaveformRuntime MUST fire even on API 33+ (Samsung One UI!)
        RamblerLegacyWaveformRuntime.setSdkOverrideForTesting(34);
        assertFalse(RamblerLegacyWaveformRuntime.usesLegacyPath());

        RamblerLegacyWaveformRuntime.onSessionStart();
        ShadowLooper.idleMainLooper();
        assertEquals(RamblerBorderWaveformRenderer.STAGE_LISTENING,
                RamblerVoiceOrbRuntime.getActiveVoiceStage());

        RamblerLegacyWaveformRuntime.onListeningLevel((Object) null, 78);
        ShadowLooper.idleMainLooper();
        assertEquals(78, RamblerVoiceOrbRuntime.getLatestSpeechLevel());
        RamblerFloatingVoiceToolbarView toolbar = RamblerVoiceOrbRuntime.getToolbarViewForTesting();
        assertNotNull(toolbar);
        assertEquals(78, toolbar.getSpeechLevel());

        // Render live listening border on Canvas
        Bitmap frame = Bitmap.createBitmap(
                Math.max(1, toolbar.getWidth()),
                Math.max(1, toolbar.getHeight()),
                Bitmap.Config.ARGB_8888);
        toolbar.draw(new Canvas(frame));

        RamblerLegacyWaveformRuntime.onProcessing((Object) null);
        ShadowLooper.idleMainLooper();
        assertEquals(RamblerBorderWaveformRenderer.STAGE_PROCESSING,
                RamblerVoiceOrbRuntime.getActiveVoiceStage());
        toolbar.draw(new Canvas(frame));

        // Commit Sweep via RamblerWaveformRuntime.onDictationCommitted()
        RamblerWaveformRuntime.onDictationCommitted();
        ShadowLooper.idleMainLooper();
        assertEquals(RamblerBorderWaveformRenderer.STAGE_IDLE,
                RamblerVoiceOrbRuntime.getActiveVoiceStage());
        toolbar.draw(new Canvas(frame));

        // Rotation / configuration change re-clamps safely
        ime.decorView.layout(0, 0, 2400, 1080);
        Configuration landscape = new Configuration();
        landscape.orientation = Configuration.ORIENTATION_LANDSCAPE;
        RamblerVoiceOrbRuntime.onConfigurationChanged(ime.service, landscape);
        ShadowLooper.idleMainLooper();
        FrameLayout.LayoutParams rotatedLp = (FrameLayout.LayoutParams) toolbar.getLayoutParams();
        assertTrue("Rotated toolbar must remain inside landscape height",
                rotatedLp.topMargin >= 0 && rotatedLp.topMargin < 1080);

        // Window hidden hides overlay & resets voice state; next normal EditorInfo resumes cleanly
        RamblerAtMentionStripRuntime.onInputWindowHidden();
        ShadowLooper.idleMainLooper();
        assertEquals(View.GONE, RamblerVoiceOrbRuntime.getOverlayContainerForTesting().getVisibility());
        assertTrue(RamblerVoiceOrbRuntime.isFloatingModeActive());

        EditorInfo normalText = new EditorInfo();
        normalText.inputType = InputType.TYPE_CLASS_TEXT;
        RamblerVoiceOrbRuntime.onInputViewStarted(ime.service, normalText);
        ShadowLooper.idleMainLooper();
        assertEquals(View.VISIBLE, RamblerVoiceOrbRuntime.getOverlayContainerForTesting().getVisibility());

        // Password / numeric / OTP fields MUST automatically exit floating mode & restore full Gboard!
        EditorInfo passwordField = new EditorInfo();
        passwordField.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        RamblerVoiceOrbRuntime.onInputViewStarted(ime.service, passwordField);
        ShadowLooper.idleMainLooper();
        assertFalse("Password field must auto-exit floating mode",
                RamblerVoiceOrbRuntime.isFloatingModeActive());
        assertEquals(View.VISIBLE, ime.primaryInputView.getVisibility());

        // Verify numeric, phone, datetime, and OTP hints are all flagged sensitive
        EditorInfo numeric = new EditorInfo();
        numeric.inputType = InputType.TYPE_CLASS_NUMBER;
        assertTrue(RamblerVoiceOrbRuntime.isSensitiveOrNumericEditor(numeric));

        EditorInfo phone = new EditorInfo();
        phone.inputType = InputType.TYPE_CLASS_PHONE;
        assertTrue(RamblerVoiceOrbRuntime.isSensitiveOrNumericEditor(phone));

        EditorInfo otp = new EditorInfo();
        otp.inputType = InputType.TYPE_CLASS_TEXT;
        otp.privateImeOptions = "com.example.otp_input";
        assertTrue(RamblerVoiceOrbRuntime.isSensitiveOrNumericEditor(otp));
    }

    // ---- 7. Adversarial Review P1/P2 Regression Guards ----

    @Test
    public void offCenterThumbHoldNearEdgeIgnoresTremorAndOnlyCommitsAfterDeliberateDrag() {
        FakeLanguageBackend langBackend = new FakeLanguageBackend(createSampleLanguages(3));
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(langBackend);

        // Place shrunk Circular Orb pinned right against the left edge (xFrac = 0.0f)
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(app, true);
        RamblerEnhancementsSettings.writeFloatingOrbPosition(app, 0.0f, 0.5f);

        TestImeHarness ime = createImeHarness(1080, 2400);
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app);
        ShadowLooper.idleMainLooper();
        measureAndLayoutOverlay(ime);

        RamblerFloatingVoiceToolbarView orb = RamblerVoiceOrbRuntime.getToolbarViewForTesting();
        assertNotNull(orb);
        assertTrue(orb.isShrunk());

        // Press thumb 20px off-center (far beyond old 10dp anchor threshold!) and hold 220ms
        long t = SystemClock.uptimeMillis();
        float touchX = orb.getWidth() * 0.5f + 20f;
        float touchY = orb.getHeight() * 0.5f + 12f;
        dispatchLocalTouch(orb, t, t, MotionEvent.ACTION_DOWN, touchX, touchY);
        ShadowLooper.idleMainLooper(240L, TimeUnit.MILLISECONDS);
        assertTrue("220ms hold near left edge must open radial wheel",
                RamblerVoiceOrbRuntime.isRadialWheelOpen());

        RamblerRadialWheelView wheel = RamblerVoiceOrbRuntime.getRadialWheelViewForTesting();
        assertNotNull(wheel);
        assertTrue("Wheel center must shift inward from left edge",
                wheel.getWheelCenterX() > orb.getLeft() + orb.getWidth());

        // 1px finger tremor while lifting MUST stay neutral (-1) and NOT accidentally commit any wedge!
        dispatchLocalTouch(orb, t, t + 260L, MotionEvent.ACTION_MOVE, touchX + 1f, touchY - 1f);
        assertEquals(-1, wheel.getHoveredIndex());
        assertNull(wheel.getHoveredSector());
        dispatchLocalTouch(orb, t, t + 280L, MotionEvent.ACTION_UP, touchX + 1f, touchY - 1f);

        assertFalse(RamblerVoiceOrbRuntime.isRadialWheelOpen());
        assertTrue("1px tremor release near edge must keep shrunk orb mode untouched",
                RamblerVoiceOrbRuntime.isShrunkOrbMode());
        assertEquals("US", langBackend.active.badge);

        // Now hold 220ms again and deliberately slide > 15dp onto 11 o'clock Expand Toolbar -> commits!
        t += 500L;
        dispatchLocalTouch(orb, t, t, MotionEvent.ACTION_DOWN, touchX, touchY);
        ShadowLooper.idleMainLooper(240L, TimeUnit.MILLISECONDS);
        assertTrue(RamblerVoiceOrbRuntime.isRadialWheelOpen());
        float expandOverlayX = wheel.getWheelCenterX() - wheel.getEffectiveOuterRadiusPx() * 0.35f;
        float expandOverlayY = wheel.getWheelCenterY() - wheel.getEffectiveOuterRadiusPx() * 0.72f;
        float downOverlayX = orb.getLeft() + touchX;
        float downOverlayY = orb.getTop() + touchY;
        float moveX = touchX + (expandOverlayX - downOverlayX);
        float moveY = touchY + (expandOverlayY - downOverlayY);
        dispatchLocalTouch(orb, t, t + 260L, MotionEvent.ACTION_MOVE, moveX, moveY);
        assertNotNull(wheel.getHoveredSector());
        assertEquals(RamblerRadialWheelView.TYPE_EXPAND_TOOLBAR, wheel.getHoveredSector().type);
        dispatchLocalTouch(orb, t, t + 290L, MotionEvent.ACTION_UP, moveX, moveY);

        assertFalse("Deliberate drag to 12 o'clock must expand back to full toolbar",
                RamblerVoiceOrbRuntime.isShrunkOrbMode());
    }

    @Test
    public void explicitLeftGravityRtlSafeRecreatedInputViewHiddenAndEmptyLangWheelSafe() {
        // Empty enabled languages backend to verify P2 #14 (holding Language button does not stick wheelOpen)
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(
                new FakeLanguageBackend(Collections.<RamblerVoiceOrbLanguageBridge.LanguageOption>emptyList()));

        TestImeHarness ime = createImeHarness(1080, 2400);
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app);
        ShadowLooper.idleMainLooper();
        measureAndLayoutOverlay(ime);

        RamblerFloatingVoiceToolbarView toolbar = RamblerVoiceOrbRuntime.getToolbarViewForTesting();
        assertNotNull(toolbar);

        // P1 #3: Widget LayoutParams MUST use explicit Gravity.TOP | Gravity.LEFT (RTL-safe!)
        FrameLayout.LayoutParams widgetLp = (FrameLayout.LayoutParams) toolbar.getLayoutParams();
        assertEquals(Gravity.TOP | Gravity.LEFT, widgetLp.gravity);

        // Holding Language button with 0 enabled languages opens "+ Langs" wheel and closes cleanly on center release
        RectF langRect = toolbar.getButtonBoundsForTesting(RamblerFloatingVoiceToolbarView.BTN_LANGUAGE);
        long t = SystemClock.uptimeMillis();
        dispatchLocalTouch(toolbar, t, t, MotionEvent.ACTION_DOWN, langRect.centerX(), langRect.centerY());
        ShadowLooper.idleMainLooper(260L, TimeUnit.MILLISECONDS);
        assertTrue("0-language wheel should open with + Langs wedge", RamblerVoiceOrbRuntime.isRadialWheelOpen());
        assertEquals(1, RamblerVoiceOrbRuntime.getRadialWheelViewForTesting().getSectorsForTesting().size());
        assertEquals(RamblerRadialWheelView.TYPE_ADD_LANGUAGES,
                RamblerVoiceOrbRuntime.getRadialWheelViewForTesting().getSectorsForTesting().get(0).type);
        dispatchLocalTouch(toolbar, t, t + 280L, MotionEvent.ACTION_UP, langRect.centerX(), langRect.centerY());
        assertFalse(RamblerVoiceOrbRuntime.isRadialWheelOpen());
        assertFalse(toolbar.isWheelOpenForTesting());

        // P1 #3: Shrink-to-orb 1-time hint pill MUST also use explicit Gravity.TOP | Gravity.LEFT
        tapButton(toolbar, RamblerFloatingVoiceToolbarView.BTN_SHRINK);
        ShadowLooper.idleMainLooper();
        android.widget.TextView hint = RamblerVoiceOrbRuntime.getHintPillViewForTesting();
        assertNotNull(hint);
        FrameLayout.LayoutParams hintLp = (FrameLayout.LayoutParams) hint.getLayoutParams();
        assertEquals(Gravity.TOP | Gravity.LEFT, hintLp.gravity);

        // P1 #4: Simulate Lphr.onStartInputView recreating a brand-new View.VISIBLE InputView AFTER
        // our index-0 onInputViewStarted hook returns -> deferred posted pass MUST hide it!
        EditorInfo nextField = new EditorInfo();
        nextField.inputType = InputType.TYPE_CLASS_TEXT;
        RamblerVoiceOrbRuntime.onInputViewStarted(ime.service, nextField);

        // Gboard recreates InputView inside inputArea synchronously after index-0 hook
        ime.inputArea.removeAllViews();
        View recreatedInputView = new View(app);
        recreatedInputView.setVisibility(View.VISIBLE);
        ime.inputArea.addView(recreatedInputView, new FrameLayout.LayoutParams(1080, 600));
        assertEquals(View.VISIBLE, recreatedInputView.getVisibility());

        // Main looper processes posted post-onStartInputView pass -> recreated view is hidden!
        ShadowLooper.idleMainLooper();
        assertEquals("Recreated InputView must be hidden by deferred post-onStartInputView pass",
                View.GONE, recreatedInputView.getVisibility());

        // Exiting floating mode restores the recreated InputView back to View.VISIBLE!
        RamblerVoiceOrbRuntime.exitFloatingMode();
        ShadowLooper.idleMainLooper();
        assertEquals(View.VISIBLE, recreatedInputView.getVisibility());
    }

    @Test
    public void importingBackupRestoresOptionalSeamlessSettingsAndLeavesOmittedFalse() throws Exception {
        // Pre-set Seamless OFF (default)
        assertFalse(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app));
        assertFalse(RamblerEnhancementsSettings.readAutoCollapseOnMic(app));
        assertFalse(RamblerEnhancementsSettings.readDirectToVoiceToolbar(app));

        // Backup omitting Seamless keys leaves all three OFF
        String omittedBackup = "{"
                + "\"schemaVersion\":1,"
                + "\"behavior\":{"
                + "  \"stripTrailingPeriod\":true"
                + "}}";
        RamblerBackupManager.ImportResult resOmitted =
                RamblerBackupManager.importJson(app, omittedBackup);
        assertTrue(resOmitted.message, resOmitted.success);
        assertFalse(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app));
        assertFalse(RamblerEnhancementsSettings.readAutoCollapseOnMic(app));
        assertFalse(RamblerEnhancementsSettings.readDirectToVoiceToolbar(app));
        assertTrue(RamblerEnhancementsSettings.readStripTrailingPeriod(app));

        // Backup explicitly opting into Google's built-in Seamless voice typing restores cleanly
        String optInBackup = "{"
                + "\"schemaVersion\":1,"
                + "\"behavior\":{"
                + "  \"nativeVoiceToolbarEnabled\":true,"
                + "  \"autoCollapseOnMic\":true,"
                + "  \"directToVoiceToolbar\":true,"
                + "  \"stripTrailingPeriod\":true"
                + "}}";
        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, optInBackup);
        assertTrue(res.message, res.success);

        assertTrue(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app));
        assertTrue(RamblerEnhancementsSettings.readAutoCollapseOnMic(app));
        assertTrue(RamblerEnhancementsSettings.readDirectToVoiceToolbar(app));
        assertTrue(RamblerEnhancementsSettings.readStripTrailingPeriod(app));
    }

    // ---- 8. v40.2 Live Keyboard Theme Sync, Contextual Backspace Chip, Quick Actions, Preview ----

    @Test
    public void keyboardThemeSamplerSyncsLightDarkColoredAmoledAndTransparentFallback() {
        // 1. Light Gboard theme on Dark OS (even with AMOLED pref enabled -> stays crisp Light!)
        RamblerEnhancementsSettings.writeAmoledDarkKeyboardEnabled(app, true);
        Context darkOsCtx = createUiModeContext(Configuration.UI_MODE_NIGHT_YES);

        FrameLayout lightKeyboard = new FrameLayout(darkOsCtx);
        lightKeyboard.setBackground(new ColorDrawable(0xFFECEFF1));
        TextView lightKey = new TextView(darkOsCtx);
        lightKey.setBackground(new ColorDrawable(0xFFFFFFFF));
        lightKey.setTextColor(0xFF202124);
        lightKeyboard.addView(lightKey, new FrameLayout.LayoutParams(90, 120));
        View blueActionKey = new View(darkOsCtx);
        GradientDrawable actionBg = new GradientDrawable();
        actionBg.setColor(0xFF1A73E8);
        blueActionKey.setBackground(actionBg);
        lightKeyboard.addView(blueActionKey, new FrameLayout.LayoutParams(120, 120));
        layoutViewHierarchy(lightKeyboard, 1080, 600);

        RamblerKeyboardThemeSampler.KeyboardPalette lightPal =
                RamblerKeyboardThemeSampler.sampleFromInputView(darkOsCtx, lightKeyboard);
        assertFalse("Light Gboard on Dark OS must produce light palette", lightPal.dark);
        assertFalse("Light Gboard must NOT activate AMOLED black override", lightPal.amoled);
        assertEquals(0xFFECEFF1, lightPal.surface);
        assertEquals(0xFFFFFFFF, lightPal.surfaceElevated);
        assertEquals(0xFF202124, lightPal.foreground);
        assertEquals(0xFF1A73E8, lightPal.accent);
        assertTrue(RamblerKeyboardThemeSampler.contrastRatio(lightPal.foreground, lightPal.surface) >= 4.5);
        assertTrue(RamblerKeyboardThemeSampler.contrastRatio(lightPal.onAccent, lightPal.accent) >= 4.5);
        assertTrue(RamblerKeyboardThemeSampler.contrastRatio(lightPal.badgeFg, lightPal.badgeBg) >= 4.5);

        // 2. Dark Gboard theme (wrapped in LayerDrawable + InsetDrawable + GradientDrawable) on Light OS
        RamblerEnhancementsSettings.writeAmoledDarkKeyboardEnabled(app, false);
        Context lightOsCtx = createUiModeContext(Configuration.UI_MODE_NIGHT_NO);

        FrameLayout darkKeyboard = new FrameLayout(lightOsCtx);
        GradientDrawable darkGrad = new GradientDrawable();
        darkGrad.setColor(0xFF1E2025);
        InsetDrawable wrappedDark = new InsetDrawable(darkGrad, 0);
        LayerDrawable layeredDark = new LayerDrawable(new Drawable[] {
                new ColorDrawable(0x00000000), wrappedDark
        });
        LinearLayout darkBody = new LinearLayout(lightOsCtx);
        darkBody.setBackground(layeredDark);
        TextView darkKey = new TextView(lightOsCtx);
        darkKey.setBackground(new ColorDrawable(0xFF32353D));
        darkKey.setTextColor(0xFFE8EAED);
        darkBody.addView(darkKey, new LinearLayout.LayoutParams(90, 120));
        darkKeyboard.addView(darkBody, new FrameLayout.LayoutParams(1080, 560));
        layoutViewHierarchy(darkKeyboard, 1080, 600);

        RamblerKeyboardThemeSampler.KeyboardPalette darkPal =
                RamblerKeyboardThemeSampler.sampleFromInputView(lightOsCtx, darkKeyboard);
        assertTrue("Dark Gboard on Light OS must produce dark palette", darkPal.dark);
        assertFalse(darkPal.amoled);
        assertEquals(0xFF1E2025, darkPal.surface);
        assertEquals(0xFF32353D, darkPal.surfaceElevated);
        assertEquals(0xFFE8EAED, darkPal.foreground);

        // 3. AMOLED Dark Keyboard override forces pure #000000 surface on dark keyboard
        RamblerEnhancementsSettings.writeAmoledDarkKeyboardEnabled(app, true);
        RamblerKeyboardThemeSampler.KeyboardPalette amoledPal =
                RamblerKeyboardThemeSampler.sampleFromInputView(lightOsCtx, darkKeyboard);
        assertTrue(amoledPal.dark);
        assertTrue(amoledPal.amoled);
        assertEquals(Color.BLACK, amoledPal.surface);
        assertTrue(RamblerKeyboardThemeSampler.contrastRatio(amoledPal.foreground, amoledPal.surface) >= 4.5);
        RamblerEnhancementsSettings.writeAmoledDarkKeyboardEnabled(app, false);

        // 4. Colored custom theme with bright yellow accent + low-contrast text enforces readable contrast
        FrameLayout coloredKeyboard = new FrameLayout(lightOsCtx);
        GradientDrawable tealBg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM, new int[] {0xFF0D3B49, 0xFF0A2E39});
        coloredKeyboard.setBackground(tealBg);
        TextView lowContrastKey = new TextView(lightOsCtx);
        lowContrastKey.setBackground(new ColorDrawable(0xFF165566));
        lowContrastKey.setTextColor(0xFF103F4E); // Deliberately unreadable on #0D3B49
        coloredKeyboard.addView(lowContrastKey, new FrameLayout.LayoutParams(90, 120));
        View yellowAction = new View(lightOsCtx);
        yellowAction.setBackground(new ColorDrawable(0xFFFFEB3B));
        coloredKeyboard.addView(yellowAction, new FrameLayout.LayoutParams(110, 120));
        layoutViewHierarchy(coloredKeyboard, 1080, 600);

        RamblerKeyboardThemeSampler.KeyboardPalette coloredPal =
                RamblerKeyboardThemeSampler.sampleFromInputView(lightOsCtx, coloredKeyboard);
        assertTrue(coloredPal.dark);
        assertEquals(0xFF0D3B49, coloredPal.surface);
        assertEquals(0xFFFFEB3B, coloredPal.accent);
        assertTrue("Unreadable text must be upgraded to >= 4.5:1 contrast",
                RamblerKeyboardThemeSampler.contrastRatio(coloredPal.foreground, coloredPal.surface) >= 4.5);
        assertTrue("onAccent against bright yellow must be dark high-contrast ink",
                RamblerKeyboardThemeSampler.contrastRatio(coloredPal.onAccent, coloredPal.accent) >= 4.5);
        assertTrue(RamblerKeyboardThemeSampler.isDarkColor(coloredPal.onAccent));

        // 5. Frosted Glass / transparent drawable (alpha < 64) falls back to OS night mode
        FrameLayout frostedKeyboard = new FrameLayout(lightOsCtx);
        frostedKeyboard.setBackground(new ColorDrawable(0x28000000)); // alpha = 40 < 64
        layoutViewHierarchy(frostedKeyboard, 1080, 600);
        RamblerKeyboardThemeSampler.KeyboardPalette frostedOnLight =
                RamblerKeyboardThemeSampler.sampleFromInputView(lightOsCtx, frostedKeyboard);
        assertFalse("Transparent surface on Light OS must fall back to light", frostedOnLight.dark);

        RamblerKeyboardThemeSampler.KeyboardPalette frostedOnDark =
                RamblerKeyboardThemeSampler.sampleFromInputView(darkOsCtx, frostedKeyboard);
        assertTrue("Transparent surface on Dark OS must fall back to dark", frostedOnDark.dark);

        // 6. Live runtime samples primary InputView BEFORE hiding it in enterFloatingMode
        TestImeHarness ime = createImeHarness(1080, 2400);
        ime.primaryInputView.setBackground(new ColorDrawable(0xFF0D3B49));
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app);
        ShadowLooper.idleMainLooper();
        RamblerKeyboardThemeSampler.KeyboardPalette livePal =
                RamblerVoiceOrbRuntime.getActiveKeyboardPaletteForTesting();
        assertNotNull(livePal);
        assertEquals(0xFF0D3B49, livePal.surface);
        assertEquals(livePal, RamblerVoiceOrbRuntime.getToolbarViewForTesting().getKeyboardPaletteForTesting());
        assertEquals(livePal, RamblerVoiceOrbRuntime.getRadialWheelViewForTesting().getKeyboardPaletteForTesting());
    }

    @Test
    public void orbContextualBackspaceChipAutoAlwaysOffModesTapHoldAndTouchableRegionUnion() {
        FakeLanguageBackend langBackend = new FakeLanguageBackend(createSampleLanguages(3));
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(langBackend);

        // Place Circular Orb on the RIGHT edge of screen; default v40.8.0 mode is Auto-hide ("auto")
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(app, true);
        RamblerEnhancementsSettings.writeFloatingOrbPosition(app, 0.96f, 0.50f);
        assertEquals(RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO,
                RamblerEnhancementsSettings.readOrbBackspaceChipMode(app));
        // Explicitly test Auto (Smart + auto-hide when idle) lifecycle first
        RamblerEnhancementsSettings.writeOrbBackspaceChipMode(
                app, RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO);
        assertEquals(RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO,
                RamblerEnhancementsSettings.readOrbBackspaceChipMode(app));

        TestImeHarness ime = createImeHarness(1080, 2400);
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app);
        ShadowLooper.idleMainLooper();
        measureAndLayoutOverlay(ime);

        RamblerFloatingVoiceToolbarView orb = RamblerVoiceOrbRuntime.getToolbarViewForTesting();
        View chip = RamblerVoiceOrbRuntime.getBackspaceChipViewForTesting();
        assertNotNull(orb);
        assertNotNull(chip);

        // Auto mode: hidden while Orb is idle on an empty box
        assertEquals("Auto mode must hide backspace chip while Orb is idle",
                View.GONE, chip.getVisibility());

        // Dictation commit -> pops in on INWARD (LEFT) side of right-docked Orb!
        ime.ic.committedTextBuffer.append("hello world");
        RamblerVoiceOrbRuntime.onDictationCommitted();
        ShadowLooper.idleMainLooper();
        measureAndLayoutOverlay(ime);

        assertEquals("Auto mode must show backspace chip after dictation commit",
                View.VISIBLE, chip.getVisibility());
        FrameLayout.LayoutParams orbLp = (FrameLayout.LayoutParams) orb.getLayoutParams();
        FrameLayout.LayoutParams chipLp = (FrameLayout.LayoutParams) chip.getLayoutParams();
        assertTrue("Right-side Orb must dock backspace chip on its LEFT (inward) side",
                chipLp.leftMargin + chip.getWidth() <= orbLp.leftMargin + 4);

        // TOUCHABLE_INSETS_REGION MUST include Orb + visible backspace chip + visible send chip!
        View sendChip = RamblerVoiceOrbRuntime.getSendChipViewForTesting();
        assertNotNull(sendChip);
        assertEquals("Default Auto mode must also show contextual Send satellite chip",
                View.VISIBLE, sendChip.getVisibility());
        InputMethodService.Insets insetsWithChip = new InputMethodService.Insets();
        RamblerVoiceOrbRuntime.adjustComputeInsets(ime.service, insetsWithChip);
        List<Rect> touchRectsWithChip = RamblerVoiceOrbRuntime.getLastTouchableRectsForTesting();
        assertEquals("Touchable region must union Orb + visible backspace chip + visible send chip",
                3, touchRectsWithChip.size());
        assertTrue("Touchable region must contain Orb center",
                anyRectContains(touchRectsWithChip,
                        orb.getLeft() + orb.getWidth() / 2, orb.getTop() + orb.getHeight() / 2));
        assertTrue("Touchable region must contain visible backspace chip center",
                anyRectContains(touchRectsWithChip,
                        chip.getLeft() + chip.getWidth() / 2, chip.getTop() + chip.getHeight() / 2));
        assertTrue("Touchable region must contain visible send chip center",
                anyRectContains(touchRectsWithChip,
                        sendChip.getLeft() + sendChip.getWidth() / 2, sendChip.getTop() + sendChip.getHeight() / 2));
        assertFalse("Unrelated app pixels must remain pass-through",
                anyRectContains(touchRectsWithChip, 40, 40));

        // Render chip on Canvas cleanly
        Bitmap chipBmp = Bitmap.createBitmap(
                Math.max(1, chip.getWidth()), Math.max(1, chip.getHeight()), Bitmap.Config.ARGB_8888);
        chip.draw(new Canvas(chipBmp));

        // Single tap deletes 1 char AND resets 7,000ms auto-hide timer
        ShadowLooper.idleMainLooper(5000L, TimeUnit.MILLISECONDS);
        assertEquals(View.VISIBLE, chip.getVisibility());
        long t = SystemClock.uptimeMillis();
        dispatchLocalTouch(chip, t, t, MotionEvent.ACTION_DOWN, chip.getWidth() * 0.5f, chip.getHeight() * 0.5f);
        dispatchLocalTouch(chip, t, t + 30L, MotionEvent.ACTION_UP, chip.getWidth() * 0.5f, chip.getHeight() * 0.5f);
        assertEquals(1, ime.ic.deleteCount);

        // 5,000ms after tap (10,000ms after commit) -> still visible because tap reset timer!
        ShadowLooper.idleMainLooper(5000L, TimeUnit.MILLISECONDS);
        assertEquals("Tap on backspace chip must reset 7s auto-hide timer",
                View.VISIBLE, chip.getVisibility());

        // Hold repeat (340ms initial + 60ms interval) -> multiple deletions, resets timer on release
        int beforeHold = ime.ic.deleteCount;
        t = SystemClock.uptimeMillis();
        dispatchLocalTouch(chip, t, t, MotionEvent.ACTION_DOWN, chip.getWidth() * 0.5f, chip.getHeight() * 0.5f);
        ShadowLooper.idleMainLooper(560L, TimeUnit.MILLISECONDS); // 340ms + ~3x 60ms repeats
        dispatchLocalTouch(chip, t, t + 570L, MotionEvent.ACTION_UP, chip.getWidth() * 0.5f, chip.getHeight() * 0.5f);
        assertTrue("Press-and-hold on backspace chip must repeat delete (got " + (ime.ic.deleteCount - beforeHold) + ")",
                ime.ic.deleteCount - beforeHold >= 3);

        // Advancing past 7,000ms with no interaction -> auto-tucks away cleanly!
        ShadowLooper.idleMainLooper(7200L, TimeUnit.MILLISECONDS);
        assertEquals("Auto mode chip must hide after 7,000ms idle",
                View.GONE, chip.getVisibility());

        InputMethodService.Insets insetsAfterHide = new InputMethodService.Insets();
        RamblerVoiceOrbRuntime.adjustComputeInsets(ime.service, insetsAfterHide);
        List<Rect> touchRectsAfterHide = RamblerVoiceOrbRuntime.getLastTouchableRectsForTesting();
        assertEquals("After auto-hide only Orb rect should remain touchable",
                1, touchRectsAfterHide.size());
        assertFalse("Hidden backspace chip area must pass through to underlying app",
                anyRectContains(touchRectsAfterHide,
                        chip.getLeft() + chip.getWidth() / 2, chip.getTop() + chip.getHeight() / 2));

        // Always mode: stays visible immediately with Split Wings (⌫ LEFT, ➤ RIGHT) even near left edge!
        RamblerVoiceOrbRuntime.exitFloatingMode();
        ShadowLooper.idleMainLooper();
        RamblerEnhancementsSettings.writeOrbBackspaceChipMode(
                app, RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_ALWAYS);
        RamblerEnhancementsSettings.writeFloatingOrbPosition(app, 0.04f, 0.50f);
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app);
        ShadowLooper.idleMainLooper();
        measureAndLayoutOverlay(ime);

        orb = RamblerVoiceOrbRuntime.getToolbarViewForTesting();
        chip = RamblerVoiceOrbRuntime.getBackspaceChipViewForTesting();
        sendChip = RamblerVoiceOrbRuntime.getSendChipViewForTesting();
        assertEquals("Always mode must show backspace wing immediately",
                View.VISIBLE, chip.getVisibility());
        assertEquals("Always mode must show send wing immediately",
                View.VISIBLE, sendChip.getVisibility());
        orbLp = (FrameLayout.LayoutParams) orb.getLayoutParams();
        chipLp = (FrameLayout.LayoutParams) chip.getLayoutParams();
        FrameLayout.LayoutParams sendLp = (FrameLayout.LayoutParams) sendChip.getLayoutParams();
        assertTrue("Left-wall Orb must keep ⌫ strictly LEFT of ➤ (diagonal lift above/below wall)",
                chipLp.leftMargin < sendLp.leftMargin);
        assertTrue("Left-wall Orb must keep ➤ on its RIGHT side",
                sendLp.leftMargin >= orbLp.leftMargin + orb.getWidth() - 4);

        // Off mode: never shown even right after dictation commit
        RamblerVoiceOrbRuntime.exitFloatingMode();
        ShadowLooper.idleMainLooper();
        RamblerEnhancementsSettings.writeOrbBackspaceChipMode(
                app, RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_OFF);
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app);
        ShadowLooper.idleMainLooper();
        RamblerVoiceOrbRuntime.onDictationCommitted();
        ShadowLooper.idleMainLooper();
        assertEquals("Off mode must never show backspace chip",
                View.GONE, RamblerVoiceOrbRuntime.getBackspaceChipViewForTesting().getVisibility());
    }

    @Test
    public void radialWheelQuickActionsLayoutFull360CoverageAndRuntimeUndoSendExecution() {
        float deadzone = 40f;
        float probeDist = 120f;

        for (int langCount = 0; langCount <= 6; langCount++) {
            List<RamblerVoiceOrbLanguageBridge.LanguageOption> langs = createSampleLanguages(langCount);

            // Standard mode (includeQuickActions = false): Top-split Toolbar + Settings + Keyboard + langs
            List<RamblerRadialWheelView.Sector> standard =
                    RamblerRadialWheelView.buildSectors(RamblerRadialWheelView.MODE_ORB_WHEEL, langs, false);
            assertEquals(langCount + 3, standard.size());
            for (RamblerRadialWheelView.Sector s : standard) {
                assertNotEquals(RamblerRadialWheelView.ACTION_UNDO_LAST, s.type);
                assertNotEquals(RamblerRadialWheelView.ACTION_SEND_ENTER, s.type);
            }

            // Quick Actions mode (includeQuickActions = true): Toolbar 11h, Settings 1h, Keyboard 6h, Undo lower-left, Send lower-right
            List<RamblerRadialWheelView.Sector> qa =
                    RamblerRadialWheelView.buildSectors(RamblerRadialWheelView.MODE_ORB_WHEEL, langs, true);
            assertEquals("Expected langCount + 5 sectors for N=" + langCount, langCount + 5, qa.size());

            assertEquals(-1, RamblerRadialWheelView.computeSectorIndex(0f, 0f, deadzone, qa));
            int topLeftIdx = RamblerRadialWheelView.computeSectorIndex(
                    -probeDist * 0.42f, -probeDist * 0.91f, deadzone, qa);
            assertEquals(RamblerRadialWheelView.ACTION_EXPAND_TOOLBAR, qa.get(topLeftIdx).type);
            int topRightIdx = RamblerRadialWheelView.computeSectorIndex(
                    probeDist * 0.42f, -probeDist * 0.91f, deadzone, qa);
            assertEquals(RamblerRadialWheelView.ACTION_OPEN_SETTINGS, qa.get(topRightIdx).type);
            int botIdx = RamblerRadialWheelView.computeSectorIndex(0f, probeDist, deadzone, qa);
            assertEquals(RamblerRadialWheelView.ACTION_FULL_KEYBOARD, qa.get(botIdx).type);

            int undoCount = 0;
            int sendCount = 0;
            int langHits = 0;
            float totalSweep = 0f;
            for (int i = 0; i < qa.size(); i++) {
                RamblerRadialWheelView.Sector s = qa.get(i);
                totalSweep += s.sweepDeg;
                double rad = Math.toRadians(s.midDeg);
                float px = (float) (Math.cos(rad) * probeDist);
                float py = (float) (Math.sin(rad) * probeDist);
                assertEquals("Sector " + i + " mid-angle must hit itself (N=" + langCount + ")",
                        i, RamblerRadialWheelView.computeSectorIndex(px, py, deadzone, qa));
                if (s.type == RamblerRadialWheelView.ACTION_UNDO_LAST) {
                    undoCount++;
                    assertTrue("Undo must sit on left/lower-left arc (midDeg=" + s.midDeg + ")",
                            s.midDeg >= 90f && s.midDeg <= 270f);
                } else if (s.type == RamblerRadialWheelView.ACTION_SEND_ENTER) {
                    sendCount++;
                    assertTrue("Send must sit on right/lower-right arc (midDeg=" + s.midDeg + ")",
                            s.midDeg <= 90f || s.midDeg >= 270f);
                } else if (s.type == RamblerRadialWheelView.TYPE_LANGUAGE) {
                    langHits++;
                }
            }
            assertEquals(1, undoCount);
            assertEquals(1, sendCount);
            assertEquals(langCount, langHits);
            assertEquals("Full 360 degree coverage required for N=" + langCount, 360f, totalSweep, 0.05f);

            // Verify every single integer degree 0..359 hits exactly 1 sector with zero gaps/overlaps
            for (int deg = 0; deg < 360; deg++) {
                double rad = Math.toRadians(deg + 0.37);
                float px = (float) (Math.cos(rad) * probeDist);
                float py = (float) (Math.sin(rad) * probeDist);
                assertTrue("Degree " + deg + " must hit a sector for N=" + langCount,
                        RamblerRadialWheelView.computeSectorIndex(px, py, deadzone, qa) >= 0);
            }
        }

        // Verify exact 8-arg open(mode, anchorX, anchorY, pointerX, pointerY, langs, activeLangId, true) + Canvas render
        RamblerRadialWheelView wheelView = new RamblerRadialWheelView(app);
        wheelView.layout(0, 0, 1080, 2400);
        assertTrue(wheelView.open(
                RamblerRadialWheelView.MODE_ORB_WHEEL,
                540f, 1200f, 540f, 1200f,
                createSampleLanguages(3),
                "\u09ac\u09be\u0982\u09b2\u09be",
                true));
        assertEquals(8, wheelView.getSectorsForTesting().size());
        Bitmap wheelBmp = Bitmap.createBitmap(1080, 2400, Bitmap.Config.ARGB_8888);
        wheelView.draw(new Canvas(wheelBmp));

        // End-to-end runtime quick actions in RamblerVoiceOrbRuntime
        FakeLanguageBackend langBackend = new FakeLanguageBackend(createSampleLanguages(3));
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(langBackend);
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(app, true);
        RamblerEnhancementsSettings.writeRadialWheelQuickActionsEnabled(app, true);

        TestImeHarness ime = createImeHarness(1080, 2400);
        ime.editorInfo.imeOptions = EditorInfo.IME_ACTION_SEND;
        ime.ic.committedTextBuffer.append("Hello world");
        RamblerVoiceCommandRuntime.recordDictationCommit(ime.editorInfo, "Hello world");

        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app);
        ShadowLooper.idleMainLooper();
        measureAndLayoutOverlay(ime);

        RamblerFloatingVoiceToolbarView orb = RamblerVoiceOrbRuntime.getToolbarViewForTesting();
        RamblerRadialWheelView runtimeWheel = RamblerVoiceOrbRuntime.getRadialWheelViewForTesting();
        assertNotNull(orb);
        assertNotNull(runtimeWheel);

        // Hold 220ms -> slide onto ACTION_UNDO_LAST -> undoes last dictation & shows feedback pill!
        long t = SystemClock.uptimeMillis();
        float cx = orb.getWidth() * 0.5f;
        float cy = orb.getHeight() * 0.5f;
        dispatchLocalTouch(orb, t, t, MotionEvent.ACTION_DOWN, cx, cy);
        ShadowLooper.idleMainLooper(240L, TimeUnit.MILLISECONDS);
        assertTrue(RamblerVoiceOrbRuntime.isRadialWheelOpen());

        RamblerRadialWheelView.Sector undoSector = findSectorByType(
                runtimeWheel.getSectorsForTesting(), RamblerRadialWheelView.ACTION_UNDO_LAST);
        assertNotNull("Wheel must include ACTION_UNDO_LAST when quick actions enabled", undoSector);
        slideAndReleaseOnSector(orb, runtimeWheel, undoSector, t, cx, cy);
        ShadowLooper.idleMainLooper();

        assertEquals("Undo quick action must delete last committed dictation",
                "", ime.ic.committedTextBuffer.toString());
        TextView feedbackPill = RamblerVoiceOrbRuntime.getFeedbackPillViewForTesting();
        assertNotNull(feedbackPill);
        assertEquals("\u21a9 Undid", feedbackPill.getText().toString());

        // Hold 220ms -> slide onto ACTION_SEND_ENTER ("Enter") -> performs IME_ACTION_SEND & shows Enter pill!
        t += 500L;
        dispatchLocalTouch(orb, t, t, MotionEvent.ACTION_DOWN, cx, cy);
        ShadowLooper.idleMainLooper(240L, TimeUnit.MILLISECONDS);
        RamblerRadialWheelView.Sector sendSector = findSectorByType(
                runtimeWheel.getSectorsForTesting(), RamblerRadialWheelView.ACTION_SEND_ENTER);
        assertNotNull("Wheel must include ACTION_SEND_ENTER when quick actions enabled", sendSector);
        assertEquals("Radial wheel Enter sector must be labeled Enter", "Enter", sendSector.shortLabel);
        slideAndReleaseOnSector(orb, runtimeWheel, sendSector, t, cx, cy);
        ShadowLooper.idleMainLooper();

        assertEquals(EditorInfo.IME_ACTION_SEND, ime.ic.lastEditorAction);
        feedbackPill = RamblerVoiceOrbRuntime.getFeedbackPillViewForTesting();
        assertNotNull(feedbackPill);
        assertEquals("\u21b5 Enter", feedbackPill.getText().toString());
    }

    @Test
    public void commandFeedbackPillAndVoiceCommandControlBridgesWorkEndToEnd() {
        FakeLanguageBackend langBackend = new FakeLanguageBackend(createSampleLanguages(3));
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(langBackend);
        TestImeHarness ime = createImeHarness(1080, 2400);

        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app);
        ShadowLooper.idleMainLooper();
        measureAndLayoutOverlay(ime);

        // 1. Voice-command language switching bridge ("bn", "mixed", "en")
        assertTrue(RamblerVoiceOrbRuntime.switchLanguageByQuery(app, "bn"));
        ShadowLooper.idleMainLooper();
        assertEquals("\u09ac\u09be\u0982\u09b2\u09be", langBackend.active.badge);
        assertEquals("\u09ac\u09be\u0982\u09b2\u09be",
                RamblerVoiceOrbRuntime.getToolbarViewForTesting().getActiveLanguageBadge());

        assertTrue(RamblerVoiceOrbRuntime.switchLanguageByQuery(app, "mixed"));
        ShadowLooper.idleMainLooper();
        assertEquals("abc\u2192\u09ac\u09be\u0982", langBackend.active.badge);

        assertTrue(RamblerVoiceOrbRuntime.switchLanguageByQuery(app, "english"));
        ShadowLooper.idleMainLooper();
        assertEquals("US", langBackend.active.badge);

        // 2. shrinkToOrb() and expandFromOrb() bridges
        assertFalse(RamblerVoiceOrbRuntime.isShrunkOrbMode());
        RamblerVoiceOrbRuntime.shrinkToOrb();
        ShadowLooper.idleMainLooper();
        assertTrue(RamblerVoiceOrbRuntime.isShrunkOrbMode());

        RamblerVoiceOrbRuntime.expandFromOrb();
        ShadowLooper.idleMainLooper();
        assertFalse(RamblerVoiceOrbRuntime.isShrunkOrbMode());

        // 3. showCommandFeedbackPill with undoAction -> tappable once + Region.Op.UNION + auto-dismiss
        AtomicInteger undoCalls = new AtomicInteger(0);
        RamblerVoiceOrbRuntime.showCommandFeedbackPill("Cleared text", new Runnable() {
            @Override
            public void run() {
                undoCalls.incrementAndGet();
            }
        });
        ShadowLooper.idleMainLooper();
        measureAndLayoutOverlay(ime);

        TextView pill = RamblerVoiceOrbRuntime.getFeedbackPillViewForTesting();
        assertNotNull(pill);
        assertTrue(pill.getText().toString().contains("Cleared text"));
        assertTrue(pill.getText().toString().contains("Undo"));

        InputMethodService.Insets pillInsets = new InputMethodService.Insets();
        RamblerVoiceOrbRuntime.adjustComputeInsets(ime.service, pillInsets);
        List<Rect> pillTouchRects = RamblerVoiceOrbRuntime.getLastTouchableRectsForTesting();
        assertTrue("Touchable region must include feedback pill center via Region.Op.UNION",
                anyRectContains(pillTouchRects,
                        pill.getLeft() + pill.getWidth() / 2, pill.getTop() + pill.getHeight() / 2));

        // Double click invokes undoAction strictly once and dismisses pill
        pill.performClick();
        pill.performClick();
        assertEquals(1, undoCalls.get());
        assertNull(RamblerVoiceOrbRuntime.getFeedbackPillViewForTesting());

        // Pill without undoAction auto-dismisses after 2,600ms
        RamblerVoiceOrbRuntime.showCommandFeedbackPill("New line", null);
        ShadowLooper.idleMainLooper();
        assertNotNull(RamblerVoiceOrbRuntime.getFeedbackPillViewForTesting());
        ShadowLooper.idleMainLooper(2800L, TimeUnit.MILLISECONDS);
        assertNull(RamblerVoiceOrbRuntime.getFeedbackPillViewForTesting());
    }

    @Test
    public void borderWaveformPreviewViewDrawsListeningProcessingAndCommitSweepCleanly() {
        RamblerBorderWaveformPreviewView preview = new RamblerBorderWaveformPreviewView(app);
        int w = 720;
        int h = 184;
        preview.measure(
                View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
        preview.layout(0, 0, w, h);

        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);

        String[] listeningStyles = {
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
                RamblerWaveformSettings.LISTENING_STOCK,
                RamblerWaveformSettings.LISTENING_STOCK_GRADIENT
        };
        for (String style : listeningStyles) {
            RamblerWaveformSettings.SettingsSnapshot snap =
                    RamblerWaveformSettings.defaultSnapshot().withListeningStyle(style);
            preview.setPreviewState(snap, RamblerBorderWaveformRenderer.STAGE_LISTENING);
            assertEquals(RamblerBorderWaveformRenderer.STAGE_LISTENING, preview.getPreviewStageForTesting());
            preview.draw(canvas);
            preview.draw(canvas);
        }

        String[] processingStyles = {
                RamblerWaveformSettings.PROCESSING_FLOW,
                RamblerWaveformSettings.PROCESSING_PULSE,
                RamblerWaveformSettings.PROCESSING_SWEEP,
                RamblerWaveformSettings.PROCESSING_COMET_ORBIT,
                RamblerWaveformSettings.PROCESSING_THINKING_WAVE,
                RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE,
                RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER,
                RamblerWaveformSettings.PROCESSING_PERPLEXITY_SONAR,
                RamblerWaveformSettings.PROCESSING_CLAUDE_SPARK,
                RamblerWaveformSettings.PROCESSING_GEMINI_STARLIGHT
        };
        for (String style : processingStyles) {
            RamblerWaveformSettings.SettingsSnapshot snap =
                    RamblerWaveformSettings.defaultSnapshot().withProcessingStyle(style);
            preview.setPreviewState(snap, RamblerBorderWaveformRenderer.STAGE_PROCESSING);
            assertEquals(RamblerBorderWaveformRenderer.STAGE_PROCESSING, preview.getPreviewStageForTesting());
            preview.draw(canvas);
        }

        // Trigger celebratory 280ms Commit Sweep on both Orb & Horizontal Pill
        preview.triggerCommitSweep();
        preview.draw(canvas);
        preview.draw(canvas);

        // Compact narrow layout + AMOLED mode also renders cleanly
        RamblerEnhancementsSettings.writeAmoledDarkKeyboardEnabled(app, true);
        preview.measure(
                View.MeasureSpec.makeMeasureSpec(440, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(160, View.MeasureSpec.EXACTLY));
        preview.layout(0, 0, 440, 160);
        preview.draw(new Canvas(Bitmap.createBitmap(440, 160, Bitmap.Config.ARGB_8888)));

        // Verify independent custom Orb border settings work cleanly on RamblerFloatingVoiceToolbarView
        RamblerWaveformSettings.writeOrbBorderFollowsWaveform(app, false);
        RamblerWaveformSettings.writeOrbListeningStyle(app, RamblerWaveformSettings.LISTENING_AURORA_WAVE);
        assertEquals(RamblerWaveformSettings.LISTENING_AURORA_WAVE,
                RamblerWaveformSettings.orbBorderSnapshot(app).getListeningStyle());
        RamblerFloatingVoiceToolbarView orbView = new RamblerFloatingVoiceToolbarView(app);
        orbView.setMode(true, true);
        orbView.measure(
                View.MeasureSpec.makeMeasureSpec(200, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(200, View.MeasureSpec.AT_MOST));
        orbView.layout(0, 0, orbView.getMeasuredWidth(), orbView.getMeasuredHeight());
        orbView.setVoiceStage(RamblerBorderWaveformRenderer.STAGE_LISTENING);
        orbView.setSpeechLevel(65);
        orbView.draw(new Canvas(Bitmap.createBitmap(
                Math.max(1, orbView.getWidth()), Math.max(1, orbView.getHeight()), Bitmap.Config.ARGB_8888)));
    }

    // ---- Test Fixtures & Helpers ----

    private static List<RamblerVoiceOrbLanguageBridge.LanguageOption> createSampleLanguages(int count) {
        String[][] specs = {
                {"US", "English (US)", "en-US", "qwerty"},
                {"\u09ac\u09be\u0982\u09b2\u09be", "\u09ac\u09be\u0982\u09b2\u09be", "bn-BD", "ime_bengali_bangladesh"},
                {"abc\u2192\u09ac\u09be\u0982", "Bangla (abc\u2192\u09ac\u09be\u0982)", "bn-XU", "transliteration"},
                {"HI", "Hindi", "hi-IN", "hindi"},
                {"AR", "Arabic", "ar", "arabic"},
                {"ES", "Spanish", "es-ES", "qwerty"}
        };
        List<RamblerVoiceOrbLanguageBridge.LanguageOption> list =
                new ArrayList<RamblerVoiceOrbLanguageBridge.LanguageOption>(count);
        for (int i = 0; i < count && i < specs.length; i++) {
            list.add(new RamblerVoiceOrbLanguageBridge.LanguageOption(
                    "entry_" + i, specs[i][0], specs[i][1], specs[i][2], specs[i][3], i == 0));
        }
        return list;
    }

    private static void tapButton(RamblerFloatingVoiceToolbarView view, int buttonId) {
        RectF r = view.getButtonBoundsForTesting(buttonId);
        assertFalse("Button " + buttonId + " rect must be laid out", r.isEmpty());
        long t = SystemClock.uptimeMillis();
        dispatchLocalTouch(view, t, t, MotionEvent.ACTION_DOWN, r.centerX(), r.centerY());
        dispatchLocalTouch(view, t, t + 30L, MotionEvent.ACTION_UP, r.centerX(), r.centerY());
    }

    private static void dispatchLocalTouch(
            View view, long downTime, long eventTime, int action, float x, float y) {
        MotionEvent ev = MotionEvent.obtain(downTime, eventTime, action, x, y, 0);
        try {
            view.onTouchEvent(ev);
        } finally {
            ev.recycle();
        }
    }

    private static void measureAndLayoutOverlay(TestImeHarness ime) {
        FrameLayout overlay = RamblerVoiceOrbRuntime.getOverlayContainerForTesting();
        if (overlay == null) {
            return;
        }
        int w = ime.decorView.getWidth();
        int h = ime.decorView.getHeight();
        overlay.measure(
                View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
        overlay.layout(0, 0, w, h);
    }

    private FakeAgenticExtension installFakeAgenticExtension() {
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = FakeAgenticExtension.class.getName();
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = "isActive";
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD = "trigger";
        RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD = "context";
        FakeAgenticExtension ext = new FakeAgenticExtension(app);
        RamblerSpacebarTrigger.onAgenticExtensionCreated(ext);
        return ext;
    }

    public static final class FakeAgenticExtension {
        public final Context context;
        public final AtomicInteger triggerCount = new AtomicInteger(0);

        public FakeAgenticExtension(Context context) {
            this.context = context;
        }

        public boolean isActive() {
            return true;
        }

        public boolean trigger() {
            triggerCount.incrementAndGet();
            return true;
        }
    }

    private static class FakeLanguageBackend implements RamblerVoiceOrbLanguageBridge.Backend {
        final List<RamblerVoiceOrbLanguageBridge.LanguageOption> options;
        RamblerVoiceOrbLanguageBridge.LanguageOption active;

        FakeLanguageBackend(List<RamblerVoiceOrbLanguageBridge.LanguageOption> initial) {
            this.options = new ArrayList<RamblerVoiceOrbLanguageBridge.LanguageOption>(initial);
            this.active = initial.isEmpty() ? null : initial.get(0);
        }

        @Override
        public List<RamblerVoiceOrbLanguageBridge.LanguageOption> getEnabledLanguages(Context context) {
            List<RamblerVoiceOrbLanguageBridge.LanguageOption> copy =
                    new ArrayList<RamblerVoiceOrbLanguageBridge.LanguageOption>(options.size());
            for (RamblerVoiceOrbLanguageBridge.LanguageOption opt : options) {
                boolean isAct = active != null && opt.badge.equals(active.badge);
                copy.add(opt.withActive(isAct));
            }
            return Collections.unmodifiableList(copy);
        }

        @Override
        public RamblerVoiceOrbLanguageBridge.LanguageOption getActiveLanguage(Context context) {
            return active;
        }

        @Override
        public boolean switchTo(Context context, RamblerVoiceOrbLanguageBridge.LanguageOption option) {
            if (option == null) {
                return false;
            }
            this.active = option.withActive(true);
            return true;
        }

        @Override
        public boolean openNativeVoiceToolbar(Context context) {
            return true;
        }

        @Override
        public boolean exitNativeVoiceToolbar(Context context) {
            return true;
        }
    }

    private static boolean anyRectContains(List<Rect> rects, int x, int y) {
        if (rects == null) {
            return false;
        }
        for (int i = 0; i < rects.size(); i++) {
            if (rects.get(i).contains(x, y)) {
                return true;
            }
        }
        return false;
    }

    private Context createUiModeContext(int nightModeFlag) {
        Configuration cfg = new Configuration(app.getResources().getConfiguration());
        cfg.uiMode = (cfg.uiMode & ~Configuration.UI_MODE_NIGHT_MASK) | nightModeFlag;
        return app.createConfigurationContext(cfg);
    }

    private static void layoutViewHierarchy(View root, int width, int height) {
        root.measure(
                View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, width, height);
    }

    private static RamblerRadialWheelView.Sector findSectorByType(
            List<RamblerRadialWheelView.Sector> sectors, int type) {
        for (RamblerRadialWheelView.Sector s : sectors) {
            if (s != null && s.type == type) {
                return s;
            }
        }
        return null;
    }

    private static void slideAndReleaseOnSector(
            RamblerFloatingVoiceToolbarView orb,
            RamblerRadialWheelView wheel,
            RamblerRadialWheelView.Sector sector,
            long downTime,
            float cx,
            float cy) {
        double rad = Math.toRadians(sector.midDeg);
        float targetOverlayX = wheel.getWheelCenterX()
                + (float) (Math.cos(rad) * wheel.getEffectiveOuterRadiusPx() * 0.72f);
        float targetOverlayY = wheel.getWheelCenterY()
                + (float) (Math.sin(rad) * wheel.getEffectiveOuterRadiusPx() * 0.72f);
        float moveLocalX = cx + (targetOverlayX - (orb.getLeft() + cx));
        float moveLocalY = cy + (targetOverlayY - (orb.getTop() + cy));
        dispatchLocalTouch(orb, downTime, downTime + 260L, MotionEvent.ACTION_MOVE, moveLocalX, moveLocalY);
        dispatchLocalTouch(orb, downTime, downTime + 290L, MotionEvent.ACTION_UP, moveLocalX, moveLocalY);
    }

    private static final class RecordingInputConnection extends BaseInputConnection {
        int deleteCount = 0;
        int lastEditorAction = EditorInfo.IME_ACTION_NONE;
        boolean enterKeySent = false;
        final StringBuilder committedTextBuffer = new StringBuilder();
        final StringBuilder textAfterCursorBuffer = new StringBuilder();
        String selectedTextOverride = null;
        boolean returnNullText = false;

        RecordingInputConnection(View targetView) {
            super(targetView, false);
        }

        @Override
        public CharSequence getSelectedText(int flags) {
            return selectedTextOverride;
        }

        @Override
        public CharSequence getTextBeforeCursor(int n, int flags) {
            if (returnNullText) {
                return null;
            }
            if (n <= 0 || committedTextBuffer.length() == 0) {
                return "";
            }
            int start = Math.max(0, committedTextBuffer.length() - n);
            return committedTextBuffer.substring(start);
        }

        @Override
        public CharSequence getTextAfterCursor(int n, int flags) {
            if (returnNullText) {
                return null;
            }
            if (n <= 0 || textAfterCursorBuffer.length() == 0) {
                return "";
            }
            int end = Math.min(textAfterCursorBuffer.length(), n);
            return textAfterCursorBuffer.substring(0, end);
        }

        @Override
        public boolean commitText(CharSequence text, int newCursorPosition) {
            if (text != null) {
                committedTextBuffer.append(text);
            }
            return true;
        }

        @Override
        public boolean deleteSurroundingTextInCodePoints(int beforeLength, int afterLength) {
            return deleteSurroundingText(beforeLength, afterLength);
        }

        @Override
        public boolean deleteSurroundingText(int beforeLength, int afterLength) {
            deleteCount += beforeLength;
            if (beforeLength > 0 && committedTextBuffer.length() > 0) {
                int remove = Math.min(beforeLength, committedTextBuffer.length());
                committedTextBuffer.delete(committedTextBuffer.length() - remove, committedTextBuffer.length());
            }
            return true;
        }

        @Override
        public boolean performEditorAction(int editorAction) {
            lastEditorAction = editorAction;
            return true;
        }

        @Override
        public boolean sendKeyEvent(KeyEvent event) {
            if (event != null
                    && event.getAction() == KeyEvent.ACTION_DOWN
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER) {
                enterKeySent = true;
            }
            return true;
        }
    }

    public static final class TestFloatingImeService extends InputMethodService {
        Dialog fakeDialog;
        InputConnection fakeIc;
        EditorInfo fakeEditorInfo;

        @Override
        public Dialog getWindow() {
            return fakeDialog;
        }

        @Override
        public InputConnection getCurrentInputConnection() {
            return fakeIc;
        }

        @Override
        public EditorInfo getCurrentInputEditorInfo() {
            return fakeEditorInfo;
        }
    }

    private static final class TestImeHarness {
        final TestFloatingImeService service;
        final ViewGroup decorView;
        final FrameLayout inputArea;
        final View primaryInputView;
        final RecordingInputConnection ic;
        final EditorInfo editorInfo;

        TestImeHarness(
                TestFloatingImeService service,
                ViewGroup decorView,
                FrameLayout inputArea,
                View primaryInputView,
                RecordingInputConnection ic,
                EditorInfo editorInfo) {
            this.service = service;
            this.decorView = decorView;
            this.inputArea = inputArea;
            this.primaryInputView = primaryInputView;
            this.ic = ic;
            this.editorInfo = editorInfo;
        }
    }

    private TestImeHarness createImeHarness(int width, int height) {
        TestFloatingImeService service =
                Robolectric.buildService(TestFloatingImeService.class).create().get();
        Dialog dialog = new Dialog(app);
        FrameLayout inputArea = new FrameLayout(app);
        inputArea.setId(android.R.id.inputArea);
        View primaryInput = new View(app);
        inputArea.addView(primaryInput, new FrameLayout.LayoutParams(width, 600));
        dialog.setContentView(inputArea);
        ViewGroup decorView = (ViewGroup) dialog.getWindow().getDecorView();
        decorView.measure(
                View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        decorView.layout(0, 0, width, height);

        RecordingInputConnection ic = new RecordingInputConnection(primaryInput);
        EditorInfo info = new EditorInfo();
        info.inputType = InputType.TYPE_CLASS_TEXT;

        service.fakeDialog = dialog;
        service.fakeIc = ic;
        service.fakeEditorInfo = info;

        RamblerVoiceOrbRuntime.onInputViewStarted(service, info);
        return new TestImeHarness(service, decorView, inputArea, primaryInput, ic, info);
    }

    // ---- v40.5.0 Orb Bugfixes & Orb Mode 2.0 UX Tests ----

    @Test
    public void languageSwitchFromOrbSuppressesGboardKeyboardPopupWithZeroFlashAndRestoresOnExit() {
        final TestImeHarness ime = createImeHarness(1080, 2400);
        // Simulate Gboard's real pga.l -> pfu.b -> ewx.p -> pib:201 -> pjz.f(0) behavior:
        // switching language re-shows primaryInputView synchronously AND asynchronously 40ms later!
        FakeLanguageBackend gboardLikeBackend = new FakeLanguageBackend(createSampleLanguages(3)) {
            @Override
            public boolean switchTo(Context context, RamblerVoiceOrbLanguageBridge.LanguageOption option) {
                boolean ok = super.switchTo(context, option);
                if (ok) {
                    ime.primaryInputView.setVisibility(View.VISIBLE);
                    new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(
                            new Runnable() {
                                @Override
                                public void run() {
                                    ime.primaryInputView.setVisibility(View.VISIBLE);
                                }
                            },
                            40L);
                }
                return ok;
            }
        };
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(gboardLikeBackend);
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(app, true);
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app);
        ShadowLooper.idleMainLooper();
        measureAndLayoutOverlay(ime);

        assertEquals(View.GONE, ime.primaryInputView.getVisibility());

        // 1. Switch to Mixed Bangla via voice command -> immediate & async Gboard re-show suppressed!
        assertTrue(RamblerVoiceOrbRuntime.switchLanguageByQuery(app, "mixed"));
        ShadowLooper.idleMainLooper();
        assertEquals("Primary Gboard InputView must stay GONE right after switch",
                View.GONE, ime.primaryInputView.getVisibility());

        // Advance past Gboard's 40ms async re-show and 60ms/200ms post-passes
        ShadowLooper.idleMainLooper(45L, TimeUnit.MILLISECONDS);
        // Even BEFORE the 60ms post-pass fires, OnPreDrawListener catches it with ZERO frames drawn!
        assertFalse("PreDraw guard must cancel the flash frame when Gboard flips InputView VISIBLE",
                RamblerVoiceOrbRuntime.triggerInputViewPreDrawGuardForTesting());
        assertEquals("PreDraw guard must immediately force primary InputView back to GONE",
                View.GONE, ime.primaryInputView.getVisibility());
        assertTrue("Subsequent PreDraw passes normally once InputView is GONE",
                RamblerVoiceOrbRuntime.triggerInputViewPreDrawGuardForTesting());

        ShadowLooper.idleMainLooper(220L, TimeUnit.MILLISECONDS);
        assertEquals("Primary Gboard InputView must stay GONE after async Gboard language reload",
                View.GONE, ime.primaryInputView.getVisibility());

        // 2. Language switch confirmation pill shows unambiguous Mixed label
        android.widget.TextView pill = RamblerVoiceOrbRuntime.getFeedbackPillViewForTesting();
        assertNotNull("Language switch must display confirmation pill", pill);
        assertEquals("MIX \u00b7 Bangla + English", pill.getText().toString());

        // 3. Even if Gboard swaps in a brand-new InputView child inside inputArea, guard hides it & exit restores both
        View swappedInputView = new View(app);
        ime.inputArea.addView(swappedInputView);
        assertEquals(View.VISIBLE, swappedInputView.getVisibility());
        assertFalse(RamblerVoiceOrbRuntime.triggerInputViewPreDrawGuardForTesting());
        assertEquals(View.GONE, swappedInputView.getVisibility());

        // 4. Exiting floating mode detaches guard and cleanly restores ALL inputArea views
        RamblerVoiceOrbRuntime.exitFloatingMode();
        ShadowLooper.idleMainLooper();
        assertEquals(View.VISIBLE, ime.primaryInputView.getVisibility());
        assertEquals(View.VISIBLE, swappedInputView.getVisibility());
        assertTrue(RamblerVoiceOrbRuntime.triggerInputViewPreDrawGuardForTesting());
    }

    @Test
    public void smallOrbMixedBadgeDisplaysMixNeverAbcAndDrawsCleanlyAcrossModes() {
        assertEquals("MIX", RamblerFloatingVoiceToolbarView.compactOrbBadge("abc\u2192\u09ac\u09be\u0982"));
        assertEquals("MIX", RamblerFloatingVoiceToolbarView.compactOrbBadge("Mixed"));
        assertEquals("\u09ac\u09be\u0982\u09b2\u09be", RamblerFloatingVoiceToolbarView.compactOrbBadge("\u09ac\u09be\u0982\u09b2\u09be"));
        assertEquals("EN", RamblerFloatingVoiceToolbarView.compactOrbBadge("EN"));
        assertEquals("EN", RamblerFloatingVoiceToolbarView.compactOrbBadge(""));
        assertTrue(RamblerFloatingVoiceToolbarView.isMixedBadge("abc\u2192\u09ac\u09be\u0982"));
        assertFalse(RamblerFloatingVoiceToolbarView.isPureBanglaBadge("abc\u2192\u09ac\u09be\u0982"));
        assertTrue(RamblerFloatingVoiceToolbarView.isPureBanglaBadge("\u09ac\u09be\u0982\u09b2\u09be"));

        List<RamblerVoiceOrbLanguageBridge.LanguageOption> sample = createSampleLanguages(3);
        assertEquals("EN \u00b7 English", RamblerVoiceOrbRuntime.formatLanguageSwitchLabel(sample.get(0)));
        assertEquals("\u09ac\u09be\u0982\u09b2\u09be \u00b7 Pure Bangla",
                RamblerVoiceOrbRuntime.formatLanguageSwitchLabel(sample.get(1)));
        assertEquals("MIX \u00b7 Bangla + English",
                RamblerVoiceOrbRuntime.formatLanguageSwitchLabel(sample.get(2)));

        // Render shrunk Orb in EN, Pure Bangla, and MIX modes to ensure zero Canvas/Paint regressions
        RamblerFloatingVoiceToolbarView orb = new RamblerFloatingVoiceToolbarView(app);
        orb.setMode(true, true);
        orb.measure(
                View.MeasureSpec.makeMeasureSpec(200, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(200, View.MeasureSpec.AT_MOST));
        orb.layout(0, 0, orb.getMeasuredWidth(), orb.getMeasuredHeight());
        for (String badge : new String[] {"EN", "\u09ac\u09be\u0982\u09b2\u09be", "abc\u2192\u09ac\u09be\u0982"}) {
            orb.setActiveLanguageBadge(badge);
            Bitmap bmp = Bitmap.createBitmap(
                    Math.max(1, orb.getWidth()), Math.max(1, orb.getHeight()), Bitmap.Config.ARGB_8888);
            orb.draw(new Canvas(bmp));
        }
    }

    @Test
    public void orbMode20QuickSendChipIdleAutoDimEdgeSnapAndBackupRoundTrip() throws Exception {
        FakeLanguageBackend langBackend = new FakeLanguageBackend(createSampleLanguages(3));
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(langBackend);
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(app, true);
        RamblerEnhancementsSettings.writeOrbEdgeSnapEnabled(app, true);
        RamblerEnhancementsSettings.writeOrbIdleDimEnabled(app, true);
        RamblerEnhancementsSettings.writeOrbSendChipEnabled(app, true);
        RamblerEnhancementsSettings.writeOrbSideDockEnabled(app, true);
        RamblerEnhancementsSettings.writeOrbBackspaceChipMode(
                app, RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO);

        TestImeHarness ime = createImeHarness(1080, 2400);
        ime.editorInfo.imeOptions = EditorInfo.IME_ACTION_SEND;
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app);
        ShadowLooper.idleMainLooper();
        measureAndLayoutOverlay(ime);

        RamblerFloatingVoiceToolbarView orb = RamblerVoiceOrbRuntime.getToolbarViewForTesting();
        View sendChip = RamblerVoiceOrbRuntime.getSendChipViewForTesting();
        assertNotNull(orb);
        assertNotNull(sendChip);

        // 1. Smart Idle Auto-Dim after 5s idle -> wakes instantly on dictation commit
        assertEquals(1.0f, orb.getAlpha(), 0.02f);
        ShadowLooper.idleMainLooper(RamblerVoiceOrbRuntime.IDLE_DIM_DELAY_MS + 500L, TimeUnit.MILLISECONDS);
        assertTrue("Orb should auto-dim after 5s idle",
                orb.getAlpha() <= RamblerVoiceOrbRuntime.IDLE_DIM_ALPHA + 0.05f);

        RamblerVoiceOrbRuntime.onDictationCommitted();
        ShadowLooper.idleMainLooper();
        measureAndLayoutOverlay(ime);
        assertEquals("Dictation commit must wake Orb back to full opacity", 1.0f, orb.getAlpha(), 0.02f);
        assertEquals(View.VISIBLE, sendChip.getVisibility());

        // Render send chip cleanly
        Bitmap sendBmp = Bitmap.createBitmap(
                Math.max(1, sendChip.getWidth()), Math.max(1, sendChip.getHeight()), Bitmap.Config.ARGB_8888);
        sendChip.draw(new Canvas(sendBmp));

        // 2. Tap 1-tap Send chip -> performs IME_ACTION_SEND & auto-tucks quick chips in Auto mode!
        long t = SystemClock.uptimeMillis();
        dispatchLocalTouch(sendChip, t, t, MotionEvent.ACTION_DOWN, sendChip.getWidth() * 0.5f, sendChip.getHeight() * 0.5f);
        dispatchLocalTouch(sendChip, t, t + 25L, MotionEvent.ACTION_UP, sendChip.getWidth() * 0.5f, sendChip.getHeight() * 0.5f);
        ShadowLooper.idleMainLooper();
        assertEquals(EditorInfo.IME_ACTION_SEND, ime.ic.lastEditorAction);
        assertEquals("Send chip tap in Auto mode must tuck chips away", View.GONE, sendChip.getVisibility());

        // 3. Magnetic Edge-Snap on drag release: dragging toward right half snaps cleanly to right safe rim
        FrameLayout.LayoutParams orbLp = (FrameLayout.LayoutParams) orb.getLayoutParams();
        float cx = orb.getWidth() * 0.5f;
        float cy = orb.getHeight() * 0.5f;
        float deltaX = Math.max(200f, 650f - (orbLp.leftMargin + cx));
        t = SystemClock.uptimeMillis();
        dispatchLocalTouch(orb, t, t, MotionEvent.ACTION_DOWN, cx, cy);
        dispatchLocalTouch(orb, t, t + 40L, MotionEvent.ACTION_MOVE, cx + deltaX, cy);
        dispatchLocalTouch(orb, t, t + 80L, MotionEvent.ACTION_UP, cx + deltaX, cy);
        ShadowLooper.idleMainLooper();
        FrameLayout.LayoutParams snappedLp = (FrameLayout.LayoutParams) orb.getLayoutParams();
        assertTrue("Edge-snap must park right-half drag near right screen edge (left=" + snappedLp.leftMargin + ")",
                snappedLp.leftMargin + orb.getWidth() >= 1040);

        // 4. Backup & Restore preserves all Orb Mode 2.0/2.5 toggles
        String json = RamblerBackupManager.exportJson(app);
        RamblerEnhancementsSettings.writeOrbSendChipEnabled(app, false);
        RamblerEnhancementsSettings.writeOrbIdleDimEnabled(app, false);
        RamblerEnhancementsSettings.writeOrbEdgeSnapEnabled(app, false);
        RamblerEnhancementsSettings.writeOrbSideDockEnabled(app, false);
        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, json);
        assertTrue(res.success);
        assertTrue(RamblerEnhancementsSettings.readOrbSendChipEnabled(app));
        assertTrue(RamblerEnhancementsSettings.readOrbIdleDimEnabled(app));
        assertTrue(RamblerEnhancementsSettings.readOrbEdgeSnapEnabled(app));
        assertTrue(RamblerEnhancementsSettings.readOrbSideDockEnabled(app));
    }

    @Test
    public void orbMode25SplitWingsAndSwipeToEdgeSideDockHandleLifecycle() {
        FakeLanguageBackend langBackend = new FakeLanguageBackend(createSampleLanguages(3));
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(langBackend);
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(app, true);
        RamblerEnhancementsSettings.writeFloatingOrbPosition(app, 0.50f, 0.50f);
        RamblerEnhancementsSettings.writeOrbSideDockEnabled(app, true);
        RamblerEnhancementsSettings.writeOrbIdleDimEnabled(app, true);

        TestImeHarness ime = createImeHarness(1080, 2400);
        ime.editorInfo.imeOptions = EditorInfo.IME_ACTION_SEND;
        // Seed existing draft text so default Smart Dynamic Split Wings bloom immediately without dictation
        ime.ic.committedTextBuffer.append("hello world");
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app);
        ShadowLooper.idleMainLooper();
        measureAndLayoutOverlay(ime);

        RamblerFloatingVoiceToolbarView orb = RamblerVoiceOrbRuntime.getToolbarViewForTesting();
        View bsChip = RamblerVoiceOrbRuntime.getBackspaceChipViewForTesting();
        View sendChip = RamblerVoiceOrbRuntime.getSendChipViewForTesting();
        View handle = RamblerVoiceOrbRuntime.getEdgeHandleViewForTesting();
        FrameLayout overlay = RamblerVoiceOrbRuntime.getOverlayContainerForTesting();
        assertNotNull(orb);
        assertNotNull(bsChip);
        assertNotNull(sendChip);
        assertNotNull(handle);
        assertNotNull(overlay);
        assertTrue("Split wings must sit underneath the Circular Orb for clean behind-Orb wing glide",
                overlay.indexOfChild(bsChip) < overlay.indexOfChild(orb)
                        && overlay.indexOfChild(sendChip) < overlay.indexOfChild(orb));

        // 1. Default Smart Split Wings: [ ⌫ ] ( 🎙️ ) [ ➤ ] immediately visible on existing text without dictation!
        assertEquals(View.VISIBLE, bsChip.getVisibility());
        assertEquals(View.VISIBLE, sendChip.getVisibility());
        assertEquals(View.GONE, handle.getVisibility());
        FrameLayout.LayoutParams orbLp = (FrameLayout.LayoutParams) orb.getLayoutParams();
        FrameLayout.LayoutParams bsLp = (FrameLayout.LayoutParams) bsChip.getLayoutParams();
        FrameLayout.LayoutParams sendLp = (FrameLayout.LayoutParams) sendChip.getLayoutParams();
        assertTrue("⌫ wing must sit strictly to the LEFT of the centered Orb",
                bsLp.leftMargin + bsChip.getWidth() <= orbLp.leftMargin + 2);
        assertTrue("➤ wing must sit strictly to the RIGHT of the centered Orb",
                sendLp.leftMargin >= orbLp.leftMargin + orb.getWidth() - 2);
        assertTrue("Split wings must align horizontally with Orb centerY",
                Math.abs((bsLp.topMargin + bsChip.getHeight() / 2) - (sendLp.topMargin + sendChip.getHeight() / 2)) <= 4);

        // 2. Gentle Idle Auto-Dim dims Orb (72%) AND both Split Wings (44%), then wakes all 3 on touch!
        ShadowLooper.idleMainLooper(RamblerVoiceOrbRuntime.IDLE_DIM_DELAY_MS + 500L, TimeUnit.MILLISECONDS);
        assertTrue("Orb should dim to ~72%", orb.getAlpha() <= RamblerVoiceOrbRuntime.IDLE_DIM_ALPHA + 0.05f);
        assertTrue("Left ⌫ wing should dim gently to ~44%",
                bsChip.getAlpha() <= RamblerVoiceOrbRuntime.WING_IDLE_DIM_ALPHA + 0.05f);
        assertTrue("Right ➤ wing should dim gently to ~44%",
                sendChip.getAlpha() <= RamblerVoiceOrbRuntime.WING_IDLE_DIM_ALPHA + 0.05f);

        long t = SystemClock.uptimeMillis();
        dispatchLocalTouch(bsChip, t, t, MotionEvent.ACTION_DOWN, bsChip.getWidth() * 0.5f, bsChip.getHeight() * 0.5f);
        dispatchLocalTouch(bsChip, t, t + 30L, MotionEvent.ACTION_UP, bsChip.getWidth() * 0.5f, bsChip.getHeight() * 0.5f);
        ShadowLooper.idleMainLooper();
        assertEquals(1, ime.ic.deleteCount);
        assertEquals("Touching dimmed ⌫ wing must wake Orb", 1.0f, orb.getAlpha(), 0.02f);
        assertEquals("Touching dimmed ⌫ wing must wake wings", 1.0f, bsChip.getAlpha(), 0.02f);

        // 3. Push Circular Orb into RIGHT screen edge -> tucks cleanly into slim Side Handle!
        float cx = orb.getWidth() * 0.5f;
        float cy = orb.getHeight() * 0.5f;
        t = SystemClock.uptimeMillis();
        dispatchLocalTouch(orb, t, t, MotionEvent.ACTION_DOWN, cx, cy);
        dispatchLocalTouch(orb, t, t + 60L, MotionEvent.ACTION_MOVE, cx + 650f, cy);
        dispatchLocalTouch(orb, t, t + 120L, MotionEvent.ACTION_UP, cx + 650f, cy);
        ShadowLooper.idleMainLooper();
        measureAndLayoutOverlay(ime);

        assertTrue("Pushing Orb into right screen wall must dock to edge",
                RamblerVoiceOrbRuntime.isEdgeDocked());
        assertEquals(RamblerVoiceOrbRuntime.EDGE_DOCK_RIGHT,
                RamblerVoiceOrbRuntime.getEdgeDockedSide());
        assertEquals(View.GONE, orb.getVisibility());
        assertEquals(View.GONE, bsChip.getVisibility());
        assertEquals(View.GONE, sendChip.getVisibility());
        assertEquals(View.VISIBLE, handle.getVisibility());

        // Render docked handle cleanly on Canvas
        Bitmap handleBmp = Bitmap.createBitmap(
                Math.max(1, handle.getWidth()), Math.max(1, handle.getHeight()), Bitmap.Config.ARGB_8888);
        handle.draw(new Canvas(handleBmp));

        // Touchable region while docked MUST contain ONLY the single slim side handle!
        InputMethodService.Insets dockedInsets = new InputMethodService.Insets();
        RamblerVoiceOrbRuntime.adjustComputeInsets(ime.service, dockedInsets);
        List<Rect> dockedRects = RamblerVoiceOrbRuntime.getLastTouchableRectsForTesting();
        assertEquals("While edge-docked, only the slim side handle may intercept touches",
                1, dockedRects.size());
        assertFalse("Center of screen must pass through to underlying app while docked",
                anyRectContains(dockedRects, 540, 1200));

        // 4. Vertical drag along right bezel repositions the docked handle cleanly
        int topBefore = ((FrameLayout.LayoutParams) handle.getLayoutParams()).topMargin;
        float hcx = handle.getWidth() * 0.5f;
        float hcy = handle.getHeight() * 0.5f;
        t = SystemClock.uptimeMillis();
        dispatchLocalTouch(handle, t, t, MotionEvent.ACTION_DOWN, hcx, hcy);
        dispatchLocalTouch(handle, t, t + 80L, MotionEvent.ACTION_MOVE, hcx, hcy - 220f);
        dispatchLocalTouch(handle, t, t + 150L, MotionEvent.ACTION_UP, hcx, hcy - 220f);
        ShadowLooper.idleMainLooper();
        measureAndLayoutOverlay(ime);
        int topAfter = ((FrameLayout.LayoutParams) handle.getLayoutParams()).topMargin;
        assertTrue("Vertical drag must slide docked handle upward along the edge (before=" + topBefore + ", after=" + topAfter + ")",
                topAfter < topBefore - 100);
        assertTrue("Handle must remain docked after vertical drag", RamblerVoiceOrbRuntime.isEdgeDocked());

        // 5. Swipe inward (left) on RIGHT-docked handle -> undocks Orb + Split Wings immediately!
        t = SystemClock.uptimeMillis();
        dispatchLocalTouch(handle, t, t, MotionEvent.ACTION_DOWN, hcx, hcy);
        dispatchLocalTouch(handle, t, t + 50L, MotionEvent.ACTION_MOVE, hcx - 90f, hcy);
        dispatchLocalTouch(handle, t, t + 80L, MotionEvent.ACTION_UP, hcx - 90f, hcy);
        ShadowLooper.idleMainLooper();
        measureAndLayoutOverlay(ime);
        assertFalse("Inward swipe must undock the side handle", RamblerVoiceOrbRuntime.isEdgeDocked());
        assertEquals(View.GONE, handle.getVisibility());
        assertEquals(View.VISIBLE, orb.getVisibility());
        assertEquals(View.VISIBLE, bsChip.getVisibility());
        assertEquals(View.VISIBLE, sendChip.getVisibility());

        // 6. Full Floating Voice Toolbar also supports push-to-LEFT-edge docking + tap-to-reopen!
        RamblerVoiceOrbRuntime.expandFromOrb();
        ShadowLooper.idleMainLooper();
        measureAndLayoutOverlay(ime);
        assertFalse(RamblerVoiceOrbRuntime.isShrunkOrbMode());
        float tcx = orb.getWidth() * 0.5f;
        float tcy = orb.getHeight() * 0.5f;
        t = SystemClock.uptimeMillis();
        dispatchLocalTouch(orb, t, t, MotionEvent.ACTION_DOWN, tcx, tcy);
        dispatchLocalTouch(orb, t, t + 60L, MotionEvent.ACTION_MOVE, tcx - 700f, tcy);
        dispatchLocalTouch(orb, t, t + 120L, MotionEvent.ACTION_UP, tcx - 700f, tcy);
        ShadowLooper.idleMainLooper();
        measureAndLayoutOverlay(ime);
        assertTrue("Pushing Full Toolbar into left edge must dock cleanly",
                RamblerVoiceOrbRuntime.isEdgeDocked());
        assertEquals(RamblerVoiceOrbRuntime.EDGE_DOCK_LEFT,
                RamblerVoiceOrbRuntime.getEdgeDockedSide());
        assertEquals(View.VISIBLE, handle.getVisibility());
        assertEquals(View.GONE, orb.getVisibility());

        // Tap docked handle -> reopens Full Floating Toolbar (not Orb!)
        t = SystemClock.uptimeMillis();
        dispatchLocalTouch(handle, t, t, MotionEvent.ACTION_DOWN, hcx, hcy);
        dispatchLocalTouch(handle, t, t + 30L, MotionEvent.ACTION_UP, hcx, hcy);
        ShadowLooper.idleMainLooper();
        measureAndLayoutOverlay(ime);
        assertFalse("Tap on docked handle must reopen Full Floating Toolbar",
                RamblerVoiceOrbRuntime.isEdgeDocked());
        assertFalse("Undocking a docked Full Toolbar must stay in Full Toolbar mode",
                RamblerVoiceOrbRuntime.isShrunkOrbMode());
        assertEquals(View.VISIBLE, orb.getVisibility());

        // 7. External voice start while docked automatically undocks cleanly
        RamblerVoiceOrbRuntime.dockToEdge(RamblerVoiceOrbRuntime.EDGE_DOCK_RIGHT);
        ShadowLooper.idleMainLooper();
        assertTrue(RamblerVoiceOrbRuntime.isEdgeDocked());
        RamblerVoiceOrbRuntime.onVoiceSessionStart();
        ShadowLooper.idleMainLooper();
        assertFalse("Starting voice dictation while docked must auto-undock",
                RamblerVoiceOrbRuntime.isEdgeDocked());
        assertEquals(View.VISIBLE, orb.getVisibility());
    }

    @Test
    public void orbMode26SmartDynamicSplitWingsLifecycleAndAsymmetricStates() {
        FakeLanguageBackend langBackend = new FakeLanguageBackend(createSampleLanguages(3));
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(langBackend);
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(app, true);
        RamblerEnhancementsSettings.writeFloatingOrbPosition(app, 0.50f, 0.50f);
        RamblerEnhancementsSettings.writeOrbSendChipEnabled(app, true);
        RamblerEnhancementsSettings.writeOrbIdleDimEnabled(app, true);
        assertEquals(RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO,
                RamblerEnhancementsSettings.readOrbBackspaceChipMode(app));
        // Explicitly select Smart mode to verify non-auto-hiding Smart lifecycle below
        RamblerEnhancementsSettings.writeOrbBackspaceChipMode(
                app, RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_SMART);
        assertEquals(RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_SMART,
                RamblerEnhancementsSettings.readOrbBackspaceChipMode(app));

        TestImeHarness ime = createImeHarness(1080, 2400);
        ime.editorInfo.imeOptions = EditorInfo.IME_ACTION_SEND;

        // 1. Empty text box -> clean single Circular Orb (BOTH wings hidden, touchableRects == 1)!
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app);
        ShadowLooper.idleMainLooper();
        measureAndLayoutOverlay(ime);

        RamblerFloatingVoiceToolbarView orb = RamblerVoiceOrbRuntime.getToolbarViewForTesting();
        View bsChip = RamblerVoiceOrbRuntime.getBackspaceChipViewForTesting();
        View sendChip = RamblerVoiceOrbRuntime.getSendChipViewForTesting();
        assertNotNull(orb);
        assertNotNull(bsChip);
        assertNotNull(sendChip);
        assertEquals("Empty box must hide left ⌫ wing in Smart mode", View.GONE, bsChip.getVisibility());
        assertEquals("Empty box must hide right ➤ wing in Smart mode", View.GONE, sendChip.getVisibility());
        InputMethodService.Insets emptyInsets = new InputMethodService.Insets();
        RamblerVoiceOrbRuntime.adjustComputeInsets(ime.service, emptyInsets);
        assertEquals("Empty box must only intercept touches over the Circular Orb",
                1, RamblerVoiceOrbRuntime.getLastTouchableRectsForTesting().size());

        // 2. Text enters box (e.g. cursor/typing/existing draft) -> BOTH wings auto-appear symmetrically!
        ime.ic.committedTextBuffer.append("hi");
        RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 2, 2);
        ShadowLooper.idleMainLooper();
        measureAndLayoutOverlay(ime);
        assertEquals("Non-empty box must show left ⌫ wing", View.VISIBLE, bsChip.getVisibility());
        assertEquals("Non-empty box must show right ➤ wing", View.VISIBLE, sendChip.getVisibility());
        InputMethodService.Insets bothInsets = new InputMethodService.Insets();
        RamblerVoiceOrbRuntime.adjustComputeInsets(ime.service, bothInsets);
        assertEquals("Both wings visible -> 3 touchable rects (Orb + ⌫ + ➤)",
                3, RamblerVoiceOrbRuntime.getLastTouchableRectsForTesting().size());

        // 3. Asymmetric intelligence: cursor at index 0 before text ("|hi") -> hide ⌫, keep ➤ on RIGHT!
        ime.ic.committedTextBuffer.setLength(0);
        ime.ic.textAfterCursorBuffer.append("hi");
        RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 0, 0);
        ShadowLooper.idleMainLooper();
        measureAndLayoutOverlay(ime);
        assertEquals("Cursor at index 0 must hide unusable left ⌫ wing", View.GONE, bsChip.getVisibility());
        assertEquals("Cursor at index 0 with text after must still show right ➤ wing",
                View.VISIBLE, sendChip.getVisibility());
        FrameLayout.LayoutParams orbLp = (FrameLayout.LayoutParams) orb.getLayoutParams();
        FrameLayout.LayoutParams sendLp = (FrameLayout.LayoutParams) sendChip.getLayoutParams();
        assertTrue("Right-only ➤ wing must remain strictly to the right of the Orb",
                sendLp.leftMargin >= orbLp.leftMargin + orb.getWidth() - 2);
        InputMethodService.Insets rightOnlyInsets = new InputMethodService.Insets();
        RamblerVoiceOrbRuntime.adjustComputeInsets(ime.service, rightOnlyInsets);
        assertEquals("Right-only wing -> 2 touchable rects (Orb + ➤)",
                2, RamblerVoiceOrbRuntime.getLastTouchableRectsForTesting().size());

        // 4. Selecting text at index 0 ("[hi]") -> ⌫ glides right back out!
        ime.ic.selectedTextOverride = "hi";
        RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 0, 2);
        ShadowLooper.idleMainLooper();
        assertEquals("Active text selection must show ⌫ wing even at start=0",
                View.VISIBLE, bsChip.getVisibility());
        assertEquals(View.VISIBLE, sendChip.getVisibility());
        ime.ic.selectedTextOverride = null;
        ime.ic.textAfterCursorBuffer.setLength(0);
        ime.ic.committedTextBuffer.append("hi");
        RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 2, 2);
        ShadowLooper.idleMainLooper();

        // 5. Voice listening & processing -> BOTH wings fold away cleanly, then restore on onVoiceStop!
        RamblerVoiceOrbRuntime.onVoiceSessionStart();
        ShadowLooper.idleMainLooper();
        assertEquals("Listening must hide ⌫ wing in Smart mode", View.GONE, bsChip.getVisibility());
        assertEquals("Listening must hide ➤ wing in Smart mode", View.GONE, sendChip.getVisibility());
        RamblerVoiceOrbRuntime.onVoiceProcessing();
        ShadowLooper.idleMainLooper();
        assertEquals(View.GONE, bsChip.getVisibility());
        assertEquals(View.GONE, sendChip.getVisibility());
        RamblerVoiceOrbRuntime.onVoiceStop();
        ShadowLooper.idleMainLooper();
        assertEquals("Stopping voice with text still in box must restore ⌫ wing",
                View.VISIBLE, bsChip.getVisibility());
        assertEquals("Stopping voice with text still in box must restore ➤ wing",
                View.VISIBLE, sendChip.getVisibility());

        // 6. Tapping ➤ Send when app clears box -> BOTH wings immediately fold away!
        long t = SystemClock.uptimeMillis();
        ime.ic.committedTextBuffer.setLength(0);
        dispatchLocalTouch(sendChip, t, t, MotionEvent.ACTION_DOWN, sendChip.getWidth() * 0.5f, sendChip.getHeight() * 0.5f);
        dispatchLocalTouch(sendChip, t, t + 25L, MotionEvent.ACTION_UP, sendChip.getWidth() * 0.5f, sendChip.getHeight() * 0.5f);
        ShadowLooper.idleMainLooper(120L, TimeUnit.MILLISECONDS);
        assertEquals(EditorInfo.IME_ACTION_SEND, ime.ic.lastEditorAction);
        assertEquals("Send clearing the box must auto-hide ⌫ wing", View.GONE, bsChip.getVisibility());
        assertEquals("Send clearing the box must auto-hide ➤ wing", View.GONE, sendChip.getVisibility());

        // 7. Backspacing down to empty ("a" -> "") -> stays stable while thumb holds, folds cleanly on release!
        ime.ic.committedTextBuffer.append("a");
        RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 1, 1);
        ShadowLooper.idleMainLooper();
        assertEquals(View.VISIBLE, bsChip.getVisibility());
        t = SystemClock.uptimeMillis();
        dispatchLocalTouch(bsChip, t, t, MotionEvent.ACTION_DOWN, bsChip.getWidth() * 0.5f, bsChip.getHeight() * 0.5f);
        // Simulate onUpdateSelection(0, 0) arriving while thumb is still down
        RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 0, 0);
        ShadowLooper.idleMainLooper();
        assertEquals("Do not yank ⌫ out from under thumb while pressed", View.VISIBLE, bsChip.getVisibility());
        dispatchLocalTouch(bsChip, t, t + 40L, MotionEvent.ACTION_UP, bsChip.getWidth() * 0.5f, bsChip.getHeight() * 0.5f);
        ShadowLooper.idleMainLooper(120L, TimeUnit.MILLISECONDS);
        assertEquals("Releasing ⌫ on empty box must auto-hide ⌫ wing", View.GONE, bsChip.getVisibility());
        assertEquals("Releasing ⌫ on empty box must auto-hide ➤ wing", View.GONE, sendChip.getVisibility());

        // 8. Quirky app returning null from getTextBeforeCursor & getTextAfterCursor -> never strand user!
        ime.ic.returnNullText = true;
        RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, -1, -1);
        ShadowLooper.idleMainLooper();
        assertEquals("Unknown-IC apps (null before/after) must keep ⌫ available",
                View.VISIBLE, bsChip.getVisibility());
        assertEquals("Unknown-IC apps (null before/after) must keep ➤ available",
                View.VISIBLE, sendChip.getVisibility());
        ime.ic.returnNullText = false;

        // 9. Smart + auto-hide when idle ("auto") wakes on cursor tap & Orb drag-nudge, hides after 7s or empty
        RamblerEnhancementsSettings.writeOrbBackspaceChipMode(
                app, RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO);
        ime.ic.committedTextBuffer.append("draft");
        RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 5, 5);
        ShadowLooper.idleMainLooper();
        assertEquals("Smart+idle must wake on cursor selection in non-empty box",
                View.VISIBLE, bsChip.getVisibility());
        ShadowLooper.idleMainLooper(7200L, TimeUnit.MILLISECONDS);
        assertEquals("Smart+idle must auto-hide after 7s idle even with draft text",
                View.GONE, bsChip.getVisibility());
        // Nudging/moving the Orb wakes Smart+idle wings without triggering mic!
        float cx = orb.getWidth() * 0.5f;
        float cy = orb.getHeight() * 0.5f;
        t = SystemClock.uptimeMillis();
        dispatchLocalTouch(orb, t, t, MotionEvent.ACTION_DOWN, cx, cy);
        dispatchLocalTouch(orb, t, t + 40L, MotionEvent.ACTION_MOVE, cx + 60f, cy);
        dispatchLocalTouch(orb, t, t + 80L, MotionEvent.ACTION_UP, cx + 60f, cy);
        ShadowLooper.idleMainLooper();
        assertEquals("Dragging/nudging Orb with text in box must wake Smart+idle wings",
                View.VISIBLE, bsChip.getVisibility());
        // Clearing text must immediately hide Smart+idle wings
        ime.ic.committedTextBuffer.setLength(0);
        RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 0, 0);
        ShadowLooper.idleMainLooper();
        assertEquals("Clearing text must immediately hide Smart+idle wings",
                View.GONE, bsChip.getVisibility());

        // 10. Smart+idle ("auto") respects asymmetric cursor-at-0 ("|hi") -> right ➤ only, NOT left ⌫!
        ime.ic.textAfterCursorBuffer.append("hi");
        RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 0, 0);
        ShadowLooper.idleMainLooper();
        assertEquals("Smart+idle at cursor index 0 must NOT force unusable ⌫ visible",
                View.GONE, bsChip.getVisibility());
        assertEquals("Smart+idle at cursor index 0 must show right ➤ wing",
                View.VISIBLE, sendChip.getVisibility());
        ime.ic.textAfterCursorBuffer.setLength(0);

        // 11. External voice start while thumb is holding ⌫ must NOT lock Smart wings stuck!
        RamblerEnhancementsSettings.writeOrbBackspaceChipMode(
                app, RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_SMART);
        ime.ic.committedTextBuffer.append("abc");
        RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 3, 3);
        ShadowLooper.idleMainLooper();
        assertEquals(View.VISIBLE, bsChip.getVisibility());
        t = SystemClock.uptimeMillis();
        dispatchLocalTouch(bsChip, t, t, MotionEvent.ACTION_DOWN, bsChip.getWidth() * 0.5f, bsChip.getHeight() * 0.5f);
        RamblerVoiceOrbRuntime.onVoiceSessionStart();
        ShadowLooper.idleMainLooper();
        assertEquals(View.GONE, bsChip.getVisibility());
        RamblerVoiceOrbRuntime.onVoiceStop();
        ShadowLooper.idleMainLooper();
        assertEquals(View.VISIBLE, bsChip.getVisibility());
        ime.ic.committedTextBuffer.setLength(0);
        RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 0, 0);
        ShadowLooper.idleMainLooper();
        assertEquals("Smart wings must still respond after interrupted ⌫ press",
                View.GONE, bsChip.getVisibility());
    }

    @Test
    public void orbMode26AttachedWindowAnimatedBloomResistsRapidSelectionAndPreservesRestingHitbox() {
        FakeLanguageBackend langBackend = new FakeLanguageBackend(createSampleLanguages(3));
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(langBackend);
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(app, true);
        RamblerEnhancementsSettings.writeFloatingOrbPosition(app, 0.50f, 0.50f);
        RamblerEnhancementsSettings.writeOrbSendChipEnabled(app, true);

        // Attach the IME Dialog to a real Activity window so wing.isAttachedToWindow() == true!
        android.app.Activity host = Robolectric.buildActivity(android.app.Activity.class).setup().get();
        TestFloatingImeService service =
                Robolectric.buildService(TestFloatingImeService.class).create().get();
        Dialog dialog = new Dialog(host);
        FrameLayout inputArea = new FrameLayout(host);
        inputArea.setId(android.R.id.inputArea);
        View primaryInput = new View(host);
        inputArea.addView(primaryInput, new FrameLayout.LayoutParams(1080, 600));
        dialog.setContentView(inputArea);
        dialog.show();
        ViewGroup decorView = (ViewGroup) dialog.getWindow().getDecorView();
        decorView.measure(
                View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(2400, View.MeasureSpec.EXACTLY));
        decorView.layout(0, 0, 1080, 2400);

        RecordingInputConnection ic = new RecordingInputConnection(primaryInput);
        EditorInfo info = new EditorInfo();
        info.inputType = InputType.TYPE_CLASS_TEXT;
        info.imeOptions = EditorInfo.IME_ACTION_SEND;
        service.fakeDialog = dialog;
        service.fakeIc = ic;
        service.fakeEditorInfo = info;
        RamblerVoiceOrbRuntime.onInputViewStarted(service, info);
        ShadowLooper.idleMainLooper();

        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(host);
        ShadowLooper.idleMainLooper();
        FrameLayout overlay = RamblerVoiceOrbRuntime.getOverlayContainerForTesting();
        assertNotNull(overlay);
        overlay.measure(
                View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(2400, View.MeasureSpec.EXACTLY));
        overlay.layout(0, 0, 1080, 2400);

        View bsChip = RamblerVoiceOrbRuntime.getBackspaceChipViewForTesting();
        View sendChip = RamblerVoiceOrbRuntime.getSendChipViewForTesting();
        assertNotNull(bsChip);
        assertNotNull(sendChip);
        assertTrue("Overlay must be attached to window to exercise real animated bloom/fold paths",
                bsChip.isAttachedToWindow());
        assertEquals(View.GONE, bsChip.getVisibility());

        // Simulate rapid 2-character typing ("h" then "i" 10ms later, mid-bloom!)
        ic.committedTextBuffer.append("h");
        RamblerVoiceOrbRuntime.onSelectionUpdated(service, 1, 1);
        ShadowLooper.idleMainLooper();
        assertEquals(View.VISIBLE, bsChip.getVisibility());
        assertEquals(View.VISIBLE, sendChip.getVisibility());

        // Even at t=0ms mid-bloom (when translationX != 0), resting outer edges of both wings must be clickable!
        overlay.measure(
                View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(2400, View.MeasureSpec.EXACTLY));
        overlay.layout(0, 0, 1080, 2400);
        InputMethodService.Insets bloomInsets = new InputMethodService.Insets();
        RamblerVoiceOrbRuntime.adjustComputeInsets(service, bloomInsets);
        List<Rect> bloomRects = RamblerVoiceOrbRuntime.getLastTouchableRectsForTesting();
        assertEquals(3, bloomRects.size());
        assertTrue("Outer-left edge of ⌫ wing must be inside touchableRegion from frame 0",
                anyRectContains(bloomRects, bsChip.getLeft() + 2, bsChip.getTop() + bsChip.getHeight() / 2));
        assertTrue("Outer-right edge of ➤ wing must be inside touchableRegion from frame 0",
                anyRectContains(bloomRects, sendChip.getRight() - 2, sendChip.getTop() + sendChip.getHeight() / 2));

        // Second keystroke arrives 10ms later mid-bloom — MUST NOT cancel bloom at alpha ~0!
        ic.committedTextBuffer.append("i");
        RamblerVoiceOrbRuntime.onSelectionUpdated(service, 2, 2);
        ShadowLooper.idleMainLooper(250L, TimeUnit.MILLISECONDS);
        assertEquals(View.VISIBLE, bsChip.getVisibility());
        assertEquals(View.VISIBLE, sendChip.getVisibility());
        assertEquals("⌫ wing must finish bloom at full alpha=1.0 after rapid typing", 1.0f, bsChip.getAlpha(), 0.02f);
        assertEquals("➤ wing must finish bloom at full alpha=1.0 after rapid typing", 1.0f, sendChip.getAlpha(), 0.02f);
        assertEquals(0f, bsChip.getTranslationX(), 0.5f);
        assertEquals(0f, sendChip.getTranslationX(), 0.5f);

        // Editor resume (onInputViewStarted + schedulePostStartInputPass 0ms later) must also finish at alpha=1.0!
        RamblerVoiceOrbRuntime.onInputViewStarted(service, info);
        ShadowLooper.idleMainLooper(250L, TimeUnit.MILLISECONDS);
        assertEquals(View.VISIBLE, bsChip.getVisibility());
        assertEquals("⌫ wing must stay alpha=1.0 after onInputViewStarted + postStartInputPass",
                1.0f, bsChip.getAlpha(), 0.02f);
        assertEquals("➤ wing must stay alpha=1.0 after onInputViewStarted + postStartInputPass",
                1.0f, sendChip.getAlpha(), 0.02f);

        // Animated fold when box clears -> immediately drops touch rects at t=0, becomes View.GONE after 130ms!
        ic.committedTextBuffer.setLength(0);
        RamblerVoiceOrbRuntime.onSelectionUpdated(service, 0, 0);
        ShadowLooper.idleMainLooper();
        InputMethodService.Insets foldingInsets = new InputMethodService.Insets();
        RamblerVoiceOrbRuntime.adjustComputeInsets(service, foldingInsets);
        assertEquals("Folding wings must drop touchable rects immediately at t=0",
                1, RamblerVoiceOrbRuntime.getLastTouchableRectsForTesting().size());
        ShadowLooper.idleMainLooper(200L, TimeUnit.MILLISECONDS);
        assertEquals(View.GONE, bsChip.getVisibility());
        assertEquals(View.GONE, sendChip.getVisibility());
        assertEquals(0f, bsChip.getTranslationX(), 0.5f);
        assertEquals(1.0f, bsChip.getAlpha(), 0.02f);
        dialog.dismiss();
    }

    @Test
    public void orbMode30AutoHideDefaultDimSliderSettingsWheelAddLanguagesAndToolbarReorder() throws Exception {
        FakeLanguageBackend langBackend = new FakeLanguageBackend(createSampleLanguages(3));
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(langBackend);

        final List<android.content.Intent> launchedIntents = new java.util.ArrayList<android.content.Intent>();
        RamblerVoiceOrbRuntime.setActivityLaunchHookForTesting(new RamblerVoiceOrbRuntime.ActivityLaunchHook() {
            @Override
            public boolean launch(Context ctx, android.content.Intent intent) {
                launchedIntents.add(intent);
                return true;
            }
        });
        try {
            // 1. Default chip mode is Auto-hide ("auto"), default dim alpha is 0.72f, default order has 8 buttons
            assertEquals(RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO,
                    RamblerEnhancementsSettings.readOrbBackspaceChipMode(app));
            assertEquals(0.72f, RamblerEnhancementsSettings.readOrbIdleDimAlpha(app), 0.001f);
            assertEquals(8, RamblerEnhancementsSettings.parseToolbarButtonOrderIds(
                    RamblerEnhancementsSettings.readFloatingToolbarButtonOrder(app)).length);

            // Custom dim level slider (35%) persists and drives Orb + wings + edge handle idle dimming
            RamblerEnhancementsSettings.writeOrbIdleDimAlpha(app, 0.35f);
            assertEquals(0.35f, RamblerEnhancementsSettings.readOrbIdleDimAlpha(app), 0.001f);
            RamblerEnhancementsSettings.writeOrbIdleDimAlpha(app, 0.05f); // clamps to 0.20f
            assertEquals(0.20f, RamblerEnhancementsSettings.readOrbIdleDimAlpha(app), 0.001f);
            RamblerEnhancementsSettings.writeOrbIdleDimAlpha(app, 0.38f);

            // 2. Open Floating Voice Toolbar & test Settings button (BTN_SETTINGS)
            TestImeHarness ime = createImeHarness(1080, 2400);
            ime.ic.committedTextBuffer.append("draft");
            RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app);
            ShadowLooper.idleMainLooper();
            measureAndLayoutOverlay(ime);

            RamblerFloatingVoiceToolbarView toolbar = RamblerVoiceOrbRuntime.getToolbarViewForTesting();
            assertNotNull(toolbar);
            assertFalse(toolbar.isShrunk());
            assertTrue("Toolbar must allocate non-empty hit rect for BTN_SETTINGS",
                    !toolbar.getButtonBoundsForTesting(RamblerFloatingVoiceToolbarView.BTN_SETTINGS).isEmpty());

            tapButton(toolbar, RamblerFloatingVoiceToolbarView.BTN_SETTINGS);
            ShadowLooper.idleMainLooper();
            assertEquals("Tapping Toolbar Settings gear must launch normal Gboard Settings by default",
                    1, launchedIntents.size());
            assertNotNull(launchedIntents.get(0).getComponent());
            assertEquals(RamblerVoiceOrbRuntime.GBOARD_SETTINGS_ACTIVITY,
                    launchedIntents.get(0).getComponent().getClassName());
            launchedIntents.clear();

            // 3. Long-press Language button -> slide down to 6 o'clock "+ Langs" -> launches Gboard Languages tab!
            RectF langRect = toolbar.getButtonBoundsForTesting(RamblerFloatingVoiceToolbarView.BTN_LANGUAGE);
            long t = SystemClock.uptimeMillis();
            dispatchLocalTouch(toolbar, t, t, MotionEvent.ACTION_DOWN, langRect.centerX(), langRect.centerY());
            ShadowLooper.idleMainLooper(240L, TimeUnit.MILLISECONDS);
            assertTrue("Holding Toolbar Language button must open language radial wheel",
                    RamblerVoiceOrbRuntime.isRadialWheelOpen());
            RamblerRadialWheelView wheel = RamblerVoiceOrbRuntime.getRadialWheelViewForTesting();
            assertNotNull(wheel);
            float addOverlayX = wheel.getWheelCenterX();
            float addOverlayY = wheel.getWheelCenterY() + wheel.getEffectiveOuterRadiusPx() * 0.75f;
            float downOverlayX = toolbar.getLeft() + langRect.centerX();
            float downOverlayY = toolbar.getTop() + langRect.centerY();
            float addLocalX = langRect.centerX() + (addOverlayX - downOverlayX);
            float addLocalY = langRect.centerY() + (addOverlayY - downOverlayY);
            dispatchLocalTouch(toolbar, t, t + 260L, MotionEvent.ACTION_MOVE, addLocalX, addLocalY);
            assertNotNull(wheel.getHoveredSector());
            assertEquals("6 o'clock on Language wheel must select + Langs",
                    RamblerRadialWheelView.TYPE_ADD_LANGUAGES, wheel.getHoveredSector().type);
            dispatchLocalTouch(toolbar, t, t + 290L, MotionEvent.ACTION_UP, addLocalX, addLocalY);
            ShadowLooper.idleMainLooper();
            assertEquals("Releasing on + Langs must launch Gboard IME_LANGUAGE_SETTINGS intent",
                    1, launchedIntents.size());
            assertEquals("android.view.inputmethod.action.IME_LANGUAGE_SETTINGS",
                    launchedIntents.get(0).getAction());
            assertEquals("com.google.android.apps.inputmethod.latin.preference.SettingsActivity",
                    launchedIntents.get(0).getComponent().getClassName());
            launchedIntents.clear();

            // 4. Long-tap & drag Reorder Mode on Floating Voice Toolbar (including moving Backspace & Language!)
            int[] initialOrder = toolbar.getButtonOrder();
            assertEquals(RamblerFloatingVoiceToolbarView.BTN_MIC, initialOrder[0]);
            assertEquals(RamblerFloatingVoiceToolbarView.BTN_BACKSPACE, initialOrder[1]);
            RectF settingsRect = toolbar.getButtonBoundsForTesting(RamblerFloatingVoiceToolbarView.BTN_SETTINGS);
            RectF micRect = toolbar.getButtonBoundsForTesting(RamblerFloatingVoiceToolbarView.BTN_MIC);
            t = SystemClock.uptimeMillis();
            dispatchLocalTouch(toolbar, t, t, MotionEvent.ACTION_DOWN, settingsRect.centerX(), settingsRect.centerY());
            ShadowLooper.idleMainLooper(RamblerFloatingVoiceToolbarView.REORDER_HOLD_DELAY_MS + 40L,
                    TimeUnit.MILLISECONDS);
            assertTrue("Long-pressing Settings button for 420ms must enter Reorder Mode",
                    toolbar.isReorderMode());
            // Drag Settings all the way up to slot 0 (Mic's position)
            dispatchLocalTouch(toolbar, t, t + 500L, MotionEvent.ACTION_MOVE,
                    settingsRect.centerX(), micRect.centerY() - 4f);
            dispatchLocalTouch(toolbar, t, t + 540L, MotionEvent.ACTION_UP,
                    settingsRect.centerX(), micRect.centerY() - 4f);
            ShadowLooper.idleMainLooper();
            int[] reordered = toolbar.getButtonOrder();
            assertEquals("Settings button must now sit at slot 0 after drag-reorder",
                    RamblerFloatingVoiceToolbarView.BTN_SETTINGS, reordered[0]);
            assertTrue("Reordered sequence must persist to SharedPreferences",
                    RamblerEnhancementsSettings.readFloatingToolbarButtonOrder(app).startsWith("settings,"));

            // While still in Reorder Mode, drag Backspace down past Enter -> succeeds with zero backspace delete!
            int deletesBefore = ime.ic.deleteCount;
            RectF bsRect = toolbar.getButtonBoundsForTesting(RamblerFloatingVoiceToolbarView.BTN_BACKSPACE);
            RectF enterRect = toolbar.getButtonBoundsForTesting(RamblerFloatingVoiceToolbarView.BTN_ENTER);
            t = SystemClock.uptimeMillis();
            dispatchLocalTouch(toolbar, t, t, MotionEvent.ACTION_DOWN, bsRect.centerX(), bsRect.centerY());
            dispatchLocalTouch(toolbar, t, t + 40L, MotionEvent.ACTION_MOVE, bsRect.centerX(), enterRect.centerY() + 4f);
            dispatchLocalTouch(toolbar, t, t + 80L, MotionEvent.ACTION_UP, bsRect.centerX(), enterRect.centerY() + 4f);
            ShadowLooper.idleMainLooper();
            assertEquals("Dragging Backspace in Reorder Mode must NOT fire character deletions",
                    deletesBefore, ime.ic.deleteCount);

            // Tapping drag handle (✓ Done badge) exits Reorder Mode immediately
            RectF handleRect = toolbar.getButtonBoundsForTesting(RamblerFloatingVoiceToolbarView.BTN_DRAG_HANDLE);
            t = SystemClock.uptimeMillis();
            dispatchLocalTouch(toolbar, t, t, MotionEvent.ACTION_DOWN, handleRect.centerX(), handleRect.centerY());
            dispatchLocalTouch(toolbar, t, t + 30L, MotionEvent.ACTION_UP, handleRect.centerX(), handleRect.centerY());
            assertFalse("Tapping ✓ Done handle must exit Reorder Mode", toolbar.isReorderMode());

            // Render reordered Vertical & Horizontal toolbars cleanly on Canvas
            Bitmap vBmp = Bitmap.createBitmap(
                    Math.max(1, toolbar.getWidth()), Math.max(1, toolbar.getHeight()), Bitmap.Config.ARGB_8888);
            toolbar.draw(new Canvas(vBmp));

            // Reset button order via settings + live runtime refresh restores default immediately
            RamblerEnhancementsSettings.resetFloatingToolbarButtonOrder(app);
            RamblerVoiceOrbRuntime.refreshToolbarButtonOrderFromSettings(app);
            ShadowLooper.idleMainLooper();
            assertEquals(RamblerFloatingVoiceToolbarView.BTN_MIC, toolbar.getButtonOrder()[0]);

            // 5. Shrink to Circular Orb onto existing text "draft" -> default Auto-hide blooms wings immediately,
            //    then folds after 7s idle, AND dims Orb to configured 38% dim slider value after 5s!
            tapButton(toolbar, RamblerFloatingVoiceToolbarView.BTN_SHRINK);
            ShadowLooper.idleMainLooper();
            measureAndLayoutOverlay(ime);
            assertTrue(RamblerVoiceOrbRuntime.isShrunkOrbMode());
            View bsChip = RamblerVoiceOrbRuntime.getBackspaceChipViewForTesting();
            View sendChip = RamblerVoiceOrbRuntime.getSendChipViewForTesting();
            assertEquals("Default Auto-hide must bloom ⌫ wing immediately when shrinking onto existing draft",
                    View.VISIBLE, bsChip.getVisibility());
            assertEquals("Default Auto-hide must bloom ➤ wing immediately when shrinking onto existing draft",
                    View.VISIBLE, sendChip.getVisibility());

            // After 5.2s idle -> Orb dims to custom 0.38f slider level (and wings to 0.38f * 0.62f)!
            ShadowLooper.idleMainLooper(5300L, TimeUnit.MILLISECONDS);
            assertEquals("Orb must dim to custom 38% slider alpha after 5s idle",
                    0.38f, toolbar.getAlpha(), 0.03f);
            // After 7.2s idle -> Auto-hide folds wings away cleanly!
            ShadowLooper.idleMainLooper(2200L, TimeUnit.MILLISECONDS);
            assertEquals("Default Auto-hide must fold ⌫ wing after 7s idle", View.GONE, bsChip.getVisibility());
            assertEquals("Default Auto-hide must fold ➤ wing after 7s idle", View.GONE, sendChip.getVisibility());

            // 6. Orb Radial Wheel 1 o'clock (top-right) opens Settings directly!
            t = SystemClock.uptimeMillis();
            float orbCx = toolbar.getWidth() * 0.5f;
            float orbCy = toolbar.getHeight() * 0.5f;
            dispatchLocalTouch(toolbar, t, t, MotionEvent.ACTION_DOWN, orbCx, orbCy);
            ShadowLooper.idleMainLooper(240L, TimeUnit.MILLISECONDS);
            assertTrue(RamblerVoiceOrbRuntime.isRadialWheelOpen());
            float setOverlayX = wheel.getWheelCenterX() + wheel.getEffectiveOuterRadiusPx() * 0.35f;
            float setOverlayY = wheel.getWheelCenterY() - wheel.getEffectiveOuterRadiusPx() * 0.72f;
            float orbDownOverlayX = toolbar.getLeft() + orbCx;
            float orbDownOverlayY = toolbar.getTop() + orbCy;
            float setLocalX = orbCx + (setOverlayX - orbDownOverlayX);
            float setLocalY = orbCy + (setOverlayY - orbDownOverlayY);
            dispatchLocalTouch(toolbar, t, t + 260L, MotionEvent.ACTION_MOVE, setLocalX, setLocalY);
            assertNotNull(wheel.getHoveredSector());
            assertEquals("1 o'clock on Orb Radial Wheel must hover Settings",
                    RamblerRadialWheelView.TYPE_OPEN_SETTINGS, wheel.getHoveredSector().type);
            dispatchLocalTouch(toolbar, t, t + 290L, MotionEvent.ACTION_UP, setLocalX, setLocalY);
            ShadowLooper.idleMainLooper();
            assertEquals("Releasing on 1 o'clock Settings wedge must launch normal Gboard Settings by default",
                    1, launchedIntents.size());
            assertNotNull(launchedIntents.get(0).getComponent());
            assertEquals(RamblerVoiceOrbRuntime.GBOARD_SETTINGS_ACTIVITY,
                    launchedIntents.get(0).getComponent().getClassName());

            // 7. Backup & Restore round-trip of orbIdleDimAlpha, floatingToolbarButtonOrder & AI waveform styles
            RamblerEnhancementsSettings.writeOrbIdleDimAlpha(app, 0.45f);
            RamblerEnhancementsSettings.writeFloatingToolbarButtonOrder(
                    app, "settings,mic,backspace,enter,language,flip,shrink,keyboard");
            RamblerWaveformSettings.writeListeningStyle(
                    app, RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT);
            RamblerWaveformSettings.writeProcessingStyle(
                    app, RamblerWaveformSettings.PROCESSING_CLAUDE_SPARK);
            RamblerWaveformSettings.writeOrbBorderFollowsWaveform(app, false);
            RamblerWaveformSettings.writeOrbListeningStyle(
                    app, RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR);
            RamblerWaveformSettings.writeOrbProcessingStyle(
                    app, RamblerWaveformSettings.PROCESSING_GEMINI_STARLIGHT);

            String exported = RamblerBackupManager.exportJson(app);
            RamblerEnhancementsSettings.preferencesOrNull(app).edit().clear().commit();
            RamblerWaveformSettings.preferencesOrNull(app).edit().clear().commit();
            RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, exported);
            assertTrue("Backup import must succeed: " + res.message, res.success);
            assertEquals(0.45f, RamblerEnhancementsSettings.readOrbIdleDimAlpha(app), 0.001f);
            assertEquals("settings,mic,backspace,enter,language,flip,shrink,keyboard",
                    RamblerEnhancementsSettings.readFloatingToolbarButtonOrder(app));
            assertEquals(RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT,
                    RamblerWaveformSettings.snapshot(app).getListeningStyle());
            assertEquals(RamblerWaveformSettings.PROCESSING_CLAUDE_SPARK,
                    RamblerWaveformSettings.snapshot(app).getProcessingStyle());
            assertEquals(RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR,
                    RamblerWaveformSettings.orbCustomSnapshot(app).getListeningStyle());
            assertEquals(RamblerWaveformSettings.PROCESSING_GEMINI_STARLIGHT,
                    RamblerWaveformSettings.orbCustomSnapshot(app).getProcessingStyle());
        } finally {
            RamblerVoiceOrbRuntime.setActivityLaunchHookForTesting(null);
        }
    }

    @Test
    public void v4090OrbEnterNamingSameCursorTapWakeAndAiBrandStudioOrbRendering() {
        FakeLanguageBackend langBackend = new FakeLanguageBackend(createSampleLanguages(3));
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(langBackend);

        TestImeHarness ime = createImeHarness(1080, 2400);
        ime.ic.committedTextBuffer.append("Hello world");
        ime.editorInfo.initialSelStart = 11;
        ime.editorInfo.initialSelEnd = 11;
        ime.editorInfo.imeOptions = EditorInfo.IME_ACTION_SEND;

        // 1. Open Floating Toolbar and shrink to Circular Orb onto existing sentence
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app);
        ShadowLooper.idleMainLooper();
        measureAndLayoutOverlay(ime);
        RamblerFloatingVoiceToolbarView orb = RamblerVoiceOrbRuntime.getToolbarViewForTesting();
        assertNotNull(orb);
        tapButton(orb, RamblerFloatingVoiceToolbarView.BTN_SHRINK);
        ShadowLooper.idleMainLooper();
        measureAndLayoutOverlay(ime);

        View bsChip = RamblerVoiceOrbRuntime.getBackspaceChipViewForTesting();
        View enterChip = RamblerVoiceOrbRuntime.getSendChipViewForTesting();
        assertNotNull(bsChip);
        assertNotNull(enterChip);
        assertEquals("Right Orb wing accessibility label must be Enter", "Enter",
                enterChip.getContentDescription().toString());
        assertEquals(View.VISIBLE, bsChip.getVisibility());
        assertEquals(View.VISIBLE, enterChip.getVisibility());

        // 2. Let Auto-Hide fold both wings after 7s idle while cursor stays at end of sentence (11, 11)
        ShadowLooper.idleMainLooper(7500L, TimeUnit.MILLISECONDS);
        assertEquals("Left wing must fold after 7s idle", View.GONE, bsChip.getVisibility());
        assertEquals("Right wing must fold after 7s idle", View.GONE, enterChip.getVisibility());

        // 3. Tap EXACT SAME cursor spot (Android fires onViewClicked(false) without onUpdateSelection!)
        RamblerVoiceOrbRuntime.onEditorViewClicked(ime.service, false);
        ShadowLooper.idleMainLooper();
        assertEquals("Tapping same cursor spot must wake ⌫ wing", View.VISIBLE, bsChip.getVisibility());
        assertEquals("Tapping same cursor spot must wake ↵ Enter wing", View.VISIBLE, enterChip.getVisibility());
        assertEquals("Same-cursor tap must wake Orb from idle dim", 1.0f, orb.getAlpha(), 0.02f);

        // 4. Fold again -> onShowInputRequested(configChange=true) MUST ignore; configChange=false MUST wake!
        ShadowLooper.idleMainLooper(7500L, TimeUnit.MILLISECONDS);
        assertEquals(View.GONE, bsChip.getVisibility());
        assertEquals(View.GONE, enterChip.getVisibility());

        RamblerVoiceOrbRuntime.onShowInputRequested(ime.service, true);
        ShadowLooper.idleMainLooper();
        assertEquals("Config-change showSoftInput must NOT wake folded wings", View.GONE, bsChip.getVisibility());
        assertEquals("Config-change showSoftInput must NOT wake folded wings", View.GONE, enterChip.getVisibility());

        RamblerVoiceOrbRuntime.onShowInputRequested(ime.service, false);
        ShadowLooper.idleMainLooper();
        assertEquals("User showSoftInput tap must wake ⌫ wing", View.VISIBLE, bsChip.getVisibility());
        assertEquals("User showSoftInput tap must wake ↵ Enter wing", View.VISIBLE, enterChip.getVisibility());

        // 5. Clear text to empty -> fold -> tapping same empty cursor spot MUST stay cleanly hidden!
        ime.ic.committedTextBuffer.setLength(0);
        RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 0, 0);
        ShadowLooper.idleMainLooper(300L, TimeUnit.MILLISECONDS);
        assertEquals(View.GONE, bsChip.getVisibility());
        assertEquals(View.GONE, enterChip.getVisibility());

        RamblerVoiceOrbRuntime.onEditorViewClicked(ime.service, false);
        ShadowLooper.idleMainLooper();
        assertEquals("Tapping empty box must NOT show ⌫ wing", View.GONE, bsChip.getVisibility());
        assertEquals("Tapping empty box must NOT show ↵ wing", View.GONE, enterChip.getVisibility());

        // 6. 1-Tap AI Brand Theme Packs + Brand Color Backup Round-Trip + Live Circular Orb & Preview Canvas Render
        String[] packs = {
                RamblerWaveformSettings.THEME_PACK_GEMINI,
                RamblerWaveformSettings.THEME_PACK_CLAUDE,
                RamblerWaveformSettings.THEME_PACK_PERPLEXITY
        };
        RamblerBorderWaveformPreviewView preview = new RamblerBorderWaveformPreviewView(app);
        preview.measure(
                View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(192, View.MeasureSpec.EXACTLY));
        preview.layout(0, 0, 640, 192);

        for (String pack : packs) {
            assertTrue("applyThemePack must succeed for " + pack,
                    RamblerWaveformSettings.applyThemePack(app, pack, false));
            RamblerWaveformSettings.SettingsSnapshot snap = RamblerWaveformSettings.snapshot(app);
            assertEquals("detectActiveThemePack must recognize " + pack,
                    pack, RamblerWaveformSettings.detectActiveThemePack(snap));

            // Render live Circular Orb & Preview in BOTH Listening (Gemini sparkle / Mini Clawd / Perplexity prism)
            // and Processing (Gemini spin / Claude 12-petal starburst / Perplexity orbital scanner)
            Bitmap orbBmp = Bitmap.createBitmap(
                    Math.max(1, orb.getWidth()), Math.max(1, orb.getHeight()), Bitmap.Config.ARGB_8888);
            Canvas orbCanvas = new Canvas(orbBmp);
            Bitmap prevBmp = Bitmap.createBitmap(640, 192, Bitmap.Config.ARGB_8888);
            Canvas prevCanvas = new Canvas(prevBmp);

            for (int stage : new int[]{
                    RamblerBorderWaveformRenderer.STAGE_LISTENING,
                    RamblerBorderWaveformRenderer.STAGE_PROCESSING}) {
                orb.setVoiceStage(stage);
                orb.setSpeechLevel(stage == RamblerBorderWaveformRenderer.STAGE_LISTENING ? 75 : 0);
                orb.draw(orbCanvas);

                preview.setPreviewState(snap, stage);
                preview.draw(prevCanvas);
            }
        }

        // Verify BRAND_* color themes round-trip cleanly through Backup & Restore
        assertTrue(RamblerWaveformSettings.applyThemePack(app, RamblerWaveformSettings.THEME_PACK_CLAUDE, false));
        assertTrue(RamblerWaveformSettings.writeOrbBorderFollowsWaveform(app, false));
        assertTrue(RamblerWaveformSettings.applyThemePack(app, RamblerWaveformSettings.THEME_PACK_PERPLEXITY, true));
        String exported = RamblerBackupManager.exportJson(app);
        RamblerWaveformSettings.preferencesOrNull(app).edit().clear().commit();
        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, exported);
        assertTrue("Brand theme backup import must succeed: " + res.message, res.success);
        assertEquals(RamblerWaveformSettings.COLOR_BRAND_CLAUDE,
                RamblerWaveformSettings.snapshot(app).getListeningColorValue());
        assertEquals(RamblerWaveformSettings.COLOR_BRAND_PERPLEXITY,
                RamblerWaveformSettings.orbCustomSnapshot(app).getListeningColorValue());
        assertEquals(RamblerWaveformSettings.THEME_PACK_CLAUDE,
                RamblerWaveformSettings.detectActiveThemePack(RamblerWaveformSettings.snapshot(app)));
        assertEquals(RamblerWaveformSettings.THEME_PACK_PERPLEXITY,
                RamblerWaveformSettings.detectActiveThemePack(RamblerWaveformSettings.orbCustomSnapshot(app)));
    }

    @Test
    public void v4010SettingsTargetCustomizationWholeBarGlowAndStudioCombinations() {
        final List<Intent> launchedIntents = new ArrayList<Intent>();
        RamblerVoiceOrbRuntime.setActivityLaunchHookForTesting(
                new RamblerVoiceOrbRuntime.ActivityLaunchHook() {
                    @Override
                    public boolean launch(Context context, Intent intent) {
                        launchedIntents.add(intent);
                        return true;
                    }
                });
        try {
            FakeLanguageBackend langBackend = new FakeLanguageBackend(createSampleLanguages(3));
            RamblerVoiceOrbLanguageBridge.setBackendForTesting(langBackend);

            // 1. Default Settings button destination is normal Gboard Settings (SettingsActivity)
            assertEquals(RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_GBOARD,
                    RamblerEnhancementsSettings.readOrbSettingsTarget(app));
            assertTrue("Full-bar toolbar glow must default to ON",
                    RamblerWaveformSettings.snapshot(app).isFullBarGlowEnabled());

            TestImeHarness ime = createImeHarness(1080, 2400);
            ime.ic.committedTextBuffer.append("Hello");
            RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app);
            ShadowLooper.idleMainLooper();
            measureAndLayoutOverlay(ime);

            RamblerFloatingVoiceToolbarView toolbar = RamblerVoiceOrbRuntime.getToolbarViewForTesting();
            assertNotNull(toolbar);

            // Tap Toolbar ⚙ with default -> Gboard SettingsActivity
            tapButton(toolbar, RamblerFloatingVoiceToolbarView.BTN_SETTINGS);
            ShadowLooper.idleMainLooper();
            assertEquals(1, launchedIntents.size());
            assertEquals(RamblerVoiceOrbRuntime.GBOARD_SETTINGS_ACTIVITY,
                    launchedIntents.get(0).getComponent().getClassName());
            launchedIntents.clear();

            // Switch Settings target -> Rambler+ Enhancements Hub (no EXTRA_SECTION)
            assertTrue(RamblerEnhancementsSettings.writeOrbSettingsTarget(
                    app, RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_ENHANCEMENTS));
            tapButton(toolbar, RamblerFloatingVoiceToolbarView.BTN_SETTINGS);
            ShadowLooper.idleMainLooper();
            assertEquals(1, launchedIntents.size());
            assertEquals(RamblerEnhancementsActivity.class.getName(),
                    launchedIntents.get(0).getComponent().getClassName());
            assertNull("Hub destination must not pin a sub-section",
                    launchedIntents.get(0).getStringExtra(RamblerEnhancementsActivity.EXTRA_SECTION));
            launchedIntents.clear();

            // Switch Settings target -> Voice Toolbar & Orb direct section
            assertTrue(RamblerEnhancementsSettings.writeOrbSettingsTarget(
                    app, RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_ORB));
            tapButton(toolbar, RamblerFloatingVoiceToolbarView.BTN_SETTINGS);
            ShadowLooper.idleMainLooper();
            assertEquals(1, launchedIntents.size());
            assertEquals(RamblerEnhancementsActivity.SECTION_VOICE_ORB,
                    launchedIntents.get(0).getStringExtra(RamblerEnhancementsActivity.EXTRA_SECTION));
            launchedIntents.clear();

            // 2. Render ALL 6 Studio theme packs + cross-color combinations on Vertical Toolbar,
            //    Horizontal Toolbar, Circular Orb, and Live Preview in BOTH Listening & Processing!
            String[] packs = {
                    RamblerWaveformSettings.THEME_PACK_PERPLEXITY,
                    RamblerWaveformSettings.THEME_PACK_GEMINI,
                    RamblerWaveformSettings.THEME_PACK_CLAUDE,
                    RamblerWaveformSettings.THEME_PACK_SIRI,
                    RamblerWaveformSettings.THEME_PACK_LIQUID_GLASS,
                    RamblerWaveformSettings.THEME_PACK_HEX
            };
            RamblerBorderWaveformPreviewView preview = new RamblerBorderWaveformPreviewView(app);
            preview.measure(
                    View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(192, View.MeasureSpec.EXACTLY));
            preview.layout(0, 0, 640, 192);
            Canvas prevCanvas = new Canvas(Bitmap.createBitmap(640, 192, Bitmap.Config.ARGB_8888));

            for (String pack : packs) {
                assertTrue(RamblerWaveformSettings.applyThemePack(app, pack, false));
                RamblerWaveformSettings.SettingsSnapshot snap = RamblerWaveformSettings.snapshot(app);
                assertEquals(pack, RamblerWaveformSettings.detectActiveThemePack(snap));

                // Expanded vertical toolbar surface glow + border
                Canvas vCanvas = new Canvas(Bitmap.createBitmap(
                        Math.max(1, toolbar.getWidth()), Math.max(1, toolbar.getHeight()), Bitmap.Config.ARGB_8888));
                for (int stage : new int[]{
                        RamblerBorderWaveformRenderer.STAGE_LISTENING,
                        RamblerBorderWaveformRenderer.STAGE_PROCESSING}) {
                    toolbar.setVoiceStage(stage);
                    toolbar.setSpeechLevel(stage == RamblerBorderWaveformRenderer.STAGE_LISTENING ? 72 : 0);
                    toolbar.draw(vCanvas);
                    preview.setPreviewState(snap, stage);
                    preview.draw(prevCanvas);
                }
            }

            // Flip to Horizontal toolbar & verify cross-theme combinations (Perplexity motion + Gemini color,
            // Liquid Glass + Custom Emerald) + border-only toggle (fullBarGlow=false)
            tapButton(toolbar, RamblerFloatingVoiceToolbarView.BTN_FLIP_ORIENTATION);
            ShadowLooper.idleMainLooper();
            measureAndLayoutOverlay(ime);
            Canvas hCanvas = new Canvas(Bitmap.createBitmap(
                    Math.max(1, toolbar.getWidth()), Math.max(1, toolbar.getHeight()), Bitmap.Config.ARGB_8888));
            RamblerWaveformSettings.writeListeningStyle(app, RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR);
            RamblerWaveformSettings.writeListeningColor(app, RamblerWaveformSettings.COLOR_BRAND_GEMINI);
            toolbar.setVoiceStage(RamblerBorderWaveformRenderer.STAGE_LISTENING);
            toolbar.setSpeechLevel(80);
            toolbar.draw(hCanvas);

            RamblerWaveformSettings.writeFullBarGlowEnabled(app, false);
            assertFalse(RamblerWaveformSettings.snapshot(app).isFullBarGlowEnabled());
            toolbar.draw(hCanvas);

            // Shrink to Circular Orb and draw Siri Aura & Liquid Glass + Perplexity 3D Sphere centerpieces
            tapButton(toolbar, RamblerFloatingVoiceToolbarView.BTN_SHRINK);
            ShadowLooper.idleMainLooper();
            measureAndLayoutOverlay(ime);
            Canvas orbCanvas = new Canvas(Bitmap.createBitmap(
                    Math.max(1, toolbar.getWidth()), Math.max(1, toolbar.getHeight()), Bitmap.Config.ARGB_8888));
            for (String pack : new String[]{
                    RamblerWaveformSettings.THEME_PACK_PERPLEXITY,
                    RamblerWaveformSettings.THEME_PACK_GEMINI,
                    RamblerWaveformSettings.THEME_PACK_SIRI,
                    RamblerWaveformSettings.THEME_PACK_LIQUID_GLASS}) {
                RamblerWaveformSettings.applyThemePack(app, pack, false);
                toolbar.setVoiceStage(RamblerBorderWaveformRenderer.STAGE_LISTENING);
                toolbar.setSpeechLevel(78);
                toolbar.draw(orbCanvas);
                toolbar.setVoiceStage(RamblerBorderWaveformRenderer.STAGE_PROCESSING);
                toolbar.draw(orbCanvas);
            }

            // 3. Backup & Restore round-trip of orbSettingsTarget, fullBarGlow, and BRAND_SIRI
            RamblerEnhancementsSettings.writeOrbSettingsTarget(
                    app, RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_ENHANCEMENTS);
            RamblerWaveformSettings.applyThemePack(app, RamblerWaveformSettings.THEME_PACK_SIRI, false);
            RamblerWaveformSettings.writeFullBarGlowEnabled(app, false);
            String exported = RamblerBackupManager.exportJson(app);

            RamblerEnhancementsSettings.preferencesOrNull(app).edit().clear().commit();
            RamblerWaveformSettings.preferencesOrNull(app).edit().clear().commit();
            RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, exported);
            assertTrue("v40.10.0 backup import must succeed: " + res.message, res.success);
            assertEquals(RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_ENHANCEMENTS,
                    RamblerEnhancementsSettings.readOrbSettingsTarget(app));
            assertEquals(RamblerWaveformSettings.LISTENING_SIRI_AURA,
                    RamblerWaveformSettings.snapshot(app).getListeningStyle());
            assertEquals(RamblerWaveformSettings.COLOR_BRAND_SIRI,
                    RamblerWaveformSettings.snapshot(app).getListeningColorValue());
            assertFalse(RamblerWaveformSettings.snapshot(app).isFullBarGlowEnabled());
        } finally {
            RamblerVoiceOrbRuntime.setActivityLaunchHookForTesting(null);
        }
    }
}
