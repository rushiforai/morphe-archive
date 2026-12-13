package io.github.sabopura.violatv.playback;

import io.github.sabopura.violatv.Fields;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Activity;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Insets;
import android.os.Build;
import android.view.View;
import android.view.WindowInsets;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** Landscape stream cropping (Fill screen) and camera cutout removal (Fill screen / Use the camera cutout area). */
public class FillTest {
    private static final int SCREEN = 2400;
    private static final int SCREEN_HEIGHT = 1080;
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
        Switches.set(Features.PLAYBACK_IGNORE_CUTOUT, false);
        configuration.orientation = Configuration.ORIENTATION_LANDSCAPE;
        player = fixture.theatreView();
        container = (FrameLayout) player.getParent();
        Resources resources = mock(Resources.class);
        when(resources.getConfiguration()).thenReturn(configuration);
        when(player.getResources()).thenReturn(resources);
        root = mock(View.class);
        when(root.getWidth()).thenReturn(SCREEN);
        when(root.getHeight()).thenReturn(SCREEN_HEIGHT);
        when(player.getRootView()).thenReturn(root);
        when(player.getWidth()).thenReturn(2300);
        when(player.getHeight()).thenReturn(SCREEN_HEIGHT);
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
    public void ignoreCutoutAloneDoesNotCropTheVideo() {
        Switches.set(Features.PLAYBACK_FILL_SCREEN, false);
        Switches.set(Features.PLAYBACK_IGNORE_CUTOUT, true);
        assertSame(mode, fitted());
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
    public void besideTheChatCutoutPaddingDropsWhenIgnoreCutoutIsOn() {
        Switches.set(Features.PLAYBACK_FILL_SCREEN, false);
        Switches.set(Features.PLAYBACK_IGNORE_CUTOUT, true);
        FrameLayout screen = mock(FrameLayout.class);
        when(container.getParent()).thenReturn(screen);
        when(player.getWidth()).thenReturn(1500);
        when(player.getHeight()).thenReturn(SCREEN_HEIGHT);
        Fields.playerOnScreen(new Object(), player);
        Fill.pad(screen, 90, 10, 0, 20);
        verify(screen).setPadding(0, 10, 0, 20);

        // Even a narrow stream beside wide chat still fills the screen's height.
        when(player.getWidth()).thenReturn(900);
        Fill.pad(screen, 90, 0, 80, 0);
        verify(screen).setPadding(0, 0, 0, 0);
    }

    @Test
    public void miniPlayerUprightPipSplitScreenAndPreviewsKeepCutoutPadding() {
        Switches.set(Features.PLAYBACK_FILL_SCREEN, false);
        Switches.set(Features.PLAYBACK_IGNORE_CUTOUT, true);
        FrameLayout screen = mock(FrameLayout.class);
        when(container.getParent()).thenReturn(screen);
        Fields.playerOnScreen(new Object(), player);

        // Mini player in a corner.
        when(player.getWidth()).thenReturn(700);
        when(player.getHeight()).thenReturn(400);
        Fill.pad(screen, 90, 10, 80, 20);
        verify(screen, times(1)).setPadding(90, 10, 80, 20);

        // Screen not laid out yet.
        when(root.getWidth()).thenReturn(0);
        when(root.getHeight()).thenReturn(0);
        Fill.pad(screen, 90, 10, 80, 20);
        verify(screen, times(2)).setPadding(90, 10, 80, 20);
        when(root.getWidth()).thenReturn(SCREEN);
        when(root.getHeight()).thenReturn(SCREEN_HEIGHT);
        when(player.getWidth()).thenReturn(1500);
        when(player.getHeight()).thenReturn(SCREEN_HEIGHT);

        // Upright.
        configuration.orientation = Configuration.ORIENTATION_PORTRAIT;
        Fill.pad(screen, 90, 10, 80, 20);
        verify(screen, times(3)).setPadding(90, 10, 80, 20);
        configuration.orientation = Configuration.ORIENTATION_LANDSCAPE;

        // PiP and split screen.
        Activity activity = mock(Activity.class);
        when(player.getContext()).thenReturn(activity);
        fixture.events.when(() -> PlayerEvents.id(any(), eq("video_presenter_container"))).thenReturn(PlayerFixture.CONTAINER);
        when(activity.isInPictureInPictureMode()).thenReturn(true);
        Fill.pad(screen, 90, 10, 80, 20);
        verify(screen, times(4)).setPadding(90, 10, 80, 20);
        when(activity.isInPictureInPictureMode()).thenReturn(false);
        when(activity.isInMultiWindowMode()).thenReturn(true);
        Fill.pad(screen, 90, 10, 80, 20);
        verify(screen, times(5)).setPadding(90, 10, 80, 20);
        when(activity.isInMultiWindowMode()).thenReturn(false);
        Fill.pad(screen, 90, 10, 80, 20);
        verify(screen, times(1)).setPadding(0, 10, 0, 20);

        // Preview outside theatre and null player.
        when(container.getId()).thenReturn(99);
        Fill.pad(screen, 90, 10, 80, 20);
        verify(screen, times(6)).setPadding(90, 10, 80, 20);
        assertFalse(Fill.inLandscapeStream(null));
    }

    @Test
    public void api30KeepsSystemBarInsetsWhileDroppingTheCutout() {
        Switches.set(Features.PLAYBACK_FILL_SCREEN, false);
        Switches.set(Features.PLAYBACK_IGNORE_CUTOUT, true);
        Fill.sdk = Build.VERSION_CODES.R;
        FrameLayout screen = mock(FrameLayout.class);
        when(container.getParent()).thenReturn(screen);
        Fields.playerOnScreen(new Object(), player);

        // Null root insets fall back to zero.
        when(screen.getRootWindowInsets()).thenReturn(null);
        Fill.pad(screen, 90, 10, 0, 20);
        verify(screen).setPadding(0, 10, 0, 20);

        // Camera cutout on the left (90), 3-button navigation bar on the right (126).
        WindowInsets rootInsets = mock(WindowInsets.class);
        Insets bars = insets(0, 126);
        when(rootInsets.getInsets(anyInt())).thenReturn(bars);
        when(screen.getRootWindowInsets()).thenReturn(rootInsets);
        Fill.pad(screen, 90, 10, 126, 20);
        verify(screen).setPadding(0, 10, 126, 20);

        // Bars wider than Twitch's own padding never inflate it.
        when(rootInsets.getInsets(anyInt())).thenReturn(insets(150, 126));
        Fill.pad(screen, 40, 10, 80, 20);
        verify(screen).setPadding(40, 10, 80, 20);
    }

    private static Insets insets(int left, int right) {
        try {
            Insets value = mock(Insets.class);
            java.lang.reflect.Field l = Insets.class.getDeclaredField("left");
            l.setAccessible(true);
            l.setInt(value, left);
            java.lang.reflect.Field r = Insets.class.getDeclaredField("right");
            r.setAccessible(true);
            r.setInt(value, right);
            return value;
        } catch (ReflectiveOperationException error) {
            throw new AssertionError(error);
        }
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
        Switches.set(Features.PLAYBACK_IGNORE_CUTOUT, false);
        Fill.pad(screen, 90, 10, 80, 20);
        verify(screen).setPadding(90, 10, 80, 20);
    }

    @Test
    public void aFailingCheckStillPadsTheWayTwitchDoesAndTurnsTheFeatureOff() {
        FrameLayout screen = mock(FrameLayout.class);
        when(container.getParent()).thenReturn(screen);
        Fields.playerOnScreen(new Object(), player);
        when(player.getResources()).thenThrow(new IllegalStateException("gone"));
        Fill.pad(screen, 90, 10, 80, 20);
        verify(screen).setPadding(90, 10, 80, 20);
        assertTrue(Guard.failed(Features.PLAYBACK_FILL_SCREEN));
    }

    @Test
    public void aFailingCutoutCheckTurnsIgnoreCutoutOff() {
        Switches.set(Features.PLAYBACK_FILL_SCREEN, false);
        Switches.set(Features.PLAYBACK_IGNORE_CUTOUT, true);
        FrameLayout screen = mock(FrameLayout.class);
        when(container.getParent()).thenReturn(screen);
        Fields.playerOnScreen(new Object(), player);
        when(player.getResources()).thenThrow(new IllegalStateException("gone"));
        Fill.pad(screen, 90, 10, 80, 20);
        verify(screen).setPadding(90, 10, 80, 20);
        assertTrue(Guard.failed(Features.PLAYBACK_IGNORE_CUTOUT));
    }

    @Test
    public void paddingThatFailsGoesOnToTwitchOnceAndLeavesTheFeatureOn() {
        FrameLayout screen = mock(FrameLayout.class);
        IllegalStateException layout = new IllegalStateException("layout");
        doThrow(layout).doNothing().when(screen).setPadding(90, 10, 80, 20);
        Switches.set(Features.PLAYBACK_FILL_SCREEN, false);
        Switches.set(Features.PLAYBACK_IGNORE_CUTOUT, false);
        try {
            Fill.pad(screen, 90, 10, 80, 20);
            org.junit.Assert.fail("Twitch's own error is Twitch's");
        } catch (IllegalStateException thrown) {
            assertSame(layout, thrown);
        }
        verify(screen, times(1)).setPadding(90, 10, 80, 20);
        assertFalse(Guard.failed(Features.PLAYBACK_FILL_SCREEN));
        assertFalse(Guard.failed(Features.PLAYBACK_IGNORE_CUTOUT));
    }

    @Test
    public void syncRequestsInsetsOnlyWhenCutoutStateChanges() {
        Switches.set(Features.PLAYBACK_FILL_SCREEN, false);
        Switches.set(Features.PLAYBACK_IGNORE_CUTOUT, false);
        Fill.sync(player);
        verify(player, never()).requestApplyInsets();

        Switches.set(Features.PLAYBACK_IGNORE_CUTOUT, true);
        Fill.sync(player);
        verify(player, times(1)).requestApplyInsets();

        // Same player and state: no repeat request.
        Fill.sync(player);
        verify(player, times(1)).requestApplyInsets();

        // New player view while on: requests once for the new view.
        View other = fixture.theatreView();
        Resources otherRes = mock(Resources.class);
        when(otherRes.getConfiguration()).thenReturn(configuration);
        when(other.getResources()).thenReturn(otherRes);
        when(other.getRootView()).thenReturn(root);
        when(other.getWidth()).thenReturn(1600);
        when(other.getHeight()).thenReturn(SCREEN_HEIGHT);
        Fill.sync(other);
        verify(other, times(1)).requestApplyInsets();

        // Toggled back off: requests insets to restore padding.
        Switches.set(Features.PLAYBACK_IGNORE_CUTOUT, false);
        Fill.sync(other);
        verify(other, times(2)).requestApplyInsets();

        // Leaving resets tracked state.
        Fill.left();
        Switches.set(Features.PLAYBACK_IGNORE_CUTOUT, true);
        Fill.sync(player);
        verify(player, times(2)).requestApplyInsets();
    }

    @Test
    public void syncFailureTurnsTheActiveFeatureOff() {
        Switches.set(Features.PLAYBACK_FILL_SCREEN, false);
        Switches.set(Features.PLAYBACK_IGNORE_CUTOUT, true);
        when(player.getResources()).thenThrow(new IllegalStateException("sync"));
        Fill.sync(player);
        assertTrue(Guard.failed(Features.PLAYBACK_IGNORE_CUTOUT));

        Switches.set(Features.PLAYBACK_FILL_SCREEN, true);
        Fill.sync(player);
        assertTrue(Guard.failed(Features.PLAYBACK_FILL_SCREEN));
    }
}
