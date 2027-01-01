package dev.cliplink.extension.sync;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;

/**
 * Receives one image transfer: a {@code CLIP_IMAGE_META} frame and then the {@code IMAGE_CHUNK}
 * frames (spec section 7.2).
 *
 * <p>One transfer at a time. A new meta always drops the old transfer. The buffer never grows
 * above the declared size. The class does not decode pixels. At the end it checks the hash and
 * compares the real header with the declared mime type and size.
 *
 * <p>The class is not thread-safe. Use it from the thread that reads the connection.
 */
public final class ImageAssembler {
    /** Failure codes. They match the {@code ERROR} codes of the protocol. */
    public enum Failure {
        BAD_HASH("bad_hash"),
        TOO_LARGE("too_large"),
        BAD_REQUEST("bad_request"),
        UNSUPPORTED("unsupported"),
        /** The assembler never returns this code. The glue can use it while it applies an image. */
        BUSY("busy");

        public final String code;

        Failure(String code) {
            this.code = code;
        }
    }

    /** Result of {@link #begin} and {@link #chunk}. */
    public static final class Result {
        public enum Kind { IN_PROGRESS, COMPLETE, FAILED }

        public final Kind kind;
        /** Set when {@link #kind} is FAILED. */
        public final Failure failure;
        /** Set when {@link #kind} is COMPLETE. The array holds the whole encoded image. */
        public final byte[] bytes;
        /** Set when {@link #kind} is COMPLETE. */
        public final ImageMeta meta;

        private Result(Kind kind, Failure failure, byte[] bytes, ImageMeta meta) {
            this.kind = kind;
            this.failure = failure;
            this.bytes = bytes;
            this.meta = meta;
        }

        public boolean isComplete() {
            return kind == Kind.COMPLETE;
        }

        public boolean isFailed() {
            return kind == Kind.FAILED;
        }

        static Result inProgress() {
            return new Result(Kind.IN_PROGRESS, null, null, null);
        }

        static Result failed(Failure failure) {
            return new Result(Kind.FAILED, failure, null, null);
        }

        static Result complete(byte[] bytes, ImageMeta meta) {
            return new Result(Kind.COMPLETE, null, bytes, meta);
        }
    }

    private ImageMeta meta;
    private byte[] buffer;
    private int filled;
    private int nextIndex;

    public boolean isActive() {
        return meta != null;
    }

    /** Bytes held by the buffer now. It never exceeds the declared size. For tests and limits. */
    public int bufferCapacity() {
        return buffer == null ? 0 : buffer.length;
    }

    /** Drops the active transfer, if any. Call it when the connection closes. */
    public void reset() {
        meta = null;
        buffer = null;
        filled = 0;
        nextIndex = 0;
    }

    /** Starts a transfer. Any older transfer is dropped first. */
    public Result begin(ImageMeta newMeta) {
        reset();
        if (newMeta == null) {
            return Result.failed(Failure.BAD_REQUEST);
        }
        if (!TextClip.isValidClipId(newMeta.id)
                || !TextClip.isValidDeviceId(newMeta.origin)
                || !Hashes.isValidHash(newMeta.hash)
                || newMeta.ts < 0) {
            return Result.failed(Failure.BAD_REQUEST);
        }
        if (!ImageLimits.isAllowedMime(newMeta.mime)) {
            return Result.failed(Failure.UNSUPPORTED);
        }
        if (newMeta.size <= 0) {
            return Result.failed(Failure.BAD_REQUEST);
        }
        if (newMeta.size > ImageLimits.MAX_IMAGE_BYTES) {
            return Result.failed(Failure.TOO_LARGE);
        }
        if (newMeta.width < ImageLimits.MIN_SIDE || newMeta.height < ImageLimits.MIN_SIDE) {
            return Result.failed(Failure.BAD_REQUEST);
        }
        if (!ImageLimits.isValidDimensions(newMeta.width, newMeta.height)) {
            return Result.failed(Failure.TOO_LARGE);
        }
        if (newMeta.chunks < ImageLimits.MIN_CHUNKS || newMeta.chunks > ImageLimits.MAX_CHUNKS) {
            return Result.failed(Failure.BAD_REQUEST);
        }
        // The declared chunk count must fit the declared size.
        long minChunks = ChunkSplitter.chunkCount(newMeta.size);
        if (newMeta.chunks < minChunks || newMeta.chunks > newMeta.size) {
            return Result.failed(Failure.BAD_REQUEST);
        }
        meta = newMeta;
        buffer = new byte[(int) Math.min(newMeta.size, ImageLimits.MAX_CHUNK_BYTES)];
        filled = 0;
        nextIndex = 0;
        return Result.inProgress();
    }

