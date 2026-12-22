package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Native Search list children, separate from SDUI feed cells. Never borrow a live item's identity or analytics. */
final class SearchRows {
    private SearchRows() {}

    private static JSONObject typed(String type) throws JSONException {
        return new JSONObject().put("__typename", type);
    }

    private static JSONObject telemetry(JSONObject layout) throws JSONException {
        return typed("SearchElementTelemetry").put("events", new JSONArray())
                .put("trackingContext", layout.getJSONObject("trackingContext"));
    }

    static JSONObject empty(JSONObject layout) throws JSONException {
        return empty(layout, false);
    }

    /** {@code unavailable}: archived matches exist but could not load now, which is not the same as none. */
    static JSONObject empty(JSONObject layout, boolean unavailable) throws JSONException {
        JSONObject context = telemetry(layout);
        JSONObject presentation = typed("SearchErrorMessageDefaultPresentation").put("icon", "EMPTY")
                .put("message", RecoveryInterceptor.label(unavailable ? "search_unavailable" : "search_no_matches"))
                .put("explanation", RecoveryInterceptor.label(unavailable ? "search_busy" : "search_try_again"))
                .put("ctaButtonText", RecoveryInterceptor.label("search_retry"));
        JSONObject actions = new JSONObject().put("secondaryCta", JSONObject.NULL)
                .put("cta", typed("SearchRetrySearchBehavior").put("telemetry", context));
        return new JSONObject().put("cursor", "").put("node", typed("SearchErrorMessage")
                .put("id", "empty_profile_results").put("presentation", presentation)
                .put("behaviors", actions).put("telemetry", context));
    }

    /** The same native action as a retry, with a continuation label and a saved scan position. */
    static JSONObject loadMore(JSONObject layout) throws JSONException {
        return loadMore(layout, "search_older", "search_continue");
    }

    /** A message with a button that asks for the same page again, which then goes on from where it stopped. */
    static JSONObject loadMore(JSONObject layout, String message, String explanation) throws JSONException {
        JSONObject edge = empty(layout);
        JSONObject node = edge.getJSONObject("node");
        node.put("id", "archive_continue");
        node.getJSONObject("presentation")
                .put("message", RecoveryInterceptor.label(message))
                .put("explanation", RecoveryInterceptor.label(explanation))
                .put("ctaButtonText", RecoveryInterceptor.label("search_load_more"));
        return edge;
    }

    static JSONObject list(JSONArray rows, JSONObject layout) throws JSONException {
        String id = rows.getJSONObject(0).getString("id") + "_list";
        JSONObject component = typed("SearchListComponent").put("id", id)
                .put("presentation", typed("SearchListComponentDefaultPresentation"))
                .put("behaviors", new JSONObject().put("header", JSONObject.NULL))
                .put("children", rows).put("telemetry", telemetry(layout));
        return new JSONObject().put("cursor", id).put("node", component);
    }

    static JSONObject grid(JSONArray rows, JSONObject layout) throws JSONException {
        String id = rows.getJSONObject(0).getString("id") + "_grid";
        JSONObject component = typed("SearchGridComponent").put("id", id)
                .put("presentation", typed("SearchGridComponentDefaultPresentation"))
                .put("behaviors", new JSONObject().put("header", JSONObject.NULL))
                .put("children", rows);
        return new JSONObject().put("cursor", id).put("node", component);
    }

    static boolean hasVisualMedia(JSONObject post) {
        if (post == null) return false;
        JSONObject gallery = post.optJSONObject("gallery");
        if (gallery != null) {
            JSONArray items = gallery.optJSONArray("items");
            if (items != null && items.length() > 0) return true;
        }
        JSONObject media = post.optJSONObject("media");
        if (media == null) return false;
        return !media.isNull("still") || !media.isNull("animated")
                || !media.isNull("streaming") || !media.isNull("video");
    }

