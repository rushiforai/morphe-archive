/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.web;

import android.webkit.CookieManager;
import android.webkit.WebSettings;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import app.morphe.extension.shared.Utils;

/**
 * The website's media routes, which finish video comments that Reddit's OAuth API leaves processing forever.
 * Lease and comment writes verify the web session belongs to Sync's selected account.
 */
public final class WebUploads {
    private static final String GRAPHQL = RedditWeb.WWW_BASE + "/svc/shreddit/graphql";
    private static final String PARTIAL_HTML = "text/vnd.reddit.partial+html, application/json";
    private static final long TIMEOUT_MS = 30_000L;

    public static final class Lease {
        public final String mediaId;
        public final String url;
        public final Map<String, String> fields;

        Lease(String mediaId, String url, Map<String, String> fields) {
            this.mediaId = mediaId;
            this.url = url;
            this.fields = fields;
        }
    }

    public static final class CommentUnconfirmed extends IOException {
        private CommentUnconfirmed(String reason) {
            super(reason);
        }
    }

    private WebUploads() {
    }

    /** {@code type} is the website's upload type, e.g. {@code MP4} or {@code PNG}. */
    public static Lease lease(String type) throws IOException {
        WebViewTransport.SESSION_LOCK.lock();
        try {
            return leaseLocked(type);
        } finally {
            WebViewTransport.SESSION_LOCK.unlock();
        }
    }

    private static Lease leaseLocked(String type) throws IOException {
        String csrf = verifiedCsrf();
        String body;
        try {
            body = new JSONObject().put("operation", "CreateMediaUploadLease")
                    .put("variables", new JSONObject().put("input", new JSONObject().put("mimetype", type)))
                    .put("csrf_token", csrf).toString();
        } catch (JSONException impossible) {
            throw new IllegalStateException(impossible);
        }
        WebViewTransport.Result result = WebViewTransport.fetch(GRAPHQL, "POST", body, "application/json", null, TIMEOUT_MS);
        if (result == null || result.status != 200) {
            throw new IOException("Reddit web upload lease HTTP " + (result == null ? 0 : result.status));
        }
        try {
            JSONObject lease = new JSONObject(result.body).getJSONObject("data").getJSONObject("createMediaUploadLease");
            JSONObject upload = lease.getJSONObject("uploadLease");
            JSONArray headers = upload.getJSONArray("uploadLeaseHeaders");
            Map<String, String> fields = new LinkedHashMap<>();
            for (int i = 0; i < headers.length(); i++) {
                JSONObject header = headers.getJSONObject(i);
                fields.put(header.getString("header"), header.getString("value"));
            }
            String url = upload.getString("uploadLeaseUrl");
            return new Lease(lease.getString("mediaId"), url.startsWith("//") ? "https:" + url : url, fields);
        } catch (JSONException error) {
            throw new IOException("Reddit web upload lease was not usable", error);
        }
    }

    /**
     * Posts a rich-text comment through the website and returns the created comment's thing data,
     * or {@code null} when it was created but could not be read back.
     */
    public static JSONObject comment(String parent, String content, String media) throws IOException {
        // Held until the comment is sent so an account switch cannot swap the cookies in between.
        WebViewTransport.SESSION_LOCK.lock();
        try {
            return commentLocked(parent, content, media);
        } finally {
            WebViewTransport.SESSION_LOCK.unlock();
        }
    }

    private static JSONObject commentLocked(String parent, String content, String media) throws IOException {
        if (parent == null || !(parent.startsWith("t1_") || parent.startsWith("t3_"))) {
            throw new IOException("The video comment has no valid parent");
        }
        String csrf = verifiedCsrf();
        String post = parent;
        String form = "";
        // Replies post to the thread's route and name the parent comment and its depth.
        if (parent.startsWith("t1_")) {
            int depth = 1;
            JSONObject comment = thing(parent);
            while (comment.optString("parent_id").startsWith("t1_")) {
                depth++;
                comment = thing(comment.optString("parent_id"));
            }
            post = comment.optString("link_id");
            form = "parentId=" + encode(parent) + "&commentDepth=" + depth + "&";
        }
        form += "content=" + encode(content) + "&mode=richText&richTextMedia=" + encode(media)
                + "&csrf_token=" + encode(csrf);
        HttpURLConnection connection = (HttpURLConnection) new URL(
                RedditWeb.WWW_BASE + "/svc/shreddit/" + post + "/create-comment").openConnection();
        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setConnectTimeout((int) TIMEOUT_MS);
        connection.setReadTimeout((int) TIMEOUT_MS);
        connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        // The route only serves the website's partial-HTML format.
        connection.setRequestProperty("Accept", PARTIAL_HTML);
        connection.setRequestProperty("Origin", RedditWeb.WWW_BASE);
        connection.setRequestProperty("Referer", RedditWeb.WWW_BASE + "/");
        connection.setRequestProperty("User-Agent", WebSettings.getDefaultUserAgent(Utils.getContext()));
        connection.setRequestProperty("Cookie", CookieManager.getInstance().getCookie(RedditWeb.WWW_BASE));
        String id = submitComment(connection, form.getBytes(StandardCharsets.UTF_8));
        try {
            JSONObject created = thing(id);
            return id.equals(created.optString("name")) ? created : null;
        } catch (IOException error) {
            return null;
        }
    }

