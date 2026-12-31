package io.github.sabopura.violatv.appearance;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import android.graphics.Canvas;
import android.view.MotionEvent;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.view.ViewGroup;
import android.view.ViewGroupOverlay;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.util.List;

import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.Fields;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;
import io.github.sabopura.violatv.core.MemoryPreferences;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.playback.LiveCaptions;
import io.github.sabopura.violatv.playback.Tools;

public class PlayerPanelTest {
    private static void put(Object owner, String fieldName, Object value) throws Exception {
        Field field = owner.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(owner, value);
    }

    @Test public void onlyTheChatDialogGetsThePlayerSurface() {
        View root = mock(View.class);
        FrameLayout panel = mock(FrameLayout.class);
        View other = mock(View.class);
        View chat = mock(View.class);
        try (MockedStatic<android.view.inspector.WindowInspector> windows = mockStatic(android.view.inspector.WindowInspector.class);
             MockedStatic<StageColors> ids = mockStatic(StageColors.class);
             MockedStatic<PlayerStyle> views = mockStatic(PlayerStyle.class);
             MockedStatic<Nocturne> theme = mockStatic(Nocturne.class);
             MockedStatic<ChatSheet> sheet = mockStatic(ChatSheet.class);
             MockedStatic<Guard> guard = mockStatic(Guard.class)) {
            windows.when(android.view.inspector.WindowInspector::getGlobalWindowViews).thenReturn(List.of(root));
            views.when(() -> PlayerStyle.find(root, "design_bottom_sheet")).thenReturn(panel);
            ids.when(() -> StageColors.id(null, "id", "fragment_container_view_tag")).thenReturn(7);
            when(panel.getChildCount()).thenReturn(2);
            when(panel.getChildAt(0)).thenReturn(other);
            when(panel.getChildAt(1)).thenReturn(chat);
            when(other.getTag(7)).thenReturn(new Object());
            when(chat.getTag(7)).thenReturn(new tv.twitch.android.shared.chat.settings.entry.ChatSettingsFragment());
            sheet.when(() -> ChatSheet.focus(anyBoolean())).thenCallRealMethod();
            ChatSheet.focus(false);
            theme.when(Nocturne::laid).thenReturn(true);
            ChatSheet.focus(true);
            windows.verifyNoInteractions();
            ChatSheet.focus(false);
            sheet.verify(() -> ChatSheet.style(panel), times(1));
            verify(other, never()).setForeground(any());
            verify(chat, never()).setBackground(any());
            verify(chat, never()).setForeground(any());
            windows.when(android.view.inspector.WindowInspector::getGlobalWindowViews).thenThrow(new IllegalStateException());
            ChatSheet.focus(false);
            guard.verify(() -> Guard.failed(eq(Features.INTERFACE_NOCTURNE), any(Throwable.class)));
        }
    }

    @Test public void chatHasOneOuterRimAndKeepsTheSystemInsets() {
        FrameLayout panel = mock(FrameLayout.class);
        View content = mock(View.class);
        when(panel.getChildAt(0)).thenReturn(content);
        when(panel.getPaddingLeft()).thenReturn(7);
        when(panel.getPaddingRight()).thenReturn(9);
        when(panel.getPaddingTop()).thenReturn(5);
        when(panel.getPaddingBottom()).thenReturn(32);
        android.content.res.Resources res = mock(android.content.res.Resources.class);
        android.util.DisplayMetrics metrics = new android.util.DisplayMetrics();
        metrics.density = 2;
        when(panel.getResources()).thenReturn(res);
        when(res.getDisplayMetrics()).thenReturn(metrics);
        try (MockedConstruction<StageColors> colors = mockConstruction(StageColors.class)) {
            ChatSheet.style(panel);
            verify(panel).setPadding(7, 45, 9, 32);
            verify(panel).setForeground(any(android.graphics.drawable.GradientDrawable.class));
            verify(panel).setClipToOutline(true);
            verifyNoInteractions(content);
        }
    }

