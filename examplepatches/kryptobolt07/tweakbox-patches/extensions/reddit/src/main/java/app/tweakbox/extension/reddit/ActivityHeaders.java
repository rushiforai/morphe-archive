package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.time.Instant;

/** Only replace an explicit unavailable union after finding activity for that exact name. */
final class ActivityHeaders {
    private ActivityHeaders() {}

    static boolean missingAccount(JSONObject node) {
        if (node == null || !node.optString("id").matches("t2_[a-z0-9]{1,13}")) return false;
        final String type = node.optString("__typename");
        return "DeletedRedditor".equals(type) || "UnavailableRedditor".equals(type);
    }

    static boolean closed(JSONObject node) {
        if (node == null || !"UnavailableSubreddit".equals(node.optString("__typename"))
                || !node.optString("id").matches("t5_[a-z0-9]{1,13}")) return false;
        String reason = node.optString("forbiddenReason");
        return "BANNED".equals(reason) || "PRIVATE".equals(reason);
    }

    static boolean viewerBlocked(JSONObject data) {
        if (data == null) return false;
        JSONObject node = data.optJSONObject("redditorInfoByName");
        if (node == null || !"Redditor".equals(node.optString("__typename")) || node.optBoolean("isBlocked")) return false;
        JSONObject info = node.optJSONObject("profileInfo");
        return info != null && "UnavailableProfile".equals(info.optString("__typename"))
                && "VIEWER_BLOCKED".equals(info.optString("unavailableReason"));
    }

    /**
     * The one quiet line that marks a recovered account or community, in the slot Reddit uses for its own secondary
     * text: "Suspended account · archived activity", "Banned community · archived posts".
     */
    static String stateLabel(String state) {
        return RecoveryInterceptor.label(state) + " · "
                + RecoveryInterceptor.label(state.endsWith("community") ? "archive_posts" : "archive_activity");
    }

    /** An id no real Reddit object has, unique to the account. */
    static String profileId(String accountId) { return "tweakbox_profile_" + accountId; }

    static JSONObject account(String name, String id, String label, long earliest, int posts, int comments)
            throws JSONException {
        // Profile is required by Reddit's profile mapper. Apollo's cache stores objects by id, so the profile needs an id
        // of its own: the account's would merge it into the account record and the screen would fail to read it back.
        // Never borrow a real community id either.
        JSONObject profile = new JSONObject().put("__typename", "Profile").put("id", profileId(id))
                .put("title", name).put("publicDescriptionText", "").put("isSubscribed", false)
                .put("createdAt", Instant.ofEpochSecond(earliest).toString()).put("subscribersCount", 0)
                .put("isNsfw", false).put("allowedPostCapabilities", new JSONArray())
                .put("postFlairTemplates", new JSONArray()).put("socialLinks", new JSONArray());
        return new JSONObject().put("__typename", "Redditor").put("id", id).put("name", name)
                .put("prefixedName", "u/" + name).put("sublineText", label).put("profileInfo", profile)
                .put("isEmployee", false).put("isAcceptingChats", false).put("isAcceptingFollowers", false)
                .put("isBlocked", false).put("isGilded", false).put("isProfileContentFiltered", false)
                .put("contributionStats", new JSONObject().put("postCount", posts).put("commentCount", comments))
                .put("profileExemptedExperiments", new JSONArray()).put("accountType", "USER");
    }

    static JSONObject community(String name, String id, String label, long earliest) throws JSONException {
        return community(name, id, label, earliest, null, false);
    }

    /** Whether most of a community's archived posts are marked NSFW, for communities with no record of their own. */
    static boolean mostlyNsfw(java.util.List<JSONObject> posts) {
        if (posts == null || posts.isEmpty()) return false;
        int nsfw = 0;
        for (JSONObject post : posts) if (post.optBoolean("over_18")) nsfw++;
        return nsfw * 2 > posts.size();
    }

