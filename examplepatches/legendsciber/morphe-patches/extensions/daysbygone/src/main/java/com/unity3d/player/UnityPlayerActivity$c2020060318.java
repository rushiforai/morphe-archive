package com.unity3d.player;

import android.app.Activity;
import app.morphe.extension.daysbygone.PairIpBridge;

/** Recreated PairIP callback holder for UnityPlayerActivity.onDestroy. */
public abstract class UnityPlayerActivity$c2020060318 extends Activity {
    private static final String HOLDER = "com.unity3d.player.UnityPlayerActivity";

    public static void onDestroy(UnityPlayerActivity activity) {
        Object player = PairIpBridge.getField(activity, "mUnityPlayer");
        PairIpBridge.callStatic(HOLDER, "destroy$MbOKpi7L", player);
        PairIpBridge.callStatic(HOLDER, "onDestroy$bX4QZAWL", activity);
    }
}
