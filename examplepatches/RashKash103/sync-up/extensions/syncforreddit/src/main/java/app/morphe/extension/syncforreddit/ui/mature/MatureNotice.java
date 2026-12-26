package app.morphe.extension.syncforreddit.ui.mature;

import androidx.annotation.NonNull;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.requests.PatchedditInterceptor;
import okhttp3.HttpUrl;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Notices a subreddit Reddit is hiding from Sync, and offers to turn mature content on.
 *
 * <p>Reddit does not refuse an NSFW subreddit to an app like Sync where the account moderates
 * nothing: it answers with a listing of one post, always the same one, {@code t3_14m5j89} by
 * {@code u/redditmaturecontent}, titled "Go to Reddit to view mature content", pointing at
 * Reddit's own site and app. So the subreddit seems to load and holds that one post. That post's
 * words are rewritten to say what is going on in Sync's terms, and the reader is asked once.
 *
 * <p>Only the start of a subreddit's listing is looked at: where Reddit is hiding it, the
 * stand-in is the only post, and its subreddit is among its first few fields.
 *
 * @noinspection unused
 */
public class MatureNotice extends PatchedditInterceptor {
    private static final String STAND_IN = "u_redditmaturecontent";
    private static final int LOOKED_AT = 2048;

    @Override
    public boolean isPatchIncluded() {
        // Overridden by patch.
        return false;
    }

    @NonNull
    @Override
    protected Response doIntercept(@NonNull Chain chain) throws IOException {
        okhttp3.Request request = chain.request();
        String subreddit = feedOf(request.url());
        Response response = chain.proceed(request);
        if (subreddit == null || !response.isSuccessful()) {
            return response;
        }
        try {
            if (!response.peekBody(LOOKED_AT).string().contains(STAND_IN)) {
                return response;
            }
            ResponseBody body = response.body();
            if (body == null) {
                return response;
            }
            String text = body.string();
            String rewritten = reworded(text);
            Logger.printInfo(() -> "mature content: Reddit is hiding r/" + subreddit);
            MatureContentDialog.offerFor(subreddit);
            return response.newBuilder()
                    .body(ResponseBody.create(rewritten, body.contentType()))
                    .build();
        } catch (Exception ex) {
            Logger.printInfo(() -> "mature content: could not read r/" + subreddit + ": " + ex);
            return response;
        }
    }

    /** The subreddit a request asks for the posts of, or null where it asks something else. */
    private static String feedOf(HttpUrl url) {
        if (!url.host().endsWith("reddit.com")) {
            return null;
        }
        List<String> parts = url.pathSegments();
        if (parts.size() < 2 || !"r".equals(parts.get(0))) {
            return null;
        }
        // A listing is the subreddit itself or one of its sorts; anything deeper is a thread,
        // the about page, a wiki, and the rest.
        if (parts.size() > 3) {
            return null;
        }
        String name = parts.get(1).replace(".json", "");
        if (parts.size() == 3) {
            String sort = parts.get(2).replace(".json", "");
            if (!sort.matches("hot|new|top|rising|controversial|best|gilded")) {
                return null;
            }
        }
        return name.isEmpty() || name.startsWith("u_") ? null : name;
    }

    /** The stand-in post, said in Sync's terms rather than as an advert for Reddit's app. */
    private static String reworded(String text) {
        try {
            JSONObject listing = new JSONObject(text);
            JSONObject data = listing.optJSONObject("data");
            JSONArray children = data == null ? null : data.optJSONArray("children");
            if (children == null) {
                return text;
            }
            for (int i = 0; i < children.length(); i++) {
                JSONObject post = children.optJSONObject(i);
                JSONObject fields = post == null ? null : post.optJSONObject("data");
                if (fields == null || !STAND_IN.equals(fields.optString("subreddit"))) {
                    continue;
                }
                fields.put("title", "Reddit is hiding this community's mature posts from Sync");
                fields.put("selftext", "Reddit only shows mature (18+) posts in apps like Sync "
                        + "to accounts that moderate a community. Sync Up can turn this on: "
                        + "Settings, Filters, Show mature content.");
                fields.remove("selftext_html");
            }
            return listing.toString();
        } catch (Exception ex) {
            return text;
        }
    }
}
