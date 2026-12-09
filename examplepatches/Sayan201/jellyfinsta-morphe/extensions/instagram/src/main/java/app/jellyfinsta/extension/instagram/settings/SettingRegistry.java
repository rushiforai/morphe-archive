/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.settings;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

final class SettingRegistry {
    private static final Map<String, RestartPolicy> POLICIES = buildPolicies();

    private SettingRegistry() {}

    private static Map<String, RestartPolicy> buildPolicies() {
        Map<String, RestartPolicy> map = new HashMap<>();
        for (Field field : Settings.class.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers())) continue;
            try {
                Object val = field.get(null);
                if (val instanceof BooleanSetting) {
                    BooleanSetting b = (BooleanSetting) val;
                    map.put(b.key, b.restartPolicy);
                } else if (val instanceof StringSetting) {
                    StringSetting s = (StringSetting) val;
                    map.put(s.key, s.restartPolicy);
                }
            } catch (IllegalAccessException ignored) {}
        }
        return Collections.unmodifiableMap(map);
    }

    static RestartPolicy restartPolicyFor(String key) {
        RestartPolicy p = POLICIES.get(key);
        return p != null ? p : RestartPolicy.NOT_REQUIRED;
    }
}
