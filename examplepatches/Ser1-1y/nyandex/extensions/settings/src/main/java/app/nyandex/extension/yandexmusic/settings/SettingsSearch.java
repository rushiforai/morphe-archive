/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.extension.yandexmusic.settings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The search of the settings page: the list of settings the page shows and the matching.
 * Plain Java, so it is tested on the JVM (SettingsSearchTest).
 *
 * <p>A setting matches when every word of the query is in its title or its summary. Case does
 * not matter, and «ё» equals «е». The page adds only the settings it shows, so a setting of a
 * patch that is not applied is never found.
 *
 * @param <T> what a result leads to: the view of the setting on the page.
 */
final class SettingsSearch<T> {

    /** One setting, section or button of the page. */
    static final class Item<T> {
        /** Where a tap on the result leads. */
        final T target;
        /** The section the setting is in, shown with the result. */
        final String section;
        private String title = "";
        private String summary = "";
        private String titleKey = "";
        private String summaryKey = "";
        private boolean hidden;

        Item(String section, String title, String summary, T target) {
            this.section = section == null ? "" : section;
            this.target = target;
            setTitle(title);
            setSummary(summary);
        }

        String title() {
            return title;
        }

        /** The text under the title; empty when there is none. */
        String summary() {
            return summary;
        }

        void setTitle(String text) {
            title = text == null ? "" : text;
            titleKey = fold(title);
        }

        void setSummary(String text) {
            summary = text == null ? "" : text;
            summaryKey = fold(summary);
        }

        /** A hidden setting is not found. */
        void setHidden(boolean hidden) {
            this.hidden = hidden;
        }
    }

    private final List<Item<T>> items = new ArrayList<>();

    Item<T> add(String section, String title, String summary, T target) {
        Item<T> item = new Item<>(section, title, summary, target);
        items.add(item);
        return item;
    }

    List<Item<T>> items() {
        return items;
    }

    void clear() {
        items.clear();
    }

    /**
     * The settings that match the query: first those with every word in the title, then the rest,
     * each group in page order. An empty query finds nothing.
     */
    List<Item<T>> find(String query) {
        String[] words = words(query);
        List<Item<T>> byTitle = new ArrayList<>();
        List<Item<T>> bySummary = new ArrayList<>();
        if (words.length == 0) return byTitle;
        for (Item<T> item : items) {
            if (item.hidden || item.title.isEmpty()) continue;
            boolean inTitle = true;
            boolean found = true;
            for (String word : words) {
                if (item.titleKey.contains(word)) continue;
                inTitle = false;
                if (!item.summaryKey.contains(word)) {
                    found = false;
                    break;
                }
            }
            if (found) (inTitle ? byTitle : bySummary).add(item);
        }
        byTitle.addAll(bySummary);
        return byTitle;
    }

    /**
     * The text as it is compared: lower case, «ё» as «е», any space as a plain space. The result
     * has the length of the text, so a position in it is the same position in the text.
     */
    static String fold(String text) {
        if (text == null) return "";
        char[] chars = text.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            char c = Character.toLowerCase(chars[i]);
            if (c == 'ё') {
                c = 'е';
            } else if (Character.isWhitespace(c) || Character.isSpaceChar(c)) {
                c = ' ';
            }
            chars[i] = c;
        }
        return new String(chars);
    }

    /** The words of a query, as they are compared; none for an empty query. */
    static String[] words(String query) {
        String folded = fold(query).trim();
        return folded.isEmpty() ? new String[0] : folded.split(" +");
    }

    /**
     * Where the words of the query are in the text, to mark them: start and end positions
     * (the end is not included), in order, with overlapping places joined.
     */
    static int[] ranges(String text, String query) {
        String folded = fold(text);
        List<int[]> found = new ArrayList<>();
        for (String word : words(query)) {
            for (int at = folded.indexOf(word); at >= 0; at = folded.indexOf(word, at + 1)) {
                found.add(new int[]{at, at + word.length()});
            }
        }
        found.sort((a, b) -> a[0] != b[0] ? Integer.compare(a[0], b[0]) : Integer.compare(a[1], b[1]));
        int[] ranges = new int[found.size() * 2];
        int count = 0;
        for (int[] range : found) {
            if (count > 0 && range[0] <= ranges[count - 1]) {
                ranges[count - 1] = Math.max(ranges[count - 1], range[1]);
            } else {
                ranges[count++] = range[0];
                ranges[count++] = range[1];
            }
        }
        return Arrays.copyOf(ranges, count);
    }
}
