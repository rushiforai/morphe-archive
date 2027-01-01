package dev.cliplink.extension.core;

/** Protocol constants. The numbers come from research/clink_protocol_v1.md. */
public final class Limits {
    private Limits() {
    }

    public static final int PROTOCOL_VERSION = 1;
    /** Frame limit (payload bytes) before the peer is authenticated. */
    public static final int MAX_FRAME_PRE_AUTH = 4096;
    /** Frame limit (payload bytes) after authentication. */
    public static final int MAX_FRAME = 1_048_576;
    /** Maximum clip text size in UTF-8 bytes. */
    public static final int MAX_TEXT_BYTES = 131_072;
    /** Maximum encoded image size in bytes. */
    public static final long MAX_IMAGE_BYTES = 16L * 1024L * 1024L;
    public static final int MAX_IMAGE_SIDE = 16_384;
    public static final long MAX_IMAGE_PIXELS = 67_108_864L;
    public static final int MAX_IMAGE_CHUNKS = 256;
    /** Maximum image bytes in one chunk (before base64url). */
    public static final int MAX_CHUNK_BYTES = 196_608;
    /** Maximum characters of base64url data in one chunk. */
    public static final int MAX_CHUNK_DATA_CHARS = ((MAX_CHUNK_BYTES + 2) / 3) * 4;
    public static final int MAX_NAME_BYTES = 64;
    public static final int MAX_ID_CHARS = 64;
    public static final int DEVICE_ID_CHARS = 26;
    public static final int SECRET_BYTES = 16;
    public static final int NONCE_BYTES = 16;
    public static final int PROOF_BYTES = 32;
    public static final int MAX_FAILED_PAIR_ATTEMPTS = 3;

    public static final long FIRST_FRAME_TIMEOUT_MS = 10_000L;
    public static final long IDLE_TIMEOUT_MS = 90_000L;
    public static final long PING_AFTER_MS = 30_000L;
    /** A single frame write must finish in this time. */
    public static final long WRITE_STALL_MS = 30_000L;

    public static final String[] IMAGE_MIME_TYPES = {
        "image/png", "image/jpeg", "image/webp", "image/gif"
    };

    /** True when {@code mime} is one of the allowed image types. */
    public static boolean isAllowedImageMime(String mime) {
        for (String allowed : IMAGE_MIME_TYPES) {
            if (allowed.equals(mime)) {
                return true;
            }
        }
        return false;
    }
}
