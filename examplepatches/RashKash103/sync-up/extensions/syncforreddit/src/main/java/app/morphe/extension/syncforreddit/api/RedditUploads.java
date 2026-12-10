package app.morphe.extension.syncforreddit.api;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;

import com.android.volley.Response;
import com.android.volley.VolleyError;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import app.morphe.extension.shared.Logger;

/**
 * Puts a picture on Reddit rather than on Imgur.
 *
 * <p>Sync uploads to Imgur, through a RapidAPI subscription that has lapsed and a Client-ID that
 * every copy of the app shares and that Imgur has long since spent — it answers an upload
 * {@code x-ratelimit-clientremaining: 0}. So the one thing Sync can do with a picture is the one
 * thing that no longer works, and a reader who wants to post one has nothing.
 *
 * <p>Reddit hosts pictures itself, and the account is already signed in, so nothing has to be
 * registered and no key has to be found. It takes three calls, and the shape of them is not
 * guessable:
 *
 * <ol>
 *   <li><b>Ask for somewhere to put it.</b> {@code POST api/media/asset.json} with
 *       {@code filepath} and {@code mimetype} answers an {@code args.action} naming an S3 bucket,
 *       an {@code args.fields} list of form fields that have to be sent back verbatim and in
 *       order, and an {@code asset.asset_id}.
 *   <li><b>Put it there.</b> A {@code multipart/form-data} POST to that action carrying every one
 *       of those fields and then the file, which answers <b>201</b> rather than 200.
 *   <li><b>Hand back the S3 address.</b> It is the last thing that looks right and the only
 *       thing that is: {@code api/submit} takes it and Reddit fetches the picture out of it
 *       itself.
 * </ol>
 *
 * <p><b>Reddit does not publish the picture until it is told what it belongs to</b>, and this is
 * the part that cannot be reasoned around. The obvious address to return is
 * {@code i.redd.it/<asset_id>.<ext>} — the shape a finished post really does carry, read out of a
 * recorded exchange where the key {@code 8xjguc40cnrb1} came back on the post as
 * {@code https://i.redd.it/8xjguc40cnrb1.png}. Measured straight after an upload from the app,
 * that address answers <b>404</b>, and {@code preview.redd.it} answers 403; they go on doing so
 * however long one waits. The asset exists and is private until a submission claims it.
 *
 * <p>So the address handed back is never one a reader could fetch, and what makes it work is that
 * something claims the picture a moment later. Two things do, and both are corrections made to
 * the request the app was going to send anyway:
 *
 * <ul>
 *   <li>{@code SubmitPicturePatch} turns the app's {@code kind=link} submission of that address
 *       into the {@code kind=image} Reddit wants, for a picture post.
 *   <li>{@code InsertPicturePatch} turns a comment or a post body carrying that address into
 *       {@code richtext_json}, for a picture written into some text.
 * </ul>
 *
 * <p>Both leave Reddit holding a post or a comment that owns the picture, at which point it is
 * published under an {@code i.redd.it} address of Reddit's choosing.
 *
 * <p>Where this cannot be done — the account's token has not been seen, or Reddit refuses —
 * nothing is answered and the app goes on to try Imgur as it always did, so a reader who has
 * supplied their own Imgur client id through {@code Spoof client} loses nothing.
 *
 * @noinspection unused
 */
public final class RedditUploads {
    private static final Executor UPLOADING = Executors.newSingleThreadExecutor();

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** Reddit refuses anything much larger, and reading it all into memory has a limit too. */
    private static final int MOST = 20 * 1024 * 1024;

    /** Where the pictures land, and what says a submitted address is one of ours. */
    public static final String BUCKET =
            "https://reddit-uploaded-media.s3-accelerate.amazonaws.com/";

    private RedditUploads() {}

    /**
     * Called in place of Sync's own upload, with everything it was given.
     *
     * @return Whether this is being carried out, in which case the app must not go on to upload
     *         to Imgur as well.
     */
    public static boolean take(Context context, Uri picture,
                               @Nullable Response.Listener<String> done,
                               @Nullable Response.ErrorListener failed) {
        if (context == null || picture == null || done == null) {
            return false;
        }
        if (RedditCredentials.asTheReader() == null) {
            // The account's own token has not been seen, so there is nothing to upload as.
            Logger.printInfo(() -> "upload: nothing to ask Reddit with, leaving it to the app");
            return false;
        }

        UPLOADING.execute(() -> {
            String where = null;
            try {
                where = upload(context, picture);
            } catch (Throwable ex) {
                Logger.printInfo(() -> "upload: could not upload to Reddit: " + ex);
            }
            final String landed = where;
            MAIN.post(() -> {
                if (landed != null) {
                    done.onResponse(landed);
                } else if (failed != null) {
                    failed.onErrorResponse(new VolleyError("Could not upload to Reddit"));
                }
            });
        });
        return true;
    }

