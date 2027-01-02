package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;
import org.robolectric.shadows.ShadowChoreographer;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Touching the quick actions bar while its timer runs. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public class RamblerActionBarTouchTest {
    private final List<String> tapped = new ArrayList<>();
    private LinearLayout holder;
    private View chip;
    private long downTime;

    @Before
    public void setUp() {
        clear();
        // Otherwise the first idle() plays the whole timer line and closes the bar.
        ShadowChoreographer.setPaused(true);
        ShadowChoreographer.setFrameDelay(Duration.ofMillis(16));
        RamblerEnhancementsSettings.writePostActionBarCountdown(
                RuntimeEnvironment.getApplication(), true);
        RamblerEnhancementsSettings.writePostActionChipsAutoTimeoutSeconds(
                RuntimeEnvironment.getApplication(), 10);
        holder = RamblerChangesViewTest.keyboard();
        RamblerPostDictationUndoChip.showActionBar(
                holder.getContext(),
                Arrays.asList(
                        new RamblerPostDictationUndoChip.ChipItem(
                                "polish", "Polish", "helo", "Hello", false, false),
                        new RamblerPostDictationUndoChip.ChipItem("shorten", "Shorten")),
                "polish", null, true, null, tapped::add, null);
        wait(50); // One frame, as a waiting layout holds back everything else.
        RamblerChangesViewTest.layout(holder);
        chip = findText(holder, "Shorten");
    }

    @After
    public void tearDown() {
        clear();
        ShadowChoreographer.setPaused(false);
        ShadowChoreographer.setFrameDelay(Duration.ofMillis(1));
    }

    private static void clear() {
        RamblerPostDictationUndoChip.clearForTesting();
        RamblerWidgetThemeHelper.clearForTesting();
        RamblerEnhancementsSettings.preferencesOrNull(
                RuntimeEnvironment.getApplication()).edit().clear().commit();
    }

    @Test
    public void touchingTheBarOnlyPausesTheTimer() {
        wait(2_000);
        touch(MotionEvent.ACTION_DOWN, 0, 0);
        wait(20_000);
        assertTrue("stays while touched", RamblerPostDictationUndoChip.isShowing());
        touch(MotionEvent.ACTION_MOVE, 30, 0);
        touch(MotionEvent.ACTION_CANCEL, 30, 0);
        wait(7_000);
        assertTrue("8 of 10 seconds were left", RamblerPostDictationUndoChip.isShowing());
        wait(1_500);
        assertFalse(RamblerPostDictationUndoChip.isShowing());
    }

    @Test
    public void swipingDownFromAButtonClosesTheBarWithoutPressingIt() {
        touch(MotionEvent.ACTION_DOWN, 0, 0);
        touch(MotionEvent.ACTION_MOVE, 2, 15);
        touch(MotionEvent.ACTION_MOVE, 4, 60);
        touch(MotionEvent.ACTION_UP, 4, 60);
        wait(1_000);
        assertFalse(RamblerPostDictationUndoChip.isShowing());
        assertEquals(Collections.emptyList(), tapped);
    }

    @Test
    public void tappingAButtonStillWorks() {
        touch(MotionEvent.ACTION_DOWN, 0, 0);
        touch(MotionEvent.ACTION_UP, 0, 0);
        wait(100);
        assertEquals(Collections.singletonList("shorten"), tapped);
    }

    private void touch(int action, float dx, float dy) {
        if (action == MotionEvent.ACTION_DOWN) {
            downTime = SystemClock.uptimeMillis();
        }
        View scroll = (View) chip.getParent().getParent();
        MotionEvent event = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(), action,
                chip.getLeft() - scroll.getScrollX() + chip.getWidth() / 2f + dx,
                chip.getTop() + chip.getHeight() / 2f + dy, 0);
        scroll.dispatchTouchEvent(event);
        event.recycle();
    }

    private static void wait(int ms) {
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms));
    }

    private static View findText(View view, String text) {
        if (view instanceof TextView && text.contentEquals(((TextView) view).getText())) {
            return view;
        }
        if (view instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
                View found = findText(((ViewGroup) view).getChildAt(i), text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
