import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.Entry;
import app.morphe.extension.shared.patches.toolkit.LaneQueue;
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public final class LaneQueueTest {
    private static int checks;

    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }

    private static Entry entry(String name, long size) {
        MediaItem item = new MediaItem("dk" + name, "mk", name, size, size, 0L, "", 0L, 0, 0, 0L,
                false, false, false, "image/jpeg", 0.0, 0.0, "");
        return new Entry(item, "dk" + name);
    }

    private static Entry taken(LaneQueue.Taken taken) {
        return taken instanceof LaneQueue.Taken.Item ? ((LaneQueue.Taken.Item) taken).entry : null;
    }

    public static void main(String[] args) throws Exception {
        Entry big = entry("big.jpg", 200L * 1024 * 1024);
        Entry a = entry("a.jpg", 1024);
        Entry b = entry("b.jpg", 1024);
        check(big.isLarge && !a.isLarge, "Fixture sizes land in their lanes");

        AtomicBoolean stop = new AtomicBoolean();
        LaneQueue queue = new LaneQueue(stop::get);
        queue.load(List.of(big), List.of(a, b));
        check(queue.largeCount() == 1 && queue.smallCount() == 2 && !queue.isEmpty(), "Load fills both lanes");

        check(taken(queue.take()) == big, "Large items go first");
        check(taken(queue.take()) == a, "Then the small lane, in order");
        queue.retryFirst(a);
        check(taken(queue.take()) == a, "A retried item goes first in its lane");
        queue.retryLast(a);
        check(taken(queue.take()) == b, "An item put last waits behind the others");

        // Five takes are held (retries do not release); one small item is still queued.
        check(taken(queue.take()) == a, "The re-queued item is handed out again");
        AtomicReference<LaneQueue.Taken> waited = new AtomicReference<>();
        Thread waiter = new Thread(() -> waited.set(queue.take()));
        waiter.start();
        Thread.sleep(100);
        check(waiter.isAlive(), "A worker waits while others hold items that may come back");
        for (int i = 0; i < 5; i++) queue.release();
        waiter.join(2000);
        check(waited.get() == LaneQueue.Taken.Finished.INSTANCE, "Once nothing is held or queued, the run is over");

        LaneQueue stopped = new LaneQueue(stop::get);
        stopped.load(Collections.emptyList(), List.of(entry("c.jpg", 1024)));
        stop.set(true);
        check(stopped.take() == LaneQueue.Taken.Finished.INSTANCE && stopped.smallCount() == 1,
                "A stop ends the run without handing out more work");

        System.out.println("Passed " + checks + " lane queue checks.");
    }
}
