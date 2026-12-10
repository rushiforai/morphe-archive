package app.morphe.extension.syncforreddit.http.submit;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONObject;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.requests.PatchedditInterceptor;
import app.morphe.extension.syncforreddit.api.RedditCredentials;
import app.morphe.extension.syncforreddit.api.RedditUploads;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Puts a picture Reddit is holding into a comment or into the body of a post.
 *
 * <p>Reddit will host a picture but it does not <em>publish</em> one: the address an upload lands
 * at is private, and the {@code i.redd.it} address a finished post carries answers 404 until
 * something claims the picture. So a picture cannot be written into markdown as a link at all,
 * however the link is spelled. What Reddit takes instead is <b>rich text</b>: the body is sent as
 * {@code richtext_json} rather than as {@code text}, and the picture is an element inside it
 * naming the asset.
 *
 * <p>Rather than build that document, the body is handed to Reddit's own converter. The upload's
 * address is first turned back into the markdown Reddit's converter understands —
 * {@code ![img](<asset id>)}, the asset id being the last part of the address — and
 * {@code api/convert_rte_body_format} answers with the document to send.
 *
 * <p><b>Reddit then answers a comment differently</b>, which is the part that would otherwise look
 * like an unrelated bug. A comment sent as {@code text} comes back wrapped —
 * {@code {"json":{"errors":[],"data":{"things":[…]}}}} — and one sent as {@code richtext_json}
 * comes back as the bare comment. Sync decides whether a comment failed by looking for the
 * literal {@code "errors": []} in what came back, so the bare form reads as a failure and the
 * comment appears not to have been posted although it has. It is wrapped back up here, with that
 * string written exactly as Sync looks for it, spaces and all.
 *
 * <p>Nothing is touched unless the body carries an address from Reddit's own upload bucket, so
 * every ordinary comment, edit and text post goes past untouched. Where the conversion fails the
 * comment is refused rather than sent with a link to a picture nobody can fetch.
 *
 * @noinspection unused
 */
public class InsertPicturePatch extends PatchedditInterceptor {
    private static final String HOST = "oauth.reddit.com";

    /** Everywhere Sync sends something a reader wrote. */
    private static final String[] PATHS = {
            "/api/comment",
            "/api/editusertext",
            "/api/submit",
    };

    private static final MediaType FORM =
            MediaType.get("application/x-www-form-urlencoded; charset=UTF-8");

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    /** What Sync wrote into the body, in any of the shapes an editor might leave it in. */
    private static final Pattern WRITTEN = Pattern.compile(
            "!?\\[[^\\]]*\\]\\(\\s*" + Pattern.quote(RedditUploads.BUCKET) + "([A-Za-z0-9_-]+)[^)]*\\)"
                    + "|" + Pattern.quote(RedditUploads.BUCKET) + "([A-Za-z0-9_-]+)");

    @Override
    public boolean isPatchIncluded() {
        // Overridden by patch.
        return false;
    }

    @NonNull
    @Override
    protected Response doIntercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        if (!HOST.equals(request.url().host()) || !isSomethingWritten(request.url().encodedPath())) {
            return chain.proceed(request);
        }

        byte[] sent = Forms.bytesOf(request.body());
        if (sent == null) {
            return chain.proceed(request);
        }
        String form = new String(sent, StandardCharsets.UTF_8);
        String written = Forms.valueOf(form, "text");
        if (written == null || !written.contains(RedditUploads.BUCKET)) {
            return chain.proceed(request);
        }

        String markdown = asMarkdown(written);
        String document = convert(markdown);
        if (document == null) {
            Logger.printInfo(() -> "insert: could not turn the picture into rich text");
            return refused(request, "The picture could not be put into the comment");
        }

        String asked = Forms.without(form, "text")
                + "&richtext_json=" + Forms.encode(document);
        Logger.printInfo(() -> "insert: sending this one as rich text");

        Response response = chain.proceed(request.newBuilder()
                .post(RequestBody.create(asked.getBytes(StandardCharsets.UTF_8), FORM))
                .build());

