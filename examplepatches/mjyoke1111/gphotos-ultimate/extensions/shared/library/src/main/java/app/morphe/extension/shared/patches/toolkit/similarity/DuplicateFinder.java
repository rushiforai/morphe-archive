package app.morphe.extension.shared.patches.toolkit.similarity;

import android.graphics.Bitmap;
import android.util.LruCache;

import java.util.ArrayList;
import java.util.Collection;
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

import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem;

/** Scalable duplicate & near-duplicate finder up to 50,000 items via cached 64-bit dHashes. */
public final class DuplicateFinder {
    public static final int DEFAULT_COMPARE_LIMIT = 5_000;
    public static final int MIN_COMPARE_LIMIT = 100;
    public static final int MAX_COMPARE_LIMIT = 50_000;
    public static final int CHUNK_SIZE = 32;

    public enum KeepRule {
        BEST_QUALITY("Best quality"), OLDEST("Oldest"), NEWEST("Newest"),
        LARGEST("Largest file"), SMALLEST("Smallest file");
        public final String label;
        KeepRule(String label) { this.label = label; }
    }

    public interface ThumbnailFetcher { Bitmap fetch(MediaItem item); }
    public interface ProgressCallback { void onProgress(int hashedCount, int totalCount); }
    public interface CancelSignal { boolean isCancelled(); }

    public static final class ScanState {
        public final int accountId;
        public final float threshold;
        public final int compareLimit;
        public final KeepRule keepRule;
        public final List<List<MediaItem>> clusters;
        public final long scannedAtMs;