    static JSONObject mediaChild(ActivityIndex.Item item, JSONObject row, JSONObject layout, boolean allowNsfw)
            throws JSONException {
        if (item.comment) return null;
        JSONObject post = row.optJSONObject("public_post");
        if (post == null) post = ArchiveModel.post(row, ArchivePages.where(Archive.session(), row), AuthorIcons.current());
        if (post == null || !("t3_" + item.post).equals(post.optString("id"))
                || (!allowNsfw && post.optBoolean("isNsfw")) || post.optBoolean("isSpoiler")
                || !ThreadRecovery.allowed(post) || !hasVisualMedia(post)) return null;
        JSONObject sub = post.optJSONObject("subreddit");
        if (sub == null || sub.optBoolean("isQuarantined")) return null;
        JSONObject context = telemetry(layout);
        String postId = post.getString("id");
        String title = post.optString("postTitle", post.optString("title", row.optString("title", "")));
        JSONObject styles = sub.optJSONObject("styles");
        String icon = styles == null || styles.isNull("icon") ? "" : styles.optString("icon", "");
        if (icon.isEmpty() && styles != null && styles.optJSONObject("legacyIcon") != null) {
            icon = styles.optJSONObject("legacyIcon").optString("url", "");
        }
        JSONObject aspect = new JSONObject().put("minimum", 0.5625).put("maximum", 1.7778);
        JSONObject presentation = typed("SearchMediaPostDefaultPresentation")
                .put("communityIconUrl", icon.isEmpty() ? JSONObject.NULL : icon)
                .put("communityName", ArchiveModel.prefixed(item.community))
                .put("title", title)
                .put("displayTags", new JSONArray())
                .put("mediaAspectRatio", aspect);
        JSONObject behaviors = new JSONObject()
                .put("community", behavior("Community", sub.getString("id"), context).put("name", item.community))
                .put("default", behavior("Media", postId, context))
                .put("title", behavior("PDP", postId, context));
        return typed("SearchMediaPost")
                .put("id", item.id)
                .put("post", post)
                .put("presentation", presentation)
                .put("behaviors", behaviors)
                .put("telemetry", context);
    }

    private static JSONObject behavior(String type, String id, JSONObject telemetry) throws JSONException {
        return typed("Search" + type + "NavigationBehavior").put("id", id).put("telemetry", telemetry);
    }

    // Closed communities can have an old quarantine bit on *every* historical post. Only accept a parent
    // from the exact archive already approved for this screen. A live quarantine stays untouched.
    private static boolean sameArchivedCommunity(ActivityIndex.Item item, JSONObject parent) {
        if (item.source == ActivityIndex.Source.ARCHIVE && item.community.equalsIgnoreCase(parent.optString("subreddit"))
                && ActivityRows.closedArchive(parent)) return true;
        ActivityRecovery.Scope scope = Archive.session().activity.archivedCommunity(item.community);
        return scope != null && scope.id != null && scope.id.equalsIgnoreCase(parent.optString("subreddit_id"))
                && item.source == ActivityIndex.Source.ARCHIVE && CommunityPages.enabled();
    }

    static JSONObject child(ActivityIndex.Item item, JSONObject row, JSONObject parent, JSONObject layout) throws JSONException {
        return child(item, row, parent, layout, false);
    }

