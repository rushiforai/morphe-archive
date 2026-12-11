/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosPerceptualHygieneEngine.java
// Java / Android API 26+ / On-device 64-bit Perceptual dHash Similar/Burst & Laplacian Variance Blur Cleaner

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.MediaStore;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 100% offline perceptual image similarity &amp; sharpness analyzer built on:
 * <ul>
 *   <li>64-bit Difference Hash ({@code dHash} over a 9x8 luma grid) + Hamming distance clustering</li>
 *   <li>Discrete 4-neighbor Laplacian variance sharpness scoring (selects the sharpest shot in each burst)</li>
 *   <li>Mean-luma pocket/dark-frame detection</li>
 * </ul>
 * Integrates directly with {@link PhotosStorageHygieneEngine#requestSystemTrash(Activity, List)}
 * for zero-permission Android 11+ reversible Trash cleanup.
 */
@SuppressWarnings("unused")
public final class PhotosPerceptualHygieneEngine {

    public static final int DEFAULT_MAX_HAMMING = 8; // >= 87.5% perceptual match
    public static final long DEFAULT_BURST_WINDOW_SEC = 180L; // 3-minute burst/similar window
    public static final double DEFAULT_BLUR_VARIANCE_THRESHOLD = 42.0;
    public static final double DEFAULT_DARK_LUMA_THRESHOLD = 10.0;
    public static final int MAX_RECENT_SCAN_ITEMS = 600;
    private static final int ANALYSIS_TARGET_DIM = 96;
    private static volatile SimilarCluster lastTopCluster;

    public static SimilarCluster getLastTopCluster() {
        return lastTopCluster;
    }

    public static final class VisualCandidate {
        public final PhotosStorageHygieneEngine.MediaCandidate media;
        public final long dHash;
        public final double sharpnessVariance;
        public final double meanLuma;

        public VisualCandidate(
                PhotosStorageHygieneEngine.MediaCandidate media,
                long dHash,
                double sharpnessVariance,
                double meanLuma
        ) {
            this.media = media;
            this.dHash = dHash;
            this.sharpnessVariance = sharpnessVariance;
            this.meanLuma = meanLuma;
        }
    }

    public static final class SimilarCluster {
        public final VisualCandidate keeper;
        public final List<VisualCandidate> redundant;

        public SimilarCluster(VisualCandidate keeper, List<VisualCandidate> redundant) {
            this.keeper = keeper;
            this.redundant = Collections.unmodifiableList(new ArrayList<>(redundant));
        }

        public long reclaimableBytes() {
            long sum = 0L;
            for (VisualCandidate c : redundant) {
                sum += c.media.sizeBytes;
            }
            return sum;
        }
    }

    public static final class SimilarAuditResult {
        public final int totalScanned;
        public final List<SimilarCluster> similarClusters;
        public final List<VisualCandidate> blurryShots;
        public final List<PhotosStorageHygieneEngine.MediaCandidate> actionableItems;
        public final long reclaimableBytes;

        public SimilarAuditResult(
                int totalScanned,
                List<SimilarCluster> similarClusters,
                List<VisualCandidate> blurryShots,
                List<PhotosStorageHygieneEngine.MediaCandidate> actionableItems,
                long reclaimableBytes
        ) {
            this.totalScanned = totalScanned;
            this.similarClusters = Collections.unmodifiableList(new ArrayList<>(similarClusters));
            this.blurryShots = Collections.unmodifiableList(new ArrayList<>(blurryShots));
            this.actionableItems = Collections.unmodifiableList(new ArrayList<>(actionableItems));
            this.reclaimableBytes = Math.max(0L, reclaimableBytes);
        }
    }

    private PhotosPerceptualHygieneEngine() {
    }

    /**
     * Computes a 64-bit horizontal Difference Hash from a 9x8 grayscale luma array (72 pixels).
     */
    public static long computeDHash64(int[] gray9x8) {
        if (gray9x8 == null || gray9x8.length < 72) return 0L;
        long hash = 0L;
        int bit = 0;
        for (int y = 0; y < 8; y++) {
            int rowOff = y * 9;
            for (int x = 0; x < 8; x++) {
                if (gray9x8[rowOff + x] > gray9x8[rowOff + x + 1]) {
                    hash |= (1L << bit);
                }
                bit++;
            }
        }
        return hash;
    }

    public static int hammingDistance(long a, long b) {
        return Long.bitCount(a ^ b);
    }

    /**
     * Computes discrete 4-neighbor Laplacian variance over an interior (w-2)x(h-2) grayscale grid.
     * Higher variance = sharper edges; near-zero = blurry, uniform, or out-of-focus.
     */
    public static double computeLaplacianVariance(int[] gray, int width, int height) {
        if (gray == null || width < 3 || height < 3 || gray.length < width * height) {
            return 0.0;
        }
        int count = (width - 2) * (height - 2);
        double sum = 0.0;
        double sumSq = 0.0;
        for (int y = 1; y < height - 1; y++) {
            int row = y * width;
            for (int x = 1; x < width - 1; x++) {
                int idx = row + x;
                int lap = gray[idx - width] + gray[idx + width]
                        + gray[idx - 1] + gray[idx + 1]
                        - (gray[idx] << 2);
                sum += lap;
                sumSq += (double) lap * (double) lap;
            }
        }
        double mean = sum / count;
        double var = (sumSq / count) - (mean * mean);
        return Math.max(0.0, var);
    }

    public static double computeMeanLuma(int[] gray) {
        if (gray == null || gray.length == 0) return 0.0;
        long sum = 0L;
        for (int v : gray) sum += (v & 0xFF);
        return (double) sum / (double) gray.length;
    }

    /**
     * Groups perceptually similar shots taken within {@code maxTimeGapSec} (selecting the sharpest
     * frame as Keeper) and flags standalone blurry / accidental dark shots.
     */
    public static SimilarAuditResult clusterSimilarAndBlurry(
            List<VisualCandidate> candidates,
            int maxHamming,
            long maxTimeGapSec,
            double blurThreshold
    ) {
        if (candidates == null || candidates.isEmpty()) {
            return new SimilarAuditResult(0,
                    Collections.<SimilarCluster>emptyList(),
                    Collections.<VisualCandidate>emptyList(),
                    Collections.<PhotosStorageHygieneEngine.MediaCandidate>emptyList(),
                    0L);
        }
        List<VisualCandidate> sorted = new ArrayList<>(candidates);
        Collections.sort(sorted, new Comparator<VisualCandidate>() {
            @Override
            public int compare(VisualCandidate a, VisualCandidate b) {
                int cmp = Long.compare(a.media.dateModifiedSec, b.media.dateModifiedSec);
                return cmp != 0 ? cmp : Long.compare(a.media.id, b.media.id);
            }
        });

        boolean[] visited = new boolean[sorted.size()];
        List<SimilarCluster> clusters = new ArrayList<>();
        List<VisualCandidate> blurry = new ArrayList<>();
        List<PhotosStorageHygieneEngine.MediaCandidate> actionable = new ArrayList<>();
        long reclaimable = 0L;

        for (int i = 0; i < sorted.size(); i++) {
            if (visited[i]) continue;
            VisualCandidate seed = sorted.get(i);
            visited[i] = true;
            List<VisualCandidate> group = new ArrayList<>();
            group.add(seed);

            for (int j = i + 1; j < sorted.size(); j++) {
                if (visited[j]) continue;
                VisualCandidate next = sorted.get(j);
                long deltaSec = Math.abs(next.media.dateModifiedSec - seed.media.dateModifiedSec);
                if (maxTimeGapSec > 0L && deltaSec > maxTimeGapSec) {
                    break;
                }
                if (hammingDistance(seed.dHash, next.dHash) <= maxHamming) {
                    visited[j] = true;
                    group.add(next);
                }
            }

            if (group.size() >= 2) {
                Collections.sort(group, new Comparator<VisualCandidate>() {
                    @Override
                    public int compare(VisualCandidate a, VisualCandidate b) {
                        int cmp = Double.compare(b.sharpnessVariance, a.sharpnessVariance);
                        if (cmp != 0) return cmp;
                        return Long.compare(b.media.sizeBytes, a.media.sizeBytes);
                    }
                });
                VisualCandidate keeper = group.get(0);
                List<VisualCandidate> rest = group.subList(1, group.size());
                SimilarCluster cluster = new SimilarCluster(keeper, rest);
                clusters.add(cluster);
                for (VisualCandidate r : rest) {
                    actionable.add(r.media);
                    reclaimable += r.media.sizeBytes;
                }
            } else if (seed.sharpnessVariance < blurThreshold || seed.meanLuma < DEFAULT_DARK_LUMA_THRESHOLD) {
                blurry.add(seed);
                actionable.add(seed.media);
                reclaimable += seed.media.sizeBytes;
            }
        }

        PhotosHooks.recordHit("perceptual_similar_blur_scan");
        return new SimilarAuditResult(sorted.size(), clusters, blurry, actionable, reclaimable);
    }

    /**
     * Streams up to {@link #MAX_RECENT_SCAN_ITEMS} recent MediaStore photos on a background thread,
     * decoding downsampled 96px thumbnails with zero permanent RAM retention.
     */
    public static PhotosStorageHygieneEngine.HygieneAuditResult scanMediaStoreSimilarAndBlurry(Context ctx) {
        if (ctx == null || !PhotosSettings.isFeatureActive(PhotosPatchFeature.STORAGE_HYGIENE_CLEANER)) {
            return new PhotosStorageHygieneEngine.HygieneAuditResult(
                    "similar_blurry", 0,
                    Collections.<PhotosStorageHygieneEngine.DuplicateCluster>emptyList(),
                    Collections.<PhotosStorageHygieneEngine.MediaCandidate>emptyList(),
                    0L);
        }
        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) {
            return new PhotosStorageHygieneEngine.HygieneAuditResult(
                    "similar_blurry", 0,
                    Collections.<PhotosStorageHygieneEngine.DuplicateCluster>emptyList(),
                    Collections.<PhotosStorageHygieneEngine.MediaCandidate>emptyList(),
                    0L);
        }

        List<VisualCandidate> analyzed = new ArrayList<>();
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
                MediaStore.Images.Media.SIZE + " > 4096",
                null,
                MediaStore.Images.Media.DATE_MODIFIED + " DESC"
        )) {
            if (c != null) {
                int idCol = c.getColumnIndex(MediaStore.Images.Media._ID);
                int nameCol = c.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME);
                int bucketCol = c.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME);
                int sizeCol = c.getColumnIndex(MediaStore.Images.Media.SIZE);
                int modCol = c.getColumnIndex(MediaStore.Images.Media.DATE_MODIFIED);

                while (c.moveToNext() && analyzed.size() < MAX_RECENT_SCAN_ITEMS) {
                    if (idCol < 0 || sizeCol < 0) break;
                    long id = c.getLong(idCol);
                    long size = c.getLong(sizeCol);
                    String name = nameCol >= 0 ? c.getString(nameCol) : ("IMG_" + id);
                    String folder = bucketCol >= 0 ? c.getString(bucketCol) : "";
                    long mod = modCol >= 0 ? c.getLong(modCol) : 0L;
                    Uri uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id);
                    VisualCandidate vc = analyzeUriThumbnail(cr,
                            new PhotosStorageHygieneEngine.MediaCandidate(id, uri, name, folder, size, mod, 0L, ""));
                    if (vc != null) {
                        analyzed.add(vc);
                    }
                }
            }
        } catch (Throwable e) {
            PhotosLogger.warn("Perceptual similar/blur scan skipped", e);
        }

        SimilarAuditResult res = clusterSimilarAndBlurry(
                analyzed, DEFAULT_MAX_HAMMING, DEFAULT_BURST_WINDOW_SEC, DEFAULT_BLUR_VARIANCE_THRESHOLD);
        lastTopCluster = res.similarClusters.isEmpty() ? null : res.similarClusters.get(0);
        return new PhotosStorageHygieneEngine.HygieneAuditResult(
                "similar_blurry",
                res.totalScanned,
                Collections.<PhotosStorageHygieneEngine.DuplicateCluster>emptyList(),
                res.actionableItems,
                res.reclaimableBytes
        );
    }

    private static VisualCandidate analyzeUriThumbnail(
            ContentResolver cr,
            PhotosStorageHygieneEngine.MediaCandidate media
    ) {
        Bitmap bmp = null;
        Bitmap scaled9x8 = null;
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = cr.openInputStream(media.uri)) {
                if (in == null) return null;
                BitmapFactory.decodeStream(in, null, bounds);
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;

            int sample = 1;
            int minDim = Math.min(bounds.outWidth, bounds.outHeight);
            while ((minDim / (sample * 2)) >= ANALYSIS_TARGET_DIM) {
                sample *= 2;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            try (InputStream in = cr.openInputStream(media.uri)) {
                if (in == null) return null;
                bmp = BitmapFactory.decodeStream(in, null, opts);
            }
            if (bmp == null) return null;

            int w = bmp.getWidth();
            int h = bmp.getHeight();
            int[] pixels = new int[w * h];
            bmp.getPixels(pixels, 0, w, 0, 0, w, h);
            int[] gray = rgbToGray(pixels);
            double sharpness = computeLaplacianVariance(gray, w, h);
            double meanLuma = computeMeanLuma(gray);

            scaled9x8 = Bitmap.createScaledBitmap(bmp, 9, 8, true);
            int[] smallPx = new int[72];
            scaled9x8.getPixels(smallPx, 0, 9, 0, 0, 9, 8);
            long dHash = computeDHash64(rgbToGray(smallPx));

            return new VisualCandidate(media, dHash, sharpness, meanLuma);
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (scaled9x8 != null && scaled9x8 != bmp) {
                scaled9x8.recycle();
            }
            if (bmp != null) {
                bmp.recycle();
            }
        }
    }

    private static int[] rgbToGray(int[] argb) {
        int[] gray = new int[argb.length];
        for (int i = 0; i < argb.length; i++) {
            int px = argb[i];
            int r = (px >> 16) & 0xFF;
            int g = (px >> 8) & 0xFF;
            int b = px & 0xFF;
            gray[i] = (r * 77 + g * 150 + b * 29) >> 8;
        }
        return gray;
    }
}
