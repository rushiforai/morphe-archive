package app.template.extension.shared.settings;

import java.util.Map;

/** Minimal persistence boundary. Android and tests provide their own implementations. */
public interface SettingsStore {
    Map<String, Object> snapshot();

    /** Replace only Morphe-owned values. Implementations must not modify host preferences. */
    void replaceAll(Map<String, Object> values);
}
