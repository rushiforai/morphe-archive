package app.agcclean.extension.photos;

import android.graphics.ImageFormat;
import android.graphics.Rect;
import android.media.Image;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.stream.IntStream;

/** A decoded photo in the video decoder's own colours, copied so that the decoder can be released. */
final class Picture {

    final Plane luma;
    final Plane blue;
    final Plane red;
    final Rect visible;
    final YuvToRgb colors;

    Picture(Image image, YuvToRgb colors) throws IOException {
        if (image == null || image.getFormat() != ImageFormat.YUV_420_888) throw new IOException("Unexpected picture format");
        Image.Plane[] source = image.getPlanes();
        Plane[] planes = new Plane[source.length];
        IntStream.range(0, source.length).parallel().forEach(i -> planes[i] = new Plane(source[i]));
        luma = planes[0];
        blue = planes[1];
        red = planes[2];
        visible = new Rect(image.getCropRect());
        this.colors = colors;
    }

    static final class Plane {
        final byte[] bytes;
        final int rowStride;
        final int pixelStride;

        private Plane(Image.Plane plane) {
            ByteBuffer source = plane.getBuffer().duplicate();
            bytes = new byte[source.remaining()];
            source.get(bytes);
            rowStride = plane.getRowStride();
            pixelStride = plane.getPixelStride();
        }
    }
}
