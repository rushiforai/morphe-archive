package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.Handler;
import android.text.Editable;
import android.view.View;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/** The delay after the live viewer count: read every second, kept after each new count, gone while off. */
public class LatencyTest {
    private final List<String> written = new ArrayList<>();
    /** The live player; held here, as Latency holds it only weakly and a collected one would show no delay. */
    private final Object player = new Object();
    private TextView view;
    private Handler handler;
    private boolean attached = true;
    private Locale locale;

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.PLAYBACK_LATENCY] = true;
        switches(values);
        Field live = Latency.class.getDeclaredField("live");
        live.setAccessible(true);
        live.set(null, new java.lang.ref.WeakReference<>(null));
    }

    @Before
    public void views() {
        locale = Locale.getDefault();
        Locale.setDefault(Locale.ENGLISH);
        view = mock(TextView.class);
        when(view.getText()).thenReturn("1.2K");
        when(view.isAttachedToWindow()).thenAnswer(call -> attached);
        doAnswer(call -> written.add(String.valueOf((Object) call.getArgument(0)))).when(view).setText(any(CharSequence.class));
        handler = mock(Handler.class);
    }

    @After
    public void restoreLocale() {
        Locale.setDefault(locale);
    }

    private static void switches(boolean[] values) throws ReflectiveOperationException {
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    /** One tick of [follow] with the live player [delay] ms behind. */
    private static void tick(Latency.Follow follow, long delay) {
        try (MockedStatic<Latency> latency = mockStatic(Latency.class, CALLS_REAL_METHODS)) {
            latency.when(() -> Latency.latencyOf(any())).thenReturn(delay);
            follow.run();
        }
    }

    @Test
    public void theDelayFollowsTheCountEverySecond() {
        assertFalse(Latency.metadata(player));
        Latency.Follow follow = new Latency.Follow(view, handler);
        follow.start();
        verify(handler).post(follow);
        tick(follow, 2345);
        tick(follow, 2345);
        tick(follow, 800);
        assertEquals(Arrays.asList("1.2K  2.3s delay", "1.2K  0.8s delay"), written);
        verify(handler, org.mockito.Mockito.times(3)).postDelayed(follow, Latency.TICK_MILLIS);
    }

    @Test
    public void aNewCountIsFollowedAgainAndOurOwnWritesAreNotACount() {
        Latency.metadata(player);
        Latency.Follow follow = new Latency.Follow(view, handler);
        tick(follow, 1500);
        follow.beforeTextChanged("", 0, 0, 0);
        follow.onTextChanged("", 0, 0, 0);
        Editable twitch = mock(Editable.class);
        when(twitch.toString()).thenReturn("1.3K");
        follow.afterTextChanged(twitch);
        verify(handler).removeCallbacks(follow);
        tick(follow, 1500);
        assertEquals(Arrays.asList("1.2K  1.5s delay", "1.3K  1.5s delay"), written);
    }

    @Test
    public void nothingFollowsWithoutALivePlayerOrWhileOffAndTheTickStopsOffScreen() throws ReflectiveOperationException {
        Latency.Follow follow = new Latency.Follow(view, handler);
        tick(follow, 1500);
        assertTrue(written.isEmpty());
        Latency.metadata(player);
        tick(follow, 1500);
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.PLAYBACK_LATENCY] = false;
        switches(values);
        attached = false;
        tick(follow, 1500);
        assertEquals(Arrays.asList("1.2K  1.5s delay", "1.2K"), written);
        verify(handler, org.mockito.Mockito.times(2)).postDelayed(follow, Latency.TICK_MILLIS);
        follow.onViewDetachedFromWindow(view);
        follow.onViewAttachedToWindow(view);
        verify(handler).post(follow);
    }

    @Test
    public void offTheViewIsLeftAloneAndAFailureStopsTheFeature() throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.PLAYBACK_LATENCY] = false;
        switches(values);
        assertSame(view, Latency.stats(view));
        verify(view, never()).addTextChangedListener(any());
        View other = mock(View.class);
        assertSame(other, Latency.stats(other));
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.PLAYBACK_LATENCY));
        assertFalse(Latency.metadata(new Object()));
        assertTrue(Guard.failed(Features.PLAYBACK_LATENCY));
    }

    @Test
    public void aFailedReadClearsTheDelay() {
        Latency.metadata(player);
        Latency.Follow follow = new Latency.Follow(view, handler);
        tick(follow, 1500);
        try (MockedStatic<Latency> latency = mockStatic(Latency.class, CALLS_REAL_METHODS)) {
            latency.when(() -> Latency.latencyOf(any())).thenThrow(new IllegalStateException("released"));
            follow.run();
        }
        assertEquals(Arrays.asList("1.2K  1.5s delay", "1.2K"), written);
        assertTrue(Guard.failed(Features.PLAYBACK_LATENCY));
    }

    @Test
    public void aViewThatCannotBeFollowedIsLeftAsItWas() {
        org.mockito.Mockito.doThrow(new IllegalStateException("sealed")).when(view).addTextChangedListener(any());
        assertSame(view, Latency.stats(view));
        assertTrue(Guard.failed(Features.PLAYBACK_LATENCY));
    }

    @Test
    public void japaneseReadsInSeconds() {
        assertEquals("  遅延 1.2 秒", Latency.suffix(1240, true));
        assertEquals("", Latency.suffix(0, false));
        assertEquals("", Latency.suffix(-1, true));
    }

    @Test
    public void onTheCountGetsFollowed() {
        try (MockedStatic<Latency> latency = mockStatic(Latency.class, CALLS_REAL_METHODS)) {
            assertSame(view, Latency.stats(view));
        }
        verify(view).addTextChangedListener(any());
        verify(view).addOnAttachStateChangeListener(any());
        attached = false;
        new Latency.Follow(view, handler).start();
        verify(handler, never()).postDelayed(any(), anyLong());
    }
}
