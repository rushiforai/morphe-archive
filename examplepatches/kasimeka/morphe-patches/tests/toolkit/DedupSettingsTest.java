import android.content.Context;
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem;
import app.morphe.extension.shared.patches.toolkit.dedup.DedupGroup;
import app.morphe.extension.shared.patches.toolkit.dedup.DedupPlan;
import app.morphe.extension.shared.patches.toolkit.dedup.CompareLimit;
import app.morphe.extension.shared.patches.toolkit.dedup.DedupPrefs;
import app.morphe.extension.shared.patches.toolkit.dedup.DedupSettings;
import app.morphe.extension.shared.patches.toolkit.dedup.KeepRule;
import app.morphe.extension.shared.patches.toolkit.similarity.Hashed;
import app.morphe.extension.shared.patches.toolkit.similarity.ImageSimilarityEngine;
import app.morphe.extension.shared.patches.toolkit.similarity.SimilarityThreshold;

import java.io.File;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

public final class DedupSettingsTest {
    private static int checks;

    private static void check(boolean ok, String m) {
        checks++;
        if (!ok) throw new AssertionError(m);
    }

    private static MediaItem item(String key, String mediaKey, long taken) {
        return new MediaItem(key, mediaKey, key + ".jpg", 10L, 10L, taken, "", 0L, 0, 0, 0L,
                false, false, false, "image/jpeg", 0.0, 0.0, "");
    }

    private static MediaItem shot(String key, String mediaKey, boolean favourite, int width, int height, long size) {
        return new MediaItem(key, mediaKey, key + ".jpg", size, size, 1L, "", 0L, width, height, 0L,
                false, favourite, false, "image/jpeg", 0.0, 0.0, "");
    }

    private static double parsed(String text) {
        return SimilarityThreshold.parse(text).getValue();
    }

    private static int groupsAt(String threshold, long other) {
        MediaItem a = item("a", "ma", 1L), b = item("b", "mb", 2L);
        return ImageSimilarityEngine.clusterSimilarItems(
                Arrays.asList(new Hashed(a, 0L), new Hashed(b, other)), SimilarityThreshold.parse(threshold)).size();
    }

    private static MediaItem kept(List<MediaItem> group, KeepRule keep) {
        List<DedupGroup> groups = DedupPlan.from(List.of(group), keep).getGroups();
        check(groups.size() == 1, "One group in, one group out");
        DedupGroup only = groups.get(0);
        check(!only.getDuplicates().contains(only.getKept()) && only.getDuplicates().size() == group.size() - 1,
                "Every other item of the group is a duplicate, the kept one never is");
        return only.getKept();
    }

