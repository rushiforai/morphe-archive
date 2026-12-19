package app.variablenine.archive.gql;

import org.json.JSONArray;
import org.json.JSONObject;

import app.variablenine.archive.core.Times;

/**
 * Builds what Reddit answers when the app asks for the comments of a post: the fields
 * the app's request names, in the order of that request.
 *
 * <p>What Reddit's server really sends for a removed comment was never seen while this
 * was written. The entries here are the forms the app's own code can read: a gap (a
 * {@code DeletedComment}), and a comment that is marked as removed.</p>
 */
public final class ThreadSample {

    /** The post, with t3_. */
    public String post = "t3_post1";
    /** Whether Reddit marks the post as mature. Null: the answer does not say. */
    public Boolean mature = Boolean.FALSE;
    public final JSONArray trees = new JSONArray();
    /** When the comments were made that are made without a time: one a minute from here. */
    private long clock = 1_800_000_000L;

    private JSONObject entry(int depth, String parent, JSONObject node) throws Exception {
        JSONObject entry = new JSONObject();
        entry.put("depth", depth);
        entry.put("more", JSONObject.NULL);
        entry.put("parentId", parent == null ? JSONObject.NULL : parent);
        entry.put("node", node == null ? JSONObject.NULL : node);
        entry.put("childCount", 0);
        trees.put(entry);
        return entry;
    }

    /**
     * A comment Reddit shows.
     *
     * @param parent what it answers, with t1_. Null: the post.
     * @return the comment, for a test to change
     */
    public JSONObject comment(int depth, String parent, String id, String author, String text) throws Exception {
        long created = clock;
        clock += 60;
        JSONObject node = new JSONObject();
        node.put("__typename", "Comment");
        node.put("id", "t1_" + id);
        node.put("createdAt", Times.format(created));
        node.put("editedAt", JSONObject.NULL);
        node.put("isAdminTakedown", false);
        node.put("isRemoved", false);
        node.put("removedByCategory", JSONObject.NULL);
        node.put("isLocked", false);
        node.put("isGildable", true);
        node.put("isInitiallyCollapsed", false);
        node.put("initiallyCollapsedReason", JSONObject.NULL);
        node.put("content", content(text));
        node.put("isTranslatable", false);
        node.put("languageCode", "en");
        node.put("authorInfo", redditor(author));
        node.put("authorCommunityBadge", JSONObject.NULL);
        node.put("score", 7);
        node.put("voteState", "UP");
        node.put("authorFlair", JSONObject.NULL);
        node.put("isSaved", true);
        node.put("isStickied", false);
        node.put("isScoreHidden", false);
        node.put("awardings", new JSONArray());
        node.put("isArchived", false);
        node.put("distinguishedAs", JSONObject.NULL);
        node.put("permalink", "/r/test/comments/" + post.substring(3) + "/a_post/" + id + "/");
        node.put("isOP", false);
        node.put("isCommercialCommunication", false);
        entry(depth, parent, node);
        return node;
    }

    public static JSONObject content(String text) throws Exception {
        JSONObject paragraph = new JSONObject().put("e", "par")
                .put("c", new JSONArray().put(new JSONObject().put("e", "text").put("t", text)));
        JSONObject content = new JSONObject();
        content.put("__typename", "Content");
        content.put("markdown", text);
        content.put("preview", text);
        content.put("richtext", new JSONObject().put("document", new JSONArray().put(paragraph)).toString());
        content.put("typeHint", "RTJSON");
        content.put("richtextMedia", JSONObject.NULL);
        content.put("translationInfo", JSONObject.NULL);
        return content;
    }

    public static JSONObject redditor(String name) throws Exception {
        return new JSONObject().put("__typename", "Redditor").put("id", "t2_" + name.toLowerCase())
                .put("name", name).put("isBlocked", false).put("isCakeDayNow", false)
                .put("isPremiumAvatarTreatment", false).put("attributes", JSONObject.NULL)
                .put("iconSmall", new JSONObject().put("url", "https://styles.redditmedia.com/icon.png"))
                .put("snoovatarIcon", JSONObject.NULL).put("profile", new JSONObject().put("isNsfw", false))
                .put("accountType", "USER");
    }

    /** An account that was deleted, as the author of a comment. */
    public static JSONObject deleted() throws Exception {
        return new JSONObject().put("__typename", "DeletedRedditor").put("id", "t2_gone").put("name", "[deleted]");
    }

