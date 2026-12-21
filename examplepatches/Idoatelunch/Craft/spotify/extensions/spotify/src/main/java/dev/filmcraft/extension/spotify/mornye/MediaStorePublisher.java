package dev.filmcraft.extension.spotify.mornye;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.webkit.MimeTypeMap;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Locale;

/**
 * Publishes finalized audio files from private staging storage into Android's
 * shared Music library using MediaStore (API 29+) or legacy Music directory (API 24-28).
 */
public final class MediaStorePublisher {
    private MediaStorePublisher() {}

    public static String mimeForFilename(String filename) {
        int dot = filename.lastIndexOf('.');
        String ext = dot >= 0 ? filename.substring(dot + 1).toLowerCase(Locale.US) : "";
        switch (ext) {
            case "flac":
                return "audio/flac";
            case "mp3":
                return "audio/mpeg";
            case "m4a":
            case "mp4":
            case "m4b":
                return "audio/mp4";
            case "aac":
                return "audio/aac";
            case "opus":
                return "audio/opus";
            case "ogg":
            case "oga":
                return "audio/ogg";
            case "wav":
                return "audio/wav";
            case "aiff":
            case "aif":
                return "audio/aiff";
            default:
                String mapped = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext);
                return mapped != null ? mapped : "audio/*";
        }
    }

    public static String findExisting(Context ctx, String relativeDir, String displayName) {
        String normalizedDir = normalizeRelativeDir(relativeDir);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentResolver resolver = ctx.getContentResolver();
            Uri collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
            String[] projection = { MediaStore.Audio.Media._ID, MediaStore.Audio.Media.SIZE };
            String selection = MediaStore.Audio.Media.RELATIVE_PATH + "=? AND "
                    + MediaStore.Audio.Media.DISPLAY_NAME + "=?";
            String[] args = { normalizedDir + "/", displayName };
            try (Cursor cursor = resolver.query(collection, projection, selection, args, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    long size = cursor.getLong(1);
                    if (size > 0) {
                        long id = cursor.getLong(0);
                        return Uri.withAppendedPath(collection, String.valueOf(id)).toString();
                    }
                }
            } catch (Exception ignored) {
            }
            return null;
        }
        File target = new File(legacyDir(normalizedDir), displayName);
        return (target.isFile() && target.length() > 0) ? target.getAbsolutePath() : null;
    }

    public static String publish(
            Context ctx,
            File sourceFile,
            String relativeDir,
            String displayName,
            MornyeModels.TrackSpec track,
            boolean overwrite
    ) throws IOException {
        if (!sourceFile.isFile() || sourceFile.length() == 0) {
            throw new IOException("Staged audio file is empty or missing");
        }
        String normalizedDir = normalizeRelativeDir(relativeDir);
        String mime = mimeForFilename(displayName);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentResolver resolver = ctx.getContentResolver();
            Uri collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
            String existing = findExisting(ctx, normalizedDir, displayName);
            if (existing != null) {
                if (!overwrite) return existing;
                try {
                    resolver.delete(Uri.parse(existing), null, null);
                } catch (Exception ignored) {
                }
            }

            ContentValues values = new ContentValues();
            values.put(MediaStore.Audio.Media.DISPLAY_NAME, displayName);
            values.put(MediaStore.Audio.Media.MIME_TYPE, mime);
            values.put(MediaStore.Audio.Media.RELATIVE_PATH, normalizedDir + "/");
            values.put(MediaStore.Audio.Media.IS_MUSIC, 1);
            values.put(MediaStore.Audio.Media.IS_PENDING, 1);
            if (track != null) {
                if (track.title != null && !track.title.isEmpty()) {
                    values.put(MediaStore.Audio.Media.TITLE, track.title);
                }
                if (track.artist != null && !track.artist.isEmpty()) {
                    values.put(MediaStore.Audio.Media.ARTIST, track.artist);
                }
                if (track.album != null && !track.album.isEmpty()) {
                    values.put(MediaStore.Audio.Media.ALBUM, track.album);
                }
                if (track.durationMs > 0) {
                    values.put(MediaStore.Audio.Media.DURATION, track.durationMs);
                }
                if (track.trackNumber > 0) {
                    values.put(MediaStore.Audio.Media.TRACK, track.trackNumber);
                }
            }

            Uri inserted = resolver.insert(collection, values);
            if (inserted == null) {
                throw new IOException("MediaStore refused to create entry for " + displayName);
            }
            try (InputStream in = new FileInputStream(sourceFile);
                 OutputStream out = resolver.openOutputStream(inserted, "w")) {
                if (out == null) {
                    throw new IOException("Could not open MediaStore output stream");
                }
                copy(in, out);
            } catch (IOException e) {
                try {
                    resolver.delete(inserted, null, null);
                } catch (Exception ignored) {
                }
                throw e;
            }
            ContentValues done = new ContentValues();
            done.put(MediaStore.Audio.Media.IS_PENDING, 0);
            resolver.update(inserted, done, null, null);
            return inserted.toString();
        }

        File dir = legacyDir(normalizedDir);
        if (!dir.isDirectory() && !dir.mkdirs()) {
            throw new IOException("Failed to create output directory: " + dir.getAbsolutePath());
        }
        File target = new File(dir, displayName);
        if (target.isFile() && target.length() > 0 && !overwrite) {
            return target.getAbsolutePath();
        }
        try (InputStream in = new FileInputStream(sourceFile);
             OutputStream out = new FileOutputStream(target)) {
            copy(in, out);
        }
        MediaScannerConnection.scanFile(
                ctx.getApplicationContext(),
                new String[] { target.getAbsolutePath() },
                new String[] { mime },
                null
        );
        return target.getAbsolutePath();
    }

    private static String normalizeRelativeDir(String raw) {
        String s = (raw == null || raw.trim().isEmpty()) ? "Music/SongCraft" : raw.trim().replace('\\', '/');
        while (s.startsWith("/")) s = s.substring(1);
        while (s.endsWith("/")) s = s.substring(0, s.length() - 1);
        // Reject parent traversal segments.
        String[] parts = s.split("/");
        StringBuilder out = new StringBuilder();
        for (String p : parts) {
            String trimmed = p.trim();
            if (trimmed.isEmpty() || ".".equals(trimmed) || "..".equals(trimmed)) continue;
            if (out.length() > 0) out.append('/');
            out.append(trimmed);
        }
        String result = out.toString();
        if (result.isEmpty()) return "Music/SongCraft";
        if (!result.startsWith("Music/") && !result.equals("Music") && !result.startsWith("Download/")) {
            return "Music/" + result;
        }
        return result;
    }

    @SuppressWarnings("deprecation")
    private static File legacyDir(String relativeDir) {
        return new File(Environment.getExternalStorageDirectory(), relativeDir);
    }

    private static void copy(InputStream in, OutputStream out) throws IOException {
        byte[] buf = new byte[64 * 1024];
        int n;
        while ((n = in.read(buf)) >= 0) {
            if (n > 0) out.write(buf, 0, n);
        }
        out.flush();
    }
}
