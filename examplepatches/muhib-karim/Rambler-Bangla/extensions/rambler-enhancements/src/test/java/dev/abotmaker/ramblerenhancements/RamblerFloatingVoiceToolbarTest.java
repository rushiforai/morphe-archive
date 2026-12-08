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
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Icon;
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

            assertEquals("Expected langCount + 2 sectors for N=" + langCount,
                    langCount + 2, sectors.size());

            // Deadzone at center MUST always return -1
            assertEquals(-1, RamblerRadialWheelView.computeSectorIndex(0f, 0f, deadzone, sectors));
            assertEquals(-1, RamblerRadialWheelView.computeSectorIndex(15f, -15f, deadzone, sectors));

            // 12 o'clock (straight up: dx=0, dy=-probeDist) MUST ALWAYS hit Expand Toolbar
            int topIdx = RamblerRadialWheelView.computeSectorIndex(0f, -probeDist, deadzone, sectors);
            assertTrue("12 o'clock must hit a sector for N=" + langCount, topIdx >= 0);
            assertEquals("12 o'clock must be Expand Toolbar for N=" + langCount,
                    RamblerRadialWheelView.TYPE_EXPAND_TOOLBAR, sectors.get(topIdx).type);

            // 6 o'clock (straight down: dx=0, dy=+probeDist) MUST ALWAYS hit Full Keyboard
            int botIdx = RamblerRadialWheelView.computeSectorIndex(0f, probeDist, deadzone, sectors);
            assertTrue("6 o'clock must hit a sector for N=" + langCount, botIdx >= 0);
            assertEquals("6 o'clock must be Full Keyboard for N=" + langCount,
                    RamblerRadialWheelView.TYPE_FULL_KEYBOARD, sectors.get(botIdx).type);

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

        // MODE_LANGUAGES_ONLY distributes all languages evenly around 360°
        List<RamblerVoiceOrbLanguageBridge.LanguageOption> fourLangs = createSampleLanguages(4);
        List<RamblerRadialWheelView.Sector> langOnly = RamblerRadialWheelView.buildSectors(
                RamblerRadialWheelView.MODE_LANGUAGES_ONLY, fourLangs);
        assertEquals(4, langOnly.size());
        for (RamblerRadialWheelView.Sector s : langOnly) {
            assertEquals(RamblerRadialWheelView.TYPE_LANGUAGE, s.type);
            assertEquals(90f, s.sweepDeg, 0.01f);
        }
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

        // Sliding up onto 12 o'clock of the shifted wheel selects Expand Toolbar!
        wheel.updatePointer(wheel.getWheelCenterX(), wheel.getWheelCenterY() - wheel.getEffectiveOuterRadiusPx() * 0.75f);
        assertNotNull(wheel.getHoveredSector());
        assertEquals(RamblerRadialWheelView.TYPE_EXPAND_TOOLBAR, wheel.getHoveredSector().type);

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

        // Insets touchableRegion immediately tracks the new dragged orb bounds!
        InputMethodService.Insets insetsAfterDrag = new InputMethodService.Insets();
        RamblerVoiceOrbRuntime.adjustComputeInsets(ime.service, insetsAfterDrag);
        Rect touchBounds = RamblerVoiceOrbRuntime.getLastTouchableBoundsForTesting();
        assertTrue("Touchable region must shift to new dragged X",
                touchBounds.left >= lpAfter.leftMargin - 30);
        assertTrue("Touchable region must shift to new dragged Y",
                touchBounds.top >= lpAfter.topMargin - 30);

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

        // 4. Hold 220ms -> slide UP (12 o'clock) -> release expands back to Full Floating Toolbar!
        t += 500L;
        dispatchLocalTouch(orb, t, t, MotionEvent.ACTION_DOWN, cx, cy);
        ShadowLooper.idleMainLooper(240L, TimeUnit.MILLISECONDS);
        assertTrue(RamblerVoiceOrbRuntime.isRadialWheelOpen());
        float expandOverlayX = wheel.getWheelCenterX();
        float expandOverlayY = wheel.getWheelCenterY() - wheel.getEffectiveOuterRadiusPx() * 0.75f;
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

        // Now hold 220ms again and deliberately slide > 15dp onto 12 o'clock Expand Toolbar -> commits!
        t += 500L;
        dispatchLocalTouch(orb, t, t, MotionEvent.ACTION_DOWN, touchX, touchY);
        ShadowLooper.idleMainLooper(240L, TimeUnit.MILLISECONDS);
        assertTrue(RamblerVoiceOrbRuntime.isRadialWheelOpen());
        float expandOverlayX = wheel.getWheelCenterX();
        float expandOverlayY = wheel.getWheelCenterY() - wheel.getEffectiveOuterRadiusPx() * 0.75f;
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

        // P2 #14: Holding Language button with 0 enabled languages must NOT stick wheelOpen = true
        RectF langRect = toolbar.getButtonBoundsForTesting(RamblerFloatingVoiceToolbarView.BTN_LANGUAGE);
        long t = SystemClock.uptimeMillis();
        dispatchLocalTouch(toolbar, t, t, MotionEvent.ACTION_DOWN, langRect.centerX(), langRect.centerY());
        ShadowLooper.idleMainLooper(260L, TimeUnit.MILLISECONDS);
        assertFalse(RamblerVoiceOrbRuntime.isRadialWheelOpen());
        assertFalse(toolbar.isWheelOpenForTesting());
        dispatchLocalTouch(toolbar, t, t + 280L, MotionEvent.ACTION_UP, langRect.centerX(), langRect.centerY());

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
    public void importingLegacyV4000BackupNeverResurrectsSeamlessVoiceTyping() throws Exception {
        // Pre-set Seamless OFF (v40.1.0 default)
        assertFalse(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app));
        assertFalse(RamblerEnhancementsSettings.readAutoCollapseOnMic(app));
        assertFalse(RamblerEnhancementsSettings.readDirectToVoiceToolbar(app));

        // Legacy v40.0.0 backup with all 3 Seamless keys set true
        String v4000Backup = "{"
                + "\"schemaVersion\":1,"
                + "\"behavior\":{"
                + "  \"nativeVoiceToolbarEnabled\":true,"
                + "  \"autoCollapseOnMic\":true,"
                + "  \"directToVoiceToolbar\":true,"
                + "  \"stripTrailingPeriod\":true"
                + "}}";
        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, v4000Backup);
        assertTrue(res.message, res.success);

        assertFalse("Importing v40.0.0 backup must NEVER re-enable nativeVoiceToolbarEnabled",
                RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app));
        assertFalse("Importing v40.0.0 backup must NEVER re-enable autoCollapseOnMic",
                RamblerEnhancementsSettings.readAutoCollapseOnMic(app));
        assertFalse("Importing v40.0.0 backup must NEVER re-enable directToVoiceToolbar",
                RamblerEnhancementsSettings.readDirectToVoiceToolbar(app));
        assertTrue("Other valid backup settings must still import normally",
                RamblerEnhancementsSettings.readStripTrailingPeriod(app));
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

    private static final class FakeLanguageBackend implements RamblerVoiceOrbLanguageBridge.Backend {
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

    private static final class RecordingInputConnection extends BaseInputConnection {
        int deleteCount = 0;
        int lastEditorAction = EditorInfo.IME_ACTION_NONE;
        boolean enterKeySent = false;

        RecordingInputConnection(View targetView) {
            super(targetView, false);
        }

        @Override
        public CharSequence getSelectedText(int flags) {
            return null;
        }

        @Override
        public boolean deleteSurroundingText(int beforeLength, int afterLength) {
            deleteCount += beforeLength;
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
}
