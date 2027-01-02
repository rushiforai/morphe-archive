/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.extension;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Reply header names as HTTP/2 sends them, which is how Photos looks them up in its upload replies. */
@SuppressWarnings("unused")
public final class PhotosHeaders {
    private PhotosHeaders() {}

    public static Map<String, Object> lowercase(Map<String, Object> headers) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : headers.entrySet()) {
            result.put(entry.getKey().toLowerCase(Locale.US), entry.getValue());
        }
        return result;
    }
}