        ResponseBody body = response.body();
        if (body == null) {
            return response;
        }
        String said = body.string();
        String wrapped = wrapped(said);
        return response.newBuilder()
                .body(ResponseBody.create(wrapped,
                        wrapped.equals(said) ? body.contentType() : JSON))
                .build();
    }

    private static boolean isSomethingWritten(String path) {
        for (String each : PATHS) {
            if (each.equals(path)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return The body with each uploaded address written the way Reddit's converter reads a
     *         picture: the asset's own id, with no address around it at all.
     *
     *         <p><b>A picture has to stand on its own line</b>, and this is not cosmetic.
     *         Reddit's converter treats one as a block, so a picture written hard against the
     *         words in front of it swallows them: {@code Third try:![img](id)} was converted to a
     *         document holding the picture and <em>nothing else</em>, and the comment would have
     *         gone out with the reader's own words missing. A blank line either side is what
     *         keeps them.
     */
    private static String asMarkdown(String written) {
        Matcher found = WRITTEN.matcher(written);
        StringBuffer built = new StringBuffer();
        while (found.find()) {
            String id = found.group(1) != null ? found.group(1) : found.group(2);
            String before = built.length() > 0 || found.start() > 0 ? "\n\n" : "";
            found.appendReplacement(built,
                    Matcher.quoteReplacement(before + "![img](" + id + ")\n\n"));
        }
        found.appendTail(built);
        // Three or more blank lines read as a gap in the comment rather than as a paragraph.
        return built.toString().replaceAll("\n{3,}", "\n\n").trim();
    }

    /**
     * Asks Reddit to turn the markdown into the document it wants.
     *
     * @return That document as JSON, or null where Reddit would not convert it.
     */
    @Nullable
    private static String convert(String markdown) {
        String credentials = RedditCredentials.asTheReader();
        if (credentials == null) {
            return null;
        }
        HttpURLConnection asking = null;
        try {
            asking = (HttpURLConnection) new URL(
                    "https://" + HOST + "/api/convert_rte_body_format").openConnection();
            asking.setRequestMethod("POST");
            asking.setDoOutput(true);
            asking.setRequestProperty("Authorization", credentials);
            asking.setRequestProperty("Content-Type",
                    "application/x-www-form-urlencoded; charset=UTF-8");
            String agent = RedditCredentials.userAgent();
            if (agent != null) {
                asking.setRequestProperty("User-Agent", agent);
            }
            asking.setConnectTimeout(8000);
            asking.setReadTimeout(12000);

            String body = "output_mode=rtjson"
                    + "&markdown_text=" + URLEncoder.encode(markdown, "UTF-8");
            try (OutputStream writing = asking.getOutputStream()) {
                writing.write(body.getBytes(StandardCharsets.UTF_8));
            }

            int answered = asking.getResponseCode();
            if (answered != HttpURLConnection.HTTP_OK) {
                String why = Forms.read(asking.getErrorStream());
                Logger.printInfo(() -> "insert: the converter answered " + answered + " " + why);
                return null;
            }
            JSONObject said = new JSONObject(Forms.read(asking.getInputStream()));
            JSONObject document = said.optJSONObject("output");
            return document == null ? null : document.toString();
        } catch (Throwable ex) {
            Logger.printInfo(() -> "insert: could not reach the converter: " + ex);
            return null;
        } finally {
            if (asking != null) {
                asking.disconnect();
            }
        }
    }

    /**
     * @return The answer wrapped the way one sent as markdown comes back, or exactly what Reddit
     *         said where it is already in that shape — which an edit and a text post are.
     */
    private static String wrapped(String said) {
        try {
            JSONObject answered = new JSONObject(said);
            if (answered.has("json")) {
                // Reddit's own words for this one say "media types", which is true and says
                // nothing to a reader who put a picture in a comment.
                if (said.contains("META_MEDIA_TYPE_NOT_ALLOWED")) {
                    return refusal("This subreddit does not allow pictures in comments");
                }
                return said;
            }
            if (!answered.has("id") && !answered.has("name")) {
                // Something else again, and not ours to reshape.
                return said;
            }
            // Written out by hand rather than built: Sync decides a comment succeeded by
            // looking for this exact string, a space after the colon and all.
            return "{\"json\": {\"errors\": [], \"data\": {\"things\": [{\"kind\": \"t1\", "
                    + "\"data\": " + answered + "}]}}}";
        } catch (Throwable ex) {
            Logger.printInfo(() -> "insert: could not read what Reddit answered: " + ex);
            return said;
        }
    }

    /** @return Reddit's own shape for a refusal, which is what Sync shows the reader. */
    private static String refusal(String why) {
        return "{\"json\": {\"errors\": [[\"IMAGE_ERROR\", \"" + why + "\", null]], "
                + "\"data\": {}}}";
    }

    /** @return A refusal in the shape Sync reads, without the request ever being sent. */
    private static Response refused(Request request, String why) {
        String said = refusal(why);
        return new Response.Builder()
                .request(request)
                .protocol(okhttp3.Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .body(ResponseBody.create(said, JSON))
                .build();
    }
}
