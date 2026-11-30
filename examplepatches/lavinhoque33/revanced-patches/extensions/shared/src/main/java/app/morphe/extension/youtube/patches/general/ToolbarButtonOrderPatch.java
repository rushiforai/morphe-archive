/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-29.
 */

package app.morphe.extension.youtube.patches.general;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Puts the toolbar buttons in the order the user chose.
 * <p>
 * Every button of the toolbar, whether YouTube made it (Create, Notifications, Search, the Cast button)
 * or RVX added it (Ghost mode, the Settings shortcut, Downloads), ends up as a child of the toolbar's
 * {@code ActionMenuView}, which lays its children out in child order. This is the one place the order is applied:
 * a final pass over those children, before the toolbar is measured. Buttons are known by a stable
 * {@link ToolbarButton} id that they register when they are created.
 * <p>
 * The pass runs for every measure of the menu view, so it also covers what rebuilds the menu without making
 * the buttons again (a rotation, a tab change, the search box opening and closing): the menu puts the children
 * back in its own order, asks for a new layout, and the pass arranges them again before anything is drawn.
 * Nothing runs while the saved order is empty and no order was applied, which is the default.
 * <p>
 * The pass remembers the order the menu built. A changed saved order always starts from that order, and an
 * emptied saved order (Reset) puts it back, so the toolbar follows the setting without waiting for a rebuild.
 */
@SuppressWarnings("unused")
public final class ToolbarButtonOrderPatch {

    /** The saved order together with the setting value it was read from, so it is parsed only when it changes. */
    private static final class SavedOrder {
        final String serialized;
        final List<String> ids;

        SavedOrder(String serialized) {
            this.serialized = serialized;
            this.ids = ToolbarButtonOrder.parse(serialized);
        }
    }

    /** What the pass did to one menu. The children are held weakly, so a menu is never kept alive from here. */
    private static final class MenuState {
        /** The children in the order the menu built them, or null if the pass did not move anything. */
        @Nullable
        private List<WeakReference<View>> built;

        /** The children in the order the pass left them. */
        @Nullable
        private List<WeakReference<View>> applied;

        boolean hasArrangement() {
            return built != null;
        }

        /**
         * @param children The children of the menu now.
         * @return The children in the order the menu built them.
         */
        List<View> getBuiltOrder(List<View> children) {
            // When the children are not what the pass left, the menu was rebuilt, and they are in its order.
            if (built == null || !isSameViews(applied, children)) return children;

            Map<View, Integer> rankOf = new HashMap<>();
            for (WeakReference<View> reference : built) {
                View view = reference.get();
                if (view != null) rankOf.put(view, rankOf.size());
            }
            return ToolbarButtonOrder.arrangeByRank(children, rankOf::get);
        }

        void remember(List<View> builtOrder, List<View> appliedOrder) {
            if (builtOrder.equals(appliedOrder)) {
                built = null;
                applied = null;
            } else {
                built = toWeakReferences(builtOrder);
                applied = toWeakReferences(appliedOrder);
            }
        }
    }

    private static volatile SavedOrder savedOrder = new SavedOrder("");

    /** Buttons by a view inside them, or the view of the button itself. Guarded by itself. */
    private static final Map<View, ToolbarButton> buttons = new WeakHashMap<>();

    /** The menu views that were measured, so a changed setting can lay them out again. Guarded by itself. */
    private static final Map<ViewGroup, MenuState> menus = new WeakHashMap<>();

    private ToolbarButtonOrderPatch() {
    }

    /**
     * Injection point. Called when YouTube creates a toolbar button, before it is added to the toolbar.
     *
     * @param iconName   The name of the icon enum of the button.
     * @param buttonView A view in the layout of the button.
     */
    public static void onToolbarButton(String iconName, View buttonView) {
        register(buttonView, ToolbarButton.fromIconName(iconName));
    }

    /**
     * Makes the button known to the order. The view may be the child of the toolbar or any view inside it.
     * A null button forgets the view, for a view that YouTube makes into a button this order does not manage.
     */
    public static void register(@Nullable View view, @Nullable ToolbarButton button) {
        if (view == null) return;

        synchronized (buttons) {
            if (button == null) {
                buttons.remove(view);
            } else {
                buttons.put(view, button);
            }
        }
    }

