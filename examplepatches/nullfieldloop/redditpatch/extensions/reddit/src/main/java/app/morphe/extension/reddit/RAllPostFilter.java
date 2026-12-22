/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Everything that hides a post from an r/all listing: our subreddit and keyword lists, MorpheApp's keyword,
 * subreddit and flair lists, and read posts. Build one per listing path with {@link RAllFeedHelper#activePostFilter}.
 */
public final class RAllPostFilter {
    /** Separator of MorpheApp's flair rules, such as {@code gaming::Discussion}. */
    static final String FLAIR_SEPARATOR = "::";

    private final SubredditFilter subreddits;
    private final KeywordFilter keywords;
    private final List<Pattern> morpheKeywords;
    private final List<Pattern> morpheSubreddits;
    private final Set<String> morpheFlairs;
    private final ReadPostStore read;

    RAllPostFilter(SubredditFilter subreddits, KeywordFilter keywords, List<Pattern> morpheKeywords,
                   List<Pattern> morpheSubreddits, Set<String> morpheFlairs, ReadPostStore read) {
        this.subreddits = subreddits;
        this.keywords = keywords;
        this.morpheKeywords = morpheKeywords == null ? Collections.emptyList() : morpheKeywords;
        this.morpheSubreddits = morpheSubreddits == null ? Collections.emptyList() : morpheSubreddits;
        this.morpheFlairs = morpheFlairs == null ? Collections.emptySet() : morpheFlairs;
        this.read = read;
    }

    /** True when nothing would ever be hidden, so callers can skip filtering. */
    public boolean isEmpty() {
        return (subreddits == null || subreddits.isEmpty()) && (keywords == null || keywords.isEmpty())
            && morpheKeywords.isEmpty() && morpheSubreddits.isEmpty() && morpheFlairs.isEmpty() && read == null;
    }

    public boolean hides(String id, String subreddit, String title, String selftext, String flair) {
        if (read != null && id != null && read.contains(id)) return true;
        if (subreddits != null && subreddits.matches(subreddit)) return true;
        if (keywords != null && keywords.matches(title, selftext)) return true;
        if (KeywordFilter.matchesAny(morpheKeywords, title, selftext)) return true;
        if (subreddit != null && !subreddit.isEmpty() && !morpheSubreddits.isEmpty()) {
            // Like MorpheApp, a rule may be written with or without "r/" or "/r/".
            if (KeywordFilter.matchesAny(morpheSubreddits, subreddit, "r/" + subreddit, "/r/" + subreddit)) return true;
        }
        if (!morpheFlairs.isEmpty()) {
            String rule = flairRule(subreddit, flair);
            if (rule != null && morpheFlairs.contains(rule)) return true;
        }
        return false;
    }

    /** MorpheApp's flair rules in matching form. Invalid lines are skipped. */
    public static Set<String> parseFlairRules(String rules) {
        Set<String> out = new HashSet<>();
        if (rules == null) return out;
        for (String line : rules.split("\n")) {
            int sep = line.indexOf(FLAIR_SEPARATOR);
            if (sep < 0) continue;
            String rule = flairRule(line.substring(0, sep), line.substring(sep + FLAIR_SEPARATOR.length()));
            if (rule != null) out.add(rule);
        }
        return out;
    }

    /** {@code community::flair} in lower case, the way MorpheApp compares flair rules, or null. */
    static String flairRule(String community, String flair) {
        if (community == null || flair == null) return null;
        community = community.trim();
        if (community.regionMatches(true, 0, "r/", 0, 2)) community = community.substring(2).trim();
        flair = flair.replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">")
            .trim().replaceAll("\\s+", " ");
        if (community.isEmpty() || flair.isEmpty()) return null;
        return (community + FLAIR_SEPARATOR + flair).toLowerCase(Locale.ROOT);
    }
}
