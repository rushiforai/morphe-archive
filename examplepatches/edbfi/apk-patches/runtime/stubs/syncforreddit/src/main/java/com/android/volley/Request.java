// SPDX-License-Identifier: AGPL-3.0-or-later
package com.android.volley;

import java.util.Map;
import okhttp3.Call;

/** Stand-in for the Volley request class bundled in Sync, compiled against and used in tests, never shipped. */
public abstract class Request<T> {
    private boolean shouldCache = true;

    public String getUrl() {
        throw new UnsupportedOperationException("stub");
    }

    public Map<String, String> getHeaders() throws AuthFailureError {
        throw new UnsupportedOperationException("stub");
    }

    public byte[] getBody() throws AuthFailureError {
        throw new UnsupportedOperationException("stub");
    }

    public String getBodyContentType() {
        throw new UnsupportedOperationException("stub");
    }

    public boolean isCanceled() {
        throw new UnsupportedOperationException("stub");
    }

    /** Sync's own addition: canceling the request cancels the call. */
    public void setCall(Call call) {
        throw new UnsupportedOperationException("stub");
    }

    public final Request<?> setShouldCache(boolean shouldCache) {
        this.shouldCache = shouldCache;
        return this;
    }

    public final boolean shouldCache() {
        return shouldCache;
    }
}
