package app.mightymorphing.extension.joey;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.SystemClock;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Development logging for every Reddit API request Joey makes, shown in Report a problem.
 * <p>
 * Two layers are watched. The "client" layer is Joey's request entry (rate limiting, errors turned
 * into exceptions). The "http" layer is the actual network call. A request that starts and never
 * finishes, or one that fails at the client layer without ever reaching the http layer, shows up
 * clearly. An instant failure with no network call looks different from a timeout.
 * <p>
 * Privacy: only fixed fields are written. Paths keep known Reddit words and replace everything else
 * (subreddit names, user names, post ids) with an asterisk. Query strings keep their key names only.
 * Exceptions keep their class names only. Nothing from a reply body is stored.
 */
public final class ApiTrace {
    private static final String FILE = "morphe_api_trace.txt";
    private static final int KEEP_ALL = 160;
    private static final int KEEP_PROBLEMS = 60;
    private static final Object LOCK = new Object();
    private static final List<String> ALL = new ArrayList<>();
    private static final List<String> PROBLEMS = new ArrayList<>();
    private static final Map<Integer, Active> IN_FLIGHT = new ConcurrentHashMap<>();
    private static final ThreadLocal<Active> CLIENT = new ThreadLocal<>();
    private static final ThreadLocal<Active> HTTP = new ThreadLocal<>();
    private static final AtomicBoolean SAVE_PENDING = new AtomicBoolean();
    private static final Set<String> WORDS = new HashSet<>(Arrays.asList(
            "api", "v1", "info", "morechildren", "access_token", "me", "r", "u", "user", "comments",
            "hot", "new", "top", "rising", "controversial", "best", "search", "subreddits", "mine",
            "subscriber", "contributor", "moderator", "about", "by_id", "vote", "save", "unsave", "submit",
            "comment", "del", "editusertext", "hide", "unhide", "read_message", "unread_message",
            "inbox", "unread", "sent", "message", "sidebar", "rules", "wiki", "saved", "submitted",
            "upvoted", "downvoted", "gilded", "overview", "duplicates", "random", "popular", "default",
            "friends", "prefs", "multi", "listing", "trending_subreddits", "subscribe", "sendreplies",
            "report", "block", "compose", "collapse_message", "uncollapse_message", "mod", "needs_review",
            "unmoderated", "reports", "spam", "queue", "log", "stylesheet", "flair", "link_flair",
            "user_flair", "selectflair", "live", "poll", "gallery", "image_upload_s3", "media",
            "subreddit_autocomplete_v2", "search_reddit_names", "karma", "trophies", "where", "friend",
            "unfriend", "lock", "unlock", "marknsfw", "unmarknsfw", "spoiler", "unspoiler", "set_contest_mode",
            "sticky_post", "approve", "remove", "distinguish", "ignore_reports", "unignore_reports",
            "set_suggested_sort", "following", "followers", "set_subreddit_sticky"));

    private static int sequence;
    private static boolean loaded;
    private static final long PROCESS_START_WALL = System.currentTimeMillis();
    private static final long PROCESS_START_ELAPSED = SystemClock.elapsedRealtime();

    // Counters for this run of Joey.
    private static int clientTotal, clientOk, clientFail;
    private static int httpTotal, http2xx, http3xx, http4xx, http5xx, httpOther, httpThrew, httpAbandoned;
    private static int streak, longestStreak, slowOver10s, ownTotal, ownFail;
    // Reddit limit check: what the rate-limit headers said, and whether this build logs in with another app's ID.
    private static int rlSamples, rlNoHeader, rlMaxUsed, rlFirstUsed = -1, rlFirstLeft = -1;
    private static int rlWindowMin = Integer.MAX_VALUE, rlWindowMax, rlLastReset = -1, rlLastLeft = -1;
    private static long rlFirstWall;
    private static volatile boolean spoofedClient;
    private static int blockedByWait;
    private static long last429Wall;
    private static long lastOkWall, lastFailWall, slowestMs;
    private static String slowestRoute = "";
    private static final Map<Integer, Integer> CODES = new TreeMap<>();
    private static final Map<String, Integer> THROWS = new TreeMap<>();

    private static String netCache = "";
    private static long netAt;

    private ApiTrace() {
    }

