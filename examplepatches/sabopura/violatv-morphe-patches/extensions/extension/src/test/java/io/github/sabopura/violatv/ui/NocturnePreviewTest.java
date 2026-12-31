package io.github.sabopura.violatv.ui;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.util.DisplayMetrics;

import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;

import io.github.sabopura.violatv.appearance.Nocturne;
import io.github.sabopura.violatv.appearance.ReadableNames;
import io.github.sabopura.violatv.appearance.StageIcon;
import io.github.sabopura.violatv.appearance.StreamTint;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Switches;
import io.github.sabopura.violatv.playback.Tools;

/** The appearance's preview shows Twitch's or Nocturne's colours, black with AMOLED, and the names as the chat draws them. */
public class NocturnePreviewTest {
    @Before
    @After
    public void reset() {
        Switches.reset();
    }

    @Test
    public void itsColoursFollowTheLookTheModeAndTheBlackBackground() {
        assertEquals(Nocturne.BG, NocturnePreview.colors(true, true, false)[0]);
        assertEquals(Nocturne.ACC, NocturnePreview.colors(true, true, false)[5]);
        assertEquals(Nocturne.DAY_BG, NocturnePreview.colors(true, false, false)[0]);
        assertEquals(0xFF18181B, NocturnePreview.colors(false, true, false)[0]);
        assertEquals(0xFFFFFFFF, NocturnePreview.colors(false, false, true)[0]);
        assertEquals(0xFF000000, NocturnePreview.colors(true, true, true)[0]);
        assertEquals(0xFF000000, NocturnePreview.colors(false, true, true)[0]);
        assertArrayEquals(NocturnePreview.colors(true, true, false), NocturnePreview.colors(true, true, false));
    }

    @Test
    public void aDarkNameIsDrawnReadableOnlyWhileBothSwitchesAreOn() {
        int navy = NocturnePreview.NAME_COLORS[0];
        assertEquals(ReadableNames.readable(navy, Nocturne.BG), NocturnePreview.name(navy, Nocturne.BG));
        assertNotEquals(navy, NocturnePreview.name(navy, Nocturne.BG));
        Switches.set(Features.INTERFACE_READABLE_NAMES, false);
        assertEquals(navy, NocturnePreview.name(navy, Nocturne.BG));
        Switches.set(Features.INTERFACE_READABLE_NAMES, true);
        Switches.set(Features.INTERFACE_NOCTURNE, false);
        assertEquals(navy, NocturnePreview.name(navy, Nocturne.BG));
        // With Stream Tint on, as in the app: readable on the lightest its glow can make the chat.
        Switches.set(Features.INTERFACE_NOCTURNE, true);
        Switches.set(Features.INTERFACE_STREAM_TINT, true);
        assertEquals(ReadableNames.readable(navy, StreamTint.under(Nocturne.BG)), NocturnePreview.name(navy, Nocturne.BG));
        assertNotEquals(ReadableNames.readable(navy, Nocturne.BG), NocturnePreview.name(navy, Nocturne.BG));
    }

    /** A preview whose resources say [night], on a context with Twitch's fonts missing (the system's stand in). */
    private static NocturnePreview preview(boolean night, boolean japanese) {
        Resources resources = mock(Resources.class);
        Configuration configuration = new Configuration();
        configuration.uiMode = night ? Configuration.UI_MODE_NIGHT_YES : Configuration.UI_MODE_NIGHT_NO;
        when(resources.getConfiguration()).thenReturn(configuration);
        when(resources.getIdentifier(anyString(), anyString(), anyString())).thenReturn(0);
        DisplayMetrics metrics = new DisplayMetrics();
        metrics.density = 2.625f;
        when(resources.getDisplayMetrics()).thenReturn(metrics);
        Context context = mock(Context.class);
        when(context.getResources()).thenReturn(resources);
        when(context.getApplicationInfo()).thenReturn(new ApplicationInfo());
        NocturnePreview preview = spy(new NocturnePreview(context, Palette.of(context), TwitchStyle.of(context), japanese));
        doReturn(resources).when(preview).getResources();
        return preview;
    }

    @Test
    public void previewSunIsOverTheHillsToTheRightOfThePauseButton() {
        Canvas canvas = mock(Canvas.class);
        RectF box = mock(RectF.class);
        box.left = 20;
        box.top = 50;
        when(box.width()).thenReturn(800f);
        preview(true, true).draw(canvas, box);
        org.mockito.Mockito.verify(canvas).drawCircle(org.mockito.ArgumentMatchers.eq(612f),
                org.mockito.ArgumentMatchers.eq(176f), org.mockito.ArgumentMatchers.eq(36.75f),
                org.mockito.ArgumentMatchers.any(android.graphics.Paint.class));
    }

