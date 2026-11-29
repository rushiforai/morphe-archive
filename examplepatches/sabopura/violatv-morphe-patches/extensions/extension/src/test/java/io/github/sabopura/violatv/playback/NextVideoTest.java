package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import android.view.View;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/** The countdown's events: the automatic one held back while on, every other sent. */
public class NextVideoTest {
    private static final Object AUTOMATIC = new Object();
    private static final Object OTHER = new Object();

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        switches(Features.DEFAULT_ON.clone());
    }

    private static void switches(boolean[] values) throws ReflectiveOperationException {
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    /** The events that reach the view, whose card is [card]. */
    private static List<Object> sent(Object card, Object... events) {
        List<Object> out = new ArrayList<>();
        try (MockedStatic<NextVideo> next = mockStatic(NextVideo.class, CALLS_REAL_METHODS)) {
            next.when(NextVideo::automatic).thenReturn(AUTOMATIC);
            next.when(() -> NextVideo.card(any())).thenReturn(card);
            next.when(() -> NextVideo.emit(any(), any())).thenAnswer(call -> out.add(call.getArgument(1)));
            for (Object event : events) NextVideo.send(new Object(), event);
        }
        return out;
    }

    @Test
    public void onTheAutomaticEventIsHeldBackAndTheCardStays() {
        View card = mock(View.class);
        assertEquals(Arrays.asList(OTHER, null), sent(card, AUTOMATIC, OTHER, null));
        verify(card).setVisibility(View.VISIBLE);
    }

    @Test
    public void aCardThatCannotBeShownStopsTheFeature() {
        assertEquals(Arrays.asList(), sent(new Object(), AUTOMATIC));
        assertTrue(Guard.failed(Features.PLAYBACK_NEXT_VIDEO));
    }

    @Test
    public void offEveryEventIsSent() throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.PLAYBACK_NEXT_VIDEO] = false;
        switches(values);
        View card = mock(View.class);
        assertEquals(Arrays.asList(AUTOMATIC, OTHER), sent(card, AUTOMATIC, OTHER));
        verify(card, never()).setVisibility(View.VISIBLE);
    }

    @Test
    public void aFailureSendsTheEvent() throws ReflectiveOperationException {
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.PLAYBACK_NEXT_VIDEO));
        assertEquals(Arrays.asList(AUTOMATIC), sent(null, AUTOMATIC));
        assertTrue(Guard.failed(Features.PLAYBACK_NEXT_VIDEO));
    }
}
