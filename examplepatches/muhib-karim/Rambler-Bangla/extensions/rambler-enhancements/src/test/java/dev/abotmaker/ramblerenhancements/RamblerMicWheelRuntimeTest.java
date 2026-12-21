package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;
import static dev.abotmaker.ramblerenhancements.RamblerTestFixtures.*;

import android.app.Application;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
public final class RamblerMicWheelRuntimeTest {
    private Application app;

    @Before public void setUp() {
        app = RuntimeEnvironment.getApplication();
        RamblerTestFixtures.resetAllRuntimes(app);
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(true);
    }

    @After public void tearDown() {
        RamblerMicWheelRuntime.resetForTesting();
        RamblerTestFixtures.resetAllRuntimes(app);
    }

    private static List<RamblerVoiceOrbLanguageBridge.LanguageOption> sampleLangs(int n) {
        String[][] spec = {
                {"US", "en-US", "English (US)"},
                {"বাং", "bn-BD", "বাংলা (BD)"},
                {"abc→বাং", "bn-XU", "Mixed"},
                {"ES", "es-ES", "Español"},
                {"FR", "fr-FR", "Français"},
                {"AR", "ar", "العربية"}
        };
        List<RamblerVoiceOrbLanguageBridge.LanguageOption> out = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            out.add(new RamblerVoiceOrbLanguageBridge.LanguageOption(null, spec[i][0], spec[i][2], spec[i][1], "layout_" + i, i == 0));
        }
        return out;
    }

    @Test public void micVoiceWheelGeometryCovers360WithTopModesAndBottomTranslateSettings() {
        List<RamblerRadialWheelView.Sector> off = RamblerRadialWheelView.buildMicVoiceSectors(
                RamblerEnhancementsSettings.VOICE_MODE_OFFLINE, true, "BN");
        assertEquals(5, off.size());
        float sweep = 0f;
        for (RamblerRadialWheelView.Sector s : off) sweep += s.sweepDeg;
        assertEquals(360f, sweep, 0.01f);

        float r = 100f, dz = 30f;
        assertEquals(RamblerRadialWheelView.TYPE_VOICE_MODE_RAMBLER_PLUS,
                off.get(RamblerRadialWheelView.computeSectorIndex(-r * 0.866f, -r * 0.5f, dz, off)).type);
        assertEquals(RamblerRadialWheelView.TYPE_VOICE_MODE_STANDARD,
                off.get(RamblerRadialWheelView.computeSectorIndex(0f, -r, dz, off)).type);
        assertEquals(RamblerRadialWheelView.TYPE_VOICE_MODE_OFFLINE,
                off.get(RamblerRadialWheelView.computeSectorIndex(r * 0.866f, -r * 0.5f, dz, off)).type);
        assertEquals(RamblerRadialWheelView.TYPE_TOGGLE_TRANSLATE,
                off.get(RamblerRadialWheelView.computeSectorIndex(r * 0.7f, r * 0.7f, dz, off)).type);
        assertEquals(RamblerRadialWheelView.TYPE_VOICE_SETTINGS,
                off.get(RamblerRadialWheelView.computeSectorIndex(-r * 0.7f, r * 0.7f, dz, off)).type);

        assertFalse(off.get(0).activeLanguage);
        assertFalse(off.get(1).activeLanguage);
        assertTrue(off.get(2).activeLanguage);
        assertTrue(off.get(3).activeLanguage);
        assertEquals("\u21C4 BN", off.get(3).shortLabel);
        assertFalse(off.get(4).activeLanguage);

        RamblerRadialWheelView wheel = new RamblerRadialWheelView(app);
        wheel.layout(0, 0, 1080, 2316);
        assertTrue(wheel.openMicVoiceWheel(RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS, false, "BN",
                1030f, 1550f, 1030f, 1550f, new RectF(0f, 80f, 1080f, 2260f)));
        assertTrue(wheel.getWheelCenterX() + wheel.getEffectiveOuterRadiusPx() <= 1080f);
        assertEquals("Translate", wheel.getSectorsForTesting().get(3).shortLabel);
        Bitmap bmp = Bitmap.createBitmap(1080, 2316, Bitmap.Config.ARGB_8888);
        wheel.draw(new Canvas(bmp));
    }

    @Test public void orbWheelWithVoiceControlsPreservesMuscleMemoryAndAddsModeAndTranslate() {
        float dz = 40f, probe = 120f;
        for (int n = 1; n <= 6; n++) {
            List<RamblerRadialWheelView.Sector> sectors = RamblerRadialWheelView.buildOrbSectorsWithVoiceControls(
                    sampleLangs(n), false, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE, true, "BN");
            assertEquals(n + 5, sectors.size());
            assertEquals(RamblerRadialWheelView.TYPE_EXPAND_TOOLBAR,
                    sectors.get(RamblerRadialWheelView.computeSectorIndex(-probe * 0.42f, -probe * 0.91f, dz, sectors)).type);
            assertEquals(RamblerRadialWheelView.TYPE_OPEN_SETTINGS,
                    sectors.get(RamblerRadialWheelView.computeSectorIndex(probe * 0.42f, -probe * 0.91f, dz, sectors)).type);
            assertEquals(RamblerRadialWheelView.TYPE_FULL_KEYBOARD,
                    sectors.get(RamblerRadialWheelView.computeSectorIndex(0f, probe, dz, sectors)).type);
            assertEquals(RamblerRadialWheelView.TYPE_LANGUAGE,
                    sectors.get(RamblerRadialWheelView.computeSectorIndex(probe, 0f, dz, sectors)).type);
            if (n >= 2) {
                assertEquals(RamblerRadialWheelView.TYPE_LANGUAGE,
                        sectors.get(RamblerRadialWheelView.computeSectorIndex(-probe, 0f, dz, sectors)).type);
            }
            if (n <= 2) {
                assertEquals(RamblerRadialWheelView.TYPE_FULL_KEYBOARD,
                        sectors.get(RamblerRadialWheelView.computeSectorIndex(-221f, 180f, dz, sectors)).type);
                assertEquals(RamblerRadialWheelView.TYPE_FULL_KEYBOARD,
                        sectors.get(RamblerRadialWheelView.computeSectorIndex(221f, 180f, dz, sectors)).type);
            }
            float sweep = 0f;
            boolean hasMode = false, hasTr = false;
            for (RamblerRadialWheelView.Sector s : sectors) {
                sweep += s.sweepDeg;
                if (s.type == RamblerRadialWheelView.TYPE_CYCLE_VOICE_MODE) { hasMode = true; assertEquals("Offline", s.shortLabel); }
                if (s.type == RamblerRadialWheelView.TYPE_TOGGLE_TRANSLATE) { hasTr = true; assertTrue(s.activeLanguage); }
            }
            assertEquals(360f, sweep, 0.05f);
            assertTrue(hasMode && hasTr);
        }
    }

    @Test public void micLongPressOpensWheelSwitchesModesTogglesTranslateAndNeverShowsOverlayPill() {
        final int headerId = 0x7f0b7201, micId = 0x7f0b7202;
        final String pkg = app.getPackageName();
        Resources baseRes = app.getResources();
        Resources fakeRes = new Resources(baseRes.getAssets(), baseRes.getDisplayMetrics(), baseRes.getConfiguration()) {
            @Override public int getIdentifier(String name, String defType, String defPackage) {
                if ("id".equals(defType) && pkg.equals(defPackage)) {
                    if ("keyboard_header_view_holder".equals(name)) return headerId;
                    if ("key_pos_header_power_key".equals(name)) return micId;
                }
                return super.getIdentifier(name, defType, defPackage);
            }
        };
        FrameLayout decor = new FrameLayout(app) { @Override public Resources getResources() { return fakeRes; } };
        AtomicInteger cancelCount = new AtomicInteger();
        LinearLayout kb = new LinearLayout(app) {
            @Override public Resources getResources() { return fakeRes; }
            @Override public boolean dispatchTouchEvent(MotionEvent ev) {
                if (ev.getActionMasked() == MotionEvent.ACTION_CANCEL) cancelCount.incrementAndGet();
                return super.dispatchTouchEvent(ev);
            }
        };
        kb.setOrientation(LinearLayout.VERTICAL);
        FrameLayout header = new FrameLayout(app); header.setId(headerId);
        FrameLayout micSlot = new FrameLayout(app); micSlot.setId(micId); micSlot.setContentDescription("Voice typing");
        ImageView micIcon = new ImageView(app);
        micSlot.addView(micIcon, new FrameLayout.LayoutParams(96, 96));
        header.addView(micSlot, new FrameLayout.LayoutParams(120, 120, Gravity.END | Gravity.TOP));
        kb.addView(header, new LinearLayout.LayoutParams(1080, 120));
        decor.addView(kb, new FrameLayout.LayoutParams(1080, 720, Gravity.BOTTOM));
        layoutView(decor, 1080, 1920);

        FakeImeService svc = Robolectric.buildService(FakeImeService.class).create().get();
        svc.dialog = new android.app.Dialog(app) {
            @Override public Window getWindow() { return new ForwardingWindow(app, super.getWindow(), decor); }
        };
        svc.editorInfo = textEditor(null);
        RamblerVoiceOrbRuntime.onInputViewStarted(svc, svc.editorInfo);
        RamblerVoiceTranslateStripOverlay.onInputViewStarted(svc);

        // Quick tap (<220ms) passes straight through without opening wheel.
        long t = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, 1020f, 60f, 0);
        assertFalse(RamblerMicWheelRuntime.onKeyboardTouchEvent(kb, down));
        MotionEvent up = MotionEvent.obtain(t, t + 60L, MotionEvent.ACTION_UP, 1020f, 60f, 0);
        assertFalse(RamblerMicWheelRuntime.onKeyboardTouchEvent(kb, up));
        idle(260L);
        assertFalse(RamblerMicWheelRuntime.isShowing());
        assertEquals(0, cancelCount.get());
        down.recycle(); up.recycle();

        // Hold (>=220ms) cancels Gboard mic press, opens wheel, expands touchable insets, and switches to Offline.
        t = SystemClock.uptimeMillis();
        MotionEvent hd = MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, 1020f, 60f, 0);
        assertFalse(RamblerMicWheelRuntime.onKeyboardTouchEvent(kb, hd));
        idle(RamblerMicWheelRuntime.HOLD_DELAY_MS + 40L);
        assertTrue(RamblerMicWheelRuntime.isShowing());
        assertEquals(1, cancelCount.get());
        InputMethodService.Insets ins = new InputMethodService.Insets();
        RamblerVoiceOrbRuntime.adjustComputeInsets(svc, ins);
        assertEquals(new Rect(0, 0, 1080, 1920), RamblerVoiceOrbRuntime.getLastTouchableBoundsForTesting());

        RamblerRadialWheelView w = (RamblerRadialWheelView) decor.findViewWithTag(RamblerMicWheelRuntime.OVERLAY_TAG);
        assertNotNull(w);
        float dxOff = w.getWheelCenterX() + w.getEffectiveOuterRadiusPx() * 0.65f;
        float dyOff = w.getWheelCenterY() - w.getEffectiveOuterRadiusPx() * 0.35f;
        int[] kbOff = new int[2];
        RamblerOfflineHeaderBarHost.computeOffsetInAncestor(kb, decor, kbOff);
        MotionEvent mv1 = MotionEvent.obtain(t, t + 280L, MotionEvent.ACTION_MOVE, dxOff - kbOff[0], dyOff - kbOff[1], 0);
        assertTrue(RamblerMicWheelRuntime.onKeyboardTouchEvent(kb, mv1));
        assertEquals(RamblerRadialWheelView.TYPE_VOICE_MODE_OFFLINE, w.getHoveredSector().type);
        MotionEvent up1 = MotionEvent.obtain(t, t + 310L, MotionEvent.ACTION_UP, dxOff - kbOff[0], dyOff - kbOff[1], 0);
        assertTrue(RamblerMicWheelRuntime.onKeyboardTouchEvent(kb, up1));
        assertFalse(RamblerMicWheelRuntime.isShowing());
        assertEquals(RamblerEnhancementsSettings.VOICE_MODE_OFFLINE, RamblerEnhancementsSettings.readVoiceTypingMode(app));
        hd.recycle(); mv1.recycle(); up1.recycle();

        // Hold again and drag to Translate sector -> directly toggles ON, tints mic icon, NO strip pill added!
        RamblerVoiceTranslateSettings.writeTargetLang(app, "bn");
        assertFalse(RamblerVoiceTranslateSettings.snapshot(app).enabled);
        t = SystemClock.uptimeMillis();
        MotionEvent hd2 = MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, 1020f, 60f, 0);
        RamblerMicWheelRuntime.onKeyboardTouchEvent(kb, hd2);
        idle(RamblerMicWheelRuntime.HOLD_DELAY_MS + 40L);
        w = (RamblerRadialWheelView) decor.findViewWithTag(RamblerMicWheelRuntime.OVERLAY_TAG);
        float dxTr = w.getWheelCenterX() + w.getEffectiveOuterRadiusPx() * 0.55f;
        float dyTr = w.getWheelCenterY() + w.getEffectiveOuterRadiusPx() * 0.55f;
        MotionEvent mv2 = MotionEvent.obtain(t, t + 280L, MotionEvent.ACTION_MOVE, dxTr - kbOff[0], dyTr - kbOff[1], 0);
        RamblerMicWheelRuntime.onKeyboardTouchEvent(kb, mv2);
        assertEquals(RamblerRadialWheelView.TYPE_TOGGLE_TRANSLATE, w.getHoveredSector().type);
        MotionEvent up2 = MotionEvent.obtain(t, t + 310L, MotionEvent.ACTION_UP, dxTr - kbOff[0], dyTr - kbOff[1], 0);
        RamblerMicWheelRuntime.onKeyboardTouchEvent(kb, up2);
        idle(200L);
        assertTrue(RamblerVoiceTranslateSettings.snapshot(app).enabled);
        assertNull(decor.findViewWithTag(RamblerVoiceTranslateStripOverlay.PILL_TAG));
        assertNotNull("Mic icon should be tinted when Translate is ON", micIcon.getColorFilter());
        assertTrue(micSlot.getContentDescription().toString().contains("Translate active"));

        // Switching voice mode while Translate is ON re-applies the mic icon tint after icon refresh.
        micIcon.clearColorFilter();
        RamblerMicWheelRuntime.switchVoiceMode(app, RamblerEnhancementsSettings.VOICE_MODE_STANDARD, "Standard");
        idle(RamblerMicWheelRuntime.TINT_RESYNC_DELAY_MS + 40L);
        assertEquals(RamblerEnhancementsSettings.VOICE_MODE_STANDARD, RamblerEnhancementsSettings.readVoiceTypingMode(app));
        assertNotNull("Mic icon tint should persist after voice mode switch", micIcon.getColorFilter());
        assertTrue(micSlot.getContentDescription().toString().contains("Translate active"));

        // Direct toggle OFF clears mic icon tint and keeps strip overlay empty.
        RamblerMicWheelRuntime.toggleTranslateDirect(app, svc);
        assertFalse(RamblerVoiceTranslateSettings.snapshot(app).enabled);
        assertNull(micIcon.getColorFilter());
        assertFalse(micSlot.getContentDescription().toString().contains("Translate active"));
        assertNull(decor.findViewWithTag(RamblerVoiceTranslateStripOverlay.PILL_TAG));
        hd2.recycle(); mv2.recycle(); up2.recycle();
    }

    @Test public void expandedFloatingToolbarMicLongPressOpensVoiceWheel() {
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(null);
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(app, false);
        ImeHarness ime = createImeHarness(app, 1080, 2400, null);
        RamblerVoiceOrbRuntime.enterFloatingMode(app);
        idle();
        ime.layoutOverlay();
        RamblerFloatingVoiceToolbarView tb = RamblerVoiceOrbRuntime.getToolbarViewForTesting();
        assertNotNull(tb); assertFalse(tb.isShrunk());
        RectF mr = tb.getButtonBoundsForTesting(RamblerFloatingVoiceToolbarView.BTN_MIC);
        long t = SystemClock.uptimeMillis();
        MotionEvent md = MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, mr.centerX(), mr.centerY(), 0);
        tb.dispatchTouchEvent(md);
        idle(RamblerFloatingVoiceToolbarView.LONG_PRESS_DELAY_MS + 40L);
        assertTrue(RamblerVoiceOrbRuntime.isRadialWheelOpen());
        assertFalse(tb.isReorderMode());
        RamblerRadialWheelView rw = RamblerVoiceOrbRuntime.getRadialWheelViewForTesting();
        assertEquals(5, rw.getSectorsForTesting().size());
        assertEquals(RamblerRadialWheelView.TYPE_VOICE_MODE_RAMBLER_PLUS, rw.getSectorsForTesting().get(0).type);
        assertEquals(RamblerRadialWheelView.TYPE_TOGGLE_TRANSLATE, rw.getSectorsForTesting().get(3).type);
        MotionEvent cancel = MotionEvent.obtain(t, t + 260L, MotionEvent.ACTION_CANCEL, mr.centerX(), mr.centerY(), 0);
        tb.dispatchTouchEvent(cancel);
        md.recycle(); cancel.recycle();
    }

    @Test public void micTintTargetsVisibleDrawableIconAndRestoresOriginalTintList() {
        final int headerId = 0x7f0b7301, micId = 0x7f0b7302;
        final String pkg = app.getPackageName();
        Resources baseRes = app.getResources();
        Resources fakeRes = new Resources(baseRes.getAssets(), baseRes.getDisplayMetrics(), baseRes.getConfiguration()) {
            @Override public int getIdentifier(String name, String defType, String defPackage) {
                if ("id".equals(defType) && pkg.equals(defPackage)) {
                    if ("keyboard_header_view_holder".equals(name)) return headerId;
                    if ("key_pos_header_power_key".equals(name)) return micId;
                }
                return super.getIdentifier(name, defType, defPackage);
            }
        };
        FrameLayout decor = new FrameLayout(app) { @Override public Resources getResources() { return fakeRes; } };
        FrameLayout header = new FrameLayout(app) { @Override public Resources getResources() { return fakeRes; } };
        header.setId(headerId); header.setVisibility(View.VISIBLE);
        FrameLayout micSlot = new FrameLayout(app); micSlot.setId(micId); micSlot.setContentDescription("Voice typing");
        ImageView hiddenEmpty = new ImageView(app); hiddenEmpty.setVisibility(View.GONE);
        ImageView visibleIcon = new ImageView(app); visibleIcon.setVisibility(View.VISIBLE);
        visibleIcon.setImageDrawable(new ColorDrawable(Color.WHITE));
        ColorStateList origTint = ColorStateList.valueOf(Color.DKGRAY);
        visibleIcon.setImageTintList(origTint);
        micSlot.addView(hiddenEmpty, new FrameLayout.LayoutParams(48, 48));
        micSlot.addView(visibleIcon, new FrameLayout.LayoutParams(96, 96));
        header.addView(micSlot, new FrameLayout.LayoutParams(120, 120, Gravity.END | Gravity.TOP));
        decor.addView(header, new FrameLayout.LayoutParams(1080, 120, Gravity.TOP));
        decor.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(2400, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 1080, 2400);

        FakeImeService svc = Robolectric.buildService(FakeImeService.class).create().get();
        svc.dialog = new android.app.Dialog(app) { @Override public Window getWindow() { return new ForwardingWindow(app, super.getWindow(), decor); } };
        RamblerMicWheelRuntime.onInputViewStarted(svc);

        RamblerVoiceTranslateSettings.writeEnabled(app, true);
        RamblerMicWheelRuntime.syncMicTranslateTint(svc);
        assertNull("Hidden empty ImageView must not be tinted", hiddenEmpty.getColorFilter());
        assertNull("Hidden empty ImageView tint list must stay null", hiddenEmpty.getImageTintList());
        assertNotNull("Visible drawable ImageView must receive color filter", visibleIcon.getColorFilter());
        assertNotNull("Visible drawable ImageView must receive imageTintList", visibleIcon.getImageTintList());
        assertNotEquals(Color.DKGRAY, visibleIcon.getImageTintList().getDefaultColor());

        RamblerVoiceTranslateSettings.writeEnabled(app, false);
        RamblerMicWheelRuntime.syncMicTranslateTint(svc);
        assertNull(visibleIcon.getColorFilter());
        assertNotNull(visibleIcon.getImageTintList());
        assertEquals(Color.DKGRAY, visibleIcon.getImageTintList().getDefaultColor());
    }

    public static final class FakeAgenticUiManager {
        volatile String state = "IDLING";
        public String h() { return state; }
    }
    public static final class FakeAgenticExt {
        public final Context b;
        public final FakeAgenticUiManager c = new FakeAgenticUiManager();
        volatile boolean active = true;
        FakeAgenticExt(Context ctx) { b = ctx; }
        public boolean ag() { return active; }
    }

    @Test public void micWheelDoesNotInterceptActiveRamblerPlusOrStandardVoiceSession() {
        final int headerId = 0x7f0b7401, micId = 0x7f0b7402;
        final String pkg = app.getPackageName();
        Resources baseRes = app.getResources();
        Resources fakeRes = new Resources(baseRes.getAssets(), baseRes.getDisplayMetrics(), baseRes.getConfiguration()) {
            @Override public int getIdentifier(String name, String defType, String defPackage) {
                if ("id".equals(defType) && pkg.equals(defPackage)) {
                    if ("keyboard_header_view_holder".equals(name)) return headerId;
                    if ("key_pos_header_power_key".equals(name)) return micId;
                }
                return super.getIdentifier(name, defType, defPackage);
            }
        };
        FrameLayout decor = new FrameLayout(app) { @Override public Resources getResources() { return fakeRes; } };
        AtomicInteger cancelCount = new AtomicInteger();
        LinearLayout kb = new LinearLayout(app) {
            @Override public Resources getResources() { return fakeRes; }
            @Override public boolean dispatchTouchEvent(MotionEvent ev) {
                if (ev.getActionMasked() == MotionEvent.ACTION_CANCEL) cancelCount.incrementAndGet();
                return super.dispatchTouchEvent(ev);
            }
        };
        kb.setOrientation(LinearLayout.VERTICAL);
        FrameLayout header = new FrameLayout(app); header.setId(headerId);
        FrameLayout micSlot = new FrameLayout(app); micSlot.setId(micId);
        header.addView(micSlot, new FrameLayout.LayoutParams(120, 120, Gravity.END | Gravity.TOP));
        kb.addView(header, new LinearLayout.LayoutParams(1080, 120));
        decor.addView(kb, new FrameLayout.LayoutParams(1080, 720, Gravity.BOTTOM));
        layoutView(decor, 1080, 1920);

        FakeImeService svc = Robolectric.buildService(FakeImeService.class).create().get();
        svc.dialog = new android.app.Dialog(app) {
            @Override public Window getWindow() { return new ForwardingWindow(app, super.getWindow(), decor); }
        };
        svc.editorInfo = textEditor(null);
        RamblerVoiceOrbRuntime.onInputViewStarted(svc, svc.editorInfo);
        RamblerMicWheelRuntime.onInputViewStarted(svc);

        FakeAgenticExt fakeAgentic = new FakeAgenticExt(app);
        RamblerSpacebarTrigger.resetForTesting();
        RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD = "b";
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = "ag";
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD = "c";
        RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD = "h";
        RamblerSpacebarTrigger.onAgenticExtensionCreated(fakeAgentic);

        try {
            // Rambler+ LISTENING and PROCESSING states must block radial wheel on checkmark slot.
            for (String activeState : new String[]{"LISTENING", "PROCESSING"}) {
                fakeAgentic.c.state = activeState;
                long t = SystemClock.uptimeMillis();
                MotionEvent down = MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, 1020f, 60f, 0);
                assertFalse(RamblerMicWheelRuntime.onKeyboardTouchEvent(kb, down));
                idle(RamblerMicWheelRuntime.HOLD_DELAY_MS + 40L);
                assertFalse("Wheel must not open during Rambler+ " + activeState, RamblerMicWheelRuntime.isShowing());
                assertEquals(0, cancelCount.get());
                MotionEvent up = MotionEvent.obtain(t, t + 260L, MotionEvent.ACTION_UP, 1020f, 60f, 0);
                assertFalse(RamblerMicWheelRuntime.onKeyboardTouchEvent(kb, up));
                down.recycle(); up.recycle();
            }

            // Standard voice session active must also block radial wheel.
            fakeAgentic.c.state = "IDLING";
            RamblerStandardWaveformHost.onStandardVoiceStart(app);
            idle();
            assertTrue(RamblerStandardWaveformHost.isSessionActive());
            long ts = SystemClock.uptimeMillis();
            MotionEvent sDown = MotionEvent.obtain(ts, ts, MotionEvent.ACTION_DOWN, 1020f, 60f, 0);
            assertFalse(RamblerMicWheelRuntime.onKeyboardTouchEvent(kb, sDown));
            idle(RamblerMicWheelRuntime.HOLD_DELAY_MS + 40L);
            assertFalse("Wheel must not open during Standard active session", RamblerMicWheelRuntime.isShowing());
            assertEquals(0, cancelCount.get());
            MotionEvent sUp = MotionEvent.obtain(ts, ts + 260L, MotionEvent.ACTION_UP, 1020f, 60f, 0);
            assertFalse(RamblerMicWheelRuntime.onKeyboardTouchEvent(kb, sUp));
            sDown.recycle(); sUp.recycle();

            // Once both sessions return to idle/stopped, long-press opens wheel again.
            RamblerStandardWaveformHost.onStandardVoiceStop();
            idle();
            assertFalse(RamblerStandardWaveformHost.isSessionActive());
            long ti = SystemClock.uptimeMillis();
            MotionEvent iDown = MotionEvent.obtain(ti, ti, MotionEvent.ACTION_DOWN, 1020f, 60f, 0);
            assertFalse(RamblerMicWheelRuntime.onKeyboardTouchEvent(kb, iDown));
            idle(RamblerMicWheelRuntime.HOLD_DELAY_MS + 40L);
            assertTrue("Wheel should open normally when idle", RamblerMicWheelRuntime.isShowing());
            assertEquals(1, cancelCount.get());
            iDown.recycle();
        } finally {
            RamblerStandardWaveformHost.resetForTesting();
            RamblerSpacebarTrigger.resetForTesting();
        }
    }
}
