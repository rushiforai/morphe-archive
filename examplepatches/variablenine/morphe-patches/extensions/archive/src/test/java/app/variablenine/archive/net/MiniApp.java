package app.variablenine.archive.net;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.variablenine.archive.core.FeaturesTesting;
import app.variablenine.archive.core.OwnTesting;
import app.variablenine.archive.core.Viewer;
import app.variablenine.archive.core.ViewerTesting;
import app.variablenine.archive.core.Times;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Asks for the lists of a profile the way the Reddit app does: the same request, page
 * after page with the cursor of the page before, rows with an id seen before dropped.
 * For posts it also does what the app does behind the list: it asks Reddit once more
 * for every post it was given, 35 at a time, and throws an answer away that has a gap.
 */
final class MiniApp {

    static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    /** A row as the app would show it. */
    static final class Row {
        /** Without t1_ or t3_. For an entry that is not a post or comment, the id it came with. */
        final String id;
        final long created;
        /** Comments: the text. Posts: the text under the title, or null. */
        final String preview;
        final String title;
        /** Posts: the entry as it arrived. */
        final JSONObject node;

        Row(String id, long created, String preview, String title, JSONObject node) {
            this.id = id;
            this.created = created;
            this.preview = preview;
            this.title = title;
            this.node = node;
        }

        /** The cell of a post's row with this name, or null. */
        JSONObject cell(String type) {
            JSONArray cells = node == null ? null : node.optJSONArray("cells");
            for (int i = 0; cells != null && i < cells.length(); i++) {
                JSONObject cell = cells.optJSONObject(i);
                if (cell != null && type.equals(cell.optString("__typename"))) return cell;
            }
            return null;
        }

        @Override
        public String toString() {
            return id + "@" + created;
        }
    }

    final FakeReddit reddit = new FakeReddit();
    final OkHttpClient client;
    /** Every answer to a request for a list that the app received, as text. */
    final List<String> answers = new ArrayList<>();
    final List<Response> responses = new ArrayList<>();
    String sort = "NEW";
    /** Posts: the flairs the list is narrowed down to. */
    final JSONArray flairs = new JSONArray();

    /** Who is signed in. Null: nobody. */
    String viewer = "The_Viewer";

    /**
     * The app's keeper of settings, as far as the patch has to do with it: an object with
     * a method under a name that means nothing, which says whether mature content is shown.
     */
    public static final class Settings {
        volatile boolean over18 = true;

        public final boolean j() {
            return over18;
        }
    }

    /** The settings of whoever is signed in. Mature content is switched on unless a test switches it off. */
    final Settings settings = new Settings();

    /** Posts the app knows all about, for its menu and its buttons: ids without t3_. */
    final Set<String> known = new HashSet<>();
    /** How many of the app's questions about posts came back with an answer it threw away. */
    int thrownAway;

    MiniApp() {
        // An app that every patch built on this code was applied to.
        FeaturesTesting.applied(true, true, true);
        // The app keeps the accounts that are signed in with Android.
        OwnTesting.signedIn(viewer);
        // What the patch adds to the constructor of the app's keeper of settings.
        ViewerTesting.restore();
        Viewer.keeper(settings, "j");
        // The app's own interceptors: one that adds who is signed in, then the one that sends.
        Interceptor signIn = chain -> chain.proceed(chain.request().newBuilder()
                .header("Authorization", "Bearer app-token").build());
        OkHttpClient.Builder builder = new OkHttpClient.Builder().addInterceptor(signIn).addInterceptor(reddit);
        // What the patch adds to OkHttpClient.Builder.build().
        ClientHook.onClientBuild(builder);
        // The app derives its GraphQL client from a base client, twice over.
        OkHttpClient.Builder second = builder.build().newBuilder();
        ClientHook.onClientBuild(second);
        OkHttpClient.Builder third = second.build().newBuilder();
        ClientHook.onClientBuild(third);
        client = third.build();
    }

    /** The app's keeper of settings reports again, with this as the name of its method. */
    void viewer(String method) {
        Viewer.keeper(settings, method);
    }

