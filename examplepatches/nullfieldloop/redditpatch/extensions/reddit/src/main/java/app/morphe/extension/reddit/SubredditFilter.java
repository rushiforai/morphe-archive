/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Pure-Java subreddit filter list: parsing, normalising and matching. Storage lives in {@link RAllFeedHelper}.
 * Entries are compared case-insensitively and accept "r/name", "/r/name/" or "name".
 */
public final class SubredditFilter {
    private final Set<String> names;

    private SubredditFilter(Set<String> names) {
        this.names = names;
    }

    public static SubredditFilter parse(String stored) {
        Set<String> out = new LinkedHashSet<>();
        if (stored != null) {
            for (String part : stored.split("[,\\s]+")) {
                String n = normalize(part);
                if (n != null) out.add(n);
            }
        }
        return new SubredditFilter(out);
    }

    /** Lower-cased subreddit name without "r/" prefix or slashes, or null if it isn't a valid name. */
    public static String normalize(String raw) {
        if (raw == null) return null;
        String s = raw.trim().toLowerCase(Locale.ROOT);
        if (s.startsWith("/")) s = s.substring(1);
        if (s.startsWith("r/")) s = s.substring(2);
        while (s.endsWith("/")) s = s.substring(0, s.length() - 1);
        if (s.isEmpty() || !s.matches("[a-z0-9_]{2,21}")) return null;
        return s;
    }

    public boolean matches(String subreddit) {
        String n = normalize(subreddit);
        return n != null && names.contains(n);
    }

    public boolean isEmpty() {
        return names.isEmpty();
    }

    public List<String> names() {
        return Collections.unmodifiableList(new ArrayList<>(names));
    }

    public SubredditFilter with(String subreddit) {
        String n = normalize(subreddit);
        if (n == null || names.contains(n)) return this;
        Set<String> copy = new LinkedHashSet<>(names);
        copy.add(n);
        return new SubredditFilter(copy);
    }

    public SubredditFilter without(String subreddit) {
        String n = normalize(subreddit);
        if (n == null || !names.contains(n)) return this;
        Set<String> copy = new LinkedHashSet<>(names);
        copy.remove(n);
        return new SubredditFilter(copy);
    }

    /** Stored form: one name per line. */
    public String serialize() {
        return String.join("\n", names);
    }

    /**
     * Whether filtering applies to a listing path. Mixed feeds (/r/all, /r/popular, multireddits "a+b", the
     * front page, custom feeds) are filtered; a single subreddit you opened on purpose, and user profiles, are not.
     */
    public static boolean appliesToPath(String path) {
        if (path == null || path.isEmpty() || "/".equals(path)) return true;
        String p = path.toLowerCase(Locale.ROOT);
        while (p.endsWith("/") && p.length() > 1) p = p.substring(0, p.length() - 1);
        if (p.startsWith("/user/") || p.startsWith("/u/")) return p.contains("/m/");
        if (p.startsWith("/r/")) {
            String sub = p.substring(3);
            int slash = sub.indexOf('/');
            if (slash >= 0) sub = sub.substring(0, slash);
            return "all".equals(sub) || "popular".equals(sub) || sub.contains("+");
        }
        return true;
    }
}
