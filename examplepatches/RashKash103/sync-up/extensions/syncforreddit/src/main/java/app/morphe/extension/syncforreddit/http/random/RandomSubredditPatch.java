package app.morphe.extension.syncforreddit.http.random;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.requests.PatchedditInterceptor;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Answers Sync's request for a random subreddit, which Reddit no longer serves.
 *
 * <p>Every way to a random subreddit (the chip above a feed, the entry under <i>More actions</i>,
 * and a random link) opens one sheet, which asks Reddit for {@code r/random.json}, or
 * {@code r/randnsfw.json} for an NSFW one, and reads the subreddit's name out of
 * {@code data.children[0].data.subreddit}. Reddit answers both with 404 now. So the request is
 * answered here, in that same shape, and everything Sync does next is its own: a subreddit the
 * reader filters out is skipped and another asked for, and the one chosen opens.
 *
 * <p>The name comes from one of two places, chosen in the settings:
 *
 * <ul>
 *   <li><b>RedditRand</b>, the default, a free service that picks from across Reddit. It is a
 *       third party and sees each request. Where it fails, Reddit search is asked instead.
 *   <li><b>Reddit search</b>: subreddits matching a word picked at random, one of them picked at
 *       random. Nothing leaves Reddit, but what comes back leans toward subreddits named for
 *       common words.
 * </ul>
 *
 * <p>Where both fail, the request fails as Reddit's did and Sync says so itself.
 *
 * @noinspection unused
 */
public class RandomSubredditPatch extends PatchedditInterceptor {
    /** The setting choosing where a random subreddit comes from. */
    public static final String SOURCE_KEY = "sync_up_random_source";

    public static final String REDDIT_RAND = "redditrand";

    public static final String REDDIT_SEARCH = "reddit";

    private static final String REDDIT_RAND_API =
            "https://api.redditrand.com/reddit-runner/rand?nsfw=";

    /** How long the third party is given, before Reddit search is asked instead. */
    private static final int TIMEOUT_MS = 6000;

    /** How many words are tried before Reddit search gives up. */
    private static final int TRIES = 4;

    /**
     * Words a subreddit search starts from: everyday subjects, so each finds plenty of
     * subreddits of every size.
     */
    private static final String[] SEEDS = {
            "art", "books", "camping", "cars", "cats", "coffee", "cooking", "crafts", "cycling",
            "design", "diy", "dogs", "drawing", "film", "fishing", "fitness", "food", "games",
            "garden", "guitar", "hiking", "history", "hobby", "home", "language", "local", "maps",
            "math", "movies", "music", "nature", "news", "photo", "pets", "physics", "plants",
            "podcast", "puzzle", "running", "science", "space", "sports", "tech", "travel", "tv",
            "vintage", "weather", "writing",
    };

    private static final Random random = new SecureRandom();

    @Override
    public boolean isPatchIncluded() {
        // Overridden by patch.
        return false;
    }

    @NonNull
    @Override
    protected Response doIntercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        HttpUrl url = request.url();
        Boolean adult = whichRandom(url);
        if (adult == null) {
            return chain.proceed(request);
        }

        String source = SyncUpSettings.word(SOURCE_KEY, REDDIT_RAND);
        String name = null;
        if (REDDIT_RAND.equals(source)) {
            name = fromRedditRand(adult);
        }
        if (name == null) {
            name = fromRedditSearch(chain, request, adult);
        }
        if (name == null) {
            Logger.printInfo(() -> "random: no subreddit from either source");
            return answer(request, 404, "{\"message\":\"Not Found\",\"error\":404}");
        }

