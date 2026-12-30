/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Modified for Jigar Morphe, 2026-12-18 (see NOTICE).
 */

package app.jigar.extension;

import java.util.HashMap;
import java.util.Map;

/**
 * ChatGPT's own class names for the pieces Jigar uses. ChatGPT renames its classes in every build (even two builds of
 * the same version differ), so the patch finds each piece by its shape while patching and writes the names here.
 */
final class ChatGPTNames {
    private ChatGPTNames() {}

    private static Map<String, String> names;

    /** Replaced by the patch with "key=name;key=name;...". */
    private static String table() {
        String table = "JIGAR_CHATGPT_NAMES";
        return table;
    }

    static synchronized String get(String key) {
        if (names == null) {
            Map<String, String> map = new HashMap<>();
            for (String pair : table().split(";")) {
                int eq = pair.indexOf('=');
                if (eq > 0) map.put(pair.substring(0, eq), pair.substring(eq + 1));
            }
            names = map;
        }
        String name = names.get(key);
        if (name == null) throw new IllegalStateException("ChatGPT class for " + key + " not found by the patch");
        return name;
    }

    static Class<?> cls(String key, boolean init, ClassLoader loader) throws ClassNotFoundException {
        return Class.forName(get(key), init, loader);
    }
}
