package app.variablenine.archive.net;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import mockwebserver3.Dispatcher;
import mockwebserver3.MockResponse;
import mockwebserver3.MockWebServer;
import mockwebserver3.RecordedRequest;
import okhttp3.Headers;
import okhttp3.HttpUrl;

/** Stands in for Arctic Shift, and answers the way Arctic Shift was seen to answer on 2026-12-09. */
final class FakeArchive extends Dispatcher implements AutoCloseable {

    final MockWebServer server = new MockWebServer();
    /** Comments as the archive stores them, in any order. */
    final List<JSONObject> comments = new ArrayList<>();
    final List<JSONObject> posts = new ArrayList<>();

    /** "ok", "down" (status 500), "busy" (status 429), "timeout" (status 422 with the archive's message), "junk" */
    volatile String mode = "ok";
    /** How long the archive takes to answer. */
    volatile long delayMs;
    /** Seconds the archive names with a 429. */
    volatile int resetSeconds = 1;
    /** The archive answers "busy" this many times, then as {@link #mode} says. */
    volatile int busyFirst;
    /** The archive returns what it has of anybody, whoever is asked about. */
    volatile boolean anyAuthor;
    /** The archive answers this many requests and fails after that (status 500). Negative: no such limit. */
    volatile int failAfter = -1;

    final List<HttpUrl> asked = Collections.synchronizedList(new ArrayList<HttpUrl>());
    final List<Headers> headers = Collections.synchronizedList(new ArrayList<Headers>());

    FakeArchive() throws Exception {
        server.setDispatcher(this);
        server.start();
    }

    String base() {
        return "http://127.0.0.1:" + server.getPort();
    }

    /**
     * A comment as the archive stores the older ones: without the title of the post it is
     * under, and without that post's mark. The newer ones carry both, and a test that
     * wants such a record adds them.
     */
    JSONObject comment(String id, long created, String author, String body) throws Exception {
        JSONObject o = new JSONObject();
        o.put("id", id).put("created_utc", created).put("author", author).put("body", body);
        o.put("link_id", "t3_post1").put("subreddit", "test").put("subreddit_name_prefixed", "r/test");
        o.put("score", 3).put("permalink", "/r/test/comments/post1/a_post/" + id + "/");
        o.put("_meta", new JSONObject().put("retrieved_2nd_on", created + 100_000));
        comments.add(o);
        return o;
    }

    /** A text post as the archive stores it: seen when it was new, and once more a day later. */
    JSONObject post(String id, long created, String author, String title) throws Exception {
        JSONObject o = new JSONObject();
        o.put("id", id).put("created_utc", created).put("author", author).put("title", title);
        o.put("subreddit", "test").put("subreddit_name_prefixed", "r/test");
        o.put("is_self", true).put("selftext", "text of " + id).put("domain", "self.test");
        o.put("url", "https://www.reddit.com/r/test/comments/" + id + "/words/");
        o.put("permalink", "/r/test/comments/" + id + "/words/");
        o.put("score", 3).put("num_comments", 2).put("over_18", false).put("spoiler", false);
        o.put("removed_by_category", JSONObject.NULL).put("thumbnail", "self");
        o.put("retrieved_on", created + 5);
        o.put("_meta", new JSONObject().put("retrieved_2nd_on", created + 100_000));
        posts.add(o);
        return o;
    }

    @Override
    public MockResponse dispatch(RecordedRequest request) {
        try {
            HttpUrl url = request.getUrl();
            asked.add(url);
            headers.add(request.getHeaders());
            MockResponse.Builder response = new MockResponse.Builder()
                    .addHeader("Content-Type", "application/json; charset=utf-8");
            if (delayMs > 0) response.headersDelay(delayMs, TimeUnit.MILLISECONDS);

            boolean busy = mode.equals("busy");
            synchronized (this) {
                if (busyFirst > 0) {
                    busyFirst--;
                    busy = true;
                }
            }
            if (busy) {
                return response.code(429).addHeader("X-RateLimit-Reset", String.valueOf(resetSeconds))
                        .body("Too many requests").build();
            }
            if (mode.equals("down")) return response.code(500).body("oops").build();
            if (failAfter >= 0 && asked.size() > failAfter) return response.code(500).body("oops").build();
            if (mode.equals("timeout")) {
                return response.code(422).body("{\"data\":null,\"error\":\"Timeout. Maybe slow down a bit\"}").build();
            }
            if (mode.equals("junk")) return response.code(200).body("<html>not what was asked for</html>").build();

            String path = url.encodedPath();
            if (path.equals("/api/comments/search") || path.equals("/api/posts/search")) {
                return response.code(200).body(search(url, path.contains("posts") ? posts : comments)).build();
            }
            if (path.equals("/api/posts/ids")) return response.code(200).body(ids(url)).build();
            return response.code(404).body("{\"error\":\"no such thing\"}").build();
        } catch (Exception e) {
            return new MockResponse.Builder().code(500).body(String.valueOf(e)).build();
        }
    }

    private String search(HttpUrl url, List<JSONObject> things) throws Exception {
        String author = url.queryParameter("author");
        String sort = url.queryParameter("sort");
        if (author == null || !"desc".equals(sort)) return "{\"data\":null,\"error\":\"bad request\"}";
        int limit = Integer.parseInt(url.queryParameter("limit"));
        String before = url.queryParameter("before");

        List<JSONObject> found = new ArrayList<>();
        for (JSONObject thing : things) {
            if (!anyAuthor && !author.equalsIgnoreCase(thing.optString("author"))) continue;
            // "before" leaves the named second out.
            if (before != null && thing.getLong("created_utc") >= Long.parseLong(before)) continue;
            found.add(thing);
        }
        Collections.sort(found, (a, b) -> Long.compare(b.optLong("created_utc"), a.optLong("created_utc")));
        JSONArray data = new JSONArray();
        for (int i = 0; i < found.size() && i < limit; i++) data.put(found.get(i));
        return new JSONObject().put("data", data).toString();
    }

    /** As the archive does: of each post it has, the fields that were asked for and that the post has. */
    private String ids(HttpUrl url) throws Exception {
        String[] fields = url.queryParameter("fields").split(",");
        JSONArray data = new JSONArray();
        for (String id : url.queryParameter("ids").split(",")) {
            for (JSONObject post : posts) {
                if (!id.equals(post.optString("id"))) continue;
                JSONObject out = new JSONObject();
                for (String field : fields) {
                    if (post.has(field)) out.put(field, post.get(field));
                }
                data.put(out);
            }
        }
        return new JSONObject().put("data", data).toString();
    }

    @Override
    public void close() {
        server.close();
    }
}
