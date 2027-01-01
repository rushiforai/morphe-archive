package dev.cliplink.extension.sync;

/** Image limits from the protocol spec, section 7.2. */
public final class ImageLimits {
    /** Largest encoded image: 16 MiB. */
    public static final int MAX_IMAGE_BYTES = 16 * 1024 * 1024;
    public static final int MIN_SIDE = 1;
    public static final int MAX_SIDE = 16384;
    /** Largest pixel count: 64 Mpixel. */
    public static final long MAX_PIXELS = 67108864L;
    public static final int MIN_CHUNKS = 1;
    public static final int MAX_CHUNKS = 256;
    /** Largest chunk before B64U encoding: 192 KiB. */
    public static final int MAX_CHUNK_BYTES = 192 * 1024;
    /** Largest B64U text of one chunk. */
    public static final int MAX_CHUNK_CHARS = 262144;

    public static final String MIME_PNG = "image/png";
    public static final String MIME_JPEG = "image/jpeg";
    public static final String MIME_WEBP = "image/webp";
    public static final String MIME_GIF = "image/gif";

    private ImageLimits() {
    }

    public static boolean isAllowedMime(String mime) {
        return MIME_PNG.equals(mime) || MIME_JPEG.equals(mime)
                || MIME_WEBP.equals(mime) || MIME_GIF.equals(mime);
    }

    public static boolean isValidDimensions(long width, long height) {
        return width >= MIN_SIDE && width <= MAX_SIDE
                && height >= MIN_SIDE && height <= MAX_SIDE
                && width * height <= MAX_PIXELS;
    }
}
