package app.southstar21.extension.x.navbar;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/** One of X's tabs with what's on it now. Its name is X's own (HOME, EXPLORE, GROK...) and stays the same. */
final class XTab {
    /** How many tabs our bar can show. */
    static final int FEWEST = 2, MOST = 6;
    private static final List<String> USUAL = Arrays.asList("HOME", "EXPLORE", "GROK", "NOTIFICATIONS", "DM");

    /** X's tab itself, which its click and long press take. */
    final Object tab;
    final String id;
    /** The number on it, or 0. */
    final int badge;
    /** Something new without a number: a dot. */
    final boolean dot;

    XTab(Object tab, int badge, boolean unread) {
        this.tab = tab;
        this.id = tab instanceof Enum ? ((Enum<?>) tab).name() : String.valueOf(tab);
        this.badge = Math.max(0, badge);
        this.dot = this.badge == 0 && unread;
    }

    /** How X tells what's on a tab. */
    interface Data {
        int badge(Object data);

        boolean unread(Object data);
    }

    /** {@code order} with the badges out of {@code data}, which may miss a tab. */
    static List<XTab> list(List<?> order, Map<?, ?> data, Data reader) {
        List<XTab> tabs = new ArrayList<>(order.size());
        for (Object tab : order) {
            Object of = data == null ? null : data.get(tab);
            tabs.add(new XTab(tab, of == null ? 0 : reader.badge(of), of != null && reader.unread(of)));
        }
        return tabs;
    }

    /** The same tabs with what {@code data} has on them now. */
    static List<XTab> again(List<XTab> tabs, Map<?, ?> data, Data reader) {
        List<Object> order = new ArrayList<>(tabs.size());
        for (XTab tab : tabs) order.add(tab.tab);
        return list(order, data, reader);
    }

    /** Those of X's tabs it shows by default. */
    static List<XTab> usual(List<?> all) {
        List<XTab> tabs = new ArrayList<>();
        if (all != null) {
            for (Object one : all) {
                XTab tab = new XTab(one, 0, false);
                if (USUAL.contains(tab.id)) tabs.add(tab);
            }
        }
        return tabs;
    }

    /** Grok has a picture of its own in the glass bar. */
    boolean isGrok() {
        return id.equals("GROK");
    }

    @Override
    public String toString() {
        return badge > 0 ? id + " " + badge : dot ? id + " dot" : id;
    }
}
