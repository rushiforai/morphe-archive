/*
 * Copyright 2026 Save Instants contributors
 *
 * Replaces HushGram's download engine (a large system with quality choice, DASH joining and
 * folder templates) with what saving one Instant needs: fetch it, put it in the gallery.
 */
package app.saveinstants.extension;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.util.List;
import java.util.Locale;

final class MediaSave {
    /** The gallery folder an Instant is saved into, under Pictures or Movies. */
    static final String FOLDER = "Instants";

    private MediaSave() {
    }

    /** One address a picture or video can be fetched from. */
    static final class Rendition {
        final String url;

        private Rendition(String url) {
            this.url = url;
        }

        static Rendition of(String url) {
            return new Rendition(url);
        }
    }

    /** Saves the first of [renditions] to Movies/Instants. [unused] stays for the vault page's call. */
    static void saveVideo(Context context, List<Rendition> renditions, Object unused, PostDetails details) {
        save(context, renditions, details, true);
    }

    /** Saves the first of [renditions] to Pictures/Instants. */
    static void savePhoto(Context context, List<Rendition> renditions, PostDetails details) {
        save(context, renditions, details, false);
    }

    private static void save(Context context, List<Rendition> renditions, PostDetails details, boolean video) {
        if (renditions == null || renditions.isEmpty()) {
            Utils.showToastShort(L10n.t("No media address available."));
            return;
        }
        Context application = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        String url = renditions.get(0).url;
        boolean queued = Utils.runOnBackgroundThread(() -> write(application, url, details, video));
        if (!queued) write(application, url, details, video);
    }

    private static void write(Context context, String url, PostDetails details, boolean video) {
        ContentResolver resolver = context.getContentResolver();
        Uri target = null;
        HttpURLConnection connection = null;
        try {
            connection = MediaUrls.open(url);
            String extension = extensionOf(url, video);
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, details.fileStem() + "." + extension);
            values.put(MediaStore.MediaColumns.MIME_TYPE, mimeOf(extension, video));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.put(MediaStore.MediaColumns.RELATIVE_PATH,
                        (video ? "Movies/" : "Pictures/") + FOLDER);
                values.put(MediaStore.MediaColumns.IS_PENDING, 1);
            }
            Uri collection = video ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                    : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
            target = resolver.insert(collection, values);
            if (target == null) throw new java.io.IOException("The gallery refused the new file");

            try (InputStream in = connection.getInputStream(); OutputStream out = resolver.openOutputStream(target)) {
                if (out == null) throw new java.io.IOException("No stream for the new file");
                byte[] buffer = new byte[64 * 1024];
                int read;
                while ((read = in.read(buffer)) > 0) out.write(buffer, 0, read);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues done = new ContentValues();
                done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                resolver.update(target, done, null, null);
            }
            Utils.showToastShort(L10n.t("Saved to ") + (video ? "Movies/" : "Pictures/") + FOLDER);
        } catch (Throwable failure) {
            Logger.printException(() -> "Save Instants: could not save an Instant", failure);
            if (target != null) {
                try {
                    resolver.delete(target, null, null);
                } catch (Throwable ignored) {
                }
            }
            Utils.showToastShort(L10n.t("Couldn't save this Instant"));
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static String extensionOf(String url, boolean video) {
        String path = url;
        int query = path.indexOf('?');
        if (query > 0) path = path.substring(0, query);
        int dot = path.lastIndexOf('.');
        String found = dot > 0 ? path.substring(dot + 1).toLowerCase(Locale.ROOT) : "";
        if (video) return "mp4";
        return found.equals("png") || found.equals("webp") ? found : "jpg";
    }

    private static String mimeOf(String extension, boolean video) {
        if (video) return "video/mp4";
        switch (extension) {
            case "png": return "image/png";
            case "webp": return "image/webp";
            default: return "image/jpeg";
        }
    }
}