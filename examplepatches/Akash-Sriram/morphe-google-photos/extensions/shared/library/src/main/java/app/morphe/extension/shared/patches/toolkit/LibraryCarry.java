package app.morphe.extension.shared.patches.toolkit;

import android.content.Context;
import app.morphe.extension.shared.Logger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Preserves user library metadata (favorite, archive, album memberships) across Safe Offload
 * before the original quota-consuming item is moved to Trash.
 */
public final class LibraryCarry {
    public static final class MetadataSnapshot {
        public final String dedupKey;
        public final boolean isFavorite;
        public final boolean isArchived;
        public final List<String> albumMediaKeys;

        public MetadataSnapshot(String dedupKey, boolean isFavorite, boolean isArchived,
                                List<String> albumMediaKeys) {
            this.dedupKey = dedupKey != null ? dedupKey : "";
            this.isFavorite = isFavorite;
            this.isArchived = isArchived;
            if (albumMediaKeys == null || albumMediaKeys.isEmpty()) {
                this.albumMediaKeys = Collections.emptyList();
            } else {
                Set<String> unique = new LinkedHashSet<>();
                for (String key : albumMediaKeys) {
                    if (key != null && !key.trim().isEmpty()) {
                        unique.add(key.trim());
                    }
                }
                this.albumMediaKeys = Collections.unmodifiableList(new ArrayList<>(unique));
            }
        }

        public boolean hasAnyMetadata() {
            return isFavorite || isArchived || !albumMediaKeys.isEmpty();
        }
    }

    public static final class CarryOutcome {
        public final int totalRequested;
        public final int carriedCount;

        public CarryOutcome(int totalRequested, int carriedCount) {
            this.totalRequested = totalRequested;
            this.carriedCount = carriedCount;
        }

        public boolean isComplete() {
            return carriedCount >= totalRequested;
        }
    }

    private LibraryCarry() {}

    public static MetadataSnapshot capture(Context context,
                                           StorageScanner.AccountInfo account,
                                           StorageScanner.MediaItem origItem) {
        if (origItem == null || origItem.dedupKey == null || origItem.dedupKey.isEmpty()) {
            return new MetadataSnapshot("", false, false, Collections.emptyList());
        }
        MetadataSnapshot fromDb = (context != null && account != null)
                ? StorageScanner.readItemMetadataSnapshot(context, account.accountId, origItem.dedupKey)
                : null;
        if (fromDb != null) {
            boolean fav = fromDb.isFavorite || origItem.isFavorite;
            boolean arch = fromDb.isArchived || origItem.isArchived;
            return new MetadataSnapshot(origItem.dedupKey, fav, arch, fromDb.albumMediaKeys);
        }
        return new MetadataSnapshot(origItem.dedupKey, origItem.isFavorite, origItem.isArchived,
                Collections.emptyList());
    }

    public static CarryOutcome applyToCopy(Context context,
                                           StorageScanner.AccountInfo account,
                                           StorageScanner.MediaItem origItem,
                                           String copyDedupKey) {
        return applyToCopy(context, account, capture(context, account, origItem), origItem, copyDedupKey);
    }

    public static CarryOutcome applyToCopy(Context context,
                                           StorageScanner.AccountInfo account,
                                           MetadataSnapshot snapshot,
                                           StorageScanner.MediaItem origItem,
                                           String copyDedupKey) {
        if (context == null || account == null || snapshot == null || !snapshot.hasAnyMetadata()
                || copyDedupKey == null || copyDedupKey.isEmpty()) {
            return new CarryOutcome(0, 0);
        }

        StorageScanner.MediaItem copyItem = buildCopyMediaItem(origItem, copyDedupKey, snapshot);
        List<StorageScanner.MediaItem> singleton = Collections.singletonList(copyItem);

        int requested = 0;
        int succeeded = 0;

        if (snapshot.isFavorite) {
            requested++;
            if (dispatchAction(context, account, "toFavorite", singleton, null)) {
                succeeded++;
            }
        }
        if (snapshot.isArchived) {
            requested++;
            if (dispatchAction(context, account, "toArchive", singleton, null)) {
                succeeded++;
            }
        }
        for (String albumKey : snapshot.albumMediaKeys) {
            requested++;
            if (dispatchAction(context, account, "toExistingAlbum", singleton, albumKey)) {
                succeeded++;
            }
        }

        final int reqCount = requested;
        final int okCount = succeeded;
        Logger.printInfo(() -> String.format(Locale.ROOT,
                "LibraryCarry for %s -> %s carried %d/%d attributes",
                snapshot.dedupKey, copyDedupKey, okCount, reqCount));
        return new CarryOutcome(requested, succeeded);
    }

    private static boolean dispatchAction(Context context, StorageScanner.AccountInfo account,
                                          String actionId, List<StorageScanner.MediaItem> items, String param) {
        try {
            StorageScanner.ActionResult res =
                    StorageScanner.executeDatabaseAction(context, account, actionId, items, param);
            return res != null && res.success;
        } catch (Throwable t) {
            Logger.printException(() -> "LibraryCarry failed action " + actionId, t);
            return false;
        }
    }

    private static StorageScanner.MediaItem buildCopyMediaItem(StorageScanner.MediaItem orig,
                                                                String copyDedupKey,
                                                                MetadataSnapshot snap) {
        String filename = orig != null ? orig.filename : "reupload";
        long size = orig != null ? orig.sizeBytes : 0L;
        long ts = orig != null ? orig.captureTimestamp : 0L;
        int w = orig != null ? orig.width : 0;
        int h = orig != null ? orig.height : 0;
        long dur = orig != null ? orig.duration : 0L;
        String mime = orig != null ? orig.mimeType : "";
        double lat = orig != null ? orig.latitude : 0.0;
        double lon = orig != null ? orig.longitude : 0.0;
        String cap = orig != null ? orig.caption : "";
        return new StorageScanner.MediaItem(
                copyDedupKey, "", filename, size, 0L, ts,
                "", 0L, w, h, dur, snap.isArchived, snap.isFavorite,
                orig != null && orig.isMicroVideo, mime, lat, lon, cap);
    }
}
