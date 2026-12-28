package dev.coloros17.gboard.extension.stickers;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import java.io.*;
import java.util.Arrays;
import java.util.Comparator;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class StickerStore {
    static final ExecutorService IO = Executors.newSingleThreadExecutor();
    static final Handler MAIN = new Handler(Looper.getMainLooper());

    static File[] list(Context context) {
        File[] files = StickerProvider.directory(context).listFiles(
                file -> StickerProvider.NAME.matcher(file.getName()).matches() && file.isFile());
        if (files == null) return new File[0];
        Arrays.sort(files, Comparator.comparingLong(File::lastModified).reversed());
        return files;
    }

    // Snapshot each selection once. Never follow a different stream on the second decode.
    static boolean add(Context context, Uri uri) {
        Bitmap image = load(context,uri);
        if (image == null) return false;
        try {
            return save(context,image);
        } finally {
            image.recycle();
        }
    }

    private static Bitmap load(Context context, Uri uri) {
        if (uri == null || !"content".equals(uri.getScheme())
                || (context.getPackageName() + ".aqua.stickers").equals(uri.getAuthority())) return null;
        File source = null;
        try {
            source = File.createTempFile("import", ".tmp", context.getCacheDir());
            try (InputStream input = context.getContentResolver().openInputStream(uri);
                 OutputStream dest = new FileOutputStream(source)) {
                if (input == null) return null;
                byte[] buffer = new byte[16384];
                int total = 0;
                for (int n; (n = input.read(buffer)) != -1;) {
                    if ((total += n) > 20 * 1024 * 1024) return null;
                    dest.write(buffer, 0, n);
                }
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(source.getPath(), options);
            int longest = Math.max(options.outWidth, options.outHeight);
            if (options.outWidth < 1 || options.outHeight < 1 || longest > 16384) return null;
            options.inJustDecodeBounds = false;
            options.inSampleSize = 1;
            while (longest / options.inSampleSize > 1024) options.inSampleSize *= 2;
            Bitmap image = BitmapFactory.decodeFile(source.getPath(), options);
            if (image == null) return null;
            int orientation = 1;
            try {
                orientation = new android.media.ExifInterface(source).getAttributeInt(
                        android.media.ExifInterface.TAG_ORIENTATION, 1);
            } catch (IOException ignored) { /* PNG/WebP without EXIF */ }
            android.graphics.Matrix rotate = new android.graphics.Matrix();
            if (orientation == 2 || orientation == 4 || orientation == 5 || orientation == 7)
                rotate.postScale(-1, 1);
            if (orientation == 3 || orientation == 4) rotate.postRotate(180);
            if (orientation == 5 || orientation == 8) rotate.postRotate(-90);
            if (orientation == 6 || orientation == 7) rotate.postRotate(90);
            if (!rotate.isIdentity())
                image = Bitmap.createBitmap(image, 0, 0, image.getWidth(), image.getHeight(), rotate, true);
            int w = image.getWidth(), h = image.getHeight();
            float scale = Math.min(1f, 512f / Math.max(w, h));
            Bitmap resized = Bitmap.createScaledBitmap(image, Math.max(1, Math.round(w * scale)),
                    Math.max(1, Math.round(h * scale)), true);
            return resized;
        } catch (IOException | RuntimeException ignored) {
            return null;
        } finally {
            if (source != null) source.delete();
        }
    }

    private static boolean save(Context context, Bitmap image) {
        File output = null;
        try {
            File dir = StickerProvider.directory(context);
            if (!dir.isDirectory() && !dir.mkdirs()) return false;
            output = File.createTempFile("sticker", ".tmp", dir);
            try (OutputStream dest = new FileOutputStream(output)) {
                if (!image.compress(Bitmap.CompressFormat.PNG, 100, dest)) return false;
            }
            boolean saved = output.renameTo(new File(dir, UUID.randomUUID().toString().replace("-", "") + ".png"));
            if (saved) dev.coloros17.gboard.extension.settings.AutoBackup.changed(context, 2);
            return saved;
        } catch (IOException | RuntimeException ignored) {
            return false;
        } finally {
            if (output != null) output.delete();
        }
    }
}