    @Nullable
    private static String upload(Context context, Uri picture) throws Exception {
        byte[] bytes = bytesOf(context, picture);
        if (bytes == null || bytes.length == 0) {
            Logger.printInfo(() -> "upload: nothing to read at " + picture);
            return null;
        }
        String name = nameOf(context, picture);
        String kind = kindOf(context, picture, name);
        String ending = endingOf(name, kind);
        if (!name.contains(".")) {
            name = name + "." + ending;
        }

        JSONObject said = askWhereToPutIt(name, kind);
        if (said == null) {
            return null;
        }
        JSONObject args = said.optJSONObject("args");
        JSONObject asset = said.optJSONObject("asset");
        if (args == null || asset == null) {
            Logger.printInfo(() -> "upload: Reddit answered with no asset: " + said);
            return null;
        }
        String action = args.optString("action", "");
        JSONArray fields = args.optJSONArray("fields");
        String id = asset.optString("asset_id", "");
        if (action.isEmpty() || fields == null || id.isEmpty()) {
            Logger.printInfo(() -> "upload: Reddit answered without somewhere to put it");
            return null;
        }
        // The action comes back without a scheme, as "//bucket.s3-accelerate.amazonaws.com".
        String bucket = action.startsWith("//") ? "https:" + action : action;

        if (!putItThere(bucket, fields, name, kind, bytes)) {
            return null;
        }

        // The key and the asset id are the same string, measured on an upload whose key was
        // 8xjguc40cnrb1 and whose asset_id was too. Either names the picture to Reddit.
        String where = BUCKET + id;
        final String size = bytes.length / 1024 + "kB";
        Logger.printInfo(() -> "upload: " + size + " of " + ending + " is up as " + where);
        return where;
    }

    /** @return What Reddit answered, or null where it refused. */
    @Nullable
    private static JSONObject askWhereToPutIt(String name, String kind) throws Exception {
        HttpURLConnection asking = null;
        try {
            asking = (HttpURLConnection) new URL(
                    "https://oauth.reddit.com/api/media/asset.json?raw_json=1").openConnection();
            asking.setRequestMethod("POST");
            asking.setDoOutput(true);
            carry(asking);
            asking.setRequestProperty("Content-Type",
                    "application/x-www-form-urlencoded; charset=UTF-8");
            asking.setConnectTimeout(10000);
            asking.setReadTimeout(15000);

            String body = "api_type=json"
                    + "&filepath=" + URLEncoder.encode(name, "UTF-8")
                    + "&mimetype=" + URLEncoder.encode(kind, "UTF-8");
            try (OutputStream writing = asking.getOutputStream()) {
                writing.write(body.getBytes("UTF-8"));
            }

            int answered = asking.getResponseCode();
            if (answered != HttpURLConnection.HTTP_OK) {
                String why = read(asking.getErrorStream());
                Logger.printInfo(() -> "upload: Reddit answered " + answered + " " + why);
                return null;
            }
            return new JSONObject(read(asking.getInputStream()));
        } finally {
            if (asking != null) {
                asking.disconnect();
            }
        }
    }

