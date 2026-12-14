package me.toidicakhia.extension.locket.camera;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Lets Locket's gallery button pick videos as well as photos and sends them
 * through the recorded-video pipeline.
 *
 * <p>The patch widens the camera picker to images+videos and intercepts
 * its result before the stock photo handler launches the image cropper.
 * A picked video is copied into a fresh draft directory, given a poster
 * frame, finalized through the stock draft store (`sm4.c`, which writes
 * the manifest and returns the LocalDraft) and installed as the capture
 * state's draft with the poster as its preview — the same transition the
 * recorder's finished flow performs, so the review screen, captions and
 * send pipeline treat it exactly like a recorded video (camera-source draft,
 * since the draft store's LIBRARY+video manifest cannot be reloaded).
 * Photos keep the stock cropper flow untouched.
 */
@SuppressWarnings("unused")
public final class LocketVideoUpload {

    private static final String TAG = "LocketVideoUpload";
    private static final long MAX_BYTES = 512L * 1024L * 1024L;
    /** Firebase Storage rejects video uploads at/above the 6 MiB rule. */
    private static final long MAX_UPLOAD_BYTES = 5_600_000L;
    private static final long TRANSCODE_TIMEOUT_MS = 10L * 60L * 1000L;
    /**
     * The stock recorder caps video at 60 s and the send backend applies the
     * same limit to the draft metadata it receives. Long gallery imports keep
     * their real media length (the send-time length limit is removed by the
     * Skip redundant video crop patch, which widens the local allowance) but
     * must still report this cap in the draft metadata or the upload is
     * rejected. This backend metadata cap is unchanged by that widening and
     * is independent of the maximum recording time in Locket Extra, which
     * only caps camera recordings. Gallery picks are deliberately not
     * rejected by length at import time; a long pick still transcodes under
     * the size budget and sends without a length limit.
     */
    private static final long MAX_DRAFT_DURATION_MS = 60_000L;
    /** `hl` mode byte for the camera-library-import result callback. */
    private static final byte PICK_RESULT_MODE = 6;

    private LocketVideoUpload() {
    }

    /**
     * Called from the picker result dispatcher (`hl.d`) before the stock
     * handler runs. Returns true when the pick was a video and has been
     * handed off to the background draft builder.
     */
    public static boolean onPickResult(Object dispatcher, Object uriObject) {
        try {
            if (dispatcher == null || !(uriObject instanceof Uri)) {
                return false;
            }
            Byte mode = readByteField(dispatcher, "a");
            if (mode == null || mode != PICK_RESULT_MODE) {
                return false;
            }
            Uri uri = (Uri) uriObject;
            Context context = LocketSettings.getAppContext();
            if (context == null) {
                return false;
            }
            String type = null;
            try {
                type = context.getContentResolver().getType(uri);
            } catch (Throwable ignored) {
                // Fall through to the stock handler.
            }
            if (type == null || !type.startsWith("video/")) {
                return false;
            }
            Object captureVm = findCaptureViewModel(dispatcher);
            if (captureVm == null) {
                LocketLogger.w(TAG, "No capture view-model reachable from picker result");
                return false;
            }
            Thread worker = new Thread(
                    () -> buildDraft(context, uri, captureVm), "locket-video-upload");
            worker.start();
            return true;
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Video pick handling failed", error);
            return false;
        }
    }

    private static void buildDraft(Context context, Uri uri, Object captureVm) {
        File draftDir = null;
        try {
            Object draftStore = readField(captureVm, "b");
            Object root = invokeFunction0(readField(draftStore, "a"));
            if (!(root instanceof File)) {
                throw new IllegalStateException("Draft root unavailable");
            }
            UUID draftId = UUID.randomUUID();
            UUID session = readUuidField(captureVm, "l");
            if (session == null) {
                session = UUID.randomUUID();
            }
            draftDir = new File((File) root, draftId.toString());
            if (!draftDir.mkdirs()) {
                throw new IllegalStateException("Could not create draft directory");
            }
            File rawVideo = new File(draftDir, "capture.pending.raw.mp4");
            File pendingVideo = new File(draftDir, "capture.pending.mp4");
            File pendingPoster = new File(draftDir, "capture.pending.jpg");
            copyUri(context, uri, rawVideo);
            long durationMs = probeDurationMs(rawVideo);
            // Deliberately no length rejection here: picking a long gallery
            // video imports and transcodes it under the size budget. The
            // send-time length limit is removed by the Skip redundant video
            // crop patch, and the Extra maximum recording time only caps
            // camera recordings, so no length gate applies to gallery picks.
            int targetSize = LocketVideoCrop.targetSizeForDurationMs(durationMs);
            boolean transcoded = false;
            try {
                transcoded = transcodeForDraft(
                        context, captureVm, rawVideo, pendingVideo, pendingPoster,
                        durationMs, targetSize);
            } catch (Throwable error) {
                LocketLogger.w(TAG, "Stock video transcode failed", error);
            }
            if (!transcoded) {
                // The stock transformer removes its input on success and can
                // leave a partial output on failure. Fall back to the raw
                // import only when it is still present and within the
                // storage ceiling.
                deleteQuietly(pendingVideo);
                deleteQuietly(pendingPoster);
                if (!rawVideo.isFile() || rawVideo.length() <= 0L
                        || rawVideo.length() > MAX_UPLOAD_BYTES) {
                    throw new IllegalStateException("Video could not be prepared for upload");
                }
                moveFile(rawVideo, pendingVideo);
                if (!writePoster(pendingVideo, pendingPoster)) {
                    throw new IllegalStateException("Could not extract a poster frame");
                }
            }
            if (!pendingVideo.isFile() || !pendingPoster.isFile()) {
                throw new IllegalStateException("Video transcode produced no output");
            }
            deleteQuietly(rawVideo);
            Object draft = finalizeDraft(draftStore, draftId, session, pendingPoster, pendingVideo);
            if (draft == null) {
                throw new IllegalStateException("Draft finalization returned null");
            }
            draft = ensureDraftMetadata(draft, durationMs);
            Bitmap preview = BitmapFactory.decodeFile(
                    ((File) readField(draft, "c")).getAbsolutePath());
            installDraft(captureVm, draft, preview, durationMs);
            LocketLogger.i(TAG, "Gallery video installed as draft");
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Gallery video draft failed", error);
            deleteTreeQuietly(draftDir);
            new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(
                    context, "Couldn't use that video", Toast.LENGTH_SHORT).show());
        }
    }

    /**
     * Runs the recorded-video path's own Media3 transformer (`ege.g`) on the
     * imported file. The camera flow crops every video to a square before the
     * draft reaches review and the send action only unlocks for that shape;
     * without this pass the review screen's send button stays inert for any
     * non-square or large gallery video. The transformer's suspending call is
     * driven with a continuation adapter (`ps7` forwards straight to a plain
     * completion), so the import thread can wait for the result.
     */
    private static boolean transcodeForDraft(
            Context context,
            Object captureVm,
            File source,
            File output,
            File poster,
            long durationMs,
            int targetSize) throws Exception {
        Object dispatchers = readField(captureVm, "c");
        // The recorded-video flow runs the transformer on the app's main
        // dispatcher; Media3 binds itself to that looper and rejects access
        // from any other thread. uj9.a is Dispatchers.Main in 2.4.1.
        Object coroutineContext = Class.forName("uj9").getField("a").get(null);
        ClassLoader loader = LocketVideoUpload.class.getClassLoader();
        Class<?> continuationClass = Class.forName("al3");
        final CountDownLatch latch = new CountDownLatch(1);
        final Object[] resumed = new Object[1];
        Object completion = Proxy.newProxyInstance(
                loader,
                new Class<?>[]{continuationClass},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getContext":
                            return coroutineContext;
                        case "resumeWith":
                            resumed[0] = args == null || args.length == 0 ? null : args[0];
                            latch.countDown();
                            return null;
                        case "toString":
                            return "LocketVideoUploadTranscode";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        default:
                            return null;
                    }
                });
        Object adapter = Class.forName("xb8")
                .getConstructor(continuationClass,
                        Class.forName("kotlin.coroutines.CoroutineContext"))
                .newInstance(completion, coroutineContext);
        Object suspended = Class.forName("bo3").getField("a").get(null);
        final Throwable[] failure = new Throwable[1];
        LocketLogger.i(TAG, "Preparing gallery video: " + source.length()
                + " bytes, " + durationMs + " ms, target " + targetSize + "x" + targetSize);
        // Media3's Transformer captures the main looper and refuses access
        // from any other thread, so start the stock transform there and
        // wait for it from the import thread.
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                Object transformer = Class.forName("hjd")
                        .getConstructor(Context.class, Class.forName("fo0"))
                        .newInstance(context, dispatchers);
                Method transcode = Class.forName("hjd").getMethod(
                        "g",
                        File.class,
                        File.class,
                        File.class,
                        long.class,
                        int.class,
                        Class.forName("bl3"));
                Object result = transcode.invoke(
                        transformer, source, output, poster,
                        Math.max(0L, durationMs), targetSize, adapter);
                if (result != suspended) {
                    resumed[0] = result;
                    latch.countDown();
                }
            } catch (Throwable error) {
                failure[0] = error;
                latch.countDown();
            }
        });
        boolean completed = latch.await(TRANSCODE_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        if (!completed) {
            LocketLogger.w(TAG, "Gallery video transcode timed out");
            return isUsableOutput(output, poster, durationMs, targetSize);
        }
        if (failure[0] != null) {
            Throwable cause = failure[0];
            if (cause instanceof java.lang.reflect.InvocationTargetException
                    && cause.getCause() != null) {
                cause = cause.getCause();
            }
            LocketLogger.w(TAG, "Gallery video transcode failed", cause);
            return isUsableOutput(output, poster, durationMs, targetSize);
        }
        Object value = resumed[0];
        if (value != null && !"kotlin.Unit".equals(value.getClass().getName())) {
            LocketLogger.w(TAG, "Gallery video transcode failed: " + value);
            return isUsableOutput(output, poster, durationMs, targetSize);
        }
        boolean ok = output.isFile() && output.length() > 0L
                && poster.isFile() && poster.length() > 0L;
        if (ok) {
            LocketLogger.i(TAG, "Transcode finished: " + output.length() + " bytes");
        }
        return ok;
    }

    /**
     * The stock transformer sometimes throws from its own teardown after the
     * output has already been written (Media3's wrong-thread check). Accept a
     * completed square output in that case instead of discarding the import.
     */
    private static boolean isUsableOutput(
            File output, File poster, long durationMs, int targetSize) {
        if (!output.isFile() || output.length() <= 0L
                || !poster.isFile() || poster.length() <= 0L) {
            return false;
        }
        MediaMetadataRetriever metadata = new MediaMetadataRetriever();
        try {
            metadata.setDataSource(output.getAbsolutePath());
            int width = parseInt(metadata.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH));
            int height = parseInt(metadata.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT));
            long resultMs = parseLong(metadata.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_DURATION));
            boolean square = width == targetSize && height == targetSize;
            boolean durationMatches = durationMs <= 0L
                    || Math.abs(resultMs - durationMs) <= 1_500L;
            LocketLogger.w(TAG, "Transcode output: " + output.length() + " bytes, "
                    + width + "x" + height + ", " + resultMs + " ms, poster="
                    + poster.length() + " bytes");
            if (square && durationMatches) {
                LocketLogger.w(TAG, "Using completed transcode despite teardown error");
                return true;
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        } finally {
            try {
                metadata.release();
            } catch (Throwable ignored) {
                // Nothing to release.
            }
        }
    }

    private static int parseInt(String value) {
        try {
            return value == null ? 0 : Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static long parseLong(String value) {
        try {
            return value == null ? 0L : Long.parseLong(value);
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }

    private static void moveFile(File source, File target) throws Exception {
        if (source.renameTo(target)) {
            return;
        }
        try (InputStream input = new FileInputStream(source);
             OutputStream output = new FileOutputStream(target)) {
            byte[] buffer = new byte[64 * 1024];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            output.flush();
        }
        if (!source.delete()) {
            LocketLogger.w(TAG, "Could not delete the raw video import");
        }
    }

    private static void deleteQuietly(File file) {
        if (file == null) {
            return;
        }
        try {
            if (file.isFile() && !file.delete()) {
                LocketLogger.w(TAG, "Could not delete " + file.getName());
            }
        } catch (Throwable ignored) {
            // Best effort cleanup.
        }
    }

    /** Mirrors `sm4.c`: moves pending files to final names and writes the manifest. */
    private static Object finalizeDraft(
            Object draftStore, UUID draftId, UUID session, File pendingPoster, File pendingVideo)
            throws Exception {
        Class<?> jmaClass = Class.forName("i7b");
        Class<?> sourceClass = Class.forName("rm4");
        // Source CAMERA (not LIBRARY): o54.c writes LIBRARY+video manifests as
        // type 3, but sm4.e only parses video fields for type 2 and rejects
        // the leftover bytes, so the send's local-media check would fail.
        Object source = sourceClass.getField("a").get(null);
        Object capture = jmaClass
                .getConstructor(UUID.class, UUID.class, File.class, File.class, sourceClass)
                .newInstance(draftId, session, pendingPoster, pendingVideo, source);
        Class<?> functionClass = Class.forName("kotlin.jvm.functions.Function1");
        Class<?> unitClass = Class.forName("kotlin.Unit");
        Field unitField = null;
        for (String name : new String[]{"INSTANCE", "a"}) {
            try {
                unitField = unitClass.getField(name);
                break;
            } catch (NoSuchFieldException ignored) {
                // Try the next candidate name.
            }
        }
        Object unit = unitField != null ? unitField.get(null) : null;
        InvocationHandler ignoreProgress = (proxy, method, args) -> unit;
        Object callback = Proxy.newProxyInstance(
                LocketVideoUpload.class.getClassLoader(),
                new Class<?>[]{functionClass},
                ignoreProgress);
        Method finalize = draftStore.getClass().getMethod("c", jmaClass, functionClass);
        return finalize.invoke(draftStore, capture, callback);
    }

    /**
     * The stock draft store leaves the draft's crop rectangle (`icb`) and
     * capture facts (`pf2`) null; the recorder fills both before its draft
     * reaches the review screen, and the send action silently no-ops
     * without them. Supply neutral values (center square crop, gallery
     * capture method, probed duration) via the draft's copy method,
     * mirroring the recorder's finish transition. Any reflection failure
     * keeps the original draft.
     */
    private static Object ensureDraftMetadata(Object draft, long durationMs) {
        long draftDurationMs = durationMs > 0L
                ? Math.min(durationMs, MAX_DRAFT_DURATION_MS)
                : 0L;
        try {
            Class<?> iraClass = Class.forName("icb");
            java.lang.reflect.Constructor<?> iraCtor =
                    iraClass.getConstructor(float.class, float.class, float.class);
            Object crop = iraCtor.newInstance(0.5f, 0.5f, 1.0f);

            Class<?> factsClass = Class.forName("pf2");
            java.lang.reflect.Constructor<?> factsCtor = null;
            for (java.lang.reflect.Constructor<?> candidate : factsClass.getDeclaredConstructors()) {
                if (candidate.getParameterCount() == 5) {
                    factsCtor = candidate;
                    break;
                }
            }
            if (factsCtor == null) {
                return draft;
            }
            factsCtor.setAccessible(true);
            // The capture-facts copy method null-checks its trigger-method
            // enum field, so supply SOFTWARE_TAP via the first enum constant.
            Object triggerMethod = null;
            try {
                triggerMethod = iraClass.getClassLoader().loadClass("fl2")
                        .getField("SOFTWARE_TAP").get(null);
            } catch (Throwable ignored) {
                Object[] constants = iraClass.getClassLoader().loadClass("fl2")
                        .getEnumConstants();
                if (constants != null && constants.length > 0) {
                    triggerMethod = constants[0];
                }
            }
            Object facts = factsCtor.newInstance(false, true, 1.0f, triggerMethod, null);
            for (java.lang.reflect.Method method : factsClass.getDeclaredMethods()) {
                if (method.getName().equals("a") && method.getParameterCount() == 7) {
                    method.setAccessible(true);
                    facts = method.invoke(null, facts, null, null,
                            draftDurationMs > 0L ? Long.valueOf(draftDurationMs) : null,
                            "gallery_import", Boolean.FALSE, 543);
                    break;
                }
            }

            Class<?> draftClass = draft.getClass();
            for (java.lang.reflect.Method method : draftClass.getDeclaredMethods()) {
                if (method.getName().equals("a") && method.getParameterCount() == 4
                        && method.getParameterTypes()[3] == int.class) {
                    method.setAccessible(true);
                    return method.invoke(null, draft, crop, facts, 0);
                }
            }
            return draft;
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Could not attach draft metadata", error);
            return draft;
        }
    }

    private static long probeDurationMs(File video) {
        MediaMetadataRetriever metadata = new MediaMetadataRetriever();
        try {
            metadata.setDataSource(video.getAbsolutePath());
            String value = metadata.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_DURATION);
            return value == null ? 0L : Long.parseLong(value);
        } catch (Throwable ignored) {
            return 0L;
        } finally {
            try {
                metadata.release();
            } catch (Throwable ignored) {
                // Nothing to release.
            }
        }
    }

    /** Installs the draft as the capture state's current draft with its poster preview. */
    private static void installDraft(Object captureVm, Object draft, Bitmap preview,
                                     long durationMs)
            throws Exception {
        // In 2.4.1 the capture VM's state field holds the StateFlow directly
        // (in 2.2.3 it held a wrapper whose field `a` was the flow).
        Object stateFlow = readField(captureVm, "p");
        try {
            Object inner = readField(stateFlow, "a");
            if (inner != null && inner.getClass().getMethod("getValue") != null) {
                stateFlow = inner;
            }
        } catch (Throwable ignored) {
            // The field itself is the flow.
        }
        Object current = invokeNoArg(stateFlow, "getValue");
        Class<?> captureStateClass = Class.forName("el2");
        Class<?> draftClass = Class.forName("s79");
        Class<?> provisionalClass = Class.forName("eyb");
        Class<?> phaseClass = Class.forName("m9g");
        Method copy = captureStateClass.getMethod(
                "a",
                captureStateClass,
                boolean.class,
                draftClass,
                Long.class,
                Bitmap.class,
                provisionalClass,
                phaseClass,
                boolean.class,
                int.class);
        // Mirror the recorder finish transition (mask 261622 in the stock
        // code): besides draft (bit 8) and preview (bit 2048), the first
        // flag (bit 1) clears and the Long field (bit 512) receives the
        // clip duration. Keeping the idle camera values for those two
        // left the review screen's send actions permanently disabled.
        int keepMask = 2 | 4 | 16 | 32 | 4096 | 32768 | 131072;
        Object next = copy.invoke(null, current, false, draft,
                durationMs > 0L ? Long.valueOf(durationMs) : null,
                preview, null, null, false, keepMask);
        Method set = stateFlow.getClass().getMethod("m", Object.class, Object.class);
        set.invoke(stateFlow, null, next);
    }

    private static void copyUri(Context context, Uri uri, File target) throws Exception {
        try (InputStream input = context.getContentResolver().openInputStream(uri);
             OutputStream output = new FileOutputStream(target)) {
            if (input == null) {
                throw new IllegalStateException("Video stream unavailable");
            }
            byte[] buffer = new byte[64 * 1024];
            long total = 0;
            int read;
            while ((read = input.read(buffer)) != -1) {
                total += read;
                if (total > MAX_BYTES) {
                    throw new IllegalStateException("Video exceeds the 512 MB limit");
                }
                output.write(buffer, 0, read);
            }
            output.flush();
        }
    }

    private static boolean writePoster(File video, File poster) {
        MediaMetadataRetriever metadata = new MediaMetadataRetriever();
        Bitmap frame = null;
        Bitmap oriented = null;
        Bitmap scaled = null;
        try {
            metadata.setDataSource(video.getAbsolutePath());
            int rotation = 0;
            try {
                String value = metadata.extractMetadata(
                        MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION);
                if (value != null) {
                    rotation = Integer.parseInt(value);
                }
            } catch (Throwable ignored) {
                // Unrotated frame is fine.
            }
            frame = metadata.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
            if (frame == null) {
                return false;
            }
            oriented = frame;
            if ((rotation == 90 || rotation == 270)
                    && frame.getWidth() > frame.getHeight()) {
                Matrix matrix = new Matrix();
                matrix.postRotate(rotation);
                oriented = Bitmap.createBitmap(frame, 0, 0,
                        frame.getWidth(), frame.getHeight(), matrix, true);
            }
            int side = Math.min(oriented.getWidth(), oriented.getHeight());
            Bitmap square = oriented;
            if (oriented.getWidth() != side || oriented.getHeight() != side) {
                square = Bitmap.createBitmap(oriented,
                        (oriented.getWidth() - side) / 2,
                        (oriented.getHeight() - side) / 2, side, side);
            }
            scaled = side > 720
                    ? Bitmap.createScaledBitmap(square, 720, 720, true)
                    : square;
            try (OutputStream out = new FileOutputStream(poster)) {
                boolean ok = scaled.compress(Bitmap.CompressFormat.JPEG, 95, out);
                out.flush();
                return ok;
            }
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (scaled != null && scaled != frame && scaled != oriented) {
                scaled.recycle();
            }
            if (oriented != null && oriented != frame) {
                oriented.recycle();
            }
            if (frame != null) {
                frame.recycle();
            }
            try {
                metadata.release();
            } catch (Throwable ignored) {
                // Nothing to release.
            }
        }
    }

    /**
     * Finds the capture view-model (`ql2`) from the picker's result callback:
     * the dispatcher holds a state whose value is the camera screen's pick
     * handler lambda, which captures the view-model in one of its fields.
     */
    private static Object findCaptureViewModel(Object dispatcher) {
        try {
            Object state = readField(dispatcher, "b");
            Object callback = state != null ? invokeNoArg(state, "getValue") : null;
            return findTyped(callback, "ql2", 3);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object findTyped(Object root, String simpleName, int depth) {
        if (root == null || depth < 0) {
            return null;
        }
        if (simpleName.equals(root.getClass().getSimpleName())) {
            return root;
        }
        Class<?> type = root.getClass();
        while (type != null && type != Object.class) {
            for (Field field : type.getDeclaredFields()) {
                Object value;
                try {
                    field.setAccessible(true);
                    value = field.get(root);
                } catch (Throwable ignored) {
                    continue;
                }
                if (value == null || value instanceof CharSequence
                        || value instanceof Number || value instanceof Boolean) {
                    continue;
                }
                Object found = findTyped(value, simpleName, depth - 1);
                if (found != null) {
                    return found;
                }
            }
            type = type.getSuperclass();
        }
        return null;
    }

    private static Object readField(Object target, String name) throws Exception {
        if (target == null) {
            return null;
        }
        Field field = target.getClass().getField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    private static Byte readByteField(Object target, String name) {
        try {
            Field field = target.getClass().getField(name);
            field.setAccessible(true);
            Object value = field.get(target);
            return value instanceof Byte ? (Byte) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static UUID readUuidField(Object target, String name) {
        try {
            Object value = readField(target, name);
            return value instanceof UUID ? (UUID) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object invokeNoArg(Object target, String name) throws Exception {
        Method method = target.getClass().getMethod(name);
        method.setAccessible(true);
        return method.invoke(target);
    }

    private static Object invokeFunction0(Object function) throws Exception {
        if (function == null) {
            return null;
        }
        Method method = function.getClass().getMethod("invoke");
        method.setAccessible(true);
        return method.invoke(function);
    }

    private static void deleteTreeQuietly(File file) {
        if (file == null) {
            return;
        }
        try {
            if (file.isDirectory()) {
                File[] children = file.listFiles();
                if (children != null) {
                    for (File child : children) {
                        deleteTreeQuietly(child);
                    }
                }
            }
            file.delete();
        } catch (Throwable ignored) {
            // Best effort cleanup.
        }
    }
}
