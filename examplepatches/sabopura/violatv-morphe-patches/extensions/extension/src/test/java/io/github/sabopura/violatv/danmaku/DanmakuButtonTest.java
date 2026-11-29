package io.github.sabopura.violatv.danmaku;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.Toast;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Locale;

import io.github.sabopura.violatv.Fields;
import io.github.sabopura.violatv.core.Applied;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.ui.SettingsActivity;

/** The player's danmaku button: there with both features in and its switch on, beside the gear, and it turns danmaku. */
public class DanmakuButtonTest {
    private static final String PACKAGE = "tv.twitch.android.app";
    private final Context context = mock(Context.class);
    private final Resources.Theme theme = mock(Resources.Theme.class);
    private final Resources resources = mock(Resources.class);
    private final ViewGroup parent = mock(ViewGroup.class);
    private final View gear = mock(View.class);
    private final ViewTreeObserver observer = mock(ViewTreeObserver.class);
    private final SharedPreferences stored = mock(SharedPreferences.class);
    private final SharedPreferences.Editor editor = mock(SharedPreferences.Editor.class);
    private MockedStatic<Applied> ledger;
    private Object preferencesBefore;
    private Locale localeBefore;

    @Before
    public void setUp() throws ReflectiveOperationException {
        reset();
        ledger = mockStatic(Applied.class);
        patchedWith("danmaku.chat", "danmaku.button");
        when(context.getTheme()).thenReturn(theme);
        when(context.getPackageName()).thenReturn(PACKAGE);
        when(context.getApplicationContext()).thenReturn(context);
        when(theme.resolveAttribute(anyInt(), any(), anyBoolean())).thenReturn(true);
        when(resources.getIdentifier(DanmakuButton.GEAR, "id", PACKAGE)).thenReturn(5);
        DisplayMetrics metrics = new DisplayMetrics();
        metrics.density = 2f;
        when(resources.getDisplayMetrics()).thenReturn(metrics);
        when(parent.findViewById(5)).thenReturn(gear);
        when(stored.edit()).thenReturn(editor);
        when(editor.putBoolean(anyString(), anyBoolean())).thenReturn(editor);
        preferencesBefore = Fields.read(Settings.class, "preferences");
        Fields.write(Settings.class, "preferences", stored);
        localeBefore = Locale.getDefault();
        Locale.setDefault(Locale.ENGLISH);
    }

    @After
    public void tearDown() throws ReflectiveOperationException {
        ledger.close();
        Fields.write(Settings.class, "preferences", preferencesBefore);
        Locale.setDefault(localeBefore);
        reset();
    }

