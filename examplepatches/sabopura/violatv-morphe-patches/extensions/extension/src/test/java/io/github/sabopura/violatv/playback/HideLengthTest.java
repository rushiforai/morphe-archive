package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.SeekBar;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;

/** P11: a video's total length and seek bar (with its muted marks) are hidden while ticked, and given back after. */
public class HideLengthTest {
    private static final int LENGTH = 40;
    private static final int BAR = 41;
    private PlayerFixture fixture;
    private MockedStatic<HideLength> bridges;
    private MockedStatic<Settings> settings;
    private final Map<Integer, Boolean> checks = new HashMap<>();
    private final Object presenter = new Object();
    private final Object video = new Object();
    private View view;
    private ViewGroup theatre;
    private TextView length;
    private SeekBar bar;
    private View mark;
    private TextView played;
    private ViewTreeObserver observer;
    private final java.util.List<ViewTreeObserver.OnGlobalLayoutListener> listeners = new java.util.ArrayList<>();

    /** A mock of [type] that keeps its alpha and visibility. */
    private static <T extends View> T stateful(Class<T> type) {
        T view = mock(type);
        float[] alpha = {1f};
        int[] visibility = {View.VISIBLE};
        when(view.getAlpha()).thenAnswer(call -> alpha[0]);
        doAnswer(call -> alpha[0] = call.getArgument(0)).when(view).setAlpha(anyFloat());
        when(view.getVisibility()).thenAnswer(call -> visibility[0]);
        doAnswer(call -> visibility[0] = call.getArgument(0)).when(view).setVisibility(anyInt());
        int[] reading = {View.IMPORTANT_FOR_ACCESSIBILITY_AUTO};
        when(view.getImportantForAccessibility()).thenAnswer(call -> reading[0]);
        doAnswer(call -> reading[0] = call.getArgument(0)).when(view).setImportantForAccessibility(anyInt());
        when(view.getId()).thenReturn(View.NO_ID);
        return view;
    }

    @Before
    public void start() {
        fixture = new PlayerFixture();
        view = fixture.theatreView();
        theatre = (ViewGroup) view.getParent();
        when(fixture.context.getResources().getIdentifier(eq(HideLength.LENGTH), eq("id"), anyString())).thenReturn(LENGTH);
        when(fixture.context.getResources().getIdentifier(eq(HideLength.BAR), eq("id"), anyString())).thenReturn(BAR);
        length = stateful(TextView.class);
        bar = stateful(SeekBar.class);
        mark = stateful(View.class);
        played = stateful(TextView.class);
        ViewGroup row = mock(ViewGroup.class);
        View[] children = {mark, played, bar, null};
        when(row.getChildCount()).thenReturn(children.length);
        when(row.getChildAt(anyInt())).thenAnswer(call -> children[(int) call.getArgument(0)]);
        when(bar.getParent()).thenReturn(row);
        when(theatre.findViewById(LENGTH)).thenReturn(length);
        when(theatre.findViewById(BAR)).thenReturn(bar);
        observer = mock(ViewTreeObserver.class);
        doAnswer(call -> listeners.add(call.getArgument(0))).when(observer).addOnGlobalLayoutListener(any());
        when(theatre.getViewTreeObserver()).thenReturn(observer);
        when(theatre.isAttachedToWindow()).thenReturn(true);
        when(observer.isAlive()).thenReturn(true);
        bridges = mockStatic(HideLength.class, CALLS_REAL_METHODS);
        bridges.when(() -> HideLength.videoOf(presenter)).thenReturn(video);
        checks.put(Features.CHECK_PLAYBACK_HIDE_LENGTH_TOTAL, true);
        checks.put(Features.CHECK_PLAYBACK_HIDE_LENGTH_SEEK_BAR, true);
        settings = mockStatic(Settings.class, CALLS_REAL_METHODS);
        settings.when(() -> Settings.checked(anyInt())).thenAnswer(call -> checks.getOrDefault((Integer) call.getArgument(0), false));
        clearRemembered();
    }

