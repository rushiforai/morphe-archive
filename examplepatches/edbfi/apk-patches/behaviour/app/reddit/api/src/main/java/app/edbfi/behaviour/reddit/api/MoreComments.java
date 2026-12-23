// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.api;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Answers the apps' {@code /api/morechildren}, which Reddit refuses (403), from the comment pages
 * {@code /comments/<post>/_/<comment>.json}, which it still serves.
 *
 * <p>The answer has the endpoint's own shape: the wanted comments with their replies as one flat list, each after its
 * parent and with empty {@code replies}. The apps take each row's level from its parent's in the list, and insert the
 * list in place of the tapped row, so the list must not nest and every thing in it must become exactly one row.
 *
 * <p>Each edition supplies the transport, with the app's token and User-Agent, and logs its own failures; this class
 * logs nothing.
 */
public final class MoreComments {
    /** Most comment pages fetched for one tap; the comments left over come back as a new "more" row. */
    public static final int BATCH = 20;
    /** Threads of each edition's pool for the pages. */
    public static final int THREADS = 4;
    /**
     * Each page's connection and reads: a page that hangs frees its pool thread soon after the answer gave up, as an
     * interrupt doesn't stop a blocked read.
     */
    public static final int PAGE_TIMEOUT_MS = 5_000;
    /** The apps' loaders and network threads share a few threads with the answer: keep each one short. */
    public static final long ANSWER_DEADLINE_MS = 15_000;
    private static final String PATH = "/api/morechildren";
    private static final Pattern ID = Pattern.compile("[a-z0-9]+");
    // A parent's page reads its replies up to Reddit's own most per page.
    private static final int PARENT_LIMIT = 500;
    // A single comment's page reads its replies up to this.
    private static final int COMMENT_LIMIT = 50;
    // Requests left in Reddit's rate-limit window that are kept for the app's own requests.
    private static final int RESERVE = 20;

    // From the last comment page that had them, or null before the first.
    private static volatile RateLimit rateLimit;

    private MoreComments() {}

    /** Reddit's X-Ratelimit-Remaining and the time its window ends. */
    static final class RateLimit {
        final int remaining;
        final long windowEnd;

        RateLimit(int remaining, long windowEnd) {
            this.remaining = remaining;
            this.windowEnd = windowEnd;
        }
    }

    /** What the app's form asks for. */
    public static final class Wanted {
        /** The post's fullname, {@code t3_<id>}. */
        public final String link;
        public final String post;
        public final List<String> ids;
        /** The sort for the comment pages, or null for the post's own. */
        public final String sort;

        Wanted(String link, List<String> ids, String sort) {
            this.link = link;
            this.post = link.substring(3);
            this.ids = ids;
            this.sort = sort;
        }
    }

    /** One comment page's reply: its status, Reddit's two rate-limit headers (or null) and its body. */
    public static final class Page {
        public final int status;
        public final String remaining;
        public final String reset;
        public final byte[] body;

        public Page(int status, String remaining, String reset, byte[] body) {
            this.status = status;
            this.remaining = remaining;
            this.reset = reset;
            this.body = body == null ? new byte[0] : body;
        }
    }

    /** One GET of a comment page with the app's token and User-Agent, on the calling thread; a fake in tests. */
    public interface Transport {
        /** The reply, whatever its status. Throws IOException only when there is none, such as a lost connection. */
        Page get(String url) throws IOException;
    }

    /** Whether the app has given up on the answer. */
    public interface Canceled {
        boolean canceled();
    }

    /** Where comments come from: Reddit in the app, fixtures in tests. */
    interface Source {
        /**
         * The comment as a {@code t1} thing with its replies, or null if Reddit no longer has it. Throws if the request
         * fails. {@code parent} asks for as many replies as the page holds.
         */
        JSONObject comment(String id, boolean parent) throws Exception;

        /** How many more requests may be sent now. */
        int budget();

        /** Whether the app has given up on the answer. */
        boolean canceled();
    }

    /** Whether the path is the endpoint's, with or without {@code .json}. */
    public static boolean isEndpoint(String path) {
        return PATH.equals(path) || (PATH + ".json").equals(path);
    }

    /** The post, comments and sort the form asks for; throws for a form that doesn't name a post and comments. */
    public static Wanted wanted(Map<String, String> form) {
        if (form == null) throw new IllegalArgumentException("The more-comments request has no form");
        String link = form.get("link_id");
        link = link == null ? null : link.trim().toLowerCase(Locale.ROOT);
        List<String> ids = ids(form.get("children"));
        if (link == null || !link.matches("t3_[a-z0-9]+") || ids.isEmpty()) {
            throw new IllegalArgumentException("Unexpected more-comments form: " + form);
        }
        return new Wanted(link, ids, sort(form.get("sort")));
    }

