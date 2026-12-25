package me.toidicakhia.extension.tdtu.m3e;

import java.util.ArrayList;

import static me.toidicakhia.extension.tdtu.m3e.TdtuM3eHost.TAB_TODAY;

/** Tabs are singletons. A shortcut borrows its destination tab without visiting its menu. */
final class TabHistory {
    private final ArrayList<Integer> menus = new ArrayList<>(4);
    private int shortcutOrigin = -1;

    void visit(int current, int next, boolean shortcut) {
        if (current == next) return;
        if (next == TAB_TODAY) {
            clear();
            return;
        }
        if (shortcutOrigin != -1) {
            menus.remove(Integer.valueOf(current));
            menus.add(shortcutOrigin);
        }
        shortcutOrigin = shortcut ? current : -1;
        if (!shortcut) {
            menus.remove(Integer.valueOf(next));
            menus.add(current);
        }
    }

    boolean fromShortcut() {
        return shortcutOrigin != -1;
    }

    boolean canPop() {
        return fromShortcut() || !menus.isEmpty();
    }

    int pop() {
        if (!fromShortcut()) return menus.remove(menus.size() - 1);
        int origin = shortcutOrigin;
        shortcutOrigin = -1;
        return origin;
    }

    void clear() {
        menus.clear();
        shortcutOrigin = -1;
    }
}
