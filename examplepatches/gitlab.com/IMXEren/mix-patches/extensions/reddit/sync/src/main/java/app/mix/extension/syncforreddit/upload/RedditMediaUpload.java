/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.upload;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.util.Log;
import android.webkit.MimeTypeMap;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.mix.extension.shared.requests.Requester;
import app.mix.extension.syncforreddit.CurrentAccount;
import app.mix.extension.syncforreddit.web.WebUploads;

/**
 * Reddit's REST media upload: lease an asset, then POST the file to the storage form it returns.
 * Uploads are remembered for this launch so submits and comments can refer to their asset IDs.
 */
final class RedditMediaUpload {
    private static final String TAG = "MixSyncUpload";
    private static final String LEASE_URL = "https://oauth.reddit.com/api/media/asset.json";
    static final String GALLERY_PREFIX = "reddit-upload:gallery/";
    private static final int TIMEOUT_MS = 30_000;
    private static final int POSTER_QUALITY = 90;
    private static final Pattern LOCATION = Pattern.compile("<Location>([^<]+)</Location>");
    private static final Pattern ERROR_CODE = Pattern.compile("<Code>([^<]+)</Code>");
    private static final Pattern ERROR_MESSAGE = Pattern.compile("<Message>([^<]+)</Message>");

    private static final int MAX_STAGED = 256;
    private static final int MAX_GALLERIES = 64;
    private static final Map<String, Staged> STAGED = Collections.synchronizedMap(
            new LinkedHashMap<String, Staged>(MAX_STAGED + 1, 0.75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, Staged> eldest) {
                    return size() > MAX_STAGED;
                }
            });
    private static final Map<String, List<Staged>> GALLERIES = Collections.synchronizedMap(
            new LinkedHashMap<String, List<Staged>>(MAX_GALLERIES + 1, 0.75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, List<Staged>> eldest) {
                    return size() > MAX_GALLERIES;
                }
            });

    static final class Staged {
        final String assetId;
        final String location;
        final String mimeType;
        final String owner;
        String posterLocation;
        /** Set for uploads leased through the website, which only its comment route accepts. */
        String webPosterId;
        int width;
        int height;
        long size;

        Staged(String assetId, String location, String mimeType, String owner) {
            this.assetId = assetId;
            this.location = location;
            this.mimeType = mimeType;
            this.owner = owner;
        }

        boolean video() {
            return mimeType.startsWith("video/");
        }

        boolean web() {
            return webPosterId != null;
        }

        String submitUrl() {
            return video() ? "https://v.redd.it/" + assetId : location;
        }

        /** Where Reddit serves the image once a post or comment attaches it. */
        String imageUrl() {
            String extension = mimeType.substring(mimeType.indexOf('/') + 1);
            return "https://i.redd.it/" + assetId + "." + extension;
        }
    }

    private RedditMediaUpload() {
    }

    static boolean sameAccount(String owner) {
        String current = CurrentAccount.name();
        return owner != null && current != null && owner.equalsIgnoreCase(current);
    }

    static Staged staged(String location) {
        Staged item = location == null ? null : STAGED.get(location);
        return item != null && sameAccount(item.owner) ? item : null;
    }

    static List<Staged> gallery(String token) {
        List<Staged> items = token == null ? null : GALLERIES.get(token);
        return items != null && !items.isEmpty() && sameAccount(items.get(0).owner) ? items : null;
    }

    static Map<String, Staged> stagedIn(String text) {
        Map<String, Staged> found = new LinkedHashMap<>();
        if (text == null || text.isEmpty()) return found;
        synchronized (STAGED) {
            for (Staged staged : STAGED.values()) {
                if (sameAccount(staged.owner) && text.contains(staged.location)) {
                    found.put(staged.location, staged);
                }
            }
        }
        return found;
    }

    static boolean foreignIn(String text, String url, String items) {
        Set<String> ids = new HashSet<>();
        if (items != null) {
            try {
                JSONArray parsed = new JSONArray(items);
                for (int i = 0; i < parsed.length(); i++) {
                    JSONObject item = parsed.optJSONObject(i);
                    if (item != null) ids.add(item.optString("media_id"));
                }
            } catch (JSONException ignored) {
                // The submit parser will reject malformed gallery items.
            }
        }
        synchronized (STAGED) {
            for (Staged staged : STAGED.values()) {
                if (sameAccount(staged.owner)) continue;
                if (text != null && text.contains(staged.location)) return true;
                if (url != null && (url.equals(staged.location) || url.equals(staged.submitUrl()))) return true;
                if (ids.contains(staged.assetId)) return true;
            }
        }
        synchronized (GALLERIES) {
            if (url != null) {
                List<Staged> gallery = GALLERIES.get(url);
                if (gallery != null && !gallery.isEmpty() && !sameAccount(gallery.get(0).owner)) return true;
            }
            for (List<Staged> gallery : GALLERIES.values()) {
                for (Staged staged : gallery) {
                    if (ids.contains(staged.assetId) && !sameAccount(staged.owner)) return true;
                }
            }
        }
        return false;
    }

    static String stageGallery(List<Staged> items) {
        String token = GALLERY_PREFIX + UUID.randomUUID();
        GALLERIES.put(token, new ArrayList<>(items));
        return token;
    }

    static Staged upload(Context context, Uri uri, String token, String userAgent, String owner) throws IOException {
        if (!sameAccount(owner)) throw new IOException("The selected account changed during upload");
        ContentResolver resolver = context.getContentResolver();
        String mimeType = mimeType(resolver, uri);
        File file = copy(context, resolver, uri);
        try {
            Staged staged = put(file, "upload." + extension(mimeType), mimeType, token, userAgent, owner);
            if (staged.video()) {
                Poster poster = poster(context, file, Bitmap.CompressFormat.JPEG);
                try {
                    staged.posterLocation = put(poster.file, "poster.jpg", "image/jpeg", token, userAgent, owner).location;
                } finally {
                    //noinspection ResultOfMethodCallIgnored
                    poster.file.delete();
                }
            }
            if (!sameAccount(staged.owner)) throw new IOException("The selected account changed during upload");
            STAGED.put(staged.location, staged);
            return staged;
        } finally {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }

    /** A comment video, leased through the verified web session. */
    static Staged uploadWebVideo(Context context, Uri uri, String owner) throws IOException {
        if (!sameAccount(owner)) throw new IOException("The selected account changed during upload");
        ContentResolver resolver = context.getContentResolver();
        String mimeType = mimeType(resolver, uri);
        if (!"video/mp4".equals(mimeType)) throw new IOException("Comment videos must be MP4");
        File file = copy(context, resolver, uri);
        try {
            WebUploads.Lease video = WebUploads.lease("MP4");
            Staged staged = new Staged(video.mediaId, store(video.url, video.fields, file, "upload.mp4", mimeType),
                    mimeType, owner);
            staged.size = file.length();
            Poster poster = poster(context, file, Bitmap.CompressFormat.PNG);
            try {
                WebUploads.Lease image = WebUploads.lease("PNG");
                staged.posterLocation = store(image.url, image.fields, poster.file, "poster.png", "image/png");
                staged.webPosterId = image.mediaId;
                staged.width = poster.width;
                staged.height = poster.height;
            } finally {
                //noinspection ResultOfMethodCallIgnored
                poster.file.delete();
            }
            Log.i(TAG, "uploaded web " + mimeType);
            if (!sameAccount(staged.owner)) throw new IOException("The selected account changed during upload");
            STAGED.put(staged.location, staged);
            return staged;
        } finally {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }

    private static Staged put(File file, String filename, String mimeType, String token,
                              String userAgent, String owner) throws IOException {
        JSONObject lease = lease(filename, mimeType, token, userAgent);
        JSONObject args = lease.optJSONObject("args");
        JSONObject asset = lease.optJSONObject("asset");
        String action = args == null ? "" : args.optString("action", "");
        JSONArray fields = args == null ? null : args.optJSONArray("fields");
        String assetId = asset == null ? "" : asset.optString("asset_id", "");
        if (action.isEmpty() || fields == null || assetId.isEmpty()) {
            throw new IOException("Reddit did not provide upload fields");
        }
        if (action.startsWith("//")) action = "https:" + action;

        Map<String, String> form = new LinkedHashMap<>();
        for (int i = 0; i < fields.length(); i++) {
            JSONObject field = fields.optJSONObject(i);
            if (field != null) form.put(field.optString("name"), field.optString("value"));
        }
        String location = store(action, form, file, filename, mimeType);
        Log.i(TAG, "uploaded " + mimeType);
        return new Staged(assetId, location, mimeType, owner);
    }

    private static JSONObject lease(String filename, String mimeType, String token, String userAgent)
            throws IOException {
        HttpURLConnection connection = open(LEASE_URL, userAgent);
        connection.setRequestProperty("Authorization", "bearer " + token);
        connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        byte[] body = ("filepath=" + Uri.encode(filename) + "&mimetype=" + Uri.encode(mimeType))
                .getBytes(StandardCharsets.UTF_8);
        connection.setFixedLengthStreamingMode(body.length);
        try (OutputStream output = connection.getOutputStream()) {
            output.write(body);
        }
        int status = connection.getResponseCode();
        if (status != 200) {
            connection.disconnect();
            throw new IOException("Reddit upload lease HTTP " + status);
        }
        try {
            return Requester.parseJSONObjectAndDisconnect(connection);
        } catch (Exception error) {
            throw new IOException("Reddit upload lease was not JSON", error);
        }
    }

    private static String store(String action, Map<String, String> fields, File file, String filename,
                                String mimeType) throws IOException {
        String boundary = "----MixSync" + UUID.randomUUID();
        ByteArrayOutputStream head = new ByteArrayOutputStream();
        for (Map.Entry<String, String> field : fields.entrySet()) {
            head.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"" + field.getKey()
                    + "\"\r\n\r\n" + field.getValue() + "\r\n").getBytes(StandardCharsets.UTF_8));
        }
        head.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\""
                + filename + "\"\r\nContent-Type: " + mimeType + "\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        byte[] tail = ("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8);

        HttpURLConnection connection = open(action, null);
        connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
        connection.setFixedLengthStreamingMode(head.size() + file.length() + tail.length);
        try (OutputStream output = connection.getOutputStream(); InputStream input = new FileInputStream(file)) {
            head.writeTo(output);
            copy(input, output);
            output.write(tail);
        }
        int status = connection.getResponseCode();
        InputStream stream = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
        String xml = stream == null ? "" : read(stream);
        connection.disconnect();
        Matcher location = LOCATION.matcher(xml);
        if (status >= 200 && status < 300 && location.find()) {
            return URLDecoder.decode(location.group(1), "UTF-8");
        }
        Matcher code = ERROR_CODE.matcher(xml);
        Matcher message = ERROR_MESSAGE.matcher(xml);
        throw new IOException("Reddit media storage rejected the upload: "
                + (code.find() ? code.group(1) : "HTTP " + status)
                + (message.find() ? " (" + message.group(1) + ")" : ""));
    }

    private static HttpURLConnection open(String url, String userAgent) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        if (userAgent != null && !userAgent.isEmpty()) connection.setRequestProperty("User-Agent", userAgent);
        return connection;
    }

    private static String mimeType(ContentResolver resolver, Uri uri) {
        String type = resolver.getType(uri);
        if (type == null || type.isEmpty() || type.endsWith("/*")) {
            String extension = MimeTypeMap.getFileExtensionFromUrl(uri.toString());
            type = extension == null ? null
                    : MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension.toLowerCase(Locale.ROOT));
        }
        if (type == null) return "image/jpeg";
        return "image/jpg".equals(type) ? "image/jpeg" : type;
    }

    private static String extension(String mimeType) {
        String extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType);
        return extension == null ? "jpg" : extension;
    }

    private static File copy(Context context, ContentResolver resolver, Uri uri) throws IOException {
        File file = File.createTempFile("upload", null, context.getCacheDir());
        try (InputStream input = "content".equals(uri.getScheme()) || "file".equals(uri.getScheme())
                ? resolver.openInputStream(uri) : new FileInputStream(uri.toString());
             OutputStream output = new FileOutputStream(file)) {
            if (input == null) throw new IOException("Cannot open the selected file");
            copy(input, output);
        } catch (IOException | RuntimeException error) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
            throw error;
        }
        return file;
    }

    private static final class Poster {
        final File file;
        final int width;
        final int height;

        Poster(File file, int width, int height) {
            this.file = file;
            this.width = width;
            this.height = height;
        }
    }

    private static Poster poster(Context context, File video, Bitmap.CompressFormat format) throws IOException {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(video.getAbsolutePath());
            Bitmap frame = retriever.getFrameAtTime(0);
            if (frame == null) throw new IOException("Cannot read a frame from the video");
            File file = File.createTempFile("poster", null, context.getCacheDir());
            try {
                try (OutputStream output = new FileOutputStream(file)) {
                    if (!frame.compress(format, POSTER_QUALITY, output)) {
                        throw new IOException("Cannot encode the video poster");
                    }
                }
                return new Poster(file, frame.getWidth(), frame.getHeight());
            } catch (IOException | RuntimeException error) {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
                throw error;
            } finally {
                frame.recycle();
            }
        } catch (RuntimeException error) {
            throw new IOException("Cannot read a frame from the video", error);
        } finally {
            try {
                retriever.release();
            } catch (Exception ignored) {
                // Releasing a retriever that failed to open can throw on some devices.
            }
        }
    }

    private static void copy(InputStream input, OutputStream output) throws IOException {
        byte[] buffer = new byte[64 * 1024];
        int read;
        while ((read = input.read(buffer)) != -1) output.write(buffer, 0, read);
    }

    private static String read(InputStream input) throws IOException {
        try (InputStream stream = input) {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            copy(stream, output);
            return output.toString("UTF-8");
        }
    }
}
