package com.facebook.react.bridge;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Test double for the React Native bridge map.
 * <p>
 * The patched app only sees the real class, so the tests need a stand-in with
 * the same {@code putString} signature that {@code ReactNativeAdsPatch} looks
 * up via reflection. It records the values so tests can assert on them.
 */
public class WritableMap {
    private final Map<String, String> values = new LinkedHashMap<>();

    public void putString(String key, String value) {
        values.put(key, value);
    }

    public String getString(String key) {
        return values.get(key);
    }
}