    Request request(String operation, JSONObject variables) throws Exception {
        JSONObject body = new JSONObject();
        body.put("operationName", operation);
        body.put("variables", variables);
        body.put("extensions", new JSONObject().put("persistedQuery",
                new JSONObject().put("version", 1).put("sha256Hash", "id-of-" + operation)));
        return new Request.Builder()
                .url("https://gql-fed.reddit.com/")
                .header("X-APOLLO-OPERATION-NAME", operation)
                .header("X-APOLLO-OPERATION-ID", "id-of-" + operation)
                .header("__REQUEST_TAG_OperationNameRequestTag", "{\"name\":\"" + operation + "\"}")
                .header("__REQUEST_TAG_TimingMetricsOperationName", operation)
                .header("__REQUEST_TAG_Object", operation)
                .post(RequestBody.create(body.toString(), JSON))
                .build();
    }

    JSONObject commentsVariables(String user, String after) throws Exception {
        JSONObject variables = new JSONObject();
        variables.put("name", user).put("sort", sort).put("range", "ALL");
        if (after != null) variables.put("after", after);
        variables.put("includeCommentViewStats", true).put("includeExtendedVideoAsset", true)
                .put("includeVideoPlaybackInComments", true);
        return variables;
    }

    JSONObject postsVariables(String user, String after) throws Exception {
        JSONObject variables = new JSONObject();
        variables.put("username", user).put("sort", sort);
        if (sort.equals("TOP") || sort.equals("CONTROVERSIAL")) variables.put("time", "ALL");
        if (after != null) variables.put("after", after);
        variables.put("feedContext", new JSONObject().put("layout", "CARD")
                .put("experimentOverrides", new JSONArray())
                .put("feedFilters", new JSONObject().put("flairAllowList", flairs)));
        variables.put("includeGoldInfo", true).put("includeMuxedMp4s", false).put("includePollsOnFeed", true);
        // Two things the app wants on the signed-in person's own profile only.
        boolean own = viewer != null && viewer.equalsIgnoreCase(user);
        variables.put("includePostPreviewPostRecoveryInfo", own).put("includePostPreviewNudgeCrossPostInfo", own);
        return variables;
    }

    /** The app's request for the list of a community. */
    JSONObject communityVariables(String name, String after) throws Exception {
        JSONObject variables = new JSONObject();
        variables.put("includePublisherAttribution", false).put("subredditName", name);
        variables.put("feedContextInput", new JSONObject().put("layout", "CARD")
                .put("experimentOverrides", new JSONArray()).put("navigationSessionId", "session-1"));
        variables.put("mobileContextInput", JSONObject.NULL);
        variables.put("sort", sort);
        if (sort.equals("TOP") || sort.equals("CONTROVERSIAL")) variables.put("time", "ALL");
        if (after != null) variables.put("after", after);
        variables.put("includeGoldInfo", true).put("includeMuxedMp4s", false).put("includePollsOnFeed", true);
        return variables;
    }

    /**
     * One page of a community's list. The app takes a page for the last one where it
     * names no cursor.
     *
     * @return the cursor for the next page, or null at the end of the list
     */
    String communityPage(String name, String after, List<Row> rows, Set<String> seen) throws Exception {
        List<String> fresh = new ArrayList<>();
        String next;
        try (Response response = client.newCall(request("SubredditFeedSdui", communityVariables(name, after))).execute()) {
            String text = response.body().string();
            answers.add(text);
            responses.add(response);
            if (!response.isSuccessful()) throw new IllegalStateException("status " + response.code());
            JSONObject root = new JSONObject(text);
            if (root.isNull("data")) throw new IllegalStateException("error from Reddit: " + text);
            if (root.getJSONObject("data").isNull("subredditV3")) return null;
            JSONObject elements = root.getJSONObject("data").getJSONObject("subredditV3").getJSONObject("elements");
            // The app insists on these two.
            JSONObject pageInfo = elements.getJSONObject("pageInfo");
            JSONArray edges = elements.getJSONArray("edges");
            for (int i = 0; i < edges.length(); i++) {
                JSONObject edge = edges.getJSONObject(i);
                if (!"FeedElementEdge".equals(edge.getString("__typename"))) throw new IllegalStateException("edge");
                JSONObject node = edge.getJSONObject("node");
                String id = node.getString("id");
                if (!node.getString("__typename").equals("CellGroup")) {
                    if (seen.add(id)) rows.add(new Row(id, 0, null, node.getString("__typename"), node));
                    continue;
                }
                id = node.getString("groupId");
                if (!id.matches("t3_[a-z0-9]{1,20}")) throw new IllegalStateException("id " + id);
                // The app drops a post it was handed before.
                if (!seen.add(id)) continue;
                Row row = new Row(id.substring(3), 0, null, null, node);
                JSONObject preview = row.cell("PreviewTextCell");
                rows.add(new Row(id.substring(3), Times.parse(row.cell("MetadataCell").getString("createdAt")),
                        preview == null ? null : preview.getString("text"), row.cell("TitleCell").getString("title"),
                        node));
                fresh.add(id);
            }
            next = pageInfo.isNull("endCursor") || pageInfo.getString("endCursor").isEmpty() ? null
                    : pageInfo.getString("endCursor");
        }
        learn(fresh);
        return next;
    }

