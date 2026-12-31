package io.github.sabopura.violatv.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.util.DisplayMetrics;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Switches;

/** The previews of Home and the player follow their switches and checks; the stand-in emote draws. */
public class PreviewTest {
    @Before
    @After
    public void reset() {
        Switches.reset();
    }

    @Test
    public void theViewerCountIsShortAsTwitchWritesItOrInFull() {
        assertEquals("1.2万人が視聴中", HomePreview.viewers(false, true));
        assertEquals("12,345人が視聴中", HomePreview.viewers(true, true));
        assertEquals("12.3K viewers", HomePreview.viewers(false, false));
        assertEquals("12,345 viewers", HomePreview.viewers(true, false));
    }

    @Test
    public void aPartIsHiddenOnlyWhileItsSwitchIsOnAndItIsTicked() {
        assertFalse(HomePreview.hidden(Features.CHECK_INTERFACE_NAV_BAR_CREATE));
        Switches.set(Features.INTERFACE_NAV_BAR, true);
        assertTrue(HomePreview.hidden(Features.CHECK_INTERFACE_NAV_BAR_CREATE));
        assertFalse(HomePreview.hidden(Features.CHECK_INTERFACE_NAV_BAR_LABELS));
        assertFalse(PlayerPreview.hidden(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP));
        Switches.set(Features.PLAYBACK_HIDE_BUTTONS, true);
        assertTrue(PlayerPreview.hidden(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP));
        assertFalse(PlayerPreview.hidden(Features.CHECK_PLAYBACK_HIDE_BUTTONS_SHARE));
        assertFalse("the settings button never goes", PlayerPreview.hidden(PlayerPreview.CHECKS[0]));
    }

    @Test
    public void theStandInEmoteTakesAlphaAndFilters() {
        // Its drawing runs on a device, in the chat's preview: android.jar's stubs give a drawable no bounds.
        ChatPreview.Face face = new ChatPreview.Face();
        face.setAlpha(128);
        face.setColorFilter(null);
        assertEquals(PixelFormat.TRANSLUCENT, face.getOpacity());
    }

    @Test public void selectedTabIsCenteredOnTheHomeIconWithAndWithoutLabels() {
        Context context = mock(Context.class);
        Resources res = mock(Resources.class);
        DisplayMetrics dm = new DisplayMetrics();
        dm.density = 1;
        when(res.getDisplayMetrics()).thenReturn(dm);
        Switches.set(Features.INTERFACE_NOCTURNE, true);
        Switches.set(Features.INTERFACE_NAV_BAR, true);
        RectF box = mock(RectF.class);
        box.left = 20;
        box.bottom = 200;
        when(box.width()).thenReturn(320f);
        try (org.mockito.MockedConstruction<RectF> shapes = Mockito.mockConstruction(RectF.class)) {
            HomePreview preview = spy(new HomePreview(context, mock(Palette.class), mock(TwitchStyle.class), true, true));
            doReturn(res).when(preview).getResources();
            RectF pill = shapes.constructed().get(shapes.constructed().size() - 1);
            preview.draw(mock(Canvas.class), box);
            verify(pill).set(33f, 149f, 87f, 179f);
            Switches.tick(Features.CHECK_INTERFACE_NAV_BAR_LABELS, true);
            preview.draw(mock(Canvas.class), box);
            verify(pill).set(33f, 157f, 87f, 187f);
            HomePreview stock = spy(new HomePreview(context, mock(Palette.class), mock(TwitchStyle.class), true, false));
            doReturn(res).when(stock).getResources();
            RectF bare = shapes.constructed().get(shapes.constructed().size() - 1);
            stock.draw(mock(Canvas.class), box);
            verify(bare, Mockito.never()).set(33f, 157f, 87f, 187f);
            Switches.set(Features.INTERFACE_NOCTURNE, false);
            preview.draw(mock(Canvas.class), box);
            verify(pill).set(33f, 157f, 87f, 187f);
        }
    }

    @Test public void thePlayerDrawsTheAvailableIcon() {
        Context context = mock(Context.class);
        Resources res = mock(Resources.class);
        DisplayMetrics dm = new DisplayMetrics();
        dm.density = 2;
        when(res.getDisplayMetrics()).thenReturn(dm);
        TwitchStyle style = mock(TwitchStyle.class);
        Drawable icon = mock(Drawable.class);
        when(style.icon("settings", Features.ICON_PLAY, 0xffffffff)).thenReturn(icon);
        PlayerPreview preview = spy(new PlayerPreview(context, mock(Palette.class), style, false));
        doReturn(res).when(preview).getResources();
        Canvas canvas = mock(Canvas.class);
        preview.draw(canvas, new RectF());
        verify(icon).draw(canvas);
    }

    @Test public void homeRespectsTheCreateButtonSwitchAndChatDrawsItsTools() {
        Switches.set(Features.INTERFACE_NAV_BAR, false);
        Switches.set(Features.INTERFACE_CLEAR_STAGE, true);
        Switches.choose(Features.CHOICE_INTERFACE_CLEAR_STAGE_PLACE, "row");
        Resources resources = mock(Resources.class);
        DisplayMetrics metrics = new DisplayMetrics();
        metrics.density = 2;
        when(resources.getDisplayMetrics()).thenReturn(metrics);
        Context context = mock(Context.class);
        Palette palette = mock(Palette.class);
        TwitchStyle style = mock(TwitchStyle.class);
        HomePreview home = spy(new HomePreview(context, palette, style, true, true));
        NocturnePreview chat = spy(new NocturnePreview(context, palette, style, true));
        doReturn(resources).when(home).getResources();
        doReturn(resources).when(chat).getResources();
        RectF box = mock(RectF.class);
        box.right = 800;
        box.bottom = 500;
        when(box.width()).thenReturn(800f);
        Canvas canvas = mock(Canvas.class);
        home.draw(canvas, box);
        verify(style).icon(Mockito.eq("plus"), Mockito.eq(Features.ICON_APP), Mockito.anyInt());
        Mockito.clearInvocations(style);
        Switches.set(Features.INTERFACE_NAV_BAR, true);
        Switches.tick(Features.CHECK_INTERFACE_NAV_BAR_CREATE, true);
        home.draw(canvas, box);
        verify(style, Mockito.never()).icon(Mockito.eq("plus"), Mockito.anyInt(), Mockito.anyInt());
        chat.draw(canvas, box);
        verify(canvas).drawText(Mockito.eq("メッセージを送信"), Mockito.anyFloat(), Mockito.anyFloat(), Mockito.any(Paint.class));
    }
}
