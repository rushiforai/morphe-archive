package app.morphe.extension.syncforreddit.ui.nav;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.Nullable;

import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.navigation.NavigationBarView;
import com.laurencedawson.reddit_sync.ui.fragment_dialogs.bottom.ActionsBottomSheetFragment;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * Drawing the bottom bar and the side bar as {@link NavButtons} says: which buttons, and in
 * what order.
 *
 * <p>Material caps the bottom bar at five items and the side bar at seven, and the count it
 * checks is {@code menu.size()}, which counts the items a bar is not drawing as well as the ones
 * it is. The bottom bar declares four and the side bar five, so one item of ours is added to
 * each, and a second to the side bar, and that is all the room there is. Every button is one of
 * those items: a destination of Sync's is drawn on its own item, so Sync's own dispatch, its
 * checked mark, and its unread badge all find it by its id as they always have, and an action
 * is drawn on whichever item is left over, under the action's own name and icon.
 *
 * <p>The order is the menu's own. Material draws a bar's items in the order its menu holds them,
 * so where the order asked for is not the order held, the items are taken out and put back in
 * it, each as it was, and the one that was checked is checked again.
 *
 * <p>Where the app takes one of its own off — Inbox while nobody is signed in — that still
 * decides: the button is left off rather than put back over the app.
 *
 * <p>The unread badge follows the inbox. Sync draws it on the inbox item by id, from a method
 * this stands in for entirely, so wherever the inbox is — its own tab, or the inbox action on
 * another button — that is where the count is drawn, and no other button is left wearing it.
 */
public final class BottomNavigationItems {
    /** Each of the app's own items, as the name of its id beside the button it is. */
    private static final String[][] OURS = {
            {"menu_posts", NavButtons.POSTS},
            {"menu_actions", NavButtons.ACTIONS},
            {"menu_explore", NavButtons.EXPLORE},
            {"menu_messages", NavButtons.INBOX},
            // Only the side bar has it, so on the bottom bar it is simply never found.
            {"menu_settings", NavButtons.SETTINGS},
    };

    /**
     * What the items of ours are marked with. Ours to choose, since nothing looks them up in the
     * app's resources, and well clear of the ids the app's own are given. The second is only
     * ever on the side bar, which has room for it.
     */
    private static final int EXTRA_ID = 0x7E0000A1;
    private static final int EXTRA_TWO_ID = 0x7E0000A2;

    /** What every one of the settings begins with, which is what is listened for. */
    private static final String PREFIX = "sync_up_nav_";

    /**
     * Sync's own number for the inbox among its actions, which is the one the unread count
     * follows onto a button that has been given it.
     */
    private static final int INBOX_ACTION = 21;

    /**
     * Sync's badge, as Sync builds it, so that a count drawn on a button it has moved to looks
     * like the one that moved rather than like Material's default.
     */
    private static final int BADGE_CHARACTERS = 3;
    private static final int BADGE_ACROSS_DP = 4;
    private static final int BADGE_DOWN_DP = 3;
    private static final int BADGE_GROUND = -42495;
    private static final int BADGE_TEXT = -1;

    /** The ids the names above stand for, looked up once. Zero where there is no such id. */
    @Nullable
    private static int[] ids;

    /** What is remembered about one bar. Only ever read and written on the drawing thread. */
    private static final class Its {
        /** The ids of the items the app had showing, before anything of ours touched them. */
        int[] shown = new int[0];

        /** What each of the app's own buttons was called and drawn with, to be given back. */
        final CharSequence[] titles = new CharSequence[OURS.length];
        final Drawable[] icons = new Drawable[OURS.length];

        /** Whether the items of ours have been put on this bar, which is done once. */
        boolean carriesOurs;

        /** What each item drawn holds: a destination's name, or an action's number. */
        final Map<Integer, String> holds = new java.util.HashMap<>();
    }

    /**
     * Every bar on the screen, against what is remembered about it. Weakly, so that a bar
     * belonging to a screen that has gone takes its note with it.
     */
    private static final Map<NavigationBarView, Its> bars = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** Which settings the reader is being listened to through, so as not to listen twice. */
    @Nullable
    private static SharedPreferences listeningTo;

    private BottomNavigationItems() {}

