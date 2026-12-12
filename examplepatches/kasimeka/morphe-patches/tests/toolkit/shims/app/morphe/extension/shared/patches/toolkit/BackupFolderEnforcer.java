package app.morphe.extension.shared.patches.toolkit;

import android.content.Context;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Test stand-in: Photos' databases are replaced by sets and maps the test fills in. */
public final class BackupFolderEnforcer {
    public static boolean verifyAll;
    static final Set<String> verified = new HashSet<>();
    static final Map<String, UploadState> states = new HashMap<>();
    static final Map<String, StorageScanner.MediaItem> originals = new HashMap<>();
    /** Keys the user deleted by hand, from the cloud and the device. */
    public static final Set<String> deleted = new HashSet<>();
    /** Originals with no cloud row, by the local path Photos' database gives for them. */
    public static final Map<String, String> localOriginals = new HashMap<>();
    /** Originals back in the library after their trash. */
    public static final Set<String> restored = new HashSet<>();
    /** Favourite, archive and albums by dedup key; a key not here has none. */
    public static final Map<String, LibraryState> libraries = new HashMap<>();

    private BackupFolderEnforcer() {}

    static File exportFolder() {
        return new File(System.getProperty("java.io.tmpdir"), "GooglePhotos_Export");
    }

    static String dedupKeyOf(File file) throws IOException {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-1").digest(Files.readAllBytes(file.toPath()));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    static void keepOutOfAutoBackup(Context context) {}

    static void rescanFolder(Context context, File folder) {}

    static Map<String, UploadState> uploadStates(StorageScanner.AccountInfo account, Collection<String> keys) {
        Map<String, UploadState> out = new HashMap<>();
        for (String key : keys) out.put(key, states.getOrDefault(key, UploadState.NOT_QUEUED));
        return out;
    }

    static Set<String> verifiedWithoutQuota(StorageScanner.AccountInfo account, Collection<String> keys) {
        Set<String> out = new HashSet<>(keys);
        if (!verifyAll) out.retainAll(verified);
        return out;
    }

    // A trashed item counts by the media key its trash went by, or by its dedup key before one.
    private static boolean trashed(OffloadTarget target) {
        synchronized (StorageScanner.trashedItems) {
            for (StorageScanner.MediaItem item : StorageScanner.trashedItems) {
                boolean same = target.getRow() instanceof OriginalRow.Server
                        ? ((OriginalRow.Server) target.getRow()).getKey().equals(item.mediaKey)
                        : item.dedupKey.equals(target.getOriginal());
                if (same) return true;
            }
        }
        return false;
    }

    static Map<String, StorageScanner.MediaItem> cloudOriginals(StorageScanner.AccountInfo account, Collection<String> keys) {
        Map<String, StorageScanner.MediaItem> out = new HashMap<>(originals);
        out.keySet().retainAll(keys);
        return out;
    }

    static Map<OffloadTarget, CloudReading> readCloud(StorageScanner.AccountInfo account, Collection<OffloadTarget> targets) {
        Map<OffloadTarget, CloudReading> out = new HashMap<>();
        for (OffloadTarget t : targets) {
            String local = localOriginals.get(t.getOriginal());
            OriginalRecord original = local != null ? new OriginalRecord.LocalFile(local)
                    : deleted.contains(t.getOriginal()) ? OriginalRecord.Missing.INSTANCE
                    : trashed(t) && !restored.contains(t.getOriginal()) ? OriginalRecord.Trashed.INSTANCE
                    : OriginalRecord.InCloud.INSTANCE;
            boolean copyInCloud = !deleted.contains(t.getCopy()) && (verifyAll || verified.contains(t.getCopy()));
            LibraryReading library = new LibraryReading(
                    libraries.getOrDefault(t.getOriginal(), LibraryState.NONE),
                    libraries.getOrDefault(t.getCopy(), LibraryState.NONE));
            out.put(t, new CloudReading(original, of(copyInCloud), library));
        }
        return out;
    }

    private static Presence of(boolean present) {
        return present ? Presence.PRESENT : Presence.GONE;
    }
}
