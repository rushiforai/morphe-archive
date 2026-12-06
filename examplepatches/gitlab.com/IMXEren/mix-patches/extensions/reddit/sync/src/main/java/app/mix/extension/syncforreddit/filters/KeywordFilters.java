/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.filters;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

import org.json.JSONObject;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import app.mix.extension.syncforreddit.settings.MorpheSettings;
import app.mix.extension.syncforreddit.settings.SyncPreferences;
import app.morphe.extension.shared.Utils;

/**
 * Matching for Sync's keyword filters. A keyword is plain text found anywhere in the title, as in Sync,
 * or in quotes a whole word or phrase, or between slashes a regular expression. With loose matching,
 * words also match across spaces, hyphens, dots and underscores, and accented or styled letters match
 * their plain ones.
 */
@SuppressWarnings("unused")
public final class KeywordFilters {
    private static final String STORE = "mix_keyword_filters";
    private static final String OFF_KEY = "off";
    private static final String LOOSE_KEY = "morphe_keyword_filters_loose";
    private static final String TEXT_KEY = "morphe_keyword_filters_text";
    private static final int FLAGS = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
    private static final Pattern MARKS = Pattern.compile("\\p{M}+");
    private static final String SEPARATORS = "[\\s\\-._]*";
    private static final String NOT_AFTER_WORD = "(?<![\\p{L}\\p{N}])";
    private static final String NOT_BEFORE_WORD = "(?![\\p{L}\\p{N}])";

    private static volatile String parsed;
    private static volatile List<Pattern> patterns = List.of();

    private KeywordFilters() {
    }

    private static SharedPreferences store() {
        return Utils.getContext().getSharedPreferences(STORE, Context.MODE_PRIVATE);
    }

    /** The keywords that are turned off, kept in Sync's list so they can be turned back on. */
    static Set<String> off() {
        return new HashSet<>(store().getStringSet(OFF_KEY, Set.of()));
    }

    static void setOn(String keyword, boolean on) {
        Set<String> off = off();
        if (on) off.remove(keyword);
        else off.add(keyword);
        store().edit().putStringSet(OFF_KEY, off).apply();
    }

    private static boolean setting(String key) {
        return MorpheSettings.withDefaults(SyncPreferences.active()).getBoolean(key, false);
    }

    /**
     * Called before Sync saves a new filter. Several lines are added one by one, and an invalid regular
     * expression is refused. False when Sync should not save [text] itself.
     */
    public static boolean accepts(Object fragment, int mode, String text) {
        if (text.indexOf('\n') < 0) {
            if (valid(mode, text)) return true;
            Toast.makeText(Utils.getContext(), "Invalid regular expression", Toast.LENGTH_SHORT).show();
            return false;
        }
        int invalid = 0;
        for (String line : text.split("\n")) {
            line = line.trim();
            if (line.isEmpty()) continue;
            if (valid(mode, line)) FilterList.addNative(fragment, line);
            else invalid++;
        }
        if (invalid > 0) {
            Toast.makeText(Utils.getContext(), "Skipped " + invalid + " invalid regular expressions",
                    Toast.LENGTH_SHORT).show();
        }
        return false;
    }

    private static boolean valid(int mode, String keyword) {
        if (mode != FilterList.KEYWORDS) return true;
        try {
            compile(keyword.trim(), false);
            return true;
        } catch (PatternSyntaxException error) {
            return false;
        }
    }

    private static Pattern compile(String keyword, boolean loose) {
        int last = keyword.length() - 1;
        if (last > 1 && keyword.charAt(0) == '/' && keyword.charAt(last) == '/') {
            return Pattern.compile(keyword.substring(1, last), FLAGS);
        }
        boolean whole = last > 1 && keyword.charAt(0) == '"' && keyword.charAt(last) == '"';
        String text = whole ? keyword.substring(1, last) : keyword;
        String body = loose ? spaced(fold(text)) : Pattern.quote(text);
        return Pattern.compile(whole ? NOT_AFTER_WORD + body + NOT_BEFORE_WORD : body, FLAGS);
    }

    /** The letters and digits of [text], each allowed to be followed by separators. */
    private static String spaced(String text) {
        StringBuilder pattern = new StringBuilder();
        for (int i = 0; i < text.length(); ) {
            int c = text.codePointAt(i);
            i += Character.charCount(c);
            if (Character.isWhitespace(c)) continue;
            if (pattern.length() > 0) pattern.append(SEPARATORS);
            pattern.append(Pattern.quote(new String(Character.toChars(c))));
        }
        return pattern.toString();
    }

    /** Accented and styled letters as their plain ones. */
    private static String fold(String text) {
        return MARKS.matcher(Normalizer.normalize(text, Normalizer.Form.NFKD)).replaceAll("");
    }

    private static List<Pattern> patterns(List<String> keywords, Set<String> off, boolean loose) {
        String key = keywords + "\u0000" + off + "\u0000" + loose;
        if (key.equals(parsed)) return patterns;
        List<Pattern> compiled = new ArrayList<>();
        for (String keyword : keywords) {
            if (off.contains(keyword)) continue;
            try {
                compiled.add(compile(keyword, loose));
            } catch (PatternSyntaxException ignored) {
                // Possible with keywords added before this patch. The add dialog refuses invalid ones.
            }
        }
        patterns = compiled;
        parsed = key;
        return compiled;
    }

    /** Replaces Sync's "title contains keyword" check. [keywords] is Sync's keyword list. */
    public static boolean excludes(String title, JSONObject post, List<String> keywords) {
        if (keywords.isEmpty()) return false;
        boolean loose = setting(LOOSE_KEY);
        List<Pattern> active = patterns(keywords, off(), loose);
        if (active.isEmpty()) return false;
        return matches(active, title, loose)
                || setting(TEXT_KEY) && matches(active, post.optString("selftext"), loose);
    }

    private static boolean matches(List<Pattern> patterns, String text, boolean loose) {
        if (text == null || text.isEmpty()) return false;
        if (loose) text = fold(text);
        for (Pattern pattern : patterns) {
            if (pattern.matcher(text).find()) return true;
        }
        return false;
    }
}
