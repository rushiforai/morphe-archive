package app.morphe.extension.syncforreddit.http.submit;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.requests.PatchedditInterceptor;
import app.morphe.extension.syncforreddit.api.RedditUploads;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;

/**
 * Makes a post out of a picture put on Reddit, which takes two corrections to the one request.
 *
 * <p>Sync uploads a picture and then submits its address as an ordinary link, which is right for
 * Imgur and wrong here: the uploaded object is private until a submission claims it, so a
 * {@code kind=link} post of it is a link to something only Reddit can fetch. Reddit's own form
 * for this is {@code kind=image}, which tells it to go and fetch the picture out of the bucket
 * and publish it under the post. So the first correction is that one word.
 *
 * <p>The second is that <b>Reddit no longer answers with the post</b>. Sync reads
 * {@code json.data.id} and raises a parse error without it; an image submission answers with a
 * {@code websocket_url} instead, because the picture has to be processed before the post exists.
 * So the socket is waited on — it sends {@code {"type":"success","payload":{"redirect":…}}} with
 * the finished post's address — and the answer is rewritten into the shape Sync reads. Where it
 * says {@code failed}, or says nothing inside half a minute, Sync is handed an error rather than
 * a post that is not there.
 *
 * <p>Only an address in Reddit's own upload bucket is touched, so an ordinary link post, a text
 * post and a picture a reader linked by hand all go past untouched.
 *
 * @noinspection unused
 */
public class SubmitPicturePatch extends PatchedditInterceptor {
    private static final String HOST = "oauth.reddit.com";

    private static final String PATH = "/api/submit";

    private static final MediaType FORM =
            MediaType.get("application/x-www-form-urlencoded; charset=UTF-8");

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    /** Reddit has to fetch and process the picture, which is not instant and is not minutes. */
    private static final long WAIT_SECONDS = 30;

    @Override
    public boolean isPatchIncluded() {
        // Overridden by patch.
        return false;
    }

    @NonNull
    @Override
    protected Response doIntercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        if (!HOST.equals(request.url().host()) || !PATH.equals(request.url().encodedPath())) {
            return chain.proceed(request);
        }

        byte[] sent = Forms.bytesOf(request.body());
        if (sent == null) {
            return chain.proceed(request);
        }
        String form = new String(sent, StandardCharsets.UTF_8);
        String address = Forms.valueOf(form, "url");
        if (address == null || !address.startsWith(RedditUploads.BUCKET)) {
            return chain.proceed(request);
        }

        String asked = "image".equals(Forms.valueOf(form, "kind")) ? form : asAnImage(form);
        Logger.printInfo(() -> "submit: posting a picture Reddit is holding");

        Response response = chain.proceed(request.newBuilder()
                .post(RequestBody.create(asked.getBytes(StandardCharsets.UTF_8), FORM))
                .build());

        ResponseBody body = response.body();
        if (body == null) {
            return response;
        }
        String said = body.string();

