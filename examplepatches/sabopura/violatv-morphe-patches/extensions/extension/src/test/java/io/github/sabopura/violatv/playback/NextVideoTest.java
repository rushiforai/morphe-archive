package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import android.view.View;

import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** The countdown's events: the automatic one held back while on, every other sent. */
public class NextVideoTest extends Switches.TestCase {
    private static final Object AUTOMATIC = new Object();
    private static final Object OTHER = new Object();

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
    public void offEveryEventIsSent() {
        Switches.defaultsWithOff(Features.PLAYBACK_NEXT_VIDEO);
        View card = mock(View.class);
        assertEquals(Arrays.asList(AUTOMATIC, OTHER), sent(card, AUTOMATIC, OTHER));
        verify(card, never()).setVisibility(View.VISIBLE);
    }

    @Test
    public void aFailureSendsTheEvent() {
        Switches.truncateAt(Features.PLAYBACK_NEXT_VIDEO);
        assertEquals(Arrays.asList(AUTOMATIC), sent(null, AUTOMATIC));
        assertTrue(Guard.failed(Features.PLAYBACK_NEXT_VIDEO));
    }
}
