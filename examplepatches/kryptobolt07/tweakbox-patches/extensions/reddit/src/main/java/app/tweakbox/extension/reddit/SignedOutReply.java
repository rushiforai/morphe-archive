package app.tweakbox.extension.reddit;

import org.json.JSONObject;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads from the start of a GraphQL reply whether Reddit withheld the post it was asked for. */
enum SignedOutReply {
    /** Not a withheld post. */
    OPEN,
    /** Withheld because the account has not proven its age, or cannot see mature posts. */
    AGE,
    /** Withheld without a reason, as comment replies are. The post's own reply decides. */
    UNEXPLAINED,
    /** Nothing at all, as Reddit answers inside a withheld community. The community's reason decides. */
    MISSING,
    /** Withheld for a reason this feature leaves alone. */
    REFUSED;

    /** Enough for a withheld post, which carries no content. */
    static final long PEEK_BYTES = 64 * 1024;

    // The type is the first field Reddit asks for, so only the requested post can match here.
    private static final Pattern WITHHELD = Pattern.compile(
        "\"(?:postInfoById|postsInfoByIds)\"\\s*:\\s*\\[?\\s*\\{\\s*\"__typename\"\\s*:\\s*\"UnavailablePost\"");
    // Android rejects an unescaped closing bracket or brace, unlike the JVM the unit tests run on.
    private static final Pattern NOTHING = Pattern.compile(
        "^\\s*\\{\\s*\"data\"\\s*:\\s*\\{\\s*\"(?:postInfoById\"\\s*:\\s*null|postsInfoByIds\"\\s*:\\s*\\[\\s*null\\s*\\])\\s*\\}");
    private static final Pattern REASON = Pattern.compile("\"unavailableReason\"\\s*:\\s*\"([A-Z_]+)\"");

    static SignedOutReply of(String body) {
        Matcher withheld = WITHHELD.matcher(body);
        if (!withheld.find()) return NOTHING.matcher(body).find() && !body.contains("\"errors\"") ? MISSING : OPEN;
        Matcher reason = REASON.matcher(body);
        if (!reason.find(withheld.end())) return UNEXPLAINED;
        return reason(reason.group(1));
    }

    static JSONObject header(String json, String field) {
        try {
            JSONObject root = new JSONObject(json);
            if (!root.isNull("errors") && (root.optJSONArray("errors") == null || root.getJSONArray("errors").length() > 0)) return null;
            return root.getJSONObject("data").getJSONObject(field);
        } catch (org.json.JSONException invalid) {
            return null;
        }
    }

    static SignedOutReply reason(String reason) {
        switch (reason) {
            case "UNAVAILABLE_AGE":
            case "UNVERIFIED_AGE":
            case "UNAVAILABLE_UNVERIFIED_AGE":
                return AGE;
            default:
                // Includes UNDERAGE and UNDER_VERIFIED_AGE. There Reddit has decided that the
                // account belongs to a minor, and that decision stands (ADR 0013).
                return REFUSED;
        }
    }
}
