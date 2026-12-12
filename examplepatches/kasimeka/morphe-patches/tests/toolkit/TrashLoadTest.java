import app.morphe.extension.shared.patches.toolkit.ChunkOutcome;
import app.morphe.extension.shared.patches.toolkit.Loaded;
import app.morphe.extension.shared.patches.toolkit.Missed;
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem;
import app.morphe.extension.shared.patches.toolkit.TrashLoad;
import app.morphe.extension.shared.patches.toolkit.TrashLoads;
import app.morphe.extension.shared.patches.toolkit.TrashReport;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class TrashLoadTest {
    private static int checks;

    private static void check(boolean ok, String m) {
        checks++;
        if (!ok) throw new AssertionError(m);
    }

    private static MediaItem item(String key) {
        return new MediaItem("dk-" + key, key, key + ".jpg", 1L, 1L, 0L, "", 0L, 0, 0, 0L,
                false, false, false, "image/jpeg", 0.0, 0.0, "");
    }

    public static void main(String[] args) {
        TrashLoads loads = TrashLoads.INSTANCE;
        MediaItem a = item("a");
        MediaItem b = item("b");
        MediaItem c = item("c");
        Object m1 = new Object();
        Object m2 = new Object();

        TrashLoads.Group whole = loads.group(Arrays.asList(a, b), Arrays.asList("k1", "k2"),
                new Loaded.Media(Arrays.asList(m1, m2)));
        TrashLoads.Group short_ = loads.group(Collections.singletonList(c), Collections.singletonList("k3"),
                new Loaded.Media(Collections.emptyList()));
        TrashLoad partial = loads.combine(Arrays.asList(whole, short_), 1);
        check(partial instanceof TrashLoad.Some, "A fully loaded collection is trashable: " + partial);
        TrashLoad.Some some = (TrashLoad.Some) partial;
        check(some.getItems().equals(Arrays.asList(a, b)) && some.getMedia().equals(Arrays.asList(m1, m2))
                        && some.getServerKeys().equals(Arrays.asList("k1", "k2")),
                "Only the loaded collection's items, media and keys are sent: " + some);
        check(some.getMissed() != null && some.getMissed().getItems() == 2
                        && some.getMissed().getReason().equals("Photos returned 0 of 1; 1 have no server key or local row"),
                "A short collection and an unknown item are missed with their reasons: " + some.getMissed());

        TrashLoad none = loads.combine(Collections.singletonList(
                loads.group(Collections.singletonList(c), Collections.emptyList(), new Loaded.Failed("Media IDs not found"))), 0);
        check(none instanceof TrashLoad.Unloaded && ((TrashLoad.Unloaded) none).getReason().equals("Media IDs not found"),
                "Nothing loaded is a failure with the loader's reason: " + none);
        check(loads.combine(Collections.<TrashLoads.Group>emptyList(), 0) instanceof TrashLoad.Unloaded,
                "Nothing requested loads nothing");

        // A chunk with one key Photos cannot find: the loader throws for any collection holding it.
        List<String> chunk = Arrays.asList("k1", "k2", "bad", "k4", "k5");
        int[] loadCalls = {0};
        List<TrashLoads.Group> split = loads.splitting(chunk,
                part -> {
                    loadCalls[0]++;
                    return part.contains("bad") ? new Loaded.Failed("Media IDs not found")
                            : new Loaded.Media(new java.util.ArrayList<Object>(part));
                },
                (part, loaded) -> loads.group(Collections.singletonList(item(String.join("+", part))), new java.util.ArrayList<String>(part), loaded));
        TrashLoad splitLoad = loads.combine(split, 0);
        check(splitLoad instanceof TrashLoad.Some
                        && ((TrashLoad.Some) splitLoad).getServerKeys().equals(Arrays.asList("k1", "k2", "k4", "k5"))
                        && ((TrashLoad.Some) splitLoad).getMissed().getReason().equals("Media IDs not found"),
                "One unfindable key fails alone and the rest of its chunk loads: " + splitLoad);
        check(loadCalls[0] <= 2 * chunk.size() - 1, "Splitting loads at most 2n - 1 times: " + loadCalls[0]);
        int[] wholeCalls = {0};
        loads.splitting(Arrays.asList("k1", "k2"), part -> { wholeCalls[0]++; return new Loaded.Media(new java.util.ArrayList<Object>(part)); },
                (part, loaded) -> loads.group(Collections.singletonList(item("x")), new java.util.ArrayList<String>(part), loaded));
        check(wholeCalls[0] == 1, "A chunk that loads is not split");

        TrashReport report = new TrashReport(Arrays.asList(
                new ChunkOutcome.Trashed(Arrays.asList(a, b), new Missed(2, "Photos returned 0 of 1")),
                new ChunkOutcome.Failed(3, "trash source not found")));
        List<MediaItem> trashed = report.getTrashedItems();
        check(trashed.equals(Arrays.asList(a, b)) && report.getAnyTrashed() && report.getRequested() == 7,
                "Only loaded items count as trashed; missed and failed ones are still requested");
        check(report.summary().equals("trashed 2 of 7 items, 1/2 chunks; failures: Photos returned 0 of 1; trash source not found"),
                report.summary());
        check(!new TrashReport(Collections.singletonList(new ChunkOutcome.Failed(1, "x"))).getAnyTrashed(),
                "A failed chunk trashes nothing");
        System.out.println("Passed " + checks + " trash load checks.");
    }
}