    @Test public void shortcutTargetsReach48dpWithoutChangingLabelsOrLargerControls() throws Exception {
        PlayerPanel panel = mock(PlayerPanel.class, CALLS_REAL_METHODS);
        put(panel, "unit", 2.625f);
        LinearLayout row = mock(LinearLayout.class);
        TextView label = mock(TextView.class);
        FrameLayout wrapper = mock(FrameLayout.class);
        CompoundButton box = mock(CompoundButton.class);
        when(row.getChildCount()).thenReturn(2);
        when(row.getChildAt(0)).thenReturn(label);
        when(row.getChildAt(1)).thenReturn(wrapper);
        when(wrapper.getChildCount()).thenReturn(1);
        when(wrapper.getChildAt(0)).thenReturn(box);
        when(box.isClickable()).thenReturn(true);
        when(box.getMinimumWidth()).thenReturn(84, 140);
        when(box.getMinimumHeight()).thenReturn(84, 142);
        panel.sizeShortcutTargets(row);
        verify(box).setMinimumWidth(126);
        verify(box).setMinimumHeight(126);
        verify(label, never()).setMinimumWidth(anyInt());
        verify(wrapper, never()).setMinimumHeight(anyInt());
        panel.sizeShortcutTargets(row);
        verify(box).setMinimumWidth(140);
        verify(box).setMinimumHeight(142);
    }

    @Test public void qualityRowsOverlayTheViewportInsteadOfGrowingTheColumn() throws Exception {
        PlayerPanel panel = mock(PlayerPanel.class);
        FrameLayout host = mock(FrameLayout.class);
        FrameLayout layer = mock(FrameLayout.class);
        android.widget.ScrollView scroll = mock(android.widget.ScrollView.class);
        LinearLayout options = mock(LinearLayout.class);
        LinearLayout list = mock(LinearLayout.class);
        TextView heading = mock(TextView.class);
        put(panel, "choices", layer);
        put(panel, "qualityList", scroll);
        put(panel, "options", options);
        try (MockedStatic<PlayerStyle> style = mockStatic(PlayerStyle.class)) {
            doCallRealMethod().when(panel).place(host, list, heading, null);
            panel.place(host, list, heading, null);
            verify(host).addView(layer);
            verify(list, never()).addView(layer);
            verify(scroll).addView(eq(options), any(FrameLayout.LayoutParams.class));
            verify(heading).setVisibility(View.GONE);
        }
    }

    @Test public void dwellRequiresTheOuterPartOfTheSpeedSlotEvenInFirstPosition() throws Exception {
        HoldMenu menu = mock(HoldMenu.class, CALLS_REAL_METHODS);
        ViewGroup player = mock(ViewGroup.class);
        Runnable activate = mock(Runnable.class);
        put(menu, "radius", 100f);
        put(menu, "unit", 1f);
        put(menu, "player", player);
        put(menu, "activate", activate);
        put(menu, "selection", 0);
        doReturn(0).when(menu).pick(anyFloat(), anyFloat());
        when(player.postDelayed(activate, 300L)).thenReturn(true);
        put(menu, "tools", List.of(Tools.QUALITY));
        menu.move(0, -90);
        put(menu, "tools", List.of(Tools.SPEED));
        menu.move(0, -72);
        verify(player, never()).postDelayed(any(), anyLong());
        menu.move(0, -73);
        verify(player).postDelayed(activate, 300L);
        RateDial dial = mock(RateDial.class);
        put(menu, "dial", dial);
        View button = mock(View.class);
        View label = mock(View.class);
        doReturn(button, label).when(menu).getChildAt(anyInt());
        doNothing().when(menu).setBackgroundColor(0);
        menu.startTuning();
        menu.startTuning();
        verify(dial).setVisibility(View.VISIBLE);
        when(dial.getMax()).thenReturn(6);
        when(dial.steps(64f)).thenReturn(2f);
        menu.move(64, -73);
        verify(dial).setProgress(2);
        verify(label).setVisibility(View.INVISIBLE);
        verify(player).performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
    }

