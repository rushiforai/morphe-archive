/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import android.content.ComponentCallbacks2;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.hushtumblr.extension.tumblr.rootmute.RootPostMutes;

/**
 * Full screen stays on the blog (#28): what {@link BlogViewer} and {@link BlogViewerPages} share.
 *
 * <p>Tumblr's full-screen viewer swipes from the post it opened into "related" posts, which come
 * from all over Tumblr. With the switch on, a post opened from a blog's posts goes on into the posts
 * after it on that blog, in the blog's own order. Each blog page the app loads is noted here by the
 * posts it held. When the viewer opens one of them, its first request becomes that page again,
 * marked with the post to start after. The marked page comes back shaped as the viewer's answer: the
 * posts after that one, and a link to the blog's next page, marked too.
 */
final class BlogPages {
    /** The query parameter that marks a request as the viewer's. Its value is the post to start after, or {@link #NEXT}. */
    static final String MARKER = "hush_blog_viewer";

    /** The marker's value on the blog's later pages, where every post is kept. */
    static final String NEXT = "next";

    /** How many posts the notes keep the page of, newest kept. A blog page holds about 20. */
    static final int REMEMBERED = 600;

    /** How many posts stay cached after a light trim callback (UI hidden or running low). */
    static final int TRIMMED_REMEMBERED = 64;

