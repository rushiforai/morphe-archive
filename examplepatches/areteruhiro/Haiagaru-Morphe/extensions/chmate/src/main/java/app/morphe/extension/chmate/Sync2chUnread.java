package app.morphe.extension.chmate;

import android.os.Handler;
import android.os.Looper;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

/** Invalidates only 242's in-memory read counts overwritten by the Sync2ch importer. */
public final class Sync2chUnread {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static Map<Object, Map<String, Set<Long>>> pending = new IdentityHashMap<>();

    public static void readApplied(Object repository, Object boardId, long thread) {
        if (repository == null || boardId == null || thread <= 0) return;
        synchronized (MAIN) {
            if (pending.isEmpty()) MAIN.post(Sync2chUnread::invalidate);
            pending.computeIfAbsent(repository, key -> new HashMap<>())
                    .computeIfAbsent(boardId.toString(), key -> new HashSet<>()).add(thread);
        }
    }

    private static void invalidate() {
        Map<Object, Map<String, Set<Long>>> batch;
        synchronized (MAIN) {
            batch = pending;
            pending = new IdentityHashMap<>();
        }
        for (Map.Entry<Object, Map<String, Set<Long>>> entry : batch.entrySet()) {
            try {
                Object repo = entry.getKey();
                Object manager = NativeFields.find(repo.getClass(), "f").get(repo);
                if (manager == null) continue;
                Map<?, ?> boards = (Map<?, ?>) NativeFields.find(manager.getClass(), "a").get(manager);
                for (Map.Entry<String, Set<Long>> changed : entry.getValue().entrySet()) {
                    Object board = boards.get(changed.getKey());
                    if (board == null) continue;
                    Map<?, ?> counts = (Map<?, ?>) NativeFields.find(board.getClass(), "c").get(board);
                    if (counts.keySet().removeAll(changed.getValue())) {
                        // Emit the same refresh as ChMate does after removing a cached read count.
                        board.getClass().getMethod("a").invoke(board);
                    }
                }
            } catch (ReflectiveOperationException | RuntimeException unavailable) {
                android.util.Log.w("Haiagaru", "Unable to refresh cached Sync2ch unread counts", unavailable);
            }
        }
    }

    private Sync2chUnread() {}
}
