/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Turns what the user typed in r/all's "Go to" box into a listing path. Pure, so it is unit tested. */
public final class RAllGoTo {
    private RAllGoTo() {}

    /** Paths that stand for a random pick; r/all resolves them before loading. */
    public static final String RANDOM = "/r/random";
    public static final String RANDOM_NSFW = "/r/randnsfw";

    /** How many places the box remembers. */
    public static final int MAX_RECENT = 10;

    private static final String NAME = "[A-Za-z0-9_]{2,21}";
    private static final Pattern SUBREDDITS = Pattern.compile(NAME + "(?:\\+" + NAME + ")*");
    private static final Pattern USER = Pattern.compile("[A-Za-z0-9_-]{3,20}");
    private static final Pattern URL = Pattern.compile(
        "(?i)^(?:https?://)?(?:(?:www|old|new|np|m|oauth)\\.)?reddit\\.com(/[^?#]*)?(?:[?#].*)?$");

    /**
     * The path for {@code input}, or null when it isn't a subreddit, a list of subreddits joined by {@code +},
     * a user or a reddit.com link to one of those. {@code random} and {@code randnsfw} give {@link #RANDOM} and
     * {@link #RANDOM_NSFW}.
     */
    public static String parse(String input) {
        if (input == null) return null;
        String s = input.trim();
        Matcher url = URL.matcher(s);
        if (url.matches()) s = url.group(1) == null ? "" : url.group(1);
        while (s.startsWith("/")) s = s.substring(1);
        while (s.endsWith("/")) s = s.substring(0, s.length() - 1);
        if (s.isEmpty()) return null;

        String lower = s.toLowerCase(Locale.ROOT);
        if (lower.startsWith("u/") || lower.startsWith("user/")) {
            String rest = s.substring(s.indexOf('/') + 1);
            int slash = rest.indexOf('/');
            String user = slash >= 0 ? rest.substring(0, slash) : rest;
            return USER.matcher(user).matches() ? "/user/" + user + "/submitted" : null;
        }
        if (lower.startsWith("r/")) {
            s = s.substring(2);
            int slash = s.indexOf('/');
            if (slash >= 0) s = s.substring(0, slash);
        }
        if (!SUBREDDITS.matcher(s).matches()) return null;
        String name = s.toLowerCase(Locale.ROOT);
        if (name.equals("random")) return RANDOM;
        if (name.equals("randnsfw")) return RANDOM_NSFW;
        if (name.equals("all") || name.equals("popular")) return "/r/" + name;
        return "/r/" + s;
    }

    /** True when the input names a user ({@code u/name}, {@code user/name} or a reddit.com/user link). */
    public static boolean looksLikeUser(String input) {
        if (input == null) return false;
        String s = input.trim();
        Matcher url = URL.matcher(s);
        if (url.matches()) s = url.group(1) == null ? "" : url.group(1);
        while (s.startsWith("/")) s = s.substring(1);
        String lower = s.toLowerCase(Locale.ROOT);
        return lower.startsWith("u/") || lower.startsWith("user/");
    }

    public static boolean isRandom(String path) {
        return RANDOM.equalsIgnoreCase(path) || RANDOM_NSFW.equalsIgnoreCase(path);
    }

    /** The recent list with {@code path} moved to the front, without random markers, at most {@link #MAX_RECENT}. */
    public static List<String> withRecent(List<String> recent, String path) {
        List<String> out = new ArrayList<>();
        if (path != null && !isRandom(path)) out.add(path);
        if (recent != null) {
            for (String p : recent) {
                if (out.size() >= MAX_RECENT) break;
                if (p == null || p.isEmpty() || isRandom(p)) continue;
                boolean dup = false;
                for (String o : out) dup |= o.equalsIgnoreCase(p);
                if (!dup) out.add(p);
            }
        }
        return out;
    }

    public static List<String> parseRecent(String stored) {
        List<String> out = new ArrayList<>();
        if (stored == null) return out;
        for (String line : stored.split("\n")) {
            String p = line.trim();
            if (!p.isEmpty()) out.add(p);
        }
        return withRecent(out, null);
    }

    public static String serializeRecent(List<String> recent) {
        return String.join("\n", recent);
    }
}
