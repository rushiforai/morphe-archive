package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowChoreographer;

import java.io.File;
import java.io.RandomAccessFile;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/** The bar of an offline dictation on a made-up toolbar and small bar. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "en-rUS-w453dp-h900dp-night-xxhdpi")
public class RamblerTinyAsrBarTest {
    private static final float D = 3f;

    private Activity activity;
    private FrameLayout root;
    private LinearLayout header;
    private View firstKey;
    private boolean savedMinimize;
    private boolean savedPause;
    private final List<Boolean> switches = new ArrayList<Boolean>();
    private final List<String> unavailable = new ArrayList<String>();

    @Before
    public void setUp() {
        // The wave asks for a new frame with each one it draws.
        ShadowChoreographer.setPaused(true);
        ShadowChoreographer.setFrameDelay(Duration.ofMillis(16));
        savedMinimize = RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON;
        savedPause = RamblerDynamicConfig.FEATURE_PAUSE_RESUME;
        RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON = true;
        RamblerDynamicConfig.FEATURE_PAUSE_RESUME = true;
        RamblerPauseButton.accessoryModeToggleOverrideForTesting = switches::add;

        activity = Robolectric.buildActivity(Activity.class).setup().get();
        root = new FrameLayout(activity);
        activity.setContentView(root);
        header = new LinearLayout(activity);
        firstKey = new View(activity);
        firstKey.setAlpha(0.8f);
        header.addView(firstKey, new LinearLayout.LayoutParams(px(48), -1));
        header.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));
        FrameLayout mic = new FrameLayout(activity);
        View circle = new View(activity);
        circle.setTag(".background-icon.for-mic");
        mic.addView(circle, new FrameLayout.LayoutParams(px(36), px(36), Gravity.CENTER));
        header.addView(mic, new LinearLayout.LayoutParams(px(48), -1));
        root.addView(header, new FrameLayout.LayoutParams(-1, px(44), Gravity.BOTTOM));
        pass(100);
        RamblerPostDictationUndoChip.rememberFallbackHost(header);
    }

    @After
    public void tearDown() {
        RamblerTinyAsrBar.dismiss();
        // Or the next test would find this toolbar.
        root.removeAllViews();
        RamblerPauseButton.accessoryModeToggleOverrideForTesting = null;
        RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON = savedMinimize;
        RamblerDynamicConfig.FEATURE_PAUSE_RESUME = savedPause;
        ShadowChoreographer.setPaused(false);
    }

    private static int px(float dp) {
        return Math.round(dp * D);
    }

    private void pass(long ms) {
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms));
        root.getViewTreeObserver().dispatchOnPreDraw();
    }

    private void listen() {
        RamblerTinyAsrBar.showListening(activity, () -> unavailable.add("none"));
        pass(50);
    }

    private ViewGroup bar() {
        return activity.getWindow().getDecorView().findViewWithTag(RamblerTinyAsrBar.BAR_TAG);
    }

    private View button(String description) {
        ViewGroup bar = bar();
        for (int i = 0; bar != null && i < bar.getChildCount(); i++) {
            View child = bar.getChildAt(i);
            if (description.contentEquals(String.valueOf(child.getContentDescription()))) {
                return child;
            }
        }
        return null;
    }

    private static float middle(View view) {
        return (view.getLeft() + view.getRight()) / 2f / D;
    }

    @Test
    public void buttonsSitWhereRamblersDo() {
        listen();
        assertEquals(24f, middle(button("Minimize keyboard")), 0.7f);
        assertEquals(70f, middle(button("Cancel dictation")), 0.7f);
        View pause = button(RamblerText.get(activity, R.string.rambler_pause_btn_cd));
        assertEquals(453f - 70f, middle(pause), 0.7f);
        assertEquals(453f - 24f,
                middle(button(RamblerText.get(activity, R.string.rambler_pause_done_cd))), 0.7f);
    }

    @Test
    public void withoutMinimizeTheCancelButtonTakesItsPlace() {
        RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON = false;
        listen();
        assertNull(button("Minimize keyboard"));
        assertEquals(24f, middle(button("Cancel dictation")), 0.7f);
    }

    @Test
    public void onlyAutomaticShowsThatThePhoneListens() {
        try {
            RamblerEnhancementsSettings.writeVoiceEngine(activity, "local");
            listen();
            assertNull(button("On this phone"));
            RamblerTinyAsrBar.dismiss();

            RamblerEnhancementsSettings.writeVoiceEngine(activity, "auto");
            listen();
            View sign = button("On this phone");
            assertTrue(sign.getLeft() / D > middle(button("Cancel dictation")) + 7f);
            assertEquals(View.VISIBLE, sign.getVisibility());
            assertEquals(70f, middle(button("Cancel dictation")), 0.7f);
            RamblerTinyAsrBar.showPaused(activity, 1_000L, "");
            pass(20);
            assertEquals(View.VISIBLE, button("On this phone").getVisibility());
        } finally {
            RamblerEnhancementsSettings.preferencesOrNull(activity).edit().clear().commit();
        }
    }

    private void speakEnglishAndHindi() throws Exception {
        RamblerTinyAsrModels.modelsDir(activity).mkdirs();
        for (String id : new String[]{"en-es-it-pt", "hi-mr-ur"}) {
            write(RamblerTinyAsrModels.packFile(activity, RamblerTinyAsrModels.findPackById(id)));
        }
        write(RamblerTinyAsrModels.vadFile(activity));
        RamblerTinyAsrModels.pickLanguages(activity, List.of("en", "hi"));
    }

    private static void write(File file) throws Exception {
        try (RandomAccessFile f = new RandomAccessFile(file, "rw")) {
            f.setLength(2_000_000);
        }
    }

    private void forgetLanguages() {
        for (File file : RamblerTinyAsrModels.modelsDir(activity).listFiles()) {
            file.delete();
        }
        RamblerEnhancementsSettings.preferencesOrNull(activity).edit().clear().commit();
    }

    @Test
    public void theLanguageButtonOnlyShowsWithSeveralLanguages() throws Exception {
        try {
            listen();
            assertNull(button("Language: English. Tap to switch."));
            RamblerTinyAsrBar.dismiss();

            speakEnglishAndHindi();
            listen();
            TextView button = (TextView) button("Language: English. Tap to switch.");
            assertEquals("EN", button.getText().toString());
            assertTrue(button.getWidth() >= px(44) && button.getHeight() >= px(44));
            assertTrue(button.getLeft() / D > middle(button("Cancel dictation")) + 9f);
            int left = button.getLeft();
            int width = button.getWidth();

            RamblerTinyAsrModels.useLanguage(activity, "hi", "en-US");
            RamblerTinyAsrBar.onLanguageChanged();
            pass(200);
            assertEquals("HI", button.getText().toString());
            assertEquals(left, button.getLeft());
            assertEquals(width, button.getWidth());

            RamblerTinyAsrBar.showFinishing(activity);
            pass(20);
            assertFalse(button.isEnabled());
            RamblerTinyAsrBar.showPaused(activity, 1_000L, "");
            pass(20);
            assertTrue(button.isEnabled());
            assertEquals(1f, button.getAlpha(), 0f);
        } finally {
            forgetLanguages();
        }
    }

    @Test
    @Config(qualifiers = "en-rUS-w360dp-h800dp-night-xxhdpi")
    public void onANarrowScreenTheLanguageMattersMoreThanThePhoneSign() throws Exception {
        try {
            speakEnglishAndHindi();
            RamblerEnhancementsSettings.writeVoiceEngine(activity, "auto");
            header.getLayoutParams().width = px(290);
            header.requestLayout();
            pass(50);
            listen();
            assertNotNull(button("Language: English. Tap to switch."));
            assertNull(button("On this phone"));
        } finally {
            forgetLanguages();
        }
    }

    @Test
    public void theToolbarIsHiddenMeanwhileAndComesBackAsItWas() {
        listen();
        assertEquals(0f, firstKey.getAlpha(), 0f);
        RamblerTinyAsrBar.dismiss();
        pass(50);
        assertNull(bar());
        assertEquals(0.8f, firstKey.getAlpha(), 0.001f);
    }

    @Test
    public void theBarFadesOutOnceTheTextIsIn() {
        listen();
        RamblerTinyAsrBar.finish();
        assertNotNull(bar());
        pass(RamblerWaveformRuntime.BarWave.EXIT_MS + 20);
        assertNull(bar());
        assertEquals(0.8f, firstKey.getAlpha(), 0.001f);
    }

    @Test
    public void aNewDictationDuringTheFadeKeepsItsBar() {
        listen();
        RamblerTinyAsrBar.finish();
        listen();
        pass(400);
        assertNotNull(bar());
        assertEquals(0f, firstKey.getAlpha(), 0f);
    }

    @Test
    public void minimizingMovesTheBarToTheSmallOneAndBack() {
        listen();
        button("Minimize keyboard").performClick();
        assertEquals(List.of(true), switches);
        assertTrue(RamblerTinyAsrBar.isSwitchingSize());

        header.setVisibility(View.GONE);
        FrameLayout small = new FrameLayout(activity);
        View stock = new View(activity);
        small.addView(stock, new FrameLayout.LayoutParams(px(40), px(40)));
        root.addView(small, new FrameLayout.LayoutParams(px(260), px(48), Gravity.TOP));
        pass(50);
        RamblerTinyAsrBar.onSmallBarLayout(small);
        assertEquals(small, bar().getParent());
        assertEquals(small.getWidth(), bar().getWidth());
        pass(16);
        assertEquals(0f, stock.getAlpha(), 0f);

        // Gboard handles touches on the small bar before its views get them.
        View expand = button("Show full keyboard");
        assertNotNull(expand);
        touch(small, MotionEvent.ACTION_DOWN, expand);
        touch(small, MotionEvent.ACTION_UP, expand);
        pass(20);
        assertEquals(List.of(true, false), switches);

        root.removeView(small);
        header.setVisibility(View.VISIBLE);
        pass(1500);
        assertNotNull(button("Minimize keyboard"));
        assertEquals(1f, stock.getAlpha(), 0f);
        assertTrue(unavailable.isEmpty());
    }

    @Test
    public void theFullBarComesBackIfGboardDoesNotMinimize() {
        listen();
        button("Minimize keyboard").performClick();
        pass(1000);
        assertNotNull(button("Minimize keyboard"));
        assertTrue(unavailable.isEmpty());
    }

    @Test
    public void touchesOnTheSmallBarStayWithGboardWithoutADictation() {
        FrameLayout small = new FrameLayout(activity);
        root.addView(small, new FrameLayout.LayoutParams(px(260), px(48), Gravity.TOP));
        pass(50);
        RamblerTinyAsrBar.onSmallBarLayout(small);
        assertNull(bar());
        assertFalse(RamblerTinyAsrBar.dispatchTouchEvent(small, MotionEvent.obtain(
                0L, 0L, MotionEvent.ACTION_DOWN, 5f, 5f, 0)));
    }

    private static void touch(FrameLayout small, int action, View target) {
        long now = SystemClock.uptimeMillis();
        MotionEvent event = MotionEvent.obtain(now, now, action,
                target.getLeft() + target.getWidth() / 2f,
                target.getTop() + target.getHeight() / 2f, 0);
        assertTrue(RamblerTinyAsrBar.dispatchTouchEvent(small, event));
        event.recycle();
    }
}
