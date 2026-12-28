package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.View;
import android.widget.FrameLayout;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public final class RamblerRowMorphTest {
    private final View bar = new View(RuntimeEnvironment.getApplication());
    private final Rect row = new Rect(0, 1000, 1080, 1120);
    private final Rect place = new Rect(20, 2200, 1060, 2340);

    @Test
    public void startsOnTopOfTheRowAndEndsInItsOwnPlace() {
        RectF start = RamblerRowMorph.between(row, place, 0f);
        assertEquals(row.exactCenterX(), start.centerX(), 0.5f);
        assertEquals(row.exactCenterY(), start.centerY(), 0.5f);
        assertTrue(start.width() >= row.width());
        assertEquals(new RectF(place), RamblerRowMorph.between(row, place, 1f));
    }

    @Test
    public void keepsItsProportionsOnTheWay() {
        for (float p = 0f; p <= 1f; p += 0.25f) {
            RectF at = RamblerRowMorph.between(row, place, p);
            assertEquals(place.width() / (float) place.height(), at.width() / at.height(), 0.01f);
        }
    }

    @Test
    public void theKeyboardAndTheBarMoveTogether() {
        Animator keyboard = ValueAnimator.ofInt(0, 100).setDuration(250L);
        RamblerRowMorph.Down down = new RamblerRowMorph.Down(bar);
        down.setFloatValues(0f, 1f);
        down.setDuration(RamblerRowMorph.MOVE_MS);
        AnimatorSet set = new AnimatorSet();
        assertTrue(RamblerRowMorph.playDown(set, keyboard, down));
        assertEquals(RamblerRowMorph.MOVE_MS, keyboard.getDuration());
        assertEquals(RamblerRowMorph.MOVE_MS, set.getTotalDuration());
    }

    @Test
    public void theKeyboardStaysBelowTheBarAndThenLeavesTheScreen() {
        assertEquals(0f, RamblerRowMorph.keyboardProgress(0f, 0.85f), 0.001f);
        assertEquals(1f, RamblerRowMorph.keyboardProgress(1f, 0.85f), 0.001f);
        float last = 0f;
        for (float t = 0.05f; t <= 1f; t += 0.05f) {
            float now = RamblerRowMorph.keyboardProgress(t, 0.85f);
            assertTrue(now >= last);
            last = now;
        }
    }

    @Test
    public void readsHowFarTheKeyboardSlidesWithoutMovingIt() {
        ValueAnimator slide = ValueAnimator.ofInt(1300, 2250);
        slide.addUpdateListener(a -> {
            throw new AssertionError("moved the keyboard");
        });
        assertEquals(950, RamblerRowMorph.travelOf(slide));
        assertEquals(0, RamblerRowMorph.travelOf(new AnimatorSet()));
    }

    @Test
    public void theKeyboardStartsAtTheBarAndRisesGently() {
        assertEquals(0.15f, RamblerRowMorph.riseProgress(0f, 0.15f), 0.001f);
        assertEquals(1f, RamblerRowMorph.riseProgress(1f, 0.15f), 0.001f);
        // One 60 Hz frame in, it has barely left.
        assertTrue(RamblerRowMorph.riseProgress(16f / RamblerRowMorph.RISE_MS, 0.15f) < 0.2f);
    }

    @Test
    public void gboardsOwnSlideKeepsItsSpeed() {
        Animator slide = ValueAnimator.ofFloat(900f, 0f).setDuration(250L);
        RamblerRowMorph.softenRise(ValueAnimator.ofFloat(0f, 1f), slide);
        assertEquals(250L, slide.getDuration());
    }

    @Test
    public void theBarWaitsForTheRowAndArrivesWithIt() {
        // The row ends at 1000 and the bar starts at 2200.
        assertEquals(0f, RamblerRowMorph.rideProgress(2200f, 2600f, 1600f), 0f);
        assertEquals(0.5f, RamblerRowMorph.rideProgress(2200f, 1600f, 600f), 0.001f);
        assertEquals(1f, RamblerRowMorph.rideProgress(2200f, 1000f, 0f), 0f);
    }

    @Test
    public void raisesTheHolderNextToTheKeyboardPicture() {
        FrameLayout layer = new FrameLayout(RuntimeEnvironment.getApplication());
        FrameLayout holder = new FrameLayout(RuntimeEnvironment.getApplication());
        FrameLayout inner = new FrameLayout(RuntimeEnvironment.getApplication());
        inner.addView(bar);
        holder.addView(inner);
        layer.addView(holder);
        layer.layout(0, 0, 1080, 2400);
        holder.layout(0, 0, 1080, 2400);
        inner.layout(0, 0, 1080, 140);
        bar.layout(0, 0, 1080, 140);
        assertNull(RamblerRowMorph.holderOf(bar));
        layer.addView(new View(RuntimeEnvironment.getApplication()));
        assertSame(holder, RamblerRowMorph.holderOf(bar));
    }

    @Test
    public void leavesOtherAnimationsAndViewsAlone() {
        Animator other = ValueAnimator.ofInt(0, 100);
        assertFalse(RamblerRowMorph.playDown(new AnimatorSet(), other, other));
        assertNull(RamblerRowMorph.down(bar));
        assertNull(RamblerRowMorph.up(bar, 110L));
        assertFalse(RamblerRowMorph.isMoving());
    }
}
