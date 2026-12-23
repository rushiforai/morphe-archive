/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.settings;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import app.hushtumblr.extension.shared.settings.Setting;
import app.hushtumblr.extension.tumblr.timeline.PostRules;

/** Adds one phrase to the hidden words from outside the settings screen, and takes it back out. */
public final class HiddenWords {
    private HiddenWords() {}

    /** The list as it was before a phrase went in, and as it was saved. */
    public static final class Added {
        final String before, after, phrase;

        Added(String before, String after, String phrase) {
            this.before = before;
            this.after = after;
            this.phrase = phrase;
        }
    }

    /** What [phrase] is saved as, or null when the list couldn't hold it as one entry. */
    @Nullable
    public static String entry(@Nullable String phrase) {
        if (phrase == null) return null;
        String trimmed = phrase.trim();
        while (trimmed.startsWith("#")) trimmed = trimmed.substring(1).trim();
        return PostRules.parseWords(trimmed).size() == 1 && !trimmed.matches("(?s).*" + PostRules.LIST_BREAKS + ".*") ? trimmed : null;
    }

    /** Whether the saved list has [phrase], in any case. */
    public static boolean has(String phrase) {
        return PostRules.parseWords(TextSettings.HIDDEN_WORDS.savedValue()).containsAll(PostRules.parseWords(phrase));
    }

    /** Puts [phrase] on a line of its own at the end. Null when the list was already full or couldn't be saved. */
    @Nullable
    public static Added add(String phrase) {
        synchronized (Setting.class) {
            String before = TextSettings.HIDDEN_WORDS.savedValue();
            String kept = before.trim();
            String after = kept.isEmpty() ? phrase : kept + "\n" + phrase;
            return save(after) ? new Added(before, after, phrase) : null;
        }
    }

    /** Puts the list back, or takes out only the phrase when the list was edited since. */
    public static boolean undo(Added added) {
        synchronized (Setting.class) {
            String now = TextSettings.HIDDEN_WORDS.savedValue();
            return save(now.equals(added.after) ? added.before : without(now, added.phrase));
        }
    }

    /** [list] with every entry that reads the same as [phrase] taken out, and its other lines as they were typed. */
    static String without(String list, String phrase) {
        List<String> gone = PostRules.parseWords(phrase);
        List<String> lines = new ArrayList<>();
        for (String line : list.split("\\r?\\n|\\r", -1)) {
            List<String> kept = new ArrayList<>();
            boolean changed = false;
            for (String word : line.split(PostRules.LIST_BREAKS, -1)) {
                if (PostRules.parseWords(word).equals(gone)) changed = true;
                else kept.add(changed && kept.isEmpty() ? word.trim() : word);
            }
            if (!changed) lines.add(line);
            else if (!kept.isEmpty()) lines.add(String.join(",", kept));
        }
        return String.join("\n", lines);
    }

    private static boolean save(String list) {
        try {
            return SettingsBackup.saveText(TextSettings.HIDDEN_WORDS, list);
        } catch (SettingsBackup.Rejected full) {
            return false;
        }
    }
}
