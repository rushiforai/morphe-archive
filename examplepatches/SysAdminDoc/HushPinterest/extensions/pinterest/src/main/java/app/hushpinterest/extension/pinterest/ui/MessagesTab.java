/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.ResourceType;
import app.hushpinterest.extension.shared.ResourceUtils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Messages tab: a tab of our own at the end of Pinterest's bottom bar that opens Pinterest's
 * conversation list, the screen it calls INBOX_MESSAGES_AND_CONTACTS. Pinterest's tabs have no
 * entry for messages, so this one isn't one of them: Pinterest's own code builds its view, with the
 * Inbox icon, but the bar never hears about it. That leaves Pinterest's tab order, Hide navigation
 * buttons and Opening tab as they were. Tapping it opens the screen the way the bar opens Create.
 * The dot follows the count of unread messages the bar already keeps for the Inbox. Off or paused,
 * the tab is taken off on the bar's next measure. Main thread only.
 */
public final class MessagesTab {
    private MessagesTab() {}

    static final String ADDED = "messages tab added", OPENED = "messages opened from the bar";
    /** Pinterest's own word for it, in every language it has, and its count of messages. */
    static final String TITLE = "messages", UNREAD = "messages_tooltip_count";
    /** The box around a tab's icon, in Pinterest's floating tab and in its flat one. */
    static final String[] ICON_BOXES = {"tab_item_container", "tab_icon_container"};
    static final Object DOT = new Object();
    private static final int DOT_COLOR = 0xFFE60023;
    private static final int DOT_DP = 8;
    private static final long NEXT_TAP_MS = 600;

    /** What the tab does through Pinterest's own code. */
    interface Host {
        @Nullable View newTab(View bar, int title);
        void showName(View tab);
        void open(View bar);
        int unread(View bar);
    }

    @Nullable static volatile Host hostForTests;

    /** The kind of tab ours was built to match. */
    private static final class Look {
        final Class<?> type;
        final boolean named;

        Look(View like) {
            type = like.getClass();
            named = TabLabels.showsName(like);
        }

        boolean matches(@Nullable Look other) {
            return other != null && type == other.type && named == other.named;
        }
    }

    private static final Map<View, Look> tabs = new WeakHashMap<>();
    /** The bars Pinterest's code gave no tab for, asked once each. */
    private static final Map<View, Boolean> refused = new WeakHashMap<>();
    /** The bar whose current touch began on our tab. */
    private static WeakReference<View> pressedBar = new WeakReference<>(null);
    private static long lastTap;

