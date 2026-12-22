package app.tweakbox.extension.reddit;

import android.util.Log;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Opens {@link SubredditPicker} for the Subreddit and Author dropdowns we add to Search instead of Reddit's
 * text-only choice sheet, which takes one name. Reddit still owns the button, its text and the search: the chosen
 * names are put behind the dropdown's first choice, which is then sent as the event Reddit's own sheet sends.
 */
public final class SearchDropdowns {
    private static final String LOG_TAG = "TweakboxRecover";
    private static final int MAX_BOUND = 16;

    /** One row of the host's dropdown: its label, behaviour id and selected flag. */
    static final class Option {
        final String label, behavior;
        final boolean selected;

        Option(String label, String behavior, boolean selected) {
            this.label = label == null ? "" : label;
            this.behavior = behavior == null ? "" : behavior;
            this.selected = selected;
        }
    }

    /** The names a dropdown offers, and the behaviour of its first choice, which stands for all of them. */
    static final class Choices {
        final int axis;
        final List<String> names = new ArrayList<>();
        final String all;

        Choices(int axis, String all) {
            this.axis = axis;
            this.all = all;
        }
    }

    private static final Map<String, WeakReference<Object>> consumers = Collections.synchronizedMap(
            new LinkedHashMap<String, WeakReference<Object>>(16, 0.75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, WeakReference<Object>> eldest) {
                    return size() > MAX_BOUND;
                }
            });

    private SearchDropdowns() {}

    /** Pure: the names of our Subreddit or Author dropdown, or null for any other dropdown. */
    static Choices choices(List<Option> options) {
        if (options == null || options.size() < 2) return null;
        String first = options.get(0).behavior;
        int axis = first.startsWith(behavior(PersonalFilters.COMMUNITY_AXIS)) ? PersonalFilters.COMMUNITY_AXIS
                : first.startsWith(behavior(PersonalFilters.AUTHOR_AXIS)) ? PersonalFilters.AUTHOR_AXIS : -1;
        if (axis < 0) return null;
        Choices choices = new Choices(axis, first);
        String prefix = axis == PersonalFilters.COMMUNITY_AXIS ? "r/" : "u/";
        for (int i = 1; i < options.size(); i++) {
            Option option = options.get(i);
            if (!option.behavior.startsWith(behavior(axis))) return null;
            if (option.label.indexOf('\u201c') >= 0) continue; // A chosen part, which the picker lists itself.
            String name = option.label.startsWith(prefix) ? option.label.substring(2) : option.label;
            if (!name.isEmpty() && !choices.names.contains(name)) choices.names.add(name);
        }
        return choices;
    }

    private static boolean on() { return ExtraFeatures.read(ExtraFeatures.FEED_FILTERS) || SearchFilters.enabled(); }

    static String behavior(int axis) { return PersonalFilters.OPTION + axis + "_"; }

    /** Called when Reddit builds the choice sheet of a dropdown, to learn where its events go. */
    public static void bind(Object viewState, Object sheet, Object consumer) {
        try {
            String id = stateId(viewState);
            if (id != null && consumer != null && on()) {
                consumers.put(id, new WeakReference<>(consumer));
            }
        } catch (RuntimeException | LinkageError failed) {
            Log.w(LOG_TAG, "Dropdown unavailable", failed);
        }
    }

    /** Called when a dropdown button is tapped. True when the picker replaces Reddit's sheet. */
    public static boolean open(Object viewState, boolean disabled) {
        if (disabled || viewState == null || !on()) return false;
        try {
            String id = stateId(viewState);
            WeakReference<Object> ref = consumers.get(id);
            Object consumer = ref == null ? null : ref.get();
            if (consumer == null) {
                if (ref != null) consumers.remove(id);
                return false;
            }
            if (!FeedCalendar.available()) return false;
            List<Option> options = new ArrayList<>();
            for (Object item : stateItems(viewState)) {
                options.add(new Option(itemText(item), itemBehavior(item), itemSelected(item)));
            }
            Choices choices = choices(options);
            PersonalFilters.Bar bar = choices == null ? null : PersonalFilters.barOf(choices.all);
            if (bar == null || choices.names.isEmpty() && bar.chosen(choices.axis).isEmpty()) return false;
            String type = stateType(viewState);
            SubredditPicker.showMany(choices.axis == PersonalFilters.COMMUNITY_AXIS ? SubredditPicker.Kind.COMMUNITY
                    : SubredditPicker.Kind.AUTHOR, choices.names, bar.chosen(choices.axis), bar.open, picked -> {
                if (!bar.prepare(choices.axis, picked)) return;
                try {
                    dispatch(consumer, type, id, choices.all);
                } catch (RuntimeException | LinkageError failed) {
                    Log.w(LOG_TAG, "Dropdown choice unavailable", failed);
                }
            });
            return true;
        } catch (RuntimeException | LinkageError failed) {
            Log.w(LOG_TAG, "Dropdown unavailable", failed);
            return false;
        }
    }

    // Replaced at patch time with reads of the host's dropdown state and its item-clicked event.
    private static String stateId(Object state) { throw new IllegalStateException(); }
    private static String stateType(Object state) { throw new IllegalStateException(); }
    private static List<?> stateItems(Object state) { throw new IllegalStateException(); }
    private static String itemText(Object item) { throw new IllegalStateException(); }
    private static String itemBehavior(Object item) { throw new IllegalStateException(); }
    private static boolean itemSelected(Object item) { throw new IllegalStateException(); }
    private static void dispatch(Object consumer, String type, String id, String behavior) {
        throw new IllegalStateException();
    }
}
