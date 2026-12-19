package app.tweakbox.extension.reddit;

import org.json.JSONObject;

/**
 * The account's own NSFW media settings, read from Reddit's {@code GetAccountPreferences} reply, so recovered cards
 * blur exactly as Reddit's server blurs live ones: spoilers always, NSFW media when the account hides NSFW content or
 * blurs NSFW media. Until Reddit has answered, NSFW media is blurred, Reddit's default.
 */
final class NsfwPolicy {
    static final String OPERATION = "GetAccountPreferences";
    private static volatile Boolean shown;
    private static volatile boolean blurred = true;

    private NsfwPolicy() {}

    /** Reads the settings from a {@code GetAccountPreferences} reply; leaves them unchanged if it has none. */
    static void read(JSONObject reply) {
        JSONObject data = reply == null ? null : reply.optJSONObject("data");
        JSONObject identity = data == null ? null : data.optJSONObject("identity");
        JSONObject preferences = identity == null ? null : identity.optJSONObject("preferences");
        if (preferences == null) return;
        if (preferences.opt("isNsfwContentShown") instanceof Boolean) shown = preferences.optBoolean("isNsfwContentShown");
        if (preferences.has("isNsfwMediaBlocked")) blurred = preferences.optBoolean("isNsfwMediaBlocked", blurred);
    }

    static boolean hidden() {
        return Boolean.FALSE.equals(shown);
    }

    static boolean allowed() {
        return Boolean.TRUE.equals(shown);
    }

    static boolean visible(JSONObject post) {
        return !hidden() || !post.optBoolean("over_18");
    }

    /** Whether Reddit would blur this post's media in a feed. */
    static boolean obfuscate(boolean nsfw, boolean spoiler) {
        return spoiler || (nsfw && (!allowed() || blurred));
    }

    static void reset() {
        shown = null;
        blurred = true;
    }
}
