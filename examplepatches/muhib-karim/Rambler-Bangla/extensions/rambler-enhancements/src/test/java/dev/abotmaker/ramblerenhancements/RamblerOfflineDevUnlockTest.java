/*
 * Unit tests for hidden 15-tap Developer Options unlock & Gboard Voice Mode sync.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Rect;
import android.inputmethodservice.InputMethodService;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerOfflineDevUnlockTest {
    private Application app;
    private AtomicLong fakeClockMs;

    public interface FakeSelectorCallback {
        void a();
    }

    public static class FakeObfuscatedSelectorPref {
        public String t;
        public CharSequence summary;
        public boolean enabled = true;
        public boolean checked;
        public View.OnClickListener i;
        public FakeSelectorCallback c;

        public void n(CharSequence s) {
            this.summary = s;
        }

        public void L(boolean v) {
            this.enabled = v;
        }

        public void k(boolean v) {
            this.checked = v;
        }

        public void an(View.OnClickListener listener) {
            this.i = listener;
        }
    }

    public static final class FakeVoiceFragment {
        private final Context context;
        private final Map<String, Object> prefs;
        private final View rootView;

        FakeVoiceFragment(Context context, Map<String, Object> prefs, View rootView) {
            this.context = context;
            this.prefs = prefs;
            this.rootView = rootView;
        }

        public Context getContext() {
            return context;
        }

        public View getView() {
            return rootView;
        }

        public Object d(CharSequence key) {
            return key == null ? null : prefs.get(key.toString());
        }
    }

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        fakeClockMs = new AtomicLong(1_000L);
        RamblerOfflineDevUnlockHelper.setClockForTesting(fakeClockMs::get);
        RamblerOfflineDevUnlockHelper.resetTapStateForTesting();
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(null);
        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(null);
        RamblerFlagRuntime.seedApplicationContext(app);
        RamblerOfflineVoiceSelectorRuntime.resetVoiceIconStateForTesting();
        clearAllPreferences();
        ShadowToast.reset();
    }

    @After
    public void tearDown() {
        RamblerOfflineDevUnlockHelper.resetTapStateForTesting();
        RamblerOfflineDevUnlockHelper.setClockForTesting(null);
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(null);
        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(null);
        RamblerOfflineVoiceSelectorRuntime.resetVoiceIconStateForTesting();
        RamblerFlagRuntime.clearForTesting();
        clearAllPreferences();
        ShadowToast.reset();
    }

    private void clearAllPreferences() {
        for (SharedPreferences p : new SharedPreferences[] {
                RamblerEnhancementsSettings.preferencesOrNull(app),
                RamblerEnhancementsSettings.defaultPreferencesOrNull(app),
                app.getSharedPreferences(
                        RamblerEnhancementsSettings.GBOARD_PATCHES_PREF_FILE, Context.MODE_PRIVATE)
        }) {
            if (p != null) {
                p.edit().clear().commit();
            }
        }
    }

    private static void dispatchTap(View target, float x, float y, long downTimeMs) {
        MotionEvent down = MotionEvent.obtain(downTimeMs, downTimeMs, MotionEvent.ACTION_DOWN, x, y, 0);
        MotionEvent up = MotionEvent.obtain(downTimeMs, downTimeMs + 25L, MotionEvent.ACTION_UP, x, y, 0);
        try {
            target.dispatchTouchEvent(down);
            target.dispatchTouchEvent(up);
        } finally {
            down.recycle();
            up.recycle();
        }
    }

    private static void dispatchDrag(View target, float x1, float y1, float x2, float y2, long downTimeMs) {
        MotionEvent down = MotionEvent.obtain(downTimeMs, downTimeMs, MotionEvent.ACTION_DOWN, x1, y1, 0);
        MotionEvent move = MotionEvent.obtain(downTimeMs, downTimeMs + 15L, MotionEvent.ACTION_MOVE, x2, y2, 0);
        MotionEvent up = MotionEvent.obtain(downTimeMs, downTimeMs + 30L, MotionEvent.ACTION_UP, x2, y2, 0);
        try {
            target.dispatchTouchEvent(down);
            target.dispatchTouchEvent(move);
            target.dispatchTouchEvent(up);
        } finally {
            down.recycle();
            move.recycle();
            up.recycle();
        }
    }

    private static View findDisabledCardContaining(View root, String textNeedle) {
        if (root == null) return null;
        if (!root.isEnabled() && collectAllText(root).contains(textNeedle)) {
            return root;
        }
        if (root instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                View hit = findDisabledCardContaining(vg.getChildAt(i), textNeedle);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static View findClickableViewContaining(View root, String textNeedle) {
        if (root == null) return null;
        if (root instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                View hit = findClickableViewContaining(vg.getChildAt(i), textNeedle);
                if (hit != null) return hit;
            }
        }
        if (root.isClickable() && collectAllText(root).contains(textNeedle)) {
            return root;
        }
        return null;
    }

    private static String collectAllText(View view) {
        if (view == null || view.getVisibility() != View.VISIBLE) return "";
        if (view instanceof TextView tv) {
            CharSequence t = tv.getText();
            return t == null ? "" : t.toString();
        }
        StringBuilder sb = new StringBuilder();
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                String childText = collectAllText(vg.getChildAt(i));
                if (!childText.isEmpty()) {
                    if (sb.length() > 0) sb.append('\n');
                    sb.append(childText);
                }
            }
        }
        return sb.toString();
    }

    @Test
    public void developerOptionsOffPreventsUnlockAndShowsNoToast() {
        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(false);
        AtomicInteger callbacks = new AtomicInteger();

        for (int tap = 1; tap <= 20; tap++) {
            fakeClockMs.addAndGet(100L);
            assertFalse(RamblerOfflineDevUnlockHelper.handleSecretTap(app, callbacks::incrementAndGet));
            assertNull(ShadowToast.getTextOfLatestToast());
        }

        assertEquals(0, callbacks.get());
        assertFalse(RamblerEnhancementsSettings.isOfflineVoiceDevUnlocked(app));
        assertFalse(RamblerEnhancementsSettings.isOfflineVoiceAvailable(app));
    }

    @Test
    public void fifteenTapSequenceSilentUntilFiveShowsCountdownAndUnlocksOnFifteen() {
        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(true);
        AtomicInteger callbacks = new AtomicInteger();

        for (int tap = 1; tap <= 4; tap++) {
            fakeClockMs.addAndGet(100L);
            assertFalse(RamblerOfflineDevUnlockHelper.handleSecretTap(app, callbacks::incrementAndGet));
            assertNull("Taps 1-4 must stay silent", ShadowToast.getTextOfLatestToast());
        }

        for (int tap = 5; tap <= 14; tap++) {
            fakeClockMs.addAndGet(100L);
            assertFalse(RamblerOfflineDevUnlockHelper.handleSecretTap(app, callbacks::incrementAndGet));
            int remaining = 15 - tap;
            String expected = remaining == 1
                    ? "1 more tap to unlock Offline Voice (14/15)"
                    : remaining + " more taps to unlock Offline Voice (" + tap + "/15)";
            assertEquals(expected, ShadowToast.getTextOfLatestToast());
        }

        fakeClockMs.addAndGet(100L);
        assertTrue(RamblerOfflineDevUnlockHelper.handleSecretTap(app, callbacks::incrementAndGet));
        assertEquals(1, callbacks.get());
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceDevUnlocked(app));
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceAvailable(app));
        assertEquals("Offline Voice unlocked (Developer Preview)", ShadowToast.getTextOfLatestToast());

        // Already unlocked -> further secret taps are a no-op
        assertFalse(RamblerOfflineDevUnlockHelper.handleSecretTap(app, callbacks::incrementAndGet));
        assertEquals(1, callbacks.get());
    }

    @Test
    public void tapTimeoutOverThreeSecondsResetsProgress() {
        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(true);
        AtomicInteger callbacks = new AtomicInteger();

        for (int tap = 1; tap <= 6; tap++) {
            fakeClockMs.addAndGet(100L);
            assertFalse(RamblerOfflineDevUnlockHelper.handleSecretTap(app, callbacks::incrementAndGet));
        }
        assertEquals("9 more taps to unlock Offline Voice (6/15)", ShadowToast.getTextOfLatestToast());

        // Exceed 3,000ms reset window
        fakeClockMs.addAndGet(RamblerOfflineDevUnlockHelper.TAP_RESET_WINDOW_MS + 50L);
        ShadowToast.reset();

        for (int tap = 1; tap <= 4; tap++) {
            fakeClockMs.addAndGet(100L);
            assertFalse(RamblerOfflineDevUnlockHelper.handleSecretTap(app, callbacks::incrementAndGet));
            assertNull("Reset streak must stay silent through tap 4", ShadowToast.getTextOfLatestToast());
        }

        fakeClockMs.addAndGet(100L);
        assertFalse(RamblerOfflineDevUnlockHelper.handleSecretTap(app, callbacks::incrementAndGet));
        assertEquals("10 more taps to unlock Offline Voice (5/15)", ShadowToast.getTextOfLatestToast());

        for (int tap = 6; tap <= 14; tap++) {
            fakeClockMs.addAndGet(100L);
            assertFalse(RamblerOfflineDevUnlockHelper.handleSecretTap(app, callbacks::incrementAndGet));
        }
        fakeClockMs.addAndGet(100L);
        assertTrue(RamblerOfflineDevUnlockHelper.handleSecretTap(app, callbacks::incrementAndGet));
        assertEquals(1, callbacks.get());
    }

    @Test
    public void disablingDeveloperOptionsRelocksAndRescuesOfflineModeToRamblerPlus() {
        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(true);
        for (int tap = 1; tap <= 15; tap++) {
            fakeClockMs.addAndGet(50L);
            RamblerOfflineDevUnlockHelper.handleSecretTap(app, null);
        }
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceAvailable(app));

        assertTrue(RamblerEnhancementsSettings.writeVoiceTypingMode(
                app, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE));
        assertEquals(
                RamblerEnhancementsSettings.VOICE_MODE_OFFLINE,
                RamblerEnhancementsSettings.readVoiceTypingMode(app));
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceMode(app));
        assertTrue(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(-10042));

        // Disabling Android Developer Options relocks immediately and rescues active mode.
        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(false);
        assertFalse(RamblerEnhancementsSettings.isOfflineVoiceDevUnlocked(app));
        assertFalse(RamblerEnhancementsSettings.isOfflineVoiceAvailable(app));
        assertFalse(RamblerEnhancementsSettings.isOfflineVoiceMode(app));
        assertEquals(
                RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS,
                RamblerEnhancementsSettings.readVoiceTypingMode(app));
        assertFalse(RamblerOfflineVoiceSelectorRuntime.maybeInterceptVoiceKeyCode(-10042));
    }

    @Test
    public void writeVoiceTypingModeSyncsGboardAdvancedAndLegacyPreferences() {
        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(true);
        for (int tap = 1; tap <= 15; tap++) {
            fakeClockMs.addAndGet(50L);
            RamblerOfflineDevUnlockHelper.handleSecretTap(app, null);
        }

        SharedPreferences gb = app.getSharedPreferences(
                RamblerEnhancementsSettings.GBOARD_PATCHES_PREF_FILE, Context.MODE_PRIVATE);

        RamblerEnhancementsSettings.writeVoiceTypingMode(app, RamblerEnhancementsSettings.VOICE_MODE_STANDARD);
        assertFalse(gb.getBoolean("pref_advanced_voice_typing_enabled", true));
        assertEquals("advanced", gb.getString("pref_advanced_voice_backend", ""));
        assertFalse(gb.getBoolean("gbpatches_advanced_voice_enabled", true));
        assertEquals("advanced", gb.getString("gbpatches_advanced_voice_backend", ""));

        RamblerEnhancementsSettings.writeVoiceTypingMode(app, RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS);
        assertTrue(gb.getBoolean("pref_advanced_voice_typing_enabled", false));
        assertEquals("rambler", gb.getString("pref_advanced_voice_backend", ""));
        assertTrue(gb.getBoolean("gbpatches_advanced_voice_enabled", false));
        assertEquals("rambler", gb.getString("gbpatches_advanced_voice_backend", ""));

        RamblerEnhancementsSettings.writeVoiceTypingMode(app, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE);
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceMode(app));
        assertTrue(gb.getBoolean("pref_advanced_voice_typing_enabled", false));
        assertEquals("rambler", gb.getString("pref_advanced_voice_backend", ""));
    }

    @Test
    public void disabledRowWithSecretTapIgnoresScrollDragsAndUnlocksOnFifteenTaps() {
        LinearLayout container = new LinearLayout(app);
        container.setOrientation(LinearLayout.VERTICAL);

        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(false);
        LinearLayout card = RamblerUiFactory.addDisabledRowWithSecretTap(
                app,
                container,
                "Offline Voice Studio",
                "Coming soon",
                "Coming soon",
                () -> RamblerOfflineDevUnlockHelper.handleSecretTap(app, null));

        assertFalse(card.isEnabled());
        assertFalse(card.isClickable());
        assertFalse(card.isFocusable());
        assertEquals(0.50f, card.getAlpha(), 0.01f);

        for (int i = 0; i < 16; i++) {
            fakeClockMs.addAndGet(50L);
            dispatchTap(card, 24f, 24f, 100L + i * 50L);
        }
        assertFalse(RamblerEnhancementsSettings.isOfflineVoiceAvailable(app));
        assertNull(ShadowToast.getTextOfLatestToast());

        // Turn Developer Options ON, verify drag beyond slop does not unlock, then 15 taps unlock
        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(true);
        fakeClockMs.addAndGet(50L);
        dispatchDrag(card, 20f, 20f, 20f, 260f, 2_000L);
        assertNull(ShadowToast.getTextOfLatestToast());

        for (int i = 1; i <= 15; i++) {
            fakeClockMs.addAndGet(50L);
            dispatchTap(card, 24f, 24f, 3_000L + i * 50L);
        }
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceAvailable(app));
        assertEquals("Offline Voice unlocked (Developer Preview)", ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void voiceTypingDisabledOfflineRowUnlocksInPlaceAndReenablesPreferenceOnFifteenTaps() {
        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(true);

        LinearLayout root = new LinearLayout(app);
        root.setOrientation(LinearLayout.VERTICAL);

        for (String[] item : new String[][] {
                {"Rambler+", "Enhanced Bangla voice typing", "true"},
                {"Standard", "Default Gboard voice typing", "true"},
                {"Offline", "Coming soon — on-device voice typing", "false"}
        }) {
            LinearLayout row = new LinearLayout(app);
            row.setOrientation(LinearLayout.HORIZONTAL);
            boolean en = Boolean.parseBoolean(item[2]);
            row.setEnabled(en);
            TextView title = new TextView(app);
            title.setId(android.R.id.title);
            title.setText(item[0]);
            TextView summary = new TextView(app);
            summary.setId(android.R.id.summary);
            summary.setText(item[1]);
            RadioButton rb = new RadioButton(app);
            rb.setEnabled(en);
            row.addView(title);
            row.addView(summary);
            row.addView(rb);
            root.addView(row, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 120));
        }

        root.measure(
                View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.AT_MOST));
        root.layout(0, 0, 1080, root.getMeasuredHeight());

        View offlineRow = root.getChildAt(2);
        Rect offlineBounds = new Rect();
        offlineRow.getDrawingRect(offlineBounds);
        root.offsetDescendantRectToMyCoords(offlineRow, offlineBounds);

        FakeObfuscatedSelectorPref jetson = new FakeObfuscatedSelectorPref();
        FakeObfuscatedSelectorPref traditional = new FakeObfuscatedSelectorPref();
        FakeObfuscatedSelectorPref offline = new FakeObfuscatedSelectorPref();
        Map<String, Object> prefs = new HashMap<>();
        prefs.put(RamblerOfflineVoiceSelectorRuntime.KEY_JETSON, jetson);
        prefs.put(RamblerOfflineVoiceSelectorRuntime.KEY_TRADITIONAL, traditional);
        prefs.put(RamblerOfflineVoiceSelectorRuntime.KEY_OFFLINE, offline);
        FakeVoiceFragment fragment = new FakeVoiceFragment(app, prefs, root);

        RamblerOfflineVoiceSelectorRuntime.afterInitializePreferences(fragment);
        ShadowLooper.idleMainLooper();

        assertFalse(offline.enabled);
        assertNull(offline.c);
        assertNull(offline.i);
        assertTrue(offline.summary.toString().contains("Coming soon"));

        float x = offlineBounds.exactCenterX();
        float y = offlineBounds.exactCenterY();
        for (int i = 1; i <= 15; i++) {
            fakeClockMs.addAndGet(50L);
            dispatchTap(root, x, y, 5_000L + i * 50L);
        }
        ShadowLooper.idleMainLooper();

        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceAvailable(app));
        assertTrue("Offline preference must re-enable live on tap 15", offline.enabled);
        assertNotNull("Offline selector delegate must be installed on unlock", offline.c);
        assertNotNull("Offline gear listener must be installed on unlock", offline.i);
        assertTrue(offline.summary.toString().contains("On-device"));

        offline.c.a();
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceMode(app));
        assertTrue(offline.checked);
        assertFalse(jetson.checked);
    }

    @Test
    public void hexOfflineStudioActivityUnlocksOnFifteenTapsAndCanRelock() {
        RamblerEnhancementsSettings.setDeveloperOptionsEnabledForTesting(true);
        Intent intent = new Intent(app, RamblerEnhancementsActivity.class)
                .putExtra(RamblerEnhancementsActivity.EXTRA_SECTION,
                        RamblerEnhancementsActivity.SECTION_OFFLINE_VOICE);
        ActivityController<RamblerEnhancementsActivity> ctrl =
                Robolectric.buildActivity(RamblerEnhancementsActivity.class, intent).setup();
        try {
            RamblerEnhancementsActivity act = ctrl.get();
            ShadowLooper.idleMainLooper();
            View root = act.findViewById(android.R.id.content);
            View disabledCard = findDisabledCardContaining(root, "Offline Voice Studio");
            assertNotNull("Expected disabled Offline Voice Studio card when locked", disabledCard);

            for (int i = 1; i <= 15; i++) {
                fakeClockMs.addAndGet(50L);
                dispatchTap(disabledCard, 12f, 12f, 8_000L + i * 50L);
            }
            ShadowLooper.idleMainLooper();

            assertTrue(RamblerEnhancementsSettings.isOfflineVoiceAvailable(app));
            String unlockedText = collectAllText(act.findViewById(android.R.id.content));
            assertTrue(unlockedText.contains("Lock Offline Voice preview"));

            View lockRow = findClickableViewContaining(
                    act.findViewById(android.R.id.content), "Lock Offline Voice preview");
            assertNotNull(lockRow);
            lockRow.performClick();
            ShadowLooper.idleMainLooper();

            assertFalse(RamblerEnhancementsSettings.isOfflineVoiceAvailable(app));
            assertNotNull(findDisabledCardContaining(
                    act.findViewById(android.R.id.content), "Offline Voice Studio"));
        } finally {
            ctrl.pause().stop().destroy();
        }
    }

    @Test
    public void directAsrControllerBlocksOnDeviceSherpaWhileOfflineVoiceLocked() {
        InputMethodService ims = Robolectric.buildService(InputMethodService.class).create().get();
        AtomicReference<String> errorRef = new AtomicReference<>();
        RamblerDirectAsrController.Config cfg = new RamblerDirectAsrController.Config(
                RamblerDirectAsrEngine.AsrConfig.forOnDeviceSherpa("sensevoice-int8"));

        boolean started = RamblerDirectAsrController.toggleOrStart(
                app,
                ims,
                cfg,
                new RamblerDirectAsrController.Listener() {
                    @Override public void onListeningStarted() {}
                    @Override public void onAudioLevel(float level) {}
                    @Override public void onTranscribing() {}
                    @Override public void onTranscriptCommitted(String raw, String committed) {}
                    @Override public void onError(String message) { errorRef.set(message); }
                    @Override public void onStopped() {}
                });
        ShadowLooper.idleMainLooper();

        assertFalse(started);
        assertEquals("Offline on-device voice is coming soon.", errorRef.get());
    }
}
