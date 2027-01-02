package app.morphe.extension.shared.patches.toolkit.similarity;

import android.graphics.Bitmap;
import android.util.LruCache;
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Scalable duplicate & near-duplicate finder up to 50,000 items.
 * Caches compact 64-bit dHashes (instead of bitmaps), processes batches in 32-item
 * chunks with progress & cancellation, and supports instant Keep-rule re-ranking
 * and persistent scan state across dialog closes.
 */
public final class DuplicateFinder {
    public static final int DEFAULT_COMPARE_LIMIT = 5_000;
    public static final int MIN_COMPARE_LIMIT = 100;
    public static final int MAX_COMPARE_LIMIT = 50_000;
    public static final int CHUNK_SIZE = 32;

    public enum KeepRule {
        BEST_QUALITY("Best quality"),
        OLDEST("Oldest"),
        NEWEST("Newest"),
        LARGEST("Largest file"),
        SMALLEST("Smallest file");

        public final String label;

        KeepRule(String label) {
            this.label = label;
        }
    }

    public interface ThumbnailFetcher {
        Bitmap fetch(MediaItem item);
    }

    public interface ProgressCallback {
        void onProgress(int hashedCount, int totalCount);
    }

    public interface CancelSignal {
        boolean isCancelled();
    }

    public static final class ScanState {
        public final int accountId;
        public final float threshold;
        public final int compareLimit;
        public final KeepRule keepRule;
        public final List<List<MediaItem>> clusters;
        public final long scannedAtMs;

        public ScanState(int accountId, float threshold, int compareLimit,
                         KeepRule keepRule, List<List<MediaItem>> clusters, long scannedAtMs) {
            this.accountId = accountId;
            this.threshold = threshold;
            this.compareLimit = compareLimit;
            this.keepRule = keepRule != null ? keepRule : KeepRule.BEST_QUALITY;
            this.clusters = clusters != null ? clusters : Collections.emptyList();
            this.scannedAtMs = scannedAtMs;
        }
    }

    private static final LruCache<String, Long> DHASH_CACHE = new LruCache<>(MAX_COMPARE_LIMIT);
    private static volatile ScanState lastScanState;

    private DuplicateFinder() {}

    public static int clampCompareLimit(int requested) {
        if (requested <= 0) return DEFAULT_COMPARE_LIMIT;
        return Math.max(MIN_COMPARE_LIMIT, Math.min(MAX_COMPARE_LIMIT, requested));
    }

    public static ScanState getLastScanState() {
        return lastScanState;
    }

    public static void setLastScanState(ScanState state) {
        lastScanState = state;
    }

    public static void clearStateAndCache() {
        lastScanState = null;
        DHASH_CACHE.evictAll();
    }

    public static int getCachedHashCount() {
        return DHASH_CACHE.size();
    }

    private static String cacheKey(MediaItem item) {
        if (item == null) return "";
        if (item.dedupKey != null && !item.dedupKey.isEmpty()) {
            return "d:" + item.dedupKey;
        }
        return item.remoteUrl != null ? "u:" + item.remoteUrl : "f:" + item.filename;
    }

