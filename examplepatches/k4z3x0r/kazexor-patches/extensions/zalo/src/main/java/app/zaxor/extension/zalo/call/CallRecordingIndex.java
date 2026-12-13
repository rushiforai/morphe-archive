/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.call;

import android.content.Context;
import android.net.Uri;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.shared.SimpleJson;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Local per-account call recording metadata ledger and pure-JVM filename/direction/time-slot
 * classifier. Maps saved 1:1 and group call recordings directly to their Zalo conversation ID
 * ({@code convId}) while also matching legacy pre-index recordings cleanly by canonical filename.
 */
public final class CallRecordingIndex {
    private static final String TAG = "CallRecordingIndex";
    private static final String FILE_PREFIX = "zaxor_call_rec_index_";
    private static final int MAX_ENTRIES = 1000;
    private static final int MAX_STORE_BYTES = 2_500_000;
    public static final int MAX_NOTE_LENGTH = 500;

    /** Recording organization tag constants. */
    public static final String TAG_ALL = "";
    public static final String TAG_IMPORTANT = "important";
    public static final String TAG_WORK = "work";
    public static final String TAG_CLIENT = "client";
    public static final String TAG_FAMILY = "family";
    public static final String TAG_CALLBACK = "callback";
    public static final String[] ALL_TAGS = {
        TAG_IMPORTANT, TAG_WORK, TAG_CLIENT, TAG_FAMILY, TAG_CALLBACK
    };

    /** Direction filter / classification constants. */
    public static final int DIRECTION_ALL = 0;
    public static final int DIRECTION_INCOMING = 1;
    public static final int DIRECTION_OUTGOING = 2;
    public static final int DIRECTION_UNKNOWN = 3;

    /** Time-of-day slot filter / classification constants (local wall-clock hour). */
    public static final int SLOT_ALL = 0;
    public static final int SLOT_MORNING = 1;    // 05:00 - 11:59
    public static final int SLOT_NOON = 2;       // 12:00 - 13:59
    public static final int SLOT_AFTERNOON = 3;  // 14:00 - 17:59
    public static final int SLOT_EVENING = 4;    // 18:00 - 21:59
    public static final int SLOT_NIGHT = 5;      // 22:00 - 04:59

    private static final Pattern COMBINING_MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern FILENAME_META = Pattern.compile(
        "^(.+?)(_group)?_(in|out)_(\\d{8})_(\\d{6})(?:_\\d+)?\\.(m4a|ogg|mp4|wav)$",
        Pattern.CASE_INSENSITIVE);