    private static String submitComment(HttpURLConnection connection, byte[] form) throws IOException {
        connection.setInstanceFollowRedirects(false);
        connection.setFixedLengthStreamingMode(form.length);
        int status;
        String html;
        try {
            try (OutputStream output = connection.getOutputStream()) {
                output.write(form);
            }
            status = connection.getResponseCode();
            html = status >= 200 && status < 300 ? read(connection.getInputStream()) : "";
        } catch (IOException error) {
            throw new CommentUnconfirmed(error.getClass().getSimpleName());
        } finally {
            connection.disconnect();
        }
        switch (status) {
            case 400: case 401: case 403: case 404: case 405: case 413: case 415: case 422: case 429:
                throw new IOException("Reddit web comment HTTP " + status);
        }
        if (status < 200 || status >= 300) throw new CommentUnconfirmed("HTTP " + status);
        Element created = Jsoup.parse(html).select("shreddit-comment[thingid]").first();
        String id = created == null ? "" : created.attr("thingid");
        if (!id.startsWith("t1_") || id.length() < 4) throw new CommentUnconfirmed("No comment ID");
        return id;
    }

    /** Whether the community lists video among its comment media; unknown settings are left to Reddit. */
    public static boolean allowsVideoComments(String subreddit) {
        WebViewTransport.Result about = WebViewTransport.fetch(RedditWeb.OAUTH_BASE + "/r/" + subreddit
                + "/about.json?raw_json=1", "GET", null, null, null, TIMEOUT_MS);
        if (about == null || about.status != 200) return true;
        try {
            JSONObject settings = new JSONObject(about.body).getJSONObject("data")
                    .optJSONObject("comment_contribution_settings");
            JSONArray types = settings == null ? null : settings.optJSONArray("allowed_media_types");
            if (types == null) return true;
            for (int i = 0; i < types.length(); i++) {
                if ("video".equals(types.optString(i))) return true;
            }
            return false;
        } catch (JSONException error) {
            return true;
        }
    }

    /** www.reddit.com refuses these reads for the WebView; the cookie session on the OAuth host answers them. */
    private static JSONObject thing(String fullname) throws IOException {
        WebViewTransport.Result info = WebViewTransport.fetch(RedditWeb.OAUTH_BASE + "/api/info.json?raw_json=1&id="
                + fullname, "GET", null, null, null, TIMEOUT_MS);
        if (info == null || info.status != 200) {
            throw new IOException("Reddit info HTTP " + (info == null ? 0 : info.status));
        }
        try {
            JSONArray children = new JSONObject(info.body).getJSONObject("data").getJSONArray("children");
            if (children.length() == 0) throw new IOException("Reddit has no " + fullname.substring(0, 2));
            return children.getJSONObject(0).getJSONObject("data");
        } catch (JSONException error) {
            throw new IOException("Reddit info was not usable", error);
        }
    }

    /** Callers hold {@link WebViewTransport#SESSION_LOCK}. */
    private static String verifiedCsrf() throws IOException {
        String account = WebCredentials.currentAccount();
        if (account == null || !WebSessions.activate(account) || !WebViewTransport.hasSession()) {
            throw new IOException("Sign in to Reddit's website in Sync's web session settings to post videos");
        }
        String name = sessionName();
        // Another account's session is filed under that account and this account's own is restored.
        if (name != null && !account.equalsIgnoreCase(name) && WebSessions.mismatch(account, name)) {
            name = sessionName();
        }
        if (!account.equalsIgnoreCase(name)) {
            if (name == null) WebSessionHealth.suspect();
            throw new IOException("The web session does not match the selected account");
        }
        String csrf = cookie("csrf_token");
        if (csrf == null) throw new IOException("The web session has no CSRF token");
        return csrf;
    }

    private static String sessionName() {
        if (!WebViewTransport.hasSession()) return null;
        WebViewTransport.Result identity = WebViewTransport.fetch(
                WebSessionIdentity.URL, "GET", null, null, null, TIMEOUT_MS);
        return identity != null && identity.status == 200 ? WebSessionIdentity.name(identity.body) : null;
    }

    private static String cookie(String name) {
        String cookies = CookieManager.getInstance().getCookie(RedditWeb.WWW_BASE);
        if (cookies == null) return null;
        for (String item : cookies.split(";")) {
            String cookie = item.trim();
            if (cookie.startsWith(name + "=") && cookie.length() > name.length() + 1) {
                return cookie.substring(name.length() + 1);
            }
        }
        return null;
    }

    private static String encode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (java.io.UnsupportedEncodingException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    private static String read(InputStream input) throws IOException {
        if (input == null) return "";
        try (InputStream stream = input) {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[16 * 1024];
            int read;
            while ((read = stream.read(buffer)) != -1) output.write(buffer, 0, read);
            return output.toString("UTF-8");
        }
    }
}
