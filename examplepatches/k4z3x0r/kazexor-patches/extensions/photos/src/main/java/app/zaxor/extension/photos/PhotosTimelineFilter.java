/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosTimelineFilter.java
// Java / Android API 26+ / Per-folder Allowlist & Blocklist filtering with Live MediaStore Bucket Auto-Discovery

package app.zaxor.extension.photos;

import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Clean-room KazeXor Timeline Folder Filter v2.
 *
 * <p>Supports BOTH {@code BLOCKLIST} ({@code NOT IN}) and {@code ALLOWLIST} ({@code IN}) SQLite
 * lexical query rewriting via {@link PhotosTimelineSqlRewriter}, backed by live Scoped-Storage
 * {@link MediaStore} device folder discovery so every real folder on the phone (Camera, Screenshots,
 * Zalo, Facebook, Download, Telegram, custom OEM/SD folders) resolves to its true {@code BUCKET_ID}.
 */
@SuppressWarnings("unused")
public final class PhotosTimelineFilter {

    public static final String MODE_BLOCKLIST = "blocklist";
    public static final String MODE_ALLOWLIST = "allowlist";

    public static final String KEY_MODE = "photos_timeline_filter_mode";
    public static final String KEY_FOLDERS = "photos_timeline_filter_folders";
    public static final String KEY_DISCOVERED_BUCKETS = "photos_timeline_discovered_buckets";

    public static final List<String> COMMON_FOLDERS = Collections.unmodifiableList(Arrays.asList(
            "Camera",
            "Screenshots",
            "Download",
            "WhatsApp Images",
            "Telegram",
            "Zalo",
            "Pictures",
            "Movies"
    ));

    public static final class DeviceFolder {
        public final String bucketId;
        public final String displayName;
        public final int itemCount;

        public DeviceFolder(String bucketId, String displayName, int itemCount) {
            this.bucketId = bucketId != null ? bucketId : "";
            this.displayName = displayName != null ? displayName : "";
            this.itemCount = Math.max(0, itemCount);
        }
    }

    private PhotosTimelineFilter() {
    }

