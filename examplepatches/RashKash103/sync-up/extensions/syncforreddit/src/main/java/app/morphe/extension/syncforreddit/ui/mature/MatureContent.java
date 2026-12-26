package app.morphe.extension.syncforreddit.ui.mature;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.api.RedditCredentials;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Turns on mature content for the signed-in account.
 *
 * <p>Reddit hides NSFW posts from apps like Sync unless the account moderates a community. So
 * this turns on the account's own mature content settings, and, where the account moderates
 * nothing yet, makes it a private community named after it, which only it can see. Every step
 * uses permissions Sync already asks for when signing in: {@code account} for the settings and
 * {@code modconfig} for the community. Running it again is harmless: an account that already
 * moderates something is never given a second community.
 */
public final class MatureContent {
    private MatureContent() {}

    /** Hears each step as it starts, and how it ended. Called on the drawing thread. */
    public interface Listener {
        void step(String doing);

        void done(String said);

        void failed(String why);
    }

    private static final String API = "https://oauth.reddit.com";

    /**
     * Written between "r/" and a community's name, so the two are never broken across lines:
     * Android allows a break after a slash.
     */
    private static final String JOINED = "\u2060";
    private static final int TIMEOUT_MS = 15000;
    private static final int MOST_TRIES = 5;

    private static final ExecutorService WORKING = Executors.newSingleThreadExecutor(job -> {
        Thread thread = new Thread(job, "sync-up-mature-content");
        thread.setDaemon(true);
        return thread;
    });
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** The account signed in, or null where nobody is. */
    @Nullable
    public static String account() {
        try {
            String name = com.laurencedawson.reddit_sync.singleton.a.d().h();
            if (name == null || name.isEmpty() || name.equalsIgnoreCase("Logged out")) {
                return null;
            }
            return name;
        } catch (Throwable ex) {
            return null;
        }
    }

    /** Hears whether mature content is already on. Called on the drawing thread. */
    public interface Checked {
        void known(boolean on);
    }

    /** The account the last answer was about, and the answer. */
    @Nullable
    private static volatile String knownFor;
    private static volatile boolean knownOn;

    /**
     * @return Whether mature content is already on for the account signed in, as last asked;
     * or null where nobody has asked about this account yet in this run.
     */
    @Nullable
    public static Boolean known() {
        String account = account();
        return account != null && account.equalsIgnoreCase(knownFor) ? knownOn : null;
    }

    private static void remember(@Nullable String account, boolean on) {
        knownOn = on;
        knownFor = account;
    }

    /**
     * Asks Reddit whether there is anything left to do: on means the account moderates a
     * community and has mature content turned on in its settings. Says nothing where nobody is
     * signed in or Reddit could not be asked, since the button still works either way.
     */
    public static void check(Checked done) {
        String account = account();
        if (account == null) {
            return;
        }
        WORKING.execute(() -> {
            try {
                if (RedditCredentials.asTheReader() == null) {
                    return;
                }
                boolean moderates = json(call("GET", "/api/v1/me", null, null))
                        .optBoolean("is_mod", false);
                boolean shown = moderates && json(call("GET", "/api/v1/me/prefs", null, null))
                        .optBoolean("over_18", false);
                remember(account, shown);
                Logger.printInfo(() -> "mature content: already on: " + shown);
                MAIN.post(() -> done.known(shown));
            } catch (Throwable ex) {
                Logger.printInfo(() -> "mature content: could not check: " + ex);
            }
        });
    }

    public static void turnOn(Listener listener) {
        WORKING.execute(() -> {
            try {
                run(listener);
            } catch (Refused refused) {
                Logger.printInfo(() -> "mature content: " + refused.getMessage());
                MAIN.post(() -> listener.failed(refused.getMessage()));
            } catch (IOException ex) {
                Logger.printInfo(() -> "mature content: could not reach Reddit: " + ex);
                MAIN.post(() -> listener.failed(
                        "Couldn't reach Reddit. Check your connection and try again."));
            } catch (Throwable ex) {
                Logger.printInfo(() -> "mature content: failed: " + ex);
                MAIN.post(() -> listener.failed("Something went wrong. Please try again."));
            }
        });
    }

    private static void say(Listener listener, String doing) {
        MAIN.post(() -> listener.step(doing));
    }

    private static void run(Listener listener) throws IOException {
        if (RedditCredentials.asTheReader() == null) {
            throw new Refused("Sync isn't signed in to Reddit yet. Open your feed once, "
                    + "then try again.");
        }

        say(listener, "Checking your account…");
        JSONObject me = json(call("GET", "/api/v1/me", null, null));
        String name = me.optString("name", "");
        boolean moderates = me.optBoolean("is_mod", false);

        say(listener, "Turning on mature content…");
        call("PATCH", "/api/v1/me/prefs",
                "{\"over_18\":true,\"search_include_over_18\":true}", "application/json");

        if (moderates) {
            remember(account(), true);
            MAIN.post(() -> listener.done("Mature content is on. Your account already "
                    + "moderates a community, so nothing else was needed."));
            return;
        }

        say(listener, "Creating your private community…");
        String made = create(name);

        say(listener, "Checking…");
        JSONObject about = json(call("GET", "/r/" + made + "/about", null, null))
                .optJSONObject("data");
        if (about == null || !about.optBoolean("user_is_moderator", false)) {
            throw new Refused("Reddit made the community but doesn't list you as its "
                    + "moderator yet. Try again in a minute.");
        }
        remember(account(), true);
        MAIN.post(() -> listener.done("Mature content is on. Your private community is r/" + JOINED
                + made + "."));
    }

