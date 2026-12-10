package com.android.volley;

/**
 * How Volley hands an answer back to whoever asked for it.
 *
 * <p>Compile only, and named as the app names it. Only the two listeners are declared, because
 * an upload of ours has to answer the same way Sync's own did.
 */
public class Response {
    public interface Listener<T> {
        void onResponse(T response);
    }

    public interface ErrorListener {
        void onErrorResponse(VolleyError error);
    }
}
