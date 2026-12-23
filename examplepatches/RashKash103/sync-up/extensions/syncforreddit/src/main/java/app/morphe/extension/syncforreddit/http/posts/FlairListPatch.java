package app.morphe.extension.syncforreddit.http.posts;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.requests.PatchedditInterceptor;
import app.morphe.extension.syncforreddit.ui.flair.FlairEmoji;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Answers the list of a subreddit's post flairs that the Flairs chip above a feed opens.
 *
 * <p>Sync asks Reddit's old {@code /r/<name>/api/link_flair.json} and reads each flair's
 * {@code text}. Two things went wrong with that:
 *
 * <ul>
 *   <li>A flair made of emoji and words comes back as its codes, {@code :cat3: CATS :cat1:}, and
 *       still escaped, {@code Family &amp; Friends}, which is how the list was drawn. The newer
 *       {@code link_flair_v2} says which picture each code stands for, so it is asked first and
 *       the pictures are noted for {@link FlairEmoji} to draw. The codes stay in the text, since
 *       a tap on a flair searches Reddit by it.</li>
 *   <li>Reddit refuses both lists outright, 403, where readers cannot choose their own post
 *       flair, r/interestingasfuck among them, and Sync said only that the flairs could not be
 *       loaded. The flairs a subreddit uses are on its posts all the same, so where both lists
 *       are refused they are gathered from its hot and new posts.</li>
 * </ul>
 *
 * <p>Whichever way they come, they are answered in the shape Sync reads: an array of objects
 * each with a {@code text}.
 *
 * @noinspection unused
 */
public class FlairListPatch extends PatchedditInterceptor {
    private static final Pattern LIST = Pattern.compile(
            "^/r/([^/]+)/api/link_flair(?:\\.json)?/?$", Pattern.CASE_INSENSITIVE);

    /** How many posts are read for a list Reddit would not give, from each of hot and new. */
    private static final int POSTS = 100;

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
        String host = url.host();
        Matcher list = LIST.matcher(url.encodedPath());
        if (!(host.equals("reddit.com") || host.endsWith(".reddit.com")) || !list.matches()) {
            return chain.proceed(request);
        }
        String subreddit = list.group(1);

        // The newer list first: it names each emoji's picture.
        JSONArray flairs = null;
        String from = null;
        try {
            HttpUrl v2 = url.newBuilder().encodedPath("/r/" + subreddit + "/api/link_flair_v2")
                    .query(null).addQueryParameter("raw_json", "1").build();
            JSONArray answer = array(chain, request.newBuilder().url(v2).get().build());
            if (answer != null) {
                flairs = fromLists(subreddit, answer);
                from = "the flair list";
            }
        } catch (Exception ex) {
            Logger.printInfo(() -> "flairs: could not read the newer list: " + ex);
        }
        if (flairs == null) {
            try {
                JSONArray answer = array(chain, request);
                if (answer != null) {
                    flairs = fromLists(subreddit, answer);
                    from = "the old flair list";
                }
            } catch (Exception ex) {
                Logger.printInfo(() -> "flairs: could not read the old list: " + ex);
            }
        }
        if (flairs == null) {
            flairs = fromPosts(chain, request, subreddit);
            from = "its posts";
        }
        if (flairs == null || flairs.length() == 0) {
            Logger.printInfo(() -> "flairs: none for r/" + subreddit);
            // Reddit refused the lists and the posts carry none: the subreddit does not use post
            // flairs, which is what the sheet says rather than that something failed.
            FlairEmoji.noFlairs(subreddit);
            return answer(request, 403, "{\"message\":\"Forbidden\",\"error\":403}");
        }
        String said = from;
        int count = flairs.length();
        Logger.printInfo(() -> "flairs: " + count + " for r/" + subreddit + ", from " + said);
        return answer(request, 200, flairs.toString());
    }

    /** The answer as an array, or nothing where Reddit refused or answered something else. */
    @Nullable
    private static JSONArray array(Chain chain, Request request) throws Exception {
        try (Response answer = chain.proceed(request)) {
            ResponseBody body = answer.body();
            if (!answer.isSuccessful() || body == null) return null;
            String text = body.string().trim();
            return text.startsWith("[") ? new JSONArray(text) : null;
        }
    }

    /** A list Reddit gave, unescaped, with the pictures of any emoji noted. */
    private static JSONArray fromLists(String subreddit, JSONArray answer) throws Exception {
        JSONArray out = new JSONArray();
        for (int at = 0; at < answer.length(); at++) {
            JSONObject flair = answer.optJSONObject(at);
            if (flair == null) continue;
            noteEmoji(subreddit, flair.optJSONArray("richtext"));
            String text = unescape(flair.optString("text", ""));
            if (text.trim().isEmpty()) continue;
            out.put(new JSONObject().put("text", text));
        }
        return out;
    }

    /** The flairs on a subreddit's hot and new posts, in the order they are first seen. */
    @Nullable
    private static JSONArray fromPosts(Chain chain, Request request, String subreddit) {
        Map<String, Boolean> seen = new LinkedHashMap<>();
        for (String sort : new String[] {"hot", "new"}) {
            try {
                HttpUrl listing = request.url().newBuilder()
                        .encodedPath("/r/" + subreddit + "/" + sort + ".json").query(null)
                        .addQueryParameter("limit", String.valueOf(POSTS))
                        .addQueryParameter("raw_json", "1").build();
                try (Response answer = chain.proceed(request.newBuilder().url(listing).get().build())) {
                    ResponseBody body = answer.body();
                    if (!answer.isSuccessful() || body == null) continue;
                    JSONArray children = new JSONObject(body.string()).getJSONObject("data")
                            .getJSONArray("children");
                    for (int at = 0; at < children.length(); at++) {
                        JSONObject post = children.getJSONObject(at).optJSONObject("data");
                        if (post == null) continue;
                        noteEmoji(subreddit, post.optJSONArray("link_flair_richtext"));
                        String text = unescape(post.optString("link_flair_text", ""));
                        if (!post.isNull("link_flair_text") && !text.trim().isEmpty()) {
                            seen.put(text, Boolean.TRUE);
                        }
                    }
                }
            } catch (Exception ex) {
                Logger.printInfo(() -> "flairs: could not read r/" + subreddit + "'s " + sort
                        + " posts: " + ex);
            }
        }
        if (seen.isEmpty()) return null;
        JSONArray out = new JSONArray();
        try {
            for (String text : seen.keySet()) out.put(new JSONObject().put("text", text));
        } catch (Exception ex) {
            return null;
        }
        return out;
    }

    private static void noteEmoji(String subreddit, @Nullable JSONArray richtext) {
        if (richtext == null) return;
        for (int at = 0; at < richtext.length(); at++) {
            JSONObject part = richtext.optJSONObject(at);
            if (part == null || !"emoji".equalsIgnoreCase(part.optString("e"))) continue;
            String code = part.optString("a");
            String picture = part.optString("u");
            if (!code.isEmpty() && picture.startsWith("http")) {
                FlairEmoji.note(subreddit.toLowerCase(Locale.ROOT), code, picture);
            }
        }
    }

    /**
     * Reddit's escaping taken off, the ampersand last so that what the others put back is not
     * unescaped twice. Sync escapes the text again as it searches by it.
     */
    static String unescape(String text) {
        return text.replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"")
                .replace("&#39;", "'").replace("&#x27;", "'").replace("&amp;", "&");
    }

    private static Response answer(Request request, int code, String body) {
        return new Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(code)
                .message(code == 200 ? "OK" : "Forbidden")
                .body(ResponseBody.create(body, MediaType.get("application/json")))
                .build();
    }
}