    /** The fields of a form-encoded request body. */
    public static Map<String, String> form(byte[] body) throws UnsupportedEncodingException {
        Map<String, String> form = new HashMap<>();
        if (body == null) return form;
        for (String field : new String(body, StandardCharsets.UTF_8).split("&")) {
            int equals = field.indexOf('=');
            if (equals <= 0) continue;
            form.put(URLDecoder.decode(field.substring(0, equals), "UTF-8"),
                    URLDecoder.decode(field.substring(equals + 1), "UTF-8"));
        }
        return form;
    }

    /**
     * The page of a comment on {@code origin} ({@code https://oauth.reddit.com}), holding as many replies as a
     * parent's or a single comment's page. {@code flags} is the query the app's own comment requests start with, or
     * null.
     */
    public static String pageUrl(String origin, String flags, String post, String id, boolean parent, String sort) {
        return origin + "/comments/" + post + "/_/" + id + ".json?" + (flags == null ? "" : flags + "&")
                + "limit=" + (parent ? PARENT_LIMIT : COMMENT_LIMIT) + (sort == null ? "" : "&sort=" + sort);
    }

    /**
     * The endpoint's answer for {@code wanted}, from comment pages on {@code origin}. {@code firstPage} is the first
     * wanted comment's page when the app already fetched it, which costs no request, or null. Pages are fetched on the
     * pool, so the calling thread waits no longer than {@code timeoutMs}. Throws when no comment could be loaded, and
     * {@link CancellationException} once the app has given up.
     */
    public static JSONObject answer(Wanted wanted, String origin, String flags, JSONArray firstPage,
            Transport transport, Canceled canceled, ExecutorService pool, long timeoutMs) throws Exception {
        JSONObject first = firstPage == null ? null : focus(firstPage, wanted.ids.get(0));
        Source reddit = new Reddit(wanted, origin, flags, firstPage != null, first, transport, canceled);
        return envelope(things(wanted.link, wanted.ids, reddit, firstPage != null, pool, timeoutMs));
    }

    /** The endpoint's own response around the things: {@code {"json":{"errors":[],"data":{"things":[…]}}}}. */
    static JSONObject envelope(JSONArray things) throws JSONException {
        return new JSONObject().put("json", new JSONObject().put("errors", new JSONArray())
                .put("data", new JSONObject().put("things", things)));
    }

    /** Requests that may still be sent: all of a batch with no current reading, else what's left above the reserve. */
    static int budget(RateLimit last, long now) {
        if (last == null || now >= last.windowEnd) return BATCH;
        return last.remaining - RESERVE;
    }

    /** Reddit's rate-limit headers read at {@code now}, or null if either is missing or not a number. */
    static RateLimit rateLimit(String remaining, String reset, long now) {
        if (remaining == null || reset == null) return null;
        try {
            return new RateLimit((int) Double.parseDouble(remaining), now + (long) (Double.parseDouble(reset) * 1000));
        } catch (NumberFormatException error) {
            return null;
        }
    }

    /** {@link #things(String, List, Source, boolean, ExecutorService, long)} with no page in hand. */
    static JSONArray things(String link, List<String> ids, Source source, ExecutorService pool, long timeoutMs)
            throws Exception {
        return things(link, ids, source, false, pool, timeoutMs);
    }

