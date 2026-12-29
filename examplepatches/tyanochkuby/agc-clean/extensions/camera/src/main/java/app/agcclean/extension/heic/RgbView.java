package app.agcclean.extension.heic;

import static com.google.googlex.gcam.GcamModuleJNI.*;

/** The camera library's view of an RGB image, by address. */
final class RgbView {
    final long view, pixels;
    final int width, height, pixelStride, rowStride;
    private final int channels, channelStride;

    RgbView(long view) {
        this.view = view;
        pixels = InterleavedReadViewU8_data(view, null);
        width = InterleavedReadViewU8_width(view, null);
        height = InterleavedReadViewU8_height(view, null);
        channels = InterleavedReadViewU8_channels(view, null);
        channelStride = InterleavedReadViewU8_c_stride(view, null);
        pixelStride = InterleavedReadViewU8_x_stride(view, null);
        rowStride = InterleavedReadViewU8_y_stride(view, null);
    }

    boolean isPlainRgb() { return pixels != 0 && channels == 3 && channelStride == 1 && pixelStride == 3; }
}