    /**
     * Writes the picture to where Reddit said, as a form.
     *
     * <p>Every field Reddit handed back is sent, in the order it handed them back — the policy it
     * signed names them, so leaving one out or reordering them is a refusal — and the file goes
     * last, which is what S3 insists on.
     */
    private static boolean putItThere(String bucket, JSONArray fields, String name, String kind,
                                      byte[] bytes) throws Exception {
        String edge = "----SyncUp" + System.nanoTime();
        byte[] opens = form(edge, fields, name, kind);
        byte[] shuts = tail(edge);
        HttpURLConnection putting = null;
        try {
            putting = (HttpURLConnection) new URL(bucket).openConnection();
            putting.setRequestMethod("POST");
            putting.setDoOutput(true);
            // Streamed rather than buffered, so a picture is not held a second time in memory
            // while it is written.
            putting.setFixedLengthStreamingMode(opens.length + bytes.length + shuts.length);
            putting.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + edge);
            putting.setConnectTimeout(10000);
            putting.setReadTimeout(60000);

            try (OutputStream writing = putting.getOutputStream()) {
                writing.write(opens);
                writing.write(bytes);
                writing.write(shuts);
            }

            int answered = putting.getResponseCode();
            // S3 is asked for 201 by the policy Reddit signed, so 200 would itself be wrong.
            if (answered != 201 && answered != HttpURLConnection.HTTP_OK) {
                String why = read(putting.getErrorStream());
                Logger.printInfo(() -> "upload: the bucket answered " + answered + " " + why);
                return false;
            }
            return true;
        } finally {
            if (putting != null) {
                putting.disconnect();
            }
        }
    }

    private static byte[] form(String edge, JSONArray fields, String name, String kind)
            throws Exception {
        StringBuilder built = new StringBuilder();
        for (int i = 0; i < fields.length(); i++) {
            JSONObject field = fields.optJSONObject(i);
            if (field == null) {
                continue;
            }
            built.append("--").append(edge).append("\r\n")
                    .append("Content-Disposition: form-data; name=\"")
                    .append(field.optString("name", "")).append("\"\r\n\r\n")
                    .append(field.optString("value", "")).append("\r\n");
        }
        built.append("--").append(edge).append("\r\n")
                .append("Content-Disposition: form-data; name=\"file\"; filename=\"")
                .append(name).append("\"\r\n")
                .append("Content-Type: ").append(kind).append("\r\n\r\n");
        return built.toString().getBytes("UTF-8");
    }

    private static byte[] tail(String edge) throws Exception {
        return ("\r\n--" + edge + "--\r\n").getBytes("UTF-8");
    }

    private static void carry(HttpURLConnection asking) {
        asking.setRequestProperty("Authorization", RedditCredentials.asTheReader());
        String agent = RedditCredentials.userAgent();
        if (agent != null) {
            asking.setRequestProperty("User-Agent", agent);
        }
    }

    @Nullable
    private static byte[] bytesOf(Context context, Uri picture) {
        try (InputStream reading = context.getContentResolver().openInputStream(picture)) {
            if (reading == null) {
                return null;
            }
            ByteArrayOutputStream held = new ByteArrayOutputStream();
            byte[] block = new byte[16384];
            int read;
            while ((read = reading.read(block)) > 0) {
                held.write(block, 0, read);
                if (held.size() > MOST) {
                    Logger.printInfo(() -> "upload: too large to upload");
                    return null;
                }
            }
            return held.toByteArray();
        } catch (Throwable ex) {
            Logger.printInfo(() -> "upload: could not read the picture: " + ex);
            return null;
        }
    }

    /** @return What the picture is called, which Reddit wants and nothing else reads. */
    private static String nameOf(Context context, Uri picture) {
        try (Cursor asking = context.getContentResolver()
                .query(picture, null, null, null, null)) {
            if (asking != null && asking.moveToFirst()) {
                int column = asking.getColumnIndex("_display_name");
                if (column >= 0 && !asking.isNull(column)) {
                    String name = asking.getString(column);
                    if (name != null && !name.isEmpty()) {
                        return name;
                    }
                }
            }
        } catch (Throwable ex) {
            Logger.printDebug(() -> "upload: the picture has no name: " + ex);
        }
        String last = picture.getLastPathSegment();
        return last == null || last.isEmpty() ? "picture" : last;
    }

    private static String kindOf(Context context, Uri picture, String name) {
        String said = context.getContentResolver().getType(picture);
        if (said != null && said.startsWith("image/")) {
            return said;
        }
        String ending = endingOf(name, "");
        switch (ending) {
            case "png":
                return "image/png";
            case "gif":
                return "image/gif";
            case "webp":
                return "image/webp";
            default:
                return "image/jpeg";
        }
    }

    /** @return The ending the published address has to carry, which Reddit keeps as it was given. */
    private static String endingOf(String name, String kind) {
        int dot = name.lastIndexOf('.');
        if (dot > 0 && dot < name.length() - 1) {
            // Locale.ROOT, because this is a file ending rather than words: a Turkish locale maps
            // the I of GIF to a dotless one, which then fails the test below and silently
            // sends the picture up under the wrong ending.
            String ending = name.substring(dot + 1).toLowerCase(java.util.Locale.ROOT);
            if (ending.length() <= 4 && ending.matches("[a-z0-9]+")) {
                return ending;
            }
        }
        if (kind.endsWith("/png")) {
            return "png";
        }
        if (kind.endsWith("/gif")) {
            return "gif";
        }
        if (kind.endsWith("/webp")) {
            return "webp";
        }
        return "jpg";
    }

    private static String read(@Nullable InputStream from) {
        if (from == null) {
            return "";
        }
        try {
            ByteArrayOutputStream held = new ByteArrayOutputStream();
            byte[] block = new byte[8192];
            int read;
            while ((read = from.read(block)) > 0) {
                held.write(block, 0, read);
            }
            return held.toString("UTF-8");
        } catch (Throwable ex) {
            return "";
        }
    }
}