        String chosen = name;
        Logger.printInfo(() -> "random: r/" + chosen + (adult ? " (NSFW)" : ""));
        JSONObject listing = new JSONObject();
        try {
            JSONObject post = new JSONObject().put("subreddit", name);
            JSONArray children = new JSONArray()
                    .put(new JSONObject().put("kind", "t3").put("data", post));
            listing.put("kind", "Listing").put("data", new JSONObject().put("children", children));
        } catch (Exception ex) {
            throw new IOException(ex);
        }
        return answer(request, 200, listing.toString());
    }

    /**
     * @return Whether this asks for an NSFW random subreddit, a safe one, or, where null, is
     *         not a request for a random subreddit at all.
     */
    @Nullable
    static Boolean whichRandom(HttpUrl url) {
        String host = url.host();
        if (!host.equals("reddit.com") && !host.endsWith(".reddit.com")) {
            return null;
        }
        String path = url.encodedPath().toLowerCase(Locale.ROOT);
        if (path.equals("/r/random.json") || path.equals("/r/random")
                || path.equals("/r/random/")) {
            return false;
        }
        if (path.equals("/r/randnsfw.json") || path.equals("/r/randnsfw")
                || path.equals("/r/randnsfw/")) {
            return true;
        }
        return null;
    }

    @Nullable
    private static String fromRedditRand(boolean adult) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(REDDIT_RAND_API + (adult ? "1" : "0"))
                    .openConnection();
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setRequestProperty("Accept", "application/json");
            int code = connection.getResponseCode();
            if (code != 200) {
                Logger.printInfo(() -> "random: RedditRand answered " + code);
                return null;
            }
            String body = read(connection.getInputStream());
            return nameFromPath(new JSONObject(body).optString("url", ""));
        } catch (Exception ex) {
            Logger.printInfo(() -> "random: RedditRand failed: " + ex);
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /** @return The name in an address such as {@code /r/name/}, or null where there is none. */
    @Nullable
    static String nameFromPath(String path) {
        if (path == null) {
            return null;
        }
        String[] parts = path.split("/");
        for (int at = 0; at + 1 < parts.length; at++) {
            if (parts[at].equalsIgnoreCase("r") && isName(parts[at + 1])) {
                return parts[at + 1];
            }
        }
        return null;
    }

    /** A subreddit's name: letters, digits, and underscores, as Reddit allows. */
    static boolean isName(String name) {
        return name != null && name.matches("[A-Za-z0-9][A-Za-z0-9_]{1,20}");
    }

    @Nullable
    private static String fromRedditSearch(Chain chain, Request request, boolean adult) {
        for (int tried = 0; tried < TRIES; tried++) {
            String seed = SEEDS[random.nextInt(SEEDS.length)];
            HttpUrl search = request.url().newBuilder()
                    .encodedPath("/subreddits/search.json")
                    .query(null)
                    .addQueryParameter("q", seed)
                    .addQueryParameter("limit", "100")
                    .addQueryParameter("raw_json", "1")
                    .addQueryParameter("include_over_18", adult ? "on" : "off")
                    .build();
            try (Response answer = chain.proceed(request.newBuilder().url(search).get().build())) {
                ResponseBody body = answer.body();
                if (!answer.isSuccessful() || body == null) {
                    int code = answer.code();
                    Logger.printInfo(() -> "random: Reddit search answered " + code);
                    continue;
                }
                String name = pick(new JSONObject(body.string()), adult);
                if (name != null) {
                    return name;
                }
            } catch (Exception ex) {
                Logger.printInfo(() -> "random: Reddit search failed: " + ex);
            }
        }
        return null;
    }

    /**
     * Picks one of the subreddits a search found: public, not quarantined, and NSFW exactly
     * where an NSFW one was asked for.
     */
    @Nullable
    static String pick(JSONObject listing, boolean adult) {
        JSONArray children = listing.optJSONObject("data") == null ? null
                : listing.optJSONObject("data").optJSONArray("children");
        if (children == null) {
            return null;
        }
        List<String> names = new ArrayList<>();
        for (int at = 0; at < children.length(); at++) {
            JSONObject child = children.optJSONObject(at);
            JSONObject data = child == null ? null : child.optJSONObject("data");
            if (data == null) {
                continue;
            }
            String name = data.optString("display_name", "");
            if (!isName(name) || name.startsWith("u_")
                    || data.optBoolean("quarantine", false)
                    || !"public".equals(data.optString("subreddit_type", "public"))
                    || data.optBoolean("over18", false) != adult) {
                continue;
            }
            names.add(name);
        }
        return names.isEmpty() ? null : names.get(random.nextInt(names.size()));
    }

    private static Response answer(Request request, int code, String body) {
        return new Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(code)
                .message(code == 200 ? "OK" : "Not Found")
                .body(ResponseBody.create(body, MediaType.get("application/json")))
                .build();
    }

    private static String read(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
        return out.toString("UTF-8");
    }
}
