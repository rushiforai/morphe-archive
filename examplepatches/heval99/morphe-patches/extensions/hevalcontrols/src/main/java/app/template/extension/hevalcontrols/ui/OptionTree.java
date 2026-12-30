package app.template.extension.hevalcontrols.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.template.extension.hevalcontrols.Continents;
import app.template.extension.hevalcontrols.HevalSettings;

/**
 * The rows of a list whose options have groups (2026-12-24): groups that fold open, one or two levels deep, for example a
 * sport, then women's competitions, then the competitions. A long group of football competitions also folds by continent;
 * that level is only for looking, it is not saved or picked. Plain Java, so the order is unit-tested.
 */
final class OptionTree {
    static final int ITEM = 0, HEADING = 1, GROUP = 2;
    /** The group of options no list has given a group yet. */
    static final String UNSORTED = "";

    /** Marks a group the user closed, for the one that is open without being asked. */
    private static final String CLOSED = "!";

    private OptionTree() { }

    /** Opens or closes the group of {@code row} in {@code open}. */
    static void toggle(Set<String> open, Row row) {
        if (row.open) {
            open.remove(row.group);
            open.add(CLOSED + row.group);
        } else {
            open.remove(CLOSED + row.group);
            open.add(row.group);
        }
    }

    /** One line of the picker. */
    static final class Row {
        final int type, depth;
        /** An item's option, or null. */
        final ListPicker.Option option;
        /** A heading's or group's text. */
        final String title;
        /** A group's path, else null. */
        final String group;
        final boolean open;

        private Row(int type, int depth, ListPicker.Option option, String title, String group, boolean open) {
            this.type = type;
            this.depth = depth;
            this.option = option;
            this.title = title;
            this.group = group;
            this.open = open;
        }

        static Row item(ListPicker.Option option, int depth) {
            return new Row(ITEM, depth, option, null, null, false);
        }

        static Row heading(String title) {
            return new Row(HEADING, 0, null, title, null, false);
        }

        static Row group(String group, String title, int depth, boolean open) {
            return new Row(GROUP, depth, null, title, group, open);
        }
    }

    /** Whether {@code option} is in {@code group} or below it. */
    static boolean in(ListPicker.Option option, String group) {
        return option.group.equals(group) || !group.isEmpty() && option.group.startsWith(group + "/")
                || option.place > 0 && group.equals(continent(option));
    }

    /** How many competitions a group shows without folding them by continent. */
    private static final int FLAT = 15;

    /** The path of the continent {@code option} is under in a group that folds by continent. */
    private static String continent(ListPicker.Option option) {
        return option.group + "/" + Continents.continentAt(option.place);
    }

    /** Adds the options of one open group, sorted; a long one from several continents under a group for each. */
    private static void add(List<Row> rows, List<ListPicker.Option> options, int depth, Set<String> open) {
        Set<String> continents = new HashSet<>();
        // A continent of the country picker stays flat: a name nobody knows ("Other countries") must not split it.
        for (ListPicker.Option option : options) continents.add(option.place > 0 && !Continents.isPlaceGroup(option.group) ? continent(option) : "");
        boolean folds = options.size() > FLAT && continents.size() > 1 && !continents.contains("");
        String current = null;
        boolean shown = true;
        for (ListPicker.Option option : options) {
            if (folds && !continent(option).equals(current)) {
                current = continent(option);
                shown = open.contains(current);
                rows.add(Row.group(current, Continents.continentName(option.place), depth, shown));
            }
            if (shown) rows.add(Row.item(option, folds ? depth + 1 : depth));
        }
    }

