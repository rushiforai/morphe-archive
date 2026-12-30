package app.template.extension.hevalcontrols.ui;

import android.annotation.TargetApi;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.text.Collator;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.template.extension.hevalcontrols.Feature;
import app.template.extension.hevalcontrols.Continents;
import app.template.extension.hevalcontrols.HevalSettings;
import app.template.extension.hevalcontrols.Registry;

/**
 * The picker of a list feature ("pick items to hide"), shown by {@link HevalControlsActivity} in
 * place of its main screen, below the app bar with the feature's name: a search field, an "N hidden"
 * summary, "Clear all" (which turns into "Undo clear" until the next change) and a checklist of the
 * options from {@link HevalSettings#options(String)}: the current picks first, then the others, both
 * alphabetical. Every tap is saved at once, like a switch.
 *
 * <p>When the app gives the options groups ({@link HevalSettings#reportOptionGroup}), the picks are followed by a tree of
 * groups that fold open ({@link OptionTree}), and a whole group can be picked; its items then show as hidden and can't
 * be tapped.
 *
 * <p>Each checklist row is one focus stop, announced as a checkbox with its label and state.
 */
final class ListPicker {
    final Feature feature;
    final LinearLayout panel;

    private final HevalControlsActivity activity;
    private final Views views;
    private final Palette palette;
    private final TextView summary, inactiveNote, empty;
    private final EditText search;
    private final Button clear;
    private final ListView list;
    /** The switch that turns this list around ("Only show picked countries") with its two buttons, or null. */
    private final Feature only;
    private final TextView about, kept;
    private Button hidePicked, showPicked;
    private final OptionAdapter adapter = new OptionAdapter();
    /** The picks before "Clear all", while "Undo clear" is offered; null otherwise. */
    private Set<String> undo;

