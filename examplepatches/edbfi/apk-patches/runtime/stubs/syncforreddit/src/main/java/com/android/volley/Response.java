// SPDX-License-Identifier: AGPL-3.0-or-later
package com.android.volley;

/** Compile-only stand-in for the Volley class bundled in Sync, for its listeners. */
public class Response<T> {
    private Response() {}

    public interface Listener<T> {
        void onResponse(T response);
    }

    public interface ErrorListener {
        void onErrorResponse(VolleyError error);
    }
}