        String written = waitedFor(said);
        return response.newBuilder()
                .body(ResponseBody.create(written, written.equals(said)
                        ? body.contentType() : JSON))
                .build();
    }

    /**
     * @return The answer Sync should read, which is the one Reddit gave wherever it already
     *         carries the post, and otherwise what the socket went on to say.
     */
    private static String waitedFor(String said) {
        try {
            JSONObject answered = new JSONObject(said).optJSONObject("json");
            if (answered == null) {
                return said;
            }
            if (answered.optJSONArray("errors") != null
                    && answered.optJSONArray("errors").length() > 0) {
                // Reddit's own refusal, which Sync already knows how to show.
                return said;
            }
            JSONObject data = answered.optJSONObject("data");
            if (data == null || !data.optString("id", "").isEmpty()) {
                return said;
            }
            String socket = data.optString("websocket_url", "");
            if (socket.isEmpty()) {
                Logger.printInfo(() -> "submit: no post and nothing to wait on: " + said);
                return said;
            }

            String id = listen(socket);
            if (id == null) {
                return refusal("The picture was uploaded but Reddit did not finish the post");
            }
            Logger.printInfo(() -> "submit: Reddit finished the post as " + id);
            return "{\"json\":{\"errors\":[],\"data\":{\"id\":\"" + id + "\"}}}";
        } catch (Throwable ex) {
            Logger.printInfo(() -> "submit: could not read what Reddit answered: " + ex);
            return said;
        }
    }

    /**
     * Waits on the socket Reddit named for the finished post.
     *
     * @return The post's id, or null where it failed or said nothing in time.
     */
    @Nullable
    private static String listen(String socket) {
        // Named by Reddit, and checked anyway: this carries nothing of the reader's, but a
        // request to wherever an answer asked for is not a habit worth having.
        okhttp3.HttpUrl where = okhttp3.HttpUrl.parse(
                socket.replaceFirst("^wss://", "https://").replaceFirst("^ws://", "http://"));
        if (where == null || !(where.host().endsWith(".redditmedia.com")
                || where.host().endsWith(".reddit.com"))) {
            Logger.printInfo(() -> "submit: refusing to wait on " + socket);
            return null;
        }

        CountDownLatch settled = new CountDownLatch(1);
        AtomicReference<String> got = new AtomicReference<>();
        OkHttpClient client = new OkHttpClient.Builder()
                .readTimeout(WAIT_SECONDS + 5, TimeUnit.SECONDS)
                .build();

        WebSocket listening = client.newWebSocket(
                new Request.Builder().url(socket).build(),
                // Only the text form is overridden. The binary one is declared in terms of a
                // class okio is in the app under another name for, and naming it is a crash.
                new WebSocketListener() {
                    @Override
                    public void onMessage(@NonNull WebSocket from, @NonNull String text) {
                        try {
                            JSONObject what = new JSONObject(text);
                            String kind = what.optString("type", "");
                            if ("success".equals(kind)) {
                                JSONObject payload = what.optJSONObject("payload");
                                got.set(payload == null ? null
                                        : postIn(payload.optString("redirect", "")));
                            } else if (!"failed".equals(kind)) {
                                // Something in between, which is not an answer either way.
                                return;
                            }
                        } catch (Throwable ex) {
                            Logger.printInfo(() -> "submit: the socket said " + text);
                        }
                        settled.countDown();
                    }

                    @Override
                    public void onFailure(@NonNull WebSocket from, @NonNull Throwable why,
                                          @Nullable Response response) {
                        // Cancelling a socket that has already said what it came to say raises
                        // this, so it is only worth reporting where nothing was settled.
                        if (settled.getCount() > 0) {
                            Logger.printInfo(() -> "submit: the socket failed: " + why);
                        }
                        settled.countDown();
                    }

                    @Override
                    public void onClosed(@NonNull WebSocket from, int code, @NonNull String why) {
                        settled.countDown();
                    }
                });

        try {
            if (!settled.await(WAIT_SECONDS, TimeUnit.SECONDS)) {
                Logger.printInfo(() -> "submit: Reddit did not finish the post in time");
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } finally {
            listening.cancel();
        }
        return got.get();
    }

    /** @return The post's id out of the address Reddit redirected to. */
    @Nullable
    private static String postIn(String redirect) {
        int at = redirect.indexOf("/comments/");
        if (at < 0) {
            return null;
        }
        String rest = redirect.substring(at + "/comments/".length());
        int ends = rest.indexOf('/');
        String id = ends < 0 ? rest : rest.substring(0, ends);
        return id.isEmpty() ? null : id;
    }

    /** @return Reddit's own shape for a refusal, which is what Sync shows the reader. */
    private static String refusal(String why) {
        return "{\"json\":{\"errors\":[[\"IMAGE_ERROR\",\"" + why + "\",null]],\"data\":{}}}";
    }

    /** @return The same form with the post declared a picture rather than a link. */
    private static String asAnImage(String form) {
        StringBuilder built = new StringBuilder();
        boolean said = false;
        for (String pair : form.split("&")) {
            if (built.length() > 0) {
                built.append('&');
            }
            if (pair.equals("kind") || pair.startsWith("kind=")) {
                built.append("kind=image");
                said = true;
            } else {
                built.append(pair);
            }
        }
        if (!said) {
            built.append(built.length() > 0 ? "&" : "").append("kind=image");
        }
        return built.toString();
    }

}
