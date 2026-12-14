package app.template.extension.zalo.deleteall;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class DeleteAllRunnerTest {
    private static List<Object> items(int count) {
        List<Object> items = new ArrayList<>();
        for (int index = 0; index < count; index++) items.add(index);
        return items;
    }

    /** Records each batch; deletes all of it unless [failAt] names that batch. */
    private static final class Recording implements DeleteAllRunner.Backend {
        final List<Integer> sizes = new ArrayList<>();
        final List<Object> firsts = new ArrayList<>();
        int failAt = -1;
        int partial = -1;
        Runnable onBatch;

        @Override
        public int deleteBatch(List<Object> batch) throws Exception {
            int number = sizes.size();
            sizes.add(batch.size());
            firsts.add(batch.get(0));
            if (onBatch != null) onBatch.run();
            if (number == failAt) throw new Exception("boom");
            return number == partial ? batch.size() - 1 : batch.size();
        }
    }

    @Test
    public void splitsIntoBatchesOfFiftyWithARemainder() {
        List<List<Object>> batches = DeleteAllRunner.split(items(120), DeleteAllRunner.BATCH_SIZE);
        assertEquals(3, batches.size());
        assertEquals(50, batches.get(0).size());
        assertEquals(50, batches.get(1).size());
        assertEquals(20, batches.get(2).size());
        assertEquals(50, batches.get(1).get(0));
        assertTrue(DeleteAllRunner.split(items(0), 50).isEmpty());
        assertEquals(1, DeleteAllRunner.split(items(50), 50).size());
    }

    @Test
    public void constantsAreFiftyAndOneSecond() {
        assertEquals(50, DeleteAllRunner.BATCH_SIZE);
        assertEquals(1000, DeleteAllRunner.BATCH_DELAY_MS);
    }

    @Test
    public void deletesEverythingAndReportsProgress() {
        Recording backend = new Recording();
        List<int[]> progress = new ArrayList<>();
        DeleteAllRunner.Result result = new DeleteAllRunner(50, 0).run(items(120), backend,
            (done, total) -> progress.add(new int[] { done, total }));
        assertEquals(DeleteAllRunner.State.COMPLETED, result.state);
        assertEquals(120, result.done);
        assertEquals(120, result.total);
        assertEquals(3, backend.sizes.size());
        assertEquals(4, progress.size());
        assertEquals(0, progress.get(0)[0]);
        assertEquals(50, progress.get(1)[0]);
        assertEquals(120, progress.get(3)[0]);
        assertEquals(120, progress.get(3)[1]);
    }

    @Test
    public void pausesBetweenBatchesButNotAfterTheLast() {
        long start = System.nanoTime();
        DeleteAllRunner.Result result = new DeleteAllRunner(2, 60).run(items(6), new Recording(), (done, total) -> { });
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;
        assertEquals(DeleteAllRunner.State.COMPLETED, result.state);
        assertTrue("two pauses of 60 ms, got " + elapsedMs, elapsedMs >= 110);
        assertTrue("no pause after the last batch, got " + elapsedMs, elapsedMs < 600);
    }

    @Test
    public void exceptionStopsAndKeepsTheCountSoFar() {
        Recording backend = new Recording();
        backend.failAt = 1;
        DeleteAllRunner.Result result = new DeleteAllRunner(50, 0).run(items(120), backend, (done, total) -> { });
        assertEquals(DeleteAllRunner.State.FAILED, result.state);
        assertEquals(50, result.done);
        assertEquals(120, result.total);
        assertNotNull(result.failure);
        assertEquals(2, backend.sizes.size());
    }

    @Test
    public void aShortBatchIsAFailure() {
        Recording backend = new Recording();
        backend.partial = 0;
        DeleteAllRunner.Result result = new DeleteAllRunner(50, 0).run(items(120), backend, (done, total) -> { });
        assertEquals(DeleteAllRunner.State.FAILED, result.state);
        assertEquals(49, result.done);
        assertNull(result.failure);
        assertEquals(1, backend.sizes.size());
    }

    @Test
    public void cancelStopsTheRemainingBatchesAndKeepsWhatWasDeleted() {
        Recording backend = new Recording();
        DeleteAllRunner runner = new DeleteAllRunner(50, 0);
        backend.onBatch = runner::cancel;
        DeleteAllRunner.Result result = runner.run(items(120), backend, (done, total) -> { });
        assertEquals(DeleteAllRunner.State.CANCELLED, result.state);
        assertEquals(50, result.done);
        assertEquals(1, backend.sizes.size());
    }

    @Test
    public void cancelDuringThePauseEndsItEarly() throws Exception {
        DeleteAllRunner runner = new DeleteAllRunner(1, 10_000);
        Thread canceller = new Thread(() -> {
            try {
                Thread.sleep(80);
            } catch (InterruptedException ignored) {
                return;
            }
            runner.cancel();
        });
        canceller.start();
        long start = System.nanoTime();
        DeleteAllRunner.Result result = runner.run(items(3), new Recording(), (done, total) -> { });
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;
        canceller.join();
        assertEquals(DeleteAllRunner.State.CANCELLED, result.state);
        assertEquals(1, result.done);
        assertTrue("pause was cut short, got " + elapsedMs, elapsedMs < 5_000);
    }

    @Test
    public void emptyListCompletesWithoutCallingTheBackend() {
        Recording backend = new Recording();
        DeleteAllRunner.Result result = new DeleteAllRunner(50, 0).run(items(0), backend, (done, total) -> { });
        assertEquals(DeleteAllRunner.State.COMPLETED, result.state);
        assertEquals(0, backend.sizes.size());
    }
}
