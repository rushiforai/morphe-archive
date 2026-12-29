package app.agcclean.extension.heic;

import java.nio.ByteBuffer;

/** Room for one photo as the video encoder takes it: brightness, then blue and red differences at half size. Rows have no gaps. */
final class YuvPhoto {
    int width, height;
    private ByteBuffer pixels;

    void resize(int width, int height) {
        this.width = width;
        this.height = height;
        int size = width * height * 3 / 2;
        if (pixels == null || pixels.capacity() != size) pixels = ByteBuffer.allocateDirect(size);
    }

    void freeMemory() { pixels = null; }

    ByteBuffer luma() { return part(0, width * height); }

    ByteBuffer chroma() { return part(width * height, width * height / 2); }

    private ByteBuffer part(int start, int length) {
        ByteBuffer part = pixels.duplicate();
        part.position(start).limit(start + length);
        return part.slice();
    }
}