    /**
     * The things to answer with, in the requested order. The first comment Reddit still has tells whose replies they
     * are; if they are a comment's, one page of that comment usually holds them all. The others get one page each,
     * a few at a time, at most {@link #BATCH} pages in all, fewer when Reddit's rate limit runs low, and none started
     * after the answer's deadline; the rest come back as a "more" thing. With {@code firstInHand}, the first wanted
     * comment's page is already in hand and costs no request, so it is used even when the rate limit leaves nothing;
     * without it and with no budget, nothing is sent. Comments Reddit no longer has are left out.
     * Pages are fetched on the pool, so the calling thread waits no longer than {@code timeoutMs}.
     */
    static JSONArray things(String link, List<String> ids, final Source source, boolean firstInHand,
            ExecutorService pool, long timeoutMs) throws Exception {
        long deadline = System.currentTimeMillis() + timeoutMs;
        int budget = source.budget();
        if (budget <= 0 && !firstInHand) throw new IOException("Reddit's rate limit is used up");
        int limit = Math.max(1, Math.min(BATCH, budget));
        Map<String, JSONObject> found = new HashMap<>();
        Set<String> gone = new HashSet<>();
        int sent = 0;
        String parent = null;
        // A failure here fails the whole answer: nothing could be loaded.
        for (String id : ids) {
            if (sent >= limit || System.currentTimeMillis() >= deadline) break;
            checkCanceled(source);
            JSONObject comment = fetch(source, id, false, pool, deadline);
            sent++;
            // Each page tells how much of the rate limit is left.
            limit = Math.min(limit, sent + Math.max(0, source.budget()));
            if (comment == null) {
                gone.add(id);
                continue;
            }
            found.put(id, comment);
            parent = comment.getJSONObject("data").getString("parent_id");
            break;
        }
        if (parent != null && parent.startsWith("t1_") && sent < limit && found.size() + gone.size() < ids.size()
                && System.currentTimeMillis() < deadline) {
            checkCanceled(source);
            sent++;
            try {
                JSONObject page = fetch(source, parent.substring(3), true, pool, deadline);
                if (page != null) {
                    Set<String> wanted = new HashSet<>(ids);
                    for (JSONObject reply : replies(page)) {
                        if (!"t1".equals(reply.optString("kind"))) continue;
                        String id = reply.getJSONObject("data").optString("id");
                        if (wanted.contains(id) && !found.containsKey(id)) found.put(id, reply);
                    }
                }
            } catch (InterruptedException | CancellationException error) {
                throw error;
            } catch (Exception error) {
                // The replies are loaded one by one instead.
            }
            limit = Math.min(limit, sent + Math.max(0, source.budget()));
        }

        List<String> rest = new ArrayList<>();
        for (String id : ids) {
            if (sent + rest.size() >= limit) break;
            if (!found.containsKey(id) && !gone.contains(id)) rest.add(id);
        }
        long timeLeft = deadline - System.currentTimeMillis();
        if (!rest.isEmpty() && timeLeft > 0) {
            checkCanceled(source);
            List<Callable<JSONObject>> fetches = new ArrayList<>();
            for (final String id : rest) {
                fetches.add(() -> {
                    checkCanceled(source);
                    return source.comment(id, false);
                });
            }
            // Pages not back by the deadline are canceled and come back in the "more" thing.
            List<Future<JSONObject>> results = pool.invokeAll(fetches, timeLeft, TimeUnit.MILLISECONDS);
            checkCanceled(source);
            for (int i = 0; i < rest.size(); i++) {
                try {
                    JSONObject comment = results.get(i).get();
                    if (comment == null) gone.add(rest.get(i));
                    else found.put(rest.get(i), comment);
                } catch (ExecutionException | CancellationException error) {
                    // Failed, or past the deadline: left for the next tap.
                }
            }
        }

        JSONArray things = new JSONArray();
        Set<String> added = new HashSet<>();
        for (String id : ids) {
            JSONObject comment = found.get(id);
            if (comment != null) flatten(comment, things, added);
        }
        // Not for the next tap: comments Reddit no longer has, and ones already in the list or in one of its rows.
        List<String> left = new ArrayList<>();
        for (String id : ids) {
            if (!found.containsKey(id) && !gone.contains(id) && !added.contains(id) && !added.contains("more_" + id)) {
                left.add(id);
            }
        }
        // With no comment found, the parent is unknown; the post works as well, as the apps give a row whose parent
        // isn't in the list the tapped row's level, and the next tap reads the parent again.
        if (!left.isEmpty()) things.put(more(left, parent != null ? parent : link));
        return things;
    }

    /**
     * One page, waited for no later than the deadline; a page still loading then is canceled. Throws
     * {@link CancellationException} without a request if the app gives up before a pool thread is free.
     */
    private static JSONObject fetch(final Source source, final String id, final boolean parent, ExecutorService pool,
            long deadline) throws Exception {
        long timeLeft = deadline - System.currentTimeMillis();
        if (timeLeft <= 0) throw new TimeoutException("No time left for comment " + id);
        Future<JSONObject> page = pool.submit(() -> {
            checkCanceled(source);
            return source.comment(id, parent);
        });
        try {
            return page.get(timeLeft, TimeUnit.MILLISECONDS);
        } catch (TimeoutException | InterruptedException error) {
            page.cancel(true);
            throw error;
        } catch (ExecutionException error) {
            Throwable cause = error.getCause();
            throw cause instanceof Exception ? (Exception) cause : error;
        }
    }

    private static void checkCanceled(Source source) {
        if (source.canceled()) throw new CancellationException("The app canceled the request");
    }

    /** The comment the page is about, or null when Reddit no longer has it and sends the post's top comments. */
    static JSONObject focus(JSONArray page, String id) throws JSONException {
        JSONArray children = page.getJSONObject(1).getJSONObject("data").getJSONArray("children");
        if (children.length() == 0) return null;
        JSONObject first = children.getJSONObject(0);
        if (!"t1".equals(first.getString("kind")) || !id.equals(first.getJSONObject("data").optString("id"))) return null;
        return first;
    }

