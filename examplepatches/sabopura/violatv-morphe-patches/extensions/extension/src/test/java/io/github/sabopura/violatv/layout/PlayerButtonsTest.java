package io.github.sabopura.violatv.layout;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Activity;
import android.app.Application;
import android.content.res.Resources;
import android.view.View;
import android.view.ViewGroup;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** G6: the ticked player buttons stay hidden after each layout; the others and a switched-off app are left alone. */
public class PlayerButtonsTest {
    private final Activity activity = mock(Activity.class);
    private final ViewGroup decor = mock(ViewGroup.class);
    private final View clip = mock(View.class);
    private final View cast = mock(View.class);
    private final View share = mock(View.class);
    /** The portrait player's Clip and Cast, under their other names. */
    private final View clipText = mock(View.class);
    private final View castButton = mock(View.class);

    @Before
    public void screen() {
        Switches.reset();
        Switches.set(Features.PLAYBACK_HIDE_BUTTONS, true);
        Resources resources = mock(Resources.class);
        when(activity.getResources()).thenReturn(resources);
        when(activity.getPackageName()).thenReturn("tv.twitch.android.app");
        when(resources.getIdentifier(eq(PlayerButtons.CLIP[0]), eq("id"), anyString())).thenReturn(1);
        when(resources.getIdentifier(eq(PlayerButtons.CAST[0]), eq("id"), anyString())).thenReturn(2);
        when(resources.getIdentifier(eq(PlayerButtons.SHARE[0]), eq("id"), anyString())).thenReturn(3);
        when(resources.getIdentifier(eq(PlayerButtons.CLIP[1]), eq("id"), anyString())).thenReturn(4);
        when(resources.getIdentifier(eq(PlayerButtons.CAST[1]), eq("id"), anyString())).thenReturn(5);
        when(decor.findViewById(4)).thenReturn(clipText);
        when(decor.findViewById(5)).thenReturn(castButton);
        when(decor.findViewById(1)).thenReturn(clip);
        when(decor.findViewById(2)).thenReturn(cast);
        when(decor.findViewById(3)).thenReturn(share);
    }

    @After
    public void reset() {
        Switches.reset();
    }

    @Test
    public void clipAndCastByDefault() {
        PlayerButtons.hide(activity, decor);
        verify(clip).setVisibility(View.GONE);
        verify(cast).setVisibility(View.GONE);
        verify(clipText).setVisibility(View.GONE);
        verify(castButton).setVisibility(View.GONE);
        verify(share, never()).setVisibility(View.GONE);
    }

    @Test
    public void eachTickedButtonGoesOnItsOwn() {
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP, false);
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CAST, false);
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_SHARE, true);
        PlayerButtons.hide(activity, decor);
        verify(share).setVisibility(View.GONE);
        verify(clip, never()).setVisibility(View.GONE);
        verify(cast, never()).setVisibility(View.GONE);
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CAST, true);
        PlayerButtons.hide(activity, decor);
        verify(cast).setVisibility(View.GONE);
        verify(clip, never()).setVisibility(View.GONE);
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP, true);
        PlayerButtons.hide(activity, decor);
        verify(clip).setVisibility(View.GONE);
        verify(share, org.mockito.Mockito.times(3)).setVisibility(View.GONE);
    }

    @Test
    public void hiddenButtonsAndMissingOnesAreLeftAlone() {
        when(clip.getVisibility()).thenReturn(View.GONE);
        when(decor.findViewById(2)).thenReturn(null);
        when(activity.getResources().getIdentifier(eq(PlayerButtons.SHARE[0]), eq("id"), anyString())).thenReturn(0);
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_SHARE, true);
        PlayerButtons.hide(activity, decor);
        verify(clip, never()).setVisibility(View.GONE);
        verify(share, never()).setVisibility(View.GONE);
    }

    @Test
    public void offOrFailingDoesNothing() {
        Switches.set(Features.PLAYBACK_HIDE_BUTTONS, false);
        PlayerButtons.hide(activity, decor);
        verify(clip, never()).setVisibility(View.GONE);
        Switches.set(Features.PLAYBACK_HIDE_BUTTONS, true);
        when(activity.getResources()).thenThrow(new IllegalStateException("destroyed"));
        PlayerButtons.hide(activity, decor);
        assertTrue(Guard.failed(Features.PLAYBACK_HIDE_BUTTONS));
    }

    @Test
    public void startsWatchingScreens() {
        Application app = mock(Application.class);
        try (MockedStatic<ScreenWatch> watch = mockStatic(ScreenWatch.class)) {
            PlayerButtons.start(app);
            watch.verify(() -> ScreenWatch.add(eq(app), org.mockito.ArgumentMatchers.any()));
        }
    }
}
