package io.github.sabopura.violatv.ui;

import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.util.DisplayMetrics;

import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

public class ToggleTest {
    @Test
    public void toggleReversesFromItsCurrentPositionAndRespectsDisabledMotion() {
        Context context = mock(Context.class);
        Resources resources = mock(Resources.class);
        when(context.getResources()).thenReturn(resources);
        when(resources.getConfiguration()).thenReturn(new android.content.res.Configuration());
        DisplayMetrics metrics = new DisplayMetrics();
        metrics.density = 1;
        when(resources.getDisplayMetrics()).thenReturn(metrics);
        Canvas canvas = mock(Canvas.class);
        try (MockedConstruction<android.graphics.Paint> paints = mockConstruction(android.graphics.Paint.class);
             MockedConstruction<RectF> rects = mockConstruction(RectF.class);
             MockedStatic<ValueAnimator> animations = mockStatic(ValueAnimator.class)) {
            ValueAnimator forward = mock(ValueAnimator.class), back = mock(ValueAnimator.class);
            animations.when(ValueAnimator::areAnimatorsEnabled).thenReturn(true);
            animations.when(() -> ValueAnimator.ofFloat(0f, 1f)).thenReturn(forward, back);
            Toggle toggle = spy(new Toggle(context, Palette.of(context)));
            doReturn(resources).when(toggle).getResources();
            toggle.set(false, true);
            verify(forward, never()).start();
            doReturn(true).when(toggle).isLaidOut();
            toggle.set(true, true);
            verify(forward).start();
            ArgumentCaptor<ValueAnimator.AnimatorUpdateListener> update =
                    ArgumentCaptor.forClass(ValueAnimator.AnimatorUpdateListener.class);
            verify(forward).addUpdateListener(update.capture());
            when(forward.getAnimatedFraction()).thenReturn(0.5f);
            update.getValue().onAnimationUpdate(forward);
            toggle.onDraw(canvas);
            RectF thumb = rects.constructed().get(0);
            verify(thumb).set(7f, 1f, 35f, 23f);
            verify(paints.constructed().get(0)).setColor(Palette.of(context).switchOn);
            toggle.set(false, true);
            verify(forward).cancel();
            verify(back).addUpdateListener(update.capture());
            when(back.getAnimatedFraction()).thenReturn(0.5f);
            update.getValue().onAnimationUpdate(back);
            toggle.onDraw(canvas);
            verify(thumb).set(2.75f, 1f, 29.25f, 23f);
            animations.when(ValueAnimator::areAnimatorsEnabled).thenReturn(false);
            toggle.set(true, true);
            toggle.onDraw(canvas);
            verify(thumb).set(20f, 1f, 42f, 23f);
            verify(back, times(1)).start();
        }
    }
}
