package dev.cliplink.extension.sync;

/**
 * Fields of a {@code CLIP_IMAGE_META} frame. The class holds plain values and checks nothing.
 * {@link ImageAssembler} checks them.
 */
public final class ImageMeta {
    public final String id;
    public final String origin;
    public final String hash;
    public final long ts;
    public final String mime;
    public final long size;
    public final int width;
    public final int height;
    public final int chunks;

    public ImageMeta(String id, String origin, String hash, long ts, String mime, long size,
            int width, int height, int chunks) {
        this.id = id;
        this.origin = origin;
        this.hash = hash;
        this.ts = ts;
        this.mime = mime;
        this.size = size;
        this.width = width;
        this.height = height;
        this.chunks = chunks;
    }
}
