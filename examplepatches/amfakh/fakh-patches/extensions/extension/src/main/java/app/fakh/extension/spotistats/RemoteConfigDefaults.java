/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.spotistats;

import org.json.JSONObject;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Answers Revenew's remote config calls with the defaults stats.fm registers, which the SDK only serves once started. */
public final class RemoteConfigDefaults {
    /**
     * The pages stats.fm opens from the splash screen on. Only the server sends it, and without it the app finds no page
     * to open after a login and stays on the login screen. With "login" as the last page, the home screen comes next.
     */
    private static final String PAGE_ORDER_KEY = "onboarding_page_order";

    private static volatile Map<String, Object> defaults = Collections.emptyMap();

    private RemoteConfigDefaults() {
    }

    /** Keeps the [values] that Dart passes to `setDefaults`. */
    public static void save(Map<String, Object> values) {
        defaults = new HashMap<>(values);
    }

    /** Returns every default, the page order and the requested [keys], each as the value and source map the plugin sends to Dart. */
    public static Map<String, Map<String, String>> values(List<String> keys) {
        Map<String, Map<String, String>> result = new HashMap<>();
        for (String key : keys) {
            result.put(key, entry("", "STATIC"));
        }
        for (Map.Entry<String, Object> item : defaults.entrySet()) {
            result.put(item.getKey(), entry(String.valueOf(JSONObject.wrap(item.getValue())), "DEFAULT"));
        }
        result.put(PAGE_ORDER_KEY, entry("[\"login\"]", "DEFAULT"));
        return result;
    }

    private static Map<String, String> entry(String value, String source) {
        Map<String, String> entry = new HashMap<>();
        entry.put("value", value);
        entry.put("source", source);
        return entry;
    }
}