    @Test public void crossingSpeedCannotCaptureTheRestOfTheFan() throws Exception {
        HoldMenu menu = mock(HoldMenu.class, CALLS_REAL_METHODS);
        ViewGroup player = mock(ViewGroup.class);
        Runnable activate = mock(Runnable.class);
        put(menu, "unit", 1f);
        put(menu, "player", player);
        put(menu, "activate", activate);
        when(player.postDelayed(activate, 300L)).thenReturn(true);
        menu.aim(true, 6, -90);
        menu.aim(true, 15, -90);
        verify(player).postDelayed(activate, 300L);
        menu.aim(true, 16, -90);
        verify(player).removeCallbacks(activate);
        verify(player, times(2)).postDelayed(activate, 300L);
        menu.aim(false, 18, -90);
        verify(player, times(2)).removeCallbacks(activate);
        menu.startTuning();
        verify(player, never()).performHapticFeedback(anyInt());
        menu.aim(true, 0, -95);
        when(player.getOverlay()).thenReturn(mock(ViewGroupOverlay.class));
        menu.finish(false);
        verify(player, times(3)).removeCallbacks(activate);
        try (MockedStatic<Guard> guard = mockStatic(Guard.class)) {
            menu.startTuning();
            guard.verifyNoInteractions();
            menu.aim(true, 0, -95);
            menu.startTuning(); // A detached or broken dial must stay inside the gesture guard.
            guard.verify(() -> Guard.failed(eq(Features.PLAYBACK_GESTURES), any(Throwable.class)));
        }
    }

    @Test public void canceledAndStaleSelectionsNeverActOnAnotherStream() throws Exception {
        ViewGroup player = mock(ViewGroup.class);
        ViewGroupOverlay overlay = mock(ViewGroupOverlay.class);
        when(player.getOverlay()).thenReturn(overlay);
        Object presenter = new Object();
        try (MockedStatic<Tools> tools = mockStatic(Tools.class);
             MockedStatic<HoldMenu> hud = mockStatic(HoldMenu.class)) {
            HoldMenu menu = mock(HoldMenu.class);
            doCallRealMethod().when(menu).finish(anyBoolean());
            put(menu, "player", player);
            put(menu, "presenter", presenter);
            put(menu, "selection", 0);
            put(menu, "tools", List.of(Tools.QUALITY, Tools.SPEED));
            menu.finish(false);
            tools.verifyNoInteractions();
            menu.finish(true);
            tools.verify(() -> Tools.tap(any(), any()), never());
            tools.when(() -> Tools.samePlayer(player, presenter)).thenReturn(true);
            menu.finish(true);
            tools.verify(() -> Tools.tap(Tools.QUALITY, player));
            RateDial dial = mock(RateDial.class);
            when(dial.getProgress()).thenReturn(6);
            put(menu, "selection", 1);
            menu.finish(true);
            tools.verify(() -> Tools.tap(Tools.SPEED, player));
            put(menu, "dial", dial);
            put(menu, "tuning", true);
            tools.when(() -> Tools.state(Tools.SPEED)).thenReturn("2x");
            menu.finish(true);
            tools.verify(() -> Tools.adjustSpeed(player, presenter, 6));
            hud.verify(() -> HoldMenu.showRate(player, "2x"));
            verify(overlay, times(5)).remove(menu);
        }
    }

