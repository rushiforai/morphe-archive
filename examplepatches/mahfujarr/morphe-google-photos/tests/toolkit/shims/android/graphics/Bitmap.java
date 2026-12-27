package android.graphics;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Arrays;

public class Bitmap {
    public enum CompressFormat { JPEG, PNG }
    public enum Config { ARGB_8888, HARDWARE }

    private final byte[] encodedBytes;
    private final int width;
    private final int height;
    private final int[] pixels;
    private Config config = Config.ARGB_8888;
    private boolean recycled = false;

    public Bitmap(byte[] encodedBytes) {
        this.encodedBytes = encodedBytes;
        this.width = 1;
        this.height = 1;
        this.pixels = new int[]{0xFF000000};
    }

    private Bitmap(int width, int height, int[] pixels, Config config) {
        this.encodedBytes = new byte[0];
        this.width = width;
        this.height = height;
        this.pixels = pixels;
        this.config = config;
    }

    public static Bitmap createBitmap(int width, int height, Config config) {
        return new Bitmap(width, height, new int[width * height], config);
    }

    public static Bitmap createBitmap(int[] colors, int width, int height, Config config) {
        return new Bitmap(width, height, Arrays.copyOf(colors, width * height), config);
    }

    public static Bitmap createScaledBitmap(Bitmap src, int dstWidth, int dstHeight, boolean filter) {
        int[] out = new int[dstWidth * dstHeight];
        for (int y = 0; y < dstHeight; y++) {
            int sy = Math.min(src.height - 1, (y * src.height) / Math.max(1, dstHeight));
            for (int x = 0; x < dstWidth; x++) {
                int sx = Math.min(src.width - 1, (x * src.width) / Math.max(1, dstWidth));
                out[y * dstWidth + x] = src.pixels[sy * src.width + sx];
            }
        }
        return new Bitmap(dstWidth, dstHeight, out, Config.ARGB_8888);
    }

    public void getPixels(int[] dst, int offset, int stride, int x, int y, int w, int h) {
        for (int row = 0; row < h; row++) {
            System.arraycopy(pixels, (y + row) * width + x, dst, offset + row * stride, w);
        }
    }

    public Config getConfig() { return config; }
    public void setConfig(Config c) { this.config = c; }
    public Bitmap copy(Config cfg, boolean isMutable) {
        return new Bitmap(width, height, Arrays.copyOf(pixels, pixels.length), cfg);
    }
    public boolean isRecycled() { return recycled; }
    public void recycle() { recycled = true; }

    public boolean compress(CompressFormat format, int quality, OutputStream stream) {
        try {
            stream.write(encodedBytes);
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