    /** Makes the community, trying the next name along where one is taken. */
    private static String create(String account) throws IOException {
        String base = clean(account);
        if (base.length() < 3) {
            base = "u_" + base;
        }
        for (int i = 0; i < MOST_TRIES; i++) {
            String suffix = i == 0 ? "" : "_" + i;
            String name = base.substring(0, Math.min(base.length(), 21 - suffix.length()))
                    + suffix;
            String form = "api_type=json&type=private&link_type=any&wikimode=disabled"
                    + "&allow_top=false&show_media=true&lang=en"
                    + "&name=" + encode(name) + "&title=" + encode(name)
                    + "&public_description=" + encode("A private community for one.");
            JSONObject answer = json(call("POST", "/api/site_admin", form,
                    "application/x-www-form-urlencoded")).optJSONObject("json");
            JSONArray errors = answer == null ? null : answer.optJSONArray("errors");
            if (errors == null) {
                errors = new JSONArray();
            }
            if (errors.length() == 0) {
                return name;
            }
            JSONArray first = errors.optJSONArray(0);
            String code = first == null ? "" : first.optString(0, "");
            String words = first == null ? "" : first.optString(1, "");
            switch (code) {
                case "SUBREDDIT_EXISTS":
                case "BAD_SR_NAME":
                    continue;
                case "RATELIMIT":
                    throw new Refused(waitFor(words));
                default:
                    throw new Refused("Reddit wouldn't create the community: "
                            + (words.isEmpty() ? code : words)
                            + ". This usually means the account needs to be older or have "
                            + "more karma.");
            }
        }
        throw new Refused("Every name Sync Up tried is taken. Create a community on reddit.com "
                + "instead, then come back.");
    }

    private static String waitFor(String words) {
        Matcher minutes = Pattern.compile("(\\d+)\\s*minute").matcher(words);
        if (minutes.find()) {
            return "Reddit asks you to wait " + minutes.group(1) + " minutes before trying again.";
        }
        Matcher seconds = Pattern.compile("(\\d+)\\s*second").matcher(words);
        if (seconds.find()) {
            return "Reddit asks you to wait a moment before trying again.";
        }
        return "Reddit asks you to wait a while before trying again.";
    }

    /** A community's name allows letters, digits, and underscores, up to 21 characters. */
    public static String clean(String name) {
        String cleaned = name.replaceAll("[^A-Za-z0-9_]", "_");
        return cleaned.length() > 21 ? cleaned.substring(0, 21) : cleaned;
    }

    private static String encode(String value) throws IOException {
        return URLEncoder.encode(value, "UTF-8");
    }

    private static JSONObject json(String body) throws IOException {
        try {
            return new JSONObject(body);
        } catch (Exception ex) {
            throw new IOException("Reddit's answer could not be read");
        }
    }

    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_MS, TimeUnit.MILLISECONDS)
            .readTimeout(TIMEOUT_MS, TimeUnit.MILLISECONDS)
            .build();

    /**
     * One request as the reader, on a client of its own. okhttp rather than HttpURLConnection,
     * which refuses PATCH, the method Reddit's settings are changed with.
     */
    private static String call(String method, String path, @Nullable String body,
                               @Nullable String type) throws IOException {
        Request.Builder building = new Request.Builder()
                .url(API + path)
                .header("Authorization", RedditCredentials.asTheReader());
        String agent = RedditCredentials.userAgent();
        if (agent != null) {
            building.header("User-Agent", agent);
        }
        building.method(method, body == null ? null : RequestBody.create(
                body.getBytes(StandardCharsets.UTF_8), MediaType.get(type)));
        try (Response response = CLIENT.newCall(building.build()).execute()) {
            int code = response.code();
            ResponseBody content = response.body();
            String answer = content == null ? "" : content.string();
            if (code == 401) {
                throw new Refused("Your sign-in needs refreshing. Open your feed, then try "
                        + "again.");
            }
            if (code == 403) {
                throw new Refused(answer.toLowerCase(Locale.ROOT).contains("suspend")
                        ? "Reddit says this account is suspended."
                        : "Reddit refused. Sign out and in again, then try again.");
            }
            if (code == 429) {
                throw new Refused("Reddit asks you to wait a while before trying again.");
            }
            if (code >= 400) {
                throw new IOException("Reddit answered " + code);
            }
            return answer;
        }
    }

    /** Reddit said no, in words a reader can act on. */
    public static final class Refused extends IOException {
        Refused(String message) {
            super(message);
        }
    }
}