    /** An account that is suspended, as the author of a comment. */
    public static JSONObject suspended(String name) throws Exception {
        return new JSONObject().put("__typename", "UnavailableRedditor").put("id", "t2_susp").put("name", name);
    }

    /** The words a community shows next to a name, with the pieces the app draws them from. */
    public static JSONObject flair(String words, boolean pieces) throws Exception {
        JSONObject flair = new JSONObject().put("__typename", "AuthorFlair").put("text", words);
        flair.put("richtext", pieces ? new JSONArray().put(new JSONObject().put("e", "text").put("t", words))
                .toString() : JSONObject.NULL);
        flair.put("textColor", "LIGHT");
        flair.put("template", new JSONObject().put("id", "tpl").put("backgroundColor", "#ff0000"));
        return flair;
    }

    /**
     * A comment that is gone and has answers: Reddit shows a gap for it.
     *
     * @param category DELETED, MODERATOR or REDDIT. Null: Reddit does not say.
     */
    public JSONObject gap(int depth, String parent, String category) throws Exception {
        long created = clock;
        clock += 60;
        JSONObject node = new JSONObject();
        node.put("__typename", "DeletedComment");
        node.put("isInitiallyCollapsed", true);
        node.put("createdAt", Times.format(created));
        node.put("removedByCategory", category == null ? JSONObject.NULL : category);
        node.put("moderationInfo", JSONObject.NULL);
        entry(depth, parent, node);
        return node;
    }

    /** The line that stands for answers that are not loaded yet. */
    public JSONObject more(int depth, String parent, int count) throws Exception {
        JSONObject entry = entry(depth, parent, null);
        entry.put("more", new JSONObject().put("count", count).put("cursor", "cursor-" + trees.length())
                .put("isTooDeepForCount", false));
        return entry;
    }

    private JSONObject forest() throws Exception {
        return new JSONObject().put("__typename", "CommentForest").put("appliedSort", "CONFIDENCE")
                .put("trees", trees);
    }

    private JSONObject postInfo() throws Exception {
        JSONObject info = new JSONObject().put("__typename", "SubredditPost").put("id", post);
        if (mature != null) info.put("isNsfw", mature);
        info.put("isLocked", false).put("title", "A post");
        return info;
    }

    /** The answer to the request for the comments of a post. */
    public String text() throws Exception {
        JSONObject info = postInfo();
        info.put("commentForest", forest().put("pageInfo",
                new JSONObject().put("commentCount", trees.length()).put("hasNextPage", false)));
        info.put("commentCount", trees.length());
        return new JSONObject().put("data", new JSONObject().put("postInfoById", info)).toString();
    }

    /** The answer the app gets for the next part of the comments: it comes without a word about the post. */
    public String nextText() throws Exception {
        JSONObject info = new JSONObject().put("__typename", "SubredditPost");
        info.put("commentForest", forest().put("pageInfo",
                new JSONObject().put("commentCount", trees.length()).put("hasNextPage", false)));
        info.put("commentCount", trees.length());
        return new JSONObject().put("data", new JSONObject().put("postInfoById", info)).toString();
    }

    /** The answer to the request for one comment and what answers it. */
    public String textOfComment() throws Exception {
        JSONObject comment = new JSONObject().put("postInfo", postInfo()).put("children", forest());
        return new JSONObject().put("data", new JSONObject().put("commentById", comment)).toString();
    }

    /** The entries of an answer, as the app would go through them. */
    public static JSONArray treesOf(String answer) throws Exception {
        JSONObject data = new JSONObject(answer).getJSONObject("data");
        if (data.has("postInfoById")) {
            return data.getJSONObject("postInfoById").getJSONObject("commentForest").getJSONArray("trees");
        }
        return data.getJSONObject("commentById").getJSONObject("children").getJSONArray("trees");
    }

    /** The comment with this id, without t1_, in an answer. Null: it is not in it. */
    public static JSONObject nodeOf(String answer, String id) throws Exception {
        JSONArray trees = treesOf(answer);
        for (int i = 0; i < trees.length(); i++) {
            JSONObject node = trees.getJSONObject(i).optJSONObject("node");
            if (node != null && ("t1_" + id).equals(node.optString("id"))) return node;
        }
        return null;
    }
}
