/*
 * Copyright (C) 2026 lavinhoque33.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.ghostplay;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import androidx.annotation.Nullable;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;

import app.morphe.extension.shared.requests.Requester;
import app.morphe.extension.shared.utils.Logger;

/**
 * Thumbnail and title of the video that a link opens, for the prompt that asks how to open it.
 * <p>
 * Both come from public endpoints without the account: the requests have no account header and no cookie,
 * do not follow redirects, and are built from a validated video id and an exact host.
 * The prompt can be shown for a link of any other app, so nothing here logs a title or a link.
 */
final class GhostLinkPreview {
    static final String THUMBNAIL_HOST = "i.ytimg.com";
    static final String DETAILS_HOST = "www.youtube.com";

    private static final int TIMEOUT_MILLISECONDS = 8_000;
    private static final int MAX_THUMBNAIL_BYTES = 1_000_000;
    private static final int MAX_DETAILS_BYTES = 64_000;

    /**
     * Title and channel name. One of them can be empty.
     */
    static final class Details {
        final String title;
        final String author;

        Details(String title, String author) {
            this.title = title;
            this.author = author;
        }
    }

    private GhostLinkPreview() {
    }

    /**
     * @return The thumbnail address of the video, or null if the id is not a video id.
     */
    @Nullable
    static String thumbnailUrl(@Nullable String videoId) {
        return GhostPlayPatch.validVideoId(videoId)
                ? "https://" + THUMBNAIL_HOST + "/vi/" + videoId + "/mqdefault.jpg"
                : null;
    }

    /**
     * @return The address that describes the video, or null if the id is not a video id.
     */
    @Nullable
    static String detailsUrl(@Nullable String videoId) {
        if (!GhostPlayPatch.validVideoId(videoId)) {
            return null;
        }
        return "https://" + DETAILS_HOST + "/oembed?format=json&url="
                + "https%3A%2F%2F" + DETAILS_HOST + "%2Fwatch%3Fv%3D" + videoId;
    }

    @Nullable
    static Details parseDetails(@Nullable String json) {
        if (json == null) {
            return null;
        }
        try {
            JSONObject object = new JSONObject(json);
            String title = object.optString("title");
            String author = object.optString("author_name");
            return title.isEmpty() && author.isEmpty() ? null : new Details(title, author);
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * Blocks, so not for the main thread.
     */
    @Nullable
    static Bitmap loadThumbnail(String videoId) {
        byte[] data = download(thumbnailUrl(videoId), THUMBNAIL_HOST, MAX_THUMBNAIL_BYTES);
        return data == null ? null : BitmapFactory.decodeByteArray(data, 0, data.length);
    }

    /**
     * Blocks, so not for the main thread.
     */
    @Nullable
    static Details loadDetails(String videoId) {
        byte[] data = download(detailsUrl(videoId), DETAILS_HOST, MAX_DETAILS_BYTES);
        return data == null ? null : parseDetails(new String(data, StandardCharsets.UTF_8));
    }

    @Nullable
    private static byte[] download(@Nullable String url, String host, int maxBytes) {
        if (url == null) {
            return null;
        }
        HttpURLConnection connection = null;
        try {
            connection = Requester.openConnection(url);
            if (!"https".equals(connection.getURL().getProtocol()) || !host.equals(connection.getURL().getHost())) {
                return null;
            }
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(TIMEOUT_MILLISECONDS);
            connection.setReadTimeout(TIMEOUT_MILLISECONDS);
            if (connection.getResponseCode() != Requester.HTTP_STATUS_CODE_SUCCESS) {
                return null;
            }
            try (InputStream stream = connection.getInputStream()) {
                return readAtMost(stream, maxBytes);
            }
        } catch (IOException ex) {
            Logger.printInfo(() -> "Could not load the preview of a link");
            return null;
        } catch (Exception ex) {
            Logger.printException(() -> "download failure", ex);
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    @Nullable
    private static byte[] readAtMost(InputStream stream, int maxBytes) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = stream.read(buffer)) >= 0) {
            if (bytes.size() + read > maxBytes) {
                return null;
            }
            bytes.write(buffer, 0, read);
        }
        return bytes.toByteArray();
    }
}