    private static final class Active {
        int id;
        String layer;
        String method;
        String route;
        String keys;
        boolean basic;
        long startWall;
        long startElapsed;
        String thread;
        String net;
        int rawCode = -1;
        String rawNote = "";
    }

    // ---- Hooks called from the patched Joey methods. None of these may throw. ----

    static boolean usingOtherClient() {
        return spoofedClient;
    }

    /** Called by the "Log in with your own client ID" patch whenever Joey asks for its client ID. */
    public static void spoofedClient() {
        spoofedClient = true;
    }

    /** Start of Joey's request entry (net.dean.jraw.http.l.a). */
    public static void clientBegin(Object request) {
        begin("client", CLIENT, request);
    }

    /** Normal end of Joey's request entry. */
    public static void clientEnd(Object request, Object response) {
        end(CLIENT, request, response, false);
    }

    /** Joey's request entry returned normally. The request is read back from the reply. */
    public static void clientDone(Object response) {
        try {
            end(CLIENT, response == null ? null : invoke(response, "f"), response, false);
        } catch (Throwable ignored) {
        }
    }

    /**
     * One of Morphe's own requests to Reddit (comment media, rules lookups, editor uploads). These do not
     * go through Joey's client, but they count against the same Reddit limit, so they are logged too.
     */
    static void external(String feature, String url, int code, long ms, String error) {
        try {
            Active a = new Active();
            synchronized (LOCK) {
                a.id = ++sequence;
            }
            a.layer = "morphe-" + clean(feature, 16);
            a.method = "GET";
            try {
                URL parsed = new URL(url);
                a.route = route(parsed.getPath());
                a.keys = keys(parsed.getQuery());
            } catch (Throwable ignored) {
                a.route = "?";
                a.keys = "";
            }
            a.startWall = System.currentTimeMillis() - ms;
            a.startElapsed = SystemClock.elapsedRealtime() - ms;
            a.thread = String.valueOf(Thread.currentThread().getId());
            a.net = network();
            if (error != null && !error.isEmpty()) finish(a, "threw", code, "", -1, "", clean(error, 60));
            else finish(a, "done", code, "", -1, "", "");
        } catch (Throwable ignored) {
        }
    }

    /** Start of the network call (net.dean.jraw.http.j.b). */
    public static void httpBegin(Object request) {
        begin("http", HTTP, request);
    }

    /** Normal end of the network call. */
    public static void httpEnd(Object request, Object response) {
        end(HTTP, request, response, false);
    }

    /** Morphe's own comment code answered the request instead of the network call. */
    public static void httpHandled(Object request, Object response) {
        end(HTTP, request, response, true);
    }

    /**
     * Joey's reply object is being built (net.dean.jraw.http.m constructor). Called before it can throw, so a reply
     * that Joey rejects (for example one with no Content-Type) still leaves its status code and shape in the log.
     */
    public static void rawReply(int code, Object headers, String body) {
        try {
            Active a = HTTP.get();
            if (a == null) return;
            a.rawCode = code;
            String type = headers == null ? null : header(headers, "Content-Type");
            a.rawNote = "raw[type=" + (type == null ? "MISSING" : clean(type, 40))
                    + " len=" + (body == null ? -1 : body.length()) + " kind=" + kind(body)
                    + (headers(headers).isEmpty() ? "" : " " + headers(headers)) + "]";
        } catch (Throwable ignored) {
        }
    }

    /** Morphe refused a request because Reddit's rate limit is in force. Always gets its own line. */
    public static void blocked(Object request, Object error) {
        try {
            Active client = CLIENT.get();
            if (client != null) CLIENT.remove();
            else client = create("client", request);
            finish(client, "threw", -1, "", -1, "blocked-by-morphe", describe(error));
        } catch (Throwable ignored) {
        }
    }

