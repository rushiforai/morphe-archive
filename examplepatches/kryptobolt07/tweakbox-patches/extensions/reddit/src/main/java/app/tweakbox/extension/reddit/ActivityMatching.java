package app.tweakbox.extension.reddit;
import static app.tweakbox.extension.reddit.ActivityFilters.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.time.Instant;

final class ActivityMatching {
    private ActivityMatching() {}

    static boolean matchesNode(State state, JSONObject node, boolean comments, boolean isNative,
                               ActivityBadges.Kind badge) {
        if (state == null || node == null) return true;
        FeedFilter.Row facts = FeedFilter.fromNode(node, community(node));
        state.more.see(facts);
        if (!state.filtersItems(!comments)) return true;
        if (!matchesActivity(state, isNative, badge)) return false;
        if (!state.more.matches(facts, comments)) return false;
        if (!FeedCalendar.matches(state.dates, ActivityRows.edgeTime(node, comments))) return false;
        long cutoff = state.minTimestamp(Instant.now().getEpochSecond());
        if (cutoff > 0) {
            long time = ActivityRows.edgeTime(node, comments);
            if (time > 0 && time < cutoff) return false;
        }
        if (!comments && state.postType != PostType.ALL) {
            return classifyNode(node) == state.postType;
        }
        return true;
    }

    static boolean matchesRecord(State state, JSONObject row, boolean comments, ActivityBadges.Kind badge) {
        if (state == null || row == null) return true;
        FeedFilter.Row facts = FeedFilter.fromRecord(row);
        state.more.see(facts);
        if (!state.filtersItems(!comments)) return true;
        if (!matchesActivity(state, false, badge)) return false;
        if (!state.more.matches(facts, comments)) return false;
        if (!FeedCalendar.matches(state.dates, row.optLong("created_utc"))) return false;
        long cutoff = state.minTimestamp(Instant.now().getEpochSecond());
        if (cutoff > 0) {
            long time = row.optLong("created_utc", 0);
            if (time > 0 && time < cutoff) return false;
        }
        if (!comments && state.postType != PostType.ALL) {
            return classifyRecord(row) == state.postType;
        }
        return true;
    }

    static String community(JSONObject node) {
        JSONObject post = node.optJSONObject("postInfo");
        if (post == null) post = node.optJSONObject("post");
        JSONObject sub = (post == null ? node : post).optJSONObject("subreddit");
        if (sub != null) return sub.optString("prefixedName", sub.optString("name")).replaceFirst("(?i)^r/", "");
        JSONArray cells = node.optJSONArray("cells");
        for (int i = 0; cells != null && i < cells.length(); i++) {
            JSONObject cell = cells.optJSONObject(i);
            if (cell == null) continue;
            if (cell.optJSONObject("metadataCell") != null) cell = cell.optJSONObject("metadataCell");
            String label = cell.optString("detailsString", cell.optString("subredditName"));
            if (label.startsWith("r/")) return label.substring(2);
            if (label.matches("u/[A-Za-z0-9_-]{2,30}")) return "u_" + label.substring(2);
        }
        return CommentCommunities.of(node.optString("id"));
    }

    private static boolean matchesActivity(State state, boolean isNative, ActivityBadges.Kind badge) {
        switch (state.activity) {
            case HIDDEN:
                return !isNative && badge == ActivityBadges.Kind.HIDDEN;
            case ARCHIVE:
                return !isNative && (badge == ActivityBadges.Kind.ARCHIVE
                        || badge == ActivityBadges.Kind.REMOVED || badge == ActivityBadges.Kind.DELETED);
            default:
                return true;
        }
    }

    static PostType classifyNode(JSONObject node) {
        JSONArray cells = node.optJSONArray("cells");
        if (cells == null) return PostType.TEXT;

        for (int i = 0; i < cells.length(); i++) {
            JSONObject cell = cells.optJSONObject(i);
            if (cell == null) continue;
            String type = cell.optString("__typename", "");
            if ("GalleryCell".equals(type)) return PostType.GALLERY;
            if (type.contains("Video") || type.contains("Gif")) return PostType.VIDEO;
            if ("ImageCell".equals(type) || "MediaCell".equals(type)) return PostType.IMAGE;
            if ("LinkCell".equals(type) || "OutboundLinkCell".equals(type)) return PostType.LINK;
            if ("CrossPostCell".equals(type)) return PostType.CROSSPOST;
        }
        return PostType.TEXT;
    }

    static PostType classifyRecord(JSONObject row) {
        if (!row.isNull("crosspost_parent_list") || Crossposts.reference(row) != null) return PostType.CROSSPOST;
        JSONArray gallery = row.optJSONArray("gallery");
        if ((gallery != null && gallery.length() > 1) || row.optBoolean("is_gallery")
                || row.optJSONObject("gallery_data") != null) {
            return PostType.GALLERY;
        }
        if (row.optBoolean("is_video") || "hosted:video".equals(row.optString("post_hint"))
                || "rich:video".equals(row.optString("post_hint"))) {
            return PostType.VIDEO;
        }
        String url = row.optString("url", "");

        if ("image".equals(row.optString("post_hint"))
                || url.matches("(?i)^https?://.+\\.(?:jpg|jpeg|png|webp|gif)(?:\\?.*)?$")) {
            return PostType.IMAGE;
        }
        if (!row.optBoolean("is_self", true) && !url.isEmpty()) {
            return PostType.LINK;
        }
        return PostType.TEXT;
    }

    // ---- Native Feed Options bottom sheet integration (FeedOptionsPatch.kt) --------------------

    /** A row of Saved, Hidden, Upvoted or Downvoted. Shows its names to the pickers whether or not it matches. */
    static boolean matchesList(State state, ListRecord row, boolean comments) {
        if (state == null || row == null) return true;
        JSONObject meta = row.meta();
        FeedFilter.Row facts = FeedFilter.fromRecord(meta);
        if (facts == null) {
            facts = new FeedFilter.Row(row.community, row.author, "", Boolean.valueOf(row.adult), null, -1, -1, false);
        } else if (facts.community.isEmpty() || facts.author.isEmpty() || facts.nsfw == null) {
            String vote = facts.vote;
            facts = new FeedFilter.Row(facts.community.isEmpty() ? row.community : facts.community,
                    facts.author.isEmpty() ? row.author : facts.author, facts.site,
                    facts.nsfw != null ? facts.nsfw : Boolean.valueOf(row.adult), facts.spoiler, facts.score, facts.comments,
                    facts.self);
            facts.vote = vote;
        }
        state.more.see(facts);
        if (!state.filtersItems(!comments)) return true;
        if (!state.more.matches(facts, comments)) return false;
        if (!FeedCalendar.matches(state.dates, row.created)) return false;
        long cutoff = state.minTimestamp(Instant.now().getEpochSecond());
        if (cutoff > 0 && row.created > 0 && row.created < cutoff) return false;
        return comments || state.postType == PostType.ALL || listType(row, meta) == state.postType;
    }

    static PostType listType(ListRecord row, JSONObject meta) {
        if (meta != null && (!meta.isNull("crosspost_parent_list") && meta.has("crosspost_parent_list")
                || Crossposts.reference(meta) != null)) return PostType.CROSSPOST;
        switch (row.type) {
            case "IMAGE": return PostType.IMAGE;
            case "GIF": case "VIDEO": case "EMBED": return PostType.VIDEO;
            case "GALLERY": return PostType.GALLERY;
            case "LINK": return PostType.LINK;
            default: return PostType.TEXT;
        }
    }
}
