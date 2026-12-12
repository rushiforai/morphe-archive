import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.Entry;
import app.morphe.extension.shared.patches.toolkit.RunPlan;
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class RunPlanTest {
    private static int checks;

    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }

    private static Entry entry(String key, long size, Step... events) {
        MediaItem item = new MediaItem(key, "mk" + key, key + ".jpg", size, size, 0L, "", 0L, 0, 0, 0L,
                false, false, false, "image/jpeg", 0.0, 0.0, "");
        Entry e = new Entry(item, key);
        return EntrySteps.walk(e, events);
    }

    private static List<String> keys(List<Entry> entries) {
        List<String> out = new ArrayList<>();
        for (Entry e : entries) out.add(e.itemKey);
        return out;
    }

    public static void main(String[] args) {
        long big = 60L * 1024L * 1024L;
        long bigger = 90L * 1024L * 1024L;
        Entry pendingSmall = entry("small", 1000L);
        Entry pendingBig = entry("big", big);
        Entry pendingBigger = entry("bigger", bigger);
        Entry interrupted = entry("interrupted", 2000L, Step.START);
        Entry interruptedLarge = entry("interruptedLarge", big, Step.START);
        Entry saved = entry("saved", 1000L, Step.START, Step.DOWNLOADED);
        Entry verifying = entry("verifying", 1000L, Step.START, Step.DOWNLOADED, Step.REQUEST_VERIFY);
        Entry failed = entry("failed", 1000L, Step.START, Step.FAIL);
        Entry trashed = entry("trashed", 1000L, Step.START, Step.DOWNLOADED, Step.REQUEST_VERIFY,
                Step.VERIFY_CONFIRMED, Step.TRASH_CONFIRMED);
        List<Entry> all = Arrays.asList(pendingSmall, pendingBig, interrupted, saved, pendingBigger, verifying,
                failed, trashed, interruptedLarge);

        RunPlan plan = RunPlan.forEntries(all, true);
        check(keys(plan.getInterrupted()).equals(Arrays.asList("interrupted", "interruptedLarge")),
                "Items that were mid-download are the interrupted ones: " + keys(plan.getInterrupted()));
        check(keys(plan.getLarge()).equals(Arrays.asList("bigger", "big", "interruptedLarge")),
                "The large lane takes pending and interrupted large items, biggest first: " + keys(plan.getLarge()));
        check(keys(plan.getSmall()).equals(Arrays.asList("small", "interrupted")),
                "The small lane keeps the saved order: " + keys(plan.getSmall()));
        check(keys(plan.getVerifying()).equals(Arrays.asList("verifying")),
                "Only verifying items are checked again: " + keys(plan.getVerifying()));

        check(RunPlan.forEntries(all, false).getVerifying().isEmpty(), "Without Safe Offload nothing is checked for a re-upload");
        check(RunPlan.forEntries(new ArrayList<>(), true).getLarge().isEmpty(), "An empty queue plans nothing");
        check(!keys(plan.getLarge()).contains("failed") && !keys(plan.getSmall()).contains("failed")
                        && !keys(plan.getSmall()).contains("saved") && !keys(plan.getSmall()).contains("trashed"),
                "Failed, saved and trashed items are not downloaded again");

        System.out.println("Passed " + checks + " run plan checks.");
    }
}
