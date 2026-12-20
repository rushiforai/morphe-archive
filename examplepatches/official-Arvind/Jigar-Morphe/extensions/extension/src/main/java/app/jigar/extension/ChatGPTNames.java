/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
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
