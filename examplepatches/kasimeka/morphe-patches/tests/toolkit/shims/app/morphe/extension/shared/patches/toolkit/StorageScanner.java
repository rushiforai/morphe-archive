package app.morphe.extension.shared.patches.toolkit;

import android.content.Context;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class StorageScanner {
    public static void triggerOnlineSync(Context context, int accountId) {}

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
        }

        public boolean isTrashed() {
            return trashTimestamp > 0;
        }
    }

    public static final Map<String, String> localPathOverrides = new ConcurrentHashMap<>();
    public static final List<MediaItem> trashedItems = Collections.synchronizedList(new ArrayList<>());
    public static final List<List<MediaItem>> trashedBatches = Collections.synchronizedList(new ArrayList<>());
    public static volatile boolean failTrashAction = false;

    public static void reset() {
        localPathOverrides.clear();
        trashedItems.clear();
        trashedBatches.clear();
        failTrashAction = false;
    }

    public static String resolveLocalFilePath(AccountInfo account, String dedupKey) {
        return dedupKey != null ? localPathOverrides.get(dedupKey) : null;
    }

    /** Every item is accepted, by its own media key, unless the trash is set to fail. */
    static Map<String, OriginalRow> trashOriginals(Context context, int accountId, List<MediaItem> items) {
        Map<String, OriginalRow> accepted = new HashMap<>();
        if (failTrashAction) return accepted;
        trashedItems.addAll(items);
        trashedBatches.add(new ArrayList<>(items));
        for (MediaItem item : items) accepted.put(item.dedupKey, new OriginalRow.Server(item.mediaKey));
        return accepted;
    }
}
