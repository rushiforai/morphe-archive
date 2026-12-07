package io.github.sabopura.violatv.layout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import android.view.View;

import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.Fields;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** G11: the warning counts as seen and the label stays hidden while on; other views render as Twitch's. */
public class MatureContentTest {
    private final View root = mock(View.class);
    /** How many times the bridge read a state's tags. */
    private int reads;

    @Before
    @After
    public void reset() {
        Switches.reset();
        ((Map<?, ?>) Fields.read(MatureContent.class, "HIDDEN")).clear();
        ((Map<?, ?>) Fields.read(MatureContent.class, "LABELS")).clear();
    }

    /** The mature content state (its tags are read), and other views' states. */
    static final class MatureState {
    }

    static final class OtherViewState {
    }

    /** Renders [state] in the merged views' render of [view], with the bridges reading MatureState as the label's state. */
    private boolean render(Object view, Object state) {
        try (MockedStatic<MatureContent> mature = mockStatic(MatureContent.class, CALLS_REAL_METHODS)) {
            mature.when(() -> MatureContent.tagsOf(any())).thenAnswer(call -> {
                reads++;
                if (!(call.getArgument(0) instanceof MatureState)) throw new ClassCastException("another state");
                return "tags";
            });
            mature.when(() -> MatureContent.rootOf("label")).thenReturn(root);
            mature.when(() -> MatureContent.rootOf("broken")).thenThrow(new IllegalStateException("a newer Twitch"));
            return MatureContent.label(view, state);
        }
    }

    private boolean render(Object state) {
        return render("label", state);
    }

    @Test
    public void theWarningCountsAsSeenAndTheLabelHidesWhileOn() {
        assertFalse(MatureContent.seen());
        assertFalse(render(new MatureState()));
        verify(root, never()).setVisibility(View.GONE);
        Switches.set(Features.INTERFACE_MATURE_WARNING, true);
        assertTrue(MatureContent.seen());
        assertFalse(render(new OtherViewState()));
        assertTrue(render(new MatureState()));
        verify(root).setVisibility(View.GONE);
    }

    @Test
    public void offTheLabelItHidShowsAgain() {
        // Q12-R5: switched off (it needs no restart), the label stayed hidden: Twitch shows it only when it animates it in.
        Switches.set(Features.INTERFACE_MATURE_WARNING, true);
        assertTrue(render(new MatureState()));
        Switches.set(Features.INTERFACE_MATURE_WARNING, false);
        assertFalse(render(new MatureState()));
        verify(root).setVisibility(View.VISIBLE);
        // Only what it hid: once given back, Twitch's own look is Twitch's.
        assertFalse(render(new MatureState()));
        verify(root, times(1)).setVisibility(View.VISIBLE);
    }

    @Test
    public void noStateAndTheOtherViewsPassWithoutAFailure() {
        // Q12-R5: a null state stopped the feature, and each render of the eight other views failed a cast.
        Switches.set(Features.INTERFACE_MATURE_WARNING, true);
        assertFalse(render(null));
        for (int i = 0; i < 5; i++) assertFalse(render(new OtherViewState()));
        assertEquals("a class of states is read once", 1, reads);
        assertFalse(Guard.failed(Features.INTERFACE_MATURE_WARNING));
    }

    /** Twitch's label states, as R8 leaves them: a shown one that hands over the tracking model, and the hidden one. */
    public abstract static class ShownState {
        public abstract tv.twitch.android.models.contentclassification.MatureContentViewerTrackingModel a();
    }

    public static final class ErrorState extends ShownState {
        @Override
        public tv.twitch.android.models.contentclassification.MatureContentViewerTrackingModel a() {
            return null;
        }
    }

    public static final class NotShowing {
        public boolean a() {
            return false;
        }
    }

    @Test
    public void theLabelOfAClassificationTwitchCouldNotTellHidesToo() {
        // Q8-5: "⚠ Failed to determine content classification" showed with the switch on, cut to "⚠ …".
        Switches.set(Features.INTERFACE_MATURE_WARNING, true);
        assertTrue(render(new ErrorState()));
        verify(root).setVisibility(View.GONE);
        assertFalse(render(new NotShowing()));
        assertFalse(Guard.failed(Features.INTERFACE_MATURE_WARNING));
        Switches.set(Features.INTERFACE_MATURE_WARNING, false);
        assertFalse(render(new ErrorState()));
    }

    @Test
    public void aFailureLetsTwitchRender() {
        Switches.set(Features.INTERFACE_MATURE_WARNING, true);
        assertFalse(render("broken", new MatureState()));
        assertTrue(Guard.failed(Features.INTERFACE_MATURE_WARNING));
        assertFalse(MatureContent.seen());
        Switches.reset();
        try (MockedStatic<io.github.sabopura.violatv.core.Settings> settings = mockStatic(io.github.sabopura.violatv.core.Settings.class)) {
            settings.when(() -> io.github.sabopura.violatv.core.Settings.enabled(Features.INTERFACE_MATURE_WARNING)).thenThrow(new IllegalStateException("not loaded"));
            settings.when(() -> io.github.sabopura.violatv.core.Settings.enabled(Features.CORE_SELF_REPAIR)).thenReturn(true);
            assertFalse(MatureContent.seen());
        }
        assertTrue(Guard.failed(Features.INTERFACE_MATURE_WARNING));
        assertNull(MatureContent.tagsOf("state"));
        assertNull(MatureContent.rootOf("view"));
    }
}
