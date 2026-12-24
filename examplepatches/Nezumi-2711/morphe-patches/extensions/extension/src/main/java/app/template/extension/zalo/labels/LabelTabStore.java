package app.template.extension.zalo.labels;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The Messages tabs of one account: the built-in filters, one tab per Zalo label ("tag:&lt;id&gt;"),
 * the order the user arranged and the tabs they hid. Android-free, so it is unit tested on the JVM;
 * {@link #serialize()} is what goes into the preferences.
 *
 * <p>The saved order may name tabs that do not exist right now (a label Zalo has not loaded yet, a
 * deleted one): they are skipped when the tabs are resolved, not dropped, so a label list that is
 * momentarily empty cannot wipe the arrangement. Labels the order does not know are appended at the
 * end, visible.
 */
public final class LabelTabStore {
    public static final String ALL = "all";
    /** Zalo's "Ưu tiên": every conversation that is not in {@link #OTHER}. */
    public static final String FOCUSED = "focused";
    public static final String OTHER = "other";
    public static final String UNREAD = "unread";
    public static final String PERSONAL = "personal";
    public static final String GROUPS = "groups";
    public static final List<String> BUILT_IN = Collections.unmodifiableList(java.util.Arrays.asList(
        ALL, FOCUSED, OTHER, UNREAD, PERSONAL, GROUPS));

    private static final String TAG_PREFIX = "tag:";

    private final List<String> order = new ArrayList<>();
    private final Set<String> hidden = new LinkedHashSet<>();

    /** Reads {@link #serialize()} output; null, blank or damaged lines give the defaults for what they held. */
    public static LabelTabStore parse(String raw) {
        LabelTabStore store = new LabelTabStore();
        if (raw != null) {
            for (String line : raw.split("\n")) {
                if (line.startsWith("order=")) store.order.addAll(splitIds(line.substring(6)));
                else if (line.startsWith("hidden=")) store.hidden.addAll(splitIds(line.substring(7)));
            }
        }
        store.hidden.remove(ALL);
        return store;
    }

    public String serialize() {
        return "order=" + String.join(",", order) + "\nhidden=" + String.join(",", hidden) + "\n";
    }

    public static String tagTab(int tagId) {
        return TAG_PREFIX + tagId;
    }

    public static boolean isTag(String tab) {
        return tagId(tab) >= 0;
    }

    /** The label id of a "tag:&lt;id&gt;" tab, or -1 for anything else. */
    public static int tagId(String tab) {
        if (tab == null || !tab.startsWith(TAG_PREFIX) || tab.length() == TAG_PREFIX.length()) return -1;
        int value = 0;
        for (int index = TAG_PREFIX.length(); index < tab.length(); index++) {
            char c = tab.charAt(index);
            if (c < '0' || c > '9' || value > 100_000_000) return -1;
            value = value * 10 + (c - '0');
        }
        return value;
    }

    /**
     * Every tab once, "all" first: the saved order, then each built-in or label it misses, in Zalo's order.
     * An order saved before "focused" existed gets it right after "all", where it is noticed.
     */
    public List<String> order(List<Integer> tagIds) {
        List<String> known = new ArrayList<>(BUILT_IN);
        for (int id : tagIds) known.add(tagTab(id));
        List<String> result = new ArrayList<>();
        result.add(ALL);
        if (!order.contains(FOCUSED)) result.add(FOCUSED);
        for (String id : order) if (known.contains(id) && !result.contains(id)) result.add(id);
        for (String id : known) if (!result.contains(id)) result.add(id);
        return result;
    }

    /** The tabs the bar shows, in order. */
    public List<String> visibleTabs(List<Integer> tagIds) {
        List<String> result = new ArrayList<>();
        for (String id : order(tagIds)) if (!hidden.contains(id)) result.add(id);
        return result;
    }

    /** Saves a new order (as {@link #order} returned it); tabs of labels that are gone are forgotten here. */
    public void setOrder(List<String> ids, List<Integer> tagIds) {
        List<String> known = new ArrayList<>(BUILT_IN);
        for (int id : tagIds) known.add(tagTab(id));
        order.clear();
        for (String id : ids) if (known.contains(id) && !order.contains(id)) order.add(id);
        hidden.retainAll(known);
    }

    public boolean isHidden(String id) {
        return hidden.contains(id);
    }

    /** "all" cannot be hidden. */
    public void setHidden(String id, boolean hide) {
        if (ALL.equals(id) || id == null) return;
        if (hide) hidden.add(id);
        else hidden.remove(id);
    }

    private static List<String> splitIds(String value) {
        List<String> ids = new ArrayList<>();
        for (String id : value.split(",")) {
            String trimmed = id.trim();
            if (!trimmed.isEmpty()) ids.add(trimmed);
        }
        return ids;
    }
}
