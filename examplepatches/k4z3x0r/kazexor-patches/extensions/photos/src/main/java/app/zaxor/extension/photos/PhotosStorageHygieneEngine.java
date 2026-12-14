/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosStorageHygieneEngine.java
// Java / Android API 26+ / Scoped-Storage 3-Zone SHA-256 Duplicate, Heavy-Video & Aging-Screenshot Cleaner with API 30+ System Trash

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.widget.Toast;

import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Clean-room KazeXor Scoped-Storage Media Hygiene Engine for Google Photos X0R.
 *
 * <ul>
 *   <li><b>Exact Duplicate Photos:</b> Full gallery scan (up to 50,000 photos) using O(N) byte-size
 *       bucketing + 3-Zone Streaming SHA-256 (Head 4 KB + Mid 4 KB + Tail 4 KB + 8-byte exact size)
 *       so burst shots sharing EXIF headers never false-match.</li>
 *   <li><b>Heavy Videos:</b> Discovers oversized local videos (>= 50/100/250/500 MB) sorted largest-first.</li>
 *   <li><b>Aging Screenshots:</b> Identifies old screenshots (> 7/30/90 days) for quick declutter.</li>
 *   <li><b>Reversible System Trash:</b> Uses Android 11+ (API 30+) {@code MediaStore.createTrashRequest}
 *       with explicit system confirmation (zero broad storage permissions, 30-day Android Trash safety).</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosStorageHygieneEngine {

    public static final int REQ_MEDIA_TRASH = 7411;
    public static final int MAX_GALLERY_SCAN_ITEMS = 50_000;
    public static final int ZONE_SAMPLE_BYTES = 4096;
    private static final int FULL_STREAM_THRESHOLD = ZONE_SAMPLE_BYTES * 3 + 1024;
    private static final int MAX_TRASH_BATCH = 80;

    private static final AtomicBoolean SCAN_IN_FLIGHT = new AtomicBoolean(false);

    private PhotosStorageHygieneEngine() {
    }

    public static final class MediaCandidate {
        public final long id;
        public final Uri uri;
        public final String displayName;
        public final String folderName;
        public final long sizeBytes;
        public final long dateModifiedSec;
        public final long durationMs;
        public final String fingerprint;

        public MediaCandidate(
                long id,
                Uri uri,
                String displayName,
                String folderName,
                long sizeBytes,
                long dateModifiedSec,
                long durationMs,
                String fingerprint
        ) {
            this.id = id;
            this.uri = uri;
            this.displayName = displayName != null ? displayName : "";
            this.folderName = folderName != null ? folderName : "";
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.dateModifiedSec = dateModifiedSec;
            this.durationMs = Math.max(0L, durationMs);
            this.fingerprint = fingerprint != null ? fingerprint : "";
        }
    }

    public static final class DuplicateCluster {
        public final long sizeBytes;
        public final String fingerprint;
        public final MediaCandidate keeper;
        public final List<MediaCandidate> copies;

        public DuplicateCluster(long sizeBytes, String fingerprint, MediaCandidate keeper, List<MediaCandidate> copies) {
            this.sizeBytes = sizeBytes;
            this.fingerprint = fingerprint;
            this.keeper = keeper;
            this.copies = Collections.unmodifiableList(new ArrayList<>(copies));
        }

        public long reclaimableBytes() {
            return sizeBytes * (long) copies.size();
        }
    }

    public static final class HygieneAuditResult {
        public final String mode;
        public final int totalScanned;
        public final List<DuplicateCluster> duplicateClusters;
        public final List<MediaCandidate> actionableItems;
        public final long reclaimableBytes;

        public HygieneAuditResult(
                String mode,
                int totalScanned,
                List<DuplicateCluster> duplicateClusters,
                List<MediaCandidate> actionableItems,
                long reclaimableBytes
        ) {
            this.mode = mode;
            this.totalScanned = totalScanned;
            this.duplicateClusters = Collections.unmodifiableList(new ArrayList<>(duplicateClusters));
            this.actionableItems = Collections.unmodifiableList(new ArrayList<>(actionableItems));
            this.reclaimableBytes = Math.max(0L, reclaimableBytes);
        }
    }

    /**
     * Pure deterministic 3-zone SHA-256 fingerprint over raw bytes (Head 4 KB + Mid 4 KB + Tail 4 KB
     * + 8-byte exact byte length). For payloads <= 13 KB hashes the entire array.
     */
    public static String computeThreeZoneSha256(byte[] data) {
        if (data == null || data.length == 0) return "";
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            long size = data.length;
            if (data.length <= FULL_STREAM_THRESHOLD) {
                md.update(data, 0, data.length);
            } else {
                md.update(data, 0, ZONE_SAMPLE_BYTES);
                int midOffset = Math.max(ZONE_SAMPLE_BYTES, (data.length - ZONE_SAMPLE_BYTES) / 2);
                md.update(data, midOffset, ZONE_SAMPLE_BYTES);
                int tailOffset = data.length - ZONE_SAMPLE_BYTES;
                md.update(data, tailOffset, ZONE_SAMPLE_BYTES);
            }
            updateLongBE(md, size);
            return toHex(md.digest());
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String computeThreeZoneStreamHash(ContentResolver cr, Uri uri, long expectedSize) {
        if (cr == null || uri == null || expectedSize <= 0L) return "";
        // Fast seekable FileChannel path (Head + Mid + Tail 4 KB) avoids reading multi-MB files
        if (expectedSize > FULL_STREAM_THRESHOLD) {
            try (AssetFileDescriptor afd = cr.openAssetFileDescriptor(uri, "r")) {
                if (afd != null && afd.getDeclaredLength() >= expectedSize && afd.getStartOffset() == 0L) {
                    try (FileInputStream fis = afd.createInputStream()) {
                        FileChannel ch = fis.getChannel();
                        long actualSize = ch.size();
                        if (actualSize >= FULL_STREAM_THRESHOLD) {
                            MessageDigest md = MessageDigest.getInstance("SHA-256");
                            ByteBuffer buf = ByteBuffer.allocate(ZONE_SAMPLE_BYTES);
                            readZone(ch, 0L, buf, md);
                            long midPos = Math.max(ZONE_SAMPLE_BYTES, (actualSize - ZONE_SAMPLE_BYTES) / 2L);
                            readZone(ch, midPos, buf, md);
                            readZone(ch, actualSize - ZONE_SAMPLE_BYTES, buf, md);
                            updateLongBE(md, actualSize);
                            return toHex(md.digest());
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        // Fallback: streaming Head + Tail rolling buffer + total byte count
        try (InputStream in = cr.openInputStream(uri)) {
            if (in == null) return "";
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[8192];
            long total = 0L;
            byte[] tailRing = new byte[ZONE_SAMPLE_BYTES];
            int tailLen = 0;
            int n;
            while ((n = in.read(buf)) != -1) {
                if (n == 0) continue;
                if (total < ZONE_SAMPLE_BYTES) {
                    int headTake = (int) Math.min(n, ZONE_SAMPLE_BYTES - total);
                    md.update(buf, 0, headTake);
                }
                if (n >= ZONE_SAMPLE_BYTES) {
                    System.arraycopy(buf, n - ZONE_SAMPLE_BYTES, tailRing, 0, ZONE_SAMPLE_BYTES);
                    tailLen = ZONE_SAMPLE_BYTES;
                } else {
                    int keep = Math.min(tailLen, ZONE_SAMPLE_BYTES - n);
                    if (keep > 0) {
                        System.arraycopy(tailRing, tailLen - keep, tailRing, 0, keep);
                    }
                    System.arraycopy(buf, 0, tailRing, keep, n);
                    tailLen = keep + n;
                }
                total += n;
            }
            if (tailLen > 0) {
                md.update(tailRing, 0, tailLen);
            }
            updateLongBE(md, total > 0L ? total : expectedSize);
            return toHex(md.digest());
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static void readZone(FileChannel ch, long offset, ByteBuffer buf, MessageDigest md) throws Exception {
        buf.clear();
        ch.position(offset);
        while (buf.hasRemaining()) {
            int r = ch.read(buf);
            if (r <= 0) break;
        }
        buf.flip();
        if (buf.hasRemaining()) {
            md.update(buf);
        }
    }

    private static void updateLongBE(MessageDigest md, long v) {
        for (int shift = 56; shift >= 0; shift -= 8) {
            md.update((byte) ((v >>> shift) & 0xFFL));
        }
    }

    /**
     * Groups pre-hashed candidates into deterministic duplicate clusters, keeping the oldest
     * (lowest modified timestamp, tie-broken by shortest filename) original and selecting the
     * redundant copies for reclamation.
     */
    public static HygieneAuditResult clusterExactDuplicates(List<MediaCandidate> candidates, int totalScanned) {
        if (candidates == null || candidates.isEmpty()) {
            return new HygieneAuditResult("duplicates", totalScanned,
                    Collections.<DuplicateCluster>emptyList(), Collections.<MediaCandidate>emptyList(), 0L);
        }
        Map<Long, List<MediaCandidate>> bySize = new HashMap<>();
        for (MediaCandidate c : candidates) {
            if (c == null || c.sizeBytes <= 0L || c.fingerprint.isEmpty()) continue;
            List<MediaCandidate> bucket = bySize.get(c.sizeBytes);
            if (bucket == null) {
                bucket = new ArrayList<>();
                bySize.put(c.sizeBytes, bucket);
            }
            bucket.add(c);
        }
        List<DuplicateCluster> clusters = new ArrayList<>();
        List<MediaCandidate> allCopies = new ArrayList<>();
        long reclaimable = 0L;
        for (Map.Entry<Long, List<MediaCandidate>> e : bySize.entrySet()) {
            if (e.getValue().size() < 2) continue;
            Map<String, List<MediaCandidate>> byHash = new HashMap<>();
            for (MediaCandidate c : e.getValue()) {
                List<MediaCandidate> hb = byHash.get(c.fingerprint);
                if (hb == null) {
                    hb = new ArrayList<>();
                    byHash.put(c.fingerprint, hb);
                }
                hb.add(c);
            }
            for (Map.Entry<String, List<MediaCandidate>> he : byHash.entrySet()) {
                List<MediaCandidate> grp = he.getValue();
                if (grp.size() < 2) continue;
                Collections.sort(grp, new Comparator<MediaCandidate>() {
                    @Override
                    public int compare(MediaCandidate a, MediaCandidate b) {
                        int cmp = Long.compare(a.dateModifiedSec, b.dateModifiedSec);
                        if (cmp != 0) return cmp;
                        cmp = Integer.compare(a.displayName.length(), b.displayName.length());
                        return cmp != 0 ? cmp : Long.compare(a.id, b.id);
                    }
                });
                MediaCandidate keeper = grp.get(0);
                List<MediaCandidate> redundant = grp.subList(1, grp.size());
                DuplicateCluster cluster = new DuplicateCluster(e.getKey(), he.getKey(), keeper, redundant);
                clusters.add(cluster);
                allCopies.addAll(redundant);
                reclaimable += cluster.reclaimableBytes();
            }
        }
        Collections.sort(clusters, new Comparator<DuplicateCluster>() {
            @Override
            public int compare(DuplicateCluster a, DuplicateCluster b) {
                return Long.compare(b.reclaimableBytes(), a.reclaimableBytes());
            }
        });
        PhotosHooks.recordHit("storage_hygiene_duplicates");
        return new HygieneAuditResult("duplicates", totalScanned, clusters, allCopies, reclaimable);
    }

    public static HygieneAuditResult scanMediaStoreDuplicatesFull(Context ctx) {
        if (ctx == null || !PhotosSettings.isFeatureActive(PhotosPatchFeature.STORAGE_HYGIENE_CLEANER)) {
            return new HygieneAuditResult("duplicates", 0,
                    Collections.<DuplicateCluster>emptyList(), Collections.<MediaCandidate>emptyList(), 0L);
        }
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) {
            return new HygieneAuditResult("duplicates", 0,
                    Collections.<DuplicateCluster>emptyList(), Collections.<MediaCandidate>emptyList(), 0L);
        }
        Map<Long, List<MediaCandidate>> prelimBySize = new HashMap<>();
        int scanned = 0;
        String[] proj = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
                MediaStore.Images.Media.SIZE,
                MediaStore.Images.Media.DATE_MODIFIED
        };
        try (Cursor c = cr.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                proj,
                null,
                null,
                MediaStore.Images.Media.DATE_MODIFIED + " DESC"
        )) {
            if (c != null) {
                int idCol = c.getColumnIndex(MediaStore.Images.Media._ID);
                int nameCol = c.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME);
                int bucketCol = c.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME);
                int sizeCol = c.getColumnIndex(MediaStore.Images.Media.SIZE);
                int modCol = c.getColumnIndex(MediaStore.Images.Media.DATE_MODIFIED);
                while (c.moveToNext() && scanned < MAX_GALLERY_SCAN_ITEMS) {
                    if (idCol < 0 || sizeCol < 0) break;
                    long id = c.getLong(idCol);
                    long size = c.getLong(sizeCol);
                    scanned++;
                    if (size <= 0L) continue;
                    String name = nameCol >= 0 ? c.getString(nameCol) : ("IMG_" + id);
                    String folder = bucketCol >= 0 ? c.getString(bucketCol) : "";
                    long mod = modCol >= 0 ? c.getLong(modCol) : 0L;
                    Uri uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id);
                    List<MediaCandidate> bucket = prelimBySize.get(size);
                    if (bucket == null) {
                        bucket = new ArrayList<>();
                        prelimBySize.put(size, bucket);
                    }
                    bucket.add(new MediaCandidate(id, uri, name, folder, size, mod, 0L, ""));
                }
            }
        } catch (Throwable e) {
            PhotosLogger.warn("Full duplicate scan failed", e);
            return new HygieneAuditResult("duplicates", scanned,
                    Collections.<DuplicateCluster>emptyList(), Collections.<MediaCandidate>emptyList(), 0L);
        }

        List<MediaCandidate> hashed = new ArrayList<>();
        for (List<MediaCandidate> bucket : prelimBySize.values()) {
            if (bucket.size() < 2) continue;
            for (MediaCandidate raw : bucket) {
                String fp = computeThreeZoneStreamHash(cr, raw.uri, raw.sizeBytes);
                if (!fp.isEmpty()) {
                    hashed.add(new MediaCandidate(raw.id, raw.uri, raw.displayName, raw.folderName,
                            raw.sizeBytes, raw.dateModifiedSec, 0L, fp));
                }
            }
        }
        return clusterExactDuplicates(hashed, scanned);
    }

    public static HygieneAuditResult scanHeavyVideos(Context ctx, long minSizeBytes) {
        if (ctx == null || !PhotosSettings.isFeatureActive(PhotosPatchFeature.STORAGE_HYGIENE_CLEANER)) {
            return new HygieneAuditResult("heavy_videos", 0,
                    Collections.<DuplicateCluster>emptyList(), Collections.<MediaCandidate>emptyList(), 0L);
        }
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) {
            return new HygieneAuditResult("heavy_videos", 0,
                    Collections.<DuplicateCluster>emptyList(), Collections.<MediaCandidate>emptyList(), 0L);
        }
        long threshold = Math.max(10L * 1024L * 1024L, minSizeBytes);
        List<MediaCandidate> found = new ArrayList<>();
        long totalBytes = 0L;
        int scanned = 0;
        String[] proj = {
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
                MediaStore.Video.Media.SIZE,
                MediaStore.Video.Media.DATE_MODIFIED,
                MediaStore.Video.Media.DURATION
        };
        try (Cursor c = cr.query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                proj,
                MediaStore.Video.Media.SIZE + " >= ?",
                new String[]{Long.toString(threshold)},
                MediaStore.Video.Media.SIZE + " DESC"
        )) {
            if (c != null) {
                int idCol = c.getColumnIndex(MediaStore.Video.Media._ID);
                int nameCol = c.getColumnIndex(MediaStore.Video.Media.DISPLAY_NAME);
                int bucketCol = c.getColumnIndex(MediaStore.Video.Media.BUCKET_DISPLAY_NAME);
                int sizeCol = c.getColumnIndex(MediaStore.Video.Media.SIZE);
                int modCol = c.getColumnIndex(MediaStore.Video.Media.DATE_MODIFIED);
                int durCol = c.getColumnIndex(MediaStore.Video.Media.DURATION);
                while (c.moveToNext() && scanned < 500) {
                    if (idCol < 0 || sizeCol < 0) break;
                    long id = c.getLong(idCol);
                    long size = c.getLong(sizeCol);
                    scanned++;
                    if (size < threshold) continue;
                    String name = nameCol >= 0 ? c.getString(nameCol) : ("VID_" + id);
                    String folder = bucketCol >= 0 ? c.getString(bucketCol) : "";
                    long mod = modCol >= 0 ? c.getLong(modCol) : 0L;
                    long dur = durCol >= 0 ? c.getLong(durCol) : 0L;
                    Uri uri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id);
                    found.add(new MediaCandidate(id, uri, name, folder, size, mod, dur, ""));
                    totalBytes += size;
                }
            }
        } catch (Throwable e) {
            PhotosLogger.warn("Heavy video scan failed", e);
        }
        PhotosHooks.recordHit("storage_hygiene_heavy_videos");
        return new HygieneAuditResult("heavy_videos", scanned,
                Collections.<DuplicateCluster>emptyList(), found, totalBytes);
    }

    public static HygieneAuditResult scanAgingScreenshots(Context ctx, int olderThanDays) {
        if (ctx == null || !PhotosSettings.isFeatureActive(PhotosPatchFeature.STORAGE_HYGIENE_CLEANER)) {
            return new HygieneAuditResult("aging_screenshots", 0,
                    Collections.<DuplicateCluster>emptyList(), Collections.<MediaCandidate>emptyList(), 0L);
        }
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) {
            return new HygieneAuditResult("aging_screenshots", 0,
                    Collections.<DuplicateCluster>emptyList(), Collections.<MediaCandidate>emptyList(), 0L);
        }
        int days = Math.max(1, olderThanDays);
        long cutoffSec = (System.currentTimeMillis() / 1000L) - (days * 86400L);
        List<MediaCandidate> found = new ArrayList<>();
        long totalBytes = 0L;
        int scanned = 0;
        String[] proj = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
                MediaStore.Images.Media.SIZE,
                MediaStore.Images.Media.DATE_MODIFIED
        };
        try (Cursor c = cr.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                proj,
                MediaStore.Images.Media.DATE_MODIFIED + " > 0 AND " + MediaStore.Images.Media.DATE_MODIFIED + " <= ?",
                new String[]{Long.toString(cutoffSec)},
                MediaStore.Images.Media.DATE_MODIFIED + " ASC"
        )) {
            if (c != null) {
                int idCol = c.getColumnIndex(MediaStore.Images.Media._ID);
                int nameCol = c.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME);
                int bucketCol = c.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME);
                int sizeCol = c.getColumnIndex(MediaStore.Images.Media.SIZE);
                int modCol = c.getColumnIndex(MediaStore.Images.Media.DATE_MODIFIED);
                while (c.moveToNext() && scanned < MAX_GALLERY_SCAN_ITEMS) {
                    if (idCol < 0 || sizeCol < 0) break;
                    scanned++;
                    String folder = bucketCol >= 0 ? c.getString(bucketCol) : "";
                    String name = nameCol >= 0 ? c.getString(nameCol) : "";
                    if (!isScreenshotMatch(folder, name)) continue;
                    long id = c.getLong(idCol);
                    long size = c.getLong(sizeCol);
                    long mod = modCol >= 0 ? c.getLong(modCol) : 0L;
                    Uri uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id);
                    found.add(new MediaCandidate(id, uri, name, folder, size, mod, 0L, ""));
                    totalBytes += Math.max(0L, size);
                }
            }
        } catch (Throwable e) {
            PhotosLogger.warn("Aging screenshot scan failed", e);
        }
        PhotosHooks.recordHit("storage_hygiene_screenshots");
        return new HygieneAuditResult("aging_screenshots", scanned,
                Collections.<DuplicateCluster>emptyList(), found, totalBytes);
    }

    public static final class EditClonePair {
        public final MediaCandidate original;
        public final MediaCandidate editedCopy;
        public final String matchedSuffix;

        public EditClonePair(MediaCandidate original, MediaCandidate editedCopy, String matchedSuffix) {
            this.original = original;
            this.editedCopy = editedCopy;
            this.matchedSuffix = matchedSuffix != null ? matchedSuffix : "";
        }
    }

    public static boolean isScreenshotMatch(String folderName, String displayName) {
        String f = folderName != null ? folderName.toLowerCase(Locale.ROOT) : "";
        String n = displayName != null ? displayName.toLowerCase(Locale.ROOT) : "";
        return f.contains("screenshot") || n.startsWith("screenshot");
    }

    /**
     * Pure Edit-Clone &amp; {@code ~2.jpg} detector (#19). Returns the matched clutter suffix
     * ({@code ~2}, {@code ~3}, {@code _EDIT}, {@code .PORTRAIT.COVER}, {@code (1)}), or {@code null}
     * if {@code displayName} is an original photo name.
     */
    public static String detectEditCloneSuffix(String displayName) {
        if (displayName == null || displayName.isEmpty()) return null;
        int dot = displayName.lastIndexOf('.');
        String stem = dot > 0 ? displayName.substring(0, dot) : displayName;
        String upper = stem.toUpperCase(Locale.ROOT);
        if (upper.endsWith(".PORTRAIT.COVER")) return ".PORTRAIT.COVER";
        if (upper.endsWith(".MP~2")) return ".MP~2";
        if (upper.endsWith("~2")) return "~2";
        if (upper.endsWith("~3")) return "~3";
        if (upper.endsWith("~4")) return "~4";
        if (upper.endsWith("_EDIT")) return "_EDIT";
        if (upper.endsWith("-EDIT")) return "-EDIT";
        if (upper.endsWith("_EDITED")) return "_EDITED";
        if (upper.endsWith("(1)")) return "(1)";
        return null;
    }

    /** Strips the edit-clone suffix from a filename stem to obtain its parent original stem. */
    public static String extractOriginalStemFromEditClone(String displayName) {
        String suffix = detectEditCloneSuffix(displayName);
        if (suffix == null) return null;
        int dot = displayName.lastIndexOf('.');
        String stem = dot > 0 ? displayName.substring(0, dot) : displayName;
        String base = stem.substring(0, stem.length() - suffix.length()).trim();
        return base.isEmpty() ? null : base.toLowerCase(Locale.ROOT);
    }

    /** Pure deterministic matcher pairing {@code ~2.jpg} / {@code _EDIT.jpg} copies with originals. */
    public static List<EditClonePair> findEditClonePairs(List<MediaCandidate> candidates) {
        if (candidates == null || candidates.isEmpty()) return Collections.emptyList();
        Map<String, MediaCandidate> originalsByStem = new HashMap<>();
        for (MediaCandidate c : candidates) {
            if (c == null || c.displayName.isEmpty()) continue;
            if (detectEditCloneSuffix(c.displayName) != null) continue;
            int dot = c.displayName.lastIndexOf('.');
            String stem = (dot > 0 ? c.displayName.substring(0, dot) : c.displayName).toLowerCase(Locale.ROOT);
            originalsByStem.put(stem, c);
        }
        List<EditClonePair> pairs = new ArrayList<>();
        for (MediaCandidate c : candidates) {
            if (c == null) continue;
            String suffix = detectEditCloneSuffix(c.displayName);
            if (suffix == null) continue;
            String baseStem = extractOriginalStemFromEditClone(c.displayName);
            MediaCandidate parent = baseStem != null ? originalsByStem.get(baseStem) : null;
            if (parent != null) {
                pairs.add(new EditClonePair(parent, c, suffix));
            }
        }
        Collections.sort(pairs, (a, b) -> Long.compare(b.editedCopy.sizeBytes, a.editedCopy.sizeBytes));
        return pairs;
    }

    /** Pure deterministic filter for Auto-Expire Screenshots (#22). */
    public static List<MediaCandidate> filterExpiredScreenshots(List<MediaCandidate> all,
            int expireDays, long nowEpochSec) {
        if (all == null || all.isEmpty() || expireDays <= 0) return Collections.emptyList();
        long cutoffSec = nowEpochSec - (expireDays * 86400L);
        List<MediaCandidate> out = new ArrayList<>();
        for (MediaCandidate c : all) {
            if (c == null) continue;
            if (c.dateModifiedSec > 0L && c.dateModifiedSec <= cutoffSec
                    && isScreenshotMatch(c.folderName, c.displayName)) {
                out.add(c);
            }
        }
        return out;
    }

    public static List<EditClonePair> scanEditCloneCopies(Context ctx) {
        if (ctx == null || !PhotosSettings.isFeatureActive(PhotosPatchFeature.STORAGE_HYGIENE_CLEANER)) {
            return Collections.emptyList();
        }
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) return Collections.emptyList();
        List<MediaCandidate> all = new ArrayList<>();
        String[] proj = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
                MediaStore.Images.Media.SIZE,
                MediaStore.Images.Media.DATE_MODIFIED
        };
        try (Cursor c = cr.query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, proj, null, null,
                MediaStore.Images.Media.DATE_MODIFIED + " DESC")) {
            if (c != null) {
                int idCol = c.getColumnIndex(MediaStore.Images.Media._ID);
                int nameCol = c.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME);
                int bCol = c.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME);
                int sizeCol = c.getColumnIndex(MediaStore.Images.Media.SIZE);
                int modCol = c.getColumnIndex(MediaStore.Images.Media.DATE_MODIFIED);
                int n = 0;
                while (c.moveToNext() && n < MAX_GALLERY_SCAN_ITEMS) {
                    if (idCol < 0) break;
                    n++;
                    long id = c.getLong(idCol);
                    String name = nameCol >= 0 ? c.getString(nameCol) : "";
                    String folder = bCol >= 0 ? c.getString(bCol) : "";
                    long size = sizeCol >= 0 ? c.getLong(sizeCol) : 0L;
                    long mod = modCol >= 0 ? c.getLong(modCol) : 0L;
                    Uri uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id);
                    all.add(new MediaCandidate(id, uri, name, folder, size, mod, 0L, ""));
                }
            }
        } catch (Throwable e) {
            PhotosLogger.warn("Edit-clone scan failed", e);
        }
        PhotosHooks.recordHit("storage_hygiene_edit_clones");
        return findEditClonePairs(all);
    }

    /** Lightweight MediaStore count of screenshots older than {@code expireDays} for Hub banner (#22). */
    public static int countExpiredScreenshotsFast(Context ctx, int expireDays) {
        if (ctx == null || expireDays <= 0 || !PhotosSettings.isFeatureActive(PhotosPatchFeature.STORAGE_HYGIENE_CLEANER)) {
            return 0;
        }
        HygieneAuditResult res = scanAgingScreenshots(ctx, expireDays);
        return res != null ? res.actionableItems.size() : 0;
    }

    public static void openExpiredScreenshotsReviewAsync(Activity activity, int expireDays) {
        if (activity == null || expireDays <= 0) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Scanning screenshots older than " + expireDays + "d…",
                        "Đang quét ảnh chụp màn hình cũ hơn " + expireDays + " ngày…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            HygieneAuditResult res = scanAgingScreenshots(appCtx, expireDays);
            activity.runOnUiThread(() -> showAuditResultDialog(activity, res));
        }, "PhotosX0R-ExpireScreenshots").start();
    }

    /**
     * Pure forensic media header validator for Corrupt / Zero-Byte / Stuck-Upload detection.
     */
    public static boolean isCorruptJpegHeadTail(byte[] head, byte[] tail) {
        if (head == null || head.length < 2) return true;
        if ((head[0] & 0xFF) != 0xFF || (head[1] & 0xFF) != 0xD8) return true;
        if (tail == null || tail.length < 2) return true;
        // Look for EOI (0xFF 0xD9) anywhere in the last 64 bytes (tolerant of trailing padding/Motion)
        for (int i = tail.length - 2; i >= 0; i--) {
            if ((tail[i] & 0xFF) == 0xFF && (tail[i + 1] & 0xFF) == 0xD9) {
                return false;
            }
        }
        return true;
    }

    public static boolean isCorruptMp4Head(byte[] head) {
        if (head == null || head.length < 12) return true;
        // Standard ISO BMFF ftyp box at bytes 4..7
        return !(head[4] == 'f' && head[5] == 't' && head[6] == 'y' && head[7] == 'p');
    }

    /**
     * Scans MediaStore for 0-byte files, unreadable ghost entries, truncated JPEGs, and broken
     * MP4 containers that commonly cause Google Photos backup queues to spin indefinitely.
     */
    public static HygieneAuditResult scanCorruptAndZeroByteMedia(Context ctx) {
        if (ctx == null || !PhotosSettings.isFeatureActive(PhotosPatchFeature.STORAGE_HYGIENE_CLEANER)) {
            return new HygieneAuditResult("corrupt_media", 0,
                    Collections.<DuplicateCluster>emptyList(), Collections.<MediaCandidate>emptyList(), 0L);
        }
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) {
            return new HygieneAuditResult("corrupt_media", 0,
                    Collections.<DuplicateCluster>emptyList(), Collections.<MediaCandidate>emptyList(), 0L);
        }
        List<MediaCandidate> broken = new ArrayList<>();
        long totalBytes = 0L;
        int scanned = 0;

        String[] imgProj = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
                MediaStore.Images.Media.MIME_TYPE,
                MediaStore.Images.Media.SIZE,
                MediaStore.Images.Media.DATE_MODIFIED
        };
        try (Cursor c = cr.query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, imgProj, null, null,
                MediaStore.Images.Media.DATE_MODIFIED + " DESC")) {
            if (c != null) {
                int idCol = c.getColumnIndex(MediaStore.Images.Media._ID);
                int nameCol = c.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME);
                int bCol = c.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME);
                int mimeCol = c.getColumnIndex(MediaStore.Images.Media.MIME_TYPE);
                int sizeCol = c.getColumnIndex(MediaStore.Images.Media.SIZE);
                int modCol = c.getColumnIndex(MediaStore.Images.Media.DATE_MODIFIED);
                while (c.moveToNext() && scanned < 2500 && broken.size() < MAX_TRASH_BATCH) {
                    if (idCol < 0 || sizeCol < 0) break;
                    scanned++;
                    long id = c.getLong(idCol);
                    long size = c.getLong(sizeCol);
                    String name = nameCol >= 0 ? c.getString(nameCol) : ("IMG_" + id);
                    String folder = bCol >= 0 ? c.getString(bCol) : "";
                    String mime = mimeCol >= 0 ? c.getString(mimeCol) : "";
                    long mod = modCol >= 0 ? c.getLong(modCol) : 0L;
                    Uri uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id);
                    if (size <= 0L) {
                        broken.add(new MediaCandidate(id, uri, "[0B] " + name, folder, 0L, mod, 0L, "zero_byte"));
                        continue;
                    }
                    if ("image/jpeg".equalsIgnoreCase(mime) || (name != null && name.toLowerCase(Locale.ROOT).endsWith(".jpg"))) {
                        if (isJpegUriCorrupt(cr, uri, size)) {
                            broken.add(new MediaCandidate(id, uri, "[CORRUPT JPG] " + name, folder, size, mod, 0L, "corrupt_jpg"));
                            totalBytes += size;
                        }
                    }
                }
            }
        } catch (Throwable e) {
            PhotosLogger.warn("Corrupt image scan failed", e);
        }

        String[] vidProj = {
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
                MediaStore.Video.Media.MIME_TYPE,
                MediaStore.Video.Media.SIZE,
                MediaStore.Video.Media.DATE_MODIFIED
        };
        try (Cursor c = cr.query(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, vidProj, null, null,
                MediaStore.Video.Media.DATE_MODIFIED + " DESC")) {
            if (c != null) {
                int idCol = c.getColumnIndex(MediaStore.Video.Media._ID);
                int nameCol = c.getColumnIndex(MediaStore.Video.Media.DISPLAY_NAME);
                int bCol = c.getColumnIndex(MediaStore.Video.Media.BUCKET_DISPLAY_NAME);
                int mimeCol = c.getColumnIndex(MediaStore.Video.Media.MIME_TYPE);
                int sizeCol = c.getColumnIndex(MediaStore.Video.Media.SIZE);
                int modCol = c.getColumnIndex(MediaStore.Video.Media.DATE_MODIFIED);
                while (c.moveToNext() && scanned < 3200 && broken.size() < MAX_TRASH_BATCH) {
                    if (idCol < 0 || sizeCol < 0) break;
                    scanned++;
                    long id = c.getLong(idCol);
                    long size = c.getLong(sizeCol);
                    String name = nameCol >= 0 ? c.getString(nameCol) : ("VID_" + id);
                    String folder = bCol >= 0 ? c.getString(bCol) : "";
                    String mime = mimeCol >= 0 ? c.getString(mimeCol) : "";
                    long mod = modCol >= 0 ? c.getLong(modCol) : 0L;
                    Uri uri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id);
                    if (size <= 0L) {
                        broken.add(new MediaCandidate(id, uri, "[0B VID] " + name, folder, 0L, mod, 0L, "zero_byte"));
                        continue;
                    }
                    if ("video/mp4".equalsIgnoreCase(mime) || (name != null && name.toLowerCase(Locale.ROOT).endsWith(".mp4"))) {
                        try (InputStream in = cr.openInputStream(uri)) {
                            byte[] head = new byte[12];
                            int r = in != null ? in.read(head) : -1;
                            if (r < 12 || isCorruptMp4Head(head)) {
                                broken.add(new MediaCandidate(id, uri, "[CORRUPT MP4] " + name, folder, size, mod, 0L, "corrupt_mp4"));
                                totalBytes += size;
                            }
                        } catch (Throwable openFail) {
                            broken.add(new MediaCandidate(id, uri, "[GHOST VID] " + name, folder, size, mod, 0L, "ghost"));
                            totalBytes += size;
                        }
                    }
                }
            }
        } catch (Throwable e) {
            PhotosLogger.warn("Corrupt video scan failed", e);
        }

        PhotosHooks.recordHit("storage_hygiene_corrupt_scan");
        return new HygieneAuditResult("corrupt_media", scanned,
                Collections.<DuplicateCluster>emptyList(), broken, totalBytes);
    }

    private static boolean isJpegUriCorrupt(ContentResolver cr, Uri uri, long size) {
        try (AssetFileDescriptor afd = cr.openAssetFileDescriptor(uri, "r")) {
            if (afd == null) return true;
            try (FileInputStream fis = afd.createInputStream()) {
                FileChannel ch = fis.getChannel();
                long actual = ch.size();
                if (actual < 16L) return true;
                byte[] head = new byte[4];
                ByteBuffer hb = ByteBuffer.wrap(head);
                ch.position(0L);
                if (ch.read(hb) < 2) return true;
                if ((head[0] & 0xFF) != 0xFF || (head[1] & 0xFF) != 0xD8) return true;
                int tailLen = (int) Math.min(64L, actual);
                byte[] tail = new byte[tailLen];
                ByteBuffer tb = ByteBuffer.wrap(tail);
                ch.position(actual - tailLen);
                ch.read(tb);
                // Motion photos have MP4 after EOI so only check strict EOI for non-motion <= 12MB without ftyp
                if (isCorruptJpegHeadTail(head, tail)) {
                    for (int i = 0; i <= tail.length - 4; i++) {
                        if (tail[i] == 'm' && tail[i + 1] == 'd' && tail[i + 2] == 'a' && tail[i + 3] == 't') {
                            return false;
                        }
                    }
                    return actual < 8L * 1024L * 1024L;
                }
                return false;
            }
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Launches Android 11+ (API 30+) system-confirmed reversible Trash flow via
     * {@code MediaStore.createTrashRequest}. Zero broad storage permissions required.
     */
    public static boolean requestSystemTrash(Activity activity, List<Uri> uris) {
        if (activity == null || uris == null || uris.isEmpty()) return false;
        if (Build.VERSION.SDK_INT < 30) {
            Toast.makeText(activity,
                    PhotosI18n.t("System Trash confirmation requires Android 11+ (report copied instead)",
                            "Xóa vào Thùng rác hệ thống cần Android 11+ (đã hỗ trợ sao chép danh sách)"),
                    Toast.LENGTH_LONG).show();
            return false;
        }
        List<Uri> bounded = uris.size() > MAX_TRASH_BATCH ? uris.subList(0, MAX_TRASH_BATCH) : uris;
        return Api30MediaTrash.launch(activity, bounded);
    }

    private static final class Api30MediaTrash {
        static boolean launch(Activity activity, List<Uri> uris) {
            try {
                PendingIntent pi = MediaStore.createTrashRequest(activity.getContentResolver(), uris, true);
                if (pi == null) return false;
                activity.startIntentSenderForResult(
                        pi.getIntentSender(),
                        REQ_MEDIA_TRASH,
                        null,
                        0,
                        0,
                        0
                );
                PhotosHooks.recordHit("storage_hygiene_trash_request");
                return true;
            } catch (Throwable e) {
                PhotosLogger.warn("MediaStore.createTrashRequest failed", e);
                return false;
            }
        }
    }

    public static void openHygieneStudioMenu(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.STORAGE_HYGIENE_CLEANER)) {
            Toast.makeText(activity,
                    PhotosI18n.t("Enable 'Storage & duplicate media cleaner' first",
                            "Hãy bật 'Trình dọn ảnh trùng & video nặng' trước"),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        int expireDays = PhotosSettings.getScreenshotExpireDays();
        String expireTag = expireDays > 0 ? (expireDays + "d") : PhotosI18n.t("OFF", "TẮT");
        boolean visualPreview = PhotosSettings.isHygieneVisualPreviewEnabled();
        String previewTag = visualPreview ? PhotosI18n.t("ON", "BẬT") : PhotosI18n.t("OFF", "TẮT");
        String[] modes = {
                PhotosI18n.t("1. Exact Duplicate Photos (3-Zone SHA-256 · Full Gallery)",
                        "1. Quét ảnh trùng lặp (SHA-256 3 vùng · Toàn bộ thư viện)"),
                PhotosI18n.t("2. Similar Burst & Blurry Photos (Offline dHash + Sharpness)",
                        "2. Tìm ảnh na ná, chụp liên thanh & ảnh mờ (dHash ngoại tuyến)"),
                PhotosI18n.t("3. Heavy Videos (>= 100 MB · Largest First)",
                        "3. Tìm video siêu nặng (>= 100 MB · Nặng nhất trước)"),
                PhotosI18n.t("4. Aging Screenshots (Older than 30 days)",
                        "4. Ảnh chụp màn hình cũ (> 30 ngày)"),
                PhotosI18n.t("5. Corrupt / 0-Byte / Stuck-Upload Media Sweeper",
                        "5. Dọn File Hỏng / 0-Byte (Trị Bệnh Kẹt Xoay Vòng Backup)"),
                PhotosI18n.t("6. Edit-Clone & ~2.jpg Sweeper (Pair With Original & A/B Compare)",
                        "6. Dọn bản sao chỉnh sửa (~2.jpg / _EDIT.jpg) & Soi A/B với ảnh gốc"),
                PhotosI18n.t("7. Auto-Expire Screenshots Rule (Current: " + expireTag + ")",
                        "7. Hẹn tự nhắc dọn Ảnh chụp màn hình cũ (Hiện tại: " + expireTag + ")"),
                PhotosI18n.t("8. Image Previews & Select All in Hygiene Lists (Current: " + previewTag + ")",
                        "8. Xem trước ảnh nhỏ & Chọn tất cả trong danh sách dọn (Hiện tại: " + previewTag + ")")
        };
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Storage Hygiene & Trash Studio", "Dọn rác thư viện & Thùng rác"),
                PhotosI18n.t("Offline SHA-256, dHash blur, ~2.jpg & auto-expire sweeper",
                        "Quét trùng SHA-256, ảnh mờ, bản sao ~2.jpg & ảnh màn hình hết hạn"),
                modes, which -> {
                    if (which == 5) {
                        runEditCloneScanAsync(activity);
                    } else if (which == 6) {
                        openAutoExpireRuleSheet(activity);
                    } else if (which == 7) {
                        boolean next = !PhotosSettings.isHygieneVisualPreviewEnabled();
                        PhotosSettings.setHygieneVisualPreviewEnabled(next);
                        Toast.makeText(activity,
                                next
                                        ? PhotosI18n.t("Storage Hygiene: Image Previews & Select All enabled",
                                                "Dọn rác: Đã BẬT Xem trước ảnh & Chọn tất cả")
                                        : PhotosI18n.t("Storage Hygiene: Reverted to compact text-only list",
                                                "Dọn rác: Đã chuyển về danh sách chữ gọn mặc định"),
                                Toast.LENGTH_SHORT).show();
                    } else {
                        runAsyncAuditAndShowDialog(activity, which);
                    }
                });
    }

    private static void openAutoExpireRuleSheet(Activity activity) {
        int cur = PhotosSettings.getScreenshotExpireDays();
        int[] opts = {0, 7, 14, 30, 60};
        String[] labels = {
                PhotosI18n.t("OFF (Disable Hub Expiry Reminder)", "TẮT (Không nhắc dọn ảnh chụp màn hình)"),
                PhotosI18n.t("7 Days (Weekly Screenshot Cleanup Banner)", "7 ngày (Nhắc dọn ảnh màn hình quá 1 tuần)"),
                PhotosI18n.t("14 Days (Bi-Weekly Cleanup Banner)", "14 ngày (Nhắc dọn ảnh màn hình quá 2 tuần)"),
                PhotosI18n.t("30 Days (Monthly Cleanup Banner)", "30 ngày (Nhắc dọn ảnh màn hình quá 1 tháng)"),
                PhotosI18n.t("60 Days (2-Month Cleanup Banner)", "60 ngày (Nhắc dọn ảnh màn hình quá 2 tháng)")
        };
        int curIdx = 0;
        for (int i = 0; i < opts.length; i++) {
            if (opts[i] == cur) curIdx = i;
        }
        PhotosAuroraModal.showChoices(activity,
                PhotosI18n.t("Auto-Expire Screenshots Rule", "Quy tắc nhắc dọn Ảnh màn hình cũ"),
                PhotosI18n.t("Never deletes silently — shows 1-tap System Trash review banner",
                        "Không bao giờ tự xóa ngầm — chỉ hiện thanh nhắc xem trước & đẩy Thùng rác"),
                labels, curIdx, which -> {
                    int chosen = opts[which];
                    PhotosSettings.setScreenshotExpireDays(chosen);
                    Toast.makeText(activity,
                            chosen > 0
                                    ? PhotosI18n.t("Screenshot expiry set to " + chosen + " days",
                                            "Đã đặt hạn ảnh chụp màn hình: " + chosen + " ngày")
                                    : PhotosI18n.t("Screenshot expiry reminder turned OFF",
                                            "Đã tắt nhắc ảnh chụp màn hình hết hạn"),
                            Toast.LENGTH_SHORT).show();
                    if (chosen > 0) {
                        openExpiredScreenshotsReviewAsync(activity, chosen);
                    }
                }, null, null);
    }

    private static void runEditCloneScanAsync(Activity activity) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Scanning ~2.jpg & _EDIT duplicate copies…",
                        "Đang quét các bản sao chỉnh sửa (~2.jpg / _EDIT.jpg)…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            List<EditClonePair> pairs = scanEditCloneCopies(appCtx);
            activity.runOnUiThread(() -> showEditClonePairsDialog(activity, pairs));
        }, "PhotosX0R-EditClones").start();
    }

    private static void showEditClonePairsDialog(Activity activity, List<EditClonePair> pairs) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (pairs.isEmpty()) {
            PhotosAuroraModal.showMessage(activity,
                    PhotosI18n.t("Edit-Clone Sweeper Clean", "Không có bản sao chỉnh sửa thừa"),
                    PhotosI18n.t("0 paired ~2.jpg / _EDIT copies found", "Tìm thấy 0 bản sao ~2.jpg / _EDIT"),
                    PhotosI18n.t("No redundant edited copies paired with original photos were detected.",
                            "Không phát hiện bản sao ~2.jpg hoặc _EDIT.jpg nào nằm song song với ảnh gốc."),
                    false, PhotosI18n.t("Close", "Đóng"), null, null, null, null, null);
            return;
        }
        int limit = Math.min(pairs.size(), 40);
        String[] labels = new String[limit];
        boolean[] checked = new boolean[limit];
        long totalBytes = 0L;
        for (int i = 0; i < limit; i++) {
            EditClonePair p = pairs.get(i);
            totalBytes += p.editedCopy.sizeBytes;
            labels[i] = p.editedCopy.displayName + " (" + formatBytes(p.editedCopy.sizeBytes) + ")\n"
                    + PhotosI18n.t("Original: ", "Ảnh gốc: ") + p.original.displayName;
            checked[i] = true;
        }
        PhotosAuroraModal.showMultiChoice(activity,
                PhotosI18n.t("Found " + pairs.size() + " Edit-Clone Copies",
                        "Tìm thấy " + pairs.size() + " bản sao chỉnh sửa (~2 / _EDIT)"),
                PhotosI18n.t("Reclaimable: " + formatBytes(totalBytes) + " • Sends copies to System Trash",
                        "Tiết kiệm: " + formatBytes(totalBytes) + " • Đẩy bản sao thừa vào Thùng rác"),
                labels, checked, PhotosI18n.t("Trash Copies", "Đẩy Thùng rác"), selected -> {
                    List<Uri> uris = new ArrayList<>();
                    for (int i = 0; i < limit; i++) {
                        if (selected[i] && pairs.get(i).editedCopy.uri != null) {
                            uris.add(pairs.get(i).editedCopy.uri);
                        }
                    }
                    if (!uris.isEmpty()) requestSystemTrash(activity, uris);
                });
    }

    private static void runAsyncAuditAndShowDialog(Activity activity, int modeIdx) {
        if (!SCAN_IN_FLIGHT.compareAndSet(false, true)) {
            Toast.makeText(activity,
                    PhotosI18n.t("Media hygiene scan already running…", "Đang quét thư viện…"),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(activity,
                PhotosI18n.t("Scanning MediaStore in background…", "Đang quét MediaStore dưới nền…"),
                Toast.LENGTH_SHORT).show();
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Thread worker = new Thread(() -> {
            HygieneAuditResult res;
            try {
                if (modeIdx == 1) {
                    res = PhotosPerceptualHygieneEngine.scanMediaStoreSimilarAndBlurry(appCtx);
                } else if (modeIdx == 2) {
                    res = scanHeavyVideos(appCtx, 100L * 1024L * 1024L);
                } else if (modeIdx == 3) {
                    res = scanAgingScreenshots(appCtx, 30);
                } else if (modeIdx == 4) {
                    res = scanCorruptAndZeroByteMedia(appCtx);
                } else {
                    res = scanMediaStoreDuplicatesFull(appCtx);
                }
            } finally {
                SCAN_IN_FLIGHT.set(false);
            }
            final HygieneAuditResult finalRes = res;
            activity.runOnUiThread(() -> showAuditResultDialog(activity, finalRes));
        }, "PhotosX0R-HygieneScan");
        worker.setDaemon(true);
        worker.start();
    }

    private static void showAuditResultDialog(Activity activity, HygieneAuditResult res) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || res == null) return;
        boolean vi = PhotosI18n.isVietnamese();
        if (res.actionableItems.isEmpty()) {
            PhotosAuroraModal.showMessage(activity,
                    PhotosI18n.t("Storage Hygiene Report", "Kết quả quét thư viện"),
                    PhotosI18n.t("Gallery audit complete", "Đã hoàn tất kiểm tra"),
                    formatSummaryReport(res, vi), false,
                    PhotosI18n.t("Close", "Đóng"), null, null, null, null, null);
            return;
        }

        final int count = Math.min(res.actionableItems.size(), MAX_TRASH_BATCH);
        final String[] labels = new String[count];
        final boolean[] checked = new boolean[count];
        for (int i = 0; i < count; i++) {
            MediaCandidate item = res.actionableItems.get(i);
            String dur = item.durationMs > 0L ? (" \u2022 " + formatDuration(item.durationMs)) : "";
            String folder = !item.folderName.isEmpty() ? (" [" + item.folderName + "]") : "";
            labels[i] = item.displayName + " (" + formatBytes(item.sizeBytes) + dur + ")" + folder;
            checked[i] = "duplicates".equals(res.mode);
        }

        String title = vi
                ? ("Thu hồi tới " + formatBytes(res.reclaimableBytes))
                : ("Reclaim up to " + formatBytes(res.reclaimableBytes));
        String subtitle = vi
                ? (res.actionableItems.size() + " mục có thể dọn \u2022 Bật công tắc để chọn")
                : (res.actionableItems.size() + " items found \u2022 Toggle items to select");

        final PhotosPerceptualHygieneEngine.SimilarCluster topBurst =
                "similar_blurry".equals(res.mode) ? PhotosPerceptualHygieneEngine.getLastTopCluster() : null;
        String applyLabel = Build.VERSION.SDK_INT >= 30
                ? PhotosI18n.t("Move to Trash", "Chuyển Thùng rác")
                : PhotosI18n.t("Copy Report", "Chép báo cáo");

        if (PhotosSettings.isHygieneVisualPreviewEnabled()) {
            showVisualAuditResultDialog(activity, res, count, checked, title, applyLabel, topBurst, vi);
            return;
        }

        PhotosAuroraModal.showMultiChoice(activity, title, subtitle, labels, checked, applyLabel, result -> {
            if (Build.VERSION.SDK_INT >= 30) {
                List<Uri> toTrash = new ArrayList<>();
                for (int i = 0; i < count; i++) {
                    if (result[i] && res.actionableItems.get(i).uri != null) {
                        toTrash.add(res.actionableItems.get(i).uri);
                    }
                }
                if (toTrash.isEmpty()) {
                    if (topBurst != null && !topBurst.redundant.isEmpty()
                            && topBurst.keeper.media.uri != null && topBurst.redundant.get(0).media.uri != null) {
                        PhotosCompareLoupeEngine.launchCompareForUris(
                                activity, topBurst.keeper.media.uri, topBurst.redundant.get(0).media.uri);
                    } else {
                        Toast.makeText(activity, PhotosI18n.t("No items selected", "Chưa chọn tệp nào"), Toast.LENGTH_SHORT).show();
                    }
                    return;
                }
                requestSystemTrash(activity, toTrash);
            } else {
                PhotosRuntime.copySensitiveToClipboard(activity, "Photos Aurora Hygiene", formatSummaryReport(res, vi));
                Toast.makeText(activity, PhotosI18n.t("Report copied", "Đã sao chép báo cáo"), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Visual Storage Hygiene review dialog with async MediaStore thumbnail previews and a live
     * Select All / Deselect All toggle (#195). Bounded 2-thread decoder keeps scrolling smooth.
     */
    private static void showVisualAuditResultDialog(
            final Activity activity,
            final HygieneAuditResult res,
            final int count,
            final boolean[] checked,
            final String title,
            final String applyLabel,
            final PhotosPerceptualHygieneEngine.SimilarCluster topBurst,
            final boolean vi
    ) {
        final float dp = activity.getResources().getDisplayMetrics().density;
        final android.widget.LinearLayout root = new android.widget.LinearLayout(activity);
        root.setOrientation(android.widget.LinearLayout.VERTICAL);
        int pad = Math.round(14 * dp);
        root.setPadding(pad, Math.round(10 * dp), pad, Math.round(8 * dp));

        final android.widget.LinearLayout headerRow = new android.widget.LinearLayout(activity);
        headerRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        headerRow.setGravity(android.view.Gravity.CENTER_VERTICAL);

        final android.widget.TextView statusTv = new android.widget.TextView(activity);
        statusTv.setTextSize(13f);
        statusTv.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
                0, android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        headerRow.addView(statusTv);

        final android.widget.Button selectAllBtn = new android.widget.Button(activity);
        selectAllBtn.setAllCaps(false);
        selectAllBtn.setTextSize(12f);
        headerRow.addView(selectAllBtn);
        root.addView(headerRow);

        final android.widget.ScrollView scroll = new android.widget.ScrollView(activity);
        final android.widget.LinearLayout listBox = new android.widget.LinearLayout(activity);
        listBox.setOrientation(android.widget.LinearLayout.VERTICAL);
        scroll.addView(listBox);
        android.widget.LinearLayout.LayoutParams scrollLp = new android.widget.LinearLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT, Math.round(360 * dp));
        scrollLp.topMargin = Math.round(8 * dp);
        root.addView(scroll, scrollLp);

        final android.widget.CheckBox[] boxes = new android.widget.CheckBox[count];
        final Runnable refreshHeader = () -> {
            int selCount = 0;
            long selBytes = 0L;
            for (int i = 0; i < count; i++) {
                if (checked[i]) {
                    selCount++;
                    selBytes += res.actionableItems.get(i).sizeBytes;
                }
            }
            statusTv.setText(vi
                    ? (selCount + " / " + count + " đã chọn \u2022 " + formatBytes(selBytes))
                    : (selCount + " / " + count + " selected \u2022 " + formatBytes(selBytes)));
            boolean allSelected = selCount == count;
            selectAllBtn.setText(allSelected
                    ? PhotosI18n.t("Deselect All", "Bỏ chọn tất cả")
                    : PhotosI18n.t("Select All", "Chọn tất cả"));
        };

        final java.util.concurrent.ExecutorService thumbPool = java.util.concurrent.Executors.newFixedThreadPool(2);
        final int thumbPx = Math.round(48 * dp);

        for (int i = 0; i < count; i++) {
            final int idx = i;
            final MediaCandidate item = res.actionableItems.get(i);

            android.widget.LinearLayout row = new android.widget.LinearLayout(activity);
            row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            int rowPad = Math.round(6 * dp);
            row.setPadding(0, rowPad, 0, rowPad);

            final android.widget.ImageView thumb = new android.widget.ImageView(activity);
            thumb.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
            thumb.setBackgroundColor(0x22888888);
            android.widget.LinearLayout.LayoutParams thumbLp =
                    new android.widget.LinearLayout.LayoutParams(thumbPx, thumbPx);
            thumbLp.rightMargin = Math.round(10 * dp);
            row.addView(thumb, thumbLp);

            if (item.uri != null) {
                final Context appCtx = activity.getApplicationContext();
                thumbPool.execute(() -> {
                    final android.graphics.Bitmap bmp = decodeThumbnailSafe(appCtx, item.uri, thumbPx);
                    if (bmp != null && !activity.isFinishing() && !activity.isDestroyed()) {
                        activity.runOnUiThread(() -> thumb.setImageBitmap(bmp));
                    }
                });
            }

            android.widget.LinearLayout textCol = new android.widget.LinearLayout(activity);
            textCol.setOrientation(android.widget.LinearLayout.VERTICAL);
            android.widget.LinearLayout.LayoutParams textLp = new android.widget.LinearLayout.LayoutParams(
                    0, android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1f);

            android.widget.TextView nameTv = new android.widget.TextView(activity);
            nameTv.setText(item.displayName);
            nameTv.setTextSize(13f);
            nameTv.setMaxLines(1);
            nameTv.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
            textCol.addView(nameTv);

            String dur = item.durationMs > 0L ? (" \u2022 " + formatDuration(item.durationMs)) : "";
            String folder = !item.folderName.isEmpty() ? (" \u2022 " + item.folderName) : "";
            android.widget.TextView metaTv = new android.widget.TextView(activity);
            metaTv.setText(formatBytes(item.sizeBytes) + dur + folder);
            metaTv.setTextSize(11.5f);
            metaTv.setAlpha(0.72f);
            textCol.addView(metaTv);
            row.addView(textCol, textLp);

            final android.widget.CheckBox cb = new android.widget.CheckBox(activity);
            cb.setChecked(checked[idx]);
            cb.setOnCheckedChangeListener((buttonView, isChecked) -> {
                checked[idx] = isChecked;
                refreshHeader.run();
            });
            boxes[idx] = cb;
            row.addView(cb);
            row.setOnClickListener(v -> cb.setChecked(!cb.isChecked()));
            listBox.addView(row);
        }

        selectAllBtn.setOnClickListener(v -> {
            boolean allSelected = true;
            for (int i = 0; i < count; i++) {
                if (!checked[i]) {
                    allSelected = false;
                    break;
                }
            }
            boolean target = !allSelected;
            for (int i = 0; i < count; i++) {
                checked[i] = target;
                boxes[i].setChecked(target);
            }
            refreshHeader.run();
        });
        refreshHeader.run();

        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(activity)
                .setTitle(title)
                .setView(root)
                .setPositiveButton(applyLabel, (d, w) -> {
                    if (Build.VERSION.SDK_INT >= 30) {
                        List<Uri> toTrash = new ArrayList<>();
                        for (int i = 0; i < count; i++) {
                            if (checked[i] && res.actionableItems.get(i).uri != null) {
                                toTrash.add(res.actionableItems.get(i).uri);
                            }
                        }
                        if (toTrash.isEmpty()) {
                            if (topBurst != null && !topBurst.redundant.isEmpty()
                                    && topBurst.keeper.media.uri != null && topBurst.redundant.get(0).media.uri != null) {
                                PhotosCompareLoupeEngine.launchCompareForUris(
                                        activity, topBurst.keeper.media.uri, topBurst.redundant.get(0).media.uri);
                            } else {
                                Toast.makeText(activity, PhotosI18n.t("No items selected", "Chưa chọn tệp nào"), Toast.LENGTH_SHORT).show();
                            }
                            return;
                        }
                        requestSystemTrash(activity, toTrash);
                    } else {
                        PhotosRuntime.copySensitiveToClipboard(activity, "Photos Aurora Hygiene", formatSummaryReport(res, vi));
                        Toast.makeText(activity, PhotosI18n.t("Report copied", "Đã sao chép báo cáo"), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(PhotosI18n.t("Close", "Đóng"), null)
                .create();
        dialog.setOnDismissListener(d -> thumbPool.shutdownNow());
        dialog.show();
    }

    private static android.graphics.Bitmap decodeThumbnailSafe(Context ctx, Uri uri, int reqPx) {
        if (ctx == null || uri == null || reqPx <= 0) return null;
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) return null;
        try {
            android.graphics.BitmapFactory.Options bounds = new android.graphics.BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (java.io.InputStream is = cr.openInputStream(uri)) {
                if (is == null) return null;
                android.graphics.BitmapFactory.decodeStream(is, null, bounds);
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
            int sample = 1;
            int halfW = bounds.outWidth / 2;
            int halfH = bounds.outHeight / 2;
            while ((halfW / sample) >= reqPx && (halfH / sample) >= reqPx) {
                sample *= 2;
            }
            android.graphics.BitmapFactory.Options opts = new android.graphics.BitmapFactory.Options();
            opts.inSampleSize = Math.max(1, sample);
            opts.inPreferredConfig = android.graphics.Bitmap.Config.RGB_565;
            try (java.io.InputStream is2 = cr.openInputStream(uri)) {
                if (is2 == null) return null;
                return android.graphics.BitmapFactory.decodeStream(is2, null, opts);
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static String formatSummaryReport(HygieneAuditResult res, boolean vi) {
        if (res == null) return "";
        StringBuilder sb = new StringBuilder();
        sb.append(vi ? "Đã quét MediaStore: " : "Scanned MediaStore: ")
                .append(res.totalScanned).append('\n');
        sb.append(vi ? "Số mục có thể dọn: " : "Actionable items: ")
                .append(res.actionableItems.size()).append('\n');
        sb.append(vi ? "Dung lượng thu hồi ước tính: " : "Estimated reclaimable space: ")
                .append(formatBytes(res.reclaimableBytes)).append("\n\n");
        if (res.actionableItems.isEmpty()) {
            sb.append(vi ? "Thư viện sạch sẽ, không phát hiện tệp cần dọn trong mục này."
                    : "Your gallery looks clean — no matching items found.");
            return sb.toString().trim();
        }
        int limit = Math.min(res.actionableItems.size(), 15);
        for (int i = 0; i < limit; i++) {
            MediaCandidate m = res.actionableItems.get(i);
            sb.append("• ").append(m.displayName)
                    .append(" (").append(formatBytes(m.sizeBytes)).append(")\n");
        }
        if (res.actionableItems.size() > limit) {
            sb.append("… +").append(res.actionableItems.size() - limit)
                    .append(vi ? " tệp khác" : " more items");
        }
        return sb.toString().trim();
    }

    public static String formatBytes(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        if (bytes < 1024L * 1024L * 1024L) return String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0));
        return String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }

    public static String formatDuration(long durationMs) {
        long sec = Math.max(0L, durationMs / 1000L);
        long min = sec / 60L;
        long rem = sec % 60L;
        return String.format(Locale.US, "%02d:%02d", min, rem);
    }

    private static String toHex(byte[] bytes) {
        char[] hex = "0123456789abcdef".toCharArray();
        char[] out = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            out[i * 2] = hex[v >>> 4];
            out[i * 2 + 1] = hex[v & 0x0F];
        }
        return new String(out);
    }

    public static void resetForTesting() {
        SCAN_IN_FLIGHT.set(false);
    }
}