    /** Scrolls to the end of a community's list. */
    List<Row> scrollCommunity(String name) throws Exception {
        List<Row> rows = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        String after = null;
        for (int pages = 0; pages < 500; pages++) {
            after = communityPage(name, after, rows, seen);
            if (after == null) return rows;
        }
        throw new IllegalStateException("the list does not end");
    }

    /** One page of comments. @return the cursor for the next one, or null at the end of the list */
    String page(String user, String after, List<Row> rows, Set<String> seen) throws Exception {
        try (Response response = client.newCall(request("SubmittedComments", commentsVariables(user, after))).execute()) {
            String text = response.body().string();
            answers.add(text);
            responses.add(response);
            if (!response.isSuccessful()) throw new IllegalStateException("status " + response.code());
            JSONObject root = new JSONObject(text);
            if (root.isNull("data")) throw new IllegalStateException("error from Reddit: " + text);
            JSONObject person = root.getJSONObject("data").getJSONObject("redditorInfoByName");
            if (person.isNull("comments")) return null;
            JSONObject comments = person.getJSONObject("comments");
            JSONArray edges = comments.getJSONArray("edges");
            for (int i = 0; i < edges.length(); i++) {
                JSONObject node = edges.getJSONObject(i).getJSONObject("node");
                String id = node.getString("id");
                if (!id.startsWith("t1_")) throw new IllegalStateException("id " + id);
                if (!seen.add(id)) continue;
                JSONObject post = node.getJSONObject("postInfo");
                rows.add(new Row(id.substring(3), Times.parse(node.getString("createdAt")),
                        node.getJSONObject("content").getString("preview"),
                        post.isNull("title") ? null : post.getString("title"), null));
            }
            return next(comments.getJSONObject("pageInfo"));
        }
    }

    private static String next(JSONObject pageInfo) throws Exception {
        if (!pageInfo.getBoolean("hasNextPage") || pageInfo.isNull("endCursor")) return null;
        String cursor = pageInfo.getString("endCursor");
        return cursor.isEmpty() ? null : cursor;
    }

    /** Scrolls to the end of the comments. */
    List<Row> scroll(String user) throws Exception {
        List<Row> rows = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        String after = null;
        for (int pages = 0; pages < 500; pages++) {
            after = page(user, after, rows, seen);
            if (after == null) return rows;
        }
        throw new IllegalStateException("the list does not end");
    }

