/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.messenger;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * on-device store for Messenger X0R Recalled Message Vault.
 *
 * <p>Architecture:
 * <ul>
 *   <li>Bounded permanent vault ({@value #MAX_VAULT_ENTRIES} entries) persisted atomically to
 *       app-private {@code filesDir/zaxor_messenger_recalled_vault.json}.</li>
 *   <li>Rolling pre-recall snapshot cache ({@value #MAX_SNAPSHOT_ENTRIES} recent messages) +
 *       per-thread live snippet cache persisted to {@code filesDir/zaxor_messenger_snapshot_cache.json}
 *       so messages recalled while the app is closed or after a cold restart are still restored.</li>
 *   <li>Confined local media archiver ({@code filesDir/zaxor_messenger_recalled_media/}, max 10 MB/file,
 *       100 MB LRU cap, canonical containment check) preserving photos, stickers, voice notes, and
 *       video thumbnails across unsend events.</li>
 * </ul>
 * 100% Non-Root, Android API 26 compile-clean, never included in {@link MessengerSettings#exportJson()}.
 */
public final class MessengerRecalledVaultStore {
    public static final int MAX_VAULT_ENTRIES = 500;
    public static final int MAX_SNAPSHOT_ENTRIES = 400;
    public static final int MAX_SNIPPET_THREADS = 250;
    public static final long MAX_MEDIA_FILE_BYTES = 25L * 1024L * 1024L;
    public static final long MAX_MEDIA_TOTAL_BYTES = 150L * 1024L * 1024L;

    public static final String TYPE_TEXT = "text";
    public static final String TYPE_PHOTO = "photo";
    public static final String TYPE_VIDEO = "video";
    public static final String TYPE_AUDIO = "audio";
    public static final String TYPE_STICKER = "sticker";
    public static final String TYPE_FILE = "file";
    public static final String TYPE_LINK = "link";
    public static final String TYPE_EDITED = "edited";
    public static final String TYPE_OTHER = "other";

    public static final String CAT_ALL = "all";
    public static final String CAT_TEXT = "text";
    public static final String CAT_EDITED = "edited";
    public static final String CAT_PHOTO_VIDEO = "photo_video";
    public static final String CAT_PHOTO = "photo";
    public static final String CAT_VIDEO = "video";
    public static final String CAT_VIEW_ONCE = "view_once";
    public static final String CAT_VOICE = "voice";
    public static final String CAT_STICKER_FILE = "sticker_file";

    private static final String VAULT_FILE = "zaxor_messenger_recalled_vault.json";
    private static final String SNAPSHOT_FILE = "zaxor_messenger_snapshot_cache.json";
    private static final String MEDIA_DIR = "zaxor_messenger_recalled_media";
    private static final int VAULT_SCHEMA_VERSION = 1;
    private static final int MAX_TEXT_CHARS = 8_000;
    private static final long SNAPSHOT_FLUSH_DEBOUNCE_MS = 2_000L;

    private static final Object LOCK = new Object();
    private static final LinkedHashMap<String, VaultEntry> VAULT_BY_ID = new LinkedHashMap<>();
    private static final LinkedHashMap<String, String> VAULT_OFFLINE_INDEX = new LinkedHashMap<>();
    private static final LinkedHashMap<String, VaultEntry> SNAPSHOT_BY_ID = new LinkedHashMap<>();
    private static final LinkedHashMap<String, String> SNAPSHOT_OFFLINE_INDEX = new LinkedHashMap<>();
    private static final LinkedHashMap<String, String> LIVE_SNIPPETS = new LinkedHashMap<>();

    private static volatile boolean loaded = false;
    private static volatile File testBaseDirOverride = null;
    private static final AtomicBoolean SNAPSHOT_FLUSH_SCHEDULED = new AtomicBoolean(false);

    private static final ExecutorService IO_EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-msg-recalled-io");
        t.setDaemon(true);
        return t;
    });

    private MessengerRecalledVaultStore() {}

    /** Immutable recalled/captured message record. */
    public static final class VaultEntry {
        public final String messageId;
        public final String offlineId;
        public final String threadId;
        public final String senderId;
        public final String senderName;
        public final boolean isSelf;
        public final String contentType;
        public final String text;
        public final String mediaUrl;
        public final String thumbUrl;
        public final String archivedPath;
        public final long durationMs;
        public final long sentTimestampMs;
        public final long editedTimestampMs;
        public final long recalledTimestampMs;
        public final String sourceLayer;
        public final List<String> editHistory;

        public VaultEntry(
                String messageId,
                String offlineId,
                String threadId,
                String senderId,
                String senderName,
                boolean isSelf,
                String contentType,
                String text,
                String mediaUrl,
                String thumbUrl,
                String archivedPath,
                long durationMs,
                long sentTimestampMs,
                long recalledTimestampMs,
                String sourceLayer) {
            this(messageId, offlineId, threadId, senderId, senderName, isSelf,
                    contentType, text, mediaUrl, thumbUrl, archivedPath,
                    durationMs, sentTimestampMs, 0L, recalledTimestampMs, sourceLayer, null);
        }

        public VaultEntry(
                String messageId,
                String offlineId,
                String threadId,
                String senderId,
                String senderName,
                boolean isSelf,
                String contentType,
                String text,
                String mediaUrl,
                String thumbUrl,
                String archivedPath,
                long durationMs,
                long sentTimestampMs,
                long recalledTimestampMs,
                String sourceLayer,
                List<String> editHistory) {
            this(messageId, offlineId, threadId, senderId, senderName, isSelf,
                    contentType, text, mediaUrl, thumbUrl, archivedPath,
                    durationMs, sentTimestampMs, 0L, recalledTimestampMs, sourceLayer, editHistory);
        }

        public VaultEntry(
                String messageId,
                String offlineId,
                String threadId,
                String senderId,
                String senderName,
                boolean isSelf,
                String contentType,
                String text,
                String mediaUrl,
                String thumbUrl,
                String archivedPath,
                long durationMs,
                long sentTimestampMs,
                long editedTimestampMs,
                long recalledTimestampMs,
                String sourceLayer,
                List<String> editHistory) {
            this.messageId = safeTrim(messageId, 180);
            this.offlineId = safeTrim(offlineId, 180);
            this.threadId = checkedThreadKey(threadId);
            this.senderId = safeTrim(senderId, 120);
            this.senderName = sanitizeSenderName(senderName);
            this.isSelf = isSelf;
            this.contentType = normalizeType(contentType);
            this.text = truncate(text, MAX_TEXT_CHARS);
            this.mediaUrl = safeTrim(mediaUrl, 2048);
            this.thumbUrl = safeTrim(thumbUrl, 2048);
            this.archivedPath = safeTrim(archivedPath, 1024);
            this.durationMs = Math.max(0L, durationMs);
            this.sentTimestampMs = Math.max(0L, sentTimestampMs);
            this.editedTimestampMs = Math.max(0L, editedTimestampMs);
            this.recalledTimestampMs = Math.max(0L, recalledTimestampMs);
            this.sourceLayer = safeTrim(sourceLayer, 48);
            if (editHistory == null || editHistory.isEmpty()) {
                this.editHistory = java.util.Collections.emptyList();
            } else {
                List<String> clean = new ArrayList<>();
                for (String v : editHistory) {
                    if (v != null && !v.trim().isEmpty()) {
                        String tr = truncate(v.trim(), MAX_TEXT_CHARS);
                        if (clean.isEmpty() || !clean.get(clean.size() - 1).equals(tr)) {
                            clean.add(tr);
                        }
                        if (clean.size() >= 12) break;
                    }
                }
                this.editHistory = java.util.Collections.unmodifiableList(clean);
            }
        }

        public boolean isEdited() {
            return TYPE_EDITED.equals(contentType) || editHistory.size() >= 2;
        }

        public String originalTextBeforeEdit() {
            if (!editHistory.isEmpty()) return editHistory.get(0);
            return text;
        }

        public String threadFilterKey() {
            if (!threadId.isEmpty()) return "t:" + threadId;
            if (!senderName.isEmpty()) return "s:" + MessengerI18n.fold(senderName);
            return "s:__unknown";
        }

        public String threadFilterLabel() {
            if (!senderName.isEmpty()) return senderName;
            if (isSelf) return MessengerI18n.t("Bạn", "You");
            if (!threadId.isEmpty()) {
                String shortId = threadId.length() > 14 ? threadId.substring(threadId.length() - 8) : threadId;
                return MessengerI18n.t("Đoạn chat #" + shortId, "Thread #" + shortId);
            }
            return MessengerI18n.t("Khác", "Other");
        }

        public String primaryKey() {
            if (!messageId.isEmpty()) return messageId;
            if (!offlineId.isEmpty()) return "ot:" + offlineId;
            return "ts:" + threadId + ":" + sentTimestampMs + ":" + senderId;
        }

        public VaultEntry withArchivedPath(String path) {
            return new VaultEntry(
                    messageId, offlineId, threadId, senderId, senderName, isSelf,
                    contentType, text, mediaUrl, thumbUrl, path,
                    durationMs, sentTimestampMs, editedTimestampMs, recalledTimestampMs, sourceLayer, editHistory);
        }

        public VaultEntry withRecalledTimestamp(long ts, String layer) {
            return new VaultEntry(
                    messageId, offlineId, threadId, senderId, senderName, isSelf,
                    contentType, text, mediaUrl, thumbUrl, archivedPath,
                    durationMs, sentTimestampMs, editedTimestampMs, ts > 0L ? ts : System.currentTimeMillis(),
                    (layer != null && !layer.isEmpty()) ? layer : sourceLayer, editHistory);
        }

        public boolean isViewOnce() {
            return "viewonce".equalsIgnoreCase(sourceLayer)
                    || MessengerRecalledMessageKeeper.isViewOnceEntry(this);
        }

        public boolean matchesCategory(String category) {
            if (category == null || category.isEmpty() || CAT_ALL.equals(category)) return true;
            if (CAT_VIEW_ONCE.equals(category)) {
                return isViewOnce();
            }
            if (CAT_EDITED.equals(category)) {
                return isEdited();
            }
            if (CAT_TEXT.equals(category)) {
                return TYPE_TEXT.equals(contentType) || TYPE_LINK.equals(contentType)
                        || TYPE_EDITED.equals(contentType);
            }
            if (CAT_PHOTO.equals(category)) {
                return TYPE_PHOTO.equals(contentType);
            }
            if (CAT_VIDEO.equals(category)) {
                return TYPE_VIDEO.equals(contentType);
            }
            if (CAT_PHOTO_VIDEO.equals(category)) {
                return TYPE_PHOTO.equals(contentType) || TYPE_VIDEO.equals(contentType);
            }
            if (CAT_VOICE.equals(category)) {
                return TYPE_AUDIO.equals(contentType);
            }
            if (CAT_STICKER_FILE.equals(category)) {
                return TYPE_STICKER.equals(contentType) || TYPE_FILE.equals(contentType)
                        || TYPE_OTHER.equals(contentType);
            }
            return true;
        }

        public String displayPreview() {
            if (!text.isEmpty()) {
                return text;
            }
            if (TYPE_PHOTO.equals(contentType)) {
                return MessengerI18n.t("[Hình ảnh]", "[Photo]");
            }
            if (TYPE_VIDEO.equals(contentType)) {
                return MessengerI18n.t("[Video]", "[Video]");
            }
            if (TYPE_AUDIO.equals(contentType)) {
                String dur = formatDuration(durationMs);
                return dur.isEmpty()
                        ? MessengerI18n.t("[Tin nhắn thoại]", "[Voice message]")
                        : MessengerI18n.t("[Tin nhắn thoại " + dur + "]", "[Voice message " + dur + "]");
            }
            if (TYPE_STICKER.equals(contentType)) {
                return MessengerI18n.t("[Nhãn dán]", "[Sticker]");
            }
            if (TYPE_FILE.equals(contentType)) {
                return MessengerI18n.t("[Tệp đính kèm]", "[Attachment]");
            }
            if (TYPE_LINK.equals(contentType)) {
                return MessengerI18n.t("[Liên kết]", "[Link]");
            }
            return MessengerI18n.t("[Tin nhắn đa phương tiện]", "[Media message]");
        }

        public JSONObject toJson() throws Exception {
            JSONObject o = new JSONObject();
            o.put("id", messageId);
            if (!offlineId.isEmpty()) o.put("oid", offlineId);
            if (!threadId.isEmpty()) o.put("tid", threadId);
            if (!senderId.isEmpty()) o.put("sid", senderId);
            if (!senderName.isEmpty()) o.put("sname", senderName);
            if (isSelf) o.put("self", true);
            o.put("type", contentType);
            if (!text.isEmpty()) o.put("text", text);
            if (!mediaUrl.isEmpty()) o.put("murl", mediaUrl);
            if (!thumbUrl.isEmpty()) o.put("turl", thumbUrl);
            if (!archivedPath.isEmpty()) o.put("apath", archivedPath);
            if (durationMs > 0L) o.put("dur", durationMs);
            if (sentTimestampMs > 0L) o.put("sts", sentTimestampMs);
            if (editedTimestampMs > 0L) o.put("ets", editedTimestampMs);
            if (recalledTimestampMs > 0L) o.put("rts", recalledTimestampMs);
            if (!sourceLayer.isEmpty()) o.put("src", sourceLayer);
            if (!editHistory.isEmpty()) {
                JSONArray edits = new JSONArray();
                for (String ev : editHistory) edits.put(ev);
                o.put("edits", edits);
            }
            return o;
        }

        public static VaultEntry fromJson(JSONObject o) {
            if (o == null) return null;
            String id = o.optString("id", "");
            String oid = o.optString("oid", "");
            if (id.isEmpty() && oid.isEmpty()) return null;
            List<String> edits = null;
            JSONArray ea = o.optJSONArray("edits");
            if (ea != null && ea.length() > 0) {
                edits = new ArrayList<>();
                for (int i = 0; i < ea.length(); i++) {
                    String s = ea.optString(i, "");
                    if (!s.isEmpty()) edits.add(s);
                }
            }
            return new VaultEntry(
                    id,
                    oid,
                    o.optString("tid", ""),
                    o.optString("sid", ""),
                    o.optString("sname", ""),
                    o.optBoolean("self", false),
                    o.optString("type", TYPE_TEXT),
                    o.optString("text", ""),
                    o.optString("murl", ""),
                    o.optString("turl", ""),
                    o.optString("apath", ""),
                    o.optLong("dur", 0L),
                    o.optLong("sts", 0L),
                    o.optLong("ets", 0L),
                    o.optLong("rts", 0L),
                    o.optString("src", ""),
                    edits);
        }
    }

    // ── Public Store Operations ─────────────────────────────────────────────

    public static void ensureLoaded() {
        if (loaded) return;
        synchronized (LOCK) {
            if (loaded) return;
            loadVaultLocked();
            loadSnapshotCacheLocked();
            loaded = true;
        }
    }

    /** Records a live pre-recall message snapshot into the bounded rolling cache. */
    public static void recordSnapshot(VaultEntry entry) {
        if (entry == null) return;
        String key = entry.primaryKey();
        if (key.isEmpty()) return;
        ensureLoaded();
        boolean changed = false;
        synchronized (LOCK) {
            VaultEntry existing = SNAPSHOT_BY_ID.get(key);
            if (existing == null && isUsableOfflineId(entry.offlineId)) {
                String mapped = SNAPSHOT_OFFLINE_INDEX.get(entry.offlineId);
                if (mapped != null) {
                    VaultEntry cand = SNAPSHOT_BY_ID.get(mapped);
                    if (cand != null && sameMessageIdentity(cand, entry)) {
                        existing = cand;
                    }
                }
            }
            VaultEntry merged = existing != null ? mergeEntries(existing, entry, false) : entry;
            if (existing == null || hasMeaningfulChange(existing, merged)) {
                SNAPSHOT_BY_ID.remove(key);
                SNAPSHOT_BY_ID.put(key, merged);
                if (isUsableOfflineId(merged.offlineId)) {
                    SNAPSHOT_OFFLINE_INDEX.put(merged.offlineId, key);
                }
                while (SNAPSHOT_BY_ID.size() > MAX_SNAPSHOT_ENTRIES) {
                    Iterator<Map.Entry<String, VaultEntry>> it = SNAPSHOT_BY_ID.entrySet().iterator();
                    if (!it.hasNext()) break;
                    Map.Entry<String, VaultEntry> oldest = it.next();
                    it.remove();
                    if (!oldest.getValue().offlineId.isEmpty()) {
                        SNAPSHOT_OFFLINE_INDEX.remove(oldest.getValue().offlineId);
                    }
                }
                changed = true;
            }
        }
        if (changed) {
            scheduleSnapshotFlush();
        }
    }

    /** Records the latest non-tombstone inbox snippet for a thread. */
    public static void recordLiveThreadSnippet(String threadKey, String snippet) {
        String tk = checkedThreadKey(threadKey);
        String sn = safeTrim(snippet, 500);
        if (tk.isEmpty() || sn.isEmpty()) return;
        ensureLoaded();
        boolean changed = false;
        synchronized (LOCK) {
            String prev = LIVE_SNIPPETS.get(tk);
            if (!sn.equals(prev)) {
                LIVE_SNIPPETS.remove(tk);
                LIVE_SNIPPETS.put(tk, sn);
                while (LIVE_SNIPPETS.size() > MAX_SNIPPET_THREADS) {
                    Iterator<String> it = LIVE_SNIPPETS.keySet().iterator();
                    if (!it.hasNext()) break;
                    it.next();
                    it.remove();
                }
                changed = true;
            }
        }
        if (changed) {
            scheduleSnapshotFlush();
        }
    }

    public static String getLastLiveThreadSnippet(String threadKey) {
        String tk = checkedThreadKey(threadKey);
        if (tk.isEmpty()) return "";
        ensureLoaded();
        synchronized (LOCK) {
            String val = LIVE_SNIPPETS.get(tk);
            return val != null ? val : "";
        }
    }

    /** Looks up a message in permanent Vault first, then in rolling pre-recall snapshot cache. */
    public static VaultEntry findRecalledOrSnapshot(String msgId, String offlineId) {
        ensureLoaded();
        String id = safeTrim(msgId, 180);
        String oid = safeTrim(offlineId, 180);
        synchronized (LOCK) {
            VaultEntry hit = lookupMapLocked(VAULT_BY_ID, VAULT_OFFLINE_INDEX, id, oid);
            if (hit != null) return hit;
            return lookupMapLocked(SNAPSHOT_BY_ID, SNAPSHOT_OFFLINE_INDEX, id, oid);
        }
    }

    public static VaultEntry findRecalled(String msgId, String offlineId) {
        ensureLoaded();
        String id = safeTrim(msgId, 180);
        String oid = safeTrim(offlineId, 180);
        synchronized (LOCK) {
            return lookupMapLocked(VAULT_BY_ID, VAULT_OFFLINE_INDEX, id, oid);
        }
    }

    public static VaultEntry findEdited(String msgId, String offlineId) {
        VaultEntry hit = findRecalled(msgId, offlineId);
        return (hit != null && hit.isEdited()) ? hit : null;
    }

    /**
     * Records an in-place message edit version chain ({@code v1 -> v2 -> ...}) into the Vault
     * and updates the rolling snapshot cache so chained edits and subsequent recalls preserve
     * every previous version.
     */
    public static VaultEntry recordEdited(VaultEntry previous, String newText, long editTsMs) {
        if (previous == null || newText == null) return null;
        String cleanNew = truncate(newText.trim(), MAX_TEXT_CHARS);
        if (cleanNew.isEmpty()) return null;
        String key = previous.primaryKey();
        if (key.isEmpty()) return null;
        ensureLoaded();

        final VaultEntry stored;
        synchronized (LOCK) {
            VaultEntry existingVault = lookupMapLocked(VAULT_BY_ID, VAULT_OFFLINE_INDEX, previous.messageId, previous.offlineId);
            VaultEntry base = existingVault != null ? existingVault : previous;
            List<String> chain = new ArrayList<>();
            if (!base.editHistory.isEmpty()) {
                chain.addAll(base.editHistory);
            } else if (!base.text.isEmpty()) {
                chain.add(base.text);
            }
            if (!chain.isEmpty() && isEquivalentTextForEdit(chain.get(chain.size() - 1), cleanNew)) {
                return base;
            }
            chain.add(cleanNew);
            if (chain.size() < 2) return null;

            long ts = editTsMs > 0L ? editTsMs : System.currentTimeMillis();
            VaultEntry updated = new VaultEntry(
                    base.messageId, base.offlineId, base.threadId, base.senderId, base.senderName,
                    base.isSelf, TYPE_EDITED, cleanNew, base.mediaUrl, base.thumbUrl, base.archivedPath,
                    base.durationMs, base.sentTimestampMs, ts, base.recalledTimestampMs, "edit_history", chain);
            String pk = updated.primaryKey();
            VAULT_BY_ID.remove(pk);
            VAULT_BY_ID.put(pk, updated);
            if (isUsableOfflineId(updated.offlineId)) {
                VAULT_OFFLINE_INDEX.put(updated.offlineId, pk);
            }
            SNAPSHOT_BY_ID.remove(pk);
            SNAPSHOT_BY_ID.put(pk, updated);
            if (isUsableOfflineId(updated.offlineId)) {
                SNAPSHOT_OFFLINE_INDEX.put(updated.offlineId, pk);
            }
            while (VAULT_BY_ID.size() > MAX_VAULT_ENTRIES) {
                Iterator<Map.Entry<String, VaultEntry>> it = VAULT_BY_ID.entrySet().iterator();
                if (!it.hasNext()) break;
                VaultEntry oldest = it.next().getValue();
                it.remove();
                if (!oldest.offlineId.isEmpty()) {
                    VAULT_OFFLINE_INDEX.remove(oldest.offlineId);
                }
            }
            stored = updated;
        }
        persistVaultAsync();
        scheduleSnapshotFlush();
        return stored;
    }

    /** Per-thread/sender filter metadata for Vault Studio chip bar. */
    public static final class ThreadFilterItem {
        public final String key;
        public final String label;
        public final int count;

        ThreadFilterItem(String key, String label, int count) {
            this.key = key;
            this.label = label;
            this.count = count;
        }
    }

    /** Returns distinct thread/sender filter buckets ordered newest-first. */
    public static List<ThreadFilterItem> listThreadFilters() {
        ensureLoaded();
        List<VaultEntry> sorted = listEntries("", CAT_ALL, "");
        LinkedHashMap<String, String> labels = new LinkedHashMap<>();
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        for (VaultEntry e : sorted) {
            String fk = e.threadFilterKey();
            if (!labels.containsKey(fk)) {
                labels.put(fk, e.threadFilterLabel());
            } else if (!e.senderName.isEmpty() && labels.get(fk).startsWith("Thread #")) {
                labels.put(fk, e.senderName);
            }
            counts.put(fk, counts.getOrDefault(fk, 0) + 1);
        }
        List<ThreadFilterItem> out = new ArrayList<>();
        for (Map.Entry<String, String> e : labels.entrySet()) {
            out.add(new ThreadFilterItem(e.getKey(), e.getValue(), counts.getOrDefault(e.getKey(), 0)));
        }
        return out;
    }

    /** Returns the newest permanent recalled entry for a given threadKey, or null. */
    public static VaultEntry findLatestRecalledForThread(String threadKey) {
        String tk = checkedThreadKey(threadKey);
        if (tk.isEmpty()) return null;
        ensureLoaded();
        synchronized (LOCK) {
            VaultEntry best = null;
            for (VaultEntry e : VAULT_BY_ID.values()) {
                if (tk.equals(e.threadId)) {
                    if (best == null || e.recalledTimestampMs >= best.recalledTimestampMs) {
                        best = e;
                    }
                }
            }
            return best;
        }
    }

    /**
     * Promotes an unclaimed {@code inbox_snippet} Vault entry for {@code threadKey} to {@code realMessageId}
     * so recalls captured while the chat was closed render inside ThreadView (#253).
     */
    public static VaultEntry claimInboxFallbackForThread(String threadKey, String realMessageId) {
        return claimInboxFallbackForThread(threadKey, "", realMessageId);
    }

    /**
     * Promotes an unclaimed {@code inbox_snippet} or {@code notification} entry (from either Vault
     * or live Snapshots) matching {@code threadKey} or {@code senderHint} to {@code realMessageId}
     * so recalls captured while the chat was closed or backgrounded render inside ThreadView (#253, #262).
     */
    public static VaultEntry claimInboxFallbackForThread(String threadKey, String senderHint, String realMessageId) {
        return claimInboxFallbackForThread(threadKey, senderHint, null, realMessageId);
    }

    /**
     * Variant of {@link #claimInboxFallbackForThread(String, String, String)} that also enforces
     * {@code isSelf} matching when known from the ThreadView tombstone.
     */
    public static VaultEntry claimInboxFallbackForThread(
            String threadKey, String senderHint, boolean isSelf, String realMessageId) {
        return claimInboxFallbackForThread(threadKey, senderHint, Boolean.valueOf(isSelf), realMessageId);
    }

    private static VaultEntry claimInboxFallbackForThread(
            String threadKey, String senderHint, Boolean expectedSelf, String realMessageId) {
        if (realMessageId == null || realMessageId.trim().isEmpty()) return null;
        String tk = checkedThreadKey(threadKey);
        String normSender = senderHint != null ? senderHint.trim().toLowerCase(Locale.ROOT) : "";
        if (tk.isEmpty() && normSender.isEmpty()) return null;
        String cleanId = realMessageId.trim();
        ensureLoaded();
        final VaultEntry claimed;
        synchronized (LOCK) {
            VaultEntry already = VAULT_BY_ID.get(cleanId);
            if (already != null) return already;
            VaultEntry best = findBestUnclaimedFallbackLocked(VAULT_BY_ID, tk, normSender, expectedSelf);
            boolean fromSnapshot = false;
            if (best == null) {
                best = findBestUnclaimedFallbackLocked(SNAPSHOT_BY_ID, tk, normSender, expectedSelf);
                fromSnapshot = (best != null);
            }
            if (best == null) return null;
            if (fromSnapshot) {
                SNAPSHOT_BY_ID.remove(best.primaryKey());
            } else {
                VAULT_BY_ID.remove(best.primaryKey());
            }
            claimed = new VaultEntry(
                    cleanId,
                    best.offlineId,
                    !tk.isEmpty() ? tk : best.threadId,
                    best.senderId,
                    !best.senderName.isEmpty() ? best.senderName : (senderHint != null ? senderHint.trim() : ""),
                    best.isSelf,
                    best.contentType,
                    best.text,
                    best.mediaUrl,
                    best.thumbUrl,
                    best.archivedPath,
                    best.durationMs,
                    best.sentTimestampMs,
                    best.editedTimestampMs,
                    best.recalledTimestampMs > 0L ? best.recalledTimestampMs : System.currentTimeMillis(),
                    "inbox_claimed",
                    best.editHistory);
            VAULT_BY_ID.put(claimed.primaryKey(), claimed);
        }
        persistVaultAsync();
        return claimed;
    }

    private static VaultEntry findBestUnclaimedFallbackLocked(
            LinkedHashMap<String, VaultEntry> map,
            String tk,
            String normSender,
            Boolean expectedSelf
    ) {
        VaultEntry exactThreadBest = null;
        VaultEntry senderBest = null;
        for (VaultEntry e : map.values()) {
            if (e == null || e.messageId == null) continue;
            if (expectedSelf != null && e.isSelf != expectedSelf.booleanValue()) continue;
            boolean isSynthetic = e.messageId.startsWith("inbox:")
                    || e.messageId.startsWith("notif:")
                    || "inbox_snippet".equals(e.sourceLayer)
                    || "notification".equals(e.sourceLayer);
            if (!isSynthetic) continue;
            if (MessengerRecalledMessageKeeper.isGenericNotificationPlaceholder(e.text)
                    && MessengerRecalledVaultStore.TYPE_TEXT.equals(e.contentType)) {
                continue;
            }
            String eSender = e.senderName != null ? e.senderName.trim().toLowerCase(Locale.ROOT) : "";
            // Reject any candidate whose known sender name conflicts with the tombstone's sender
            if (!normSender.isEmpty() && !eSender.isEmpty()
                    && !normSender.equals(eSender)
                    && !eSender.contains(normSender)
                    && !normSender.contains(eSender)) {
                continue;
            }
            long ts = e.recalledTimestampMs > 0L ? e.recalledTimestampMs : e.sentTimestampMs;
            if (!tk.isEmpty() && tk.equals(e.threadId)) {
                if (exactThreadBest == null || ts >= (exactThreadBest.recalledTimestampMs > 0L ? exactThreadBest.recalledTimestampMs : exactThreadBest.sentTimestampMs)) {
                    exactThreadBest = e;
                }
            } else if (!normSender.isEmpty() && !eSender.isEmpty()) {
                if (normSender.equals(eSender) || eSender.contains(normSender) || normSender.contains(eSender)) {
                    if (senderBest == null || ts >= (senderBest.recalledTimestampMs > 0L ? senderBest.recalledTimestampMs : senderBest.sentTimestampMs)) {
                        senderBest = e;
                    }
                }
            }
        }
        return exactThreadBest != null ? exactThreadBest : senderBest;
    }

    /**
     * Persists a confirmed recalled message into the permanent Vault (deduped by messageId / offlineId).
     * Returns the merged entry stored in the Vault.
     */
    public static VaultEntry recordRecalled(VaultEntry entry) {
        if (entry == null) return null;
        String key = entry.primaryKey();
        if (key.isEmpty()) return null;
        ensureLoaded();
        final VaultEntry stored;
        final List<String> evictedMediaPaths = new ArrayList<>();
        synchronized (LOCK) {
            VaultEntry existing = lookupMapLocked(VAULT_BY_ID, VAULT_OFFLINE_INDEX, entry.messageId, entry.offlineId);
            String existingKey = existing != null ? existing.primaryKey() : key;
            VaultEntry snap = lookupMapLocked(SNAPSHOT_BY_ID, SNAPSHOT_OFFLINE_INDEX, entry.messageId, entry.offlineId);
            VaultEntry base = existing != null ? existing : snap;
            VaultEntry merged = base != null ? mergeEntries(base, entry, true) : entry;
            if (merged.recalledTimestampMs <= 0L) {
                merged = merged.withRecalledTimestamp(System.currentTimeMillis(), entry.sourceLayer);
            }
            String finalKey = merged.primaryKey();
            if (!existingKey.equals(finalKey)) {
                VAULT_BY_ID.remove(existingKey);
            }
            VAULT_BY_ID.remove(finalKey);
            VAULT_BY_ID.put(finalKey, merged);
            if (isUsableOfflineId(merged.offlineId)) {
                VAULT_OFFLINE_INDEX.put(merged.offlineId, finalKey);
            }
            while (VAULT_BY_ID.size() > MAX_VAULT_ENTRIES) {
                Iterator<Map.Entry<String, VaultEntry>> it = VAULT_BY_ID.entrySet().iterator();
                if (!it.hasNext()) break;
                VaultEntry oldest = it.next().getValue();
                it.remove();
                if (!oldest.offlineId.isEmpty()) {
                    VAULT_OFFLINE_INDEX.remove(oldest.offlineId);
                }
                if (!oldest.archivedPath.isEmpty()) {
                    evictedMediaPaths.add(oldest.archivedPath);
                }
            }
            stored = merged;
        }
        persistVaultAsync();
        if (!evictedMediaPaths.isEmpty()) {
            IO_EXEC.submit(() -> {
                for (String p : evictedMediaPaths) {
                    deleteConfinedMediaIfUnreferenced(p);
                }
            });
        }
        return stored;
    }

    /** Returns entries sorted newest-recalled-first, filtered by query (diacritic-insensitive) & category. */
    public static List<VaultEntry> listEntries(String query, String category) {
        return listEntries(query, category, "");
    }

    /** Returns entries sorted newest-recalled-first, filtered by query, category, and optional threadFilterKey. */
    public static List<VaultEntry> listEntries(String query, String category, String threadFilter) {
        ensureLoaded();
        String foldedQ = query == null ? "" : MessengerI18n.fold(query.trim());
        String tf = threadFilter == null ? "" : threadFilter.trim();
        List<VaultEntry> out = new ArrayList<>();
        synchronized (LOCK) {
            List<VaultEntry> all = new ArrayList<>(VAULT_BY_ID.values());
            if (CAT_VIEW_ONCE.equals(category)) {
                for (VaultEntry snap : SNAPSHOT_BY_ID.values()) {
                    if (snap != null && snap.isViewOnce() && !snap.archivedPath.isEmpty()
                            && !VAULT_BY_ID.containsKey(snap.primaryKey())) {
                        all.add(snap);
                    }
                }
            }
            for (int i = all.size() - 1; i >= 0; i--) {
                VaultEntry e = all.get(i);
                if (!e.matchesCategory(category)) continue;
                if (!tf.isEmpty() && !tf.equals(e.threadFilterKey()) && !tf.equals(e.threadId)) {
                    continue;
                }
                if (!foldedQ.isEmpty()) {
                    StringBuilder haySb = new StringBuilder();
                    haySb.append(e.senderName).append(' ').append(e.text).append(' ')
                            .append(e.contentType).append(' ').append(e.threadId);
                    for (String ev : e.editHistory) haySb.append(' ').append(ev);
                    if (!MessengerI18n.fold(haySb.toString()).contains(foldedQ)) continue;
                }
                out.add(e);
            }
        }
        out.sort((a, b) -> {
            long ta = a.recalledTimestampMs > 0L ? a.recalledTimestampMs : a.sentTimestampMs;
            long tb = b.recalledTimestampMs > 0L ? b.recalledTimestampMs : b.sentTimestampMs;
            return Long.compare(tb, ta);
        });
        return out;
    }

    public static int getCount() {
        ensureLoaded();
        synchronized (LOCK) {
            return VAULT_BY_ID.size();
        }
    }

    public static boolean deleteEntry(String messageIdOrKey) {
        String key = safeTrim(messageIdOrKey, 180);
        if (key.isEmpty()) return false;
        ensureLoaded();
        final String mediaToDelete;
        synchronized (LOCK) {
            VaultEntry removed = VAULT_BY_ID.remove(key);
            if (removed == null) {
                String mapped = VAULT_OFFLINE_INDEX.remove(key);
                if (mapped != null) removed = VAULT_BY_ID.remove(mapped);
            }
            if (removed == null) return false;
            if (!removed.offlineId.isEmpty()) {
                VAULT_OFFLINE_INDEX.remove(removed.offlineId);
            }
            mediaToDelete = removed.archivedPath;
        }
        persistVaultAsync();
        if (!mediaToDelete.isEmpty()) {
            IO_EXEC.submit(() -> deleteConfinedMediaIfUnreferenced(mediaToDelete));
        }
        return true;
    }

    public static void clearAll() {
        ensureLoaded();
        synchronized (LOCK) {
            VAULT_BY_ID.clear();
            VAULT_OFFLINE_INDEX.clear();
        }
        persistVaultAsync();
        IO_EXEC.submit(() -> {
            File dir = getMediaDir(false);
            if (dir != null && dir.isDirectory()) {
                File[] files = dir.listFiles();
                if (files != null) {
                    for (File f : files) {
                        if (f != null && f.isFile()) {
                            //noinspection ResultOfMethodCallIgnored
                            f.delete();
                        }
                    }
                }
            }
        });
    }

    public static long getMediaTotalBytes() {
        File dir = getMediaDir(false);
        if (dir == null || !dir.isDirectory()) return 0L;
        long total = 0L;
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f != null && f.isFile()) total += f.length();
            }
        }
        return total;
    }

    // ── Confined Local Media Archiver ───────────────────────────────────────

    /**
     * Archives local or CDN media associated with {@code entry} into app-private confined storage.
     * Runs asynchronously on the single-threaded IO executor; never blocks render threads.
     */
    public static void archiveMediaAsync(final VaultEntry entry, final boolean allowNetworkFetch) {
        if (entry == null) return;
        if (!entry.archivedPath.isEmpty()) {
            File existing = new File(entry.archivedPath);
            if (existing.isFile() && existing.length() > 0L) return;
        }
        final String primaryUri = !entry.mediaUrl.isEmpty() ? entry.mediaUrl : entry.thumbUrl;
        if (primaryUri.isEmpty()) return;
        final String fallbackUri = (!entry.mediaUrl.isEmpty() && !entry.thumbUrl.isEmpty()
                && !entry.mediaUrl.equals(entry.thumbUrl)) ? entry.thumbUrl : "";

        IO_EXEC.submit(() -> {
            try {
                File archived = archiveUriBlocking(entry.primaryKey(), entry.contentType, primaryUri, allowNetworkFetch);
                if (archived == null && !fallbackUri.isEmpty()) {
                    archived = archiveUriBlocking(entry.primaryKey(), entry.contentType, fallbackUri, allowNetworkFetch);
                }
                if (archived != null && archived.isFile() && archived.length() > 0L) {
                    attachArchivedPath(entry.primaryKey(), entry.offlineId, archived.getAbsolutePath());
                    enforceMediaLruQuota();
                }
            } catch (Throwable t) {
                MessengerLogger.w("Recalled media archive skipped: " + t.getMessage());
            }
        });
    }

    /** Synchronous helper exposed package-privately for JVM unit tests. */
    static File archiveUriBlocking(String key, String contentType, String uriStr, boolean allowNetwork) {
        if (uriStr == null || uriStr.trim().isEmpty()) return null;
        File mediaDir = getMediaDir(true);
        if (mediaDir == null) return null;
        String trimmed = uriStr.trim();
        byte[] data = null;
        String hintExt = guessExtensionFromPath(trimmed, contentType);

        try {
            if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
                if (!allowNetwork) return null;
                data = downloadCappedBytes(trimmed, MAX_MEDIA_FILE_BYTES);
            } else if (trimmed.startsWith("file://")) {
                String path = Uri.parse(trimmed).getPath();
                if (path != null && !path.isEmpty()) {
                    data = readFileCappedBytes(new File(path), MAX_MEDIA_FILE_BYTES);
                }
            } else if (trimmed.startsWith("/") || new File(trimmed).isAbsolute()) {
                data = readFileCappedBytes(new File(trimmed), MAX_MEDIA_FILE_BYTES);
            } else if (trimmed.startsWith("content://")) {
                Context ctx = MessengerSettings.getAppContext();
                if (ctx != null) {
                    data = readContentUriCappedBytes(ctx.getContentResolver(), Uri.parse(trimmed), MAX_MEDIA_FILE_BYTES);
                }
            }
        } catch (Throwable ignored) {
            return null;
        }

        if (data == null || data.length == 0) return null;
        String ext = sniffExtensionFromMagic(data, hintExt);
        String hashName = sha256Prefix(key + "|" + trimmed) + ext;
        File dest = new File(mediaDir, hashName);
        if (!isConfinedChild(mediaDir, dest)) return null;

        File tmp = new File(mediaDir, hashName + ".tmp");
        if (!isConfinedChild(mediaDir, tmp)) return null;
        try (FileOutputStream fos = new FileOutputStream(tmp)) {
            fos.write(data);
            fos.flush();
        } catch (Throwable t) {
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
            return null;
        }
        if (dest.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dest.delete();
        }
        if (!tmp.renameTo(dest)) {
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
            return null;
        }
        return dest;
    }

    /**
     * Archives raw image bytes (e.g., from an opened View-Once viewer) directly into app-private
     * confined vault storage and records a permanent {@link VaultEntry} in the X0R Vault.
     */
    public static VaultEntry archiveRawImageToVault(
            String key,
            String threadId,
            String senderName,
            String caption,
            byte[] imageBytes,
            String sourceLayer) {
        if (imageBytes == null || imageBytes.length == 0 || imageBytes.length > MAX_MEDIA_FILE_BYTES) {
            return null;
        }
        File mediaDir = getMediaDir(true);
        if (mediaDir == null) return null;
        long now = System.currentTimeMillis();
        String safeKey = (key != null && !key.trim().isEmpty()) ? key.trim() : ("vo_" + now);
        String ext = sniffExtensionFromMagic(imageBytes, ".jpg");
        String hashName = sha256Prefix(safeKey + "|" + imageBytes.length) + ext;
        File dest = new File(mediaDir, hashName);
        if (!isConfinedChild(mediaDir, dest)) return null;
        File tmp = new File(mediaDir, hashName + ".tmp");
        if (!isConfinedChild(mediaDir, tmp)) return null;
        try (FileOutputStream fos = new FileOutputStream(tmp)) {
            fos.write(imageBytes);
            fos.flush();
        } catch (Throwable t) {
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
            return null;
        }
        if (dest.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dest.delete();
        }
        if (!tmp.renameTo(dest)) {
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
            return null;
        }
        VaultEntry entry = new VaultEntry(
                safeKey,
                "",
                threadId != null ? threadId : "",
                "",
                senderName != null ? senderName : "",
                false,
                TYPE_PHOTO,
                caption != null ? caption : "",
                "",
                "",
                dest.getAbsolutePath(),
                0L,
                now,
                now,
                sourceLayer != null ? sourceLayer : "viewonce");
        VaultEntry saved = recordRecalled(entry);
        enforceMediaLruQuota();
        return saved;
    }

    private static void attachArchivedPath(String key, String offlineId, String absPath) {
        boolean vaultChanged = false;
        boolean snapChanged = false;
        synchronized (LOCK) {
            VaultEntry v = lookupMapLocked(VAULT_BY_ID, VAULT_OFFLINE_INDEX, key, offlineId);
            if (v != null && !absPath.equals(v.archivedPath)) {
                String pk = v.primaryKey();
                VAULT_BY_ID.put(pk, v.withArchivedPath(absPath));
                vaultChanged = true;
            }
            VaultEntry s = lookupMapLocked(SNAPSHOT_BY_ID, SNAPSHOT_OFFLINE_INDEX, key, offlineId);
            if (s != null && !absPath.equals(s.archivedPath)) {
                String pk = s.primaryKey();
                SNAPSHOT_BY_ID.put(pk, s.withArchivedPath(absPath));
                snapChanged = true;
            }
        }
        if (vaultChanged) persistVaultAsync();
        if (snapChanged) scheduleSnapshotFlush();
    }

    static boolean isConfinedChild(File parentDir, File child) {
        try {
            String pCanon = parentDir.getCanonicalPath();
            String cCanon = child.getCanonicalPath();
            if (!pCanon.endsWith(File.separator)) pCanon = pCanon + File.separator;
            return cCanon.startsWith(pCanon);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void enforceMediaLruQuota() {
        File dir = getMediaDir(false);
        if (dir == null || !dir.isDirectory()) return;
        File[] files = dir.listFiles();
        if (files == null || files.length == 0) return;
        long total = 0L;
        for (File f : files) {
            if (f != null && f.isFile()) total += f.length();
        }
        if (total <= MAX_MEDIA_TOTAL_BYTES) return;
        Arrays.sort(files, Comparator.comparingLong(File::lastModified));
        for (File f : files) {
            if (total <= MAX_MEDIA_TOTAL_BYTES) break;
            if (f != null && f.isFile()) {
                long len = f.length();
                if (f.delete()) {
                    total -= len;
                }
            }
        }
    }

    private static void deleteConfinedMediaIfUnreferenced(String absPath) {
        if (absPath == null || absPath.isEmpty()) return;
        File mediaDir = getMediaDir(false);
        if (mediaDir == null) return;
        synchronized (LOCK) {
            for (VaultEntry e : VAULT_BY_ID.values()) {
                if (absPath.equals(e.archivedPath)) return;
            }
        }
        File target = new File(absPath);
        if (target.isFile() && isConfinedChild(mediaDir, target)) {
            //noinspection ResultOfMethodCallIgnored
            target.delete();
            File sidecarThumb = new File(mediaDir, target.getName() + ".thumb.jpg");
            if (sidecarThumb.isFile() && isConfinedChild(mediaDir, sidecarThumb)) {
                //noinspection ResultOfMethodCallIgnored
                sidecarThumb.delete();
            }
        }
    }

    // ── Non-Root MediaStore Save & Vault Export ─────────────────────────────

    public static String saveArchivedMediaToDownloads(Context ctx, VaultEntry entry) {
        if (ctx == null || entry == null || entry.archivedPath.isEmpty()) return null;
        File src = new File(entry.archivedPath);
        File mediaDir = getMediaDir(false);
        if (!src.isFile() || src.length() <= 0L || mediaDir == null || !isConfinedChild(mediaDir, src)) {
            return null;
        }
        String ext = guessExtensionFromPath(src.getName(), entry.contentType);
        String mime = mimeForExtension(ext);
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        String fileName = "X0R_Recalled_" + entry.contentType + "_" + stamp + ext;
        try {
            byte[] bytes = readFileCappedBytes(src, MAX_MEDIA_FILE_BYTES);
            if (bytes == null || bytes.length == 0) return null;
            return writeBytesToDownloads(ctx, fileName, mime, bytes);
        } catch (Throwable t) {
            MessengerLogger.w("saveArchivedMediaToDownloads failed: " + t.getMessage());
            return null;
        }
    }

    public static String exportVaultToDownloads(Context ctx, boolean asJson) {
        if (ctx == null) return null;
        List<VaultEntry> entries = listEntries("", CAT_ALL);
        if (entries.isEmpty()) return null;
        try {
            String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            String content;
            String fileName;
            String mime;
            if (asJson) {
                JSONObject root = new JSONObject();
                root.put("schema", "zaxor-messenger-recalled-vault");
                root.put("version", VAULT_SCHEMA_VERSION);
                root.put("exportedAt", System.currentTimeMillis());
                JSONArray arr = new JSONArray();
                for (VaultEntry e : entries) arr.put(e.toJson());
                root.put("entries", arr);
                content = root.toString(2);
                fileName = "X0R_Messenger_Recalled_" + stamp + ".json";
                mime = "application/json";
            } else {
                SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
                StringBuilder sb = new StringBuilder();
                sb.append("=== Messenger Aurora Recalled Message Vault (")
                        .append(entries.size()).append(") ===\n\n");
                for (VaultEntry e : entries) {
                    sb.append("[").append(fmt.format(new Date(e.recalledTimestampMs > 0L ? e.recalledTimestampMs : e.sentTimestampMs)))
                            .append("] ");
                    sb.append(e.isSelf ? "You" : (e.senderName.isEmpty() ? "Unknown" : e.senderName));
                    sb.append(" (").append(e.contentType).append(")\n");
                    sb.append(e.displayPreview()).append("\n");
                    if (!e.archivedPath.isEmpty()) {
                        sb.append("Media: ").append(new File(e.archivedPath).getName()).append("\n");
                    }
                    sb.append("---\n");
                }
                content = sb.toString();
                fileName = "X0R_Messenger_Recalled_" + stamp + ".txt";
                mime = "text/plain";
            }
            return writeBytesToDownloads(ctx, fileName, mime, content.getBytes(StandardCharsets.UTF_8));
        } catch (Throwable t) {
            MessengerLogger.w("exportVaultToDownloads failed: " + t.getMessage());
            return null;
        }
    }

    @SuppressWarnings("deprecation")
    private static String writeBytesToDownloads(Context ctx, String fileName, String mime, byte[] data) throws Exception {
        if (Build.VERSION.SDK_INT >= 29) {
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
            cv.put(MediaStore.Downloads.MIME_TYPE, mime);
            cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Zaxor/MessengerRecalled");
            cv.put(MediaStore.Downloads.IS_PENDING, 1);
            ContentResolver cr = ctx.getContentResolver();
            Uri uri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) return null;
            try (OutputStream os = cr.openOutputStream(uri)) {
                if (os == null) return null;
                os.write(data);
                os.flush();
            }
            cv.clear();
            cv.put(MediaStore.Downloads.IS_PENDING, 0);
            cr.update(uri, cv, null, null);
            return "Download/Zaxor/MessengerRecalled/" + fileName;
        }
        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                "Zaxor/MessengerRecalled");
        if (!dir.exists() && !dir.mkdirs()) return null;
        File out = new File(dir, fileName);
        try (FileOutputStream fos = new FileOutputStream(out)) {
            fos.write(data);
            fos.flush();
        }
        return out.getAbsolutePath();
    }

    // ── Persistence ─────────────────────────────────────────────────────────

    private static void loadVaultLocked() {
        File f = getStoreFile(VAULT_FILE);
        if (f == null || !f.isFile()) return;
        try {
            byte[] raw = readFileCappedBytes(f, 8L * 1024L * 1024L);
            if (raw == null || raw.length == 0) return;
            JSONObject root = new JSONObject(new String(raw, StandardCharsets.UTF_8));
            JSONArray arr = root.optJSONArray("entries");
            if (arr == null) return;
            VAULT_BY_ID.clear();
            VAULT_OFFLINE_INDEX.clear();
            for (int i = 0; i < arr.length() && VAULT_BY_ID.size() < MAX_VAULT_ENTRIES; i++) {
                VaultEntry e = VaultEntry.fromJson(arr.optJSONObject(i));
                if (e != null) {
                    if (e.isEdited() && isEquivalentTextForEdit(e.originalTextBeforeEdit(), e.text)) {
                        continue;
                    }
                    String pk = e.primaryKey();
                    VAULT_BY_ID.put(pk, e);
                    if (isUsableOfflineId(e.offlineId)) {
                        VAULT_OFFLINE_INDEX.put(e.offlineId, pk);
                    }
                }
            }
        } catch (Throwable t) {
            MessengerLogger.w("Failed to load recalled vault: " + t.getMessage());
        }
    }

    private static void loadSnapshotCacheLocked() {
        File f = getStoreFile(SNAPSHOT_FILE);
        if (f == null || !f.isFile()) return;
        try {
            byte[] raw = readFileCappedBytes(f, 4L * 1024L * 1024L);
            if (raw == null || raw.length == 0) return;
            JSONObject root = new JSONObject(new String(raw, StandardCharsets.UTF_8));
            JSONArray arr = root.optJSONArray("snapshots");
            if (arr != null) {
                SNAPSHOT_BY_ID.clear();
                SNAPSHOT_OFFLINE_INDEX.clear();
                for (int i = 0; i < arr.length() && SNAPSHOT_BY_ID.size() < MAX_SNAPSHOT_ENTRIES; i++) {
                    VaultEntry e = VaultEntry.fromJson(arr.optJSONObject(i));
                    if (e != null) {
                        String pk = e.primaryKey();
                        SNAPSHOT_BY_ID.put(pk, e);
                        if (isUsableOfflineId(e.offlineId)) {
                            SNAPSHOT_OFFLINE_INDEX.put(e.offlineId, pk);
                        }
                    }
                }
            }
            JSONObject snips = root.optJSONObject("snippets");
            if (snips != null) {
                LIVE_SNIPPETS.clear();
                Iterator<String> it = snips.keys();
                while (it.hasNext() && LIVE_SNIPPETS.size() < MAX_SNIPPET_THREADS) {
                    String k = it.next();
                    String v = snips.optString(k, "");
                    if (!checkedThreadKey(k).isEmpty() && !v.isEmpty()) {
                        LIVE_SNIPPETS.put(k, v);
                    }
                }
            }
        } catch (Throwable t) {
            MessengerLogger.w("Failed to load snapshot cache: " + t.getMessage());
        }
    }

    private static void persistVaultAsync() {
        IO_EXEC.submit(MessengerRecalledVaultStore::persistVaultBlocking);
    }

    private static void persistVaultBlocking() {
        try {
            List<VaultEntry> copy;
            synchronized (LOCK) {
                copy = new ArrayList<>(VAULT_BY_ID.values());
            }
            JSONObject root = new JSONObject();
            root.put("version", VAULT_SCHEMA_VERSION);
            JSONArray arr = new JSONArray();
            for (VaultEntry e : copy) {
                arr.put(e.toJson());
            }
            root.put("entries", arr);
            writeAtomicJson(getStoreFile(VAULT_FILE), root.toString());
        } catch (Throwable t) {
            MessengerLogger.w("Failed to persist recalled vault: " + t.getMessage());
        }
    }

    private static void scheduleSnapshotFlush() {
        if (!SNAPSHOT_FLUSH_SCHEDULED.compareAndSet(false, true)) return;
        IO_EXEC.submit(() -> {
            try {
                if (testBaseDirOverride == null) {
                    Thread.sleep(SNAPSHOT_FLUSH_DEBOUNCE_MS);
                }
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            } finally {
                SNAPSHOT_FLUSH_SCHEDULED.set(false);
            }
            persistSnapshotCacheBlocking();
        });
    }

    private static void persistSnapshotCacheBlocking() {
        try {
            List<VaultEntry> snaps;
            Map<String, String> snips;
            synchronized (LOCK) {
                snaps = new ArrayList<>(SNAPSHOT_BY_ID.values());
                snips = new LinkedHashMap<>(LIVE_SNIPPETS);
            }
            JSONObject root = new JSONObject();
            root.put("version", VAULT_SCHEMA_VERSION);
            JSONArray arr = new JSONArray();
            for (VaultEntry e : snaps) {
                arr.put(e.toJson());
            }
            root.put("snapshots", arr);
            JSONObject snipObj = new JSONObject();
            for (Map.Entry<String, String> e : snips.entrySet()) {
                snipObj.put(e.getKey(), e.getValue());
            }
            root.put("snippets", snipObj);
            writeAtomicJson(getStoreFile(SNAPSHOT_FILE), root.toString());
        } catch (Throwable t) {
            MessengerLogger.w("Failed to persist snapshot cache: " + t.getMessage());
        }
    }

    private static void writeAtomicJson(File target, String json) throws Exception {
        if (target == null) return;
        File parent = target.getParentFile();
        if (parent != null && !parent.exists()) {
            //noinspection ResultOfMethodCallIgnored
            parent.mkdirs();
        }
        File tmp = new File(target.getAbsolutePath() + ".tmp");
        try (FileOutputStream fos = new FileOutputStream(tmp)) {
            fos.write(json.getBytes(StandardCharsets.UTF_8));
            fos.flush();
        }
        if (target.exists()) {
            //noinspection ResultOfMethodCallIgnored
            target.delete();
        }
        if (!tmp.renameTo(target)) {
            try (FileOutputStream fos = new FileOutputStream(target)) {
                fos.write(json.getBytes(StandardCharsets.UTF_8));
                fos.flush();
            }
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
        }
    }

    // ── Internal Helpers ────────────────────────────────────────────────────

    private static File getBaseDir() {
        File testDir = testBaseDirOverride;
        if (testDir != null) return testDir;
        Context ctx = MessengerSettings.getAppContext();
        return ctx != null ? ctx.getFilesDir() : null;
    }

    private static File getStoreFile(String name) {
        File base = getBaseDir();
        return base != null ? new File(base, name) : null;
    }

    static File getMediaDir(boolean create) {
        File base = getBaseDir();
        if (base == null) return null;
        File dir = new File(base, MEDIA_DIR);
        if (create && !dir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        return dir;
    }

    /** Rejects sentinel/placeholder offline IDs ("0", "-1", "null", short numeric) that collide across unrelated messages. */
    static boolean isUsableOfflineId(String oid) {
        if (oid == null) return false;
        String t = oid.trim();
        if (t.length() < 6) return false;
        if ("0".equals(t) || "-1".equals(t) || "null".equalsIgnoreCase(t)
                || "none".equalsIgnoreCase(t) || "undefined".equalsIgnoreCase(t)) {
            return false;
        }
        boolean allZeros = true;
        for (int i = 0; i < t.length(); i++) {
            if (t.charAt(i) != '0') {
                allZeros = false;
                break;
            }
        }
        return !allZeros;
    }

    /** Verifies two entries genuinely refer to the same message (prevents cross-message edit/recall poisoning). */
    static boolean sameMessageIdentity(VaultEntry a, VaultEntry b) {
        if (a == null || b == null) return false;
        if (!a.messageId.isEmpty() && !b.messageId.isEmpty() && !a.messageId.equals(b.messageId)) {
            return false;
        }
        if (a.isSelf != b.isSelf) return false;
        if (!a.threadId.isEmpty() && !b.threadId.isEmpty() && !a.threadId.equals(b.threadId)) {
            return false;
        }
        if (!a.senderId.isEmpty() && !b.senderId.isEmpty() && !a.senderId.equals(b.senderId)) {
            return false;
        }
        if (a.sentTimestampMs > 0L && b.sentTimestampMs > 0L
                && Math.abs(a.sentTimestampMs - b.sentTimestampMs) > 60_000L) {
            return false;
        }
        return true;
    }

    /** Normalizes whitespace/newlines/zero-width chars so formatting-only re-marshalling never triggers a false edit. */
    static String normalizeForEditCompare(String text) {
        if (text == null || text.isEmpty()) return "";
        String cleaned = text
                .replaceAll("[\\u200B-\\u200D\\uFEFF\\u2060]", "")
                .replace("\r\n", "\n")
                .replace('\r', '\n')
                .replaceAll("[ \\t]+", " ")
                .trim();
        return cleaned;
    }

    static boolean isEquivalentTextForEdit(String prevText, String newText) {
        String a = normalizeForEditCompare(prevText);
        String b = normalizeForEditCompare(newText);
        if (a.equals(b)) return true;
        // Ignore truncation-only differences when original exceeded MAX_TEXT_CHARS
        if (a.length() >= MAX_TEXT_CHARS - 8 && b.startsWith(a.substring(0, Math.min(a.length(), 120)))) {
            return true;
        }
        return false;
    }

    private static VaultEntry lookupMapLocked(
            LinkedHashMap<String, VaultEntry> map,
            LinkedHashMap<String, String> offlineIdx,
            String id,
            String oid) {
        if (!id.isEmpty()) {
            VaultEntry hit = map.get(id);
            if (hit != null) return hit;
            if (isUsableOfflineId(id)) {
                String mappedById = offlineIdx.get(id);
                if (mappedById != null) {
                    hit = map.get(mappedById);
                    if (hit != null && (hit.messageId.isEmpty() || hit.messageId.equals(id))) return hit;
                }
            }
            hit = map.get("ot:" + id);
            if (hit != null && (hit.messageId.isEmpty() || hit.messageId.equals(id))) return hit;
        }
        if (isUsableOfflineId(oid)) {
            String mapped = offlineIdx.get(oid);
            if (mapped != null) {
                VaultEntry hit = map.get(mapped);
                if (hit != null && (id.isEmpty() || hit.messageId.isEmpty() || hit.messageId.equals(id))) {
                    return hit;
                }
            }
            VaultEntry direct = map.get("ot:" + oid);
            if (direct != null && (id.isEmpty() || direct.messageId.isEmpty() || direct.messageId.equals(id))) {
                return direct;
            }
            VaultEntry byOidKey = map.get(oid);
            if (byOidKey != null && (id.isEmpty() || byOidKey.messageId.isEmpty() || byOidKey.messageId.equals(id))) {
                return byOidKey;
            }
        }
        return null;
    }

    private static VaultEntry mergeEntries(VaultEntry base, VaultEntry incoming, boolean isRecall) {
        String id = !incoming.messageId.isEmpty() ? incoming.messageId : base.messageId;
        String oid = !incoming.offlineId.isEmpty() ? incoming.offlineId : base.offlineId;
        String tid = !incoming.threadId.isEmpty() ? incoming.threadId : base.threadId;
        String sid = !incoming.senderId.isEmpty() ? incoming.senderId : base.senderId;
        String sname = sanitizeSenderName(base.senderName);
        String incName = sanitizeSenderName(incoming.senderName);
        if (sname.isEmpty() || (!incName.isEmpty() && incName.length() > sname.length())) {
            sname = incName;
        }
        boolean self = base.isSelf || incoming.isSelf;
        String type = !TYPE_OTHER.equals(base.contentType) ? base.contentType : incoming.contentType;
        if (isRecall && TYPE_EDITED.equals(type) && !TYPE_EDITED.equals(incoming.contentType)) {
            type = incoming.contentType;
        } else if (TYPE_TEXT.equals(base.contentType) && !TYPE_TEXT.equals(incoming.contentType) && !TYPE_OTHER.equals(incoming.contentType)) {
            // Prefer richer media type if base only had notification text
            type = incoming.contentType;
        }
        String text = !base.text.isEmpty() ? base.text : incoming.text;
        if (incoming.text.length() > text.length()) {
            text = incoming.text;
        }
        String murl = !base.mediaUrl.isEmpty() ? base.mediaUrl : incoming.mediaUrl;
        String turl = !base.thumbUrl.isEmpty() ? base.thumbUrl : incoming.thumbUrl;
        String apath = !base.archivedPath.isEmpty() ? base.archivedPath : incoming.archivedPath;
        long dur = base.durationMs > 0L ? base.durationMs : incoming.durationMs;
        long sts = (base.sentTimestampMs > 0L && incoming.sentTimestampMs > 0L)
                ? Math.min(base.sentTimestampMs, incoming.sentTimestampMs)
                : (base.sentTimestampMs > 0L ? base.sentTimestampMs : incoming.sentTimestampMs);
        long ets = Math.max(base.editedTimestampMs, incoming.editedTimestampMs);
        long rts = isRecall
                ? (incoming.recalledTimestampMs > 0L ? incoming.recalledTimestampMs
                : (base.recalledTimestampMs > 0L ? base.recalledTimestampMs : System.currentTimeMillis()))
                : Math.max(base.recalledTimestampMs, incoming.recalledTimestampMs);
        String src = !incoming.sourceLayer.isEmpty() ? incoming.sourceLayer : base.sourceLayer;
        List<String> edits = incoming.editHistory.size() > base.editHistory.size()
                ? incoming.editHistory
                : (!base.editHistory.isEmpty() ? base.editHistory : incoming.editHistory);
        return new VaultEntry(id, oid, tid, sid, sname, self, type, text, murl, turl, apath, dur, sts, ets, rts, src, edits);
    }

    private static boolean hasMeaningfulChange(VaultEntry a, VaultEntry b) {
        return !a.text.equals(b.text)
                || !a.mediaUrl.equals(b.mediaUrl)
                || !a.archivedPath.equals(b.archivedPath)
                || !a.senderName.equals(b.senderName)
                || !a.contentType.equals(b.contentType);
    }

    private static byte[] readFileCappedBytes(File file, long maxBytes) throws Exception {
        if (file == null || !file.isFile()) return null;
        long len = file.length();
        if (len <= 0L || len > maxBytes) return null;
        try (FileInputStream fis = new FileInputStream(file)) {
            return readStreamCapped(fis, maxBytes);
        }
    }

    private static byte[] readContentUriCappedBytes(ContentResolver cr, Uri uri, long maxBytes) throws Exception {
        try (InputStream is = cr.openInputStream(uri)) {
            if (is == null) return null;
            return readStreamCapped(is, maxBytes);
        }
    }

    private static byte[] downloadCappedBytes(String urlStr, long maxBytes) throws Exception {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            String proto = url.getProtocol();
            if (!"https".equalsIgnoreCase(proto) && !"http".equalsIgnoreCase(proto)) return null;
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(8_000);
            conn.setReadTimeout(10_000);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent",
                    "Mozilla/5.0 (Linux; Android 15; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36");
            conn.setRequestProperty("Accept", "*/*");
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) return null;
            long contentLen = conn.getContentLengthLong();
            if (contentLen > maxBytes) return null;
            try (InputStream is = conn.getInputStream()) {
                return readStreamCapped(is, maxBytes);
            }
        } finally {
            if (conn != null) {
                try { conn.disconnect(); } catch (Throwable ignored) {}
            }
        }
    }

    private static byte[] readStreamCapped(InputStream is, long maxBytes) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[16_384];
        long total = 0L;
        int n;
        while ((n = is.read(buf)) != -1) {
            total += n;
            if (total > maxBytes) return null;
            bos.write(buf, 0, n);
        }
        return bos.toByteArray();
    }

    private static String sniffExtensionFromMagic(byte[] b, String fallback) {
        if (b.length >= 12) {
            if ((b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) return ".jpg";
            if ((b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') return ".png";
            if (b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                    && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') return ".webp";
            if (b[0] == 'G' && b[1] == 'I' && b[2] == 'F' && b[3] == '8') return ".gif";
            if (b[0] == 'O' && b[1] == 'g' && b[2] == 'g' && b[3] == 'S') return ".ogg";
            if (b[4] == 'f' && b[5] == 't' && b[6] == 'y' && b[7] == 'p') {
                String brand = new String(b, 8, 4, StandardCharsets.US_ASCII);
                if (brand.startsWith("M4A")) return ".m4a";
                return ".mp4";
            }
            if ((b[0] == 'I' && b[1] == 'D' && b[2] == '3')
                    || ((b[0] & 0xFF) == 0xFF && (b[1] & 0xE0) == 0xE0)) return ".mp3";
        }
        return (fallback != null && fallback.startsWith(".")) ? fallback : ".bin";
    }

    private static String guessExtensionFromPath(String pathOrUrl, String contentType) {
        if (pathOrUrl != null) {
            String clean = pathOrUrl;
            int q = clean.indexOf('?');
            if (q >= 0) clean = clean.substring(0, q);
            String lower = clean.toLowerCase(Locale.ROOT);
            for (String ext : new String[]{".jpg", ".jpeg", ".png", ".webp", ".gif", ".mp4", ".m4a", ".aac", ".ogg", ".opus", ".mp3", ".pdf"}) {
                if (lower.endsWith(ext)) return ".jpeg".equals(ext) ? ".jpg" : ext;
            }
        }
        if (TYPE_PHOTO.equals(contentType)) return ".jpg";
        if (TYPE_STICKER.equals(contentType)) return ".webp";
        if (TYPE_AUDIO.equals(contentType)) return ".m4a";
        if (TYPE_VIDEO.equals(contentType)) return ".mp4";
        return ".bin";
    }

    private static String mimeForExtension(String ext) {
        if (".jpg".equals(ext)) return "image/jpeg";
        if (".png".equals(ext)) return "image/png";
        if (".webp".equals(ext)) return "image/webp";
        if (".gif".equals(ext)) return "image/gif";
        if (".mp4".equals(ext)) return "video/mp4";
        if (".m4a".equals(ext) || ".aac".equals(ext)) return "audio/mp4";
        if (".ogg".equals(ext) || ".opus".equals(ext)) return "audio/ogg";
        if (".mp3".equals(ext)) return "audio/mpeg";
        if (".pdf".equals(ext)) return "application/pdf";
        return "application/octet-stream";
    }

    public static String formatDuration(long ms) {
        if (ms <= 0L) return "";
        long sec = Math.max(1L, (ms + 500L) / 1000L);
        long min = sec / 60L;
        long rem = sec % 60L;
        return String.format(Locale.US, "%d:%02d", min, rem);
    }

    private static String sha256Prefix(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(24);
            for (int i = 0; i < 12 && i < dig.length; i++) {
                sb.append(String.format(Locale.US, "%02x", dig[i] & 0xFF));
            }
            return sb.toString();
        } catch (Throwable ignored) {
            return Integer.toHexString(input.hashCode());
        }
    }

    private static String normalizeType(String raw) {
        if (raw == null) return TYPE_OTHER;
        String t = raw.trim().toLowerCase(Locale.ROOT);
        if (TYPE_TEXT.equals(t) || TYPE_PHOTO.equals(t) || TYPE_VIDEO.equals(t)
                || TYPE_AUDIO.equals(t) || TYPE_STICKER.equals(t)
                || TYPE_FILE.equals(t) || TYPE_LINK.equals(t) || TYPE_EDITED.equals(t)) {
            return t;
        }
        return TYPE_OTHER;
    }

    // A clipped identifier is ambiguous. Reject legacy clipped keys as well.
    static String checkedThreadKey(String key) {
        if (key == null || key.length() >= 180 || !key.equals(key.trim())
                || "null".equalsIgnoreCase(key) || key.isEmpty()) return "";
        return key;
    }

    private static String safeTrim(String s, int maxLen) {
        if (s == null) return "";
        String t = s.trim();
        return t.length() > maxLen ? t.substring(0, maxLen) : t;
    }

    static String sanitizeSenderName(String raw) {
        String t = safeTrim(raw, 80);
        if (t.isEmpty()) return "";
        String low = t.toLowerCase(Locale.ROOT);
        if (low.startsWith("http://") || low.startsWith("https://") || low.contains("://")
                || low.contains("fbcdn.net") || low.contains("scontent.")) {
            return "";
        }
        return t;
    }

    private static String truncate(String s, int maxLen) {
        if (s == null) return "";
        return s.length() > maxLen ? s.substring(0, maxLen) : s;
    }

    // ── Test Support ────────────────────────────────────────────────────────

    static void setTestBaseDir(File dir) {
        flushIoForTest();
        synchronized (LOCK) {
            testBaseDirOverride = dir;
            VAULT_BY_ID.clear();
            VAULT_OFFLINE_INDEX.clear();
            SNAPSHOT_BY_ID.clear();
            SNAPSHOT_OFFLINE_INDEX.clear();
            LIVE_SNIPPETS.clear();
            loaded = false;
        }
    }

    static void flushIoForTest() {
        try {
            Future<?> f = IO_EXEC.submit(() -> {});
            f.get();
        } catch (Throwable ignored) {}
    }

    /** Non-sensitive diagnostic summary for Support Center bug reports (Report 06). */
    public static String formatDiagnosticSummary() {
        synchronized (LOCK) {
            return "snaps:" + SNAPSHOT_BY_ID.size() + "/vault:" + VAULT_BY_ID.size();
        }
    }

    static void resetForTest() {
        flushIoForTest();
        synchronized (LOCK) {
            VAULT_BY_ID.clear();
            VAULT_OFFLINE_INDEX.clear();
            SNAPSHOT_BY_ID.clear();
            SNAPSHOT_OFFLINE_INDEX.clear();
            LIVE_SNIPPETS.clear();
            loaded = false;
        }
    }
}
