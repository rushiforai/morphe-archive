package io.github.jordanwoodson.extension.shared.twitch;

import android.content.res.Configuration;
import android.content.res.Resources;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/** Layout choices for Twitch's main screen and player backend. Each one keeps Twitch's behaviour while it's off. */
@SuppressWarnings("unused")
public final class TwitchLayout {
    private static final String TOP_LAYOUT = "lurk_viewer_landing_top";
    private static final String TOP_TAG = "lurk_top";
    /** Material's NavigationBarView.LABEL_VISIBILITY_UNLABELED. */
    private static final int UNLABELED = 2;

    private TwitchLayout() {
    }

    // ---------------------------------------------------------------------------------------------
    // Tablet layout

    /**
     * Injection point: each read of Twitch's isTablet and is_tablet resources, true on tablets (smallest
     * width 600 dp). isTablet makes Twitch's device form factor Tablet.
     */
    public static boolean tablet(boolean stock) {
        return stock || Settings.isEnabled("tablet_layout");
    }

    /**
     * Injection point: each read of Twitch's following_drawer_use_sidebar resource, true on screens 1024 dp
     * wide: the navigation rail instead of the bottom bar, with the Following sidebar next to it. Twitch reads
     * it again on every rotation. A phone held upright only gets it when asked for: signed in, Twitch opens
     * its 320 dp sidebar next to the rail, which leaves little of the screen.
     */
    public static boolean navigationRail(boolean stock) {
        if (stock || !Settings.isEnabled("tablet_layout")) return stock;
        if (Settings.isEnabled("tablet_rail_portrait")) return true;
        try {
            return TwitchContext.application().getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        } catch (RuntimeException e) {
            return false;
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Navigation bar

    /** 0 bottom, 1 bottom with icons only, 2 top, 3 top with icons only. */
    private static int navigationBar() {
        return Settings.getInt("navigation_bar");
    }

    /** Injection point: the main screen's layout, replaced by the copy with the bar at the top. */
    public static int landingLayout(int stock) {
        int choice = navigationBar();
        if (choice != 2 && choice != 3) return stock;
        try {
            Resources resources = TwitchContext.application().getResources();
            int top = resources.getIdentifier(TOP_LAYOUT, "layout", resources.getResourcePackageName(stock));
            if (top != 0) return top;
            Logger.d("navigation bar: no " + TOP_LAYOUT);
        } catch (RuntimeException e) {
            Logger.d("navigation bar: " + e);
        }
        return stock;
    }

    /**
     * Injection point: the end of the main screen's insets listener, which has just given the bar's group
     * ({@code group}) a bottom margin for the gesture or navigation bar.
     */
    public static void landingInsets(View group) {
        if (group == null) return;
        ViewParent parent = group.getParent();
        if (TOP_TAG.equals(group.getTag()) && parent instanceof View) {
            // The group is anchored to the top, where that margin does nothing: the screen gets the inset.
            ViewGroup.LayoutParams params = group.getLayoutParams();
            if (params instanceof ViewGroup.MarginLayoutParams) {
                View layout = (View) parent;
                int bottom = ((ViewGroup.MarginLayoutParams) params).bottomMargin;
                if (layout.getPaddingBottom() != bottom) {
                    layout.setPadding(layout.getPaddingLeft(), layout.getPaddingTop(), layout.getPaddingRight(), bottom);
                }
            }
        }
        int choice = navigationBar();
        if (choice == 1 || choice == 3) {
            // The bars in the group (viewer, creator) and the navigation rail next to it.
            hideLabels(group);
            if (parent instanceof ViewGroup) hideLabels((ViewGroup) parent);
        }
        hideButtons(group);
    }

    // Navigation buttons (issue 78): setting key, menu item ID.
    private static final String[][] BUTTONS = {
        {"nav_hide_create", "viewer_bottom_nav_create_placeholder"},
        {"nav_hide_browse", "viewer_bottom_nav_explore"},
        {"nav_hide_activity", "viewer_bottom_nav_activity"},
    };
    /** The groups whose window is watched. The values don't refer to the group, so it can be collected. */
    private static final Map<View, Boolean> watched = Collections.synchronizedMap(new WeakHashMap<>());
    /** A view class's public getMenu() when it returns a Menu (a navigation bar or rail), else NO_MENU. */
    private static final Map<Class<?>, Object> MENU_GETTERS = new ConcurrentHashMap<>();
    private static final Object NO_MENU = new Object();
    /** The buttons' menu item IDs in BUTTONS' order, then the round Create button's view ID. */
    private static volatile int[] buttonIds;

    private static boolean anyButtonHidden() {
        for (String[] button : BUTTONS) {
            if (Settings.isEnabled(button[0])) return true;
        }
        return false;
    }

    /**
     * Hides the navigation buttons switched off in Lurk settings, in the bars of the group and the rail beside it,
     * and the round Create button over its empty slot. Twitch shows the Create button and its slot again when its
     * own state changes, so this runs again after every layout of the group's window, for as long as the group is
     * in it.
     */
    private static void hideButtons(View group) {
        if (!anyButtonHidden()) return;
        applyHiddenButtons(group);
        if (watched.put(group, Boolean.TRUE) == null) {
            Watch watch = new Watch(group);
            group.addOnAttachStateChangeListener(watch);
            if (group.isAttachedToWindow()) group.getViewTreeObserver().addOnGlobalLayoutListener(watch);
            Logger.d("navigation bar: hiding buttons");
        }
    }

    /**
     * The window's layout listener for one group. The window keeps the listener for as long as it is registered,
     * so it holds the group weakly and leaves when the group leaves the window (and comes back with it): a main
     * screen Twitch builds again doesn't keep the old one alive, or worked on.
     */
    private static final class Watch implements ViewTreeObserver.OnGlobalLayoutListener, View.OnAttachStateChangeListener {
        private final WeakReference<View> group;

        Watch(View group) {
            this.group = new WeakReference<>(group);
        }

        @Override
        public void onGlobalLayout() {
            View view = group.get();
            if (view != null) applyHiddenButtons(view);
        }

        @Override
        public void onViewAttachedToWindow(View view) {
            view.getViewTreeObserver().addOnGlobalLayoutListener(this);
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            view.getViewTreeObserver().removeOnGlobalLayoutListener(this);
        }
    }

    private static void applyHiddenButtons(View group) {
        try {
            // Every layout pass of the main window ends up here: nothing to do is the common case.
            if (!anyButtonHidden()) return;
            int[] ids = buttonIds(group);
            List<View> bars = new ArrayList<>();
            collectBars(group, bars);
            if (group.getParent() instanceof ViewGroup) collectBars((View) group.getParent(), bars);
            for (int i = 0; i < BUTTONS.length; i++) {
                if (ids[i] == 0 || !Settings.isEnabled(BUTTONS[i][0])) continue;
                for (View bar : bars) {
                    Menu menu = (Menu) menuGetter(bar).invoke(bar);
                    MenuItem item = menu == null ? null : menu.findItem(ids[i]);
                    if (item != null && item.isVisible()) item.setVisible(false);
                }
            }
            if (ids[BUTTONS.length] != 0 && Settings.isEnabled(BUTTONS[0][0])) {
                View create = group.findViewById(ids[BUTTONS.length]);
                if (create != null && create.getVisibility() != View.GONE) create.setVisibility(View.GONE);
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            Logger.d("navigation bar buttons: " + e);
        }
    }

    /** Looked up once: resource IDs don't change while the app runs. */
    private static int[] buttonIds(View group) {
        int[] ids = buttonIds;
        if (ids == null) {
            Resources resources = group.getResources();
            String app = resources.getResourcePackageName(group.getId());
            ids = new int[BUTTONS.length + 1];
            for (int i = 0; i < BUTTONS.length; i++) ids[i] = resources.getIdentifier(BUTTONS[i][1], "id", app);
            ids[BUTTONS.length] = resources.getIdentifier("custom_create_bottom_nav_button", "id", app);
            buttonIds = ids;
        }
        return ids;
    }

    /** The navigation bars and rails directly in [container]: the views with a menu. */
    private static void collectBars(View container, List<View> bars) {
        if (!(container instanceof ViewGroup)) return;
        ViewGroup parent = (ViewGroup) container;
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child != null && menuGetter(child) != null) bars.add(child);
        }
    }

    /** The view's getMenu(), or null when it isn't a navigation bar. Remembered per class: asked on every layout. */
    private static Method menuGetter(View view) {
        Class<?> type = view.getClass();
        Object known = MENU_GETTERS.get(type);
        if (known == null) {
            try {
                Method getter = type.getMethod("getMenu");
                known = Menu.class.isAssignableFrom(getter.getReturnType()) ? getter : NO_MENU;
            } catch (NoSuchMethodException notABar) {
                known = NO_MENU;
            }
            MENU_GETTERS.put(type, known);
        }
        return known == NO_MENU ? null : (Method) known;
    }

    private static void hideLabels(View container) {
        if (!(container instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) container;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            try {
                Method setter = child.getClass().getMethod("setLabelVisibilityMode", int.class);
                Method getter = child.getClass().getMethod("getLabelVisibilityMode");
                if (!Integer.valueOf(UNLABELED).equals(getter.invoke(child))) setter.invoke(child, UNLABELED);
            } catch (NoSuchMethodException notABar) {
                // Not a navigation bar.
            } catch (ReflectiveOperationException | RuntimeException e) {
                Logger.d("navigation bar labels: " + e);
            }
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Force ExoPlayer

    /**
     * Injection point: the start of the player configuration's constructor. {@code format} is the content
     * format: HLS for live channels and videos, MP4 for clips and feed videos. Twitch's ExoPlayer backend
     * plays HLS manifests but not clip manifests, so only HLS is moved to it.
     */
    public static boolean forceExoPlayer(boolean stock, Enum<?> format) {
        if (stock || format == null || !"HLS".equals(format.name())) return stock;
        if (!Settings.isEnabled("force_exoplayer")) return false;
        Logger.d("player: ExoPlayer for " + format.name());
        return true;
    }

    /** How close to live ExoPlayer starts, and how often it looks for new segments: about one of Twitch's segments. */
    private static final long EXO_LIVE_DISTANCE_US = 8_000_000, EXO_RELOAD_US = 2_000_000;

    /** Injection point: how long before the playlist's end ExoPlayer starts a live stream, in microseconds. */
    public static long exoLiveDistance(long original) {
        return Settings.isEnabled("force_exoplayer") ? Math.min(original, EXO_LIVE_DISTANCE_US) : original;
    }

    /** Injection point: how long ExoPlayer waits before it loads a live playlist again, in microseconds. */
    public static long exoPlaylistReload(long original) {
        return Settings.isEnabled("force_exoplayer") ? Math.min(original, EXO_RELOAD_US) : original;
    }

    // ---------------------------------------------------------------------------------------------
}
