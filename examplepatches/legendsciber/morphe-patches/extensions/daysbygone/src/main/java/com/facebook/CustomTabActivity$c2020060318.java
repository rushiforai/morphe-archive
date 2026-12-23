package com.facebook;

import android.app.Activity;
import app.morphe.extension.daysbygone.PairIpBridge;

/** Recreated PairIP callback holder for CustomTabActivity.onDestroy. */
public abstract class CustomTabActivity$c2020060318 extends Activity {
    private static final String HOLDER = "com.facebook.CustomTabActivity";

    public static void onDestroy(CustomTabActivity activity) {
        Object receiver = PairIpBridge.getField(activity, "closeReceiver");
        if (receiver != null) {
            Object manager = PairIpBridge.callStatic(
                    "androidx.localbroadcastmanager.content.LocalBroadcastManager",
                    "getInstance", activity);
            PairIpBridge.callStatic(
                    HOLDER, "unregisterReceiver$uBtQUgd8", manager, receiver);
        }
        PairIpBridge.callStatic(HOLDER, "onDestroy$Rr9gLOkO", activity);
    }
}