    private static void clearRemembered() {
        ((Map<?, ?>) PlayerFixture.read(HideLength.class, "CLEARED")).clear();
        ((Map<?, ?>) PlayerFixture.read(HideLength.class, "HIDDEN")).clear();
        ((Map<?, ?>) PlayerFixture.read(HideLength.class, "WATCHED")).clear();
    }

    @After
    public void stop() {
        settings.close();
        bridges.close();
        fixture.close();
        clearRemembered();
    }

    private void tick() {
        HideLength.tick(presenter, view);
    }

    @Test
    public void aVideosLengthAndSeekBarWithItsMarksAreHidden() {
        tick();
        assertEquals(0f, length.getAlpha(), 0f);
        assertEquals("Twitch's own visibility of the length is left", View.VISIBLE, length.getVisibility());
        assertEquals(View.INVISIBLE, bar.getVisibility());
        assertEquals(View.INVISIBLE, mark.getVisibility());
        assertEquals("the time played stays", View.VISIBLE, played.getVisibility());
        assertEquals(1f, played.getAlpha(), 0f);
        // Again: nothing more to change.
        tick();
        assertEquals(View.INVISIBLE, bar.getVisibility());
    }

    @Test
    public void aScreenReaderDoesNotReadTheHiddenLengthAndReadsItAgainAfter() {
        length.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        tick();
        assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS, length.getImportantForAccessibility());
        checks.put(Features.CHECK_PLAYBACK_HIDE_LENGTH_TOTAL, false);
        tick();
        assertEquals(1f, length.getAlpha(), 0f);
        assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_YES, length.getImportantForAccessibility());
        // Twitch set its own reading meanwhile: it stays Twitch's.
        checks.put(Features.CHECK_PLAYBACK_HIDE_LENGTH_TOTAL, true);
        tick();
        length.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        checks.put(Features.CHECK_PLAYBACK_HIDE_LENGTH_TOTAL, false);
        tick();
        assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_NO, length.getImportantForAccessibility());
    }

    @Test
    public void aLiveStreamsContainerIsNotFollowedAndItsPresenterNotAskedAgain() {
        bridges.when(() -> HideLength.videoOf(presenter)).thenThrow(new ClassCastException("a live stream's presenter"));
        tick();
        tick();
        assertTrue(listeners.isEmpty());
        bridges.verify(() -> HideLength.videoOf(presenter), times(1));
        assertEquals(View.VISIBLE, bar.getVisibility());
        // A video in the same container after a live stream: followed, and a live stream again stops it.
        Object vod = new Object();
        bridges.when(() -> HideLength.videoOf(vod)).thenReturn(video);
        HideLength.tick(vod, view);
        assertEquals(1, listeners.size());
        tick();
        // Stopped at once, not at a layout that may not come: a video again follows it once (QA 1.1.0, Q13c).
        verify(observer).removeOnGlobalLayoutListener(listeners.get(0));
        listeners.get(0).onGlobalLayout();
        verify(observer).removeOnGlobalLayoutListener(listeners.get(0));
        assertEquals("the tick gave back what the video hid", View.VISIBLE, bar.getVisibility());
    }

    @Test
    public void aGiveBackThatFailsLeavesTheViewsAndTwitchRuns() {
        tick();
        when(bar.getParent()).thenThrow(new IllegalStateException("broken"));
        when(length.getAlpha()).thenThrow(new IllegalStateException("gone"));
        tick();
        assertTrue(Guard.failed(Features.PLAYBACK_HIDE_LENGTH));
        assertFalse(HideLength.on());
    }

    @Test
    public void eachCheckHidesItsOwn() {
        checks.put(Features.CHECK_PLAYBACK_HIDE_LENGTH_SEEK_BAR, false);
        tick();
        assertEquals(0f, length.getAlpha(), 0f);
        assertEquals(View.VISIBLE, bar.getVisibility());
        checks.put(Features.CHECK_PLAYBACK_HIDE_LENGTH_SEEK_BAR, true);
        checks.put(Features.CHECK_PLAYBACK_HIDE_LENGTH_TOTAL, false);
        tick();
        assertEquals(1f, length.getAlpha(), 0f);
        assertEquals(View.INVISIBLE, bar.getVisibility());
    }

    @Test
    public void offOrAnotherKindOfPlayerGivesBackWhatViolaTvChangedOnly() {
        tick();
        // Twitch hid the bar itself meanwhile: it stays as Twitch has it.
        bar.setVisibility(View.GONE);
        Switches.set(Features.PLAYBACK_HIDE_LENGTH, false);
        tick();
        assertEquals(1f, length.getAlpha(), 0f);
        assertEquals(View.GONE, bar.getVisibility());
        assertEquals(View.VISIBLE, mark.getVisibility());
        Switches.set(Features.PLAYBACK_HIDE_LENGTH, true);
        bar.setVisibility(View.VISIBLE);
        tick();
        bridges.when(() -> HideLength.videoOf(presenter)).thenThrow(new ClassCastException("a live stream's presenter"));
        tick();
        assertEquals(View.VISIBLE, bar.getVisibility());
        assertEquals(1f, length.getAlpha(), 0f);
        bridges.when(() -> HideLength.videoOf(presenter)).thenReturn(null);
        assertNull(HideLength.video(presenter));
        assertFalse(Guard.failed(Features.PLAYBACK_HIDE_LENGTH));
    }

    @Test
    public void aPlayerOutsideTheStreamScreenOrWithoutTheViewsIsLeft() {
        View preview = fixture.view();
        HideLength.tick(presenter, preview);
        when(theatre.findViewById(LENGTH)).thenReturn(null);
        when(theatre.findViewById(BAR)).thenReturn(null);
        tick();
        assertEquals(1f, length.getAlpha(), 0f);
        assertEquals(View.VISIBLE, bar.getVisibility());
        View lone = stateful(View.class);
        assertEquals(1, HideLength.barAndMarks(lone).size());
    }

    @Test
    public void anErrorTurnsTheFeatureOffAndGivesBack() {
        tick();
        when(bar.getParent()).thenThrow(new IllegalStateException("broken"));
        tick();
        assertTrue(Guard.failed(Features.PLAYBACK_HIDE_LENGTH));
        assertEquals(1f, length.getAlpha(), 0f);
        assertEquals(View.VISIBLE, bar.getVisibility());
        assertFalse(HideLength.on());
    }

    @Test
    public void thePlayerOnScreenTicksItAndItsAttachToo() {
        fixture.onScreen(presenter, view, new Object(), 3_600_000L);
        OnScreen.tick();
        assertEquals(View.INVISIBLE, bar.getVisibility());
        bar.setVisibility(View.VISIBLE);
        OnScreen.attached(presenter, view);
        assertEquals(View.INVISIBLE, bar.getVisibility());
    }

    @Test
    public void theVideoContainersLayoutsHideTheViewsBeforeTheFirstTick() {
        bridges.when(() -> HideLength.videoOf(presenter)).thenReturn(null);
        tick();
        tick();
        assertEquals("one listener for the container", 1, listeners.size());
        assertEquals(View.VISIBLE, bar.getVisibility());
        // The video's model comes, and the controls are laid out: hidden before they are drawn.
        bridges.when(() -> HideLength.videoOf(presenter)).thenReturn(video);
        listeners.get(0).onGlobalLayout();
        assertEquals(View.INVISIBLE, bar.getVisibility());
        assertEquals(0f, length.getAlpha(), 0f);
        // Off: the next layout gives back and stops following.
        Switches.set(Features.PLAYBACK_HIDE_LENGTH, false);
        listeners.get(0).onGlobalLayout();
        assertEquals(View.VISIBLE, bar.getVisibility());
        verify(observer).removeOnGlobalLayoutListener(listeners.get(0));
        tick();
        assertEquals(1, listeners.size());
    }

    @Test
    public void aContainerWhosePlayerIsGoneStopsBeingFollowed() {
        tick();
        @SuppressWarnings("unchecked")
        Map<View, Object[]> watched = (Map<View, Object[]>) PlayerFixture.read(HideLength.class, "WATCHED");
        watched.get(theatre)[0] = new WeakReference<>(null);
        listeners.get(0).onGlobalLayout();
        verify(observer).removeOnGlobalLayoutListener(listeners.get(0));
        watched.clear();
        listeners.get(0).onGlobalLayout();
        verify(observer, times(1)).removeOnGlobalLayoutListener(listeners.get(0));
        assertFalse(Guard.failed(Features.PLAYBACK_HIDE_LENGTH));
        // Followed again, then closed with its stream: taken off the main screen's observer it was put on, not the
        // one a container off its window hands out (QA 1.1.0, Q13b).
        tick();
        assertEquals(2, listeners.size());
        org.mockito.ArgumentCaptor<View.OnAttachStateChangeListener> watch = org.mockito.ArgumentCaptor.forClass(View.OnAttachStateChangeListener.class);
        verify(theatre, times(2)).addOnAttachStateChangeListener(watch.capture());
        ViewTreeObserver floating = mock(ViewTreeObserver.class);
        when(theatre.getViewTreeObserver()).thenReturn(floating);
        watch.getValue().onViewDetachedFromWindow(theatre);
        verify(observer).removeOnGlobalLayoutListener(listeners.get(1));
        verify(floating, never()).removeOnGlobalLayoutListener(any());
    }

    @Test
    public void anErrorAtALayoutTurnsTheFeatureOff() {
        tick();
        when(bar.getParent()).thenThrow(new IllegalStateException("broken"));
        bar.setVisibility(View.VISIBLE);
        listeners.get(0).onGlobalLayout();
        assertTrue(Guard.failed(Features.PLAYBACK_HIDE_LENGTH));
        verify(observer, never()).removeOnGlobalLayoutListener(any());
    }

    @Test
    public void aFollowedContainerLetGoIsLetGoByTheTable() throws Exception {
        // The table's value held its key: a video screen closed or turned kept its activity for good (QA 1.1.0, Q13d).
        bridges.close();
        @SuppressWarnings("unchecked")
        Map<View, Object[]> watched = (Map<View, Object[]>) PlayerFixture.read(HideLength.class, "WATCHED");
        follow();
        assertEquals(1, watched.size());
        for (int i = 0; i < 100 && !watched.isEmpty(); i++) {
            System.gc();
            Thread.sleep(10);
        }
        assertTrue("the container let go is let go", watched.isEmpty());
        bridges = mockStatic(HideLength.class, CALLS_REAL_METHODS);
    }

    /** A container of no window followed, with nothing else holding it. */
    private static void follow() throws ReflectiveOperationException {
        java.lang.reflect.Method watch = HideLength.class.getDeclaredMethod("watch", ViewGroup.class, Object.class, View.class);
        watch.setAccessible(true);
        watch.invoke(null, new android.widget.FrameLayout(null), new Object(), new View(null));
    }

    @Test
    public void aFollowThatFailsToStartIsNotInTheTable() {
        // It was put in the table before it started: the next let-go threw on the follow that never came (QA 1.1.0, Q13d).
        doThrow(new IllegalStateException("a newer Android")).when(theatre).addOnAttachStateChangeListener(any());
        tick();
        assertTrue(Guard.failed(Features.PLAYBACK_HIDE_LENGTH));
        assertTrue(((Map<?, ?>) PlayerFixture.read(HideLength.class, "WATCHED")).isEmpty());
    }

    @Test
    public void theBridgeIsEmptyUntilPatched() {
        bridges.close();
        assertNull(HideLength.videoOf(presenter));
        bridges = mockStatic(HideLength.class, CALLS_REAL_METHODS);
    }
}
