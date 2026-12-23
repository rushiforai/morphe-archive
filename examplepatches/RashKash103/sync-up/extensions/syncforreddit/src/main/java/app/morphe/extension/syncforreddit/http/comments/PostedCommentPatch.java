package app.morphe.extension.syncforreddit.http.comments;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.requests.PatchedditInterceptor;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Puts Reddit's answer to a comment or an edit back in the shape Sync reads.
 *
 * <p>Sync decides a comment was posted by finding the literal text {@code "errors": []}, space
 * and all, in Reddit's answer, and only then stores the comment and draws it. Reddit now answers
 * some of these from a newer service that writes compact JSON with no {@code errors} at all:
 * {@code {"json":{"data":{"things":[...]}}}}, with {@code "likes": null} and whole-second
 * timestamps. Sync takes that for a failure, so the comment is posted and never shown until the
 * thread is refreshed (issue #83), and its error notice is a notification a reader may never see.
 * Measured on the same thread: the two shapes arrived unpredictably, and every answer in the
 * compact one was dropped, on a build carrying no patches as much as on this one.
 *
 * <p>An answer that already says {@code "errors": []} is passed through untouched, and so is one
 * that names an error, which Sync reads whatever its spacing.
 *
 * @noinspection unused
 */
public class PostedCommentPatch extends PatchedditInterceptor {
    private static final String SYNC_READS = "\"errors\": []";

    @Override
    public boolean isPatchIncluded() {
        // Overridden by patch.
        return false;
    }

    @NonNull
    @Override
    protected Response doIntercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        String path = request.url().encodedPath();
        boolean comment = path.endsWith("/api/comment");
        if (!"POST".equals(request.method()) || !request.url().host().endsWith("reddit.com")
                || !(comment || path.endsWith("/api/editusertext"))) {
            return chain.proceed(request);
        }
        Response response = chain.proceed(request);
        if (!response.isSuccessful() || response.body() == null) {
            return response;
        }
        MediaType type = response.body().contentType();
        String answer = response.body().string();
        response.close();
        String reshaped = reshaped(answer, comment);
        if (reshaped != null) {
            Logger.printInfo(() -> "posted comment: put Reddit's compact answer in Sync's shape");
        }
        return response.newBuilder()
                .request(request)
                .body(ResponseBody.create(reshaped != null ? reshaped : answer, type))
                .build();
    }

    /**
     * @param comment Whether it is a new comment, which Reddit counts as upvoted by its author.
     * @return The answer in the shape Sync reads, or null where it needs nothing.
     */
    @Nullable
    static String reshaped(String answer, boolean comment) {
        if (answer.contains(SYNC_READS)) return null;
        try {
            JSONObject json = new JSONObject(answer).optJSONObject("json");
            if (json == null) return null;
            JSONArray errors = json.optJSONArray("errors");
            if (errors != null && errors.length() > 0) return null;
            JSONObject data = json.optJSONObject("data");
            JSONArray things = data == null ? null : data.optJSONArray("things");
            if (things == null || things.length() == 0) return null;
            JSONObject thing = things.optJSONObject(0);
            JSONObject fields = thing == null ? null : thing.optJSONObject("data");
            if (comment && fields != null && fields.isNull("likes")) {
                // A new comment carries its author's upvote, which the older answer said and
                // this one leaves blank; without it the arrow is drawn unvoted beside a score of 1.
                fields.put("likes", true);
            }
            // Written by hand around the data rather than built, so the words Sync looks for are
            // exactly the ones it looks for.
            return "{\"json\": {" + SYNC_READS + ", \"data\": " + data + "}}";
        } catch (Throwable ex) {
            Logger.printInfo(() -> "posted comment: could not read Reddit's answer: " + ex);
            return null;
        }
    }
}
