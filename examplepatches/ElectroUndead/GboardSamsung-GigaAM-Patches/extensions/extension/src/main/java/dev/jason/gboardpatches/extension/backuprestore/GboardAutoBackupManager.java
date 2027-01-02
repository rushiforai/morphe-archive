package dev.jason.gboardpatches.extension.backuprestore;

import android.content.ContentResolver;
import android.content.Context;
import android.content.UriPermission;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.DocumentsContract;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import dev.jason.gboardpatches.extension.diagnostics.GboardLogManager;
import dev.jason.gboardpatches.extension.flagsettings.GboardFlagRuntimeContext;

/**
 * Lazy, zero-battery-overhead scheduled auto-backup runner backed by a persisted SAF folder.
 *
 * <p>Checks at most once every 15 minutes in memory when the IME hides or settings resume.
 * When the configured interval (daily / weekly / monthly) has elapsed, writes a standard
 * {@code gboard.patches.backup} JSON file on a background thread and rotates older auto-backups
 * to keep the newest {@link #MAX_RETAINED_BACKUPS} copies.
 */
public final class GboardAutoBackupManager {
    static final String FILE_PREFIX = "gboard-patches-auto-backup-";
    static final String FILE_EXTENSION = ".json";
    static final String JSON_MIME_TYPE = "application/json";
    static final int MAX_RETAINED_BACKUPS = 3;
    private static final long MEMORY_CHECK_THROTTLE_MS = 15L * 60L * 1000L;

