/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.subreddit;

import android.util.Log;

import androidx.annotation.NonNull;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import app.mix.extension.syncforreddit.web.WebSessionHealth;
import app.mix.extension.syncforreddit.web.WebViewTransport;
import com.android.volley.VolleyError;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Fills a subreddit's About and Wiki for subreddits set up on the current website, where the old
 * sidebar text is empty and the sidebar lives in widgets the app's token is not scoped to read.
 */
@SuppressWarnings("unused")
public final class SubredditInfoInterceptor implements Interceptor {
    private static final String HOST = "oauth.reddit.com";
    private static final long JOIN_TIMEOUT_S = 30;
    private static final Map<String, Shared> LOADING = new HashMap<>();

    public static OkHttpClient.Builder install(OkHttpClient.Builder builder) {
        return builder.addInterceptor(new SubredditInfoInterceptor());
    }


    /** The message for a wiki that could not be shown, naming why when Reddit says so. */
    public static String wikiError(VolleyError error) {
        if (error == null || error.networkResponse == null) return "Error loading wiki";
        String reason = "";
        try {
            reason = new JSONObject(new String(error.networkResponse.data, "UTF-8")).optString("reason");
        } catch (Exception ignored) {
            // Not Reddit's JSON error; the status alone decides.
        }
        if (error.networkResponse.statusCode == 404 || "WIKI_DISABLED".equals(reason)) {
            return "This subreddit has no wiki";
        }
        if (error.networkResponse.statusCode == 403) return "This subreddit's wiki is private";
        return "Error loading wiki";
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        if (!"GET".equals(request.method()) || !HOST.equals(request.url().host())) {
            return chain.proceed(request);
        }
        // Paths are r/<name>/about.json and r/<name>/wiki/index.json.
        List<String> path = request.url().pathSegments();
        if (path.size() < 3 || !"r".equals(path.get(0))) return chain.proceed(request);
        String subreddit = path.get(1);
        if (path.size() == 3 && "about.json".equals(path.get(2))) return about(chain, request, subreddit);
        if (path.size() == 4 && "wiki".equals(path.get(2)) && "index.json".equals(path.get(3))) {
            return wiki(chain, request, subreddit);
        }
        return chain.proceed(request);
    }

    /** An about load other identical requests wait for instead of repeating it. */
    private static final class Shared {
        final CountDownLatch done = new CountDownLatch(1);
        Response response;
        String body;
    }

    // The header and the About sheet request the same about.json, often at the same time.
    private static Response about(Chain chain, Request request, String subreddit) throws IOException {
        String key = request.url() + "\n" + request.header("Authorization");
        Shared shared;
        boolean owner;
        synchronized (LOADING) {
            shared = LOADING.get(key);
            owner = shared == null;
            if (owner) LOADING.put(key, shared = new Shared());
        }

        if (!owner) {
            try {
                if (shared.done.await(JOIN_TIMEOUT_S, TimeUnit.SECONDS) && shared.body != null) {
                    return Responses.replace(shared.response.newBuilder().request(request).build(), shared.body);
                }
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
                throw new IOException(error);
            }
            return load(chain, request, subreddit);
        }
        try {
            Response response = load(chain, request, subreddit);
            if (!response.isSuccessful() || response.body() == null) return response;
            shared.body = response.body().string();
            shared.response = response;
            return Responses.replace(response, shared.body);

        } finally {
            synchronized (LOADING) {
                LOADING.remove(key);
            }
            shared.done.countDown();
        }
    }

    private static Response load(Chain chain, Request request, String subreddit) throws IOException {
        Response response = chain.proceed(request);
        if (!response.isSuccessful() || response.body() == null) return response;
        String body = response.body().string();
        try {
            JSONObject about = new JSONObject(body);
            JSONObject data = about.optJSONObject("data");
            if (data == null || !data.optString("description").trim().isEmpty()) {
                return Responses.replace(response, body);
            }
            String summary = data.optString("public_description").trim();
            String sidebar = widgets(chain, request, subreddit);
            String description = summary.isEmpty() ? sidebar
                    : sidebar.isEmpty() ? summary : summary + "\n\n" + sidebar;
            if (description.isEmpty()) return Responses.replace(response, body);
            data.put("description", description);
            return Responses.replace(response, about.toString());
        } catch (Exception error) {
            Log.w("MixSync", "Subreddit sidebar fallback failed for " + subreddit, error);
            return Responses.replace(response, body);
        }
    }

