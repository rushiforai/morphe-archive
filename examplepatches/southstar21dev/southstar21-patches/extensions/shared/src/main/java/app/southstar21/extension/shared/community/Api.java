package app.southstar21.extension.shared.community;

import app.southstar21.extension.shared.Background;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

/**
 * The community server, at patches.southstar21.dev (stock PocketBase). Every call runs off the
 * main thread and answers on it. Nothing is sent until the privacy policy, as it is now, has been
 * agreed to ({@link #consented()}): every call checks, whatever asks for it.
 */
public final class Api {
    public static final String BASE = "https://patches.southstar21.dev";

    /** Where calls go: {@link #BASE}, or a test copy of the server, read once per start. */
    private static volatile String server;

    /**
     * The server calls go to. A test copy can be set over adb, which apps and people without it
     * can't do: {@code adb shell setprop debug.southstar21.server https://example.trycloudflare.com},
     * then restart the app. Only https addresses count; clear it with an empty value.
     */
    static String server() {
        String s = server;
        if (s != null) return s;
        s = BASE;
        try {
            Process p = new ProcessBuilder("getprop", "debug.southstar21.server").redirectErrorStream(true).start();
            try (java.io.BufferedReader r = new java.io.BufferedReader(
                    new java.io.InputStreamReader(p.getInputStream(), java.nio.charset.StandardCharsets.UTF_8))) {
                String line = r.readLine();
                String set = line != null ? line.trim().replaceAll("/+$", "") : "";
                if (set.startsWith("https://") && set.length() > 8 && !set.contains(" ")) s = set;
            }
            p.waitFor();
        } catch (Exception ignored) {
            // The real server.
        }
        server = s;
        return s;
    }

    /** Where Google or GitHub sends you back after signing in: the server you sign in on. */
    private static String redirect() {
        return server() + "/api/oauth2-redirect";
    }

    private static final String KEY_TOKEN = "community_token";
    /** The server the sign-in was made on: a token is only ever sent back there. */
    private static final String KEY_TOKEN_SERVER = "community_token_server";
    /** The server that said it reads the install's id from {@link #INSTALL_HEADER}. */
    private static final String KEY_INSTALL_HEADER = "community_install_header";
    private static final String KEY_ACCOUNT = "community_account";
    private static final String KEY_INSTALL = "community_install";
    /** Before policy versions: true once the first-open notice was agreed to (version 1). */
    private static final String KEY_CONSENT = "community_consent";
    private static final String KEY_AGREED = "community_agreed_version";
    private static final String KEY_AGREED_AT = "community_agreed_at";
    private static final String KEY_ASKED = "community_account_asked";
    private static final String KEY_ADDED = "community_added";


    /**
     * The header bug report calls carry the install's id in, so it never goes in a URL: the
     * server's request logs keep each request's path and query.
     */
    static final String INSTALL_HEADER = "X-Install";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private Api() {
    }

    /** An answer: the value, or why there isn't one (worded for the person, never null on failure). */
    public interface Callback<T> {
        void done(T value, String error);
    }

    public interface Work<T> {
        T run() throws Exception;
    }

    /** A failed call: the HTTP status (0 when the server couldn't be reached) and what it said. */
    public static final class Failure extends Exception {
        final int status;

        Failure(int status, String message) {
            super(message);
            this.status = status;
        }
    }

    // region Models

    public static final class Theme {
        public String id = "", name = "", code = "", creator = "", handle = "", status = "", note = "", month = "",
                created = "";
        public int avatar, adds, ratingSum, ratingCount;
        /** Adds in the period it was ranked for, and its place there (0: not ranked). */
        public int periodAdds, rank;
        /** The app it was made in, by its code. {@link #code} is this app's own, or empty when it doesn't fit its bar. */
        public String app = "";

        public float rating() {
            return ratingCount == 0 ? 0f : ratingSum / (float) ratingCount;
        }

        /** Made in another app. */
        boolean foreign() {
            return !app.equals(CommunityApp.get().id());
        }

        static Theme from(JSONObject o) {
            Theme t = new Theme();
            t.id = o.optString("id");
            t.name = o.optString("name");
            CommunityApp here = CommunityApp.get();
            String app = ThemeCodes.app(o.optString("code")), own = ThemeCodes.own(o.optString("code"), here.id(), here.looks());
            t.app = app != null ? app : "";
            t.code = own != null ? own : "";
            t.creator = o.optString("creator");
            t.status = o.optString("status", "approved");
            t.note = o.optString("note");
            t.month = o.optString("month");
            t.created = o.optString("created");
            t.adds = o.optInt("adds");
            t.ratingSum = o.optInt("rating_sum");
            t.ratingCount = o.optInt("rating_count");
            t.periodAdds = o.optInt("period_adds", t.adds);
            t.rank = o.optInt("rank");
            t.handle = o.optString("handle");
            t.avatar = o.optInt("avatar");
            JSONObject expand = o.optJSONObject("expand");
            JSONObject c = expand != null ? expand.optJSONObject("creator") : null;
            if (c != null) {
                t.handle = c.optString("handle");
                t.avatar = c.optInt("avatar");
            }
            return t;
        }
    }

    public static final class Creator {
        public String id = "", handle = "", created = "";
        public int avatar, adds, themes, rank;

