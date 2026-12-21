package app.template.extension.hevalcontrols;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * How the Patch settings screen lays out the registry (2026-12-19): home groups ({@link Groups}),
 * sections inside each group (the features' categories, in registration order) and items. Plain Java,
 * so the structure is unit-tested without Android.
 *
 * <p>Rules:
 * <ul>
 *   <li>Switches of one section that share a choice title become one {@link Item#CHOICE} item.</li>
 *   <li>Patch-time features ({@link Feature#buildTimeOnly}) are not mixed with runtime settings: each
 *       group lists them last, in a section of their own ({@link #FIXED_SECTION}).</li>
 *   <li>A group without items is not shown. An app with few items ({@link #isFlat}) gets one page.</li>
 * </ul>
 */
public final class SettingsLayout {
    /** Section title for patch-time features inside a group. */
    public static final String FIXED_SECTION = "Applied when the app was patched";
    /** Fewer runtime items than this: no category navigation, every section on one page. */
    public static final int FLAT_BELOW = 8;

    /** One row of the screen. */
    public static final class Item {
        public static final int SWITCH = 0, CHOICE = 1, LIST = 2, PAGE = 3, FIXED = 4;
        public final int type;
        /** The row's feature; for a choice, the first option. */
        public final Feature feature;
        /** Choice options in registration order; just {@link #feature} for other types. */
        public final List<Feature> options;
        /** Row title: the feature's name, or the choice title. */
        public final String title;
        public final String section;
        public final Groups.Group group;

        Item(int type, Feature feature, List<Feature> options, String title, String section, Groups.Group group) {
            this.type = type;
            this.feature = feature;
            this.options = Collections.unmodifiableList(options);
            this.title = title;
            this.section = section;
            this.group = group;
        }

        /** A stable key for this row (state restore, search jump): the first feature's id. */
        public String key() {
            return feature.id;
        }

        /** Whether any of the row's features needs a restart after a change. */
        public boolean restartRequired() {
            for (Feature option : options) if (option.restartRequired) return true;
            return false;
        }
    }

    /** One titled block of rows on a page. */
    public static final class Section {
        public final String title;
        public final List<Item> items;

        Section(String title, List<Item> items) {
            this.title = title;
            this.items = Collections.unmodifiableList(items);
        }
    }

    /** A group's page. */
    public static final class Page {
        public final Groups.Group group;
        public final List<Section> sections;

        Page(Groups.Group group, List<Section> sections) {
            this.group = group;
            this.sections = Collections.unmodifiableList(sections);
        }

        public int itemCount() {
            int n = 0;
            for (Section section : sections) n += section.items.size();
            return n;
        }
    }

    public final List<Page> pages;
    /** Every item, in page and section order. */
    public final List<Item> items;
    /** Runtime items (not patch-time): what decides {@link #isFlat}. */
    public final int runtimeItems;

    private SettingsLayout(List<Page> pages) {
        this.pages = Collections.unmodifiableList(pages);
        List<Item> all = new ArrayList<>();
        int runtime = 0;
        for (Page page : pages) {
            for (Section section : page.sections) {
                for (Item item : section.items) {
                    all.add(item);
                    if (item.type != Item.FIXED) runtime++;
                }
            }
        }
        this.items = Collections.unmodifiableList(all);
        this.runtimeItems = runtime;
    }

    /** One page with every section instead of a list of categories. */
    public boolean isFlat() {
        return pages.size() <= 1 || runtimeItems < FLAT_BELOW;
    }

    /** The page of {@code groupKey}, or null. */
    public Page page(String groupKey) {
        for (Page page : pages) if (page.group.key.equals(groupKey)) return page;
        return null;
    }

    /** The item whose key ({@link Item#key()}) or one of whose options is {@code featureId}, or null. */
    public Item item(String featureId) {
        if (featureId == null) return null;
        for (Item item : items) {
            for (Feature option : item.options) if (option.id.equals(featureId)) return item;
        }
        return null;
    }

    public static SettingsLayout of(List<Feature> features) {
        // group key -> section title -> features, all in first-registration order
        Map<String, Map<String, List<Feature>>> grouped = new LinkedHashMap<>();
        Map<String, List<Feature>> fixed = new LinkedHashMap<>();
        for (Feature feature : features) {
            Groups.Group group = Groups.of(feature);
            if (feature.buildTimeOnly) {
                List<Feature> list = fixed.get(group.key);
                if (list == null) fixed.put(group.key, list = new ArrayList<>());
                list.add(feature);
                if (!grouped.containsKey(group.key)) grouped.put(group.key, new LinkedHashMap<String, List<Feature>>());
                continue;
            }
            Map<String, List<Feature>> sections = grouped.get(group.key);
            if (sections == null) grouped.put(group.key, sections = new LinkedHashMap<>());
            List<Feature> list = sections.get(feature.category);
            if (list == null) sections.put(feature.category, list = new ArrayList<>());
            list.add(feature);
        }
        List<Page> pages = new ArrayList<>();
        for (Map.Entry<String, Map<String, List<Feature>>> entry : grouped.entrySet()) {
            Groups.Group group = Groups.byKey(entry.getKey());
            List<Section> sections = new ArrayList<>();
            for (Map.Entry<String, List<Feature>> section : entry.getValue().entrySet()) {
                List<Item> items = items(section.getKey(), section.getValue(), group);
                if (!items.isEmpty()) sections.add(new Section(section.getKey(), items));
            }
            List<Feature> patchTime = fixed.get(entry.getKey());
            if (patchTime != null) {
                List<Item> items = new ArrayList<>();
                for (Feature feature : patchTime) {
                    items.add(new Item(Item.FIXED, feature, Collections.singletonList(feature), feature.name, FIXED_SECTION, group));
                }
                sections.add(new Section(FIXED_SECTION, items));
            }
            if (!sections.isEmpty()) pages.add(new Page(group, sections));
        }
        Collections.sort(pages, new Comparator<Page>() {
            @Override
            public int compare(Page a, Page b) {
                return Integer.compare(Groups.order(a.group.key), Groups.order(b.group.key));
            }
        });
        return new SettingsLayout(pages);
    }

    /** A section's rows: one per feature, except switches sharing a choice title, which form one row. */
    private static List<Item> items(String section, List<Feature> features, Groups.Group group) {
        List<Item> items = new ArrayList<>();
        Map<String, List<Feature>> choices = new LinkedHashMap<>();
        for (Feature feature : dependenciesFirst(features)) {
            if (feature.isSwitch() && !feature.choice.isEmpty()) {
                List<Feature> options = choices.get(feature.choice);
                if (options == null) {
                    choices.put(feature.choice, options = new ArrayList<>());
                    // The row takes the place of its first option.
                    items.add(new Item(Item.CHOICE, feature, options, feature.choice, section, group));
                }
                options.add(feature);
            } else if (feature.isList()) {
                items.add(new Item(Item.LIST, feature, Collections.singletonList(feature), feature.name, section, group));
            } else if (feature.isPage()) {
                items.add(new Item(Item.PAGE, feature, Collections.singletonList(feature), feature.name, section, group));
            } else {
                items.add(new Item(Item.SWITCH, feature, Collections.singletonList(feature), feature.name, section, group));
            }
        }
        return items;
    }

    /**
     * The features in their registered order, except that a feature another one in the list needs comes
     * right before the first feature that needs it (a master switch above its options).
     */
    static List<Feature> dependenciesFirst(List<Feature> features) {
        Map<String, Feature> byId = new LinkedHashMap<>();
        for (Feature feature : features) byId.put(feature.id, feature);
        List<Feature> ordered = new ArrayList<>(features.size());
        Set<String> placed = new HashSet<>();
        Set<String> visiting = new HashSet<>();
        for (Feature feature : features) place(feature, byId, placed, visiting, ordered);
        return ordered;
    }

    private static void place(Feature feature, Map<String, Feature> byId, Set<String> placed, Set<String> visiting,
                              List<Feature> ordered) {
        // A dependency cycle (bad data) stops at the feature already being placed, so this always ends.
        if (placed.contains(feature.id) || !visiting.add(feature.id)) return;
        for (String dependency : feature.dependencies) {
            Feature needed = byId.get(dependency);
            if (needed != null) place(needed, byId, placed, visiting, ordered);
        }
        visiting.remove(feature.id);
        placed.add(feature.id);
        ordered.add(feature);
    }
}
