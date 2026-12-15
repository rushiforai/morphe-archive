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

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import app.saveinstants.extension.InstantsVault.Item;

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
        boolean queued = Utils.runOnBackgroundThread(() -> {
            try {
                write(application, VaultMedia.openRemote(url), extensionOf(url, video), details, video);
                Utils.showToastShort(L10n.t("Saved to ") + (video ? "Movies/" : "Pictures/") + FOLDER);
            } catch (IOException | RuntimeException failure) {
                Logger.printException(() -> "Save Instants: could not save an Instant", failure);
                Utils.showToastShort(L10n.t("Couldn't save this Instant"));
            }
        });
        if (!queued) Utils.showToastShort(L10n.t("Couldn't start the download"));
    }

    static void download(Context context, Item item) throws IOException {
        Date posted = item.takenAtMs == null ? null : new Date(item.takenAtMs);
        PostDetails details = PostDetails.of(item.mediaId, item.username, posted);
        File offline = VaultMedia.offlineFile(context, item);
        boolean video = offline == null ? item.isVideo && item.videoUrl != null : VaultMedia.isVideo(offline);
        String url = video ? item.videoUrl : item.imageUrl;
        String extension = extensionOf(offline == null ? url : offline.getName(), video);
        InputStream input = offline == null ? VaultMedia.openRemote(url) : new FileInputStream(offline);
        write(context, input, extension, details, video);
    }

    private static void write(Context context, InputStream input, String extension, PostDetails details,
            boolean video) throws IOException {
        ContentResolver resolver = context.getContentResolver();
        Uri target = null;
        try {
            try (InputStream source = input) {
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
                if (target == null) throw new IOException("The gallery refused the new file");

                try (OutputStream out = resolver.openOutputStream(target)) {
                    if (out == null) throw new IOException("No stream for the new file");
                    VaultMedia.copy(source, out, Long.MAX_VALUE);
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues done = new ContentValues();
                done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                if (resolver.update(target, done, null, null) == 0) throw new IOException("Couldn't publish the file");
            }
        } catch (IOException | RuntimeException failure) {
            if (target != null) {
                try {
                    resolver.delete(target, null, null);
                } catch (RuntimeException cleanupFailure) {
                    failure.addSuppressed(cleanupFailure);
                }
            }
            throw failure;
        }
    }

    static String extensionOf(String url, boolean video) {
        String path = url == null ? "" : url;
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
