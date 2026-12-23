package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Image picker and cache copy helper used by the signup avatar and banner steps.
 */
final class SignupMediaPicker {

    interface Listener {
        void onPicked(File file);

        void onError(boolean tooLarge);
    }

    static final int REQUEST_AVATAR = 7101;
    static final int REQUEST_BANNER = 7102;

    private static final String AVATAR_PREFIX = "f4t_signup_avatar_";
    private static final String BANNER_PREFIX = "f4t_signup_banner_";
    private static final long MAX_IMAGE_BYTES = 5L * 1024L * 1024L;
    private static final long MAX_RAW_INPUT_BYTES = 24L * 1024L * 1024L;
    private static final int MAX_AVATAR_DIM = 1024;
    private static final int MAX_BANNER_DIM = 1500;
    private static final int[] JPEG_QUALITIES = {90, 80, 70, 60, 50};
    private static final int COPY_OK = 0;
    private static final int COPY_TOO_LARGE = 1;
    private static final int COPY_FAILED = 2;

    private final Activity activity;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private Listener pendingListener;
    private boolean pendingAvatar;
    private File lastAvatarFile;
    private File lastBannerFile;
    private volatile boolean destroyed;

    SignupMediaPicker(Activity activity) {
        this.activity = activity;
    }

    void pickAvatar(Listener listener) {
        pick(REQUEST_AVATAR, true, listener);
    }

    void pickBanner(Listener listener) {
        pick(REQUEST_BANNER, false, listener);
    }

    private void pick(final int requestCode, final boolean avatar, final Listener listener) {
        if (destroyed) return;
        if (activity == null) {
            postError(listener, false);
            return;
        }
        // Replace any previous pending request.
        pendingListener = listener;
        pendingAvatar = avatar;
        try {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivityForResult(intent, requestCode);
        } catch (Throwable ignored) {
            if (pendingListener == listener) {
                pendingListener = null;
                pendingAvatar = false;
            }
            postError(listener, false);
        }
    }