    ListPicker(HevalControlsActivity activity, Views views, Palette palette, Feature feature) {
        this.activity = activity;
        this.views = views;
        this.palette = palette;
        this.feature = feature;

        panel = views.column();
        int side = activity.sideMarginDp();
        panel.setPaddingRelative(views.dp(side), views.dp(4), views.dp(side), views.dp(12));

        Feature turned = Registry.get().feature(feature.id + HevalSettings.ONLY_SUFFIX);
        only = turned != null && turned.isSwitch() ? turned : null;
        if (only != null) {
            LinearLayout ways = views.row();
            hidePicked = way("Hide picked", false);
            showPicked = way("Only show picked", true);
            ways.addView(hidePicked, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));
            LinearLayout.LayoutParams second = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1);
            second.setMarginStart(views.dp(8));
            ways.addView(showPicked, second);
            views.add(panel, ways, 4);
        }
        about = views.description(feature.description, 0);
        about.setPaddingRelative(views.dp(16), 0, views.dp(16), 0);
        about.setVisibility(feature.description.isEmpty() ? View.GONE : View.VISIBLE);
        views.add(panel, about, only == null ? 0 : 12);
        kept = views.text("", 13, palette.secondary, false);
        kept.setPaddingRelative(views.dp(16), 0, views.dp(16), 0);
        views.add(panel, kept, 4);
        SearchBox box = new SearchBox(activity, views, palette, "Search", new SearchBox.Listener() {
            @Override
            public void changed(String text) {
                adapter.filter(text);
                updateEmpty();
            }
        });
        search = box.field;
        views.add(panel, box.view, 12);

        LinearLayout tools = views.row();
        tools.setPaddingRelative(views.dp(16), 0, 0, 0);
        summary = views.text("", 14, palette.text, true);
        // Spoken after every change without moving focus.
        summary.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        tools.addView(summary, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        clear = views.button("Clear all");
        clear.setBackground(views.interactive(0, 0, 12, palette.accent));
        clear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                clearOrUndo(view);
            }
        });
        tools.addView(clear, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        views.add(panel, tools, 8);
        inactiveNote = views.text("", 13, palette.warning, false);
        inactiveNote.setPaddingRelative(views.dp(16), 0, views.dp(16), 0);
        views.add(panel, inactiveNote, 4);

        list = new PickList(activity, views.dp(24));
        list.setAdapter(adapter);
        list.setDivider(new ColorDrawable(0));
        list.setDividerHeight(views.dp(2));
        list.setDrawSelectorOnTop(true);
        list.setBackground(views.shape(0, 0, 22));
        list.setClipToOutline(true);
        list.setSelector(new ColorDrawable(palette.ripple));
        list.setCacheColorHint(0);
        list.setItemsCanFocus(false);
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (!adapter.openOrClose(position, view)) toggle(adapter.getItem(position), view);
            }
        });
        empty = views.text("", 14, palette.muted, false);
        empty.setGravity(Gravity.CENTER);
        empty.setPaddingRelative(views.dp(16), views.dp(24), views.dp(16), views.dp(24));
        LinearLayout.LayoutParams listParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1);
        listParams.topMargin = views.dp(8);
        panel.addView(list, listParams);
        views.add(panel, empty, 12);
    }

    /** Loads the options and applies a restored search. */
    void start(String query) {
        OptionImageLoader.retryFailed();
        adapter.load(HevalSettings.options(feature.id));
        if (query != null && !query.isEmpty()) {
            search.setText(query);
            search.setSelection(query.length());
        } else {
            adapter.filter("");
        }
        update();
        updateEmpty();
        panel.announceForAccessibility(feature.name + ". " + summary.getText());
    }

    String query() {
        return search.getText().toString();
    }

    void dismissKeyboard() {
        try {
            InputMethodManager input = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (input != null) input.hideSoftInputFromWindow(search.getWindowToken(), 0);
        } catch (Throwable ignored) {
            // The keyboard closes with the panel anyway.
        }
    }

    private void toggle(Option option, View view) {
        if (option == null) return;
        boolean hide = !HevalSettings.pickedHidden(feature.id).contains(option.key);
        boolean saved = HevalSettings.setHidden(feature.id, option.key, hide);
        if (!saved) {
            activity.toast(hide && HevalSettings.pickedHidden(feature.id).size() >= HevalSettings.MAX_HIDDEN
                    ? "You can pick up to " + HevalSettings.MAX_HIDDEN + " items" : "Could not save the change");
        }
        undo = null;
        if (saved) activity.pickerChanged();
        adapter.notifyDataSetChanged();
        update();
        if (saved) view.announceForAccessibility(option.label + ", " + stateWord(hide));
    }

    /** One of the two ways to use the list. Each has its own picks, so going from one to the other loses nothing. */
    private Button way(final String title, final boolean shows) {
        Button button = views.button(title);
        button.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, android.view.accessibility.AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(android.widget.RadioButton.class.getName());
                info.setCheckable(true);
                info.setChecked(turnedAround() == shows);
            }
        });
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (turnedAround() == shows) return;
                if (!HevalSettings.setEnabled(only.id, shows)) {
                    activity.toast("Could not save the change");
                    return;
                }
                undo = null;
                activity.pickerChanged();
                adapter.load(HevalSettings.options(feature.id));
                adapter.filter(query());
                update();
                updateEmpty();
                view.announceForAccessibility(title + ". " + summary.getText());
            }
        });
        return button;
    }

    private boolean turnedAround() {
        return only != null && HevalSettings.isChosen(only.id);
    }

    private void showWay(Button button, boolean chosen) {
        button.setTextColor(chosen ? palette.onAccent : palette.accent);
        button.setBackground(chosen ? views.interactive(palette.accent, 0, 12, palette.outline)
                : views.interactive(palette.surface, palette.outline, 12, palette.accent));
    }

    /** What a checked or unchecked item is called: "Hidden", or "Marked" for a list of marked matches. */
    private String stateWord(boolean picked) {
        if (turnedAround()) return picked ? "Shown" : "Hidden";
        boolean marks = HevalControlsActivity.pickedWord(feature).equals("marked");
        return picked ? (marks ? "Marked" : "Hidden") : (marks ? "Not marked" : "Shown");
    }

    private void clearOrUndo(View view) {
        if (undo != null) {
            Set<String> previous = undo;
            undo = null;
            if (!HevalSettings.setHidden(feature.id, previous)) activity.toast("Could not save the change");
            view.announceForAccessibility("Restored " + HevalControlsActivity.hiddenSummary(feature, HevalSettings.pickedHidden(feature.id).size()));
        } else {
            Set<String> current = new HashSet<>(HevalSettings.pickedHidden(feature.id));
            if (current.isEmpty()) return;
            if (HevalSettings.clearHidden(feature.id)) {
                undo = current;
                view.announceForAccessibility("All cleared. Undo clear is available.");
            } else {
                activity.toast("Could not save the change");
            }
        }
        activity.pickerChanged();
        adapter.notifyDataSetChanged();
        update();
    }

    /** Summary, inactive note and the Clear all / Undo clear button. */
    private void update() {
        int count = HevalSettings.pickedHidden(feature.id).size();
        summary.setText(HevalControlsActivity.hiddenSummary(feature, count));
        boolean around = turnedAround();
        if (only != null) {
            showWay(hidePicked, !around);
            showWay(showPicked, around);
            about.setText(around ? only.description : feature.description);
            activity.pickerTitle(around ? only.name : feature.name);
        }
        int others = only == null ? 0 : HevalSettings.pickedOtherWay(feature.id).size();
        kept.setText(others == 0 ? "" : "Your " + others + (around ? " hidden" : " shown") + (others == 1 ? " pick is" : " picks are")
                + " kept for \"" + (around ? hidePicked : showPicked).getText() + "\".");
        kept.setVisibility(others == 0 ? View.GONE : View.VISIBLE);
        String note = null;
        if (count > 0 && !HevalSettings.effectiveEnabled(feature.id)) {
            note = HevalSettings.isEngineFailed() ? "Settings are unavailable, so nothing is hidden right now."
                    : HevalSettings.isSafeMode() ? "Safe mode is on, so nothing is hidden right now. Your picks are kept."
                    : HevalSettings.isPaused() ? "Patches are paused, so nothing is hidden right now. Your picks are kept."
                    : HevalSettings.isShowingHidden() && HevalSettings.isMatchFilter(feature)
                            ? "Hidden matches are shown for now, so nothing is hidden. Your picks are kept."
                    : "Another feature this list needs is off, so nothing is hidden right now.";
        }
        inactiveNote.setText(note == null ? "" : note);
        inactiveNote.setVisibility(note == null ? View.GONE : View.VISIBLE);
        clear.setText(undo != null ? "Undo clear" : "Clear all");
        clear.setEnabled(undo != null || count > 0);
    }

    private void updateEmpty() {
        boolean none = adapter.getCount() == 0;
        if (none) {
            empty.setText(adapter.total() == 0
                    ? "Nothing to pick yet. Items appear here after the app has shown them."
                    : "No matches.");
        }
        empty.setVisibility(none ? View.VISIBLE : View.GONE);
        list.setVisibility(none ? View.GONE : View.VISIBLE);
    }

    // -------------------------------------------------------------------------------------------
    // Options
    // -------------------------------------------------------------------------------------------

    static final class Option {
        final String key, label, folded;
        /** Drawn before the label (an emoji flag), or null. Not searched, sorted on or spoken. */
        final String icon;
        /** Shown in place of {@link #icon} once loaded (OptionImageLoader), or null. Never spoken. */
        final String imageUrl;
        /** The option's group, {@link OptionTree#UNSORTED} when no list gave it one. */
        final String group;

        /** Where its country stands in football ({@link Continents#place}), 0 in a list that goes by name only. */
        final int place;

        Option(String key, String label, String icon, String imageUrl, String group) {
            this(key, label, icon, imageUrl, group, 0);
        }

        Option(String key, String label, String icon, String imageUrl, String group, int place) {
            this.key = key;
            this.place = place;
            this.group = group == null ? OptionTree.UNSORTED : group;
            this.label = label;
            this.icon = icon;
            this.imageUrl = imageUrl;
            this.folded = fold(label) + "\n" + (key == null ? "" : fold(key));
        }
    }

    /** Lower case without accents, so "cote" finds "Côte d'Ivoire". */
    static String fold(String text) {
        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFD);
        StringBuilder out = new StringBuilder(decomposed.length());
        for (int i = 0; i < decomposed.length(); i++) {
            char c = decomposed.charAt(i);
            int type = Character.getType(c);
            if (type == Character.NON_SPACING_MARK || type == Character.ENCLOSING_MARK) continue;
            out.append(c);
        }
        return out.toString().toLowerCase(Locale.ROOT);
    }

    private final class OptionAdapter extends BaseAdapter {
        private final List<Option> all = new ArrayList<>();
        private List<OptionTree.Row> visible = new ArrayList<>();
        /** Whether any option has a group: then the list is a tree. */
        private boolean tree;
        /**
         * The items picked when the list was opened, shown first. Not updated by a tap: a row that jumps away
         * under the finger is worse than one that stays where it was until the list is opened again.
         */
        private Set<String> first = new HashSet<>();
        /** Whether any option has an icon: then every row keeps an icon column, so labels line up. */
        private boolean icons;

        void load(Map<String, String> options) {
            all.clear();
            first = new HashSet<>(HevalSettings.pickedHidden(feature.id));
            icons = false;
            tree = false;
            Map<String, Integer> places = new HashMap<>();
            for (Map.Entry<String, String> entry : options.entrySet()) {
                String icon = HevalSettings.optionIcon(feature.id, entry.getKey());
                String imageUrl = HevalSettings.optionImageUrl(feature.id, entry.getKey());
                if (icon != null || imageUrl != null) icons = true;
                String key = entry.getKey();
                boolean whole = key.startsWith(HevalSettings.GROUP_KEY);
                String group = whole ? key.substring(HevalSettings.GROUP_KEY.length()) : HevalSettings.optionGroup(feature.id, key, entry.getValue());
                if (group != null) tree = true;
                int place = 0;
                if (!whole && Continents.isRanked(group)) {
                    // "England \u00b7 Premier League" of a competition, "England" of a country.
                    int end = entry.getValue().indexOf(" \u00b7 ");
                    String country = end < 0 ? entry.getValue() : entry.getValue().substring(0, end);
                    Integer known = places.get(country);
                    place = known != null ? known : Continents.place(country);
                    places.put(country, place);
                }
                all.add(new Option(key, entry.getValue(), icon, imageUrl, group, place));
            }
            final Collator collator = Collator.getInstance();
            collator.setStrength(Collator.SECONDARY);
            Collections.sort(all, new Comparator<Option>() {
                @Override
                public int compare(Option a, Option b) {
                    if (a.place != b.place) return a.place < b.place ? -1 : 1;
                    int byLabel = collator.compare(a.label, b.label);
                    return byLabel != 0 ? byLabel : a.key.compareTo(b.key);
                }
            });
        }

        void filter(String query) {
            String needle = fold(query.trim());
            this.needle = needle;
            List<OptionTree.Row> rows = new ArrayList<>();
            List<Option> rest = new ArrayList<>();
            for (Option option : all) {
                if (!needle.isEmpty() && !tree) {
                    if (option.folded.contains(needle)) rows.add(OptionTree.Row.item(option, 0));
                    continue;
                }
                boolean pick = needle.isEmpty() && first.contains(option.key);
                if (pick) rows.add(OptionTree.Row.item(option, 0));
                // The tree holds the picks too, so its groups are complete; a whole group has its own row there.
                if (tree ? !option.key.startsWith(HevalSettings.GROUP_KEY) : !pick) rest.add(option);
            }
            if (!rows.isEmpty() && needle.isEmpty()) {
                rows.add(0, OptionTree.Row.heading("Your picks"));
                if (!rest.isEmpty()) rows.add(OptionTree.Row.heading(tree ? "Everything" : "Everything else"));
            }
            if (tree) rows.addAll(needle.isEmpty() ? OptionTree.browse(feature.id, rest, open()) : OptionTree.search(feature.id, rest, needle));
            else for (Option option : rest) rows.add(OptionTree.Row.item(option, 0));
            visible = rows;
            notifyDataSetChanged();
        }

        private String needle = "";

        /** The groups of this list that are folded open; kept while the app runs, so a rotation does not close them. */
        private Set<String> open() {
            Set<String> open = OPEN.get(feature.id);
            if (open == null) {
                open = new HashSet<>();
                OPEN.put(feature.id, open);
            }
            return open;
        }

        /** Opens or closes the group at {@code position}; false when there is none. */
        boolean openOrClose(int position, View view) {
            OptionTree.Row row = position >= 0 && position < visible.size() ? visible.get(position) : null;
            if (row == null || row.type != OptionTree.GROUP) return false;
            OptionTree.toggle(open(), row);
            filter(needle);
            view.announceForAccessibility(row.title + (row.open ? ", closed" : ", open"));
            return true;
        }

        /** Whether {@code option} is hidden because its whole group is picked. */
        private boolean byGroup(Option option, Set<String> picked) {
            return !option.key.startsWith(HevalSettings.GROUP_KEY) && !option.group.isEmpty()
                    && picked.contains(HevalSettings.groupKey(option.group));
        }

        /** "24, 3 hidden" for a group. */
        private String groupState(String group) {
            Set<String> picked = HevalSettings.pickedHidden(feature.id);
            int total = 0, hidden = 0;
            for (Option option : all) {
                if (option.key.startsWith(HevalSettings.GROUP_KEY) || !OptionTree.in(option, group)) continue;
                total++;
                if (picked.contains(option.key) || byGroup(option, picked)) hidden++;
            }
            if (picked.contains(HevalSettings.groupKey(group))) return "All " + stateWord(true).toLowerCase(Locale.ROOT);
            return total + (hidden == 0 ? "" : " \u00b7 " + hidden + " " + stateWord(true).toLowerCase(Locale.ROOT));
        }

        @Override
        public boolean areAllItemsEnabled() {
            return false;
        }

        @Override
        public boolean isEnabled(int position) {
            OptionTree.Row row = position >= 0 && position < visible.size() ? visible.get(position) : null;
            if (row == null || row.type == OptionTree.HEADING) return false;
            return row.type == OptionTree.GROUP || !byGroup(row.option, HevalSettings.pickedHidden(feature.id));
        }

        @Override
        public int getViewTypeCount() {
            return 3;
        }

        @Override
        public int getItemViewType(int position) {
            return visible.get(position).type;
        }

        int total() {
            return all.size();
        }

        @Override
        public int getCount() {
            return visible.size();
        }

        @Override
        public Option getItem(int position) {
            // A heading and a group are not items.
            return position >= 0 && position < visible.size() ? visible.get(position).option : null;
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            OptionTree.Row row = visible.get(position);
            if (row.type == OptionTree.GROUP) {
                GroupHolder holder = convertView == null ? null : (GroupHolder) convertView.getTag();
                if (holder == null) holder = new GroupHolder();
                holder.bind(row, groupState(row.group));
                return holder.row;
            }
            Option option = row.option;
            if (option == null) {
                TextView heading = convertView instanceof TextView ? (TextView) convertView : views.text("", 14, palette.accent, true);
                heading.setPaddingRelative(views.dp(16), views.dp(16), views.dp(16), views.dp(8));
                Views.markHeading(heading);
                heading.setText(row.title);
                return heading;
            }
            Holder holder = convertView == null ? null : (Holder) convertView.getTag();
            if (holder == null) holder = new Holder();
            Set<String> picked = HevalSettings.pickedHidden(feature.id);
            boolean byGroup = byGroup(option, picked), hidden = byGroup || picked.contains(option.key);
            holder.row.setPaddingRelative(views.dp(16 + INDENT * row.depth), views.dp(4), views.dp(8), views.dp(4));
            holder.row.setAlpha(byGroup ? 0.5f : 1f);
            holder.option = option;
            holder.hidden = hidden;
            holder.label.setText(option.label);
            holder.icon.setText(option.icon == null ? "" : option.icon);
            // The row that picks a whole group stands above its items without an icon.
            boolean showIcon = icons && !(row.depth > 0 && option.key.startsWith(HevalSettings.GROUP_KEY));
            // No icon column at all when the list has none (the original look). The text icon shows
            // at once; the image, if any, replaces it once loaded and the text stays on a failure.
            holder.iconColumn.setVisibility(showIcon ? View.VISIBLE : View.GONE);
            OptionImageLoader.bind(holder.image, holder.icon, showIcon ? option.imageUrl : null, holder.imageSize);
            holder.check.setChecked(hidden);
            if (Build.VERSION.SDK_INT >= 30) {
                holder.row.setContentDescription(option.label);
                Api30.stateDescription(holder.row, stateWord(hidden));
            } else {
                holder.row.setContentDescription(option.label + ". " + stateWord(hidden));
            }
            return holder.row;
        }
    }

    /** How far a row moves in per level of the tree. */
    private static final int INDENT = 12;
    /** The open groups per list, for as long as the app runs. */
    private static final Map<String, Set<String>> OPEN = new HashMap<>();

    /** A group of the tree: its icon, name and state, and an arrow that shows whether it is open. */
    private final class GroupHolder {
        final LinearLayout row = views.row();
        final ImageView icon = new ImageView(activity);
        final TextView label = views.text("", 16, palette.text, true);
        final TextView state = views.text("", 14, palette.muted, false);
        final ImageView arrow = new ImageView(activity);

        GroupHolder() {
            row.setMinimumHeight(views.dp(56));
            row.setBackground(views.shape(palette.surface, 0, 5));
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(views.dp(24), views.dp(24));
            iconParams.setMarginEnd(views.dp(16));
            row.addView(icon, iconParams);
            row.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            row.addView(state);
            LinearLayout.LayoutParams arrowParams = new LinearLayout.LayoutParams(views.dp(24), views.dp(24));
            arrowParams.setMarginStart(views.dp(8));
            arrow.setImageDrawable(Icons.of(Icons.CHEVRON, palette.muted, views.dp(24)));
            row.addView(arrow, arrowParams);
            row.setTag(this);
        }

        void bind(OptionTree.Row group, String text) {
            row.setPaddingRelative(views.dp(16 + INDENT * group.depth), views.dp(4), views.dp(16), views.dp(4));
            HevalSettings.OptionGroupProvider provider = HevalSettings.optionGroupProvider(feature.id);
            String name = group.group.isEmpty() ? null : provider.groupIcon(group.group);
            icon.setVisibility(name == null ? View.GONE : View.VISIBLE);
            icon.setImageDrawable(name == null ? null : OptionIcons.of(activity, name, palette.text, views.dp(24)));
            label.setText(group.title);
            state.setText(text);
            arrow.setRotation(group.open ? 270 : 90);
            row.setContentDescription(group.title + ", " + text + (group.open ? ", open" : ", closed"));
        }
    }

    /**
     * One checklist row: an optional icon (text, or an image over it once loaded), the label and a
     * checkbox that only shows the state (the row is the target). The row is spoken by its content
     * description, so neither the icon nor the image is read.
     */
    private final class Holder {
        final LinearLayout row = views.row();
        final FrameLayout iconColumn = new FrameLayout(activity);
        final TextView icon = views.text("", 20, palette.text, false);
        final ImageView image = new ImageView(activity);
        final int imageSize = views.dp(32);
        final TextView label = views.text("", 16, palette.text, false);
        final CheckBox check = new CheckBox(activity);
        Option option;
        boolean hidden;

        Holder() {
            row.setMinimumHeight(views.dp(56));
            row.setBackground(views.shape(palette.surface, 0, 5));
            row.setPaddingRelative(views.dp(16), views.dp(4), views.dp(8), views.dp(4));
            // A fixed-width column, so the labels line up whatever the icon's width.
            icon.setGravity(Gravity.CENTER);
            icon.setSingleLine(true);
            icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            iconColumn.addView(icon, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            image.setVisibility(View.GONE);
            iconColumn.addView(image, new FrameLayout.LayoutParams(imageSize, imageSize, Gravity.CENTER));
            iconColumn.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            iconColumn.setVisibility(View.GONE);
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(
                    views.dp(32), ViewGroup.LayoutParams.WRAP_CONTENT);
            iconParams.setMarginEnd(views.dp(12));
            row.addView(iconColumn, iconParams);
            row.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            check.setFocusable(false);
            check.setClickable(false);
            check.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            check.setButtonTintList(android.content.res.ColorStateList.valueOf(palette.accent));
            check.setMinWidth(views.dp(48));
            check.setMinHeight(views.dp(48));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMarginStart(views.dp(8));
            row.addView(check, params);
            row.setTag(this);
            row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
                @Override
                public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    // Spoken as a checkbox: "Spain, checked" means Spain is hidden.
                    info.setClassName(CheckBox.class.getName());
                    info.setCheckable(true);
                    info.setChecked(hidden);
                }
            });
        }
    }

    @TargetApi(30)
    private static final class Api30 {
        static void stateDescription(View view, String state) {
            view.setStateDescription(state);
        }
    }

    /**
     * Android's scroll handle takes every touch in a 48 dp strip along the edge, also while it is faded out, and the tick boxes
     * are in that strip: a tap on one did nothing (2026-12-27). Here it gets a touch only on itself while it shows.
     */
    private static final class PickList extends ListView implements AbsListView.OnScrollListener {
        /** How long the handle stays after a scroll. */
        private static final int SHOWN_MS = 1500;

        private final int handleWidth;
        private boolean handleShown;
        private boolean touched;
        private int scrollState = SCROLL_STATE_IDLE;
        private final Runnable fade = new Runnable() {
            @Override
            public void run() {
                if (touched) return; // a handle taken while the list still moves gets "idle" in the middle of its drag
                handleShown = false;
                setFastScrollEnabled(false);
            }
        };

        PickList(Context context, int handleWidth) {
            super(context);
            this.handleWidth = handleWidth;
            setVerticalScrollBarEnabled(false);
            setOnScrollListener(this);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                touched = true;
                float fromEdge = getLayoutDirection() == LAYOUT_DIRECTION_RTL ? event.getX() : getWidth() - event.getX();
                if (!handleShown || fromEdge > handleWidth) setFastScrollEnabled(false);
            }
            boolean handled = super.dispatchTouchEvent(event);
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                touched = false;
                if (scrollState == SCROLL_STATE_IDLE) {
                    removeCallbacks(fade);
                    postDelayed(fade, SHOWN_MS);
                }
            }
            return handled;
        }

        @Override
        public void onScrollStateChanged(AbsListView view, int state) {
            scrollState = state;
            removeCallbacks(fade);
            if (state == SCROLL_STATE_IDLE) {
                postDelayed(fade, SHOWN_MS);
            } else {
                handleShown = true;
                setFastScrollEnabled(true);
            }
        }

        @Override
        public void onScroll(AbsListView view, int first, int visible, int total) {
        }
    }
}
