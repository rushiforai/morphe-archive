package app.template.extension.settings;

import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.LinearLayout;
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Saved film-page layout and hooks for stock views that update after initial inflation. */
public final class FilmSections {
    static final String EXTERNAL_RATINGS = "external_ratings";
    private static final String RATINGS_SECTION_TAG = "morphe.film.external.ratings";
    public static final String[] SECTION_KEYS = {
            "description", "histogram", "relationship", "watchedby", "watchlisted",
            "wheretowatch", EXTERNAL_RATINGS, "showtimes_and_tickets", "statistics", "news", "extra_details",
            "reviewtabs", "related", "similar_to", "recentStories", "openin"
    };
    public static final String[] SECTION_LABELS = {
            "Description", "Ratings histogram", "Your film activity", "Watched by", "Watchlisted by",
            "Where to Watch", "External ratings", "Showtimes and tickets", "Statistics", "News", "Film details",
            "Reviews", "Related films", "Similar films", "Recent stories", "Open in"
    };
    public static final String[] TAB_KEYS = {"cast", "crew", "details", "genre", "releases", "trivia", "parents guide", "technical specs", "soundtrack"};
    public static final String[] TAB_LABELS = {"Cast", "Crew", "Details", "Genre", "Releases", "Trivia", "Parents Guide", "Technical Specs", "Soundtrack"};
    private static final int WATCH_TAG = 0x4d465701;
    private static final int TABS_TAG = 0x4d465702;
    private static final int ORIGINAL_VISIBILITY_TAG = 0x4d465703;

    private FilmSections() {}

    private static final class VisibilityOverride {
        int original;
        int applied;

        VisibilityOverride(int original) {
            this.original = original;
        }
    }

    private static Set<String> hidden(String key) {
        String csv = Prefs.getString(key, "-");
        if ("-".equals(csv)) return Collections.emptySet();
        Set<String> result = new HashSet<>();
        for (String item : csv.split(",")) result.add(item);
        return result;
    }

    public static boolean sectionShown(String key) {
        if (!Prefs.has(Prefs.KEY_FILM_HIDDEN_SECTIONS) && "wheretowatch".equals(key))
            return !Prefs.getBoolean(Prefs.KEY_HIDE_WHERE_TO_WATCH, false);
        return !hidden(Prefs.KEY_FILM_HIDDEN_SECTIONS).contains(key);
    }

    public static boolean tabShown(String key) {
        if (!Prefs.has(Prefs.KEY_FILM_HIDDEN_TABS) && "trivia".equals(key))
            return Prefs.getBoolean(Prefs.KEY_IMDB_TRIVIA, true);
        return !hidden(Prefs.KEY_FILM_HIDDEN_TABS).contains(key);
    }

    static List<String> sectionOrder() {
        String saved = Prefs.getString(Prefs.KEY_FILM_SECTION_ORDER, "");
        List<String> sections = order(saved, SECTION_KEYS);
        // Older orders had a single slot for both sections.
        if (!Arrays.asList(saved.split(",")).contains(EXTERNAL_RATINGS)) {
            sections.remove(EXTERNAL_RATINGS);
            sections.add(sections.indexOf("wheretowatch") + 1, EXTERNAL_RATINGS);
        }
        return sections;
    }

    static List<String> tabOrder() {
        return order(Prefs.getString(Prefs.KEY_FILM_TAB_ORDER, ""), TAB_KEYS);
    }

    private static List<String> order(String saved, String[] keys) {
        List<String> defaults = Arrays.asList(keys);
        Set<String> result = new LinkedHashSet<>(Arrays.asList(saved.split(",")));
        result.retainAll(defaults);
        result.addAll(defaults);
        return new ArrayList<>(result);
    }

    public static void save(Set<String> hiddenSections, Set<String> hiddenTabs,
                            List<String> sections, List<String> tabs) {
        Prefs.putString(Prefs.KEY_FILM_SECTION_ORDER, sections.equals(
                Arrays.asList(SECTION_KEYS)) ? "" : String.join(",", sections));
        Prefs.putString(Prefs.KEY_FILM_TAB_ORDER, tabs.equals(Arrays.asList(TAB_KEYS)) ? "" : String.join(",", tabs));
        Prefs.putString(Prefs.KEY_FILM_HIDDEN_SECTIONS, hiddenSections.isEmpty() ? "-" : String.join(",", hiddenSections));
        Prefs.putString(Prefs.KEY_FILM_HIDDEN_TABS, hiddenTabs.isEmpty() ? "-" : String.join(",", hiddenTabs));
        Prefs.putBoolean(Prefs.KEY_HIDE_WHERE_TO_WATCH, !sectionShown("wheretowatch"));
        Prefs.putBoolean(Prefs.KEY_IMDB_TRIVIA, tabShown("trivia"));
    }

