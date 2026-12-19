package app.template.extension.shared.settings;

import java.util.Objects;

/** A typed Morphe preference and the stock behavior used when it is unavailable. */
public final class Setting<T> {
    private final String key;
    private final Class<T> type;
    private final T defaultValue;
    private final T stockValue;
    private final boolean installed;

    public Setting(String key, Class<T> type, T defaultValue, T stockValue, boolean installed) {
        if (key == null || key.isEmpty()) throw new IllegalArgumentException("Setting key is empty");
        this.key = key;
        this.type = Objects.requireNonNull(type, "type");
        this.defaultValue = Objects.requireNonNull(defaultValue, "defaultValue");
        this.stockValue = Objects.requireNonNull(stockValue, "stockValue");
        this.installed = installed;
        validate(defaultValue);
        validate(stockValue);
    }

    public String key() {
        return key;
    }

    public Class<T> type() {
        return type;
    }

    public T defaultValue() {
        return defaultValue;
    }

    public T stockValue() {
        return stockValue;
    }

    public boolean installed() {
        return installed;
    }

    public void validate(Object value) {
        Objects.requireNonNull(value, key + " must not be null");
        if (!type.isInstance(value)) {
            throw new IllegalArgumentException(
                    key + " expects " + type.getSimpleName() + " but got " + value.getClass().getSimpleName());
        }
    }

    /** Corrupt persisted values fail open to the declared Morphe default rather than crashing a hook. */
    T savedOrDefault(Object value) {
        if (value == null) return defaultValue;
        try {
            validate(value);
            return type.cast(value);
        } catch (RuntimeException ignored) {
            return defaultValue;
        }
    }
}
