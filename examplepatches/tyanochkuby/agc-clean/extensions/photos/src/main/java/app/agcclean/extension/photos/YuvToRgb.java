package app.agcclean.extension.photos;

import android.media.MediaFormat;

import java.io.IOException;
import java.util.stream.IntStream;

/** Converts a decoded video picture to pixels, using the colour standard its decoder reports. */
final class YuvToRgb {

    private static final int BANDS = 4;

    private final int black;
    private final int luma;
    private final int redV;
    private final int greenU;
    private final int greenV;
    private final int blueU;

    private YuvToRgb(double kr, double kb, boolean fullRange) {
        double lumaScale = fullRange ? 1 : 255.0 / 219;
        double chromaScale = fullRange ? 1 : 255.0 / 224;
        double kg = 1 - kr - kb;
        black = fullRange ? 0 : 16;
        luma = fixed(lumaScale);
        redV = fixed(2 * (1 - kr) * chromaScale);
        greenU = fixed(2 * (1 - kb) * kb / kg * chromaScale);
        greenV = fixed(2 * (1 - kr) * kr / kg * chromaScale);
        blueU = fixed(2 * (1 - kb) * chromaScale);
    }

    static YuvToRgb of(MediaFormat format) throws IOException {
        boolean fullRange = format.getInteger(MediaFormat.KEY_COLOR_RANGE, MediaFormat.COLOR_RANGE_LIMITED) == MediaFormat.COLOR_RANGE_FULL;
        switch (format.getInteger(MediaFormat.KEY_COLOR_STANDARD, MediaFormat.COLOR_STANDARD_BT601_PAL)) {
            case MediaFormat.COLOR_STANDARD_BT709:
                return new YuvToRgb(0.2126, 0.0722, fullRange);
            case MediaFormat.COLOR_STANDARD_BT601_PAL:
            case MediaFormat.COLOR_STANDARD_BT601_NTSC:
                return new YuvToRgb(0.299, 0.114, fullRange);
            default:
                throw new IOException("Unsupported colour standard");
        }
    }

    /** Fills pixels, stored as Bitmap.copyPixelsFromBuffer expects them, with every sample-th pixel of the picture. */
    void convert(Picture picture, int sample, int width, int height, int[] pixels) {
        IntStream.range(0, BANDS).parallel().forEach(band ->
                convertRows(picture, sample, width, height * band / BANDS, height * (band + 1) / BANDS, pixels));
    }

    private void convertRows(Picture picture, int sample, int width, int from, int to, int[] pixels) {
        byte[] ys = picture.luma.bytes, us = picture.blue.bytes, vs = picture.red.bytes;
        int chromaStep = picture.blue.pixelStride;
        int left = picture.visible.left + sample / 2;
        int top = picture.visible.top + sample / 2;

        for (int row = from; row < to; row++) {
            int sourceRow = top + row * sample;
            int lumaRow = sourceRow * picture.luma.rowStride;
            int chromaRow = sourceRow / 2 * picture.blue.rowStride;
            int target = row * width;
            for (int column = 0, x = left; column < width; column++, x += sample, target++) {
                int chroma = chromaRow + x / 2 * chromaStep;
                int y = ((ys[lumaRow + x] & 0xff) - black) * luma + (1 << 15);
                int u = (us[chroma] & 0xff) - 128;
                int v = (vs[chroma] & 0xff) - 128;
                pixels[target] = 0xff000000
                        | clamp(y + blueU * u) << 16
                        | clamp(y - greenU * u - greenV * v) << 8
                        | clamp(y + redV * v);
            }
        }
    }

    private static int fixed(double value) {
        return (int) Math.round(value * (1 << 16));
    }

    private static int clamp(int fixed) {
        int value = fixed >> 16;
        return value < 0 ? 0 : Math.min(value, 255);
    }
}
