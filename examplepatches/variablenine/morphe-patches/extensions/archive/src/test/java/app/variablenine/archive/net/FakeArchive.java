package app.variablenine.archive.net;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import mockwebserver3.Dispatcher;
import mockwebserver3.MockResponse;
import mockwebserver3.MockWebServer;
import mockwebserver3.RecordedRequest;
import mockwebserver3.SocketEffect;
import okhttp3.Headers;
import okhttp3.HttpUrl;

import app.variablenine.archive.shift.ShiftTesting;

/** Stands in for Arctic Shift, and answers the way Arctic Shift was seen to answer on 2026-12-09 and 2026-12-12. */
final class FakeArchive extends Dispatcher implements AutoCloseable {

    final MockWebServer server = new MockWebServer();
    /** Comments as the archive stores them, in any order. */
    final List<JSONObject> comments = new ArrayList<>();
    final List<JSONObject> posts = new ArrayList<>();

    /**
     * "ok"; "down" (status 500); "busy" (status 429); "timeout" (status 422 with the words
     * of an archive that is too busy, which is what the real one sent for about every
     * second question); "timeout200" (the same words sent as a success); "408" (the status
     * that means the same, which the real one was not seen to send); "invalid" (status
     * 400, as the real one answers a number that is none); "odd422" (status 422 with other
     * words); "words422" (status 422 with the words in {@link #words}); "cut422" (status
     * 422, and the connection breaks before the words come);
     * "junk"; "huge" (more than is taken in at once, unless few things are asked for);
     * "vast" (more than is taken in at once, however few things are asked for)
     */
    volatile String mode = "ok";
    /** When the newest comment the archive has was written. 0: it has none. */
    volatile long newest = ShiftTesting.NOW - 20;
    /** What the archive says is wrong, in the mode "words422". */
    volatile String words = "";
    /** How the next requests are answered, one entry each, before {@link #mode} counts again. */
    final Deque<String> first = new ConcurrentLinkedDeque<>();
    /** How long the archive takes to answer. */
    volatile long delayMs;
    /** Seconds the archive names with a 429. 0: it names none. Less: it says "soon" where the number belongs. */
    volatile int resetSeconds = 1;
    /** The archive answers "busy" this many times, then as {@link #mode} says. */
    volatile int busyFirst;
    /** The archive returns what it has of anybody, whoever is asked about. */
    volatile boolean anyAuthor;
    /** The archive answers this many requests and fails after that (status 500). Negative: no such limit. */
    volatile int failAfter = -1;
    /** Asked about things by their ids, the archive returns everything of that kind it has. */
    volatile boolean anyId;

    // With this held.
    /** Requests wait for this before they are answered. Null: none waits. */
    private CountDownLatch gate;
    /** This many requests are answered as ever before one waits. */
    private int passing;
    /** This many requests wait, and the ones after them are answered as ever. */
    private int keeping;
    /** A request that is kept waiting is answered after this long all the same, so that nothing hangs. */
    private static final long HOLD_MS = 15_000;

    /** What a busy archive says, word for word. */
    private static final String TIMEOUT = "{\"data\":null,\"error\":\"Timeout. Maybe slow down a bit\"}";
    private static final String KILOBYTE;

