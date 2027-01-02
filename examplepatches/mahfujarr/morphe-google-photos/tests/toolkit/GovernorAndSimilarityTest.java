import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.BatteryManager;
import android.os.PowerManager;
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem;
import app.morphe.extension.shared.patches.toolkit.ThermalGovernor;
import app.morphe.extension.shared.patches.toolkit.similarity.DuplicateFinder;
import app.morphe.extension.shared.patches.toolkit.similarity.ImageSimilarityEngine;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

public final class GovernorAndSimilarityTest {
    private static int checks = 0;

    private static void check(boolean ok, String msg) {
        checks++;
        if (!ok) throw new AssertionError(msg);
    }

    private static MediaItem mediaItem(String key, boolean fav, int w, int h, long size, long ts, long hash) {
        MediaItem it = new MediaItem(
                key, "mk_" + key, key + ".jpg", size, size, ts,
                "https://lh3.googleusercontent.com/" + key,
                0L, w, h, 0L, false, fav, false, "image/jpeg", 0.0, 0.0, ""
        );
        it.perceptualHash = hash;
        return it;
    }

    public static void main(String[] args) throws Exception {
        Path tmp = Files.createTempDirectory("morphe-gov-sim-test");
        try {
            File assets = Paths.get("extensions/shared/library/src/main/assets").toFile();
            Context ctx = new Context(tmp.toFile(), assets);

            // 1. ThermalGovernor battery temperature & OS thermal status scaling
            ThermalGovernor gov = new ThermalGovernor(5);
            check(gov.getTargetConcurrency() == 5, "Initial targetConcurrency must equal maxWorkers");

            ctx.mockStickyBatteryIntent = new Intent().putExtra(BatteryManager.EXTRA_TEMPERATURE, 440); // 44.0 C -> Hot (tier 3)
            gov.update(ctx);
            check(gov.getTargetConcurrency() == 2 && "Hot".equals(gov.getStateLabel()) && gov.getPacingDelayMs() == 200,
                    "44C battery must throttle to Hot (2 workers, 200ms), got " + gov.getTargetConcurrency() + " " + gov.getStateLabel());

            // Rate limiter prevents immediate re-sample within 1500ms
            ctx.mockStickyBatteryIntent = new Intent().putExtra(BatteryManager.EXTRA_TEMPERATURE, 300);
            gov.update(ctx);
            check(gov.getTargetConcurrency() == 2, "Rate limiter must ignore updates within 1.5s");

            // Fresh governor tests Critical OS thermal status + slot acquire/release/cancel
            ThermalGovernor gov2 = new ThermalGovernor(5);
            ctx.getPowerManager().mockThermalStatus = PowerManager.THERMAL_STATUS_CRITICAL;
            ctx.mockStickyBatteryIntent = new Intent().putExtra(BatteryManager.EXTRA_TEMPERATURE, 350);
            gov2.update(ctx);
            check(gov2.getTargetConcurrency() == 1 && "Critical".equals(gov2.getStateLabel()) && gov2.getPacingDelayMs() == 500,
                    "THERMAL_STATUS_CRITICAL must throttle to 1 worker / Critical");

            boolean[] cancelled = new boolean[]{false};
            check(gov2.acquireSlot(cancelled) && gov2.getActiveRunningCount() == 1, "acquireSlot must succeed");
            cancelled[0] = true;
            check(!gov2.acquireSlot(cancelled), "acquireSlot must return false when cancelled");
            gov2.releaseSlot();
            check(gov2.getActiveRunningCount() == 0, "releaseSlot must decrement active count");

            // 2. ImageSimilarityEngine dHash, HARDWARE copy, quality ranking, and clustering
            int[] gradPixels = new int[9 * 8];
            for (int y = 0; y < 8; y++) {
                for (int x = 0; x < 9; x++) {
                    int v = x * 28;
                    gradPixels[y * 9 + x] = Color.rgb(v, v, v);
                }
            }
            Bitmap bmpA = Bitmap.createBitmap(gradPixels, 9, 8, Bitmap.Config.ARGB_8888);
            long hashA = ImageSimilarityEngine.calculateDifferenceHash(bmpA, 8);
            check(hashA == -1L, "Strictly increasing horizontal gradient dHash must set all 64 bits (-1L), got " + hashA);

            Bitmap bmpHw = Bitmap.createBitmap(gradPixels, 9, 8, Bitmap.Config.HARDWARE);
            long hashHw = ImageSimilarityEngine.calculateDifferenceHash(bmpHw, 8);
            check(hashHw == hashA, "HARDWARE bitmap copy must yield identical dHash");

            bmpA.recycle();
            check(ImageSimilarityEngine.calculateDifferenceHash(bmpA, 8) == 0L,
                    "Recycled bitmap must return 0L hash");

            check(ImageSimilarityEngine.calculateSimilarity(hashA, hashA, 8) == 1.0f,
                    "Identical hashes must have similarity 1.0");
            check(ImageSimilarityEngine.calculateSimilarity(0L, -1L, 8) == 0.0f,
                    "Opposite hashes must have similarity 0.0");

            MediaItem bestFav = mediaItem("fav", true, 800, 600, 1000L, 200L, hashA);
            MediaItem hiRes = mediaItem("hires", false, 4000, 3000, 2000L, 100L, hashA ^ 1L); // 63/64 bits match
            MediaItem loRes = mediaItem("lores", false, 1920, 1080, 5000L, 50L, hashA);
            MediaItem unique = mediaItem("uniq", false, 1000, 1000, 1000L, 100L, 0x0F0F0F0F0F0F0F0FL);

            List<List<MediaItem>> clusters = ImageSimilarityEngine.clusterSimilarItems(
                    Arrays.asList(loRes, hiRes, bestFav, unique), 0.90f, 8
            );
            check(clusters.size() == 1 && clusters.get(0).size() == 3,
                    "Expected 1 duplicate cluster of size 3, got " + clusters.size());
            check(clusters.get(0).get(0) == bestFav && !bestFav.isDuplicate,
                    "Favorite item must win quality ranking as non-duplicate original");
            check(clusters.get(0).get(1) == hiRes && hiRes.isDuplicate && loRes.isDuplicate,
                    "Higher-resolution item must rank ahead of lower-res, and both marked isDuplicate");
            check(unique.clusterId == 0 && !unique.isDuplicate,
                    "Singleton unique item must not be grouped into a cluster");

            // 3. DuplicateFinder scalable 64-bit dHash caching, 32-item chunked scanning, 5k+ MIH clustering & live Keep rules
            DuplicateFinder.clearStateAndCache();
            check(DuplicateFinder.clampCompareLimit(50) == 100
                            && DuplicateFinder.clampCompareLimit(0) == DuplicateFinder.DEFAULT_COMPARE_LIMIT
                            && DuplicateFinder.clampCompareLimit(100_000) == 50_000,
                    "Compare limit must clamp cleanly between 100 and 50000");

            // Chunked scan (>32 items) populates dHash cache and skips redundant fetches on rescan
            java.util.List<MediaItem> chunked = new java.util.ArrayList<>();
            for (int i = 0; i < 40; i++) {
                MediaItem it = mediaItem("c_" + i, false, 1000 + i * 10, 1000, 10_000L + (40 - i) * 100L, 1_000_000L + i * 1000L, 0L);
                chunked.add(it);
            }
            java.util.concurrent.atomic.AtomicInteger fetchCalls = new java.util.concurrent.atomic.AtomicInteger();
            java.util.List<Integer> progressCounts = new java.util.ArrayList<>();
            List<List<MediaItem>> chunkClusters = DuplicateFinder.scanAndCluster(
                    chunked,
                    100,
                    0.90f,
                    DuplicateFinder.KeepRule.BEST_QUALITY,
                    it -> {
                        fetchCalls.incrementAndGet();
                        return Bitmap.createBitmap(gradPixels, 9, 8, Bitmap.Config.ARGB_8888);
                    },
                    (done, total) -> progressCounts.add(done),
                    () -> false
            );
            check(fetchCalls.get() == 40 && DuplicateFinder.getCachedHashCount() == 40
                            && progressCounts.size() >= 2 && chunkClusters.size() == 1 && chunkClusters.get(0).size() == 40,
                    "First scan must hash all 40 items in chunks and cache 40 compact dHashes");

            // Re-scanning with fresh unhashed MediaItem instances reuses DHASH_CACHE with 0 fetches
            java.util.List<MediaItem> secondPass = new java.util.ArrayList<>();
            for (int i = 0; i < 40; i++) {
                secondPass.add(mediaItem("c_" + i, false, 1000 + i * 10, 1000, 10_000L + (40 - i) * 100L, 1_000_000L + i * 1000L, 0L));
            }
            int prevFetches = fetchCalls.get();
            DuplicateFinder.scanAndCluster(
                    secondPass, 100, 0.90f, DuplicateFinder.KeepRule.BEST_QUALITY,
                    it -> { fetchCalls.incrementAndGet(); return null; },
                    null, () -> false);
            check(fetchCalls.get() == prevFetches, "Cached 64-bit dHashes must eliminate duplicate thumbnail fetches");

            // Live Keep rule switching without rescanning
            List<MediaItem> oldestFlat = DuplicateFinder.applyKeepRule(chunkClusters, DuplicateFinder.KeepRule.OLDEST);
            check("c_0".equals(oldestFlat.get(0).dedupKey) && !oldestFlat.get(0).isDuplicate && oldestFlat.get(1).isDuplicate,
                    "KeepRule.OLDEST must keep c_0 without rescanning");
            List<MediaItem> newestFlat = DuplicateFinder.applyKeepRule(chunkClusters, DuplicateFinder.KeepRule.NEWEST);
            check("c_39".equals(newestFlat.get(0).dedupKey) && !newestFlat.get(0).isDuplicate,
                    "KeepRule.NEWEST must keep c_39 without rescanning");
            List<MediaItem> largestFlat = DuplicateFinder.applyKeepRule(chunkClusters, DuplicateFinder.KeepRule.LARGEST);
            check("c_0".equals(largestFlat.get(0).dedupKey),
                    "KeepRule.LARGEST must keep c_0");
            List<MediaItem> smallestFlat = DuplicateFinder.applyKeepRule(chunkClusters, DuplicateFinder.KeepRule.SMALLEST);
            check("c_39".equals(smallestFlat.get(0).dedupKey),
                    "KeepRule.SMALLEST must keep c_39");

            // Trash goes by dedup key: a row with the kept item's key must never be marked for it
            List<MediaItem> sameKey = new java.util.ArrayList<>(List.of(
                    mediaItem("shared", false, 4000, 3000, 9_000L, 1L, 7L),
                    mediaItem("shared", false, 400, 300, 900L, 2L, 7L),
                    mediaItem("other", false, 200, 100, 90L, 3L, 7L)));
            List<List<MediaItem>> sameKeyClusters = new java.util.ArrayList<>(List.of(sameKey));
            for (MediaItem it : DuplicateFinder.applyKeepRule(sameKeyClusters, DuplicateFinder.KeepRule.BEST_QUALITY)) {
                check(it.isDuplicate == "other".equals(it.dedupKey),
                        "Only an item with its own dedup key may be marked duplicate: " + it.dedupKey);
            }

            // 10,000-item scalable clustering smoke check (unique hashes + injected duplicate pair)
            java.util.List<MediaItem> scaleItems = new java.util.ArrayList<>(10_000);
            for (int i = 0; i < 9_998; i++) {
                long spreadHash = ((long) (i + 1) * 0x9E3779B97F4A7C15L);
                if (spreadHash == 0L) spreadHash = 123456789L;
                scaleItems.add(mediaItem("s_" + i, false, 1000, 1000, 1000L, i + 1L, spreadHash));
            }
            scaleItems.add(mediaItem("dup_a", false, 4000, 3000, 5000L, 100L, 0x123456789ABCDEF0L));
            scaleItems.add(mediaItem("dup_b", false, 1200, 900, 2000L, 100L, 0x123456789ABCDEF1L));
            long tStart = System.currentTimeMillis();
            List<List<MediaItem>> scaleClusters = DuplicateFinder.clusterByHamming(scaleItems, 0.90f);
            long elapsedMs = System.currentTimeMillis() - tStart;
            check(scaleClusters.size() == 1 && scaleClusters.get(0).size() == 2 && elapsedMs < 3000L,
                    "10k MIH clustering should quickly isolate exact near-duplicate pair, elapsed=" + elapsedMs + "ms");

            DuplicateFinder.clearStateAndCache();
        } finally {
            Files.walk(tmp).sorted((a, b) -> b.compareTo(a)).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (Exception ignored) {}
            });
        }
        System.out.println("Passed " + checks + " governor & similarity checks.");
    }
}
