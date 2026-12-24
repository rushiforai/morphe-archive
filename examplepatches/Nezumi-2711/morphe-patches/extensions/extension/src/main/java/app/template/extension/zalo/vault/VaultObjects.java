package app.template.extension.zalo.vault;

import android.content.Context;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.function.IntConsumer;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.vault.crypto.StreamingAead;

/**
 * Looks into, fetches and deletes single objects of the bucket. Everything blocks: {@link VaultServices#CATALOG} or
 * another working thread.
 */
final class VaultObjects {
    private VaultObjects() { }

    private static final String TAG = VaultServices.TAG;

    static S3Client client(Context context) throws IOException {
        S3Client client = VaultServices.client(context);
        if (client == null) throw new IOException("not set up");
        return client;
    }

    /** The first bytes of the object, decrypted. A wrong key or damaged object throws. */
    private static byte[] start(S3Client client, Context context, VaultEntry entry) throws IOException, GeneralSecurityException {
        byte[] sealed = client.getStart(entry.key, StreamingAead.CIPHERTEXT_SEGMENT);
        if (sealed == null) throw new S3Client.S3Exception(404, "GET 404");
        return StreamingAead.decryptStart(VaultConfig.vaultKey(context), entry.key.getBytes(StandardCharsets.UTF_8),
            sealed, entry.size <= StreamingAead.CIPHERTEXT_SEGMENT);
    }

    /** Finds out what an unknown object is; afterwards its type is set, to MESSAGES when it must not be deleted. */
    private static void identify(S3Client client, Context context, VaultEntry entry) throws IOException, GeneralSecurityException {
        entry.type = VaultContent.typeOf(start(client, context, entry));
        VaultServices.store().updateObject(entry);
    }

    interface Progress {
        /** From the working thread; throwing stops the transfer. */
        void at(long bytes) throws IOException;
    }

    /** Decrypts the whole object into {@code target}; nothing is left there after a failure. */
    static void fetch(Context context, VaultEntry entry, File target, Progress progress)
            throws IOException, GeneralSecurityException {
        S3Client.Download download = client(context).get(entry.key);
        if (download == null) throw new S3Client.S3Exception(404, "GET 404");
        boolean done = false;
        try (InputStream in = new BufferedInputStream(counting(download.stream, progress), 64 * 1024);
             OutputStream out = new BufferedOutputStream(new FileOutputStream(target), 64 * 1024)) {
            StreamingAead.decrypt(VaultConfig.vaultKey(context), entry.key.getBytes(StandardCharsets.UTF_8), in, out);
            out.flush();
            done = true;
        } finally {
            if (!done) target.delete();
        }
    }

    private static InputStream counting(InputStream in, Progress progress) {
        return new FilterInputStream(in) {
            private long total;

            @Override
            public int read(byte[] buffer, int offset, int length) throws IOException {
                int count = super.read(buffer, offset, length);
                if (count > 0) progress.at(total += count);
                return count;
            }
        };
    }

    // ==================== deleting ====================

    static final class Deletion {
        int deleted;
        long bytes;
        /** Kept because they are, or may be, part of a message backup. */
        int kept;
        int failed;
        String error;
    }

    /**
     * Deletes media from the server for good, and remembers it so that this phone does not upload it again. Unknown
     * objects are looked at first; whatever is not certainly media stays.
     */
    static Deletion delete(Context context, Collection<VaultEntry> chosen, IntConsumer progress) {
        Deletion result = new Deletion();
        // One for the whole run: settings changed meanwhile must not redirect it to another bucket.
        S3Client client = VaultServices.client(context);
        Set<String> gone = new HashSet<>();
        int handled = 0;
        for (VaultEntry entry : chosen) {
            try {
                if (client == null) throw new IOException("not set up");
                if (entry.type == VaultContent.UNKNOWN) identify(client, context, entry);
                if (entry.type == VaultContent.MESSAGES || !VaultCatalog.isObjectName(entry.key)) {
                    result.kept++;
                } else {
                    client.delete(entry.key);
                    VaultServices.store().markDeleted(entry, System.currentTimeMillis());
                    if (entry.owner != null) VaultServices.forgetVaulted(entry.owner, entry.gid);
                    gone.add(entry.key);
                    result.deleted++;
                    result.bytes += entry.size;
                }
            } catch (GeneralSecurityException unreadable) {
                // Another vault's object or a damaged one: nobody knows what it is.
                result.kept++;
            } catch (IOException failure) {
                result.failed++;
                result.error = VaultWorker.describe(failure);
                boolean pointless = !(failure instanceof S3Client.S3Exception) || ((S3Client.S3Exception) failure).isAuthFailure();
                if (pointless) {
                    result.failed += chosen.size() - handled - 1;
                    break;
                }
            }
            progress.accept(++handled);
        }
        VaultCatalog.forget(context, gone);
        NezumiLog.i(Patch.CHAT_FILE_KEEPER, TAG, "vault cleanup: " + result.deleted + " deleted, " + result.kept
            + " kept, " + result.failed + " failed" + (result.error == null ? "" : " (" + result.error + ")"));
        return result;
    }
}