    static {
        StringBuilder x = new StringBuilder();
        for (int i = 0; i < 1_024; i++) x.append('x');
        KILOBYTE = x.toString();
    }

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
     * From now on the archive takes its time: every request waits, and is answered when
     * {@link #release} is called, the way it would have been answered at once. A test
     * that has something to do while a request is on its way does it then, however slow
     * the machine is that runs it. A time it merely hopes is long enough is none.
     */
    void hold() {
        holdAfter(0);
    }

    /** As {@link #hold}, for the next request only. */
    synchronized void holdNext() {
        gate = new CountDownLatch(1);
        passing = 0;
        keeping = 1;
    }

    /** As {@link #hold}, from the request on that comes after this many others. */
    synchronized void holdAfter(int requests) {
        gate = new CountDownLatch(1);
        passing = requests;
        keeping = Integer.MAX_VALUE;
    }

    /** Answers what was kept waiting. From now on requests are answered at once again. */
    void release() {
        CountDownLatch open;
        synchronized (this) {
            open = gate;
            gate = null;
        }
        if (open != null) open.countDown();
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
            int number;
            synchronized (asked) {
                asked.add(url);
                number = asked.size();
            }
            headers.add(request.getHeaders());
            MockResponse.Builder response = new MockResponse.Builder()
                    .addHeader("Content-Type", "application/json; charset=utf-8");
            if (delayMs > 0) response.headersDelay(delayMs, TimeUnit.MILLISECONDS);

            // How it is answered is settled when it arrives, also if the answer is kept waiting.
            String mode = first.poll();
            if (mode == null) mode = this.mode;
            boolean busy = mode.equals("busy");
            CountDownLatch wait = null;
            synchronized (this) {
                if (busyFirst > 0) {
                    busyFirst--;
                    busy = true;
                }
                if (gate != null) {
                    if (passing > 0) {
                        passing--;
                    } else if (keeping > 0) {
                        keeping--;
                        wait = gate;
                    }
                }
            }
            if (wait != null) wait.await(HOLD_MS, TimeUnit.MILLISECONDS);
            if (busy) {
                int seconds = resetSeconds;
                if (seconds != 0) response.addHeader("X-RateLimit-Reset", seconds > 0 ? String.valueOf(seconds) : "soon");
                return response.code(429).body("Too many requests").build();
            }
            // The real archive names the seconds to the end of its minute with every answer.
            response.addHeader("X-RateLimit-Reset", "37");
            if (mode.equals("down")) return response.code(500).body("oops").build();
            if (failAfter >= 0 && number > failAfter) return response.code(500).body("oops").build();
            if (mode.equals("timeout")) return response.code(422).body(TIMEOUT).build();
            if (mode.equals("timeout200")) return response.code(200).body(TIMEOUT).build();
            if (mode.equals("408")) return response.code(408).body("Request Timeout").build();
            if (mode.equals("invalid")) {
                return response.code(400).body("{\"data\":null,\"error\":\"'limit' must be a number\"}").build();
            }
            if (mode.equals("words422")) {
                return response.code(422)
                        .body(new JSONObject().put("data", JSONObject.NULL).put("error", words).toString()).build();
            }
            if (mode.equals("cut422")) {
                return response.code(422).chunkedBody(TIMEOUT, 8)
                        .onResponseBody(new SocketEffect.CloseSocket()).build();
            }
            if (mode.equals("odd422")) {
                return response.code(422).body("{\"data\":null,\"error\":\"That is not something to ask\"}").build();
            }
            if (mode.equals("junk")) return response.code(200).body("<html>not what was asked for</html>").build();

            String path = url.encodedPath();
            if (path.equals("/api/comments/search") || path.equals("/api/posts/search")) {
                String found = search(url, path.contains("posts") ? posts : comments);
                if (mode.equals("vast")
                        || (mode.equals("huge") && Integer.parseInt(url.queryParameter("limit")) > 25)) {
                    StringBuilder much = new StringBuilder(found.substring(0, found.length() - 1)).append(",\"more\":\"");
                    for (int i = 0; i < 4_300; i++) much.append(KILOBYTE);
                    found = much.append("\"}").toString();
                }
                return response.code(200).body(found).build();
            }
            if (path.equals("/api/posts/ids") || path.equals("/api/comments/ids")) {
                for (String id : url.queryParameter("ids").split(",")) {
                    // One id that is no number of 64 bits, and the real one turns the whole question down.
                    if (!id.matches("[0-9a-z]{1,13}") || (id.length() == 13 && id.compareTo("3w5e11264sgsf") > 0)) {
                        return response.code(400).body("{\"data\":null,\"error\":"
                                + "\"'ids' must be a 64-bit base36-encoded number\"}").build();
                    }
                }
                return response.code(200).body(ids(url, path.contains("posts") ? posts : comments)).build();
            }
            return response.code(404).body("{\"error\":\"no such thing\"}").build();
        } catch (Exception e) {
            return new MockResponse.Builder().code(500).body(String.valueOf(e)).build();
        }
    }

