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
 * Google Photos' own (renamed) class and method names for the few internals Jigar calls: its "Back up now" scheduler,
 * its Move to trash task and its media handle. Photos renames them in every build, so the patch finds each one by a
 * name or text Photos itself keeps (RestoreActionTask, MoveToTrashActionWrapper, "UploadRequestOptions(", "AllMedia{",
 * "Null dedupKeyString") and writes them here. Missing names switch the feature off; nothing is guessed at run time.
 */
public final class PhotosNames {
    private PhotosNames() {
    }

    private static Map<String, String> names;

    /** Replaced by the patch with "key=name;key=name;...". */
    private static String table() {
        String table = "JIGAR_PHOTOS_NAMES";
        return table;
    }

    static synchronized Map<String, String> all() {
        if (names == null) {
            Map<String, String> map = new HashMap<>();
            for (String pair : table().split(";")) {
                int eq = pair.indexOf('=');
                if (eq > 0) map.put(pair.substring(0, eq), pair.substring(eq + 1));
            }
            names = map;
        }
        return names;
    }

    /** The name, or null when the patch did not find it in this Photos build. */
    static String get(String key) {
        return all().get(key);
    }

    static boolean has(String... keys) {
        for (String key : keys) if (get(key) == null) return false;
        return true;
    }
}
