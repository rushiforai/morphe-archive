package io.github.sabopura.violatv.danmaku;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOverlay;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.Fields;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Switches;

/** Unit tests for danmaku.Layer idle-frame optimization, responsive settings, and lifecycle helpers. */
public class LayerTest {
    private View player;
    private ViewGroup container;
    private View video;
    private ViewOverlay overlay;
    private Resources resources;
    private Context context;

    @Before
    public void setUp() {
        Switches.reset();
        Switches.set(Features.DANMAKU_CHAT, true);
        Fields.write(Layer.class, "hostIds", null);

        player = mock(View.class);
        container = mock(ViewGroup.class);
        video = mock(View.class);
        overlay = mock(ViewOverlay.class);
        resources = mock(Resources.class);
        context = mock(Context.class);

        DisplayMetrics dm = new DisplayMetrics();
        dm.scaledDensity = 2f;
        when(resources.getDisplayMetrics()).thenReturn(dm);
        when(resources.getIdentifier(eq("playback_view_container"), eq("id"), any())).thenReturn(7);
        when(resources.getIdentifier(eq("player_pane"), eq("id"), any())).thenReturn(8);

        when(context.getPackageName()).thenReturn("tv.twitch.android.app");
        when(context.getApplicationContext()).thenReturn(context);
        when(player.getContext()).thenReturn(context);
        when(player.getResources()).thenReturn(resources);
        when(player.isAttachedToWindow()).thenReturn(true);
        when(player.getParent()).thenReturn(container);

        when(video.getWidth()).thenReturn(1080);
        when(video.getHeight()).thenReturn(608);
        when(video.getOverlay()).thenReturn(overlay);
        when(container.findViewById(7)).thenReturn(video);
    }

    @After
    public void tearDown() {
        Fields.write(Layer.class, "hostIds", null);
        Switches.reset();
    }

    @Test
    public void idleDrawSkipsSettingsAndResourcesWhileActiveDrawReflectsSettingsImmediately() {
        Layer layer = new Layer(player, container);
        Canvas canvas = mock(Canvas.class);

        // Idle draw before any message: zero Settings / Resources / Canvas work.
        clearInvocations(player, resources, canvas);
        for (int i = 0; i < 60; i++) {
            layer.draw(canvas);
        }
        verify(player, never()).getResources();
        verify(canvas, never()).drawText(anyString(), anyFloat(), anyFloat(), any());

        try (MockedStatic<SystemClock> clock = mockStatic(SystemClock.class)) {
            clock.when(SystemClock::uptimeMillis).thenReturn(1_000L);
            Line line = new Line(false);
            line.piece("hello", null);
            layer.add(line, false);

            // Active flight draws and responds immediately to Settings changes.
            Switches.choose(Features.CHOICE_DANMAKU_CHAT_OPACITY, "50");
            Switches.choose(Features.CHOICE_DANMAKU_CHAT_SPEED, "fast");
            layer.draw(canvas);
            verify(canvas, times(2)).drawText(eq("hello"), anyFloat(), anyFloat(), any());

            // Once flights finish, idle 120Hz draws again do zero Settings/Resources lookups.
            clock.when(SystemClock::uptimeMillis).thenReturn(6_000L);
            layer.run();
            clearInvocations(player, resources, canvas);
            for (int i = 0; i < 60; i++) {
                layer.draw(canvas);
            }
            verify(player, never()).getResources();
            verify(canvas, never()).drawText(anyString(), anyFloat(), anyFloat(), any());
        }
    }

    @Test
    public void contextScreenOfAndNullChoiceBranchesAreCovered() {
        Layer layer = new Layer(player, container);
        assertSame(context, layer.appContext());
        when(player.getContext()).thenReturn(null);
        assertNull(layer.appContext());

        Activity activity = mock(Activity.class);
        when(activity.isFinishing()).thenReturn(false);
        when(activity.isChangingConfigurations()).thenReturn(true);
        when(player.getContext()).thenReturn(activity);
        assertTrue(layer.closing());
        when(activity.isChangingConfigurations()).thenReturn(false);
        assertFalse(layer.closing());

        // Deep ContextWrapper chain (>8 wrappers) terminates cleanly without looping.
        Context deep = activity;
        for (int i = 0; i < 10; i++) {
            ContextWrapper wrap = mock(ContextWrapper.class);
            Context inner = deep;
            when(wrap.getBaseContext()).thenReturn(inner);
            deep = wrap;
        }
        assertNull(Layer.screenOf(deep));

        Switches.choose(Features.CHOICE_DANMAKU_CHAT_COLOR, null);
        assertEquals(Layer.WHITE, Layer.textColor());
    }
}
