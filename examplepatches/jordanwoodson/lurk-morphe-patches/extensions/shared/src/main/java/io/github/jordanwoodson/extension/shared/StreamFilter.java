package io.github.jordanwoodson.extension.shared;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Hide streams, shared by the apps: whether a live stream or video in a list is one the Lurk settings hide, by its
 * channel, its category or a word in its title or tags. The apps read those from their own models and leave the
 * item out.
 */
public final class StreamFilter {
    public static final String KEY = "stream_filter";
    public static final String CHANNELS = "stream_blocked_channels";
    public static final String CATEGORIES = "stream_blocked_categories";
    public static final String WORDS = "stream_blocked_words";

    private static volatile Lists lists;

    private StreamFilter() {
    }

    /** The settings, parsed. Immutable. */
    private static final class Lists {
        final Set<String> channels;
        final Set<String> categories;
        final Pattern words;
        /** {@link Settings#changes()} when they were read; -1 when changes can't be watched. */
        final long changes;

        Lists(long changes) {
            this.changes = changes;
            channels = names(Settings.getText(CHANNELS), true);
            categories = names(Settings.getText(CATEGORIES), false);
            words = ChatFilter.wordsPattern(ChatFilter.entries(Settings.getText(WORDS)));
        }

        boolean empty() {
            return channels.isEmpty() && categories.isEmpty() && words == null;
        }
    }

    private static Set<String> names(String list, boolean channels) {
        Set<String> names = new HashSet<>();
        for (String entry : ChatFilter.entries(list)) {
            while (channels && entry.startsWith("@")) entry = entry.substring(1);
            String name = normal(entry);
            if (!name.isEmpty()) names.add(name);
        }
        return names;
    }

    private static String normal(String name) {
        return name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
    }

    private static Lists lists() {
        long changes = Settings.changes();
        Lists current = lists;
        if (current == null || changes < 0 || current.changes != changes) {
            current = new Lists(changes);
            lists = current;
        }
        return current;
    }

    /** Whether Hide streams is on and has something to hide. Cheap enough to ask for every list. */
    public static boolean active() {
        return Settings.isEnabled(KEY) && !lists().empty();
    }

    /**
     * Whether to leave this item out of a list. Every argument can be null when the app's model doesn't have it.
     *
     * @param login    the channel's name as in its address (twitch.tv/name, kick.com/name, rumble.com/c/name)
     * @param name     the channel's name as shown
     * @param category the game or category as shown
     * @param title    the stream's or video's title
     * @param tags     its tags, as shown
     */
    public static boolean hides(String login, String name, String category, String title, List<String> tags) {
        if (!Settings.isEnabled(KEY)) return false;
        Lists current = lists();
        if (current.empty()) return false;
        if (!current.channels.isEmpty()
                && (current.channels.contains(normal(login)) || current.channels.contains(normal(name)))) {
            return true;
        }
        if (!current.categories.isEmpty() && current.categories.contains(normal(category))) return true;
        if (current.words == null) return false;
        if (title != null && current.words.matcher(title).find()) return true;
        if (tags != null) {
            for (String tag : tags) {
                if (tag != null && current.words.matcher(tag).find()) return true;
            }
        }
        return false;
    }
}
