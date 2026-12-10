/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosTimelineFilter.java
// Java / Android API 26+ / Per-folder Allowlist & Blocklist filtering for the main Photos timeline

package app.zaxor.extension.photos;

import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@SuppressWarnings("unused")
public final class PhotosTimelineFilter {

    public static final String MODE_BLOCKLIST = "blocklist";
    public static final String MODE_ALLOWLIST = "allowlist";

    public static final String KEY_MODE = "photos_timeline_filter_mode";
    public static final String KEY_FOLDERS = "photos_timeline_filter_folders";

    public static final List<String> COMMON_FOLDERS = Collections.unmodifiableList(Arrays.asList(
            "Screenshots",
            "Download",
            "WhatsApp Images",
            "Telegram",
            "Pictures",
            "Movies"
    ));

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
     * Rewrites a Google Photos v8.3 timeline SQL query when numeric bucket IDs or standard folder names
     * are configured in allowlist mode, preserving all non-timeline folder/item queries unmodified.
     * Fails safely to unmodified {@code sql} on any error.
     */
    public static String rewriteTimelineSql(String sql) {
        if (sql == null || sql.isEmpty() || !PhotosSettings.isFeatureActive(PhotosPatchFeature.TIMELINE_FOLDER_FILTER)) {
            return sql;
        }
        // Fast O(1) guard so non-timeline SQLite queries skip regex/rewriting immediately
        if (!sql.contains("in_camera_folder")
                && !sql.contains("owner_package_name")
                && !sql.contains("burst_media.bucket_id")) {
            return sql;
        }
        try {
            Set<String> configured = getConfiguredFolders();
            if (configured.isEmpty() || !MODE_ALLOWLIST.equals(getMode())) {
                return sql;
            }
            Set<String> resolvedBuckets = resolveConfiguredBucketIds(configured);
            if (resolvedBuckets.isEmpty()) {
                return sql;
            }
            String rewritten = PhotosTimelineSqlRewriter.rewriteTimelineSqlQuery(sql, resolvedBuckets);
            if (!sql.equals(rewritten)) {
                PhotosHooks.recordHit("timeline_sql_rewritten");
            }
            return rewritten;
        } catch (Throwable ignored) {
            return sql;
        }
    }

    /** Maps configured numeric bucket IDs and common Android folder names to MediaStore BUCKET_IDs. */
    static Set<String> resolveConfiguredBucketIds(Set<String> configured) {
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
