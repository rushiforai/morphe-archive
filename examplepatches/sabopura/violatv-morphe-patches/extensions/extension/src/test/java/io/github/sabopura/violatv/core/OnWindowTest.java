package io.github.sabopura.violatv.core;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.view.View;
import android.view.ViewTreeObserver;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.junit.Test;

/**
 * A listener goes on the observer of the window a view is in, and off the very one it went on, whatever the view hands
 * out later; an error of its own goes to the feature, never to Twitch's attach and detach (QA 1.1.0, Q13b, Q13c).
 */
public class OnWindowTest {
    private final List<Throwable> failed = new ArrayList<>();
    private final ViewTreeObserver.OnPreDrawListener frame = () -> true;
    private final List<View> laidOut = new ArrayList<>();
    private final Consumer<View> layout = laidOut::add;

    private static ViewTreeObserver observer() {
        ViewTreeObserver observer = mock(ViewTreeObserver.class);
        when(observer.isAlive()).thenReturn(true);
        return observer;
    }

    @Test
    public void aListenerComesOffTheObserverItWentOn() {
        View view = mock(View.class);
        ViewTreeObserver window = observer(), own = observer(), next = observer();
        when(view.isAttachedToWindow()).thenReturn(true);
        when(view.getViewTreeObserver()).thenReturn(window);
        OnWindow on = OnWindow.preDraw(view, frame, failed::add);
        verify(view).addOnAttachStateChangeListener(on);
        verify(window).addOnPreDrawListener(frame);
        // Off its window, the view hands out an observer of its own: the listener comes off the window's.
        when(view.getViewTreeObserver()).thenReturn(own);
        on.onViewDetachedFromWindow(view);
        verify(window).removeOnPreDrawListener(frame);
        verify(own, never()).removeOnPreDrawListener(any());
        on.onViewDetachedFromWindow(view);
        // Back on a window, and stopped: off that one, and not put on again.
        when(view.getViewTreeObserver()).thenReturn(next);
        on.onViewAttachedToWindow(view);
        verify(next).addOnPreDrawListener(frame);
        on.stop();
        verify(view).removeOnAttachStateChangeListener(on);
        verify(next).removeOnPreDrawListener(frame);
        assertEquals(0, failed.size());
    }

    @Test
    public void aLayoutListenerAndADeadObserver() {
        View view = mock(View.class);
        ViewTreeObserver dead = mock(ViewTreeObserver.class), window = observer();
        OnWindow on = OnWindow.layout(view, layout, failed::add);
        verify(dead, never()).addOnGlobalLayoutListener(any());
        // A dead observer (the window going away) takes nothing; one that dies meanwhile gives nothing back.
        when(view.getViewTreeObserver()).thenReturn(dead);
        on.onViewAttachedToWindow(view);
        verify(dead, never()).addOnGlobalLayoutListener(any());
        when(view.getViewTreeObserver()).thenReturn(null);
        on.onViewAttachedToWindow(view);
        when(view.getViewTreeObserver()).thenReturn(window);
        on.onViewAttachedToWindow(view);
        verify(window).addOnGlobalLayoutListener(on);
        // The follower is handed the view at each layout; a view collected meanwhile is not followed.
        on.onGlobalLayout();
        assertEquals(List.of(view), laidOut);
        when(window.isAlive()).thenReturn(false);
        on.onViewDetachedFromWindow(view);
        verify(window, never()).removeOnGlobalLayoutListener(any());
        when(window.isAlive()).thenReturn(true);
        on.onViewAttachedToWindow(view);
        on.onViewDetachedFromWindow(view);
        verify(window).removeOnGlobalLayoutListener(on);
        assertEquals(0, failed.size());
    }

    @Test
    public void anErrorGoesToTheFeatureNotToTwitch() {
        View view = mock(View.class);
        ViewTreeObserver window = observer();
        OnWindow on = OnWindow.preDraw(view, frame, failed::add);
        when(view.getViewTreeObserver()).thenThrow(new IllegalStateException("a newer Android"));
        on.onViewAttachedToWindow(view);
        assertEquals(1, failed.size());
        org.mockito.Mockito.doReturn(window).when(view).getViewTreeObserver();
        on.onViewAttachedToWindow(view);
        when(window.isAlive()).thenThrow(new IllegalStateException("dead"));
        on.onViewDetachedFromWindow(view);
        assertEquals(2, failed.size());
        doThrow(new IllegalStateException("gone")).when(view).removeOnAttachStateChangeListener(on);
        on.stop();
        assertEquals(3, failed.size());
        OnWindow follow = OnWindow.layout(view, laid -> {
            throw new IllegalStateException("broken");
        }, failed::add);
        follow.onGlobalLayout();
        assertEquals(4, failed.size());
    }
}