    @Test public void draggingTheSwitchChangesDanmakuOnceAndNeverOnAStalePlayer() {
        View player = mock(View.class);
        Object presenter = new Object();
        Switch toggle = mock(Switch.class);
        try (MockedStatic<Tools> tools = mockStatic(Tools.class)) {
            tools.when(() -> Tools.samePlayer(player, presenter)).thenReturn(true);
            PlayerPanel.bindDanmaku(toggle, player, presenter);
            ArgumentCaptor<CompoundButton.OnCheckedChangeListener> changes =
                    ArgumentCaptor.forClass(CompoundButton.OnCheckedChangeListener.class);
            verify(toggle).setOnCheckedChangeListener(changes.capture());
            changes.getValue().onCheckedChanged(toggle, true);
            tools.when(() -> Tools.active(Tools.DANMAKU)).thenReturn(true);
            changes.getValue().onCheckedChanged(toggle, true);
            tools.when(() -> Tools.samePlayer(player, presenter)).thenReturn(false);
            changes.getValue().onCheckedChanged(toggle, false);
            tools.verify(() -> Tools.tap(Tools.DANMAKU, toggle), times(1));
            verify(toggle, times(2)).setChecked(true);
        }
    }

    @Test public void centerTouchStartsAtTheCurrentRateAndMovementIsRelative() throws Exception {
        RateDial dial = mock(RateDial.class);
        put(dial, "unit", 1f);
        when(dial.getWidth()).thenReturn(300);
        when(dial.getProgress()).thenReturn(2);
        when(dial.getMax()).thenReturn(6);
        when(dial.steps(anyFloat())).thenCallRealMethod();
        when(dial.onTouchEvent(any())).thenCallRealMethod();
        MotionEvent finger = mock(MotionEvent.class);
        MotionEvent mapped = mock(MotionEvent.class);
        try (MockedStatic<MotionEvent> events = mockStatic(MotionEvent.class)) {
            events.when(() -> MotionEvent.obtain(finger)).thenReturn(mapped);
            when(finger.getX()).thenReturn(150f);
            dial.onTouchEvent(finger);
            verify(mapped).setLocation(100f, 0);
            when(finger.getActionMasked()).thenReturn(MotionEvent.ACTION_MOVE);
            when(finger.getX()).thenReturn(182f);
            dial.onTouchEvent(finger);
            verify(mapped).setLocation(150f, 0);
            verify(mapped, times(2)).recycle();
        }
    }

    @Test public void stepAndResetUseThePlayerAndIgnoreOutOfRangeStops() throws Exception {
        ViewGroup player = mock(ViewGroup.class);
        Object presenter = new Object();
        RateDial dial = mock(RateDial.class);
        put(dial, "player", player);
        put(dial, "presenter", presenter);
        when(dial.getMax()).thenReturn(Tools.speeds().length - 1);
        doCallRealMethod().when(dial).choose(anyInt());
        try (MockedStatic<Tools> tools = mockStatic(Tools.class)) {
            dial.choose(-1);
            dial.choose(dial.getMax() + 1);
            tools.verifyNoInteractions();
            dial.choose(3);
            dial.choose(RateDial.NORMAL);
            tools.verify(() -> Tools.adjustSpeed(player, presenter, 3));
            tools.verify(() -> Tools.adjustSpeed(player, presenter, 2));
            verify(dial, times(2)).sync();
        }
    }

    @Test public void theVisibilityEditorExplainsAndDisablesUnavailableActions() {
        Switches.reset();
        android.content.Context context = mock(android.content.Context.class, RETURNS_DEEP_STUBS);
        when(context.getResources().getDisplayMetrics()).thenReturn(new android.util.DisplayMetrics());
        try (MockedStatic<Tools> tools = mockStatic(Tools.class, CALLS_REAL_METHODS);
             MockedConstruction<StageColors> colors = mockConstruction(StageColors.class, (c, ctx) ->
                     when(c.text(anyString(), anyString())).thenAnswer(call -> call.getArgument(0)));
             MockedConstruction<Switch> rows = mockConstruction(Switch.class);
             MockedConstruction<android.text.SpannableStringBuilder> labels = mockConstruction(android.text.SpannableStringBuilder.class)) {
            tools.when(() -> Tools.supported(anyString())).thenReturn(true);
            tools.when(() -> Tools.supported(Tools.RELOAD)).thenReturn(false);
            new MenuVisibility(context);
            assertEquals(Tools.ALL.length, rows.constructed().size());
            verify(rows.constructed().get(0)).setChecked(true);
            verify(rows.constructed().get(3)).setEnabled(false);
            verify(rows.constructed().get(3)).setChecked(false);
            verify(rows.constructed().get(7)).setEnabled(true);
            verify(rows.constructed().get(7)).setChecked(false);
            verify(labels.constructed().get(3)).append("Unavailable in this setup");
            verify(labels.constructed().get(7)).append("Players with a speaker button");
            verify(labels.constructed().get(9)).append("Videos with chapters only");
            verify(labels.constructed().get(10)).append("Live at 1×, 3 s or more behind target");
        }
    }

