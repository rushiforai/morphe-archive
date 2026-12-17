package io.github.sabopura.violatv.ui;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.DisplayMetrics;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Switches;

public class CaptionPreviewTest {
    private Resources resources;
    private DisplayMetrics metrics;
    private Context context;

    @Before
    public void setUp() {
        Switches.reset();
        resources = mock(Resources.class);
        Configuration configuration = new Configuration();
        configuration.uiMode = Configuration.UI_MODE_NIGHT_YES;
        metrics = new DisplayMetrics();
        metrics.density = 2f;
        metrics.scaledDensity = 2f;
        when(resources.getConfiguration()).thenReturn(configuration);
        when(resources.getDisplayMetrics()).thenReturn(metrics);
        context = mock(Context.class);
        when(context.getResources()).thenReturn(resources);
        when(context.getApplicationInfo()).thenReturn(new ApplicationInfo());
        when(context.getPackageName()).thenReturn("tv.twitch.android.app");
    }

    @After
    public void tearDown() {
        Switches.reset();
    }

    @Test
    public void drawsMiniatureVideoAndBelowStrip() {
        CaptionPreview preview = spy(new CaptionPreview(context, Palette.of(context), TwitchStyle.of(context), true));
        doReturn(resources).when(preview).getResources();
        assertEquals(184, preview.heightDp());

        RectF box = new RectF(0f, 0f, 900f, 368f);
        Canvas canvas = mock(Canvas.class);
        preview.draw(canvas, box);
        verify(canvas, atLeastOnce()).drawRect(any(RectF.class), any(Paint.class));
        verify(canvas, atLeastOnce()).drawRect(anyFloat(), anyFloat(), anyFloat(), anyFloat(), any(Paint.class));

        // Zero density falls back safely to 1f
        metrics.density = 0f;
        preview.draw(canvas, box);
    }
}
