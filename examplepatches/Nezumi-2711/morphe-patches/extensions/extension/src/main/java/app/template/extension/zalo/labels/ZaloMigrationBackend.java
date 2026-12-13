package app.template.extension.zalo.labels;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/**
 * {@link MigrationBackend} on Zalo's own label requests, one at a time.
 *
 * <p>Create: {@code new y8(name, colour, bo4, null, 16)} (request 2170; success carries the new
 * {@code un4}, id in field a). Set labels: {@code new aj1(threadId, addIds, removeIds, bo4, null)}
 * (request 2141; the thread id is a plain user id or {@code group_<id>}; on a server error it emits
 * nothing, hence the timeout). The local label version must match the server's for Zalo to apply the
 * answer itself, so every request waits for any running sync ({@code bo4.l()}, the flag of
 * {@code fo4.b()}) first and for it to end afterwards.
 */
final class ZaloMigrationBackend implements MigrationBackend {
    private static final String TAG = "LabelMigration";
    private static final Patch PATCH = Patch.CONVERSATION_LABELS;
    private static final long CREATE_TIMEOUT_MS = 20_000;
    private static final long SET_TIMEOUT_MS = 15_000;
    private static final long SYNC_WAIT_MS = 10_000;

    @Override
    public List<LabelTag> tags() {
        return LabelTags.all();
    }

    @Override
    public int tagLimit() {
        return LabelTags.limit();
    }

    @Override
    public List<String> palette() {
        return LabelTags.palette();
    }

    @Override
    public int createTag(String name, String color) {
        for (int attempt = 0; attempt < 2; attempt++) {
            awaitSync();
            ZaloFlows.Outcome outcome = request(name, color);
            if (outcome.success && outcome.value != null) {
                try {
                    int id = outcome.value.getClass().getField("a").getInt(outcome.value);
                    awaitSync();
                    return id;
                } catch (ReflectiveOperationException | RuntimeException failure) {
                    NezumiLog.w(PATCH, TAG, "created label id unreadable (un4.a)", failure);
                }
            } else {
                NezumiLog.w(PATCH, TAG, "create label failed: " + outcome.error);
            }
            // The server may have made it anyway: look before trying again.
            awaitSync();
            int existing = find(name);
            if (existing >= 0) return existing;
        }
        return -1;
    }

    private ZaloFlows.Outcome request(String name, String color) {
        try {
            Class<?> continuation = Class.forName("kotlin.coroutines.Continuation");
            Constructor<?> constructor = Class.forName("y8")
                .getConstructor(Object.class, Object.class, Object.class, continuation, int.class);
            Object producer = constructor.newInstance(name, color, LabelTags.repository(), null, 16);
            return ZaloFlows.run(producer, CREATE_TIMEOUT_MS);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.w(PATCH, TAG, "create label unavailable (y8)", failure);
            return new ZaloFlows.Outcome(false, null, "unavailable");
        }
    }

    private static int find(String name) {
        String key = MigrationRunner.key(name);
        for (LabelTag tag : LabelTags.all()) if (MigrationRunner.key(tag.name).equals(key)) return tag.id;
        return -1;
    }

    @Override
    public Set<Integer> tagsOf(String convId) {
        return LabelTags.tagsOf(convId);
    }

    @Override
    public boolean addTags(String convId, List<Integer> tagIds) {
        awaitSync();
        ZaloFlows.Outcome outcome;
        try {
            Class<?> continuation = Class.forName("kotlin.coroutines.Continuation");
            Constructor<?> constructor = Class.forName("aj1")
                .getConstructor(String.class, List.class, List.class, Class.forName("bo4"), continuation);
            Object producer = constructor.newInstance(convId, new ArrayList<>(tagIds),
                new ArrayList<Integer>(), LabelTags.repository(), null);
            outcome = ZaloFlows.run(producer, SET_TIMEOUT_MS);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.w(PATCH, TAG, "set labels unavailable (aj1)", failure);
            return false;
        }
        if (!outcome.success) NezumiLog.w(PATCH, TAG, "set labels failed for " + convId + ": " + outcome.error);
        awaitSync();
        return outcome.success;
    }

    @Override
    public void settle() {
        awaitSync();
    }

    /** Waits while Zalo runs its own label sync (bo4.l()); gives up after a while. */
    private static void awaitSync() {
        long deadline = System.currentTimeMillis() + SYNC_WAIT_MS;
        try {
            Class<?> repository = Class.forName("bo4");
            while (Boolean.TRUE.equals(repository.getMethod("l").invoke(null)) && System.currentTimeMillis() < deadline) {
                Thread.sleep(200);
            }
            Thread.sleep(150);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "sync flag unavailable (bo4.l)", failure);
        }
    }
}
