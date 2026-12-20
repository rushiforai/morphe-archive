package io.github.sabopura.violatv.appearance;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Map;

import io.github.sabopura.violatv.Fields;
import io.github.sabopura.violatv.playback.Tools;

/** Clear Stage's colours, read from Twitch's named resources, and its line drawings. */
public class StagePartsTest {
    private final Context context = mock(Context.class);
    private final Resources resources = mock(Resources.class);

    @Before
    public void start() {
        ids().clear();
        when(context.getResources()).thenReturn(resources);
        when(context.getPackageName()).thenReturn("tv.twitch.android.app.violatv");
        when(context.getApplicationInfo()).thenReturn(new ApplicationInfo());
        android.util.DisplayMetrics metrics = new android.util.DisplayMetrics();
        metrics.density = 2f;
        when(resources.getDisplayMetrics()).thenReturn(metrics);
    }

    @After
    public void stop() {
        ids().clear();
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Integer> ids() {
        return (Map<String, Integer>) Fields.read(StageColors.class, "IDS");
    }

    @Test
    public void colorsComeFromTwitchsNamesAndFallBackWithoutThem() {
        when(resources.getIdentifier("message_input_view_bg_color", "color", "tv.twitch.android.app.violatv")).thenReturn(1);
        when(context.getColor(1)).thenReturn(0xFF17161D);
        when(resources.getIdentifier("text_base", "color", "tv.twitch.android.app.violatv")).thenReturn(2);
        when(context.getColor(2)).thenThrow(new Resources.NotFoundException("text_base"));
        Typeface inter = mock(Typeface.class);
        when(resources.getIdentifier("roobert_semibold", "font", "tv.twitch.android.app.violatv")).thenReturn(3);
        when(resources.getFont(3)).thenReturn(inter);
        when(resources.getIdentifier("roobert_regular", "font", "tv.twitch.android.app.violatv")).thenReturn(4);
        when(resources.getFont(4)).thenThrow(new Resources.NotFoundException("roobert_regular"));
        ApplicationInfo info = new ApplicationInfo();
        info.icon = 9;
        when(context.getApplicationInfo()).thenReturn(info);
        when(resources.getResourcePackageName(9)).thenReturn("tv.twitch.android.app");
        // Installed under another name, the table keeps Twitch's: the name is looked up there too.
        when(resources.getIdentifier("text_link", "color", "tv.twitch.android.app")).thenReturn(5);
        when(context.getColor(5)).thenReturn(0xFFB3A3F7);
        StageColors colors = new StageColors(context);
        assertEquals(0xFF17161D, colors.face);
        assertEquals("a colour that can't be read keeps Twitch's", 0xFFEFEFF1, colors.text);
        assertEquals(0xFFB3A3F7, colors.accent);
        assertEquals(0xFF1F1F23, colors.sheet);
        assertSame(inter, colors.semibold);
        assertSame(Typeface.DEFAULT, colors.regular);
        // Each id is looked up once.
        new StageColors(context);
        verify(resources).getIdentifier("text_link", "color", "tv.twitch.android.app");
        ids().clear();
        when(resources.getResourcePackageName(9)).thenThrow(new Resources.NotFoundException("icon"));
        assertEquals(0, StageColors.id(context, "color", "text_link"));
        when(resources.getIdentifier("roobert_semibold", "font", "tv.twitch.android.app.violatv")).thenReturn(3);
        when(resources.getFont(3)).thenReturn(null);
        assertSame("no font in the resource", Typeface.DEFAULT_BOLD, new StageColors(context).semibold);
    }

    @Test
    public void theCornersFollowTheLook() {
        assertEquals("Nocturne's 14", 28f, new StageColors(context).corner, 0);
        io.github.sabopura.violatv.core.Switches.set(io.github.sabopura.violatv.core.Features.INTERFACE_NOCTURNE, false);
        try {
            assertEquals("Twitch's card corner, without it", 8f, new StageColors(context).corner, 0);
            ids().clear();
            when(resources.getIdentifier("card_radius", "dimen", "tv.twitch.android.app.violatv")).thenReturn(7);
            when(resources.getDimension(7)).thenReturn(10f);
            assertEquals(10f, new StageColors(context).corner, 0);
            ids().clear();
            when(resources.getDimension(7)).thenThrow(new Resources.NotFoundException("card_radius"));
            assertEquals(8f, new StageColors(context).corner, 0);
        } finally {
            io.github.sabopura.violatv.core.Switches.reset();
        }
    }

    @Test
    public void colorsMixChannelByChannel() {
        assertEquals(0xFF000000, StageColors.mix(0xFF000000, 0xFFFFFFFF, 0));
        assertEquals(0xFFFFFFFF, StageColors.mix(0xFF000000, 0xFFFFFFFF, 1));
        assertEquals(0xFF808080, StageColors.mix(0xFF000000, 0xFFFFFFFF, 0.5f));
        assertEquals(0x80FF0000, StageColors.mix(0x00FF0000, 0xFFFF0000, 0.5f));
    }

    @Test
    public void wordsInBothLanguages() {
        StageColors colors = new StageColors(context);
        java.util.Locale before = java.util.Locale.getDefault();
        try {
            java.util.Locale.setDefault(java.util.Locale.ENGLISH);
            assertEquals("More", colors.text("More", "その他"));
            java.util.Locale.setDefault(java.util.Locale.JAPANESE);
            assertEquals("その他", colors.text("More", "その他"));
        } finally {
            java.util.Locale.setDefault(before);
        }
    }

    @Test
    public void everyToolHasALineDrawing() {
        String[] icons = {Tools.RELOAD, Tools.SLEEP, Tools.QUALITY, Tools.AUDIO_ONLY, Tools.CAPTIONS, Tools.SPEED,
            Tools.DANMAKU, Tools.MUTE, Tools.LOCK, Tools.CHAPTERS, StageIcon.MORE, StageIcon.PIN, StageIcon.PINNED};
        for (String icon : icons) {
            for (boolean active : new boolean[] {false, true}) {
                StageIcon drawing = new StageIcon(icon, 0xFFFFFFFF);
                drawing.set(icon, active);
                drawing.onBoundsChange(new android.graphics.Rect());
                Canvas canvas = mock(Canvas.class);
                drawing.draw(canvas);
                verify(canvas, atLeastOnce()).drawPath(any(Path.class), any(Paint.class));
                if (Tools.DANMAKU.equals(icon) && !active) {
                    verify(canvas).saveLayer(anyFloat(), anyFloat(), anyFloat(), anyFloat(), eq(null));
                    verify(canvas, atLeastOnce()).drawLine(anyFloat(), anyFloat(), anyFloat(), anyFloat(), any(Paint.class));
                } else {
                    verify(canvas, never()).saveLayer(anyFloat(), anyFloat(), anyFloat(), anyFloat(), eq(null));
                }
            }
        }
        Path path = mock(Path.class);
        StageIcon.trace("unknown", false, path);
        StageIcon.fill(Tools.RELOAD, path);
        verify(path, never()).moveTo(anyFloat(), anyFloat());
    }

    @Test
    public void anIconRedrawsOnlyWhenItChanges() {
        StageIcon drawing = new StageIcon(StageIcon.MORE, 0xFFFFFFFF);
        assertFalse(drawing.set(StageIcon.MORE, false));
        assertTrue(drawing.set(Tools.RELOAD, false));
        assertTrue(drawing.set(Tools.RELOAD, true));
        drawing.setColor(0xFFFFFFFF);
        drawing.setColor(0xFF000000);
        drawing.setAlpha(128);
        drawing.setColorFilter(null);
        assertEquals(android.graphics.PixelFormat.TRANSLUCENT, drawing.getOpacity());
    }
}
