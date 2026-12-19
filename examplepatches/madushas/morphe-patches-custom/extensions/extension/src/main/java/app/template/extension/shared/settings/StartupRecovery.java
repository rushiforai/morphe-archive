package app.template.extension.shared.settings;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Crash-loop detection for a dedicated Morphe preference store. */
public final class StartupRecovery {
    private static final String ATTEMPTS_KEY = "morphe_recovery_attempts";
    private static final String SAFE_MODE_KEY = "morphe_recovery_safe_mode";
    private static final int MAX_ATTEMPTS = 3;

    private final SettingsStore store;

    public StartupRecovery(SettingsStore store) {
        this.store = Objects.requireNonNull(store, "store");
    }

    /** Record that a startup began; the process must call [markStartupReady] if it survives. */
    public synchronized State beginStartup() {
        Map<String, Object> snapshot = store.snapshot();
        int attempts = intOf(snapshot.get(ATTEMPTS_KEY)) + 1;
        boolean safeMode = attempts >= MAX_ATTEMPTS
                || Boolean.TRUE.equals(snapshot.get(SAFE_MODE_KEY));

        Map<String, Object> values = new HashMap<>(snapshot);
        values.put(ATTEMPTS_KEY, attempts);
        values.put(SAFE_MODE_KEY, safeMode);
        store.replaceAll(values);
        return new State(attempts, safeMode);
    }

    public synchronized void markStartupReady() {
        Map<String, Object> values = store.snapshot();
        values.remove(ATTEMPTS_KEY);
        values.remove(SAFE_MODE_KEY);
        store.replaceAll(values);
    }

    /** Clear crash counts and safe-mode markers; unrelated values remain untouched. */
    public synchronized void reset() {
        Map<String, Object> values = store.snapshot();
        values.remove(ATTEMPTS_KEY);
        values.remove(SAFE_MODE_KEY);
        store.replaceAll(values);
    }

    private static int intOf(Object value) {
        return value instanceof Integer ? (Integer) value : 0;
    }

    public static final class State {
        private final int attempt;
        private final boolean safeMode;

        State(int attempt, boolean safeMode) {
            this.attempt = attempt;
            this.safeMode = safeMode;
        }

        public int attempt() {
            return attempt;
        }

        public boolean safeMode() {
            return safeMode;
        }
    }
}
