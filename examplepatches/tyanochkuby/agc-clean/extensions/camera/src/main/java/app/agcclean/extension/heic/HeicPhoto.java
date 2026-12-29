package app.agcclean.extension.heic;

import static com.google.googlex.gcam.GcamModuleJNI.*;

import android.content.ContentResolver;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.util.Log;
import com.google.googlex.gcam.imageio.JpgHelper;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.ByteBuffer;

/** Saves photos as HEIC with the phone's video encoder. The app calls `encode` instead of its JPEG encoder and `publish` before a photo shows up in the gallery. */
public final class HeicPhoto {
    static final String TAG = "heicphoto";
    /** The stand-in is this many times smaller per side. */
    private static final int REDUCTION = 4;

    private static final BackgroundEncoder encoder = new BackgroundEncoder();

    /**
     * Takes and returns the same as the app's JPEG encoder, but the JPEG is a stand-in with a ticket for the photo behind it.
     * The photo is compressed while the app already works on the next one. Falls back to a normal JPEG.
     */
    public static byte[] encode(long view, long options, int rotation, float a, float b, float c, int d) {
        RgbView photo = new RgbView(view);
        if (photo.isPlainRgb() && photo.width % 2 == 0 && photo.height % 2 == 0) {
            long small = new_InterleavedImageU8__SWIG_1(photo.width / REDUCTION, photo.height / REDUCTION, 3), smallView = InterleavedImageU8_read_view(small, null);
            try {
                return encode(photo, new RgbView(smallView), options, rotation, a, b, c, d);
            } catch (Exception | LinkageError e) {
                Log.w(TAG, "saving as JPEG", e);
            } finally {
                delete_InterleavedReadViewU8(smallView);
                delete_InterleavedImageU8(small);
            }
        }
        return JpgHelper.encodeRgbToJpegAsByteArrayImpl(view, options, rotation, a, b, c, d);
    }

    private static byte[] encode(RgbView photo, RgbView small, long options, int rotation, float a, float b, float c, int d) throws Exception {
        long start = System.nanoTime();
        YuvPhoto pixels = encoder.emptyPhoto(photo.width, photo.height);
        long waited = System.nanoTime();
        byte[] jpeg;
        try {
            split(photo.pixels, photo.rowStride, photo.width, photo.height, pixels.luma(), photo.width, pixels.chroma(), photo.width, small.pixels, small.rowStride);
            jpeg = JpgHelper.encodeRgbToJpegAsByteArrayImpl(small.view, options, rotation, a, b, c, d);
        } catch (RuntimeException | LinkageError e) {
            encoder.giveBack(pixels);
            throw e;
        }
        byte[] standIn = HeicFile.standIn(jpeg, photo.width, photo.height, encoder.compress(pixels));
        Log.i(TAG, "handed over " + photo.width + "x" + photo.height + ", waited " + ms(start, waited) + ", split and stand-in " + ms(waited, System.nanoTime()) + " ms");
        return standIn;
    }

    /** Turns a finished stand-in into a HEIC file. Returns the name to publish it under, which stays the same for other files. */
    public static String publish(ContentResolver files, Uri uri, String name) {
        if (!name.endsWith(".jpg")) return name;
        long start = System.nanoTime();
        try (ParcelFileDescriptor file = files.openFileDescriptor(uri, "rw")) {
            ByteBuffer content = ByteBuffer.allocate((int) file.getStatSize());
            var in = new FileInputStream(file.getFileDescriptor()).getChannel();
            while (content.hasRemaining() && in.read(content, content.position()) > 0) { }
            byte[] heic = HeicFile.convert(content.array(), encoder::result);
            if (heic == null) return name;
            var out = new FileOutputStream(file.getFileDescriptor()).getChannel();
            ByteBuffer rest = ByteBuffer.wrap(heic);
            while (rest.hasRemaining()) out.write(rest, rest.position());
            out.truncate(heic.length);
            Log.i(TAG, "published " + heic.length / 1000 + " kB in " + ms(start, System.nanoTime()) + " ms");
            return name.substring(0, name.length() - 3) + "heic";
        } catch (Exception e) {
            Log.e(TAG, "publishing failed, the file stays a small JPEG", e);
            return name;
        }
    }

    public static boolean isHeic(String name) { return name.endsWith(".heic"); }

    static long ms(long from, long to) { return (to - from) / 1_000_000; }

    /** Writes an RGB image as brightness and half-size colour, and a smaller copy of it. In libgpusteps.so. */
    private static native void split(long rgb, int rowStride, int width, int height, ByteBuffer luma, int lumaStride, ByteBuffer chroma, int chromaStride, long small, int smallStride);
}