    @Test public void showingAToolDoesNotTurnOnItsSiblingOrTurnOffTheSharedFeature() {
        Switches.reset();
        Object before = Fields.read(Settings.class, "preferences");
        MemoryPreferences store = new MemoryPreferences();
        Fields.write(Settings.class, "preferences", store);
        try (MockedStatic<LiveCaptions> captions = mockStatic(LiveCaptions.class)) {
            assertFalse(MenuVisibility.shown(Tools.MUTE));
            assertFalse(MenuVisibility.shown(Tools.LOCK));
            assertTrue(MenuVisibility.shown(Tools.QUALITY));
            Settings.keep(null, Features.LIST_INTERFACE_CLEAR_STAGE_HIDDEN, "");
            MenuVisibility.change(null, Tools.QUALITY, false);
            assertTrue(store.getAll().keySet().equals(java.util.Collections.singleton("interface.clear_stage.hidden")));
            MenuVisibility.change(null, Tools.QUALITY, true);
            MenuVisibility.change(null, Tools.MUTE, true);
            assertTrue(store.getBoolean("playback.mute_lock", false));
            assertTrue(MenuVisibility.shown(Tools.MUTE));
            assertFalse(MenuVisibility.shown(Tools.LOCK));
            MenuVisibility.change(null, Tools.LOCK, true);
            assertTrue(MenuVisibility.shown(Tools.LOCK));
            assertTrue(MenuVisibility.shown(Tools.MUTE));
            MenuVisibility.change(null, Tools.MUTE, false);
            assertFalse(MenuVisibility.shown(Tools.MUTE));
            assertTrue(MenuVisibility.shown(Tools.LOCK));
            MenuVisibility.change(null, Tools.LOCK, false);
            assertTrue(Settings.switched(Features.PLAYBACK_MUTE_LOCK));
            Switches.set(Features.PLAYBACK_SPEED, false);
            MenuVisibility.change(null, Tools.CATCH_UP, true);
            assertTrue(MenuVisibility.shown(Tools.CATCH_UP));
            assertFalse(MenuVisibility.shown(Tools.SPEED));
            MenuVisibility.change(null, Tools.SPEED, true);
            assertTrue(MenuVisibility.shown(Tools.CATCH_UP));
            MenuVisibility.change(null, Tools.CHAPTERS, true);
            assertTrue(Settings.switched(Features.PLAYBACK_VOD_CHAPTERS));
            MenuVisibility.change(null, Tools.CAPTIONS, true);
            assertTrue(Settings.switched(Features.PLAYBACK_LIVE_CAPTIONS));
            MenuVisibility.change(null, Tools.CAPTIONS, false);
            MenuVisibility.change(null, Tools.CAPTIONS, true);
            captions.verify(() -> LiveCaptions.resumeFromSettings(null), times(1));
            assertEquals(0, Settings.words(LauncherOrder.KEY).length);
        } finally {
            Fields.write(Settings.class, "preferences", before);
            Switches.reset();
        }
    }

