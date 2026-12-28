/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import app.zaxor.aurora.AuroraHookHealth;
import app.zaxor.aurora.AuroraReflectCache;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Turns a library video or Motion Photo into the draft a camera recording produces. The host's own
 * encoder does the square crop and H.264 pass; this only picks, trims and hands it the file.
 */
public final class LocketGalleryVideo {
    /** The host recorder refuses anything longer. */
    private static final long MAX_CLIP_US = 60_000_000L;
    private static final int DEFAULT_SIDE = 1080;

    private static volatile Object imageAndVideo;
    private static volatile String processor;
    private static volatile WeakReference<Object> camera = new WeakReference<>(null);
    private static volatile File pending;
    private static volatile Object mainContext;

    private LocketGalleryVideo() {}

    public static void videoType(Object type) {
        imageAndVideo = type;
    }

    public static void processorClass(String name) {
        processor = name;
    }

    public static void cameraModel(Object model) {
        camera = new WeakReference<>(model);
    }

    /** The library launch runs on the main dispatcher; the encoder must resume there too. */
    public static void cameraScope(Object coroutine) {
        try {
            mainContext = coroutine.getClass().getMethod("getContext").invoke(coroutine);
        } catch (ReflectiveOperationException | RuntimeException unknown) {
            mainContext = null;
        }
    }

    /** Widens the camera's library request from images only; other pickers are left as they are. */
    public static void allowVideo(Object request) {
        Object type = imageAndVideo;
        if (request == null || type == null || !enabled()) return;
        for (Field field : request.getClass().getDeclaredFields()) {
            if (field.getType() == Object.class || !field.getType().isInstance(type)) continue;
            try {
                field.setAccessible(true);
                field.set(request, type);
            } catch (IllegalAccessException | IllegalArgumentException unchanged) {
                return;
            }
        }
    }

    /** Stands in for the import's openInputStream: a video is answered with its first frame. */
    public static InputStream openPicked(ContentResolver resolver, Uri uri) throws FileNotFoundException {
        File previous = takePending();
        if (previous != null) previous.delete();
        Context context = LocketSettings.getAppContext();
        if (context == null || !enabled()) return resolver.openInputStream(uri);
        String type = resolver.getType(uri);
        boolean video = type != null && type.startsWith("video/");
        File clip = null;
        try {
            clip = video ? trim(context, uri)
                    : LocketSettings.isActive(LocketPatchFeature.MOTION_STILL) ? null : motionPart(context, uri);
            if (clip == null) return resolver.openInputStream(uri);
            InputStream poster = new ByteArrayInputStream(poster(clip));
            synchronized (LocketGalleryVideo.class) {
                if (pending != null) pending.delete();
                pending = clip;
            }
            return poster;
        } catch (IOException | RuntimeException failed) {
            if (clip != null) clip.delete();
            AuroraHookHealth.recordCrashGuarded("locket_gallery_video", failed);
            android.util.Log.w("kx_gallery", failed);
            if (video) throw new FileNotFoundException("Unsupported video: " + failed.getMessage());
            return resolver.openInputStream(uri);
        }
    }

    /** Runs before the host commits a draft; only the library import that staged a clip is changed. */
    public static void beforeCommit(Object draft) throws IOException {
        File clip = takePending();
        if (clip == null) return;
        try {
            if (!enabled()) return;
            Field source = field(draft, "e");
            Enum<?> current = (Enum<?>) source.get(draft);
            if (current == null || current.ordinal() == 0) return;          // a camera capture, not ours
            File image = (File) field(draft, "c").get(draft);
            File video = new File(image.getParentFile(), "capture.pending.mp4");
            if (!copySquare(clip, video, image)) encode(clip, video, image);
            field(draft, "d").set(draft, video);
            source.set(draft, current.getDeclaringClass().getEnumConstants()[0]);
            AuroraHookHealth.recordHookHit("locket_gallery_video");
        } catch (ReflectiveOperationException | RuntimeException failed) {
            AuroraHookHealth.recordCrashGuarded("locket_gallery_video", failed);
            android.util.Log.w("kx_gallery", failed);
            throw new IOException("Could not prepare the video", failed);
        } finally {
            clip.delete();
        }
    }

    private static synchronized File takePending() {
        File result = pending;
        pending = null;
        return result;
    }

    static boolean compatibleSquare(int width, int height, int rotation, long duration, int limit) {
        return width >= 240 && width == height && width <= limit && (width & 1) == 0
                && rotation == 0 && duration > 0 && duration <= MAX_CLIP_US;
    }

    // Remux instead of copying the source container, which can include GPS and extra tracks.
    private static boolean copySquare(File clip, File video, File image) {
        if (!LocketSettings.isActive(LocketPatchFeature.SKIP_CROP) || image.length() == 0
                || clip.length() > (8L << 20)) return false;
        android.media.MediaExtractor extractor = new android.media.MediaExtractor();
        File clean = null;
        try {
            extractor.setDataSource(clip.getPath());
            boolean found = false;
            for (int i = 0; i < extractor.getTrackCount(); i++) {
                android.media.MediaFormat format = extractor.getTrackFormat(i);
                String mime = format.getString(android.media.MediaFormat.KEY_MIME);
                if ("audio/mp4a-latm".equals(mime)) continue;
                if (found || !"video/avc".equals(mime) || !compatibleSquare(format.getInteger("width"),
                        format.getInteger("height"), format.containsKey("rotation-degrees")
                                ? format.getInteger("rotation-degrees") : 0,
                        format.getLong(android.media.MediaFormat.KEY_DURATION), side(camera.get()))) return false;
                found = true;
            }
            if (!found) return false;
            clean = LocketVideoTrim.prepare(LocketSettings.getAppContext(), Uri.fromFile(clip), 0, MAX_CLIP_US);
            try (InputStream in = new FileInputStream(clean); OutputStream out = new FileOutputStream(video)) {
                byte[] bytes = new byte[32768];
                for (int n; (n = in.read(bytes)) != -1;) out.write(bytes, 0, n);
            }
            return video.length() == clean.length();
        } catch (IOException | RuntimeException invalid) {
            return false;
        } finally {
            extractor.release();
            if (clean != null) clean.delete();
        }
    }