    /**
     * Called as a bar finishes dressing itself, which is once as it is built and again every
     * time the theme or the settings change.
     */
    public static void attach(View view) {
        try {
            NavigationBarView bar = barOf(view);
            if (bar == null) {
                return;
            }
            Menu menu = bar.g();
            if (menu != null) {
                addOurItems(bar, menu);
                apply(bar, menu);
            }
            watchTheMark(bar);
        } catch (Exception ex) {
            Logger.printInfo(() -> "nav: could not draw the bar: " + ex);
        }
    }

    /**
     * Whether Material has this button drawn as the chosen one where it is not where the reader
     * is. A button given an action of ours stands in a place Material checks as a destination:
     * the Posts button given the inbox action is checked while the feed is on the screen, and
     * was drawn as a chosen Inbox. Such a button is never drawn chosen, except the inbox action
     * while the inbox is what is on the screen.
     */
    public static boolean markedWrongly(View item) {
        try {
            if (item == null || !item.isSelected()) {
                return false;
            }
            int action = actionOn(barAbove(item), item.getId());
            if (action < 0) {
                return false;
            }
            return action != INBOX_ACTION || !inboxShowing(item);
        } catch (Throwable ex) {
            return false;
        }
    }

    /** @return The bar a view inside one belongs to, or null. */
    @Nullable
    private static NavigationBarView barAbove(View view) {
        android.view.ViewParent at = view.getParent();
        while (at != null) {
            if (at instanceof NavigationBarView) return (NavigationBarView) at;
            at = at.getParent();
        }
        return null;
    }

    /** @return The action this item of this bar carries out, or -1 where it carries out none. */
    private static int actionOn(@Nullable NavigationBarView bar, int id) {
        Its its = bar == null ? null : bars.get(bar);
        String held = its == null ? null : its.holds.get(id);
        return held == null ? -1 : NavButtons.actionOf(held);
    }

    /** @return Whether the inbox is what the window this view is in is showing. */
    private static boolean inboxShowing(View view) {
        int id = ResourceUtils.getIdentifier(ResourceType.ID, "fragment_messages_str");
        if (id == 0) {
            return false;
        }
        View inbox = view.getRootView().findViewById(id);
        return inbox != null && inbox.isShown();
    }

    /** Each pill drawing hidden, with the alpha it had. Its values hold nothing of the key. */
    private static final Map<Drawable, Integer> hiddenPills = new WeakHashMap<>();

    /** @return Whether this pill drawing is hidden as marking a button wrongly. */
    public static boolean pillHidden(@Nullable Drawable drawn) {
        return drawn != null && hiddenPills.containsKey(drawn);
    }

    /** Bars already watched for a chosen mark in the wrong place. */
    private static final java.util.Set<View> marking =
            java.util.Collections.newSetFromMap(new app.morphe.extension.syncforreddit.ui.ScreenMap<View, Boolean>());

    /** Material's pill on every button, kept away from a button {@link #markedWrongly} names. */
    private static void watchTheMark(NavigationBarView bar) {
        if (!marking.add(bar)) {
            return;
        }
        int pill = ResourceUtils.getIdentifier(ResourceType.ID, "navigation_bar_item_active_indicator_view");
        bar.getViewTreeObserver().addOnPreDrawListener(() -> {
            try {
                markItems(bar, pill, 3);
            } catch (Throwable ignored) {
            }
            return true;
        });
    }

    private static void markItems(View view, int pill, int depth) {
        if (!(view instanceof android.view.ViewGroup) || depth < 0) {
            return;
        }
        android.view.ViewGroup group = (android.view.ViewGroup) view;
        for (int at = 0; at < group.getChildCount(); at++) {
            View child = group.getChildAt(at);
            String type = child.getClass().getName();
            if (type.endsWith("ItemView")) {
                View indicator = pill == 0 ? null : child.findViewById(pill);
                Drawable drawn = indicator == null ? null : indicator.getBackground();
                if (drawn != null) {
                    // Through the drawing's own alpha, which nothing else here sets: the styles
                    // fade and hide the pill's view through its alpha and visibility for reasons
                    // of their own. Each button has a drawing of its own.
                    Integer had = hiddenPills.get(drawn);
                    if (markedWrongly(child)) {
                        if (had == null) {
                            hiddenPills.put(drawn, drawn.getAlpha());
                            drawn.setAlpha(0);
                            indicator.invalidate();
                        }
                    } else if (had != null) {
                        hiddenPills.remove(drawn);
                        drawn.setAlpha(had);
                        indicator.invalidate();
                    }
                }
            } else {
                markItems(child, pill, depth - 1);
            }
        }
    }