    /**
     * The screens whose posts are a blog's own, by the names Tumblr gives them: a blog's Posts tab,
     * your own blog's, the Customize preview's and the blog sheet that opens from a name. The
     * viewer is told which one it was opened from.
     */
    static final Set<String> BLOG_SCREENS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "BlogPagesTabPosts", "UserBlogPagesTabPosts", "BlogPagesCustomizePosts", "BlogPreview", "BlogTimeline", "UserBlog")));

    /** Post id to the page (path and query) it was on, the most recently seen last. */
    private static final Map<String, String> PAGES = new LinkedHashMap<String, String>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > REMEMBERED;
        }
    };

    /** The credentials and account the notes were taken under. Guarded by PAGES. */
    private static long epoch = RootPostMutes.credentialEpoch();
    private static String account;

    /** Held here: RootPostMutes keeps its observers weakly. */
    private static final Runnable ACCOUNT_CHANGED = BlogPages::accountChanged;

    static {
        RootPostMutes.addAccountObserver(ACCOUNT_CHANGED);
    }

    private BlogPages() {
    }

    /**
     * Another account's blog pages aren't this one's: a logout, new credentials or a different
     * account forgets every page. The same account's details coming in again keeps them.
     */
    private static void accountChanged() {
        RootPostMutes.AccountSnapshot now = RootPostMutes.accountSnapshot();
        long credentials = RootPostMutes.credentialEpoch();
        synchronized (PAGES) {
            if (credentials != epoch || now != null && account != null && !account.equals(now.accountKey)) PAGES.clear();
            epoch = credentials;
            if (now != null) account = now.accountKey;
        }
    }

    /** Whether [screen] lists a blog's own posts. */
    static boolean blogScreen(String screen) {
        return screen != null && BLOG_SCREENS.contains(screen);
    }

    /** Whether [method] on [host] at [path] loads a page of a blog's posts. */
    static boolean blogPage(String method, String host, String path) {
        if (!"GET".equals(method) || host == null || !(host.equals("tumblr.com") || host.endsWith(".tumblr.com"))) return false;
        if (path == null || !path.startsWith("/v2/blog/")) return false;
        String rest = path.substring("/v2/blog/".length());
        int slash = rest.indexOf('/');
        return slash > 0 && rest.substring(slash).equals("/posts");
    }

    /** Notes the page each post on the blog page [body] was on. [page] is the request's path and query. */
    static void remember(String page, String body) throws JSONException {
        JSONObject response = new JSONObject(body).optJSONObject("response");
        JSONArray posts = response == null ? null : response.optJSONArray("posts");
        if (posts == null) return;
        synchronized (PAGES) {
            for (int k = 0; k < posts.length(); k++) {
                String id = idOf(posts.optJSONObject(k));
                if (id != null) PAGES.put(id, page);
            }
        }
    }

    /** The viewer's first request for the post [postId]: the page it was on, marked, or null when it wasn't seen on one. */
    static String pageHolding(String postId) {
        if (postId == null || postId.isEmpty()) return null;
        String page;
        synchronized (PAGES) {
            page = PAGES.get(postId);
        }
        return page == null ? null : mark(page, postId);
    }

    /**
     * Whether the noted [page] is [blog]'s own, by the name Tumblr opened the viewer with. A page
     * that names its blog by id rather than name can't be told apart and counts as the blog's.
     */
    static boolean pageOf(String page, String blog) {
        if (page == null || blog == null || !page.startsWith("/v2/blog/")) return false;
        String rest = page.substring("/v2/blog/".length());
        int slash = rest.indexOf('/');
        if (slash <= 0) return false;
        String named = rest.substring(0, slash).toLowerCase(Locale.ROOT);
        if (named.startsWith("t:")) return true;
        return withoutHost(named).equals(withoutHost(blog.toLowerCase(Locale.ROOT)));
    }

    private static String withoutHost(String name) {
        return name.endsWith(".tumblr.com") ? name.substring(0, name.length() - ".tumblr.com".length()) : name;
    }

    /** [pathAndQuery] with the marker [value] added to its query. */
    static String mark(String pathAndQuery, String value) {
        return pathAndQuery + (pathAndQuery.indexOf('?') < 0 ? "?" : "&") + MARKER + "=" + value;
    }

    /** The marker's value in the encoded [query], or null when it's not the viewer's request. */
    static String marker(String query) {
        if (query == null) return null;
        for (String pair : query.split("&", -1)) if (pair.startsWith(MARKER + "=")) return pair.substring(MARKER.length() + 1);
        return null;
    }

    /** The encoded [query] without the marker, or null when nothing else is left. */
    static String unmarked(String query) {
        if (query == null) return null;
        StringBuilder kept = new StringBuilder();
        for (String pair : query.split("&", -1)) {
            if (pair.startsWith(MARKER + "=")) continue;
            if (kept.length() > 0) kept.append('&');
            kept.append(pair);
        }
        return kept.length() == 0 ? null : kept.toString();
    }

    /**
     * The blog page [body] as the viewer's answer: its posts after the post [after] in the page's
     * order (all of them when [after] is {@link #NEXT}), and the link to the blog's next page,
     * marked. When the post is no longer on the page, the posts older than it are kept.
     */
    static String asViewerPage(String body, String after) throws JSONException {
        JSONObject root = new JSONObject(body);
        JSONObject response = root.optJSONObject("response");
        JSONArray posts = response == null ? null : response.optJSONArray("posts");
        if (posts == null) throw new JSONException("no posts");
        boolean all = NEXT.equals(after);
        boolean found = false;
        if (!all) for (int k = 0; k < posts.length() && !found; k++) found = after.equals(idOf(posts.optJSONObject(k)));
        JSONArray kept = new JSONArray();
        boolean past = all;
        for (int k = 0; k < posts.length(); k++) {
            JSONObject post = posts.optJSONObject(k);
            String id = idOf(post);
            if (id == null) continue;
            if (past || !found && older(id, after)) kept.put(post);
            else if (found && after.equals(id)) past = true;
        }
        JSONObject timeline = new JSONObject().put("elements", kept);
        JSONObject links = response.optJSONObject("_links");
        JSONObject next = links == null ? null : links.optJSONObject("next");
        String href = next == null ? null : next.optString("href", null);
        if (href != null && !href.isEmpty()) {
            JSONObject marked = new JSONObject(next.toString()).put("href", mark(href, NEXT));
            JSONObject params = marked.optJSONObject("query_params");
            if (params != null) params.put(MARKER, NEXT);
            timeline.put("_links", new JSONObject().put("next", marked));
        }
        JSONObject answer = new JSONObject();
        JSONObject meta = root.optJSONObject("meta");
        if (meta != null) answer.put("meta", meta);
        return answer.put("response", new JSONObject().put("timeline", timeline)).toString();
    }

    /** An empty answer, for a marked page Tumblr's reply can't be read from. */
    static String emptyViewerPage() {
        try {
            JSONObject meta = new JSONObject().put("status", 200).put("msg", "OK");
            JSONObject timeline = new JSONObject().put("elements", new JSONArray());
            return new JSONObject().put("meta", meta).put("response", new JSONObject().put("timeline", timeline)).toString();
        } catch (JSONException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    /** Whether the post [id] is older than the post [than]. Tumblr's post ids grow with time. */
    private static boolean older(String id, String than) {
        if (id.length() != than.length()) return id.length() < than.length();
        return id.compareTo(than) < 0;
    }

    /** A post's id, or null for anything that isn't a post. */
    private static String idOf(JSONObject element) {
        if (element == null) return null;
        String type = element.optString("object_type", "post");
        if (!type.equals("post")) return null;
        String id = element.optString("id_string", "");
        if (id.isEmpty()) {
            Object number = element.opt("id");
            id = number == null ? "" : String.valueOf(number);
        }
        return isId(id) ? id : null;
    }

    private static boolean isId(String id) {
        if (id.isEmpty() || id.length() > 20) return false;
        for (int k = 0; k < id.length(); k++) if (id.charAt(k) < '0' || id.charAt(k) > '9') return false;
        return true;
    }

    /**
     * Trims or clears the remembered blog pages in response to Android memory pressure. Critical
     * or background trim clears the map completely; light trim keeps only the most recently seen
     * {@link #TRIMMED_REMEMBERED} posts.
     */
    static void onTrimMemory(int level) {
        if (level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND
                || level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL) {
            forget();
        } else if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
            synchronized (PAGES) {
                int excess = PAGES.size() - TRIMMED_REMEMBERED;
                if (excess <= 0) return;
                Iterator<Map.Entry<String, String>> it = PAGES.entrySet().iterator();
                while (excess > 0 && it.hasNext()) {
                    it.next();
                    it.remove();
                    excess--;
                }
            }
        }
    }

    /** Clears all remembered blog pages on low-memory callbacks. */
    static void onLowMemory() {
        forget();
    }

    /** Number of remembered post-to-page entries currently cached, for tests. */
    static int rememberedCount() {
        synchronized (PAGES) {
            return PAGES.size();
        }
    }

    /** Forgets every page, for tests. */
    static void forget() {
        synchronized (PAGES) {
            PAGES.clear();
        }
    }
}
