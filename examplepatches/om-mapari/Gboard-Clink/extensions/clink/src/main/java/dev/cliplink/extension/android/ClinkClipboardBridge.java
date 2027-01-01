package dev.cliplink.extension.android;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import dev.cliplink.extension.core.ClinkServer;
import dev.cliplink.extension.sync.Hashes;
import dev.cliplink.extension.sync.ImageHeader;
import dev.cliplink.extension.sync.ImageLimits;
import dev.cliplink.extension.sync.SyncCore;
import dev.cliplink.extension.sync.TextClip;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Comparator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Connects the phone clipboard with the sync logic and the server.
 *
 * <p>Local copies are read on a worker thread and sent. Remote clips are checked and then written
 * to the clipboard on the main thread. The class never logs clipboard content. It logs only
 * decisions and hash prefixes.
 *
 * <p>Gboard is the default keyboard. So the service in the Gboard process may read the clipboard
 * while it runs in the background.
 */
final class ClinkClipboardBridge {
    private static final String TAG = "ClipboardLink";
    private static final String SENSITIVE_EXTRA = "android.content.extra.IS_SENSITIVE";
    private static final int KEEP_MEDIA_FILES = 8;
    private static final int MAX_PENDING_HISTORY_IMAGES = 4;
    private static final long MAX_HISTORY_IMAGE_AGE_MS = 30_000L;
    private static final long HISTORY_CLOCK_TOLERANCE_MS = 2_000L;

    private static final class PendingOfflineClip {
        final String text;
        final Uri imageUri;
        final String hash;

        private PendingOfflineClip(String text, Uri imageUri, String hash) {
            this.text = text;
            this.imageUri = imageUri;
            this.hash = hash;
        }
    }

    private final Context context;
    private final SyncCore core;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Object mediaLock = new Object();
    private final Object pendingLock = new Object();
    private final AtomicInteger pendingHistoryImages = new AtomicInteger();
    private PendingOfflineClip pendingOffline;
    private volatile boolean stopped;
    private volatile ClinkServer server;
    private ClipboardManager clipboard;
    private ClipboardManager.OnPrimaryClipChangedListener listener;

    ClinkClipboardBridge(Context context, SyncCore core) {
        this.context = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        this.core = core;
    }

    /** Starts to watch the clipboard. Call it after the server runs. */
    void start(ClinkServer runningServer) {
        if (stopped) {
            return;
        }
        this.server = runningServer;
        clipboard = context.getSystemService(ClipboardManager.class);
        if (clipboard == null) {
            return;
        }
        listener = () -> {
            if (!stopped) {
                try {
                    worker.execute(this::handleLocalChange);
                } catch (RejectedExecutionException ignored) {
                    // Bridge is stopping.
                }
            }
        };
        clipboard.addPrimaryClipChangedListener(listener);
        // Remember what the clipboard holds now, so that an old clip is not sent.
        try {
            worker.execute(this::seedFromCurrentClip);
        } catch (RejectedExecutionException ignored) {
            // Bridge is stopping.
        }
    }

    void stop() {
        stopped = true;
        synchronized (pendingLock) {
            pendingOffline = null;
        }
        if (clipboard != null && listener != null) {
            try {
                clipboard.removePrimaryClipChangedListener(listener);
            } catch (RuntimeException ignored) {
                // Already removed.
            }
        }
        listener = null;
        server = null;
        worker.shutdownNow();
    }

    /** Sends the latest clipboard item copied while offline once a session opens. */
    void flushPendingOnReconnect() {
        if (stopped) {
            return;
        }
        try {
            worker.execute(this::sendPendingOfflineClip);
        } catch (RejectedExecutionException ignored) {
            // Bridge is stopping.
        }
    }

    private void sendPendingOfflineClip() {
        ClinkServer current = server;
        if (stopped || current == null || !ClinkService.isOnline()) {
            return;
        }
        PendingOfflineClip pending;
        synchronized (pendingLock) {
            pending = pendingOffline;
            pendingOffline = null;
        }
        if (pending == null) {
            return;
        }
        if (pending.text != null) {
            current.sendClipText(TextClip.newClipId(), pending.hash, core.nextTimestamp(), pending.text);
            return;
        }
        if (pending.imageUri != null && ClinkPrefs.isSyncImages(context)) {
            byte[] bytes = readLimited(pending.imageUri);
            if (bytes == null) {
                return;
            }
            ImageHeader header;
            try {
                header = ImageHeader.parse(bytes);
            } catch (ImageHeader.FormatException unsupported) {
                return;
            }
            if (!ImageLimits.isAllowedMime(header.mime)
                    || !ImageLimits.isValidDimensions(header.width, header.height)) {
                return;
            }
            String hash = Hashes.sha256Hex(bytes);
            if (!hash.equals(pending.hash)) {
                return;
            }
            current.sendClipImage(TextClip.newClipId(), hash, core.nextTimestamp(), header.mime,
                    header.width, header.height, bytes);
        }
    }