    private String search(HttpUrl url, List<JSONObject> things) throws Exception {
        // The newest comment of all: how far the archive has come.
        if (url.queryParameter("author") == null && url.queryParameter("subreddit") == null
                && "1".equals(url.queryParameter("limit")) && "desc".equals(url.queryParameter("sort"))) {
            long at = newest;
            return at == 0 ? "{\"data\":[]}" : "{\"data\":[{\"created_utc\":" + at + "}]}";
        }
        // The comments of one post: the newest first, and "auto" for as many as it hands out at once.
        String under = url.queryParameter("link_id");
        if (under != null) {
            if (!"desc".equals(url.queryParameter("sort")) || !"auto".equals(url.queryParameter("limit"))) {
                return "{\"data\":null,\"error\":\"bad request\"}";
            }
            List<JSONObject> found = new ArrayList<>();
            for (JSONObject thing : things) {
                if (("t3_" + under).equals(thing.optString("link_id"))) found.add(thing);
            }
            Collections.sort(found, (a, b) -> Long.compare(b.optLong("created_utc"), a.optLong("created_utc")));
            JSONArray data = new JSONArray();
            for (int i = 0; i < found.size() && i < 100; i++) data.put(found.get(i));
            return new JSONObject().put("data", data).toString();
        }
        String author = url.queryParameter("author");
        // The posts of a community are asked for by its name, in place of a person's.
        String community = url.queryParameter("subreddit");
        String sort = url.queryParameter("sort");
        if ((author == null) == (community == null) || !"desc".equals(sort)) {
            return "{\"data\":null,\"error\":\"bad request\"}";
        }
        int limit = Integer.parseInt(url.queryParameter("limit"));
        String before = url.queryParameter("before");

        List<JSONObject> found = new ArrayList<>();
        for (JSONObject thing : things) {
            if (author != null && !anyAuthor && !author.equalsIgnoreCase(thing.optString("author"))) continue;
            if (community != null && !anyAuthor && !community.equalsIgnoreCase(thing.optString("subreddit"))) continue;
            // "before" leaves the named second out.
            if (before != null && thing.getLong("created_utc") >= Long.parseLong(before)) continue;
            found.add(thing);
        }
        Collections.sort(found, (a, b) -> Long.compare(b.optLong("created_utc"), a.optLong("created_utc")));
        JSONArray data = new JSONArray();
        for (int i = 0; i < found.size() && i < limit; i++) data.put(found.get(i));
        return new JSONObject().put("data", data).toString();
    }

    /**
     * As the archive does: of each thing it has, the fields that were asked for and that
     * the thing has, or all of them if none were named. A thing it does not have is left out.
     */
    private String ids(HttpUrl url, List<JSONObject> things) throws Exception {
        String named = url.queryParameter("fields");
        JSONArray data = new JSONArray();
        for (String id : anyId ? new String[]{""} : url.queryParameter("ids").split(",")) {
            for (JSONObject thing : things) {
                if (!anyId && !id.equals(thing.optString("id"))) continue;
                if (named == null) {
                    data.put(thing);
                    continue;
                }
                JSONObject out = new JSONObject();
                for (String field : named.split(",")) {
                    // What became of a thing is not handed out by name.
                    if (thing.has(field) && !field.equals("_meta")) out.put(field, thing.get(field));
                }
                data.put(out);
            }
        }
        return new JSONObject().put("data", data).toString();
    }

    @Override
    public void close() {
        release();
        server.close();
    }
}
