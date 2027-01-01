package dev.cliplink.extension.sync;

/**
 * Prepares an encoded image for sending.
 *
 * <p>{@link #prepare} reads the real mime type and size from the image header, checks all limits,
 * and builds the {@link ImageMeta}. Then call {@link Prepared#chunk} for each index in order.
 */
public final class ImageSender {
    private ImageSender() {
    }

    /** The sender cannot send this image. The text is for the user and holds no image data. */
    public static final class RejectedException extends Exception {
        private static final long serialVersionUID = 1L;

        public RejectedException(String message) {
            super(message);
        }
    }

    public static final class Prepared {
        public final ImageMeta meta;
        private final byte[] image;

        private Prepared(ImageMeta meta, byte[] image) {
            this.meta = meta;
            this.image = image;
        }

        /** B64U text of one chunk. Call with index 0 to {@code meta.chunks - 1}. */
        public String chunk(int index) {
            return ChunkSplitter.chunkB64u(image, index);
        }
    }

    public static Prepared prepare(byte[] encoded, String clipId, String originDeviceId, long tsMs)
            throws RejectedException {
        if (encoded == null || encoded.length == 0) {
            throw new RejectedException("The image is empty.");
        }
        if (encoded.length > ImageLimits.MAX_IMAGE_BYTES) {
            throw new RejectedException("The image is larger than 16 MiB.");
        }
        if (!TextClip.isValidClipId(clipId)) {
            throw new RejectedException("Bad clip id.");
        }
        if (!TextClip.isValidDeviceId(originDeviceId)) {
            throw new RejectedException("Bad origin device id.");
        }
        ImageHeader header;
        try {
            header = ImageHeader.parse(encoded);
        } catch (ImageHeader.FormatException e) {
            throw new RejectedException("The image format is not supported.");
        }
        ImageMeta meta = new ImageMeta(
                clipId,
                originDeviceId,
                Hashes.sha256Hex(encoded),
                tsMs,
                header.mime,
                encoded.length,
                header.width,
                header.height,
                ChunkSplitter.chunkCount(encoded.length));
        return new Prepared(meta, encoded);
    }
}