    /**
     * Scans up to {@link #clampCompareLimit(int)} items in 32-item chunks, caches 64-bit
     * dHashes in {@link #DHASH_CACHE}, clusters matches, and ranks clusters by {@code keepRule}.
     */
    public static List<List<MediaItem>> scanAndCluster(
            List<MediaItem> items,
            int compareLimit,
            float threshold,
            KeepRule keepRule,
            ThumbnailFetcher fetcher,
            ProgressCallback progressCb,
            CancelSignal cancelSignal) {
        if (items == null || items.isEmpty() || threshold <= 0f) {
            return Collections.emptyList();
        }
        int limit = Math.min(items.size(), clampCompareLimit(compareLimit));
        List<MediaItem> candidates = new ArrayList<>(items.subList(0, limit));

        List<MediaItem> uncached = new ArrayList<>();
        int preHashed = 0;
        for (MediaItem it : candidates) {
            if (it.perceptualHash != 0L) {
                DHASH_CACHE.put(cacheKey(it), it.perceptualHash);
                preHashed++;
                continue;
            }
            Long cached = DHASH_CACHE.get(cacheKey(it));
            if (cached != null && cached != 0L) {
                it.perceptualHash = cached;
                preHashed++;
            } else {
                uncached.add(it);
            }
        }

        if (progressCb != null) {
            progressCb.onProgress(preHashed, candidates.size());
        }

        if (!uncached.isEmpty() && fetcher != null) {
            int threads = Math.min(4, Math.max(2, Runtime.getRuntime().availableProcessors()));
            ExecutorService pool = Executors.newFixedThreadPool(threads);
            AtomicInteger doneCount = new AtomicInteger(preHashed);
            try {
                for (int start = 0; start < uncached.size(); start += CHUNK_SIZE) {
                    if (cancelSignal != null && cancelSignal.isCancelled()) break;
                    int end = Math.min(uncached.size(), start + CHUNK_SIZE);
                    CountDownLatch chunkLatch = new CountDownLatch(end - start);
                    for (int i = start; i < end; i++) {
                        final MediaItem item = uncached.get(i);
                        pool.execute(() -> {
                            try {
                                if (cancelSignal != null && cancelSignal.isCancelled()) return;
                                Bitmap bm = fetcher.fetch(item);
                                if (bm != null) {
                                    long hash = ImageSimilarityEngine.calculateDifferenceHash(bm, 8);
                                    if (hash != 0L) {
                                        item.perceptualHash = hash;
                                        DHASH_CACHE.put(cacheKey(item), hash);
                                    }
                                }
                            } catch (Throwable ignored) {
                            } finally {
                                doneCount.incrementAndGet();
                                chunkLatch.countDown();
                            }
                        });
                    }
                    try {
                        chunkLatch.await(30, TimeUnit.SECONDS);
                    } catch (InterruptedException ignored) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                    if (progressCb != null && (cancelSignal == null || !cancelSignal.isCancelled())) {
                        progressCb.onProgress(Math.min(candidates.size(), doneCount.get()), candidates.size());
                    }
                }
            } finally {
                pool.shutdownNow();
            }
        }

        if (cancelSignal != null && cancelSignal.isCancelled()) {
            return Collections.emptyList();
        }

        List<List<MediaItem>> clusters = clusterByHamming(candidates, threshold);
        applyKeepRule(clusters, keepRule);
        return clusters;
    }

