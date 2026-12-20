package app.variablenine.archive.gql;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

import app.variablenine.archive.core.Text;
import app.variablenine.archive.core.Times;
import app.variablenine.archive.merge.Merger;
import app.variablenine.archive.shift.Thing;

/**
 * The Comments tab of a profile.
 *
 * <p>The app asks with the operation {@code SubmittedComments} and gets</p>
 * <pre>
 * {"data":{"redditorInfoByName":{"__typename":"Redditor","comments":{
 *   "pageInfo":{"__typename":"PageInfo","hasNextPage":true,"endCursor":".."},
 *   "edges":[{"node":{"__typename":"Comment","id":"t1_..","createdAt":"..","score":1,
 *     "content":{"preview":"..","richtextMedia":null},"voteState":"NONE",
 *     "postInfo":{"__typename":"SubredditPost","id":"t3_..","title":"..",
 *       "subreddit":{"prefixedName":"r/.."}}}}]}}}}
 * </pre>
 * <p>For a person who hides their comments the list is empty or missing, and the app
 * then shows a line saying so in place of the list. With at least one row in the list
 * the app shows the list.</p>
 */
public final class Comments implements Feed {

    public static final String OPERATION = "SubmittedComments";

    private static final String BEFORE = "{\"data\":{\"redditorInfoByName\":{\"__typename\":\"Redditor\",\"comments\":";
    private static final String AFTER = "}}}";

    @Override
    public boolean posts() {
        return false;
    }

    @Override
    public boolean community() {
        return false;
    }

    @Override
    public boolean archiveOnly() {
        return false;
    }

    @Override
    public boolean unwanted(Thing thing, Notes notes) {
        return false;
    }

    @Override
    public String user(JSONObject variables) {
        // The archive's list is sorted by time and reaches back to the start. Only a list
        // of the same kind can take its rows. The app asks for no other kind here.
        if (!"NEW".equals(variables.opt("sort"))) return null;
        Object range = variables.opt("range");
        if (range != null && range != JSONObject.NULL && !"ALL".equals(range)) return null;
        Object name = variables.opt("name");
        return name instanceof String ? (String) name : null;
    }

    /** The request for comments is the same for everybody's profile. */
    @Override
    public Boolean own(JSONObject variables) {
        return null;
    }

    @Override
    public Page read(String text) {
        JsonText.check(text);
        if (ListPage.failed(text)) return null;
        int[] person = JsonText.find(text, "data", "redditorInfoByName");
        if (person == null || !ListPage.isText(text, JsonText.member(text, person, "__typename"), "Redditor")) {
            return null;
        }
        int[] comments = JsonText.member(text, person, "comments");
        if (comments == null) return null;
        return ListPage.read(text, comments, Comments::entry);
    }

    @Override
    public Page none() {
        return ListPage.none();
    }

    private static Merger.Live<String> entry(String edge) {
        String id = null;
        long created = Merger.UNTIMED;
        try {
            JSONObject node = new JSONObject(edge).optJSONObject("node");
            if (node != null && "Comment".equals(node.opt("__typename"))) {
                Object full = node.opt("id");
                if (full instanceof String && ((String) full).startsWith("t1_")
                        && Thing.isId(((String) full).substring(3))) {
                    id = ((String) full).substring(3);
                    Object time = node.opt("createdAt");
                    if (time instanceof String) created = Times.parse((String) time);
                }
            }
        } catch (Exception e) {
            // An entry that is not understood stays where Reddit put it. With an id it is
            // still known to be on the page, so it is not added a second time.
            created = Merger.UNTIMED;
        }
        return new Merger.Live<>(id, created, edge);
    }

    @Override
    public String write(Page page, Merger.Result<String, Thing> result, Notes notes) throws Exception {
        StringBuilder edges = new StringBuilder(4096).append('[');
        for (Merger.Row<String, Thing> row : result.rows) {
            if (edges.length() > 1) edges.append(',');
            edges.append(row.archived == null ? row.live : edge(row.archived, notes));
        }
        edges.append(']');
        return ((ListPage) page).write(edges, result.next, BEFORE, AFTER);
    }

