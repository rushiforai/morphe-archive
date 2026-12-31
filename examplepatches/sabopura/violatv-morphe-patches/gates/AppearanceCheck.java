package io.github.sabopura.violatv.appearance;

import android.app.Activity;
import android.app.Instrumentation;
import android.os.Bundle;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.playback.Tools;
import android.util.Base64;

import org.jacoco.agent.rt.RT;

/** G3 only. Exercise ICU and real Android layout, input and drawing on the emulator. */
public final class AppearanceCheck extends Instrumentation {
    @Override public void onCreate(Bundle arguments) {
        start();
    }

    @Override public void onStart() {
        Bundle result = new Bundle();
        try {
            if (!FontFiles.presentation(0x1f600) || FontFiles.presentation('A')) {
                throw new AssertionError("ICU emoji presentation");
            }
            // Keep failed assertions on the instrumentation thread so the report names the broken contract.
            Throwable[] problem = new Throwable[1];
            runOnMainSync(() -> {
                try {
                    player(getTargetContext());
                } catch (Throwable error) {
                    problem[0] = error;
                }
            });
            if (problem[0] != null) throw problem[0];
            result.putString("coverage", Base64.encodeToString(RT.getAgent().getExecutionData(false), Base64.NO_WRAP));
        } catch (Throwable failure) {
            result.putString("error", failure.toString());
        }
        finish(result.containsKey("error") ? Activity.RESULT_CANCELED : Activity.RESULT_OK, result);
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private static void layout(View v, int width, int height) {
        v.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        v.layout(0, 0, width, height);
    }

    private void navigation(Context context, Map<String, Integer> ids, float unit) {
        FrameLayout bar = new FrameLayout(context);
        FrameLayout tab = new FrameLayout(context);
        View icon = new View(context);
        ids.put("id/viewer_bottom_nav_home", View.generateViewId());
        ids.put("id/navigation_bar_item_icon_view", View.generateViewId());
        tab.setId(ids.get("id/viewer_bottom_nav_home"));
        icon.setId(ids.get("id/navigation_bar_item_icon_view"));
        tab.addView(icon, new FrameLayout.LayoutParams(Math.round(24 * unit), Math.round(24 * unit),
                android.view.Gravity.CENTER));
        bar.addView(tab);
        tab.setBackgroundColor(0);
        android.graphics.drawable.Drawable original = tab.getBackground();
        layout(bar, Math.round(80 * unit), Math.round(56 * unit));
        TabIndicator.style(bar);
        TabIndicator indicator = (TabIndicator) tab.getBackground();
        check(indicator.getDrawable(0) == original && original.getCallback() == indicator, "stock tab feedback");
        android.graphics.drawable.Drawable pill = indicator.getDrawable(1);
        check(pill.getCurrent() == null, "unselected tab has no highlight");
        tab.setSelected(true);
        check(pill.getCurrent() != null, "selected tab shows a highlight");
        int centered = indicator.getLayerInsetTop(1);
        icon.offsetTopAndBottom(-Math.round(6 * unit));
        TabIndicator.style(bar);
        check(tab.getBackground() == indicator && centered - indicator.getLayerInsetTop(1) == Math.round(6 * unit),
                "no double rim, follows the icon when labels change");
        tab.setSelected(false);
        check(pill.getCurrent() == null, "highlight follows selection");
    }

    @SuppressWarnings("unchecked")
    private void player(Context context) throws Exception {
        float unit = context.getResources().getDisplayMetrics().density;
        int w = Math.round(400 * unit), h = Math.round(680 * unit);
        FrameLayout screen = new FrameLayout(context);
        layout(screen, w, h);
        // This isolated test APK has no Twitch resources. Give its fixture the ids the extension looks up.
        Field cache = StageColors.class.getDeclaredField("IDS");
        cache.setAccessible(true);
        Map<String, Integer> ids = (Map<String, Integer>) cache.get(null);
        navigation(context, ids, unit);
        for (String key : new String[]{"settings_button", "play_pause_button", "stream_stats_text", "view_chat_settings",
                "quality_options_header", "quality_options", "profile_header", "checkbox_label", "stream_settings_container", "settings_content_frame"}) {
            ids.put("id/" + key, View.generateViewId());
        }
        for (String key : new String[]{"settings_button", "play_pause_button", "stream_stats_text", "view_chat_settings"}) {
            View v = new View(context);
            v.setId(ids.get("id/" + key));
            screen.addView(v);
        }
        PlayerStyle.finish(screen, true);
        View gear = screen.getChildAt(0);
        Object original = gear.getBackground();
        PlayerStyle.finish(screen, true);
        check(original != null && original == gear.getBackground(), "buttons must be styled just once");
        FrameLayout bar = new FrameLayout(context);
        View settings = screen.getChildAt(3);
        screen.removeView(settings);
        bar.addView(settings);
        PlayerStyle.finish(bar, false);
        check(settings.getBackground() != null, "chat settings should have a face");

        FrameLayout chatPanel = new FrameLayout(context);
        FrameLayout content = new FrameLayout(context);
        chatPanel.addView(content);
        ChatSheet.watch(bar);
        ChatSheet.focus(false);
        chatPanel.setPadding(3, 4, 5, 6);
        ChatSheet.style(chatPanel);
        layout(chatPanel, w, h);
        check(content.getForeground() == null && content.getBackground() == null && !content.getClipToOutline(),
                "no second frame around the chat content");
        check(chatPanel.getBackground() != null && chatPanel.getForeground() != null && chatPanel.getClipToOutline() && chatPanel.getPaddingTop() > 4
                && chatPanel.getPaddingLeft() == 3 && chatPanel.getPaddingRight() == 5 && chatPanel.getPaddingBottom() == 6,
                "one rounded chat panel with grip and intact native insets");

        LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        FrameLayout host = new FrameLayout(context);
        host.setId(ids.get("id/settings_content_frame"));
        android.widget.ScrollView viewport = new android.widget.ScrollView(context);
        host.addView(viewport);
        viewport.addView(list);
        screen.setId(ids.get("id/stream_settings_container"));
        screen.addView(host);
        TextView title = new TextView(context);
        title.setId(ids.get("id/profile_header"));
        list.addView(title);
        TextView heading = new TextView(context);
        heading.setId(ids.get("id/quality_options_header"));
        list.addView(heading);
        LinearLayout options = new LinearLayout(context);
        options.setId(ids.get("id/quality_options"));
        options.setOrientation(LinearLayout.VERTICAL);
        list.addView(options);
        for (String name : new String[]{"Auto", "1080p60 (Source)", "480p"}) {
            FrameLayout row = new FrameLayout(context);
            TextView text = new TextView(context);
            text.setText(name);
            text.setId(ids.get("id/checkbox_label"));
            row.addView(text);
            options.addView(row);
        }
        View shortcuts = new View(context);
        list.addView(shortcuts);
        View advanced = new View(context);
        list.addView(advanced);
        options.getChildAt(0).setSelected(true);
        PlayerPanel panel = new PlayerPanel(options, screen, new Object(), true, true);
        panel.place(host, list, heading, shortcuts);
        check(list.getChildAt(1) == panel && heading.getVisibility() == View.GONE, "panel position");
        layout(list, w, h);
        check(panel.getOrientation() == LinearLayout.VERTICAL, "handset stacks");
        layout(list, w * 2, h);
        check(panel.getOrientation() == LinearLayout.HORIZONTAL, "inner screen columns");
        layout(host, w * 2, h);
        LinearLayout wideMain = (LinearLayout) panel.getChildAt(0);
        wideMain.getChildAt(0).performClick();
        layout(host, w * 2, h);
        View wideOverlay = (View) options.getParent().getParent();
        android.graphics.drawable.LayerDrawable mask = (android.graphics.drawable.LayerDrawable) wideOverlay.getBackground();
        check(mask.getLayerInsetRight(0) > 0 && mask.getLayerInsetTop(1) >= wideMain.getBottom(),
                "do not cut through the right-hand chat column");
        wideOverlay.performClick();
        layout(list, w, h);
        LinearLayout first = (LinearLayout) panel.getChildAt(0);
        LinearLayout header = (LinearLayout) first.getChildAt(0);
        TextView value = (TextView) header.getChildAt(1);
        check(value.getText().toString().equals("Auto"), "current quality");
        int small = Math.round(168 * unit);
        layout(host, w, small);
        int height = list.getMeasuredHeight();
        int access = viewport.getImportantForAccessibility();
        android.graphics.Rect initial = new android.graphics.Rect();
        header.getDrawingRect(initial);
        host.offsetDescendantRectToMyCoords(header, initial);
        header.performClick();
        layout(host, w, small);
        android.widget.ScrollView dropdown = (android.widget.ScrollView) options.getParent();
        View overlay = (View) dropdown.getParent();
        android.graphics.Rect expanded = new android.graphics.Rect();
        header.getDrawingRect(expanded);
        host.offsetDescendantRectToMyCoords(header, expanded);
        check(viewport.getImportantForAccessibility() == View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS, "covered controls are not focusable by TalkBack");
        check(overlay.getVisibility() == View.VISIBLE && overlay.getParent() == host, "quality expands over the viewport");
        check(height == list.getMeasuredHeight() && initial.equals(expanded), "no shift of the quality anchor");
        check(dropdown.getBottom() <= small && dropdown.getTop() == expanded.bottom + Math.round(5 * unit) && dropdown.canScrollVertically(1),
                "a short viewport scrolls the options only");
        options.getChildAt(0).performClick();
        check(overlay.getVisibility() == View.GONE, "reselecting the current quality also closes the list");
        for (int color : new int[]{0xfffdfdff, 0xff000000}) {
            viewport.setBackgroundColor(color);
            header.performClick();
            layout(host, w, small);
            mask = (android.graphics.drawable.LayerDrawable) overlay.getBackground();
            check(((android.graphics.drawable.ColorDrawable) mask.getDrawable(0)).getColor() == color,
                    "use the actual light or black viewport surface");
            overlay.performClick();
        }
        header.performClick();
        layout(host, w, small);
        dropdown.scrollTo(0, h);
        options.requestLayout();
        layout(host, w, small);
        check(dropdown.getScrollY() > 0 && viewport.getScrollY() == 0, "scroll stays inside quality");
        overlay.performClick();
        check(overlay.getVisibility() == View.GONE && viewport.getImportantForAccessibility() == access, "tap outside restores accessible controls");
        header.performClick();
        check(value.getVisibility() == View.INVISIBLE, "do not repeat the selected quality");
        check(options.getChildAt(0).getBackground().getCurrent() != null, "selection gets a distinct surface");
        Object previousFace = options.getChildAt(0).getBackground();
        options.getChildAt(0).setSelected(false);
        options.getChildAt(1).setSelected(true);
        panel.update();
        check(previousFace != options.getChildAt(0).getBackground(), "highlight follows the native selected flag");
        check(value.getText().toString().equals("1080p60 (Source)"), "use native label without stripping source");
        options.getChildAt(1).performClick();
        check(options.getChildCount() == 3 && overlay.getVisibility() == View.GONE, "fold intact list");
        options.getChildAt(1).setSelected(false);
        panel.update();
        header.performClick();
        layout(host, w, small);
        options.getChildAt(0).setOnClickListener(v -> v.setSelected(true));
        options.getChildAt(0).performClick();
        check(overlay.getVisibility() == View.GONE && "Auto".contentEquals(value.getText()),
                "returning from no video quality uses the native click, then closes");
        list.getChildAt(2).performClick();
        check(((View) advanced.getParent()).getVisibility() == View.VISIBLE, "additional options accessible");
        list.getChildAt(2).performClick();
        check(((View) advanced.getParent()).getVisibility() == View.GONE, "additional options fold");
        android.widget.Switch flying = (android.widget.Switch) ((LinearLayout) panel.getChildAt(1)).getChildAt(1);
        flying.performClick();
        check(!flying.isChecked(), "no player must not latch a tap");
        flying.setChecked(true); // Dragging a Switch thumb bypasses performClick.
        check(!flying.isChecked(), "no player must not latch a drag");
        panel.onAttachedToWindow();

        Canvas canvas = new Canvas(Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888));
        LinearLayout controls = (LinearLayout) first.getChildAt(2);
        RateDial dial = (RateDial) controls.getChildAt(1);
        check(Tools.speeds()[RateDial.NORMAL].equals("1x"), "normal-speed stop");
        dial.setProgress(0);
        controls.getChildAt(0).performClick();
        check(dial.getProgress() == 0, "slower stops at minimum");
        controls.getChildAt(2).performClick();
        dial.setProgress(dial.getMax());
        controls.getChildAt(2).performClick();
        check(dial.getProgress() == dial.getMax(), "faster stops at maximum");
        ((LinearLayout) first.getChildAt(1)).getChildAt(1).performClick();
        check(dial.getProgress() == RateDial.NORMAL, "restore normal speed");
        layout(dial, w, Math.round(64 * unit));
        check(dial.getMax() + 1 == Tools.speeds().length, "all rate stops");
        dial.onStartTrackingTouch(dial);
        dial.setProgress(dial.getMax());
        dial.sync();
        check(dial.getProgress() == dial.getMax(), "sync must not overwrite drag");
        dial.onProgressChanged(dial, 4, true);
        dial.onStopTrackingTouch(dial);
        for (int stop : new int[]{RateDial.NORMAL, dial.getMax()}) {
            dial.setProgress(stop);
            for (int action : new int[]{MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE, MotionEvent.ACTION_CANCEL}) {
                float x = w / 2f - (action == MotionEvent.ACTION_DOWN ? 0 : 32 * unit);
                MotionEvent event = MotionEvent.obtain(0, 1, action, x, 12, 0);
                dial.onTouchEvent(event);
                check(event.getX() == x, "do not change the parent's pointer");
                event.recycle();
                if (action == MotionEvent.ACTION_DOWN) check(dial.getProgress() == stop, "no jump on touch");
                if (action == MotionEvent.ACTION_MOVE) check(dial.getProgress() == stop - 1, "move one tick");
            }
            check(dial.getProgress() == RateDial.NORMAL, "cancel leaves the actual speed alone");
        }
        dial.onProgressChanged(dial, 3, true);
        for (int i = 0; i <= dial.getMax(); i++) {
            dial.setProgress(i);
            dial.draw(canvas);
        }
        check(!Guard.failed(Features.PLAYBACK_SPEED), "draw speed ruler");
        check(!Guard.failed(Features.INTERFACE_NOCTURNE), "player panel layout");

        List<String> tools = List.of(Tools.MUTE, Tools.DANMAKU, Tools.SPEED, Tools.QUALITY, Tools.SLEEP);
        HoldMenu menu = HoldMenu.show(screen, new Object(), w / 2f, h / 2f, tools);
        check(menu.pick(0, 0) == -1 && menu.pick(0, -70 * unit) == 2, "dead zone and speed direction");
        check(menu.pick(-100 * unit, 0) == 0 && menu.pick(100 * unit, 0) == 4, "outer tools");
        menu.move(0, -55 * unit);
        menu.draw(canvas);
        check(menu.getChildAt(5).getVisibility() == View.VISIBLE, "show selected label");
        Field activate = HoldMenu.class.getDeclaredField("activate");
        activate.setAccessible(true);
        menu.move(0, -95 * unit);
        menu.move(78 * unit, -59 * unit);
        ((Runnable) activate.get(menu)).run();
        check(menu.getChildAt(6).getVisibility() != View.VISIBLE, "passing speed keeps the launcher open");
        menu.move(0, -95 * unit);
        ((Runnable) activate.get(menu)).run();
        menu.move(65 * unit, -95 * unit);
        RateDial slider = (RateDial) menu.getChildAt(6);
        check(slider.getVisibility() == View.VISIBLE && slider.getProgress() == 4, "slide from 1x to 1.5x");
        menu.draw(canvas);
        menu.move(0, 0);
        check(slider.getProgress() == RateDial.NORMAL, "cancel discards the speed preview");
        check(slider.getVisibility() == View.INVISIBLE && menu.getChildAt(5).getVisibility() == View.INVISIBLE, "return to cancel");
        menu.finish(false);
        check(menu.getParent() == null, "no stale overlay");
        HoldMenu.showRate(screen, "1.5x");
        HoldMenu side = HoldMenu.show(screen, new Object(), w / 2f, h / 2f,
                List.of(Tools.SPEED, Tools.DANMAKU, Tools.QUALITY, Tools.SLEEP, Tools.LOCK));
        side.move(-95 * unit, -8 * unit);
        ((Runnable) activate.get(side)).run();
        side.move(-31 * unit, -8 * unit);
        check(((RateDial) side.getChildAt(6)).getProgress() == 4, "speed works in a side slot");
        side.move(0, -8 * unit);
        side.move(34 * unit, -8 * unit);
        check(((RateDial) side.getChildAt(6)).getProgress() == 6, "cross the centre and reach 2x");
        side.move(34 * unit, 23 * unit);
        check(side.getChildAt(6).getVisibility() == View.INVISIBLE, "pull down cancels from an outer slot");
        side.finish(false);
        HoldMenu single = HoldMenu.show(screen, new Object(), w / 2f, h / 2f, List.of(Tools.CATCH_UP));
        check(single.pick(0, -94 * unit) == 0, "one tool stays centred");
        single.draw(canvas);
        single.finish(false);
        check(PlayerStyle.search(context) != null && PlayerStyle.overlay(unit) != null, "rimmed controls");
        launcher(context, canvas, w, h);

        Field laid = Nocturne.class.getDeclaredField("laid");
        laid.setAccessible(true);
        laid.setBoolean(null, true);
        check(!PlayerPanel.install(heading), "no duplicate panel on repeat");
        LinearLayout second = new LinearLayout(context);
        viewport.removeView(list);
        viewport.addView(second);
        LinearLayout other = new LinearLayout(context);
        other.setId(options.getId());
        TextView quality = new TextView(context);
        quality.setId(heading.getId());
        second.addView(quality);
        second.addView(other);
        Settings.set(context, Features.PLAYBACK_GESTURES, true);
        check(!PlayerPanel.install(other), "no speed on a player with no speed hook");
        check(second.getChildAt(0) instanceof PlayerPanel, "install the quality section separately");
        check(second.getChildAt(1) instanceof LauncherEditor, "player settings include the hold menu editor");
        check(!PlayerPanel.install(new View(context)), "no changes to another hierarchy");
        check(!HoldMenu.hasTools(), "no launcher over a missing player");
        // A failed preference write must close the editor without crashing the player.
        Field store = Settings.class.getDeclaredField("preferences");
        store.setAccessible(true);
        Object savedStore = store.get(null);
        MenuVisibility visible = new MenuVisibility(context);
        android.widget.Switch qualityRow = (android.widget.Switch) visible.getChildAt(1);
        try {
            store.set(null, java.lang.reflect.Proxy.newProxyInstance(context.getClassLoader(),
                    new Class<?>[]{android.content.SharedPreferences.class}, (proxy, method, args) -> {
                        throw new IllegalStateException("storage unavailable");
                    }));
            qualityRow.performClick();
            check(qualityRow.isChecked() && Guard.failed(Features.INTERFACE_CLEAR_STAGE), "failed toggle rolls back");
            LauncherEditor editor = (LauncherEditor) second.getChildAt(1);
            editor.getChildAt(0).performClick();
            LinearLayout rows = (LinearLayout) editor.getChildAt(1);
            rows.getChildAt(rows.getChildCount() - 1).performClick();
            check(rows.getVisibility() == View.GONE && Guard.failed(Features.PLAYBACK_GESTURES), "storage failure contained");
        } finally {
            store.set(null, savedStore);
        }
    }