        static Creator from(JSONObject o) {
            Creator c = new Creator();
            c.id = o.optString("id");
            c.handle = o.optString("handle");
            c.avatar = o.optInt("avatar");
            c.adds = o.optInt("adds");
            c.themes = o.optInt("themes");
            c.created = o.optString("created");
            return c;
        }
    }

    /** You, signed in: your id, handle and avatar, and which sign-in you used. */
    public static final class Account {
        public String id = "", handle = "", provider = "";
        public int avatar;

        JSONObject json() throws JSONException {
            return new JSONObject().put("id", id).put("handle", handle).put("avatar", avatar).put("provider", provider);
        }

        static Account from(JSONObject o) {
            Account a = new Account();
            a.id = o.optString("id");
            a.handle = o.optString("handle");
            a.avatar = o.optInt("avatar");
            a.provider = o.optString("provider");
            return a;
        }
    }

    /** Part of a list, and where it goes on. */
    public static final class Page<T> {
        public final List<T> items = new ArrayList<>();
        /** What to ask for next, or 0 at the end. */
        public int next;
    }

    // endregion

    // region What's kept on the phone

    /** Bookkeeping: the agreement, what was asked and added. */
    private static SharedPreferences prefs() {
        CommunityApp app = CommunityApp.get();
        return app != null ? app.state() : null;
    }

    /** The sign-in and the install's id, in a file of their own. */
    private static SharedPreferences accountPrefs() {
        CommunityApp app = CommunityApp.get();
        return app != null ? app.account() : null;
    }

    /** Which version of the privacy policy was agreed to: 0 for none. */
    static int agreedVersion() {
        SharedPreferences p = prefs();
        if (p == null) return 0;
        if (p.contains(KEY_AGREED)) return p.getInt(KEY_AGREED, 0);
        return p.getBoolean(KEY_CONSENT, false) ? 1 : 0;
    }

    /** When the policy was agreed to (milliseconds), or 0 if not known (agreed before this was kept). */
    static long agreedAt() {
        SharedPreferences p = prefs();
        return p != null ? p.getLong(KEY_AGREED_AT, 0L) : 0L;
    }

    /**
     * Whether the Community patch is in this build and the privacy policy as it is now was agreed to: until
     * then nothing is sent.
     */
    public static boolean consented() {
        return CommunityPatch.isIncluded() && agreedVersion() >= Privacy.VERSION;
    }

    /** Agreed to an older policy: asked again (what changed) before anything more is sent. */
    static boolean agreedToOlder() {
        int v = agreedVersion();
        return v > 0 && v < Privacy.VERSION;
    }

