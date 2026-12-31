package io.github.sabopura.violatv.appearance;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;

public class FeedFontsTest {
    private final View pager = mock(View.class);
    private final ViewTreeObserver tree = mock(ViewTreeObserver.class);
    private final IllegalStateException error = new IllegalStateException("detached pager");

    @Before public void attach() {
        when(pager.isAttachedToWindow()).thenReturn(true);
        when(pager.isShown()).thenReturn(true);
        when(pager.getViewTreeObserver()).thenReturn(tree);
        when(tree.isAlive()).thenReturn(true);
    }

    private ViewTreeObserver.OnPreDrawListener watch() {
        FeedFonts.watch(pager);
        ArgumentCaptor<ViewTreeObserver.OnPreDrawListener> tick =
                ArgumentCaptor.forClass(ViewTreeObserver.OnPreDrawListener.class);
        verify(tree).addOnPreDrawListener(tick.capture());
        return tick.getValue();
    }

    private Runnable refresh() {
        when(pager.postDelayed(any(), eq(120L))).thenReturn(true);
        assertTrue(watch().onPreDraw());
        ArgumentCaptor<Runnable> job = ArgumentCaptor.forClass(Runnable.class);
        verify(pager).postDelayed(job.capture(), eq(120L));
        return job.getValue();
    }

    @Test public void onlyReactHomePagesAreWatchedAndBurstsKeepOnePendingRefresh() {
        ViewGroup nativeList = mock(ViewGroup.class);
        when(nativeList.getTag()).thenReturn("home-tabs-pager");
        when(nativeList.isAttachedToWindow()).thenReturn(true);
        CustomFonts.walk(nativeList, null, null);
        verify(nativeList, never()).addOnAttachStateChangeListener(any());

        when(pager.postDelayed(any(), eq(120L))).thenReturn(true);
        FeedFonts.watch(pager);
        ViewTreeObserver.OnPreDrawListener tick = watch();
        assertTrue(tick.onPreDraw());
        assertTrue(tick.onPreDraw());
        ArgumentCaptor<Runnable> job = ArgumentCaptor.forClass(Runnable.class);
        verify(pager).postDelayed(job.capture(), eq(120L));
        ((View.OnAttachStateChangeListener) job.getValue()).onViewDetachedFromWindow(pager);
        verify(pager).removeCallbacks(job.getValue());
        verify(tree).removeOnPreDrawListener(tick);
    }

    @Test public void refreshingStopsWhenTheFontsAreOff() {
        try (MockedStatic<CustomFonts> fonts = mockStatic(CustomFonts.class)) {
            fonts.when(() -> CustomFonts.feed(pager)).thenReturn(true, false);
            Runnable job = refresh();
            ((View.OnAttachStateChangeListener) job).onViewAttachedToWindow(pager);
            job.run();
            verify(pager, never()).removeCallbacks(job);
            job.run();
            verify(pager).removeCallbacks(job);
            verify(tree).removeOnPreDrawListener(any());
        }
    }

    @Test public void attachmentAndPostFailuresDoNotCancelTheFrame() {
        try (MockedStatic<Guard> guard = mockStatic(Guard.class)) {
            View broken = mock(View.class);
            when(broken.isAttachedToWindow()).thenThrow(error);
            FeedFonts.watch(broken);
            guard.verify(() -> Guard.failed(Features.INTERFACE_CUSTOM_FONTS, error));
            guard.clearInvocations();
            when(pager.postDelayed(any(), eq(120L))).thenThrow(error);
            assertTrue(watch().onPreDraw());
            verify(pager).removeCallbacks(any());
            guard.verify(() -> Guard.failed(Features.INTERFACE_CUSTOM_FONTS, error));
        }
    }

    @Test public void aRefreshFailureStillUnsubscribesEvenWhenRemovingTheCallbackFails() {
        try (MockedStatic<Guard> guard = mockStatic(Guard.class);
             MockedStatic<CustomFonts> fonts = mockStatic(CustomFonts.class)) {
            Runnable job = refresh();
            fonts.when(() -> CustomFonts.feed(pager)).thenThrow(error);
            IllegalStateException removal = new IllegalStateException("closed");
            doThrow(removal).when(pager).removeCallbacks(job);
            job.run();
            job.run();
            verify(tree).removeOnPreDrawListener(any());
            verify(pager).removeCallbacks(job);
            guard.verify(() -> Guard.failed(Features.INTERFACE_CUSTOM_FONTS, error));
            guard.verify(() -> Guard.failed(Features.INTERFACE_CUSTOM_FONTS, removal));
        }
    }
}