    /**
     * Adds the comment or "more" thing and, after it, every reply below it, emptying each comment's {@code replies}.
     * Skips things already added, by the row ID the apps give them, and any other kind: the apps insert every thing in
     * the list as one row.
     */
    static void flatten(JSONObject thing, JSONArray out, Set<String> added) throws JSONException {
        String kind = thing.optString("kind");
        if (!"t1".equals(kind) && !"more".equals(kind)) return;
        if (!added.add(rowId(kind, thing.getJSONObject("data")))) return;
        out.put(thing);
        if (!"t1".equals(kind)) return;
        List<JSONObject> replies = replies(thing);
        thing.getJSONObject("data").put("replies", "");
        for (JSONObject reply : replies) flatten(reply, out, added);
    }

    /**
     * The row ID: a comment's own ID, and {@code more_<id>} for a "more", or {@code more_<parent>} for the "continue
     * this thread" ones, which all have the ID {@code _}.
     */
    private static String rowId(String kind, JSONObject data) {
        String id = data.optString("id");
        if ("t1".equals(kind)) return id;
        return "more_" + ("_".equals(id) ? data.optString("parent_id") : id);
    }

    private static List<JSONObject> replies(JSONObject comment) throws JSONException {
        List<JSONObject> replies = new ArrayList<>();
        JSONObject listing = comment.getJSONObject("data").optJSONObject("replies");
        if (listing == null) return replies;
        JSONArray children = listing.getJSONObject("data").getJSONArray("children");
        for (int i = 0; i < children.length(); i++) replies.add(children.getJSONObject(i));
        return replies;
    }

    /** A "more" thing as Reddit sends it, which the apps show as a "load more comments" or "View more" row. */
    static JSONObject more(List<String> ids, String parent) throws JSONException {
        JSONArray children = new JSONArray();
        for (String id : ids) children.put(id);
        JSONObject data = new JSONObject()
                .put("id", ids.get(0))
                .put("name", "t1_" + ids.get(0))
                .put("parent_id", parent)
                .put("count", ids.size())
                .put("children", children);
        return new JSONObject().put("kind", "more").put("data", data);
    }

    /** The comma-separated comment IDs, lowercased, without duplicates, skipping any that aren't base-36. */
    static List<String> ids(String children) {
        // A row may name many comments, so no search through the ones already found.
        Set<String> ids = new LinkedHashSet<>();
        if (children != null) {
            for (String id : children.split(",")) {
                String clean = id.trim().toLowerCase(Locale.ROOT);
                if (ID.matcher(clean).matches()) ids.add(clean);
            }
        }
        return new ArrayList<>(ids);
    }

    /** The sort for the comment pages, or null for one that isn't a plain word; "suggested" is the post's own. */
    static String sort(String sort) {
        return sort == null || !sort.matches("[a-z]+") || "suggested".equals(sort) ? null : sort;
    }

    /** Comment pages from Reddit through the edition's transport; the first wanted one may already be in hand. */
    private static final class Reddit implements Source {
        private final Wanted wanted;
        private final String origin;
        private final String flags;
        private final Transport transport;
        private final Canceled canceled;
        private boolean firstInHand;
        private JSONObject first;

        Reddit(Wanted wanted, String origin, String flags, boolean firstInHand, JSONObject first, Transport transport,
                Canceled canceled) {
            this.wanted = wanted;
            this.origin = origin;
            this.flags = flags;
            this.firstInHand = firstInHand;
            this.first = first;
            this.transport = transport;
            this.canceled = canceled;
        }

        @Override
        public boolean canceled() {
            return canceled.canceled();
        }

        @Override
        public JSONObject comment(String id, boolean parent) throws Exception {
            synchronized (this) {
                if (firstInHand && !parent && id.equals(wanted.ids.get(0))) {
                    firstInHand = false;
                    JSONObject comment = first;
                    first = null;
                    return comment;
                }
            }
            String url = pageUrl(origin, flags, wanted.post, id, parent, wanted.sort);
            Page page = transport.get(url);
            RateLimit reading = rateLimit(page.remaining, page.reset, System.currentTimeMillis());
            // Without one, the last reading stays.
            if (reading != null) rateLimit = reading;
            if (page.status != 200) throw new IOException("Reddit returned " + page.status + " for " + url);
            return focus(new JSONArray(new String(page.body, StandardCharsets.UTF_8)), id);
        }

        @Override
        public int budget() {
            return MoreComments.budget(rateLimit, System.currentTimeMillis());
        }
    }
}
