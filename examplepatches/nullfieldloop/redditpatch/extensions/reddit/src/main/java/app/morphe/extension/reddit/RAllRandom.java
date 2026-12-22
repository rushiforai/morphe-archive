/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 *
 * Adapted from rifpatch's RandomSubreddit (https://github.com/nullfieldloop/rifpatch), which uses code from
 * Patcheddit. This app uses code from Patcheddit. To learn more, visit https://reddit.com/r/patcheddit
 */

package app.morphe.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Picks a random public subreddit for r/all. Reddit removed r/random and r/randnsfw in 2024, so r/all looks one up
 * itself, from RedditRand (a third-party index of all subreddits) or from Reddit's own subreddit search.
 */
public final class RAllRandom {
    public static final String SOURCE_REDDIT_RAND = "redditrand";
    public static final String SOURCE_REDDIT_SEARCH = "reddit_search";
    public static final String DEFAULT_SOURCE = SOURCE_REDDIT_RAND;

    static final String OAUTH = "https://oauth.reddit.com";
    static final String REDDIT_RAND_API = "https://api.redditrand.com/reddit-runner/rand?nsfw=";
    private static final Pattern NAME = Pattern.compile("[a-zA-Z0-9_]{2,21}");
    private static final Pattern COMMUNITY = Pattern.compile("/r/([a-zA-Z0-9_]{2,21})/?");
    static final List<String> SEEDS = Arrays.asList("art", "books", "camping", "cooking", "crafts",
        "cycling", "design", "drawing", "games", "garden", "history", "hobby", "local", "music",
        "nature", "pets", "photo", "science", "sports", "travel", "vintage");
    static final int TIMEOUT_MS = 5500;
    static final int REQUEST_TIMEOUT_MS = 2000;
    static final int ATTEMPTS = 4;
    static final int HISTORY_SIZE = 24;
    private static final int MAX_BYTES = 768 * 1024;

    private static final Resolver RESOLVER = new Resolver(new Random(), System::nanoTime);

    private RAllRandom() {}

    /** Fetches a URL and returns its body; throws {@link HttpFailure} for a non-200 answer. */
    @FunctionalInterface
    interface Transport {
        String get(String url, String bearer, String userAgent, int timeoutMs) throws IOException;
    }

    @FunctionalInterface
    interface Clock {
        long nanoTime();
    }

    /**
     * A random subreddit name. Blocks for up to about {@link #TIMEOUT_MS}; call it off the main thread.
     *
     * @param bearer   r/all's access token for oauth.reddit.com.
     * @param excluded subreddits never to pick, such as those in the r/all filter. May be null.
     */
    public static String pick(boolean nsfw, String source, String bearer, String userAgent,
                              Predicate<String> excluded) throws IOException {
        return RESOLVER.pick(nsfw, !SOURCE_REDDIT_SEARCH.equals(source), bearer, userAgent, excluded,
            RAllRandom::fetch);
    }

    static final class Resolver {
        private final Random random;
        private final Clock clock;
        private final ArrayDeque<String> recent = new ArrayDeque<>();

        Resolver(Random random, Clock clock) {
            this.random = random;
            this.clock = clock;
        }

        String pick(boolean adult, boolean redditRand, String bearer, String userAgent, Predicate<String> excluded,
                    Transport transport) throws IOException {
            long deadline = clock.nanoTime() + TimeUnit.MILLISECONDS.toNanos(TIMEOUT_MS);
            Map<String, Candidate> candidates = new LinkedHashMap<>();
            List<String> seeds = new ArrayList<>(SEEDS);
            IOException lastFailure = null;
            for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
                try {
                    if (redditRand) {
                        JSONObject reply = fetchJson(transport, REDDIT_RAND_API + (adult ? "1" : "0"), null, null,
                            deadline);
                        Matcher community = COMMUNITY.matcher(reply.optString("url"));
                        if (!community.matches() || !validName(community.group(1))) continue;
                        String name = community.group(1);
                        if (isExcluded(excluded, name)) continue;
                        JSONObject about = fetchJson(transport, OAUTH + "/r/" + name + "/about?raw_json=1",
                            bearer, userAgent, deadline).optJSONObject("data");
                        Candidate candidate = candidate(about, adult, false);
                        if (candidate == null || !name.equalsIgnoreCase(candidate.name)) continue;
                        candidates.putIfAbsent(name.toLowerCase(Locale.ROOT), candidate);
                    } else {
                        // Reddit search can return empty listings for arbitrary two-letter prefixes.
                        String seed = seeds.remove(random.nextInt(seeds.size()));
                        String url = OAUTH + "/subreddits/search?raw_json=1&limit=50&sort=relevance&include_over_18="
                            + adult + "&q=" + seed;
                        JSONObject listing = fetchJson(transport, url, bearer, userAgent, deadline)
                            .optJSONObject("data");
                        JSONArray children = listing == null ? null : listing.optJSONArray("children");
                        for (int i = 0; children != null && i < children.length(); i++) {
                            JSONObject child = children.optJSONObject(i);
                            if (child == null || !"t5".equals(child.optString("kind"))) continue;
                            Candidate candidate = candidate(child.optJSONObject("data"), adult, true);
                            if (candidate != null && !isExcluded(excluded, candidate.name)) {
                                candidates.putIfAbsent(candidate.name.toLowerCase(Locale.ROOT), candidate);
                            }
                        }
                    }
                    String name = select(candidates, false);
                    if (name != null) return name;
                } catch (JSONException bad) {
                    lastFailure = new IOException("Lookup returned invalid JSON.");
                } catch (IOException failure) {
                    lastFailure = failure;
                    if (failure instanceof HttpFailure && ((HttpFailure) failure).terminal()) break;
                }
                if (clock.nanoTime() >= deadline) break;
            }
            String fallback = select(candidates, true);
            if (fallback != null) return fallback;
            throw new IOException("Couldn't find a random subreddit"
                + (lastFailure == null ? "" : ": " + lastFailure.getMessage()));
        }