    private static boolean enabled() {
        return LocketSettings.isActive(LocketPatchFeature.GALLERY_VIDEO);
    }

    private static File motionPart(Context context, Uri uri) {
        try {
            return LocketMotionPhoto.prepare(context, uri);
        } catch (IOException | RuntimeException stillPhoto) {
            return null;
        }
    }

    private static File trim(Context context, Uri uri) throws IOException {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        long millis;
        try {
            retriever.setDataSource(context, uri);
            millis = Long.parseLong(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));
        } finally {
            release(retriever);
        }
        if (millis * 1000 > MAX_CLIP_US) return LocketVideoTrim.prepare(context, uri, 0, MAX_CLIP_US);
        File copy = File.createTempFile("lk-gallery-", ".mp4", context.getCacheDir());
        try (InputStream in = context.getContentResolver().openInputStream(uri);
                OutputStream out = new FileOutputStream(copy)) {
            byte[] buffer = new byte[1 << 16];
            long total = 0;
            for (int read; (read = in.read(buffer)) >= 0; ) {
                if ((total += read) > 256L << 20) throw new IOException("Video is too large");
                out.write(buffer, 0, read);
            }
        } catch (IOException failed) {
            copy.delete();
            throw failed;
        }
        return copy;
    }

    private static byte[] poster(File clip) throws IOException {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try (FileInputStream in = new FileInputStream(clip)) {
            retriever.setDataSource(in.getFD());
            Bitmap frame = retriever.getFrameAtTime(0);
            if (frame == null) throw new IOException("No readable frame");
            ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
            frame.compress(Bitmap.CompressFormat.JPEG, 92, jpeg);
            return jpeg.toByteArray();
        } finally {
            release(retriever);
        }
    }

    private static void release(MediaMetadataRetriever retriever) {
        try {
            retriever.release();
        } catch (IOException | RuntimeException ignored) {
            // Nothing to recover: the retriever is discarded either way.
        }
    }

    /**
     * Calls the host's suspend encoder, {@code g(input, video, poster, side, limitBitrate, continuation)},
     * on the main thread and waits for it on the import thread. It writes both outputs and deletes input.
     */
    private static void encode(File input, File video, File image) throws ReflectiveOperationException, IOException {
        Object model = camera.get();
        if (model == null || processor == null) throw new IOException("Camera is not ready");
        Object logger = field(model, "c").get(model);
        Class<?> type = AuroraReflectCache.findClass(model.getClass().getClassLoader(), processor);
        if (type == null) throw new ClassNotFoundException(processor);
        Method run = null;
        for (Method method : type.getDeclaredMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (types.length == 6 && types[0] == File.class && types[2] == File.class && types[3] == int.class) run = method;
        }
        if (run == null) throw new NoSuchMethodException("encoder");
        Constructor<?> create = type.getConstructor(Context.class, logger.getClass());
        Object encoder = create.newInstance(LocketSettings.getAppContext(), logger);
        int side = side(model);
        Object[] result = new Object[1];
        CountDownLatch done = new CountDownLatch(1);
        Method encode = run;
        Object continuation = LocketContinuations.of(encode.getParameterTypes()[5], value -> {
            result[0] = value;
            done.countDown();
        }, mainContext);
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                Object returned = encode.invoke(encoder, input, video, image, side, true, continuation);
                if (returned instanceof Enum) return;                        // suspended
                result[0] = returned;
            } catch (ReflectiveOperationException | RuntimeException failed) {
                android.util.Log.w("kx_gallery", failed);
                result[0] = failed;
            }
            done.countDown();
        });
        try {
            if (!done.await(90, TimeUnit.SECONDS)) throw new IOException("Video encoding timed out");
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
            throw new IOException(stopped);
        }
        if (result[0] == null || !result[0].getClass().getName().equals("kotlin.Unit")
                || video.length() <= 0 || image.length() <= 0) {
            throw new IOException("Video encoding failed: " + result[0]);
        }
    }

    private static int side(Object model) {
        try {
            Object controller = field(model, "v").get(model);
            Object config = field(controller, "D0").get(controller);
            int side = field(config, "e").getInt(config);
            return side >= 240 && side <= 2160 ? side : DEFAULT_SIDE;
        } catch (ReflectiveOperationException | RuntimeException unknown) {
            return DEFAULT_SIDE;
        }
    }

    private static Field field(Object owner, String name) throws ReflectiveOperationException {
        Field field = AuroraReflectCache.findField(owner.getClass(), name);
        if (field == null) throw new NoSuchFieldException(name);
        return field;
    }
}