    public static void main(String[] args) {
        check(parsed("0") == 0.0, "0 is a valid threshold: it groups everything");
        check(parsed("0.75") == 0.75 && parsed(" 0.95 ") == 0.95 && parsed("1") == 1.0 && parsed(".5") == 0.5,
                "Plain decimals from 0 to 1 are read as typed");
        for (String bad : new String[]{"", "   ", "abc", "0junk", "Infinity", "-Infinity", "NaN", "0.5f", null}) {
            check(parsed(bad) == 0.9, "Blank or malformed falls back to 0.9: " + bad);
        }
        for (String outside : new String[]{"1.01", "-0.1", "2", "95"}) {
            check(parsed(outside) == 0.9, "Outside 0..1 falls back to 0.9: " + outside);
        }
        check(SimilarityThreshold.DEFAULT.toString().equals("0.9") && SimilarityThreshold.parse("0").toString().equals("0")
                        && SimilarityThreshold.parse("0.75").toString().equals("0.75"),
                "The row shows the value as it would be typed");
        check(SimilarityThreshold.parse(SimilarityThreshold.parse("0.42").toString()).equals(SimilarityThreshold.parse("0.42")),
                "A saved threshold reads back the same");

        // 6 of 64 bits differ: similarity 0.90625; 7 bits: 0.890625.
        check(groupsAt("0.9", 0x3FL) == 1 && groupsAt("0.9", 0x7FL) == 0,
                "At 0.9, six differing bits are similar and seven are not");
        check(groupsAt("0.91", 0x3FL) == 0 && groupsAt("0.89", 0x7FL) == 1, "Raising or lowering it moves the line");
        check(groupsAt("1", 0x1L) == 0 && groupsAt("1", 0L) == 1, "At 1 only identical hashes are similar");

        MediaItem old = item("old", "m3", 1_000L);
        MediaItem mid = item("mid", "m2", 2_000L);
        MediaItem recent = item("new", "m1", 3_000L);
        MediaItem undated = item("undated", "m0", 0L);
        List<MediaItem> group = Arrays.asList(mid, undated, recent, old);
        check(kept(group, KeepRule.OLDEST) == old, "Keep oldest keeps the earliest taken");
        check(kept(group, KeepRule.NEWEST) == recent, "Keep newest keeps the latest taken");
        check(kept(Arrays.asList(undated, mid), KeepRule.OLDEST) == mid && kept(Arrays.asList(undated, mid), KeepRule.NEWEST) == mid,
                "An item without a taken time is never preferred over one with it");

        MediaItem tieB = item("tie-b", "mkB", 5_000L);
        MediaItem tieA = item("tie-a", "mkA", 5_000L);
        check(kept(Arrays.asList(tieB, tieA), KeepRule.OLDEST) == tieA && kept(Arrays.asList(tieA, tieB), KeepRule.OLDEST) == tieA
                        && kept(Arrays.asList(tieB, tieA), KeepRule.NEWEST) == tieA,
                "Equal taken times go by media key, whatever the input order");
        MediaItem noKey = item("no-key", null, 5_000L);
        check(kept(Arrays.asList(noKey, tieB), KeepRule.NEWEST) == tieB, "A missing media key loses a tie");

        DedupPlan plan = DedupPlan.from(List.of(group), KeepRule.NEWEST);
        List<MediaItem> doomed = plan.toTrash(new HashSet<>(Arrays.asList("old", "mid", "new", "undated")));
        check(doomed.size() == 3 && !doomed.contains(recent), "Trashing never takes the kept copy: " + doomed);
        check(plan.toTrash(new HashSet<>(Arrays.asList("old", "mid", "undated"))).isEmpty(),
                "A group whose kept copy left the library is left alone");

        MediaItem favSmall = shot("fav", "m9", true, 800, 600, 1_000L);
        MediaItem big = shot("big", "m1", false, 4000, 3000, 2_000L);
        MediaItem bigHeavy = shot("heavy", "m2", false, 3000, 4000, 9_000L);
        MediaItem small = shot("small", "m3", false, 1920, 1080, 50_000L);
        check(kept(Arrays.asList(big, small, favSmall), KeepRule.BEST) == favSmall,
                "Keep best: a favourite beats a higher resolution");
        check(kept(Arrays.asList(small, big), KeepRule.BEST) == big,
                "Keep best: a higher resolution beats a larger file");
        check(kept(Arrays.asList(big, bigHeavy), KeepRule.BEST) == bigHeavy,
                "Keep best: the larger file breaks a resolution tie");
        MediaItem twinB = shot("twin-b", "mkB", false, 100, 100, 10L);
        MediaItem twinA = shot("twin-a", "mkA", false, 100, 100, 10L);
        check(kept(Arrays.asList(twinB, twinA), KeepRule.BEST) == twinA && kept(Arrays.asList(twinA, twinB), KeepRule.BEST) == twinA,
                "Keep best: a full tie goes by media key, whatever the input order");
        check(KeepRule.BEST.getDescription().equals(
                        "Keep best: favourites first, then the highest resolution, then the largest file"),
                "The Keep row says what Keep best keeps");

        Context fresh = new Context(new File("."), new File("."));
        DedupSettings defaults = new DedupPrefs(fresh).load();
        check(defaults.getKeep() == KeepRule.BEST && defaults.getThreshold().equals(SimilarityThreshold.DEFAULT),
                "A fresh install keeps the best copy at threshold 0.9");
        for (KeepRule rule : new KeepRule[]{KeepRule.OLDEST, KeepRule.NEWEST}) {
            Context device = new Context(new File("."), new File("."));
            new DedupPrefs(device).save(new DedupSettings(SimilarityThreshold.parse("0.8"), rule));
            DedupSettings reloaded = new DedupPrefs(device).load();
            check(reloaded.getKeep() == rule && reloaded.getThreshold().equals(SimilarityThreshold.parse("0.8")),
                    "A saved " + rule + " and threshold survive a restart");
        }
        check(KeepRule.saved("OLDEST") == KeepRule.OLDEST && KeepRule.saved(null) == KeepRule.BEST
                        && KeepRule.saved("BOGUS") == KeepRule.BEST,
                "An unknown saved rule reads as Keep best");

        check(defaults.getLimit().equals(CompareLimit.DEFAULT),
                "A fresh install defaults to CompareLimit.DEFAULT");
        check(CompareLimit.parse("ALL") == CompareLimit.All.INSTANCE
                        && CompareLimit.parse("all") == CompareLimit.All.INSTANCE,
                "CompareLimit.parse accepts ALL case-insensitively");
        check(CompareLimit.parse("1").equals(new CompareLimit.Top(CompareLimit.MIN_CUSTOM)),
                "CompareLimit.parse clamps values below MIN_CUSTOM");
        check(CompareLimit.parse("999999").equals(new CompareLimit.Top(CompareLimit.MAX_CUSTOM)),
                "CompareLimit.parse clamps values above MAX_CUSTOM");
        check(CompareLimit.parse("garbage").equals(CompareLimit.DEFAULT),
                "CompareLimit.parse falls back to DEFAULT on invalid input");
        for (CompareLimit limit : new CompareLimit[]{new CompareLimit.Top(500), CompareLimit.All.INSTANCE}) {
            Context device = new Context(new File("."), new File("."));
            new DedupPrefs(device).save(new DedupSettings(SimilarityThreshold.parse("0.95"), KeepRule.BEST, limit));
            DedupSettings reloaded = new DedupPrefs(device).load();
            check(reloaded.getLimit().equals(limit),
                    "A saved " + limit + " survives a restart");
        }

        System.out.println("Passed " + checks + " dedup settings checks.");
    }
}
