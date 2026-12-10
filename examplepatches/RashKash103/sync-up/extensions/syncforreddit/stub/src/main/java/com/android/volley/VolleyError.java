package com.android.volley;

/**
 * What Volley hands an error listener.
 *
 * <p>Compile only, and named as the app names it.
 */
public class VolleyError extends Exception {
    public VolleyError(String message) {
        super(message);
    }
}
