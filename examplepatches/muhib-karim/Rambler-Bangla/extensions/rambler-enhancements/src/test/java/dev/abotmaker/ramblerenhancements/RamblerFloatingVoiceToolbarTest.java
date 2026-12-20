package dev.abotmaker.ramblerenhancements;

import static dev.abotmaker.ramblerenhancements.RamblerTestFixtures.*;
import static org.junit.Assert.*;

import android.app.*;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.*;
import android.graphics.drawable.*;
import android.inputmethodservice.InputMethodService;
import android.os.*;
import android.text.InputType;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.shadows.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerFloatingVoiceToolbarTest {
    private Application app;

    @Before public void setUp() {
        app = RuntimeEnvironment.getApplication(); resetAllRuntimes(app);
        RamblerDynamicConfig.FEATURE_VOICE_ORB = true; RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
    }

    @After public void tearDown() { resetAllRuntimes(app); }

    private ImeHarness harness() { return createImeHarness(app, 1080, 2400, null); }
    private Context uiCtx(int night) {
        Configuration cfg = new Configuration(app.getResources().getConfiguration());
        cfg.uiMode = (cfg.uiMode & ~Configuration.UI_MODE_NIGHT_MASK) | night;
        return app.createConfigurationContext(cfg);
    }
    private FakeAgenticExtension installAgentic() {
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = FakeAgenticExtension.class.getName();
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = "isActive";
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_TRIGGER_METHOD = "trigger";
        RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD = "context";
        FakeAgenticExtension ext = new FakeAgenticExtension(app);
        RamblerSpacebarTrigger.onAgenticExtensionCreated(ext); return ext;
    }
    private static boolean anyContains(List<Rect> rects, int x, int y) { if (rects != null) for (Rect r : rects) if (r.contains(x, y)) return true; return false; }
    private static RamblerRadialWheelView.Sector findSector(List<RamblerRadialWheelView.Sector> sectors, int type) { for (RamblerRadialWheelView.Sector s : sectors) if (s != null && s.type == type) return s; return null; }
    private static int leftM(View v) { return ((FrameLayout.LayoutParams) v.getLayoutParams()).leftMargin; }
    private static int topM(View v) { return ((FrameLayout.LayoutParams) v.getLayoutParams()).topMargin; }
    private static int grav(View v) { return ((FrameLayout.LayoutParams) v.getLayoutParams()).gravity; }
    private static List<Rect> insetsRects(ImeHarness ime) { RamblerVoiceOrbRuntime.adjustComputeInsets(ime.service, new InputMethodService.Insets()); return RamblerVoiceOrbRuntime.getLastTouchableRectsForTesting(); }
    private static RamblerRadialWheelView holdOpenWheel(View anchor, float x, float y, long t, long holdMs) {
        dispatchTouch(anchor, t, t, MotionEvent.ACTION_DOWN, x, y); idle(holdMs); assertTrue(RamblerVoiceOrbRuntime.isRadialWheelOpen());
        return RamblerVoiceOrbRuntime.getRadialWheelViewForTesting();
    }
    private static void slideToSector(View anchorView, RamblerRadialWheelView wheel, float ox, float oy, long t, float downX, float downY) {
        float lx = downX + (ox - (anchorView.getLeft() + downX)), ly = downY + (oy - (anchorView.getTop() + downY));
        dispatchTouch(anchorView, t, t + 260L, MotionEvent.ACTION_MOVE, lx, ly); dispatchTouch(anchorView, t, t + 290L, MotionEvent.ACTION_UP, lx, ly);
    }
    private static void slideToSector(RamblerFloatingVoiceToolbarView orb, RamblerRadialWheelView wheel, RamblerRadialWheelView.Sector s, long t, float cx, float cy) {
        double rad = Math.toRadians(s.midDeg);
        slideToSector(orb, wheel, wheel.getWheelCenterX() + (float) (Math.cos(rad) * wheel.getEffectiveOuterRadiusPx() * 0.72f),
                wheel.getWheelCenterY() + (float) (Math.sin(rad) * wheel.getEffectiveOuterRadiusPx() * 0.72f), t, cx, cy);
    }

    public static final class FakeAgenticExtension {
        public final Context context; public final AtomicInteger triggerCount = new AtomicInteger(0);
        public FakeAgenticExtension(Context context) { this.context = context; }
        public boolean isActive() { return true; }
        public boolean trigger() { triggerCount.incrementAndGet(); return true; }
    }

    @Test public void seamlessVoiceDisabledByDefaultAndV4010MigrationDisablesUpgradedPrefsSafely() {
        assertFalse(RamblerEnhancementsSettings.DEFAULT_NATIVE_VOICE_TOOLBAR || RamblerEnhancementsSettings.DEFAULT_DIRECT_TO_VOICE_TOOLBAR || RamblerEnhancementsSettings.DEFAULT_AUTO_COLLAPSE_ON_MIC);
        assertFalse(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app) || RamblerEnhancementsSettings.readDirectToVoiceToolbar(app) || RamblerEnhancementsSettings.readAutoCollapseOnMic(app));
        assertTrue(RamblerEnhancementsSettings.readFloatingVoiceToolbarEnabled(app));
        assertEquals(RamblerEnhancementsSettings.FLOATING_ORIENTATION_VERTICAL, RamblerEnhancementsSettings.readFloatingToolbarOrientation(app));
        assertFalse(RamblerEnhancementsSettings.readFloatingToolbarShrunk(app) || RamblerEnhancementsSettings.readFloatingToolbarAutoStart(app));
        assertEquals(RamblerEnhancementsSettings.DEFAULT_FLOATING_TOOLBAR_X_FRAC, RamblerEnhancementsSettings.readFloatingToolbarXFrac(app), 0.001f);
        assertEquals(RamblerEnhancementsSettings.DEFAULT_FLOATING_TOOLBAR_Y_FRAC, RamblerEnhancementsSettings.readFloatingToolbarYFrac(app), 0.001f);
        assertTrue(RamblerEnhancementsSettings.readFloatingOrbXFrac(app) < 0f && RamblerEnhancementsSettings.readFloatingOrbYFrac(app) < 0f);

        RamblerEnhancementsSettings.writeNativeVoiceToolbarEnabled(app, true);
        RamblerEnhancementsSettings.writeDirectToVoiceToolbar(app, true); RamblerEnhancementsSettings.writeAutoCollapseOnMic(app, true);
        ShadowUserManager shadowUm = Shadows.shadowOf(app.getSystemService(UserManager.class));
        shadowUm.setUserUnlocked(false); assertFalse(RamblerEnhancementsSettings.migrateV4010DefaultsIfNeeded(app));
        RamblerHiddenFlagOverrideRuntime.applyAtStartupIfNeeded(app); RamblerHiddenFlagOverrideRuntime.ensurePostUnlockMigrationIfNeeded(app);
        shadowUm.setUserUnlocked(true); RamblerHiddenFlagOverrideRuntime.ensurePostUnlockMigrationIfNeeded(app);
        assertFalse(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app) || RamblerEnhancementsSettings.readDirectToVoiceToolbar(app)
                || RamblerEnhancementsSettings.readAutoCollapseOnMic(app) || RamblerEnhancementsSettings.migrateV4010DefaultsIfNeeded(app));
    }

    @Test public void floatingToolbarSettingsPersistenceResetAndBackupRoundTrip() throws Exception {
        RamblerEnhancementsSettings.writeFloatingVoiceToolbarEnabled(app, false);
        RamblerEnhancementsSettings.writeFloatingToolbarOrientation(app, RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL);
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(app, true); RamblerEnhancementsSettings.writeFloatingToolbarAutoStart(app, true);
        RamblerEnhancementsSettings.writeFloatingToolbarPosition(app, 0.85f, 0.22f); RamblerEnhancementsSettings.writeFloatingOrbPosition(app, 0.72f, 0.64f);
        assertFalse(RamblerEnhancementsSettings.readFloatingVoiceToolbarEnabled(app));
        assertEquals(RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL, RamblerEnhancementsSettings.readFloatingToolbarOrientation(app));
        assertTrue(RamblerEnhancementsSettings.readFloatingToolbarShrunk(app) && RamblerEnhancementsSettings.readFloatingToolbarAutoStart(app));
        assertEquals(0.85f, RamblerEnhancementsSettings.readFloatingToolbarXFrac(app), 0.001f); assertEquals(0.22f, RamblerEnhancementsSettings.readFloatingToolbarYFrac(app), 0.001f);
        assertEquals(0.72f, RamblerEnhancementsSettings.readFloatingOrbXFrac(app), 0.001f); assertEquals(0.64f, RamblerEnhancementsSettings.readFloatingOrbYFrac(app), 0.001f);

        String exported = RamblerBackupManager.exportJson(app);
        for (String k : new String[]{"\"floatingVoiceToolbarEnabled\": false", "\"floatingToolbarOrientation\": \"horizontal\"", "\"floatingToolbarShrunk\": true", "\"floatingToolbarAutoStart\": true"}) assertTrue(exported.contains(k));
        clearPrefs(app); assertTrue(RamblerEnhancementsSettings.readFloatingVoiceToolbarEnabled(app));
        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, exported); assertTrue(res.message, res.success);
        assertFalse(RamblerEnhancementsSettings.readFloatingVoiceToolbarEnabled(app));
        assertEquals(RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL, RamblerEnhancementsSettings.readFloatingToolbarOrientation(app));
        assertTrue(RamblerEnhancementsSettings.readFloatingToolbarShrunk(app) && RamblerEnhancementsSettings.readFloatingToolbarAutoStart(app));

        RamblerEnhancementsSettings.writeFloatingToolbarPosition(app, 0.9f, 0.9f); RamblerEnhancementsSettings.writeFloatingOrbPosition(app, 0.9f, 0.9f);
        assertTrue(RamblerEnhancementsSettings.resetFloatingToolbarPositions(app));
        assertEquals(RamblerEnhancementsSettings.DEFAULT_FLOATING_TOOLBAR_X_FRAC, RamblerEnhancementsSettings.readFloatingToolbarXFrac(app), 0.001f);
        assertEquals(RamblerEnhancementsSettings.DEFAULT_FLOATING_TOOLBAR_Y_FRAC, RamblerEnhancementsSettings.readFloatingToolbarYFrac(app), 0.001f);
        assertTrue(RamblerEnhancementsSettings.readFloatingOrbXFrac(app) < 0f && RamblerEnhancementsSettings.readFloatingOrbYFrac(app) < 0f);
    }

    @Test public void singleVoiceToolbarAccessPointRegistersAndRespectsToggleAndFeatureFlag() {
        assertEquals("Voice Toolbar", RamblerToolbarAccessPoint.VOICE_ORB_LABEL);
        assertTrue(RamblerToolbarAccessPoint.shouldIncludeVoiceOrb(app)); assertNotNull(RamblerToolbarAccessPoint.createVoiceToolbarIcon(app));
        List<String> enabled = RamblerToolbarAccessPoint.updateCatalogTokens(Arrays.asList("clipboard", "settings"), true, RamblerToolbarAccessPoint.shouldIncludeVoiceOrb(app), true);
        assertTrue(enabled.contains(RamblerToolbarAccessPoint.VOICE_ORB_TOKEN) && enabled.contains(RamblerToolbarAccessPoint.TOKEN));
        RamblerEnhancementsSettings.writeFloatingVoiceToolbarEnabled(app, false); assertFalse(RamblerToolbarAccessPoint.shouldIncludeVoiceOrb(app));
        List<String> disabled = RamblerToolbarAccessPoint.updateCatalogTokens(enabled, true, RamblerToolbarAccessPoint.shouldIncludeVoiceOrb(app), true);
        assertFalse(disabled.contains(RamblerToolbarAccessPoint.VOICE_ORB_TOKEN)); assertTrue(disabled.contains(RamblerToolbarAccessPoint.TOKEN));
        RamblerEnhancementsSettings.writeFloatingVoiceToolbarEnabled(app, true); RamblerDynamicConfig.FEATURE_VOICE_ORB = false;
        assertFalse(RamblerToolbarAccessPoint.shouldIncludeVoiceOrb(app));
    }

    @Test public void radialWheelMaintainsMuscleMemoryTopExpandBottomKeyboardAcrossOneToSixLanguages() {
        float dz = 40f, probe = 120f;
        for (int n = 0; n <= 6; n++) {
            List<RamblerRadialWheelView.Sector> sectors = RamblerRadialWheelView.buildSectors(RamblerRadialWheelView.MODE_ORB_WHEEL, sampleLanguages(n));
            assertEquals(n + 3, sectors.size());
            assertEquals(-1, RamblerRadialWheelView.computeSectorIndex(0f, 0f, dz, sectors));
            assertEquals(-1, RamblerRadialWheelView.computeSectorIndex(15f, -15f, dz, sectors));
            assertEquals(RamblerRadialWheelView.TYPE_EXPAND_TOOLBAR, sectors.get(RamblerRadialWheelView.computeSectorIndex(-probe * 0.42f, -probe * 0.91f, dz, sectors)).type);
            assertEquals(RamblerRadialWheelView.TYPE_OPEN_SETTINGS, sectors.get(RamblerRadialWheelView.computeSectorIndex(probe * 0.42f, -probe * 0.91f, dz, sectors)).type);
            assertEquals(RamblerRadialWheelView.TYPE_FULL_KEYBOARD, sectors.get(RamblerRadialWheelView.computeSectorIndex(0f, probe, dz, sectors)).type);
            float sweep = 0f; int langHits = 0;
            for (int i = 0; i < sectors.size(); i++) {
                RamblerRadialWheelView.Sector s = sectors.get(i); sweep += s.sweepDeg; double rad = Math.toRadians(s.midDeg);
                assertEquals(i, RamblerRadialWheelView.computeSectorIndex((float) Math.cos(rad) * probe, (float) Math.sin(rad) * probe, dz, sectors));
                if (s.type == RamblerRadialWheelView.TYPE_LANGUAGE) langHits++;
            }
            assertEquals(360f, sweep, 0.05f); assertEquals(n, langHits);
            for (int deg = 0; deg < 360; deg++) assertTrue(RamblerRadialWheelView.computeSectorIndex((float) Math.cos(Math.toRadians(deg + 0.37)) * probe, (float) Math.sin(Math.toRadians(deg + 0.37)) * probe, dz, sectors) >= 0);
        }
        List<RamblerRadialWheelView.Sector> langOnly = RamblerRadialWheelView.buildSectors(RamblerRadialWheelView.MODE_LANGUAGES_ONLY, sampleLanguages(4));
        assertEquals(5, langOnly.size()); assertEquals(RamblerRadialWheelView.TYPE_ADD_LANGUAGES, langOnly.get(0).type);
        assertEquals(RamblerRadialWheelView.TYPE_ADD_LANGUAGES, langOnly.get(RamblerRadialWheelView.computeSectorIndex(0f, probe, dz, langOnly)).type);
        for (int i = 1; i < langOnly.size(); i++) { assertEquals(RamblerRadialWheelView.TYPE_LANGUAGE, langOnly.get(i).type); assertEquals(72f, langOnly.get(i).sweepDeg, 0.01f); }
        List<RamblerRadialWheelView.Sector> zeroLangOnly = RamblerRadialWheelView.buildSectors(RamblerRadialWheelView.MODE_LANGUAGES_ONLY, Collections.emptyList());
        assertEquals(1, zeroLangOnly.size()); assertEquals(RamblerRadialWheelView.TYPE_ADD_LANGUAGES, zeroLangOnly.get(0).type);
    }

    @Test public void radialWheelEdgeAwareCenterClampingPreventsClippingOnAllFourCornersAndEdges() {
        RectF safe = new RectF(10f, 60f, 1070f, 2340f); float radius = 280f, margin = 20f; float[] out = new float[2];
        for (float[] a : new float[][]{{0f, 0f}, {1080f, 0f}, {0f, 2400f}, {1080f, 2400f}, {540f, 0f}, {540f, 2400f}, {0f, 1200f}, {1080f, 1200f}}) {
            RamblerRadialWheelView.clampWheelCenter(a[0], a[1], radius, margin, safe, out);
            assertTrue(out[0] - radius >= safe.left + margin - 0.01f && out[0] + radius <= safe.right - margin + 0.01f);
            assertTrue(out[1] - radius >= safe.top + margin - 0.01f && out[1] + radius <= safe.bottom - margin + 0.01f);
        }
        RamblerRadialWheelView wheel = new RamblerRadialWheelView(app); wheel.layout(0, 0, 1080, 2400);
        wheel.open(RamblerRadialWheelView.MODE_ORB_WHEEL, sampleLanguages(3), 12f, 70f, safe);
        assertTrue(wheel.isWheelOpen() && wheel.getWheelCenterX() > 100f);
        wheel.updatePointer(12f, 70f); assertEquals(-1, wheel.getHoveredIndex()); assertNull(wheel.getHoveredSector());
        wheel.updatePointer(wheel.getWheelCenterX() - wheel.getEffectiveOuterRadiusPx() * 0.35f, wheel.getWheelCenterY() - wheel.getEffectiveOuterRadiusPx() * 0.72f);
        assertEquals(RamblerRadialWheelView.TYPE_EXPAND_TOOLBAR, wheel.getHoveredSector().type);
        wheel.updatePointer(wheel.getWheelCenterX() + wheel.getEffectiveOuterRadiusPx() * 0.35f, wheel.getWheelCenterY() - wheel.getEffectiveOuterRadiusPx() * 0.72f);
        assertEquals(RamblerRadialWheelView.TYPE_OPEN_SETTINGS, wheel.getHoveredSector().type);
        drawBitmap(wheel);
    }

    @Test public void shrunkOrbTouchStateMachineSupportsZeroDelayTapFree2DDragAndHoldRadialWheel() {
        FakeLanguageBackend langBackend = new FakeLanguageBackend(sampleLanguages(3)); RamblerVoiceOrbLanguageBridge.setBackendForTesting(langBackend);
        FakeAgenticExtension agentic = installAgentic(); RamblerEnhancementsSettings.writeFloatingToolbarShrunk(app, true);
        ImeHarness ime = harness(); RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app); idle();
        assertTrue(RamblerVoiceOrbRuntime.isFloatingModeActive() && RamblerVoiceOrbRuntime.isShrunkOrbMode());
        RamblerFloatingVoiceToolbarView orb = RamblerVoiceOrbRuntime.getToolbarViewForTesting(); assertNotNull(orb); assertTrue(orb.isShrunk());
        ime.layoutOverlay();

        long t = SystemClock.uptimeMillis(); float cx = orb.getWidth() * 0.5f, cy = orb.getHeight() * 0.5f;
        dispatchTouch(orb, t, t, MotionEvent.ACTION_DOWN, cx, cy); dispatchTouch(orb, t, t + 40L, MotionEvent.ACTION_UP, cx + 1f, cy - 1f);
        assertEquals(1, agentic.triggerCount.get()); assertFalse(RamblerVoiceOrbRuntime.isRadialWheelOpen());

        int lp0L = leftM(orb), lp0T = topM(orb); t += 100L;
        dispatchTouch(orb, t, t, MotionEvent.ACTION_DOWN, cx, cy); dispatchTouch(orb, t, t + 30L, MotionEvent.ACTION_MOVE, cx + 320f, cy + 260f);
        idle(300L); assertFalse(RamblerVoiceOrbRuntime.isRadialWheelOpen());
        dispatchTouch(orb, t, t + 320L, MotionEvent.ACTION_UP, cx + 320f, cy + 260f);
        int lp1L = leftM(orb), lp1T = topM(orb);
        assertTrue(lp1L > lp0L + 100 && lp1T > lp0T + 100);
        assertEquals(0f, orb.getTranslationX(), 0.01f); assertEquals(0f, orb.getTranslationY(), 0.01f);
        assertTrue(RamblerEnhancementsSettings.readFloatingOrbXFrac(app) > 0.1f && RamblerEnhancementsSettings.readFloatingOrbYFrac(app) > 0.1f);
        assertEquals(1, agentic.triggerCount.get());

        Rect orbRect = insetsRects(ime).get(0); assertTrue(orbRect.left >= lp1L - 30 && orbRect.top >= lp1T - 30); ime.layoutOverlay();
        t += 500L; RamblerRadialWheelView wheel = holdOpenWheel(orb, cx, cy, t, 240L);
        RamblerVoiceOrbRuntime.adjustComputeInsets(ime.service, new InputMethodService.Insets());
        assertEquals(new Rect(0, 0, 1080, 2400), RamblerVoiceOrbRuntime.getLastTouchableBoundsForTesting());

        RamblerRadialWheelView.Sector targetLang = null;
        for (RamblerRadialWheelView.Sector s : wheel.getSectorsForTesting()) if (s.type == RamblerRadialWheelView.TYPE_LANGUAGE && !s.activeLanguage) { targetLang = s; break; }
        assertNotNull(targetLang); slideToSector(orb, wheel, targetLang, t, cx, cy); assertFalse(RamblerVoiceOrbRuntime.isRadialWheelOpen());
        assertEquals(targetLang.languageOption.badge, langBackend.active.badge); assertEquals(targetLang.languageOption.badge, orb.getActiveLanguageBadge());

        t += 500L; holdOpenWheel(orb, cx, cy, t, 240L);
        slideToSector(orb, wheel, wheel.getWheelCenterX() - wheel.getEffectiveOuterRadiusPx() * 0.35f, wheel.getWheelCenterY() - wheel.getEffectiveOuterRadiusPx() * 0.72f, t, cx, cy);
        assertFalse(RamblerVoiceOrbRuntime.isRadialWheelOpen() || RamblerVoiceOrbRuntime.isShrunkOrbMode() || orb.isShrunk() || RamblerEnhancementsSettings.readFloatingToolbarShrunk(app));
    }

    @Test public void fullToolbarSupportsOrientationFlipShrinkHintBackspaceRepeatEnterAndLanguageCycle() {
        FakeLanguageBackend langBackend = new FakeLanguageBackend(sampleLanguages(3)); RamblerVoiceOrbLanguageBridge.setBackendForTesting(langBackend);
        ImeHarness ime = harness(); ime.editorInfo.imeOptions = EditorInfo.IME_ACTION_SEND;
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app); idle();
        RamblerFloatingVoiceToolbarView tb = RamblerVoiceOrbRuntime.getToolbarViewForTesting(); assertNotNull(tb);
        assertTrue(!tb.isShrunk() && tb.isVertical()); assertEquals(View.GONE, ime.primaryInputView.getVisibility()); ime.layoutOverlay();
        assertTrue(tb.getHeight() > tb.getWidth());

        tapBtn(tb, RamblerFloatingVoiceToolbarView.BTN_FLIP_ORIENTATION); idle(); assertFalse(tb.isVertical());
        assertEquals(RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL, RamblerEnhancementsSettings.readFloatingToolbarOrientation(app));
        ime.layoutOverlay(); assertTrue(tb.getWidth() > tb.getHeight());
        assertEquals("US", tb.getActiveLanguageBadge()); tapBtn(tb, RamblerFloatingVoiceToolbarView.BTN_LANGUAGE);
        assertEquals("\u09ac\u09be\u0982\u09b2\u09be", langBackend.active.badge); assertEquals("\u09ac\u09be\u0982\u09b2\u09be", tb.getActiveLanguageBadge());

        tapBtn(tb, RamblerFloatingVoiceToolbarView.BTN_BACKSPACE); assertEquals(1, ime.ic.deleteCount);
        RectF bsRect = tb.getButtonBoundsForTesting(RamblerFloatingVoiceToolbarView.BTN_BACKSPACE); long t = SystemClock.uptimeMillis();
        dispatchTouch(tb, t, t, MotionEvent.ACTION_DOWN, bsRect.centerX(), bsRect.centerY()); idle(510L);
        dispatchTouch(tb, t, t + 520L, MotionEvent.ACTION_UP, bsRect.centerX(), bsRect.centerY());
        assertTrue(ime.ic.deleteCount >= 3);

        int beforeDrag = ime.ic.deleteCount; t += 600L;
        dispatchTouch(tb, t, t, MotionEvent.ACTION_DOWN, bsRect.centerX(), bsRect.centerY());
        dispatchTouch(tb, t, t + 40L, MotionEvent.ACTION_MOVE, bsRect.centerX() + 120f, bsRect.centerY() + 10f); idle(450L);
        dispatchTouch(tb, t, t + 460L, MotionEvent.ACTION_UP, bsRect.centerX() + 120f, bsRect.centerY() + 10f);
        assertEquals(beforeDrag, ime.ic.deleteCount); ime.layoutOverlay();

        tapBtn(tb, RamblerFloatingVoiceToolbarView.BTN_ENTER); assertEquals(EditorInfo.IME_ACTION_SEND, ime.ic.lastEditorAction);
        ime.editorInfo.imeOptions = EditorInfo.IME_ACTION_NONE; tapBtn(tb, RamblerFloatingVoiceToolbarView.BTN_ENTER); assertTrue(ime.ic.enterKeySent);

        assertFalse(RamblerEnhancementsSettings.readFloatingOrbHintShown(app)); tapBtn(tb, RamblerFloatingVoiceToolbarView.BTN_SHRINK); idle();
        assertTrue(tb.isShrunk() && RamblerEnhancementsSettings.readFloatingOrbHintShown(app)); assertNotNull(RamblerVoiceOrbRuntime.getHintPillViewForTesting());
        idle(3500L); assertNull(RamblerVoiceOrbRuntime.getHintPillViewForTesting());

        ime.layoutOverlay(); t += 1000L; float cx = tb.getWidth() * 0.5f, cy = tb.getHeight() * 0.5f;
        RamblerRadialWheelView wheel = holdOpenWheel(tb, cx, cy, t, 240L);
        slideToSector(tb, wheel, wheel.getWheelCenterX(), wheel.getWheelCenterY() + wheel.getEffectiveOuterRadiusPx() * 0.75f, t, cx, cy);
        assertFalse(RamblerVoiceOrbRuntime.isFloatingModeActive()); assertEquals(View.VISIBLE, ime.primaryInputView.getVisibility());
    }

    @Test public void insetsNeverResizeAppSensitiveFieldsAutoExitAndVoiceCallbacksDriveBorderAcrossAllApis() {
        ImeHarness ime = harness();
        InputMethodService.Insets inactive = new InputMethodService.Insets();
        inactive.contentTopInsets = 1500; inactive.visibleTopInsets = 1500; inactive.touchableInsets = InputMethodService.Insets.TOUCHABLE_INSETS_CONTENT;
        RamblerVoiceOrbRuntime.adjustComputeInsets(ime.service, inactive);
        assertEquals(1500, inactive.contentTopInsets); assertEquals(InputMethodService.Insets.TOUCHABLE_INSETS_CONTENT, inactive.touchableInsets);

        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app); idle(); ime.layoutOverlay();
        InputMethodService.Insets active = new InputMethodService.Insets(); RamblerVoiceOrbRuntime.adjustComputeInsets(ime.service, active);
        assertEquals(2400, active.contentTopInsets); assertEquals(2400, active.visibleTopInsets);
        assertEquals(InputMethodService.Insets.TOUCHABLE_INSETS_REGION, active.touchableInsets);
        Rect touch = RamblerVoiceOrbRuntime.getLastTouchableBoundsForTesting(); assertTrue(!touch.isEmpty() && touch.width() < 450 && touch.height() < 1200);

        RamblerLegacyWaveformRuntime.setSdkOverrideForTesting(34); assertFalse(RamblerLegacyWaveformRuntime.usesLegacyPath());
        RamblerLegacyWaveformRuntime.onSessionStart(); idle(); assertEquals(RamblerBorderWaveformRenderer.STAGE_LISTENING, RamblerVoiceOrbRuntime.getActiveVoiceStage());
        RamblerLegacyWaveformRuntime.onListeningLevel((Object) null, 78); idle(); assertEquals(78, RamblerVoiceOrbRuntime.getLatestSpeechLevel());
        RamblerFloatingVoiceToolbarView tb = RamblerVoiceOrbRuntime.getToolbarViewForTesting(); assertEquals(78, tb.getSpeechLevel()); drawBitmap(tb);
        RamblerLegacyWaveformRuntime.onProcessing((Object) null); idle(); assertEquals(RamblerBorderWaveformRenderer.STAGE_PROCESSING, RamblerVoiceOrbRuntime.getActiveVoiceStage()); drawBitmap(tb);
        RamblerWaveformRuntime.onDictationCommitted(); idle(); assertEquals(RamblerBorderWaveformRenderer.STAGE_IDLE, RamblerVoiceOrbRuntime.getActiveVoiceStage()); drawBitmap(tb);

        ime.decorView.layout(0, 0, 2400, 1080); Configuration land = new Configuration(); land.orientation = Configuration.ORIENTATION_LANDSCAPE;
        RamblerVoiceOrbRuntime.onConfigurationChanged(ime.service, land); idle();
        int rotTop = topM(tb); assertTrue(rotTop >= 0 && rotTop < 1080);

        RamblerAtMentionStripRuntime.onInputWindowHidden(); idle();
        assertEquals(View.GONE, RamblerVoiceOrbRuntime.getOverlayContainerForTesting().getVisibility()); assertTrue(RamblerVoiceOrbRuntime.isFloatingModeActive());
        RamblerVoiceOrbRuntime.onInputViewStarted(ime.service, textEditor(null)); idle(); assertEquals(View.VISIBLE, RamblerVoiceOrbRuntime.getOverlayContainerForTesting().getVisibility());
        RamblerVoiceOrbRuntime.onInputViewStarted(ime.service, editor(null, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, 0)); idle();
        assertFalse(RamblerVoiceOrbRuntime.isFloatingModeActive()); assertEquals(View.VISIBLE, ime.primaryInputView.getVisibility());
        assertTrue(RamblerVoiceOrbRuntime.isSensitiveOrNumericEditor(editor(null, InputType.TYPE_CLASS_NUMBER, 0)));
        assertTrue(RamblerVoiceOrbRuntime.isSensitiveOrNumericEditor(editor(null, InputType.TYPE_CLASS_PHONE, 0)));
        EditorInfo otp = textEditor(null); otp.privateImeOptions = "com.example.otp_input"; assertTrue(RamblerVoiceOrbRuntime.isSensitiveOrNumericEditor(otp));
    }

    @Test public void offCenterThumbHoldNearEdgeIgnoresTremorAndOnlyCommitsAfterDeliberateDrag() {
        FakeLanguageBackend langBackend = new FakeLanguageBackend(sampleLanguages(3)); RamblerVoiceOrbLanguageBridge.setBackendForTesting(langBackend);
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(app, true); RamblerEnhancementsSettings.writeFloatingOrbPosition(app, 0.0f, 0.5f);
        ImeHarness ime = harness(); RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app); idle(); ime.layoutOverlay();
        RamblerFloatingVoiceToolbarView orb = RamblerVoiceOrbRuntime.getToolbarViewForTesting(); assertTrue(orb.isShrunk());

        long t = SystemClock.uptimeMillis(); float tx = orb.getWidth() * 0.5f + 20f, ty = orb.getHeight() * 0.5f + 12f;
        RamblerRadialWheelView wheel = holdOpenWheel(orb, tx, ty, t, 240L);
        assertTrue(wheel.getWheelCenterX() > orb.getLeft() + orb.getWidth());
        dispatchTouch(orb, t, t + 260L, MotionEvent.ACTION_MOVE, tx + 1f, ty - 1f);
        assertEquals(-1, wheel.getHoveredIndex()); assertNull(wheel.getHoveredSector());
        dispatchTouch(orb, t, t + 280L, MotionEvent.ACTION_UP, tx + 1f, ty - 1f);
        assertFalse(RamblerVoiceOrbRuntime.isRadialWheelOpen()); assertTrue(RamblerVoiceOrbRuntime.isShrunkOrbMode()); assertEquals("US", langBackend.active.badge);

        t += 500L; holdOpenWheel(orb, tx, ty, t, 240L);
        slideToSector(orb, wheel, wheel.getWheelCenterX() - wheel.getEffectiveOuterRadiusPx() * 0.35f, wheel.getWheelCenterY() - wheel.getEffectiveOuterRadiusPx() * 0.72f, t, tx, ty);
        assertFalse(RamblerVoiceOrbRuntime.isShrunkOrbMode());
    }

    @Test public void explicitLeftGravityRtlSafeRecreatedInputViewHiddenAndEmptyLangWheelSafe() {
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(new FakeLanguageBackend(Collections.emptyList()));
        ImeHarness ime = harness(); RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app); idle(); ime.layoutOverlay();
        RamblerFloatingVoiceToolbarView tb = RamblerVoiceOrbRuntime.getToolbarViewForTesting();
        assertEquals(Gravity.TOP | Gravity.LEFT, grav(tb));

        RectF lr = tb.getButtonBoundsForTesting(RamblerFloatingVoiceToolbarView.BTN_LANGUAGE); long t = SystemClock.uptimeMillis();
        RamblerRadialWheelView wheel = holdOpenWheel(tb, lr.centerX(), lr.centerY(), t, 260L);
        List<RamblerRadialWheelView.Sector> sectors = wheel.getSectorsForTesting();
        assertEquals(1, sectors.size()); assertEquals(RamblerRadialWheelView.TYPE_ADD_LANGUAGES, sectors.get(0).type);
        dispatchTouch(tb, t, t + 280L, MotionEvent.ACTION_UP, lr.centerX(), lr.centerY());
        assertFalse(RamblerVoiceOrbRuntime.isRadialWheelOpen() || tb.isWheelOpenForTesting());

        tapBtn(tb, RamblerFloatingVoiceToolbarView.BTN_SHRINK); idle();
        TextView hint = RamblerVoiceOrbRuntime.getHintPillViewForTesting(); assertNotNull(hint); assertEquals(Gravity.TOP | Gravity.LEFT, grav(hint));

        RamblerVoiceOrbRuntime.onInputViewStarted(ime.service, textEditor(null)); ime.inputArea.removeAllViews();
        View recreated = new View(app); ime.inputArea.addView(recreated, new FrameLayout.LayoutParams(1080, 600));
        assertEquals(View.VISIBLE, recreated.getVisibility()); idle(); assertEquals(View.GONE, recreated.getVisibility());
        RamblerVoiceOrbRuntime.exitFloatingMode(); idle(); assertEquals(View.VISIBLE, recreated.getVisibility());
    }

    @Test public void importingBackupRestoresOptionalSeamlessSettingsAndLeavesOmittedFalse() throws Exception {
        assertFalse(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app) || RamblerEnhancementsSettings.readAutoCollapseOnMic(app) || RamblerEnhancementsSettings.readDirectToVoiceToolbar(app));
        RamblerBackupManager.ImportResult r1 = RamblerBackupManager.importJson(app, "{\"schemaVersion\":1,\"behavior\":{\"stripTrailingPeriod\":true}}");
        assertTrue(r1.message, r1.success);
        assertFalse(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app) || RamblerEnhancementsSettings.readAutoCollapseOnMic(app) || RamblerEnhancementsSettings.readDirectToVoiceToolbar(app));
        assertTrue(RamblerEnhancementsSettings.readStripTrailingPeriod(app));
        RamblerBackupManager.ImportResult r2 = RamblerBackupManager.importJson(app, "{\"schemaVersion\":1,\"behavior\":{\"nativeVoiceToolbarEnabled\":true,\"autoCollapseOnMic\":true,\"directToVoiceToolbar\":true,\"stripTrailingPeriod\":true}}");
        assertTrue(r2.message, r2.success);
        assertTrue(RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(app) && RamblerEnhancementsSettings.readAutoCollapseOnMic(app)
                && RamblerEnhancementsSettings.readDirectToVoiceToolbar(app) && RamblerEnhancementsSettings.readStripTrailingPeriod(app));
    }

    @Test public void keyboardThemeSamplerSyncsLightDarkColoredAmoledAndTransparentFallback() {
        RamblerEnhancementsSettings.writeAmoledDarkKeyboardEnabled(app, true); Context darkOs = uiCtx(Configuration.UI_MODE_NIGHT_YES);
        FrameLayout lightKb = new FrameLayout(darkOs); lightKb.setBackground(new ColorDrawable(0xFFECEFF1));
        TextView lk = new TextView(darkOs); lk.setBackground(new ColorDrawable(0xFFFFFFFF)); lk.setTextColor(0xFF202124); lightKb.addView(lk, new FrameLayout.LayoutParams(90, 120));
        View blueAct = new View(darkOs); GradientDrawable ag = new GradientDrawable(); ag.setColor(0xFF1A73E8); blueAct.setBackground(ag); lightKb.addView(blueAct, new FrameLayout.LayoutParams(120, 120));
        layoutView(lightKb, 1080, 600);
        RamblerKeyboardThemeSampler.KeyboardPalette lp = RamblerKeyboardThemeSampler.sampleFromInputView(darkOs, lightKb);
        assertFalse(lp.dark || lp.amoled); assertEquals(0xFFECEFF1, lp.surface); assertEquals(0xFFFFFFFF, lp.surfaceElevated); assertEquals(0xFF202124, lp.foreground); assertEquals(0xFF1A73E8, lp.accent);
        assertTrue(RamblerKeyboardThemeSampler.contrastRatio(lp.foreground, lp.surface) >= 4.5 && RamblerKeyboardThemeSampler.contrastRatio(lp.onAccent, lp.accent) >= 4.5 && RamblerKeyboardThemeSampler.contrastRatio(lp.badgeFg, lp.badgeBg) >= 4.5);

        RamblerEnhancementsSettings.writeAmoledDarkKeyboardEnabled(app, false); Context lightOs = uiCtx(Configuration.UI_MODE_NIGHT_NO);
        FrameLayout darkKb = new FrameLayout(lightOs); GradientDrawable dg = new GradientDrawable(); dg.setColor(0xFF1E2025);
        LinearLayout darkBody = new LinearLayout(lightOs); darkBody.setBackground(new LayerDrawable(new Drawable[]{new ColorDrawable(0), new InsetDrawable(dg, 0)}));
        TextView dk = new TextView(lightOs); dk.setBackground(new ColorDrawable(0xFF32353D)); dk.setTextColor(0xFFE8EAED); darkBody.addView(dk, new LinearLayout.LayoutParams(90, 120));
        darkKb.addView(darkBody, new FrameLayout.LayoutParams(1080, 560)); layoutView(darkKb, 1080, 600);
        RamblerKeyboardThemeSampler.KeyboardPalette dp = RamblerKeyboardThemeSampler.sampleFromInputView(lightOs, darkKb);
        assertTrue(dp.dark && !dp.amoled); assertEquals(0xFF1E2025, dp.surface); assertEquals(0xFF32353D, dp.surfaceElevated); assertEquals(0xFFE8EAED, dp.foreground);

        RamblerEnhancementsSettings.writeAmoledDarkKeyboardEnabled(app, true); RamblerKeyboardThemeSampler.KeyboardPalette ap = RamblerKeyboardThemeSampler.sampleFromInputView(lightOs, darkKb);
        assertTrue(ap.dark && ap.amoled && RamblerKeyboardThemeSampler.contrastRatio(ap.foreground, ap.surface) >= 4.5); assertEquals(Color.BLACK, ap.surface);
        RamblerEnhancementsSettings.writeAmoledDarkKeyboardEnabled(app, false);

        FrameLayout colKb = new FrameLayout(lightOs); colKb.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xFF0D3B49, 0xFF0A2E39}));
        TextView lcKey = new TextView(lightOs); lcKey.setBackground(new ColorDrawable(0xFF165566)); lcKey.setTextColor(0xFF103F4E); colKb.addView(lcKey, new FrameLayout.LayoutParams(90, 120));
        View yAct = new View(lightOs); yAct.setBackground(new ColorDrawable(0xFFFFEB3B)); colKb.addView(yAct, new FrameLayout.LayoutParams(110, 120)); layoutView(colKb, 1080, 600);
        RamblerKeyboardThemeSampler.KeyboardPalette cp = RamblerKeyboardThemeSampler.sampleFromInputView(lightOs, colKb);
        assertTrue(cp.dark); assertEquals(0xFF0D3B49, cp.surface); assertEquals(0xFFFFEB3B, cp.accent);
        assertTrue(RamblerKeyboardThemeSampler.contrastRatio(cp.foreground, cp.surface) >= 4.5 && RamblerKeyboardThemeSampler.contrastRatio(cp.onAccent, cp.accent) >= 4.5 && RamblerKeyboardThemeSampler.isDarkColor(cp.onAccent));

        FrameLayout frostKb = new FrameLayout(lightOs); frostKb.setBackground(new ColorDrawable(0x28000000)); layoutView(frostKb, 1080, 600);
        assertFalse(RamblerKeyboardThemeSampler.sampleFromInputView(lightOs, frostKb).dark); assertTrue(RamblerKeyboardThemeSampler.sampleFromInputView(darkOs, frostKb).dark);

        ImeHarness ime = harness(); ime.primaryInputView.setBackground(new ColorDrawable(0xFF0D3B49)); RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app); idle();
        RamblerKeyboardThemeSampler.KeyboardPalette live = RamblerVoiceOrbRuntime.getActiveKeyboardPaletteForTesting();
        assertNotNull(live); assertEquals(0xFF0D3B49, live.surface);
        assertEquals(live, RamblerVoiceOrbRuntime.getToolbarViewForTesting().getKeyboardPaletteForTesting());
        assertEquals(live, RamblerVoiceOrbRuntime.getRadialWheelViewForTesting().getKeyboardPaletteForTesting());
    }

    @Test public void orbContextualBackspaceChipAutoAlwaysOffModesTapHoldAndTouchableRegionUnion() {
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(new FakeLanguageBackend(sampleLanguages(3)));
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(app, true); RamblerEnhancementsSettings.writeFloatingOrbPosition(app, 0.96f, 0.50f);
        assertEquals(RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO, RamblerEnhancementsSettings.readOrbBackspaceChipMode(app));
        RamblerEnhancementsSettings.writeOrbBackspaceChipMode(app, RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO);
        ImeHarness ime = harness(); RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app); idle(); ime.layoutOverlay();
        RamblerFloatingVoiceToolbarView orb = RamblerVoiceOrbRuntime.getToolbarViewForTesting();
        View chip = RamblerVoiceOrbRuntime.getBackspaceChipViewForTesting(), sendChip = RamblerVoiceOrbRuntime.getSendChipViewForTesting();
        assertEquals(View.GONE, chip.getVisibility());

        ime.ic.beforeBuf.append("hello world"); RamblerVoiceOrbRuntime.onDictationCommitted(); idle(); ime.layoutOverlay();
        assertEquals(View.VISIBLE, chip.getVisibility()); assertEquals(View.VISIBLE, sendChip.getVisibility());
        assertTrue(leftM(chip) + chip.getWidth() <= leftM(orb) + 4);

        List<Rect> rects = insetsRects(ime); assertEquals(3, rects.size());
        assertTrue(anyContains(rects, orb.getLeft() + orb.getWidth() / 2, orb.getTop() + orb.getHeight() / 2));
        assertTrue(anyContains(rects, chip.getLeft() + chip.getWidth() / 2, chip.getTop() + chip.getHeight() / 2));
        assertTrue(anyContains(rects, sendChip.getLeft() + sendChip.getWidth() / 2, sendChip.getTop() + sendChip.getHeight() / 2));
        assertFalse(anyContains(rects, 40, 40)); drawBitmap(chip);

        idle(5000L); assertEquals(View.VISIBLE, chip.getVisibility()); tapCenter(chip); assertEquals(1, ime.ic.deleteCount);
        idle(5000L); assertEquals(View.VISIBLE, chip.getVisibility());
        int beforeHold = ime.ic.deleteCount; long t = SystemClock.uptimeMillis();
        dispatchTouch(chip, t, t, MotionEvent.ACTION_DOWN, chip.getWidth() * 0.5f, chip.getHeight() * 0.5f); idle(560L);
        dispatchTouch(chip, t, t + 570L, MotionEvent.ACTION_UP, chip.getWidth() * 0.5f, chip.getHeight() * 0.5f);
        assertTrue(ime.ic.deleteCount - beforeHold >= 3);
        idle(7200L); assertEquals(View.GONE, chip.getVisibility());
        List<Rect> afterHide = insetsRects(ime); assertEquals(1, afterHide.size());
        assertFalse(anyContains(afterHide, chip.getLeft() + chip.getWidth() / 2, chip.getTop() + chip.getHeight() / 2));

        RamblerVoiceOrbRuntime.exitFloatingMode(); idle();
        RamblerEnhancementsSettings.writeOrbBackspaceChipMode(app, RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_ALWAYS);
        RamblerEnhancementsSettings.writeFloatingOrbPosition(app, 0.04f, 0.50f); RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app); idle(); ime.layoutOverlay();
        orb = RamblerVoiceOrbRuntime.getToolbarViewForTesting(); chip = RamblerVoiceOrbRuntime.getBackspaceChipViewForTesting(); sendChip = RamblerVoiceOrbRuntime.getSendChipViewForTesting();
        assertEquals(View.VISIBLE, chip.getVisibility()); assertEquals(View.VISIBLE, sendChip.getVisibility());
        int orbLeft = leftM(orb), sendLeft = leftM(sendChip);
        assertTrue(leftM(chip) < sendLeft && sendLeft >= orbLeft + orb.getWidth() - 4);

        RamblerVoiceOrbRuntime.exitFloatingMode(); idle();
        RamblerEnhancementsSettings.writeOrbBackspaceChipMode(app, RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_OFF);
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app); idle(); RamblerVoiceOrbRuntime.onDictationCommitted(); idle();
        assertEquals(View.GONE, RamblerVoiceOrbRuntime.getBackspaceChipViewForTesting().getVisibility());
    }

    @Test public void radialWheelQuickActionsLayoutFull360CoverageAndRuntimeUndoSendExecution() {
        float dz = 40f, probe = 120f;
        for (int n = 0; n <= 6; n++) {
            List<RamblerVoiceOrbLanguageBridge.LanguageOption> langs = sampleLanguages(n);
            List<RamblerRadialWheelView.Sector> std = RamblerRadialWheelView.buildSectors(RamblerRadialWheelView.MODE_ORB_WHEEL, langs, false);
            assertEquals(n + 3, std.size());
            for (RamblerRadialWheelView.Sector s : std) { assertNotEquals(RamblerRadialWheelView.ACTION_UNDO_LAST, s.type); assertNotEquals(RamblerRadialWheelView.ACTION_SEND_ENTER, s.type); }
            List<RamblerRadialWheelView.Sector> qa = RamblerRadialWheelView.buildSectors(RamblerRadialWheelView.MODE_ORB_WHEEL, langs, true);
            assertEquals(n + 5, qa.size()); assertEquals(-1, RamblerRadialWheelView.computeSectorIndex(0f, 0f, dz, qa));
            assertEquals(RamblerRadialWheelView.ACTION_EXPAND_TOOLBAR, qa.get(RamblerRadialWheelView.computeSectorIndex(-probe * 0.42f, -probe * 0.91f, dz, qa)).type);
            assertEquals(RamblerRadialWheelView.ACTION_OPEN_SETTINGS, qa.get(RamblerRadialWheelView.computeSectorIndex(probe * 0.42f, -probe * 0.91f, dz, qa)).type);
            assertEquals(RamblerRadialWheelView.ACTION_FULL_KEYBOARD, qa.get(RamblerRadialWheelView.computeSectorIndex(0f, probe, dz, qa)).type);
            int undoCnt = 0, sendCnt = 0, langHits = 0; float sweep = 0f;
            for (int i = 0; i < qa.size(); i++) {
                RamblerRadialWheelView.Sector s = qa.get(i); sweep += s.sweepDeg; double rad = Math.toRadians(s.midDeg);
                assertEquals(i, RamblerRadialWheelView.computeSectorIndex((float) Math.cos(rad) * probe, (float) Math.sin(rad) * probe, dz, qa));
                if (s.type == RamblerRadialWheelView.ACTION_UNDO_LAST) { undoCnt++; assertTrue(s.midDeg >= 90f && s.midDeg <= 270f); }
                else if (s.type == RamblerRadialWheelView.ACTION_SEND_ENTER) { sendCnt++; assertTrue(s.midDeg <= 90f || s.midDeg >= 270f); }
                else if (s.type == RamblerRadialWheelView.TYPE_LANGUAGE) langHits++;
            }
            assertEquals(1, undoCnt); assertEquals(1, sendCnt); assertEquals(n, langHits); assertEquals(360f, sweep, 0.05f);
            for (int deg = 0; deg < 360; deg++) assertTrue(RamblerRadialWheelView.computeSectorIndex((float) Math.cos(Math.toRadians(deg + 0.37)) * probe, (float) Math.sin(Math.toRadians(deg + 0.37)) * probe, dz, qa) >= 0);
        }
        RamblerRadialWheelView wv = new RamblerRadialWheelView(app); wv.layout(0, 0, 1080, 2400);
        assertTrue(wv.open(RamblerRadialWheelView.MODE_ORB_WHEEL, 540f, 1200f, 540f, 1200f, sampleLanguages(3), "\u09ac\u09be\u0982\u09b2\u09be", true));
        assertEquals(8, wv.getSectorsForTesting().size()); drawBitmap(wv);

        RamblerVoiceOrbLanguageBridge.setBackendForTesting(new FakeLanguageBackend(sampleLanguages(3)));
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(app, true); RamblerEnhancementsSettings.writeRadialWheelQuickActionsEnabled(app, true);
        ImeHarness ime = harness(); ime.editorInfo.imeOptions = EditorInfo.IME_ACTION_SEND; ime.ic.beforeBuf.append("Hello world");
        RamblerVoiceCommandRuntime.recordDictationCommit(ime.editorInfo, "Hello world");
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app); idle(); ime.layoutOverlay();
        RamblerFloatingVoiceToolbarView orb = RamblerVoiceOrbRuntime.getToolbarViewForTesting();
        RamblerRadialWheelView rw = RamblerVoiceOrbRuntime.getRadialWheelViewForTesting();
        float cx = orb.getWidth() * 0.5f, cy = orb.getHeight() * 0.5f; long t = SystemClock.uptimeMillis();
        holdOpenWheel(orb, cx, cy, t, 240L);
        RamblerRadialWheelView.Sector undoSec = findSector(rw.getSectorsForTesting(), RamblerRadialWheelView.ACTION_UNDO_LAST); assertNotNull(undoSec);
        slideToSector(orb, rw, undoSec, t, cx, cy); idle();
        assertEquals("", ime.ic.getText()); assertEquals("\u21a9 Undid", RamblerVoiceOrbRuntime.getFeedbackPillViewForTesting().getText().toString());

        t += 500L; holdOpenWheel(orb, cx, cy, t, 240L);
        RamblerRadialWheelView.Sector sendSec = findSector(rw.getSectorsForTesting(), RamblerRadialWheelView.ACTION_SEND_ENTER); assertNotNull(sendSec); assertEquals("Enter", sendSec.shortLabel);
        slideToSector(orb, rw, sendSec, t, cx, cy); idle();
        assertEquals(EditorInfo.IME_ACTION_SEND, ime.ic.lastEditorAction); assertEquals("\u21b5 Enter", RamblerVoiceOrbRuntime.getFeedbackPillViewForTesting().getText().toString());
    }

    @Test public void commandFeedbackPillAndVoiceCommandControlBridgesWorkEndToEnd() {
        FakeLanguageBackend langBackend = new FakeLanguageBackend(sampleLanguages(3)); RamblerVoiceOrbLanguageBridge.setBackendForTesting(langBackend);
        ImeHarness ime = harness(); RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app); idle(); ime.layoutOverlay();
        assertTrue(RamblerVoiceOrbRuntime.switchLanguageByQuery(app, "bn")); idle();
        assertEquals("\u09ac\u09be\u0982\u09b2\u09be", langBackend.active.badge); assertEquals("\u09ac\u09be\u0982\u09b2\u09be", RamblerVoiceOrbRuntime.getToolbarViewForTesting().getActiveLanguageBadge());
        assertTrue(RamblerVoiceOrbRuntime.switchLanguageByQuery(app, "mixed")); idle(); assertEquals("abc\u2192\u09ac\u09be\u0982", langBackend.active.badge);
        assertTrue(RamblerVoiceOrbRuntime.switchLanguageByQuery(app, "english")); idle(); assertEquals("US", langBackend.active.badge);

        assertFalse(RamblerVoiceOrbRuntime.isShrunkOrbMode()); RamblerVoiceOrbRuntime.shrinkToOrb(); idle(); assertTrue(RamblerVoiceOrbRuntime.isShrunkOrbMode());
        RamblerVoiceOrbRuntime.expandFromOrb(); idle(); assertFalse(RamblerVoiceOrbRuntime.isShrunkOrbMode());

        AtomicInteger undoCalls = new AtomicInteger(0); RamblerVoiceOrbRuntime.showCommandFeedbackPill("Cleared text", undoCalls::incrementAndGet);
        idle(); ime.layoutOverlay(); TextView pill = RamblerVoiceOrbRuntime.getFeedbackPillViewForTesting(); assertNotNull(pill);
        assertTrue(pill.getText().toString().contains("Cleared text") && pill.getText().toString().contains("Undo"));
        assertTrue(anyContains(insetsRects(ime), pill.getLeft() + pill.getWidth() / 2, pill.getTop() + pill.getHeight() / 2));
        pill.performClick(); pill.performClick(); assertEquals(1, undoCalls.get()); assertNull(RamblerVoiceOrbRuntime.getFeedbackPillViewForTesting());
        RamblerVoiceOrbRuntime.showCommandFeedbackPill("New line", null); idle(); assertNotNull(RamblerVoiceOrbRuntime.getFeedbackPillViewForTesting());
        idle(2800L); assertNull(RamblerVoiceOrbRuntime.getFeedbackPillViewForTesting());
    }

    @Test public void borderWaveformPreviewViewDrawsListeningProcessingAndCommitSweepCleanly() {
        RamblerBorderWaveformPreviewView prev = new RamblerBorderWaveformPreviewView(app); layoutView(prev, 720, 184);
        Canvas canvas = new Canvas(Bitmap.createBitmap(720, 184, Bitmap.Config.ARGB_8888));
        for (String st : new String[]{
                RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE, RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE, RamblerWaveformSettings.LISTENING_LIQUID_RIBBON,
                RamblerWaveformSettings.LISTENING_SPECTRUM_BARS, RamblerWaveformSettings.LISTENING_AURORA_WAVE, RamblerWaveformSettings.LISTENING_VOICE_FILAMENT,
                RamblerWaveformSettings.LISTENING_PARTICLE_STREAM, RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR, RamblerWaveformSettings.LISTENING_CLAUDE_SPARK,
                RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT, RamblerWaveformSettings.LISTENING_STOCK, RamblerWaveformSettings.LISTENING_STOCK_GRADIENT}) {
            prev.setPreviewState(RamblerWaveformSettings.defaultSnapshot().withListeningStyle(st), RamblerBorderWaveformRenderer.STAGE_LISTENING);
            assertEquals(RamblerBorderWaveformRenderer.STAGE_LISTENING, prev.getPreviewStageForTesting()); prev.draw(canvas); prev.draw(canvas);
        }
        for (String st : new String[]{
                RamblerWaveformSettings.PROCESSING_FLOW, RamblerWaveformSettings.PROCESSING_PULSE, RamblerWaveformSettings.PROCESSING_SWEEP,
                RamblerWaveformSettings.PROCESSING_COMET_ORBIT, RamblerWaveformSettings.PROCESSING_THINKING_WAVE, RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE,
                RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER, RamblerWaveformSettings.PROCESSING_PERPLEXITY_SONAR, RamblerWaveformSettings.PROCESSING_CLAUDE_SPARK,
                RamblerWaveformSettings.PROCESSING_GEMINI_STARLIGHT}) {
            prev.setPreviewState(RamblerWaveformSettings.defaultSnapshot().withProcessingStyle(st), RamblerBorderWaveformRenderer.STAGE_PROCESSING);
            assertEquals(RamblerBorderWaveformRenderer.STAGE_PROCESSING, prev.getPreviewStageForTesting()); prev.draw(canvas);
        }
        prev.triggerCommitSweep(); prev.draw(canvas); prev.draw(canvas);
        RamblerEnhancementsSettings.writeAmoledDarkKeyboardEnabled(app, true); layoutView(prev, 440, 160); drawBitmap(prev);
        RamblerWaveformSettings.writeOrbBorderFollowsWaveform(app, false); RamblerWaveformSettings.writeOrbListeningStyle(app, RamblerWaveformSettings.LISTENING_AURORA_WAVE);
        assertEquals(RamblerWaveformSettings.LISTENING_AURORA_WAVE, RamblerWaveformSettings.orbBorderSnapshot(app).getListeningStyle());
        RamblerFloatingVoiceToolbarView orb = new RamblerFloatingVoiceToolbarView(app); orb.setMode(true, true); layoutAtMost(orb, 200, 200);
        orb.setVoiceStage(RamblerBorderWaveformRenderer.STAGE_LISTENING); orb.setSpeechLevel(65); drawBitmap(orb);
    }

    @Test public void languageSwitchFromOrbSuppressesGboardKeyboardPopupWithZeroFlashAndRestoresOnExit() {
        ImeHarness ime = harness();
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(new FakeLanguageBackend(sampleLanguages(3)) {
            @Override public boolean switchTo(Context ctx, RamblerVoiceOrbLanguageBridge.LanguageOption opt) {
                boolean ok = super.switchTo(ctx, opt);
                if (ok) { ime.primaryInputView.setVisibility(View.VISIBLE); new Handler(Looper.getMainLooper()).postDelayed(() -> ime.primaryInputView.setVisibility(View.VISIBLE), 40L); }
                return ok;
            }
        });
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(app, true); RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app); idle(); ime.layoutOverlay();
        assertEquals(View.GONE, ime.primaryInputView.getVisibility());
        assertTrue(RamblerVoiceOrbRuntime.switchLanguageByQuery(app, "mixed")); idle(); assertEquals(View.GONE, ime.primaryInputView.getVisibility());
        idle(45L); assertFalse(RamblerVoiceOrbRuntime.triggerInputViewPreDrawGuardForTesting());
        assertEquals(View.GONE, ime.primaryInputView.getVisibility()); assertTrue(RamblerVoiceOrbRuntime.triggerInputViewPreDrawGuardForTesting());
        idle(220L); assertEquals(View.GONE, ime.primaryInputView.getVisibility());
        TextView pill = RamblerVoiceOrbRuntime.getFeedbackPillViewForTesting(); assertNotNull(pill); assertEquals("MIX \u00b7 Bangla + English", pill.getText().toString());
        View swapped = new View(app); ime.inputArea.addView(swapped); assertEquals(View.VISIBLE, swapped.getVisibility());
        assertFalse(RamblerVoiceOrbRuntime.triggerInputViewPreDrawGuardForTesting()); assertEquals(View.GONE, swapped.getVisibility());
        RamblerVoiceOrbRuntime.exitFloatingMode(); idle();
        assertEquals(View.VISIBLE, ime.primaryInputView.getVisibility()); assertEquals(View.VISIBLE, swapped.getVisibility()); assertTrue(RamblerVoiceOrbRuntime.triggerInputViewPreDrawGuardForTesting());
    }

    @Test public void smallOrbMixedBadgeDisplaysMixNeverAbcAndDrawsCleanlyAcrossModes() {
        assertEquals("MIX", RamblerFloatingVoiceToolbarView.compactOrbBadge("abc\u2192\u09ac\u09be\u0982"));
        assertEquals("MIX", RamblerFloatingVoiceToolbarView.compactOrbBadge("Mixed"));
        assertEquals("\u09ac\u09be\u0982\u09b2\u09be", RamblerFloatingVoiceToolbarView.compactOrbBadge("\u09ac\u09be\u0982\u09b2\u09be"));
        assertEquals("EN", RamblerFloatingVoiceToolbarView.compactOrbBadge("EN")); assertEquals("EN", RamblerFloatingVoiceToolbarView.compactOrbBadge(""));
        assertTrue(RamblerFloatingVoiceToolbarView.isMixedBadge("abc\u2192\u09ac\u09be\u0982"));
        assertFalse(RamblerFloatingVoiceToolbarView.isPureBanglaBadge("abc\u2192\u09ac\u09be\u0982")); assertTrue(RamblerFloatingVoiceToolbarView.isPureBanglaBadge("\u09ac\u09be\u0982\u09b2\u09be"));
        List<RamblerVoiceOrbLanguageBridge.LanguageOption> sample = sampleLanguages(3);
        assertEquals("EN \u00b7 English", RamblerVoiceOrbRuntime.formatLanguageSwitchLabel(sample.get(0)));
        assertEquals("\u09ac\u09be\u0982\u09b2\u09be \u00b7 Pure Bangla", RamblerVoiceOrbRuntime.formatLanguageSwitchLabel(sample.get(1)));
        assertEquals("MIX \u00b7 Bangla + English", RamblerVoiceOrbRuntime.formatLanguageSwitchLabel(sample.get(2)));
        RamblerFloatingVoiceToolbarView orb = new RamblerFloatingVoiceToolbarView(app); orb.setMode(true, true); layoutAtMost(orb, 200, 200);
        for (String b : new String[]{"EN", "\u09ac\u09be\u0982\u09b2\u09be", "abc\u2192\u09ac\u09be\u0982"}) { orb.setActiveLanguageBadge(b); drawBitmap(orb); }
    }

    @Test public void orbMode20QuickSendChipIdleAutoDimEdgeSnapAndBackupRoundTrip() throws Exception {
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(new FakeLanguageBackend(sampleLanguages(3)));
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(app, true); RamblerEnhancementsSettings.writeOrbEdgeSnapEnabled(app, true);
        RamblerEnhancementsSettings.writeOrbIdleDimEnabled(app, true); RamblerEnhancementsSettings.writeOrbSendChipEnabled(app, true);
        RamblerEnhancementsSettings.writeOrbSideDockEnabled(app, true); RamblerEnhancementsSettings.writeOrbBackspaceChipMode(app, RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO);
        ImeHarness ime = harness(); ime.editorInfo.imeOptions = EditorInfo.IME_ACTION_SEND;
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app); idle(); ime.layoutOverlay();
        RamblerFloatingVoiceToolbarView orb = RamblerVoiceOrbRuntime.getToolbarViewForTesting(); View sendChip = RamblerVoiceOrbRuntime.getSendChipViewForTesting();
        assertEquals(1.0f, orb.getAlpha(), 0.02f); idle(RamblerVoiceOrbRuntime.IDLE_DIM_DELAY_MS + 500L);
        assertTrue(orb.getAlpha() <= RamblerVoiceOrbRuntime.IDLE_DIM_ALPHA + 0.05f);
        RamblerVoiceOrbRuntime.onDictationCommitted(); idle(); ime.layoutOverlay();
        assertEquals(1.0f, orb.getAlpha(), 0.02f); assertEquals(View.VISIBLE, sendChip.getVisibility()); drawBitmap(sendChip);
        tapCenter(sendChip); idle(); assertEquals(EditorInfo.IME_ACTION_SEND, ime.ic.lastEditorAction); assertEquals(View.GONE, sendChip.getVisibility());
        float cx = orb.getWidth() * 0.5f, cy = orb.getHeight() * 0.5f, dx = Math.max(200f, 650f - (leftM(orb) + cx));
        drag(orb, cx, cy, cx + dx, cy, 80L); idle(); assertTrue(leftM(orb) + orb.getWidth() >= 1040);

        String json = RamblerBackupManager.exportJson(app);
        RamblerEnhancementsSettings.writeOrbSendChipEnabled(app, false); RamblerEnhancementsSettings.writeOrbIdleDimEnabled(app, false);
        RamblerEnhancementsSettings.writeOrbEdgeSnapEnabled(app, false); RamblerEnhancementsSettings.writeOrbSideDockEnabled(app, false);
        assertTrue(RamblerBackupManager.importJson(app, json).success);
        assertTrue(RamblerEnhancementsSettings.readOrbSendChipEnabled(app) && RamblerEnhancementsSettings.readOrbIdleDimEnabled(app)
                && RamblerEnhancementsSettings.readOrbEdgeSnapEnabled(app) && RamblerEnhancementsSettings.readOrbSideDockEnabled(app));
    }

    @Test public void orbMode25SplitWingsAndSwipeToEdgeSideDockHandleLifecycle() {
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(new FakeLanguageBackend(sampleLanguages(3)));
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(app, true); RamblerEnhancementsSettings.writeFloatingOrbPosition(app, 0.50f, 0.50f);
        RamblerEnhancementsSettings.writeOrbSideDockEnabled(app, true); RamblerEnhancementsSettings.writeOrbIdleDimEnabled(app, true);
        ImeHarness ime = harness(); ime.editorInfo.imeOptions = EditorInfo.IME_ACTION_SEND; ime.ic.beforeBuf.append("hello world");
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app); idle(); ime.layoutOverlay();
        RamblerFloatingVoiceToolbarView orb = RamblerVoiceOrbRuntime.getToolbarViewForTesting();
        View bs = RamblerVoiceOrbRuntime.getBackspaceChipViewForTesting(), send = RamblerVoiceOrbRuntime.getSendChipViewForTesting(), handle = RamblerVoiceOrbRuntime.getEdgeHandleViewForTesting();
        FrameLayout overlay = RamblerVoiceOrbRuntime.getOverlayContainerForTesting();
        assertTrue(overlay.indexOfChild(bs) < overlay.indexOfChild(orb) && overlay.indexOfChild(send) < overlay.indexOfChild(orb));
        assertEquals(View.VISIBLE, bs.getVisibility()); assertEquals(View.VISIBLE, send.getVisibility()); assertEquals(View.GONE, handle.getVisibility());
        assertTrue(leftM(bs) + bs.getWidth() <= leftM(orb) + 2 && leftM(send) >= leftM(orb) + orb.getWidth() - 2);
        assertTrue(Math.abs((topM(bs) + bs.getHeight() / 2) - (topM(send) + send.getHeight() / 2)) <= 4);

        idle(RamblerVoiceOrbRuntime.IDLE_DIM_DELAY_MS + 500L);
        assertTrue(orb.getAlpha() <= RamblerVoiceOrbRuntime.IDLE_DIM_ALPHA + 0.05f);
        assertTrue(bs.getAlpha() <= RamblerVoiceOrbRuntime.WING_IDLE_DIM_ALPHA + 0.05f); assertTrue(send.getAlpha() <= RamblerVoiceOrbRuntime.WING_IDLE_DIM_ALPHA + 0.05f);
        tapCenter(bs); idle(); assertEquals(1, ime.ic.deleteCount); assertEquals(1.0f, orb.getAlpha(), 0.02f); assertEquals(1.0f, bs.getAlpha(), 0.02f);

        float cx = orb.getWidth() * 0.5f, cy = orb.getHeight() * 0.5f;
        drag(orb, cx, cy, cx + 650f, cy, 120L); idle(); ime.layoutOverlay();
        assertTrue(RamblerVoiceOrbRuntime.isEdgeDocked()); assertEquals(RamblerVoiceOrbRuntime.EDGE_DOCK_RIGHT, RamblerVoiceOrbRuntime.getEdgeDockedSide());
        assertEquals(View.GONE, orb.getVisibility()); assertEquals(View.GONE, bs.getVisibility());
        assertEquals(View.GONE, send.getVisibility()); assertEquals(View.VISIBLE, handle.getVisibility()); drawBitmap(handle);
        List<Rect> dockedRects = insetsRects(ime); assertEquals(1, dockedRects.size()); assertFalse(anyContains(dockedRects, 540, 1200));

        int topBefore = topM(handle); float hcx = handle.getWidth() * 0.5f, hcy = handle.getHeight() * 0.5f;
        drag(handle, hcx, hcy, hcx, hcy - 220f, 150L); idle(); ime.layoutOverlay();
        assertTrue(topM(handle) < topBefore - 100); assertTrue(RamblerVoiceOrbRuntime.isEdgeDocked());
        drag(handle, hcx, hcy, hcx - 90f, hcy, 80L); idle(); ime.layoutOverlay();
        assertFalse(RamblerVoiceOrbRuntime.isEdgeDocked()); assertEquals(View.GONE, handle.getVisibility());
        assertEquals(View.VISIBLE, orb.getVisibility()); assertEquals(View.VISIBLE, bs.getVisibility()); assertEquals(View.VISIBLE, send.getVisibility());

        RamblerVoiceOrbRuntime.expandFromOrb(); idle(); ime.layoutOverlay(); assertFalse(RamblerVoiceOrbRuntime.isShrunkOrbMode());
        float tcx = orb.getWidth() * 0.5f, tcy = orb.getHeight() * 0.5f;
        drag(orb, tcx, tcy, tcx - 700f, tcy, 120L); idle(); ime.layoutOverlay();
        assertTrue(RamblerVoiceOrbRuntime.isEdgeDocked()); assertEquals(RamblerVoiceOrbRuntime.EDGE_DOCK_LEFT, RamblerVoiceOrbRuntime.getEdgeDockedSide());
        assertEquals(View.VISIBLE, handle.getVisibility()); assertEquals(View.GONE, orb.getVisibility());

        tapCenter(handle); idle(); ime.layoutOverlay();
        assertFalse(RamblerVoiceOrbRuntime.isEdgeDocked() || RamblerVoiceOrbRuntime.isShrunkOrbMode()); assertEquals(View.VISIBLE, orb.getVisibility());
        RamblerVoiceOrbRuntime.dockToEdge(RamblerVoiceOrbRuntime.EDGE_DOCK_RIGHT); idle(); assertTrue(RamblerVoiceOrbRuntime.isEdgeDocked());
        RamblerVoiceOrbRuntime.onVoiceSessionStart(); idle(); assertFalse(RamblerVoiceOrbRuntime.isEdgeDocked()); assertEquals(View.VISIBLE, orb.getVisibility());
    }

    @Test public void orbMode26SmartDynamicSplitWingsLifecycleAndAsymmetricStates() {
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(new FakeLanguageBackend(sampleLanguages(3)));
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(app, true); RamblerEnhancementsSettings.writeFloatingOrbPosition(app, 0.50f, 0.50f);
        RamblerEnhancementsSettings.writeOrbSendChipEnabled(app, true); RamblerEnhancementsSettings.writeOrbIdleDimEnabled(app, true);
        assertEquals(RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO, RamblerEnhancementsSettings.readOrbBackspaceChipMode(app));
        RamblerEnhancementsSettings.writeOrbBackspaceChipMode(app, RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_SMART);
        ImeHarness ime = harness(); ime.editorInfo.imeOptions = EditorInfo.IME_ACTION_SEND;
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app); idle(); ime.layoutOverlay();
        RamblerFloatingVoiceToolbarView orb = RamblerVoiceOrbRuntime.getToolbarViewForTesting();
        View bs = RamblerVoiceOrbRuntime.getBackspaceChipViewForTesting(), send = RamblerVoiceOrbRuntime.getSendChipViewForTesting();
        assertEquals(View.GONE, bs.getVisibility()); assertEquals(View.GONE, send.getVisibility()); assertEquals(1, insetsRects(ime).size());

        ime.ic.beforeBuf.append("hi"); RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 2, 2); idle(); ime.layoutOverlay();
        assertEquals(View.VISIBLE, bs.getVisibility()); assertEquals(View.VISIBLE, send.getVisibility()); assertEquals(3, insetsRects(ime).size());
        ime.ic.setText(""); ime.ic.afterBuf.append("hi"); RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 0, 0); idle(); ime.layoutOverlay();
        assertEquals(View.GONE, bs.getVisibility()); assertEquals(View.VISIBLE, send.getVisibility());
        assertTrue(leftM(send) >= leftM(orb) + orb.getWidth() - 2); assertEquals(2, insetsRects(ime).size());

        ime.ic.selected = "hi"; RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 0, 2); idle();
        assertEquals(View.VISIBLE, bs.getVisibility()); assertEquals(View.VISIBLE, send.getVisibility());
        ime.ic.selected = ""; ime.ic.afterBuf.setLength(0); ime.ic.setText("hi"); RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 2, 2); idle();
        RamblerVoiceOrbRuntime.onVoiceSessionStart(); idle(); assertEquals(View.GONE, bs.getVisibility()); assertEquals(View.GONE, send.getVisibility());
        RamblerVoiceOrbRuntime.onVoiceProcessing(); idle(); assertEquals(View.GONE, bs.getVisibility()); assertEquals(View.GONE, send.getVisibility());
        RamblerVoiceOrbRuntime.onVoiceStop(); idle(); assertEquals(View.VISIBLE, bs.getVisibility()); assertEquals(View.VISIBLE, send.getVisibility());
        ime.ic.setText(""); tapCenter(send); idle(120L); assertEquals(EditorInfo.IME_ACTION_SEND, ime.ic.lastEditorAction);
        assertEquals(View.GONE, bs.getVisibility()); assertEquals(View.GONE, send.getVisibility());

        ime.ic.setText("a"); RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 1, 1); idle(); assertEquals(View.VISIBLE, bs.getVisibility());
        long t = SystemClock.uptimeMillis(); dispatchTouch(bs, t, t, MotionEvent.ACTION_DOWN, bs.getWidth() * 0.5f, bs.getHeight() * 0.5f);
        RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 0, 0); idle(); assertEquals(View.VISIBLE, bs.getVisibility());
        dispatchTouch(bs, t, t + 40L, MotionEvent.ACTION_UP, bs.getWidth() * 0.5f, bs.getHeight() * 0.5f); idle(120L);
        assertEquals(View.GONE, bs.getVisibility()); assertEquals(View.GONE, send.getVisibility());

        ime.ic.returnNullText = true; RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, -1, -1); idle();
        assertEquals(View.VISIBLE, bs.getVisibility()); assertEquals(View.VISIBLE, send.getVisibility()); ime.ic.returnNullText = false;

        RamblerEnhancementsSettings.writeOrbBackspaceChipMode(app, RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO);
        ime.ic.setText("draft"); RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 5, 5); idle(); assertEquals(View.VISIBLE, bs.getVisibility());
        idle(7200L); assertEquals(View.GONE, bs.getVisibility());
        float cx = orb.getWidth() * 0.5f, cy = orb.getHeight() * 0.5f; drag(orb, cx, cy, cx + 60f, cy, 80L); idle(); assertEquals(View.VISIBLE, bs.getVisibility());
        ime.ic.setText(""); RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 0, 0); idle(); assertEquals(View.GONE, bs.getVisibility());
        ime.ic.afterBuf.append("hi"); RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 0, 0); idle();
        assertEquals(View.GONE, bs.getVisibility()); assertEquals(View.VISIBLE, send.getVisibility()); ime.ic.afterBuf.setLength(0);

        RamblerEnhancementsSettings.writeOrbBackspaceChipMode(app, RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_SMART);
        ime.ic.setText("abc"); RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 3, 3); idle(); assertEquals(View.VISIBLE, bs.getVisibility());
        t = SystemClock.uptimeMillis(); dispatchTouch(bs, t, t, MotionEvent.ACTION_DOWN, bs.getWidth() * 0.5f, bs.getHeight() * 0.5f);
        RamblerVoiceOrbRuntime.onVoiceSessionStart(); idle(); assertEquals(View.GONE, bs.getVisibility());
        RamblerVoiceOrbRuntime.onVoiceStop(); idle(); assertEquals(View.VISIBLE, bs.getVisibility());
        ime.ic.setText(""); RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 0, 0); idle(); assertEquals(View.GONE, bs.getVisibility());
    }

    @Test public void orbMode26AttachedWindowAnimatedBloomResistsRapidSelectionAndPreservesRestingHitbox() {
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(new FakeLanguageBackend(sampleLanguages(3)));
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(app, true); RamblerEnhancementsSettings.writeFloatingOrbPosition(app, 0.50f, 0.50f);
        RamblerEnhancementsSettings.writeOrbSendChipEnabled(app, true);
        Activity host = Robolectric.buildActivity(Activity.class).setup().get();
        ImeHarness ime = createImeHarness(app, 1080, 2400, host); ime.editorInfo.imeOptions = EditorInfo.IME_ACTION_SEND; idle();
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(host); idle(); ime.layoutOverlay();
        View bs = RamblerVoiceOrbRuntime.getBackspaceChipViewForTesting(), send = RamblerVoiceOrbRuntime.getSendChipViewForTesting();
        assertTrue(bs.isAttachedToWindow()); assertEquals(View.GONE, bs.getVisibility());

        ime.ic.beforeBuf.append("h"); RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 1, 1); idle();
        assertEquals(View.VISIBLE, bs.getVisibility()); assertEquals(View.VISIBLE, send.getVisibility()); ime.layoutOverlay();
        List<Rect> bloomRects = insetsRects(ime); assertEquals(3, bloomRects.size());
        assertTrue(anyContains(bloomRects, bs.getLeft() + 2, bs.getTop() + bs.getHeight() / 2));
        assertTrue(anyContains(bloomRects, send.getRight() - 2, send.getTop() + send.getHeight() / 2));

        ime.ic.beforeBuf.append("i"); RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 2, 2); idle(250L);
        assertEquals(View.VISIBLE, bs.getVisibility()); assertEquals(View.VISIBLE, send.getVisibility());
        assertEquals(1.0f, bs.getAlpha(), 0.02f); assertEquals(1.0f, send.getAlpha(), 0.02f);
        assertEquals(0f, bs.getTranslationX(), 0.5f); assertEquals(0f, send.getTranslationX(), 0.5f);

        RamblerVoiceOrbRuntime.onInputViewStarted(ime.service, ime.editorInfo); idle(250L);
        assertEquals(View.VISIBLE, bs.getVisibility()); assertEquals(1.0f, bs.getAlpha(), 0.02f); assertEquals(1.0f, send.getAlpha(), 0.02f);
        ime.ic.setText(""); RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 0, 0); idle(); assertEquals(1, insetsRects(ime).size());
        idle(200L); assertEquals(View.GONE, bs.getVisibility()); assertEquals(View.GONE, send.getVisibility());
        assertEquals(0f, bs.getTranslationX(), 0.5f); assertEquals(1.0f, bs.getAlpha(), 0.02f); ime.dialog.dismiss();
    }

    @Test public void orbMode30AutoHideDefaultDimSliderSettingsWheelAddLanguagesAndToolbarReorder() throws Exception {
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(new FakeLanguageBackend(sampleLanguages(3)));
        List<Intent> launched = new ArrayList<>(); RamblerVoiceOrbRuntime.setActivityLaunchHookForTesting((c, in) -> { launched.add(in); return true; });
        try {
            assertEquals(RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO, RamblerEnhancementsSettings.readOrbBackspaceChipMode(app));
            assertEquals(0.72f, RamblerEnhancementsSettings.readOrbIdleDimAlpha(app), 0.001f);
            assertEquals(8, RamblerEnhancementsSettings.parseToolbarButtonOrderIds(RamblerEnhancementsSettings.readFloatingToolbarButtonOrder(app)).length);
            RamblerEnhancementsSettings.writeOrbIdleDimAlpha(app, 0.35f); assertEquals(0.35f, RamblerEnhancementsSettings.readOrbIdleDimAlpha(app), 0.001f);
            RamblerEnhancementsSettings.writeOrbIdleDimAlpha(app, 0.05f); assertEquals(0.20f, RamblerEnhancementsSettings.readOrbIdleDimAlpha(app), 0.001f);
            RamblerEnhancementsSettings.writeOrbIdleDimAlpha(app, 0.38f);

            ImeHarness ime = harness(); ime.ic.beforeBuf.append("draft"); RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app); idle(); ime.layoutOverlay();
            RamblerFloatingVoiceToolbarView tb = RamblerVoiceOrbRuntime.getToolbarViewForTesting();
            assertFalse(tb.isShrunk() || tb.getButtonBoundsForTesting(RamblerFloatingVoiceToolbarView.BTN_SETTINGS).isEmpty());
            tapBtn(tb, RamblerFloatingVoiceToolbarView.BTN_SETTINGS); idle();
            assertEquals(1, launched.size()); assertEquals(RamblerVoiceOrbRuntime.GBOARD_SETTINGS_ACTIVITY, launched.get(0).getComponent().getClassName()); launched.clear();

            RectF lr = tb.getButtonBoundsForTesting(RamblerFloatingVoiceToolbarView.BTN_LANGUAGE); long t = SystemClock.uptimeMillis();
            RamblerRadialWheelView wheel = holdOpenWheel(tb, lr.centerX(), lr.centerY(), t, 240L);
            float addOX = wheel.getWheelCenterX(), addOY = wheel.getWheelCenterY() + wheel.getEffectiveOuterRadiusPx() * 0.75f;
            float addLX = lr.centerX() + (addOX - (tb.getLeft() + lr.centerX())), addLY = lr.centerY() + (addOY - (tb.getTop() + lr.centerY()));
            dispatchTouch(tb, t, t + 260L, MotionEvent.ACTION_MOVE, addLX, addLY); assertEquals(RamblerRadialWheelView.TYPE_ADD_LANGUAGES, wheel.getHoveredSector().type);
            dispatchTouch(tb, t, t + 290L, MotionEvent.ACTION_UP, addLX, addLY); idle();
            assertEquals(1, launched.size()); assertEquals("android.view.inputmethod.action.IME_LANGUAGE_SETTINGS", launched.get(0).getAction());
            assertEquals("com.google.android.apps.inputmethod.latin.preference.SettingsActivity", launched.get(0).getComponent().getClassName()); launched.clear();

            int[] initOrder = tb.getButtonOrder(); assertEquals(RamblerFloatingVoiceToolbarView.BTN_MIC, initOrder[0]); assertEquals(RamblerFloatingVoiceToolbarView.BTN_BACKSPACE, initOrder[1]);
            RectF sr = tb.getButtonBoundsForTesting(RamblerFloatingVoiceToolbarView.BTN_SETTINGS), mr = tb.getButtonBoundsForTesting(RamblerFloatingVoiceToolbarView.BTN_MIC);
            t = SystemClock.uptimeMillis(); dispatchTouch(tb, t, t, MotionEvent.ACTION_DOWN, sr.centerX(), sr.centerY());
            idle(RamblerFloatingVoiceToolbarView.REORDER_HOLD_DELAY_MS + 40L); assertTrue(tb.isReorderMode());
            dispatchTouch(tb, t, t + 500L, MotionEvent.ACTION_MOVE, sr.centerX(), mr.centerY() - 4f);
            dispatchTouch(tb, t, t + 540L, MotionEvent.ACTION_UP, sr.centerX(), mr.centerY() - 4f); idle();
            assertEquals(RamblerFloatingVoiceToolbarView.BTN_SETTINGS, tb.getButtonOrder()[0]);
            assertTrue(RamblerEnhancementsSettings.readFloatingToolbarButtonOrder(app).startsWith("settings,"));

            int delBefore = ime.ic.deleteCount; RectF bsr = tb.getButtonBoundsForTesting(RamblerFloatingVoiceToolbarView.BTN_BACKSPACE), er = tb.getButtonBoundsForTesting(RamblerFloatingVoiceToolbarView.BTN_ENTER);
            drag(tb, bsr.centerX(), bsr.centerY(), bsr.centerX(), er.centerY() + 4f, 80L); idle(); assertEquals(delBefore, ime.ic.deleteCount);
            RectF hr = tb.getButtonBoundsForTesting(RamblerFloatingVoiceToolbarView.BTN_DRAG_HANDLE); tap(tb, hr.centerX(), hr.centerY()); assertFalse(tb.isReorderMode()); drawBitmap(tb);
            RamblerEnhancementsSettings.resetFloatingToolbarButtonOrder(app); RamblerVoiceOrbRuntime.refreshToolbarButtonOrderFromSettings(app); idle();
            assertEquals(RamblerFloatingVoiceToolbarView.BTN_MIC, tb.getButtonOrder()[0]);

            tapBtn(tb, RamblerFloatingVoiceToolbarView.BTN_SHRINK); idle(); ime.layoutOverlay(); assertTrue(RamblerVoiceOrbRuntime.isShrunkOrbMode());
            View bs = RamblerVoiceOrbRuntime.getBackspaceChipViewForTesting(), send = RamblerVoiceOrbRuntime.getSendChipViewForTesting();
            assertEquals(View.VISIBLE, bs.getVisibility()); assertEquals(View.VISIBLE, send.getVisibility());
            idle(5300L); assertEquals(0.38f, tb.getAlpha(), 0.03f);
            idle(2200L); assertEquals(View.GONE, bs.getVisibility()); assertEquals(View.GONE, send.getVisibility());

            t = SystemClock.uptimeMillis(); float ocx = tb.getWidth() * 0.5f, ocy = tb.getHeight() * 0.5f;
            holdOpenWheel(tb, ocx, ocy, t, 240L);
            float sOX = wheel.getWheelCenterX() + wheel.getEffectiveOuterRadiusPx() * 0.35f, sOY = wheel.getWheelCenterY() - wheel.getEffectiveOuterRadiusPx() * 0.72f;
            float sLX = ocx + (sOX - (tb.getLeft() + ocx)), sLY = ocy + (sOY - (tb.getTop() + ocy));
            dispatchTouch(tb, t, t + 260L, MotionEvent.ACTION_MOVE, sLX, sLY); assertEquals(RamblerRadialWheelView.TYPE_OPEN_SETTINGS, wheel.getHoveredSector().type);
            dispatchTouch(tb, t, t + 290L, MotionEvent.ACTION_UP, sLX, sLY); idle();
            assertEquals(1, launched.size()); assertEquals(RamblerVoiceOrbRuntime.GBOARD_SETTINGS_ACTIVITY, launched.get(0).getComponent().getClassName());

            RamblerEnhancementsSettings.writeOrbIdleDimAlpha(app, 0.45f);
            RamblerEnhancementsSettings.writeFloatingToolbarButtonOrder(app, "settings,mic,backspace,enter,language,flip,shrink,keyboard");
            RamblerWaveformSettings.writeListeningStyle(app, RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT);
            RamblerWaveformSettings.writeProcessingStyle(app, RamblerWaveformSettings.PROCESSING_CLAUDE_SPARK);
            RamblerWaveformSettings.writeOrbBorderFollowsWaveform(app, false);
            RamblerWaveformSettings.writeOrbListeningStyle(app, RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR);
            RamblerWaveformSettings.writeOrbProcessingStyle(app, RamblerWaveformSettings.PROCESSING_GEMINI_STARLIGHT);
            String exported = RamblerBackupManager.exportJson(app);
            RamblerEnhancementsSettings.preferencesOrNull(app).edit().clear().commit(); RamblerWaveformSettings.preferencesOrNull(app).edit().clear().commit();
            RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, exported); assertTrue(res.message, res.success);
            assertEquals(0.45f, RamblerEnhancementsSettings.readOrbIdleDimAlpha(app), 0.001f);
            assertEquals("settings,mic,backspace,enter,language,flip,shrink,keyboard", RamblerEnhancementsSettings.readFloatingToolbarButtonOrder(app));
            assertEquals(RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT, RamblerWaveformSettings.snapshot(app).getListeningStyle());
            assertEquals(RamblerWaveformSettings.PROCESSING_CLAUDE_SPARK, RamblerWaveformSettings.snapshot(app).getProcessingStyle());
            assertEquals(RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR, RamblerWaveformSettings.orbCustomSnapshot(app).getListeningStyle());
            assertEquals(RamblerWaveformSettings.PROCESSING_GEMINI_STARLIGHT, RamblerWaveformSettings.orbCustomSnapshot(app).getProcessingStyle());
        } finally { RamblerVoiceOrbRuntime.setActivityLaunchHookForTesting(null); }
    }

    @Test public void v4090OrbEnterNamingSameCursorTapWakeAndAiBrandStudioOrbRendering() {
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(new FakeLanguageBackend(sampleLanguages(3)));
        ImeHarness ime = harness(); ime.ic.beforeBuf.append("Hello world"); ime.editorInfo.initialSelStart = 11; ime.editorInfo.initialSelEnd = 11;
        ime.editorInfo.imeOptions = EditorInfo.IME_ACTION_SEND;
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app); idle(); ime.layoutOverlay();
        RamblerFloatingVoiceToolbarView orb = RamblerVoiceOrbRuntime.getToolbarViewForTesting(); tapBtn(orb, RamblerFloatingVoiceToolbarView.BTN_SHRINK); idle(); ime.layoutOverlay();
        View bs = RamblerVoiceOrbRuntime.getBackspaceChipViewForTesting(), enter = RamblerVoiceOrbRuntime.getSendChipViewForTesting();
        assertEquals("Enter", enter.getContentDescription().toString()); assertEquals(View.VISIBLE, bs.getVisibility()); assertEquals(View.VISIBLE, enter.getVisibility());
        idle(7500L); assertEquals(View.GONE, bs.getVisibility()); assertEquals(View.GONE, enter.getVisibility());
        RamblerVoiceOrbRuntime.onEditorViewClicked(ime.service, false); idle();
        assertEquals(View.VISIBLE, bs.getVisibility()); assertEquals(View.VISIBLE, enter.getVisibility()); assertEquals(1.0f, orb.getAlpha(), 0.02f);
        idle(7500L); assertEquals(View.GONE, bs.getVisibility()); assertEquals(View.GONE, enter.getVisibility());
        RamblerVoiceOrbRuntime.onShowInputRequested(ime.service, true); idle(); assertEquals(View.GONE, bs.getVisibility()); assertEquals(View.GONE, enter.getVisibility());
        RamblerVoiceOrbRuntime.onShowInputRequested(ime.service, false); idle(); assertEquals(View.VISIBLE, bs.getVisibility()); assertEquals(View.VISIBLE, enter.getVisibility());
        ime.ic.setText(""); RamblerVoiceOrbRuntime.onSelectionUpdated(ime.service, 0, 0); idle(300L);
        assertEquals(View.GONE, bs.getVisibility()); assertEquals(View.GONE, enter.getVisibility());
        RamblerVoiceOrbRuntime.onEditorViewClicked(ime.service, false); idle(); assertEquals(View.GONE, bs.getVisibility()); assertEquals(View.GONE, enter.getVisibility());

        RamblerBorderWaveformPreviewView preview = new RamblerBorderWaveformPreviewView(app); layoutView(preview, 640, 192);
        Canvas prevCanvas = new Canvas(Bitmap.createBitmap(640, 192, Bitmap.Config.ARGB_8888));
        Canvas orbCanvas = new Canvas(Bitmap.createBitmap(Math.max(1, orb.getWidth()), Math.max(1, orb.getHeight()), Bitmap.Config.ARGB_8888));
        for (String pack : new String[]{RamblerWaveformSettings.THEME_PACK_GEMINI, RamblerWaveformSettings.THEME_PACK_CLAUDE, RamblerWaveformSettings.THEME_PACK_PERPLEXITY}) {
            assertTrue(RamblerWaveformSettings.applyThemePack(app, pack, false)); RamblerWaveformSettings.SettingsSnapshot snap = RamblerWaveformSettings.snapshot(app);
            assertEquals(pack, RamblerWaveformSettings.detectActiveThemePack(snap));
            for (int st : new int[]{RamblerBorderWaveformRenderer.STAGE_LISTENING, RamblerBorderWaveformRenderer.STAGE_PROCESSING}) {
                orb.setVoiceStage(st); orb.setSpeechLevel(st == RamblerBorderWaveformRenderer.STAGE_LISTENING ? 75 : 0); orb.draw(orbCanvas);
                preview.setPreviewState(snap, st); preview.draw(prevCanvas);
            }
        }
        assertTrue(RamblerWaveformSettings.applyThemePack(app, RamblerWaveformSettings.THEME_PACK_CLAUDE, false));
        assertTrue(RamblerWaveformSettings.writeOrbBorderFollowsWaveform(app, false));
        assertTrue(RamblerWaveformSettings.applyThemePack(app, RamblerWaveformSettings.THEME_PACK_PERPLEXITY, true));
        String exported = RamblerBackupManager.exportJson(app); RamblerWaveformSettings.preferencesOrNull(app).edit().clear().commit();
        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, exported); assertTrue(res.message, res.success);
        assertEquals(RamblerWaveformSettings.COLOR_BRAND_CLAUDE, RamblerWaveformSettings.snapshot(app).getListeningColorValue());
        assertEquals(RamblerWaveformSettings.COLOR_BRAND_PERPLEXITY, RamblerWaveformSettings.orbCustomSnapshot(app).getListeningColorValue());
        assertEquals(RamblerWaveformSettings.THEME_PACK_CLAUDE, RamblerWaveformSettings.detectActiveThemePack(RamblerWaveformSettings.snapshot(app)));
        assertEquals(RamblerWaveformSettings.THEME_PACK_PERPLEXITY, RamblerWaveformSettings.detectActiveThemePack(RamblerWaveformSettings.orbCustomSnapshot(app)));
    }

    @Test public void v4010SettingsTargetCustomizationWholeBarGlowAndStudioCombinations() {
        List<Intent> launched = new ArrayList<>(); RamblerVoiceOrbRuntime.setActivityLaunchHookForTesting((c, in) -> { launched.add(in); return true; });
        try {
            RamblerVoiceOrbLanguageBridge.setBackendForTesting(new FakeLanguageBackend(sampleLanguages(3)));
            assertEquals(RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_GBOARD, RamblerEnhancementsSettings.readOrbSettingsTarget(app));
            assertTrue(RamblerWaveformSettings.snapshot(app).isFullBarGlowEnabled());
            ImeHarness ime = harness(); ime.ic.beforeBuf.append("Hello"); RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app); idle(); ime.layoutOverlay();
            RamblerFloatingVoiceToolbarView tb = RamblerVoiceOrbRuntime.getToolbarViewForTesting();

            tapBtn(tb, RamblerFloatingVoiceToolbarView.BTN_SETTINGS); idle();
            assertEquals(1, launched.size()); assertEquals(RamblerVoiceOrbRuntime.GBOARD_SETTINGS_ACTIVITY, launched.get(0).getComponent().getClassName()); launched.clear();
            assertTrue(RamblerEnhancementsSettings.writeOrbSettingsTarget(app, RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_ENHANCEMENTS));
            tapBtn(tb, RamblerFloatingVoiceToolbarView.BTN_SETTINGS); idle();
            assertEquals(1, launched.size()); assertEquals(RamblerEnhancementsActivity.class.getName(), launched.get(0).getComponent().getClassName());
            assertNull(launched.get(0).getStringExtra(RamblerEnhancementsActivity.EXTRA_SECTION)); launched.clear();
            assertTrue(RamblerEnhancementsSettings.writeOrbSettingsTarget(app, RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_ORB));
            tapBtn(tb, RamblerFloatingVoiceToolbarView.BTN_SETTINGS); idle();
            assertEquals(1, launched.size()); assertEquals(RamblerEnhancementsActivity.SECTION_VOICE_ORB, launched.get(0).getStringExtra(RamblerEnhancementsActivity.EXTRA_SECTION)); launched.clear();

            RamblerBorderWaveformPreviewView preview = new RamblerBorderWaveformPreviewView(app); layoutView(preview, 640, 192);
            Canvas prevCanvas = new Canvas(Bitmap.createBitmap(640, 192, Bitmap.Config.ARGB_8888));
            for (String pack : new String[]{RamblerWaveformSettings.THEME_PACK_PERPLEXITY, RamblerWaveformSettings.THEME_PACK_GEMINI,
                    RamblerWaveformSettings.THEME_PACK_CLAUDE, RamblerWaveformSettings.THEME_PACK_SIRI,
                    RamblerWaveformSettings.THEME_PACK_LIQUID_GLASS, RamblerWaveformSettings.THEME_PACK_HEX}) {
                assertTrue(RamblerWaveformSettings.applyThemePack(app, pack, false));
                RamblerWaveformSettings.SettingsSnapshot snap = RamblerWaveformSettings.snapshot(app);
                assertEquals(pack, RamblerWaveformSettings.detectActiveThemePack(snap));
                Canvas vCanvas = new Canvas(Bitmap.createBitmap(Math.max(1, tb.getWidth()), Math.max(1, tb.getHeight()), Bitmap.Config.ARGB_8888));
                for (int st : new int[]{RamblerBorderWaveformRenderer.STAGE_LISTENING, RamblerBorderWaveformRenderer.STAGE_PROCESSING}) {
                    tb.setVoiceStage(st); tb.setSpeechLevel(st == RamblerBorderWaveformRenderer.STAGE_LISTENING ? 72 : 0); tb.draw(vCanvas);
                    preview.setPreviewState(snap, st); preview.draw(prevCanvas);
                }
            }
            tapBtn(tb, RamblerFloatingVoiceToolbarView.BTN_FLIP_ORIENTATION); idle(); ime.layoutOverlay();
            Canvas hCanvas = new Canvas(Bitmap.createBitmap(Math.max(1, tb.getWidth()), Math.max(1, tb.getHeight()), Bitmap.Config.ARGB_8888));
            RamblerWaveformSettings.writeListeningStyle(app, RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR);
            RamblerWaveformSettings.writeListeningColor(app, RamblerWaveformSettings.COLOR_BRAND_GEMINI);
            tb.setVoiceStage(RamblerBorderWaveformRenderer.STAGE_LISTENING); tb.setSpeechLevel(80); tb.draw(hCanvas);
            RamblerWaveformSettings.writeFullBarGlowEnabled(app, false); assertFalse(RamblerWaveformSettings.snapshot(app).isFullBarGlowEnabled()); tb.draw(hCanvas);

            tapBtn(tb, RamblerFloatingVoiceToolbarView.BTN_SHRINK); idle(); ime.layoutOverlay();
            Canvas orbCanvas = new Canvas(Bitmap.createBitmap(Math.max(1, tb.getWidth()), Math.max(1, tb.getHeight()), Bitmap.Config.ARGB_8888));
            for (String pack : new String[]{RamblerWaveformSettings.THEME_PACK_PERPLEXITY, RamblerWaveformSettings.THEME_PACK_GEMINI,
                    RamblerWaveformSettings.THEME_PACK_SIRI, RamblerWaveformSettings.THEME_PACK_LIQUID_GLASS}) {
                RamblerWaveformSettings.applyThemePack(app, pack, false);
                tb.setVoiceStage(RamblerBorderWaveformRenderer.STAGE_LISTENING); tb.setSpeechLevel(78); tb.draw(orbCanvas);
                tb.setVoiceStage(RamblerBorderWaveformRenderer.STAGE_PROCESSING); tb.draw(orbCanvas);
            }

            RamblerEnhancementsSettings.writeOrbSettingsTarget(app, RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_ENHANCEMENTS);
            RamblerWaveformSettings.applyThemePack(app, RamblerWaveformSettings.THEME_PACK_SIRI, false);
            RamblerWaveformSettings.writeFullBarGlowEnabled(app, false);
            String exported = RamblerBackupManager.exportJson(app);
            RamblerEnhancementsSettings.preferencesOrNull(app).edit().clear().commit(); RamblerWaveformSettings.preferencesOrNull(app).edit().clear().commit();
            RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, exported); assertTrue(res.message, res.success);
            assertEquals(RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_ENHANCEMENTS, RamblerEnhancementsSettings.readOrbSettingsTarget(app));
            assertEquals(RamblerWaveformSettings.LISTENING_SIRI_AURA, RamblerWaveformSettings.snapshot(app).getListeningStyle());
            assertEquals(RamblerWaveformSettings.COLOR_BRAND_SIRI, RamblerWaveformSettings.snapshot(app).getListeningColorValue());
            assertFalse(RamblerWaveformSettings.snapshot(app).isFullBarGlowEnabled());
        } finally { RamblerVoiceOrbRuntime.setActivityLaunchHookForTesting(null); }
    }
}
