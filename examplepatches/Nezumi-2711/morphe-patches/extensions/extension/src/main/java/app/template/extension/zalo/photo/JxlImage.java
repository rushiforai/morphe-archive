package app.template.extension.zalo.photo;

import android.graphics.Bitmap;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;

/**
 * JPEG XL, which Android cannot open, read with Zalo's bundled native decoder.
 *
 * <p>Reflection is pinned to 26.12.01 ({@code zmedia.zjxl} moved to {@code zimage}): e(path, Options) = read info,
 * d(handle) = error code (0 ok), c(path, sample, bitmap) = decode into a bitmap of size / sample.
 */
public final class JxlImage {
    private JxlImage() { }

    private static final String DECODER = "com.zing.zalo.zimage.ZJXLDecoder";
    /** As Save Media uses for photos of a post. */
    private static final int JPEG_QUALITY = 95;

    /** Bare codestream FF 0A, or the container 00 00 00 0C 'JXL ' 0D 0A 87 0A. */
    public static boolean matches(byte[] head) {
        if (head.length >= 2 && (head[0] & 0xFF) == 0xFF && head[1] == 0x0A) return true;
        return head.length >= 8 && head[0] == 0 && head[1] == 0 && head[2] == 0 && head[3] == 0x0C
            && head[4] == 'J' && head[5] == 'X' && head[6] == 'L' && head[7] == ' ';
    }

    public static boolean matches(File file) throws IOException {
        byte[] head = new byte[8];
        try (InputStream in = new FileInputStream(file)) {
            return in.read(head) >= 2 && matches(head);
        }
    }

    /** Full size when {@code size} is 0, else shrunk while the shorter side stays at least {@code size} pixels. */
    public static Bitmap decode(File file, int size) throws IOException {
        try {
            ClassLoader loader = JxlImage.class.getClassLoader();
            Class<?> decoder = Class.forName(DECODER, true, loader);
            Class<?> optionsClass = Class.forName(DECODER + "$Options", true, loader);
            Method info = decoder.getMethod("e", String.class, optionsClass);
            Method error = decoder.getMethod("d", double.class);
            Method decode = decoder.getMethod("c", String.class, int.class, Bitmap.class);
            String path = file.getAbsolutePath();

            Object options = optionsClass.getDeclaredConstructor().newInstance();
            int code = (Integer) error.invoke(null, info.invoke(null, path, options));
            int width = optionsClass.getField("bmPreviewWidth").getInt(options);
            int height = optionsClass.getField("bmPreviewHeight").getInt(options);
            if (code != 0 || width <= 0 || height <= 0) {
                throw new IOException("JXL info failed: code=" + code + ", size=" + width + "x" + height);
            }
            int sample = sample(width, height, size);
            // bmOrientation is not applied, as in the app.
            Bitmap bitmap = Bitmap.createBitmap(width / sample, height / sample, Bitmap.Config.ARGB_8888);
            code = (Integer) error.invoke(null, decode.invoke(null, path, sample, bitmap));
            if (code != 0) {
                bitmap.recycle();
                throw new IOException("JXL decode failed: code=" + code);
            }
            return bitmap;
        } catch (ReflectiveOperationException | LinkageError failure) {
            throw new IOException("JXL decoder unavailable", failure);
        }
    }

    static int sample(int width, int height, int size) {
        int sample = 1;
        while (size > 0 && Math.min(width, height) / (sample * 2) >= size) sample *= 2;
        return sample;
    }

    public static void writeJpeg(Bitmap bitmap, OutputStream out) throws IOException {
        if (!bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)) throw new IOException("JPEG encode failed");
    }

    /** Writes the picture in {@code file} to {@code target} as a full-size JPEG. */
    public static void toJpeg(File file, File target) throws IOException {
        Bitmap bitmap = decode(file, 0);
        try (OutputStream out = new FileOutputStream(target)) {
            writeJpeg(bitmap, out);
        } finally {
            bitmap.recycle();
        }
    }
}
