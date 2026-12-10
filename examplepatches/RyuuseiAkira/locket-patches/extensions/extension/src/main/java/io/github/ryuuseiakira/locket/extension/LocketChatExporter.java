// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketChatExporter.java
// Java / Android API 26+ / Resilient SQLite Group Chat + Hermes/Vault 1-on-1 DM exporter (.txt & .json)

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Exports Group Chats (directly from local {@code files/SQLite/groups.db} in read-only mode) and
 * 1-on-1 DMs (merging Hermes {@code ConversationsProvider} snapshots from {@code locket:chat:<json>}
 * with {@link LocketUnsentStore} persisted unsent vault entries) into formatted {@code .txt} or
 * structured {@code .json} files shared via {@code FileProvider}.
 */
@SuppressWarnings("unused")
public final class LocketChatExporter {

    // --- World / runtime constants ---
    public static final String FORMAT_TXT = "txt";
    public static final String FORMAT_JSON = "json";
    static final String PREFIX_GROUP = "group:";
    static final String PREFIX_DM = "dm:";
    static final String UNSENT_TAG = "[unsent]";

    private static final String SQLITE_SUBDIR = "SQLite";
    private static final String GROUPS_DB_NAME = "groups.db";
    private static final String EXPORT_CACHE_SUBDIR = "logs";
    private static final String EXPORT_FILE_PREFIX = "locket-chat-export-";
    private static final String ALT_VAULT_FILE_NAME = "locket_unsent_dm_vault.json";
    private static final String PRIMARY_VAULT_FILE_NAME = "locket_patches_unsent_dm.json";
    private static final long DM_SNAPSHOT_TIMEOUT_MS = 2000L;
    private static final long EXPORT_CACHE_RETENTION_MS = 24L * 3_600_000L;
    private static final int MAX_FALLBACK_SHARE_TEXT_BYTES = 64 * 1024;
    private static final int MAX_MESSAGES_PER_THREAD = 25_000;
    private static final double EPOCH_MS_THRESHOLD = 100_000_000_000.0d;

