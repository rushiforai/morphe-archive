package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * The side reads of a community page that Reddit answers with {@code UnavailableSubreddit} for a closed community:
 * its styles (icon and banner), whether it has post channels, and its post flair chips. Filled only for a community
 * this session already shows from the archive, or, for styles, one Reddit's own API still describes.
 */
final class CommunityPages {
    static final String STYLE = "SubredditStructuredStyle";
    static final String CHANNELS_ENABLED = "GetIsSubredditChannelsEnabled";
    static final String POST_CHANNELS = "GetSubredditPostChannels";
    static final String CHANNELS = "GetSubredditChannels";
    static final String SETTINGS = "GetSubredditSettings";
    static final Set<String> OPERATIONS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            STYLE, CHANNELS_ENABLED, POST_CHANNELS, CHANNELS, SETTINGS)));

    private CommunityPages() {}

    static boolean enabled() {
        return ActivityRecovery.enabled(ActivityRecovery.SUB);
    }

    /** Replaces an unavailable community in {@code data} with what the page needs. Returns whether it changed. */
    static boolean apply(Archive archive, String op, JSONObject variables, JSONObject data) throws JSONException {
        if (SETTINGS.equals(op)) return settings(archive, variables, data);
        String name = ActivityRecovery.name(ActivityRecovery.SUB, variables);
        JSONObject node = data == null ? null : data.optJSONObject("subredditInfoByName");
        if (name == null || node == null || !"UnavailableSubreddit".equals(node.optString("__typename"))) return false;
        ActivityRecovery.Scope scope = archive.activity.awaitArchivedCommunity(name);
        JSONObject meta = scope != null ? scope.meta : null;
        if (STYLE.equals(op)) {
            if (scope == null) return false;
            JSONObject saved = archive.knownCommunity(name);
            if (saved != null) meta = saved;
            String id = scope.id;
            if (meta == null || id == null || !id.matches("t5_[a-z0-9]{1,13}")) return false;
            data.put("subredditInfoByName", style(id, meta));
            return true;
        }
        if (scope == null || scope.id == null) return false;
        JSONObject replacement = new JSONObject().put("__typename", "Subreddit");
        if (CHANNELS_ENABLED.equals(op)) {
            replacement.put("isSubredditChannelsEnabled", new JSONObject().put("isChatEnabled", false)
                    .put("isPostEnabled", !scope.flairs.isEmpty()));
        } else if (POST_CHANNELS.equals(op)) {
            replacement.put("postFlairTemplates", flairTemplates(scope));
        } else if (CHANNELS.equals(op)) {
            JSONArray edges = new JSONArray();
            if (variables.optBoolean("includePostChannels")) {
                JSONArray templates = flairTemplates(scope);
                for (int i = 0; i < templates.length(); i++) {
                    JSONObject template = templates.getJSONObject(i);
                    edges.put(new JSONObject().put("node", new JSONObject().put("__typename", "SubredditPostChannel")
                            .put("id", template.getString("id")).put("icon", JSONObject.NULL)
                            .put("description", JSONObject.NULL).put("name", template.getString("text"))
                            .put("isRestricted", false).put("permalink", JSONObject.NULL)));
                }
            }
            replacement.put("channels", new JSONObject().put("edges", edges).put("pageInfo",
                    new JSONObject().put("__typename", "PageInfo").put("endCursor", JSONObject.NULL)
                            .put("hasNextPage", false)));
        } else {
            return false;
        }
        data.put("subredditInfoByName", replacement);
        return true;
    }

    /**
     * Reddit's {@code GetSubredditSettings} for a closed community: its post flairs on, so Reddit's community page
     * shows the filter button and flair chips (post channels) the way it does for a live community with flairs.
     */
    private static boolean settings(Archive archive, JSONObject variables, JSONObject data) throws JSONException {
        String id = variables == null ? "" : variables.optString("id", "");
        JSONObject node = data == null ? null : data.optJSONObject("subredditInfoById");
        if (!id.matches("t5_[a-z0-9]{1,13}") || (node != null
                && !"UnavailableSubreddit".equals(node.optString("__typename")))) return false;
        if (!archive.activity.isArchivedCommunity(id)) return false;
        ActivityRecovery.Scope scope = archive.activity.archivedCommunity(archive.activity.communityName(id));
        boolean flairs = scope != null && !scope.flairs.isEmpty();
        JSONObject enabled = new JSONObject().put("isEnabled", flairs).put("isSelfAssignable", false);
        JSONObject sub = new JSONObject()
                .put("__typename", "Subreddit")
                .put("id", id)
                .put("allAllowedPostTypes", new JSONArray())
                .put("amaSettings", JSONObject.NULL)
                .put("authorFlairSettings", new JSONObject().put("isEnabled", false).put("isSelfAssignable", false))
                .put("commentContributionSettings", JSONObject.NULL)
                .put("countrySiteSettings", JSONObject.NULL)
                .put("isArchivePostsEnabled", true)
                .put("isCrosspostingAllowed", false)
                .put("isDiscoveryAllowed", false)
                .put("isSubredditChannelsEnabled", new JSONObject().put("isChatEnabled", false)
                        .put("isPostEnabled", flairs))
                .put("isTopListingAllowed", true)
                .put("language", "en")
                .put("postFlairSettings", enabled);
        if (variables.optBoolean("includeFlairPrompt")) sub.put("momentsFeatures", JSONObject.NULL);
        if (variables.optBoolean("includeFeatureVariants")) sub.put("featureVariants", new JSONArray());
        if (variables.optBoolean("includeCommentPermissions")) sub.put("videoInCommentSettings", JSONObject.NULL);
        data.put("subredditInfoById", sub);
        return true;
    }

    /** Reddit's {@code SubredditStructuredStyle} answer: no moderators, rules or widgets, the community's own look. */
    static JSONObject style(String id, JSONObject meta) throws JSONException {
        String icon = url(meta, "community_icon", "icon_img");
        String banner = url(meta, "banner_background_image", "banner_img");
        String mobileBanner = url(meta, "mobile_banner_image", null);
        String primary = ActivityCards.validHex(meta.optString("primary_color", ""));
        String key = ActivityCards.validHex(meta.optString("key_color", ""));
        String bannerColor = ActivityCards.validHex(meta.optString("banner_background_color", ""));
        JSONObject styles = new JSONObject()
                .put("__typename", "SubredditStyles")
                .put("bannerBackgroundColor", orNull(bannerColor != null ? bannerColor : primary))
                .put("bannerBackgroundImage", orNull(banner))
                .put("bannerBackgroundImagePosition", JSONObject.NULL)
                .put("highlightColor", orNull(key != null ? key : primary))
                .put("icon", orNull(icon))
                .put("mobileBannerImage", orNull(mobileBanner))
                .put("postDownvoteCountColor", JSONObject.NULL)
                .put("postDownvoteIconActive", JSONObject.NULL)
                .put("postDownvoteIconInactive", JSONObject.NULL)
                .put("postPlaceholderImage", JSONObject.NULL)
                .put("postPlaceholderImagePosition", JSONObject.NULL)
                .put("postUpvoteCountColor", JSONObject.NULL)
                .put("postUpvoteIconActive", JSONObject.NULL)
                .put("postUpvoteIconInactive", JSONObject.NULL)
                .put("postVoteIcons", "DEFAULT")
                .put("primaryColor", orNull(primary))
                .put("sidebarWidgetBackgroundColor", JSONObject.NULL)
                .put("sidebarWidgetHeaderColor", JSONObject.NULL);
        return new JSONObject()
                .put("__typename", "Subreddit")
                .put("id", id)
                .put("moderatorsInfo", new JSONObject().put("edges", new JSONArray()))
                .put("rules", new JSONArray())
                .put("styles", styles)
                .put("widgets", new JSONObject().put("orderedSidebarWidgets", new JSONArray())
                        .put("orderedTopbarWidgets", new JSONArray()));
    }

    /** The post flairs seen in the community's archived posts, as Reddit lists a community's flair chips. */
    static JSONArray flairTemplates(ActivityRecovery.Scope scope) throws JSONException {
        JSONArray templates = new JSONArray();
        for (java.util.Map.Entry<String, JSONObject> entry : scope.flairs.entrySet()) {
            JSONObject row = entry.getValue();
            String text = row.optString("link_flair_text", "").trim();
            JSONArray richtext = row.optJSONArray("link_flair_richtext");
            if (richtext == null || richtext.length() == 0) {
                richtext = new JSONArray().put(new JSONObject().put("e", "text").put("t", text));
            }
            templates.put(new JSONObject().put("id", entry.getKey()).put("isModOnly", false)
                    .put("richtext", richtext.toString()).put("text", text));
        }
        return templates;
    }

    private static String url(JSONObject meta, String first, String second) {
        String value = ActivityCards.sanitizeRedditUrl(meta.optString(first, ""));
        if (value.isEmpty() && second != null) value = ActivityCards.sanitizeRedditUrl(meta.optString(second, ""));
        return value.isEmpty() ? null : value;
    }

    private static Object orNull(Object value) {
        return value == null ? JSONObject.NULL : value;
    }
}