    /**
     * Injection point. Called at the start of every measure of the toolbar's {@code ActionMenuView}.
     *
     * @param menu The view that holds the buttons.
     */
    public static void orderToolbarButtons(ViewGroup menu) {
        try {
            MenuState state = getMenuState(menu);
            List<String> order = getSavedOrder();
            if (order.isEmpty() && !state.hasArrangement()) return;

            List<View> children = getChildren(menu);
            List<View> built = state.getBuiltOrder(children);
            List<View> target = order.isEmpty() ? built : arrangeByOrder(menu, built, order);

            state.remember(built, target);
            if (target.equals(children)) return;

            applyChildOrder(menu, target);
            Logger.printDebug(() -> "Toolbar buttons " + describe(menu, children)
                    + (order.isEmpty() ? " restored to " : " arranged as ") + describe(menu, target));
        } catch (Exception ex) {
            Logger.printException(() -> "orderToolbarButtons failure", ex);
        }
    }

    private static List<View> arrangeByOrder(ViewGroup menu, List<View> children, List<String> order) {
        Map<View, ToolbarButton> buttonByChild = getButtonsByChild(menu);
        return ToolbarButtonOrder.arrange(children, child -> {
            ToolbarButton button = buttonByChild.get(child);
            return button == null ? null : button.getId();
        }, order);
    }

    /**
     * Lays the toolbars out again so a changed order shows without waiting for YouTube to rebuild the buttons.
     */
    public static void refreshToolbars() {
        Utils.runOnMainThread(() -> {
            List<ViewGroup> measured;
            synchronized (menus) {
                measured = new ArrayList<>(menus.keySet());
            }
            for (ViewGroup menu : measured) {
                menu.requestLayout();
            }
        });
    }

    private static MenuState getMenuState(ViewGroup menu) {
        synchronized (menus) {
            MenuState state = menus.get(menu);
            if (state == null) {
                state = new MenuState();
                menus.put(menu, state);
            }
            return state;
        }
    }

    private static List<String> getSavedOrder() {
        String serialized = Settings.TOOLBAR_BUTTON_ORDER.get();
        SavedOrder current = savedOrder;
        if (!current.serialized.equals(serialized)) {
            current = new SavedOrder(serialized);
            savedOrder = current;
        }
        return current.ids;
    }

    private static List<View> getChildren(ViewGroup menu) {
        int count = menu.getChildCount();
        List<View> children = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            children.add(menu.getChildAt(i));
        }
        return children;
    }

    /**
     * The known buttons of the menu by the child of the menu they are in.
     */
    private static Map<View, ToolbarButton> getButtonsByChild(ViewGroup menu) {
        Map<View, ToolbarButton> buttonByChild = new HashMap<>();
        synchronized (buttons) {
            for (Map.Entry<View, ToolbarButton> entry : buttons.entrySet()) {
                View child = getChildOfMenu(menu, entry.getKey());
                if (child != null) {
                    buttonByChild.putIfAbsent(child, entry.getValue());
                }
            }
        }
        return buttonByChild;
    }

    @Nullable
    private static View getChildOfMenu(ViewGroup menu, View view) {
        View current = view;
        while (current != null) {
            ViewParent parent = current.getParent();
            if (parent == menu) return current;

            current = parent instanceof View parentView ? parentView : null;
        }
        return null;
    }

    /**
     * Moves only the children that are not where they should be. A child is removed and added again, which is
     * also how the menu itself moves its buttons.
     */
    private static void applyChildOrder(ViewGroup menu, List<View> target) {
        for (int index = 0; index < target.size(); index++) {
            View child = target.get(index);
            if (menu.getChildAt(index) == child) continue;

            menu.removeView(child);
            menu.addView(child, index);
        }
    }

    private static List<WeakReference<View>> toWeakReferences(List<View> views) {
        List<WeakReference<View>> references = new ArrayList<>(views.size());
        for (View view : views) {
            references.add(new WeakReference<>(view));
        }
        return references;
    }

    private static boolean isSameViews(@Nullable List<WeakReference<View>> references, List<View> views) {
        if (references == null || references.size() != views.size()) return false;

        for (int i = 0; i < views.size(); i++) {
            if (references.get(i).get() != views.get(i)) return false;
        }
        return true;
    }

    private static String describe(ViewGroup menu, List<View> children) {
        Map<View, ToolbarButton> buttonByChild = getButtonsByChild(menu);
        StringBuilder description = new StringBuilder("[");
        for (View child : children) {
            if (description.length() > 1) description.append(", ");

            ToolbarButton button = buttonByChild.get(child);
            description.append(button != null ? button.getId() : child.getClass().getSimpleName());
        }
        return description.append(']').toString();
    }
}
