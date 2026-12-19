package app.tweakbox.extension.reddit;

import org.json.JSONObject;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** One route generation per community screen. No names or account data in transport headers. */
final class CommunityRoute {
    static final String INFO = "community", READ = "communityRead", SEARCH = "communitySearch";
    private static final Pattern NAME = Pattern.compile("[(,] *subredditName=([a-zA-Z0-9_]{2,21})[,)]");
    final String name;
    final String generation;
    volatile String publicId;

    CommunityRoute(String name, long generation) {
        this.name = name;
        this.generation = Long.toString(generation);
    }

    boolean skipVisitNotice(String displayName, boolean showMature) {
        return showMature && publicId != null && name.equalsIgnoreCase(displayName);
    }

    String classify(String text) {
        int end = text.indexOf('(');
        if (end <= 0) return null;
        String type = text.substring(0, end);
        String id = publicId;
        boolean active = id != null;
        if (active && type.endsWith("Mutation")) {
            boolean named = text.contains(id) || text.contains("t3_") || text.contains("t1_")
                    || namesCommunity(text);
            // Automatic history sync must not show a write warning just for opening Search.
            if ("SyncSearchHistoryMutation".equals(type) || SignedOutScope.isTracking(type.toLowerCase(java.util.Locale.US)))
                return named ? SignedOutScope.TRACK + ":" : null;
            return named || SignedOutScope.isAccountWrite(type) || type.startsWith("CreatePost")
                    || type.startsWith("SubmitPost") ? SignedOutScope.WRITE + ":" : null;
        }
        boolean info = type.equals("SubredditInfoByNameQuery");
        if (!info && !(active && (type.equals("SubredditFeedSduiQuery")
                || type.equals("SubredditStructuredStyleQuery")))) return null;
        if (!namesCommunity(text)) return null;
        return (info ? INFO : READ) + ":" + generation;
    }

    private boolean namesCommunity(String text) {
        Matcher match = NAME.matcher(text);
        return match.find() && name.equalsIgnoreCase(match.group(1)) && !match.find();
    }

    static JSONObject header(String json) {
        return SignedOutReply.header(json, "subredditInfoByName");
    }

    static boolean eligible(JSONObject header) {
        return header != null && "UnavailableSubreddit".equals(header.optString("__typename"))
                && SignedOutReply.reason(header.optString("forbiddenReason")) == SignedOutReply.AGE;
    }

    boolean readable(JSONObject header) {
        return header != null && "Subreddit".equals(header.optString("__typename"))
                && name.equalsIgnoreCase(header.optString("name")) && header.optString("id").startsWith("t5_")
                && !header.optBoolean("isQuarantined") && !header.optBoolean("isPrivate")
                && !"PRIVATE".equalsIgnoreCase(header.optString("type"));
    }
}
