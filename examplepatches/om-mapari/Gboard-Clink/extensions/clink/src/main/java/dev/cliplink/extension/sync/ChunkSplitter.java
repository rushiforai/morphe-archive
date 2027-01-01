package dev.cliplink.extension.sync;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/** Splits image bytes into chunks of at most 192 KiB and encodes each chunk as B64U. */
public final class ChunkSplitter {
    private ChunkSplitter() {
    }

    /** Number of chunks for {@code size} bytes. Zero bytes need zero chunks (not a valid image). */
    public static int chunkCount(long size) {
        if (size <= 0) {
            return 0;
        }
        return (int) ((size + ImageLimits.MAX_CHUNK_BYTES - 1) / ImageLimits.MAX_CHUNK_BYTES);
    }

    /** The B64U text of chunk {@code index}. */
    public static String chunkB64u(byte[] image, int index) {
        int count = chunkCount(image.length);
        if (index < 0 || index >= count) {
            throw new IllegalArgumentException("chunk index out of range");
        }
        int start = index * ImageLimits.MAX_CHUNK_BYTES;
        int end = Math.min(image.length, start + ImageLimits.MAX_CHUNK_BYTES);
        byte[] part = new byte[end - start];
        System.arraycopy(image, start, part, 0, part.length);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(part);
    }

    /** All chunks as B64U text. Uses memory for the whole list. Prefer {@link #chunkB64u}. */
    public static List<String> splitB64u(byte[] image) {
        int count = chunkCount(image.length);
        List<String> result = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            result.add(chunkB64u(image, i));
        }
        return result;
    }
}