    public static void bindPage(View root) {
        if (root == null || root.getTag(WATCH_TAG) != null) return;
        root.setTag(WATCH_TAG, Boolean.TRUE);
        ViewTreeObserver.OnGlobalLayoutListener listener = () -> applyPage(root);
        root.getViewTreeObserver().addOnGlobalLayoutListener(listener);
        root.post(() -> applyPage(root));
    }

    private static void applyPage(View root) {
        boolean editing = FilmSectionsEditor.active();
        View content = find(root, "film_content");
        if (!(content instanceof LinearLayout)) return;
        LinearLayout page = (LinearLayout) content;
        for (String key : SECTION_KEYS) {
            if ("wheretowatch".equals(key)) continue;
            View section = sectionView(page, key);
            if (section != null)
                overrideVisibility(section, !editing && !sectionShown(key) ? View.GONE : null);
        }
        if (editing) FilmSectionsEditor.applyPage(root);
        else if (!Prefs.getString(Prefs.KEY_FILM_SECTION_ORDER, "").isEmpty())
            reorderPage(page, sectionOrder(), false);
    }

    static View find(View root, String name) {
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    static View sectionView(LinearLayout page, String key) {
        return EXTERNAL_RATINGS.equals(key) ? page.findViewWithTag(RATINGS_SECTION_TAG)
                : find(page, "film_" + key);
    }

    /** The ratings slot is a sibling of the streaming fragment, with its own layout and visibility. */
    public static LinearLayout ratingsSlot(View anchor, boolean create) {
        int contentId = anchor.getResources().getIdentifier("film_content", "id",
                anchor.getContext().getPackageName());
        View ancestor = anchor;
        while (ancestor != null && ancestor.getId() != contentId) {
            ancestor = ancestor.getParent() instanceof View ? (View) ancestor.getParent() : null;
        }
        if (!(ancestor instanceof LinearLayout)) return null;
        LinearLayout page = (LinearLayout) ancestor;
        LinearLayout slot = (LinearLayout) sectionView(page, EXTERNAL_RATINGS);
        if (slot != null || !create) return slot;
        View watch = sectionView(page, "wheretowatch");
        if (watch == null || watch.getParent() != page) return null;
        slot = new LinearLayout(page.getContext());
        slot.setTag(RATINGS_SECTION_TAG);
        slot.setOrientation(LinearLayout.VERTICAL);
        page.addView(slot, page.indexOfChild(watch) + 1, new LinearLayout.LayoutParams(-1, -2));
        return slot;
    }

    static void reorderPage(LinearLayout page, List<String> order, boolean editing) {
        List<View> sections = new ArrayList<>();
        List<View> controls = new ArrayList<>();
        for (String key : order) {
            View section = sectionView(page, key);
            if (section == null || section.getParent() != page) continue;
            sections.add(section);
            controls.add(editing ? page.findViewWithTag(FilmSectionsEditor.rowTag(key)) : null);
        }
        List<View> children = new ArrayList<>();
        int slot = 0;
        for (int i = 0; i < page.getChildCount(); i++) {
            View child = page.getChildAt(i);
            if (controls.contains(child)) continue;
            if (!sections.contains(child)) {
                children.add(child);
                continue;
            }
            View section = sections.get(slot);
            View control = controls.get(slot++);
            if (control != null) children.add(control);
            children.add(section);
        }
        orderChildren(page, children);
    }

    /** Reorder in place so fragment, Compose, and player views remain attached. */
    static void orderChildren(ViewGroup parent, List<View> children) {
        for (int i = 0; i < children.size(); i++) {
            if (parent.getChildAt(i) == children.get(i)) continue;
            for (View child : children) parent.bringChildToFront(child);
            return;
        }
    }

    static void overrideVisibility(View view, Integer override) {
        VisibilityOverride state = (VisibilityOverride) view.getTag(ORIGINAL_VISIBILITY_TAG);
        int current = view.getVisibility();
        if (override == null) {
            if (state != null) {
                view.setTag(ORIGINAL_VISIBILITY_TAG, null);
                if (current == state.applied && current != state.original)
                    view.setVisibility(state.original);
            }
            return;
        }
        if (state == null) {
            if (current == override) return;
            state = new VisibilityOverride(current);
            view.setTag(ORIGINAL_VISIBILITY_TAG, state);
        } else if (current != state.applied) {
            state.original = current;
        }
        state.applied = override;
        if (current != override) view.setVisibility(override);
    }

    public static void bindTabs(View root) {
        if (root == null || root.getTag(TABS_TAG) != null) return;
        root.setTag(TABS_TAG, Boolean.TRUE);
        int id = root.getResources().getIdentifier("extra_details_tabs", "id", root.getContext().getPackageName());
        View found = id == 0 ? null : root.findViewById(id);
        if (!(found instanceof TabLayout)) return;
        TabLayout tabs = (TabLayout) found;
        tabs.getViewTreeObserver().addOnGlobalLayoutListener(() -> applyTabs(tabs));
        tabs.post(() -> applyTabs(tabs));
    }

    static String tabKey(TabLayout.Tab tab) {
        Object tag = tab.getTag();
        if (tag instanceof Enum<?>) {
            return ((Enum<?>) tag).name().toLowerCase(Locale.ROOT).replace('_', ' ');
        }
        CharSequence label = tab.getText();
        return label == null ? "" : label.toString().toLowerCase(Locale.ROOT);
    }

    // Letterboxd restores each native tab by its enum ordinal when adding it.
    public static int selectedTabPosition(TabLayout.Tab tab) {
        Object tag = tab.getTag();
        return tag instanceof Enum<?> && Arrays.asList(TAB_KEYS).subList(0, 5).contains(tabKey(tab))
                ? ((Enum<?>) tag).ordinal() : tab.getPosition();
    }

    private static final class TabContent {
        final CharSequence text;
        final CharSequence description;
        final Drawable icon;
        final Object tag;
        final int id;
        final int rank;
        final boolean selected;

        TabContent(TabLayout.Tab tab, List<String> order) {
            text = tab.getText();
            description = tab.getContentDescription();
            icon = tab.getIcon();
            tag = tab.getTag();
            id = tab.getId();
            int index = order.indexOf(tabKey(tab));
            rank = index < 0 ? order.size() : index;
            selected = tab.isSelected();
        }
    }

    private static void reorderTabs(TabLayout tabs, List<String> order) {
        List<TabContent> content = new ArrayList<>();
        boolean sorted = true;
        int previousRank = -1;
        for (int i = 0; i < tabs.getTabCount(); i++) {
            TabLayout.Tab tab = tabs.getTabAt(i);
            // The supported film tabs are native text tabs. Leave a custom view attached if added.
            if (tab == null || tab.getCustomView() != null) return;
            TabContent item = new TabContent(tab, order);
            content.add(item);
            sorted &= previousRank <= item.rank;
            previousRank = item.rank;
        }
        if (sorted) return;

        content.sort(java.util.Comparator.comparingInt(item -> item.rank));
        tabs.removeAllTabs();
        TabLayout.Tab selected = null;
        for (TabContent item : content) {
            TabLayout.Tab tab = tabs.newTab().setText(item.text).setTag(item.tag)
                    .setIcon(item.icon).setContentDescription(item.description).setId(item.id);
            tabs.addTab(tab, false);
            if (item.selected) selected = tab;
        }
        tabs.selectTab(selected == null ? tabs.getTabAt(0) : selected);
    }

    private static void applyTabs(TabLayout tabs) {
        List<String> order = FilmSectionsEditor.draftTabOrder();
        if (order != null) reorderTabs(tabs, order);
        else if (!Prefs.getString(Prefs.KEY_FILM_TAB_ORDER, "").isEmpty()) reorderTabs(tabs, tabOrder());
        if (FilmSectionsEditor.active()) {
            if (tabs.getChildAt(0) instanceof ViewGroup) {
                ViewGroup strip = (ViewGroup) tabs.getChildAt(0);
                for (int i = 0; i < strip.getChildCount(); i++)
                    overrideVisibility(strip.getChildAt(i), null);
            }
            View parent = (View) tabs.getParent();
            View details = parent == null ? null : (View) parent.getParent();
            if (details != null) FilmSectionsEditor.applyTabs(details, tabs);
            return;
        }
        if (!(tabs.getChildAt(0) instanceof ViewGroup)) return;
        ViewGroup strip = (ViewGroup) tabs.getChildAt(0);
        int count = Math.min(tabs.getTabCount(), strip.getChildCount());
        if (count == 0) return;
        boolean[] shown = new boolean[count];
        int first = -1;
        for (int i = 0; i < count; i++) {
            TabLayout.Tab tab = tabs.getTabAt(i);
            shown[i] = tab == null || tabShown(tabKey(tab));
            if (shown[i] && first < 0) first = i;
        }
        // Some films omit native tabs. Keep one tab selectable if all those present are hidden.
        if (first < 0) {
            first = 0;
            shown[first] = true;
        }
        for (int i = 0; i < count; i++) {
            overrideVisibility(strip.getChildAt(i), shown[i] ? null : View.GONE);
        }
        int selected = tabs.getSelectedTabPosition();
        if (selected < 0 || (selected < count && !shown[selected])) tabs.selectTab(tabs.getTabAt(first));
    }

    public static void refreshEditor(View root) {
        if (!FilmSectionsEditor.active()) return;
        applyPage(root);
        int id = root.getResources().getIdentifier("extra_details_tabs", "id", root.getContext().getPackageName());
        View found = id == 0 ? null : root.findViewById(id);
        if (found instanceof TabLayout) {
            applyTabs((TabLayout) found);
        }
    }
}
