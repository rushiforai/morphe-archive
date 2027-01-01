/*
 * Unit tests for hidden 15-tap Developer Options unlock & Gboard Voice Mode sync.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.app.Application;
import android.content.*;
import android.graphics.Rect;
import android.inputmethodservice.InputMethodService;
import android.view.*;
import android.widget.*;

import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;
import org.robolectric.shadows.*;

import java.util.*;
import java.util.concurrent.atomic.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerOfflineDevUnlockTest {
    private Application app;
    private AtomicLong fakeClockMs;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        fakeClockMs = new AtomicLong(1_000L);
        RamblerOfflineDevUnlockHelper.setClockForTesting(fakeClockMs::get);
        RamblerDynamicConfig.OFFLINE_VOICE_DEV_BUILD = false;
        RamblerOfflineDevUnlockHelper.resetTapStateForTesting();
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(false);
        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(null);
        RamblerFlagRuntime.seedApplicationContext(app);
        RamblerOfflineVoiceSelectorRuntime.resetVoiceIconStateForTesting();
        clearAllPreferences(); ShadowToast.reset();
    }

    @After
    public void tearDown() {
        RamblerDynamicConfig.OFFLINE_VOICE_DEV_BUILD = false;
        RamblerOfflineDevUnlockHelper.resetTapStateForTesting();
        RamblerOfflineDevUnlockHelper.setClockForTesting(null);
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(null);
        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(null);
        RamblerOfflineVoiceSelectorRuntime.resetVoiceIconStateForTesting();
        RamblerFlagRuntime.clearForTesting(); clearAllPreferences(); ShadowToast.reset();
    }

    private void clearAllPreferences() {
        for (SharedPreferences p : new SharedPreferences[]{RamblerEnhancementsSettings.preferencesOrNull(app),
                RamblerEnhancementsSettings.defaultPreferencesOrNull(app),
                app.getSharedPreferences(RamblerEnhancementsSettings.GBOARD_PATCHES_PREF_FILE, Context.MODE_PRIVATE)})
            if (p != null) p.edit().clear().commit();
    }

    private static void dispatchTap(View t, float x, float y, long dt) {
        MotionEvent d = MotionEvent.obtain(dt, dt, MotionEvent.ACTION_DOWN, x, y, 0), u = MotionEvent.obtain(dt, dt + 25L, MotionEvent.ACTION_UP, x, y, 0);
        try { t.dispatchTouchEvent(d); t.dispatchTouchEvent(u); } finally { d.recycle(); u.recycle(); }
    }

    private static void dispatchDrag(View t, float x1, float y1, float x2, float y2, long dt) {
        MotionEvent d = MotionEvent.obtain(dt, dt, MotionEvent.ACTION_DOWN, x1, y1, 0), m = MotionEvent.obtain(dt, dt + 15L, MotionEvent.ACTION_MOVE, x2, y2, 0), u = MotionEvent.obtain(dt, dt + 30L, MotionEvent.ACTION_UP, x2, y2, 0);
        try { t.dispatchTouchEvent(d); t.dispatchTouchEvent(m); t.dispatchTouchEvent(u); } finally { d.recycle(); m.recycle(); u.recycle(); }
    }

    private static View findDisabledCard(View r, String needle) {
        if (r == null) return null;
        if (!r.isEnabled() && RamblerTestFixtures.collectVisibleText(r).contains(needle)) return r;
        if (r instanceof ViewGroup) { ViewGroup vg = (ViewGroup) r; for (int i = 0; i < vg.getChildCount(); i++) { View h = findDisabledCard(vg.getChildAt(i), needle); if (h != null) return h; } }
        return null;
    }

    private static View findClickable(View r, String needle) {
        if (r == null) return null;
        if (r instanceof ViewGroup) { ViewGroup vg = (ViewGroup) r; for (int i = 0; i < vg.getChildCount(); i++) { View h = findClickable(vg.getChildAt(i), needle); if (h != null) return h; } }
        return (r.isClickable() && RamblerTestFixtures.collectVisibleText(r).contains(needle)) ? r : null;
    }

    @Test
    public void developerOptionsOffPreventsUnlockAndShowsNoToast() {
        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(false);
        AtomicInteger cb = new AtomicInteger();
        for (int tap = 1; tap <= 20; tap++) {
            fakeClockMs.addAndGet(100L);
            assertFalse(RamblerOfflineDevUnlockHelper.handleSecretTap(app, cb::incrementAndGet));
            assertNull(ShadowToast.getTextOfLatestToast());
        }
        assertEquals(0, cb.get());
        assertFalse(RamblerEnhancementsSettings.isOfflineVoiceDevUnlocked(app));
        assertFalse(RamblerEnhancementsSettings.isOfflineVoiceAvailable(app));
    }

    @Test
    public void fifteenTapSequenceSilentUntilFiveShowsCountdownAndUnlocksOnFifteen() {
        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(true);
        AtomicInteger cb = new AtomicInteger();
        for (int tap = 1; tap <= 4; tap++) {
            fakeClockMs.addAndGet(100L); assertFalse(RamblerOfflineDevUnlockHelper.handleSecretTap(app, cb::incrementAndGet));
            assertNull(ShadowToast.getTextOfLatestToast());
        }
        for (int tap = 5; tap <= 14; tap++) {
            fakeClockMs.addAndGet(100L); assertFalse(RamblerOfflineDevUnlockHelper.handleSecretTap(app, cb::incrementAndGet));
            int rem = 15 - tap;
            assertEquals(rem == 1 ? "1 more tap to unlock Offline Voice (14/15)" : rem + " more taps to unlock Offline Voice (" + tap + "/15)", ShadowToast.getTextOfLatestToast());
        }
        fakeClockMs.addAndGet(100L); assertTrue(RamblerOfflineDevUnlockHelper.handleSecretTap(app, cb::incrementAndGet));
        assertEquals(1, cb.get());
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceDevUnlocked(app) && RamblerEnhancementsSettings.isOfflineVoiceAvailable(app));
        assertEquals("Offline Voice unlocked (Developer Preview)", ShadowToast.getTextOfLatestToast());
        assertFalse(RamblerOfflineDevUnlockHelper.handleSecretTap(app, cb::incrementAndGet));
        assertEquals(1, cb.get());
    }

    @Test
    public void tapTimeoutOverThreeSecondsResetsProgress() {
        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(true);
        AtomicInteger cb = new AtomicInteger();
        for (int t = 1; t <= 6; t++) { fakeClockMs.addAndGet(100L); assertFalse(RamblerOfflineDevUnlockHelper.handleSecretTap(app, cb::incrementAndGet)); }
        assertEquals("9 more taps to unlock Offline Voice (6/15)", ShadowToast.getTextOfLatestToast());
        fakeClockMs.addAndGet(RamblerOfflineDevUnlockHelper.TAP_RESET_WINDOW_MS + 50L); ShadowToast.reset();
        for (int t = 1; t <= 4; t++) {
            fakeClockMs.addAndGet(100L); assertFalse(RamblerOfflineDevUnlockHelper.handleSecretTap(app, cb::incrementAndGet));
            assertNull(ShadowToast.getTextOfLatestToast());
        }
        fakeClockMs.addAndGet(100L); assertFalse(RamblerOfflineDevUnlockHelper.handleSecretTap(app, cb::incrementAndGet));
        assertEquals("10 more taps to unlock Offline Voice (5/15)", ShadowToast.getTextOfLatestToast());
        for (int t = 6; t <= 14; t++) { fakeClockMs.addAndGet(100L); assertFalse(RamblerOfflineDevUnlockHelper.handleSecretTap(app, cb::incrementAndGet)); }
        fakeClockMs.addAndGet(100L); assertTrue(RamblerOfflineDevUnlockHelper.handleSecretTap(app, cb::incrementAndGet));
        assertEquals(1, cb.get());
    }

    @Test
    public void disablingDeveloperOptionsRelocksAndRescuesOfflineModeToRamblerPlus() {
        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(true);
        RamblerEnhancementsSettings.writeBanglaKeyboardStandardVoice(app, false);
        for (int t = 1; t <= 15; t++) { fakeClockMs.addAndGet(50L); RamblerOfflineDevUnlockHelper.handleSecretTap(app, null); }
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceAvailable(app));
        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(app, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE));
        assertEquals(RamblerEnhancementsSettings.VOICE_MODE_OFFLINE, RamblerEnhancementsSettings.readVoiceTypingMode(app));
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceMode(app) && RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(-10042));

        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(false);
        assertFalse(RamblerEnhancementsSettings.isOfflineVoiceDevUnlocked(app) || RamblerEnhancementsSettings.isOfflineVoiceAvailable(app)
                || RamblerEnhancementsSettings.isOfflineVoiceMode(app) || RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(-10042));
        assertEquals(RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS, RamblerEnhancementsSettings.readVoiceTypingMode(app));
    }

    @Test
    public void writeVoiceTypingModeSyncsGboardAdvancedAndLegacyPreferences() {
        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(true);
        RamblerEnhancementsSettings.writeBanglaKeyboardStandardVoice(app, false);
        for (int t = 1; t <= 15; t++) { fakeClockMs.addAndGet(50L); RamblerOfflineDevUnlockHelper.handleSecretTap(app, null); }
        SharedPreferences gb = app.getSharedPreferences(RamblerEnhancementsSettings.GBOARD_PATCHES_PREF_FILE, Context.MODE_PRIVATE);

        RamblerEnhancementsSettings.writeVoiceTypingMode(app, RamblerEnhancementsSettings.VOICE_MODE_STANDARD);
        assertFalse(gb.getBoolean("pref_advanced_voice_typing_enabled", true)); assertEquals("advanced", gb.getString("pref_advanced_voice_backend", ""));
        assertFalse(gb.getBoolean("gbpatches_advanced_voice_enabled", true)); assertEquals("advanced", gb.getString("gbpatches_advanced_voice_backend", ""));

        RamblerEnhancementsSettings.writeVoiceTypingMode(app, RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS);
        assertTrue(gb.getBoolean("pref_advanced_voice_typing_enabled", false)); assertEquals("rambler", gb.getString("pref_advanced_voice_backend", ""));
        assertTrue(gb.getBoolean("gbpatches_advanced_voice_enabled", false)); assertEquals("rambler", gb.getString("gbpatches_advanced_voice_backend", ""));

        RamblerEnhancementsSettings.writeVoiceTypingMode(app, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE);
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceMode(app) && gb.getBoolean("pref_advanced_voice_typing_enabled", false));
        assertEquals("rambler", gb.getString("pref_advanced_voice_backend", ""));
    }

    @Test
    public void disabledRowWithSecretTapIgnoresScrollDragsAndUnlocksOnFifteenTaps() {
        LinearLayout container = new LinearLayout(app); container.setOrientation(LinearLayout.VERTICAL);
        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(false);
        LinearLayout card = RamblerUiFactory.addDisabledRowWithSecretTap(app, container, "Offline Voice Studio", "Coming soon", "Coming soon",
                () -> RamblerOfflineDevUnlockHelper.handleSecretTap(app, null));
        assertFalse(card.isEnabled() || card.isClickable() || card.isFocusable()); assertEquals(0.50f, card.getAlpha(), 0.01f);
        for (int i = 0; i < 16; i++) { fakeClockMs.addAndGet(50L); dispatchTap(card, 24f, 24f, 100L + i * 50L); }
        assertFalse(RamblerEnhancementsSettings.isOfflineVoiceAvailable(app)); assertNull(ShadowToast.getTextOfLatestToast());

        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(true);
        fakeClockMs.addAndGet(50L); dispatchDrag(card, 20f, 20f, 20f, 260f, 2_000L);
        assertNull(ShadowToast.getTextOfLatestToast());
        for (int i = 1; i <= 15; i++) { fakeClockMs.addAndGet(50L); dispatchTap(card, 24f, 24f, 3_000L + i * 50L); }
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceAvailable(app));
        assertEquals("Offline Voice unlocked (Developer Preview)", ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void voiceTypingDisabledOfflineRowUnlocksInPlaceAndReenablesPreferenceOnFifteenTaps() {
        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(true);
        LinearLayout root = new LinearLayout(app); root.setOrientation(LinearLayout.VERTICAL);
        for (String[] item : new String[][]{{"Rambler+", "Enhanced Bangla voice typing", "true"},
                {"Standard", "Default Gboard voice typing", "true"}, {"Offline", "Coming soon — on-device voice typing", "false"}}) {
            LinearLayout row = new LinearLayout(app); row.setOrientation(LinearLayout.HORIZONTAL);
            boolean en = Boolean.parseBoolean(item[2]); row.setEnabled(en);
            TextView t = new TextView(app); t.setId(android.R.id.title); t.setText(item[0]);
            TextView s = new TextView(app); s.setId(android.R.id.summary); s.setText(item[1]);
            RadioButton rb = new RadioButton(app); rb.setEnabled(en);
            row.addView(t); row.addView(s); row.addView(rb);
            root.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 120));
        }
        RamblerTestFixtures.layoutAtMost(root, 1080, 1000);
        View offlineRow = root.getChildAt(2); Rect b = new Rect();
        offlineRow.getDrawingRect(b); root.offsetDescendantRectToMyCoords(offlineRow, b);

        RamblerTestFixtures.FakeObfSelectorPref jetson = new RamblerTestFixtures.FakeObfSelectorPref(),
                trad = new RamblerTestFixtures.FakeObfSelectorPref(), off = new RamblerTestFixtures.FakeObfSelectorPref();
        Map<String, Object> prefs = new HashMap<>();
        prefs.put(RamblerOfflineVoiceSelectorRuntime.KEY_JETSON, jetson);
        prefs.put(RamblerOfflineVoiceSelectorRuntime.KEY_TRADITIONAL, trad);
        prefs.put(RamblerOfflineVoiceSelectorRuntime.KEY_OFFLINE, off);
        RamblerOfflineVoiceSelectorRuntime.afterInitializePreferences(new RamblerTestFixtures.FakeVoiceFragment(app, prefs, root));
        ShadowLooper.idleMainLooper();

        assertFalse(off.enabled); assertNull(off.c); assertNull(off.i);
        assertTrue(off.summary.toString().contains("Coming soon"));
        for (int i = 1; i <= 15; i++) { fakeClockMs.addAndGet(50L); dispatchTap(root, b.exactCenterX(), b.exactCenterY(), 5_000L + i * 50L); }
        ShadowLooper.idleMainLooper();
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceAvailable(app) && off.enabled);
        assertNotNull(off.c); assertNotNull(off.i); assertTrue(off.summary.toString().contains("Setup needed"));
        off.c.a();
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceMode(app) && off.checked && !jetson.checked);
    }

    @Test
    public void hexOfflineStudioActivityUnlocksOnFifteenTapsAndCanRelock() {
        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(true);
        Intent in = new Intent(app, RamblerEnhancementsActivity.class).putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, RamblerEnhancementsActivity.SECTION_OFFLINE_VOICE);
        ActivityController<RamblerEnhancementsActivity> ctrl = Robolectric.buildActivity(RamblerEnhancementsActivity.class, in).setup();
        try {
            RamblerEnhancementsActivity act = ctrl.get(); ShadowLooper.idleMainLooper();
            View card = findDisabledCard(act.findViewById(android.R.id.content), "Offline Voice Studio");
            assertNotNull(card);
            for (int i = 1; i <= 15; i++) { fakeClockMs.addAndGet(50L); dispatchTap(card, 12f, 12f, 8_000L + i * 50L); }
            ShadowLooper.idleMainLooper();
            assertTrue(RamblerEnhancementsSettings.isOfflineVoiceAvailable(app));
            assertTrue(RamblerTestFixtures.collectVisibleText(act.findViewById(android.R.id.content)).contains("Lock Offline Voice preview"));
            View lockRow = findClickable(act.findViewById(android.R.id.content), "Lock Offline Voice preview");
            assertNotNull(lockRow); lockRow.performClick(); ShadowLooper.idleMainLooper();
            assertFalse(RamblerEnhancementsSettings.isOfflineVoiceAvailable(app));
            assertNotNull(findDisabledCard(act.findViewById(android.R.id.content), "Offline Voice Studio"));
        } finally { ctrl.pause().stop().destroy(); }
    }

    @Test
    public void directAsrControllerBlocksOnDeviceSherpaWhileOfflineVoiceLocked() {
        InputMethodService ims = Robolectric.buildService(InputMethodService.class).create().get();
        AtomicReference<String> err = new AtomicReference<>();
        boolean started = RamblerDirectAsrController.toggleOrStart(app, ims,
                new RamblerDirectAsrController.Config(RamblerDirectAsrEngine.AsrConfig.forOnDeviceSherpa("sensevoice-int8")),
                new RamblerDirectAsrController.Listener() {
                    @Override public void onListeningStarted() {}
                    @Override public void onAudioLevel(float l) {}
                    @Override public void onTranscribing() {}
                    @Override public void onTranscriptCommitted(String r, String c) {}
                    @Override public void onError(String m) { err.set(m); }
                    @Override public void onStopped() {}
                });
        ShadowLooper.idleMainLooper();
        assertFalse(started); assertEquals("Offline on-device voice is coming soon.", err.get());
    }

    @Test
    public void devBuildFlagUnlocksOfflineVoiceWithoutDeveloperOptionsOrTaps() {
        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(false);
        RamblerDynamicConfig.OFFLINE_VOICE_DEV_BUILD = false;
        assertFalse(RamblerEnhancementsSettings.isOfflineVoiceAvailable(app));

        RamblerDynamicConfig.OFFLINE_VOICE_DEV_BUILD = true;
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceAvailable(app));

        Intent in = new Intent(app, RamblerEnhancementsActivity.class).putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, RamblerEnhancementsActivity.SECTION_OFFLINE_VOICE);
        ActivityController<RamblerEnhancementsActivity> ctrl = Robolectric.buildActivity(RamblerEnhancementsActivity.class, in).setup();
        try {
            String text = RamblerTestFixtures.collectVisibleText(ctrl.get().findViewById(android.R.id.content));
            assertTrue(text.contains("Dev Preview \u00B7 Offline Unlocked"));
            assertTrue(text.contains("Dictation language"));
            assertFalse(text.contains("Run Offline Self-Check"));
            ctrl.get().findViewById(android.R.id.content).findViewWithTag(HexOfflineStudioSection.TAG_ADVANCED_TOGGLE_ROW).performClick();
            ShadowLooper.idleMainLooper();
            String advText = RamblerTestFixtures.collectVisibleText(ctrl.get().findViewById(android.R.id.content));
            assertTrue(advText.contains("Run Offline Self-Check"));
            assertFalse(advText.contains("Lock Offline Voice preview"));
        } finally { ctrl.pause().stop().destroy(); }
    }
}
