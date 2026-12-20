package app.variablenine.archive.net;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import app.variablenine.archive.core.Times;
import okhttp3.Headers;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.Buffer;

/**
 * Stands in for Reddit's server, and for the way the Reddit app reaches it: as the
 * last interceptor of the client, one that answers by itself and never calls the chain
 * on. The app's last interceptor does the same, handing the request to another network
 * library.
 *
 * <p>What Reddit's server really answers was never seen while this was written. The
 * answers here are built from what the app's own code can read.</p>
 */
final class FakeReddit implements Interceptor {

    /** The ids under which Reddit's server knows the two questions about things by their ids. */
    static final String COMMENTS_BY_IDS = "ba2ce61f0fa279306fdd176a8a3b304fffbfe4af89688bfacaf9037478b8387e";
    static final String POSTS_BY_IDS = "39a31c427cbab8f889ab5b57b2c048bd6fc331646ca2efe6d89e89d8b952a7e5";

    /** One comment as Reddit lists it. */
    static final class Listed {
        final String id;
        final long created;
        final String text;

        Listed(String id, long created, String text) {
            this.id = id;
            this.created = created;
            this.text = text;
        }
    }

    /** One post as Reddit lists it. */
    static final class Post {
        final String id;
        final long created;
        final String title;
        /** Reddit says so on the row. */
        boolean pinned;
        /** The row comes as one object instead of as a group of cells. */
        boolean preview;

        Post(String id, long created, String title) {
            this.id = id;
            this.created = created;
            this.title = title;
        }
    }

    /** What the profile lists, newest first. */
    final List<Listed> comments = new ArrayList<>();
    /** What the profile lists, in the order Reddit hands it out: pinned posts first, then newest first. */
    final List<Post> posts = new ArrayList<>();
    int pageSize = 25;
    /**
     * "list", "null" (no list at all), "banner" (posts only: the line for a person who
     * hides their posts, in place of posts), "empty-banner" (the line for a person who
     * has no posts)
     */
    String shape = "list";
    /** Entries that are neither posts nor banners, put at the top of the first page of posts. */
    final List<String> extraEdges = new ArrayList<>();
    /** Status to answer with. */
    int status = 200;
    /** Answer with this text, whatever is asked. */
    String canned;
    /** If set: {@link #canned} is the answer to this operation alone, and the others are answered as ever. */
    String cannedFor;

    /**
     * What Reddit says about a thing that is asked for by its id, by id with t1_ or t3_:
     * a JSON object as text, or "null" for an empty place in the answer. A thing that is
     * not in here is answered as up if the profile lists it, and left out otherwise.
     */
    final Map<String, String> byId = new ConcurrentHashMap<>();
    /**
     * How questions by id are answered: "ok", "errors", "down" (status 500), "no-list",
     * "first10" (only the first ten things of each question), "nulls" (an empty place
     * for a thing Reddit does not return, instead of leaving it out)
     */
    volatile String lookups = "ok";
    /**
     * If set: {@link #lookups} and {@link #lookupDelayMs} are about the questions with
     * this operation alone, LiveCommentsByIds or PostsByIds. The questions with the other
     * are answered at once, as "ok".
     */
    volatile String lookupsOf;
    /** How long Reddit takes to answer a question by id. */
    volatile long lookupDelayMs;
    /** If set: only the question that asks about this id, with t1_ or t3_, takes that long. */
    volatile String slowFor;
    /** How long Reddit takes to answer a request for a list. */
    volatile long listDelayMs;
    /** Questions by id that were given up while Reddit took its time over them. */
    final AtomicInteger givenUp = new AtomicInteger();
    /** The most questions by id that were with Reddit at the same time. */
    volatile int mostAtOnce;
    private int atOnce;