    /**
     * Stands in for the method Sync draws its unread badge from, on both bars, so that the count
     * is drawn wherever the inbox has been put rather than only on the item it started on.
     *
     * <p>The whole of Sync's own is replaced rather than added to because several things call
     * it — the bar being dressed, a message arriving, the bar being attached — and a correction
     * appended to one of those paths would be undone by the next. What it does is reproduced
     * exactly, down to the colours and the offsets, for the case this is mostly in: the inbox
     * left where Sync put it.
     */
    public static void badges(View view) {
        try {
            NavigationBarView bar = barOf(view);
            if (bar == null) {
                return;
            }
            Its its = bars.get(bar);
            int wears = whereTheInboxIs(its);
            int count = z7.a.a();
            for (int at = 0; at < OURS.length; at++) {
                int id = idOf(at);
                if (id != 0 && id != wears) {
                    bar.o(id);
                }
            }
            if (wears != EXTRA_ID) {
                bar.o(EXTRA_ID);
            }
            if (wears != EXTRA_TWO_ID) {
                bar.o(EXTRA_TWO_ID);
            }
            if (wears == 0) {
                Logger.printDebug(() -> "nav: the inbox is not on the bar, so neither is its count");
                return;
            }
            if (count <= 0) {
                bar.o(wears);
                return;
            }
            BadgeDrawable badge = bar.k(wears);
            badge.L(true);
            badge.E(BADGE_CHARACTERS);
            badge.I(t7.f0.c(BADGE_ACROSS_DP));
            badge.B(t7.f0.c(BADGE_DOWN_DP));
            badge.F(count);
            badge.z(BADGE_GROUND);
            badge.A(BADGE_TEXT);
            final int on = wears;
            Logger.printDebug(() -> "nav: " + count + " unread, drawn on " + Integer.toHexString(on));
        } catch (Exception ex) {
            Logger.printInfo(() -> "nav: could not draw the unread count: " + ex);
        }
    }

    /**
     * Whether this tap was for a button of ours, and if it was, carries out what the button was
     * given. Called before Sync's own dispatch, which goes on to answer every id but ours.
     *
     * @return Whether the tap has been dealt with. Answering {@code true} is what also keeps
     *         Material from drawing the button as the one selected, since a button that carries
     *         out an action is not somewhere the app has gone.
     */
    public static boolean claimed(Context context, MenuItem item) {
        try {
            if (item == null) {
                return false;
            }
            int action = -1;
            for (NavigationBarView bar : new ArrayList<>(bars.keySet())) {
                Menu menu = bar == null ? null : bar.g();
                if (menu != null && menu.findItem(item.getItemId()) == item) {
                    action = actionOn(bar, item.getItemId());
                    break;
                }
            }
            if (action < 0) {
                return false;
            }
            carryOut(context, action);
            return true;
        } catch (Exception ex) {
            Logger.printInfo(() -> "nav: could not answer the tap: " + ex);
            return false;
        }
    }

