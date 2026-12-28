package app.schweizerle.extension.beeper;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.util.Log;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Finds the full-size file of an avatar that is only known from a small screen sample.
 *
 * The app keeps avatar images as files in folders named after avatars. Each file gets a small
 * color signature; the file whose signature is closest to the sample is the avatar on screen.
 * All methods must be called from one background thread.
 */
final class AvatarLibrary {

    private static final String TAG = "SchweizerlePatches";
    private static final String FOLDER_HINT = "avatar";
    private static final int MAX_FOLDER_DEPTH = 4;
    private static final int MAX_FILES = 4000;
    private static final long MAX_FILE_BYTES = 12L * 1024 * 1024;

    private static final int GRID = 6;
    private static final int SIGNATURE_DECODE_PX = 48;
    /** A round avatar shows the centre of the image; the square inside the circle is this share. */
    private static final float VISIBLE_SHARE = 0.707f;
    /** Mean difference per color channel, 0..255, up to which two signatures count as the same picture. */
    private static final float MAX_MEAN_DIFFERENCE = 24f;
    private static final long RESCAN_INTERVAL_MS = 15_000L;

    private final Map<String, int[]> signatures = new HashMap<>();
    private final Map<String, Long> modified = new HashMap<>();
    private long lastScanMs;

    /** Returns the avatar file that matches the sample, or null if none is close enough. */
    File find(Context context, Bitmap sample) {
        int[] wanted = signature(sample, 1f);
        File best = closest(wanted);
        if (best == null && System.currentTimeMillis() - lastScanMs > RESCAN_INTERVAL_MS) {
            scan(context);
            best = closest(wanted);
        }
        return best;
    }

    /** Decodes a file so that its shorter side is at least {@code minSidePx}, if the file allows. */
    static Bitmap decode(File file, int minSidePx) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getPath(), bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return null;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 1;
        while (Math.min(bounds.outWidth, bounds.outHeight) / (options.inSampleSize * 2) >= minSidePx) {
            options.inSampleSize *= 2;
        }
        return BitmapFactory.decodeFile(file.getPath(), options);
    }

    private File closest(int[] wanted) {
        String bestPath = null;
        long bestDifference = Long.MAX_VALUE;
        for (Map.Entry<String, int[]> entry : signatures.entrySet()) {
            long difference = 0;
            int[] candidate = entry.getValue();
            for (int i = 0; i < wanted.length; i++) {
                difference += Math.abs(Color.red(wanted[i]) - Color.red(candidate[i]))
                        + Math.abs(Color.green(wanted[i]) - Color.green(candidate[i]))
                        + Math.abs(Color.blue(wanted[i]) - Color.blue(candidate[i]));
            }
            if (difference < bestDifference) {
                bestDifference = difference;
                bestPath = entry.getKey();
            }
        }
        if (bestPath == null || bestDifference / (float) (wanted.length * 3) > MAX_MEAN_DIFFERENCE) {
            return null;
        }
        return new File(bestPath);
    }

    private void scan(Context context) {
        lastScanMs = System.currentTimeMillis();
        List<File> files = new ArrayList<>();
        collect(context.getCacheDir(), 0, false, files);
        collect(context.getFilesDir(), 0, false, files);
        int added = 0;
        for (File file : files) {
            String path = file.getPath();
            Long known = modified.get(path);
            if (known != null && known == file.lastModified()) {
                continue;
            }
            modified.put(path, file.lastModified());
            Bitmap small = decode(file, SIGNATURE_DECODE_PX);
            if (small == null) {
                signatures.remove(path);
                continue;
            }
            signatures.put(path, signature(small, VISIBLE_SHARE));
            small.recycle();
            added++;
        }
        Log.i(TAG, String.format(Locale.US, "Avatar scan: %d files, %d new, %d pictures, %d ms",
                files.size(), added, signatures.size(), System.currentTimeMillis() - lastScanMs));
    }

    /** Collects files below folders whose name contains the avatar hint. */
    private static void collect(File folder, int depth, boolean inside, List<File> out) {
        File[] children = folder.listFiles();
        if (children == null) {
            return;
        }
        for (File child : children) {
            if (out.size() >= MAX_FILES) {
                return;
            }
            if (child.isDirectory()) {
                boolean hinted = inside || child.getName().toLowerCase(Locale.ROOT).contains(FOLDER_HINT);
                if (depth < MAX_FOLDER_DEPTH) {
                    collect(child, depth + 1, hinted, out);
                }
            } else if (inside && child.length() > 0 && child.length() <= MAX_FILE_BYTES) {
                out.add(child);
            }
        }
    }

    /** Average colors of a GRID x GRID raster over the central {@code share} of the bitmap. */
    private static int[] signature(Bitmap bitmap, float share) {
        int side = Math.round(Math.min(bitmap.getWidth(), bitmap.getHeight()) * share);
        int left = (bitmap.getWidth() - side) / 2;
        int top = (bitmap.getHeight() - side) / 2;
        int[] pixels = new int[side * side];
        bitmap.getPixels(pixels, 0, side, left, top, side, side);
        int[] signature = new int[GRID * GRID];
        for (int cellY = 0; cellY < GRID; cellY++) {
            for (int cellX = 0; cellX < GRID; cellX++) {
                long red = 0;
                long green = 0;
                long blue = 0;
                int count = 0;
                for (int y = cellY * side / GRID; y < (cellY + 1) * side / GRID; y++) {
                    for (int x = cellX * side / GRID; x < (cellX + 1) * side / GRID; x++) {
                        int pixel = pixels[y * side + x];
                        red += Color.red(pixel);
                        green += Color.green(pixel);
                        blue += Color.blue(pixel);
                        count++;
                    }
                }
                count = Math.max(1, count);
                signature[cellY * GRID + cellX] = Color.rgb((int) (red / count), (int) (green / count), (int) (blue / count));
            }
        }
        return signature;
    }
}