        private synchronized String select(Map<String, Candidate> candidates, boolean allowRepeat) {
            List<Candidate> preferred = new ArrayList<>();
            List<Candidate> others = new ArrayList<>();
            for (Map.Entry<String, Candidate> entry : candidates.entrySet()) {
                if (!allowRepeat && recent.contains(entry.getKey())) continue;
                Candidate candidate = entry.getValue();
                (candidate.subscribers < 50_000 ? preferred : others).add(candidate);
            }
            List<Candidate> pool = preferred.isEmpty() ? others : preferred;
            if (pool.isEmpty()) return null;
            String name = pool.get(random.nextInt(pool.size())).name;
            String key = name.toLowerCase(Locale.ROOT);
            recent.remove(key);
            recent.addLast(key);
            if (recent.size() > HISTORY_SIZE) recent.removeFirst();
            return name;
        }

        private JSONObject fetchJson(Transport transport, String url, String bearer, String userAgent, long deadline)
            throws IOException, JSONException {
            long remaining = TimeUnit.NANOSECONDS.toMillis(deadline - clock.nanoTime());
            if (remaining <= 0) throw new IOException("Lookup timed out.");
            return new JSONObject(transport.get(url, bearer, userAgent,
                (int) Math.min(remaining, REQUEST_TIMEOUT_MS)));
        }
    }

    private static boolean isExcluded(Predicate<String> excluded, String name) {
        try {
            return excluded != null && excluded.test(name);
        } catch (RuntimeException e) {
            return false;
        }
    }

    static boolean validName(String name) {
        return NAME.matcher(name).matches() && !name.matches("(?i)random|randnsfw|all|popular|friends|mod");
    }

    static Candidate candidate(JSONObject data, boolean adult, boolean restrictSize) {
        if (data == null || !(data.opt("over18") instanceof Boolean)
            || data.optBoolean("over18") != adult
            || !"public".equals(data.optString("subreddit_type"))) return null;
        String name = data.optString("display_name");
        int size = data.optInt("subscribers", -1);
        if (!validName(name) || restrictSize && (size < 50 || size > 100_000)) return null;
        return new Candidate(name, size);
    }

    static final class Candidate {
        final String name;
        final int subscribers;

        Candidate(String name, int subscribers) {
            this.name = name;
            this.subscribers = subscribers;
        }
    }

    static final class HttpFailure extends IOException {
        final int code;

        HttpFailure(int code) {
            super("Lookup returned HTTP " + code + ".");
            this.code = code;
        }

        boolean terminal() {
            return code == 401 || code == 403 || code == 429;
        }
    }

    private static String fetch(String urlStr, String bearer, String userAgent, int timeoutMs) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        try {
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(timeoutMs / 2 + 1);
            conn.setReadTimeout(timeoutMs / 2 + 1);
            conn.setUseCaches(false);
            conn.setRequestProperty("Accept", "application/json");
            if (bearer != null) conn.setRequestProperty("Authorization", "Bearer " + bearer);
            if (userAgent != null) conn.setRequestProperty("User-Agent", userAgent);
            int code = conn.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) throw new HttpFailure(code);
            try (InputStream input = conn.getInputStream()) {
                return read(input);
            }
        } finally {
            conn.disconnect();
        }
    }

    static String read(InputStream input) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        for (int count; (count = input.read(buffer)) != -1; ) {
            if (count > MAX_BYTES - output.size()) throw new IOException("Lookup response is too large.");
            output.write(buffer, 0, count);
        }
        return output.toString("UTF-8");
    }
}