    private static void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        Fields.write(Settings.class, "enabled", Features.DEFAULT_ON.clone());
        Fields.write(DanmakuButton.class, "patched", null);
        Fields.write(Danmaku.class, "current", null);
    }

    private void patchedWith(String... features) {
        StringBuilder applied = new StringBuilder();
        for (String feature : features) applied.append(applied.length() == 0 ? "" : ",").append('"').append(feature).append("\":[]");
        ledger.when(Applied::json).thenReturn("{\"twitch\":\"32.2.0\",\"applied\":{" + applied + "},\"skipped\":{}}");
    }

    private static void turn(int feature, boolean on) {
        ((boolean[]) Fields.read(Settings.class, "enabled"))[feature] = on;
    }

    /** A button as Twitch's inflater makes it, inside [parent] beside [gear]. */
    private DanmakuButton button() {
        DanmakuButton button = spy(new DanmakuButton(context, null));
        doReturn(parent).when(button).getParent();
        doReturn(resources).when(button).getResources();
        doReturn(context).when(button).getContext();
        doReturn(observer).when(button).getViewTreeObserver();
        return button;
    }

    @Test
    public void itBelongsOnScreenOnlyWithBothFeaturesInItsSwitchOnAndNoFailure() throws ReflectiveOperationException {
        assertTrue(DanmakuButton.shown());
        turn(Features.DANMAKU_BUTTON, false);
        assertFalse(DanmakuButton.shown());
        turn(Features.DANMAKU_BUTTON, true);
        Guard.failed(Features.DANMAKU_CHAT, new IllegalStateException("broken"));
        assertFalse(DanmakuButton.shown());
        Guard.failed(Features.DANMAKU_BUTTON, new IllegalStateException("broken"));
        assertFalse(DanmakuButton.shown());
        reset();
        patchedWith("danmaku.button");
        assertFalse(DanmakuButton.shown());
        Fields.write(DanmakuButton.class, "patched", null);
        patchedWith("danmaku.chat");
        assertFalse(DanmakuButton.shown());
    }

    @Test
    public void itShowsAndFadesWithTheGearAndRedrawsWhenDanmakuTurnsElsewhere() {
        DanmakuButton button = button();
        when(gear.getVisibility()).thenReturn(View.VISIBLE);
        when(gear.getAlpha()).thenReturn(0.5f);
        doReturn(View.GONE).when(button).getVisibility();
        button.onAttachedToWindow();
        ArgumentCaptor<ViewTreeObserver.OnPreDrawListener> listener = ArgumentCaptor.forClass(ViewTreeObserver.OnPreDrawListener.class);
        verify(observer).addOnPreDrawListener(listener.capture());
        verify(button).setVisibility(View.VISIBLE);
        verify(button).setAlpha(0.5f);
        // Each frame looks again; the same state changes nothing.
        doReturn(View.VISIBLE).when(button).getVisibility();
        doReturn(0.5f).when(button).getAlpha();
        assertTrue(listener.getValue().onPreDraw());
        verify(button, times(1)).setVisibility(View.VISIBLE);
        verify(button, never()).invalidate();
        // Danmaku turned on in the settings: the button draws it so.
        turn(Features.DANMAKU_CHAT, true);
        button.follow();
        verify(button).invalidate();
        verify(button, atLeastOnce()).setContentDescription("Danmaku on. Tap to turn it off; long-press for its settings");
        // The gear goes: so does the button.
        when(gear.getVisibility()).thenReturn(View.GONE);
        button.follow();
        verify(button).setVisibility(View.GONE);
        button.onDetachedFromWindow();
        verify(observer).removeOnPreDrawListener(listener.getValue());
    }

    @Test
    public void withoutAGearItStaysHidden() {
        DanmakuButton button = button();
        doReturn(View.VISIBLE).when(button).getVisibility();
        when(resources.getIdentifier(DanmakuButton.GEAR, "id", PACKAGE)).thenReturn(0);
        button.onAttachedToWindow();
        verify(button).setVisibility(View.GONE);
        DanmakuButton outside = button();
        doReturn(null).when(outside).getParent();
        doReturn(View.VISIBLE).when(outside).getVisibility();
        outside.onAttachedToWindow();
        verify(outside).setVisibility(View.GONE);
    }

    @Test
    public void aFailureTurnsTheButtonOffAndLeavesThePlayerAlone() throws ReflectiveOperationException {
        // Made without a context (as a broken inflater would), it records the failure instead of throwing.
        new DanmakuButton(null, null);
        assertTrue(Guard.failed(Features.DANMAKU_BUTTON));
        DanmakuButton button = button();
        doThrow(new IllegalStateException("no observer")).when(button).getViewTreeObserver();
        button.onAttachedToWindow();
        button.onDetachedFromWindow();
        when(gear.getVisibility()).thenThrow(new IllegalStateException("gone"));
        Field held = DanmakuButton.class.getDeclaredField("gear");
        held.setAccessible(true);
        held.set(button, gear);
        button.follow();
        verify(button).setVisibility(View.GONE);
        doReturn(null).when(button).getResources();
        button.onDraw(new Canvas());
        doReturn(null).when(button).getContext();
        button.tap();
        try (MockedStatic<SettingsActivity> settings = mockStatic(SettingsActivity.class)) {
            settings.when(() -> SettingsActivity.openGroup(any(), anyInt())).thenThrow(new IllegalStateException("no screen"));
            assertTrue(button.hold());
        }
    }

    @Test
    public void aTapTurnsDanmakuAndSaysSoAndALongPressOpensItsSettings() {
        when(theme.resolveAttribute(anyInt(), any(), anyBoolean())).thenReturn(false);
        DanmakuButton button = button();
        Toast toast = mock(Toast.class);
        try (MockedStatic<Toast> toasts = mockStatic(Toast.class);
             MockedStatic<SettingsActivity> settings = mockStatic(SettingsActivity.class)) {
            toasts.when(() -> Toast.makeText(any(Context.class), any(CharSequence.class), anyInt())).thenReturn(toast);
            button.tap();
            assertTrue(Danmaku.on());
            toasts.verify(() -> Toast.makeText(context, "Danmaku on", Toast.LENGTH_SHORT));
            Locale.setDefault(Locale.JAPANESE);
            button.tap();
            assertFalse(Danmaku.on());
            toasts.verify(() -> Toast.makeText(context, "弾幕：オフ", Toast.LENGTH_SHORT));
            verify(toast, times(2)).show();
            verify(editor).putBoolean(Features.KEYS[Features.DANMAKU_CHAT], true);
            verify(editor).putBoolean(Features.KEYS[Features.DANMAKU_CHAT], false);
            assertTrue(button.hold());
            settings.verify(() -> SettingsActivity.openGroup(context, Features.GROUP[Features.DANMAKU_CHAT]));
        }
        assertEquals("弾幕：オフ。押すとオン、長押しで設定", DanmakuButton.text("Danmaku off. Tap to turn it on; long-press for its settings",
                "弾幕：オフ。押すとオン、長押しで設定"));
    }

    @Test
    public void theIconDrawsOnAndOff() {
        DanmakuButton button = button();
        button.onDraw(new Canvas());
        button.draw(new Canvas(), 96, 96, 2f, true);
        button.draw(new Canvas(), 96, 96, 2f, false);
        verify(resources).getDisplayMetrics();
    }

    @Test
    public void theSettingsOpenOnAGroupsPage() {
        SettingsActivity.openGroup(context, Features.GROUP[Features.DANMAKU_CHAT]);
        verify(context).startActivity(any());
    }
}