    private static final Object LOCK = new Object();
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-callrec-index-io");
        t.setDaemon(true);
        return t;
    });
    private static String cachedAccountSuffix;
    private static List<Entry> cachedEntries;

    private CallRecordingIndex() { }

    /** Persistent ledger row for one saved call recording. */
    public static final class Entry {
        public final String convId;
        public final String peerName;
        public final String fileName;
        public final String uriString;
        public final String filePath;
        public final boolean outgoing;
        public final boolean group;
        public final boolean video;
        public final long timestampMs;
        public final long durationMs;
        public final long sizeBytes;
        public final String tag;
        public final String note;

        public Entry(
                String convId,
                String peerName,
                String fileName,
                String uriString,
                String filePath,
                boolean outgoing,
                boolean group,
                boolean video,
                long timestampMs,
                long durationMs,
                long sizeBytes
        ) {
            this(convId, peerName, fileName, uriString, filePath, outgoing, group, video,
                timestampMs, durationMs, sizeBytes, "", "");
        }

        public Entry(
                String convId,
                String peerName,
                String fileName,
                String uriString,
                String filePath,
                boolean outgoing,
                boolean group,
                boolean video,
                long timestampMs,
                long durationMs,
                long sizeBytes,
                String tag,
                String note
        ) {
            this.convId = convId == null ? "" : convId.trim();
            this.peerName = peerName == null ? "" : peerName.trim();
            this.fileName = fileName == null ? "" : fileName.trim();
            this.uriString = uriString == null ? "" : uriString.trim();
            this.filePath = filePath == null ? "" : filePath.trim();
            this.outgoing = outgoing;
            this.group = group;
            this.video = video;
            this.timestampMs = Math.max(0L, timestampMs);
            this.durationMs = Math.max(0L, durationMs);
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.tag = normalizeTag(tag);
            String cleanNote = note == null ? "" : note.trim();
            this.note = cleanNote.length() > MAX_NOTE_LENGTH ? cleanNote.substring(0, MAX_NOTE_LENGTH) : cleanNote;
        }

        public int direction() {
            return outgoing ? DIRECTION_OUTGOING : DIRECTION_INCOMING;
        }
    }

    /** Parsed metadata from a canonical Zalo X0R recording filename. */
    public static final class ParsedFilename {
        public final String peerSlug;
        public final String peerDisplay;
        public final String peerNormalized;
        public final boolean group;
        public final int direction;
        public final long timestampMs;
        public final boolean video;

        public ParsedFilename(
                String peerSlug,
                String peerDisplay,
                String peerNormalized,
                boolean group,
                int direction,
                long timestampMs,
                boolean video
        ) {
            this.peerSlug = peerSlug;
            this.peerDisplay = peerDisplay;
            this.peerNormalized = peerNormalized;
            this.group = group;
            this.direction = direction;
            this.timestampMs = timestampMs;
            this.video = video;
        }
    }

    // ==================== pure classification & matching ====================

    /** Classifies a local wall-clock hour [0..23] into a time-of-day slot. */
    public static int classifyTimeSlot(int hourOfDay) {
        int h = ((hourOfDay % 24) + 24) % 24;
        if (h >= 5 && h < 12) return SLOT_MORNING;
        if (h >= 12 && h < 14) return SLOT_NOON;
        if (h >= 14 && h < 18) return SLOT_AFTERNOON;
        if (h >= 18 && h < 22) return SLOT_EVENING;
        return SLOT_NIGHT;
    }

    /** Classifies an epoch millisecond timestamp in the given timezone. */
    public static int timeSlotOf(long epochMs, TimeZone tz) {
        if (epochMs <= 0L) return SLOT_ALL;
        Calendar cal = Calendar.getInstance(tz != null ? tz : TimeZone.getDefault());
        cal.setTimeInMillis(epochMs);
        return classifyTimeSlot(cal.get(Calendar.HOUR_OF_DAY));
    }

    /** Classifies an epoch millisecond timestamp in the device's default timezone. */
    public static int timeSlotOf(long epochMs) {
        return timeSlotOf(epochMs, TimeZone.getDefault());
    }

    /** Localized label for a time-of-day slot, optionally including its hour range. */
    public static String timeSlotLabel(int slot, boolean vi, boolean withRange) {
        switch (slot) {
            case SLOT_MORNING:
                return vi ? (withRange ? "Sáng (05–12h)" : "Sáng") : (withRange ? "Morning (05–12)" : "Morning");
            case SLOT_NOON:
                return vi ? (withRange ? "Trưa (12–14h)" : "Trưa") : (withRange ? "Noon (12–14)" : "Noon");
            case SLOT_AFTERNOON:
                return vi ? (withRange ? "Chiều (14–18h)" : "Chiều") : (withRange ? "Afternoon (14–18)" : "Afternoon");
            case SLOT_EVENING:
                return vi ? (withRange ? "Tối (18–22h)" : "Tối") : (withRange ? "Evening (18–22)" : "Evening");
            case SLOT_NIGHT:
                return vi ? (withRange ? "Đêm (22–05h)" : "Đêm") : (withRange ? "Night (22–05)" : "Night");
            default:
                return vi ? "Mọi khung giờ" : "All times";
        }
    }

    /** Localized direction badge text. */
    public static String directionLabel(int direction, boolean vi) {
        if (direction == DIRECTION_INCOMING) return vi ? "Cuộc gọi đến" : "Incoming";
        if (direction == DIRECTION_OUTGOING) return vi ? "Cuộc gọi đi" : "Outgoing";
        return vi ? "Cuộc gọi" : "Call";
    }

    /** Normalizes a recording tag key against the allowlist (unknown keys become empty). */
    public static String normalizeTag(String raw) {
        if (raw == null) return "";
        String t = raw.trim().toLowerCase(Locale.ROOT);
        for (String allowed : ALL_TAGS) {
            if (allowed.equals(t)) return allowed;
        }
        return "";
    }

    /** Localized label for a recording tag (or "All tags" when empty). */
    public static String tagLabel(String tag, boolean vi) {
        String norm = normalizeTag(tag);
        if (TAG_IMPORTANT.equals(norm)) return vi ? "★ Quan trọng" : "★ Important";
        if (TAG_WORK.equals(norm)) return vi ? "Công việc" : "Work";
        if (TAG_CLIENT.equals(norm)) return vi ? "Khách hàng" : "Client";
        if (TAG_FAMILY.equals(norm)) return vi ? "Gia đình" : "Family";
        if (TAG_CALLBACK.equals(norm)) return vi ? "Cần gọi lại" : "Callback";
        return vi ? "Mọi nhãn" : "All tags";
    }

    /** Clamps a stored playback speed percentage to the supported discrete steps (100/125/150/200). */
    public static int sanitizePlaybackSpeedPct(int pct) {
        if (pct == 125 || pct == 150 || pct == 200) return pct;
        return 100;
    }

    /** Cycles call recording audio playback speed: 100% -> 125% -> 150% -> 200% -> 100%. */
    public static int nextPlaybackSpeedPct(int currentPct) {
        int cur = sanitizePlaybackSpeedPct(currentPct);
        if (cur == 100) return 125;
        if (cur == 125) return 150;
        if (cur == 150) return 200;
        return 100;
    }

    /** Formats a playback speed percentage as a compact pill label (1x / 1.25x / 1.5x / 2x). */
    public static String formatSpeedPct(int pct) {
        int cur = sanitizePlaybackSpeedPct(pct);
        if (cur == 125) return "1.25x";
        if (cur == 150) return "1.5x";
        if (cur == 200) return "2x";
        return "1x";
    }

    /** Normalizes a peer name or filename slug for strict diacritic-insensitive matching. */
    public static String normalizePeerKey(String raw) {
        if (raw == null) return "";
        String replaced = raw.replace('_', ' ').replace('-', ' ');
        String stripped = COMBINING_MARKS.matcher(Normalizer.normalize(replaced, Normalizer.Form.NFD))
            .replaceAll("")
            .toLowerCase(Locale.ROOT)
            .replace('đ', 'd');
        StringBuilder sb = new StringBuilder(stripped.length());
        boolean lastSpace = true;
        for (int i = 0; i < stripped.length(); i++) {
            char c = stripped.charAt(i);
            if (Character.isLetterOrDigit(c)) {
                sb.append(c);
                lastSpace = false;
            } else if (!lastSpace) {
                sb.append(' ');
                lastSpace = true;
            }
        }
        return sb.toString().trim();
    }

    /** Mirrors {@link RecordingSaver#fileBase}'s name sanitization to match legacy filenames cleanly. */
    static String sanitizeNameLikeFileBase(String peerName) {
        if (peerName == null) return "";
        String name = peerName.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", " ")
            .replaceAll("\\s+", "_")
            .replaceAll("^[._]+|[._]+$", "");
        if (name.length() > 40) name = name.substring(0, 40);
        return name;
    }

    /** Parses a canonical Zalo X0R recording filename, or returns null when it does not match. */
    public static ParsedFilename parseFilename(String fileName) {
        return parseFilename(fileName, TimeZone.getDefault());
    }

    /** Pure-JVM filename parser with explicit timezone for deterministic unit tests. */
    public static ParsedFilename parseFilename(String fileName, TimeZone tz) {
        if (fileName == null || fileName.isEmpty()) return null;
        Matcher m = FILENAME_META.matcher(fileName.trim());
        if (!m.matches()) return null;
        String slug = m.group(1);
        boolean group = m.group(2) != null;
        int direction = "out".equalsIgnoreCase(m.group(3)) ? DIRECTION_OUTGOING : DIRECTION_INCOMING;
        String datePart = m.group(4);
        String timePart = m.group(5);
        String ext = m.group(6);
        long ts = 0L;
        try {
            SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US);
            fmt.setTimeZone(tz != null ? tz : TimeZone.getDefault());
            fmt.setLenient(false);
            Date parsed = fmt.parse(datePart + "_" + timePart);
            if (parsed != null) ts = parsed.getTime();
        } catch (ParseException ignored) { }
        String display = slug == null ? "" : slug.replace('_', ' ').trim();
        String norm = normalizePeerKey(slug);
        boolean video = "mp4".equalsIgnoreCase(ext);
        return new ParsedFilename(slug == null ? "" : slug, display, norm, group, direction, ts, video);
    }

    /**
     * Determines whether a recording belongs to conversation {@code (convId, convTitle)}.
     *
     * <p>When the recording carries an authoritative {@code itemConvId} (captured from Zalo's call
     * model), only an exact {@code convId} match passes so two contacts with identical names never
     * collide. For legacy pre-index recordings ({@code itemConvId} empty), strict sanitized-name
     * equality matches recordings created prior to this feature without substring false positives.
     */
    public static boolean matchesConversation(
            String convId,
            String convTitle,
            String itemConvId,
            String itemPeerName,
            String fileName
    ) {
        String targetId = convId == null ? "" : convId.trim();
        String recId = itemConvId == null ? "" : itemConvId.trim();
        if (!recId.isEmpty() && !targetId.isEmpty()) {
            return targetId.equals(recId);
        }
        String targetTitle = convTitle == null ? "" : convTitle.trim();
        if (targetTitle.isEmpty() || targetTitle.equals(targetId)) {
            return false;
        }
        String normTarget = normalizePeerKey(targetTitle);
        String normSanitizedTarget = normalizePeerKey(sanitizeNameLikeFileBase(targetTitle));
        if (normTarget.isEmpty() || "call".equals(normTarget)) {
            return false;
        }
        if (itemPeerName != null && !itemPeerName.trim().isEmpty()) {
            String normPeer = normalizePeerKey(itemPeerName);
            if (!"call".equals(normPeer)
                    && (normPeer.equals(normTarget) || normPeer.equals(normSanitizedTarget))) {
                return true;
            }
        }
        ParsedFilename parsed = parseFilename(fileName);
        if (parsed != null && !parsed.peerNormalized.isEmpty() && !"call".equals(parsed.peerNormalized)) {
            return parsed.peerNormalized.equals(normTarget)
                || parsed.peerNormalized.equals(normSanitizedTarget);
        }
        return false;
    }

    /** Pure filter predicate combining direction, time-of-day slot, and diacritic-insensitive query. */
    public static boolean matchesFilters(
            int itemDirection,
            long effectiveTimestampMs,
            String displayName,
            String peerName,
            int filterDirection,
            int filterSlot,
            String query,
            TimeZone tz
    ) {
        return matchesFilters(itemDirection, effectiveTimestampMs, displayName, peerName,
            "", "", filterDirection, filterSlot, TAG_ALL, query, tz);
    }

    /** Extended filter predicate supporting tag filtering and note/tag search. */
    public static boolean matchesFilters(
            int itemDirection,
            long effectiveTimestampMs,
            String displayName,
            String peerName,
            String itemTag,
            String itemNote,
            int filterDirection,
            int filterSlot,
            String filterTag,
            String query,
            TimeZone tz
    ) {
        if (filterDirection != DIRECTION_ALL && itemDirection != filterDirection) {
            return false;
        }
        if (filterSlot != SLOT_ALL && timeSlotOf(effectiveTimestampMs, tz) != filterSlot) {
            return false;
        }
        String normFilterTag = normalizeTag(filterTag);
        if (!normFilterTag.isEmpty() && !normFilterTag.equals(normalizeTag(itemTag))) {
            return false;
        }
        if (query != null && !query.trim().isEmpty()) {
            boolean nameMatch = RecordingLibrary.matchesQuery(displayName, query);
            boolean peerMatch = peerName != null && !peerName.isEmpty()
                && RecordingLibrary.matchesQuery(peerName, query);
            boolean noteMatch = itemNote != null && !itemNote.isEmpty()
                && RecordingLibrary.matchesQuery(itemNote, query);
            String normItemTag = normalizeTag(itemTag);
            boolean tagMatch = !normItemTag.isEmpty()
                && (RecordingLibrary.matchesQuery(tagLabel(normItemTag, true), query)
                    || RecordingLibrary.matchesQuery(tagLabel(normItemTag, false), query));
            return nameMatch || peerMatch || noteMatch || tagMatch;
        }
        return true;
    }

    // ==================== JSON serialization ====================

    public static String serializeList(List<Entry> entries) {
        List<Object> arr = new ArrayList<>();
        if (entries != null) {
            for (Entry e : entries) {
                if (e == null || e.fileName.isEmpty()) continue;
                Map<String, Object> obj = new LinkedHashMap<>();
                obj.put("convId", e.convId);
                obj.put("peerName", e.peerName);
                obj.put("fileName", e.fileName);
                obj.put("uri", e.uriString);
                obj.put("filePath", e.filePath);
                obj.put("outgoing", e.outgoing);
                obj.put("group", e.group);
                obj.put("video", e.video);
                obj.put("ts", e.timestampMs);
                obj.put("dur", e.durationMs);
                obj.put("size", e.sizeBytes);
                if (!e.tag.isEmpty()) obj.put("tag", e.tag);
                if (!e.note.isEmpty()) obj.put("note", e.note);
                arr.add(obj);
            }
        }
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("v", 1);
        root.put("items", arr);
        return SimpleJson.stringify(root);
    }

    public static List<Entry> parseList(String raw) {
        List<Entry> out = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) return out;
        try {
            Map<String, Object> root = SimpleJson.parseObject(raw);
            Object itemsObj = root.get("items");
            if (!(itemsObj instanceof List)) return out;
            List<?> list = (List<?>) itemsObj;
            for (Object itemObj : list) {
                if (out.size() >= MAX_ENTRIES) break;
                if (!(itemObj instanceof Map)) continue;
                Map<?, ?> m = (Map<?, ?>) itemObj;
                String fileName = str(m.get("fileName"), 200);
                if (fileName.isEmpty()) continue;
                out.add(new Entry(
                    str(m.get("convId"), 128),
                    str(m.get("peerName"), 160),
                    fileName,
                    str(m.get("uri"), 512),
                    str(m.get("filePath"), 512),
                    bool(m.get("outgoing")),
                    bool(m.get("group")),
                    bool(m.get("video")),
                    num(m.get("ts")),
                    num(m.get("dur")),
                    num(m.get("size")),
                    str(m.get("tag"), 32),
                    str(m.get("note"), MAX_NOTE_LENGTH)
                ));
            }
        } catch (Exception ignored) { }
        return out;
    }

    private static String str(Object o, int maxLen) {
        if (!(o instanceof String)) return "";
        String s = ((String) o).trim();
        return s.length() > maxLen ? s.substring(0, maxLen) : s;
    }

    private static boolean bool(Object o) {
        return o instanceof Boolean && (Boolean) o;
    }

    private static long num(Object o) {
        return o instanceof Number ? Math.max(0L, ((Number) o).longValue()) : 0L;
    }

    // ==================== local storage ====================

    private static String accountSuffix() {
        String acct = ZaloEnv.currentAccount(Patch.CALL_RECORDING);
        return (acct == null || acct.isEmpty()) ? "default" : acct.replaceAll("[^a-zA-Z0-9_-]", "_");
    }

    private static File storeFile(Context context, String suffix) {
        return new File(context.getFilesDir(), FILE_PREFIX + suffix + ".json");
    }

    /** Clears the in-memory ledger cache (e.g. immediately after an encrypted vault restore). */
    public static void invalidateCache() {
        synchronized (LOCK) {
            cachedAccountSuffix = null;
            cachedEntries = null;
        }
    }

    public static List<Entry> loadAll(Context context) {
        if (context == null) return new ArrayList<>();
        synchronized (LOCK) {
            String suffix = accountSuffix();
            if (suffix.equals(cachedAccountSuffix) && cachedEntries != null) {
                return new ArrayList<>(cachedEntries);
            }
            File f = storeFile(context, suffix);
            List<Entry> loaded = new ArrayList<>();
            if (f.isFile() && f.length() > 0L && f.length() <= 6L * 1024L * 1024L) {
                try (FileInputStream in = new FileInputStream(f)) {
                    byte[] buf = new byte[(int) f.length()];
                    int read = 0;
                    while (read < buf.length) {
                        int n = in.read(buf, read, buf.length - read);
                        if (n < 0) break;
                        read += n;
                    }
                    loaded = parseList(new String(buf, 0, read, StandardCharsets.UTF_8));
                } catch (Exception failure) {
                    ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "load recording index failed", failure);
                }
            }
            cachedAccountSuffix = suffix;
            cachedEntries = new ArrayList<>(loaded);
            return loaded;
        }
    }

    /** Fast cached count for a conversation (zero MediaStore/SAF disk scan on main thread). */
    public static int countForConversationCached(Context context, String convId, String convTitle) {
        if (context == null) return 0;
        List<Entry> all = loadAll(context);
        int count = 0;
        for (Entry e : all) {
            if (matchesConversation(convId, convTitle, e.convId, e.peerName, e.fileName)) {
                count++;
            }
        }
        return count;
    }

    /** Records a newly saved call recording into the local per-account ledger. */
    public static void recordSaved(
            Context context,
            String convId,
            String peerName,
            String fileName,
            Uri uri,
            File file,
            boolean outgoing,
            boolean group,
            boolean video,
            long timestampMs,
            long durationMs,
            long sizeBytes
    ) {
        if (context == null || fileName == null || fileName.trim().isEmpty()) return;
        Entry entry = new Entry(
            convId,
            peerName,
            fileName,
            uri != null ? uri.toString() : "",
            file != null ? file.getAbsolutePath() : "",
            outgoing,
            group,
            video,
            timestampMs > 0L ? timestampMs : System.currentTimeMillis(),
            durationMs,
            sizeBytes
        );
        synchronized (LOCK) {
            List<Entry> list = loadAll(context);
            list.removeIf(existing -> sameEntry(existing, entry.uriString, entry.filePath, entry.fileName));
            list.add(0, entry);
            while (list.size() > MAX_ENTRIES) {
                list.remove(list.size() - 1);
            }
            saveAllLocked(context, list);
        }
    }

    /** Updates (or creates) the tag and memo note for a recording, persisting atomically. */
    public static void updateMetadata(
            Context context,
            Uri uri,
            File file,
            String fileName,
            String convId,
            String peerName,
            boolean outgoing,
            boolean group,
            boolean video,
            long timestampMs,
            long durationMs,
            long sizeBytes,
            String tag,
            String note
    ) {
        if (context == null || fileName == null || fileName.trim().isEmpty()) return;
        String uriStr = uri != null ? uri.toString() : "";
        String path = file != null ? file.getAbsolutePath() : "";
        String name = fileName.trim();
        String normTag = normalizeTag(tag);
        String cleanNote = note == null ? "" : note.trim();
        synchronized (LOCK) {
            List<Entry> list = loadAll(context);
            Entry matched = null;
            int matchedIdx = -1;
            for (int i = 0; i < list.size(); i++) {
                if (sameEntry(list.get(i), uriStr, path, name)) {
                    matched = list.get(i);
                    matchedIdx = i;
                    break;
                }
            }
            Entry updated;
            if (matched != null) {
                updated = new Entry(
                    !matched.convId.isEmpty() ? matched.convId : convId,
                    !matched.peerName.isEmpty() ? matched.peerName : peerName,
                    matched.fileName,
                    !matched.uriString.isEmpty() ? matched.uriString : uriStr,
                    !matched.filePath.isEmpty() ? matched.filePath : path,
                    matched.outgoing,
                    matched.group,
                    matched.video,
                    matched.timestampMs > 0L ? matched.timestampMs : timestampMs,
                    matched.durationMs > 0L ? matched.durationMs : durationMs,
                    matched.sizeBytes > 0L ? matched.sizeBytes : sizeBytes,
                    normTag,
                    cleanNote
                );
                list.set(matchedIdx, updated);
            } else {
                updated = new Entry(
                    convId,
                    peerName,
                    name,
                    uriStr,
                    path,
                    outgoing,
                    group,
                    video,
                    timestampMs > 0L ? timestampMs : System.currentTimeMillis(),
                    durationMs,
                    sizeBytes,
                    normTag,
                    cleanNote
                );
                list.add(0, updated);
                while (list.size() > MAX_ENTRIES) {
                    list.remove(list.size() - 1);
                }
            }
            saveAllLocked(context, list);
        }
    }

    /** Removes a deleted recording from the local ledger so counts stay accurate. */
    public static void removeMatching(Context context, Uri uri, File file, String fileName) {
        if (context == null) return;
        String uriStr = uri != null ? uri.toString() : "";
        String path = file != null ? file.getAbsolutePath() : "";
        String name = fileName != null ? fileName.trim() : "";
        synchronized (LOCK) {
            List<Entry> list = loadAll(context);
            boolean removed = list.removeIf(e -> sameEntry(e, uriStr, path, name));
            if (removed) {
                saveAllLocked(context, list);
            }
        }
    }

    private static boolean sameEntry(Entry e, String uriStr, String path, String name) {
        if (!uriStr.isEmpty() && uriStr.equals(e.uriString)) return true;
        if (!path.isEmpty() && path.equals(e.filePath)) return true;
        return !name.isEmpty() && name.equals(e.fileName);
    }

    private static void saveAllLocked(Context context, List<Entry> list) {
        final Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        final String suffix = accountSuffix();
        List<Entry> copy = new ArrayList<>(list);
        Collections.sort(copy, (a, b) -> Long.compare(b.timestampMs, a.timestampMs));
        byte[] encoded = serializeList(copy).getBytes(StandardCharsets.UTF_8);
        while (encoded.length > MAX_STORE_BYTES && !copy.isEmpty()) {
            int drop = Math.max(1, copy.size() / 4);
            for (int i = 0; i < drop && !copy.isEmpty(); i++) {
                copy.remove(copy.size() - 1);
            }
            encoded = serializeList(copy).getBytes(StandardCharsets.UTF_8);
        }
        cachedAccountSuffix = suffix;
        cachedEntries = copy;
        final byte[] finalBytes = encoded;
        IO_EXECUTOR.execute(() -> writeBytesAtomically(storeFile(appCtx, suffix), finalBytes));
    }

    private static void writeBytesAtomically(File target, byte[] bytes) {
        File parent = target.getParentFile();
        if (parent != null && !parent.isDirectory()) {
            //noinspection ResultOfMethodCallIgnored
            parent.mkdirs();
        }
        File tmp = new File(parent, target.getName() + ".tmp");
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            out.write(bytes);
            out.getFD().sync();
        } catch (Exception failure) {
            ZaxorLog.e(Patch.CALL_RECORDING, TAG, "write recording index temp failed", failure);
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
            return;
        }
        if (!tmp.renameTo(target)) {
            try (FileOutputStream out = new FileOutputStream(target)) {
                out.write(bytes);
            } catch (Exception ignored) { }
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
        }
    }

    /** Immutable row DTO for pure-JVM Call Recording Notes & Log CSV export. */
    public static final class ExportRow {
        public final long timestampMs;
        public final String peerName;
        public final int direction;
        public final long durationMs;
        public final String tag;
        public final String note;
        public final String fileName;

        public ExportRow(long timestampMs, String peerName, int direction, long durationMs,
                String tag, String note, String fileName) {
            this.timestampMs = timestampMs;
            this.peerName = peerName == null ? "" : peerName;
            this.direction = direction;
            this.durationMs = Math.max(0L, durationMs);
            this.tag = normalizeTag(tag);
            this.note = note == null ? "" : note;
            this.fileName = fileName == null ? "" : fileName;
        }
    }

    /**
     * Generates a UTF-8 BOM RFC-4180 CSV spreadsheet of call recording timestamps, direction,
     * peer, duration, tag, and note so Vietnamese diacritics open cleanly in Excel/Sheets.
     */
    public static String exportCallLogCsv(List<ExportRow> rows, boolean vi, TimeZone tz) {
        TimeZone zone = tz != null ? tz : TimeZone.getDefault();
        SimpleDateFormat dateFmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        dateFmt.setTimeZone(zone);
        SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm:ss", Locale.US);
        timeFmt.setTimeZone(zone);

        StringBuilder sb = new StringBuilder(512);
        sb.append('\uFEFF'); // UTF-8 BOM for Excel VN compatibility
        sb.append(vi
            ? "Ngày,Giờ,Liên hệ,Chiều cuộc gọi,Thời lượng (giây),Nhãn,Ghi chú,Tệp ghi âm\r\n"
            : "Date,Time,Contact,Direction,Duration (sec),Tag,Note,Filename\r\n");
        if (rows != null) {
            for (ExportRow r : rows) {
                if (r == null) continue;
                Date d = new Date(Math.max(0L, r.timestampMs));
                String dateStr = r.timestampMs > 0L ? dateFmt.format(d) : "";
                String timeStr = r.timestampMs > 0L ? timeFmt.format(d) : "";
                long sec = (r.durationMs + 500L) / 1000L;
                String tagText = r.tag.isEmpty() ? "" : tagLabel(r.tag, vi);
                sb.append(csvEscape(dateStr)).append(',')
                    .append(csvEscape(timeStr)).append(',')
                    .append(csvEscape(r.peerName)).append(',')
                    .append(csvEscape(directionLabel(r.direction, vi))).append(',')
                    .append(sec).append(',')
                    .append(csvEscape(tagText)).append(',')
                    .append(csvEscape(r.note)).append(',')
                    .append(csvEscape(r.fileName)).append("\r\n");
            }
        }
        return sb.toString();
    }

    private static String csvEscape(String value) {
        if (value == null || value.isEmpty()) return "";
        // Neutralize spreadsheet formula injection (=, +, -, @) while keeping clean text
        String safe = value;
        char first = safe.charAt(0);
        if (first == '=' || first == '+' || first == '-' || first == '@') {
            safe = "'" + safe;
        }
        boolean needsQuote = safe.indexOf(',') >= 0 || safe.indexOf('"') >= 0
            || safe.indexOf('\n') >= 0 || safe.indexOf('\r') >= 0;
        if (!needsQuote) return safe;
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }
}