    private static final DateTimeFormatter TXT_HEADER_UTC_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss 'UTC'", Locale.US)
                    .withZone(ZoneOffset.UTC);
    private static final DateTimeFormatter TXT_MSG_LOCAL_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.US)
                    .withZone(ZoneId.systemDefault());
    private static final DateTimeFormatter ISO_UTC_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
                    .withZone(ZoneOffset.UTC);
    private static final DateTimeFormatter FILE_TS_FMT =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss", Locale.US)
                    .withZone(ZoneId.systemDefault());

    /** Lightweight metadata descriptor displayed in {@link LocketChatExportDialog}. */
    public static final class ThreadSummary {
        public final String id;
        public final boolean isGroup;
        public final String title;
        public final int messageCount;
        public final int unsentCount;
        public final long lastTimestampMs;

        public ThreadSummary(
                String id,
                boolean isGroup,
                String title,
                int messageCount,
                int unsentCount,
                long lastTimestampMs
        ) {
            this.id = id != null ? id : "";
            this.isGroup = isGroup;
            this.title = (title != null && !title.trim().isEmpty()) ? title.trim() : "Conversation";
            this.messageCount = Math.max(0, messageCount);
            this.unsentCount = Math.max(0, unsentCount);
            this.lastTimestampMs = Math.max(0L, lastTimestampMs);
        }
    }

    /** Normalized immutable message model shared across SQLite Group Chats, JS DMs, and Unsent Vault. */
    public static final class ExportMessage {
        public final String id;
        public final String senderUid;
        public final String senderName;
        public final String body;
        public final long timestampMs;
        public final boolean unsent;
        public final String attachmentUrl;
        public final String reactionsSummary;

        public ExportMessage(
                String id,
                String senderUid,
                String senderName,
                String body,
                long timestampMs,
                boolean unsent
        ) {
            this(id, senderUid, senderName, body, timestampMs, unsent, "", "");
        }

        public ExportMessage(
                String id,
                String senderUid,
                String senderName,
                String body,
                long timestampMs,
                boolean unsent,
                String attachmentUrl,
                String reactionsSummary
        ) {
            this.id = id != null ? id : "";
            this.senderUid = senderUid != null ? senderUid : "";
            this.senderName = senderName != null ? senderName : "";
            this.body = stripLeadingUnsentMarkers(body);
            this.timestampMs = Math.max(0L, timestampMs);
            this.unsent = unsent || hadLeadingUnsentMarker(body);
            this.attachmentUrl = attachmentUrl != null ? attachmentUrl : "";
            this.reactionsSummary = reactionsSummary != null ? reactionsSummary : "";
        }
    }

    /** Full hydrated conversation thread ready for `.txt` or `.json` serialization. */
    public static final class ExportThread {
        public final String id;
        public final boolean isGroup;
        public final String title;
        public final List<ExportMessage> messages;
        private final int cachedUnsentCount;
        private final long cachedLastTimestampMs;

        public ExportThread(String id, boolean isGroup, String title, List<ExportMessage> messages) {
            this.id = id != null ? id : "";
            this.isGroup = isGroup;
            this.title = (title != null && !title.trim().isEmpty()) ? title.trim() : "Conversation";
            this.messages = messages != null
                    ? Collections.unmodifiableList(new ArrayList<>(messages))
                    : Collections.emptyList();
            int unsent = 0;
            long maxTs = 0L;
            for (ExportMessage m : this.messages) {
                if (m.unsent) {
                    unsent++;
                }
                if (m.timestampMs > maxTs) {
                    maxTs = m.timestampMs;
                }
            }
            this.cachedUnsentCount = unsent;
            this.cachedLastTimestampMs = maxTs;
        }

        public int unsentCount() {
            return cachedUnsentCount;
        }

        public long lastTimestampMs() {
            return cachedLastTimestampMs;
        }

        public ThreadSummary toSummary() {
            return new ThreadSummary(
                    id,
                    isGroup,
                    title,
                    messages.size(),
                    unsentCount(),
                    lastTimestampMs()
            );
        }
    }

    private static final class JsDmConversation {
        final String convUid;
        final String explicitTitle;
        final List<String> memberUids;
        final Map<String, String> memberNames;
        final List<JSONObject> rawMessages;

        JsDmConversation(
                String convUid,
                String explicitTitle,
                List<String> memberUids,
                Map<String, String> memberNames,
                List<JSONObject> rawMessages
        ) {
            this.convUid = convUid;
            this.explicitTitle = explicitTitle;
            this.memberUids = memberUids;
            this.memberNames = memberNames;
            this.rawMessages = rawMessages;
        }
    }

    private static final Object DM_LOCK = new Object();
    private static final Map<String, JsDmConversation> STAGING_DMS = new LinkedHashMap<>();
    private static final Map<String, JsDmConversation> CACHED_DMS = new LinkedHashMap<>();
    private static String cachedAuthUid = "";
    private static int dmRequestGen;
    private static boolean dmReadyDelivered = true;
    private static Runnable pendingReadyCallback;

    private static volatile boolean fileProviderResolved;
    private static Method cachedGetUriForFileMethod;
    private static final ExecutorService SHARE_IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketChatExportIO");
        t.setDaemon(true);
        return t;
    });

    private LocketChatExporter() {
    }

    /**
     * Emits {@code conversations} over {@link LocketJsChannel} with a 2000 ms UI timeout fallback
     * so {@link LocketChatExportDialog} always opens promptly even if Hermes is busy.
     */
    public static void requestDmSnapshotFromJs(final Runnable onReady) {
        final int gen;
        synchronized (DM_LOCK) {
            dmRequestGen++;
            gen = dmRequestGen;
            STAGING_DMS.clear();
            pendingReadyCallback = onReady;
            dmReadyDelivered = false;
        }

        Handler mainHandler = resolveMainHandler();
        if (mainHandler != null) {
            mainHandler.postDelayed(() -> {
                Runnable cb = null;
                synchronized (DM_LOCK) {
                    if (gen == dmRequestGen && !dmReadyDelivered) {
                        dmReadyDelivered = true;
                        cb = pendingReadyCallback;
                        pendingReadyCallback = null;
                        if (!STAGING_DMS.isEmpty()) {
                            CACHED_DMS.clear();
                            CACHED_DMS.putAll(STAGING_DMS);
                        }
                    }
                }
                if (cb != null) {
                    cb.run();
                }
            }, DM_SNAPSHOT_TIMEOUT_MS);
        }

        boolean emitted = LocketJsChannel.emit("conversations", "", 0.0d);
        if (!emitted) {
            Runnable immediateCb = null;
            synchronized (DM_LOCK) {
                if (gen == dmRequestGen && !dmReadyDelivered) {
                    dmReadyDelivered = true;
                    immediateCb = pendingReadyCallback;
                    pendingReadyCallback = null;
                }
            }
            if (immediateCb != null) {
                postToMainOrRun(immediateCb);
            }
        }
    }

    /**
     * Consumes a chunk payload from {@code locket:chat:<json>} of shape
     * {@code { index, total, uid, items: [...] }}.
     */
    public static void onDmChunkFromJs(String chunkJson) {
        if (chunkJson == null || chunkJson.isEmpty()) {
            return;
        }
        JSONObject root;
        try {
            root = new JSONObject(chunkJson);
        } catch (JSONException ex) {
            LocketPatchesLogger.warn("ChatExport", "Malformed DM chunk JSON: " + ex.getMessage());
            return;
        }

        int index = root.optInt("index", 0);
        int total = root.optInt("total", 0);
        String uid = root.optString("uid", "").trim();
        JSONArray items = root.optJSONArray("items");
        int itemsLen = items != null ? items.length() : 0;

        List<JsDmConversation> parsedBatch = new ArrayList<>(Math.max(0, itemsLen));
        if (items != null) {
            for (int i = 0; i < itemsLen; i++) {
                JsDmConversation conv = parseJsConversation(items.optJSONObject(i));
                if (conv != null) {
                    parsedBatch.add(conv);
                }
            }
        }

        Runnable callbackToFire = null;
        synchronized (DM_LOCK) {
            if (!uid.isEmpty()) {
                cachedAuthUid = uid;
            }
            if (index == 0) {
                STAGING_DMS.clear();
                if (total == 0) {
                    CACHED_DMS.clear();
                }
            }
            for (JsDmConversation conv : parsedBatch) {
                STAGING_DMS.put(conv.convUid, conv);
                CACHED_DMS.put(conv.convUid, conv);
            }
            boolean complete = total <= 0 || (index >= 0 && (index + itemsLen) >= total);
            if (complete) {
                if (total > 0 && !STAGING_DMS.isEmpty()) {
                    CACHED_DMS.clear();
                    CACHED_DMS.putAll(STAGING_DMS);
                }
                if (!dmReadyDelivered) {
                    dmReadyDelivered = true;
                    callbackToFire = pendingReadyCallback;
                    pendingReadyCallback = null;
                }
            }
        }

        if (callbackToFire != null) {
            postToMainOrRun(callbackToFire);
        }
    }

    /** Loads all available Group Chat and 1-on-1 DM thread summaries ordered newest-first. */
    public static List<ThreadSummary> loadAvailableThreads(Context context) {
        if (context != null) {
            LocketFriendMuteStore.init(context);
            LocketUnsentStore.init(context);
        }
        List<ThreadSummary> summaries = new ArrayList<>();
        summaries.addAll(loadGroupThreadSummariesFromSqlite(context));
        List<ExportThread> dmThreads = loadDmThreadsMerged(context, null);
        for (ExportThread t : dmThreads) {
            summaries.add(t.toSummary());
        }
        Collections.sort(summaries, new Comparator<ThreadSummary>() {
            @Override
            public int compare(ThreadSummary a, ThreadSummary b) {
                int c = Long.compare(b.lastTimestampMs, a.lastTimestampMs);
                if (c != 0) {
                    return c;
                }
                return a.title.compareToIgnoreCase(b.title);
            }
        });
        return summaries;
    }

    private static List<ThreadSummary> loadGroupThreadSummariesFromSqlite(Context context) {
        if (context == null || context.getFilesDir() == null) {
            return Collections.emptyList();
        }
        File dbFile = new File(new File(context.getFilesDir(), SQLITE_SUBDIR), GROUPS_DB_NAME);
        if (!dbFile.isFile() || dbFile.length() <= 0L) {
            return Collections.emptyList();
        }
        String myUid;
        synchronized (DM_LOCK) {
            myUid = cachedAuthUid;
        }
        SQLiteDatabase db = null;
        try {
            db = SQLiteDatabase.openDatabase(
                    dbFile.getAbsolutePath(),
                    null,
                    SQLiteDatabase.OPEN_READONLY | SQLiteDatabase.NO_LOCALIZED_COLLATORS
            );
            Set<String> tables = readSqliteTableNames(db);
            if (!tables.contains("messages")) {
                return Collections.emptyList();
            }
            Map<String, String> groupTitles = new LinkedHashMap<>();
            Map<String, String> memberDisplayNames = new HashMap<>();
            if (tables.contains("groups")) {
                readGroupsMetadata(db, readTableColumns(db, "groups"), context, myUid, groupTitles, memberDisplayNames);
            }
            if (tables.contains("group_members")) {
                enrichGroupTitlesFromMembers(db, readTableColumns(db, "group_members"), context, myUid, groupTitles, memberDisplayNames);
            }
            Set<String> msgCols = readTableColumns(db, "messages");
            String colGroupId = pickColumn(msgCols, "group_id", "groupId");
            if (colGroupId == null) {
                return Collections.emptyList();
            }
            String colSentAt = pickColumn(msgCols, "sent_at", "sentAt", "created_at", "createdAt", "activity_at");
            String colDeletedAt = pickColumn(msgCols, "deleted_at", "deletedAt");
            String colTombstone = pickColumn(msgCols, "synthetic_tombstone", "syntheticTombstone");

            StringBuilder unsentCond = new StringBuilder();
            if (colDeletedAt != null) {
                unsentCond.append("(").append(quoteIdent(colDeletedAt)).append(" IS NOT NULL AND ")
                        .append("TRIM(CAST(").append(quoteIdent(colDeletedAt)).append(" AS TEXT)) != '' AND ")
                        .append("TRIM(CAST(").append(quoteIdent(colDeletedAt)).append(" AS TEXT)) != '0')");
            }
            if (colTombstone != null) {
                if (unsentCond.length() > 0) {
                    unsentCond.append(" OR ");
                }
                unsentCond.append("(COALESCE(").append(quoteIdent(colTombstone)).append(", 0) != 0)");
            }
            String unsentExpr = unsentCond.length() > 0
                    ? ("SUM(CASE WHEN " + unsentCond + " THEN 1 ELSE 0 END)")
                    : "0";
            String maxSentExpr = colSentAt != null ? ("MAX(" + quoteIdent(colSentAt) + ")") : "0";
            String sql = "SELECT " + quoteIdent(colGroupId)
                    + ", COUNT(*), " + unsentExpr + ", " + maxSentExpr
                    + " FROM messages GROUP BY " + quoteIdent(colGroupId);

            List<ThreadSummary> result = new ArrayList<>();
            try (Cursor c = db.rawQuery(sql, null)) {
                while (c.moveToNext()) {
                    String rawGroupId = safeCursorString(c, 0);
                    if (rawGroupId.isEmpty()) {
                        continue;
                    }
                    int count = Math.min(c.getInt(1), MAX_MESSAGES_PER_THREAD);
                    if (count <= 0) {
                        continue;
                    }
                    int unsent = Math.max(0, c.getInt(2));
                    long lastTs = parseFlexibleTimestampMs(safeCursorString(c, 3));
                    String title = groupTitles.get(rawGroupId);
                    if (title == null || title.trim().isEmpty()) {
                        title = "Group Chat (" + shortenUid(rawGroupId) + ")";
                    }
                    result.add(new ThreadSummary(PREFIX_GROUP + rawGroupId, true, title, count, unsent, lastTs));
                }
            }
            return result;
        } catch (RuntimeException ex) {
            LocketPatchesLogger.warn("ChatExport", "Could not summarize groups.db: " + ex.getMessage());
            return Collections.emptyList();
        } finally {
            if (db != null) {
                try {
                    db.close();
                } catch (RuntimeException ignored) {
                }
            }
        }
    }

    /**
     * Exports the requested threads to {@code cache/logs/locket-chat-export-<timestamp>.<ext>}
     * and returns the written {@link File}.
     */
    public static File exportThreadsToFile(Context context, List<String> selectedThreadIds, String format)
            throws IOException {
        if (context == null) {
            throw new IllegalArgumentException("Missing Android Context for chat export.");
        }
        Set<String> filterIds = new LinkedHashSet<>();
        if (selectedThreadIds != null) {
            for (String id : selectedThreadIds) {
                if (id != null && !id.trim().isEmpty()) {
                    filterIds.add(id.trim());
                }
            }
        }
        if (filterIds.isEmpty()) {
            throw new IllegalArgumentException("Select at least one conversation to export.");
        }

        List<ExportThread> selected = loadAllExportThreads(context, filterIds);
        if (selected.isEmpty()) {
            throw new IllegalStateException("No matching conversations found to export.");
        }

        boolean isJson = FORMAT_JSON.equalsIgnoreCase(format != null ? format.trim() : "");
        String ext = isJson ? FORMAT_JSON : FORMAT_TXT;
        long nowMs = System.currentTimeMillis();
        String serialized = isJson ? formatJson(selected, nowMs) : formatTxt(selected, nowMs);

        File logsDir = new File(context.getCacheDir(), EXPORT_CACHE_SUBDIR);
        if (!logsDir.exists() && !logsDir.mkdirs() && !logsDir.isDirectory()) {
            throw new IOException("Could not create cache export directory: " + logsDir.getAbsolutePath());
        }
        pruneStaleExportCacheFiles(logsDir, nowMs);

        String fileName = EXPORT_FILE_PREFIX + FILE_TS_FMT.format(Instant.ofEpochMilli(nowMs)) + "." + ext;
        File outFile = new File(logsDir, fileName);
        try (FileOutputStream fos = new FileOutputStream(outFile, false)) {
            fos.write(serialized.getBytes(StandardCharsets.UTF_8));
            fos.flush();
            fos.getFD().sync();
        }
        LocketPatchesLogger.info("ChatExport", "Exported " + selected.size() + " threads to " + outFile.getName());
        return outFile;
    }

    /**
     * Shares an exported `.txt` or `.json` file via Android's Share sheet using Locket's
     * {@code FileProvider} ({@code ${packageName}.fileprovider}).
     */
    public static void shareExportFile(Activity activity, File file, String format) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || file == null || !file.isFile()) {
            return;
        }
        boolean isJson = FORMAT_JSON.equalsIgnoreCase(format != null ? format.trim() : "");
        String mimeType = isJson ? "application/json" : "text/plain";
        Uri contentUri = resolveFileProviderUri(activity, file);

        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType(mimeType);
        share.putExtra(Intent.EXTRA_SUBJECT, file.getName());
        if (contentUri != null) {
            share.putExtra(Intent.EXTRA_STREAM, contentUri);
            share.setClipData(ClipData.newRawUri(file.getName(), contentUri));
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            launchShareChooserOnUi(activity, share);
            return;
        }
        final WeakReference<Activity> hostRef = new WeakReference<>(activity);
        SHARE_IO_EXECUTOR.execute(() -> {
            String fallbackText = readUtf8Bounded(file, MAX_FALLBACK_SHARE_TEXT_BYTES);
            postToMainOrRun(() -> {
                Activity live = hostRef.get();
                if (live == null || live.isFinishing() || live.isDestroyed()) {
                    return;
                }
                if (fallbackText != null) {
                    share.putExtra(Intent.EXTRA_TEXT, fallbackText);
                }
                launchShareChooserOnUi(live, share);
            });
        });
    }

    private static void launchShareChooserOnUi(Activity activity, Intent share) {
        try {
            activity.startActivity(Intent.createChooser(share, "Export Locket conversations"));
        } catch (RuntimeException ex) {
            LocketPatchesLogger.warn("ChatExport", "Share chooser failed: " + ex.getMessage());
            Toast.makeText(activity, "No app available to share export file", Toast.LENGTH_SHORT).show();
        }
    }

    // --- Pure deterministic formatting & merge helpers (used by live export and JVM unit tests) ---

    public static String formatTxt(List<ExportThread> threads) {
        return formatTxt(threads, System.currentTimeMillis());
    }

    public static String formatTxt(List<ExportThread> threads, long exportedAtMs) {
        List<ExportThread> safeThreads = threads != null ? threads : Collections.<ExportThread>emptyList();
        StringBuilder sb = new StringBuilder(4096);
        sb.append("=== LOCKET CHAT EXPORT ===\n");
        sb.append("Exported: ").append(TXT_HEADER_UTC_FMT.format(Instant.ofEpochMilli(exportedAtMs))).append('\n');
        sb.append("Conversations: ").append(safeThreads.size()).append("\n\n");

        for (int tIdx = 0; tIdx < safeThreads.size(); tIdx++) {
            ExportThread thread = safeThreads.get(tIdx);
            if (tIdx > 0) {
                sb.append('\n');
            }
            sb.append("------------------------------------------------------------\n");
            sb.append(thread.isGroup ? "[Group] " : "[DM] ").append(thread.title);
            int totalMsgs = thread.messages.size();
            int unsentMsgs = thread.unsentCount();
            sb.append(" (").append(totalMsgs).append(totalMsgs == 1 ? " message" : " messages");
            if (unsentMsgs > 0) {
                sb.append(", ").append(unsentMsgs).append(' ').append(UNSENT_TAG);
            }
            sb.append(")\n");
            sb.append("ID: ").append(thread.id).append('\n');
            sb.append("------------------------------------------------------------\n");

            if (thread.messages.isEmpty()) {
                sb.append("(no messages)\n");
                continue;
            }

            for (ExportMessage msg : thread.messages) {
                String tsLabel = msg.timestampMs > 0L
                        ? TXT_MSG_LOCAL_FMT.format(Instant.ofEpochMilli(msg.timestampMs))
                        : "unknown-time";
                String author = !msg.senderName.isEmpty() ? msg.senderName
                        : (!msg.senderUid.isEmpty() ? msg.senderUid : "Unknown");
                sb.append('[').append(tsLabel).append("] ").append(author).append(": ");
                if (msg.unsent) {
                    sb.append(UNSENT_TAG).append(' ');
                }
                String content = msg.body;
                if (content.isEmpty() && !msg.attachmentUrl.isEmpty()) {
                    content = "<media: " + msg.attachmentUrl + ">";
                } else if (!content.isEmpty() && !msg.attachmentUrl.isEmpty()) {
                    content = content + " <media: " + msg.attachmentUrl + ">";
                } else if (content.isEmpty()) {
                    content = "<non-text message>";
                }
                sb.append(content.replace("\r\n", "\n").replace('\r', '\n'));
                if (!msg.reactionsSummary.isEmpty()) {
                    sb.append(" [").append(msg.reactionsSummary).append(']');
                }
                sb.append('\n');
            }
        }
        return sb.toString();
    }

    public static String formatJson(List<ExportThread> threads) {
        return formatJson(threads, System.currentTimeMillis());
    }

    public static String formatJson(List<ExportThread> threads, long exportedAtMs) {
        List<ExportThread> safeThreads = threads != null ? threads : Collections.<ExportThread>emptyList();
        try {
            JSONObject root = new JSONObject();
            root.put("schemaVersion", 1);
            root.put("exportedAt", ISO_UTC_FMT.format(Instant.ofEpochMilli(exportedAtMs)));
            root.put("threadCount", safeThreads.size());

            JSONArray threadsArr = new JSONArray();
            for (ExportThread thread : safeThreads) {
                JSONObject tObj = new JSONObject();
                tObj.put("id", thread.id);
                tObj.put("type", thread.isGroup ? "group" : "dm");
                tObj.put("isGroup", thread.isGroup);
                tObj.put("title", thread.title);
                tObj.put("messageCount", thread.messages.size());
                tObj.put("unsentCount", thread.unsentCount());

                JSONArray msgsArr = new JSONArray();
                for (ExportMessage msg : thread.messages) {
                    JSONObject mObj = new JSONObject();
                    mObj.put("id", msg.id);
                    mObj.put("senderUid", msg.senderUid);
                    mObj.put("senderName", msg.senderName);
                    mObj.put("timestampMs", msg.timestampMs);
                    if (msg.timestampMs > 0L) {
                        mObj.put("timestamp", ISO_UTC_FMT.format(Instant.ofEpochMilli(msg.timestampMs)));
                    }
                    mObj.put("unsent", msg.unsent);
                    if (msg.unsent) {
                        mObj.put("tag", UNSENT_TAG);
                    }
                    mObj.put("body", msg.body);
                    mObj.put("formattedBody", msg.unsent
                            ? (msg.body.isEmpty() ? UNSENT_TAG : UNSENT_TAG + " " + msg.body)
                            : msg.body);
                    if (!msg.attachmentUrl.isEmpty()) {
                        mObj.put("attachmentUrl", msg.attachmentUrl);
                    }
                    if (!msg.reactionsSummary.isEmpty()) {
                        mObj.put("reactions", msg.reactionsSummary);
                    }
                    msgsArr.put(mObj);
                }
                tObj.put("messages", msgsArr);
                threadsArr.put(tObj);
            }
            root.put("threads", threadsArr);
            return root.toString(2);
        } catch (JSONException ex) {
            throw new IllegalStateException("Failed serializing chat export JSON: " + ex.getMessage(), ex);
        }
    }

    /**
     * Merges two message lists (e.g. live JS DM messages + {@link LocketUnsentStore} vault entries),
     * deduplicating by message UID (and synthetic UID upgrades) while preserving {@code unsent}
     * flags, then sorting chronologically oldest-first.
     */
    public static List<ExportMessage> mergeAndSortMessages(
            List<ExportMessage> primary,
            List<ExportMessage> secondary
    ) {
        int estSize = (primary != null ? primary.size() : 0) + (secondary != null ? secondary.size() : 0);
        List<ExportMessage> combined = new ArrayList<>(Math.max(16, estSize));
        Map<String, Integer> idIndex = new HashMap<>(Math.max(16, estSize * 2));
        Map<Long, List<Integer>> bucketIndex = new HashMap<>(Math.max(16, estSize));
        if (primary != null) {
            for (ExportMessage m : primary) {
                if (m != null) {
                    upsertMergedMessage(combined, idIndex, bucketIndex, m);
                }
            }
        }
        if (secondary != null) {
            for (ExportMessage m : secondary) {
                if (m != null) {
                    upsertMergedMessage(combined, idIndex, bucketIndex, m);
                }
            }
        }
        Collections.sort(combined, new Comparator<ExportMessage>() {
            @Override
            public int compare(ExportMessage a, ExportMessage b) {
                int c = Long.compare(a.timestampMs, b.timestampMs);
                if (c != 0) {
                    return c;
                }
                return a.id.compareTo(b.id);
            }
        });
        return combined;
    }

    private static void upsertMergedMessage(
            List<ExportMessage> list,
            Map<String, Integer> idIndex,
            Map<Long, List<Integer>> bucketIndex,
            ExportMessage candidate
    ) {
        boolean candSynthetic = isSyntheticMessageUid(candidate.id);
        int matchIdx = -1;
        if (!candidate.id.isEmpty()) {
            Integer exact = idIndex.get(candidate.id);
            if (exact != null) {
                matchIdx = exact.intValue();
            }
        }
        if (matchIdx < 0 && candidate.timestampMs > 0L) {
            long baseBucket = candidate.timestampMs / 2000L;
            for (long b = baseBucket - 1L; b <= baseBucket + 1L && matchIdx < 0; b++) {
                List<Integer> bucketEntries = bucketIndex.get(Long.valueOf(b));
                if (bucketEntries == null) {
                    continue;
                }
                for (int j = 0; j < bucketEntries.size(); j++) {
                    int idx = bucketEntries.get(j).intValue();
                    ExportMessage existing = list.get(idx);
                    boolean existSynthetic = isSyntheticMessageUid(existing.id);
                    if ((candSynthetic || existSynthetic)
                            && existing.timestampMs > 0L
                            && Math.abs(candidate.timestampMs - existing.timestampMs) < 2000L
                            && candidate.senderUid.equals(existing.senderUid)
                            && candidate.body.equals(existing.body)) {
                        matchIdx = idx;
                        break;
                    }
                }
            }
        }
        if (matchIdx >= 0) {
            ExportMessage existing = list.get(matchIdx);
            boolean existSynthetic = isSyntheticMessageUid(existing.id);
            String bestId = (!candSynthetic && existSynthetic && !candidate.id.isEmpty())
                    ? candidate.id
                    : (!existing.id.isEmpty() ? existing.id : candidate.id);
            String bestSenderUid = !existing.senderUid.isEmpty() ? existing.senderUid : candidate.senderUid;
            String bestSenderName = pickBetterName(existing.senderName, candidate.senderName, bestSenderUid);
            String bestBody = !existing.body.isEmpty() ? existing.body : candidate.body;
            long bestTs = existing.timestampMs > 0L ? existing.timestampMs : candidate.timestampMs;
            boolean mergedUnsent = existing.unsent || candidate.unsent;
            String bestAttach = !existing.attachmentUrl.isEmpty() ? existing.attachmentUrl : candidate.attachmentUrl;
            String bestReact = !existing.reactionsSummary.isEmpty() ? existing.reactionsSummary : candidate.reactionsSummary;
            ExportMessage merged = new ExportMessage(
                    bestId,
                    bestSenderUid,
                    bestSenderName,
                    bestBody,
                    bestTs,
                    mergedUnsent,
                    bestAttach,
                    bestReact
            );
            list.set(matchIdx, merged);
            if (!bestId.isEmpty()) {
                idIndex.put(bestId, Integer.valueOf(matchIdx));
            }
            if (!candidate.id.isEmpty()) {
                idIndex.put(candidate.id, Integer.valueOf(matchIdx));
            }
            if (existing.timestampMs <= 0L && bestTs > 0L) {
                addToTimestampBucket(bucketIndex, bestTs, matchIdx);
            }
            return;
        }
        int newIdx = list.size();
        list.add(candidate);
        if (!candidate.id.isEmpty()) {
            idIndex.put(candidate.id, Integer.valueOf(newIdx));
        }
        if (candidate.timestampMs > 0L) {
            addToTimestampBucket(bucketIndex, candidate.timestampMs, newIdx);
        }
    }

    private static void addToTimestampBucket(Map<Long, List<Integer>> bucketIndex, long tsMs, int idx) {
        Long key = Long.valueOf(tsMs / 2000L);
        List<Integer> bucket = bucketIndex.get(key);
        if (bucket == null) {
            bucket = new ArrayList<>(4);
            bucketIndex.put(key, bucket);
        }
        bucket.add(Integer.valueOf(idx));
    }

    private static boolean isSyntheticMessageUid(String id) {
        if (id == null || id.isEmpty()) {
            return true;
        }
        return id.indexOf(':') >= 0 || id.startsWith("lp_");
    }

    private static String pickBetterName(String a, String b, String uid) {
        boolean aGood = a != null && !a.isEmpty() && !a.equals(uid) && !"Friend".equals(a) && !"Unknown".equals(a);
        boolean bGood = b != null && !b.isEmpty() && !b.equals(uid) && !"Friend".equals(b) && !"Unknown".equals(b);
        if (aGood) {
            return a;
        }
        if (bGood) {
            return b;
        }
        return (a != null && !a.isEmpty()) ? a : (b != null ? b : "");
    }

    // --- Package-private row parsers for deterministic JVM unit tests ---

    static ExportMessage parseGroupMessageRow(
            String id,
            String senderUid,
            String senderName,
            long sentAtMs,
            String deletedAtRaw,
            String bodyJsonRaw,
            String fallbackBody,
            String reactionsJsonRaw,
            int syntheticTombstone
    ) {
        boolean deletedFlag = isNonEmptyDeletedAt(deletedAtRaw) || syntheticTombstone != 0;
        String[] bodyAndMedia = extractGroupBodyAndAttachment(bodyJsonRaw, fallbackBody);
        String bodyText = bodyAndMedia[0];
        String mediaUrl = bodyAndMedia[1];
        boolean bodyMarkedUnsent = "1".equals(bodyAndMedia[2]);
        if (bodyText.isEmpty() && deletedFlag && mediaUrl.isEmpty()) {
            bodyText = "<unsent message>";
        }
        String reactions = parseReactionsSummary(reactionsJsonRaw);
        return new ExportMessage(
                id,
                senderUid,
                senderName,
                bodyText,
                sentAtMs,
                deletedFlag || bodyMarkedUnsent,
                mediaUrl,
                reactions
        );
    }

    static List<ExportMessage> parseVaultConversationEntries(
            JSONArray vaultArr,
            String authUid,
            Context context,
            Map<String, String> extraNames
    ) {
        if (vaultArr == null || vaultArr.length() == 0) {
            return Collections.emptyList();
        }
        List<ExportMessage> result = new ArrayList<>(vaultArr.length());
        for (int i = 0; i < vaultArr.length(); i++) {
            JSONObject wrapper = vaultArr.optJSONObject(i);
            if (wrapper == null) {
                continue;
            }
            JSONObject msgObj = wrapper.has("m") && wrapper.opt("m") instanceof JSONObject
                    ? wrapper.optJSONObject("m")
                    : wrapper;
            if (msgObj == null) {
                continue;
            }
            boolean unsent = wrapper.optBoolean("u", false) || msgObj.optBoolean("unsent", false);
            ExportMessage parsed = parseDmMessageObject(msgObj, unsent, authUid, context, extraNames);
            if (parsed != null) {
                result.add(parsed);
            }
        }
        return result;
    }

    static void resetDmCacheForTesting() {
        synchronized (DM_LOCK) {
            STAGING_DMS.clear();
            CACHED_DMS.clear();
            cachedAuthUid = "";
            dmReadyDelivered = true;
            pendingReadyCallback = null;
        }
    }

    // --- Thread loading (Group SQLite + 1-on-1 DM Merge) ---

    private static List<ExportThread> loadAllExportThreads(Context context, Set<String> selectedFilter) {
        if (context != null) {
            LocketFriendMuteStore.init(context);
            LocketUnsentStore.init(context);
        }
        List<ExportThread> all = new ArrayList<>();
        all.addAll(loadGroupThreadsFromSqlite(context, selectedFilter));
        all.addAll(loadDmThreadsMerged(context, selectedFilter));

        Collections.sort(all, new Comparator<ExportThread>() {
            @Override
            public int compare(ExportThread a, ExportThread b) {
                int c = Long.compare(b.lastTimestampMs(), a.lastTimestampMs());
                if (c != 0) {
                    return c;
                }
                return a.title.compareToIgnoreCase(b.title);
            }
        });
        return all;
    }

    private static List<ExportThread> loadGroupThreadsFromSqlite(Context context, Set<String> selectedFilter) {
        if (context == null || context.getFilesDir() == null) {
            return Collections.emptyList();
        }
        File dbFile = new File(new File(context.getFilesDir(), SQLITE_SUBDIR), GROUPS_DB_NAME);
        if (!dbFile.isFile() || dbFile.length() <= 0L) {
            return Collections.emptyList();
        }

        String myUid;
        synchronized (DM_LOCK) {
            myUid = cachedAuthUid;
        }

        SQLiteDatabase db = null;
        try {
            db = SQLiteDatabase.openDatabase(
                    dbFile.getAbsolutePath(),
                    null,
                    SQLiteDatabase.OPEN_READONLY | SQLiteDatabase.NO_LOCALIZED_COLLATORS
            );
            Set<String> tables = readSqliteTableNames(db);
            if (!tables.contains("messages")) {
                return Collections.emptyList();
            }

            Map<String, String> groupTitles = new LinkedHashMap<>();
            Map<String, String> memberDisplayNames = new HashMap<>();

            if (tables.contains("groups")) {
                Set<String> groupCols = readTableColumns(db, "groups");
                readGroupsMetadata(db, groupCols, context, myUid, groupTitles, memberDisplayNames);
            }
            if (tables.contains("group_members")) {
                Set<String> memberCols = readTableColumns(db, "group_members");
                enrichGroupTitlesFromMembers(db, memberCols, context, myUid, groupTitles, memberDisplayNames);
            }

            Set<String> msgCols = readTableColumns(db, "messages");
            String colId = pickColumn(msgCols, "id", "uid", "message_id");
            String colGroupId = pickColumn(msgCols, "group_id", "groupId");
            String colSender = pickColumn(msgCols, "sender_id", "senderId", "sender_uid", "user_id", "user");
            String colSentAt = pickColumn(msgCols, "sent_at", "sentAt", "created_at", "createdAt", "activity_at");
            String colDeletedAt = pickColumn(msgCols, "deleted_at", "deletedAt");
            String colBodyJson = pickColumn(msgCols, "body_json", "bodyJson");
            String colBodyFallback = pickColumn(msgCols, "body", "text", "content");
            String colReactions = pickColumn(msgCols, "reactions_json", "reactionsJson");
            String colTombstone = pickColumn(msgCols, "synthetic_tombstone", "syntheticTombstone");

            if (colGroupId == null) {
                return Collections.emptyList();
            }

            List<String> whereArgs = new ArrayList<>();
            String whereClause = buildGroupIdWhereClause(colGroupId, selectedFilter, whereArgs);
            if (whereClause == null) {
                return Collections.emptyList();
            }
            String orderClause = colSentAt != null ? (" ORDER BY " + quoteIdent(colSentAt) + " ASC") : "";
            String[] selectionArgs = whereArgs.isEmpty() ? null : whereArgs.toArray(new String[0]);
            Map<String, List<ExportMessage>> byGroup = new LinkedHashMap<>();

            try (Cursor c = db.rawQuery("SELECT * FROM messages" + whereClause + orderClause, selectionArgs)) {
                int idxId = colId != null ? c.getColumnIndex(colId) : -1;
                int idxGroup = c.getColumnIndex(colGroupId);
                int idxSender = colSender != null ? c.getColumnIndex(colSender) : -1;
                int idxSentAt = colSentAt != null ? c.getColumnIndex(colSentAt) : -1;
                int idxDeletedAt = colDeletedAt != null ? c.getColumnIndex(colDeletedAt) : -1;
                int idxBodyJson = colBodyJson != null ? c.getColumnIndex(colBodyJson) : -1;
                int idxBodyFallback = colBodyFallback != null ? c.getColumnIndex(colBodyFallback) : -1;
                int idxReactions = colReactions != null ? c.getColumnIndex(colReactions) : -1;
                int idxTombstone = colTombstone != null ? c.getColumnIndex(colTombstone) : -1;

                while (c.moveToNext()) {
                    String rawGroupId = safeCursorString(c, idxGroup);
                    if (rawGroupId.isEmpty()) {
                        continue;
                    }
                    String threadId = PREFIX_GROUP + rawGroupId;
                    if (!matchesThreadFilter(selectedFilter, threadId, rawGroupId)) {
                        continue;
                    }
                    List<ExportMessage> list = byGroup.get(rawGroupId);
                    if (list == null) {
                        list = new ArrayList<>();
                        byGroup.put(rawGroupId, list);
                    }
                    if (list.size() >= MAX_MESSAGES_PER_THREAD) {
                        continue;
                    }
                    String msgId = safeCursorString(c, idxId);
                    String senderUid = safeCursorString(c, idxSender);
                    long sentAtMs = parseFlexibleTimestampMs(safeCursorString(c, idxSentAt));
                    String deletedRaw = (idxDeletedAt >= 0 && !c.isNull(idxDeletedAt))
                            ? safeCursorString(c, idxDeletedAt)
                            : null;
                    String bodyJson = safeCursorString(c, idxBodyJson);
                    String fallbackBody = safeCursorString(c, idxBodyFallback);
                    String reactionsJson = safeCursorString(c, idxReactions);
                    int tombstone = (idxTombstone >= 0 && !c.isNull(idxTombstone)) ? c.getInt(idxTombstone) : 0;

                    String senderName = resolveParticipantName(context, senderUid, myUid, memberDisplayNames);
                    if (msgId.isEmpty()) {
                        msgId = "grp_" + senderUid + "_" + sentAtMs + "_" + list.size();
                    }
                    list.add(parseGroupMessageRow(
                            msgId,
                            senderUid,
                            senderName,
                            sentAtMs,
                            deletedRaw,
                            bodyJson,
                            fallbackBody,
                            reactionsJson,
                            tombstone
                    ));
                }
            }

            List<ExportThread> result = new ArrayList<>(byGroup.size());
            for (Map.Entry<String, List<ExportMessage>> entry : byGroup.entrySet()) {
                String rawGroupId = entry.getKey();
                List<ExportMessage> sortedMsgs = mergeAndSortMessages(entry.getValue(), null);
                if (sortedMsgs.isEmpty()) {
                    continue;
                }
                String title = groupTitles.get(rawGroupId);
                if (title == null || title.trim().isEmpty()) {
                    title = "Group Chat (" + shortenUid(rawGroupId) + ")";
                }
                result.add(new ExportThread(PREFIX_GROUP + rawGroupId, true, title, sortedMsgs));
            }
            return result;
        } catch (RuntimeException ex) {
            LocketPatchesLogger.warn("ChatExport", "Could not read groups.db: " + ex.getMessage());
            return Collections.emptyList();
        } finally {
            if (db != null) {
                try {
                    db.close();
                } catch (RuntimeException ignored) {
                    // Best-effort close.
                }
            }
        }
    }

    private static Set<String> readSqliteTableNames(SQLiteDatabase db) {
        Set<String> names = new HashSet<>();
        try (Cursor c = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table'", null)) {
            while (c.moveToNext()) {
                String name = c.getString(0);
                if (name != null && !name.isEmpty()) {
                    names.add(name);
                }
            }
        }
        return names;
    }

    private static Set<String> readTableColumns(SQLiteDatabase db, String tableName) {
        Set<String> cols = new LinkedHashSet<>();
        try (Cursor c = db.rawQuery("PRAGMA table_info(" + quoteIdent(tableName) + ")", null)) {
            int nameIdx = c.getColumnIndex("name");
            if (nameIdx < 0) {
                nameIdx = 1;
            }
            while (c.moveToNext()) {
                if (nameIdx < c.getColumnCount() && !c.isNull(nameIdx)) {
                    String col = c.getString(nameIdx);
                    if (col != null && !col.isEmpty()) {
                        cols.add(col);
                    }
                }
            }
        }
        return cols;
    }

    private static void readGroupsMetadata(
            SQLiteDatabase db,
            Set<String> groupCols,
            Context context,
            String myUid,
            Map<String, String> outTitles,
            Map<String, String> outMemberNames
    ) {
        String colId = pickColumn(groupCols, "id", "group_id", "uid");
        if (colId == null) {
            return;
        }
        String colTitle = pickColumn(groupCols, "title", "name", "group_name");
        String colMeta = pickColumn(groupCols, "metadata_json", "metadataJson", "metadata");
        try (Cursor c = db.rawQuery("SELECT * FROM groups", null)) {
            int idxId = c.getColumnIndex(colId);
            int idxTitle = colTitle != null ? c.getColumnIndex(colTitle) : -1;
            int idxMeta = colMeta != null ? c.getColumnIndex(colMeta) : -1;
            while (c.moveToNext()) {
                String groupId = safeCursorString(c, idxId);
                if (groupId.isEmpty()) {
                    continue;
                }
                String title = safeCursorString(c, idxTitle);
                String metaRaw = safeCursorString(c, idxMeta);
                if (!metaRaw.isEmpty()) {
                    try {
                        JSONObject meta = new JSONObject(metaRaw);
                        if (title.isEmpty()) {
                            title = firstNonEmpty(
                                    meta.optString("name", ""),
                                    meta.optString("title", ""),
                                    meta.optString("group_name", "")
                            );
                        }
                        JSONArray users = meta.optJSONArray("users");
                        List<String> memberFirstNames = new ArrayList<>();
                        if (users != null) {
                            for (int i = 0; i < users.length(); i++) {
                                JSONObject u = users.optJSONObject(i);
                                if (u == null) {
                                    continue;
                                }
                                String uUid = firstNonEmpty(
                                        u.optString("uid", ""),
                                        u.optString("id", ""),
                                        u.optString("user_id", "")
                                );
                                String fullName = buildUserDisplayName(u);
                                if (!uUid.isEmpty() && !fullName.isEmpty()) {
                                    outMemberNames.put(uUid, fullName);
                                }
                                if (!fullName.isEmpty() && (myUid.isEmpty() || !myUid.equals(uUid))) {
                                    memberFirstNames.add(fullName);
                                }
                            }
                        }
                        if (title.isEmpty() && !memberFirstNames.isEmpty()) {
                            title = joinNamesForTitle(memberFirstNames);
                        }
                    } catch (JSONException ignored) {
                        // Ignore malformed group metadata JSON.
                    }
                }
                if (!title.isEmpty()) {
                    outTitles.put(groupId, title);
                }
            }
        }
    }

    private static void enrichGroupTitlesFromMembers(
            SQLiteDatabase db,
            Set<String> memberCols,
            Context context,
            String myUid,
            Map<String, String> outTitles,
            Map<String, String> outMemberNames
    ) {
        String colGroupId = pickColumn(memberCols, "group_id", "groupId");
        String colUserId = pickColumn(memberCols, "user_id", "userId", "uid");
        if (colGroupId == null || colUserId == null) {
            return;
        }
        Map<String, List<String>> namesByGroup = new LinkedHashMap<>();
        try (Cursor c = db.rawQuery("SELECT " + quoteIdent(colGroupId) + ", " + quoteIdent(colUserId)
                + " FROM group_members", null)) {
            while (c.moveToNext()) {
                String gid = safeCursorString(c, 0);
                String uid = safeCursorString(c, 1);
                if (gid.isEmpty() || uid.isEmpty() || outTitles.containsKey(gid)) {
                    continue;
                }
                if (!myUid.isEmpty() && myUid.equals(uid)) {
                    continue;
                }
                String resolved = outMemberNames.get(uid);
                if (resolved == null || resolved.isEmpty()) {
                    resolved = LocketFriendMuteStore.resolveDisplayName(context, uid);
                }
                if (resolved != null && !resolved.isEmpty()) {
                    List<String> list = namesByGroup.get(gid);
                    if (list == null) {
                        list = new ArrayList<>();
                        namesByGroup.put(gid, list);
                    }
                    if (!list.contains(resolved)) {
                        list.add(resolved);
                    }
                }
            }
        }
        for (Map.Entry<String, List<String>> entry : namesByGroup.entrySet()) {
            if (!entry.getValue().isEmpty() && !outTitles.containsKey(entry.getKey())) {
                outTitles.put(entry.getKey(), joinNamesForTitle(entry.getValue()));
            }
        }
    }

    private static List<ExportThread> loadDmThreadsMerged(Context context, Set<String> selectedFilter) {
        Map<String, JsDmConversation> jsConvs;
        String myUid;
        synchronized (DM_LOCK) {
            jsConvs = new LinkedHashMap<>(CACHED_DMS);
            myUid = cachedAuthUid;
        }

        Map<String, JSONArray> vaultByConv = loadVaultConversationsMap(context);
        Set<String> allConvUids = new LinkedHashSet<>();
        allConvUids.addAll(jsConvs.keySet());
        allConvUids.addAll(vaultByConv.keySet());

        List<ExportThread> threads = new ArrayList<>(allConvUids.size());
        for (String convUid : allConvUids) {
            if (convUid == null || convUid.isEmpty()) {
                continue;
            }
            String threadId = PREFIX_DM + convUid;
            if (!matchesThreadFilter(selectedFilter, threadId, convUid)) {
                continue;
            }

            JsDmConversation jsConv = jsConvs.get(convUid);
            Map<String, String> convMemberNames = jsConv != null ? jsConv.memberNames : Collections.<String, String>emptyMap();

            List<ExportMessage> jsMsgs = new ArrayList<>();
            if (jsConv != null) {
                for (JSONObject raw : jsConv.rawMessages) {
                    ExportMessage parsed = parseDmMessageObject(raw, false, myUid, context, convMemberNames);
                    if (parsed != null) {
                        jsMsgs.add(parsed);
                    }
                }
            }

            List<ExportMessage> vaultMsgs = parseVaultConversationEntries(
                    vaultByConv.get(convUid),
                    myUid,
                    context,
                    convMemberNames
            );

            List<ExportMessage> merged = mergeAndSortMessages(jsMsgs, vaultMsgs);
            if (merged.isEmpty()) {
                continue;
            }

            String title = resolveDmThreadTitle(context, convUid, myUid, jsConv, merged);
            threads.add(new ExportThread(threadId, false, title, merged));
        }
        return threads;
    }

    private static Map<String, JSONArray> loadVaultConversationsMap(Context context) {
        Map<String, JSONArray> result = new LinkedHashMap<>();
        Map<String, JSONArray> memSnapshot = LocketUnsentStore.exportConversationsSnapshot();
        if (memSnapshot != null && !memSnapshot.isEmpty()) {
            for (Map.Entry<String, JSONArray> entry : memSnapshot.entrySet()) {
                String convUid = entry.getKey();
                JSONArray arr = entry.getValue();
                if (convUid != null && !convUid.isEmpty() && arr != null && arr.length() > 0) {
                    result.put(convUid, arr);
                }
            }
        }
        if (result.isEmpty()) {
            String rawVault = LocketUnsentStore.exportRawVaultJson();
            mergeVaultJsonIntoMap(rawVault, result);
        }

        if (context != null && context.getFilesDir() != null) {
            if (result.isEmpty()) {
                File primary = new File(context.getFilesDir(), PRIMARY_VAULT_FILE_NAME);
                if (primary.isFile()) {
                    mergeVaultJsonIntoMap(readUtf8Bounded(primary, 8 * 1024 * 1024), result);
                }
            }
            File alt = new File(context.getFilesDir(), ALT_VAULT_FILE_NAME);
            if (alt.isFile()) {
                mergeVaultJsonIntoMap(readUtf8Bounded(alt, 8 * 1024 * 1024), result);
            }
        }
        return result;
    }

    private static void mergeVaultJsonIntoMap(String rawVaultJson, Map<String, JSONArray> out) {
        if (rawVaultJson == null || rawVaultJson.trim().isEmpty()) {
            return;
        }
        try {
            JSONObject root = new JSONObject(rawVaultJson);
            JSONObject convs = root.has("conversations") && root.opt("conversations") instanceof JSONObject
                    ? root.optJSONObject("conversations")
                    : root;
            if (convs == null) {
                return;
            }
            Iterator<String> keys = convs.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                if ("v".equals(k)) {
                    continue;
                }
                JSONArray arr = convs.optJSONArray(k);
                if (arr == null || arr.length() == 0) {
                    continue;
                }
                JSONArray existing = out.get(k);
                if (existing == null) {
                    out.put(k, arr);
                } else {
                    JSONArray combined = new JSONArray();
                    for (int i = 0; i < existing.length(); i++) {
                        combined.put(existing.opt(i));
                    }
                    for (int i = 0; i < arr.length(); i++) {
                        combined.put(arr.opt(i));
                    }
                    out.put(k, combined);
                }
            }
        } catch (JSONException ignored) {
            // Skip malformed vault JSON.
        }
    }

    private static JsDmConversation parseJsConversation(JSONObject conv) {
        if (conv == null) {
            return null;
        }
        String convUid = firstNonEmpty(
                conv.optString("uid", ""),
                conv.optString("id", ""),
                conv.optString("conversation_id", "")
        );
        if (convUid.isEmpty()) {
            return null;
        }

        String explicitTitle = firstNonEmpty(
                conv.optString("title", ""),
                conv.optString("name", "")
        );

        List<String> memberUids = new ArrayList<>();
        Map<String, String> memberNames = new HashMap<>();

        JSONArray membersArr = conv.optJSONArray("members");
        if (membersArr != null) {
            for (int i = 0; i < membersArr.length(); i++) {
                Object elem = membersArr.opt(i);
                if (elem instanceof String) {
                    String mUid = ((String) elem).trim();
                    if (!mUid.isEmpty()) {
                        memberUids.add(mUid);
                    }
                } else if (elem instanceof JSONObject) {
                    JSONObject u = (JSONObject) elem;
                    String mUid = firstNonEmpty(u.optString("uid", ""), u.optString("id", ""));
                    if (!mUid.isEmpty()) {
                        memberUids.add(mUid);
                        String nm = buildUserDisplayName(u);
                        if (!nm.isEmpty()) {
                            memberNames.put(mUid, nm);
                        }
                    }
                }
            }
        }

        JSONObject otherObj = conv.optJSONObject("other_user");
        if (otherObj == null) {
            otherObj = conv.optJSONObject("otherUser");
        }
        if (otherObj != null) {
            String oUid = firstNonEmpty(otherObj.optString("uid", ""), otherObj.optString("id", ""));
            String oName = buildUserDisplayName(otherObj);
            if (!oUid.isEmpty()) {
                if (!memberUids.contains(oUid)) {
                    memberUids.add(oUid);
                }
                if (!oName.isEmpty()) {
                    memberNames.put(oUid, oName);
                }
            } else if (!oName.isEmpty() && explicitTitle.isEmpty()) {
                explicitTitle = oName;
            }
        } else {
            String otherUidStr = firstNonEmpty(
                    conv.optString("other_user", ""),
                    conv.optString("otherUser", "")
            );
            if (!otherUidStr.isEmpty() && !memberUids.contains(otherUidStr)) {
                memberUids.add(otherUidStr);
            }
        }

        List<JSONObject> rawMessages = new ArrayList<>();
        JSONArray msgsArr = conv.optJSONArray("messages");
        if (msgsArr != null) {
            int limit = Math.min(msgsArr.length(), MAX_MESSAGES_PER_THREAD);
            for (int i = 0; i < limit; i++) {
                JSONObject m = msgsArr.optJSONObject(i);
                if (m != null) {
                    rawMessages.add(m);
                }
            }
        }
        JSONObject latest = conv.optJSONObject("latestMessage");
        if (latest == null) {
            latest = conv.optJSONObject("latest_message");
        }
        if (latest != null) {
            rawMessages.add(latest);
        }

        return new JsDmConversation(convUid, explicitTitle, memberUids, memberNames, rawMessages);
    }

    private static ExportMessage parseDmMessageObject(
            JSONObject m,
            boolean forceUnsent,
            String authUid,
            Context context,
            Map<String, String> extraNames
    ) {
        if (m == null) {
            return null;
        }
        String senderUid = firstNonEmpty(
                m.optString("sender", ""),
                m.optString("sender_uid", ""),
                m.optString("senderId", ""),
                m.optString("user", "")
        );
        Object rawCreatedAt = m.has("createdAt") ? m.opt("createdAt")
                : (m.has("created_at") ? m.opt("created_at") : m.opt("sentAt"));
        long tsMs = parseFlexibleTimestampMs(rawCreatedAt);

        String id = firstNonEmpty(m.optString("uid", ""), m.optString("id", ""));
        if (id.isEmpty()) {
            if (tsMs > 0L || !senderUid.isEmpty()) {
                id = "lp_dm_" + senderUid + "_" + tsMs;
            } else {
                return null;
            }
        }

        String rawBody = firstNonEmpty(
                m.optString("body", ""),
                m.optString("text", ""),
                m.optString("content", "")
        );
        boolean hadMarker = hadLeadingUnsentMarker(rawBody);
        boolean deletedFlag = isNonEmptyDeletedAt(m.optString("deletedAt", ""))
                || isNonEmptyDeletedAt(m.optString("deleted_at", ""))
                || m.has("deletedMoment");
        String cleanBody = stripLeadingUnsentMarkers(rawBody);

        String attachmentUrl = sanitizeHttpUrl(firstNonEmpty(
                m.optString("thumbnailUrl", ""),
                m.optString("thumbnail_url", ""),
                m.optString("videoUrl", ""),
                m.optString("video_url", "")
        ));
        if (attachmentUrl.isEmpty() && m.opt("replyMoment") instanceof JSONObject) {
            JSONObject rm = m.optJSONObject("replyMoment");
            if (rm != null) {
                attachmentUrl = sanitizeHttpUrl(firstNonEmpty(
                        rm.optString("video_url", ""),
                        rm.optString("thumbnail_url", ""),
                        rm.optString("thumbnailUrl", "")
                ));
            }
        } else if (cleanBody.isEmpty() && m.has("replyMoment") && !m.isNull("replyMoment")) {
            cleanBody = "<moment reply>";
        }

        String reactions = parseReactionsValue(m.opt("reactions"));
        String senderName = resolveParticipantName(context, senderUid, authUid, extraNames);

        return new ExportMessage(
                id,
                senderUid,
                senderName,
                cleanBody,
                tsMs,
                forceUnsent || hadMarker || deletedFlag,
                attachmentUrl,
                reactions
        );
    }

    private static String resolveDmThreadTitle(
            Context context,
            String convUid,
            String myUid,
            JsDmConversation jsConv,
            List<ExportMessage> messages
    ) {
        if (jsConv != null && !jsConv.explicitTitle.isEmpty()) {
            return jsConv.explicitTitle;
        }
        String peerUid = "";
        if (jsConv != null) {
            for (String mUid : jsConv.memberUids) {
                if (myUid.isEmpty() || !myUid.equals(mUid)) {
                    peerUid = mUid;
                    break;
                }
            }
            if (!peerUid.isEmpty()) {
                String fromConv = jsConv.memberNames.get(peerUid);
                if (fromConv != null && !fromConv.isEmpty()) {
                    return fromConv;
                }
            }
        }
        if (peerUid.isEmpty() && convUid.indexOf('_') > 0) {
            String[] parts = convUid.split("_");
            for (String part : parts) {
                if (!part.isEmpty() && (myUid.isEmpty() || !myUid.equals(part))) {
                    peerUid = part;
                    break;
                }
            }
        }
        if (peerUid.isEmpty()) {
            for (ExportMessage m : messages) {
                if (!m.senderUid.isEmpty() && (myUid.isEmpty() || !myUid.equals(m.senderUid))) {
                    peerUid = m.senderUid;
                    break;
                }
            }
        }
        if (!peerUid.isEmpty()) {
            String resolved = LocketFriendMuteStore.resolveDisplayName(context, peerUid);
            if (resolved != null && !resolved.trim().isEmpty()) {
                return resolved.trim();
            }
            return "DM (" + shortenUid(peerUid) + ")";
        }
        return "DM (" + shortenUid(convUid) + ")";
    }

    private static String resolveParticipantName(
            Context context,
            String uid,
            String authUid,
            Map<String, String> extraNames
    ) {
        if (uid == null || uid.isEmpty()) {
            return "Unknown";
        }
        if (authUid != null && !authUid.isEmpty() && authUid.equals(uid)) {
            return "You";
        }
        if (extraNames != null) {
            String local = extraNames.get(uid);
            if (local != null && !local.trim().isEmpty()) {
                return local.trim();
            }
        }
        String friendName = LocketFriendMuteStore.resolveDisplayName(context, uid);
        if (friendName != null && !friendName.trim().isEmpty()) {
            return friendName.trim();
        }
        return shortenUid(uid);
    }

    // --- Group body_json & reactions_json extractors ---

    private static String[] extractGroupBodyAndAttachment(String bodyJsonRaw, String fallbackBody) {
        String text = "";
        String mediaUrl = "";
        boolean unsentMarker = false;

        if (bodyJsonRaw != null && !bodyJsonRaw.trim().isEmpty()) {
            String trimmed = bodyJsonRaw.trim();
            if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
                try {
                    JSONObject obj = new JSONObject(trimmed);
                    String type = obj.optString("type", "").trim();
                    String candidate = firstNonEmpty(
                            obj.optString("content", ""),
                            obj.optString("text", ""),
                            obj.optString("body", ""),
                            obj.optString("caption", ""),
                            obj.optString("message", "")
                    );
                    if (hadLeadingUnsentMarker(candidate)) {
                        unsentMarker = true;
                        candidate = stripLeadingUnsentMarkers(candidate);
                    }
                    text = candidate;
                    mediaUrl = sanitizeHttpUrl(firstNonEmpty(
                            obj.optString("video_url", ""),
                            obj.optString("videoUrl", ""),
                            obj.optString("image_url", ""),
                            obj.optString("imageUrl", ""),
                            obj.optString("thumbnail_url", ""),
                            obj.optString("thumbnailUrl", ""),
                            obj.optString("url", "")
                    ));
                    if (mediaUrl.isEmpty() && obj.opt("moment") instanceof JSONObject) {
                        JSONObject mom = obj.optJSONObject("moment");
                        if (mom != null) {
                            mediaUrl = sanitizeHttpUrl(firstNonEmpty(
                                    mom.optString("video_url", ""),
                                    mom.optString("thumbnail_url", "")
                            ));
                        }
                    }
                    if (text.isEmpty() && !type.isEmpty() && !"text".equalsIgnoreCase(type)) {
                        text = "<" + type + ">";
                    }
                } catch (JSONException ignored) {
                    unsentMarker = hadLeadingUnsentMarker(trimmed);
                    text = stripLeadingUnsentMarkers(trimmed);
                }
            } else {
                unsentMarker = hadLeadingUnsentMarker(trimmed);
                text = stripLeadingUnsentMarkers(trimmed);
            }
        }

        if (text.isEmpty() && fallbackBody != null && !fallbackBody.trim().isEmpty()) {
            if (hadLeadingUnsentMarker(fallbackBody)) {
                unsentMarker = true;
            }
            text = stripLeadingUnsentMarkers(fallbackBody.trim());
        }

        return new String[]{text, mediaUrl, unsentMarker ? "1" : "0"};
    }

    private static String parseReactionsSummary(String reactionsJsonRaw) {
        if (reactionsJsonRaw == null || reactionsJsonRaw.trim().isEmpty()) {
            return "";
        }
        String trimmed = reactionsJsonRaw.trim();
        try {
            if (trimmed.startsWith("[")) {
                return parseReactionsValue(new JSONArray(trimmed));
            }
            if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
                return parseReactionsValue(new JSONObject(trimmed));
            }
        } catch (JSONException ignored) {
            // Ignore malformed reaction JSON.
        }
        return "";
    }

    private static String parseReactionsValue(Object raw) {
        if (raw == null || raw == JSONObject.NULL) {
            return "";
        }
        Map<String, Integer> counts = new LinkedHashMap<>();
        if (raw instanceof JSONArray) {
            JSONArray arr = (JSONArray) raw;
            for (int i = 0; i < arr.length(); i++) {
                Object elem = arr.opt(i);
                String emoji = "";
                if (elem instanceof String) {
                    emoji = ((String) elem).trim();
                } else if (elem instanceof JSONObject) {
                    JSONObject r = (JSONObject) elem;
                    emoji = firstNonEmpty(
                            r.optString("emoji", ""),
                            r.optString("value", ""),
                            r.optString("reaction", "")
                    );
                }
                if (!emoji.isEmpty()) {
                    Integer cur = counts.get(emoji);
                    counts.put(emoji, Integer.valueOf(cur == null ? 1 : cur.intValue() + 1));
                }
            }
        } else if (raw instanceof JSONObject) {
            JSONObject obj = (JSONObject) raw;
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                Object v = obj.opt(k);
                if (v instanceof JSONArray) {
                    int n = ((JSONArray) v).length();
                    if (n > 0) {
                        counts.put(k, Integer.valueOf(n));
                    }
                } else if (v instanceof String) {
                    String emoji = ((String) v).trim();
                    if (!emoji.isEmpty()) {
                        Integer cur = counts.get(emoji);
                        counts.put(emoji, Integer.valueOf(cur == null ? 1 : cur.intValue() + 1));
                    }
                }
            }
        }
        if (counts.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(entry.getKey());
            if (entry.getValue().intValue() > 1) {
                sb.append('×').append(entry.getValue().intValue());
            }
        }
        return sb.toString();
    }

    // --- FileProvider reflection (R8-resilient) & file utilities ---

    private static Uri resolveFileProviderUri(Context context, File file) {
        Method method = resolveFileProviderMethod(context);
        if (method == null) {
            return null;
        }
        String pkg = context.getPackageName();
        String[] authorities = new String[]{
                pkg + ".fileprovider",
                pkg + ".FileSystemFileProvider",
                pkg + ".rnshare.fileprovider"
        };
        for (String authority : authorities) {
            try {
                Object uriObj = method.invoke(null, context, authority, file);
                if (uriObj instanceof Uri) {
                    return (Uri) uriObj;
                }
            } catch (Exception ignored) {
                // Try next declared FileProvider authority if path root wasn't mapped in this provider.
            }
        }
        return null;
    }

    private static Method resolveFileProviderMethod(Context context) {
        if (fileProviderResolved) {
            return cachedGetUriForFileMethod;
        }
        synchronized (LocketChatExporter.class) {
            if (fileProviderResolved) {
                return cachedGetUriForFileMethod;
            }
            try {
                ClassLoader cl = context.getClassLoader();
                if (cl == null) {
                    cl = LocketChatExporter.class.getClassLoader();
                }
                Class<?> fpClass = Class.forName("androidx.core.content.FileProvider", false, cl);
                try {
                    Method exact = fpClass.getMethod("getUriForFile", Context.class, String.class, File.class);
                    exact.setAccessible(true);
                    cachedGetUriForFileMethod = exact;
                } catch (NoSuchMethodException obfuscated) {
                    for (Method m : fpClass.getDeclaredMethods()) {
                        int mods = m.getModifiers();
                        if (!Modifier.isStatic(mods) || m.getReturnType() != Uri.class) {
                            continue;
                        }
                        Class<?>[] params = m.getParameterTypes();
                        if (params.length == 3
                                && params[0] == Context.class
                                && params[1] == String.class
                                && params[2] == File.class) {
                            m.setAccessible(true);
                            cachedGetUriForFileMethod = m;
                            break;
                        }
                    }
                }
            } catch (Exception ex) {
                LocketPatchesLogger.warn("ChatExport", "FileProvider lookup failed: " + ex.getMessage());
            } finally {
                fileProviderResolved = true;
            }
            return cachedGetUriForFileMethod;
        }
    }

    private static void pruneStaleExportCacheFiles(File logsDir, long nowMs) {
        File[] children = logsDir.listFiles();
        if (children == null) {
            return;
        }
        for (File f : children) {
            if (f != null && f.isFile() && f.getName().startsWith(EXPORT_FILE_PREFIX)) {
                long age = nowMs - f.lastModified();
                if (age > EXPORT_CACHE_RETENTION_MS) {
                    //noinspection ResultOfMethodCallIgnored
                    f.delete();
                }
            }
        }
    }

    private static String readUtf8Bounded(File file, int maxBytes) {
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int total = 0;
            int n;
            while ((n = fis.read(buf)) >= 0) {
                int toWrite = Math.min(n, maxBytes - total);
                if (toWrite > 0) {
                    baos.write(buf, 0, toWrite);
                    total += toWrite;
                }
                if (total >= maxBytes) {
                    break;
                }
            }
            return new String(baos.toByteArray(), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
            return null;
        }
    }

    static String buildGroupIdWhereClause(
            String colGroupId,
            Set<String> selectedFilter,
            List<String> outArgs
    ) {
        if (selectedFilter == null || selectedFilter.isEmpty()) {
            return "";
        }
        Set<String> groupCandidates = new LinkedHashSet<>();
        for (String id : selectedFilter) {
            if (id == null) {
                continue;
            }
            String trimmed = id.trim();
            if (trimmed.isEmpty() || trimmed.startsWith(PREFIX_DM)) {
                continue;
            }
            if (trimmed.startsWith(PREFIX_GROUP)) {
                String raw = trimmed.substring(PREFIX_GROUP.length()).trim();
                if (!raw.isEmpty()) {
                    groupCandidates.add(raw);
                }
            } else {
                groupCandidates.add(trimmed);
            }
        }
        if (groupCandidates.isEmpty()) {
            return null;
        }
        if (groupCandidates.size() > 500) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(" WHERE ").append(quoteIdent(colGroupId)).append(" IN (");
        boolean first = true;
        for (String gid : groupCandidates) {
            if (!first) {
                sb.append(',');
            }
            sb.append('?');
            outArgs.add(gid);
            first = false;
        }
        sb.append(')');
        return sb.toString();
    }

    private static boolean matchesThreadFilter(Set<String> filter, String prefixedId, String rawId) {
        if (filter == null || filter.isEmpty()) {
            return true;
        }
        return filter.contains(prefixedId) || filter.contains(rawId);
    }

    private static String pickColumn(Set<String> existingCols, String... candidates) {
        for (String c : candidates) {
            if (existingCols.contains(c)) {
                return c;
            }
        }
        for (String c : candidates) {
            for (String col : existingCols) {
                if (col.equalsIgnoreCase(c)) {
                    return col;
                }
            }
        }
        return null;
    }

    private static String quoteIdent(String ident) {
        return "\"" + ident.replace("\"", "\"\"") + "\"";
    }

    private static String safeCursorString(Cursor c, int colIdx) {
        if (colIdx < 0 || colIdx >= c.getColumnCount() || c.isNull(colIdx)) {
            return "";
        }
        try {
            String val = c.getString(colIdx);
            return val != null ? val.trim() : "";
        } catch (RuntimeException ignored) {
            return "";
        }
    }

    static long parseFlexibleTimestampMs(Object raw) {
        if (raw == null || raw == JSONObject.NULL) {
            return 0L;
        }
        if (raw instanceof Number) {
            double num = ((Number) raw).doubleValue();
            if (Double.isNaN(num) || Double.isInfinite(num) || num <= 0.0d) {
                return 0L;
            }
            return num < EPOCH_MS_THRESHOLD ? Math.round(num * 1000.0d) : (long) num;
        }
        if (raw instanceof JSONObject) {
            return LocketBulkSaveManager.parseMomentDateMs(raw);
        }
        if (raw instanceof String) {
            String s = ((String) raw).trim();
            if (s.isEmpty() || "null".equalsIgnoreCase(s)) {
                return 0L;
            }
            try {
                double d = Double.parseDouble(s);
                return parseFlexibleTimestampMs(Double.valueOf(d));
            } catch (NumberFormatException ignored) {
                try {
                    return Instant.parse(s).toEpochMilli();
                } catch (RuntimeException ignoredIso) {
                    return 0L;
                }
            }
        }
        return 0L;
    }

    private static boolean isNonEmptyDeletedAt(String raw) {
        if (raw == null) {
            return false;
        }
        String t = raw.trim();
        return !t.isEmpty() && !"0".equals(t) && !"null".equalsIgnoreCase(t) && !"false".equalsIgnoreCase(t);
    }

    private static boolean hadLeadingUnsentMarker(String raw) {
        if (raw == null) {
            return false;
        }
        String t = raw.trim();
        return t.startsWith("[unsent]") || t.startsWith("[removed]");
    }

    private static String stripLeadingUnsentMarkers(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw;
        while (true) {
            String trimmed = s.trim();
            if (trimmed.startsWith("[unsent]")) {
                s = trimmed.substring("[unsent]".length()).trim();
            } else if (trimmed.startsWith("[removed]")) {
                s = trimmed.substring("[removed]".length()).trim();
            } else {
                break;
            }
        }
        return s;
    }

    private static String buildUserDisplayName(JSONObject u) {
        if (u == null) {
            return "";
        }
        String explicit = firstNonEmpty(u.optString("name", ""), u.optString("display_name", ""));
        if (!explicit.isEmpty()) {
            return explicit;
        }
        String first = firstNonEmpty(u.optString("first_name", ""), u.optString("firstName", ""));
        String last = firstNonEmpty(u.optString("last_name", ""), u.optString("lastName", ""));
        String combined = (first + " " + last).trim();
        if (!combined.isEmpty()) {
            return combined;
        }
        String handle = firstNonEmpty(u.optString("username", ""), u.optString("handle", ""));
        return !handle.isEmpty() ? "@" + handle : "";
    }

    private static String joinNamesForTitle(List<String> names) {
        if (names.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        int max = Math.min(names.size(), 3);
        for (int i = 0; i < max; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(names.get(i));
        }
        if (names.size() > 3) {
            sb.append(" +").append(names.size() - 3);
        }
        return sb.toString();
    }

    private static String shortenUid(String uid) {
        if (uid == null || uid.isEmpty()) {
            return "unknown";
        }
        return uid.length() > 8 ? uid.substring(0, 8) + "…" : uid;
    }

    private static String sanitizeHttpUrl(String raw) {
        if (raw == null) {
            return "";
        }
        String t = raw.trim();
        return (t.startsWith("https://") || t.startsWith("http://")) ? t : "";
    }

    private static String firstNonEmpty(String... candidates) {
        if (candidates == null) {
            return "";
        }
        for (String c : candidates) {
            if (c != null) {
                String t = c.trim();
                if (!t.isEmpty() && !"null".equalsIgnoreCase(t)) {
                    return t;
                }
            }
        }
        return "";
    }

    private static volatile Handler cachedMainHandler;

    private static Handler resolveMainHandler() {
        Handler cached = cachedMainHandler;
        if (cached != null) {
            return cached;
        }
        try {
            Looper main = Looper.getMainLooper();
            if (main != null) {
                Handler h = new Handler(main);
                cachedMainHandler = h;
                return h;
            }
        } catch (RuntimeException ignored) {
            // Pure JVM unit test environment without Android Looper.
        }
        return null;
    }

    private static void postToMainOrRun(Runnable action) {
        Handler main = resolveMainHandler();
        if (main != null) {
            main.post(action);
        } else {
            action.run();
        }
    }
}
