package com.stremio.morphe;

import android.os.Build;
import android.view.View;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

/** Handle system Back before the stock navigation rail while a reorder is pending. */
final class AddonComposeBack {
    private AddonComposeBack() {}

    static void register(View view) {
        if (view != null && Build.VERSION.SDK_INT >= 33) Api33.register(view);
    }

    static void unregister() {
        if (Build.VERSION.SDK_INT >= 33) Api33.unregister();
    }

    private static final class Api33 {
        private static OnBackInvokedDispatcher dispatcher;
        private static final OnBackInvokedCallback callback = AddonComposeReorder::consumeBack;

        static void register(View view) {
            unregister();
            dispatcher = view.findOnBackInvokedDispatcher();
            if (dispatcher != null) {
                dispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_OVERLAY, callback);
            }
        }

        static void unregister() {
            if (dispatcher != null) {
                dispatcher.unregisterOnBackInvokedCallback(callback);
                dispatcher = null;
            }
        }
    }
}
