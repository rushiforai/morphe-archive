package app.morphe.extension.syncforreddit.ui.haptics;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import app.morphe.extension.shared.requests.PatchedditInterceptor;
import app.morphe.extension.syncforreddit.http.submit.Forms;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Taps for what the reader does to Reddit, read off the requests Sync makes for them.
 *
 * <p>A vote, a save, and joining a subreddit each go out as one request the moment the button is
 * pressed, from a dozen buttons across six shapes of row, the post screen, and the menus. Reading
 * the request covers every one of those at once, where hooking the buttons would mean a hook per
 * class. The tap is felt as the request leaves, which is the moment of the press.
 *
 * <p>Sending something is the other way round: what matters is whether it worked, so the tap
 * waits for Reddit's answer, and a refusal is felt as one.
 *
 * @noinspection unused
 */
public class HapticsInterceptor extends PatchedditInterceptor {
    /** Reddit's way of saying a write failed: a non-empty list of errors. */
    private static final Pattern REFUSED = Pattern.compile("\"errors\"\\s*:\\s*\\[\\s*\\[");

    @Override
    public boolean isPatchIncluded() {
        return Haptics.isPatchIncluded();
    }

    @NonNull
    @Override
    protected Response doIntercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        if (!Haptics.on() || !"POST".equals(request.method())
                || !request.url().host().endsWith("reddit.com")) {
            return chain.proceed(request);
        }
        String path = request.url().encodedPath();

        Integer pressed = pressed(path, request);
        if (pressed != null) {
            if (!(Haptics.VOTES.equals(triggerFor(path)) && Haptics.feltAhead())) {
                Haptics.felt(pressed, triggerFor(path));
            }
            return chain.proceed(request);
        }

        if (!sends(path) || !Haptics.allows(Haptics.SENDING)) {
            return chain.proceed(request);
        }
        Response response;
        try {
            response = chain.proceed(request);
        } catch (IOException ex) {
            Haptics.felt(Haptics.REJECT, Haptics.SENDING);
            throw ex;
        }
        if (!response.isSuccessful() || response.body() == null) {
            Haptics.felt(Haptics.REJECT, Haptics.SENDING);
            return response;
        }
        // Read whole and handed back, as every interceptor here does: nothing else of okhttp's is
        // reached for, since what Sync keeps of it is only what Sync itself calls.
        MediaType type = response.body().contentType();
        String answer = response.body().string();
        response.close();
        Haptics.felt(REFUSED.matcher(answer).find() ? Haptics.REJECT : Haptics.SENT,
                Haptics.SENDING);
        return response.newBuilder()
                .request(request)
                .body(ResponseBody.create(answer, type))
                .build();
    }

    /** @return The tap for a button pressed, or null where the request is not one. */
    @Nullable
    static Integer pressed(String path, Request request) {
        if (path.endsWith("/api/vote")) {
            String direction = field(request, "dir");
            if (direction == null) return null;
            if ("0".equals(direction)) return Haptics.TOGGLE_OFF;
            return "-1".equals(direction) ? Haptics.FALL : Haptics.RISE;
        }
        if (path.endsWith("/api/save")) return Haptics.TOGGLE_ON;
        if (path.endsWith("/api/unsave")) return Haptics.TOGGLE_OFF;
        if (path.endsWith("/api/subscribe")) {
            String action = field(request, "action");
            if (action == null) return null;
            return "unsub".equals(action) ? Haptics.TOGGLE_OFF : Haptics.TOGGLE_ON;
        }
        return null;
    }

    /** Which switch a button's request is felt under. */
    static String triggerFor(String path) {
        if (path.endsWith("/api/vote")) return Haptics.VOTES;
        if (path.endsWith("/api/subscribe")) return Haptics.JOINS;
        return Haptics.SAVES;
    }

    /** Whether the request sends something the reader wrote: a comment, an edit, a post, a message. */
    static boolean sends(String path) {
        return path.endsWith("/api/comment") || path.endsWith("/api/editusertext")
                || path.endsWith("/api/submit") || path.endsWith("/api/compose");
    }

    @Nullable
    private static String field(Request request, String name) {
        String query = request.url().queryParameter(name);
        if (query != null) return query;
        byte[] sent = Forms.bytesOf(request.body());
        return sent == null ? null : Forms.valueOf(new String(sent, StandardCharsets.UTF_8), name);
    }
}
