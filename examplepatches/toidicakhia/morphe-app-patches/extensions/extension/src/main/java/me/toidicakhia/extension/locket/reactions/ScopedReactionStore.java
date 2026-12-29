package me.toidicakhia.extension.locket.reactions;

/** Keeps JSON persistence separate from the resolver so selection has no I/O or hidden side effects. */
public final class ScopedReactionStore {
    public interface Storage {
        String read(String key, String fallback);
        void write(String key, String value);
    }

    public static final String KEY = "locket_extra_scoped_reactions_v1";
    private final Storage storage;
    private volatile ScopedReactionSelection rules;

    public ScopedReactionStore(Storage storage) {
        if (storage == null) {
            throw new IllegalArgumentException("Storage is required");
        }
        this.storage = storage;
        rules = ScopedReactionSelection.fromJson(storage.read(KEY, ""));
    }

    public ScopedReactionSelection get() { return rules; }

    public ScopedReactionSelection update(Update update) {
        if (update == null) {
            throw new IllegalArgumentException("A rule update is required");
        }
        synchronized (this) {
            // Reload inside the edit lock, so a Preference change listener cannot lose a saved edit.
            ScopedReactionSelection current = ScopedReactionSelection.fromJson(storage.read(KEY, ""));
            ScopedReactionSelection result = update.apply(current);
            if (result == null) {
                throw new IllegalArgumentException("A rule update cannot be null");
            }
            // Write first: a failed preference write must not expose a rule that was not persisted.
            storage.write(KEY, result.toJson());
            rules = result;
            return result;
        }
    }

    public ScopedReactionSelection reset() {
        return update(old -> old.clearAll());
    }

    public interface Update {
        ScopedReactionSelection apply(ScopedReactionSelection current);
    }
}