    /** A row for a comment that only the archive has. */
    private static String edge(Thing comment, Notes notes) throws Exception {
        Fate fate = Fate.of(comment, notes);
        JSONObject now = notes.now.get(comment.id);

        // What Reddit says now beats what the archive saw once, where Reddit still says anything.
        long score = comment.score;
        Object vote = "NONE";
        if (now != null) {
            Object s = now.opt("score");
            if (s instanceof Number) score = ((Number) s).longValue();
            Object v = now.opt("voteState");
            if ("UP".equals(v) || "DOWN".equals(v)) vote = v;
        }

        String title = comment.linkTitle != null ? comment.linkTitle : notes.titles.get(comment.linkId);
        if (title == null) title = Text.titleFromPermalink(comment.permalink);
        JSONObject post = new JSONObject();
        // A post on someone's own profile has no community. The archive files it under "u_name".
        boolean onProfile = comment.subreddit == null || comment.subreddit.startsWith("u_");
        post.put("__typename", onProfile ? "ProfilePost" : "SubredditPost");
        post.put("id", "t3_" + comment.linkId);
        post.put("title", title == null ? JSONObject.NULL : Text.line(title));
        if (!onProfile) post.put("subreddit", new JSONObject().put("prefixedName", "r/" + comment.subreddit));

        // For a comment that is up, Reddit's text of today: it may have been edited since.
        String words = null;
        if (fate.live) {
            JSONObject current = now.optJSONObject("content");
            Object preview = current == null ? null : current.opt("preview");
            if (preview instanceof String && !((String) preview).trim().isEmpty()) {
                words = Text.shortened((String) preview);
            }
        }
        if (words == null) words = Text.preview(comment.body);

        JSONObject content = new JSONObject();
        content.put("preview", fate.label + words);
        content.put("richtextMedia", JSONObject.NULL);

        JSONObject node = new JSONObject();
        node.put("__typename", "Comment");
        node.put("id", "t1_" + comment.id);
        node.put("createdAt", Times.format(comment.created));
        node.put("score", ListPage.whole(score, Integer.MIN_VALUE));
        node.put("content", content);
        node.put("voteState", vote);
        node.put("postInfo", post);
        // The app asks for view counts with every comment. Reddit has them for one's own only.
        node.put("commentStats", JSONObject.NULL);
        return new JSONObject().put("node", node).toString();
    }

    @Override
    public String lookupOperation() {
        return "LiveCommentsByIds";
    }

    @Override
    public String lookupId() {
        return "ba2ce61f0fa279306fdd176a8a3b304fffbfe4af89688bfacaf9037478b8387e";
    }

    @Override
    public JSONObject lookupVariables(List<String> comments) throws Exception {
        JSONArray ids = new JSONArray();
        for (String comment : comments) ids.put("t1_" + comment);
        return new JSONObject()
                .put("ids", ids)
                // The one switch the question cannot do without. The others only add to
                // the answer: awards, avatars, video. None of it is looked at here.
                .put("includePremiumAvatarTreatment", false)
                .put("includeAwards", false)
                .put("includeIsGildable", false)
                .put("includeExtendedVideoAsset", false)
                .put("includeMuxedMp4s", false)
                .put("includeRedditHandleInfo", false)
                .put("includeVerificationStatus", false);
    }

    @Override
    public LookupAnswer readLookup(String text) throws Exception {
        return ListPage.byId(text, "commentsByIds", "t1_");
    }

    /**
     * Reddit's answer about a comment does not say whether the comment is kept from the
     * person who asks. Its answer about the post the comment is under does.
     */
    @Override
    public boolean withheld(Thing thing, Notes notes) {
        return Fate.keptBack(notes.posts.get(thing.linkId));
    }

    @Override
    public boolean answered(Thing thing, Notes notes) {
        return Fate.understood(notes.postsAsked.contains(thing.linkId), notes.posts.get(thing.linkId));
    }

    /**
     * A comment has no mark of its own. It counts by the post it is under: by what
     * Reddit says today about that post and about the community or the profile it is
     * in, by the mark the archive stored with the comment, where it stored one, and by
     * the archive's record of the post, where that was asked for. They were looked at
     * at different times, and a post is often marked some time after it was made.
     */
    @Override
    public Boolean mature(Thing thing, Notes notes) {
        JSONObject now = notes.posts.get(thing.linkId);
        Boolean record = notes.mature.get(thing.linkId);
        if (thing.over18 || Boolean.TRUE.equals(record) || Fate.saysMature(now)) return true;
        // A post that Reddit returns is marked as Reddit says today. If Reddit returns it
        // without a word about its mark, nobody said: the archive's word may be older.
        if (Fate.returned(now)) return Boolean.FALSE.equals(now.opt("isNsfw")) ? Boolean.FALSE : null;
        // A post that Reddit does not return: the archive's word, if it has one.
        return (thing.over18Known || record != null) ? Boolean.FALSE : null;
    }
}
