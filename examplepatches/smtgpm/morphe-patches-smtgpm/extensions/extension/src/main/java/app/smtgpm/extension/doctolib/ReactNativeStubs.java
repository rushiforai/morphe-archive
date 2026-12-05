/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.extension.doctolib;

import android.util.Log;

/**
 * Called first in the React Native module methods that the Doctolib patches turn off. The JS side
 * awaits these calls, so the promise is resolved with null instead of being left pending.
 */
@SuppressWarnings("unused")
public final class ReactNativeStubs {
    private static final String TAG = "DoctolibPatches";

    private ReactNativeStubs() {
    }

    /** {@code promise} is a {@code com.facebook.react.bridge.Promise}. */
    public static void resolveNull(Object promise) {
        if (promise == null) return;
        try {
            promise.getClass().getMethod("resolve", Object.class).invoke(promise, (Object) null);
        } catch (Throwable e) {
            Log.w(TAG, "Cannot resolve promise", e);
        }
    }
}
