/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * Keyword filter for r/all posts. Each entry is a plain word or phrase matched as a whole word, ignoring case.
 * {@code word*} matches words that start with "word", and {@code /.../} is a regular expression.
 */
public final class KeywordFilter {
    private static final int FLAGS = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
    private static final String WORD_BEFORE = "(?<![\\p{L}\\p{N}_])";
    private static final String WORD_AFTER = "(?![\\p{L}\\p{N}_])";

    /** Entries in the order added, keyed by their lower-case form so "Cat" and "cat" are one entry. */
    private final Map<String, String> entries;
    private final List<Pattern> patterns;

    private KeywordFilter(Map<String, String> entries) {
        this.entries = entries;
        List<Pattern> compiled = new ArrayList<>();
        for (String e : entries.values()) {
            Pattern p = compile(e);
            if (p != null) compiled.add(p);
        }
        this.patterns = Collections.unmodifiableList(compiled);
    }

    /** One entry per line. Blank lines and repeats are dropped. */
    public static KeywordFilter parse(String stored) {
        Map<String, String> out = new LinkedHashMap<>();
        if (stored != null) {
            for (String line : stored.split("\n")) add(out, line);
        }
        return new KeywordFilter(out);
    }

    private static void add(Map<String, String> map, String raw) {
        String e = normalize(raw);
        if (e != null) map.putIfAbsent(e.toLowerCase(Locale.ROOT), e);
    }

    /** Trimmed entry with inner whitespace collapsed, or null if nothing is left. */
    public static String normalize(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (!(s.length() > 2 && s.startsWith("/") && s.endsWith("/"))) s = s.replaceAll("\\s+", " ");
        if (s.isEmpty() || "*".equals(s)) return null;
        return s;
    }

    /** The pattern of one entry, or null if it is an invalid regular expression. */
    public static Pattern compile(String entry) {
        String e = normalize(entry);
        if (e == null) return null;
        try {
            if (e.length() > 2 && e.startsWith("/") && e.endsWith("/")) {
                return Pattern.compile(e.substring(1, e.length() - 1), FLAGS);
            }
            boolean prefix = e.endsWith("*");
            String core = prefix ? e.substring(0, e.length() - 1).trim() : e;
            if (core.isEmpty()) return null;
            StringBuilder re = new StringBuilder();
            // A boundary only makes sense next to a letter or digit: "c++" can't end on a word boundary.
            if (isWordChar(core.codePointAt(0))) re.append(WORD_BEFORE);
            re.append(Pattern.quote(core));
            if (!prefix && isWordChar(core.codePointBefore(core.length()))) re.append(WORD_AFTER);
            return Pattern.compile(re.toString(), FLAGS);
        } catch (PatternSyntaxException ex) {
            return null;
        }
    }

    private static boolean isWordChar(int cp) {
        return Character.isLetterOrDigit(cp) || cp == '_';
    }

    /**
     * MorpheApp's filter format: one regular expression per line, ignoring case. Blank lines, repeats and invalid
     * expressions are skipped.
     */
    public static List<Pattern> compileRegexLines(String rules) {
        List<Pattern> out = new ArrayList<>();
        if (rules == null) return out;
        Set<String> seen = new LinkedHashSet<>();
        for (String line : rules.split("\n")) {
            line = line.trim();
            if (line.isEmpty() || !seen.add(line)) continue;
            try {
                out.add(Pattern.compile(line, FLAGS));
            } catch (PatternSyntaxException ignored) {
                // MorpheApp's editor doesn't save invalid rules, but imported settings can hold them.
            }
        }
        return out;
    }

    /** True when any pattern is found in any of the texts. */
    public static boolean matchesAny(List<Pattern> patterns, String... texts) {
        if (patterns == null || patterns.isEmpty()) return false;
        for (String text : texts) {
            if (text == null || text.isEmpty()) continue;
            for (Pattern p : patterns) {
                if (p.matcher(text).find()) return true;
            }
        }
        return false;
    }

    public boolean matches(String... texts) {
        return matchesAny(patterns, texts);
    }

    public boolean isEmpty() {
        return entries.isEmpty();
    }

    public List<String> entries() {
        return Collections.unmodifiableList(new ArrayList<>(entries.values()));
    }

    public boolean contains(String entry) {
        String e = normalize(entry);
        return e != null && entries.containsKey(e.toLowerCase(Locale.ROOT));
    }

    public KeywordFilter with(String entry) {
        if (normalize(entry) == null || contains(entry)) return this;
        Map<String, String> copy = new LinkedHashMap<>(entries);
        add(copy, entry);
        return new KeywordFilter(copy);
    }

    public KeywordFilter without(String entry) {
        if (!contains(entry)) return this;
        Map<String, String> copy = new LinkedHashMap<>(entries);
        copy.remove(normalize(entry).toLowerCase(Locale.ROOT));
        return new KeywordFilter(copy);
    }

    /** Stored form: one entry per line. */
    public String serialize() {
        return String.join("\n", entries.values());
    }

    /** Keywords filter every r/all listing except user profiles (custom feeds under /user/x/m/ are filtered). */
    public static boolean appliesToPath(String path) {
        if (path == null) return true;
        String p = path.toLowerCase(Locale.ROOT);
        if (p.startsWith("/user/") || p.startsWith("/u/")) return p.contains("/m/");
        return true;
    }
}
