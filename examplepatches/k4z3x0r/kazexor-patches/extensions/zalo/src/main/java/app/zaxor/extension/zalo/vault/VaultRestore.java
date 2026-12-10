/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.vault;

import android.content.Context;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.List;
import java.util.Map;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.vault.crypto.StreamingAead;

/**
 * Downloads, decrypts and writes vaulted media back to the local path Zalo expects. Restored files
 * are tracked in ZVault's own table and evicted least-recently-seen first above 200 MB; Zalo's
 * database is never touched (an evicted file is simply restored again on the next open).
 */
final class VaultRestore {
    private VaultRestore() { }

    private static final String TAG = VaultServices.TAG;
    static final long RESTORED_LIMIT_BYTES = 200L * 1024 * 1024;

    enum Outcome { RESTORED, NOT_FOUND, FAILED }

    interface Callback {
        /** Runs on the main thread. */
        void done(Outcome outcome);
    }

    static void restoreAsync(ZVault.Media media, String path, Callback callback) {
        VaultServices.RESTORES.execute(() -> {
            Outcome outcome;
            try {
                outcome = restore(media, path);
            } catch (RuntimeException | LinkageError failure) {
                ZaxorLog.e(Patch.CHAT_FILE_KEEPER, TAG, "restore crashed", failure);
                outcome = Outcome.FAILED;
            }
            Outcome result = outcome;
            VaultServices.MAIN.post(() -> {
                VaultServices.RESTORING.remove(media.key());
                try {
                    callback.done(result);
                } catch (RuntimeException | LinkageError failure) {
                    ZaxorLog.e(Patch.CHAT_FILE_KEEPER, TAG, "restore callback failed", failure);
                }
            });
        });
    }

    private static Outcome restore(ZVault.Media media, String path) {
        Context context = VaultServices.context();
        if (context == null) return Outcome.FAILED;
        byte[] key = VaultConfig.vaultKey(context);
        byte[] salt = VaultConfig.vaultSalt(context);
        S3Client client = VaultServices.client(context);
        if (key == null || salt == null || client == null) return Outcome.FAILED;
        String objectKey = VaultKeys.objectKey(salt, media.owner, media.gid, 0);
        File target = new File(path);
        File parent = target.getParentFile();
        File temp = new File(parent, "." + target.getName() + ".zvault-" + System.nanoTime());
        long now = System.currentTimeMillis();
        try {
            S3Client.Download download = client.get(objectKey);
            if (download == null) {
                VaultServices.store().markRemoteMiss(media.owner, media.gid, now);
                ZaxorLog.i(Patch.CHAT_FILE_KEEPER, TAG, "restore: not in vault, type=" + media.type);
                return Outcome.NOT_FOUND;
            }
            if (parent != null && !parent.isDirectory() && !parent.mkdirs() && !parent.isDirectory()) {
                download.stream.close();
                throw new IOException("cannot create media folder");
            }
            long size;
            try (InputStream in = new BufferedInputStream(download.stream, 64 * 1024);
                 OutputStream out = new BufferedOutputStream(new FileOutputStream(temp), 64 * 1024)) {
                size = StreamingAead.decrypt(key, objectKey.getBytes(StandardCharsets.UTF_8), in, out);
            }
            if (target.exists()) {
                // Zalo (or a parallel restore) wrote it meanwhile; keep that file.
                temp.delete();
            } else if (!temp.renameTo(target)) {
                throw new IOException("cannot move restored file into place");
            }
            VaultStore store = VaultServices.store();
            if (!store.isUploaded(media.owner, media.gid)) {
                // Found by GET on a device that did not upload it: cache that it is vaulted.
                store.markUploaded(media.owner, media.gid, size, media.type, null, now);
            }
            VaultServices.rememberVaulted(media.owner, media.gid);
            store.markRestored(path, media.owner, media.gid, size, now);
            VaultServices.RESTORED_SEEN.put(media.key(), now);
            evict(path);
            VaultWorker.recordSuccess(context);
            ZaxorLog.i(Patch.CHAT_FILE_KEEPER, TAG, "restored type=" + media.type + " bytes=" + size);
            return Outcome.RESTORED;
        } catch (IOException | GeneralSecurityException failure) {
            temp.delete();
            VaultWorker.recordFailure(context, failure, failure instanceof IOException);
            ZaxorLog.w(Patch.CHAT_FILE_KEEPER, TAG, "restore failed: " + failure.getClass().getSimpleName(), failure);
            return Outcome.FAILED;
        }
    }

    /** HEAD in the background; a hit is cached so the rolled hooks treat the media as vaulted. */
    static void lookUpLater(ZVault.Media media) {
        String key = media.key();
        if (!VaultServices.HEAD_PENDING.add(key)) return;
        VaultServices.RESTORES.execute(() -> {
            try {
                Context context = VaultServices.context();
                byte[] salt = context == null ? null : VaultConfig.vaultSalt(context);
                S3Client client = context == null ? null : VaultServices.client(context);
                if (salt == null || client == null) return;
                VaultStore store = VaultServices.store();
                long miss = store.remoteMissAt(media.owner, media.gid);
                long now = System.currentTimeMillis();
                if (miss != 0 && now - miss < 24L * 60 * 60 * 1000) return;
                if (client.exists(VaultKeys.objectKey(salt, media.owner, media.gid, 0))) {
                    store.markUploaded(media.owner, media.gid, -1, media.type, null, now);
                    VaultServices.rememberVaulted(media.owner, media.gid);
                } else {
                    store.markRemoteMiss(media.owner, media.gid, now);
                }
            } catch (IOException | RuntimeException failure) {
                ZaxorLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "vault lookup failed", failure);
            } finally {
                VaultServices.HEAD_PENDING.remove(key);
            }
        });
    }

    /** Folds the in-memory "seen" times into the table, then trims restored files to the limit. */
    static synchronized void evict(String keep) {
        VaultStore store = VaultServices.store();
        for (Map.Entry<String, Long> seen : VaultServices.RESTORED_SEEN.entrySet()) {
            int split = seen.getKey().indexOf('|');
            if (split > 0) {
                store.touchRestored(seen.getKey().substring(0, split), seen.getKey().substring(split + 1),
                    seen.getValue());
            }
        }
        List<VaultStore.Restored> rows = store.restored();
        long total = 0;
        for (VaultStore.Restored row : rows) {
            File file = new File(row.path);
            if (!file.exists()) {
                store.forgetRestored(row.path);
                continue;
            }
            total += file.length();
        }
        for (VaultStore.Restored row : rows) {
            if (total <= RESTORED_LIMIT_BYTES) break;
            if (row.path.equals(keep)) continue;
            File file = new File(row.path);
            if (!file.exists()) continue;
            long length = file.length();
            if (file.delete()) {
                total -= length;
                store.forgetRestored(row.path);
                VaultServices.RESTORED_SEEN.remove(VaultServices.key(row.owner, row.gid));
            }
        }
    }
}