    /**
     * The tree of {@code options} (sorted by place and name): every group, and what is in the {@code open} ones. An open group that
     * can be picked as a whole starts with the row for that. A tree with one top group shows that one open until it is closed.
     */
    static List<Row> browse(String listId, List<ListPicker.Option> options, Set<String> open) {
        Map<String, Map<String, List<ListPicker.Option>>> tops = new LinkedHashMap<>();
        for (String top : sorted(listId, options, true)) tops.put(top, new LinkedHashMap<String, List<ListPicker.Option>>());
        for (String group : sorted(listId, options, false)) tops.get(top(group)).put(group, new ArrayList<ListPicker.Option>());
        for (ListPicker.Option option : options) tops.get(top(option.group)).get(option.group).add(option);

        List<Row> rows = new ArrayList<>();
        for (Map.Entry<String, Map<String, List<ListPicker.Option>>> top : tops.entrySet()) {
            boolean topOpen = open.contains(top.getKey()) || tops.size() == 1 && !open.contains(CLOSED + top.getKey());
            rows.add(Row.group(top.getKey(), title(listId, top.getKey()), 0, topOpen));
            if (!topOpen) continue;
            for (Map.Entry<String, List<ListPicker.Option>> group : top.getValue().entrySet()) {
                boolean nested = !group.getKey().equals(top.getKey());
                if (nested) {
                    boolean groupOpen = open.contains(group.getKey());
                    rows.add(Row.group(group.getKey(), title(listId, group.getKey()), 1, groupOpen));
                    if (!groupOpen) continue;
                }
                int depth = nested ? 2 : 1;
                ListPicker.Option whole = whole(listId, group.getKey());
                if (whole != null) rows.add(Row.item(whole, depth));
                add(rows, group.getValue(), depth, open);
            }
        }
        return rows;
    }

    /** The options that hold {@code needle} in their name or group, under a heading per group. */
    static List<Row> search(String listId, List<ListPicker.Option> options, String needle) {
        Map<String, List<ListPicker.Option>> found = new LinkedHashMap<>();
        for (String group : sorted(listId, options, false)) {
            List<ListPicker.Option> matches = new ArrayList<>();
            boolean all = ListPicker.fold(heading(listId, group)).contains(needle);
            for (ListPicker.Option option : options) {
                if (option.group.equals(group) && (all || option.folded.contains(needle))) matches.add(option);
            }
            if (matches.isEmpty()) continue;
            ListPicker.Option whole = all ? whole(listId, group) : null;
            if (whole != null) matches.add(0, whole);
            found.put(group, matches);
        }
        List<Row> rows = new ArrayList<>();
        for (Map.Entry<String, List<ListPicker.Option>> group : found.entrySet()) {
            rows.add(Row.heading(heading(listId, group.getKey())));
            for (ListPicker.Option option : group.getValue()) rows.add(Row.item(option, 0));
        }
        return rows;
    }

    private static ListPicker.Option whole(String listId, String group) {
        if (group.isEmpty()) return null;
        HevalSettings.OptionGroupProvider provider = HevalSettings.optionGroupProvider(listId);
        String label = provider.wholeGroupLabel(group);
        return label == null ? null : new ListPicker.Option(HevalSettings.groupKey(group), label, null, null, group);
    }

    private static String heading(String listId, String group) {
        return group.isEmpty() ? title(listId, group) : HevalSettings.groupTitle(listId, group);
    }

    private static String title(String listId, String group) {
        return group.isEmpty() ? "Not sorted yet" : HevalSettings.groupLabel(listId, group);
    }

    private static String top(String group) {
        int slash = group.indexOf('/');
        return slash < 0 ? group : group.substring(0, slash);
    }

    /** The groups (or top groups) of {@code options} in the provider's order, the unsorted ones last. */
    private static List<String> sorted(final String listId, List<ListPicker.Option> options, boolean topOnly) {
        final Map<String, String> titles = new LinkedHashMap<>();
        for (ListPicker.Option option : options) {
            String group = topOnly ? top(option.group) : option.group;
            if (!titles.containsKey(group)) titles.put(group, title(listId, group));
        }
        final HevalSettings.OptionGroupProvider provider = HevalSettings.optionGroupProvider(listId);
        List<String> groups = new ArrayList<>(titles.keySet());
        Collections.sort(groups, new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                if (a.isEmpty() || b.isEmpty()) return a.equals(b) ? 0 : a.isEmpty() ? 1 : -1;
                if (!top(a).equals(top(b))) return level(top(a), top(b));
                // A group's own items come before its sub-groups.
                boolean topA = a.indexOf('/') < 0, topB = b.indexOf('/') < 0;
                return topA != topB ? (topA ? -1 : 1) : level(a, b);
            }

            private int level(String a, String b) {
                int first = provider.groupOrder(a), second = provider.groupOrder(b);
                if (first != second) return first < second ? -1 : 1;
                int byTitle = title(listId, a).compareToIgnoreCase(title(listId, b));
                return byTitle != 0 ? byTitle : a.compareTo(b);
            }
        });
        return groups;
    }
}