    private static void launcher(Context context, Canvas canvas, int w, int h) throws Exception {
        Field ledger = io.github.sabopura.violatv.playback.PlayerEvents.class.getDeclaredField("patched");
        ledger.setAccessible(true);
        ledger.set(null, io.github.sabopura.violatv.core.Patched.parse("{\"applied\":{\"playback.reload\":[],\"playback.speed\":[],"
                + "\"playback.mute_lock\":[],\"playback.audio_only\":[],\"playback.vod_chapters\":[],"
                + "\"playback.live_captions\":[]},\"skipped\":{}}"));
        int[] changes = {0};
        MenuVisibility edit = new MenuVisibility(context, () -> changes[0]++);
        check(((TextView) edit.getChildAt(4)).getText().toString().contains(java.util.Locale.getDefault()
                .getLanguage().equals("ja") ? "ライブ配信のみ" : "Live streams only"), "reload is live only");
        android.widget.Switch mute = (android.widget.Switch) edit.getChildAt(8);
        android.widget.Switch lock = (android.widget.Switch) edit.getChildAt(9);
        check(!mute.isChecked() && !lock.isChecked() && mute.isEnabled(), "mute and lock start off");
        mute.performClick();
        check(Settings.switched(Features.PLAYBACK_MUTE_LOCK) && mute.isChecked() && !lock.isChecked(),
                "show mute without also showing lock");
        lock.setChecked(true);
        check(MenuVisibility.shown(Tools.LOCK) && changes[0] == 2, "tap and drag both update the settings preview");
        Settings.set(context, Features.PLAYBACK_SPEED, true);
        Settings.keep(context, LauncherOrder.KEY, "");
        MenuVisibility visible = new MenuVisibility(context);
        visible.getChildAt(1).performClick();
        check(!MenuVisibility.includes(Tools.QUALITY) && MenuVisibility.includes(Tools.SPEED), "hide just quality");
        ((android.widget.Switch) visible.getChildAt(1)).setChecked(true);
        check(MenuVisibility.includes(Tools.QUALITY), "drag the switch to restore quality");
        LauncherEditor editor = new LauncherEditor(context);
        LinearLayout rows = (LinearLayout) editor.getChildAt(1);
        editor.getChildAt(0).performClick();
        layout(editor, w, h);
        editor.draw(canvas);
        check(rows.getVisibility() == View.VISIBLE, "expand editor");
        check(!((LinearLayout) rows.getChildAt(6)).getChildAt(0).isEnabled(), "limit to five visible tools");
        ((LinearLayout) rows.getChildAt(1)).getChildAt(0).performClick();
        check(!LauncherOrder.load().enabled.contains(Tools.MUTE), "hide mute");
        ((LinearLayout) rows.getChildAt(2)).getChildAt(2).performClick();
        check(LauncherOrder.load().order.get(1).equals(Tools.SPEED), "reorder");
        ((LinearLayout) rows.getChildAt(1)).getChildAt(0).performClick();
        check(LauncherOrder.load().enabled.contains(Tools.MUTE), "restore mute");
        rows.getChildAt(rows.getChildCount() - 1).performClick();
        check(LauncherOrder.load().order.get(1).equals(Tools.DANMAKU), "restore defaults");
        editor.getChildAt(0).performClick();
        check(rows.getVisibility() == View.GONE, "collapse editor");
    }
}
