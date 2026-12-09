/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.settings;

public final class BooleanSetting {
    public final String key;
    public final boolean defaultValue;
    public final RestartPolicy restartPolicy;

    public BooleanSetting(String key, boolean defaultValue, RestartPolicy restartPolicy) {
        this.key = key;
        this.defaultValue = defaultValue;
        this.restartPolicy = restartPolicy;
    }
}
