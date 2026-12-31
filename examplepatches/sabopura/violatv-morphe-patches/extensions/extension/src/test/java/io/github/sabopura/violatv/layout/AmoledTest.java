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
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import io.github.sabopura.violatv.appearance.Nocturne;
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
        Amoled.PAINTED.clear();
        Amoled.BARS.clear();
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
        when(body.mutate()).thenReturn(body);
        GradientDrawable card = mock(GradientDrawable.class);
        when(card.mutate()).thenReturn(card);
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
        verify(body).mutate();
        verify(card).setColor(Amoled.NEAR_BLACK);
        verify(tile, never()).setColor(anyInt());
        verify(window).setNavigationBarColor(Color.BLACK);
    }

    @Test
    public void otherColoursLightModeAndOffStayAsTheyAre() {
        assertEquals(0xFF9147FF, Amoled.black(0xFF9147FF));
        assertEquals("with Nocturne also on, its screen turns black too", Color.BLACK, Amoled.black(Nocturne.BG));
        Amoled.repaint(null, new java.util.HashMap<>());
        GradientDrawable stateful = mock(GradientDrawable.class);
        ColorStateList states = mock(ColorStateList.class);
        when(states.isStateful()).thenReturn(true);
        when(stateful.getColor()).thenReturn(states);
        Amoled.repaint(stateful, new java.util.HashMap<>());
        GradientDrawable empty = mock(GradientDrawable.class);
        Amoled.repaint(empty, new java.util.HashMap<>());
        GradientDrawable purple = mock(GradientDrawable.class);
        ColorStateList purpleColors = colors(0xFF9147FF);
        when(purple.getColor()).thenReturn(purpleColors);
        Amoled.repaint(purple, new java.util.HashMap<>());
        ColorDrawable white = mock(ColorDrawable.class);
        when(white.getColor()).thenReturn(Color.WHITE);
        Amoled.repaint(white, new java.util.HashMap<>());
        verify(stateful, never()).setColor(anyInt());
        verify(purple, never()).setColor(anyInt());
        verify(white, never()).setColor(anyInt());
        configuration.uiMode = Configuration.UI_MODE_NIGHT_NO;
        Amoled.paint(activity, decor);
        Switches.set(Features.INTERFACE_AMOLED, false);
        configuration.uiMode = Configuration.UI_MODE_NIGHT_YES;
        Amoled.paint(activity, decor);
        verify(window, never()).setNavigationBarColor(anyInt());
        Amoled.walk(viewWith(null, 0), 0, new java.util.HashMap<>());
    }

    /** A plain colour drawable that keeps the colour set on it. */
    private static ColorDrawable plain(int color) {
        ColorDrawable drawable = mock(ColorDrawable.class);
        int[] now = {color};
        when(drawable.getColor()).thenAnswer(call -> now[0]);
        org.mockito.Mockito.doAnswer(call -> now[0] = call.getArgument(0)).when(drawable).setColor(anyInt());
        when(drawable.mutate()).thenReturn(drawable);
        return drawable;
    }

    @Test
    public void chatVeilKeepsItsAlphaAndRestoresItsThemeColour() {
        ColorDrawable veil = plain(0xD90C0B11);
        when(decor.getBackground()).thenReturn(veil);
        Amoled.paint(activity, decor);
        assertEquals(0xD9000000, veil.getColor());
        Amoled.paint(activity, decor);
        Switches.set(Features.INTERFACE_AMOLED, false);
        Amoled.paint(activity, decor);
        assertEquals(0xD90C0B11, veil.getColor());
        assertEquals(0x800C0B11, Amoled.black(0x800C0B11));
        assertEquals(0xD917161D, Amoled.black(0xD917161D));
    }

    @Test
    public void turnedOffOrOutOfDarkModeWhatWasPaintedGetsItsColourBack() {
        ColorDrawable body = plain(Amoled.GREY_1), repainted = plain(Amoled.GREY_2);
        when(decor.getChildCount()).thenReturn(2);
        View bodyView = viewWith(body, 1), repaintedView = viewWith(repainted, 2);
        when(decor.getChildAt(0)).thenReturn(bodyView);
        when(decor.getChildAt(1)).thenReturn(repaintedView);
        when(window.getNavigationBarColor()).thenReturn(0xFF123456);
        Amoled.paint(activity, decor);
        assertEquals(Color.BLACK, body.getColor());
        when(window.getNavigationBarColor()).thenReturn(Color.BLACK);
        // Twitch painted one again meanwhile: that one stays Twitch's.
        repainted.setColor(Color.WHITE);
        Switches.set(Features.INTERFACE_AMOLED, false);
        Amoled.paint(activity, decor);
        assertEquals(Amoled.GREY_1, body.getColor());
        assertEquals(Color.WHITE, repainted.getColor());
        verify(window).setNavigationBarColor(0xFF123456);
        assertTrue(Amoled.PAINTED.isEmpty());
        // Again: nothing more to put back.
        Amoled.paint(activity, decor);
        verify(window, org.mockito.Mockito.times(1)).setNavigationBarColor(0xFF123456);
        // On again, out of dark mode: the same.
        Switches.set(Features.INTERFACE_AMOLED, true);
        Amoled.paint(activity, decor);
        assertEquals(Color.BLACK, body.getColor());
        configuration.uiMode = Configuration.UI_MODE_NIGHT_NO;
        when(window.getNavigationBarColor()).thenReturn(Color.WHITE);
        Amoled.paint(activity, decor);
        assertEquals(Amoled.GREY_1, body.getColor());
        verify(window, never()).setNavigationBarColor(Color.WHITE);
    }

    @Test
    public void aLightScreenGivesBackItsOwnOnlyAndTheDarkOneStaysBlack() {
        // A light screen (a sign-in page, say) laid out over the main screen gave back every screen's black (QA 1.1.0, Q13b).
        ColorDrawable body = plain(Amoled.GREY_1);
        View bodyView = viewWith(body, 1);
        when(decor.getChildCount()).thenReturn(1);
        when(decor.getChildAt(0)).thenReturn(bodyView);
        Amoled.paint(activity, decor);
        assertEquals(Color.BLACK, body.getColor());
        Activity light = mock(Activity.class);
        Window lightWindow = mock(Window.class);
        when(light.getWindow()).thenReturn(lightWindow);
        Resources lightResources = mock(Resources.class);
        Configuration day = new Configuration();
        day.uiMode = Configuration.UI_MODE_NIGHT_NO;
        when(lightResources.getConfiguration()).thenReturn(day);
        when(light.getResources()).thenReturn(lightResources);
        Amoled.paint(light, mock(ViewGroup.class));
        assertEquals("the dark screen's background stays black", Color.BLACK, body.getColor());
        Switches.set(Features.INTERFACE_AMOLED, false);
        Amoled.paint(activity, decor);
        assertEquals(Amoled.GREY_1, body.getColor());
    }

    @Test
    public void aFailureLeavesTheScreen() {
        when(activity.getResources()).thenThrow(new IllegalStateException("gone"));
        Amoled.paint(activity, decor);
        assertTrue(Guard.failed(Features.INTERFACE_AMOLED));
    }
}
