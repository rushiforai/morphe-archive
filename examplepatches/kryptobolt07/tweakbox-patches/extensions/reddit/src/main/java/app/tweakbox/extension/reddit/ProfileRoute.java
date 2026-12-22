package app.tweakbox.extension.reddit;

import org.json.JSONObject;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A profile header can authorize only this username's two native activity queries. */
final class ProfileRoute {
    static final String INFO = "profile", READ = "profileRead";
    private static final Pattern NAME = Pattern.compile("[(,] *(?:username|name)=([A-Za-z0-9_-]{2,30})(?=[,)])");
    final String name;
    final String generation;
    volatile String publicId;

    // Reddit may ask for the same header from several components during the opening transition.
    private static final long REUSE_MS = 4000L;
    private volatile CachedHeader cached;

    private static final class CachedHeader {
        final byte[] variables;
        final String reply;
        final long expires;

        CachedHeader(byte[] variables, String reply, long now) {
            this.variables = variables;
            this.reply = reply;
            this.expires = now + REUSE_MS;
        }
    }

    String reuse(byte[] request, String id, long now) {
        CachedHeader prior = cached;
        return prior != null && request != null && id.equals(publicId) && now < prior.expires
                && java.util.Arrays.equals(request, prior.variables) ? prior.reply : null;
    }

    void remember(byte[] request, String json, long now) {
        cached = request == null ? null : new CachedHeader(request, json, now);
    }

    void forget() { cached = null; }

    ProfileRoute(String name, long generation) {
        this.name = name;
        this.generation = Long.toString(generation);
    }

    String classify(String text) {
        int end = text.indexOf('(');
        if (end <= 0) return null;
        String type = text.substring(0, end);
        String id = publicId;
        if (id != null && type.endsWith("Mutation")) {
            boolean related = text.contains(id) || text.contains("t3_") || text.contains("t1_") || matches(text);
            if (SignedOutScope.isTracking(type.toLowerCase(Locale.US)) || "SyncSearchHistoryMutation".equals(type))
                return related ? SignedOutScope.TRACK + ":" : null;
            return related || SignedOutScope.isAccountWrite(type) ? SignedOutScope.WRITE + ":" : null;
        }
        boolean header = "UserProfileDetailsQuery".equals(type);
        if (!header && (id == null || !type.endsWith("Query") || !feed(type.substring(0, end - 5)))) return null;
        return matches(text) ? (header ? INFO : READ) + ":" + generation : null;
    }

    static boolean feed(String op) {
        return "SubmittedPostsFeedSdui".equals(op) || "SubmittedComments".equals(op);
    }

    private boolean matches(String text) {
        Matcher match = NAME.matcher(text);
        return match.find() && name.equalsIgnoreCase(match.group(1)) && !match.find();
    }

    /** Extracts the single target username from a printed GraphQL operation, or null. */
    static String targetName(Object operation) {
        if (operation == null) return null;
        Matcher match = NAME.matcher(operation.toString());
        if (!match.find()) return null;
        String found = match.group(1);
        return match.find() ? null : found;
    }

    private JSONObject profile(JSONObject user) {
        if (user == null || !"Redditor".equals(user.optString("__typename"))
                || !user.optString("id").matches("t2_[a-z0-9]{1,13}") || user.optBoolean("isBlocked")
                || !name.equalsIgnoreCase(user.optString("name"))) return null;
        return user.optJSONObject("profileInfo");
    }

    boolean eligible(JSONObject user) {
        JSONObject info = profile(user);
        return info != null && "UnavailableProfile".equals(info.optString("__typename"))
                && SignedOutReply.reason(info.optString("unavailableReason")) == SignedOutReply.AGE;
    }

    boolean readable(JSONObject live, JSONObject user) {
        JSONObject info = profile(user);
        return info != null && "Profile".equals(info.optString("__typename"))
                && live.optString("id").equals(user.optString("id"));
    }
}
