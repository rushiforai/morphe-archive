package io.github.sabopura.violatv.playback;

import io.github.sabopura.violatv.Fields;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Activity;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.view.View;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** A landscape stream that fills a long screen: Twitch's crop fit, and no padding for the camera cutout. */
public class FillTest {
    private static final int SCREEN = 2400;
    private PlayerFixture fixture;
    private final Object mode = new Object();
    private final Object crop = new Object();
    private final Object delegate = new Object();
    private final Configuration configuration = new Configuration();
    private View player;
    private View root;
    private FrameLayout container;

    @Before
    public void start() {
        fixture = new PlayerFixture();
        configuration.orientation = Configuration.ORIENTATION_LANDSCAPE;
        player = fixture.theatreView();
        container = (FrameLayout) player.getParent();
        Resources resources = mock(Resources.class);
        when(resources.getConfiguration()).thenReturn(configuration);
        when(player.getResources()).thenReturn(resources);
        root = mock(View.class);
        when(root.getWidth()).thenReturn(SCREEN);
        when(player.getRootView()).thenReturn(root);
        when(player.getWidth()).thenReturn(2300);
        fixture.events.when(() -> PlayerEvents.viewOf(delegate)).thenReturn(player);
    }

    @After
    public void stop() {
        fixture.close();
    }

    /** The display type the hook gives the player view, with Twitch's crop read as [crop]. */
    private Object fitted() {
        try (MockedStatic<Fill> fill = mockStatic(Fill.class, CALLS_REAL_METHODS)) {
            fill.when(Fill::forceCrop).thenReturn(crop);
            return Fill.mode(mode, delegate);
        }
    }

    @Test
    public void aPlayerFillingTheLandscapeScreenIsCropped() {
        assertSame(crop, fitted());
    }

    @Test
    public void offTwitchsFitStays() {
        Switches.set(Features.PLAYBACK_FILL_SCREEN, false);
        assertSame(mode, fitted());
    }

    @Test
    public void uprightTwitchsFitStays() {
        configuration.orientation = Configuration.ORIENTATION_PORTRAIT;
        assertSame(mode, fitted());
    }

    @Test
    public void besideTheChatTwitchsFitStays() {
        when(player.getWidth()).thenReturn(1600);
        assertSame(mode, fitted());
        when(root.getWidth()).thenReturn(0);
        assertSame("a screen not laid out yet", mode, fitted());
    }

    @Test
    public void inPreviewsAndWithoutAViewTwitchsFitStays() {
        when(container.getId()).thenReturn(99);
        assertSame(mode, fitted());
        fixture.events.when(() -> PlayerEvents.viewOf(delegate)).thenReturn(null);
        assertSame(mode, fitted());
    }

    @Test
    public void inPictureInPictureTwitchsFitStays() {
        Activity activity = mock(Activity.class);
        when(player.getContext()).thenReturn(activity);
        fixture.events.when(() -> PlayerEvents.id(any(), eq("video_presenter_container"))).thenReturn(PlayerFixture.CONTAINER);
        when(activity.isInPictureInPictureMode()).thenReturn(true);
        assertSame(mode, fitted());
        when(activity.isInPictureInPictureMode()).thenReturn(false);
        assertSame(crop, fitted());
    }

    @Test
    public void withoutTwitchsCropTheFitStays() {
        assertNull(Fill.forceCrop());
        assertSame(mode, Fill.mode(mode, delegate));
    }

    @Test
    public void aFailingFitKeepsTwitchsAndTurnsTheFeatureOff() {
        fixture.events.when(() -> PlayerEvents.viewOf(delegate)).thenThrow(new IllegalStateException("bridge"));
        assertSame(mode, fitted());
        assertTrue(Guard.failed(Features.PLAYBACK_FILL_SCREEN));
    }

    @Test
    public void theScreenAroundAFillingPlayerHasNoCutoutPadding() {
        FrameLayout screen = mock(FrameLayout.class);
        when(container.getParent()).thenReturn(screen);
        Fields.playerOnScreen(new Object(), player);
        Fill.pad(screen, 90, 10, 80, 20);
        verify(screen).setPadding(0, 10, 0, 20);
    }

    @Test
    public void otherViewsAndOtherPlayersKeepTheirPadding() {
        FrameLayout screen = mock(FrameLayout.class);
        FrameLayout elsewhere = mock(FrameLayout.class);
        when(container.getParent()).thenReturn(screen);
        Fields.playerOnScreen(new Object(), player);
        Fill.pad(elsewhere, 90, 10, 80, 20);
        verify(elsewhere).setPadding(90, 10, 80, 20);
        when(player.getWidth()).thenReturn(1600);
        Fill.pad(screen, 90, 10, 80, 20);
        verify(screen).setPadding(90, 10, 80, 20);
        Fields.noPlayer();
        Fill.pad(screen, 1, 2, 3, 4);
        verify(screen).setPadding(1, 2, 3, 4);
    }

    @Test
    public void offTheCutoutPaddingStays() {
        FrameLayout screen = mock(FrameLayout.class);
        when(container.getParent()).thenReturn(screen);
        Fields.playerOnScreen(new Object(), player);
        Switches.set(Features.PLAYBACK_FILL_SCREEN, false);
        Fill.pad(screen, 90, 10, 80, 20);
        verify(screen).setPadding(90, 10, 80, 20);
    }

    @Test
    public void aFailingCheckStillPadsTheWayTwitchDoesAndTurnsTheFeatureOff() {
        FrameLayout screen = mock(FrameLayout.class);
        Fields.playerOnScreen(new Object(), player);
        when(player.getResources()).thenThrow(new IllegalStateException("gone"));
        Fill.pad(screen, 90, 10, 80, 20);
        verify(screen).setPadding(90, 10, 80, 20);
        assertTrue(Guard.failed(Features.PLAYBACK_FILL_SCREEN));
    }

    @Test
    public void paddingThatFailsGoesOnToTwitchOnceAndLeavesTheFeatureOn() {
        FrameLayout screen = mock(FrameLayout.class);
        IllegalStateException layout = new IllegalStateException("layout");
        doThrow(layout).doNothing().when(screen).setPadding(90, 10, 80, 20);
        Switches.set(Features.PLAYBACK_FILL_SCREEN, false);
        try {
            Fill.pad(screen, 90, 10, 80, 20);
            org.junit.Assert.fail("Twitch's own error is Twitch's");
        } catch (IllegalStateException thrown) {
            assertSame(layout, thrown);
        }
        verify(screen, times(1)).setPadding(90, 10, 80, 20);
        assertFalse(Guard.failed(Features.PLAYBACK_FILL_SCREEN));
    }
}
