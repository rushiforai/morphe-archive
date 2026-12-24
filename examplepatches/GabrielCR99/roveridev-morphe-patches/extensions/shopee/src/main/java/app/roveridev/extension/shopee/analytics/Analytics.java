/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.extension.shopee.analytics;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import app.roveridev.extension.shopee.network.ShopeeInterceptor;
import app.roveridev.extension.shopee.settings.PatchSettings;

/**
 * Stops usage tracking.
 *
 * <p>Shopee's own event trackers send through OkHttp, so their hosts are blocked in
 * {@link ShopeeInterceptor}. AppsFlyer has its own network stack, so it is told to stop through
 * its public API, the same opt-out an app offers for privacy laws. Firebase Analytics and the
 * Facebook SDK are switched off by the patch with their manifest flags.
 */
@SuppressWarnings("unused")
public final class Analytics {

    private static final String TAG = "Analytics";

    /**
     * Tracking hosts: Shopee's event trackers (ubt, ubta, dp), the Patronus event and log
     * receivers, live-stream data reports and APM, the log collector, the ShopeePay, SPX and credit
     * trackers, and the third-party analytics SDKs.
     */
    private static final String[] TRACKING_HOSTS = {
            ".tracking.shopee.",
            "patronus.idata.",
            "data-rep.",
            "live-apm.",
            "log-collector.",
            "tracker.",
            "tracker-",
            "datatracker.",
            "data-tracker",
            "google-analytics.com",
            "app-measurement.com",
            "appsflyersdk.com",
            "appsflyer.com",
    };

    private Analytics() {
    }

    /** Called by the patch at the start of Application.attachBaseContext. */
    public static void disable(Context context) {
        if (!PatchSettings.register(context, PatchSettings.ANALYTICS)) {
            return;
        }
        for (String host : TRACKING_HOSTS) {
            ShopeeInterceptor.block(host);
        }
        // AppsFlyer runs its work on Shopee's thread pool, which needs the finished Application.
        // Touching AppsFlyer this early breaks that pool's initialization for the whole process,
        // so it is stopped from the main thread's next message, after Application.onCreate.
        if (!android.os.Process.isIsolated()) {
            new Handler(Looper.getMainLooper()).post(() -> stopAppsFlyer(context));
        }
    }

    private static void stopAppsFlyer(Context context) {
        try {
            Class<?> library = Class.forName("com.appsflyer.AppsFlyerLib");
            Object instance = library.getMethod("getInstance").invoke(null);
            library.getMethod("anonymizeUser", boolean.class).invoke(instance, true);
            library.getMethod("stop", boolean.class, Context.class).invoke(instance, true, context);
            Log.i(TAG, "AppsFlyer stopped");
        } catch (Throwable ex) {
            Log.w(TAG, "Could not stop AppsFlyer", ex);
        }
    }
}
