package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Activity;
import android.content.res.Resources;
import android.os.Handler;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** D15: a raid's move is held back for a note whose tap makes it; other moves go through. */
public class RaidsTest {
    private final Activity activity = mock(Activity.class);
    private final ViewGroup decor = mock(ViewGroup.class);
    private final List<String> moves = new ArrayList<>();
    private View.OnClickListener tap;

    @Before
    public void screen() {
        Switches.reset();
        Switches.set(Features.PLAYBACK_RAIDS, true);
        Window window = mock(Window.class);
        when(activity.getWindow()).thenReturn(window);
        when(window.getDecorView()).thenReturn(decor);
        Resources resources = mock(Resources.class);
        DisplayMetrics metrics = new DisplayMetrics();
        metrics.density = 2f;
        when(resources.getDisplayMetrics()).thenReturn(metrics);
        when(activity.getResources()).thenReturn(resources);
    }

    @After
    public void reset() {
        Switches.reset();
    }

    /** Routes [destination], with the bridges reading a raid from "raid", none from "stream", and failing for others. */
    private boolean route(Object destination) {
        try (MockedStatic<Raids> raids = mockStatic(Raids.class, CALLS_REAL_METHODS);
             MockedConstruction<TextView> notes = mockConstruction(TextView.class, (note, context) ->
                     org.mockito.Mockito.doAnswer(call -> tap = call.getArgument(0)).when(note).setOnClickListener(any()));
             MockedConstruction<Handler> later = mockConstruction(Handler.class, (handler, context) ->
                     when(handler.postDelayed(any(), anyLong())).thenAnswer(call -> {
                         ((Runnable) call.getArgument(0)).run();
                         return true;
                     }))) {
            raids.when(() -> Raids.raidOf(any())).thenAnswer(call -> {
                Object at = call.getArgument(0);
                if ("raid".equals(at)) return "raid-1";
                if ("stream".equals(at)) return null;
                if ("broken".equals(at)) throw new IllegalStateException("a newer Twitch");
                throw new ClassCastException("not a stream");
            });
            raids.when(() -> Raids.go(any(), any(), any())).thenAnswer(call -> {
                moves.add(String.valueOf((Object) call.getArgument(2)));
                // The router runs again for the move: it must go through now.
                assertFalse(Raids.route("router", activity, call.getArgument(2)));
                return null;
            });
            boolean held = Raids.route("router", activity, destination);
            if (tap != null) tap.onClick(mock(View.class));
            return held;
        }
    }

    @Test
    public void aRaidIsHeldBackForANoteWhoseTapMakesTheMove() {
        Locale before = Locale.getDefault();
        Locale.setDefault(Locale.JAPAN);
        try {
            assertTrue(route("raid"));
        } finally {
            Locale.setDefault(before);
        }
        verify(decor).addView(any(View.class), any(ViewGroup.LayoutParams.class));
        assertEquals(List.of("raid"), moves);
    }

    @Test
    public void inPictureInPictureTheRaidIsHeldWithoutANoteOverTheVideo() {
        // The small window takes no tap: a note there only hid the video for its 12 seconds (QA 1.1.0, R1-5).
        when(activity.isInPictureInPictureMode()).thenReturn(true);
        assertTrue(route("raid"));
        verify(decor, org.mockito.Mockito.never()).addView(any(View.class), any(ViewGroup.LayoutParams.class));
        assertTrue(moves.isEmpty());
    }

    @Test
    public void otherMovesGoThroughAndOffNothingIsHeld() {
        assertFalse(route("stream"));
        assertFalse(route("home"));
        assertFalse(Raids.route("router", "not an activity", "raid"));
        Switches.set(Features.PLAYBACK_RAIDS, false);
        assertFalse(route("raid"));
        assertTrue(moves.isEmpty());
    }

    @Test
    public void aFailureLetsTheMoveHappen() {
        assertFalse(route("broken"));
        assertTrue(Guard.failed(Features.PLAYBACK_RAIDS));
        assertNull(Raids.raidOf("raid"));
        Raids.go("router", activity, "raid");
    }
}
