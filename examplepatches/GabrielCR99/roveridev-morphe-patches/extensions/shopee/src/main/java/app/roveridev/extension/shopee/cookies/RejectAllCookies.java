/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.extension.shopee.cookies;

import android.content.Context;
import android.util.Log;

import java.util.concurrent.atomic.AtomicBoolean;

import app.roveridev.extension.shopee.settings.PatchSettings;

@SuppressWarnings("unused")
public final class RejectAllCookies {

    private static final String TAG = "RejectAllCookies";

    private static final AtomicBoolean requested = new AtomicBoolean();

    private static final int MAX_ATTEMPTS = 10;

    private static final long RETRY_DELAY_MILLIS = 3000;

    private RejectAllCookies() {
    }

    /** Called by the patch at the start of Application.attachBaseContext. */
    public static void register(Context context) {
        PatchSettings.register(context, PatchSettings.COOKIES);
    }

    /**
     * Called by the patch at the end of Shopee's cookie preferences loader, which runs on the
     * main thread during launch. The request is a network call, so it runs on its own thread,
     * once per process.
     */
    public static void onCookiePrefsLoaded() {
        if (!PatchSettings.isEnabled(PatchSettings.COOKIES) || !requested.compareAndSet(false, true)) {
            return;
        }
        Thread thread = new Thread(RejectAllCookies::run, TAG);
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * The cookie flags are loaded before Shopee's SDK network module exists, so the first
     * attempts can fail with a NullPointerException. Retries until the request goes out.
     */
    private static void run() {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                Thread.sleep(RETRY_DELAY_MILLIS);
                Object result = rejectAll();
                Log.i(TAG, "Reject all cookies result (attempt " + attempt + "): " + describe(result));
                return;
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            } catch (Throwable ex) {
                if (attempt == MAX_ATTEMPTS) {
                    Log.e(TAG, "Could not reject cookies after " + attempt + " attempts", ex);
                } else {
                    Log.w(TAG, "Reject all cookies not ready (attempt " + attempt + "): " + ex);
                }
            }
        }
    }

    private static String describe(Object result) {
        return result == null ? "null" : result.getClass().getName() + " " + result;
    }

    /**
     * Replaced by the patch with Shopee's own reject-all request (the one behind the
     * "Reject all" button), which returns Shopee's request result object.
     */
    private static Object rejectAll() {
        return null;
    }
}