    /**
     * Fast sub-quadratic duplicate clustering for up to 50,000 64-bit dHashes.
     * Uses exact Multi-Index Hashing (pigeonhole slices + Union-Find) when {@code maxDist <= 7},
     * and compact leader clustering for looser thresholds.
     */
    public static List<List<MediaItem>> clusterByHamming(List<MediaItem> candidates, float threshold) {
        if (candidates == null || candidates.isEmpty() || threshold <= 0f) {
            return Collections.emptyList();
        }
        List<MediaItem> valid = new ArrayList<>(candidates.size());
        for (MediaItem it : candidates) {
            it.clusterId = 0;
            it.isDuplicate = false;
            if (it.perceptualHash != 0L) {
                valid.add(it);
            }
        }
        int n = valid.size();
        if (n < 2) return Collections.emptyList();

        int maxDist = Math.max(0, Math.min(64, (int) Math.floor((1.0f - threshold) * 64.0f + 1e-4f)));
        long[] hashes = new long[n];
        for (int i = 0; i < n; i++) {
            hashes[i] = valid.get(i).perceptualHash;
        }

        List<List<MediaItem>> rawClusters;
        if (maxDist <= 7) {
            int slices = maxDist <= 3 ? 4 : 8;
            int shiftStep = 64 / slices;
            int mask = (1 << shiftStep) - 1;
            int[] parent = new int[n];
            for (int i = 0; i < n; i++) parent[i] = i;

            for (int s = 0; s < slices; s++) {
                int shift = s * shiftStep;
                Map<Integer, List<Integer>> buckets = new LinkedHashMap<>();
                for (int i = 0; i < n; i++) {
                    int key = (int) ((hashes[i] >>> shift) & mask);
                    buckets.computeIfAbsent(key, k -> new ArrayList<>()).add(i);
                }
                for (List<Integer> bucket : buckets.values()) {
                    int bs = bucket.size();
                    if (bs < 2) continue;
                    for (int a = 0; a < bs; a++) {
                        int idxA = bucket.get(a);
                        long ha = hashes[idxA];
                        for (int b = a + 1; b < bs; b++) {
                            int idxB = bucket.get(b);
                            if (Long.bitCount(ha ^ hashes[idxB]) <= maxDist) {
                                union(parent, idxA, idxB);
                            }
                        }
                    }
                }
            }
            Map<Integer, List<MediaItem>> grouped = new LinkedHashMap<>();
            for (int i = 0; i < n; i++) {
                int root = find(parent, i);
                grouped.computeIfAbsent(root, k -> new ArrayList<>()).add(valid.get(i));
            }
            rawClusters = new ArrayList<>();
            for (List<MediaItem> g : grouped.values()) {
                if (g.size() > 1) rawClusters.add(g);
            }
        } else {
            // Looser thresholds (>7 bit flips): maintain cluster leader hashes so comparison stays fast.
            List<Long> leaders = new ArrayList<>();
            rawClusters = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                long h = hashes[i];
                int bestCluster = -1;
                int bestDist = maxDist + 1;
                for (int c = 0; c < leaders.size(); c++) {
                    int d = Long.bitCount(h ^ leaders.get(c));
                    if (d <= maxDist && d < bestDist) {
                        bestDist = d;
                        bestCluster = c;
                        if (d == 0) break;
                    }
                }
                if (bestCluster >= 0) {
                    rawClusters.get(bestCluster).add(valid.get(i));
                } else {
                    leaders.add(h);
                    List<MediaItem> cl = new ArrayList<>();
                    cl.add(valid.get(i));
                    rawClusters.add(cl);
                }
            }
            rawClusters.removeIf(cl -> cl.size() <= 1);
        }
        return rawClusters;
    }

    /**
     * Re-ranks existing duplicate clusters under a new {@link KeepRule} without rescanning.
     * Index 0 in each cluster becomes the kept item ({@code isDuplicate = false}); indices 1..N are marked duplicates
     * unless they share its dedup key.
     */
    public static List<MediaItem> applyKeepRule(List<List<MediaItem>> clusters, KeepRule rule) {
        List<MediaItem> flattened = new ArrayList<>();
        if (clusters == null || clusters.isEmpty()) return flattened;
        KeepRule activeRule = rule != null ? rule : KeepRule.BEST_QUALITY;
        Comparator<MediaItem> cmp = comparatorFor(activeRule);
        int cid = 1;
        for (List<MediaItem> cluster : clusters) {
            if (cluster == null || cluster.size() <= 1) continue;
            cluster.sort(cmp);
            for (int i = 0; i < cluster.size(); i++) {
                MediaItem it = cluster.get(i);
                it.clusterId = cid;
                // Photos trashes by dedup key, so a row sharing the kept item's key would take it along.
                it.isDuplicate = i > 0 && !sharesDedupKey(it, cluster.get(0));
                flattened.add(it);
            }
            cid++;
        }
        return flattened;
    }

    static boolean sharesDedupKey(MediaItem a, MediaItem b) {
        return a.dedupKey != null && !a.dedupKey.isEmpty() && a.dedupKey.equals(b.dedupKey);
    }

    private static Comparator<MediaItem> comparatorFor(KeepRule rule) {
        switch (rule) {
            case OLDEST:
                return (a, b) -> {
                    int tsCmp = compareTimestampsAscending(a.captureTimestamp, b.captureTimestamp);
                    return tsCmp != 0 ? tsCmp : ImageSimilarityEngine.compareQuality(a, b);
                };
            case NEWEST:
                return (a, b) -> {
                    int tsCmp = Long.compare(b.captureTimestamp, a.captureTimestamp);
                    return tsCmp != 0 ? tsCmp : ImageSimilarityEngine.compareQuality(a, b);
                };
            case LARGEST:
                return (a, b) -> {
                    long sa = a.sizeBytes > 0L ? a.sizeBytes : a.quotaBytes;
                    long sb = b.sizeBytes > 0L ? b.sizeBytes : b.quotaBytes;
                    int szCmp = Long.compare(sb, sa);
                    return szCmp != 0 ? szCmp : ImageSimilarityEngine.compareQuality(a, b);
                };
            case SMALLEST:
                return (a, b) -> {
                    long sa = a.sizeBytes > 0L ? a.sizeBytes : a.quotaBytes;
                    long sb = b.sizeBytes > 0L ? b.sizeBytes : b.quotaBytes;
                    if (sa <= 0L && sb > 0L) return 1;
                    if (sb <= 0L && sa > 0L) return -1;
                    int szCmp = Long.compare(sa, sb);
                    return szCmp != 0 ? szCmp : ImageSimilarityEngine.compareQuality(a, b);
                };
            case BEST_QUALITY:
            default:
                return ImageSimilarityEngine::compareQuality;
        }
    }

    private static int compareTimestampsAscending(long a, long b) {
        if (a <= 0L && b <= 0L) return 0;
        if (a <= 0L) return 1;
        if (b <= 0L) return -1;
        return Long.compare(a, b);
    }

    private static int find(int[] parent, int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    private static void union(int[] parent, int a, int b) {
        int ra = find(parent, a);
        int rb = find(parent, b);
        if (ra != rb) {
            if (ra < rb) parent[rb] = ra;
            else parent[ra] = rb;
        }
    }
}
