import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem;
import app.morphe.extension.shared.patches.toolkit.similarity.Cluster;
import app.morphe.extension.shared.patches.toolkit.similarity.Clustered;
import app.morphe.extension.shared.patches.toolkit.similarity.Hashed;
import app.morphe.extension.shared.patches.toolkit.similarity.ImageSimilarityEngine;
import app.morphe.extension.shared.patches.toolkit.similarity.SimilarityThreshold;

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

    private static MediaItem mediaItem(String key, boolean fav, int w, int h, long size, long ts) {
        return new MediaItem(
                key, "mk_" + key, key + ".jpg", size, size, ts,
                "https://lh3.googleusercontent.com/" + key,
                0L, w, h, 0L, false, fav, false, "image/jpeg", 0.0, 0.0, ""
        );
    }

    public static void main(String[] args) throws Exception {
        Path tmp = Files.createTempDirectory("morphe-gov-sim-test");
        try {
            File assets = Paths.get("extensions/shared/library/src/main/assets").toFile();
            Context ctx = new Context(tmp.toFile(), assets);

            // ImageSimilarityEngine dHash, HARDWARE copy, and clustering
            int[] gradPixels = new int[9 * 8];
            for (int y = 0; y < 8; y++) {
                for (int x = 0; x < 9; x++) {
                    int v = x * 28;
                    gradPixels[y * 9 + x] = Color.rgb(v, v, v);
                }
            }
            Bitmap bmpA = Bitmap.createBitmap(gradPixels, 9, 8, Bitmap.Config.ARGB_8888);
            long hashA = ImageSimilarityEngine.calculateDifferenceHash(bmpA);
            check(hashA == -1L, "Strictly increasing horizontal gradient dHash must set all 64 bits (-1L), got " + hashA);

            Bitmap bmpHw = Bitmap.createBitmap(gradPixels, 9, 8, Bitmap.Config.HARDWARE);
            Long hashHw = ImageSimilarityEngine.calculateDifferenceHash(bmpHw);
            check(hashHw != null && hashHw == hashA, "HARDWARE bitmap copy must yield identical dHash");

            bmpA.recycle();
            check(ImageSimilarityEngine.calculateDifferenceHash(bmpA) == null,
                    "Recycled bitmap must have no hash");
            check(ImageSimilarityEngine.calculateDifferenceHash(null) == null, "No bitmap, no hash");

            check(ImageSimilarityEngine.calculateSimilarity(hashA, hashA) == 1.0,
                    "Identical hashes must have similarity 1.0");
            check(ImageSimilarityEngine.calculateSimilarity(0L, -1L) == 0.0,
                    "Opposite hashes must have similarity 0.0");
            check(ImageSimilarityEngine.calculateSimilarity(0L, 0x3FL) == 1.0 - 6.0 / 64,
                    "Similarity is 1 - hammingDistance / hashBits");

            MediaItem first = mediaItem("first", true, 800, 600, 1000L, 200L);
            MediaItem near = mediaItem("near", false, 4000, 3000, 2000L, 100L);
            MediaItem same = mediaItem("same", false, 1920, 1080, 5000L, 50L);
            MediaItem unique = mediaItem("uniq", false, 1000, 1000, 1000L, 100L);

            List<List<MediaItem>> clusters = ImageSimilarityEngine.clusterSimilarItems(
                    Arrays.asList(
                            new Hashed(first, hashA),
                            new Hashed(near, hashA ^ 1L), // 63/64 bits match
                            new Hashed(same, hashA),
                            new Hashed(unique, 0x0F0F0F0F0F0F0F0FL)),
                    SimilarityThreshold.DEFAULT
            );
            check(clusters.equals(List.of(List.of(first, near, same))),
                    "One group in input order, the unique item left out: " + clusters);
            List<Clustered> labelled = ImageSimilarityEngine.clustersOf(clusters);
            check(labelled.size() == 3 && labelled.get(0).getItem() == first
                            && labelled.get(0).getCluster().role == Cluster.Role.KEPT,
                    "The first item of a group is kept");
            check(labelled.get(1).getItem() == near && labelled.get(2).getItem() == same
                            && labelled.get(1).getCluster().role == Cluster.Role.DUPLICATE
                            && labelled.get(2).getCluster().role == Cluster.Role.DUPLICATE
                            && labelled.get(1).getCluster().id == 1,
                    "The rest of the group are duplicates in group 1");
            check(ImageSimilarityEngine.clusterSimilarItems(
                            Arrays.asList(new Hashed(same, 0L), new Hashed(first, -1L)),
                            SimilarityThreshold.parse("0")).size() == 1,
                    "A threshold of 0 groups everything, as in GPTK");
        } finally {
            Files.walk(tmp).sorted((a, b) -> b.compareTo(a)).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (Exception ignored) {}
            });
        }
        System.out.println("Passed " + checks + " governor & similarity checks.");
    }
}