    private static final AtomicBoolean RUNNING = new AtomicBoolean(false);
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "gboard-auto-backup");
        thread.setDaemon(true);
        return thread;
    });
    private static volatile long nextMemoryCheckAtMs;

    public interface BackupCallback {
        void onComplete(boolean success, String errorMessage);
    }

    private GboardAutoBackupManager() {
    }

    public static void invalidateMemoryThrottle() {
        nextMemoryCheckAtMs = 0L;
    }

    /** Cheap lifecycle hook safe to call from IME hide or settings resume. */
    public static void maybeRunScheduledBackup(Context context) {
        if (context == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now < nextMemoryCheckAtMs) {
            return;
        }
        if (!GboardFlagRuntimeContext.isUserUnlocked(context)) {
            return;
        }
        nextMemoryCheckAtMs = now + MEMORY_CHECK_THROTTLE_MS;
        String schedule = GboardAutoBackupSettings.getSchedule(context);
        String treeUri = GboardAutoBackupSettings.getTreeUri(context);
        long lastSuccess = GboardAutoBackupSettings.getLastSuccessAt(context);
        long lastAttempt = GboardAutoBackupSettings.getLastAttemptAt(context);
        String lastError = GboardAutoBackupSettings.getLastError(context);
        if (!GboardAutoBackupSettings.isDue(
                schedule, treeUri, lastSuccess, lastAttempt, lastError, now)) {
            return;
        }
        if (!RUNNING.compareAndSet(false, true)) {
            return;
        }
        Context app = context.getApplicationContext();
        Context target = app != null ? app : context;
        WORKER.execute(() -> {
            try {
                runBackupInternal(target, now);
            } finally {
                RUNNING.set(false);
            }
        });
    }

    /** Manual trigger from Backup & Restore settings to verify or run auto-backup immediately. */
    public static void runBackupNowAsync(Context context, BackupCallback callback) {
        if (context == null) {
            dispatchCallback(callback, false, "no_context");
            return;
        }
        if (!GboardFlagRuntimeContext.isUserUnlocked(context)) {
            dispatchCallback(callback, false, "locked");
            return;
        }
        if (!RUNNING.compareAndSet(false, true)) {
            dispatchCallback(callback, false, "busy");
            return;
        }
        Context app = context.getApplicationContext();
        Context target = app != null ? app : context;
        long now = System.currentTimeMillis();
        WORKER.execute(() -> {
            boolean ok = false;
            String error = "";
            try {
                ok = runBackupInternal(target, now);
                if (!ok) {
                    error = GboardAutoBackupSettings.getLastError(target);
                }
            } finally {
                RUNNING.set(false);
            }
            dispatchCallback(callback, ok, error);
        });
    }

    static String buildBackupFileName(long timestampMs) {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd-HHmmss", Locale.US);
        return FILE_PREFIX + fmt.format(new Date(timestampMs)) + FILE_EXTENSION;
    }

    static List<BackupFileEntry> selectFilesToPrune(
            List<BackupFileEntry> entries, String keepDocId, int maxRetained) {
        List<BackupFileEntry> managed = new ArrayList<>();
        for (BackupFileEntry entry : entries) {
            if (entry != null && entry.displayName != null
                    && entry.displayName.startsWith(FILE_PREFIX)
                    && entry.displayName.endsWith(FILE_EXTENSION)) {
                managed.add(entry);
            }
        }
        managed.sort((a, b) -> {
            int cmp = Long.compare(b.lastModifiedMs, a.lastModifiedMs);
            if (cmp != 0) {
                return cmp;
            }
            return b.displayName.compareTo(a.displayName);
        });
        List<BackupFileEntry> toDelete = new ArrayList<>();
        int kept = 0;
        for (BackupFileEntry entry : managed) {
            if (keepDocId != null && keepDocId.equals(entry.documentId)) {
                kept++;
                continue;
            }
            if (kept < maxRetained) {
                kept++;
            } else {
                toDelete.add(entry);
            }
        }
        return toDelete;
    }

    private static boolean runBackupInternal(Context context, long nowMs) {
        String rawUri = GboardAutoBackupSettings.getTreeUri(context);
        if (rawUri.isEmpty()) {
            GboardAutoBackupSettings.recordFailure(context, nowMs, "no_folder");
            return false;
        }
        try {
            Uri treeUri = Uri.parse(rawUri);
            ContentResolver resolver = context.getContentResolver();
            if (!hasPersistedWritePermission(resolver, treeUri)) {
                GboardAutoBackupSettings.recordFailure(context, nowMs, "permission_revoked");
                GboardLogManager.log("AutoBackup", "folder write permission missing");
                return false;
            }
            String json = GboardPatchesBackupManager.exportBackup(context);
            String treeDocId = DocumentsContract.getTreeDocumentId(treeUri);
            Uri parentDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, treeDocId);
            String fileName = buildBackupFileName(nowMs);
            Uri createdUri = DocumentsContract.createDocument(
                    resolver, parentDocUri, JSON_MIME_TYPE, fileName);
            if (createdUri == null) {
                throw new IOException("createDocument returned null");
            }
            try (OutputStream out = resolver.openOutputStream(createdUri, "wt")) {
                if (out == null) {
                    throw new IOException("openOutputStream returned null");
                }
                out.write(json.getBytes(StandardCharsets.UTF_8));
                out.flush();
            }
            String createdDocId = null;
            try {
                createdDocId = DocumentsContract.getDocumentId(createdUri);
            } catch (Throwable ignored) {
                // Best-effort ID match during rotation.
            }
            pruneOldBackupsSafely(resolver, treeUri, treeDocId, createdDocId);
            GboardAutoBackupSettings.recordSuccess(context, nowMs);
            GboardLogManager.log("AutoBackup", "saved " + fileName);
            return true;
        } catch (Throwable failure) {
            String msg = failure.getClass().getSimpleName();
            GboardAutoBackupSettings.recordFailure(context, nowMs, msg);
            GboardLogManager.logError("AutoBackup", "scheduled backup failed", failure);
            return false;
        }
    }

    private static boolean hasPersistedWritePermission(ContentResolver resolver, Uri treeUri) {
        if (resolver == null || treeUri == null) {
            return false;
        }
        String target = treeUri.toString();
        for (UriPermission perm : resolver.getPersistedUriPermissions()) {
            if (perm != null && perm.isWritePermission()
                    && target.equals(perm.getUri().toString())) {
                return true;
            }
        }
        return false;
    }

    private static void pruneOldBackupsSafely(
            ContentResolver resolver, Uri treeUri, String treeDocId, String keepDocId) {
        try {
            Uri childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, treeDocId);
            String[] projection = new String[] {
                    DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                    DocumentsContract.Document.COLUMN_LAST_MODIFIED
            };
            List<BackupFileEntry> entries = new ArrayList<>();
            try (Cursor cursor = resolver.query(childrenUri, projection, null, null, null)) {
                if (cursor == null) {
                    return;
                }
                while (cursor.moveToNext()) {
                    String docId = cursor.getString(0);
                    String name = cursor.getString(1);
                    long lastMod = cursor.getLong(2);
                    if (docId != null && name != null) {
                        entries.add(new BackupFileEntry(docId, name, lastMod));
                    }
                }
            }
            List<BackupFileEntry> toDelete =
                    selectFilesToPrune(entries, keepDocId, MAX_RETAINED_BACKUPS);
            for (BackupFileEntry entry : toDelete) {
                try {
                    Uri docUri = DocumentsContract.buildDocumentUriUsingTree(
                            treeUri, entry.documentId);
                    DocumentsContract.deleteDocument(resolver, docUri);
                } catch (Throwable ignored) {
                    // Best-effort cleanup; never fail a completed backup.
                }
            }
        } catch (Throwable ignored) {
            // Best-effort rotation; backup itself already succeeded.
        }
    }

    private static void dispatchCallback(
            BackupCallback callback, boolean success, String errorMessage) {
        if (callback == null) {
            return;
        }
        try {
            new Handler(Looper.getMainLooper()).post(
                    () -> callback.onComplete(success, errorMessage));
        } catch (Throwable ignored) {
            callback.onComplete(success, errorMessage);
        }
    }

    static final class BackupFileEntry {
        final String documentId;
        final String displayName;
        final long lastModifiedMs;

        BackupFileEntry(String documentId, String displayName, long lastModifiedMs) {
            this.documentId = documentId;
            this.displayName = displayName;
            this.lastModifiedMs = lastModifiedMs;
        }
    }
}