    @Test public void aBrokenLabelFailsOpenAndDoesNotDisablePlayback() throws Exception {
        Switches.reset();
        try {
            PlayerPanel panel = mock(PlayerPanel.class);
            FrameLayout choices = mock(FrameLayout.class);
            put(panel, "choices", choices);
            when(choices.getVisibility()).thenReturn(View.GONE);
            LinearLayout header = mock(LinearLayout.class);
            LinearLayout options = mock(LinearLayout.class);
            LinearLayout main = mock(LinearLayout.class);
            android.widget.ScrollView dropdown = mock(android.widget.ScrollView.class);
            put(panel, "opener", header);
            put(panel, "options", options);
            put(panel, "main", main);
            put(panel, "qualityList", dropdown);
            doThrow(new IllegalArgumentException()).when(panel).update();
            doCallRealMethod().when(panel).onLayout(true, 0, 0, 300, 400);
            panel.onLayout(true, 0, 0, 300, 400);
            verify(choices, never()).setVisibility(View.VISIBLE);
            verify(header).setVisibility(View.GONE);
            verify(dropdown).removeView(options);
            verify(main).addView(options, 0);
            assertTrue(Guard.failed(Features.INTERFACE_NOCTURNE));
            assertFalse(Guard.failed(Features.CORE_PLAYER_HOOKS));
        } finally {
            Switches.reset();
        }
    }

    @Test public void badCanvasStopsOnlyTheDialFeature() {
        Switches.reset();
        try {
            RateDial dial = mock(RateDial.class);
            Canvas canvas = mock(Canvas.class);
            doCallRealMethod().when(dial).onDraw(canvas);
            doThrow(new IllegalStateException()).when(dial).drawScale(eq(canvas), anyInt(), anyInt(), anyInt());
            dial.onDraw(canvas);
            assertTrue(Guard.failed(Features.PLAYBACK_SPEED));
            assertFalse(Guard.failed(Features.CORE_PLAYER_HOOKS));
        } finally {
            Switches.reset();
        }
    }

    @Test public void missingScreenOrBrokenResourceLeavesTwitchInCharge() {
        Switches.reset();
        Object before = Fields.read(Nocturne.class, "laid");
        try (MockedStatic<StageColors> colors = mockStatic(StageColors.class);
             MockedStatic<PlayerStyle> views = mockStatic(PlayerStyle.class);
             MockedStatic<Tools> tools = mockStatic(Tools.class)) {
            Fields.write(Nocturne.class, "laid", true);
            LinearLayout list = mock(LinearLayout.class);
            when(list.getId()).thenReturn(18);
            colors.when(() -> StageColors.id(null, "id", "stream_settings_container")).thenReturn(18);
            assertFalse(PlayerPanel.install(list));
            TextView heading = mock(TextView.class);
            LinearLayout options = mock(LinearLayout.class);
            when(heading.getParent()).thenReturn(list);
            when(options.getParent()).thenReturn(list);
            views.when(() -> PlayerStyle.find(list, "quality_options_header")).thenReturn(heading);
            views.when(() -> PlayerStyle.find(list, "quality_options")).thenReturn(options);
            LinearLayout viewport = mock(LinearLayout.class);
            LinearLayout unknownHost = mock(LinearLayout.class);
            when(list.getParent()).thenReturn(viewport);
            when(viewport.getParent()).thenReturn(unknownHost);
            views.when(() -> PlayerStyle.find(list, "settings_content_frame")).thenReturn(unknownHost);
            try (MockedConstruction<PlayerPanel> panels = mockConstruction(PlayerPanel.class)) {
                assertFalse(PlayerPanel.install(list));
                assertFalse(Guard.failed(Features.INTERFACE_NOCTURNE));
                verify(list, never()).removeView(any());
            }
            tools.when(Tools::player).thenThrow(new IllegalStateException("player closed"));
            assertFalse(PlayerPanel.install(list));
            verify(list, never()).removeView(any());
            assertTrue(Guard.failed(Features.INTERFACE_NOCTURNE));
            assertFalse(Guard.failed(Features.CORE_PLAYER_HOOKS));
        } finally {
            Fields.write(Nocturne.class, "laid", before);
            Switches.reset();
        }
    }
}