    /** Joey's request entry is about to throw. */
    public static void thrown(Object error) {
        try {
            String what = describe(error);
            Active http = HTTP.get();
            if (http != null) {
                HTTP.remove();
                finish(http, "threw", http.rawCode, "", -1, http.rawNote, what);
            }
            Active client = CLIENT.get();
            if (client != null) {
                CLIENT.remove();
                int c = codeOf(error);
                finish(client, "threw", c > 0 ? c : (http != null ? http.rawCode : -1), "", -1,
                        http != null ? http.rawNote : "", what);
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Joey's login-and-retry wrapper (the RedditClient) is about to throw for good: an expired token,
     * the retry limit, or an error it does not retry. This is the exception the screen turns into
     * "Oops something went wrong".
     */
    public static void giveUp(Object error) {
        try {
            Active a = new Active();
            synchronized (LOCK) {
                a.id = ++sequence;
            }
            a.layer = "final";
            a.method = "-";
            a.route = "(gave up, error shown)";
            a.keys = "";
            a.startWall = System.currentTimeMillis();
            a.startElapsed = SystemClock.elapsedRealtime();
            a.thread = String.valueOf(Thread.currentThread().getId());
            a.net = network();
            finish(a, "threw", codeOf(error), "", -1, "", describe(error));
        } catch (Throwable ignored) {
        }
    }

    // ---- Recording ----

    private static void begin(String layer, ThreadLocal<Active> slot, Object request) {
        try {
            Active old = slot.get();
            if (old != null) {
                slot.remove();
                finish(old, "abandoned", -1, "", -1, "", "no-end-seen");
            }
            Active a = create(layer, request);
            slot.set(a);
            IN_FLIGHT.put(a.id, a);
        } catch (Throwable ignored) {
        }
    }

    private static Active create(String layer, Object request) {
        Active a = new Active();
        synchronized (LOCK) {
            a.id = ++sequence;
        }
        a.layer = layer;
        a.startWall = System.currentTimeMillis();
        a.startElapsed = SystemClock.elapsedRealtime();
        a.thread = String.valueOf(Thread.currentThread().getId());
        a.net = network();
        fill(a, request);
        return a;
    }

    private static void end(ThreadLocal<Active> slot, Object request, Object response, boolean handled) {
        try {
            Active a = slot.get();
            slot.remove();
            if (a == null) a = create(slot == CLIENT ? "client" : "http", request);
            int code = -1;
            int length = -1;
            String body = null;
            Object headers = null;
            if (response != null) {
                Object c = invoke(response, "i");
                if (c instanceof Integer) code = (Integer) c;
                Object b = invoke(response, "h");
                if (b instanceof String) body = (String) b;
                headers = invoke(response, "d");
            }
            if (body != null) length = body.length();
            finish(a, handled ? "morphe" : "done", code, kind(body), length, headers(headers), "");
        } catch (Throwable ignored) {
        }
    }

    private static void fill(Active a, Object request) {
        a.method = "?";
        a.route = "?";
        a.keys = "";
        if (request == null) return;
        try {
            Object method = invoke(request, "e");
            if (method != null) a.method = clean(String.valueOf(method), 8);
            Object url = invoke(request, "g");
            if (url instanceof URL) {
                a.route = route(((URL) url).getPath());
                a.keys = keys(((URL) url).getQuery());
            }
            a.basic = Boolean.TRUE.equals(invoke(request, "h"));
        } catch (Throwable ignored) {
        }
    }

    private static void finish(Active a, String how, int code, String kind, int length, String extra, String what) {
        long ms = Math.max(0, SystemClock.elapsedRealtime() - a.startElapsed);
        IN_FLIGHT.remove(a.id);
        boolean http = "http".equals(a.layer);
        boolean finalLayer = "final".equals(a.layer);
        boolean own = a.layer.startsWith("morphe-");
        boolean threw = "threw".equals(how);
        boolean abandoned = "abandoned".equals(how);
        boolean bad = threw || abandoned || code >= 400 || code <= 0;
        // Morphe's own wait refused this request, so it never reached Reddit.
        boolean refused = threw && extra != null && extra.contains("blocked-by-morphe");
        StringBuilder line = new StringBuilder();
        line.append(new SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(new Date(a.startWall)))
                .append(" #").append(a.id)
                .append(' ').append(a.layer)
                .append(' ').append(a.method)
                .append(' ').append(a.route);
        if (!a.keys.isEmpty()) line.append(" q=").append(a.keys);
        if (a.basic) line.append(" basic");
        line.append(' ').append(ms).append("ms");
        if (threw) {
            line.append(" THREW ").append(what);
            if (code > 0) line.append(" code=").append(code);
        } else if (abandoned) {
            line.append(" NO-END (threw or never returned)");
        } else {
            line.append(' ').append(code);
            if (!kind.isEmpty()) line.append(' ').append(kind);
            if (length >= 0) line.append(" len=").append(length);
            if ("morphe".equals(how)) line.append(" answered-by-morphe");
        }
        if (!extra.isEmpty()) line.append(' ').append(extra);
        line.append(" net=").append(a.net).append(" th=").append(a.thread);
        String text = line.toString();
        synchronized (LOCK) {
            ensureLoaded();
            if (refused) blockedByWait++;
            if (http) noteLimit(code, extra, threw, abandoned, a.route);
            if (http) {
                httpTotal++;
                if (threw) httpThrew++;
                else if (abandoned) httpAbandoned++;
                else if (code >= 200 && code < 300) http2xx++;
                else if (code >= 300 && code < 400) http3xx++;
                else if (code >= 400 && code < 500) http4xx++;
                else if (code >= 500) http5xx++;
                else httpOther++;
                if (code > 0) CODES.put(code, CODES.containsKey(code) ? CODES.get(code) + 1 : 1);
                if (code == 429) last429Wall = System.currentTimeMillis();
            } else if (own) {
                ownTotal++;
                if (bad) ownFail++;
            } else if (!finalLayer) {
                clientTotal++;
                if (bad) clientFail++;
                else clientOk++;
            }
            if (threw) {
                String key = clean(what, 60);
                THROWS.put(key, THROWS.containsKey(key) ? THROWS.get(key) + 1 : 1);
            }
            long now = System.currentTimeMillis();
            if (bad) {
                if (!finalLayer && !own && !refused) {
                    streak++;
                    longestStreak = Math.max(longestStreak, streak);
                }
                lastFailWall = now;
            } else if (http) {
                streak = 0;
                lastOkWall = now;
            }
            if (http && ms > slowestMs) {
                slowestMs = ms;
                slowestRoute = a.route;
            }
            if (http && ms > 10000) slowOver10s++;
            ALL.add(text);
            while (ALL.size() > KEEP_ALL) ALL.remove(0);
            if (bad) {
                PROBLEMS.add(text);
                while (PROBLEMS.size() > KEEP_PROBLEMS) PROBLEMS.remove(0);
            }
        }
        scheduleSave();
    }

    // ---- Describing things ----

    private static String describe(Object error) {
        if (!(error instanceof Throwable)) return "unknown";
        Throwable t = (Throwable) error;
        int code = codeOf(error);
        if (code > 0) return "HttpError" + code;
        StringBuilder out = new StringBuilder(className(t));
        Throwable cause = t.getCause();
        int depth = 0;
        while (cause != null && depth++ < 3) {
            out.append("<-").append(className(cause));
            cause = cause.getCause();
        }
        return out.toString();
    }

    /** Library classes by simple name. Joey's own renamed classes by full name, since "b" says nothing. */
    private static String className(Throwable t) {
        String name = t.getClass().getName();
        if (name.startsWith("java.") || name.startsWith("javax.") || name.startsWith("android.")
                || name.startsWith("okhttp3.") || name.startsWith("okio.")) {
            return t.getClass().getSimpleName();
        }
        return name;
    }

    /** The status code when the error is Joey's "HTTP error" exception, which carries the reply. */
    private static int codeOf(Object error) {
        try {
            if (error == null || !"net.dean.jraw.http.i".equals(error.getClass().getName())) return -1;
            Object reply = invoke(error, "b");
            Object code = reply == null ? null : invoke(reply, "i");
            return code instanceof Integer ? (Integer) code : -1;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static String kind(String body) {
        if (body == null) return "";
        String text = body.trim();
        if (text.isEmpty()) return "empty";
        char first = text.charAt(0);
        if (first == '{' || first == '[') return "json";
        if (first == '<') return "html";
        return "other";
    }

    private static String headers(Object headers) {
        if (headers == null) return "";
        StringBuilder out = new StringBuilder();
        String[][] names = {
                {"x-ratelimit-remaining", "rl-left"}, {"x-ratelimit-used", "rl-used"},
                {"x-ratelimit-reset", "rl-reset"}, {"retry-after", "retry-after"},
                {"server", "server"}, {"via", "via"}};
        for (String[] item : names) {
            String value = header(headers, item[0]);
            if (value != null && !value.isEmpty()) {
                out.append(out.length() == 0 ? "" : " ").append(item[1]).append('=').append(clean(value, 24));
            }
        }
        return out.toString();
    }

    private static String header(Object headers, String name) {
        try {
            java.lang.reflect.Method m = headers.getClass().getMethod("get", String.class);
            Object value = m.invoke(headers, name);
            return value == null ? null : String.valueOf(value);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Known words stay, names and ids become an asterisk. */
    private static String route(String path) {
        if (path == null || path.isEmpty()) return "/";
        StringBuilder out = new StringBuilder();
        String previous = "";
        for (String part : path.split("/")) {
            if (part.isEmpty()) continue;
            String word = part.endsWith(".json") ? part.substring(0, part.length() - 5) : part;
            boolean hide = previous.equals("r") || previous.equals("u") || previous.equals("user")
                    || previous.equals("comments") || previous.equals("by_id") || previous.equals("multi");
            out.append('/').append(!hide && WORDS.contains(word.toLowerCase(Locale.US)) ? word : "*");
            if (part.endsWith(".json")) out.append(".json");
            previous = word.toLowerCase(Locale.US);
        }
        return out.length() == 0 ? "/" : out.toString();
    }

    private static String keys(String query) {
        if (query == null || query.isEmpty()) return "";
        Set<String> names = new TreeSet<>();
        for (String pair : query.split("&")) {
            int eq = pair.indexOf('=');
            String key = clean(eq < 0 ? pair : pair.substring(0, eq), 16);
            if (!key.isEmpty()) names.add(key);
            if (names.size() >= 8) break;
        }
        StringBuilder out = new StringBuilder();
        for (String key : names) out.append(out.length() == 0 ? "" : ",").append(key);
        return out.toString();
    }

    private static String clean(String value, int max) {
        String out = value == null ? "" : value.replaceAll("[^A-Za-z0-9_.:,/<$\\-]", "");
        return out.length() > max ? out.substring(0, max) : out;
    }

    /** Connection type, whether Android thinks it works, and VPN. Cached for a moment. */
    private static String network() {
        long now = SystemClock.elapsedRealtime();
        if (now - netAt < 1500 && !netCache.isEmpty()) return netCache;
        String result = "unknown";
        try {
            Context context = ProblemReport.app();
            ConnectivityManager manager = context == null ? null
                    : (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            Network network = manager == null ? null : manager.getActiveNetwork();
            NetworkCapabilities caps = network == null ? null : manager.getNetworkCapabilities(network);
            if (caps == null) {
                result = "none";
            } else {
                String type = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ? "wifi"
                        : caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ? "cell"
                        : caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ? "eth" : "other";
                boolean valid = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
                boolean vpn = caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN);
                result = type + (valid ? "+ok" : "+unvalidated") + (vpn ? "+vpn" : "");
            }
        } catch (Throwable ignored) {
        }
        netCache = result;
        netAt = now;
        return result;
    }

    private static Object invoke(Object target, String name) {
        try {
            java.lang.reflect.Method m = target.getClass().getMethod(name);
            m.setAccessible(true);
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    // ---- Saving, so lines survive Joey being restarted ----

    private static void ensureLoaded() {
        if (loaded) return;
        Context context = ProblemReport.app();
        if (context == null) return;
        loaded = true;
        try {
            File file = new File(context.getFilesDir(), FILE);
            if (file.exists()) {
                try (InputStream in = new FileInputStream(file)) {
                    byte[] data = new byte[(int) Math.min(file.length(), 256 * 1024)];
                    int read = in.read(data);
                    for (String part : new String(data, 0, Math.max(0, read), StandardCharsets.UTF_8).split("\n")) {
                        if (part.startsWith("A|")) ALL.add(part.substring(2));
                        else if (part.startsWith("P|")) PROBLEMS.add(part.substring(2));
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        ALL.add("---- Joey started " + new SimpleDateFormat("MM-dd HH:mm:ss", Locale.US)
                .format(new Date(PROCESS_START_WALL)) + " ----");
        while (ALL.size() > KEEP_ALL) ALL.remove(0);
    }

    private static void scheduleSave() {
        if (!SAVE_PENDING.compareAndSet(false, true)) return;
        Thread thread = new Thread(() -> {
            try {
                Thread.sleep(2500);
            } catch (InterruptedException ignored) {
            }
            SAVE_PENDING.set(false);
            save();
        }, "morphe-api-trace");
        thread.setDaemon(true);
        thread.start();
    }

    private static void save() {
        Context context = ProblemReport.app();
        if (context == null) return;
        StringBuilder all = new StringBuilder();
        synchronized (LOCK) {
            for (String line : ALL) all.append("A|").append(line).append('\n');
            for (String line : PROBLEMS) all.append("P|").append(line).append('\n');
        }
        try (OutputStream file = new FileOutputStream(new File(context.getFilesDir(), FILE))) {
            file.write(all.toString().getBytes(StandardCharsets.UTF_8));
        } catch (Throwable ignored) {
        }
    }

    // ---- For the report ----

    /** Totals for this run of Joey. */
    static List<String> summary() {
        List<String> out = new ArrayList<>();
        synchronized (LOCK) {
            ensureLoaded();
            SimpleDateFormat time = new SimpleDateFormat("HH:mm:ss", Locale.US);
            long up = (SystemClock.elapsedRealtime() - PROCESS_START_ELAPSED) / 1000;
            out.add("This run of Joey started " + time.format(new Date(PROCESS_START_WALL)) + ", up " + (up / 60) + " min");
            out.add("Joey request entry: " + clientTotal + " total, " + clientOk + " ok, " + clientFail + " failed");
            out.add("Morphe's own Reddit requests (not through Joey's client): " + ownTotal + " total, " + ownFail + " failed");
            out.add("Network calls: " + httpTotal + " total, 2xx " + http2xx + ", 3xx " + http3xx + ", 4xx " + http4xx
                    + ", 5xx " + http5xx + ", other " + httpOther + ", threw " + httpThrew + ", no end seen " + httpAbandoned);
            if (!CODES.isEmpty()) {
                StringBuilder codes = new StringBuilder("Status codes:");
                for (Map.Entry<Integer, Integer> entry : CODES.entrySet()) {
                    codes.append(' ').append(entry.getKey()).append('x').append(entry.getValue());
                }
                out.add(codes.toString());
            }
            if (!THROWS.isEmpty()) {
                StringBuilder errors = new StringBuilder("Exceptions:");
                for (Map.Entry<String, Integer> entry : THROWS.entrySet()) {
                    errors.append(' ').append(entry.getKey()).append('x').append(entry.getValue());
                }
                out.add(errors.toString());
            }
            out.add("Failing in a row now: " + streak + ", longest run of failures: " + longestStreak);
            out.add("Last good network call: " + (lastOkWall == 0 ? "none this run" : time.format(new Date(lastOkWall)))
                    + ", last failure: " + (lastFailWall == 0 ? "none this run" : time.format(new Date(lastFailWall))));
            out.add("Slowest network call: " + slowestMs + "ms, over 10s: " + slowOver10s);
            out.add("In flight now: " + IN_FLIGHT.size());
        }
        return out;
    }


    private static final java.util.regex.Pattern RL_LEFT = java.util.regex.Pattern.compile("rl-left=(\\d+)");
    private static final java.util.regex.Pattern RL_USED = java.util.regex.Pattern.compile("rl-used=(\\d+)");
    private static final java.util.regex.Pattern RL_RESET = java.util.regex.Pattern.compile("rl-reset=(\\d+)");

    private static int number(java.util.regex.Pattern pattern, String text) {
        try {
            java.util.regex.Matcher m = pattern.matcher(text);
            return m.find() ? Integer.parseInt(m.group(1)) : -1;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    /** Remember what Reddit's rate-limit headers said for this network call. Called with LOCK held. */
    private static void noteLimit(int code, String extra, boolean threw, boolean abandoned, String route) {
        try {
            if (abandoned) return;
            // Joey caches the signed-in user's profile and replays its old headers at start-up. They say
            // nothing about the pool now, so they are left out of the numbers.
            if (route != null && route.contains("/api/v1/me")) return;
            int left = number(RL_LEFT, extra);
            int used = number(RL_USED, extra);
            if (left < 0 || used < 0) {
                if (!threw && code >= 200 && code < 300) rlNoHeader++;
                return;
            }
            rlSamples++;
            if (rlFirstUsed < 0) {
                rlFirstUsed = used;
                rlFirstLeft = left;
                rlFirstWall = System.currentTimeMillis();
            }
            int window = used + left;
            rlWindowMin = Math.min(rlWindowMin, window);
            rlWindowMax = Math.max(rlWindowMax, window);
            rlMaxUsed = Math.max(rlMaxUsed, used);
            rlLastLeft = left;
            rlLastReset = number(RL_RESET, extra);
        } catch (Throwable ignored) {
        }
    }

    /** The "is Reddit limiting this client" check for the problem report. */
    static List<String> limitCheck() {
        List<String> out = new ArrayList<>();
        synchronized (LOCK) {
            ensureLoaded();
            out.add("Client ID: " + (spoofedClient
                    ? "another app's (Log in with your own client ID is on)"
                    : "Joey's own, or not asked for yet this run"));
            int tooMany = CODES.containsKey(429) ? CODES.get(429) : 0;
            out.add("Reddit said slow down (429): " + tooMany + " time(s) this run");
            out.add(RateLimit.status());
            out.add("Requests held back by Morphe's own wait: " + blockedByWait
                    + " (never sent to Reddit, not counted as failures)");
            if (rlSamples == 0 && rlNoHeader == 0) {
                out.add("Rate-limit headers: no calls seen yet this run");
                return out;
            }
            out.add("Calls with rate-limit headers: " + rlSamples + ", good calls without them: " + rlNoHeader);
            if (rlSamples > 0) {
                out.add("Pool size (used + left): " + (rlWindowMin == rlWindowMax
                        ? String.valueOf(rlWindowMax) : rlWindowMin + " to " + rlWindowMax)
                        + ", highest used seen: " + rlMaxUsed + ", last left: " + rlLastLeft
                        + ", resets in: " + rlLastReset + "s");
                SimpleDateFormat time = new SimpleDateFormat("HH:mm:ss", Locale.US);
                out.add("First call of this run already showed " + rlFirstUsed + " used, " + rlFirstLeft
                        + " left (at " + time.format(new Date(rlFirstWall))
                        + "). Anything above what this phone sent is other people's traffic.");
            }
            String verdict;
            if (tooMany > 0) {
                long ago = Math.max(0, (System.currentTimeMillis() - last429Wall) / 60000);
                verdict = "limit was hit, last " + (ago == 0 ? "under a minute" : ago + " min") + " ago";
            } else if (rlSamples == 0) {
                verdict = "no limit headers at all, so Reddit is not counting these calls here (possibly exempt)";
            } else if (rlWindowMax > 1000) {
                verdict = "pool is bigger than the usual 1000, likely a different limit than Joey's own";
            } else if (rlMaxUsed >= 900) {
                verdict = "pool is the usual 1000 and nearly ran out";
            } else {
                verdict = "pool is the usual 1000, not hit so far";
            }
            out.add("Verdict: " + verdict);
        }
        return out;
    }

    /** Failed, thrown or never-finished requests, oldest first. */
    static List<String> problems() {
        synchronized (LOCK) {
            ensureLoaded();
            return new ArrayList<>(PROBLEMS);
        }
    }

    /** Every request, oldest first. */
    static List<String> recent() {
        synchronized (LOCK) {
            ensureLoaded();
            return new ArrayList<>(ALL);
        }
    }

    static boolean isEmpty() {
        synchronized (LOCK) {
            ensureLoaded();
            return ALL.size() <= 1 && PROBLEMS.isEmpty();
        }
    }

    static void clear(Context context) {
        synchronized (LOCK) {
            ALL.clear();
            PROBLEMS.clear();
            CODES.clear();
            THROWS.clear();
            clientTotal = clientOk = clientFail = 0;
            httpTotal = http2xx = http3xx = http4xx = http5xx = httpOther = httpThrew = httpAbandoned = 0;
            streak = longestStreak = slowOver10s = ownTotal = ownFail = 0;
            lastOkWall = lastFailWall = slowestMs = 0;
            slowestRoute = "";
            blockedByWait = 0;
            last429Wall = 0;
            rlSamples = rlNoHeader = rlMaxUsed = rlWindowMax = 0;
            rlFirstUsed = rlFirstLeft = rlLastReset = rlLastLeft = -1;
            rlWindowMin = Integer.MAX_VALUE;
            rlFirstWall = 0;
            new File(context.getFilesDir(), FILE).delete();
        }
    }
}
