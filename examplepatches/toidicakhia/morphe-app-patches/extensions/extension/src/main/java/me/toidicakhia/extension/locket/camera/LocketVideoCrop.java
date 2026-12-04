package me.toidicakhia.extension.locket.camera;

import android.media.MediaMetadataRetriever;
import android.net.Uri;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;

/**
 * Bypasses Media3's crop encoder when the crop is already the identity.
 *
 * <p>{@code VideoTransformer.cropVideo(uri, width, height, promise)} applies a
 * square Presentation effect and lets Transformer decode and re-encode the
 * file. When the recorded video already has exactly the requested displayed
 * size, that effect is a no-op, so copying the file preserves the same output
 * without the decode/encode pass.
 */
@SuppressWarnings("unused")
public final class LocketVideoCrop {

    private static final int BUFFER_SIZE = 64 * 1024;

    private LocketVideoCrop() {
    }

    /**
     * Copies {@code uriString} to {@code output} and resolves {@code promise}
     * when the video already matches the target size. Returns false when the
     * stock Transformer path must run, including every failure while reading
     * metadata or copying the file.
     */
    public static boolean copyIfIdentity(
            String uriString,
            File output,
            int targetWidth,
            int targetHeight,
            Object promise
    ) {
        if (uriString == null || output == null || promise == null ||
                targetWidth <= 0 || targetHeight <= 0) {
            return false;
        }

        File source = sourceFile(uriString);
        if (source == null || !source.isFile() || !source.canRead()) {
            return false;
        }

        MediaMetadataRetriever metadata = new MediaMetadataRetriever();
        int width;
        int height;
        long durationMs;
        try {
            metadata.setDataSource(source.getAbsolutePath());
            width = parseDimension(metadata.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH));
            height = parseDimension(metadata.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT));
            int rotation = parseDimension(metadata.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION));
            if (rotation == 90 || rotation == 270) {
                int swapped = width;
                width = height;
                height = swapped;
            }
            durationMs = parseDuration(metadata.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_DURATION));
        } catch (Throwable ignored) {
            return false;
        } finally {
            releaseQuietly(metadata);
        }

        if (width != targetWidth || height != targetHeight) {
            return false;
        }

        try {
            copy(source, output);
        } catch (Throwable ignored) {
            deleteQuietly(output);
            return false;
        }

        try {
            Object result = createResult(output.getAbsolutePath(), durationMs);
            Method resolve = promise.getClass().getMethod("resolve", Object.class);
            resolve.invoke(promise, result);
        } catch (Throwable ignored) {
            deleteQuietly(output);
            return false;
        }
        return true;
    }

    private static File sourceFile(String uriString) {
        try {
            Uri uri = Uri.parse(uriString);
            String scheme = uri.getScheme();
            if (scheme == null || scheme.isEmpty() || "file".equalsIgnoreCase(scheme)) {
                String path = uri.getPath();
                return path == null || path.isEmpty() ? null : new File(path);
            }
        } catch (Throwable ignored) {
            // Not a local file URI.
        }
        return null;
    }

    private static int parseDimension(String value) {
        try {
            return value == null ? 0 : Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static long parseDuration(String value) {
        try {
            return value == null ? 0L : Long.parseLong(value);
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }

    private static void copy(File source, File output) throws Exception {
        try (InputStream input = new FileInputStream(source);
             OutputStream destination = new FileOutputStream(output)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int length;
            while ((length = input.read(buffer)) != -1) {
                destination.write(buffer, 0, length);
            }
            destination.flush();
        }
    }

    /**
     * Builds a React Native WritableNativeMap through reflection so this
     * extension does not need a compile-time dependency on React Native.
     */
    private static Object createResult(String path, long durationMs) throws Exception {
        Class<?> arguments = Class.forName("com.facebook.react.bridge.Arguments");
        Object map = arguments.getMethod("createMap").invoke(null);
        map.getClass().getMethod("putString", String.class, String.class)
                .invoke(map, "path", path);
        map.getClass().getMethod("putDouble", String.class, double.class)
                .invoke(map, "durationMs", (double) durationMs);
        return map;
    }

    private static void releaseQuietly(MediaMetadataRetriever metadata) {
        try {
            metadata.release();
        } catch (Throwable ignored) {
            // Nothing to release.
        }
    }

    private static void deleteQuietly(File file) {
        try {
            file.delete();
        } catch (Throwable ignored) {
            // Best effort.
        }
    }
}