    static JSONObject child(ActivityIndex.Item item, JSONObject row, JSONObject parent, JSONObject layout,
                            boolean allowNsfw) throws JSONException {
        JSONObject context = telemetry(layout);
        JSONObject post;
        if (!item.comment) {
            post = row.optJSONObject("public_post");
            if (post == null) post = ArchiveModel.post(row, ArchivePages.where(Archive.session(), row), AuthorIcons.current());
        } else {
            post = row.optJSONObject("post_info");
            if (post == null) {
                if (parent == null || !ThreadRecovery.allowed(parent)
                        || (parent.optBoolean("quarantine") && !sameArchivedCommunity(item, parent))
                        || !item.community.equalsIgnoreCase(parent.optString("subreddit"))) return null;
                post = ArchiveModel.post(parent, ArchivePages.where(Archive.session(), parent), AuthorIcons.current());
                if (post != null) post.put("title", post.getString("postTitle"));
            }
        }
        if (post == null || !("t3_" + item.post).equals(post.optString("id"))
                || (!allowNsfw && post.optBoolean("isNsfw"))
                || (!allowNsfw && post.optBoolean("isSpoiler"))
                || !ThreadRecovery.allowed(post)) return null;
        JSONObject sub = post.optJSONObject("subreddit");
        if (sub == null || sub.optBoolean("isQuarantined")) return null;
        JSONObject pdp = behavior("PDP", post.getString("id"), context);
        JSONObject behaviors = new JSONObject().put("community", behavior("Community", sub.getString("id"), context)
                .put("name", item.community)).put("profile", JSONObject.NULL);
        String kind = item.comment ? "Comment" : "Post";
        JSONObject child = typed("Search" + kind).put("id", item.id).put("telemetry", context)
                .put("presentation", typed("Search" + kind + "DefaultPresentation").put("displayTags", new JSONArray()))
                .put("behaviors", behaviors);
        if (item.comment) {
            JSONObject comment = row.optJSONObject("public_comment");
            String url = "https://www.reddit.com/comments/" + item.post + "/_/" + item.id.substring(3) + "/";
            if (comment == null) {
                comment = ArchiveModel.comment(row, parent, AuthorIcons.current());
                if (comment == null) return null;
                comment.put("authorInfo", searchPerson(row, AuthorIcons.current())).put("postInfo", post)
                        .put("parent", new JSONObject().put("id", row.optString("parent_id", post.getString("id"))));
            }
            behaviors.put("default", behavior("Comment", item.id, context)
                    .put("url", url))
                    .put("post", pdp).put("postComments", pdp).put("postAuthor", JSONObject.NULL);
            child.put("comment", comment);
        } else {
            behaviors.put("default", pdp).put("thumbnail", pdp);
            child.put("post", post);
        }
        return child;
    }

    private static final int[] ICON_WIDTHS = {24, 32, 48, 64, 72, 96, 128, 144, 192, 288, 384};

    /**
     * Minimal searchPersonFragment for archived and saved comments. Native SearchComment drops a child when
     * authorInfo is missing (saved comments from the SDUI feed carry no author), so a deleted/empty author still
     * gets Reddit's deleted-account placeholder instead of null.
     */
    static JSONObject searchPerson(JSONObject row, ArchiveModel.Icons icons) throws JSONException {
        String author = row.optString("author", "");
        if (ArchiveModel.deletedName(author)) author = "[deleted]";
        String fullname = row.optString("author_fullname", "");
        String id = fullname.matches("t2_[a-z0-9]{1,13}") ? fullname : "t2_0";
        String avatar = ArchiveModel.avatar(author, icons);
        JSONObject person = typed("Redditor")
                .put("id", id)
                .put("name", author)
                .put("prefixedName", "u/" + author)
                .put("isFollowed", false)
                .put("isAcceptingFollowers", false)
                .put("karma", JSONObject.NULL)
                .put("profile", new JSONObject()
                        .put("isNsfw", false)
                        .put("createdAt", ArchiveModel.iso(0))
                        .put("styles", new JSONObject()
                                .put("legacyIcon", new JSONObject().put("url", avatar))))
                .put("attributes", new JSONObject()
                        .put("redditHandleInfo", new JSONObject()
                                .put("displayName", author)
                                .put("prefixedUsername", "u/" + author)
                                .put("username", author))
                        .put("verificationStatus", "NONE"));
        for (int width : ICON_WIDTHS) {
            person.put("icon_" + width, typed("MediaSource").put("url", avatar)
                    .put("dimensions", new JSONObject().put("width", width).put("height", width)));
        }
        return person;
    }
}
