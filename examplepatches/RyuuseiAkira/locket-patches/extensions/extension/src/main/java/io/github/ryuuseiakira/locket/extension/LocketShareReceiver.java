// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketShareReceiver.java
// Java / Android API 26+ / ACTION_SEND receiver staging external image/video shares into Locket POSTCAPTURE

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.content.ClipData;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.media.ExifInterface;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Handles incoming Android {@link Intent#ACTION_SEND} image and video intents targeting
 * {@code MainActivity}, stages the {@code content://} payload safely into
 * {@code cacheDir/locket_shared_media/} on a background daemon I/O thread before temporary URI
 * grants expire, and delivers the prepared media into Locket's {@code POSTCAPTURE} composer once
 * both {@link LocketAppLock#isLocked()} is {@code false} and {@code Home} has mounted
 * ({@link LocketBridgeDispatcher#onConsumeEvents(Object, boolean)}).
 */
@SuppressWarnings("unused")
public final class LocketShareReceiver {

    public static final long MAX_SHARED_BYTES = 50L * 1024L * 1024L;

    private static final String CACHE_DIR_NAME = "locket_shared_media";
    private static final long STALE_FILE_MAX_AGE_MS = 24L * 60L * 60L * 1000L;
    private static final int MAX_CACHED_FILES = 5;
    private static final long DELIVERY_SETTLE_MS = 140L;
    private static final int COPY_BUFFER_SIZE = 16384;
    private static final int MAX_CAPTION_LENGTH = 5000;
    private static final int FALLBACK_IMAGE_DIM = 1080;

    private static final Object LOCK = new Object();
    private static final AtomicLong SHARE_GEN = new AtomicLong(0L);
    private static final AtomicInteger FILE_SEQ = new AtomicInteger(0);
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketShareIO");
        t.setDaemon(true);
        return t;
    });

    private static volatile Handler mainHandler;
    private static boolean homeReady;
    private static String pendingPayloadJson;
    private static Runnable pendingFlushTask;

    private LocketShareReceiver() {
    }

    /** Called from {@link LocketPatchesSettings#recordLaunchIntent} on every {@code MainActivity.onCreate}. */
    static void onMainActivityCreated() {
        synchronized (LOCK) {
            homeReady = false;
        }
    }

    /** Called from {@link LocketBridgeDispatcher#onConsumeEvents(Object, boolean)} when {@code Home} mounts. */
    static void onHomeReady() {
        boolean hasPending;
        synchronized (LOCK) {
            homeReady = true;
            hasPending = pendingPayloadJson != null;
        }
        if (hasPending) {
            flushPendingIfReady(DELIVERY_SETTLE_MS);
        }
    }

    /** Called from {@link LocketBridgeDispatcher#onAddListener(Object, String)} once the JS bridge attaches. */
    static void onJsBridgeAttached() {
        boolean hasPending;
        synchronized (LOCK) {
            hasPending = pendingPayloadJson != null;
        }
        if (hasPending) {
            flushPendingIfReady(150L);
        }
    }

    /** Attempts to deliver any queued share payload if {@code Home} is ready and App Lock is unlocked. */
    public static void flushPendingIfReady() {
        flushPendingIfReady(DELIVERY_SETTLE_MS);
    }

    /**
     * Inspects {@code intent} for an {@link Intent#ACTION_SEND} image/video share.
     *
     * <p>Clears {@code ACTION_SEND} / {@code EXTRA_STREAM} / {@code ClipData} immediately so
     * {@code MainActivity.onResume()} never re-processes the same share, then copies the
     * {@code content://} stream asynchronously on {@link #IO_EXECUTOR}.
     *
     * @return {@code true} if {@code intent} was an active {@code ACTION_SEND} handled here.
     */
    public static boolean handleShareIntent(Activity activity, Intent intent) {
        if (activity == null || intent == null) {
            return false;
        }
        if (!Intent.ACTION_SEND.equals(intent.getAction())) {
            return false;
        }
        if ((intent.getFlags() & Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0) {
            clearShareIntent(intent);
            return false;
        }
        if (LocketPatchesSettings.getAppContext() == null) {
            LocketPatchesSettings.init(activity);
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.SHARE_TO_LOCKET)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.SHARE_TO_LOCKET)) {
            clearShareIntent(intent);
            return false;
        }

        final Uri streamUri = extractStreamUri(intent);
        final String caption = sanitizeCaption(extractExtraText(intent));
        String rawMime = intent.getType();

        // Clear immediately so onResume / config changes never re-consume the share intent.
        clearShareIntent(intent);

        if (streamUri == null) {
            LocketPatchesLogger.debug("Share", "Ignoring ACTION_SEND without EXTRA_STREAM or ClipData URI");
            return true;
        }
        if (!"content".equalsIgnoreCase(streamUri.getScheme())) {
            LocketPatchesLogger.warn("Share", "Rejected non-content:// share URI scheme: " + streamUri.getScheme());
            postToast(activity.getApplicationContext(), "Unsupported shared media source");
            return true;
        }

        final Context appCtx = activity.getApplicationContext() != null
                ? activity.getApplicationContext()
                : activity;
        String resolvedFromCr = null;
        if (needsContentResolverMimeLookup(rawMime)) {
            try {
                ContentResolver cr = appCtx.getContentResolver();
                if (cr != null) {
                    resolvedFromCr = cr.getType(streamUri);
                }
            } catch (RuntimeException ignored) {
            }
        }
        final String mimeType = resolveEffectiveMime(rawMime, resolvedFromCr);
        final boolean isImage = isImageMime(mimeType);
        final boolean isVideo = isVideoMime(mimeType);
        if (!isImage && !isVideo) {
            LocketPatchesLogger.debug("Share", "Ignoring unsupported share MIME type: " + mimeType);
            return true;
        }

        final long gen = SHARE_GEN.incrementAndGet();
        synchronized (LOCK) {
            pendingPayloadJson = null;
        }

        IO_EXECUTOR.execute(() -> stageAndQueueShare(appCtx, streamUri, mimeType, isVideo, caption, gen));
        return true;
    }

    /** Clears {@code ACTION_SEND} fields from {@code intent} so resumed or recreated activities never replay it. */
    static void clearShareIntent(Intent intent) {
        if (intent == null) {
            return;
        }
        intent.setAction(null);
        intent.removeExtra(Intent.EXTRA_STREAM);
        intent.removeExtra(Intent.EXTRA_TEXT);
        intent.setClipData(null);
    }

    private static void stageAndQueueShare(
            Context appCtx,
            Uri streamUri,
            String mimeType,
            boolean isVideo,
            String caption,
            long gen
    ) {
        File cacheRoot = appCtx.getCacheDir();
        if (cacheRoot == null) {
            postToast(appCtx, "Unable to read shared media");
            return;
        }
        File shareDir = new File(cacheRoot, CACHE_DIR_NAME);
        if (!shareDir.exists() && !shareDir.mkdirs()) {
            LocketPatchesLogger.warn("Share", "Failed creating cache dir: " + shareDir.getAbsolutePath());
            postToast(appCtx, "Unable to stage shared media");
            return;
        }

        long nowMs = System.currentTimeMillis();
        String ext = resolveExtensionForMime(mimeType, isVideo);
        String fileName = "share_" + nowMs + "_" + FILE_SEQ.incrementAndGet() + ext;
        File targetFile = new File(shareDir, fileName);

        int copyResult = copyStreamWithLimit(appCtx, streamUri, targetFile);
        if (copyResult == COPY_TOO_LARGE) {
            deleteQuietly(targetFile);
            postToast(appCtx, "Shared file exceeds 50 MiB limit");
            return;
        }
        if (copyResult != COPY_OK || !targetFile.isFile() || targetFile.length() <= 0L) {
            deleteQuietly(targetFile);
            postToast(appCtx, "Unable to read shared media");
            return;
        }

        pruneStaleCacheFiles(shareDir, targetFile, nowMs);

        final String payloadJson;
        if (isVideo) {
            double durationSec = extractVideoDurationSec(targetFile);
            long fileSize = targetFile.length();
            payloadJson = buildVideoPayloadJson(targetFile, durationSec, fileSize, caption);
        } else {
            int[] dims = extractOrientedImageDimensions(targetFile);
            payloadJson = buildImagePayloadJson(targetFile, dims[0], dims[1], caption);
        }

        if (payloadJson.isEmpty()) {
            deleteQuietly(targetFile);
            postToast(appCtx, "Unable to prepare shared media");
            return;
        }

        synchronized (LOCK) {
            if (gen != SHARE_GEN.get()) {
                deleteQuietly(targetFile);
                return;
            }
            pendingPayloadJson = payloadJson;
        }
        LocketPatchesLogger.info("Share", "Staged shared " + (isVideo ? "video" : "image")
                + " (" + targetFile.length() + " B)");
        flushPendingIfReady(DELIVERY_SETTLE_MS);
    }

    private static void flushPendingIfReady(long delayMs) {
        Handler h = resolveMainHandler();
        if (h == null) {
            return;
        }
        Runnable prev;
        Runnable task = () -> deliverPendingOnMain();
        synchronized (LOCK) {
            if (pendingPayloadJson == null) {
                return;
            }
            prev = pendingFlushTask;
            pendingFlushTask = task;
        }
        if (prev != null) {
            h.removeCallbacks(prev);
        }
        if (delayMs > 0L) {
            h.postDelayed(task, delayMs);
        } else {
            h.post(task);
        }
    }

    private static void deliverPendingOnMain() {
        synchronized (LOCK) {
            pendingFlushTask = null;
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.SHARE_TO_LOCKET)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.SHARE_TO_LOCKET)) {
            synchronized (LOCK) {
                pendingPayloadJson = null;
            }
            return;
        }
        if (LocketAppLock.isLocked()) {
            LocketPatchesLogger.debug("Share", "Holding shared media until App Lock is unlocked");
            return;
        }

        final String payload;
        final boolean isHomeReady;
        synchronized (LOCK) {
            payload = pendingPayloadJson;
            isHomeReady = homeReady;
        }
        if (payload == null || payload.isEmpty()) {
            return;
        }
        if (LocketJsChannel.getAttachedModule() == null) {
            LocketPatchesLogger.debug("Share", "Holding shared media until JS bridge attaches");
            return;
        }
        if (!isHomeReady) {
            // If Locket is already mounted on History/Chat, navigate to Home so Home mounts & triggers onHomeReady().
            LocketJsChannel.emit("navigate", "Home", 0.0d);
            return;
        }

        LocketJsChannel.emit("navigate", "Home", 0.0d);
        boolean sent = LocketJsChannel.emitJson("draft", payload);
        if (sent) {
            synchronized (LOCK) {
                if (payload.equals(pendingPayloadJson)) {
                    pendingPayloadJson = null;
                }
            }
            LocketPatchesLogger.info("Share", "Delivered shared media into Locket POSTCAPTURE");
        }
    }

    private static final int COPY_OK = 0;
    private static final int COPY_ERROR = 1;
    private static final int COPY_TOO_LARGE = 2;

    private static int copyStreamWithLimit(Context appCtx, Uri streamUri, File targetFile) {
        ContentResolver cr = appCtx.getContentResolver();
        if (cr == null) {
            return COPY_ERROR;
        }
        InputStream in = null;
        try {
            in = cr.openInputStream(streamUri);
            if (in == null) {
                return COPY_ERROR;
            }
            long total = 0L;
            try (FileOutputStream fos = new FileOutputStream(targetFile)) {
                byte[] buf = new byte[COPY_BUFFER_SIZE];
                int n;
                while ((n = in.read(buf)) >= 0) {
                    if (n == 0) {
                        continue;
                    }
                    total += n;
                    if (total > MAX_SHARED_BYTES) {
                        LocketPatchesLogger.warn("Share", "Rejected shared media exceeding 50 MiB limit");
                        return COPY_TOO_LARGE;
                    }
                    fos.write(buf, 0, n);
                }
                fos.flush();
            }
            return total > 0L ? COPY_OK : COPY_ERROR;
        } catch (IOException | RuntimeException ex) {
            LocketPatchesLogger.warn("Share", "Failed copying shared content:// stream: " + ex.getMessage());
            return COPY_ERROR;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    private static int[] extractOrientedImageDimensions(File imageFile) {
        int width = 0;
        int height = 0;
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(imageFile.getAbsolutePath(), opts);
            width = Math.max(0, opts.outWidth);
            height = Math.max(0, opts.outHeight);
        } catch (RuntimeException ignored) {
        }
        try {
            // ExifInterface(String) is API 5+ (API 26 safe; never use ExifInterface(File) which is API 29).
            ExifInterface exif = new ExifInterface(imageFile.getAbsolutePath());
            int orientation = exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
            );
            if (orientation == ExifInterface.ORIENTATION_ROTATE_90
                    || orientation == ExifInterface.ORIENTATION_ROTATE_270
                    || orientation == ExifInterface.ORIENTATION_TRANSPOSE
                    || orientation == ExifInterface.ORIENTATION_TRANSVERSE) {
                int tmp = width;
                width = height;
                height = tmp;
            }
        } catch (IOException | RuntimeException ignored) {
        }
        if (width <= 0 || height <= 0) {
            width = FALLBACK_IMAGE_DIM;
            height = FALLBACK_IMAGE_DIM;
        }
        return new int[]{width, height};
    }

    private static double extractVideoDurationSec(File videoFile) {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(videoFile.getAbsolutePath());
            String durMsStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            if (durMsStr != null && !durMsStr.trim().isEmpty()) {
                long ms = Long.parseLong(durMsStr.trim());
                if (ms > 0L) {
                    return ms / 1000.0d;
                }
            }
        } catch (RuntimeException ignored) {
        } finally {
            // Always use release() rather than AutoCloseable.close() (API 29) for Android API 26 safety.
            try {
                retriever.release();
            } catch (IOException | RuntimeException ignored) {
            }
        }
        return 0.0d;
    }

    @SuppressWarnings("deprecation")
    private static Uri extractStreamUri(Intent intent) {
        try {
            Object extra = intent.getParcelableExtra(Intent.EXTRA_STREAM);
            if (extra instanceof Uri) {
                return (Uri) extra;
            }
        } catch (RuntimeException ignored) {
        }
        try {
            ClipData clip = intent.getClipData();
            if (clip != null && clip.getItemCount() > 0) {
                ClipData.Item item = clip.getItemAt(0);
                if (item != null && item.getUri() != null) {
                    return item.getUri();
                }
            }
        } catch (RuntimeException ignored) {
        }
        return null;
    }

    private static String extractExtraText(Intent intent) {
        try {
            CharSequence seq = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
            if (seq != null) {
                return seq.toString();
            }
            return intent.getStringExtra(Intent.EXTRA_TEXT);
        } catch (RuntimeException ignored) {
            return "";
        }
    }

    /**
     * Builds the pure-JSON {@code cameraRollImage} payload for {@code LocketJsChannel.emitJson("draft", json)}.
     * Intentionally omits {@code draftId} so Moment Drafts shows no {@code DRAFT} badge and never auto-deletes.
     */
    public static String buildImagePayloadJson(File file, int width, int height, String caption) {
        if (file == null) {
            return "";
        }
        String absPath = file.getAbsolutePath();
        int safeW = Math.max(0, width);
        int safeH = Math.max(0, height);
        String safeCaption = sanitizeCaption(caption);
        StringBuilder sb = new StringBuilder(160 + absPath.length() + safeCaption.length());
        sb.append("{\"type\":\"cameraRollImage\",\"uri\":\"");
        appendEscapedJson(sb, "file://" + absPath);
        sb.append("\",\"width\":").append(safeW);
        sb.append(",\"height\":").append(safeH);
        sb.append(",\"crop\":null,\"caption\":\"");
        appendEscapedJson(sb, safeCaption);
        sb.append("\"}");
        return sb.toString();
    }

    /**
     * Builds the pure-JSON {@code capturedVideo} payload for {@code LocketJsChannel.emitJson("draft", json)}.
     * Intentionally omits {@code draftId} so Moment Drafts shows no {@code DRAFT} badge and never auto-deletes.
     */
    public static String buildVideoPayloadJson(File file, double durationSec, long fileSize, String caption) {
        if (file == null) {
            return "";
        }
        String absPath = file.getAbsolutePath();
        double safeDur = (Double.isNaN(durationSec) || Double.isInfinite(durationSec) || durationSec < 0.0d)
                ? 0.0d
                : durationSec;
        long safeSize = Math.max(0L, fileSize);
        String safeCaption = sanitizeCaption(caption);
        StringBuilder sb = new StringBuilder(180 + absPath.length() * 2 + safeCaption.length());
        sb.append("{\"type\":\"capturedVideo\",\"croppedUri\":\"");
        appendEscapedJson(sb, absPath);
        sb.append("\",\"uri\":\"");
        appendEscapedJson(sb, "file://" + absPath);
        sb.append("\",\"duration\":").append(formatFiniteDouble(safeDur));
        sb.append(",\"fileSize\":").append(safeSize);
        sb.append(",\"caption\":\"");
        appendEscapedJson(sb, safeCaption);
        sb.append("\"}");
        return sb.toString();
    }

    static boolean isImageMime(String mimeType) {
        return mimeType != null && mimeType.trim().toLowerCase(Locale.US).startsWith("image/");
    }

    static boolean isVideoMime(String mimeType) {
        return mimeType != null && mimeType.trim().toLowerCase(Locale.US).startsWith("video/");
    }

    static boolean needsContentResolverMimeLookup(String rawMime) {
        String trimmed = rawMime == null ? "" : rawMime.trim();
        return trimmed.isEmpty() || "*/*".equals(trimmed) || trimmed.endsWith("/*");
    }

    static String resolveEffectiveMime(String rawMime, String resolvedFromCr) {
        String fallback = rawMime == null ? "" : rawMime.trim();
        if (!needsContentResolverMimeLookup(fallback)) {
            return fallback;
        }
        if (resolvedFromCr != null) {
            String candidate = resolvedFromCr.trim();
            if (isImageMime(candidate) || isVideoMime(candidate)) {
                return candidate;
            }
        }
        return fallback;
    }

    static String resolveExtensionForMime(String mimeType, boolean isVideo) {
        if (mimeType != null) {
            String lower = mimeType.trim().toLowerCase(Locale.US);
            if (isVideo) {
                if ("video/webm".equals(lower)) {
                    return ".webm";
                }
                if ("video/quicktime".equals(lower)) {
                    return ".mov";
                }
                return ".mp4";
            }
            if ("image/png".equals(lower)) {
                return ".png";
            }
            if ("image/webp".equals(lower)) {
                return ".webp";
            }
            if ("image/heic".equals(lower) || "image/heif".equals(lower)) {
                return ".heic";
            }
            return ".jpg";
        }
        return isVideo ? ".mp4" : ".jpg";
    }

    static void pruneStaleCacheFiles(File dir, File keepFile, long nowMs) {
        if (dir == null || !dir.isDirectory()) {
            return;
        }
        File[] files = dir.listFiles();
        if (files == null || files.length == 0) {
            return;
        }
        Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        int kept = 0;
        for (File f : files) {
            if (f == null || !f.isFile()) {
                continue;
            }
            if (keepFile != null && keepFile.getName().equals(f.getName())) {
                kept++;
                continue;
            }
            long ageMs = nowMs - f.lastModified();
            if (ageMs > STALE_FILE_MAX_AGE_MS || kept >= MAX_CACHED_FILES) {
                deleteQuietly(f);
            } else {
                kept++;
            }
        }
    }

    static String sanitizeCaption(String raw) {
        if (raw == null) {
            return "";
        }
        if (raw.length() > MAX_CAPTION_LENGTH) {
            return raw.substring(0, MAX_CAPTION_LENGTH);
        }
        return raw;
    }

    static String escapeJsonString(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(input.length() + 8);
        appendEscapedJson(sb, input);
        return sb.toString();
    }

    private static void appendEscapedJson(StringBuilder sb, String input) {
        if (input == null || input.isEmpty()) {
            return;
        }
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format(Locale.US, "\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                    break;
            }
        }
    }

    private static String formatFiniteDouble(double value) {
        if (value == 0.0d) {
            return "0";
        }
        long asLong = (long) value;
        if ((double) asLong == value) {
            return Long.toString(asLong);
        }
        return String.format(Locale.US, "%.3f", value);
    }

    private static void deleteQuietly(File file) {
        if (file != null && file.exists()) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }

    private static Handler resolveMainHandler() {
        Handler h = mainHandler;
        if (h == null) {
            Looper looper = Looper.getMainLooper();
            if (looper == null) {
                return null;
            }
            h = new Handler(looper);
            mainHandler = h;
        }
        return h;
    }

    private static void postToast(final Context ctx, final String message) {
        if (ctx == null || message == null || message.isEmpty()) {
            return;
        }
        Handler h = resolveMainHandler();
        if (h == null) {
            return;
        }
        h.post(() -> {
            try {
                Context app = ctx.getApplicationContext();
                Toast.makeText(app != null ? app : ctx, message, Toast.LENGTH_SHORT).show();
            } catch (RuntimeException ignored) {
            }
        });
    }
}
