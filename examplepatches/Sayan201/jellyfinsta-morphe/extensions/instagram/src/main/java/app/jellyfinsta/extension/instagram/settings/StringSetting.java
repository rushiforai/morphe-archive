/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.settings;

public final class StringSetting {
    public final String key;
    public final String defaultValue;
    public final RestartPolicy restartPolicy;

    public StringSetting(String key, String defaultValue, RestartPolicy restartPolicy) {
        this.key = key;
        this.defaultValue = defaultValue;
        this.restartPolicy = restartPolicy;
    }
}