    public static void consent() {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putInt(KEY_AGREED, Privacy.VERSION).putLong(KEY_AGREED_AT, System.currentTimeMillis())
                    .remove(KEY_CONSENT).apply();
        }
    }

    /**
     * Stop using Community: signs out here and takes back the agreement, so nothing more is sent
     * until it's agreed to again. The install's random id goes too, so a new one is made then. The
     * account, if any, stays on the server until it's deleted; themes added stay on the phone.
     */
    static void withdraw() {
        signOut();
        SharedPreferences p = prefs();
        if (p != null) p.edit().remove(KEY_AGREED).remove(KEY_AGREED_AT).remove(KEY_CONSENT).remove(KEY_ASKED).apply();
        SharedPreferences a = accountPrefs();
        if (a != null) a.edit().remove(KEY_INSTALL).apply();
        // Without the install's id the server can't list those reports for this phone any more.
        Bugs.forget();
    }

    /** Whether the "create an account?" question was answered once. */
    public static boolean askedAboutAccount() {
        SharedPreferences p = prefs();
        return p != null && p.getBoolean(KEY_ASKED, false);
    }

    public static void markAskedAboutAccount() {
        SharedPreferences p = prefs();
        if (p != null) p.edit().putBoolean(KEY_ASKED, true).apply();
    }

    /** A random id for this install, so an add counts once; the server keeps only a hash of it. */
    static String install() {
        SharedPreferences p = accountPrefs();
        String id = p != null ? p.getString(KEY_INSTALL, null) : null;
        if (id == null) {
            byte[] bytes = new byte[18];
            new SecureRandom().nextBytes(bytes);
            id = Base64.encodeToString(bytes, Base64.URL_SAFE | Base64.NO_PADDING | Base64.NO_WRAP);
            if (p != null) p.edit().putString(KEY_INSTALL, id).apply();
        }
        return id;
    }

    /** Signed in, or null. */
    public static Account account() {
        SharedPreferences p = accountPrefs();
        String json = p != null ? p.getString(KEY_ACCOUNT, null) : null;
        if (json == null || token() == null) return null;
        try {
            return Account.from(new JSONObject(json));
        } catch (JSONException e) {
            return null;
        }
    }

    private static String token() {
        SharedPreferences p = accountPrefs();
        String token = p != null ? p.getString(KEY_TOKEN, null) : null;
        // A sign-in made on the real server is never sent to a test copy set over adb, or back.
        return token != null && p.getString(KEY_TOKEN_SERVER, BASE).equals(server()) ? token : null;
    }

    /** Says it's the patches asking. Android's own words for it name the phone and its version. */
    private static HttpURLConnection connect(String path) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(server() + path).openConnection();
        c.setRequestProperty("User-Agent", "southstar21-patches");
        return c;
    }

    /** Whether the server reads the install's id from {@link #INSTALL_HEADER}, so it needn't go in the URL. */
    static boolean installHeaderRead() {
        SharedPreferences p = prefs();
        return p != null && server().equals(p.getString(KEY_INSTALL_HEADER, null));
    }

    static void markInstallHeaderRead() {
        SharedPreferences p = prefs();
        if (p != null && !installHeaderRead()) p.edit().putString(KEY_INSTALL_HEADER, server()).apply();
    }

    private static void storeAccount(String token, Account account) {
        SharedPreferences p = accountPrefs();
        if (p == null) return;
        try {
            SharedPreferences.Editor e = p.edit();
            if (token != null) e.putString(KEY_TOKEN, token).putString(KEY_TOKEN_SERVER, server());
            e.putString(KEY_ACCOUNT, account.json().toString()).apply();
        } catch (JSONException ignored) {
        }
    }

    /** Held while a refreshed sign-in is stored, and while it's removed. */
    private static final Object ACCOUNT = new Object();

    public static void signOut() {
        synchronized (ACCOUNT) {
            SharedPreferences p = accountPrefs();
            if (p != null) p.edit().remove(KEY_TOKEN).remove(KEY_TOKEN_SERVER).remove(KEY_ACCOUNT).apply();
        }
    }

    /** Themes added from this phone, by id: the server counts an add once, this shows it. */
    public static boolean added(String themeId) {
        SharedPreferences p = prefs();
        return p != null && p.getString(KEY_ADDED, "").contains("," + themeId + ",");
    }

    private static void markAdded(String themeId) {
        SharedPreferences p = prefs();
        if (p == null || added(themeId)) return;
        String list = p.getString(KEY_ADDED, ",");
        p.edit().putString(KEY_ADDED, (list.isEmpty() ? "," : list) + themeId + ",").apply();
    }

    // endregion

    // region Calls

    public static <T> void async(Work<T> work, Callback<T> callback) {
        async(false, work, callback);
    }

    /** {@link #async} for a call that can take minutes. */
    static <T> void asyncLong(Work<T> work, Callback<T> callback) {
        async(true, work, callback);
    }

    private static <T> void async(boolean long_, Work<T> work, Callback<T> callback) {
        Runnable job = () -> {
            T value = null;
            String error = null;
            try {
                value = work.run();
            } catch (Failure f) {
                error = f.getMessage();
            } catch (Throwable t) {
                // An Error too (out of memory, say): whoever waits always gets an answer.
                error = "Something went wrong. Try again.";
            }
            T v = value;
            String err = error;
            MAIN.post(() -> {
                Background.assertMain("Api callback");
                callback.done(v, err);
            });
        };
        if (long_) Background.runLong(job);
        else Background.run(job);
    }

    static String q(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (Exception e) {
            return value;
        }
    }

    /** A filter value, quoted for PocketBase. */
    private static String quoted(String value) {
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    /** Calls the server: a JSONObject, JSONArray or null (no content). */
    static Object call(String method, String path, JSONObject body, boolean auth) throws Failure {
        return call(method, path, body, auth, null);
    }

    /** {@link #call}, with the install's id in {@link #INSTALL_HEADER} when {@code install} isn't null. */
    static Object call(String method, String path, JSONObject body, boolean auth, String install) throws Failure {
        // The promise on the first-open notice and in the policy, kept here: nothing goes out
        // before the policy as it is now is agreed to, whichever page or sheet asks.
        if (!consented()) throw new Failure(0, "Open Community and agree to the privacy policy first.");
        HttpURLConnection c = null;
        try {
            c = connect(path);
            c.setRequestMethod(method);
            c.setConnectTimeout(10_000);
            c.setReadTimeout(15_000);
            c.setRequestProperty("Accept", "application/json");
            authorize(c, auth);
            if (install != null) c.setRequestProperty(INSTALL_HEADER, install);
            if (body != null) {
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type", "application/json");
                try (OutputStream out = c.getOutputStream()) {
                    out.write(body.toString().getBytes(StandardCharsets.UTF_8));
                }
            }
            return answerOf(c, auth);
        } catch (Failure f) {
            throw f;
        } catch (IOException e) {
            throw new Failure(0, "Can't reach Community right now. Check your connection and try again.");
        } finally {
            if (c != null) c.disconnect();
        }
    }

    /**
     * The health status messages switched on, as the server lists them, field by field. Nothing
     * goes with the request: no install id, no account, not even the Instagram version (the app
     * picks the messages for its own build).
     */
    public static List<java.util.Map<String, Object>> healthMessages() throws Failure {
        Object answer = call("GET", "/api/community/health", null, false);
        List<java.util.Map<String, Object>> out = new ArrayList<>();
        JSONArray items = answer instanceof JSONObject ? ((JSONObject) answer).optJSONArray("items") : null;
        for (int i = 0; items != null && i < items.length(); i++) {
            JSONObject o = items.optJSONObject(i);
            if (o == null) continue;
            java.util.Map<String, Object> fields = new java.util.HashMap<>();
            java.util.Iterator<String> keys = o.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                Object value = o.opt(key);
                fields.put(key, value == JSONObject.NULL ? null : value);
            }
            out.add(fields);
        }
        return out;
    }

    /** Sends the signed-in token, when the call is one that signs in. */
    private static void authorize(HttpURLConnection c, boolean auth) {
        String token = auth ? token() : null;
        if (token != null) c.setRequestProperty("Authorization", token);
    }

    /** Waits for the status and body of {@code c}, then reads them as {@link #answer} does. */
    private static Object answerOf(HttpURLConnection c, boolean auth) throws IOException, Failure {
        int status = c.getResponseCode();
        InputStream in = status >= 400 ? c.getErrorStream() : c.getInputStream();
        String text = in != null ? read(in) : "";
        return answer(status, text, auth);
    }

    private static String read(InputStream in) throws IOException {
        StringBuilder s = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            char[] buf = new char[4096];
            int n;
            while ((n = r.read(buf)) > 0) s.append(buf, 0, n);
        }
        return s.toString();
    }

    /** A file sent with {@link #upload}: its form field, file name, type and where to read it. */
    static final class FilePart {
        final String field, name, mime;
        final Uri uri;

        FilePart(String field, String name, String mime, Uri uri) {
            this.field = field;
            this.name = name;
            this.mime = mime;
            this.uri = uri;
        }
    }

    /**
     * An upload under way. It can be cancelled until the server has all of it; after that it's
     * sent, and only its answer is waited for.
     */
    static final class Sending {
        private boolean cancelled, written;
        private volatile HttpURLConnection connection;

        /** Stops it if the server doesn't have all of it yet; answers whether it stopped. */
        synchronized boolean cancel() {
            if (written) return false;
            cancelled = true;
            HttpURLConnection c = connection;
            // Its own thread: the pools may be busy, and disconnecting can wait on the network.
            if (c != null) Background.runLong(c::disconnect);
            return true;
        }

        synchronized boolean cancelled() {
            return cancelled;
        }

        /** Before the last bytes go: from here on it can't be called back. */
        private synchronized void finish() throws Failure {
            if (cancelled) throw new Failure(0, "Not sent.");
            written = true;
        }

        private void check() throws Failure {
            if (cancelled()) throw new Failure(0, "Not sent.");
            // Stop using during a send: nothing more goes out, the rest of this one included.
            if (!consented()) throw new Failure(0, "Open Community and agree to the privacy policy first.");
        }
    }

    /**
     * Posts multipart/form-data: {@code data} as a JSON part named "data", then the files. Same
     * consent check and answers as {@link #call}. The files are streamed, never held in memory.
     */
    static Object upload(String path, JSONObject data, List<FilePart> files, boolean auth, Sending sending)
            throws Failure {
        sending.check();
        CommunityApp app = CommunityApp.get();
        android.content.Context context = app != null ? app.context() : null;
        if (context == null) throw new Failure(0, "Something went wrong. Try again.");
        String boundary = "----southstar21" + Long.toHexString(new SecureRandom().nextLong());
        HttpURLConnection c = null;
        try {
            c = connect(path);
            sending.connection = c;
            c.setRequestMethod("POST");
            c.setConnectTimeout(10_000);
            // Up to 40 MB of screenshots on a slow connection.
            c.setReadTimeout(120_000);
            c.setDoOutput(true);
            c.setChunkedStreamingMode(64 * 1024);
            c.setRequestProperty("Accept", "application/json");
            c.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
            authorize(c, auth);
            OutputStream out = c.getOutputStream();
            boolean whole = false;
            try {
                out.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"data\"\r\n"
                        + "Content-Type: application/json; charset=utf-8\r\n\r\n").getBytes(StandardCharsets.UTF_8));
                out.write(data.toString().getBytes(StandardCharsets.UTF_8));
                out.write("\r\n".getBytes(StandardCharsets.UTF_8));
                byte[] buf = new byte[64 * 1024];
                for (FilePart f : files) {
                    String name = f.name.replaceAll("[\"\\\\\r\n]", "_");
                    out.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"" + f.field
                            + "\"; filename=\"" + name + "\"\r\nContent-Type: " + f.mime + "\r\n\r\n")
                            .getBytes(StandardCharsets.UTF_8));
                    try (InputStream in = context.getContentResolver().openInputStream(f.uri)) {
                        if (in == null) throw new IOException("Can't open " + f.uri);
                        int n;
                        while ((n = in.read(buf)) > 0) {
                            sending.check();
                            out.write(buf, 0, n);
                        }
                    }
                    out.write("\r\n".getBytes(StandardCharsets.UTF_8));
                }
                sending.check();
                sending.finish();
                out.write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
                whole = true;
            } finally {
                // Stopped part way: drop the connection, so the server never gets a whole request.
                if (whole) out.close();
                else c.disconnect();
            }
            return answerOf(c, auth);
        } catch (Failure f) {
            throw f;
        } catch (IOException | SecurityException e) {
            throw new Failure(0, "Can't reach Community right now. Check your connection and try again.");
        } finally {
            if (c != null) c.disconnect();
        }
    }

    /** What the server answered: its JSON, null for no content, or a failure worded for the person. */
    private static Object answer(int status, String text, boolean auth) throws Failure {
        if (status >= 400) {
            if (status == 401 && auth) signOut();
            throw new Failure(status, message(status, text));
        }
        // A redirect that wasn't followed (to another scheme) is no answer.
        if (status >= 300) throw new Failure(status, "Something went wrong on the server. Try again in a bit.");
        if (text.trim().isEmpty()) return null;
        Object value;
        try {
            value = new JSONTokener(text).nextValue();
        } catch (JSONException e) {
            value = null;
        }
        // A web page in place of an answer (a Cloudflare check, say): the connection itself is fine.
        if (!(value instanceof JSONObject) && !(value instanceof JSONArray)) {
            throw new Failure(status, "Community didn't answer as expected. Try again in a bit.");
        }
        return value;
    }

    /** What to tell the person: the server's own words where it explains, else something plain. */
    private static String message(int status, String text) {
        if (status == 401) return "You were signed out. Sign in again to carry on.";
        if (status == 413) return "That's too big to send. Try fewer or smaller screenshots.";
        String server = null;
        boolean json = false;
        try {
            JSONObject o = new JSONObject(text);
            json = true;
            JSONObject data = o.optJSONObject("data");
            if (data != null && data.length() > 0) {
                String field = data.keys().next();
                JSONObject f = data.optJSONObject(field);
                if ("handle".equals(field)) {
                    String code = f != null ? f.optString("code") : "";
                    server = code.contains("unique") ? "That name is taken. Try another."
                            : "Use 3 to 24 lowercase letters, numbers, dots or underscores.";
                }
            }
            if (server == null) server = o.optString("message", null);
        } catch (JSONException ignored) {
        }
        // The bug report limit explains itself ("You've sent 3 reports today..."); PocketBase's own
        // limiter only says "Too Many Requests".
        if (status == 429) {
            return server != null && !server.isEmpty() && !server.contains("Too Many Requests") ? server
                    : "That's a lot at once. Wait a minute and try again.";
        }
        if (server != null && status == 400 && !server.startsWith("Failed")) return server;
        if (status == 404) return "That isn't in Community any more.";
        // A 403 that isn't the server's own JSON comes from Cloudflare in front of it.
        if (status == 403) return json ? "That isn't allowed." : "Community turned this away for now. Try again in a bit.";
        return "Something went wrong on the server. Try again in a bit.";
    }

    // region Themes

    /** Whether the server takes this app's themes: null while it hasn't said. It always took Instagram's. */
    private static volatile Boolean themesTaken;

    static final String THEMES_NOT_YET = "The gallery isn't ready for this app yet. Check back after the next update.";

    static Boolean themesTaken() {
        return ThemeCodes.INSTAGRAM.equals(CommunityApp.get().id()) ? Boolean.TRUE : themesTaken;
    }

    /** Asks the server whether it takes this app's themes. */
    static void checkThemes(Callback<Boolean> callback) {
        async(() -> {
            if (!Boolean.TRUE.equals(themesTaken())) call("GET", "/api/community/top?limit=1&period=all" + apps(own()), null);
            return Boolean.TRUE.equals(themesTaken());
        }, callback);
    }

    /** What the server says it takes, in an answer to a request that names its apps. An older one says nothing. */
    static boolean takesThemes(java.util.Map<String, ?> answer, String app) {
        return Json.list(answer.get("themes")).contains(app);
    }

    private static List<String> own() {
        return java.util.Collections.singletonList(CommunityApp.get().id());
    }

    /** This app, then the others whose themes can fit it. */
    private static List<String> fitting() {
        List<String> apps = new ArrayList<>(own());
        apps.addAll(ThemeCodes.others(CommunityApp.get().id()));
        return apps;
    }

    /** The apps whose themes are asked for: without, the server only gives Instagram's. */
    private static String apps(List<String> apps) {
        return "&apps=" + android.text.TextUtils.join(",", apps);
    }

    /** Calls the server for themes, and reads in passing what it takes. */
    private static JSONObject call(String method, String path, JSONObject body) throws Failure {
        JSONObject o = (JSONObject) call(method, path, body, false);
        if (path.startsWith("/api/community/top")) {
            themesTaken = takesThemes(Json.map(Json.plain(o)), CommunityApp.get().id());
        }
        return o;
    }

    /** The themes in {@code o} that were made in one of {@code apps} and fit this app's bar. */
    private static List<Theme> fitting(JSONObject o, List<String> apps) {
        List<Theme> out = new ArrayList<>();
        JSONArray items = o != null ? o.optJSONArray("items") : null;
        for (int i = 0; items != null && i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            Theme t = item != null ? Theme.from(item) : null;
            if (t != null && !t.code.isEmpty() && apps.contains(t.app)) out.add(t);
        }
        return out;
    }

    /** {@code themes} with the ones made in this app first. */
    static List<Theme> ownFirst(List<Theme> themes) {
        List<Theme> out = new ArrayList<>(), others = new ArrayList<>();
        for (Theme t : themes) (t.foreign() ? others : out).add(t);
        out.addAll(others);
        return out;
    }

    /** What to ask for after {@code at}: this app's pages count up from 1, then the others' down from -1. 0 at the end. */
    static int nextPart(int at, boolean more, boolean others) {
        if (at > 0) return more ? at + 1 : others ? -1 : 0;
        return more ? at - 1 : 0;
    }

    /** Fewer than this many and the next part is loaded with it. */
    private static final int ENOUGH = 8;

    /**
     * Approved themes, newest ("-created") or most added ("-adds") first, this app's own before the others';
     * {@code search} by name or code. {@code from} is 1, or the last answer's {@link Page#next}.
     */
    public static void themes(String sort, String search, int from, Callback<Page<Theme>> callback) {
        async(() -> {
            CommunityApp app = CommunityApp.get();
            String filter = "status=\"approved\"";
            if (search != null && !search.trim().isEmpty()) {
                String code = ThemeCodes.own(search, app.id(), app.looks());
                if (code == null) {
                    filter += " && name~" + quoted(search.trim());
                } else {
                    List<String> either = new ArrayList<>();
                    for (String one : ThemeCodes.everywhere(code, app.id())) either.add("code=" + quoted(one));
                    filter += " && (" + android.text.TextUtils.join(" || ", either) + ")";
                }
            }
            List<String> others = ThemeCodes.others(app.id());
            Page<Theme> out = new Page<>();
            int at = from;
            for (int asked = 0; asked < 6 && at != 0 && out.items.size() < ENOUGH; asked++) {
                List<String> apps = at > 0 ? own() : others;
                JSONObject o = call("GET", "/api/collections/themes/records?perPage=20&page=" + Math.abs(at)
                        + "&sort=" + q(sort) + "&expand=creator" + apps(apps) + "&filter=" + q(filter), null);
                out.items.addAll(fitting(o, apps));
                at = nextPart(at, o.optInt("page", 1) < o.optInt("totalPages", 1), !others.isEmpty());
            }
            out.next = at;
            return out;
        }, callback);
    }

    /** The approved themes of one creator, most added first. */
    public static void creatorThemes(String creator, Callback<List<Theme>> callback) {
        async(() -> fitting(call("GET", "/api/collections/themes/records?perPage=50&sort=-adds"
                + "&expand=creator" + apps(fitting()) + "&filter=" + q("status=\"approved\" && creator=" + quoted(creator)),
                null), fitting()), callback);
    }

    /** Theme of the Month: the latest one picked, or null. */
    public static void featured(Callback<Theme> callback) {
        async(() -> latest(fitting(call("GET", "/api/collections/themes/records?perPage=6&sort=-month"
                + "&expand=creator" + apps(fitting()) + "&filter=" + q("status=\"approved\" && month!=\"\""), null), fitting())),
                callback);
    }

    /**
     * Of the latest month's: Instagram has one of its own, and Reddit, X, YouTube and Pinterest one together.
     * This app's if there is one, then one of its group.
     */
    static Theme latest(List<Theme> themes) {
        Theme best = null;
        for (Theme t : themes) {
            int later = best == null ? 1 : t.month.compareTo(best.month);
            if (later > 0 || later == 0 && near(t) < near(best)) best = t;
        }
        return best;
    }

    private static int near(Theme t) {
        return !t.foreign() ? 0 : ThemeCodes.INSTAGRAM.equals(t.app) ? 2 : 1;
    }

    // endregion

    /** One theme, for a link to it; one that doesn't fit this app's bar comes with an empty code. */
    public static void theme(String id, Callback<Theme> callback) {
        async(() -> Theme.from((JSONObject) call("GET", "/api/collections/themes/records/" + q(id) + "?expand=creator"
                + apps(ThemeCodes.all()), null, true)), callback);
    }

    /** The error {@link #top} answers for a week or a month when the server has no rankings yet. */
    static final String NO_RANKINGS = "Rankings aren't on the server yet.";

    /**
     * Approved themes ranked by adds in a period: "week", "month" or "all". A server without
     * rankings answers with all-time adds for "all", and {@link #NO_RANKINGS} for the rest.
     */
    public static void top(String period, Callback<List<Theme>> callback) {
        async(() -> {
            List<String> apps = fitting();
            try {
                List<Theme> out = fitting(call("GET", "/api/community/top?limit=50&period=" + q(period) + apps(apps), null), apps);
                // Counted here: the places of themes that don't fit this app would be missing.
                for (int i = 0; i < out.size(); i++) out.get(i).rank = i + 1;
                return out;
            } catch (Failure f) {
                if (f.status != 404) throw f;
                if (!"all".equals(period)) throw new Failure(404, NO_RANKINGS);
                List<Theme> out = fitting(call("GET", "/api/collections/themes/records?perPage=50"
                        + "&sort=-adds&expand=creator" + apps(apps) + "&filter=" + q("status=\"approved\""), null), apps);
                for (int i = 0; i < out.size(); i++) {
                    Theme t = out.get(i);
                    t.rank = i + 1;
                    t.periodAdds = t.adds;
                }
                return out;
            }
        }, callback);
    }

    /** The creators whose themes were added most, all time. */
    public static void creators(Callback<List<Creator>> callback) {
        async(() -> {
            JSONArray rows = (JSONArray) call("GET", "/api/community/creators?" + apps(own()).substring(1), null, false);
            List<Creator> out = new ArrayList<>();
            for (int i = 0; rows != null && i < rows.length(); i++) {
                Creator c = Creator.from(rows.optJSONObject(i));
                c.rank = i + 1;
                out.add(c);
            }
            return out;
        }, callback);
    }

    /** A creator's public side: handle, avatar and when they joined. */
    public static void creator(String id, Callback<Creator> callback) {
        async(() -> Creator.from((JSONObject) call("GET", "/api/collections/users/records/" + q(id), null, false)),
                callback);
    }

    /** Counts an add from this install (once per install), and remembers it here. */
    public static void add(String themeId, Callback<Integer> callback) {
        async(() -> {
            JSONObject o = (JSONObject) call("POST", "/api/community/themes/" + q(themeId) + "/add",
                    new JSONObject().put("install", install()), false);
            markAdded(themeId);
            return o != null ? o.optInt("adds") : 0;
        }, callback);
    }

    public static void report(String themeId, String reason, Callback<Boolean> callback) {
        async(() -> {
            call("POST", "/api/community/themes/" + q(themeId) + "/report",
                    new JSONObject().put("install", install()).put("reason", reason), false);
            return true;
        }, callback);
    }

    /** Your rating of a theme: {ratingId, stars}, or null if you haven't rated it. */
    public static void myRating(String themeId, Callback<String[]> callback) {
        async(() -> {
            Account me = account();
            if (me == null) return null;
            JSONObject o = (JSONObject) call("GET", "/api/collections/ratings/records?perPage=1&filter="
                    + q("theme=" + quoted(themeId) + " && user=" + quoted(me.id)), null, true);
            JSONArray items = o.optJSONArray("items");
            if (items == null || items.length() == 0) return null;
            JSONObject r = items.optJSONObject(0);
            return new String[]{r.optString("id"), String.valueOf(r.optInt("stars"))};
        }, callback);
    }

    /** Rates a theme, or changes your rating ({@code ratingId} not null); answers the rating's id. */
    public static void rate(String themeId, String ratingId, int stars, Callback<String> callback) {
        async(() -> {
            Account me = account();
            if (me == null) throw new Failure(401, "Sign in to rate themes.");
            JSONObject o = ratingId != null
                    ? (JSONObject) call("PATCH", "/api/collections/ratings/records/" + q(ratingId),
                    new JSONObject().put("stars", stars), true)
                    : (JSONObject) call("POST", "/api/collections/ratings/records",
                    new JSONObject().put("theme", themeId).put("user", me.id).put("stars", stars), true);
            return o.optString("id");
        }, callback);
    }

    /** Sends one of your builds for review, if the server takes this app's. */
    public static void share(String name, String code, Callback<Theme> callback) {
        async(() -> {
            if (!Boolean.TRUE.equals(themesTaken())) {
                call("GET", "/api/community/top?limit=1&period=all" + apps(own()), null);
                if (!Boolean.TRUE.equals(themesTaken())) throw new Failure(404, THEMES_NOT_YET);
            }
            return Theme.from((JSONObject) call("POST", "/api/collections/themes/records?" + apps(own()).substring(1),
                    new JSONObject().put("name", name).put("code", code), true));
        }, callback);
    }

    /** Your themes from every app, any state, newest first. */
    public static void myThemes(Callback<List<Theme>> callback) {
        async(() -> {
            Account me = account();
            List<Theme> out = new ArrayList<>();
            if (me == null) return out;
            JSONObject o = (JSONObject) call("GET", "/api/collections/themes/records?perPage=100&sort=-created"
                    + apps(ThemeCodes.all()) + "&filter=" + q("creator=" + quoted(me.id)), null, true);
            JSONArray items = o.optJSONArray("items");
            for (int i = 0; items != null && i < items.length(); i++) out.add(Theme.from(items.optJSONObject(i)));
            return out;
        }, callback);
    }

    public static void deleteTheme(String id, Callback<Boolean> callback) {
        async(() -> {
            call("DELETE", "/api/collections/themes/records/" + q(id), null, true);
            return true;
        }, callback);
    }

    public static void updateProfile(String handle, int avatar, Callback<Account> callback) {
        async(() -> {
            Account me = account();
            if (me == null) throw new Failure(401, "You were signed out. Sign in again to carry on.");
            JSONObject o = (JSONObject) call("PATCH", "/api/collections/users/records/" + q(me.id),
                    new JSONObject().put("handle", handle).put("avatar", avatar), true);
            Account a = Account.from(o);
            a.provider = me.provider;
            storeAccount(null, a);
            return a;
        }, callback);
    }

    /**
     * Deletes your account, your themes, your ratings and your bug reports, then signs you out
     * here. The reports this phone sent while signed out aren't the account's on the server, so
     * they're deleted one by one first.
     */
    public static void deleteAccount(Callback<Boolean> callback) {
        async(() -> {
            Account me = account();
            if (me != null) {
                Bugs.deleteAllNow();
                call("DELETE", "/api/collections/users/records/" + q(me.id), null, true);
            }
            signOut();
            // The account's reports went with it.
            Bugs.forget();
            return true;
        }, callback);
    }

    /** Checks the sign-in is still good and freshens it; signs out if the server says no. */
    public static void refresh(Callback<Account> callback) {
        async(() -> {
            Account me = account();
            if (me == null) return null;
            String sent = token();
            JSONObject o = (JSONObject) call("POST", "/api/collections/users/auth-refresh", null, true);
            Account a = Account.from(o.getJSONObject("record"));
            a.provider = me.provider;
            synchronized (ACCOUNT) {
                // Signed out, or Community stopped, while the server answered: it stays that way.
                if (sent == null || !sent.equals(token()) || !consented()) return account();
                storeAccount(o.optString("token", null), a);
            }
            return a;
        }, callback);
    }

    // endregion

    // region Signing in

    /** A sign-in under way: cancel it, e.g. when its sheet closes. */
    public static final class SignIn {
        private volatile boolean cancelled;
        private volatile HttpURLConnection stream;

        public void cancel() {
            cancelled = true;
            HttpURLConnection s = stream;
            if (s != null) {
                // Its own thread: the pool may be busy, and disconnecting can wait on the network.
                Background.runLong(s::disconnect);
            }
        }
    }

    /**
     * Signs in with "google" or "github": the browser opens on the provider, and the code
     * comes back over PocketBase's realtime connection (no link back into the app needed).
     * Answers whether the account is new.
     */
    public static SignIn signIn(Activity activity, String provider, Callback<Boolean> callback) {
        SignIn flow = new SignIn();
        asyncLong(() -> {
            JSONObject methods = (JSONObject) call("GET", "/api/collections/users/auth-methods", null, false);
            JSONObject oauth = methods.optJSONObject("oauth2");
            JSONArray providers = oauth != null ? oauth.optJSONArray("providers") : null;
            JSONObject chosen = null;
            for (int i = 0; providers != null && i < providers.length(); i++) {
                if (provider.equals(providers.optJSONObject(i).optString("name"))) chosen = providers.optJSONObject(i);
            }
            if (chosen == null) throw new Failure(0, "Signing in with that isn't available right now.");

            HttpURLConnection stream = connect("/api/realtime");
            flow.stream = stream;
            try {
                stream.setRequestProperty("Accept", "text/event-stream");
                stream.setConnectTimeout(10_000);
                // Long enough to sign in, and PocketBase pings idle streams.
                stream.setReadTimeout(6 * 60_000);
                BufferedReader events = new BufferedReader(new InputStreamReader(stream.getInputStream(),
                        StandardCharsets.UTF_8));
                String[] connect = nextEvent(events, flow);
                String clientId = connect != null ? new JSONObject(connect[1]).optString("clientId") : "";
                if (clientId.isEmpty()) throw new Failure(0, "Can't reach Community right now. Try again.");
                call("POST", "/api/realtime", new JSONObject().put("clientId", clientId)
                        .put("subscriptions", new JSONArray().put("@oauth2")), false);

                Uri given = Uri.parse(chosen.optString("authURL") + Uri.encode(redirect()));
                Uri.Builder url = given.buildUpon().clearQuery();
                for (String name : given.getQueryParameterNames()) {
                    url.appendQueryParameter(name, "state".equals(name) ? clientId : given.getQueryParameter(name));
                }
                Uri open = url.build();
                MAIN.post(() -> {
                    try {
                        activity.startActivity(new Intent(Intent.ACTION_VIEW, open).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                    } catch (Exception ignored) {
                        flow.cancel();
                    }
                });

                while (true) {
                    String[] event = nextEvent(events, flow);
                    if (event == null) throw new Failure(0, flow.cancelled ? "" : "Sign-in took too long. Try again.");
                    if (!"@oauth2".equals(event[0])) continue;
                    JSONObject data = new JSONObject(event[1]);
                    if (!clientId.equals(data.optString("state"))) continue;
                    if (!data.optString("error").isEmpty() || data.optString("code").isEmpty()) {
                        throw new Failure(0, "Sign-in was cancelled.");
                    }
                    JSONObject auth = (JSONObject) call("POST", "/api/collections/users/auth-with-oauth2",
                            new JSONObject().put("provider", provider).put("code", data.optString("code"))
                                    .put("codeVerifier", chosen.optString("codeVerifier")).put("redirectURL", redirect()),
                            false);
                    Account account = Account.from(auth.getJSONObject("record"));
                    account.provider = provider;
                    storeAccount(auth.getString("token"), account);
                    JSONObject meta = auth.optJSONObject("meta");
                    return meta != null && meta.optBoolean("isNew");
                }
            } catch (IOException e) {
                throw new Failure(0, flow.cancelled ? "" : "Can't reach Community right now. Try again.");
            } finally {
                stream.disconnect();
            }
        }, (isNew, error) -> {
            if (flow.cancelled) return;
            callback.done(isNew, error);
        });
        return flow;
    }

    /** The next server-sent event: {name, data}, or null when the stream ends or is cancelled. */
    private static String[] nextEvent(BufferedReader in, SignIn flow) throws IOException {
        String name = null;
        StringBuilder data = new StringBuilder();
        String line;
        while (!flow.cancelled && (line = in.readLine()) != null) {
            if (line.isEmpty()) {
                if (name != null || data.length() > 0) return new String[]{name, data.toString()};
                continue;
            }
            if (line.startsWith("event:")) name = line.substring(6).trim();
            else if (line.startsWith("data:")) data.append(line.substring(5).trim());
        }
        return null;
    }

    // endregion
}
