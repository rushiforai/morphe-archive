/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosTagsAndNotesEngine.java
// Java / Android API 26+ / Clean-room Offline Photo #Tags & Notes Vault (#20) with Lossless JPEG COM Segment Writer & JSON Backup Sync

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.text.InputType;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Clean-room Offline Photo {@code #Tags} &amp; Notes Vault (#20):
 * <ul>
 *   <li>Attach custom {@code #tags} ({@code #hoadon}, {@code #baohanh}, {@code #cccd}…) and notes
 *       to any photo completely offline (persisted inside {@link PhotosSettings#KEY_PHOTO_TAGS_JSON}
 *       so tags automatically travel with Photos X0R JSON backups).</li>
 *   <li>Instant tag leaderboard &amp; search by {@code #tag} or note keyword.</li>
 *   <li>Optional lossless ITU-T T.81 JPEG {@code COM} ({@code 0xFFFE}) comment embed &amp; read
 *       so tags stay embedded inside exported JPEGs without re-encoding a single pixel.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosTagsAndNotesEngine {

    private static final int MAX_TAG_ENTRIES = 200;

    public static final class PhotoTagEntry {
        public final String mediaKey;
        public final String uriString;
        public final List<String> tags;
        public final String note;
        public final long updatedMs;

        public PhotoTagEntry(String mediaKey, String uriString, List<String> tags, String note, long updatedMs) {
            this.mediaKey = mediaKey != null ? mediaKey : "";
            this.uriString = uriString != null ? uriString : "";
            this.tags = tags != null ? Collections.unmodifiableList(new ArrayList<>(tags)) : Collections.emptyList();
            this.note = note != null ? note : "";
            this.updatedMs = updatedMs;
        }
    }

    private PhotosTagsAndNotesEngine() {
    }

    // ---- Pure Deterministic Tag Normalization, Persistence & Search ----

    public static String normalizeTag(String raw) {
        if (raw == null) return "";
        String t = raw.trim().toLowerCase(Locale.ROOT);
        while (t.startsWith("#")) t = t.substring(1).trim();
        StringBuilder clean = new StringBuilder();
        for (int i = 0; i < t.length() && clean.length() < 32; i++) {
            char c = t.charAt(i);
            if (Character.isLetterOrDigit(c) || c == '_' || c == '-') {
                clean.append(c);
            }
        }
        return clean.length() == 0 ? "" : ("#" + clean);
    }

    public static List<String> parseTagInput(String rawCsvOrSpace) {
        if (rawCsvOrSpace == null || rawCsvOrSpace.trim().isEmpty()) return Collections.emptyList();
        String[] parts = rawCsvOrSpace.split("[,;\\s]+");
        Set<String> dedup = new LinkedHashSet<>();
        for (String p : parts) {
            String n = normalizeTag(p);
            if (!n.isEmpty()) dedup.add(n);
        }
        return new ArrayList<>(dedup);
    }

    public static Map<String, PhotoTagEntry> loadAllEntries() {
        Map<String, PhotoTagEntry> map = new LinkedHashMap<>();
        String raw = PhotosSettings.getPhotoTagsJson();
        if (raw == null || raw.trim().isEmpty()) return map;
        try {
            JSONObject root = new JSONObject(raw);
            Iterator<String> it = root.keys();
            while (it.hasNext()) {
                String k = it.next();
                JSONObject o = root.optJSONObject(k);
                if (o == null) continue;
                List<String> tags = new ArrayList<>();
                JSONArray arr = o.optJSONArray("tags");
                if (arr != null) {
                    for (int i = 0; i < arr.length(); i++) {
                        String t = normalizeTag(arr.optString(i, ""));
                        if (!t.isEmpty()) tags.add(t);
                    }
                }
                map.put(k, new PhotoTagEntry(k, o.optString("uri", ""), tags, o.optString("note", ""), o.optLong("ts", 0L)));
            }
        } catch (Throwable ignored) {
        }
        return map;
    }

    public static void saveAllEntries(Map<String, PhotoTagEntry> map) {
        try {
            JSONObject root = new JSONObject();
            int count = 0;
            if (map != null) {
                for (Map.Entry<String, PhotoTagEntry> e : map.entrySet()) {
                    if (count++ >= MAX_TAG_ENTRIES) break;
                    PhotoTagEntry entry = e.getValue();
                    if (entry == null) continue;
                    JSONObject o = new JSONObject();
                    o.put("uri", entry.uriString);
                    JSONArray arr = new JSONArray();
                    for (String t : entry.tags) arr.put(t);
                    o.put("tags", arr);
                    o.put("note", entry.note);
                    o.put("ts", entry.updatedMs);
                    root.put(entry.mediaKey, o);
                }
            }
            PhotosSettings.setPhotoTagsJson(root.toString());
        } catch (Throwable e) {
            PhotosLogger.warn("Tag store save failed", e);
        }
    }

    public static PhotoTagEntry upsertEntry(String mediaKey, String uriString, List<String> tags, String note) {
        if (mediaKey == null || mediaKey.trim().isEmpty()) return null;
        String cleanKey = mediaKey.trim();
        Map<String, PhotoTagEntry> all = loadAllEntries();
        PhotoTagEntry entry = new PhotoTagEntry(cleanKey, uriString, tags, note, System.currentTimeMillis());
        all.put(cleanKey, entry);
        saveAllEntries(all);
        PhotosHooks.recordHit("photo_tag_saved");
        return entry;
    }

    public static boolean removeEntry(String mediaKey) {
        if (mediaKey == null) return false;
        Map<String, PhotoTagEntry> all = loadAllEntries();
        if (all.remove(mediaKey.trim()) != null) {
            saveAllEntries(all);
            return true;
        }
        return false;
    }

    public static List<PhotoTagEntry> searchEntries(String query) {
        Map<String, PhotoTagEntry> all = loadAllEntries();
        String q = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";
        List<PhotoTagEntry> out = new ArrayList<>();
        for (PhotoTagEntry e : all.values()) {
            if (q.isEmpty()) {
                out.add(e);
                continue;
            }
            StringBuilder hay = new StringBuilder();
            hay.append(e.mediaKey.toLowerCase(Locale.ROOT)).append(' ')
                    .append(e.note.toLowerCase(Locale.ROOT));
            for (String t : e.tags) hay.append(' ').append(t);
            if (hay.toString().contains(q)) {
                out.add(e);
            }
        }
        Collections.sort(out, new Comparator<PhotoTagEntry>() {
            @Override
            public int compare(PhotoTagEntry a, PhotoTagEntry b) {
                return Long.compare(b.updatedMs, a.updatedMs);
            }
        });
        return out;
    }

    public static Map<String, Integer> computeTagCounts() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (PhotoTagEntry e : loadAllEntries().values()) {
            for (String t : e.tags) {
                Integer c = counts.get(t);
                counts.put(t, c == null ? 1 : c + 1);
            }
        }
        return counts;
    }

    // ---- Lossless ITU-T T.81 JPEG COM (0xFFFE) Metadata Comment Writer & Reader ----

    /**
     * Losslessly embeds UTF-8 tag/note payload as a standard JPEG {@code COM} ({@code 0xFFFE})
     * marker immediately after SOI ({@code 0xFFD8}) without re-encoding pixels.
     */
    public static byte[] embedLosslessJpegComment(byte[] jpegBytes, String commentUtf8) {
        if (jpegBytes == null || jpegBytes.length < 4
                || (jpegBytes[0] & 0xFF) != 0xFF || (jpegBytes[1] & 0xFF) != 0xD8
                || commentUtf8 == null || commentUtf8.isEmpty()) {
            return null;
        }
        byte[] payload = commentUtf8.getBytes(StandardCharsets.UTF_8);
        if (payload.length > 60_000) return null;
        int segLen = payload.length + 2;
        ByteArrayOutputStream out = new ByteArrayOutputStream(jpegBytes.length + segLen + 2);
        out.write(0xFF);
        out.write(0xD8);
        out.write(0xFF);
        out.write(0xFE);
        out.write((segLen >> 8) & 0xFF);
        out.write(segLen & 0xFF);
        out.write(payload, 0, payload.length);
        out.write(jpegBytes, 2, jpegBytes.length - 2);
        return out.toByteArray();
    }

    public static String extractJpegComment(byte[] jpegBytes) {
        if (jpegBytes == null || jpegBytes.length < 6
                || (jpegBytes[0] & 0xFF) != 0xFF || (jpegBytes[1] & 0xFF) != 0xD8) {
            return null;
        }
        int pos = 2;
        while (pos + 4 <= jpegBytes.length) {
            if ((jpegBytes[pos] & 0xFF) != 0xFF) break;
            int marker = jpegBytes[pos + 1] & 0xFF;
            if (marker == 0xDA || marker == 0xD9) break; // SOS / EOI
            int segLen = ((jpegBytes[pos + 2] & 0xFF) << 8) | (jpegBytes[pos + 3] & 0xFF);
            if (segLen < 2 || pos + 2 + segLen > jpegBytes.length) break;
            if (marker == 0xFE) {
                return new String(jpegBytes, pos + 4, segLen - 2, StandardCharsets.UTF_8);
            }
            pos += 2 + segLen;
        }
        return null;
    }

    // ---- Interactive UI ----

    public static void openTagsAndNotesStudio(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Map<String, PhotoTagEntry> all = loadAllEntries();
        Map<String, Integer> counts = computeTagCounts();
        List<String> actions = new ArrayList<>();
        actions.add(PhotosI18n.t("➕ Pick Photo & Attach #Tags / Note", "➕ Chọn ảnh để gắn #Tag / Ghi chú"));
        actions.add(PhotosI18n.t("🔍 Search All Tagged Photos (" + all.size() + " saved)",
                "🔍 Tìm ảnh đã gắn thẻ (" + all.size() + " mục)"));
        final List<String> tagKeys = new ArrayList<>(counts.keySet());
        for (int i = 0; i < Math.min(tagKeys.size(), 10); i++) {
            String t = tagKeys.get(i);
            actions.add("🏷 " + t + " (" + counts.get(t) + ")");
        }
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Offline #Tags & Notes Vault", "Sổ tay #Tag & Ghi chú Ảnh"),
                PhotosI18n.t("100% local index + JSON backup + optional lossless JPEG comment",
                        "Gắn thẻ #hoadon, #baohanh, #cccd hoàn toàn ngoại tuyến"),
                actions.toArray(new String[0]), which -> {
                    if (which == 0 && activity instanceof PhotosSettingsActivity) {
                        ((PhotosSettingsActivity) activity).launchSafPickTagPhoto();
                    } else if (which == 1) {
                        PhotosAuroraModal.showInput(activity,
                                PhotosI18n.t("Search #Tags & Notes", "Tìm #Tag & Ghi chú"),
                                PhotosI18n.t("Enter #tag or note keyword (blank = list all)",
                                        "Nhập #tag hoặc từ khóa ghi chú (để trống = xem hết)"),
                                "#hoadon", "", InputType.TYPE_CLASS_TEXT, 80,
                                PhotosI18n.t("Search", "Tìm"), q -> showTagResults(activity, q));
                    } else if (which >= 2 && (which - 2) < tagKeys.size()) {
                        showTagResults(activity, tagKeys.get(which - 2));
                    }
                });
    }

    public static void openTagEditorForUri(Activity activity, Uri uri, String displayName) {
        promptTagMedia(activity, displayName, uri);
    }

    public static void promptTagMedia(Activity activity, String displayName, Uri uri) {
        if (activity == null || displayName == null) return;
        PhotoTagEntry existing = loadAllEntries().get(displayName);
        StringBuilder prefill = new StringBuilder();
        if (existing != null) {
            for (String t : existing.tags) prefill.append(t).append(' ');
            if (!existing.note.isEmpty()) prefill.append("| ").append(existing.note);
        }
        PhotosAuroraModal.showInput(activity,
                PhotosI18n.t("Tag & Note: " + displayName, "Gắn #Tag: " + displayName),
                PhotosI18n.t("Format: #tag1 #tag2 | Optional note (e.g. #receipt #warranty | Laptop)",
                        "Định dạng: #tag1 #tag2 | Ghi chú (vd: #hoadon #baohanh | Máy tính)"),
                "#hoadon #baohanh | Ghi chú…",
                prefill.toString().trim(),
                InputType.TYPE_CLASS_TEXT, 220,
                PhotosI18n.t("Save", "Lưu"), raw -> {
                    if (raw == null || raw.trim().isEmpty()) return;
                    String[] split = raw.split("\\|", 2);
                    List<String> tags = parseTagInput(split[0]);
                    String note = split.length > 1 ? split[1].trim() : "";
                    if (tags.isEmpty() && note.isEmpty()) return;
                    upsertEntry(displayName, uri != null ? uri.toString() : "", tags, note);
                    Toast.makeText(activity,
                            PhotosI18n.t("Saved " + tags.size() + " tag(s) for " + displayName,
                                    "Đã lưu " + tags.size() + " #tag cho " + displayName),
                            Toast.LENGTH_SHORT).show();
                });
    }

    private static void showTagResults(Activity activity, String query) {
        List<PhotoTagEntry> hits = searchEntries(query);
        if (hits.isEmpty()) {
            Toast.makeText(activity, PhotosI18n.t("No tagged photos match", "Không có ảnh gắn thẻ nào khớp"),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        String[] labels = new String[hits.size()];
        for (int i = 0; i < hits.size(); i++) {
            PhotoTagEntry e = hits.get(i);
            labels[i] = e.mediaKey + " · " + String.join(" ", e.tags)
                    + (e.note.isEmpty() ? "" : (" — " + e.note));
        }
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Tagged Photos (" + hits.size() + ")", "Ảnh đã gắn thẻ (" + hits.size() + ")"),
                query == null || query.isEmpty() ? PhotosI18n.t("All entries", "Tất cả mục") : query,
                labels, which -> {
                    PhotoTagEntry chosen = hits.get(which);
                    String[] ops = {
                            PhotosI18n.t("Open Photo", "Mở xem ảnh"),
                            PhotosI18n.t("Edit #Tags / Note", "Sửa #Tag / Ghi chú"),
                            PhotosI18n.t("Embed Tags Losslessly into JPEG Copy", "Nhúng #Tag vào bản sao JPEG không nén lại"),
                            PhotosI18n.t("Remove Tag Entry", "Xóa mục #Tag này")
                    };
                    PhotosAuroraModal.showActions(activity, chosen.mediaKey,
                            String.join(" ", chosen.tags) + (chosen.note.isEmpty() ? "" : ("\n" + chosen.note)),
                            ops, action -> {
                                Uri u = chosen.uriString.isEmpty() ? null : Uri.parse(chosen.uriString);
                                if (action == 0 && u != null) {
                                    try {
                                        Intent v = new Intent(Intent.ACTION_VIEW);
                                        v.setDataAndType(u, "image/*");
                                        v.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                        activity.startActivity(v);
                                    } catch (Throwable ignored) {
                                    }
                                } else if (action == 1) {
                                    promptTagMedia(activity, chosen.mediaKey, u);
                                } else if (action == 2 && u != null) {
                                    embedCommentToNewCopyAsync(activity, u, chosen);
                                } else if (action == 3) {
                                    removeEntry(chosen.mediaKey);
                                    Toast.makeText(activity, PhotosI18n.t("Removed tag entry", "Đã xóa mục #tag"),
                                            Toast.LENGTH_SHORT).show();
                                }
                            });
                });
    }

    private static void embedCommentToNewCopyAsync(Activity activity, Uri srcUri, PhotoTagEntry entry) {
        new Thread(() -> {
            try (InputStream in = activity.getContentResolver().openInputStream(srcUri)) {
                if (in == null) return;
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1 && bos.size() < PhotosExifScrubber.MAX_JPEG_BYTES) {
                    bos.write(buf, 0, n);
                }
                String payload = "PhotosX0R " + String.join(" ", entry.tags)
                        + (entry.note.isEmpty() ? "" : (" | " + entry.note));
                byte[] tagged = embedLosslessJpegComment(bos.toByteArray(), payload);
                Uri saved = tagged != null ? PhotosDocumentPdfEngine.saveDocumentToDownloads(
                        activity.getApplicationContext(), tagged, "image/jpeg",
                        "PhotosX0R_Tagged_" + System.currentTimeMillis() + ".jpg") : null;
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        saved != null
                                ? PhotosI18n.t("Saved tagged JPEG to Downloads/PhotosX0R", "Đã lưu ảnh JPEG nhúng #Tag vào Downloads/PhotosX0R")
                                : PhotosI18n.t("Only valid JPEG files support lossless COM comment", "Chỉ hỗ trợ ảnh JPEG hợp lệ"),
                        Toast.LENGTH_LONG).show());
            } catch (Throwable e) {
                PhotosLogger.warn("Lossless JPEG comment embed failed", e);
            }
        }, "PhotosX0R-TagEmbed").start();
    }
}