    /**
     * The bar is about to measure itself, with [shown] the tabs of Pinterest's it shows. Puts our
     * tab after the last one, keeps it like its neighbors, and takes it off again when the switch
     * is off. Returns the tab, or null when there is none.
     */
    @Nullable
    static View refresh(View bar, List<View> shown) {
        try {
            View like = UiHooks.enabled(FamilyNames.HIDE_NAVIGATION_BUTTONS, Settings.MESSAGES_TAB) ? neighbor(shown) : null;
            View tab = in(bar);
            if (tab == null && like == null) return null;
            Look look = like == null ? null : new Look(like);
            ViewGroup row = like == null ? null : (ViewGroup) like.getParent();
            if (tab != null && (look == null || tab.getParent() != row || !look.matches(tabs.get(tab)))) {
                tabs.remove(tab);
                ((ViewGroup) tab.getParent()).removeView(tab);
                tab = null;
            }
            if (look == null) return null;
            if (tab == null) {
                if (refused.containsKey(bar)) return null;
                refused.put(bar, Boolean.TRUE);
                tab = build(bar, look);
                if (tab == null) return null;
                match(like, tab);
                row.addView(tab);
                refused.remove(bar);
                HookStatus.counted(FamilyNames.HIDE_NAVIGATION_BUTTONS, ADDED);
            } else {
                match(like, tab);
            }
            showUnread(bar, tab);
            return tab;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_NAVIGATION_BUTTONS, "messages tab", failure);
            return null;
        }
    }

    /** Called as Pinterest puts new unread counts on the bar, whether or not it has an Inbox tab. */
    public static void countChanged(View bar) {
        try {
            View tab = live(bar);
            if (tab != null) showUnread(bar, tab);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_NAVIGATION_BUTTONS, "messages count", failure);
        }
    }

    /**
     * Called first with every touch on the bar. Pinterest's floating bar looks each one up among its
     * own tabs and hands what it doesn't know to the page underneath, so a touch that starts on our
     * tab has to go to the bar's views the plain Android way, up to its end. Off, every new touch is
     * Pinterest's.
     */
    public static boolean takesTouch(View bar, MotionEvent event) {
        try {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                View tab = live(bar);
                pressedBar = new WeakReference<>(tab != null && holds(bar, tab, event.getX(), event.getY()) ? bar : null);
            }
            boolean taken = bar != null && pressedBar.get() == bar;
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) pressedBar.clear();
            return taken;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_NAVIGATION_BUTTONS, "messages touch", failure);
            return false;
        }
    }

    /** The last tab that has a name to show. The search field Pinterest can put in the row has none. */
    @Nullable
    private static View neighbor(List<View> shown) {
        for (int index = shown.size() - 1; index >= 0; index--) {
            View tab = shown.get(index);
            if (tab.getParent() instanceof LinearLayout && TabLabels.hasName(tab)) return tab;
        }
        return null;
    }

    @Nullable
    private static View build(View bar, Look look) {
        Context context = bar.getContext();
        int title = ResourceUtils.getIdentifier(context, ResourceType.STRING, TITLE);
        View tab = title == 0 ? null : make(bar, title);
        if (tab == null) return null;
        if (look.named) name(tab);
        tab.setOnClickListener(pressed -> press(bar));
        tab.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View view, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(view, info);
                info.setClassName(Button.class.getName());
            }
        });
        for (String name : ICON_BOXES) {
            int id = ResourceUtils.getIdentifier(context, ResourceType.ID, name);
            View box = id == 0 ? null : tab.findViewById(id);
            if (!(box instanceof FrameLayout)) continue;
            ((FrameLayout) box).addView(dot(context));
            break;
        }
        tabs.put(tab, look);
        return tab;
    }

    private static View dot(Context context) {
        View dot = new View(context);
        dot.setTag(DOT);
        dot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(DOT_COLOR);
        dot.setBackground(circle);
        dot.setVisibility(View.GONE);
        int size = Math.round(DOT_DP * context.getResources().getDisplayMetrics().density);
        dot.setLayoutParams(new FrameLayout.LayoutParams(size, size, Gravity.TOP | Gravity.END));
        return dot;
    }

    /** Gives [tab] the place in the row and the box size Pinterest gave [like], where they differ. */
    private static void match(View like, View tab) {
        LinearLayout.LayoutParams theirs = (LinearLayout.LayoutParams) like.getLayoutParams();
        if (!same(theirs, tab.getLayoutParams())) tab.setLayoutParams(new LinearLayout.LayoutParams(theirs));
        if (tab.getMinimumWidth() != like.getMinimumWidth()) tab.setMinimumWidth(like.getMinimumWidth());
        TabLabels.sizeLike(like, tab);
    }

    private static boolean same(LinearLayout.LayoutParams theirs, @Nullable ViewGroup.LayoutParams params) {
        if (!(params instanceof LinearLayout.LayoutParams)) return false;
        LinearLayout.LayoutParams ours = (LinearLayout.LayoutParams) params;
        return ours.width == theirs.width && ours.height == theirs.height && ours.weight == theirs.weight
                && ours.gravity == theirs.gravity && ours.topMargin == theirs.topMargin
                && ours.bottomMargin == theirs.bottomMargin && ours.getMarginStart() == theirs.getMarginStart()
                && ours.getMarginEnd() == theirs.getMarginEnd();
    }

    private static void showUnread(View bar, View tab) {
        int unread = count(bar);
        View dot = tab.findViewWithTag(DOT);
        int visibility = unread > 0 ? View.VISIBLE : View.GONE;
        if (dot != null && dot.getVisibility() != visibility) dot.setVisibility(visibility);
        Context context = bar.getContext();
        Resources resources = bar.getResources();
        String spoken = resources.getString(ResourceUtils.getIdentifier(context, ResourceType.STRING, TITLE));
        int count = unread > 0 ? ResourceUtils.getIdentifier(context, ResourceType.PLURALS, UNREAD) : 0;
        if (count != 0) spoken += ", " + resources.getQuantityString(count, unread, unread);
        if (!spoken.contentEquals(tab.getContentDescription() == null ? "" : tab.getContentDescription())) {
            tab.setContentDescription(spoken);
        }
    }

    private static void press(View bar) {
        // The list takes a moment to come up, and a second tap on the way would open it twice.
        long now = SystemClock.elapsedRealtime();
        if (lastTap != 0 && now - lastTap < NEXT_TAP_MS) return;
        lastTap = now;
        try {
            openMessages(bar);
            HookStatus.counted(FamilyNames.HIDE_NAVIGATION_BUTTONS, OPENED);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_NAVIGATION_BUTTONS, "messages screen", failure);
        }
    }

    /**
     * Our tab on [bar] while the switch is on, or null. One still there from before the switch went
     * off gets the measure that takes it off.
     */
    @Nullable
    private static View live(View bar) {
        View tab = in(bar);
        if (tab == null || UiHooks.enabled(FamilyNames.HIDE_NAVIGATION_BUTTONS, Settings.MESSAGES_TAB)) return tab;
        bar.requestLayout();
        return null;
    }

    /** Our tab on [bar], or null. */
    @Nullable
    private static View in(View bar) {
        if (bar == null || tabs.isEmpty()) return null;
        for (View tab : tabs.keySet()) {
            for (ViewParent parent = tab.getParent(); parent != null; parent = parent.getParent()) {
                if (parent == bar) return tab;
            }
        }
        return null;
    }

    private static boolean holds(View bar, View tab, float x, float y) {
        if (!tab.isShown() || !(bar instanceof ViewGroup)) return false;
        Rect place = new Rect(0, 0, tab.getWidth(), tab.getHeight());
        ((ViewGroup) bar).offsetDescendantRectToMyCoords(tab, place);
        return place.contains((int) x, (int) y);
    }

    static void forgetForTests() {
        tabs.clear();
        refused.clear();
        pressedBar.clear();
        lastTap = 0;
        hostForTests = null;
    }

    @Nullable
    private static View make(View bar, int title) {
        Host host = hostForTests;
        return host != null ? host.newTab(bar, title) : newTab(bar, title);
    }

    private static void name(View tab) {
        Host host = hostForTests;
        if (host != null) host.showName(tab);
        else showName(tab);
    }

    private static void openMessages(View bar) {
        Host host = hostForTests;
        if (host != null) host.open(bar);
        else open(bar);
    }

    private static int count(View bar) {
        Host host = hostForTests;
        return host != null ? host.unread(bar) : unread(bar);
    }

    /** Rewritten to have the bar build a tab from its own Inbox model, with [title] as the name. */
    @Nullable private static View newTab(View bar, int title) { return null; }

    /** Rewritten to have one of Pinterest's tabs show its name, the way the bar does. */
    private static void showName(View tab) {}

    /** Rewritten to open Pinterest's conversation list, the way the bar opens Create. */
    private static void open(View bar) {}

    /** Rewritten to read the unread messages in the count the bar keeps for its Inbox tab. */
    private static int unread(View bar) { return 0; }
}
