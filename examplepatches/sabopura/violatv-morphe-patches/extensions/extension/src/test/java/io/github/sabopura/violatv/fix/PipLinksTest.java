package io.github.sabopura.violatv.fix;

import io.github.sabopura.violatv.Fields;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** B8: a shrink asked during picture in picture is asked again once picture in picture ends; nothing else changes. */
public class PipLinksTest {
    private final Object theatre = new Object();
    private final Object player = new Object();
    private final Object link = new Object();
    private MockedStatic<PipLinks> bridges;

    @Before
    public void start() {
        Switches.reset();
        Fields.noPendingShrink();
        bridges = mockStatic(PipLinks.class, CALLS_REAL_METHODS);
    }

    @After
    public void stop() {
        bridges.close();
        Fields.noPendingShrink();
        Switches.reset();
    }

    @Test
    public void aShrinkRefusedInPictureInPictureComesAgainWhenItEnds() {
        bridges.when(() -> PipLinks.inPictureInPicture(theatre)).thenReturn(true);
        assertFalse(PipLinks.shrink(theatre, link));
        PipLinks.pictureInPictureChanged(player, true);
        bridges.verify(() -> PipLinks.shrinkTheatre(theatre, link), times(1));
        PipLinks.pictureInPictureChanged(player, false);
        bridges.verify(() -> PipLinks.tell(player, false));
        bridges.verify(() -> PipLinks.shrinkTheatre(theatre, link), times(2));
        PipLinks.pictureInPictureChanged(player, false);
        bridges.verify(() -> PipLinks.shrinkTheatre(theatre, link), times(2));
    }

    @Test
    public void aShrinkOutsidePictureInPictureIsTwitchsAlone() {
        bridges.when(() -> PipLinks.shrinkTheatre(theatre, link)).thenReturn(true);
        assertTrue(PipLinks.shrink(theatre, link));
        PipLinks.pictureInPictureChanged(player, false);
        bridges.verify(() -> PipLinks.shrinkTheatre(theatre, link), times(1));
    }

    @Test
    public void offNothingWaits() {
        Switches.set(Features.FIX_PIP_LINKS, false);
        bridges.when(() -> PipLinks.inPictureInPicture(theatre)).thenReturn(true);
        PipLinks.shrink(theatre, link);
        Switches.set(Features.FIX_PIP_LINKS, true);
        PipLinks.pictureInPictureChanged(player, false);
        bridges.verify(() -> PipLinks.shrinkTheatre(theatre, link), times(1));
        // Switched off while waiting: the ask is dropped.
        PipLinks.shrink(theatre, link);
        Switches.set(Features.FIX_PIP_LINKS, false);
        PipLinks.pictureInPictureChanged(player, false);
        bridges.verify(() -> PipLinks.shrinkTheatre(theatre, link), times(2));
    }

    @Test
    public void failingBridgesStillPassTheCallsOn() {
        bridges.when(() -> PipLinks.inPictureInPicture(any())).thenThrow(new IllegalStateException("moved"));
        PipLinks.shrink(theatre, link);
        assertTrue(Guard.failed(Features.FIX_PIP_LINKS));
        bridges.verify(() -> PipLinks.shrinkTheatre(theatre, link), times(1));
        Switches.reset();
        bridges.when(() -> PipLinks.shrinkTheatre(any(), any())).thenThrow(new IllegalStateException("gone")).thenReturn(true);
        assertTrue("asked again outside the guard", PipLinks.shrink(theatre, link));
        bridges.when(() -> PipLinks.tell(any(), anyBoolean())).thenThrow(new IllegalStateException("gone")).thenAnswer(call -> null);
        PipLinks.pictureInPictureChanged(player, true);
        bridges.verify(() -> PipLinks.tell(player, true), times(2));
    }

    @Test
    public void bridgesAreEmptyUntilPatched() {
        bridges.close();
        assertFalse(PipLinks.shrinkTheatre(null, null));
        assertFalse(PipLinks.inPictureInPicture(null));
        PipLinks.tell(null, false);
        bridges = mockStatic(PipLinks.class, CALLS_REAL_METHODS);
        bridges.verify(() -> PipLinks.tell(any(), anyBoolean()), never());
    }
}
