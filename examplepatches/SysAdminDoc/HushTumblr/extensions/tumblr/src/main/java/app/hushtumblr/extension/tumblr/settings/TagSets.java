/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.settings;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.hushtumblr.extension.shared.settings.Setting;

/**
 * The tag sets Quick tags offers ({@link TextSettings#TAG_SETS}), one a line: a name, a colon and
 * the tags with commas between them. Tumblr splits tags at commas too, so none can hold one.
 */
public final class TagSets {
    /** Tumblr's own limits on a post's tags and on one tag's length. */
    static final int MOST_TAGS = 30, LONGEST_TAG = 140;
    private static final int LONGEST_NAME = 40;

    private TagSets() {}

    /** One set: what its button says and the tags it adds, none twice. */
    public static final class TagSet {
        public final String name;
        public final List<String> tags;

        TagSet(String name, List<String> tags) {
            this.name = name;
            this.tags = Collections.unmodifiableList(tags);
        }

        private String line() {
            return name + ": " + String.join(", ", tags);
        }
    }

    /** What came of {@link #add}: the set's name, whether it was there before, or neither when it couldn't be kept. */
    public static final class Added {
        @Nullable public final String name;
        public final boolean already;

        private Added(@Nullable String name, boolean already) {
            this.name = name;
            this.already = already;
        }
    }

    /** The saved sets in order, none while HushTumblr is paused. */
    public static List<TagSet> all() {
        return list(TextSettings.TAG_SETS.get());
    }

    /** The sets in [saved]. A line that isn't one is passed over. */
    static List<TagSet> list(@Nullable String saved) {
        List<TagSet> sets = new ArrayList<>();
        for (String line : lines(saved)) {
            TagSet set = read(line);
            if (set != null) sets.add(set);
        }
        return sets;
    }

    /** What the sets in [saved] are called, in order. */
    static List<String> names(@Nullable String saved) {
        List<String> names = new ArrayList<>();
        for (TagSet set : list(saved)) names.add(set.name);
        return names;
    }

    /** [saved] without the lines that aren't sets, spelled as {@link #validate} saves it. */
    static String readable(@Nullable String saved) {
        List<String> kept = new ArrayList<>();
        for (TagSet set : list(saved)) kept.add(set.line());
        return String.join("\n", kept);
    }

    /** [raw] as it's saved, or null when a line of it isn't a set. */
    @Nullable
    static String validate(@Nullable String raw) {
        if (raw == null) return null;
        List<String> kept = new ArrayList<>();
        for (String line : lines(raw)) {
            TagSet set = read(line);
            if (set == null) return null;
            kept.add(set.line());
        }
        return String.join("\n", kept);
    }

    /** What two spellings of a tag share when Tumblr takes them for the same one: no #, any case, any quote marks. */
    public static String key(String tag) {
        return clean(tag).replace('“', '"').replace('”', '"').toLowerCase(Locale.ROOT);
    }

    /** Keeps [tags] as a new set at the end, named after the first of them. A set with the same tags isn't added twice. */
    public static Added add(List<String> tags) {
        synchronized (Setting.class) {
            String before = TextSettings.TAG_SETS.savedValue();
            List<TagSet> sets = list(before);
            Set<String> wanted = keys(tags), names = new HashSet<>();
            for (TagSet set : sets) {
                if (keys(set.tags).equals(wanted)) return new Added(set.name, true);
                names.add(set.name.toLowerCase(Locale.ROOT));
            }
            if (tags.isEmpty()) return new Added(null, false);
            String first = shortened(clean(tags.get(0)).replace(':', ' ').replace('：', ' ').trim().replaceAll("\\s+", " "));
            if (first.isEmpty()) first = "1";
            String name = first;
            for (int next = 2; names.contains(name.toLowerCase(Locale.ROOT)); next++) name = first + " " + next;
            TagSet set = read(name + ":" + String.join(",", tags));
            if (set == null) return new Added(null, false);
            String kept = before.trim();
            try {
                boolean saved = SettingsBackup.saveText(TextSettings.TAG_SETS, kept.isEmpty() ? set.line() : kept + "\n" + set.line());
                return new Added(saved ? set.name : null, false);
            } catch (SettingsBackup.Rejected full) {
                return new Added(null, false);
            }
        }
    }

    private static Set<String> keys(List<String> tags) {
        Set<String> keys = new HashSet<>();
        for (String tag : tags) keys.add(key(tag));
        return keys;
    }

    private static List<String> lines(@Nullable String text) {
        List<String> lines = new ArrayList<>();
        if (text != null) for (String line : text.split("[\\n\\r]")) if (!line.trim().isEmpty()) lines.add(line.trim());
        return lines;
    }

    /** The set on [line], with the colon and commas of East Asian keyboards read as Tumblr's. */
    @Nullable
    private static TagSet read(String line) {
        String plain = line.replace('：', ':').replace('，', ',').replace('、', ',');
        int colon = plain.indexOf(':');
        if (colon < 1) return null;
        String name = plain.substring(0, colon).trim();
        if (name.isEmpty() || name.codePointCount(0, name.length()) > LONGEST_NAME + 5) return null;
        List<String> tags = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String part : plain.substring(colon + 1).split(",")) {
            String tag = clean(part);
            if (tag.length() > LONGEST_TAG) return null;
            if (!tag.isEmpty() && seen.add(key(tag))) tags.add(tag);
        }
        return tags.isEmpty() || tags.size() > MOST_TAGS ? null : new TagSet(name, tags);
    }

    private static String clean(String tag) {
        String trimmed = tag.trim();
        while (trimmed.startsWith("#")) trimmed = trimmed.substring(1).trim();
        return trimmed;
    }

    private static String shortened(String name) {
        if (name.codePointCount(0, name.length()) <= LONGEST_NAME) return name;
        return name.substring(0, name.offsetByCodePoints(0, LONGEST_NAME)).trim();
    }
}
