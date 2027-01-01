package app.prism.integration.twitter.api;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class PrismConnectionStoreTest {
    private static final PrismConnection FIRST = connection("https://prism.example", "00000000-0000-4000-8000-000000000001");
    private static final PrismConnection SECOND = connection("https://other.example:8443", "00000000-0000-4000-8000-000000000002");

    @Rule public TemporaryFolder temp = new TemporaryFolder();

    private final TestKeys keys = new TestKeys();

    @Test
    public void reopensAnEncryptedConnectionAndUsesAFreshIvOnEachSave() throws IOException {
        Path directory = directory();
        PrismConnectionStore store = store(directory);
        assertNull(store.load());
        assertEquals(0, keys.generated);

        store.save(FIRST);
        byte[] before = Files.readAllBytes(record(directory));
        assertConnection(FIRST, store(directory).load());

        String storedBytes = new String(before, StandardCharsets.ISO_8859_1);
        assertFalse(storedBytes.contains(FIRST.origin().toString()));
        assertFalse(storedBytes.contains(FIRST.connectionId().toString()));
        assertFalse(storedBytes.contains(FIRST.token()));

        store.save(FIRST);
        byte[] after = Files.readAllBytes(record(directory));
        assertFalse(Arrays.equals(Arrays.copyOfRange(before, 1, 13), Arrays.copyOfRange(after, 1, 13)));
        assertEquals(1, keys.generated);
        assertConnection(FIRST, store(directory).load());
    }

    @Test
    public void replacesTheWholeConnectionAndKeepsTheOldRecordOnWriteFailure() throws IOException {
        Path directory = directory();
        PrismConnectionStore store = store(directory);
        store.save(FIRST);
        byte[] original = Files.readAllBytes(record(directory));

        Path pending = Files.createDirectory(directory.resolve("connection.pending"));
        assertThrows(IOException.class, () -> store.save(SECOND));
        assertArrayEquals(original, Files.readAllBytes(record(directory)));
        assertConnection(FIRST, store(directory).load());

        Files.delete(pending);
        store.save(SECOND);
        assertConnection(SECOND, store(directory).load());
    }

    @Test
    public void rejectsTamperedTruncatedAndOversizedRecords() throws IOException {
        Path directory = directory();
        PrismConnectionStore store = store(directory);
        store.save(FIRST);
        Path record = record(directory);
        byte[] bytes = Files.readAllBytes(record);
        bytes[bytes.length - 1] ^= 1;
        Files.write(record, bytes);
        IOException error = assertThrows(IOException.class, store::load);
        assertFalse(error.getMessage().contains(FIRST.token()));
        assertArrayEquals(bytes, Files.readAllBytes(record));

        Files.write(record, new byte[]{1});
        assertThrows(IOException.class, store::load);
        Files.write(record, new byte[4097]);
        assertThrows(IOException.class, store::load);
    }

    @Test
    public void failsClosedWhenTheKeyIsMissing() throws IOException {
        Path directory = directory();
        PrismConnectionStore store = store(directory);
        store.save(FIRST);
        keys.key = null;

        assertThrows(IOException.class, store(directory)::load);
        assertEquals(1, keys.generated);
        assertTrue(Files.exists(record(directory)));

        store.clear();
        assertNull(store(directory).load());
    }

    @Test
    public void disconnectRemovesTheRecordPendingFileAndKeyAndIsIdempotent() throws IOException {
        Path directory = directory();
        PrismConnectionStore store = store(directory);
        store.save(FIRST);
        SecretKey originalKey = keys.key;
        Path pending = Files.write(directory.resolve("connection.pending"), new byte[]{1, 2, 3});

        store.clear();
        store.clear();
        assertNull(keys.key);
        assertFalse(Files.exists(record(directory)));
        assertFalse(Files.exists(pending));
        assertNull(store(directory).load());

        store.save(SECOND);
        assertEquals(2, keys.generated);
        assertNotSame(originalKey, keys.key);
        assertConnection(SECOND, store(directory).load());
    }

    @Test
    public void failedKeyRemovalCanBeRetried() throws IOException {
        Path directory = directory();
        PrismConnectionStore store = store(directory);
        store.save(FIRST);
        keys.failDelete = true;
        assertThrows(IOException.class, store::clear);
        assertConnection(FIRST, store(directory).load());

        keys.failDelete = false;
        store.clear();
        assertNull(store(directory).load());
    }

    @Test
    public void serializesConcurrentSavesFromDifferentStoreInstances() throws Exception {
        Path directory = directory();
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService workers = Executors.newFixedThreadPool(2);
        try {
            var first = workers.submit(() -> {
                ready.countDown();
                start.await();
                store(directory).save(FIRST);
                return null;
            });
            var second = workers.submit(() -> {
                ready.countDown();
                start.await();
                store(directory).save(SECOND);
                return null;
            });
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            first.get(5, TimeUnit.SECONDS);
            second.get(5, TimeUnit.SECONDS);

            PrismConnection saved = store(directory).load();
            assertConnection(saved.origin().equals(FIRST.origin()) ? FIRST : SECOND, saved);
            assertEquals(1, keys.generated);
        } finally {
            workers.shutdownNow();
        }
    }

    private Path directory() {
        return temp.getRoot().toPath().resolve("prism");
    }

    private static Path record(Path directory) {
        return directory.resolve("connection.enc");
    }

    private PrismConnectionStore store(Path directory) {
        return new PrismConnectionStore(directory, keys);
    }

    private static PrismConnection connection(String origin, String id) {
        return PrismConnection.verified(URI.create(origin), id, "prismext." + id + "." + "C".repeat(43));
    }

    private static void assertConnection(PrismConnection expected, PrismConnection actual) {
        assertEquals(expected.origin(), actual.origin());
        assertEquals(expected.connectionId(), actual.connectionId());
        assertEquals(expected.token(), actual.token());
    }

    private static final class TestKeys implements PrismConnectionStore.Keys {
        private SecretKey key;
        private int generated;
        private boolean failDelete;

        @Override
        public SecretKey get() {
            return key;
        }

        @Override
        public SecretKey generate() throws GeneralSecurityException {
            KeyGenerator generator = KeyGenerator.getInstance("AES");
            generator.init(256);
            key = generator.generateKey();
            generated++;
            return key;
        }

        @Override
        public void delete() throws GeneralSecurityException {
            if (failDelete) {
                throw new GeneralSecurityException("Key deletion unavailable for this test");
            }
            key = null;
        }
    }
}
