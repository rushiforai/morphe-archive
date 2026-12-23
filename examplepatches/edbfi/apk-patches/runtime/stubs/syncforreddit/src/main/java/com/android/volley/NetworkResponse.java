// SPDX-License-Identifier: AGPL-3.0-or-later
package com.android.volley;

import java.util.Map;

/** Stand-in for the Volley response class bundled in Sync, compiled against and used in tests, never shipped. */
public class NetworkResponse {
    public final int statusCode;
    public final byte[] data;
    public final Map<String, String> headers;
    public final boolean notModified;
    public final long networkTimeMs;

    public NetworkResponse(int statusCode, byte[] data, Map<String, String> headers, boolean notModified, long networkTimeMs) {
        this.statusCode = statusCode;
        this.data = data;
        this.headers = headers;
        this.notModified = notModified;
        this.networkTimeMs = networkTimeMs;
    }
}