    /**
     * A closed community's header as Reddit sends a live one ({@code SubredditInfoByName}), from the archive's record
     * of it: its own title, description, icon, banner, colour, age and member count.
     */
    static JSONObject community(String name, String id, String label, long earliest, JSONObject meta,
                                boolean flairs) throws JSONException {
        String displayName = name;
        String title = name;
        String description = "";
        String markdown = "";
        double subscribers = 0;
        long created = earliest;
        boolean mature = false;
        String icon = null, banner = null, mobileBanner = null, primaryColor = null;
        if (meta != null) {
            String metaName = meta.optString("display_name", "").trim();
            if (metaName.matches("[A-Za-z0-9_]{2,21}")) displayName = metaName;
            String metaTitle = meta.isNull("title") ? "" : meta.optString("title", "").trim();
            if (!metaTitle.isEmpty()) title = metaTitle;
            description = meta.isNull("public_description") ? "" : meta.optString("public_description", "").trim();
            markdown = meta.isNull("description") ? "" : meta.optString("description", "").trim();
            subscribers = Math.max(0, meta.optDouble("subscribers", 0));
            long metaCreated = meta.optLong("created_utc", 0);
            if (metaCreated > 0) created = metaCreated;
            mature = meta.optBoolean("over18") || meta.optBoolean("over_18");
            icon = nonEmpty(ActivityCards.sanitizeRedditUrl(meta.optString("community_icon", "")));
            if (icon == null) icon = nonEmpty(ActivityCards.sanitizeRedditUrl(meta.optString("icon_img", "")));
            banner = nonEmpty(ActivityCards.sanitizeRedditUrl(meta.optString("banner_background_image", "")));
            if (banner == null) banner = nonEmpty(ActivityCards.sanitizeRedditUrl(meta.optString("banner_img", "")));
            mobileBanner = nonEmpty(ActivityCards.sanitizeRedditUrl(meta.optString("mobile_banner_image", "")));
            primaryColor = ActivityCards.validHex(meta.optString("primary_color", ""));
            if (primaryColor == null) primaryColor = ActivityCards.validHex(meta.optString("key_color", ""));
        }
        // One quiet state line first, in the header's description slot. Reddit's status row would need a hosted emoji.
        String header = label == null ? description : description.isEmpty() ? label : label + "\n" + description;
        JSONObject styles = new JSONObject()
                .put("bannerBackgroundImage", orNull(banner))
                .put("icon", orNull(icon))
                .put("legacyBannerBackgroundImage", JSONObject.NULL)
                .put("legacyIcon", icon == null ? JSONObject.NULL : new JSONObject().put("url", icon))
                .put("legacyPrimaryColor", orNull(primaryColor))
                .put("mobileBannerImage", orNull(mobileBanner))
                .put("primaryColor", orNull(primaryColor));
        return new JSONObject()
                .put("__typename", "Subreddit")
                .put("allowedMediaInComments", new JSONArray())
                .put("allowedPostTypes", new JSONArray())
                .put("authorFlair", JSONObject.NULL)
                .put("authorFlairSettings", new JSONObject().put("isEnabled", false).put("isOwnFlairEnabled", false)
                        .put("isSelfAssignable", false))
                .put("communityGuidance", new JSONObject().put("currentChecklist", JSONObject.NULL))
                .put("communityLeaderboard", new JSONObject().put("isEnabled", false))
                .put("communityStats", JSONObject.NULL)
                .put("communityStatus", JSONObject.NULL)
                .put("createdAt", ArchiveModel.iso(created))
                .put("description", new JSONObject().put("markdown", markdown.isEmpty() ? description : markdown))
                .put("devvit", JSONObject.NULL)
                .put("featureVariants", new JSONArray())
                .put("id", id)
                .put("interstitialWarningMessage", JSONObject.NULL)
                // With post flairs, Reddit shows its filter button and flair chips above the feed (post channels).
                .put("isChannelsEnabled", flairs)
                .put("isContributor", false)
                .put("isCrosspostingAllowed", false)
                .put("isFavorite", false)
                .put("isMediaInCommentsSettingShown", false)
                .put("isMuted", false)
                // Only the synthetic header controls the extra community interstitial.
                .put("isNsfw", mature && NsfwPolicy.hidden())
                .put("isPostingRestricted", true)
                .put("isQuarantined", false)
                .put("isSpoilerAvailable", false)
                .put("isSubscribed", false)
                .put("isUserBanned", false)
                .put("manualExposureFeatureVariants", new JSONArray())
                .put("modPermissions", JSONObject.NULL)
                .put("name", displayName)
                .put("notificationLevel", JSONObject.NULL)
                .put("originalContentCategories", new JSONArray())
                .put("path", "/r/" + displayName + "/")
                .put("postFlairSettings", new JSONObject().put("isEnabled", flairs))
                .put("prefixedName", "r/" + displayName)
                .put("publicDescriptionText", header)
                .put("quarantineMessage", JSONObject.NULL)
                .put("styles", styles)
                .put("subscribersCount", subscribers)
                .put("taxonomy", new JSONObject().put("taxonomyTopics", new JSONArray()))
                .put("title", title)
                .put("type", "PUBLIC")
                .put("welcomePage", JSONObject.NULL)
                .put("whitelistStatus", JSONObject.NULL)
                .put("wiki", JSONObject.NULL);
    }

    /**
     * What a community's own posts say about it, for communities the archive has no record of: its name as written
     * and the largest member count seen on them.
     */
    static JSONObject fromPosts(java.util.List<JSONObject> posts) throws JSONException {
        if (posts == null || posts.isEmpty()) return null;
        String name = null;
        long subscribers = 0;
        for (JSONObject post : posts) {
            if (name == null && post.optString("subreddit", "").matches("[A-Za-z0-9_]{2,21}")) {
                name = post.optString("subreddit");
            }
            subscribers = Math.max(subscribers, post.optLong("subreddit_subscribers", 0));
        }
        JSONObject meta = new JSONObject().put("subscribers", subscribers);
        if (name != null) meta.put("display_name", name);
        return meta;
    }

    private static String nonEmpty(String value) {
        return value == null || value.isEmpty() ? null : value;
    }

    private static Object orNull(Object value) {
        return value == null ? JSONObject.NULL : value;
    }
}
