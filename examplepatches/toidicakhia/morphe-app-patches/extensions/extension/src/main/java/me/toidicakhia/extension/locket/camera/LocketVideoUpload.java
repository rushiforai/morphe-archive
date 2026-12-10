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
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.UUID;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Lets Locket's gallery button pick videos as well as photos and sends them
 * through the recorded-video pipeline.
 *
 * <p>The patch widens the camera picker to images+videos and intercepts
 * its result before the stock photo handler launches the image cropper.
 * A picked video is copied into a fresh draft directory, given a poster
 * frame, finalized through the stock draft store (`o54.c`, which writes
 * the manifest and returns the LocalDraft) and installed as the capture
 * state's draft with the poster as its preview — the same transition the
 * recorder's finished flow performs, so the review screen, captions and
 * send pipeline treat it exactly like a recorded video (source LIBRARY
 * instead of CAMERA). Photos keep the stock cropper flow untouched.
 */
@SuppressWarnings("unused")
public final class LocketVideoUpload {

    private static final String TAG = "LocketVideoUpload";
    private static final long MAX_BYTES = 512L * 1024L * 1024L;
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
            UUID session = readUuidField(captureVm, "n");
            if (session == null) {
                session = UUID.randomUUID();
            }
            draftDir = new File((File) root, draftId.toString());
            if (!draftDir.mkdirs()) {
                throw new IllegalStateException("Could not create draft directory");
            }
            File pendingVideo = new File(draftDir, "capture.pending.mp4");
            File pendingPoster = new File(draftDir, "capture.pending.jpg");
            copyUri(context, uri, pendingVideo);
            if (!writePoster(pendingVideo, pendingPoster)) {
                throw new IllegalStateException("Could not extract a poster frame");
            }
            Object draft = finalizeDraft(draftStore, draftId, session, pendingPoster, pendingVideo);
            if (draft == null) {
                throw new IllegalStateException("Draft finalization returned null");
            }
            Bitmap preview = BitmapFactory.decodeFile(
                    ((File) readField(draft, "c")).getAbsolutePath());
            installDraft(captureVm, draft, preview);
            LocketLogger.i(TAG, "Gallery video installed as draft");
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Gallery video draft failed", error);
            deleteTreeQuietly(draftDir);
            new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(
                    context, "Couldn't use that video", Toast.LENGTH_SHORT).show());
        }
    }

    /** Mirrors `o54.c`: moves pending files to final names and writes the manifest. */
    private static Object finalizeDraft(
            Object draftStore, UUID draftId, UUID session, File pendingPoster, File pendingVideo)
            throws Exception {
        Class<?> jmaClass = Class.forName("jma");
        Class<?> sourceClass = Class.forName("n54");
        Object library = sourceClass.getField("b").get(null);
        Object capture = jmaClass
                .getConstructor(UUID.class, UUID.class, File.class, File.class, sourceClass)
                .newInstance(draftId, session, pendingPoster, pendingVideo, library);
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

    /** Installs the draft as the capture state's current draft with its poster preview. */
    private static void installDraft(Object captureVm, Object draft, Bitmap preview)
            throws Exception {
        Object stateFlow = readField(readField(captureVm, "p"), "a");
        Object current = invokeNoArg(stateFlow, "getValue");
        Class<?> captureStateClass = Class.forName("g42");
        Class<?> draftClass = Class.forName("sn8");
        Class<?> provisionalClass = Class.forName("hdb");
        Class<?> phaseClass = Class.forName("zlf");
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
        // Keep every field except draft (bit 8) and preview (bit 2048).
        int keepMask = 1 | 2 | 4 | 16 | 32 | 512 | 4096 | 32768 | 131072;
        Object next = copy.invoke(null, current, false, draft, null, preview,
                null, null, false, keepMask);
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
     * Finds the capture view-model (`s42`) from the picker's result callback:
     * the dispatcher holds a state whose value is the camera screen's pick
     * handler lambda, which captures the view-model in one of its fields.
     */
    private static Object findCaptureViewModel(Object dispatcher) {
        try {
            Object state = readField(dispatcher, "b");
            Object callback = state != null ? invokeNoArg(state, "getValue") : null;
            return findTyped(callback, "s42", 3);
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