    // ---- Local copy: phone -> computer ----

    private void seedFromCurrentClip() {
        try {
            ClipData clip = clipboard.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0 || isSensitive(clip.getDescription())) {
                return;
            }
            ClipData.Item item = clip.getItemAt(0);
            CharSequence text = item.getText();
            if (item.getUri() == null && text != null && text.length() > 0) {
                core.seedLocal(Hashes.sha256Hex(text.toString()), null);
            }
        } catch (RuntimeException ignored) {
            // The clipboard is not readable now. The next change sets the state.
        }
    }

    private void handleLocalChange() {
        ClinkServer current = server;
        if (current == null) {
            return;
        }
        try {
            ClipData clip = clipboard.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) {
                return;
            }
            ClipDescription description = clip.getDescription();
            if (isSensitive(description)) {
                Log.d(TAG, "local clip skipped: marked sensitive");
                return;
            }
            ClipData.Item item = clip.getItemAt(0);
            Uri uri = item.getUri();
            if (isContentUri(uri) && (hasImageMime(description) || hasProviderImageMime(uri))) {
                if (!isReceivedImage(uri)) {
                    sendLocalImage(current, uri);
                }
                return;
            }
            CharSequence text = item.getText();
            if (text != null) {
                sendLocalText(current, text.toString());
            }
        } catch (RuntimeException failure) {
            Log.w(TAG, "local clip not read: " + failure.getClass().getSimpleName());
        }
    }

    static boolean isRecentHistoryEntry(long timestamp) {
        long now = System.currentTimeMillis();
        return timestamp > 0 && timestamp >= now - MAX_HISTORY_IMAGE_AGE_MS
                && timestamp <= now + HISTORY_CLOCK_TOLERANCE_MS;
    }

    void captureHistoryImage(Uri uri, long timestamp) {
        if (!isContentUri(uri) || isReceivedImage(uri)) {
            return;
        }
        if (pendingHistoryImages.incrementAndGet() > MAX_PENDING_HISTORY_IMAGES) {
            pendingHistoryImages.decrementAndGet();
            return;
        }
        try {
            worker.execute(() -> {
                try {
                    ClinkServer current = server;
                    if (current != null && isRecentHistoryEntry(timestamp)
                            && ClinkService.isHistoryImageCaptureActive(this)
                            && (clipboard == null || !isSensitive(clipboard.getPrimaryClipDescription()))) {
                        // History rows can have a generic provider MIME type. Validate the bytes.
                        sendLocalImage(current, uri);
                    }
                } catch (RuntimeException failure) {
                    Log.d(TAG, "history image not read: " + failure.getClass().getSimpleName());
                } finally {
                    pendingHistoryImages.decrementAndGet();
                }
            });
        } catch (RejectedExecutionException stopped) {
            pendingHistoryImages.decrementAndGet();
        }
    }

    private static boolean isContentUri(Uri uri) {
        return uri != null && "content".equals(uri.getScheme())
                && uri.getAuthority() != null && !uri.getAuthority().isEmpty()
                && uri.getAuthority().indexOf('@') == -1;
    }

    private boolean isReceivedImage(Uri uri) {
        return ClinkMediaProvider.AUTHORITY.equals(uri.getAuthority());
    }

    private boolean hasProviderImageMime(Uri uri) {
        try {
            String type = context.getContentResolver().getType(uri);
            return type != null && type.startsWith("image/");
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private void sendLocalText(ClinkServer current, String text) {
        SyncCore.LocalDecision decision = core.onLocalText(text);
        if (!decision.send) {
            if ("offline".equals(decision.reason)) {
                synchronized (pendingLock) {
                    pendingOffline = new PendingOfflineClip(text, null, TextClip.sha256Hex(text));
                }
            }
            Log.d(TAG, "local text not sent: " + decision.reason);
            return;
        }
        synchronized (pendingLock) {
            pendingOffline = null;
        }
        current.sendClipText(decision.clipId, TextClip.sha256Hex(text), decision.ts, text);
    }

    private void sendLocalImage(ClinkServer current, Uri uri) {
        byte[] bytes = readLimited(uri);
        if (bytes == null) {
            return;
        }
        ImageHeader header;
        try {
            header = ImageHeader.parse(bytes);
        } catch (ImageHeader.FormatException unsupported) {
            Log.d(TAG, "local image not sent: unsupported format");
            return;
        }
        if (!ImageLimits.isAllowedMime(header.mime)
                || !ImageLimits.isValidDimensions(header.width, header.height)) {
            Log.d(TAG, "local image not sent: outside the limits");
            return;
        }
        String hash = Hashes.sha256Hex(bytes);
        SyncCore.LocalDecision decision = core.onLocalChange(SyncCore.Kind.IMAGE, hash, null);
        if (!decision.send) {
            if ("offline".equals(decision.reason)) {
                synchronized (pendingLock) {
                    pendingOffline = new PendingOfflineClip(null, uri, hash);
                }
            }
            Log.d(TAG, "local image not sent: " + decision.reason);
            return;
        }
        synchronized (pendingLock) {
            pendingOffline = null;
        }
        current.sendClipImage(decision.clipId, hash, decision.ts, header.mime, header.width,
                header.height, bytes);
    }

    /** Reads at most the image size limit. Returns null when the data is larger or unreadable. */
    private byte[] readLimited(Uri uri) {
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) {
                return null;
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[64 * 1024];
            long total = 0;
            int read;
            while ((read = in.read(buffer)) >= 0) {
                total += read;
                if (total > ImageLimits.MAX_IMAGE_BYTES) {
                    Log.d(TAG, "local image not sent: too large");
                    return null;
                }
                out.write(buffer, 0, read);
            }
            return total == 0 ? null : out.toByteArray();
        } catch (IOException | RuntimeException failure) {
            Log.d(TAG, "local image not read: " + failure.getClass().getSimpleName());
            return null;
        }
    }

    private static boolean hasImageMime(ClipDescription description) {
        return description != null && description.hasMimeType("image/*");
    }

    private static boolean isSensitive(ClipDescription description) {
        try {
            return description != null && description.getExtras() != null
                    && description.getExtras().getBoolean(SENSITIVE_EXTRA, false);
        } catch (RuntimeException ignored) {
            return true;
        }
    }

    // ---- Remote clip: computer -> phone ----

    void onRemoteText(String id, String origin, String hash, String text) {
        if (!TextClip.isSendable(text) || !hash.equals(TextClip.sha256Hex(text))) {
            Log.d(TAG, "remote text skipped: bad content");
            return;
        }
        SyncCore.RemoteDecision decision = core.onRemoteClip(id, origin, hash, SyncCore.Kind.TEXT);
        if (!decision.apply) {
            Log.d(TAG, "remote text skipped: " + decision.reason);
            return;
        }
        synchronized (pendingLock) {
            pendingOffline = null;
        }
        core.markApplied(SyncCore.Kind.TEXT, hash, null);
        writeClip(ClipData.newPlainText("Clink", text));
    }

    void onRemoteImage(String id, String origin, String hash, String mime, int width, int height,
            byte[] bytes) {
        ImageHeader header;
        try {
            header = ImageHeader.parse(bytes);
        } catch (ImageHeader.FormatException unsupported) {
            Log.d(TAG, "remote image skipped: unreadable header");
            return;
        }
        if (!header.mime.equals(mime) || header.width != width || header.height != height
                || !hash.equals(Hashes.sha256Hex(bytes))) {
            Log.d(TAG, "remote image skipped: header or hash differs");
            return;
        }
        SyncCore.RemoteDecision decision = core.onRemoteClip(id, origin, hash, SyncCore.Kind.IMAGE);
        if (!decision.apply) {
            Log.d(TAG, "remote image skipped: " + decision.reason);
            return;
        }
        File file;
        try {
            file = saveMedia(hash, mime, bytes);
        } catch (IOException failure) {
            Log.w(TAG, "remote image not saved");
            return;
        }
        Uri uri = ClinkMediaProvider.uriFor(file.getName());
        synchronized (pendingLock) {
            pendingOffline = null;
        }
        core.markApplied(SyncCore.Kind.IMAGE, hash, null);
        writeClip(ClipData.newUri(context.getContentResolver(), "Clink image", uri));
    }

    private void writeClip(ClipData clip) {
        main.post(() -> {
            try {
                if (!stopped && clipboard != null) {
                    clipboard.setPrimaryClip(clip);
                }
            } catch (RuntimeException failure) {
                Log.w(TAG, "clipboard not written: " + failure.getClass().getSimpleName());
            }
        });
    }

    private File saveMedia(String hash, String mime, byte[] bytes) throws IOException {
        synchronized (mediaLock) {
            String extension = "image/png".equals(mime) ? "png"
                    : "image/jpeg".equals(mime) ? "jpg"
                    : "image/webp".equals(mime) ? "webp" : "gif";
            File dir = ClinkStorage.mediaDir(context);
            File file = new File(dir, hash.substring(0, 32) + "." + extension);
            try (FileOutputStream out = new FileOutputStream(file)) {
                out.write(bytes);
            }
            trimMedia(dir, file);
            return file;
        }
    }

    /** Keeps the newest files only. Never deletes the file that was just written. */
    private static void trimMedia(File dir, File keep) {
        File[] files = dir.listFiles();
        if (files == null || files.length <= KEEP_MEDIA_FILES) {
            return;
        }
        Arrays.sort(files, Comparator.comparingLong(File::lastModified).reversed());
        for (int i = KEEP_MEDIA_FILES; i < files.length; i++) {
            if (!files[i].equals(keep)) {
                //noinspection ResultOfMethodCallIgnored
                files[i].delete();
            }
        }
    }
}
