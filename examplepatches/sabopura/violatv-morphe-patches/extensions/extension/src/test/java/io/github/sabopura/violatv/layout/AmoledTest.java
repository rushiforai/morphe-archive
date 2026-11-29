package io.github.sabopura.violatv.layout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Activity;
import android.app.Application;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** G9: in dark mode, Twitch's dark greys turn black after each layout; other colours, light mode and kept views stay. */
public class AmoledTest {
    private final Activity activity = mock(Activity.class);
    private final Window window = mock(Window.class);
    private final ViewGroup decor = mock(ViewGroup.class);
    private final Configuration configuration = new Configuration();

    @Before
    public void screen() {
        Switches.reset();
        Switches.set(Features.INTERFACE_AMOLED, true);
        when(activity.getWindow()).thenReturn(window);
        when(window.getDecorView()).thenReturn(decor);
        Resources resources = mock(Resources.class);
        configuration.uiMode = Configuration.UI_MODE_NIGHT_YES;
        when(resources.getConfiguration()).thenReturn(configuration);
        when(resources.getIdentifier(anyString(), anyString(), any())).thenReturn(42);
        when(activity.getResources()).thenReturn(resources);
    }

    @After
    public void reset() {
        Switches.reset();
    }

    /** A plain colour list (android.jar's own valueOf is a stub here). */
    private static ColorStateList colors(int color) {
        ColorStateList list = mock(ColorStateList.class);
        when(list.getDefaultColor()).thenReturn(color);
        return list;
    }

    private static View viewWith(Drawable background, int id) {
        View view = mock(View.class);
        when(view.getBackground()).thenReturn(background);
        when(view.getId()).thenReturn(id);
        return view;
    }

    @Test
    public void theDarkGreysTurnBlackAfterEachLayout() {
        ColorDrawable body = mock(ColorDrawable.class);
        when(body.getColor()).thenReturn(Amoled.GREY_1);
        GradientDrawable card = mock(GradientDrawable.class);
        ColorStateList cardColors = colors(Amoled.GREY_3);
        when(card.getColor()).thenReturn(cardColors);
        ColorDrawable tile = mock(ColorDrawable.class);
        when(tile.getColor()).thenReturn(Amoled.GREY_2);
        View kept = viewWith(tile, 42);
        View bodyView = viewWith(body, 1);
        View cardView = viewWith(card, 2);
        when(decor.getChildCount()).thenReturn(3);
        when(decor.getChildAt(0)).thenReturn(bodyView);
        when(decor.getChildAt(1)).thenReturn(cardView);
        when(decor.getChildAt(2)).thenReturn(kept);
        Amoled.paint(activity, decor);
        verify(body).setColor(Color.BLACK);
        verify(card).setColor(Amoled.NEAR_BLACK);
        verify(tile, never()).setColor(anyInt());
        verify(window).setNavigationBarColor(Color.BLACK);
    }

    @Test
    public void otherColoursLightModeAndOffStayAsTheyAre() {
        assertEquals(0xFF9147FF, Amoled.black(0xFF9147FF));
        Amoled.repaint(null);
        GradientDrawable stateful = mock(GradientDrawable.class);
        ColorStateList states = mock(ColorStateList.class);
        when(states.isStateful()).thenReturn(true);
        when(stateful.getColor()).thenReturn(states);
        Amoled.repaint(stateful);
        GradientDrawable empty = mock(GradientDrawable.class);
        Amoled.repaint(empty);
        GradientDrawable purple = mock(GradientDrawable.class);
        ColorStateList purpleColors = colors(0xFF9147FF);
        when(purple.getColor()).thenReturn(purpleColors);
        Amoled.repaint(purple);
        ColorDrawable white = mock(ColorDrawable.class);
        when(white.getColor()).thenReturn(Color.WHITE);
        Amoled.repaint(white);
        verify(stateful, never()).setColor(anyInt());
        verify(purple, never()).setColor(anyInt());
        verify(white, never()).setColor(anyInt());
        configuration.uiMode = Configuration.UI_MODE_NIGHT_NO;
        Amoled.paint(activity, decor);
        Switches.set(Features.INTERFACE_AMOLED, false);
        configuration.uiMode = Configuration.UI_MODE_NIGHT_YES;
        Amoled.paint(activity, decor);
        verify(window, never()).setNavigationBarColor(anyInt());
        Amoled.walk(viewWith(null, 0), 0);
    }

    @Test
    public void aFailureLeavesTheScreen() {
        when(activity.getResources()).thenThrow(new IllegalStateException("gone"));
        Amoled.paint(activity, decor);
        assertTrue(Guard.failed(Features.INTERFACE_AMOLED));
    }
}