    final List<JSONObject> bodies = new ArrayList<>();
    final List<Headers> headers = new ArrayList<>();

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        String out;
        int code = status;
        try {
            Buffer buffer = new Buffer();
            request.body().writeTo(buffer);
            JSONObject body = new JSONObject(buffer.readUtf8());
            synchronized (this) {
                bodies.add(body);
                headers.add(request.headers());
            }
            String operation = body.getString("operationName");
            String id = body.getJSONObject("extensions").getJSONObject("persistedQuery").getString("sha256Hash");
            JSONObject variables = body.getJSONObject("variables");
            if (!operation.equals(request.header("X-APOLLO-OPERATION-NAME"))
                    || !id.equals(request.header("X-APOLLO-OPERATION-ID"))) {
                out = "{\"errors\":[{\"message\":\"header and body disagree\"}],\"data\":null}";
            } else if (canned != null && (cannedFor == null || cannedFor.equals(operation))) {
                out = canned;
            } else if (operation.equals("SubmittedComments")) {
                takeTime(chain, listDelayMs, false);
                out = comments(variables);
            } else if (operation.equals("SubmittedPostsFeedSdui")) {
                takeTime(chain, listDelayMs, false);
                out = posts(variables);
            } else if (operation.equals("SubredditFeedSdui")) {
                takeTime(chain, listDelayMs, false);
                out = community(variables);
            } else if (operation.equals("LiveCommentsByIds") || operation.equals("PostsByIds")) {
                boolean ofComments = operation.equals("LiveCommentsByIds");
                String slow = slowFor;
                boolean quick = slow != null && !variables.getJSONArray("ids").toString().contains('"' + slow + '"');
                String only = lookupsOf;
                boolean meant = only == null || only.equals(operation);
                String how = meant ? lookups : "ok";
                takeTime(chain, quick || !meant ? 0 : lookupDelayMs, true);
                if (how.equals("down")) {
                    code = 500;
                    out = "upstream error";
                } else if (how.equals("errors")) {
                    out = "{\"errors\":[{\"message\":\"PersistedQueryNotFound\"}],\"data\":null}";
                } else if (how.equals("no-list")) {
                    out = "{\"data\":{\"" + (ofComments ? "commentsByIds" : "postsInfoByIds") + "\":null}}";
                } else {
                    out = byIds(variables, ofComments, how);
                }
            } else {
                out = "{\"errors\":[{\"message\":\"unknown operation\"}],\"data\":null}";
            }
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException(e);
        }
        return new Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_2)
                .code(code)
                .message(code == 200 ? "OK" : "Error")
                .header("Content-Type", "application/json; charset=utf-8")
                .header("Content-Length", "12345")
                .header("x-reddit-something", "kept")
                .body(ResponseBody.create(out, MediaType.parse("application/json; charset=utf-8")))
                .build();
    }

    /**
     * Takes as long as Reddit takes. The call ends early when it is given up, and ends
     * the way a call that was given up ends in the app: the app's network code looks
     * every half second whether a call is still wanted, here it is every few milliseconds.
     */
    private void takeTime(Chain chain, long ms, boolean lookup) throws IOException {
        if (lookup) {
            synchronized (this) {
                atOnce++;
                if (atOnce > mostAtOnce) mostAtOnce = atOnce;
            }
        }
        try {
            long until = System.nanoTime() + ms * 1_000_000;
            while (System.nanoTime() - until < 0) {
                if (chain.call().isCanceled()) {
                    if (lookup) givenUp.incrementAndGet();
                    throw new IOException("Canceled");
                }
                try {
                    Thread.sleep(5);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IOException("interrupted");
                }
            }
        } finally {
            if (lookup) {
                synchronized (this) {
                    atOnce--;
                }
            }
        }
    }

    private static int from(JSONObject variables) throws Exception {
        if (!variables.has("after") || variables.isNull("after")) return 0;
        String after = variables.getString("after");
        // A cursor that Reddit did not make itself is an error, as it would be at Reddit.
        if (!after.matches("r\\d+")) return -1;
        return Integer.parseInt(after.substring(1));
    }

    private String comments(JSONObject variables) throws Exception {
        if (shape.equals("null")) {
            return "{\"data\":{\"redditorInfoByName\":{\"__typename\":\"Redditor\",\"comments\":null}}}";
        }
        int from = from(variables);
        if (from < 0) return "{\"errors\":[{\"message\":\"bad cursor\"}],\"data\":null}";
        int to = Math.min(comments.size(), from + pageSize);
        StringBuilder edges = new StringBuilder();
        for (int i = from; i < to; i++) {
            Listed c = comments.get(i);
            if (edges.length() > 0) edges.append(" ,\n");
            edges.append(edge(c));
        }
        boolean more = to < comments.size();
        // Written the way a server may write it and no JSON library would: odd spacing, a
        // number in exponent form, a field no app version knows. All of it has to arrive unchanged.
        return "{ \"data\" : {\"redditorInfoByName\":{\"__typename\":\"Redditor\",\"comments\":{"
                + "\"pageInfo\":{\"__typename\":\"PageInfo\",\"hasNextPage\":" + more + ",\"endCursor\":"
                + (more ? "\"r" + to + "\"" : "null") + "},\"futureField\":1.50e2,"
                + "\"edges\":[" + edges + "]}}} }";
    }

    static String edge(Listed c) {
        return "{\"node\":{\"__typename\":\"Comment\",\"id\":\"t1_" + c.id + "\",\"createdAt\":\""
                + Times.format(c.created) + "\",\"score\":7.0,"
                + "\"content\":{\"preview\":" + JSONObject.quote(c.text) + ",\"richtextMedia\":null},"
                + "\"voteState\":\"NONE\",\"postInfo\":{\"__typename\":\"SubredditPost\",\"id\":\"t3_post1\","
                + "\"title\":\"A post\",\"subreddit\":{\"prefixedName\":\"r/test\"}},\"commentStats\":null}}";
    }

    private String posts(JSONObject variables) throws Exception {
        if (shape.equals("null")) return "{\"data\":{\"profileFeed\":null}}";
        int from = from(variables);
        if (from < 0) return "{\"errors\":[{\"message\":\"bad cursor\"}],\"data\":null}";
        int to = Math.min(posts.size(), from + pageSize);
        StringBuilder edges = new StringBuilder();
        if (from == 0) {
            for (String extra : extraEdges) edges.append(edges.length() > 0 ? " , " : "").append(extra);
            if (shape.equals("banner")) edges.append(edges.length() > 0 ? "," : "").append(banner("POST_VISITOR_FILTERED"));
            if (shape.equals("empty-banner")) {
                edges.append(edges.length() > 0 ? "," : "").append(banner("POST_VISITOR_UNFILTERED"));
            }
        }
        for (int i = from; i < to; i++) {
            if (edges.length() > 0) edges.append(" ,\n");
            edges.append(edge(posts.get(i)));
        }
        boolean more = to < posts.size();
        return "{ \"data\" : {\"profileFeed\":{\"__typename\":\"SDProfileFeed\",\"elements\":{"
                + "\"pageInfo\":{\"__typename\":\"PageInfo\",\"hasNextPage\":" + more + ",\"endCursor\":"
                + (more ? "\"r" + to + "\"" : "null") + "},\"futureField\":1.50e2,"
                + "\"edges\":[" + edges + "]}}} }";
    }

    /**
     * The list of a community: the same rows in another envelope, which does not say
     * whether there is a next page, and which counts the rows.
     */
    private String community(JSONObject variables) throws Exception {
        if (shape.equals("null")) return "{\"data\":{\"subredditV3\":null}}";
        int from = from(variables);
        if (from < 0) return "{\"errors\":[{\"message\":\"bad cursor\"}],\"data\":null}";
        int to = Math.min(posts.size(), from + pageSize);
        StringBuilder edges = new StringBuilder();
        if (from == 0) {
            for (String extra : extraEdges) edges.append(edges.length() > 0 ? " , " : "").append(extra);
        }
        for (int i = from; i < to; i++) {
            if (edges.length() > 0) edges.append(" ,\n");
            edges.append(edge(posts.get(i)));
        }
        boolean more = to < posts.size();
        return "{ \"data\" : {\"subredditV3\":{\"elements\":{\"dist\":" + (to - from) + ","
                + "\"pageInfo\":{\"endCursor\":" + (more ? "\"r" + to + "\"" : "null") + "},"
                + "\"edges\":[" + edges + "]}}} }";
    }

    /** The line the app shows in place of the posts of a person who has none to show. */
    static String banner(String says) {
        return "{\"__typename\":\"FeedElementEdge\",\"node\":{\"__typename\":\"ProfilesNoContentBannerUnit\","
                + "\"id\":\"profile_no_content_banner\",\"profileNoContentType\":\"" + says + "\","
                + "\"userName\":\"someone\"}}";
    }

    /** A post the way the app's own parser accepts it from Reddit. */
    static String edge(Post p) {
        String full = "t3_" + p.id;
        String created = Times.format(p.created);
        if (p.preview) {
            // Only what is looked at here. The real thing has some thirty more fields.
            return "{\"__typename\":\"FeedElementEdge\",\"node\":{\"__typename\":\"PostPreviewComponent\",\"id\":\""
                    + full + "\",\"post\":{\"__typename\":\"SubredditPost\",\"id\":\"" + full + "\",\"createdAt\":\""
                    + created + "\",\"title\":" + JSONObject.quote(p.title) + ",\"isStickied\":" + p.pinned + "}}}";
        }
        return "{\"__typename\":\"FeedElementEdge\",\"node\":{\"__typename\":\"CellGroup\",\"id\":\"" + full
                + "\",\"groupId\":\"" + full + "\",\"payload\":null,\"adPayload\":null,"
                + "\"groupRecommendationContext\":null,\"cells\":["
                + "{\"__typename\":\"MetadataCell\",\"id\":\"m_" + p.id + "\",\"createdAt\":\"" + created + "\","
                + "\"authorName\":\"u/someone\",\"color\":{\"__typename\":\"NativeCellColor\"},"
                + "\"detailsString\":\"r/test\",\"detailsLink\":null,\"iconPath\":\"https://styles.redditmedia.com/i.png\","
                + "\"iconShape\":\"ROUND\",\"isJoinButtonShown\":false,\"joinSubredditId\":null,"
                + "\"isOverflowButtonHidden\":false,\"mediaPath\":null,\"mediaDomain\":null,\"isRecommended\":false,"
                + "\"statusIndicators\":[" + (p.pinned ? "\"PINNED\"" : "") + "],\"isBrandAffiliate\":false,"
                + "\"modUserNoteLabel\":null,\"trend\":null},"
                + "{\"__typename\":\"TitleCell\",\"id\":\"t_" + p.id + "\",\"title\":" + JSONObject.quote(p.title)
                + ",\"isVisited\":false},"
                + "{\"__typename\":\"ActionCell\",\"id\":\"a_" + p.id + "\",\"isScoreHidden\":false,"
                + "\"isModeratable\":false,\"commentCount\":2,\"score\":7,\"voteState\":\"NONE\",\"shareCount\":null,"
                + "\"crosspostCount\":null,\"isCrosspostable\":true,\"isTranslatable\":false,\"isTranslated\":false,"
                + "\"goldenUpvoteInfo\":null,\"isShareButtonHidden\":false}],"
                + "\"crosspostCells\":[{\"__typename\":\"MetadataCell\"},{\"__typename\":\"TitleCell\"},"
                + "{\"__typename\":\"ActionCell\"}]}}";
    }

    private String byIds(JSONObject variables, boolean ofComments, String lookups) throws Exception {
        JSONArray ids = variables.getJSONArray("ids");
        // The community of a post is named only where the question asks for it, which it
        // does unless it says otherwise. The shell of a deleted post names it whenever the
        // shell says anything at all: see below.
        boolean communities = variables.optBoolean("includeSubredditInPosts", true);
        // What is said about a post that is deleted, or kept from the person who asks, is
        // said only where the question asks for it. Otherwise all that comes back is the
        // name of the kind, without the id of the post.
        boolean shells = variables.optBoolean("includeDeletedPosts", false);
        boolean reasons = variables.optBoolean("includeUnavailablePostReason", false);
        StringBuilder list = new StringBuilder();
        int most = lookups.equals("first10") ? 10 : Integer.MAX_VALUE;
        for (int i = 0; i < ids.length() && i < most; i++) {
            String full = ids.getString(i);
            String says = byId.get(full);
            if (says == null && listed(full, ofComments)) says = ofComments ? comment(full, "up") : post(full, "up");
            if (says != null && !ofComments && !communities && says.startsWith("{\"__typename\":\"SubredditPost\"")) {
                JSONObject without = new JSONObject(says);
                without.remove("subreddit");
                says = without.toString();
            }
            if (says != null && !ofComments) {
                String bare = "{\"__typename\":\"DeletedSubredditPost\"";
                if (!shells && says.startsWith(bare)) says = bare + "}";
                bare = "{\"__typename\":\"UnavailablePost\"";
                if (!reasons && says.startsWith(bare)) says = bare + "}";
            }
            if (says == null && lookups.equals("nulls")) says = "null";
            if (says == null) continue;
            if (list.length() > 0) list.append(',');
            list.append(says);
        }
        return "{\"data\":{\"" + (ofComments ? "commentsByIds" : "postsInfoByIds") + "\":[" + list + "]}}";
    }

    private boolean listed(String full, boolean ofComments) {
        if (ofComments) {
            for (Listed c : comments) if (("t1_" + c.id).equals(full)) return true;
        } else {
            for (Post p : posts) if (("t3_" + p.id).equals(full)) return true;
        }
        return false;
    }

    /**
     * What Reddit says about a comment that is asked for by its id.
     *
     * @param state up, deleted, moderator, reddit, takedown (by Reddit, said with a flag),
     *              removed (no word by whom), odd (a word no app version knows), shell
     *              (the placeholder for a comment that is gone), empty (no text, no word why)
     */
    static String comment(String full, String state) {
        if (state.equals("shell")) return "{\"__typename\":\"DeletedComment\",\"id\":\"" + full + "\"}";
        String by = state.equals("deleted") ? "\"DELETED\"" : state.equals("moderator") ? "\"MODERATOR\""
                : state.equals("reddit") ? "\"REDDIT\"" : state.equals("odd") ? "\"SOMETHING_NEW\"" : "null";
        boolean up = state.equals("up");
        return "{\"__typename\":\"Comment\",\"id\":\"" + full + "\",\"createdAt\":\"2026-01-02T03:04:05.000000+0000\","
                + "\"isAdminTakedown\":" + state.equals("takedown") + ",\"isRemoved\":"
                + (state.equals("removed") || state.equals("moderator")) + ",\"removedByCategory\":" + by + ","
                + "\"content\":" + (up ? "{\"__typename\":\"Content\",\"markdown\":\"now\",\"preview\":\"as it reads today\"}"
                : "null") + ",\"score\":41.0,\"voteState\":\"UP\"}";
    }

    /**
     * What Reddit says about a post that is asked for by its id.
     *
     * @param state up (without a title and a text, so that the archive's stay), edited
     *              (up, with the title and the text of today), mature and spoiler (up,
     *              and marked so today), adult-community (up, not marked itself, in a
     *              community for adults), adult-profile (up, not marked itself, on a
     *              profile for adults), markless (up, and the answer says nothing
     *              about its mark), deleted (the placeholder for a deleted post),
     *              deleted-adult (that placeholder, in a community for adults),
     *              deleted-profile (the placeholder for a post deleted from somebody's
     *              profile, which comes without an id: the app's question has no words
     *              for that kind), author, moderator, automod, filters, takedown, odd
     *              (a word no app version knows), unavailable (kept from this person),
     *              stranger (a kind of answer no app version knows, of a sort that the
     *              question gets an id for), nameless (such a kind of another sort:
     *              all that comes back is its name)
     */
    static String post(String full, String state) {
        if (state.equals("deleted-profile")) return "{\"__typename\":\"DeletedProfilePost\"}";
        if (state.equals("nameless")) return "{\"__typename\":\"SomethingElsePost\"}";
        if (state.equals("deleted") || state.equals("deleted-adult")) {
            return "{\"__typename\":\"DeletedSubredditPost\",\"id\":\"" + full + "\","
                    + community(state.equals("deleted-adult")) + "}";
        }
        if (state.equals("stranger")) return "{\"__typename\":\"SomethingNewPost\",\"id\":\"" + full + "\"}";
        if (state.equals("adult-profile")) {
            // A post on somebody's profile. Reddit names the profile with it, and no community.
            return "{\"__typename\":\"ProfilePost\",\"id\":\"" + full + "\",\"isNsfw\":false,\"isSpoiler\":false,"
                    + "\"profile\":{\"__typename\":\"Profile\",\"id\":\"t5_someone\",\"name\":\"u_someone\","
                    + "\"isNsfw\":true},\"content\":null,\"removedByCategory\":null,\"score\":41.0,"
                    + "\"commentCount\":9.0,\"voteState\":\"DOWN\"}";
        }
        if (state.equals("unavailable")) {
            return "{\"__typename\":\"UnavailablePost\",\"id\":\"" + full + "\",\"permalink\":\"/r/x/comments/y/\","
                    + "\"unavailableReason\":\"UNVERIFIED_AGE\"}";
        }
        String by = state.equals("author") ? "\"AUTHOR\"" : state.equals("moderator") ? "\"MODERATOR\""
                : state.equals("automod") ? "\"AUTOMOD_FILTERED\"" : state.equals("filters") ? "\"REDDIT\""
                : state.equals("takedown") ? "\"COPYRIGHT_TAKEDOWN\"" : state.equals("odd") ? "\"SOMETHING_NEW\""
                : "null";
        boolean up = state.equals("up") || state.equals("mature") || state.equals("spoiler")
                || state.equals("adult-community") || state.equals("markless");
        // The names are the ones the app asks with: the title comes back as "postTitle".
        return "{\"__typename\":\"SubredditPost\",\"id\":\"" + full + "\","
                + community(state.equals("adult-community")) + ","
                + (up ? "" : "\"postTitle\":\"As Reddit has it\",")
                + (state.equals("markless") ? "" : "\"isNsfw\":" + state.equals("mature") + ",")
                + "\"isSpoiler\":" + state.equals("spoiler") + ","
                + "\"content\":" + (state.equals("edited")
                ? "{\"markdown\":\"now\",\"preview\":\"as it reads  today\\n\"}" : "null") + ","
                + "\"removedByCategory\":" + by + ",\"score\":41.0,\"commentCount\":9.0,\"voteState\":\"DOWN\"}";
    }

    /** The community a post is in, as Reddit names it with the post: only what is looked at here. */
    private static String community(boolean forAdults) {
        return "\"subreddit\":{\"__typename\":\"Subreddit\",\"id\":\"t5_test\",\"name\":\"test\","
                + "\"prefixedName\":\"r/test\",\"isQuarantined\":false,\"isNsfw\":" + forAdults + "}";
    }

    /** How often an operation was asked for. */
    synchronized int asked(String operation) {
        int count = 0;
        for (JSONObject body : bodies) {
            if (operation.equals(body.optString("operationName"))) count++;
        }
        return count;
    }

    /** The requests for an operation, in order. */
    synchronized List<JSONObject> requests(String operation) {
        List<JSONObject> out = new ArrayList<>();
        for (JSONObject body : bodies) {
            if (operation.equals(body.optString("operationName"))) out.add(body);
        }
        return out;
    }

    /** What the lists were asked for with "after", in order. */
    synchronized List<String> cursorsAsked() throws Exception {
        List<String> out = new ArrayList<>();
        for (JSONObject body : bodies) {
            String operation = body.optString("operationName");
            if (!operation.equals("SubmittedComments") && !operation.equals("SubmittedPostsFeedSdui")) continue;
            JSONObject variables = body.getJSONObject("variables");
            out.add(variables.has("after") && !variables.isNull("after") ? variables.getString("after") : null);
        }
        return out;
    }

    static JSONArray edgesOf(String response) throws Exception {
        JSONObject data = new JSONObject(response).getJSONObject("data");
        if (data.has("profileFeed")) {
            return data.getJSONObject("profileFeed").getJSONObject("elements").getJSONArray("edges");
        }
        return data.getJSONObject("redditorInfoByName").getJSONObject("comments").getJSONArray("edges");
    }
}
