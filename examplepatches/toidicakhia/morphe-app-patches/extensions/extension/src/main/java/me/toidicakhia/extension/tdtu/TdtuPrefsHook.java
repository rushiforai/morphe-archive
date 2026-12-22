package me.toidicakhia.extension.tdtu;

import java.util.HashMap;

import me.toidicakhia.extension.tdtu.m3e.TdtuM3eHost;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession;

/**
 * SharedPreferences hook for Flutter's {@code getAll} and {@code setString} operations.
 * Mirrors auth keys into the M3E session and suppresses in-app update prompts.
 */
@SuppressWarnings("unused")
public final class TdtuPrefsHook {

    private static final String FLUTTER_PREFIX = "flutter.";

    static final String[] TOKEN_KEYS = {
            "flutter.token",
            "flutter.id_token",
            "flutter.Token",
            "token",
            "id_token",
            "Token",
    };

    static final String[] DEVICE_ID_KEYS = {
            "flutter.DeviceID",
            "flutter.deviceid",
            "DeviceID",
            "deviceid",
    };

    private static final String[] M3E_MIRROR_AUTH_KEYS = {
            "flutter.token",
            "flutter.id_token",
            "flutter.Token",
            "flutter.DeviceID",
            "flutter.deviceid",
            "flutter.username",
    };

    private TdtuPrefsHook() {
    }

    private static boolean containsKey(String[] keys, String target) {
        for (String key : keys) {
            if (key.equals(target)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesPrefix(String prefix, String key) {
        return prefix == null || prefix.isEmpty() || key.startsWith(prefix);
    }

    private static void putIfMatches(HashMap<String, Object> map, String prefix, String key, Object value) {
        if (matchesPrefix(prefix, key)) {
            map.put(key, value);
        }
    }

    private static boolean couldMatchAnyAuthKey(String prefix) {
        if (prefix == null || prefix.isEmpty()) {
            return true;
        }
        for (String key : M3E_MIRROR_AUTH_KEYS) {
            if (key.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    public static void onSetString(String key, String value) {
        if (key == null) {
            return;
        }
        if (containsKey(TOKEN_KEYS, key)) {
            notifyExternalAuthKeyChanged(key, value);
            notifyM3eAuthTokenChanged(key, value);
        } else if (containsKey(DEVICE_ID_KEYS, key)) {
            notifyExternalAuthKeyChanged(key, value);
        }
    }

    private static void overlayM3eSessionAuthKeysIfAbsent(HashMap<String, Object> map, String prefix) {
        if (!couldMatchAnyAuthKey(prefix)) {
            return;
        }
        try {
            TdtuM3eSession.AuthOverlaySnapshot snapshot = TdtuM3eSession.getAuthOverlaySnapshot();
            if (snapshot == null) {
                return;
            }
            String token = snapshot.token;
            if (token != null && !token.trim().isEmpty()) {
                String trimmed = token.trim();
                putIfAbsentMatches(map, prefix, "flutter.token", trimmed);
                putIfAbsentMatches(map, prefix, "flutter.id_token", trimmed);
                putIfAbsentMatches(map, prefix, "flutter.Token", trimmed);
            }
            String deviceId = snapshot.deviceId;
            if (deviceId != null && !deviceId.trim().isEmpty()) {
                String trimmed = deviceId.trim();
                putIfAbsentMatches(map, prefix, "flutter.DeviceID", trimmed);
                putIfAbsentMatches(map, prefix, "flutter.deviceid", trimmed);
            }
            String username = snapshot.username;
            if (username != null && !username.trim().isEmpty()) {
                putIfAbsentMatches(map, prefix, "flutter.username", username.trim());
            }
        } catch (Throwable ignored) {
        }
    }

    private static void putIfAbsentMatches(HashMap<String, Object> map, String prefix, String key, String value) {
        if (!matchesPrefix(prefix, key)) {
            return;
        }
        if (!map.containsKey(key) || map.get(key) == null) {
            map.put(key, value);
        }
    }

    private static void notifyExternalAuthKeyChanged(String key, String value) {
        try {
            TdtuM3eSession.onExternalAuthKeyChanged(key, value);
        } catch (Throwable ignored) {
        }
    }

    private static void notifyM3eAuthTokenChanged(String key, String value) {
        try {
            TdtuM3eHost.onAuthTokenChanged(key, value);
        } catch (Throwable ignored) {
        }
    }

    public static void onGetAll(String prefix, HashMap<String, Object> map) {
        if (map == null) {
            return;
        }
        if (prefix != null
                && !prefix.isEmpty()
                && !FLUTTER_PREFIX.startsWith(prefix)
                && !prefix.startsWith(FLUTTER_PREFIX)) {
            return;
        }

        if (TdtuRuntimeConfig.m3eUiEnabled) {
            overlayM3eSessionAuthKeysIfAbsent(map, prefix);
        }

        if (TdtuRuntimeConfig.disableUpdatePrompts) {
            putIfMatches(map, prefix, "flutter.userIgnoredVersion", "99.99.99");
            putIfMatches(map, prefix, "flutter.lastTimeAlerted", "2099-01-01T00:00:00.000Z");
        }
    }
}
