package android.graphics;
import java.util.Arrays;
public class Bitmap {
    public enum Config { ARGB_8888, RGBA_F16 }
    private final int width;
    private final int height;
    private final boolean mutable;
    private final ColorSpace space;
    private final Config config;
    public final int[] pixels;
    public int writes;
    public Bitmap(int width, int height, int color, boolean mutable, boolean srgb, Config config) {
        this.width = width;
        this.height = height;
        this.mutable = mutable;
        this.space = new ColorSpace(srgb);
        this.config = config;
        this.pixels = new int[width * height];
        Arrays.fill(pixels, color);
    }
    public boolean isRecycled() { return false; }
    public boolean isMutable() { return mutable; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public ColorSpace getColorSpace() { return space; }
    public Config getConfig() { return config; }
    public void getPixels(int[] target, int offset, int stride, int x, int y, int width, int rows) {
        System.arraycopy(pixels, y * this.width, target, offset, width * rows);
    }
    public void setPixels(int[] source, int offset, int stride, int x, int y, int width, int rows) {
        System.arraycopy(source, offset, pixels, y * this.width, width * rows);
        writes++;
    }
}