    /** One page of posts. @return the cursor for the next one, or null at the end of the list */
    String postsPage(String user, String after, List<Row> rows, Set<String> seen) throws Exception {
        List<String> fresh = new ArrayList<>();
        String next;
        try (Response response = client.newCall(request("SubmittedPostsFeedSdui", postsVariables(user, after))).execute()) {
            String text = response.body().string();
            answers.add(text);
            responses.add(response);
            if (!response.isSuccessful()) throw new IllegalStateException("status " + response.code());
            JSONObject root = new JSONObject(text);
            if (root.isNull("data")) throw new IllegalStateException("error from Reddit: " + text);
            if (root.getJSONObject("data").isNull("profileFeed")) return null;
            JSONObject feed = root.getJSONObject("data").getJSONObject("profileFeed");
            if (!"SDProfileFeed".equals(feed.getString("__typename"))) throw new IllegalStateException("feed");
            JSONObject elements = feed.getJSONObject("elements");
            JSONArray edges = elements.getJSONArray("edges");
            for (int i = 0; i < edges.length(); i++) {
                JSONObject edge = edges.getJSONObject(i);
                if (!"FeedElementEdge".equals(edge.getString("__typename"))) throw new IllegalStateException("edge");
                JSONObject node = edge.getJSONObject("node");
                String type = node.getString("__typename");
                String id = node.getString("id");
                if (type.equals("CellGroup")) {
                    id = node.getString("groupId");
                    if (!id.matches("t3_[a-z0-9]{1,20}")) throw new IllegalStateException("id " + id);
                    if (!seen.add(id)) continue;
                    Row row = new Row(id.substring(3), 0, null, null, node);
                    JSONObject metadata = row.cell("MetadataCell");
                    JSONObject title = row.cell("TitleCell");
                    JSONObject preview = row.cell("PreviewTextCell");
                    rows.add(new Row(id.substring(3), Times.parse(metadata.getString("createdAt")),
                            preview == null ? null : preview.getString("text"), title.getString("title"), node));
                    fresh.add(id);
                } else if (type.equals("PostPreviewComponent")) {
                    if (!seen.add(id)) continue;
                    JSONObject post = node.getJSONObject("post");
                    rows.add(new Row(id.substring(3), Times.parse(post.getString("createdAt")), null,
                            post.getString("title"), node));
                    fresh.add(id);
                } else {
                    if (!seen.add(id)) continue;
                    rows.add(new Row(id, 0, null, type, node));
                }
            }
            next = next(elements.getJSONObject("pageInfo"));
        }
        learn(fresh);
        return next;
    }

    /**
     * Keeps an answer for the Reddit app's own parser to be tried on: see docs/MAINTENANCE.md.
     * Answers written with Android's JSON code and with the build's go to different places,
     * since the two write the same thing in different characters.
     */
    static void sample(String name, String text) throws Exception {
        new JSONObject(text);
        boolean android = new JSONObject().put("a", "/").toString().contains("\\/");
        java.io.File dir = new java.io.File("build/archive-samples/" + (android ? "android" : "jvm"));
        dir.mkdirs();
        try (java.io.Writer out = new java.io.OutputStreamWriter(
                new java.io.FileOutputStream(new java.io.File(dir, name)), "UTF-8")) {
            out.write(text);
        }
    }

    /** Scrolls to the end of the posts. */
    List<Row> scrollPosts(String user) throws Exception {
        List<Row> rows = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        String after = null;
        for (int pages = 0; pages < 500; pages++) {
            after = postsPage(user, after, rows, seen);
            if (after == null) return rows;
        }
        throw new IllegalStateException("the list does not end");
    }

    /**
     * What the app does for the posts of a page: it asks for all of them by id, 35 at a
     * time. An answer with an empty place in it, or with a post that is kept from the
     * signed-in person, is thrown away whole, and so is one that has no {@code data}.
     * (One that holds no posts at all is not: the app takes it as it is.) Of the rest it
     * takes up the posts themselves and passes over anything else, such as the shell of
     * a deleted post: it does not ask what that shell is the shell of.
     */
    void learn(List<String> ids) throws Exception {
        for (int from = 0; from < ids.size(); from += 35) {
            JSONArray some = new JSONArray(ids.subList(from, Math.min(ids.size(), from + 35)));
            JSONObject variables = new JSONObject().put("ids", some).put("includeUnavailablePostReason", true);
            try (Response response = client.newCall(request("PostsByIds", variables)).execute()) {
                String text = response.body().string();
                JSONObject root = response.isSuccessful() ? new JSONObject(text) : new JSONObject();
                JSONObject data = root.optJSONObject("data");
                JSONArray list = data == null ? null : data.optJSONArray("postsInfoByIds");
                if (list == null) list = new JSONArray();
                boolean good = response.isSuccessful() && data != null;
                for (int i = 0; good && i < list.length(); i++) {
                    JSONObject post = list.optJSONObject(i);
                    if (post == null || "UnavailablePost".equals(post.optString("__typename"))) good = false;
                }
                if (!good) {
                    thrownAway++;
                    continue;
                }
                for (int i = 0; i < list.length(); i++) {
                    JSONObject post = list.getJSONObject(i);
                    String kind = post.optString("__typename");
                    boolean aPost = kind.equals("SubredditPost") || kind.equals("ProfilePost") || kind.equals("AdPost");
                    if (!aPost) continue;
                    known.add(post.getString("id").substring(3));
                }
            }
        }
    }
}
