/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.extension.pinedrama.feed;

import android.app.Activity;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.AbsListView;
import android.widget.HorizontalScrollView;
import android.widget.ScrollView;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceIdCache;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.pinedrama.settings.SettingsStatus;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Hides the camera button at the bottom of a hashtag page (Hushfeed's Hide sound page buttons,
 * hashtag half). PineDrama keeps TikTok's hashtag page, ChallengeDetailActivity, whose button is
 * ShootAssem's container. The page can swap in another copy of the same layout while it's open,
 * so a layout listener keeps every copy hidden until the page stops or the switch goes off.
 * PineDrama has no sound page to go with it.
 */
public final class HashtagPageButton {
    /** A page that never shows the button costs one tree walk per this long, not one per layout. */
    private static final long SEARCH_GAP_MS = 250;
    /** ShootAssem's container on PineDrama 48.3.4, the third id it loads (icon, label, then this). */
    private static final String SHOOT_BUTTON_ID = "48.3.4:l_c";
    private static final ResourceIdCache RESOURCE_IDS = new ResourceIdCache();

    private static final Map<Activity, Watcher> WATCHERS = new WeakHashMap<>();

    private HashtagPageButton() {
    }

    static boolean enabled() {
        return SettingsStatus.hideHashtagButtonEnabled && Settings.HIDE_HASHTAG_BUTTON.get()
                && !Setting.isPaused();
    }

    /** Called first thing in the hashtag page's onResume. */
    public static void onHashtagResume(Activity activity) {
        if (activity == null) return;
        try {
            int shoot = RESOURCE_IDS.resolve(activity.getResources(), activity.getPackageName(),
                    SHOOT_BUTTON_ID, false);
            watch(activity, shoot);
        } catch (RuntimeException | LinkageError error) {
            Logger.printException(() -> "Could not hide the hashtag page button", error);
        }
    }

    static void watch(Activity activity, int shootId) {
        Watcher watcher = WATCHERS.get(activity);
        if (!enabled() || shootId == 0) {
            if (watcher != null) watcher.stop();
            return;
        }
        if (watcher == null) {
            watcher = new Watcher(activity, shootId);
            WATCHERS.put(activity, watcher);
            watcher.listen();
        }
        watcher.hide();
    }

    /** One page's button: hides it, keeps it hidden, and puts it back when it stops. */
    private static final class Watcher implements ViewTreeObserver.OnGlobalLayoutListener {
        private final WeakReference<Activity> page;
        /** Each box this hid and the visibility it had before. */
        private final Map<View, Integer> hidden = new WeakHashMap<>();
        private final int shootId;
        private final Runnable search = this::hide;
        private long lastSearch;
        private boolean listening;

        Watcher(Activity activity, int shootId) {
            this.shootId = shootId;
            page = new WeakReference<>(activity);
        }

        void listen() {
            Activity activity = page.get();
            if (activity == null || listening) return;
            activity.getWindow().getDecorView().getViewTreeObserver().addOnGlobalLayoutListener(this);
            listening = true;
        }

        void stop() {
            Activity activity = page.get();
            if (activity != null && listening) {
                WATCHERS.remove(activity);
                activity.getWindow().getDecorView().removeCallbacks(search);
                ViewTreeObserver observer = activity.getWindow().getDecorView().getViewTreeObserver();
                if (observer.isAlive()) observer.removeOnGlobalLayoutListener(this);
            }
            listening = false;
            for (Map.Entry<View, Integer> box : new ArrayList<>(hidden.entrySet())) {
                if (box.getKey().getVisibility() == View.GONE) box.getKey().setVisibility(box.getValue());
            }
            hidden.clear();
        }

        @Override
        public void onGlobalLayout() {
            try {
                if (!enabled()) {
                    stop();
                    return;
                }
                // A box PineDrama showed again goes straight back, without a search.
                for (View box : new ArrayList<>(hidden.keySet())) {
                    if (box.getVisibility() != View.GONE) box.setVisibility(View.GONE);
                }
                Activity activity = page.get();
                if (activity == null) return;
                View root = activity.getWindow().getDecorView();
                root.removeCallbacks(search);
                long delay = SEARCH_GAP_MS - (SystemClock.uptimeMillis() - lastSearch);
                if (delay > 0) root.postDelayed(search, delay);
                else hide();
            } catch (Throwable error) {
                Logger.printException(() -> "Hide hashtag page button failed", error);
            }
        }

        void hide() {
            Activity activity = page.get();
            if (activity == null || activity.isFinishing() || !listening) return;
            if (!enabled()) {
                stop();
                return;
            }
            lastSearch = SystemClock.uptimeMillis();
            View content = activity.findViewById(android.R.id.content);
            if (content == null || content.getHeight() <= 0) return;
            List<View> boxes = new ArrayList<>();
            collect(content, shootId, boxes);
            int count = 0;
            for (View box : boxes) {
                if (hidden.containsKey(box)) continue;
                hidden.put(box, box.getVisibility());
                box.setVisibility(View.GONE);
                count++;
            }
            if (count > 0) {
                int hiddenNow = count;
                Logger.printDebug(() -> "Hashtag page: hid " + hiddenNow + " button(s)");
            }
        }
    }

    /** A hidden copy may come before the shown one, so findViewById could miss the visible button. */
    private static void collect(View view, int shootId, List<View> boxes) {
        if (view.getVisibility() != View.VISIBLE || isHushPines(view) || scrollsItsContent(view)) return;
        if (view.getId() == shootId) {
            boxes.add(view);
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collect(group.getChildAt(i), shootId, boxes);
            }
        }
    }

    /** The list of videos, the header's row of buttons, and anything else that scrolls. */
    private static boolean scrollsItsContent(View view) {
        if (view instanceof ScrollView || view instanceof HorizontalScrollView || view instanceof AbsListView) {
            return true;
        }
        for (Class<?> type = view.getClass(); type != null && type != View.class; type = type.getSuperclass()) {
            String name = type.getName();
            if (name.endsWith("RecyclerView") || name.endsWith("NestedScrollView") || name.endsWith("ViewPager")
                    || name.endsWith("ViewPager2")) return true;
        }
        return false;
    }

    /** HushPine's own views are tagged and never hidden here. */
    private static boolean isHushPines(View view) {
        Object tag = view.getTag();
        return tag instanceof String && (((String) tag).startsWith("hushpine_") || ((String) tag).startsWith("hushfeed_"));
    }
}
