package app.morphe.extension.shared.patches.toolkit;

import android.content.Context;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class StorageScanner {
    public static class AccountInfo {
        public final int accountId;
        public final String accountName;
        public final String dbPath;
        public final String gaiaId;

        public AccountInfo(int accountId, String accountName, String dbPath, String gaiaId) {
            this.accountId = accountId;
            this.accountName = accountName;
            this.dbPath = dbPath;
            this.gaiaId = gaiaId != null ? gaiaId : "";
        }

        public AccountInfo(int accountId, String accountName, String dbPath) {
            this(accountId, accountName, dbPath, "");
        }
    }

    public static class MediaItem {
        public final String dedupKey;
        public final String mediaKey;
        public final String filename;
        public final long sizeBytes;
        public final long quotaBytes;
        public final long captureTimestamp;
        public final String remoteUrl;
        public final long trashTimestamp;
        public final int width;
        public final int height;
        public final long duration;
        public final boolean isArchived;
        public final boolean isFavorite;
        public final boolean isMicroVideo;
        public final String mimeType;
        public final double latitude;
        public final double longitude;
        public final String caption;
        public long perceptualHash = 0L;
        public int clusterId = 0;
        public boolean isDuplicate = false;
        public boolean isCloudBackedUp = false;

        public MediaItem(String dedupKey, String mediaKey, String filename, long sizeBytes,
                         long quotaBytes, long captureTimestamp, String remoteUrl,
                         long trashTimestamp, int width, int height, long duration,
                         boolean isArchived, boolean isFavorite, boolean isMicroVideo,
                         String mimeType, double latitude, double longitude, String caption) {
            this.dedupKey = dedupKey;
            this.mediaKey = mediaKey;
            this.filename = filename != null ? filename : "Unknown";
            this.sizeBytes = sizeBytes;
            this.quotaBytes = quotaBytes;
            this.captureTimestamp = captureTimestamp;
            this.remoteUrl = remoteUrl;
            this.trashTimestamp = trashTimestamp;
            this.width = width;
            this.height = height;
            this.duration = duration;
            this.isArchived = isArchived;
            this.isFavorite = isFavorite;
            this.isMicroVideo = isMicroVideo;
            this.mimeType = mimeType != null ? mimeType : "";
            this.latitude = latitude;
            this.longitude = longitude;
            this.caption = caption != null ? caption : "";
            this.isCloudBackedUp = remoteUrl != null && !remoteUrl.isEmpty();
        }

        public boolean isTrashed() {
            return trashTimestamp > 0;
        }
    }

    public static class ActionResult {
        public final boolean success;
        public final int affectedCount;
        public final String message;

        public ActionResult(boolean success, int affectedCount, String message) {
            this.success = success;
            this.affectedCount = affectedCount;
            this.message = message;
        }
    }

    public static final Map<String, String> localPathOverrides = new ConcurrentHashMap<>();
    public static final Map<String, String> exportedCopyDedupOverrides = new ConcurrentHashMap<>();
    public static final Map<String, LibraryCarry.MetadataSnapshot> metadataSnapshotOverrides = new ConcurrentHashMap<>();
    public static final List<String> actionLog = Collections.synchronizedList(new ArrayList<>());
    public static final List<MediaItem> trashedItems = Collections.synchronizedList(new ArrayList<>());
    public static final List<List<MediaItem>> trashedBatches = Collections.synchronizedList(new ArrayList<>());
    public static final java.util.Set<String> verifiedReuploadDedupKeys = ConcurrentHashMap.newKeySet();
    public static volatile boolean failTrashAction = false;
    /** Runs once in the middle of the next upload verification. */
    public static volatile Runnable duringVerification = null;

    public static void reset() {
        localPathOverrides.clear();
        exportedCopyDedupOverrides.clear();
        metadataSnapshotOverrides.clear();
        actionLog.clear();
        trashedItems.clear();
        trashedBatches.clear();
        verifiedReuploadDedupKeys.clear();
        failTrashAction = false;
        duringVerification = null;
    }

    public static String resolveLocalFilePath(AccountInfo account, String dedupKey) {
        return dedupKey != null ? localPathOverrides.get(dedupKey) : null;
    }

    public static String resolveLocalOriginalPath(Context context, AccountInfo account, MediaItem item) {
        if (item == null || item.dedupKey == null) return null;
        return localPathOverrides.get(item.dedupKey);
    }

    public static LibraryCarry.MetadataSnapshot readItemMetadataSnapshot(
            Context context, int accountId, String dedupKey) {
        if (dedupKey != null && metadataSnapshotOverrides.containsKey(dedupKey)) {
            return metadataSnapshotOverrides.get(dedupKey);
        }
        return new LibraryCarry.MetadataSnapshot(dedupKey, false, false, Collections.emptyList());
    }

    public static java.util.Set<String> findVerifiedReuploadDedupKeys(
            Context context, AccountInfo account, Map<String, String> origDedupToPublishedUri) {
        Runnable hook = duringVerification;
        duringVerification = null;
        if (hook != null) hook.run();
        java.util.Set<String> verified = new java.util.HashSet<>();
        if (origDedupToPublishedUri == null) return verified;
        for (String dk : origDedupToPublishedUri.keySet()) {
            if (dk != null && verifiedReuploadDedupKeys.contains(dk)) {
                verified.add(dk);
            }
        }
        return verified;
    }

    public static Map<String, String> resolveExportedCopyDedupKeys(
            Context context, AccountInfo account, Map<String, String> origDedupToPublishedUri) {
        if (exportedCopyDedupOverrides.isEmpty() || origDedupToPublishedUri == null) {
            return Collections.emptyMap();
        }
        Map<String, String> resolved = new java.util.LinkedHashMap<>();
        for (String orig : origDedupToPublishedUri.keySet()) {
            String copy = exportedCopyDedupOverrides.get(orig);
            if (copy != null && !copy.isEmpty()) resolved.put(orig, copy);
        }
        return resolved;
    }

    public static Object getServiceLocator(Context context, Class<?> targetClass) {
        return null;
    }

    public static ActionResult executeDatabaseAction(Context context, AccountInfo account,
                                                     String actionId, List<MediaItem> items, String param) {
        if (failTrashAction && "toTrash".equals(actionId)) {
            return new ActionResult(false, 0, "Simulated trash failure");
        }
        if (actionId != null && items != null) {
            for (MediaItem mi : items) {
                actionLog.add(actionId + ":" + mi.dedupKey + ":" + (param != null ? param : ""));
            }
        }
        if ("toTrash".equals(actionId) && items != null) {
            trashedItems.addAll(items);
            trashedBatches.add(new ArrayList<>(items));
            return new ActionResult(true, items.size(), "OK");
        }
        if (("toFavorite".equals(actionId) || "toArchive".equals(actionId) || "toExistingAlbum".equals(actionId))
                && items != null) {
            return new ActionResult(true, items.size(), "OK");
        }
        return new ActionResult(false, 0, "Unsupported action: " + actionId);
    }
}
