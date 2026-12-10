package app.morphe.extension.syncforreddit.ui.sort;

import androidx.annotation.Nullable;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.api.RedditCredentials;

/**
 * Sorts a subreddit's comments the way the subreddit asks for.
 *
 * <p>A subreddit can name the sort it wants its comments read in, and Reddit keeps that on the
 * subreddit rather than on each post. With the reader's own sort set to <i>Suggested</i>, Sync
 * asks for no sort at all, which leaves Reddit to apply the <em>post's</em> own suggestion and
 * nothing else — so a subreddit's is never honoured.
 *
 * <p>It is worth honouring: of ten of the larger subreddits read on a device, four named one —
 * r/AmItheAsshole asks for <code>top</code>, and r/explainlikeimfive, r/movies and r/science each
 * ask for <code>confidence</code>.
 *
 * <p>What a subreddit asks for is noticed as its description goes past, which is what happens
 * when its feed is opened, and asked for directly where it has not. Where it is not known the
 * sort is left exactly as it was, so the worst case is the behaviour there was before.
 *
 * @noinspection unused
 */
public final class SubredditSorts {
    /** The reader's own setting for "let the subreddit or post decide". */
    private static final String SUGGESTED = "suggested";

    private static final int REMEMBERED = 64;

    /** What each subreddit asks for, by name, with "" for one that asks for nothing. */
    private static final Map<String, String> asked = Collections.synchronizedMap(
            new LinkedHashMap<String, String>(REMEMBERED, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                    return size() > REMEMBERED;
                }
            });

    /** Subreddits already being asked about, so a feed drawing repeatedly asks once. */
    private static final Set<String> asking =
            Collections.synchronizedSet(new java.util.HashSet<String>());

    private static final Executor ASKING = Executors.newSingleThreadExecutor();

    private SubredditSorts() {}

    /** Called with a subreddit's description, whoever asked for it. */
    public static void notice(@Nullable String subreddit, @Nullable JSONObject about) {
        String named = normalise(subreddit);
        if (named == null || about == null) {
            return;
        }
        String wants = about.optString("suggested_comment_sort", "");
        if (wants == null || "null".equals(wants)) {
            wants = "";
        }
        asked.put(named, wants);
        if (!wants.isEmpty()) {
            final String said = wants;
            Logger.printDebug(() -> "sort: r/" + named + " asks for " + said);
        }
    }

    /**
     * Called where the address for a thread is being built.
     *
     * @param sort      The reader's own sort, which is only ours to change where it defers.
     * @param subreddit The subreddit the thread is in.
     * @return The sort to ask Reddit for.
     */
    public static String sortFor(@Nullable String sort, @Nullable String subreddit) {
        try {
            if (sort == null || !SUGGESTED.equalsIgnoreCase(sort.trim())) {
                return sort;
            }
            String named = normalise(subreddit);
            if (named == null) {
                return sort;
            }
            final String wants = asked.get(named);
            if (wants == null) {
                // Not seen yet. Ask in the background so the next thread in this subreddit is
                // sorted the way it wants, and leave this one as it was.
                askAbout(named);
                return sort;
            }
            if (wants.isEmpty()) {
                return sort;
            }
            Logger.printDebug(() -> "sort: reading r/" + named + " by " + wants);
            return wants;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "sort: could not read what r/" + subreddit + " wants: " + ex);
            return sort;
        }
    }

    private static void askAbout(String subreddit) {
        String credentials = RedditCredentials.authorization();
        if (credentials == null || !asking.add(subreddit)) {
            return;
        }
        ASKING.execute(() -> {
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(
                        "https://oauth.reddit.com/r/" + subreddit + "/about.json").openConnection();
                connection.setRequestProperty("Authorization", credentials);
                String agent = RedditCredentials.userAgent();
                if (agent != null) {
                    connection.setRequestProperty("User-Agent", agent);
                }
                connection.setConnectTimeout(8000);
                connection.setReadTimeout(8000);
                if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    notice(subreddit, new JSONObject(read(connection.getInputStream()))
                            .optJSONObject("data"));
                }
            } catch (Throwable ex) {
                Logger.printInfo(() -> "sort: could not ask about r/" + subreddit + ": " + ex);
            } finally {
                asking.remove(subreddit);
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    private static String read(InputStream from) throws java.io.IOException {
        ByteArrayOutputStream held = new ByteArrayOutputStream();
        byte[] block = new byte[8192];
        int read;
        while ((read = from.read(block)) > 0) {
            held.write(block, 0, read);
        }
        return held.toString("UTF-8");
    }

    @Nullable
    private static String normalise(@Nullable String subreddit) {
        if (subreddit == null) {
            return null;
        }
        String named = subreddit.trim();
        if (named.toLowerCase(Locale.ROOT).startsWith("r/")) {
            named = named.substring(2);
        }
        // A feed of several subreddits, or a front page, has no suggestion of its own.
        return named.isEmpty() || named.contains("+") || named.contains("/") ? null : named;
    }
}
