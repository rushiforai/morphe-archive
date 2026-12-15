/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Handles video upload for Locket.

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

@SuppressWarnings("unused")
public final class LocketVideoUpload {

    private static final String TAG = "LocketVideoUpload";
    private static final long MAX_BYTES = 512L * 1024L * 1024L;

    private static final long MAX_UPLOAD_BYTES = 5_600_000L;
    private static final long TRANSCODE_TIMEOUT_MS = 10L * 60L * 1000L;

    private static final long MAX_DRAFT_DURATION_MS = 60_000L;

    private static final byte PICK_RESULT_MODE = 6;

    private LocketVideoUpload() {
    }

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

            }
            LocketLogger.d(TAG, "Gallery pick result type=" + type + " uri=" + uri);
            if (type == null || !type.startsWith("video/")) {
                return handleMotionPhoto(context, uri, dispatcher);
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

    private static boolean handleMotionPhoto(Context context, Uri uri, Object dispatcher) {
        try {
            if (!LocketSettings.isMotionPhotoVideoActive()) {
                return false;
            }
            String type = null;
            try {
                type = context.getContentResolver().getType(uri);
            } catch (Throwable ignored) {

            }
            if (type != null && !type.startsWith("image/")) {
                return false;
            }
            long declaredLength = LocketMotionPhoto.probeVideoLength(context, uri);
            LocketLogger.d(TAG, "Motion photo probe type=" + type
                    + " declaredLength=" + declaredLength + " uri=" + uri);
            if (declaredLength == -2) {
                return false;
            }
            Object captureVm = findCaptureViewModel(dispatcher);
            if (captureVm == null) {
                LocketLogger.w(TAG, "No capture view-model reachable from motion photo pick");
                return false;
            }
            Thread worker = new Thread(
                    () -> LocketMotionPhoto.extractAndSubmit(context, uri, captureVm, declaredLength),
                    "locket-motion-photo");
            worker.start();
            return true;
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Motion photo pick handling failed", error);
            return false;
        }
    }

    static void buildDraft(Context context, Uri uri, Object captureVm) {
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

    private static boolean transcodeForDraft(
            Context context,
            Object captureVm,
            File source,
            File output,
            File poster,
            long durationMs,
            int targetSize) throws Exception {
        Object dispatchers = readField(captureVm, "c");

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

        }
    }

    private static Object finalizeDraft(
            Object draftStore, UUID draftId, UUID session, File pendingPoster, File pendingVideo)
            throws Exception {
            // 🐉 video-upload-826f9f
        Class<?> jmaClass = Class.forName("i7b");
        Class<?> sourceClass = Class.forName("rm4");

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

            }
        }
    }

    private static void installDraft(Object captureVm, Object draft, Bitmap preview,
                                     long durationMs)
            throws Exception {

        Class<?> captureStateClass = Class.forName("el2");
        // 2.4.1: the VM's el2 CaptureState flow is field "m" (exposed read-only
        // as "n"); field "p" is an unrelated ovc holder flow (null in photo
        // mode). Pick the first candidate flow whose value is an el2.
        Object stateFlow = null;
        Object current = null;
        for (String field : new String[]{"m", "p"}) {
            Object candidate = readField(captureVm, field);
            try {
                Object inner = readField(candidate, "a");
                if (inner != null && inner.getClass().getMethod("getValue") != null) {
                    candidate = inner;
                }
            } catch (Throwable ignored) {

            }
            Object value = invokeNoArg(candidate, "getValue");
            if (stateFlow == null) {
                stateFlow = candidate;
                current = value;
            }
            if (value != null && captureStateClass.isInstance(value)) {
                stateFlow = candidate;
                current = value;
                break;
            }
        }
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

            }
        }
    }

    private static Object findCaptureViewModel(Object dispatcher) {
        try {
            Object state = readField(dispatcher, "b");
            Object callback = null;
            try {
                callback = state != null ? invokeNoArg(state, "getValue") : null;
            } catch (Throwable ignored) {

            }
            Object found = findTyped(callback, "ql2", 3);
            if (found != null) {
                return found;
            }
            // Version-drift fallback: locate the capture view-model
            // structurally — an object whose "b" field is a draft store
            // whose "a" function returns the draft root directory.
            return findCaptureViewModelStructural(state != null ? state : dispatcher);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object findCaptureViewModelStructural(Object root) {
        java.util.ArrayDeque<Object[]> queue = new java.util.ArrayDeque<>();
        java.util.Set<Object> visited =
                java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        queue.add(new Object[]{root, 0});
        int budget = 600;
        while (!queue.isEmpty() && budget-- > 0) {
            Object[] entry = queue.poll();
            Object node = entry[0];
            int depth = (Integer) entry[1];
            if (node == null || depth > 5 || !visited.add(node)) {
                continue;
            }
            if (isCaptureViewModel(node)) {
                LocketLogger.d(TAG, "Capture view-model located structurally: "
                        + node.getClass().getSimpleName());
                return node;
            }
            if (depth == 5) {
                continue;
            }
            Class<?> type = node.getClass();
            while (type != null && type != Object.class) {
                for (Field field : type.getDeclaredFields()) {
                    Object value;
                    try {
                        field.setAccessible(true);
                        value = field.get(node);
                    } catch (Throwable ignored) {
                        continue;
                    }
                    if (value == null || value instanceof CharSequence
                            || value instanceof Number || value instanceof Boolean
                            || value instanceof java.util.Collection
                            || value.getClass().isArray()) {
                        continue;
                    }
                    queue.add(new Object[]{value, depth + 1});
                }
                type = type.getSuperclass();
            }
        }
        return null;
    }

    private static boolean isCaptureViewModel(Object node) {
        try {
            Object store = readField(node, "b");
            if (store == null) {
                return false;
            }
            Object root = invokeFunction0(readField(store, "a"));
            return root instanceof File;
        } catch (Throwable ignored) {
            return false;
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

        }
    }
}