        public ScanState(int accountId, float threshold, int compareLimit, KeepRule keepRule,
                         List<List<MediaItem>> clusters, long scannedAtMs) {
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

    public static int clampCompareLimit(int req) {
        return req <= 0 ? DEFAULT_COMPARE_LIMIT : Math.max(MIN_COMPARE_LIMIT, Math.min(MAX_COMPARE_LIMIT, req));
    }

    public static ScanState getLastScanState() { return lastScanState; }
    public static void setLastScanState(ScanState state) { lastScanState = state; }
    public static void clearStateAndCache() { lastScanState = null; DHASH_CACHE.evictAll(); }
    public static int getCachedHashCount() { return DHASH_CACHE.size(); }

    private static String cacheKey(MediaItem item) {
        if (item == null) return "";
        if (item.dedupKey != null && !item.dedupKey.isEmpty()) return "d:" + item.dedupKey;
        return item.remoteUrl != null ? "u:" + item.remoteUrl : "f:" + item.filename;
    }

    public static List<List<MediaItem>> scanAndCluster(
            List<MediaItem> items, int compareLimit, float threshold, KeepRule keepRule,
            ThumbnailFetcher fetcher, ProgressCallback progressCb, CancelSignal cancelSignal) {
        if (items == null || items.isEmpty() || threshold <= 0f) return Collections.emptyList();
        int limit = Math.min(items.size(), clampCompareLimit(compareLimit));
        List<MediaItem> candidates = new ArrayList<>(items.subList(0, limit));
        List<MediaItem> uncached = new ArrayList<>();
        int preHashed = 0;

        for (MediaItem it : candidates) {
            if (it.perceptualHash != 0L) {
                DHASH_CACHE.put(cacheKey(it), it.perceptualHash);
                preHashed++;
            } else {
                Long cached = DHASH_CACHE.get(cacheKey(it));
                if (cached != null && cached != 0L) {
                    it.perceptualHash = cached;
                    preHashed++;
                } else {
                    uncached.add(it);
                }
            }
        }
        if (progressCb != null) progressCb.onProgress(preHashed, candidates.size());

        if (!uncached.isEmpty() && fetcher != null) {
            int threads = Math.min(4, Math.max(2, Runtime.getRuntime().availableProcessors()));
            ExecutorService pool = Executors.newFixedThreadPool(threads);
            AtomicInteger doneCount = new AtomicInteger(preHashed);
            try {
                for (int start = 0; start < uncached.size(); start += CHUNK_SIZE) {
                    if (cancelSignal != null && cancelSignal.isCancelled()) break;
                    int end = Math.min(uncached.size(), start + CHUNK_SIZE);
                    CountDownLatch latch = new CountDownLatch(end - start);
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
                                latch.countDown();
                            }
                        });
                    }
                    try {
                        latch.await(30, TimeUnit.SECONDS);
                    } catch (InterruptedException ignored) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                    if (progressCb != null && (cancelSignal == null || !cancelSignal.isCancelled())) {
                        progressCb.onProgress(Math.min(candidates.size(), doneCount.get()), candidates.size());
                    }
                }
            } finally { pool.shutdownNow(); }
        }
        if (cancelSignal != null && cancelSignal.isCancelled()) return Collections.emptyList();

        List<List<MediaItem>> clusters = clusterByHamming(candidates, threshold);
        applyKeepRule(clusters, keepRule);
        return clusters;
    }

    private static <T> void putBucket(Map<Integer, List<T>> map, int key, T val) {
        List<T> list = map.get(key);
        if (list == null) { list = new ArrayList<>(); map.put(key, list); }
        list.add(val);
    }

    private static <T> List<List<T>> nonSingletons(Collection<List<T>> groups) {
        List<List<T>> out = new ArrayList<>();
        for (List<T> g : groups) if (g.size() > 1) out.add(g);
        return out;
    }

    public static List<List<MediaItem>> clusterByHamming(List<MediaItem> candidates, float threshold) {
        if (candidates == null || candidates.isEmpty() || threshold <= 0f) return Collections.emptyList();
        List<MediaItem> valid = new ArrayList<>(candidates.size());
        for (MediaItem it : candidates) {
            it.clusterId = 0;
            it.isDuplicate = false;
            if (it.perceptualHash != 0L) valid.add(it);
        }
        int n = valid.size();
        if (n < 2) return Collections.emptyList();

        int maxDist = Math.max(0, Math.min(64, (int) Math.floor((1.0f - threshold) * 64.0f + 1e-4f)));
        long[] hashes = new long[n];
        for (int i = 0; i < n; i++) hashes[i] = valid.get(i).perceptualHash;

        if (maxDist <= 7) {
            int slices = maxDist <= 3 ? 4 : 8;
            int shiftStep = 64 / slices;
            int mask = (1 << shiftStep) - 1;
            int[] parent = new int[n];
            for (int i = 0; i < n; i++) parent[i] = i;

            for (int s = 0; s < slices; s++) {
                int shift = s * shiftStep;
                Map<Integer, List<Integer>> buckets = new LinkedHashMap<>();
                for (int i = 0; i < n; i++) putBucket(buckets, (int) ((hashes[i] >>> shift) & mask), i);
                for (List<Integer> bucket : buckets.values()) {
                    for (int a = 0; a < bucket.size(); a++) {
                        int ia = bucket.get(a);
                        long ha = hashes[ia];
                        for (int b = a + 1; b < bucket.size(); b++) {
                            int ib = bucket.get(b);
                            if (Long.bitCount(ha ^ hashes[ib]) <= maxDist) union(parent, ia, ib);
                        }
                    }
                }
            }
            Map<Integer, List<MediaItem>> grouped = new LinkedHashMap<>();
            for (int i = 0; i < n; i++) putBucket(grouped, find(parent, i), valid.get(i));
            return nonSingletons(grouped.values());
        }

        List<Long> leaders = new ArrayList<>();
        List<List<MediaItem>> rawClusters = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            long h = hashes[i];
            int bestC = -1, bestD = maxDist + 1;
            for (int c = 0; c < leaders.size(); c++) {
                int d = Long.bitCount(h ^ leaders.get(c));
                if (d <= maxDist && d < bestD) { bestD = d; bestC = c; if (d == 0) break; }
            }
            if (bestC >= 0) {
                rawClusters.get(bestC).add(valid.get(i));
            } else {
                leaders.add(h);
                List<MediaItem> cl = new ArrayList<>();
                cl.add(valid.get(i));
                rawClusters.add(cl);
            }
        }
        return nonSingletons(rawClusters);
    }

    public static List<MediaItem> applyKeepRule(List<List<MediaItem>> clusters, KeepRule rule) {
        List<MediaItem> flattened = new ArrayList<>();
        if (clusters == null || clusters.isEmpty()) return flattened;
        Comparator<MediaItem> cmp = comparatorFor(rule != null ? rule : KeepRule.BEST_QUALITY);
        int cid = 1;
        for (List<MediaItem> cluster : clusters) {
            if (cluster == null || cluster.size() <= 1) continue;
            Collections.sort(cluster, cmp);
            for (int i = 0; i < cluster.size(); i++) {
                MediaItem it = cluster.get(i);
                it.clusterId = cid;
                it.isDuplicate = (i > 0);
                flattened.add(it);
            }
            cid++;
        }
        return flattened;
    }

    private static Comparator<MediaItem> comparatorFor(KeepRule rule) {
        return (a, b) -> {
            int primary = 0;
            long sa = a.sizeBytes > 0L ? a.sizeBytes : a.quotaBytes;
            long sb = b.sizeBytes > 0L ? b.sizeBytes : b.quotaBytes;
            switch (rule) {
                case OLDEST:
                    if (a.captureTimestamp <= 0L && b.captureTimestamp > 0L) primary = 1;
                    else if (b.captureTimestamp <= 0L && a.captureTimestamp > 0L) primary = -1;
                    else if (a.captureTimestamp > 0L) primary = Long.compare(a.captureTimestamp, b.captureTimestamp);
                    break;
                case NEWEST:
                    primary = Long.compare(b.captureTimestamp, a.captureTimestamp);
                    break;
                case LARGEST:
                    primary = Long.compare(sb, sa);
                    break;
                case SMALLEST:
                    if (sa <= 0L && sb > 0L) primary = 1;
                    else if (sb <= 0L && sa > 0L) primary = -1;
                    else primary = Long.compare(sa, sb);
                    break;
                case BEST_QUALITY:
                default:
                    break;
            }
            return primary != 0 ? primary : ImageSimilarityEngine.compareQuality(a, b);
        };
    }

    private static int find(int[] p, int x) {
        while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; }
        return x;
    }

    private static void union(int[] p, int a, int b) {
        int ra = find(p, a), rb = find(p, b);
        if (ra != rb) { if (ra < rb) p[rb] = ra; else p[ra] = rb; }
    }
}
