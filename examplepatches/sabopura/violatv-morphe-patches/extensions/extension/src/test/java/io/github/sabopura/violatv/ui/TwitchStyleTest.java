package io.github.sabopura.violatv.ui;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;

import org.junit.Before;
import org.junit.Test;

/** Twitch's fonts and icons are found by name; whatever is missing falls back to ViolaTV's own. */
public class TwitchStyleTest {
    private static final int ICON = 3;
    private static final String TWITCH = "tv.twitch.android.app";

    private Context context;
    private Resources resources;

    @Before
    public void setUp() {
        context = mock(Context.class);
        resources = mock(Resources.class);
        ApplicationInfo info = new ApplicationInfo();
        info.icon = ICON;
        when(context.getResources()).thenReturn(resources);
        when(context.getApplicationInfo()).thenReturn(info);
        when(resources.getResourcePackageName(ICON)).thenReturn(TWITCH);
    }

    @Test
    public void twitchsFontsAndIconsAreUsed() {
        Typeface regular = mock(Typeface.class);
        Typeface semibold = mock(Typeface.class);
        Drawable back = mock(Drawable.class);
        when(back.mutate()).thenReturn(back);
        when(resources.getIdentifier("roobert_regular", "font", TWITCH)).thenReturn(10);
        when(resources.getIdentifier("roobert_semibold", "font", TWITCH)).thenReturn(11);
        when(resources.getIdentifier("navigation_icon_back", "drawable", TWITCH)).thenReturn(12);
        when(resources.getFont(10)).thenReturn(regular);
        when(resources.getFont(11)).thenReturn(semibold);
        when(resources.getDrawable(12, null)).thenReturn(back);
        TwitchStyle style = TwitchStyle.of(context);
        assertSame(regular, style.regular);
        assertSame(semibold, style.semibold);
        assertSame(back, style.icon("navigation_icon_back", Glyph.BACK, 0xffffffff));
        verify(back).setTintList(any());
    }

    @Test
    public void whatTwitchLacksFallsBackToViolaTVsOwn() {
        when(resources.getIdentifier("roobert_semibold", "font", TWITCH)).thenReturn(11);
        when(resources.getFont(11)).thenThrow(new Resources.NotFoundException("gone"));
        when(resources.getIdentifier("search", "drawable", TWITCH)).thenReturn(13);
        when(resources.getDrawable(13, null)).thenThrow(new Resources.NotFoundException("gone"));
        TwitchStyle style = TwitchStyle.of(context);
        assertSame(Typeface.DEFAULT, style.regular);
        assertSame(Typeface.DEFAULT_BOLD, style.semibold);
        assertTrue(style.icon("search", Glyph.SEARCH, 0xffffffff) instanceof Glyph);
        assertTrue(style.icon("navigation_icon_back", Glyph.BACK, 0xffffffff) instanceof Glyph);
        // A picture Twitch lacks, or one its table names but can't load, is none.
        when(resources.getIdentifier("golden_kappa", "drawable", TWITCH)).thenReturn(14);
        when(resources.getDrawable(14, null)).thenThrow(new Resources.NotFoundException("gone"));
        assertNull(style.image("golden_kappa"));
        assertNull(style.image("missing"));
    }

    @Test
    public void withoutTheAppsIconViolaTVsOwnIsUsed() {
        when(resources.getResourcePackageName(ICON)).thenThrow(new Resources.NotFoundException("no icon"));
        TwitchStyle style = TwitchStyle.of(context);
        assertSame(Typeface.DEFAULT, style.regular);
        assertTrue(style.icon("search", Glyph.SEARCH, 0xffffffff) instanceof Glyph);
    }
}
