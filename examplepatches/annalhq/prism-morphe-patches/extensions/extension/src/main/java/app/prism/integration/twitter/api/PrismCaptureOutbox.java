package app.prism.integration.twitter.api;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.UUID;
import org.json.JSONException;
import org.json.JSONObject;

/** Stores pending saves in app-private storage. Entries contain no authentication tokens. */
final class PrismCaptureOutbox {
    private static final int CAPACITY = 32;
    private static final int MAX_ATTEMPTS = 5;
    private static final int MAX_ENTRY_BYTES = 8192;
    private static final Object PROCESS_LOCK = new Object();

    enum Queued { ACCEPTED, ALREADY_PENDING, UNAVAILABLE }
    enum Completion { RETRY, FINISHED, REMOVED }

    interface Jobs {
        UUID operationAt(int slot);
        boolean occupied(int slot);
        boolean schedule(int slot, UUID operation);
        void cancel(int slot, UUID operation);
    }

    static final class Entry {
        final int slot;
        final String postId;
        final String origin;
        final UUID connectionId;
        final int failures;
        final PrismCaptureRequest request;

        Entry(int slot, String postId, String origin, UUID connectionId, int failures, PrismCaptureRequest request) {
            this.slot = slot;
            this.postId = postId;
            this.origin = origin;
            this.connectionId = connectionId;
            this.failures = failures;
            this.request = request;
        }

        boolean belongsTo(PrismConnection connection) {
            return connection != null && connectionId.equals(connection.connectionId())
                    && origin.equals(connection.origin().toString());
        }
    }

    private final Path directory;

    PrismCaptureOutbox(Path directory) {
        this.directory = directory;
    }

    Queued enqueue(String postId, PrismConnection connection, PrismCaptureRequest request, Jobs jobs) throws IOException {
        return locked(() -> {
            int freeSlot = -1;
            boolean pending = false;
            boolean scheduled = true;
            for (int slot = 0; slot < CAPACITY; slot++) {
                Entry entry = read(slot);
                if (entry != null && !entry.belongsTo(connection)) {
                    Files.deleteIfExists(file(slot));
                    jobs.cancel(slot, entry.request.operationId());
                    entry = null;
                }
                if (entry == null) {
                    if (freeSlot == -1 && !jobs.occupied(slot)) freeSlot = slot;
                } else {
                    UUID operation = entry.request.operationId();
                    UUID active = jobs.operationAt(slot);
                    boolean armed = operation.equals(active) || (active == null && jobs.schedule(slot, operation));
                    if (entry.postId.equals(postId)) {
                        pending = true;
                        scheduled = armed;
                    }
                }
            }
            if (pending) return scheduled ? Queued.ALREADY_PENDING : Queued.UNAVAILABLE;
            if (freeSlot == -1 || !jobs.schedule(freeSlot, request.operationId())) return Queued.UNAVAILABLE;

            // Arm delivery while holding the outbox lock so a running job cannot read before the write completes.
            try {
                write(new Entry(freeSlot, postId, connection.origin().toString(), connection.connectionId(), 0, request));
            } catch (IOException error) {
                jobs.cancel(freeSlot, request.operationId());
                throw error;
            }
            return Queued.ACCEPTED;
        });
    }

    Entry load(int slot, UUID operation) throws IOException {
        if (!validSlot(slot)) return null;
        return locked(() -> matching(slot, operation));
    }

    Completion complete(Entry entry, boolean retry) throws IOException {
        return locked(() -> {
            Entry current = matching(entry.slot, entry.request.operationId());
            if (current == null) return Completion.REMOVED;
            int failures = current.failures + 1;
            if (retry && failures < MAX_ATTEMPTS) {
                write(new Entry(current.slot, current.postId, current.origin, current.connectionId, failures,
                        current.request));
                return Completion.RETRY;
            }
            Files.delete(file(current.slot));
            return Completion.FINISHED;
        });
    }

    void clear(Jobs jobs) throws IOException {
        locked(() -> {
            for (int slot = 0; slot < CAPACITY; slot++) {
                UUID operation = jobs.operationAt(slot);
                if (operation != null) jobs.cancel(slot, operation);
                Files.deleteIfExists(file(slot));
            }
            Files.deleteIfExists(directory.resolve("pending.tmp"));
            return null;
        });
    }

    static boolean validSlot(int slot) {
        return slot >= 0 && slot < CAPACITY;
    }

    private Entry matching(int slot, UUID operation) throws IOException {
        Entry entry = read(slot);
        return entry != null && entry.request.operationId().equals(operation) ? entry : null;
    }

    private Entry read(int slot) throws IOException {
        Path path = file(slot);
        try {
            if (Files.size(path) > MAX_ENTRY_BYTES) throw new IOException("Prism save exceeded the queue limit.");
            JSONObject json = new JSONObject(new String(Files.readAllBytes(path), StandardCharsets.UTF_8));
            return new Entry(slot, json.getString("postId"), json.getString("origin"),
                    UUID.fromString(json.getString("connectionId")), json.getInt("failures"),
                    PrismCaptureRequest.restore(json.getString("request")));
        } catch (NoSuchFileException empty) {
            return null;
        } catch (JSONException | IllegalArgumentException error) {
            throw new IOException("Could not read the pending Prism save.", error);
        }
    }

    private void write(Entry entry) throws IOException {
        byte[] bytes;
        try {
            bytes = new JSONObject().put("postId", entry.postId).put("origin", entry.origin)
                    .put("connectionId", entry.connectionId.toString()).put("failures", entry.failures)
                    .put("request", entry.request.json()).toString().getBytes(StandardCharsets.UTF_8);
        } catch (JSONException error) {
            throw new IOException("Could not encode the pending Prism save.", error);
        }
        if (bytes.length > MAX_ENTRY_BYTES) throw new IOException("Prism save exceeded the queue limit.");

        Path temporary = directory.resolve("pending.tmp");
        try {
            try (FileOutputStream output = new FileOutputStream(temporary.toFile())) {
                output.write(bytes);
                output.getFD().sync();
            }
            Files.move(temporary, file(entry.slot), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private Path file(int slot) {
        return directory.resolve(slot + ".json");
    }

    private <T> T locked(Operation<T> operation) throws IOException {
        synchronized (PROCESS_LOCK) {
            Files.createDirectories(directory);
            try (FileChannel channel = FileChannel.open(directory.resolve("outbox.lock"), StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE); FileLock ignored = channel.lock()) {
                return operation.run();
            }
        }
    }

    private interface Operation<T> {
        T run() throws IOException;
    }
}