    /**
     * When the subreddit has no index page, lists its readable wiki pages, or else shows its sidebar
     * widgets, which is where current subreddits keep their wiki-style links.
     */
    private static Response wiki(Chain chain, Request request, String subreddit) throws IOException {
        Response response = chain.proceed(request);
        if (response.code() != 404) return response;
        // The 404 is returned if nothing replaces it, so it is read off before further requests.
        response = Responses.replace(response, response.body() == null ? "" : response.body().string());
        try {
            String markdown = pages(chain, request, subreddit);
            if (markdown.isEmpty()) markdown = widgets(chain, request, subreddit);
            if (markdown.isEmpty()) return response;
            String index = new JSONObject().put("kind", "wikipage")
                    .put("data", new JSONObject().put("content_md", markdown)).toString();
            return new Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                    .code(200).message("OK").header("Content-Type", "application/json")
                    .body(ResponseBody.create(index, Responses.JSON)).build();
        } catch (Exception error) {
            Log.w("MixSync", "Subreddit wiki fallback failed for " + subreddit, error);
            return response;
        }
    }

    private static String pages(Chain chain, Request request, String subreddit) throws Exception {
        String body = Responses.get(chain, request, "/r/" + subreddit + "/wiki/pages.json", null);
        JSONObject listing = body == null ? null : new JSONObject(body);
        JSONArray pages = listing == null ? null : listing.optJSONArray("data");
        StringBuilder markdown = new StringBuilder();
        for (int i = 0; pages != null && i < pages.length(); i++) {
            String page = pages.optString(i);
            // config/ pages hold the subreddit's settings, not reading material.
            if (page.isEmpty() || page.startsWith("config/")) continue;
            markdown.append("* [").append(page).append("](/r/").append(subreddit)
                    .append("/wiki/").append(page).append(")\n");
        }
        return markdown.toString();
    }

    /** The sidebar widgets as markdown, read with the website's token, which can reach them. */
    private static String widgets(Chain chain, Request request, String subreddit) throws Exception {
        String bearer = WebSessionHealth.ensureSignedIn() ? WebViewTransport.accountBearer() : null;
        if (bearer == null) {
            WebSessionHealth.suspect();
            return "";
        }
        Request website = request.newBuilder().header("Authorization", "Bearer " + bearer).build();
        String widgets = Responses.get(chain, website, "/r/" + subreddit + "/api/widgets", "raw_json=1");
        if (widgets == null) WebSessionHealth.suspect();
        JSONObject root = widgets == null ? null : new JSONObject(widgets);
        JSONObject items = root == null ? null : root.optJSONObject("items");
        JSONObject layout = root == null ? null : root.optJSONObject("layout");
        if (items == null || layout == null) return "";
        StringBuilder markdown = new StringBuilder();
        for (String area : new String[]{"topbar", "sidebar"}) {
            JSONObject section = layout.optJSONObject(area);
            JSONArray order = section == null ? null : section.optJSONArray("order");
            for (int i = 0; order != null && i < order.length(); i++) {
                JSONObject widget = items.optJSONObject(order.optString(i));
                if (widget != null) widget(widget, markdown);
            }
        }
        return markdown.toString().trim();
    }

    private static void widget(JSONObject widget, StringBuilder markdown) {
        StringBuilder content = new StringBuilder();
        switch (widget.optString("kind")) {
            case "textarea":
            case "custom":
                content.append(widget.optString("text").trim());
                break;
            case "button":
                String description = widget.optString("description").trim();
                if (!description.isEmpty()) content.append(description).append("\n\n");
                links(widget.optJSONArray("buttons"), "text", "url", content);
                break;
            case "menu":
                links(widget.optJSONArray("data"), "text", "url", content);
                break;
            case "community-list":
                JSONArray communities = widget.optJSONArray("data");
                for (int i = 0; communities != null && i < communities.length(); i++) {
                    JSONObject community = communities.optJSONObject(i);
                    String name = community == null ? "" : community.optString("name");
                    if (!name.isEmpty()) content.append("* r/").append(name).append('\n');
                }
                break;
            default:
                // Rules, moderators, the ID card and flair have their own places in the app.
                return;
        }
        if (content.toString().trim().isEmpty()) return;
        String title = widget.optString("shortName").trim();
        if (!title.isEmpty()) markdown.append("## ").append(title).append("\n\n");
        markdown.append(content.toString().trim()).append("\n\n");
    }

    /** Lists entries as links; a menu entry with children lists them under its own text. */
    private static void links(JSONArray entries, String textKey, String urlKey, StringBuilder content) {
        for (int i = 0; entries != null && i < entries.length(); i++) {
            JSONObject entry = entries.optJSONObject(i);
            if (entry == null) continue;
            JSONArray children = entry.optJSONArray("children");
            if (children != null) {
                content.append("* ").append(entry.optString(textKey)).append('\n');
                links(children, textKey, urlKey, content);
                continue;
            }
            String url = entry.optString(urlKey).trim();
            if (url.isEmpty()) continue;
            String text = entry.optString(textKey).trim();
            content.append("* [").append(text.isEmpty() ? url : text).append("](").append(url).append(")\n");
        }
    }
}
