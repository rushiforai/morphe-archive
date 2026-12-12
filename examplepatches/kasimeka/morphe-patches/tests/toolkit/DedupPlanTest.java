import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem;
import app.morphe.extension.shared.patches.toolkit.dedup.DedupPlan;
import app.morphe.extension.shared.patches.toolkit.similarity.Cluster;
import app.morphe.extension.shared.patches.toolkit.similarity.Clustered;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class DedupPlanTest {
    private static int checks;

    private static void check(boolean ok, String m) {
        checks++;
        if (!ok) throw new AssertionError(m);
    }

    private static MediaItem item(String key, long quota) {
        return new MediaItem(key, "m-" + key, key + ".jpg", quota, quota, 0L, "", 0L, 0, 0, 0L,
                false, false, false, "image/jpeg", 0.0, 0.0, "");
    }

    private static Clustered kept(MediaItem item, int group) {
        return new Clustered(item, new Cluster(group, Cluster.Role.KEPT));
    }

    private static Clustered dup(MediaItem item, int group) {
        return new Clustered(item, new Cluster(group, Cluster.Role.DUPLICATE));
    }

    private static Set<String> keys(String... keys) {
        return new HashSet<>(Arrays.asList(keys));
    }

    public static void main(String[] args) {
        MediaItem best1 = item("best1", 5L), a = item("a", 3L), b = item("b", 2L);
        MediaItem best2 = item("best2", 9L), c = item("c", 4L);
        DedupPlan plan = DedupPlan.from(Arrays.asList(
                kept(best1, 1), dup(a, 1), dup(b, 1), dup(c, 2), kept(best2, 2)));

        check(plan.getGroups().size() == 2 && plan.getDuplicates().equals(Arrays.asList(a, b, c)),
                "Only DUPLICATE roles count as duplicates, group by group: " + plan);
        check(plan.getGroups().get(1).getKept() == best2, "Each group keeps its KEPT item, wherever it was listed");
        check(plan.getReclaimableBytes() == 9L, "Reclaimable storage is the duplicates' quota");

        List<MediaItem> all = plan.toTrash(keys("best1", "a", "b", "best2", "c"));
        check(all.equals(Arrays.asList(a, b, c)) && !all.contains(best1) && !all.contains(best2),
                "Trashing takes every duplicate and no kept copy: " + all);
        check(plan.toTrash(keys("a", "b", "best2", "c")).equals(Collections.singletonList(c)),
                "A group whose kept copy is gone is left untouched");
        check(plan.toTrash(keys("best1", "b", "best2")).equals(Collections.singletonList(b)),
                "A duplicate already gone is not asked for again");
        check(plan.toTrash(Collections.emptySet()).isEmpty(), "An unreadable library trashes nothing");

        MediaItem sameKey = item("best1", 1L);
        DedupPlan twin = DedupPlan.from(Arrays.asList(kept(best1, 1), dup(sameKey, 1)));
        check(twin.getGroups().isEmpty(), "A duplicate sharing its kept copy's key is the kept copy, never trashed");

        boolean threw = false;
        try {
            DedupPlan.from(Arrays.asList(dup(a, 3), dup(b, 3)));
        } catch (IllegalStateException expected) {
            threw = true;
        }
        check(threw, "A group without a kept copy is a broken scan, not a group to trash");

        System.out.println("Passed " + checks + " dedup plan checks.");
    }
}
