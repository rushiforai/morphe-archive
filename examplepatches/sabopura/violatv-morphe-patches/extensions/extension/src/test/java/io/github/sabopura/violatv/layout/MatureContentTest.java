package io.github.sabopura.violatv.layout;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import android.view.View;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** G11: the warning counts as seen and the label stays hidden while on; other views render as Twitch's. */
public class MatureContentTest {
    private final View root = mock(View.class);

    @Before
    @After
    public void reset() {
        Switches.reset();
    }

    /** Renders [state] in the merged views' render, with the bridges reading "mature" as the label's state. */
    private boolean render(Object state) {
        try (MockedStatic<MatureContent> mature = mockStatic(MatureContent.class, CALLS_REAL_METHODS)) {
            mature.when(() -> MatureContent.tagsOf(any())).thenAnswer(call -> {
                if (!"mature".equals(call.getArgument(0))) throw new ClassCastException("another state");
                return "tags";
            });
            mature.when(() -> MatureContent.rootOf("label")).thenReturn(root);
            mature.when(() -> MatureContent.rootOf("broken")).thenThrow(new IllegalStateException("a newer Twitch"));
            return MatureContent.label(state.equals("broken") ? "broken" : "label", state.equals("broken") ? "mature" : state);
        }
    }

    @Test
    public void theWarningCountsAsSeenAndTheLabelHidesWhileOn() {
        assertFalse(MatureContent.seen());
        assertFalse(render("mature"));
        verify(root, never()).setVisibility(View.GONE);
        Switches.set(Features.INTERFACE_MATURE_WARNING, true);
        assertTrue(MatureContent.seen());
        assertFalse(render("another view's state"));
        assertTrue(render("mature"));
        verify(root).setVisibility(View.GONE);
    }

    @Test
    public void aFailureLetsTwitchRender() {
        Switches.set(Features.INTERFACE_MATURE_WARNING, true);
        assertFalse(render("broken"));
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