    boolean onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != REQUEST_AVATAR && requestCode != REQUEST_BANNER) return false;
        final Listener listener = pendingListener;
        final boolean avatar = pendingAvatar;
        pendingListener = null;
        pendingAvatar = false;
        if (resultCode != Activity.RESULT_OK) return true;
        if (listener == null || destroyed) return true;
        if (data == null) {
            postError(listener, false);
            return true;
        }
        final Uri uri = data.getData();
        if (uri == null) {
            postError(listener, false);
            return true;
        }
        startCopy(avatar, uri, listener);
        return true;
    }

    void destroy() {
        destroyed = true;
        pendingListener = null;
        pendingAvatar = false;
        deleteQuietly(lastAvatarFile);
        deleteQuietly(lastBannerFile);
        lastAvatarFile = null;
        lastBannerFile = null;
        try {
            if (activity != null) {
                File cacheDir = activity.getCacheDir();
                cleanupTempFiles(cacheDir, AVATAR_PREFIX, null);
                cleanupTempFiles(cacheDir, BANNER_PREFIX, null);
            }
        } catch (Throwable ignored) {
        }
        try {
            mainHandler.removeCallbacksAndMessages(null);
        } catch (Throwable ignored) {
        }
        try {
            executor.shutdownNow();
        } catch (Throwable ignored) {
        }
    }

    private void startCopy(final boolean avatar, final Uri uri, final Listener listener) {
        final File cacheDir;
        final File dest;
        final String prefix = avatar ? AVATAR_PREFIX : BANNER_PREFIX;
        try {
            cacheDir = activity.getCacheDir();
            if (cacheDir == null) {
                postError(listener, false);
                return;
            }
            dest = new File(cacheDir, prefix + System.currentTimeMillis() + ".jpg");
        } catch (Throwable ignored) {
            postError(listener, false);
            return;
        }
        try {
            executor.execute(new Runnable() {
                @Override
                public void run() {
                    final int result = copyImageToFile(uri, dest, avatar);
                    if (result == COPY_OK) {
                        cleanupTempFiles(cacheDir, prefix, dest);
                    }
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (destroyed) {
                                deleteQuietly(dest);
                                return;
                            }
                            if (result == COPY_OK) {
                                if (avatar) {
                                    if (lastAvatarFile != null && !lastAvatarFile.equals(dest)) {
                                        deleteQuietly(lastAvatarFile);
                                    }
                                    lastAvatarFile = dest;
                                } else {
                                    if (lastBannerFile != null && !lastBannerFile.equals(dest)) {
                                        deleteQuietly(lastBannerFile);
                                    }
                                    lastBannerFile = dest;
                                }
                                listener.onPicked(dest);
                            } else {
                                listener.onError(result == COPY_TOO_LARGE);
                            }
                        }
                    });
                }
            });
        } catch (Throwable ignored) {
            postError(listener, false);
        }
    }

    private int copyImageToFile(Uri uri, File dest, boolean avatar) {
        File raw = new File(dest.getParentFile(), dest.getName() + ".raw");
        InputStream in = null;
        FileOutputStream out = null;
        boolean tooLarge = false;
        long total = 0L;
        try {
            in = activity.getContentResolver().openInputStream(uri);
            if (in == null) return COPY_FAILED;
            out = new FileOutputStream(raw);
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                total += read;
                if (total > MAX_RAW_INPUT_BYTES) {
                    tooLarge = true;
                    break;
                }
                out.write(buffer, 0, read);
            }
            out.flush();
        } catch (Throwable ignored) {
            deleteQuietly(raw);
            return COPY_FAILED;
        } finally {
            closeQuietly(out);
            closeQuietly(in);
        }

        if (tooLarge) {
            deleteQuietly(raw);
            return COPY_TOO_LARGE;
        }
        if (total <= 0L || !raw.isFile() || raw.length() <= 0L) {
            deleteQuietly(raw);
            return COPY_FAILED;
        }

        try {
            int maxDim = avatar ? MAX_AVATAR_DIM : MAX_BANNER_DIM;
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(raw.getAbsolutePath(), bounds);
            int width = bounds.outWidth;
            int height = bounds.outHeight;
            boolean isJpeg = isJpegFile(raw, bounds.outMimeType);

            if (isJpeg && raw.length() <= MAX_IMAGE_BYTES
                    && width > 0 && height > 0 && Math.max(width, height) <= maxDim) {
                if (raw.renameTo(dest) && dest.isFile() && dest.length() > 0L) {
                    return COPY_OK;
                }
                copyFile(raw, dest);
                if (dest.isFile() && dest.length() > 0L && dest.length() <= MAX_IMAGE_BYTES) {
                    return COPY_OK;
                }
                deleteQuietly(dest);
                return COPY_FAILED;
            }

            Bitmap decoded = decodeScaledBitmap(raw, width, height, maxDim);
            if (decoded == null) {
                deleteQuietly(dest);
                return COPY_FAILED;
            }
            try {
                for (int i = 0; i < JPEG_QUALITIES.length; i++) {
                    deleteQuietly(dest);
                    FileOutputStream jpgOut = null;
                    boolean ok;
                    try {
                        jpgOut = new FileOutputStream(dest);
                        ok = decoded.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITIES[i], jpgOut);
                        jpgOut.flush();
                    } finally {
                        closeQuietly(jpgOut);
                    }
                    if (ok && dest.isFile() && dest.length() > 0L
                            && dest.length() <= MAX_IMAGE_BYTES) {
                        return COPY_OK;
                    }
                }
                deleteQuietly(dest);
                return COPY_TOO_LARGE;
            } finally {
                try {
                    decoded.recycle();
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
            deleteQuietly(dest);
            return COPY_FAILED;
        } finally {
            deleteQuietly(raw);
        }
    }

    private static Bitmap decodeScaledBitmap(File raw, int width, int height, int maxDim) {
        int sample = 1;
        int largest = Math.max(width, height);
        while (largest > 0 && largest / sample > maxDim && sample < 64) {
            sample *= 2;
        }
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            Bitmap bmp = BitmapFactory.decodeFile(raw.getAbsolutePath(), opts);
            if (bmp != null) return scaleDownIfNeeded(bmp, maxDim);
        } catch (Throwable ignored) {
        }
        if (Build.VERSION.SDK_INT >= 28) {
            try {
                final int targetMax = maxDim;
                ImageDecoder.Source source = ImageDecoder.createSource(raw);
                Bitmap bmp = ImageDecoder.decodeBitmap(source,
                        new ImageDecoder.OnHeaderDecodedListener() {
                            @Override
                            public void onHeaderDecoded(ImageDecoder decoder,
                                                        ImageDecoder.ImageInfo info,
                                                        ImageDecoder.Source src) {
                                int w = info.getSize().getWidth();
                                int h = info.getSize().getHeight();
                                int max = Math.max(w, h);
                                if (max > targetMax && max > 0) {
                                    float scale = (float) targetMax / (float) max;
                                    decoder.setTargetSize(
                                            Math.max(1, Math.round(w * scale)),
                                            Math.max(1, Math.round(h * scale)));
                                }
                                decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                            }
                        });
                if (bmp != null) return scaleDownIfNeeded(bmp, maxDim);
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static Bitmap scaleDownIfNeeded(Bitmap bmp, int maxDim) {
        int w = bmp.getWidth();
        int h = bmp.getHeight();
        int largest = Math.max(w, h);
        if (largest <= maxDim || largest <= 0) return bmp;
        float scale = (float) maxDim / (float) largest;
        int nw = Math.max(1, Math.round(w * scale));
        int nh = Math.max(1, Math.round(h * scale));
        Bitmap scaled = Bitmap.createScaledBitmap(bmp, nw, nh, true);
        if (scaled != bmp) {
            try {
                bmp.recycle();
            } catch (Throwable ignored) {
            }
        }
        return scaled;
    }

    private static boolean isJpegFile(File file, String mimeType) {
        if (mimeType != null && !"image/jpeg".equalsIgnoreCase(mimeType)
                && !"image/jpg".equalsIgnoreCase(mimeType)) {
            return false;
        }
        FileInputStream fis = null;
        try {
            fis = new FileInputStream(file);
            int b0 = fis.read();
            int b1 = fis.read();
            return b0 == 0xFF && b1 == 0xD8;
        } catch (Throwable ignored) {
            return false;
        } finally {
            closeQuietly(fis);
        }
    }

    private static void copyFile(File src, File dest) throws Exception {
        FileInputStream in = null;
        FileOutputStream out = null;
        try {
            in = new FileInputStream(src);
            out = new FileOutputStream(dest);
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            out.flush();
        } finally {
            closeQuietly(out);
            closeQuietly(in);
        }
    }

    private static void cleanupTempFiles(File cacheDir, String prefix, File keep) {
        if (cacheDir == null || !cacheDir.isDirectory() || prefix == null) return;
        File[] files = cacheDir.listFiles();
        if (files == null) return;
        String keepName = keep != null ? keep.getName() : null;
        for (int i = 0; i < files.length; i++) {
            File f = files[i];
            if (f == null || !f.isFile()) continue;
            String name = f.getName();
            if (name != null && name.startsWith(prefix)
                    && (keepName == null || !name.equals(keepName))) {
                deleteQuietly(f);
            }
        }
    }

    private static void deleteQuietly(File file) {
        if (file == null) return;
        try {
            if (file.exists()) file.delete();
        } catch (Throwable ignored) {
        }
    }

    private void postError(final Listener listener, final boolean tooLarge) {
        if (listener == null) return;
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                if (destroyed) return;
                listener.onError(tooLarge);
            }
        });
    }

    private static void closeQuietly(Closeable closeable) {
        if (closeable == null) return;
        try {
            closeable.close();
        } catch (Throwable ignored) {
        }
    }
}
