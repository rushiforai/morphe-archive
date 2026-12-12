package dev.utaa.linimal.extension.features.unsend;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public final class UnsentMessageStoreTest {
    @Rule
    public final TemporaryFolder tempFolder = new TemporaryFolder();

    private static final class InMemoryStorage implements UnsentMessageStore.Storage {
        final Map<String, Long> data = new HashMap<>();
        final AtomicInteger saveCount = new AtomicInteger();
        boolean failOnWrite;
        boolean failOnRead;

        @Override
        public synchronized Map<String, Long> loadAll() {
            if (failOnRead) {
                throw new RuntimeException("disk read error");
            }
            return new HashMap<>(data);
        }

        @Override
        public synchronized void saveAll(Map<String, Long> snapshot) {
            saveCount.incrementAndGet();
            if (failOnWrite) {
                throw new RuntimeException("disk write error");
            }
            data.clear();
            data.putAll(snapshot);
        }
    }

    private static final class ManualExecutor implements Executor {
        final Queue<Runnable> queue = new ArrayDeque<>();

        @Override
        public void execute(Runnable command) {
            queue.add(command);
        }

        void drain() {
            while (!queue.isEmpty()) {
                queue.poll().run();
            }
        }
    }

    @Test
    public void recordsAndPersistsAcrossReload() {
        InMemoryStorage storage = new InMemoryStorage();
        UnsentMessageStore store = new UnsentMessageStore(storage, 100);

        assertTrue(store.record("c1", 101L, 1000L));
        assertFalse(store.record("c1", 101L, 2000L));
        assertTrue(store.isUnsent("c1", 101L));
        assertFalse(store.isUnsent("c1", 102L));
        assertFalse(store.isUnsent("c2", 101L));

        UnsentMessageStore reloaded = new UnsentMessageStore(storage, 100);
        assertTrue(reloaded.isUnsent("c1", 101L));
        assertEquals(1, reloaded.size());
    }

    @Test
    public void entriesRecordedBeforeAttachStorageArePersistedAndCapped() {
        InMemoryStorage storage = new InMemoryStorage();
        storage.data.put("c1\n1", 100L);
        storage.data.put("c1\n2", 200L);

        ManualExecutor executor = new ManualExecutor();
        AtomicInteger loadedCallbacks = new AtomicInteger();
        UnsentMessageStore store = new UnsentMessageStore(null, 2, executor, loadedCallbacks::incrementAndGet);

        // attachStorage 前にメモリへ入った記録。
        assertTrue(store.record("c1", 3L, 300L));
        assertEquals(0, storage.saveCount.get());

        store.attachStorage(storage);
        executor.drain();

        // マージ後に maxEntries=2 へ切り詰められ、ディスクへ永続化される。
        assertEquals(2, store.size());
        assertFalse(store.isUnsent("c1", 1L));
        assertTrue(store.isUnsent("c1", 2L));
        assertTrue(store.isUnsent("c1", 3L));
        assertEquals(2, storage.data.size());
        assertTrue(storage.data.containsKey("c1\n3"));
        assertEquals(1, loadedCallbacks.get());
    }

    @Test
    public void concurrentRecordsDoNotLoseUpdates() throws Exception {
        InMemoryStorage storage = new InMemoryStorage();
        ExecutorService ioExecutor = Executors.newSingleThreadExecutor();
        ExecutorService workers = Executors.newFixedThreadPool(4);
        try {
            UnsentMessageStore store = new UnsentMessageStore(storage, 500, ioExecutor, null);
            int threads = 4;
            int perThread = 25;
            CountDownLatch start = new CountDownLatch(1);
            CountDownLatch done = new CountDownLatch(threads);
            for (int t = 0; t < threads; t++) {
                final int tid = t;
                workers.execute(() -> {
                    try {
                        start.await();
                        for (int i = 1; i <= perThread; i++) {
                            store.record("c_" + tid, i, tid * 1000L + i);
                        }
                    } catch (InterruptedException ignored) {
                        Thread.currentThread().interrupt();
                    } finally {
                        done.countDown();
                    }
                });
            }
            start.countDown();
            assertTrue(done.await(5, TimeUnit.SECONDS));
            ioExecutor.submit(() -> { }).get(5, TimeUnit.SECONDS);

            assertEquals(threads * perThread, store.size());
            assertEquals(threads * perThread, storage.data.size());
        } finally {
            workers.shutdownNow();
            ioExecutor.shutdownNow();
        }
    }

    @Test
    public void fileStoragePersistsEvictsAndSkipsCorruptLines() throws Exception {
        File dir = new File(tempFolder.getRoot(), "linimal");
        UnsentMessageStore store = new UnsentMessageStore(new UnsentMessageStore.FileStorage(dir), 2);

        store.record("u_chat", 10L, 100L);
        store.record("m_square", 20L, 200L);
        store.record("c_group", 30L, 300L);

        // 壊れた行を追記しても正常行は復元される。
        File tsv = new File(dir, "unsent_messages.tsv");
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(tsv, true), StandardCharsets.UTF_8)) {
            writer.write("corrupt_line_without_tabs\n");
            writer.write("c_bad\tnot_a_number\t123\n");
            writer.write("c_bad2\t50\tnot_a_ts\n");
            writer.write("c_bad3\t-1\t500\n");
        }

        UnsentMessageStore reloaded = new UnsentMessageStore(new UnsentMessageStore.FileStorage(dir), 2);
        assertEquals(2, reloaded.size());
        assertFalse(reloaded.isUnsent("u_chat", 10L));
        assertTrue(reloaded.isUnsent("m_square", 20L));
        assertTrue(reloaded.isUnsent("c_group", 30L));
    }

    @Test
    public void ignoresInvalidKeysAndHandlesStorageErrorsGracefully() {
        InMemoryStorage storage = new InMemoryStorage();
        storage.failOnRead = true;
        storage.failOnWrite = true;
        UnsentMessageStore store = new UnsentMessageStore(storage, 10);

        assertFalse(store.record(null, 10L, 100L));
        assertFalse(store.record("", 10L, 100L));
        assertFalse(store.record("bad\nchat", 10L, 100L));
        assertFalse(store.record("bad\tchat", 10L, 100L));
        assertFalse(store.record("bad\rchat", 10L, 100L));
        assertFalse(store.record("c1", 0L, 100L));
        assertFalse(store.record("c1", -5L, 100L));

        // 永続化が失敗してもメモリには記録され、例外を出さない。
        assertTrue(store.record("c1", 99L, 100L));
        assertTrue(store.isUnsent("c1", 99L));
    }
}
