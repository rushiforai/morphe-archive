package app.variablenine.archive.net;

import org.json.JSONArray;

import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import app.variablenine.archive.core.Log;
import app.variablenine.archive.gql.Posts;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Keeps a post from the archive from spoiling the app's own bookkeeping.
 *
 * <p>After the app has shown a page of posts it asks Reddit for all of them once more,
 * 35 at a time, to learn what it needs for voting, saving and the menu of each. If
 * Reddit's answer has a gap for one of the posts, or says that one may not be shown
 * to this person, the app throws away the whole answer, the other 34 posts included.
 * Reddit's own list never holds such a post. A list with posts from the archive can.
 * So where one of those answers concerns a post that was put into a list here, the
 * gaps are taken out of it before the app sees it.</p>
 */
final class Hydration {

    /** The operation the app asks with. */
    static final String OPERATION = "PostsByIds";

    private static final int MOST = 2_000;

    /** Ids, without t3_, of the posts that were put into a list. The oldest are forgotten first. */
    private static final Set<String> OURS = Collections.newSetFromMap(
            new LinkedHashMap<String, Boolean>(256, 0.75f, false) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
                    return size() > MOST;
                }
            });
    private static volatile boolean any;

    private Hydration() {
    }

    /** For tests: forgets every post. */
    static void reset() {
        synchronized (OURS) {
            OURS.clear();
        }
        any = false;
    }

    static void remember(Collection<String> ids) {
        if (ids.isEmpty()) return;
        synchronized (OURS) {
            OURS.addAll(ids);
        }
        any = true;
    }

    /** Whether any post was put into a list since the app started. Until then nothing is looked at. */
    static boolean any() {
        return any;
    }

    static Response guard(Interceptor.Chain chain, Request request) throws IOException {
        boolean concerned;
        try {
            concerned = concerns(request);
        } catch (Throwable t) {
            concerned = false;
        }
        Response response = chain.proceed(request);
        if (!concerned || !response.isSuccessful()) return response;
        String kind = response.header("Content-Type");
        if (kind != null && kind.trim().toLowerCase(java.util.Locale.ROOT).startsWith("multipart/")) return response;

        String text;
        MediaType type;
        try {
            ResponseBody body = response.body();
            type = body.contentType();
            text = body.string();
        } catch (IOException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new IOException("unreadable response");
        } finally {
            try {
                response.close();
            } catch (Throwable ignored) {
                // Nothing depends on it.
            }
        }

        String out = text;
        try {
            String mended = Posts.withoutGaps(text);
            if (mended != null) out = mended;
        } catch (Throwable t) {
            Log.w("answer about posts left as it is", t);
        }
        try {
            return Responses.replace(response, out, type);
        } catch (Throwable t) {
            Log.w("answer not built", t);
            throw new IOException("Profile archive: answer not built");
        }
    }

    /** Whether the request asks about several posts at once and one of them is ours. */
    private static boolean concerns(Request request) throws Exception {
        GqlRequest gql = GqlRequest.parse(request, OPERATION);
        if (gql == null) return false;
        JSONArray ids = gql.variables.optJSONArray("ids");
        // One post alone is the page of that post. There the app's own handling of a gap is right.
        if (ids == null || ids.length() < 2) return false;
        synchronized (OURS) {
            for (int i = 0; i < ids.length(); i++) {
                Object id = ids.opt(i);
                if (id instanceof String && ((String) id).startsWith("t3_")
                        && OURS.contains(((String) id).substring(3))) {
                    return true;
                }
            }
        }
        return false;
    }
}