    @Test
    public void itDrawsInBothLooksBothModesAndBothLanguages() {
        // Its drawing runs on the JVM here (android.jar's stubs draw nothing): every line of it, each way.
        RectF box = new RectF();
        for (boolean nocturne : new boolean[] {true, false}) {
            Switches.set(Features.INTERFACE_NOCTURNE, nocturne);
            preview(true, false).draw(new Canvas(), box);
            preview(false, true).draw(new Canvas(), box);
        }
        assertEquals(236, preview(true, false).heightDp());
    }

    @Test
    public void itDrawsClearStagesToolsInTheBarInARowOrNotAtAll() {
        RectF box = new RectF();
        for (String place : new String[] {"bar", "row"}) {
            Switches.choose(Features.CHOICE_INTERFACE_CLEAR_STAGE_PLACE, place);
            for (boolean nocturne : new boolean[] {true, false}) {
                Switches.set(Features.INTERFACE_NOCTURNE, nocturne);
                preview(true, false).draw(new Canvas(), box);
            }
        }
        Switches.set(Features.INTERFACE_CLEAR_STAGE, false);
        preview(true, false).draw(new Canvas(), box);
    }

    @Test
    public void theRowKeepsMoreWhenFullOrWhenEveryToolIsHidden() {
        Switches.set(Features.INTERFACE_CLEAR_STAGE, true);
        Switches.choose(Features.CHOICE_INTERFACE_CLEAR_STAGE_PLACE, "row");
        Switches.set(Features.PLAYBACK_MUTE_LOCK, true);
        for (int available : new int[]{Tools.ALL.length, 5, 0}) {
            if (available == 5) Switches.list(Features.LIST_INTERFACE_CLEAR_STAGE_HIDDEN,
                    new String[]{Tools.CAPTIONS, Tools.SPEED, Tools.CHAPTERS, Tools.CATCH_UP, Tools.DANMAKU});
            if (available == 0) Switches.list(Features.LIST_INTERFACE_CLEAR_STAGE_HIDDEN, Tools.ALL);
            List<Object> tools = new ArrayList<>();
            try (org.mockito.MockedStatic<Tools> support = org.mockito.Mockito.mockStatic(Tools.class, org.mockito.Mockito.CALLS_REAL_METHODS);
                 MockedConstruction<StageIcon> icons = org.mockito.Mockito.mockConstruction(StageIcon.class,
                         (icon, call) -> tools.add(call.arguments().get(0)))) {
                support.when(() -> Tools.supported(anyString())).thenReturn(true);
                support.when(() -> Tools.supported(Tools.QUALITY)).thenReturn(false);
                preview(true, false).draw(new Canvas(), new RectF());
                assertEquals(available == 0 ? 1 : 5, icons.constructed().size());
                assertFalse(tools.contains(Tools.QUALITY));
                assertEquals(available == 5 ? Tools.LOCK : StageIcon.MORE, tools.get(tools.size() - 1));
            }
        }
    }

    @Test
    public void streamTintTintsTheScreenSurfacesAndAccentButLeavesBlackAndTexts() {
        int[] plain = NocturnePreview.colors(true, true, false);
        assertSame("off, nothing changes", plain, NocturnePreview.tinted(plain, true));
        Switches.set(Features.INTERFACE_STREAM_TINT, true);
        int[] tinted = NocturnePreview.tinted(plain, true);
        assertEquals(8, tinted.length);
        for (int i : new int[] {0, 1, 5}) assertNotEquals(plain[i], tinted[i]);
        for (int i : new int[] {2, 3, 4, 6}) assertEquals(plain[i], tinted[i]);
        assertTrue("a glow at night", tinted[7] >>> 24 > 0);
        assertEquals("none by day", 0, NocturnePreview.tinted(NocturnePreview.colors(true, false, false), false)[7] >>> 24);
        int[] black = NocturnePreview.colors(true, true, true);
        int[] blackTinted = NocturnePreview.tinted(black, true);
        assertEquals("black stays black, with no glow", Color.BLACK, blackTinted[0]);
        assertEquals(0, blackTinted[7]);
        // Drawn with its glow, at night and by day.
        preview(true, false).draw(new Canvas(), new RectF());
        preview(false, false).draw(new Canvas(), new RectF());
    }
}
