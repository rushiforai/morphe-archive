package app.template.extension.shared.settings;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/** Typed settings with transactional writes and a fail-open stock-value boundary for hooks. */
public final class RuntimeSettings {
    private static final int BACKUP_SCHEMA_VERSION = 1;

    private final SettingsStore store;
    private final Map<String, Setting<?>> settings;
    private volatile boolean ready;
    private volatile boolean paused;

    public RuntimeSettings(SettingsStore store, Setting<?>... definitions) {
        this.store = Objects.requireNonNull(store, "store");
        Map<String, Setting<?>> registry = new LinkedHashMap<>();
        for (Setting<?> definition : Objects.requireNonNull(definitions, "definitions")) {
            Setting<?> previous = registry.put(definition.key(), definition);
            if (previous != null) {
                throw new IllegalArgumentException("Duplicate setting key: " + definition.key());
            }
        }
        settings = Collections.unmodifiableMap(registry);
    }

    public synchronized void apply(Map<String, Object> updates) {
        Objects.requireNonNull(updates, "updates");
        ready = false;

        // Validate the complete document before touching persistence.
        for (Map.Entry<String, Object> update : updates.entrySet()) {
            Setting<?> definition = settings.get(update.getKey());
            if (definition == null) {
                throw new IllegalArgumentException("Unknown Morphe setting: " + update.getKey());
            }
            definition.validate(update.getValue());
        }

        Map<String, Object> before = store.snapshot();
        Map<String, Object> merged = new LinkedHashMap<>(before);
        merged.putAll(updates);
        try {
            store.replaceAll(merged);
            ready = true;
        } catch (RuntimeException | Error failure) {
            try {
                store.replaceAll(before);
            } catch (RuntimeException | Error rollbackFailure) {
                failure.addSuppressed(rollbackFailure);
            }
            ready = false;
            throw failure;
        }
    }

    public synchronized void setPaused(boolean paused) {
        this.paused = paused;
    }

    /**
     * Remove every Morphe value and pause/recovery state. Hook callers must resolve the
     * stock value immediately because the settings are no longer ready.
     */
    public synchronized void reset() {
        Map<String, Object> before = store.snapshot();
        ready = false;
        paused = false;
        try {
            store.replaceAll(Map.of());
        } catch (RuntimeException | Error failure) {
            try {
                store.replaceAll(before);
            } catch (RuntimeException | Error rollbackFailure) {
                failure.addSuppressed(rollbackFailure);
            }
            ready = false;
            throw failure;
        }
    }

    public boolean isReady() {
        return ready;
    }

    public boolean isPaused() {
        return paused;
    }

    /** Export only registered Morphe settings; unrelated host values never enter the document. */
    public String exportBackup() {
        return SettingsBackup.export(settings, store.snapshot(), BACKUP_SCHEMA_VERSION);
    }

    /** Parse the complete document before the transactional apply mutates anything. */
    public void restoreBackup(String json) {
        apply(SettingsBackup.parse(settings, json, BACKUP_SCHEMA_VERSION));
    }

    public <T> EffectiveSetting<T> get(Setting<T> definition) {
        // Canonical by-key lookup: callers (MorpheSettings.effectiveBoolean, the settings
        // activity) construct convenience Setting instances from a key alone, so identity
        // can never match. The registered definition is authoritative for defaults, stock
        // and installed state; unknown keys still fail loudly.
        Setting<?> registered = settings.get(definition.key());
        if (registered == null) {
            throw new IllegalArgumentException("Unregistered setting: " + definition.key());
        }
        @SuppressWarnings("unchecked")
        Setting<T> canonical = (Setting<T>) registered;

        Object raw = store.snapshot().get(canonical.key());
        T saved = canonical.savedOrDefault(raw);
        T effective = ready && canonical.installed() && !paused ? saved : canonical.stockValue();
        return new EffectiveSetting<>(
                saved, effective, canonical.installed(), ready, paused);
    }
}