    /** Adds one chunk. On any failure the transfer is dropped. */
    public Result chunk(String id, int index, String dataB64u) {
        if (meta == null) {
            return Result.failed(Failure.BAD_REQUEST);
        }
        Result failure = checkChunk(id, index, dataB64u);
        if (failure != null) {
            reset();
            return failure;
        }
        byte[] part = decode(dataB64u);
        if (part == null || part.length == 0 || part.length > ImageLimits.MAX_CHUNK_BYTES) {
            reset();
            return Result.failed(Failure.BAD_REQUEST);
        }
        // Check the running total BEFORE the copy. Memory never exceeds the declared size.
        if ((long) filled + part.length > meta.size) {
            reset();
            return Result.failed(Failure.BAD_REQUEST);
        }
        ensureCapacity(filled + part.length);
        System.arraycopy(part, 0, buffer, filled, part.length);
        filled += part.length;
        nextIndex++;
        if (nextIndex < meta.chunks) {
            return Result.inProgress();
        }
        return finish();
    }

    private Result checkChunk(String id, int index, String dataB64u) {
        if (id == null || !id.equals(meta.id)) {
            return Result.failed(Failure.BAD_REQUEST);
        }
        if (index != nextIndex) {
            return Result.failed(Failure.BAD_REQUEST); // Gap, repeat, or a chunk after the end.
        }
        if (dataB64u == null || dataB64u.isEmpty()
                || dataB64u.length() > ImageLimits.MAX_CHUNK_CHARS) {
            return Result.failed(Failure.BAD_REQUEST);
        }
        return null;
    }

    private Result finish() {
        ImageMeta done = meta;
        byte[] bytes = buffer;
        int length = filled;
        reset();
        if (length != done.size) {
            return Result.failed(Failure.BAD_REQUEST);
        }
        MessageDigest digest = Hashes.newSha256();
        digest.update(bytes, 0, length);
        String actual = Hashes.toHex(digest.digest());
        if (!equalHex(actual, done.hash)) {
            return Result.failed(Failure.BAD_HASH);
        }
        ImageHeader header;
        try {
            header = ImageHeader.parse(bytes, length);
        } catch (ImageHeader.FormatException e) {
            return Result.failed(Failure.UNSUPPORTED);
        }
        if (!header.mime.equals(done.mime)
                || header.width != done.width
                || header.height != done.height) {
            return Result.failed(Failure.BAD_REQUEST);
        }
        return Result.complete(length == bytes.length ? bytes : Arrays.copyOf(bytes, length), done);
    }

    private void ensureCapacity(int needed) {
        if (needed <= buffer.length) {
            return;
        }
        long grown = Math.max((long) buffer.length * 2L, needed);
        int newSize = (int) Math.min(grown, meta.size);
        buffer = Arrays.copyOf(buffer, newSize);
    }

    private static byte[] decode(String dataB64u) {
        try {
            return Base64.getUrlDecoder().decode(dataB64u);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** Constant-time comparison of two hex strings. */
    private static boolean equalHex(String a, String b) {
        return MessageDigest.isEqual(
                a.getBytes(StandardCharsets.US_ASCII),
                b.getBytes(StandardCharsets.US_ASCII));
    }
}
