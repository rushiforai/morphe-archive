package app.southstar21.extension.reddit.bar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import kotlin.jvm.functions.Function0;

/**
 * The tabs as Reddit last composed them: their order from the bar's list, the rest from each of its
 * buttons. Shortcuts that Morphe Patches add come the same way. No Android in here, for the tests.
 */
final class Tabs {
    /** A button of Reddit's bar. */
    static final class Tab {
        final String label;
        /** One of Reddit's tabs by its name in the code ("Home"), or null for a shortcut. */
        final String kind;
        final boolean selected;
        final String spoken;
        final Function0<?> click, hold;
        final Object icon;
        final boolean badged;

        Tab(String label, String kind, boolean selected, String spoken, Function0<?> click, Function0<?> hold,
                Object icon, boolean badged) {
            this.label = label;
            this.kind = kind;
            this.selected = selected;
            this.spoken = spoken;
            this.click = click;
            this.hold = hold;
            this.icon = icon;
            this.badged = badged;
        }

        /** Stays the same when the app's language changes, where it can. */
        String id() {
            return kind != null ? kind : "shortcut:" + label;
        }

        /** Whether the floating bar would look the same with {@code other}. The clicks are made anew all the time. */
        private boolean looksLike(Tab other) {
            return other != null && id().equals(other.id()) && label.equals(other.label) && selected == other.selected
                    && badged == other.badged && java.util.Objects.equals(spoken, other.spoken);
        }
    }

    /** What the kit's bar can show. */
    static final int FEWEST = 2, MOST = 6;

    private List<String> order = new ArrayList<>();
    private final Map<String, Tab> byLabel = new HashMap<>();
    private final Map<String, Integer> badges = new HashMap<>();
    private boolean changed;
    /** Asked before every frame, so worked out when the tabs change. */
    private boolean complete, fit;

    Tabs() {
    }

    /** For another bar of the same account: Reddit tells the badges only when they change. */
    Tabs(Tabs before) {
        badges.putAll(before.badges);
    }

    void order(List<String> labels) {
        if (labels.equals(order)) return;
        order = new ArrayList<>(labels);
        byLabel.keySet().retainAll(labels);
        fit = order.size() >= FEWEST && order.size() <= MOST && new HashSet<>(order).size() == order.size();
        complete = isComplete();
        changed = true;
    }

    void add(Tab tab) {
        Tab before = byLabel.put(tab.label, tab);
        if (before == null) complete = isComplete();
        if (!tab.looksLike(before)) changed = true;
    }

    /** {@code count}: a number, less than 0 for a dot, 0 for none. */
    void badge(String kind, int count) {
        Integer before = badges.put(kind, count);
        if (before == null || before != count) changed = true;
    }

    /** Whether something is different since the last time this was asked. */
    boolean takeChanged() {
        boolean was = changed;
        changed = false;
        return was;
    }

    /** In order, those whose button has been composed. */
    List<Tab> all() {
        List<Tab> all = new ArrayList<>();
        for (String label : order) {
            Tab tab = byLabel.get(label);
            if (tab != null) all.add(tab);
        }
        return all;
    }

    /** Whether every tab of the list has its button by now. */
    boolean complete() {
        return complete;
    }

    /** Whether the floating bar can show them: two to six, each with a name of its own. */
    boolean fit() {
        return fit;
    }

    private boolean isComplete() {
        return !order.isEmpty() && byLabel.keySet().containsAll(order);
    }

    int badgeOf(Tab tab) {
        if (!tab.badged) return 0;
        Integer known = tab.kind == null ? null : badges.get(tab.kind);
        // Reddit draws one, of a kind it never told us about.
        return known == null ? -1 : known;
    }

    Tab find(String id) {
        for (Tab tab : byLabel.values()) if (tab.id().equals(id)) return tab;
        return null;
    }
}