    /** Carries out one of Sync's own actions, the way Sync's own actions sheet carries it out. */
    private static void carryOut(Context context, int action) {
        try {
            String about = t7.j.b(context);
            Logger.printDebug(() -> "nav: carrying out action " + action + " for r/" + about);
            ActionsBottomSheetFragment.w4(t7.j.a(context), t7.j.g(context), about, action, null);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "nav: action " + action + " failed: " + ex);
        }
    }

    /**
     * The bar this view is, having made a note of it as the app left it if it has not been seen
     * before.
     *
     * @return Null where the view is not a navigation bar at all.
     */
    @Nullable
    private static NavigationBarView barOf(View view) {
        if (!(view instanceof NavigationBarView)) {
            Logger.printInfo(() -> "nav: " + view + " is not a navigation bar");
            return null;
        }
        NavigationBarView bar = (NavigationBarView) view;
        Menu menu = bar.g();
        if (menu == null) {
            return bar;
        }
        if (!bars.containsKey(bar)) {
            // Taken before anything of ours has touched the bar, and kept, since afterwards
            // there is no telling what the app wanted from what a setting has done.
            Its its = new Its();
            its.shown = asTheAppLeftIt(menu);
            for (int at = 0; at < OURS.length; at++) {
                int id = idOf(at);
                MenuItem item = id == 0 ? null : menu.findItem(id);
                if (item != null) {
                    its.titles[at] = item.getTitle();
                    its.icons[at] = item.getIcon();
                }
            }
            bars.put(bar, its);
            listen();
        }
        return bar;
    }

    /** @return The ids of the items the app had showing, in the order the bar holds them. */
    private static int[] asTheAppLeftIt(Menu menu) {
        List<Integer> showing = new ArrayList<>();
        for (int at = 0; at < menu.size(); at++) {
            MenuItem item = menu.getItem(at);
            if (item != null && item.isVisible()) {
                showing.add(item.getItemId());
            }
        }
        int[] found = new int[showing.size()];
        for (int at = 0; at < found.length; at++) {
            found[at] = showing.get(at);
        }
        Logger.printDebug(() -> "nav: the app is showing " + found.length + " items");
        return found;
    }

    /**
     * Puts the added button on the bar, once, so far as Material has room for it.
     *
     * <p>Added whether or not anything has been chosen for it, and hidden while nothing has: the
     * room is taken at a moment that can be reasoned about rather than the first time a reader
     * chooses something, and nothing else in the app ever adds an item.
     */
    private static void addOurItems(NavigationBarView bar, Menu menu) {
        Its its = bars.get(bar);
        if (its == null || its.carriesOurs) {
            return;
        }
        // Marked as carried however this goes: a bar that has no room will have no room the next
        // time it is dressed either, and asking again every time would mean a refused addition on
        // every frame.
        its.carriesOurs = true;
        add(bar, menu, EXTRA_ID, "the added button");
        if (onTheSideBar(bar)) {
            add(bar, menu, EXTRA_TWO_ID, "the second added button");
        }
    }

    /** Puts one item of ours on the bar, hidden, if there is room for it. */
    private static void add(NavigationBarView bar, Menu menu, int id, String what) {
        try {
            if (menu.findItem(id) != null) {
                return;
            }
            int room = bar.f();
            if (menu.size() >= room) {
                Logger.printInfo(() -> "nav: no room for " + what + ", with Material counting "
                        + menu.size() + " of the " + room + " it allows");
                return;
            }
            MenuItem added = menu.add(0, id, menu.size(), "");
            added.setCheckable(false);
            added.setVisible(false);
            Logger.printDebug(() -> "nav: room for " + what);
        } catch (Exception ex) {
            // Material answers an item too many by throwing, which is the one case worth carrying
            // on from: the bar is simply the bar without it.
            Logger.printInfo(() -> "nav: could not add " + what + ": " + ex);
        }
    }

    /** @return Whether this is the side bar rather than the bottom bar. */
    private static boolean onTheSideBar(NavigationBarView bar) {
        return bar.getClass().getName().contains("Rail");
    }

    /** Draws the bar as the settings ask, within what the app itself was showing. */
    private static void apply(NavigationBarView bar, Menu menu) {
        Its its = bars.get(bar);
        if (its == null) {
            return;
        }
        boolean side = onTheSideBar(bar);
        List<String> asked = side ? NavButtons.rail() : NavButtons.bar();

        // The items there are to draw on: the app's own, then ours.
        List<Integer> spare = new ArrayList<>();
        for (int at = 0; at < OURS.length; at++) {
            int id = idOf(at);
            if (id != 0 && menu.findItem(id) != null) spare.add(id);
        }
        for (int id : new int[] {EXTRA_ID, EXTRA_TWO_ID}) {
            if (menu.findItem(id) != null) spare.add(id);
        }
        int room = spare.size();

        // What can be drawn here, in order, as far as there is room.
        List<String> drawn = new ArrayList<>();
        for (String button : asked) {
            if (drawn.size() >= room) break;
            if (NavButtons.destination(button)) {
                int id = idFor(button);
                if (id == 0 || menu.findItem(id) == null) continue;
                // The app keeps the last word on whether its own tabs appear, Actions apart,
                // whose switch the list now answers.
                if (!NavButtons.ACTIONS.equals(button) && !holds(its.shown, id)) continue;
            }
            drawn.add(button);
        }
        // Something has to be left to tap. Where nothing could be drawn, the first of the app's
        // own that it was showing stays as it was.
        if (drawn.isEmpty()) {
            for (int at = 0; at < OURS.length; at++) {
                int id = idOf(at);
                if (id != 0 && holds(its.shown, id)) {
                    drawn.add(OURS[at][1]);
                    break;
                }
            }
        }

        // Each destination on its own item, so that Sync finds it by its id; each action on
        // whichever item is left.
        Map<Integer, String> holding = new java.util.HashMap<>();
        for (String button : drawn) {
            if (NavButtons.destination(button)) {
                int id = idFor(button);
                holding.put(id, button);
                spare.remove(Integer.valueOf(id));
            }
        }
        List<Integer> order = new ArrayList<>();
        for (String button : drawn) {
            int id;
            if (NavButtons.destination(button)) {
                id = idFor(button);
            } else {
                if (spare.isEmpty()) continue;
                id = spare.remove(0);
                holding.put(id, button);
            }
            order.add(id);
        }
        // The rest after them, hidden.
        for (int at = 0; at < menu.size(); at++) {
            int id = menu.getItem(at).getItemId();
            if (!order.contains(id)) order.add(id);
        }
        its.holds.clear();
        its.holds.putAll(holding);

        inOrder(menu, order);

        for (int at = 0; at < menu.size(); at++) {
            MenuItem item = menu.getItem(at);
            String held = holding.get(item.getItemId());
            int own = placeOf(item.getItemId());
            dress(item, held, own < 0 ? null : its.titles[own], own < 0 ? null : its.icons[own]);
        }

        final String which = bar.getClass().getSimpleName();
        Logger.printDebug(() -> "nav: " + which + " showing " + showing(menu));

        // After the items, so that a badge is put on a button that is already the shape it is
        // going to be. Material rebuilds the item views as the menu changes and hangs the badges
        // back on by id, but asking in this order means not having to rely on that.
        badges(bar);
    }

    /**
     * Puts the menu's items in this order, where they are not in it already.
     *
     * <p>A menu has no way to move an item, so every item is taken out and put back in order,
     * each as it was. Material rebuilds the bar's buttons as the menu changes and checks the
     * one at the place it last had checked, so the item that was checked is checked again
     * afterwards, which is what moves Material's mark with it.
     */
    private static void inOrder(Menu menu, List<Integer> order) {
        boolean already = menu.size() == order.size();
        for (int at = 0; already && at < order.size(); at++) {
            already = menu.getItem(at).getItemId() == order.get(at);
        }
        if (already) return;

        List<MenuItem> was = new ArrayList<>();
        int checked = 0;
        for (int at = 0; at < menu.size(); at++) {
            MenuItem item = menu.getItem(at);
            was.add(item);
            if (item.isChecked()) checked = item.getItemId();
        }
        int[] groups = new int[was.size()];
        CharSequence[] titles = new CharSequence[was.size()];
        Drawable[] icons = new Drawable[was.size()];
        boolean[] checkable = new boolean[was.size()];
        boolean[] visible = new boolean[was.size()];
        boolean[] enabled = new boolean[was.size()];
        for (int at = 0; at < was.size(); at++) {
            MenuItem item = was.get(at);
            groups[at] = item.getGroupId();
            titles[at] = item.getTitle();
            icons[at] = item.getIcon();
            checkable[at] = item.isCheckable();
            visible[at] = item.isVisible();
            enabled[at] = item.isEnabled();
        }

        menu.clear();
        for (int id : order) {
            int at = -1;
            for (int index = 0; index < was.size(); index++) {
                if (was.get(index).getItemId() == id) {
                    at = index;
                    break;
                }
            }
            if (at < 0) continue;
            MenuItem item = menu.add(groups[at], id, Menu.NONE, titles[at]);
            item.setIcon(icons[at]);
            item.setCheckable(checkable[at]);
            item.setEnabled(enabled[at]);
            item.setVisible(visible[at]);
        }
        if (checked != 0) {
            MenuItem item = menu.findItem(checked);
            if (item != null) item.setChecked(true);
        }
        Logger.printDebug(() -> "nav: put the items in order: " + showing(menu));
    }

    /**
     * Draws one item as it has been asked for: taken off where it holds nothing, drawn as the
     * app had it where it holds its own destination, or carrying out one of Sync's actions under
     * that action's own name and icon.
     *
     * @param title What the app called it, where it is the app's own item.
     * @param icon  What the app drew it with, the same.
     */
    private static void dress(MenuItem item, @Nullable String held, @Nullable CharSequence title,
                              @Nullable Drawable icon) {
        if (held == null) {
            if (item.isVisible()) {
                item.setVisible(false);
            }
            return;
        }
        if (NavButtons.destination(held)) {
            if (title != null) {
                item.setTitle(title);
            }
            if (icon != null) {
                item.setIcon(icon);
            }
            if (!item.isVisible()) {
                item.setVisible(true);
            }
            return;
        }
        int action = NavButtons.actionOf(held);
        // One of Sync's own actions, named and drawn as its own sheet names and draws it. The
        // name carries a line break where the sheet shows it on two lines, which a button under
        // an icon has no room for.
        try {
            String called = t7.b.h(action);
            item.setTitle(called == null ? "" : called.replace('\n', ' '));
            item.setIcon(t7.b.d(action));
            if (!item.isVisible()) {
                item.setVisible(true);
            }
        } catch (Exception ex) {
            // Sync answers a number it does not know by throwing. Nothing offers one, so this
            // is a setting written by hand: the button goes off rather than the bar coming down.
            Logger.printInfo(() -> "nav: no action numbered " + action + ": " + ex);
            item.setVisible(false);
        }
    }

    /**
     * Which item the unread count belongs on: the inbox's own, where it is drawn, and otherwise
     * an item carrying the inbox action.
     *
     * @return The id of the item holding the inbox, or zero where the inbox is not on the bar.
     */
    private static int whereTheInboxIs(@Nullable Its its) {
        if (its == null) {
            return 0;
        }
        int inboxAction = 0;
        for (Map.Entry<Integer, String> held : its.holds.entrySet()) {
            if (NavButtons.INBOX.equals(held.getValue())) {
                return held.getKey();
            }
            if (NavButtons.actionOf(held.getValue()) == INBOX_ACTION) {
                inboxAction = held.getKey();
            }
        }
        return inboxAction;
    }

    /** @return What the bar is left drawing, named as each button is named. */
    private static String showing(Menu menu) {
        StringBuilder said = new StringBuilder("[");
        for (int at = 0; at < menu.size(); at++) {
            MenuItem item = menu.getItem(at);
            if (item == null || !item.isVisible()) {
                continue;
            }
            if (said.length() > 1) {
                said.append(", ");
            }
            said.append(item.getTitle());
        }
        return said.append(']').toString();
    }

    /** @return The id of the app's own item for this destination, or zero. */
    private static int idFor(String destination) {
        for (int at = 0; at < OURS.length; at++) {
            if (OURS[at][1].equals(destination)) return idOf(at);
        }
        return 0;
    }

    /** @return Where this id is in the list above, or -1 where it is not the app's own. */
    private static int placeOf(int id) {
        for (int at = 0; at < OURS.length; at++) {
            if (id != 0 && idOf(at) == id) return at;
        }
        return -1;
    }

    /** @return The id of the item at this place in the list above, or zero where there is none. */
    private static int idOf(int at) {
        int[] found = ids;
        if (found == null) {
            found = new int[OURS.length];
            for (int index = 0; index < OURS.length; index++) {
                found[index] = ResourceUtils.getIdentifier(ResourceType.ID, OURS[index][0]);
                if (found[index] == 0) {
                    final String name = OURS[index][0];
                    Logger.printInfo(() -> "nav: the app has no " + name);
                }
            }
            ids = found;
        }
        return found[at];
    }

    private static boolean holds(int[] ids, int id) {
        for (int held : ids) {
            if (held == id) {
                return true;
            }
        }
        return false;
    }

    /**
     * Draws every bar again when one of the settings changes, so that a setting turned over has
     * taken effect by the time the reader is back on the feed. The screen behind the settings is
     * not rebuilt on the way back, so nothing else would ask.
     */
    private static void listen() {
        SharedPreferences store = SyncUpSettings.store();
        if (store == null || store == listeningTo) {
            return;
        }
        // Changing account changes which file the settings are in, so a listener on the old one
        // would never be told. The one left behind does no harm: what it calls reads whichever
        // file is now in use.
        listeningTo = store;
        SyncUpSettings.whenChanged(PREFIX, () -> Utils.runOnMainThread(BottomNavigationItems::again));
    }

    /** Draws every bar still on the screen again. */
    private static void again() {
        try {
            for (NavigationBarView bar : new ArrayList<>(bars.keySet())) {
                if (bar == null) {
                    continue;
                }
                Menu menu = bar.g();
                if (menu != null) {
                    apply(bar, menu);
                }
            }
        } catch (Exception ex) {
            Logger.printInfo(() -> "nav: could not draw the bar again: " + ex);
        }
    }
}
