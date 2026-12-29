package app.morphe.extension.newx.postfilter;

import java.util.List;
import java.util.regex.Pattern;

public final class PostFilterMatcher {
    /** Bounds the work a badly written expression can do on a long post. */
    private static final int MAX_REGEX_INPUT = 4000;

    private PostFilterMatcher() {
    }

    public static String findMatchReason(
            String postText,
            String authorScreenName,
            PostFilterRuleStore.Snapshot snapshot
    ) {
        if (snapshot == null || !snapshot.hasEnabledRules()) return null;
        PhraseMatcher content = snapshot.contentMatcher();
        if (!content.isEmpty() && postText != null && !postText.isEmpty()
                && content.matches(PostFilterRule.normalize(postText))) {
            return "KEYWORD_MAIN_TEXT";
        }
        if (matchesAny(snapshot.contentPatterns(), postText)) return "REGEX_MAIN_TEXT";
        if (snapshot.hidesEngagementBait() && EngagementBait.matches(postText)) return "ENGAGEMENT_BAIT";
        PhraseMatcher usernames = snapshot.usernameMatcher();
        if (!usernames.isEmpty() && authorScreenName != null && !authorScreenName.isEmpty()
                && usernames.matches(PostFilterRule.normalize(authorScreenName))) {
            return "KEYWORD_USERNAME";
        }
        if (matchesAny(snapshot.usernamePatterns(), authorScreenName)) return "REGEX_USERNAME";
        return null;
    }

    private static boolean matchesAny(List<Pattern> patterns, String value) {
        if (patterns.isEmpty() || value == null || value.isEmpty()) return false;
        String input = value.length() > MAX_REGEX_INPUT ? value.substring(0, MAX_REGEX_INPUT) : value;
        for (Pattern pattern : patterns) {
            if (pattern.matcher(input).find()) return true;
        }
        return false;
    }

    public static String findMatchReason(
            String postText,
            PostFilterRuleStore.Snapshot snapshot
    ) {
        return findMatchReason(postText, null, snapshot);
    }

    public static String normalize(String value) {
        return PostFilterRule.normalize(value);
    }
}
