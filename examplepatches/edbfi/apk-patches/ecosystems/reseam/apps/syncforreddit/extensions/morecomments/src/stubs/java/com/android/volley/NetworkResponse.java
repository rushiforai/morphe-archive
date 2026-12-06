// SPDX-License-Identifier: AGPL-3.0-or-later

package com.android.volley;

import java.util.Map;

/** Volley's response, which Sync bundles with its name kept. */
public class NetworkResponse {
    public NetworkResponse(int statusCode, byte[] data, Map<String, String> headers, boolean notModified, long networkTimeMs) {
        throw new UnsupportedOperationException("stub");
    }
}
