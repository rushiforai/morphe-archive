/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.SaveButtonColorSetting;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.ResourceType;
import app.hushpinterest.extension.shared.ResourceUtils;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/** Keeps host tab models and menu actions intact while folding away selected views. */
public final class InterfaceControls {
    private InterfaceControls() {}

    private static final Map<View, String> navigation = new WeakHashMap<>();
    private static final Map<View, Integer> hidden = new WeakHashMap<>();
    private static final Map<View, Boolean> greetingRows = new WeakHashMap<>();

    private static final String HOME_TABS = "home_feed_view_pager_tab_layout";
    private static final String HOME_TABS_LOADING = "home_feed_tabs_placeholder_loading_layout";
    private static volatile int homeTabsId = View.NO_ID;

    private static final String SEARCH_HEADER = "header_bar";
    private static final String SEARCH_BACK = "slp_back_button_container";
    private static final Map<View, Boolean> searchPages = new WeakHashMap<>();
    private static final Map<View, Boolean> pinSheets = new WeakHashMap<>();
    private static final String SEARCH_LOCATION = "SEARCH_LANDING";
    private static final String SEARCH_BAR = "header_static_search_bar";
    static volatile Object searchLocationForTests;

    /** Called after the host assigns a navigation view its ID. Home and Profile always remain. */
    public static void bindNavigation(View view, Object tab) {
        try {
            if (view == null || !(tab instanceof Enum<?>)) return;
            String name = ((Enum<?>) tab).name();
            synchronized (navigation) { navigation.put(view, name); }
            collapse(view, hideNavigation(name));
            visit(view, InterfaceControls::applyBadge);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_NAVIGATION_BUTTONS, "navigation view", failure);
        }
    }

    static boolean hideNavigation(String name) {
        if ("CREATE".equals(name)) {
            return UiHooks.enabled(FamilyNames.HIDE_NAVIGATION_BUTTONS, Settings.HIDE_NAV_CREATE);
        }
        if ("NOTIFICATIONS".equals(name)) {
            return UiHooks.enabled(FamilyNames.HIDE_NAVIGATION_BUTTONS, Settings.HIDE_NAV_NOTIFICATIONS);
        }
        if ("SEARCH".equals(name)) {
            return UiHooks.enabled(FamilyNames.HIDE_NAVIGATION_BUTTONS, Settings.HIDE_NAV_SEARCH);
        }
        return false;
    }

    /**
     * Called once Home's greeting header has put its buttons in their row: an optional tuner, then
     * Create, then the Notifications or Inbox button in a frame of its own. On accounts with this
     * header the bottom bar has no Create or Notifications, so the same two switches fold these. A
     * return to Home from another screen, Hush settings included, brings back window focus, which
     * reapplies them, since nothing else rebuilds the header then.
     */
    public static void greetingHeader(View row) {
        try {
            if (!(row instanceof ViewGroup)) return;
            boolean first;
            synchronized (greetingRows) { first = greetingRows.put(row, Boolean.TRUE) == null; }
            refreshGreetingHeader(row);
            if (first) {
                GreetingFocus watch = new GreetingFocus(row);
                row.addOnAttachStateChangeListener(watch);
                if (row.isAttachedToWindow()) watch.onViewAttachedToWindow(row);
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_NAVIGATION_BUTTONS, "greeting header", failure);
        }
    }

    static void refreshGreetingHeader(View row) {
        ViewGroup group = (ViewGroup) row;
        for (int index = 0; index < group.getChildCount(); index++) {
            View child = group.getChildAt(index);
            String tab = greetingTab(resourceName(child));
            if (tab == null) continue;
            boolean hide = hideNavigation(tab);
            collapse(child, hide);
            visit(child, InterfaceControls::applyBadge);
            if (hide) HookStatus.counted(FamilyNames.HIDE_NAVIGATION_BUTTONS, "CREATE".equals(tab)
                    ? "header Create hidden" : "header Notifications hidden");
        }
    }

    static String greetingTab(String name) {
        if ("home_feed_greeting_header_create_icon".equals(name)) return "CREATE";
        if (GREETING_BELL.equals(name)) return "NOTIFICATIONS";
        return null;
    }

    /** The frame at the top of Home that holds the bell or Inbox button and its dot. */
    private static final String GREETING_BELL = "home_feed_greeting_header_newshub_icon";
    /** The dot or count Pinterest's layout gives every bottom bar tab. */
    private static final String TAB_BADGE = "empty_badge";
    private static final int DARK_TEXT = 0xFF111111;
    /** Every indicator Pinterest has updated, and the visibility its state last asked for. */
    private static final Map<View, Integer> badges = new WeakHashMap<>();
    /** The Notifications dots hidden here, so only those are put back. */
    private static final Map<View, Boolean> hiddenBadges = new WeakHashMap<>();
    private static final Map<View, BadgePaint> paintedBadges = new WeakHashMap<>();

    /** What a painted dot wore before, and what it wears now. */
    private static final class BadgePaint {
        final ColorStateList before, paint;
        @Nullable final ColorStateList text, dark;

        BadgePaint(ColorStateList before, ColorStateList paint, @Nullable ColorStateList text, @Nullable ColorStateList dark) {
            this.before = before;
            this.paint = paint;
            this.text = text;
            this.dark = dark;
        }
    }

    /**
     * Called as one of Pinterest's indicators, the dot or count it puts on a button, finishes
     * putting on a new state, with the visibility that state asks for (#48). The one on
     * Notifications, in the bottom bar or at the top of Home, stays hidden while Hide Notifications
     * dot is on, and wears the color picked for it. Pinterest shows and hides it only when its
     * state changes, and every change comes back through here, so a dot hidden here stays hidden.
     * Off or paused, a dot hidden here goes back to what Pinterest asked for, and a cleared color
     * gives back Pinterest's own. Nothing about your notifications changes. Never throws.
     */
    public static void navigationBadge(View indicator, int wanted) {
        if (indicator == null) return;
        try {
            synchronized (badges) { badges.put(indicator, wanted); }
            applyBadge(indicator);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_NAVIGATION_BUTTONS, "notifications dot", failure);
        }
    }

    /** Puts the switch and the color on [indicator] again, if Pinterest has updated it before. */
    static void applyBadge(View indicator) {
        Integer wanted;
        synchronized (badges) { wanted = badges.get(indicator); }
        if (wanted == null) return;
        boolean notifications = notificationsBadge(indicator);
        boolean hide = notifications && UiHooks.enabled(FamilyNames.HIDE_NAVIGATION_BUTTONS, Settings.HIDE_NAV_BADGE);
        synchronized (hiddenBadges) {
            if (hide) {
                hiddenBadges.put(indicator, Boolean.TRUE);
                if (indicator.getVisibility() != View.GONE) {
                    indicator.setVisibility(View.GONE);
                    if (wanted == View.VISIBLE) HookStatus.counted(FamilyNames.HIDE_NAVIGATION_BUTTONS, "notifications dot hidden");
                }
            } else if (hiddenBadges.remove(indicator) != null && indicator.getVisibility() != wanted) {
                indicator.setVisibility(wanted);
            }
        }
        paintBadge(indicator, notifications && Utils.settingsReady()
                ? SaveButtonColorSetting.color(SaveButtonColorSetting.NAV_BADGE_COLOR.get()) : null);
    }

    /**
     * Whether [indicator] is the Notifications dot: the one in the frame at the top of Home that
     * holds the bell, or the bottom bar's tab dot inside the tab Pinterest bound as Notifications.
     */
    static boolean notificationsBadge(View indicator) {
        ViewParent parent = indicator.getParent();
        if (parent instanceof View && GREETING_BELL.equals(resourceName((View) parent))) return true;
        if (!TAB_BADGE.equals(resourceName(indicator))) return false;
        for (; parent instanceof View; parent = parent.getParent()) {
            String tab;
            synchronized (navigation) { tab = navigation.get(parent); }
            if (tab != null) return "NOTIFICATIONS".equals(tab);
        }
        return false;
    }

    /**
     * Tints the dot [color], or takes off a tint put on here when there's none. A light color gets
     * dark text, so a count on it stays readable.
     */
    private static void paintBadge(View indicator, @Nullable Integer color) {
        BadgePaint was;
        synchronized (paintedBadges) { was = paintedBadges.remove(indicator); }
        if (was != null) {
            boolean ours = indicator.getBackgroundTintList() == was.paint;
            if (ours && color != null && color == was.paint.getDefaultColor()) {
                synchronized (paintedBadges) { paintedBadges.put(indicator, was); }
                return;
            }
            if (ours) indicator.setBackgroundTintList(was.before);
            if (was.dark != null && indicator instanceof TextView && ((TextView) indicator).getTextColors() == was.dark) {
                ((TextView) indicator).setTextColor(was.text);
            }
        }
        if (color == null) return;
        ColorStateList before = indicator.getBackgroundTintList();
        ColorStateList paint = ColorStateList.valueOf(color);
        ColorStateList text = null, dark = null;
        // White text under 3:1 against the color is hard to read, so it goes dark.
        if (indicator instanceof TextView && 1.05 / (Color.luminance(color) + 0.05) < 3) {
            text = ((TextView) indicator).getTextColors();
            dark = ColorStateList.valueOf(DARK_TEXT);
            ((TextView) indicator).setTextColor(dark);
        }
        indicator.setBackgroundTintList(paint);
        synchronized (paintedBadges) { paintedBadges.put(indicator, new BadgePaint(before, paint, text, dark)); }
    }

    /** Listens to the window the header row is in, and only while it's in one. */
    private static final class GreetingFocus
            implements View.OnAttachStateChangeListener, ViewTreeObserver.OnWindowFocusChangeListener {
        private final View row;
        private ViewTreeObserver observer;

        GreetingFocus(View row) { this.row = row; }

        @Override public void onViewAttachedToWindow(View view) {
            if (observer != null) return;
            observer = view.getViewTreeObserver();
            observer.addOnWindowFocusChangeListener(this);
        }

        @Override public void onViewDetachedFromWindow(View view) {
            if (observer != null && observer.isAlive()) observer.removeOnWindowFocusChangeListener(this);
            observer = null;
        }

        @Override public void onWindowFocusChanged(boolean hasFocus) {
            if (!hasFocus) return;
            try {
                refreshGreetingHeader(row);
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.HIDE_NAVIGATION_BUTTONS, "greeting header", failure);
            }
        }
    }

    /** A layout pass reapplies the selection, including restoring a view when its switch is off. */
    public static void refreshNavigation(View root) {
        try {
            visit(root, view -> {
                String name;
                synchronized (navigation) { name = navigation.get(view); }
                if (name != null) collapse(view, hideNavigation(name));
                applyBadge(view);
            });
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_NAVIGATION_BUTTONS, "navigation layout", failure);
        }
    }

    /**
     * Called first in every TabLayout's onMeasure with the height it was offered. While Hide Home
     * tabs is on, Home's row measures at no height, and the pager hanging off its bottom edge moves
     * up. The row stays attached, so Pinterest's pager and tab code run as they always do. Anything
     * beside the row, such as the tuner button, folds with it, and so does the shimmer Pinterest
     * shows in its place while the tabs load. Pinterest hides that shimmer itself once they're in,
     * so it's never put back.
     */
    public static int homeTabsHeight(View tabs, int widthSpec, int heightSpec) {
        try {
            if (tabs == null || !isHomeTabs(tabs)) return heightSpec;
            boolean hide = UiHooks.enabled(FamilyNames.HIDE_NAVIGATION_BUTTONS, Settings.HIDE_HOME_TABS);
            if (tabs.getParent() instanceof ViewGroup) {
                ViewGroup row = (ViewGroup) tabs.getParent();
                for (int index = 0; index < row.getChildCount(); index++) {
                    View child = row.getChildAt(index);
                    if (child != tabs) collapse(child, hide);
                }
                if (hide && row.getParent() instanceof ViewGroup) foldTabsLoading((ViewGroup) row.getParent());
            }
            return hide ? View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.EXACTLY) : heightSpec;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_NAVIGATION_BUTTONS, "home tabs", failure);
            return heightSpec;
        }
    }

    private static boolean isHomeTabs(View tabs) {
        int id = tabs.getId();
        if (id == View.NO_ID) return false;
        if (id == homeTabsId) return true;
        if (!HOME_TABS.equals(resourceName(tabs))) return false;
        homeTabsId = id;
        return true;
    }

    private static void foldTabsLoading(ViewGroup page) {
        for (int index = 0; index < page.getChildCount(); index++) {
            View child = page.getChildAt(index);
            if (child.getVisibility() != View.GONE && HOME_TABS_LOADING.equals(resourceName(child))) {
                child.setVisibility(View.GONE);
            }
        }
    }

    /**
     * Called with the Search page's root as Pinterest finishes creating it. Blank Search page folds
     * every child of the root but the search bar's header and its back button, the list and the
     * loading spinner included. Pinterest shows those again as the page loads, and each time that
     * lays the root out, which folds them again. Coming back from another screen, Hush settings
     * included, brings back window focus, which picks up a changed switch.
     */
    public static void searchLanding(View page) {
        try {
            if (page == null) return;
            boolean first;
            synchronized (searchPages) { first = searchPages.put(page, Boolean.TRUE) == null; }
            if (first) {
                SearchPageWatch watch = new SearchPageWatch(page);
                page.addOnLayoutChangeListener(watch);
                page.addOnAttachStateChangeListener(watch);
                if (page.isAttachedToWindow()) watch.onViewAttachedToWindow(page);
            }
            refreshSearchLanding(page);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_SEARCH_HISTORY, "search page", failure);
        }
    }

    private static void refreshSearchLanding(View page) {
        if (!(page instanceof ViewGroup)) return;
        boolean blank = UiHooks.enabled(FamilyNames.HIDE_SEARCH_HISTORY, Settings.BLANK_SEARCH_PAGE);
        ViewGroup root = (ViewGroup) page;
        for (int index = 0; index < root.getChildCount(); index++) {
            View child = root.getChildAt(index);
            String name = resourceName(child);
            collapse(child, blank && !SEARCH_HEADER.equals(name) && !SEARCH_BACK.equals(name));
        }
    }

    /** The overflow sheet builds its rows after its view exists, and more can arrive as data loads. */
    private static final class PinSheetWatch implements View.OnAttachStateChangeListener,
            ViewTreeObserver.OnGlobalLayoutListener {
        private final View sheet;
        private ViewTreeObserver observer;

        PinSheetWatch(View sheet) { this.sheet = sheet; }

        @Override public void onViewAttachedToWindow(View view) {
            if (observer != null) return;
            observer = view.getViewTreeObserver();
            observer.addOnGlobalLayoutListener(this);
            pinMenuRows(sheet);
        }

        @Override public void onViewDetachedFromWindow(View view) {
            if (observer != null && observer.isAlive()) observer.removeOnGlobalLayoutListener(this);
            observer = null;
        }

        @Override public void onGlobalLayout() {
            pinMenuRows(sheet);
        }
    }

    private static final class SearchPageWatch implements View.OnLayoutChangeListener,
            View.OnAttachStateChangeListener, ViewTreeObserver.OnWindowFocusChangeListener {
        private final View page;
        private ViewTreeObserver observer;

        SearchPageWatch(View page) { this.page = page; }

        @Override public void onLayoutChange(View view, int left, int top, int right, int bottom,
                                             int oldLeft, int oldTop, int oldRight, int oldBottom) {
            refresh();
        }

        @Override public void onViewAttachedToWindow(View view) {
            if (observer != null) return;
            observer = view.getViewTreeObserver();
            observer.addOnWindowFocusChangeListener(this);
        }

        @Override public void onViewDetachedFromWindow(View view) {
            if (observer != null && observer.isAlive()) observer.removeOnWindowFocusChangeListener(this);
            observer = null;
        }

        @Override public void onWindowFocusChanged(boolean hasFocus) {
            if (hasFocus) refresh();
        }

        private void refresh() {
            try {
                refreshSearchLanding(page);
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.HIDE_SEARCH_HISTORY, "search page", failure);
            }
        }
    }

    /**
     * Called first in the bottom bar's click handler. Answers 1 when it has taken the press: Search
     * pressed again while the Search page is showing, with the page's search bar on screen. The bar
     * gets the click its own text answers, or a real tap at its center when the text has no click of
     * its own, and Pinterest puts the cursor in the field and brings up the keyboard the way it does
     * for a finger. Any other press carries on as usual, and so does this one if nothing takes it.
     *
     * <p>A quick double tap from another screen lands its second press before the Search page is
     * up (#59). That press goes on to Pinterest too, and the search bar gets its tap once the page
     * shows it, if it does so within {@link #SEARCH_WAIT_MS}. The floating bottom bar turns Search
     * into a search bar of its own on the Search page, and Pinterest opens typing from that itself.
     * Each outcome is counted, so a support report says which way a press went.
     */
    public static int searchTabPress(View bar, View tab) {
        try {
            if (bar == null || tab == null) return 0;
            String name;
            synchronized (navigation) { name = navigation.get(tab); }
            if (!"SEARCH".equals(name)) {
                // Another tab drops a press still waiting for the Search page.
                if (name != null) forgetSearchPress(bar);
                return 0;
            }
            if (!UiHooks.enabled(FamilyNames.HIDE_NAVIGATION_BUTTONS, Settings.SEARCH_TAB_KEYBOARD)) return 0;
            long now = SystemClock.uptimeMillis();
            Long last;
            synchronized (searchPresses) { last = searchPresses.put(bar, now); }
            boolean quick = last != null && now - last <= SECOND_PRESS_MS;
            if (!quick && !onSearchLanding(bar)) return 0;
            if (searchPill(bar)) {
                forgetSearchPress(bar);
                HookStatus.counted(FamilyNames.HIDE_NAVIGATION_BUTTONS, SEARCH_IN_BAR);
                return 0;
            }
            View field = onSearchLanding(bar) ? searchField(bar) : null;
            if (field == null) {
                waitForSearchBar(bar, now);
                return 0;
            }
            forgetSearchPress(bar);
            return openSearch(field, SEARCH_TAPPED) ? 1 : 0;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_NAVIGATION_BUTTONS, "search tab", failure);
            return 0;
        }
    }

    /** Answers null here. Patching writes the read of the screen the bottom bar's navigation is on. */
    public static Object currentLocation(Object bar) {
        return null;
    }

    /** A second press of Search this soon after the first is taken even before the page shows. */
    static final long SECOND_PRESS_MS = 700;
    /** How long such a press waits for the Search page's search bar, and how often it looks. */
    static final long SEARCH_WAIT_MS = 1500;
    private static final long SEARCH_LOOK_MS = 50;

    private static final String SEARCH_TEXT = "static_search_text";
    private static final String SEARCH_PILL = "menu_search_bar";
    private static final String SEARCH_TAPPED = "search bar tapped";
    private static final String SEARCH_TAPPED_LATER = "search bar tapped once the page showed";
    private static final String SEARCH_NO_TAP = "search bar took no tap";
    private static final String SEARCH_IN_BAR = "search bar is in the bottom bar";
    private static final String SEARCH_WAITING = "waiting for the search bar";
    private static final String SEARCH_NEVER = "search bar never showed";

    private static final Map<View, Long> searchPresses = new WeakHashMap<>();
    private static final Map<View, SearchWait> searchWaits = new WeakHashMap<>();

    private static boolean onSearchLanding(View bar) {
        Object forced = searchLocationForTests;
        Object location = forced != null ? forced : currentLocation(bar);
        return location instanceof Enum<?> && SEARCH_LOCATION.equals(((Enum<?>) location).name());
    }

    /** The search bar in the Search page's header, on screen, or null. */
    private static View searchField(View bar) {
        View[] field = new View[1];
        visit(bar.getRootView(), view -> {
            if (field[0] == null && SEARCH_BAR.equals(resourceName(view)) && searchHeader(view) != null
                    && onScreen(view)) field[0] = view;
        });
        return field[0];
    }

    /** True when the bottom bar shows its own search bar, the one the floating bar puts in Search's place. */
    private static boolean searchPill(View bar) {
        boolean[] found = {false};
        visit(bar, view -> {
            if (!found[0] && SEARCH_PILL.equals(resourceName(view)) && onScreen(view)) found[0] = true;
        });
        return found[0];
    }

    /**
     * Opens typing from the header's search bar. Its text carries the click Pinterest's header
     * gives it; a bar without one gets a tap at its center through the header's touch handling.
     */
    private static boolean openSearch(View field, String outcome) {
        View[] text = new View[1];
        visit(field, view -> {
            if (text[0] == null && SEARCH_TEXT.equals(resourceName(view)) && view.hasOnClickListeners()) text[0] = view;
        });
        boolean opened = text[0] != null ? text[0].performClick() : tap(searchHeader(field), field);
        HookStatus.counted(FamilyNames.HIDE_NAVIGATION_BUTTONS, opened ? outcome : SEARCH_NO_TAP);
        return opened;
    }

    private static void forgetSearchPress(View bar) {
        synchronized (searchPresses) { searchPresses.remove(bar); }
        SearchWait wait;
        synchronized (searchWaits) { wait = searchWaits.remove(bar); }
        if (wait != null) wait.stop();
    }

    private static void waitForSearchBar(View bar, long now) {
        HookStatus.counted(FamilyNames.HIDE_NAVIGATION_BUTTONS, SEARCH_WAITING);
        // The next press starts a fresh pair rather than counting as a third quick one.
        synchronized (searchPresses) { searchPresses.remove(bar); }
        SearchWait wait = new SearchWait(bar, now + SEARCH_WAIT_MS);
        SearchWait old;
        synchronized (searchWaits) { old = searchWaits.put(bar, wait); }
        if (old != null) old.stop();
        wait.handler.postDelayed(wait, SEARCH_LOOK_MS);
    }

    /** A quick second press of Search, looking for the Search page's search bar until it shows or time runs out. */
    private static final class SearchWait implements Runnable {
        final Handler handler = new Handler(Looper.getMainLooper());
        private final View bar;
        private final long until;

        SearchWait(View bar, long until) {
            this.bar = bar;
            this.until = until;
        }

        void stop() {
            handler.removeCallbacks(this);
        }

        private boolean current() {
            synchronized (searchWaits) { return searchWaits.get(bar) == this; }
        }

        private void finish() {
            synchronized (searchWaits) { if (searchWaits.get(bar) == this) searchWaits.remove(bar); }
        }

        @Override public void run() {
            try {
                if (!current()) return;
                if (searchPill(bar)) {
                    finish();
                    HookStatus.counted(FamilyNames.HIDE_NAVIGATION_BUTTONS, SEARCH_IN_BAR);
                    return;
                }
                View field = onSearchLanding(bar) ? searchField(bar) : null;
                if (field != null) {
                    finish();
                    openSearch(field, SEARCH_TAPPED_LATER);
                    return;
                }
                if (SystemClock.uptimeMillis() >= until) {
                    finish();
                    HookStatus.counted(FamilyNames.HIDE_NAVIGATION_BUTTONS, SEARCH_NEVER);
                    return;
                }
                handler.postDelayed(this, SEARCH_LOOK_MS);
            } catch (Throwable failure) {
                finish();
                HookStatus.threw(FamilyNames.HIDE_NAVIGATION_BUTTONS, "search tab", failure);
            }
        }
    }

    /**
     * Called with Pinterest's answer to whether the Search page's search bar sits in the bottom
     * bar, as the page sets up its header. On a yes Pinterest leaves the header empty and the bottom
     * bar's Search button turns into the search bar. Blank Search page folds everything on the page
     * but that header, and Hide Search button folds the bottom bar's one, so with either switch on
     * the answer is no and Pinterest puts its own search bar back at the top of the page (#43).
     */
    public static int searchBarBelow(int pinterest) {
        try {
            if (pinterest == 0) return 0;
            if (!UiHooks.enabled(FamilyNames.HIDE_SEARCH_HISTORY, Settings.BLANK_SEARCH_PAGE)
                    && !UiHooks.enabled(FamilyNames.HIDE_NAVIGATION_BUTTONS, Settings.HIDE_NAV_SEARCH)) return pinterest;
            HookStatus.counted(FamilyNames.HIDE_SEARCH_HISTORY, "search bar kept at the top");
            return 0;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_SEARCH_HISTORY, "search bar", failure);
            return pinterest;
        }
    }

    private static ViewGroup searchHeader(View field) {
        for (ViewParent parent = field.getParent(); parent instanceof ViewGroup; parent = parent.getParent()) {
            if (SEARCH_HEADER.equals(resourceName((View) parent))) return (ViewGroup) parent;
        }
        return null;
    }

    private static boolean onScreen(View view) {
        if (view.getWidth() <= 0 || view.getHeight() <= 0) return false;
        View current = view;
        while (true) {
            if (current.getVisibility() != View.VISIBLE) return false;
            ViewParent parent = current.getParent();
            if (!(parent instanceof View)) return true;
            current = (View) parent;
        }
    }

    private static boolean tap(ViewGroup header, View field) {
        float x = field.getWidth() / 2f;
        float y = field.getHeight() / 2f;
        for (View view = field; view != header; view = (View) view.getParent()) {
            View parent = (View) view.getParent();
            x += view.getLeft() + view.getTranslationX() - parent.getScrollX();
            y += view.getTop() + view.getTranslationY() - parent.getScrollY();
        }
        long now = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, x, y, 0);
        MotionEvent up = MotionEvent.obtain(now, now, MotionEvent.ACTION_UP, x, y, 0);
        down.setSource(InputDevice.SOURCE_TOUCHSCREEN);
        up.setSource(InputDevice.SOURCE_TOUCHSCREEN);
        try {
            if (!header.dispatchTouchEvent(down)) return false;
            header.dispatchTouchEvent(up);
            return true;
        } finally {
            down.recycle();
            up.recycle();
        }
    }

    /**
     * Only the trailing icon action containers. Back, leading actions, text and avatars remain. A
     * trailing group stays when it holds Pinterest's own Settings button, and on a profile's top bar
     * when it holds the Options (three-dot) button, which is the way to Settings on accounts whose
     * profile has no gear. The other buttons in a kept group still fold.
     */
    public static void headerButtons(View root) {
        try {
            if (root == null) return;
            boolean hide = UiHooks.enabled(FamilyNames.HIDE_HEADER_BUTTONS, Settings.HIDE_HEADER_BUTTONS);
            // The native Saved header builds its COG action with R.string.settings (14.39.0,
            // profile/n0.y3) and the profile header its ELLIPSIS with R.string.options (14.45.0,
            // profile/v0.C4). Read through the host view, never Hush's language context.
            String settingsTitle = hide ? hostText(root, "settings") : null;
            String optionsTitle = hide && PROFILE_HEADER.equals(resourceName(root)) ? hostText(root, "options") : null;
            visit(root, view -> {
                String name = resourceName(view);
                if (!headerAction(name)) return;
                boolean options = labeled(view, optionsTitle);
                boolean keep = options || labeled(view, settingsTitle);
                if (hide && options) HookStatus.counted(FamilyNames.HIDE_HEADER_BUTTONS, "profile Options kept");
                // Keep the ancestor group as well. Optional siblings still get their own visit.
                collapse(view, hide && !keep);
                if (!HEADER_ACTIONS.equals(name) || !(view instanceof ViewGroup)) return;
                ViewGroup group = (ViewGroup) view;
                for (int index = 0; index < group.getChildCount(); index++) {
                    View child = group.getChildAt(index);
                    // A button with an action id of its own is decided on its own visit.
                    if (headerAction(resourceName(child))) continue;
                    collapse(child, hide && keep && !labeled(child, settingsTitle) && !labeled(child, optionsTitle));
                }
            });
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_HEADER_BUTTONS, "header layout", failure);
        }
    }

    private static final String PROFILE_HEADER = "profile_actions_header_bar";
    private static final String HEADER_ACTIONS = "end_container_icon_buttons";

    static boolean headerAction(String name) {
        return "end_container_icon_bt".equals(name) || HEADER_ACTIONS.equals(name);
    }

    /** The host's own text for its string [name], in the host's language, or null if it has none. */
    private static String hostText(View root, String name) {
        int id = ResourceUtils.getIdentifier(root.getContext(), ResourceType.STRING, name);
        return id == 0 ? null : root.getResources().getText(id).toString();
    }

    /** True when [view] or a view inside it is labeled [title] for accessibility. */
    private static boolean labeled(View view, String title) {
        if (title == null) return false;
        boolean[] found = {false};
        visit(view, child -> {
            CharSequence label = child.getContentDescription();
            if (label != null && title.contentEquals(label)) found[0] = true;
        });
        return found[0];
    }

    /** The key comes from a matched native title resource, independently of the display language. */
    public static void pinMenuItem(View view, String resource) {
        try {
            boolean hide = hidePinMenuItem(resource);
            collapse(view, hide);
            // This is construction-time visibility after collapse, before attachment and native
            // menu gating. Only these four patch-supplied constants can enter the census; three
            // outcomes per key fit within HookStatus's fixed sixteen-counter family limit.
            if (view != null && ("overflow_menu_add_to_collage".equals(resource)
                    || "overflow_menu_remix_collage".equals(resource)
                    || "contextmenu_visual_search_image".equals(resource)
                    || "overflow_menu_pin_boost".equals(resource))) {
                String state = hide ? "hidden by fixed switch at construction"
                        : view.getVisibility() == View.VISIBLE ? "visible at construction" : "not visible at construction";
                HookStatus.counted(FamilyNames.HIDE_PIN_MENU_ITEMS, resource + " " + state);
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_PIN_MENU_ITEMS, "pin menu item", failure);
        }
    }

    /** First in the pin menu's onMeasure, so a picked row is gone before the menu takes its height. */
    public static void pinMenuRows(View menu) {
        try {
            PinMenuRows.apply(menu, UiHooks.enabled(FamilyNames.HIDE_PIN_MENU_ITEMS, Settings.HIDE_PIN_MENU_ROWS));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_PIN_MENU_ITEMS, "pin menu rows", failure);
        }
    }

    /** First in the overflow sheet's onViewCreated, with the sheet's view. Its rows come later. */
    public static void pinMenuSheet(View sheet) {
        try {
            if (sheet == null || !UiHooks.enabled(FamilyNames.HIDE_PIN_MENU_ITEMS, Settings.HIDE_PIN_MENU_ROWS)) return;
            synchronized (pinSheets) {
                if (pinSheets.put(sheet, Boolean.TRUE) != null) return;
            }
            PinSheetWatch watch = new PinSheetWatch(sheet);
            sheet.addOnAttachStateChangeListener(watch);
            if (sheet.isAttachedToWindow()) watch.onViewAttachedToWindow(sheet);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_PIN_MENU_ITEMS, "pin menu sheet", failure);
        }
    }

    static boolean hidePinMenuItem(String resource) {
        if ("overflow_menu_add_to_collage".equals(resource) || "overflow_menu_remix_collage".equals(resource)) {
            return UiHooks.enabled(FamilyNames.HIDE_PIN_MENU_ITEMS, Settings.HIDE_PIN_MENU_COLLAGE);
        }
        if ("contextmenu_visual_search_image".equals(resource)) {
            return UiHooks.enabled(FamilyNames.HIDE_PIN_MENU_ITEMS, Settings.HIDE_PIN_MENU_VISUAL_SEARCH);
        }
        if ("overflow_menu_pin_boost".equals(resource)) {
            return UiHooks.enabled(FamilyNames.HIDE_PIN_MENU_ITEMS, Settings.HIDE_PIN_MENU_PIN_BOOST);
        }
        return false;
    }

    /** GONE removes a child from its layout without deleting its model or click handler. */
    static void collapse(View view, boolean hide) {
        if (view == null) return;
        synchronized (hidden) {
            if (hide) {
                if (!hidden.containsKey(view) || view.getVisibility() != View.GONE) {
                    hidden.put(view, view.getVisibility());
                }
                if (view.getVisibility() != View.GONE) view.setVisibility(View.GONE);
            } else {
                Integer original = hidden.remove(view);
                if (original != null && view.getVisibility() == View.GONE) view.setVisibility(original);
            }
        }
    }

    static String resourceName(View view) {
        if (view.getId() == View.NO_ID) return "";
        try { return view.getResources().getResourceEntryName(view.getId()); }
        catch (android.content.res.Resources.NotFoundException ignored) { return ""; }
    }

    private interface Action { void apply(View view); }

    private static void visit(View view, Action action) {
        if (view == null) return;
        action.apply(view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) visit(group.getChildAt(index), action);
        }
    }
}