    public static String getMode() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        String raw = sp != null ? sp.getString(KEY_MODE, MODE_BLOCKLIST) : MODE_BLOCKLIST;
        return MODE_ALLOWLIST.equalsIgnoreCase(raw) ? MODE_ALLOWLIST : MODE_BLOCKLIST;
    }

    public static void setMode(String mode) {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp != null) {
            String clean = MODE_ALLOWLIST.equalsIgnoreCase(mode) ? MODE_ALLOWLIST : MODE_BLOCKLIST;
            sp.edit().putString(KEY_MODE, clean).apply();
        }
    }

    public static Set<String> getConfiguredFolders() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        String raw = sp != null ? sp.getString(KEY_FOLDERS, "") : "";
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> out = new LinkedHashSet<>();
        for (String part : raw.split(",")) {
            String norm = normalizeToken(part);
            if (!norm.isEmpty()) {
                out.add(norm);
            }
        }
        return Collections.unmodifiableSet(out);
    }

    public static void setConfiguredFolders(Set<String> folders) {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null) return;
        if (folders == null || folders.isEmpty()) {
            sp.edit().remove(KEY_FOLDERS).apply();
            return;
        }
        List<String> cleaned = new ArrayList<>();
        for (String f : folders) {
            String norm = normalizeToken(f);
            if (!norm.isEmpty() && !cleaned.contains(norm)) {
                cleaned.add(norm);
            }
        }
        sp.edit().putString(KEY_FOLDERS, String.join(",", cleaned)).apply();
    }

    public static void addFolder(String folder) {
        String norm = normalizeToken(folder);
        if (norm.isEmpty()) return;
        Set<String> cur = new LinkedHashSet<>(getConfiguredFolders());
        cur.add(norm);
        setConfiguredFolders(cur);
    }

    public static void removeFolder(String folder) {
        String norm = normalizeToken(folder);
        if (norm.isEmpty()) return;
        Set<String> cur = new LinkedHashSet<>(getConfiguredFolders());
        cur.remove(norm);
        setConfiguredFolders(cur);
    }

    public static boolean toggleFolder(String folder) {
        String norm = normalizeToken(folder);
        if (norm.isEmpty()) return false;
        Set<String> cur = new LinkedHashSet<>(getConfiguredFolders());
        boolean added;
        if (cur.contains(norm)) {
            cur.remove(norm);
            added = false;
        } else {
            cur.add(norm);
            added = true;
        }
        setConfiguredFolders(cur);
        return added;
    }

    /**
     * Persists a live-discovered {@code lowercaseFolderName -> set of bucketIds} mapping from
     * {@link #scanDeviceMediaFolders(Context)} so real OEM/SD/messenger folder names resolve cleanly.
     */
    public static void saveDiscoveredBuckets(Map<String, Set<String>> discovered) {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null || discovered == null || discovered.isEmpty()) return;
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Set<String>> e : discovered.entrySet()) {
            String key = normalizeToken(e.getKey()).toLowerCase(Locale.ROOT).replace('|', ' ').replace('=', ' ').replace(';', ' ');
            if (key.isEmpty() || e.getValue() == null || e.getValue().isEmpty()) continue;
            List<String> safeIds = new ArrayList<>();
            for (String bid : e.getValue()) {
                if (PhotosTimelineSqlRewriter.isSafeBucketId(bid)) {
                    safeIds.add(bid);
                }
            }
            if (safeIds.isEmpty()) continue;
            if (sb.length() > 0) sb.append(';');
            sb.append(key).append('=').append(String.join("|", safeIds));
        }
        sp.edit().putString(KEY_DISCOVERED_BUCKETS, sb.toString()).apply();
    }

    public static Map<String, Set<String>> loadDiscoveredBuckets() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        String raw = sp != null ? sp.getString(KEY_DISCOVERED_BUCKETS, "") : "";
        if (raw == null || raw.isEmpty()) return Collections.emptyMap();
        Map<String, Set<String>> out = new HashMap<>();
        for (String entry : raw.split(";")) {
            int eq = entry.indexOf('=');
            if (eq <= 0 || eq >= entry.length() - 1) continue;
            String name = entry.substring(0, eq).trim().toLowerCase(Locale.ROOT);
            String idsRaw = entry.substring(eq + 1);
            Set<String> set = new LinkedHashSet<>();
            for (String id : idsRaw.split("\\|")) {
                String clean = id.trim();
                if (PhotosTimelineSqlRewriter.isSafeBucketId(clean)) {
                    set.add(clean);
                }
            }
            if (!name.isEmpty() && !set.isEmpty()) {
                out.put(name, set);
            }
        }
        return out;
    }

    /**
     * Scans real device photo &amp; video folders from Scoped Storage {@link MediaStore}
     * (read-only, zero broad permissions), caches their exact {@code BUCKET_ID}s, and returns
     * folders sorted by item count descending.
     */
    public static List<DeviceFolder> scanDeviceMediaFolders(Context ctx) {
        if (ctx == null) return Collections.emptyList();
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) return Collections.emptyList();

        Map<String, String> bucketToName = new LinkedHashMap<>();
        Map<String, Integer> bucketCounts = new HashMap<>();
        queryMediaStoreBuckets(cr, MediaStore.Images.Media.EXTERNAL_CONTENT_URI, bucketToName, bucketCounts);
        queryMediaStoreBuckets(cr, MediaStore.Video.Media.EXTERNAL_CONTENT_URI, bucketToName, bucketCounts);

        Map<String, Set<String>> nameToIds = new HashMap<>();
        List<DeviceFolder> result = new ArrayList<>(bucketToName.size());
        for (Map.Entry<String, String> e : bucketToName.entrySet()) {
            String bid = e.getKey();
            String display = e.getValue();
            int count = bucketCounts.containsKey(bid) ? bucketCounts.get(bid) : 0;
            result.add(new DeviceFolder(bid, display, count));
            String lower = display.toLowerCase(Locale.ROOT);
            Set<String> set = nameToIds.get(lower);
            if (set == null) {
                set = new LinkedHashSet<>();
                nameToIds.put(lower, set);
            }
            set.add(bid);
        }
        saveDiscoveredBuckets(nameToIds);

        Collections.sort(result, new Comparator<DeviceFolder>() {
            @Override
            public int compare(DeviceFolder a, DeviceFolder b) {
                int cmp = Integer.compare(b.itemCount, a.itemCount);
                return cmp != 0 ? cmp : a.displayName.compareToIgnoreCase(b.displayName);
            }
        });
        PhotosHooks.recordHit("timeline_mediastore_folder_scan");
        return result;
    }

    private static void queryMediaStoreBuckets(
            ContentResolver cr,
            Uri uri,
            Map<String, String> bucketToName,
            Map<String, Integer> bucketCounts
    ) {
        String[] proj = {
                MediaStore.MediaColumns.BUCKET_ID,
                MediaStore.MediaColumns.BUCKET_DISPLAY_NAME
        };
        try (Cursor c = cr.query(uri, proj, null, null, null)) {
            if (c == null) return;
            int idCol = c.getColumnIndex(MediaStore.MediaColumns.BUCKET_ID);
            int nameCol = c.getColumnIndex(MediaStore.MediaColumns.BUCKET_DISPLAY_NAME);
            if (idCol < 0 || nameCol < 0) return;
            int scanned = 0;
            while (c.moveToNext() && scanned < 60_000) {
                scanned++;
                String bid = c.getString(idCol);
                String name = c.getString(nameCol);
                if (bid == null || !PhotosTimelineSqlRewriter.isSafeBucketId(bid)) continue;
                String cleanName = (name != null && !name.trim().isEmpty()) ? name.trim() : ("Folder " + bid);
                if (!bucketToName.containsKey(bid)) {
                    bucketToName.put(bid, cleanName);
                }
                Integer prev = bucketCounts.get(bid);
                bucketCounts.put(bid, prev != null ? prev + 1 : 1);
            }
        } catch (Throwable e) {
            PhotosLogger.warn("MediaStore bucket scan skipped", e);
        }
    }

    /**
     * Returns true if the given folder path or bucket name should appear in the main Photos timeline.
     */
    public static boolean shouldShowFolder(String rawPathOrBucket) {
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.TIMELINE_FOLDER_FILTER)) {
            return true;
        }
        if (rawPathOrBucket == null || rawPathOrBucket.trim().isEmpty()) {
            return true;
        }
        Set<String> configured = getConfiguredFolders();
        if (configured.isEmpty()) {
            return true;
        }
        String mode = getMode();
        boolean matched = matchesAny(rawPathOrBucket, configured);
        if (MODE_ALLOWLIST.equals(mode)) {
            if (!matched) PhotosHooks.recordHit("timeline_folder_filtered");
            return matched;
        }
        if (matched) PhotosHooks.recordHit("timeline_folder_filtered");
        return !matched;
    }

    /**
     * Rewrites a Google Photos timeline SQL query in BOTH {@code ALLOWLIST} ({@code IN}) and
     * {@code BLOCKLIST} ({@code NOT IN}) modes, preserving all non-timeline folder/item queries
     * unmodified. Fails safely to unmodified {@code sql} on any error.
     */
    public static String rewriteTimelineSql(String sql) {
        if (sql == null || sql.isEmpty() || !PhotosSettings.isFeatureActive(PhotosPatchFeature.TIMELINE_FOLDER_FILTER)) {
            return sql;
        }
        // Fast O(1) guard so non-timeline SQLite queries skip tokenization immediately
        if (!sql.contains("in_camera_folder")
                && !sql.contains("owner_package_name")
                && !sql.contains("burst_media.bucket_id")) {
            return sql;
        }
        try {
            Set<String> configured = getConfiguredFolders();
            if (configured.isEmpty()) {
                return sql;
            }
            Set<String> resolvedBuckets = resolveConfiguredBucketIds(configured);
            if (resolvedBuckets.isEmpty()) {
                return sql;
            }
            String mode = getMode();
            String rewritten = MODE_ALLOWLIST.equals(mode)
                    ? PhotosTimelineSqlRewriter.rewriteTimelineSqlQuery(sql, resolvedBuckets)
                    : PhotosTimelineSqlRewriter.rewriteTimelineSqlBlocklist(sql, resolvedBuckets);
            if (!sql.equals(rewritten)) {
                PhotosHooks.recordHit(MODE_ALLOWLIST.equals(mode)
                        ? "timeline_sql_allowlist"
                        : "timeline_sql_blocklist");
            }
            return rewritten;
        } catch (Throwable ignored) {
            return sql;
        }
    }

    /** Maps configured numeric bucket IDs, discovered MediaStore folders, and standard paths to BUCKET_IDs. */
    static Set<String> resolveConfiguredBucketIds(Set<String> configured) {
        Map<String, Set<String>> discovered = loadDiscoveredBuckets();
        Set<String> out = new LinkedHashSet<>();
        for (String entry : configured) {
            if (entry == null) continue;
            String trimmed = entry.trim();
            if (trimmed.isEmpty()) continue;
            if (PhotosTimelineSqlRewriter.isSafeBucketId(trimmed)) {
                out.add(trimmed);
                continue;
            }
            String lower = trimmed.toLowerCase(Locale.ROOT);
            Set<String> fromScan = discovered.get(lower);
            if (fromScan != null && !fromScan.isEmpty()) {
                out.addAll(fromScan);
            }
            if ("camera".equals(lower) || "dcim/camera".equals(lower)) {
                out.add(PhotosTimelineSqlRewriter.DEFAULT_CAMERA_BUCKET_ID);
            } else if ("screenshots".equals(lower)) {
                out.add(PhotosTimelineSqlRewriter.computeMediaStoreBucketId("/storage/emulated/0/Pictures/Screenshots"));
                out.add(PhotosTimelineSqlRewriter.computeMediaStoreBucketId("/storage/emulated/0/DCIM/Screenshots"));
            } else if ("download".equals(lower) || "downloads".equals(lower)) {
                out.add(PhotosTimelineSqlRewriter.computeMediaStoreBucketId("/storage/emulated/0/Download"));
            } else if ("whatsapp images".equals(lower)) {
                out.add(PhotosTimelineSqlRewriter.computeMediaStoreBucketId("/storage/emulated/0/Android/media/com.whatsapp/WhatsApp/Media/WhatsApp Images"));
                out.add(PhotosTimelineSqlRewriter.computeMediaStoreBucketId("/storage/emulated/0/WhatsApp/Media/WhatsApp Images"));
            } else if ("telegram".equals(lower)) {
                out.add(PhotosTimelineSqlRewriter.computeMediaStoreBucketId("/storage/emulated/0/Pictures/Telegram"));
                out.add(PhotosTimelineSqlRewriter.computeMediaStoreBucketId("/storage/emulated/0/Telegram/Telegram Images"));
            } else if ("zalo".equals(lower)) {
                out.add(PhotosTimelineSqlRewriter.computeMediaStoreBucketId("/storage/emulated/0/Pictures/Zalo"));
                out.add(PhotosTimelineSqlRewriter.computeMediaStoreBucketId("/storage/emulated/0/DCIM/Zalo"));
            } else if ("pictures".equals(lower)) {
                out.add(PhotosTimelineSqlRewriter.computeMediaStoreBucketId("/storage/emulated/0/Pictures"));
            } else if ("movies".equals(lower)) {
                out.add(PhotosTimelineSqlRewriter.computeMediaStoreBucketId("/storage/emulated/0/Movies"));
            } else if (trimmed.startsWith("storage/") || trimmed.contains("/")) {
                out.add(PhotosTimelineSqlRewriter.computeMediaStoreBucketId("/" + trimmed));
            }
        }
        return out;
    }

    private static boolean matchesAny(String rawPathOrBucket, Set<String> configured) {
        String normalizedPath = rawPathOrBucket.replace('\\', '/').toLowerCase(Locale.ROOT);
        while (normalizedPath.endsWith("/") && normalizedPath.length() > 1) {
            normalizedPath = normalizedPath.substring(0, normalizedPath.length() - 1);
        }
        String leaf = normalizedPath.contains("/")
                ? normalizedPath.substring(normalizedPath.lastIndexOf('/') + 1)
                : normalizedPath;
        String parent = "";
        int lastSlash = normalizedPath.lastIndexOf('/');
        if (lastSlash > 0) {
            String withoutLeaf = normalizedPath.substring(0, lastSlash);
            int prevSlash = withoutLeaf.lastIndexOf('/');
            parent = prevSlash >= 0 ? withoutLeaf.substring(prevSlash + 1) : withoutLeaf;
        }
        for (String rule : configured) {
            String r = rule.toLowerCase(Locale.ROOT);
            if (leaf.equals(r) || parent.equals(r)
                    || normalizedPath.equals(r)
                    || normalizedPath.endsWith("/" + r)
                    || normalizedPath.contains("/" + r + "/")) {
                return true;
            }
        }
        return false;
    }

    private static String normalizeToken(String raw) {
        if (raw == null) return "";
        String s = raw.trim().replace('\\', '/');
        while (s.startsWith("/")) s = s.substring(1);
        while (s.endsWith("/")) s = s.substring(0, s.length() - 1);
        return s;
    }
}
